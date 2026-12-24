"""Hand-placed pixel sprites. Characters are looked up in a color table by the caller."""

LILY = """
...oo...
.o.Oo.o.
oOoOOoOo
.oOyyOo.
.oOyyOo.
oOoOOoOo
.o.oO.o.
...oo...
"""

DAISY = """
..ww..
.wwww.
wwyyww
wwyYww
.wwww.
..ww..
"""

BIG_FLOWER = """
....ppp....
.ppp.P.ppp.
pPPPpPpPPPp
pPPPPpPPPPp
.pPPyyyPPp.
.ppPyYyPpp.
.pPPyyyPPp.
pPPPPpPPPPp
pPPPpPpPPPp
.ppp.P.ppp.
....ppp....
"""

SAKURA = """
..p.p..
.pPpPp.
pPPwPPp
.pwywp.
pPPwPPp
.pPpPp.
..p.p..
"""

SAKURA_SMALL = """
.p.p.
pPwPp
.wyw.
pPwPp
.p.p.
"""

PETALS = ["pP\n.p", "Pp\np.", "P", "pP"]

MUSHROOM_SMALL = """
..rrrr..
.rRRwRr.
rRwRRRdr
rdRRdddr
.rSSSsr.
...SSs..
...SSs..
"""

FERN = """
...ggggg....
..gGGGGGg...
.gGg...gGg..
.gG..gg.gG..
.gG.gG..gG..
.gG..ggggg..
..gG........
...gG....g..
g...gG..gG..
gG..gG.gG...
.gGggGgg....
..ggGGg.....
....gG......
....gG......
"""

BEE = """
....ww.ww....
...wWWwWWw...
....wWwWw....
..kkykkykk...
.kyykYykyyk..
kyYykYYkyYyk.
kykykyykyykkk
kyyykyykyyk..
.kkkkkkkkk...
"""

HIVE = """
......kkkkkkkkkkkkkk......
...kkkbbbbbbbbbbbbbbkkk...
.kkbbBBBBBBBBBBBBBBBBbbkk.
kbbBBBBBBBBBBBBBBBBBBBBbbk
kddddddddddddddddddddddddk
.kyYYYYYYYYYYYYYYYYYYYYyk.
.kyYYYYYYYYYYYYYYYYYYYyyk.
.kaayyyyyyyyyyyyyyyyyyaak.
.kddddddddddddddddddddddk.
.kyYYYYYYYYYYYYYYYYYYYYyk.
.kyYYYYYYYkkkkkkYYYYYYyyk.
.kyyYYYYYkkkkkkkkYYYYYyyk.
.kaayyyyykkkkkkkkyyyyyaak.
.kdddddddddddddddddddddkk.
.kyYYYYYYYYYYYYYYYYYYYYyk.
.kyyYYYYYYYYYYYYYYYYYyyyk.
.kaaayyyyyyyyyyyyyyyyaaak.
.kkkkkkkkkkkkkkkkkkkkkkkk.
...kddk............kddk...
...kddk............kddk...
"""

POT = """
...r...r...
..rRr.rRr..
...r.g.r...
...gg.gg...
.gGg.g.gGg.
..ggGgGgg..
....gGg....
.kttttttk..
.kTTTTTtk..
..kTTTtk...
..kTTttk...
...kkkk....
"""

LANTERN = """
.....k.....
.....k.....
...kkkkk...
..kdddddk..
.krRRRRRrk.
krRyRyRyRrk
krRYRYRYRrk
krRYRYRYRrk
krRYRYRYRrk
krRyRyRyRrk
.krRRRRRrk.
..kdddddk..
...kkkkk...
.....t.....
....ttt....
.....t.....
.....t.....
"""

MOON = """
.........mmmmmm.........
......mmmMMMmm..........
....mmMMMMm.............
...mMMMMm...............
..mMMMMm................
.mMMMMm.................
.mMMMm..................
mMMsMm..................
mMMMMm..................
mMMMMm..................
mMMMMm..................
mMsMMm..................
mMMMMMm.................
mMMMMMm................m
.mMMMMMm..............m.
.mMMsMMMmm..........mmm.
..mMMMMMMMmmm....mmmMm..
...mMMMMMMMMMmmmmMMMm...
....mmMMMMsMMMMMMMMm....
......mmMMMMMMMMmm......
........mmmmmmmm........
"""

STAR_BIG = """
...m...
...M...
..mMm..
mMMWMMm
..mMm..
...M...
...m...
"""

STAR_MID = """
..m..
.mWm.
..m..
"""


BOOK = """
......ggggg......
...gggGGGGGgg....
.ggGGGGgGGGGGgg..
gGGGggGGGGgGGGGg.
kgGGGGGGggGGGGggk
kwkgGGGGGGGGggwwk
.kwwkgGGGGggwwwk.
..kkwwkgggwwwkk..
....kkwwwwkkk....
......kkkk.......
"""

CLOUD_WIDE = """
.........hhhh...........
.......hhHHHHhh.........
......hHHHHHHHHh.hhh....
...hhhHHHHHHHHHHhHHHh...
..hHHHHHHHHHHHHHHHHHHh..
.hHHHHHMMHHHHHHMHHHHHHh.
hHHHMMMMMMMHHMMMMMMHHHHh
MMMMMMMMMMMMMMMMMMMMMMMM
.MMMDDDMMMMDDDDMMMDDDMM.
...DDDDDDDDDDDDDDDDDD...
"""

CLOUD_SMALL = """
.....hhhh........
....hHHHHh.hh....
..hhHHHHHHhHHh...
.hHHHHHHHHHHHHhh.
hHHHMMMHHHHMMHHHh
MMMMMMMMMMMMMMMMM
.MMDDDMMMDDDDMMM.
...DDDDDDDDDDD...
"""

# Sprites for the scene below the badge box, at most 16 pixels tall.
MUSHROOM_BIG = """
.....rrrrrr.....
...rrRRRRRRrr...
..rRRwwRRRRRRr..
.rRRRwwRRRwwRRr.
.rRRRRRRRRwwRRr.
rRwwRRRRRRRRRRdr
rRwwRRRwwRRRRddr
rddRRRRwwRRdddrr
.rrddddddddddrr.
...srSSSSSSrs...
.....SSSSSs.....
.....SSSSSs.....
.....SSSSss.....
.....SSSSSs.....
....sSSSSSss....
"""

CAT_SMALL = """
.k..k.......
kLkkLk......
kLLLLk...kk.
kELLEk...kLk
kLLLKk....kK
.kLLKkk...kK
..kLLKKk.kKk
.kLLLLKKkKk.
.kLkLLKKKk..
.kLkLkLKKk..
.kkkkkkkkk..
"""

HONEY_JAR_SMALL = """
...kkkkkkk...
..kRwRwRwRk..
..kwRwRwRwk..
...kkkkkkk...
..kGHHHHHdk..
.kGLHHHHHHdk.
.kGHHHHHHHdk.
.kGkkkkkkHdk.
.kGkccackHdk.
.kGkcayakHdk.
.kGkccackHdk.
.kGkkkkkkHdk.
.kGHHHHHHHdk.
.kGHHHHHHhdk.
..kdhhhhhdk..
...kkkkkkk...
"""
