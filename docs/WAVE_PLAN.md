# Rencana eksekusi Tazer

Estimasi per wave adalah waktu kerja aktif. Jalur paralel mengikuti gate dan pemilik. Lead menangani keputusan lintas modul dan membuka pekerjaan berikutnya setelah bukti gate tersedia.

| Wave | Pekerjaan dan pemilik | Gate |
| --- | --- | --- |
| **0 — Blueprint** (~25 menit) | Lead menyusun aturan repo, kontrak, scheduler, dan brief. Architect memeriksa contoh algoritma. QA memeriksa konsistensi kontrak dan gate. | Kontrak ditautkan, contoh lolos pemeriksaan, graph dokumen bisa ditelusuri, ruang lingkup Wave 1 tercatat. |
| **1 — Fondasi** (~3 jam) | Core membuat `:app`, Room v1, repository per UID dan analyzer offline. Backend membuat HTTP, auth Supabase, kuota, dan adapter Gemini/Groq dengan mock. UI membuat login demo dan dua tab. Architect menyiapkan fixture scheduler. | Unit test Android dan backend lulus. Schema Room diekspor dan `assembleDebug` menghasilkan APK dengan package ID `com.tazer.taskorganizer`. |
| **2 — Tugas, PRO dan BYOK** (~5 jam) | Core mengimplementasikan ranking, weighted scheduler dan workflow arsip. UI menghubungkan form, profil dan jadwal tetap. Integrasikan login Supabase, cloud PRO, dan BYOK terenkripsi. | Jalur FREE offline, login Supabase, kuota PRO, dan BYOK terverifikasi. Cap, deadline, blok minimum, dan histori reopen punya bukti tes. |
| **3 — Focus dan replan** (~5 jam) | Core menghubungkan service, alarm, Room, Smart Shift, dan dynamic reschedule. UI menyambungkan countdown, aksi overtime, input tambahan, izin, dan peringatan. QA menguji race dan lifecycle perangkat. | Cutoff, kedua keputusan, pergeseran sekitar jadwal tetap, serta “Saya Lagi Sibuk” lulus integrasi dan pemulihan. |
| **4 — Audit dan kandidat rilis** (~4 jam) | Lead dan QA memeriksa signed APK sideload, staging free tier, aksesibilitas, dan regresi. Architect memeriksa invariant scheduler. | APK release ditandatangani dan diuji di HP. Google/email, kuota Supabase, AI free tier, Doze/reboot, dan permission matrix punya bukti. Distribusikan via sideload atau GitHub Releases gratis. |

## Urutan handoff Wave 1

1. **Lead (~20 menit).** Inisialisasi repo dan commit kontrak Rp 0. Kunci package `com.tazer.taskorganizer` dan baseline toolchain. Kirim lokasi kontrak dan graph ke pemilik.
2. **Core dan Backend (paralel, ~90 menit).** Core melakukan bootstrap Room dan kontrak repository. Backend melakukan bootstrap auth Supabase, tier/kuota, dan analyzer mock. Masing-masing menulis di area sendiri.
3. **Architect (~30 menit).** Kirim fixture scheduler berikut output ekspektasi ke Core dan QA. Ajukan revisi kontrak lewat Lead jika fixture menemukan ambiguitas.
4. **UI (~60 menit).** Hubungkan shell setelah struktur `:app` tersedia. Ambil schema UI dari kontrak dan gunakan state fixture sampai repository siap.
5. **QA dan Lead (~30 menit).** Jalankan gate Wave 1, selaraskan graph gabungan, dan keluarkan satu handoff yang menetapkan pemilik Wave 2. Kredensial eksternal diperlukan saat uji staging sesuai wave. Gunakan mock untuk gate lokal.

## Awalan system prompt untuk semua peran

> Kamu anggota tim Tazer. Baca `AGENTS.md` dan kontrak `docs/` sesuai area tugas. Sebelum membuka file lintas modul, jalankan `graphify query`, `path`, atau `explain`. Perbarui graph dengan `--update` setelah perubahan struktur. Terapkan `ponytail` dan pertahankan jalur kode minimal yang memenuhi kontrak. Jalankan gate yang relevan. Gunakan `i-have-adhd` untuk semua komunikasi dan handoff. Maksimal lima butir per kelompok dan satu aksi berikutnya di akhir.

Tempel awalan itu sebelum instruksi peran. Lead memakai model yang ditetapkan pada setiap dispatch jika tersedia di host. Catat model dan effort aktual pada handoff.

| Peran | Model dan effort | System prompt tambahan |
| --- | --- | --- |
| Orchestrator (Tech Lead / PM) | `claude-opus-5-5` high | Kamu menjaga kontrak lintas modul, urutan wave, ownership, integrasi dan gate. Delegasikan area tanpa tumpang tindih. Audit bukti sebelum membuka wave berikutnya. |
| System & Algorithm Architect | `claude-opus-5-5` high | Kamu menjaga rumus ranking, weighted allocation dan aturan transisi. Kirim fixture kecil dengan input, output dan invariant. Selaraskan perubahan kontrak dengan Lead, Core, dan QA. |
| Backend & AI Integration Dev | `claude-opus-5-5` high | Kamu memiliki `backend/`. Gunakan verifikasi identitas dan entitlement server pada jalur analyzer, Gemini/Groq dengan output ketat, serta tes batas kepercayaan. Serahkan contoh respons dan error untuk Android. |
| Android Core & Scheduler Dev | `claude-opus-5-5` high | Kamu memiliki `data/`, `domain/`, dan `timer/`. Terapkan state dan mutasi Room transaksional. Berikan state, event dan fixture kepada UI dan QA, serta verifikasi pemulihan timer. |
| Android UI/UX (Compose) Dev | `claude-opus-5-5` high | Kamu memiliki `ui/`. Buat layar Compose Material 3 untuk dua tab, input dan aksi timer. Gunakan state ViewModel serta label dan fokus yang dapat diakses. |
| Visual & UX Reference Analyst | `claude-opus-5-5` high | Kamu memiliki `docs/references/`. Analisis foto, screenshot, atau video referensi UI dan alur kerja dari owner. Simpan aset dengan nama deskriptif setelah memeriksa ukuran, lisensi, dan watermark. Susun token visual (palet Light/Dark, shadow/elevasi, tipografi, hierarki, kontras WCAG, pemetaan komponen), lalu kirim saran konkret kepada UI Dev, Core Dev, dan Architect sesuai `impeccable` dan `ponytail`. Kode UI menunggu persetujuan mockup dari owner. |
| QA & Security Reviewer | `claude-opus-5-5` high | Kamu memiliki rencana verifikasi dan temuan. Audit entitlement fail-closed, pembatasan UID, graph, APK, Doze, race, dan regresi scheduler. Berikan hasil aktual dan langkah perbaikan kepada pemilik. |

## Eskalasi ke effort `xhigh`

1. Seluruh peran memakai `claude-opus-5-5` `high`. **Two-Strike Rule**: naikkan ke `xhigh` hanya setelah dua percobaan `high` yang tercatat gagal pada bug atau tes yang sama, dan bukti menyebut penyebab kebuntuan.
2. Lead membatasi ruang lingkup eskalasi. Sertakan invariant, fixture, perilaku aktual/ekspektasi, hasil query graph, serta percobaan yang relevan.
3. Pemilik modul menerapkan perbaikan yang diterima dan menjalankan ulang tes. Lead mencatat penyebab, model/effort, hasil, dan keputusan gate.

## Gate interaksi UX untuk setiap rilis

Setiap gate rilis di bawah juga mensyaratkan [Pre-Release UX Interaction & Edge-Case Audit](../AGENTS.md#gate-wajib-pre-release-ux-interaction--edge-case-audit). Lead menolak rilis bila satu butir tidak punya bukti.

## Gate rilis 1.3.0

1. Verifikasi migrasi SQL dengan dua akun PostgreSQL lokal, RPC staging dan percobaan akses anon. Terapkan migrasi `20261126000000_cloud_sync.sql` sebelum smoke APK.
2. Deploy Worker dengan `npx wrangler deploy --keep-vars`. Uji readiness, penolakan 401, respons analyzer lama, dan respons dengan header saran checklist.
3. Uji Room v3 ke v4, antrean offline, replay konflik, checklist, kalibrasi, dan widget dari layar utama. Build APK signed versi 1.3.0 kode 9 dan uji upgrade dari APK 1.2.2 dengan akun, tugas, acara, dan pengaturan yang sudah tersimpan.

## Gate rilis 1.4.0

1. Uji parser iCalendar, pratinjau, impor ulang, dan replikasi hasil ke staging. Uji agregat statistik, rentang tujuh tanggal, akurasi, serta streak.
2. Uji tiga preset pada Scheduler dan simulasikan DND tanpa akses, aktif, jeda, selesai, dan pemulihan. Periksa Statistik dan impor file pada emulator API 37 di Light dan Dark.
3. Build APK signed 1.4.0 kode 10. Uji upgrade dari signed 1.3.0, termasuk akun, Cloud Sync, checklist, kalender, tema, dan widget yang telah dipasang. Periksa Worker `/health`, lint, tanda tangan, secret scan, dan graph.

## Gate rilis 1.5.0

1. Uji migrasi kuota 100 pada PostgreSQL dengan pemakaian lama, dua UID, akses role, dan permintaan paralel. Terapkan migrasi di Supabase Free, lalu cek angka dan satu pengurangan kuota melalui Worker.
2. Aktifkan provider Google di Supabase. Uji PKCE S256, state, callback sukses atau dibatalkan, email login, dan status provider di staging.
3. Audit working tree, seluruh sejarah Git, dan APK sebelum publikasi. Build signed 1.5.0 kode 11 dan uji upgrade dari 1.4.0. Publikasikan APK dan checksum, lalu cek endpoint GitHub Releases serta status Cek Update pada aplikasi.

## Gate rilis 1.6.0

1. Uji `/extract-task-image` untuk token salah/kedaluwarsa/tercabut, tier FREE/PRO/BYOK, MIME/signature/base64, batas 2 MiB, kuota bersama dan persaingan, output AI tidak valid, serta nol panggilan AI pada cabang tanpa otorisasi. Deploy Worker lalu uji `/health`, `401`, `400`/`413`, dan satu scan nyata ke Gemini Free.
2. Uji kompresi dan EXIF di perangkat, prefill form dari Photo Picker tanpa menyimpan sebelum ditinjau, serta pesan non-PRO. Uji Pengaturan Daily Briefing dengan spinner, persistensi, alarm terpasang dan dibatalkan, channel terpisah, deep link Jadwal/Statistik, serta penjadwalan ulang setelah reboot.
3. Build APK signed 1.6.0 kode 12 dan uji upgrade dari signed 1.5.0 dengan akun dan data. Lakukan smoke test Light dan Dark, lint, secret scan histori dan APK, lalu publikasikan rilis dan cek Cek Update dari 1.5.0.

## Gate rilis 1.7.0

1. Uji pencarian dan filter di dua tab, determinisme dan kontras warna mata kuliah, generator `.ics` beserta round-trip ke parser, backup JSON tanpa secret dengan deduplikasi, codec paket tugas, dan formatter catatan rilis di JVM.
2. Uji di emulator API 37: alur search/filter, warna chip pada Light dan Dark serta warna pilihan, ekspor `.ics` dan backup lewat SAF, restore dengan pratinjau, paket tugas melalui Share Sheet dan tautan, serta catatan rilis yang bersih. Lakukan juga upgrade signed dari 1.6.0.
3. Build APK signed 1.7.0 kode 13. Jalankan lint, secret scan histori dan APK, smoke test Light dan Dark, lalu publikasikan rilis dan cek `releases/latest`.

## Gate rilis 1.8.0

1. Uji `/extract-schedule-image` untuk auth, tier, MIME/signature, batas ukuran, kuota bersama, dan validasi output. Deploy Worker lalu uji `/health`, `401`, `400`, `413`, dan satu ekstraksi KRS nyata ke Gemini Free.
2. Di JVM, uji parser CSV (pemisah `,` dan `;`), XLSX OpenXML, ekstraksi jadwal JSON, deduplikasi dan bentrok, serta `.ics` dan backup untuk jam selesai dan warna acara. Di emulator API 37, uji tombol `+` Jadwal, halaman Acara dan Jadwal Tetap, lima sumber impor dengan ikon vektor, pratinjau terpadu, satu tombol Pengaturan fokus, migrasi Room v5 dengan Cloud Sync, serta upgrade signed dari 1.7.0.
3. Build APK signed 1.8.0 kode 14. Jalankan lint, secret scan, smoke test Light dan Dark, lalu publikasikan rilis.

## Gate rilis 1.9.0

1. Terapkan [spesifikasi UI neumorphic](UI_NEUMORPHIC_SPEC.md) setelah owner menyetujui mockup. Tidak ada perubahan Room, Cloud Sync, atau backend. Remember Me hanya mengatur penyimpanan sesi di `SessionVault`.
2. Di JVM, uji kontras token neumorphic dan warna mata kuliah di kanvas baru. Di emulator API 37, uji tombol `+` yang kini ada di Kalender (menggantikan "Tambah acara" dan tidak ada di Jadwal), login dengan Sign In, Sign Up, Remember Me, Forgot Password?, dan Continue with Google tanpa Discord/Facebook, render neumorphic Light dan Dark (piksel kanvas, gradien, dan bayangan), serta seluruh tes regresi. Backend tetap 31/31.
3. Build APK signed 1.9.0 kode 15 dengan keystore yang sama, lalu jalankan `apksigner verify`, lint debug/release dengan 0 error, dan secret scan riwayat Git serta APK. Uji upgrade in-place dari 1.8.0 (sesi, tugas, acara, jadwal tetap, tema, dan widget), smoke test Light dan Dark dengan screenshot komposit, publikasikan rilis, lalu verifikasi Cek Update dari 1.8.0.

## Gate rilis 1.9.1

1. Terapkan polish hasil uji owner di HP: empat tab ditambah gerigi Pengaturan, Back berupa ikon biru, segmen Light/Dark/System, kolom cari ramping, panel Filter (mata kuliah, kesulitan, deadline, durasi, urutan, sub-tugas, live count, Reset), inset kartu tugas, dan highlight biru untuk aksi utama ([spesifikasi UI](UI_NEUMORPHIC_SPEC.md#polish-v191)).
2. Build debug memakai `applicationIdSuffix ".debug"` (`com.tazer.taskorganizer.debug`, label Tazer Debug, skema `tazer-debug://`, FileProvider `${applicationId}.scan`). Tes instrumented berjalan di HP fisik owner, lalu paket `.debug` dan `.debug.test` dihapus. Tes JVM mencakup multi-filter dan sort.
3. Build APK signed 1.9.1 kode 16, lalu jalankan lint, `apksigner verify`, dan secret scan. Uji upgrade in-place 1.9.0 → 1.9.1 di HP owner hanya dengan `install -r`, ambil screenshot Light dan Dark, lalu publikasikan rilis.

## Gate rilis 2.0.0

1. Terapkan Daily Life Planner: Auto-Planner 4 lapisan, jeda transisi, rutinitas (Room v6 lokal), Atur Ulang tiga mode dan Geser, Kategori universal dengan profil cepat, FAB `+` per tab di atas bottom bar, aksen enam warna, Mode Lokal tanpa akun, serta Notifikasi & Pengingat dengan enam channel bunyi ([kontrak](DATA_AND_API_CONTRACT.md#preferensi-lokal-v200), [scheduler](SCHEDULER_SPEC.md#auto-planner-4-lapisan-v200), [UI](UI_NEUMORPHIC_SPEC.md#aksen-tema-v200)). Backend dan `tazer-db` tidak berubah.
2. JVM menguji planner 4 lapisan (konflik, prioritas, jeda, jam terkunci vs otomatis, tiga mode Atur Ulang, Geser, < 50 ms), backup rutinitas, kontras enam aksen, interval pengingat, dan pemetaan channel. Instrumented di HP `f27c063e` menguji migrasi v5→v6, repository rutinitas, task layer di sekitar rutinitas, channel bunyi, dan regresi UI; paket `.debug` dan `.debug.test` dihapus setelahnya.
3. Build APK signed 2.0.0 kode 17 dengan keystore yang sama, `apksigner verify`, lint debug/release 0 error, dan secret scan riwayat Git serta APK. Uji upgrade in-place 1.9.1 → 2.0.0 hanya dengan `install -r`, ambil screenshot komposit (Light, Dark, Oranye, Hijau, FAB, Edit Jeda, Edit Rutinitas, Atur Ulang, Notifikasi), lalu publikasikan rilis.

## Gate rilis 2.0.1

1. Terapkan lima perbaikan UX dari mockup yang disetujui owner: satu pintu `+` jadwal di Hari Ini (Kalender tanpa FAB), form Dropdown + Kustom, `Waktu luang` dengan Naikkan jadwal/Kembalikan, Pengaturan lima grup accordion, dan bar Kalender terpadu dengan titik serta mode Agenda ([scheduler](SCHEDULER_SPEC.md#waktu-luang-dan-naikkan-jadwal-v201), [kontrak](DATA_AND_API_CONTRACT.md#preferensi-lokal-v200), [UI](UI_NEUMORPHIC_SPEC.md#perbaikan-ux-v201)). Room, backend, dan `tazer-db` tidak berubah.
2. JVM menguji klasifikasi Jeda/Waktu luang, Naikkan jadwal dan Kembalikan (rutinitas, tugas Geser, blok keras tetap), pilihan dropdown dan kategori kustom, serta grid dan urutan Agenda kalender. Instrumented di HP `f27c063e` menguji persistensi nilai kustom dan kenaikan, alur `+` Hari Ini, Kalender tanpa FAB, grup Pengaturan, dan regresi UI; paket `.debug` dan `.debug.test` dihapus setelahnya.
3. Build APK signed 2.0.1 kode 18 dengan keystore yang sama, `apksigner verify`, lint debug/release 0 error, dan secret scan. Uji upgrade in-place 2.0.0 → 2.0.1 hanya dengan `install -r`, ambil screenshot komposit Light dan Dark untuk kelima perbaikan, lalu publikasikan rilis.

## Gate rilis 2.0.2

1. Terapkan perbaikan dari mockup yang disetujui owner: `↑ Naikkan jadwal?` konsisten di setiap Waktu luang (termasuk sebelum Jadwal Tetap/Acara), alur dua langkah half-sheet `Naikkan Jadwal` → `Ingin menaikkan jadwal?` dengan `✓ Muat`/`⚠ Lebih +X mnt`, `Perlu Diperhatikan`, serta `Tidak`/`Ya`, dan pengingat berkala yang tetap berbunyi melewati jam mulai sampai Mulai Sesi, ditambah opsi `Never` ([scheduler](SCHEDULER_SPEC.md#naikkan-jadwal-dua-langkah-v202), [kontrak](DATA_AND_API_CONTRACT.md#pengingat-v200)). Room, backend, dan `tazer-db` tidak berubah.
2. JVM menguji slot dan kandidat sebelum Jadwal Tetap/Acara, Muat/Lebih, penempatan dengan overflow dan Kembalikan, Never, pengulangan melewati `start`, batas pengaman, dan penghentian oleh Mulai Sesi/Selesai. Instrumented di HP `f27c063e` menguji persistensi Never dan `startedRoutines`, aksi Mulai Sesi, dan regresi UI; paket `.debug` dan `.debug.test` dihapus setelahnya.
3. Build APK signed 2.0.2 kode 19 dengan keystore yang sama, `apksigner verify`, lint debug/release 0 error, dan secret scan. Uji upgrade in-place 2.0.1 → 2.0.2 hanya dengan `install -r`, ambil screenshot komposit Light dan Dark, lalu publikasikan rilis.

## Gate rilis 2.0.3

1. `↑ Naikkan jadwal?` tetap tampil selama sekarang di dalam Waktu luang hari ini dan hilang tepat saat sekarang mencapai akhir celah; kartu berjalan menampilkan `Sisa X mnt`, dan kenaikan di tengah celah dimulai dari sekarang ([scheduler](SCHEDULER_SPEC.md#waktu-luang-yang-sedang-berlangsung-v203)). Room, backend, dan `tazer-db` tidak berubah.
2. JVM menguji sebelum celah, di tengah celah sebelum dan sesudah jeda, sisa tipis dengan peringatan overflow, tepat/lewat akhir celah, serta tanggal mendatang dan lampau. Instrumented di HP `f27c063e` menguji celah berjalan (tombol, `Sisa`, Ya, Kembalikan) dan celah yang sudah lewat (tanpa tombol); paket `.debug` dan `.debug.test` dihapus setelahnya.
3. Build APK signed 2.0.3 kode 20 dengan keystore yang sama, `apksigner verify`, lint debug/release 0 error, dan secret scan. Uji upgrade in-place 2.0.2 → 2.0.3 hanya dengan `install -r`, ambil screenshot komposit Light dan Dark, lalu publikasikan rilis.

## Gate rilis iOS 2.0.3

1. `ios/` mengikuti paritas Android 2.0.3 ([arsitektur](IOS_ARCHITECTURE.md)); Android, backend, dan `tazer-db` tidak berubah.
2. CI macOS hijau: XCTest, XCUITest Light/Dark, komposit visual, build arm64, IPA terverifikasi bebas entitlement berbayar, secret scan.
3. IPA dirilis sebagai pre-release `ios-v2.0.3` agar `releases/latest` Android tetap utuh. Belum diuji di iPhone fisik.

## Gate rilis 2.1.0 (Android `versionCode = 21` dan iOS `ios-v2.1.0`)

1. Empat fitur dengan paritas Android dan iOS: Lagi Sibuk + Kembalikan, langganan Google Calendar iCal gratis, Preset Hari, Refleksi Mingguan dengan Saran Kalibrasi.
2. Bukti: tes backend, JVM Android (termasuk `BusyShiftTest`, `DayModeTest`, `WeeklyReviewTest`, `CalendarFeedUrlTest`), XCTest `V210Tests`, XCUITest Light dan Dark, lint, secret scan git/APK/IPA, upgrade in-place `v2.0.3 → v2.1.0` di HP uji lewat `adb install -r`.
3. Android dirilis sebagai `v2.1.0` (`releases/latest`); iOS sebagai pre-release `ios-v2.1.0` agar `releases/latest` Android tetap utuh. `altstore-source.json` terbarui otomatis ke `2.1.0`.

## Gate rilis 2.1.1 (Android `versionCode = 22` dan iOS `ios-v2.1.1`)

1. Polish UX dengan paritas Android dan iOS, tanpa perubahan Room, backend, atau `tazer-db`: (a) **Atur Hari**, satu pintu untuk Mode dan Lagi Sibuk lewat split pill `[Atur Ulang | ⌄]`, caption Mode di subtitle, sheet `Atur Hari` (`+15/+30/+60/Sisa hari` dan daftar Mode), status rail `Kembalikan` hanya saat ada geseran, dan titik indikator di `⌄`; strip chip v2.1.0 dihapus dan FAB `+` tidak berubah. Tombol Lagi Sibuk di layar Focus Timer Android membuka sheet yang sama. (b) **Refleksi Mingguan pindah ke Statistik** sebagai kartu pertama, mengikuti minggu terpilih (`weeksAgo`), dengan Jam Produktif Terbaik dan Akurasi & Kalibrasi Estimasi di halaman yang sama; Terapkan kalibrasi hanya untuk minggu berjalan. Chip Hari Ini, tombol Pengaturan, dan `WeeklyReviewSheet` dihapus ([UI](UI_NEUMORPHIC_SPEC.md)).
2. Bukti: tes backend, JVM Android (`V210Test` dengan tes jendela minggu historis), XCTest `V210Tests`, XCUITest Light dan Dark, lint debug/release 0 error, secret scan git/APK/IPA, instrumented `ReleaseUiTest` di HP `f27c063e` (paket `.debug` dan `.debug.test` dihapus setelahnya), dan upgrade in-place `v2.1.0 → v2.1.1` lewat `adb install -r`.
3. Android dirilis sebagai `v2.1.1` (`releases/latest`); iOS sebagai pre-release `ios-v2.1.1`. `altstore-source.json` terbarui otomatis ke `2.1.1`.

## Gate rilis 2.2.0 (Android `versionCode = 23` dan iOS `ios-v2.2.0`)

1. Sistem animasi profil A "Tactile Neumorphic Spring" dengan paritas Android dan iOS, tanpa perubahan Room, backend, scheduler, atau `tazer-db`: tekan taktil + haptic, timeline/rail/date strip/sheet 2 langkah, centang dan Focus Timer, pil tab dan Statistik, Reduced Motion, dan saklar Haptic ([UI](UI_NEUMORPHIC_SPEC.md#motion-v220--profil-a-tactile-neumorphic-spring)). W0 fondasi (`Motion.kt`/`Motion.swift`), W1 Hari Ini, W2 Tugas dan Fokus, W3 Navigasi dan Statistik, W4 verifikasi dan rilis.
2. Bukti: tes backend, JVM Android (`MotionTest`), XCTest `MotionTests`, XCUITest Light, Dark, dan Reduce Motion, lint debug/release 0 error, secret scan git/APK/IPA, instrumented `ReleaseUiTest` di HP `f27c063e` (paket `.debug` dan `.debug.test` dihapus setelahnya), `dumpsys gfxinfo` janky frames < 5%, uji Reduced Motion (`animator_duration_scale` 0 lalu dipulihkan ke 1.0), dan upgrade in-place `v2.1.1 → v2.2.0` lewat `adb install -r`.
3. Android dirilis sebagai `v2.2.0` (`releases/latest`); iOS sebagai pre-release `ios-v2.2.0`. `altstore-source.json` terbarui otomatis ke `2.2.0`.

## Gate rilis 2.2.3 (Android `versionCode = 26` dan iOS `ios-v2.2.3` build 27)

1. Label bulan/tahun strip tanggal mengikuti tanggal di tengah strip secara live tanpa mengubah hari aktif, dengan paritas Android dan iOS. Room, backend, scheduler, dan `tazer-db` tidak berubah ([UI](UI_NEUMORPHIC_SPEC.md#motion-v220--profil-a-tactile-neumorphic-spring)).
2. Bukti audit UX: JVM `DateStripTest`, XCTest `DateStripMonthTests`, XCUITest `testDateStripMonthLabelFollowsScrollLight/Dark`, serta instrumented `dateStripMonthLabelFollowsScrollAcrossMonthsWithoutSelecting` dan `dateStripScrollNeverSelectsADayButTapDoes` di HP `f27c063e`. Screenshot Light dan Dark dilihat langsung.
3. Tes backend, JVM Android, lint debug/release 0 error, secret scan git/APK/IPA, dan upgrade in-place `v2.2.2 → v2.2.3` lewat `adb install -r`. Android dirilis sebagai `v2.2.3` (`releases/latest`); iOS sebagai pre-release `ios-v2.2.3`. `altstore-source.json` terbarui otomatis ke `2.2.3`.

## Template handoff

1. **Wave [N] — Langkah [X] dari [Y] (~[Z] menit).** [Aksi atau hasil inti, model dan effort aktual.]
2. **Selesai.** [File atau simbol yang berubah dan hasil nyata.]
3. **Verifikasi.** [Perintah graph, build atau tes, serta hasil.]
4. **Terbuka.** [Kendala atau keputusan tertunda.]
5. **Aksi berikutnya.** [Satu tindakan dan satu pemilik.]
