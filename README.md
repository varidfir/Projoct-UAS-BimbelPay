# BimbelPay

## Identitas Mahasiswa

- Nama: Varid Firmansyah
- NIM: 2305101020
- Kelas: 7B
- Program Studi: Teknik Informatika
- Mata Kuliah: Pemrograman Mobile
- Tahun Akademik: 2026/2027

## Deskripsi Proyek

BimbelPay adalah aplikasi Android untuk mengelola data siswa dan pencatatan pembayaran bimbingan belajar.

Permasalahan yang ingin diselesaikan adalah pencatatan data siswa dan pembayaran yang masih dilakukan secara manual sehingga sulit untuk dicari, diperbarui, dan dipantau. Aplikasi ini menyediakan pencatatan digital yang terstruktur untuk membantu pengelola bimbingan belajar mengelola informasi siswa, status pembayaran, statistik, dan kuitansi secara lebih efisien.

Tujuan pengembangan aplikasi adalah menyediakan aplikasi mobile yang mudah digunakan, menyimpan data secara lokal, dan membantu proses pengelolaan operasional bimbingan belajar tanpa bergantung pada backend atau koneksi internet.

## Fitur Aplikasi

1. Manajemen data siswa, termasuk tambah, lihat, ubah, hapus, pencarian, dan detail siswa.
2. Manajemen pembayaran, termasuk tambah, lihat, ubah, hapus, dan pemantauan status Lunas atau Belum Bayar.
3. Dashboard untuk menampilkan ringkasan statistik siswa dan pembayaran.
4. Pembuatan dan penampilan kuitansi digital.
5. Penyimpanan preferensi aplikasi secara lokal.
6. Penyimpanan seluruh data siswa dan pembayaran menggunakan Room Database.

## Screenshot Hasil Implementasi

Dokumentasi tampilan aplikasi disimpan pada folder: [Screenshot](https://github.com/varidfir/Projoct-UAS-BimbelPay/tree/main/Screenshot)

## Teknologi yang Digunakan

### Mobile

- Bahasa Pemrograman: Kotlin
- Framework: Android SDK dan AndroidX
- Tools: Android Studio, Gradle Kotlin DSL

### Backend (Jika ada)

- Backend/API: Tidak digunakan
- Keterangan: Seluruh proses aplikasi dijalankan pada perangkat Android.

### Database (Jika ada)

- DBMS: SQLite melalui Room Database
- Nama Database: Database lokal aplikasi

## Arsitektur Aplikasi

BimbelPay menggunakan arsitektur aplikasi mobile lokal tanpa backend/API. Antarmuka pengguna dibangun dengan Activity dan XML, kemudian berinteraksi dengan DAO Room untuk melakukan operasi data.

Alur aplikasi adalah sebagai berikut:

```text
Antarmuka (Activity/XML)
        |
        v
DAO Room / BimbelPreferences
        |
        v
Room Database (SQLite) / SharedPreferences
```

Data siswa dan pembayaran disimpan di Room Database lokal pada perangkat. Preferensi aplikasi disimpan melalui `SharedPreferences`. Karena tidak terdapat backend, aplikasi tidak memerlukan koneksi internet untuk mengakses atau mengubah data setelah proses instalasi.

## Struktur Repository

```text
Projoct-UAS-BimbelPay/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/bimbelpay/
│   │   │   ├── AppDatabase.kt         # Konfigurasi Room Database
│   │   │   ├── BimbelPreferences.kt   # Penyimpanan preferensi lokal
│   │   │   ├── MainActivity.kt        # Halaman dashboard utama
│   │   │   ├── SiswaActivity.kt       # Daftar dan pencarian siswa
│   │   │   ├── PembayaranActivity.kt  # Daftar dan status pembayaran
│   │   │   ├── KuitansiActivity.kt    # Tampilan kuitansi digital
│   │   │   ├── *Dao.kt                # Operasi data Room
│   │   │   ├── *Entity.kt             # Struktur tabel Room
│   │   │   └── *Activity.kt           # Halaman fitur aplikasi
│   │   ├── res/                       # Layout, drawable, nilai, dan sumber UI
│   │   └── AndroidManifest.xml        # Konfigurasi aplikasi Android
│   └── build.gradle.kts               # Dependensi dan konfigurasi module app
├── gradle/                            # Konfigurasi Gradle dan version catalog
├── build.gradle.kts                   # Konfigurasi plugin proyek
├── settings.gradle.kts                # Nama proyek dan module
├── gradlew                            # Gradle Wrapper untuk Linux/macOS
├── gradlew.bat                        # Gradle Wrapper untuk Windows
├── Screenshot/                        # Screenshot hasil implementasi aplikasi
└── README.md                          # Dokumentasi proyek
```

## Persyaratan Menjalankan Aplikasi

- Android Studio dengan dukungan Gradle terbaru.
- Android SDK API 37.
- JDK 11.
- Perangkat Android dengan USB Debugging aktif atau Android Emulator.
- Koneksi internet untuk sinkronisasi Gradle dan pengunduhan dependensi pertama kali.

## Cara Menjalankan Aplikasi

1. Clone repository:

   ```bash
   git clone https://github.com/varidfir/Projoct-UAS-BimbelPay.git
   ```

2. Buka folder `Projoct-UAS-BimbelPay` melalui Android Studio.
3. Tunggu proses **Gradle Sync** selesai.
4. Pastikan Android SDK dan dependensi proyek tersedia.
5. Hubungkan perangkat Android melalui USB Debugging atau jalankan Android Emulator.
6. Pilih perangkat pada daftar perangkat Android Studio.
7. Klik **Run** untuk membangun dan menjalankan aplikasi.

## Konfigurasi Database

Aplikasi menggunakan Room Database (SQLite) lokal, sehingga tidak memerlukan pembuatan database eksternal atau import file `database.sql`.

1. Pastikan dependensi Room Database tersedia pada `app/build.gradle.kts`.
2. Jalankan **Gradle Sync** pada Android Studio.
3. Buka aplikasi pada perangkat atau emulator.
4. Room Database akan dibuat secara otomatis pada penyimpanan internal aplikasi saat pertama kali digunakan.

Konfigurasi database terdapat pada `AppDatabase.kt`, sedangkan struktur tabel didefinisikan pada `SiswaEntity.kt` dan `PembayaranEntity.kt`.

## File APK

File APK debug dapat dibuat melalui Android Studio:

1. Buka menu **Build**.
2. Pilih **Build Bundle(s) / APK(s)**.
3. Pilih **Build APK(s)**.
4. Setelah proses selesai, pilih **Locate** untuk membuka lokasi APK.

Lokasi APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Referensi

- [Android Developers](https://developer.android.com/)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Material Design 3](https://m3.material.io/)
- [Kotlin Coroutines](https://developer.android.com/kotlin/coroutines)
