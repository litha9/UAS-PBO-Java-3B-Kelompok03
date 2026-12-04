package id.booking.view;

import id.booking.rules.AturanBisnisException;
import id.booking.service.StrukService;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import javax.swing.text.JTextComponent;

/**
 * Utilitas tampilan dan tema ArenaGo.
 * Semua komponen Swing dibuat lebih "santai": sudut membulat, warna lembut, hover, dan ikon vektor.
 * Hanya memakai Swing murni (tanpa library tambahan).
 */
public final class Ui {
    // Palet mengikuti logo ArenaGo: navy + hijau lapangan.
    static final Color NAVY = new Color(11, 47, 92);
    static final Color NAVY_LIGHT = new Color(24, 70, 128);
    static final Color BLUE = new Color(37, 99, 235);
    static final Color BLUE_DARK = new Color(29, 78, 190);
    static final Color GREEN = new Color(33, 161, 77);
    static final Color GREEN_DARK = new Color(24, 128, 60);
    static final Color GREEN_SOFT = new Color(226, 245, 232);
    static final Color SUN = new Color(250, 204, 21);
    static final Color CORAL = new Color(251, 113, 133);
    static final Color SKY = new Color(56, 189, 248);
    static final Color GRAPE = new Color(139, 92, 246);
    static final Color ORANGE = new Color(249, 115, 22);
    static final Color LAVENDER = new Color(220, 252, 231); // warna baris terpilih (mint)
    static final Color MINT = new Color(218, 245, 235);
    static final Color BG = new Color(240, 249, 246);
    static final Color TEXT = new Color(30, 41, 59);
    static final Color MUTED = new Color(100, 116, 139);
    static final Color BORDER = new Color(226, 232, 240);
    static final Color ZEBRA = new Color(246, 252, 249);
    static final String INFO_REKENING_DUMMY = "BCA (SIMULASI)  •  1234567890  •  ARENAGO BOOKING (DUMMY)";

    private static final String FAMILY = pilihFont();
    private static Font poppinsReguler, poppinsTebal, poppinsMedium;
    static {
        try {
            poppinsReguler = muatFont("Poppins-Regular.ttf");
            poppinsMedium = muatFont("Poppins-Medium.ttf");
            poppinsTebal = muatFont("Poppins-Bold.ttf");
        } catch (Exception | Error e) { poppinsReguler = poppinsMedium = poppinsTebal = null; }
    }

    private Ui() {}

    interface Refreshable { void refresh(); }

    // ------------------------------------------------------------------ font & ikon aplikasi

    private static Font muatFont(String nama) throws Exception {
        java.io.InputStream cp = Ui.class.getResourceAsStream("/id/booking/fonts/" + nama);
        if (cp == null) {
            java.io.File f = new java.io.File("resources/id/booking/fonts/" + nama);
            if (!f.isFile()) throw new java.io.FileNotFoundException(nama);
            cp = new java.io.FileInputStream(f);
        }
        try (java.io.InputStream in = cp) {
            Font f = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        }
    }

    private static String pilihFont() { // Collection Framework
        java.util.Set<String> ada = new java.util.HashSet<>(
                java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Noto Sans", "Ubuntu", "DejaVu Sans"})
            if (ada.contains(f)) return f;
        return Font.SANS_SERIF;
    }

    /** Font ramah (Poppins, ikut terbundel di folder resources); cadangan: font sistem. */
    static Font font(int style, int size) {
        if (poppinsReguler != null) {
            Font dasar = (style & Font.BOLD) != 0 ? poppinsTebal : poppinsReguler;
            return dasar.deriveFont(Font.PLAIN, size * 0.9f);
        }
        return new Font(FAMILY, style, size);
    }

    /** Ikon aplikasi (beberapa ukuran supaya tajam di title bar, taskbar, dan Alt+Tab). */
    static List<Image> appIcons() {
        List<Image> hasil = new ArrayList<>();
        for (String nama : new String[]{"arenago-icon-16.png", "arenago-icon-32.png", "arenago-icon-48.png",
                "arenago-icon-64.png", "arenago-icon-128.png", "arenago-icon-256.png", "arenago-icon.png"}) {
            Image im = muatGambar(nama);
            if (im != null) hasil.add(im);
        }
        return hasil;
    }

    /** Pasang ikon ArenaGo ke sebuah jendela (menggantikan ikon cangkir kopi Java). */
    static void pasangIkon(Window w) {
        List<Image> ikon = appIcons();
        if (!ikon.isEmpty()) w.setIconImages(ikon);
    }

    /** Ikon dockbar/taskbar level aplikasi (macOS dan beberapa desktop Linux). */
    static void pasangIkonAplikasi() {
        try {
            Image im = muatGambar("arenago-icon-256.png");
            if (im != null && Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE))
                Taskbar.getTaskbar().setIconImage(im);
        } catch (Exception | Error ignored) { /* tidak fatal */ }
    }

    static Image muatGambar(String nama) {
        // 1) dari classpath (kalau folder resources dikenali sebagai source path)
        URL u = Ui.class.getResource("/id/booking/" + nama);
        if (u != null) return new ImageIcon(u).getImage();
        // 2) cadangan: langsung dari folder project (VS Code menjalankan dengan cwd = folder project)
        for (String dasar : new String[]{"resources/id/booking/", "../resources/id/booking/"}) {
            java.io.File f = new java.io.File(dasar + nama);
            if (f.isFile()) return new ImageIcon(f.getPath()).getImage();
        }
        return null;
    }

    static ImageIcon logoIcon(int ukuran) {
        Image im = muatGambar("arenago-icon.png");
        if (im == null) return null;
        return new ImageIcon(im.getScaledInstance(ukuran, ukuran, Image.SCALE_SMOOTH));
    }

    // ------------------------------------------------------------------ tema

    public static void installTheme() {
        try { UIManager.setLookAndFeel(new javax.swing.plaf.metal.MetalLookAndFeel()); } catch (Exception ignored) {}
        // Komponen kustom (sudut membulat, hover, fokus hijau)
        UIManager.put("ButtonUI", SoftButtonUI.class.getName());
        UIManager.put("TextFieldUI", SoftTextFieldUI.class.getName());
        UIManager.put("PasswordFieldUI", SoftPasswordFieldUI.class.getName());
        UIManager.put("ComboBoxUI", SoftComboBoxUI.class.getName());
        UIManager.put("ScrollBarUI", SoftScrollBarUI.class.getName());

        Font f13 = font(Font.PLAIN, 13);
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", f13);
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", f13);
        UIManager.put("CheckBox.font", f13);
        UIManager.put("CheckBox.icon", new javax.swing.plaf.IconUIResource(new KotakCentang()));
        UIManager.put("CheckBox.background", BG);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("TextField.font", f13);
        UIManager.put("PasswordField.font", f13);
        UIManager.put("TextArea.font", f13);
        UIManager.put("ComboBox.font", f13);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", GREEN_SOFT);
        UIManager.put("ComboBox.selectionForeground", NAVY);
        UIManager.put("List.font", f13);
        UIManager.put("List.selectionBackground", GREEN_SOFT);
        UIManager.put("List.selectionForeground", NAVY);
        UIManager.put("Spinner.font", f13);
        UIManager.put("FormattedTextField.font", f13);
        UIManager.put("TextField.selectionBackground", new Color(187, 232, 202));
        UIManager.put("TextField.selectionForeground", NAVY);
        UIManager.put("Table.font", f13);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", LAVENDER);
        UIManager.put("Table.selectionForeground", NAVY);
        UIManager.put("Table.gridColor", new Color(238, 241, 247));
        UIManager.put("TableHeader.font", font(Font.BOLD, 12));
        UIManager.put("ScrollBar.width", 11);
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.okButtonText", "Oke");
        UIManager.put("FileChooser.cancelButtonText", "Batal");
        UIManager.put("FileChooser.saveButtonText", "Simpan");
        pasangIkonAplikasi();
    }

    /** Kotak centang bersudut membulat (hijau saat dicentang). */
    private static final class KotakCentang implements Icon {
        @Override public int getIconWidth() { return 20; }
        @Override public int getIconHeight() { return 20; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            AbstractButton b = (AbstractButton) c;
            boolean on = b.isSelected();
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.translate(x, y);
            g2.setColor(on ? GREEN : Color.WHITE);
            g2.fillRoundRect(1, 1, 17, 17, 7, 7);
            g2.setColor(on ? GREEN : new Color(148, 163, 184));
            g2.drawRoundRect(1, 1, 17, 17, 7, 7);
            if (on) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(5, 10, 8, 13);
                g2.drawLine(8, 13, 14, 6);
            }
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ tombol

    /** primary=true: tombol hijau solid; false: tombol netral putih berbingkai. */
    static void styleButton(JButton b, boolean primary) {
        if (primary) gayaTombol(b, GREEN, Color.WHITE, GREEN);
        else gayaTombol(b, Color.WHITE, NAVY, new Color(203, 213, 225));
    }

    /** Tombol pastel dengan warna dasar tertentu (latar muda, teks tua). */
    static void styleButton(JButton b, Color requestedColor) {
        Color fill = campur(requestedColor, Color.WHITE, 0.16);
        gayaTombol(b, fill, campur(requestedColor, Color.BLACK, 0.55), campur(requestedColor, Color.WHITE, 0.40));
    }

    /** Tombol aksi: warna latar diberikan langsung (pastel), teks gelap berkontras tinggi. */
    static void styleActionButton(JButton b, Color background) {
        gayaTombol(b, background, new Color(31, 41, 55), background.darker());
    }

    private static void gayaTombol(JButton b, Color fill, Color text, Color border) {
        b.putClientProperty("arena.fill", fill);
        b.putClientProperty("arena.border", border);
        b.setForeground(text);
        b.setFont(font(Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setRolloverEnabled(true);
        b.repaint();
    }

    private static Color campur(Color a, Color b, double bagianB) {
        return new Color(
                (int) Math.round(a.getRed() * (1 - bagianB) + b.getRed() * bagianB),
                (int) Math.round(a.getGreen() * (1 - bagianB) + b.getGreen() * bagianB),
                (int) Math.round(a.getBlue() * (1 - bagianB) + b.getBlue() * bagianB),
                a.getAlpha());
    }

    private static void antialias(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** UI tombol: bentuk pil, gradasi untuk tombol utama, dan transisi halus saat disorot. */
    public static class SoftButtonUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) { return new SoftButtonUI(); }

        @Override public void installUI(JComponent c) {
            super.installUI(c);
            AbstractButton b = (AbstractButton) c;
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setRolloverEnabled(true);
            b.setFocusPainted(false);
            if (b.getClientProperty("arena.fill") == null) {
                b.putClientProperty("arena.fill", Color.WHITE);
                b.putClientProperty("arena.border", new Color(203, 213, 225));
                b.setForeground(NAVY);
                b.setFont(font(Font.BOLD, 13));
                b.setBorder(new EmptyBorder(8, 18, 8, 18));
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
        }

        @Override protected void installListeners(AbstractButton b) {
            super.installListeners(b);
            b.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { geser(b, 1f); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { geser(b, 0f); }
            });
        }

        /** Animasi sorot: nilai 0..1 disimpan di client property "arena.t". */
        private static void geser(AbstractButton b, float target) {
            Object lama = b.getClientProperty("arena.timer");
            if (lama instanceof Timer t) t.stop();
            Timer t = new Timer(16, null);
            t.addActionListener(e -> {
                Object v = b.getClientProperty("arena.t");
                float cur = v instanceof Float f ? f : 0f;
                cur = target > cur ? Math.min(target, cur + 0.2f) : Math.max(target, cur - 0.2f);
                b.putClientProperty("arena.t", cur);
                b.repaint();
                if (cur == target) t.stop();
            });
            b.putClientProperty("arena.timer", t);
            t.start();
        }

        @Override public void paint(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            Color fill = (Color) b.getClientProperty("arena.fill");
            Color border = (Color) b.getClientProperty("arena.border");
            if (fill == null) fill = Color.WHITE;
            if (border == null) border = BORDER;
            Object tv = b.getClientProperty("arena.t");
            float t = tv instanceof Float f ? f : 0f;
            boolean solidHijau = GREEN.equals(fill);
            if (!b.isEnabled()) { fill = campur(fill, Color.WHITE, 0.6); border = campur(border, Color.WHITE, 0.6); }
            else if (m.isPressed()) fill = campur(fill, Color.BLACK, 0.14);
            else fill = campur(fill, Color.BLACK, 0.07 * t);
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            int w = c.getWidth(), h = c.getHeight();
            int naik = m.isPressed() ? 1 : 0;
            if (solidHijau && b.isEnabled()) {
                g2.setPaint(new GradientPaint(0, 0, campur(fill, Color.WHITE, 0.14), 0, h, campur(fill, Color.BLACK, 0.06)));
            } else g2.setColor(fill);
            g2.fillRoundRect(0, naik, w - 1, h - 2, h, h);
            g2.setColor(border);
            g2.drawRoundRect(0, naik, w - 1, h - 2, h, h);
            if (b.isFocusOwner() && b.isFocusable() && b.isEnabled()) {
                g2.setColor(new Color(33, 161, 77, 110));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(2, 2 + naik, w - 5, h - 6, h, h);
            }
            g2.dispose();
            if (naik > 0) { Graphics2D g3 = (Graphics2D) g.create(); g3.translate(0, 1); super.paint(g3, c); g3.dispose(); }
            else super.paint(g, c);
        }

        @Override protected void paintText(Graphics g, JComponent c, Rectangle textRect, String text) {
            AbstractButton b = (AbstractButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setFont(b.getFont());
            g2.setColor(b.isEnabled() ? b.getForeground() : MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, textRect.x, textRect.y + fm.getAscent());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ field teks

    private static void catatFokus(JTextComponent c) {
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    private static void gambarLatarField(Graphics g, JTextComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        antialias(g2);
        int w = c.getWidth(), h = c.getHeight();
        g2.setColor(c.isEnabled() && c.isEditable() ? Color.WHITE : new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        boolean fokus = c.hasFocus();
        g2.setColor(fokus ? GREEN : new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(fokus ? 2f : 1f));
        g2.drawRoundRect(fokus ? 1 : 0, fokus ? 1 : 0, w - (fokus ? 3 : 1), h - (fokus ? 3 : 1), 14, 14);
        g2.dispose();
    }

    private static void gambarPlaceholder(Graphics g, JTextComponent c) {
        Object ph = c.getClientProperty("placeholder");
        if (ph == null || c.getDocument().getLength() > 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        antialias(g2);
        g2.setFont(c.getFont());
        g2.setColor(new Color(148, 163, 184));
        Insets in = c.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(String.valueOf(ph), in.left, (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }

    public static class SoftTextFieldUI extends BasicTextFieldUI {
        public static ComponentUI createUI(JComponent c) { return new SoftTextFieldUI(); }
        @Override public void installUI(JComponent c) {
            super.installUI(c);
            JTextComponent t = (JTextComponent) c;
            t.setOpaque(false);
            t.setBorder(new EmptyBorder(8, 12, 8, 12));
            t.setCaretColor(NAVY);
            catatFokus(t);
        }
        @Override public void update(Graphics g, JComponent c) { gambarLatarField(g, (JTextComponent) c); paint(g, c); }
        @Override protected void paintSafely(Graphics g) { super.paintSafely(g); gambarPlaceholder(g, getComponent()); }
    }

    public static class SoftPasswordFieldUI extends BasicPasswordFieldUI {
        public static ComponentUI createUI(JComponent c) { return new SoftPasswordFieldUI(); }
        @Override public void installUI(JComponent c) {
            super.installUI(c);
            JTextComponent t = (JTextComponent) c;
            t.setOpaque(false);
            t.setBorder(new EmptyBorder(8, 12, 8, 12));
            t.setCaretColor(NAVY);
            catatFokus(t);
        }
        @Override public void update(Graphics g, JComponent c) { gambarLatarField(g, (JTextComponent) c); paint(g, c); }
        @Override protected void paintSafely(Graphics g) { super.paintSafely(g); gambarPlaceholder(g, getComponent()); }
    }

    /** Beri teks petunjuk abu-abu pada field yang masih kosong. */
    static <T extends JTextComponent> T placeholder(T field, String teks) {
        field.putClientProperty("placeholder", teks);
        return field;
    }

    // ------------------------------------------------------------------ combo box & scrollbar

    public static class SoftComboBoxUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) { return new SoftComboBoxUI(); }

        @Override public void installUI(JComponent c) {
            super.installUI(c);
            comboBox.setOpaque(false);
            comboBox.setBorder(new EmptyBorder(4, 8, 4, 4));
            comboBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    antialias(g2);
                    g2.setColor(MUTED);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setPreferredSize(new Dimension(24, 20));
            return b;
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { /* transparan */ }

        @Override public void update(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            int w = c.getWidth(), h = c.getHeight();
            g2.setColor(c.isEnabled() ? Color.WHITE : new Color(241, 245, 249));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            boolean fokus = comboBox.hasFocus() || comboBox.isPopupVisible();
            g2.setColor(fokus ? GREEN : new Color(203, 213, 225));
            g2.setStroke(new BasicStroke(fokus ? 2f : 1f));
            g2.drawRoundRect(fokus ? 1 : 0, fokus ? 1 : 0, w - (fokus ? 3 : 1), h - (fokus ? 3 : 1), 14, 14);
            g2.dispose();
            paint(g, c);
        }

        @Override public Dimension getMinimumSize(JComponent c) { Dimension d = super.getMinimumSize(c); return new Dimension(d.width, Math.max(d.height, 38)); }
        @Override public Dimension getPreferredSize(JComponent c) { Dimension d = super.getPreferredSize(c); return new Dimension(d.width + 26, Math.max(d.height, 38)); }
    }

    public static class SoftScrollBarUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) { return new SoftScrollBarUI(); }
        private static JButton nol() { JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); b.setBorder(null); return b; }
        @Override protected JButton createDecreaseButton(int o) { return nol(); }
        @Override protected JButton createIncreaseButton(int o) { return nol(); }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { /* tanpa track */ }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(isDragging || isThumbRollover() ? new Color(148, 163, 184) : new Color(203, 213, 225));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    static String labelStatusPembayaran(String status) {
        if ("PARTIAL".equalsIgnoreCase(status)) return "DP";
        if ("PAID".equalsIgnoreCase(status)) return "LUNAS";
        if ("UNPAID".equalsIgnoreCase(status)) return "BELUM BAYAR";
        if ("REFUNDED".equalsIgnoreCase(status)) return "REFUND";
        return status;
    }

    // ------------------------------------------------------------------ kartu, header halaman, toolbar

    /** Kartu bersudut membulat dengan bayangan lembut; isinya ikut terpotong sesuai sudut. */
    static class Card extends JPanel {
        private final int arc;
        private Color isi = Color.WHITE;
        Card(LayoutManager lm, int arc, Insets pad) {
            super(lm);
            this.arc = arc;
            setOpaque(false);
            setBorder(new EmptyBorder(pad.top + 1, pad.left + 3, pad.bottom + 5, pad.right + 3));
        }
        Card warna(Color c) { isi = c; return this; }
        private RoundRectangle2D.Float badan() { return new RoundRectangle2D.Float(3, 1, getWidth() - 7, getHeight() - 7, arc, arc); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            for (int k = 4; k >= 1; k--) {
                g2.setColor(new Color(15, 60, 80, 9));
                g2.fill(new RoundRectangle2D.Float(3 - k * 0.6f, 1 + k * 1.1f, getWidth() - 7 + k * 1.2f, getHeight() - 7, arc + k, arc + k));
            }
            g2.setColor(isi);
            g2.fill(badan());
            g2.dispose();
        }
        @Override protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(badan());
            super.paintChildren(g2);
            g2.dispose();
            Graphics2D g3 = (Graphics2D) g.create();
            antialias(g3);
            g3.setColor(new Color(15, 60, 80, 22));
            g3.draw(badan());
            g3.dispose();
        }
    }

    static JPanel card() { return new Card(new BorderLayout(8, 8), 22, new Insets(14, 16, 14, 16)); }

    /** Kartu berlatar warna pastel (dipakai kartu ringkasan). */
    static Card cardWarna(Color latar) { return new Card(new BorderLayout(12, 0), 22, new Insets(14, 16, 14, 16)).warna(latar); }

    /** Kartu untuk tabel: tanpa padding agar tabel menempel rapi ke sudut membulat. */
    static JPanel tableCard(JTable t) {
        Card c = new Card(new BorderLayout(), 22, new Insets(0, 0, 0, 0));
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createEmptyBorder());
        s.setViewportBorder(BorderFactory.createEmptyBorder());
        s.getViewport().setBackground(Color.WHITE);
        s.setOpaque(false);
        c.add(s, BorderLayout.CENTER);
        return c;
    }

    /** Baris filter/aksi yang otomatis turun ke baris berikutnya saat jendela sempit. */
    static JPanel toolbar() {
        Card c = new Card(new WrapLayout(FlowLayout.LEFT, 8, 6), 22, new Insets(4, 8, 4, 8));
        return c;
    }

    /** Judul halaman + kalimat singkat yang ramah. */
    static JPanel pageHeader(String judul, String subjudul) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel j = new JLabel(judul);
        j.setFont(font(Font.BOLD, 24));
        j.setForeground(NAVY);
        j.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = new JLabel(subjudul);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(MUTED);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(j);
        p.add(Box.createVerticalStrut(3));
        p.add(s);
        p.setBorder(new EmptyBorder(0, 2, 10, 0));
        return p;
    }

    /** Judul halaman dengan gelembung ikon berwarna di sebelah kirinya. */
    static JPanel pageHeader(String judul, String subjudul, Kind ikon, Color warna) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        JLabel gelembung = new JLabel(icon(ikon, 24, warna), SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                antialias(g2);
                g2.setColor(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 38));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        gelembung.setPreferredSize(new Dimension(52, 52));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        kiri.add(gelembung);
        p.add(kiri, BorderLayout.WEST);
        p.add(pageHeader(judul, subjudul), BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 4, 0));
        return p;
    }

    /** Susunan halaman standar: header + toolbar(s) di atas, isi di tengah, catatan di bawah. */
    static void susunHalaman(JPanel halaman, JPanel header, JComponent... atas) {
        halaman.setLayout(new BorderLayout(0, 12));
        halaman.setOpaque(false);
        halaman.setBorder(new EmptyBorder(22, 26, 20, 26));
        JPanel utara = new JPanel();
        utara.setOpaque(false);
        utara.setLayout(new BoxLayout(utara, BoxLayout.Y_AXIS));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        utara.add(header);
        for (JComponent c : atas) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            utara.add(c);
            utara.add(Box.createVerticalStrut(8));
        }
        halaman.add(utara, BorderLayout.NORTH);
    }

    static JLabel catatan(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(font(Font.PLAIN, 12));
        l.setForeground(MUTED);
        l.setBorder(new EmptyBorder(2, 4, 0, 0));
        return l;
    }

    /** FlowLayout yang menghitung tinggi dengan benar saat baris membungkus. */
    static class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) { super(align, hgap, vgap); }
        @Override public Dimension preferredLayoutSize(Container t) { return ukur(t, true); }
        @Override public Dimension minimumLayoutSize(Container t) { Dimension d = ukur(t, false); d.width -= (getHgap() + 1); return d; }
        private Dimension ukur(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                Container parent = target;
                int lebarTarget = target.getSize().width;
                while (lebarTarget == 0 && parent.getParent() != null) { parent = parent.getParent(); lebarTarget = parent.getSize().width; }
                if (lebarTarget == 0) lebarTarget = Integer.MAX_VALUE;
                Insets in = target.getInsets();
                int hg = getHgap(), vg = getVgap();
                int maxW = lebarTarget - (in.left + in.right + hg * 2);
                Dimension dim = new Dimension(0, 0);
                int barisW = 0, barisH = 0;
                for (Component m : target.getComponents()) {
                    if (!m.isVisible()) continue;
                    Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                    if (barisW + d.width > maxW && barisW > 0) {
                        dim.width = Math.max(dim.width, barisW);
                        dim.height += barisH + vg;
                        barisW = 0; barisH = 0;
                    }
                    if (barisW != 0) barisW += hg;
                    barisW += d.width;
                    barisH = Math.max(barisH, d.height);
                }
                dim.width = Math.max(dim.width, barisW);
                dim.height += barisH;
                dim.width += in.left + in.right + hg * 2;
                dim.height += in.top + in.bottom + vg * 2;
                return dim;
            }
        }
    }

    // ------------------------------------------------------------------ border

    /** Border ringan dengan sudut membulat. */
    static final class RoundedLineBorder extends AbstractBorder {
        private final Color color; private final int radius;
        RoundedLineBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(color); g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius); g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); }
        @Override public Insets getBorderInsets(Component c, Insets insets) { insets.set(2, 2, 2, 2); return insets; }
    }

    // ------------------------------------------------------------------ tabel

    /** JTable yang menampilkan pesan ramah saat belum ada data. */
    static class Table extends JTable {
        Table(TableModel m) { super(m); }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() > 0) return;
            Object pesan = getClientProperty("emptyText");
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            Container vp = getParent();
            int tengah = (vp instanceof JViewport ? vp.getWidth() : getWidth()) / 2;
            maskot(84, Mood.WORRY).paintIcon(this, g2, tengah - 42, getTableHeader() == null ? 20 : 14);
            g2.setFont(font(Font.PLAIN, 13));
            g2.setColor(MUTED);
            String s = pesan == null ? "Belum ada data." : pesan.toString();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, tengah - fm.stringWidth(s) / 2, 120);
            g2.dispose();
        }
    }

    static void pesanKosong(JTable t, String teks) { t.putClientProperty("emptyText", teks); }

    /** Warna chip {latar, teks} berdasarkan nilai status. */
    static Color[] warnaChip(String nilai) {
        String s = nilai == null ? "" : nilai.trim().toUpperCase();
        return switch (s) {
            case "CONFIRMED", "BLUE" -> new Color[]{new Color(219, 234, 254), new Color(30, 64, 175)};
            case "COMPLETED", "LUNAS", "ACTIVE", "PAID" -> new Color[]{new Color(220, 252, 231), new Color(22, 101, 52)};
            case "PENDING", "DP", "MAINTENANCE", "PARTIAL" -> new Color[]{new Color(254, 243, 199), new Color(146, 64, 14)};
            case "CANCELLED", "BELUM BAYAR", "UNPAID" -> new Color[]{new Color(254, 226, 226), new Color(153, 27, 27)};
            case "REFUND", "REFUNDED" -> new Color[]{new Color(237, 233, 254), new Color(91, 33, 182)};
            case "INACTIVE" -> new Color[]{new Color(226, 232, 240), new Color(71, 85, 105)};
            case "FUTSAL" -> new Color[]{new Color(220, 252, 231), new Color(22, 101, 52)};
            case "BADMINTON" -> new Color[]{new Color(219, 234, 254), new Color(30, 64, 175)};
            default -> new Color[]{new Color(226, 232, 240), new Color(51, 65, 85)};
        };
    }

    /** Sel tabel berbentuk "pil" berwarna untuk kolom status. */
    static class ChipRenderer extends DefaultTableCellRenderer {
        private Color[] warna = warnaChip("");
        private boolean terpilih;
        private boolean ganjil;
        private boolean hover;
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            warna = warnaChip(v == null ? "" : v.toString());
            terpilih = sel;
            ganjil = r % 2 == 1;
            hover = t.getClientProperty("hoverRow") instanceof Integer hr && hr == r;
            setText(v == null ? "" : v.toString());
            setHorizontalAlignment(CENTER);
            setBorder(new EmptyBorder(0, 6, 0, 6));
            setFont(font(Font.BOLD, 11));
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            g2.setColor(terpilih ? LAVENDER : (hover ? new Color(236, 253, 245) : (ganjil ? ZEBRA : Color.WHITE)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            String s = getText();
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int pw = Math.min(getWidth() - 8, fm.stringWidth(s) + 22), ph = 24;
            int px = (getWidth() - pw) / 2, py = (getHeight() - ph) / 2;
            g2.setColor(warna[0]);
            g2.fillRoundRect(px, py, pw, ph, ph, ph);
            g2.setColor(warna[1]);
            g2.drawString(s, px + (pw - fm.stringWidth(s)) / 2, py + (ph - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    static void styleTable(JTable t) {
        t.setRowHeight(42);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.setSelectionBackground(LAVENDER);
        t.setSelectionForeground(NAVY);
        t.setFont(font(Font.PLAIN, 13));
        t.putClientProperty("hoverRow", -1);
        java.awt.event.MouseAdapter sorot = new java.awt.event.MouseAdapter() {
            @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint());
                Object lama = t.getClientProperty("hoverRow");
                if (!(lama instanceof Integer i) || i != r) { t.putClientProperty("hoverRow", r); t.repaint(); }
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { t.putClientProperty("hoverRow", -1); t.repaint(); }
        };
        t.addMouseMotionListener(sorot);
        t.addMouseListener(sorot);
        DefaultTableCellRenderer isi = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setHorizontalAlignment(LEFT);
                setBorder(new EmptyBorder(0, 14, 0, 10));
                boolean sorot = tb.getClientProperty("hoverRow") instanceof Integer hr && hr == r;
                setBackground(sel ? LAVENDER : (sorot ? new Color(236, 253, 245) : (r % 2 == 1 ? ZEBRA : Color.WHITE)));
                setForeground(sel ? NAVY : TEXT);
                return this;
            }
        };
        t.setDefaultRenderer(Object.class, isi);
        t.setDefaultRenderer(Number.class, isi);
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 40));
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setText(v == null ? "" : v.toString().toUpperCase());
                setFont(font(Font.BOLD, 11));
                setForeground(GREEN_DARK);
                setBackground(new Color(232, 247, 240));
                setHorizontalAlignment(LEFT);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 14, 0, 10)));
                return this;
            }
        });
        // Kolom status tampil sebagai pil berwarna
        ChipRenderer chip = new ChipRenderer();
        for (int i = 0; i < t.getColumnCount(); i++) {
            String nama = String.valueOf(t.getColumnName(i));
            if (nama.equalsIgnoreCase("Status") || nama.equalsIgnoreCase("Pembayaran") || nama.equalsIgnoreCase("Jenis"))
                t.getColumnModel().getColumn(i).setCellRenderer(chip);
        }
    }

    static JScrollPane scroll(JTable t) {
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createLineBorder(BORDER));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    // ------------------------------------------------------------------ dialog pesan

    static void error(Component parent, Exception ex) {
        Icon sedih = maskot(56, Mood.WORRY);
        if (ex instanceof AturanBisnisException) JOptionPane.showMessageDialog(parent, ex.getMessage(), "Belum bisa diproses", JOptionPane.WARNING_MESSAGE, sedih);
        else if (ex instanceof SQLException) { ex.printStackTrace(); JOptionPane.showMessageDialog(parent, "Ups, database bermasalah:\n" + ex.getMessage() + "\n\nPastikan MySQL di XAMPP sudah menyala ya.", "Ups, ada masalah", JOptionPane.ERROR_MESSAGE, sedih); }
        else { ex.printStackTrace(); JOptionPane.showMessageDialog(parent, String.valueOf(ex.getMessage()), "Ups, ada masalah", JOptionPane.ERROR_MESSAGE, sedih); }
    }
    static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Info", JOptionPane.INFORMATION_MESSAGE, maskot(56, Mood.HAPPY));
    }
    static boolean konfirmasi(Component parent, String msg) {
        Object[] pilihan = {"Ya, lanjut", "Batal"};
        return JOptionPane.showOptionDialog(parent, msg, "Yakin nih?", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, maskot(56, Mood.WINK), pilihan, pilihan[1]) == 0;
    }
    static String rp(BigDecimal n) { return StrukService.rupiah(n); }
    static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            // Kolom angka (mis. ID) harus diurutkan sebagai angka: 1, 2, ... 9, 10 (bukan 1, 10, 2).
            @Override public Class<?> getColumnClass(int c) {
                for (int r = 0; r < getRowCount(); r++) { Object v = getValueAt(r, c); if (v != null) return v.getClass(); }
                return Object.class;
            }
        };
    }
    static JTable tabel(DefaultTableModel m) {
        JTable t = new Table(m);
        styleTable(t);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        if (t.getColumnCount() > 0 && "ID".equalsIgnoreCase(t.getColumnName(0)) && t.getRowSorter() != null)
            t.getRowSorter().setSortKeys(java.util.List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
        boolean[] menunggu = {false};
        m.addTableModelListener(e -> {
            if (menunggu[0]) return;
            menunggu[0] = true;
            SwingUtilities.invokeLater(() -> { menunggu[0] = false; sesuaikanKolom(t); });
        });
        return t;
    }

    /** Lebar kolom mengikuti isi (judul & data) supaya teks tidak terpotong "...". */
    static void sesuaikanKolom(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            javax.swing.table.TableColumn col = t.getColumnModel().getColumn(c);
            Component h = t.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(t, col.getHeaderValue(), false, false, -1, c);
            int lebar = h.getPreferredSize().width + 8;
            int baris = Math.min(t.getRowCount(), 200);
            for (int r = 0; r < baris; r++) {
                Component cell = t.prepareRenderer(t.getCellRenderer(r, c), r, c);
                lebar = Math.max(lebar, cell.getPreferredSize().width + 8);
            }
            boolean chip = col.getCellRenderer() instanceof ChipRenderer;
            if (chip) lebar = Math.max(lebar, 120);
            col.setPreferredWidth(lebar);
        }
    }
    static String[] jamMulaiPilihan() {
    String[] a = new String[15];
    for (int i = 0; i < 15; i++)
        a[i] = String.format("%02d.00", 8 + i );
    return a;
}

    static int jamDari(Object pilihan) { return Integer.parseInt(String.valueOf(pilihan).substring(0, 2)); }

    static class DateField extends JSpinner {
        DateField(LocalDate awal) {
            super(new SpinnerDateModel(toDate(awal), null, null, java.util.Calendar.DAY_OF_MONTH));
            JSpinner.DateEditor ed = new JSpinner.DateEditor(this, "dd MMM yyyy");
            setEditor(ed);
            setFont(font(Font.PLAIN, 13));
            ed.getTextField().setBorder(new EmptyBorder(7, 10, 7, 6));
            ed.getTextField().setBackground(Color.WHITE);
            ed.getTextField().setHorizontalAlignment(SwingConstants.LEFT);
            ed.getTextField().setColumns(8);
            setBackground(Color.WHITE);
            setBorder(new RoundedLineBorder(new Color(203, 213, 225), 14));
            // ganti tombol panah bawaan (gaya lama) dengan panah mungil yang rapi
            for (Component k : getComponents()) if (k instanceof AbstractButton) remove(k);
            add(panah(true), "Next");
            add(panah(false), "Previous");
        }
        private JButton panah(boolean atas) {
            JButton b = new JButton() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    antialias(g2);
                    g2.setColor(getModel().isRollover() ? GREEN : MUTED);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2, d = atas ? 1 : -1;
                    g2.drawLine(cx - 3, cy + d * 1, cx, cy - d * 2);
                    g2.drawLine(cx, cy - d * 2, cx + 3, cy + d * 1);
                    g2.dispose();
                }
            };
            b.setBorder(new EmptyBorder(0, 0, 0, 0));
            b.setContentAreaFilled(false);
            b.setFocusable(false);
            b.setRolloverEnabled(true);
            b.setPreferredSize(new Dimension(24, 16));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> { Object v = atas ? getNextValue() : getPreviousValue(); if (v != null) setValue(v); });
            return b;
        }
        LocalDate get() { return ((Date) getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate(); }
        void set(LocalDate d) { setValue(toDate(d)); }
        private static Date toDate(LocalDate d) { return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant()); }
    }

    // ------------------------------------------------------------------ maskot "Bolbi"

    enum Mood { HAPPY, WORRY, WINK }

    /** Bolbi, bola sepak berwajah lucu: maskot ArenaGo. lompat 0..1 = tinggi loncatan (untuk animasi). */
    static void gambarMaskot(Graphics2D g0, double cx, double cy, double r, Mood mood, double lompat) {
        Graphics2D g = (Graphics2D) g0.create();
        antialias(g);
        // bayangan di tanah (mengecil saat Bolbi melompat)
        g.setColor(new Color(15, 40, 80, (int) (34 - 16 * lompat)));
        double bw = r * 1.5 * (1 - 0.3 * lompat);
        g.fill(new Ellipse2D.Double(cx - bw / 2, cy + r * 0.98, bw, r * 0.2));
        cy -= lompat * r * 0.55;
        Ellipse2D badan = new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
        g.setPaint(new java.awt.RadialGradientPaint(new Point2D.Double(cx - r * 0.35, cy - r * 0.45), (float) (r * 1.6),
                new float[]{0f, 1f}, new Color[]{Color.WHITE, new Color(214, 228, 240)}));
        g.fill(badan);
        Shape lamaClip = g.getClip();
        g.clip(badan);
        g.setColor(GREEN);
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(-90 + k * 72 + 36);
            double px = cx + Math.cos(a) * r * 0.97, py = cy + Math.sin(a) * r * 0.97;
            Path2D p = new Path2D.Double();
            for (int v = 0; v < 5; v++) {
                double va = a + Math.PI + Math.toRadians(v * 72);
                double x = px + Math.cos(va) * r * 0.27, y = py + Math.sin(va) * r * 0.27;
                if (v == 0) p.moveTo(x, y); else p.lineTo(x, y);
            }
            p.closePath();
            g.fill(p);
        }
        g.setClip(lamaClip);
        g.setColor(NAVY);
        g.setStroke(new BasicStroke((float) (r * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(badan);
        // pipi merona
        g.setColor(new Color(251, 113, 133, 150));
        g.fill(new Ellipse2D.Double(cx - r * 0.66, cy + r * 0.12, r * 0.22, r * 0.13));
        g.fill(new Ellipse2D.Double(cx + r * 0.44, cy + r * 0.12, r * 0.22, r * 0.13));
        // mata
        g.setColor(NAVY);
        double ex = r * 0.3, ey = cy - r * 0.08, ew = r * 0.17, eh = r * 0.24;
        g.fill(new Ellipse2D.Double(cx - ex - ew / 2, ey - eh / 2, ew, eh));
        if (mood == Mood.WINK) {
            g.setStroke(new BasicStroke((float) (r * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Arc2D.Double(cx + ex - ew * 0.9, ey - eh * 0.2, ew * 1.8, eh * 0.7, 20, 140, Arc2D.OPEN));
        } else {
            g.fill(new Ellipse2D.Double(cx + ex - ew / 2, ey - eh / 2, ew, eh));
        }
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - ex - ew * 0.1, ey - eh * 0.35, ew * 0.4, ew * 0.4));
        if (mood != Mood.WINK) g.fill(new Ellipse2D.Double(cx + ex - ew * 0.1, ey - eh * 0.35, ew * 0.4, ew * 0.4));
        // mulut
        g.setColor(NAVY);
        g.setStroke(new BasicStroke((float) (r * 0.065), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (mood == Mood.WORRY) {
            g.draw(new Arc2D.Double(cx - r * 0.13, cy + r * 0.3, r * 0.26, r * 0.18, 20, 140, Arc2D.OPEN));
            g.draw(new java.awt.geom.Line2D.Double(cx - ex - ew, ey - eh * 0.95, cx - ex + ew * 0.7, ey - eh * 0.65));
            g.draw(new java.awt.geom.Line2D.Double(cx + ex + ew, ey - eh * 0.95, cx + ex - ew * 0.7, ey - eh * 0.65));
        } else {
            g.setColor(new Color(244, 63, 94));
            g.fill(new Arc2D.Double(cx - r * 0.2, cy + r * 0.08, r * 0.4, r * 0.34, 180, 180, Arc2D.CHORD));
            g.setColor(NAVY);
            g.draw(new Arc2D.Double(cx - r * 0.2, cy + r * 0.08, r * 0.4, r * 0.34, 180, 180, Arc2D.CHORD));
        }
        // kilau bintang kecil
        if (mood != Mood.WORRY) {
            g.setColor(SUN);
            double sx = cx + r * 1.0, sy = cy - r * 0.9, sr = r * 0.2;
            Path2D st = new Path2D.Double();
            st.moveTo(sx, sy - sr); st.quadTo(sx, sy, sx + sr, sy); st.quadTo(sx, sy, sx, sy + sr);
            st.quadTo(sx, sy, sx - sr, sy); st.quadTo(sx, sy, sx, sy - sr);
            g.fill(st);
        }
        g.dispose();
    }

    static Icon maskot(int ukuran, Mood mood) {
        return new Icon() {
            @Override public int getIconWidth() { return ukuran; }
            @Override public int getIconHeight() { return ukuran; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.translate(x, y);
                gambarMaskot(g2, ukuran / 2.0, ukuran * 0.46, ukuran * 0.34, mood, 0);
                g2.dispose();
            }
        };
    }

    /** Bolbi yang melompat-lompat kecil (animasi ringan, berhenti otomatis saat komponen tidak tampil). */
    static class MaskotAnimasi extends JComponent {
        private final int ukuran; private final Mood mood; private final Timer timer; private double fase;
        MaskotAnimasi(int ukuran, Mood mood) {
            this.ukuran = ukuran; this.mood = mood;
            setPreferredSize(new Dimension(ukuran, ukuran));
            setMinimumSize(new Dimension(ukuran, ukuran));
            setOpaque(false);
            timer = new Timer(33, e -> { fase += 0.09; repaint(); });
        }
        @Override public void addNotify() { super.addNotify(); timer.start(); }
        @Override public void removeNotify() { timer.stop(); super.removeNotify(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            double lompat = Math.abs(Math.sin(fase));
            gambarMaskot(g2, getWidth() / 2.0, getHeight() * 0.62, Math.min(getWidth(), getHeight()) * 0.34, mood, lompat);
            g2.dispose();
        }
    }

    /** Label angka yang "menghitung naik" saat nilainya diatur (mis. 0 → 8, Rp0 → Rp1.250.000). */
    static class AngkaAnimasi extends JLabel {
        private static final java.util.regex.Pattern POLA = java.util.regex.Pattern.compile("^(Rp)?(\\d[\\d.]*)$");
        private Timer timer;
        void setNilai(String akhir) {
            if (timer != null) timer.stop();
            java.util.regex.Matcher m = POLA.matcher(akhir == null ? "" : akhir);
            if (!m.matches()) { setText(akhir); return; }
            String awalan = m.group(1) == null ? "" : m.group(1);
            long target;
            try { target = Long.parseLong(m.group(2).replace(".", "")); } catch (NumberFormatException ex) { setText(akhir); return; }
            if (target == 0) { setText(akhir); return; }
            long mulai = System.currentTimeMillis();
            setText(awalan + "0");
            timer = new Timer(16, null);
            timer.addActionListener(e -> {
                double p = Math.min(1.0, (System.currentTimeMillis() - mulai) / 700.0);
                double mudah = 1 - Math.pow(1 - p, 3);
                if (p >= 1.0) { setText(akhir); timer.stop(); return; }
                setText(awalan + String.format("%,d", Math.round(target * mudah)).replace(',', '.'));
            });
            timer.start();
        }
    }

    /** Latar halaman: gradasi mint-langit dengan gelembung warna-warni yang lembut. */
    static class LatarHalaman extends JPanel {
        LatarHalaman(LayoutManager lm) { super(lm); setOpaque(true); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(236, 253, 245), w, h, new Color(239, 246, 255)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(253, 224, 71, 80));
            g2.fillOval(w - 220, -90, 300, 300);
            g2.setColor(new Color(56, 189, 248, 30));
            g2.fillOval(-120, h - 190, 330, 330);
            g2.setColor(new Color(33, 161, 77, 22));
            g2.fillOval(w - 120, h - 150, 220, 220);
            g2.setColor(new Color(251, 146, 160, 46));
            g2.fillOval(w / 2 - 60, -110, 190, 190);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ ikon vektor

    enum Kind { HOME, CALENDAR, TICKET, COURT, PEOPLE, CHART, LOGOUT, REFRESH, SEARCH, CLOCK, COIN, GEAR, ALERT, PLUS }

    /** Ikon garis sederhana yang digambar dengan Java2D (tajam di semua ukuran layar). */
    static Icon icon(Kind kind, int ukuran, Color warna) {
        return new Icon() {
            @Override public int getIconWidth() { return ukuran; }
            @Override public int getIconHeight() { return ukuran; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                antialias(g2);
                g2.translate(x, y);
                g2.scale(ukuran / 24.0, ukuran / 24.0);
                g2.setColor(warna);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                gambarIkon(g2, kind);
                g2.dispose();
            }
        };
    }

    private static void gambarIkon(Graphics2D g, Kind k) {
        switch (k) {
            case HOME -> {
                Path2D p = new Path2D.Float(); p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11); g.draw(p);
                Path2D b = new Path2D.Float(); b.moveTo(5, 10); b.lineTo(5, 20); b.lineTo(19, 20); b.lineTo(19, 10); g.draw(b);
                Path2D d = new Path2D.Float(); d.moveTo(10, 20); d.lineTo(10, 14); d.lineTo(14, 14); d.lineTo(14, 20); g.draw(d);
            }
            case CALENDAR -> {
                g.draw(new RoundRectangle2D.Float(3, 5, 18, 16, 5, 5));
                g.drawLine(3, 10, 21, 10); g.drawLine(8, 3, 8, 7); g.drawLine(16, 3, 16, 7);
            }
            case TICKET -> {
                g.draw(new RoundRectangle2D.Float(3, 5, 18, 14, 5, 5));
                g.drawLine(12, 9, 12, 15); g.drawLine(9, 12, 15, 12);
            }
            case COURT -> {
                g.draw(new RoundRectangle2D.Float(3, 5, 18, 14, 4, 4));
                g.drawLine(12, 5, 12, 19); g.draw(new Ellipse2D.Float(9.5f, 9.5f, 5, 5));
                g.draw(new java.awt.geom.Rectangle2D.Float(3, 9, 3.5f, 6)); g.draw(new java.awt.geom.Rectangle2D.Float(17.5f, 9, 3.5f, 6));
            }
            case PEOPLE -> {
                g.draw(new Ellipse2D.Float(8, 3.5f, 8, 8));
                Path2D p = new Path2D.Float(); p.moveTo(4, 21); p.curveTo(4, 16, 8, 14, 12, 14); p.curveTo(16, 14, 20, 16, 20, 21); g.draw(p);
            }
            case CHART -> {
                g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(5, 20, 5, 12); g.drawLine(12, 20, 12, 5); g.drawLine(19, 20, 19, 9);
            }
            case LOGOUT -> {
                Path2D p = new Path2D.Float(); p.moveTo(10, 4); p.lineTo(5, 4); p.lineTo(5, 20); p.lineTo(10, 20); g.draw(p);
                g.drawLine(10, 12, 20, 12);
                Path2D a = new Path2D.Float(); a.moveTo(16, 8); a.lineTo(20, 12); a.lineTo(16, 16); g.draw(a);
            }
            case REFRESH -> {
                g.draw(new Arc2D.Float(4, 4, 16, 16, 30, 290, Arc2D.OPEN));
                Path2D a = new Path2D.Float(); a.moveTo(19.5f, 3.5f); a.lineTo(19.5f, 8.5f); a.lineTo(14.5f, 8.5f); g.draw(a);
            }
            case SEARCH -> { g.draw(new Ellipse2D.Float(4, 4, 12, 12)); g.drawLine(14, 14, 20, 20); }
            case CLOCK -> {
                g.draw(new Ellipse2D.Float(3, 3, 18, 18));
                Path2D p = new Path2D.Float(); p.moveTo(12, 7); p.lineTo(12, 12); p.lineTo(16, 14); g.draw(p);
            }
            case COIN -> { g.draw(new RoundRectangle2D.Float(2.5f, 6, 19, 12, 4, 4)); g.draw(new Ellipse2D.Float(9, 9, 6, 6)); g.drawLine(5, 12, 5, 12); g.drawLine(19, 12, 19, 12); }
            case GEAR -> {
                g.draw(new Ellipse2D.Float(8, 8, 8, 8));
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI / 4 * i;
                    g.drawLine((int) Math.round(12 + Math.cos(a) * 6.5), (int) Math.round(12 + Math.sin(a) * 6.5),
                            (int) Math.round(12 + Math.cos(a) * 9.5), (int) Math.round(12 + Math.sin(a) * 9.5));
                }
            }
            case ALERT -> {
                g.draw(new Ellipse2D.Float(3, 3, 18, 18));
                g.drawLine(12, 7, 12, 13); g.drawLine(12, 16, 12, 16);
            }
            case PLUS -> { g.drawLine(12, 5, 12, 19); g.drawLine(5, 12, 19, 12); }
        }
    }
}
