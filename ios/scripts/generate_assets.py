"""Prepares Tazer iOS bundle assets: 6 linear PCM WAV sounds and 1024x1024 AppIcon PNG.

Copies the 5 synthesized WAV files from android/app/src/main/res/raw/ and synthesizes
reminder_default.wav (clean 16-bit mono 22.05 kHz sine-partial chime, 1.0s) so all 6
custom notification/timer sounds are self-contained, <= 30s, linear PCM, zero third-party media.
Also renders AppIcon-1024.png (royal blue squircle with white T) using pure Python zlib/struct.
"""
import math
import shutil
import struct
import wave
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
ANDROID_RAW = ROOT / "android" / "app" / "src" / "main" / "res" / "raw"
SOUNDS_DIR = ROOT / "ios" / "Tazer" / "Resources" / "Sounds"
ICON_DIR = ROOT / "ios" / "Tazer" / "Resources" / "Assets.xcassets" / "AppIcon.appiconset"

RATE = 22050


def generate_default_sound(out_path: Path) -> None:
    seconds = 1.0
    total = int(seconds * RATE)
    buf = [0.0] * total
    notes = [
        (587.33, 0.00, 0.45, [(1, 1.0), (2, 0.22), (3, 0.06)], 4.5, 0.9),
        (880.00, 0.14, 0.75, [(1, 1.0), (2, 0.20), (3, 0.05)], 3.8, 1.0),
    ]
    for freq, start, length, partials, decay, gain in notes:
        first = int(start * RATE)
        for i in range(int(length * RATE)):
            idx = first + i
            if idx >= total:
                break
            t = i / RATE
            env = min(1.0, t / 0.005) * math.exp(-t * decay)
            sample = sum(amp * math.sin(2.0 * math.pi * freq * ratio * t) for ratio, amp in partials)
            buf[idx] += gain * env * sample
    peak = max(abs(x) for x in buf) or 1.0
    fade = int(0.03 * RATE)
    frames = bytearray()
    for i, val in enumerate(buf):
        tail = min(1.0, (total - i) / fade)
        frames += struct.pack("<h", int(val / peak * 0.78 * tail * 32767))
    with wave.open(str(out_path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(RATE)
        wf.writeframes(bytes(frames))


def write_png(path: Path, width: int, height: int, rgba_rows: list[bytes]) -> None:
    def chunk(tag: bytes, data: bytes) -> bytes:
        crc = zlib.crc32(tag + data) & 0xFFFFFFFF
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", crc)

    raw = b"".join(b"\x00" + row for row in rgba_rows)
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (
        b"\x89PNG\r\n\x1a\n"
        + chunk(b"IHDR", ihdr)
        + chunk(b"IDAT", zlib.compress(raw, level=9))
        + chunk(b"IEND", b"")
    )
    path.write_bytes(png)


def generate_app_icon(out_path: Path, size: int = 1024) -> None:
    # Royal blue gradient (#2B82FF -> #2254E6 -> #1D3CB8) with crisp white geometric T
    # (iOS automatically masks app icons to a squircle, so the canvas must be opaque full-bleed).
    rows: list[bytes] = []
    # T dimensions in normalized [0..1] space matching ic_tazer.xml (13..35 / 48)
    bar_top = 13.0 / 48.0
    bar_bot = 18.8 / 48.0
    bar_left = 12.5 / 48.0
    bar_right = 35.5 / 48.0
    stem_left = 21.0 / 48.0
    stem_right = 27.0 / 48.0
    stem_bot = 35.5 / 48.0
    corner_r = 1.4 / 48.0

    def in_rounded_rect(nx: float, ny: float, x0: float, y0: float, x1: float, y1: float, r: float) -> bool:
        if nx < x0 or nx > x1 or ny < y0 or ny > y1:
            return False
        cx = max(x0 + r, min(nx, x1 - r))
        cy = max(y0 + r, min(ny, y1 - r))
        return (nx - cx) ** 2 + (ny - cy) ** 2 <= r * r

    for y in range(size):
        ny = (y + 0.5) / size
        row = bytearray(size * 4)
        for x in range(size):
            nx = (x + 0.5) / size
            t = 0.5 * nx + 0.5 * ny
            if t < 0.5:
                u = t * 2.0
                r = int(43 + (34 - 43) * u)
                g = int(130 + (84 - 130) * u)
                b = int(255 + (230 - 255) * u)
            else:
                u = (t - 0.5) * 2.0
                r = int(34 + (29 - 34) * u)
                g = int(84 + (60 - 84) * u)
                b = int(230 + (184 - 230) * u)

            # Subtle inner highlight orb top-left
            dist_orb = math.hypot(nx - 0.22, ny - 0.18)
            if dist_orb < 0.45:
                boost = (1.0 - dist_orb / 0.45) ** 2 * 28.0
                r = min(255, int(r + boost))
                g = min(255, int(g + boost))
                b = min(255, int(b + boost))

            in_t = in_rounded_rect(nx, ny, bar_left, bar_top, bar_right, bar_bot, corner_r) or \
                   in_rounded_rect(nx, ny, stem_left, bar_top, stem_right, stem_bot, corner_r)

            if in_t:
                r, g, b = 255, 255, 255

            idx = x * 4
            row[idx] = r
            row[idx + 1] = g
            row[idx + 2] = b
            row[idx + 3] = 255
        rows.append(bytes(row))
    write_png(out_path, size, size, rows)


def main() -> None:
    SOUNDS_DIR.mkdir(parents=True, exist_ok=True)
    ICON_DIR.mkdir(parents=True, exist_ok=True)

    for name in (
        "reminder_chime.wav",
        "reminder_bell.wav",
        "reminder_pulse.wav",
        "reminder_marimba.wav",
        "tazer_ringbell.wav",
    ):
        src = ANDROID_RAW / name
        if not src.exists():
            raise FileNotFoundError(f"Missing Android sound asset: {src}")
        shutil.copy2(src, SOUNDS_DIR / name)

    generate_default_sound(SOUNDS_DIR / "reminder_default.wav")
    generate_app_icon(ICON_DIR / "AppIcon-1024.png", 1024)

    wavs = sorted(SOUNDS_DIR.glob("*.wav"))
    print(f"Prepared {len(wavs)} WAV files in {SOUNDS_DIR}:")
    for f in wavs:
        with wave.open(str(f), "rb") as w:
            dur = w.getnframes() / w.getframerate()
            print(f"  {f.name}: {w.getnchannels()}ch {w.getsampwidth()*8}bit {w.getframerate()}Hz {dur:.2f}s {w.getcomptype()}")
    print(f"Generated AppIcon: {ICON_DIR / 'AppIcon-1024.png'}")


if __name__ == "__main__":
    main()
