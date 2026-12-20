import XCTest
@testable import Tazer

/// Round-trip DTO + merge Cloud Sync terhadap kontrak `docs/DATA_AND_API_CONTRACT.md` (Sinkronisasi cloud).
final class SyncEngineTests: XCTestCase {
    private let uid = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa"
    private let writerA = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"
    private let writerB = "cccccccc-cccc-4ccc-8ccc-cccccccccccc"
    private let t1 = "11111111-1111-4111-8111-111111111111"
    private let s1 = "22222222-2222-4222-8222-222222222222"
    private let f1 = "33333333-3333-4333-8333-333333333333"
    private let e1 = "44444444-4444-4444-8444-444444444444"
    private let w1 = "55555555-5555-4555-8555-555555555555"
    private let w2 = "66666666-6666-4666-8666-666666666666"

    private func makeWorkspace() -> WorkspaceData {
        var ws = WorkspaceData(ownerUid: uid, zoneId: "Asia/Jakarta")
        ws.tasks = [TaskItem(
            id: t1, ownerUid: uid, title: "Laporan", course: "Kuliah", description: "Bab 1",
            deadlineAt: 1_766_300_000_000, difficultyScore: 3, initialEstimatedMinutes: 120, remainingMinutes: 90,
            analysisSource: .offline, status: .pending, createdAt: 1_766_000_000_000, completedAt: nil,
            analyzerBaselineMinutes: 120
        )]
        ws.subtasks = [SubtaskItem(id: s1, ownerUid: uid, taskId: t1, title: "Outline", completed: true, position: 0)]
        ws.fixedSchedules = [FixedScheduleItem(id: f1, ownerUid: uid, label: "Kuliah", kind: .routine, dayOfWeek: 1, startMinute: 480, endMinute: 600)]
        ws.events = [CalendarEventItem(
            id: e1, ownerUid: uid, title: "Seminar", startEpochDay: 20800, endEpochDay: 20800, startMinute: 600,
            description: "Aula", endMinute: 660, colorIndex: 2
        )]
        ws.sessions = [
            WorkSessionItem(id: w1, taskId: t1, ownerUid: uid, state: .pending, plannedStartAt: 1_766_100_000_000, plannedEndAt: 1_766_103_000_000, plannedMinutes: 50),
            WorkSessionItem(id: w2, taskId: t1, ownerUid: uid, state: .running, plannedStartAt: 1_766_110_000_000, plannedEndAt: 1_766_113_000_000, plannedMinutes: 50, startedAt: 1_766_110_000_000),
        ]
        return ws
    }

    private func transport(_ rows: [SyncRowDTO], startChange: Int64 = 1) throws -> [PulledSyncChange] {
        try rows.enumerated().map { index, row in
            var dict = row.wireDictionary()
            dict["change_id"] = startChange + Int64(index)
            let data = try JSONSerialization.data(withJSONObject: dict)
            let back = try XCTUnwrap(try JSONSerialization.jsonObject(with: data) as? [String: Any])
            return try SyncEngine.parse(back)
        }
    }

    func testReconcileSeedsAllSixKindsAndExcludesActiveSession() {
        let ws = makeWorkspace()
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        let rows = SyncEngine.pending(journal: journal, workspace: ws)

        XCTAssertEqual(rows.map(\.kind), ["profile", "tasks", "fixed_schedules", "calendar_events", "subtasks", "work_sessions"])
        XCTAssertTrue(rows.allSatisfy { $0.version == 1 && $0.writer == writerA })
        // Sesi RUNNING tetap milik perangkat dan tidak ikut dikirim.
        XCTAssertFalse(rows.contains { $0.rowId == w2 })
        XCTAssertTrue(rows.contains { $0.rowId == w1 })
        XCTAssertEqual(rows.first { $0.kind == "profile" }?.rowId, uid)
    }

    func testWirePayloadFieldNamesMatchContract() throws {
        let ws = makeWorkspace()
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        let rows = SyncEngine.pending(journal: journal, workspace: ws)
        func keys(_ kind: String) -> Set<String> {
            Set(rows.first { $0.kind == kind }?.payload?.keys.map { $0 } ?? [])
        }
        XCTAssertEqual(keys("profile"), ["zoneId", "activeStartMinute", "activeEndMinute", "busyUntilAt"])
        XCTAssertEqual(keys("tasks"), ["title", "course", "description", "analysisSource", "status", "deadlineAt", "difficultyScore", "initialEstimatedMinutes", "remainingMinutes", "createdAt", "completedAt", "analyzerBaselineMinutes"])
        XCTAssertEqual(keys("fixed_schedules"), ["label", "kind", "dayOfWeek", "startMinute", "endMinute"])
        XCTAssertEqual(keys("calendar_events"), ["title", "description", "startEpochDay", "endEpochDay", "startMinute", "endMinute", "colorIndex"])
        XCTAssertEqual(keys("subtasks"), ["taskId", "title", "completed", "position"])
        XCTAssertEqual(keys("work_sessions"), ["taskId", "state", "plannedStartAt", "plannedEndAt", "plannedMinutes", "startedAt", "endedAt", "actualWorkMs"])
        let wire = try XCTUnwrap(rows.first { $0.kind == "tasks" }).wireDictionary()
        XCTAssertEqual(Set(wire.keys), ["kind", "row_id", "version", "writer", "payload"])
    }

    func testEditBumpsVersionAndAckOnlyClearsMatchingPair() {
        var ws = makeWorkspace()
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        let first = SyncEngine.pending(journal: journal, workspace: ws)
        SyncEngine.acknowledge(journal: &journal, pushed: first)
        XCTAssertFalse(journal.hasPending)

        ws.tasks[0].remainingMinutes = 45
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        let second = SyncEngine.pending(journal: journal, workspace: ws)
        XCTAssertEqual(second.count, 1)
        XCTAssertEqual(second[0].version, 2)

        // Edit saat request berjalan: ACK versi lama tidak boleh menghapus dirty versi baru.
        ws.tasks[0].remainingMinutes = 30
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        SyncEngine.acknowledge(journal: &journal, pushed: second)
        XCTAssertTrue(journal.hasPending)
        XCTAssertEqual(SyncEngine.pending(journal: journal, workspace: ws).first?.version, 3)
    }

    func testDeleteBecomesTombstoneWithNullPayload() throws {
        var ws = makeWorkspace()
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        SyncEngine.acknowledge(journal: &journal, pushed: SyncEngine.pending(journal: journal, workspace: ws))

        ws.events = []
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        let rows = SyncEngine.pending(journal: journal, workspace: ws)
        XCTAssertEqual(rows.count, 1)
        XCTAssertEqual(rows[0].kind, "calendar_events")
        XCTAssertNil(rows[0].payload)
        XCTAssertTrue(rows[0].wireDictionary()["payload"] is NSNull)
    }

    func testRunningSessionTransitionDoesNotTombstoneCloudCopy() {
        var ws = makeWorkspace()
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        SyncEngine.acknowledge(journal: &journal, pushed: SyncEngine.pending(journal: journal, workspace: ws))
        // w1 mulai berjalan di perangkat ini.
        ws.sessions[0].state = .running
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        XCTAssertFalse(journal.hasPending)
    }

    func testRoundTripBetweenTwoDevicesConverges() throws {
        let a = makeWorkspace()
        var journalA = SyncJournalState()
        SyncEngine.reconcile(journal: &journalA, workspace: a, writer: writerA)
        let rows = SyncEngine.pending(journal: journalA, workspace: a)
        let pulled = try transport(rows)

        var b = WorkspaceData(ownerUid: uid, zoneId: "UTC")
        var journalB = SyncJournalState()
        let result = try SyncEngine.apply(changes: pulled, cursor: 6, workspace: &b, journal: &journalB, writer: writerB)

        XCTAssertTrue(result.changed)
        XCTAssertTrue(result.replan)
        XCTAssertFalse(result.postponed)
        XCTAssertEqual(journalB.cursor, 6)
        XCTAssertEqual(b.profile.zoneId, "Asia/Jakarta")
        XCTAssertEqual(b.tasks, a.tasks)
        XCTAssertEqual(b.subtasks, a.subtasks)
        XCTAssertEqual(b.fixedSchedules, a.fixedSchedules)
        XCTAssertEqual(b.events, a.events)
        XCTAssertEqual(b.sessions.map(\.id), [w1])

        // Setelah apply, tidak ada perubahan dirty palsu pada perangkat B.
        SyncEngine.reconcile(journal: &journalB, workspace: b, writer: writerB)
        XCTAssertFalse(journalB.hasPending)
    }

    func testLastWriterWinsByVersionThenWriter() throws {
        var ws = makeWorkspace()
        ws.sessions.removeAll { $0.id == w2 } // sesi aktif akan menunda pull; tidak relevan di sini
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        SyncEngine.acknowledge(journal: &journal, pushed: SyncEngine.pending(journal: journal, workspace: ws))
        XCTAssertTrue(SyncEngine.versionWins(2, writerA, 1, writerB))
        XCTAssertFalse(SyncEngine.versionWins(1, writerB, 2, writerA))
        XCTAssertTrue(SyncEngine.versionWins(1, writerB, 1, writerA))
        XCTAssertFalse(SyncEngine.versionWins(1, writerA, 1, writerB))

        let base = SyncEngine.payload(task: ws.tasks[0])
        func change(version: Int64, writer: String, title: String) throws -> PulledSyncChange {
            var payload = base
            payload["title"] = title
            let row = SyncRowDTO(kind: "tasks", rowId: t1, version: version, writer: writer, payload: payload)
            return try transport([row], startChange: 10)[0]
        }
        // Versi sama dengan writer lebih kecil ditolak.
        let stale = try change(version: 1, writer: writerA, title: "Basi")
        _ = try SyncEngine.apply(changes: [stale], cursor: 10, workspace: &ws, journal: &journal, writer: writerB)
        XCTAssertEqual(ws.tasks[0].title, "Laporan")
        // Versi lebih tinggi menang.
        let fresh = try change(version: 5, writer: writerA, title: "Cloud")
        _ = try SyncEngine.apply(changes: [fresh], cursor: 11, workspace: &ws, journal: &journal, writer: writerB)
        XCTAssertEqual(ws.tasks[0].title, "Cloud")
        XCTAssertEqual(journal.entries[SyncJournalState.key(.task, t1)]?.version, 5)
    }

    func testTaskTombstoneCascadesChildrenAndQueuesTheirTombstones() throws {
        var ws = makeWorkspace()
        ws.sessions.removeAll { $0.id == w2 }
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        SyncEngine.acknowledge(journal: &journal, pushed: SyncEngine.pending(journal: journal, workspace: ws))

        let tomb = SyncRowDTO(kind: "tasks", rowId: t1, version: 9, writer: writerB, payload: nil)
        let result = try SyncEngine.apply(changes: try transport([tomb], startChange: 20), cursor: 20, workspace: &ws, journal: &journal, writer: writerA)

        XCTAssertTrue(result.changed)
        XCTAssertTrue(ws.tasks.isEmpty)
        XCTAssertTrue(ws.subtasks.isEmpty)
        XCTAssertTrue(ws.sessions.isEmpty)
        let pending = SyncEngine.pending(journal: journal, workspace: ws)
        XCTAssertEqual(Set(pending.map(\.kind)), ["subtasks", "work_sessions"])
        XCTAssertTrue(pending.allSatisfy { $0.payload == nil && $0.version == 2 })
    }

    func testActiveSessionPostponesConflictingPullAndKeepsCursor() throws {
        var ws = makeWorkspace()
        var journal = SyncJournalState()
        journal.cursor = 4
        var payload = SyncEngine.payload(task: ws.tasks[0])
        payload["title"] = "Dari cloud"
        let row = SyncRowDTO(kind: "tasks", rowId: t1, version: 3, writer: writerB, payload: payload)
        let result = try SyncEngine.apply(changes: try transport([row], startChange: 5), cursor: 5, workspace: &ws, journal: &journal, writer: writerA)
        XCTAssertTrue(result.postponed)
        XCTAssertFalse(result.changed)
        XCTAssertEqual(journal.cursor, 4)
        XCTAssertEqual(ws.tasks[0].title, "Laporan")
    }

    func testInvalidPayloadIsRejectedAtomically() throws {
        var ws = WorkspaceData(ownerUid: uid, zoneId: "Asia/Jakarta")
        var journal = SyncJournalState()
        let source = makeWorkspace()
        var bad = SyncEngine.payload(task: source.tasks[0])
        bad["difficultyScore"] = 9
        let good = SyncRowDTO(kind: "fixed_schedules", rowId: f1, version: 1, writer: writerB, payload: SyncEngine.payload(fixed: source.fixedSchedules[0]))
        let badRow = SyncRowDTO(kind: "tasks", rowId: t1, version: 1, writer: writerB, payload: bad)
        let changes = try transport([good, badRow])
        XCTAssertThrowsError(try SyncEngine.apply(changes: changes, cursor: 2, workspace: &ws, journal: &journal, writer: writerA))
        XCTAssertTrue(ws.fixedSchedules.isEmpty)
        XCTAssertTrue(ws.tasks.isEmpty)
        XCTAssertEqual(journal.cursor, 0)
    }

    func testParseRejectsMalformedRows() {
        XCTAssertThrowsError(try SyncEngine.parse(["kind": "tasks", "row_id": "bukan-uuid", "writer": writerA, "version": 1, "change_id": 1]))
        XCTAssertThrowsError(try SyncEngine.parse(["kind": "unknown", "row_id": t1, "writer": writerA, "version": 1, "change_id": 1]))
        XCTAssertThrowsError(try SyncEngine.parse(["kind": "tasks", "row_id": t1, "writer": writerA, "version": 0, "change_id": 1]))
        XCTAssertNoThrow(try SyncEngine.parse(["kind": "tasks", "row_id": t1, "writer": writerA, "version": 1, "change_id": 1, "payload": NSNull(), "deleted_at": "2026-12-01T00:00:00Z"]))
    }

    func testNonUUIDOwnerNeverSyncs() {
        var ws = makeWorkspace()
        ws.profile.ownerUid = "tazer-local-guest"
        XCTAssertFalse(SyncEngine.canSync(ws))
        var journal = SyncJournalState()
        SyncEngine.reconcile(journal: &journal, workspace: ws, writer: writerA)
        XCTAssertTrue(journal.entries.isEmpty)
    }

    func testJournalCodableRoundTrip() throws {
        var journal = SyncJournalState(cursor: 42)
        SyncEngine.reconcile(journal: &journal, workspace: makeWorkspace(), writer: writerA)
        let data = try JSONEncoder().encode(journal)
        XCTAssertEqual(try JSONDecoder().decode(SyncJournalState.self, from: data), journal)
    }
}
