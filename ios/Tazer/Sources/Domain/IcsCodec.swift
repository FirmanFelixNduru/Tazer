import Foundation

public struct IcsExportEvent: Equatable, Sendable {
    public let id: String
    public let title: String
    public let startEpochDay: Int64
    public let endEpochDay: Int64
    public let startMinute: Int?
    public let description: String
    public let endMinute: Int?
}

public struct IcsExportBlock: Equatable, Sendable {
    public let id: String
    public let label: String
    public let dayOfWeek: Int // ISO 1...7
    public let startMinute: Int
    public let endMinute: Int
}

public struct IcsExportSession: Equatable, Sendable {
    public let id: String
    public let title: String
    public let course: String
    public let startAt: Int64
    public let endAt: Int64
}

public enum IcsParsedItem: Equatable, Sendable {
    case event(uid: String, title: String, startDate: CivilDate, endDate: CivilDate, startMinute: Int?, endMinute: Int?, description: String)
    case weeklyBlock(uid: String, title: String, dayOfWeek: Int, startMinute: Int, endMinute: Int)
}

public struct IcsParseResult: Equatable, Sendable {
    public let items: [IcsParsedItem]
    public let skipped: Int
}

/// RFC 5545 .ics writer & parser compatible with Android `IcsWriter` / `IcsParser` (docs/DATA_AND_API_CONTRACT.md).
public enum IcsCodec {
    private static let byDayNames = [1: "MO", 2: "TU", 3: "WE", 4: "TH", 5: "FR", 6: "SA", 7: "SU"]
    private static let byDayLookup = ["MO": 1, "TU": 2, "WE": 3, "TH": 4, "FR": 5, "SA": 6, "SU": 7]

    public static func write(
        timeZone: TimeZone,
        nowMs: Int64,
        events: [IcsExportEvent],
        blocks: [IcsExportBlock],
        sessions: [IcsExportSession]
    ) -> String {
        let stamp = formatUTC(nowMs)
        let today = CivilDate.from(epochMs: nowMs, timeZone: timeZone)
        var lines: [String] = [
            "BEGIN:VCALENDAR",
            "VERSION:2.0",
            "PRODID:-//Tazer//Task Organizer//ID",
            "CALSCALE:GREGORIAN",
            "METHOD:PUBLISH",
            "X-WR-CALNAME:Tazer",
            "X-WR-TIMEZONE:\(timeZone.identifier)",
        ]

        func appendVEvent(uid: String, fields: [String]) {
            lines.append("BEGIN:VEVENT")
            lines.append("UID:\(uid)")
            lines.append("DTSTAMP:\(stamp)")
            lines.append(contentsOf: fields)
            lines.append("END:VEVENT")
        }

        for s in sessions.sorted(by: { $0.startAt < $1.startAt }) {
            appendVEvent(uid: "session-\(s.id)@tazer", fields: [
                "DTSTART:\(formatUTC(s.startAt))",
                "DTEND:\(formatUTC(s.endAt))",
                "SUMMARY:\(escapeText("Fokus: \(s.title)"))",
                "DESCRIPTION:\(escapeText(s.course))",
                "CATEGORIES:\(escapeText("Sesi fokus"))",
            ])
        }

        let sortedBlocks = blocks.sorted { a, b in
            if a.dayOfWeek != b.dayOfWeek { return a.dayOfWeek < b.dayOfWeek }
            return a.startMinute < b.startMinute
        }
        for b in sortedBlocks {
            let delta = Int64((b.dayOfWeek - today.isoDayOfWeek + 7) % 7)
            let first = today.addingDays(delta)
            let byDay = byDayNames[b.dayOfWeek] ?? "MO"
            appendVEvent(uid: "fixed-\(b.id)@tazer", fields: [
                "DTSTART:\(formatLocal(first, minute: b.startMinute))",
                "DTEND:\(formatLocal(first, minute: b.endMinute))",
                "RRULE:FREQ=WEEKLY;BYDAY=\(byDay)",
                "SUMMARY:\(escapeText(b.label))",
                "CATEGORIES:\(escapeText("Jadwal tetap"))",
            ])
        }

        let sortedEvents = events.sorted { a, b in
            if a.startEpochDay != b.startEpochDay { return a.startEpochDay < b.startEpochDay }
            return a.title < b.title
        }
        for e in sortedEvents {
            let start = CivilDate(epochDay: e.startEpochDay)
            let end = CivilDate(epochDay: e.endEpochDay)
            var fields: [String] = []
            if let minute = e.startMinute {
                fields.append("DTSTART:\(formatLocal(start, minute: minute))")
                if e.endMinute != nil || end > start {
                    fields.append("DTEND:\(formatLocal(end, minute: e.endMinute ?? minute))")
                }
            } else {
                // RFC 5545 all-day DTEND is exclusive
                fields.append("DTSTART;VALUE=DATE:\(formatDate(start))")
                fields.append("DTEND;VALUE=DATE:\(formatDate(end.addingDays(1)))")
            }
            fields.append("SUMMARY:\(escapeText(e.title))")
            if !e.description.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                fields.append("DESCRIPTION:\(escapeText(e.description))")
            }
            appendVEvent(uid: "event-\(e.id)@tazer", fields: fields)
        }

        lines.append("END:VCALENDAR")
        return lines.map { fold($0) + "\r\n" }.joined()
    }

    public static func parse(_ rawText: String, profileZone: TimeZone) -> IcsParseResult {
        // Unfold RFC 5545 continuation lines (CRLF/LF followed by space or tab)
        let normalized = rawText
            .replacingOccurrences(of: "\u{FEFF}", with: "")
            .replacingOccurrences(of: "\r\n ", with: "")
            .replacingOccurrences(of: "\r\n\t", with: "")
            .replacingOccurrences(of: "\n ", with: "")
            .replacingOccurrences(of: "\n\t", with: "")
            .replacingOccurrences(of: "\r\n", with: "\n")
            .replacingOccurrences(of: "\r", with: "\n")

        var items: [IcsParsedItem] = []
        var skipped = 0
        var inEvent = false
        var props: [(name: String, params: [String: String], value: String)] = []

        for line in normalized.split(separator: "\n", omittingEmptySubsequences: true) {
            let s = String(line)
            if s.uppercased() == "BEGIN:VEVENT" {
                inEvent = true
                props = []
                continue
            }
            if s.uppercased() == "END:VEVENT" {
                if inEvent {
                    if let parsed = parseEvent(props, profileZone: profileZone) {
                        items.append(contentsOf: parsed)
                    } else {
                        skipped += 1
                    }
                }
                inEvent = false
                props = []
                continue
            }
            if inEvent, let prop = splitProperty(s) {
                props.append(prop)
            }
        }
        return IcsParseResult(items: items, skipped: skipped)
    }

    private static func parseEvent(
        _ props: [(name: String, params: [String: String], value: String)],
        profileZone: TimeZone
    ) -> [IcsParsedItem]? {
        func first(_ name: String) -> (name: String, params: [String: String], value: String)? {
            props.first { $0.name == name }
        }
        if first("STATUS")?.value.uppercased() == "CANCELLED" { return nil }
        guard let dtStartProp = first("DTSTART") else { return nil }
        let uid = unescapeText(first("UID")?.value ?? UUID().uuidString.lowercased())
        let summaryRaw = unescapeText(first("SUMMARY")?.value ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let title = summaryRaw.isEmpty ? "Acara tanpa judul" : summaryRaw
        let location = unescapeText(first("LOCATION")?.value ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let desc = unescapeText(first("DESCRIPTION")?.value ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let combinedDesc = [location.isEmpty ? nil : "Lokasi: \(location)", desc.isEmpty ? nil : desc]
            .compactMap { $0 }
            .joined(separator: "\n")

        let isAllDay = dtStartProp.params["VALUE"]?.uppercased() == "DATE" || dtStartProp.value.count == 8
        if isAllDay {
            guard let startDate = parseDate(dtStartProp.value) else { return nil }
            let endDate: CivilDate
            if let dtEndProp = first("DTEND"), let exclusiveEnd = parseDate(dtEndProp.value), exclusiveEnd > startDate {
                endDate = exclusiveEnd.addingDays(-1)
            } else {
                endDate = startDate
            }
            return [.event(uid: uid, title: title, startDate: startDate, endDate: endDate, startMinute: nil, endMinute: nil, description: combinedDesc)]
        }

        guard let startParsed = parseDateTime(dtStartProp, profileZone: profileZone) else { return nil }
        let endParsed = first("DTEND").flatMap { parseDateTime($0, profileZone: profileZone) }

        if let rrule = first("RRULE")?.value.uppercased() {
            var parts: [String: String] = [:]
            for segment in rrule.split(separator: ";") {
                let kv = segment.split(separator: "=", maxSplits: 1)
                if kv.count == 2 { parts[String(kv[0])] = String(kv[1]) }
            }
            if parts["FREQ"] == "WEEKLY" && parts["COUNT"] == nil && parts["UNTIL"] == nil {
                let days: [Int]
                if let byDay = parts["BYDAY"] {
                    days = byDay.split(separator: ",").compactMap { byDayLookup[String($0)] }
                } else {
                    days = [startParsed.date.isoDayOfWeek]
                }
                let endMin = endParsed?.minute ?? min(1440, startParsed.minute + 60)
                guard !days.isEmpty, startParsed.minute < endMin, endMin <= 1440 else { return nil }
                return days.sorted().map { dow in
                    .weeklyBlock(uid: uid, title: title, dayOfWeek: dow, startMinute: startParsed.minute, endMinute: endMin)
                }
            }
        }

        let endDate: CivilDate
        let endMin: Int?
        if let endParsed {
            if endParsed.minute == 0 && endParsed.date > startParsed.date {
                endDate = endParsed.date.addingDays(-1)
                endMin = 1440
            } else {
                endDate = max(startParsed.date, endParsed.date)
                endMin = endParsed.minute
            }
        } else {
            endDate = startParsed.date
            endMin = nil
        }

        return [.event(
            uid: uid,
            title: title,
            startDate: startParsed.date,
            endDate: endDate,
            startMinute: startParsed.minute,
            endMinute: endMin,
            description: combinedDesc
        )]
    }

    private static func splitProperty(_ line: String) -> (name: String, params: [String: String], value: String)? {
        guard let colon = line.firstIndex(of: ":") else { return nil }
        let head = String(line[..<colon])
        let value = String(line[line.index(after: colon)...])
        let parts = head.split(separator: ";").map(String.init)
        guard let name = parts.first?.uppercased() else { return nil }
        var params: [String: String] = [:]
        for p in parts.dropFirst() {
            let kv = p.split(separator: "=", maxSplits: 1)
            if kv.count == 2 {
                params[String(kv[0]).uppercased()] = String(kv[1]).trimmingCharacters(in: CharacterSet(charactersIn: "\""))
            }
        }
        return (name, params, value)
    }

    private static func parseDate(_ value: String) -> CivilDate? {
        let chars = Array(value.prefix(8))
        guard chars.count == 8,
              let y = Int(String(chars[0...3])),
              let m = Int(String(chars[4...5])),
              let d = Int(String(chars[6...7])),
              (1...12).contains(m), (1...31).contains(d) else { return nil }
        return CivilDate(year: y, month: m, day: d)
    }

    private static func parseDateTime(
        _ prop: (name: String, params: [String: String], value: String),
        profileZone: TimeZone
    ) -> (date: CivilDate, minute: Int)? {
        let raw = prop.value.trimmingCharacters(in: .whitespacesAndNewlines)
        let isUtc = raw.hasSuffix("Z") || raw.hasSuffix("z")
        let core = isUtc ? String(raw.dropLast()) : raw
        guard core.count == 15 else { return nil }
        let chars = Array(core)
        guard chars[8] == "T" || chars[8] == "t",
              let date = parseDate(String(chars[0...7])),
              let h = Int(String(chars[9...10])),
              let m = Int(String(chars[11...12])),
              (0...23).contains(h), (0...59).contains(m) else { return nil }

        if isUtc {
            let ms = date.epochMs(atLocalMinute: h * 60 + m, timeZone: TimeZone(secondsFromGMT: 0)!)
            return (CivilDate.from(epochMs: ms, timeZone: profileZone), CivilDate.localMinute(epochMs: ms, timeZone: profileZone))
        }
        if let tzid = prop.params["TZID"], let sourceZone = TimeZone(identifier: tzid) {
            let ms = date.epochMs(atLocalMinute: h * 60 + m, timeZone: sourceZone)
            return (CivilDate.from(epochMs: ms, timeZone: profileZone), CivilDate.localMinute(epochMs: ms, timeZone: profileZone))
        }
        return (date, h * 60 + m)
    }

    private static func formatUTC(_ epochMs: Int64) -> String {
        let df = DateFormatter()
        df.calendar = Calendar(identifier: .gregorian)
        df.locale = Locale(identifier: "en_US_POSIX")
        df.timeZone = TimeZone(secondsFromGMT: 0)
        df.dateFormat = "yyyyMMdd'T'HHmmss'Z'"
        return df.string(from: Date(timeIntervalSince1970: Double(epochMs) / 1000.0))
    }

    private static func formatDate(_ date: CivilDate) -> String {
        String(format: "%04d%02d%02d", date.year, date.month, date.day)
    }

    private static func formatLocal(_ date: CivilDate, minute: Int) -> String {
        if minute >= 1440 {
            return formatLocal(date.addingDays(Int64(minute / 1440)), minute: minute % 1440)
        }
        return String(format: "%04d%02d%02dT%02d%02d00", date.year, date.month, date.day, minute / 60, minute % 60)
    }

    public static func escapeText(_ value: String) -> String {
        let norm = value.replacingOccurrences(of: "\r\n", with: "\n").replacingOccurrences(of: "\r", with: "\n")
        var out = ""
        for ch in norm {
            switch ch {
            case "\\": out += "\\\\"
            case ";": out += "\\;"
            case ",": out += "\\,"
            case "\n": out += "\\n"
            default: out.append(ch)
            }
        }
        return out
    }

    public static func unescapeText(_ value: String) -> String {
        var out = ""
        var i = value.startIndex
        while i < value.endIndex {
            let ch = value[i]
            let next = value.index(after: i)
            if ch == "\\" && next < value.endIndex {
                let esc = value[next]
                switch esc {
                case "n", "N": out.append("\n")
                case "\\", ",", ";": out.append(esc)
                default:
                    out.append("\\")
                    out.append(esc)
                }
                i = value.index(after: next)
            } else {
                out.append(ch)
                i = next
            }
        }
        return out
    }

    public static func fold(_ line: String) -> String {
        var out = ""
        var octets = 0
        for scalar in line.unicodeScalars {
            let s = String(scalar)
            let width = s.utf8.count
            if octets + width > 75 {
                out += "\r\n "
                octets = 1
            }
            out += s
            octets += width
        }
        return out
    }
}
