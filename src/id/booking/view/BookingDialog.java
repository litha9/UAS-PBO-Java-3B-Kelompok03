package id.booking.view;

import id.booking.model.Lapangan;
import id.booking.model.Pelanggan;
import id.booking.rules.OperasionalRules;
import id.booking.rules.PembayaranRules;
import id.booking.rules.TarifService.SlotHarga;
import id.booking.rules.Waktu;
import id.booking.service.BookingService;
import id.booking.service.BookingService.PilihanBayar;
import id.booking.service.LapanganService;
import id.booking.service.PelangganService;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Dialog booking baru dengan pencarian pelanggan dan pembayaran minimal DP. */
class BookingDialog extends JDialog {
    private final JComboBox<Lapangan> lapangan = new JComboBox<>();
    private final JTextField cariPelanggan = new JTextField(24);
    private final DefaultListModel<Pelanggan> hasilPelanggan = new DefaultListModel<>();
    private final JList<Pelanggan> daftarPelanggan = new JList<>(hasilPelanggan);
    private final JLabel statusPelanggan = new JLabel("Ketik nama pelanggan untuk mencari.");
    private final Ui.DateField tanggal = new Ui.DateField(Waktu.today());
    private final JComboBox<String> mulai = new JComboBox<>(Ui.jamMulaiPilihan());
    private final JSpinner durasi = new JSpinner(new SpinnerNumberModel(1, 1, OperasionalRules.JUMLAH_SLOT_PER_HARI, 1));
    private final JComboBox<String> bayar = new JComboBox<>(new String[]{"DP 50%", "Full Payment"});
    private final JComboBox<String> metode = new JComboBox<>(new String[]{"CASH", "TRANSFER"});
    private final JLabel rekening = new JLabel(Ui.INFO_REKENING_DUMMY);
    private final JTextArea pratinjau = new JTextArea(7, 36);
    private final JButton simpan = new JButton("Konfirmasi & Simpan Booking");
    private Pelanggan pelangganTerpilih;
    private boolean mengisiPilihan = false;
    private boolean tersimpan = false;

    BookingDialog(Frame induk, Integer lapanganId, LocalDate tgl, Integer jam) {
        super(induk, "Booking Baru", true);
        try {
            for (Lapangan l : new LapanganService().aktif()) lapangan.addItem(l);
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
        if (lapanganId != null) {
            for (int i = 0; i < lapangan.getItemCount(); i++) {
                if (lapangan.getItemAt(i).getId() == lapanganId) lapangan.setSelectedIndex(i);
            }
        }
        if (tgl != null) tanggal.set(tgl);
        if (jam != null) mulai.setSelectedIndex(jam - OperasionalRules.JAM_BUKA);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 7, 6, 7);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        tambahBaris(form, g, 0, "Lapangan", lapangan);

        JPanel pelangganPanel = new JPanel(new BorderLayout(5, 5));
        pelangganPanel.setOpaque(false);
        pelangganPanel.add(cariPelanggan, BorderLayout.NORTH);
        daftarPelanggan.setVisibleRowCount(3);
        daftarPelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        daftarPelanggan.setFont(Ui.font(Font.PLAIN, 12));
        JScrollPane daftarScroll = new JScrollPane(daftarPelanggan);
        daftarScroll.setPreferredSize(new Dimension(320, 76));
        pelangganPanel.add(daftarScroll, BorderLayout.CENTER);
        statusPelanggan.setFont(Ui.font(Font.PLAIN, 11));
        statusPelanggan.setForeground(Ui.MUTED);
        pelangganPanel.add(statusPelanggan, BorderLayout.SOUTH);
        tambahBaris(form, g, 1, "Cari Pelanggan", pelangganPanel);
        tambahBaris(form, g, 2, "Tanggal", tanggal);
        tambahBaris(form, g, 3, "Jam mulai", mulai);
        tambahBaris(form, g, 4, "Durasi (jam)", durasi);
        tambahBaris(form, g, 5, "Pembayaran awal", bayar);
        tambahBaris(form, g, 6, "Metode pembayaran", metode);

        rekening.setText("<html><div style='width:360px'>BCA (SIMULASI) &nbsp;•&nbsp; 1234567890<br>Atas nama: ARENAGO BOOKING (DUMMY)</div></html>");
        rekening.setFont(Ui.font(Font.BOLD, 12));
        rekening.setForeground(new Color(37, 99, 155));
        rekening.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 218, 244)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        tambahBaris(form, g, 7, "Rekening transfer", rekening);

        pratinjau.setEditable(false);
        pratinjau.setLineWrap(true);
        pratinjau.setWrapStyleWord(true);
        pratinjau.setFont(new Font("Consolas", Font.PLAIN, 13));
        pratinjau.setBackground(new Color(246, 248, 252));
        pratinjau.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
        JScrollPane rincianScroll = new JScrollPane(pratinjau);
        rincianScroll.setPreferredSize(new Dimension(520, 165));
        rincianScroll.setMinimumSize(new Dimension(320, 120));
        rincianScroll.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        rincianScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        g.gridx = 0; g.gridy = 8; g.gridwidth = 2; g.weightx = 1; g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        form.add(rincianScroll, g);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        tombol.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        JButton batal = new JButton("Batal");
        Ui.styleButton(batal, new Color(108, 117, 125));
        Ui.styleButton(simpan, new Color(29, 150, 112));
        tombol.add(batal);
        tombol.add(simpan);
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        formScroll.getViewport().setBackground(Color.WHITE);
        formScroll.getVerticalScrollBar().setUnitIncrement(18);
        add(formScroll, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        cariPelanggan.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { cari(); }
            public void removeUpdate(DocumentEvent e) { cari(); }
            public void changedUpdate(DocumentEvent e) { cari(); }
        });
        daftarPelanggan.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() >= 1 && daftarPelanggan.getSelectedValue() != null) pilihPelanggan(daftarPelanggan.getSelectedValue());
            }
        });
        metode.addActionListener(e -> {
            rekening.setVisible("TRANSFER".equals(metode.getSelectedItem()));
            form.revalidate();
            form.repaint();
        });
        rekening.setVisible(false);
        lapangan.addActionListener(e -> perbaruiPratinjau());
        tanggal.addChangeListener(e -> perbaruiPratinjau());
        mulai.addActionListener(e -> perbaruiPratinjau());
        durasi.addChangeListener(e -> perbaruiPratinjau());
        bayar.addActionListener(e -> perbaruiPratinjau());
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());

        setSize(new Dimension(700, 720));
        setMinimumSize(new Dimension(620, 620));
        setLocationRelativeTo(induk);
        perbaruiPratinjau();
    }

    private void tambahBaris(JPanel panel, GridBagConstraints g, int baris, String label, Component isi) {
        g.gridy = baris;
        g.gridx = 0;
        g.weightx = 0;
        panel.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(isi, g);
    }

    private void cari() {
        if (mengisiPilihan) return;
        pelangganTerpilih = null;
        String kata = cariPelanggan.getText().trim();
        hasilPelanggan.clear();
        if (kata.isEmpty()) {
            statusPelanggan.setText("Ketik nama pelanggan untuk mencari.");
            statusPelanggan.setForeground(Ui.MUTED);
            perbaruiPratinjau();
            return;
        }
        try {
            List<Pelanggan> hasil = new PelangganService().cari(kata);
            for (Pelanggan p : hasil) hasilPelanggan.addElement(p);
            if (hasil.isEmpty()) {
                statusPelanggan.setText("Nama tidak terdaftar. Tambahkan pelanggan melalui menu Data Pelanggan.");
                statusPelanggan.setForeground(new Color(190, 55, 65));
            } else {
                statusPelanggan.setText(hasil.size() + " pelanggan ditemukan — klik nama yang sesuai.");
                statusPelanggan.setForeground(new Color(29, 130, 95));
            }
        } catch (Exception ex) {
            statusPelanggan.setText("Gagal mencari pelanggan: " + ex.getMessage());
            statusPelanggan.setForeground(new Color(190, 55, 65));
        }
        perbaruiPratinjau();
    }

    private void pilihPelanggan(Pelanggan p) {
        pelangganTerpilih = p;
        mengisiPilihan = true;
        cariPelanggan.setText(p.nama());
        mengisiPilihan = false;
        hasilPelanggan.clear();
        statusPelanggan.setText("✓ Pelanggan dipilih: " + p.nama() + " (" + p.telepon() + ")");
        statusPelanggan.setForeground(new Color(29, 130, 95));
        perbaruiPratinjau();
    }

    private int jam() { return Ui.jamDari(mulai.getSelectedItem()); }
    private int lama() { return (Integer) durasi.getValue(); }

    private void perbaruiPratinjau() {
        Lapangan l = (Lapangan) lapangan.getSelectedItem();
        simpan.setEnabled(false);
        if (l == null) {
            pratinjau.setText("Belum ada lapangan aktif.");
            return;
        }
        try {
            LocalDate tgl = tanggal.get();
            OperasionalRules.validasi(tgl, jam(), lama(), Waktu.now());
            List<SlotHarga> slots = l.hitungTarif(tgl, jam(), lama());
            StringBuilder sb = new StringBuilder("RINCIAN BOOKING\n");
            for (SlotHarga s : slots) {
                sb.append(String.format("%02d.00–%02d.00  %-10s %s%n",
                        s.jamMulai(), s.jamSelesai(), s.kategori(), Ui.rp(s.harga())));
            }
            BigDecimal total = l.totalTarif(tgl, jam(), lama());
            sb.append("------------------------------------------\n");
            sb.append("Total tagihan : ").append(Ui.rp(total)).append('\n');
            sb.append("DP minimal 50%: ").append(Ui.rp(PembayaranRules.dp(total))).append('\n');
            sb.append("Sisa setelah DP: ").append(Ui.rp(total.subtract(PembayaranRules.dp(total))));
            pratinjau.setText(sb.toString());
            simpan.setEnabled(pelangganTerpilih != null);
        } catch (Exception ex) {
            pratinjau.setText("JADWAL TIDAK VALID\n" + ex.getMessage());
        }
    }

    private void simpan() {
        if (pelangganTerpilih == null) {
            Ui.info(this, "Pilih pelanggan terdaftar dari hasil pencarian terlebih dahulu.");
            return;
        }
        try {
            Lapangan l = (Lapangan) lapangan.getSelectedItem();
            PilihanBayar pilihan = bayar.getSelectedIndex() == 0 ? PilihanBayar.DP : PilihanBayar.FULL;
            BookingService.HasilBuat h = new BookingService().buat(l.getId(), pelangganTerpilih.id(),
                    tanggal.get(), jam(), lama(), pilihan, (String) metode.getSelectedItem());
            tersimpan = true;
            Ui.info(this, "Booking #" + h.id() + " berhasil dikonfirmasi.\nTotal: " + Ui.rp(h.total())
                    + "\nDibayar: " + Ui.rp(h.dibayar())
                    + "\nSisa: " + Ui.rp(h.total().subtract(h.dibayar())));
            dispose();
        } catch (Exception ex) {
            Ui.error(this, ex);
            perbaruiPratinjau();
        }
    }

    boolean tersimpan() { return tersimpan; }
}
