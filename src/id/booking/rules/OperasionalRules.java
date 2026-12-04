package id.booking.rules;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Validasi jam operasional, durasi, slot yang sudah lewat, dan batas 30 hari. */
public final class OperasionalRules {
    public static final int JAM_BUKA = 8;
    public static final int JAM_TUTUP = 23;
    public static final int MAKS_HARI_KE_DEPAN = 30;
    public static final int JUMLAH_SLOT_PER_HARI = JAM_TUTUP - JAM_BUKA; // 15

    private OperasionalRules() {}

    /**
     * Memeriksa permintaan booking/reschedule berturut-turut mulai jamMulai selama durasi jam.
     * @throws AturanBisnisException jika ada aturan yang dilanggar
     */
    public static void validasi(LocalDate tanggal, int jamMulai, int durasi, LocalDateTime sekarang) {
        if (tanggal == null) throw new AturanBisnisException("Tanggal wajib diisi.");
        if (durasi < 1) throw new AturanBisnisException("Durasi minimum booking adalah 1 jam.");
        if (jamMulai < JAM_BUKA || jamMulai + durasi > JAM_TUTUP) {
            throw new AturanBisnisException("Booking harus berada dalam jam operasional 08.00-23.00.");
        }
        LocalDate hariIni = sekarang.toLocalDate();
        if (tanggal.isBefore(hariIni)) {
            throw new AturanBisnisException("Tanggal yang sudah lewat tidak dapat dipesan.");
        }
        if (tanggal.isAfter(hariIni.plusDays(MAKS_HARI_KE_DEPAN))) {
            throw new AturanBisnisException("Pemesanan maksimal " + MAKS_HARI_KE_DEPAN + " hari ke depan.");
        }
        LocalDateTime awalSlot = LocalDateTime.of(tanggal, LocalTime.of(jamMulai, 0));
        if (awalSlot.isBefore(sekarang)) {
            throw new AturanBisnisException("Slot pukul " + String.format("%02d.00", jamMulai)
                    + " sudah lewat dan tidak dapat dipesan.");
        }
    }
}
