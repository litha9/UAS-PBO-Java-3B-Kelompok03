# Asumsi dan keputusan implementasi

Hal-hal berikut tidak dijelaskan tegas di Addendum, jadi diputuskan sementara. Mohon dikonfirmasi/diubah sesuai SRS atau arahan dosen.

| # | Hal | Keputusan sementara | Dampak jika berubah |
|---|-----|--------------------|---------------------|
| 1 | Nama status lapangan | `ACTIVE`, `INACTIVE`, `MAINTENANCE` (sesuai teks Addendum) | ubah ENUM di SQL + string di service/view |
| 2 | PENDING → CONFIRMED | Saat pembayaran pertama (DP 50% atau Full) diterima. Booking tanpa pembayaran tetap PENDING | `BookingService.catatPembayaran` |
| 3 | Pembatalan > 24 jam | Hanya opsi **pengembalian dana** (REFUND). Opsi "saldo booking berikutnya" belum dibuat karena akan butuh tabel/kolom saldo di luar 6 tabel SRS | tambah kolom saldo pada `pelanggan` |
| 4 | Pembatalan ≤ 24 jam | Tidak ada pengembalian sama sekali (seluruh pembayaran yang sudah masuk, bukan hanya DP). Status pembayaran tetap PARTIAL/PAID | `PembatalanPolicy` |
| 5 | Pembatalan oleh pengelola | Dikembalikan penuh, dipilih admin lewat kotak centang di dialog pembatalan | - |
| 6 | Booking UNPAID dibatalkan | Boleh kapan saja, tanpa refund | - |
| 7 | Booking PENDING yang tidak pernah dibayar | Tidak dibatalkan otomatis (belum ada aturan di SRS); tetap menahan slot sampai dibatalkan admin | tambah batas waktu bayar |
| 8 | CONFIRMED → COMPLETED | Otomatis saat seluruh slot sudah berakhir (dicek saat membuka Dashboard/Booking). Sisa tagihan tetap tercatat bila belum lunas | `selesaikanOtomatis` |
| 9 | Pelunasan "sebelum waktu mulai" | Belum diblokir oleh sistem (pembayaran di kasir saat datang tetap bisa dicatat); sisa tagihan terlihat di tabel dan struk | tambah validasi di `catatPembayaran` |
| 10 | Reschedule | Durasi tetap; boleh pindah lapangan/tanggal/jam; tidak ada batas waktu reschedule tambahan (sesuai Addendum). Jika harga turun dan pembayaran melebihi total, sistem menampilkan "kelebihan bayar" untuk diselesaikan manual | - |
| 11 | Tarif | Konstanta resmi di `TarifService`; tidak ada menu ubah tarif (kolom tarif per lapangan di versi awal dihapus) | tambah tabel tarif jika dosen meminta fitur pengaturan tarif |
| 12 | Hash password | SHA-256 tanpa salt (cukup untuk lingkup tugas) | ganti ke BCrypt bila diperlukan |
| 13 | Kolom `lapangan_id` di `detail_booking` | Redundan terhadap `booking.lapangan_id`, sengaja ditambahkan agar `UNIQUE KEY` anti double-booking bisa bekerja di level database | - |
