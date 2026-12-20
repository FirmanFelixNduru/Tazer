import Foundation
import Security

public struct DisplayPreferences: Codable, Equatable, Sendable {
    public var themeMode: TazerThemeMode
    public var accent: TazerAccent
    public var activeUid: String

    public init(themeMode: TazerThemeMode = .system, accent: TazerAccent = .blue, activeUid: String = LocalStore.guestUid) {
        self.themeMode = themeMode
        self.accent = accent
        self.activeUid = activeUid
    }
}

/// Atomic file-based JSON storage per UID (100% iOS 16+ compatible, no SwiftData, no paid entitlements).
public final class LocalStore {
    public static let guestUid = "tazer-local-guest"

    private let baseDirectory: URL
    private let defaults: UserDefaults
    private let prefsKey = "tazer_display_prefs_v1"
    private let writerKey = "tazer_sync_writer_uuid_v1"
    private let briefingKey = "tazer_daily_briefing_v1"
    private let encoder: JSONEncoder
    private let decoder: JSONDecoder

    public init(directory: URL? = nil, defaults: UserDefaults = .standard) {
        self.defaults = defaults
        if let directory {
            self.baseDirectory = directory
        } else {
            let appSupport = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
                ?? FileManager.default.temporaryDirectory
            self.baseDirectory = appSupport.appendingPathComponent("Tazer", isDirectory: true)
        }
        let enc = JSONEncoder()
        enc.outputFormatting = [.sortedKeys]
        self.encoder = enc
        self.decoder = JSONDecoder()
        try? FileManager.default.createDirectory(at: self.baseDirectory, withIntermediateDirectories: true)
    }

    public var deviceWriterId: String {
        if let existing = defaults.string(forKey: writerKey), !existing.isEmpty {
            return existing
        }
        let created = UUID().uuidString.lowercased()
        defaults.set(created, forKey: writerKey)
        return created
    }

    public func loadDisplayPreferences() -> DisplayPreferences {
        guard let data = defaults.data(forKey: prefsKey),
              let prefs = try? decoder.decode(DisplayPreferences.self, from: data) else {
            return DisplayPreferences()
        }
        return prefs
    }

    public func saveDisplayPreferences(_ prefs: DisplayPreferences) {
        if let data = try? encoder.encode(prefs) {
            defaults.set(data, forKey: prefsKey)
        }
    }

    public func loadWorkspace(uid: String) -> WorkspaceData {
        let url = fileURL(for: uid)
        guard let data = try? Data(contentsOf: url),
              let workspace = try? decoder.decode(WorkspaceData.self, from: data) else {
            return WorkspaceData(ownerUid: uid, zoneId: TimeZone.current.identifier)
        }
        return workspace
    }

    public func saveWorkspace(_ workspace: WorkspaceData) {
        let url = fileURL(for: workspace.profile.ownerUid)
        do {
            try FileManager.default.createDirectory(at: baseDirectory, withIntermediateDirectories: true)
            let data = try encoder.encode(workspace)
            try data.write(to: url, options: [.atomic])
        } catch {
            // Keep running cleanly; UI state remains consistent in memory.
        }
    }

    // MARK: Cloud Sync journal (per UID) & Daily Briefing settings (per perangkat)

    public func loadSyncJournal(uid: String) -> SyncJournalState {
        guard let data = try? Data(contentsOf: journalURL(for: uid)),
              let journal = try? decoder.decode(SyncJournalState.self, from: data) else {
            return SyncJournalState()
        }
        return journal
    }

    public func saveSyncJournal(_ journal: SyncJournalState, uid: String) {
        do {
            try FileManager.default.createDirectory(at: baseDirectory, withIntermediateDirectories: true)
            try encoder.encode(journal).write(to: journalURL(for: uid), options: [.atomic])
        } catch {
            // Jurnal dibangun ulang dari workspace pada sinkronisasi berikutnya.
        }
    }

    public func loadBriefingSettings() -> BriefingSettings {
        guard let data = defaults.data(forKey: briefingKey),
              let settings = try? decoder.decode(BriefingSettings.self, from: data) else {
            return BriefingSettings()
        }
        var fixed = settings
        if !(0..<1440).contains(fixed.morningMinute) { fixed.morningMinute = 7 * 60 }
        if !(0..<1440).contains(fixed.eveningMinute) { fixed.eveningMinute = 21 * 60 }
        return fixed
    }

    public func saveBriefingSettings(_ settings: BriefingSettings) {
        if let data = try? encoder.encode(settings) {
            defaults.set(data, forKey: briefingKey)
        }
    }

    private func journalURL(for uid: String) -> URL {
        let safe = uid.replacingOccurrences(of: "[^A-Za-z0-9_-]", with: "_", options: .regularExpression)
        return baseDirectory.appendingPathComponent("syncjournal_\(safe).json")
    }

    private func fileURL(for uid: String) -> URL {
        let safe = uid.replacingOccurrences(of: "[^A-Za-z0-9_-]", with: "_", options: .regularExpression)
        return baseDirectory.appendingPathComponent("workspace_\(safe).json")
    }
}

/// Device-local Keychain helper (kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly — zero iCloud sync).
public enum KeychainVault {
    private static let service = "com.tazer.taskorganizer.auth"

    public static func save(_ value: String, account: String) {
        let data = Data(value.utf8)
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
        ]
        SecItemDelete(query as CFDictionary)
        var attributes = query
        attributes[kSecValueData as String] = data
        attributes[kSecAttrAccessible as String] = kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        SecItemAdd(attributes as CFDictionary, nil)
    }

    public static func read(account: String) -> String? {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
            kSecReturnData as String: true,
            kSecMatchLimit as String: kSecMatchLimitOne,
        ]
        var result: AnyObject?
        let status = SecItemCopyMatching(query as CFDictionary, &result)
        guard status == errSecSuccess, let data = result as? Data else { return nil }
        return String(data: data, encoding: .utf8)
    }

    public static func delete(account: String) {
        let query: [String: Any] = [
            kSecClass as String: kSecClassGenericPassword,
            kSecAttrService as String: service,
            kSecAttrAccount as String: account,
        ]
        SecItemDelete(query as CFDictionary)
    }
}
