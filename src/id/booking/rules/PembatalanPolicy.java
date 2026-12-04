package id.booking.rules;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Kebijakan pembatalan (SRS): batas 24 jam sebelum penggunaan.
 * - Lebih dari 24 jam: DP/pembayaran dikembalikan.
 * - Kurang dari atau sama dengan 24 jam: DP tidak dapat dikembalikan.
 * - Dibatalkan karena pengelola tidak dapat menyediakan lapangan: dikembalikan penuh.
 */
public final class PembatalanPolicy {

    public record Hasil(boolean dikembalikan, BigDecimal jumlahRefund, String penjelasan) {}

    private PembatalanPolicy() {}

    public static Hasil evaluasi(LocalDateTime awalPenggunaan, LocalDateTime sekarang,
                                 boolean olehPengelola, BigDecimal dibayar) {
        BigDecimal bayar = dibayar.max(BigDecimal.ZERO).setScale(2);
        if (olehPengelola) {
            return new Hasil(bayar.signum() > 0, bayar,
                    "Dibatalkan oleh pengelola: pembayaran dikembalikan penuh.");
        }
        // "lebih dari 24 jam" -> tepat 24 jam TIDAK termasuk
        boolean lebihDari24Jam = awalPenggunaan.minusHours(24).isAfter(sekarang);
        if (lebihDari24Jam) {
            return new Hasil(bayar.signum() > 0, bayar,
                    "Pembatalan lebih dari 24 jam sebelum penggunaan: pembayaran dikembalikan.");
        }
        return new Hasil(false, BigDecimal.ZERO.setScale(2),
                "Pembatalan kurang dari atau sama dengan 24 jam: DP/pembayaran tidak dapat dikembalikan.");
    }
}
