package id.booking;

import id.booking.rules.*;
import id.booking.rules.TarifService.Jenis;
import id.booking.rules.TarifService.Kategori;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Unit test aturan bisnis tanpa database dan tanpa library tambahan.
 * Jalankan: java -cp out id.booking.RulesTest   (exit code 1 jika ada yang gagal)
 */
public class RulesTest {
    static int lulus = 0, gagal = 0;

    // 2026-11-09 = Senin, 2026-11-14 = Sabtu, 2026-11-15 = Minggu
    static final LocalDate SENIN = LocalDate.of(2026, 11, 9);
    static final LocalDate SABTU = LocalDate.of(2026, 11, 14);
    static final LocalDate MINGGU = LocalDate.of(2026, 11, 15);
    static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 11, 2, 10, 0); // Senin

    static BigDecimal rp(long n) { return BigDecimal.valueOf(n).setScale(2); }

    static void cek(String nama, Object diharapkan, Object aktual) {
        if (diharapkan.equals(aktual)) { lulus++; System.out.println("PASS  " + nama); }
        else { gagal++; System.out.println("FAIL  " + nama + " -> diharapkan " + diharapkan + ", aktual " + aktual); }
    }

    static void cekDitolak(String nama, Runnable aksi) {
        try { aksi.run(); gagal++; System.out.println("FAIL  " + nama + " -> seharusnya ditolak"); }
        catch (AturanBisnisException e) { lulus++; System.out.println("PASS  " + nama + "  [" + e.getMessage() + "]"); }
    }

    static BigDecimal totalTarif(Jenis j, LocalDate d, int mulai, int durasi) {
        return TarifService.total(TarifService.hitung(j, d, mulai, durasi));
    }

    public static void main(String[] args) {
        // ---- Tarif: contoh dari baseline ----
        cek("Badminton Senin 16-17 = 50.000", rp(50_000), totalTarif(Jenis.BADMINTON, SENIN, 16, 1));
        cek("Badminton Senin 17-18 = 65.000", rp(65_000), totalTarif(Jenis.BADMINTON, SENIN, 17, 1));
        cek("Badminton Sabtu 19-20 = 70.000", rp(70_000), totalTarif(Jenis.BADMINTON, SABTU, 19, 1));
        cek("Futsal Senin 16-17 = 100.000", rp(100_000), totalTarif(Jenis.FUTSAL, SENIN, 16, 1));
        cek("Futsal Senin 17-18 = 130.000", rp(130_000), totalTarif(Jenis.FUTSAL, SENIN, 17, 1));
        cek("Futsal Minggu 19-20 = 135.000", rp(135_000), totalTarif(Jenis.FUTSAL, MINGGU, 19, 1));
        cek("Badminton Senin 16-18 lintas kategori = 115.000", rp(115_000), totalTarif(Jenis.BADMINTON, SENIN, 16, 2));
        cek("Kategori Sabtu malam tetap WEEKEND (bukan Peak)", Kategori.WEEKEND, TarifService.kategori(SABTU, 21));
        cek("Kategori Minggu pagi = WEEKEND", Kategori.WEEKEND, TarifService.kategori(MINGGU, 8));
        cek("Kategori Senin 08 = REGULER", Kategori.REGULER, TarifService.kategori(SENIN, 8));
        cek("Kategori Jumat 22 = PEAK_HOUR", Kategori.PEAK_HOUR, TarifService.kategori(LocalDate.of(2026, 11, 13), 22));
        cek("Futsal Sabtu 08-23 (15 slot) = 15 x 135.000", rp(15 * 135_000L), totalTarif(Jenis.FUTSAL, SABTU, 8, 15));
        cek("Futsal Senin 08-23 = 9x100.000 + 6x130.000", rp(9 * 100_000L + 6 * 130_000L), totalTarif(Jenis.FUTSAL, SENIN, 8, 15));
        cek("Jumlah slot per hari = 15", 15, OperasionalRules.JUMLAH_SLOT_PER_HARI);
        cekDitolak("Tarif jam 07 ditolak", () -> TarifService.kategori(SENIN, 7));
        cekDitolak("Tarif jam 23 ditolak", () -> TarifService.kategori(SENIN, 23));

        // ---- Validasi operasional ----
        OperasionalRules.validasi(SENIN.plusDays(1), 8, 1, SEKARANG);
        cek("Slot pertama 08-09 diterima", true, true);
        OperasionalRules.validasi(SENIN.plusDays(1), 22, 1, SEKARANG);
        cek("Slot terakhir 22-23 diterima", true, true);
        cekDitolak("Mulai 07.00 ditolak", () -> OperasionalRules.validasi(SENIN.plusDays(1), 7, 1, SEKARANG));
        cekDitolak("Berakhir 24.00 ditolak (22 + 2 jam)", () -> OperasionalRules.validasi(SENIN.plusDays(1), 22, 2, SEKARANG));
        cekDitolak("Mulai 23.00 ditolak", () -> OperasionalRules.validasi(SENIN.plusDays(1), 23, 1, SEKARANG));
        cekDitolak("Durasi 0 ditolak", () -> OperasionalRules.validasi(SENIN.plusDays(1), 10, 0, SEKARANG));
        OperasionalRules.validasi(SEKARANG.toLocalDate().plusDays(30), 10, 1, SEKARANG);
        cek("Hari ke-30 diterima", true, true);
        cekDitolak("Hari ke-31 ditolak", () -> OperasionalRules.validasi(SEKARANG.toLocalDate().plusDays(31), 10, 1, SEKARANG));
        cekDitolak("Kemarin ditolak", () -> OperasionalRules.validasi(SEKARANG.toLocalDate().minusDays(1), 10, 1, SEKARANG));
        cekDitolak("Hari ini slot 08.00 (sekarang 10.00) ditolak", () -> OperasionalRules.validasi(SEKARANG.toLocalDate(), 8, 1, SEKARANG));
        cekDitolak("Hari ini slot 09.00 (sudah lewat) ditolak", () -> OperasionalRules.validasi(SEKARANG.toLocalDate(), 9, 1, SEKARANG));
        OperasionalRules.validasi(SEKARANG.toLocalDate(), 10, 1, SEKARANG);
        cek("Hari ini slot 10.00 tepat sekarang diterima", true, true);
        OperasionalRules.validasi(SEKARANG.toLocalDate(), 15, 2, SEKARANG);
        cek("Hari ini slot 15-17 (belum lewat) diterima", true, true);

        // ---- Pembayaran ----
        BigDecimal total = rp(115_000);
        cek("DP 50% dari 115.000 = 57.500", rp(57_500), PembayaranRules.dp(total));
        cek("Jumlah DP", rp(57_500), PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.DP, total, rp(0), null));
        cek("Jumlah Full", rp(115_000), PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.FULL, total, rp(0), null));
        cek("Pelunasan sebagian 20.000", rp(20_000), PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.PELUNASAN, total, rp(57_500), rp(20_000)));
        cek("Pelunasan sisa 57.500", rp(57_500), PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.PELUNASAN, total, rp(57_500), rp(57_500)));
        cekDitolak("Pelunasan melebihi sisa ditolak", () -> PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.PELUNASAN, total, rp(57_500), rp(60_000)));
        cekDitolak("Pelunasan tanpa DP ditolak", () -> PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.PELUNASAN, total, rp(0), rp(10_000)));
        cekDitolak("DP kedua kali ditolak", () -> PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.DP, total, rp(57_500), null));
        cekDitolak("Pelunasan saat sudah lunas ditolak", () -> PembayaranRules.tentukanJumlah(PembayaranRules.Jenis.PELUNASAN, total, rp(115_000), rp(1)));
        cek("Status UNPAID", "UNPAID", PembayaranRules.status(total, rp(0)));
        cek("Status PARTIAL setelah DP", "PARTIAL", PembayaranRules.status(total, rp(57_500)));
        cek("Status PAID setelah full", "PAID", PembayaranRules.status(total, rp(115_000)));
        cek("Sisa setelah DP = 57.500", rp(57_500), PembayaranRules.sisa(total, rp(57_500)));
        cek("Sisa setelah Full = 0", rp(0), PembayaranRules.sisa(total, rp(115_000)));

        // ---- Pembatalan ----
        LocalDateTime pakai = LocalDateTime.of(2026, 11, 10, 18, 0);
        PembatalanPolicy.Hasil h1 = PembatalanPolicy.evaluasi(pakai, pakai.minusHours(25), false, rp(57_500));
        cek("Batal 25 jam sebelum: dikembalikan", true, h1.dikembalikan());
        cek("Batal 25 jam sebelum: refund 57.500", rp(57_500), h1.jumlahRefund());
        PembatalanPolicy.Hasil h2 = PembatalanPolicy.evaluasi(pakai, pakai.minusHours(24), false, rp(57_500));
        cek("Batal tepat 24 jam: tidak dikembalikan", false, h2.dikembalikan());
        PembatalanPolicy.Hasil h3 = PembatalanPolicy.evaluasi(pakai, pakai.minusHours(3), false, rp(57_500));
        cek("Batal 3 jam sebelum: refund 0", rp(0), h3.jumlahRefund());
        PembatalanPolicy.Hasil h4 = PembatalanPolicy.evaluasi(pakai, pakai.minusHours(3), true, rp(57_500));
        cek("Batal oleh pengelola (3 jam): refund penuh", rp(57_500), h4.jumlahRefund());
        PembatalanPolicy.Hasil h5 = PembatalanPolicy.evaluasi(pakai, pakai.minusHours(48), false, rp(0));
        cek("Batal >24 jam tanpa pembayaran: tidak ada refund", false, h5.dikembalikan());

        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) System.exit(1);
    }
}
