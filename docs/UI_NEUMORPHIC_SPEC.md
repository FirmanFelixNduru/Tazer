# Spesifikasi UI neumorphic biru-putih (v1.9.0)

Dokumen ini menjadi acuan visual Tazer sejak v1.9.0. Owner menyetujui mockup interaktif lima layar (Light dan Dark) pada 27 November 2026. Analisis piksel dan saran awal ada di [references/README.md](references/README.md). Bila angkanya berbeda, nilai di dokumen ini yang berlaku karena mengikuti token final dari owner.

Implementasinya ada di `android/app/src/main/java/com/tazer/taskorganizer/ui/Neumorphic.kt`, tanpa pustaka baru.

## Token

| Token | Light | Dark | Pemakaian |
| --- | --- | --- | --- |
| `canvas` | `#EDF2FB` | `#141923` | Latar semua layar, `background` dan `surface` Material, dan warna fade spinner tanggal |
| `canvasTop → canvasBottom` | `#F3F7FF → #E7EEFB` | `#19202C → #10141C` | Gradien vertikal di layar login |
| `surface` | `#F4F7FD` | `#1A2130` | Kartu timbul, bottom bar, dan tombol ikon |
| `recessed` | `#E1E8F5` | `#0E1219` | Input, track segmented, dan kolom cari |
| `highlight` | `#FFFFFF` 95% | `#222B3D` | Bayangan terang di kiri atas |
| `shade` | `#A9B9D8` 72% | `#090C12` | Bayangan gelap di kanan bawah |
| `ink` | `#141A2E` | `#E6EAF2` | Teks utama |
| `muted` | `#535E77` | `#9AA3B5` | Teks sekunder dan placeholder |
| `outline` | `#76839F` | `#64708A` | Batas komponen interaktif |
| `outlineVariant` | `#7A86A1` | `#616D88` | Batas tombol outlined Material dan pemisah |
| `accent` | `#2254E6` | `#4F94FF` | Royal blue: tab aktif, tombol `+`, FAB, dan teks tautan |
| `onAccent` | `#FFFFFF` | `#08142E` | Label di atas `accent` (checkbox Remember Me) |
| `fill` (v1.9.1) | `#2254E6` | `#2D66EB` | Fill biru royal untuk aksi utama, segmen aktif, tab aktif, gerigi, Back, `+`, dan FAB, selalu dengan teks/ikon putih (6,04:1 dan 4,99:1) |
| Gradien Sign In | `#2B82FF → #2254E6 → #3B38D6` | sama | Tombol utama login, dengan label putih di tengah |

Warna mata kuliah (10 slot, v1.7.0) tidak berubah. `TaskSearchAndColorsTest` membuktikan titik warna tetap 3:1 dan label chip 4,5:1 di atas `canvas` dan `surface` kedua tema.

## Kontras WCAG

`NeumorphicTokensTest` (JVM) menegakkan aturan berikut di `canvas`, kedua ujung gradien, dan `surface` untuk kedua tema:

1. `ink`, `muted`, dan `accent` sebagai teks minimal 4,5:1. Hasil terendah: `muted` Light di `canvasBottom` 5,57:1, `accent` Dark di `surface` 5,38:1, dan `muted` di `recessed` 5,27:1.
2. `outline` minimal 3:1 sebagai batas komponen (WCAG 1.4.11). Hasil terendah adalah 3,24:1 di `surface` Dark.
3. `onAccent` di `accent` minimal 4,5:1: 6,04:1 (Light) dan 6,1:1 (Dark). Label Sign In berada di stop `#2254E6` (6,04:1). Stop `#2B82FF` hanya 3,66:1, sehingga tidak boleh dipakai di bawah teks.

Bayangan hanya dekorasi. Setiap kontrol tetap punya garis `outline`, isi `accent`, atau keduanya, dan status aktif dibedakan oleh warna serta bentuk.

## Modifier

1. `Modifier.neumorphicRaised(neu, radius, depth = 5.dp, fill)` memakai `drawWithCache` dan `onDrawBehind`, lalu menggambar dua rounded rect dengan `Paint.setShadowLayer`: terang ke kiri atas (blur 1,8×depth) dan gelap ke kanan bawah (blur 2,2×depth). Paint dibuat sekali per ukuran, bukan per frame.
2. `Modifier.neumorphicInset(neu, radius, depth = 3.dp, fill)` mengisi bentuk dengan `recessed`, memotong ke bentuk yang sama, lalu menggambar stroke tepi dengan bayangan gelap ke kanan bawah dan terang ke kiri atas. Hasilnya bayangan masuk ke dalam.
3. Bayangan berada di luar batas layout, sehingga kontainer memberi jarak 7–12 dp di sekitar kartu. Sebelum API 28, `setShadowLayer` diabaikan pada canvas akselerasi hardware, sehingga tampilan jatuh ke isi datar plus garis tepi yang tetap lulus kontras.

Komponen bersama: `NeuCard` (kartu timbul radius 20 dp, garis `outline` 35%), `NeuSegmented` (track cekung dengan segmen aktif `accent`, semantik `Role.Tab` dan `selectableGroup`), `NeuIconAction` (tombol ikon bulat 40 dp dengan target 48 dp dan garis `outline` penuh), serta `NeuAccentSquircle` (squircle royal blue).

## Pemetaan layar

| Layar | Perubahan |
| --- | --- |
| Login | Latar gradien dengan tiga orb statis dan toggle tema (bulan/matahari) di kanan atas. Badge logo squircle timbul dengan ikon petir bergradien biru. Judul **Welcome Back** dan subjudul **Sign in to continue**. Input Email dan Password berbentuk pill cekung dengan ikon dan tombol lihat kata sandi. Baris **Remember Me** dan **Forgot Password?**, diikuti **Sign In** (gradien dan chip panah) dan **Sign Up** (pill putih timbul, teks dan garis `#2254E6`). Pemisah **OR CONTINUE WITH** lalu **Continue with Google**. Discord dan Facebook tidak ada. Demo dan uji backend lokal hanya muncul di build debug sebagai tombol teks kecil. |
| Tugas | Segmented **Belum Selesai \| Selesai**, kolom cari berbentuk pill cekung, kartu tugas timbul, tombol edit, selesai, bagikan, dan hapus bergaris `outline`, serta FAB squircle royal blue. |
| Jadwal | Header bulan dan **Hari Ini** bergaris, spinner tanggal dengan sel bergaris `outline` dan fade tepi `canvas`, kartu timeline timbul, dan tombol jam bergaris. Tombol `+` tidak ada lagi di sini. |
| Kalender | Header bulan, **Hari Ini**, dan panah bulat bergaris. Grid sel kotak bergaris `outline`. Squircle `+` (52 dp, deskripsi "Tambah ke jadwal") menggantikan tombol "Tambah acara" lama di samping tanggal terpilih. Dropdown-nya berisi tepat **Tambah Acara** (halaman Acara) dan **Jadwal Tetap** (halaman Jadwal Tetap dengan lima sumber). |
| Acara dan Jadwal Tetap | Kartu formulir dan kartu tersimpan memakai `NeuCard`, sedangkan tombol edit dan hapus memakai `NeuIconAction`. |
| Timer fokus dan Floating Timer Deck | Kartu waktu timbul radius 26 dp (tersier saat dijeda atau lembur). Deck melayang timbul dengan garis `outline`. |
| Statistik | Navigasi minggu memakai `NeuIconAction`. Fokus harian dan ringkasan akurasi berada di kartu timbul. |
| Pengaturan | Setiap grup menjadi `NeuCard` dengan urutan yang sama seperti sebelumnya. Pilihan tema memakai segmented Light, Dark, dan System Default. |
| Bottom bar | Pill timbul melayang dengan item aktif berisi `accent`. |
| Widget | `focus_widget.xml` memakai `canvas`, `ink`, dan `muted` kedua tema. Override warna dinamis API 31+ dihapus, dan hanya radius sudut sistem yang dipakai. |

## Polish v1.9.1

1. **Navigasi.** Bottom bar berisi empat tab: Jadwal, Tugas, Kalender, Statistik. Tugas tetap layar pembuka. Pengaturan dibuka dari tombol gerigi `fill` 48 dp di kanan atas top bar (`contentDescription` "Pengaturan"), dan kembali ke tab asal lewat tombol Back. Bar punya inset horizontal 10 dp agar pill tab tepi tidak menyentuh lengkung bar.
2. **Back.** Tombol teks "Kembali" diganti `NeuFillIconButton` 48 dp: fill biru, panah putih yang otomatis dicerminkan saat RTL, `contentDescription` "Kembali". Ini berlaku di Pengaturan, Acara, Jadwal Tetap, Timer fokus, dan formulir tugas. Panah digambar sebagai glyph `TazerGlyph.Back` tanpa pustaka ikon baru.
3. **Tema.** Segmen menjadi Light | Dark | System. Pill aktif radius 22 dp, konsentris dengan track 26 dp yang berinset 4 dp.
4. **Tugas.** Kolom cari berupa pill cekung 44 dp dengan placeholder `bodyMedium`, sedangkan teks yang diketik tetap `bodyLarge`. Chip kesulitan dan mata kuliah pindah ke panel **Filter** ([referensi §5](references/README.md)). Kartu tugas mendapat inset bawah 16 dp di bawah baris ikon aksi.
5. **Highlight biru.** `PrimaryButton` (fill biru, teks putih, raised) menggantikan semua `Button` Material. Tanggal dan Jam Deadline, Impor Paket Tugas, Scan Foto / Screenshot, Cek Update, dan Sinkronkan sekarang ikut naik menjadi aksi utama.

## Aksen tema (v2.0.0)

Pengaturan → Tema menampilkan segmen Light | Dark | System dan enam swatch aksen. `Neu.light(accent)` dan `Neu.dark(accent)` mengganti `accent` dan `fill`; kanvas, ink, muted, dan outline tidak berubah. Container primer diturunkan dengan campuran sRGB (`blend`) dari seed yang sama.

| Aksen | Light (teks & fill) | Dark teks | Dark fill |
| --- | --- | --- | --- |
| Biru (default, = 1.9.1) | `#2254E6` | `#4F94FF` | `#2D66EB` |
| Oranye | `#A8420A` | `#FF9F5A` | `#C2410C` |
| Merah | `#C0262D` | `#FF7B80` | `#C62828` |
| Hijau | `#11713A` | `#4CD685` | `#15803D` |
| Ungu | `#6D3FD9` | `#B79BFF` | `#7448E0` |
| Teal | `#0A6E6B` | `#3DD1C4` | `#0F766E` |

`NeumorphicTokensTest.everyAccentKeepsFourAndAHalfInLightAndDark` menegakkan untuk setiap aksen: teks aksen ≥ 4,5:1 di `canvas`, kedua ujung gradien, `surface`, dan `recessed`; label putih ≥ 4,5:1 di `fill`; `onAccent` ≥ 4,5:1 di `accent`; serta `onPrimaryContainer` di `primaryContainer` dan `primary` di kanvas ≥ 4,5:1. Yang ikut aksen: PrimaryButton, FAB `+`, tab aktif, gerigi, Back, segmen aktif, chip terpilih, Filter/Deadline/Impor, Sign In/Sign Up, grafik Statistik (via `primary`), dan angka waktu widget.

## Hari Ini dan FAB (v2.0.0)

1. **Hari Ini** menjadi tab pertama dan layar pembuka. Header berisi tanggal, ringkasan "N blok · jeda X menit", dan `PrimaryButton` **↻ Atur Ulang** (glyph `Refresh`). Kartu timeline memakai garis tepi kiri 6 dp per lapisan (Jadwal Tetap `secondary`, Acara `tertiary`, Rutinitas `primary`, Tugas `onSurfaceVariant`, urusan mendadak `error`), tag lapisan, chip kategori, dan durasi. Rutinitas punya tombol ✎, **Geser**, dan **Selesai**; tugas punya tombol timer dan **Geser**.
2. (Diganti v2.0.1, lihat Perbaikan UX.) Di antara dua blok ada pil cekung **Jeda transisi X menit** (target ≥ 36 dp tinggi, label aksesibilitas menjelaskan aksi) yang membuka sheet **Edit Lama Jeda Antar-Lapisan**. Editor yang sama ada di Pengaturan.
3. FAB `+` adalah `NeuAccentSquircle` 56 dp di slot FAB Scaffold, sehingga selalu berada di atas bottom bar dan Floating Timer Deck. Ikon berputar 45° menjadi `×`. Opsi menu adalah pill `NeuCard` yang muncul ke atas, dan scrim kanvas 72% di belakangnya menutup menu saat diketuk.

## Perbaikan UX (v2.0.1)

1. **Satu pintu jadwal.** FAB `+` di Hari Ini membuka satu kartu menu berjudul `TAMBAH JADWAL` dengan tiga baris (ikon dalam ubin aksen lembut, judul, subjudul): **Jadwal Rutinitas**, **Acara**, dan **Jadwal Tetap** (Manual, .ics, .csv, .xlsx, Foto). Tugas mempertahankan FAB `+` sendiri untuk Tambah Tugas. Kalender tidak punya FAB; tanggal kosong menampilkan petunjuk ke `+` Hari Ini dan tautan **Buka Hari Ini**.
2. **Dropdown + Kustom.** `NeuDropdown` adalah field cekung 48 dp dengan chevron aksen dan menu `ExposedDropdownMenu` di permukaan Neu. Opsi terakhir `Kustom...` membuka `CustomValueBox`: isian di atas fill aksen lembut dengan garis putus-putus aksen, satuan, dan aksi `Pakai`/`Terapkan`. Dipakai untuk Kategori, Durasi, Pengulangan (chip tujuh hari hanya untuk `Pilih Hari Kustom...` atau `3x Seminggu`), Preferensi Waktu (pemilih jam hanya untuk `Jam Spesifik`), Lama Jeda, Mulai ingatkan, Interval pengingat, dan Variasi bunyi dengan tombol `▶ Tes`.
3. **Celah timeline.** `Jeda N mnt` adalah baris cekung tenang; `Waktu luang` adalah kartu dashed aksen dengan tombol `↑ Naikkan jadwal?` yang bertumpuk di bawah teks bila kartu lebih sempit dari 300 dp × skala font. Bottom sheet **Ingin menaikkan jadwal?** berisi `PrimaryButton` naikkan dan tombol outline **Biarkan waktu luang untuk istirahat**. Blok yang naik memakai tag `Dinaikkan ↑`.
4. **Pengaturan ber-grup.** Lima kartu accordion: Tampilan & Personalisasi, Jadwal & Auto-Planner, Notifikasi & Pengingat, Akun & Sinkronisasi, Tentang & Pembaruan. Kepala grup (≥ 68 dp) berisi ubin ikon aksen, judul, ringkasan live satu baris, dan chevron yang berputar; `stateDescription` Terbuka/Tertutup. Semua grup mulai tertutup agar kelimanya muat dalam satu layar walau skala font besar.
5. **Kalender.** Satu kartu kontrol: `‹ Bulan Tahun ›` (judul membuka pemilih bulan) dan `PrimaryButton` **Hari Ini**, lalu legenda titik (Tetap slate, Acara ungu, Rutinitas teal, Tugas amber; masing-masing ≥ 3:1 di Light dan Dark) dan segmen **Bulan | Agenda**. Grid dimulai Minggu (`Min` merah lembut), sel 48 dp seragam dengan angka di tengah dan maksimal tiga titik. Hari ini memakai outline aksen 1,5 dp; tanggal terpilih memakai gradien aksen dengan titik putih. Di bawah grid ada panel **Agenda <tanggal>** dengan jumlah item, rentang jam, dan badge jenis. Mode Agenda menampilkan seluruh agenda bulan aktif secara kronologis.

## Remember Me

Kotak **Remember Me** (default aktif) disimpan di SharedPreferences `tazer_login` dengan kunci `remember_session`. Saat aktif, perilakunya sama seperti v1.8.0: sesi Supabase terenkripsi di `SessionVault`. Saat nonaktif, `AndroidIntegration.persist` menghapus sesi tersimpan, sehingga sesi hanya hidup selama proses berjalan dan cold start berikutnya kembali ke login. Mematikan kotak saat masuk langsung menghapus salinan di disk. Token tidak pernah keluar dari perangkat.

## Hari Ini dan Statistik (v2.1.1)

1. **Atur Hari.** Header Hari Ini memakai split pill neumorphic `fill` `[↻ Atur Ulang | ⌄]` (hari lain: pil tunggal `Atur Hari ⌄`). Subtitle adalah caption `Mode · N blok · jeda X mnt`; Mode berwarna aksen bila bukan default dan seluruh caption bisa diketuk (target ≥ 48 dp). Titik amber 8 dp pada `⌄` menandai mode non-default atau geseran yang bisa dikembalikan (`stateDescription` "Mode atau geseran aktif"). Sheet bawah `Atur Hari` berisi empat kartu `+15 · +30 · +60 · Sisa hari` (hanya hari ini) dan daftar Mode dengan segmen "Hari ini saja / Semua hari".
2. **Status rail.** Kartu recessed 48 dp di bawah date strip, hanya saat ada geseran: `Jadwal digeser · … [Kembalikan]`. Tidak ada chip lagi di atas timeline; FAB `+` tunggal tidak berubah.
3. **Statistik terpadu.** Urutan: navigasi minggu, Refleksi Mingguan (kartu hero dengan bar progres), Fokus harian, Jam Produktif Terbaik, Akurasi & Kalibrasi Estimasi (Terapkan hanya `weeksAgo == 0`), Fokus per kategori. Refleksi Mingguan tidak lagi muncul di Hari Ini maupun Pengaturan.


## Motion (v2.2.0) — profil A "Tactile Neumorphic Spring"

Riset dan perbandingan profil: `Tazer-v2.2.0-Motion-Plan.md` (bukti rilis). Animasi 100% native (Compose dan SwiftUI), tanpa Lottie/Rive. Konversi pegas: `response = 2π / √stiffness`, `dampingFraction = dampingRatio`.

| Token | Compose (`Motion.kt` → `TzMotion`) | SwiftUI (`Motion.swift` → `TzMotion`) |
| --- | --- | --- |
| `press` (tekan, scale 0,97) | `spring(0.90, 1400)` | `.spring(response: 0.17, dampingFraction: 0.90)` |
| `spatial` (geser blok, pil, sheet) | `spring(0.85, 700)` | `.spring(response: 0.24, dampingFraction: 0.85)` |
| `spatialSlow` | `spring(0.90, 380)` | `.spring(response: 0.32, dampingFraction: 0.90)` |
| `celebrate` (satu denyut) | `spring(0.60, 800)` | `.spring(response: 0.22, dampingFraction: 0.60)` |
| `effects` | `tween(160, FastOutSlowIn)` | `.easeOut(duration: 0.16)` |
| `effectsSlow` | `tween(300, FastOutSlowIn)` | `.easeInOut(duration: 0.30)` |
| stagger | 14 ms, maks 6 item | 14 ms, maks 6 item |
| napas fokus | `tween(4000)` skala 1→1,04 | `.easeInOut(2).repeatForever` skala 1→1,04 |

Aturan:
1. **Tekan taktil**: `Modifier.tzRaised` (Android) dan `TzPressStyle` (iOS) menskalakan ke 0,97, melemahkan bayangan (alpha/offset saja, blur radius tidak dianimasikan per frame), dan memicu satu tick haptic. Pengamatan tidak mengonsumsi sentuhan, sehingga ripple dan `clickable` tetap bekerja.
2. **Hari Ini**: blok timeline bergeser dengan `animateItem()` (kunci stabil = id baris) / `withAnimation(spatial)`; rail `Kembalikan` masuk lewat `AnimatedVisibility` / `.transition(.move(edge: .top))`; date strip memakai satu pil yang meluncur; **tidak ada day cross-slide (v2.2.1)**: konten dan halaman Hari Ini tetap di tempat, tanpa transisi ganti halaman saat tanggal diketuk atau strip digeser, dan geseran yang dimulai di date strip tidak pernah mengganti tanggal; **v2.2.2: date strip bersifat click-to-select only**: menggeser strip hanya menjelajah tanggal (tanpa scroll-snap auto-select, `selectedDate` dan timeline tidak berubah), tidak ada swipe-to-change-day di konten Hari Ini (swipe horizontal tidak berefek), dan hari hanya berganti lewat ketukan item tanggal, tab Kalender, picker bulan, atau tombol `Hari Ini`; **v2.2.3: label bulan/tahun strip mengikuti tanggal di tengah strip secara live saat digeser**, hanya tampilan (`visibleCenterDay`), sehingga hari aktif dan timeline tidak berubah; tombol `Hari Ini` selalu tampil di samping label di kedua platform dan memusatkan strip kembali walaupun hari aktif sudah hari ini; picker bulan (Android) terbuka di bulan yang sedang dijelajahi; judul hari aktif memuat tahun bila di luar tahun berjalan; strip Android mengecualikan gestur Back sistem di areanya; pil hari aktif iOS berada di atas latar sel; Naikkan Jadwal 2 langkah memakai satu sheet dengan slide horizontal bersama.
3. **Centang**: kotak terisi aksen, tanda centang tergambar (`PathMeasure` / `trim`), coretan mengalir, satu denyut `celebrate`, haptic konfirmasi; tugas selesai memberi haptic sukses.
4. **Focus Timer**: angka bergulir (`AnimatedContent` per digit / `contentTransition(.numericText(countsDown: true))`), cincin progres, napas halus hanya saat berjalan. Napas berhenti saat aplikasi tidak aktif dan tidak menyentuh Foreground Service atau notifikasi timer.
5. **Navigasi dan Statistik**: pil tab bawah meluncur dan layar crossfade; batang Statistik tumbuh dengan stagger 14 ms dan persen Refleksi menghitung naik, hanya saat tab dibuka atau minggu berganti.
6. **Reduced Motion**: Android membaca `Settings.Global.ANIMATOR_DURATION_SCALE == 0` (live lewat `ContentObserver`) dan mengganti semua pegas dengan `snap()`; iOS membaca `accessibilityReduceMotion` (plus argumen uji `-UITestReduceMotion`) dan menghapus pegas, gelombang napas, dan perayaan. Informasi tidak pernah hanya lewat gerak.
7. **Haptic**: default aktif, ada saklar di Pengaturan > Tampilan; Android memakai `HapticFeedback` Compose, iOS memakai `UIImpactFeedbackGenerator`/`UINotificationFeedbackGenerator` (kompatibel iOS 16).
