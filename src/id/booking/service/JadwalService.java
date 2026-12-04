package id.booking.service;

import id.booking.config.DB;
import java.sql.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Data slot terisi pada satu tanggal untuk grid jadwal lapangan. */
public class JadwalService {

    public record SlotTerisi(int bookingId, String pelanggan, String statusBooking) {}

    public static String kunci(int lapanganId, int jam) { return lapanganId + "|" + jam; }

    /** @return map kunci(lapanganId, jam) -> slot terisi (hanya slot yang menahan jadwal) */
    public Map<String, SlotTerisi> terisi(LocalDate tanggal) throws SQLException {
        Map<String, SlotTerisi> hasil = new HashMap<>(); // Collection Framework
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT d.lapangan_id,HOUR(d.jam_mulai),b.id,p.nama,b.status_booking FROM detail_booking d "
                             + "JOIN booking b ON b.id=d.booking_id JOIN pelanggan p ON p.id=b.pelanggan_id "
                             + "WHERE d.tanggal_pakai=? AND d.slot_aktif=1")) {
            ps.setDate(1, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.put(kunci(rs.getInt(1), rs.getInt(2)), new SlotTerisi(rs.getInt(3), rs.getString(4), rs.getString(5)));
                }
            }
        }
        return hasil;
    }
}
