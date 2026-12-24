#!/usr/bin/env python3
"""Hand-drawn Minecraft pixel-art profile frames.

Every pixel is placed on the 438x283 canvas. There is no resampling, blur,
or palette quantization. Inner slot coordinates stay identical on all three
frames so Java widgets line up to the pixel.

    python3 addon/scripts/draw_pixel_frames.py
    python3 addon/scripts/draw_pixel_frames.py --previews /opt/cursor/artifacts
"""

from __future__ import annotations

import os
import sys
from typing import Dict, Iterable, List, Sequence, Tuple

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT_DIR = os.path.join(ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "gui")
PREVIEW_DIR = "/opt/cursor/artifacts"

CANVAS_W = 438
CANVAS_H = 283

SLOTS = {
    "header": (46, 27, 244, 23),
    "coin": (294, 28, 68, 21),
    "close": (367, 29, 21, 20),
    "portrait": (49, 55, 63, 67),
    "portraitHead": (57, 64, 48, 50),
    "flame": (118, 59, 86, 25),
    "rep": (211, 59, 87, 25),
    "rank": (305, 59, 81, 24),
    "bio": (114, 90, 173, 61),
    "bioEdit": (245, 134, 34, 14),
    "favorite": (288, 90, 101, 61),
    "favoriteEdit": (320, 134, 37, 14),
    "commentsTab": (51, 158, 109, 16),
    "framesTab": (165, 158, 108, 16),
    "list": (49, 175, 339, 48),
    "input": (48, 224, 256, 29),
    "send": (308, 229, 78, 21),
}

# Inner panel fills sampled by Java when covering Edit / Frames on other profiles.
PANEL = {
    "default_gray": (74, 73, 82, 255),
    "mossy_forest": (62, 52, 44, 255),
    "honey_oak": (75, 55, 39, 255),
}
BIO_FILL = {
    "default_gray": (49, 49, 57, 255),
    "mossy_forest": (42, 35, 30, 255),
    "honey_oak": (50, 37, 26, 255),
}
FAV_FILL = {
    "default_gray": (50, 50, 57, 255),
    "mossy_forest": (43, 35, 30, 255),
    "honey_oak": (51, 38, 26, 255),
}
LIST_FILL = {
    "default_gray": (51, 51, 58, 255),
    "mossy_forest": (44, 36, 31, 255),
    "honey_oak": (52, 38, 27, 255),
}
INNER_LINE = {
    "default_gray": (26, 25, 29, 255),
    "mossy_forest": (18, 14, 10, 255),
    "honey_oak": (18, 14, 10, 255),
}

Color = Tuple[int, int, int, int]
TRANSPARENT: Color = (0, 0, 0, 0)
OUTLINE: Color = (10, 10, 12, 255)
INK: Color = (14, 14, 18, 255)

# Minecraft-like palettes. No interpolated ramps.
SLATE = {
    "void": (13, 13, 16, 255),
    "dark": (36, 36, 42, 255),
    "mid": (58, 58, 66, 255),
    "base": (74, 73, 82, 255),
    "light": (106, 105, 114, 255),
    "hi": (154, 153, 162, 255),
    "rivet": (196, 196, 204, 255),
    "shadow": (28, 28, 32, 255),
}
MOSS = {
    "dark": (47, 94, 39, 255),
    "mid": (75, 139, 59, 255),
    "light": (116, 195, 84, 255),
    "vine": (38, 78, 32, 255),
}
STONE = {
    "dark": (74, 74, 74, 255),
    "mid": (110, 110, 110, 255),
    "light": (142, 142, 142, 255),
    "hi": (168, 168, 168, 255),
    "mortar": (58, 58, 58, 255),
}
WOOD = {
    "dark": (78, 48, 24, 255),
    "mid": (122, 78, 38, 255),
    "light": (164, 108, 52, 255),
    "hi": (196, 140, 72, 255),
    "grain": (96, 58, 28, 255),
}
OAK = {
    "dark": (90, 54, 24, 255),
    "mid": (140, 90, 42, 255),
    "light": (184, 124, 58, 255),
    "hi": (214, 158, 82, 255),
    "grain": (112, 68, 30, 255),
    "bark": (62, 38, 18, 255),
}
HONEY = {
    "shine": (255, 240, 166, 255),
    "gold": (247, 185, 40, 255),
    "shade": (217, 130, 24, 255),
    "outline": (110, 56, 8, 255),
}
BEE = {
    "body": (247, 185, 40, 255),
    "stripe": (42, 32, 18, 255),
    "wing": (220, 232, 240, 255),
    "eye": (18, 14, 10, 255),
}
FLOWER = {
    "petal": (236, 236, 228, 255),
    "center": (247, 185, 40, 255),
    "stem": (75, 139, 59, 255),
    "pot": (140, 90, 42, 255),
    "pot_dark": (90, 54, 24, 255),
}


def rgba(hex_color: str) -> Color:
    value = hex_color.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), 255)


class Canvas:
    def __init__(self, width: int = CANVAS_W, height: int = CANVAS_H) -> None:
        self.width = width
        self.height = height
        self.pixels = [[TRANSPARENT for _ in range(width)] for _ in range(height)]

    def put(self, x: int, y: int, color: Color) -> None:
        if 0 <= x < self.width and 0 <= y < self.height and color[3] > 0:
            self.pixels[y][x] = color

    def get(self, x: int, y: int) -> Color:
        if 0 <= x < self.width and 0 <= y < self.height:
            return self.pixels[y][x]
        return TRANSPARENT

    def fill(self, x: int, y: int, w: int, h: int, color: Color) -> None:
        for py in range(y, y + h):
            for px in range(x, x + w):
                self.put(px, py, color)

    def hline(self, x: int, y: int, w: int, color: Color) -> None:
        for px in range(x, x + w):
            self.put(px, y, color)

    def vline(self, x: int, y: int, h: int, color: Color) -> None:
        for py in range(y, y + h):
            self.put(x, py, color)

    def rect(self, x: int, y: int, w: int, h: int, color: Color) -> None:
        self.hline(x, y, w, color)
        self.hline(x, y + h - 1, w, color)
        self.vline(x, y, h, color)
        self.vline(x + w - 1, y, h, color)

    def blit(self, sprite: Sequence[str], x: int, y: int, palette: Dict[str, Color]) -> None:
        for row, line in enumerate(sprite):
            for col, key in enumerate(line):
                if key == "." or key == " ":
                    continue
                color = palette.get(key)
                if color is not None:
                    self.put(x + col, y + row, color)

    def image(self) -> Image.Image:
        image = Image.new("RGBA", (self.width, self.height), TRANSPARENT)
        px = image.load()
        for y in range(self.height):
            for x in range(self.width):
                px[x, y] = self.pixels[y][x]
        return image


def hash2(x: int, y: int, salt: int) -> int:
    return (x * 374761393 + y * 668265263 + salt * 1274126177) & 0xFFFFFFFF


def pick(palette: Sequence[Color], x: int, y: int, salt: int) -> Color:
    return palette[hash2(x, y, salt) % len(palette)]


def dither_fill(canvas: Canvas, x: int, y: int, w: int, h: int, colors: Sequence[Color], salt: int) -> None:
    for py in range(y, y + h):
        for px in range(x, x + w):
            canvas.put(px, py, pick(colors, px, py, salt))


def raised(canvas: Canvas, x: int, y: int, w: int, h: int, fill: Color, hi: Color, sh: Color, outline: Color = OUTLINE) -> None:
    canvas.fill(x, y, w, h, fill)
    canvas.rect(x, y, w, h, outline)
    canvas.hline(x + 1, y + 1, w - 2, hi)
    canvas.vline(x + 1, y + 1, h - 2, hi)
    canvas.hline(x + 1, y + h - 2, w - 2, sh)
    canvas.vline(x + w - 2, y + 1, h - 2, sh)
    canvas.put(x, y, outline)
    canvas.put(x + w - 1, y, outline)
    canvas.put(x, y + h - 1, outline)
    canvas.put(x + w - 1, y + h - 1, outline)


def inset(canvas: Canvas, x: int, y: int, w: int, h: int, fill: Color, hi: Color, sh: Color, outline: Color = OUTLINE) -> None:
    canvas.fill(x, y, w, h, fill)
    canvas.rect(x, y, w, h, outline)
    canvas.hline(x + 1, y + 1, w - 2, sh)
    canvas.vline(x + 1, y + 1, h - 2, sh)
    canvas.hline(x + 1, y + h - 2, w - 2, hi)
    canvas.vline(x + w - 2, y + 1, h - 2, hi)


def rivet(canvas: Canvas, x: int, y: int, hi: Color, mid: Color, dark: Color) -> None:
    canvas.put(x, y, dark)
    canvas.put(x + 1, y, hi)
    canvas.put(x, y + 1, mid)
    canvas.put(x + 1, y + 1, dark)


def draw_inner(canvas: Canvas, frame_id: str) -> None:
    panel = PANEL[frame_id]
    bio = BIO_FILL[frame_id]
    fav = FAV_FILL[frame_id]
    listing = LIST_FILL[frame_id]
    line = INNER_LINE[frame_id]
    hi = (138, 137, 148, 255) if frame_id == "default_gray" else (138, 112, 88, 255)
    sh = line

    # Shared inner chrome. Slot boxes match GuiSlots exactly.
    raised(canvas, *SLOTS["header"], (58, 58, 66, 255) if frame_id == "default_gray" else panel, hi, sh)
    raised(canvas, *SLOTS["coin"], (168, 122, 36, 255), (232, 196, 96, 255), (106, 74, 24, 255))
    raised(canvas, *SLOTS["close"], (148, 43, 43, 255), (196, 84, 84, 255), (90, 21, 21, 255))
    inset(canvas, *SLOTS["portrait"], INK, hi, sh)
    raised(canvas, *SLOTS["flame"], (168, 112, 36, 255), (232, 196, 96, 255), (106, 74, 24, 255))
    raised(canvas, *SLOTS["rep"], (36, 92, 108, 255), (126, 200, 212, 255), (36, 88, 104, 255))
    raised(canvas, *SLOTS["rank"], (42, 122, 52, 255), (111, 207, 120, 255), (30, 90, 40, 255))
    inset(canvas, *SLOTS["bio"], bio, hi, sh)
    inset(canvas, *SLOTS["favorite"], fav, hi, sh)
    raised(canvas, *SLOTS["bioEdit"], (58, 58, 66, 255), (106, 106, 116, 255), (42, 42, 48, 255))
    raised(canvas, *SLOTS["favoriteEdit"], (58, 58, 66, 255), (106, 106, 116, 255), (42, 42, 48, 255))
    raised(canvas, *SLOTS["commentsTab"], (42, 78, 112, 255), (126, 176, 212, 255), (42, 74, 104, 255))
    raised(canvas, *SLOTS["framesTab"], (122, 92, 52, 255), (196, 160, 112, 255), (90, 64, 48, 255))
    inset(canvas, *SLOTS["list"], listing, hi, sh)
    # Lower comment composer is drawn in Java only on other players' profiles.
    canvas.fill(46, 223, 344, 32, panel)

    # Close X, drawn as hard pixels.
    cx, cy, cw, ch = SLOTS["close"]
    for i in range(7):
        canvas.put(cx + 7 + i, cy + 6 + i, (245, 245, 245, 255))
        canvas.put(cx + 13 - i, cy + 6 + i, (245, 245, 245, 255))

    # Keep the inner bottom line Java restores after covering Edit pills.
    canvas.hline(114, 147, 173, line)
    canvas.hline(288, 147, 101, line)


def frame_box(frame_id: str) -> Tuple[int, int, int, int]:
    if frame_id == "default_gray":
        return 34, 16, 368, 250
    if frame_id == "mossy_forest":
        return 30, 12, 376, 258
    return 28, 10, 380, 262


def deepslate_tile(canvas: Canvas, x: int, y: int, w: int, h: int, salt: int) -> None:
    for py in range(y, y + h):
        for px in range(x, x + w):
            n = hash2(px // 2, py // 2, salt) % 5
            if n == 0:
                color = SLATE["dark"]
            elif n == 1:
                color = SLATE["light"]
            else:
                color = SLATE["mid"]
            canvas.put(px, py, color)
    if w > 3 and h > 3 and hash2(x, y, salt) % 3 == 0:
        canvas.put(x + 1, y + 1, SLATE["hi"])
        canvas.put(x + 2, y + 2, SLATE["dark"])


def rivet3(canvas: Canvas, x: int, y: int) -> None:
    canvas.put(x + 1, y, SLATE["rivet"])
    canvas.put(x, y + 1, SLATE["hi"])
    canvas.put(x + 1, y + 1, SLATE["light"])
    canvas.put(x + 2, y + 1, SLATE["dark"])
    canvas.put(x + 1, y + 2, SLATE["void"])


def draw_gray_frame(canvas: Canvas) -> None:
    x, y, w, h = frame_box("default_gray")
    for ty in range(y, y + h, 4):
        for tx in range(x, x + w, 4):
            deepslate_tile(canvas, tx, ty, min(4, x + w - tx), min(4, y + h - ty), 11)
    canvas.rect(x, y, w, h, OUTLINE)
    canvas.hline(x + 1, y + 1, w - 2, SLATE["hi"])
    canvas.vline(x + 1, y + 1, h - 2, SLATE["hi"])
    canvas.hline(x + 1, y + h - 2, w - 2, SLATE["shadow"])
    canvas.vline(x + w - 2, y + 1, h - 2, SLATE["shadow"])
    canvas.rect(x + 4, y + 4, w - 8, h - 8, SLATE["void"])
    canvas.hline(x + 5, y + 5, w - 10, SLATE["light"])
    canvas.vline(x + 5, y + 5, h - 10, SLATE["light"])
    canvas.hline(x + 5, y + h - 6, w - 10, SLATE["dark"])
    canvas.vline(x + w - 6, y + 5, h - 10, SLATE["dark"])
    canvas.fill(x + 6, y + 6, w - 12, h - 12, PANEL["default_gray"])
    rivet3(canvas, x + 2, y + 2)
    rivet3(canvas, x + w - 5, y + 2)
    rivet3(canvas, x + 2, y + h - 5)
    rivet3(canvas, x + w - 5, y + h - 5)


def cobble_stone(canvas: Canvas, x: int, y: int, w: int, h: int, salt: int) -> None:
    canvas.fill(x, y, w, h, STONE["mortar"])
    inset_x = x + 1
    inset_y = y + 1
    inset_w = max(1, w - 2)
    inset_h = max(1, h - 2)
    for py in range(inset_y, inset_y + inset_h):
        for px in range(inset_x, inset_x + inset_w):
            n = hash2(px, py, salt) % 6
            if n == 0:
                color = STONE["dark"]
            elif n == 1:
                color = STONE["light"]
            elif n == 2:
                color = STONE["hi"]
            else:
                color = STONE["mid"]
            canvas.put(px, py, color)
    canvas.hline(inset_x, inset_y, inset_w, STONE["hi"])
    canvas.vline(inset_x, inset_y, inset_h, STONE["light"])
    canvas.hline(inset_x, inset_y + inset_h - 1, inset_w, STONE["dark"])
    canvas.vline(inset_x + inset_w - 1, inset_y, inset_h, STONE["dark"])


def moss_cluster(canvas: Canvas, x: int, y: int, salt: int) -> None:
    pattern = (
        "...mmmm...",
        "..mMMMMm..",
        ".mMMLLMMm.",
        "mMMLLLLMMm",
        ".mMMLLMMm.",
        "..mMMm....",
        "...mm.....",
    )
    palette = {"m": MOSS["dark"], "M": MOSS["mid"], "L": MOSS["light"]}
    ox = (hash2(x, y, salt) % 3) - 1
    canvas.blit(pattern, x + ox, y, palette)


def vine(canvas: Canvas, x: int, y: int, length: int, salt: int) -> None:
    for i in range(length):
        sway = 1 if hash2(x, y + i, salt) % 4 == 0 else 0
        canvas.put(x + sway, y + i, OUTLINE)
        canvas.put(x + sway + 1, y + i, MOSS["vine"])
        canvas.put(x + sway + 2, y + i, MOSS["dark"] if i % 2 == 0 else MOSS["mid"])
        canvas.put(x + sway + 3, y + i, OUTLINE)
        if i % 4 == 2:
            leaf(canvas, x + sway - 3, y + i)
        if i % 4 == 0 and i > 0:
            leaf(canvas, x + sway + 3, y + i)


def leaf(canvas: Canvas, x: int, y: int) -> None:
    sprite = (
        ".LLL.",
        "LMMML",
        "LM.ML",
        ".MMM.",
        "..M..",
    )
    canvas.blit(sprite, x, y, {"L": MOSS["light"], "M": MOSS["mid"]})
    canvas.put(x + 2, y + 2, MOSS["dark"])
    canvas.put(x + 1, y + 1, OUTLINE)
    canvas.put(x + 3, y + 1, OUTLINE)


def draw_forest_frame(canvas: Canvas) -> None:
    x, y, w, h = frame_box("mossy_forest")
    # Irregular cobble rim, 7-9px stones.
    by = y
    row = 0
    while by < y + h:
        bh = 7 + (row % 3)
        if by + bh > y + h:
            bh = y + h - by
        bx = x
        col = 0
        while bx < x + w:
            bw = 7 + ((row + col) % 3)
            if bx + bw > x + w:
                bw = x + w - bx
            cobble_stone(canvas, bx, by, bw, bh, 21 + row * 3 + col)
            bx += bw
            col += 1
        by += bh
        row += 1
    canvas.rect(x, y, w, h, OUTLINE)
    # Wood inner trim, 3px thick.
    canvas.fill(x + 5, y + 5, w - 10, 3, WOOD["mid"])
    canvas.fill(x + 5, y + h - 8, w - 10, 3, WOOD["mid"])
    canvas.fill(x + 5, y + 5, 3, h - 10, WOOD["mid"])
    canvas.fill(x + w - 8, y + 5, 3, h - 10, WOOD["mid"])
    canvas.hline(x + 5, y + 5, w - 10, WOOD["hi"])
    canvas.vline(x + 5, y + 5, h - 10, WOOD["light"])
    canvas.hline(x + 5, y + h - 6, w - 10, WOOD["dark"])
    canvas.vline(x + w - 6, y + 5, h - 10, WOOD["dark"])
    canvas.rect(x + 4, y + 4, w - 8, h - 8, WOOD["dark"])
    canvas.fill(x + 8, y + 8, w - 16, h - 16, PANEL["mossy_forest"])

    # Moss and vines sit on the cobble/wood rim and hang downward over the edges.
    for px in range(x + 6, x + w - 16, 20):
        moss_cluster(canvas, px, y, 5)
        moss_cluster(canvas, px + 8, y + h - 8, 9)
    for py in range(y + 18, y + h - 22, 24):
        moss_cluster(canvas, x, py, 12)
        moss_cluster(canvas, x + w - 11, py + 5, 13)

    for px, length in ((58, 8), (108, 9), (162, 8), (220, 9), (278, 8), (334, 9)):
        vine(canvas, px, y, length, px)
        leaf(canvas, px - 1, y + length - 1)
    vine(canvas, x + 1, y + 42, 18, 2)
    vine(canvas, x + w - 5, y + 54, 16, 3)
    vine(canvas, x + 1, y + 132, 16, 4)
    vine(canvas, x + w - 5, y + 158, 18, 5)
    leaf(canvas, x - 1, y + 62)
    leaf(canvas, x + w - 4, y + 74)
    leaf(canvas, 86, y - 1)
    leaf(canvas, 248, y - 1)
    leaf(canvas, 352, y - 1)


def oak_plank_band(canvas: Canvas, x: int, y: int, w: int, h: int, salt: int) -> None:
    canvas.fill(x, y, w, h, OAK["mid"])
    canvas.hline(x, y, w, OAK["bark"])
    canvas.hline(x, y + h - 1, w, OAK["dark"])
    canvas.hline(x, y + 1, w, OAK["hi"])
    for px in range(x + 3, x + w - 2, 7):
        gy = y + 3 + (hash2(px, y, salt) % max(1, h - 5))
        canvas.hline(px, gy, 4, OAK["grain"])
        canvas.put(px + 2, gy + 1, OAK["dark"])
    for px in range(x + 10, x + w - 4, 28):
        canvas.vline(px, y + 2, h - 4, OAK["grain"])


def honey_pool(canvas: Canvas, x: int, y: int, w: int) -> None:
    canvas.hline(x, y, w, HONEY["outline"])
    canvas.hline(x + 1, y + 1, w - 2, HONEY["gold"])
    canvas.hline(x + 2, y + 1, max(1, w - 6), HONEY["shine"])
    canvas.hline(x + 1, y + 2, w - 2, HONEY["shade"])
    canvas.hline(x, y + 3, w, HONEY["outline"])


def honey_drip(canvas: Canvas, x: int, y: int, length: int) -> None:
    # 7px-wide golden drip with a 1px outline and a specular shine.
    canvas.hline(x + 1, y, 5, HONEY["outline"])
    canvas.put(x, y + 1, HONEY["outline"])
    canvas.put(x + 6, y + 1, HONEY["outline"])
    canvas.hline(x + 1, y + 1, 5, HONEY["gold"])
    canvas.put(x + 2, y + 1, HONEY["shine"])
    canvas.put(x + 3, y + 1, HONEY["shine"])
    for i in range(2, length):
        width = 7 if i < length - 3 else (5 if i < length - 1 else 3)
        left = x + (7 - width) // 2
        canvas.put(left, y + i, HONEY["outline"])
        canvas.put(left + width - 1, y + i, HONEY["outline"])
        for px in range(left + 1, left + width - 1):
            canvas.put(px, y + i, HONEY["gold"] if i < length - 2 else HONEY["shade"])
        if i == 2:
            canvas.put(left + 2, y + i, HONEY["shine"])
    canvas.put(x + 3, y + length, HONEY["outline"])
    canvas.put(x + 2, y + length, HONEY["shade"])
    canvas.put(x + 4, y + length, HONEY["outline"])
    canvas.put(x + 3, y + length + 1, HONEY["outline"])


def honeycomb(canvas: Canvas, x: int, y: int) -> None:
    cells = (
        "..HHH.HHH..",
        ".HGGG HGGGH",
        "HGGGsHGGGsH",
        "HGsssHGsssH",
        ".HGGG HGGGH",
        "..HHH.HHH..",
        ".HGGG HGGGH",
        "HGGGsHGGGsH",
        "HGsssHGsssH",
        ".HGGG HGGGH",
        "..HHH.HHH..",
    )
    canvas.blit(cells, x, y, {"H": HONEY["outline"], "G": HONEY["gold"], "s": HONEY["shade"], " ": TRANSPARENT})
    canvas.put(x + 3, y + 2, HONEY["shine"])
    canvas.put(x + 8, y + 2, HONEY["shine"])


def oak_branch(canvas: Canvas, x: int, y: int, length: int, grow_right: bool) -> None:
    step = 1 if grow_right else -1
    for i in range(length):
        px = x + i * step
        canvas.put(px, y, OAK["bark"])
        canvas.put(px, y + 1, OAK["mid"])
        canvas.put(px, y + 2, OAK["dark"])
        canvas.put(px, y + 3, OUTLINE)
        if i % 4 == 2:
            canvas.put(px, y - 1, OAK["light"])
    tip = x + (length - 1) * step
    canvas.put(tip, y + 1, OAK["hi"])


def beehive(canvas: Canvas, x: int, y: int) -> None:
    sprite = (
        "......OO......",
        ".....OkkO.....",
        "....OOOOOO....",
        "...OGGGGGGO...",
        "..OGssssssGO..",
        ".OGGssssssGGO.",
        ".OGssOOOOssGO.",
        ".OGssOkkOssGO.",
        ".OGssOOOOssGO.",
        ".OGGssssssGGO.",
        "..OGssssssGO..",
        "...OGGGGGGO...",
        "....OOOOOO....",
        "......OO......",
    )
    canvas.blit(
        sprite,
        x,
        y,
        {"O": HONEY["outline"], "G": HONEY["gold"], "s": HONEY["shade"], "k": (42, 28, 12, 255)},
    )
    canvas.put(x + 5, y + 4, HONEY["shine"])
    canvas.put(x + 6, y + 4, HONEY["shine"])


def bee(canvas: Canvas, x: int, y: int, facing_left: bool) -> None:
    sprite = (
        ".WW...WW..",
        "WWBBBBBWW.",
        ".BBSSSBB..",
        ".BBSSSBB..",
        "..BBBBB...",
        "...BBB....",
        "....B.....",
    )
    canvas.blit(sprite, x, y, {"W": BEE["wing"], "B": BEE["body"], "S": BEE["stripe"]})
    canvas.put(x + (2 if facing_left else 6), y + 2, BEE["eye"])
    canvas.put(x + (1 if facing_left else 7), y + 2, OUTLINE)


def flower_pot(canvas: Canvas, x: int, y: int) -> None:
    sprite = (
        "....P.P....",
        "...PPPPP...",
        "..PPcPcPP..",
        "...PPcPP...",
        "....SSS....",
        ".....S.....",
        "...TTTTT...",
        "..TdddddT..",
        "..TTTTTTT..",
        "...TTTTT...",
        "....TTT....",
    )
    canvas.blit(
        sprite,
        x,
        y,
        {
            "P": FLOWER["petal"],
            "c": FLOWER["center"],
            "S": FLOWER["stem"],
            "T": FLOWER["pot"],
            "d": FLOWER["pot_dark"],
        },
    )
    canvas.put(x + 4, y + 1, OUTLINE)
    canvas.put(x + 6, y + 1, OUTLINE)


def wood_shelf(canvas: Canvas, x: int, y: int, w: int) -> None:
    canvas.fill(x, y, w, 3, OAK["mid"])
    canvas.hline(x, y, w, OAK["hi"])
    canvas.hline(x, y + 2, w, OAK["dark"])
    canvas.rect(x, y, w, 3, OUTLINE)
    canvas.put(x + 1, y + 3, OAK["bark"])
    canvas.put(x + w - 2, y + 3, OAK["bark"])


def draw_honey_frame(canvas: Canvas) -> None:
    x, y, w, h = frame_box("honey_oak")
    for by in range(y, y + h, 8):
        oak_plank_band(canvas, x, by, w, min(8, y + h - by), 31)
    # Vertical plank seams on the side rails.
    canvas.vline(x + 7, y + 1, h - 2, OAK["grain"])
    canvas.vline(x + w - 8, y + 1, h - 2, OAK["grain"])
    canvas.rect(x, y, w, h, OUTLINE)
    canvas.hline(x + 1, y + 1, w - 2, OAK["hi"])
    canvas.vline(x + 1, y + 1, h - 2, OAK["light"])
    canvas.hline(x + 1, y + h - 2, w - 2, OAK["bark"])
    canvas.vline(x + w - 2, y + 1, h - 2, OAK["bark"])
    canvas.rect(x + 6, y + 6, w - 12, h - 12, OAK["dark"])
    canvas.fill(x + 8, y + 8, w - 16, h - 16, PANEL["honey_oak"])

    # Honey sits on the top oak rim and drips downward over the border.
    honey_pool(canvas, 52, y, 26)
    honey_pool(canvas, 124, y, 22)
    honey_pool(canvas, 214, y, 28)
    honey_pool(canvas, 308, y, 24)
    honey_drip(canvas, 58, y + 2, 8)
    honey_drip(canvas, 98, y + 2, 9)
    honey_drip(canvas, 146, y + 2, 8)
    honey_drip(canvas, 190, y + 2, 9)
    honey_drip(canvas, 246, y + 2, 8)
    honey_drip(canvas, 296, y + 2, 9)
    honey_drip(canvas, 342, y + 2, 8)

    # Branches grow out of the left and right oak rails.
    oak_branch(canvas, x, y + 68, 16, False)
    oak_branch(canvas, x + w - 1, y + 72, 16, True)
    beehive(canvas, x - 14, y + 72)
    beehive(canvas, x + w, y + 76)
    bee(canvas, x - 12, y + 90, True)
    bee(canvas, x + w + 2, y + 94, False)
    bee(canvas, x - 11, y + 108, True)
    bee(canvas, x + w + 1, y + 112, False)

    wood_shelf(canvas, x - 12, y + 142, 16)
    wood_shelf(canvas, x + w - 4, y + 146, 16)
    flower_pot(canvas, x - 10, y + 131)
    flower_pot(canvas, x + w - 2, y + 135)

    honeycomb(canvas, x + 2, y + h - 14)
    honeycomb(canvas, x + w - 13, y + h - 14)


def draw_frame(frame_id: str) -> Image.Image:
    canvas = Canvas()
    if frame_id == "default_gray":
        draw_gray_frame(canvas)
    elif frame_id == "mossy_forest":
        draw_forest_frame(canvas)
    else:
        draw_honey_frame(canvas)
    draw_inner(canvas, frame_id)
    return canvas.image()


def write_icon(path: str, sprite: Sequence[str], palette: Dict[str, Color]) -> None:
    height = len(sprite)
    width = len(sprite[0])
    image = Image.new("RGBA", (width, height), TRANSPARENT)
    px = image.load()
    for y, line in enumerate(sprite):
        for x, key in enumerate(line):
            if key != ".":
                px[x, y] = palette[key]
    image.save(path)


def write_icons() -> None:
    coin = (
        "................",
        ".....OOOOOO.....",
        "...OOyyyyyyOO...",
        "..OyYYyyyyYYyO..",
        ".OyYyyyyyyyyYyO.",
        ".OyyyyYYyyyyyyO.",
        ".OyyyyyyyyyyyyO.",
        ".OyyyyYYyyyyyyO.",
        ".OyYyyyyyyyyYyO.",
        "..OyYYyyyyYYyO..",
        "...OOssssssOO...",
        ".....OOOOOO.....",
        "................",
        "................",
        "................",
        "................",
    )
    coins = (
        "................",
        ".....OOOOOO.....",
        "...OOyyyyyyOO...",
        "..OyYYyyyyYYyO..",
        ".OyYyyyyyyyyYyO.",
        ".OyyyyYYyyyyyyO.",
        ".OyyyyyyyyyyyyO.",
        ".OyyyyYYyyyyyyO.",
        ".OyYyyyyyyyyYyO.",
        "..OyYYyyyyYYyO..",
        "...OOssssssOO...",
        "..OOssssssOO....",
        ".OOssssssOO.....",
        "..OOOOOOOO......",
        "................",
        "................",
        "................",
    )
    flame = (
        "..................",
        "........RR........",
        ".......RFFR.......",
        "......RFFFFR......",
        ".....RFFYYFFR.....",
        ".....RFYYYYFR.....",
        "....RFFYYYYFFR....",
        "....RFYYWWYYFR....",
        "....RFYWWWWYFR....",
        "....RFYYWWYYFR....",
        ".....RFYYYYFR.....",
        ".....RFFYYFFR.....",
        "......RFFFFR......",
        ".......RFFR.......",
        "........RR........",
        "..................",
        "..................",
        "..................",
        "..................",
        "..................",
        "..................",
    )
    star = (
        "................",
        ".......CC.......",
        "......CWWC......",
        "......CWWC......",
        ".CCCCCCWWCCCCCC.",
        "..CWWWWWWWWWWC..",
        "...CWWWWWWWWC...",
        "....CWWWWWWC....",
        "...CWWCWWCWWC...",
        "..CWWC....CWWC..",
        ".CCC........CCC.",
        "................",
        "................",
        "................",
        "................",
        "................",
    )
    pencil = (
        "......YY",
        ".....YPY",
        "....YPY.",
        "...YPY..",
        "..YPY...",
        ".RPY....",
        "RP......",
        "R.......",
    )
    lock = (
        "..OOOO..",
        ".O....O.",
        ".O....O.",
        "OOOOOOOO",
        "OYYYYYYO",
        "OYYKKYYO",
        "OYYYYYYO",
        "OOOOOOOO",
    )
    write_icon(os.path.join(OUT_DIR, "icon_coin.png"), coin, {
        "O": (110, 72, 12, 255), "y": (232, 176, 40, 255), "Y": (255, 224, 96, 255), "s": (168, 112, 24, 255),
    })
    write_icon(os.path.join(OUT_DIR, "icon_coins.png"), coins, {
        "O": (110, 72, 12, 255), "y": (232, 176, 40, 255), "Y": (255, 224, 96, 255), "s": (168, 112, 24, 255),
    })
    write_icon(os.path.join(OUT_DIR, "icon_streak.png"), flame, {
        "R": (168, 36, 16, 255), "F": (232, 92, 24, 255), "Y": (255, 196, 48, 255), "W": (255, 244, 180, 255),
    })
    write_icon(os.path.join(OUT_DIR, "icon_rep.png"), star, {
        "C": (24, 92, 112, 255), "W": (150, 220, 230, 255),
    })
    write_icon(os.path.join(OUT_DIR, "icon_edit.png"), pencil, {
        "Y": (232, 196, 96, 255), "P": (196, 140, 72, 255), "R": (168, 64, 48, 255),
    })
    write_icon(os.path.join(OUT_DIR, "icon_lock.png"), lock, {
        "O": (42, 42, 48, 255), "Y": (196, 160, 72, 255), "K": (42, 32, 18, 255),
    })

    def save_rank(name: str, top: Color, hi: Color, side: Color, dark: Color) -> None:
        sprite = [
            "..OOOOOOOO..",
            ".OTTTTTTTTO.",
            "OTLLLLLLLLTO",
            "OTLTTTTTTlTO",
            "OTLTTTTTTlTO",
            "OTLTTTTTTlTO",
            "OTLTTTTTTlTO",
            "OTLLLLLLLlTO",
            ".OTTTTTTTtO.",
            "..OSSSSSSO..",
            "..OSSSSSSO..",
            "...OOOOOO...",
        ]
        write_icon(os.path.join(OUT_DIR, name), sprite, {
            "O": dark, "T": top, "L": hi, "l": side, "t": side, "S": side,
        })

    save_rank("icon_rank_owner.png", (196, 36, 42, 255), (232, 84, 84, 255), (140, 24, 28, 255), (42, 10, 12, 255))
    save_rank("icon_rank_mod.png", (42, 132, 196, 255), (96, 176, 224, 255), (28, 88, 140, 255), (12, 28, 42, 255))
    save_rank("icon_rank_legend.png", (214, 168, 36, 255), (247, 214, 96, 255), (156, 112, 24, 255), (42, 28, 8, 255))
    save_rank("icon_rank_vipplus.png", (48, 36, 64, 255), (92, 72, 112, 255), (28, 20, 40, 255), (10, 8, 14, 255))
    save_rank("icon_rank_vip.png", (132, 72, 176, 255), (176, 112, 212, 255), (88, 44, 124, 255), (28, 12, 40, 255))
    # Grass block: green top, dirt sides.
    grass = [
        "..OOOOOOOO..",
        ".OGGGGGGGGO.",
        "OGLLLLLLLLGO",
        "OGLGGGGGGlGO",
        "OGLGGGGGGlGO",
        "ODLDDDDDDlDO",
        "ODLDDDDDDlDO",
        "ODDDDDDDDDDO",
        ".ODDDDDDDDO.",
        "..OSSSSSSO..",
        "..OSSSSSSO..",
        "...OOOOOO...",
    ]
    write_icon(os.path.join(OUT_DIR, "icon_rank_member.png"), grass, {
        "O": (28, 22, 14, 255),
        "G": (75, 139, 59, 255),
        "L": (116, 195, 84, 255),
        "l": (47, 94, 39, 255),
        "D": (122, 78, 38, 255),
        "S": (90, 54, 24, 255),
    })


def font(size: int) -> ImageFont.ImageFont:
    for path in (
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
    ):
        if os.path.exists(path):
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def sample_head(size: int) -> Image.Image:
    face = Image.new("RGBA", (8, 8), (0, 0, 0, 0))
    pixels = face.load()
    skin = (198, 134, 88, 255)
    hair = (46, 32, 22, 255)
    eye = (56, 40, 120, 255)
    mouth = (120, 72, 52, 255)
    for y in range(8):
        for x in range(8):
            pixels[x, y] = skin
    for x in range(8):
        pixels[x, 0] = hair
        pixels[x, 1] = hair
    pixels[0, 2] = hair
    pixels[7, 2] = hair
    pixels[2, 3] = eye
    pixels[5, 3] = eye
    pixels[3, 5] = mouth
    pixels[4, 5] = mouth
    return face.resize((size, size), Image.Resampling.NEAREST)


def draw_centered(draw: ImageDraw.ImageDraw, text: str, box: Tuple[int, int, int, int], fill, size: int) -> None:
    x, y, w, h = box
    draw.text((x + w / 2, y + h / 2), text, font=font(size), fill=fill, anchor="mm")


def compose_preview(
    frame: Image.Image,
    path: str,
    scale: int = 3,
    frames_tab: bool = False,
    thumbs: Dict[str, Image.Image] | None = None,
    frame_id: str = "default_gray",
) -> None:
    top = 18
    canvas = Image.new("RGBA", (frame.width * scale, frame.height * scale + top * 2), (28, 32, 40, 255))
    art = frame.resize((frame.width * scale, frame.height * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(art, (0, top))
    draw = ImageDraw.Draw(canvas)

    def box(name: str) -> Tuple[int, int, int, int]:
        x, y, w, h = SLOTS[name]
        return (x * scale, top + y * scale, w * scale, h * scale)

    coins = Image.open(os.path.join(OUT_DIR, "icon_coins.png")).convert("RGBA")
    flame = Image.open(os.path.join(OUT_DIR, "icon_streak.png")).convert("RGBA")
    star = Image.open(os.path.join(OUT_DIR, "icon_rep.png")).convert("RGBA")
    rank = Image.open(os.path.join(OUT_DIR, "icon_rank_owner.png")).convert("RGBA")
    pencil = Image.open(os.path.join(OUT_DIR, "icon_edit.png")).convert("RGBA")

    head_box = box("portraitHead")
    head = sample_head(min(head_box[2], head_box[3]) - 4)
    canvas.alpha_composite(head, (head_box[0] + (head_box[2] - head.width) // 2, head_box[1] + (head_box[3] - head.height) // 2))

    white = (245, 245, 245, 255)
    gold = (255, 214, 96, 255)
    aqua = (150, 220, 230, 255)
    muted = (210, 210, 210, 255)
    draw_centered(draw, "PROFIL VON JOXOTV", box("header"), white, 16)
    coin_icon = coins.resize((16 * scale, 17 * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(coin_icon, (box("coin")[0] + 4 * scale, box("coin")[1] + 2 * scale))
    draw_centered(draw, "128", (box("coin")[0] + 18 * scale, box("coin")[1], box("coin")[2] - 20 * scale, box("coin")[3]), gold, 14)
    flame_icon = flame.resize((18 * scale, 21 * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(flame_icon, (box("flame")[0] + 4 * scale, box("flame")[1] + 2 * scale))
    draw_centered(draw, "STREAK 4", (box("flame")[0] + 20 * scale, box("flame")[1], box("flame")[2] - 22 * scale, box("flame")[3]), gold, 13)
    star_icon = star.resize((12 * scale, 12 * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(star_icon, (box("rep")[0] + 6 * scale, box("rep")[1] + 6 * scale))
    draw_centered(draw, "REP +12", (box("rep")[0] + 16 * scale, box("rep")[1], box("rep")[2] - 18 * scale, box("rep")[3]), aqua, 13)
    rank_icon = rank.resize((12 * scale, 12 * scale), Image.Resampling.NEAREST)
    rank_box = box("rank")
    canvas.alpha_composite(rank_icon, (rank_box[0] + 10 * scale, rank_box[1] + 6 * scale))
    draw_centered(draw, "OWNER", (rank_box[0] + 18 * scale, rank_box[1], rank_box[2] - 16 * scale, rank_box[3]), white, 13)

    bio = box("bio")
    draw_centered(draw, "Beschreibung", (bio[0], bio[1] + 4 * scale, bio[2], 10 * scale), (200, 205, 214, 255), 12)
    draw.text((bio[0] + 8 * scale, bio[1] + 18 * scale), "Builder of cozy bases.", font=font(13), fill=white)
    fav = box("favorite")
    draw_centered(draw, "Lieblingsperson", (fav[0], fav[1] + 4 * scale, fav[2], 10 * scale), (200, 205, 214, 255), 11)
    fav_size = 20 * scale
    draw.rectangle(
        (fav[0] + (fav[2] - fav_size) // 2, fav[1] + 16 * scale, fav[0] + (fav[2] + fav_size) // 2 - 1, fav[1] + 16 * scale + fav_size - 1),
        fill=(14, 14, 18, 255),
        outline=(26, 26, 30, 255),
    )
    draw_centered(draw, "Niemand", (fav[0], fav[1] + 38 * scale, fav[2], 8 * scale), muted, 12)
    pencil_icon = pencil.resize((7 * scale, 7 * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(pencil_icon, (box("bioEdit")[0] + 2 * scale, box("bioEdit")[1] + 3 * scale))
    draw_centered(draw, "Edit", (box("bioEdit")[0] + 6 * scale, box("bioEdit")[1], box("bioEdit")[2] - 6 * scale, box("bioEdit")[3]), white, 11)
    canvas.alpha_composite(pencil_icon, (box("favoriteEdit")[0] + 2 * scale, box("favoriteEdit")[1] + 3 * scale))
    draw_centered(draw, "Edit", (box("favoriteEdit")[0] + 6 * scale, box("favoriteEdit")[1], box("favoriteEdit")[2] - 6 * scale, box("favoriteEdit")[3]), white, 11)
    draw_centered(draw, "Kommentare (+0)", box("commentsTab"), white, 12)
    draw_centered(draw, "Frames", box("framesTab"), (230, 230, 230, 255), 12)

    well = box("list")
    # Own-profile previews extend the comments well, matching the live screen.
    well = (SLOTS["list"][0] * scale, top + SLOTS["list"][1] * scale, SLOTS["list"][2] * scale, 78 * scale)
    draw.rectangle((well[0], well[1], well[0] + well[2] - 1, well[1] + well[3] - 1), outline=(138, 137, 148, 255))
    draw.rectangle((well[0] + scale, well[1] + scale, well[0] + well[2] - 1 - scale, well[1] + well[3] - 1 - scale), fill=LIST_FILL[frame_id])
    if frames_tab:
        gap = 4 * scale
        cards = (("default_gray", "Standard Grau", True), ("mossy_forest", "Wald & Moos", False), ("honey_oak", "Honig & Bienen", False))
        card_w = (well[2] - gap * 4) / 3
        card_h = well[3] - gap * 2
        for index, (frame_id, name, equipped) in enumerate(cards):
            x = well[0] + gap + index * (card_w + gap)
            y = well[1] + gap
            draw.rectangle((x, y, x + card_w - 1, y + card_h - 1), fill=(16, 16, 20, 255), outline=(10, 10, 12, 255))
            thumb = (thumbs or {}).get(frame_id)
            if thumb is not None:
                thumb_h = max(18 * scale, int(card_h - 28 * scale))
                thumb_w = int(thumb_h * (CANVAS_W / CANVAS_H))
                if thumb_w > card_w - 8 * scale:
                    thumb_w = int(card_w - 8 * scale)
                    thumb_h = int(thumb_w * (CANVAS_H / CANVAS_W))
                fitted = thumb.resize((max(1, thumb_w), max(1, thumb_h)), Image.Resampling.NEAREST)
                canvas.alpha_composite(fitted, (int(x + (card_w - fitted.width) / 2), int(y + 2 * scale)))
            draw_centered(draw, name, (int(x), int(y + card_h - 26 * scale), int(card_w), 10 * scale), white, 11)
            button = (int(x + 6 * scale), int(well[1] + well[3] - 18 * scale), int(card_w - 12 * scale), 14 * scale)
            if equipped:
                draw.rectangle((button[0], button[1], button[0] + button[2] - 1, button[1] + button[3] - 1), fill=(31, 90, 52, 255), outline=(12, 36, 20, 255))
                draw_centered(draw, "Ausgerüstet", button, white, 11)
            else:
                draw.rectangle((button[0], button[1], button[0] + button[2] - 1, button[1] + button[3] - 1), fill=(58, 58, 66, 255), outline=(10, 10, 12, 255))
                price = "Kaufen (40c)" if frame_id == "mossy_forest" else "Kaufen (50c)"
                draw_centered(draw, price, button, white, 11)
    else:
        draw_centered(draw, "Noch keine Kommentare.", well, muted, 14)

    os.makedirs(os.path.dirname(path), exist_ok=True)
    canvas.save(path)


def assert_crisp(image: Image.Image) -> None:
    pixels = image.load()
    colors = set()
    for y in range(image.height):
        for x in range(image.width):
            pixel = pixels[x, y]
            if pixel[3] not in (0, 255):
                raise RuntimeError("Anti-aliased alpha at %s,%s" % (x, y))
            if pixel[3] == 255:
                colors.add(pixel[:3])
    if len(colors) > 96:
        raise RuntimeError("Palette too wide for pixel art: %s colors" % len(colors))


def main() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    write_icons()
    frames = {
        "default_gray": draw_frame("default_gray"),
        "mossy_forest": draw_frame("mossy_forest"),
        "honey_oak": draw_frame("honey_oak"),
    }
    names = {
        "default_gray": "frame_default_gray.png",
        "mossy_forest": "frame_mossy_forest.png",
        "honey_oak": "frame_honey_oak.png",
    }
    for frame_id, image in frames.items():
        if image.size != (CANVAS_W, CANVAS_H):
            raise RuntimeError("Unexpected canvas size")
        assert_crisp(image)
        path = os.path.join(OUT_DIR, names[frame_id])
        image.save(path)
        print("wrote", path, image.size)

    preview_dir = PREVIEW_DIR
    if len(sys.argv) > 2 and sys.argv[1] == "--previews":
        preview_dir = sys.argv[2]
    elif len(sys.argv) > 1 and sys.argv[1] == "--previews":
        preview_dir = PREVIEW_DIR
    os.makedirs(preview_dir, exist_ok=True)
    compose_preview(frames["default_gray"], os.path.join(preview_dir, "gui_preview_gray.png"), frame_id="default_gray")
    compose_preview(frames["mossy_forest"], os.path.join(preview_dir, "gui_preview_forest.png"), frame_id="mossy_forest")
    compose_preview(frames["honey_oak"], os.path.join(preview_dir, "gui_preview_honey_oak.png"), frame_id="honey_oak")
    compose_preview(
        frames["default_gray"],
        os.path.join(preview_dir, "gui_preview_frames_tab.png"),
        frames_tab=True,
        thumbs=frames,
        frame_id="default_gray",
    )
    print("previews", preview_dir)


if __name__ == "__main__":
    main()
