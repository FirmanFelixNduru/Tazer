# Tazer

Tazer membantu mahasiswa mencatat tugas, menyusun jadwal belajar, dan melacak sesi fokus. Tugas, jadwal, dan timer dapat dipakai secara offline. Akun Supabase menambahkan sinkronisasi antarperangkat, dan PRO menyediakan hingga 100 analisis AI per bulan melalui server, termasuk scan tugas dari foto atau screenshot. Smart Daily Briefing mengirim ringkasan jadwal setiap pagi dan review setiap malam. Tampilannya memakai gaya neumorphic biru-putih dalam mode Light dan Dark ([spesifikasi UI](docs/UI_NEUMORPHIC_SPEC.md)). Jadwal tetap bisa diisi manual atau diimpor dari .ics, .csv, .xlsx, maupun foto KRS lewat tombol `+` di Kalender. Tugas bisa dicari dan difilter per mata kuliah dengan warna yang konsisten, dibagikan ke teman kelompok, diekspor ke `.ics`, dan dicadangkan ke file JSON.

## Instalasi Android

1. Buka [GitHub Releases](https://github.com/FirmanFelixNduru/Tazer/releases/latest) dan unduh APK bertanda tangan.
2. Buka APK melalui penginstal Android. Untuk memperbarui instalasi, pasang APK baru langsung di atas versi lama.
3. Di Tazer, buka **Pengaturan → Pembaruan aplikasi → Cek Update** untuk melihat rilis berikutnya.

Rilis GitHub menampilkan SHA-256 APK. Tazer mendukung Android 8.0 (API 26) ke atas.

## Instalasi iOS (sideload, gratis) · update 1 ketukan

Tazer iOS (SwiftUI, iOS 16+) dibagikan sebagai `.ipa` tanpa tanda tangan lewat [rilis iOS](https://github.com/FirmanFelixNduru/Tazer/releases/tag/ios-v2.0.4). Tidak perlu Apple Developer Program berbayar. Pasang dan perbarui lewat **SideStore** atau **AltStore** dengan 3 langkah:

1. **Tambahkan sumber Tazer (sekali saja).** Di iPhone buka [halaman sumber Tazer](https://firmanfelixnduru.github.io/Tazer/) lalu ketuk **Tambah ke SideStore** atau **Tambah ke AltStore**. Cara manual: tab **Sources → `+`**, tempel `https://firmanfelixnduru.github.io/Tazer/altstore-source.json` (cadangan: `https://raw.githubusercontent.com/FirmanFelixNduru/Tazer/main/docs/altstore-source.json`).
2. **Pasang.** Pilih Tazer di tab Sources lalu ketuk **Get**. Di **Pengaturan → Umum → VPN & Manajemen Perangkat** percayai profil Apple ID Anda, dan aktifkan Mode Pengembang bila diminta.
3. **Update 1 ketukan.** Setiap rilis iOS baru muncul sebagai **Update** di SideStore/AltStore; ketuk sekali. Apple ID gratis membatasi masa berlaku 7 hari dan maksimal 3 aplikasi sideload, dan SideStore/AltStore menyegarkan otomatis.

Tanpa SideStore/AltStore: unduh `Tazer-iOS-v2.0.4.ipa`, cocokkan SHA-256 dengan `SHA256SUMS.txt`, lalu pasang lewat Sideloadly atau `+` di aplikasi. Berkas sumber (`docs/altstore-source.json`) dibuat otomatis oleh CI saat tag `ios-v*` terbit. Detail: [arsitektur iOS](docs/IOS_ARCHITECTURE.md).

## Baru di v2.2.0 (Android dan iOS)

- **Sistem animasi "Tactile Neumorphic Spring"**: tekan taktil dengan haptic, timeline yang bergeser halus (Naikkan jadwal, Lagi Sibuk, Kembalikan), pil tab dan tanggal yang meluncur, centang yang tergambar, angka timer bergulir dengan cincin progres, dan batang Statistik yang tumbuh.
- **Reduced Motion** sistem dihormati penuh dan **Haptic** bisa dimatikan di Pengaturan > Tampilan. Semua animasi native (tanpa pustaka tambahan).

## Baru di v2.1.0 (Android dan iOS)

- **Lagi Sibuk / Jadwal Molor**: `+15/+30/+60 mnt` atau sisa hari ini dari Hari Ini dan Focus Timer; Jadwal Tetap dan Acara tidak bergeser; tombol Kembalikan.
- **Google Calendar gratis**: langganan URL iCal rahasia (disimpan lokal) dan ekspor `.ics`; Pengaturan → Integrasi Kalender.
- **Preset Hari**: Hari Kerja, Akhir Pekan, Kejar Deadline, atau Kustom, per hari atau default.
- **Refleksi Mingguan**: fokus 7 hari, jam produktif terbaik, dan saran kalibrasi estimasi 1 ketukan.

## Pengembangan lokal

- `android/` memuat aplikasi Kotlin, Jetpack Compose, Room, serta tes perangkat. Jalankan `gradlew.bat :app:assembleDebug :app:testDebugUnitTest` dari folder tersebut dengan JDK 25 dan Android SDK 37.
- `ios/` memuat aplikasi SwiftUI; dibangun dan diuji di CI macOS (`.github/workflows/ios-build.yml`).
- `backend/` memuat Worker TypeScript, migrasi Supabase, dan mode mock. Jalankan `npm ci` dan `npm test` dari folder tersebut. [Panduan backend](backend/README.md)
- [Kontrak data/API](docs/DATA_AND_API_CONTRACT.md) dan [spesifikasi scheduler](docs/SCHEDULER_SPEC.md) menjelaskan perilaku aplikasi.
