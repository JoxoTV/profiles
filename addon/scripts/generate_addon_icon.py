#!/usr/bin/env python3
"""Draw the 64x64 Profiles monitor icon and nearest-neighbor upscale it for LabyMod."""

from __future__ import annotations

import os
import struct
import zlib

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
ICON_PATH = os.path.join(
    ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "icon.png"
)
SOURCE_PATH = os.path.join(os.path.dirname(__file__), "sources", "icons", "addon_icon_64.png")

BG = (0x09, 0x0A, 0x0D, 255)
CELL = (0x12, 0x15, 0x1C, 255)
GRID = (0x1C, 0x21, 0x2C, 255)
WHITE = (255, 255, 255, 255)
BEVEL_MID = (0x9C, 0xA6, 0xB8, 255)
BEVEL_DARK = (0x60, 0x69, 0x7C, 255)
SCREEN = (0x0B, 0x0D, 0x12, 255)
SHEEN = (0x1A, 0x22, 0x30, 255)
SHEEN_SOFT = (0x14, 0x1A, 0x26, 255)
LED = (0x4A, 0xDE, 0x80, 255)
LED_GLOW = (0x22, 0x8A, 0x52, 255)
DOT = (0x2A, 0x30, 0x3C, 255)
SHADOW = (0x38, 0x40, 0x52, 255)
ACCENT = (0x8A, 0x94, 0xA8, 255)
NECK = (0xD8, 0xDE, 0xE8, 255)
NECK_SHADE = (0x9C, 0xA6, 0xB8, 255)
STAND = (0xEE, 0xF1, 0xF6, 255)
STAND_SHADE = (0x60, 0x69, 0x7C, 255)


def write_png(path: str, pixels: list[list[tuple[int, int, int, int]]]) -> None:
    height = len(pixels)
    width = len(pixels[0])
    raw = bytearray()
    for row in pixels:
        raw.append(0)
        for r, g, b, a in row:
            raw.extend((r, g, b, a))

    def chunk(tag: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(bytes(raw), 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as handle:
        handle.write(png)


def blank() -> list[list[tuple[int, int, int, int]]]:
    pixels = [[BG for _ in range(64)] for _ in range(64)]
    for y in range(64):
        for x in range(64):
            if x % 8 == 0 or y % 8 == 0:
                pixels[y][x] = GRID
            elif (x // 8 + y // 8) % 2 == 0:
                pixels[y][x] = CELL
    return pixels


def put(pixels, x: int, y: int, color) -> None:
    if 0 <= x < 64 and 0 <= y < 64:
        pixels[y][x] = color


def fill(pixels, x0: int, y0: int, x1: int, y1: int, color) -> None:
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(pixels, x, y, color)


def in_monitor(x: int, y: int) -> bool:
    if x < 7 or x > 56 or y < 9 or y > 42:
        return False
    # 2px stepped cut corners.
    if y == 9 and (x < 9 or x > 54):
        return False
    if y == 10 and (x < 8 or x > 55):
        return False
    if y == 42 and (x < 9 or x > 54):
        return False
    if y == 41 and (x < 8 or x > 55):
        return False
    if x == 7 and (y < 11 or y > 40):
        return False
    if x == 56 and (y < 11 or y > 40):
        return False
    return True


P_GLYPH = (
    "##########....",
    "###########...",
    "###.....###...",
    "###......##...",
    "###......##...",
    "###......##...",
    "###.....###...",
    "###########...",
    "##########....",
    "###...........",
    "###...........",
    "###...........",
    "###...........",
    "###...........",
    "###...........",
    "###...........",
)


def draw_icon() -> list[list[tuple[int, int, int, int]]]:
    pixels = blank()

    for y in range(9, 43):
        for x in range(7, 57):
            if in_monitor(x, y):
                put(pixels, x, y, WHITE)

    # Bottom-right 3D pixel bevel.
    for y in range(9, 43):
        for x in range(7, 57):
            if not in_monitor(x, y):
                continue
            right = not in_monitor(x + 1, y)
            bottom = not in_monitor(x, y + 1)
            inner_right = in_monitor(x + 1, y) and not in_monitor(x + 2, y)
            inner_bottom = in_monitor(x, y + 1) and not in_monitor(x, y + 2)
            if right or bottom:
                put(pixels, x, y, BEVEL_DARK)
            elif inner_right or inner_bottom:
                put(pixels, x, y, BEVEL_MID)

    fill(pixels, 12, 14, 51, 35, SCREEN)
    # Recessed screen lip.
    for x in range(12, 52):
        put(pixels, x, 14, (0x07, 0x08, 0x0C, 255))
        put(pixels, x, 35, (0x16, 0x1A, 0x22, 255))
    for y in range(14, 36):
        put(pixels, 12, y, (0x07, 0x08, 0x0C, 255))
        put(pixels, 51, y, (0x16, 0x1A, 0x22, 255))

    # Top-left glass sheen.
    put(pixels, 14, 16, SHEEN)
    put(pixels, 15, 16, SHEEN)
    put(pixels, 16, 16, SHEEN_SOFT)
    put(pixels, 14, 17, SHEEN)
    put(pixels, 15, 17, SHEEN_SOFT)
    put(pixels, 14, 18, SHEEN_SOFT)

    # Drop shadow, then the bold P.
    for row, line in enumerate(P_GLYPH):
        for col, bit in enumerate(line):
            if bit == "#":
                put(pixels, 25 + col + 1, 17 + row + 1, SHADOW)
    for row, line in enumerate(P_GLYPH):
        for col, bit in enumerate(line):
            if bit == "#":
                put(pixels, 25 + col, 17 + row, WHITE)

    put(pixels, 49, 33, ACCENT)

    # Chin: two dark control dots and a glowing power LED.
    put(pixels, 43, 38, DOT)
    put(pixels, 45, 38, DOT)
    put(pixels, 48, 38, LED)
    put(pixels, 47, 38, LED_GLOW)
    put(pixels, 49, 38, LED_GLOW)
    put(pixels, 48, 37, LED_GLOW)
    put(pixels, 48, 39, LED_GLOW)

    # Neck.
    fill(pixels, 28, 43, 35, 49, NECK)
    for y in range(43, 50):
        put(pixels, 35, y, NECK_SHADE)
        put(pixels, 34, y, BEVEL_MID)
    fill(pixels, 28, 43, 35, 43, BEVEL_MID)

    # Stepped stand base.
    fill(pixels, 22, 50, 41, 50, STAND)
    fill(pixels, 20, 51, 43, 51, STAND)
    fill(pixels, 18, 52, 45, 52, STAND)
    fill(pixels, 20, 53, 43, 53, STAND)
    for x in range(22, 42):
        put(pixels, x, 50, STAND)
    for x in range(18, 46):
        put(pixels, x, 52, STAND_SHADE if x >= 40 else STAND)
    for x in range(20, 44):
        put(pixels, x, 53, STAND_SHADE)
    put(pixels, 41, 50, STAND_SHADE)
    put(pixels, 43, 51, STAND_SHADE)
    put(pixels, 45, 52, STAND_SHADE)
    put(pixels, 43, 53, STAND_SHADE)
    return pixels


def upscale(pixels, factor: int):
    out = []
    for row in pixels:
        wide = []
        for color in row:
            wide.extend([color] * factor)
        for _ in range(factor):
            out.append(list(wide))
    return out


def main() -> None:
    source = draw_icon()
    write_png(SOURCE_PATH, source)
    write_png(ICON_PATH, upscale(source, 8))
    print("wrote", SOURCE_PATH)
    print("wrote", ICON_PATH)


if __name__ == "__main__":
    main()
