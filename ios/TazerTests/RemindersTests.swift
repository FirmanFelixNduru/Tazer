import XCTest
@testable import Tazer

final class RemindersTests: XCTestCase {
    private let minuteMs: Int64 = 60_000

    func testNeverIntervalFiresExactlyOnceAtLeadTime() {
        let startAt: Int64 = 1000 * minuteMs
        let repeatUntil: Int64 = 1200 * minuteMs
        let times = ReminderSchedule.fireTimes(
            startAt: startAt,
            leadMinutes: 15,
            intervalMinutes: ReminderSchedule.never,
            repeatUntil: repeatUntil
        )
        XCTAssertEqual(times, [985 * minuteMs])
        let settings = ReminderSettings(enabled: true, leadMinutes: 15, intervalMinutes: ReminderSchedule.never, sound: .chime)
        XCTAssertTrue(settings.isNever)
        XCTAssertTrue(settings.summary.contains("Never"))
    }

    func testRepeatingIntervalContinuesPastStartUntilSafetyStop() {
        let startAt: Int64 = 1000 * minuteMs
        let endAt: Int64 = 1030 * minuteMs
        let dayEndAt: Int64 = 1060 * minuteMs // midnight caps before end+120m
        let stop = ReminderSchedule.repeatUntil(startAt: startAt, endAt: endAt, dayEndAt: dayEndAt)
        XCTAssertEqual(stop, dayEndAt)

        let times = ReminderSchedule.fireTimes(startAt: startAt, leadMinutes: 10, intervalMinutes: 5, repeatUntil: stop)
        // Before start: 990, 995; at start: 1000; after start (< 1060): 1005, 1010, ..., 1055
        XCTAssertEqual(times.first, 990 * minuteMs)
        XCTAssertTrue(times.contains(1000 * minuteMs))
        XCTAssertTrue(times.contains(1005 * minuteMs))
        XCTAssertEqual(times.last, 1055 * minuteMs)

        // Non-startable block (Fixed/Event): repeatUntil == startAt -> stops at startAt
        let fixedTimes = ReminderSchedule.fireTimes(startAt: startAt, leadMinutes: 10, intervalMinutes: 5, repeatUntil: startAt)
        XCTAssertEqual(fixedTimes, [990 * minuteMs, 995 * minuteMs, 1000 * minuteMs])
    }

    func testDismissalAndIOS64QuotaCap() {
        let now: Int64 = 900 * minuteMs
        let tz = TimeZone(identifier: "Asia/Jakarta")!
        let settings = ReminderSettings(enabled: true, leadMinutes: 10, intervalMinutes: 5, sound: .bell)

        // Generate many targets that would exceed 64 notifications without quota control
        let targets: [ReminderTarget] = (0..<10).map { idx in
            let start = (1000 + Int64(idx) * 30) * minuteMs
            return ReminderTarget(
                id: "rt-\(idx)",
                title: "Rutinitas \(idx)",
                kind: "Rutinitas",
                startAt: start,
                repeatUntil: start + 120 * minuteMs
            )
        }

        let planned = ReminderSchedule.planIOSNotifications(
            targets: targets,
            settings: settings,
            now: now,
            dismissed: ["rt-0"],
            timeZone: tz
        )
        XCTAssertLessThanOrEqual(planned.count, ReminderSchedule.maxPendingIOSReminders)
        XCTAssertFalse(planned.contains { $0.targetId == "rt-0" })
        // Must be strictly chronological
        for i in 1..<planned.count {
            XCTAssertLessThanOrEqual(planned[i - 1].fireAt, planned[i].fireAt)
        }
    }

    func testAllSixBundledWavSoundsPresentInAppBundle() {
        XCTAssertEqual(ReminderSound.allBundledWavFiles.count, 6)
        let bundle = Bundle(for: AppStore.self)
        for fileName in ReminderSound.allBundledWavFiles {
            let base = (fileName as NSString).deletingPathExtension
            let ext = (fileName as NSString).pathExtension
            let url = bundle.url(forResource: base, withExtension: ext) ?? Bundle.main.url(forResource: base, withExtension: ext)
            XCTAssertNotNil(url, "Missing bundled WAV asset: \(fileName)")
        }
    }
}
