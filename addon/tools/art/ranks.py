"""Rank badges: small pixel signs in the same pixel grid and with the same kind of materials as the frames.

A sign has a dark outline, a bright rim with stepped corners, and a textured face with bold letters.
Both ends are darker and carry two rivets, like the plates in the frames.
"""
import zlib

import numpy as np

from pixelkit import Canvas, notched, ramp, rgb

BADGE_W, BADGE_H = 74, 15
END = 4

# 7 pixel letters with two pixel wide stems.
FONT = {
    "A": ".####.|##..##|##..##|######|##..##|##..##|##..##", "T": "######|..##..|..##..|..##..|..##..|..##..|..##..",
    "B": "#####.|##..##|##..##|#####.|##..##|##..##|#####.", "D": "#####.|##..##|##..##|##..##|##..##|##..##|#####.",
    "E": "######|##....|##....|#####.|##....|##....|######", "F": "######|##....|##....|#####.|##....|##....|##....",
    "G": ".#####|##....|##....|##.###|##..##|##..##|.#####", "I": "####|.##.|.##.|.##.|.##.|.##.|####",
    "L": "##....|##....|##....|##....|##....|##....|######", "M": "##...##|###.###|#######|##.#.##|##...##|##...##|##...##",
    "N": "##..##|###.##|######|##.###|##..##|##..##|##..##", "O": ".####.|##..##|##..##|##..##|##..##|##..##|.####.",
    "P": "#####.|##..##|##..##|#####.|##....|##....|##....", "R": "#####.|##..##|##..##|#####.|####..|##.##.|##..##",
    "U": "##..##|##..##|##..##|##..##|##..##|##..##|.####.", "V": "##..##|##..##|##..##|##..##|##..##|.####.|..##..",
    "+": "......|..##..|..##..|######|..##..|..##..|......",
}

# text, rim (shade, base, light), face (dark, shade, base, light), letters, texture
RANKS = {
    "founder": ("FOUNDER", "b4741c f0b63c ffe590", "5c1220 8e1f2c b8303a d4504c", "fff2cc", "sparkle"),
    "mod": ("MOD", "7f9cc4 bcd2ee f0f7ff", "152a5e 214488 2f62b8 4c86da", "f4faff", "plate"),
    "team": ("TEAM", "d07c74 ffb4a6 ffe6dc", "7c1e28 d24850 f66c6a ff9c92", "fffaf2", "plate"),
    "legend": ("LEGEND", "9a5cc8 d8a0f0 fae0ff", "2c1250 481f7c 6a30a8 8c4ccc", "fdeeff", "stars"),
    "vipplus": ("VIP+", "c06a1c f6ae4a ffe6a0", "7c2c0c b04c14 d8701e f0943a", "fff6dc", "sparkle"),
    "vip": ("VIP", "4e9c4c 9cd884 dcf8bc", "0f3c26 1c5e36 2c8248 48a45c", "f2ffe8", "plate"),
    "member": ("MEMBER", "a07c50 d8b888 f6e4c0", "3e2414 5e3a20 805230 9c6a40", "fff4de", "wood"),
}


def texture(c, rng, kind, x, y, w, h, tones):
    """A few flat specks, like the grain and the stars in the frames."""
    dark, shade, _, light = tones
    if kind == "wood":
        for row in (3, 7):
            c.rect(x, y + row, w, 1, shade)
        for _ in range(w // 7):
            c.rect(x + rng.integers(0, w - 5), y + rng.choice((1, 2, 5, 6)), rng.integers(3, 6), 1, light if rng.random() < .4 else shade)
    elif kind == "plate":
        for i in range(-h, w, 9):
            for row in range(1, h - 2):
                for dx in (0, 1):
                    if 0 <= i + row + dx < w:
                        c.px(x + i + row + dx, y + h - 2 - row, light)
    else:
        for i in range(w // 5):
            sx, sy = x + i * 5 + rng.integers(0, 4), y + rng.integers(1, h - 3)
            c.px(sx, sy, light)
            if kind == "stars" and i % 2:
                for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    if x <= sx + dx < x + w and y < sy + dy < y + h - 2:
                        c.px(sx + dx, sy + dy, light)


def draw_badge(name):
    text, rim, face, ink, kind = RANKS[name]
    rim, face = ramp(rim), ramp(face)
    outline = tuple(v // 3 for v in face[0])
    glyphs = [FONT[ch].split("|") for ch in text]
    text_w = sum(len(g[0]) + 1 for g in glyphs) - 1
    inner = text_w + 2 * (END + 2)
    width = inner + 4
    c = Canvas(BADGE_W, BADGE_H)
    left = (BADGE_W - width) // 2

    for yy, xx, ww in notched(left, 0, width, BADGE_H, 2):
        c.rect(xx, yy, ww, 1, outline)
    for yy, xx, ww in notched(left + 1, 1, width - 2, BADGE_H - 2, 2):
        c.rect(xx, yy, ww, 1, rim[1])
    c.rect(left + 3, 1, width - 6, 1, rim[2])
    c.rect(left + 1, 3, 1, 5, rim[2])
    c.rect(left + 3, BADGE_H - 2, width - 6, 1, rim[0])
    c.rect(left + width - 2, 7, 1, 5, rim[0])

    x, y, h = left + 2, 2, BADGE_H - 4
    # The face corners stay on the rim, so the steps of the sign are visible.
    for cx, cy in ((x, y), (x + inner - 1, y), (x, y + h - 1), (x + inner - 1, y + h - 1)):
        c.lock(cx, cy, 1, 1)
    c.rect(x, y, inner, h, face[2])
    texture(c, np.random.default_rng(zlib.crc32(name.encode())), kind, x, y, inner, h, face)
    c.rect(x, y, inner, 1, face[3])
    c.rect(x, y + h - 2, inner, 2, face[1])
    for ex in (x, x + inner - END):
        c.rect(ex, y, END, h, face[1])
        c.rect(ex, y, END, 1, face[2])
        c.rect(ex, y + h - 2, END, 2, face[0])
        for ry in (y + 2, y + h - 5):
            c.rect(ex + 1, ry, 2, 2, face[0])
            c.px(ex + 1, ry, rim[1])

    for shift, color in ((1, face[0]), (0, rgb(ink))):
        pen = x + END + 2
        for glyph in glyphs:
            for gy, row in enumerate(glyph):
                for dx, ch in enumerate(row):
                    if ch == "#":
                        c.px(pen + dx + shift, y + 2 + gy + shift, color)
            pen += len(glyph[0]) + 1
    return c.image()


def write_all(out):
    for name in RANKS:
        draw_badge(name).save(out / f"rank_{name}.png", optimize=True)
