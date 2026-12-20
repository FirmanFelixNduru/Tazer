import Foundation

/// Lagi Sibuk / Jadwal Molor (v2.1.0): the one-tap shifts offered on Hari Ini and in the focus timer.
public enum BusyMode: String, CaseIterable, Sendable {
    case plus15
    case plus30
    case plus60
    case restOfDay

    public var label: String {
        switch self {
        case .plus15: return "+15 mnt"
        case .plus30: return "+30 mnt"
        case .plus60: return "+60 mnt"
        case .restOfDay: return "Sibuk sisa hari ini (pindahkan sisa ke besok)"
        }
    }

    public var minutes: Int? {
        switch self {
        case .plus15: return 15
        case .plus30: return 30
        case .plus60: return 60
        case .restOfDay: return nil
        }
    }
}

public struct BusyOutcome: Equatable, Sendable {
    public let today: DayAdjustments
    public let tomorrow: DayAdjustments
    /// Minute of today until which focus work waits; 1440 resumes tomorrow.
    public let busyUntilMinute: Int
    public let movedToTomorrow: Set<String>
}

public enum BusyShift {
    /// Pure and deterministic. Fixed schedules and events are never touched: only the urgent block, the earliest
    /// start of flexible routines and the move-to-tomorrow sets change.
    public static func apply(
        mode: BusyMode,
        day: CivilDate,
        nowMinute: Int,
        activeEndMinute: Int,
        rules: [ScheduleRule],
        events: [EventSpec],
        routines: [RoutineSpec],
        bufferMinutes: Int,
        today: DayAdjustments,
        tomorrow: DayAdjustments
    ) -> BusyOutcome {
        let now = min(max(nowMinute, 0), 1439)
        let end = min(now + (mode.minutes ?? (1440 - now)), 1440)
        var urgent = MinuteBlock(start: now, end: end)
        if let existing = today.urgent {
            urgent = MinuteBlock(start: min(existing.start, now), end: max(existing.end, end))
        }
        var draft = today
        draft.urgent = urgent
        draft.earliestMinute = max(today.earliestMinute ?? 0, urgent.end)
        let layers = DailyPlanner.dayLayers(
            day: day, rules: rules, events: events, routines: routines, bufferMinutes: bufferMinutes, adjustments: draft
        )
        func movable(_ id: String) -> Bool {
            !draft.doneRoutines.contains(id) && !draft.startedRoutines.contains(id)
        }
        var moved = Set<String>()
        if mode == .restOfDay {
            for placed in layers.routines.placed where movable(placed.routine.id) { moved.insert(placed.routine.id) }
        } else {
            for placed in layers.routines.placed where placed.block.end > activeEndMinute && movable(placed.routine.id) {
                moved.insert(placed.routine.id)
            }
        }
        for routine in layers.routines.unplaced where movable(routine.id) { moved.insert(routine.id) }
        var newToday = draft
        newToday.skippedRoutines = draft.skippedRoutines.union(moved)
        newToday.extraRoutines = draft.extraRoutines.subtracting(moved)
        var newTomorrow = tomorrow
        newTomorrow.extraRoutines = tomorrow.extraRoutines.union(moved)
        return BusyOutcome(today: newToday, tomorrow: newTomorrow, busyUntilMinute: end, movedToTomorrow: moved)
    }
}
