import Foundation

public struct BackupData: Equatable, Sendable {
    public var profile: UserProfile?
    public var tasks: [TaskItem]
    public var subtasks: [SubtaskItem]
    public var fixedSchedules: [FixedScheduleItem]
    public var events: [CalendarEventItem]
    public var sessions: [WorkSessionItem]
    public var courseColors: [String: Int]
    public var routines: [RoutineItem]

    public init(
        profile: UserProfile?,
        tasks: [TaskItem],
        subtasks: [SubtaskItem],
        fixedSchedules: [FixedScheduleItem],
        events: [CalendarEventItem],
        sessions: [WorkSessionItem],
        courseColors: [String: Int],
        routines: [RoutineItem] = []
    ) {
        self.profile = profile
        self.tasks = tasks
        self.subtasks = subtasks
        self.fixedSchedules = fixedSchedules
        self.events = events
        self.sessions = sessions
        self.courseColors = courseColors
        self.routines = routines
    }
}

public enum BackupError: LocalizedError, Equatable {
    case tooLarge
    case invalidFormat
    case unsupportedVersion
    case invalidData(String)

    public var errorDescription: String? {
        switch self {
        case .tooLarge: return "Ukuran file backup melebihi 8 MB."
        case .invalidFormat: return "Bukan file backup Tazer."
        case .unsupportedVersion: return "Backup dibuat oleh versi Tazer yang lebih baru."
        case .invalidData(let detail): return "Backup tidak valid: \(detail)"
        }
    }
}

/// 100% compatible with Android `TazerBackup.kt` JSON v1 format (docs/DATA_AND_API_CONTRACT.md#backup-json).
public enum TazerBackupCodec {
    public static let formatName = "tazer-backup"
    public static let schemaVersion = 1
    public static let maxBytes = 8 * 1024 * 1024
    private static let maxRows = 20_000

    public static func encode(_ data: BackupData, exportedAtMs: Int64, appVersion: String = "2.2.3") throws -> String {
        let iso = ISO8601DateFormatter()
        iso.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        let exportedDate = Date(timeIntervalSince1970: Double(exportedAtMs) / 1000.0)

        var root: [String: Any] = [
            "format": formatName,
            "schemaVersion": schemaVersion,
            "appVersion": appVersion,
            "exportedAt": iso.string(from: exportedDate),
        ]

        if let p = data.profile {
            root["profile"] = [
                "zoneId": p.zoneId,
                "activeStartMinute": p.activeStartMinute,
                "activeEndMinute": p.activeEndMinute,
            ]
        }

        root["tasks"] = data.tasks.map { t -> [String: Any] in
            [
                "id": t.id,
                "title": t.title,
                "course": t.course,
                "description": t.description,
                "deadlineAt": t.deadlineAt,
                "difficultyScore": t.difficultyScore,
                "initialEstimatedMinutes": t.initialEstimatedMinutes,
                "remainingMinutes": t.remainingMinutes,
                "analysisSource": t.analysisSource.rawValue,
                "status": t.status.rawValue,
                "createdAt": t.createdAt,
                "completedAt": t.completedAt as Any? ?? NSNull(),
                "analyzerBaselineMinutes": t.analyzerBaselineMinutes as Any? ?? NSNull(),
            ]
        }

        root["subtasks"] = data.subtasks.map { s -> [String: Any] in
            [
                "id": s.id,
                "taskId": s.taskId,
                "title": s.title,
                "completed": s.completed,
                "position": s.position,
            ]
        }

        root["fixedSchedules"] = data.fixedSchedules.map { f -> [String: Any] in
            [
                "id": f.id,
                "label": f.label,
                "kind": f.kind.rawValue,
                "dayOfWeek": f.dayOfWeek,
                "startMinute": f.startMinute,
                "endMinute": f.endMinute,
            ]
        }

        root["calendarEvents"] = data.events.map { e -> [String: Any] in
            [
                "id": e.id,
                "title": e.title,
                "startEpochDay": e.startEpochDay,
                "endEpochDay": e.endEpochDay,
                "startMinute": e.startMinute as Any? ?? NSNull(),
                "description": e.description,
                "endMinute": e.endMinute as Any? ?? NSNull(),
                "colorIndex": e.colorIndex as Any? ?? NSNull(),
            ]
        }

        // Only DONE sessions are portable (matches Android contract)
        root["workSessions"] = data.sessions.filter { $0.state == .done }.map { s -> [String: Any] in
            [
                "id": s.id,
                "taskId": s.taskId,
                "plannedStartAt": s.plannedStartAt,
                "plannedEndAt": s.plannedEndAt,
                "plannedMinutes": s.plannedMinutes,
                "startedAt": s.startedAt as Any? ?? NSNull(),
                "endedAt": s.endedAt as Any? ?? NSNull(),
                "actualWorkMs": s.actualWorkMs as Any? ?? NSNull(),
            ]
        }

        root["courseColors"] = data.courseColors

        root["routines"] = data.routines.map { r -> [String: Any] in
            [
                "id": r.id,
                "title": r.title,
                "category": r.category,
                "durationMinutes": r.durationMinutes,
                "daysMask": r.daysMask,
                "dayPart": r.dayPart.rawValue,
                "fixedStartMinute": r.fixedStartMinute as Any? ?? NSNull(),
                "priority": r.priority,
                "active": r.active,
                "createdAt": r.createdAt,
            ]
        }

        let jsonData = try JSONSerialization.data(withJSONObject: root, options: [.prettyPrinted, .sortedKeys])
        guard let str = String(data: jsonData, encoding: .utf8) else {
            throw BackupError.invalidData("UTF-8 encoding failed")
        }
        return str
    }

    public static func decode(_ text: String, ownerUid: String = "") throws -> BackupData {
        guard text.utf8.count <= maxBytes else { throw BackupError.tooLarge }
        guard let rawData = text.data(using: .utf8),
              let root = try? JSONSerialization.jsonObject(with: rawData) as? [String: Any] else {
            throw BackupError.invalidData("JSON tidak dapat dibaca")
        }
        guard (root["format"] as? String) == formatName else {
            throw BackupError.invalidFormat
        }
        guard let version = intValue(root["schemaVersion"]), (1...schemaVersion).contains(version) else {
            throw BackupError.unsupportedVersion
        }

        var profile: UserProfile? = nil
        if let p = root["profile"] as? [String: Any] {
            guard let zoneId = p["zoneId"] as? String, TimeZone(identifier: zoneId) != nil,
                  let start = intValue(p["activeStartMinute"]),
                  let end = intValue(p["activeEndMinute"]),
                  start >= 0, start < end, end <= 1440 else {
                throw BackupError.invalidData("Profil waktu tidak valid")
            }
            profile = UserProfile(ownerUid: ownerUid, zoneId: zoneId, activeStartMinute: start, activeEndMinute: end, busyUntilAt: nil)
        }

        let tasks: [TaskItem] = try decodeArray(root["tasks"]) { row in
            let id = try requireId(row)
            let title = try requireText(row, "title", 1...120)
            let course = try requireText(row, "course", 1...120)
            let description = try requireText(row, "description", 0...4000)
            guard let deadlineAt = int64Value(row["deadlineAt"]),
                  let difficulty = intValue(row["difficultyScore"]), (1...5).contains(difficulty),
                  let initialMin = intValue(row["initialEstimatedMinutes"]), (1...10080).contains(initialMin),
                  let remainingMin = intValue(row["remainingMinutes"]),
                  let sourceStr = row["analysisSource"] as? String, let source = AnalysisSource(rawValue: sourceStr),
                  let statusStr = row["status"] as? String, let status = TaskStatus(rawValue: statusStr),
                  let createdAt = int64Value(row["createdAt"]) else {
                throw BackupError.invalidData("Field tugas tidak valid")
            }
            let validRemaining = status == .done ? (0...10080).contains(remainingMin) : (1...10080).contains(remainingMin)
            guard validRemaining else { throw BackupError.invalidData("Sisa menit tugas tidak valid") }
            let completedAt = optionalInt64(row["completedAt"])
            guard (status == .done) == (completedAt != nil) else {
                throw BackupError.invalidData("Status selesai dan completedAt tidak konsisten")
            }
            let baseline = optionalInt(row["analyzerBaselineMinutes"])
            if let b = baseline, !(1...10080).contains(b) {
                throw BackupError.invalidData("Baseline analyzer tidak valid")
            }
            return TaskItem(
                id: id, ownerUid: ownerUid, title: title, course: course, description: description,
                deadlineAt: deadlineAt, difficultyScore: difficulty, initialEstimatedMinutes: initialMin,
                remainingMinutes: remainingMin, analysisSource: source, status: status,
                createdAt: createdAt, completedAt: completedAt, analyzerBaselineMinutes: baseline
            )
        }

        let subtasks: [SubtaskItem] = try decodeArray(root["subtasks"]) { row in
            let id = try requireId(row)
            guard let taskId = row["taskId"] as? String, !taskId.isEmpty,
                  let completed = row["completed"] as? Bool,
                  let position = intValue(row["position"]), (0...39).contains(position) else {
                throw BackupError.invalidData("Field sub-tugas tidak valid")
            }
            let title = try requireText(row, "title", 1...120)
            return SubtaskItem(id: id, ownerUid: ownerUid, taskId: taskId, title: title, completed: completed, position: position)
        }

        let fixedSchedules: [FixedScheduleItem] = try decodeArray(root["fixedSchedules"]) { row in
            let id = try requireId(row)
            let label = try requireText(row, "label", 1...120)
            guard let kindStr = row["kind"] as? String, let kind = FixedScheduleKind(rawValue: kindStr),
                  let dow = intValue(row["dayOfWeek"]), (1...7).contains(dow),
                  let start = intValue(row["startMinute"]),
                  let end = intValue(row["endMinute"]),
                  start >= 0, start < end, end <= 1440 else {
                throw BackupError.invalidData("Field jadwal tetap tidak valid")
            }
            return FixedScheduleItem(id: id, ownerUid: ownerUid, label: label, kind: kind, dayOfWeek: dow, startMinute: start, endMinute: end)
        }

        let events: [CalendarEventItem] = try decodeArray(root["calendarEvents"]) { row in
            let id = try requireId(row)
            let title = try requireText(row, "title", 1...500)
            let desc = try requireText(row, "description", 0...10_000)
            guard let startDay = int64Value(row["startEpochDay"]),
                  let endDay = int64Value(row["endEpochDay"]),
                  startDay <= endDay else {
                throw BackupError.invalidData("Tanggal acara tidak valid")
            }
            let startMin = optionalInt(row["startMinute"])
            if let s = startMin, !(0...1439).contains(s) { throw BackupError.invalidData("Jam mulai acara tidak valid") }
            let endMin = optionalInt(row["endMinute"])
            if let e = endMin, !(1...1440).contains(e) { throw BackupError.invalidData("Jam selesai acara tidak valid") }
            let colorIdx = optionalInt(row["colorIndex"])
            if let c = colorIdx, !(0...9).contains(c) { throw BackupError.invalidData("Warna acara tidak valid") }
            return CalendarEventItem(
                id: id, ownerUid: ownerUid, title: title, startEpochDay: startDay, endEpochDay: endDay,
                startMinute: startMin, description: desc, endMinute: endMin, colorIndex: colorIdx
            )
        }

        let sessions: [WorkSessionItem] = try decodeArray(root["workSessions"]) { row in
            let id = try requireId(row)
            guard let taskId = row["taskId"] as? String, !taskId.isEmpty,
                  let plannedStart = int64Value(row["plannedStartAt"]),
                  let plannedEnd = int64Value(row["plannedEndAt"]),
                  plannedStart < plannedEnd,
                  let plannedMinutes = intValue(row["plannedMinutes"]), (1...10080).contains(plannedMinutes) else {
                throw BackupError.invalidData("Field sesi kerja tidak valid")
            }
            let actual = optionalInt64(row["actualWorkMs"])
            if let a = actual, a < 0 { throw BackupError.invalidData("Durasi aktual negatif") }
            return WorkSessionItem(
                id: id, taskId: taskId, ownerUid: ownerUid, state: .done,
                plannedStartAt: plannedStart, plannedEndAt: plannedEnd, plannedMinutes: plannedMinutes,
                startedAt: optionalInt64(row["startedAt"]), endedAt: optionalInt64(row["endedAt"]),
                actualWorkMs: actual
            )
        }

        let routines: [RoutineItem] = try decodeArray(root["routines"]) { row in
            let id = try requireId(row)
            let title = try requireText(row, "title", 1...120)
            let category = try requireText(row, "category", 0...60)
            guard let duration = intValue(row["durationMinutes"]), RoutineSpec.durationRange.contains(duration),
                  let daysMask = intValue(row["daysMask"]), (1...RoutineSpec.everyDay).contains(daysMask),
                  let partStr = row["dayPart"] as? String,
                  let priority = intValue(row["priority"]), (1...3).contains(priority),
                  let active = row["active"] as? Bool,
                  let createdAt = int64Value(row["createdAt"]) else {
                throw BackupError.invalidData("Field rutinitas tidak valid")
            }
            let fixedStart = optionalInt(row["fixedStartMinute"])
            if let f = fixedStart, !(0...1439).contains(f) { throw BackupError.invalidData("Jam rutinitas tidak valid") }
            return RoutineItem(
                id: id, ownerUid: ownerUid, title: title, category: category,
                durationMinutes: duration, daysMask: daysMask, dayPart: DayPart.fromName(partStr),
                fixedStartMinute: fixedStart, priority: priority, active: active, createdAt: createdAt
            )
        }

        let total = tasks.count + subtasks.count + fixedSchedules.count + events.count + sessions.count + routines.count
        guard total <= maxRows else { throw BackupError.invalidData("Jumlah baris melebihi batas") }

        let taskIds = Set(tasks.map(\.id))
        guard taskIds.count == tasks.count,
              Set(subtasks.map(\.id)).count == subtasks.count,
              Set(fixedSchedules.map(\.id)).count == fixedSchedules.count,
              Set(events.map(\.id)).count == events.count,
              Set(sessions.map(\.id)).count == sessions.count,
              Set(routines.map(\.id)).count == routines.count else {
            throw BackupError.invalidData("Terdapat ID duplikat dalam backup")
        }
        guard subtasks.allSatisfy({ taskIds.contains($0.taskId) }),
              sessions.allSatisfy({ taskIds.contains($0.taskId) }) else {
            throw BackupError.invalidData("Referensi taskId tidak ditemukan")
        }

        var colors: [String: Int] = [:]
        if let map = root["courseColors"] as? [String: Any] {
            for (k, v) in map {
                if let idx = intValue(v), (0...9).contains(idx) {
                    colors[CourseColors.key(k)] = idx
                }
            }
        }

        return BackupData(
            profile: profile,
            tasks: tasks,
            subtasks: subtasks,
            fixedSchedules: fixedSchedules,
            events: events,
            sessions: sessions,
            courseColors: colors,
            routines: routines
        )
    }

    private static func decodeArray<T>(_ raw: Any?, map: ([String: Any]) throws -> T) throws -> [T] {
        guard let arr = raw as? [[String: Any]] else {
            if raw == nil || raw is NSNull { return [] }
            throw BackupError.invalidData("Format array tidak valid")
        }
        guard arr.count <= maxRows else { throw BackupError.invalidData("Array melebihi batas") }
        return try arr.map(map)
    }

    private static func requireId(_ row: [String: Any]) throws -> String {
        guard let id = row["id"] as? String, (1...64).contains(id.count),
              !id.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            throw BackupError.invalidData("ID baris kosong atau terlalu panjang")
        }
        return id
    }

    private static func requireText(_ row: [String: Any], _ key: String, _ range: ClosedRange<Int>) throws -> String {
        guard let raw = row[key] as? String else { throw BackupError.invalidData("Field \(key) tidak ada") }
        let trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard range.contains(trimmed.unicodeScalars.count), !trimmed.unicodeScalars.contains("\u{0}") else {
            throw BackupError.invalidData("Field \(key) di luar batas panjang")
        }
        return trimmed
    }

    private static func intValue(_ raw: Any?) -> Int? {
        if let n = raw as? Int { return n }
        if let n = raw as? NSNumber, !(raw is Bool) { return n.intValue }
        return nil
    }

    private static func int64Value(_ raw: Any?) -> Int64? {
        if let n = raw as? Int64 { return n }
        if let n = raw as? Int { return Int64(n) }
        if let n = raw as? NSNumber, !(raw is Bool) { return n.int64Value }
        return nil
    }

    private static func optionalInt(_ raw: Any?) -> Int? {
        guard let raw, !(raw is NSNull) else { return nil }
        return intValue(raw)
    }

    private static func optionalInt64(_ raw: Any?) -> Int64? {
        guard let raw, !(raw is NSNull) else { return nil }
        return int64Value(raw)
    }
}
