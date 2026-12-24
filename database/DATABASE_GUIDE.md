# Panduan Database — Aplikasi Manajemen Nilai Kuliah

Dokumen ini mengikuti struktur pada `schema.sql` yang digunakan dalam proyek kelompok. Jangan mengganti nama tabel/kolom tanpa persetujuan ketua dan penyesuaian seluruh modul.

## 1. Informasi database

- **Nama database:** `db_manajemen_nilai_kuliah`
- **DBMS:** MySQL / MariaDB
- **Storage engine:** InnoDB
- **Character set:** `utf8mb4`
- **Jumlah tabel:** 10
- **Kunci relasi:** primary key dan foreign key sesuai `schema.sql`

## 2. Urutan menjalankan file

1. Pastikan MySQL aktif pada XAMPP.
2. Import `schema.sql` melalui phpMyAdmin. File ini membuat database dan 10 tabel.
3. Setelah itu, import `seed.sql` pada database `db_manajemen_nilai_kuliah` untuk memasukkan data contoh.
4. Jangan menjalankan `seed.sql` sebelum `schema.sql`.
5. Data di dalam `seed.sql` adalah data uji/dummy, bukan data mahasiswa atau dosen sebenarnya.

## 3. Akun demo

Semua akun demo menggunakan password sementara yang sama, hanya untuk pengujian lokal:

| Peran | Username | Password demo |
|---|---|---|
| Admin | `demo_admin` | `Demo123!` |
| Dosen | `demo_dosen` | `Demo123!` |
| Mahasiswa | `demo_mhs01` | `Demo123!` |
| Mahasiswa | `demo_mhs02` | `Demo123!` |

`password_hash` disimpan dalam format **PBKDF2-HMAC-SHA256** berikut:

`pbkdf2_sha256$iterations$salt_hex$hash_hex`

Java dapat memverifikasinya dengan `SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")`. Algoritme, jumlah iterasi, salt, dan panjang hash dibaca dari string tersebut. Jangan membandingkan password masukan langsung dengan kolom `password_hash`.

Akun demo hanya untuk data lokal. Ganti password sebelum aplikasi digunakan di luar pengujian. Jangan menyimpan password asli dalam source code atau mengunggah kredensial pribadi ke GitHub.

### Contoh inti verifikasi PBKDF2 di Java

```java
String[] parts = storedHash.split("\\$");
if (parts.length != 4 || !parts[0].equals("pbkdf2_sha256")) {
    throw new IllegalArgumentException("Format hash tidak dikenali");
}

int iterations = Integer.parseInt(parts[1]);
byte[] salt = java.util.HexFormat.of().parseHex(parts[2]);
byte[] expected = java.util.HexFormat.of().parseHex(parts[3]);

javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(
    passwordInput.toCharArray(), salt, iterations, expected.length * 8
);
byte[] actual;
try {
    actual = javax.crypto.SecretKeyFactory
        .getInstance("PBKDF2WithHmacSHA256")
        .generateSecret(spec)
        .getEncoded();
} finally {
    spec.clearPassword();
}

boolean cocok = java.security.MessageDigest.isEqual(expected, actual);
```

Kode tersebut adalah inti verifikasi. Letakkan dalam `PasswordUtil`/service autentikasi, tangani `GeneralSecurityException`, dan jangan menaruh verifikasi password di kelas Swing.

## 4. Kamus tabel dan kolom

### 4.1 `users` — akun semua peran

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_user` | `INT UNSIGNED` | Primary key, auto increment |
| `username` | `VARCHAR(50)` | Username unik |
| `password_hash` | `VARCHAR(255)` | Hash password, bukan plaintext |
| `role` | `ENUM` | `ADMIN`, `DOSEN`, atau `MAHASISWA` |
| `status_akun` | `ENUM` | `AKTIF` atau `NONAKTIF` |
| `dibuat_pada` | `TIMESTAMP` | Waktu akun dibuat |
| `diperbarui_pada` | `TIMESTAMP` | Waktu pembaruan terakhir |

### 4.2 `mahasiswa` — profil mahasiswa

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_mahasiswa` | `INT UNSIGNED` | Primary key, auto increment |
| `id_user` | `INT UNSIGNED` | FK ke `users.id_user`, unik |
| `nim` | `VARCHAR(20)` | NIM unik |
| `nama_lengkap` | `VARCHAR(120)` | Nama mahasiswa |
| `program_studi` | `VARCHAR(100)` | Program studi |
| `angkatan` | `SMALLINT UNSIGNED` | Tahun angkatan, boleh NULL |
| `email` | `VARCHAR(120)` | Email, boleh NULL |

### 4.3 `dosen` — profil dosen

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_dosen` | `INT UNSIGNED` | Primary key, auto increment |
| `id_user` | `INT UNSIGNED` | FK ke `users.id_user`, unik |
| `nidn` | `VARCHAR(30)` | NIDN, boleh NULL dan unik jika diisi |
| `nama_lengkap` | `VARCHAR(120)` | Nama dosen |
| `email` | `VARCHAR(120)` | Email, boleh NULL |

### 4.4 `mata_kuliah` — katalog mata kuliah

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_mk` | `INT UNSIGNED` | Primary key, auto increment |
| `kode_mk` | `VARCHAR(20)` | Kode mata kuliah unik |
| `nama_mk` | `VARCHAR(120)` | Nama mata kuliah |
| `sks` | `TINYINT UNSIGNED` | Jumlah SKS |

### 4.5 `semester` — semester akademik

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_semester` | `INT UNSIGNED` | Primary key, auto increment |
| `tahun_ajaran` | `VARCHAR(9)` | Contoh format `2026/2027` |
| `periode` | `ENUM` | `GANJIL`, `GENAP`, atau `PENDEK` |
| `tanggal_mulai` | `DATE` | Boleh NULL |
| `tanggal_selesai` | `DATE` | Boleh NULL |
| `status_semester` | `ENUM` | `AKTIF`, `SELESAI`, `AKAN_DATANG` |

### 4.6 `pengampu` — penugasan dosen per kelas/mata kuliah/semester

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_pengampu` | `INT UNSIGNED` | Primary key, auto increment |
| `id_dosen` | `INT UNSIGNED` | FK ke `dosen.id_dosen` |
| `id_mk` | `INT UNSIGNED` | FK ke `mata_kuliah.id_mk` |
| `id_semester` | `INT UNSIGNED` | FK ke `semester.id_semester` |
| `nama_kelas` | `VARCHAR(20)` | Nama/label kelas |

Kombinasi `id_mk`, `id_semester`, `nama_kelas` harus unik.

### 4.7 `peserta_kuliah` — mahasiswa yang mengambil kelas

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_peserta` | `INT UNSIGNED` | Primary key, auto increment |
| `id_pengampu` | `INT UNSIGNED` | FK ke `pengampu.id_pengampu` |
| `id_mahasiswa` | `INT UNSIGNED` | FK ke `mahasiswa.id_mahasiswa` |
| `tanggal_daftar` | `TIMESTAMP` | Waktu pendaftaran |

Kombinasi `id_pengampu` dan `id_mahasiswa` harus unik.

### 4.8 `nilai` — nilai per peserta kelas

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_nilai` | `INT UNSIGNED` | Primary key, auto increment |
| `id_peserta` | `INT UNSIGNED` | FK ke `peserta_kuliah.id_peserta`, unik |
| `nilai_tugas` | `DECIMAL(5,2)` | Komponen tugas, boleh NULL |
| `nilai_uts` | `DECIMAL(5,2)` | Komponen UTS, boleh NULL |
| `nilai_uas` | `DECIMAL(5,2)` | Komponen UAS, boleh NULL |
| `nilai_akhir` | `DECIMAL(5,2)` | Nilai akhir, boleh NULL |
| `nilai_huruf` | `VARCHAR(2)` | Nilai huruf, boleh NULL |
| `status_publikasi` | `ENUM` | `DRAFT` atau `PUBLISHED` |
| `dipublikasikan_pada` | `DATETIME` | Waktu publikasi, boleh NULL |
| `diperbarui_oleh` | `INT UNSIGNED` | FK ke `users.id_user`, boleh NULL |
| `dibuat_pada` | `TIMESTAMP` | Waktu pembuatan |
| `diperbarui_pada` | `TIMESTAMP` | Waktu pembaruan |

Batas angka 0–100 harus divalidasi pada service Java sebelum INSERT/UPDATE. `nilai_akhir` dan `nilai_huruf` jangan dihitung sampai bobot serta rentang konversi disetujui dosen.

### 4.9 `riwayat_perubahan` — audit perubahan komponen nilai

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_riwayat` | `INT UNSIGNED` | Primary key, auto increment |
| `id_nilai` | `INT UNSIGNED` | FK ke `nilai.id_nilai` |
| `id_user` | `INT UNSIGNED` | FK ke `users.id_user` |
| `tugas_lama`, `tugas_baru` | `DECIMAL(5,2)` | Nilai tugas sebelum/sesudah, boleh NULL |
| `uts_lama`, `uts_baru` | `DECIMAL(5,2)` | Nilai UTS sebelum/sesudah, boleh NULL |
| `uas_lama`, `uas_baru` | `DECIMAL(5,2)` | Nilai UAS sebelum/sesudah, boleh NULL |
| `keterangan` | `VARCHAR(255)` | Catatan perubahan, boleh NULL |
| `waktu_perubahan` | `TIMESTAMP` | Waktu perubahan |

Buat catatan riwayat dalam transaksi yang sama dengan perubahan nilai agar keduanya konsisten.

### 4.10 `riwayat_aktivitas` — audit aktivitas pengguna

| Kolom | Tipe | Keterangan |
|---|---|---|
| `id_aktivitas` | `BIGINT UNSIGNED` | Primary key, auto increment |
| `id_user` | `INT UNSIGNED` | FK ke `users.id_user`, boleh NULL |
| `jenis_aktivitas` | `VARCHAR(60)` | Kategori aktivitas |
| `detail_aktivitas` | `VARCHAR(500)` | Rincian aktivitas, boleh NULL |
| `waktu_aktivitas` | `TIMESTAMP` | Waktu aktivitas |

## 5. Ringkasan relasi foreign key

| Tabel anak | Kolom FK | Tabel induk | Kolom induk |
|---|---|---|---|
| `mahasiswa` | `id_user` | `users` | `id_user` |
| `dosen` | `id_user` | `users` | `id_user` |
| `pengampu` | `id_dosen` | `dosen` | `id_dosen` |
| `pengampu` | `id_mk` | `mata_kuliah` | `id_mk` |
| `pengampu` | `id_semester` | `semester` | `id_semester` |
| `peserta_kuliah` | `id_pengampu` | `pengampu` | `id_pengampu` |
| `peserta_kuliah` | `id_mahasiswa` | `mahasiswa` | `id_mahasiswa` |
| `nilai` | `id_peserta` | `peserta_kuliah` | `id_peserta` |
| `nilai` | `diperbarui_oleh` | `users` | `id_user` |
| `riwayat_perubahan` | `id_nilai` | `nilai` | `id_nilai` |
| `riwayat_perubahan` | `id_user` | `users` | `id_user` |
| `riwayat_aktivitas` | `id_user` | `users` | `id_user` |

## 6. Aturan implementasi yang wajib diikuti

1. **Jangan menyimpan password plaintext.** Simpan hash dengan format yang disepakati dan verifikasi memakai PBKDF2-HMAC-SHA256.
2. **Hak akses diperiksa di service**, bukan hanya dengan menyembunyikan tombol di Swing.
3. Admin dapat mengelola data master dan melihat rekapitulasi sesuai ketentuan sistem.
4. Dosen hanya boleh mengelola nilai untuk kelas yang tercatat di `pengampu` miliknya.
5. Mahasiswa hanya boleh membaca baris nilainya sendiri dan hanya ketika `status_publikasi = 'PUBLISHED'`.
6. Validasi angka 0–100 dilakukan di Java Service. Jangan mengandalkan validasi form saja.
7. Simpan nilai dan riwayat perubahan dalam satu transaksi JDBC.
8. Jangan menghapus data master sembarangan. Foreign key menggunakan `RESTRICT` pada relasi penting agar data akademik tidak terhapus tanpa pemeriksaan.
9. `nilai_akhir` dan `nilai_huruf` menunggu persetujuan bobot serta rentang konversi dari dosen.
10. Gunakan `PreparedStatement` untuk seluruh input SQL dari pengguna.

## 7. Query pemeriksaan setelah seed

Jalankan query ini pada tab SQL phpMyAdmin untuk melihat jumlah baris:

```sql
USE db_manajemen_nilai_kuliah;

SELECT 'users' AS nama_tabel, COUNT(*) AS jumlah FROM users
UNION ALL SELECT 'mahasiswa', COUNT(*) FROM mahasiswa
UNION ALL SELECT 'dosen', COUNT(*) FROM dosen
UNION ALL SELECT 'mata_kuliah', COUNT(*) FROM mata_kuliah
UNION ALL SELECT 'semester', COUNT(*) FROM semester
UNION ALL SELECT 'pengampu', COUNT(*) FROM pengampu
UNION ALL SELECT 'peserta_kuliah', COUNT(*) FROM peserta_kuliah
UNION ALL SELECT 'nilai', COUNT(*) FROM nilai
UNION ALL SELECT 'riwayat_perubahan', COUNT(*) FROM riwayat_perubahan
UNION ALL SELECT 'riwayat_aktivitas', COUNT(*) FROM riwayat_aktivitas;
```

Untuk melihat nilai bersama data mahasiswa, mata kuliah, semester, dan status publikasi:

```sql
SELECT
    m.nim,
    m.nama_lengkap AS mahasiswa,
    mk.kode_mk,
    mk.nama_mk,
    s.tahun_ajaran,
    s.periode,
    n.nilai_tugas,
    n.nilai_uts,
    n.nilai_uas,
    n.nilai_akhir,
    n.nilai_huruf,
    n.status_publikasi
FROM nilai n
JOIN peserta_kuliah pk ON pk.id_peserta = n.id_peserta
JOIN mahasiswa m ON m.id_mahasiswa = pk.id_mahasiswa
JOIN pengampu p ON p.id_pengampu = pk.id_pengampu
JOIN mata_kuliah mk ON mk.id_mk = p.id_mk
JOIN semester s ON s.id_semester = p.id_semester
ORDER BY m.nim, mk.kode_mk;
```

## 8. Catatan untuk tim

- `schema.sql` adalah sumber struktur tabel.
- `seed.sql` adalah data contoh untuk pengujian lokal.
- `DATABASE_GUIDE.md` adalah dokumentasi bersama.
- Jika struktur database berubah, ketua memperbarui `schema.sql` dan panduan, lalu menginformasikan semua anggota.
- Jangan memasukkan data pribadi mahasiswa/dosen sebenarnya ke repository publik. Repository kelompok sebaiknya tetap private selama pengembangan.
