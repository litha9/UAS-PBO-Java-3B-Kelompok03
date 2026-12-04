package id.booking.view;

import id.booking.model.Lapangan;
import id.booking.rules.OperasionalRules;
import id.booking.rules.Waktu;
import id.booking.service.JadwalService;
import id.booking.service.JadwalService.SlotTerisi;
import id.booking.service.LapanganService;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;  
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Grid jadwal: baris = jam (08-22), kolom = lapangan. Klik ganda slot kosong untuk membuat booking. */
public class JadwalPanel extends JPanel implements Ui.Refreshable {

    interface PilihSlot { void dipilih(int lapanganId, LocalDate tanggal, int jam); }

    private enum Keadaan { KOSONG, TERISI, LEWAT, MAINTENANCE, NONAKTIF }

    private record Sel(String teks, Keadaan keadaan) { @Override public String toString() { return teks; } }

    private final Component induk;
    private final PilihSlot callback;
    private final Ui.DateField tanggal = new Ui.DateField(Waktu.today());
    private final JTable tabel = new JTable();
    private final List<Lapangan> kolom = new ArrayList<>(); // Collection Framework
    private int barisSorot = -1, kolomSorot = -1;

    JadwalPanel(Component induk, PilihSlot callback) {
        super();
        this.induk = induk;
        this.callback = callback;

        JButton sebelum = new JButton(), sesudah = new JButton(), hariIni = new JButton("Hari ini");
        sebelum.setText("<"); sesudah.setText(">");
        Ui.styleButton(sebelum, false); Ui.styleButton(sesudah, false); Ui.styleButton(hariIni, true);
        JPanel atas = Ui.toolbar();
        atas.add(new JLabel("Tanggal"));
        atas.add(sebelum); atas.add(tanggal); atas.add(sesudah); atas.add(hariIni);
        atas.add(Box.createHorizontalStrut(14));
        atas.add(legenda("Tersedia", new Color(209, 250, 229), new Color(6, 95, 70)));
        atas.add(legenda("Terisi", new Color(254, 226, 226), new Color(153, 27, 27)));
        atas.add(legenda("Lewat", new Color(226, 232, 240), new Color(71, 85, 105)));
        atas.add(legenda("Maintenance / Nonaktif", new Color(254, 243, 199), new Color(146, 64, 14)));
        Ui.susunHalaman(this, Ui.pageHeader("Jadwal Lapangan", "Lihat slot yang masih kosong. Klik dua kali slot hijau buat langsung booking.", Ui.Kind.CALENDAR, Ui.BLUE), atas);
        add(Ui.tableCard(tabel), BorderLayout.CENTER);
        add(Ui.catatan("Tips: klik dua kali pada slot \"Tersedia\" untuk membuat booking baru."), BorderLayout.SOUTH);

        sebelum.addActionListener(e -> { tanggal.set(tanggal.get().minusDays(1)); refresh(); });
        sesudah.addActionListener(e -> { tanggal.set(tanggal.get().plusDays(1)); refresh(); });
        hariIni.addActionListener(e -> { tanggal.set(Waktu.today()); refresh(); });
        tanggal.addChangeListener(e -> refresh());

        tabel.setRowHeight(46);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFillsViewportHeight(true);
        tabel.setFont(Ui.font(Font.PLAIN, 12));
        tabel.setCellSelectionEnabled(false);
        tabel.setRowSelectionAllowed(false);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(100, 42));
        tabel.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setFont(Ui.font(Font.BOLD, 12));
                setForeground(Ui.NAVY);
                setBackground(new Color(241, 245, 249));
                setHorizontalAlignment(CENTER);
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER));
                return this;
            }
        });
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private Keadaan keadaan; private boolean kolomJam; private boolean sorot;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setHorizontalAlignment(CENTER);
                kolomJam = !(v instanceof Sel);
                keadaan = v instanceof Sel s ? s.keadaan() : null;
                sorot = keadaan == Keadaan.KOSONG && r == barisSorot && c == kolomSorot;
                setFont(Ui.font(kolomJam ? Font.BOLD : Font.PLAIN, 12));
                setForeground(kolomJam ? Ui.NAVY : Color.BLACK);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                return this;
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                Color latar, teks;
                if (kolomJam) { latar = new Color(248, 250, 252); teks = Ui.NAVY; }
                else switch (keadaan) {
                    case KOSONG -> { latar = sorot ? new Color(167, 243, 208) : new Color(209, 250, 229); teks = new Color(6, 95, 70); }
                    case TERISI -> { latar = new Color(254, 226, 226); teks = new Color(153, 27, 27); }
                    case LEWAT -> { latar = new Color(241, 245, 249); teks = new Color(148, 163, 184); }
                    default -> { latar = new Color(254, 243, 199); teks = new Color(146, 64, 14); }
                }
                g2.setColor(latar);
                if (kolomJam) g2.fillRect(0, 0, getWidth(), getHeight());
                else g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, 12, 12);
                g2.setFont(getFont());
                g2.setColor(teks);
                FontMetrics fm = g2.getFontMetrics();
                String s = getText();
                int maxW = getWidth() - 16;
                while (fm.stringWidth(s) > maxW && s.length() > 4) s = s.substring(0, s.length() - 2);
                if (!s.equals(getText())) s += "…";
                g2.drawString(s, (getWidth() - fm.stringWidth(s)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        });
        tabel.addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = tabel.rowAtPoint(e.getPoint()), c = tabel.columnAtPoint(e.getPoint());
                boolean kosong = r >= 0 && c >= 1 && tabel.getValueAt(r, c) instanceof Sel s && s.keadaan() == Keadaan.KOSONG;
                int br = kosong ? r : -1, bc = kosong ? c : -1;
                if (br != barisSorot || bc != kolomSorot) { barisSorot = br; kolomSorot = bc; tabel.repaint(); }
                tabel.setCursor(Cursor.getPredefinedCursor(kosong ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;
                int r = tabel.rowAtPoint(e.getPoint()), c = tabel.columnAtPoint(e.getPoint());
                if (r < 0 || c < 1) return;
                Object v = tabel.getValueAt(r, c);
                if (v instanceof Sel s && s.keadaan() == Keadaan.KOSONG) {
                    callback.dipilih(kolom.get(c - 1).getId(), tanggal.get(), OperasionalRules.JAM_BUKA + r);
                }
            }
        });
    }

    private static JLabel legenda(String teks, Color latar, Color huruf) {
        JLabel l = new JLabel(teks) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setForeground(huruf);
        l.setFont(Ui.font(Font.BOLD, 11));
        l.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return l;
    }

    @Override
    public void refresh() {
        try {
            LocalDate tgl = tanggal.get();
            kolom.clear();
            kolom.addAll(new LapanganService().semua());
            Map<String, SlotTerisi> terisi = new JadwalService().terisi(tgl);
            LocalDateTime sekarang = Waktu.now();

            String[] judul = new String[kolom.size() + 1];
            judul[0] = "Jam";
            for (int i = 0; i < kolom.size(); i++) judul[i + 1] = kolom.get(i).getNama() + " (" + kolom.get(i).getJenis() + ")";
            DefaultTableModel m = new DefaultTableModel(judul, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            for (int jam = OperasionalRules.JAM_BUKA; jam < OperasionalRules.JAM_TUTUP; jam++) {
                Object[] baris = new Object[kolom.size() + 1];
                baris[0] = String.format("%02d.00-%02d.00", jam, jam + 1);
                boolean lewat = LocalDateTime.of(tgl, LocalTime.of(jam, 0)).isBefore(sekarang);
                for (int i = 0; i < kolom.size(); i++) {
                    Lapangan l = kolom.get(i);
                    SlotTerisi t = terisi.get(JadwalService.kunci(l.getId(), jam));
                    Sel sel;
                    if (t != null) sel = new Sel("#" + t.bookingId() + " " + t.pelanggan() + " [" + t.statusBooking() + "]", Keadaan.TERISI);
                    else if ("MAINTENANCE".equals(l.getStatus())) sel = new Sel("Maintenance", Keadaan.MAINTENANCE);
                    else if ("INACTIVE".equals(l.getStatus())) sel = new Sel("Nonaktif", Keadaan.NONAKTIF);
                    else if (lewat) sel = new Sel("Lewat", Keadaan.LEWAT);
                    else sel = new Sel("Tersedia", Keadaan.KOSONG);
                    baris[i + 1] = sel;
                }
                m.addRow(baris);
            }
            tabel.setModel(m);
            tabel.getColumnModel().getColumn(0).setPreferredWidth(110);
            tabel.getColumnModel().getColumn(0).setMaxWidth(130);
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
    }
}
