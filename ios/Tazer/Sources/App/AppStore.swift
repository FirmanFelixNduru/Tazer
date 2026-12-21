import Combine
import Foundation
import SwiftUI

public enum RootTab: Int, CaseIterable, Identifiable {
    case today = 0
    case tasks = 1
    case calendar = 2
    case statistics = 3

    public var id: Int { rawValue }

    public var title: String {
        switch self {
        case .today: return "Hari Ini"
        case .tasks: return "Tugas"
        case .calendar: return "Kalender"
        case .statistics: return "Statistik"
        }
    }

    public var icon: String {
        switch self {
        case .today: return "sun.max.fill"
        case .tasks: return "checklist"
        case .calendar: return "calendar"
        case .statistics: return "chart.bar.fill"
        }
    }
}

@MainActor
public final class AppStore: ObservableObject {
    @Published public var workspace: WorkspaceData
    @Published public var displayPrefs: DisplayPreferences
    @Published public var selectedTab: RootTab = .today
    @Published public var selectedDay: CivilDate
    @Published public var nowMs: Int64
    @Published public var risks: [DeadlineRisk] = []
    @Published public var showSettings: Bool = false
    @Published public var focusedSessionId: String? = nil
    @Published public var toastMessage: String? = nil

    // Cloud & Release state
    @Published public var cloudTokens: CloudSessionTokens? = nil
    @Published public var subscription: SubscriptionDTO? = nil
    @Published public var isSyncing: Bool = false
    @Published public var cloudStatusNote: String? = nil
    @Published public var availableUpdate: IOSReleaseUpdate? = nil
    @Published public var isCheckingUpdate: Bool = false
    @Published public var briefingSettings: BriefingSettings = BriefingSettings()
    @Published public var pendingPackageText: String? = nil
    @Published public var showPackageForm: Bool = false
    /// Lagi Sibuk (v2.1.0): the last shift, so Kembalikan can undo it in one tap.
    @Published public var busyUndo: BusyUndo? = nil
    /// Google Calendar feed (v2.1.0): the private address lives in the Keychain; only presence is published.
    @Published public var hasCalendarFeed: Bool = false
    @Published public var calendarFeedSyncedAt: Int64 = 0
    @Published public var isSyncingCalendarFeed: Bool = false

    public let store: LocalStore
    public let cloud: CloudClient
    private let fixedNowForTesting: Int64?
    private var ticker: AnyCancellable?
    private var playedCutoffForSession: String? = nil

    public init(
        store: LocalStore = LocalStore(),
        cloud: CloudClient = CloudClient(),
        fixedNowMs: Int64? = nil
    ) {
        self.store = store
        self.cloud = cloud
        self.fixedNowForTesting = fixedNowMs

        let args = ProcessInfo.processInfo.arguments
        let uiTestMode = args.contains("-UITestMode")

        var prefs = store.loadDisplayPreferences()
        if let idx = args.firstIndex(of: "-UITestTheme"), idx + 1 < args.count {
            let val = args[idx + 1].lowercased()
            if val == "dark" { prefs.themeMode = .dark }
            else if val == "light" { prefs.themeMode = .light }
        }

        let currentMs: Int64
        if let fixedNowMs {
            currentMs = fixedNowMs
        } else if uiTestMode {
            // Deterministic 10:40 local time on 2026-12-20 so a running Waktu luang 09:40-12:00 gap shows "Sisa 80 mnt"
            let tz = TimeZone(identifier: "Asia/Jakarta") ?? .current
            let demoDay = CivilDate(year: 2026, month: 12, day: 20)
            currentMs = demoDay.epochMs(atLocalMinute: 10 * 60 + 40, timeZone: tz)
        } else {
            currentMs = Int64(Date().timeIntervalSince1970 * 1000)
        }

        self.nowMs = currentMs
        self.displayPrefs = prefs
        self.cloudTokens = uiTestMode ? nil : cloud.loadSavedTokens()
        self.briefingSettings = uiTestMode ? BriefingSettings() : store.loadBriefingSettings()

        var loaded = uiTestMode
            ? Self.buildUITestWorkspace(nowMs: currentMs)
            : store.loadWorkspace(uid: prefs.activeUid)
        if loaded.profile.ownerUid.isEmpty {
            loaded.profile.ownerUid = prefs.activeUid
        }
        self.workspace = loaded
        self.selectedDay = CivilDate.from(epochMs: currentMs, timeZone: loaded.profile.timeZone)

        if !uiTestMode {
            self.hasCalendarFeed = calendarFeedAddress() != nil
            self.calendarFeedSyncedAt = UserDefaults.standard.object(forKey: Self.feedSyncedKey(uid: loaded.profile.ownerUid)) as? Int64 ?? 0
            replanAndPersist(syncNotifications: true)
            startTicker()
            startCalendarFeedRefresh()
            NotificationManager.shared.configureCategories()
            NotificationManager.shared.onAction = { [weak self] actionId, targetId in
                self?.handleNotificationAction(actionId: actionId, targetId: targetId)
            }
        } else {
            replanInMemoryOnly()
        }
    }

    public var timeZone: TimeZone { workspace.profile.timeZone }
    public var today: CivilDate { CivilDate.from(epochMs: nowMs, timeZone: timeZone) }
    public var nowMinute: Int { CivilDate.localMinute(epochMs: nowMs, timeZone: timeZone) }

    public var activeFocusSession: WorkSessionItem? {
        workspace.sessions.first { $0.state.isActiveFocus }
    }

    public var categorySuggestions: [String] {
        let base = (workspace.userKind ?? .student).defaultCategories
        let existing = workspace.tasks.map(\.course) + workspace.routines.map(\.category)
        return TaskSearch.courses(from: base + workspace.customCategories + existing)
    }

    // MARK: - Ticker (Minute precision for v2.0.3 Waktu Luang + 1s for Focus Timer)

    private func startTicker() {
        ticker = Timer.publish(every: 1.0, on: .main, in: .common)
            .autoconnect()
            .sink { [weak self] _ in
                guard let self, self.fixedNowForTesting == nil else { return }
                let fresh = Int64(Date().timeIntervalSince1970 * 1000)
                let oldMinute = self.nowMs / 60_000
                let newMinute = fresh / 60_000
                let hasActive = self.activeFocusSession != nil
                if hasActive || newMinute != oldMinute {
                    self.nowMs = fresh
                    self.tickActiveFocusSession()
                }
            }
    }

    private func tickActiveFocusSession() {
        guard let idx = workspace.sessions.firstIndex(where: { $0.state == .running || $0.state == .extended }),
              let deadline = workspace.sessions[idx].segmentDeadlineAt else { return }
        if nowMs >= deadline {
            workspace.sessions[idx].state = .overtime
            workspace.sessions[idx].lastObservedAt = nowMs
            if playedCutoffForSession != workspace.sessions[idx].id {
                playedCutoffForSession = workspace.sessions[idx].id
                SoundPlayer.shared.playFocusBell()
            }
            persist()
        }
    }

    // MARK: - Display Preferences

    public func setThemeMode(_ mode: TazerThemeMode) {
        displayPrefs.themeMode = mode
        store.saveDisplayPreferences(displayPrefs)
    }

    public func setAccent(_ accent: TazerAccent) {
        displayPrefs.accent = accent
        store.saveDisplayPreferences(displayPrefs)
    }

    public func showToast(_ message: String) {
        toastMessage = message
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.8) { [weak self] in
            if self?.toastMessage == message {
                self?.toastMessage = nil
            }
        }
    }

    // MARK: - Replan Engine (4-Layer Auto-Planner)

    public func replanInMemoryOnly() {
        let openTasks = workspace.tasks.filter { $0.status != .done && $0.remainingMinutes > 0 }
        let subtaskCounts = Dictionary(grouping: workspace.subtasks.filter { !$0.completed }, by: \.taskId)
            .mapValues(\.count)

        let activeByTask: [String: Int] = workspace.sessions
            .filter { $0.state.isActiveFocus }
            .reduce(into: [:]) { acc, s in
                acc[s.taskId, default: 0] += s.plannedMinutes
            }

        let calibration = min(max(workspace.calibrationFactor ?? 1.0, 0.75), 1.8)
        let schedulingTasks: [SchedulingTask] = openTasks.compactMap { t in
            let rawRemaining = max(0, t.remainingMinutes - (activeByTask[t.id] ?? 0))
            guard rawRemaining > 0 else { return nil }
            let remaining = calibration == 1.0 ? rawRemaining : max(1, Int((Double(rawRemaining) * calibration).rounded(.down)))
            return SchedulingTask(
                id: t.id,
                deadlineAt: t.deadlineAt,
                createdAt: t.createdAt,
                remainingMinutes: remaining,
                difficultyScore: t.difficultyScore,
                openSubtasks: subtaskCounts[t.id] ?? 0
            )
        }

        let rules = workspace.fixedSchedules.map(\.asRule)
        let events = workspace.events.map(\.asSpec)
        let routines = workspace.routines.map(\.asSpec)

        let modeParams = workspace.dayModeParams(for: today.epochDay)
        let reservedLayers = DailyPlanner.reservedBlocks(
            now: nowMs,
            timeZone: timeZone,
            rules: rules,
            events: events,
            routines: routines,
            bufferMinutes: modeParams.bufferMinutes,
            adjustments: workspace.dayAdjustments,
            deferLow: modeParams.deferLowRoutines
        )

        let activeReserved: [TimeBlock] = workspace.sessions
            .filter { $0.state.isActiveFocus }
            .map { s in
                let start = s.startedAt ?? s.plannedStartAt
                let end = max(s.segmentDeadlineAt ?? s.plannedEndAt, nowMs) + workspace.focusPreset.breakMs
                return TimeBlock(startAt: start, endAt: end)
            }

        let todayAdj = workspace.adjustments(for: today.epochDay)
        var mergedNotBefore = DailyPlanner.taskNotBefore(
            tasks: schedulingTasks,
            today: today,
            timeZone: timeZone,
            adjustments: todayAdj
        )
        for (_, adj) in workspace.dayAdjustments {
            for (tid, ts) in adj.taskNotBefore {
                if let existing = mergedNotBefore[tid] {
                    mergedNotBefore[tid] = max(existing, ts)
                } else {
                    mergedNotBefore[tid] = ts
                }
            }
        }

        let plan = DailyPlanner.planTasks(
            tasks: schedulingTasks,
            rules: rules,
            timeZone: timeZone,
            activeStartMinute: modeParams.activeStartMinute,
            activeEndMinute: modeParams.activeEndMinute,
            now: nowMs,
            busyUntilAt: workspace.profile.busyUntilAt,
            reserved: activeReserved,
            preset: modeParams.preset ?? workspace.focusPreset,
            layerBlocks: reservedLayers,
            bufferMinutes: modeParams.bufferMinutes,
            notBefore: mergedNotBefore
        )

        // Keep DONE, CANCELLED, and active sessions; rebuild PENDING sessions cleanly
        let kept = workspace.sessions.filter { $0.state != .pending }
        let freshPending = plan.sessions.map { pw in
            WorkSessionItem(
                taskId: pw.taskId,
                ownerUid: workspace.profile.ownerUid,
                state: .pending,
                plannedStartAt: pw.startAt,
                plannedEndAt: pw.endAt,
                plannedMinutes: pw.minutes
            )
        }
        workspace.sessions = kept + freshPending
        risks = plan.risks
    }

    public func replanAndPersist(syncNotifications: Bool = true) {
        replanInMemoryOnly()
        persist()
        if syncNotifications {
            scheduleAllReminders()
        }
    }

    public func persist() {
        guard !ProcessInfo.processInfo.arguments.contains("-UITestMode") else { return }
        // Prune old dayAdjustments older than yesterday
        let cutoff = today.epochDay - 1
        workspace.dayAdjustments = workspace.dayAdjustments.filter { $0.key >= cutoff }
        store.saveWorkspace(workspace)
    }

    // MARK: - Tasks & Subtasks CRUD

    public func saveTask(
        editingId: String?,
        title: String,
        course: String,
        description: String,
        deadlineAt: Int64,
        difficultyScore: Int,
        estimatedMinutes: Int,
        analysisSource: AnalysisSource,
        baselineMinutes: Int?,
        subtaskTitles: [String]
    ) {
        let trimmedTitle = title.trimmingCharacters(in: .whitespacesAndNewlines)
        let trimmedCourse = course.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty ? "Pribadi" : course.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedTitle.isEmpty else { return }

        if let editingId, let idx = workspace.tasks.firstIndex(where: { $0.id == editingId }) {
            workspace.tasks[idx].title = trimmedTitle
            workspace.tasks[idx].course = trimmedCourse
            workspace.tasks[idx].description = description.trimmingCharacters(in: .whitespacesAndNewlines)
            workspace.tasks[idx].deadlineAt = deadlineAt
            workspace.tasks[idx].difficultyScore = min(max(difficultyScore, 1), 5)
            workspace.tasks[idx].remainingMinutes = min(max(estimatedMinutes, 1), 10080)
            syncSubtasks(taskId: editingId, titles: subtaskTitles)
        } else {
            let newId = UUID().uuidString.lowercased()
            let task = TaskItem(
                id: newId,
                ownerUid: workspace.profile.ownerUid,
                title: trimmedTitle,
                course: trimmedCourse,
                description: description.trimmingCharacters(in: .whitespacesAndNewlines),
                deadlineAt: deadlineAt,
                difficultyScore: min(max(difficultyScore, 1), 5),
                initialEstimatedMinutes: min(max(estimatedMinutes, 1), 10080),
                remainingMinutes: min(max(estimatedMinutes, 1), 10080),
                analysisSource: analysisSource,
                status: .pending,
                createdAt: nowMs,
                completedAt: nil,
                analyzerBaselineMinutes: baselineMinutes ?? estimatedMinutes
            )
            workspace.tasks.append(task)
            syncSubtasks(taskId: newId, titles: subtaskTitles)
        }
        replanAndPersist()
    }

    private func syncSubtasks(taskId: String, titles: [String]) {
        let existing = workspace.subtasks.filter { $0.taskId == taskId }
        let completedByTitle = Dictionary(existing.map { ($0.title, $0.completed) }, uniquingKeysWith: { a, _ in a })
        workspace.subtasks.removeAll { $0.taskId == taskId }
        let cleaned = titles
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
            .prefix(40)
        for (idx, t) in cleaned.enumerated() {
            workspace.subtasks.append(SubtaskItem(
                ownerUid: workspace.profile.ownerUid,
                taskId: taskId,
                title: String(t.prefix(120)),
                completed: completedByTitle[t] ?? false,
                position: idx
            ))
        }
    }

    public func toggleSubtask(id: String) {
        guard let idx = workspace.subtasks.firstIndex(where: { $0.id == id }) else { return }
        workspace.subtasks[idx].completed.toggle()
        replanAndPersist(syncNotifications: false)
    }

    public func markTaskDone(id: String) {
        guard let idx = workspace.tasks.firstIndex(where: { $0.id == id }) else { return }
        // Close active session for this task if any
        if let sIdx = workspace.sessions.firstIndex(where: { $0.taskId == id && $0.state.isActiveFocus }) {
            let actual = computeElapsedWorkMs(for: workspace.sessions[sIdx])
            workspace.sessions[sIdx].state = .done
            workspace.sessions[sIdx].endedAt = nowMs
            workspace.sessions[sIdx].actualWorkMs = actual
            NotificationManager.shared.cancelFocusCutoff()
            if focusedSessionId == workspace.sessions[sIdx].id {
                focusedSessionId = nil
            }
        }
        workspace.tasks[idx].status = .done
        workspace.tasks[idx].remainingMinutes = 0
        workspace.tasks[idx].completedAt = nowMs
        workspace.sessions.removeAll { $0.taskId == id && $0.state == .pending }
        replanAndPersist()
        showToast("Tugas ditandai selesai.")
    }

    public func reopenTask(id: String, remainingMinutes: Int) {
        guard let idx = workspace.tasks.firstIndex(where: { $0.id == id }) else { return }
        workspace.tasks[idx].status = .pending
        workspace.tasks[idx].completedAt = nil
        workspace.tasks[idx].remainingMinutes = min(max(remainingMinutes, 1), 10080)
        replanAndPersist()
        showToast("Tugas dibuka kembali.")
    }

    public func deleteTask(id: String) {
        workspace.tasks.removeAll { $0.id == id }
        workspace.subtasks.removeAll { $0.taskId == id }
        workspace.sessions.removeAll { $0.taskId == id }
        replanAndPersist()
    }

    public func paceCalibrationFactor(for course: String) -> Double? {
        let samples: [PaceSample] = workspace.tasks
            .filter { $0.status == .done }
            .compactMap { task in
                let actual = workspace.sessions
                    .filter { $0.taskId == task.id && $0.state == .done }
                    .compactMap(\.actualWorkMs)
                    .reduce(Int64(0), +)
                guard actual > 0 else { return nil }
                return PaceSample(
                    course: task.course,
                    baselineMinutes: task.analyzerBaselineMinutes ?? task.initialEstimatedMinutes,
                    actualWorkMs: actual
                )
            }
        return PaceCalibration.factor(course: course, samples: samples)
    }

    // MARK: - Routines, Events, Fixed Schedules CRUD

    public func saveRoutine(_ item: RoutineItem) {
        if let idx = workspace.routines.firstIndex(where: { $0.id == item.id }) {
            workspace.routines[idx] = item
        } else {
            workspace.routines.append(item)
        }
        replanAndPersist()
    }

    public func deleteRoutine(id: String) {
        workspace.routines.removeAll { $0.id == id }
        replanAndPersist()
    }

    public func saveEvent(_ item: CalendarEventItem) {
        if let idx = workspace.events.firstIndex(where: { $0.id == item.id }) {
            workspace.events[idx] = item
        } else {
            workspace.events.append(item)
        }
        replanAndPersist()
    }

    public func deleteEvent(id: String) {
        workspace.events.removeAll { $0.id == id }
        replanAndPersist()
    }

    public func saveFixedSchedule(_ item: FixedScheduleItem) {
        if let idx = workspace.fixedSchedules.firstIndex(where: { $0.id == item.id }) {
            workspace.fixedSchedules[idx] = item
        } else {
            workspace.fixedSchedules.append(item)
        }
        replanAndPersist()
    }

    public func deleteFixedSchedule(id: String) {
        workspace.fixedSchedules.removeAll { $0.id == id }
        replanAndPersist()
    }

    // MARK: - Hari Ini Actions (Naikkan Jadwal v2.0.2/v2.0.3, Kembalikan, Atur Ulang, Geser)

    public func raiseSchedule(epochDay: Int64, plan: RaisePlan) {
        let day = CivilDate(epochDay: epochDay)
        let current = workspace.adjustments(for: epochDay)
        let updated = TimelineGaps.apply(day: current, plan: plan, dayStartMs: day.startOfDayMs(timeZone: timeZone))
        workspace.dayAdjustments[epochDay] = updated
        replanAndPersist()
        showToast("Jadwal dinaikkan ke \(formatMinuteClock(plan.newStart)).")
    }

    public func restoreRaised(epochDay: Int64, routineIds: Set<String>, taskIds: Set<String>) {
        let current = workspace.adjustments(for: epochDay)
        workspace.dayAdjustments[epochDay] = TimelineGaps.restore(day: current, routineIds: routineIds, taskIds: taskIds)
        replanAndPersist()
        showToast("Jadwal dikembalikan ke posisi semula.")
    }

    public func markRoutineStarted(epochDay: Int64, routineId: String) {
        var adj = workspace.adjustments(for: epochDay)
        adj.startedRoutines.insert(routineId)
        workspace.dayAdjustments[epochDay] = adj
        workspace.dismissedReminders.insert("routine-\(routineId)-\(epochDay)")
        persist()
        scheduleAllReminders()
        showToast("Rutinitas dimulai. Pengingat berulang dihentikan.")
    }

    public func toggleRoutineDone(epochDay: Int64, routineId: String) {
        var adj = workspace.adjustments(for: epochDay)
        if adj.doneRoutines.contains(routineId) {
            adj.doneRoutines.remove(routineId)
        } else {
            adj.doneRoutines.insert(routineId)
            adj.startedRoutines.insert(routineId)
            workspace.dismissedReminders.insert("routine-\(routineId)-\(epochDay)")
        }
        var doneLog = workspace.routineDoneLog ?? [:]
        if adj.doneRoutines.isEmpty { doneLog.removeValue(forKey: epochDay) } else { doneLog[epochDay] = adj.doneRoutines.count }
        workspace.routineDoneLog = doneLog.filter { $0.key >= epochDay - 21 }
        workspace.dayAdjustments[epochDay] = adj
        replanAndPersist()
    }

    public func shiftRoutine(epochDay: Int64, routineId: String, afterMinute: Int, toTomorrow: Bool) {
        var adj = workspace.adjustments(for: epochDay)
        if toTomorrow {
            adj.skippedRoutines.insert(routineId)
            var nextAdj = workspace.adjustments(for: epochDay + 1)
            nextAdj.extraRoutines.insert(routineId)
            workspace.dayAdjustments[epochDay + 1] = nextAdj
        } else {
            adj.routineNotBefore[routineId] = afterMinute
        }
        adj.raisedRoutines.removeValue(forKey: routineId)
        workspace.dayAdjustments[epochDay] = adj
        workspace.dismissedReminders.insert("routine-\(routineId)-\(epochDay)")
        replanAndPersist()
        showToast(toTomorrow ? "Rutinitas dipindah ke besok." : "Rutinitas digeser ke slot berikutnya.")
    }

    public func shiftTask(epochDay: Int64, taskId: String, afterEpochMs: Int64, toTomorrow: Bool) {
        var adj = workspace.adjustments(for: epochDay)
        let targetMs = toTomorrow
            ? CivilDate(epochDay: epochDay + 1).startOfDayMs(timeZone: timeZone)
            : afterEpochMs
        adj.taskNotBefore[taskId] = targetMs
        adj.raisedTasks.removeValue(forKey: taskId)
        workspace.dayAdjustments[epochDay] = adj
        replanAndPersist()
        showToast(toTomorrow ? "Tugas digeser ke besok." : "Tugas digeser ke slot berikutnya.")
    }

    public func rescheduleUrgent(untilMinute: Int) {
        let startMin = nowMinute
        guard untilMinute > startMin else { return }
        let dayKey = today.epochDay
        var adj = workspace.adjustments(for: dayKey)
        adj.urgent = MinuteBlock(start: startMin, end: min(1440, untilMinute))
        adj.earliestMinute = min(1440, untilMinute)
        workspace.dayAdjustments[dayKey] = adj

        let resumeAt = today.epochMs(atLocalMinute: min(1440, untilMinute), timeZone: timeZone)
        workspace.profile.busyUntilAt = resumeAt
        if let active = activeFocusSession {
            stopFocusSession(sessionId: active.id)
        }
        replanAndPersist()
        showToast("Jadwal disesuaikan di sekitar urusan mendadak.")
    }

    public func enableLightDayMode() {
        let dayKey = today.epochDay
        var adj = workspace.adjustments(for: dayKey)
        adj.light = true
        workspace.dayAdjustments[dayKey] = adj
        replanAndPersist()
        showToast("Mode Hari Ringan diaktifkan.")
    }

    public func rescheduleAuto() {
        let dayKey = today.epochDay
        let existing = workspace.adjustments(for: dayKey)
        var fresh = DayAdjustments()
        fresh.doneRoutines = existing.doneRoutines
        fresh.startedRoutines = existing.startedRoutines
        fresh.earliestMinute = nowMinute
        fresh.mode = existing.mode
        workspace.dayAdjustments[dayKey] = fresh
        workspace.profile.busyUntilAt = nil
        replanAndPersist()
        showToast("Jadwal hari ini disusun ulang otomatis.")
    }

    // MARK: - Settings Updates

    public func saveBufferMinutes(_ minutes: Int) {
        workspace.bufferMinutes = min(max(minutes, DailyPlanner.bufferRange.lowerBound), DailyPlanner.bufferRange.upperBound)
        replanAndPersist()
    }

    public func saveActiveHours(startMinute: Int, endMinute: Int) {
        guard startMinute >= 0, startMinute < endMinute, endMinute <= 1440 else { return }
        workspace.profile.activeStartMinute = startMinute
        workspace.profile.activeEndMinute = endMinute
        replanAndPersist()
    }

    public func saveFocusPreset(_ preset: FocusPreset) {
        workspace.focusPreset = preset
        replanAndPersist()
    }

    public func saveReminderSettings(_ settings: ReminderSettings) {
        workspace.reminderSettings = settings
        persist()
        scheduleAllReminders()
    }

    public func saveUserKind(_ kind: UserKind) {
        workspace.userKind = kind
        persist()
    }

    public func addCustomCategory(_ name: String) {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty, trimmed.count <= 60 else { return }
        if !workspace.customCategories.contains(where: { CourseColors.key($0) == CourseColors.key(trimmed) }) {
            workspace.customCategories.append(trimmed)
            persist()
        }
    }

    // MARK: - Focus Timer State Machine

    public func startFocusSession(sessionId: String) {
        if let active = activeFocusSession, active.id != sessionId {
            showToast("Ada sesi fokus lain yang sedang berjalan.")
            focusedSessionId = active.id
            return
        }
        guard let idx = workspace.sessions.firstIndex(where: { $0.id == sessionId }) else { return }
        let s = workspace.sessions[idx]
        guard s.state == .pending else {
            focusedSessionId = s.id
            return
        }
        let durationMs = Int64(s.plannedMinutes) * Scheduler.minuteMs
        workspace.sessions[idx].state = .running
        workspace.sessions[idx].startedAt = nowMs
        workspace.sessions[idx].segmentDeadlineAt = nowMs + durationMs
        workspace.sessions[idx].workBeforeSegmentMs = 0
        workspace.sessions[idx].lastObservedAt = nowMs
        workspace.sessions[idx].revision += 1

        if let tIdx = workspace.tasks.firstIndex(where: { $0.id == s.taskId }) {
            workspace.tasks[tIdx].status = .inProgress
        }
        workspace.dismissedReminders.insert("session-\(s.id)")
        playedCutoffForSession = nil
        focusedSessionId = s.id

        let title = workspace.tasks.first(where: { $0.id == s.taskId })?.title ?? "Tugas"
        NotificationManager.shared.scheduleFocusCutoff(taskTitle: title, secondsRemaining: Double(durationMs) / 1000.0)
        replanAndPersist()
    }

    public func pauseFocusSession(sessionId: String) {
        guard let idx = workspace.sessions.firstIndex(where: { $0.id == sessionId }) else { return }
        let s = workspace.sessions[idx]
        guard s.state == .running || s.state == .extended || s.state == .overtime else { return }
        let remaining = (s.segmentDeadlineAt ?? nowMs) - nowMs
        let elapsed = computeElapsedWorkMs(for: s)
        workspace.sessions[idx].pausedFromState = s.state
        workspace.sessions[idx].pausedRemainingMs = remaining
        workspace.sessions[idx].workBeforeSegmentMs = elapsed
        workspace.sessions[idx].state = .paused
        workspace.sessions[idx].lastObservedAt = nowMs
        workspace.sessions[idx].revision += 1
        NotificationManager.shared.cancelFocusCutoff()
        persist()
    }

    public func resumeFocusSession(sessionId: String) {
        guard let idx = workspace.sessions.firstIndex(where: { $0.id == sessionId }) else { return }
        let s = workspace.sessions[idx]
        guard s.state == .paused else { return }
        let rem = s.pausedRemainingMs ?? Int64(s.plannedMinutes) * Scheduler.minuteMs
        let targetState: WorkSessionState = rem <= 0 ? .overtime : (s.pausedFromState ?? .running)
        workspace.sessions[idx].state = targetState
        workspace.sessions[idx].startedAt = nowMs
        workspace.sessions[idx].segmentDeadlineAt = nowMs + rem
        workspace.sessions[idx].pausedRemainingMs = nil
        workspace.sessions[idx].pausedFromState = nil
        workspace.sessions[idx].lastObservedAt = nowMs
        workspace.sessions[idx].revision += 1
        if rem > 0 {
            let title = workspace.tasks.first(where: { $0.id == s.taskId })?.title ?? "Tugas"
            NotificationManager.shared.scheduleFocusCutoff(taskTitle: title, secondsRemaining: Double(rem) / 1000.0)
        }
        persist()
    }

    public func extendFocusSession(sessionId: String, extraMinutes: Int) {
        guard let idx = workspace.sessions.firstIndex(where: { $0.id == sessionId }), extraMinutes > 0 else { return }
        let clamped = min(max(extraMinutes, 1), 10080)
        let s = workspace.sessions[idx]
        let elapsed = computeElapsedWorkMs(for: s)
        let addMs = Int64(min(clamped, workspace.focusPreset.workMinutes)) * Scheduler.minuteMs

        workspace.sessions[idx].workBeforeSegmentMs = elapsed
        workspace.sessions[idx].startedAt = nowMs
        workspace.sessions[idx].segmentDeadlineAt = nowMs + addMs
        workspace.sessions[idx].state = .extended
        workspace.sessions[idx].lastObservedAt = nowMs
        workspace.sessions[idx].revision += 1
        playedCutoffForSession = nil

        if let tIdx = workspace.tasks.firstIndex(where: { $0.id == s.taskId }) {
            workspace.tasks[tIdx].remainingMinutes = clamped
        }
        let title = workspace.tasks.first(where: { $0.id == s.taskId })?.title ?? "Tugas"
        NotificationManager.shared.scheduleFocusCutoff(taskTitle: title, secondsRemaining: Double(addMs) / 1000.0)
        replanAndPersist()
    }

    public func stopFocusSession(sessionId: String) {
        guard let idx = workspace.sessions.firstIndex(where: { $0.id == sessionId }) else { return }
        let s = workspace.sessions[idx]
        let elapsed = computeElapsedWorkMs(for: s)
        let doneMinutes = Int(elapsed / Scheduler.minuteMs)
        workspace.sessions[idx].state = .done
        workspace.sessions[idx].endedAt = nowMs
        workspace.sessions[idx].actualWorkMs = elapsed
        if let tIdx = workspace.tasks.firstIndex(where: { $0.id == s.taskId }), workspace.tasks[tIdx].status != .done {
            workspace.tasks[tIdx].remainingMinutes = max(1, workspace.tasks[tIdx].remainingMinutes - doneMinutes)
        }
        NotificationManager.shared.cancelFocusCutoff()
        if focusedSessionId == sessionId { focusedSessionId = nil }
        replanAndPersist()
    }

    public func computeElapsedWorkMs(for session: WorkSessionItem) -> Int64 {
        let base = session.workBeforeSegmentMs ?? 0
        if session.state == .paused {
            return base
        }
        let segStart = session.startedAt ?? nowMs
        return max(0, base + max(0, nowMs - segStart))
    }

    public func remainingMs(for session: WorkSessionItem) -> Int64 {
        if session.state == .paused {
            return session.pausedRemainingMs ?? 0
        }
        return (session.segmentDeadlineAt ?? session.plannedEndAt) - nowMs
    }

    // MARK: - Local Reminders Scheduling

    public func scheduleAllReminders() {
        guard !ProcessInfo.processInfo.arguments.contains("-UITestMode") else { return }
        let rules = workspace.fixedSchedules.map(\.asRule)
        let events = workspace.events.map(\.asSpec)
        let routines = workspace.routines.map(\.asSpec)

        var targets: [ReminderTarget] = []
        let horizonEnd = nowMs + 24 * 60 * 60 * 1000

        for offset in 0...1 {
            let day = today.addingDays(Int64(offset))
            let adj = workspace.adjustments(for: day.epochDay)
            let layers = DailyPlanner.dayLayers(
                day: day, rules: rules, events: events, routines: routines,
                bufferMinutes: workspace.effectiveBuffer(for: day.epochDay), adjustments: adj,
                deferLow: workspace.dayModeParams(for: day.epochDay).deferLowRoutines
            )
            let dayEndMs = day.addingDays(1).startOfDayMs(timeZone: timeZone)

            for (rule, block) in layers.fixed {
                let startAt = day.epochMs(atLocalMinute: block.start, timeZone: timeZone)
                if startAt < horizonEnd {
                    targets.append(ReminderTarget(id: "fixed-\(rule.id)-\(day.epochDay)", title: rule.label, kind: "Jadwal Tetap", startAt: startAt))
                }
            }
            for (ev, block) in layers.events {
                let startAt = day.epochMs(atLocalMinute: block.start, timeZone: timeZone)
                if startAt < horizonEnd {
                    targets.append(ReminderTarget(id: "event-\(ev.id)-\(day.epochDay)", title: ev.title, kind: "Acara", startAt: startAt))
                }
            }
            for placed in layers.routines.placed {
                if adj.doneRoutines.contains(placed.routine.id) || adj.startedRoutines.contains(placed.routine.id) { continue }
                let startAt = day.epochMs(atLocalMinute: placed.block.start, timeZone: timeZone)
                let endAt = day.epochMs(atLocalMinute: placed.block.end, timeZone: timeZone)
                if startAt < horizonEnd {
                    let until = ReminderSchedule.repeatUntil(startAt: startAt, endAt: endAt, dayEndAt: dayEndMs)
                    targets.append(ReminderTarget(
                        id: "routine-\(placed.routine.id)-\(day.epochDay)",
                        title: placed.routine.title,
                        kind: "Rutinitas",
                        startAt: startAt,
                        repeatUntil: until
                    ))
                }
            }
        }

        let taskMap = Dictionary(uniqueKeysWithValues: workspace.tasks.map { ($0.id, $0) })
        for s in workspace.sessions where s.state == .pending && s.plannedStartAt < horizonEnd {
            guard let task = taskMap[s.taskId] else { continue }
            let day = CivilDate.from(epochMs: s.plannedStartAt, timeZone: timeZone)
            let dayEndMs = day.addingDays(1).startOfDayMs(timeZone: timeZone)
            let until = ReminderSchedule.repeatUntil(startAt: s.plannedStartAt, endAt: s.plannedEndAt, dayEndAt: dayEndMs)
            targets.append(ReminderTarget(
                id: "session-\(s.id)",
                title: task.title,
                kind: "Tugas",
                startAt: s.plannedStartAt,
                repeatUntil: until,
                revision: s.revision
            ))
        }

        NotificationManager.shared.syncReminders(
            targets: targets,
            settings: workspace.reminderSettings,
            nowMs: nowMs,
            dismissed: workspace.dismissedReminders,
            timeZone: timeZone
        )
        scheduleBriefings()
    }

    // MARK: - Smart Daily Briefing (pagi/malam)

    public func saveBriefingSettings(_ settings: BriefingSettings) {
        briefingSettings = settings
        store.saveBriefingSettings(settings)
        if settings.morningEnabled || settings.eveningEnabled {
            Task { _ = await NotificationManager.shared.requestAuthorization() }
        }
        scheduleBriefings()
    }

    private func briefingTasks() -> [BriefingTask] {
        workspace.tasks.map {
            BriefingTask(id: $0.id, title: $0.title, deadlineAt: $0.deadlineAt, createdAt: $0.createdAt,
                         remainingMinutes: $0.remainingMinutes, difficultyScore: $0.difficultyScore, completedAt: $0.completedAt)
        }
    }

    private func briefingSessions() -> [BriefingSession] {
        workspace.sessions.compactMap { s in
            switch s.state {
            case .done: return BriefingSession(startAt: s.plannedStartAt, minutes: s.plannedMinutes, done: true, open: false)
            case .cancelled: return nil
            default: return BriefingSession(startAt: s.plannedStartAt, minutes: s.plannedMinutes, done: false, open: true)
            }
        }
    }

    public func scheduleBriefings() {
        guard !ProcessInfo.processInfo.arguments.contains("-UITestMode") else { return }
        var items: [(kind: BriefingKind, fireAtMs: Int64, message: BriefingMessage)] = []
        let tasks = briefingTasks()
        let sessions = briefingSessions()
        for kind in BriefingKind.allCases where briefingSettings.enabled(kind) {
            var at = DailyBriefing.nextTrigger(now: nowMs, timeZone: timeZone, minute: briefingSettings.minute(kind))
            for _ in 0..<2 {
                let message = kind == .morning
                    ? DailyBriefing.morning(now: at, timeZone: timeZone, tasks: tasks, sessions: sessions)
                    : DailyBriefing.evening(now: at, timeZone: timeZone, tasks: tasks, sessions: sessions)
                items.append((kind: kind, fireAtMs: at, message: message))
                at = DailyBriefing.nextTrigger(now: at, timeZone: timeZone, minute: briefingSettings.minute(kind))
            }
        }
        NotificationManager.shared.scheduleBriefings(items, nowMs: nowMs)
    }

    private func handleNotificationAction(actionId: String, targetId: String) {
        workspace.dismissedReminders.insert(targetId)
        if targetId.hasPrefix("routine-") {
            let parts = targetId.split(separator: "-")
            if parts.count >= 3, let epochDay = Int64(parts.last ?? "") {
                let routineId = parts.dropFirst().dropLast().joined(separator: "-")
                if actionId == NotificationManager.actionMarkDone {
                    toggleRoutineDone(epochDay: epochDay, routineId: routineId)
                    return
                } else if actionId == NotificationManager.actionStartSession {
                    markRoutineStarted(epochDay: epochDay, routineId: routineId)
                    selectedTab = .today
                    selectedDay = CivilDate(epochDay: epochDay)
                    return
                }
            }
        } else if targetId.hasPrefix("session-") {
            let sessionId = String(targetId.dropFirst("session-".count))
            if actionId == NotificationManager.actionStartSession {
                startFocusSession(sessionId: sessionId)
                selectedTab = .today
                return
            }
        }
        persist()
        scheduleAllReminders()
    }

    // MARK: - Backup JSON & .ics Export / Import

    public func exportBackupJSON() throws -> String {
        let data = BackupData(
            profile: workspace.profile,
            tasks: workspace.tasks,
            subtasks: workspace.subtasks,
            fixedSchedules: workspace.fixedSchedules,
            events: workspace.events,
            sessions: workspace.sessions.filter { $0.state == .done },
            courseColors: workspace.courseColors,
            routines: workspace.routines
        )
        return try TazerBackupCodec.encode(data, exportedAtMs: nowMs)
    }

    public func importBackupJSON(_ text: String) throws -> Int {
        let decoded = try TazerBackupCodec.decode(text, ownerUid: workspace.profile.ownerUid)
        var added = 0
        if let profile = decoded.profile {
            workspace.profile.zoneId = profile.zoneId
            workspace.profile.activeStartMinute = profile.activeStartMinute
            workspace.profile.activeEndMinute = profile.activeEndMinute
        }
        let existingTaskIds = Set(workspace.tasks.map(\.id))
        for t in decoded.tasks where !existingTaskIds.contains(t.id) {
            workspace.tasks.append(t); added += 1
        }
        let existingSubIds = Set(workspace.subtasks.map(\.id))
        for s in decoded.subtasks where !existingSubIds.contains(s.id) {
            workspace.subtasks.append(s); added += 1
        }
        let existingFixedIds = Set(workspace.fixedSchedules.map(\.id))
        for f in decoded.fixedSchedules where !existingFixedIds.contains(f.id) {
            workspace.fixedSchedules.append(f); added += 1
        }
        let existingEventIds = Set(workspace.events.map(\.id))
        for e in decoded.events where !existingEventIds.contains(e.id) {
            workspace.events.append(e); added += 1
        }
        let existingSessionIds = Set(workspace.sessions.map(\.id))
        for s in decoded.sessions where !existingSessionIds.contains(s.id) {
            workspace.sessions.append(s); added += 1
        }
        let existingRoutineIds = Set(workspace.routines.map(\.id))
        for r in decoded.routines where !existingRoutineIds.contains(r.id) {
            workspace.routines.append(r); added += 1
        }
        for (k, v) in decoded.courseColors {
            workspace.courseColors[k] = v
        }
        replanAndPersist()
        showToast("Backup dipulihkan (\(added) item baru).")
        return added
    }

    public func exportICS() -> String {
        let taskMap = Dictionary(uniqueKeysWithValues: workspace.tasks.map { ($0.id, $0) })
        let sessions: [IcsExportSession] = workspace.sessions
            .filter { $0.state == .pending && $0.plannedEndAt > nowMs }
            .compactMap { s in
                guard let t = taskMap[s.taskId] else { return nil }
                return IcsExportSession(id: s.id, title: t.title, course: t.course, startAt: s.plannedStartAt, endAt: s.plannedEndAt)
            }
        let blocks = workspace.fixedSchedules.map {
            IcsExportBlock(id: $0.id, label: $0.label, dayOfWeek: $0.dayOfWeek, startMinute: $0.startMinute, endMinute: $0.endMinute)
        }
        let events = workspace.events.map {
            IcsExportEvent(id: $0.id, title: $0.title, startEpochDay: $0.startEpochDay, endEpochDay: $0.endEpochDay, startMinute: $0.startMinute, description: $0.description, endMinute: $0.endMinute)
        }
        return IcsCodec.write(timeZone: timeZone, nowMs: nowMs, events: events, blocks: blocks, sessions: sessions)
    }

    public func importICS(_ text: String) -> Int {
        let parsed = IcsCodec.parse(text, profileZone: timeZone)
        var added = 0
        for item in parsed.items {
            switch item {
            case .event(_, let title, let start, let end, let startMin, let endMin, let desc):
                let dup = workspace.events.contains {
                    $0.title == title && $0.startEpochDay == start.epochDay && $0.startMinute == startMin
                }
                if !dup {
                    workspace.events.append(CalendarEventItem(
                        ownerUid: workspace.profile.ownerUid,
                        title: title,
                        startEpochDay: start.epochDay,
                        endEpochDay: end.epochDay,
                        startMinute: startMin,
                        description: desc,
                        endMinute: endMin
                    ))
                    added += 1
                }
            case .weeklyBlock(_, let title, let dow, let startMin, let endMin):
                let dup = workspace.fixedSchedules.contains {
                    $0.label == title && $0.dayOfWeek == dow && $0.startMinute == startMin && $0.endMinute == endMin
                }
                if !dup {
                    workspace.fixedSchedules.append(FixedScheduleItem(
                        ownerUid: workspace.profile.ownerUid,
                        label: title,
                        kind: .routine,
                        dayOfWeek: dow,
                        startMinute: startMin,
                        endMinute: endMin
                    ))
                    added += 1
                }
            }
        }
        replanAndPersist()
        showToast("Impor .ics selesai (\(added) item baru).")
        return added
    }

    // MARK: - Cloud Account, Sync & GitHub Releases Update

    public func signInCloud(email: String, password: String) async {
        isSyncing = true
        defer { isSyncing = false }
        do {
            let tokens = try await cloud.signIn(email: email, password: password)
            cloudTokens = tokens
            displayPrefs.activeUid = tokens.uid
            store.saveDisplayPreferences(displayPrefs)
            workspace = store.loadWorkspace(uid: tokens.uid)
            workspace.profile.ownerUid = tokens.uid
            replanAndPersist()
            cloudStatusNote = "Masuk sebagai \(tokens.email ?? tokens.uid)"
            if let sub = try? await cloud.fetchSubscription(accessToken: tokens.accessToken) {
                subscription = sub
            }
        } catch {
            cloudStatusNote = error.localizedDescription
        }
    }

    public func signOutCloud() {
        cloud.clearTokens()
        cloudTokens = nil
        subscription = nil
        displayPrefs.activeUid = LocalStore.guestUid
        store.saveDisplayPreferences(displayPrefs)
        workspace = store.loadWorkspace(uid: LocalStore.guestUid)
        replanAndPersist()
        cloudStatusNote = "Beralih ke Mode Lokal (offline-first)."
    }

    /// Menjalankan operasi berotorisasi; pada 401 mencoba refresh satu kali lalu mengulang.
    private func authorized<T>(_ tokens: inout CloudSessionTokens, _ op: (String) async throws -> T) async throws -> T {
        do {
            return try await op(tokens.accessToken)
        } catch CloudIntegrationError.invalidAuth {
            let fresh = try await cloud.refreshSession(tokens)
            tokens = fresh
            cloudTokens = fresh
            return try await op(fresh.accessToken)
        }
    }

    /// Sinkronisasi dua arah: pull, kirim antrean dirty per 12 baris, lalu pull hasil terbaru (kontrak Cloud Sync).
    public func syncNow() async {
        guard var tokens = cloudTokens else {
            cloudStatusNote = "Mode Lokal aktif — tidak perlu login."
            return
        }
        guard !isSyncing else { return }
        guard SyncEngine.canSync(workspace), workspace.profile.ownerUid == tokens.uid else {
            cloudStatusNote = "Akun cloud belum siap disinkronkan. Masuk ulang."
            return
        }
        isSyncing = true
        defer { isSyncing = false }
        do {
            let uid = tokens.uid
            let writer = store.deviceWriterId
            var journal = store.loadSyncJournal(uid: uid)

            let first = try await pullAndApply(tokens: &tokens, journal: &journal, writer: writer)
            store.saveSyncJournal(journal, uid: uid)
            if first.postponed {
                afterSyncApply(first)
                cloudStatusNote = "Sesi fokus aktif — pembaruan cloud ditunda sampai sesi ditutup."
                return
            }

            SyncEngine.reconcile(journal: &journal, workspace: workspace, writer: writer)
            store.saveSyncJournal(journal, uid: uid)
            let rows = SyncEngine.pending(journal: journal, workspace: workspace)
            var sent = 0
            var start = 0
            while start < rows.count {
                let chunk = Array(rows[start..<min(start + SyncEngine.pushChunk, rows.count)])
                let accepted = try await authorized(&tokens) { token in
                    try await cloud.syncPush(accessToken: token, rows: chunk)
                }
                guard (0...chunk.count).contains(accepted) else { throw CloudIntegrationError.serverError("Respons sinkronisasi tidak valid.") }
                SyncEngine.acknowledge(journal: &journal, pushed: chunk)
                store.saveSyncJournal(journal, uid: uid)
                sent += chunk.count
                start += SyncEngine.pushChunk
            }

            let last = try await pullAndApply(tokens: &tokens, journal: &journal, writer: writer)
            store.saveSyncJournal(journal, uid: uid)
            afterSyncApply(first)
            afterSyncApply(last)
            cloudStatusNote = "Sinkronisasi berhasil (\(sent) dikirim, \(first.applied + last.applied) diperbarui)."
        } catch {
            cloudStatusNote = error.localizedDescription
        }
    }

    private func pullAndApply(tokens: inout CloudSessionTokens, journal: inout SyncJournalState, writer: String) async throws -> SyncApplyResult {
        var cursor = journal.cursor
        var changes: [PulledSyncChange] = []
        while true {
            let after = cursor
            let page = try await authorized(&tokens) { token in
                try await cloud.syncPull(accessToken: token, after: after, limit: SyncEngine.pageSize)
            }
            for raw in page {
                let change = try SyncEngine.parse(raw)
                guard change.changeId > cursor else { throw SyncError.invalidRow("change_id") }
                cursor = change.changeId
                changes.append(change)
            }
            if page.count < SyncEngine.pageSize { break }
        }
        guard cloudTokens?.uid == tokens.uid else { throw CloudIntegrationError.invalidAuth }
        return try SyncEngine.apply(changes: changes, cursor: cursor, workspace: &workspace, journal: &journal, writer: writer)
    }

    private func afterSyncApply(_ result: SyncApplyResult) {
        guard result.changed else { return }
        if result.replan { replanAndPersist() } else { persist() }
    }

    // MARK: - AI Analisis & Scan Foto (PRO via Cloudflare Workers)

    public var canUseServerAI: Bool {
        cloudTokens != nil && subscription?.tier == .pro && (subscription?.remaining ?? 0) > 0
    }

    public func analyzeWithServer(title: String, course: String, description: String, deadlineAt: Int64) async throws -> AnalyzeTaskResponseDTO {
        guard var tokens = cloudTokens else { throw CloudIntegrationError.invalidAuth }
        let iso = TaskPackages.isoInstant(deadlineAt)
        let input = AnalyzeTaskRequestDTO(
            title: title.trimmingCharacters(in: .whitespacesAndNewlines),
            course: course.trimmingCharacters(in: .whitespacesAndNewlines),
            description: description.trimmingCharacters(in: .whitespacesAndNewlines),
            deadlineAt: iso
        )
        let result = try await authorized(&tokens) { token in
            try await cloud.analyzeTask(accessToken: token, input: input)
        }
        if let sub = try? await cloud.fetchSubscription(accessToken: tokens.accessToken) { subscription = sub }
        return result
    }

    public func scanTaskImage(imageData: Data) async throws -> ImageExtraction {
        guard var tokens = cloudTokens else { throw CloudIntegrationError.invalidAuth }
        let jpeg = try ImageScan.compress(imageData: imageData)
        let result = try await authorized(&tokens) { token in
            try await cloud.extractTaskImage(accessToken: token, jpeg: jpeg, localDate: today.isoString, timeZone: timeZone.identifier)
        }
        if let sub = try? await cloud.fetchSubscription(accessToken: tokens.accessToken) { subscription = sub }
        return result
    }

    // MARK: - Paket tugas kelompok

    /// Dipanggil saat tautan `tazer://import-task?d=…` dibuka: membuka formulir tugas dengan paket terisi.
    public func openPackageLink(_ url: URL) {
        guard url.scheme?.hasPrefix("tazer") == true, url.host == "import-task" else { return }
        pendingPackageText = url.absoluteString
        selectedTab = .tasks
        showSettings = false
        showPackageForm = true
    }

    public func packageForSharing(task: TaskItem) -> String {
        let subs = workspace.subtasks.filter { $0.taskId == task.id }
        return TaskPackages.shareText(TaskPackages.from(task: task, subtasks: subs), timeZone: timeZone)
    }

    public func checkForUpdate() async {
        isCheckingUpdate = true
        defer { isCheckingUpdate = false }
        let version = (Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String) ?? "2.2.3"
        do {
            let found = try await ReleaseUpdateChecker.checkLatest(currentVersion: version)
            availableUpdate = found
            if let found {
                showToast("Tersedia Tazer iOS v\(found.version)!")
            } else {
                showToast("Tazer iOS v\(version) sudah versi terbaru.")
            }
        } catch {
            showToast("Gagal memeriksa pembaruan GitHub.")
        }
    }

    // MARK: - Deterministic UI Test Fixture (for CI Light & Dark Simulator Screenshots)

    private static func buildUITestWorkspace(nowMs: Int64) -> WorkspaceData {
        let tz = TimeZone(identifier: "Asia/Jakarta") ?? .current
        let today = CivilDate.from(epochMs: nowMs, timeZone: tz)
        let dow = today.isoDayOfWeek

        var ws = WorkspaceData(ownerUid: LocalStore.guestUid, zoneId: tz.identifier)
        ws.userKind = .student
        ws.bufferMinutes = 10
        ws.profile.activeStartMinute = 7 * 60
        ws.profile.activeEndMinute = 22 * 60
        ws.reminderSettings = ReminderSettings(enabled: true, leadMinutes: 10, intervalMinutes: 5, sound: .chime)

        // Layer 1: Fixed schedules creating a clear running Waktu luang (09:40 -> 12:00) while now = 10:40
        ws.fixedSchedules = [
            FixedScheduleItem(id: "fx-1", label: "Kuliah Algoritma", kind: .routine, dayOfWeek: dow, startMinute: 8 * 60, endMinute: 9 * 60 + 40),
            FixedScheduleItem(id: "fx-2", label: "Kuliah Basis Data", kind: .routine, dayOfWeek: dow, startMinute: 12 * 60, endMinute: 13 * 60 + 30),
        ]

        // Layer 2: Timed & All-day Event
        ws.events = [
            CalendarEventItem(
                id: "ev-1",
                title: "Rapat Proyek Kelompok",
                startEpochDay: today.epochDay,
                endEpochDay: today.epochDay,
                startMinute: 17 * 60 + 30,
                description: "Sinkronisasi sprint mingguan",
                endMinute: 18 * 60 + 30,
                colorIndex: 2
            ),
            CalendarEventItem(
                id: "ev-2",
                title: "Pekan Evaluasi Tengah Semester",
                startEpochDay: today.addingDays(2).epochDay,
                endEpochDay: today.addingDays(2).epochDay,
                startMinute: nil,
                description: "Persiapan materi inti",
                endMinute: nil,
                colorIndex: 1
            ),
        ]

        // Layer 3: Routines later in the day (candidates for Naikkan jadwal — one fits, one overflows!)
        ws.routines = [
            RoutineItem(
                id: "rt-1",
                title: "Review Catatan Kuliah",
                category: "Kuliah",
                durationMinutes: 45,
                daysMask: RoutineSpec.everyDay,
                dayPart: .afternoon,
                fixedStartMinute: nil,
                priority: RoutineSpec.priorityHigh,
                active: true,
                createdAt: nowMs - 86_400_000
            ),
            RoutineItem(
                id: "rt-2",
                title: "Latihan Olahraga Sore",
                category: "Olahraga",
                durationMinutes: 90,
                daysMask: RoutineSpec.everyDay,
                dayPart: .evening,
                fixedStartMinute: nil,
                priority: RoutineSpec.priorityMedium,
                active: true,
                createdAt: nowMs - 86_400_000
            ),
        ]

        // Layer 4: Tasks + Subtasks (scheduled in evening so 09:40-12:00 remains a clean running Waktu luang gap)
        let t1Id = "task-1"
        let t2Id = "task-2"
        let t3Id = "task-3"
        let eveningStartMs = today.epochMs(atLocalMinute: 18 * 60 + 40, timeZone: tz)
        ws.dayAdjustments[today.epochDay] = DayAdjustments(taskNotBefore: [
            t1Id: eveningStartMs,
            t2Id: eveningStartMs,
        ])
        ws.tasks = [
            TaskItem(
                id: t1Id,
                title: "Implementasi Graf & Dijkstra",
                course: "Algoritma",
                description: "Coding kelompok dan pengujian unit kasus tepi",
                deadlineAt: today.addingDays(1).epochMs(atLocalMinute: 23 * 60, timeZone: tz),
                difficultyScore: 4,
                initialEstimatedMinutes: 100,
                remainingMinutes: 100,
                analysisSource: .offline,
                status: .pending,
                createdAt: nowMs - 7_200_000
            ),
            TaskItem(
                id: t2Id,
                title: "Normalisasi ERD Perpustakaan",
                course: "Basis Data",
                description: "Lengkapi skema 3NF dan relasi foreign key",
                deadlineAt: today.addingDays(2).epochMs(atLocalMinute: 18 * 60, timeZone: tz),
                difficultyScore: 3,
                initialEstimatedMinutes: 60,
                remainingMinutes: 60,
                analysisSource: .offline,
                status: .pending,
                createdAt: nowMs - 3_600_000
            ),
            TaskItem(
                id: t3Id,
                title: "Ringkasan Bab 4 Jaringan",
                course: "Jaringan",
                description: "Ringkas protokol TCP/UDP",
                deadlineAt: today.epochMs(atLocalMinute: 9 * 60, timeZone: tz),
                difficultyScore: 2,
                initialEstimatedMinutes: 40,
                remainingMinutes: 0,
                analysisSource: .offline,
                status: .done,
                createdAt: nowMs - 172_800_000,
                completedAt: nowMs - 86_400_000
            ),
        ]
        ws.subtasks = [
            SubtaskItem(id: "st-1", taskId: t1Id, title: "Rancang struktur adjacency list", completed: true, position: 0),
            SubtaskItem(id: "st-2", taskId: t1Id, title: "Implementasikan priority queue", completed: false, position: 1),
            SubtaskItem(id: "st-3", taskId: t1Id, title: "Uji graf berarah & bobot nol", completed: false, position: 2),
        ]
        ws.sessions = [
            WorkSessionItem(
                id: "ws-done-1",
                taskId: t3Id,
                state: .done,
                plannedStartAt: nowMs - 90_000_000,
                plannedEndAt: nowMs - 87_600_000,
                plannedMinutes: 40,
                startedAt: nowMs - 90_000_000,
                endedAt: nowMs - 87_300_000,
                actualWorkMs: 45 * 60_000
            ),
        ]

        // Refleksi Mingguan fixture: three more finished Algoritma tasks that ran ~20% over their estimates.
        for (index, hours) in [(4, 2), (5, 3), (6, 4)] {
            let id = "task-\(index)"
            let finishedAt = nowMs - Int64(hours) * 86_400_000
            ws.tasks.append(TaskItem(
                id: id,
                title: "Latihan Soal Algoritma \(index - 3)",
                course: "Algoritma",
                description: "",
                deadlineAt: finishedAt + 3_600_000,
                difficultyScore: 3,
                initialEstimatedMinutes: 50,
                remainingMinutes: 0,
                analysisSource: .offline,
                status: .done,
                createdAt: finishedAt - 86_400_000,
                completedAt: finishedAt
            ))
            ws.sessions.append(WorkSessionItem(
                id: "ws-done-\(index)",
                taskId: id,
                state: .done,
                plannedStartAt: finishedAt - 3_600_000,
                plannedEndAt: finishedAt,
                plannedMinutes: 50,
                startedAt: finishedAt - 3_600_000,
                endedAt: finishedAt,
                actualWorkMs: 60 * 60_000
            ))
        }
        ws.routineDoneLog = [today.epochDay - 1: 2, today.epochDay - 2: 1]
        return ws
    }
}
