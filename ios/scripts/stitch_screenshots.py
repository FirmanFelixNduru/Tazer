"""Stitches iOS Simulator screenshots (Light & Dark) into one composite verification PNG.

Usage:
    python ios/scripts/stitch_screenshots.py <input_dir> <output_png>
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

EXPECTED = [
    ("light_today", "Light · Hari Ini"),
    ("light_strip_browse", "Light · Strip digeser"),
    ("light_raise_step1", "Light · Naikkan (1/2)"),
    ("light_raise_step2", "Light · Konfirmasi (2/2)"),
    ("light_tasks", "Light · Tugas"),
    ("light_calendar", "Light · Kalender"),
    ("light_settings", "Light · Pengaturan"),
    ("light_busy", "Light · Atur Hari (Sibuk)"),
    ("light_daymode", "Light · Atur Hari (Mode)"),
    ("light_review", "Light · Statistik + Refleksi"),
    ("light_calendar_integration", "Light · Integrasi Kalender"),
    ("dark_today", "Dark · Hari Ini"),
    ("dark_strip_browse", "Dark · Strip digeser"),
    ("dark_raise_step1", "Dark · Naikkan (1/2)"),
    ("dark_raise_step2", "Dark · Konfirmasi (2/2)"),
    ("dark_tasks", "Dark · Tugas"),
    ("dark_calendar", "Dark · Kalender"),
    ("dark_settings", "Dark · Pengaturan"),
    ("dark_busy", "Dark · Atur Hari (Sibuk)"),
    ("dark_daymode", "Dark · Atur Hari (Mode)"),
    ("dark_review", "Dark · Statistik + Refleksi"),
    ("dark_calendar_integration", "Dark · Integrasi Kalender"),
]


def load_font(size: int):
    for candidate in (
        "/System/Library/Fonts/SFNS.ttf",
        "/System/Library/Fonts/Helvetica.ttc",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
    ):
        if Path(candidate).exists():
            try:
                return ImageFont.truetype(candidate, size)
            except Exception:
                pass
    return ImageFont.load_default()


def main() -> None:
    if len(sys.argv) != 3:
        raise SystemExit("Usage: stitch_screenshots.py <input_dir> <output_png>")
    in_dir = Path(sys.argv[1])
    out_path = Path(sys.argv[2])
    import re
    match = re.search(r"v(\d+\.\d+\.\d+)", out_path.name)
    version = match.group(1) if match else "?"

    found: list[tuple[str, Path]] = []
    for key, label in EXPECTED:
        p = in_dir / f"{key}.png"
        if p.exists():
            found.append((label, p))
    if not found:
        for p in sorted(in_dir.glob("*.png")):
            found.append((p.stem, p))
    if not found:
        raise SystemExit(f"No screenshots found in {in_dir}")

    cols = 6 if len(found) >= 6 else len(found)
    rows = (len(found) + cols - 1) // cols

    thumb_w = 340
    header_h = 92
    label_h = 36
    pad = 24

    sample = Image.open(found[0][1])
    aspect = sample.height / sample.width
    thumb_h = int(thumb_w * aspect)

    canvas_w = pad + cols * (thumb_w + pad)
    canvas_h = header_h + pad + rows * (thumb_h + label_h + pad)

    canvas = Image.new("RGB", (canvas_w, canvas_h), (20, 25, 35))
    draw = ImageDraw.Draw(canvas)
    title_font = load_font(34)
    sub_font = load_font(20)
    label_font = load_font(18)

    draw.text((pad, 18), f"Tazer iOS v{version} · Verifikasi Visual Simulator (Light & Dark)", fill=(230, 234, 242), font=title_font)
    draw.text((pad, 60), "Native SwiftUI (iOS 16+) · Neumorphic Design System · Auto-Planner 4 Lapisan · Naikkan Jadwal 2-Langkah", fill=(154, 163, 181), font=sub_font)

    for idx, (label, path) in enumerate(found):
        r = idx // cols
        c = idx % cols
        x = pad + c * (thumb_w + pad)
        y = header_h + pad + r * (thumb_h + label_h + pad)

        img = Image.open(path).convert("RGB").resize((thumb_w, thumb_h), Image.Resampling.LANCZOS)
        # Subtle frame around each phone capture
        draw.rounded_rectangle(
            [x - 3, y - 3, x + thumb_w + 3, y + thumb_h + 3],
            radius=18,
            outline=(100, 112, 138),
            width=2,
        )
        canvas.paste(img, (x, y))
        draw.text((x + 4, y + thumb_h + 8), label, fill=(230, 234, 242), font=label_font)

    out_path.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(out_path, "PNG", optimize=True)
    print(f"Composite written: {out_path} ({canvas_w}x{canvas_h}, {len(found)} screens)")


if __name__ == "__main__":
    main()
