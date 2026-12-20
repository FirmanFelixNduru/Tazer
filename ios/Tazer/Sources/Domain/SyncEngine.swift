import Foundation

// MARK: - Cloud Sync engine (parity with android/data/CloudSync.kt + SyncJournal.kt)
//
// Android memakai trigger SQLite untuk mencatat jurnal. iOS menyimpan snapshot kanonis per baris dan
// membandingkannya saat sinkronisasi (`reconcile`), sehingga hasilnya sama: versi naik per perubahan,
// tombstone untuk penghapusan, writer UUID per perangkat, menang berdasarkan pasangan (version, writer).

public enum SyncKind: String, CaseIterable, Codable, Sendable {
    case profile = "profile"
    case task = "tasks"
    case fixed = "fixed_schedules"
    case event = "calendar_events"
    case subtask = "subtasks"
    case session = "work_sessions"

    public var order: Int { Self.allCases.firstIndex(of: self) ?? 0 }
}

public struct SyncEntryState: Codable, Equatable, Sendable {
    public var version: Int64
    public var writer: String
    public var tombstone: Bool
    public var dirty: Bool
    public var snapshot: String?

    public init(version: Int64, writer: String, tombstone: Bool, dirty: Bool, snapshot: String?) {
        self.version = version
        self.writer = writer
        self.tombstone = tombstone
        self.dirty = dirty
        self.snapshot = snapshot
    }
}

public struct SyncJournalState: Codable, Equatable, Sendable {
    public var entries: [String: SyncEntryState]
    public var cursor: Int64

    public init(entries: [String: SyncEntryState] = [:], cursor: Int64 = 0) {
        self.entries = entries
        self.cursor = cursor
    }

    public static func key(_ kind: SyncKind, _ id: String) -> String { "\(kind.rawValue)|\(id)" }

    public var hasPending: Bool { entries.values.contains { $0.dirty } }
}

public struct PulledSyncChange {
    public let kind: SyncKind
    public let id: String
    public let version: Int64
    public let writer: String
    public let payload: [String: Any]?
    public let changeId: Int64
}

public enum SyncError: Error, Equatable {
    case invalidRow(String)
}

public struct SyncApplyResult: Equatable, Sendable {
    public var changed: Bool
    public var replan: Bool
    public var postponed: Bool
    public var applied: Int
}

public enum SyncEngine {
    public static let pageSize = 24
    public static let pushChunk = 12

    // MARK: Validation helpers

    public static func isUUID(_ value: String) -> Bool {
        guard let parsed = UUID(uuidString: value) else { return false }
        return parsed.uuidString.lowercased() == value
    }

    /// Menang bila versi lebih tinggi, atau versi sama dengan writer leksikografis lebih besar.
    public static func versionWins(_ version: Int64, _ writer: String, _ currentVersion: Int64, _ currentWriter: String) -> Bool {
        version > currentVersion || (version == currentVersion && writer > currentWriter)
    }

    public static func canonical(_ payload: [String: Any]) -> String {
        guard JSONSerialization.isValidJSONObject(payload),
              let data = try? JSONSerialization.data(withJSONObject: payload, options: [.sortedKeys]) else { return "" }
        return String(decoding: data, as: UTF8.self)
    }

    private static func opt<T>(_ value: T?) -> Any {
        if let value { return value }
        return NSNull()
    }

    // MARK: Payload per jenis (nama field sama dengan Room / tabel tazer-db)

    public static func payload(profile p: UserProfile) -> [String: Any] {
        [
            "zoneId": p.zoneId,
            "activeStartMinute": p.activeStartMinute,
            "activeEndMinute": p.activeEndMinute,
            "busyUntilAt": opt(p.busyUntilAt),
        ]
    }

    public static func payload(task t: TaskItem) -> [String: Any] {
        [
            "title": t.title,
            "course": t.course,
            "description": t.description,
            "analysisSource": t.analysisSource.rawValue,
            "status": t.status.rawValue,
            "deadlineAt": t.deadlineAt,
            "difficultyScore": t.difficultyScore,
            "initialEstimatedMinutes": t.initialEstimatedMinutes,
            "remainingMinutes": t.remainingMinutes,
            "createdAt": t.createdAt,
            "completedAt": opt(t.completedAt),
            "analyzerBaselineMinutes": opt(t.analyzerBaselineMinutes),
        ]
    }

    public static func payload(fixed f: FixedScheduleItem) -> [String: Any] {
        [
            "label": f.label,
            "kind": f.kind.rawValue,
            "dayOfWeek": f.dayOfWeek,
            "startMinute": f.startMinute,
            "endMinute": f.endMinute,
        ]
    }

    public static func payload(event e: CalendarEventItem) -> [String: Any] {
        [
            "title": e.title,
            "description": e.description,
            "startEpochDay": e.startEpochDay,
            "endEpochDay": e.endEpochDay,
            "startMinute": opt(e.startMinute),
            "endMinute": opt(e.endMinute),
            "colorIndex": opt(e.colorIndex),
        ]
    }

    public static func payload(subtask s: SubtaskItem) -> [String: Any] {
        [
            "taskId": s.taskId,
            "title": s.title,
            "completed": s.completed ? 1 : 0,
            "position": s.position,
        ]
    }

    public static func payload(session s: WorkSessionItem) -> [String: Any] {
        [
            "taskId": s.taskId,
            "state": s.state.rawValue,
            "plannedStartAt": s.plannedStartAt,
            "plannedEndAt": s.plannedEndAt,
            "plannedMinutes": s.plannedMinutes,
            "startedAt": opt(s.startedAt),
            "endedAt": opt(s.endedAt),
            "actualWorkMs": opt(s.actualWorkMs),
        ]
    }

    private struct LocalRow {
        let kind: SyncKind
        let id: String
        let payload: [String: Any]
        let snapshot: String
    }

    /// Semua baris lokal yang boleh disinkronkan. Sesi aktif (RUNNING/OVERTIME/EXTENDED/PAUSED) tetap milik perangkat.
    private static func localRows(_ ws: WorkspaceData) -> [String: LocalRow] {
        var rows: [String: LocalRow] = [:]
        func add(_ kind: SyncKind, _ id: String, _ payload: [String: Any]) {
            guard isUUID(id) else { return }
            rows[SyncJournalState.key(kind, id)] = LocalRow(kind: kind, id: id, payload: payload, snapshot: canonical(payload))
        }
        add(.profile, ws.profile.ownerUid, payload(profile: ws.profile))
        for t in ws.tasks { add(.task, t.id, payload(task: t)) }
        for f in ws.fixedSchedules { add(.fixed, f.id, payload(fixed: f)) }
        for e in ws.events { add(.event, e.id, payload(event: e)) }
        for s in ws.subtasks { add(.subtask, s.id, payload(subtask: s)) }
        for s in ws.sessions where !s.state.isActiveFocus { add(.session, s.id, payload(session: s)) }
        return rows
    }

    public static func canSync(_ ws: WorkspaceData) -> Bool { isUUID(ws.profile.ownerUid) }

    // MARK: Reconcile (setara trigger SQLite Android)

    /// Menandai baris baru/berubah/terhapus sebagai dirty dan menaikkan versinya.
    public static func reconcile(journal: inout SyncJournalState, workspace: WorkspaceData, writer: String) {
        guard canSync(workspace) else { return }
        let current = localRows(workspace)
        let activeSessionKeys = Set(workspace.sessions.filter { $0.state.isActiveFocus }.map { SyncJournalState.key(.session, $0.id) })

        for (key, row) in current {
            if var entry = journal.entries[key] {
                if entry.tombstone || entry.snapshot != row.snapshot {
                    entry.version += 1
                    entry.writer = writer
                    entry.tombstone = false
                    entry.dirty = true
                    entry.snapshot = row.snapshot
                    journal.entries[key] = entry
                }
            } else {
                journal.entries[key] = SyncEntryState(version: 1, writer: writer, tombstone: false, dirty: true, snapshot: row.snapshot)
            }
        }
        for (key, entry) in journal.entries where !entry.tombstone && current[key] == nil && !activeSessionKeys.contains(key) {
            var next = entry
            next.version += 1
            next.writer = writer
            next.tombstone = true
            next.dirty = true
            next.snapshot = nil
            journal.entries[key] = next
        }
    }

    /// Baris dirty yang siap dikirim, urut per jenis lalu id.
    public static func pending(journal: SyncJournalState, workspace: WorkspaceData) -> [SyncRowDTO] {
        let current = localRows(workspace)
        var out: [SyncRowDTO] = []
        for (key, entry) in journal.entries where entry.dirty {
            let parts = key.split(separator: "|", maxSplits: 1).map(String.init)
            guard parts.count == 2, let kind = SyncKind(rawValue: parts[0]) else { continue }
            if entry.tombstone {
                out.append(SyncRowDTO(kind: kind.rawValue, rowId: parts[1], version: entry.version, writer: entry.writer, payload: nil))
            } else if let row = current[key] {
                out.append(SyncRowDTO(kind: kind.rawValue, rowId: parts[1], version: entry.version, writer: entry.writer, payload: row.payload))
            }
        }
        return out.sorted { a, b in
            let ka = SyncKind(rawValue: a.kind)?.order ?? 0
            let kb = SyncKind(rawValue: b.kind)?.order ?? 0
            return ka != kb ? ka < kb : a.rowId < b.rowId
        }
    }

    /// ACK hanya menghapus dirty untuk pasangan versi/writer yang benar-benar dikirim.
    public static func acknowledge(journal: inout SyncJournalState, pushed: [SyncRowDTO]) {
        for row in pushed {
            guard let kind = SyncKind(rawValue: row.kind) else { continue }
            let key = SyncJournalState.key(kind, row.rowId)
            if var entry = journal.entries[key], entry.version == row.version, entry.writer == row.writer {
                entry.dirty = false
                journal.entries[key] = entry
            }
        }
    }

    // MARK: Pull parsing

    public static func parse(_ row: [String: Any]) throws -> PulledSyncChange {
        guard let kindRaw = row["kind"] as? String, let kind = SyncKind(rawValue: kindRaw) else {
            throw SyncError.invalidRow("kind")
        }
        guard let id = row["row_id"] as? String, isUUID(id) else { throw SyncError.invalidRow("row_id") }
        guard let writer = row["writer"] as? String, isUUID(writer) else { throw SyncError.invalidRow("writer") }
        guard let version = (row["version"] as? NSNumber)?.int64Value, version >= 1, version <= 9_007_199_254_740_991 else {
            throw SyncError.invalidRow("version")
        }
        guard let changeId = (row["change_id"] as? NSNumber)?.int64Value else { throw SyncError.invalidRow("change_id") }
        var payload: [String: Any]? = nil
        if let raw = row["payload"], !(raw is NSNull) {
            guard let dict = raw as? [String: Any] else { throw SyncError.invalidRow("payload") }
            payload = dict
        }
        return PulledSyncChange(kind: kind, id: id, version: version, writer: writer, payload: payload, changeId: changeId)
    }

    // MARK: Payload decoding + validation (setara CloudSync.validate)

    private static func text(_ d: [String: Any], _ key: String) throws -> String {
        guard let v = d[key] as? String, v.count <= 6000 else { throw SyncError.invalidRow(key) }
        return v
    }

    private static func int(_ d: [String: Any], _ key: String) throws -> Int64 {
        guard let v = d[key] as? NSNumber, !(d[key] is NSNull) else { throw SyncError.invalidRow(key) }
        return v.int64Value
    }

    private static func optInt(_ d: [String: Any], _ key: String) throws -> Int64? {
        guard let raw = d[key], !(raw is NSNull) else { return nil }
        guard let v = raw as? NSNumber else { throw SyncError.invalidRow(key) }
        return v.int64Value
    }

    private static func require(_ ok: Bool, _ key: String) throws {
        if !ok { throw SyncError.invalidRow(key) }
    }

    private static func range(_ start: Int64, _ end: Int64) throws {
        try require((0...1439).contains(start) && (1...1440).contains(end) && start < end, "range")
    }

    // MARK: Apply pulled changes

    /// Menerapkan hasil pull ke workspace secara atomik (semua atau tidak sama sekali).
    /// `postponed` bernilai true bila perubahan akan menimpa sesi fokus aktif; kursor tidak maju.
    public static func apply(
        changes: [PulledSyncChange],
        cursor: Int64,
        workspace: inout WorkspaceData,
        journal: inout SyncJournalState,
        writer: String
    ) throws -> SyncApplyResult {
        guard !changes.isEmpty else { return SyncApplyResult(changed: false, replan: false, postponed: false, applied: 0) }

        var latest: [String: PulledSyncChange] = [:]
        for change in changes.sorted(by: { $0.changeId < $1.changeId }) {
            latest[SyncJournalState.key(change.kind, change.id)] = change
        }
        let winners = latest.values.filter { change in
            guard let current = journal.entries[SyncJournalState.key(change.kind, change.id)] else { return true }
            return versionWins(change.version, change.writer, current.version, current.writer)
        }

        for session in workspace.sessions where session.state.isActiveFocus {
            if winners.contains(where: { ($0.kind == .task && $0.id == session.taskId) || ($0.kind == .session && $0.id == session.id) }) {
                return SyncApplyResult(changed: false, replan: false, postponed: true, applied: 0)
            }
        }

        var ws = workspace
        var jr = journal
        let deletedTasks = Set(winners.filter { $0.kind == .task && $0.payload == nil }.map(\.id))
        let upserts = winners.filter { $0.payload != nil }.sorted { ($0.kind.order, $0.id) < ($1.kind.order, $1.id) }
        let deletes = winners.filter { $0.payload == nil }.sorted { ($0.kind.order, $0.id) > ($1.kind.order, $1.id) }

        for change in upserts {
            try upsert(change, ws: &ws, journal: &jr, deletedTasks: deletedTasks)
        }
        for change in deletes {
            try remove(change, ws: &ws, journal: &jr, writer: writer)
        }
        jr.cursor = max(jr.cursor, cursor)
        workspace = ws
        journal = jr
        let replan = winners.contains { $0.kind == .profile || $0.kind == .task || $0.kind == .fixed }
        return SyncApplyResult(changed: !winners.isEmpty, replan: replan, postponed: false, applied: winners.count)
    }

    private static func record(_ change: PulledSyncChange, snapshot: String?, journal: inout SyncJournalState) {
        journal.entries[SyncJournalState.key(change.kind, change.id)] = SyncEntryState(
            version: change.version,
            writer: change.writer,
            tombstone: change.payload == nil,
            dirty: false,
            snapshot: snapshot
        )
    }

    private static func upsert(_ change: PulledSyncChange, ws: inout WorkspaceData, journal: inout SyncJournalState, deletedTasks: Set<String>) throws {
        guard let d = change.payload else { return }
        let uid = ws.profile.ownerUid
        switch change.kind {
        case .profile:
            try require(change.id == uid, "profile")
            let start = try int(d, "activeStartMinute")
            let end = try int(d, "activeEndMinute")
            let zone = try text(d, "zoneId")
            try require(TimeZone(identifier: zone) != nil, "zoneId")
            try range(start, end)
            ws.profile.zoneId = zone
            ws.profile.activeStartMinute = Int(start)
            ws.profile.activeEndMinute = Int(end)
            ws.profile.busyUntilAt = try optInt(d, "busyUntilAt")
            record(change, snapshot: canonical(payload(profile: ws.profile)), journal: &journal)

        case .task:
            let title = try text(d, "title")
            let course = try text(d, "course")
            try require(!title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty, "title")
            try require(!course.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty, "course")
            guard let status = TaskStatus(rawValue: try text(d, "status")) else { throw SyncError.invalidRow("status") }
            guard let source = AnalysisSource(rawValue: try text(d, "analysisSource")) else { throw SyncError.invalidRow("analysisSource") }
            let difficulty = try int(d, "difficultyScore")
            let initial = try int(d, "initialEstimatedMinutes")
            let remaining = try int(d, "remainingMinutes")
            try require((1...5).contains(difficulty) && (1...10080).contains(initial) && (0...10080).contains(remaining), "task range")
            let item = TaskItem(
                id: change.id,
                ownerUid: uid,
                title: title,
                course: course,
                description: try text(d, "description"),
                deadlineAt: try int(d, "deadlineAt"),
                difficultyScore: Int(difficulty),
                initialEstimatedMinutes: Int(initial),
                remainingMinutes: Int(remaining),
                analysisSource: source,
                status: status,
                createdAt: try int(d, "createdAt"),
                completedAt: try optInt(d, "completedAt"),
                analyzerBaselineMinutes: try optInt(d, "analyzerBaselineMinutes").map { Int($0) }
            )
            if let idx = ws.tasks.firstIndex(where: { $0.id == change.id }) { ws.tasks[idx] = item } else { ws.tasks.append(item) }
            record(change, snapshot: canonical(payload(task: item)), journal: &journal)

        case .fixed:
            guard let kind = FixedScheduleKind(rawValue: try text(d, "kind")) else { throw SyncError.invalidRow("kind") }
            let day = try int(d, "dayOfWeek")
            let start = try int(d, "startMinute")
            let end = try int(d, "endMinute")
            try require((1...7).contains(day), "dayOfWeek")
            try range(start, end)
            let item = FixedScheduleItem(
                id: change.id,
                ownerUid: uid,
                label: try text(d, "label"),
                kind: kind,
                dayOfWeek: Int(day),
                startMinute: Int(start),
                endMinute: Int(end)
            )
            if let idx = ws.fixedSchedules.firstIndex(where: { $0.id == change.id }) { ws.fixedSchedules[idx] = item } else { ws.fixedSchedules.append(item) }
            record(change, snapshot: canonical(payload(fixed: item)), journal: &journal)

        case .event:
            let startDay = try int(d, "startEpochDay")
            let endDay = try int(d, "endEpochDay")
            try require(startDay <= endDay, "epochDay")
            let startMinute = try optInt(d, "startMinute")
            let endMinute = try optInt(d, "endMinute")
            let color = try optInt(d, "colorIndex")
            try require(startMinute.map { (0...1439).contains($0) } ?? true, "startMinute")
            try require(endMinute.map { (1...1440).contains($0) } ?? true, "endMinute")
            try require(color.map { (0...9).contains($0) } ?? true, "colorIndex")
            let item = CalendarEventItem(
                id: change.id,
                ownerUid: uid,
                title: try text(d, "title"),
                startEpochDay: startDay,
                endEpochDay: endDay,
                startMinute: startMinute.map { Int($0) },
                description: try text(d, "description"),
                endMinute: endMinute.map { Int($0) },
                colorIndex: color.map { Int($0) }
            )
            if let idx = ws.events.firstIndex(where: { $0.id == change.id }) { ws.events[idx] = item } else { ws.events.append(item) }
            record(change, snapshot: canonical(payload(event: item)), journal: &journal)

        case .subtask:
            let taskId = try text(d, "taskId")
            let title = try text(d, "title")
            let completed = try int(d, "completed")
            let position = try int(d, "position")
            try require(isUUID(taskId) && (1...120).contains(title.count) && (0...1).contains(completed) && position >= 0, "subtask")
            guard !deletedTasks.contains(taskId), ws.tasks.contains(where: { $0.id == taskId }) else { return }
            let item = SubtaskItem(
                id: change.id,
                ownerUid: uid,
                taskId: taskId,
                title: title,
                completed: completed == 1,
                position: Int(position)
            )
            if let idx = ws.subtasks.firstIndex(where: { $0.id == change.id }) { ws.subtasks[idx] = item } else { ws.subtasks.append(item) }
            record(change, snapshot: canonical(payload(subtask: item)), journal: &journal)

        case .session:
            let taskId = try text(d, "taskId")
            let stateRaw = try text(d, "state")
            let startAt = try int(d, "plannedStartAt")
            let endAt = try int(d, "plannedEndAt")
            let minutes = try int(d, "plannedMinutes")
            let actual = try optInt(d, "actualWorkMs")
            try require(isUUID(taskId) && ["PENDING", "DONE", "CANCELLED"].contains(stateRaw), "session")
            try require(endAt > startAt && (1...10080).contains(minutes) && (actual.map { $0 >= 0 } ?? true), "session range")
            guard let state = WorkSessionState(rawValue: stateRaw) else { throw SyncError.invalidRow("state") }
            guard !deletedTasks.contains(taskId), ws.tasks.contains(where: { $0.id == taskId }) else { return }
            let existing = ws.sessions.first { $0.id == change.id }
            var item = WorkSessionItem(
                id: change.id,
                taskId: taskId,
                ownerUid: uid,
                state: state,
                plannedStartAt: startAt,
                plannedEndAt: endAt,
                plannedMinutes: Int(minutes),
                startedAt: try optInt(d, "startedAt"),
                endedAt: try optInt(d, "endedAt"),
                actualWorkMs: actual
            )
            item.revision = existing.map { $0.revision + 1 } ?? 0
            if let idx = ws.sessions.firstIndex(where: { $0.id == change.id }) { ws.sessions[idx] = item } else { ws.sessions.append(item) }
            record(change, snapshot: canonical(payload(session: item)), journal: &journal)
        }
    }

    private static func remove(_ change: PulledSyncChange, ws: inout WorkspaceData, journal: inout SyncJournalState, writer: String) throws {
        switch change.kind {
        case .profile:
            throw SyncError.invalidRow("profile tombstone")
        case .task:
            let childSubtasks = ws.subtasks.filter { $0.taskId == change.id }.map(\.id)
            let childSessions = ws.sessions.filter { $0.taskId == change.id }.map(\.id)
            // Antrekan tombstone anak agar cloud ikut bersih (setara queueCascade).
            for (kind, ids) in [(SyncKind.subtask, childSubtasks), (SyncKind.session, childSessions)] {
                for id in ids {
                    let key = SyncJournalState.key(kind, id)
                    if var entry = journal.entries[key] {
                        entry.version += 1
                        entry.writer = writer
                        entry.tombstone = true
                        entry.dirty = true
                        entry.snapshot = nil
                        journal.entries[key] = entry
                    }
                }
            }
            ws.subtasks.removeAll { $0.taskId == change.id }
            ws.sessions.removeAll { $0.taskId == change.id }
            ws.tasks.removeAll { $0.id == change.id }
        case .fixed:
            ws.fixedSchedules.removeAll { $0.id == change.id }
        case .event:
            ws.events.removeAll { $0.id == change.id }
        case .subtask:
            ws.subtasks.removeAll { $0.id == change.id }
        case .session:
            ws.sessions.removeAll { $0.id == change.id }
        }
        record(change, snapshot: nil, journal: &journal)
    }
}
