-- ============================================================
-- DATA CONTOH / SEED
-- Aplikasi Manajemen Nilai Kuliah - UAS PBO
-- Jalankan SETELAH schema.sql berhasil diimpor.
-- Database: db_manajemen_nilai_kuliah
--
-- Akun demo (khusus pengembangan lokal):
--   demo_admin  / Demo123!
--   demo_dosen  / Demo123!
--   demo_mhs01  / Demo123!
--   demo_mhs02  / Demo123!
--
-- password_hash menggunakan format PBKDF2-HMAC-SHA256:
-- pbkdf2_sha256$iterations$salt_hex$hash_hex
-- Implementasi Java harus memverifikasi format ini.
-- Ganti password demo sebelum aplikasi dipakai di luar pengujian.
--
-- Nilai akhir dan nilai huruf sengaja NULL karena bobot dan
-- konversi nilai masih menunggu keputusan dosen.
-- ============================================================

USE db_manajemen_nilai_kuliah;

-- 1. Akun contoh. INSERT IGNORE menjaga agar seed bisa dijalankan
--    ulang tanpa mengganti password akun yang sudah ada.
INSERT IGNORE INTO users (username, password_hash, role, status_akun) VALUES
('demo_admin', 'pbkdf2_sha256$210000$fc465d9f124139cf8b87b62ec4b074f6$75ab657edbc49d1e0985b2abd59cad6dafd1b4edfb83107e7d9f437bb3f047bf', 'ADMIN', 'AKTIF'),
('demo_dosen', 'pbkdf2_sha256$210000$660ce84a09821c3cfd7041bc96f12835$dfd177b0bb99628ae23f5e46cba67028b46d2d2c9db10c97417f5a85acbca710', 'DOSEN', 'AKTIF'),
('demo_mhs01', 'pbkdf2_sha256$210000$90611c72b899998bbb827e33a5ff85f3$418aee573f4d6ee61d55d78851b8f84a0a9564fde8ecf17680e07be8dc559b65', 'MAHASISWA', 'AKTIF'),
('demo_mhs02', 'pbkdf2_sha256$210000$607293a2d71473440f7315c0da8da0bd$32b3c5e00a5cba839e6789be805ad6d4f69d1124d8dad15fda1631ae81f3da31', 'MAHASISWA', 'AKTIF');

SET @id_user_admin = (SELECT id_user FROM users WHERE username = 'demo_admin');
SET @id_user_dosen = (SELECT id_user FROM users WHERE username = 'demo_dosen');
SET @id_user_mhs01 = (SELECT id_user FROM users WHERE username = 'demo_mhs01');
SET @id_user_mhs02 = (SELECT id_user FROM users WHERE username = 'demo_mhs02');

-- 2. Profil dosen dan mahasiswa.
INSERT IGNORE INTO dosen (id_user, nidn, nama_lengkap, email)
VALUES (@id_user_dosen, 'DEMO-NIDN-001', 'Dosen Contoh', 'dosen.demo@example.test');

INSERT IGNORE INTO mahasiswa (id_user, nim, nama_lengkap, program_studi, angkatan, email)
VALUES
(@id_user_mhs01, 'DEMO26001', 'Mahasiswa Contoh Satu', 'Informatika', 2026, 'mhs01@example.test'),
(@id_user_mhs02, 'DEMO26002', 'Mahasiswa Contoh Dua', 'Informatika', 2026, 'mhs02@example.test');

SET @id_dosen = (SELECT id_dosen FROM dosen WHERE id_user = @id_user_dosen);
SET @id_mhs01 = (SELECT id_mahasiswa FROM mahasiswa WHERE id_user = @id_user_mhs01);
SET @id_mhs02 = (SELECT id_mahasiswa FROM mahasiswa WHERE id_user = @id_user_mhs02);

-- 3. Data mata kuliah dan semester contoh.
INSERT IGNORE INTO mata_kuliah (kode_mk, nama_mk, sks) VALUES
('PBO-DEMO', 'Pemrograman Berorientasi Objek', 3),
('BD-DEMO', 'Basis Data', 3);

INSERT IGNORE INTO semester (tahun_ajaran, periode, tanggal_mulai, tanggal_selesai, status_semester)
VALUES ('2026/2027', 'GANJIL', NULL, NULL, 'AKTIF');

SET @id_mk_pbo = (SELECT id_mk FROM mata_kuliah WHERE kode_mk = 'PBO-DEMO');
SET @id_mk_bd = (SELECT id_mk FROM mata_kuliah WHERE kode_mk = 'BD-DEMO');
SET @id_semester = (SELECT id_semester FROM semester WHERE tahun_ajaran = '2026/2027' AND periode = 'GANJIL');

-- 4. Penugasan dosen untuk dua mata kuliah contoh.
INSERT IGNORE INTO pengampu (id_dosen, id_mk, id_semester, nama_kelas) VALUES
(@id_dosen, @id_mk_pbo, @id_semester, 'A'),
(@id_dosen, @id_mk_bd, @id_semester, 'A');

SET @id_pengampu_pbo = (SELECT id_pengampu FROM pengampu WHERE id_mk = @id_mk_pbo AND id_semester = @id_semester AND nama_kelas = 'A');
SET @id_pengampu_bd = (SELECT id_pengampu FROM pengampu WHERE id_mk = @id_mk_bd AND id_semester = @id_semester AND nama_kelas = 'A');

-- 5. Pendaftaran mahasiswa pada kelas mata kuliah.
INSERT IGNORE INTO peserta_kuliah (id_pengampu, id_mahasiswa) VALUES
(@id_pengampu_pbo, @id_mhs01),
(@id_pengampu_pbo, @id_mhs02),
(@id_pengampu_bd, @id_mhs01);

SET @id_peserta_pbo_mhs01 = (SELECT id_peserta FROM peserta_kuliah WHERE id_pengampu = @id_pengampu_pbo AND id_mahasiswa = @id_mhs01);
SET @id_peserta_pbo_mhs02 = (SELECT id_peserta FROM peserta_kuliah WHERE id_pengampu = @id_pengampu_pbo AND id_mahasiswa = @id_mhs02);
SET @id_peserta_bd_mhs01 = (SELECT id_peserta FROM peserta_kuliah WHERE id_pengampu = @id_pengampu_bd AND id_mahasiswa = @id_mhs01);

-- 6. Nilai contoh. Satu nilai PUBLISHED untuk menguji tampilan
--    mahasiswa; dua nilai DRAFT untuk menguji pembatasan publikasi.
--    Nilai akhir/nilai huruf tetap NULL sampai bobot disetujui dosen.
INSERT IGNORE INTO nilai
(id_peserta, nilai_tugas, nilai_uts, nilai_uas, nilai_akhir, nilai_huruf,
 status_publikasi, dipublikasikan_pada, diperbarui_oleh)
VALUES
(@id_peserta_pbo_mhs01, 85.00, 80.00, 90.00, NULL, NULL, 'DRAFT', NULL, @id_user_dosen),
(@id_peserta_pbo_mhs02, 78.00, 82.00, 80.00, NULL, NULL, 'PUBLISHED', CURRENT_TIMESTAMP, @id_user_dosen),
(@id_peserta_bd_mhs01, 88.00, 84.00, 86.00, NULL, NULL, 'DRAFT', NULL, @id_user_dosen);

SET @id_nilai_pbo_mhs01 = (SELECT n.id_nilai FROM nilai n WHERE n.id_peserta = @id_peserta_pbo_mhs01);

-- 7. Satu contoh riwayat perubahan. Tidak diduplikasi jika seed dijalankan ulang.
INSERT INTO riwayat_perubahan
(id_nilai, id_user, tugas_lama, tugas_baru, uts_lama, uts_baru,
 uas_lama, uas_baru, keterangan)
SELECT @id_nilai_pbo_mhs01, @id_user_dosen,
       NULL, 85.00, NULL, 80.00, NULL, 90.00,
       'Data contoh awal untuk pengujian riwayat perubahan'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM riwayat_perubahan
    WHERE id_nilai = @id_nilai_pbo_mhs01
      AND id_user = @id_user_dosen
      AND keterangan = 'Data contoh awal untuk pengujian riwayat perubahan'
);

-- 8. Contoh aktivitas pengguna. Tidak diduplikasi saat seed diulang.
INSERT INTO riwayat_aktivitas (id_user, jenis_aktivitas, detail_aktivitas)
SELECT @id_user_admin, 'SEED_DATA', 'Data contoh awal untuk pengujian modul Admin'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM riwayat_aktivitas
    WHERE id_user = @id_user_admin AND jenis_aktivitas = 'SEED_DATA'
      AND detail_aktivitas = 'Data contoh awal untuk pengujian modul Admin'
);

INSERT INTO riwayat_aktivitas (id_user, jenis_aktivitas, detail_aktivitas)
SELECT @id_user_dosen, 'INPUT_NILAI', 'Data contoh nilai untuk pengujian modul Dosen'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM riwayat_aktivitas
    WHERE id_user = @id_user_dosen AND jenis_aktivitas = 'INPUT_NILAI'
      AND detail_aktivitas = 'Data contoh nilai untuk pengujian modul Dosen'
);

INSERT INTO riwayat_aktivitas (id_user, jenis_aktivitas, detail_aktivitas)
SELECT @id_user_dosen, 'PUBLIKASI_NILAI', 'Satu nilai contoh berstatus PUBLISHED untuk pengujian'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM riwayat_aktivitas
    WHERE id_user = @id_user_dosen AND jenis_aktivitas = 'PUBLIKASI_NILAI'
      AND detail_aktivitas = 'Satu nilai contoh berstatus PUBLISHED untuk pengujian'
);

-- Selesai. Periksa jumlah data dari tab Browse atau jalankan query
-- pemeriksaan yang tercantum pada DATABASE_GUIDE.md.
