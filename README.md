# KostCare

## Identitas Mahasiswa

- Nama: Arrudya Devandra
- NIM: 2305101007
- Kelas: [Isi Kelas]
- Program Studi: [Isi Program Studi]
- Mata Kuliah: Pemrograman Mobile
- Tahun Akademik: [Isi Tahun Akademik]

## Deskripsi Proyek

**KostCare** adalah aplikasi Android native berbahasa Indonesia yang berfungsi sebagai asisten pribadi bagi anak kost untuk mengelola kebutuhan sehari-hari secara praktis dan terorganisir. Aplikasi ini berjalan **100% offline** menggunakan penyimpanan lokal **Room Database (SQLite)** sehingga dapat digunakan langsung tanpa proses login, registrasi, akun, maupun koneksi internet.

**Permasalahan yang ingin diselesaikan:**
- Kebutuhan bulanan kost (seperti galon, gas, beras, sabun, dan mie instan) sering mendadak habis karena tidak terpantau.
- Rutinitas harian kamar (seperti beres-beres kamar, cuci baju, piket, atau jadwal kuliah/kerja) mudah terlewat.
- Pengeluaran harian anak kost sulit terkontrol tanpa pencatatan sederhana dan target anggaran bulanan.

**Tujuan pengembangan:**
- Menyediakan satu aplikasi ringan, bersih, dan minimalis (tema terang *Sage Green* `#4A7C59` dengan latar `#F8F9F7`) yang langsung terbuka ke layar Beranda.
- Membantu pengguna memantau stok yang menipis/habis, menjaga konsistensi rutinitas harian, dan mengontrol pengeluaran Rupiah terhadap target anggaran bulanan secara privat di perangkat masing-masing.

## Fitur Aplikasi

1. **Beranda (Dashboard)**
   - Sapaan dinamis sesuai waktu lokal (Pagi/Siang/Sore/Malam) dan tanggal hari ini.
   - Ringkasan total pengeluaran bulan berjalan lengkap dengan indikator progres anggaran bulanan (jika target sudah diatur).
   - Ringkasan jumlah stok yang perlu perhatian (*Habis* dan *Menipis*) yang terhubung langsung ke filter *Perlu Dibeli*.
   - Pratinjau daftar rutinitas hari ini yang dapat langsung dicentang dari Beranda.
   - Tombol aksi cepat (*Catat Keluar* dan *Cek Stok*).

2. **Stok Kebutuhan Bulanan**
   - CRUD lengkap (*Tambah*, *Edit*, *Hapus* dengan *Undo Snackbar*) daftar kebutuhan kost.
   - Atribut item: Nama barang, Kategori (*Makan*, *Mandi*, *Kebersihan*, *Lainnya*), Status (*Aman*, *Menipis*, *Habis*), dan jumlah/catatan opsional.
   - Filter berdasarkan kategori maupun status (termasuk pintasan **Perlu Dibeli** untuk menampilkan barang *Habis* dan *Menipis* sekaligus).
   - Ubah status cepat sekali ketuk langsung pada label status item.

3. **Rutinitas & Kegiatan Harian**
   - CRUD lengkap daftar to-do dan rutinitas harian dengan pemilih waktu (*Material 3 TimePicker*).
   - Pilihan pengulangan: **Harian** atau **Sekali saja**.
   - Checkbox penyelesaian dengan animasi teks tercoret dan kartu progres harian (*X dari Y selesai*).
   - **Auto-reset harian**: rutinitas bertipe *Harian* otomatis kembali belum dicentang setiap berganti hari baru saat aplikasi dibuka atau kembali aktif (`ON_RESUME`).

4. **Catatan Pengeluaran (Keuangan)**
   - Input cepat pengeluaran dengan pemformatan otomatis angka Rupiah, tombol nominal cepat (*10rb*, *20rb*, *50rb*, *100rb*), Kategori (*Makan*, *Transportasi*, *Kebutuhan Kost*, *Hiburan*, *Lainnya*), catatan singkat, dan pemilih tanggal (*Material 3 DatePicker*).
   - Ringkasan otomatis total pengeluaran **Bulan Ini** dan **Hari Ini**.
   - **Target Anggaran Bulanan** opsional dengan progress bar dinamis (berubah warna saat mendekati atau melebihi batas anggaran).
   - Filter kategori transaksi, riwayat dikelompokkan per tanggal dengan subtotal harian, serta hapus transaksi dengan opsi *Urungkan (Undo)*.

> Saat pertama kali dijalankan, aplikasi dimulai dalam keadaan **kosong tanpa data contoh**, dilengkapi ilustrasi panduan minimalis dan tombol aksi cepat di setiap layar.

## Teknologi yang Digunakan

### Mobile
- Bahasa Pemrograman: Kotlin (`2.4.21`)
- Framework & UI: Jetpack Compose + Material 3 (`Compose BOM 2026.06.01`), Navigation Compose (`2.8.9`), Lifecycle & ViewModel Compose (`2.8.7`), Kotlin Coroutines & Flow (`1.10.2`)
- Build & Tools: Android Studio, Gradle (Kotlin DSL), Android Gradle Plugin (`9.1.1`), KSP (`2.3.14`)
- Tipografi Lokal: `Plus Jakarta Sans` dan `Inter` (dibundel di `res/font/`, tanpa Downloadable Fonts)

### Backend (Jika ada)
- Tidak ada (aplikasi dirancang **100% offline** tanpa server backend, autentikasi, atau API eksternal).

### Database (Jika ada)
- DBMS: SQLite lokal melalui **Android Jetpack Room (`2.7.0`)**
- Nama Database: `kostcare_local.db`
- Tabel / Entity:
  - `stock_items` — menyimpan daftar stok kebutuhan kost
  - `routines` — menyimpan rutinitas harian & sekali saja beserta `lastCompletedDate` untuk auto-reset harian
  - `expenses` — menyimpan catatan pengeluaran Rupiah
  - `budgets` — menyimpan target anggaran bulanan berdasarkan `monthKey` (`YYYY-MM`)

## Arsitektur Aplikasi

Aplikasi menerapkan arsitektur **MVVM (Model-View-ViewModel)** dengan **Repository Pattern** dan **Room Database** sebagai satu-satunya sumber data lokal (*single source of truth*):

```text
Jetpack Compose UI (Beranda, Stok, Rutinitas, Keuangan + Bottom Sheet / Dialog)
                                  │
                     StateFlow / Event Actions
                                  ▼
                KostCareViewModel (Filter, Agregasi, Reset Harian)
                                  │
                      Suspend CRUD & Flow<List>
                                  ▼
                       KostCareRepository
                                  │
                                  ▼
      Room DAO (StockDao, RoutineDao, ExpenseDao, BudgetDao)
                                  │
                                  ▼
           KostCareDatabase / SQLite (kostcare_local.db)
```

- Tidak ada komunikasi ke backend/API maupun dependensi jaringan aktif; seluruh proses baca, tulis, filter, dan perhitungan ringkasan berlangsung secara lokal dan reaktif melalui `Flow` dan `StateFlow`.
- Dependensi jaringan/Firebase bawaan template telah dinonaktifkan pada `app/build.gradle.kts` untuk menjaga ukuran APK tetap ringan dan aplikasi sepenuhnya offline.

## Struktur Repository

```text
.
├── app/
│   ├── build.gradle.kts                  # Konfigurasi module app, applicationId, Compose, Room & KSP
│   ├── proguard-rules.pro                # Konfigurasi ProGuard/R8 untuk build release
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml       # Konfigurasi aplikasi, tema KostCare & launcher icon
│           ├── java/com/example/
│           │   ├── MainActivity.kt       # Entry point, inisialisasi DB/Repository/ViewModel & edge-to-edge
│           │   ├── model/                # Enum kategori/status & Room Entity (Stock, Routine, Expense, Budget)
│           │   ├── data/
│           │   │   ├── local/            # Room DAO & KostCareDatabase (singleton)
│           │   │   └── repository/       # KostCareRepository sebagai abstraksi akses data
│           │   ├── ui/
│           │   │   ├── KostCareApp.kt    # Shell Scaffold, Bottom Navigation Bar, NavHost, FAB & Snackbar
│           │   │   ├── navigation/       # Konstanta route & konfigurasi 4 tab navigasi
│           │   │   ├── state/            # KostCareUiState & KostCareViewModel
│           │   │   ├── screens/          # DashboardScreen, StockScreen, RoutineScreen, FinanceScreen
│           │   │   ├── components/       # Komponen flat M3 reusable & bottom sheet/dialog form
│           │   │   └── theme/            # Color, Type (Plus Jakarta Sans & Inter), Shape, Theme (Sage Green)
│           │   └── util/                 # Helper tanggal lokal Indonesia, konversi picker & format Rupiah
│           └── res/
│               ├── drawable/             # Adaptive icon foreground/background & ilustrasi flat minimalis
│               ├── font/                 # Font lokal plus_jakarta_sans.ttf & inter.ttf
│               ├── mipmap-*/             # Fallback icon launcher PNG (normal & round) semua densitas
│               └── values/               # strings.xml (Bahasa Indonesia), colors.xml, themes.xml
├── gradle/
│   └── libs.versions.toml                # Version catalog untuk seluruh dependensi & plugin Gradle
├── build.gradle.kts                      # Konfigurasi plugin tingkat root
├── settings.gradle.kts                   # Nama proyek (KostCare) & konfigurasi repository Gradle
├── metadata.json                         # Metadata nama & deskripsi proyek
└── README.md                             # Dokumentasi proyek
```

## Persyaratan Menjalankan Aplikasi

- **Android Studio** versi terbaru (mendukung AGP `9.1.1` dan Kotlin `2.4.21`).
- **JDK 11** atau lebih baru.
- **Android SDK** dengan:
  - `compileSdk`: `37`
  - `targetSdk`: `37`
  - `minSdk`: `24` (Android 7.0 Nougat ke atas)
- **Koneksi internet saat sinkronisasi Gradle pertama kali** hanya untuk mengunduh dependensi build (setelah terpasang di perangkat, aplikasi berjalan 100% offline).
- Emulator Android atau perangkat fisik dengan Android 7.0+.

## Cara Menjalankan Aplikasi

### Melalui Android Studio
1. Buka proyek **KostCare** di Android Studio (*File > Open*).
2. Tunggu hingga proses **Gradle Sync** selesai tanpa error.
3. Pilih perangkat fisik (dengan *USB Debugging* aktif) atau Android Emulator (minimal API 24).
4. Klik tombol **Run** (`Shift + F10`) untuk membangun dan memasang aplikasi.

### Melalui Terminal (Build APK)
```bash
# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK (memerlukan konfigurasi keystore signing release)
./gradlew :app:assembleRelease
```

### Backend
- Tidak ada langkah menjalankan backend karena seluruh data disimpan langsung di perangkat pengguna.

## Konfigurasi Database

Aplikasi **KostCare** tidak memerlukan pembuatan database server atau impor file `database/database.sql`.

1. Database SQLite lokal (`kostcare_local.db`) dibuat secara **otomatis oleh Room** saat aplikasi pertama kali dijalankan di perangkat.
2. Seluruh tabel (`stock_items`, `routines`, `expenses`, `budgets`) dimulai dalam kondisi kosong tanpa data contoh.
3. Pengguna dapat langsung menambahkan data stok, rutinitas, pengeluaran, dan target anggaran melalui antarmuka aplikasi.

## File APK

- **Debug APK (hasil build proyek):** `.build-outputs/app-debug.apk`
- **Ekspor manual dari Android Studio:** Pilih menu `Build > Build Bundle(s) / APK(s) > Build APK(s)` (output tersimpan di `app/build/outputs/apk/debug/app-debug.apk`).
- **Tautan APK / Release:** `[Cantumkan tautan Google Drive / GitHub Releases jika diunggah]`
