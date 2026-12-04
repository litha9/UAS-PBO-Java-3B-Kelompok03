package id.booking.model;

public record Pelanggan(int id, String nama, String telepon) {
    @Override public String toString() { return nama + " (" + telepon + ")"; }
}
