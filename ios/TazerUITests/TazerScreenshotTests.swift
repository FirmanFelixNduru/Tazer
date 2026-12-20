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
