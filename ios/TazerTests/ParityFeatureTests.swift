import XCTest
@testable import Tazer

/// Paritas Android v2.0.3: Smart Daily Briefing, paket tugas kelompok, scan gambar, dan pembaruan iOS.
final class ParityFeatureTests: XCTestCase {
    private let jakarta = TimeZone(identifier: "Asia/Jakarta")!

    // MARK: Daily Briefing

    func testNextTriggerIsStrictlyAfterNowAndRollsToTomorrow() {
        let day = CivilDate(year: 2026, month: 12, day: 21)
        let at0700 = day.epochMs(atLocalMinute: 7 * 60, timeZone: jakarta)
        XCTAssertEqual(DailyBriefing.nextTrigger(now: at0700 - 60_000, timeZone: jakarta, minute: 7 * 60), at0700)
        XCTAssertEqual(
            DailyBriefing.nextTrigger(now: at0700, timeZone: jakarta, minute: 7 * 60),
            day.addingDays(1).epochMs(atLocalMinute: 7 * 60, timeZone: jakarta)
        )
    }

    func testMorningBriefingListsSessionsMinutesAndTopPriority() {
        let day = CivilDate(year: 2026, month: 12, day: 21)
        let now = day.epochMs(atLocalMinute: 7 * 60, timeZone: jakarta)
        let tasks = [
            BriefingTask(id: "far", title: "Esai", deadlineAt: now + 10 * 86_400_000, createdAt: now - 86_400_000, remainingMinutes: 60, difficultyScore: 2, completedAt: nil),
            BriefingTask(id: "soon", title: "Laporan Praktikum", deadlineAt: now + 6 * 3_600_000, createdAt: now - 86_400_000, remainingMinutes: 120, difficultyScore: 4, completedAt: nil),
            BriefingTask(id: "done", title: "Selesai", deadlineAt: now + 3_600_000, createdAt: now - 86_400_000, remainingMinutes: 0, difficultyScore: 1, completedAt: now - 1000),
        ]
        let sessions = [
            BriefingSession(startAt: now + 3_600_000, minutes: 50, done: false, open: true),
            BriefingSession(startAt: now + 7_200_000, minutes: 70, done: false, open: true),
            BriefingSession(startAt: now + 3 * 86_400_000, minutes: 90, done: false, open: true),
        ]
        let message = DailyBriefing.morning(now: now, timeZone: jakarta, tasks: tasks, sessions: sessions)
        XCTAssertEqual(message.title, "Hari ini: 2 sesi fokus · 2 jam")
        XCTAssertTrue(message.body.hasPrefix("Prioritas #1: Laporan Praktikum"))

        let empty = DailyBriefing.morning(now: now, timeZone: jakarta, tasks: [], sessions: [])
        XCTAssertEqual(empty.title, "Hari ini belum ada sesi fokus")
        XCTAssertTrue(empty.body.contains("Belum ada tugas aktif"))
    }

    func testEveningBriefingBranches() {
        let day = CivilDate(year: 2026, month: 12, day: 21)
        let now = day.epochMs(atLocalMinute: 21 * 60, timeZone: jakarta)
        let morning = day.epochMs(atLocalMinute: 9 * 60, timeZone: jakarta)
        let none = DailyBriefing.evening(now: now, timeZone: jakarta, tasks: [], sessions: [])
        XCTAssertEqual(none.title, "Review malam: hari ini tanpa sesi fokus")

        let allDone = DailyBriefing.evening(now: now, timeZone: jakarta, tasks: [], sessions: [
            BriefingSession(startAt: morning, minutes: 50, done: true, open: false),
        ])
        XCTAssertEqual(allDone.title, "Semua target hari ini beres")
        XCTAssertEqual(allDone.body, "1 sesi fokus selesai. Istirahat yang cukup, lalu lanjutkan besok.")

        let partial = DailyBriefing.evening(now: now, timeZone: jakarta, tasks: [
            BriefingTask(id: "t", title: "T", deadlineAt: now, createdAt: morning, remainingMinutes: 0, difficultyScore: 1, completedAt: morning + 1000),
        ], sessions: [
            BriefingSession(startAt: morning, minutes: 50, done: true, open: false),
            BriefingSession(startAt: morning + 3_600_000, minutes: 50, done: false, open: true),
        ])
        XCTAssertEqual(partial.title, "Review malam: 1 dari 2 sesi selesai")
        XCTAssertTrue(partial.body.hasPrefix("1 tugas selesai hari ini. 1 sesi masih tersisa."))
    }

    func testDurationFormatting() {
        XCTAssertEqual(DailyBriefing.duration(45), "45 mnt")
        XCTAssertEqual(DailyBriefing.duration(120), "2 jam")
        XCTAssertEqual(DailyBriefing.duration(135), "2 jam 15 mnt")
    }

    func testBriefingSettingsAndSyncJournalPersistThroughLocalStore() throws {
        let dir = FileManager.default.temporaryDirectory.appendingPathComponent("tazer-test-\(UUID().uuidString)")
        let defaults = try XCTUnwrap(UserDefaults(suiteName: "tazer.test.\(UUID().uuidString)"))
        let store = LocalStore(directory: dir, defaults: defaults)
        XCTAssertEqual(store.loadBriefingSettings(), BriefingSettings())
        let saved = BriefingSettings(morningEnabled: true, morningMinute: 6 * 60 + 30, eveningEnabled: true, eveningMinute: 20 * 60)
        store.saveBriefingSettings(saved)
        XCTAssertEqual(store.loadBriefingSettings(), saved)

        var journal = SyncJournalState(cursor: 9)
        journal.entries["tasks|x"] = SyncEntryState(version: 2, writer: "w", tombstone: false, dirty: true, snapshot: "{}")
        store.saveSyncJournal(journal, uid: "u1")
        XCTAssertEqual(store.loadSyncJournal(uid: "u1"), journal)
        XCTAssertEqual(store.loadSyncJournal(uid: "u2"), SyncJournalState())
    }

    // MARK: Paket tugas kelompok

    func testTaskPackageRoundTripFromShareText() throws {
        let pack = TaskPackage(
            title: "Laporan Praktikum", course: "Basis Data", description: "Bab 1–3 😀",
            deadlineAt: 1_766_300_000_000, difficultyScore: 4, estimatedMinutes: 150,
            subtasks: ["Kumpulkan data", "Tulis analisis", "Kirim"]
        )
        let text = TaskPackages.shareText(pack, timeZone: jakarta)
        XCTAssertTrue(text.contains(TaskPackages.link))
        XCTAssertTrue(text.contains(TaskPackages.prefix))
        XCTAssertEqual(try TaskPackages.decode(text), pack)

        // Tautan saja (tanpa kode) juga terbaca, termasuk skema debug.
        let encoded = TaskPackages.encode(pack)
        XCTAssertEqual(try TaskPackages.decode("buka tazer-debug://import-task?d=\(encoded) ya"), pack)
    }

    func testTaskPackageValidationErrors() {
        XCTAssertThrowsError(try TaskPackages.decode("tidak ada kode")) { XCTAssertEqual($0 as? TaskPackageError, .notFound) }
        XCTAssertThrowsError(try TaskPackages.decode("TAZER-TASK-V1:@@@")) { XCTAssertEqual($0 as? TaskPackageError, .notFound) }
        func code(_ json: String) -> String { TaskPackages.prefix + TaskPackages.base64URLEncode(Data(json.utf8)) }
        XCTAssertThrowsError(try TaskPackages.decode(code(#"{"v":2}"#))) { XCTAssertEqual($0 as? TaskPackageError, .newerVersion) }
        let badDifficulty = #"{"v":1,"title":"A","course":"B","description":"","deadline":"2026-12-04T16:00:00Z","difficulty":9,"minutes":60,"subtasks":[]}"#
        XCTAssertThrowsError(try TaskPackages.decode(code(badDifficulty))) { XCTAssertEqual($0 as? TaskPackageError, .corrupt) }
        let steps = Array(repeating: "\"x\"", count: 41).joined(separator: ",")
        let head = #"{"v":1,"title":"A","course":"B","description":"","deadline":"2026-12-04T16:00:00Z","difficulty":3,"minutes":60,"subtasks":["#
        let tooMany = head + steps + "]}"
        XCTAssertThrowsError(try TaskPackages.decode(code(tooMany))) { XCTAssertEqual($0 as? TaskPackageError, .corrupt) }
    }

    func testTaskPackageFromTaskSortsAndCapsSubtasks() {
        let task = TaskItem(
            id: "t", ownerUid: "u", title: "J", course: "K", description: "", deadlineAt: 1_766_300_000_000,
            difficultyScore: 2, initialEstimatedMinutes: 30, remainingMinutes: 10, analysisSource: .offline, status: .pending,
            createdAt: 0, completedAt: nil, analyzerBaselineMinutes: nil
        )
        let subs = (0..<45).reversed().map { SubtaskItem(id: "s\($0)", ownerUid: "u", taskId: "t", title: "Langkah \($0)", completed: false, position: $0) }
        let pack = TaskPackages.from(task: task, subtasks: subs)
        XCTAssertEqual(pack.subtasks.count, 40)
        XCTAssertEqual(pack.subtasks.first, "Langkah 0")
        XCTAssertEqual(pack.estimatedMinutes, 30)
    }

    // MARK: Scan gambar

    func testScanTargetSizeKeepsAspectAndCapsLongestEdge() {
        XCTAssertEqual(ImageScan.targetSize(width: 800, height: 600).width, 800)
        let big = ImageScan.targetSize(width: 4000, height: 3000)
        XCTAssertEqual(big.width, 1280)
        XCTAssertEqual(big.height, 960)
        let tall = ImageScan.targetSize(width: 1000, height: 5000)
        XCTAssertEqual(tall.height, 1280)
        XCTAssertEqual(tall.width, 256)
    }

    func testScanRequestBodyRejectsEmptyOrOversized() throws {
        XCTAssertThrowsError(try ImageScan.requestBody(jpeg: Data(), localDate: "2026-12-21", timeZone: "Asia/Jakarta"))
        XCTAssertThrowsError(try ImageScan.requestBody(jpeg: Data(count: ImageScan.maxBytes + 1), localDate: "2026-12-21", timeZone: "Asia/Jakarta"))
        let ok = try ImageScan.requestBody(jpeg: Data([1, 2, 3]), localDate: "2026-12-21", timeZone: "Asia/Jakarta")
        let obj = try XCTUnwrap(try JSONSerialization.jsonObject(with: ok) as? [String: Any])
        XCTAssertEqual(obj.count, 4)
    }

    func testExtractionParsingValidationAndWarnings() throws {
        let valid = #"{"title":" Tugas ","course":"","description":"d","deadlineIso":"2026-02-30T10:00","difficultyScore":2,"estimatedMinutes":60,"subtasks":["a","b"],"warnings":["Buram"]}"#
        let parsed = try ImageScan.parseExtraction(Data(valid.utf8))
        XCTAssertEqual(parsed.title, "Tugas")
        XCTAssertNil(parsed.deadlineLocal) // 30 Februari tidak valid -> peringatan
        XCTAssertEqual(parsed.warnings.count, 2)
        XCTAssertTrue(parsed.subtasks.isEmpty) // hanya 2 langkah -> dibuang (harus 3–5)

        XCTAssertThrowsError(try ImageScan.parseExtraction(Data(#"{"title":"x","extra":1}"#.utf8)))
        XCTAssertThrowsError(try ImageScan.parseExtraction(Data(#"{"title":"","course":"","description":"","difficultyScore":1,"estimatedMinutes":1}"#.utf8)))
        XCTAssertThrowsError(try ImageScan.parseExtraction(Data(#"{"title":"x","course":"","description":"","difficultyScore":6,"estimatedMinutes":10}"#.utf8)))
    }

    func testLocalDeadlineConversionUsesProfileZone() throws {
        let ms = try XCTUnwrap(ImageScan.epochMs(fromLocal: "2026-12-04T23:00", timeZone: jakarta))
        XCTAssertEqual(CivilDate.localMinute(epochMs: ms, timeZone: jakarta), 23 * 60)
        XCTAssertEqual(CivilDate.from(epochMs: ms, timeZone: jakarta), CivilDate(year: 2026, month: 12, day: 4))
        XCTAssertNil(ImageScan.epochMs(fromLocal: "2026-12-04 23:00", timeZone: jakarta))
        XCTAssertTrue(ImageScan.isValidLocalDateTime("2028-02-29T00:00"))
        XCTAssertFalse(ImageScan.isValidLocalDateTime("2027-02-29T00:00"))
    }

    // MARK: Pembaruan iOS (pre-release ios-v*)

    func testIOSPrereleaseIsAcceptedButOtherPrereleasesAndDraftsAreNot() {
        let json = """
        [
          {"tag_name":"v9.9.9","draft":false,"prerelease":true,"body":"x","html_url":"u","assets":[{"name":"a.ipa","state":"uploaded","browser_download_url":"https://e/a.ipa"}]},
          {"tag_name":"ios-v2.0.4","draft":false,"prerelease":true,"body":"iOS","html_url":"https://github.com/r","assets":[{"name":"Tazer-iOS-v2.0.4.ipa","state":"uploaded","browser_download_url":"https://e/Tazer-iOS-v2.0.4.ipa"}]},
          {"tag_name":"ios-v3.0.0","draft":true,"prerelease":true,"body":"draft","html_url":"u","assets":[{"name":"b.ipa","state":"uploaded","browser_download_url":"https://e/b.ipa"}]}
        ]
        """
        let update = ReleaseUpdateChecker.parseIOSUpdate(releasesData: Data(json.utf8), currentVersion: "2.0.3")
        XCTAssertEqual(update?.version, "2.0.4")
        XCTAssertEqual(update?.downloadURL, "https://e/Tazer-iOS-v2.0.4.ipa")
    }
}
