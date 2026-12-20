#!/usr/bin/env python3
"""Tes unit untuk generate_altstore_source.py dan scan_ipa_secrets.py (jalankan: python3 -m unittest -v ios/scripts/test_ios_scripts.py)."""
from __future__ import annotations

import json
import plistlib
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import generate_altstore_source as alt  # noqa: E402
import scan_ipa_secrets as scan  # noqa: E402


def make_ipa(path: Path, *, plist: dict | None = None, binary: bytes = b"\x00\x01 harmless strings only \x00", extra: dict | None = None) -> Path:
    info = {"CFBundleIdentifier": alt.BUNDLE_ID, "CFBundleShortVersionString": "2.0.4",
            "TazerSupabaseURL": "https://example.supabase.co", "TazerSupabasePublishableKey": "sb_publishable_abc123",
            "TazerBackendURL": "https://tazer.example.workers.dev"}
    info.update(plist or {})
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("Payload/Tazer.app/Info.plist", plistlib.dumps(info))
        archive.writestr("Payload/Tazer.app/Tazer", binary)
        for name, data in (extra or {}).items():
            archive.writestr(name, data)
    return path


class AltStoreSourceTests(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.dir = Path(self.tmp.name)
        self.ipa = make_ipa(self.dir / "Tazer-iOS-v2.0.4.ipa")
        self.notes = self.dir / "notes.md"
        self.notes.write_text("Catatan rilis 2.0.4", encoding="utf-8")

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def generate(self, version: str, ipa: Path, existing: Path | None, out: Path, build: str = "21") -> int:
        argv = ["generate", "--ipa", str(ipa), "--version", version, "--build", build, "--tag", f"ios-v{version}",
                "--date", "2026-12-21", "--notes-file", str(self.notes), "--output", str(out)]
        if existing:
            argv += ["--existing", str(existing)]
        return alt.main(argv)

    def test_generate_is_valid_deterministic_and_matches_ipa(self) -> None:
        out1, out2 = self.dir / "a.json", self.dir / "b.json"
        self.assertEqual(self.generate("2.0.4", self.ipa, None, out1), 0)
        self.assertEqual(self.generate("2.0.4", self.ipa, None, out2), 0)
        self.assertEqual(out1.read_text(encoding="utf-8"), out2.read_text(encoding="utf-8"))
        source = json.loads(out1.read_text(encoding="utf-8"))
        app = source["apps"][0]
        latest = app["versions"][0]
        self.assertEqual(app["bundleIdentifier"], "com.tazer.taskorganizer")
        self.assertEqual(latest["size"], self.ipa.stat().st_size)
        self.assertEqual(latest["minOSVersion"], "16.0")
        self.assertEqual(latest["downloadURL"],
                         "https://github.com/FirmanFelixNduru/Tazer/releases/download/ios-v2.0.4/Tazer-iOS-v2.0.4.ipa")
        self.assertEqual(app["appPermissions"], {"entitlements": [], "privacy": {}})
        self.assertEqual(alt.validate_source(source, self.ipa), [])

    def test_newest_version_stays_first_and_same_version_is_replaced(self) -> None:
        out = self.dir / "src.json"
        old_ipa = make_ipa(self.dir / "Tazer-iOS-v2.0.3.ipa", binary=b"older build bytes")
        self.assertEqual(self.generate("2.0.3", old_ipa, None, out, build="20"), 0)
        self.assertEqual(self.generate("2.0.4", self.ipa, out, out), 0)
        self.assertEqual(self.generate("2.0.4", self.ipa, out, out), 0)  # idempoten
        versions = json.loads(out.read_text(encoding="utf-8"))["apps"][0]["versions"]
        self.assertEqual([v["version"] for v in versions], ["2.0.4", "2.0.3"])

    def test_validation_catches_bad_size_order_url_and_entitlements(self) -> None:
        out = self.dir / "src.json"
        self.assertEqual(self.generate("2.0.4", self.ipa, None, out), 0)
        good = json.loads(out.read_text(encoding="utf-8"))

        bad_size = json.loads(json.dumps(good))
        bad_size["apps"][0]["versions"][0]["size"] += 1
        self.assertTrue(any("size" in e for e in alt.validate_source(bad_size, self.ipa)))

        bad_url = json.loads(json.dumps(good))
        bad_url["apps"][0]["versions"][0]["downloadURL"] = "http://example.com/a.zip"
        self.assertTrue(any("downloadURL" in e for e in alt.validate_source(bad_url)))

        unordered = json.loads(json.dumps(good))
        older = json.loads(json.dumps(unordered["apps"][0]["versions"][0]))
        older["version"] = "2.0.5"
        older["downloadURL"] = older["downloadURL"].replace("2.0.4", "2.0.5")
        unordered["apps"][0]["versions"].append(older)
        self.assertTrue(any("berurutan" in e for e in alt.validate_source(unordered)))

        perms = json.loads(json.dumps(good))
        perms["apps"][0]["appPermissions"]["entitlements"] = ["com.apple.developer.icloud-services"]
        self.assertTrue(any("entitlement" in e for e in alt.validate_source(perms)))

        wrong_bundle = json.loads(json.dumps(good))
        wrong_bundle["apps"][0]["bundleIdentifier"] = "com.example.other"
        self.assertTrue(any("bundleIdentifier" in e for e in alt.validate_source(wrong_bundle)))

    def test_committed_source_if_present_is_valid(self) -> None:
        committed = Path(__file__).resolve().parents[2] / "docs" / "altstore-source.json"
        if not committed.exists():
            self.skipTest("docs/altstore-source.json belum terbit")
        source = json.loads(committed.read_text(encoding="utf-8"))
        self.assertEqual(alt.validate_source(source), [])


class SecretScanTests(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.dir = Path(self.tmp.name)

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def test_clean_ipa_passes(self) -> None:
        findings, scanned = scan.scan_ipa(make_ipa(self.dir / "ok.ipa"))
        self.assertEqual(findings, [])
        self.assertGreaterEqual(scanned, 2)

    def test_detects_secrets_in_binary_strings(self) -> None:
        fakes = {
            "sb_secret": b"xx sb_" + b"secret_" + b"A" * 24,
            "service_role": b"role is service" + b"_role here",
            "google": b"key AIza" + b"Sy" + b"B" * 30,
            "groq": b"gsk" + b"_" + b"C" * 30,
            "pem": b"-----BEGIN " + b"PRIVATE KEY-----",
            "github": b"ghp" + b"_" + b"D" * 36,
        }
        for label, blob in fakes.items():
            with self.subTest(label):
                ipa = make_ipa(self.dir / f"{label}.ipa", binary=b"\x00" * 4 + blob + b"\x00")
                findings, _ = scan.scan_ipa(ipa)
                self.assertTrue(findings, f"{label} tidak terdeteksi")

    def test_service_role_jwt_is_flagged_but_anon_jwt_is_allowed(self) -> None:
        import base64

        def jwt(role: str) -> str:
            enc = lambda obj: base64.urlsafe_b64encode(json.dumps(obj).encode()).decode().rstrip("=")  # noqa: E731
            return f"{enc({'alg': 'HS256'})}.{enc({'role': role, 'iss': 'supabase'})}.{'s' * 20}"

        anon = make_ipa(self.dir / "anon.ipa", plist={"TazerSupabasePublishableKey": jwt("anon")})
        self.assertEqual(scan.scan_ipa(anon)[0], [])
        bad = make_ipa(self.dir / "svc.ipa", plist={"TazerSupabasePublishableKey": jwt("service" + "_role")})
        self.assertTrue(scan.scan_ipa(bad)[0])

    def test_plist_public_config_must_be_https_url_and_publishable_key(self) -> None:
        bad_url = make_ipa(self.dir / "u.ipa", plist={"TazerBackendURL": "http://insecure.example"})
        self.assertTrue(scan.scan_ipa(bad_url)[0])
        bad_key = make_ipa(self.dir / "k.ipa", plist={"TazerSupabasePublishableKey": "rahasia-biasa"})
        self.assertTrue(scan.scan_ipa(bad_key)[0])
        blank = make_ipa(self.dir / "b.ipa", plist={"TazerSupabaseURL": "", "TazerSupabasePublishableKey": "", "TazerBackendURL": ""})
        self.assertEqual(scan.scan_ipa(blank)[0], [])

    def test_provisioning_profile_and_entitlements_files_are_rejected(self) -> None:
        ipa = make_ipa(self.dir / "p.ipa", extra={"Payload/Tazer.app/embedded.mobileprovision": b"x"})
        self.assertTrue(scan.scan_ipa(ipa)[0])

    def test_repository_ios_sources_are_clean(self) -> None:
        root = Path(__file__).resolve().parents[1]
        findings, scanned = scan.scan_sources(root)
        self.assertEqual(findings, [])
        self.assertGreater(scanned, 10)


if __name__ == "__main__":
    unittest.main(verbosity=2)
