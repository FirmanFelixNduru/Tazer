import Foundation

public enum GapKind: Equatable, Sendable {
    case overlap
    case buffer
    case free
}

public struct FlexibleBlock: Equatable, Hashable, Sendable {
    public let id: String
    public let routine: Bool
    public let startMinute: Int
    public let durationMinutes: Int

    public init(id: String, routine: Bool, startMinute: Int, durationMinutes: Int = 0) {
        self.id = id
        self.routine = routine
        self.startMinute = startMinute
        self.durationMinutes = durationMinutes
    }

    public var uniqueKey: String {
        "\(routine ? "routine" : "task"):\(id)"
    }
}

public struct RaisePlan: Equatable, Sendable {
    public let newStart: Int
    public let routines: [String: Int]
    public let tasks: [String: Int]

    public init(newStart: Int, routines: [String: Int], tasks: [String: Int]) {
        self.newStart = newStart
        self.routines = routines
        self.tasks = tasks
    }
}

public struct FreeSlot: Equatable, Sendable {
    public let gapStart: Int
    public let gapEnd: Int
    public let target: Int

    public init(gapStart: Int, gapEnd: Int, target: Int) {
        self.gapStart = gapStart
        self.gapEnd = gapEnd
        self.target = target
    }

    public var usable: Int { gapEnd - target }
}

/// Classification of timeline gaps and Naikkan Jadwal v2.0.1 + v2.0.2 + v2.0.3 (docs/SCHEDULER_SPEC.md).
public enum TimelineGaps {
    public static let freeMinMinutes = 10
    public static let noPreviousHold = Int64.min

    public static func kind(gapMinutes: Int, jedaMinutes: Int) -> GapKind {
        if gapMinutes < 0 { return .overlap }
        if freeMinutes(gapMinutes: gapMinutes, jedaMinutes: jedaMinutes) >= freeMinMinutes { return .free }
        return .buffer
    }

    public static func freeMinutes(gapMinutes: Int, jedaMinutes: Int) -> Int {
        max(0, gapMinutes - max(0, jedaMinutes))
    }

    /// v2.0.3: 0 on future dates, floored current minute on today (never rounded up), nil on past dates.
    public static func earliestMinute(day: CivilDate, today: CivilDate, nowMinute: Int) -> Int? {
        if day < today { return nil }
        if day == today { return min(max(nowMinute, 0), 1440) }
        return 0
    }

    public static func slot(gapStart: Int, gapEnd: Int, bufferMinutes: Int, earliestMinute: Int = 0) -> FreeSlot? {
        let target = max(gapStart + max(0, bufferMinutes), earliestMinute)
        let s = FreeSlot(gapStart: gapStart, gapEnd: gapEnd, target: target)
        return s.usable > 0 ? s : nil
    }

    public static func candidates(slot: FreeSlot, blocks: [FlexibleBlock]) -> [FlexibleBlock] {
        let sorted = blocks
            .filter { $0.startMinute >= slot.gapEnd }
            .sorted { a, b in
                if a.startMinute != b.startMinute { return a.startMinute < b.startMinute }
                if a.routine != b.routine { return a.routine }
                return a.id < b.id
            }
        var seen = Set<String>()
        return sorted.filter { seen.insert($0.uniqueKey).inserted }
    }

    public static func offer(
        gapStart: Int,
        gapEnd: Int,
        bufferMinutes: Int,
        earliestMinute: Int?,
        blocks: [FlexibleBlock]
    ) -> (slot: FreeSlot, candidates: [FlexibleBlock])? {
        guard let earliestMinute else { return nil }
        guard let freeSlot = slot(gapStart: gapStart, gapEnd: gapEnd, bufferMinutes: bufferMinutes, earliestMinute: earliestMinute) else {
            return nil
        }
        let list = candidates(slot: freeSlot, blocks: blocks)
        return list.isEmpty ? nil : (freeSlot, list)
    }

    /// v2.0.3: Remaining usable minutes while `nowMinute` is inside `[gapStart, gapEnd)`, else nil.
    public static func remaining(gapStart: Int, gapEnd: Int, bufferMinutes: Int, nowMinute: Int?) -> Int? {
        guard let nowMinute, nowMinute >= gapStart, nowMinute < gapEnd else { return nil }
        return max(0, gapEnd - max(gapStart + max(0, bufferMinutes), nowMinute))
    }

    public static func overBy(slot: FreeSlot, durationMinutes: Int) -> Int {
        max(0, durationMinutes - slot.usable)
    }

    public static func fitLabel(slot: FreeSlot, durationMinutes: Int) -> String {
        let over = overBy(slot: slot, durationMinutes: durationMinutes)
        return over == 0 ? "✓ Muat" : "⚠ Lebih +\(over) mnt"
    }

    public static func place(slot: FreeSlot, block: FlexibleBlock) -> RaisePlan {
        RaisePlan(
            newStart: slot.target,
            routines: block.routine ? [block.id: slot.target] : [:],
            tasks: block.routine ? [:] : [block.id: slot.target]
        )
    }

    public static func apply(day: DayAdjustments, plan: RaisePlan, dayStartMs: Int64) -> DayAdjustments {
        var next = day
        for (id, minute) in plan.routines {
            next.raisedRoutines[id] = minute
        }
        for (id, minute) in plan.tasks {
            let held = day.taskNotBefore[id]
            let at = dayStartMs + Int64(minute) * Scheduler.minuteMs
            if held == nil || (held ?? Int64.max) > at {
                next.taskNotBefore[id] = at
                if next.raisedTasks[id] == nil {
                    next.raisedTasks[id] = held ?? noPreviousHold
                }
            }
        }
        return next
    }

    public static func restore(day: DayAdjustments, routineIds: Set<String>, taskIds: Set<String>) -> DayAdjustments {
        var next = day
        for id in routineIds {
            next.raisedRoutines.removeValue(forKey: id)
        }
        for id in taskIds {
            if let previous = day.raisedTasks[id] {
                if previous == noPreviousHold {
                    next.taskNotBefore.removeValue(forKey: id)
                } else {
                    next.taskNotBefore[id] = previous
                }
            }
            next.raisedTasks.removeValue(forKey: id)
        }
        return next
    }

    public static func format(_ minutes: Int) -> String {
        if minutes >= 60 {
            return "\(minutes / 60) j \(minutes % 60) m"
        }
        return "\(minutes) m"
    }
}
