-- ==========================================================
-- UAS PBO: Aplikasi Manajemen Nilai Kuliah
-- Database: db_manajemen_nilai_kuliah
-- Teknologi: MySQL / MariaDB (InnoDB, utf8mb4)
-- Catatan:
-- 1. Bobot Tugas, UTS, UAS dan konversi huruf menunggu
--    persetujuan dosen. Nilai akhir dihitung pada service Java.
-- 2. Password wajib disimpan sebagai hash, bukan plaintext.
-- 3. Script ini membuat struktur tabel, bukan akun demo.
-- ==========================================================

CREATE DATABASE IF NOT EXISTS db_manajemen_nilai_kuliah
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE db_manajemen_nilai_kuliah;

-- 1. Akun seluruh peran: ADMIN, DOSEN, MAHASISWA
CREATE TABLE IF NOT EXISTS users (
    id_user INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'DOSEN', 'MAHASISWA') NOT NULL,
    status_akun ENUM('AKTIF', 'NONAKTIF') NOT NULL DEFAULT 'AKTIF',
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diperbarui_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_user),
    UNIQUE KEY uq_users_username (username),
    KEY idx_users_role_status (role, status_akun)
) ENGINE=InnoDB;

-- 2. Profil mahasiswa
CREATE TABLE IF NOT EXISTS mahasiswa (
    id_mahasiswa INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_user INT UNSIGNED NOT NULL,
    nim VARCHAR(20) NOT NULL,
    nama_lengkap VARCHAR(120) NOT NULL,
    program_studi VARCHAR(100) NOT NULL,
    angkatan SMALLINT UNSIGNED NULL,
    email VARCHAR(120) NULL,
    PRIMARY KEY (id_mahasiswa),
    UNIQUE KEY uq_mahasiswa_user (id_user),
    UNIQUE KEY uq_mahasiswa_nim (nim),
    CONSTRAINT fk_mahasiswa_user FOREIGN KEY (id_user)
      REFERENCES users (id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3. Profil dosen
CREATE TABLE IF NOT EXISTS dosen (
    id_dosen INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_user INT UNSIGNED NOT NULL,
    nidn VARCHAR(30) NULL,
    nama_lengkap VARCHAR(120) NOT NULL,
    email VARCHAR(120) NULL,
    PRIMARY KEY (id_dosen),
    UNIQUE KEY uq_dosen_user (id_user),
    UNIQUE KEY uq_dosen_nidn (nidn),
    CONSTRAINT fk_dosen_user FOREIGN KEY (id_user)
      REFERENCES users (id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Data mata kuliah
CREATE TABLE IF NOT EXISTS mata_kuliah (
    id_mk INT UNSIGNED NOT NULL AUTO_INCREMENT,
    kode_mk VARCHAR(20) NOT NULL,
    nama_mk VARCHAR(120) NOT NULL,
    sks TINYINT UNSIGNED NOT NULL,
    PRIMARY KEY (id_mk),
    UNIQUE KEY uq_mata_kuliah_kode (kode_mk)
) ENGINE=InnoDB;

-- 5. Semester akademik
CREATE TABLE IF NOT EXISTS semester (
    id_semester INT UNSIGNED NOT NULL AUTO_INCREMENT,
    tahun_ajaran VARCHAR(9) NOT NULL,
    periode ENUM('GANJIL', 'GENAP', 'PENDEK') NOT NULL,
    tanggal_mulai DATE NULL,
    tanggal_selesai DATE NULL,
    status_semester ENUM('AKTIF', 'SELESAI', 'AKAN_DATANG') NOT NULL DEFAULT 'AKAN_DATANG',
    PRIMARY KEY (id_semester),
    UNIQUE KEY uq_semester_tahun_periode (tahun_ajaran, periode)
) ENGINE=InnoDB;

-- 6. Penugasan dosen mengajar mata kuliah pada semester/kelas tertentu
CREATE TABLE IF NOT EXISTS pengampu (
    id_pengampu INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_dosen INT UNSIGNED NOT NULL,
    id_mk INT UNSIGNED NOT NULL,
    id_semester INT UNSIGNED NOT NULL,
    nama_kelas VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_pengampu),
    UNIQUE KEY uq_pengampu_mk_semester_kelas (id_mk, id_semester, nama_kelas),
    KEY idx_pengampu_dosen (id_dosen),
    CONSTRAINT fk_pengampu_dosen FOREIGN KEY (id_dosen)
      REFERENCES dosen (id_dosen) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pengampu_mk FOREIGN KEY (id_mk)
      REFERENCES mata_kuliah (id_mk) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pengampu_semester FOREIGN KEY (id_semester)
      REFERENCES semester (id_semester) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Mahasiswa yang terdaftar pada kelas mata kuliah
CREATE TABLE IF NOT EXISTS peserta_kuliah (
    id_peserta INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_pengampu INT UNSIGNED NOT NULL,
    id_mahasiswa INT UNSIGNED NOT NULL,
    tanggal_daftar TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_peserta),
    UNIQUE KEY uq_peserta_pengampu_mahasiswa (id_pengampu, id_mahasiswa),
    KEY idx_peserta_mahasiswa (id_mahasiswa),
    CONSTRAINT fk_peserta_pengampu FOREIGN KEY (id_pengampu)
      REFERENCES pengampu (id_pengampu) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_peserta_mahasiswa FOREIGN KEY (id_mahasiswa)
      REFERENCES mahasiswa (id_mahasiswa) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Nilai: satu baris nilai untuk satu peserta kuliah
CREATE TABLE IF NOT EXISTS nilai (
    id_nilai INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_peserta INT UNSIGNED NOT NULL,
    nilai_tugas DECIMAL(5,2) NULL,
    nilai_uts DECIMAL(5,2) NULL,
    nilai_uas DECIMAL(5,2) NULL,
    nilai_akhir DECIMAL(5,2) NULL,
    nilai_huruf VARCHAR(2) NULL,
    status_publikasi ENUM('DRAFT', 'PUBLISHED') NOT NULL DEFAULT 'DRAFT',
    dipublikasikan_pada DATETIME NULL,
    diperbarui_oleh INT UNSIGNED NULL,
    dibuat_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    diperbarui_pada TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_nilai),
    UNIQUE KEY uq_nilai_peserta (id_peserta),
    KEY idx_nilai_status (status_publikasi),
    CONSTRAINT fk_nilai_peserta FOREIGN KEY (id_peserta)
      REFERENCES peserta_kuliah (id_peserta) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_nilai_user_update FOREIGN KEY (diperbarui_oleh)
      REFERENCES users (id_user) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 9. Riwayat perubahan komponen nilai (nilai sebelum dan sesudah)
CREATE TABLE IF NOT EXISTS riwayat_perubahan (
    id_riwayat INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_nilai INT UNSIGNED NOT NULL,
    id_user INT UNSIGNED NOT NULL,
    tugas_lama DECIMAL(5,2) NULL,
    tugas_baru DECIMAL(5,2) NULL,
    uts_lama DECIMAL(5,2) NULL,
    uts_baru DECIMAL(5,2) NULL,
    uas_lama DECIMAL(5,2) NULL,
    uas_baru DECIMAL(5,2) NULL,
    keterangan VARCHAR(255) NULL,
    waktu_perubahan TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_riwayat),
    KEY idx_riwayat_nilai_waktu (id_nilai, waktu_perubahan),
    CONSTRAINT fk_riwayat_nilai FOREIGN KEY (id_nilai)
      REFERENCES nilai (id_nilai) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_riwayat_user FOREIGN KEY (id_user)
      REFERENCES users (id_user) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 10. Riwayat aktivitas pengguna untuk audit sederhana
CREATE TABLE IF NOT EXISTS riwayat_aktivitas (
    id_aktivitas BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_user INT UNSIGNED NULL,
    jenis_aktivitas VARCHAR(60) NOT NULL,
    detail_aktivitas VARCHAR(500) NULL,
    waktu_aktivitas TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_aktivitas),
    KEY idx_aktivitas_user_waktu (id_user, waktu_aktivitas),
    CONSTRAINT fk_aktivitas_user FOREIGN KEY (id_user)
      REFERENCES users (id_user) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- Catatan implementasi:
-- * Buat akun admin awal melalui prosedur/setup aplikasi yang menghasilkan hash password.
-- * Terapkan validasi angka 0-100 pada Java Service sebelum INSERT/UPDATE.
-- * Mahasiswa hanya boleh mengambil nilai miliknya sendiri dengan status PUBLISHED.
-- * Dosen hanya boleh mengubah nilai dari pengampu yang ditugaskan kepadanya.
-- * Nilai akhir/nilai huruf dihitung setelah bobot resmi disetujui dosen.
