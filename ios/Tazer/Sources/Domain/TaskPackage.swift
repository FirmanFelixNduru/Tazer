import Foundation

// MARK: - Paket tugas kelompok (parity dengan android/data/TaskPackage.kt, format TAZER-TASK-V1)

public struct TaskPackage: Equatable, Sendable {
    public let title: String
    public let course: String
    public let description: String
    public let deadlineAt: Int64
    public let difficultyScore: Int
    public let estimatedMinutes: Int
    public let subtasks: [String]

    public init(title: String, course: String, description: String, deadlineAt: Int64, difficultyScore: Int, estimatedMinutes: Int, subtasks: [String]) {
        self.title = title
        self.course = course
        self.description = description
        self.deadlineAt = deadlineAt
        self.difficultyScore = difficultyScore
        self.estimatedMinutes = estimatedMinutes
        self.subtasks = subtasks
    }
}

public enum TaskPackageError: LocalizedError, Equatable {
    case notFound
    case newerVersion
    case corrupt

    public var errorDescription: String? {
        switch self {
        case .notFound: return "Kode paket tugas tidak ditemukan."
        case .newerVersion: return "Paket tugas dibuat oleh versi Tazer yang lebih baru."
        case .corrupt: return "Paket tugas rusak."
        }
    }
}

public enum TaskPackages {
    public static let prefix = "TAZER-TASK-V1:"
    public static let link = "tazer://import-task?d="
    public static let maxCode = 24 * 1024
    public static let maxSubtasks = 40

    public static func from(task: TaskItem, subtasks: [SubtaskItem]) -> TaskPackage {
        TaskPackage(
            title: task.title,
            course: task.course,
            description: task.description,
            deadlineAt: task.deadlineAt,
            difficultyScore: task.difficultyScore,
            estimatedMinutes: task.initialEstimatedMinutes,
            subtasks: Array(subtasks.sorted { $0.position < $1.position }.map(\.title).prefix(maxSubtasks))
        )
    }

    public static func isoInstant(_ epochMs: Int64) -> String {
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = epochMs % 1000 == 0
            ? [.withInternetDateTime]
            : [.withInternetDateTime, .withFractionalSeconds]
        return formatter.string(from: Date(timeIntervalSince1970: Double(epochMs) / 1000.0))
    }

    public static func parseInstant(_ text: String) -> Int64? {
        let plain = ISO8601DateFormatter()
        plain.formatOptions = [.withInternetDateTime]
        let fractional = ISO8601DateFormatter()
        fractional.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        guard let date = plain.date(from: text) ?? fractional.date(from: text) else { return nil }
        return Int64((date.timeIntervalSince1970 * 1000.0).rounded())
    }

    public static func encode(_ pack: TaskPackage) -> String {
        let object: [String: Any] = [
            "v": 1,
            "title": pack.title,
            "course": pack.course,
            "description": pack.description,
            "deadline": isoInstant(pack.deadlineAt),
            "difficulty": pack.difficultyScore,
            "minutes": pack.estimatedMinutes,
            "subtasks": pack.subtasks,
        ]
        let data = (try? JSONSerialization.data(withJSONObject: object, options: [.sortedKeys])) ?? Data()
        return base64URLEncode(data)
    }

    /// Ringkasan terbaca untuk aplikasi chat, diikuti tautan ketuk-untuk-impor dan kode tempel.
    public static func shareText(_ pack: TaskPackage, timeZone: TimeZone) -> String {
        let encoded = encode(pack)
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "id_ID")
        formatter.timeZone = timeZone
        formatter.dateFormat = "EEEE, d MMMM yyyy HH:mm"
        var lines: [String] = []
        lines.append("📚 \(pack.title)")
        lines.append("Kategori: \(pack.course)")
        lines.append("Deadline: \(formatter.string(from: Date(timeIntervalSince1970: Double(pack.deadlineAt) / 1000.0)))")
        lines.append("Kesulitan \(pack.difficultyScore)/5 · Estimasi \(pack.estimatedMinutes) menit")
        let desc = pack.description.trimmingCharacters(in: .whitespacesAndNewlines)
        if !desc.isEmpty {
            lines.append("")
            lines.append(desc)
        }
        if !pack.subtasks.isEmpty {
            lines.append("")
            lines.append("Langkah:")
            for (index, step) in pack.subtasks.enumerated() {
                lines.append("\(index + 1). \(step)")
            }
        }
        lines.append("")
        lines.append("Impor ke Tazer: \(link)\(encoded)")
        lines.append(prefix + encoded)
        return lines.joined(separator: "\n")
    }

    /// Mencari kode atau tautan di teks tempel, lalu memvalidasinya seperti formulir tugas.
    public static func decode(_ text: String) throws -> TaskPackage {
        guard let encoded = firstMatch(text, pattern: "TAZER-TASK-V1:([A-Za-z0-9_-]+)")
            ?? firstMatch(text, pattern: "tazer(?:-debug)?://import-task\\?d=([A-Za-z0-9_-]+)"),
            encoded.utf8.count <= maxCode else {
            throw TaskPackageError.notFound
        }
        guard let data = base64URLDecode(encoded),
              let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            throw TaskPackageError.corrupt
        }
        guard let version = (json["v"] as? NSNumber)?.intValue else { throw TaskPackageError.corrupt }
        guard version == 1 else { throw TaskPackageError.newerVersion }

        func field(_ key: String, max: Int, min: Int = 1) throws -> String {
            guard let raw = json[key] as? String else { throw TaskPackageError.corrupt }
            let value = raw.trimmingCharacters(in: .whitespacesAndNewlines)
            guard (min...max).contains(value.unicodeScalars.count), !value.unicodeScalars.contains("\u{0}") else {
                throw TaskPackageError.corrupt
            }
            return value
        }

        let title = try field("title", max: 120)
        let course = try field("course", max: 120)
        let description = try field("description", max: 4000, min: 0)
        guard let deadlineText = json["deadline"] as? String, let deadline = parseInstant(deadlineText) else {
            throw TaskPackageError.corrupt
        }
        guard let difficulty = (json["difficulty"] as? NSNumber)?.intValue, (1...5).contains(difficulty),
              let minutes = (json["minutes"] as? NSNumber)?.intValue, (1...10080).contains(minutes) else {
            throw TaskPackageError.corrupt
        }
        let rawSteps = (json["subtasks"] as? [Any]) ?? []
        guard rawSteps.count <= maxSubtasks else { throw TaskPackageError.corrupt }
        var steps: [String] = []
        for item in rawSteps {
            guard let text = item as? String else { throw TaskPackageError.corrupt }
            let step = text.trimmingCharacters(in: .whitespacesAndNewlines)
            guard (1...120).contains(step.unicodeScalars.count) else { throw TaskPackageError.corrupt }
            steps.append(step)
        }
        return TaskPackage(
            title: title,
            course: course,
            description: description,
            deadlineAt: deadline,
            difficultyScore: difficulty,
            estimatedMinutes: minutes,
            subtasks: steps
        )
    }

    private static func firstMatch(_ text: String, pattern: String) -> String? {
        guard let regex = try? NSRegularExpression(pattern: pattern) else { return nil }
        let range = NSRange(text.startIndex..., in: text)
        guard let match = regex.firstMatch(in: text, range: range), match.numberOfRanges > 1,
              let r = Range(match.range(at: 1), in: text) else { return nil }
        return String(text[r])
    }

    public static func base64URLEncode(_ data: Data) -> String {
        data.base64EncodedString()
            .replacingOccurrences(of: "+", with: "-")
            .replacingOccurrences(of: "/", with: "_")
            .replacingOccurrences(of: "=", with: "")
    }

    public static func base64URLDecode(_ text: String) -> Data? {
        var s = text.replacingOccurrences(of: "-", with: "+").replacingOccurrences(of: "_", with: "/")
        while s.count % 4 != 0 { s += "=" }
        return Data(base64Encoded: s)
    }
}
