package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Everything that grows in the beds of the garden, from the seed to the bloom. Two pictures of every stage let it sway. */
final class GardenPlants {

  static final int WIDE = 36;
  static final int HIGH = 48;
  static final int STAGES = 5;
  /** The plants stand on this line. */
  private static final double GROUND = 45;
  private static final double MIDDLE = 17.5;
  /** The same order as in the addon. */
  static final String[] KINDS = {"poppy", "dandelion", "daisy", "wheat", "snowdrop", "bluebell", "strawberry", "cornflower", "carrot", "rose", "forget_me_not",
      "lavender", "marigold", "tulip", "pumpkin", "pansy", "daffodil", "cabbage", "sunflower", "corn", "hyacinth", "tomato", "lily", "gerbera", "cactus", "chili",
      "mushroom", "iris", "orchid", "eggplant", "peony", "bamboo", "hydrangea", "cherry", "foxglove", "melon", "dahlia", "hibiscus", "blueberry", "moonflower",
      "paradise", "raspberry", "flytrap", "pineapple", "starflower", "glowshroom", "chrysanthemum", "crystalflower", "fireflower", "rainbow_rose"};
  /** Tones of the rainbow, each with a dark, a middle, a light, and a bright one. */
  static final int[][] RAINBOW = {ramp("b01c30 f04050 ff8080 ffc8c0"), ramp("b8580c f88c24 ffb850 ffe4a8"), ramp("a88c08 f0d028 fff068 ffffc0"), ramp("1c7c34 40bc50 80e080 d0ffc0"),
      ramp("1c58b0 409cf0 80c8ff d0f0ff"), ramp("5c2ca8 985ce8 c090ff e8d0ff")};
  private static final int[] STEM = ramp("0c2c14 245c28 3c8438 68b04c a8dc78");
  private static final int[] LEAF = {STEM[0], STEM[1], STEM[2], STEM[3], STEM[4], STEM[4]};

  private GardenPlants() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas flowers = new Canvas(WIDE * STAGES * 2, HIGH * KINDS.length);
    for (int kind = 0; kind < KINDS.length; kind++) {
      for (int stage = 0; stage < STAGES; stage++) {
        for (int sway = 0; sway < 2; sway++) {
          flowers.over(plant(KINDS[kind], stage, sway), (stage * 2 + sway) * WIDE, kind * HIGH);
        }
      }
    }
    all.put("garden_flowers", flowers.image());
  }

  /** One plant in full bloom. */
  static Canvas grown(String kind) {
    return plant(kind, STAGES - 1, 0);
  }

  private static Canvas plant(String kind, int stage, int sway) {
    Canvas c = new Canvas(WIDE, HIGH);
    if (stage == 0) {
      seed(c);
      return c;
    }
    switch (kind) {
      case "wheat" -> wheat(c, stage, sway);
      case "corn" -> corn(c, stage, sway);
      case "bamboo" -> bamboo(c, stage, sway);
      case "lavender" -> lavender(c, stage, sway);
      case "strawberry", "tomato", "blueberry", "hydrangea", "chili", "eggplant", "raspberry" -> bush(c, kind, stage, sway);
      case "pumpkin", "melon" -> creeper(c, kind, stage, sway);
      case "mushroom", "glowshroom" -> mushrooms(c, kind, stage);
      case "cactus" -> cactus(c, stage);
      case "carrot" -> carrots(c, stage, sway);
      case "cabbage" -> cabbage(c, stage);
      case "pineapple" -> pineapple(c, stage, sway);
      default -> flower(c, kind, stage, sway);
    }
    return c;
  }

  // --- parts ---

  /** Small hill with a seed on it. */
  private static void seed(Canvas c) {
    Decoration.outlined(c, rgb("1c0e06"), layer -> Shape.smooth(layer, Shape.ellipse(MIDDLE, GROUND, 6, 2.6), ramp("4c301a 74502c 94703f b89058"), (px, py) -> 2 - (py - GROUND) * .5));
    c.rect(16, 42, 3, 2, rgb("e8d09c"));
    c.px(16, 42, rgb("fff8dc"));
  }

  private static void stem(Canvas c, double x, double from, double bend, double toX, double to, double wide) {
    Decoration.outlined(c, STEM[0], layer -> Plants.branch(layer, (int) Math.round(x), (int) from, (int) Math.round(x + bend), (int) ((from + to) / 2), (int) Math.round(toX), (int) Math.round(to), wide, Math.max(1, wide - .5), new int[] {STEM[1], STEM[2], STEM[3]}));
  }

  private static void ball(Canvas c, double x, double y, double rx, double ry, int[] tones) {
    Decoration.outlined(c, tones[0], layer -> Shape.smooth(layer, Shape.ellipse(x, y, rx, ry), tones, (px, py) -> Math.max(1, tones.length - 2.2 - ((px - x) / rx + (py - y) / ry * 1.2) * .85)));
  }

  private static void shape(Canvas c, int[] tones, double light, double... corners) {
    Decoration.outlined(c, tones[0], layer -> Shape.smooth(layer, Shape.polygon(corners), tones, (px, py) -> Math.max(1, light - (py - corners[1]) * .06 - (px - corners[0]) * .04)));
  }

  /** Light around something that shines by itself. */
  private static void shine(Canvas c, double x, double y, double r, int color) {
    for (int py = (int) Math.max(0, y - r); py <= Math.min(HIGH - 1, y + r); py++) {
      for (int px = (int) Math.max(0, x - r); px <= Math.min(WIDE - 1, x + r); px++) {
        double far = Math.hypot(px - x, py - y);
        if (far < r && Scenery.threshold(px, py) < (r - far) / r * .5) {
          c.px(px, py, color);
        }
      }
    }
  }

  /**
   * Blossom from the front. All of its petals belong to one shape, and only soft lines part them.
   *
   * @param deep how far the gaps between the petals reach in, from 0 to 1
   * @param tones outline, dark, base, light, bright
   */
  private static void blossom(Canvas c, double x, double y, int count, double far, double deep, double turn, int[] tones, int[] heart, double core) {
    Decoration.outlined(c, tones[0], layer -> {
      for (int py = (int) (y - far - 1); py <= y + far + 1; py++) {
        for (int px = (int) (x - far - 1); px <= x + far + 1; px++) {
          double dx = px - x;
          double dy = py - y;
          double r = Math.hypot(dx, dy);
          double part = (Math.atan2(dy, dx) - Math.toRadians(turn)) / Math.TAU * count;
          double side = Math.abs(part - Math.rint(part)) * 2;
          double edge = far * (1 - deep * Math.pow(side, 2.4));
          if (r > edge + .1) {
            continue;
          }
          double light = 2.7 - (dx + dy * 1.2) / far * .75 + (r / far - .5) * .8 - (side > .74 && r > core ? 1.3 : 0);
          layer.px(px, py, tones[Math.max(1, Math.min(4, (int) Math.round(light)))]);
        }
      }
    });
    if (core > 0) {
      Shape.smooth(c, Shape.ellipse(x, y, core, core), heart, (px, py) -> heart.length - 1.6 - ((px - x) + (py - y)) / Math.max(1, core) * .6);
    }
  }

  // --- flowers on a stem ---

  private static double height(String kind) {
    return switch (kind) {
      case "sunflower", "paradise" -> 32;
      case "lily", "orchid", "iris", "hibiscus", "crystalflower", "fireflower" -> 27;
      case "daisy", "pansy", "bluebell", "flytrap", "snowdrop", "marigold" -> 20;
      case "foxglove" -> 34;
      case "poppy", "dandelion" -> 22;
      default -> 25;
    };
  }

  private static int color(String kind) {
    return rgb(switch (kind) {
      case "poppy", "rose", "rainbow_rose" -> "f04038";
      case "dandelion", "sunflower", "daffodil", "chrysanthemum" -> "ffd030";
      case "daisy", "lily", "snowdrop" -> "fff4f8";
      case "bluebell", "cornflower", "hyacinth", "forget_me_not" -> "6080f4";
      case "tulip", "peony", "cherry", "foxglove", "dahlia" -> "f890bc";
      case "pansy", "iris", "orchid" -> "a860ec";
      case "hibiscus", "flytrap", "gerbera" -> "f44870";
      case "paradise", "fireflower", "marigold" -> "ff8c28";
      case "moonflower" -> "d0d0ff";
      case "starflower" -> "ffe88c";
      default -> "8ce8ff";
    });
  }

  private static void flower(Canvas c, String kind, int stage, int sway) {
    double lean = sway * 1.2;
    double high = stage == 1 ? 7 : stage == 2 ? 14 : stage == 3 ? Math.min(21, height(kind) - 2) : height(kind);
    double top = GROUND - high;
    boolean bent = kind.equals("orchid") || kind.equals("bluebell") || kind.equals("snowdrop");
    double x = MIDDLE - (bent && stage > 2 ? 3 : 0);
    double fx = x + lean + (bent && stage > 2 ? 6 : 0);
    if (stage == 1) {
      stem(c, x, GROUND, 0, x, top, 1.4);
      Blooms.leaf(c, x, top + 1, -34 + sway * 4, 7, 4, LEAF);
      Blooms.leaf(c, x, top + 1, 214 - sway * 4, 7, 4, LEAF);
      return;
    }
    boolean slim = kind.equals("tulip") || kind.equals("lily") || kind.equals("snowdrop") || kind.equals("daffodil") || kind.equals("hyacinth") || kind.equals("iris") || kind.equals("paradise");
    double wide = slim ? 3.4 : kind.equals("sunflower") || kind.equals("hibiscus") || kind.equals("peony") ? 6 : 4.6;
    double far = slim ? high * .62 : 9.4;
    if (slim) {
      for (int side : new int[] {-1, 1}) {
        Blooms.leaf(c, x + side, GROUND, -90 + side * (17 + sway * 2), far, wide, LEAF);
      }
    }
    stem(c, x, GROUND, bent && stage > 2 ? 4 : 0, fx, top, kind.equals("sunflower") || kind.equals("hyacinth") ? 2 : 1.6);
    if (!slim) {
      Blooms.leaf(c, x, GROUND - high * .16, -26 + sway * 4, far, wide, LEAF);
      Blooms.leaf(c, x, GROUND - high * .16, 206 - sway * 4, far, wide, LEAF);
      if (high > 18) {
        Blooms.leaf(c, x + lean * .4 + (bent ? 2 : 0), GROUND - high * .45, -30 + sway * 4, far * .7, wide * .8, LEAF);
        Blooms.leaf(c, x + lean * .4 + (bent ? 1 : 0), GROUND - high * .55, 212 - sway * 4, far * .62, wide * .8, LEAF);
      }
    }
    if (stage < 4) {
      bud(c, fx, top, stage == 2 ? 2.4 : 3.9, stage == 2 ? STEM[3] : color(kind));
      return;
    }
    bloom(c, kind, fx, top, lean);
  }

  private static void bud(Canvas c, double x, double y, double r, int color) {
    Decoration.outlined(c, STEM[0], layer -> {
      Shape.smooth(layer, Shape.ellipse(x, y, r, r * 1.3), new int[] {Palette.mix(color, 0, .4), Palette.mix(color, 0, .15), color, Palette.mix(color, 0xffffff, .5)}, (px, py) -> 2 - (px - x + py - y) * .3);
      Shape.smooth(layer, Shape.ellipse(x, y + r * .8, r, r * .7), STEM, (px, py) -> 2);
    });
  }

  private static void bloom(Canvas c, String kind, double x, double y, double lean) {
    switch (kind) {
      case "poppy" -> {
        blossom(c, x, y, 4, 7.4, .2, 45, ramp("5c0c10 b01c1c e83428 ff6450 ffa890"), ramp("14100c 2c2418 5c5034"), 2.2);
        for (int i = 0; i < 8; i++) {
          c.px(x + Math.cos(i * .785) * 3.4, y + Math.sin(i * .785) * 3.4, rgb("2c1010"));
        }
      }
      case "dandelion" -> {
        blossom(c, x, y, 15, 7, .22, 0, ramp("7c4c04 e09810 fcc41c ffe048 fff490"), ramp("e09810 f8b818 ffd838"), 3);
        for (int i = 0; i < 14; i++) {
          c.px(x + Math.cos(i * 2.4) * (1 + i % 4), y + Math.sin(i * 2.4) * (1 + i % 4), rgb(i % 2 == 0 ? "fff8b0" : "d88c10"));
        }
      }
      case "daisy" -> {
        blossom(c, x, y, 12, 6.6, .3, 0, ramp("58607c b8c0d8 f0f4ff ffffff ffffff"), ramp("c88410 f8b828 ffe068"), 2.4);
        c.px(x - 1, y - 1, rgb("fff8c0"));
      }
      case "bluebell" -> {
        int[] blue = ramp("1c2468 4058c8 6c8cf4 a4bcff dce8ff");
        for (double[] bell : new double[][] {{1.5, 3.4}, {-3, 6}, {4.6, 7.6}, {-5.4, 11}}) {
          shape(c, blue, 3.2, x + bell[0] - 1.6, y + bell[1] - 2.4, x + bell[0] + 1.6, y + bell[1] - 2.4, x + bell[0] + 2.4, y + bell[1] + 1.6, x + bell[0] + 3.4, y + bell[1] + 3, x + bell[0], y + bell[1] + 2.2, x + bell[0] - 3.4, y + bell[1] + 3, x + bell[0] - 2.4, y + bell[1] + 1.6);
        }
      }
      case "cornflower" -> {
        int[] tones = ramp("14205c 3450c4 5480f4 90b0ff d4e0ff");
        blossom(c, x, y, 8, 7.4, .5, 22, tones, ramp("34206c 6c44b4 a478e4"), 2.4);
        for (int i = 0; i < 8; i++) {
          double turn = Math.toRadians(22 + i * 45);
          c.px(x + Math.cos(turn) * 7.6, y + Math.sin(turn) * 7.6, tones[4]);
        }
      }
      case "rose" -> Blooms.rose(c, x, y, 6.8, ramp("4c0410 981828 dc2c3c f85c64 ffb0b0"));
      case "snowdrop" -> {
        int[] white = ramp("58708c c4d4e8 f4faff ffffff ffffff");
        for (double[] bell : new double[][] {{2, 3.6}, {-7.6, 7}}) {
          for (int side : new int[] {-1, 1}) {
            shape(c, white, 3, x + bell[0], y + bell[1] - 3, x + bell[0] + side * 3.4, y + bell[1] + 1, x + bell[0] + side * 3, y + bell[1] + 4.4, x + bell[0], y + bell[1] + 2.4);
          }
          shape(c, white, 3.4, x + bell[0], y + bell[1] - 3, x + bell[0] + 1.8, y + bell[1] + 1, x + bell[0], y + bell[1] + 5, x + bell[0] - 1.8, y + bell[1] + 1);
          c.rect((int) Math.round(x + bell[0] - 1), (int) Math.round(y + bell[1] - 4), 3, 2, STEM[3]);
          c.px(x + bell[0], y + bell[1] + 4, STEM[3]);
        }
      }
      case "forget_me_not" -> {
        for (double[] at : new double[][] {{0, -3}, {-6.6, -.6}, {6.6, -1}, {-3.4, 4}, {3.6, 3.8}, {-9, 5.4}, {9, 5}}) {
          blossom(c, x + at[0], y + at[1], 5, 3.6, .3, -90, ramp("1c3c7c 4c84dc 7cb4fc b4dcff ffffff"), ramp("f0b020 ffe468"), 1);
        }
      }
      case "marigold" -> {
        blossom(c, x, y, 13, 8, .18, 6, ramp("7c2404 e06c0c ff9c24 ffc458 ffe8a0"), ramp("e06c0c"), 0);
        blossom(c, x, y, 9, 4.8, .22, 20, ramp("c04c08 e8780c ffa830 ffd068 fff0a8"), ramp("a83c04 d86010"), 1.6);
      }
      case "gerbera" -> {
        blossom(c, x, y, 13, 9, .26, 0, ramp("6c0c38 dc3c74 fc6c9c ffa4c0 ffe0e8"), ramp("5c0c24"), 0);
        blossom(c, x, y, 9, 4.6, .3, 14, ramp("a8285c d83c74 ff90b0 ffc0d0 ffe8f0"), ramp("4c1c14 7c3c1c b87830"), 2.6);
      }
      case "dahlia" -> {
        blossom(c, x, y, 13, 9.4, .24, 0, ramp("4c0c44 a02c94 d858c4 f490e0 ffd4f8"), ramp("a02c94"), 0);
        blossom(c, x, y, 10, 6.6, .26, 18, ramp("7c1c74 b83ca8 e470d0 ffa8ec ffe0fc"), ramp("a02c94"), 0);
        blossom(c, x, y, 7, 3.8, .28, 8, ramp("9c2c90 d058c0 f898e4 ffd0f8 ffffff"), ramp("ffd860 fff4b0"), 1.1);
      }
      case "chrysanthemum" -> {
        blossom(c, x, y, 16, 9.6, .34, 0, ramp("7c3c04 dc9014 fcc030 ffe068 fff8b8"), ramp("dc9014"), 0);
        blossom(c, x, y, 13, 7, .34, 12, ramp("a85c08 e8a01c ffd048 ffec90 ffffd0"), ramp("dc9014"), 0);
        blossom(c, x, y, 9, 4.4, .34, 4, ramp("c07810 f0b028 ffe070 fff8b0 ffffff"), ramp("e8902c ffc048"), 1.2);
      }
      case "foxglove" -> {
        int[] pink = ramp("5c1444 c84894 f47cc0 ffb0dc ffe8f8");
        for (int row = 6; row >= 0; row--) {
          double size = .5 + row * .1;
          for (int side : new int[] {-1, 1}) {
            double bx = x + side * (1 + row * .62);
            double by = y + row * 3 + (side > 0 ? 1.4 : 0);
            shape(c, pink, 3, bx - 1.2 * size, by - 1, bx + 1.2 * size, by - 1, bx + side * 2.2 + 2.2 * size, by + 3.6 * size, bx + side * 2.2 - 2.2 * size, by + 3.6 * size);
            c.px(bx + side * 2, by + 3 * size, pink[4]);
          }
        }
        bud(c, x, y - 2, 1.6, STEM[3]);
      }
      case "rainbow_rose" -> {
        shine(c, x, y, 14, rgb("fff0ff"));
        Decoration.outlined(c, rgb("34204c"), layer -> {
          for (int py = (int) y - 10; py <= y + 10; py++) {
            for (int px = (int) x - 10; px <= x + 10; px++) {
              double far = Math.hypot(px - x, py - y);
              double angle = Math.atan2(py - y, px - x);
              if (far > 8.4 * (.92 + .1 * Math.cos(angle * 5))) {
                continue;
              }
              double curl = far / 8.4 * 2.6 + angle / Math.TAU;
              double fold = curl - Math.floor(curl);
              int[] tones = RAINBOW[Math.floorMod((int) Math.floor((angle / Math.TAU + .5) * 6 + far * .16), 6)];
              layer.px(px, py, tones[Math.max(0, Math.min(3, (int) Math.round(1.6 - (px - x + py - y) / 8.4 * .8 + (fold > .72 ? -1.5 : fold > .45 ? 0 : .7))))]);
            }
          }
        });
        for (int[] spark : new int[][] {{5, 8}, {31, 13}, {28, 4}}) {
          Decoration.sparkle(c, spark[0], spark[1], 2, rgb("ffffff"), rgb("ffd0f0"));
        }
      }
      case "tulip" -> Blooms.tulip(c, x, y - 1, 8, lean * 3, ramp("5c1838 c43c7c f474ac ffacd0 ffe8f4"));
      case "pansy" -> {
        int[] violet = ramp("24104c 5c2ca8 8850dc b488fc e4d0ff");
        int[] sun = ramp("5c3404 dc9414 ffc838 ffe884 fffce0");
        ball(c, x - 3.2, y - 3, 4, 4, violet);
        ball(c, x + 3.2, y - 3, 4, 4, violet);
        ball(c, x - 4, y + 1.6, 3.6, 3.4, sun);
        ball(c, x + 4, y + 1.6, 3.6, 3.4, sun);
        ball(c, x, y + 3.6, 4.4, 3.8, sun);
        c.rect((int) Math.round(x - 2), (int) Math.round(y), 5, 2, rgb("34145c"));
        c.rect((int) Math.round(x - 1), (int) Math.round(y + 2), 3, 2, rgb("34145c"));
        c.px(x, y + 1, rgb("fff8d0"));
      }
      case "daffodil" -> {
        blossom(c, x, y, 6, 7.8, .42, 30, ramp("7c5c08 e8c028 ffe850 fff8a0 ffffff"), ramp("e8c028"), 0);
        ball(c, x, y, 3.4, 3.4, ramp("8c3404 e87818 ffa430 ffd078"));
        c.rect((int) Math.round(x - 1), (int) Math.round(y - 1), 3, 3, rgb("b84c0c"));
        c.px(x, y, rgb("ffe070"));
      }
      case "sunflower" -> Blooms.sunflower(c, x, y, 9.6, 12);
      case "hyacinth" -> {
        int[] tones = ramp("242c7c 5464d8 8094fc b4c4ff ecf0ff");
        for (int row = 0; row < 7; row++) {
          double half = row == 0 ? 0 : row > 5 ? 3.6 : 4.4;
          for (int i = -1; i <= 1; i++) {
            if (row > 0 || i == 0) {
              ball(c, x + i * half + (row % 2 == 0 ? .8 : -.6), y - 1 + row * 2.6, 2, 1.9, tones);
            }
          }
        }
      }
      case "lily" -> {
        blossom(c, x, y, 6, 9, .56, 30, ramp("7c5c78 dcb0cc fce4f0 ffffff ffffff"), ramp("a4c850 d0e880"), 1.4);
        for (int i = 0; i < 6; i++) {
          double turn = Math.toRadians(i * 60);
          c.px(x + Math.cos(turn) * 3.6, y + Math.sin(turn) * 3.6, rgb("d86020"));
          c.px(x + Math.cos(turn + .5) * 4.8, y + Math.sin(turn + .5) * 4.8, rgb("f0a0c4"));
        }
      }
      case "iris" -> {
        int[] tones = ramp("28104c 6434b4 9460e4 c49cff f0e0ff");
        for (int side : new int[] {-1, 1}) {
          shape(c, tones, 2.6, x, y + 1, x + side * 4, y, x + side * 7.6, y + 3, x + side * 7.4, y + 8, x + side * 4.4, y + 9, x + side * 1.6, y + 5);
          c.rect((int) Math.round(x + side * 4.4), (int) Math.round(y + 3), 1, 4, rgb("ffd84c"));
        }
        shape(c, tones, 3.4, x, y + 4, x - 3.4, y - 1, x - 3, y - 6.6, x, y - 8.6, x + 3, y - 6.6, x + 3.4, y - 1);
        shape(c, tones, 2.8, x, y + 2, x + 2.4, y + 5, x + 1.8, y + 10, x, y + 11, x - 1.8, y + 10, x - 2.4, y + 5);
        c.rect((int) Math.round(x), (int) Math.round(y + 4), 1, 4, rgb("ffd84c"));
      }
      case "orchid" -> {
        for (double[] at : new double[][] {{0, 0, 1}, {-6.6, 4.6, .86}, {-9, 11.4, .74}}) {
          blossom(c, x + at[0], y + at[1], 5, 5.8 * at[2], .5, -90, ramp("3c1454 9440c0 c878f4 ecb8ff fcecff"), ramp("c83c78 ff80b0"), 1.5 * at[2]);
          c.px(x + at[0], y + at[1] + 1, rgb("ffd84c"));
        }
      }
      case "peony" -> {
        blossom(c, x, y, 7, 8.8, .16, 12, ramp("7c2850 e070a4 fca4c8 ffd0e4 fff4fa"), ramp("fca4c8"), 0);
        Blooms.rose(c, x, y, 5.6, ramp("a83c70 d85c94 fc90bc ffc0dc fff0f8"));
      }
      case "cherry" -> {
        for (double[] at : new double[][] {{0, -1}, {-7, 3.6}, {6.4, 3.4}, {-2, 8.4}, {4.4, 9.6}}) {
          blossom(c, x + at[0], y + at[1], 5, 4.4, .36, at[0] * 9, ramp("7c2c50 e070a8 fca8cc ffd8e8 ffffff"), ramp("e8a030 ffe070"), 1.2);
        }
      }
      case "hibiscus" -> {
        blossom(c, x, y, 5, 9, .28, -90, ramp("5c0c34 c02464 f04c84 ff88ac ffd0dc"), ramp("7c0c34 a81848"), 2.6);
        Decoration.outlined(c, rgb("7c4c08"), layer -> {
          for (int i = 0; i < 7; i++) {
            layer.px(x + i * .9, y - i * .9, rgb(i > 3 ? "ffd848" : "ffb0a0"));
          }
          layer.px(x + 6, y - 4, rgb("fff090"));
          layer.px(x + 4, y - 6, rgb("fff090"));
        });
      }
      case "moonflower" -> {
        shine(c, x, y, 14, rgb("8c88e8"));
        blossom(c, x, y, 5, 9.4, .24, -90, ramp("2c2860 9c98e8 d0d0ff f4f4ff ffffff"), ramp("ecd058 fff4a8"), 2.2);
        for (int i = 0; i < 5; i++) {
          double turn = Math.toRadians(-90 + i * 72);
          c.px(x + Math.cos(turn) * 4.6, y + Math.sin(turn) * 4.6, rgb("b4b0f8"));
          c.px(x + Math.cos(turn) * 5.8, y + Math.sin(turn) * 5.8, rgb("b4b0f8"));
        }
      }
      case "paradise" -> {
        int[] fire = ramp("7c2404 e86410 ff9828 ffc85c fff0a8");
        for (double[] tip : new double[][] {{1, -10}, {6, -8.6}, {10, -4.4}, {-3.6, -8}}) {
          shape(c, fire, 3.2, x - 2, y + 2, x + tip[0] * .4 - 1.6, y + tip[1] * .5, x + tip[0], y + tip[1], x + tip[0] * .5 + 1.8, y + tip[1] * .4, x + 2, y + 2);
        }
        shape(c, ramp("14205c 3454dc 6c94ff b8d0ff"), 2.4, x, y + 2, x + 5, y - 3, x + 11, y - 1.4, x + 5, y + 1);
        shape(c, ramp("0c2c14 2c7434 5cac4c e85c5c"), 2.6, x + 4, y + 1, x + 3, y + 5, x - 4, y + 5.4, x - 13, y + 1.6, x - 4, y + 1);
      }
      case "flytrap" -> {
        int[] red = ramp("4c0818 b01c3c f04c64 ff98a0");
        int[] skin = ramp("0c2c14 3c8438 78c050 b8e880");
        ball(c, x, y + 2.6, 8.4, 5, skin);
        ball(c, x, y + .4, 6.8, 3.4, red);
        ball(c, x, y - 5.4, 7.6, 3.6, skin);
        for (int i = -3; i <= 3; i++) {
          c.rect((int) Math.round(x + i * 2.1), (int) Math.round(y - 3.4 + Math.abs(i) * .3), 1, 2, rgb("fffff0"));
          c.rect((int) Math.round(x + i * 2.1 + .8), (int) Math.round(y + 2.8 - Math.abs(i) * .6), 1, 2, rgb("fffff0"));
        }
        c.px(x - 3, y - 6, rgb("d8f8a0"));
        for (int side : new int[] {-1, 1}) {
          ball(c, x + side * 9.4, y + 11, 3, 2.2, skin);
          c.rect((int) Math.round(x + side * 9.4 - 1), (int) Math.round(y + 11), 3, 1, red[2]);
        }
      }
      case "starflower" -> {
        shine(c, x, y, 14, rgb("ffd050"));
        Decoration.outlined(c, rgb("5c3408"), layer -> Shape.fill(layer, Shape.star(x, y, 10.4, 4.8), ramp("b87818 f0b838 ffe080 fff8d0 ffffff"), (px, py) -> 3 - (px - x + py - y) * .16));
        ball(c, x, y, 2.2, 2.2, ramp("a84808 f47c20 ffac48 ffe0a0"));
        for (int i = 0; i < 5; i++) {
          double turn = Math.toRadians(-90 + i * 72);
          c.px(x + Math.cos(turn) * 6, y + Math.sin(turn) * 6, rgb("ffffff"));
        }
      }
      case "fireflower" -> {
        shine(c, x, y, 14, rgb("ff7020"));
        int[] flame = ramp("5c0c04 d43410 ff7c20 ffc040 fff4a8");
        for (double[] tip : new double[][] {{-9, -3}, {9, -3.6}, {-5.6, -9}, {6, -8.6}, {0, -11}}) {
          shape(c, flame, 3.4, x - 3, y + 4, x + tip[0] * .8 - 2, y + tip[1] * .3, x + tip[0], y + tip[1], x + tip[0] * .6 + 2.2, y + tip[1] * .2, x + 3, y + 4);
        }
        ball(c, x, y + 2, 5, 4.4, flame);
        ball(c, x, y + 2.6, 2.6, 2.6, ramp("ff9c28 ffd048 fff080 ffffff"));
      }
      default -> {
        shine(c, x, y, 14, rgb("48c8f0"));
        for (int i = 0; i < 6; i++) {
          double turn = Math.toRadians(i * 60 - 90);
          double side = turn + Math.PI / 2;
          double mx = x + Math.cos(turn) * 5;
          double my = y + Math.sin(turn) * 5;
          int[] ice = i % 2 == 0 ? ramp("0c4470 48b8ec a4ecff ffffff") : ramp("0c4470 2c94d0 74d4f8 e0faff");
          Decoration.outlined(c, ice[0], layer -> Shape.smooth(layer, Shape.polygon(x, y, mx + Math.cos(side) * 2.7, my + Math.sin(side) * 2.7, x + Math.cos(turn) * 10.4, y + Math.sin(turn) * 10.4,
              mx - Math.cos(side) * 2.7, my - Math.sin(side) * 2.7), ice, (px, py) -> 2.4 - (px - x) * .1));
        }
        ball(c, x, y, 2.2, 2.2, ramp("2c94d0 a4ecff ffffff ffffff"));
      }
    }
  }

  // --- everything that grows in its own way ---

  private static void wheat(Canvas c, int stage, int sway) {
    int[] stalk = stage == 4 ? ramp("5c3c08 b88828 e4b848 fce080") : ramp("0c2c14 3c7c2c 68b044 a4dc70");
    double high = new double[] {0, 9, 17, 26, 31}[stage];
    for (int i = 0; i < 5; i++) {
      double x = MIDDLE + (i - 2) * 3.6;
      double top = GROUND - high + Math.abs(i - 2) * 2 + i % 2;
      double tip = x + (i - 2) * 1.6 + sway * 1.4;
      Decoration.outlined(c, stalk[0], layer -> Plants.branch(layer, (int) Math.round(x), (int) GROUND, (int) Math.round(x), (int) ((GROUND + top) / 2), (int) Math.round(tip), (int) top, 1.2, 1, new int[] {stalk[1], stalk[2], stalk[3]}));
      if (stage > 2) {
        Decoration.outlined(c, stalk[0], layer -> {
          for (int row = 0; row < 5; row++) {
            layer.rect((int) Math.round(tip) - 1, (int) top - 1 + row * 2, 3, 2, stalk[row % 2 == 0 ? 2 : 1]);
            layer.px((int) Math.round(tip) - 1, (int) top - 1 + row * 2, stalk[3]);
          }
          layer.px((int) Math.round(tip), (int) top - 2, stalk[3]);
          layer.px((int) Math.round(tip), (int) top - 3, stalk[2]);
        });
      }
    }
  }

  private static void corn(Canvas c, int stage, int sway) {
    double high = new double[] {0, 9, 18, 30, 37}[stage];
    double top = GROUND - high;
    double x = MIDDLE;
    stem(c, x, GROUND, 0, x + sway, top, stage > 2 ? 2.2 : 1.5);
    int leaves = stage + 1;
    for (int i = 0; i < leaves; i++) {
      int side = i % 2 == 0 ? 1 : -1;
      double from = GROUND - 2 - high * .82 * i / leaves;
      Blooms.leaf(c, x, from, -90 + side * (48 + i * 3 + sway * 4), 9 + stage * 1.3, 2.8, LEAF);
    }
    if (stage > 2) {
      int[] tassel = ramp("5c3c08 b88828 f0c858");
      Decoration.outlined(c, tassel[0], layer -> {
        for (int i = -2; i <= 2; i++) {
          for (int row = 0; row < 5; row++) {
            layer.px(x + sway + i * row * .4, top - row, tassel[1 + (row + i & 1)]);
          }
        }
      });
      int[] cob = stage == 3 ? ramp("0c2c14 3c8438 68b04c a8dc78") : ramp("6c4404 e0a418 ffd040 fff09c");
      for (int side : new int[] {-1, 1}) {
        double cy = GROUND - high * (side < 0 ? .42 : .6);
        ball(c, x + side * 4, cy, 2.6, 5, cob);
        if (stage == 4) {
          for (int row = -3; row < 3; row++) {
            c.px(x + side * 4 + (row & 1), cy + row, cob[1]);
          }
          shape(c, STEM, 3, x + side * 1.4, cy, x + side * 4, cy + 1.6, x + side * 6.8, cy, x + side * 5, cy + 6, x + side * 2, cy + 6);
        }
      }
    }
  }

  private static void bamboo(Canvas c, int stage, int sway) {
    int[] cane = ramp("1c3c0c 5c8c28 94c044 d0ec84");
    int count = stage == 1 ? 1 : stage == 2 ? 2 : 3;
    double[] tall = {0, 9, 19, 30, 40};
    double[][] places = {{0, 1}, {-6.4, .78}, {6, .62}};
    for (int i = count - 1; i >= 0; i--) {
      int x = (int) Math.round(MIDDLE + places[i][0]);
      int high = (int) (tall[stage] * places[i][1]);
      Decoration.outlined(c, cane[0], layer -> {
        for (int row = 0; row < high; row++) {
          int shift = row > high * 2 / 3 ? sway : 0;
          boolean knot = row % 7 == 6;
          layer.rect(x - 1 + shift, (int) GROUND - row, 3, 1, knot ? cane[3] : cane[2]);
          layer.px(x + 1 + shift, (int) GROUND - row, cane[1]);
          layer.px(x - 1 + shift, (int) GROUND - row, cane[3]);
          if (row % 7 == 0 && row > 0) {
            layer.rect(x - 1 + shift, (int) GROUND - row, 3, 1, cane[1]);
          }
        }
      });
      for (int leaf = 0; leaf < stage; leaf++) {
        int side = (leaf + i) % 2 == 0 ? 1 : -1;
        Blooms.leaf(c, x + side + sway * .6, GROUND - high + leaf * 6, side > 0 ? 14 + sway * 6 : 166 - sway * 6, 6.4, 2.2, LEAF);
      }
    }
  }

  private static void lavender(Canvas c, int stage, int sway) {
    int[] violet = ramp("341c64 7044bc 9c74e8 ccacff f0e4ff");
    double high = new double[] {0, 8, 15, 22, 27}[stage];
    for (int i : new int[] {0, 4, 1, 3, 2}) {
      double x = MIDDLE + (i - 2) * 1.6;
      double tip = MIDDLE + (i - 2) * 5 + sway;
      double top = GROUND - high + Math.abs(i - 2) * 2.4;
      stem(c, x, GROUND, (tip - x) * .3, tip, top, 1.1);
      if (stage < 3) {
        Blooms.leaf(c, x, GROUND - 2, -90 + (i - 2) * 26, high * .8, 1.6, LEAF);
        continue;
      }
      Decoration.outlined(c, violet[0], layer -> {
        int rows = stage == 3 ? 4 : 6;
        for (int row = 0; row < rows; row++) {
          int left = (int) Math.round(tip) - 1;
          int y = (int) Math.round(top) - 2 + row * 2;
          layer.rect(left, y, 3, 2, violet[stage == 3 ? 1 : 2]);
          layer.px(left + row % 2 * 2, y, violet[3]);
          layer.px(left + 1, y + 1, violet[1]);
        }
        layer.px((int) Math.round(tip), (int) Math.round(top) - 3, violet[3]);
      });
    }
  }

  private static void bush(Canvas c, String kind, int stage, int sway) {
    double r = new double[] {0, 6, 9, 11, 12}[stage];
    boolean tomato = kind.equals("tomato") || kind.equals("raspberry") || kind.equals("eggplant");
    double x = MIDDLE;
    double high = tomato ? new double[] {0, 7, 15, 25, 31}[stage] : r * .7;
    if (tomato && stage > 1) {
      Decoration.outlined(c, rgb("34180c"), layer -> {
        layer.rect((int) x + 2, (int) (GROUND - high - 3), 2, (int) high + 3, rgb("94643c"));
        layer.rect((int) x + 2, (int) (GROUND - high - 3), 1, (int) high + 3, rgb("c0905c"));
      });
      stem(c, x, GROUND, -1, x + sway * .5, GROUND - high, 1.6);
      for (int i = 0; i < stage + 2; i++) {
        int side = i % 2 == 0 ? 1 : -1;
        Blooms.leaf(c, x, GROUND - 2 - high * .9 * i / (stage + 1), side > 0 ? -22 + sway * 4 : 202 - sway * 4, 8.6, 4.6, LEAF);
      }
    } else {
      for (int i : new int[] {-4, 4, -3, 3, -2, 2, -1, 1, 0}) {
        Blooms.leaf(c, x + i * .5, GROUND - 1, -90 + i * 21 + sway * 2, r * (1 - Math.abs(i) * .03), r * .36, LEAF);
      }
    }
    if (stage < 3) {
      return;
    }
    boolean ripe = stage == 4;
    switch (kind) {
      case "strawberry" -> {
        int[] red = ripe ? ramp("5c0810 c01c28 f03c40 ff908c") : ramp("4c5c14 a4b03c d8e080 f8ffc8");
        for (double[] at : new double[][] {{-7.6, -5}, {.4, -9}, {8, -5.6}, {-3, -2}, {5, -1.6}}) {
          double fy = GROUND + at[1];
          shape(c, red, 2.8, x + at[0] - 2.6, fy - 2, x + at[0] + 2.6, fy - 2, x + at[0] + 2.2, fy + .6, x + at[0], fy + 3, x + at[0] - 2.2, fy + .6);
          c.rect((int) Math.round(x + at[0] - 1), (int) Math.round(fy - 3), 3, 1, STEM[3]);
          c.px(x + at[0], fy, rgb("ffe890"));
          c.px(x + at[0] - 1, fy + 1, rgb("ffe890"));
        }
      }
      case "tomato" -> {
        int[] red = ripe ? ramp("5c0c08 c82818 f45034 ffa88c") : ramp("2c4c10 6c9c30 a0cc50 d8f49c");
        for (double[] at : new double[][] {{-5, -7}, {6, -11.4}, {-6, -16}, {5, -20.6}, {-1.6, -25}}) {
          ball(c, x + at[0], GROUND + at[1], 3, 2.8, red);
          c.rect((int) Math.round(x + at[0] - 1), (int) Math.round(GROUND + at[1] - 3), 3, 1, STEM[2]);
        }
      }
      case "raspberry" -> {
        int[] pink = ripe ? ramp("5c0828 c41c54 f04c7c ffa8c0") : ramp("4c5c1c a0b048 d0dc80 f4fcc0");
        for (double[] at : new double[][] {{-5.4, -6}, {6, -9.4}, {-6.4, -14}, {5.4, -18.6}, {-3, -23}, {3, -3}}) {
          double fx = x + at[0];
          double fy = GROUND + at[1];
          ball(c, fx, fy, 2.8, 3.4, pink);
          for (int row = -2; row <= 2; row += 2) {
            c.px(fx + (row == 0 ? 1 : 0), fy + row, pink[3]);
            c.px(fx - (row == 0 ? 1 : 2), fy + row, pink[1]);
          }
          c.rect((int) Math.round(fx - 1), (int) Math.round(fy - 4), 3, 1, STEM[3]);
        }
      }
      case "eggplant" -> {
        int[] violet = ripe ? ramp("1c0c30 4c2470 7c44ac c4a0e8") : ramp("2c4418 6c9438 a0c860 d8f4a0");
        for (double[] at : new double[][] {{-6, -8}, {6.4, -11}, {-5, -19}, {5, -21}}) {
          double fx = x + at[0];
          double fy = GROUND + at[1];
          ball(c, fx, fy, 2.8, 4.6, violet);
          c.rect((int) Math.round(fx - 1), (int) Math.round(fy - 5), 3, 2, STEM[3]);
          c.px(fx - 1, fy - 1, violet[3]);
        }
      }
      case "chili" -> {
        int[] red = ripe ? ramp("5c0804 d02414 fc5030 ffb088") : ramp("2c4c10 6c9c30 a0cc50 d8f49c");
        for (double[] at : new double[][] {{-8.6, -6}, {-3.4, -9}, {2.6, -8.4}, {8, -7}, {-6, -1.6}, {5.4, -2}}) {
          double fx = x + at[0];
          double fy = GROUND + at[1];
          shape(c, red, 3, fx - 1.6, fy - 2.6, fx + 1.6, fy - 2.6, fx + 1.8, fy + 1, fx + 2.4, fy + 3.6, fx + .2, fy + 2);
          c.px(fx, fy - 3, STEM[3]);
          c.px(fx, fy - 4, STEM[3]);
        }
      }
      case "blueberry" -> {
        int[] blue = ripe ? ramp("141c4c 3448a4 5c78d8 b0c8ff") : ramp("44304c 8c6c94 bc9cc0 e8d8ec");
        for (double[] at : new double[][] {{-8, -4}, {-5, -7}, {-1, -10}, {3, -7}, {7.6, -8}, {8, -3}, {1, -3}, {-3, -3.4}, {4.4, -11.4}, {-7.4, -10}}) {
          ball(c, x + at[0], GROUND + at[1], 2, 2, blue);
          c.px(x + at[0], GROUND + at[1] - 1, blue[0]);
        }
      }
      default -> {
        int[][] heads = {ripe ? ramp("24386c 5c80d0 8cb0f8 bcd4ff f4f8ff") : ramp("2c5420 68a048 98c870 c8e8a4 f0ffdc"), ripe ? ramp("5c2464 b060c0 e098ec f8c8ff fff4ff") : ramp("2c5420 68a048 98c870 c8e8a4 f0ffdc")};
        for (double[] at : new double[][] {{-6.8, -9, 0}, {7, -9.6, 1}, {0, -14.6, 0}}) {
          int[] tones = heads[(int) at[2]];
          double size = ripe ? 6 : 4;
          Decoration.outlined(c, tones[0], layer -> Shape.fill(layer, Shape.ellipse(x + at[0], GROUND + at[1], size, size * .9), tones, (px, py) -> {
            int cell = Math.floorMod(px + py / 2, 3) + Math.floorMod(py, 3);
            return 2.5 - (px - x - at[0] + py - GROUND - at[1]) * .16 + (cell == 1 ? 1 : cell == 3 ? -1.1 : 0);
          }));
        }
      }
    }
  }

  private static void creeper(Canvas c, String kind, int stage, int sway) {
    double x = MIDDLE;
    double[] reach = {0, 6, 9, 11, 12};
    for (int i : new int[] {-3, 3, -2, 2, -1, 1}) {
      Blooms.leaf(c, x + i, GROUND - 1, -90 + i * 26 + sway * 2, reach[stage] * (1.1 - Math.abs(i) * .05), reach[stage] * .4, LEAF);
    }
    if (stage < 3) {
      return;
    }
    boolean pumpkin = kind.equals("pumpkin");
    double r = stage == 3 ? 5 : 9.6;
    double cy = GROUND - r * .72;
    int[] skin = pumpkin ? stage == 3 ? ramp("3c4c10 849c2c b8c84c e4ec94") : ramp("5c2004 b84c0c ec7c1c ffac48 ffdca0") : ramp("0c3414 1c6c2c 3ca044 80d070 c8f8b0");
    Decoration.outlined(c, skin[0], layer -> Shape.smooth(layer, Shape.ellipse(x, cy, r, r * .74), skin, (px, py) -> {
      double side = (px - x) / r;
      double light = skin.length - 2.2 - side * .9 - (py - cy) / r * 1.3;
      if (pumpkin) {
        double rib = Math.abs(Math.sin(side * 4.6));
        return Math.max(1, light + (rib < .3 ? -1.3 : .1));
      }
      double stripe = Math.sin(side * 9 + Math.sin(py * 1.1) * .5);
      return Math.max(1, light + (stripe > .2 ? 1 : -.9));
    }));
    Decoration.outlined(c, STEM[0], layer -> {
      int top = (int) Math.round(cy - r * .74);
      layer.rect((int) x, top - 2, 2, 3, STEM[2]);
      layer.rect((int) x + 1, top - 3, 2, 1, STEM[3]);
    });
    if (stage == 4) {
      blossom(c, x - 11, GROUND - 6, 5, 3.6, .4, -90, pumpkin ? ramp("7c4c04 f0a818 ffd840 fff4a0 ffffff") : ramp("6c5c18 f0d850 fff490 ffffff ffffff"), ramp("e08010 ffc030"), 1.1);
      Blooms.leaf(c, x + 5, GROUND, -14, 8, 4, LEAF);
    }
  }

  private static void mushrooms(Canvas c, String kind, int stage) {
    boolean glows = kind.equals("glowshroom");
    int[] cap = glows ? ramp("0c2c5c 1c7cb4 38c4e0 90f4f4 f0ffff") : ramp("4c0810 b01c20 e8382c ff7c60 ffc4a8");
    int[] stalk = glows ? ramp("243c5c 7c9cc4 b8d4f0 f0faff") : ramp("6c5440 d0bc98 f4e8cc ffffff");
    double[] size = {0, .3, .5, .76, 1};
    double[][] places = {{0, 1}, {-9.6, .5}, {9, .62}};
    if (glows && stage > 2) {
      shine(c, MIDDLE, GROUND - 19 * size[stage], 15, rgb("38b8e8"));
    }
    for (int i = 2; i >= 0; i--) {
      double s = size[stage] * places[i][1];
      if (s < .24 && i > 0) {
        continue;
      }
      double x = MIDDLE + places[i][0] * Math.max(.5, size[stage]);
      double top = GROUND - 27 * s;
      Decoration.outlined(c, stalk[0], layer -> Shape.smooth(layer, Shape.polygon(x - 2.4 * s - .4, top + 6 * s, x + 2.4 * s + .4, top + 6 * s, x + 3.6 * s + .6, GROUND, x - 3.6 * s - .6, GROUND), stalk, (px, py) -> 2.4 - (px - x) * .4));
      Decoration.outlined(c, cap[0], layer -> {
        for (int py = (int) (top - 3 * s); py <= top + 9 * s; py++) {
          double part = (py - top + 3 * s) / (12 * s);
          double half = 11 * s * Math.sqrt(Math.max(0, 1 - Math.pow(1 - part, 2)));
          for (int px = (int) Math.round(x - half); px <= x + half; px++) {
            boolean below = part > .86;
            layer.px(px, py, below ? stalk[1] : cap[Math.max(1, Math.min(4, (int) Math.round(3.5 - part * 1.8 - (px - x) / (11 * s) * .9)))]);
          }
        }
      });
      if (s > .4) {
        for (double[] dot : new double[][] {{-5, 3, 1.4}, {1, 0, 1.6}, {6, 4, 1.3}, {-1, 5.6, 1}}) {
          Shape spot = Shape.ellipse(x + dot[0] * s, top + dot[1] * s, dot[2] * s + .3, dot[2] * s + .1);
          Shape.fill(c, spot, new int[] {rgb(glows ? "f0ffff" : "fff4e8"), rgb("ffffff")}, (px, py) -> 1);
        }
      }
    }
    if (glows && stage == 4) {
      for (int[] spark : new int[][] {{4, 12}, {30, 9}, {26, 24}, {7, 26}}) {
        Decoration.sparkle(c, spark[0], spark[1], 2, rgb("ffffff"), rgb("78ecf8"));
      }
    }
  }

  private static void carrots(Canvas c, int stage, int sway) {
    int[] orange = ramp("6c2404 d8600c ff9028 ffc070");
    double high = new double[] {0, 8, 14, 19, 22}[stage];
    double[] places = stage < 3 ? new double[] {0} : new double[] {-8, 8, 0};
    for (double at : places) {
      double x = MIDDLE + at;
      double lift = stage == 4 ? 5 : stage == 3 ? 2.4 : 0;
      if (lift > 0) {
        shape(c, orange, 3, x - 3.4, GROUND - lift, x + 3.4, GROUND - lift, x + 2.6, GROUND + 1, x - 2.6, GROUND + 1);
        c.rect((int) Math.round(x), (int) Math.round(GROUND - lift + 2), 2, 1, orange[1]);
      }
      double tall = at == 0 ? high : high * .8;
      for (int i : new int[] {-2, 2, -1, 1, 0}) {
        double tipX = x + i * tall * .24 + sway * .6;
        double tipY = GROUND - lift - tall + Math.abs(i) * 1.6;
        stem(c, x, GROUND - lift, i * tall * .05, tipX, tipY, 1);
        for (int leaf = 1; leaf < 5; leaf++) {
          double part = leaf / 4.0;
          double lx = x + (tipX - x) * part;
          double ly = GROUND - lift + (tipY - GROUND + lift) * part;
          c.px(lx - 1, ly, STEM[3]);
          c.px(lx + 1, ly - 1, STEM[4]);
          c.px(lx - 2, ly - 1, STEM[2]);
          c.px(lx + 2, ly - 2, STEM[3]);
        }
      }
    }
  }

  private static void cabbage(Canvas c, int stage) {
    double r = new double[] {0, 5, 8, 11, 13}[stage];
    int[] outer = ramp("0c3420 1c6c44 389c5c 74cc80 c4f4b0");
    int[] inner = ramp("2c6c34 74b454 a8dc7c d8f8b0 f8ffe0");
    int[] leaf = {outer[0], outer[1], outer[2], outer[3], outer[4], outer[4]};
    for (int i : new int[] {-4, 4, -3, 3, -2, 2, -1, 1}) {
      Blooms.leaf(c, MIDDLE + i * .6, GROUND - 1, -90 + i * 21, r * .92, r * .42, leaf);
    }
    if (stage < 3) {
      return;
    }
    double size = stage == 3 ? 5.4 : 8;
    double cy = GROUND - size * .84;
    Decoration.outlined(c, inner[0], layer -> Shape.smooth(layer, Shape.ellipse(MIDDLE, cy, size, size * .86), inner, (px, py) -> {
      double side = (px - MIDDLE) / size;
      double up = (py - cy) / size;
      // Leaves that lie around each other, with a light rib in the middle.
      double fold = Math.abs(Math.sin(side * 3.6 + up * 1.2));
      return Math.max(1, 3 - side * .6 - up * 1.1 + (fold < .22 ? 1.1 : fold > .93 ? -1.2 : 0));
    }));
  }

  private static void pineapple(Canvas c, int stage, int sway) {
    double r = new double[] {0, 8, 12, 14, 15}[stage];
    int[] blade = {rgb("0c3424"), rgb("1c6444"), rgb("389468"), rgb("70c490"), rgb("b8f0c0"), rgb("b8f0c0")};
    for (int i : new int[] {-4, 4, -3, 3, -2, 2, -1, 1}) {
      Blooms.leaf(c, MIDDLE + i * .7, GROUND - 1, -90 + i * 20 + sway * 2, r, 1.9, blade);
    }
    if (stage < 3) {
      return;
    }
    boolean ripe = stage == 4;
    int[] skin = ripe ? ramp("5c2c04 c07c10 f0b028 ffdc68 fff8b8") : ramp("2c3c10 6c8428 9cb440 c8dc70 f0fcb0");
    double high = ripe ? 8 : 5;
    double cy = GROUND - 7 - high;
    for (int i : new int[] {-2, 2, -1, 1, 0}) {
      Blooms.leaf(c, MIDDLE + i, cy - high + 2, -90 + i * 25 + sway * 3, ripe ? 11 : 7, 1.8, blade);
    }
    Decoration.outlined(c, skin[0], layer -> Shape.smooth(layer, Shape.ellipse(MIDDLE, cy, high * .72, high), skin, (px, py) -> {
      int grid = Math.floorMod(px + py, 4) == 0 || Math.floorMod(px - py, 4) == 0 ? -1 : 0;
      return Math.max(1, 3 - (px - MIDDLE) * .16 - (py - cy) * .08 + grid);
    }));
  }

  private static void cactus(Canvas c, int stage) {
    int[] skin = ramp("0c3420 1c6c3c 34a054 78d47c c4f8b0");
    double x = MIDDLE;
    double high = new double[] {0, 8, 16, 24, 30}[stage];
    double half = new double[] {0, 3, 4, 5, 5.6}[stage];
    if (stage > 2) {
      for (int side : new int[] {-1, 1}) {
        double from = GROUND - high * (side < 0 ? .34 : .5);
        double up = from - high * (stage == 4 ? .36 : .22);
        ribs(c, skin, Shape.roundBox(x + (side < 0 ? -11.4 : 0), from - 2.4, x + (side < 0 ? 0 : 11.4), from + 2.4, 2.4), x + side * 6, 6);
        ribs(c, skin, Shape.roundBox(x + side * 9.4 - 2.6, up, x + side * 9.4 + 2.6, from + 2.4, 2.6), x + side * 9.4, 2.6);
      }
    }
    ribs(c, skin, Shape.roundBox(x - half, GROUND - high, x + half, GROUND, half), x, half);
    for (int row = 3; row < high - 2; row += 5) {
      for (int side : new int[] {-1, 0, 1}) {
        c.px(x + side * half * .62, GROUND - row - (side == 0 ? 2 : 0), rgb("fffce0"));
      }
    }
    if (stage == 4) {
      blossom(c, x, GROUND - high - 1, 7, 5, .4, -90, ramp("6c1040 dc3c84 ff78b0 ffb8d8 ffffff"), ramp("f0b020 ffe068"), 1.5);
      blossom(c, x - 9.4, GROUND - high * .72, 5, 3.2, .4, -90, ramp("6c1040 dc3c84 ff78b0 ffb8d8 ffffff"), ramp("f0b020 ffe068"), 1);
    }
  }

  private static void ribs(Canvas c, int[] skin, Shape shape, double middle, double half) {
    Decoration.outlined(c, skin[0], layer -> Shape.smooth(layer, shape, skin, (px, py) -> {
      double side = (px - middle) / half;
      return Math.max(1, 2.7 - side * 1.1 + (Math.floorMod(px, 3) == 0 ? -.9 : .1));
    }));
  }
}
