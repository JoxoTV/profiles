#!/usr/bin/env python3
"""Generates every Profiles GUI texture: frames, icons, and rank badges.

    pip install pillow numpy
    python3 addon/tools/art/generate.py

SLOTS must match GuiSlots.java. Each frame is written twice: `_own` has the edit
buttons, the two shop tabs, and the tall list; the plain file is what visitors see.
"""
import sys
import zlib
from pathlib import Path

import numpy as np
from PIL import Image, ImageEnhance

import badges
import awards
import decorations
import ranks
import themes
from pixelkit import Canvas, plate, well

OUT = Path(__file__).resolve().parents[2] / "core/src/main/resources/assets/profiles/textures/gui"
W, H = 438, 283

SLOTS = {
    "HEADER": (49, 30, 240, 21),
    "COIN": (293, 30, 70, 21),
    "CLOSE": (367, 30, 22, 21),
    "PORTRAIT": (49, 55, 64, 64),
    "FLAME": (117, 55, 88, 23),
    "REP": (209, 55, 88, 23),
    "RANK": (301, 55, 88, 23),
    "BIO": (117, 82, 176, 67),
    "FAVORITE": (297, 82, 92, 67),
    "BIO_EDIT": (229, 133, 58, 14),
    "FAVORITE_EDIT": (314, 133, 58, 14),
    "COMMENTS_TAB": (49, 153, 110, 17),
    "FRAMES_TAB": (163, 153, 66, 17),
    "DECO_TAB": (233, 153, 66, 17),
    "LIST": (49, 171, 340, 49),
    "OWN_LIST": (49, 171, 340, 79),
    "INPUT": (49, 224, 258, 26),
    "SEND": (311, 224, 78, 26),
}
# Slots where decoration may only touch the outer rim, so text stays readable.
RIM = {"BIO_EDIT": 0, "FAVORITE_EDIT": 0, "COMMENTS_TAB": 2, "FRAMES_TAB": 2, "DECO_TAB": 2, "CLOSE": 1, "RANK": 2}


def close_mark(c, slot, light, dark):
    x, y, _, _ = slot
    for i in range(8):
        for dx in (0, 1):
            for px in (x + 6 + i + dx, x + 13 - i + dx):
                c.px(px, y + 7 + i, dark)
    for i in range(8):
        for dx in (0, 1):
            for px in (x + 6 + i + dx, x + 13 - i + dx):
                c.px(px, y + 6 + i, light)


def draw_frame(theme, own):
    c = Canvas(W, H)
    seed = zlib.crc32(theme.id.encode())
    theme.behind(c, np.random.default_rng(seed))
    c.outline(theme.outline)
    theme.panel(c, np.random.default_rng(seed + 1))

    rng = np.random.default_rng(seed + 2)
    for name in ("BIO", "FAVORITE", "PORTRAIT"):
        well(c, rng, SLOTS[name], theme.dark_well if name == "PORTRAIT" else theme.well, theme.plain)
    for name, tones in (("HEADER", theme.header), ("COIN", theme.gold), ("FLAME", theme.fire),
                        ("REP", theme.water), ("RANK", theme.button), ("COMMENTS_TAB", theme.tab)):
        plate(c, rng, SLOTS[name], tones, plain=theme.plain)
    plate(c, rng, SLOTS["CLOSE"], theme.red, rivets=False, plain=theme.plain)
    close_mark(c, SLOTS["CLOSE"], theme.mark, theme.red[1])
    if own:
        well(c, rng, SLOTS["OWN_LIST"], theme.well, theme.plain)
        plate(c, rng, SLOTS["FRAMES_TAB"], theme.tab_alt, plain=theme.plain)
        plate(c, rng, SLOTS["DECO_TAB"], theme.tab_alt, plain=theme.plain)
        plate(c, rng, SLOTS["BIO_EDIT"], theme.button, plain=theme.plain)
        plate(c, rng, SLOTS["FAVORITE_EDIT"], theme.button, plain=theme.plain)
    else:
        well(c, rng, SLOTS["LIST"], theme.well, theme.plain)
        well(c, rng, SLOTS["INPUT"], theme.dark_well, theme.plain)
        plate(c, rng, SLOTS["SEND"], theme.green, plain=theme.plain)

    for name, (x, y, w, h) in SLOTS.items():
        rim = RIM.get(name, 3)
        c.lock(x + rim, y + rim, w - rim * 2, h - rim * 2)
    theme.front(c, np.random.default_rng(seed + 3))
    c.unlock()
    c.outline(theme.outline)
    return c.image()


def thumbnail(frame):
    """Shop preview: shrink once, then go back to hard edges and a small palette."""
    small = frame.convert("RGBa").resize((68, 44), Image.BOX).convert("RGBA")
    alpha = small.getchannel("A").point(lambda a: 255 if a > 110 else 0)
    vivid = ImageEnhance.Brightness(ImageEnhance.Color(small.convert("RGB")).enhance(1.35)).enhance(1.3)
    flat = vivid.quantize(28, dither=Image.Dither.NONE).convert("RGB")
    flat.putalpha(alpha)
    return flat


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    only = set(sys.argv[1:])
    for theme in themes.ALL:
        if only and theme.id not in only:
            continue
        visitor = draw_frame(theme, False)
        visitor.save(OUT / f"frame_{theme.id}.png", optimize=True)
        thumbnail(visitor).save(OUT / f"thumb_{theme.id}.png", optimize=True)
        draw_frame(theme, True).save(OUT / f"frame_{theme.id}_own.png", optimize=True)
    badges.write_all(OUT)
    awards.write_all(OUT)
    ranks.write_all(OUT)
    decorations.write_all(OUT)


if __name__ == "__main__":
    main()
