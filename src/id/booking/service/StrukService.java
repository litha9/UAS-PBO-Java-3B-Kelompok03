package id.booking.service;

import id.booking.config.DB;
import id.booking.model.BookingRow;
import id.booking.rules.Waktu;

import java.math.BigDecimal;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Membuat struk pembayaran (teks) untuk satu booking. */
public class StrukService {
    private static final DecimalFormat RP = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("id-ID")));
    private static final int LEBAR = 46;

    public static String rupiah(BigDecimal n) { return "Rp" + RP.format(n); }

    public String buat(int bookingId) throws SQLException {
        BookingRow b = new BookingService().ambil(bookingId);
        StringBuilder sb = new StringBuilder();
        garis(sb, '=');
        tengah(sb, "STRUK PEMBAYARAN");
        tengah(sb, "BOOKING LAPANGAN FUTSAL & BADMINTON");
        garis(sb, '=');
        baris(sb, "No. Booking", "#" + b.id());
        baris(sb, "Dicetak", Waktu.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));
        baris(sb, "Pelanggan", b.pelanggan());
        baris(sb, "Telepon", b.telepon());
        baris(sb, "Lapangan", b.lapangan() + " (" + b.jenis() + ")");
        String statusBayar = "PARTIAL".equals(b.statusPembayaran()) ? "DP"
                : "PAID".equals(b.statusPembayaran()) ? "LUNAS"
                : "UNPAID".equals(b.statusPembayaran()) ? "BELUM BAYAR" : b.statusPembayaran();
        baris(sb, "Status", b.statusBooking() + " / " + statusBayar);
        garis(sb, '-');
        sb.append("RINCIAN SLOT\n");
        try (Connection c = DB.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT tanggal_pakai,jam_mulai,jam_selesai,kategori_tarif,harga FROM detail_booking WHERE booking_id=? ORDER BY tanggal_pakai,jam_mulai")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String kiri = rs.getDate(1) + " " + hm(rs.getTime(2)) + "-" + hm(rs.getTime(3)) + " " + rs.getString(4);
                        baris(sb, kiri, rupiah(rs.getBigDecimal(5)));
                    }
                }
            }
            garis(sb, '-');
            baris(sb, "TOTAL TAGIHAN", rupiah(b.total()));
            sb.append("RIWAYAT PEMBAYARAN\n");
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT tanggal_bayar,jenis,metode,jumlah FROM pembayaran WHERE booking_id=? ORDER BY tanggal_bayar,id")) {
                ps.setInt(1, bookingId);
                try (ResultSet rs = ps.executeQuery()) {
                    boolean ada = false;
                    while (rs.next()) {
                        ada = true;
                        boolean refund = "REFUND".equals(rs.getString(2));
                        String kiri = rs.getTimestamp(1).toLocalDateTime().format(DateTimeFormatter.ofPattern("dd-MM-yy HH:mm"))
                                + " " + rs.getString(2) + " (" + rs.getString(3) + ")";
                        baris(sb, kiri, (refund ? "-" : "") + rupiah(rs.getBigDecimal(4)));
                    }
                    if (!ada) sb.append("  (belum ada pembayaran)\n");
                }
            }
        }
        garis(sb, '-');
        baris(sb, "TOTAL DIBAYAR", rupiah(b.dibayar()));
        baris(sb, "SISA TAGIHAN", rupiah(b.sisa()));
        garis(sb, '=');
        tengah(sb, "Terima kasih");
        return sb.toString();
    }


    /** Menyimpan struk sebagai PDF sederhana tanpa dependensi eksternal. */
    public void simpanPdf(String teks, Path tujuan) throws IOException {
        StringBuilder stream = new StringBuilder("BT\n/F1 10 Tf\n50 790 Td\n14 TL\n");
        String[] lines = teks.split("\\R");
        int count = 0;
        for (String line : lines) {
            if (count++ >= 50) break;
            String safe = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                    .replace("—", "-").replace("–", "-").replace("•", "*").replace("·", "-");
            safe = safe.replaceAll("[^\\x20-\\x7E]", "?");
            stream.append('(').append(safe).append(") Tj\nT*\n");
        }
        stream.append("ET");
        byte[] content = stream.toString().getBytes(StandardCharsets.ISO_8859_1);
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        java.util.List<Integer> offsets = new java.util.ArrayList<>();
        write(pdf, "%PDF-1.4\n%ArenaGo\n");
        offsets.add(pdf.size()); write(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offsets.add(pdf.size()); write(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        offsets.add(pdf.size()); write(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");
        offsets.add(pdf.size()); write(pdf, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>\nendobj\n");
        offsets.add(pdf.size()); write(pdf, "5 0 obj\n<< /Length " + content.length + " >>\nstream\n");
        pdf.write(content); write(pdf, "\nendstream\nendobj\n");
        int xref = pdf.size(); write(pdf, "xref\n0 6\n0000000000 65535 f \n");
        for (int offset : offsets) write(pdf, String.format(Locale.ROOT, "%010d 00000 n \n", offset));
        write(pdf, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF");
        Files.write(tujuan, pdf.toByteArray());
    }

    private static void write(ByteArrayOutputStream out, String value) throws IOException {
        out.write(value.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static String hm(Time t) { return t.toLocalTime().toString(); }
    private static void garis(StringBuilder sb, char ch) { sb.append(String.valueOf(ch).repeat(LEBAR)).append('\n'); }
    private static void tengah(StringBuilder sb, String s) {
        sb.append(" ".repeat(Math.max(0, (LEBAR - s.length()) / 2))).append(s).append('\n');
    }
    private static void baris(StringBuilder sb, String kiri, String kanan) {
        int spasi = Math.max(1, LEBAR - kiri.length() - kanan.length());
        sb.append(kiri).append(" ".repeat(spasi)).append(kanan).append('\n');
    }
}
