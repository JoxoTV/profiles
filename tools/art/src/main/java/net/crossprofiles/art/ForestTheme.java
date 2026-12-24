package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Wooden frame full of leaves, vines, mushrooms, and flowers. */
final class ForestTheme extends Theme {

  private static final int[] LEAVES = ramp("1f3a17 2f5a1f 4a7f28 74a834 a9cf4c");
  private static final int[] BARK = ramp("33210f 6b4c2c 93703f b8935a dcbd84");

  ForestTheme() {
    super("mossy_forest", "16210f");
    this.well = ramp("1b130d 231a12 32271d 3a2e22 7a6248");
    this.darkWell = ramp("140e09 19120c 241b13 2a2017 7a6248");
    this.header = ramp("22170d 4c3620 6b4d2e 87643c b8925c");
    this.gold = ramp("2a1c08 6e4c14 9c7420 c0962f ecc961");
    this.fire = ramp("2c1408 703414 9c5220 c06f2f eca361");
    this.water = ramp("10221f 24504a 377068 4b8c7c 86c2a0");
    this.tab = ramp("14220d 2c4a1a 41682a 5a863a 94b956");
    this.tabAlt = ramp("241707 543a18 755426 95703a c6a062");
    this.button = ramp("171008 3a2b1b 53402a 6a543a 957c58");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    int[] far = ramp("1b3216 24451b 356021");
    Plants.foliage(c, random, far, .8,
        blob(60, 20, 26, 13), blob(150, 17, 34, 11), blob(262, 16, 40, 11), blob(372, 19, 32, 14),
        blob(36, 80, 11, 32), blob(402, 92, 11, 36), blob(34, 200, 10, 28), blob(404, 214, 10, 30),
        blob(60, 262, 28, 11), blob(380, 262, 30, 12), blob(220, 264, 60, 6));
    Plants.foliage(c, random, far, .8, blob(130, 264, 34, 6), blob(300, 264, 34, 6));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.dirt(c, random, PX, PY, PW, PH, ramp("4b3a2b 574534 614e3b"), ramp("3b2d21 84705a a08a70"));
    border(c, random, BARK);
    innerShadow(c, "33261a");
    for (int x : new int[] {PX - 2, R - 10}) {
      for (int y : new int[] {PY - 2, B - 10}) {
        c.rect(x, y, 12, 12, BARK[0]);
        c.rect(x + 1, y + 1, 10, 10, BARK[2]);
        c.rect(x + 3, y + 3, 6, 6, BARK[1]);
        c.rect(x + 4, y + 4, 4, 4, BARK[3]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    this.mushrooms(c, random);
    this.hangingLoops(c);
    int[][] vines = {{36, 74}, {40, 46}, {403, 88}, {399, 52}, {408, 40}, {31, 34}};
    for (int[] vine : vines) {
      Plants.vine(c, random, vine[0], PY + 4, vine[1], LEAVES[1], LEAVES, 3);
    }
    Plants.foliage(c, random, LEAVES, blob(48, 18, 22, 10), blob(80, 17, 16, 6), blob(40, 34, 7, 12));
    Plants.foliage(c, random, LEAVES, blob(208, 17, 24, 6), blob(236, 18, 18, 7), blob(176, 18, 13, 5));
    Plants.foliage(c, random, LEAVES, blob(386, 18, 24, 11), blob(352, 17, 16, 6), blob(400, 38, 7, 14));
    Plants.foliage(c, random, LEAVES, 1.1, blob(PX - 1, 140, 5, 17), blob(R, 156, 5, 20));
    Plants.foliage(c, random, LEAVES, blob(48, 260, 22, 9), blob(38, 244, 7, 12), blob(84, 263, 16, 5));
    Plants.foliage(c, random, LEAVES, blob(390, 260, 22, 9), blob(401, 242, 7, 13), blob(350, 263, 18, 5));
    Plants.foliage(c, random, LEAVES, .9, blob(200, 262, 20, 4), blob(262, 262, 15, 3));
    Plants.grass(c, random, 46, 158, B + 2, 5, 9, LEAVES);
    Plants.grass(c, random, 276, 392, B + 2, 5, 9, LEAVES);
    this.flowers(c);
    this.waterDrops(c, random);
    c.stamp(Sprites.BOOK, key("gGkw", "2c7a38 58b060 123a1a e8ead8"), 308, 155);
  }

  /** Scene below the portrait. */
  private void mushrooms(Canvas c, ArtRandom random) {
    int x = NOOK.x();
    int y = NOOK.y();
    int floor = y + NOOK.h();
    int[] dark = ramp("1f3a17 2f5a1f 4a7f28 74a834");
    Plants.foliage(c, random, dark, .8, blob(x + 10, floor - 1, 10, 4), blob(x + 52, floor - 1, 12, 4));
    c.stamp(Sprites.FERN, key("gG", "2f5a1f 74a834"), x + 50, y + 1);
    Map<Character, Integer> mushroom = key("rRdwsS", "4a1512 c04a34 8c2c28 f6e2c4 7a5f46 e3cba4");
    c.stamp(Sprites.MUSHROOM_BIG, mushroom, x + 20, y);
    c.stamp(Sprites.MUSHROOM_SMALL, mushroom, x + 9, y + 7);
    c.stamp(Sprites.MUSHROOM_SMALL, mushroom, x + 38, y + 7, true);
    Plants.grass(c, random, x + 4, x + 60, floor, 3, 4, ramp("2f5a1f 4a7f28 74a834 a9cf4c"));
  }

  private void hangingLoops(Canvas c) {
    int[][] loops = {{44, 92, 13}, {300, 352, 12}, {168, 226, 8}};
    for (int[] loop : loops) {
      int width = loop[1] - loop[0];
      for (int i = 0; i < width; i++) {
        double t = (double) i / width * 2 - 1;
        int y = PY + 6 + (int) Math.rint((1 - t * t) * loop[2]);
        c.px(loop[0] + i, y, LEAVES[0]);
        if (i % 6 == 3) {
          c.rect(loop[0] + i, y + 1, 2, 2, LEAVES[2]);
          c.px(loop[0] + i, y + 1, LEAVES[3]);
        }
      }
    }
  }

  private void flowers(Canvas c) {
    Map<Character, Integer> lily = key("oOyY", "b04a1c f08a3c f8d060 fff0a0");
    int[][] lilies = {{24, 12}, {404, 22}, {34, 250}, {396, 252}, {224, 9}};
    for (int[] at : lilies) {
      c.stamp(Sprites.LILY, lily, at[0], at[1]);
    }
    Map<Character, Integer> bloom = key("pPyY", "9c3a64 f088a8 ffd860 fff4c0");
    int[][] blooms = {{30, 22}, {398, 34}, {30, 124}, {402, 176}, {382, 256}, {56, 256}, {164, 12}};
    for (int[] at : blooms) {
      c.stamp(Sprites.BIG_FLOWER, bloom, at[0], at[1]);
    }
  }

  private void waterDrops(Canvas c, ArtRandom random) {
    for (int i = 0; i < 26; i++) {
      double side = random.next();
      int x = side < .4 ? random.between(26, 46) : side < .8 ? random.between(392, 412) : random.between(60, 380);
      int y = side < .8 ? random.between(20, 262) : random.between(12, 21);
      if (c.filled(x, y)) {
        c.rect(x, y, 2, 1, rgb("6fd0e0"));
        c.px(x, y - 1, rgb("c6f4f0"));
      }
    }
  }
}
