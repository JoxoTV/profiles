#!/usr/bin/env python3
"""Generate chunky Minecraft pixel-art GUI textures for Cross Profiles.

Art is drawn on a 220x145 base grid, then upscaled 2x with nearest-neighbor
so every drawn pixel becomes a crisp 2x2 Minecraft pixel.

    python3 addon/scripts/generate_gui_textures.py
"""

from __future__ import annotations

import os
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
OUT = os.path.join(ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "gui")
PREVIEW = "/cursor/stores/bot/gui_preview.png"

SCALE = 2
BASE_W = 220
BASE_H = 145
MODAL_W = BASE_W * SCALE
MODAL_H = BASE_H * SCALE

# Final-pixel layout shared with ProfileActivity and the preview.
LAYOUT = {
    "title": (22, 18),
    "coin_pill": (286, 14, 100, 20),
    "coin_icon": (290, 16),
    "coin_text": (310, 19),
    "close": (408, 14, 20, 20),
    "portrait": (16, 42, 52, 52),
    "head": (24, 50, 36, 36),
    "streak_icon": (76, 50),
    "streak_pill": (94, 50, 86, 20),
    "streak_text": (100, 55),
    "rep_icon": (186, 50),
    "rep_pill": (204, 50, 78, 20),
    "rep_text": (210, 55),
    "rep_button": (292, 48, 132, 22),
    "bio": (16, 104, 252, 80),
    "bio_text": (24, 112),
    "bio_edit": (204, 160, 56, 18),
    "favorite": (276, 104, 148, 80),
    "favorite_title": (284, 110),
    "favorite_head": (334, 122, 28, 28),
    "favorite_name": (318, 152),
    "favorite_handle": (316, 162),
    "favorite_edit": (360, 164, 56, 16),
    "comments_tab": (16, 192, 150, 20),
    "frames_tab": (172, 192, 142, 20),
    "list": (16, 218, 408, 42),
    "comment": (16, 266, 292, 18),
    "send": (316, 266, 108, 18),
}


def rgba(hex_color: str, alpha: int = 255) -> tuple[int, int, int, int]:
    value = hex_color.lstrip("#")
    return (int(value[0:2], 16), int(value[2:4], 16), int(value[4:6], 16), alpha)


def new_image(width: int, height: int, color=(0, 0, 0, 0)) -> Image.Image:
    return Image.new("RGBA", (width, height), color)


def px(draw: ImageDraw.ImageDraw, x: int, y: int, color) -> None:
    if 0 <= x < draw.im.size[0] and 0 <= y < draw.im.size[1]:
        draw.point((x, y), fill=color)


def rect(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, color) -> None:
    if w <= 0 or h <= 0:
        return
    draw.rectangle((x, y, x + w - 1, y + h - 1), fill=color)


def hash2(x: int, y: int, salt: int) -> int:
    return (x * 374761393 + y * 668265263 + salt * 1274126177) & 0xFFFFFFFF


def upscale(image: Image.Image) -> Image.Image:
    return image.resize((image.width * SCALE, image.height * SCALE), Image.Resampling.NEAREST)


def cut_corners(image: Image.Image, color=(0, 0, 0, 0)) -> None:
    pixels = image.load()
    w, h = image.size
    for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        pixels[x, y] = color


THEMES = {
    "frame_minecraft_gray": {
        "outline": "#1A1A1A",
        "shadow": "#555555",
        "mid": "#C6C6C6",
        "light": "#FFFFFF",
        "accent": "#373737",
        "inner": "#C6C6C6",
        "panel": "#B4B4B4",
        "header": "#D4D4D4",
        "ink": "dark",
        "fill": "plain",
        "ornament": "none",
        "portrait": "slot",
    },
    "frame_botanical": {
        "outline": "#1A120C",
        "shadow": "#245C28",
        "mid": "#3E8A3A",
        "light": "#8ED36A",
        "accent": "#2F6E2C",
        "inner": "#E7E1D4",
        "panel": "#D3CBBA",
        "header": "#EFEAE0",
        "ink": "dark",
        "fill": "stone",
        "ornament": "vine",
        "portrait": "sky",
    },
    "frame_cozy_wood": {
        "outline": "#241208",
        "shadow": "#4A2814",
        "mid": "#8A4E24",
        "light": "#D4A05A",
        "accent": "#E0B15A",
        "inner": "#3A2416",
        "panel": "#2A180E",
        "header": "#5A3218",
        "ink": "light",
        "fill": "wood",
        "ornament": "leaves",
        "portrait": "warm",
    },
    "frame_dark_obsidian": {
        "outline": "#050505",
        "shadow": "#1A1A1A",
        "mid": "#3A3A3A",
        "light": "#8A8A8A",
        "accent": "#C8C8C8",
        "inner": "#161616",
        "panel": "#101010",
        "header": "#242424",
        "ink": "light",
        "fill": "slate",
        "ornament": "none",
        "portrait": "night",
    },
    "frame_dark_slate": {
        "outline": "#050505",
        "shadow": "#1A1A1A",
        "mid": "#3A3A3A",
        "light": "#8A8A8A",
        "accent": "#C8C8C8",
        "inner": "#161616",
        "panel": "#101010",
        "header": "#242424",
        "ink": "light",
        "fill": "slate",
        "ornament": "none",
        "portrait": "night",
    },
    "frame_cyber_blue": {
        "outline": "#04101C",
        "shadow": "#0A2C55",
        "mid": "#1A6EC4",
        "light": "#7AD0FF",
        "accent": "#8AD4FF",
        "inner": "#0A1A2C",
        "panel": "#071422",
        "header": "#0E3A66",
        "ink": "light",
        "fill": "metal",
        "ornament": "tech",
        "portrait": "night",
    },
    "frame_gold": {
        "outline": "#2A1C08",
        "shadow": "#6A4A12",
        "mid": "#C4922A",
        "light": "#FFE08A",
        "accent": "#FFF1B8",
        "inner": "#241C10",
        "panel": "#1A140C",
        "header": "#5A4314",
        "ink": "light",
        "fill": "metal",
        "ornament": "none",
        "portrait": "warm",
    },
    "frame_neon_cyan": {
        "outline": "#031416",
        "shadow": "#0A3A42",
        "mid": "#1490A0",
        "light": "#7AFFFF",
        "accent": "#00E5FF",
        "inner": "#06181C",
        "panel": "#041214",
        "header": "#0A333A",
        "ink": "light",
        "fill": "metal",
        "ornament": "tech",
        "portrait": "night",
    },
    "frame_crimson": {
        "outline": "#1A0608",
        "shadow": "#4A1018",
        "mid": "#A02434",
        "light": "#FF8A94",
        "accent": "#E23B4A",
        "inner": "#1C0C0E",
        "panel": "#14080A",
        "header": "#4A1820",
        "ink": "light",
        "fill": "slate",
        "ornament": "none",
        "portrait": "night",
    },
    "frame_emerald": {
        "outline": "#06140C",
        "shadow": "#0E3A22",
        "mid": "#1E8A4A",
        "light": "#8AFFB4",
        "accent": "#2ECC71",
        "inner": "#0A1C12",
        "panel": "#07140C",
        "header": "#143D28",
        "ink": "light",
        "fill": "slate",
        "ornament": "vine",
        "portrait": "sky",
    },
    "frame_royal_purple": {
        "outline": "#120818",
        "shadow": "#2E1448",
        "mid": "#6A3498",
        "light": "#D4B0FF",
        "accent": "#9B59B6",
        "inner": "#180E20",
        "panel": "#120A18",
        "header": "#32184A",
        "ink": "light",
        "fill": "slate",
        "ornament": "none",
        "portrait": "night",
    },
    "frame_diamond": {
        "outline": "#08141A",
        "shadow": "#1A3A48",
        "mid": "#3A8AAA",
        "light": "#E8FBFF",
        "accent": "#7FDBFF",
        "inner": "#0C181E",
        "panel": "#081216",
        "header": "#1C3A4A",
        "ink": "light",
        "fill": "metal",
        "ornament": "none",
        "portrait": "sky",
    },
    "frame_rainbow": {
        "outline": "#120814",
        "shadow": "#3A1848",
        "mid": "#A040C0",
        "light": "#FFB0EA",
        "accent": "#FF4FD8",
        "inner": "#180E1C",
        "panel": "#120A16",
        "header": "#3A2048",
        "ink": "light",
        "fill": "slate",
        "ornament": "none",
        "portrait": "night",
    },
}


def fill_texture(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, base, alt, kind: str, salt: int) -> None:
    rect(draw, x, y, w, h, base)
    if kind == "plain":
        return
    if kind == "wood":
        for yy in range(y, y + h, 3):
            rect(draw, x, yy, w, 1, alt)
        return
    if kind == "metal":
        for xx in range(x + 2, x + w, 6):
            rect(draw, xx, y, 1, h, alt)
        return
    # Sparse 2x2 speckles. Dense single-pixel noise reads as static, not stone.
    for yy in range(y, y + h - 1, 2):
        for xx in range(x, x + w - 1, 2):
            n = hash2(xx, yy, salt)
            if kind == "stone" and n % 7 == 0:
                rect(draw, xx, yy, 2, 2, alt)
            elif kind == "slate" and n % 11 == 0:
                rect(draw, xx, yy, 2, 1, alt)


def panel(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, fill, outline, light, shadow, kind: str) -> None:
    rect(draw, x, y, w, h, outline)
    rect(draw, x + 1, y + 1, w - 2, h - 2, fill)
    fill_texture(draw, x + 1, y + 1, w - 2, h - 2, fill, shadow, kind, x + y)
    # Recessed panels read as inset: dark top lip, light bottom lip.
    rect(draw, x + 1, y + 1, w - 2, 1, shadow)
    rect(draw, x + 1, y + 1, 1, h - 2, shadow)
    rect(draw, x + 1, y + h - 2, w - 2, 1, light)
    rect(draw, x + w - 2, y + 1, 1, h - 2, light)


def draw_portrait(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, theme: dict) -> None:
    outline = rgba(theme["outline"])
    accent = rgba(theme["accent"])
    light = rgba(theme["light"])
    shadow = rgba(theme["shadow"])
    rect(draw, x, y, w, h, outline)
    sky = theme["portrait"]
    if sky == "slot":
        bands = ["#8B8B8B", "#7A7A7A", "#6E6E6E", "#626262"]
    elif sky == "sky":
        bands = ["#7EC8F0", "#8ED4F4", "#A6E0F8", "#C4ECFA", "#7CBC6A", "#5A9A48"]
    elif sky == "warm":
        bands = ["#F0C070", "#E8A850", "#D88840", "#C07030", "#8A4A20", "#6A3818"]
    else:
        bands = ["#1A3048", "#163048", "#122838", "#0E2030", "#0A1824", "#08141C"]
    inner_h = h - 4
    for i, color in enumerate(bands):
        top = y + 2 + (i * inner_h) // len(bands)
        bottom = y + 2 + ((i + 1) * inner_h) // len(bands)
        rect(draw, x + 2, top, w - 4, max(1, bottom - top), rgba(color))
    rect(draw, x + 1, y + 1, w - 2, 1, light)
    rect(draw, x + 1, y + 1, 1, h - 2, light)
    rect(draw, x + 1, y + h - 2, w - 2, 1, shadow)
    rect(draw, x + w - 2, y + 1, 1, h - 2, shadow)
    # Gold / accent inner trim like the GOTNOIZ portrait.
    rect(draw, x + 2, y + 2, w - 4, 1, accent)
    rect(draw, x + 2, y + h - 3, w - 4, 1, accent)
    rect(draw, x + 2, y + 2, 1, h - 4, accent)
    rect(draw, x + w - 3, y + 2, 1, h - 4, accent)


def leaf(draw: ImageDraw.ImageDraw, x: int, y: int, color, tip) -> None:
    rect(draw, x, y, 2, 2, color)
    px(draw, x + 1, y, tip)
    px(draw, x, y + 1, tip)


def flower(draw: ImageDraw.ImageDraw, x: int, y: int, petal, center) -> None:
    rect(draw, x, y - 1, 2, 1, petal)
    rect(draw, x - 1, y, 1, 2, petal)
    rect(draw, x + 2, y, 1, 2, petal)
    rect(draw, x, y + 2, 2, 1, petal)
    rect(draw, x, y, 2, 2, center)


def draw_vines(image: Image.Image) -> None:
    draw = ImageDraw.Draw(image)
    vine = rgba("#1F6A28")
    leaf_c = rgba("#3E9A3A")
    tip = rgba("#8EE06A")
    for y in range(6, BASE_H - 6):
        rect(draw, 1, y, 2, 1, vine)
        rect(draw, BASE_W - 3, y, 2, 1, vine)
        if y % 6 == 0:
            leaf(draw, 3, y, leaf_c, tip)
            leaf(draw, BASE_W - 5, y + 1, leaf_c, tip)
    for x in range(8, BASE_W - 8, 6):
        rect(draw, x, BASE_H - 3, 2, 2, vine)
        if x % 12 == 0:
            leaf(draw, x, BASE_H - 5, leaf_c, tip)
    flower(draw, 4, 16, rgba("#F2A0C0"), rgba("#FFE08A"))
    flower(draw, BASE_W - 8, 26, rgba("#F0D060"), rgba("#FFF4C0"))
    flower(draw, 4, BASE_H - 18, rgba("#8AB4FF"), rgba("#F4F0E6"))
    flower(draw, BASE_W - 8, BASE_H - 24, rgba("#F2A0C0"), rgba("#FFE08A"))
    flower(draw, 16, BASE_H - 6, rgba("#F0D060"), rgba("#FFF4C0"))
    flower(draw, BASE_W - 20, BASE_H - 6, rgba("#8AB4FF"), rgba("#F4F0E6"))


def draw_leaves_and_bees(image: Image.Image) -> None:
    draw = ImageDraw.Draw(image)
    leaf_c = rgba("#3E8A32")
    tip = rgba("#8ED36A")
    wood = rgba("#6A3C1C")
    for y in (16, 36, 58, 82, 108, 128):
        leaf(draw, 1, y, leaf_c, tip)
        leaf(draw, BASE_W - 3, y + 2, leaf_c, tip)
        px(draw, 0, y + 1, wood)
        px(draw, BASE_W - 1, y + 3, wood)
    # Tiny bees on the outer edges.
    for x, y in ((3, 10), (BASE_W - 6, 12), (4, BASE_H - 8)):
        rect(draw, x, y, 3, 2, rgba("#F0C830"))
        px(draw, x + 1, y, rgba("#2A1A08"))
        px(draw, x, y - 1, rgba("#F4F0E6"))
        px(draw, x + 2, y - 1, rgba("#F4F0E6"))


def draw_tech(image: Image.Image, light, accent) -> None:
    draw = ImageDraw.Draw(image)
    for x in range(12, BASE_W - 12, 6):
        px(draw, x, 2, light)
        px(draw, x + 1, 2, accent)
        px(draw, x, BASE_H - 3, accent)
    for x, y in ((6, 6), (BASE_W - 10, 6), (6, BASE_H - 10), (BASE_W - 10, BASE_H - 10)):
        rect(draw, x, y, 4, 1, light)
        rect(draw, x, y, 1, 4, light)


def draw_frame(name: str, theme: dict) -> Image.Image:
    image = new_image(BASE_W, BASE_H, (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    outline = rgba(theme["outline"])
    shadow = rgba(theme["shadow"])
    mid = rgba(theme["mid"])
    light = rgba(theme["light"])
    accent = rgba(theme["accent"])
    inner = rgba(theme["inner"])
    panel_c = rgba(theme["panel"])
    header = rgba(theme["header"])
    kind = theme["fill"]

    # Chunky card: dark outline, textured body, highlight, shadow lip.
    rect(draw, 0, 0, BASE_W, BASE_H, outline)
    fill_texture(draw, 1, 1, BASE_W - 2, BASE_H - 2, mid, shadow, kind, 3)
    rect(draw, 1, 1, BASE_W - 2, 1, light)
    rect(draw, 1, 1, 1, BASE_H - 2, light)
    rect(draw, 1, BASE_H - 3, BASE_W - 2, 2, shadow)
    rect(draw, BASE_W - 3, 1, 2, BASE_H - 2, shadow)
    rect(draw, 3, 3, BASE_W - 6, BASE_H - 6, outline)
    fill_texture(draw, 4, 4, BASE_W - 8, BASE_H - 8, inner, panel_c, "stone" if kind == "stone" else kind, 9)
    rect(draw, 4, 4, BASE_W - 8, 1, accent)

    if name == "frame_rainbow":
        rect(draw, 1, 1, BASE_W - 2, 2, rgba("#FF4F4F"))
        rect(draw, BASE_W - 3, 1, 2, BASE_H - 2, rgba("#FFC14F"))
        rect(draw, 1, BASE_H - 3, BASE_W - 2, 2, rgba("#4FFFB0"))
        rect(draw, 1, 1, 2, BASE_H - 2, rgba("#4FC3FF"))
        fill_texture(draw, 4, 4, BASE_W - 8, BASE_H - 8, inner, panel_c, "slate", 9)

    # Layout is authored in final pixels; drawing happens on the base grid.
    def b(v: int) -> int:
        return v // SCALE

    hx, hy, hw, hh = 16, 12, 408, 24
    panel(draw, b(hx), b(hy), b(hw), b(hh), header, outline, light, shadow, "plain" if kind == "plain" else "slate")
    px0, py0, pw, ph = LAYOUT["portrait"]
    draw_portrait(draw, b(px0), b(py0), b(pw), b(ph), theme)
    bx, by, bw, bh = LAYOUT["bio"]
    panel_kind = "plain" if kind == "plain" else ("stone" if theme["ink"] == "dark" else "slate")
    panel(draw, b(bx), b(by), b(bw), b(bh), panel_c, outline, light, shadow, panel_kind)
    fx, fy, fw, fh = LAYOUT["favorite"]
    panel(draw, b(fx), b(fy), b(fw), b(fh), panel_c, outline, light, shadow, panel_kind)
    lx, ly, lw, lh = LAYOUT["list"]
    panel(draw, b(lx), b(ly), b(lw), b(lh), panel_c, outline, light, shadow, panel_kind)
    cx, cy, cw, ch = LAYOUT["comment"]
    rect(draw, b(cx), b(cy), b(cw), b(ch), outline)
    rect(draw, b(cx) + 1, b(cy) + 1, b(cw) - 2, b(ch) - 2, rgba("#1C1814"))
    rect(draw, b(cx) + 1, b(cy) + 1, b(cw) - 2, 1, shadow)

    cut_corners(image, (0, 0, 0, 0))
    # Restore a dark corner pixel so the cut reads as a rounded Minecraft corner.
    px(draw, 1, 0, outline)
    px(draw, 0, 1, outline)
    px(draw, BASE_W - 2, 0, outline)
    px(draw, BASE_W - 1, 1, outline)
    px(draw, 1, BASE_H - 1, outline)
    px(draw, 0, BASE_H - 2, outline)
    px(draw, BASE_W - 2, BASE_H - 1, outline)
    px(draw, BASE_W - 1, BASE_H - 2, outline)

    if theme["ornament"] == "vine":
        draw_vines(image)
    elif theme["ornament"] == "leaves":
        draw_leaves_and_bees(image)
    elif theme["ornament"] == "tech":
        draw_tech(image, light, accent)

    return upscale(image)


def draw_button(base_w: int, base_h: int, fill: str, light: str, dark: str, border: str, hover: bool, pressed: bool) -> Image.Image:
    image = new_image(base_w, base_h, (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    rect(draw, 0, 0, base_w, base_h, rgba(border))
    fill_texture(draw, 1, 1, base_w - 2, base_h - 2, rgba(fill), rgba(dark), "stone", 4)
    if pressed:
        rect(draw, 1, 1, base_w - 2, 1, rgba(dark))
        rect(draw, 1, 1, 1, base_h - 2, rgba(dark))
        rect(draw, 1, base_h - 2, base_w - 2, 1, rgba(light))
        rect(draw, base_w - 2, 1, 1, base_h - 2, rgba(light))
    else:
        hi = rgba("#FFFFFF") if hover else rgba(light)
        rect(draw, 1, 1, base_w - 2, 1, hi)
        rect(draw, 1, 1, 1, base_h - 2, hi)
        rect(draw, 1, base_h - 3, base_w - 2, 2, rgba(dark))
        rect(draw, base_w - 2, 1, 1, base_h - 2, rgba(dark))
        if hover:
            rect(draw, 2, 2, base_w - 4, 1, rgba(light))
    cut_corners(image, (0, 0, 0, 0))
    return upscale(image)


def draw_pill(base_w: int, base_h: int, fill: str, border: str, light: str) -> Image.Image:
    image = new_image(base_w, base_h, (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    rect(draw, 1, 0, base_w - 2, base_h, rgba(border))
    rect(draw, 0, 1, base_w, base_h - 2, rgba(border))
    fill_texture(draw, 1, 1, base_w - 2, base_h - 2, rgba(fill), rgba(border), "stone", 2)
    rect(draw, 2, 1, base_w - 4, 1, rgba(light))
    return upscale(image)


def draw_icon_coin() -> Image.Image:
    image = new_image(8, 8)
    draw = ImageDraw.Draw(image)
    rect(draw, 2, 1, 4, 6, rgba("#8A5A10"))
    rect(draw, 1, 2, 6, 4, rgba("#C4922A"))
    rect(draw, 2, 2, 4, 4, rgba("#F5C542"))
    px(draw, 2, 2, rgba("#FFF1B0"))
    px(draw, 3, 3, rgba("#FFF1B0"))
    rect(draw, 3, 3, 2, 3, rgba("#8A5A10"))
    return upscale(image)


def draw_icon_streak() -> Image.Image:
    image = new_image(8, 8)
    draw = ImageDraw.Draw(image)
    flame = [(3, 0), (4, 0), (2, 1), (3, 1), (4, 1), (5, 1), (2, 2), (3, 2), (4, 2), (5, 2),
             (1, 3), (2, 3), (3, 3), (4, 3), (5, 3), (6, 3), (2, 4), (3, 4), (4, 4), (5, 4),
             (2, 5), (3, 5), (4, 5), (5, 5), (3, 6), (4, 6)]
    for x, y in flame:
        px(draw, x, y, rgba("#FF7A18"))
    for x, y in ((3, 2), (4, 2), (3, 3), (4, 3), (3, 4), (4, 4)):
        px(draw, x, y, rgba("#FFE08A"))
    rect(draw, 3, 7, 2, 1, rgba("#5A3218"))
    return upscale(image)


def draw_icon_rep() -> Image.Image:
    image = new_image(8, 8)
    draw = ImageDraw.Draw(image)
    rect(draw, 2, 1, 4, 1, rgba("#1AA7D8"))
    rect(draw, 1, 2, 6, 3, rgba("#1AA7D8"))
    rect(draw, 2, 5, 4, 1, rgba("#1AA7D8"))
    rect(draw, 3, 6, 2, 1, rgba("#1AA7D8"))
    rect(draw, 2, 2, 4, 3, rgba("#3ECBFF"))
    rect(draw, 3, 2, 2, 3, rgba("#E8FBFF"))
    rect(draw, 2, 3, 4, 1, rgba("#E8FBFF"))
    return upscale(image)


def draw_icon_favorite() -> Image.Image:
    image = new_image(8, 8)
    draw = ImageDraw.Draw(image)
    rect(draw, 1, 2, 2, 2, rgba("#E23B4A"))
    rect(draw, 5, 2, 2, 2, rgba("#E23B4A"))
    rect(draw, 1, 3, 6, 2, rgba("#E23B4A"))
    rect(draw, 2, 5, 4, 1, rgba("#E23B4A"))
    rect(draw, 3, 6, 2, 1, rgba("#E23B4A"))
    px(draw, 2, 3, rgba("#FF8A96"))
    return upscale(image)


# 5x7 pixel font, enough for the preview labels.
FONT = {
    "A": ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    "B": ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    "C": ["01110", "10001", "10000", "10000", "10000", "10001", "01110"],
    "D": ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    "E": ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    "F": ["11111", "10000", "10000", "11110", "10000", "10000", "10000"],
    "G": ["01110", "10001", "10000", "10111", "10001", "10001", "01110"],
    "H": ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    "I": ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    "J": ["00111", "00010", "00010", "00010", "00010", "10010", "01100"],
    "K": ["10001", "10010", "10100", "11000", "10100", "10010", "10001"],
    "L": ["10000", "10000", "10000", "10000", "10000", "10000", "11111"],
    "M": ["10001", "11011", "10101", "10101", "10001", "10001", "10001"],
    "N": ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    "O": ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    "P": ["11110", "10001", "10001", "11110", "10000", "10000", "10000"],
    "Q": ["01110", "10001", "10001", "10001", "10101", "10010", "01101"],
    "R": ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    "S": ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    "T": ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    "U": ["10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    "V": ["10001", "10001", "10001", "10001", "10001", "01010", "00100"],
    "W": ["10001", "10001", "10001", "10101", "10101", "10101", "01010"],
    "X": ["10001", "10001", "01010", "00100", "01010", "10001", "10001"],
    "Y": ["10001", "10001", "01010", "00100", "00100", "00100", "00100"],
    "Z": ["11111", "00001", "00010", "00100", "01000", "10000", "11111"],
    "0": ["01110", "10001", "10011", "10101", "11001", "10001", "01110"],
    "1": ["00100", "01100", "00100", "00100", "00100", "00100", "01110"],
    "2": ["01110", "10001", "00001", "00010", "00100", "01000", "11111"],
    "3": ["11110", "00001", "00001", "01110", "00001", "00001", "11110"],
    "4": ["00010", "00110", "01010", "10010", "11111", "00010", "00010"],
    "5": ["11111", "10000", "11110", "00001", "00001", "10001", "01110"],
    "6": ["01110", "10000", "10000", "11110", "10001", "10001", "01110"],
    "7": ["11111", "00001", "00010", "00100", "01000", "01000", "01000"],
    "8": ["01110", "10001", "10001", "01110", "10001", "10001", "01110"],
    "9": ["01110", "10001", "10001", "01111", "00001", "00001", "01110"],
    " ": ["00000", "00000", "00000", "00000", "00000", "00000", "00000"],
    "'": ["00100", "00100", "00000", "00000", "00000", "00000", "00000"],
    "+": ["00000", "00100", "00100", "11111", "00100", "00100", "00000"],
    "(": ["00010", "00100", "01000", "01000", "01000", "00100", "00010"],
    ")": ["01000", "00100", "00010", "00010", "00010", "00100", "01000"],
    "/": ["00001", "00010", "00010", "00100", "01000", "01000", "10000"],
    ".": ["00000", "00000", "00000", "00000", "00000", "00100", "00100"],
    "@": ["01110", "10001", "10111", "10101", "10111", "10000", "01110"],
    "-": ["00000", "00000", "00000", "11111", "00000", "00000", "00000"],
    "c": ["00000", "00000", "01110", "10000", "10000", "10001", "01110"],
}


def text_width(value: str) -> int:
    return max(0, len(value) * 6 - 1)


def draw_text(image: Image.Image, value: str, x: int, y: int, color) -> None:
    draw = ImageDraw.Draw(image)
    cursor = x
    for ch in value:
        glyph = FONT.get(ch, FONT.get(ch.upper(), FONT[" "]))
        for row, bits in enumerate(glyph):
            for col, bit in enumerate(bits):
                if bit == "1":
                    px(draw, cursor + col, y + row, color)
                    # 2x nearest is applied later only for textures; preview text is drawn at final size.
        cursor += 6


def draw_text_2x(image: Image.Image, value: str, x: int, y: int, color) -> None:
    """Draw the 5x7 font as chunky 2x2 pixels."""
    draw = ImageDraw.Draw(image)
    cursor = x
    for ch in value.upper() if value[:1] != "@" else value:
        key = ch if ch in FONT else ch.upper()
        glyph = FONT.get(key, FONT[" "])
        for row, bits in enumerate(glyph):
            for col, bit in enumerate(bits):
                if bit == "1":
                    rect(draw, cursor + col * 2, y + row * 2, 2, 2, color)
        cursor += 12


def paste(canvas: Image.Image, name: str, x: int, y: int, w: int | None = None, h: int | None = None) -> None:
    icon = Image.open(os.path.join(OUT, name)).convert("RGBA")
    if w is not None and h is not None and icon.size != (w, h):
        icon = icon.resize((w, h), Image.Resampling.NEAREST)
    canvas.paste(icon, (x, y), icon)


def draw_head(canvas: Image.Image, x: int, y: int, size: int) -> None:
    draw = ImageDraw.Draw(canvas)
    skin = rgba("#C69C74")
    hair = rgba("#3A2416")
    rect(draw, x, y, size, size, skin)
    rect(draw, x, y, size, max(4, size // 4), hair)
    eye = max(2, size // 8)
    rect(draw, x + size // 4, y + size // 2, eye, eye, rgba("#2A1A12"))
    rect(draw, x + size - size // 4 - eye, y + size // 2, eye, eye, rgba("#2A1A12"))
    rect(draw, x + size // 3, y + size - size // 4, size // 3, max(2, size // 10), rgba("#8A4A3A"))


def center_text(image: Image.Image, value: str, box: tuple[int, int, int, int], color) -> None:
    x, y, w, h = box
    label = value.upper()
    tw = text_width(label)
    tx = x + max(2, (w - tw) // 2)
    ty = y + max(1, (h - 7) // 2)
    draw_text(image, label, tx, ty, color)


def compose_preview() -> None:
    pad = 28
    frame = Image.open(os.path.join(OUT, "frame_minecraft_gray.png")).convert("RGBA")
    canvas = new_image(MODAL_W + pad * 2, MODAL_H + pad * 2, rgba("#2B2B2B"))
    canvas.paste(frame, (pad, pad), frame)
    ink = rgba("#202020")
    muted = rgba("#404040")

    def at(x: int, y: int) -> tuple[int, int]:
        return pad + x, pad + y

    title_x, title_y = at(*LAYOUT["title"])
    draw_text(canvas, "JOXOTV'S PROFILE", title_x, title_y, ink)

    cx, cy, cw, ch = LAYOUT["coin_pill"]
    paste(canvas, "pill_coin.png", *at(cx, cy), cw, ch)
    paste(canvas, "icon_coin.png", *at(*LAYOUT["coin_icon"]))
    draw_text(canvas, "128", *at(*LAYOUT["coin_text"]), rgba("#6A4A10"))

    close = LAYOUT["close"]
    paste(canvas, "btn_close_hover.png", *at(close[0], close[1]), close[2], close[3])
    center_text(canvas, "X", (pad + close[0], pad + close[1], close[2], close[3]), rgba("#FFFFFF"))

    hx, hy, hw, hh = LAYOUT["head"]
    draw_head(canvas, pad + hx, pad + hy, hw)

    paste(canvas, "icon_streak.png", *at(*LAYOUT["streak_icon"]))
    sp = LAYOUT["streak_pill"]
    paste(canvas, "pill_streak.png", *at(sp[0], sp[1]), sp[2], sp[3])
    draw_text(canvas, "STREAK 3", *at(*LAYOUT["streak_text"]), rgba("#6A4A10"))

    paste(canvas, "icon_rep.png", *at(*LAYOUT["rep_icon"]))
    rp = LAYOUT["rep_pill"]
    paste(canvas, "pill_rep.png", *at(rp[0], rp[1]), rp[2], rp[3])
    draw_text(canvas, "REP +40", *at(*LAYOUT["rep_text"]), rgba("#0A4A62"))

    rb = LAYOUT["rep_button"]
    paste(canvas, "btn_accent_hover.png", *at(rb[0], rb[1]), rb[2], rb[3])
    center_text(canvas, "+10 REP (10C)", (pad + rb[0], pad + rb[1], rb[2], rb[3]), rgba("#FFFFFF"))

    draw_text(canvas, "NO DESCRIPTION YET.", *at(*LAYOUT["bio_text"]), ink)
    be = LAYOUT["bio_edit"]
    paste(canvas, "btn_normal.png", *at(be[0], be[1]), be[2], be[3])
    center_text(canvas, "EDIT", (pad + be[0], pad + be[1], be[2], be[3]), rgba("#FFFFFF"))

    draw_text(canvas, "FAVORITE PERSON", *at(*LAYOUT["favorite_title"]), ink)
    fh = LAYOUT["favorite_head"]
    draw_head(canvas, pad + fh[0], pad + fh[1], fh[2])
    draw_text(canvas, "NOBODY", *at(*LAYOUT["favorite_name"]), ink)
    draw_text(canvas, "@NOBODY", *at(*LAYOUT["favorite_handle"]), muted)
    fe = LAYOUT["favorite_edit"]
    paste(canvas, "btn_normal.png", *at(fe[0], fe[1]), fe[2], fe[3])
    center_text(canvas, "EDIT", (pad + fe[0], pad + fe[1], fe[2], fe[3]), rgba("#FFFFFF"))

    ct = LAYOUT["comments_tab"]
    paste(canvas, "btn_tab_hover.png", *at(ct[0], ct[1]), ct[2], ct[3])
    center_text(canvas, "COMMENTS (+2)", (pad + ct[0], pad + ct[1], ct[2], ct[3]), rgba("#FFFFFF"))
    ft = LAYOUT["frames_tab"]
    paste(canvas, "btn_gold.png", *at(ft[0], ft[1]), ft[2], ft[3])
    center_text(canvas, "FRAMES", (pad + ft[0], pad + ft[1], ft[2], ft[3]), rgba("#3A2A10"))

    draw_head(canvas, pad + 22, pad + 222, 14)
    draw_text(canvas, "PREVIEWALEX", pad + 40, pad + 224, ink)
    draw_text(canvas, "LOOKS GOOD.", pad + 40, pad + 234, muted)

    cm = LAYOUT["comment"]
    draw_text(canvas, "WRITE A COMMENT...", pad + cm[0] + 6, pad + cm[1] + 5, rgba("#C8C0B4"))
    sd = LAYOUT["send"]
    paste(canvas, "btn_accent_normal.png", *at(sd[0], sd[1]), sd[2], sd[3])
    center_text(canvas, "SEND (5)", (pad + sd[0], pad + sd[1], sd[2], sd[3]), rgba("#FFFFFF"))

    os.makedirs(os.path.dirname(PREVIEW), exist_ok=True)
    canvas.save(PREVIEW, "PNG")


def save(image: Image.Image, name: str) -> None:
    image.save(os.path.join(OUT, name), "PNG")


def main() -> None:
    os.makedirs(OUT, exist_ok=True)
    for name, theme in THEMES.items():
        save(draw_frame(name, theme), name + ".png")

    # Buttons are authored on the base grid, then doubled.
    save(draw_button(28, 9, "#6A6258", "#D8D0C4", "#2A241C", "#1A120C", False, False), "btn_normal.png")
    save(draw_button(28, 9, "#8A8074", "#FFF8EC", "#3A342C", "#1A120C", True, False), "btn_hover.png")
    save(draw_button(28, 9, "#3A342C", "#2A241C", "#D8D0C4", "#1A120C", False, True), "btn_active.png")
    save(draw_button(28, 9, "#2F9A3A", "#B6F0A8", "#145820", "#0C3010", False, False), "btn_accent_normal.png")
    save(draw_button(28, 9, "#3CBC48", "#E8FFD8", "#1A7024", "#0C3010", True, False), "btn_accent_hover.png")
    save(draw_button(28, 9, "#2F6FBF", "#B8DCFF", "#143868", "#0C2040", False, False), "btn_tab.png")
    save(draw_button(28, 9, "#3E86DC", "#E0F0FF", "#1A4880", "#0C2040", True, False), "btn_tab_hover.png")
    save(draw_button(28, 9, "#E0B15A", "#FFF1B8", "#8A5A10", "#3A2808", False, False), "btn_gold.png")
    save(draw_button(28, 9, "#F0C868", "#FFF8DC", "#A07018", "#3A2808", True, False), "btn_gold_hover.png")
    save(draw_button(10, 10, "#C43333", "#FFB0B0", "#6A1010", "#3A0808", False, False), "btn_close_normal.png")
    save(draw_button(10, 10, "#E24A4A", "#FFE0E0", "#8A1818", "#3A0808", True, False), "btn_close_hover.png")

    save(draw_pill(43, 10, "#F0D78A", "#8A5A10", "#FFF1B0"), "pill_streak.png")
    save(draw_pill(39, 10, "#B8ECFA", "#1A6A88", "#E8FBFF"), "pill_rep.png")
    save(draw_pill(50, 10, "#F5C542", "#8A5A10", "#FFF1B0"), "pill_coin.png")

    save(draw_icon_coin(), "icon_coin.png")
    save(draw_icon_streak(), "icon_streak.png")
    save(draw_icon_rep(), "icon_rep.png")
    save(draw_icon_favorite(), "icon_favorite.png")
    compose_preview()
    print("Wrote GUI textures to", OUT)
    print("Wrote preview to", PREVIEW)


if __name__ == "__main__":
    main()
