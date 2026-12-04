package id.booking.service;

import id.booking.config.DB;
import id.booking.model.Lapangan;
import id.booking.rules.AturanBisnisException;
import id.booking.rules.Waktu;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD data lapangan dan perubahan status (termasuk maintenance). */
public class LapanganService {

    /** @param jenis null = semua jenis; @param status null = semua status */
    public List<Lapangan> cari(String kata, String jenis, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id,nama,jenis,status FROM lapangan WHERE nama LIKE ?");
        List<String> p = new ArrayList<>();
        p.add("%" + (kata == null ? "" : kata.trim()) + "%");
        if (jenis != null) { sql.append(" AND jenis=?"); p.add(jenis); }
        if (status != null) { sql.append(" AND status=?"); p.add(status); }
        sql.append(" ORDER BY jenis,nama");
        List<Lapangan> hasil = new ArrayList<>(); // Collection Framework
        try (Connection c = DB.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < p.size(); i++) ps.setString(i + 1, p.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(Lapangan.buat(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4)));
            }
        }
        return hasil;
    }

    public List<Lapangan> semua() throws SQLException { return cari("", null, null); }

    public List<Lapangan> aktif() throws SQLException { return cari("", null, "ACTIVE"); }

    public void tambah(String nama, String jenis) throws SQLException {
        String n = validasiNama(nama);
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO lapangan(nama,jenis,status) VALUES(?,?,'ACTIVE')")) {
            ps.setString(1, n);
            ps.setString(2, jenis);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new AturanBisnisException("Nama lapangan '" + n + "' sudah digunakan.");
        }
    }

    /** @return jumlah booking aktif mendatang yang terdampak jika status bukan ACTIVE (0 jika ACTIVE) */
    public int ubah(int id, String nama, String jenis, String status) throws SQLException {
        String n = validasiNama(nama);
        try (Connection c = DB.getConnection()) {
            if (jenisBerubah(c, id, jenis) && punyaTransaksi(c, id)) {
                throw new AturanBisnisException("Jenis lapangan tidak dapat diubah karena sudah memiliki transaksi booking.");
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE lapangan SET nama=?,jenis=?,status=? WHERE id=?")) {
                ps.setString(1, n);
                ps.setString(2, jenis);
                ps.setString(3, status);
                ps.setInt(4, id);
                ps.executeUpdate();
            } catch (SQLIntegrityConstraintViolationException e) {
                throw new AturanBisnisException("Nama lapangan '" + n + "' sudah digunakan.");
            }
            return "ACTIVE".equals(status) ? 0 : bookingMendatang(c, id);
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = DB.getConnection()) {
            if (punyaTransaksi(c, id)) {
                throw new AturanBisnisException("Lapangan sudah memiliki transaksi booking dan tidak dapat dihapus. Ubah statusnya menjadi INACTIVE.");
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM lapangan WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    private static boolean jenisBerubah(Connection c, int id, String jenisBaru) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT jenis FROM lapangan WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && !rs.getString(1).equals(jenisBaru); }
        }
    }

    private static boolean punyaTransaksi(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM booking WHERE lapangan_id=? LIMIT 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static int bookingMendatang(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(DISTINCT booking_id) FROM detail_booking WHERE lapangan_id=? AND slot_aktif=1 AND TIMESTAMP(tanggal_pakai,jam_mulai)>=?")) {
            ps.setInt(1, id);
            ps.setTimestamp(2, Timestamp.valueOf(Waktu.now()));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    private static String validasiNama(String nama) {
        if (nama == null || nama.isBlank()) throw new AturanBisnisException("Nama lapangan wajib diisi.");
        String n = nama.trim();
        if (n.length() > 100) throw new AturanBisnisException("Nama lapangan maksimal 100 karakter.");
        return n;
    }
}
