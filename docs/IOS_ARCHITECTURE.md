# Arsitektur Tazer iOS (SwiftUI, v2.0.3)

Port native Tazer Android v2.0.3 di `ios/`. Kontrak data, scheduler, dan aturan Naikkan jadwal mengikuti `DATA_AND_API_CONTRACT.md` dan `SCHEDULER_SPEC.md`; dokumen ini tidak mengubahnya.

## Target dan biaya
- iOS 16.0+, SwiftUI, proyek dibuat oleh XcodeGen dari `ios/project.yml`. Bundle ID `com.tazer.taskorganizer`.
- Rp 0: tanpa Apple Developer Program. IPA tidak ditandatangani dan ditandatangani ulang oleh SideStore, AltStore, atau Sideloadly dengan Apple ID gratis.
- Tanpa entitlement berbayar: tanpa APNs, iCloud/CloudKit, Sign in with Apple, App Groups, atau WidgetKit. Pipeline CI menggagalkan build bila ada `.mobileprovision`, `.entitlements`, atau string entitlement terlarang di binary.

## Lapisan (`ios/Tazer/Sources`)
- `Domain/`: Scheduler, DailyPlanner (auto-planner 4 lapisan), TimelineGaps (Waktu luang dan Naikkan jadwal), Reminders, OfflineAnalyzer, IcsCodec, BackupCodec. Murni Swift, waktu sebagai parameter.
- `Data/`: LocalStore (penyimpanan lokal per UID), NotificationManager (`UNUserNotificationCenter`, batas 64 pending), SoundPlayer, CloudIntegration (Supabase `tazer-db` + Cloudflare Workers).
- `UI/`: NeumorphicTheme (Light `#EDF2FB`, Dark `#141923`, 6 aksen), Hari Ini, Tugas, Kalender, Statistik, Pengaturan 5 grup, Forms.
- Konfigurasi publik (URL Supabase, publishable key, URL backend) disuntik saat build lewat variabel Actions `TAZER_*`; tidak ada rahasia di repo. Kunci server tetap hanya di backend.

## Verifikasi (`.github/workflows/ios-build.yml`, macOS)
1. XCTest unit (16 tes), 2. XCUITest Light dan Dark dengan screenshot, 3. komposit `Tazer-iOS-v2.0.3-verification-composite.png`, 4. build Release `iphoneos` arm64 tanpa signing, 5. paket `Tazer-iOS-v2.0.3.ipa` + `SHA256SUMS.txt`, 6. cek struktur IPA (Info.plist, arm64, 6 `.wav`, bebas entitlement berbayar).

## Rilis
IPA dipublikasikan sebagai **pre-release** bertag `ios-v2.0.3`. Pre-release dan tag non-SemVer tidak dipilih `releases/latest`, sehingga pembaruan Android (`ReleaseUpdates.kt`) tidak terpengaruh.

## Batasan
Belum diuji di iPhone fisik (hanya Simulator). Notifikasi terjadwal, bunyi custom, dan penandatanganan ulang SideStore/AltStore/Sideloadly perlu dicoba owner. Apple ID gratis membuat sertifikat kedaluwarsa 7 hari; SideStore/AltStore memperbarui otomatis.
