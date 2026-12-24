"""Profile badges: small golden awards in the box below the player head.

Every badge is 7 pixels tall, so it keeps some distance to the edge of the box. BadgeCatalog.java lists the same ids and widths.
"""
from pixelkit import Canvas, ramp, rgb

HEIGHT = 7
OUTLINE = rgb("4a2408")

# Letters with two pixel wide strokes.
O = """
.###.
##.##
##.##
##.##
.###.
"""
G = """
.####
##...
##.##
##.##
.####
"""


def og():
    """Polished gold letters: bright on top and warm below."""
    gold = ramp("fff0a0 ffdc58 ffc834 f0a420 c87818")
    c = Canvas(13, HEIGHT)
    for art, left in ((O, 1), (G, 7)):
        for y, row in enumerate(art.strip("\n").split("\n")):
            for x, ch in enumerate(row):
                if ch == "#":
                    c.px(left + x, 1 + y, gold[y])
    c.outline(OUTLINE)
    return c.image()


BADGES = {"og": og}


def write_all(out):
    for name, draw in BADGES.items():
        draw().save(out / f"badge_{name}.png", optimize=True)
