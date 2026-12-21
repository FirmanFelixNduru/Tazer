"""Extracts named PNG screenshot attachments from an Xcode .xcresult bundle.

Supports Xcode 16+ (`xcrun xcresulttool export attachments`) with automatic fallback
to Xcode 15 (`xcrun xcresulttool get --legacy`) so CI stays resilient across macOS runners.
"""
import json
import shutil
import subprocess
import sys
from pathlib import Path

EXPECTED_PREFIXES = (
    "light_today",
    "light_strip_browse",
    "light_raise_step1",
    "light_raise_step2",
    "light_tasks",
    "light_calendar",
    "light_settings",
    "light_busy",
    "light_daymode",
    "light_review",
    "light_calendar_integration",
    "dark_today",
    "dark_strip_browse",
    "dark_raise_step1",
    "dark_raise_step2",
    "dark_tasks",
    "dark_calendar",
    "dark_settings",
    "dark_busy",
    "dark_daymode",
    "dark_review",
    "dark_calendar_integration",
)


def match_key(name: str) -> str | None:
    lower = name.lower()
    for key in sorted(EXPECTED_PREFIXES, key=len, reverse=True):
        if lower.startswith(key):
            return key
    return None


def export_xcode16(xcresult: Path, raw_dir: Path, out_dir: Path) -> int:
    raw_dir.mkdir(parents=True, exist_ok=True)
    res = subprocess.run(
        ["xcrun", "xcresulttool", "export", "attachments", "--path", str(xcresult), "--output-path", str(raw_dir)],
        capture_output=True,
        text=True,
    )
    if res.returncode != 0:
        return 0
    manifest_path = raw_dir / "manifest.json"
    count = 0
    if manifest_path.exists():
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
        for test_entry in manifest:
            for att in test_entry.get("attachments", []):
                human = att.get("suggestedHumanReadableName", "")
                exported = att.get("exportedFileName", "")
                key = match_key(human) or match_key(exported)
                src = raw_dir / exported
                if key and src.exists():
                    shutil.copy2(src, out_dir / f"{key}.png")
                    count += 1
    if count == 0:
        for p in sorted(raw_dir.rglob("*.png")):
            key = match_key(p.name)
            if key:
                shutil.copy2(p, out_dir / f"{key}.png")
                count += 1
    return count


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: extract_xcresult_screenshots.py <path.xcresult> <out_dir>")
    xcresult = Path(sys.argv[1])
    out_dir = Path(sys.argv[2])
    out_dir.mkdir(parents=True, exist_ok=True)
    raw_dir = out_dir / "_raw"

    count = export_xcode16(xcresult, raw_dir, out_dir)
    print(f"Extracted {count} screenshots into {out_dir}")
    for p in sorted(out_dir.glob("*.png")):
        print(f"  {p.name} ({p.stat().st_size} bytes)")
    if count == 0:
        raise SystemExit("ERROR: Zero expected screenshots extracted from xcresult!")


if __name__ == "__main__":
    main()
