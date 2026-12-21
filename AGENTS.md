# Tazer (Task Organizer)

## Aturan global

1. Gunakan [kontrak data dan API](docs/DATA_AND_API_CONTRACT.md) untuk skema, status, dan protokol. Gunakan [spesifikasi scheduler](docs/SCHEDULER_SPEC.md) untuk alokasi dan transisi. Gunakan [rencana eksekusi](docs/WAVE_PLAN.md) untuk kepemilikan dan urutan kerja. `docs/` adalah Single Source of Truth. Ubah kontrak bersama pemilik terkait sebelum mengubah perilaku lintas batas.
2. Terapkan `graphify`, `ponytail`, dan `i-have-adhd` di awal setiap penugasan. Skill wajib keempat, `impeccable`, berlaku untuk desain, redesign, hierarki, tipografi, warna, dan polish UI Android Compose. Baca `C:/Users/HP/.gemini/config/skills/impeccable/SKILL.md` sebelum mengerjakan UI dan verifikasi hasil render pada perangkat atau emulator. Ikuti perintah dan format handoff di bawah.
3. Jaga batas modul. Android mengelola tugas, jadwal, dan timer lokal per UID. Backend mengelola verifikasi identitas, tier dan kuota Supabase, dan proxy AI. Android memakai Kotlin, Jetpack Compose Material 3, ViewModel, dan Room dalam satu Gradle module `:app`.
4. Jaga biaya Rp 0 hingga rilis. Pakai layanan free tier tanpa kartu kredit dan distribusikan APK sideload. Simpan kunci server Gemini/Groq dan secret Supabase hanya di server. Backend memverifikasi sesi Supabase serta tier dan kuota sebelum AI. Kunci BYOK milik user dienkripsi di perangkat dan dipakai langsung ke provider.
5. Tutup tugas setelah pemeriksaan yang relevan lulus dan hasilnya tercatat. Seluruh peran inti memakai `claude-opus-5-5` `high`. Naikkan ke `xhigh` hanya setelah dua percobaan `high` yang tercatat gagal pada bug atau tes yang sama. Rilis Android/iOS wajib melewati [gate interaksi UX](#gate-wajib-pre-release-ux-interaction--edge-case-audit). Ikuti dispatch dan bukti yang diminta di [rencana eksekusi](docs/WAVE_PLAN.md).

## Tim Orkestra Claude 5.5

Sejak 26 November 2026 seluruh peran dikerjakan Tim Orkestra Claude. Atas instruksi owner pada 21 Desember 2026, seluruh peran inti memakai `claude-opus-5-5` `high`. Orchestrator mencatat model dan effort aktual pada setiap dispatch dan handoff.

| Peran | Model dan effort |
| --- | --- |
| Orchestrator (Tech Lead / PM) | `claude-opus-5-5` high |
| System & Algorithm Architect | `claude-opus-5-5` high |
| Backend & AI Integration Dev | `claude-opus-5-5` high |
| Android Core & Scheduler Dev | `claude-opus-5-5` high |
| Android UI/UX (Compose) dan iOS (SwiftUI) Dev | `claude-opus-5-5` high |
| QA & Security Reviewer | `claude-opus-5-5` high |
| Visual & UX Reference Analyst | `claude-opus-5-5` high |
| Eskalasi | `claude-opus-5-5` xhigh; pemicu sesuai aturan 5 |

Visual & UX Reference Analyst menganalisis foto, screenshot, atau video referensi UI dan alur kerja dari owner. Analyst menyimpan aset dengan nama deskriptif di `docs/references/`, memeriksa ukuran, lisensi, dan watermark sebelum aset ikut Git, lalu menyusun spesifikasi token visual: palet Light/Dark, shadow dan elevasi, tipografi, hierarki, kontras WCAG, serta pemetaan komponen. Saran konkret diteruskan kepada Android UI/UX Dev, Android Core Dev, dan System Architect sesuai `impeccable` dan `ponytail`. Kode UI baru diubah setelah owner menyetujui mockup.

AI di dalam aplikasi tetap memakai Gemini Free Tier melalui Cloudflare Workers dan Supabase Free. Model Claude hanya dipakai untuk pengembangan.

## Batas modul dan struktur target

```text
Tazer/
├── AGENTS.md
├── docs/
│   ├── DATA_AND_API_CONTRACT.md
│   ├── SCHEDULER_SPEC.md
│   ├── WAVE_PLAN.md
│   ├── UI_NEUMORPHIC_SPEC.md
│   └── references/   # aset referensi UI dan spesifikasi token visual
├── graphify-out/
│   ├── graph.json
│   └── GRAPH_REPORT.md
├── android/
│   └── app/src/
│       ├── main/java/<namespace>/
│       │   ├── ui/       # Compose, ViewModel, UiState
│       │   ├── domain/   # ranking, scheduler, analyzer offline, transisi murni
│       │   ├── data/     # Room, repository, Supabase Auth, HTTP
│       │   └── timer/    # foreground service, alarm, receiver, notifikasi
│       ├── test/
│       └── androidTest/
└── backend/
    ├── src/              # HTTP, auth, entitlement, analyze
    └── test/
```

1. Arah dependensi Android `ui → data/domain`, `timer → data/domain`, `data → domain`. Domain murni Kotlin dan menerima waktu sebagai parameter. Repository menjadi jalur bersama UI, service, dan receiver untuk mutasi Room.
2. Pakai Node.js + TypeScript dan Supabase Free (Auth + PostgreSQL). Simpan tier dan kuota pada database cloud. Room melayani UI dan mutasi offline, lalu mereplikasi data akun sesuai kontrak sinkronisasi. Namespace dan package ID Android adalah `com.tazer.taskorganizer`. Distribusikan signed APK lewat sideload/GitHub Releases gratis.
3. Terapkan `ponytail`. Gunakan helper yang ada, lalu API platform atau pustaka yang sudah dipakai. Tambah dependensi atau abstraksi saat ada kebutuhan konkret. Jaga validasi batas kepercayaan, aksesibilitas, migrasi, dan penanganan kegagalan.

## Workflow `graphify`

1. Mulai dari root. Jalankan `graphify query`, `graphify path`, atau `graphify explain` dengan entitas dan batas yang relevan sebelum membuka atau mengedit file lintas modul. Gunakan hasilnya untuk memilih kontrak dan caller yang diperiksa. Simpan perintah dan temuan di handoff.
2. Indeks `docs/`, `android/`, dan `backend/` sebagai graph persisten di `graphify-out/`. Boleh sertakan `AGENTS.md` sebagai peta modul. Kecualikan secret, kredensial, data pengguna, dependensi vendor, build output, dan graph yang dihasilkan.
3. Jalankan `/graphify . --update` setiap selesai perubahan struktur atau kontrak. Untuk CLI yang memakai subperintah, jalankan `graphify update .` untuk AST dan selesaikan ekstraksi semantik Markdown jika `graphify check-update .` melaporkan pekerjaan tertunda. Jalankan query ulang untuk memeriksa simbol atau hubungan yang berubah.
4. Saat bootstrap tanpa graph, rekam hasil query awal, buat graph dari corpus pertama, lalu gunakan graph untuk pekerjaan berikutnya. Di kerja paralel, Orchestrator menerbitkan graph gabungan setelah menerima perubahan dari pemilik sumber.

## Pemeriksaan sebelum handoff

1. Catat perintah dan hasil build, lint, dan tes yang berlaku untuk area perubahan. Core wajib menguji prioritas, cap, redistribusi, jeda, batas deadline, konflik fixed, dan replan deterministik. Perubahan data wajib menguji transaksi Room dan migrasi bila skema berubah.
2. UI wajib memeriksa jalur dua tab, edit estimasi, reopen, hapus arsip, dialog keputusan timer, serta label dan fokus aksesibilitas. Timer wajib menguji alarm/aksi duplikat, process death, reboot, Doze, serta izin exact alarm dan notifikasi diizinkan maupun ditolak.
3. Backend wajib menguji token salah/kedaluwarsa/tercabut, tier FREE/PRO/BYOK, kuota habis dan persaingan request, serta parsing output AI dengan mock. Pastikan cabang tanpa otorisasi menghasilkan nol panggilan AI. Gate rilis mencakup inspeksi APK dan secret scan.
4. Catat pemeriksaan yang belum dapat dijalankan beserta penyebabnya. Gate terkait tetap terbuka sampai ada bukti pada lingkungan yang sesuai.

## Gate wajib: Pre-Release UX Interaction & Edge-Case Audit

Berlaku untuk setiap rilis Android dan iOS. Tulis bukti tiap butir di handoff (nama tes, perangkat, screenshot). Butir tanpa bukti berarti gate masih terbuka. Latar belakang: v2.2.0 sampai v2.2.2 berturut-turut merilis bug strip tanggal karena perubahan satu gestur tidak diikuti audit elemen lain yang bergantung padanya.

1. **State turunan.** Saat sebuah gestur atau sumber state berubah, cari semua pembaca state itu (`graphify query` dan pencarian kode), lalu periksa satu per satu: label bulan/tahun, judul dan subtitle, indikator aktif, tombol reset/`Hari Ini`, isi dan sorotan picker, serta label aksesibilitas. Tulis daftar elemen dan hasilnya.
2. **Batas dan transisi nyata.** Uji Des → Jan, Jan → Des, serta geser jauh +30 dan -30 hari. Scroll tidak pernah memicu pilihan, dan tap selalu memilih tepat item yang diketuk. Uji juga tap `Hari Ini` ketika hari aktif sudah hari ini tetapi strip digeser jauh. Tidak boleh ada animasi ganti halaman penuh yang tidak diminta.
3. **Gestur sistem.** Komponen yang digeser horizontal tidak boleh memicu Back saat disentuh di dalam batasnya (OPPO `f27c063e`: lebar tepi 60 px). Swipe pada tes memakai 20%–80% lebar komponen.
4. **Render nyata.** Lihat screenshot kedua platform di Light dan Dark, termasuk komposit CI iOS, sebelum menyetujui rilis. Pastikan elemen aktif terbaca dan teks terpanjang (`September 2027`) tidak terpotong.
5. **Paritas Android ↔ iOS.** Perubahan interaksi berperilaku sama di kedua platform, atau perbedaannya dicatat. API iOS harus tersedia sejak iOS 16.0.
6. **Tes regresi.** Setiap bug interaksi mendapat tes yang gagal pada kode lama. Untuk UI, tesnya berupa instrumented test di HP dan XCUITest di CI, bukan hanya unit test helper.
7. **Aturan rilis ketat.** Dilarang menerbitkan rilis GitHub (Android maupun iOS, termasuk tag `ios-v*`) selama gate HP fisik `f27c063e` belum lulus atau ada tes regresi yang gagal, kecuali owner menyetujuinya secara eksplisit. Catat persetujuan itu di handoff.

## Perangkat uji

1. Perangkat uji default adalah HP fisik owner (saat ini `f27c063e` / `CPH2375`) lewat ADB. Selama HP itu terhubung, emulator QEMU tidak dinyalakan sama sekali agar RAM laptop tetap lega. Emulator hanya dipakai bila HP tidak tersedia, dan langsung dimatikan dengan `adb -s emulator-5554 emu kill` setelah selesai.
2. Saat lebih dari satu perangkat terhubung, setiap perintah `adb` wajib memakai `-s <serial>`, dan Gradle memakai `ANDROID_SERIAL=<serial>`. Dengan begitu `connectedDebugAndroidTest` tidak pernah berjalan di perangkat yang salah.
3. Di HP fisik owner, `adb reboot`, `adb uninstall com.tazer.taskorganizer`, `adb shell pm clear com.tazer.taskorganizer`, serta perubahan setelan sistem (DND, jam, zona) tanpa pemulihan **dilarang**. APK release hanya boleh dipasang dengan `adb -s <serial> install -r` (upgrade in-place), dan verifikasi visual memakai `adb -s <serial> exec-out screencap -p`.
4. Build debug memakai `applicationIdSuffix = ".debug"` (`com.tazer.taskorganizer.debug`, label "Tazer Debug"), authority FileProvider `${applicationId}.scan`, dan skema deep link `tazer-debug://`. Dengan begitu `connectedDebugAndroidTest` di HP fisik terisolasi dari aplikasi harian owner. Setelah tes, hapus hanya `com.tazer.taskorganizer.debug` dan `com.tazer.taskorganizer.debug.test`.
5. Sentuhan `adb shell input` hanya boleh dikirim setelah `dumpsys activity activities` memastikan `com.tazer.taskorganizer.debug` berada di depan. Tekan HOME sebelum membuka aplikasi debug, supaya Back tidak memunculkan aplikasi harian owner.
6. Tes yang butuh reboot nyata tidak dijalankan di HP pribadi. Logika boot dan pemulihan diuji lewat tes unit/instrumented tanpa reboot, dan keterbatasan ini dicatat di handoff.

## Handoff `i-have-adhd`

1. **Wave N — Langkah X dari Y (~Z menit).** Nyatakan aksi atau hasil inti pada baris pertama.
2. **Selesai.** Beri lokasi perubahan dan hasil yang dapat diperiksa.
3. **Verifikasi.** Tulis perintah graph/test dan hasilnya.
4. **Terbuka.** Sebutkan keputusan dan kendala yang masih perlu ditangani.
5. **Aksi berikutnya.** Beri satu tindakan yang bisa langsung dimulai, beserta pemiliknya.
