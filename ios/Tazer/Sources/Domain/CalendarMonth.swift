import Foundation

public enum AgendaKind: Int, CaseIterable, Comparable, Sendable {
    case fixed = 0
    case event = 1
    case routine = 2
    case task = 3

    public var label: String {
        switch self {
        case .fixed: return "Jadwal Tetap"
        case .event: return "Acara"
        case .routine: return "Rutinitas"
        case .task: return "Tugas"
        }
    }

    public var legend: String {
        switch self {
        case .fixed: return "Tetap"
        case .event: return "Acara"
        case .routine: return "Rutinitas"
        case .task: return "Tugas"
        }
    }

    public static func < (lhs: AgendaKind, rhs: AgendaKind) -> Bool {
        lhs.rawValue < rhs.rawValue
    }
}

public enum CalendarViewMode: String, CaseIterable, Sendable {
    case month = "Bulan"
    case agenda = "Agenda"
}

public struct AgendaEntry: Identifiable, Equatable, Sendable {
    public let key: String
    public let date: CivilDate
    public let kind: AgendaKind
    public let title: String
    public let startMinute: Int?
    public let endMinute: Int?
    public let detail: String?

    public var id: String { key }

    public init(
        key: String,
        date: CivilDate,
        kind: AgendaKind,
        title: String,
        startMinute: Int?,
        endMinute: Int?,
        detail: String? = nil
    ) {
        self.key = key
        self.date = date
        self.kind = kind
        self.title = title
        self.startMinute = startMinute
        self.endMinute = endMinute
        self.detail = detail
    }
}

public struct YearMonth: Hashable, Comparable, Sendable {
    public let year: Int
    public let month: Int // 1...12

    public init(year: Int, month: Int) {
        self.year = year
        self.month = month
    }

    public init(date: CivilDate) {
        self.year = date.year
        self.month = date.month
    }

    public var lengthOfMonth: Int {
        CivilDate(year: year, month: month, day: 1).lengthOfMonth
    }

    public func atDay(_ day: Int) -> CivilDate {
        CivilDate(year: year, month: month, day: day)
    }

    public func addingMonths(_ delta: Int) -> YearMonth {
        let total = (year * 12 + (month - 1)) + delta
        let newYear = total >= 0 ? total / 12 : (total - 11) / 12
        let newMonth = total - newYear * 12 + 1
        return YearMonth(year: newYear, month: newMonth)
    }

    public static func < (lhs: YearMonth, rhs: YearMonth) -> Bool {
        if lhs.year != rhs.year { return lhs.year < rhs.year }
        return lhs.month < rhs.month
    }
}

public enum CalendarMonth {
    public static let maxDots = 3

    /// Sunday-first grid of `month`.
    public static func cells(month: YearMonth) -> [CivilDate?] {
        let lead = month.atDay(1).isoDayOfWeek % 7 // Sunday (7) -> 0, Monday (1) -> 1
        var filled: [CivilDate?] = Array(repeating: nil, count: lead)
        for day in 1...month.lengthOfMonth {
            filled.append(month.atDay(day))
        }
        let remainder = (7 - filled.count % 7) % 7
        if remainder > 0 {
            filled.append(contentsOf: Array(repeating: nil, count: remainder))
        }
        return filled
    }

    public static func dots(kinds: [AgendaKind]) -> [AgendaKind] {
        Array(Set(kinds).sorted().prefix(maxDots))
    }

    public static func chronological(_ entries: [AgendaEntry]) -> [AgendaEntry] {
        entries.sorted { a, b in
            if a.date != b.date { return a.date < b.date }
            let aTimed = a.startMinute != nil
            let bTimed = b.startMinute != nil
            if aTimed != bTimed { return !aTimed } // all-day first
            if (a.startMinute ?? 0) != (b.startMinute ?? 0) {
                return (a.startMinute ?? 0) < (b.startMinute ?? 0)
            }
            if a.kind != b.kind { return a.kind < b.kind }
            if a.title != b.title { return a.title < b.title }
            return a.key < b.key
        }
    }

    public static func monthAgenda(month: YearMonth, entries: [AgendaEntry]) -> [AgendaEntry] {
        chronological(entries.filter { YearMonth(date: $0.date) == month })
    }

    public static func timeLabel(_ entry: AgendaEntry) -> String {
        guard let start = entry.startMinute else { return "Seharian" }
        if let end = entry.endMinute, end > start {
            return "\(formatMinuteClock(start)) – \(formatMinuteClock(end))"
        }
        return formatMinuteClock(start)
    }
}
