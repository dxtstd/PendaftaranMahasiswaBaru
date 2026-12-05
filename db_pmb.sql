CREATE DATABASE IF NOT EXISTS db_pmb
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_pmb;

-- 1. Tabel petugas (akun login)
CREATE TABLE petugas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash CHAR(64) NOT NULL
);

-- 2. Tabel program studi (master data)
CREATE TABLE program_studi (
  kode VARCHAR(10) PRIMARY KEY,
  nama_prodi VARCHAR(100) NOT NULL,
  fakultas VARCHAR(100)
);

-- 3. Tabel mahasiswa (data pendaftar)
CREATE TABLE mahasiswa (
  id INT AUTO_INCREMENT PRIMARY KEY,
  no_pendaftaran VARCHAR(20) NOT NULL UNIQUE,
  nik CHAR(16) NOT NULL UNIQUE,
  nama_lengkap VARCHAR(120) NOT NULL,
  jenis_kelamin ENUM('Laki-laki', 'Perempuan') NOT NULL,
  tempat_lahir VARCHAR(60) NOT NULL,
  tanggal_lahir DATE NOT NULL,
  agama VARCHAR(20),
  alamat TEXT NOT NULL,
  no_hp VARCHAR(20) NOT NULL,
  email VARCHAR(100),
  asal_sekolah VARCHAR(100) NOT NULL,
  nama_orang_tua VARCHAR(120),
  kode_prodi VARCHAR(10) NOT NULL,
  jalur_masuk ENUM('Reguler', 'Prestasi', 'Beasiswa') NOT NULL DEFAULT 'Reguler',
  tanggal_daftar DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  id_petugas INT NOT NULL,
  FOREIGN KEY (kode_prodi) REFERENCES program_studi(kode),
  FOREIGN KEY (id_petugas) REFERENCES petugas(id)
);

-- 4. Data awal (Akun demo: admin / admin123)
INSERT INTO petugas (nama, username, password_hash)
VALUES ('Petugas Pendaftaran', 'admin', SHA2('admin123', 256));

INSERT INTO program_studi (kode, nama_prodi, fakultas) VALUES
('TI', 'Teknik Informatika', 'Fakultas Ilmu Komputer'),
('SI', 'Sistem Informasi', 'Fakultas Ilmu Komputer'),
('MI', 'Manajemen Informatika', 'Fakultas Vokasi'),
('AK', 'Akuntansi', 'Fakultas Ekonomi'),
('MN', 'Manajemen', 'Fakultas Ekonomi');

-- 5. Akun database khusus aplikasi
CREATE USER IF NOT EXISTS 'app_pmb'@'localhost' IDENTIFIED BY 'PmbApp_2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_pmb.* TO 'app_pmb'@'localhost';
FLUSH PRIVILEGES;