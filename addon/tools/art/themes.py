"""The six frame themes. Each one brings palettes plus three passes:
behind (silhouettes outside the panel), panel (body and border), front (decoration)."""
import sprites as S
from pixelkit import (beam_h, beam_v, branch, bricks, dirt, foliage, grass, planks, ramp, rgb,
                      scatter, smooth_noise, vine)

PX, PY, PW, PH = 36, 17, 366, 246          # outer panel box, 5 pixels of air around the slots
R, B = PX + PW, PY + PH                    # right and bottom edge
NOOK = (49, 119, 64, 34)                   # free spot below the portrait


def key(chars, text):
    return dict(zip(chars, ramp(text)))


class Theme:
    # outline, shade, dark, base, light
    gold = ramp("2a1608 7a4412 b06a1c d18f2c f2c65a")
    fire = ramp("2a1008 7a2c12 b04a1c d1682c f29a5a")
    water = ramp("0c1c26 1c4654 2c6a78 3c8a94 78c4c2")
    green = ramp("0c200e 1e4a20 2f6e2c 449038 86c458")
    red = ramp("260a0c 5e1a1c 8c2c28 b04434 e07c5a")
    mark = rgb("f8e6c0")
    plain = False

    def border(self, c, rng, tones):
        beam_h(c, rng, PX, PY, PW, 8, tones)
        beam_h(c, rng, PX, B - 8, PW, 8, tones)
        beam_v(c, rng, PX, PY + 6, 8, PH - 12, tones)
        beam_v(c, rng, R - 8, PY + 6, 8, PH - 12, tones)

    def inner_shadow(self, c, color):
        c.rect(PX + 8, PY + 8, PW - 16, 1, color)
        c.rect(PX + 8, PY + 8, 1, PH - 16, color)

    def behind(self, c, rng):
        pass

    def front(self, c, rng):
        pass


class Plain(Theme):
    """The free frame: flat gray, one bevel, no texture and no decoration."""
    id = "default_gray"
    plain = True
    outline = rgb("141418")
    well = ramp("1c1c21 24242a 303037 303037 5f5f69")
    dark_well = ramp("17171b 1c1c21 26262c 26262c 5f5f69")
    header = ramp("1c1c21 37373f 4a4a54 5c5c67 7d7d89")
    gold = fire = water = tab = tab_alt = button = header
    green = ramp("16211a 2b4633 3a5f45 4b7857 6f9d7c")
    red = ramp("231618 53282c 74383c 91484b b8706f")
    mark = rgb("f0f0f2")

    def panel(self, c, rng):
        c.rect(PX + 1, PY, PW - 2, PH, rgb("44444d"))
        c.rect(PX, PY + 1, PW, PH - 2, rgb("44444d"))
        for inset, light, dark in ((0, "8e8e9a", "2a2a30"), (1, "6e6e79", "35353c")):
            c.rect(PX + 1, PY + inset, PW - 2, 1, rgb(light))
            c.rect(PX + inset, PY + 1, 1, PH - 2, rgb(light))
            c.rect(PX + 1, B - 1 - inset, PW - 2, 1, rgb(dark))
            c.rect(R - 1 - inset, PY + 1, 1, PH - 2, rgb(dark))


class Stone(Theme):
    id = "stone"
    outline = rgb("17161c")
    well = ramp("1a1920 23222a 34333d 3a3944 85838f")
    dark_well = ramp("121116 16151b 201f27 25242d 85838f")
    header = ramp("1a1920 3c3a46 555362 6b6979 9a98a6")
    tab = ramp("16202c 26384c 36506a 486a86 7ea4ba")
    tab_alt = ramp("241c16 443628 5e4c38 7a664c ab9672")
    button = ramp("16151b 32313b 484653 5c5a68 8a8896")
    tones = ramp("2b2a33 4a4854 62606d 7b7986 a3a1ad")

    def panel(self, c, rng):
        bricks(c, rng, PX, PY, PW, PH, ramp("26252d 3b3a45 484753 565461 6b6977"), 20, 10)
        self.border(c, rng, self.tones)
        self.inner_shadow(c, rgb("1f1e26"))
        for x in (PX - 3, R - 13):
            for y in (PY - 3, B - 13):
                self.corner(c, x, y)
        for x in (150, 219, 288):
            for y in (PY, B - 8):
                c.rect(x - 7, y, 14, 8, self.tones[0])
                c.rect(x - 6, y, 12, 7, self.tones[3])
                c.rect(x - 6, y, 12, 1, self.tones[4])
                c.rect(x - 2, y + 2, 4, 3, self.tones[0])
                c.rect(x - 1, y + 2, 2, 2, rgb("c9a24a"))

    def corner(self, c, x, y):
        t = self.tones
        c.rect(x, y, 16, 16, t[0])
        c.rect(x + 1, y + 1, 14, 14, t[2])
        c.rect(x + 1, y + 1, 13, 1, t[4])
        c.rect(x + 1, y + 1, 1, 13, t[4])
        c.rect(x + 2, y + 14, 13, 1, t[1])
        c.rect(x + 14, y + 2, 1, 13, t[1])
        c.rect(x + 4, y + 4, 8, 8, t[0])
        c.rect(x + 5, y + 5, 7, 7, t[3])
        c.rect(x + 5, y + 5, 6, 1, t[4])
        c.rect(x + 7, y + 7, 3, 3, t[0])
        c.rect(x + 7, y + 7, 2, 2, rgb("c9a24a"))

    def front(self, c, rng):
        moss = ramp("2f3a2c 465440 5f7054 7f9270")
        x, y, w, h = NOOK
        # A small stone cat keeps watch below the portrait.
        c.rect(x + 20, y + 27, 26, 7, self.tones[0])
        c.rect(x + 21, y + 27, 24, 6, self.tones[2])
        c.rect(x + 21, y + 27, 24, 1, self.tones[4])
        c.rect(x + 24, y + 30, 18, 1, self.tones[1])
        c.stamp(S.CAT, key("kKL", "1c1b22 6b6977 a3a1ad"), x + 26, y + 8)
        grass(c, rng, x + 3, x + 18, y + h, 4, 6, moss)
        grass(c, rng, x + 50, x + 61, y + h, 4, 7, moss)
        c.stamp(S.COBWEB, {"w": rgb("a9a8b4")}, 99, 121, flip=True)
        for cx, cy, rx, ry in ((60, B - 1, 15, 4), (378, B - 1, 19, 5), (R, 214, 4, 13), (PX, 112, 4, 11),
                               (118, PY, 13, 3), (330, PY, 18, 4)):
            foliage(c, rng, [(cx, cy, rx, ry)], moss, .7)
        for vx, length in ((108, 7), (124, 11), (322, 9), (338, 13), (344, 7)):
            vine(c, rng, vx, PY + 2, length, moss[0], moss, 1)
        for bx in (48, 70, 366, 390):
            c.stamp(S.DAISY, key("wyY", "dedce6 b98f3c e0bd62"), bx, B - 7)


class Forest(Theme):
    id = "mossy_forest"
    outline = rgb("16210f")
    well = ramp("1b130d 231a12 32271d 3a2e22 7a6248")
    dark_well = ramp("140e09 19120c 241b13 2a2017 7a6248")
    header = ramp("22170d 4c3620 6b4d2e 87643c b8925c")
    gold = ramp("2a1c08 6e4c14 9c7420 c0962f ecc961")
    fire = ramp("2c1408 703414 9c5220 c06f2f eca361")
    water = ramp("10221f 24504a 377068 4b8c7c 86c2a0")
    tab = ramp("14220d 2c4a1a 41682a 5a863a 94b956")
    tab_alt = ramp("241707 543a18 755426 95703a c6a062")
    button = ramp("171008 3a2b1b 53402a 6a543a 957c58")
    leaves = ramp("1f3a17 2f5a1f 4a7f28 74a834 a9cf4c")
    bark = ramp("33210f 6b4c2c 93703f b8935a dcbd84")

    def behind(self, c, rng):
        far = ramp("1b3216 24451b 356021")
        foliage(c, rng, [(60, 20, 26, 13), (150, 17, 34, 11), (262, 16, 40, 11), (372, 19, 32, 14),
                         (36, 80, 11, 32), (402, 92, 11, 36), (34, 200, 10, 28), (404, 214, 10, 30),
                         (60, 262, 28, 11), (380, 262, 30, 12), (220, 264, 60, 6)], far, .8)
        foliage(c, rng, [(130, 264, 34, 6), (300, 264, 34, 6)], far, .8)

    def panel(self, c, rng):
        dirt(c, rng, PX, PY, PW, PH, ramp("4b3a2b 574534 614e3b"), ramp("3b2d21 84705a a08a70"))
        self.border(c, rng, self.bark)
        self.inner_shadow(c, rgb("33261a"))
        for x, y in ((PX - 2, PY - 2), (R - 10, PY - 2), (PX - 2, B - 10), (R - 10, B - 10)):
            c.rect(x, y, 12, 12, self.bark[0])
            c.rect(x + 1, y + 1, 10, 10, self.bark[2])
            c.rect(x + 3, y + 3, 6, 6, self.bark[1])
            c.rect(x + 4, y + 4, 4, 4, self.bark[3])

    def front(self, c, rng):
        g = self.leaves
        x, y, w, h = NOOK
        foliage(c, rng, [(x + 10, y + h - 2, 10, 5), (x + 52, y + h - 2, 13, 6)], g[:4], .8)
        c.stamp(S.FERN, key("gG", "2f5a1f 74a834"), x + 50, y + 13)
        shroom = key("rRdwsS", "4a1512 c04a34 8c2c28 f6e2c4 7a5f46 e3cba4")
        c.stamp(S.MUSHROOM_BIG, shroom, x + 20, y + 18)
        c.stamp(S.MUSHROOM_SMALL, shroom, x + 9, y + 25)
        c.stamp(S.MUSHROOM_SMALL, shroom, x + 38, y + 25, flip=True)
        grass(c, rng, x + 4, x + 60, y + h, 3, 4, g[1:])
        # Hanging loops and vines, then the leaf canopy over them.
        for x0, x1, drop in ((44, 92, 13), (300, 352, 12), (168, 226, 8)):
            for i in range(x1 - x0):
                t = i / (x1 - x0) * 2 - 1
                yy = PY + 6 + round((1 - t * t) * drop)
                c.px(x0 + i, yy, g[0])
                if i % 6 == 3:
                    c.rect(x0 + i, yy + 1, 2, 2, g[2])
                    c.px(x0 + i, yy + 1, g[3])
        for vx, length in ((36, 74), (40, 46), (403, 88), (399, 52), (408, 40), (31, 34)):
            vine(c, rng, vx, PY + 4, length, g[1], g, 3)
        foliage(c, rng, [(48, 18, 22, 10), (80, 17, 16, 6), (40, 34, 7, 12)], g)
        foliage(c, rng, [(208, 17, 24, 6), (236, 18, 18, 7), (176, 18, 13, 5)], g)
        foliage(c, rng, [(386, 18, 24, 11), (352, 17, 16, 6), (400, 38, 7, 14)], g)
        foliage(c, rng, [(PX - 1, 140, 5, 17), (R, 156, 5, 20)], g, 1.1)
        foliage(c, rng, [(48, 260, 22, 9), (38, 244, 7, 12), (84, 263, 16, 5)], g)
        foliage(c, rng, [(390, 260, 22, 9), (401, 242, 7, 13), (350, 263, 18, 5)], g)
        foliage(c, rng, [(200, 262, 20, 4), (262, 262, 15, 3)], g, .9)
        for x0, x1 in ((46, 158), (276, 392)):
            grass(c, rng, x0, x1, B + 2, 5, 9, g)
        lily = key("oOyY", "b04a1c f08a3c f8d060 fff0a0")
        for lx, ly in ((24, 12), (404, 22), (34, 250), (396, 252), (224, 9)):
            c.stamp(S.LILY, lily, lx, ly)
        bloom = key("pPyY", "9c3a64 f088a8 ffd860 fff4c0")
        for fx, fy in ((30, 22), (398, 34), (30, 124), (402, 176), (382, 256), (56, 256), (164, 12)):
            c.stamp(S.BIG_FLOWER, bloom, fx, fy)
        for _ in range(26):
            side = rng.random()
            bx, by = (rng.integers(26, 46), rng.integers(20, 262)) if side < .4 else \
                (rng.integers(392, 412), rng.integers(20, 262)) if side < .8 else (rng.integers(60, 380), rng.integers(12, 21))
            if c.a[by, bx]:
                c.rect(bx, by, 2, 1, rgb("6fd0e0"))
                c.px(bx, by - 1, rgb("c6f4f0"))
        c.stamp(S.BOOK, key("gGkw", "2c7a38 58b060 123a1a e8ead8"), 308, 155)


class Honey(Theme):
    id = "honey_oak"
    outline = rgb("26120a")
    well = ramp("2a140c 361c11 512c1b 5a3320 a8703a")
    dark_well = ramp("1e0e08 26130b 3a1e12 422416 e0a23a")
    header = ramp("2c1409 6e3618 934d22 b4682e e0a050")
    gold = ramp("3a1c06 7c4408 a86810 c8841c ffd860")
    fire = ramp("341006 8a3410 bc5418 dc7428 f8ae58")
    water = ramp("14241e 2c5446 427460 5a947a 98c8a0")
    green = ramp("16240c 385018 527422 70962e aac850")
    tab = ramp("3a1c06 8a4e12 b8741c d8952c f8c85c")
    tab_alt = ramp("2c1409 6a3a1c 8c5428 aa703a d8a468")
    button = ramp("26120a 6a381a 8c5024 aa6a32 d89c58")
    wood = ramp("33170b 6b351a 8f4c25 b06a34 d8984e")
    honey = ramp("a85a0c e08c18 f8b42c ffd85c fff4b8")

    def hexes(self, c, cx, cy, rows):
        """Honeycomb cells, clipped to `rows` = list of (dx, dy)."""
        for dx, dy in rows:
            x, y = cx + dx * 9 + (dy % 2) * 4, cy + dy * 7
            for i, inset in enumerate((3, 1, 0, 0, 0, 0, 0, 1, 3)):
                c.rect(x + inset, y + i, 10 - inset * 2, 1, self.honey[0])
            for i, inset in enumerate((3, 2, 1, 1, 1, 2, 3)):
                c.rect(x + inset, y + 1 + i, 10 - inset * 2, 1, self.honey[1] if i > 3 else self.honey[2])
            c.rect(x + 3, y + 2, 3, 1, self.honey[3])

    def behind(self, c, rng):
        green = ramp("38501c 527024 74922f 9cb844")
        foliage(c, rng, [(24, 248, 13, 14), (414, 248, 13, 14), (46, 265, 26, 8), (392, 265, 26, 8)], green[:3], .8)
        w = self.wood
        # Brackets that carry the hives.
        for x0, x1 in ((6, PX), (R, 432)):
            c.rect(x0, 130, x1 - x0, 4, w[2])
            c.rect(x0, 130, x1 - x0, 1, w[4])
            c.rect(x0, 133, x1 - x0, 1, w[1])
        for i in range(16):
            c.rect(PX - 1 - i, 134 + 15 - i, 3, 3, w[1])
            c.rect(R - 2 + i, 134 + 15 - i, 3, 3, w[1])

    def panel(self, c, rng):
        planks(c, rng, PX, PY, PW, PH, ramp("40200f 613419 734022 824b2a"), 13)
        self.border(c, rng, self.wood)
        self.inner_shadow(c, rgb("40200f"))
        # Gold sleeves around the corners, like the brass on a shop sign.
        g = ramp("3a1c06 9a5a10 d08a1c f0b030 ffe07a")
        for x in (PX - 2, R - 12):
            for y in (PY - 2, B - 12):
                c.rect(x, y, 14, 14, g[0])
                c.rect(x + 1, y + 1, 12, 12, g[2])
                c.rect(x + 1, y + 1, 11, 1, g[4])
                c.rect(x + 1, y + 1, 1, 11, g[4])
                c.rect(x + 2, y + 12, 11, 1, g[1])
                c.rect(x + 12, y + 2, 1, 11, g[1])
                c.rect(x + 5, y + 5, 4, 4, g[1])
                c.rect(x + 5, y + 5, 3, 3, g[3])
        for x in (128, 304):
            for y in (PY, B - 8):
                c.rect(x, y - 1, 7, 10, g[0])
                c.rect(x + 1, y, 5, 8, g[3])
                c.rect(x + 1, y, 1, 8, g[4])
                c.rect(x + 5, y, 1, 8, g[1])

    def drips(self, c, x0, y, lengths):
        h = self.honey
        width = 5
        total = len(lengths) * width
        c.rect(x0, y - 2, total, 5, h[2])
        c.rect(x0 + 1, y - 3, total - 2, 1, h[3])
        for i, length in enumerate(lengths):
            x = x0 + i * width
            c.rect(x, y + 2, width, max(1, length - 1), h[2])
            c.rect(x + 1, y + 1 + length, width - 2, 1, h[2])
            c.rect(x + width - 1, y + 2, 1, max(1, length - 1), h[1])
            c.rect(x + 1, y + 2 + length, width - 2, 1, h[0])
            c.px(x, y + 1 + length, h[0])
            c.px(x + width - 1, y + 1 + length, h[0])
            if length > 4:
                c.rect(x + 1, y, 1, length - 1, h[4])
                c.rect(x + 2, y + length - 1, 1, 1, h[3])
        c.rect(x0 + 2, y - 2, max(2, total // 3), 1, h[4])

    def front(self, c, rng):
        green = ramp("38501c 527024 74922f 9cb844")
        hive = key("kKbBdyYa", "2c1409 2c1409 c98a3a e8b85c 5a2e14 c98a3a eab458 9a6226")
        c.stamp(S.HIVE, hive, 8, 111)
        c.stamp(S.HIVE, hive, 404, 111, flip=True)
        x, y, w, h = NOOK
        self.hexes(c, x + 3, y + 12, [(0, 0), (0, 1), (1, 1), (0, 2), (1, 2), (2, 2)])
        # Honey jar with a checked cloth, a paper label, and a drop that runs over the rim.
        jar = key("kRrwvtTGXgdLHhcCayY", "2c1409 d8483a a42c28 fff0d8 d9bd98 8a5a1c e8b85c ffe9b0 fffdf0 ffd873 b8640e "
                                         "ffdf6e fbb52c dd8a18 fbeccb dcc094 a85a14 ffb92e ffe07a")
        c.stamp(S.HONEY_JAR, jar, x + 35, y + 9)
        self.drips(c, 50, PY - 1, [5, 9, 4, 3, 6, 3])
        self.drips(c, 186, PY - 1, [3, 6, 10, 5, 3, 7, 4, 3])
        self.drips(c, 336, PY - 1, [3, 5, 3, 8, 4])
        self.drips(c, R - 9, 36, [16, 9])
        self.drips(c, PX - 1, 60, [18])
        self.hexes(c, 12, 34, [(0, 0), (1, 0), (0, 1), (1, 1), (0, 2)])
        self.hexes(c, 400, 176, [(0, 0), (0, 1), (1, 1), (0, 2), (1, 2)])
        for cx, side in ((40, -1), (398, 1)):
            foliage(c, rng, [(cx + side * 4, 254, 16, 9), (cx - side * 14, 262, 16, 5)], green)
            grass(c, rng, cx - 24, cx + 24, 273, 6, 9, green)
        foliage(c, rng, [(PX, 204, 4, 13), (R, 82, 4, 13)], green)
        gold_flower = key("pPyY", "c0700c ffc83c 8a3c10 c86a20")
        white_flower = key("pPyY", "d8b890 fff6e0 d08a1c f8c85c")
        c.stamp(S.BIG_FLOWER, gold_flower, 30, 246)
        c.stamp(S.BIG_FLOWER, white_flower, 46, 254)
        c.stamp(S.BIG_FLOWER, white_flower, 17, 255)
        c.stamp(S.BIG_FLOWER, gold_flower, 397, 246)
        c.stamp(S.BIG_FLOWER, white_flower, 381, 254)
        c.stamp(S.BIG_FLOWER, white_flower, 411, 255)
        daisy = key("wyY", "fff2d4 d08a1c ffd85c")
        for dx, dy in ((34, 196), (39, 209), (396, 74), (400, 88), (66, 258), (366, 258), (24, 236), (410, 236)):
            c.stamp(S.DAISY, daisy, dx, dy)
        bee = key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff")
        for bx, by, flip in ((14, 92, False), (404, 60, True), (262, 5, True), (8, 172, True), (412, 152, False)):
            c.stamp(S.BEE, bee, bx, by, flip)
        for tx, ty in ((29, 98), (33, 101), (36, 105), (256, 9), (252, 7), (247, 8)):
            c.px(tx, ty, rgb("fff2d4"))


class Night(Theme):
    id = "starry_sky"
    outline = rgb("0a0a20")
    well = ramp("0c0e28 11143a 1b2050 222860 6a74c0")
    dark_well = ramp("080a1e 0b0e2a 12163c 171c48 6a74c0")
    header = ramp("0c0e28 262a66 383e88 4c54a6 8e98de")
    gold = ramp("241a30 5e4040 8a6640 ac8448 f8dc90")
    fire = ramp("240e30 6a2450 a03c58 cc5c5c f89c78")
    water = ramp("0a1a34 1c4470 2c6894 408cb0 86d0dc")
    green = ramp("0a2030 1a4e54 28746a 3c9a7e 86d8a0")
    red = ramp("1e0a28 541c48 82305a a8486a e4889a")
    mark = rgb("fff0dc")
    tab = ramp("0e1036 2c3482 404ca4 5866c0 9caaf0")
    tab_alt = ramp("1a0e36 46287a 60409a 7a58b4 b498e4")
    button = ramp("0a0c26 2a2e6c 3c428a 5058a4 868ed4")
    steel = ramp("12143a 2a2f6e 3f4690 5a63b4 949ee4")

    def panel(self, c, rng):
        bands = ramp("171a4c 1c2058 232867 2b3076")
        bayer = ((0, 8, 2, 10), (12, 4, 14, 6), (3, 11, 1, 9), (15, 7, 13, 5))
        noise = smooth_noise(rng, PW, PH, 40, 22)
        for yy in range(PH):
            for xx in range(PW):
                value = yy / PH * 2.4 + noise[yy, xx] * .9 - .3
                step = int(value + (bayer[yy % 4][xx % 4] / 16 if .35 < value % 1 < .85 else (value % 1 >= .85)))
                c.px(PX + xx, PY + yy, bands[max(0, min(3, step))])
        for _ in range(60):
            sx, sy = PX + rng.integers(9, PW - 9), PY + rng.integers(9, PH - 9)
            c.px(sx, sy, ramp("7a84d8 c4caf4 ffffff")[rng.integers(3)])
        self.border(c, rng, self.steel)
        self.inner_shadow(c, rgb("0e1036"))

    def front(self, c, rng):
        moon = key("mMs", "e8c878 fff4d0 d8b870")
        c.stamp(S.MOON, moon, 8, 4)
        white = key("mMW", "a8b0e0 ffffff ffffff")
        for sx, sy, art in ((74, 9, S.STAR_MID), (128, 5, S.STAR_BIG), (236, 10, S.STAR_MID), (300, 4, S.STAR_MID),
                            (352, 8, S.STAR_BIG), (426, 58, S.STAR_MID), (409, 84, S.STAR_BIG), (420, 150, S.STAR_MID),
                            (407, 206, S.STAR_MID), (420, 236, S.STAR_BIG), (12, 62, S.STAR_BIG), (26, 106, S.STAR_MID),
                            (9, 142, S.STAR_MID), (22, 222, S.STAR_BIG), (126, 270, S.STAR_MID), (206, 267, S.STAR_BIG),
                            (330, 270, S.STAR_MID), (52, 122, S.STAR_MID), (98, 144, S.STAR_MID)):
            c.stamp(art, white, sx, sy)
        for sx, sy in ((44, 8), (160, 13), (268, 5), (334, 13), (414, 120), (430, 104), (404, 180), (429, 196), (30, 80),
                       (6, 92), (30, 136), (10, 206), (32, 246), (168, 274), (256, 270), (296, 266), (372, 272)):
            c.px(sx, sy, rgb("ffffff"))

        # Shooting stars: the head is a white star, the tail runs up and to the right.
        for hx, hy, length in ((62, 143, 34), (292, 166, 26), (180, 14, 22), (8, 182, 22), (406, 52, 20), (272, 277, 24)):
            for i in range(length):
                tone = ("ffffff", "c4caf4", "8c96e8", "5a63b4")[i * 4 // length]
                c.px(hx + i, hy - i // 2, rgb(tone))
                if i < length // 2:
                    c.px(hx + i, hy - i // 2 + 1, rgb("a8b0e0"))
            c.stamp(S.STAR_BIG, white, hx - 3, hy - 3)

        tones = key("DMHh", "4a54a8 7480d2 a4aeee d4daff")
        for x, y, art, flip in ((50, 13, S.CLOUD_SMALL, False), (200, 11, S.CLOUD_WIDE, False), (384, 12, S.CLOUD_SMALL, True),
                                (8, 160, S.CLOUD_SMALL, True), (404, 170, S.CLOUD_WIDE, True), (50, 260, S.CLOUD_WIDE, True),
                                (146, 263, S.CLOUD_SMALL, False), (366, 261, S.CLOUD_WIDE, False)):
            c.stamp(art, tones, x, y, flip)


class Blossom(Theme):
    id = "cherry_blossom"
    outline = rgb("2a0e1c")
    well = ramp("240f1c 2f1525 482238 512841 b06a80")
    dark_well = ramp("1a0a14 220e1b 341828 3c1d30 e08aa0")
    header = ramp("2a0e1c 6a2840 8e3c54 ae546a e08e98")
    gold = ramp("321418 8a4a34 b8743e dc9c50 fcd890")
    fire = ramp("321018 8a2c34 bc4840 dc6a50 fca880")
    water = ramp("1c1c34 3c4a70 566c94 7490b0 aed0dc")
    green = ramp("1a2418 3c5430 56783e 749a50 b0cc80")
    red = ramp("320818 7a1c38 a83048 d04c60 fc98a0")
    tab = ramp("320f22 8a3458 b04c70 d06c8a f8a8b8")
    tab_alt = ramp("2a1018 6a3438 8c4e4a aa6c60 daa08c")
    button = ramp("240f1c 602a44 7e3e5a 9c5872 d08ca0")
    wood = ramp("2a1018 5a2830 7c3c40 9c5650 c88474")
    pink = ramp("8a3458 c05c80 e88ca8 fcb8c8 ffe4e8")
    bark = ramp("3a1c22 6a3a38 98604e")

    def behind(self, c, rng):
        branch(c, ((19, 268), (10, 150), (34, 12)), 11, 4, self.bark)
        branch(c, ((16, 200), (6, 170), (6, 140)), 4, 1, self.bark)
        branch(c, ((420, 24), (428, 60), (414, 96)), 4, 1, self.bark)
        # The trunk widens into roots that hold on to a small mound of earth and grass.
        for points, start, end in ((((16, 262), (13, 270), (5, 276)), 6, 2), (((21, 262), (26, 270), (35, 276)), 6, 2),
                                   (((18, 264), (18, 270), (19, 277)), 8, 4)):
            branch(c, points, start, end, self.bark)
        dark = self.pink[:2]
        foliage(c, rng, [(40, 16, 30, 14), (100, 14, 36, 9), (180, 15, 30, 7), (398, 20, 26, 14),
                         (340, 14, 32, 8), (10, 140, 9, 12), (414, 90, 11, 14), (404, 258, 20, 12),
                         (34, 262, 26, 10)], dark, .8)

    def panel(self, c, rng):
        planks(c, rng, PX, PY, PW, PH, ramp("381826 54283a 623044 70394e"), 13)
        self.border(c, rng, self.wood)
        self.inner_shadow(c, rgb("381826"))
        # Lacquered red crossbeam ends, as on a small shrine gate.
        r = self.red
        for x in (PX - 5, R - 9):
            for y in (PY - 1, B - 9):
                c.rect(x, y, 14, 10, r[0])
                c.rect(x + 1, y + 1, 12, 8, r[2])
                c.rect(x + 1, y + 1, 12, 1, r[4])
                c.rect(x + 1, y + 7, 12, 2, r[1])
                c.rect(x + 5, y + 3, 4, 3, self.gold[3])

    def front(self, c, rng):
        p = self.pink
        x, y, w, h = NOOK
        # Bonsai in a pot below the portrait.
        c.rect(x + 18, y + 26, 28, 8, rgb("1c1c34"))
        c.rect(x + 19, y + 27, 26, 2, rgb("7490b0"))
        c.rect(x + 21, y + 29, 22, 4, rgb("566c94"))
        c.rect(x + 21, y + 32, 22, 1, rgb("3c4a70"))
        branch(c, ((x + 32, y + 26), (x + 22, y + 18), (x + 36, y + 9)), 5, 2, self.bark)
        branch(c, ((x + 28, y + 18), (x + 40, y + 16), (x + 47, y + 13)), 2, 1, self.bark)
        foliage(c, rng, [(x + 34, y + 7, 13, 6), (x + 47, y + 12, 9, 4), (x + 20, y + 13, 8, 4)], p, .9)
        # Main branch across the top edge.
        branch(c, ((26, 34), (90, 6), (214, 20)), 7, 2, self.bark)
        branch(c, ((408, 14), (350, 10), (268, 20)), 6, 1, self.bark)
        branch(c, ((404, 268), (412, 236), (402, 196)), 4, 1, self.bark)
        foliage(c, rng, [(36, 18, 24, 11), (66, 14, 18, 7), (34, 40, 8, 12)], p)
        foliage(c, rng, [(118, 14, 20, 6), (146, 17, 14, 5)], p)
        foliage(c, rng, [(198, 18, 15, 5)], p)
        foliage(c, rng, [(398, 17, 22, 10), (370, 14, 16, 6), (404, 40, 7, 13)], p)
        foliage(c, rng, [(318, 15, 18, 5)], p)
        foliage(c, rng, [(402, 256, 18, 11), (380, 263, 18, 6), (403, 222, 6, 13)], p)
        foliage(c, rng, [(34, 258, 16, 9), (60, 264, 18, 5)], p)
        foliage(c, rng, [(PX - 4, 116, 5, 9), (R + 2, 148, 4, 9)], p)
        bloom = key("pPwy", "c05c80 fcb8c8 fff4f4 e8a040")
        pale = key("pPwy", "e88ca8 ffe4e8 ffffff f0b850")
        for i, (fx, fy) in enumerate(((22, 10), (38, 5), (52, 14), (30, 28), (72, 9), (112, 8), (132, 13), (194, 13),
                                      (316, 9), (366, 8), (386, 7), (402, 12), (396, 28), (392, 246), (406, 254),
                                      (376, 258), (24, 250), (40, 258), (62, 259), (400, 214), (32, 110))):
            c.stamp(S.SAKURA if i % 3 else S.SAKURA_SMALL, pale if i % 2 else bloom, fx, fy)
        c.stamp(S.LANTERN, key("krRyYdt", "2a0e1c a83048 e0584c f8a848 ffe08c 5a2830 f8c85c"), 409, 100)
        c.stamp(S.LANTERN, key("krRyYdt", "2a0e1c a83048 e0584c f8a848 ffe08c 5a2830 f8c85c"), 18, 52)
        petal = key("pP", "e88ca8 fcb8c8")
        scatter(c, rng, 16, (6, 90, 30, 160), S.PETALS, petal)
        scatter(c, rng, 18, (402, 120, 28, 130), S.PETALS, petal)
        scatter(c, rng, 22, (276, 152, 114, 18), S.PETALS, petal)
        scatter(c, rng, 14, (90, 252, 270, 20), S.PETALS, petal)
        scatter(c, rng, 12, (50, 146, 58, 8), S.PETALS, petal)
        self.mound(c, rng, petal)

    def mound(self, c, rng, petal):
        """Floating piece of ground below the cherry tree."""
        earth, moss = ramp("3a1c22 54282c 6e3a36"), ramp("3c5430 56783e 749a50 b0cc80")
        for row, (left, right) in enumerate(((2, 44), (3, 43), (5, 40), (9, 35), (14, 29))):
            c.rect(left, 277 + row, right - left, 1, earth[2 if row == 0 else 1 if row < 3 else 0])
        for px, py in ((9, 278), (17, 279), (26, 278), (33, 279), (21, 280)):
            c.rect(px, py, 2, 1, earth[2])
        grass(c, rng, 2, 14, 277, 2, 4, moss)
        grass(c, rng, 24, 43, 277, 2, 5, moss)
        c.rect(3, 277, 40, 1, moss[1])
        scatter(c, rng, 9, (4, 273, 36, 4), S.PETALS, petal)


ALL = [Plain(), Stone(), Forest(), Honey(), Night(), Blossom()]
