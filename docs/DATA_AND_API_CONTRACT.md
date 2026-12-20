# Kontrak data dan API

Kontrak API v1 dan skema Room v5. Perilaku perencanaan dan timer mengikuti [spesifikasi scheduler](SCHEDULER_SPEC.md).

## Room

Gunakan ID UUID string untuk tugas, blok tetap, dan sesi, serta Supabase Auth UID string untuk `ownerUid`. Waktu absolut memakai epoch milidetik `Long` di Room dan RFC 3339 UTC pada HTTP. Durasi kerja tersimpan dalam menit `Int`, durasi aktual dalam milidetik `Long`, dan jam rutin dalam menit lokal sejak tengah malam. Semua kueri, mutasi, dan callback Android dibatasi ke UID pemilik. `?` berarti nullable.

| Entity | Kolom |
| --- | --- |
| `UserProfile` | `ownerUid` (PK), `zoneId` (IANA), `activeStartMinute`, `activeEndMinute`, `busyUntilAt?` |
| `Task` | `id` (PK), `ownerUid` (FK), `title`, `course`, `description`, `deadlineAt`, `difficultyScore`, `initialEstimatedMinutes`, `remainingMinutes`, `analysisSource`, `status`, `createdAt`, `completedAt?`, `analyzerBaselineMinutes?` |
| `Subtask` | `id` (PK), `ownerUid`, `taskId` (FK komposit), `title`, `completed`, `position` |
| `FixedSchedule` | `id` (PK), `ownerUid` (FK), `label`, `kind`, `dayOfWeek` (ISO 1–7), `startMinute`, `endMinute` |
| `WorkSession` | `id` (PK), `taskId` dan `ownerUid` (FK komposit), `state`, `plannedStartAt`, `plannedEndAt`, `plannedMinutes`, `startedAt?`, `endedAt?`, `actualWorkMs?`, `timerBootId?`, `activeSinceElapsedMs?`, `cutoffElapsedMs?`, `lastObservedWorkMs?`, `revision`, `pausedRemainingMs?`, `pausedFromState?`, `workBeforeSegmentMs?`, `continuousWorkBeforeSegmentMs?`, `lastObservedAt?` |
| `CalendarEvent` | `id` (PK), `ownerUid` (FK), `title`, `startEpochDay`, `endEpochDay`, `startMinute?`, `description`, `endMinute?`, `colorIndex?` |
| `Routine` (v6) | `id` (PK), `ownerUid` (FK), `title`, `category`, `durationMinutes` (5–720), `daysMask` (bit ISO hari−1, 1–127), `dayPart` (`MORNING \| AFTERNOON \| EVENING \| NIGHT`), `fixedStartMinute?` (0–1439), `priority` (1 Rendah, 2 Sedang, 3 Tinggi), `active`, `createdAt` |

Migrasi Room v1 ke v2 menambah tabel `CalendarEvent` dan indeks `(ownerUid,startEpochDay)`. Kedua tanggal sipil inklusif memakai `LocalDate.toEpochDay()`. `startMinute` null berarti seharian, atau menit lokal 0–1439 pada tanggal mulai. CalendarEvent disimpan per UID dan tampil bersama sesi, jadwal tetap, serta deadline tugas di kalender. Kapasitas scheduler tetap mengikuti blok tetap dan profil kerja.

Migrasi Room v2 ke v3 menambah lima kolom nullable pada `WorkSession`. Saat `PAUSED`, `pausedRemainingMs` menyimpan sisa waktu bertanda dan `pausedFromState` menyimpan status asal. `workBeforeSegmentMs` dan `continuousWorkBeforeSegmentMs` membawa kerja kumulatif dan kontinu ke segmen berikutnya. `lastObservedAt` menyimpan waktu dinding checkpoint.

Migrasi v4 ke v5 menambah `CalendarEvent.endMinute` (1–1440, jam selesai pada `endEpochDay`, wajib setelah `startMinute` untuk acara satu hari) dan `colorIndex` (slot palet 0–9) yang nullable, lalu membangun ulang trigger sinkronisasi acara agar perubahan warna saja tetap tersinkron. Payload Cloud Sync menambah kedua field opsional. Klien lama mengabaikannya, dan klien 1.8.0 membaca baris tanpa kedua field sebagai null.

Migrasi v5 ke v6 (2.0.0) hanya menambah tabel `Routine` dengan FK `UserProfile` cascade dan indeks `ownerUid`. Baris lama tidak disentuh, sehingga upgrade in-place dari 1.9.1 mempertahankan tugas, acara, jadwal tetap, sesi, dan jurnal sinkronisasi. Routine bersifat lokal perangkat: tidak ada trigger `SyncEntry` untuknya dan kontrak `tazer-db` tidak berubah. Rutinitas berpindah perangkat lewat backup JSON. Kolom `Task.course` tetap bernama sama tetapi tampil sebagai **Kategori**.

Migrasi v3 ke v4 mempertahankan baris lama, menambah baseline analyzer nullable dan FK `Subtask(taskId,ownerUid)` dengan cascade dan indeks. Checklist mendukung 40 langkah per tugas, masing-masing 1–120 karakter setelah trim. Tugas baru dan perubahan checklist pada formulir disimpan dalam satu transaksi. Perubahan dari sesi fokus dipertahankan jika formulir lama belum mengedit checklist.

1. `Task.status` tersimpan sebagai `PENDING | IN_PROGRESS | DONE`. `OVERDUE` adalah status tampilan untuk tugas terbuka saat `now >= deadlineAt`, termasuk tugas yang masih punya timer berjalan. `WorkSession.state` memakai `PENDING | RUNNING | OVERTIME | EXTENDED | PAUSED | DONE | CANCELLED`. `REOPENED` adalah aksi pada Task. `FixedSchedule.kind` memakai `ROUTINE | BREAK` dan `analysisSource` memakai `OFFLINE | AI`. `SubscriptionTier` memakai `FREE | PRO | BYOK`.
2. Rentang harian dan blok rutin memakai `[start,end)` dengan `0 <= start < end <= 1440`. Pecah input lintas tengah malam menjadi dua blok rutin, dan validasi profil v1 sebagai satu rentang aktif dalam satu hari. Konversi zona waktu mengikuti spesifikasi scheduler.
3. `difficultyScore` 1–5, `initialEstimatedMinutes` 1–10080. Estimasi awal adalah nilai yang dikonfirmasi user saat membuat tugas. Setelah dibuat, penyesuaian mengubah `remainingMinutes` dan mempertahankan baseline. `remainingMinutes` 0 hanya untuk `DONE`; keputusan `Belum Selesai` dan reopen menerima sisa yang diperkirakan user, 1–10080. Transisi selesai mengisi `completedAt`, membatalkan rencana mendatang untuk tugas itu, dan mencatat sesi aktual bila ada.
4. Indeks `Task(ownerUid,status,completedAt)` dan unique `Task(id,ownerUid)` untuk FK komposit; `FixedSchedule(ownerUid,dayOfWeek)` dan `WorkSession(ownerUid,state,plannedStartAt)`, serta indeks `WorkSession(taskId,ownerUid)` untuk FK. Hapus arsip hanya jika `DONE` dan cascade ke sesi. Pakai transaksi Room untuk perubahan tugas/sesi/profil terkait dan pemeriksaan maksimal satu sesi aktif per UID. `actualWorkMs` menyimpan durasi final untuk sesi `DONE` yang telah dimulai. `revision` berubah jika status atau batas waktu yang terkait callback berubah.
5. Tab **Belum Selesai** urut sesuai ranking, lalu tampilkan judul, matkul, difficulty, baseline, sisa, deadline, dan awal sesi `PENDING` berikutnya jika ada. Tab **Selesai** urut `completedAt DESC, id ASC`, tampilkan baseline, jumlah sesi `DONE` yang telah dimulai, dan total `actualWorkMs` termasuk riwayat sebelum reopen. Reopen mengosongkan `completedAt`, menerima estimasi sisa, mempertahankan histori, dan memicu replan. Untuk perbandingan, bulatkan total aktual setelah penjumlahan.


## Autentikasi dan endpoint HTTP

Supabase Free menyediakan Auth dan PostgreSQL. Android memakai email/password dengan verifikasi dan reset email, serta Google OAuth melalui Supabase untuk integrasi Wave 2. Backend memakai Supabase Auth `GET /auth/v1/user` dengan access token Bearer dan project publishable key. Ambil UID dari respons Supabase yang sah dan tolak akun tanpa email terverifikasi. Pada `401`, Android mencoba refresh satu kali. Room selalu difilter UID aktif. Sign-out menutup akses UID lama dan pada Wave 3 menghentikan timer serta alarm akun lama. Debug Wave 1 memakai akun demo lokal dan mode HTTP mock yang hanya bind loopback. Release memakai HTTPS dan konfigurasi Supabase nyata. [Supabase Auth](https://supabase.com/docs/guides/auth) · [Supabase Free](https://supabase.com/pricing)

| Endpoint | Request | Respons sukses |
| --- | --- | --- |
| `GET /auth/session` | Authorization: Bearer | `200 { "uid": "u1" }` |
| `GET /subscription` | Authorization: Bearer | `200 { "tier": "PRO", "monthlyLimit": 100, "remaining": 99, "resetsAt": "2026-12-01T00:00:00Z" }` |
| `POST /analyze-task` | Bearer dan JSON input | `200 { "difficultyScore": 4, "estimatedMinutes": 150 }` |
| `POST /extract-schedule-image` | Bearer dan JSON gambar | `200 { "schedules": [...], "warnings": [...] }`. Lihat [Impor jadwal tetap](#impor-jadwal-tetap). |
| `POST /extract-task-image` | Bearer dan JSON gambar | `200` hasil ekstraksi tugas dari foto atau screenshot. Lihat [Scan tugas dari gambar](#scan-tugas-dari-gambar). |
| `GET /health` | Tanpa autentikasi | `200` jika binding siap atau `503` jika belum lengkap. Respons hanya memuat `ready` dan boolean konfigurasi publik `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`, `GEMINI_MODEL`. Pemeriksaan ini membaca konfigurasi tanpa memanggil layanan eksternal. |

### Entitlement akun dan kuota bulanan

1. `FREE` menggunakan analisis offline. `PRO` memakai AI server dengan 100 permintaan per UID per bulan UTC. Migrasi mempertahankan penggunaan bulan berjalan. Android membaca batas aktual dari `GET /subscription`. Operator menetapkan PRO gratis melalui Supabase. `BYOK` memakai provider langsung dari Android dengan key milik user, tanpa konsumsi kuota server. Default untuk akun tanpa row adalah FREE. FREE/BYOK mendapat `monthlyLimit: 0` dan `remaining: 0`.
2. Simpan tier di `account_entitlements(user_id, tier)` dan penggunaan di `analysis_usage(user_id, month_start, used)`. Hanya role server memiliki akses. Server menentukan tier dan mengambil slot kuota lewat RPC PostgreSQL transaksional. Konsumsi satu slot per permintaan valid yang diterima, termasuk jika provider kemudian gagal. Fallback Gemini ke Groq tidak mengurangi slot tambahan. Waktu reset adalah awal bulan UTC berikutnya.
3. Backend memverifikasi sesi dan entitlement untuk setiap analisis sebelum provider dipanggil. Jika verifikasi Auth atau database tidak tersedia, kembalikan `503`. Jika tier bukan PRO, kembalikan `403`. Jika kuota PRO habis, kembalikan `429`. Mock lokal meniru tier dan kuota dengan penyimpanan in-memory.
4. Kunci project khusus server berada di env/secret store. Aplikasi memuat konfigurasi publik Supabase saja. Untuk BYOK Wave 2, simpan ciphertext AES-GCM dengan kunci dari Android Keystore per akun dan eksklusi backup. Kirim key hanya melalui HTTPS langsung ke provider yang dipilih user. User dapat menghapusnya. Jelaskan penggunaan konten oleh free tier sebelum pengiriman.
5. Server Node.js + TypeScript memakai Web Fetch API untuk handler. Bootstrap mendukung Node lokal. Cloudflare Workers Free menjadi target adapter deploy, setelah pengujian staging. Supabase, Cloudflare, Google AI Studio, dan Groq dipakai dengan kuota gratis dan tanpa aktivasi billing atau kartu kredit.

### Sinkronisasi cloud

1. Room adalah sumber pembacaan UI. Trigger SQLite mencatat perubahan dan tombstone per UID riil dalam transaksi yang sama dengan mutasi. Migrasi mengantrekan data lama untuk sinkronisasi awal. Profil default tanpa riwayat menunggu pull pertama agar profil cloud lebih dahulu diadopsi. Demo dan akun mock tetap lokal.
2. Supabase Auth memberi JWT untuk `POST /rest/v1/rpc/tazer_sync_push` dengan array `p_rows`. Setiap item memiliki `kind`, `row_id`, `version`, `writer`, dan `payload`. `POST /rest/v1/rpc/tazer_sync_pull` menerima `{"p_after":0,"p_limit":24}`. Push mengembalikan jumlah perubahan yang menang. Pull mengembalikan baris dalam urutan `change_id`, termasuk `deleted_at` untuk tombstone dan `payload:null`. ID UUID dan isi payload mengikuti field Room tanpa ID atau UID di dalam payload. Enam jenis memakai `profile`, `tasks`, `subtasks`, `fixed_schedules`, `calendar_events`, `work_sessions`.
3. Baris menang berdasarkan pasangan tertinggi `(version, writer)`. Versi lokal naik dari revisi yang sudah diketahui dan writer UUID persisten per database memecahkan seri. Server menyusun feed per akun dalam transaksi dan menolak permintaan tanpa UID. RLS tiap tabel membatasi `auth.uid() = user_id`; authenticated membaca baris sendiri dan menulis lewat RPC. Role anon tidak memperoleh akses.
4. Urutan sync meliputi pull, kirim batch antrean, lalu pull hasil terbaru. Retry idempoten. ACK hanya menghapus status dirty untuk pasangan versi/writer yang dikirim. Impor dan cursor disimpan atomik. Anggota aplikasi dapat memicu sinkronisasi di Pengaturan, dan antrean dicoba lagi setelah koneksi tervalidasi kembali atau saat aplikasi dibuka lagi. Akun tidak perlu tier PRO untuk sinkronisasi.
5. `PENDING`, `DONE`, dan `CANCELLED` mereplikasi rencana dan riwayat durasi aktual. Timer aktif/dijeda, revisi notifikasi, dan checkpoint monotonic dikelola perangkat yang memulainya. Perubahan cloud yang akan menimpa sesi itu atau tugasnya diambil setelah sesi ditutup. Profil, tugas, dan blok rutin yang diimpor memicu perencanaan ulang di perangkat.

### Impor iCalendar

1. Halaman **Jadwal Tetap** membuka dokumen melalui Android Storage Access Framework. Parsing dan pratinjau memakai file lokal. Simpan setelah konfirmasi per akun.
2. Baca `VEVENT` beserta UID, judul, awal, akhir, lokasi dan deskripsi. Buka lipatan baris dan dekode escape teks iCalendar. Normalisasi waktu UTC atau `TZID` ke zona profil. Tanggal akhir all-day iCalendar eksklusif dan dikonversi ke tanggal akhir inklusif Room. Jam satu kali mengikuti tanggal sipil profil.
3. Pola mingguan tak berbatas yang dapat direpresentasikan oleh hari dan menit dalam satu pekan masuk Jadwal Tetap dan berlaku setelah diimpor. Pola dengan `COUNT` atau `UNTIL` diperluas menjadi acara Kalender jika masih dalam batas 512 kemunculan. Kalender menyimpan lokasi dan deskripsi di catatan acara. Jadwal Tetap menyimpan judul dan panjang blok. Pratinjau memisahkan kedua tujuan dan memperlihatkan acara yang dilewati, termasuk aturan pengecualian dan zona yang memerlukan definisi khusus atau punya offset relatif berubah.
4. Identitas impor diturunkan dari pemilik, UID dan kemunculan. Impor ulang melewati baris yang sudah ada dan mempertahankan edit lokal. Komit melalui tabel Room yang sama agar jurnal Cloud Sync meneruskan perubahan sesuai RLS.

### Pencarian dan warna kategori

Sejak 2.0.0 label "Mata kuliah" menjadi **Kategori** universal (Kuliah, Kerja, Olahraga, Pribadi, Keluarga, dan kategori buatan user). Data `Task.course` lama otomatis terbaca sebagai kategori, sehingga filter, warna, dan statistik tetap utuh. Aturan di bawah tetap berlaku dengan kata "mata kuliah" dibaca sebagai kategori.

1. Tab **Belum Selesai** dan **Selesai** memakai satu kueri: teks dicocokkan per kata pada judul, mata kuliah, dan deskripsi tanpa membedakan huruf besar dan aksen, ditambah chip mata kuliah dan kesulitan 1–5. Chip mata kuliah hanya menampilkan mata kuliah yang masih cocok dengan teks dan kesulitan. **Reset filter** mengosongkan semuanya, dan empty state menjelaskan bahwa tidak ada tugas yang cocok.
2. Kunci mata kuliah adalah nama yang di-trim, spasi digabung, dan huruf kecil. Warna otomatis memakai FNV-1a UTF-8 dari kunci itu, lalu finalizer MurmurHash3 agar nama yang mirip tetap tersebar, modulo 10 slot palet. Hasilnya sama di setiap perangkat. Setiap slot punya varian Light (halaman putih) dan Dark (halaman hitam). Kontras label terhadap chip minimal 4,5:1, dan titik warna terhadap halaman minimal 3:1. Warna tampil di kartu tugas, Jadwal, Kalender (sesi memakai warna mata kuliah, deadline tetap merah dengan titik warna), dan Statistik. Sejak v1.9.0 kontras yang sama juga berlaku di kanvas neumorphic `#EDF2FB` dan `#141923` beserta permukaan kartunya ([spesifikasi UI](UI_NEUMORPHIC_SPEC.md)).
3. Pilihan warna manual disimpan per UID di SharedPreferences `course_colors` dan ikut backup JSON. Pilihan ini tidak ikut Cloud Sync karena butuh tabel Supabase baru. Warna otomatis tetap konsisten antarperangkat.

### Ekspor .ics

Kalender dan Pengaturan menyimpan file melalui SAF `CreateDocument("text/calendar")` tanpa izin storage. File RFC 5545 memakai CRLF, folding 75 oktet yang tidak memotong UTF-8, escaping TEXT, `DTSTAMP`, dan UID stabil `session-…`, `fixed-…`, `event-…@tazer`. Sesi `PENDING` yang belum berakhir ditulis dalam UTC. Jadwal tetap ditulis sebagai `RRULE:FREQ=WEEKLY;BYDAY=…` dengan waktu lokal floating, dan acara kalender mempertahankan tanggal inklusif Room (`DTEND` all-day eksklusif). `X-WR-TIMEZONE` memuat zona profil. File bisa diimpor ke Google Calendar dan kembali ke Tazer.

### Backup JSON

1. Pengaturan menyediakan **Ekspor Backup JSON** (`CreateDocument`) dan **Impor Backup JSON** (`OpenDocument`). Format `{"format":"tazer-backup","schemaVersion":1,…}` memuat profil waktu, tugas, subtask, jadwal tetap, acara kalender, riwayat sesi `DONE`, `courseColors`, dan sejak 2.0.0 array opsional `routines` (backup lama tanpa array ini tetap valid). Baris tidak memuat `ownerUid`, dan format tidak punya tempat untuk token Supabase, kunci BYOK, atau checkpoint timer.
2. Impor membaca maksimal 8 MB, memvalidasi semua baris seperti formulir, menolak versi skema yang lebih baru, lalu menampilkan pratinjau jumlah item baru, duplikat, dan perubahan profil. Restore berjalan dalam satu transaksi Room untuk UID aktif tanpa menyentuh sesi login. ID asli dipertahankan agar Cloud Sync menggabungkan baris yang sama. Baris yang sudah dimiliki akun dilewati, dan ID milik akun lain di perangkat yang sama diganti ID turunan yang stabil. Item baru tercatat di jurnal Cloud Sync, lalu rencana dihitung ulang.

### Paket tugas kelompok

Tombol **Bagikan** pada kartu tugas membuka Android Share Sheet berisi ringkasan, tautan `tazer://import-task?d=…`, dan kode `TAZER-TASK-V1:…`. Payload berupa JSON base64url `{"v":1,"title","course","description","deadline"(RFC 3339 UTC),"difficulty","minutes","subtasks":[…]}` tanpa ID, UID, progres, atau token, dengan batas 24 KB dan 40 subtask. **Impor Paket Tugas** di Tambah tugas atau tautan `tazer://import-task` menampilkan pratinjau lengkap. Tugas dan semua subtask tersimpan dalam satu transaksi setelah user mengetuk **Simpan tugas**.

### Navigasi jadwal dan acara

1. Sejak v1.9.0, tombol `+` (squircle royal blue, label aksesibilitas "Tambah ke jadwal") ada di layar **Kalender** dan menggantikan tombol "Tambah acara" lama. Tombol ini membuka dua pilihan, yaitu **Tambah Acara** dan **Jadwal Tetap**, yang masing-masing membuka halaman khusus. Layar **Jadwal** tidak lagi punya tombol `+`. Pada v1.9.1, bottom bar berisi Jadwal, Tugas, Kalender, dan Statistik, sedangkan **Pengaturan** dibuka dari tombol gerigi di kanan atas. Jadwal tetap hanya dikelola di halaman Jadwal Tetap, tidak di Pengaturan. **Pengaturan fokus** hanya ada di Pengaturan.
2. Halaman **Acara** hanya memakai input manual: judul, tanggal mulai dan selesai (satu atau beberapa hari), jam mulai dan selesai lewat spinner atau seharian, warna penanda, catatan opsional, lalu daftar acara tersimpan dengan aksi edit dan hapus. Tombol tambah dan edit di Kalender membuka halaman yang sama. Warna penanda tampil di Kalender.

3. **v2.0.0.** Bottom bar berisi **Hari Ini**, Tugas, Kalender, Statistik (tidak ada tab kelima), dan Hari Ini menjadi layar pembuka. Tombol `+` menjadi FAB squircle warna aksen di kanan bawah tepat di atas bottom bar (di atas Floating Timer Deck saat timer aktif) dan berputar menjadi `×` saat menu terbuka. Di Hari Ini menu berisi **Jadwal Rutinitas** (halaman Tambah / Kelola Rutinitas) dan **Acara**. Di Tugas FAB langsung membuka Tambah Tugas. Di Kalender menu berisi **Tambah Acara** dan **Jadwal Tetap** (lima sumber). Statistik tanpa FAB. Daftar memberi padding bawah 120 dp agar item terakhir tidak tertutup FAB.

### Preferensi lokal (v2.0.0)

SharedPreferences `tazer_planner` menyimpan per UID: `buffer_<uid>` (jeda transisi 0–180 menit, default 10), `kind_<uid>` (profil cepat `STUDENT | WORKER | GENERAL`), `categories_<uid>` (JSON array kategori kustom, 1–60 karakter), dan `day_<uid>_<epochDay>` (JSON penyesuaian Atur Ulang: `urgent [start,end]`, `light`, `earliest`, `skipped`, `extra`, `done`, `routineNotBefore`, `taskNotBefore`, dan sejak v2.0.1 `raisedRoutines` {id: menit mulai} serta `raisedTasks` {id: notBefore lama} untuk Naikkan jadwal). Entri tanggal yang lebih tua dari kemarin dibuang saat menyimpan. Pilihan aksen tema ada di `display_preferences.accent` (`BLUE | ORANGE | RED | GREEN | PURPLE | TEAL`, default `BLUE`). Semua kunci yang hilang setelah upgrade jatuh ke default, sehingga 1.9.1 → 2.0.0 tidak butuh migrasi preferensi. Versi 2.0.1 juga tidak mengubah skema: kunci `raised*` yang hilang berarti tidak ada kenaikan.

**Dropdown + Kustom (v2.0.1).** Kategori kustom dari `+ Kustom (isi sendiri)... → Pakai` ditambahkan ke `categories_<uid>` (dipangkas, 1–60 karakter, unik tanpa memedulikan huruf besar). Durasi rutinitas kustom 5–720 menit dan estimasi tugas 1–10080 menit tetap tersimpan di entitasnya. Mulai ingatkan dan interval pengingat kustom 1–180 menit tersimpan di `reminder_lead` dan `reminder_interval`. Nilai lama di luar preset tampil sebagai `Kustom · N menit`, dan kategori lama yang tidak lagi disarankan tetap muncul di dropdown.

**Lanjut Tanpa Akun (Mode Lokal).** Login menawarkan workspace lokal ber-UID `tazer-local-guest` tanpa Supabase, Cloud Sync, atau AI server (`local_mode` di `tazer_planner`). Workspace dibuka lagi otomatis sampai user memilih **Masuk / Daftar akun**. Data lokal tetap di perangkat dan tidak dipindah ke akun.

### Pengingat (v2.0.0)

1. Pengaturan **Notifikasi & Pengingat** menyimpan di `tazer_planner`: `reminder_enabled`, `reminder_lead` (5/10/15/30 atau 1–180 menit sebelum mulai), `reminder_interval` (5/10/15/20/30/60 atau kustom 1–180), dan `reminder_sound`. Target pengingat adalah blok Jadwal Tetap, acara berjam, rutinitas yang belum selesai, dan sesi fokus `PENDING` dalam 24 jam ke depan.
2. Waktu bunyi untuk satu target adalah `start − lead`, lalu setiap `interval` selama masih sebelum `start`. Satu alarm `AlarmManager` (`setExactAndAllowWhileIdle`, atau `setAndAllowWhileIdle` bila izin exact alarm ditolak) dipasang untuk waktu bunyi berikutnya. Setiap pengiriman memposting semua target yang jatuh tempo sejak pengiriman terakhir lalu memasang alarm berikutnya. Aksi **Tutup pengingat** menghentikan pengulangan target itu; **Selesai** pada rutinitas juga menandainya selesai hari itu. Boot, perubahan jam/zona, izin exact alarm, pembukaan app, dan setiap replan memasang ulang alarm. Tanpa izin notifikasi tidak ada yang diposting dan Pengaturan menampilkan tombol izin.
3. **v2.0.2.** `reminder_interval = 0` berarti **Never** (sekali saja): hanya `start − lead`, tanpa pengulangan. Nilai 1–180 dari v2.0.1 tetap berlaku tanpa migrasi. Untuk interval > 0, waktu bunyi adalah `start − lead`, setiap `interval` sebelum `start`, tepat `start`, lalu `start + k·interval` selama `< repeatUntil`. Rutinitas dan sesi fokus `PENDING` memakai `repeatUntil = min(akhir blok + 120 menit, tengah malam setelah tanggal mulai)` sebagai batas pengaman. Jadwal Tetap dan Acara tidak bisa dimulai, jadi `repeatUntil = start`. Setelah `start`, teksnya `Sudah lewat N mnt dari jam mulai (HH:mm) · Ketuk Mulai Sesi untuk menghentikan pengingat`.
4. Notifikasi rutinitas dan tugas memiliki aksi **Mulai Sesi**. Untuk tugas, aksi ini membuka timer fokus sesi itu; untuk rutinitas, aksi ini membuka Hari Ini. MainActivity membawa `EXTRA_START_TARGET`, sehingga pengulangan dihentikan seketika: target masuk `reminder_dismissed`, notifikasi dibatalkan, dan rutinitas masuk `startedRoutines` (JSON `started`) per tanggal. Hal yang sama terjadi saat Mulai pada kartu rutinitas, saat sesi fokus dimulai, saat Selesai, dan saat Tutup. Geser mengubah `start` sehingga deret bunyi dihitung ulang. Sesi yang tidak lagi `PENDING`, serta rutinitas yang sudah selesai atau dimulai, keluar dari daftar target. Channel bunyi tetap satu per pilihan bunyi.
3. Enam bunyi memakai channel terpisah karena Android 8.0+ mengunci suara channel: `tazer_reminder_default` (nada notifikasi sistem), `tazer_reminder_chime`, `tazer_reminder_bell`, `tazer_reminder_pulse`, `tazer_reminder_marimba` (WAV sintetis di `res/raw`, dibuat oleh `android/scripts/generate_reminder_sounds.py` tanpa rekaman pihak ketiga), dan `tazer_reminder_silent` (tanpa suara, hanya getar). Semua memakai `AudioAttributes` `USAGE_NOTIFICATION` dan `IMPORTANCE_HIGH`. Tombol ▶ memutar contoh lewat `MediaPlayer` atau `RingtoneManager` dan melepas resource saat selesai atau layar ditutup.

### Google Calendar, Preset Hari, dan Lagi Sibuk (v2.1.0)

Tidak ada endpoint, tabel, atau kolom Supabase baru dan tidak ada rahasia server baru. Semua data berikut lokal per UID dan tidak masuk Cloud Sync, backup JSON, atau log.

- **Langganan iCal**: alamat rahasia Google Calendar (`https` atau `webcal`, tanpa kredensial di URL, maksimum 2048 karakter, unduhan maksimum 2 MiB) disimpan di SharedPreferences privat Android (dikecualikan dari backup) dan Keychain `ThisDeviceOnly` iOS. Hanya host yang boleh tampil di pesan. Sinkronisasi manual 1 ketukan, saat aplikasi dibuka, lalu tiap 30 menit selama terbuka. Pengurai `.ics` yang sama dengan impor file; id acara deterministik dari `owner + UID + kemunculan`, sehingga sinkron ulang melewati duplikat. Acara tampil sebagai lapisan Acara yang tidak bergeser.
- **Ekspor**: `Ekspor .ics` yang ada dipakai untuk impor manual di calendar.google.com.
- **Preferensi lokal baru**: `DayAdjustments.mode` (`WORKDAY`, `WEEKEND`, `DEADLINE`, `CUSTOM`), mode default, faktor kalibrasi, dan log rutinitas selesai per tanggal. Kunci yang hilang setelah upgrade jatuh ke nilai bawaan. `BusyUndo` hanya ada di memori sesi.

### Impor jadwal tetap

1. Tombol **Tambah Jadwal Tetap** membuka lima sumber. **Input Manual** menyimpan satu blok untuk setiap hari berulang yang dipilih. **Impor .ics** memakai parser iCalendar. **Impor .csv** memakai parser RFC 4180 lokal yang mendeteksi pemisah `,` atau `;`, termasuk kutipan, baris ganda, dan BOM. **Impor .xlsx** membaca `xl/sharedStrings.xml` dan lembar pertama (`sheet1.xml` atau nomor terkecil) dengan `java.util.zip` dan `XmlPullParser` bawaan Android, tanpa pustaka spreadsheet. **Foto / Screenshot Jadwal** memakai Gemini.
2. Header tabel dicocokkan tanpa membedakan huruf besar dan aksen. Nama: `Nama`, `Mata Kuliah`, `Matkul`, `Kegiatan`, `Course`. Hari: `Hari` atau `Day`, termasuk beberapa hari dalam satu sel (`Senin, Rabu`, `Sel dan Kam`). Jam: `Jam Mulai` dan `Jam Selesai`, atau satu kolom rentang `08:25-10:10` (`.`, `–`, dan `s/d` juga diterima). Pecahan hari Excel dibaca sebagai jam. Tanpa header, kolom ditebak dari isinya. Ruang, dosen, dan kolom lain diabaikan. Batasnya 500 baris dan file 2 MB.
3. `POST /extract-schedule-image` memakai body, validasi gambar, cek PRO, dan kuota 100 per bulan yang sama dengan `/extract-task-image`. Gambar tidak disimpan. Respons berisi `schedules` (maksimal 60 baris `{title, day 1–7, startTime HH:mm, endTime HH:mm}`, dengan `endTime` boleh `24:00`) dan `warnings`. Baris yang tidak lengkap dibuang dengan peringatan, dan ruang serta dosen tidak dikembalikan. BYOK Gemini mengirim gambar langsung dengan skema yang sama.
4. Keempat jalur impor bermuara di satu pratinjau berisi checklist per baris dan edit per baris. Baris yang sudah tersimpan atau berulang dalam file ditandai duplikat dan dilewati. Bentrok jam dengan jadwal lain menjadi peringatan. Impor `.ics` juga menawarkan acara sekali ke Kalender. **Simpan X Jadwal Terpilih** menyimpan semua baris dalam satu transaksi Room, menghitung ulang slot scheduler, dan mengantrekan Cloud Sync.

### Catatan rilis

Cek Update merender `body` GitHub Releases (maksimal 2.000 karakter) sebagai heading `#`, bullet `-`/`*`/`+`, paragraf, dan teks tebal `**…**`. Tanda Markdown mentah tidak ditampilkan.

### Analyzer

Input memiliki `title` dan `course` 1–120 karakter setelah trim, `description` 0–4000 karakter, serta `deadlineAt` RFC 3339 UTC. Batas body 32 KiB. Deadline lampau boleh dianalisis.

```json
{
  "title": "Implementasi sorting",
  "course": "Algoritma",
  "description": "Coding kelompok dan presentasi hasil",
  "deadlineAt": "2026-12-02T10:00:00Z"
}
```

Gemini API Free melalui Google AI Studio menjadi primary. Groq Free menjadi fallback bila dikonfigurasi. Model diatur melalui env sesuai ketersediaan free tier. Gunakan structured output, validasi ulang hasil, kendalikan timeout, dan tampilkan opsi offline jika AI gagal. Batasi data ke input tugas saja. Jangan log isi tugas, bearer, atau kunci. Tugas hanya dikirim saat user meminta analisis AI. [Gemini structured output](https://ai.google.dev/gemini-api/docs/structured-output) · [Groq structured outputs](https://console.groq.com/docs/structured-outputs)

```json
{
  "type": "object",
  "additionalProperties": false,
  "required": ["difficultyScore", "estimatedMinutes"],
  "properties": {
    "difficultyScore": { "type": "integer", "minimum": 1, "maximum": 5 },
    "estimatedMinutes": { "type": "integer", "minimum": 1, "maximum": 10080 },
    "subtasks": { "type": "array", "minItems": 3, "maxItems": 5, "items": { "type": "string", "minLength": 1, "maxLength": 120 } }
  }
}
```

Header `X-Tazer-Analysis-Subtasks: 1` meminta properti tambahan `subtasks` jika model mengembalikan daftar valid. Klien lama tetap mendapat dua field lama. Saran AI/BYOK/offline tampil sebagai langkah yang bisa diterapkan oleh user. Edit manual tetap tersedia. [Aturan analyzer offline dan kalibrasi](SCHEDULER_SPEC.md#analisis-offline)

### Scan tugas dari gambar

Form **Tambah tugas** menyediakan **Scan Foto / Screenshot** melalui Android Photo Picker tanpa izin storage, atau kamera lewat `FileProvider`. Izin kamera diminta hanya saat **Ambil Foto** dipilih. Perangkat memutar gambar sesuai EXIF, memperkecil sisi terpanjang menjadi maksimal 1280 px, lalu mengirim JPEG kualitas 80 (60 jika masih di atas batas). Hasil hanya mengisi form. Tugas tersimpan setelah user meninjau dan mengetuk **Simpan tugas**.

```json
{ "mimeType": "image/jpeg", "imageBase64": "<base64>", "localDate": "2026-11-26", "timeZone": "Asia/Jakarta" }
```

1. Body memuat tepat empat field. `mimeType` hanya `image/jpeg`, `image/png`, atau `image/webp`, dan signature byte gambar harus cocok. `imageBase64` adalah base64 kanonis dengan ukuran terdekode maksimal 2 MiB. `localDate` adalah tanggal sipil perangkat dan `timeZone` adalah ID IANA profil. Body di atas 2 MiB × 4/3 + 1 KiB atau gambar di atas 2 MiB menghasilkan `413`. Field lain yang tidak valid menghasilkan `400`.
2. Urutan server sama dengan analyzer: verifikasi sesi, validasi input, cek tier `PRO`, lalu ambil satu slot kuota bulanan yang sama dengan `/analyze-task`. Input tidak valid dan request tanpa otorisasi tidak memanggil AI dan tidak memotong kuota. Gambar hanya ada di memori selama request. Server tidak menyimpan atau me-log gambar maupun hasilnya.
3. Server memanggil Gemini Free (`GEMINI_MODEL`) dengan `inlineData` dan prompt terstruktur yang memuat `localDate` dan `timeZone`, dengan timeout 25 detik. Groq tidak dipakai karena model yang dikonfigurasi hanya teks. BYOK Gemini mengirim body yang sama langsung dari perangkat ke Gemini. BYOK Groq mendapat pesan bahwa scan memerlukan Gemini.

```json
{
  "title": "Tugas 3 – Pemrograman Web Lanjut",
  "course": "Pemrograman Web Lanjut",
  "description": "Buat aplikasi to-do list dengan React dan REST API.",
  "deadlineIso": "2026-12-04T23:00",
  "difficultyScore": 3,
  "estimatedMinutes": 180,
  "subtasks": ["Rancang komponen", "Implementasikan CRUD", "Kumpulkan laporan"],
  "warnings": []
}
```

4. `title` 1–120 karakter, `course` 0–120, `description` 0–4000, `difficultyScore` 1–5, dan `estimatedMinutes` 1–10080 wajib valid. Jika tidak, respons menjadi `502 AI_UNAVAILABLE` dan slot tetap terpakai. `deadlineIso` adalah waktu lokal `YYYY-MM-DDTHH:mm` pada `timeZone` request, atau `null` jika gambar tidak memuat tanggal. Tanggal yang tidak terbaca menjadi `null` dengan peringatan. `subtasks` berisi 3–5 langkah, masing-masing 1–120 karakter, atau array kosong. `warnings` berisi maksimal 3 catatan, masing-masing 1–200 karakter. Android menampilkan peringatan dan mengalibrasi estimasi dengan [kalibrasi personal](SCHEDULER_SPEC.md#analisis-offline).

### Envelope error

`{ "error": { "code": "PRO_REQUIRED", "message": "Analisis melalui server memerlukan PRO." } }`. Android bercabang berdasarkan kode. Respons memakai `Cache-Control: no-store`.

| HTTP | Kode |
| --- | --- |
| `400` / `413` | `VALIDATION_ERROR` / `PAYLOAD_TOO_LARGE` |
| `401` / `403` | `INVALID_AUTH` / `EMAIL_UNVERIFIED` atau `PRO_REQUIRED` |
| `429` | `QUOTA_EXHAUSTED` dengan `Retry-After` |
| `502` | `AI_UNAVAILABLE` |
| `503` | `VERIFICATION_UNAVAILABLE` |
