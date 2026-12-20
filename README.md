# Tazer

Tazer membantu mahasiswa mencatat tugas, menyusun jadwal belajar, dan melacak sesi fokus. Tugas, jadwal, dan timer dapat dipakai secara offline. Akun Supabase menambahkan sinkronisasi antarperangkat, dan PRO menyediakan hingga 100 analisis AI per bulan melalui server, termasuk scan tugas dari foto atau screenshot. Smart Daily Briefing mengirim ringkasan jadwal setiap pagi dan review setiap malam. Tampilannya memakai gaya neumorphic biru-putih dalam mode Light dan Dark ([spesifikasi UI](docs/UI_NEUMORPHIC_SPEC.md)). Jadwal tetap bisa diisi manual atau diimpor dari .ics, .csv, .xlsx, maupun foto KRS lewat tombol `+` di Kalender. Tugas bisa dicari dan difilter per mata kuliah dengan warna yang konsisten, dibagikan ke teman kelompok, diekspor ke `.ics`, dan dicadangkan ke file JSON.

## Instalasi Android

1. Buka [GitHub Releases](https://github.com/FirmanFelixNduru/Tazer/releases/latest) dan unduh APK bertanda tangan.
2. Buka APK melalui penginstal Android. Untuk memperbarui instalasi, pasang APK baru langsung di atas versi lama.
3. Di Tazer, buka **Pengaturan → Pembaruan aplikasi → Cek Update** untuk melihat rilis berikutnya.

Rilis GitHub menampilkan SHA-256 APK. Tazer mendukung Android 8.0 (API 26) ke atas.

## Instalasi iOS (sideload, gratis)

Tazer iOS (SwiftUI, iOS 16+) dibagikan sebagai `.ipa` tanpa tanda tangan lewat [rilis iOS](https://github.com/FirmanFelixNduru/Tazer/releases/tag/ios-v2.0.3). Tidak perlu Apple Developer Program berbayar.

1. Unduh `Tazer-iOS-v2.0.3.ipa` dan cocokkan SHA-256 dengan `SHA256SUMS.txt`.
2. **SideStore**: buka SideStore → tab Sources/My Apps → `+` → pilih file `.ipa`. **AltStore**: dari AltServer di komputer, atau di AltStore tekan `+` dan pilih `.ipa`. **Sideloadly**: sambungkan iPhone, seret `.ipa` ke Sideloadly, masukkan Apple ID gratis, lalu Start.
3. Di iPhone buka **Pengaturan → Umum → VPN & Manajemen Perangkat**, percayai profil Apple ID Anda. Aktifkan Mode Pengembang bila diminta.
4. Apple ID gratis membatasi masa berlaku 7 hari dan maksimal 3 aplikasi sideload; SideStore/AltStore menyegarkan otomatis. Detail: [arsitektur iOS](docs/IOS_ARCHITECTURE.md).

## Pengembangan lokal

- `android/` memuat aplikasi Kotlin, Jetpack Compose, Room, serta tes perangkat. Jalankan `gradlew.bat :app:assembleDebug :app:testDebugUnitTest` dari folder tersebut dengan JDK 25 dan Android SDK 37.
- `ios/` memuat aplikasi SwiftUI; dibangun dan diuji di CI macOS (`.github/workflows/ios-build.yml`).
- `backend/` memuat Worker TypeScript, migrasi Supabase, dan mode mock. Jalankan `npm ci` dan `npm test` dari folder tersebut. [Panduan backend](backend/README.md)
- [Kontrak data/API](docs/DATA_AND_API_CONTRACT.md) dan [spesifikasi scheduler](docs/SCHEDULER_SPEC.md) menjelaskan perilaku aplikasi.
