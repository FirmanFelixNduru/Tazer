import Foundation

// MARK: - Public Build Config (injected via Info.plist / CI env, zero secrets in git)

public struct CloudConfig: Equatable, Sendable {
    public let supabaseURL: String
    public let supabasePublishableKey: String
    public let backendURL: String

    public init(supabaseURL: String, supabasePublishableKey: String, backendURL: String) {
        self.supabaseURL = supabaseURL.trimmingCharacters(in: .whitespacesAndNewlines).trimmingCharacters(in: CharacterSet(charactersIn: "/"))
        self.supabasePublishableKey = supabasePublishableKey.trimmingCharacters(in: .whitespacesAndNewlines)
        self.backendURL = backendURL.trimmingCharacters(in: .whitespacesAndNewlines).trimmingCharacters(in: CharacterSet(charactersIn: "/"))
    }

    public var isConfigured: Bool {
        supabaseURL.hasPrefix("https://") &&
            !supabasePublishableKey.isEmpty &&
            backendURL.hasPrefix("https://")
    }

    public static func fromMainBundle() -> CloudConfig {
        let info = Bundle.main.infoDictionary ?? [:]
        func clean(_ key: String) -> String {
            let v = (info[key] as? String) ?? ""
            return v.hasPrefix("$(") ? "" : v
        }
        return CloudConfig(
            supabaseURL: clean("TazerSupabaseURL"),
            supabasePublishableKey: clean("TazerSupabasePublishableKey"),
            backendURL: clean("TazerBackendURL")
        )
    }
}

// MARK: - Backend & Supabase DTOs (Exact Contract Parity with backend/src/handler.ts)

public struct CloudSessionTokens: Codable, Equatable, Sendable {
    public let accessToken: String
    public let refreshToken: String?
    public let uid: String
    public let email: String?

    public init(accessToken: String, refreshToken: String?, uid: String, email: String?) {
        self.accessToken = accessToken
        self.refreshToken = refreshToken
        self.uid = uid
        self.email = email
    }
}

public struct SubscriptionDTO: Codable, Equatable, Sendable {
    public let tier: SubscriptionTier
    public let monthlyLimit: Int
    public let remaining: Int
    public let resetsAt: String

    public init(tier: SubscriptionTier, monthlyLimit: Int, remaining: Int, resetsAt: String) {
        self.tier = tier
        self.monthlyLimit = monthlyLimit
        self.remaining = remaining
        self.resetsAt = resetsAt
    }
}

public struct AnalyzeTaskRequestDTO: Codable, Equatable, Sendable {
    public let title: String
    public let course: String
    public let description: String
    public let deadlineAt: String

    public init(title: String, course: String, description: String, deadlineAt: String) {
        self.title = title
        self.course = course
        self.description = description
        self.deadlineAt = deadlineAt
    }
}

public struct AnalyzeTaskResponseDTO: Codable, Equatable, Sendable {
    public let difficultyScore: Int
    public let estimatedMinutes: Int
    public let subtasks: [String]?

    public init(difficultyScore: Int, estimatedMinutes: Int, subtasks: [String]? = nil) {
        self.difficultyScore = difficultyScore
        self.estimatedMinutes = estimatedMinutes
        self.subtasks = subtasks
    }
}

public struct BackendErrorEnvelopeDTO: Codable, Equatable, Sendable {
    public struct Body: Codable, Equatable, Sendable {
        public let code: String
        public let message: String
    }
    public let error: Body
}

public struct SyncRowDTO: Equatable {
    public let kind: String
    public let rowId: String
    public let version: Int64
    public let writer: String
    public let payload: [String: Any]?

    public init(kind: String, rowId: String, version: Int64, writer: String, payload: [String: Any]?) {
        self.kind = kind
        self.rowId = rowId
        self.version = version
        self.writer = writer
        self.payload = payload
    }

    public static func == (lhs: SyncRowDTO, rhs: SyncRowDTO) -> Bool {
        lhs.kind == rhs.kind && lhs.rowId == rhs.rowId && lhs.version == rhs.version && lhs.writer == rhs.writer
    }

    public func wireDictionary() -> [String: Any] {
        [
            "kind": kind,
            "row_id": rowId,
            "version": version,
            "writer": writer,
            "payload": payload as Any? ?? NSNull(),
        ]
    }
}

public enum CloudIntegrationError: LocalizedError, Equatable {
    case notConfigured
    case invalidAuth
    case emailUnverified
    case proRequired
    case quotaExhausted
    case aiUnavailable
    case serverError(String)
    case networkUnavailable

    public var errorDescription: String? {
        switch self {
        case .notConfigured:
            return "Konfigurasi cloud belum aktif pada build ini. Tazer tetap berjalan penuh secara offline."
        case .invalidAuth:
            return "Sesi tidak valid atau kedaluwarsa. Silakan masuk kembali."
        case .emailUnverified:
            return "Verifikasi email diperlukan sebelum menggunakan akun cloud."
        case .proRequired:
            return "Analisis AI server memerlukan tier PRO. Gunakan analisis offline gratis."
        case .quotaExhausted:
            return "Kuota analisis AI bulanan habis."
        case .aiUnavailable:
            return "Layanan AI tidak tersedia saat ini. Gunakan analisis offline."
        case .serverError(let msg):
            return msg
        case .networkUnavailable:
            return "Tidak dapat terhubung ke server. Periksa koneksi internet."
        }
    }
}

// MARK: - GitHub Releases iOS Update Checker (never breaks Android /releases/latest)

public struct IOSReleaseUpdate: Equatable, Sendable {
    public let version: String
    public let tagName: String
    public let notes: String
    public let downloadURL: String?
    public let releasePageURL: String
}

public enum ReleaseUpdateChecker {
    public static let releasesListAPI = "https://api.github.com/repos/FirmanFelixNduru/Tazer/releases?per_page=15"
    public static let releasesPageFallback = "https://github.com/FirmanFelixNduru/Tazer/releases"

    /// Parses GitHub releases array, finding the newest non-draft release containing an `.ipa` asset (iOS pre-release `ios-v*` diterima).
    public static func parseIOSUpdate(releasesData: Data, currentVersion: String) -> IOSReleaseUpdate? {
        guard let list = try? JSONSerialization.jsonObject(with: releasesData) as? [[String: Any]] else {
            return nil
        }
        guard let current = parseSemVer(currentVersion) else { return nil }

        var best: (ver: (Int, Int, Int), update: IOSReleaseUpdate)? = nil
        for release in list {
            if (release["draft"] as? Bool) == true { continue }
            guard let tag = release["tag_name"] as? String else { continue }
            // Rilis iOS memang pre-release (agar `releases/latest` Android tetap utuh); pre-release lain diabaikan.
            if (release["prerelease"] as? Bool) == true && !tag.hasPrefix("ios-v") { continue }
            let cleanVer = tag.hasPrefix("ios-v") ? String(tag.dropFirst(5))
                : tag.hasPrefix("v") ? String(tag.dropFirst(1))
                : tag
            guard let ver = parseSemVer(cleanVer) else { continue }

            let assets = (release["assets"] as? [[String: Any]]) ?? []
            let ipaAsset = assets.first { item in
                let name = (item["name"] as? String) ?? ""
                let state = (item["state"] as? String) ?? ""
                return name.lowercased().hasSuffix(".ipa") && state == "uploaded"
            }
            guard let ipaAsset else { continue }
            guard compareSemVer(ver, current) > 0 else { continue }

            let update = IOSReleaseUpdate(
                version: cleanVer,
                tagName: tag,
                notes: String(((release["body"] as? String) ?? "").trimmingCharacters(in: .whitespacesAndNewlines).prefix(2000)),
                downloadURL: ipaAsset["browser_download_url"] as? String,
                releasePageURL: (release["html_url"] as? String) ?? releasesPageFallback
            )
            if best == nil || compareSemVer(ver, best!.ver) > 0 {
                best = (ver, update)
            }
        }
        return best?.update
    }

    public static func parseSemVer(_ value: String) -> (Int, Int, Int)? {
        let core = value.split(separator: "-", maxSplits: 1).first.map(String.init) ?? value
        let parts = core.split(separator: ".")
        guard parts.count == 3,
              let major = Int(parts[0]),
              let minor = Int(parts[1]),
              let patch = Int(parts[2]),
              major >= 0, minor >= 0, patch >= 0 else { return nil }
        return (major, minor, patch)
    }

    public static func compareSemVer(_ a: (Int, Int, Int), _ b: (Int, Int, Int)) -> Int {
        if a.0 != b.0 { return a.0 < b.0 ? -1 : 1 }
        if a.1 != b.1 { return a.1 < b.1 ? -1 : 1 }
        if a.2 != b.2 { return a.2 < b.2 ? -1 : 1 }
        return 0
    }

    public static func checkLatest(currentVersion: String) async throws -> IOSReleaseUpdate? {
        guard let url = URL(string: releasesListAPI) else { return nil }
        var req = URLRequest(url: url)
        req.timeoutInterval = 10
        req.setValue("application/vnd.github+json", forHTTPHeaderField: "Accept")
        req.setValue("Tazer-iOS/\(currentVersion)", forHTTPHeaderField: "User-Agent")
        let (data, response) = try await URLSession.shared.data(for: req)
        guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
            throw CloudIntegrationError.networkUnavailable
        }
        return parseIOSUpdate(releasesData: data, currentVersion: currentVersion)
    }
}

// MARK: - Cloud Client (Supabase Auth + tazer-db Sync + Cloudflare Workers)

public final class CloudClient {
    public let config: CloudConfig
    private let session: URLSession
    private let tokenKey = "supabase_session_v1"

    public init(config: CloudConfig = .fromMainBundle(), session: URLSession = .shared) {
        self.config = config
        self.session = session
    }

    public func loadSavedTokens() -> CloudSessionTokens? {
        guard let raw = KeychainVault.read(account: tokenKey),
              let data = raw.data(using: .utf8) else { return nil }
        return try? JSONDecoder().decode(CloudSessionTokens.self, from: data)
    }

    public func saveTokens(_ tokens: CloudSessionTokens) {
        if let data = try? JSONEncoder().encode(tokens),
           let str = String(data: data, encoding: .utf8) {
            KeychainVault.save(str, account: tokenKey)
        }
    }

    public func clearTokens() {
        KeychainVault.delete(account: tokenKey)
    }

    public func signIn(email: String, password: String) async throws -> CloudSessionTokens {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.supabaseURL)/auth/v1/token?grant_type=password") else {
            throw CloudIntegrationError.notConfigured
        }
        let body = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines),
            "password": password,
        ])
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "apikey": config.supabasePublishableKey,
            "Content-Type": "application/json",
        ], body: body)
        guard (200...299).contains(http.statusCode),
              let tokens = Self.parseAuthResponse(data, fallbackEmail: email) else {
            throw CloudIntegrationError.invalidAuth
        }
        saveTokens(tokens)
        return tokens
    }

    /// Mem-parse respons `/auth/v1/token` (password maupun refresh_token).
    public static func parseAuthResponse(_ data: Data, fallbackEmail: String?) -> CloudSessionTokens? {
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let access = json["access_token"] as? String, !access.isEmpty,
              let user = json["user"] as? [String: Any],
              let uid = user["id"] as? String, !uid.isEmpty else { return nil }
        return CloudSessionTokens(
            accessToken: access,
            refreshToken: json["refresh_token"] as? String,
            uid: uid,
            email: (user["email"] as? String) ?? fallbackEmail
        )
    }

    /// Refresh satu kali saat 401 (sama seperti Android).
    public func refreshSession(_ tokens: CloudSessionTokens) async throws -> CloudSessionTokens {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let refresh = tokens.refreshToken, !refresh.isEmpty,
              let url = URL(string: "\(config.supabaseURL)/auth/v1/token?grant_type=refresh_token") else {
            throw CloudIntegrationError.invalidAuth
        }
        let body = try JSONSerialization.data(withJSONObject: ["refresh_token": refresh])
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "apikey": config.supabasePublishableKey,
            "Content-Type": "application/json",
        ], body: body)
        guard (200...299).contains(http.statusCode),
              let fresh = Self.parseAuthResponse(data, fallbackEmail: tokens.email),
              fresh.uid == tokens.uid else {
            throw CloudIntegrationError.invalidAuth
        }
        saveTokens(fresh)
        return fresh
    }

    public func signUp(email: String, password: String) async throws {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.supabaseURL)/auth/v1/signup") else {
            throw CloudIntegrationError.notConfigured
        }
        let body = try JSONSerialization.data(withJSONObject: [
            "email": email.trimmingCharacters(in: .whitespacesAndNewlines),
            "password": password,
        ])
        let (_, http) = try await send(url: url, method: "POST", headers: [
            "apikey": config.supabasePublishableKey,
            "Content-Type": "application/json",
        ], body: body)
        guard (200...299).contains(http.statusCode) else {
            throw CloudIntegrationError.serverError("Pendaftaran ditolak. Periksa email dan kata sandi (minimal 6 karakter).")
        }
    }

    public func fetchSubscription(accessToken: String) async throws -> SubscriptionDTO {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.backendURL)/subscription") else {
            throw CloudIntegrationError.notConfigured
        }
        let (data, http) = try await send(url: url, method: "GET", headers: [
            "Authorization": "Bearer \(accessToken)",
        ], body: nil)
        try validateBackendStatus(http.statusCode, data: data)
        return try JSONDecoder().decode(SubscriptionDTO.self, from: data)
    }

    public func analyzeTask(accessToken: String, input: AnalyzeTaskRequestDTO) async throws -> AnalyzeTaskResponseDTO {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.backendURL)/analyze-task") else {
            throw CloudIntegrationError.notConfigured
        }
        let body = try JSONEncoder().encode(input)
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "Authorization": "Bearer \(accessToken)",
            "Content-Type": "application/json",
            "X-Tazer-Analysis-Subtasks": "1",
        ], body: body)
        try validateBackendStatus(http.statusCode, data: data)
        return try JSONDecoder().decode(AnalyzeTaskResponseDTO.self, from: data)
    }

    public func extractTaskImage(accessToken: String, jpeg: Data, localDate: String, timeZone: String) async throws -> ImageExtraction {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.backendURL)/extract-task-image") else {
            throw CloudIntegrationError.notConfigured
        }
        let body = try ImageScan.requestBody(jpeg: jpeg, localDate: localDate, timeZone: timeZone)
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "Authorization": "Bearer \(accessToken)",
            "Content-Type": "application/json",
        ], body: body, timeout: 30)
        try validateBackendStatus(http.statusCode, data: data)
        return try ImageScan.parseExtraction(data)
    }

    public func syncPush(accessToken: String, rows: [SyncRowDTO]) async throws -> Int {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.supabaseURL)/rest/v1/rpc/tazer_sync_push") else {
            throw CloudIntegrationError.notConfigured
        }
        let payload: [String: Any] = ["p_rows": rows.map { $0.wireDictionary() }]
        let body = try JSONSerialization.data(withJSONObject: payload)
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "apikey": config.supabasePublishableKey,
            "Authorization": "Bearer \(accessToken)",
            "Content-Type": "application/json",
        ], body: body)
        guard (200...299).contains(http.statusCode) else {
            if http.statusCode == 401 { throw CloudIntegrationError.invalidAuth }
            throw CloudIntegrationError.serverError("Sinkronisasi gagal (HTTP \(http.statusCode)).")
        }
        if let str = String(data: data, encoding: .utf8)?.trimmingCharacters(in: .whitespacesAndNewlines),
           let count = Int(str) {
            return count
        }
        return rows.count
    }

    public func syncPull(accessToken: String, after cursor: Int64, limit: Int = 24) async throws -> [[String: Any]] {
        guard config.isConfigured else { throw CloudIntegrationError.notConfigured }
        guard let url = URL(string: "\(config.supabaseURL)/rest/v1/rpc/tazer_sync_pull") else {
            throw CloudIntegrationError.notConfigured
        }
        let body = try JSONSerialization.data(withJSONObject: ["p_after": cursor, "p_limit": limit])
        let (data, http) = try await send(url: url, method: "POST", headers: [
            "apikey": config.supabasePublishableKey,
            "Authorization": "Bearer \(accessToken)",
            "Content-Type": "application/json",
        ], body: body)
        guard (200...299).contains(http.statusCode) else {
            if http.statusCode == 401 { throw CloudIntegrationError.invalidAuth }
            throw CloudIntegrationError.serverError("Gagal menarik data sinkronisasi (HTTP \(http.statusCode)).")
        }
        return (try? JSONSerialization.jsonObject(with: data) as? [[String: Any]]) ?? []
    }

    private func send(url: URL, method: String, headers: [String: String], body: Data?, timeout: TimeInterval = 12) async throws -> (Data, HTTPURLResponse) {
        var req = URLRequest(url: url)
        req.httpMethod = method
        req.timeoutInterval = timeout
        req.setValue("application/json", forHTTPHeaderField: "Accept")
        req.setValue("no-store", forHTTPHeaderField: "Cache-Control")
        for (k, v) in headers { req.setValue(v, forHTTPHeaderField: k) }
        req.httpBody = body
        do {
            let (data, resp) = try await session.data(for: req)
            guard let http = resp as? HTTPURLResponse else {
                throw CloudIntegrationError.networkUnavailable
            }
            return (data, http)
        } catch let err as CloudIntegrationError {
            throw err
        } catch {
            throw CloudIntegrationError.networkUnavailable
        }
    }

    private func validateBackendStatus(_ status: Int, data: Data) throws {
        if status == 200 { return }
        if status == 401 { throw CloudIntegrationError.invalidAuth }
        if let env = try? JSONDecoder().decode(BackendErrorEnvelopeDTO.self, from: data) {
            switch env.error.code {
            case "EMAIL_UNVERIFIED": throw CloudIntegrationError.emailUnverified
            case "PRO_REQUIRED": throw CloudIntegrationError.proRequired
            case "QUOTA_EXHAUSTED": throw CloudIntegrationError.quotaExhausted
            case "AI_UNAVAILABLE": throw CloudIntegrationError.aiUnavailable
            default: throw CloudIntegrationError.serverError(env.error.message)
            }
        }
        throw CloudIntegrationError.serverError("Respons server tidak valid (HTTP \(status)).")
    }
}
