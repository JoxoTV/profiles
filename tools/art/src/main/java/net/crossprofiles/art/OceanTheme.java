package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Coral reef that has grown over an old temple, with fish, jellyfish, a turtle, and a shell with a pearl. */
final class OceanTheme extends Theme {

  static final int[] PRISMARINE = ramp("0c2428 1c4c4e 2f7470 4c9c90 98dcc4");
  private static final int[] ALGAE = ramp("0c3c3c 14605c 249080 50c49c a4f0c0");
  private static final int[] SOFT = ramp("7c1c50 b83878 e8649c ff9cc0 ffd4e4");
  private static final int[] SUN = ramp("8c2c08 c8501c f47c34 ffac60 ffdcac");

  static final String FISH = """
      ....kkkk....k.
      ..kkOWOOkk.kOk
      .kOOOWOOOOkOok
      kOWkOWOOOWOOok
      kOOkOWOOOWOook
      .kOOOWOOookOok
      ..kkoWookk.kok
      ....kkkk....k.
      """;

  static final String JELLY = """
      ....kkkkk....
      ..kkPwwPPkk..
      .kPwwPPPPPpk.
      kPwPPPPPPPppk
      kPwPPpPPpPppk
      kPPPPPPPPPppk
      kpkpPkpPkpPpk
      .k.kpk.kPkkk.
      ...kPk.kpk...
      ..kPk..kPk...
      ..kpk.kPk....
      ...kPkkpk....
      ....k..kPk...
      ........k....
      """;

  private static final String TURTLE = """
      ......kkkkkk......
      ....kkgGgGgGkk....
      ...kgGkGGkGGkgk...
      ..kgGkgGGkgGGkgkkk
      .kkkGGkgkkgGkGkbBk
      kbBbkkkkkkkkkkbBwk
      kbbbBbbbbbbbbbbbbk
      .kkbbkkkkkkkbbkkk.
      ..kbbk....kkbbk...
      ..kkk......kkk....
      """;

  private static final String SHELL = """
      ....kkkkkkkk....
      ..kkpPwPpPwPkk..
      .kpPwPpPwPpPwPk.
      kpPwPpPwPpPwPpPk
      kPwPpPwPpPwPpPpk
      .kpPpPpPpPpPppk.
      ..kkkkkkkkkkkk..
      ..kddddWWddddk..
      .kkdddWwWwdddkk.
      kpPkkkwwwwkkkPpk
      .kpPpPpPpPpPppk.
      ..kkppPpPpPpkk..
      ....kkkkkkkk....
      """;

  static final String STARFISH = """
      .....kk.....
      ....kOok....
      ....kOok....
      kkkkOOookkkk
      kOOOOyOOoook
      .kOOyOOyOok.
      ..kOOOOOok..
      ..kOOooOok..
      .kOOokkOook.
      .kook..kook.
      ..kk....kk..
      """;

  static final String BUBBLE = """
      .bbb.
      bW..b
      b...b
      b..wb
      .bbb.
      """;

  OceanTheme() {
    super("ocean", "061418");
    this.well = ramp("08181c 0c2228 143238 1a3e44 5cb0a4");
    this.darkWell = ramp("05100f 081a1e 0e262c 143036 5cb0a4");
    this.header = ramp("08181c 1a4648 2a6462 3c827c 8cd0bc");
    this.gold = ramp("2a2010 74541c a07c28 c8a03c fce488");
    this.fire = ramp("2a0c10 7c2824 b04430 dc6c44 ffb488");
    this.water = ramp("081c30 184c7c 2868a0 3c88c4 94d0f8");
    this.green = ramp("0a2414 1c5830 30783c 4c9c4c 9cd87c");
    this.red = ramp("200a12 641c2c 943244 c0505c f49490");
    this.closeMark = rgb("f0fff8");
    this.tab = ramp("08202c 1c5474 2c7498 4094b8 98dcf0");
    this.tabAlt = ramp("1c1408 5c4824 806838 a4884c dcc888");
    this.button = ramp("081a1e 1e4c50 306866 44847e 88c4b4");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    int[] far = ramp("0a2c34 104448 185c58");
    Plants.foliage(c, random, far, .8, blob(58, 19, 26, 11), blob(150, 17, 30, 8), blob(270, 16, 36, 8), blob(376, 19, 30, 12),
        blob(35, 86, 10, 30), blob(403, 96, 10, 32), blob(34, 206, 10, 28), blob(404, 206, 10, 28), blob(60, 263, 30, 10), blob(380, 263, 30, 10), blob(220, 264, 70, 6));
    Reef.blades(c, 18, 276, 128, Reef.WEED, -.05, .05, -.02, .08);
    Reef.blades(c, 30, 276, 84, Reef.WEED, -.06, .04);
    Reef.blades(c, 420, 276, 142, Reef.WEED, .05, -.05, .02, -.08);
    Reef.blades(c, 408, 276, 90, Reef.WEED, -.04, .06);
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.bricks(c, random, PX, PY, PW, PH, ramp("0c2024 16363a 1e474a 2a5c5c"), 22, 11);
    border(c, random, PRISMARINE);
    innerShadow(c, "0a1c20");
    for (int x : new int[] {PX - 3, R - 13}) {
      for (int y : new int[] {PY - 3, B - 13}) {
        FrameParts.block(c, x, y, 16, 16, PRISMARINE);
        lantern(c, x + 3, y + 3);
      }
    }
  }

  /** Lamp that glows in the water. */
  static void lantern(Canvas c, int x, int y) {
    c.rect(x, y, 10, 10, rgb("4c8c8c"));
    c.rect(x + 1, y + 1, 8, 8, rgb("a8dcd4"));
    c.rect(x + 2, y + 2, 6, 6, rgb("e4fcf4"));
    c.rect(x + 3, y + 3, 4, 4, rgb("ffffff"));
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    for (int[] vine : new int[][] {{78, 12}, {96, 18}, {164, 10}, {182, 14}, {296, 13}, {316, 9}, {342, 16}, {360, 11}}) {
      Plants.vine(c, random, vine[0], PY + 4, vine[1], ALGAE[1], ALGAE, 2);
    }
    // Soft corals cover the corners like leaves cover a tree.
    Plants.foliage(c, random, ALGAE, blob(84, 17, 18, 6), blob(174, 17, 20, 5), blob(306, 17, 20, 5), blob(352, 17, 17, 6));
    Plants.foliage(c, random, SOFT, blob(44, 19, 22, 10), blob(72, 16, 13, 5), blob(36, 40, 7, 13));
    Plants.foliage(c, random, SUN, blob(394, 19, 22, 10), blob(366, 16, 13, 5), blob(402, 42, 7, 14));
    Plants.foliage(c, random, SUN, .9, blob(PX - 1, 134, 5, 13));
    Plants.foliage(c, random, ALGAE, .9, blob(PX - 1, 158, 5, 13), blob(R, 104, 5, 14), blob(200, B, 26, 4), blob(256, B, 22, 4));
    Plants.foliage(c, random, SOFT, .9, blob(R + 1, 128, 5, 14));
    for (int[] heap : new int[][] {{34, 280, 34, 11}, {92, 280, 40, 7}, {404, 280, 34, 11}, {346, 280, 40, 7}}) {
      FrameParts.heap(c, heap[0], heap[1], heap[2], heap[3], heap[0], ramp("8c7444 b89c60 dcc48c f4e4b4"));
    }
    Reef.fan(c, 20, 272, 46, 1, Reef.VIOLET);
    Reef.tubes(c, 50, 272, 28, Reef.GOLD);
    Reef.brain(c, 82, 275, 13, Reef.PINK);
    Reef.arms(c, 108, 275, 17, Reef.BLUE);
    Reef.fan(c, 418, 272, 46, -1, Reef.PINK);
    Reef.tubes(c, 388, 272, 28, Reef.ORANGE);
    Reef.brain(c, 356, 275, 13, Reef.WEED);
    Reef.arms(c, 330, 275, 17, Reef.VIOLET);
    Map<Character, Integer> clown = key("kOoW", "3a1408 ff9438 d85c14 fff4e8");
    Map<Character, Integer> tang = key("kOoW", "0c2440 58b4f8 2c78cc ffe458");
    c.stamp(FISH, clown, 6, 62);
    c.stamp(FISH, tang, 3, 112, true);
    c.stamp(FISH, clown, 420, 172, true);
    c.stamp(FISH, tang, 418, 58);
    c.stamp(JELLY, key("kPwp", "3c1c5c d48cf0 fcecff 9450c4"), 417, 88);
    c.stamp(TURTLE, key("kgGbBw", "0c2418 2c7c3c 6cc054 5ca47c a4dcb0 ffffff"), 210, 3);
    c.stamp(STARFISH, key("kOoy", "5c1c10 ff8c5c d8542c ffd8a8"), 150, B - 9);
    c.stamp(STARFISH, key("kOoy", "4c1040 f07cc4 b83c8c ffd4f0"), 284, B - 9);
    Map<Character, Integer> bubble = key("bWw", "5cb4cc ffffff c8f0f8");
    for (int[] at : new int[][] {{8, 46}, {22, 90}, {4, 136}, {426, 34}, {420, 146}, {431, 196}, {130, 4}, {250, 3}, {270, 8}, {336, 2}}) {
      c.stamp(BUBBLE, bubble, at[0], at[1]);
    }
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    FrameParts.layer(c, x, x + 64, floor - 1, 2, 5, ramp("a88c54 dcc48c f4e4b4"));
    c.stamp(SHELL, key("kpPwdW", "4c1c3c d87ca0 f4a4c0 ffd4e0 8c3c60 ffffff"), x + 24, floor - 14);
    Reef.tubes(c, x + 11, floor - 1, 12, Reef.ORANGE);
    Reef.arms(c, x + 53, floor - 1, 12, Reef.VIOLET);
  }
}
