import XCTest
@testable import Tazer

/// Tazer v2.1.0: Lagi Sibuk + Undo, Preset Hari, Refleksi Mingguan and Google Calendar (ICS) deduplication.
final class V210Tests: XCTestCase {
    private let jakarta = TimeZone(identifier: "Asia/Jakarta")!
    private let monday = CivilDate(year: 2026, month: 12, day: 21)
    private let kuliah = ScheduleRule(id: "kuliah", label: "Kuliah", dayOfWeek: 1, startMinute: 8 * 60, endMinute: 10 * 60)

    private func routine(
        _ id: String, part: DayPart = .afternoon, minutes: Int = 60, priority: Int = 2, fixed: Int? = nil
    ) -> RoutineSpec {
        RoutineSpec(
            id: id, title: id, category: "Pribadi", durationMinutes: minutes, daysMask: RoutineSpec.everyDay,
            part: part, fixedStartMinute: fixed, priority: priority, active: true
        )
    }

    private func busy(
        _ mode: BusyMode, now: Int, routines: [RoutineSpec], today: DayAdjustments = DayAdjustments(),
        tomorrow: DayAdjustments = DayAdjustments(), end: Int = 1320
    ) -> BusyOutcome {
        BusyShift.apply(
            mode: mode, day: monday, nowMinute: now, activeEndMinute: end, rules: [kuliah], events: [],
            routines: routines, bufferMinutes: 10, today: today, tomorrow: tomorrow
        )
    }

    // MARK: Lagi Sibuk

    func testPlusMinutesBlocksNowUntilEndAndNeverTouchesFixedBlocks() {
        let out = busy(.plus30, now: 12 * 60, routines: [routine("baca")])
        XCTAssertEqual(out.today.urgent, MinuteBlock(start: 720, end: 750))
        XCTAssertEqual(out.busyUntilMinute, 750)
        XCTAssertEqual(out.today.earliestMinute, 750)
        let layers = DailyPlanner.dayLayers(day: monday, rules: [kuliah], events: [], routines: [routine("baca")], bufferMinutes: 10, adjustments: out.today)
        XCTAssertEqual(layers.fixed.first?.1, MinuteBlock(start: 480, end: 600))
        XCTAssertGreaterThanOrEqual(layers.routines.placed.first?.block.start ?? 0, 750)
    }

    func testRoutinesThatNoLongerFitMoveToTomorrow() {
        let late = [routine("malam", part: .night, minutes: 90)]
        let soon = busy(.plus15, now: 21 * 60, routines: late)
        let later = busy(.plus60, now: 21 * 60, routines: late, end: 22 * 60)
        XCTAssertLessThan(soon.busyUntilMinute, later.busyUntilMinute)
        XCTAssertEqual(later.movedToTomorrow, ["malam"])
        XCTAssertTrue(later.tomorrow.extraRoutines.contains("malam"))
        XCTAssertTrue(later.today.skippedRoutines.contains("malam"))
    }

    func testRestOfDayMovesUnfinishedKeepsDoneAndStarted() {
        let routines = [routine("a"), routine("b"), routine("c")]
        let out = busy(.restOfDay, now: 11 * 60, routines: routines, today: DayAdjustments(doneRoutines: ["a"], startedRoutines: ["b"]))
        XCTAssertEqual(out.movedToTomorrow, ["c"])
        XCTAssertEqual(out.busyUntilMinute, 1440)
        XCTAssertEqual(out.today.urgent, MinuteBlock(start: 660, end: 1440))
    }

    func testDeterministicAndUndoSnapshotRestoresPreviousState() {
        let before = DayAdjustments(light: true)
        let a = busy(.plus30, now: 600, routines: [routine("x")], today: before)
        let b = busy(.plus30, now: 600, routines: [routine("x")], today: before)
        XCTAssertEqual(a, b)
        XCTAssertNotEqual(a.today, before)
        // Kembalikan stores the previous values, so restoring them is exactly the old state.
        let undo = BusyUndo(epochDay: monday.epochDay, today: before, tomorrow: DayAdjustments(), previousBusyUntil: nil, moved: 0)
        XCTAssertEqual(undo.today, DayAdjustments(light: true))
    }

    func testRepeatedTapExtendsUrgentBlock() {
        let first = busy(.plus15, now: 600, routines: [])
        let second = busy(.plus30, now: 610, routines: [], today: first.today, tomorrow: first.tomorrow)
        XCTAssertEqual(second.today.urgent, MinuteBlock(start: 600, end: 640))
    }

    // MARK: Preset Hari

    func testWorkdayAndCustomFollowUserSettings() {
        for mode in [DayMode.workday, .custom] {
            XCTAssertEqual(
                DayModes.resolve(mode, userStart: 480, userEnd: 1320, userBuffer: 10),
                DayModeParams(activeStartMinute: 480, activeEndMinute: 1320, bufferMinutes: 10, preset: nil, deferLowRoutines: false)
            )
        }
    }

    func testWeekendStartsLaterWithRoomierBufferAndRelaxedFocus() {
        let p = DayModes.resolve(.weekend, userStart: 480, userEnd: 1320, userBuffer: 10)
        XCTAssertEqual(p.activeStartMinute, 600)
        XCTAssertEqual(p.bufferMinutes, 20)
        XCTAssertEqual(p.preset?.mode, .pomodoro)
        XCTAssertEqual(p.activeEndMinute, 1320)
    }

    func testDeadlineWidensHoursTightensBufferAndDefersLowRoutines() {
        let p = DayModes.resolve(.deadline, userStart: 480, userEnd: 1320, userBuffer: 15)
        XCTAssertEqual(p.activeStartMinute, 420)
        XCTAssertEqual(p.activeEndMinute, 1410)
        XCTAssertEqual(p.bufferMinutes, 5)
        XCTAssertTrue(p.deferLowRoutines)
    }

    func testHoursStayValidAtEdgesAndEffectiveModeResolution() {
        for mode in DayMode.allCases {
            let p = DayModes.resolve(mode, userStart: 300, userEnd: 1400, userBuffer: 200)
            XCTAssertTrue((0...1439).contains(p.activeStartMinute))
            XCTAssertTrue(p.activeEndMinute > p.activeStartMinute && p.activeEndMinute <= 1440)
            XCTAssertTrue(DailyPlanner.bufferRange.contains(p.bufferMinutes))
        }
        XCTAssertEqual(DayModes.effective(own: .deadline, defaultMode: .weekend), .deadline)
        XCTAssertEqual(DayModes.effective(own: nil, defaultMode: .weekend), .weekend)
        XCTAssertEqual(DayModes.effective(own: nil, defaultMode: nil), .workday)
        XCTAssertNil(DayMode.fromName("nope"))
    }

    func testDeadlineModeDefersOnlyLowPriorityUnpinnedRoutines() {
        let low = routine("low", part: .morning, minutes: 30, priority: RoutineSpec.priorityLow)
        let high = routine("high", part: .morning, minutes: 30, priority: RoutineSpec.priorityHigh)
        let day = DailyPlanner.dayLayers(day: monday, rules: [], events: [], routines: [low, high], bufferMinutes: 10, deferLow: true)
        XCTAssertEqual(day.routines.placed.map(\.routine.id), ["high"])
        XCTAssertEqual(day.routines.deferred.map(\.id), ["low"])
        XCTAssertEqual(DailyPlanner.dayLayers(day: monday, rules: [], events: [], routines: [low, high], bufferMinutes: 10).routines.placed.count, 2)
    }

    func testWorkspaceDecodesOldJSONWithoutNewFieldsAndModePersists() throws {
        var ws = WorkspaceData(ownerUid: "u1", zoneId: "Asia/Jakarta")
        ws.defaultDayMode = .weekend
        ws.calibrationFactor = 1.2
        ws.routineDoneLog = [monday.epochDay: 2]
        ws.dayAdjustments[monday.epochDay] = DayAdjustments(mode: .deadline)
        let data = try JSONEncoder().encode(ws)
        XCTAssertEqual(try JSONDecoder().decode(WorkspaceData.self, from: data), ws)

        var object = try XCTUnwrap(JSONSerialization.jsonObject(with: data) as? [String: Any])
        for key in ["defaultDayMode", "calibrationFactor", "routineDoneLog"] { object.removeValue(forKey: key) }
        let old = try JSONSerialization.data(withJSONObject: object)
        let decoded = try JSONDecoder().decode(WorkspaceData.self, from: old)
        XCTAssertNil(decoded.defaultDayMode)
        XCTAssertNil(decoded.calibrationFactor)
        XCTAssertEqual(decoded.dayMode(for: monday.epochDay), .deadline)
        XCTAssertEqual(decoded.dayMode(for: monday.epochDay + 1), .workday)
    }

    // MARK: Refleksi Mingguan

    private func at(_ day: CivilDate, _ hour: Int) -> Int64 { day.epochMs(atLocalMinute: hour * 60, timeZone: jakarta) }

    private func task(_ id: String, _ course: String, done: CivilDate?, estimate: Int = 60) -> TaskItem {
        TaskItem(
            id: id, title: id, course: course, deadlineAt: at(monday, 23), initialEstimatedMinutes: estimate,
            status: done == nil ? .pending : .done, completedAt: done.map { at($0, 20) }
        )
    }

    private func session(_ taskId: String, _ day: CivilDate, _ hour: Int, minutes: Int64) -> WorkSessionItem {
        WorkSessionItem(
            taskId: taskId, state: .done, plannedStartAt: at(day, hour), plannedEndAt: at(day, hour) + 3_600_000,
            plannedMinutes: 60, startedAt: at(day, hour), endedAt: at(day, hour) + minutes * 60_000,
            actualWorkMs: minutes * 60_000
        )
    }

    func testEmptyWeekHasNoBestPartOrSuggestion() {
        let r = WeeklyReviews.build(tasks: [], sessions: [], routineDoneByDay: [:], weekEnd: monday, timeZone: jakarta)
        XCTAssertNil(r.bestPart)
        XCTAssertNil(r.overall)
        XCTAssertEqual(r.progressPercent, 0)
    }

    func testBestPartIsDayPartWithMostFocusAndTiesPreferEarlier() {
        let sessions = [
            session("a", monday, 9, minutes: 30),
            session("a", monday.addingDays(-1), 20, minutes: 90),
            session("a", monday.addingDays(-9), 13, minutes: 999),
        ]
        XCTAssertEqual(WeeklyReviews.build(tasks: [], sessions: sessions, routineDoneByDay: [:], weekEnd: monday, timeZone: jakarta).bestPart, .night)
        let tie = [session("a", monday, 9, minutes: 1), session("a", monday, 20, minutes: 1)]
        XCTAssertEqual(WeeklyReviews.build(tasks: [], sessions: tie, routineDoneByDay: [:], weekEnd: monday, timeZone: jakarta).bestPart, .morning)
    }

    func testCalibrationNeedsThreeTasksAndAveragesActualOverEstimate() {
        let tasks = (1...3).map { task("t\($0)", "Basis Data", done: monday) } + [task("o", "Aljabar", done: monday)]
        let sessions = tasks.map { session($0.id, monday, 10, minutes: 72) }
        let log: [Int64: Int] = [monday.epochDay: 2, monday.epochDay - 7: 5]
        let r = WeeklyReviews.build(tasks: tasks, sessions: sessions, routineDoneByDay: log, weekEnd: monday, timeZone: jakarta)
        XCTAssertEqual(r.completedTasks, 4)
        XCTAssertEqual(r.completedRoutines, 2)
        XCTAssertEqual(r.overall?.deviationPercent, 20)
        XCTAssertEqual(r.deviationByCategory.map(\.category), ["Basis Data"])
        XCTAssertEqual(WeeklyReviews.plannerFactor(r.overall), 1.2, accuracy: 1e-9)
        XCTAssertEqual(WeeklyReviews.plannerFactor(nil), 1.0, accuracy: 0)
        XCTAssertEqual(WeeklyReviews.plannerFactor(CalibrationSuggestion(category: "", samples: 5, factor: 5.0)), 1.8, accuracy: 0)
    }

    /// v2.1.1: Statistik passes the selected week's end (weeksAgo), so the review window moves with it.
    func testReviewFollowsTheSelectedWeekEnd() {
        let lastEnd = monday.addingDays(-7)
        let lastWeek = (1...3).map { task("l\($0)", "Basis Data", done: lastEnd) }
        let thisWeek = (1...3).map { task("n\($0)", "Aljabar", done: monday) }
        let sessions = lastWeek.map { session($0.id, lastEnd, 9, minutes: 90) } + thisWeek.map { session($0.id, monday, 20, minutes: 30) }
        let log: [Int64: Int] = [lastEnd.epochDay: 3, monday.epochDay: 1]
        let tasks = lastWeek + thisWeek
        let current = WeeklyReviews.build(tasks: tasks, sessions: sessions, routineDoneByDay: log, weekEnd: monday, timeZone: jakarta)
        let previous = WeeklyReviews.build(tasks: tasks, sessions: sessions, routineDoneByDay: log, weekEnd: lastEnd, timeZone: jakarta)
        XCTAssertEqual(current.completedTasks, 3)
        XCTAssertEqual(current.completedRoutines, 1)
        XCTAssertEqual(current.bestPart, .night)
        XCTAssertEqual(previous.completedTasks, 3)
        XCTAssertEqual(previous.completedRoutines, 3)
        XCTAssertEqual(previous.bestPart, .morning)
        XCTAssertEqual(previous.deviationByCategory.map(\.category), ["Basis Data"])
        XCTAssertEqual(current.deviationByCategory.map(\.category), ["Aljabar"])
    }

    func testPastWeekKeepsItsSuggestionAndAnEarlierWeekIsEmpty() {
        let pastEnd = monday.addingDays(-14)
        let tasks = (1...3).map { task("p\($0)", "Basis Data", done: pastEnd) }
        let sessions = tasks.map { session($0.id, pastEnd, 10, minutes: 72) }
        XCTAssertEqual(WeeklyReviews.build(tasks: tasks, sessions: sessions, routineDoneByDay: [:], weekEnd: pastEnd, timeZone: jakarta).overall?.deviationPercent, 20)
        let empty = WeeklyReviews.build(tasks: tasks, sessions: sessions, routineDoneByDay: [:], weekEnd: pastEnd.addingDays(-7), timeZone: jakarta)
        XCTAssertNil(empty.overall)
        XCTAssertNil(empty.bestPart)
        XCTAssertEqual(empty.completedTasks, 0)
    }

    // MARK: Google Calendar ICS feed

    func testFeedURLAcceptsHttpsConvertsWebcalAndRejectsUnsafe() {
        XCTAssertEqual(CalendarFeedURL.normalize(" https://calendar.google.com/a.ics "), "https://calendar.google.com/a.ics")
        XCTAssertEqual(CalendarFeedURL.normalize("webcal://calendar.google.com/a.ics"), "https://calendar.google.com/a.ics")
        let bad = ["", "http://x.com/a.ics", "file:///etc/passwd", "ftp://x/a", "https://u:p@x.com/a", "https:///a", "https://x.com/a b",
                   "javascript:alert(1)", "https://" + String(repeating: "a", count: 3000)]
        for value in bad { XCTAssertNil(CalendarFeedURL.normalize(value), value) }
    }

    func testRedactedFeedNeverContainsPrivateToken() {
        let shown = CalendarFeedURL.redact("https://calendar.google.com/calendar/ical/me/private-SECRET123/basic.ics")
        XCTAssertFalse(shown.contains("SECRET123"))
        XCTAssertTrue(shown.hasPrefix("calendar.google.com"))
    }

    func testFeedImportDeduplicatesByUidAcrossRepeatedSyncs() {
        let ics = """
        BEGIN:VCALENDAR
        VERSION:2.0
        BEGIN:VEVENT
        UID:abc@google.com
        DTSTART;TZID=Asia/Jakarta:20261222T090000
        DTEND;TZID=Asia/Jakarta:20261222T100000
        SUMMARY:Rapat
        END:VEVENT
        BEGIN:VEVENT
        UID:abc@google.com
        DTSTART;TZID=Asia/Jakarta:20261222T090000
        DTEND;TZID=Asia/Jakarta:20261222T100000
        SUMMARY:Rapat
        END:VEVENT
        BEGIN:VEVENT
        UID:def@google.com
        DTSTART;VALUE=DATE:20261224
        SUMMARY:Libur
        END:VEVENT
        END:VCALENDAR
        """
        let parsed = IcsCodec.parse(ics, profileZone: jakarta)
        let first = CalendarFeedImport.events(from: parsed.items, owner: "u1", existingIds: [])
        XCTAssertEqual(first.events.count, 2)
        XCTAssertEqual(first.duplicates, 1)
        let second = CalendarFeedImport.events(from: parsed.items, owner: "u1", existingIds: Set(first.events.map(\.id)))
        XCTAssertEqual(second.events.count, 0)
        XCTAssertEqual(second.duplicates, 3)
        let otherOwner = CalendarFeedImport.events(from: parsed.items, owner: "u2", existingIds: Set(first.events.map(\.id)))
        XCTAssertEqual(otherOwner.events.count, 2)
        XCTAssertNotNil(UUID(uuidString: first.events[0].id))
    }
}
