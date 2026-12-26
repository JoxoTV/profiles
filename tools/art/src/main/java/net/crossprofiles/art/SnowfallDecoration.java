package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Glass ball full of frost. Snow falls inside of it, and big snowflakes stick to its rim. */
final class SnowfallDecoration extends Decoration {

  // Tones: deep, dark, base, light, white.
  private static final int[] ICE = ramp("2c3c84 5468b8 8ca4e8 c4d4fc ffffff");
  private static final int EDGE = rgb("141c48");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    frost(c, frame);
    outlined(c, EDGE, layer -> rim(layer, frame));
    // Snow that falls down in the ball and comes in again at the top.
    for (int i = 0; i < 12; i++) {
      double fall = ((double) frame / FRAMES * (1 + i % 2) + i * .29) % 1;
      double x = 12 + i * 37 % 53 + Math.sin(fall * Math.TAU + i) * 2;
      double y = 8 + fall * 60;
      if (Math.hypot(x - MID, y - MID) < 32) {
        c.px(x, y, ICE[4]);
        if (i % 3 == 0) {
          c.px(x + 1, y, ICE[3]);
          c.px(x, y + 1, ICE[3]);
        }
      }
    }
    double[][] flakes = {{10, 12, 9, 0}, {65, 62, 10, 1.4}, {11, 66, 8, 2.6}, {47, 5, 5, 3.6}, {71, 25, 4.4, 5}, {3, 38, 3.6, .8}};
    for (double[] flake : flakes) {
      double turn = sway(frame, .16, flake[3]);
      outlined(c, EDGE, layer -> flake(layer, flake[0], flake[1], flake[2], turn));
    }
    int[][] lights = {{22, 9, 0}, {60, 14, 5}, {70, 46, 9}, {30, 71, 12}, {6, 54, 3}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], twinkle(frame, light[2]), ICE[4], ICE[3]);
    }
    return c;
  }

  /** Thin glass with a light that runs around it. */
  private static void rim(Canvas c, int frame) {
    double light = (double) frame / FRAMES * 360;
    for (int py = -MARGIN; py < SIZE + MARGIN; py++) {
      for (int px = -MARGIN; px < SIZE + MARGIN; px++) {
        double dx = px + .5 - MID;
        double dy = py + .5 - MID;
        double r = Math.hypot(dx, dy);
        if (r > 34.4 && r < 37) {
          double angle = Math.toDegrees(Math.atan2(dy, dx));
          double away = Math.abs(Math.floorMod(Math.round(angle - light) + 180, 360) - 180);
          double still = Math.abs(Math.floorMod(Math.round(angle + 128) + 180, 360) - 180);
          int tone = r > 36.2 ? 1 : r > 35.2 ? 3 : 2;
          c.px(px, py, ICE[Math.min(4, away < 18 || still < 26 ? tone + 1 : tone)]);
        }
      }
    }
  }

  /** Frost that is thick at the glass and gets thinner towards the middle, so it leaves the face free. */
  private static void frost(Canvas c, int frame) {
    ArtRandom random = new ArtRandom(ArtRandom.seed("frost"));
    for (int py = 0; py < SIZE; py++) {
      for (int px = 0; px < SIZE; px++) {
        double grain = random.next();
        double glint = random.next();
        double dx = px + .5 - MID;
        double dy = py + .5 - MID;
        double r = Math.hypot(dx, dy);
        if (r > 34.6 || r < 22) {
          continue;
        }
        double angle = Math.atan2(dy, dx);
        // Tongues of ice that reach in at different depths.
        double reach = 25 + 6 * Noise.line(angle * 4.2 + 30) - 2.5 * Noise.line(angle * 13 + 80);
        double thick = (r - reach) / (35 - reach);
        if (thick > 0 && grain < .12 + thick * .95) {
          boolean lit = glint > .93 && (px + py * 3 + frame) % FRAMES < 5;
          c.px(px, py, ICE[lit ? 4 : thick > .74 ? 3 : thick > .38 ? 2 : 1]);
        }
      }
    }
  }

  /** Star of ice with six arms, and two small branches on each of them. */
  static void flake(Canvas c, double x, double y, double size, double turn) {
    for (int arm = 0; arm < 6; arm++) {
      double angle = arm * Math.PI / 3 + turn + Math.PI / 6;
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      for (double way = 0; way <= size; way += .5) {
        c.px(round(x + cos * way), round(y + sin * way), ICE[way < size * .45 ? 4 : 3]);
      }
      for (double from : size > 6 ? new double[] {.45, .74} : new double[] {.6}) {
        for (int side : new int[] {-1, 1}) {
          for (double way = 0; way <= size * (from < .6 ? .34 : .24); way += .5) {
            c.px(round(x + cos * size * from + Math.cos(angle + side * 1.05) * way), round(y + sin * size * from + Math.sin(angle + side * 1.05) * way), ICE[from < .6 ? 3 : 2]);
          }
        }
      }
    }
  }
}
