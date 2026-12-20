import XCTest
@testable import Tazer

private final class StubURLProtocol: URLProtocol {
    static var handler: ((URLRequest, Data?) -> (Int, Data))?
    static var captured: [(request: URLRequest, body: Data?)] = []

    override class func canInit(with request: URLRequest) -> Bool { true }
    override class func canonicalRequest(for request: URLRequest) -> URLRequest { request }

    override func startLoading() {
        var body = request.httpBody
        if body == nil, let stream = request.httpBodyStream {
            stream.open()
            var data = Data()
            var buffer = [UInt8](repeating: 0, count: 4096)
            while stream.hasBytesAvailable {
                let n = stream.read(&buffer, maxLength: buffer.count)
                if n <= 0 { break }
                data.append(buffer, count: n)
            }
            stream.close()
            body = data
        }
        StubURLProtocol.captured.append((request, body))
        let (status, payload) = StubURLProtocol.handler?(request, body) ?? (500, Data())
        let response = HTTPURLResponse(url: request.url!, statusCode: status, httpVersion: nil, headerFields: nil)!
        client?.urlProtocol(self, didReceive: response, cacheStoragePolicy: .notAllowed)
        client?.urlProtocol(self, didLoad: payload)
        client?.urlProtocolDidFinishLoading(self)
    }

    override func stopLoading() {}
}

/// Memastikan klien iOS memakai endpoint, header, dan body yang sama dengan backend/ dan Android.
final class CloudClientContractTests: XCTestCase {
    private let config = CloudConfig(
        supabaseURL: "https://example.supabase.co/",
        supabasePublishableKey: "sb_publishable_test",
        backendURL: "https://tazer.example.workers.dev"
    )

    private func makeClient() -> CloudClient {
        let cfg = URLSessionConfiguration.ephemeral
        cfg.protocolClasses = [StubURLProtocol.self]
        return CloudClient(config: config, session: URLSession(configuration: cfg))
    }

    override func setUp() {
        StubURLProtocol.captured = []
        StubURLProtocol.handler = nil
    }

    func testSyncPushUsesRpcWithPRowsAndReturnsAcceptedCount() async throws {
        StubURLProtocol.handler = { _, _ in (200, Data("2".utf8)) }
        let writer = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb"
        let rows = [
            SyncRowDTO(kind: "tasks", rowId: "11111111-1111-4111-8111-111111111111", version: 3, writer: writer, payload: ["title": "A"]),
            SyncRowDTO(kind: "subtasks", rowId: "22222222-2222-4222-8222-222222222222", version: 2, writer: writer, payload: nil),
        ]
        let accepted = try await makeClient().syncPush(accessToken: "jwt-token", rows: rows)
        XCTAssertEqual(accepted, 2)

        let call = try XCTUnwrap(StubURLProtocol.captured.first)
        XCTAssertEqual(call.request.url?.absoluteString, "https://example.supabase.co/rest/v1/rpc/tazer_sync_push")
        XCTAssertEqual(call.request.httpMethod, "POST")
        XCTAssertEqual(call.request.value(forHTTPHeaderField: "apikey"), "sb_publishable_test")
        XCTAssertEqual(call.request.value(forHTTPHeaderField: "Authorization"), "Bearer jwt-token")
        let bodyData = try XCTUnwrap(call.body)
        let body = try XCTUnwrap(try JSONSerialization.jsonObject(with: bodyData) as? [String: Any])
        let sent = try XCTUnwrap(body["p_rows"] as? [[String: Any]])
        XCTAssertEqual(sent.count, 2)
        XCTAssertEqual(Set(sent[0].keys), ["kind", "row_id", "version", "writer", "payload"])
        XCTAssertEqual(sent[0]["version"] as? Int, 3)
        XCTAssertTrue(sent[1]["payload"] is NSNull)
    }

    func testSyncPullSendsCursorAndLimitAndDecodesFeed() async throws {
        let feed = #"[{"change_id":7,"kind":"tasks","row_id":"11111111-1111-4111-8111-111111111111","version":2,"writer":"bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb","payload":null,"deleted_at":"2026-12-01T00:00:00Z"}]"#
        StubURLProtocol.handler = { _, _ in (200, Data(feed.utf8)) }
        let rows = try await makeClient().syncPull(accessToken: "jwt", after: 5, limit: 24)
        XCTAssertEqual(rows.count, 1)
        let change = try SyncEngine.parse(rows[0])
        XCTAssertEqual(change.changeId, 7)
        XCTAssertNil(change.payload)

        let call = try XCTUnwrap(StubURLProtocol.captured.first)
        XCTAssertEqual(call.request.url?.path, "/rest/v1/rpc/tazer_sync_pull")
        let bodyData = try XCTUnwrap(call.body)
        let body = try XCTUnwrap(try JSONSerialization.jsonObject(with: bodyData) as? [String: Any])
        XCTAssertEqual(body["p_after"] as? Int, 5)
        XCTAssertEqual(body["p_limit"] as? Int, 24)
    }

    func testSyncPush401MapsToInvalidAuth() async {
        StubURLProtocol.handler = { _, _ in (401, Data()) }
        do {
            _ = try await makeClient().syncPush(accessToken: "x", rows: [])
            XCTFail("expected error")
        } catch {
            XCTAssertEqual(error as? CloudIntegrationError, .invalidAuth)
        }
    }

    func testAnalyzeTaskRequestsSubtasksHeaderAndMapsQuotaErrors() async throws {
        StubURLProtocol.handler = { _, _ in (200, Data(#"{"difficultyScore":4,"estimatedMinutes":150,"subtasks":["A","B","C"]}"#.utf8)) }
        let input = AnalyzeTaskRequestDTO(title: "T", course: "C", description: "", deadlineAt: "2026-12-25T10:00:00Z")
        let result = try await makeClient().analyzeTask(accessToken: "jwt", input: input)
        XCTAssertEqual(result.estimatedMinutes, 150)
        let call = try XCTUnwrap(StubURLProtocol.captured.first)
        XCTAssertEqual(call.request.url?.absoluteString, "https://tazer.example.workers.dev/analyze-task")
        XCTAssertEqual(call.request.value(forHTTPHeaderField: "X-Tazer-Analysis-Subtasks"), "1")

        StubURLProtocol.handler = { _, _ in (429, Data(#"{"error":{"code":"QUOTA_EXHAUSTED","message":"habis"}}"#.utf8)) }
        do {
            _ = try await makeClient().analyzeTask(accessToken: "jwt", input: input)
            XCTFail("expected error")
        } catch {
            XCTAssertEqual(error as? CloudIntegrationError, .quotaExhausted)
        }
        StubURLProtocol.handler = { _, _ in (403, Data(#"{"error":{"code":"PRO_REQUIRED","message":"x"}}"#.utf8)) }
        do {
            _ = try await makeClient().analyzeTask(accessToken: "jwt", input: input)
            XCTFail("expected error")
        } catch {
            XCTAssertEqual(error as? CloudIntegrationError, .proRequired)
        }
    }

    func testExtractTaskImageBodyHasExactlyFourFieldsAndParsesResponse() async throws {
        let response = #"{"title":"Tugas 3","course":"PWL","description":"Buat to-do","deadlineIso":"2026-12-04T23:00","difficultyScore":3,"estimatedMinutes":180,"subtasks":["Rancang","Implementasi","Kumpulkan"],"warnings":[]}"#
        StubURLProtocol.handler = { _, _ in (200, Data(response.utf8)) }
        let jpeg = Data([0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x10])
        let result = try await makeClient().extractTaskImage(accessToken: "jwt", jpeg: jpeg, localDate: "2026-12-21", timeZone: "Asia/Jakarta")
        XCTAssertEqual(result.title, "Tugas 3")
        XCTAssertEqual(result.deadlineLocal, "2026-12-04T23:00")
        XCTAssertEqual(result.subtasks.count, 3)

        let call = try XCTUnwrap(StubURLProtocol.captured.first)
        XCTAssertEqual(call.request.url?.path, "/extract-task-image")
        let bodyData = try XCTUnwrap(call.body)
        let body = try XCTUnwrap(try JSONSerialization.jsonObject(with: bodyData) as? [String: Any])
        XCTAssertEqual(Set(body.keys), ["mimeType", "imageBase64", "localDate", "timeZone"])
        XCTAssertEqual(body["mimeType"] as? String, "image/jpeg")
        XCTAssertEqual(body["imageBase64"] as? String, jpeg.base64EncodedString())
    }

    func testRefreshSessionKeepsUidAndRejectsDifferentAccount() async throws {
        let uid = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa"
        let old = CloudSessionTokens(accessToken: "old", refreshToken: "r1", uid: uid, email: "a@b.c")
        StubURLProtocol.handler = { _, _ in
            (200, Data(#"{"access_token":"new","refresh_token":"r2","user":{"id":"aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa","email":"a@b.c"}}"#.utf8))
        }
        let fresh = try await makeClient().refreshSession(old)
        XCTAssertEqual(fresh.accessToken, "new")
        XCTAssertEqual(fresh.refreshToken, "r2")
        let call = try XCTUnwrap(StubURLProtocol.captured.first)
        XCTAssertEqual(call.request.url?.absoluteString, "https://example.supabase.co/auth/v1/token?grant_type=refresh_token")

        StubURLProtocol.handler = { _, _ in
            (200, Data(#"{"access_token":"new","user":{"id":"dddddddd-dddd-4ddd-8ddd-dddddddddddd"}}"#.utf8))
        }
        do {
            _ = try await makeClient().refreshSession(old)
            XCTFail("expected error")
        } catch {
            XCTAssertEqual(error as? CloudIntegrationError, .invalidAuth)
        }
    }

    func testAuthResponseParsing() {
        let ok = CloudClient.parseAuthResponse(Data(#"{"access_token":"t","refresh_token":"r","user":{"id":"u","email":"x@y.z"}}"#.utf8), fallbackEmail: nil)
        XCTAssertEqual(ok, CloudSessionTokens(accessToken: "t", refreshToken: "r", uid: "u", email: "x@y.z"))
        XCTAssertNil(CloudClient.parseAuthResponse(Data(#"{"access_token":"t"}"#.utf8), fallbackEmail: nil))
    }

    func testNotConfiguredBuildNeverCallsNetwork() async {
        let blank = CloudConfig(supabaseURL: "", supabasePublishableKey: "", backendURL: "")
        let cfg = URLSessionConfiguration.ephemeral
        cfg.protocolClasses = [StubURLProtocol.self]
        let client = CloudClient(config: blank, session: URLSession(configuration: cfg))
        do {
            _ = try await client.syncPull(accessToken: "x", after: 0)
            XCTFail("expected error")
        } catch {
            XCTAssertEqual(error as? CloudIntegrationError, .notConfigured)
        }
        XCTAssertTrue(StubURLProtocol.captured.isEmpty)
    }
}
