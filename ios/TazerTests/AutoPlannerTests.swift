import XCTest
@testable import Tazer

final class AutoPlannerTests: XCTestCase {
    private let jakarta = TimeZone(identifier: "Asia/Jakarta")!
    private let day = CivilDate(year: 2026, month: 12, day: 21) // Monday (ISO 1)

    func testFourLayerAutoPlannerAvoidsFixedEventAndRoutineWithBuffer() {
        let rules = [
            ScheduleRule(id: "fx1", label: "Kuliah", dayOfWeek: 1, startMinute: 8 * 60, endMinute: 10 * 60),
        ]
        let events = [
            EventSpec(id: "ev1", title: "Rapat", startEpochDay: day.epochDay, endEpochDay: day.epochDay, startMinute: 13 * 60, endMinute: 14 * 60),
            EventSpec(id: "evAll", title: "Libur Kampus", startEpochDay: day.epochDay, endEpochDay: day.epochDay, startMinute: nil, endMinute: nil),
        ]
        let routines = [
            RoutineSpec(id: "rtPinned", title: "Doa Pagi", category: "Pribadi", durationMinutes: 20, daysMask: RoutineSpec.everyDay, part: .morning, fixedStartMinute: 7 * 60, priority: 3, active: true),
            RoutineSpec(id: "rtAuto", title: "Review Materi", category: "Kuliah", durationMinutes: 30, daysMask: RoutineSpec.everyDay, part: .morning, fixedStartMinute: nil, priority: 2, active: true),
        ]

        let adj = DayAdjustments(earliestMinute: 7 * 60)
        let layers = DailyPlanner.dayLayers(
            day: day, rules: rules, events: events, routines: routines, bufferMinutes: 10, adjustments: adj
        )

        XCTAssertEqual(layers.fixed.count, 1)
        XCTAssertEqual(layers.events.count, 1)
        XCTAssertEqual(layers.allDayEvents.count, 1)
        XCTAssertEqual(layers.routines.placed.count, 2)

        let pinned = layers.routines.placed.first { $0.routine.id == "rtPinned" }!
        XCTAssertEqual(pinned.block, MinuteBlock(start: 7 * 60, end: 7 * 60 + 20))
        XCTAssertFalse(pinned.displaced)

        let autoPlaced = layers.routines.placed.first { $0.routine.id == "rtAuto" }!
        // With earliestMinute = 07:00, between pinned (07:20 + 10m = 07:30) and fixed (08:00 - 10m = 07:50) is only 20m,
        // so 30m rtAuto is placed after Kuliah at 10:10..10:40.
        XCTAssertEqual(autoPlaced.block.start, 10 * 60 + 10)
        XCTAssertEqual(autoPlaced.block.end, 10 * 60 + 40)

        // Now plan Layer 4 task around layers 1-3 with 10m buffer
        let nowMs = day.epochMs(atLocalMinute: 7 * 60, timeZone: jakarta)
        let reserved = DailyPlanner.reservedBlocks(
            now: nowMs, timeZone: jakarta, rules: rules, events: events, routines: routines,
            bufferMinutes: 10, adjustments: [day.epochDay: adj]
        )
        let task = SchedulingTask(
            id: "t1",
            deadlineAt: day.addingDays(2).startOfDayMs(timeZone: jakarta),
            createdAt: nowMs - 60_000,
            remainingMinutes: 50,
            difficultyScore: 3
        )
        let plan = DailyPlanner.planTasks(
            tasks: [task],
            rules: rules,
            timeZone: jakarta,
            activeStartMinute: 7 * 60,
            activeEndMinute: 22 * 60,
            now: nowMs,
            layerBlocks: reserved,
            bufferMinutes: 10
        )
        XCTAssertEqual(plan.sessions.count, 1)
        let firstSessionStartMin = CivilDate.localMinute(epochMs: plan.sessions[0].startAt, timeZone: jakarta)
        // Must start no earlier than 10:40 + 10m buffer = 10:50
        XCTAssertEqual(firstSessionStartMin, 10 * 60 + 50)
    }

    func testWeightedTimeAllocationCapAndRedistribution() {
        let nowMs = day.epochMs(atLocalMinute: 8 * 60, timeZone: jakarta)
        // 120 minutes active window (08:00-10:00)
        let high = SchedulingTask(id: "high", deadlineAt: nowMs + 120 * 60_000, createdAt: 1, remainingMinutes: 30, difficultyScore: 5)
        let low = SchedulingTask(id: "low", deadlineAt: nowMs + 7 * 86_400_000, createdAt: 2, remainingMinutes: 120, difficultyScore: 1)

        let plan = Scheduler.plan(
            tasks: [low, high],
            rules: [],
            timeZone: jakarta,
            activeStartMinute: 8 * 60,
            activeEndMinute: 10 * 60,
            now: nowMs,
            preset: FocusPreset(mode: .deepWork)
        )

        let highMinutes = plan.sessions.filter { $0.taskId == "high" }.reduce(0) { $0 + $1.minutes }
        let lowMinutes = plan.sessions.filter { $0.taskId == "low" }.reduce(0) { $0 + $1.minutes }
        XCTAssertEqual(highMinutes, 30)
        XCTAssertGreaterThanOrEqual(lowMinutes, 50)
        // Deterministic re-run
        let plan2 = Scheduler.plan(
            tasks: [high, low],
            rules: [],
            timeZone: jakarta,
            activeStartMinute: 8 * 60,
            activeEndMinute: 10 * 60,
            now: nowMs,
            preset: FocusPreset(mode: .deepWork)
        )
        XCTAssertEqual(plan, plan2)
    }

    func testLightDayModeDefersNonCriticalRoutines() {
        let routines = [
            RoutineSpec(id: "crit", title: "Kritis", category: "Kerja", durationMinutes: 30, daysMask: RoutineSpec.everyDay, part: .morning, fixedStartMinute: nil, priority: RoutineSpec.priorityHigh, active: true),
            RoutineSpec(id: "norm", title: "Santai", category: "Pribadi", durationMinutes: 30, daysMask: RoutineSpec.everyDay, part: .afternoon, fixedStartMinute: nil, priority: RoutineSpec.priorityLow, active: true),
        ]
        var adj = DayAdjustments()
        adj.light = true
        let result = DailyPlanner.placeRoutines(dayOfWeek: 1, hard: [], routines: routines, bufferMinutes: 10, adjustments: adj)
        XCTAssertEqual(result.placed.map(\.routine.id), ["crit"])
        XCTAssertEqual(result.deferred.map(\.id), ["norm"])
    }

    func testOfflineAnalyzerPaceCalibrationAndAccentContrast() {
        let nowMs: Int64 = 1_700_000_000_000
        let analysis = OfflineAnalyzer.analyze(
            title: "Coding proyek kelompok",
            description: "Implementasi modul dan presentasi",
            deadlineAt: nowMs + 24 * 3600 * 1000,
            now: nowMs
        )
        XCTAssertEqual(analysis.difficultyScore, 5)
        XCTAssertEqual(analysis.estimatedMinutes, 240)
        XCTAssertEqual(analysis.subtasks.count, 4)

        let samples = [
            PaceSample(course: "Algoritma", baselineMinutes: 60, actualWorkMs: 90 * 60_000),
            PaceSample(course: "algoritma", baselineMinutes: 60, actualWorkMs: 75 * 60_000),
            PaceSample(course: "Algoritma ", baselineMinutes: 60, actualWorkMs: 90 * 60_000),
        ]
        let factor = PaceCalibration.factor(course: "Algoritma", samples: samples)
        XCTAssertNotNil(factor)
        XCTAssertEqual(factor!, 1.5, accuracy: 0.001)
        XCTAssertEqual(PaceCalibration.adjustedMinutes(baselineMinutes: 60, factor: factor), 90)

        // Verify all 6 accents meet WCAG 4.5:1 on Light & Dark canvas and white label on fill
        for accent in TazerAccent.allCases {
            XCTAssertGreaterThanOrEqual(CourseColors.contrast(accent.lightHex, 0xEDF2FB), 4.5, "Light canvas contrast failed for \(accent)")
            XCTAssertGreaterThanOrEqual(CourseColors.contrast(0xFFFFFF, accent.lightHex), 4.5, "Light fill contrast failed for \(accent)")
            XCTAssertGreaterThanOrEqual(CourseColors.contrast(accent.darkTextHex, 0x141923), 4.5, "Dark canvas contrast failed for \(accent)")
            XCTAssertGreaterThanOrEqual(CourseColors.contrast(0xFFFFFF, accent.darkFillHex), 4.5, "Dark fill contrast failed for \(accent)")
        }
    }
}
