package id.booking.service;

import id.booking.config.DB;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Dashboard dan laporan harian penggunaan lapangan. */
public class LaporanService {

    public record BarisLaporan(String lapangan, LocalTime mulai, LocalTime selesai, String kategori,
                               BigDecimal harga, int bookingId, String pelanggan, String statusBooking, String statusPembayaran) {}

    public record Rekap(int jumlahBooking, int slotTerpakai, int kapasitasSlot, BigDecimal nilaiTarif,
                        BigDecimal pembayaranMasuk, BigDecimal refund) {
        public BigDecimal pendapatanBersih() { return pembayaranMasuk.subtract(refund); }
        public double okupansi() { return kapasitasSlot == 0 ? 0 : 100.0 * slotTerpakai / kapasitasSlot; }
    }

    public record Laporan(LocalDate tanggal, List<BarisLaporan> baris, Rekap rekap) {}

    public record Ringkasan(Rekap hariIni, int lapanganAktif, int lapanganMaintenance, int bookingBelumLunas, BigDecimal totalSisaTagihan) {}

    public Laporan harian(LocalDate tanggal) throws SQLException {
        List<BarisLaporan> baris = new ArrayList<>();
        try (Connection c = DB.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT l.nama,d.jam_mulai,d.jam_selesai,d.kategori_tarif,d.harga,b.id,p.nama,b.status_booking,b.status_pembayaran "
                            + "FROM detail_booking d JOIN booking b ON b.id=d.booking_id JOIN lapangan l ON l.id=d.lapangan_id "
                            + "JOIN pelanggan p ON p.id=b.pelanggan_id WHERE d.tanggal_pakai=? AND d.slot_aktif=1 "
                            + "ORDER BY l.nama,d.jam_mulai")) {
                ps.setDate(1, Date.valueOf(tanggal));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        baris.add(new BarisLaporan(rs.getString(1), rs.getTime(2).toLocalTime(), rs.getTime(3).toLocalTime(),
                                rs.getString(4), rs.getBigDecimal(5), rs.getInt(6), rs.getString(7), rs.getString(8), rs.getString(9)));
                    }
                }
            }
            return new Laporan(tanggal, baris, rekap(c, tanggal));
        }
    }

    public Ringkasan ringkasan(LocalDate hariIni) throws SQLException {
        try (Connection c = DB.getConnection()) {
            Rekap r = rekap(c, hariIni);
            int aktif = 0, maint = 0;
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT status,COUNT(*) FROM lapangan GROUP BY status")) {
                while (rs.next()) {
                    if ("ACTIVE".equals(rs.getString(1))) aktif = rs.getInt(2);
                    if ("MAINTENANCE".equals(rs.getString(1))) maint = rs.getInt(2);
                }
            }
            int belumLunas = 0;
            BigDecimal sisa = BigDecimal.ZERO;
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*),COALESCE(SUM(b.total-IFNULL((SELECT SUM(CASE WHEN y.jenis='REFUND' THEN -y.jumlah ELSE y.jumlah END) "
                            + "FROM pembayaran y WHERE y.booking_id=b.id),0)),0) FROM booking b "
                            + "WHERE b.status_booking IN ('PENDING','CONFIRMED','COMPLETED') AND b.status_pembayaran IN ('UNPAID','PARTIAL')")) {
                if (rs.next()) { belumLunas = rs.getInt(1); sisa = rs.getBigDecimal(2); }
            }
            return new Ringkasan(r, aktif, maint, belumLunas, sisa);
        }
    }

    private static Rekap rekap(Connection c, LocalDate tanggal) throws SQLException {
        int jumlahBooking = 0, slot = 0, kapasitas = 0;
        BigDecimal nilai = BigDecimal.ZERO, masuk = BigDecimal.ZERO, refund = BigDecimal.ZERO;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(DISTINCT booking_id),COUNT(*),COALESCE(SUM(harga),0) FROM detail_booking WHERE tanggal_pakai=? AND slot_aktif=1")) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); jumlahBooking = rs.getInt(1); slot = rs.getInt(2); nilai = rs.getBigDecimal(3); }
        }
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM lapangan WHERE status='ACTIVE'")) {
            rs.next();
            kapasitas = rs.getInt(1) * id.booking.rules.OperasionalRules.JUMLAH_SLOT_PER_HARI;
        }
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(SUM(CASE WHEN jenis<>'REFUND' THEN jumlah END),0),COALESCE(SUM(CASE WHEN jenis='REFUND' THEN jumlah END),0) "
                        + "FROM pembayaran WHERE DATE(tanggal_bayar)=?")) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); masuk = rs.getBigDecimal(1); refund = rs.getBigDecimal(2); }
        }
        return new Rekap(jumlahBooking, slot, kapasitas, nilai, masuk, refund);
    }
}
