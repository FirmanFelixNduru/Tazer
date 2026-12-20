import SwiftUI

/// v2.1.0 strip on Hari Ini: day-mode chip, Lagi Sibuk, Refleksi Mingguan and the Kembalikan banner.
public struct DayToolsStrip: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    let day: CivilDate
    let today: CivilDate
    let openMode: () -> Void
    let openBusy: () -> Void
    let openReview: () -> Void

    public init(day: CivilDate, today: CivilDate, openMode: @escaping () -> Void, openBusy: @escaping () -> Void, openReview: @escaping () -> Void) {
        self.day = day
        self.today = today
        self.openMode = openMode
        self.openBusy = openBusy
        self.openReview = openReview
    }

    private func chip(_ title: String, id: String, filled: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundColor(filled ? neu.accent : neu.ink)
                .padding(.horizontal, 12)
                .frame(minHeight: 44)
                .background(Capsule().fill(neu.recessed))
                .overlay(Capsule().stroke(filled ? neu.accent : neu.outline.opacity(0.5), lineWidth: 1))
        }
        .buttonStyle(.plain)
        .accessibilityLabel(title)
        .accessibilityIdentifier(id)
    }

    public var body: some View {
        let mode = appStore.workspace.dayMode(for: day.epochDay)
        VStack(alignment: .leading, spacing: 6) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    chip("Mode: \(mode.label)", id: "chip-day-mode", filled: true, action: openMode)
                    if day == today {
                        chip("Lagi Sibuk", id: "chip-lagi-sibuk", filled: false, action: openBusy)
                    }
                    chip("Refleksi Mingguan", id: "chip-refleksi", filled: false, action: openReview)
                }
            }
            if let undo = appStore.busyUndo, day == today, undo.epochDay == today.epochDay {
                HStack {
                    Text(undo.moved > 0 ? "Jadwal digeser · \(undo.moved) rutinitas pindah ke besok" : "Jadwal fleksibel digeser")
                        .font(.caption.weight(.medium))
                        .foregroundColor(neu.muted)
                    Spacer()
                    Button("Kembalikan") { appStore.undoBusy() }
                        .font(.caption.weight(.bold))
                        .foregroundColor(neu.accent)
                        .frame(minHeight: 44)
                        .accessibilityIdentifier("btn-kembalikan-sibuk")
                }
            }
        }
    }
}

/// Lagi Sibuk / Jadwal Molor: the four one-tap shifts.
public struct BusySheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss

    public init() {}

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("Lagi Sibuk / Jadwal Molor")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)
                    Text("Rutinitas dan tugas fleksibel bergeser. Jadwal Tetap dan Acara tidak pernah bergeser. Kamu bisa menekan Kembalikan.")
                        .font(.caption)
                        .foregroundColor(neu.muted)
                    ForEach(BusyMode.allCases, id: \.self) { mode in
                        NeuOutlineButton(mode.label, fullWidth: true) {
                            appStore.busyShift(mode)
                            dismiss()
                        }
                        .accessibilityIdentifier("busy-\(mode.rawValue)")
                    }
                }
                .padding(20)
            }
        }
    }
}

/// Preset Hari: choose the mode for this date or as the default.
public struct DayModeSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let day: CivilDate
    @State private var scope = 0

    public init(day: CivilDate) {
        self.day = day
    }

    public var body: some View {
        let current = scope == 0 ? appStore.workspace.dayMode(for: day.epochDay) : (appStore.workspace.defaultDayMode ?? DayMode.default)
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("Preset Hari")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)
                    NeuSegmented(options: ["Hari ini saja", "Semua hari"], selected: scope) { scope = $0 }
                    ForEach(DayMode.allCases, id: \.self) { mode in
                        Button {
                            appStore.setDayMode(epochDay: scope == 0 ? day.epochDay : nil, mode: mode)
                            dismiss()
                        } label: {
                            NeuCard(borderColor: mode == current ? neu.accent : nil, padding: 14) {
                                VStack(alignment: .leading, spacing: 4) {
                                    Text(mode.label).font(.subheadline.weight(.bold)).foregroundColor(neu.ink)
                                    Text(mode.hint).font(.caption).foregroundColor(neu.muted)
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)
                            }
                        }
                        .buttonStyle(.plain)
                        .accessibilityLabel(mode.label)
                        .accessibilityIdentifier("daymode-\(mode.rawValue)")
                    }
                    Text("Data tidak dihapus. Preset hanya mengubah jam aktif, jeda, dan filter rutinitas yang dipakai Auto-Planner.")
                        .font(.caption2)
                        .foregroundColor(neu.muted)
                }
                .padding(20)
            }
        }
    }
}

/// Refleksi Mingguan: the last seven days with the best part of the day and the calibration suggestion.
public struct WeeklyReviewSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu

    public init() {}

    private func line(_ title: String, _ detail: String?) -> some View {
        NeuCard(padding: 14) {
            VStack(alignment: .leading, spacing: 4) {
                Text(title).font(.subheadline.weight(.bold)).foregroundColor(neu.ink)
                if let detail { Text(detail).font(.caption).foregroundColor(neu.muted) }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    private func signed(_ percent: Int) -> String { percent >= 0 ? "+\(percent)" : "\(percent)" }

    public var body: some View {
        let review = appStore.weeklyReview
        let focusMinutes = Int(review.focusMs / 60_000)
        let targetMinutes = Int(review.targetMs / 60_000)
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    Text("Refleksi Mingguan")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)
                    Text("7 hari terakhir").font(.caption).foregroundColor(neu.muted)
                    line("Jam fokus: \(focusMinutes / 60) j \(focusMinutes % 60) m dari target \(targetMinutes / 60) j", "\(review.progressPercent)% tercapai")
                    line("\(review.completedTasks) tugas · \(review.completedRoutines) rutinitas selesai", nil)
                    line(
                        "Jam Produktif Terbaik: \(review.bestPart?.label ?? "belum cukup data")",
                        review.bestPart == nil ? "Selesaikan sesi fokus agar pola muncul." : "Berdasarkan lama sesi fokus nyata."
                    )
                    if let overall = review.overall {
                        line("Estimasi meleset rata-rata \(signed(overall.deviationPercent))%", "Dari \(overall.samples) tugas selesai.")
                        ForEach(review.deviationByCategory, id: \.category) { item in
                            Text("\(item.category): \(signed(item.deviationPercent))% (\(item.samples) tugas)")
                                .font(.caption)
                                .foregroundColor(neu.muted)
                        }
                        let factor = WeeklyReviews.plannerFactor(overall)
                        NeuPrimaryButton("Terapkan faktor \(Int((factor * 100).rounded()))% ke Auto-Planner", fullWidth: true) {
                            appStore.applyCalibration(factor)
                        }
                        .accessibilityIdentifier("btn-terapkan-kalibrasi")
                        if let current = appStore.workspace.calibrationFactor, current != 1.0 {
                            NeuOutlineButton("Matikan kalibrasi (sekarang \(Int((current * 100).rounded()))%)", fullWidth: true) {
                                appStore.applyCalibration(nil)
                            }
                        }
                    } else {
                        Text("Saran Kalibrasi Estimasi muncul setelah 3 tugas selesai pada minggu ini.")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                    }
                }
                .padding(20)
            }
        }
    }
}

/// Settings → Integrasi Kalender: Google Calendar iCal subscription and .ics export guidance.
public struct CalendarIntegrationContent: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @State private var address = ""

    public init() {}

    public var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Google Calendar (gratis)")
                .font(.subheadline.weight(.bold))
                .foregroundColor(neu.ink)
            Text("Langganan: di Google Calendar buka Setelan kalender → Integrasikan kalender → Alamat rahasia dalam format iCal, lalu tempel di sini. Alamat hanya disimpan di Keychain perangkat ini, tidak masuk backup, log, atau cloud.")
                .font(.caption)
                .foregroundColor(neu.muted)
            if appStore.hasCalendarFeed {
                Text(appStore.calendarFeedSyncedAt > 0
                     ? "Tersambung · sinkron terakhir: \(Date(timeIntervalSince1970: Double(appStore.calendarFeedSyncedAt) / 1000).formatted(date: .abbreviated, time: .shortened))"
                     : "Tersambung · belum pernah sinkron")
                    .font(.caption.weight(.semibold))
                    .foregroundColor(neu.accent)
                NeuPrimaryButton("Sinkronkan sekarang", fullWidth: true, disabled: appStore.isSyncingCalendarFeed) {
                    Task { await appStore.syncCalendarFeed(quiet: false) }
                }
                NeuOutlineButton("Hapus langganan", fullWidth: true, destructive: true) {
                    appStore.removeCalendarFeed()
                }
            } else {
                SecureField("Alamat iCal rahasia (https/webcal)", text: $address)
                    .textContentType(.URL)
                    .textInputAutocapitalization(.never)
                    .disableAutocorrection(true)
                    .padding(12)
                    .background(RoundedRectangle(cornerRadius: 12).fill(neu.recessed))
                    .accessibilityIdentifier("field-ical-url")
                NeuPrimaryButton("Simpan & sinkronkan", fullWidth: true, disabled: address.trimmingCharacters(in: .whitespaces).isEmpty) {
                    let pasted = address
                    Task {
                        if await appStore.saveCalendarFeed(pasted) { address = "" }
                    }
                }
            }
            Text("Ekspor ke Google Calendar: di Data & Aplikasi pilih Ekspor .ics, simpan atau bagikan filenya, lalu di calendar.google.com pilih Setelan → Impor & ekspor → Impor.")
                .font(.caption)
                .foregroundColor(neu.muted)
        }
    }
}
