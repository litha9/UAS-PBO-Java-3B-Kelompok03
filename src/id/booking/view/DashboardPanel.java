package id.booking.view;

import id.booking.rules.Waktu;
import id.booking.service.BookingService;
import id.booking.service.LaporanService;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Beranda: sapaan ramah, banner dengan Bolbi, dan kartu ringkasan yang "menghitung naik". */
public class DashboardPanel extends JPanel implements Ui.Refreshable {
    private final JLabel sapa = new JLabel();
    private final JPanel kartu = new JPanel(new GridLayout(0, 3, 14, 6));
    private final LaporanService laporan = new LaporanService();
    private final String namaAdmin;

    public DashboardPanel(String namaAdmin) {
        super(new BorderLayout(0, 12));
        this.namaAdmin = namaAdmin == null || namaAdmin.isBlank() ? "Admin" : namaAdmin;
        setOpaque(false);
        setBorder(new EmptyBorder(22, 26, 24, 26));

        sapa.setFont(Ui.font(Font.BOLD, 26));
        sapa.setForeground(Ui.NAVY);
        JLabel sub = new JLabel("Ini ringkasan lapangan kamu hari ini. Semangat ya!");
        sub.setFont(Ui.font(Font.PLAIN, 13));
        sub.setForeground(Ui.MUTED);
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        sapa.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleBlock.add(sapa);
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(sub);

        JButton muat = new JButton("Refresh", Ui.icon(Ui.Kind.REFRESH, 16, Ui.NAVY));
        Ui.styleButton(muat, false);
        muat.setIconTextGap(8);
        muat.addActionListener(e -> refresh());
        JLabel tgl = new JLabel(Waktu.today().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        tgl.setFont(Ui.font(Font.BOLD, 12));
        tgl.setForeground(Ui.GREEN_DARK);
        tgl.setBorder(new EmptyBorder(7, 14, 7, 14));
        JPanel chipTanggal = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(220, 252, 231));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
            }
        };
        chipTanggal.setOpaque(false);
        chipTanggal.add(tgl);

        JPanel utara = new JPanel(new BorderLayout(12, 0));
        utara.setOpaque(false);
        utara.add(titleBlock, BorderLayout.WEST);
        JPanel kananAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        kananAtas.setOpaque(false);
        kananAtas.add(chipTanggal);
        kananAtas.add(muat);
        utara.add(kananAtas, BorderLayout.EAST);
        add(utara, BorderLayout.NORTH);

        kartu.setOpaque(false);

        JPanel isiHalaman = new JPanel();
        isiHalaman.setOpaque(false);
        isiHalaman.setLayout(new BoxLayout(isiHalaman, BoxLayout.Y_AXIS));
        isiHalaman.setBorder(new EmptyBorder(0, 0, 0, 14));
        JPanel banner = new BannerLapangan();
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setPreferredSize(new Dimension(600, 156));
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 156));
        isiHalaman.add(banner);
        isiHalaman.add(Box.createVerticalStrut(14));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        isiHalaman.add(kartu);
        isiHalaman.add(Box.createVerticalStrut(10));
        JPanel info = buatInfoOperasional();
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setPreferredSize(new Dimension(600, 274));
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 274));
        isiHalaman.add(info);
        isiHalaman.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(isiHalaman);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);
    }

    private String salamWaktu() {
        int jam = Waktu.now().getHour();
        if (jam < 11) return "Selamat pagi";
        if (jam < 15) return "Selamat siang";
        if (jam < 18) return "Selamat sore";
        return "Selamat malam";
    }

    private JPanel buatInfoOperasional() {
        JPanel info = Ui.card();
        info.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Info jam buka & tarif");
        title.setFont(Ui.font(Font.BOLD, 16));
        title.setForeground(Ui.NAVY);
        info.add(title, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(12, 10));
        isi.setOpaque(false);

        JPanel aturan = new JPanel(new GridLayout(1, 4, 14, 0));
        aturan.setOpaque(false);
        aturan.add(labelAturan("JAM OPERASIONAL", "08.00 – 23.00 setiap hari"));
        aturan.add(labelAturan("DURASI PEMESANAN", "Per slot 1 jam"));
        aturan.add(labelAturan("BATAS BOOKING", "Maksimal 30 hari ke depan"));
        aturan.add(labelAturan("KONFIRMASI", "Minimal DP 50%"));
        isi.add(aturan, BorderLayout.NORTH);

        String[] kolom = {"Jenis Lapangan", "Tarif Reguler", "Peak Hour", "Weekend"};
        Object[][] data = {
                {"BADMINTON", "Rp50.000", "Rp65.000", "Rp70.000"},
                {"FUTSAL", "Rp100.000", "Rp130.000", "Rp135.000"}
        };
        JTable tarif = Ui.tabel(new DefaultTableModel(data, kolom) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        tarif.setRowHeight(36);
        isi.add(Ui.tableCard(tarif), BorderLayout.CENTER);

        isi.add(Ui.catatan("Bayar pakai CASH atau TRANSFER. Pelunasan dilakukan sebelum lapangan dipakai."), BorderLayout.SOUTH);
        info.add(isi, BorderLayout.CENTER);
        return info;
    }

    private JPanel labelAturan(String judulAturan, String nilai) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel a = new JLabel(judulAturan);
        a.setFont(Ui.font(Font.BOLD, 10));
        a.setForeground(Ui.MUTED);
        JLabel b = new JLabel(nilai);
        b.setFont(Ui.font(Font.BOLD, 13));
        b.setForeground(Ui.TEXT);
        a.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(a);
        p.add(Box.createVerticalStrut(2));
        p.add(b);
        return p;
    }

    /** Kartu ringkasan berlatar pastel: gelembung ikon, angka besar yang menghitung naik, keterangan. */
    private void tambahKartu(String label, String nilai, Color aksen, Ui.Kind ikon, String keterangan) {
        Color tint = new Color(
                (int) (aksen.getRed() * 0.10 + 255 * 0.90),
                (int) (aksen.getGreen() * 0.10 + 255 * 0.90),
                (int) (aksen.getBlue() * 0.10 + 255 * 0.90));
        Ui.Card p = Ui.cardWarna(tint);
        p.setPreferredSize(new Dimension(260, 122));

        JLabel lingkaran = new JLabel(Ui.icon(ikon, 24, Color.WHITE), SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, aksen.brighter(), getWidth(), getHeight(), aksen));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lingkaran.setPreferredSize(new Dimension(52, 52));
        JPanel kiriIkon = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiriIkon.setOpaque(false);
        kiriIkon.add(lingkaran);

        JLabel l = new JLabel(label);
        l.setFont(Ui.font(Font.BOLD, 10));
        l.setForeground(Ui.MUTED);
        Ui.AngkaAnimasi n = new Ui.AngkaAnimasi();
        n.setFont(Ui.font(Font.BOLD, 24));
        n.setForeground(Ui.NAVY);
        n.setNilai(nilai);
        JLabel k = new JLabel(keterangan);
        k.setFont(Ui.font(Font.PLAIN, 11));
        k.setForeground(Ui.MUTED);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(l); teks.add(n); teks.add(k);

        p.add(kiriIkon, BorderLayout.WEST);
        p.add(teks, BorderLayout.CENTER);
        kartu.add(p);
    }

    @Override public void refresh() {
        try {
            new BookingService().selesaikanOtomatis();
            LaporanService.Ringkasan r = laporan.ringkasan(Waktu.today());
            sapa.setText(salamWaktu() + ", " + namaAdmin + "!");
            kartu.removeAll();
            tambahKartu("BOOKING HARI INI", String.valueOf(r.hariIni().jumlahBooking()), Ui.BLUE, Ui.Kind.CALENDAR,
                    "Total transaksi hari ini");
            tambahKartu("SLOT TERPAKAI", r.hariIni().slotTerpakai() + " / " + r.hariIni().kapasitasSlot(),
                    new Color(13, 148, 136), Ui.Kind.CLOCK, String.format("Okupansi %.0f%%", r.hariIni().okupansi()));
            tambahKartu("PENDAPATAN BERSIH", Ui.rp(r.hariIni().pendapatanBersih()),
                    Ui.GRAPE, Ui.Kind.COIN, "Pembayaran bersih hari ini");
            tambahKartu("LAPANGAN AKTIF", String.valueOf(r.lapanganAktif()),
                    Ui.GREEN, Ui.Kind.COURT, "Siap menerima booking");
            tambahKartu("MAINTENANCE", String.valueOf(r.lapanganMaintenance()),
                    new Color(217, 119, 6), Ui.Kind.GEAR, "Lapangan lagi diperbaiki");
            tambahKartu("BELUM LUNAS", String.valueOf(r.bookingBelumLunas()),
                    new Color(220, 38, 38), Ui.Kind.ALERT, "Sisa tagihan " + Ui.rp(r.totalSisaTagihan()));
            kartu.revalidate();
            kartu.repaint();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    /** Banner hijau segar: teks sapaan di kiri, Bolbi yang melompat di kanan. */
    private class BannerLapangan extends JPanel {
        BannerLapangan() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel kananBolbi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 0));
            kananBolbi.setOpaque(false);
            kananBolbi.add(new Ui.MaskotAnimasi(150, Ui.Mood.HAPPY));
            add(kananBolbi, BorderLayout.EAST);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.clip(new RoundRectangle2D.Float(0, 0, w, h, 26, 26));
            g.setPaint(new GradientPaint(0, 0, new Color(34, 197, 94), w, h, new Color(13, 148, 136)));
            g.fillRect(0, 0, w, h);
            // gelembung dekoratif
            g.setColor(new Color(255, 255, 255, 30)); g.fillOval(w - 260, -70, 260, 260);
            g.setColor(new Color(250, 204, 21, 70)); g.fillOval(w / 2 - 20, h - 50, 90, 90);
            g.setColor(new Color(255, 255, 255, 24)); g.fillOval(-40, h - 70, 140, 140);
            g.setColor(new Color(251, 113, 133, 80)); g.fillOval(w / 2 + 120, 18, 26, 26);
            g.setColor(new Color(255, 255, 255, 50)); g.setStroke(new BasicStroke(3f));
            g.drawLine(0, h - 24, w, h - 24);
            g.setColor(Color.WHITE); g.setFont(Ui.font(Font.BOLD, 24));
            g.drawString("Yuk, atur lapangan & mulai pertandingan!", 30, 70);
            g.setFont(Ui.font(Font.PLAIN, 14)); g.setColor(new Color(236, 253, 245));
            g.drawString("Jadwal, booking, dan info lapangan ada di satu tempat.", 31, 100);
            g.dispose();
        }
    }
}
