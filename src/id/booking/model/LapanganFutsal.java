package id.booking.model;

import id.booking.rules.TarifService.Jenis;

/** Inheritance: lapangan futsal. */
public class LapanganFutsal extends Lapangan {
    public LapanganFutsal(int id, String nama, String status) { super(id, nama, status); }
    @Override public Jenis getJenis() { return Jenis.FUTSAL; }
}
