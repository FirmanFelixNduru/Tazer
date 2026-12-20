import Foundation

// MARK: - Smart Daily Briefing (parity dengan android/domain/DailyBriefing.kt)

public enum BriefingKind: String, CaseIterable, Sendable {
    case morning
    case evening
}

public struct BriefingSettings: Codable, Equatable, Sendable {
    public var morningEnabled: Bool
    public var morningMinute: Int
    public var eveningEnabled: Bool
    public var eveningMinute: Int

    public init(
        morningEnabled: Bool = false,
        morningMinute: Int = 7 * 60,
        eveningEnabled: Bool = false,
        eveningMinute: Int = 21 * 60
    ) {
        self.morningEnabled = morningEnabled
        self.morningMinute = morningMinute
        self.eveningEnabled = eveningEnabled
        self.eveningMinute = eveningMinute
    }

    public func enabled(_ kind: BriefingKind) -> Bool {
        kind == .morning ? morningEnabled : eveningEnabled
    }

    public func minute(_ kind: BriefingKind) -> Int {
        kind == .morning ? morningMinute : eveningMinute
    }
}

public struct BriefingTask: Equatable, Sendable {
    public let id: String
    public let title: String
    public let deadlineAt: Int64
    public let createdAt: Int64
    public let remainingMinutes: Int
    public let difficultyScore: Int
    public let completedAt: Int64?

    public init(id: String, title: String, deadlineAt: Int64, createdAt: Int64, remainingMinutes: Int, difficultyScore: Int, completedAt: Int64?) {
        self.id = id
        self.title = title
        self.deadlineAt = deadlineAt
        self.createdAt = createdAt
        self.remainingMinutes = remainingMinutes
        self.difficultyScore = difficultyScore
        self.completedAt = completedAt
    }
}

/// `open` mencakup sesi PENDING atau aktif; `done` mencakup sesi yang ditutup sebagai DONE.
public struct BriefingSession: Equatable, Sendable {
    public let startAt: Int64
    public let minutes: Int
    public let done: Bool
    public let open: Bool

    public init(startAt: Int64, minutes: Int, done: Bool, open: Bool) {
        self.startAt = startAt
        self.minutes = minutes
        self.done = done
        self.open = open
    }
}

public struct BriefingMessage: Equatable, Sendable {
    public let title: String
    public let body: String
}

public enum DailyBriefing {
    /// Kemunculan jam dinding `minute` berikutnya setelah `now` (tepat sesudah, bukan sama).
    public static func nextTrigger(now: Int64, timeZone: TimeZone, minute: Int) -> Int64 {
        let clamped = min(max(minute, 0), 1439)
        let today = CivilDate.from(epochMs: now, timeZone: timeZone)
        let todayAt = today.epochMs(atLocalMinute: clamped, timeZone: timeZone)
        if todayAt > now { return todayAt }
        return today.addingDays(1).epochMs(atLocalMinute: clamped, timeZone: timeZone)
    }

    public static func morning(now: Int64, timeZone: TimeZone, tasks: [BriefingTask], sessions: [BriefingSession]) -> BriefingMessage {
        let today = sessionsToday(sessions, now: now, timeZone: timeZone).filter { $0.open || $0.done }
        let minutes = today.reduce(0) { $0 + $1.minutes }
        let open = tasks.filter { $0.completedAt == nil }
        let ranked = Scheduler.rank(
            open.map { SchedulingTask(id: $0.id, deadlineAt: $0.deadlineAt, createdAt: $0.createdAt, remainingMinutes: $0.remainingMinutes, difficultyScore: $0.difficultyScore) },
            now: now
        )
        let top = ranked.first.flatMap { first in open.first { $0.id == first.id } }
        let title = today.isEmpty
            ? "Hari ini belum ada sesi fokus"
            : "Hari ini: \(today.count) sesi fokus · \(duration(minutes))"
        let body: String
        if let top {
            body = "Prioritas #1: \(top.title) (deadline \(deadlineText(top.deadlineAt, timeZone: timeZone))). Ketuk untuk membuka jadwal hari ini."
        } else {
            body = "Belum ada tugas aktif. Tambahkan tugas agar Tazer bisa menyusun jadwalmu."
        }
        return BriefingMessage(title: title, body: body)
    }

    public static func evening(now: Int64, timeZone: TimeZone, tasks: [BriefingTask], sessions: [BriefingSession]) -> BriefingMessage {
        let today = sessionsToday(sessions, now: now, timeZone: timeZone)
        let done = today.filter(\.done).count
        let left = today.filter(\.open).count
        let window = dayWindow(now: now, timeZone: timeZone)
        let finished = tasks.filter { task in
            guard let completed = task.completedAt else { return false }
            return completed >= window.start && completed < window.end
        }.count
        let tasksLine = finished > 0 ? " dan \(finished) tugas" : ""
        if done + left == 0 && finished == 0 {
            return BriefingMessage(
                title: "Review malam: hari ini tanpa sesi fokus",
                body: "Ketuk untuk melihat statistik dan menyiapkan jadwal besok."
            )
        }
        if left == 0 {
            return BriefingMessage(
                title: "Semua target hari ini beres",
                body: "\(done) sesi fokus\(tasksLine) selesai. Istirahat yang cukup, lalu lanjutkan besok."
            )
        }
        let prefix = finished > 0 ? "\(finished) tugas selesai hari ini. " : ""
        return BriefingMessage(
            title: "Review malam: \(done) dari \(done + left) sesi selesai",
            body: prefix + "\(left) sesi masih tersisa. Ketuk untuk evaluasi di Statistik dan susun ulang jadwal besok."
        )
    }

    public static func duration(_ minutes: Int) -> String {
        if minutes < 60 { return "\(minutes) mnt" }
        if minutes % 60 == 0 { return "\(minutes / 60) jam" }
        return "\(minutes / 60) jam \(minutes % 60) mnt"
    }

    private static func dayWindow(now: Int64, timeZone: TimeZone) -> (start: Int64, end: Int64) {
        let day = CivilDate.from(epochMs: now, timeZone: timeZone)
        return (day.startOfDayMs(timeZone: timeZone), day.addingDays(1).startOfDayMs(timeZone: timeZone))
    }

    private static func sessionsToday(_ sessions: [BriefingSession], now: Int64, timeZone: TimeZone) -> [BriefingSession] {
        let window = dayWindow(now: now, timeZone: timeZone)
        return sessions.filter { $0.startAt >= window.start && $0.startAt < window.end }
    }

    private static func deadlineText(_ epochMs: Int64, timeZone: TimeZone) -> String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "id_ID")
        formatter.timeZone = timeZone
        formatter.dateFormat = "EEE, d MMM HH:mm"
        return formatter.string(from: Date(timeIntervalSince1970: Double(epochMs) / 1000.0))
    }
}
