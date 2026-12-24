"""Profile badges: small golden awards in the strip below the player head.

Every badge is 11 pixels tall. BadgeCatalog.java lists the same ids and widths.
"""
from pixelkit import Canvas, ramp, rgb

HEIGHT = 11
OUTLINE = rgb("4a2408")

# Letters with two pixel wide strokes.
O = """
.#####.
#######
##...##
##...##
##...##
##...##
##...##
#######
.#####.
"""
G = """
.#####.
#######
##...##
##.....
##.####
##.####
##...##
#######
.#####.
"""


def og():
    """Polished gold letters: bright on top, warm below, with a glint on the O."""
    gold = ramp("fff8c4 ffec8c ffdc5c ffcc3c fbb828 f0a41c e29018 cc7a14 b06410")
    c = Canvas(17, HEIGHT)
    for art, left in ((O, 1), (G, 9)):
        for y, row in enumerate(art.strip("\n").split("\n")):
            for x, ch in enumerate(row):
                if ch == "#":
                    c.px(left + x, 1 + y, gold[y])
    c.outline(OUTLINE)
    for x, y in ((2, 2), (3, 1), (10, 2), (11, 1)):
        c.px(x, y, rgb("ffffff"))
    return c.image()


BADGES = {"og": og}


def write_all(out):
    for name, draw in BADGES.items():
        draw().save(out / f"badge_{name}.png", optimize=True)
