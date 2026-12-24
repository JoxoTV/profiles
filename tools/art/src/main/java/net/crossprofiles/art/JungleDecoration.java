package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Big glossy leaves with a band of light and golden dust. */
final class JungleDecoration extends Decoration {

  // Tones: deep, dark, base, light, shine, rim, vein.
  private static final int[] FRONT = ramp("0c3a2c 125038 1c7448 35a05a 8ce09c d8f27c 9cdc84");
  private static final int[] BACK = ramp("08281f 0c3a2c 125038 1f7c4c 4cb878 a4cc5c 6cb870");
  private static final int EDGE = rgb("061c14");

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double a = sway(frame, 2.4);
    double b = sway(frame, 2.4, 1.5);
    double d = sway(frame, 3, 3.0);
    leaf(c, 13, 5, 96 + a, 29, 8.5, 2.5, BACK);
    leaf(c, 6, 14, -9 + b, 35, 8.6, -2.5, FRONT);
    leaf(c, 60, 4, 38 + d, 15, 4, 1, BACK);
    leaf(c, 56, 11, 62 + a, 27, 6.6, -2, FRONT);
    leaf(c, 4, 46, 22 + d, 19, 4.4, -1.4, BACK);
    leaf(c, 5, 59, -4 + b, 22, 6.4, 1.6, FRONT);
    leaf(c, 8, 62, 52 + a, 15, 4.6, 1, BACK);
    // A band of light travels from leaf to leaf.
    int[][] lights = {{20, 9, 0}, {33, 10, 13}, {64, 22, 8}, {18, 58, 4}, {9, 28, 10}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], Math.min(2, twinkle(frame, light[2])), rgb("fffff0"), rgb("d8f27c"));
    }
    int[][] dust = {{44, 8}, {70, 44}, {30, 70}, {47, 3}, {24, 50}};
    for (int i = 0; i < dust.length; i++) {
      int up = (frame + i * 3) % FRAMES;
      if (up < 11) {
        c.px(dust[i][0] + sway(frame, 1.6, i), dust[i][1] - up * .5, rgb(up % 4 < 2 ? "f4f0a0" : "b8d860"));
      }
    }
    return c;
  }

  /** Leaf with a glowing rim. {@code bend} curves its middle. */
  private static void leaf(Canvas c, int x, int y, double angle, double length, double width, double bend, int[] tones) {
    outlined(c, EDGE, layer -> {
      Leaf leaf = new Leaf(x, y, Math.toRadians(angle), length, width, bend);
      int reach = (int) (length + width) + 3;
      for (int py = y - reach; py <= y + reach; py++) {
        for (int px = x - reach; px <= x + reach; px++) {
          if (leaf.covers(px, py)) {
            layer.px(px, py, tones[leaf.tone(px, py)]);
          }
        }
      }
    });
  }

  private record Leaf(int x, int y, double angle, double length, double width, double bend) {

    private double along(int px, int py) {
      return (px - this.x) * Math.cos(this.angle) + (py - this.y) * Math.sin(this.angle);
    }

    /** Position between the stem and the tip. */
    private double t(int px, int py) {
      return Math.max(0.0, this.along(px, py) / this.length);
    }

    /** Distance to the middle of the leaf. */
    private double across(int px, int py) {
      return (py - this.y) * Math.cos(this.angle) - (px - this.x) * Math.sin(this.angle)
          - this.bend * Math.sin(Math.PI * this.t(px, py));
    }

    /** Round shoulders at the stem, a short soft tip at the end. */
    private double half(double t) {
      double shoulder = t < .22 ? Math.pow(t / .22, .5) : 1.0;
      return this.width * Math.min(1.0, shoulder) * (1 - Math.pow(Math.max(0.0, (t - .42) / .58), 2.1));
    }

    private boolean covers(int px, int py) {
      double t = this.along(px, py) / this.length;
      return t >= -.02 && t <= 1 && Math.abs(this.across(px, py)) <= this.half(Math.max(0.0, t));
    }

    private boolean atEdge(int px, int py) {
      for (int[] step : AROUND) {
        if (!this.covers(px + step[0], py + step[1])) {
          return true;
        }
      }
      return false;
    }

    private int tone(int px, int py) {
      double t = this.t(px, py);
      double v = this.across(px, py);
      double k = v / Math.max(1.0, this.half(t));
      double rib = this.along(px, py) - Math.abs(v) * .75;
      if (this.atEdge(px, py)) {
        return v < 0 || t > .8 ? 5 : 3;
      }
      if (Math.abs(v) < .6 && t < .93) {
        return 6;
      }
      if (rib - Math.floor(rib / 6.5) * 6.5 < .9 && Math.abs(k) < .82 && t > .12 && t < .85) {
        return v < 0 ? 3 : 2;
      }
      if (v < 0) {
        return k > -.72 && k < -.38 && t > .25 && t < .62 ? 4 : k < -.3 ? 3 : 2;
      }
      return k < .3 ? 2 : k < .72 ? 1 : 0;
    }
  }
}
