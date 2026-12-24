"""Profile badges: small golden awards in the box below the player head.

Every badge is 9 pixels tall. BadgeCatalog.java lists the same ids and widths.
"""
from pixelkit import Canvas, ramp, rgb

HEIGHT = 9
OUTLINE = rgb("4a2408")

# Letters with two pixel wide strokes.
O = """
.####.
######
##..##
##..##
##..##
######
.####.
"""
G = """
.####.
######
##....
##.###
##..##
######
.####.
"""


def og():
    """Polished gold letters: bright on top, warm below, with a glint on the O."""
    gold = ramp("fff8c4 ffe67c ffd64c ffc632 f4ac20 de8c16 bc6c10")
    c = Canvas(15, HEIGHT)
    for art, left in ((O, 1), (G, 8)):
        for y, row in enumerate(art.strip("\n").split("\n")):
            for x, ch in enumerate(row):
                if ch == "#":
                    c.px(left + x, 1 + y, gold[y])
    c.outline(OUTLINE)
    for x, y in ((1, 2), (2, 1), (8, 2), (9, 1)):
        c.px(x, y, rgb("ffffff"))
    return c.image()


BADGES = {"og": og}


def write_all(out):
    for name, draw in BADGES.items():
        draw().save(out / f"badge_{name}.png", optimize=True)
