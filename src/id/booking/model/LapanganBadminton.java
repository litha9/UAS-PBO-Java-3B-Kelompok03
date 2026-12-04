package id.booking.model;

import id.booking.rules.TarifService.Jenis;

/** Inheritance: lapangan badminton. */
public class LapanganBadminton extends Lapangan {
    public LapanganBadminton(int id, String nama, String status) { super(id, nama, status); }
    @Override public Jenis getJenis() { return Jenis.BADMINTON; }
}
