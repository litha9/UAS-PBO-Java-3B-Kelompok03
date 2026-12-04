package id.booking.model;

import id.booking.rules.TarifService;
import id.booking.rules.TarifService.Jenis;
import id.booking.rules.TarifService.SlotHarga;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Abstraction + encapsulation: data lapangan dibungkus getter, dan jenis ditentukan subclass.
 * Tarif tidak disimpan di objek; selalu dihitung oleh TarifService agar hanya ada satu sumber aturan tarif.
 */
public abstract class Lapangan {
    private final int id;
    private final String nama;
    private final String status; // ACTIVE | INACTIVE | MAINTENANCE

    protected Lapangan(int id, String nama, String status) {
        this.id = id;
        this.nama = nama;
        this.status = status;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getStatus() { return status; }
    public boolean isActive() { return "ACTIVE".equals(status); }

    /** Polymorphism: tiap subclass menyebut jenisnya sendiri. */
    public abstract Jenis getJenis();

    public List<SlotHarga> hitungTarif(LocalDate tanggal, int jamMulai, int durasi) {
        return TarifService.hitung(getJenis(), tanggal, jamMulai, durasi);
    } // Collection Framework

    public BigDecimal totalTarif(LocalDate tanggal, int jamMulai, int durasi) {
        return TarifService.total(hitungTarif(tanggal, jamMulai, durasi));
    }

    /** Factory: membuat subclass sesuai nilai kolom jenis di database. */
    public static Lapangan buat(int id, String nama, String jenis, String status) {
        return Jenis.valueOf(jenis) == Jenis.FUTSAL
                ? new LapanganFutsal(id, nama, status)
                : new LapanganBadminton(id, nama, status);
    }

    @Override
    public String toString() { return nama; }
}
