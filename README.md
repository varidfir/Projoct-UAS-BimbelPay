# BimbelPay (Aplikasi Pengelolaan Data Siswa dan Pembayaran Bimbingan Belajar)

## Identitas Mahasiswa

- Nama: Varid Firmansyah
- NIM: 2305101020
- Kelas: 7B
- Program Studi: Teknik Informatika
- Mata Kuliah: Pemrograman Mobile
- Tahun Akademik: 2026/2027

## Deskripsi Proyek

BimbelPay adalah aplikasi berbasis Android yang dirancang untuk membantu pengelola bimbingan belajar (bimbel) dalam mengelola data siswa serta pencatatan transaksi pembayaran iuran atau kursus bimbingan belajar secara digital, terstruktur, dan efisien.

Permasalahan yang ingin diselesaikan adalah proses pencatatan manual menggunakan buku atau rekap sederhana yang rentan terhadap kesalahan, kesulitan dalam melacak status pembayaran siswa (lunas atau belum lunas), serta proses pembuatan kuitansi yang memakan waktu. Dengan aplikasi ini, seluruh pencatatan data siswa, manajemen pembayaran bulanan, pemantauan statistik keuangan, dan pencetakan kuitansi dapat dilakukan secara praktis dalam satu genggaman.

## Fitur Aplikasi

1. **Manajemen Data Siswa**: Menambah, mengubah, menghapus, dan melihat detail informasi siswa yang terdaftar di bimbingan belajar.
2. **Pencatatan & Manajemen Pembayaran**: Mencatat transaksi pembayaran bimbel, melacak status pembayaran (Lunas / Belum Bayar), serta melakukan filter dan pembaruan status pembayaran.
3. **Dashboard & Statistik Keuangan**: Menampilkan ringkasan data penting seperti total siswa aktif, total pembayaran, serta statistik status pembayaran.
4. **Kuitansi Digital & Pengaturan**: Menghasilkan kuitansi/bukti pembayaran secara otomatis serta menyediakan menu pengaturan aplikasi.

## Teknologi yang Digunakan

### Mobile
- Bahasa Pemrograman: Kotlin
- Framework: Android SDK, AndroidX, Material Design 3, Coroutines
- Tools: Android Studio, Gradle, KSP (Kotlin Symbol Processing)

### Backend (Jika ada)
- *Aplikasi ini menggunakan arsitektur offline-first berbasis local database (Room).*

### Database (Jika ada)
- DBMS: SQLite (melalui Android Room Database)
- Nama Database: `bimbelpay_db`

## Arsitektur Aplikasi

Aplikasi BimbelPay dikembangkan menggunakan arsitektur lokal berorientasi Clean/MVVM dengan memanfaatkan **Room Database** (SQLite) sebagai lapisan penyimpanan data relasional secara lokal di perangkat Android. Operasi database dijalankan secara asynchronous menggunakan **Kotlin Coroutines** untuk memastikan performa UI tetap responsif. Data siswa dan transaksi pembayaran diakses melalui antarmuka DAO (*Data Access Object*).

## Struktur Repository

- `app/src/main/java/com/example/bimbelpay/`: Berisi kode sumber Kotlin untuk logika aplikasi.
  - `MainActivity.kt`: Dashboard utama aplikasi dengan ringkasan statistik dan menu navigasi.
  - `SiswaActivity.kt`, `TambahSiswaActivity.kt`, `EditSiswaActivity.kt`, `DetailSiswaActivity.kt`: Aktivitas terkait pengelolaan data siswa.
  - `PembayaranActivity.kt`, `TambahPembayaranActivity.kt`, `EditPembayaranActivity.kt`, `DetailPembayaranActivity.kt`: Aktivitas terkait pengelolaan pembayaran.
  - `KuitansiActivity.kt`: Aktivitas untuk menampilkan dan mencetak kuitansi pembayaran.
  - `PengaturanActivity.kt`: Aktivitas pengaturan aplikasi.
  - `AppDatabase.kt`: Konfigurasi Room Database.
  - `SiswaDao.kt`, `PembayaranDao.kt`: Akses data database (DAO).
  - `SiswaEntity.kt`, `PembayaranEntity.kt`: Model tabel data (Entity).
  - `BimbelPreferences.kt`: Pengelolaan preferensi lokal (SharedPreferences).
  - `SiswaAdapter.kt`, `PembayaranAdapter.kt`: Adapter RecyclerView untuk daftar siswa dan pembayaran.
- `app/src/main/res/`: Sumber daya antarmuka pengguna (Layout XML, Drawable, Values, Animasi).
- `build.gradle.kts`: Konfigurasi build dan dependensi proyek.

## Persyaratan Menjalankan Aplikasi

- Perangkat Lunak: Android Studio (Ladybug / Jellyfish / Hedgehog atau yang lebih baru)
- SDK: Android SDK (Compile SDK 37, Min SDK 24, Target SDK 37)
- Java Development Kit (JDK): JDK 11 atau lebih baru
- Perangkat / Emulator: Perangkat Android fisik atau Emulator Android dengan API level minimal 24.

## Cara Menjalankan Aplikasi

1. Clone atau unduh repository proyek ini ke komputer Anda.
2. Buka Android Studio, pilih **Open**, lalu arahkan ke direktori root proyek `BimbelPay`.
3. Tunggu proses *Gradle Sync* selesai hingga semua dependensi berhasil diunduh.
4. Hubungkan perangkat Android fisik (dengan mode *USB Debugging* aktif) atau jalankan Android Emulator.
5. Klik tombol **Run** (ikon Play hijau) di toolbar Android Studio untuk membangun dan menginstal aplikasi ke perangkat.

## Konfigurasi Database

1. Aplikasi ini menggunakan **Room Database (SQLite)** lokal yang tertanam di dalam perangkat Android.
2. Database dan tabel (`siswa` dan `pembayaran`) dibuat secara otomatis saat aplikasi pertama kali dijalankan.
3. Tidak diperlukan konfigurasi server database eksternal.

## File APK

File APK aplikasi dapat dibuat melalui Android Studio dengan memilih menu `Build > Build Bundle(s) / APK(s) > Build APK(s)`. File APK hasil build akan tersedia di folder `app/build/outputs/apk/debug/app-debug.apk`.

## Referensi

- Dokumentasi Resmi Android Developer: [https://developer.android.com](https://developer.android.com)
- Modul dan Panduan Praktikum Pemrograman Mobile
