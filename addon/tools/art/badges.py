"""Rank badges and small icons.

A badge is a framed block tile next to a two-tone name plate with thin white letters,
both with a soft shadow below, like the rank tags on Minecraft servers.
"""
import numpy as np
from PIL import Image

from pixelkit import Canvas, ramp, rgb

BADGE_W, BADGE_H = 60, 13
OUTLINE = rgb("14081a")
SHADOW_ALPHA = 110

# 5x7 letters with one pixel strokes.
FONT = {
    "B": "####.|#...#|####.|#...#|#...#|#...#|####.", "D": "####.|#...#|#...#|#...#|#...#|#...#|####.",
    "E": "#####|#....|###..|#....|#....|#....|#####", "F": "#####|#....|###..|#....|#....|#....|#....",
    "G": ".####|#....|#.###|#...#|#...#|#...#|.###.", "I": "###|.#.|.#.|.#.|.#.|.#.|###",
    "L": "#....|#....|#....|#....|#....|#....|#####", "M": "#...#|##.##|#.#.#|#...#|#...#|#...#|#...#",
    "N": "#...#|##..#|#.#.#|#..##|#...#|#...#|#...#", "O": ".###.|#...#|#...#|#...#|#...#|#...#|.###.",
    "P": "####.|#...#|####.|#....|#....|#....|#....", "R": "####.|#...#|####.|#...#|#...#|#...#|#...#",
    "U": "#...#|#...#|#...#|#...#|#...#|#...#|.###.", "V": "#...#|#...#|#...#|#...#|.#.#.|.#.#.|..#..",
    "+": ".....|..#..|..#..|#####|..#..|..#..|.....",
}

# 9x9 block textures. The right side is in shade, the top edge catches the light.
GRASS = """
gyyyyggGG
ggggggGGG
ggggggGGG
gdgddgGGG
drddrdRDD
rrrrrrRDD
rorrrrRRD
ooorooorR
oppppoorr
"""
PORTAL = """
.ttttccc.
tkkkkkkct
tkkcckkkt
tkkctkkkt
tkkctkkkt
tkkctkkkt
tkkttkkkt
ckkkkkkkt
.ccctttt.
"""
CROWN = """
rrrrrrrrs
rrrryrrrs
ryrryrrys
rywryryys
rywwyyyos
rywyyyyos
ryBybyBos
ryyyyooos
sssssssss
"""
SHIELD = """
kwwwwbbbk
kwwwwbbbk
kwwwwbbbk
kwwwwbbbk
kbbbbwwwk
kbbbbwwwk
kkbbbwwkk
kkkbbwkkk
kkkkbkkkk
"""
BLOCK = """
hhhhhhhhl
hllllllmd
hlddddlmd
hldhhllmd
hldhlllmd
hldlllmmd
hlllmmmmd
lmmmmmmmd
ldddddddd
"""

# name: text, plate top and bottom half, sparkles (color, x, y), tile, tile colors
RANKS = {
    "founder": ("FOUNDER", "c9343a 95202f", ("ffcf4a", [(5, 6), (20, 8), (33, 0)]), CROWN,
                dict(zip("rsywoBb", ramp("7e1a2c 5a1024 ffc83a fff3a8 d0821c ff6a5a 6ad8ff")))),
    "mod": ("MOD", "3d74d6 2a4da4", ("9cc8ff", [(6, 7), (12, 0)]), SHIELD,
            dict(zip("kwb", ramp("16264e eef4ff 4a8af0")))),
    "legend": ("LEGEND", "04323a 0f1a22", ("12a0a4", [(4, 1), (11, 3), (23, 3), (27, 8), (34, 3), (36, 8)]), PORTAL,
               dict(zip(".tckT", ramp("0f1a22 0c7c88 2ae0ee 08242c 0a4a58")))),
    "vipplus": ("VIP+", "eda52c c4701c", ("fff0a0", [(6, 7), (18, 1)]), BLOCK,
                dict(zip("hlmd", ramp("fff6b0 ffd84a f0a82c b8701a")))),
    "vip": ("VIP", "38ac58 1f7a46", ("a4f4a8", [(6, 7), (13, 0)]), BLOCK,
            dict(zip("hlmd", ramp("c4ffd0 4ee07c 26b45c 127a40")))),
    "member": ("MEMBER", "bc6e51 a54f43", ("", []), GRASS,
               dict(zip("gyGdrRDop", ramp("9cdc2c f0e450 56a82c a54f43 a54f43 8c3a38 8c3436 bc6e51 dc8462")))),
}


def draw_badge(name):
    text, halves, (sparkle, spots), motif, colors = RANKS[name]
    top, bottom = ramp(halves)
    glyphs = [FONT[ch].split("|") for ch in text]
    plate_w = sum(len(g[0]) + 1 for g in glyphs) - 1 + 4
    height = BADGE_H - 2
    c = Canvas(BADGE_W, BADGE_H)
    x = (BADGE_W - (11 + 1 + plate_w)) // 2
    px = x + 12

    c.rect(x, 0, 11, height, OUTLINE)
    if "." in motif:
        c.rect(x + 1, 1, 9, 9, colors["."])
    c.stamp(motif, colors, x + 1, 1)

    c.rect(px, 0, plate_w, height, OUTLINE)
    c.rect(px + 1, 1, plate_w - 2, 4, top)
    c.rect(px + 1, 5, plate_w - 2, 5, bottom)
    for sx, sy in spots:
        c.px(px + 1 + sx, 1 + sy, rgb(sparkle))
    gx = px + 2
    for glyph in glyphs:
        for gy, row in enumerate(glyph):
            for dx, ch in enumerate(row):
                if ch == "#":
                    c.px(gx + dx, 2 + gy, rgb("ffffff"))
        gx += len(glyph[0]) + 1

    image = np.array(c.image())
    for left, width in ((x, 11), (px, plate_w)):
        image[height:, left:left + width] = (*rgb("000000"), SHADOW_ALPHA)
    return Image.fromarray(image, "RGBA")


ICONS = {
    "icon_streak": ("""
......k.......
.....krk......
.....krrk.....
....krrrkk....
...krrorrkk...
..krrooorrrk..
.krrooyoorrk..
.kroooyyoorrk.
krroyyyyyoork.
kroyyYYyyyork.
kroyYYYYYyork.
krooyYWWYyork.
.krooYWWYork..
..krrooooRk...
...kkkkkkk....
""", dict(zip("krRoyYW", ramp("3c0c08 d03c18 a82810 f47820 ffa830 ffdc60 fffce0")))),
    "icon_lock": ("""
..kkkk..
.ksssSk.
.kSkksk.
kkkkkkkk
kyYYYYyk
kyYkkYyk
kyyokyyk
kddddddk
kkkkkkkk
""", dict(zip("ksSyYod", ramp("2a1408 9aa0ac dce0e8 d88820 ffc848 a85c10 a86014")))),
}


COIN = """
..kkkkkkkk..
.kWWYYYYYyk.
kWYyooooyYyk
kYyWWYYYYyyk
kddyyyyyyddk
.kkkkkkkkkk.
"""


def draw_coin_stack():
    """Four loosely stacked coins."""
    c = Canvas(16, 16)
    colors = dict(zip("kWYyod", ramp("4a2408 fff8c0 ffd848 f0a828 b86c14 b86c14")))
    for i, x in enumerate((2, 0, 3, 1)):
        c.stamp(COIN, colors, x, 10 - i * 3)
    return c.image()


# Star rows as (left, right) spans on a 17 pixel canvas, mirrored around x=8.
STAR_ROWS = {1: [(8, 8)], 2: [(8, 8)], 3: [(7, 9)], 4: [(7, 9)], 5: [(6, 10)], 6: [(1, 15)], 7: [(2, 14)], 8: [(3, 13)],
             9: [(4, 12)], 10: [(4, 12)], 11: [(3, 13)], 12: [(3, 13)], 13: [(3, 7), (9, 13)], 14: [(2, 5), (11, 14)],
             15: [(2, 3), (13, 14)]}


def draw_star():
    """Even five-pointed star with a light left side and a warm lower edge."""
    c = Canvas(17, 17)
    white, light, base, dark = ramp("fffbd0 ffe468 ffc830 e08c18")
    for y, spans in STAR_ROWS.items():
        for left, right in spans:
            for x in range(left, right + 1):
                c.px(x, y, light if x < 8 and y < 13 else base)
    for y, spans in STAR_ROWS.items():
        for x in range(17):
            if c.a[y, x] and not c.a[y + 1, x] or c.a[y, x] and x > 8 and not c.a[y, x + 1] and y > 6:
                c.px(x, y, dark)
    for x, y in ((8, 2), (7, 4), (7, 5), (3, 6), (4, 6), (5, 6), (6, 6), (6, 7)):
        c.px(x, y, white)
    c.outline(rgb("4a2408"))
    return c.image()


def draw_pencil():
    """Chunky pencil: lead, sharpened wood, painted body with three facets, ferrule, eraser."""
    c = Canvas(13, 13)
    lead, wood, metal = rgb("2c2430"), ramp("fff0cc f0cc94 c8965c"), ramp("ffffff c4ccd8 8890a0")
    body, eraser = ramp("ffe87c ffc030 dc8418"), ramp("ffb4c0 f07890 b84460")
    for y in range(1, 12):
        for x in range(1, 12):
            along, across = x + 11 - y - 1, x + y - 12
            half = min(2, along // 2)
            if abs(across) > half or along > 17:
                continue
            tones = [lead] * 3 if along < 3 else wood if along < 6 else body if along < 13 else metal if along < 15 else eraser
            c.px(x, y, tones[0 if across < 0 else 1 if across < 2 else 2])
    c.outline(rgb("2a1408"))
    return c.image()


def draw_icon(art, colors):
    rows = art.strip("\n").split("\n")
    c = Canvas(max(len(r) for r in rows), len(rows))
    c.stamp(art, colors, 0, 0)
    return c.image()


def write_all(out):
    for name in RANKS:
        draw_badge(name).save(out / f"rank_{name}.png", optimize=True)
    draw_coin_stack().save(out / "icon_coins.png", optimize=True)
    draw_star().save(out / "icon_rep.png", optimize=True)
    draw_pencil().save(out / "icon_edit.png", optimize=True)
    for name, (art, colors) in ICONS.items():
        draw_icon(art, colors).save(out / f"{name}.png", optimize=True)
