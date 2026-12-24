package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Colorful autumn leaves with maple leaves, acorns, and berries. Three leaves fall behind them. */
final class AutumnDecoration extends Decoration {

  // Tones: deep, dark, base, light, shine, rim, vein.
  private static final int[] ORANGE = ramp("7a2e0c a4430f d0651a ee8b2c ffb858 ffd68c ffcf7a");
  private static final int[] GOLD = ramp("7c4c0c a86c12 d6961e f4bc38 ffe07c fff0a8 fff0a8");
  private static final int[] RED = ramp("4e0f10 741818 a02820 c84430 ec7850 ff9c74 f08c60");
  private static final int[] RUST = ramp("4a1a0a 6c2a0e 963e16 bc5a22 e0843c f4b46c e89a54");
  private static final int[] NUT = ramp("7a3a14 b4602a e09a50 ffd8a0");
  private static final int[] CAP = ramp("3e2010 5e3418 86502a");
  private static final int EDGE = rgb("2c1208");

  /** Right half of a maple leaf from the tip to the stem. The left half is its mirror image. */
  private static final double[][] MAPLE = {
      {0, -1}, {.15, -.66}, {.33, -.76}, {.27, -.36}, {.52, -.6}, {.58, -.44}, {.9, -.5}, {.78, -.24}, {.98, -.1},
      {.56, .14}, {.62, .36}, {.08, .26}, {.07, .7}};
  /** Ends of the veins in the right half. */
  private static final double[][] VEINS = {{0, -.8}, {.7, -.38}, {.42, .2}};

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double a = sway(frame, 3);
    double b = sway(frame, 3, 1.8);
    double d = sway(frame, 3.5, 3.4);
    // They start above the picture and end behind the others, so nobody sees them appear or disappear.
    this.falling(c, frame, 0, 9, -6, 50, GOLD);
    this.falling(c, frame, 5, 38, -8, 18, RED);
    this.falling(c, frame, 9, 68, 26, 72, ORANGE);

    leaf(c, 60, 9, 188 + b, 25, 5.6, -1.5, RUST);
    leaf(c, 68, 14, 100 + a, 25, 5.4, 1.5, GOLD);
    leaf(c, 63, 7, 154 + d, 15, 4.6, 1, ORANGE);
    leaf(c, 66, 12, 62 + d, 17, 5, -1, RED);
    maple(c, 64, 13, 28 + a, 9, ORANGE);
    acorn(c, 54, 17, 118 + b * .8);
    acorn(c, 64, 24, 80 + a * .8);

    leaf(c, 8, 56, -98 + a, 25, 5.6, 1.5, ORANGE);
    leaf(c, 13, 54, -62 + d, 16, 4.6, -1, RUST);
    leaf(c, 24, 68, 4 + b, 27, 5.6, 1.5, GOLD);
    leaf(c, 26, 66, -22 + d, 16, 4.4, 1, RED);
    leaf(c, 8, 67, 70 + a, 9, 3.6, 0, RUST);
    maple(c, 14, 62, -32 + b, 13, RED);

    leaf(c, 71, 67, 214 + a, 15, 4.4, 1, RED);
    leaf(c, 72, 66, 256 + b, 14, 4.2, -1, GOLD);
    int[][] berries = {{24, 57}, {27, 60}, {68, 70}, {64, 71}};
    for (int[] at : berries) {
      berry(c, at[0], at[1]);
    }
    int[][] lights = {{33, 73, 0}, {73, 38, 6}, {4, 33, 11}, {46, 5, 3}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], Math.min(2, twinkle(frame, light[2])), rgb("fff4c0"), rgb("ffc468"));
    }
    return c;
  }

  private static void leaf(Canvas c, int x, int y, double angle, double length, double width, double bend, int[] tones) {
    GlossyLeaf.draw(c, EDGE, x, y, angle, length, width, bend, tones);
  }

  private void falling(Canvas c, int frame, int start, int x, int from, int to, int[] tones) {
    double t = (double) ((frame + start) % FRAMES) / FRAMES;
    int y = round(from + (to - from) * t);
    GlossyLeaf.draw(c, EDGE, x + round(Math.sin(t * Math.TAU * 1.5) * 3), y, 40 + Math.sin(t * Math.TAU * 1.5) * 60, 9, 2.8, 0, tones);
  }

  private static void berry(Canvas c, int x, int y) {
    outlined(c, EDGE, layer -> {
      layer.rect(x, y, 3, 3, rgb("c81e28"));
      layer.rect(x, y, 2, 1, rgb("ff7860"));
      layer.rect(x + 1, y + 2, 2, 1, rgb("8c1018"));
    });
  }

  private static void maple(Canvas target, int x, int y, double angle, int size, int[] tones) {
    outlined(target, EDGE, c -> {
      double cos = Math.cos(Math.toRadians(angle));
      double sin = Math.sin(Math.toRadians(angle));
      for (int py = y - size - 1; py <= y + size + 1; py++) {
        for (int px = x - size - 1; px <= x + size + 1; px++) {
          double u = ((px - x) * cos + (py - y) * sin) / size;
          double v = ((py - y) * cos - (px - x) * sin) / size;
          if (!inMaple(Math.abs(u), v)) {
            continue;
          }
          double vein = 1;
          for (double[] end : VEINS) {
            vein = Math.min(vein, distance(Math.abs(u), v, end[0], end[1]) * size);
          }
          boolean rim = !inMaple(Math.abs(u) + 1.1 / size, v) || !inMaple(Math.abs(u), v - 1.1 / size);
          double light = (px - x) * .5 + (py - y);
          int tone = vein < .55 ? 6 : v > .3 ? 1 : rim && light < 0 ? 5 : light < -size * .45 ? 4 : light < size * .1 ? 3 : light < size * .55 ? 2 : 1;
          c.px(px, py, tones[tone]);
        }
      }
    });
  }

  /** Counts how often a ray to the right crosses the edge of the right half. */
  private static boolean inMaple(double u, double v) {
    boolean inside = false;
    for (int i = 0, j = MAPLE.length - 1; i < MAPLE.length; j = i++) {
      double[] a = MAPLE[i];
      double[] b = MAPLE[j];
      if (a[1] > v != b[1] > v && u < (b[0] - a[0]) * (v - a[1]) / (b[1] - a[1]) + a[0]) {
        inside = !inside;
      }
    }
    // The straight line from the stem to the tip closes the shape, and it lies on the axis of the mirror.
    return inside;
  }

  /** Distance to the vein that starts in the middle of the leaf. */
  private static double distance(double u, double v, double endU, double endV) {
    double startV = .24;
    double length = endU * endU + (endV - startV) * (endV - startV);
    double t = Math.max(0, Math.min(1, (u * endU + (v - startV) * (endV - startV)) / length));
    return Math.hypot(u - endU * t, v - startV - (endV - startV) * t);
  }

  private static void acorn(Canvas target, int x, int y, double angle) {
    outlined(target, EDGE, c -> {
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
    });
  }
}
