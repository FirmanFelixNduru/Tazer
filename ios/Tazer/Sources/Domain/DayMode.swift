import Foundation

/// Preset Hari (v2.1.0): mirrors android `DayMode`. A quick profile that adjusts the Auto-Planner for one date or
/// for every date without its own choice. Nothing is deleted; values derive from the user's own settings.
public enum DayMode: String, CaseIterable, Codable, Sendable {
    case workday = "WORKDAY"
    case weekend = "WEEKEND"
    case deadline = "DEADLINE"
    case custom = "CUSTOM"

    public static let `default`: DayMode = .workday

    public var label: String {
        switch self {
        case .workday: return "Hari Kerja / Kuliah"
        case .weekend: return "Akhir Pekan / Santai"
        case .deadline: return "Mode Kejar Deadline"
        case .custom: return "Kustom"
        }
    }

    public var hint: String {
        switch self {
        case .workday: return "Seimbang, mengikuti jam aktif dan jeda Anda."
        case .weekend: return "Mulai lebih siang, jeda lebih lega, fokus 25/5."
        case .deadline: return "Jam aktif diperluas, jeda rapat, rutinitas prioritas rendah ditunda."
        case .custom: return "Mengikuti setelan manual Anda."
        }
    }

    public static func fromName(_ value: String?) -> DayMode? {
        guard let value else { return nil }
        return DayMode(rawValue: value)
    }
}

public struct DayModeParams: Equatable, Sendable {
    public let activeStartMinute: Int
    public let activeEndMinute: Int
    public let bufferMinutes: Int
    /// nil keeps the user's own focus preset.
    public let preset: FocusPreset?
    public let deferLowRoutines: Bool

    public init(activeStartMinute: Int, activeEndMinute: Int, bufferMinutes: Int, preset: FocusPreset?, deferLowRoutines: Bool) {
        self.activeStartMinute = activeStartMinute
        self.activeEndMinute = activeEndMinute
        self.bufferMinutes = bufferMinutes
        self.preset = preset
        self.deferLowRoutines = deferLowRoutines
    }
}

public enum DayModes {
    private static let latestEnd = 23 * 60 + 30
    private static let earliestStart = 5 * 60
    private static let minWindow = 120

    public static func resolve(_ mode: DayMode, userStart: Int, userEnd: Int, userBuffer: Int) -> DayModeParams {
        let buffer = min(max(userBuffer, DailyPlanner.bufferRange.lowerBound), DailyPlanner.bufferRange.upperBound)
        switch mode {
        case .workday, .custom:
            return DayModeParams(activeStartMinute: userStart, activeEndMinute: userEnd, bufferMinutes: buffer, preset: nil, deferLowRoutines: false)
        case .weekend:
            let later = min(min(userStart + 120, 11 * 60), userEnd - minWindow)
            let start = max(later, userStart)
            let roomy = min(max(buffer + 10, 15), DailyPlanner.bufferRange.upperBound)
            return DayModeParams(
                activeStartMinute: start, activeEndMinute: userEnd, bufferMinutes: roomy,
                preset: FocusPreset(mode: .pomodoro), deferLowRoutines: false
            )
        case .deadline:
            let start = min(max(userStart - 60, earliestStart), userStart)
            let end = max(min(userEnd + 120, latestEnd), userEnd)
            return DayModeParams(activeStartMinute: start, activeEndMinute: end, bufferMinutes: min(buffer, 5), preset: nil, deferLowRoutines: true)
        }
    }

    /// The mode in effect for a date: its own choice, else the default.
    public static func effective(own: DayMode?, defaultMode: DayMode?) -> DayMode {
        own ?? defaultMode ?? DayMode.default
    }
}
