package id.booking.view;

import id.booking.model.Lapangan;
import id.booking.service.LapanganService;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Manajemen lapangan: CRUD, pencarian/filter, dan perubahan status (maintenance). */
public class LapanganPanel extends JPanel implements Ui.Refreshable {
    private final Component induk;
    private final LapanganService service = new LapanganService();
    private final DefaultTableModel model = Ui.model("ID", "Nama", "Jenis", "Status");
    private final JTable tabel = Ui.tabel(model);
    private final List<Lapangan> data = new ArrayList<>(); // Collection Framework: cache hasil query

    private final JTextField nama = new JTextField(14);
    private final JComboBox<String> jenis = new JComboBox<>(new String[]{"FUTSAL", "BADMINTON"});
    private final JComboBox<String> status = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE", "MAINTENANCE"});
    private final JTextField cari = new JTextField(12);
    private final JComboBox<String> filterJenis = new JComboBox<>(new String[]{"Semua jenis", "FUTSAL", "BADMINTON"});
    private final JComboBox<String> filterStatus = new JComboBox<>(new String[]{"Semua status", "ACTIVE", "INACTIVE", "MAINTENANCE"});

    LapanganPanel(Component induk) {
        super();
        this.induk = induk;

        JPanel form = Ui.toolbar();
        Ui.placeholder(nama, "mis. Futsal A");
        form.add(new JLabel("Nama")); form.add(nama);
        form.add(new JLabel("Jenis")); form.add(jenis);
        form.add(new JLabel("Status")); form.add(status);
        JButton tambah = new JButton("Tambah"), ubah = new JButton("Ubah"), hapus = new JButton("Hapus"),
                bersih = new JButton("Bersihkan"), maint = new JButton("Set Maintenance");
        Ui.styleButton(tambah, true);
        Ui.styleButton(ubah, new Color(37, 99, 235));
        Ui.styleButton(hapus, new Color(220, 38, 38));
        Ui.styleButton(bersih, false);
        Ui.styleButton(maint, new Color(217, 119, 6));
        for (JButton b : new JButton[]{tambah, ubah, hapus, bersih, maint}) form.add(b);

        JPanel cariPanel = Ui.toolbar();
        JButton cariBtn = new JButton("Cari");
        Ui.styleButton(cariBtn, false);
        Ui.placeholder(cari, "Cari nama lapangan...");
        cari.setColumns(16);
        cariPanel.add(cari);
        cariPanel.add(filterJenis); cariPanel.add(filterStatus); cariPanel.add(cariBtn);

        Ui.susunHalaman(this, Ui.pageHeader("Data Lapangan", "Atur lapangan futsal & badminton kamu: tambah, ubah, atau tandai lagi maintenance.", Ui.Kind.COURT, Ui.GREEN), form, cariPanel);
        Ui.pesanKosong(tabel, "Belum ada lapangan. Tambahkan yang pertama di atas ya!");
        add(Ui.tableCard(tabel), BorderLayout.CENTER);
        add(Ui.catatan("Tarif ditentukan otomatis oleh sistem berdasarkan jenis lapangan, hari, dan jam (tidak diatur per lapangan)."), BorderLayout.SOUTH);

        tambah.addActionListener(e -> aksi(() -> { service.tambah(nama.getText(), (String) jenis.getSelectedItem()); bersihForm(); }));
        ubah.addActionListener(e -> ubah(null));
        maint.addActionListener(e -> ubah("MAINTENANCE"));
        hapus.addActionListener(e -> {
        int id = idTerpilih();
        if (id < 0) {
            Ui.info(this, "Pilih lapangan terlebih dahulu.");
            return;
        }

        if (Ui.konfirmasi(this, "Hapus lapangan terpilih? (hanya bisa jika belum punya transaksi)"))
            aksi(() -> {
                service.hapus(id);
                bersihForm();
            });
    });
        bersih.addActionListener(e -> bersihForm());
        cariBtn.addActionListener(e -> refresh());
        cari.addActionListener(e -> refresh());
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) isiForm(); });
    }

    private interface Aksi { void jalankan() throws Exception; }

    private void aksi(Aksi a) {
        try { a.jalankan(); refresh(); } catch (Exception ex) { Ui.error(induk, ex); }
    }

    private void ubah(String paksaStatus) {
        int id = idTerpilih();
        if (id < 0) { Ui.info(this, "Pilih lapangan terlebih dahulu."); return; }
        try {
            String st = paksaStatus != null ? paksaStatus : (String) status.getSelectedItem();
            int terdampak = service.ubah(id, nama.getText(), (String) jenis.getSelectedItem(), st);
            if (terdampak > 0) {
                Ui.info(this, "Status diubah menjadi " + st + ".\nPerhatian: ada " + terdampak
                        + " booking aktif mendatang pada lapangan ini. Booking baru ditolak, tetapi booking lama perlu dijadwalkan ulang atau dibatalkan (pengelola) secara manual.");
            }
            refresh();
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
    }

    private int idTerpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 ? -1 : (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
    }

    private void isiForm() {
        int r = tabel.getSelectedRow();
        if (r < 0) return;
        int m = tabel.convertRowIndexToModel(r);
        nama.setText(String.valueOf(model.getValueAt(m, 1)));
        jenis.setSelectedItem(model.getValueAt(m, 2));
        status.setSelectedItem(model.getValueAt(m, 3));
    }

    private void bersihForm() { nama.setText(""); tabel.clearSelection(); }

    @Override
    public void refresh() {
        try {
            String j = filterJenis.getSelectedIndex() == 0 ? null : (String) filterJenis.getSelectedItem();
            String s = filterStatus.getSelectedIndex() == 0 ? null : (String) filterStatus.getSelectedItem();
            data.clear();
            data.addAll(service.cari(cari.getText(), j, s));
            model.setRowCount(0);
            for (Lapangan l : data) model.addRow(new Object[]{l.getId(), l.getNama(), l.getJenis().name(), l.getStatus()});
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
    }
}
