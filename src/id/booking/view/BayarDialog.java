package id.booking.view;

import id.booking.model.BookingRow;
import id.booking.rules.PembayaranRules;
import id.booking.rules.PembayaranRules.Jenis;
import id.booking.service.BookingService;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;

/** Dialog pencatatan DP, Full Payment, atau pelunasan. */
class BayarDialog extends JDialog {
    private final BookingRow b;
    private final JComboBox<String> jenis;
    private final JTextField nominal = new JTextField(12);
    private final JComboBox<String> metode = new JComboBox<>(new String[]{"CASH", "TRANSFER"});
    private final JLabel rekening = new JLabel(Ui.INFO_REKENING_DUMMY);
    private boolean tersimpan = false;

    BayarDialog(Frame induk, BookingRow b) {
        super(induk, "Pembayaran Booking #" + b.id(), true);
        this.b = b;
        boolean belumAdaPembayaran = b.dibayar().signum() == 0;
        jenis = new JComboBox<>(belumAdaPembayaran ? new String[]{"DP 50%", "Full Payment"} : new String[]{"Pelunasan"});

        JPanel f = new JPanel(new GridLayout(0, 2, 6, 6));
        f.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        f.add(new JLabel("Total tagihan")); f.add(new JLabel(Ui.rp(b.total())));
        f.add(new JLabel("Sudah dibayar")); f.add(new JLabel(Ui.rp(b.dibayar())));
        f.add(new JLabel("Sisa tagihan")); f.add(new JLabel(Ui.rp(b.sisa())));
        f.add(new JLabel("Jenis")); f.add(jenis);
        f.add(new JLabel("Nominal (Rp)")); f.add(nominal);
        f.add(new JLabel("Metode")); f.add(metode);
        rekening.setFont(Ui.font(Font.BOLD, 12));
        rekening.setForeground(new Color(37, 99, 155));
        rekening.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));
        f.add(new JLabel("Rekening transfer")); f.add(rekening);
        rekening.setVisible(false);
        metode.addActionListener(e -> rekening.setVisible("TRANSFER".equals(metode.getSelectedItem())));
        JButton simpan = new JButton("Simpan Pembayaran"), batal = new JButton("Batal");
        Ui.styleButton(simpan, true); Ui.styleButton(batal, false);
        JPanel t = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        t.add(batal); t.add(simpan);
        add(f, BorderLayout.CENTER);
        add(t, BorderLayout.SOUTH);

        jenis.addActionListener(e -> isiNominal());
        isiNominal();
        batal.addActionListener(e -> dispose());
        simpan.addActionListener(e -> simpan());
        pack();
        setLocationRelativeTo(induk);
    }

    private Jenis jenisTerpilih() {
        String s = (String) jenis.getSelectedItem();
        return s.startsWith("DP") ? Jenis.DP : s.startsWith("Full") ? Jenis.FULL : Jenis.PELUNASAN;
    }

    private void isiNominal() {
        Jenis j = jenisTerpilih();
        BigDecimal v = j == Jenis.DP ? PembayaranRules.dp(b.total()) : j == Jenis.FULL ? b.total() : b.sisa();
        nominal.setText(v.setScale(0).toPlainString());
        nominal.setEditable(j == Jenis.PELUNASAN); // DP dan Full ditetapkan sistem
    }

    private void simpan() {
        try {
            BigDecimal diminta = null;
            if (jenisTerpilih() == Jenis.PELUNASAN) {
                try { diminta = new BigDecimal(nominal.getText().trim().replace(".", "")); }
                catch (NumberFormatException ex) { throw new id.booking.rules.AturanBisnisException("Nominal harus berupa angka."); }
            }
            BigDecimal baru = new BookingService().bayar(b.id(), jenisTerpilih(), diminta, (String) metode.getSelectedItem());
            tersimpan = true;
            Ui.info(this, "Pembayaran tersimpan.\nTotal dibayar: " + Ui.rp(baru) + " dari " + Ui.rp(b.total())
                    + "\nSisa: " + Ui.rp(b.total().subtract(baru).max(BigDecimal.ZERO)));
            dispose();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    boolean tersimpan() { return tersimpan; }
}
