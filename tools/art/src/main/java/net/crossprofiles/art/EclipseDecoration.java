package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Black sun around the head: its crown of light flickers, and one bright spot runs around the ring. */
final class EclipseDecoration extends Decoration {

  private static final int[] CROWN = ramp("24243a 44445f 74748f a8a8c4 dcdcee ffffff");
  private static final int BLACK = rgb("05050a");
  private static final int EDGE = rgb("06060c");
  private static final double RING = 36.5;

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double spot = -40 + frame * 360.0 / FRAMES;
    double middle = MID - .5;
    for (int y = -MARGIN; y < SIZE + MARGIN; y++) {
      for (int x = -MARGIN; x < SIZE + MARGIN; x++) {
        double far = Math.hypot(x - middle, y - middle);
        double angle = Math.atan2(y - middle, x - middle);
        if (far < RING - 3.4 || far > 50.4) {
          continue;
        }
        if (far < RING) {
          c.px(x, y, BLACK);
          continue;
        }
        double near = Math.max(0, Math.cos(angle - Math.toRadians(spot)));
        double wide = 1.1 + 2.6 * Math.pow(near, 14) + .7 * Math.pow(near, 3);
        double out = far - RING;
        // The rays stay in their places and only get longer and shorter, so the loop has no seam.
        double turn = (angle + Math.PI) / Math.TAU * 26;
        double ray = Noise.line(Math.floorMod((int) Math.floor(turn), 26) * 7.31) * (1 - fraction(turn)) + Noise.line(Math.floorMod((int) Math.floor(turn) + 1, 26) * 7.31) * fraction(turn);
        double length = 2.4 + ray * 5.4 + sway(frame, .9, ray * 9) + near * near * 1.6;
        double light = out <= wide ? 1.1 : Math.exp(-(out - wide) / length * 1.25);
        double step = light + (Scenery.threshold(x, y) - .5) * .13;
        if (step > .2) {
          c.px(x, y, CROWN[Math.max(0, Math.min(CROWN.length - 1, (int) ((step - .2) * CROWN.length * 1.2)))]);
        }
      }
    }
    double sx = middle + Math.cos(Math.toRadians(spot)) * RING;
    double sy = middle + Math.sin(Math.toRadians(spot)) * RING;
    for (int i = -6; i <= 6; i++) {
      int tone = 5 - Math.abs(i) / 2;
      c.px(round(sx) + i, round(sy), CROWN[Math.max(2, tone)]);
      c.px(round(sx), round(sy) + i, CROWN[Math.max(2, tone)]);
    }
    c.rect(round(sx) - 1, round(sy) - 1, 3, 3, rgb("ffffff"));
    double a = sway(frame, 1.3);
    Skies.Light sun = new Skies.Light(sx, sy, 26);
    Skies.cloud(c, EDGE, EclipseTheme.SMOKE, sun, EclipseTheme.SILVER, moved(a, new double[][] {{-6, 74, 4}, {2, 69, 7}, {13, 67, 8}, {24, 71, 7}, {33, 75, 5}, {8, 76, 6}, {20, 78, 5}}));
    Skies.cloud(c, EDGE, EclipseTheme.SMOKE, sun, EclipseTheme.SILVER, moved(-a, new double[][] {{44, 77, 4}, {53, 73, 6}, {64, 70, 8}, {75, 73, 6}, {82, 77, 4}, {60, 78, 5}, {71, 79, 4}}));
    Skies.cloud(c, EDGE, EclipseTheme.SMOKE, sun, EclipseTheme.SILVER, moved(-a, new double[][] {{-6, 12, 3}, {0, 9, 5}, {8, 8, 5}, {15, 11, 3}}));
    int[][] stars = {{-9, 34, 0}, {85, 24, 5}, {30, -10, 9}, {84, 54, 12}, {-10, 56, 3}, {60, -9, 14}};
    for (int[] star : stars) {
      sparkle(c, star[0], star[1], twinkle(frame, star[2]), rgb("ffffff"), rgb("9c9cc0"));
    }
    return c;
  }

  private static double fraction(double value) {
    return value - Math.floor(value);
  }

  static double[][] moved(double by, double[][] balls) {
    for (double[] ball : balls) {
      ball[0] += by;
    }
    return balls;
  }

  @Override
  int stillFrame() {
    return 0;
  }
}
