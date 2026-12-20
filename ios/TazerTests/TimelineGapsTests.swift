import XCTest
@testable import Tazer

final class TimelineGapsTests: XCTestCase {
    private let today = CivilDate(year: 2026, month: 12, day: 20)
    private let flexibleBlocks = [
        FlexibleBlock(id: "rt-1", routine: true, startMinute: 14 * 60, durationMinutes: 45),
        FlexibleBlock(id: "task-1", routine: false, startMinute: 15 * 60, durationMinutes: 90),
    ]

    func testGapClassification() {
        XCTAssertEqual(TimelineGaps.kind(gapMinutes: -5, jedaMinutes: 10), .overlap)
        XCTAssertEqual(TimelineGaps.kind(gapMinutes: 15, jedaMinutes: 10), .buffer) // free = 5 < 10
        XCTAssertEqual(TimelineGaps.kind(gapMinutes: 20, jedaMinutes: 10), .free)   // free = 10 >= 10
    }

    func testOfferBeforeGapAndInsideGapBeforeJedaEnds() {
        // Gap 09:40 (580) -> 12:00 (720), buffer = 10 -> target = 590 (09:50)
        let beforeGap = TimelineGaps.earliestMinute(day: today, today: today, nowMinute: 550)
        let offerBefore = TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: beforeGap, blocks: flexibleBlocks)
        XCTAssertNotNil(offerBefore)
        XCTAssertEqual(offerBefore?.slot.target, 590)
        XCTAssertEqual(offerBefore?.slot.usable, 130)
        XCTAssertNil(TimelineGaps.remaining(gapStart: 580, gapEnd: 720, bufferMinutes: 10, nowMinute: 550))

        // Inside gap during jeda (09:45 = 585): still starts at 09:50 (gapStart + buffer)
        let duringJeda = TimelineGaps.earliestMinute(day: today, today: today, nowMinute: 585)
        let offerJeda = TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: duringJeda, blocks: flexibleBlocks)
        XCTAssertEqual(offerJeda?.slot.target, 590)
        XCTAssertEqual(TimelineGaps.remaining(gapStart: 580, gapEnd: 720, bufferMinutes: 10, nowMinute: 585), 130)
    }

    func testOfferInsideRunningGapAfterJedaStartsNowNoRounding() {
        // v2.0.3: now = 11:57 (717) inside gap 580..720 -> no 5-min ceiling rounding!
        let earliest = TimelineGaps.earliestMinute(day: today, today: today, nowMinute: 717)
        let offer = TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: earliest, blocks: flexibleBlocks)
        XCTAssertNotNil(offer)
        XCTAssertEqual(offer?.slot.target, 717)
        XCTAssertEqual(offer?.slot.usable, 3)
        XCTAssertEqual(TimelineGaps.remaining(gapStart: 580, gapEnd: 720, bufferMinutes: 10, nowMinute: 717), 3)
        // Candidate of 45m overflows by 42m
        XCTAssertEqual(TimelineGaps.fitLabel(slot: offer!.slot, durationMinutes: 45), "⚠ Lebih +42 mnt")

        // Exactly at gapEnd (720): button disappears!
        let atEnd = TimelineGaps.earliestMinute(day: today, today: today, nowMinute: 720)
        XCTAssertNil(TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: atEnd, blocks: flexibleBlocks))
        XCTAssertNil(TimelineGaps.remaining(gapStart: 580, gapEnd: 720, bufferMinutes: 10, nowMinute: 720))

        // Past gapEnd (725): hidden
        XCTAssertNil(TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: 725, blocks: flexibleBlocks))
    }

    func testFutureAndPastDatesVisibility() {
        let tomorrow = today.addingDays(1)
        let yesterday = today.addingDays(-1)

        XCTAssertEqual(TimelineGaps.earliestMinute(day: tomorrow, today: today, nowMinute: 700), 0)
        XCTAssertNil(TimelineGaps.earliestMinute(day: yesterday, today: today, nowMinute: 700))

        let pastOffer = TimelineGaps.offer(gapStart: 580, gapEnd: 720, bufferMinutes: 10, earliestMinute: nil, blocks: flexibleBlocks)
        XCTAssertNil(pastOffer)
    }

    func testPlaceApplyAndRestorePreservesHardBlocks() {
        let slot = FreeSlot(gapStart: 580, gapEnd: 720, target: 640) // 10:40..12:00 (80m usable)
        XCTAssertEqual(TimelineGaps.fitLabel(slot: slot, durationMinutes: 45), "✓ Muat")
        XCTAssertEqual(TimelineGaps.fitLabel(slot: slot, durationMinutes: 90), "⚠ Lebih +10 mnt")

        let routineBlock = flexibleBlocks[0]
        let taskBlock = flexibleBlocks[1]
        let dayStartMs = today.startOfDayMs(timeZone: TimeZone(identifier: "Asia/Jakarta")!)

        var adj = DayAdjustments()
        adj = TimelineGaps.apply(day: adj, plan: TimelineGaps.place(slot: slot, block: routineBlock), dayStartMs: dayStartMs)
        XCTAssertEqual(adj.raisedRoutines["rt-1"], 640)

        // Verify DailyPlanner places raised routine at exact target while fixed schedule stays untouched
        let fixedRule = ScheduleRule(id: "fx", label: "Kuliah", dayOfWeek: today.isoDayOfWeek, startMinute: 720, endMinute: 810)
        let routineSpec = RoutineSpec(id: "rt-1", title: "Review", category: "Kuliah", durationMinutes: 90, daysMask: RoutineSpec.everyDay, part: .afternoon, fixedStartMinute: nil, priority: 2, active: true)
        let layers = DailyPlanner.dayLayers(day: today, rules: [fixedRule], events: [], routines: [routineSpec], bufferMinutes: 10, adjustments: adj)
        XCTAssertEqual(layers.fixed.first?.1, MinuteBlock(start: 720, end: 810))
        XCTAssertEqual(layers.routines.placed.first?.block, MinuteBlock(start: 640, end: 730))
        XCTAssertEqual(layers.routines.placed.first?.raised, true)

        // Apply task raise and restore both
        adj = TimelineGaps.apply(day: adj, plan: TimelineGaps.place(slot: slot, block: taskBlock), dayStartMs: dayStartMs)
        XCTAssertEqual(adj.taskNotBefore["task-1"], dayStartMs + 640 * 60_000)
        XCTAssertEqual(adj.raisedTasks["task-1"], TimelineGaps.noPreviousHold)

        let restored = TimelineGaps.restore(day: adj, routineIds: ["rt-1"], taskIds: ["task-1"])
        XCTAssertTrue(restored.raisedRoutines.isEmpty)
        XCTAssertTrue(restored.raisedTasks.isEmpty)
        XCTAssertNil(restored.taskNotBefore["task-1"])
    }
}
