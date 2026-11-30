"""Synthesises Tazer's reminder sounds (16-bit mono WAV, 22.05 kHz) from sine partials.

Every sample is computed here, so the files carry no third-party recording, licence or watermark.
Run from android/: python scripts/generate_reminder_sounds.py
"""
import math
import struct
import wave
from pathlib import Path

RATE = 22050
OUT = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "res" / "raw"


def tone(freq, start, length, partials, decay, total, buffer, attack=0.004, gain=1.0):
    first = int(start * RATE)
    for i in range(int(length * RATE)):
        index = first + i
        if index >= total:
            break
        t = i / RATE
        envelope = min(1.0, t / attack) * math.exp(-t * decay)
        sample = sum(amp * math.sin(2 * math.pi * freq * ratio * t) for ratio, amp in partials)
        buffer[index] += gain * envelope * sample


def write(name, seconds, notes):
    total = int(seconds * RATE)
    buffer = [0.0] * total
    for note in notes:
        tone(*note, total=total, buffer=buffer)
    peak = max(abs(x) for x in buffer) or 1.0
    fade = int(0.03 * RATE)
    frames = bytearray()
    for i, value in enumerate(buffer):
        tail = min(1.0, (total - i) / fade)
        frames += struct.pack("<h", int(value / peak * 0.8 * tail * 32767))
    with wave.open(str(OUT / f"{name}.wav"), "wb") as file:
        file.setnchannels(1)
        file.setsampwidth(2)
        file.setframerate(RATE)
        file.writeframes(bytes(frames))


SOFT = [(1, 1.0), (2, 0.25), (3, 0.08)]
BELL = [(1, 1.0), (2.76, 0.45), (5.4, 0.25), (8.93, 0.12)]
MARIMBA = [(1, 1.0), (4, 0.35), (10, 0.05)]
PULSE = [(1, 1.0), (3, 0.3), (5, 0.15)]

OUT.mkdir(parents=True, exist_ok=True)
write("reminder_chime", 1.4, [(659.25, 0.0, 1.4, SOFT, 3.2), (987.77, 0.18, 1.2, SOFT, 3.0)])
write("reminder_bell", 1.6, [(880.0, 0.0, 1.6, BELL, 2.4)])
write("reminder_pulse", 0.9, [(1046.5, t, 0.12, PULSE, 30.0) for t in (0.0, 0.18, 0.36)])
write("reminder_marimba", 1.2, [(f, i * 0.12, 0.6, MARIMBA, 9.0) for i, f in enumerate((523.25, 659.25, 783.99, 1046.5))])
