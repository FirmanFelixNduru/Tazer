import XCTest
@testable import Tazer

/// Tazer v2.2.0: motion tokens and pure motion rules (profil A, Tactile Neumorphic Spring).
final class MotionTests: XCTestCase {
    func testPressScaleGoesToNinetySevenPercentAndSkipsUnderReducedMotion() {
        XCTAssertEqual(TzMotion.pressScale(progress: 0, reduced: false), 1, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.pressScale(progress: 1, reduced: false), 0.97, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.pressScale(progress: 1, reduced: true), 1, accuracy: 0.0001)
    }

    func testShadowFadesToTwentyPercentAndClampsOvershoot() {
        XCTAssertEqual(TzMotion.shadowFactor(progress: 0), 1, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.shadowFactor(progress: 1), 0.2, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.shadowFactor(progress: -0.3), 1, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.shadowFactor(progress: 1.4), 0.2, accuracy: 0.0001)
    }

    func testStaggerIsFourteenMillisecondsCappedAtSixAndZeroWhenReduced() {
        XCTAssertEqual(TzMotion.staggerDelayMs(index: 0, reduced: false), 0)
        XCTAssertEqual(TzMotion.staggerDelayMs(index: 1, reduced: false), 14)
        XCTAssertEqual(TzMotion.staggerDelayMs(index: 6, reduced: false), 84)
        XCTAssertEqual(TzMotion.staggerDelayMs(index: 40, reduced: false), 84)
        XCTAssertEqual(TzMotion.staggerDelayMs(index: 3, reduced: true), 0)
        XCTAssertEqual(TzMotion.staggerDelayMs(index: -2, reduced: false), 0)
    }

    func testStepDirectionForTwoStepSheet() {
        XCTAssertEqual(TzMotion.stepDirection(from: 0, to: 1), 1)
        XCTAssertEqual(TzMotion.stepDirection(from: 1, to: 0), -1)
    }

    func testRingFractionClampsAndTreatsEmptyPlanAsFull() {
        XCTAssertEqual(TzMotion.ringFraction(remainingMs: 1_500_000, totalMs: 1_500_000), 0, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.ringFraction(remainingMs: 750_000, totalMs: 1_500_000), 0.5, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.ringFraction(remainingMs: -5_000, totalMs: 1_500_000), 1, accuracy: 0.0001)
        XCTAssertEqual(TzMotion.ringFraction(remainingMs: 10, totalMs: 0), 1, accuracy: 0.0001)
    }

    func testSpringResponseMatchesComposeStiffness() {
        // Compose spring(0.90, 1400) -> response 0.17; spring(0.85, 700) -> 0.24; spring(0.60, 800) -> 0.22.
        XCTAssertEqual(TzMotion.response(forStiffness: 1400), 0.17, accuracy: 0.005)
        XCTAssertEqual(TzMotion.response(forStiffness: 700), 0.24, accuracy: 0.005)
        XCTAssertEqual(TzMotion.response(forStiffness: 800), 0.22, accuracy: 0.005)
        XCTAssertEqual(TzMotion.response(forStiffness: 0), 0)
    }

    func testReducedMotionFollowsSystemFlag() {
        XCTAssertTrue(TzMotion.isReduced(system: true))
        // Without the XCUITest launch flag the unit-test process follows the system value alone.
        XCTAssertFalse(TzMotion.isReduced(system: false))
    }

    func testHapticsDefaultOnAndRespectOptOut() {
        let key = TzHaptics.key
        let saved = UserDefaults.standard.object(forKey: key)
        defer {
            if let saved { UserDefaults.standard.set(saved, forKey: key) } else { UserDefaults.standard.removeObject(forKey: key) }
        }
        UserDefaults.standard.removeObject(forKey: key)
        XCTAssertTrue(TzHaptics.enabled)
        TzHaptics.enabled = false
        XCTAssertFalse(TzHaptics.enabled)
    }
}

/// v2.2.2 regression: Hari Ini must stay click-to-select only (no swipe-to-change-day gesture).
final class TodayNoSwipeDayChangeTests: XCTestCase {
    func testTodayViewHasNoHorizontalDragGestureThatChangesTheDay() throws {
        let url = URL(fileURLWithPath: #filePath)
            .deletingLastPathComponent().deletingLastPathComponent()
            .appendingPathComponent("Tazer/Sources/UI/TodayView.swift")
        let source = try String(contentsOf: url, encoding: .utf8)
        XCTAssertFalse(source.contains("DragGesture"), "swipe must not change the selected day")
        XCTAssertFalse(source.contains("selectedDay = day.addingDays"), "only tapping a date may change selectedDay")
    }
}
