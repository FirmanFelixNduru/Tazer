import Foundation

/// Estimate deviation of one category (or all, when `category` is empty).
public struct CalibrationSuggestion: Equatable, Sendable {
    public let category: String
    public let samples: Int
    public let factor: Double

    public init(category: String, samples: Int, factor: Double) {
        self.category = category
        self.samples = samples
        self.factor = factor
    }

    /// Signed percentage: +20 means the work took 20% longer than estimated.
    public var deviationPercent: Int { Int(((factor - 1) * 100).rounded()) }
}

public struct WeeklyReview: Equatable, Sendable {
    public let focusMs: Int64
    public let targetMs: Int64
    public let completedTasks: Int
    public let completedRoutines: Int
    public let bestPart: DayPart?
    public let deviationByCategory: [CalibrationSuggestion]
    public let overall: CalibrationSuggestion?

    public var progressPercent: Int {
        guard targetMs > 0 else { return 0 }
        return min(max(Int(focusMs * 100 / targetMs), 0), 100)
    }
}

/// Refleksi Mingguan (v2.1.0): the last seven civil dates ending at `weekEnd`; pure over its inputs.
public enum WeeklyReviews {
    public static let defaultTargetMinutes = 600
    private static let minSamples = 3

    public static func partOf(epochMs: Int64, timeZone: TimeZone) -> DayPart {
        let minute = CivilDate.localMinute(epochMs: epochMs, timeZone: timeZone)
        for part in DayPart.allCases where minute >= part.startMinute && minute < part.endMinute { return part }
        return .night
    }

    public static func plannerFactor(_ suggestion: CalibrationSuggestion?) -> Double {
        guard let suggestion else { return 1.0 }
        return min(max(suggestion.factor, 0.75), 1.8)
    }

    public static func build(
        tasks: [TaskItem],
        sessions: [WorkSessionItem],
        routineDoneByDay: [Int64: Int],
        weekEnd: CivilDate,
        timeZone: TimeZone,
        targetMinutes: Int = WeeklyReviews.defaultTargetMinutes
    ) -> WeeklyReview {
        let startDay = weekEnd.epochDay - 6
        func inWindow(_ ms: Int64) -> Bool {
            let day = CivilDate.from(epochMs: ms, timeZone: timeZone).epochDay
            return day >= startDay && day <= weekEnd.epochDay
        }
        let done = sessions.filter { $0.state == .done && ($0.actualWorkMs ?? 0) > 0 && $0.startedAt != nil }
        let windowed = done.filter { inWindow($0.startedAt ?? 0) }
        var byPart: [DayPart: Int64] = [:]
        for session in windowed {
            let part = partOf(epochMs: session.startedAt ?? 0, timeZone: timeZone)
            byPart[part, default: 0] += session.actualWorkMs ?? 0
        }
        var best: DayPart? = nil
        var bestValue: Int64 = 0
        for part in DayPart.allCases {
            let value = byPart[part] ?? 0
            if value > bestValue { best = part; bestValue = value }
        }

        var actualByTask: [String: Int64] = [:]
        for session in done { actualByTask[session.taskId, default: 0] += session.actualWorkMs ?? 0 }
        let finished = tasks.filter { task in
            guard task.status == .done, let at = task.completedAt else { return false }
            return inWindow(at)
        }
        var samples: [(String, Double)] = []
        for task in finished {
            guard let actual = actualByTask[task.id], (1...10_080).contains(task.initialEstimatedMinutes) else { continue }
            samples.append((task.course.trimmingCharacters(in: .whitespaces), Double(actual) / (Double(task.initialEstimatedMinutes) * 60_000.0)))
        }
        func suggestion(_ category: String, _ ratios: [Double]) -> CalibrationSuggestion {
            let mean = ratios.reduce(0, +) / Double(ratios.count)
            return CalibrationSuggestion(category: category, samples: ratios.count, factor: min(max(mean, 0.75), 1.8))
        }
        var grouped: [String: [Double]] = [:]
        for (category, ratio) in samples { grouped[category, default: []].append(ratio) }
        let byCategory = grouped
            .filter { $0.value.count >= minSamples }
            .map { suggestion($0.key, $0.value) }
            .sorted { a, b in a.samples != b.samples ? a.samples > b.samples : a.category < b.category }
        let overall: CalibrationSuggestion? = samples.count >= minSamples ? suggestion("", samples.map { $0.1 }) : nil
        var routines = 0
        for offset in 0...6 { routines += routineDoneByDay[startDay + Int64(offset)] ?? 0 }
        return WeeklyReview(
            focusMs: windowed.reduce(Int64(0)) { $0 + ($1.actualWorkMs ?? 0) },
            targetMs: Int64(targetMinutes) * 60_000,
            completedTasks: finished.count,
            completedRoutines: routines,
            bestPart: best,
            deviationByCategory: byCategory,
            overall: overall
        )
    }
}
