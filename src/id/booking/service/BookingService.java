package id.booking.service;

import id.booking.config.DB;
import id.booking.model.BookingRow;
import id.booking.rules.*;
import id.booking.rules.PembayaranRules.Jenis;
import id.booking.rules.TarifService.SlotHarga;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Seluruh operasi transaksi booking: buat, bayar, batalkan, reschedule, cari.
 * Setiap operasi yang mengubah data berjalan dalam satu transaksi database.
 * Jadwal lapangan dikunci (SELECT ... FOR UPDATE) dan UNIQUE KEY pada detail_booking
 * menjadi pengaman terakhir terhadap double booking.
 */
public class BookingService {

    public enum PilihanBayar { BELUM, DP, FULL }

    public record HasilBuat(int id, BigDecimal total, BigDecimal dibayar) {}

    public record HasilReschedule(BigDecimal totalLama, BigDecimal totalBaru, BigDecimal dibayar, String statusPembayaran) {
        public BigDecimal selisih() { return totalBaru.subtract(totalLama); }
    }

    public record HasilBatal(BigDecimal refund, String penjelasan) {}

    public record Filter(String kata, String statusBooking, String statusPembayaran, LocalDate dari, LocalDate sampai) {
        public static Filter kosong() { return new Filter(null, null, null, null, null); }
    }

    // ------------------------------------------------------------------ buat

    public HasilBuat buat(int lapanganId, int pelangganId, LocalDate tanggal, int jamMulai, int durasi,
                          PilihanBayar pilihan, String metode) throws SQLException {
        if (pilihan == null || pilihan == PilihanBayar.BELUM) {
            throw new AturanBisnisException("Booking baru wajib dibayar minimal DP 50% atau Full Payment agar dapat dikonfirmasi.");
        }
        OperasionalRules.validasi(tanggal, jamMulai, durasi, Waktu.now());
        try {
            return DB.tx(c -> {
                String[] lap = kunciLapangan(c, lapanganId);
                if (!"ACTIVE".equals(lap[1])) {
                    throw new AturanBisnisException("Lapangan berstatus " + lap[1] + " dan tidak dapat menerima booking baru.");
                }
                pastikanPelangganAda(c, pelangganId);
                List<SlotHarga> slots = TarifService.hitung(TarifService.Jenis.valueOf(lap[0]), tanggal, jamMulai, durasi);
                BigDecimal total = TarifService.total(slots);
                pastikanSlotKosong(c, lapanganId, tanggal, jamMulai, durasi, 0);

                int bookingId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO booking(lapangan_id,pelanggan_id,total,status_booking,status_pembayaran,dibuat_pada) "
                                + "VALUES(?,?,?,'PENDING','UNPAID',?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, lapanganId);
                    ps.setInt(2, pelangganId);
                    ps.setBigDecimal(3, total);
                    ps.setTimestamp(4, Timestamp.valueOf(Waktu.now()));
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); bookingId = k.getInt(1); }
                }
                simpanDetail(c, bookingId, lapanganId, slots);

                BigDecimal dibayar = BigDecimal.ZERO.setScale(2);
                if (pilihan != PilihanBayar.BELUM) {
                    Jenis jenis = pilihan == PilihanBayar.DP ? Jenis.DP : Jenis.FULL;
                    dibayar = catatPembayaran(c, bookingId, jenis, null, metode);
                }
                return new HasilBuat(bookingId, total, dibayar);
            });
        } catch (SQLException e) {
            terjemahkanDuplikat(e);
            throw e;
        }
    }

    // ----------------------------------------------------------------- bayar

    /** Mencatat DP, Full Payment, atau pelunasan. @return total pembayaran bersih setelah pencatatan */
    public BigDecimal bayar(int bookingId, Jenis jenis, BigDecimal nominal, String metode) throws SQLException {
        return DB.tx(c -> catatPembayaran(c, bookingId, jenis, nominal, metode));
    }

    private BigDecimal catatPembayaran(Connection c, int bookingId, Jenis jenis, BigDecimal diminta, String metode) throws SQLException {
        BigDecimal total;
        String statusBooking;
        try (PreparedStatement ps = c.prepareStatement("SELECT total,status_booking FROM booking WHERE id=? FOR UPDATE")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new AturanBisnisException("Booking #" + bookingId + " tidak ditemukan.");
                total = rs.getBigDecimal(1);
                statusBooking = rs.getString(2);
            }
        }
        if ("CANCELLED".equals(statusBooking)) throw new AturanBisnisException("Booking sudah dibatalkan, pembayaran tidak dapat dicatat.");
        BigDecimal dibayar = dibayarBersih(c, bookingId);
        BigDecimal jumlah = PembayaranRules.tentukanJumlah(jenis, total, dibayar, diminta);
        insertPembayaran(c, bookingId, jenis, jumlah, metode, null);
        BigDecimal baru = dibayar.add(jumlah);
        // DP/pembayaran pertama diterima -> booking dikonfirmasi (asumsi aturan konfirmasi; lihat README)
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE booking SET status_pembayaran=?, status_booking=IF(status_booking='PENDING','CONFIRMED',status_booking) WHERE id=?")) {
            ps.setString(1, PembayaranRules.status(total, baru));
            ps.setInt(2, bookingId);
            ps.executeUpdate();
        }
        return baru;
    }

    // -------------------------------------------------------------- batalkan

    public PembatalanPolicy.Hasil previewBatal(int bookingId, boolean olehPengelola) throws SQLException {
        try (Connection c = DB.getConnection()) {
            periksaBisaDibatalkan(c, bookingId, false);
            return PembatalanPolicy.evaluasi(awalPenggunaan(c, bookingId), Waktu.now(), olehPengelola, dibayarBersih(c, bookingId));
        }
    }

    public HasilBatal batalkan(int bookingId, boolean olehPengelola, String metodeRefund) throws SQLException {
        return DB.tx(c -> {
            periksaBisaDibatalkan(c, bookingId, true);
            BigDecimal dibayar = dibayarBersih(c, bookingId);
            PembatalanPolicy.Hasil h = PembatalanPolicy.evaluasi(awalPenggunaan(c, bookingId), Waktu.now(), olehPengelola, dibayar);
            String statusBayar;
            BigDecimal total;
            try (PreparedStatement ps = c.prepareStatement("SELECT total FROM booking WHERE id=?")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); total = rs.getBigDecimal(1); }
            }
            if (h.dikembalikan()) {
                insertPembayaran(c, bookingId, Jenis.REFUND, h.jumlahRefund(), metodeRefund, h.penjelasan());
                statusBayar = "REFUNDED";
            } else {
                statusBayar = PembayaranRules.status(total, dibayar);
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE booking SET status_booking='CANCELLED', status_pembayaran=?, dibatalkan_pada=?, catatan=LEFT(CONCAT(COALESCE(catatan,''),?),255) WHERE id=?")) {
                ps.setString(1, statusBayar);
                ps.setTimestamp(2, Timestamp.valueOf(Waktu.now()));
                ps.setString(3, " [Dibatalkan" + (olehPengelola ? " oleh pengelola" : "") + "]");
                ps.setInt(4, bookingId);
                ps.executeUpdate();
            }
            // Slot kembali tersedia; baris detail dan riwayat pembayaran tetap tersimpan.
            try (PreparedStatement ps = c.prepareStatement("UPDATE detail_booking SET slot_aktif=NULL WHERE booking_id=?")) {
                ps.setInt(1, bookingId);
                ps.executeUpdate();
            }
            return new HasilBatal(h.jumlahRefund(), h.penjelasan());
        });
    }

    private void periksaBisaDibatalkan(Connection c, int bookingId, boolean kunci) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT status_booking FROM booking WHERE id=?" + (kunci ? " FOR UPDATE" : ""))) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new AturanBisnisException("Booking #" + bookingId + " tidak ditemukan.");
                String s = rs.getString(1);
                if ("CANCELLED".equals(s)) throw new AturanBisnisException("Booking sudah dibatalkan.");
                if ("COMPLETED".equals(s)) throw new AturanBisnisException("Booking sudah selesai dan tidak dapat dibatalkan.");
            }
        }
    }

    // ------------------------------------------------------------ reschedule

    /** Memindahkan seluruh slot booking (durasi tetap) ke tanggal/jam/lapangan baru. */
    public HasilReschedule reschedule(int bookingId, int lapanganBaruId, LocalDate tanggalBaru, int jamMulaiBaru) throws SQLException {
        try {
            return DB.tx(c -> {
                BigDecimal totalLama;
                String statusBooking;
                try (PreparedStatement ps = c.prepareStatement("SELECT total,status_booking FROM booking WHERE id=? FOR UPDATE")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new AturanBisnisException("Booking #" + bookingId + " tidak ditemukan.");
                        totalLama = rs.getBigDecimal(1);
                        statusBooking = rs.getString(2);
                    }
                }
                if (!"PENDING".equals(statusBooking) && !"CONFIRMED".equals(statusBooking)) {
                    throw new AturanBisnisException("Booking berstatus " + statusBooking + " tidak dapat dijadwalkan ulang.");
                }
                int durasi;
                String jadwalLama;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*),MIN(tanggal_pakai),MIN(jam_mulai) FROM detail_booking WHERE booking_id=?")) {
                    ps.setInt(1, bookingId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        durasi = rs.getInt(1);
                        jadwalLama = rs.getDate(2) + " " + rs.getTime(3).toLocalTime();
                    }
                }
                OperasionalRules.validasi(tanggalBaru, jamMulaiBaru, durasi, Waktu.now());
                String[] lap = kunciLapangan(c, lapanganBaruId);
                if (!"ACTIVE".equals(lap[1])) {
                    throw new AturanBisnisException("Lapangan pengganti berstatus " + lap[1] + " (tidak tersedia).");
                }
                // Cek ketersediaan sebelum perubahan disimpan; slot milik booking ini sendiri diabaikan.
                pastikanSlotKosong(c, lapanganBaruId, tanggalBaru, jamMulaiBaru, durasi, bookingId);

                List<SlotHarga> slots = TarifService.hitung(TarifService.Jenis.valueOf(lap[0]), tanggalBaru, jamMulaiBaru, durasi);
                BigDecimal totalBaru = TarifService.total(slots);

                try (PreparedStatement ps = c.prepareStatement("DELETE FROM detail_booking WHERE booking_id=?")) {
                    ps.setInt(1, bookingId);
                    ps.executeUpdate();
                }
                simpanDetail(c, bookingId, lapanganBaruId, slots);

                BigDecimal dibayar = dibayarBersih(c, bookingId);
                String statusBayar = PembayaranRules.status(totalBaru, dibayar);
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE booking SET lapangan_id=?, total=?, status_pembayaran=?, catatan=LEFT(CONCAT(COALESCE(catatan,''),?),255) WHERE id=?")) {
                    ps.setInt(1, lapanganBaruId);
                    ps.setBigDecimal(2, totalBaru);
                    ps.setString(3, statusBayar);
                    ps.setString(4, " [Reschedule dari " + jadwalLama + "]");
                    ps.setInt(5, bookingId);
                    ps.executeUpdate();
                }
                return new HasilReschedule(totalLama, totalBaru, dibayar, statusBayar);
            });
        } catch (SQLException e) {
            terjemahkanDuplikat(e);
            throw e;
        }
    }

    // --------------------------------------------------------------- selesai

    /** CONFIRMED yang seluruh slotnya sudah berakhir menjadi COMPLETED. */
    public int selesaikanOtomatis() throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE booking b SET b.status_booking='COMPLETED' WHERE b.status_booking='CONFIRMED' AND "
                             + "(SELECT MAX(TIMESTAMP(d.tanggal_pakai,d.jam_selesai)) FROM detail_booking d WHERE d.booking_id=b.id) <= ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(Waktu.now()));
            return ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------- cari

    private static final String SELECT_BOOKING =
            "SELECT b.id,b.lapangan_id,l.nama,l.jenis,b.pelanggan_id,p.nama,p.telepon,"
                    + "MIN(d.tanggal_pakai),MIN(d.jam_mulai),MAX(d.jam_selesai),COUNT(d.id),b.total,"
                    + "(SELECT COALESCE(SUM(CASE WHEN y.jenis='REFUND' THEN -y.jumlah ELSE y.jumlah END),0) FROM pembayaran y WHERE y.booking_id=b.id),"
                    + "b.status_booking,b.status_pembayaran "
                    + "FROM booking b JOIN lapangan l ON l.id=b.lapangan_id JOIN pelanggan p ON p.id=b.pelanggan_id "
                    + "JOIN detail_booking d ON d.booking_id=b.id ";
    private static final String GROUP_BOOKING =
            " GROUP BY b.id,b.lapangan_id,l.nama,l.jenis,b.pelanggan_id,p.nama,p.telepon,b.total,b.status_booking,b.status_pembayaran ";

    public List<BookingRow> cari(Filter f) throws SQLException {
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>(); // Collection Framework
        if (f.kata() != null && !f.kata().isBlank()) {
            String k = f.kata().trim();
            where.append(" AND (p.nama LIKE ? OR p.telepon LIKE ? OR l.nama LIKE ?");
            params.add("%" + k + "%"); params.add("%" + k + "%"); params.add("%" + k + "%");
            if (k.matches("\\d+")) { where.append(" OR b.id=?"); params.add(Integer.parseInt(k)); }
            where.append(")");
        }
        if (f.statusBooking() != null) { where.append(" AND b.status_booking=?"); params.add(f.statusBooking()); }
        if (f.statusPembayaran() != null) { where.append(" AND b.status_pembayaran=?"); params.add(f.statusPembayaran()); }
        StringBuilder having = new StringBuilder();
        if (f.dari() != null) { having.append(having.length() == 0 ? " HAVING " : " AND ").append("MIN(d.tanggal_pakai)>=?"); params.add(Date.valueOf(f.dari())); }
        if (f.sampai() != null) { having.append(having.length() == 0 ? " HAVING " : " AND ").append("MIN(d.tanggal_pakai)<=?"); params.add(Date.valueOf(f.sampai())); }
        String sql = SELECT_BOOKING + where + GROUP_BOOKING + having + " ORDER BY MIN(d.tanggal_pakai) DESC, MIN(d.jam_mulai) DESC, b.id DESC";
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            return bacaBooking(ps);
        }
    }

    public BookingRow ambil(int id) throws SQLException {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT_BOOKING + " WHERE b.id=? " + GROUP_BOOKING)) {
            ps.setInt(1, id);
            List<BookingRow> r = bacaBooking(ps);
            if (r.isEmpty()) throw new AturanBisnisException("Booking #" + id + " tidak ditemukan.");
            return r.get(0);
        }
    }

    private List<BookingRow> bacaBooking(PreparedStatement ps) throws SQLException {
        List<BookingRow> hasil = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new BookingRow(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getString(6), rs.getString(7),
                        rs.getDate(8).toLocalDate(), rs.getTime(9).toLocalTime(), rs.getTime(10).toLocalTime(), rs.getInt(11),
                        rs.getBigDecimal(12), rs.getBigDecimal(13), rs.getString(14), rs.getString(15)));
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------ helper SQL

    /** @return {jenis, status} lapangan, dengan baris dikunci agar booking pada lapangan ini diproses berurutan. */
    private static String[] kunciLapangan(Connection c, int lapanganId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT jenis,status FROM lapangan WHERE id=? FOR UPDATE")) {
            ps.setInt(1, lapanganId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new AturanBisnisException("Lapangan tidak ditemukan.");
                return new String[]{rs.getString(1), rs.getString(2)};
            }
        }
    }

    private static void pastikanPelangganAda(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pelanggan WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new AturanBisnisException("Pelanggan tidak ditemukan.");
            }
        }
    }

    private static void pastikanSlotKosong(Connection c, int lapanganId, LocalDate tanggal, int jamMulai, int durasi, int abaikanBookingId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT jam_mulai FROM detail_booking WHERE lapangan_id=? AND tanggal_pakai=? AND slot_aktif=1 "
                        + "AND jam_mulai>=? AND jam_mulai<=? AND booking_id<>? ORDER BY jam_mulai")) {
            ps.setInt(1, lapanganId);
            ps.setDate(2, Date.valueOf(tanggal));
            ps.setTime(3, Time.valueOf(LocalTime.of(jamMulai, 0)));
            ps.setTime(4, Time.valueOf(LocalTime.of(jamMulai + durasi - 1, 0)));
            ps.setInt(5, abaikanBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new AturanBisnisException("Slot pukul " + rs.getTime(1).toLocalTime() + " pada " + tanggal + " sudah dipesan.");
                }
            }
        }
    }

    private static void simpanDetail(Connection c, int bookingId, int lapanganId, List<SlotHarga> slots) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO detail_booking(booking_id,lapangan_id,tanggal_pakai,jam_mulai,jam_selesai,kategori_tarif,harga,slot_aktif) VALUES(?,?,?,?,?,?,?,1)")) {
            for (SlotHarga s : slots) {
                ps.setInt(1, bookingId);
                ps.setInt(2, lapanganId);
                ps.setDate(3, Date.valueOf(s.tanggal()));
                ps.setTime(4, Time.valueOf(LocalTime.of(s.jamMulai(), 0)));
                ps.setTime(5, Time.valueOf(LocalTime.of(s.jamSelesai(), 0)));
                ps.setString(6, s.kategori().name());
                ps.setBigDecimal(7, s.harga());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertPembayaran(Connection c, int bookingId, Jenis jenis, BigDecimal jumlah, String metode, String ket) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pembayaran(booking_id,jenis,jumlah,metode,tanggal_bayar,keterangan) VALUES(?,?,?,?,?,?)")) {
            ps.setInt(1, bookingId);
            ps.setString(2, jenis.name());
            ps.setBigDecimal(3, jumlah);
            ps.setString(4, metode == null || metode.isBlank() ? "CASH" : metode);
            ps.setTimestamp(5, Timestamp.valueOf(Waktu.now()));
            ps.setString(6, ket);
            ps.executeUpdate();
        }
    }

    /** Total pembayaran bersih = pembayaran masuk dikurangi refund. */
    private static BigDecimal dibayarBersih(Connection c, int bookingId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(SUM(CASE WHEN jenis='REFUND' THEN -jumlah ELSE jumlah END),0) FROM pembayaran WHERE booking_id=?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1).setScale(2); }
        }
    }

    private static LocalDateTime awalPenggunaan(Connection c, int bookingId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT MIN(tanggal_pakai),MIN(jam_mulai) FROM detail_booking WHERE booking_id=?")) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return LocalDateTime.of(rs.getDate(1).toLocalDate(), rs.getTime(2).toLocalTime());
            }
        }
    }

    /** Kode 1062 = duplicate entry: UNIQUE KEY uq_slot_aktif menolak double booking. */
    private static void terjemahkanDuplikat(SQLException e) {
        if (e.getErrorCode() == 1062) {
            throw new AturanBisnisException("Slot tersebut baru saja dipesan transaksi lain. Muat ulang jadwal dan pilih slot lain.");
        }
    }
}
