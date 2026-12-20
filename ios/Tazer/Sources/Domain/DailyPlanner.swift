import Foundation

public enum PlannerLayer: Int, CaseIterable, Codable, Sendable {
    case fixed = 0
    case event = 1
    case routine = 2
    case task = 3
    case urgent = 4

    public var label: String {
        switch self {
        case .fixed: return "Jadwal Tetap"
        case .event: return "Acara"
        case .routine: return "Rutinitas"
        case .task: return "Tugas"
        case .urgent: return "Urusan mendadak"
        }
    }
}

public enum DayPart: String, CaseIterable, Codable, Sendable {
    case morning = "MORNING"
    case afternoon = "AFTERNOON"
    case evening = "EVENING"
    case night = "NIGHT"

    public var label: String {
        switch self {
        case .morning: return "Pagi"
        case .afternoon: return "Siang"
        case .evening: return "Sore"
        case .night: return "Malam"
        }
    }

    public var startMinute: Int {
        switch self {
        case .morning: return 5 * 60
        case .afternoon: return 11 * 60
        case .evening: return 15 * 60
        case .night: return 18 * 60 + 30
        }
    }

    public var endMinute: Int {
        switch self {
        case .morning: return 11 * 60
        case .afternoon: return 15 * 60
        case .evening: return 18 * 60 + 30
        case .night: return 23 * 60
        }
    }

    public var order: Int {
        switch self {
        case .morning: return 0
        case .afternoon: return 1
        case .evening: return 2
        case .night: return 3
        }
    }

    public static func fromName(_ value: String?) -> DayPart {
        guard let value, let found = DayPart(rawValue: value) else { return .morning }
        return found
    }
}

public struct MinuteBlock: Codable, Equatable, Hashable, Sendable {
    public let start: Int
    public let end: Int

    public init(start: Int, end: Int) {
        self.start = start
        self.end = end
    }

    public var minutes: Int { end - start }

    public func overlaps(_ other: MinuteBlock) -> Bool {
        start < other.end && other.start < end
    }
}

public struct RoutineSpec: Equatable, Hashable, Sendable {
    public static let priorityLow = 1
    public static let priorityMedium = 2
    public static let priorityHigh = 3
    public static let everyDay = 0b111_1111
    public static let durationRange = 5...720

    public let id: String
    public let title: String
    public let category: String
    public let durationMinutes: Int
    public let daysMask: Int
    public let part: DayPart
    public let fixedStartMinute: Int?
    public let priority: Int
    public let active: Bool

    public init(
        id: String,
        title: String,
        category: String,
        durationMinutes: Int,
        daysMask: Int,
        part: DayPart,
        fixedStartMinute: Int?,
        priority: Int,
        active: Bool
    ) {
        self.id = id
        self.title = title
        self.category = category
        self.durationMinutes = durationMinutes
        self.daysMask = daysMask
        self.part = part
        self.fixedStartMinute = fixedStartMinute
        self.priority = priority
        self.active = active
    }

    public func runsOn(dayOfWeek: Int) -> Bool {
        (daysMask & (1 << (dayOfWeek - 1))) != 0
    }

    public var critical: Bool { priority >= Self.priorityHigh }
}

public struct EventSpec: Equatable, Sendable {
    public let id: String
    public let title: String
    public let startEpochDay: Int64
    public let endEpochDay: Int64
    public let startMinute: Int?
    public let endMinute: Int?

    public init(
        id: String,
        title: String,
        startEpochDay: Int64,
        endEpochDay: Int64,
        startMinute: Int?,
        endMinute: Int?
    ) {
        self.id = id
        self.title = title
        self.startEpochDay = startEpochDay
        self.endEpochDay = endEpochDay
        self.startMinute = startMinute
        self.endMinute = endMinute
    }
}

public struct DayAdjustments: Codable, Equatable, Sendable {
    public var urgent: MinuteBlock?
    public var light: Bool
    public var earliestMinute: Int?
    public var skippedRoutines: Set<String>
    public var extraRoutines: Set<String>
    public var routineNotBefore: [String: Int]
    public var taskNotBefore: [String: Int64]
    public var doneRoutines: Set<String>
    public var raisedRoutines: [String: Int]
    public var raisedTasks: [String: Int64]
    public var startedRoutines: Set<String>
    /// Preset Hari (v2.1.0): this date's own day mode; nil follows the default mode.
    public var mode: DayMode?

    public init(
        urgent: MinuteBlock? = nil,
        light: Bool = false,
        earliestMinute: Int? = nil,
        skippedRoutines: Set<String> = [],
        extraRoutines: Set<String> = [],
        routineNotBefore: [String: Int] = [:],
        taskNotBefore: [String: Int64] = [:],
        doneRoutines: Set<String> = [],
        raisedRoutines: [String: Int] = [:],
        raisedTasks: [String: Int64] = [:],
        startedRoutines: Set<String> = [],
        mode: DayMode? = nil
    ) {
        self.urgent = urgent
        self.light = light
        self.earliestMinute = earliestMinute
        self.skippedRoutines = skippedRoutines
        self.extraRoutines = extraRoutines
        self.routineNotBefore = routineNotBefore
        self.taskNotBefore = taskNotBefore
        self.doneRoutines = doneRoutines
        self.raisedRoutines = raisedRoutines
        self.raisedTasks = raisedTasks
        self.startedRoutines = startedRoutines
        self.mode = mode
    }

    public var isEmpty: Bool { self == DayAdjustments() }
}

public struct PlacedRoutine: Equatable, Sendable {
    public let routine: RoutineSpec
    public let block: MinuteBlock
    public let pinned: Bool
    public let displaced: Bool
    public let raised: Bool

    public init(routine: RoutineSpec, block: MinuteBlock, pinned: Bool, displaced: Bool, raised: Bool = false) {
        self.routine = routine
        self.block = block
        self.pinned = pinned
        self.displaced = displaced
        self.raised = raised
    }
}

public struct RoutineDay: Equatable, Sendable {
    public let placed: [PlacedRoutine]
    public let unplaced: [RoutineSpec]
    public let deferred: [RoutineSpec]

    public init(placed: [PlacedRoutine], unplaced: [RoutineSpec], deferred: [RoutineSpec]) {
        self.placed = placed
        self.unplaced = unplaced
        self.deferred = deferred
    }
}

public struct DayLayers: Equatable, Sendable {
    public let day: CivilDate
    public let fixed: [(ScheduleRule, MinuteBlock)]
    public let events: [(EventSpec, MinuteBlock)]
    public let allDayEvents: [EventSpec]
    public let urgent: MinuteBlock?
    public let routines: RoutineDay

    public static func == (lhs: DayLayers, rhs: DayLayers) -> Bool {
        lhs.day == rhs.day &&
            lhs.fixed.count == rhs.fixed.count &&
            zip(lhs.fixed, rhs.fixed).allSatisfy { $0.0 == $1.0 && $0.1 == $1.1 } &&
            lhs.events.count == rhs.events.count &&
            zip(lhs.events, rhs.events).allSatisfy { $0.0 == $1.0 && $0.1 == $1.1 } &&
            lhs.allDayEvents == rhs.allDayEvents &&
            lhs.urgent == rhs.urgent &&
            lhs.routines == rhs.routines
    }
}

/// 4-Layer Auto-Planner (docs/SCHEDULER_SPEC.md#auto-planner-4-lapisan-v200).
public enum DailyPlanner {
    public static let defaultBufferMinutes = 10
    public static let bufferPresets = [0, 5, 10, 15, 20, 30, 45, 60]
    public static let bufferRange = 0...180
    private static let dayEnd = 1440
    private static let defaultEventMinutes = 60
    private static let horizonDays: Int64 = 8

    public static func fixedBlocks(rules: [ScheduleRule], dayOfWeek: Int) -> [(ScheduleRule, MinuteBlock)] {
        rules
            .filter { $0.dayOfWeek == dayOfWeek && $0.startMinute >= 0 && $0.startMinute < $0.endMinute && $0.endMinute <= dayEnd }
            .map { ($0, MinuteBlock(start: $0.startMinute, end: $0.endMinute)) }
            .sorted { lhs, rhs in
                if lhs.1.start != rhs.1.start { return lhs.1.start < rhs.1.start }
                if lhs.1.end != rhs.1.end { return lhs.1.end < rhs.1.end }
                return lhs.0.id < rhs.0.id
            }
    }

    public static func eventBlock(_ event: EventSpec, day: CivilDate) -> MinuteBlock? {
        let epoch = day.epochDay
        guard let start = event.startMinute else { return nil }
        guard epoch >= event.startEpochDay && epoch <= event.endEpochDay else { return nil }
        let from = epoch == event.startEpochDay ? min(max(start, 0), dayEnd) : 0
        let rawUntil: Int
        if epoch != event.endEpochDay {
            rawUntil = dayEnd
        } else if let endMin = event.endMinute, (event.endEpochDay != event.startEpochDay || endMin > start) {
            rawUntil = endMin
        } else if event.endEpochDay == event.startEpochDay {
            rawUntil = min(start + defaultEventMinutes, dayEnd)
        } else {
            return nil
        }
        let until = min(max(rawUntil, 0), dayEnd)
        return from < until ? MinuteBlock(start: from, end: until) : nil
    }

    public static func placeRoutines(
        dayOfWeek: Int,
        hard: [MinuteBlock],
        routines: [RoutineSpec],
        bufferMinutes: Int,
        adjustments: DayAdjustments = DayAdjustments(),
        deferLow: Bool = false
    ) -> RoutineDay {
        let buffer = min(max(bufferMinutes, bufferRange.lowerBound), bufferRange.upperBound)
        let today = routines.filter {
            $0.active &&
                ($0.runsOn(dayOfWeek: dayOfWeek) || adjustments.extraRoutines.contains($0.id)) &&
                !adjustments.skippedRoutines.contains($0.id)
        }
        let deferred: [RoutineSpec]
        if adjustments.light {
            deferred = today.filter { !$0.critical && !adjustments.doneRoutines.contains($0.id) }
        } else if deferLow {
            deferred = today.filter {
                $0.priority <= RoutineSpec.priorityLow && $0.fixedStartMinute == nil &&
                    !adjustments.doneRoutines.contains($0.id) && !adjustments.startedRoutines.contains($0.id)
            }
        } else {
            deferred = []
        }
        let deferredIds = Set(deferred.map(\.id))
        let ordered = today
            .filter { !deferredIds.contains($0.id) }
            .sorted { a, b in
                let aPinned = a.fixedStartMinute != nil
                let bPinned = b.fixedStartMinute != nil
                if aPinned != bPinned { return aPinned }

                let aRaised = adjustments.raisedRoutines[a.id] != nil
                let bRaised = adjustments.raisedRoutines[b.id] != nil
                if aRaised != bRaised { return aRaised }

                if a.priority != b.priority { return a.priority > b.priority }
                if a.part.order != b.part.order { return a.part.order < b.part.order }
                if (a.fixedStartMinute ?? 0) != (b.fixedStartMinute ?? 0) {
                    return (a.fixedStartMinute ?? 0) < (b.fixedStartMinute ?? 0)
                }
                if a.title != b.title { return a.title < b.title }
                return a.id < b.id
            }

        var occupied = hard.filter { $0.start < $0.end }
        var placed: [PlacedRoutine] = []
        var unplaced: [RoutineSpec] = []

        for routine in ordered {
            let duration = min(max(routine.durationMinutes, RoutineSpec.durationRange.lowerBound), RoutineSpec.durationRange.upperBound)
            let shifted = adjustments.routineNotBefore[routine.id] ?? 0
            let pinned = routine.fixedStartMinute

            var raisedBlock: MinuteBlock? = nil
            if pinned == nil, let raisedStart = adjustments.raisedRoutines[routine.id] {
                let s = min(max(raisedStart, 0), dayEnd)
                if s + duration <= dayEnd {
                    raisedBlock = MinuteBlock(start: s, end: s + duration)
                }
            }

            let chosen: MinuteBlock?
            if let raisedBlock {
                chosen = raisedBlock
            } else if let pinned {
                let desired = max(pinned, shifted)
                let exact = MinuteBlock(start: desired, end: desired + duration)
                if exact.end <= dayEnd && fits(exact, occupied: occupied, buffer: buffer) {
                    chosen = exact
                } else {
                    chosen = fitBlock(from: desired, until: dayEnd, duration: duration, occupied: occupied, buffer: buffer)
                }
            } else {
                let done = adjustments.doneRoutines.contains(routine.id)
                let notBefore = max(shifted, done ? 0 : (adjustments.earliestMinute ?? 0))
                chosen = fitBlock(
                    from: max(routine.part.startMinute, notBefore),
                    until: routine.part.endMinute,
                    duration: duration,
                    occupied: occupied,
                    buffer: buffer
                ) ?? fitBlock(
                    from: max(DayPart.morning.startMinute, notBefore),
                    until: DayPart.night.endMinute,
                    duration: duration,
                    occupied: occupied,
                    buffer: buffer
                )
            }

            if let block = chosen {
                occupied.append(block)
                placed.append(PlacedRoutine(
                    routine: routine,
                    block: block,
                    pinned: pinned != nil,
                    displaced: pinned != nil && block.start != pinned,
                    raised: raisedBlock != nil
                ))
            } else {
                unplaced.append(routine)
            }
        }

        let sortedPlaced = placed.sorted { a, b in
            if a.block.start != b.block.start { return a.block.start < b.block.start }
            return a.routine.id < b.routine.id
        }
        return RoutineDay(placed: sortedPlaced, unplaced: unplaced, deferred: deferred)
    }

    public static func dayLayers(
        day: CivilDate,
        rules: [ScheduleRule],
        events: [EventSpec],
        routines: [RoutineSpec],
        bufferMinutes: Int,
        adjustments: DayAdjustments = DayAdjustments(),
        deferLow: Bool = false
    ) -> DayLayers {
        let fixed = fixedBlocks(rules: rules, dayOfWeek: day.isoDayOfWeek)
        let timed = events
            .compactMap { event -> (EventSpec, MinuteBlock)? in
                guard let block = eventBlock(event, day: day) else { return nil }
                return (event, block)
            }
            .sorted { a, b in
                if a.1.start != b.1.start { return a.1.start < b.1.start }
                return a.0.id < b.0.id
            }
        let allDay = events
            .filter { $0.startMinute == nil && day.epochDay >= $0.startEpochDay && day.epochDay <= $0.endEpochDay }
            .sorted { $0.id < $1.id }
        var hard = fixed.map(\.1) + timed.map(\.1)
        if let urgent = adjustments.urgent { hard.append(urgent) }
        let routineDay = placeRoutines(
            dayOfWeek: day.isoDayOfWeek,
            hard: hard,
            routines: routines,
            bufferMinutes: bufferMinutes,
            adjustments: adjustments,
            deferLow: deferLow
        )
        return DayLayers(day: day, fixed: fixed, events: timed, allDayEvents: allDay, urgent: adjustments.urgent, routines: routineDay)
    }

    public static func reservedBlocks(
        now: Int64,
        timeZone: TimeZone,
        rules: [ScheduleRule],
        events: [EventSpec],
        routines: [RoutineSpec],
        bufferMinutes: Int,
        adjustments: [Int64: DayAdjustments],
        deferLow: Bool = false
    ) -> [TimeBlock] {
        let first = CivilDate.from(epochMs: now, timeZone: timeZone)
        return (-1...horizonDays).flatMap { offset -> [TimeBlock] in
            let day = first.addingDays(offset)
            let layers = dayLayers(
                day: day,
                rules: rules,
                events: events,
                routines: routines,
                bufferMinutes: bufferMinutes,
                adjustments: adjustments[day.epochDay] ?? DayAdjustments(),
                deferLow: deferLow
            )
            var blocks = layers.events.map(\.1) + layers.routines.placed.map(\.block)
            if let urgent = layers.urgent { blocks.append(urgent) }
            return blocks.compactMap { Scheduler.localBlock(day: day, timeZone: timeZone, start: $0.start, end: $0.end) }
        }
    }

    public static func taskNotBefore(
        tasks: [SchedulingTask],
        today: CivilDate,
        timeZone: TimeZone,
        adjustments: DayAdjustments
    ) -> [String: Int64] {
        let tomorrow = today.addingDays(1).startOfDayMs(timeZone: timeZone)
        let afterTomorrow = today.addingDays(2).startOfDayMs(timeZone: timeZone)
        var lightMap: [String: Int64] = [:]
        if adjustments.light {
            for t in tasks where t.deadlineAt > afterTomorrow {
                lightMap[t.id] = tomorrow
            }
        }
        var merged: [String: Int64] = [:]
        let allIds = Set(lightMap.keys).union(adjustments.taskNotBefore.keys)
        for id in allIds {
            merged[id] = max(lightMap[id] ?? Int64.min, adjustments.taskNotBefore[id] ?? Int64.min)
        }
        return merged
    }

    public static func planTasks(
        tasks: [SchedulingTask],
        rules: [ScheduleRule],
        timeZone: TimeZone,
        activeStartMinute: Int,
        activeEndMinute: Int,
        now: Int64,
        busyUntilAt: Int64? = nil,
        reserved: [TimeBlock] = [],
        preset: FocusPreset = .default,
        layerBlocks: [TimeBlock] = [],
        bufferMinutes: Int = 0,
        notBefore: [String: Int64] = [:]
    ) -> SchedulePlan {
        let clampedBuffer = min(max(bufferMinutes, bufferRange.lowerBound), bufferRange.upperBound)
        let bufferMs = Int64(clampedBuffer) * Scheduler.minuteMs
        let first = CivilDate.from(epochMs: now, timeZone: timeZone)
        let fixed: [TimeBlock] = bufferMs == 0 ? [] : (-1...horizonDays).flatMap { offset in
            Scheduler.fixedBlocksForDay(rules: rules, day: first.addingDays(offset), timeZone: timeZone).map(\.1)
        }
        let padded = (fixed + layerBlocks).map { TimeBlock(startAt: $0.startAt - bufferMs, endAt: $0.endAt + bufferMs) }

        // Group tasks by effective notBefore (> now), nil first
        var freeTasks: [SchedulingTask] = []
        var gated: [Int64: [SchedulingTask]] = [:]
        for task in tasks {
            if let nb = notBefore[task.id], nb > now {
                gated[nb, default: []].append(task)
            } else {
                freeTasks.append(task)
            }
        }

        var orderedGroups: [(Int64?, [SchedulingTask])] = []
        if !freeTasks.isEmpty { orderedGroups.append((nil, freeTasks)) }
        for key in gated.keys.sorted() {
            orderedGroups.append((key, gated[key] ?? []))
        }

        var sessions: [PlannedWork] = []
        var risks: [DeadlineRisk] = []
        for (start, group) in orderedGroups {
            let taken = sessions.map { TimeBlock(startAt: $0.startAt, endAt: $0.endAt + preset.breakMs) }
            let effectiveBusy: Int64? = [busyUntilAt, start].compactMap { $0 }.max()
            let plan = Scheduler.plan(
                tasks: group,
                rules: rules,
                timeZone: timeZone,
                activeStartMinute: activeStartMinute,
                activeEndMinute: activeEndMinute,
                now: now,
                busyUntilAt: effectiveBusy,
                reserved: reserved + padded + taken,
                preset: preset
            )
            sessions.append(contentsOf: plan.sessions)
            risks.append(contentsOf: plan.risks)
        }
        sessions.sort { a, b in
            if a.startAt != b.startAt { return a.startAt < b.startAt }
            return a.taskId < b.taskId
        }
        return SchedulePlan(sessions: sessions, risks: risks)
    }

    private static func fits(_ block: MinuteBlock, occupied: [MinuteBlock], buffer: Int) -> Bool {
        !occupied.contains { MinuteBlock(start: $0.start - buffer, end: $0.end + buffer).overlaps(block) }
    }

    public static func firstFit(from: Int, until: Int, duration: Int, occupied: [MinuteBlock], buffer: Int) -> Int? {
        var cursor = from
        for block in occupied.sorted(by: { $0.start < $1.start }) {
            let start = block.start - buffer
            let end = block.end + buffer
            if cursor + duration <= start { break }
            if cursor < end { cursor = end }
        }
        return (cursor >= 0 && cursor + duration <= min(until, dayEnd)) ? cursor : nil
    }

    private static func fitBlock(from: Int, until: Int, duration: Int, occupied: [MinuteBlock], buffer: Int) -> MinuteBlock? {
        guard let start = firstFit(from: from, until: until, duration: duration, occupied: occupied, buffer: buffer) else {
            return nil
        }
        return MinuteBlock(start: start, end: start + duration)
    }
}
