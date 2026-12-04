package id.booking;

import id.booking.config.DB;
import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection conn = DB.getConnection()) {

            System.out.println("KONEKSI MYSQL BERHASIL!");
            System.out.println("Database: " + conn.getCatalog());

        } catch (Exception e) {

            System.out.println("KONEKSI MYSQL GAGAL!");
            e.printStackTrace();

        }
    }
}