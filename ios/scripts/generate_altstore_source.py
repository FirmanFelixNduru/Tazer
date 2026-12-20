#!/usr/bin/env python3
"""Generator + validator `altstore-source.json` (AltStore / SideStore Source JSON v2) untuk Tazer iOS.

Deterministik: tanpa jam sistem (tanggal diberikan lewat --date), urutan kunci tetap, versi terbaru di urutan pertama.

Pemakaian:
  generate_altstore_source.py generate --ipa Tazer-iOS-v2.0.4.ipa --version 2.0.4 --build 21 \
      --tag ios-v2.0.4 --date 2026-12-21 --notes-file notes.md --existing docs/altstore-source.json \
      --output docs/altstore-source.json
  generate_altstore_source.py validate docs/altstore-source.json [--ipa Tazer-iOS-v2.0.4.ipa] [--remote]

Spesifikasi: https://faq.altstore.io/developers/make-a-source (Source JSON v2). Field legacy tingkat-aplikasi
(`version`, `versionDate`, `downloadURL`, `size`) ikut ditulis agar AltStore 1.x dan SideStore lama tetap membaca.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import urllib.request
from pathlib import Path
from urllib.parse import urlparse

REPO = "FirmanFelixNduru/Tazer"
BUNDLE_ID = "com.tazer.taskorganizer"
MIN_OS = "16.0"
RAW_BASE = f"https://raw.githubusercontent.com/{REPO}/main"
RAW_SOURCE_URL = f"{RAW_BASE}/docs/altstore-source.json"
PAGES_SOURCE_URL = "https://firmanfelixnduru.github.io/Tazer/altstore-source.json"
SOURCE_URL = PAGES_SOURCE_URL  # URL pendek & bersih (GitHub Pages); RAW_SOURCE_URL tetap berfungsi sebagai cadangan
ICON_URL = f"{RAW_BASE}/ios/Tazer/Resources/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png"
TINT = "#2F5BEA"
SEMVER = re.compile(r"^(\d+)\.(\d+)\.(\d+)$")
DATE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
SHA256 = re.compile(r"^[0-9a-f]{64}$")


def semver_key(version: str) -> tuple[int, int, int]:
    m = SEMVER.match(version)
    if not m:
        raise ValueError(f"versi bukan SemVer X.Y.Z: {version!r}")
    return int(m.group(1)), int(m.group(2)), int(m.group(3))


def release_url(tag: str, ipa_name: str) -> str:
    return f"https://github.com/{REPO}/releases/download/{tag}/{ipa_name}"


def sha256_of(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def build_version(*, version: str, build: str, tag: str, ipa: Path, date: str, notes: str) -> dict:
    return {
        "version": version,
        "buildVersion": str(build),
        "date": date,
        "localizedDescription": notes.strip(),
        "downloadURL": release_url(tag, ipa.name),
        "size": ipa.stat().st_size,
        "sha256": sha256_of(ipa),
        "minOSVersion": MIN_OS,
    }


def build_source(versions: list[dict]) -> dict:
    versions = sorted(versions, key=lambda v: semver_key(v["version"]), reverse=True)
    latest = versions[0]
    app = {
        "name": "Tazer",
        "bundleIdentifier": BUNDLE_ID,
        "developerName": "Firman Felix Nduru",
        "subtitle": "Task Organizer · jadwal otomatis & timer fokus",
        "localizedDescription": (
            "Tazer mengatur tugas, jadwal, dan timer fokus secara offline-first: Auto-Planner 4 lapisan, "
            "Waktu Luang + Naikkan jadwal, kalender Bulan/Agenda, pengingat lokal, backup JSON dan .ics, "
            "serta Cloud Sync opsional. Gratis tanpa Apple Developer Program (sideload Apple ID gratis)."
        ),
        "iconURL": ICON_URL,
        "tintColor": TINT,
        "category": "productivity",
        "screenshots": [],
        "versions": versions,
        "appPermissions": {"entitlements": [], "privacy": {}},
        # Field legacy (AltStore 1.x / SideStore lama)
        "version": latest["version"],
        "versionDate": latest["date"],
        "versionDescription": latest["localizedDescription"],
        "downloadURL": latest["downloadURL"],
        "size": latest["size"],
    }
    return {
        "name": "Tazer",
        "subtitle": "Sumber resmi pembaruan Tazer untuk iOS",
        "description": "Tambahkan sumber ini ke SideStore atau AltStore agar Tazer iOS diperbarui dengan satu ketukan.",
        "iconURL": ICON_URL,
        "website": f"https://github.com/{REPO}",
        "tintColor": TINT,
        "sourceURL": SOURCE_URL,
        "apps": [app],
        "news": [],
    }


def load_existing_versions(path: Path | None) -> list[dict]:
    if path is None or not path.exists():
        return []
    data = json.loads(path.read_text(encoding="utf-8"))
    apps = data.get("apps", [])
    for app in apps:
        if app.get("bundleIdentifier") == BUNDLE_ID:
            return list(app.get("versions", []))
    return []


def render(source: dict) -> str:
    return json.dumps(source, ensure_ascii=False, indent=2) + "\n"


def is_https_url(value: object) -> bool:
    if not isinstance(value, str):
        return False
    parsed = urlparse(value)
    return parsed.scheme == "https" and bool(parsed.netloc)


def validate_source(source: dict, ipa: Path | None = None) -> list[str]:
    """Mengembalikan daftar galat (kosong = valid)."""
    errors: list[str] = []

    def need(cond: bool, message: str) -> None:
        if not cond:
            errors.append(message)

    for key in ("name", "apps"):
        need(key in source, f"source: field wajib '{key}' hilang")
    for key in ("iconURL", "website", "sourceURL"):
        if key in source:
            need(is_https_url(source[key]), f"source.{key}: bukan URL https valid")
    apps = source.get("apps")
    need(isinstance(apps, list) and len(apps) >= 1, "source.apps: harus array tidak kosong")
    if not isinstance(apps, list):
        return errors
    for app in apps:
        name = app.get("name", "?")
        for key in ("name", "bundleIdentifier", "developerName", "localizedDescription", "iconURL", "versions"):
            need(key in app, f"{name}: field wajib '{key}' hilang")
        need(app.get("bundleIdentifier") == BUNDLE_ID, f"{name}: bundleIdentifier harus {BUNDLE_ID}")
        need(is_https_url(app.get("iconURL")), f"{name}: iconURL bukan URL https valid")
        tint = app.get("tintColor", "")
        need(bool(re.fullmatch(r"#?[0-9A-Fa-f]{6}", tint)), f"{name}: tintColor bukan hex 6 digit")
        perms = app.get("appPermissions")
        need(isinstance(perms, dict) and isinstance(perms.get("entitlements"), list)
             and isinstance(perms.get("privacy"), dict), f"{name}: appPermissions harus {{entitlements: [], privacy: {{}}}}")
        if isinstance(perms, dict):
            need(perms.get("entitlements") == [], f"{name}: Apple ID gratis tidak boleh meminta entitlement")
        versions = app.get("versions")
        need(isinstance(versions, list) and len(versions) >= 1, f"{name}: versions harus array tidak kosong")
        if not isinstance(versions, list) or not versions:
            continue
        keys: list[tuple[int, int, int]] = []
        for index, ver in enumerate(versions):
            label = f"{name}.versions[{index}]"
            for key in ("version", "buildVersion", "date", "localizedDescription", "downloadURL", "size", "minOSVersion"):
                need(key in ver, f"{label}: field wajib '{key}' hilang")
            try:
                keys.append(semver_key(str(ver.get("version", ""))))
            except ValueError as exc:
                errors.append(f"{label}: {exc}")
            need(bool(re.fullmatch(r"\d+", str(ver.get("buildVersion", "")))), f"{label}: buildVersion harus numerik")
            need(bool(DATE.match(str(ver.get("date", "")))), f"{label}: date harus YYYY-MM-DD")
            url = ver.get("downloadURL")
            need(is_https_url(url) and str(url).endswith(".ipa"), f"{label}: downloadURL harus https ke asset .ipa")
            if is_https_url(url):
                need(f"/releases/download/ios-v{ver.get('version')}/" in str(url),
                     f"{label}: downloadURL harus menunjuk rilis ios-v{ver.get('version')}")
            size = ver.get("size")
            need(isinstance(size, int) and not isinstance(size, bool) and size > 0, f"{label}: size harus bilangan bulat byte > 0")
            need(ver.get("minOSVersion") == MIN_OS, f"{label}: minOSVersion harus {MIN_OS}")
            if "sha256" in ver:
                need(bool(SHA256.match(str(ver["sha256"]))), f"{label}: sha256 harus 64 hex huruf kecil")
        need(keys == sorted(keys, reverse=True), f"{name}: versions harus berurutan dari terbaru ke terlama")
        need(len(set(keys)) == len(keys), f"{name}: versions memuat versi duplikat")
        latest = versions[0]
        for legacy, source_key in (("version", "version"), ("versionDate", "date"), ("downloadURL", "downloadURL"), ("size", "size")):
            if legacy in app:
                need(app[legacy] == latest.get(source_key), f"{name}: field legacy '{legacy}' tidak sama dengan versi terbaru")
        if ipa is not None and ipa.exists():
            need(latest.get("size") == ipa.stat().st_size,
                 f"{name}: size terbaru {latest.get('size')} != ukuran .ipa aktual {ipa.stat().st_size}")
            if "sha256" in latest:
                need(latest["sha256"] == sha256_of(ipa), f"{name}: sha256 terbaru tidak cocok dengan .ipa")
            need(str(latest.get("downloadURL", "")).endswith("/" + ipa.name),
                 f"{name}: downloadURL terbaru tidak mengarah ke {ipa.name}")
    return errors


def check_remote(source: dict) -> list[str]:
    """Verifikasi asset terbaru dapat diunduh (HTTP 200/206) dan ukurannya sama dengan `size` (memerlukan jaringan).

    Memakai GET dengan `Range: bytes=0-0` karena URL unduhan GitHub yang diteruskan ke CDN hanya valid untuk GET.
    """
    errors: list[str] = []
    latest = source["apps"][0]["versions"][0]
    request = urllib.request.Request(
        latest["downloadURL"], headers={"User-Agent": "tazer-altstore-validator", "Range": "bytes=0-0"}
    )
    try:
        with urllib.request.urlopen(request, timeout=60) as response:
            if response.status not in (200, 206):
                errors.append(f"downloadURL HTTP {response.status}")
            total = None
            content_range = response.headers.get("Content-Range")
            if content_range and "/" in content_range:
                total = int(content_range.rsplit("/", 1)[1])
            elif response.status == 200 and response.headers.get("Content-Length"):
                total = int(response.headers["Content-Length"])
            if total is not None and total != latest["size"]:
                errors.append(f"ukuran asset {total} != size {latest['size']}")
            if total is None:
                errors.append("ukuran asset tidak dapat ditentukan dari header")
    except Exception as exc:  # noqa: BLE001 - laporkan apa pun sebagai galat validasi
        errors.append(f"downloadURL tidak dapat diakses: {exc}")
    return errors


def cmd_generate(args: argparse.Namespace) -> int:
    ipa = Path(args.ipa)
    if not ipa.is_file():
        print(f"IPA tidak ditemukan: {ipa}", file=sys.stderr)
        return 2
    if not DATE.match(args.date):
        print("--date harus YYYY-MM-DD", file=sys.stderr)
        return 2
    notes = Path(args.notes_file).read_text(encoding="utf-8") if args.notes_file else f"Tazer iOS v{args.version}."
    new = build_version(version=args.version, build=args.build, tag=args.tag, ipa=ipa, date=args.date, notes=notes)
    kept = [v for v in load_existing_versions(Path(args.existing) if args.existing else None) if v.get("version") != args.version]
    source = build_source([new, *kept])
    errors = validate_source(source, ipa)
    if errors:
        print("\n".join(errors), file=sys.stderr)
        return 1
    out = Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(render(source), encoding="utf-8", newline="\n")
    print(f"Ditulis {out} (versi terbaru {args.version}, size {new['size']})")
    return 0


def cmd_validate(args: argparse.Namespace) -> int:
    source = json.loads(Path(args.source).read_text(encoding="utf-8"))
    errors = validate_source(source, Path(args.ipa) if args.ipa else None)
    if args.remote and not errors:
        errors += check_remote(source)
    if errors:
        print("\n".join(errors), file=sys.stderr)
        return 1
    latest = source["apps"][0]["versions"][0]
    print(f"altstore-source.json valid: v{latest['version']} size={latest['size']} {latest['downloadURL']}")
    return 0


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    gen = sub.add_parser("generate")
    gen.add_argument("--ipa", required=True)
    gen.add_argument("--version", required=True)
    gen.add_argument("--build", required=True)
    gen.add_argument("--tag", required=True)
    gen.add_argument("--date", required=True)
    gen.add_argument("--notes-file")
    gen.add_argument("--existing")
    gen.add_argument("--output", required=True)
    gen.set_defaults(func=cmd_generate)
    val = sub.add_parser("validate")
    val.add_argument("source")
    val.add_argument("--ipa")
    val.add_argument("--remote", action="store_true")
    val.set_defaults(func=cmd_validate)
    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
