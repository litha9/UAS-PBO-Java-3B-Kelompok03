package id.booking.view;

import id.booking.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Optional;

/** Login admin: kiri berwarna-warni dengan Bolbi yang melompat, kanan form yang bersih. */
public class LoginFrame extends JFrame {
    private final JTextField user = Ui.placeholder(new JTextField(18), "contoh: admin");
    private final JPasswordField pass = Ui.placeholder(new JPasswordField(18), "password kamu");
    private final AuthService auth = new AuthService();

    public LoginFrame() {
        super("ArenaGo - Pesan Lapanganmu, Mulai Pertandinganmu");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        Ui.pasangIkon(this);

        JPanel root = new JPanel(new BorderLayout());
        JPanel kiriPanel = kiri();
        kiriPanel.setPreferredSize(new Dimension(470, 560));
        root.add(kiriPanel, BorderLayout.WEST);
        root.add(kanan(), BorderLayout.CENTER);
        setContentPane(root);
    }

    /** Panel kiri: gradasi hijau-tosca-biru dengan gelembung melayang dan Bolbi. */
    private JPanel kiri() {
        final long mulai = System.currentTimeMillis();
        JPanel left = new JPanel(null) {
            private final Timer anim = new Timer(40, e -> repaint());
            @Override public void addNotify() { super.addNotify(); anim.start(); }
            @Override public void removeNotify() { anim.stop(); super.removeNotify(); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, new Color(34, 197, 94), w, h, new Color(14, 116, 144)));
                g2.fillRect(0, 0, w, h);
                double t = (System.currentTimeMillis() - mulai) / 1000.0;
                // gelembung & confetti yang melayang pelan
                int[][] b = {{60, 90, 70}, {w - 90, 140, 46}, {40, h - 150, 54}, {w - 70, h - 110, 90}, {w / 2 + 40, 60, 28}, {w / 2 - 110, h - 70, 34}};
                Color[] wr = {new Color(250, 204, 21), new Color(255, 255, 255), new Color(251, 113, 133), new Color(56, 189, 248), new Color(255, 255, 255), new Color(250, 204, 21)};
                for (int i = 0; i < b.length; i++) {
                    double dy = Math.sin(t * 0.9 + i * 1.3) * 10, dx = Math.cos(t * 0.6 + i) * 6;
                    g2.setColor(new Color(wr[i].getRed(), wr[i].getGreen(), wr[i].getBlue(), i % 2 == 0 ? 70 : 38));
                    g2.fillOval((int) (b[i][0] - b[i][2] / 2 + dx), (int) (b[i][1] - b[i][2] / 2 + dy), b[i][2], b[i][2]);
                }
                // garis lapangan samar
                g2.setColor(new Color(255, 255, 255, 40));
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(0, h - 64, w, h - 64);
                g2.drawOval(w / 2 - 120, h - 184, 240, 240);
                g2.dispose();
            }
        };
        Ui.MaskotAnimasi bolbi = new Ui.MaskotAnimasi(210, Ui.Mood.HAPPY);
        bolbi.setBounds(130, 130, 210, 210);
        left.add(bolbi);

        JLabel logo = new JLabel(Ui.logoIcon(54));
        logo.setBounds(34, 30, 54, 54);
        left.add(logo);
        JLabel nama = new JLabel("<html><span style='color:#FFFFFF'>Arena</span><span style='color:#FDE047'>Go</span></html>");
        nama.setFont(Ui.font(Font.BOLD, 28));
        nama.setBounds(96, 38, 200, 40);
        left.add(nama);

        JLabel judul = new JLabel("Booking lapangan, jadi gampang!");
        judul.setFont(Ui.font(Font.BOLD, 19));
        judul.setForeground(Color.WHITE);
        judul.setBounds(36, 378, 380, 30);
        left.add(judul);
        JLabel desc = new JLabel("<html>Atur jadwal futsal & badminton, catat pembayaran, dan pantau lapangan — semua di satu tempat.</html>");
        desc.setFont(Ui.font(Font.PLAIN, 12));
        desc.setForeground(new Color(236, 253, 245));
        desc.setBounds(36, 410, 360, 54);
        left.add(desc);
        return left;
    }

    private JPanel kanan() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(30, 42, 30, 42));
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Halo, Kapten!");
        welcome.setFont(Ui.font(Font.BOLD, 28));
        welcome.setForeground(Ui.NAVY);
        JLabel hint = new JLabel("Login dulu yuk, lapangannya udah nungguin.");
        hint.setFont(Ui.font(Font.PLAIN, 13));
        hint.setForeground(Ui.MUTED);

        user.setMaximumSize(new Dimension(340, 44)); user.setPreferredSize(new Dimension(300, 44));
        pass.setMaximumSize(new Dimension(340, 44)); pass.setPreferredSize(new Dimension(300, 44));
        char bawaan = pass.getEchoChar();
        JCheckBox lihat = new JCheckBox("Tampilkan password");
        lihat.setOpaque(false);
        lihat.setFont(Ui.font(Font.PLAIN, 12));
        lihat.setForeground(Ui.MUTED);
        lihat.setFocusPainted(false);
        lihat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lihat.addActionListener(e -> pass.setEchoChar(lihat.isSelected() ? (char) 0 : bawaan));

        JButton masuk = new JButton("Gas, Masuk!");
        Ui.styleButton(masuk, true);
        masuk.setFont(Ui.font(Font.BOLD, 15));
        masuk.setMaximumSize(new Dimension(340, 48)); masuk.setPreferredSize(new Dimension(300, 48));
        masuk.addActionListener(e -> login());
        pass.addActionListener(e -> login());
        user.addActionListener(e -> pass.requestFocusInWindow());
        getRootPane().setDefaultButton(masuk);

        for (JComponent c : new JComponent[]{welcome, hint, user, pass, lihat, masuk}) c.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(welcome);
        form.add(Box.createVerticalStrut(4));
        form.add(hint);
        form.add(Box.createVerticalStrut(30));
        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(user);
        form.add(Box.createVerticalStrut(16));
        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(pass);
        form.add(Box.createVerticalStrut(8));
        form.add(lihat);
        form.add(Box.createVerticalStrut(24));
        form.add(masuk);
        right.add(form);
        return right;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Ui.font(Font.BOLD, 12));
        l.setForeground(Ui.NAVY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void login() {
        try {
            Optional<String> nama = auth.login(user.getText(), new String(pass.getPassword()));
            if (nama.isPresent()) { new MainFrame(nama.get()).setVisible(true); dispose(); }
            else {
                pass.setText("");
                pass.requestFocusInWindow();
                JOptionPane.showMessageDialog(this, "Username atau password-nya belum cocok. Coba cek lagi ya.", "Gagal masuk",
                        JOptionPane.WARNING_MESSAGE, Ui.maskot(56, Ui.Mood.WORRY));
            }
        } catch (Exception ex) { Ui.error(this, ex); }
    }
}
