import XCTest

final class TazerScreenshotTests: XCTestCase {
    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    func testCaptureLightModeScreens() {
        captureFlow(themeArg: "Light", prefix: "light")
    }

    func testCaptureDarkModeScreens() {
        captureFlow(themeArg: "Dark", prefix: "dark")
    }

    func testCaptureV210LightScreens() {
        captureV210Flow(themeArg: "Light", prefix: "light")
    }

    func testCaptureV210DarkScreens() {
        captureV210Flow(themeArg: "Dark", prefix: "dark")
    }

    /// v2.2.0: with Reduce Motion (launch flag `-UITestReduceMotion`) every animated flow still works and settles.
    func testReduceMotionKeepsFlowsUsable() {
        let app = XCUIApplication()
        app.launchArguments = ["-UITestMode", "-UITestTheme", "Light", "-UITestReduceMotion"]
        app.launch()

        let raise = element(app, "btn-naikkan-jadwal")
        XCTAssertTrue(raise.waitForExistence(timeout: 8), "Expected Naikkan jadwal? on Hari Ini under Reduce Motion")
        raise.tap()
        XCTAssertTrue(element(app, "raise-step1-title").waitForExistence(timeout: 5), "Step 1 must open without animation")
        let cand = element(app, "raise-candidate-0")
        XCTAssertTrue(cand.waitForExistence(timeout: 3))
        cand.tap()
        XCTAssertTrue(element(app, "raise-step2-title").waitForExistence(timeout: 5), "Step 2 must appear under Reduce Motion")
        let no = element(app, "raise-btn-no")
        if no.exists { no.tap() }
        let close = app.buttons["Tutup"]
        if close.waitForExistence(timeout: 3) { close.tap() }

        let tasks = element(app, "tab-1")
        XCTAssertTrue(tasks.waitForExistence(timeout: 5))
        tasks.tap()
        let stats = element(app, "tab-3")
        XCTAssertTrue(stats.waitForExistence(timeout: 5))
        stats.tap()
        XCTAssertTrue(element(app, "statistik-refleksi").waitForExistence(timeout: 5), "Statistik must render without bar animation")
        saveScreenshot(named: "reducemotion_review")
    }

    func testDateStripMonthLabelFollowsScrollLight() {
        dateStripFlow(themeArg: "Light", prefix: "light")
    }

    func testDateStripMonthLabelFollowsScrollDark() {
        dateStripFlow(themeArg: "Dark", prefix: "dark")
    }

    /// v2.2.3: scrolling the strip moves only its month label (Des -> Jan -> Nov); a tapped date, Hari Ini and the
    /// Kalender tab move the active day and bring strip and label along. The demo day is 2026-12-20.
    private func dateStripFlow(themeArg: String, prefix: String) {
        let app = XCUIApplication()
        app.launchArguments = ["-UITestMode", "-UITestTheme", themeArg]
        app.launch()

        let title = element(app, "today-title")
        let label = element(app, "strip-month-label")
        let demoDay = element(app, "strip-day-20807")
        XCTAssertTrue(title.waitForExistence(timeout: 8))
        if !demoDay.waitForExistence(timeout: 5) {
            saveScreenshot(named: "\(prefix)_strip_browse")
            let shown = app.buttons.matching(NSPredicate(format: "identifier BEGINSWITH 'strip-day-'")).allElementsBoundByIndex.map(\.identifier)
            XCTFail("The strip must start on the active day, shows \(shown.prefix(12))")
        }
        XCTAssertEqual(title.label, "Minggu, 20 Desember")
        XCTAssertEqual(label.label, "Desember 2026")

        XCTAssertGreaterThan(Self.colorDistance(demoDay, element(app, "strip-day-20808")), 60,
                             "The active day needs its filled pill, or its light label is invisible")

        let width = app.frame.width
        let y = demoDay.frame.midY
        func drag(from: CGFloat, to: CGFloat) {
            let origin = app.coordinate(withNormalizedOffset: .zero)
            origin.withOffset(CGVector(dx: width * from, dy: y))
                .press(forDuration: 0.05, thenDragTo: origin.withOffset(CGVector(dx: width * to, dy: y)))
        }
        /// Fully visible strip cells as (epoch day, element).
        func cells() -> [(Int, XCUIElement)] {
            app.buttons.matching(NSPredicate(format: "identifier BEGINSWITH 'strip-day-'")).allElementsBoundByIndex.compactMap { cell in
                guard let epoch = Int(cell.identifier.dropFirst("strip-day-".count)),
                      cell.frame.minX >= 16, cell.frame.maxX <= width - 16 else { return nil }
                return (epoch, cell)
            }
        }
        func assertBrowsing(_ step: String) {
            usleep(700_000)
            XCTAssertEqual(title.label, "Minggu, 20 Desember", "\(step): scrolling must not change the active day")
            guard let centred = cells().min(by: { abs($0.1.frame.midX - width / 2) < abs($1.1.frame.midX - width / 2) }) else {
                return XCTFail("\(step): no strip cell on screen")
            }
            XCTAssertEqual(label.label, Self.monthYear(centred.0), "\(step): label must name the centred day's month")
        }
        func browse(to month: String, forward: Bool) {
            for _ in 0..<14 where label.label != month {
                if forward { drag(from: 0.8, to: 0.2) } else { drag(from: 0.2, to: 0.8) }
                assertBrowsing("Towards \(month)")
            }
            XCTAssertEqual(label.label, month)
        }

        browse(to: "Januari 2027", forward: true)
        saveScreenshot(named: "\(prefix)_strip_browse")
        browse(to: "Desember 2026", forward: false)
        browse(to: "November 2026", forward: false)

        let today = element(app, "strip-today")
        today.tap()
        XCTAssertTrue(waitForLabel(label, "Desember 2026"), "Hari Ini must bring a browsed strip back")
        XCTAssertTrue(demoDay.waitForExistence(timeout: 3))

        browse(to: "Januari 2027", forward: true)
        guard let pick = cells().first(where: { Self.monthYear($0.0) == "Januari 2027" }) else {
            return XCTFail("No January cell to tap")
        }
        pick.1.tap()
        XCTAssertTrue(waitForLabel(title, Self.title(pick.0)), "Tapping must select that date, got \(title.label)")
        XCTAssertTrue(waitForLabel(label, "Januari 2027"))
        today.tap()
        XCTAssertTrue(waitForLabel(title, "Minggu, 20 Desember"))
        XCTAssertTrue(waitForLabel(label, "Desember 2026"))

        // Kalender -> pick 15 Dec -> back: strip and label open on that day.
        element(app, "tab-2").tap()
        let calendarDay = element(app, "calendar-day-20802")
        XCTAssertTrue(calendarDay.waitForExistence(timeout: 5))
        calendarDay.tap()
        element(app, "tab-0").tap()
        XCTAssertTrue(waitForLabel(title, "Selasa, 15 Desember"), "Got \(title.label)")
        XCTAssertEqual(label.label, "Desember 2026")
        XCTAssertTrue(element(app, "strip-day-20802").waitForExistence(timeout: 3))
    }

    private func waitForLabel(_ element: XCUIElement, _ text: String) -> Bool {
        let done = XCTNSPredicateExpectation(predicate: NSPredicate(format: "label == %@", text), object: element)
        return XCTWaiter().wait(for: [done], timeout: 5) == .completed
    }

    /// Largest channel difference (0...255) between two cells' backgrounds, sampled beside the label.
    private static func colorDistance(_ a: XCUIElement, _ b: XCUIElement) -> Int {
        func sample(_ element: XCUIElement) -> [Int] {
            guard let image = element.screenshot().image.cgImage else { return [0, 0, 0] }
            var pixel = [UInt8](repeating: 0, count: 4)
            let context = CGContext(data: &pixel, width: 1, height: 1, bitsPerComponent: 8, bytesPerRow: 4,
                                    space: CGColorSpaceCreateDeviceRGB(), bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue)
            // Draw the image so that the point at 12% width, half height lands on the single pixel.
            let w = CGFloat(image.width), h = CGFloat(image.height)
            context?.draw(image, in: CGRect(x: -w * 0.12, y: -h * 0.5, width: w, height: h))
            return pixel.prefix(3).map(Int.init)
        }
        return zip(sample(a), sample(b)).map { abs($0 - $1) }.max() ?? 0
    }

    private static func format(_ epochDay: Int, _ pattern: String) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "id_ID")
        formatter.timeZone = TimeZone(identifier: "UTC")
        formatter.dateFormat = pattern
        return formatter.string(from: Date(timeIntervalSince1970: Double(epochDay) * 86_400))
    }

    private static func monthYear(_ epochDay: Int) -> String { format(epochDay, "MMMM yyyy") }
    private static func title(_ epochDay: Int) -> String { format(epochDay, "EEEE, d MMMM yyyy") }

    /// v2.1.0: each new sheet is captured in a fresh launch so no dismissal gesture is needed.
    private func captureV210Flow(themeArg: String, prefix: String) {
        func launch() -> XCUIApplication {
            let app = XCUIApplication()
            app.launchArguments = ["-UITestMode", "-UITestTheme", themeArg]
            app.launch()
            return app
        }

        // v2.1.1: Mode and Lagi Sibuk live behind the single Atur Hari entry; Refleksi Mingguan is inside Statistik.
        var app = launch()
        let atur = element(app, "btn-atur-hari")
        XCTAssertTrue(atur.waitForExistence(timeout: 8), "Expected Atur Hari control on Hari Ini")
        XCTAssertFalse(element(app, "chip-lagi-sibuk").exists, "v2.1.0 chip strip must be gone")
        XCTAssertFalse(element(app, "chip-refleksi").exists, "Refleksi chip must be gone from Hari Ini")
        atur.tap()
        XCTAssertTrue(element(app, "busy-restOfDay").waitForExistence(timeout: 5), "Expected Lagi Sibuk inside Atur Hari")
        XCTAssertTrue(element(app, "daymode-WEEKEND").exists, "Expected Mode list inside Atur Hari")
        saveScreenshot(named: "\(prefix)_busy")
        app.terminate()

        app = launch()
        let modeCaption = element(app, "chip-day-mode")
        XCTAssertTrue(modeCaption.waitForExistence(timeout: 8))
        modeCaption.tap()
        XCTAssertTrue(element(app, "daymode-WEEKEND").waitForExistence(timeout: 5), "Expected Atur Hari from the mode caption")
        saveScreenshot(named: "\(prefix)_daymode")
        app.terminate()

        app = launch()
        let statsTab = element(app, "tab-3")
        XCTAssertTrue(statsTab.waitForExistence(timeout: 8))
        statsTab.tap()
        XCTAssertTrue(element(app, "statistik-refleksi").waitForExistence(timeout: 5), "Expected Refleksi Mingguan card inside Statistik")
        saveScreenshot(named: "\(prefix)_review")
        app.terminate()

        app = launch()
        let settingsBtn = element(app, "nav-settings")
        XCTAssertTrue(settingsBtn.waitForExistence(timeout: 8))
        settingsBtn.tap()
        let calendarGroup = element(app, "settings-group-5")
        XCTAssertTrue(calendarGroup.waitForExistence(timeout: 5), "Expected Integrasi Kalender group")
        calendarGroup.tap()
        XCTAssertTrue(element(app, "field-ical-url").waitForExistence(timeout: 5))
        saveScreenshot(named: "\(prefix)_calendar_integration")
        app.terminate()
    }

    private func captureFlow(themeArg: String, prefix: String) {
        let app = XCUIApplication()
        app.launchArguments = ["-UITestMode", "-UITestTheme", themeArg]
        app.launch()

        // 1. Hari Ini (Today) with running Waktu luang & ↑ Naikkan jadwal?
        let raiseButton = element(app, "btn-naikkan-jadwal")
        XCTAssertTrue(raiseButton.waitForExistence(timeout: 8), "Expected ↑ Naikkan jadwal? button on Hari Ini")
        saveScreenshot(named: "\(prefix)_today")

        // 2. Naikkan Jadwal Half-Sheet Step 1
        raiseButton.tap()
        let step1Title = element(app, "raise-step1-title")
        XCTAssertTrue(step1Title.waitForExistence(timeout: 5), "Expected Naikkan Jadwal step 1 sheet")
        saveScreenshot(named: "\(prefix)_raise_step1")

        // 3. Naikkan Jadwal Half-Sheet Step 2 (pick candidate 1 which overflows for red Perlu Diperhatikan box, fallback candidate 0)
        let cand1 = element(app, "raise-candidate-1")
        let cand0 = element(app, "raise-candidate-0")
        if cand1.waitForExistence(timeout: 3) {
            cand1.tap()
        } else {
            XCTAssertTrue(cand0.waitForExistence(timeout: 3))
            cand0.tap()
        }
        let step2Title = element(app, "raise-step2-title")
        XCTAssertTrue(step2Title.waitForExistence(timeout: 5), "Expected Ingin menaikkan jadwal? step 2 sheet")
        saveScreenshot(named: "\(prefix)_raise_step2")

        // Close sheet cleanly (back -> Tutup)
        let noBtn = element(app, "raise-btn-no")
        if noBtn.exists { noBtn.tap() }
        let closeBtn = app.buttons["Tutup"]
        if closeBtn.waitForExistence(timeout: 3) { closeBtn.tap() }

        // 4. Tugas (Tasks)
        let tasksTab = element(app, "tab-1")
        XCTAssertTrue(tasksTab.waitForExistence(timeout: 5))
        tasksTab.tap()
        sleep(1)
        saveScreenshot(named: "\(prefix)_tasks")

        // 5. Kalender (Calendar)
        let calendarTab = element(app, "tab-2")
        XCTAssertTrue(calendarTab.waitForExistence(timeout: 5))
        calendarTab.tap()
        sleep(1)
        saveScreenshot(named: "\(prefix)_calendar")

        // 6. Pengaturan (Settings — 5 groups)
        let settingsBtn = element(app, "nav-settings")
        XCTAssertTrue(settingsBtn.waitForExistence(timeout: 5))
        settingsBtn.tap()
        let group0 = element(app, "settings-group-0")
        XCTAssertTrue(group0.waitForExistence(timeout: 5))
        // Expand Group 1 (Tampilan & Tema) so theme + 6 accents are visible in verification composite
        group0.tap()
        sleep(1)
        saveScreenshot(named: "\(prefix)_settings")
    }

    private func element(_ app: XCUIApplication, _ id: String) -> XCUIElement {
        app.descendants(matching: .any).matching(identifier: id).firstMatch
    }

    private func saveScreenshot(named name: String) {
        let screenshot = XCUIScreen.main.screenshot()
        let attachment = XCTAttachment(screenshot: screenshot)
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
