import XCTest
@testable import Tazer

final class CodecAndBackendDTOTests: XCTestCase {
    private let jakarta = TimeZone(identifier: "Asia/Jakarta")!

    func testBackupJSONRoundTripAndValidation() throws {
        let nowMs: Int64 = 1_766_200_000_000
        let task = TaskItem(
            id: "11111111-1111-4111-8111-111111111111",
            ownerUid: "u1",
            title: "Tugas Algoritma",
            course: "Algoritma",
            description: "Implementasi graf",
            deadlineAt: nowMs + 86_400_000,
            difficultyScore: 4,
            initialEstimatedMinutes: 120,
            remainingMinutes: 90,
            analysisSource: .offline,
            status: .inProgress,
            createdAt: nowMs - 3_600_000,
            completedAt: nil,
            analyzerBaselineMinutes: 120
        )
        let sub = SubtaskItem(
            id: "22222222-2222-4222-8222-222222222222",
            ownerUid: "u1",
            taskId: task.id,
            title: "Buat unit test",
            completed: true,
            position: 0
        )
        let fixed = FixedScheduleItem(
            id: "33333333-3333-4333-8333-333333333333",
            ownerUid: "u1",
            label: "Kuliah Pagi",
            kind: .routine,
            dayOfWeek: 1,
            startMinute: 480,
            endMinute: 600
        )
        let event = CalendarEventItem(
            id: "44444444-4444-4444-8444-444444444444",
            ownerUid: "u1",
            title: "Seminar",
            startEpochDay: 20800,
            endEpochDay: 20800,
            startMinute: 600,
            description: "Aula Utama",
            endMinute: 720,
            colorIndex: 3
        )
        let routine = RoutineItem(
            id: "55555555-5555-4555-8555-555555555555",
            ownerUid: "u1",
            title: "Olahraga",
            category: "Olahraga",
            durationMinutes: 45,
            daysMask: RoutineSpec.everyDay,
            dayPart: .evening,
            fixedStartMinute: nil,
            priority: 2,
            active: true,
            createdAt: nowMs - 10_000
        )
        let doneSession = WorkSessionItem(
            id: "66666666-6666-4666-8666-666666666666",
            taskId: task.id,
            ownerUid: "u1",
            state: .done,
            plannedStartAt: nowMs - 7_200_000,
            plannedEndAt: nowMs - 4_200_000,
            plannedMinutes: 50,
            startedAt: nowMs - 7_200_000,
            endedAt: nowMs - 4_200_000,
            actualWorkMs: 3_000_000
        )
        let backup = BackupData(
            profile: UserProfile(ownerUid: "u1", zoneId: "Asia/Jakarta", activeStartMinute: 420, activeEndMinute: 1320),
            tasks: [task],
            subtasks: [sub],
            fixedSchedules: [fixed],
            events: [event],
            sessions: [doneSession],
            courseColors: ["algoritma": 2],
            routines: [routine]
        )

        let json = try TazerBackupCodec.encode(backup, exportedAtMs: nowMs)
        XCTAssertFalse(json.contains("ownerUid"))

        let decoded = try TazerBackupCodec.decode(json, ownerUid: "u2")
        XCTAssertEqual(decoded.tasks.count, 1)
        XCTAssertEqual(decoded.tasks[0].ownerUid, "u2")
        XCTAssertEqual(decoded.subtasks.count, 1)
        XCTAssertEqual(decoded.fixedSchedules.count, 1)
        XCTAssertEqual(decoded.events[0].colorIndex, 3)
        XCTAssertEqual(decoded.routines.count, 1)
        XCTAssertEqual(decoded.sessions.count, 1)
        XCTAssertEqual(decoded.courseColors["algoritma"], 2)

        // Newer schemaVersion must fail cleanly
        let futureJson = #"{"format":"tazer-backup","schemaVersion":99,"tasks":[]}"#
        XCTAssertThrowsError(try TazerBackupCodec.decode(futureJson))
    }

    func testIcsRoundTrip() {
        let day = CivilDate(year: 2026, month: 12, day: 21)
        let nowMs = day.epochMs(atLocalMinute: 8 * 60, timeZone: jakarta)
        let ics = IcsCodec.write(
            timeZone: jakarta,
            nowMs: nowMs,
            events: [
                IcsExportEvent(id: "e1", title: "Rapat, Sprint; Q4", startEpochDay: day.epochDay, endEpochDay: day.epochDay, startMinute: 9 * 60, description: "Baris 1\nBaris 2", endMinute: 10 * 60 + 30),
                IcsExportEvent(id: "e2", title: "Libur Nasional", startEpochDay: day.addingDays(1).epochDay, endEpochDay: day.addingDays(2).epochDay, startMinute: nil, description: "", endMinute: nil),
            ],
            blocks: [
                IcsExportBlock(id: "b1", label: "Kuliah Basis Data", dayOfWeek: 1, startMinute: 8 * 60, endMinute: 9 * 60 + 40),
            ],
            sessions: [
                IcsExportSession(id: "s1", title: "Implementasi Graf", course: "Algoritma", startAt: nowMs + 3_600_000, endAt: nowMs + 6_600_000),
            ]
        )

        XCTAssertTrue(ics.contains("BEGIN:VCALENDAR\r\n"))
        XCTAssertTrue(ics.contains("RRULE:FREQ=WEEKLY;BYDAY=MO"))

        let parsed = IcsCodec.parse(ics, profileZone: jakarta)
        XCTAssertEqual(parsed.skipped, 0)
        XCTAssertTrue(parsed.items.contains { item in
            if case .weeklyBlock(_, let title, let dow, let s, let e) = item {
                return title == "Kuliah Basis Data" && dow == 1 && s == 480 && e == 580
            }
            return false
        })
        XCTAssertTrue(parsed.items.contains { item in
            if case .event(_, let title, let sDay, let eDay, let sMin, _, _) = item {
                return title == "Libur Nasional" && sDay == day.addingDays(1) && eDay == day.addingDays(2) && sMin == nil
            }
            return false
        })
        XCTAssertTrue(parsed.items.contains { item in
            if case .event(_, let title, _, _, let sMin, let eMin, let desc) = item {
                return title == "Rapat, Sprint; Q4" && sMin == 540 && eMin == 630 && desc.contains("Baris 2")
            }
            return false
        })
    }

    func testBackendDTOAndReleaseCheckerCompatibility() throws {
        // Backend /subscription response
        let subJSON = #"{"tier":"PRO","monthlyLimit":100,"remaining":98,"resetsAt":"2027-01-01T00:00:00Z"}"#
        let sub = try JSONDecoder().decode(SubscriptionDTO.self, from: Data(subJSON.utf8))
        XCTAssertEqual(sub.tier, .pro)
        XCTAssertEqual(sub.monthlyLimit, 100)
        XCTAssertEqual(sub.remaining, 98)

        // Backend /analyze-task request & response
        let req = AnalyzeTaskRequestDTO(title: "Sorting", course: "Algoritma", description: "Unit test", deadlineAt: "2026-12-25T10:00:00Z")
        let reqData = try JSONEncoder().encode(req)
        let reqObj = try JSONSerialization.jsonObject(with: reqData) as? [String: Any]
        XCTAssertEqual(reqObj?["title"] as? String, "Sorting")

        let respJSON = #"{"difficultyScore":4,"estimatedMinutes":150,"subtasks":["A","B","C"]}"#
        let resp = try JSONDecoder().decode(AnalyzeTaskResponseDTO.self, from: Data(respJSON.utf8))
        XCTAssertEqual(resp.difficultyScore, 4)
        XCTAssertEqual(resp.subtasks?.count, 3)

        // Backend error envelope
        let errJSON = #"{"error":{"code":"PRO_REQUIRED","message":"Analisis melalui server memerlukan PRO."}}"#
        let errEnv = try JSONDecoder().decode(BackendErrorEnvelopeDTO.self, from: Data(errJSON.utf8))
        XCTAssertEqual(errEnv.error.code, "PRO_REQUIRED")

        // GitHub Releases iOS updater ignores Android-only releases and picks newer ios-vX.Y.Z .ipa
        let releasesJSON = """
        [
          {"tag_name":"v2.0.5","draft":false,"prerelease":false,"body":"Android only","html_url":"https://github.com/FirmanFelixNduru/Tazer/releases/tag/v2.0.5","assets":[{"name":"Tazer-v2.0.5-release.apk","state":"uploaded","browser_download_url":"https://example.com/a.apk"}]},
          {"tag_name":"ios-v2.0.4","draft":false,"prerelease":false,"body":"iOS update","html_url":"https://github.com/FirmanFelixNduru/Tazer/releases/tag/ios-v2.0.4","assets":[{"name":"Tazer-iOS-v2.0.4.ipa","state":"uploaded","browser_download_url":"https://example.com/a.ipa"}]}
        ]
        """
        let update = ReleaseUpdateChecker.parseIOSUpdate(releasesData: Data(releasesJSON.utf8), currentVersion: "2.0.3")
        XCTAssertEqual(update?.version, "2.0.4")
        XCTAssertEqual(update?.tagName, "ios-v2.0.4")
        XCTAssertNil(ReleaseUpdateChecker.parseIOSUpdate(releasesData: Data(releasesJSON.utf8), currentVersion: "2.0.4"))
    }
}
