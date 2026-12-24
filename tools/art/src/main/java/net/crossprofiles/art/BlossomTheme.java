package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Dark wood wrapped in a cherry tree, with lanterns and a bonsai. */
final class BlossomTheme extends Theme {

  private static final int[] WOOD = ramp("2a1018 5a2830 7c3c40 9c5650 c88474");
  private static final int[] PINK = ramp("8a3458 c05c80 e88ca8 fcb8c8 ffe4e8");
  private static final int[] BARK = ramp("3a1c22 6a3a38 98604e");
  private static final Map<Character, Integer> PETAL = key("pP", "e88ca8 fcb8c8");

  BlossomTheme() {
    super("cherry_blossom", "2a0e1c");
    this.well = ramp("240f1c 2f1525 482238 512841 b06a80");
    this.darkWell = ramp("1a0a14 220e1b 341828 3c1d30 e08aa0");
    this.header = ramp("2a0e1c 6a2840 8e3c54 ae546a e08e98");
    this.gold = ramp("321418 8a4a34 b8743e dc9c50 fcd890");
    this.fire = ramp("321018 8a2c34 bc4840 dc6a50 fca880");
    this.water = ramp("1c1c34 3c4a70 566c94 7490b0 aed0dc");
    this.green = ramp("1a2418 3c5430 56783e 749a50 b0cc80");
    this.red = ramp("320818 7a1c38 a83048 d04c60 fc98a0");
    this.tab = ramp("320f22 8a3458 b04c70 d06c8a f8a8b8");
    this.tabAlt = ramp("2a1018 6a3438 8c4e4a aa6c60 daa08c");
    this.button = ramp("240f1c 602a44 7e3e5a 9c5872 d08ca0");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Plants.branch(c, 19, 268, 10, 150, 34, 12, 11, 4, BARK);
    Plants.branch(c, 16, 200, 6, 170, 6, 140, 4, 1, BARK);
    Plants.branch(c, 420, 24, 428, 60, 414, 96, 4, 1, BARK);
    // The trunk widens into roots that hold on to a small mound of earth and grass.
    Plants.branch(c, 16, 262, 13, 270, 5, 276, 6, 2, BARK);
    Plants.branch(c, 21, 262, 26, 270, 35, 276, 6, 2, BARK);
    Plants.branch(c, 18, 264, 18, 270, 19, 277, 8, 4, BARK);
    Plants.foliage(c, random, new int[] {PINK[0], PINK[1]}, .8,
        blob(40, 16, 30, 14), blob(100, 14, 36, 9), blob(180, 15, 30, 7), blob(398, 20, 26, 14),
        blob(340, 14, 32, 8), blob(10, 140, 9, 12), blob(414, 90, 11, 14), blob(404, 258, 20, 12),
        blob(34, 262, 26, 10));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.planks(c, random, PX, PY, PW, PH, ramp("381826 54283a 623044 70394e"), 13);
    border(c, random, WOOD);
    innerShadow(c, "381826");
    // Lacquered red crossbeam ends, as on a small shrine gate.
    for (int x : new int[] {PX - 5, R - 9}) {
      for (int y : new int[] {PY - 1, B - 9}) {
        c.rect(x, y, 14, 10, this.red[0]);
        c.rect(x + 1, y + 1, 12, 8, this.red[2]);
        c.rect(x + 1, y + 1, 12, 1, this.red[4]);
        c.rect(x + 1, y + 7, 12, 2, this.red[1]);
        c.rect(x + 5, y + 3, 4, 3, this.gold[3]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    this.bonsai(c, random);
    // Main branch across the top edge.
    Plants.branch(c, 26, 34, 90, 6, 214, 20, 7, 2, BARK);
    Plants.branch(c, 408, 14, 350, 10, 268, 20, 6, 1, BARK);
    Plants.branch(c, 404, 268, 412, 236, 402, 196, 4, 1, BARK);
    Plants.foliage(c, random, PINK, blob(36, 18, 24, 11), blob(66, 14, 18, 7), blob(34, 40, 8, 12));
    Plants.foliage(c, random, PINK, blob(118, 14, 20, 6), blob(146, 17, 14, 5));
    Plants.foliage(c, random, PINK, blob(198, 18, 15, 5));
    Plants.foliage(c, random, PINK, blob(398, 17, 22, 10), blob(370, 14, 16, 6), blob(404, 40, 7, 13));
    Plants.foliage(c, random, PINK, blob(318, 15, 18, 5));
    Plants.foliage(c, random, PINK, blob(402, 256, 18, 11), blob(380, 263, 18, 6), blob(403, 222, 6, 13));
    Plants.foliage(c, random, PINK, blob(34, 258, 16, 9), blob(60, 264, 18, 5));
    Plants.foliage(c, random, PINK, blob(PX - 4, 116, 5, 9), blob(R + 2, 148, 4, 9));
    this.blossoms(c);
    Map<Character, Integer> lantern = key("krRyYdt", "2a0e1c a83048 e0584c f8a848 ffe08c 5a2830 f8c85c");
    c.stamp(Sprites.LANTERN, lantern, 409, 100);
    c.stamp(Sprites.LANTERN, lantern, 18, 52);
    Plants.scatter(c, random, 16, 6, 90, 30, 160, Sprites.PETALS, PETAL);
    Plants.scatter(c, random, 18, 402, 120, 28, 130, Sprites.PETALS, PETAL);
    Plants.scatter(c, random, 22, 276, 152, 114, 18, Sprites.PETALS, PETAL);
    Plants.scatter(c, random, 14, 90, 252, 270, 20, Sprites.PETALS, PETAL);
    Plants.scatter(c, random, 12, 50, 146, 58, 8, Sprites.PETALS, PETAL);
    this.mound(c, random);
  }

  /** Bonsai in a pot below the portrait. */
  private void bonsai(Canvas c, ArtRandom random) {
    int x = NOOK.x();
    int y = NOOK.y();
    c.rect(x + 20, y + 11, 24, 5, this.water[0]);
    c.rect(x + 21, y + 12, 22, 1, this.water[3]);
    c.rect(x + 22, y + 13, 20, 2, this.water[2]);
    Plants.branch(c, x + 31, y + 11, x + 25, y + 8, x + 33, y + 4, 3, 2, BARK);
    Plants.branch(c, x + 29, y + 8, x + 38, y + 8, x + 43, y + 6, 2, 1, BARK);
    Plants.foliage(c, random, PINK, .9, blob(x + 32, y + 3, 11, 3), blob(x + 44, y + 5, 7, 3), blob(x + 21, y + 6, 7, 2));
  }

  private void blossoms(Canvas c) {
    Map<Character, Integer> bloom = key("pPwy", "c05c80 fcb8c8 fff4f4 e8a040");
    Map<Character, Integer> pale = key("pPwy", "e88ca8 ffe4e8 ffffff f0b850");
    int[][] places = {{22, 10}, {38, 5}, {52, 14}, {30, 28}, {72, 9}, {112, 8}, {132, 13}, {194, 13}, {316, 9}, {366, 8},
        {386, 7}, {402, 12}, {396, 28}, {392, 246}, {406, 254}, {376, 258}, {24, 250}, {40, 258}, {62, 259}, {400, 214}, {32, 110}};
    for (int i = 0; i < places.length; i++) {
      c.stamp(i % 3 == 0 ? Sprites.SAKURA_SMALL : Sprites.SAKURA, i % 2 == 0 ? bloom : pale, places[i][0], places[i][1]);
    }
  }

  /** Floating piece of ground below the cherry tree. */
  private void mound(Canvas c, ArtRandom random) {
    int[] earth = ramp("3a1c22 54282c 6e3a36");
    int[] moss = ramp("3c5430 56783e 749a50 b0cc80");
    int[][] rows = {{2, 44}, {3, 43}, {5, 40}, {9, 35}, {14, 29}};
    for (int row = 0; row < rows.length; row++) {
      c.rect(rows[row][0], 277 + row, rows[row][1] - rows[row][0], 1, earth[row == 0 ? 2 : row < 3 ? 1 : 0]);
    }
    int[][] stones = {{9, 278}, {17, 279}, {26, 278}, {33, 279}, {21, 280}};
    for (int[] stone : stones) {
      c.rect(stone[0], stone[1], 2, 1, earth[2]);
    }
    Plants.grass(c, random, 2, 14, 277, 2, 4, moss);
    Plants.grass(c, random, 24, 43, 277, 2, 5, moss);
    c.rect(3, 277, 40, 1, moss[1]);
    Plants.scatter(c, random, 9, 4, 273, 36, 4, Sprites.PETALS, PETAL);
  }
}
