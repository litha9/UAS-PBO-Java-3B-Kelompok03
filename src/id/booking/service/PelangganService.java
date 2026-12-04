package id.booking.service;

import id.booking.config.DB;
import id.booking.model.Pelanggan;
import id.booking.rules.AturanBisnisException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CRUD data pelanggan. Pelanggan yang memiliki riwayat booking tidak dapat dihapus. */
public class PelangganService {

    public List<Pelanggan> cari(String kata) throws SQLException {
        String k = "%" + (kata == null ? "" : kata.trim()) + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id,nama,telepon FROM pelanggan WHERE nama LIKE ? OR telepon LIKE ? ORDER BY nama")) {
            ps.setString(1, k);
            ps.setString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new Pelanggan(rs.getInt(1), rs.getString(2), rs.getString(3)));
            }
        }
        return hasil;
    }

    public void tambah(String nama, String telepon) throws SQLException {
        String n = validasiNama(nama), t = validasiTelepon(telepon);
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO pelanggan(nama,telepon) VALUES(?,?)")) {
            ps.setString(1, n);
            ps.setString(2, t);
            ps.executeUpdate();
        }
    }

    public void ubah(int id, String nama, String telepon) throws SQLException {
        String n = validasiNama(nama), t = validasiTelepon(telepon);
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE pelanggan SET nama=?,telepon=? WHERE id=?")) {
            ps.setString(1, n);
            ps.setString(2, t);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        try (Connection c = DB.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM booking WHERE pelanggan_id=? LIMIT 1")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) throw new AturanBisnisException("Pelanggan memiliki riwayat booking sehingga tidak dapat dihapus.");
                }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id=?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    static String validasiNama(String nama) {
        if (nama == null || nama.isBlank()) throw new AturanBisnisException("Nama pelanggan wajib diisi.");
        String n = nama.trim();
        if (n.length() > 100) throw new AturanBisnisException("Nama pelanggan maksimal 100 karakter.");
        return n;
    }

    static String validasiTelepon(String telepon) {
        String t = telepon == null ? "" : telepon.replaceAll("[\\s-]", "");
        if (!t.matches("\\+?[0-9]{8,15}")) throw new AturanBisnisException("Nomor telepon tidak valid (8-15 digit, boleh diawali +).");
        return t;
    }
}
