package id.booking.view;

import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Jendela utama ArenaGo: sidebar terang berwarna-warni di kiri, halaman di kanan. */
public class MainFrame extends JFrame {
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new Ui.LatarHalaman(pageLayout);
    private final Map<String, Component> pageMap = new LinkedHashMap<>(); // Collection Framework
    private final Map<String, NavButton> navMap = new LinkedHashMap<>(); // Collection Framework

    private static final String[] TIPS = {
            "Cek booking yang belum lunas, biar ga lupa nagih ya!",
            "Klik dua kali slot hijau di Jadwal buat langsung booking.",
            "Slot peak hour harganya beda lho, cek tarif di Beranda.",
            "Pakai kolom cari di Booking buat nemuin pesanan lebih cepat.",
            "Jangan lupa cek lapangan yang lagi maintenance.",
            "Cetak struk biar pelanggan tenang, bukti pembayaran aman!",
            "Laporan harian bisa dipakai buat ngecek pemasukan hari ini."
    };

    public MainFrame(String namaAdmin) {
        super("ArenaGo - Pesan Lapanganmu, Mulai Pertandinganmu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
        Ui.pasangIkon(this);

        BookingPanel booking = new BookingPanel(this);
        JadwalPanel jadwal = new JadwalPanel(this, (lapanganId, tanggal, jam) -> {
            showPage("Booking & Pembayaran"); booking.bukaBookingBaru(lapanganId, tanggal, jam);
        });
        addPage("Overview", new DashboardPanel(namaAdmin));
        addPage("Jadwal Lapangan", jadwal);
        addPage("Booking & Pembayaran", booking);
        addPage("Data Lapangan", new LapanganPanel(this));
        addPage("Data Pelanggan", new PelangganPanel(this));
        addPage("Laporan", new LaporanPanel());

        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, getHeight(), new Color(244, 252, 248)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(15, 60, 80, 22));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(248, 100));
        sidebar.setBorder(new EmptyBorder(20, 14, 16, 14));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // Merek
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(220, 54));
        JLabel logo = new JLabel(Ui.logoIcon(46));
        JPanel teksMerek = new JPanel();
        teksMerek.setOpaque(false);
        teksMerek.setLayout(new BoxLayout(teksMerek, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel("<html><span style='color:#0B2F5C'>Arena</span><span style='color:#21A14D'>Go</span></html>");
        nama.setFont(Ui.font(Font.BOLD, 21));
        JLabel sub = new JLabel("Booking Lapangan");
        sub.setFont(Ui.font(Font.PLAIN, 11));
        sub.setForeground(Ui.MUTED);
        teksMerek.add(nama); teksMerek.add(sub);
        brand.add(logo); brand.add(teksMerek);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(22));

        JLabel navTitle = new JLabel("MENU");
        navTitle.setForeground(new Color(148, 163, 184));
        navTitle.setFont(Ui.font(Font.BOLD, 10));
        navTitle.setBorder(new EmptyBorder(0, 12, 8, 0));
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(navTitle);

        for (String name : pageMap.keySet()) {
            NavButton nav = new NavButton(labelNav(name), ikonNav(name), warnaNav(name));
            nav.setAlignmentX(Component.LEFT_ALIGNMENT);
            nav.addActionListener(e -> showPage(name));
            navMap.put(name, nav);
            sidebar.add(nav);
            sidebar.add(Box.createVerticalStrut(4));
        }
        sidebar.add(Box.createVerticalGlue());

        // Kartu tips harian dengan Bolbi
        JPanel tips = new JPanel(new BorderLayout(8, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(254, 249, 195), getWidth(), getHeight(), new Color(220, 252, 231)));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        tips.setOpaque(false);
        tips.setBorder(new EmptyBorder(10, 8, 10, 12));
        tips.setAlignmentX(Component.LEFT_ALIGNMENT);
        tips.setMaximumSize(new Dimension(220, 96));
        tips.add(new JLabel(Ui.maskot(52, Ui.Mood.WINK)), BorderLayout.WEST);
        String tip = TIPS[LocalDate.now().getDayOfYear() % TIPS.length];
        JLabel tipTeks = new JLabel("<html><b style='color:#0B2F5C'>Tips hari ini</b><br><span style='color:#475569'>" + tip + "</span></html>");
        tipTeks.setFont(Ui.font(Font.PLAIN, 11));
        tips.add(tipTeks, BorderLayout.CENTER);
        sidebar.add(tips);
        sidebar.add(Box.createVerticalStrut(12));

        // Profil admin + keluar
        JPanel profil = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(226, 244, 235));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        profil.setOpaque(false);
        profil.setBorder(new EmptyBorder(9, 10, 9, 8));
        profil.setAlignmentX(Component.LEFT_ALIGNMENT);
        profil.setMaximumSize(new Dimension(220, 62));
        profil.add(new Avatar(namaAdmin), BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel namaLbl = new JLabel(namaAdmin);
        namaLbl.setForeground(Ui.NAVY);
        namaLbl.setFont(Ui.font(Font.BOLD, 13));
        JLabel peran = new JLabel("Admin");
        peran.setForeground(Ui.MUTED);
        peran.setFont(Ui.font(Font.PLAIN, 11));
        info.add(Box.createVerticalGlue()); info.add(namaLbl); info.add(peran); info.add(Box.createVerticalGlue());
        profil.add(info, BorderLayout.CENTER);
        JButton keluar = new JButton(Ui.icon(Ui.Kind.LOGOUT, 18, Ui.MUTED));
        keluar.setToolTipText("Keluar");
        keluar.setFocusPainted(false);
        keluar.setBorder(new EmptyBorder(6, 8, 6, 8));
        keluar.putClientProperty("arena.fill", new Color(255, 255, 255, 0));
        keluar.putClientProperty("arena.border", new Color(255, 255, 255, 0));
        keluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        keluar.addActionListener(e -> {
            if (Ui.konfirmasi(this, "Mau keluar dari ArenaGo?")) { dispose(); new LoginFrame().setVisible(true); }
        });
        profil.add(keluar, BorderLayout.EAST);
        sidebar.add(profil);

        JPanel body = new JPanel(new BorderLayout());
        body.add(sidebar, BorderLayout.WEST);
        body.add(pages, BorderLayout.CENTER);
        setContentPane(body);
        showPage("Overview");
    }

    private String labelNav(String page) {
        return switch (page) {
            case "Overview" -> "Beranda";
            case "Booking & Pembayaran" -> "Booking & Bayar";
            default -> page;
        };
    }

    private Ui.Kind ikonNav(String page) {
        return switch (page) {
            case "Overview" -> Ui.Kind.HOME;
            case "Jadwal Lapangan" -> Ui.Kind.CALENDAR;
            case "Booking & Pembayaran" -> Ui.Kind.TICKET;
            case "Data Lapangan" -> Ui.Kind.COURT;
            case "Data Pelanggan" -> Ui.Kind.PEOPLE;
            default -> Ui.Kind.CHART;
        };
    }

    /** Setiap menu punya warna sendiri supaya sidebar terasa hidup. */
    private Color warnaNav(String page) {
        return switch (page) {
            case "Overview" -> Ui.GREEN;
            case "Jadwal Lapangan" -> Ui.BLUE;
            case "Booking & Pembayaran" -> Ui.ORANGE;
            case "Data Lapangan" -> new Color(13, 148, 136);
            case "Data Pelanggan" -> Ui.CORAL;
            default -> new Color(217, 119, 6);
        };
    }

    private void addPage(String name, Component component) {
        if (component instanceof JComponent jc) jc.setOpaque(false);
        pageMap.put(name, component);
        pages.add(component, name);
    }

    private void showPage(String name) {
        pageLayout.show(pages, name);
        navMap.forEach((k, v) -> v.setActive(k.equals(name)));
        Component c = pageMap.get(name);
        if (c instanceof Ui.Refreshable r) r.refresh();
    }

    /** Item menu: gelembung ikon berwarna + teks; pil gradasi hijau saat aktif. */
    private static final class NavButton extends JButton {
        private final Ui.Kind kind;
        private final Color warna;
        private boolean active;
        private float hover; // 0..1 untuk transisi halus
        private Timer timer;

        NavButton(String teks, Ui.Kind kind, Color warna) {
            super(teks);
            this.kind = kind;
            this.warna = warna;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(220, 48));
            setMaximumSize(new Dimension(220, 48));
            setFont(Ui.font(Font.BOLD, 13));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { geser(1f); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { geser(0f); }
            });
        }

        private void geser(float target) {
            if (timer != null) timer.stop();
            timer = new Timer(16, e -> {
                hover = target > hover ? Math.min(target, hover + 0.2f) : Math.max(target, hover - 0.2f);
                repaint();
                if (hover == target) timer.stop();
            });
            timer.start();
        }

        void setActive(boolean a) { active = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setPaint(new GradientPaint(0, 0, new Color(34, 197, 94), w, h, new Color(13, 148, 136)));
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            } else if (hover > 0) {
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), (int) (28 * hover)));
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            // gelembung ikon
            int d = 34, bx = 8, by = (h - d) / 2;
            g2.setColor(active ? new Color(255, 255, 255, 60) : new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 36));
            g2.fillOval(bx, by, d, d);
            Ui.icon(kind, 18, active ? Color.WHITE : warna).paintIcon(this, g2, bx + 8, by + 8);
            g2.setFont(getFont());
            g2.setColor(active ? Color.WHITE : Ui.NAVY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 54, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Lingkaran berinisial nama admin. */
    private static final class Avatar extends JComponent {
        private final String inisial;
        Avatar(String nama) {
            String n = nama == null ? "" : nama.trim();
            inisial = n.isEmpty() ? "A" : n.substring(0, 1).toUpperCase();
            setPreferredSize(new Dimension(38, 38));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, new Color(34, 197, 94), 38, 38, new Color(13, 148, 136)));
            g2.fillOval(0, 0, 38, 38);
            g2.setColor(Color.WHITE);
            g2.setFont(Ui.font(Font.BOLD, 16));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(inisial, (38 - fm.stringWidth(inisial)) / 2, (38 - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
