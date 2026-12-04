package id.booking.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Koneksi JDBC ke MySQL (XAMPP). Konfigurasi dibaca dari file db.properties
 * di folder kerja (salin dari db.properties.example). File db.properties
 * tidak boleh diunggah ke GitHub.
 */
public final class DB {

    /** Pekerjaan database yang dijalankan di dalam satu transaksi. */
    @FunctionalInterface
    public interface Work<T> {
        T run(Connection c) throws SQLException;
    }

    private static Properties props;

    private DB() {}

    private static synchronized Properties config() {
        if (props == null) {
            Path path = Path.of(System.getProperty("db.config", "db.properties"));
            if (!Files.exists(path)) {
                throw new IllegalStateException("File konfigurasi database tidak ditemukan: "
                        + path.toAbsolutePath()
                        + "\nSalin db.properties.example menjadi db.properties lalu isi port, user, dan password MySQL XAMPP Anda.");
            }
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(path)) {
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca " + path + ": " + e.getMessage(), e);
            }
            props = p;
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        Properties p = config();
        String url = "jdbc:mysql://" + p.getProperty("db.host", "localhost")
                + ":" + p.getProperty("db.port", "3306")
                + "/" + p.getProperty("db.name", "booking_lapangan")
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
        return DriverManager.getConnection(url, p.getProperty("db.user", "root"), p.getProperty("db.password", ""));
    }

    /** Menjalankan work dalam satu transaksi: commit jika sukses, rollback jika gagal. */
    public static <T> T tx(Work<T> work) throws SQLException {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
