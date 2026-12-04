package id.booking.view;

import id.booking.model.BookingRow;
import id.booking.rules.PembatalanPolicy;
import id.booking.service.BookingService;

import javax.swing.*;
import java.awt.*;

/** Dialog pembatalan: menampilkan akibat aturan 24 jam sebelum admin memastikan. */
class BatalDialog extends JDialog {
    private final BookingRow b;
    private final BookingService service = new BookingService();
    private final JCheckBox pengelola = new JCheckBox("Dibatalkan karena pengelola tidak dapat menyediakan lapangan");
    private final JTextArea hasil = new JTextArea(5, 38);
    private final JComboBox<String> metode = new JComboBox<>(new String[]{"CASH", "TRANSFER"});
    private boolean tersimpan = false;

    BatalDialog(Frame induk, BookingRow b) {
        super(induk, "Batalkan Booking #" + b.id(), true);
        this.b = b;
        JPanel f = new JPanel(new BorderLayout(6, 6));
        f.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        f.add(new JLabel("<html>" + b.pelanggan() + " - " + b.lapangan() + "<br>" + b.tanggal() + " " + b.mulai() + "-" + b.selesai()
                + "<br>Sudah dibayar: " + Ui.rp(b.dibayar()) + "</html>"), BorderLayout.NORTH);
        JPanel tengah = new JPanel(new BorderLayout(4, 4));
        tengah.add(pengelola, BorderLayout.NORTH);
        hasil.setEditable(false);
        hasil.setLineWrap(true);
        hasil.setWrapStyleWord(true);
        tengah.add(new JScrollPane(hasil), BorderLayout.CENTER);
        JPanel m = new JPanel(new FlowLayout(FlowLayout.LEFT));
        m.add(new JLabel("Metode refund (jika ada):")); m.add(metode);
        tengah.add(m, BorderLayout.SOUTH);
        f.add(tengah, BorderLayout.CENTER);

        JButton ya = new JButton("Batalkan Booking"), tutup = new JButton("Kembali");
        Ui.styleButton(ya, new Color(254, 226, 226)); Ui.styleButton(tutup, false);
        JPanel t = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        t.add(tutup); t.add(ya);
        add(f, BorderLayout.CENTER);
        add(t, BorderLayout.SOUTH);
        pengelola.addActionListener(e -> hitung());
        tutup.addActionListener(e -> dispose());
        ya.addActionListener(e -> proses());
        pack();
        setLocationRelativeTo(induk);
        hitung();
    }

    private void hitung() {
        try {
            PembatalanPolicy.Hasil h = service.previewBatal(b.id(), pengelola.isSelected());
            hasil.setText(h.penjelasan() + "\n\nRefund: " + Ui.rp(h.jumlahRefund()));
        } catch (Exception ex) {
            hasil.setText(ex.getMessage());
        }
    }

    private void proses() {
        if (!Ui.konfirmasi(this, "Batalkan booking #" + b.id() + "? Tindakan ini tidak dapat diurungkan.")) return;
        try {
            BookingService.HasilBatal h = service.batalkan(b.id(), pengelola.isSelected(), (String) metode.getSelectedItem());
            tersimpan = true;
            Ui.info(this, "Booking dibatalkan. Slot kembali tersedia.\n" + h.penjelasan() + "\nRefund: " + Ui.rp(h.refund()));
            dispose();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    boolean tersimpan() { return tersimpan; }
}
