package id.booking.view;

import id.booking.rules.Waktu;
import id.booking.service.LaporanService;
import id.booking.service.LaporanService.BarisLaporan;
import id.booking.service.LaporanService.Laporan;
import id.booking.service.LaporanService.Rekap;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Laporan harian: rekap penggunaan lapangan berdasarkan tanggal. */
public class LaporanPanel extends JPanel implements Ui.Refreshable {
    private final Ui.DateField tanggal = new Ui.DateField(Waktu.today());
    private final DefaultTableModel model = Ui.model("Lapangan", "Jam", "Kategori", "Harga", "Booking", "Pelanggan", "Status", "Pembayaran");
    private final JTable tabel = Ui.tabel(model);
    private final JTextArea rekap = new JTextArea(6, 40);

    LaporanPanel() {
        super();
        JPanel atas = Ui.toolbar();
        JButton tampil = new JButton("Tampilkan");
        Ui.styleButton(tampil, true);
        atas.add(new JLabel("Tanggal penggunaan")); atas.add(tanggal); atas.add(tampil);
        Ui.susunHalaman(this, Ui.pageHeader("Laporan Harian", "Rekap pemakaian lapangan dan pemasukan per hari.", Ui.Kind.CHART, new Color(217, 119, 6)), atas);
        Ui.pesanKosong(tabel, "Belum ada pemakaian lapangan di tanggal ini.");
        add(Ui.tableCard(tabel), BorderLayout.CENTER);
        rekap.setEditable(false);
        rekap.setOpaque(false);
        rekap.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        rekap.setForeground(Ui.TEXT);
        JPanel rekapKartu = Ui.card();
        JLabel judulRekap = new JLabel("Ringkasan hari ini");
        judulRekap.setFont(Ui.font(Font.BOLD, 14));
        judulRekap.setForeground(Ui.NAVY);
        rekapKartu.add(judulRekap, BorderLayout.NORTH);
        rekapKartu.add(rekap, BorderLayout.CENTER);
        add(rekapKartu, BorderLayout.SOUTH);
        tampil.addActionListener(e -> refresh());
        tanggal.addChangeListener(e -> refresh());
    }

    @Override
    public void refresh() {
        try {
            Laporan l = new LaporanService().harian(tanggal.get());
            model.setRowCount(0);
            for (BarisLaporan b : l.baris()) {
                model.addRow(new Object[]{b.lapangan(), b.mulai() + "-" + b.selesai(), b.kategori(), Ui.rp(b.harga()),
                        "#" + b.bookingId(), b.pelanggan(), b.statusBooking(), Ui.labelStatusPembayaran(b.statusPembayaran())});
            }
            Rekap r = l.rekap();
            rekap.setText("REKAP " + l.tanggal() + "\n"
                    + "Jumlah booking          : " + r.jumlahBooking() + "\n"
                    + "Slot terpakai           : " + r.slotTerpakai() + " dari " + r.kapasitasSlot()
                    + String.format(" (%.1f%%)", r.okupansi()) + "\n"
                    + "Nilai tarif slot        : " + Ui.rp(r.nilaiTarif()) + "\n"
                    + "Pembayaran diterima     : " + Ui.rp(r.pembayaranMasuk()) + " (refund " + Ui.rp(r.refund()) + ", bersih " + Ui.rp(r.pendapatanBersih()) + ")");
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }
}
