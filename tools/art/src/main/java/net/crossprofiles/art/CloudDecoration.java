package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Fluffy clouds with a crescent moon, stars, and a shooting star. */
final class CloudDecoration extends Decoration {

  /** From the shadow to white. */
  static final int[] PUFF = ramp("3c4c9c 5c74cc 86a0ec b0ccfc dcecff ffffff");
  private static final int[] TAIL = ramp("ffffff e8fbff b4f0ff 74ccf0 4090c8 2c5c98");
  private static final int WHITE = rgb("ffffff");
  private static final int SOFT = rgb("8cd4ff");
  private static final int EDGE = rgb("0c0e1c");

  /** Light of the moon on a cloud. */
  record Glow(double x, double y, double r) {
    static final Glow NONE = new Glow(0, 0, 0);
  }

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    int[][] stars = {{38, 6, 0}, {70, 37, 5}, {7, 36, 9}, {52, 68, 12}, {29, 4, 7}, {74, 56, 2}, {59, 70, 10}, {73, 8, 14}, {3, 6, 4}};
    for (int[] star : stars) {
      sparkle(c, star[0], star[1], Math.max(1, twinkle(frame, star[2])), WHITE, SOFT);
    }
    double a = sway(frame, 1.5);
    double b = sway(frame, 1.5, 2.2);
    cloud(c, PUFF, b, Glow.NONE, new double[][] {{6, 22, 3.6}, {9, 17, 4.6}, {15, 12, 5}, {21, 9, 3.8}, {26, 7, 2.2}, {13, 19, 3.4}});
    cloud(c, PUFF, a, Glow.NONE, new double[][] {{44, 7, 2}, {49, 6, 3.2}, {55, 6, 4.8}, {62, 9, 5.4}, {67, 15, 5}, {68, 22, 4}, {63, 25, 2.6}, {72, 25, 2.4}});
    cloud(c, PUFF, b, Glow.NONE, new double[][] {{62, 52, 1.8}, {66, 50, 3}, {71, 51, 2.4}, {74, 53, 1.4}});
    cloud(c, PUFF, -b, Glow.NONE, new double[][] {{48, 71, 1.6}, {52, 70, 2.5}, {57, 71, 1.8}});
    cloud(c, PUFF, a * .5, new Glow(21, 53, 12), new double[][] {{5, 49, 3.6}, {4, 56, 4}, {10, 53, 5}, {9, 61, 6}, {17, 60, 5}});
    outlined(c, EDGE, CloudDecoration::moon);
    cloud(c, PUFF, a, new Glow(21, 60, 9), new double[][] {{6, 66, 4.4}, {12, 66, 5.2}, {19, 68, 4.6}, {25, 67, 3.8}, {31, 69, 3.6}, {37, 71, 2.6}, {42, 72, 1.8}, {12, 71, 4.4}, {22, 71, 4}});
    if (frame < 9) {
      shootingStar(c, 65 - frame * 4.2, 34 - frame * 3.2 + frame * frame * .2);
    }
    return c;
  }

  private static void moon(Canvas c) {
    for (int y = 42; y < 66; y++) {
      for (int x = 10; x < 36; x++) {
        double shadow = Math.hypot(x - 25.6, y - 49.4);
        if (Math.hypot(x - 21, y - 53) <= 9 && shadow > 8) {
          c.px(x, y, rgb(shadow < 9.6 ? "ffffff" : "fff6c4"));
        }
      }
    }
  }

  private static void shootingStar(Canvas c, double x, double y) {
    for (int i = 0; i < 12; i++) {
      c.px(x + i * 1.2, y + i * .85, TAIL[Math.min(5, i / 2)]);
    }
    sparkle(c, round(x), round(y), 2, WHITE, SOFT);
  }

  /** Cloud from circles (x, y, radius), lit from the upper left. */
  static void cloud(Canvas target, int[] tones, double shift, Glow glow, double[][] puffs) {
    for (double[] puff : puffs) {
      puff[0] += shift;
    }
    outlined(target, EDGE, c -> {
      for (int y = 0; y < SIZE; y++) {
        for (int x = 0; x < SIZE; x++) {
          if (!covers(puffs, x, y)) {
            continue;
          }
          int depth = 0;
          while (depth < 14 && covers(puffs, round(x - depth * .45), y - depth)) {
            depth++;
          }
          int tone = tones.length - 1 - (depth <= 1 ? 0 : depth <= 3 ? 1 : depth <= 6 ? 2 : depth <= 10 ? 3 : 4);
          if (depth > 2) {
            tone += edges(puffs, x, y);
          }
          if (Math.hypot(x - glow.x, y - glow.y) < glow.r) {
            tone++;
          }
          c.px(x, y, tones[Math.max(0, Math.min(tones.length - 1, tone))]);
        }
      }
    });
  }

  private static boolean covers(double[][] puffs, int x, int y) {
    if (x < 0 || x >= SIZE || y < 0 || y >= SIZE) {
      return false;
    }
    for (double[] puff : puffs) {
      double dx = x - puff[0];
      double dy = y - puff[1];
      if (dx * dx + dy * dy <= puff[2] * puff[2] + .5) {
        return true;
      }
    }
    return false;
  }

  /** Soft edges between the puffs. */
  private static int edges(double[][] puffs, int x, int y) {
    int change = 0;
    for (double[] puff : puffs) {
      double r = puff[2];
      double far = Math.hypot(x - puff[0], y - puff[1]);
      double up = y - puff[1] + (x - puff[0]) * .45;
      if (up < -r * .45 && r > 2.5) {
        change += far >= r - 1.3 && far <= r ? 1 : far > r && far <= r + 1.2 ? -1 : 0;
      }
    }
    return change;
  }
}
