package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Warm oak with dripping honey, bee hives, and wildflowers. */
final class HoneyTheme extends Theme {

  private static final int[] WOOD = ramp("33170b 6b351a 8f4c25 b06a34 d8984e");
  private static final int[] HONEY = ramp("a85a0c e08c18 f8b42c ffd85c fff4b8");
  private static final int[] BRASS = ramp("3a1c06 9a5a10 d08a1c f0b030 ffe07a");
  private static final int[] MEADOW = ramp("38501c 527024 74922f 9cb844");

  HoneyTheme() {
    super("honey_oak", "26120a");
    this.well = ramp("2a140c 361c11 512c1b 5a3320 a8703a");
    this.darkWell = ramp("1e0e08 26130b 3a1e12 422416 e0a23a");
    this.header = ramp("2c1409 6e3618 934d22 b4682e e0a050");
    this.gold = ramp("3a1c06 7c4408 a86810 c8841c ffd860");
    this.fire = ramp("341006 8a3410 bc5418 dc7428 f8ae58");
    this.water = ramp("14241e 2c5446 427460 5a947a 98c8a0");
    this.green = ramp("16240c 385018 527422 70962e aac850");
    this.tab = ramp("3a1c06 8a4e12 b8741c d8952c f8c85c");
    this.tabAlt = ramp("2c1409 6a3a1c 8c5428 aa703a d8a468");
    this.button = ramp("26120a 6a381a 8c5024 aa6a32 d89c58");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Plants.foliage(c, random, ramp("38501c 527024 74922f"), .8,
        blob(24, 248, 13, 14), blob(414, 248, 13, 14), blob(46, 265, 26, 8), blob(392, 265, 26, 8));
    // Brackets that carry the hives.
    int[][] brackets = {{6, PX}, {R, 432}};
    for (int[] bracket : brackets) {
      int width = bracket[1] - bracket[0];
      c.rect(bracket[0], 130, width, 4, WOOD[2]);
      c.rect(bracket[0], 130, width, 1, WOOD[4]);
      c.rect(bracket[0], 133, width, 1, WOOD[1]);
    }
    for (int i = 0; i < 16; i++) {
      c.rect(PX - 1 - i, 134 + 15 - i, 3, 3, WOOD[1]);
      c.rect(R - 2 + i, 134 + 15 - i, 3, 3, WOOD[1]);
    }
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.planks(c, random, PX, PY, PW, PH, ramp("40200f 613419 734022 824b2a"), 13);
    border(c, random, WOOD);
    innerShadow(c, "40200f");
    // Sleeves around the corners, like the brass on a shop sign.
    for (int x : new int[] {PX - 2, R - 12}) {
      for (int y : new int[] {PY - 2, B - 12}) {
        c.rect(x, y, 14, 14, BRASS[0]);
        c.rect(x + 1, y + 1, 12, 12, BRASS[2]);
        c.rect(x + 1, y + 1, 11, 1, BRASS[4]);
        c.rect(x + 1, y + 1, 1, 11, BRASS[4]);
        c.rect(x + 2, y + 12, 11, 1, BRASS[1]);
        c.rect(x + 12, y + 2, 1, 11, BRASS[1]);
        c.rect(x + 5, y + 5, 4, 4, BRASS[1]);
        c.rect(x + 5, y + 5, 3, 3, BRASS[3]);
      }
    }
    for (int x : new int[] {128, 304}) {
      for (int y : new int[] {PY, B - 8}) {
        c.rect(x, y - 1, 7, 10, BRASS[0]);
        c.rect(x + 1, y, 5, 8, BRASS[3]);
        c.rect(x + 1, y, 1, 8, BRASS[4]);
        c.rect(x + 5, y, 1, 8, BRASS[1]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    Map<Character, Integer> hive = key("kKbBdyYa", "2c1409 2c1409 c98a3a e8b85c 5a2e14 c98a3a eab458 9a6226");
    c.stamp(Sprites.HIVE, hive, 8, 111);
    c.stamp(Sprites.HIVE, hive, 404, 111, true);
    int x = NOOK.x();
    int y = NOOK.y();
    comb(c, x + 2, y, new int[][] {{1, 0}, {0, 1}, {1, 1}, {2, 1}});
    c.stamp(Sprites.HONEY_JAR_SMALL,
        key("kRwGLHhdcay", "2c1409 d8483a fff0d8 ffe9b0 fffdf0 fbb52c dd8a18 b8640e fbeccb e0901c a85a14"), x + 42, y);
    drips(c, 50, PY - 1, 5, 9, 4, 3, 6, 3);
    drips(c, 186, PY - 1, 3, 6, 10, 5, 3, 7, 4, 3);
    drips(c, 336, PY - 1, 3, 5, 3, 8, 4);
    drips(c, R - 9, 36, 16, 9);
    drips(c, PX - 1, 60, 18);
    comb(c, 12, 34, new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}});
    comb(c, 400, 176, new int[][] {{0, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}});
    int[][] corners = {{40, -1}, {398, 1}};
    for (int[] corner : corners) {
      int middle = corner[0];
      Plants.foliage(c, random, MEADOW, blob(middle + corner[1] * 4, 254, 16, 9), blob(middle - corner[1] * 14, 262, 16, 5));
      Plants.grass(c, random, middle - 24, middle + 24, 273, 6, 9, MEADOW);
    }
    Plants.foliage(c, random, MEADOW, blob(PX, 204, 4, 13), blob(R, 82, 4, 13));
    this.flowers(c);
    this.bees(c);
  }

  /** Honeycomb cells. Every cell has its column and row. */
  private static void comb(Canvas c, int left, int top, int[][] cells) {
    int[] rim = {3, 1, 0, 0, 0, 0, 0, 1, 3};
    int[] inside = {3, 2, 1, 1, 1, 2, 3};
    for (int[] cell : cells) {
      int x = left + cell[0] * 9 + cell[1] % 2 * 4;
      int y = top + cell[1] * 7;
      for (int i = 0; i < rim.length; i++) {
        c.rect(x + rim[i], y + i, 10 - rim[i] * 2, 1, HONEY[0]);
      }
      for (int i = 0; i < inside.length; i++) {
        c.rect(x + inside[i], y + 1 + i, 10 - inside[i] * 2, 1, HONEY[i > 3 ? 1 : 2]);
      }
      c.rect(x + 3, y + 2, 3, 1, HONEY[3]);
    }
  }

  /** Honey that runs over an edge, with one drop for every length. */
  private static void drips(Canvas c, int left, int y, int... lengths) {
    int width = 5;
    int total = lengths.length * width;
    c.rect(left, y - 2, total, 5, HONEY[2]);
    c.rect(left + 1, y - 3, total - 2, 1, HONEY[3]);
    for (int i = 0; i < lengths.length; i++) {
      int x = left + i * width;
      int length = lengths[i];
      c.rect(x, y + 2, width, Math.max(1, length - 1), HONEY[2]);
      c.rect(x + 1, y + 1 + length, width - 2, 1, HONEY[2]);
      c.rect(x + width - 1, y + 2, 1, Math.max(1, length - 1), HONEY[1]);
      c.rect(x + 1, y + 2 + length, width - 2, 1, HONEY[0]);
      c.px(x, y + 1 + length, HONEY[0]);
      c.px(x + width - 1, y + 1 + length, HONEY[0]);
      if (length > 4) {
        c.rect(x + 1, y, 1, length - 1, HONEY[4]);
        c.rect(x + 2, y + length - 1, 1, 1, HONEY[3]);
      }
    }
    c.rect(left + 2, y - 2, Math.max(2, total / 3), 1, HONEY[4]);
  }

  private void flowers(Canvas c) {
    Map<Character, Integer> golden = key("pPyY", "c0700c ffc83c 8a3c10 c86a20");
    Map<Character, Integer> white = key("pPyY", "d8b890 fff6e0 d08a1c f8c85c");
    c.stamp(Sprites.BIG_FLOWER, golden, 30, 246);
    c.stamp(Sprites.BIG_FLOWER, white, 46, 254);
    c.stamp(Sprites.BIG_FLOWER, white, 17, 255);
    c.stamp(Sprites.BIG_FLOWER, golden, 397, 246);
    c.stamp(Sprites.BIG_FLOWER, white, 381, 254);
    c.stamp(Sprites.BIG_FLOWER, white, 411, 255);
    int[][] daisies = {{34, 196}, {39, 209}, {396, 74}, {400, 88}, {66, 258}, {366, 258}, {24, 236}, {410, 236}};
    for (int[] at : daisies) {
      c.stamp(Sprites.DAISY, key("wyY", "fff2d4 d08a1c ffd85c"), at[0], at[1]);
    }
  }

  private void bees(Canvas c) {
    Map<Character, Integer> bee = key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff");
    c.stamp(Sprites.BEE, bee, 14, 92);
    c.stamp(Sprites.BEE, bee, 404, 60, true);
    c.stamp(Sprites.BEE, bee, 262, 5, true);
    c.stamp(Sprites.BEE, bee, 8, 172, true);
    c.stamp(Sprites.BEE, bee, 412, 152);
    int[][] trail = {{29, 98}, {33, 101}, {36, 105}, {256, 9}, {252, 7}, {247, 8}};
    for (int[] at : trail) {
      c.px(at[0], at[1], rgb("fff2d4"));
    }
  }
}
