package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Oasis: sandstone between two palms, agaves with flowers, clay jars, turquoise tiles, and a camel at the water. */
final class DesertTheme extends Theme {

  static final int[] SANDSTONE = ramp("4c3014 8c642c c09850 e0bc78 fce8b4");
  static final int[] SAND = ramp("a8743c d09c58 ecc484 fce4b0");
  private static final int[] GOLD = ramp("4a2c08 a8700c e8ac20 ffd850 fff8b8");
  private static final int[] TURQUOISE = ramp("0c3438 1c6c70 2ca09c 68d0c0 b8f4e4");
  private static final int[] SCRUB = ramp("4c5c14 6c801c 94a82c bccc48 e4ec84");
  private static final int DARK = rgb("2a1808");

  static final String BLOSSOM = """
      ..pp.pp..
      .pPPpPPp.
      .pPwPwPp.
      ppPPyPPpp
      pPwyYywPp
      .pPPyPPp.
      ..pp.pp..
      """;

  private static final Map<Character, Integer> PINK = key("pPwyY", "b82c64 f46c9c ffc4d8 e8a014 ffe468");
  private static final Map<Character, Integer> ORANGE = key("pPwyY", "c84c10 ff9c3c ffdca0 b85c10 fff0a0");

  private static final String CAMEL = """
      ....................kkk...
      ........kk....kk...kbbBkk.
      .......kbBk..kbBk..kbkbbBk
      ......kbbBBkkbbBBk.kbbbbdk
      .....kbbbbBBrrbBBBkkbbkkk.
      ....kbbbbbyrrryBBBBbbdk...
      ....kbbbbbryyyrbbbbbbdk...
      ....kbbbbbbrrrbbbbbbdk....
      ...kdkbbbbbbbbbbbbbdk.....
      ...kdkbbdddddddddbbk......
      ....k.kbdk.....kkbdk......
      ......kbdk......kbdk......
      ......kbdk......kbdk......
      ......kddkk.....kddkk.....
      ......kkkkk.....kkkkk.....
      """;

  DesertTheme() {
    super("desert", "2a1808");
    this.well = ramp("241404 301c0c 4a3018 573a1e d0a860");
    this.darkWell = ramp("1a0e06 24150a 382310 422a14 e8b83c");
    this.header = ramp("2a1808 7c5424 a47434 c4944c f8d898");
    this.gold = ramp("3a2006 8c5c08 b8800c dca81c ffe470");
    this.fire = ramp("300c04 8c3410 bc5018 dc7430 ffb470");
    this.water = ramp("0a2628 1a5c5c 2a7e78 40a094 98dcc8");
    this.green = ramp("16260c 3a5c1c 547c28 749c38 b4d060");
    this.red = ramp("280a06 6c2014 9c3420 c85034 f89c6c");
    this.closeMark = rgb("fff4d0");
    this.tab = ramp("0c2c30 206468 308884 48a89c a0e0cc");
    this.tabAlt = ramp("2a1808 74502c 966c3c b88c54 e8c490");
    this.button = ramp("241406 6c481c 8c6028 ac7c38 e0b468");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Plants.foliage(c, random, new int[] {SCRUB[0], SCRUB[1]}, .8, blob(34, 262, 30, 10), blob(404, 262, 30, 10), blob(82, 264, 22, 6), blob(356, 264, 22, 6),
        blob(PX - 1, 176, 8, 16), blob(R + 1, 128, 8, 16));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.bricks(c, random, PX, PY, PW, PH, ramp("4a3016 65441f 7a5529 946c38"), 26, 13);
    border(c, random, SANDSTONE);
    innerShadow(c, "3c2610");
    // Tiles in the middle of the upper and the lower beam.
    for (int middle : new int[] {128, 219, 310}) {
      for (int y : new int[] {PY + 2, B - 7}) {
        for (int i = -3; i <= 3; i++) {
          c.rect(middle + i * 5 - 2, y, 4, 4, i % 2 == 0 ? TURQUOISE[1] : GOLD[1]);
          c.rect(middle + i * 5 - 2, y, 3, 3, i % 2 == 0 ? TURQUOISE[3] : GOLD[3]);
        }
      }
    }
    for (int x : new int[] {PX - 3, R - 13}) {
      for (int y : new int[] {PY - 3, B - 13}) {
        FrameParts.block(c, x, y, 16, 16, SANDSTONE);
        FrameParts.block(c, x + 3, y + 3, 10, 10, GOLD);
        c.rect(x + 6, y + 6, 4, 4, TURQUOISE[0]);
        c.rect(x + 6, y + 6, 3, 3, TURQUOISE[3]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    for (int[] heap : new int[][] {{30, 280, 30, 14}, {80, 280, 40, 9}, {150, 279, 34, 5}, {408, 280, 30, 14}, {358, 280, 40, 9}, {288, 279, 34, 5}}) {
      FrameParts.heap(c, heap[0], heap[1], heap[2], heap[3], heap[0], SAND);
    }
    // Two palms hold the frame between them.
    Decoration.outlined(c, DARK, layer -> Monuments.palm(layer, 12, 270, 236, 26, 66));
    Decoration.outlined(c, DARK, layer -> Monuments.palm(layer, 428, 270, 164, -18, 54));
    Plants.foliage(c, random, SCRUB, blob(20, 266, 14, 6), blob(62, 266, 13, 5), blob(420, 266, 14, 6), blob(376, 266, 13, 5));
    Plants.foliage(c, random, SCRUB, .9, blob(PX, 178, 4, 11), blob(R, 214, 4, 12), blob(206, B, 16, 4), blob(262, PY - 1, 17, 4), blob(R - 8, PY - 1, 16, 5));
    Plants.grass(c, random, 4, 98, 273, 4, 8, SCRUB);
    Plants.grass(c, random, 340, 434, 273, 4, 8, SCRUB);
    agave(c, 50, 270, 24, true);
    agave(c, 82, 273, 15, false);
    agave(c, 390, 270, 24, true);
    agave(c, 356, 273, 15, false);
    jar(c, 106, 275, 15);
    jar(c, 119, 276, 10);
    jar(c, 332, 275, 15);
    for (int[] at : new int[][] {{30, 172}, {200, 256}, {256, 11}, {398, 208}, {386, 8}, {12, 258}, {416, 260}}) {
      c.stamp(BLOSSOM, at[0] % 4 == 0 ? PINK : ORANGE, at[0], at[1]);
    }
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    FrameParts.layer(c, x, x + 64, floor - 1, 2, 8, ramp("b88448 e0b46c fce4b0"));
    c.stamp(CAMEL, key("kbBdry", "3a2008 d09850 f0c480 9c6428 c03c2c ffd454"), x + 2, floor - 15);
    Decoration.outlined(c, DARK, layer -> Monuments.palm(layer, x + 47, floor, 11, 2, 17));
    c.rect(x + 34, floor - 2, 11, 2, TURQUOISE[2]);
    c.rect(x + 36, floor - 2, 5, 1, TURQUOISE[4]);
  }

  /** Agave: a rosette of thick pointed leaves. The big ones have a high stalk with flowers. */
  static void agave(Canvas c, int x, int ground, int size, boolean blooms) {
    if (blooms) {
      Decoration.outlined(c, DARK, layer -> {
        layer.rect(x, ground - size * 2, 2, size * 2 - 3, SCRUB[2]);
        layer.rect(x, ground - size * 2, 1, size * 2 - 3, SCRUB[3]);
      });
      for (int i = 0; i < 5; i++) {
        int side = i % 2 == 0 ? -1 : 1;
        c.stamp(BLOSSOM, i % 2 == 0 ? ORANGE : PINK, x - 4 + side * (i == 0 ? 0 : 5), ground - size * 2 - 5 + i * 5);
      }
    }
    int[] leaf = {rgb("1c5048"), rgb("38846c"), rgb("6cb890"), rgb("b4ecc0")};
    for (double[] blade : new double[][] {{-160, .8}, {-20, .8}, {-138, .98}, {-42, .98}, {-116, 1.05}, {-64, 1.05}, {-90, 1.12}}) {
      Decoration.outlined(c, rgb("0c2c24"), layer -> Decoration.leaf(layer, x, ground, blade[0], size * blade[1], size * .17 + .8, leaf, Decoration.LeafShape.SLIM));
    }
  }

  /** Clay jar with a painted band. */
  static void jar(Canvas c, int x, int ground, int size) {
    int[] clay = ramp("7c3418 b45c2c dc8848 fcbc7c");
    Decoration.outlined(c, DARK, layer -> {
      Shape.smooth(layer, Shape.ellipse(x, ground - size * .42, size * .4, size * .42), clay, (px, py) -> 1.8 - (px - x) * 2.2 / size);
      layer.rect(x - size / 6, ground - size, size / 3 + 1, size / 4, clay[1]);
      layer.rect(x - size / 4, ground - size - 1, size / 2 + 1, 2, clay[3]);
      for (int px = x - size / 2; px <= x + size / 2; px++) {
        int y = ground - size / 2;
        if (layer.filled(px, y)) {
          layer.px(px, y, Math.floorMod(px, 3) == 0 ? GOLD[4] : TURQUOISE[2]);
          layer.px(px, y + 1, TURQUOISE[1]);
        }
      }
    });
  }
}
