# LendTrack: Item Lending & Borrowing Tracker

Final Project Pemrograman Perangkat Bergerak (M), Kelompok Lavita 03
- 5053251014 Muhammad Rafi Riansjah
- 5053251035 Azendra Kenar Arviant

Aplikasi Android untuk mencatat barang yang dipinjamkan ke orang lain atau dipinjam dari orang lain.

## Teknologi
Kotlin, Jetpack Compose + Material 3, Navigation Compose, ViewModel + StateFlow (MVVM), Room Database, Coroutines + Flow.

## Struktur Folder
```
app/src/main/java/com/lavita03/lendtrack/
├── MainActivity.kt          titik awal aplikasi
├── data/                    Loan (entity), LoanDao, AppDatabase, LoanRepository, DateUtils
├── viewmodel/               LoanViewModel
├── navigation/              NavGraph + Routes
└── ui/
    ├── theme/               warna & tema (termasuk mode gelap)
    ├── components/          LoanCard, StatusBadge, SummaryCard, AppTopBar, BottomNavBar, DateField
    └── screens/             Splash, Dashboard, LoanList, LoanForm, LoanDetail, History
```

## Cara Menjalankan
1. Buka folder ini di Android Studio (File > Open).
2. Tunggu Gradle Sync selesai.
3. Pilih emulator/HP lalu tekan Run (▶).

## Build APK
Build > Build App Bundle(s) / APK(s) > Build APK(s). File ada di `app/build/outputs/apk/debug/app-debug.apk`.
