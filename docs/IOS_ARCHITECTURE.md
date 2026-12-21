# Arsitektur Tazer iOS (SwiftUI, v2.1.0)

Port native Tazer Android v2.0.3 (iOS 2.0.4) di `ios/`. Kontrak data, scheduler, dan aturan Naikkan jadwal mengikuti `DATA_AND_API_CONTRACT.md` dan `SCHEDULER_SPEC.md`; dokumen ini tidak mengubahnya.

## Target dan biaya
- iOS 16.0+, SwiftUI, proyek dibuat oleh XcodeGen dari `ios/project.yml`. Bundle ID `com.tazer.taskorganizer`.
- Rp 0: tanpa Apple Developer Program. IPA tidak ditandatangani dan ditandatangani ulang oleh SideStore, AltStore, atau Sideloadly dengan Apple ID gratis.
- Tanpa entitlement berbayar: tanpa APNs, iCloud/CloudKit, Sign in with Apple, App Groups, atau WidgetKit. Pipeline CI menggagalkan build bila ada `.mobileprovision`, `.entitlements`, atau string entitlement terlarang di binary.

## Lapisan (`ios/Tazer/Sources`)
- `Domain/`: Scheduler, DailyPlanner (auto-planner 4 lapisan), TimelineGaps (Waktu luang dan Naikkan jadwal), Reminders, OfflineAnalyzer, IcsCodec, BackupCodec, **SyncEngine** (jurnal versi/writer, merge Cloud Sync), **DailyBriefing**, **TaskPackage** (`TAZER-TASK-V1`). Murni Swift, waktu sebagai parameter.
- `Data/`: LocalStore (penyimpanan lokal per UID + jurnal sinkronisasi + pengaturan briefing), NotificationManager (`UNUserNotificationCenter`, batas 64 pending: 60 pengingat + 4 briefing), SoundPlayer, CloudIntegration (Supabase `tazer-db` + Cloudflare Workers, refresh sesi 1x saat 401), ImageScan (kompres 1280 px JPEG, `/extract-task-image`).
- `UI/`: NeumorphicTheme (Light `#EDF2FB`, Dark `#141923`, 6 aksen), Hari Ini, Tugas, Kalender, Statistik, Pengaturan 5 grup, Forms.
- Konfigurasi publik (URL Supabase, publishable key, URL backend) disuntik saat build lewat variabel Actions `TAZER_*`; tidak ada rahasia di repo. Kunci server tetap hanya di backend.

## Paritas v2.1.0

Domain baru di `Tazer/Sources/Domain`: `BusyShift`, `DayMode`, `WeeklyReview`, `CalendarFeed` (validasi URL dan id UID deterministik). `AppStoreV210.swift` memuat aksi Lagi Sibuk + Kembalikan, Preset Hari, kalibrasi, dan langganan iCal (alamat di Keychain). UI: `V210Views.swift` (strip Hari Ini, sheet Lagi Sibuk, Preset Hari, Refleksi Mingguan) dan grup Pengaturan `Integrasi Kalender` serta `Preset Hari & Refleksi`. Field baru `WorkspaceData` bersifat opsional agar JSON lama tetap terbaca. Parser `.ics` iOS hanya mengembangkan RRULE mingguan; aturan lain menjadi satu kemunculan awal. Variabel Actions publik `TAZER_SUPABASE_URL`, `TAZER_SUPABASE_PUBLISHABLE_KEY`, dan `TAZER_BACKEND_URL` kini terisi sehingga Cloud Sync aktif pada build CI.

## Motion v2.2.0

`UI/Motion.swift` memuat token `TzMotion` (pegas `response/dampingFraction`), aturan murni yang diuji `MotionTests`, `TzHaptics` (UIKit generator, kompatibel iOS 16; kunci `tz.haptics.enabled`, default aktif), `TzPressStyle` (pengganti `.buttonStyle(.plain)`), `TzGrowing`, `TzCheckMark`/`TzStrikeText`/`TzSubtaskRow`, `TzProgressRing`, dan `tzBreathing`. Pil tab dan tanggal memakai `matchedGeometryEffect`; angka timer memakai `contentTransition(.numericText(countsDown: true))`. Reduce Motion dibaca dari `accessibilityReduceMotion` (ditambah argumen `-UITestReduceMotion` untuk XCUITest); semua animasi menjadi nil atau fade. Napas fokus berhenti saat `scenePhase != .active` dan tidak menyentuh penjadwalan notifikasi timer.

## Cloud Sync iOS (paritas Android `CloudSync.kt`)
- Android memakai trigger SQLite; iOS menyimpan snapshot kanonis per baris di `syncjournal_<uid>.json` dan membandingkannya saat sinkronisasi (`SyncEngine.reconcile`). Hasilnya sama: versi naik per perubahan, tombstone per penghapusan, writer UUID per perangkat (`LocalStore.deviceWriterId`).
- Urutan: pull (halaman 24) → reconcile → push per 12 baris (ACK hanya untuk pasangan versi/writer yang dikirim) → pull. Menang berdasarkan `(version, writer)`. Sesi aktif (`RUNNING/OVERTIME/EXTENDED/PAUSED`) tidak pernah dikirim, dan pull yang menimpa tugas/sesi aktif ditunda tanpa memajukan kursor.
- Hanya UID berformat UUID yang disinkronkan; Mode Lokal (`tazer-local-guest`) tidak pernah memanggil jaringan.

## Verifikasi (`.github/workflows/ios-build.yml`, macOS)
0. tes skrip Python (`ios/scripts/test_ios_scripts.py`), 1. XCTest unit (termasuk `SyncEngineTests`, `CloudClientContractTests`, `ParityFeatureTests`), 2. XCUITest Light dan Dark dengan screenshot, 3. komposit `Tazer-iOS-v<versi>-verification-composite.png`, 4. build Release `iphoneos` arm64 tanpa signing, 5. paket `Tazer-iOS-v<versi>.ipa` + `SHA256SUMS.txt`, 6. cek struktur IPA (Info.plist, arm64, 6 `.wav`, bebas entitlement berbayar), 7. **secret scan isi `.ipa`** (`ios/scripts/scan_ipa_secrets.py`: Info.plist, resources, string binary + `strings`), 8. generator dan validator `altstore-source.json` (size cocok dengan `.ipa`, versi terbaru pertama).

## Rilis
IPA dipublikasikan sebagai **pre-release** bertag `ios-vX.Y.Z`. Mendorong tag itu menjalankan job `publish-ios-release`: membuat pre-release, mengunggah `.ipa` + `SHA256SUMS.txt`, lalu meng-commit `docs/altstore-source.json` (SideStore/AltStore Source v2, `ios/scripts/generate_altstore_source.py`). URL sumber: `https://firmanfelixnduru.github.io/Tazer/altstore-source.json` (GitHub Pages dari `docs/`), cadangan `raw.githubusercontent.com`. Pre-release dan tag non-SemVer tidak dipilih `releases/latest`, sehingga pembaruan Android (`ReleaseUpdates.kt`) tidak terpengaruh.

## Batasan
Paritas Android yang belum ada di iOS (dicatat jujur): impor jadwal `.csv`/`.xlsx`/foto KRS, BYOK (kunci AI milik user), Google OAuth, widget Home Screen, mode Jangan Ganggu otomatis saat fokus, dan alarm tepat waktu setara `setExactAndAllowWhileIdle` (iOS memakai notifikasi lokal). Briefing dijadwalkan sebagai notifikasi lokal untuk 2 kemunculan berikutnya dan dibangun ulang setiap aplikasi dibuka atau rencana dihitung ulang.
Belum diuji di iPhone fisik (hanya Simulator). Notifikasi terjadwal, bunyi custom, dan penandatanganan ulang SideStore/AltStore/Sideloadly perlu dicoba owner. Apple ID gratis membuat sertifikat kedaluwarsa 7 hari; SideStore/AltStore memperbarui otomatis.
