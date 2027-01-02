# Aplikasi Manajemen Nilai Kuliah

Aplikasi desktop untuk mengelola data akademik dan nilai mahasiswa dengan pembatasan hak akses Admin, Dosen, dan Mahasiswa.

## 1. Teknologi

- Java JDK 21
- Java Swing untuk antarmuka desktop
- MySQL untuk penyimpanan data
- JDBC dengan MySQL Connector/J untuk koneksi Java ke MySQL
- Visual Studio Code sebagai editor (boleh menggunakan IDE lain yang mendukung Java)
- Git dan GitHub untuk kolaborasi

## 2. Struktur proyek

```text
AplikasiManajemenNilai/
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── DATABASE_GUIDE.md
├── lib/
│   └── mysql-connector-j-26.10.0.jar
├── src/
│   └── id/ac/kelompok03/manajemennilai/
│       ├── Main.java
│       ├── config/
│       │   ├── DatabaseConnection.java
│       │   └── TestKoneksi.java
│       ├── model/
│       ├── repository/
│       ├── service/
│       ├── view/
│       │   ├── LoginFrame.java
│       │   └── DashboardFrame.java
│       └── util/
├── .gitignore
└── README.md
```

Struktur dapat bertambah sesuai kebutuhan fitur, tetapi nama package utama dan pembagian layer harus dikoordinasikan sebelum diubah.

## 3. Persiapan perangkat

Pastikan perangkat sudah memiliki:

1. Java JDK 21.
2. Git.
3. XAMPP atau instalasi MySQL lain.
4. MySQL Connector/J yang disimpan di folder `lib`.
5. Editor Java, misalnya Visual Studio Code dengan Extension Pack for Java.

Periksa Java dan Git melalui terminal:

```powershell
java -version
javac -version
git --version
```

## 4. Mengambil proyek dari GitHub

Clone repository kelompok:

```powershell
git clone https://github.com/USERNAME/UAS-PBO-Manajemen-Nilai-Kuliah.git
cd UAS-PBO-Manajemen-Nilai-Kuliah
```

Ganti `USERNAME` dengan username pemilik repository. Jika repository menggunakan nama atau URL berbeda, gunakan URL yang dibagikan ketua kelompok.

Ambil versi pengembangan terbaru:

```powershell
git switch development
git pull origin development
```

## 5. Menyiapkan database MySQL

1. Jalankan MySQL melalui XAMPP Control Panel.
2. Buka `http://localhost/phpmyadmin`.
3. Pilih menu **Import**.
4. Pilih `database/schema.sql`, lalu jalankan import.
5. Setelah struktur database terbentuk, import `database/seed.sql` satu kali untuk memasukkan data contoh.
6. Baca `database/DATABASE_GUIDE.md` untuk memahami tabel dan relasinya.

**Penting:** `schema.sql` digunakan untuk membuat struktur database. `seed.sql` digunakan untuk mengisi data contoh. Jangan mengimpor `seed.sql` berulang kali ke database yang sudah berisi data contoh karena dapat menyebabkan duplikasi atau konflik primary key. Untuk mengulang dari awal, siapkan database pengujian kosong terlebih dahulu dan ikuti urutan import di atas.

Nama database yang digunakan:

```text
db_manajemen_nilai_kuliah
```

## 6. Mengatur koneksi database

Buka file:

```text
src/id/ac/kelompok03/manajemennilai/config/DatabaseConnection.java
```

Periksa konfigurasi berikut dan sesuaikan dengan MySQL lokal masing-masing:

- Host dan port: biasanya `localhost:3306`.
- Nama database: `db_manajemen_nilai_kuliah`.
- Username MySQL: sesuaikan dengan konfigurasi lokal (XAMPP standar biasanya `root`).
- Password MySQL: sesuaikan dengan konfigurasi lokal (XAMPP standar biasanya kosong).

Jangan memasukkan password pribadi ke GitHub. Jika konfigurasi lokal berbeda, koordinasikan cara pengaturan yang aman dengan ketua sebelum mengubah file bersama.

## 7. Menambahkan MySQL Connector/J

Pastikan file JAR Connector/J tersedia di folder `lib` dan nama file sesuai dengan yang dipakai pada perintah kompilasi. Pada struktur awal proyek, nama file yang digunakan adalah:

```text
lib/mysql-connector-j-26.10.0.jar
```

Jika versi atau nama file JAR berbeda, sesuaikan classpath pada perintah berikut.

## 8. Menguji koneksi database

Dari terminal pada folder utama proyek, jalankan:

```powershell
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out src\id\ac\kelompok03\manajemennilai\config\DatabaseConnection.java src\id\ac\kelompok03\manajemennilai\config\TestKoneksi.java
```

Kemudian:

```powershell
java -cp "out;lib\mysql-connector-j-26.10.0.jar" id.ac.kelompok03.manajemennilai.config.TestKoneksi
```

Koneksi berhasil jika terminal menampilkan nama database `db_manajemen_nilai_kuliah`.

## 9. Mengompilasi dan menjalankan aplikasi

Dari folder utama proyek, kompilasi seluruh file Java:

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d out $sources
```

Jalankan aplikasi:

```powershell
java -cp "out;lib\mysql-connector-j-26.10.0.jar" id.ac.kelompok03.manajemennilai.Main
```

Jika muncul error, catat pesan error lengkap dan kirimkan kepada ketua/anggota terkait. Jangan mengubah struktur package atau nama class bersama tanpa koordinasi.

## 10. Aturan kolaborasi Git

Branch utama:

- `main`: versi stabil yang sudah diperiksa.
- `development`: tempat integrasi seluruh modul.

Branch fitur anggota:

- `feature/login`
- `feature/admin`
- `feature/dosen`
- `feature/validasi`
- `feature/mahasiswa`

Sebelum mulai bekerja, ambil perubahan `development` terbaru:

```powershell
git switch development
git pull origin development
```

Buat branch fitur masing-masing (gunakan nama branch sesuai tugas):

```powershell
git switch -c feature/nama-modul
```

Setelah perubahan selesai dan diuji:

```powershell
git add .
git commit -m "Jelaskan perubahan yang dibuat"
git push -u origin feature/nama-modul
```

Selanjutnya buat **Pull Request** dari branch fitur ke `development`. Jangan melakukan push langsung ke `main`. Periksa konflik dan koordinasikan perubahan file bersama sebelum Pull Request digabungkan.

## 11. Standar pengembangan bersama

1. Gunakan package utama `id.ac.kelompok03.manajemennilai`.
2. Tempatkan class sesuai layer: `model`, `repository`, `service`, `view`, `config`, atau `util`.
3. Jangan mengganti nama tabel, kolom, primary key, atau foreign key tanpa persetujuan penanggung jawab database dan ketua.
4. Jangan menyimpan password dalam bentuk teks biasa. Gunakan mekanisme hash password yang disepakati.
5. Hak akses harus diperiksa di lapisan service, bukan hanya dengan menyembunyikan tombol pada GUI.
6. Dosen hanya boleh mengelola nilai untuk mata kuliah yang diampu.
7. Mahasiswa hanya boleh melihat nilai miliknya sendiri yang sudah dipublikasikan.
8. Perubahan nilai harus dicatat pada tabel riwayat perubahan.
9. Setiap anggota menguji modulnya sebelum membuat Pull Request.
10. Dokumentasikan perubahan penting dan kendala pada logbook kelompok.

## 12. Status integrasi proyek

Branch `development` merupakan acuan integrasi tim. Beberapa fondasi modul sudah tersedia di branch ini, antara lain:

- Login dan autentikasi akun berdasarkan role Admin, Dosen, dan Mahasiswa.
- Dashboard dan modul administrasi akun Admin.
- Modul Dosen untuk input/edit nilai, validasi nilai, publikasi, buka kembali, dan riwayat.
- Fondasi Modul Mahasiswa: dashboard, profil, nilai akademik, riwayat publikasi, dan transkrip.
- Audit aktivitas/perubahan serta database MySQL 10 tabel.

Keberadaan kode tidak otomatis berarti seluruh modul sudah final. Setiap anggota tetap wajib meninjau, menguji skenario sesuai tanggung jawabnya, memperbaiki kekurangan, dan mengajukan Pull Request ke `development`.

Untuk pembagian kerja, kontrak kode, dan skenario uji Anggota 5 serta Anggota 6, baca **[Pedoman Anggota 5 dan 6](docs/PEDOMAN-ANGGOTA-5-DAN-6.md)**.

## 13. Kontak dan anggota kelompok

Isi nama dan username GitHub anggota kelompok pada bagian ini:

| No. | Nama | Username GitHub | Tanggung jawab |
|---:|---|---|---|
| 1 | Andini | [isi] | Ketua, database, koordinasi, integrasi |
| 2 | Peny | [isi] | Login dan autentikasi |
| 3 | Adesandria | [isi] | Modul Admin |
| 4 | Yansen | [isi] | Modul Dosen |
| 5 | Saniya | [isi] | Validasi, publikasi, riwayat |
| 6 | Dion | [isi] | Modul Mahasiswa |
