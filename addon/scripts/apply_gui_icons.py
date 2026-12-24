#!/usr/bin/env python3
"""Extract the supplied streak, coin, and rank icons and lock every frame to one slot layout."""

from __future__ import annotations

import os
import sys
from typing import Callable, Dict, List, Tuple

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
SOURCE_DIR = os.path.join(os.path.dirname(__file__), "sources", "icons")
OUT_DIR = os.path.join(ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "gui")
PREVIEW_DIR = "/cursor/stores/bot"
ALIGNED_DIR = os.path.join(os.path.dirname(__file__), "aligned")

FRAMES = (
    ("default_gray", "frame_default_gray.png", "gui_preview_gray.png"),
    ("mossy_forest", "frame_mossy_forest.png", "gui_preview_forest.png"),
    ("honey_oak", "frame_honey_oak.png", "gui_preview_honey_oak.png"),
)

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
    "favorite": (288, 90, 101, 61),
    "commentsTab": (51, 158, 109, 16),
    "framesTab": (165, 158, 108, 16),
    "list": (49, 175, 339, 48),
    "input": (48, 224, 256, 29),
    "send": (308, 229, 78, 21),
}

RANK_INNER = {
    "Founder": (196, 36, 42),
    "Admin": (214, 122, 36),
    "Mod": (42, 132, 196),
    "Unterstützer": (132, 72, 176),
    "Mitglied": (148, 152, 158),
}

INNER_RECT = (46, 26, 390, 256)


def font(size: int) -> ImageFont.ImageFont:
    for path in (
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
    ):
        if os.path.exists(path):
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def flood_background(pixels: np.ndarray, is_background: Callable[[int, int, int], bool]) -> np.ndarray:
    height, width, _ = pixels.shape
    background = np.zeros((height, width), dtype=bool)
    seen = np.zeros((height, width), dtype=bool)
    stack: List[Tuple[int, int]] = []
    for x in range(width):
        stack.append((0, x))
        stack.append((height - 1, x))
    for y in range(height):
        stack.append((y, 0))
        stack.append((y, width - 1))
    while stack:
        y, x = stack.pop()
        if y < 0 or x < 0 or y >= height or x >= width or seen[y, x]:
            continue
        seen[y, x] = True
        red, green, blue, _alpha = [int(v) for v in pixels[y, x]]
        if not is_background(red, green, blue):
            continue
        background[y, x] = True
        stack.append((y - 1, x))
        stack.append((y + 1, x))
        stack.append((y, x - 1))
        stack.append((y, x + 1))
    return background


def trim(image: Image.Image) -> Image.Image:
    alpha = np.array(image)[:, :, 3]
    ys, xs = np.where(alpha > 0)
    if len(xs) == 0:
        return image
    return image.crop((int(xs.min()), int(ys.min()), int(xs.max()) + 1, int(ys.max()) + 1))


def extract_sprite(path: str, crop: Tuple[int, int, int, int], is_background: Callable[[int, int, int], bool]) -> Image.Image:
    source = np.array(Image.open(path).convert("RGBA"))
    x0, y0, x1, y1 = crop
    pixels = source[y0:y1, x0:x1].copy()
    background = flood_background(pixels, is_background)
    pixels[background, 3] = 0
    return trim(Image.fromarray(pixels, "RGBA"))


def flame_background(red: int, green: int, blue: int) -> bool:
    if blue > red + 15 and blue > green + 10:
        return True
    if red >= 70 and red > green + 20 and red > blue + 20:
        return False
    return max(red, green, blue) <= 90 and (max(red, green, blue) - min(red, green, blue)) <= 40


def coin_background(red: int, green: int, blue: int) -> bool:
    if red >= 90 and red > green + 15 and green >= blue:
        return False
    if red >= 180 and green >= 140:
        return False
    if abs(red - green) < 16 and abs(green - blue) < 16 and red >= 110:
        return True
    return max(red, green, blue) <= 95 and (max(red, green, blue) - min(red, green, blue)) <= 42


def crest_background(red: int, green: int, blue: int) -> bool:
    if red >= 100 and green >= 60 and blue <= 90 and red >= green - 10:
        return False
    if red >= 120 and green <= 90 and blue <= 90:
        return False
    if red >= 180 and green >= 160 and blue >= 100:
        return False
    return max(red, green, blue) <= 100 and (max(red, green, blue) - min(red, green, blue)) <= 45


def clean_flame(image: Image.Image) -> Image.Image:
    pixels = np.array(image.convert("RGBA"))
    height, width, _ = pixels.shape
    for y in range(height):
        for x in range(width):
            red, green, blue, alpha = [int(v) for v in pixels[y, x]]
            if alpha == 0:
                continue
            if blue > red + 15 and blue > green + 10:
                pixels[y, x, 3] = 0
            elif max(red, green, blue) <= 58 and abs(red - green) <= 12 and abs(green - blue) <= 12:
                pixels[y, x, 3] = 0
            elif red <= 70 and green <= 60 and blue <= 40:
                # Drop the dark shadow smudge behind and below the flame.
                pixels[y, x, 3] = 0
    return trim(Image.fromarray(pixels, "RGBA"))


def clean_coins(image: Image.Image) -> Image.Image:
    pixels = np.array(image.convert("RGBA"))
    height, width, _ = pixels.shape
    for y in range(height):
        for x in range(width):
            red, green, blue, alpha = [int(v) for v in pixels[y, x]]
            if alpha and abs(red - green) < 16 and abs(green - blue) < 16 and red >= 110:
                pixels[y, x, 3] = 0
    return trim(Image.fromarray(pixels, "RGBA"))


def extract_icons() -> Dict[str, Image.Image]:
    flame = clean_flame(
        extract_sprite(os.path.join(SOURCE_DIR, "streak_flame.png"), (10, 15, 44, 49), flame_background)
    )
    coins = clean_coins(
        extract_sprite(os.path.join(SOURCE_DIR, "stacked_coins.png"), (4, 8, 48, 40), coin_background)
    )
    crest = extract_sprite(os.path.join(SOURCE_DIR, "rank_crest.png"), (0, 6, 32, 43), crest_background)
    if flame.width < 8 or coins.width < 8 or crest.width < 8:
        raise RuntimeError("icon extraction produced an empty sprite")
    return {"flame": flame, "coins": coins, "rank": crest}


def recolor_rank(crest: Image.Image, inner: Tuple[int, int, int]) -> Image.Image:
    pixels = np.array(crest.convert("RGBA"))
    height, width, _ = pixels.shape
    out = pixels.copy()
    for y in range(height):
        for x in range(width):
            red, green, blue, alpha = [int(v) for v in pixels[y, x]]
            if alpha == 0:
                continue
            reddish = red > green + 25 and red > blue + 20 and red >= 90 and green < 150
            if not reddish:
                continue
            shade = max(0.35, min(1.15, red / 180.0))
            out[y, x] = (
                min(255, int(inner[0] * shade)),
                min(255, int(inner[1] * shade)),
                min(255, int(inner[2] * shade)),
                255,
            )
    return Image.fromarray(out, "RGBA")


def drop_flame_shadow(image: Image.Image) -> Image.Image:
    pixels = np.array(image.convert("RGBA"))
    height, width, _ = pixels.shape
    for y in range(height):
        for x in range(width):
            red, green, blue, alpha = [int(v) for v in pixels[y, x]]
            if alpha == 0:
                continue
            if red <= 70 and green <= 60 and blue <= 40:
                pixels[y, x, 3] = 0
    return Image.fromarray(pixels, "RGBA")


def fit_icon(icon: Image.Image, max_w: int, max_h: int) -> Image.Image:
    scale = min(max_w / icon.width, max_h / icon.height)
    width = max(1, int(round(icon.width * scale)))
    height = max(1, int(round(icon.height * scale)))
    return icon.resize((width, height), Image.Resampling.NEAREST)


def is_ui_color(pixel: np.ndarray) -> bool:
    red, green, blue, alpha = [int(v) for v in pixel]
    if alpha < 16:
        return False
    return (max(red, green, blue) - min(red, green, blue)) >= 28 and max(red, green, blue) >= 70


def wood_color(frame: np.ndarray) -> np.ndarray:
    samples: List[Tuple[int, int, int]] = []
    x0, y0, x1, y1 = 42, 23, 394, 259
    for y in range(y0, min(y1, frame.shape[0])):
        for x in range(x0, min(x1, frame.shape[1])):
            pixel = frame[y, x]
            if int(pixel[3]) < 200 or is_ui_color(pixel):
                continue
            red, green, blue = int(pixel[0]), int(pixel[1]), int(pixel[2])
            if green > red + 12 and green > blue + 8:
                continue
            if red + green + blue < 160:
                continue
            samples.append((red, green, blue))
    if not samples:
        return np.array([92, 68, 48], dtype=int)
    return np.median(np.array(samples), axis=0).astype(int)


def align_inner_panel(gray: np.ndarray, target: np.ndarray) -> np.ndarray:
    """Keep the target decorations and stamp the gray slot geometry into the inner panel."""
    out = target.copy()
    wood = wood_color(target)
    x0, y0, x1, y1 = INNER_RECT
    for y in range(y0, y1):
        for x in range(x0, x1):
            source = gray[y, x]
            if int(source[3]) < 16:
                continue
            if is_ui_color(source):
                out[y, x] = source
                continue
            lum = int(source[0]) + int(source[1]) + int(source[2])
            if lum < 150:
                shade = max(18, lum // 6)
                out[y, x] = (shade, max(12, shade - 4), max(10, shade - 8), 255)
            else:
                scale = max(0.55, min(1.25, lum / 280.0))
                out[y, x] = (
                    min(255, int(wood[0] * scale)),
                    min(255, int(wood[1] * scale)),
                    min(255, int(wood[2] * scale)),
                    255,
                )
    return out


def patch_region(pixels: np.ndarray, erase: Tuple[int, int, int, int], sample: Tuple[int, int, int, int]) -> None:
    ex, ey, ew, eh = erase
    sx, sy, sw, sh = sample
    for y in range(ey, ey + eh):
        sample_y = min(max(y, sy), sy + sh - 1)
        row = pixels[sample_y, sx : sx + sw].copy()
        for index, x in enumerate(range(ex, ex + ew)):
            pixels[y, x] = row[index % sw]


def clear_bar_icons(frame: Image.Image) -> Image.Image:
    pixels = np.array(frame.convert("RGBA"))
    patch_region(pixels, (120, 61, 32, 21), (156, 61, 24, 21))
    patch_region(pixels, (297, 30, 23, 18), (324, 30, 16, 18))
    return Image.fromarray(pixels, "RGBA")


def edge_map(image: np.ndarray) -> np.ndarray:
    lum = image[:, :, :3].astype(int).mean(axis=2)
    gx = np.abs(np.diff(lum, axis=1, prepend=lum[:, :1]))
    gy = np.abs(np.diff(lum, axis=0, prepend=lum[:1, :]))
    return gx + gy


def match_slot(reference: np.ndarray, image: np.ndarray, box: Tuple[int, int, int, int]) -> Tuple[int, int, int, int]:
    x, y, w, h = box
    template = edge_map(reference)[y : y + h, x : x + w]
    best = None
    for dy in range(-3, 4):
        for dx in range(-3, 4):
            yy, xx = y + dy, x + dx
            if yy < 0 or xx < 0 or yy + h > image.shape[0] or xx + w > image.shape[1]:
                continue
            patch = edge_map(image)[yy : yy + h, xx : xx + w]
            score = float(np.mean(np.abs(template - patch)))
            if best is None or score < best[0]:
                best = (score, xx, yy)
    if best is None:
        return box
    return (best[1], best[2], w, h)


def panel_box(image: np.ndarray) -> Tuple[int, int, int, int]:
    alpha = image[:, :, 3] > 16
    # The shared inner panel is the gray card body. Decorations may stick out,
    # so measure the dark content rectangle that every frame now shares.
    x0, y0, x1, y1 = INNER_RECT
    region = image[y0:y1, x0:x1]
    dark = (region[:, :, 3] > 200) & (region[:, :, :3].astype(int).sum(axis=2) < 220)
    ys, xs = np.where(dark)
    if len(xs) == 0:
        return INNER_RECT
    return (x0 + int(xs.min()), y0 + int(ys.min()), int(xs.max() - xs.min() + 1), int(ys.max() - ys.min() + 1))


def keep_largest_component(image: Image.Image) -> Image.Image:
    """Drop disconnected specks so a crest is only its main shield."""
    pixels = np.array(image.convert("RGBA"))
    alpha = pixels[:, :, 3] > 16
    height, width = alpha.shape
    seen = np.zeros_like(alpha)
    best: List[Tuple[int, int]] = []
    for y in range(height):
        for x in range(width):
            if not alpha[y, x] or seen[y, x]:
                continue
            stack = [(y, x)]
            seen[y, x] = True
            component: List[Tuple[int, int]] = []
            while stack:
                cy, cx = stack.pop()
                component.append((cy, cx))
                for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                    if ny < 0 or nx < 0 or ny >= height or nx >= width or seen[ny, nx] or not alpha[ny, nx]:
                        continue
                    seen[ny, nx] = True
                    stack.append((ny, nx))
            if len(component) > len(best):
                best = component
    keep = np.zeros_like(alpha)
    for y, x in best:
        keep[y, x] = True
    pixels[~keep, 3] = 0
    return Image.fromarray(pixels, "RGBA")


def _honey_pixel(pixel: np.ndarray) -> bool:
    red, green, blue, alpha = [int(v) for v in pixel]
    return alpha > 200 and red > 180 and green > 100 and blue < 150 and red > blue + 40 and green > blue + 20


def _moss_pixel(pixel: np.ndarray) -> bool:
    red, green, blue, alpha = [int(v) for v in pixel]
    return alpha > 180 and green > red + 12 and green > blue + 8 and 70 < green < 240


def restore_border_decorations(output: np.ndarray, source: np.ndarray, kind: str) -> None:
    """Paint drips and leaves that hang over the inner panel back on top of the border."""
    height, width, _ = source.shape
    predicate = _honey_pixel if kind == "honey" else _moss_pixel
    mask = np.zeros((height, width), dtype=bool)
    for y in range(height):
        row = source[y]
        for x in range(width):
            if predicate(row[x]):
                mask[y, x] = True
    x0, y0, x1, y1 = INNER_RECT
    outside = mask.copy()
    outside[y0:y1, x0:x1] = False
    seen = np.zeros_like(mask)
    stack: List[Tuple[int, int]] = [(int(y), int(x)) for y, x in zip(*np.where(outside))]
    while stack:
        y, x = stack.pop()
        if y < 0 or x < 0 or y >= height or x >= width or seen[y, x] or not mask[y, x]:
            continue
        seen[y, x] = True
        stack.append((y - 1, x))
        stack.append((y + 1, x))
        stack.append((y, x - 1))
        stack.append((y, x + 1))
    overhang = seen.copy()
    overhang[:y0, :] = False
    overhang[y1:, :] = False
    overhang[:, :x0] = False
    overhang[:, x1:] = False
    output[overhang] = source[overhang]


def solid_streak_border(pixels: np.ndarray) -> None:
    """Replace the dashed brown pixels under the gold Streak pill with one solid outline."""
    pixels[84, 119:202] = (79, 38, 35, 255)


def measure_frames(frames: Dict[str, np.ndarray]) -> None:
    print("slot measurements (x, y, w, h); max allowed drift is 1px")
    reference = frames["default_gray"]
    worst = 0
    panel_ref = panel_box(reference)
    for frame_id, pixels in frames.items():
        measured_panel = panel_box(pixels)
        drift = max(abs(measured_panel[i] - panel_ref[i]) for i in range(4))
        worst = max(worst, drift)
        print(f"  inner-panel {frame_id:12} {measured_panel} drift={drift}")
    for name, box in SLOTS.items():
        parts = []
        base = match_slot(reference, reference, box)
        for frame_id, pixels in frames.items():
            value = match_slot(reference, pixels, box)
            drift = max(abs(value[i] - base[i]) for i in range(4))
            worst = max(worst, drift)
            parts.append(f"{frame_id}={value} drift={drift}")
        print(f"  {name:12} " + " | ".join(parts))
    print("worst slot drift", worst)
    if worst > 1:
        raise RuntimeError(f"frame slots differ by {worst}px")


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


def draw_pixel_bevel(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, fill, highlight, shadow, outline, inset: bool) -> None:
    if w < 4 or h < 4:
        return
    draw.rectangle((x, y, x + w - 1, y + h - 1), fill=fill)
    top_left = shadow if inset else highlight
    bottom_right = highlight if inset else shadow
    draw.line((x + 1, y, x + w - 2, y), fill=outline)
    draw.line((x + 1, y + h - 1, x + w - 2, y + h - 1), fill=outline)
    draw.line((x, y + 1, x, y + h - 2), fill=outline)
    draw.line((x + w - 1, y + 1, x + w - 1, y + h - 2), fill=outline)
    draw.line((x + 1, y + 1, x + w - 2, y + 1), fill=top_left)
    draw.line((x + 1, y + 1, x + 1, y + h - 2), fill=top_left)
    draw.line((x + 1, y + h - 2, x + w - 2, y + h - 2), fill=bottom_right)
    draw.line((x + w - 2, y + 1, x + w - 2, y + h - 2), fill=bottom_right)


def draw_centered(draw: ImageDraw.ImageDraw, text: str, box: Tuple[int, int, int, int], fill, size: int, nudge: int = 0, nudge_x: int = 0) -> None:
    x, y, w, h = box
    draw.text((x + w / 2 + nudge_x, y + h / 2 + nudge), text, font=font(size), fill=fill, anchor="mm")


def draw_bold_centered(draw: ImageDraw.ImageDraw, text: str, box: Tuple[int, int, int, int], fill, size: int, nudge: int = 0) -> None:
    draw_centered(draw, text, box, fill, size, nudge)
    draw_centered(draw, text, box, fill, size, nudge, 1)


def wrap_text(text: str, max_width: int, size: int) -> List[str]:
    words = text.split(" ")
    lines: List[str] = []
    current = ""
    face = font(size)
    for word in words:
        trial = word if not current else current + " " + word
        if face.getlength(trial) <= max_width:
            current = trial
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def draw_icon_group(
    canvas: Image.Image,
    draw: ImageDraw.ImageDraw,
    icon: Image.Image,
    text: str,
    box: Tuple[int, int, int, int],
    fill,
    size: int,
    gap: int,
    icon_shift: int = 0,
    icon_shift_y: int = 0,
    text_shift_x: int = 0,
    text_nudge_y: int = 3,
) -> None:
    x, y, w, h = box
    face = font(size)
    inset = 8 * (gap // 5 if gap >= 5 else 1)
    icon_x = x + inset + icon_shift
    icon_y = y + max(0, (h - icon.height) // 2) + icon_shift_y
    canvas.alpha_composite(icon, (icon_x, icon_y))
    # Text layout stays independent of icon-only shifts.
    text_x = x + inset + icon.width + max(6, gap)
    text_w = max(8, x + w - text_x - 4)
    draw.text((text_x + text_w / 2 + text_shift_x, y + h / 2 + text_nudge_y), text, font=face, fill=fill, anchor="mm")


def compose_preview(
    frame: Image.Image,
    crest: Image.Image,
    coins: Image.Image,
    flame: Image.Image,
    path: str,
    scale: int = 2,
    frames_tab: bool = False,
    frame_thumbs: Dict[str, Image.Image] | None = None,
    other_profile: bool = False,
) -> None:
    def px(size: int) -> int:
        return max(8, int(round(size * scale / 2)))

    canvas = Image.new("RGBA", (frame.width * scale, frame.height * scale + px(18)), (18, 20, 24, 255))
    art = frame.resize((frame.width * scale, frame.height * scale), Image.Resampling.NEAREST)
    top = px(14)
    canvas.alpha_composite(art, (0, top))
    draw = ImageDraw.Draw(canvas)

    def box(name: str) -> Tuple[int, int, int, int]:
        x, y, w, h = SLOTS[name]
        return (x * scale, top + y * scale, w * scale, h * scale)

    head_box = box("portraitHead")
    head_size = min(head_box[2], head_box[3]) - 4
    head = sample_head(head_size)
    canvas.alpha_composite(
        head,
        (head_box[0] + (head_box[2] - head.width) // 2, head_box[1] + (head_box[3] - head.height) // 2),
    )

    white = (245, 245, 245, 255)
    gold = (255, 214, 96, 255)
    aqua = (150, 220, 230, 255)
    title = "PROFIL VON DONSPERO" if other_profile else "PROFIL VON JOXOTV"
    header_box = box("header")
    header_size = px(16)
    while header_size > 8 and font(header_size).getlength(title) > header_box[2] - 10 * scale:
        header_size -= 1
    draw_bold_centered(draw, title, header_box, white, header_size, 0)

    coin_icon = coins.resize((coins.width * scale, coins.height * scale), Image.Resampling.NEAREST)
    flame_icon = flame.resize((flame.width * scale, flame.height * scale), Image.Resampling.NEAREST)
    draw_icon_group(canvas, draw, coin_icon, "500", box("coin"), gold, px(14), 5 * scale, 1 * scale, 0, -5 * scale, px(3) - scale)
    draw_icon_group(canvas, draw, flame_icon, "STREAK 3", box("flame"), gold, px(13), 5 * scale, 0, 0, -3 * scale, -scale)
    rep_icon = Image.open(os.path.join(OUT_DIR, "icon_rep.png")).convert("RGBA")
    rep_icon = rep_icon.resize((12 * scale, 12 * scale), Image.Resampling.NEAREST)
    draw_icon_group(canvas, draw, rep_icon, "REP +0", box("rep"), aqua, px(13), 5 * scale, 0, 0, 0, scale)
    rank_label = "VIP+" if other_profile else "OWNER"
    icon_name = "icon_rank_vipplus.png" if other_profile else "icon_rank_owner.png"
    rank_icon = Image.open(os.path.join(OUT_DIR, icon_name)).convert("RGBA")
    rank_icon = rank_icon.resize((12 * scale, 12 * scale), Image.Resampling.NEAREST)
    rank_box = box("rank")
    rank_font = font(px(13))
    label_w = rank_font.getlength(rank_label)
    group_w = rank_icon.width + 4 * scale + label_w
    group_x = rank_box[0] + max(2 * scale, (rank_box[2] - group_w) / 2)
    canvas.alpha_composite(rank_icon, (int(group_x), int(rank_box[1] + (rank_box[3] - rank_icon.height) / 2)))
    rank_text_x = group_x + rank_icon.width + 4 * scale
    rank_text_y = rank_box[1] + rank_box[3] / 2
    draw.text((rank_text_x, rank_text_y), rank_label, font=rank_font, fill=white, anchor="lm")
    draw.text((rank_text_x + max(1, scale // 2), rank_text_y), rank_label, font=rank_font, fill=white, anchor="lm")

    header = (200, 205, 214, 255)
    bio = box("bio")
    draw_centered(draw, "Beschreibung", (bio[0] + 8, top + 99 * scale, bio[2] - 16, 9 * scale), header, px(10))
    if other_profile:
        draw.text((122 * scale, top + 113 * scale), "Baue gerade am Spawn.", font=font(px(12)), fill=(230, 230, 230, 255))
    if not other_profile:
        pencil = Image.open(os.path.join(OUT_DIR, "icon_edit.png")).convert("RGBA")
        pencil = pencil.resize((7 * scale, 7 * scale), Image.Resampling.NEAREST)
        canvas.alpha_composite(pencil, (247 * scale, top + 137 * scale))
        draw_centered(draw, "Edit", (252 * scale, top + 134 * scale, 26 * scale, 14 * scale), white, px(9))

    fav = box("favorite")
    draw_centered(draw, "Lieblingsperson", (fav[0] + 8, top + 98 * scale, fav[2] - 16, 9 * scale), header, px(10))
    fav_size = 20 * scale
    fav_x = fav[0] + (fav[2] - fav_size) // 2
    fav_y = top + 107 * scale
    draw.rectangle((fav_x, fav_y, fav_x + fav_size - 1, fav_y + fav_size - 1), fill=(14, 14, 18, 255), outline=(26, 26, 30, 255))
    draw_centered(draw, "Niemand", (fav[0] + 8, top + 128 * scale, fav[2] - 16, 6 * scale), (210, 210, 210, 255), px(10))
    if not other_profile:
        pencil = Image.open(os.path.join(OUT_DIR, "icon_edit.png")).convert("RGBA")
        pencil = pencil.resize((7 * scale, 7 * scale), Image.Resampling.NEAREST)
        canvas.alpha_composite(pencil, (322 * scale, top + 137 * scale))
        draw_centered(draw, "Edit", (327 * scale, top + 134 * scale, 28 * scale, 14 * scale), white, px(9))

    comments_label = "Kommentare (+4)" if other_profile else "Kommentare (+0)"
    draw_centered(draw, comments_label, box("commentsTab"), white, px(12), 0)
    if other_profile:
        # Cover the baked Frames tab with the panel pixel sampled beside it. Stop above y=175.
        above = frame.getpixel((220, 155))[:3]
        if above == (64, 53, 46) or frame.getpixel((278, 165))[:3] == (62, 52, 44):
            fill_cover = (62, 52, 44, 255)
        elif above == (77, 57, 40) or frame.getpixel((278, 165))[:3] == (75, 55, 39):
            fill_cover = (75, 55, 39, 255)
        else:
            fill_cover = (74, 73, 82, 255)
        draw.rectangle(
            (162 * scale, top + 156 * scale, 277 * scale - 1, top + 175 * scale - 1),
            fill=fill_cover,
        )
        # Other profiles hide the baked Edit pills with the same inset cover as the live screen.
        above = frame.getpixel((220, 155))[:3]
        if above == (64, 53, 46):
            bio_fill = (42, 35, 30, 255)
            fav_fill = (43, 35, 30, 255)
        elif above == (77, 57, 40):
            bio_fill = (50, 37, 26, 255)
            fav_fill = (51, 38, 26, 255)
        else:
            bio_fill = (49, 49, 57, 255)
            fav_fill = (50, 50, 57, 255)
        draw.rectangle((246 * scale, top + 134 * scale, (246 + 34) * scale - 1, top + 147 * scale - 1), fill=bio_fill)
        draw.rectangle((320 * scale, top + 134 * scale, (320 + 38) * scale - 1, top + 147 * scale - 1), fill=fav_fill)
        # The baked Edit pill sits on y=147. Repaint that span with the line color beside it.
        bio_line = frame.getpixel((200, 147))
        fav_line = frame.getpixel((310, 147))
        line_y = top + 147 * scale
        draw.rectangle((246 * scale, line_y, (246 + 34) * scale - 1, line_y + scale - 1), fill=bio_line)
        draw.rectangle((320 * scale, line_y, (320 + 38) * scale - 1, line_y + scale - 1), fill=fav_line)
    else:
        draw_centered(draw, "Frames", box("framesTab"), (230, 230, 230, 255), px(12), 0, -3 * scale)
    fill = frame.getpixel((100, 190))
    border = frame.getpixel((200, 177))
    panel = frame.getpixel((200, 180))
    if other_profile:
        well = (49 * scale, top + 175 * scale, 339 * scale, 48 * scale)
        draw_other_comments(canvas, draw, well, scale, fill)
        draw_other_comment_bar(draw, scale, top)
    else:
        # Own profile hides the comment field and Senden, and extends the list box down.
        draw.rectangle((46 * scale, top + 222 * scale, 390 * scale, top + 254 * scale), fill=panel)
        well = (49 * scale, top + 175 * scale, 339 * scale, 78 * scale)
        draw.rectangle((well[0] + 2, well[1] + 2, well[0] + well[2] - 3, well[1] + well[3] - 3), fill=fill)
        draw.rectangle((well[0], well[1], well[0] + well[2] - 1, well[1] + well[3] - 1), outline=border)
        if frames_tab:
            draw_frame_cards(canvas, draw, well, scale, frame_thumbs or {})
        else:
            draw_centered(draw, "Noch keine Kommentare.", well, (210, 210, 210, 255), px(13))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    canvas.save(path)


def draw_other_comments(
    canvas: Image.Image,
    draw: ImageDraw.ImageDraw,
    well: Tuple[int, int, int, int],
    scale: int,
    fill,
) -> None:
    """Other-player comment page: two compact rows, delete marks, and the pager."""
    rows = (
        ("JoxoTV", "+1 Rep", (255, 214, 96, 255), "Schoenes Profil!"),
        ("Alex", "-4 Rep", (255, 107, 107, 255), "Bitte Spawn aufraeumen."),
    )
    list_x = well[0] + 10 * scale
    list_y = well[1] + 8 * scale
    list_w = well[2] - 14 * scale
    list_h = well[3] - 12 * scale - 16 * scale
    row_h = list_h / 2
    head = int(min(14 * scale, row_h - 2 * scale))
    name_font = font(max(8, int(round(10 * scale / 2))))
    message_font = font(max(8, int(round(9 * scale / 2))))
    for index, (author, badge, badge_color, message) in enumerate(rows):
        y = list_y + index * row_h
        canvas.alpha_composite(sample_head(max(8, head)), (int(list_x + scale), int(y + max(scale, (row_h - head) / 2))))
        text_x = list_x + head + 7 * scale
        draw.text((text_x, y + scale), author, font=name_font, fill=(255, 255, 255, 255))
        author_w = name_font.getlength(author)
        draw.text((text_x + author_w + 4 * scale, y + scale), badge, font=name_font, fill=badge_color)
        draw.text((text_x, y + row_h / 2), message, font=message_font, fill=(210, 210, 210, 255))
        delete_x = list_x + list_w - 19 * scale
        delete_y = y + scale
        delete = min(10 * scale, max(8, row_h - 2 * scale))
        draw.rectangle((delete_x, delete_y, delete_x + delete - 1, delete_y + delete - 1), fill=(148, 43, 43, 255), outline=(90, 21, 21, 255))
        draw_centered(draw, "X", (int(delete_x), int(delete_y), int(delete), int(delete)), (255, 255, 255, 255), max(8, int(round(9 * scale / 2))))
    pager_y = well[1] + well[3] - 19 * scale
    draw_centered(draw, "<", (well[0] + well[2] - 52 * scale, pager_y, 12 * scale, 10 * scale), (255, 255, 255, 255), max(8, int(round(10 * scale / 2))))
    draw_centered(draw, "1/2", (well[0] + well[2] - 40 * scale, pager_y, 22 * scale, 10 * scale), (255, 255, 255, 255), max(8, int(round(10 * scale / 2))))
    draw_centered(draw, ">", (well[0] + well[2] - 18 * scale, pager_y, 12 * scale, 10 * scale), (255, 255, 255, 255), max(8, int(round(10 * scale / 2))))


def draw_other_comment_bar(draw: ImageDraw.ImageDraw, scale: int, top: int) -> None:
    draw.text((56 * scale, top + 232 * scale), "Kommentar schreiben...", font=font(max(8, int(round(11 * scale / 2)))), fill=(154, 154, 154, 255))
    toggle_x = (48 + 256 - 20) * scale
    toggle_y = top + (224 + 7) * scale
    toggle_w = 14 * scale
    toggle_h = 16 * scale
    draw_pixel_bevel(draw, toggle_x, toggle_y, toggle_w, toggle_h, (44, 44, 50, 255), (74, 74, 82, 255), (22, 22, 26, 255), (14, 14, 18, 255), inset=False)
    draw_centered(draw, "+", (toggle_x, toggle_y, toggle_w, toggle_h), (125, 206, 160, 255), max(8, int(round(11 * scale / 2))))
    send_x = 308 * scale
    send_y = top + (229 + 1) * scale
    send_w = 78 * scale
    send_h = 21 * scale
    draw_centered(draw, "Senden", (send_x, send_y + 2 * scale, send_w, int(send_h * 0.52)), (255, 255, 255, 255), max(8, int(round(11 * scale / 2))))
    draw_centered(draw, "5c · +1 Rep", (send_x, send_y + int(send_h * 0.42) + 2 * scale, send_w, int(send_h * 0.52)), (232, 255, 232, 255), max(8, int(round(9 * scale / 2))))


def draw_frame_cards(
    canvas: Image.Image,
    draw: ImageDraw.ImageDraw,
    well: Tuple[int, int, int, int],
    scale: int,
    thumbs: Dict[str, Image.Image],
) -> None:
    """Own-profile Frames tab: three cards, emerald badge only on the equipped one."""
    gap = 4 * scale
    cards = (
        ("default_gray", "Standard Grau", True),
        ("mossy_forest", "Wald & Moos", False),
        ("honey_oak", "Honig & Bienen", False),
    )
    card_w = (well[2] - gap * (len(cards) + 1)) / len(cards)
    card_h = well[3] - gap * 2
    label_size = max(8, int(round(11 * scale / 2)))
    for index, (frame_id, name, equipped) in enumerate(cards):
        x = well[0] + gap + index * (card_w + gap)
        y = well[1] + gap
        draw_pixel_bevel(draw, int(x), int(y), int(card_w), int(card_h), (16, 16, 20, 255), (90, 90, 98, 255), (26, 26, 30, 255), (10, 10, 12, 255), inset=True)
        thumb_h = max(18 * scale, card_h - 28 * scale)
        thumb_w = thumb_h * (438 / 283)
        if thumb_w > card_w - 8 * scale:
            thumb_w = card_w - 8 * scale
            thumb_h = thumb_w * (283 / 438)
        thumb = thumbs.get(frame_id)
        if thumb is not None:
            fitted = thumb.resize((max(1, int(thumb_w)), max(1, int(thumb_h))), Image.Resampling.NEAREST)
            canvas.alpha_composite(fitted, (int(x + (card_w - fitted.width) / 2), int(y + 2 * scale)))
        draw_centered(
            draw,
            name,
            (int(x), int(y + 2 * scale + thumb_h), int(card_w), int(10 * scale)),
            (255, 255, 255, 255),
            label_size,
        )
        button_x = x + 6 * scale
        button_y = well[1] + well[3] - 18 * scale
        button_w = card_w - 12 * scale
        button_h = 14 * scale
        if equipped:
            draw.rectangle(
                (button_x, button_y, button_x + button_w - 1, button_y + button_h - 1),
                fill=(46, 125, 75, 255),
            )
            inset = max(1, scale)
            draw.rectangle(
                (
                    button_x + inset,
                    button_y + inset,
                    button_x + button_w - 1 - inset,
                    button_y + button_h - 1 - inset,
                ),
                fill=(31, 90, 52, 255),
            )
            draw.line(
                (button_x + inset, button_y + inset, button_x + button_w - 2 - inset, button_y + inset),
                fill=(62, 143, 92, 255),
            )
            label = "Ausgerüstet"
        else:
            label = "Kaufen (40c)" if frame_id == "mossy_forest" else "Kaufen (50c)"
            draw_pixel_bevel(draw, int(button_x), int(button_y), int(button_w), int(button_h), (58, 58, 66, 255), (106, 106, 116, 255), (26, 26, 30, 255), (10, 10, 12, 255), inset=False)
            lock = Image.open(os.path.join(OUT_DIR, "icon_lock.png")).convert("RGBA")
            lock = lock.resize((8 * scale, 8 * scale), Image.Resampling.NEAREST)
            canvas.alpha_composite(lock, (int(button_x + 3 * scale), int(button_y + 3 * scale)))
        draw_centered(
            draw,
            label,
            (int(button_x), int(button_y), int(button_w), int(button_h)),
            (255, 255, 255, 255),
            label_size,
        )


def render_artifact_previews(dest: str) -> None:
    os.makedirs(dest, exist_ok=True)
    loaded: Dict[str, Image.Image] = {}
    names = {
        "default_gray": "gui_preview_gray.png",
        "mossy_forest": "gui_preview_forest.png",
        "honey_oak": "gui_preview_honey_oak.png",
    }
    for frame_id, frame_name, _preview_name in FRAMES:
        loaded[frame_id] = Image.open(os.path.join(OUT_DIR, frame_name)).convert("RGBA")
    coins = Image.open(os.path.join(OUT_DIR, "icon_coins.png")).convert("RGBA")
    flame = Image.open(os.path.join(OUT_DIR, "icon_streak.png")).convert("RGBA")
    crest = Image.open(os.path.join(OUT_DIR, "icon_rank_founder.png")).convert("RGBA")
    scale = 3
    for frame_id, preview_name in names.items():
        path = os.path.join(dest, preview_name)
        compose_preview(loaded[frame_id], crest, coins, flame, path, scale=scale)
        print("preview", path)
    other_path = os.path.join(dest, "gui_preview_other_profile.png")
    compose_preview(loaded["default_gray"], crest, coins, flame, other_path, scale=scale, other_profile=True)
    print("preview", other_path)
    frames_path = os.path.join(dest, "gui_preview_frames_tab.png")
    compose_preview(
        loaded["default_gray"],
        crest,
        coins,
        flame,
        frames_path,
        scale=scale,
        frames_tab=True,
        frame_thumbs=loaded,
    )
    print("preview", frames_path)


def rank_file(rank: str) -> str:
    if rank == "Unterstützer":
        return "icon_rank_unterstuetzer.png"
    return "icon_rank_" + rank.lower() + ".png"


def main() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    extracted = extract_icons()
    # Keep enough pixels that the jagged flame, stacked coins, and crest stay recognizable.
    flame = drop_flame_shadow(fit_icon(extracted["flame"], 18, 21))
    coins = fit_icon(extracted["coins"], 16, 17)
    crest = keep_largest_component(fit_icon(extracted["rank"], 15, 19))
    flame.save(os.path.join(OUT_DIR, "icon_streak.png"))
    coins.save(os.path.join(OUT_DIR, "icon_coins.png"))
    for rank, color in RANK_INNER.items():
        recolor_rank(crest, color).save(os.path.join(OUT_DIR, rank_file(rank)))

    founder = recolor_rank(crest, RANK_INNER["Founder"])
    prepared: Dict[str, Image.Image] = {}
    for frame_id, frame_name, _preview_name in FRAMES:
        aligned = os.path.join(ALIGNED_DIR, frame_name)
        source_path = aligned if os.path.exists(aligned) else os.path.join(OUT_DIR, frame_name)
        prepared[frame_id] = clear_bar_icons(Image.open(source_path).convert("RGBA"))

    sources = {frame_id: np.array(image) for frame_id, image in prepared.items()}
    gray = sources["default_gray"]
    outputs: Dict[str, np.ndarray] = {"default_gray": gray.copy()}
    for frame_id in ("mossy_forest", "honey_oak"):
        outputs[frame_id] = align_inner_panel(gray, sources[frame_id])

    measure_frames(outputs)
    restore_border_decorations(outputs["honey_oak"], sources["honey_oak"], "honey")
    restore_border_decorations(outputs["mossy_forest"], sources["mossy_forest"], "moss")
    for pixels in outputs.values():
        solid_streak_border(pixels)
    for frame_id, frame_name, preview_name in FRAMES:
        painted = Image.fromarray(outputs[frame_id], "RGBA")
        frame_path = os.path.join(OUT_DIR, frame_name)
        painted.save(frame_path)
        compose_preview(painted, founder, coins, flame, os.path.join(PREVIEW_DIR, preview_name))
        print("updated", frame_path, "preview", preview_name)


if __name__ == "__main__":
    if len(sys.argv) > 1 and sys.argv[1] == "--previews":
        target = sys.argv[2] if len(sys.argv) > 2 else "/opt/cursor/artifacts"
        render_artifact_previews(target)
    else:
        main()
