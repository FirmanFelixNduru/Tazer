import Foundation

// MARK: - CivilDate (exact parity with java.time.LocalDate & epochDay)

public struct CivilDate: Hashable, Comparable, Codable, Sendable {
    public let year: Int
    public let month: Int // 1...12
    public let day: Int   // 1...31

    public init(year: Int, month: Int, day: Int) {
        self.year = year
        self.month = month
        self.day = day
    }

    /// Days since 1970-01-01 (Howard Hinnant's algorithm; exact parity with java.time.LocalDate.toEpochDay).
    public var epochDay: Int64 {
        var y = Int64(year)
        let m = Int64(month)
        let d = Int64(day)
        if m <= 2 { y -= 1 }
        let era = (y >= 0 ? y : y - 399) / 400
        let yoe = y - era * 400
        let doy = (153 * (m + (m > 2 ? -3 : 9)) + 2) / 5 + d - 1
        let doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    public init(epochDay: Int64) {
        let z = epochDay + 719468
        let era = (z >= 0 ? z : z - 146096) / 146097
        let doe = z - era * 146097
        let yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        var y = yoe + era * 400
        let doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        let mp = (5 * doy + 2) / 153
        let d = doy - (153 * mp + 2) / 5 + 1
        let m = mp + (mp < 10 ? 3 : -9)
        if m <= 2 { y += 1 }
        self.year = Int(y)
        self.month = Int(m)
        self.day = Int(d)
    }

    /// ISO-8601 day of week: Monday = 1, ..., Sunday = 7.
    public var isoDayOfWeek: Int {
        // 1970-01-01 was Thursday (ISO 4)
        let mod = ((epochDay + 3) % 7 + 7) % 7
        return Int(mod) + 1
    }

    public func addingDays(_ days: Int64) -> CivilDate {
        CivilDate(epochDay: epochDay + days)
    }

    public var lengthOfMonth: Int {
        let nextMonth: CivilDate = month == 12
            ? CivilDate(year: year + 1, month: 1, day: 1)
            : CivilDate(year: year, month: month + 1, day: 1)
        let first = CivilDate(year: year, month: month, day: 1)
        return Int(nextMonth.epochDay - first.epochDay)
    }

    public static func < (lhs: CivilDate, rhs: CivilDate) -> Bool {
        lhs.epochDay < rhs.epochDay
    }

    public static func from(epochMs: Int64, timeZone: TimeZone) -> CivilDate {
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = timeZone
        let date = Date(timeIntervalSince1970: Double(epochMs) / 1000.0)
        let comps = cal.dateComponents([.year, .month, .day], from: date)
        return CivilDate(year: comps.year ?? 1970, month: comps.month ?? 1, day: comps.day ?? 1)
    }

    public static func localMinute(epochMs: Int64, timeZone: TimeZone) -> Int {
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = timeZone
        let date = Date(timeIntervalSince1970: Double(epochMs) / 1000.0)
        let comps = cal.dateComponents([.hour, .minute], from: date)
        return (comps.hour ?? 0) * 60 + (comps.minute ?? 0)
    }

    public func startOfDayMs(timeZone: TimeZone) -> Int64 {
        epochMs(atLocalMinute: 0, timeZone: timeZone)
    }

    public func epochMs(atLocalMinute minute: Int, timeZone: TimeZone, preferLaterOffset: Bool = false) -> Int64 {
        if minute >= 1440 {
            return addingDays(Int64(minute / 1440)).epochMs(atLocalMinute: minute % 1440, timeZone: timeZone, preferLaterOffset: preferLaterOffset)
        }
        var cal = Calendar(identifier: .gregorian)
        cal.timeZone = timeZone
        var comps = DateComponents()
        comps.year = year
        comps.month = month
        comps.day = day
        comps.hour = minute / 60
        comps.minute = minute % 60
        comps.second = 0
        if let date = cal.date(from: comps) {
            if preferLaterOffset {
                let offset = timeZone.secondsFromGMT(for: date)
                let probe = date.addingTimeInterval(3600)
                let laterOffset = timeZone.secondsFromGMT(for: probe)
                if laterOffset < offset {
                    let shifted = date.addingTimeInterval(Double(offset - laterOffset))
                    let check = cal.dateComponents([.year, .month, .day, .hour, .minute], from: shifted)
                    if check.year == year && check.month == month && check.day == day &&
                        check.hour == comps.hour && check.minute == comps.minute {
                        return Int64((shifted.timeIntervalSince1970 * 1000.0).rounded())
                    }
                }
            }
            return Int64((date.timeIntervalSince1970 * 1000.0).rounded())
        }
        return epochDay * 86_400_000 + Int64(minute) * 60_000
    }

    public func toDate(timeZone: TimeZone = .current) -> Date {
        Date(timeIntervalSince1970: Double(startOfDayMs(timeZone: timeZone)) / 1000.0)
    }

    public var isoString: String {
        String(format: "%04d-%02d-%02d", year, month, day)
    }
}

public func formatMinuteClock(_ minute: Int) -> String {
    let clamped = max(0, min(1440, minute))
    if clamped == 1440 { return "24:00" }
    return String(format: "%02d:%02d", clamped / 60, clamped % 60)
}

public func formatEpochClock(_ epochMs: Int64, timeZone: TimeZone) -> String {
    let min = CivilDate.localMinute(epochMs: epochMs, timeZone: timeZone)
    return formatMinuteClock(min)
}

// MARK: - Core Enums (Contract DATA_AND_API_CONTRACT.md)

public enum TaskStatus: String, Codable, CaseIterable, Sendable {
    case pending = "PENDING"
    case inProgress = "IN_PROGRESS"
    case done = "DONE"
}

public enum AnalysisSource: String, Codable, CaseIterable, Sendable {
    case offline = "OFFLINE"
    case ai = "AI"
}

public enum FixedScheduleKind: String, Codable, CaseIterable, Sendable {
    case routine = "ROUTINE"
    case breakBlock = "BREAK"
}

public enum WorkSessionState: String, Codable, CaseIterable, Sendable {
    case pending = "PENDING"
    case running = "RUNNING"
    case overtime = "OVERTIME"
    case extended = "EXTENDED"
    case paused = "PAUSED"
    case done = "DONE"
    case cancelled = "CANCELLED"

    public var isActiveFocus: Bool {
        self == .running || self == .overtime || self == .extended || self == .paused
    }
}

public enum SubscriptionTier: String, Codable, CaseIterable, Sendable {
    case free = "FREE"
    case pro = "PRO"
    case byok = "BYOK"
}

public enum UserKind: String, Codable, CaseIterable, Sendable {
    case student = "STUDENT"
    case worker = "WORKER"
    case general = "GENERAL"

    public var label: String {
        switch self {
        case .student: return "Mahasiswa"
        case .worker: return "Pekerja"
        case .general: return "Umum"
        }
    }

    public var defaultCategories: [String] {
        switch self {
        case .student: return ["Kuliah", "Tugas", "Organisasi", "Olahraga", "Pribadi"]
        case .worker: return ["Kerja", "Meeting", "Proyek", "Olahraga", "Pribadi", "Keluarga"]
        case .general: return ["Pribadi", "Kerja", "Belajar", "Olahraga", "Keluarga"]
        }
    }
}

public enum TazerThemeMode: String, Codable, CaseIterable, Sendable {
    case light = "LIGHT"
    case dark = "DARK"
    case system = "SYSTEM"

    public var label: String {
        switch self {
        case .light: return "Light"
        case .dark: return "Dark"
        case .system: return "System"
        }
    }
}

public enum TazerAccent: String, Codable, CaseIterable, Sendable {
    case blue = "BLUE"
    case orange = "ORANGE"
    case red = "RED"
    case green = "GREEN"
    case purple = "PURPLE"
    case teal = "TEAL"

    public var label: String {
        switch self {
        case .blue: return "Biru"
        case .orange: return "Oranye"
        case .red: return "Merah"
        case .green: return "Hijau"
        case .purple: return "Ungu"
        case .teal: return "Teal"
        }
    }

    public var lightHex: UInt32 {
        switch self {
        case .blue: return 0x2254E6
        case .orange: return 0xA8420A
        case .red: return 0xC0262D
        case .green: return 0x11713A
        case .purple: return 0x6D3FD9
        case .teal: return 0x0A6E6B
        }
    }

    public var darkTextHex: UInt32 {
        switch self {
        case .blue: return 0x4F94FF
        case .orange: return 0xFF9F5A
        case .red: return 0xFF7B80
        case .green: return 0x4CD685
        case .purple: return 0xB79BFF
        case .teal: return 0x3DD1C4
        }
    }

    public var darkFillHex: UInt32 {
        switch self {
        case .blue: return 0x2D66EB
        case .orange: return 0xC2410C
        case .red: return 0xC62828
        case .green: return 0x15803D
        case .purple: return 0x7448E0
        case .teal: return 0x0F766E
        }
    }
}

public enum FocusPresetMode: String, Codable, CaseIterable, Sendable {
    case deepWork = "DEEP_WORK"
    case pomodoro = "POMODORO"
    case custom = "CUSTOM"

    public var label: String {
        switch self {
        case .deepWork: return "Deep Work (50/10)"
        case .pomodoro: return "Pomodoro (25/5)"
        case .custom: return "Kustom"
        }
    }
}

public struct FocusPreset: Codable, Equatable, Sendable {
    public static let workRange = 15...120
    public static let breakRange = 1...30
    public static let `default` = FocusPreset()

    public var mode: FocusPresetMode
    public var customWorkMinutes: Int
    public var customBreakMinutes: Int

    public init(mode: FocusPresetMode = .deepWork, customWorkMinutes: Int = 50, customBreakMinutes: Int = 10) {
        self.mode = mode
        self.customWorkMinutes = min(max(customWorkMinutes, Self.workRange.lowerBound), Self.workRange.upperBound)
        self.customBreakMinutes = min(max(customBreakMinutes, Self.breakRange.lowerBound), Self.breakRange.upperBound)
    }

    public var workMinutes: Int {
        switch mode {
        case .deepWork: return 50
        case .pomodoro: return 25
        case .custom: return customWorkMinutes
        }
    }

    public var breakMinutes: Int {
        switch mode {
        case .deepWork: return 10
        case .pomodoro: return 5
        case .custom: return customBreakMinutes
        }
    }

    public var minimumMinutes: Int { min(25, workMinutes) }
    public var breakMs: Int64 { Int64(breakMinutes) * 60_000 }
}

// MARK: - Core Data Entities (100% Contract Parity with Room v6)

public struct UserProfile: Codable, Equatable, Sendable {
    public var ownerUid: String
    public var zoneId: String
    public var activeStartMinute: Int
    public var activeEndMinute: Int
    public var busyUntilAt: Int64?

    public init(
        ownerUid: String = "tazer-local-guest",
        zoneId: String = TimeZone.current.identifier,
        activeStartMinute: Int = 7 * 60,
        activeEndMinute: Int = 22 * 60,
        busyUntilAt: Int64? = nil
    ) {
        self.ownerUid = ownerUid
        self.zoneId = zoneId
        self.activeStartMinute = activeStartMinute
        self.activeEndMinute = activeEndMinute
        self.busyUntilAt = busyUntilAt
    }

    public var timeZone: TimeZone {
        TimeZone(identifier: zoneId) ?? .current
    }
}

public struct TaskItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var ownerUid: String
    public var title: String
    public var course: String // Displayed as "Kategori"
    public var description: String
    public var deadlineAt: Int64
    public var difficultyScore: Int
    public var initialEstimatedMinutes: Int
    public var remainingMinutes: Int
    public var analysisSource: AnalysisSource
    public var status: TaskStatus
    public var createdAt: Int64
    public var completedAt: Int64?
    public var analyzerBaselineMinutes: Int?

    public init(
        id: String = UUID().uuidString.lowercased(),
        ownerUid: String = "tazer-local-guest",
        title: String,
        course: String,
        description: String = "",
        deadlineAt: Int64,
        difficultyScore: Int = 2,
        initialEstimatedMinutes: Int = 60,
        remainingMinutes: Int? = nil,
        analysisSource: AnalysisSource = .offline,
        status: TaskStatus = .pending,
        createdAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000),
        completedAt: Int64? = nil,
        analyzerBaselineMinutes: Int? = nil
    ) {
        self.id = id
        self.ownerUid = ownerUid
        self.title = title
        self.course = course
        self.description = description
        self.deadlineAt = deadlineAt
        self.difficultyScore = difficultyScore
        self.initialEstimatedMinutes = initialEstimatedMinutes
        self.remainingMinutes = remainingMinutes ?? initialEstimatedMinutes
        self.analysisSource = analysisSource
        self.status = status
        self.createdAt = createdAt
        self.completedAt = completedAt
        self.analyzerBaselineMinutes = analyzerBaselineMinutes
    }

    public func isOverdue(now: Int64) -> Bool {
        status != .done && now >= deadlineAt
    }
}

public struct SubtaskItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var ownerUid: String
    public var taskId: String
    public var title: String
    public var completed: Bool
    public var position: Int

    public init(
        id: String = UUID().uuidString.lowercased(),
        ownerUid: String = "tazer-local-guest",
        taskId: String,
        title: String,
        completed: Bool = false,
        position: Int = 0
    ) {
        self.id = id
        self.ownerUid = ownerUid
        self.taskId = taskId
        self.title = title
        self.completed = completed
        self.position = position
    }
}

public struct FixedScheduleItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var ownerUid: String
    public var label: String
    public var kind: FixedScheduleKind
    public var dayOfWeek: Int // ISO 1...7 (Monday...Sunday)
    public var startMinute: Int
    public var endMinute: Int

    public init(
        id: String = UUID().uuidString.lowercased(),
        ownerUid: String = "tazer-local-guest",
        label: String,
        kind: FixedScheduleKind = .routine,
        dayOfWeek: Int,
        startMinute: Int,
        endMinute: Int
    ) {
        self.id = id
        self.ownerUid = ownerUid
        self.label = label
        self.kind = kind
        self.dayOfWeek = dayOfWeek
        self.startMinute = startMinute
        self.endMinute = endMinute
    }

    public var asRule: ScheduleRule {
        ScheduleRule(id: id, label: label, dayOfWeek: dayOfWeek, startMinute: startMinute, endMinute: endMinute)
    }
}

public struct CalendarEventItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var ownerUid: String
    public var title: String
    public var startEpochDay: Int64
    public var endEpochDay: Int64
    public var startMinute: Int?
    public var description: String
    public var endMinute: Int?
    public var colorIndex: Int?

    public init(
        id: String = UUID().uuidString.lowercased(),
        ownerUid: String = "tazer-local-guest",
        title: String,
        startEpochDay: Int64,
        endEpochDay: Int64,
        startMinute: Int? = nil,
        description: String = "",
        endMinute: Int? = nil,
        colorIndex: Int? = nil
    ) {
        self.id = id
        self.ownerUid = ownerUid
        self.title = title
        self.startEpochDay = startEpochDay
        self.endEpochDay = endEpochDay
        self.startMinute = startMinute
        self.description = description
        self.endMinute = endMinute
        self.colorIndex = colorIndex
    }

    public var asSpec: EventSpec {
        EventSpec(
            id: id,
            title: title,
            startEpochDay: startEpochDay,
            endEpochDay: endEpochDay,
            startMinute: startMinute,
            endMinute: endMinute
        )
    }
}

public struct RoutineItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var ownerUid: String
    public var title: String
    public var category: String
    public var durationMinutes: Int
    public var daysMask: Int
    public var dayPart: DayPart
    public var fixedStartMinute: Int?
    public var priority: Int // 1 Low, 2 Medium, 3 High
    public var active: Bool
    public var createdAt: Int64

    public init(
        id: String = UUID().uuidString.lowercased(),
        ownerUid: String = "tazer-local-guest",
        title: String,
        category: String = "Pribadi",
        durationMinutes: Int = 30,
        daysMask: Int = RoutineSpec.everyDay,
        dayPart: DayPart = .morning,
        fixedStartMinute: Int? = nil,
        priority: Int = RoutineSpec.priorityMedium,
        active: Bool = true,
        createdAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000)
    ) {
        self.id = id
        self.ownerUid = ownerUid
        self.title = title
        self.category = category
        self.durationMinutes = durationMinutes
        self.daysMask = daysMask
        self.dayPart = dayPart
        self.fixedStartMinute = fixedStartMinute
        self.priority = priority
        self.active = active
        self.createdAt = createdAt
    }

    public var asSpec: RoutineSpec {
        RoutineSpec(
            id: id,
            title: title,
            category: category,
            durationMinutes: durationMinutes,
            daysMask: daysMask,
            part: dayPart,
            fixedStartMinute: fixedStartMinute,
            priority: priority,
            active: active
        )
    }
}

public struct WorkSessionItem: Identifiable, Codable, Equatable, Sendable {
    public var id: String
    public var taskId: String
    public var ownerUid: String
    public var state: WorkSessionState
    public var plannedStartAt: Int64
    public var plannedEndAt: Int64
    public var plannedMinutes: Int
    public var startedAt: Int64?
    public var endedAt: Int64?
    public var actualWorkMs: Int64?
    public var revision: Int64
    public var pausedRemainingMs: Int64?
    public var pausedFromState: WorkSessionState?
    public var workBeforeSegmentMs: Int64?
    public var continuousWorkBeforeSegmentMs: Int64?
    public var lastObservedAt: Int64?
    public var segmentDeadlineAt: Int64?

    public init(
        id: String = UUID().uuidString.lowercased(),
        taskId: String,
        ownerUid: String = "tazer-local-guest",
        state: WorkSessionState = .pending,
        plannedStartAt: Int64,
        plannedEndAt: Int64,
        plannedMinutes: Int,
        startedAt: Int64? = nil,
        endedAt: Int64? = nil,
        actualWorkMs: Int64? = nil,
        revision: Int64 = 0,
        pausedRemainingMs: Int64? = nil,
        pausedFromState: WorkSessionState? = nil,
        workBeforeSegmentMs: Int64? = nil,
        continuousWorkBeforeSegmentMs: Int64? = nil,
        lastObservedAt: Int64? = nil,
        segmentDeadlineAt: Int64? = nil
    ) {
        self.id = id
        self.taskId = taskId
        self.ownerUid = ownerUid
        self.state = state
        self.plannedStartAt = plannedStartAt
        self.plannedEndAt = plannedEndAt
        self.plannedMinutes = plannedMinutes
        self.startedAt = startedAt
        self.endedAt = endedAt
        self.actualWorkMs = actualWorkMs
        self.revision = revision
        self.pausedRemainingMs = pausedRemainingMs
        self.pausedFromState = pausedFromState
        self.workBeforeSegmentMs = workBeforeSegmentMs
        self.continuousWorkBeforeSegmentMs = continuousWorkBeforeSegmentMs
        self.lastObservedAt = lastObservedAt
        self.segmentDeadlineAt = segmentDeadlineAt
    }
}

public struct WorkspaceData: Codable, Equatable, Sendable {
    public var profile: UserProfile
    public var tasks: [TaskItem]
    public var subtasks: [SubtaskItem]
    public var fixedSchedules: [FixedScheduleItem]
    public var events: [CalendarEventItem]
    public var routines: [RoutineItem]
    public var sessions: [WorkSessionItem]
    public var courseColors: [String: Int]
    public var bufferMinutes: Int
    public var userKind: UserKind?
    public var customCategories: [String]
    public var dayAdjustments: [Int64: DayAdjustments]
    public var focusPreset: FocusPreset
    public var reminderSettings: ReminderSettings
    public var dismissedReminders: Set<String>
    public var syncCursor: Int64
    /// Preset Hari (v2.1.0): mode of dates without their own choice; nil is the balanced default.
    public var defaultDayMode: DayMode?
    /// Saran Kalibrasi (v2.1.0): multiplier on remaining estimates; nil or 1.0 is off.
    public var calibrationFactor: Double?
    /// Refleksi Mingguan: routines marked done per local date (epoch day).
    public var routineDoneLog: [Int64: Int]?

    public init(
        ownerUid: String = "tazer-local-guest",
        zoneId: String = TimeZone.current.identifier
    ) {
        self.profile = UserProfile(ownerUid: ownerUid, zoneId: zoneId)
        self.tasks = []
        self.subtasks = []
        self.fixedSchedules = []
        self.events = []
        self.routines = []
        self.sessions = []
        self.courseColors = [:]
        self.bufferMinutes = DailyPlanner.defaultBufferMinutes
        self.userKind = nil
        self.customCategories = []
        self.dayAdjustments = [:]
        self.focusPreset = .default
        self.reminderSettings = ReminderSettings()
        self.dismissedReminders = []
        self.syncCursor = 0
        self.defaultDayMode = nil
        self.calibrationFactor = nil
        self.routineDoneLog = nil
    }

    public func adjustments(for epochDay: Int64) -> DayAdjustments {
        dayAdjustments[epochDay] ?? DayAdjustments()
    }

    public func dayMode(for epochDay: Int64) -> DayMode {
        DayModes.effective(own: adjustments(for: epochDay).mode, defaultMode: defaultDayMode)
    }

    /// The mode of `epochDay` resolved against the user's own hours and transition buffer.
    public func dayModeParams(for epochDay: Int64) -> DayModeParams {
        DayModes.resolve(
            dayMode(for: epochDay),
            userStart: profile.activeStartMinute,
            userEnd: profile.activeEndMinute,
            userBuffer: bufferMinutes
        )
    }

    public func effectiveBuffer(for epochDay: Int64) -> Int {
        dayModeParams(for: epochDay).bufferMinutes
    }
}
