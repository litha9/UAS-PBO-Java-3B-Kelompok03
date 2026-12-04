package id.booking;

import id.booking.view.LoginFrame;
import id.booking.view.Ui;
import javax.swing.*;

/**
 * Titik masuk aplikasi desktop Sistem Booking Lapangan (Java Swing + MySQL via JDBC).
 * Dijalankan oleh admin/operator; pelanggan tidak memakai aplikasi secara langsung.
 */

public class App {
    public static void main(String[] args) {
        Ui.installTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
