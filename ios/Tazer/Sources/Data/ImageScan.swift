import Foundation
#if canImport(UIKit)
import UIKit
#endif

// MARK: - Scan tugas dari foto/screenshot (parity dengan android/integration/ImageScan.kt)
// Gambar dikirim ke Cloudflare Workers `/extract-task-image` (PRO + kuota). Tanpa akun PRO tersedia
// jalur gratis: analisis offline dan impor paket tugas teks.

public struct ImageExtraction: Equatable, Sendable {
    public let title: String
    public let course: String
    public let description: String
    /// Waktu dinding lokal `YYYY-MM-DDTHH:mm` pada zona permintaan, atau nil bila gambar tidak memuat tenggat.
    public let deadlineLocal: String?
    public let difficultyScore: Int
    public let estimatedMinutes: Int
    public let subtasks: [String]
    public let warnings: [String]
}

public enum ImageScan {
    public static let maxEdge = 1280
    public static let maxBytes = 2 * 1024 * 1024
    public static let extractionKeys: Set<String> = [
        "title", "course", "description", "deadlineIso", "difficultyScore", "estimatedMinutes", "subtasks", "warnings",
    ]

    /// Ukuran akhir dengan sisi terpanjang paling banyak `maxEdge`, rasio dipertahankan.
    public static func targetSize(width: Int, height: Int) -> (width: Int, height: Int) {
        let longest = max(width, height)
        if longest <= maxEdge { return (width, height) }
        let scale = Double(maxEdge) / Double(longest)
        return (max(1, Int((Double(width) * scale).rounded())), max(1, Int((Double(height) * scale).rounded())))
    }

    /// Body permintaan: tepat empat field.
    public static func requestBody(jpeg: Data, localDate: String, timeZone: String) throws -> Data {
        guard !jpeg.isEmpty, jpeg.count <= maxBytes else { throw CloudIntegrationError.serverError("Gambar terlalu besar (maksimal 2 MB setelah dikompres).") }
        let object: [String: Any] = [
            "mimeType": "image/jpeg",
            "imageBase64": jpeg.base64EncodedString(),
            "localDate": localDate,
            "timeZone": timeZone,
        ]
        return try JSONSerialization.data(withJSONObject: object)
    }

    /// Mem-parse respons server dengan validasi ketat. Bagian opsional yang tak terbaca menjadi peringatan.
    public static func parseExtraction(_ data: Data) throws -> ImageExtraction {
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              Set(json.keys).isSubset(of: extractionKeys) else {
            throw CloudIntegrationError.aiUnavailable
        }
        func text(_ key: String, max: Int) throws -> String {
            guard let raw = json[key] as? String else { throw CloudIntegrationError.aiUnavailable }
            let value = raw.trimmingCharacters(in: .whitespacesAndNewlines)
            guard value.unicodeScalars.count <= max else { throw CloudIntegrationError.aiUnavailable }
            return value
        }
        func integer(_ key: String, _ range: ClosedRange<Int>) throws -> Int {
            guard let n = json[key] as? NSNumber, range.contains(n.intValue) else { throw CloudIntegrationError.aiUnavailable }
            return n.intValue
        }
        func texts(_ key: String, max: Int) -> [String]? {
            guard let list = json[key] as? [Any] else { return nil }
            var out: [String] = []
            for item in list {
                guard let s = (item as? String)?.trimmingCharacters(in: .whitespacesAndNewlines),
                      (1...max).contains(s.unicodeScalars.count) else { return nil }
                out.append(s)
            }
            return out
        }

        let title = try text("title", max: 120)
        guard !title.isEmpty else { throw CloudIntegrationError.aiUnavailable }
        var warnings: [String] = []
        if let list = json["warnings"] as? [Any] {
            for item in list {
                if let s = (item as? String)?.trimmingCharacters(in: .whitespacesAndNewlines), (1...200).contains(s.count) {
                    warnings.append(s)
                }
            }
        }
        warnings = Array(warnings.prefix(3))

        var deadline: String? = nil
        if let raw = json["deadlineIso"], !(raw is NSNull) {
            if let s = raw as? String, !s.isEmpty {
                if isValidLocalDateTime(s) {
                    deadline = s
                } else {
                    warnings.append("Tanggal deadline pada gambar tidak terbaca. Atur deadline secara manual.")
                }
            } else if !(raw is String) {
                warnings.append("Tanggal deadline pada gambar tidak terbaca. Atur deadline secara manual.")
            }
        }

        let steps = texts("subtasks", max: 120)
        return ImageExtraction(
            title: title,
            course: try text("course", max: 120),
            description: try text("description", max: 4000),
            deadlineLocal: deadline,
            difficultyScore: try integer("difficultyScore", 1...5),
            estimatedMinutes: try integer("estimatedMinutes", 1...10080),
            subtasks: (steps.map { (3...5).contains($0.count) ? $0 : [] }) ?? [],
            warnings: warnings
        )
    }

    /// Validasi ketat `uuuu-MM-dd'T'HH:mm` (tanggal kalender nyata).
    public static func isValidLocalDateTime(_ value: String) -> Bool {
        guard let regex = try? NSRegularExpression(pattern: "^(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2})$"),
              let match = regex.firstMatch(in: value, range: NSRange(value.startIndex..., in: value)),
              match.numberOfRanges == 6 else { return false }
        func part(_ i: Int) -> Int {
            guard let r = Range(match.range(at: i), in: value) else { return -1 }
            return Int(value[r]) ?? -1
        }
        let y = part(1), mo = part(2), d = part(3), h = part(4), mi = part(5)
        guard (1...12).contains(mo), (0...23).contains(h), (0...59).contains(mi), d >= 1, y >= 1 else { return false }
        return d <= CivilDate(year: y, month: mo, day: 1).lengthOfMonth
    }

    /// Mengubah tenggat lokal `YYYY-MM-DDTHH:mm` menjadi epoch ms pada zona yang diberikan.
    public static func epochMs(fromLocal value: String, timeZone: TimeZone) -> Int64? {
        guard isValidLocalDateTime(value) else { return nil }
        let year = Int(value.prefix(4)) ?? 1970
        let month = Int(value.dropFirst(5).prefix(2)) ?? 1
        let day = Int(value.dropFirst(8).prefix(2)) ?? 1
        let hour = Int(value.dropFirst(11).prefix(2)) ?? 0
        let minute = Int(value.dropFirst(14).prefix(2)) ?? 0
        return CivilDate(year: year, month: month, day: day).epochMs(atLocalMinute: hour * 60 + minute, timeZone: timeZone)
    }

    #if canImport(UIKit)
    /// Memutar sesuai EXIF, mengecilkan sisi terpanjang ke 1280 px, lalu JPEG kualitas 0.8 (0.6 bila masih besar).
    public static func compress(imageData: Data) throws -> Data {
        guard let image = UIImage(data: imageData), image.size.width > 0, image.size.height > 0 else {
            throw CloudIntegrationError.serverError("Gambar tidak dapat dibaca.")
        }
        let pixelWidth = Int((image.size.width * image.scale).rounded())
        let pixelHeight = Int((image.size.height * image.scale).rounded())
        let target = targetSize(width: pixelWidth, height: pixelHeight)
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        format.opaque = true
        let renderer = UIGraphicsImageRenderer(size: CGSize(width: target.width, height: target.height), format: format)
        let rendered = renderer.image { _ in
            image.draw(in: CGRect(x: 0, y: 0, width: target.width, height: target.height))
        }
        for quality in [0.8, 0.6] as [CGFloat] {
            if let jpeg = rendered.jpegData(compressionQuality: quality), jpeg.count <= maxBytes {
                return jpeg
            }
        }
        throw CloudIntegrationError.serverError("Gambar terlalu besar (maksimal 2 MB setelah dikompres).")
    }
    #endif
}
