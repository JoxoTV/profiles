package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;

/** The trees of the garden, from the seed to the full size. */
final class GardenTrees {

  static final int WIDE = 76;
  static final int HIGH = 88;
  /** The same order as in the addon. */
  static final String[] KINDS = {"oak", "apple", "birch", "orange", "lemon", "spruce", "maple", "jungle", "chestnut", "willow", "acacia", "palm", "cherry_tree", "jacaranda",
      "mangrove", "frost_tree", "golden_tree", "rainbow_tree"};

  private GardenTrees() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas trees = new Canvas(WIDE * GardenPlants.STAGES, HIGH * KINDS.length);
    for (int kind = 0; kind < KINDS.length; kind++) {
      for (int stage = 0; stage < GardenPlants.STAGES; stage++) {
        trees.over(tree(KINDS[kind], stage), stage * WIDE, kind * HIGH);
      }
    }
    all.put("garden_trees", trees.image());
  }

  private static int[] leavesOf(String kind) {
    return switch (kind) {
      case "birch" -> ramp("2c5c20 4c8430 74ac40 a4d05c dcf498");
      case "apple" -> ramp("1c5420 2c7c28 4ca438 7cc850 b8e880");
      case "lemon" -> ramp("245c18 408c24 68b438 98d850 d4f490");
      case "maple" -> ramp("6c1810 ac3018 dc5820 f48c34 ffc860");
      case "willow" -> ramp("38581c 5c8428 84ac3c b0d060 dcf09c");
      case "jacaranda" -> ramp("4c2c84 7448b8 9c70dc c49cf4 e8d0ff");
      case "golden_tree" -> ramp("8c5408 c88c14 f0bc30 ffdc68 fff8c0");
      case "orange" -> ramp("184c20 24742c 409c3c 78c858 bcec88");
      case "chestnut" -> ramp("1c4418 346424 5c8c34 88b44c c0dc84");
      case "frost_tree" -> ramp("3c6ca8 6ca4d8 a4d0f4 d8f0ff ffffff");
      case "acacia" -> ramp("4c5c10 748818 9cac28 c4cc48 ecec90");
      case "mangrove" -> ramp("1c4c20 2c6c28 44902c 70b840 b0e070");
      case "cherry_tree" -> ramp("b04c74 d8749c f49cbc fcc4d8 fff0f4");
      case "jungle" -> ramp("0c4418 146c24 249434 4cc048 94ec78");
      case "spruce" -> ramp("0c2820 143c30 1c5840 307c54 5ca874");
      default -> ramp("1c4c18 2c6c24 449034 70b44c acdc78");
    };  }

  private static Canvas tree(String kind, int stage) {
    Canvas c = new Canvas(WIDE, HIGH);
    ArtRandom random = new ArtRandom(ArtRandom.seed("garden " + kind + stage));
    int x = WIDE / 2;
    int ground = 82;
    if (stage == 0) {
      Decoration.outlined(c, rgb("1c0e06"), layer -> {
        layer.rect(x - 3, ground - 4, 5, 4, rgb("9c6838"));
        layer.rect(x - 3, ground - 6, 5, 2, rgb("6c4424"));
        layer.px(x - 2, ground - 3, rgb("dca868"));
      });
      return c;
    }
    int[] bark = switch (kind) {
      case "birch" -> ramp("3c3c44 b8b8b4 f0f0ec");
      case "willow" -> ramp("2c2414 5c4c2c 8c7848");
      case "golden_tree" -> ramp("4c2c14 a4703c e0b468");
      case "frost_tree" -> ramp("243454 6c88b4 b4d0f0");
      case "rainbow_tree" -> ramp("3c2c4c 846ca0 c8b0dc");
      case "acacia" -> ramp("3c2c24 7c6c60 a89888");
      case "mangrove" -> ramp("2c1010 6c3028 944c3c");
      case "cherry_tree" -> ramp("2c141c 54303c 7c4c58");
      case "jungle" -> ramp("34240c 6c5024 98783c");
      default -> ramp("34180e 5c3420 8c5834");
    };
    int[] leaves = leavesOf(kind);
    if (stage == 1) {
      Decoration.outlined(c, bark[0], layer -> Plants.branch(layer, x, ground, x, ground - 7, x + 1, ground - 13, 1.6, 1, bark));
      int[] leaf = {leaves[0], leaves[0], leaves[1], leaves[2], leaves[3], leaves[4]};
      for (double[] at : new double[][] {{x, ground - 13, -80}, {x, ground - 10, -10}, {x, ground - 8, 190}, {x, ground - 12, 215}}) {
        Blooms.leaf(c, at[0], at[1], at[2], 7, 4, leaf);
      }
      return c;
    }
    boolean narrow = kind.equals("spruce") || kind.equals("acacia");
    int size = narrow ? new int[] {0, 0, 34, 54, 74}[stage] : new int[] {0, 0, 28, 42, 57}[stage];
    switch (kind) {
      case "spruce" -> Scenery.fir(c, random, x, ground, size, leaves, null);
      case "acacia" -> acacia(c, random, x, ground, size, bark, leaves);
      case "mangrove" -> {
        for (int side : new int[] {-1, 1}) {
          for (int i = 1; i < 4; i++) {
            int from = side * i * size / 14;
            Decoration.outlined(c, bark[0], layer -> Plants.branch(layer, x + from / 3, ground - size / 4, x + from, ground - size / 6, x + from + side, ground + 2, 1.8, 1.2, bark));
          }
        }
        Scenery.tree(c, random, x, ground - size / 6, size * 5 / 6, bark, leaves);
        hang(c, c.copy(), x, ground, size, 8, .12, .2, leaves);
      }
      case "palm" -> Decoration.outlined(c, rgb("1c2c10"), layer -> Monuments.palm(layer, x - size / 9, ground, size * 7 / 8, size / 5, size * 9 / 10));
      case "willow" -> {
        Canvas tree = c.blank();
        Scenery.tree(tree, random, x, ground, size, bark, leaves);
        // Dark strands behind the trunk, and light ones in front of it. All of them grow out of the crown.
        int[] shade = {leaves[0], leaves[0], leaves[1], leaves[1], leaves[2]};
        hang(c, tree, x - 1, ground, size, 3, .5, .16, shade);
        c.over(tree);
        hang(c, tree, x, ground, size, 4, .42, .2, leaves);
      }
      case "jungle" -> {
        Scenery.tree(c, random, x, ground, size, bark, leaves);
        hang(c, c.copy(), x, ground, size, 9, .2, .3, leaves);
        if (stage == 4) {
          for (int side : new int[] {-3, 3}) {
            Decoration.outlined(c, rgb("3c1c08"), layer -> layer.rect(x + side - 1, ground - 26 + side, 3, 4, rgb("d88c3c")));
          }
        }
      }
      default -> {
        Scenery.tree(c, random, x, ground, size, bark, leaves);
        fruits(c, random, kind, x, ground, size, stage);
        if (kind.equals("rainbow_tree")) {
          rainbow(c, leaves, x, ground, size);
        }
        if (kind.equals("birch")) {
          for (int i = 0; i < size / 6; i++) {
            int y = ground - 2 - i * 4;
            if (c.filled(x, y) && y > ground - size / 2) {
              c.rect(x - 1 + i % 2, y, 2, 1, rgb("34343c"));
            }
          }
        }
      }
    }
    foot(c, random, x, ground, size);
    return c;
  }

  /**
   * Strands with small leaves that grow out of the lower edge of the crown.
   *
   * @param tree the picture in which the crown is
   * @param step room between two strands
   * @param length shortest length as a part of the size, and {@code more} is what chance adds
   */
  private static void hang(Canvas c, Canvas tree, int x, int ground, int size, int step, double length, double more, int[] leaves) {
    Canvas strands = c.blank();
    int reach = size * 11 / 20;
    for (int i = -reach; i <= reach; i += step) {
      int edge = -1;
      for (int y = ground - size / 2; y > 8 && edge < 0; y--) {
        edge = leafy(tree, x + i, y) && leafy(tree, x + i, y - 1) ? y : -1;
      }
      if (edge < 0) {
        continue;
      }
      double side = (double) i / reach;
      int from = edge - 5;
      int rows = (int) (size * (length + more * Noise.line(i * .73 + size)) * (1 - side * side * .25));
      int tone = 2 + Math.floorMod(i / step, 2);
      for (int row = 0; row < rows && from + row < ground - 3; row++) {
        double sway = Math.sin(row / 7.0 + i * .8) * 1.1 + side * row * .1;
        int px = (int) Math.round(x + i + sway);
        strands.px(px, from + row, leaves[row < 6 ? tone : row > rows - 4 ? Math.min(4, tone + 1) : tone]);
        if (row % 3 != 2) {
          strands.px(px + (row / 3 % 2 == 0 ? 1 : -1), from + row, leaves[row % 3 == 0 ? Math.min(4, tone + 1) : tone]);
        }
      }
    }
    Canvas edged = strands.copy();
    edged.outline(leaves[0]);
    for (int y = 0; y < c.height; y++) {
      for (int px = 0; px < c.width; px++) {
        // On the crown, the strands have no line around them, so they belong to it.
        if (strands.filled(px, y) || edged.filled(px, y) && !tree.filled(px, y)) {
          c.px(px, y, edged.color(px, y));
        }
      }
    }
  }

  private static boolean leafy(Canvas c, int x, int y) {
    if (x < 0 || y < 0 || x >= c.width || y >= c.height || !c.filled(x, y)) {
      return false;
    }
    int color = c.color(x, y);
    return (color >> 8 & 0xFF) > (color >> 16 & 0xFF);
  }

  /** Earth and grass around the foot of a tree, so its roots go into the ground. */
  private static void foot(Canvas c, ArtRandom random, int x, int ground, int size) {
    int[] earth = ramp("2c1a0e 4c3018 6c4826 8c6438");
    int half = size / 5 + 5;
    Decoration.outlined(c, earth[0], layer -> {
      for (int dx = -half; dx <= half; dx++) {
        double side = (double) dx / half;
        int high = (int) Math.round(Math.sqrt(1 - side * side) * 2.6 + Noise.line(dx * .6 + size) * 1.4);
        for (int row = 0; row <= high; row++) {
          layer.px(x + dx, ground + 3 - row, earth[row == high ? 3 : Math.floorMod(dx * 3 + row, 5) == 0 ? 1 : 2]);
        }
      }
    });
    Plants.grass(c, random, x - half - 1, x + half - 3, ground + 4, 3, 6, ramp("1c5024 347c30 60a840 98d868"));
  }

  /** Every branch gets a color of the rainbow, from the left to the right. */
  private static void rainbow(Canvas c, int[] leaves, int x, int ground, int size) {
    for (int py = 0; py < HIGH; py++) {
      for (int px = 0; px < WIDE; px++) {
        for (int tone = 0; tone < leaves.length; tone++) {
          if (c.filled(px, py) && c.color(px, py) == leaves[tone]) {
            double place = (double) (px - x) / size + .5 + (ground - py) / (size * 6.0) - .1 + (Noise.line(px * .3 + py * .5) - .5) * .06;
            int[] colors = GardenPlants.RAINBOW[Math.max(0, Math.min(5, (int) (place * 6)))];
            c.px(px, py, tone == 0 ? Palette.mix(colors[0], 0, .25) : colors[tone - 1]);
          }
        }
      }
    }
  }

  /** Fruits between the leaves, candles on the chestnut, and lights in the rare trees. */
  private static void fruits(Canvas c, ArtRandom random, String kind, int x, int ground, int size, int stage) {
    boolean shines = kind.equals("golden_tree") || kind.equals("frost_tree") || kind.equals("rainbow_tree");
    if (stage < 3 || !shines && !kind.equals("apple") && !kind.equals("orange") && !kind.equals("lemon") && !kind.equals("chestnut")) {
      return;
    }
    int[] tones = kind.equals("apple") ? ramp("6c0c14 c82028 f04840 ffb8a0") : kind.equals("orange") ? ramp("6c2c04 e0700c ff9c30 ffdc98") : ramp("7c5c08 e8b818 ffe048 fffcc0");
    int count = size / 4;
    for (int i = 0; i < count; i++) {
      // The golden angle spreads them evenly over the crown.
      double turn = i * 2.4;
      double far = Math.sqrt((i + .5) / count);
      int fx = x + (int) (Math.cos(turn) * far * size * .46 + random.below(3) - 1);
      int fy = ground - (int) (size * 1.06 + Math.sin(turn) * far * size * .32);
      if (!c.filled(fx - 1, fy) || !c.filled(fx + 3, fy + 2)) {
        continue;
      }
      if (shines) {
        Decoration.sparkle(c, fx, fy, 2 + i % 2, rgb("ffffff"), rgb("f0f8ff"));
        continue;
      }
      if (kind.equals("chestnut")) {
        Decoration.outlined(c, leavesOf(kind)[0], layer -> {
          layer.rect(fx, fy - 5, 1, 6, rgb("fff4e8"));
          layer.rect(fx - 1, fy - 2, 3, 3, rgb("ffe0e4"));
          layer.px(fx, fy - 1, rgb("f49cac"));
          layer.px(fx + 1, fy, rgb("e8c0c8"));
        });
        continue;
      }
      Decoration.outlined(c, tones[0], layer -> {
        layer.rect(fx, fy, 3, 3, tones[2]);
        layer.rect(fx, fy + 2, 3, 1, tones[1]);
        layer.px(fx, fy, tones[3]);
        layer.px(fx + 2, fy + 1, tones[1]);
      });
    }
  }

  /** Flat crown on a trunk that bends. */
  private static void acacia(Canvas c, ArtRandom random, int x, int ground, int size, int[] bark, int[] leaves) {
    Decoration.outlined(c, bark[0], layer -> {
      Plants.branch(layer, x, ground, x - 2, ground - size / 2, x + size / 6, ground - size * 3 / 4, size / 16.0 + .8, 1.4, bark);
      Plants.branch(layer, x - 1, ground - size * 2 / 5, x - size / 8, ground - size * 3 / 5, x - size / 4, ground - size * 2 / 3, size / 22.0 + .8, 1.2, bark);
    });
    for (int[] crown : new int[][] {{x - size / 4, ground - size * 2 / 3, size / 4}, {x + size / 6, ground - size * 4 / 5, size / 3}}) {
      Canvas flat = c.blank();
      Scenery.crown(flat, random, crown[0], crown[1], crown[2], leaves);
      for (int yy = 0; yy < c.height; yy++) {
        int from = crown[1] + (yy - crown[1]) * 2;
        for (int xx = 0; xx < c.width; xx++) {
          if (from >= 0 && from < c.height && flat.filled(xx, from)) {
            c.px(xx, yy, flat.color(xx, from));
          }
        }
      }
    }
  }
}
