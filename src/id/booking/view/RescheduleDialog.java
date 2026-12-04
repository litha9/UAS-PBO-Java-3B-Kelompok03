package id.booking.view;

import id.booking.model.BookingRow;
import id.booking.model.Lapangan;
import id.booking.rules.Waktu;
import id.booking.service.BookingService;
import id.booking.service.LapanganService;
import java.awt.*;
import javax.swing.*;

/** Dialog jadwal ulang: durasi tetap, tanggal/jam/lapangan baru. Total dihitung ulang oleh sistem. */
class RescheduleDialog extends JDialog {
    private final BookingRow b;
    private final JComboBox<Lapangan> lapangan = new JComboBox<>();
    private final Ui.DateField tanggal;
    private final JComboBox<String> mulai = new JComboBox<>(Ui.jamMulaiPilihan());
    private boolean tersimpan = false;

    RescheduleDialog(Frame induk, BookingRow b) {
        super(induk, "Reschedule Booking #" + b.id(), true);
        this.b = b;
        tanggal = new Ui.DateField(b.tanggal().isBefore(Waktu.today()) ? Waktu.today() : b.tanggal());
        try {
            for (Lapangan l : new LapanganService().aktif()) {
                lapangan.addItem(l);
                if (l.getId() == b.lapanganId()) lapangan.setSelectedItem(l);
            }
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
        mulai.setSelectedIndex(b.mulai().getHour() - 8);

        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        f.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        f.add(new JLabel("Jadwal saat ini")); f.add(new JLabel(b.tanggal() + " " + b.mulai() + "-" + b.selesai() + " (" + b.lapangan() + ")"));
        f.add(new JLabel("Durasi")); f.add(new JLabel(b.durasi() + " jam (tetap)"));
        f.add(new JLabel("Lapangan baru")); f.add(lapangan);
        f.add(new JLabel("Tanggal baru")); f.add(tanggal);
        f.add(new JLabel("Jam mulai baru")); f.add(mulai);
        JButton simpan = new JButton("Simpan Jadwal Baru"), batal = new JButton("Batal");
        Ui.styleButton(simpan, true); Ui.styleButton(batal, false);
        JPanel t = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        t.add(batal); t.add(simpan);
        add(f, BorderLayout.CENTER);
        add(t, BorderLayout.SOUTH);
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());
        pack();
        setLocationRelativeTo(induk);
    }

    private void simpan() {
        try {
            Lapangan l = (Lapangan) lapangan.getSelectedItem();
            BookingService.HasilReschedule h = new BookingService().reschedule(b.id(), l.getId(), tanggal.get(), Ui.jamDari(mulai.getSelectedItem()));
            tersimpan = true;
            String selisih = h.selisih().signum() == 0 ? "tidak ada perbedaan harga"
                    : (h.selisih().signum() > 0 ? "tambahan tagihan " : "tagihan berkurang ") + Ui.rp(h.selisih().abs());
            String sisa = h.totalBaru().subtract(h.dibayar()).signum() >= 0
                    ? "Sisa tagihan: " + Ui.rp(h.totalBaru().subtract(h.dibayar()))
                    : "Kelebihan bayar: " + Ui.rp(h.dibayar().subtract(h.totalBaru())) + " (perlu diselesaikan secara manual)";
            Ui.info(this, "Jadwal berhasil diubah.\nTotal lama: " + Ui.rp(h.totalLama()) + "\nTotal baru: " + Ui.rp(h.totalBaru())
                    + " (" + selisih + ")\nStatus pembayaran: " + h.statusPembayaran() + "\n" + sisa);
            dispose();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    boolean tersimpan() { return tersimpan; }
}
