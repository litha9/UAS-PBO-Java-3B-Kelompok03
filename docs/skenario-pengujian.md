# Skenario pengujian

Kolom **Status** hanya diisi "Lulus" jika benar-benar sudah dijalankan. "Unit test" = dijalankan otomatis lewat `RulesTest` (tanpa database). "Belum diuji" = harus Anda uji di aplikasi dengan MySQL XAMPP; isi hasilnya sendiri setelah menjalankan.

| # | Skenario | Data uji | Hasil yang diharapkan | Status |
|---|----------|----------|----------------------|--------|
| 1 | Login berhasil | admin / admin123 | Masuk ke jendela utama | Belum diuji |
| 2 | Login gagal | password salah | Pesan gagal, tetap di login | Belum diuji |
| 3 | CRUD lapangan | tambah/ubah/hapus | Tersimpan di tabel `lapangan`; hapus ditolak bila punya transaksi | Belum diuji |
| 4 | CRUD pelanggan | tambah/ubah/hapus, telepon tidak valid | Tersimpan; telepon tidak valid ditolak; hapus ditolak bila punya booking | Belum diuji |
| 5 | Pencarian dan filter | kata kunci, status, tanggal | Daftar sesuai filter | Belum diuji |
| 6 | Jadwal berdasarkan tanggal | pilih tanggal berbeda | Grid menampilkan slot terisi/tersedia/lewat/maintenance | Belum diuji |
| 7 | Booking slot tersedia | Futsal A, besok 10.00, 1 jam | Booking PENDING/UNPAID dibuat | Belum diuji |
| 8 | Tolak double booking | booking pada slot yang sama | Ditolak dengan pesan slot sudah dipesan | Belum diuji |
| 9 | Validasi jam operasional | mulai 07.00 / 22.00 durasi 2 | Ditolak | Unit test: Lulus |
| 10 | Validasi batas 30 hari | hari ke-30 diterima, ke-31 ditolak | Sesuai | Unit test: Lulus |
| 11 | Slot hari ini yang sudah lewat | hari ini jam yang sudah lewat | Ditolak | Unit test: Lulus |
| 12 | Tarif reguler | Badminton Senin 16.00 | Rp50.000 (Futsal Rp100.000) | Unit test: Lulus |
| 13 | Tarif Peak Hour | Badminton Senin 17.00 | Rp65.000 (Futsal Rp130.000) | Unit test: Lulus |
| 14 | Tarif Weekend | Badminton Sabtu 19.00 / Futsal Minggu 19.00 | Rp70.000 / Rp135.000, bukan Peak | Unit test: Lulus |
| 15 | Booking lintas kategori | Badminton Senin 16.00-18.00 | 50.000 + 65.000 = Rp115.000 | Unit test: Lulus; penyimpanan ke DB belum diuji |
| 16 | DP 50% | total 115.000 | DP 57.500, status PARTIAL, booking CONFIRMED | Unit test (nominal/status): Lulus; alur GUI belum diuji |
| 17 | Full Payment | total 115.000 | Sisa 0, status PAID | Unit test: Lulus; alur GUI belum diuji |
| 18 | Pelunasan | setelah DP | Tercatat sebagai baris baru; PAID bila sisa 0; melebihi sisa ditolak | Unit test: Lulus; alur GUI belum diuji |
| 19 | Pembatalan > 24 jam | DP sudah dibayar | Refund tercatat, status REFUNDED, slot kembali tersedia | Unit test (kebijakan): Lulus; alur DB belum diuji |
| 20 | Pembatalan ≤ 24 jam (termasuk tepat 24 jam) | DP sudah dibayar | Tanpa refund, booking CANCELLED, riwayat tetap | Unit test (kebijakan): Lulus; alur DB belum diuji |
| 21 | Reschedule ke slot tersedia | pindah tanggal/jam | Jadwal dan total diperbarui, selisih ditampilkan | Belum diuji |
| 22 | Reschedule ke slot terisi | slot sudah dipesan | Ditolak, data lama tidak berubah | Belum diuji |
| 23 | Maintenance lapangan | set MAINTENANCE | Booking baru ditolak; jadwal menampilkan Maintenance | Belum diuji |
| 24 | Struk pembayaran | pilih booking → Struk | Rincian slot, riwayat bayar, total, sisa | Belum diuji |
| 25 | Laporan harian | pilih tanggal | Rekap booking, slot, okupansi, pembayaran | Belum diuji |
