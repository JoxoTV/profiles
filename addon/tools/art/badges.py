"""Small icons for the stat plates and buttons. The rank badges live in ranks.py."""
from pixelkit import Canvas, ramp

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


STAR = """
.......k.......
......kwk......
......kwk......
.....kwlbk.....
.....kwlbk.....
kkkkkkwlbkkkkkk
kwwwwwllbbbbbdk
.kllllllbbbbdk.
..kkllllbbbkk..
...kllllbbbk...
...klllbbbdk...
..kllbbkbbbdk..
..klbkk.kkbdk..
.kbdk.....kbdk.
.kkk.......kkk.
"""

PENCIL = """
.......kk.
......kPpk
.....kMPpk
....kYMmk.
...kYyok..
..kYyok...
.kYyok....
kWyok.....
klWk......
kkk.......
"""


def draw_icon(art, colors):
    rows = art.strip("\n").split("\n")
    c = Canvas(max(len(r) for r in rows), len(rows))
    c.stamp(art, colors, 0, 0)
    return c.image()


def write_all(out):
    draw_coin_stack().save(out / "icon_coins.png", optimize=True)
    draw_icon(STAR, dict(zip("kwlbd", ramp("5a2e0a fffbd8 ffe678 ffc632 e2901c")))).save(out / "icon_rep.png", optimize=True)
    pencil = dict(zip("kPpMmYyoWl", ramp("2a1408 ffb8c2 e0647e f2f5fa a4adbc ffe58a ffbe34 d67f1a f6d7a4 3a3040")))
    draw_icon(PENCIL, pencil).save(out / "icon_edit.png", optimize=True)
    for name, (art, colors) in ICONS.items():
        draw_icon(art, colors).save(out / f"{name}.png", optimize=True)
