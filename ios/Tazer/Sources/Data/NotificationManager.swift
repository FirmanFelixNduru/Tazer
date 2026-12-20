import Foundation
import UserNotifications

public final class NotificationManager: NSObject, UNUserNotificationCenterDelegate {
    public static let shared = NotificationManager()

    public static let categoryStartable = "TAZER_REMINDER_STARTABLE"
    public static let categoryInfo = "TAZER_REMINDER_INFO"
    public static let actionStartSession = "TAZER_ACTION_START"
    public static let actionMarkDone = "TAZER_ACTION_DONE"
    public static let actionDismiss = "TAZER_ACTION_DISMISS"
    public static let focusCutoffRequestId = "tazer.focus.cutoff"

    public var onAction: ((String, String) -> Void)?

    private override init() {
        super.init()
    }

    public func configureCategories() {
        let center = UNUserNotificationCenter.current()
        center.delegate = self

        let startAction = UNNotificationAction(
            identifier: Self.actionStartSession,
            title: "Mulai Sesi",
            options: [.foreground]
        )
        let doneAction = UNNotificationAction(
            identifier: Self.actionMarkDone,
            title: "Selesai",
            options: []
        )
        let dismissAction = UNNotificationAction(
            identifier: Self.actionDismiss,
            title: "Tutup pengingat",
            options: [.destructive]
        )

        let startable = UNNotificationCategory(
            identifier: Self.categoryStartable,
            actions: [startAction, doneAction, dismissAction],
            intentIdentifiers: [],
            options: []
        )
        let info = UNNotificationCategory(
            identifier: Self.categoryInfo,
            actions: [dismissAction],
            intentIdentifiers: [],
            options: []
        )
        center.setNotificationCategories([startable, info])
    }

    public func requestAuthorization() async -> Bool {
        do {
            return try await UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge])
        } catch {
            return false
        }
    }

    public func authorizationStatus() async -> UNAuthorizationStatus {
        await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
    }

    public func syncReminders(
        targets: [ReminderTarget],
        settings: ReminderSettings,
        nowMs: Int64,
        dismissed: Set<String>,
        timeZone: TimeZone
    ) {
        let center = UNUserNotificationCenter.current()
        center.getPendingNotificationRequests { requests in
            let oldIds = requests.map(\.identifier).filter { $0.hasPrefix("tazer.rem.") }
            if !oldIds.isEmpty {
                center.removePendingNotificationRequests(withIdentifiers: oldIds)
            }
            guard settings.enabled else { return }

            let planned = ReminderSchedule.planIOSNotifications(
                targets: targets,
                settings: settings,
                now: nowMs,
                dismissed: dismissed,
                timeZone: timeZone
            )

            let sound: UNNotificationSound?
            if settings.sound.isSilent {
                sound = nil
            } else if let fileName = settings.sound.bundleFileName {
                sound = UNNotificationSound(named: UNNotificationSoundName(rawValue: fileName))
            } else {
                sound = .default
            }

            for item in planned {
                let delta = max(1.0, Double(item.fireAt - nowMs) / 1000.0)
                let content = UNMutableNotificationContent()
                content.title = item.title
                content.body = item.body
                content.sound = sound
                content.categoryIdentifier = item.isStartable ? Self.categoryStartable : Self.categoryInfo
                content.userInfo = [
                    "targetId": item.targetId,
                    "kind": item.kind,
                ]
                let trigger = UNTimeIntervalNotificationTrigger(timeInterval: delta, repeats: false)
                let req = UNNotificationRequest(identifier: item.requestId, content: content, trigger: trigger)
                center.add(req, withCompletionHandler: nil)
            }
        }
    }

    public static let briefingPrefix = "tazer.brief."

    /// Menjadwalkan briefing pagi/malam (satu kali per kemunculan; dibangun ulang saat aplikasi dibuka atau replan).
    public func scheduleBriefings(_ items: [(kind: BriefingKind, fireAtMs: Int64, message: BriefingMessage)], nowMs: Int64) {
        let center = UNUserNotificationCenter.current()
        center.getPendingNotificationRequests { requests in
            let old = requests.map(\.identifier).filter { $0.hasPrefix(Self.briefingPrefix) }
            if !old.isEmpty { center.removePendingNotificationRequests(withIdentifiers: old) }
            for item in items where item.fireAtMs > nowMs {
                let content = UNMutableNotificationContent()
                content.title = item.message.title
                content.body = item.message.body
                content.sound = .default
                content.categoryIdentifier = Self.categoryInfo
                content.userInfo = ["briefing": item.kind.rawValue]
                let delta = max(1.0, Double(item.fireAtMs - nowMs) / 1000.0)
                let trigger = UNTimeIntervalNotificationTrigger(timeInterval: delta, repeats: false)
                let id = "\(Self.briefingPrefix)\(item.kind.rawValue).\(item.fireAtMs)"
                center.add(UNNotificationRequest(identifier: id, content: content, trigger: trigger), withCompletionHandler: nil)
            }
        }
    }

    public func scheduleFocusCutoff(taskTitle: String, secondsRemaining: TimeInterval) {
        let center = UNUserNotificationCenter.current()
        center.removePendingNotificationRequests(withIdentifiers: [Self.focusCutoffRequestId])
        guard secondsRemaining > 1 else { return }
        let content = UNMutableNotificationContent()
        content.title = "Sesi Fokus Selesai"
        content.body = "\(taskTitle) mencapai target waktu. Ketuk untuk menandai selesai atau memperpanjang."
        content.sound = UNNotificationSound(named: UNNotificationSoundName(rawValue: ReminderSound.focusCompletionBellFileName))
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: secondsRemaining, repeats: false)
        let req = UNNotificationRequest(identifier: Self.focusCutoffRequestId, content: content, trigger: trigger)
        center.add(req, withCompletionHandler: nil)
    }

    public func cancelFocusCutoff() {
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [Self.focusCutoffRequestId])
    }

    public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .sound, .list])
    }

    public func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        if let targetId = response.notification.request.content.userInfo["targetId"] as? String {
            DispatchQueue.main.async { [weak self] in
                self?.onAction?(response.actionIdentifier, targetId)
            }
        }
        completionHandler()
    }
}
