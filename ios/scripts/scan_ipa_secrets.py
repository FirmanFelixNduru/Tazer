#!/usr/bin/env python3
"""Secret scan untuk isi paket `.ipa` Tazer (Info.plist, resources, dan string pada binary Mach-O).

Gagal (exit 1) bila menemukan secret/private key/service_role/token. Yang diizinkan hanya konfigurasi publik
yang memang disengaja: URL https Supabase/Workers dan publishable key (`sb_publishable_…` atau JWT anon).

  scan_ipa_secrets.py --ipa build/Tazer-iOS-v2.0.4.ipa [--sources ios]
"""
from __future__ import annotations

import argparse
import base64
import json
import plistlib
import re
import sys
import zipfile
from pathlib import Path

PATTERNS: list[tuple[str, re.Pattern[str]]] = [
    ("Supabase secret key", re.compile(r"sb_secret_[A-Za-z0-9_-]{10,}")),
    ("service_role", re.compile(r"service_role")),
    ("Google API key", re.compile(r"AIzaSy[A-Za-z0-9_-]{20,}")),
    ("Groq key", re.compile(r"gsk_[A-Za-z0-9_-]{20,}")),
    ("Private key block", re.compile(r"-----BEGIN (?:RSA |EC |DSA |OPENSSH |ENCRYPTED |PGP )?PRIVATE KEY")),
    ("GitHub token", re.compile(r"\b(?:ghp|gho|ghu|ghs|ghr)_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{30,}")),
    ("AWS access key", re.compile(r"\b(?:AKIA|ASIA)[0-9A-Z]{16}\b")),
    ("Slack token", re.compile(r"xox[baprs]-[A-Za-z0-9-]{10,}")),
    ("OpenAI-style key", re.compile(r"\bsk-[A-Za-z0-9]{32,}")),
    ("Cloudflare/API bearer", re.compile(r"(?i)authorization\s*[:=]\s*bearer\s+[A-Za-z0-9._-]{20,}")),
    ("Hard-coded password assignment", re.compile(r"(?i)\b(?:password|passwd|secret|api[_-]?key)\b\s*[:=]\s*[\"'][^\"'\s]{12,}[\"']")),
]
JWT = re.compile(r"eyJ[A-Za-z0-9_-]{10,}\.(eyJ[A-Za-z0-9_-]{10,})\.[A-Za-z0-9_-]{10,}")
PRINTABLE = re.compile(rb"[\x20-\x7e]{8,}")
SKIP_SUFFIXES = {".wav", ".png", ".car", ".jpg", ".jpeg"}
PUBLIC_PLIST_KEYS = {
    "TazerSupabaseURL": re.compile(r"^(https://[A-Za-z0-9.-]+(/[^\s]*)?)?$"),
    "TazerBackendURL": re.compile(r"^(https://[A-Za-z0-9.-]+(/[^\s]*)?)?$"),
    "TazerSupabasePublishableKey": re.compile(r"^(sb_publishable_[A-Za-z0-9_-]+|eyJ[A-Za-z0-9_.-]+)?$"),
}


def jwt_role(token_payload: str) -> str | None:
    padded = token_payload + "=" * (-len(token_payload) % 4)
    try:
        return json.loads(base64.urlsafe_b64decode(padded)).get("role")
    except Exception:  # noqa: BLE001
        return None


def scan_text(label: str, text: str) -> list[str]:
    findings: list[str] = []
    for name, pattern in PATTERNS:
        if pattern.search(text):
            findings.append(f"{label}: {name}")
    for match in JWT.finditer(text):
        role = jwt_role(match.group(1))
        if role != "anon":
            findings.append(f"{label}: JWT dengan role {role!r} (hanya role anon/publishable yang diizinkan)")
    return findings


def scan_bytes(label: str, data: bytes) -> list[str]:
    # Gabungkan baris string cetak agar pola lintas-baris tetap terdeteksi.
    strings = "\n".join(m.group(0).decode("ascii", "ignore") for m in PRINTABLE.finditer(data))
    return scan_text(label, strings)


def scan_ipa(ipa: Path) -> tuple[list[str], int]:
    findings: list[str] = []
    scanned = 0
    with zipfile.ZipFile(ipa) as archive:
        names = archive.namelist()
        if "Payload/Tazer.app/Info.plist" not in names:
            findings.append("IPA: Payload/Tazer.app/Info.plist tidak ada")
        for name in names:
            if name.endswith("/"):
                continue
            lower = name.lower()
            if lower.endswith(".mobileprovision") or lower.endswith(".entitlements") or lower.endswith(".p12") or lower.endswith(".pem"):
                findings.append(f"{name}: berkas kredensial/provisioning tidak boleh ada di IPA")
                continue
            data = archive.read(name)
            scanned += 1
            if name == "Payload/Tazer.app/Info.plist":
                plist = plistlib.loads(data)
                for key, allowed in PUBLIC_PLIST_KEYS.items():
                    value = str(plist.get(key, ""))
                    if not allowed.match(value):
                        findings.append(f"Info.plist: nilai {key} bukan konfigurasi publik yang diizinkan")
                findings += scan_text("Info.plist", json.dumps(plist, default=str))
                continue
            if Path(lower).suffix in SKIP_SUFFIXES:
                continue
            findings += scan_bytes(name, data)
    return findings, scanned


def scan_sources(root: Path) -> tuple[list[str], int]:
    findings: list[str] = []
    scanned = 0
    for path in root.rglob("*"):
        if not path.is_file() or "build" in path.parts or path.suffix in SKIP_SUFFIXES or path.suffix == ".pyc":
            continue
        # Tes dan skrip scanner sendiri memuat pola secret sintetis secara sengaja.
        if path.name in {"scan_ipa_secrets.py", "test_ios_scripts.py"}:
            continue
        scanned += 1
        findings += scan_text(str(path), path.read_text(encoding="utf-8", errors="ignore"))
    return findings, scanned


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--ipa", type=Path)
    parser.add_argument("--sources", type=Path)
    args = parser.parse_args(argv)
    if not args.ipa and not args.sources:
        parser.error("berikan --ipa dan/atau --sources")
    total: list[str] = []
    if args.sources:
        found, count = scan_sources(args.sources)
        print(f"sumber: {count} berkas dipindai, {len(found)} temuan")
        total += found
    if args.ipa:
        found, count = scan_ipa(args.ipa)
        print(f"ipa: {count} entri dipindai (Info.plist, resources, string binary), {len(found)} temuan")
        total += found
    for finding in total:
        print(f"TEMUAN: {finding}", file=sys.stderr)
    if total:
        return 1
    print("SECRET SCAN BERSIH: 0 temuan")
    return 0


if __name__ == "__main__":
    sys.exit(main())
