package id.booking.rules;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Perhitungan tarif resmi (SRS v1.1). Tarif ditentukan otomatis dari jenis
 * lapangan, hari, dan jam slot. Nominal adalah tarif final (bukan multiplier).
 */
public final class TarifService {

    public enum Jenis { FUTSAL, BADMINTON }

    public enum Kategori { REGULER, PEAK_HOUR, WEEKEND }

    /** Harga satu slot 1 jam. */
    public record SlotHarga(LocalDate tanggal, int jamMulai, Kategori kategori, BigDecimal harga) {
        public int jamSelesai() { return jamMulai + 1; }
    }

    private static final Map<Jenis, Map<Kategori, BigDecimal>> TARIF = new EnumMap<>(Jenis.class); // Collection Framework

    static {
        TARIF.put(Jenis.BADMINTON, tarif(50_000, 65_000, 70_000));
        TARIF.put(Jenis.FUTSAL, tarif(100_000, 130_000, 135_000));
    }

    private TarifService() {}

    private static Map<Kategori, BigDecimal> tarif(long reguler, long peak, long weekend) {
        Map<Kategori, BigDecimal> m = new EnumMap<>(Kategori.class); // Collection Framework
        m.put(Kategori.REGULER, BigDecimal.valueOf(reguler).setScale(2));
        m.put(Kategori.PEAK_HOUR, BigDecimal.valueOf(peak).setScale(2));
        m.put(Kategori.WEEKEND, BigDecimal.valueOf(weekend).setScale(2));
        return m;
    }

    /** Sabtu/Minggu selalu WEEKEND; Senin-Jumat: 08-17 REGULER, 17-23 PEAK_HOUR. */
    public static Kategori kategori(LocalDate tanggal, int jamMulai) {
        if (jamMulai < OperasionalRules.JAM_BUKA || jamMulai >= OperasionalRules.JAM_TUTUP) {
            throw new AturanBisnisException("Jam " + String.format("%02d.00", jamMulai) + " di luar jam operasional.");
        }
        DayOfWeek d = tanggal.getDayOfWeek();
        if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) return Kategori.WEEKEND;
        return jamMulai >= 17 ? Kategori.PEAK_HOUR : Kategori.REGULER;
    }

    public static BigDecimal harga(Jenis jenis, Kategori kategori) {
        return TARIF.get(jenis).get(kategori);
    }

    /** Menghitung harga setiap slot secara terpisah (kategori dapat berganti di tengah booking). */
    public static List<SlotHarga> hitung(Jenis jenis, LocalDate tanggal, int jamMulai, int durasi) {
        List<SlotHarga> hasil = new ArrayList<>();
        for (int jam = jamMulai; jam < jamMulai + durasi; jam++) {
            Kategori k = kategori(tanggal, jam);
            hasil.add(new SlotHarga(tanggal, jam, k, harga(jenis, k)));
        }
        return hasil;
    }

    public static BigDecimal total(List<SlotHarga> slots) {
        BigDecimal t = BigDecimal.ZERO.setScale(2);
        for (SlotHarga s : slots) t = t.add(s.harga());
        return t;
    }
}
