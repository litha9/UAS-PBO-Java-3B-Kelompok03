-- ============================================================
-- Sistem Booking Lapangan Olahraga (Futsal / Badminton)
-- Database: MySQL (XAMPP) - kelola lewat phpMyAdmin
-- Cara pakai: phpMyAdmin > Import > pilih file ini > Go
-- ============================================================
CREATE DATABASE IF NOT EXISTS booking_lapangan
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE booking_lapangan;

-- Urutan DROP mengikuti ketergantungan FK (hapus anak dulu).
-- Hapus bagian ini jika tidak ingin mereset data.
DROP TABLE IF EXISTS pembayaran;
DROP TABLE IF EXISTS detail_booking;
DROP TABLE IF EXISTS booking;
DROP TABLE IF EXISTS pelanggan;
DROP TABLE IF EXISTS lapangan;
DROP TABLE IF EXISTS admin;

-- 1. ADMIN ---------------------------------------------------
CREATE TABLE admin (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash CHAR(64)     NOT NULL,          -- SHA-256 (hex)
  nama_lengkap  VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- 2. LAPANGAN ------------------------------------------------
-- Tarif TIDAK disimpan di sini: tarif resmi ditentukan oleh TarifService
-- berdasarkan jenis lapangan, hari, dan jam (SRS v1.1).
CREATE TABLE lapangan (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  nama   VARCHAR(100) NOT NULL UNIQUE,
  jenis  ENUM('FUTSAL','BADMINTON') NOT NULL,
  status ENUM('ACTIVE','INACTIVE','MAINTENANCE') NOT NULL DEFAULT 'ACTIVE'
) ENGINE=InnoDB;

-- 3. PELANGGAN -----------------------------------------------
CREATE TABLE pelanggan (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  nama    VARCHAR(100) NOT NULL,
  telepon VARCHAR(20)  NOT NULL
) ENGINE=InnoDB;

-- 4. BOOKING -------------------------------------------------
-- Status booking dan status pembayaran dikelola terpisah.
CREATE TABLE booking (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  lapangan_id      INT NOT NULL,
  pelanggan_id     INT NOT NULL,
  total            DECIMAL(12,2) NOT NULL,
  status_booking   ENUM('PENDING','CONFIRMED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  status_pembayaran ENUM('UNPAID','PARTIAL','PAID','REFUNDED') NOT NULL DEFAULT 'UNPAID',
  catatan          VARCHAR(255) NULL,
  dibuat_pada      DATETIME NOT NULL,
  dibatalkan_pada  DATETIME NULL,
  CONSTRAINT fk_booking_lapangan  FOREIGN KEY (lapangan_id)  REFERENCES lapangan(id),
  CONSTRAINT fk_booking_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id)
) ENGINE=InnoDB;

-- 5. DETAIL_BOOKING ------------------------------------------
-- Satu baris = satu slot 1 jam. Harga per slot disimpan agar riwayat
-- tidak berubah bila tarif dasar berubah.
-- slot_aktif = 1 untuk slot yang menahan jadwal, NULL untuk booking yang
-- dibatalkan. Unique key di bawah mencegah double booking di level database
-- (NULL tidak dianggap bentrok pada UNIQUE di MySQL).
CREATE TABLE detail_booking (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  booking_id     INT NOT NULL,
  lapangan_id    INT NOT NULL,
  tanggal_pakai  DATE NOT NULL,
  jam_mulai      TIME NOT NULL,
  jam_selesai    TIME NOT NULL,
  kategori_tarif ENUM('REGULER','PEAK_HOUR','WEEKEND') NOT NULL,
  harga          DECIMAL(12,2) NOT NULL,
  slot_aktif     TINYINT NULL DEFAULT 1,
  CONSTRAINT fk_detail_booking  FOREIGN KEY (booking_id)  REFERENCES booking(id),
  CONSTRAINT fk_detail_lapangan FOREIGN KEY (lapangan_id) REFERENCES lapangan(id),
  UNIQUE KEY uq_slot_aktif (lapangan_id, tanggal_pakai, jam_mulai, slot_aktif),
  KEY idx_detail_tanggal (tanggal_pakai)
) ENGINE=InnoDB;

-- 6. PEMBAYARAN ----------------------------------------------
-- Riwayat pembayaran tidak pernah dihapus. Pengembalian dana dicatat sebagai
-- baris jenis REFUND (jumlah positif, dikurangkan saat menghitung total bayar).
CREATE TABLE pembayaran (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  booking_id   INT NOT NULL,
  jenis        ENUM('DP','FULL','PELUNASAN','REFUND') NOT NULL,
  jumlah       DECIMAL(12,2) NOT NULL,
  metode       VARCHAR(30) NOT NULL,
  tanggal_bayar DATETIME NOT NULL,
  keterangan   VARCHAR(255) NULL,
  CONSTRAINT fk_pembayaran_booking FOREIGN KEY (booking_id) REFERENCES booking(id)
) ENGINE=InnoDB;

-- ============================================================
-- DATA AWAL
-- Login awal: username admin / password admin123  (GANTI setelah dipakai)
-- ============================================================
INSERT INTO admin (username, password_hash, nama_lengkap) VALUES
 ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator');

INSERT INTO lapangan (nama, jenis, status) VALUES
 ('Futsal A',    'FUTSAL',    'ACTIVE'),
 ('Futsal B',    'FUTSAL',    'ACTIVE'),
 ('Badminton 1', 'BADMINTON', 'ACTIVE'),
 ('Badminton 2', 'BADMINTON', 'ACTIVE'),
 ('Badminton 3', 'BADMINTON', 'MAINTENANCE');

INSERT INTO pelanggan (nama, telepon) VALUES
 ('Budi Santoso', '081234567890'),
 ('Siti Aminah',  '082198765432'),
 ('Rizky Pratama','085711223344');
