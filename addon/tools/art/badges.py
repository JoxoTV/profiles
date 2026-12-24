"""Rank badges and small icons: a framed block tile plus a name plate in pixel letters."""
from pixelkit import Canvas, ramp, rgb

BADGE_W, BADGE_H = 78, 17

FONT = {
    "A": ".###.|##.##|##.##|#####|##.##|##.##|##.##", "B": "####.|##.##|##.##|####.|##.##|##.##|####.",
    "D": "####.|##.##|##.##|##.##|##.##|##.##|####.", "E": "#####|##...|##...|####.|##...|##...|#####",
    "F": "#####|##...|##...|####.|##...|##...|##...", "G": ".####|##...|##...|##.##|##.##|##.##|.####",
    "I": "##|##|##|##|##|##|##", "L": "##...|##...|##...|##...|##...|##...|#####",
    "M": "##...##|###.###|#######|##.#.##|##...##|##...##|##...##",
    "N": "##..##|###.##|######|##.###|##..##|##..##|##..##", "O": ".###.|##.##|##.##|##.##|##.##|##.##|.###.",
    "P": "####.|##.##|##.##|####.|##...|##...|##...", "R": "####.|##.##|##.##|####.|##.##|##.##|##.##",
    "U": "##.##|##.##|##.##|##.##|##.##|##.##|.###.", "V": "##.##|##.##|##.##|##.##|##.##|.###.|..#..",
    "+": "......|..##..|..##..|######|..##..|..##..|......",
}

# 11x11 motifs inside the tile.
GRASS = """
ggGgggGgggG
gGgggGggGgg
ggggGggggGg
gdggdgggdgg
dbdgbddgbdb
bbbdbbbdbbb
bBbbbbBbbbb
bbbbdbbbbdb
bdbbbbbdbbb
bbbBbbbbbBb
dbbbbdbbbbd
"""
CROWN = """
...........
.y...y...y.
.y..yYy..y.
.yy.yYy.yy.
.yYyYYYyYy.
.yYYYYYYYy.
.yYrYbYrYy.
.yYYYYYYYy.
.ooooooooo.
.yYYYYYYYy.
...........
"""
SHIELD = """
...........
.sssssssss.
.sWWWsBBBs.
.sWWWsBBBs.
.sWWWsBBBs.
.sssssssss.
.sBBBsWWWs.
.sBBBsWWWs.
..sBBsWWs..
...sBsWs...
....sss....
"""
STAR = """
.....y.....
.....y.....
....yYy....
....yYy....
yyyyYYYyyyy
.yYYWYYYYy.
..yYYYYYy..
..yYYYYYy..
.yYYyyyYYy.
.yYy...yYy.
.y.......y.
"""
GEM = """
...........
..ggggggg..
.gWWLLLLGg.
gWWLLLLGGDg
gggggggggGg
.gLLGGGGDg.
..gLLGGDg..
...gLGDg...
....gGg....
.....g.....
...........
"""
GEM_PLUS = """
..ggggg....
.gWWLLGg...
gWWLLGGDg..
gggggggGg..
.gLLGGDg...
..gLGDg..y.
...gGg..yY.
....g.yyYyy
......yYYYy
......yyYyy
........y..
"""

# name: (text, plate tones outline/rim/base/speck/glow, letter light/dark, tile tones, motif, motif colors)
RANKS = {
    "founder": ("FOUNDER", "2a0c0c f2b63c a3241f 86191b d8492e", "fff8dc ffce5c", "f2b63c 4a1216", CROWN,
                dict(zip("yYorb", ramp("b86a14 ffd44c 8a4210 ff5040 50d0f0")))),
    "mod": ("MOD", "0c1430 7cb0f0 28509c 1e3f80 4478c8", "ffffff a8d0ff", "7cb0f0 142450", SHIELD,
            dict(zip("sWB", ramp("0c1430 e4f0ff 3c80e0")))),
    "legend": ("LEGEND", "200a30 e490f4 7a2c98 60207c a848c0", "ffffff f4b4ff", "e490f4 38104c", STAR,
               dict(zip("yYW", ramp("e08a1c ffd850 ffffff")))),
    "vipplus": ("VIP+", "30180a ffd860 b06a14 8e500e d8942c", "ffffff ffe890", "ffd860 4c2a0c", GEM_PLUS,
                dict(zip("gWLGDyY", ramp("0e4a60 f4ffff 90f0f8 40c0dc 2088ac 8a4a08 fff080")))),
    "vip": ("VIP", "08240e 86dc68 2c7c34 206428 4ca444", "ffffff c4f49c", "86dc68 103c1c", GEM,
            dict(zip("gWLGD", ramp("0a4a20 f4fff0 94f08c 40c458 208c40")))),
    "member": ("MEMBER", "24120e c88468 8a4a3c 743a30 a86250", "ffffff f0c8b4", "8a8c98 3a2018", GRASS,
               dict(zip("gGbBd", ramp("5a9a34 86c44c 96603c b88058 6a3e28")))),
}


def draw_badge(name):
    text, plate, letters, tile, motif, colors = RANKS[name]
    outline, rim, base, speck, glow = ramp(plate)
    light, dark = ramp(letters)
    tile_rim, tile_fill = ramp(tile)
    glyphs = [FONT[ch].split("|") for ch in text]
    text_w = sum(len(g[0]) + 1 for g in glyphs) - 1
    plate_w = text_w + 10
    c = Canvas(BADGE_W, BADGE_H)
    x = (BADGE_W - (17 + 1 + plate_w)) // 2

    # Tile.
    c.rect(x, 0, 17, 17, outline)
    c.rect(x + 1, 1, 15, 15, tile_rim)
    c.rect(x + 2, 2, 13, 13, outline)
    c.rect(x + 3, 3, 11, 11, tile_fill)
    c.stamp(motif, colors, x + 3, 3)

    # Plate with a dotted fade at both ends.
    px = x + 18
    c.rect(px, 1, plate_w, 15, outline)
    c.rect(px + 1, 2, plate_w - 2, 13, rim)
    c.rect(px + 2, 3, plate_w - 4, 11, base)
    c.rect(px + 2, 3, plate_w - 4, 1, glow)
    c.rect(px + 2, 12, plate_w - 4, 2, speck)
    for yy in range(3, 14):
        for xx in range(2, 5):
            if (xx + yy) % 2 == 0:
                c.px(px + xx, yy, glow)
                c.px(px + plate_w - 1 - xx, yy, speck)
    gx = px + 5
    for glyph in glyphs:
        for pass_color in (outline, None):
            for gy, row in enumerate(glyph):
                for dx, ch in enumerate(row):
                    if ch != "#":
                        continue
                    if pass_color is not None:
                        c.px(gx + dx, 6 + gy, pass_color)
                        c.px(gx + dx + 1, 6 + gy, pass_color)
                    else:
                        c.px(gx + dx, 5 + gy, light if gy < 4 else dark)
        gx += len(glyph[0]) + 1
    return c.image()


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
    "icon_rep": ("""
.......k.......
......kWk......
......kWk......
.....kWYYk.....
.....kWYYk.....
kkkkkkWYYkkkkkk
kWWWWWYYYYYYYdk
.kWYYYYYYYYYdk.
..kWYYYYYYYdk..
...kYYYYYYdk...
...kYYYYYYdk...
..kWYYYYYYYdk..
..kYYYdkdYYdk..
.kWYdkk.kkdYdk.
.kkkk.....kkkk.
""", dict(zip("kWYd", ramp("4a2408 fffbd0 ffd848 e8941c")))),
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
    draw_pencil().save(out / "icon_edit.png", optimize=True)
    for name, (art, colors) in ICONS.items():
        draw_icon(art, colors).save(out / f"{name}.png", optimize=True)
