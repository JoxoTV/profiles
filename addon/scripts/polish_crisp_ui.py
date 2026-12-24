#!/usr/bin/env python3
"""Sharpen inner-slot bevels and write crisp nearest-neighbor GUI icons.

The three original frames keep their exact inner dimensions, decorations, and
slot coordinates. Only the 2px slot rims are redrawn as hard Minecraft pixels.
"""

from __future__ import annotations

import os
from typing import Iterable, Tuple

from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT_DIR = os.path.join(ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "gui")

FRAMES = (
    "frame_default_gray.png",
    "frame_mossy_forest.png",
    "frame_honey_oak.png",
)

INSET_SLOTS = (
    (46, 27, 244, 23),    # header is raised, handled below
    (114, 90, 173, 61),   # bio
    (288, 90, 101, 61),   # favorite
    (49, 175, 339, 48),   # comments
    (48, 224, 256, 29),   # input
    (49, 55, 63, 67),     # portrait
)

RAISED_SLOTS = (
    (46, 27, 244, 23),    # header
    (294, 28, 68, 21),    # coin
    (118, 59, 86, 25),    # streak
    (211, 59, 87, 25),    # rep
    (305, 59, 81, 24),    # rank
    (51, 158, 109, 16),   # comments tab
    (165, 158, 108, 16),  # frames tab
    (245, 134, 34, 14),   # bio edit
    (320, 134, 37, 14),   # favorite edit
    (367, 29, 21, 20),    # close
    (308, 229, 78, 21),   # send
)

Color = Tuple[int, int, int, int]


def rgba(pixel: Tuple[int, ...]) -> Color:
    if len(pixel) == 3:
        return (pixel[0], pixel[1], pixel[2], 255)
    return (pixel[0], pixel[1], pixel[2], pixel[3])


def darken(color: Color, amount: float) -> Color:
    return (
        max(0, int(color[0] * (1.0 - amount))),
        max(0, int(color[1] * (1.0 - amount))),
        max(0, int(color[2] * (1.0 - amount))),
        255,
    )


def lighten(color: Color, amount: float) -> Color:
    return (
        min(255, int(color[0] + (255 - color[0]) * amount)),
        min(255, int(color[1] + (255 - color[1]) * amount)),
        min(255, int(color[2] + (255 - color[2]) * amount)),
        255,
    )


def median_color(image: Image.Image, x: int, y: int, w: int, h: int) -> Color:
    samples = []
    left = x + 3
    top = y + 3
    right = x + w - 4
    bottom = y + h - 4
    if right <= left or bottom <= top:
        left, top, right, bottom = x + 1, y + 1, x + w - 2, y + h - 2
    for yy in range(max(0, top), min(image.height, bottom + 1)):
        for xx in range(max(0, left), min(image.width, right + 1)):
            pixel = rgba(image.getpixel((xx, yy)))
            if pixel[3] < 16:
                continue
            samples.append(pixel)
    if not samples:
        return (40, 40, 44, 255)
    samples.sort(key=lambda c: c[0] + c[1] + c[2])
    return samples[len(samples) // 2]


def put(image: Image.Image, x: int, y: int, color: Color) -> None:
    if 0 <= x < image.width and 0 <= y < image.height:
        image.putpixel((x, y), color)


def paint_bevel(image: Image.Image, slot: Tuple[int, int, int, int], inset: bool) -> None:
    x, y, w, h = slot
    if w < 6 or h < 6:
        return
    fill = median_color(image, x, y, w, h)
    outline = darken(fill, 0.72)
    highlight = lighten(fill, 0.38)
    shadow = darken(fill, 0.42)
    top_left = shadow if inset else highlight
    bottom_right = highlight if inset else shadow

    # Keep the interior fill, rewrite only the 2px rim so slot size never moves.
    for i in range(1, w - 1):
        put(image, x + i, y, outline)
        put(image, x + i, y + h - 1, outline)
    for i in range(1, h - 1):
        put(image, x, y + i, outline)
        put(image, x + w - 1, y + i, outline)

    for i in range(2, w - 2):
        put(image, x + i, y + 1, top_left)
        put(image, x + i, y + h - 2, bottom_right)
    for i in range(2, h - 2):
        put(image, x + 1, y + i, top_left)
        put(image, x + w - 2, y + i, bottom_right)

    # Stepped corners: drop the outer corner pixel so the rim looks like Minecraft GUI.
    for cx, cy in ((x, y), (x + w - 1, y), (x, y + h - 1), (x + w - 1, y + h - 1)):
        neighbor = sample_outside(image, cx, cy, x, y, w, h)
        put(image, cx, cy, neighbor)


def sample_outside(image: Image.Image, cx: int, cy: int, x: int, y: int, w: int, h: int) -> Color:
    candidates = []
    if cx == x:
        candidates.append((cx - 1, cy))
    if cx == x + w - 1:
        candidates.append((cx + 1, cy))
    if cy == y:
        candidates.append((cx, cy - 1))
    if cy == y + h - 1:
        candidates.append((cx, cy + 1))
    for nx, ny in candidates:
        if 0 <= nx < image.width and 0 <= ny < image.height:
            pixel = rgba(image.getpixel((nx, ny)))
            if pixel[3] >= 16:
                return pixel
    return rgba(image.getpixel((min(max(cx, 0), image.width - 1), min(max(cy, 0), image.height - 1))))


def polish_frame(path: str) -> None:
    image = Image.open(path).convert("RGBA")
    # Raised first, then inset cards so overlapping edit pills keep a crisp rim.
    for slot in RAISED_SLOTS:
        paint_bevel(image, slot, inset=False)
    for slot in INSET_SLOTS:
        if slot == (46, 27, 244, 23):
            continue
        paint_bevel(image, slot, inset=True)
    image.save(path)
    print("polished", path)


def new_icon(width: int, height: int) -> Image.Image:
    return Image.new("RGBA", (width, height), (0, 0, 0, 0))


def paint(image: Image.Image, pixels: Iterable[Tuple[int, int, Color]]) -> None:
    for x, y, color in pixels:
        put(image, x, y, color)


def save_icon(image: Image.Image, name: str) -> None:
    path = os.path.join(OUT_DIR, name)
    image.save(path)
    print("icon", path)


def draw_coin() -> Image.Image:
    image = new_icon(16, 16)
    gold = (232, 184, 64, 255)
    light = (255, 226, 112, 255)
    dark = (168, 112, 28, 255)
    outline = (92, 56, 12, 255)
    for y in range(3, 13):
        for x in range(3, 13):
            if (x in (3, 12) and y in (3, 12)):
                continue
            put(image, x, y, gold)
    for x in range(4, 12):
        put(image, x, 3, light)
        put(image, x, 12, dark)
    for y in range(4, 12):
        put(image, 3, y, light)
        put(image, 12, y, dark)
    put(image, 4, 4, light)
    put(image, 11, 11, dark)
    for x, y in ((4, 3), (11, 3), (3, 4), (12, 4), (3, 11), (12, 11), (4, 12), (11, 12)):
        put(image, x, y, outline)
    return image


def draw_coins() -> Image.Image:
    image = new_icon(16, 17)
    coin = draw_coin()
    lower = coin.copy()
    image.alpha_composite(lower, (0, 1))
    image.alpha_composite(coin, (0, 0))
    # Dark seam so the two stacked coins stay readable at GUI scale.
    for x in range(4, 12):
        put(image, x, 12, (92, 56, 12, 255))
    return image


def draw_rep() -> Image.Image:
    image = new_icon(16, 16)
    fill = (86, 196, 214, 255)
    light = (168, 232, 240, 255)
    dark = (36, 112, 132, 255)
    outline = (16, 56, 68, 255)
    body = [
        (7, 2), (8, 2),
        (6, 3), (7, 3), (8, 3), (9, 3),
        (5, 4), (6, 4), (7, 4), (8, 4), (9, 4), (10, 4),
        (4, 5), (5, 5), (6, 5), (7, 5), (8, 5), (9, 5), (10, 5), (11, 5),
        (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (10, 6), (11, 6), (12, 6),
        (4, 7), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (11, 7),
        (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8),
        (6, 9), (7, 9), (8, 9), (9, 9),
        (6, 10), (9, 10),
        (5, 11), (6, 11), (9, 11), (10, 11),
        (5, 12), (10, 12),
    ]
    for x, y in body:
        put(image, x, y, fill)
    for x, y in ((7, 3), (6, 4), (5, 5), (4, 6)):
        put(image, x, y, light)
    for x, y in ((10, 7), (9, 8), (9, 9), (10, 11)):
        put(image, x, y, dark)
    for x, y in ((7, 1), (8, 1), (2, 6), (13, 6), (4, 12), (11, 12), (6, 13), (9, 13)):
        put(image, x, y, outline)
    return image


def draw_streak() -> Image.Image:
    image = new_icon(18, 21)
    core = (255, 236, 140, 255)
    mid = (255, 156, 36, 255)
    edge = (220, 64, 24, 255)
    dark = (120, 28, 12, 255)
    flame = {
        (8, 2): edge, (9, 2): edge,
        (7, 3): edge, (8, 3): mid, (9, 3): mid, (10, 3): edge,
        (6, 4): edge, (7, 4): mid, (8, 4): core, (9, 4): mid, (10, 4): mid, (11, 4): edge,
        (6, 5): mid, (7, 5): core, (8, 5): core, (9, 5): core, (10, 5): mid, (11, 5): edge,
        (5, 6): edge, (6, 6): mid, (7, 6): core, (8, 6): core, (9, 6): core, (10, 6): mid, (11, 6): mid, (12, 6): edge,
        (5, 7): mid, (6, 7): core, (7, 7): core, (8, 7): core, (9, 7): core, (10, 7): core, (11, 7): mid, (12, 7): edge,
        (5, 8): mid, (6, 8): mid, (7, 8): core, (8, 8): core, (9, 8): core, (10, 8): mid, (11, 8): mid, (12, 8): edge,
        (5, 9): edge, (6, 9): mid, (7, 9): mid, (8, 9): core, (9, 9): mid, (10, 9): mid, (11, 9): edge, (12, 9): dark,
        (6, 10): edge, (7, 10): mid, (8, 10): mid, (9, 10): mid, (10, 10): edge, (11, 10): dark,
        (6, 11): dark, (7, 11): edge, (8, 11): mid, (9, 11): edge, (10, 11): dark,
        (7, 12): dark, (8, 12): edge, (9, 12): dark,
        (8, 13): dark,
    }
    for (x, y), color in flame.items():
        put(image, x, y, color)
    return image


def draw_pencil() -> Image.Image:
    image = new_icon(8, 8)
    wood = (214, 168, 84, 255)
    tip = (236, 220, 176, 255)
    lead = (48, 48, 52, 255)
    band = (196, 72, 64, 255)
    metal = (168, 172, 180, 255)
    pixels = [
        (6, 0, tip), (7, 0, lead),
        (5, 1, wood), (6, 1, tip), (7, 1, tip),
        (4, 2, wood), (5, 2, wood), (6, 2, wood),
        (3, 3, wood), (4, 3, wood), (5, 3, wood),
        (2, 4, band), (3, 4, wood), (4, 4, wood),
        (1, 5, metal), (2, 5, band), (3, 5, wood),
        (0, 6, metal), (1, 6, metal), (2, 6, band),
        (0, 7, metal), (1, 7, metal),
    ]
    paint(image, pixels)
    return image


def draw_lock() -> Image.Image:
    image = new_icon(8, 8)
    body = (196, 156, 64, 255)
    light = (232, 196, 96, 255)
    dark = (120, 88, 28, 255)
    shackle = (168, 172, 180, 255)
    for x in range(2, 6):
        put(image, x, 1, shackle)
    put(image, 1, 2, shackle)
    put(image, 6, 2, shackle)
    put(image, 1, 3, shackle)
    put(image, 6, 3, shackle)
    for y in range(3, 8):
        for x in range(1, 7):
            put(image, x, y, body)
    for x in range(1, 7):
        put(image, x, 3, light)
        put(image, x, 7, dark)
    put(image, 3, 5, dark)
    put(image, 4, 5, dark)
    put(image, 3, 6, dark)
    return image


def draw_rank_block(fill: Color, light: Color, dark: Color) -> Image.Image:
    image = new_icon(12, 12)
    for y in range(12):
        for x in range(12):
            put(image, x, y, fill)
    for i in range(12):
        put(image, i, 0, light)
        put(image, 0, i, light)
        put(image, i, 11, dark)
        put(image, 11, i, dark)
    put(image, 0, 0, light)
    put(image, 11, 11, dark)
    # Minecraft grass/obsidian-style speckles, still hard pixels.
    put(image, 3, 3, light)
    put(image, 8, 4, dark)
    put(image, 5, 8, light)
    put(image, 9, 8, dark)
    return image


def main() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    save_icon(draw_coin(), "icon_coin.png")
    save_icon(draw_coins(), "icon_coins.png")
    save_icon(draw_rep(), "icon_rep.png")
    save_icon(draw_streak(), "icon_streak.png")
    save_icon(draw_pencil(), "icon_edit.png")
    save_icon(draw_lock(), "icon_lock.png")
    save_icon(draw_rank_block((196, 48, 48, 255), (232, 96, 88, 255), (112, 20, 20, 255)), "icon_rank_owner.png")
    save_icon(draw_rank_block((48, 92, 168, 255), (96, 148, 214, 255), (20, 44, 96, 255)), "icon_rank_mod.png")
    save_icon(draw_rank_block((168, 72, 196, 255), (214, 128, 232, 255), (88, 28, 112, 255)), "icon_rank_legend.png")
    save_icon(draw_rank_block((28, 24, 36, 255), (72, 64, 88, 255), (8, 6, 12, 255)), "icon_rank_vipplus.png")
    save_icon(draw_rank_block((132, 72, 176, 255), (176, 120, 214, 255), (72, 32, 104, 255)), "icon_rank_vip.png")
    member = draw_rank_block((110, 78, 42, 255), (92, 168, 64, 255), (72, 48, 24, 255))
    for y in range(1, 5):
        for x in range(1, 11):
            member.putpixel((x, y), (86, 164, 58, 255) if (x + y) % 3 else (108, 186, 72, 255))
    for x in range(12):
        member.putpixel((x, 0), (120, 188, 80, 255))
        member.putpixel((x, 4), (72, 120, 40, 255))
    save_icon(member, "icon_rank_member.png")
    for name in FRAMES:
        polish_frame(os.path.join(OUT_DIR, name))


if __name__ == "__main__":
    main()
