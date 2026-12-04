package id.booking.rules;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Satu-satunya sumber "sekarang" untuk seluruh aplikasi, agar batas 30 hari,
 * slot yang sudah lewat, dan aturan 24 jam memakai tanggal sistem yang sama.
 * Clock dapat diganti pada saat pengujian.
 */
public final class Waktu {
    private static Clock clock = Clock.systemDefaultZone();

    private Waktu() {}

    public static LocalDateTime now() { return LocalDateTime.now(clock); }
    public static LocalDate today() { return LocalDate.now(clock); }
    public static void setClock(Clock c) { clock = c; }
}
