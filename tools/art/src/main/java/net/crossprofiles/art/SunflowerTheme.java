package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Garden fence that has disappeared behind sunflowers, with bees and a ladybird. */
final class SunflowerTheme extends Theme {

  static final int[] FENCE = ramp("3c2814 7c5a34 b0885c d4b084 f4dcb4");
  private static final int[] GREEN = ramp("16300c 28541a 408028 64a838 9ccc58");

  SunflowerTheme() {
    super("sunflower", "14200a");
    this.well = ramp("141c0c 1c2812 2a3a1a 304220 8ca040");
    this.darkWell = ramp("0e1408 151e0c 202c14 26341a d8ac30");
    this.header = ramp("28180a 6c4818 98682a bc8840 ecc884");
    this.gold = ramp("3a1c04 8c5004 c88008 f0a818 ffe474");
    this.fire = ramp("300e06 84300e b84c18 dc7030 ffb070");
    this.water = ramp("0c2430 285c70 3c8094 54a0b0 a4d8dc");
    this.green = ramp("12240a 305c18 488428 64a43c a8d470");
    this.tab = ramp("30200a a06408 cc880c f0b024 fff080");
    this.tabAlt = ramp("14240c 385c20 54803a 74a052 b8d890");
    this.button = ramp("1c2408 4c6018 6c8424 8ca438 ccdc80");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Plants.foliage(c, random, new int[] {GREEN[0], GREEN[1], GREEN[2]}, .85,
        blob(30, 44, 14, 28), blob(26, 100, 11, 30), blob(28, 150, 9, 26), blob(410, 44, 14, 28), blob(414, 100, 11, 30), blob(412, 150, 9, 26),
        blob(27, 236, 16, 33), blob(412, 236, 16, 33), blob(64, 19, 38, 8), blob(150, 16, 44, 5), blob(290, 16, 44, 5), blob(376, 19, 38, 8), blob(80, 265, 44, 9), blob(360, 265, 44, 9), blob(218, 268, 60, 5));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.planks(c, random, PX, PY, PW, PH, ramp("22300f 2e4018 3a4e20 465c28"), 13);
    border(c, random, FENCE);
    innerShadow(c, "141c0c");
    // Fence posts with pointed tops at the corners.
    for (int x : new int[] {PX - 1, R - 10}) {
      for (int i = 0; i < 6; i++) {
        c.rect(x + 5 - i, PY - 7 + i, i * 2 + 1, 1, FENCE[i < 2 ? 4 : 3]);
      }
      c.rect(x, PY - 1, 11, PH + 4, FENCE[0]);
      c.rect(x + 1, PY - 1, 9, PH + 3, FENCE[2]);
      c.rect(x + 1, PY - 1, 2, PH + 3, FENCE[4]);
      c.rect(x + 8, PY - 1, 2, PH + 3, FENCE[1]);
      for (int y = PY + 6; y < B; y += 23) {
        c.rect(x + 4, y, 1, 9, FENCE[1]);
        c.rect(x + 6, y + 11, 1, 7, FENCE[3]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    Plants.vine(c, random, 40, 70, 60, GREEN[1], GREEN, 3);
    Plants.vine(c, random, 398, 64, 66, GREEN[1], GREEN, 3);
    Plants.foliage(c, random, GREEN, blob(40, 22, 20, 8), blob(96, 20, 26, 5), blob(398, 22, 20, 8), blob(342, 20, 26, 5), blob(34, 48, 6, 18), blob(404, 48, 6, 18),
        blob(34, 254, 18, 14), blob(404, 254, 18, 14), blob(78, 263, 30, 6), blob(360, 263, 30, 6), blob(34, 214, 5, 20), blob(404, 214, 5, 20));
    double[][] leaves = {{58, 18, 160, 20, 6}, {70, 14, 20, 18, 5}, {112, 14, -160, 17, 5}, {126, 18, 10, 18, 5}, {26, 58, 110, 18, 6}, {22, 86, 70, 18, 6}, {30, 118, 120, 16, 5},
        {380, 18, 20, 20, 6}, {368, 14, 160, 18, 5}, {324, 14, -20, 17, 5}, {310, 18, 170, 18, 5}, {412, 58, 70, 18, 6}, {416, 86, 110, 18, 6}, {408, 118, 60, 16, 5},
        {22, 226, -120, 18, 6}, {20, 250, 150, 14, 6}, {54, 262, -20, 20, 6}, {92, 266, 170, 17, 5}, {416, 226, -60, 18, 6}, {418, 250, 30, 14, 6}, {384, 262, 200, 20, 6}, {346, 266, 10, 17, 5}, {196, 266, 175, 16, 5}, {240, 266, 5, 16, 5}};
    for (double[] at : leaves) {
      Blooms.leaf(c, at[0], at[1], at[2], at[3], at[4], Blooms.LEAF);
    }
    double[][] flowers = {{88, 13, 9, 10}, {118, 16, 7, 0}, {148, 14, 6, 20}, {58, 14, 10, 5}, {350, 13, 9, 14}, {320, 16, 7, 0}, {290, 14, 6, 12}, {380, 14, 10, 8}, {218, 13, 7, 4},
        {17, 78, 9, 0}, {26, 104, 8, 14}, {15, 124, 7, 6}, {421, 78, 9, 0}, {412, 104, 8, 14}, {422, 124, 7, 6}, {28, 26, 17, 6}, {30, 54, 11, 12}, {411, 26, 17, 0}, {409, 54, 11, 4},
        {17, 218, 9, 8}, {30, 200, 7, 0}, {420, 218, 9, 8}, {408, 200, 7, 0}, {56, 262, 12, 10}, {82, 268, 9, 0}, {108, 266, 7, 12}, {382, 262, 12, 10}, {356, 268, 9, 0}, {330, 266, 7, 12}, {25, 244, 17, 2}, {413, 244, 17, 9}, {218, 266, 9, 6}, {196, 270, 6, 0}, {241, 270, 6, 9}, {28, 268, 9, 4}, {410, 268, 9, 4}};
    for (double[] at : flowers) {
      Blooms.sunflower(c, at[0], at[1], at[2], at[3]);
    }
    this.visitors(c);
    this.nook(c, random);
  }

  private void visitors(Canvas c) {
    Map<Character, Integer> bee = key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff");
    c.stamp(Sprites.BEE, bee, 182, 5);
    c.stamp(Sprites.BEE, bee, 252, 7, true);
    c.stamp(Sprites.BEE, bee, 8, 160, true);
    c.stamp(Sprites.BEE, bee, 416, 166);
    FrameParts.dots(c, "fff8d0", new int[][] {{178, 10}, {174, 12}, {170, 11}, {268, 11}, {272, 13}, {22, 168}, {24, 172}, {412, 172}, {409, 176}});
  }

  /** Watering can and a small pot below the portrait. */
  private void nook(Canvas c, ArtRandom random) {
    int x = NOOK.x();
    int y = NOOK.y();
    Plants.grass(c, random, x + 1, x + 62, y + 15, 2, 5, GREEN);
    String can = """
        .......kkkk.........
        ......k....k........
        .kk..kkkkkkkk.......
        kTTk.kttTTTdk.kk....
        .kTTkkttTTTdkk..k...
        ..kTTkttTTTdk...k...
        ...kTTttTTTdk..k....
        ....kkttTTTdkkk.....
        .....kttTTTdk.......
        .....kdddddDk.......
        .....kkkkkkkk.......
        """;
    c.stamp(can, key("ktTdD", "0c2028 a8e0e4 58a8b4 34788c 24586c"), x + 6, y + 4);
    FrameParts.dots(c, "a4e4f4", new int[][] {{x + 3, y + 9}, {x + 5, y + 11}, {x + 2, y + 12}});
    c.rect(x + 42, y + 11, 11, 5, rgb("5c2410"));
    c.rect(x + 43, y + 12, 9, 3, rgb("c06838"));
    c.rect(x + 43, y + 12, 9, 1, rgb("e8986c"));
    Blooms.leaf(c, x + 47, y + 11, -150, 8, 3, Blooms.LEAF);
    Blooms.leaf(c, x + 48, y + 11, -30, 8, 3, Blooms.LEAF);
    Blooms.sunflower(c, x + 47, y + 5, 6, 0);
  }
}
