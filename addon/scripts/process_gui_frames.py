#!/usr/bin/env python3
"""Clean, pixel-polish, and align the Cross Profiles GUI frame artworks.

The four source paintings share one inner profile layout, but decorative frames
extend past that panel by different amounts. This script:

1. Keys only the exterior black background to alpha, keeping inner dark slots.
2. Downsamples to the native pixel grid and snaps AI haze to hard pixels.
3. Aligns every frame so the inner panel, buttons, and slots share one canvas.
4. Writes the in-game PNGs, a slot map, and composed preview images.
"""

from __future__ import annotations

import json
import os
from typing import Dict, List, Tuple

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
SOURCE_DIR = os.path.join(os.path.dirname(__file__), "sources")
OUT_DIR = os.path.join(ROOT, "core", "src", "main", "resources", "assets", "profiles", "textures", "gui")
SLOT_PATH = os.path.join(os.path.dirname(__file__), "gui_slots.json")
PREVIEW_DIR = "/cursor/stores/bot"

NATIVE_SCALE = 4
FLOOD_MAX = 6
FRINGE_MAX = 12
ALPHA_CUTOFF = 128
PALETTE_COLORS = 160
CANVAS_PAD = 2

FRAMES = (
    ("default_gray", "default_gray_source.png", "frame_default_gray.png", "gui_preview_gray.png"),
    ("mossy_forest", "mossy_forest_source.png", "frame_mossy_forest.png", "gui_preview_forest.png"),
    ("honey_oak", "honey_oak_source.png", "frame_honey_oak.png", "gui_preview_honey_oak.png"),
)

# Measured on the cleaned default-gray native grid, before canvas padding.
# Values are x, y, w, h and include the painted slot border.
GRAY_SLOTS = {
    "header": (20, 14, 244, 23),
    "coin": (268, 15, 68, 21),
    "coinText": (290, 18, 42, 14),
    "close": (339, 15, 24, 21),
    "portrait": (23, 42, 63, 67),
    "portraitHead": (31, 51, 48, 50),
    "flame": (92, 46, 86, 25),
    "flameText": (116, 52, 58, 14),
    "rep": (185, 46, 87, 25),
    "repButton": (279, 46, 81, 24),
    "bio": (88, 77, 173, 61),
    "bioEdit": (219, 121, 34, 14),
    "favorite": (262, 77, 101, 61),
    "favoriteEdit": (294, 121, 37, 14),
    "commentsTab": (25, 145, 109, 16),
    "framesTab": (139, 145, 108, 16),
    "list": (23, 162, 339, 48),
    "input": (22, 211, 256, 29),
    "send": (282, 216, 78, 21),
}


def key_exterior(rgb: np.ndarray) -> np.ndarray:
    """Return an alpha mask that is 0 only on the exterior black background."""
    height, width, _ = rgb.shape
    mx = rgb.max(axis=2)
    walkable = mx <= FLOOD_MAX
    exterior = np.zeros((height, width), dtype=bool)
    stack: List[Tuple[int, int]] = []
    for x in range(width):
        if walkable[0, x]:
            stack.append((0, x))
        if walkable[height - 1, x]:
            stack.append((height - 1, x))
    for y in range(height):
        if walkable[y, 0]:
            stack.append((y, 0))
        if walkable[y, width - 1]:
            stack.append((y, width - 1))
    while stack:
        y, x = stack.pop()
        if y < 0 or x < 0 or y >= height or x >= width or exterior[y, x] or not walkable[y, x]:
            continue
        exterior[y, x] = True
        stack.append((y - 1, x))
        stack.append((y + 1, x))
        stack.append((y, x - 1))
        stack.append((y, x + 1))

    # Eat only the near-black compression fringe that already touches transparency.
    # Dark inner outlines stay, because they do not border the exterior.
    for _ in range(2):
        neighbor = np.zeros_like(exterior)
        neighbor[1:, :] |= exterior[:-1, :]
        neighbor[:-1, :] |= exterior[1:, :]
        neighbor[:, 1:] |= exterior[:, :-1]
        neighbor[:, :-1] |= exterior[:, 1:]
        fringe = (~exterior) & neighbor & (mx <= FRINGE_MAX)
        # Keep a fringe pixel if it sits against a clearly painted color.
        painted = mx >= 28
        painted_neighbor = np.zeros_like(exterior)
        painted_neighbor[1:, :] |= painted[:-1, :]
        painted_neighbor[:-1, :] |= painted[1:, :]
        painted_neighbor[:, 1:] |= painted[:, :-1]
        painted_neighbor[:, :-1] |= painted[:, 1:]
        exterior |= fringe & ~painted_neighbor
    alpha = np.where(exterior, 0, 255).astype(np.uint8)
    return alpha


def load_keyed(path: str) -> Image.Image:
    rgb = np.array(Image.open(path).convert("RGB"))
    alpha = key_exterior(rgb)
    rgba = np.dstack([rgb, alpha])
    return Image.fromarray(rgba, "RGBA")


def native_preview(keyed: Image.Image) -> np.ndarray:
    small = keyed.resize(
        (keyed.width // NATIVE_SCALE, keyed.height // NATIVE_SCALE),
        Image.Resampling.BOX,
    )
    arr = np.array(small)
    arr[:, :, 3] = np.where(arr[:, :, 3] >= ALPHA_CUTOFF, 255, 0)
    return arr


def components(mask: np.ndarray, min_area: int) -> List[Tuple[int, int, int, int, int]]:
    height, width = mask.shape
    seen = np.zeros_like(mask, dtype=bool)
    found: List[Tuple[int, int, int, int, int]] = []
    ys, xs = np.where(mask)
    for y0, x0 in zip(ys.tolist(), xs.tolist()):
        if seen[y0, x0]:
            continue
        stack = [(y0, x0)]
        seen[y0, x0] = True
        points: List[Tuple[int, int]] = []
        while stack:
            y, x = stack.pop()
            points.append((x, y))
            for ny, nx in ((y - 1, x), (y + 1, x), (y, x - 1), (y, x + 1)):
                if 0 <= ny < height and 0 <= nx < width and mask[ny, nx] and not seen[ny, nx]:
                    seen[ny, nx] = True
                    stack.append((ny, nx))
        if len(points) >= min_area:
            xs2 = [p[0] for p in points]
            ys2 = [p[1] for p in points]
            found.append((min(xs2), min(ys2), max(xs2), max(ys2), len(points)))
    found.sort(key=lambda item: -item[4])
    return found


def detect_landmarks(native: np.ndarray) -> Dict[str, Tuple[float, float, float, float]]:
    rgb = native[:, :, :3].astype(np.int16)
    alpha = native[:, :, 3] > 0
    red, green, blue = rgb[:, :, 0], rgb[:, :, 1], rgb[:, :, 2]
    height, width = alpha.shape

    def centers(box: Tuple[int, int, int, int, int]) -> Tuple[float, float, float, float]:
        x0, y0, x1, y1, _ = box
        return (x0, y0, x1 - x0 + 1, y1 - y0 + 1)

    blue_mask = (blue > 70) & (blue > red + 12) & (blue + 8 >= green) & (red < 170) & alpha
    blue_boxes = components(blue_mask, 30)
    comments = None
    rep = None
    for box in blue_boxes:
        x0, y0, x1, y1, area = box
        bw, bh = x1 - x0 + 1, y1 - y0 + 1
        if comments is None and 120 < y0 < 170 and x0 < width * 0.45 and bw > 60 and bh < 28:
            comments = centers(box)
        if rep is None and 35 < y0 < 90 and width * 0.35 < x0 < width * 0.75 and bw > 50:
            rep = centers(box)

    green_mask = (green > 100) & (green > red + 25) & (green > blue + 12) & (red < 180) & alpha
    green_boxes = [box for box in components(green_mask, 40) if box[0] > width * 0.55]
    send = None
    rep_button = None
    for box in green_boxes:
        x0, y0, x1, y1, _ = box
        bw, bh = x1 - x0 + 1, y1 - y0 + 1
        if bw < 40 or bh > 36:
            continue
        if y0 > height * 0.7 and send is None:
            send = centers(box)
        elif 35 < y0 < 90 and rep_button is None:
            rep_button = centers(box)

    tan_mask = (red > 115) & (green > 75) & (blue < 120) & (red > blue + 25) & alpha
    frames = None
    for box in components(tan_mask, 40):
        x0, y0, x1, y1, _ = box
        bw, bh = x1 - x0 + 1, y1 - y0 + 1
        if 120 < y0 < 175 and width * 0.28 < x0 < width * 0.55 and bw > 60 and bh < 28:
            frames = centers(box)
            break

    red_mask = (red > 110) & (green < 140) & (blue < 140) & (red > green + 25) & alpha
    close = None
    close_region = red_mask.copy()
    close_region[50:, :] = False
    close_region[:, : int(width * 0.78)] = False
    close_boxes = components(close_region, 12)
    if close_boxes:
        xs0 = min(box[0] for box in close_boxes)
        ys0 = min(box[1] for box in close_boxes)
        xs1 = max(box[2] for box in close_boxes)
        ys1 = max(box[3] for box in close_boxes)
        if xs1 - xs0 <= 40 and ys1 - ys0 <= 36:
            close = (xs0, ys0, xs1 - xs0 + 1, ys1 - ys0 + 1)

    landmarks = {
        "comments": comments,
        "frames": frames,
        "send": send,
        "repButton": rep_button,
    }
    if rep is not None:
        landmarks["rep"] = rep
    if close is not None:
        landmarks["close"] = close
    missing = [name for name, value in landmarks.items() if value is None]
    if missing:
        raise RuntimeError("Could not detect landmarks: " + ", ".join(missing))
    return landmarks


def fit_transform(
    source: Dict[str, Tuple[float, float, float, float]],
    target: Dict[str, Tuple[float, float, float, float]],
) -> Tuple[float, float, float]:
    names = [name for name in source if name in target]
    if len(names) < 3:
        raise RuntimeError("Not enough shared landmarks to align frames")
    scales: List[float] = []
    for name in names:
        sw, sh = source[name][2], source[name][3]
        tw, th = target[name][2], target[name][3]
        if sw > 0:
            scales.append(tw / sw)
        if sh > 0:
            scales.append(th / sh)
    scale = float(np.median(np.array(scales)))
    offsets_x: List[float] = []
    offsets_y: List[float] = []
    for name in names:
        sx, sy, sw, sh = source[name]
        tx, ty, tw, th = target[name]
        offsets_x.append((tx + tw / 2.0) - scale * (sx + sw / 2.0))
        offsets_y.append((ty + th / 2.0) - scale * (sy + sh / 2.0))
    return scale, float(np.median(np.array(offsets_x))), float(np.median(np.array(offsets_y)))


def refine_offset(
    source_native: np.ndarray,
    target_native: np.ndarray,
    scale: float,
    offset_x: float,
    offset_y: float,
) -> Tuple[float, float]:
    """Nudge the fitted offset by whole native pixels using slot-band correlation."""
    target_l = target_native[:, :, :3].astype(np.float32).mean(axis=2)
    # Compare the inner panel band, skipping outer decorations.
    y0, y1, x0, x1 = 40, 210, 20, 360
    best = None
    base_x = int(round(offset_x))
    base_y = int(round(offset_y))
    scaled = Image.fromarray(source_native, "RGBA").resize(
        (
            max(1, int(round(source_native.shape[1] * scale))),
            max(1, int(round(source_native.shape[0] * scale))),
        ),
        Image.Resampling.NEAREST,
    )
    scaled_l = np.array(scaled).astype(np.float32)[:, :, :3].mean(axis=2)
    for dy in range(base_y - 3, base_y + 4):
        for dx in range(base_x - 3, base_x + 4):
            sx0 = x0 - dx
            sy0 = y0 - dy
            th, tw = y1 - y0, x1 - x0
            if sx0 < 0 or sy0 < 0 or sx0 + tw > scaled_l.shape[1] or sy0 + th > scaled_l.shape[0]:
                continue
            patch = scaled_l[sy0 : sy0 + th, sx0 : sx0 + tw]
            ref = target_l[y0:y1, x0:x1]
            a = ref - ref.mean()
            b = patch - patch.mean()
            denom = float(np.sqrt((a * a).sum() * (b * b).sum()) + 1e-6)
            corr = float((a * b).sum() / denom)
            if best is None or corr > best[0]:
                best = (corr, dx, dy)
    if best is None:
        return offset_x, offset_y
    return float(best[1]), float(best[2])


def opaque_bounds(image: Image.Image) -> Tuple[int, int, int, int]:
    alpha = np.array(image)[:, :, 3]
    ys, xs = np.where(alpha > 0)
    return int(xs.min()), int(ys.min()), int(xs.max()), int(ys.max())


def place_on_canvas(
    keyed: Image.Image,
    scale_from_native: float,
    offset_x: float,
    offset_y: float,
    canvas_size: Tuple[int, int],
    origin: Tuple[int, int],
) -> Image.Image:
    """Resample a keyed full-res painting onto the shared canvas."""
    native_w = keyed.width / NATIVE_SCALE
    native_h = keyed.height / NATIVE_SCALE
    placed_w = max(1, int(round(native_w * scale_from_native)))
    placed_h = max(1, int(round(native_h * scale_from_native)))
    resampled = keyed.resize((placed_w, placed_h), Image.Resampling.BOX)
    canvas = Image.new("RGBA", canvas_size, (0, 0, 0, 0))
    paste_x = int(round(origin[0] + offset_x))
    paste_y = int(round(origin[1] + offset_y))
    canvas.paste(resampled, (paste_x, paste_y), resampled)
    return canvas


def polish(image: Image.Image) -> Image.Image:
    arr = np.array(image)
    alpha = arr[:, :, 3]
    hard = alpha >= ALPHA_CUTOFF
    rgb = arr[:, :, :3]
    mx = rgb.max(axis=2)

    # Drop leftover dark fringe pixels that still touch transparency.
    transparent = ~hard
    neighbor = np.zeros_like(hard)
    neighbor[1:, :] |= transparent[:-1, :]
    neighbor[:-1, :] |= transparent[1:, :]
    neighbor[:, 1:] |= transparent[:, :-1]
    neighbor[:, :-1] |= transparent[:, 1:]
    hard &= ~(neighbor & (mx <= 10))

    cleaned = np.zeros_like(arr)
    cleaned[:, :, :3] = rgb
    cleaned[:, :, 3] = np.where(hard, 255, 0)
    # Quantize painted pixels so soft AI ramps collapse to flat pixel colors.
    # A wide palette keeps the red close button, flame, and coin from drifting.
    opaque = Image.fromarray(cleaned, "RGBA")
    rgb_image = opaque.convert("RGB")
    quantized = rgb_image.quantize(colors=PALETTE_COLORS, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    snapped = np.array(quantized.convert("RGB")).astype(np.int16)
    original = rgb.astype(np.int16)
    drift = np.abs(snapped - original).sum(axis=2)
    saturation = original.max(axis=2) - original.min(axis=2)
    keep_original = hard & (saturation >= 40) & (drift > 36)
    chosen = np.where(keep_original[:, :, None], original, snapped)
    cleaned[:, :, :3] = np.where(hard[:, :, None], chosen, 0).astype(np.uint8)
    cleaned[:, :, 3] = np.where(hard, 255, 0)

    # Remove only single stray pixels. Larger fragments can be wing tips or leaf edges.
    hard = cleaned[:, :, 3] > 0
    height, width = hard.shape
    drop = np.zeros_like(hard)
    for y in range(height):
        for x in range(width):
            if not hard[y, x]:
                continue
            neighbors = 0
            for ny, nx in ((y - 1, x), (y + 1, x), (y, x - 1), (y, x + 1)):
                if 0 <= ny < height and 0 <= nx < width and hard[ny, nx]:
                    neighbors += 1
            if neighbors == 0:
                drop[y, x] = True
    cleaned[drop] = (0, 0, 0, 0)
    hard = cleaned[:, :, 3] > 0

    # Fill single-pixel pinholes inside the silhouette, but never fill the exterior.
    hard = cleaned[:, :, 3] > 0
    for y in range(1, hard.shape[0] - 1):
        for x in range(1, hard.shape[1] - 1):
            if hard[y, x]:
                continue
            neighbors = (
                int(hard[y - 1, x])
                + int(hard[y + 1, x])
                + int(hard[y, x - 1])
                + int(hard[y, x + 1])
            )
            if neighbors == 4:
                cleaned[y, x, :3] = cleaned[y, x - 1, :3]
                cleaned[y, x, 3] = 255
                hard[y, x] = True
    return Image.fromarray(cleaned, "RGBA")


def shift_slots(dx: int, dy: int) -> Dict[str, List[int]]:
    shifted = {}
    for name, (x, y, w, h) in GRAY_SLOTS.items():
        shifted[name] = [x + dx, y + dy, w, h]
    return shifted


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


def draw_label(draw: ImageDraw.ImageDraw, text: str, box: List[int], fill, size: int, anchor: str = "mm") -> None:
    x, y, w, h = box
    draw.text((x + w / 2, y + h / 2), text, font=font(size), fill=fill, anchor=anchor)


def compose_preview(frame: Image.Image, slots: Dict[str, List[int]], path: str) -> None:
    scale = 2
    canvas = Image.new("RGBA", (frame.width * scale, frame.height * scale), (28, 32, 40, 255))
    art = frame.resize((frame.width * scale, frame.height * scale), Image.Resampling.NEAREST)
    canvas.alpha_composite(art)
    draw = ImageDraw.Draw(canvas)

    def box(name: str) -> List[int]:
        x, y, w, h = slots[name]
        return [x * scale, y * scale, w * scale, h * scale]

    head_box = box("portraitHead")
    head = sample_head(min(head_box[2], head_box[3]))
    canvas.alpha_composite(head, (head_box[0] + (head_box[2] - head.width) // 2, head_box[1] + (head_box[3] - head.height) // 2))

    fav = box("favorite")
    fav_head = sample_head(18)
    canvas.alpha_composite(fav_head, (fav[0] + fav[2] // 2 - fav_head.width // 2, fav[1] + 16))

    white = (245, 245, 245, 255)
    gold = (255, 214, 96, 255)
    aqua = (150, 220, 230, 255)
    muted = (210, 210, 210, 255)
    draw_label(draw, "STEVE'S PROFILE", box("header"), white, 11)
    draw_label(draw, "128", box("coinText"), gold, 10)
    draw_label(draw, "STREAK 4", box("flameText"), gold, 9)
    draw_label(draw, "REP +12", box("rep"), aqua, 10)
    draw_label(draw, "+10 REP (10c)", box("repButton"), white, 8)
    bio = box("bio")
    draw.text((bio[0] + 8, bio[1] + 8), "Builder of cozy bases.", font=font(9), fill=white)
    draw_label(draw, "Edit", box("bioEdit"), white, 8)
    draw_label(draw, "Favorite Person", [fav[0], fav[1] + 2, fav[2], 12], white, 8)
    draw_label(draw, "@alex", [fav[0], fav[1] + 36, fav[2], 12], muted, 8)
    draw_label(draw, "Edit", box("favoriteEdit"), white, 8)
    draw_label(draw, "Comments (+2)", box("commentsTab"), white, 8)
    draw_label(draw, "Frames", box("framesTab"), white, 8)
    listing = box("list")
    draw.text((listing[0] + 10, listing[1] + 8), "Alex: Nice profile!", font=font(9), fill=white)
    draw.text((listing[0] + 10, listing[1] + 28), "Sam: See you on the server.", font=font(9), fill=muted)
    draw.text((box("input")[0] + 8, box("input")[1] + 10), "Write a comment...", font=font(9), fill=muted)
    draw_label(draw, "Send (5c)", box("send"), white, 8)

    # Hover highlight sample on the close button and comments tab.
    for name in ("close", "commentsTab"):
        x, y, w, h = box(name)
        draw.rectangle((x, y, x + w - 1, y + h - 1), outline=(255, 244, 180, 255))

    os.makedirs(os.path.dirname(path), exist_ok=True)
    canvas.save(path)


def main() -> None:
    os.makedirs(OUT_DIR, exist_ok=True)
    keyed = {}
    natives = {}
    landmarks = {}
    for frame_id, source_name, _out_name, _preview in FRAMES:
        source = os.path.join(SOURCE_DIR, source_name)
        keyed[frame_id] = load_keyed(source)
        natives[frame_id] = native_preview(keyed[frame_id])
        landmarks[frame_id] = detect_landmarks(natives[frame_id])
        print(frame_id, "landmarks", landmarks[frame_id])

    reference = landmarks["default_gray"]
    transforms = {"default_gray": (1.0, 0.0, 0.0)}
    for frame_id, _source, _out, _preview in FRAMES:
        if frame_id == "default_gray":
            continue
        scale, ox, oy = fit_transform(landmarks[frame_id], reference)
        if abs(scale - 1.0) < 0.02:
            scale = 1.0
        ox, oy = refine_offset(natives[frame_id], natives["default_gray"], scale, ox, oy)
        transforms[frame_id] = (scale, ox, oy)
        print(frame_id, "transform", transforms[frame_id])

    # Measure decoration extents in gray-native space, then pad a shared canvas.
    min_x, min_y, max_x, max_y = 0, 0, natives["default_gray"].shape[1], natives["default_gray"].shape[0]
    placed_bounds = {}
    for frame_id, _source, _out, _preview in FRAMES:
        scale, ox, oy = transforms[frame_id]
        native = natives[frame_id]
        alpha = native[:, :, 3] > 0
        ys, xs = np.where(alpha)
        x0 = float(xs.min()) * scale + ox
        y0 = float(ys.min()) * scale + oy
        x1 = float(xs.max() + 1) * scale + ox
        y1 = float(ys.max() + 1) * scale + oy
        placed_bounds[frame_id] = (x0, y0, x1, y1)
        min_x = min(min_x, int(np.floor(x0)))
        min_y = min(min_y, int(np.floor(y0)))
        max_x = max(max_x, int(np.ceil(x1)))
        max_y = max(max_y, int(np.ceil(y1)))

    origin_x = CANVAS_PAD - min_x
    origin_y = CANVAS_PAD - min_y
    canvas_w = (max_x - min_x) + CANVAS_PAD * 2
    canvas_h = (max_y - min_y) + CANVAS_PAD * 2
    print("canvas", canvas_w, canvas_h, "origin", origin_x, origin_y)

    slots = shift_slots(origin_x, origin_y)
    outputs = {}
    for frame_id, _source, out_name, preview_name in FRAMES:
        scale, ox, oy = transforms[frame_id]
        placed = place_on_canvas(
            keyed[frame_id],
            scale,
            ox,
            oy,
            (canvas_w, canvas_h),
            (origin_x, origin_y),
        )
        polished = polish(placed)
        out_path = os.path.join(OUT_DIR, out_name)
        polished.save(out_path)
        outputs[frame_id] = polished
        preview_path = os.path.join(PREVIEW_DIR, preview_name)
        compose_preview(polished, slots, preview_path)
        print("wrote", out_path, polished.size, "preview", preview_path)

    payload = {
        "canvas": [canvas_w, canvas_h],
        "origin": [origin_x, origin_y],
        "transforms": {key: [transforms[key][0], transforms[key][1], transforms[key][2]] for key in transforms},
        "slots": slots,
    }
    with open(SLOT_PATH, "w", encoding="utf-8") as handle:
        json.dump(payload, handle, indent=2)
        handle.write("\n")
    print("slots", SLOT_PATH)

    # Alignment check: blend each cosmetic frame over the gray base.
    gray = outputs["default_gray"]
    for frame_id in ("mossy_forest", "honey_oak"):
        blend = Image.blend(gray, outputs[frame_id], 0.5)
        blend.resize((blend.width * 2, blend.height * 2), Image.Resampling.NEAREST).save(
            f"/tmp/gui_probe/align_{frame_id}.png"
        )


if __name__ == "__main__":
    main()
