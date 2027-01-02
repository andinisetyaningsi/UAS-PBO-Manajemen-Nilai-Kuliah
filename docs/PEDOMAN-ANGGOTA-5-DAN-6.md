# Pedoman Kerja Anggota 5 dan 6

Dokumen ini menjadi acuan kerja Anggota 5 (Validasi, Publikasi, dan Riwayat) serta Anggota 6 (Modul Mahasiswa). Acuan kode dan database adalah branch `development`, bukan branch `main`.

## 1. Standar proyek yang wajib diikuti

- Bahasa: Java JDK 21.
- GUI: Java Swing.
- Database: MySQL, nama database `db_manajemen_nilai_kuliah`.
- JDBC: MySQL Connector/J yang tersedia di folder `lib`.
- Package utama: `id.ac.kelompok03.manajemennilai` (huruf kecil pada `kelompok03`).
- Layer: `model`, `repository`, `service`, `view`, `config`, dan `util`.
- Sumber struktur tabel: `database/schema.sql`; data uji: `database/seed.sql`.
- Jangan mengubah nama tabel/kolom, package, atau kontrak method bersama tanpa koordinasi dengan ketua.

## 2. Kode yang sudah tersedia di development

### Modul validasi, publikasi, dan riwayat (ruang kerja Anggota 5)

Kode dasar yang sudah ada:
- `service/NilaiService.java`: validasi komponen nilai 0–100, input dan edit nilai, syarat alasan, status DRAFT/PUBLISHED, publikasi, buka kembali, transaksi, dan pencatatan audit.
- `repository/NilaiRepository.java`: query peserta/kelas, pemeriksaan kepemilikan kelas oleh dosen, penyimpanan nilai, perubahan status, dan pembacaan riwayat.
- `service/AuditService.java` dan `repository/AuditRepository.java`: pencatatan aktivitas serta perubahan.
- `view/dosen/DashboardDosenPanel.java`: form input/edit, publikasi, buka kembali, dan tampilan riwayat.

**Tugas Anggota 5 bukan membuat ulang semua fitur di atas.** Lakukan pemeriksaan dan pengujian menyeluruh terhadap aturan validasi dan alur publikasi. Temukan celah, perbaiki pada layer yang tepat, dan buat bukti pengujian. Koordinasikan setiap perubahan pada `NilaiService`, repository, audit, dan skema database dengan ketua agar tidak bentrok dengan modul Dosen.

### Modul Mahasiswa (ruang kerja Anggota 6)

Kode dasar yang sudah ada:
- `service/MahasiswaService.java`: mengambil profil, ringkasan akademik, nilai akademik, riwayat publikasi, dan transkrip berdasarkan `idUser` dari sesi login.
- `repository/MahasiswaRepository.java`: query profil dan data akademik; query nilai/transkrip membatasi data ke mahasiswa terkait dan `status_publikasi = 'PUBLISHED'`.
- `view/mahasiswa/DashboardMahasiswaPanel.java`: halaman Dashboard, Nilai Akademik, Riwayat Nilai, Transkrip Nilai, dan Profil.
- Integrasi menu dan sesi login dilakukan melalui `view/DashboardFrame.java` dan `model/UserSession`/kelas sesi yang digunakan pada branch ini.

**Tugas Anggota 6 bukan mengganti struktur atau membuat dashboard kedua.** Periksa kesesuaian tampilan dan data dengan kebutuhan tugas, uji pembatasan akses antar-akun mahasiswa, periksa kondisi data kosong, dan rapikan fitur yang belum lengkap. Mahasiswa hanya boleh melihat data miliknya sendiri dan nilai yang sudah dipublikasikan.

## 3. Kriteria pengujian Anggota 5

Lakukan pengujian pada database uji. Catat langkah, data awal, hasil aktual, dan status lulus/gagal.

| Skenario | Hasil yang diharapkan |
|---|---|
| Nilai kosong atau bukan angka | Ditolak oleh service; tidak ada perubahan database |
| Nilai kurang dari 0 atau lebih dari 100 | Ditolak |
| Nilai 0 dan 100 | Diterima sebagai batas valid |
| Input nilai pertama | Berhasil membuat nilai DRAFT |
| Input ulang untuk peserta yang sudah punya nilai | Ditolak; pengguna diarahkan memakai fitur edit |
| Edit nilai DRAFT | Berhasil dan tercatat di riwayat |
| Publikasi saat salah satu komponen belum lengkap | Ditolak; status tetap DRAFT dan tidak ada catatan publikasi sukses |
| Publikasi nilai lengkap | Status berubah menjadi PUBLISHED dan aktivitas/riwayat tercatat |
| Edit nilai yang sudah PUBLISHED | Ditolak sampai nilai dibuka kembali |
| Buka kembali tanpa alasan | Ditolak |
| Dosen mengakses peserta dari kelas dosen lain | Ditolak oleh service/repository |
| Kegagalan saat transaksi | Perubahan nilai dan audit harus rollback bersama |

Catatan: pembobotan `nilai_akhir` dan konversi `nilai_huruf` belum boleh dibuat berdasarkan asumsi. Ikuti bobot dan rentang yang disetujui dosen pengampu.

## 4. Kriteria pengujian Anggota 6

| Skenario | Hasil yang diharapkan |
|---|---|
| Login sebagai mahasiswa A | Profil dan data milik A yang tampil |
| Login sebagai mahasiswa B | Tidak ada data milik A yang tampil |
| Nilai masih DRAFT | Tidak ditampilkan pada Nilai Akademik/Transkrip |
| Nilai sudah PUBLISHED | Nilai tampil pada halaman akademik yang sesuai |
| Belum ada nilai terbit | Tabel kosong/ringkasan nol ditampilkan tanpa crash |
| Akun tidak terhubung ke data mahasiswa | Muncul pesan yang jelas; data mahasiswa lain tidak boleh terbuka |
| Buka Profil | NIM, nama, prodi, angkatan, dan email sesuai akun |
| Buka Riwayat Nilai | Hanya riwayat publikasi milik mahasiswa tersebut |
| Buka Transkrip | Hanya mata kuliah dengan nilai yang sudah dipublikasikan |

Jangan menerima `idUser` dari input bebas pengguna untuk menentukan pemilik data. Gunakan identitas sesi login yang diberikan aplikasi.

## 5. Alur kerja GitHub

Selalu mulai dari `development` terbaru:

```powershell
git switch development
git pull origin development
git switch -c feature/validasi-publikasi-riwayat
```

Untuk Anggota 6, gunakan nama branch berbeda:

```powershell
git switch development
git pull origin development
git switch -c feature/modul-mahasiswa
```

Setelah perubahan dan pengujian selesai:

```powershell
git status
git add <file-yang-diubah>
git commit -m "Jelaskan perubahan secara singkat"
git push -u origin <nama-branch>
```

Buat Pull Request dengan target **base: `development`**. Jangan push langsung ke `development` atau `main`. Jangan memakai `git add .` jika folder kerja berisi file konfigurasi lokal, hasil kompilasi, atau file lain yang tidak dimaksudkan untuk dikirim.

## 6. Isi yang wajib ada pada Pull Request

1. Modul dan fitur yang dikerjakan.
2. Daftar file yang diubah/ditambahkan.
3. Ringkasan aturan bisnis yang diterapkan.
4. Cara menjalankan atau menguji perubahan.
5. Skenario uji beserta hasilnya.
6. Screenshot tampilan jika mengubah GUI.
7. Catatan perubahan database jika ada (sertakan perubahan `schema.sql` dan koordinasikan lebih dahulu).

## 7. Larangan agar integrasi tetap aman

- Jangan membuat package baru dengan variasi huruf besar-kecil seperti `Kelompok03`; gunakan `kelompok03`.
- Jangan menyalin ulang class yang sudah tersedia dengan nama berbeda.
- Jangan mengubah kontrak `UserSession`, `idUser`, nama tabel, atau nama kolom tanpa persetujuan ketua.
- Jangan menghapus validasi/otorisasi hanya agar tampilan berjalan.
- Jangan menampilkan nilai DRAFT kepada mahasiswa.
- Jangan mengubah bobot nilai akhir atau rentang nilai huruf tanpa keputusan dosen.
- Jangan memasukkan password, data pribadi, atau konfigurasi lokal rahasia ke commit.

## 8. Status pekerjaan

Keberadaan kode pada `development` berarti fondasi implementasi sudah tersedia, **bukan otomatis berarti tugas anggota sudah selesai**. Masing-masing anggota tetap wajib melakukan review, uji kasus, memperbaiki kekurangan yang ditemukan, dan melaporkan hasilnya melalui Pull Request.
