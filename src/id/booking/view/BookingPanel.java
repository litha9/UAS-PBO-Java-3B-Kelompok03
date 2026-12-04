package id.booking.view;

import id.booking.model.BookingRow;
import id.booking.rules.Waktu;
import id.booking.service.BookingService;
import id.booking.service.BookingService.Filter;
import id.booking.service.StrukService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Daftar booking dengan pencarian/filter, dan aksi: booking baru, bayar, reschedule, batalkan, struk. */
public class BookingPanel extends JPanel implements Ui.Refreshable {
    private final Frame induk;
    private final BookingService service = new BookingService();
    private final DefaultTableModel model = Ui.model("ID", "Lapangan", "Pelanggan", "Tanggal", "Jam", "Total", "Dibayar", "Sisa", "Status", "Pembayaran");
    private final JTable tabel = Ui.tabel(model);
    private final List<BookingRow> data = new ArrayList<>(); // Collection Framework: cache hasil query

    private final JTextField kata = new JTextField(14);
    private final JComboBox<String> fStatus = new JComboBox<>(new String[]{"Semua status", "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED"});
    private final JComboBox<String> fBayar = new JComboBox<>(new String[]{"Semua pembayaran", "BELUM BAYAR", "DP", "LUNAS", "REFUND"});
    private final JCheckBox pakaiTanggal = new JCheckBox("Tanggal pakai:");
    private final Ui.DateField dari = new Ui.DateField(Waktu.today());
    private final Ui.DateField sampai = new Ui.DateField(Waktu.today().plusDays(30));

    BookingPanel(Frame induk) {
        super();
        this.induk = induk;

        JPanel filter = Ui.toolbar();
        JButton cari = new JButton("Cari"), reset = new JButton("Reset");
        Ui.placeholder(kata, "Cari ID, nama, telepon, lapangan...");
        kata.setColumns(20);
        pakaiTanggal.setOpaque(false);
        pakaiTanggal.setFont(Ui.font(Font.PLAIN, 13));
        filter.add(kata);
        filter.add(fStatus); filter.add(fBayar);
        JPanel rentang = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        rentang.setOpaque(false);
        rentang.add(pakaiTanggal); rentang.add(dari); rentang.add(new JLabel("s/d")); rentang.add(sampai);
        filter.add(rentang);
        Ui.styleButton(cari, true); Ui.styleButton(reset, false);
        filter.add(cari); filter.add(reset);

        JPanel aksi = Ui.toolbar();
        JButton baru = new JButton("Booking Baru", Ui.icon(Ui.Kind.PLUS, 16, Color.WHITE)),
                bayar = new JButton("Bayar / Pelunasan"),
                resched = new JButton("Reschedule"), batal = new JButton("Batalkan"), struk = new JButton("Struk");
        baru.setIconTextGap(8);
        Ui.styleButton(baru, true);
        Ui.styleActionButton(bayar, new Color(220, 252, 231));  // hijau muda
        Ui.styleActionButton(resched, new Color(237, 233, 254)); // ungu muda
        Ui.styleActionButton(batal, new Color(254, 226, 226));  // merah muda
        Ui.styleActionButton(struk, new Color(226, 232, 240));  // abu-abu
        for (JButton b : new JButton[]{baru, bayar, resched, batal, struk}) aksi.add(b);

        Ui.susunHalaman(this, Ui.pageHeader("Booking & Pembayaran", "Semua pesanan lapangan ada di sini. Cari, bayar, atau ubah jadwal dengan gampang.", Ui.Kind.TICKET, Ui.ORANGE), filter, aksi);
        Ui.pesanKosong(tabel, "Belum ada booking yang cocok. Yuk bikin booking baru!");
        add(Ui.tableCard(tabel), BorderLayout.CENTER);

        cari.addActionListener(e -> refresh());
        kata.addActionListener(e -> refresh());
        reset.addActionListener(e -> {
            kata.setText(""); fStatus.setSelectedIndex(0); fBayar.setSelectedIndex(0); pakaiTanggal.setSelected(false); refresh();
        });
        baru.addActionListener(e -> bukaBookingBaru(null, null, null));
        bayar.addActionListener(e -> terpilih().ifPresent(b -> {
            if (!b.aktif() && !"COMPLETED".equals(b.statusBooking())) { Ui.info(this, "Booking berstatus " + b.statusBooking() + " tidak dapat menerima pembayaran."); return; }
            if (b.sisa().signum() == 0 && b.dibayar().signum() > 0) { Ui.info(this, "Booking sudah lunas."); return; }
            new BayarDialog(induk, b).setVisible(true);
            refresh();
        }));
        resched.addActionListener(e -> terpilih().ifPresent(b -> {
            if (!b.aktif()) { Ui.info(this, "Hanya booking PENDING/CONFIRMED yang dapat dijadwalkan ulang."); return; }
            RescheduleDialog d = new RescheduleDialog(induk, b);
            d.setVisible(true);
            refresh();
        }));
        batal.addActionListener(e -> terpilih().ifPresent(b -> {
            if (!b.aktif()) { Ui.info(this, "Hanya booking PENDING/CONFIRMED yang dapat dibatalkan."); return; }
            BatalDialog d = new BatalDialog(induk, b);
            d.setVisible(true);
            refresh();
        }));
        struk.addActionListener(e -> terpilih().ifPresent(this::tampilkanStruk));
    }

    void bukaBookingBaru(Integer lapanganId, LocalDate tanggal, Integer jam) {
        BookingDialog d = new BookingDialog(induk, lapanganId, tanggal, jam);
        d.setVisible(true);
        refresh();
    }

    private java.util.Optional<BookingRow> terpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) { Ui.info(this, "Pilih booking pada tabel terlebih dahulu."); return java.util.Optional.empty(); }
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
        try {
            return java.util.Optional.of(service.ambil(id)); // data terbaru dari database
        } catch (Exception ex) {
            Ui.error(this, ex);
            return java.util.Optional.empty();
        }
    }

    private void tampilkanStruk(BookingRow b) {
        try {
            String teks = new StrukService().buat(b.id());
            JTextArea area = new JTextArea(teks, 24, 48);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JDialog d = new JDialog(induk, "Struk Booking #" + b.id(), true);
            JButton cetak = new JButton("Cetak"), simpan = new JButton("Simpan .txt"), pdf = new JButton("Unduh PDF"), tutup = new JButton("Tutup");
            Ui.styleButton(cetak, true); Ui.styleButton(simpan, true); Ui.styleButton(pdf, new Color(29, 166, 128)); Ui.styleButton(tutup, false);
            JPanel t = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            t.add(cetak); t.add(simpan); t.add(pdf); t.add(tutup);
            d.add(new JScrollPane(area), BorderLayout.CENTER);
            d.add(t, BorderLayout.SOUTH);
            cetak.addActionListener(e -> {
                try { area.print(); } catch (Exception ex) { Ui.error(d, ex); }
            });
            simpan.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("struk-booking-" + b.id() + ".txt"));
                if (fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
                    try { Files.writeString(fc.getSelectedFile().toPath(), teks, StandardCharsets.UTF_8); }
                    catch (Exception ex) { Ui.error(d, ex); }
                }
            });
            pdf.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("struk-booking-" + b.id() + ".pdf"));
                if (fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
                    try {
                        File tujuan = fc.getSelectedFile();
                        if (!tujuan.getName().toLowerCase().endsWith(".pdf")) tujuan = new File(tujuan.getParentFile(), tujuan.getName() + ".pdf");
                        new StrukService().simpanPdf(teks, tujuan.toPath());
                        Ui.info(d, "Struk PDF berhasil disimpan.");
                    } catch (Exception ex) { Ui.error(d, ex); }
                }
            });
            tutup.addActionListener(e -> d.dispose());
            d.pack();
            d.setLocationRelativeTo(induk);
            d.setVisible(true);
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    private String statusPembayaranFilter() {
        return switch (fBayar.getSelectedIndex()) {
            case 1 -> "UNPAID";
            case 2 -> "PARTIAL";
            case 3 -> "PAID";
            case 4 -> "REFUNDED";
            default -> null;
        };
    }

    @Override
    public void refresh() {
        try {
            service.selesaikanOtomatis();
            Filter f = new Filter(kata.getText(),
                    fStatus.getSelectedIndex() == 0 ? null : (String) fStatus.getSelectedItem(),
                    statusPembayaranFilter(),
                    pakaiTanggal.isSelected() ? dari.get() : null,
                    pakaiTanggal.isSelected() ? sampai.get() : null);
            data.clear();
            data.addAll(service.cari(f));
            model.setRowCount(0);
            for (BookingRow b : data) {
                model.addRow(new Object[]{b.id(), b.lapangan(), b.pelanggan(), b.tanggal(), b.mulai() + "-" + b.selesai(),
                        Ui.rp(b.total()), Ui.rp(b.dibayar()), Ui.rp(b.sisa()), b.statusBooking(), Ui.labelStatusPembayaran(b.statusPembayaran())});
            }
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }
}
