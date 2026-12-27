package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Everything that grows in the garden, from the seed to the bloom. Two pictures of every stage let it sway. */
final class GardenPlants {

  static final int WIDE = 32;
  static final int HIGH = 40;
  static final int TREE_WIDE = 76;
  static final int TREE_HIGH = 88;
  static final int STAGES = 5;
  private static final int[] STEM = ramp("0c2c14 245c28 3c8438 68b04c a8dc78");
  private static final String[] FLOWERS = {"poppy", "dandelion", "cornflower", "tulip", "sunflower", "lily", "orchid", "cherry", "moonflower", "starflower", "crystalflower"};
  private static final String[] TREES = {"oak", "birch", "spruce", "jungle", "acacia", "cherry_tree", "mangrove"};

  private GardenPlants() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas flowers = new Canvas(WIDE * STAGES * 2, HIGH * FLOWERS.length);
    for (int kind = 0; kind < FLOWERS.length; kind++) {
      for (int stage = 0; stage < STAGES; stage++) {
        for (int sway = 0; sway < 2; sway++) {
          flowers.over(flower(FLOWERS[kind], stage, sway), (stage * 2 + sway) * WIDE, kind * HIGH);
        }
      }
    }
    all.put("garden_flowers", flowers.image());
    Canvas trees = new Canvas(TREE_WIDE * STAGES, TREE_HIGH * TREES.length);
    for (int kind = 0; kind < TREES.length; kind++) {
      for (int stage = 0; stage < STAGES; stage++) {
        trees.over(tree(TREES[kind], stage), stage * TREE_WIDE, kind * TREE_HIGH);
      }
    }
    all.put("garden_trees", trees.image());
    all.put("garden_can", can());
  }

  // --- flowers ---

  private static Canvas flower(String kind, int stage, int sway) {
    Canvas c = new Canvas(WIDE, HIGH);
    double x = 15.5;
    double ground = 37;
    double lean = sway * 1.2;
    if (stage == 0) {
      // Small hill with a seed on it.
      Decoration.outlined(c, rgb("1c0e06"), layer -> Shape.smooth(layer, Shape.ellipse(x, ground, 6, 2.6), ramp("4c301a 74502c 94703f b89058"), (px, py) -> 2 - (py - ground) * .5));
      c.rect(14, 34, 3, 2, rgb("e8d09c"));
      c.px(14, 34, rgb("fff8dc"));
      return c;
    }
    double high = stage == 1 ? 7 : stage == 2 ? 14 : stage == 3 ? 20 : height(kind);
    double top = ground - high;
    boolean orchid = kind.equals("orchid");
    Decoration.outlined(c, STEM[0], layer -> Plants.branch(layer, (int) x, (int) ground, (int) (x + (orchid ? 5 : 0)), (int) (ground - high * .6), (int) Math.round(x + lean + (orchid ? 5 : 0)), (int) top, 1.6, 1, new int[] {STEM[1], STEM[2], STEM[3]}));
    int[] leaf = new int[] {STEM[0], STEM[1], STEM[2], STEM[3], STEM[4], STEM[4]};
    if (stage == 1) {
      Blooms.leaf(c, x, top + 1, -30 + sway * 4, 7, 4, leaf);
      Blooms.leaf(c, x, top + 1, 210 - sway * 4, 7, 4, leaf);
      return c;
    }
    double wide = kind.equals("sunflower") || kind.equals("lily") ? 6 : 4.4;
    double far = kind.equals("tulip") || kind.equals("lily") ? 13 : 9;
    double up = kind.equals("tulip") || kind.equals("lily") ? -62 : -28;
    Blooms.leaf(c, x, ground - high * .22, up + sway * 4, far, wide, leaf);
    Blooms.leaf(c, x, ground - high * .22, 180 - up - sway * 4, far, wide, leaf);
    if (stage > 2 && high > 18) {
      Blooms.leaf(c, x + lean * .4, ground - high * .5, -24 + sway * 4, far * .74, wide * .8, leaf);
    }
    double fx = x + lean + (orchid ? 5 : 0);
    if (stage == 2) {
      bud(c, fx, top, 2.4, STEM, STEM[3]);
      return c;
    }
    if (stage == 3) {
      bud(c, fx, top, 3.8, STEM, color(kind));
      return c;
    }
    bloom(c, kind, fx, top, lean);
    return c;
  }

  private static double height(String kind) {
    return switch (kind) {
      case "sunflower" -> 27;
      case "lily", "orchid", "crystalflower" -> 25;
      case "dandelion", "poppy" -> 21;
      default -> 23;
    };
  }

  private static int color(String kind) {
    return rgb(switch (kind) {
      case "poppy" -> "f04038";
      case "dandelion", "sunflower" -> "ffd030";
      case "cornflower" -> "5078f0";
      case "tulip" -> "f470a8";
      case "lily" -> "fff4f8";
      case "orchid" -> "c070f0";
      case "cherry" -> "ffb0cc";
      case "moonflower" -> "d0d0ff";
      case "starflower" -> "ffe88c";
      default -> "8ce8ff";
    });
  }

  private static void bud(Canvas c, double x, double y, double r, int[] green, int color) {
    Decoration.outlined(c, green[0], layer -> {
      Shape.smooth(layer, Shape.ellipse(x, y, r, r * 1.3), new int[] {Palette.mix(color, 0, .4), Palette.mix(color, 0, .15), color, Palette.mix(color, 0xffffff, .5)}, (px, py) -> 2 - (px - x + py - y) * .3);
      Shape.smooth(layer, Shape.ellipse(x, y + r * .8, r, r * .7), green, (px, py) -> 2);
    });
  }

  private static void bloom(Canvas c, String kind, double x, double y, double lean) {
    switch (kind) {
      case "poppy" -> petals(c, x, y, 5, 4.6, 4.2, 0, ramp("5c0c10 a81c1c e83830 ff6c58 ffb09c"), ramp("14100c 2c2418 4c4028"));
      case "dandelion" -> {
        petals(c, x, y, 14, 5.6, 1.7, 0, ramp("7c4c04 d89010 fcc420 ffe050 fff8a8"), ramp("d89010 fcc420 ffe050"));
      }
      case "cornflower" -> petals(c, x, y, 9, 5.4, 2.4, 10, ramp("14205c 2c48b8 4c74ec 88a8ff ccdcff"), ramp("2c1c5c 5c3ca4 8c64d4"));
      case "tulip" -> Blooms.tulip(c, x, y - 1, 7.4, lean * 3, ramp("5c1838 c03c78 f074a8 ffa8cc ffe4f0"));
      case "sunflower" -> Blooms.sunflower(c, x, y, 9, 12);
      case "lily" -> {
        petals(c, x, y, 6, 6.6, 2.8, 30, ramp("7c5c78 d8b4cc f8e4f0 ffffff ffffff"), ramp("a87c20 e8b838 ffe07c"));
        for (int i = 0; i < 5; i++) {
          double turn = Math.toRadians(-90 + (i - 2) * 26);
          c.px(x + Math.cos(turn) * 4.4, y + Math.sin(turn) * 4.4, rgb("d86c20"));
        }
      }
      case "orchid" -> {
        for (double[] at : new double[][] {{0, 0, 1}, {-7, 5, .86}, {-9.6, 12, .72}}) {
          petals(c, x + at[0], y + at[1], 5, 4.4 * at[2], 2.8 * at[2], -90, ramp("3c1454 8c3cb8 c070ec e4acff fce8ff"), ramp("c83c78 f878a8 ffd84c"));
        }
      }
      case "cherry" -> {
        for (double[] at : new double[][] {{0, 0}, {-6.4, 4.4}, {6, 4}, {-1, 8}}) {
          petals(c, x + at[0], y + at[1], 5, 3.4, 2.4, at[0] * 9, ramp("7c2c50 d8609c fc9cc4 ffd0e4 ffffff"), ramp("e8a830 ffd860 fff4a8"));
        }
      }
      case "moonflower" -> {
        shine(c, x, y, 13, rgb("8c88e8"));
        petals(c, x, y, 5, 6.8, 4.6, -90, ramp("2c2860 8c88e0 c8c8fc f0f0ff ffffff"), ramp("e8c850 fff09c ffffff"));
      }
      case "starflower" -> {
        shine(c, x, y, 13, rgb("ffd050"));
        Decoration.outlined(c, rgb("5c3408"), layer -> Shape.fill(layer, Shape.star(x, y, 9.4, 4), ramp("b87818 f0b838 ffe080 fff8d0 ffffff"), (px, py) -> 3 - (px - x + py - y) * .18));
        Skies.dot(c, x, y, 1.6, rgb("ff9040"));
      }
      default -> {
        shine(c, x, y, 13, rgb("48c8f0"));
        for (int i = 0; i < 6; i++) {
          double turn = Math.toRadians(i * 60 - 90);
          double ex = x + Math.cos(turn) * 9;
          double ey = y + Math.sin(turn) * 9;
          double side = turn + Math.PI / 2;
          double mx = x + Math.cos(turn) * 4.4;
          double my = y + Math.sin(turn) * 4.4;
          int[] ice = i % 2 == 0 ? ramp("0c4470 48b8ec a4ecff ffffff") : ramp("0c4470 2c94d0 74d4f8 e0faff");
          Decoration.outlined(c, ice[0], layer -> Shape.smooth(layer, Shape.polygon(x, y, mx + Math.cos(side) * 2.4, my + Math.sin(side) * 2.4, ex, ey, mx - Math.cos(side) * 2.4, my - Math.sin(side) * 2.4), ice, (px, py) -> 2.4 - (px - x) * .1));
        }
        Skies.dot(c, x, y, 2, rgb("ffffff"));
      }
    }
  }

  private static void petals(Canvas c, double x, double y, int count, double far, double wide, double turn, int[] tones, int[] heart) {
    for (int i = 0; i < count; i++) {
      double angle = Math.toRadians(turn + i * 360.0 / count);
      double px0 = x + Math.cos(angle) * far * .62;
      double py0 = y + Math.sin(angle) * far * .62;
      Decoration.outlined(c, tones[0], layer -> {
        for (int py = (int) (py0 - far - 2); py <= py0 + far + 2; py++) {
          for (int px = (int) (px0 - far - 2); px <= px0 + far + 2; px++) {
            double u = (px - px0) * Math.cos(angle) + (py - py0) * Math.sin(angle);
            double v = (py - py0) * Math.cos(angle) - (px - px0) * Math.sin(angle);
            if (Math.pow(u / (far * .62), 2) + Math.pow(v / wide, 2) <= 1) {
              double light = 2.6 - (px - x) * .1 - (py - y) * .14 + (u > 0 ? .5 : -.5);
              layer.px(px, py, tones[Math.max(1, Math.min(4, (int) Math.round(light)))]);
            }
          }
        }
      });
    }
    double r = Math.max(1.4, far * .34);
    Decoration.outlined(c, Palette.mix(heart[0], 0, .4), layer -> Shape.smooth(layer, Shape.ellipse(x, y, r, r), heart, (px, py) -> 1.4 - (px - x + py - y) * .4));
  }

  private static void shine(Canvas c, double x, double y, double r, int color) {
    for (int py = (int) (y - r); py <= y + r; py++) {
      for (int px = (int) (x - r); px <= x + r; px++) {
        double far = Math.hypot(px - x, py - y);
        if (far < r && !(px < 0 || py < 0) && Scenery.threshold(px, py) < (r - far) / r * .5) {
          c.px(px, py, color);
        }
      }
    }
  }

  // --- trees ---

  private static Canvas tree(String kind, int stage) {
    Canvas c = new Canvas(TREE_WIDE, TREE_HIGH);
    ArtRandom random = new ArtRandom(ArtRandom.seed("garden " + kind + stage));
    int x = TREE_WIDE / 2;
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
      case "acacia" -> ramp("3c2c24 7c6c60 a89888");
      case "mangrove" -> ramp("2c1010 6c3028 944c3c");
      case "cherry_tree" -> ramp("2c141c 54303c 7c4c58");
      case "jungle" -> ramp("34240c 6c5024 98783c");
      default -> ramp("34180e 5c3420 8c5834");
    };
    int[] leaves = switch (kind) {
      case "birch" -> ramp("2c5c20 4c8430 74ac40 a4d05c dcf498");
      case "acacia" -> ramp("4c5c10 748818 9cac28 c4cc48 ecec90");
      case "mangrove" -> ramp("1c4c20 2c6c28 44902c 70b840 b0e070");
      case "cherry_tree" -> ramp("b04c74 d8749c f49cbc fcc4d8 fff0f4");
      case "jungle" -> ramp("0c4418 146c24 249434 4cc048 94ec78");
      case "spruce" -> ramp("0c2820 143c30 1c5840 307c54 5ca874");
      default -> ramp("1c4c18 2c6c24 449034 70b44c acdc78");
    };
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
        for (int i = 0; i < size / 8; i++) {
          int vine = x - size / 4 + i * 7 * size / 74;
          for (int row = 0; row < 7 + i % 3 * 3; row++) {
            c.px(vine, ground - size / 2 + row, leaves[1 + row % 2]);
          }
        }
      }
      case "jungle" -> {
        Scenery.tree(c, random, x, ground, size, bark, leaves);
        for (int i = 0; i < size / 9; i++) {
          int vine = x - size / 3 + i * 9 * size / 74;
          for (int row = 0; row < 9 + i % 3 * 5; row++) {
            c.px(vine + (row / 3 % 2), ground - size * 2 / 5 + row, leaves[row % 3 == 0 ? 3 : 1]);
          }
        }
        if (stage == 4) {
          for (int side : new int[] {-3, 3}) {
            Decoration.outlined(c, rgb("3c1c08"), layer -> layer.rect(x + side - 1, ground - 26 + side, 3, 4, rgb("d88c3c")));
          }
        }
      }
      default -> {
        Scenery.tree(c, random, x, ground, size, bark, leaves);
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
    return c;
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

  /** Watering can that leans forward. */
  private static BufferedImage can() {
    Canvas c = new Canvas(34, 28);
    int[] tin = ramp("1c3c5c 3c74a4 64a4d4 a0d0f4 e4f6ff");
    Decoration.outlined(c, tin[0], layer -> {
      Plants.branch(layer, 15, 12, 8, 14, 3, 21, 2, 1.6, new int[] {tin[1], tin[2], tin[3]});
      Shape.smooth(layer, Shape.polygon(1, 19, 6, 23, 3.4, 26, -1, 21), tin, (x, y) -> 2.8);
    });
    Decoration.outlined(c, tin[0], layer -> {
      for (int i = 0; i <= 30; i++) {
        double turn = Math.PI * (1.1 + i / 30.0 * 1.1);
        layer.rect((int) Math.round(24 + Math.cos(turn) * 7), (int) Math.round(9 + Math.sin(turn) * 7), 2, 2, tin[i % 5 == 0 ? 3 : 2]);
      }
    });
    Decoration.outlined(c, tin[0], layer -> Shape.smooth(layer, Shape.polygon(14, 6, 29, 10, 26, 24, 12, 20), tin, (x, y) -> 3.4 - (x - 14) * .12 - (y - 8) * .06));
    c.rect(16, 11, 2, 5, tin[4]);
    return c.image();
  }
}
