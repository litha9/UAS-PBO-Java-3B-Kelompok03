package id.booking.view;

import id.booking.model.Pelanggan;
import id.booking.service.PelangganService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Manajemen pelanggan: CRUD dan pencarian nama/telepon. */
public class PelangganPanel extends JPanel implements Ui.Refreshable {
    private final Component induk;
    private final PelangganService service = new PelangganService();
    private final DefaultTableModel model = Ui.model("ID", "Nama", "Telepon");
    private final JTable tabel = Ui.tabel(model);
    private final JTextField nama = new JTextField(16), telepon = new JTextField(14), cari = new JTextField(14);

    PelangganPanel(Component induk) {
        super();
        this.induk = induk;
        JPanel form = Ui.toolbar();
        Ui.placeholder(nama, "Nama pelanggan");
        Ui.placeholder(telepon, "08xxxxxxxxxx");
        form.add(new JLabel("Nama")); form.add(nama);
        form.add(new JLabel("Telepon")); form.add(telepon);
        JButton tambah = new JButton("Tambah"), ubah = new JButton("Ubah"), hapus = new JButton("Hapus"), bersih = new JButton("Bersihkan");
        Ui.styleButton(tambah, true);
        Ui.styleButton(ubah, new Color(37, 99, 235));
        Ui.styleButton(hapus, new Color(220, 38, 38));
        Ui.styleButton(bersih, false);
        for (JButton b : new JButton[]{tambah, ubah, hapus, bersih}) form.add(b);
        JPanel cariPanel = Ui.toolbar();
        JButton cariBtn = new JButton("Cari"), semua = new JButton("Tampilkan Semua");
        Ui.placeholder(cari, "Cari nama atau nomor telepon...");
        cari.setColumns(20);
        Ui.styleButton(cariBtn, false); Ui.styleButton(semua, false);
        cariPanel.add(cari); cariPanel.add(cariBtn); cariPanel.add(semua);
        Ui.susunHalaman(this, Ui.pageHeader("Data Pelanggan", "Daftar teman-teman yang sering booking lapangan.", Ui.Kind.PEOPLE, Ui.CORAL), form, cariPanel);
        Ui.pesanKosong(tabel, "Belum ada pelanggan yang cocok.");
        add(Ui.tableCard(tabel), BorderLayout.CENTER);

        tambah.addActionListener(e -> aksi(() -> { service.tambah(nama.getText(), telepon.getText()); bersihForm(); }));
        ubah.addActionListener(e -> {
            int id = idTerpilih();
            if (id < 0) { Ui.info(this, "Pilih pelanggan terlebih dahulu."); return; }
            aksi(() -> service.ubah(id, nama.getText(), telepon.getText()));
        });
        hapus.addActionListener(e -> {
            int id = idTerpilih();
            if (id < 0) { Ui.info(this, "Pilih pelanggan terlebih dahulu."); return; }
            if (Ui.konfirmasi(this, "Hapus pelanggan terpilih?")) aksi(() -> { service.hapus(id); bersihForm(); });
        });
        bersih.addActionListener(e -> bersihForm());
        cariBtn.addActionListener(e -> refresh());
        cari.addActionListener(e -> refresh());
        semua.addActionListener(e -> { cari.setText(""); refresh(); });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || tabel.getSelectedRow() < 0) return;
            int m = tabel.convertRowIndexToModel(tabel.getSelectedRow());
            nama.setText(String.valueOf(model.getValueAt(m, 1)));
            telepon.setText(String.valueOf(model.getValueAt(m, 2)));
        });
    }

    private interface Aksi { void jalankan() throws Exception; }

    private void aksi(Aksi a) {
        try { a.jalankan(); refresh(); } catch (Exception ex) { Ui.error(induk, ex); }
    }

    private int idTerpilih() {
        int r = tabel.getSelectedRow();
        return r < 0 ? -1 : (Integer) model.getValueAt(tabel.convertRowIndexToModel(r), 0);
    }

    private void bersihForm() { nama.setText(""); telepon.setText(""); tabel.clearSelection(); }

    @Override
    public void refresh() {
        try {
            model.setRowCount(0);
            for (Pelanggan p : service.cari(cari.getText())) model.addRow(new Object[]{p.id(), p.nama(), p.telepon()});
        } catch (Exception ex) {
            Ui.error(induk, ex);
        }
    }
}
