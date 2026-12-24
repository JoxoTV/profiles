"""Small pixel-art toolkit: limited palettes, stamps, foliage, wood, stone.

Everything draws whole pixels with flat palette colors. No blur, no alpha ramps.
"""
import math

import numpy as np
from PIL import Image


def rgb(value):
    value = value.lstrip("#")
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))


def ramp(text):
    """'2a1b 3c..' style palettes: space separated hex colors, dark to light."""
    return [rgb(c) for c in text.split()]


class Canvas:
    def __init__(self, width, height):
        self.w, self.h = width, height
        self.rgb = np.zeros((height, width, 3), np.uint8)
        self.a = np.zeros((height, width), bool)
        self.locked = np.zeros((height, width), bool)

    def px(self, x, y, color):
        x, y = int(x), int(y)
        if 0 <= x < self.w and 0 <= y < self.h and not self.locked[y, x]:
            self.rgb[y, x] = color
            self.a[y, x] = True

    def rect(self, x, y, w, h, color):
        for yy in range(int(y), int(y + h)):
            for xx in range(int(x), int(x + w)):
                self.px(xx, yy, color)

    def lock(self, x, y, w, h):
        self.locked[int(y):int(y + h), int(x):int(x + w)] = True

    def unlock(self):
        self.locked[:] = False

    def stamp(self, art, colors, x, y, flip=False):
        """Draws ASCII art. '.' and ' ' are transparent; other chars index `colors`."""
        rows = art.strip("\n").split("\n")
        width = max(len(r) for r in rows)
        for dy, row in enumerate(rows):
            for dx, ch in enumerate(row):
                if ch in ". ":
                    continue
                self.px(x + (width - 1 - dx if flip else dx), y + dy, colors[ch])

    def outline(self, color):
        """One dark pixel around the whole silhouette, so it reads on any background."""
        a = self.a
        grown = a.copy()
        grown[1:] |= a[:-1]
        grown[:-1] |= a[1:]
        grown[:, 1:] |= a[:, :-1]
        grown[:, :-1] |= a[:, 1:]
        edge = grown & ~a
        self.rgb[edge] = color
        self.a |= edge

    def image(self):
        alpha = (self.a * 255).astype(np.uint8)
        data = np.dstack([self.rgb, alpha])
        data[~self.a] = 0
        return Image.fromarray(data, "RGBA")


def smooth_noise(rng, w, h, cell_x, cell_y):
    """Value noise in 0..1, used only to pick between flat palette colors."""
    gw, gh = w // cell_x + 3, h // cell_y + 3
    grid = rng.random((gh, gw))
    ys, xs = np.arange(h) / cell_y, np.arange(w) / cell_x
    y0, x0 = ys.astype(int), xs.astype(int)
    fy, fx = (ys - y0)[:, None], (xs - x0)[None, :]
    a, b = grid[y0][:, x0], grid[y0][:, x0 + 1]
    c, d = grid[y0 + 1][:, x0], grid[y0 + 1][:, x0 + 1]
    return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy


# --- materials ---------------------------------------------------------------

def dirt(c, rng, x, y, w, h, tones, pebbles):
    noise = smooth_noise(rng, w, h, 13, 9)
    for yy in range(h):
        for xx in range(w):
            n = noise[yy, xx]
            c.px(x + xx, y + yy, tones[0] if n < .36 else tones[2] if n > .68 else tones[1])
    for _ in range(w * h // 900):
        px, py = x + rng.integers(2, w - 6), y + rng.integers(2, h - 5)
        c.rect(px + 1, py, 3, 1, pebbles[2])
        c.rect(px, py + 1, 5, 1, pebbles[1])
        c.rect(px + 1, py + 2, 4, 1, pebbles[0])


def planks(c, rng, x, y, w, h, tones, plank=11):
    """tones: gap, dark grain, base, light grain."""
    for row in range(0, h, plank):
        rh = min(plank, h - row)
        c.rect(x, y + row, w, rh, tones[2])
        c.rect(x, y + row, w, 1, tones[3])
        if rh == plank:
            c.rect(x, y + row + plank - 1, w, 1, tones[0])
        for _ in range(w // 16):
            length = rng.integers(6, 26)
            gx, gy = rng.integers(0, max(1, w - length)), rng.integers(2, max(3, rh - 2))
            if gy < rh - 1:
                c.rect(x + gx, y + row + gy, length, 1, tones[1] if rng.random() < .7 else tones[3])
        joint = rng.integers(20, max(21, w - 20))
        if rh == plank and w > 60:
            c.rect(x + joint, y + row, 1, plank, tones[0])
            for side in (-3, 3):
                c.px(x + joint + side, y + row + 2, tones[0])
                c.px(x + joint + side, y + row + plank - 4, tones[0])


def bricks(c, rng, x, y, w, h, tones, bw=18, bh=9):
    """tones: mortar, shade, base, light, bright."""
    c.rect(x, y, w, h, tones[0])
    for r, yy in enumerate(range(0, h, bh)):
        for xx in range(-(bw // 2) * (r % 2), w, bw):
            x0, x1 = max(0, xx), min(w, xx + bw - 1)
            y1 = min(h, yy + bh - 1)
            if x1 - x0 < 2 or y1 - yy < 2:
                continue
            base = tones[2] if rng.random() < .75 else tones[1]
            c.rect(x + x0, y + yy, x1 - x0, y1 - yy, base)
            c.rect(x + x0, y + yy, x1 - x0 - 1, 1, tones[3])
            c.rect(x + x0, y + yy, 1, y1 - yy - 1, tones[3])
            c.rect(x + x0 + 1, y + y1 - 1, x1 - x0 - 1, 1, tones[1])
            for _ in range(2):
                sx, sy = rng.integers(x0, x1), rng.integers(yy, y1)
                c.rect(x + sx, y + sy, min(2, x1 - sx), 1, tones[1])
            if rng.random() < .16 and x1 - x0 > 9:
                cx, cy = x + x0 + rng.integers(3, x1 - x0 - 4), y + yy
                for _ in range(y1 - yy):
                    c.px(cx, cy, tones[0])
                    cy += 1
                    cx += rng.integers(-1, 2)


def beam_h(c, rng, x, y, w, h, tones):
    """Horizontal beam. tones: outline, dark, base, light, bright."""
    c.rect(x, y, w, h, tones[2])
    c.rect(x, y, w, 1, tones[4])
    c.rect(x, y + 1, w, 1, tones[3])
    c.rect(x, y + h - 2, w, 1, tones[1])
    c.rect(x, y + h - 1, w, 1, tones[0])
    for _ in range(w // 9):
        length = rng.integers(4, 18)
        c.rect(x + rng.integers(0, max(1, w - length)), y + rng.integers(2, h - 2), length, 1,
               tones[1] if rng.random() < .6 else tones[3])


def beam_v(c, rng, x, y, w, h, tones):
    c.rect(x, y, w, h, tones[2])
    c.rect(x, y, 1, h, tones[4])
    c.rect(x + 1, y, 1, h, tones[3])
    c.rect(x + w - 2, y, 1, h, tones[1])
    c.rect(x + w - 1, y, 1, h, tones[0])
    for _ in range(h // 9):
        length = rng.integers(4, 18)
        c.rect(x + rng.integers(2, w - 2), y + rng.integers(0, max(1, h - length)), 1, length,
               tones[1] if rng.random() < .6 else tones[3])


# --- interface parts ---------------------------------------------------------

def notched(x, y, w, h, cut=1):
    """Pixels of a rectangle whose corners are stepped off by `cut`."""
    for yy in range(h):
        edge = min(yy, h - 1 - yy)
        inset = max(0, cut - edge)
        yield y + yy, x + inset, w - inset * 2


def well(c, rng, slot, tones, plain=False):
    """Recessed box. tones: outline, shadow, fill, speck, rim."""
    x, y, w, h = slot
    for yy, xx, ww in notched(x - 1, y - 1, w + 2, h + 2, 2):
        c.rect(xx, yy, ww, 1, tones[4])
    for yy, xx, ww in notched(x, y, w, h, 2):
        c.rect(xx, yy, ww, 1, tones[0])
    for yy, xx, ww in notched(x + 1, y + 1, w - 2, h - 2, 1):
        c.rect(xx, yy, ww, 1, tones[2])
    c.rect(x + 2, y + 1, w - 4, 2, tones[1])
    c.rect(x + 1, y + 2, 1, h - 4, tones[1])
    if plain:
        return
    noise = smooth_noise(rng, w, h, 17, 6)
    for yy in range(4, h - 3):
        for xx in range(3, w - 3):
            if noise[yy, xx] > .8:
                c.px(x + xx, y + yy, tones[3])


def plate(c, rng, slot, tones, rivets=True, plain=False):
    """Raised plate. tones: outline, shade, dark, base, light."""
    x, y, w, h = slot
    for yy, xx, ww in notched(x, y, w, h, 2):
        c.rect(xx, yy, ww, 1, tones[0])
    for yy, xx, ww in notched(x + 1, y + 1, w - 2, h - 2, 1):
        c.rect(xx, yy, ww, 1, tones[3])
    c.rect(x + 2, y + 1, w - 4, 1, tones[4])
    c.rect(x + 1, y + 2, 1, h - 6, tones[4])
    c.rect(x + w - 2, y + 2, 1, h - 5, tones[2])
    c.rect(x + 1, y + h - 4, w - 2, 1, tones[2])
    c.rect(x + 1, y + h - 3, w - 2, 1, tones[1])
    c.rect(x + 2, y + h - 2, w - 4, 1, tones[1])
    if plain:
        return
    for _ in range(w * h // 260):
        length = rng.integers(3, 9)
        c.rect(x + rng.integers(3, max(4, w - length - 3)), y + rng.integers(3, max(4, h - 5)), length, 1, tones[2])
    if rivets and h > 18:
        for rx in (x + 3, x + w - 5):
            for ry in (y + 3, y + h - 7):
                c.rect(rx, ry, 2, 2, tones[1])
                c.px(rx, ry, tones[4])


# --- plants ------------------------------------------------------------------

LEAVES = ["##.\n###\n.##", ".##\n###\n##.", ".#.\n###\n.#.", "##\n##\n.#", "###\n.##", "#..\n##.\n.##", "..#\n.##\n##."]


def foliage(c, rng, blobs, tones, density=1.0, leaves=LEAVES):
    """Leaf mass from dark to light. blobs are (cx, cy, rx, ry)."""
    last = len(tones) - 1
    for layer, color in enumerate(tones):
        shrink = 1.0 - .13 * layer
        for cx, cy, rx, ry in blobs:
            count = int(rx * ry * density * (.42 if layer else .8) * (1 - .2 * layer)) + 1
            for _ in range(count):
                angle, radius = rng.random() * math.tau, math.sqrt(rng.random())
                lx = cx + math.cos(angle) * radius * rx * shrink - layer * .4
                ly = cy + math.sin(angle) * radius * ry * shrink - layer * 1.0
                leaf = leaves[rng.integers(len(leaves))]
                c.stamp(leaf, {"#": color}, round(lx) - 1, round(ly) - 1)
                if 0 < layer < last and rng.random() < .3:
                    c.px(round(lx), round(ly) - 1, tones[layer + 1])


def grass(c, rng, x0, x1, base, low, high, tones):
    """Separate tufts of short blades that fan out, dark ones behind light ones."""
    last = len(tones) - 1
    for depth in (0, 1):
        x = x0 + int(rng.integers(0, 4))
        while x < x1:
            blades, height = int(rng.integers(4, 7)), int(rng.integers(low, high + 1))
            order = sorted(range(blades), key=lambda i: -abs(i - (blades - 1) / 2))
            for i in order:
                spread = i - (blades - 1) / 2
                length = max(2, round(height * (1 - .14 * abs(spread))) - depth)
                for t in range(length):
                    k = t / length
                    tone = depth + (0 if k < .34 else 1 if k < .74 else 2)
                    c.px(round(x + spread * (.7 + k * k * .9)), base - t, tones[min(last, tone)])
            x += int(rng.integers(4, 8) if depth == 0 else rng.integers(7, 14))


def vine(c, rng, x, y, length, stem, tones, sway=2):
    phase = rng.random() * 6
    for i in range(length):
        vx = x + round(math.sin(i / 5 + phase) * sway * i / max(8, length))
        c.px(vx, y + i, stem)
        if i % 4 == 2:
            side = 1 if (i // 4) % 2 else -1
            tone = tones[min(len(tones) - 1, 1 + rng.integers(0, len(tones) - 1))]
            c.rect(vx + (1 if side > 0 else -2), y + i, 2, 1, tone)
            c.px(vx + side, y + i + 1, tones[0])
            c.px(vx + side * 2, y + i - 1, tone)


def branch(c, points, start, end, tones):
    """Tapering branch along a quadratic curve. tones: dark, base, light."""
    (x0, y0), (x1, y1), (x2, y2) = points
    steps = int(abs(x2 - x0) + abs(y2 - y0) + abs(x1 - x0) + abs(y1 - y0)) + 4
    for i in range(steps + 1):
        t = i / steps
        x = (1 - t) ** 2 * x0 + 2 * (1 - t) * t * x1 + t * t * x2
        y = (1 - t) ** 2 * y0 + 2 * (1 - t) * t * y1 + t * t * y2
        r = max(.5, (start + (end - start) * t) / 2)
        for dy in range(-math.ceil(r), math.ceil(r) + 1):
            for dx in range(-math.ceil(r), math.ceil(r) + 1):
                if dx * dx + dy * dy <= r * r + .2:
                    shade = tones[0] if dx + dy > r * .55 else tones[2] if dx + dy < -r * .75 else tones[1]
                    px, py = round(x + dx), round(y + dy)
                    c.px(px, py, shade)


def scatter(c, rng, count, box, arts, colors, avoid=None):
    x, y, w, h = box
    for _ in range(count):
        art = arts[rng.integers(len(arts))]
        px, py = x + rng.integers(0, max(1, w)), y + rng.integers(0, max(1, h))
        if avoid is None or not avoid(px, py):
            c.stamp(art, colors, px, py)
