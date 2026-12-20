import Foundation

public struct SchedulingTask: Equatable, Sendable {
    public let id: String
    public let deadlineAt: Int64
    public let createdAt: Int64
    public let remainingMinutes: Int
    public let difficultyScore: Int
    public let openSubtasks: Int

    public init(
        id: String,
        deadlineAt: Int64,
        createdAt: Int64,
        remainingMinutes: Int,
        difficultyScore: Int,
        openSubtasks: Int = 0
    ) {
        self.id = id
        self.deadlineAt = deadlineAt
        self.createdAt = createdAt
        self.remainingMinutes = remainingMinutes
        self.difficultyScore = difficultyScore
        self.openSubtasks = openSubtasks
    }
}

public struct ScheduleRule: Equatable, Sendable {
    public let id: String
    public let label: String
    public let dayOfWeek: Int // ISO 1...7
    public let startMinute: Int
    public let endMinute: Int

    public init(id: String, label: String, dayOfWeek: Int, startMinute: Int, endMinute: Int) {
        self.id = id
        self.label = label
        self.dayOfWeek = dayOfWeek
        self.startMinute = startMinute
        self.endMinute = endMinute
    }
}

public struct TimeBlock: Equatable, Sendable {
    public let startAt: Int64
    public let endAt: Int64

    public init(startAt: Int64, endAt: Int64) {
        self.startAt = startAt
        self.endAt = endAt
    }
}

public struct PlannedWork: Equatable, Sendable {
    public let taskId: String
    public let startAt: Int64
    public let endAt: Int64
    public let minutes: Int

    public init(taskId: String, startAt: Int64, endAt: Int64, minutes: Int) {
        self.taskId = taskId
        self.startAt = startAt
        self.endAt = endAt
        self.minutes = minutes
    }
}

public struct DeadlineRisk: Equatable, Sendable {
    public let taskId: String
    public let missingMinutes: Int

    public init(taskId: String, missingMinutes: Int) {
        self.taskId = taskId
        self.missingMinutes = missingMinutes
    }
}

public struct SchedulePlan: Equatable, Sendable {
    public let sessions: [PlannedWork]
    public let risks: [DeadlineRisk]

    public init(sessions: [PlannedWork], risks: [DeadlineRisk]) {
        self.sessions = sessions
        self.risks = risks
    }
}

/// Pure deterministic Priority Ranking Engine & Weighted Time Allocation (docs/SCHEDULER_SPEC.md).
public enum Scheduler {
    public static let minuteMs: Int64 = 60_000
    private static let horizonDays: Int64 = 7

    public static func priorityScore(_ task: SchedulingTask, now: Int64) -> Int {
        let urgencyPoints: Int
        if now >= task.deadlineAt {
            urgencyPoints = 750
        } else {
            let (untilDeadline, overflow) = task.deadlineAt.subtractingReportingOverflow(now)
            if overflow || untilDeadline < 0 {
                urgencyPoints = 0
            } else {
                let window = max(untilDeadline, minuteMs)
                let workMs = min(max(Int64(task.remainingMinutes) * minuteMs, 0), window)
                // Use Double or Int128-safe calculation: 750 * workMs could exceed Int64 only if workMs > 1.2e16 (~380k years)
                let numerator = Double(workMs) * 750.0 + Double(window) / 2.0
                urgencyPoints = Int(floor(numerator / Double(window)))
            }
        }
        return urgencyPoints + 50 * task.difficultyScore
    }

    public static func rank(_ tasks: [SchedulingTask], now: Int64) -> [SchedulingTask] {
        rankedWork(tasks, now: now).map { $0.task }
    }

    public static func plan(
        tasks: [SchedulingTask],
        rules: [ScheduleRule],
        timeZone: TimeZone,
        activeStartMinute: Int,
        activeEndMinute: Int,
        now: Int64,
        busyUntilAt: Int64? = nil,
        reserved: [TimeBlock] = [],
        preset: FocusPreset = .default
    ) -> SchedulePlan {
        let work = rankedWork(tasks, now: now)
        if work.isEmpty { return SchedulePlan(sessions: [], risks: []) }

        let startAt = max(now, busyUntilAt ?? now)
        let slots = freeSlots(
            rules: rules,
            timeZone: timeZone,
            activeStart: activeStartMinute,
            activeEnd: activeEndMinute,
            startAt: startAt,
            reserved: reserved
        )
        let sessions = allocate(work: work, slots: slots, preset: preset)
        let risks: [DeadlineRisk] = work.compactMap { item in
            let missing = item.task.deadlineAt <= now ? item.task.remainingMinutes : item.remaining
            return missing > 0 ? DeadlineRisk(taskId: item.task.id, missingMinutes: missing) : nil
        }
        return SchedulePlan(sessions: sessions, risks: risks)
    }

    public static func fixedBlocksForDay(
        rules: [ScheduleRule],
        day: CivilDate,
        timeZone: TimeZone
    ) -> [(ScheduleRule, TimeBlock)] {
        let dow = day.isoDayOfWeek
        return rules
            .filter { $0.dayOfWeek == dow }
            .compactMap { rule in
                guard let block = localBlock(day: day, timeZone: timeZone, start: rule.startMinute, end: rule.endMinute) else {
                    return nil
                }
                return (rule, block)
            }
            .sorted { lhs, rhs in
                if lhs.1.startAt != rhs.1.startAt { return lhs.1.startAt < rhs.1.startAt }
                if lhs.1.endAt != rhs.1.endAt { return lhs.1.endAt < rhs.1.endAt }
                return lhs.0.id < rhs.0.id
            }
    }

    public static func localBlock(day: CivilDate, timeZone: TimeZone, start: Int, end: Int) -> TimeBlock? {
        guard start >= 0, start < end, end <= 1440 else { return nil }
        let startAt = day.epochMs(atLocalMinute: start, timeZone: timeZone, preferLaterOffset: false)
        let endAt = day.epochMs(atLocalMinute: end, timeZone: timeZone, preferLaterOffset: true)
        return startAt < endAt ? TimeBlock(startAt: startAt, endAt: endAt) : nil
    }

    private static func freeSlots(
        rules: [ScheduleRule],
        timeZone: TimeZone,
        activeStart: Int,
        activeEnd: Int,
        startAt: Int64,
        reserved: [TimeBlock]
    ) -> [TimeBlock] {
        let firstDay = CivilDate.from(epochMs: startAt, timeZone: timeZone)
        let activeBlocks: [TimeBlock] = (0..<horizonDays).compactMap { offset in
            localBlock(day: firstDay.addingDays(offset), timeZone: timeZone, start: activeStart, end: activeEnd)
        }
        let active = union(activeBlocks)
        let fixed: [TimeBlock] = (-1...horizonDays).flatMap { offset in
            fixedBlocksForDay(rules: rules, day: firstDay.addingDays(offset), timeZone: timeZone).map { $0.1 }
        }
        let blocked = union(fixed + reserved)

        var result: [TimeBlock] = []
        var blockerIndex = 0
        for interval in active {
            var cursor = max(startAt, interval.startAt)
            while cursor < interval.endAt && blockerIndex < blocked.count {
                let blocker = blocked[blockerIndex]
                if blocker.startAt >= interval.endAt { break }
                if blocker.endAt > cursor {
                    appendAlignedSlot(to: &result, startAt: cursor, endAt: blocker.startAt)
                    cursor = blocker.endAt
                }
                if blocker.endAt > interval.endAt { break }
                blockerIndex += 1
            }
            appendAlignedSlot(to: &result, startAt: cursor, endAt: interval.endAt)
        }
        return result
    }

    private static func union(_ blocks: [TimeBlock]) -> [TimeBlock] {
        let sorted = blocks.filter { $0.startAt < $0.endAt }.sorted { $0.startAt < $1.startAt }
        var out: [TimeBlock] = []
        for block in sorted {
            if let last = out.last, block.startAt <= last.endAt {
                out[out.count - 1] = TimeBlock(startAt: last.startAt, endAt: max(last.endAt, block.endAt))
            } else {
                out.append(block)
            }
        }
        return out
    }

    private static func floorDiv(_ a: Int64, _ b: Int64) -> Int64 {
        let q = a / b
        let r = a % b
        return (r != 0 && ((a < 0) != (b < 0))) ? q - 1 : q
    }

    private static func appendAlignedSlot(to list: inout [TimeBlock], startAt: Int64, endAt: Int64) {
        guard startAt < endAt else { return }
        let rem = startAt % minuteMs
        let start = floorDiv(startAt, minuteMs) + (rem == 0 ? 0 : 1)
        let end = floorDiv(endAt, minuteMs)
        if start < end {
            list.append(TimeBlock(startAt: start * minuteMs, endAt: end * minuteMs))
        }
    }

    private final class Work {
        let task: SchedulingTask
        let weight: Int
        let cutoff: Int64
        var remaining: Int
        var quota: Int = 0
        var placed: Int { task.remainingMinutes - remaining }

        init(task: SchedulingTask, weight: Int, cutoff: Int64) {
            self.task = task
            self.weight = weight
            self.cutoff = cutoff
            self.remaining = task.remainingMinutes
        }
    }

    private struct Option {
        let work: Work
        let available: Int
        let minutes: Int
    }

    private static func allocate(work: [Work], slots: [TimeBlock], preset: FocusPreset) -> [PlannedWork] {
        var result: [PlannedWork] = []
        let totalCap = slots.reduce(Int64(0)) { $0 + ($1.endAt - $1.startAt) / minuteMs }
        assignQuotas(work: work, capacity: totalCap)
        var nextFocusAt = Int64.min
        var recalculate = false

        for (index, slot) in slots.enumerated() {
            let remainingSlots = Array(slots[index...])
            var cursor = max(slot.startAt, nextFocusAt)
            while cursor < slot.endAt {
                let options: [Option] = work.compactMap { item in
                    let available = availableMinutes(work: item, startAt: cursor, endAt: slot.endAt)
                    let minutes = chunkMinutes(remaining: item.remaining, available: available, preset: preset)
                    return minutes > 0 ? Option(work: item, available: available, minutes: minutes) : nil
                }
                if options.isEmpty { break }

                if recalculate {
                    redistribute(work: work, slots: remainingSlots, cursor: cursor, preset: preset)
                }
                var preferred = withinQuota(options: options, slots: remainingSlots, cursor: cursor, preset: preset)
                if preferred == nil && !recalculate {
                    redistribute(work: work, slots: remainingSlots, cursor: cursor, preset: preset)
                    preferred = withinQuota(options: options, slots: remainingSlots, cursor: cursor, preset: preset)
                }
                let chosen = preservePriority(options: options, preferred: preferred ?? options[0], slots: remainingSlots)
                let item = chosen.work
                let endAt = cursor + Int64(chosen.minutes) * minuteMs
                result.append(PlannedWork(taskId: item.task.id, startAt: cursor, endAt: endAt, minutes: chosen.minutes))
                recalculate = (preferred == nil)
                item.quota = max(0, item.quota - chosen.minutes)
                item.remaining -= chosen.minutes
                if work.allSatisfy({ $0.remaining == 0 }) {
                    return result
                }
                nextFocusAt = endAt + preset.breakMs
                cursor = nextFocusAt
            }
        }
        return result
    }

    private static func withinQuota(options: [Option], slots: [TimeBlock], cursor: Int64, preset: FocusPreset) -> Option? {
        let affordable: [Option] = options.compactMap { option in
            let item = option.work
            let minutes = chunkMinutes(remaining: item.remaining, available: min(option.available, item.quota), preset: preset)
            return minutes > 0 ? Option(work: item, available: option.available, minutes: minutes) : nil
        }
        guard let rankedFirst = affordable.first else { return nil }
        let nextFocusAt = cursor + Int64(rankedFirst.minutes) * minuteMs + preset.breakMs
        let urgent = affordable.filter { option in
            let item = option.work
            let minimum = Int64(min(preset.minimumMinutes, item.remaining)) * minuteMs
            let next = slots.dropFirst().first { $0.endAt - max($0.startAt, nextFocusAt) >= minimum }
            if let next {
                return item.cutoff < max(next.startAt, nextFocusAt) + minimum
            } else {
                return item.cutoff <= (slots.last?.endAt ?? Int64.min)
            }
        }
        return urgent.min(by: { $0.work.cutoff < $1.work.cutoff }) ?? rankedFirst
    }

    private static func preservePriority(options: [Option], preferred: Option, slots: [TimeBlock]) -> Option {
        let projectedTotal = preferred.work.placed + preferred.minutes
        return options.first { option in
            let higher = option.work
            return higher.weight > preferred.work.weight &&
                higher.placed < projectedTotal &&
                higher.task.remainingMinutes >= projectedTotal &&
                sameDeadlineWindow(higher, preferred.work, slots: slots)
        } ?? preferred
    }

    private static func sameDeadlineWindow(_ first: Work, _ second: Work, slots: [TimeBlock]) -> Bool {
        let earlier = floorDiv(min(first.cutoff, second.cutoff), minuteMs)
        let later = floorDiv(max(first.cutoff, second.cutoff), minuteMs)
        if earlier == later { return true }
        return !slots.contains { ($0.startAt / minuteMs) < later && ($0.endAt / minuteMs) > earlier }
    }

    private static func redistribute(work: [Work], slots: [TimeBlock], cursor: Int64, preset: FocusPreset) {
        for item in work { item.quota = 0 }
        let eligible = work.filter { item in
            slots.contains { slot in
                chunkMinutes(
                    remaining: item.remaining,
                    available: availableMinutes(work: item, startAt: max(cursor, slot.startAt), endAt: slot.endAt),
                    preset: preset
                ) > 0
            }
        }
        let capacity: Int64 = slots.reduce(0) { sum, slot in
            let startAt = max(cursor, slot.startAt)
            let slotCap = eligible.map { item -> Int64 in
                let available = availableMinutes(work: item, startAt: startAt, endAt: slot.endAt)
                return chunkMinutes(remaining: item.remaining, available: available, preset: preset) > 0 ? Int64(available) : 0
            }.max() ?? 0
            return sum + slotCap
        }
        assignQuotas(work: eligible, capacity: capacity)
    }

    private static func assignQuotas(work: [Work], capacity: Int64) {
        let totalNeed = work.reduce(Int64(0)) { $0 + Int64($1.remaining) }
        var left = min(capacity, totalNeed)
        var totalWeight = work.reduce(Int64(0)) { $0 + ($1.remaining > 0 ? Int64($1.weight) : 0) }
        let open = work.enumerated()
            .filter { $0.element.remaining > 0 }
            .sorted { first, second in
                let a = first.element
                let b = second.element
                let lhs = Int64(a.remaining) * Int64(b.weight)
                let rhs = Int64(b.remaining) * Int64(a.weight)
                if lhs != rhs { return lhs < rhs }
                return first.offset < second.offset
            }
        var cappedCount = 0
        for (_, item) in open {
            if Int64(item.remaining) * totalWeight > left * Int64(item.weight) { break }
            item.quota = item.remaining
            left -= Int64(item.remaining)
            totalWeight -= Int64(item.weight)
            cappedCount += 1
        }
        let uncapped = Array(open[cappedCount...])
        if uncapped.isEmpty || totalWeight <= 0 { return }

        var extra = left
        for (_, item) in uncapped {
            item.quota = Int((left * Int64(item.weight)) / totalWeight)
            extra -= Int64(item.quota)
        }
        let remainderSorted = uncapped.sorted { lhs, rhs in
            let r1 = (left * Int64(lhs.element.weight)) % totalWeight
            let r2 = (left * Int64(rhs.element.weight)) % totalWeight
            if r1 != r2 { return r1 > r2 }
            return lhs.offset < rhs.offset
        }
        for (_, item) in remainderSorted.prefix(Int(max(0, extra))) {
            item.quota += 1
        }
    }

    private static func availableMinutes(work: Work, startAt: Int64, endAt: Int64) -> Int {
        let cutoff = min(endAt, work.cutoff)
        return startAt < cutoff ? Int((cutoff - startAt) / minuteMs) : 0
    }

    public static func chunkMinutes(remaining: Int, available: Int, preset: FocusPreset = .default) -> Int {
        let longest = min(remaining, available, preset.workMinutes)
        let minimum = preset.minimumMinutes
        if longest < min(minimum, remaining) { return 0 }
        if longest == remaining || remaining - longest >= minimum { return longest }
        let withoutShortTail = remaining - minimum
        return withoutShortTail >= minimum ? withoutShortTail : longest
    }

    private static func rankedWork(_ tasks: [SchedulingTask], now: Int64) -> [Work] {
        tasks
            .filter { $0.remainingMinutes > 0 }
            .map { Work(task: $0, weight: priorityScore($0, now: now), cutoff: $0.deadlineAt <= now ? Int64.max : $0.deadlineAt) }
            .sorted { lhs, rhs in
                if lhs.weight != rhs.weight { return lhs.weight > rhs.weight }
                if lhs.task.deadlineAt != rhs.task.deadlineAt { return lhs.task.deadlineAt < rhs.task.deadlineAt }
                if lhs.task.openSubtasks != rhs.task.openSubtasks { return lhs.task.openSubtasks > rhs.task.openSubtasks }
                if lhs.task.createdAt != rhs.task.createdAt { return lhs.task.createdAt < rhs.task.createdAt }
                return lhs.task.id < rhs.task.id
            }
    }
}
