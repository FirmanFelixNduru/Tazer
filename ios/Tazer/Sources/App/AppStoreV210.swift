import Foundation

/// What Kembalikan restores after Lagi Sibuk: both dates' adjustments and the focus hold of the profile.
public struct BusyUndo: Equatable, Sendable {
    public let epochDay: Int64
    public let today: DayAdjustments
    public let tomorrow: DayAdjustments
    public let previousBusyUntil: Int64?
    public let moved: Int
}

// v2.1.0: Lagi Sibuk, Preset Hari, Saran Kalibrasi and the Google Calendar feed.
extension AppStore {
    // MARK: - Lagi Sibuk / Jadwal Molor

    public func busyShift(_ mode: BusyMode) {
        let dayKey = today.epochDay
        let previousToday = workspace.adjustments(for: dayKey)
        let previousTomorrow = workspace.adjustments(for: dayKey + 1)
        let params = workspace.dayModeParams(for: dayKey)
        let outcome = BusyShift.apply(
            mode: mode,
            day: today,
            nowMinute: nowMinute,
            activeEndMinute: params.activeEndMinute,
            rules: workspace.fixedSchedules.map(\.asRule),
            events: workspace.events.map(\.asSpec),
            routines: workspace.routines.map(\.asSpec),
            bufferMinutes: params.bufferMinutes,
            today: previousToday,
            tomorrow: previousTomorrow
        )
        busyUndo = BusyUndo(
            epochDay: dayKey,
            today: previousToday,
            tomorrow: previousTomorrow,
            previousBusyUntil: workspace.profile.busyUntilAt,
            moved: outcome.movedToTomorrow.count
        )
        workspace.dayAdjustments[dayKey] = outcome.today
        workspace.dayAdjustments[dayKey + 1] = outcome.tomorrow
        workspace.profile.busyUntilAt = outcome.busyUntilMinute >= 1440
            ? today.addingDays(1).startOfDayMs(timeZone: timeZone)
            : today.epochMs(atLocalMinute: outcome.busyUntilMinute, timeZone: timeZone)
        if let active = activeFocusSession {
            stopFocusSession(sessionId: active.id)
        }
        replanAndPersist()
        showToast(outcome.movedToTomorrow.isEmpty
            ? "Jadwal fleksibel digeser. Jadwal Tetap dan Acara tetap di tempatnya."
            : "Jadwal digeser; \(outcome.movedToTomorrow.count) rutinitas pindah ke besok.")
    }

    public func undoBusy() {
        guard let undo = busyUndo else { return }
        workspace.dayAdjustments[undo.epochDay] = undo.today
        workspace.dayAdjustments[undo.epochDay + 1] = undo.tomorrow
        workspace.profile.busyUntilAt = undo.previousBusyUntil
        busyUndo = nil
        replanAndPersist()
        showToast("Jadwal dikembalikan seperti sebelum Lagi Sibuk.")
    }

    public func dismissBusyUndo() {
        busyUndo = nil
    }

    // MARK: - Preset Hari

    /// `epochDay` nil sets the default mode; otherwise only that date. Nothing is deleted.
    public func setDayMode(epochDay: Int64?, mode: DayMode) {
        if let epochDay {
            var adj = workspace.adjustments(for: epochDay)
            adj.mode = mode
            workspace.dayAdjustments[epochDay] = adj
        } else {
            workspace.defaultDayMode = mode
        }
        replanAndPersist()
        showToast("Preset hari: \(mode.label).")
    }

    // MARK: - Refleksi Mingguan

    public var weeklyReview: WeeklyReview { weeklyReview(weekEnd: today) }

    /// v2.1.1: Statistik passes the end of the selected week, so the review follows the week navigation.
    public func weeklyReview(weekEnd: CivilDate) -> WeeklyReview {
        WeeklyReviews.build(
            tasks: workspace.tasks,
            sessions: workspace.sessions,
            routineDoneByDay: workspace.routineDoneLog ?? [:],
            weekEnd: weekEnd,
            timeZone: timeZone
        )
    }

    /// `factor` nil turns the planner multiplier off.
    public func applyCalibration(_ factor: Double?) {
        workspace.calibrationFactor = factor.map { min(max($0, 0.75), 1.8) }
        replanAndPersist()
        if let factor {
            showToast("Kalibrasi \(Int((factor * 100).rounded()))% diterapkan ke Auto-Planner.")
        } else {
            showToast("Kalibrasi estimasi dimatikan.")
        }
    }

    // MARK: - Google Calendar (iCal feed)

    private static let feedAccountPrefix = "calendar-feed-"

    static func feedSyncedKey(uid: String) -> String { "tazer.calendarFeedSyncedAt.\(uid)" }

    func calendarFeedAddress() -> String? {
        KeychainVault.read(account: Self.feedAccountPrefix + workspace.profile.ownerUid)
    }

    /// Saves the private address in the Keychain (this device only) and syncs once.
    public func saveCalendarFeed(_ raw: String) async -> Bool {
        guard let url = CalendarFeedURL.normalize(raw) else {
            showToast("Alamat harus berupa URL https atau webcal iCal (.ics) yang valid.")
            return false
        }
        KeychainVault.save(url, account: Self.feedAccountPrefix + workspace.profile.ownerUid)
        hasCalendarFeed = true
        calendarFeedSyncedAt = 0
        await syncCalendarFeed(quiet: false)
        return true
    }

    public func removeCalendarFeed() {
        KeychainVault.delete(account: Self.feedAccountPrefix + workspace.profile.ownerUid)
        UserDefaults.standard.removeObject(forKey: Self.feedSyncedKey(uid: workspace.profile.ownerUid))
        hasCalendarFeed = false
        calendarFeedSyncedAt = 0
        showToast("Langganan Google Calendar dihapus dari perangkat. Acara yang sudah diimpor tetap ada.")
    }

    /// Imports parsed feed text; shared by the network path and the tests. Returns (new, duplicates).
    @discardableResult
    public func importFeedText(_ text: String) -> (added: Int, duplicates: Int) {
        let owner = workspace.profile.ownerUid
        let parsed = IcsCodec.parse(text, profileZone: timeZone)
        let result = CalendarFeedImport.events(
            from: parsed.items,
            owner: owner,
            existingIds: Set(workspace.events.map(\.id))
        )
        var added = result.events.count
        var duplicates = result.duplicates
        workspace.events.append(contentsOf: result.events)
        for item in parsed.items {
            guard case .weeklyBlock(_, let title, let dow, let startMin, let endMin) = item else { continue }
            let exists = workspace.fixedSchedules.contains {
                $0.label == title && $0.dayOfWeek == dow && $0.startMinute == startMin && $0.endMinute == endMin
            }
            if exists {
                duplicates += 1
            } else {
                workspace.fixedSchedules.append(FixedScheduleItem(
                    ownerUid: owner, label: title, kind: .routine, dayOfWeek: dow, startMinute: startMin, endMinute: endMin
                ))
                added += 1
            }
        }
        if added > 0 { replanAndPersist() }
        return (added, duplicates)
    }

    public func syncCalendarFeed(quiet: Bool) async {
        guard let address = calendarFeedAddress(), let url = URL(string: address), !isSyncingCalendarFeed else { return }
        isSyncingCalendarFeed = true
        defer { isSyncingCalendarFeed = false }
        do {
            var request = URLRequest(url: url, timeoutInterval: 20)
            request.httpMethod = "GET"
            let (data, response) = try await URLSession.shared.data(for: request)
            guard (response as? HTTPURLResponse)?.statusCode == 200, data.count <= 2 * 1024 * 1024,
                  let text = String(data: data, encoding: .utf8), text.contains("BEGIN:VCALENDAR") else {
                if !quiet { showToast("Isi feed bukan kalender .ics yang valid.") }
                return
            }
            let result = importFeedText(text)
            let now = Int64(Date().timeIntervalSince1970 * 1000)
            calendarFeedSyncedAt = now
            UserDefaults.standard.set(now, forKey: Self.feedSyncedKey(uid: workspace.profile.ownerUid))
            if !quiet || result.added > 0 {
                showToast("Google Calendar: \(result.added) item baru, \(result.duplicates) duplikat dilewati.")
            }
        } catch {
            if !quiet { showToast("Google Calendar belum dapat dibaca dari \(CalendarFeedURL.redact(address)). Periksa koneksi atau alamat.") }
        }
    }

    /// Refreshes when the app opens and then every 30 minutes while it stays open.
    func startCalendarFeedRefresh() {
        guard hasCalendarFeed else { return }
        Task { [weak self] in
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            while let store = self, !Task.isCancelled {
                await store.syncCalendarFeed(quiet: true)
                try? await Task.sleep(nanoseconds: 30 * 60 * 1_000_000_000)
            }
        }
    }
}
