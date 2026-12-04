"""Generates the launcher icon (vector drawable) and a PNG preview.

Run from the repo root:  python tools/icon.py
"""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from sprites import png

EGG = [
    "....oooo....",
    "...oyyyyo...",
    "..oyyywyyo..",
    ".oyyywwyyyo.",
    ".oyyyyyyyyo.",
    "oyppyyyyppyo",
    "oyppyyyyppyo",
    "oyyyyyyyyyyo",
    "oyyyyppyyyyo",
    "oyyyyppyyyyo",
    ".oyyyyyyyyo.",
    ".oyyyyyyyyo.",
    "..oyyyyyyo..",
    "...oooooo...",
]
COLS = {"o": "3B2A4A", "y": "FFF3C4", "w": "FFFFFF", "p": "FF8FA3"}
S = 4.0                      # one art pixel = 4 of 108 viewport units (egg is 48 x 56)
OX = 54 - 6 * S
OY = 54 - 7 * S


def vector(path):
    paths = {}
    for y, row in enumerate(EGG):
        for x, c in enumerate(row):
            if c == ".":
                continue
            X, Y = OX + x * S, OY + y * S
            paths.setdefault(c, []).append(f"M{X:g},{Y:g}h{S:g}v{S:g}h-{S:g}z")
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="108dp" android:height="108dp"',
           '    android:viewportWidth="108" android:viewportHeight="108">']
    for c in "oywp":
        out.append(f'    <path android:fillColor="#FF{COLS[c]}" android:pathData="{"".join(paths[c])}" />')
    out.append("</vector>")
    open(path, "w").write("\n".join(out) + "\n")


def preview(path):
    sc = 4
    W = 108 * sc
    rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))
    px = [[(0x2B, 0x21, 0x40)] * W for _ in range(W)]
    c, r = W / 2, W * 0.46
    for y in range(W):
        for x in range(W):
            if (x - c) ** 2 + (y - c) ** 2 <= r * r:
                px[y][x] = (0x7F, 0xD4, 0xC1)
    for y, row in enumerate(EGG):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            for dy in range(int(S * sc)):
                for dx in range(int(S * sc)):
                    px[int((OY + y * S) * sc) + dy][int((OX + x * S) * sc) + dx] = rgb(COLS[ch])
    png(path, W, W, px)


if __name__ == "__main__":
    vector("app/src/main/res/drawable/ic_launcher_foreground.xml")
    preview("tools/icon_preview.png")
    print("ok")
