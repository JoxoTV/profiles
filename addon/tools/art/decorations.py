"""Animated decorations around the player head.

Every decoration is one sheet with FRAMES pictures side by side, drawn over the head. The head covers
HEAD in each picture. DecorationCatalog.java uses the same numbers.
"""
import math

import numpy as np

from pixelkit import Canvas, ramp, rgb

SIZE, FRAMES = 76, 16
HEAD = (14, 14, 48, 48)
MID = SIZE / 2
TAU = math.tau


def sway(f, amount, phase=0.0, turns=1):
    return math.sin(f / FRAMES * TAU * turns + phase) * amount


def over(target, layer):
    target.rgb[layer.a] = layer.rgb[layer.a]
    target.a |= layer.a


def outlined(target, color, draw):
    """Draws one object with its own dark outline, so neighbours stay apart."""
    layer = Canvas(SIZE, SIZE)
    draw(layer)
    layer.outline(rgb(color))
    over(target, layer)


def leaf(c, x, y, angle, length, width, tones, kind="broad"):
    """Leaf from its stem at (x, y). tones: dark, base, light, vein."""
    dark, base, light, vein = tones
    cos, sin = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    reach = int(length + width) + 2
    for py in range(int(y) - reach, int(y) + reach + 1):
        for px in range(int(x) - reach, int(x) + reach + 1):
            dx, dy = px - x, py - y
            u, v = dx * cos + dy * sin, dy * cos - dx * sin
            t = u / length
            if not 0 <= t <= 1:
                continue
            if kind == "oak":
                half = width * math.sin(math.pi * t ** .75) * (.78 + .3 * math.cos(t * 4 * TAU + 2.6)) + .3
            elif kind == "slim":
                half = width * math.sin(math.pi * t)
            else:
                half = width * math.sin(math.pi * t ** .58)
            if abs(v) > half:
                continue
            side = (u - abs(v) * 1.1) % 5 < 1 and abs(v) > .8 and kind != "slim"
            if abs(v) < .55 and t < .92:
                color = vein
            elif half - abs(v) < 1.05 and v < 0:
                color = light
            elif side:
                color = dark if v > 0 else vein
            else:
                color = light if v < -half * .45 else base if v < half * .4 else dark
            c.px(px, py, color)


def maple(c, x, y, angle, size, tones):
    dark, base, light, vein = tones
    points = ((0, 1.0), (30, .74), (-30, .74), (64, .95), (-64, .95), (92, .68), (-92, .68), (128, .74), (-128, .74))
    for py in range(int(y - size) - 1, int(y + size) + 2):
        for px in range(int(x - size) - 1, int(x + size) + 2):
            dx, dy = px - x, py - y
            r, a = math.hypot(dx, dy), math.degrees(math.atan2(dy, dx)) - angle
            best = 0.0
            for at, far in points:
                d = abs((a - at + 180) % 360 - 180)
                best = max(best, size * far * max(.5, 1 - d / 40))
            if r > best:
                continue
            on_vein = any(abs((a - at + 180) % 360 - 180) * r < 32 and r < size * far * .8 for at, far in points[::3] + points[4:5])
            c.px(px, py, vein if on_vein and r > 1 else light if dy < -r * .35 else dark if dy > r * .5 else base)


def sparkle(c, x, y, glow, white, soft):
    """glow 0 is off, 1 a dot, 2 a small cross, 3 a large cross."""
    if glow >= 1:
        c.px(x, y, white)
    if glow >= 2:
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            c.px(x + dx, y + dy, white if glow >= 3 else soft)
    if glow >= 3:
        for dx, dy in ((2, 0), (-2, 0), (0, 2), (0, -2)):
            c.px(x + dx, y + dy, soft)


def twinkle(f, phase):
    """0 1 2 3 2 1 0 0 .. once per loop."""
    return (1, 2, 3, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)[(f + phase) % FRAMES]


# --- the five decorations ---

def jungle_leaf(c, x, y, angle, length, width, bend, tones):
    """Big glossy leaf with a glowing rim. bend curves the midrib. tones: deep, dark, base, light, shine, rim, vein."""
    deep, dark, base, light, shine, rim, vein = tones
    cos, sin = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    reach = int(length + width) + 3

    def inside(px, py):
        dx, dy = px - x, py - y
        u, v = dx * cos + dy * sin, dy * cos - dx * sin
        t = u / length
        if not -.02 <= t <= 1:
            return None
        t = max(0.0, t)
        v -= bend * math.sin(math.pi * t)
        # Round shoulders at the stem, a short soft tip at the end.
        half = width * min(1.0, (t / .22) ** .5 if t < .22 else 1.0) * (1 - max(0.0, (t - .42) / .58) ** 2.1)
        return (u, v, t, half) if abs(v) <= half else None

    cells = {(px, py): inside(px, py) for py in range(int(y) - reach, int(y) + reach + 1)
             for px in range(int(x) - reach, int(x) + reach + 1)}
    for (px, py), hit in cells.items():
        if hit is None:
            continue
        u, v, t, half = hit
        k = v / max(1.0, half)
        edge = any(cells.get((px + dx, py + dy)) is None for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        rib = (u - abs(v) * .75) % 6.5
        if edge:
            color = rim if v < 0 or t > .8 else light
        elif abs(v) < .6 and t < .93:
            color = vein
        elif rib < .9 and abs(k) < .82 and .12 < t < .85:
            color = light if v < 0 else base
        elif v < 0:
            color = shine if -.72 < k < -.38 and .25 < t < .62 else light if k < -.3 else base
        else:
            color = base if k < .3 else dark if k < .72 else deep
        c.px(px, py, color)


def leaves(f):
    c = Canvas(SIZE, SIZE)
    front = ramp("0c3a2c 125038 1c7448 35a05a 8ce09c d8f27c 9cdc84")
    back = ramp("08281f 0c3a2c 125038 1f7c4c 4cb878 a4cc5c 6cb870")
    edge = "061c14"
    a, b, d = sway(f, 2.4), sway(f, 2.4, 1.5), sway(f, 3, 3.0)
    outlined(c, edge, lambda l: jungle_leaf(l, 13, 5, 96 + a, 29, 8.5, 2.5, back))
    outlined(c, edge, lambda l: jungle_leaf(l, 6, 14, -9 + b, 35, 8.6, -2.5, front))
    outlined(c, edge, lambda l: jungle_leaf(l, 60, 4, 38 + d, 15, 4, 1, back))
    outlined(c, edge, lambda l: jungle_leaf(l, 56, 11, 62 + a, 27, 6.6, -2, front))
    outlined(c, edge, lambda l: jungle_leaf(l, 4, 46, 22 + d, 19, 4.4, -1.4, back))
    outlined(c, edge, lambda l: jungle_leaf(l, 5, 59, -4 + b, 22, 6.4, 1.6, front))
    outlined(c, edge, lambda l: jungle_leaf(l, 8, 62, 52 + a, 15, 4.6, 1, back))
    # A band of light travels from leaf to leaf, golden dust floats around them.
    for x, y, phase in ((20, 9, 0), (33, 10, 13), (64, 22, 8), (18, 58, 4), (9, 28, 10)):
        sparkle(c, x, y, min(2, twinkle(f, phase)), rgb("fffff0"), rgb("d8f27c"))
    for i, (x, y) in enumerate(((44, 8), (70, 44), (30, 70), (47, 3), (24, 50))):
        up = (f + i * 3) % FRAMES
        if up < 11:
            c.px(x + sway(f, 1.6, i), y - up * .5, rgb("f4f0a0" if up % 4 < 2 else "b8d860"))
    return c


def cloud(c, blobs, tones, glow=None):
    """Fluffy cloud from circles (x, y, r), lit from the upper left. tones run from the shadow to white."""
    inside = np.zeros((SIZE, SIZE), bool)
    ys, xs = np.mgrid[0:SIZE, 0:SIZE]
    for x, y, r in blobs:
        inside |= (xs - x) ** 2 + (ys - y) ** 2 <= r * r + .5
    last = len(tones) - 1
    for py, px in zip(*np.nonzero(inside)):
        depth = 0
        while depth < 14:
            qx, qy = round(px - depth * .45), round(py - depth)
            if not (0 <= qx < SIZE and 0 <= qy < SIZE and inside[qy, qx]):
                break
            depth += 1
        tone = last - (0 if depth <= 1 else 1 if depth <= 3 else 2 if depth <= 6 else 3 if depth <= 10 else 4)
        if depth > 2:
            for x, y, r in blobs:                   # soft edges between the puffs
                far, up = math.hypot(px - x, py - y), (py - y) + (px - x) * .45
                if up < -r * .45 and r > 2.5:
                    tone += 1 if r - 1.3 <= far <= r else -1 if r < far <= r + 1.2 else 0
        if glow and math.hypot(px - glow[0], py - glow[1]) < glow[2]:
            tone += 1
        c.px(px, py, tones[max(0, min(last, tone))])


def clouds(f):
    c = Canvas(SIZE, SIZE)
    puff = ramp("3c4c9c 5c74cc 86a0ec b0ccfc dcecff ffffff")
    white, soft = rgb("ffffff"), rgb("8cd4ff")
    for x, y, phase in ((38, 6, 0), (70, 37, 5), (7, 36, 9), (52, 68, 12), (29, 4, 7), (74, 56, 2), (59, 70, 10), (73, 8, 14), (3, 6, 4)):
        sparkle(c, x, y, max(1, twinkle(f, phase)), white, soft)
    d1, d2 = sway(f, 1.5), sway(f, 1.5, 2.2)
    edge = "0c0e1c"
    outlined(c, edge, lambda l: cloud(l, [(6 + d2, 22, 3.6), (9 + d2, 17, 4.6), (15 + d2, 12, 5), (21 + d2, 9, 3.8), (26 + d2, 7, 2.2), (13 + d2, 19, 3.4)], puff))
    outlined(c, edge, lambda l: cloud(l, [(44 + d1, 7, 2), (49 + d1, 6, 3.2), (55 + d1, 6, 4.8), (62 + d1, 9, 5.4), (67 + d1, 15, 5), (68 + d1, 22, 4), (63 + d1, 25, 2.6), (72 + d1, 25, 2.4)], puff))
    outlined(c, edge, lambda l: cloud(l, [(62 + d2, 52, 1.8), (66 + d2, 50, 3), (71 + d2, 51, 2.4), (74 + d2, 53, 1.4)], puff))
    outlined(c, edge, lambda l: cloud(l, [(48 - d2, 71, 1.6), (52 - d2, 70, 2.5), (57 - d2, 71, 1.8)], puff))
    outlined(c, edge, lambda l: cloud(l, [(5 + d1 * .5, 49, 3.6), (4 + d1 * .5, 56, 4), (10 + d1 * .5, 53, 5), (9 + d1 * .5, 61, 6), (17 + d1 * .5, 60, 5)], puff, (21, 53, 12)))

    def crescent(l):
        for py in range(42, 66):
            for px in range(10, 36):
                if math.hypot(px - 21, py - 53) <= 9 and math.hypot(px - 25.6, py - 49.4) > 8:
                    l.px(px, py, rgb("ffffff" if math.hypot(px - 25.6, py - 49.4) < 9.6 else "fff6c4"))
    outlined(c, edge, crescent)
    outlined(c, edge, lambda l: cloud(l, [(6 + d1, 66, 4.4), (12 + d1, 66, 5.2), (19 + d1, 68, 4.6), (25 + d1, 67, 3.8), (31 + d1, 69, 3.6), (37 + d1, 71, 2.6), (42 + d1, 72, 1.8), (12 + d1, 71, 4.4), (22 + d1, 71, 4)], puff, (21, 60, 9)))
    if f < 9:                                       # shooting star over the upper right corner
        hx, hy = 65 - f * 4.2, 34 - f * 3.2 + f * f * .2
        for i in range(12):
            c.px(hx + i * 1.2, hy + i * .85, ramp("ffffff e8fbff b4f0ff 74ccf0 4090c8 2c5c98")[min(5, i // 2)])
        sparkle(c, round(hx), round(hy), 2, white, soft)
    return c


def terrarium(f):
    c = Canvas(SIZE, SIZE)
    glass = ramp("54708a 8cb0c8 c4e0ee ffffff")

    def half(y):
        """Half width of the jar at a height."""
        if y < 5 or y > 74:
            return 0
        if y < 24:
            return 17 + 18.5 * math.sqrt(max(0, 1 - ((24 - y) / 19) ** 2))
        if y < 56:
            return 35.5
        return 25 + 10.5 * math.sqrt(max(0, 1 - ((y - 56) / 18) ** 2))

    ground = Canvas(SIZE, SIZE)
    for y in range(62, 74):
        w = half(y) - 2
        level = 63 + (1 if (y == 63) else 0)
        for x in range(int(MID - w), int(MID + w)):
            wave = 62 + round(.6 + sway(f, .7, x * .45))
            if y >= wave:
                tone = "d8f6f4" if y == wave else "5cb4b8" if y < 67 else "3c8c98"
                ground.px(x, y, rgb(tone))
    stones = ramp("4c5a60 78888c a8b8b8 d4e0dc")
    for x, y, r in ((13, 71, 3), (20, 72, 3.4), (28, 72, 2.6), (35, 73, 3), (42, 72, 2.6), (49, 73, 3), (56, 72, 3.2), (63, 70, 3), (24, 74, 3), (45, 75, 3)):
        for py in range(int(y - r), int(y + r) + 1):
            for px in range(int(x - r), int(x + r) + 1):
                if math.hypot(px - x, (py - y) * 1.3) <= r and abs(px - MID) < half(min(74, py)) - 1 and py < 74:
                    ground.px(px, py, stones[0 if py > y + r * .4 else 3 if py < y - r * .45 else 2 if px < x else 1])
    over(c, ground)

    green, edge = ramp("1c5c34 34904a 74c860 c4f08c"), "12331f"
    s = sway(f, 1.5)
    for x, y, angle, length in ((6, 64, -84, 13), (10, 66, -70, 11), (14, 67, -58, 9), (18, 68, -76, 8), (3, 60, -88, 12)):
        outlined(c, edge, lambda l, x=x, y=y, angle=angle, length=length: leaf(l, x, y, angle + s, length, 1.7, green, "slim"))
    stem = ramp("1c5c34 34904a")
    for i in range(30):                             # climbing plant on the right
        c.px(68 + round(math.sin(i / 6) * 1.6 + s * i / 40), 66 - i, stem[i % 2])
    for x, y, angle in ((67, 58, 200), (69, 52, -30), (66, 47, 205), (69, 41, -50), (67, 37, 215), (64, 64, 210), (62, 66, 250)):
        outlined(c, edge, lambda l, x=x, y=y, angle=angle: leaf(l, x + s * .3, y, angle + s * 2, 8, 2.8, green))
    for x, y, tones in ((7, 46, "8c3a78 c868b0 f4a8dc fff0a0"), (12, 50, "8c3a78 d078b8 fcc0e8 fff0a0"), (5, 53, "8c3a78 c868b0 f4a8dc fff0a0"),
                        (13, 57, "901c2c d8384c ff7c80 ffe07a"), (8, 60, "901c2c d8384c ff7c80 ffe07a")):
        dark, base, light, heart = ramp(tones)

        def flower(l, x=round(x + s * .4), y=y):
            for dx, dy, color in ((0, -2, light), (-1, -2, light), (1, -2, base), (-2, -1, light), (-2, 0, light), (2, -1, base), (2, 0, dark), (-1, 2, base),
                                  (0, 2, dark), (1, 2, dark), (-2, 1, base), (2, 1, dark), (-1, -1, light), (1, -1, base), (-1, 1, base), (1, 1, base),
                                  (0, -1, light), (-1, 0, light), (1, 0, base), (0, 1, base), (0, 0, heart)):
                l.px(x + dx, y + dy, color)
        outlined(c, "3c1430", flower)
    for y in range(SIZE):                           # nothing grows through the glass
        for x in range(SIZE):
            if abs(x - MID + .5) > half(y) - 1:
                c.a[y, x] = False

    rim = Canvas(SIZE, SIZE)
    for y in range(5, 75):
        w, nxt = half(y), half(y - 1) if y < 40 else half(y + 1)
        reach = max(2, abs(w - nxt) + 1.5)
        for x in range(SIZE):
            off = abs(x - MID + .5)
            if w - reach < off <= w:
                left = x < MID
                rim.px(x, y, glass[2 if left and off > w - 1.1 else 1 if left or off <= w - 1.1 else 0])
    rim.rect(31, 1, 14, 5, glass[1]), rim.rect(32, 0, 12, 1, glass[2]), rim.rect(31, 5, 14, 1, glass[0]), rim.rect(33, 2, 3, 2, glass[3])
    rim.rect(20, 73, 36, 2, glass[1]), rim.rect(20, 73, 36, 1, glass[2])
    for y in range(17, 36):                         # fixed reflections
        rim.px(MID - half(y) + 3, y, glass[3])
    for y in range(60, 66):
        rim.px(MID + half(y) - 3, y, glass[2])
    shine = f * 5 - 8                               # a light moves down over the glass
    for y in range(max(6, shine), min(74, shine + 7)):
        rim.px(MID - half(y), y, glass[3]), rim.px(MID + half(y) - 1, y, glass[3])
    rim.outline(rgb("26364a"))
    over(c, rim)
    for i, (x, y) in enumerate(((22, 56), (55, 50), (31, 60), (48, 59), (60, 32), (17, 38))):      # fireflies
        fx, fy = x + sway(f, 2.4, i * 1.7), y + sway(f, 1.8, i * 2.3 + 1)
        if (f + i * 5) % FRAMES < 11:
            c.px(round(fx), round(fy), rgb("fffbb0"))
            if (f + i * 5) % FRAMES in (3, 4, 5, 6, 7):
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    c.px(round(fx) + dx, round(fy) + dy, rgb("d8c83c"))
    return c


def water(f):
    c = Canvas(SIZE, SIZE)
    deep, dark, base, light, foam = ramp("0c4a6c 1280a0 20b6cc 78ecec f2ffff")
    turn = f / FRAMES * TAU
    ring = Canvas(SIZE, SIZE)
    for py in range(SIZE):
        for px in range(SIZE):
            dx, dy = px - MID + .5, py - MID + .5
            r, a = math.hypot(dx, dy), math.degrees(math.atan2(dy, dx)) % 360     # 0 right, 90 bottom, 180 left
            if not (a < 172 or a > 314):
                continue
            pos = (a + 46) % 360 / 218                                            # 0 upper right, 1 left end
            body = 1.1 + 4.6 * math.sin(math.pi * min(1, pos ** 1.25)) ** 1.1
            wave = math.sin(math.radians(a) * 7 - turn * 2) * .9 + math.sin(math.radians(a) * 4 + turn) * .7
            inner, outer = 36.6 - body - max(0, wave) * min(1, pos * 2), 37 + min(0, wave) * .4
            if inner <= r <= outer:
                k = (r - inner) / max(1, outer - inner)
                crest = math.sin(math.radians(a) * 5 - turn * 2) > .72 and body > 2.4
                ring.px(px, py, foam if crest and k < .42 else light if k < .25 else base if k < .6 else dark if k < .86 else deep)
    ring.outline(rgb("06304a"))
    over(c, ring)
    for x, y, r, phase in ((4, 37, 2.2, 0), (5, 25, 3, 1.5), (9, 15, 1.6, 3), (57, 7, 1.7, .8), (50, 4, 1.2, 2.4), (44, 2, .8, 4)):

        def drop(l, x=x + sway(f, .9, phase), y=y + sway(f, 1.5, phase + 1), r=r):
            for py in range(int(y - r) - 2, int(y + r) + 3):
                for px in range(int(x - r) - 1, int(x + r) + 2):
                    if math.hypot(px - x, (py - y) * .8) <= r:
                        l.px(px, py, foam if px <= x - r * .2 and py <= y - r * .2 else base if py < y + r * .6 else dark)
        outlined(c, "06304a", drop)
    for i, (x, y) in enumerate(((20, 62), (54, 63), (38, 68), (66, 50))):                         # drops that jump out of the ring
        step = (f + i * 4) % FRAMES
        if step < 8:
            jump = step * (7 - step) * .75
            c.px(x + (step - 4) * (.5 if i % 2 else -.5), y - jump, foam)
            c.px(x + (step - 4) * (.5 if i % 2 else -.5), y - jump + 1, light)
    return c


def acorn(c, x, y, angle, size=1.0):
    nut, cap = ramp("7a3a14 b4602a e09a50 ffd8a0"), ramp("3e2010 5e3418 86502a")
    cos, sin = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    for py in range(int(y) - 9, int(y) + 10):
        for px in range(int(x) - 9, int(x) + 10):
            dx, dy = (px - x) / size, (py - y) / size
            u, v = dx * cos + dy * sin, dy * cos - dx * sin
            if -4.4 <= u < -.6 and abs(v) <= 4.2 - max(0, -2.4 - u) * .9:
                c.px(px, py, cap[(px + py) % 2 + (1 if v < 0 else 0)])
            elif -.6 <= u <= 5.6 and abs(v) <= 3.5 * math.sqrt(max(0, 1 - (max(0, u) / 5.8) ** 2)):
                c.px(px, py, nut[3 if -2.2 < v < -1 and .5 < u < 3 else 2 if v < -.4 else 1 if v < 2 else 0])
            elif -6.6 <= u < -4.4 and abs(v) <= .8:
                c.px(px, py, cap[0])


def autumn(f):
    c = Canvas(SIZE, SIZE)
    gold, rust, red = ramp("9c4a14 d47a24 f8b048 ffe08c"), ramp("7a3410 b85a1c e88c38 ffc468"), ramp("5e1a10 98321a cc5a28 f49a4c")
    edge = "2c1208"
    a, b = sway(f, 4), sway(f, 4, 1.8)
    outlined(c, edge, lambda l: leaf(l, 13, 55, -110 + a, 23, 6.2, gold, "oak"))
    outlined(c, edge, lambda l: leaf(l, 24, 66, 18 + b, 24, 6, gold, "oak"))
    outlined(c, edge, lambda l: maple(l, 14, 62, 118 + a, 13, red))
    outlined(c, edge, lambda l: leaf(l, 60, 12, 190 + b, 20, 5.6, gold, "oak"))
    outlined(c, edge, lambda l: leaf(l, 66, 13, 78 + a, 25, 5.8, rust, "oak"))
    outlined(c, edge, lambda l: acorn(l, 57, 17, 118 + b * .6))
    outlined(c, edge, lambda l: acorn(l, 66, 19, 74 + a * .6))
    for x, y in ((14, 50), (26, 64), (23, 59)):
        outlined(c, edge, lambda l, x=x, y=y: [l.px(x + dx, y + dy, rgb("ffe04c" if dx + dy < 1 else "d89c1c")) for dx in (0, 1, 2) for dy in (0, 1)])
    for x, start, phase, tones in ((7, 0, 0, rust), (70, 7, 2, gold)):      # two leaves fall past the head
        step = (f + start) % FRAMES
        y = 2 + step * 2.9 if x < 38 else 38 + step * 2.3
        outlined(c, edge, lambda l: leaf(l, x + sway(f, 3, phase, 2) - 3, y, 35 + sway(f, 55, phase, 2), 8, 2.3, tones, "slim"))
    for x, y, phase in ((30, 72, 0), (72, 30, 6), (4, 44, 11)):
        sparkle(c, x, y, min(2, twinkle(f, phase)), rgb("fff4c0"), rgb("ffc468"))
    return c


ALL = {"leaves": leaves, "autumn": autumn, "water": water, "clouds": clouds, "terrarium": terrarium}


def write_all(out):
    from PIL import Image
    for name, draw in ALL.items():
        sheet = Image.new("RGBA", (SIZE * FRAMES, SIZE))
        for f in range(FRAMES):
            sheet.paste(draw(f).image(), (f * SIZE, 0))
        sheet.save(out / f"deco_{name}.png", optimize=True)
