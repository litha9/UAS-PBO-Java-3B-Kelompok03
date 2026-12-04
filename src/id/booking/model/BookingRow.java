package id.booking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Ringkasan satu booking untuk tabel, struk, dan dialog. */
public record BookingRow(int id, int lapanganId, String lapangan, String jenis,
                         int pelangganId, String pelanggan, String telepon,
                         LocalDate tanggal, LocalTime mulai, LocalTime selesai, int durasi,
                         BigDecimal total, BigDecimal dibayar,
                         String statusBooking, String statusPembayaran) {
    public BigDecimal sisa() { return total.subtract(dibayar).max(BigDecimal.ZERO); }
    public boolean aktif() { return "PENDING".equals(statusBooking) || "CONFIRMED".equals(statusBooking); }
}
