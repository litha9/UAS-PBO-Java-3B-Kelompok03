package id.booking.rules;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Aturan DP 50%, Full Payment, pelunasan, dan turunan status pembayaran. */
public final class PembayaranRules {

    public enum Jenis { DP, FULL, PELUNASAN, REFUND }

    private static final BigDecimal SETENGAH = new BigDecimal("0.50");

    private PembayaranRules() {}

    public static BigDecimal dp(BigDecimal total) {
        return total.multiply(SETENGAH).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal sisa(BigDecimal total, BigDecimal dibayar) {
        return total.subtract(dibayar).max(BigDecimal.ZERO).setScale(2);
    }

    /**
     * Menentukan nominal yang harus dicatat untuk jenis pembayaran tertentu.
     * @param diminta nominal input admin; hanya dipakai untuk PELUNASAN
     * @param dibayar total bersih yang sudah diterima (pembayaran - refund)
     */
    public static BigDecimal tentukanJumlah(Jenis jenis, BigDecimal total, BigDecimal dibayar, BigDecimal diminta) {
        switch (jenis) {
            case DP:
                if (dibayar.signum() != 0) throw new AturanBisnisException("DP hanya dapat dicatat sebagai pembayaran pertama.");
                return dp(total);
            case FULL:
                if (dibayar.signum() != 0) throw new AturanBisnisException("Full Payment hanya dapat dicatat sebagai pembayaran pertama.");
                return total.setScale(2);
            case PELUNASAN:
                if (dibayar.signum() == 0) throw new AturanBisnisException("Belum ada DP. Pilih DP 50% atau Full Payment.");
                BigDecimal sisa = sisa(total, dibayar);
                if (sisa.signum() == 0) throw new AturanBisnisException("Booking sudah lunas.");
                if (diminta == null || diminta.signum() <= 0) throw new AturanBisnisException("Nominal pelunasan harus lebih dari Rp0.");
                if (diminta.compareTo(sisa) > 0) throw new AturanBisnisException("Nominal melebihi sisa tagihan.");
                return diminta.setScale(2, RoundingMode.HALF_UP);
            default:
                throw new AturanBisnisException("Jenis pembayaran tidak valid.");
        }
    }

    /** Status pembayaran dari total tagihan dan pembayaran bersih. REFUNDED ditetapkan terpisah saat refund. */
    public static String status(BigDecimal total, BigDecimal dibayar) {
        if (dibayar.signum() <= 0) return "UNPAID";
        return dibayar.compareTo(total) >= 0 ? "PAID" : "PARTIAL";
    }
}
