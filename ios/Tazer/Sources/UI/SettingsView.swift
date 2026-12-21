import SwiftUI
import UniformTypeIdentifiers
import UserNotifications

private struct TextExportDocument: FileDocument {
    static var readableContentTypes: [UTType] { [.json, .plainText] }
    var text: String

    init(text: String) { self.text = text }

    init(configuration: ReadConfiguration) throws {
        if let data = configuration.file.regularFileContents,
           let str = String(data: data, encoding: .utf8) {
            self.text = str
        } else {
            self.text = ""
        }
    }

    func fileWrapper(configuration: WriteConfiguration) throws -> FileWrapper {
        FileWrapper(regularFileWithContents: Data(text.utf8))
    }
}

public struct SettingsView: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.openURL) private var openURL

    // All 5 groups start collapsed on launch (matches UI_NEUMORPHIC_SPEC v2.0.1)
    @State private var openGroup: Int? = nil
    @AppStorage(TzHaptics.key) private var hapticsOn = true
    @State private var showSettingsModeSheet = false

    // Notification states
    @State private var notifStatus: UNAuthorizationStatus = .notDetermined
    @State private var customLeadText: String = ""
    @State private var showCustomLead = false
    @State private var customIntervalText: String = ""
    @State private var showCustomInterval = false

    // Focus & active hours states
    @State private var customWorkText: String = "50"
    @State private var customBreakText: String = "10"

    // Cloud login states
    @State private var emailInput = ""
    @State private var passwordInput = ""

    // Backup & ICS export/import states
    @State private var exportDoc: TextExportDocument? = nil
    @State private var exportContentType: UTType = .json
    @State private var exportFileName: String = "tazer-backup.json"
    @State private var showExporter = false
    @State private var showBackupImporter = false
    @State private var showIcsImporter = false

    public init() {}

    public var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                // Group 1: Tampilan & Tema
                accordionCard(
                    index: 0,
                    icon: "paintpalette.fill",
                    title: "Tampilan & Tema",
                    summary: "\(appStore.displayPrefs.themeMode.label) · Aksen \(appStore.displayPrefs.accent.label)"
                ) {
                    VStack(alignment: .leading, spacing: 14) {
                        Text("Mode Tema")
                            .font(.caption.weight(.bold))
                            .foregroundColor(neu.muted)
                        NeuSegmented(
                            options: TazerThemeMode.allCases.map(\.label),
                            selected: TazerThemeMode.allCases.firstIndex(of: appStore.displayPrefs.themeMode) ?? 2
                        ) { idx in
                            appStore.setThemeMode(TazerThemeMode.allCases[idx])
                        }

                        Text("Warna Aksen")
                            .font(.caption.weight(.bold))
                            .foregroundColor(neu.muted)
                            .padding(.top, 4)

                        HStack(spacing: 8) {
                            ForEach(TazerAccent.allCases, id: \.self) { accent in
                                let selected = appStore.displayPrefs.accent == accent
                                let fillHex = neu.isDark ? accent.darkFillHex : accent.lightHex
                                Button {
                                    appStore.setAccent(accent)
                                } label: {
                                    VStack(spacing: 5) {
                                        ZStack {
                                            Circle()
                                                .fill(Color(hex: fillHex))
                                                .frame(width: 36, height: 36)
                                                .overlay(
                                                    Circle().stroke(selected ? neu.ink : neu.outline, lineWidth: selected ? 2.5 : 1)
                                                )
                                            if selected {
                                                Image(systemName: "checkmark")
                                                    .font(.caption.weight(.bold))
                                                    .foregroundColor(.white)
                                            }
                                        }
                                        Text(accent.label)
                                            .font(.caption2.weight(selected ? .bold : .medium))
                                            .foregroundColor(neu.ink)
                                    }
                                    .frame(maxWidth: .infinity)
                                }
                                .buttonStyle(.plain)
                                .accessibilityLabel("Warna aksen \(accent.label)")
                            }
                        }

                        // v2.2.0: haptics on by default; animation follows the system Reduce Motion setting.
                        Toggle(isOn: $hapticsOn) {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("Haptic")
                                    .font(.subheadline.weight(.semibold))
                                    .foregroundColor(neu.ink)
                                Text("Getaran halus saat menekan dan menyelesaikan. Animasi ikut setelan Reduce Motion sistem.")
                                    .font(.caption2)
                                    .foregroundColor(neu.muted)
                            }
                        }
                        .accessibilityIdentifier("toggle-haptic")
                        .padding(.top, 6)
                    }
                }

                // Group 2: Notifikasi & Pengingat
                accordionCard(
                    index: 1,
                    icon: "bell.badge.fill",
                    title: "Notifikasi & Pengingat",
                    summary: appStore.workspace.reminderSettings.summary
                ) {
                    reminderGroupContent
                }

                // Group 3: Fokus & Jam Kerja
                accordionCard(
                    index: 2,
                    icon: "clock.badge.checkmark.fill",
                    title: "Fokus & Jam Kerja",
                    summary: "Aktif \(formatMinuteClock(appStore.workspace.profile.activeStartMinute))–\(formatMinuteClock(appStore.workspace.profile.activeEndMinute)) · Jeda \(appStore.workspace.bufferMinutes) mnt"
                ) {
                    focusAndHoursContent
                }

                // Group 4: Akun & Cloud Sync
                accordionCard(
                    index: 3,
                    icon: "icloud.fill",
                    title: "Akun & Cloud Sync",
                    summary: appStore.cloudTokens != nil
                        ? (appStore.cloudTokens?.email ?? "Terhubung Cloud")
                        : "Mode Lokal (Offline-First)"
                ) {
                    cloudAccountContent
                }

                // Group 5: Data & Aplikasi
                accordionCard(
                    index: 4,
                    icon: "externaldrive.fill",
                    title: "Data & Aplikasi",
                    summary: "Backup JSON · .ics · Tazer iOS v2.2.3"
                ) {
                    dataAndAppContent
                }

                // Group 6: Integrasi Kalender (v2.1.0)
                accordionCard(
                    index: 5,
                    icon: "calendar.badge.plus",
                    title: "Integrasi Kalender",
                    summary: appStore.hasCalendarFeed ? "Google Calendar tersambung" : "Google Calendar belum tersambung"
                ) {
                    CalendarIntegrationContent()
                }

                // Group 7: Preset Hari & Refleksi (v2.1.0)
                accordionCard(
                    index: 6,
                    icon: "slider.horizontal.3",
                    title: "Preset Hari",
                    summary: "Default: \((appStore.workspace.defaultDayMode ?? DayMode.default).label)"
                ) {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Preset Hari default mengatur jam aktif, jeda, dan filter rutinitas untuk semua hari tanpa pilihan sendiri.")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                        NeuOutlineButton("Pilih preset hari", fullWidth: true) { showSettingsModeSheet = true }
                    }
                }
            }
            .padding(.horizontal, 18)
            .padding(.top, 4)
            .padding(.bottom, 60)
        }
        .sheet(isPresented: $showSettingsModeSheet) {
            DayModeSheet(day: appStore.today)
                .environmentObject(appStore)
                .environment(\.neu, neu)
                .presentationDetents([.medium, .large])
        }
        .task {
            notifStatus = await NotificationManager.shared.authorizationStatus()
            customWorkText = "\(appStore.workspace.focusPreset.customWorkMinutes)"
            customBreakText = "\(appStore.workspace.focusPreset.customBreakMinutes)"
        }
        .onDisappear {
            SoundPlayer.shared.stop()
        }
        .fileExporter(
            isPresented: $showExporter,
            document: exportDoc,
            contentType: exportContentType,
            defaultFilename: exportFileName
        ) { result in
            if case .success = result {
                appStore.showToast("File berhasil diekspor.")
            }
        }
        .fileImporter(
            isPresented: $showBackupImporter,
            allowedContentTypes: [.json],
            allowsMultipleSelection: false
        ) { result in
            if case .success(let urls) = result, let url = urls.first {
                let accessed = url.startAccessingSecurityScopedResource()
                defer { if accessed { url.stopAccessingSecurityScopedResource() } }
                if let text = try? String(contentsOf: url, encoding: .utf8) {
                    do {
                        _ = try appStore.importBackupJSON(text)
                    } catch {
                        appStore.showToast(error.localizedDescription)
                    }
                }
            }
        }
        .fileImporter(
            isPresented: $showIcsImporter,
            allowedContentTypes: [UTType(filenameExtension: "ics") ?? .plainText, .plainText],
            allowsMultipleSelection: false
        ) { result in
            if case .success(let urls) = result, let url = urls.first {
                let accessed = url.startAccessingSecurityScopedResource()
                defer { if accessed { url.stopAccessingSecurityScopedResource() } }
                if let text = try? String(contentsOf: url, encoding: .utf8) {
                    _ = appStore.importICS(text)
                }
            }
        }
    }

    // MARK: - Accordion Wrapper

    private func accordionCard<Content: View>(
        index: Int,
        icon: String,
        title: String,
        summary: String,
        @ViewBuilder content: @escaping () -> Content
    ) -> some View {
        let isOpen = openGroup == index
        return NeuCard(cornerRadius: 20, padding: 14) {
            VStack(alignment: .leading, spacing: 0) {
                Button {
                    TzMotion.with(TzMotion.spatial) {
                        openGroup = isOpen ? nil : index
                    }
                } label: {
                    HStack(spacing: 12) {
                        Image(systemName: icon)
                            .font(.system(size: 17, weight: .semibold))
                            .foregroundColor(neu.accent)
                            .frame(width: 40, height: 40)
                            .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(neu.primaryContainer))
                        VStack(alignment: .leading, spacing: 2) {
                            Text(title)
                                .font(.subheadline.weight(.bold))
                                .foregroundColor(neu.ink)
                            Text(summary)
                                .font(.caption)
                                .foregroundColor(neu.muted)
                                .lineLimit(1)
                        }
                        Spacer()
                        Image(systemName: "chevron.down")
                            .font(.caption.weight(.bold))
                            .foregroundColor(neu.muted)
                            .rotationEffect(.degrees(isOpen ? 180 : 0))
                    }
                    .frame(minHeight: 46)
                }
                .buttonStyle(.plain)
                .accessibilityIdentifier("settings-group-\(index)")

                if isOpen {
                    Divider()
                        .background(neu.outline.opacity(0.3))
                        .padding(.vertical, 12)
                    content()
                }
            }
        }
    }

    // MARK: - Group 2: Notifikasi & Pengingat

    private var reminderGroupContent: some View {
        let rem = appStore.workspace.reminderSettings
        return VStack(alignment: .leading, spacing: 12) {
            Toggle(isOn: Binding(
                get: { rem.enabled },
                set: { newVal in
                    var updated = rem
                    updated.enabled = newVal
                    appStore.saveReminderSettings(updated)
                    if newVal {
                        Task {
                            _ = await NotificationManager.shared.requestAuthorization()
                            notifStatus = await NotificationManager.shared.authorizationStatus()
                        }
                    }
                }
            )) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Pengingat berkala")
                        .font(.subheadline.weight(.semibold))
                        .foregroundColor(neu.ink)
                    Text("Untuk rutinitas, acara, jadwal tetap, dan tugas.")
                        .font(.caption2)
                        .foregroundColor(neu.muted)
                }
            }
            .tint(neu.accent)

            if rem.enabled && notifStatus == .denied {
                Text("Izin notifikasi iOS belum aktif. Aktifkan di Pengaturan iPhone agar pengingat berbunyi.")
                    .font(.caption)
                    .foregroundColor(neu.error)
            }

            // Mulai ingatkan
            VStack(alignment: .leading, spacing: 6) {
                Text("Mulai ingatkan")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                Menu {
                    ForEach(ReminderSchedule.leadPresets, id: \.self) { m in
                        Button("\(m) menit sebelumnya") {
                            showCustomLead = false
                            var u = rem; u.leadMinutes = m
                            appStore.saveReminderSettings(u)
                        }
                    }
                    Button("Kustom (1–180 menit)...") {
                        customLeadText = "\(rem.leadMinutes)"
                        showCustomLead = true
                    }
                } label: {
                    dropdownLabel("\(rem.leadMinutes) menit sebelumnya")
                }
                if showCustomLead {
                    HStack(spacing: 8) {
                        TextField("1–180 menit", text: $customLeadText)
                            .keyboardType(.numberPad)
                            .padding(10)
                            .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                        NeuPrimaryButton("Terapkan", compact: true) {
                            if let val = ReminderSchedule.parseMinutes(customLeadText) {
                                var u = rem; u.leadMinutes = val
                                appStore.saveReminderSettings(u)
                                showCustomLead = false
                            }
                        }
                    }
                }
            }

            // Interval pengingat (including Never!)
            VStack(alignment: .leading, spacing: 6) {
                Text("Interval pengingat")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                Menu {
                    Button("Never (Sekali saja / Tidak berulang)") {
                        showCustomInterval = false
                        var u = rem; u.intervalMinutes = ReminderSchedule.never
                        appStore.saveReminderSettings(u)
                    }
                    ForEach(ReminderSchedule.intervalPresets, id: \.self) { m in
                        Button("Setiap \(m) menit") {
                            showCustomInterval = false
                            var u = rem; u.intervalMinutes = m
                            appStore.saveReminderSettings(u)
                        }
                    }
                    Button("Kustom (1–180 menit)...") {
                        customIntervalText = rem.isNever ? "10" : "\(rem.intervalMinutes)"
                        showCustomInterval = true
                    }
                } label: {
                    dropdownLabel(rem.isNever ? "Never (Sekali saja / Tidak berulang)" : "Setiap \(rem.intervalMinutes) menit")
                }

                if showCustomInterval {
                    HStack(spacing: 8) {
                        TextField("1–180 menit", text: $customIntervalText)
                            .keyboardType(.numberPad)
                            .padding(10)
                            .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                        NeuPrimaryButton("Terapkan", compact: true) {
                            if let val = ReminderSchedule.parseMinutes(customIntervalText) {
                                var u = rem; u.intervalMinutes = val
                                appStore.saveReminderSettings(u)
                                showCustomInterval = false
                            }
                        }
                    }
                }
            }

            Text(rem.isNever
                 ? "Mode Never: hanya berbunyi 1x, \(rem.leadMinutes) menit sebelum kegiatan, tanpa pengulangan."
                 : "Mulai \(rem.leadMinutes) menit sebelum kegiatan, lalu tetap berbunyi setiap \(rem.intervalMinutes) menit melewati jam mulai sampai Mulai Sesi, Selesai, atau Geser (batas aman 2 jam setelah blok berakhir / tengah malam).")
                .font(.caption2)
                .foregroundColor(neu.muted)

            // Variasi bunyi notifikasi (6 options) + ▶ Tes button
            VStack(alignment: .leading, spacing: 6) {
                Text("Variasi bunyi notifikasi (6 pilihan)")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                HStack(spacing: 8) {
                    Menu {
                        ForEach(ReminderSound.allCases, id: \.self) { snd in
                            Button(snd.label) {
                                var u = rem; u.sound = snd
                                appStore.saveReminderSettings(u)
                            }
                        }
                    } label: {
                        dropdownLabel(rem.sound.label)
                    }

                    NeuPrimaryButton("▶ Tes", compact: true) {
                        SoundPlayer.shared.playPreview(rem.sound)
                    }
                    .accessibilityLabel("Putar contoh \(rem.sound.label)")
                }
            }

            Divider().padding(.vertical, 2)
            briefingSection
        }
    }

    // MARK: Smart Daily Briefing (pagi & malam)

    private var briefingSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Smart Daily Briefing")
                .font(.subheadline.weight(.bold))
                .foregroundColor(neu.ink)
            Text("Ringkasan jadwal setiap pagi dan evaluasi setiap malam lewat notifikasi.")
                .font(.caption2)
                .foregroundColor(neu.muted)
            briefingRow(
                title: "Briefing pagi",
                subtitle: "Sesi fokus hari ini, total jam kerja, dan prioritas #1.",
                kind: .morning
            )
            briefingRow(
                title: "Review malam",
                subtitle: "Sesi selesai dan yang tersisa, untuk menyusun jadwal besok.",
                kind: .evening
            )
        }
    }

    private func briefingRow(title: String, subtitle: String, kind: BriefingKind) -> some View {
        let settings = appStore.briefingSettings
        let enabled = settings.enabled(kind)
        return VStack(alignment: .leading, spacing: 6) {
            Toggle(isOn: Binding(
                get: { enabled },
                set: { on in
                    var next = appStore.briefingSettings
                    if kind == .morning { next.morningEnabled = on } else { next.eveningEnabled = on }
                    appStore.saveBriefingSettings(next)
                }
            )) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.subheadline.weight(.semibold)).foregroundColor(neu.ink)
                    Text(subtitle).font(.caption2).foregroundColor(neu.muted)
                }
            }
            .tint(neu.accent)
            .accessibilityIdentifier("briefing-toggle-\(kind.rawValue)")
            if enabled {
                DatePicker(
                    "Jam \(title.lowercased())",
                    selection: Binding(
                        get: { Self.date(forMinute: settings.minute(kind)) },
                        set: { date in
                            var next = appStore.briefingSettings
                            let minute = Self.minute(of: date)
                            if kind == .morning { next.morningMinute = minute } else { next.eveningMinute = minute }
                            appStore.saveBriefingSettings(next)
                        }
                    ),
                    displayedComponents: .hourAndMinute
                )
                .font(.caption.weight(.semibold))
                .foregroundColor(neu.ink)
            }
        }
    }

    private static func date(forMinute minute: Int) -> Date {
        var comps = Calendar.current.dateComponents([.year, .month, .day], from: Date())
        comps.hour = minute / 60
        comps.minute = minute % 60
        return Calendar.current.date(from: comps) ?? Date()
    }

    private static func minute(of date: Date) -> Int {
        let comps = Calendar.current.dateComponents([.hour, .minute], from: date)
        return (comps.hour ?? 0) * 60 + (comps.minute ?? 0)
    }

    // MARK: - Group 3: Fokus & Jam Kerja

    private var focusAndHoursContent: some View {
        let profile = appStore.workspace.profile
        let preset = appStore.workspace.focusPreset
        return VStack(alignment: .leading, spacing: 14) {
            // Transition Buffer
            VStack(alignment: .leading, spacing: 6) {
                Text("Jeda antar-blok (transisi): \(appStore.workspace.bufferMinutes) menit")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 6) {
                        ForEach(DailyPlanner.bufferPresets, id: \.self) { m in
                            let active = appStore.workspace.bufferMinutes == m
                            Button {
                                appStore.saveBufferMinutes(m)
                            } label: {
                                Text("\(m) m")
                                    .font(.caption.weight(.semibold))
                                    .foregroundColor(active ? neu.onFill : neu.ink)
                                    .padding(.horizontal, 11)
                                    .padding(.vertical, 7)
                                    .background(Capsule().fill(active ? neu.fill : neu.recessed))
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }

            // Active hours
            VStack(alignment: .leading, spacing: 8) {
                Text("Jam aktif harian")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                HStack(spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Mulai").font(.caption2).foregroundColor(neu.muted)
                        Stepper(formatMinuteClock(profile.activeStartMinute), value: Binding(
                            get: { profile.activeStartMinute },
                            set: { appStore.saveActiveHours(startMinute: $0, endMinute: max($0 + 60, profile.activeEndMinute)) }
                        ), in: 0...1320, step: 30)
                        .font(.subheadline.weight(.semibold).monospacedDigit())
                    }
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Selesai").font(.caption2).foregroundColor(neu.muted)
                        Stepper(formatMinuteClock(profile.activeEndMinute), value: Binding(
                            get: { profile.activeEndMinute },
                            set: { appStore.saveActiveHours(startMinute: min(profile.activeStartMinute, $0 - 60), endMinute: $0) }
                        ), in: 60...1440, step: 30)
                        .font(.subheadline.weight(.semibold).monospacedDigit())
                    }
                }
            }

            // Focus Preset
            VStack(alignment: .leading, spacing: 8) {
                Text("Preset Timer Fokus")
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.muted)
                NeuSegmented(
                    options: ["Deep Work", "Pomodoro", "Kustom"],
                    selected: FocusPresetMode.allCases.firstIndex(of: preset.mode) ?? 0
                ) { idx in
                    let mode = FocusPresetMode.allCases[idx]
                    appStore.saveFocusPreset(FocusPreset(mode: mode, customWorkMinutes: preset.customWorkMinutes, customBreakMinutes: preset.customBreakMinutes))
                }

                if preset.mode == .custom {
                    HStack(spacing: 8) {
                        TextField("Fokus (15–120)", text: $customWorkText)
                            .keyboardType(.numberPad)
                            .padding(8)
                            .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                        TextField("Jeda (1–30)", text: $customBreakText)
                            .keyboardType(.numberPad)
                            .padding(8)
                            .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                        NeuPrimaryButton("Simpan", compact: true) {
                            let w = Int(customWorkText) ?? 50
                            let b = Int(customBreakText) ?? 10
                            appStore.saveFocusPreset(FocusPreset(mode: .custom, customWorkMinutes: w, customBreakMinutes: b))
                        }
                    }
                }
            }
        }
    }

    // MARK: - Group 4: Akun & Cloud Sync

    private var cloudAccountContent: some View {
        VStack(alignment: .leading, spacing: 12) {
            if let tokens = appStore.cloudTokens {
                Text("Masuk sebagai: \(tokens.email ?? tokens.uid)")
                    .font(.subheadline.weight(.semibold))
                    .foregroundColor(neu.ink)
                if let sub = appStore.subscription {
                    Text("Tier: \(sub.tier.rawValue) · Kuota AI: \(sub.remaining)/\(sub.monthlyLimit)")
                        .font(.caption)
                        .foregroundColor(neu.muted)
                }
                HStack(spacing: 10) {
                    NeuPrimaryButton(appStore.isSyncing ? "Menyinkronkan..." : "Sinkronkan", systemImage: "arrow.triangle.2.circlepath", fullWidth: true, disabled: appStore.isSyncing) {
                        Task { await appStore.syncNow() }
                    }
                    NeuOutlineButton("Keluar", fullWidth: true, destructive: true) {
                        appStore.signOutCloud()
                    }
                }
            } else {
                Text("Saat ini menggunakan Mode Lokal (offline-first, UID tazer-local-guest). Semua fitur penjadwalan, pengingat, backup JSON, dan .ics bekerja penuh tanpa akun.")
                    .font(.caption)
                    .foregroundColor(neu.muted)

                if appStore.cloud.config.isConfigured {
                    TextField("Email akun Supabase", text: $emailInput)
                        .textInputAutocapitalization(.never)
                        .keyboardType(.emailAddress)
                        .padding(11)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    SecureField("Kata sandi", text: $passwordInput)
                        .padding(11)
                        .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    NeuPrimaryButton(appStore.isSyncing ? "Masuk..." : "Masuk Cloud Sync", fullWidth: true, disabled: appStore.isSyncing || emailInput.isEmpty || passwordInput.isEmpty) {
                        Task { await appStore.signInCloud(email: emailInput, password: passwordInput) }
                    }
                } else {
                    Text("Endpoint publik Supabase/Cloudflare belum disuntikkan pada build sideload ini. Build tetap 100% fungsional secara offline-first.")
                        .font(.caption2)
                        .foregroundColor(neu.muted)
                        .padding(10)
                        .background(RoundedRectangle(cornerRadius: 10).fill(neu.recessed))
                }
            }

            if let note = appStore.cloudStatusNote {
                Text(note)
                    .font(.caption)
                    .foregroundColor(neu.accent)
            }
        }
    }

    // MARK: - Group 5: Data & Aplikasi

    private var dataAndAppContent: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 10) {
                NeuPrimaryButton("Ekspor Backup JSON", systemImage: "square.and.arrow.up", fullWidth: true, compact: true) {
                    if let json = try? appStore.exportBackupJSON() {
                        exportDoc = TextExportDocument(text: json)
                        exportContentType = .json
                        exportFileName = "tazer-backup-\(appStore.today.isoString).json"
                        showExporter = true
                    }
                }
                NeuOutlineButton("Impor JSON", fullWidth: true) {
                    showBackupImporter = true
                }
            }

            HStack(spacing: 10) {
                NeuPrimaryButton("Ekspor .ics", systemImage: "calendar.badge.plus", fullWidth: true, compact: true) {
                    let ics = appStore.exportICS()
                    exportDoc = TextExportDocument(text: ics)
                    exportContentType = .plainText
                    exportFileName = "tazer-jadwal-\(appStore.today.isoString).ics"
                    showExporter = true
                }
                NeuOutlineButton("Impor .ics", fullWidth: true) {
                    showIcsImporter = true
                }
            }

            Divider().padding(.vertical, 4)

            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Tazer iOS v2.1.0 (Sideload Rp 0)")
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(neu.ink)
                    Text("iOS 16+ · SideStore / AltStore / Sideloadly")
                        .font(.caption2)
                        .foregroundColor(neu.muted)
                }
                Spacer()
                NeuPrimaryButton(appStore.isCheckingUpdate ? "Memeriksa..." : "Cek Update", compact: true, disabled: appStore.isCheckingUpdate) {
                    Task { await appStore.checkForUpdate() }
                }
            }

            if let update = appStore.availableUpdate {
                VStack(alignment: .leading, spacing: 6) {
                    Text("Versi baru tersedia: v\(update.version)")
                        .font(.caption.weight(.bold))
                        .foregroundColor(neu.accent)
                    if !update.notes.isEmpty {
                        Text(update.notes)
                            .font(.caption2)
                            .foregroundColor(neu.muted)
                            .lineLimit(4)
                    }
                    if let url = URL(string: update.releasePageURL) {
                        Button("Buka GitHub Releases") { openURL(url) }
                            .font(.caption.weight(.bold))
                            .foregroundColor(neu.accent)
                    }
                }
                .padding(10)
                .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
            }
        }
    }

    private func dropdownLabel(_ text: String) -> some View {
        HStack {
            Text(text)
                .font(.subheadline.weight(.medium))
                .foregroundColor(neu.ink)
                .lineLimit(1)
            Spacer()
            Image(systemName: "chevron.down")
                .font(.caption.weight(.bold))
                .foregroundColor(neu.accent)
        }
        .padding(.horizontal, 12)
        .frame(height: 44)
        .background(RoundedRectangle(cornerRadius: 12, style: .continuous).fill(neu.recessed))
        .overlay(RoundedRectangle(cornerRadius: 12, style: .continuous).stroke(neu.outline.opacity(0.5), lineWidth: 1))
    }
}
