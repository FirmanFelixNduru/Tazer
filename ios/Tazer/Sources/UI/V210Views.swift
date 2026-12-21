import SwiftUI

/// v2.1.1 status rail on Hari Ini: shown only while a Lagi Sibuk shift can be undone; replaces the v2.1.0 chip strip.
public struct DayStatusRail: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    let day: CivilDate
    let today: CivilDate

    public init(day: CivilDate, today: CivilDate) {
        self.day = day
        self.today = today
    }

    public var body: some View {
        if let undo = appStore.busyUndo, day == today, undo.epochDay == today.epochDay {
            HStack(spacing: 8) {
                Text(undo.moved > 0 ? "Jadwal digeser · \(undo.moved) rutinitas pindah ke besok" : "Jadwal fleksibel digeser")
                    .font(.caption.weight(.medium))
                    .foregroundColor(neu.muted)
                Spacer(minLength: 4)
                Button("Kembalikan") { appStore.undoBusy() }
                    .font(.caption.weight(.bold))
                    .foregroundColor(neu.accent)
                    .frame(minWidth: 44, minHeight: 44)
                    .accessibilityIdentifier("btn-kembalikan-sibuk")
            }
            .padding(.leading, 14)
            .padding(.trailing, 4)
            .frame(minHeight: 44)
            .background(RoundedRectangle(cornerRadius: 14, style: .continuous).fill(neu.recessed))
            .overlay(RoundedRectangle(cornerRadius: 14, style: .continuous).stroke(neu.outline.opacity(0.4), lineWidth: 1))
            // v2.2.0: the Kembalikan rail eases in from above and out again.
            .transition(.move(edge: .top).combined(with: .opacity))
        }
    }
}

/// True when the Atur Hari chevron shows its indicator dot: a non-default mode for `day` or an undoable shift.
@MainActor public func dayControlActive(_ appStore: AppStore, day: CivilDate, today: CivilDate) -> Bool {
    if appStore.workspace.dayMode(for: day.epochDay) != DayMode.default { return true }
    if let undo = appStore.busyUndo, day == today, undo.epochDay == today.epochDay { return true }
    return false
}

/// v2.1.1 single entry for the day controls: `[Atur Ulang | chevron]` on today, a lone `Atur Hari` pill on other dates.
public struct DayControlPill: View {
    @Environment(\.neu) private var neu
    let showReschedule: Bool
    let active: Bool
    let reschedule: () -> Void
    let open: () -> Void

    public init(showReschedule: Bool, active: Bool, reschedule: @escaping () -> Void, open: @escaping () -> Void) {
        self.showReschedule = showReschedule
        self.active = active
        self.reschedule = reschedule
        self.open = open
    }

    public var body: some View {
        HStack(spacing: 0) {
            if showReschedule {
                Button(action: reschedule) {
                    HStack(spacing: 6) {
                        Image(systemName: "arrow.triangle.2.circlepath").font(.caption.weight(.semibold))
                        Text("Atur Ulang").font(.caption.weight(.semibold))
                    }
                    .padding(.leading, 14)
                    .padding(.trailing, 12)
                    .frame(minHeight: 44)
                }
                .accessibilityLabel("Atur Ulang jadwal hari ini")
                .accessibilityIdentifier("btn-atur-ulang")
                Rectangle().fill(neu.onFill.opacity(0.4)).frame(width: 1, height: 24)
            }
            Button(action: open) {
                HStack(spacing: 4) {
                    if !showReschedule { Text("Atur Hari").font(.caption.weight(.semibold)) }
                    Image(systemName: "chevron.down").font(.caption.weight(.bold))
                    if active {
                        Circle()
                            .fill(Color(red: 1.0, green: 0.784, blue: 0.341))
                            .frame(width: 8, height: 8)
                            .overlay(Circle().stroke(neu.fill, lineWidth: 1))
                    }
                }
                .padding(.horizontal, showReschedule ? 10 : 14)
                .frame(minWidth: 44, minHeight: 44)
            }
            .accessibilityLabel("Atur Hari")
            .accessibilityValue(active ? "Mode atau geseran aktif" : "")
            .accessibilityIdentifier("btn-atur-hari")
        }
        .foregroundColor(neu.onFill)
        .background(Capsule().fill(neu.fill))
        .shadow(color: neu.shade.opacity(0.6), radius: 4, x: 2, y: 2)
    }
}

/// Subtitle under the day title: the mode in accent when it is not the default, tapping opens Atur Hari.
public struct DayCaption: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    let day: CivilDate
    let blocks: Int
    let buffer: Int
    let open: () -> Void

    public init(day: CivilDate, blocks: Int, buffer: Int, open: @escaping () -> Void) {
        self.day = day
        self.blocks = blocks
        self.buffer = buffer
        self.open = open
    }

    public var body: some View {
        let mode = appStore.workspace.dayMode(for: day.epochDay)
        Button(action: open) {
            (Text(mode.label)
                .fontWeight(.semibold)
                .foregroundColor(mode == DayMode.default ? neu.muted : neu.accent)
             + Text(" · \(blocks) blok · jeda \(buffer) mnt").foregroundColor(neu.muted))
                .font(.caption)
                .multilineTextAlignment(.leading)
                .lineLimit(2)
                .frame(minHeight: 44, alignment: .leading)
        }
        .buttonStyle(TzPressStyle())
        .accessibilityLabel("Atur Hari. Mode \(mode.label), \(blocks) blok, jeda \(buffer) menit")
        .accessibilityIdentifier("chip-day-mode")
    }
}

/// Mode list with its Hari ini saja / Semua hari scope; shared by Atur Hari and the Settings preset sheet.
private struct DayModeChoices: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let day: CivilDate
    @State private var scope = 0

    var body: some View {
        let current = scope == 0 ? appStore.workspace.dayMode(for: day.epochDay) : (appStore.workspace.defaultDayMode ?? DayMode.default)
        VStack(alignment: .leading, spacing: 12) {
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
                .buttonStyle(TzPressStyle())
                .accessibilityLabel(mode.label)
                .accessibilityIdentifier("daymode-\(mode.rawValue)")
            }
            Text("Data tidak dihapus. Preset hanya mengubah jam aktif, jeda, dan filter rutinitas yang dipakai Auto-Planner.")
                .font(.caption2)
                .foregroundColor(neu.muted)
        }
    }
}

/// v2.1.1 Atur Hari: Lagi Sibuk (four one-tap shifts, today only) above the day Mode list, in one sheet.
public struct AturHariSheet: View {
    @EnvironmentObject private var appStore: AppStore
    @Environment(\.neu) private var neu
    @Environment(\.dismiss) private var dismiss
    let day: CivilDate
    let today: CivilDate

    public init(day: CivilDate, today: CivilDate) {
        self.day = day
        self.today = today
    }

    private func shortLabel(_ mode: BusyMode) -> String {
        switch mode {
        case .plus15: return "+15"
        case .plus30: return "+30"
        case .plus60: return "+60"
        case .restOfDay: return "Sisa hari"
        }
    }

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("Atur Hari")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)
                        .accessibilityAddTraits(.isHeader)
                    if day == today {
                        Text("Lagi Sibuk · geser jadwal molor")
                            .font(.subheadline.weight(.bold))
                            .foregroundColor(neu.ink)
                            .accessibilityAddTraits(.isHeader)
                        Text("Rutinitas dan tugas fleksibel bergeser. Jadwal Tetap dan Acara tidak pernah bergeser. Kamu bisa menekan Kembalikan.")
                            .font(.caption)
                            .foregroundColor(neu.muted)
                        HStack(spacing: 8) {
                            ForEach(BusyMode.allCases, id: \.self) { mode in
                                Button {
                                    appStore.busyShift(mode)
                                    dismiss()
                                } label: {
                                    NeuCard(cornerRadius: 16, padding: 10) {
                                        Text(shortLabel(mode))
                                            .font(.subheadline.weight(.semibold))
                                            .foregroundColor(neu.ink)
                                            .multilineTextAlignment(.center)
                                            .frame(maxWidth: .infinity, minHeight: 36)
                                    }
                                }
                                .buttonStyle(TzPressStyle())
                                .accessibilityLabel("Lagi Sibuk, \(mode.label)")
                                .accessibilityIdentifier("busy-\(mode.rawValue)")
                            }
                        }
                    }
                    Text("Mode hari")
                        .font(.subheadline.weight(.bold))
                        .foregroundColor(neu.ink)
                        .accessibilityAddTraits(.isHeader)
                    DayModeChoices(day: day)
                }
                .padding(20)
            }
        }
    }
}

/// Preset Hari from Pengaturan: choose the mode for this date or as the default.
public struct DayModeSheet: View {
    @Environment(\.neu) private var neu
    let day: CivilDate

    public init(day: CivilDate) {
        self.day = day
    }

    public var body: some View {
        ZStack {
            neu.canvas.ignoresSafeArea()
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("Preset Hari")
                        .font(.title3.weight(.bold))
                        .foregroundColor(neu.ink)
                    DayModeChoices(day: day)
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
