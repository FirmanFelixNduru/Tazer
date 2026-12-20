# Spesifikasi scheduler dan timer

Draft v1 Wave 0. Field dan enum mengikuti [kontrak data dan API](DATA_AND_API_CONTRACT.md). Scheduler murni menerima snapshot, `now`, dan zona profil. Repository menerapkan perubahan serta menjadwalkan alarm setelah transaksi Room berhasil.

## Analisis offline

Lowercase judul dan deskripsi dengan locale tetap. Hitung berapa dari `coding`, `makalah`, `presentasi`, `kelompok` muncul sebagai kata utuh, masing-masing maksimal sekali. Tambahkan 1 jika deskripsi setelah trim memiliki 240 karakter atau lebih, dan 1 jika deadline dalam 48 jam atau terlewat. Gunakan `difficultyScore = clamp(1 + jumlahKataDemikian + bonusPanjang + bonusDeadline, 1, 5)`. Gunakan menit `[25, 50, 90, 150, 240]` untuk masing-masing skor. UI meminta konfirmasi dan mengizinkan edit skor serta menit.

Analyzer offline menyarankan 3–5 langkah berdasarkan jenis tugas. Checklist hanya mengubah progres langkah. Menandai semua langkah tidak otomatis menyelesaikan Task atau Focus Timer.

Estimasi baru dikalibrasi dengan median `jumlah actualWorkMs / (baselineMinutes × 60.000)` dari tugas selesai yang memiliki riwayat sesi aktual. Cari minimal tiga tugas dengan nama mata kuliah yang dinormalisasi. Jika kurang, pakai minimal tiga riwayat global. Jepit faktor ke 0,75–1,80 dan menit ke 1–10080. Simpan baseline mentah pada pembuatan tugas untuk mencegah kalibrasi berulang. Riwayat lama memakai estimasi awal. Form menampilkan penyesuaian dan dapat ditimpa manual.

Widget memilih sesi aktif untuk UID terpilih atau sesi PENDING tersisa pada hari sipil profil. Countdown memakai chronometer platform dan cutoff monotonic; PAUSED memakai durasi beku. Aksi membuka tautan Focus Timer yang tunduk pada token dan revisi sesi, atau Jadwal saat tidak ada sesi. Widget menghapus isi lama saat UID berganti dan mengikuti pilihan tema yang berlaku.

## Statistik mingguan

Gunakan tujuh tanggal sipil berakhir pada hari yang dipilih dalam zona profil, dengan default hari ini. Jumlahkan `actualWorkMs` dari sesi selesai yang pernah dimulai dan kaitkan ke hari berakhir. Kelompokkan durasi per mata kuliah. Hitung semua tugas yang selesai dalam rentang, termasuk yang belum punya sesi aktual. Akurasi memakai `100 × max(0, 1 − rata-rata(abs(aktual / estimasiAwal − 1)))` untuk tugas selesai dengan aktual tercatat. Ringkasan pace memakai guardrail kalibrasi yang sama. Streak menghitung tanggal berturut-turut dengan minimal satu tugas yang selesai sebelum atau tepat pada deadline. Untuk hari ini yang masih berjalan, streak dapat mulai dari kemarin.

## Priority Ranking Engine

```text
untilDeadline = (deadlineAt - now) / 60_000.0
urgency = clamp(remainingMinutes / max(1.0, untilDeadline), 0.0, 1.0)
if now >= deadlineAt: urgency = 1.0
priorityScore = roundHalfUp(1000 * (0.75 * urgency + 0.25 * difficultyScore / 5.0))
rank = priorityScore DESC, deadlineAt ASC, createdAt ASC, id ASC
```

Gunakan rasio terhadap waktu kalender untuk ranking. Hitung kelayakan berdasarkan slot kosong. Hitung ulang ranking saat data berubah dan ketika menit berganti saat layar aktif. Setiap replan mengambil satu snapshot skor agar hasil deterministik. Task `DONE` dikecualikan.

## Slot kosong dan batas sesi

1. Bentuk jam aktif untuk tujuh tanggal lokal mulai dari tanggal `max(now,busyUntilAt)` dan potong rentang pertama pada waktu itu. Gunakan interval setengah terbuka `[start,end)`. Untuk jam lokal dalam DST gap, geser sebesar gap. Saat jam berulang, gunakan offset lebih awal untuk awal interval dan offset lebih akhir untuk akhir interval. Gabungkan interval yang bertumpuk dan buang interval kosong.
2. Potong union `FixedSchedule` termasuk makan, istirahat, ibadah, dan reservasi sesi yang dipertahankan. Bulatkan awal slot ke atas dan akhir ke bawah pada menit absolut. Terapkan jeda preset setelah sesi terjadwal. Waktu kosong di antara dua slot, termasuk agenda tetap, dapat memenuhi sebagian atau seluruh jeda. Jeda boleh berakhir saat jam aktif tutup.
3. Preset tersimpan di perangkat. Deep Work default memakai batas 50 menit fokus dan jeda 10 menit. Pomodoro memakai 25/5. Custom menerima fokus 15–120 dan jeda 1–30 menit. Minimum blok normal adalah 25 menit atau batas fokus jika lebih kecil. Izinkan ekor yang lebih singkat untuk menyelesaikan seluruh sisa. Saat memilih blok, hindari menciptakan ekor di bawah minimum bila ada durasi legal yang menghasilkan nol atau sisa di atas minimum.
4. Task dengan deadline mendatang hanya mendapat sesi yang berakhir paling lambat pada deadline. Setelah lewat, task bisa dijadwalkan pada slot kosong berikutnya dengan label `OVERDUE`. Beri peringatan jika menit yang terjadwal sebelum deadline kurang dari sisa; untuk deadline di luar horizon, nyatakan cakupan rencana hingga akhir horizon. Refresh horizon pada hari baru, perubahan profil, atau pembukaan aplikasi ketika rencana perlu diperpanjang.

## Do Not Disturb

DND lokal dan default OFF. Android 10 ke atas meminta akses kebijakan bila user memilih opt-in. Saat hitung mundur RUNNING atau EXTENDED dimulai, catat filter sebelumnya dalam jurnal lokal dan aktifkan aturan alarm milik Tazer setelah service berjalan. Saat sesi dijeda, lembur, selesai, berhenti, atau dipulihkan tanpa hitung mundur aktif, tarik aturan Tazer agar Android menghitung ulang filter dari pengaturan user. Jika akses ditahan selama penarikan, pertahankan jurnal untuk rekonsiliasi saat akses kembali.

## Weighted Time Allocation

Satu bobot per task adalah `priorityScore`. Kapasitas `C` adalah jumlah menit slot setelah pengurangan interval sibuk. Ini batas atas karena jeda, deadline, dan blok minimum bisa menyisakan kapasitas. `need[i]` adalah sisa menit setelah dikurangi kerja aktif aktual sejak sesi dimulai dan porsi kerja masa depan yang dipertahankan pada task tersebut. Hitung pengurangan dari satu baseline sesuai transisi agar kerja aktif tidak dihitung dua kali. Bila sesi aktif menunggu keputusan, tunda publikasi rencana baru sampai keputusan selesai.

```text
quota = boundedShares(min(C, sum(need)), weight, need)
# boundedShares: cari λ sehingga quota[i] = min(need[i], λ * weight[i])
# Hitung dengan mengunci cap yang tercapai lalu bagi sisa ke task lain.
# Bulatkan turun; distribusikan menit sisa ke pecahan terbesar, tie sesuai rank.

for each free slot in chronological order:
    cursor = first minute allowed by the slot and the preceding focus break
    while cursor is inside slot:
        options = legal chunks up to preset focus cap, bounded by unplaced need,
                  slot end and each task's deadline eligibility
        if options is empty: break
        prefer chunks within each task's unspent quota
        within that group choose earlier deadline if it cannot use the next slot
        otherwise choose highest rank with an eligible chunk
        if no chunk fits any unspent quota:
            choose highest rank with an eligible chunk and redistribute unused quota
        choose longest legal chunk for that task, avoiding a short tail when possible
        reserve the chunk; deduct its work minutes from unplaced need and quota
        cursor = chunk end + preset break duration
```

Untuk redistribusi, perlakukan menit sesi yang sudah dipesan sebagai tetap. Hitung kembali target sisa hanya untuk ruang dan task yang masih bisa ditempatkan, dengan bobot dan cap yang sama. Bila target hasil hitung masih di bawah minimum, berikan satu blok legal utuh mengikuti rank, lalu hitung kembali setelah blok ditempatkan. Untuk kondisi kelayakan yang sama, jika pemberian blok ke task berperingkat lebih rendah akan membuat totalnya melampaui task dengan skor lebih tinggi, utamakan blok yang legal untuk task berskor lebih tinggi. Porsi bisa menyimpang akibat cap sisa, blok minimum, jeda, deadline, atau reservasi sesi yang sudah dikunci. Luangkan slot untuk task lain jika ada kelayakan. Peringatan menunjukkan defisit menit pada rencana yang benar-benar dibuat; heuristik ini dapat memilih rencana berbeda dari optimasi global.

**Contoh kuota**

1. `C=120`, bobot `750:250`, masing-masing sisa ≥120 → target `90:30` sebelum penempatan.
2. `C=120`, bobot `750:250`, task pertama hanya butuh 30 → target `30:90` setelah redistribusi.
3. Slot 70 menit dengan dua task masing-masing butuh 30 → `30 kerja + 10 jeda + 30 kerja` bila deadline mengizinkan.

## Auto-Planner 4 Lapisan (v2.0.0)

`DailyPlanner` (domain Kotlin murni, deterministik, < 50 ms) menyusun satu tanggal dari empat lapisan:

1. **Jadwal Tetap** dari `FixedSchedule`. Tidak pernah digeser.
2. **Acara** berjam dari `CalendarEvent`. Acara seharian tidak memesan waktu. Hari tengah acara multi-hari memesan 00:00–24:00. Acara tanpa jam selesai memesan 60 menit.
3. **Rutinitas** dari `Routine`. Urutan penempatan: rutinitas dengan jam terkunci dulu, lalu prioritas menurun, bagian hari (Pagi 05:00–11:00, Siang 11:00–15:00, Sore 15:00–18:30, Malam 18:30–23:00), jam, judul, dan id. Rutinitas berjam terkunci memakai jam itu bila tidak bentrok dengan blok keras plus jeda; bila bentrok ia mengambil celah pertama setelahnya dan ditandai "digeser". Rutinitas otomatis mengambil celah pertama sepanjang durasinya di dalam bagian harinya, lalu di 05:00–23:00. Yang tidak muat masuk daftar **Tidak muat hari ini**.
4. **Tugas.** Weighted scheduler yang sudah ada mengisi sisa slot. Blok Jadwal Tetap, acara, urusan mendadak, dan rutinitas pada horizon kemarin s.d. +8 hari menjadi interval tercadang yang dilebarkan sebesar jeda transisi di kedua sisi. Bila jeda 0 dan tidak ada lapisan atau Geser, hasilnya identik dengan `Scheduler.plan`. Sub-tugas yang belum dicentang menjadi pemecah seri setelah prioritas dan deadline.

**Jeda transisi** (0–180 menit, preset 0/5/10/15/20/30/45/60) berlaku di antara setiap blok fleksibel dan tetangganya. Menyimpan nilai baru langsung menghitung ulang rutinitas dan sesi fokus.

**Atur Ulang** menggantikan "Saya Lagi Sibuk":

1. *Ada Urusan Mendadak*: blok `[sekarang, selesai)` dan `earliest = selesai` untuk rutinitas yang belum selesai, ditambah `dynamicReschedule(selesai)` di bawah untuk tugas (progres sesi aktif disimpan).
2. *Mode Hari Ringan*: rutinitas non-kritis (prioritas < Tinggi) yang belum selesai dipindah ke daftar "besok"; rutinitas yang tidak berjalan besok ditambahkan sebagai `extra` pada tanggal besok. Tugas dengan deadline setelah akhir besok mendapat `notBefore = besok 00:00`.
3. *Susun Ulang Otomatis*: membuang penyesuaian hari ini kecuali status selesai, menetapkan `earliest = sekarang` agar rutinitas terlewat disusun ulang, dan mengosongkan `busyUntilAt`.

**Geser** pada satu kartu: rutinitas ke slot berikutnya (`routineNotBefore = akhir blok`) atau ke besok (`skipped` hari ini, `extra` besok); tugas ke slot berikutnya atau besok lewat `taskNotBefore`. Tugas dengan `notBefore` direncanakan setelah tugas bebas, berurutan menaik, dengan sesi yang sudah ditempatkan (plus jeda preset) sebagai interval tercadang.

### Waktu luang dan Naikkan jadwal (v2.0.1)

`TimelineGaps` mengklasifikasikan celah antara akhir blok sebelumnya (maksimum akhir semua blok sebelumnya) dan awal blok berikutnya. Jeda yang diharapkan adalah jeda transisi, atau jeda preset fokus bila kedua blok adalah sesi fokus.

1. **Bertumpuk** bila celah < 0.
2. **Jeda** bila `celah − jeda < 10 menit`. Timeline menampilkan baris tenang `Jeda N mnt` dengan aksi `Ubah` (Edit Lama Jeda). Tepat setelah blok yang dinaikkan, labelnya `Jeda aman N mnt` dengan aksi `Kembalikan`.
3. **Waktu luang** bila `celah − jeda ≥ 10 menit`. Kartu dashed menampilkan `Waktu luang <celah − jeda>` dan (v2.0.2) `Efektif N mnt · sebelum <blok berikutnya> HH:mm`, tanpa teks "Jeda transisi".

### Naikkan jadwal dua langkah (v2.0.2)

Menggantikan rantai v2.0.1. Setiap kartu **Waktu luang** menampilkan `↑ Naikkan jadwal?` tepat bila ada kandidat, apa pun blok sesudah celah (Jadwal Tetap, Acara, Rutinitas, atau Tugas). Akar bug v2.0.1: tombol hanya muncul bila blok tepat sesudah celah fleksibel.

1. **Slot** `TimelineGaps.slot(akhirSebelumnya, awalBerikutnya, jeda, sekarang)`: `target = max(akhirSebelumnya + jeda, menit sekarang pada hari ini)`, `usable = awalBerikutnya − target`. Slot ada bila `usable > 0`; tanggal lampau tidak punya slot. Aturan visibilitas v2.0.3 ada di [bagian berikut](#waktu-luang-yang-sedang-berlangsung-v203). Kartu Waktu luang tetap memakai ambang `celah − jeda ≥ 10 menit`, jadi celah 1–9 menit tetap baris `Jeda`.
2. **Kandidat** `TimelineGaps.candidates`: semua rutinitas otomatis (bukan jam terkunci, belum selesai) dan tugas dengan sesi `PENDING` pada tanggal terpilih yang mulai pada atau setelah akhir celah, satu entri per rutinitas atau tugas, urut waktu.
3. **Langkah 1** (half-sheet `Naikkan Jadwal`): daftar kandidat dengan badge `✓ Muat` bila `durasi ≤ usable` atau `⚠ Lebih +X mnt` bila `durasi > usable` (`X = durasi − usable`). **Langkah 2** (`Ingin menaikkan jadwal?`): tanggal, `target – target+durasi (durasi menit)`, kotak `Perlu Diperhatikan` netral (muat) atau merah (melebihi, menyebut blok sesudah celah selain kandidat itu), lalu `Tidak` (kembali ke langkah 1) dan `Ya`.
4. **Ya** memanggil `TimelineGaps.place`: hanya kandidat terpilih yang pindah ke `target`. Rutinitas mendapat `raisedRoutines[id] = target`, dan `placeRoutines` menempatkannya tepat di menit itu (setelah jam terkunci, sebelum rutinitas lain) walau melebihi slot, selama masih berakhir ≤ 24:00. Blok yang menabrak blok sesudahnya memperoleh label `⚠ Melebihi slot` dan baris `Bertumpuk`. Tugas mendapat `taskNotBefore = awal hari + target`; nilai lama disimpan di `raisedTasks[id]`, atau `Long.MIN_VALUE` (`NO_PREVIOUS_HOLD`) bila sebelumnya tidak ditahan. Scheduler tetap memberi jeda pada blok keras, jadi tugas mengisi slot sejauh muat.
5. **Kembalikan** pada baris jeda di atas blok `Dinaikkan ↑` hanya memulihkan blok itu: hapus `raisedRoutines[id]`, atau pulihkan/hapus `taskNotBefore` dari `raisedTasks`. Jadwal Tetap dan Acara tidak pernah bergeser atau terhapus. **Susun Ulang Otomatis** tetap menghapus semua kenaikan, tetapi mempertahankan `doneRoutines` dan `startedRoutines`.

### Waktu luang yang sedang berlangsung (v2.0.3)

`↑ Naikkan jadwal?` tetap muncul selama sekarang masih di dalam Waktu luang dan baru hilang saat sekarang mencapai akhir celah. Akar bug v2.0.2: `sekarang` dibulatkan ke atas ke kelipatan 5 menit, sehingga tombol hilang hingga 5 menit sebelum celah berakhir.

1. `TimelineGaps.earliestMinute(tanggal, hariIni, menitSekarang)`: `0` untuk tanggal mendatang, menit sekarang (dibulatkan ke bawah, bukan ke atas) untuk hari ini, `null` untuk tanggal lampau.
2. `TimelineGaps.offer(awalCelah, akhirCelah, jeda, earliest, blokFleksibel)` mengembalikan slot dan kandidat, atau `null` bila tombol disembunyikan. Pada hari ini `target = max(awalCelah + jeda, sekarang)` dan `usable = akhirCelah − target`. Tombol tetap ada selama `sekarang < akhirCelah` dan ada kandidat, berapa pun sisa usable-nya; badge `⚠ Lebih +X mnt` dan kotak merah `Perlu Diperhatikan` memakai usable sisa itu. Saat `sekarang ≥ akhirCelah`, `offer` mengembalikan `null` dan sheet yang masih terbuka ikut tertutup.
3. Selama celah berlangsung, kartu menampilkan `Sisa X mnt · sebelum <blok berikutnya> HH:mm` dengan `X = TimelineGaps.remaining(...) = akhirCelah − max(awalCelah + jeda, sekarang)`. Di luar rentang itu kartu tetap menampilkan `Efektif N mnt`.
4. `Ya` di tengah celah menempatkan kandidat pada `target` (sekarang, atau akhir jeda bila jeda belum selesai), tidak pernah di masa lalu. `Kembalikan` tetap berlaku. Jadwal Tetap dan Acara tidak pernah bergeser.
5. `TazerState.now` diperbarui ticker menit milik ViewModel, jadi tombol dan sisa waktu mengikuti jam tanpa restart aplikasi.

### Lagi Sibuk, Preset Hari, dan Kalibrasi (v2.1.0)

- **Lagi Sibuk / Jadwal Molor** (`BusyShift`, murni dan deterministik). Aksi `+15`, `+30`, `+60` menit atau `Sibuk sisa hari ini` membuat blok urusan mendadak dari menit sekarang sampai `now + N` (atau 24:00), menaikkan `earliestMinute` ke akhir blok, dan menahan sesi fokus lewat `busyUntilAt`. Blok Jadwal Tetap dan Acara tidak pernah berubah. Rutinitas fleksibel yang belum selesai atau dimulai dan tidak lagi muat sebelum jam aktif berakhir (atau tidak punya slot) dipindah ke besok lewat `skippedRoutines` hari ini dan `extraRoutines` besok; mode sisa hari memindahkan semuanya. Ketukan berulang memperpanjang blok yang ada. **Kembalikan** menyimpan `DayAdjustments` hari ini dan besok serta `busyUntilAt` sebelumnya, lalu memulihkannya tepat sama.
- **Preset Hari** (`DayMode`): `WORKDAY` dan `CUSTOM` mengikuti jam aktif, jeda, dan fokus pengguna. `WEEKEND` memajukan mulai +120 menit (maksimum 11:00, sisakan 2 jam), jeda +10 menit (minimum 15), dan fokus Pomodoro 25/5. `DEADLINE` memperluas jam aktif (−60 menit di awal, +120 menit di akhir, batas 05:00 dan 23:30), jeda maksimum 5 menit, dan menunda rutinitas prioritas rendah tanpa jam tetap. Mode per tanggal disimpan di `DayAdjustments.mode`; default per akun menjadi cadangan. Parameter efektif hari ini dipakai `planTasks`, `reservedBlocks`, timeline, dan kalender. Data tidak dihapus; urutan prioritas deadline tetap dari `priorityScore`.
- **Kalibrasi estimasi**: faktor `0,75–1,8` mengalikan sisa menit tugas hanya saat perencanaan; `1,0` berarti mati. Faktor berasal dari rata-rata `aktual ÷ estimasi awal` tugas selesai dalam 7 hari (minimal 3 tugas, dihitung per kategori dan keseluruhan).
- **Refleksi Mingguan**: 7 tanggal sipil terakhir. Jam produktif terbaik adalah bagian hari (`DayPart`) dengan total jam fokus nyata terbesar; seri memilih bagian lebih awal. Rutinitas selesai dicatat per tanggal (21 hari) di preferensi lokal.

## Smart Shift dan Dynamic Reschedule

```text
smartShift(sessionId, revision, extraMinutes, now):
    verify active session, owner, revision and extraMinutes in 1..10080
    finish current segment at now and record actual work
    replace Task.remainingMinutes with extraMinutes  # sisa dari sekarang
    if current slot allows a legal focus block and duration before a hard boundary:
        start an EXTENDED segment capped by remaining continuous focus time and extraMinutes
        reserve preset break before another focus block
    else:
        continuation starts in a future legal slot after the required break
    rebuild future PENDING sessions using shared weighted scheduler
    publish deadline-risk warnings

dynamicReschedule(resumeAt, now):
    validate resumeAt >= now
    persist busyUntilAt = resumeAt
    close active segment as interrupted at now and record actual work
    deduct completed whole work minutes from remaining, floor at 1 until user confirms DONE
    cancel unstarted sessions; rebuild from resumeAt around fixed schedules and locked breaks
    publish deadline-risk warnings
```

Pada batas sesi, `Belum Selesai` membuka input `+15 mnt`, `+30 mnt`, `+1 jam`, atau custom. Nilai input merupakan sisa **dari waktu konfirmasi**, sehingga overtime sebelum konfirmasi tercatat sebagai aktual dan dapat memengaruhi estimasi yang dimasukkan user. Terapkan guardrail blok minimum dan deadline untuk extension. Kurangi batas fokus kontinu dari preset dengan durasi aktual sejak jeda terakhir, termasuk overtime dan extension berurutan. Jika sisa jatah kontinu atau ruang sebelum jadwal tetap tidak cukup, antrekan lanjutan sesudah jeda pada slot legal. Overtime yang sedang diukur boleh melewati jadwal tetap jika user terus membiarkan timer berjalan. Rekam waktu aktual tersebut dan cegah perpanjangan yang direncanakan di dalam blok tetap.

Pada dynamic reschedule, pertahankan histori aktual dan task `DONE`, termasuk timestamp selesai. Shift dan dynamic reschedule membatalkan dan mengganti `PENDING` dalam satu transaksi, mempertahankan sesi yang sudah ditutup, serta mengembalikan daftar alarm yang harus diselaraskan. Segmen extension yang dibuat oleh transaksi adalah reservasi aktif dan diperhitungkan dalam kuota sisa. Gunakan `busyUntilAt` sampai jam tersebut tercapai atau user menggantinya.

## State machine

```mermaid
flowchart TD
    P[PENDING session] -->|Mulai| R[RUNNING]
    P -->|Ganti rencana| C[CANCELLED session]
    R -->|Batas kerja tercapai| O[OVERTIME]
    E[EXTENDED session] -->|Batas baru tercapai| O
    R -->|Jeda| J[PAUSED]
    E -->|Jeda| J
    O -->|Jeda| J
    J -->|Lanjutkan| R
    J -->|Lanjutkan extension| E
    J -->|Lanjutkan lembur| O
    J -->|Hentikan sesi| N
    J -->|Sudah Selesai| D
    O -->|Belum Selesai dan slot cukup| E
    O -->|Belum Selesai dan pindah slot| N[PENDING session baru]
    R -->|Tandai selesai| D[DONE task]
    E -->|Tandai selesai| D
    O -->|Sudah Selesai| D
    R -->|Ada urusan mendadak| N
    O -->|Ada urusan mendadak| N
    E -->|Ada urusan mendadak| N
    D -->|REOPENED dengan sisa baru| T[PENDING task]
```

| Kejadian | Mutasi dalam Room |
| --- | --- |
| Mulai sesi | Terima `PENDING` dalam jendela mula dengan UID dan revisi yang valid. Tetapkan `RUNNING`, Task `IN_PROGRESS`, dan cutoff monotonic dari ketukan aktual ditambah `plannedMinutes` penuh. Jika akhir aktual bergeser, susun ulang sesi pending dengan reservasi durasi fokus dan jeda. Jika jendela kedaluwarsa atau durasi penuh menabrak jadwal tetap, akhir jam aktif, atau deadline yang masih akan datang, susun ulang tanpa memulai timer. |
| Batas kerja | Jadikan `OVERTIME` dengan cutoff asli. Simpan status sekali. Timer menampilkan waktu sejak cutoff selama user belum merespons. |
| Jeda dan lanjutkan | Simpan satu sesi `PAUSED` per UID dengan kerja aktual dan sisa waktu bertanda yang dibekukan hingga tindakan berikutnya. Batalkan alarm cutoff dan timer foreground. Lanjutkan sesi yang sama dari `elapsedRealtime` baru dan sisa milidetik, setelah memastikan sisa countdown muat sebelum batas keras. Waktu jeda dikeluarkan dari durasi aktual. |
| Hentikan sesi dijeda | Tutup sesi tanpa menyelesaikan tugas. Simpan progres dan hitung ulang jadwal tanpa mengubah batas sibuk. |
| Konfirmasi belum selesai | Tutup sesi sumber sebagai `DONE` dengan aktual. Task tetap terbuka. Jalankan Smart Shift, dan buat sesi `EXTENDED` baru atau sesi `PENDING` berikutnya. |
| Konfirmasi selesai | Tutup sesi aktif sebagai `DONE` bila ada. Task `DONE`, sisa 0, simpan `completedAt`, batalkan sesi pending task, dan sarankan sesi berikutnya. User memulai timer berikutnya. |
| Reopen atau interupsi | Reopen mengembalikan status Task ke `PENDING` dan menyimpan sisa baru. Interupsi menutup sesi aktual dan mempertahankan `IN_PROGRESS` pada Task. Keduanya menghitung ulang rencana. |

## Android timer dan pemulihan

1. Start `ForegroundService` dari aksi pengguna. Gunakan countdown persisten dan notifikasi keputusan saat cutoff, dengan aksi **Sudah Selesai** serta deep link **Belum Selesai** ke input waktu. Jika belum ada respons, tampilkan overtime dari cutoff yang sama. Untuk Android 14+, jadikan `specialUse` kandidat awal dan verifikasi subtype, manifest, serta perilaku paket sideload pada Wave 4. [Tipe foreground service](https://developer.android.com/develop/background-work/services/fgs/service-types)
2. Pasang pengingat awal dan cutoff melalui `AlarmManager.setExactAndAllowWhileIdle` saat tersedia. Minta akses `SCHEDULE_EXACT_ALARM` dalam konteks pengingat, pakai `canScheduleExactAlarms()`, dan tangani izin dicabut termasuk race `SecurityException`. Gunakan alarm inexact `setAndAllowWhileIdle` saat akses ditolak dan jelaskan pengingat dapat terlambat. Permintaan `POST_NOTIFICATIONS` berdiri sendiri. Jika ditolak, sediakan keputusan yang sama di UI. Tangani Doze dengan rekonsiliasi timestamp dan uji perangkat. Tampilkan bantuan setting baterai jika diperlukan. [Exact alarms](https://developer.android.com/develop/background-work/services/alarms) · [Doze dan App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
3. Timer menggunakan `elapsedRealtime` sebagai sumber durasi dalam boot yang sama. Simpan ID boot, awal dan cutoff monotonic, serta durasi terakhir yang teramati pada checkpoint lifecycle atau aksi. Alarm pengingat jadwal memakai waktu wall-clock. Saat process death atau callback terlambat, rekonstruksi dari Room dan waktu sekarang. Setelah reboot, pertahankan `PAUSED` dengan nilai beku, atau tutup sesi yang sempat berjalan sebagai interupsi dengan checkpoint terakhir. Evaluasi ulang jadwal pada perubahan jam atau zona perangkat.
4. Semua event membawa `ownerUid`, `sessionId`, `revision`, dan jenis aksi. Validasi UID aktif, revision dan status di transaksi Room. PendingIntent memakai identitas unik per event dan immutable. Alarm dan aksi lama menjadi no-op. Jika keputusan valid tiba sesudah cutoff sebelum alarm, selesaikan transisi cutoff dan keputusan dalam transaksi yang sama. Rapikan alarm lama setelah commit. Rekonsiliasi saat app dibuka, saat reboot, dan saat izin exact alarm berubah dapat memperbaiki kegagalan pemasangan setelah commit.

## Smart Daily Briefing

1. Pengaturan menyimpan **Briefing pagi** (default nonaktif, 07:00) dan **Review malam** (default nonaktif, 21:00) per perangkat di SharedPreferences `daily_briefing`. Pilihan jam memakai spinner yang sama dengan form tugas. Upgrade dari 1.5.0 tidak menambah notifikasi sampai user mengaktifkannya. Saat salah satu diaktifkan dan notifikasi belum diizinkan, aplikasi meminta `POST_NOTIFICATIONS` dalam konteks itu.
2. Domain `DailyBriefing.nextTrigger` menghitung kemunculan jam lokal berikutnya yang lebih besar dari waktu sekarang pada zona profil pemilik. Celah DST bergeser maju, dan jam yang berulang hanya terpicu sekali. Alarm memakai `setExactAndAllowWhileIdle` jika akses exact tersedia, dan `setAndAllowWhileIdle` jika tidak. Tanpa akses exact, Android dapat menunda briefing hingga sekitar satu jam, sehingga Pengaturan menampilkan ajakan **Izinkan alarm tepat waktu** selama briefing aktif. Dua alarm per hari menjaga konsumsi baterai tetap kecil.
3. Receiver menjadwalkan kemunculan berikutnya sebelum membangun pesan. Pesan tidak dikirim jika briefing nonaktif, tidak ada akun aktif, atau izin, notifikasi aplikasi, maupun channel `daily_briefing` dimatikan. `FocusReceiver` menjadwalkan ulang alarm saat boot, perubahan jam, perubahan zona, dan perubahan izin exact alarm. Aplikasi juga menjadwalkan ulang saat dibuka, sehingga alarm pulih setelah upgrade atau force stop. Channel fokus tidak berubah.
4. Briefing pagi merangkum sesi fokus yang dimulai hari ini (rencana dan yang sudah selesai), total menitnya, dan tugas teratas menurut Priority Ranking Engine beserta deadline. Ketukan membuka **Jadwal** hari ini.
5. Review malam membandingkan sesi `DONE` hari ini dengan sesi yang masih terbuka, serta menghitung tugas yang selesai hari ini. Jika tidak ada sesi tersisa, review menampilkan apresiasi. Ketukan membuka **Statistik** untuk evaluasi dan menyusun ulang jadwal besok. Sesi `CANCELLED` diabaikan.

## Kasus penerimaan Core

1. Periksa bobot, cap, tie, redistribusi, sisa kecil, slot pendek, serta pemecahan fokus dan jeda.
2. Periksa deadline yang jatuh di tengah slot, jadwal tetap bertumpuk, jeda di dua interval berbeda, dan perubahan zona/DST.
3. Periksa extension yang pas dan extension yang harus lanjut setelah kuliah, termasuk overtime yang melewati awal kuliah. Contoh sesi mulai 09:25, cutoff 09:50, kuliah 10:00–11:00, dan user meminta +30 pada 09:52. Rekam 27 menit aktual, jadwalkan lanjutan paling cepat 11:00, dan pertahankan blok kuliah.
4. Periksa dynamic reschedule dengan sesi aktif, histori `DONE`, identitas ganda, serta defisit menjelang deadline.
5. Periksa aksi dan alarm duplikat lintas proses, reboot dengan checkpoint, serta kalkulasi histori setelah reopen.
