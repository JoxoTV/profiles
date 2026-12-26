package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Oak and maple leaves, acorns, and two leaves that fall past the head. */
final class AutumnDecoration extends Decoration {

  // Tones: dark, base, light, vein.
  private static final int[] GOLD = ramp("9c4a14 d47a24 f8b048 ffe08c");
  private static final int[] RUST = ramp("7a3410 b85a1c e88c38 ffc468");
  private static final int[] RED = ramp("5e1a10 98321a cc5a28 f49a4c");
  private static final int[] NUT = ramp("7a3a14 b4602a e09a50 ffd8a0");
  private static final int[] CAP = ramp("3e2010 5e3418 86502a");
  private static final int EDGE = rgb("2c1208");

  /** Lobes of a maple leaf: direction in degrees and length. */
  private static final double[][] LOBES = {
      {0, 1.0}, {30, .74}, {-30, .74}, {64, .95}, {-64, .95}, {92, .68}, {-92, .68}, {128, .74}, {-128, .74}};
  /** The lobes that have a visible vein. */
  private static final int[] VEINS = {0, 3, 6, 4};

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double a = sway(frame, 4);
    double b = sway(frame, 4, 1.8);
    // The falling leaves come first, so they disappear behind the others instead of flying through them.
    this.falling(c, frame, 8, -8 + frame * 3.2, 0, RUST);
    this.falling(c, frame, 70, 36 + (frame + 7) % FRAMES * 2.9, 2, GOLD);
    outlined(c, EDGE, layer -> leaf(layer, 13, 55, -110 + a, 23, 6.2, GOLD, LeafShape.OAK));
    outlined(c, EDGE, layer -> leaf(layer, 24, 66, 18 + b, 24, 6, GOLD, LeafShape.OAK));
    outlined(c, EDGE, layer -> maple(layer, 14, 62, 118 + a, 13, RED));
    outlined(c, EDGE, layer -> leaf(layer, 60, 12, 190 + b, 20, 5.6, GOLD, LeafShape.OAK));
    outlined(c, EDGE, layer -> leaf(layer, 66, 13, 78 + a, 25, 5.8, RUST, LeafShape.OAK));
    outlined(c, EDGE, layer -> acorn(layer, 57, 17, 118 + b * .6));
    outlined(c, EDGE, layer -> acorn(layer, 66, 19, 74 + a * .6));
    int[][] berries = {{14, 50}, {26, 64}, {23, 59}};
    for (int[] at : berries) {
      outlined(c, EDGE, layer -> berry(layer, at[0], at[1]));
    }
    int[][] lights = {{30, 72, 0}, {72, 30, 6}, {4, 44, 11}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], Math.min(2, twinkle(frame, light[2])), rgb("fff4c0"), rgb("ffc468"));
    }
    return c;
  }

  private void falling(Canvas c, int frame, int x, double y, double phase, int[] tones) {
    double angle = 35 + sway(frame, 55, phase, 2);
    outlined(c, EDGE, layer -> leaf(layer, x + sway(frame, 3, phase, 2) - 3, y, angle, 8, 2.3, tones, LeafShape.SLIM));
  }

  private static void berry(Canvas c, int x, int y) {
    for (int dx = 0; dx < 3; dx++) {
      for (int dy = 0; dy < 2; dy++) {
        c.px(x + dx, y + dy, rgb(dx + dy < 1 ? "ffe04c" : "d89c1c"));
      }
    }
  }

  /** Maple leaf around its middle. Tones: dark, base, light, vein. */
  static void maple(Canvas c, int x, int y, double angle, int size, int[] tones) {
    for (int py = y - size - 1; py <= y + size + 1; py++) {
      for (int px = x - size - 1; px <= x + size + 1; px++) {
        double r = Math.hypot(px - x, py - y);
        double direction = Math.toDegrees(Math.atan2(py - y, px - x)) - angle;
        double reach = 0.0;
        for (double[] lobe : LOBES) {
          reach = Math.max(reach, size * lobe[1] * Math.max(.5, 1 - turn(direction, lobe[0]) / 40));
        }
        if (r > reach) {
          continue;
        }
        boolean vein = false;
        for (int index : VEINS) {
          vein |= turn(direction, LOBES[index][0]) * r < 32 && r < size * LOBES[index][1] * .8;
        }
        c.px(px, py, tones[vein && r > 1 ? 3 : py - y < -r * .35 ? 2 : py - y > r * .5 ? 0 : 1]);
      }
    }
  }

  /** Smallest angle between two directions in degrees. */
  private static double turn(double from, double to) {
    double turn = from - to + 180;
    return Math.abs(turn - Math.floor(turn / 360) * 360 - 180);
  }

  private static void acorn(Canvas c, int x, int y, double angle) {
    double cos = Math.cos(Math.toRadians(angle));
    double sin = Math.sin(Math.toRadians(angle));
    for (int py = y - 9; py <= y + 9; py++) {
      for (int px = x - 9; px <= x + 9; px++) {
        double u = (px - x) * cos + (py - y) * sin;
        double v = (py - y) * cos - (px - x) * sin;
        double off = Math.abs(v);
        if (u >= -4.4 && u < -.6 && off <= 4.2 - Math.max(0, -2.4 - u) * .9) {
          c.px(px, py, CAP[(px + py) % 2 + (v < 0 ? 1 : 0)]);
        } else if (u >= -.6 && u <= 5.6 && off <= 3.5 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, u) / 5.8, 2)))) {
          c.px(px, py, NUT[v > -2.2 && v < -1 && u > .5 && u < 3 ? 3 : v < -.4 ? 2 : v < 2 ? 1 : 0]);
        } else if (u >= -6.6 && u < -4.4 && off <= .8) {
          c.px(px, py, CAP[0]);
        }
      }
    }
  }
}
