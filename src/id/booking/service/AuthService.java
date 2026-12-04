package id.booking.service;

import id.booking.config.DB;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Optional;

/** Autentikasi admin. Password disimpan sebagai hash SHA-256 (hex), bukan teks biasa. */
public class AuthService {

    public static String hash(String password) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** @return nama lengkap admin jika login berhasil, kosong jika username/password salah */
    public Optional<String> login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) return Optional.empty();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT password_hash,nama_lengkap FROM admin WHERE username=?")) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                boolean cocok = MessageDigest.isEqual(
                        rs.getString(1).getBytes(StandardCharsets.UTF_8), hash(password).getBytes(StandardCharsets.UTF_8));
                return cocok ? Optional.of(rs.getString(2)) : Optional.empty();
            }
        }
    }
}
