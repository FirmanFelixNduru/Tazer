import Foundation

// MARK: - OfflineAnalyzer (docs/SCHEDULER_SPEC.md#analisis-offline)

public struct OfflineAnalysis: Equatable, Sendable {
    public let difficultyScore: Int
    public let estimatedMinutes: Int
    public let subtasks: [String]
}

public enum OfflineAnalyzer {
    private static let deadlineWindowMs: Int64 = 48 * 60 * 60 * 1000
    private static let minutesByScore = [25, 50, 90, 150, 240]
    private static let keywords = ["coding", "makalah", "presentasi", "kelompok"]

    public static func analyze(title: String, description: String, deadlineAt: Int64, now: Int64) -> OfflineAnalysis {
        let text = "\(title)\n\(description)".lowercased()
        let pattern = "(?<![\\p{L}\\p{M}\\p{N}_])(coding|makalah|presentasi|kelompok)(?![\\p{L}\\p{M}\\p{N}_])"
        var topics = Set<String>()
        if let regex = try? NSRegularExpression(pattern: pattern, options: []) {
            let range = NSRange(text.startIndex..<text.endIndex, in: text)
            for match in regex.matches(in: text, options: [], range: range) {
                if let r = Range(match.range, in: text) {
                    topics.insert(String(text[r]))
                }
            }
        }
        let lengthBonus = description.trimmingCharacters(in: .whitespacesAndNewlines).count >= 240 ? 1 : 0
        let deadlineBonus = (now >= Int64.max - deadlineWindowMs || deadlineAt <= now + deadlineWindowMs) ? 1 : 0
        let difficulty = min(5, max(1, 1 + topics.count + lengthBonus + deadlineBonus))

        let steps: [String]
        if topics.contains("coding") {
            steps = [
                "Catat input, output, dan aturan program",
                "Buat contoh uji untuk tiap aturan",
                "Implementasikan fungsi inti",
                "Jalankan pengujian dan perbaiki kasus yang gagal",
            ]
        } else if topics.contains("makalah") {
            steps = [
                "Tentukan pertanyaan dan ruang lingkup makalah",
                "Kumpulkan referensi dan catat sumbernya",
                "Susun kerangka lalu tulis draf",
                "Periksa argumen, kutipan, dan format akhir",
            ]
        } else if topics.contains("presentasi") {
            steps = [
                "Tentukan pesan utama dan urutan penjelasan",
                "Buat slide untuk tiap poin utama",
                "Latihan presentasi sambil mengukur durasi",
                "Periksa keterbacaan slide dan format berkas",
            ]
        } else if topics.contains("kelompok") {
            steps = [
                "Sepakati hasil akhir dan tenggat internal",
                "Bagi bagian kerja dan tetapkan penanggung jawab",
                "Gabungkan bagian tiap anggota",
                "Periksa hasil bersama sebelum dikumpulkan",
            ]
        } else {
            steps = [
                "Ringkas instruksi dan kriteria tugas",
                "Siapkan bahan dan kerjakan bagian utama",
                "Periksa hasil terhadap kriteria pengumpulan",
            ]
        }
        return OfflineAnalysis(difficultyScore: difficulty, estimatedMinutes: minutesByScore[difficulty - 1], subtasks: steps)
    }
}

// MARK: - PaceCalibration

public struct PaceSample: Equatable, Sendable {
    public let course: String
    public let baselineMinutes: Int
    public let actualWorkMs: Int64

    public init(course: String, baselineMinutes: Int, actualWorkMs: Int64) {
        self.course = course
        self.baselineMinutes = baselineMinutes
        self.actualWorkMs = actualWorkMs
    }
}

public enum PaceCalibration {
    private static let estimateRange = 1...10_080
    private static let minSamples = 3

    public static func factor(course: String, samples: [PaceSample]) -> Double? {
        let normalized = CourseColors.key(course)
        let valid = samples.filter { estimateRange.contains($0.baselineMinutes) && $0.actualWorkMs > 0 }
        let matching = valid.filter { !normalized.isEmpty && CourseColors.key($0.course) == normalized }
        let selected = matching.count >= minSamples ? matching : valid
        guard selected.count >= minSamples else { return nil }

        let ratios = selected.map { Double($0.actualWorkMs) / (Double($0.baselineMinutes) * 60_000.0) }.sorted()
        let mid = ratios.count / 2
        let median = ratios.count % 2 == 0 ? (ratios[mid - 1] + ratios[mid]) / 2.0 : ratios[mid]
        return min(max(median, 0.75), 1.80)
    }

    public static func adjustedMinutes(baselineMinutes: Int, factor: Double?) -> Int {
        let raw = Int((Double(baselineMinutes) * (factor ?? 1.0)).rounded())
        return min(max(raw, estimateRange.lowerBound), estimateRange.upperBound)
    }
}

// MARK: - CourseColors (exact FNV-1a + MurmurHash3 finalizer parity with Android)

public struct CourseTone: Equatable, Sendable {
    public let containerHex: UInt32
    public let inkHex: UInt32
    public let accentHex: UInt32
}

public struct CourseSwatch: Equatable, Sendable {
    public let name: String
    public let light: CourseTone
    public let dark: CourseTone

    public func tone(dark isDark: Bool) -> CourseTone {
        isDark ? dark : light
    }
}

public enum CourseColors {
    public static let palette: [CourseSwatch] = [
        CourseSwatch(name: "Hijau", light: .init(containerHex: 0xC8EBD9, inkHex: 0x0B3D27, accentHex: 0x1F7A4D), dark: .init(containerHex: 0x173B2B, inkHex: 0xC5EFD8, accentHex: 0x6FD1A0)),
        CourseSwatch(name: "Biru", light: .init(containerHex: 0xD3E3FB, inkHex: 0x0D2E5C, accentHex: 0x2D63B8), dark: .init(containerHex: 0x1A2E4D, inkHex: 0xD3E3FB, accentHex: 0x8AB4F8)),
        CourseSwatch(name: "Ungu", light: .init(containerHex: 0xE6DAF7, inkHex: 0x35185C, accentHex: 0x7446B3), dark: .init(containerHex: 0x2F2147, inkHex: 0xE6DAF7, accentHex: 0xC2A3F0)),
        CourseSwatch(name: "Merah muda", light: .init(containerHex: 0xF8D9E6, inkHex: 0x5C0F31, accentHex: 0xB03A6B), dark: .init(containerHex: 0x4A1C30, inkHex: 0xF8D9E6, accentHex: 0xF29BBE)),
        CourseSwatch(name: "Jingga", light: .init(containerHex: 0xFCE0C8, inkHex: 0x5A2A05, accentHex: 0xB35C14), dark: .init(containerHex: 0x4A2C14, inkHex: 0xFCE0C8, accentHex: 0xF5AC6E)),
        CourseSwatch(name: "Kuning", light: .init(containerHex: 0xF5EBB8, inkHex: 0x493D00, accentHex: 0x8A7300), dark: .init(containerHex: 0x3D3610, inkHex: 0xF5EBB8, accentHex: 0xE3CC5A)),
        CourseSwatch(name: "Toska", light: .init(containerHex: 0xC9ECEC, inkHex: 0x003B3D, accentHex: 0x137A7E), dark: .init(containerHex: 0x113A3B, inkHex: 0xC9ECEC, accentHex: 0x6CD2D4)),
        CourseSwatch(name: "Nila", light: .init(containerHex: 0xDCDDF8, inkHex: 0x22245C, accentHex: 0x4E52B8), dark: .init(containerHex: 0x25264D, inkHex: 0xDCDDF8, accentHex: 0xA5A8F5)),
        CourseSwatch(name: "Cokelat", light: .init(containerHex: 0xEDDDD0, inkHex: 0x4A2A12, accentHex: 0x8C5A33), dark: .init(containerHex: 0x3D2A1C, inkHex: 0xEDDDD0, accentHex: 0xD4A98A)),
        CourseSwatch(name: "Abu", light: .init(containerHex: 0xE1E4E3, inkHex: 0x262B29, accentHex: 0x5E6764), dark: .init(containerHex: 0x2B302E, inkHex: 0xE1E4E3, accentHex: 0xAFB8B4)),
    ]

    public static func key(_ course: String) -> String {
        course
            .trimmingCharacters(in: .whitespacesAndNewlines)
            .split(whereSeparator: { $0.isWhitespace })
            .joined(separator: " ")
            .lowercased()
    }

    public static func automaticIndex(_ course: String) -> Int {
        var hash: UInt32 = 0x811C9DC5
        for byte in key(course).utf8 {
            hash = (hash ^ UInt32(byte)) &* 0x01000193
        }
        hash ^= hash >> 16
        hash = hash &* 0x85EBCA6B
        hash ^= hash >> 13
        hash = hash &* 0xC2B2AE35
        hash ^= hash >> 16
        return Int(hash % UInt32(palette.count))
    }

    public static func index(_ course: String, overrides: [String: Int] = [:]) -> Int {
        if let idx = overrides[key(course)], palette.indices.contains(idx) {
            return idx
        }
        return automaticIndex(course)
    }

    public static func swatch(_ course: String, overrides: [String: Int] = [:]) -> CourseSwatch {
        palette[index(course, overrides: overrides)]
    }

    public static func contrast(_ firstHex: UInt32, _ secondHex: UInt32) -> Double {
        let a = luminance(firstHex)
        let b = luminance(secondHex)
        return (max(a, b) + 0.05) / (min(a, b) + 0.05)
    }

    private static func luminance(_ hex: UInt32) -> Double {
        func channel(_ shift: UInt32) -> Double {
            let value = Double((hex >> shift) & 0xFF) / 255.0
            return value <= 0.03928 ? value / 12.92 : pow((value + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}

// MARK: - TaskSearch

public enum DeadlineRange: String, CaseIterable, Sendable {
    case all = "Semua"
    case today = "Hari Ini"
    case threeDays = "3 Hari"
    case thisWeek = "Minggu Ini"
    case overdue = "Terlambat"
}

public enum DurationRange: String, CaseIterable, Sendable {
    case all = "Semua"
    case short = "≤ 30 mnt"
    case medium = "30–90 mnt"
    case long = "> 90 mnt"

    public func matches(_ minutes: Int) -> Bool {
        switch self {
        case .all: return true
        case .short: return minutes <= 30
        case .medium: return (31...90).contains(minutes)
        case .long: return minutes > 90
        }
    }
}

public enum TaskSort: String, CaseIterable, Sendable {
    case priority = "Prioritas Tertinggi"
    case deadline = "Deadline Terdekat"
    case difficulty = "Kesulitan Tertinggi"
    case shortest = "Durasi Terpendek"
}

public struct TaskQuery: Equatable, Sendable {
    public var text: String = ""
    public var courses: Set<String> = []
    public var difficulties: Set<Int> = []
    public var deadline: DeadlineRange = .all
    public var duration: DurationRange = .all
    public var sort: TaskSort = .priority
    public var openSubtasksOnly: Bool = false

    public init() {}

    public var filterCount: Int {
        courses.count + difficulties.count +
            (deadline != .all ? 1 : 0) +
            (duration != .all ? 1 : 0) +
            (sort != .priority ? 1 : 0) +
            (openSubtasksOnly ? 1 : 0)
    }

    public var isActive: Bool {
        !text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty || filterCount > 0
    }

    public mutating func resetFilters() {
        courses = []
        difficulties = []
        deadline = .all
        duration = .all
        sort = .priority
        openSubtasksOnly = false
    }
}

public enum TaskSearch {
    public static func normalize(_ value: String) -> String {
        value
            .folding(options: [.diacriticInsensitive, .caseInsensitive], locale: Locale(identifier: "en_US_POSIX"))
            .split(whereSeparator: { $0.isWhitespace })
            .joined(separator: " ")
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    public static func matches(
        query: TaskQuery,
        task: TaskItem,
        openSubtasks: Int,
        now: Int64,
        timeZone: TimeZone
    ) -> Bool {
        if !query.courses.isEmpty {
            let taskKey = CourseColors.key(task.course)
            if !query.courses.contains(where: { CourseColors.key($0) == taskKey }) { return false }
        }
        if !query.difficulties.isEmpty && !query.difficulties.contains(task.difficultyScore) {
            return false
        }
        if !inRange(query.deadline, deadlineAt: task.deadlineAt, now: now, timeZone: timeZone) {
            return false
        }
        let minutes = task.status == .done ? task.initialEstimatedMinutes : task.remainingMinutes
        if !query.duration.matches(minutes) { return false }
        if query.openSubtasksOnly && openSubtasks == 0 { return false }

        let words = normalize(query.text).split(separator: " ").map(String.init)
        if words.isEmpty { return true }
        let haystack = normalize("\(task.title) \(task.course) \(task.description)")
        return words.allSatisfy { haystack.contains($0) }
    }

    public static func inRange(_ range: DeadlineRange, deadlineAt: Int64, now: Int64, timeZone: TimeZone) -> Bool {
        let today = CivilDate.from(epochMs: now, timeZone: timeZone)
        switch range {
        case .all:
            return true
        case .overdue:
            return deadlineAt < now
        case .today:
            return deadlineAt >= now && deadlineAt < today.addingDays(1).startOfDayMs(timeZone: timeZone)
        case .threeDays:
            return deadlineAt >= now && deadlineAt < today.addingDays(3).startOfDayMs(timeZone: timeZone)
        case .thisWeek:
            let daysUntilMonday = Int64(8 - today.isoDayOfWeek)
            return deadlineAt >= now && deadlineAt < today.addingDays(daysUntilMonday).startOfDayMs(timeZone: timeZone)
        }
    }

    public static func courses(from names: [String]) -> [String] {
        var seen = Set<String>()
        var out: [String] = []
        for name in names {
            let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
            guard !trimmed.isEmpty else { continue }
            let k = CourseColors.key(trimmed)
            if seen.insert(k).inserted {
                out.append(trimmed)
            }
        }
        return out.sorted { CourseColors.key($0) < CourseColors.key($1) }
    }
}

// MARK: - WeeklyStatistics

public struct DailyFocusPoint: Identifiable, Equatable, Sendable {
    public let day: CivilDate
    public let minutes: Int
    public var id: Int64 { day.epochDay }
}

public struct CourseFocusBreakdown: Identifiable, Equatable, Sendable {
    public let course: String
    public let minutes: Int
    public var id: String { CourseColors.key(course) }
}

public struct WeeklyStatsSummary: Equatable, Sendable {
    public let endDay: CivilDate
    public let daily: [DailyFocusPoint]
    public let totalFocusMinutes: Int
    public let completedTasks: Int
    public let accuracyPercent: Int?
    public let streakDays: Int
    public let byCourse: [CourseFocusBreakdown]
}

public enum WeeklyStatistics {
    public static func compute(
        endDay: CivilDate,
        tasks: [TaskItem],
        sessions: [WorkSessionItem],
        timeZone: TimeZone
    ) -> WeeklyStatsSummary {
        let startDay = endDay.addingDays(-6)
        let days = (0..<7).map { startDay.addingDays(Int64($0)) }
        let taskMap = Dictionary(uniqueKeysWithValues: tasks.map { ($0.id, $0) })

        var dailyMs: [Int64: Int64] = [:]
        var courseMs: [String: (label: String, ms: Int64)] = [:]

        for s in sessions where s.state == .done {
            guard let actual = s.actualWorkMs, actual > 0 else { continue }
            let ended = s.endedAt ?? s.plannedEndAt
            let day = CivilDate.from(epochMs: ended, timeZone: timeZone)
            guard day >= startDay && day <= endDay else { continue }
            dailyMs[day.epochDay, default: 0] += actual
            if let task = taskMap[s.taskId] {
                let k = CourseColors.key(task.course)
                let prev = courseMs[k] ?? (task.course, 0)
                courseMs[k] = (prev.label, prev.ms + actual)
            }
        }

        let daily = days.map { DailyFocusPoint(day: $0, minutes: Int((dailyMs[$0.epochDay] ?? 0) / 60_000)) }
        let totalFocusMinutes = Int(dailyMs.values.reduce(0, +) / 60_000)

        let completedInRange = tasks.filter { task in
            guard task.status == .done, let doneAt = task.completedAt else { return false }
            let day = CivilDate.from(epochMs: doneAt, timeZone: timeZone)
            return day >= startDay && day <= endDay
        }

        var errors: [Double] = []
        for task in completedInRange {
            let actual = sessions
                .filter { $0.taskId == task.id && $0.state == .done }
                .compactMap(\.actualWorkMs)
                .reduce(Int64(0), +)
            guard actual > 0, task.initialEstimatedMinutes > 0 else { continue }
            let ratio = Double(actual) / (Double(task.initialEstimatedMinutes) * 60_000.0)
            errors.append(abs(ratio - 1.0))
        }
        let accuracy: Int? = errors.isEmpty ? nil : Int((100.0 * max(0.0, 1.0 - (errors.reduce(0, +) / Double(errors.count)))).rounded())

        let onTimeDays: Set<Int64> = Set(tasks.compactMap { task -> Int64? in
            guard task.status == .done, let doneAt = task.completedAt, doneAt <= task.deadlineAt else { return nil }
            return CivilDate.from(epochMs: doneAt, timeZone: timeZone).epochDay
        })
        var streak = 0
        var cursor = onTimeDays.contains(endDay.epochDay) ? endDay.epochDay : endDay.epochDay - 1
        while onTimeDays.contains(cursor) {
            streak += 1
            cursor -= 1
        }

        let byCourse = courseMs.values
            .map { CourseFocusBreakdown(course: $0.label, minutes: Int($0.ms / 60_000)) }
            .filter { $0.minutes > 0 }
            .sorted { $0.minutes > $1.minutes }

        return WeeklyStatsSummary(
            endDay: endDay,
            daily: daily,
            totalFocusMinutes: totalFocusMinutes,
            completedTasks: completedInRange.count,
            accuracyPercent: accuracy,
            streakDays: streak,
            byCourse: byCourse
        )
    }
}
