import XCTest
@testable import Tazer

/// Tazer v2.2.3: the date strip's month label comes from the centred day, never from the active day.
final class DateStripMonthTests: XCTestCase {
    /// Strip geometry like the real one: 48 pt cells, 8 pt gaps, `day` centred in a 350 pt viewport.
    private func centers(around day: CivilDate, offset: CGFloat = 0) -> [Int64: CGFloat] {
        Dictionary(uniqueKeysWithValues: (Int64(-5)...5).map { (day.epochDay + $0, 175 + CGFloat($0) * 56 - offset) })
    }

    private func label(_ day: CivilDate) -> String? {
        visibleCenterDay(centers: centers(around: day), viewportWidth: 350).map { formattedMonthYear(YearMonth(date: $0)) }
    }

    func testNoLayoutMeansNoCentreSoTheActiveMonthIsShown() {
        let day = CivilDate(year: 2026, month: 12, day: 21)
        XCTAssertNil(visibleCenterDay(centers: [:], viewportWidth: 350))
        XCTAssertNil(visibleCenterDay(centers: centers(around: day), viewportWidth: 0))
    }

    func testCentreFlipsHalfwayToTheNextDay() {
        let day = CivilDate(year: 2026, month: 12, day: 31)
        XCTAssertEqual(visibleCenterDay(centers: centers(around: day), viewportWidth: 350), day)
        XCTAssertEqual(visibleCenterDay(centers: centers(around: day, offset: 27), viewportWidth: 350), day)
        XCTAssertEqual(visibleCenterDay(centers: centers(around: day, offset: 29), viewportWidth: 350), day.addingDays(1))
        XCTAssertEqual(visibleCenterDay(centers: centers(around: day, offset: -29), viewportWidth: 350), day.addingDays(-1))
    }

    func testLabelCrossesMonthAndYearBoundariesInBothDirections() {
        XCTAssertEqual(label(CivilDate(year: 2026, month: 11, day: 30)), "November 2026")
        XCTAssertEqual(label(CivilDate(year: 2026, month: 12, day: 1)), "Desember 2026")
        XCTAssertEqual(label(CivilDate(year: 2026, month: 12, day: 31)), "Desember 2026")
        XCTAssertEqual(label(CivilDate(year: 2027, month: 1, day: 1)), "Januari 2027")
        XCTAssertEqual(label(CivilDate(year: 2027, month: 2, day: 28)), "Februari 2027")
        XCTAssertEqual(label(CivilDate(year: 2027, month: 3, day: 1)), "Maret 2027")
        let today = CivilDate(year: 2026, month: 12, day: 21)
        XCTAssertEqual(label(today.addingDays(30)), "Januari 2027")
        XCTAssertEqual(label(today.addingDays(-30)), "November 2026")
    }

    func testTitleNamesTheYearOnlyOutsideTheCurrentOne() {
        let today = CivilDate(year: 2026, month: 12, day: 21)
        XCTAssertEqual(todayTitle(today, today: today), "Senin, 21 Desember")
        XCTAssertEqual(todayTitle(CivilDate(year: 2027, month: 1, day: 1), today: today), "Jumat, 1 Januari 2027")
    }
}
