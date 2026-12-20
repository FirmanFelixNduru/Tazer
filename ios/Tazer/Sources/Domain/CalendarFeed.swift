import Foundation

/// Validation of a private Google Calendar iCal (.ics) feed address (v2.1.0). The address is a secret: it lives in
/// the Keychain only and `redact` is the only form allowed in messages or logs.
public enum CalendarFeedURL {
    private static let maxLength = 2048

    /// Returns the https address to download, or nil when `raw` is not a usable feed address.
    public static func normalize(_ raw: String) -> String? {
        let text = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty, text.count <= maxLength else { return nil }
        guard !text.contains(where: { $0.isWhitespace || $0.isNewline }) else { return nil }
        var candidate = text
        if candidate.lowercased().hasPrefix("webcal://") {
            candidate = "https://" + String(candidate.dropFirst("webcal://".count))
        }
        guard let components = URLComponents(string: candidate),
              components.scheme?.lowercased() == "https",
              let host = components.host, !host.isEmpty,
              components.user == nil, components.password == nil else { return nil }
        return components.string
    }

    /// Host only: safe to show in the UI and logs.
    public static func redact(_ url: String) -> String {
        guard let host = URLComponents(string: url)?.host, !host.isEmpty else { return "(alamat disembunyikan)" }
        return host + "/…"
    }
}

/// One feed item reduced to what the import needs, with a deterministic id so a repeat sync never duplicates it.
public enum CalendarFeedImport {
    private static func fnv64(_ text: String, seed: UInt64) -> UInt64 {
        var hash: UInt64 = 0xcbf29ce484222325 ^ seed
        for byte in text.utf8 {
            hash ^= UInt64(byte)
            hash = hash &* 0x100000001b3
        }
        return hash
    }

    /// Stable UUID derived from owner, feed UID and occurrence (start day and minute).
    public static func stableId(owner: String, uid: String, startEpochDay: Int64, startMinute: Int?) -> String {
        let key = "tazer-ics:event:\(owner.count):\(owner):\(uid.count):\(uid):\(startEpochDay):\(startMinute.map(String.init) ?? "-")"
        let a = fnv64(key, seed: 0)
        let b = fnv64(key, seed: 0x9e3779b97f4a7c15)
        let hex = String(format: "%016llx%016llx", a, b)
        let chars = Array(hex)
        let part: (Int, Int) -> String = { from, to in String(chars[from..<to]) }
        return "\(part(0, 8))-\(part(8, 12))-4\(part(13, 16))-a\(part(17, 20))-\(part(20, 32))"
    }

    /// Converts parsed feed items into events, skipping ids that already exist (UID-based deduplication).
    public static func events(
        from items: [IcsParsedItem],
        owner: String,
        existingIds: Set<String>
    ) -> (events: [CalendarEventItem], duplicates: Int) {
        var seen = existingIds
        var out: [CalendarEventItem] = []
        var duplicates = 0
        for item in items {
            guard case .event(let uid, let title, let start, let end, let startMin, let endMin, let desc) = item else { continue }
            let id = stableId(owner: owner, uid: uid, startEpochDay: start.epochDay, startMinute: startMin)
            if seen.contains(id) { duplicates += 1; continue }
            seen.insert(id)
            out.append(CalendarEventItem(
                id: id, ownerUid: owner, title: title, startEpochDay: start.epochDay, endEpochDay: end.epochDay,
                startMinute: startMin, description: desc, endMinute: endMin
            ))
        }
        return (out, duplicates)
    }
}
