# Pengumpulan UAS Pemrograman Bergerak

## Identitas Mahasiswa

| Keterangan | Identitas            |
| :--- |:---------------------|
| **Nama** | Varid Firmansyah     |
| **NIM** | 2305101020            |
| **Kelas** | 7B                   |
| **Program Studi** | Teknik Informatika   |
| **Mata Kuliah** | Pemrograman Bergerak |
| **Tahun Akademik** | 2026/2027            |

## Deskripsi

Repository ini berisi *source code*, dokumentasi, dan hasil implementasi aplikasi mobile untuk pengerjaan Ujian Akhir Semester (UAS) mata kuliah Pemrograman Bergerak.

Aplikasi yang dikembangkan bernama **BimbelPay** – Aplikasi Pengelolaan Data Siswa dan Pembayaran Bimbingan Belajar. Aplikasi Android ini dirancang khusus untuk membantu pengelola bimbingan belajar dalam mengelola data siswa serta pencatatan transaksi pembayaran iuran atau kursus bimbingan belajar secara digital, terstruktur, dan efisien.

Aplikasi ini dikembangkan menggunakan Android Studio dengan bahasa pemrograman Kotlin dan antarmuka XML berstandar Material Design 3. Penyimpanan data menggunakan **Room Database (SQLite)** sehingga seluruh data siswa dan transaksi pembayaran dapat dikelola secara lokal pada perangkat dengan aman dan andal.

---

## Deskripsi Pengerjaan UAS

Pada pengerjaan UAS Pemrograman Bergerak ini, dikembangkan aplikasi Android bernama **BimbelPay**. Aplikasi ini memiliki fungsi utama untuk membantu mempermudah manajemen operasional bimbingan belajar.

Pengguna dapat menambahkan data siswa baru (nama, jenjang, mata pelajaran, nomor telepon, alamat), mencatat transaksi pembayaran bulanan (jumlah bayar, tanggal, status lunas/belum bayar), melihat statistik keuangan secara *real-time*, serta menghasilkan kuitansi digital pembayaran secara otomatis.

Data aplikasi disimpan menggunakan database Room (SQLite) dengan pemrosesan asynchronous menggunakan Kotlin Coroutines agar performa aplikasi tetap responsif.

Tampilan antarmuka dirancang modern dengan kombinasi warna yang bersih, card view yang interaktif, serta navigasi yang intuitif dan mudah digunakan.

---

## Teknologi yang Digunakan

| Teknologi | Keterangan |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin |
| **Layout Antarmuka** | XML (Material Components 3) |
| **Framework** | Android SDK, AndroidX, Kotlin Coroutines |
| **IDE** | Android Studio |
| **Database** | Room Database (SQLite) |
| **Komponen Antarmuka** | Material Design 3, RecyclerView, CardView, ConstraintLayout |
| **Penyimpanan Lokal** | SharedPreferences / BimbelPreferences |
| **Manajemen Versi** | Git dan GitHub |

---

## Fitur yang Diimplementasikan

1. **Manajemen Data Siswa**
   - Menambahkan siswa baru dengan informasi lengkap.
   - Melihat daftar seluruh siswa terdaftar menggunakan `RecyclerView`.
   - Mengubah (*Edit*) dan Menghapus (*Delete*) data siswa.
   - Pencarian dan detail informasi siswa.

2. **Pencatatan & Manajemen Pembayaran**
   - Mencatat transaksi pembayaran bimbel.
   - Menandai dan memantau status pembayaran (Lunas / Belum Bayar).
   - Filter daftar pembayaran berdasarkan status atau siswa.
   - Edit dan hapus catatan pembayaran.

3. **Dashboard & Statistik Keuangan**
   - Menampilkan ringkasan data statistik penting seperti total siswa aktif, total pembayaran terkumpul, dan status pembayaran.

4. **Kuitansi Digital**
   - Menghasilkan dan menampilkan bukti / kuitansi pembayaran secara digital dan terstruktur.

5. **Pengaturan Aplikasi**
   - Pengaturan preferensi dan informasi aplikasi lokal.

6. **Penyimpanan Offline**
   - Menyimpan seluruh data siswa dan transaksi secara lokal menggunakan Room Database (SQLite).

---

## Struktur Folder

Struktur utama proyek Android Studio:

```text
2305101032_7B_BimbelPay/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/bimbelpay/
│   │       │       ├── AppDatabase.kt
│   │       │       ├── BimbelPreferences.kt
│   │       │       ├── DetailPembayaranActivity.kt
│   │       │       ├── DetailSiswaActivity.kt
│   │       │       ├── EditPembayaranActivity.kt
│   │       │       ├── EditSiswaActivity.kt
│   │       │       ├── KuitansiActivity.kt
│   │       │       ├── MainActivity.kt
│   │       │       ├── Pembayaran.kt
│   │       │       ├── PembayaranActivity.kt
│   │       │       ├── PembayaranAdapter.kt
│   │       │       ├── PembayaranDao.kt
│   │       │       ├── PembayaranEntity.kt
│   │       │       ├── PengaturanActivity.kt
│   │       │       ├── SiswaActivity.kt
│   │       │       ├── SiswaAdapter.kt
│   │       │       ├── SiswaDao.kt
│   │       │       ├── SiswaEntity.kt
│   │       │       ├── TambahPembayaranActivity.kt
│   │       │       └── TambahSiswaActivity.kt
│   │       │
│   │       ├── res/
│   │       │   ├── anim/
│   │       │   ├── drawable/
│   │       │   ├── layout/
│   │       │   ├── mipmap/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── screenshots/
│   ├── dashboard.png
│   ├── daftar_siswa.png
│   ├── pembayaran.png
│   └── kuitansi.png
│
└── README.md
```

---

## Persyaratan Menjalankan Aplikasi

Perangkat lunak dan kebutuhan yang diperlukan:
- **Android Studio** (Ladybug / Jellyfish / Hedgehog atau versi terbaru).
- **Android SDK** (Compile SDK 37, Min SDK 24, Target SDK 37).
- **JDK** (JDK 11 atau versi yang sesuai dengan konfigurasi Gradle proyek).
- **Perangkat Android** (fisik dengan USB Debugging aktif) atau **Android Emulator**.
- Sistem operasi Windows, Linux, atau macOS.
- Koneksi internet untuk proses awal sinkronisasi Gradle dan pengunduhan dependensi.

---

## Cara Menjalankan Aplikasi

1. Clone repository dari GitHub:
   ```bash
[   git clone https://github.com/levydanendra775/2305101032_7B_BimbelPay.git
](https://github.com/varidfir/Projoct-UAS-BimbelPay.git)   ```
2. Buka **Android Studio**.
3. Pilih **Open** dan arahkan ke folder repository proyek yang telah diunduh.
4. Tunggu proses **Gradle Sync** sampai selesai.
5. Pastikan Android SDK dan dependensi proyek sudah tersedia.
6. Hubungkan perangkat Android melalui USB Debugging atau jalankan Android Emulator.
7. Pilih perangkat pada daftar device Android Studio.
8. Klik tombol **Run** (ikon Play hijau) untuk membangun dan menjalankan aplikasi.
9. Tunggu proses instalasi hingga aplikasi **BimbelPay** terbuka pada perangkat.

---

## Screenshot Hasil Implementasi

Dokumentasi screenshot hasil implementasi aplikasi disimpan pada folder:
`screenshots/`

Screenshot yang didokumentasikan meliputi:
- Halaman Dashboard utama aplikasi BimbelPay.
- Halaman Manajemen Data Siswa.
- Halaman Pencatatan & Status Pembayaran.
- Halaman Kuitansi Digital.

---

## File APK

File APK hasil build aplikasi dapat ditemukan pada direktori:
`app/build/outputs/apk/debug/app-debug.apk`

Untuk menghasilkan APK melalui Android Studio:
1. Buka menu **Build**.
2. Pilih **Build Bundle(s) / APK(s)**.
3. Klik **Build APK(s)**.
4. Tunggu proses build selesai.
5. Klik **Locate** untuk membuka lokasi file APK.

---

## Referensi

- [Android Developers – Android SDK](https://developer.android.com)
- [Android Developers – Room Database (SQLite)](https://developer.android.com/training/data-storage/room)
- [Android Developers – RecyclerView & Material Design](https://developer.android.com/reference/androidx/recyclerview/widget/RecyclerView)
- [Android Developers – Kotlin Coroutines](https://developer.android.com/kotlin/coroutines)

---

**Nama Aplikasi:** BimbelPay – Pengelolaan Data Siswa dan Pembayaran Bimbingan Belajar  
**Platform:** Android  
**Mata Kuliah:** Pemrograman Bergerak  
