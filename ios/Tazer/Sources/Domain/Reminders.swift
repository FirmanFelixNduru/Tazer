import Foundation

/// 6 reminder sound options matching Android v2.0.3 + Focus Timer bell.
public enum ReminderSound: String, Codable, CaseIterable, Sendable {
    case `default` = "DEFAULT"
    case chime = "CHIME"
    case bell = "BELL"
    case pulse = "PULSE"
    case marimba = "MARIMBA"
    case silent = "SILENT"

    public var label: String {
        switch self {
        case .default: return "Default Sistem"
        case .chime: return "Chime Lembut"
        case .bell: return "Bell Klasik"
        case .pulse: return "Pulse Modern"
        case .marimba: return "Marimba Ceria"
        case .silent: return "Hening / Getar Saja"
        }
    }

    public var isSilent: Bool { self == .silent }

    /// Bundle filename for UNNotificationSound and AVAudioPlayer.
    public var bundleFileName: String? {
        switch self {
        case .default: return "reminder_default.wav"
        case .chime: return "reminder_chime.wav"
        case .bell: return "reminder_bell.wav"
        case .pulse: return "reminder_pulse.wav"
        case .marimba: return "reminder_marimba.wav"
        case .silent: return nil
        }
    }

    public static let focusCompletionBellFileName = "tazer_ringbell.wav"

    public static let allBundledWavFiles: [String] = [
        "reminder_default.wav",
        "reminder_chime.wav",
        "reminder_bell.wav",
        "reminder_pulse.wav",
        "reminder_marimba.wav",
        "tazer_ringbell.wav",
    ]
}

public struct ReminderSettings: Codable, Equatable, Sendable {
    public var enabled: Bool
    public var leadMinutes: Int
    /// 0 (`ReminderSchedule.never`) means remind once only at `start - lead`.
    public var intervalMinutes: Int
    public var sound: ReminderSound

    public init(
        enabled: Bool = false,
        leadMinutes: Int = 10,
        intervalMinutes: Int = 5,
        sound: ReminderSound = .default
    ) {
        self.enabled = enabled
        self.leadMinutes = leadMinutes
        self.intervalMinutes = intervalMinutes
        self.sound = sound
    }

    public var isNever: Bool { intervalMinutes == ReminderSchedule.never }

    public var summary: String {
        let prefix: String
        if !enabled {
            prefix = "Pengingat mati"
        } else if isNever {
            prefix = "Pengingat 1x (Never)"
        } else {
            prefix = "Ulangi tiap \(intervalMinutes) mnt"
        }
        return "\(prefix) · \(sound.label)"
    }
}

public struct ReminderTarget: Equatable, Sendable {
    public let id: String
    public let title: String
    public let kind: String
    public let startAt: Int64
    public let repeatUntil: Int64
    public let revision: Int64?

    public init(
        id: String,
        title: String,
        kind: String,
        startAt: Int64,
        repeatUntil: Int64? = nil,
        revision: Int64? = nil
    ) {
        self.id = id
        self.title = title
        self.kind = kind
        self.startAt = startAt
        self.repeatUntil = repeatUntil ?? startAt
        self.revision = revision
    }
}

public struct ScheduledNotificationItem: Equatable, Sendable {
    public let requestId: String
    public let targetId: String
    public let title: String
    public let body: String
    public let fireAt: Int64
    public let kind: String
    public let isStartable: Bool
    public let revision: Int64?
}

public enum ReminderSchedule {
    public static let never = 0
    public static let intervalPresets = [5, 10, 15, 20, 30, 60]
    public static let leadPresets = [5, 10, 15, 30]
    public static let customRange = 1...180
    public static let graceAfterEndMinutes = 120
    /// iOS allows up to 64 pending local notifications; reserve 4 slots for Focus Timer / Daily Briefing.
    public static let maxPendingIOSReminders = 60
    private static let minuteMs: Int64 = 60_000

    public static func parseMinutes(_ text: String) -> Int? {
        guard let value = Int(text.trimmingCharacters(in: .whitespacesAndNewlines)),
              customRange.contains(value) else { return nil }
        return value
    }

    public static func repeatUntil(startAt: Int64, endAt: Int64, dayEndAt: Int64) -> Int64 {
        let graceEnd = max(endAt, startAt) + Int64(graceAfterEndMinutes) * minuteMs
        return max(startAt, min(graceEnd, dayEndAt))
    }

    public static func fireTimes(
        startAt: Int64,
        leadMinutes: Int,
        intervalMinutes: Int,
        repeatUntil: Int64? = nil
    ) -> [Int64] {
        let clampedLead = min(max(leadMinutes, customRange.lowerBound), customRange.upperBound)
        let first = startAt - Int64(clampedLead) * minuteMs
        if intervalMinutes == never {
            return [first]
        }
        let step = Int64(min(max(intervalMinutes, customRange.lowerBound), customRange.upperBound)) * minuteMs
        let limit = repeatUntil ?? startAt

        var times: [Int64] = []
        var cursor = first
        while cursor < startAt {
            times.append(cursor)
            cursor += step
        }
        times.append(startAt)
        var after = startAt + step
        while after < limit {
            times.append(after)
            after += step
        }
        return times
    }

    public static func nextFire(
        targets: [ReminderTarget],
        settings: ReminderSettings,
        now: Int64,
        dismissed: Set<String>
    ) -> Int64? {
        guard settings.enabled else { return nil }
        return targets
            .filter { !dismissed.contains($0.id) }
            .compactMap { target in
                fireTimes(
                    startAt: target.startAt,
                    leadMinutes: settings.leadMinutes,
                    intervalMinutes: settings.intervalMinutes,
                    repeatUntil: target.repeatUntil
                ).first { $0 > now }
            }
            .min()
    }

    public static func message(target: ReminderTarget, now: Int64, time: String) -> String {
        let late = (now - target.startAt) / minuteMs
        if now < target.startAt {
            let mins = (target.startAt - now + minuteMs - 1) / minuteMs
            return "\(target.kind) mulai \(time) · \(mins) menit lagi"
        } else if late < 1 || target.repeatUntil <= target.startAt {
            return "Waktunya mulai: \(target.kind) \(time)"
        } else {
            return "Sudah lewat \(late) mnt dari jam mulai (\(time)) · Ketuk Mulai Sesi untuk menghentikan pengingat"
        }
    }

    /// Generates up to `quota` (default 60, respecting iOS's 64 pending local notification cap) chronological notifications.
    public static func planIOSNotifications(
        targets: [ReminderTarget],
        settings: ReminderSettings,
        now: Int64,
        dismissed: Set<String>,
        timeZone: TimeZone,
        quota: Int = maxPendingIOSReminders
    ) -> [ScheduledNotificationItem] {
        guard settings.enabled, quota > 0 else { return [] }
        var candidates: [ScheduledNotificationItem] = []

        for target in targets where !dismissed.contains(target.id) {
            let times = fireTimes(
                startAt: target.startAt,
                leadMinutes: settings.leadMinutes,
                intervalMinutes: settings.intervalMinutes,
                repeatUntil: target.repeatUntil
            )
            let startClock = formatEpochClock(target.startAt, timeZone: timeZone)
            for (idx, fireAt) in times.enumerated() where fireAt > now {
                candidates.append(ScheduledNotificationItem(
                    requestId: "tazer.rem.\(target.id).\(idx)",
                    targetId: target.id,
                    title: target.title,
                    body: message(target: target, now: fireAt, time: startClock),
                    fireAt: fireAt,
                    kind: target.kind,
                    isStartable: target.repeatUntil > target.startAt,
                    revision: target.revision
                ))
            }
        }

        candidates.sort { a, b in
            if a.fireAt != b.fireAt { return a.fireAt < b.fireAt }
            return a.requestId < b.requestId
        }
        return Array(candidates.prefix(quota))
    }
}
