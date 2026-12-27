package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** The watering can of the garden, and everything that grows on its meadow without a gardener. */
final class GardenTools {

  /** Pictures of the can, from upright to pouring. */
  static final int TILTS = 4;
  static final int CAN = 48;
  private static final double[] TILT = {0, 13, 26, 36};
  /** Everybody chooses one of them. The same order as in the addon. */
  private static final String[] CANS = {"red", "blue", "green", "yellow", "pink", "copper", "night", "ice", "gold", "rainbow"};
  /** Kinds of wild plants, each in a square of this size. */
  static final int WILD = 16;
  static final int WILD_SIZE = 32;
  /** Size of one can as an icon. */
  private static final int ICON = 24;
  private static final int[] GREEN = ramp("0c3018 1c5c28 34883c 60b450 a0dc78");

  private GardenTools() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas cans = new Canvas(CAN * TILTS, CAN * CANS.length);
    for (int kind = 0; kind < CANS.length; kind++) {
      for (int i = 0; i < TILTS; i++) {
        cans.over(can(CANS[kind], TILT[i]), i * CAN, kind * CAN);
      }
    }
    all.put("garden_can", cans.image());
    Canvas wild = new Canvas(WILD_SIZE * WILD, WILD_SIZE);
    for (int i = 0; i < WILD; i++) {
      wild.over(wild(i), i * WILD_SIZE, 0);
    }
    all.put("garden_wild", wild.image());
    Canvas signs = new Canvas(ICON * CANS.length, ICON);
    for (int kind = 0; kind < CANS.length; kind++) {
      signs.over(sign(CANS[kind]).centered(), kind * ICON, 0);
    }
    all.put("garden_can_icons", signs.image());
  }

  /** Something of the can in its own upright measures. The color is 0 where there is nothing. */
  private interface Piece {
    int color(double x, double y);
  }

  /** The metal of the handle and the mouth. */
  private static int[] brass(String kind) {
    int[] silver = ramp("28304c 6c7c9c a8b8d4 dce8f8 ffffff");
    int[] gold = ramp("4c2c08 a86c18 e4a838 ffdc78 fff8d0");
    return switch (kind) {
      case "blue", "night", "gold", "rainbow" -> silver;
      case "ice" -> ramp("1c4c7c 60a8dc a8e0fc e0f8ff ffffff");
      case "copper" -> ramp("2c1c14 5c4030 8c6850 c09878 e8ccb0");
      default -> gold;
    };
  }

  /** The metal of the can itself. */
  private static int[] tin(String kind) {
    return switch (kind) {
      case "blue" -> ramp("0c1c4c 1c4ca4 3c84e0 78b8fc c4e4ff");
      case "green" -> ramp("0c3418 1c7034 3cac50 7cdc78 ccf8b4");
      case "yellow" -> ramp("5c3404 d0900c fcc82c ffe870 fffac8");
      case "pink" -> ramp("6c1444 cc4c8c fc88bc ffb8d8 ffe8f4");
      case "copper" -> ramp("3c1808 8c4820 c87840 eca468 ffd8a8");
      case "night" -> ramp("0c0c24 24245c 3c3c8c 6464bc a0a0ec");
      case "ice" -> ramp("14406c 4ca0d8 94d8fc d0f4ff ffffff");
      case "gold" -> ramp("5c3404 b87810 f0b028 ffdc6c fffcc8");
      case "rainbow" -> ramp("34204c 985ce8 409cf0 80e080 fff068");
      default -> ramp("4c0c1c 9c1c30 d83c44 f86c60 ffb09c");
    };
  }

  /** The can as an icon for a button: only its shape and its colors. */
  private static Canvas sign(String kind) {
    Canvas c = new Canvas(ICON, ICON);
    int[] tin = tin(kind);
    int[] brass = brass(kind);
    int dark = Palette.mix(tin[0], 0, .35);
    int[] rainbow = {rgb("f05060"), rgb("f8a030"), rgb("f8e050"), rgb("50c868"), rgb("409cf0"), rgb("985ce8")};
    Shape back = (x, y) -> Math.abs(Math.hypot((x - 17.4) / .9, y - 14) - 5) < 1.5 && x > 17;
    Shape top = (x, y) -> Math.abs(Math.hypot((x - 13) / 1.05, (y - 9.6) / 1.35) - 4.8) < 1.3 && y < 9.6;
    Decoration.outlined(c, Palette.mix(brass[0], 0, .3), layer -> Shape.smooth(layer, back.and(top), brass, (x, y) -> y < 8 ? 3.4 : 2.6));
    Decoration.outlined(c, dark, layer -> {
      Shape.smooth(layer, Shape.line(3.6, 7.6, 10, 17.4, 3), tin, (x, y) -> 2.8);
      Shape.smooth(layer, Shape.line(1.4, 8.8, 6, 4.8, 3.4), brass, (x, y) -> 3.4);
      for (int y = 9; y < 22; y++) {
        int half = y == 9 || y == 21 ? 5 : 6;
        for (int dx = -half; dx <= half; dx++) {
          double light = dx < -3 ? 3.6 : dx < 2 ? 3 : dx < 4 ? 2 : 1.4;
          layer.px(13 + dx, y, kind.equals("rainbow") ? rainbow[Math.min(5, (y - 9) / 2)] : tone(tin, y == 9 ? 4 : light));
        }
      }
    });
    c.rect(8, 18, 11, 1, brass[3]);
    c.rect(8, 11, 2, 5, Palette.mix(tin[4], 0xFFFFFFFF, .4));
    return c;
  }

  /** Can with two rings, a picture on its belly, and handles out of metal. It leans to the left by some degrees. */
  private static Canvas can(String kind, double degrees) {
    Canvas c = new Canvas(CAN, CAN);
    int[] brass = brass(kind);
    int[] tin = tin(kind);
    int[] cream = switch (kind) {
      case "blue", "ice", "rainbow" -> ramp("4c6c9c b8d0f0 f0f8ff ffffff");
      case "night" -> ramp("5c5c94 b8b8f0 e8e8ff ffffff");
      case "yellow" -> ramp("1c1008 2c1c10 4c3420 7c5c40");
      case "gold" -> ramp("5c0c1c a81c34 e03c50 ff8c90");
      case "copper" -> ramp("1c4c44 3c8c7c 6cc0a8 a8ecd4");
      default -> ramp("7c5c4c d0b494 f8e8cc ffffff");
    };
    double cos = Math.cos(Math.toRadians(-degrees));
    double sin = Math.sin(Math.toRadians(-degrees));
    // The handle over the opening and the one at the back.
    Piece handles = (x, y) -> {
      double top = Math.hypot((x - 28) / 1.0, (y - 17) / 1.15);
      double back = Math.hypot((x - 35) / .82, y - 25);
      if (y < 17 && top > 6.4 && top < 8.8) {
        return brass[x < 25 ? 4 : y < 10 ? 3 : 2];
      }
      if (x > 35 && back > 7 && back < 9.6) {
        return brass[y < 20 ? 3 : y < 28 ? 2 : 1];
      }
      return 0;
    };
    Piece spout = (x, y) -> {
      double part = (21 - x) / 14.0;
      if (part >= 0 && part <= 1) {
        double middle = 31 - part * 17;
        double half = 2.6 - part * .9;
        double off = y - middle;
        if (Math.abs(off) <= half) {
          return tin[off < -half * .3 ? 4 : off < half * .4 ? 3 : 1];
        }
      }
      // The strut that holds it.
      return x > 14 && x < 22 && Math.abs(y - 20.6) < .8 ? brass[2] : 0;
    };
    Piece rose = (x, y) -> {
      // Along and across the end of the spout.
      double along = (7.4 - x) * .64 + (14 - y) * .77;
      double across = (x - 7.4) * .77 - (y - 14) * .64;
      if (along < -1 || along > 3.4 || Math.abs(across) > 2 + along * 1.05) {
        return 0;
      }
      if (along > 2.2) {
        return Math.floorMod((int) Math.round(across), 2) == 0 ? brass[1] : brass[4];
      }
      return brass[across < -1 ? 3 : across < 1.6 ? 2 : 1];
    };
    Piece belly = (x, y) -> {
      double half = 8.2 + (y - 17) * .09;
      double side = (x - 28) / half;
      double bottom = 36 + Math.sqrt(Math.max(0, 1 - side * side)) * 1.8;
      double upper = 17 - Math.sqrt(Math.max(0, 1 - side * side)) * 2;
      if (Math.abs(side) > 1 || y > bottom || y < upper) {
        return 0;
      }
      double front = 17 + Math.sqrt(Math.max(0, 1 - side * side)) * 2;
      if (y < front) {
        // The opening: dark inside, and half of it has a cover.
        return x < 27 ? rgb("2c0812") : y < front - 2.4 ? tin[3] : tin[2];
      }
      int shade = side < -.72 ? 3 : side < -.3 ? 4 : side < .25 ? 3 : side < .7 ? 2 : 1;
      if (y < front + 2) {
        return cream[Math.max(1, Math.min(3, shade - 1))];
      }
      double low = y - bottom;
      if (low > -4.4 && low < -2.4) {
        return cream[Math.max(1, Math.min(3, shade - 1))];
      }
      int picture = emblem(kind, x - 27, y - 26);
      if (picture != 0) {
        return picture;
      }
      if (kind.equals("rainbow")) {
        int[] tones = GardenPlants.RAINBOW[Math.max(0, Math.min(5, (int) ((side + 1) * 3)))];
        return tones[Math.max(0, Math.min(3, shade - 1))];
      }
      return tin[Math.max(1, shade - 1 + (side < -.3 && side > -.6 ? 1 : 0))];
    };
    Piece[] pieces = {handles, spout, rose, belly};
    int[] edges = {brass[0], tin[0], brass[0], tin[0]};
    for (int i = 0; i < pieces.length; i++) {
      Piece piece = pieces[i];
      Decoration.outlined(c, edges[i], layer -> {
        for (int py = 0; py < CAN; py++) {
          for (int px = 0; px < CAN; px++) {
            double dx = px - 26;
            double dy = py - 26;
            int color = piece.color(26 + dx * cos + dy * sin, 26 - dx * sin + dy * cos);
            if (color != 0) {
              layer.px(px, py, color);
            }
          }
        }
      });
    }
    return c;
  }

  /** The small picture on the belly of a can, measured from its middle, or 0 beside it. */
  private static int emblem(String kind, double x, double y) {
    double far = Math.hypot(x, y);
    double turn = Math.atan2(y, x) / Math.TAU;
    switch (kind) {
      case "red" -> {
        double part = turn * 5;
        return far < 1.5 ? rgb("ffd84c") : far < 4.6 - Math.abs(part - Math.rint(part)) * 3.4 ? rgb(x + y > 1.6 ? "e4d4e0" : "ffffff") : 0;
      }
      case "blue" -> {
        // A drop.
        double half = y < 0 ? (y + 5) * .62 : Math.sqrt(Math.max(0, 9.6 - y * y));
        return y > -5 && y < 3.2 && Math.abs(x) < half ? rgb(x < -.6 && y > -1 ? "ffffff" : x > 1.2 ? "7cc8f4" : "c8f0ff") : 0;
      }
      case "green" -> {
        double u = x * .7 + y * .7;
        double v = y * .7 - x * .7;
        boolean leaf = Math.abs(v) < 5 && Math.abs(u) < 3.2 * Math.cos(v / 5 * Math.PI / 2);
        return !leaf ? 0 : Math.abs(u) < .7 ? rgb("5cb848") : rgb(u < 0 ? "f0ffd0" : "c4f08c");
      }
      case "yellow" -> {
        // A small bee.
        boolean body = Math.hypot(x / 4, (y - 1) / 2.6) < 1;
        boolean wing = Math.hypot(x - 1, (y + 2.6) / 1.3) < 2;
        return body ? Math.floorMod((int) Math.round(x), 3) == 0 ? rgb("2c1c10") : rgb("ffac18") : wing ? rgb("f0faff") : 0;
      }
      case "pink" -> {
        double lift = y + 1 - Math.sqrt(Math.abs(x)) * .8;
        return x * x + lift * lift * 1.2 < 14 ? rgb(x < -1 && y < 0 ? "ffe0ec" : x > 1.6 ? "c02468" : "ec3c84") : 0;
      }
      case "copper" -> {
        // Two rows of rivets.
        boolean rivet = Math.abs(Math.abs(y) - 3) < 1 && Math.floorMod((int) Math.round(x), 4) < 2;
        return rivet ? rgb(Math.floorMod((int) Math.round(x), 4) == 0 ? "ffe8c8" : "7c3c1c") : 0;
      }
      case "night" -> {
        if (far < 4.4 && Math.hypot(x - 2, y - 1) > 3.7) {
          return rgb("fff0a0");
        }
        return Math.abs(x - 3) + Math.abs(y + 1) < 1.3 || Math.abs(x - 1.6) + Math.abs(y - 3) < .9 ? rgb("ffffff") : 0;
      }
      case "ice" -> {
        double part = turn * 6;
        double beside = Math.abs(part - Math.rint(part)) * far;
        return far < 5 && (beside < .62 || Math.abs(far - 3.2) < .6 && beside < 1.4) ? rgb("2c7cc0") : 0;
      }
      case "gold" -> {
        double part = turn * 5 + .25;
        return far < 5 - Math.abs(part - Math.rint(part)) * 5.6 ? rgb(x + y < 0 ? "ff8c98" : "d02c44") : 0;
      }
      default -> {
        return 0;
      }
    }
  }

  // --- wild plants ---

  private static Canvas wild(int kind) {
    Canvas c = new Canvas(WILD_SIZE, WILD_SIZE);
    ArtRandom random = new ArtRandom(ArtRandom.seed("wild " + kind));
    int x = WILD_SIZE / 2;
    int ground = WILD_SIZE - 3;
    int[] leaf = {GREEN[0], GREEN[1], GREEN[2], GREEN[3], GREEN[4], GREEN[4]};
    switch (kind) {
      case 0 -> {
        // Fern.
        for (int i : new int[] {-4, 4, -3, 3, -2, 2, -1, 1, 0}) {
          Blooms.leaf(c, x, ground, -90 + i * 19, 14 - Math.abs(i) * .7, 2.6, leaf);
        }
      }
      case 1 -> Decoration.outlined(c, GREEN[0], layer -> Scenery.bush(layer, random, x, ground, 13, GREEN));
      case 2 -> {
        Decoration.outlined(c, GREEN[0], layer -> Scenery.bush(layer, random, x, ground, 14, ramp("14401c 246c2c 409840 74c058 b0e480")));
        dots(c, random, x, ground - 7, 10, 6, 9, "6c0c1c e83048 ff9ca0");
      }
      case 3 -> tuft(c, x, ground, 13, 9, GREEN, null);
      case 4 -> {
        tuft(c, x, ground, 6, 9, GREEN, null);
        patch(c, random, x, ground, 7, "f0f4ff ffffff", "ffcc30");
      }
      case 5 -> {
        tuft(c, x, ground, 6, 9, GREEN, null);
        patch(c, random, x, ground, 7, "f070a8 ffb0d0", "fff0a0");
      }
      case 6 -> tuft(c, x, ground, 19, 7, ramp("1c4420 34742c 5c9c3c 90c458 c8ec8c"), "7c4824");
      case 7 -> tuft(c, x, ground, 17, 8, ramp("3c4c1c 6c8430 9cb448 ccdc78 f0f8b8"), "f0d890");
      case 8 -> {
        for (int i : new int[] {-3, 3, -2, 2, -1, 1, 0}) {
          Blooms.leaf(c, x + i, ground, -90 + i * 25, 12, 4.4, new int[] {rgb("0c3420"), rgb("1c6848"), rgb("349468"), rgb("6cc894"), rgb("c0f4cc"), rgb("c0f4cc")});
        }
      }
      case 9 -> {
        Scenery.rock(c, x - 2, ground, 9, 9, ramp("2c2c34 54545f 7c7c88 a4a4b0 d0d0dc"), new int[] {GREEN[2], GREEN[3]});
        tuft(c, x + 9, ground, 7, 4, GREEN, null);
      }
      case 10 -> {
        tuft(c, x, ground, 6, 8, GREEN, null);
        for (int[] at : new int[][] {{-6, 8}, {5, 7}, {0, 11}}) {
          Decoration.outlined(c, rgb("3c0c10"), layer -> {
            layer.rect(x + at[0], ground - at[1] + 3, 2, at[1] - 3, rgb("f4e8cc"));
            layer.rect(x + at[0] - 2, ground - at[1] + 1, 6, 2, rgb("d83428"));
            layer.rect(x + at[0] - 1, ground - at[1], 4, 1, rgb("f46050"));
            layer.px(x + at[0], ground - at[1] + 1, rgb("ffffff"));
          });
        }
      }
      case 11 -> pot(c, x, ground, "f04858 ff98a0", "fff0a0", leaf);
      case 12 -> pot(c, x, ground, "8c78f0 c8bcff", "ffe070", leaf);
      case 13 -> {
        // Lavender grows out of one round cushion, and its tips lean to all sides.
        tuft(c, x, ground, 9, 9, ramp("243c34 3c6450 5c8c6c 8cb890 c4e0b8"), null);
        for (int i : new int[] {-4, 4, -3, 3, -2, 2, -1, 1, 0}) {
          double tall = 17 - Math.abs(i) * 1.5;
          double tipX = x + i * 2.9;
          Decoration.outlined(c, rgb("34205c"), layer -> {
            for (int row = 0; row < 7; row++) {
              double px = tipX - i * .12 * row;
              layer.px(px, ground - tall + row, rgb(row % 3 == 2 ? "7848c4" : "a478ec"));
              layer.px(px + (row % 2 == 0 ? 1 : -1), ground - tall + row, rgb(row % 2 == 0 ? "d0b4ff" : "8c5cd8"));
            }
          });
        }
      }
      case 14 -> {
        Decoration.outlined(c, GREEN[0], layer -> Scenery.bush(layer, random, x, ground, 13, GREEN));
        dots(c, random, x, ground - 8, 10, 7, 10, "5c1c5c d868d8 ffc0ff");
      }
      default -> {
        Decoration.outlined(c, GREEN[0], layer -> Scenery.bush(layer, random, x, ground, 13, ramp("1c4c1c 347c28 54a438 88cc54 c4f08c")));
        dots(c, random, x, ground - 8, 10, 7, 10, "7c5404 ffc828 fff4a0");
      }
    }
    if (kind != 11 && kind != 12) {
      // Grass at its foot, so it grows out of the meadow and does not only stand on it.
      for (int dx = -11; dx <= 11; dx++) {
        int high = 1 + (int) Math.round(Noise.line(dx * 1.7 + kind * 9) * 3 - Math.abs(dx) * .08);
        for (int row = 0; row < high; row++) {
          c.px(x + dx, ground + 1 - row, GREEN[row == high - 1 ? 4 : 3]);
        }
      }
    }
    return c;
  }

  /** Blades that bend to both sides. Some of them carry seeds or cattails. */
  private static void tuft(Canvas c, int x, int ground, int high, int count, int[] tones, String seeds) {
    Decoration.outlined(c, tones[0], layer -> {
      for (int i = 0; i < count; i++) {
        double side = (i - (count - 1) / 2.0) / (count / 2.0);
        double tall = high * (1 - Math.abs(side) * .34 - (i % 3) * .08);
        for (int row = 0; row <= tall; row++) {
          double part = row / tall;
          layer.px(x + side * 7 + side * part * part * 5, ground - row, tones[Math.min(4, 1 + (int) (part * 2.4) + (i & 1))]);
        }
        if (seeds != null && i % 2 == 0) {
          int tip = (int) Math.round(x + side * 12);
          layer.rect(tip, (int) (ground - tall - 3), 2, 5, rgb(seeds));
          layer.px(tip, (int) (ground - tall - 3), Palette.mix(rgb(seeds), 0xffffff, .5));
        }
      }
    });
  }

  private static void patch(Canvas c, ArtRandom random, int x, int ground, int count, String petals, String heart) {
    int[] tones = ramp(petals);
    for (int i = 0; i < count; i++) {
      int fx = x - 11 + i * 22 / (count - 1);
      int fy = ground - 5 - random.below(6);
      c.rect(fx, fy + 1, 1, ground - fy, GREEN[2]);
      Decoration.outlined(c, Palette.mix(tones[0], 0, .6), layer -> {
        layer.rect(fx - 1, fy, 3, 1, tones[1]);
        layer.rect(fx, fy - 1, 1, 3, tones[0]);
        layer.px(fx, fy, rgb(heart));
      });
    }
  }

  private static void dots(Canvas c, ArtRandom random, int x, int y, int rx, int ry, int count, String colors) {
    int[] tones = ramp(colors);
    for (int i = 0; i < count; i++) {
      double turn = i * 2.4;
      double far = Math.sqrt((i + .6) / count);
      int fx = (int) Math.round(x + Math.cos(turn) * far * rx);
      int fy = (int) Math.round(y + Math.sin(turn) * far * ry);
      if (c.filled(fx, fy) && random.next() < .95) {
        Decoration.outlined(c, tones[0], layer -> {
          layer.rect(fx, fy, 2, 2, tones[1]);
          layer.px(fx, fy, tones[2]);
        });
      }
    }
  }

  private static void pot(Canvas c, int x, int ground, String petals, String heart, int[] leaf) {
    int[] clay = ramp("4c1c0c 944424 cc6c3c f09c64");
    for (int i : new int[] {-2, 2, -1, 1, 0}) {
      Blooms.leaf(c, x, ground - 9, -90 + i * 30, 9, 3.4, leaf);
    }
    int[] tones = ramp(petals);
    for (int[] at : new int[][] {{-6, 15}, {5, 14}, {0, 19}, {-2, 12}, {8, 18}, {-8, 19}}) {
      Decoration.outlined(c, Palette.mix(tones[0], 0, .55), layer -> {
        layer.rect(x + at[0] - 1, ground - at[1], 4, 2, tones[0]);
        layer.rect(x + at[0], ground - at[1] - 1, 2, 4, tones[0]);
        layer.rect(x + at[0] - 1, ground - at[1], 2, 1, tones[1]);
        layer.px(x + at[0], ground - at[1] - 1, tones[1]);
        layer.rect(x + at[0], ground - at[1], 2, 2, rgb(heart));
      });
    }
    Decoration.outlined(c, clay[0], layer -> {
      for (int row = 0; row < 7; row++) {
        int half = 6 - row / 3;
        for (int dx = -half; dx <= half; dx++) {
          layer.px(x + dx, ground - 6 + row, clay[dx < -half / 2 ? 3 : dx < half / 2 ? 2 : 1]);
        }
      }
      layer.rect(x - 7, ground - 8, 15, 3, clay[2]);
      layer.rect(x - 7, ground - 8, 15, 1, clay[3]);
    });
  }
}
