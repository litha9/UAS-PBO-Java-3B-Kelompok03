# ArenaGo - Sistem Booking Lapangan Olahraga

**ArenaGo - Pesan Lapanganmu, Mulai Pertandinganmu**

## Identitas Kelompok

| Nama Anggota | NIM |
|---|---|
| Najwa Nathania | 2510631250041 |
| Regina Martha Secunda | 2510631250074 |
| Talitha Nailal Husna | 2510631250050 |

## Deskripsi Aplikasi

ArenaGo merupakan aplikasi desktop berbasis Java yang dikembangkan untuk membantu admin atau operator dalam mengelola pemesanan lapangan futsal dan badminton. Aplikasi ini menyediakan pengelolaan data lapangan, pelanggan, jadwal, booking, pembayaran, hingga laporan transaksi dalam satu sistem terintegrasi dengan database MySQL.

Pengembangan aplikasi mengacu pada SRS v1.1 dan Addendum Project Baseline.

## Teknologi yang Digunakan

| Komponen | Teknologi |
|---|---|
| Bahasa Pemrograman | Java |
| GUI | Java Swing |
| JDK | 17 atau lebih baru |
| Database | MySQL |
| DBMS | MySQL melalui XAMPP |
| Database Management | phpMyAdmin |
| IDE | Visual Studio Code |
| Database Connectivity | JDBC (MySQL Connector/J) |
| Perancangan Diagram | PlantUML |
| Version Control | Git dan GitHub |

## Fitur Aplikasi

1. **Login Admin** – autentikasi pengguna sebelum mengakses aplikasi.
2. **Dashboard** – menampilkan ringkasan informasi dan aktivitas booking.
3. **Pengelolaan Data Lapangan** – mengelola lapangan futsal dan badminton beserta status operasionalnya.
4. **Pengelolaan Data Pelanggan** – menyimpan dan mengelola informasi pelanggan.
5. **Booking Lapangan** – melakukan pemesanan berdasarkan jenis lapangan, tanggal, dan slot waktu.
6. **Pengelolaan Jadwal** – melihat ketersediaan dan jadwal pemesanan lapangan.
7. **Pembayaran dan Pelunasan** – mencatat pembayaran DP 50% maupun Full Payment serta pelunasan.
8. **Pembatalan dan Reschedule** – mengelola pembatalan dan perubahan jadwal sesuai ketentuan sistem.
9. **Cetak dan Unduh Struk** – menyediakan bukti transaksi dalam format cetak, TXT, dan PDF.
10. **Laporan Transaksi** – menyajikan informasi transaksi untuk kebutuhan pengelolaan.

## Tampilan GUI

Antarmuka ArenaGo menggunakan desain bertema hijau, tosca, dan biru yang disesuaikan dengan identitas visual aplikasi. Tampilan dilengkapi font Poppins, kartu dengan sudut membulat, tombol berbentuk pil, sidebar navigasi, ikon, serta maskot Bolbi yang digunakan pada halaman login dan beberapa bagian antarmuka.

Aplikasi dibangun menggunakan Java Swing. Font, logo, ikon, dan aset visual lainnya disimpan dalam folder `resources/`. Struk booking dapat dicetak atau disimpan dalam format TXT dan PDF.

## Persyaratan Sistem

Sebelum menjalankan aplikasi, pastikan perangkat telah memiliki:

- JDK 17 atau lebih baru.
- XAMPP dengan MySQL.
- phpMyAdmin.
- MySQL Connector/J.
- Visual Studio Code dan Extension Pack for Java (khusus untuk menjalankan melalui VS Code).

## Cara Menjalankan Aplikasi

### A. Melalui Visual Studio Code

1. Install JDK 17 atau lebih baru dan Visual Studio Code.
2. Jalankan Apache dan MySQL melalui XAMPP Control Panel.
3. Buka phpMyAdmin, kemudian import file `database/booking_lapangan.sql`.
4. Salin file `db.properties.example` menjadi `db.properties` di folder utama project.
5. Sesuaikan konfigurasi koneksi database, seperti host, port, nama database, username, dan password MySQL.
6. Buka folder project ArenaGo melalui VS Code.
7. Jalankan aplikasi melalui menu **Run and Debug** atau buka `src/id/booking/App.java`, kemudian pilih **Run**.

### B. Melalui File JAR

1. Install JDK 17 atau lebih baru.
2. Jalankan MySQL melalui XAMPP.
3. Import `database/booking_lapangan.sql` melalui phpMyAdmin.
4. Salin `db.properties.example` ke folder `release/` dan ubah namanya menjadi `db.properties`.
5. Sesuaikan konfigurasi database pada file tersebut.
6. Pastikan file `ArenaGo.jar` dan folder `lib/` tersedia di dalam folder `release/`.
7. Jalankan aplikasi dengan membuka terminal pada folder `release/`, kemudian gunakan perintah:

```bash
java -jar ArenaGo.jar
```

**Catatan:** File `db.properties` hanya digunakan untuk konfigurasi lokal dan tidak disertakan dalam repository GitHub. File tersebut harus dibuat sendiri berdasarkan template yang tersedia.

## Akun Login Awal

| Keterangan | Informasi |
|---|---|
| Username | `admin` |
| Password | `admin123` |

Akun tersebut merupakan akun awal untuk mengakses aplikasi. Disarankan mengganti password setelah penggunaan pertama. Password disimpan dalam bentuk hash SHA-256.

## Ringkasan Aturan Bisnis

- Jam operasional: 08.00–23.00 setiap hari.
- Durasi pemesanan: 1 jam per slot.
- Batas pemesanan: maksimal 30 hari ke depan.
- Tarif dihitung berdasarkan jenis lapangan, hari, dan waktu pemesanan.
- Pembayaran awal menggunakan DP 50% atau Full Payment.
- Pelunasan dapat dicatat lebih dari satu kali dengan riwayat pembayaran tetap tersimpan.
- Pembatalan lebih dari 24 jam sebelum jadwal mendapatkan pengembalian dana sesuai ketentuan.
- Pembatalan dalam waktu 24 jam atau kurang tidak mendapatkan pengembalian dana.
- Reschedule hanya dapat dilakukan pada booking dengan status yang memenuhi ketentuan dan apabila slot pengganti tersedia.
- Sistem mencegah double booking melalui validasi transaksi dan constraint database.

## Pengujian

Pengujian aturan bisnis tersedia pada folder `test/` melalui file `RulesTest`. Pengujian dapat dijalankan tanpa koneksi database.

Skenario pengujian lebih lengkap dapat dilihat pada:

`docs/skenario-pengujian.md`

Pengujian mencakup perhitungan tarif, jam operasional, batas pemesanan, validasi slot, pembayaran, pelunasan, dan kebijakan pembatalan.

## Struktur Repository

```text
UAS-PBO-Java-3B-Kelompok03/
│
├── src/                 Source code Java
├── test/                Unit testing
├── database/            Database dump SQL
├── docs/                Laporan, diagram, dan dokumentasi
├── resources/           Gambar, ikon, dan font
├── lib/                 Library untuk pengembangan
├── release/             Aplikasi siap dijalankan
│   ├── ArenaGo.jar
│   └── lib/
├── db.properties.example
├── .gitignore
└── README.md
```

## Dokumentasi

Dokumentasi proyek tersedia pada folder `docs/`, meliputi:

- Laporan akhir proyek dalam format PDF.
- Class Diagram dalam format PNG atau SVG.
- ERD dan Class Diagram dalam format PlantUML.
- Skenario pengujian.
- Catatan asumsi dan keputusan pengembangan.

## Catatan Repository

File dan folder yang disertakan dalam repository GitHub meliputi source code, database, dokumentasi, resource, unit test, template konfigurasi database, serta aplikasi hasil build pada folder `release/`.

File `db.properties` tidak disertakan karena berisi konfigurasi koneksi database lokal. Folder `out/` juga tidak disertakan karena merupakan hasil kompilasi sementara.

---

**ArenaGo - Pesan Lapanganmu, Mulai Pertandinganmu.**