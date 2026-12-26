package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.List;

/** Old, twisted branches with red maple leaves that move in the wind. */
final class MapleDecoration extends Decoration {

  private static final int[] BARK = ramp("4c2814 7c4824 ac7040 dca468");
  private static final int EDGE = rgb("200c06");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    this.falling(c, frame, 79, (frame + 5) % FRAMES * 5.6 - 6, 1.4, Foliage.ORANGE);
    this.falling(c, frame, -4, (frame + 12) % FRAMES * 5.6 - 6, 0, Foliage.RED);
    // Two strands that wind around each other: one from below around the left corner, and one over the right corner.
    outlined(c, EDGE, layer -> {
      strand(layer, new double[][] {{6, 34}, {2, 52}, {6, 66}, {20, 72}, {38, 69}, {56, 73}, {72, 66}}, 3.2, 1.1);
      strand(layer, new double[][] {{12, 58}, {10, 70}, {26, 76}, {42, 74}, {60, 68}, {70, 72}, {80, 68}}, 2.4, .8);
    });
    outlined(c, EDGE, layer -> {
      strand(layer, new double[][] {{76, 46}, {74, 28}, {70, 12}, {56, 5}, {38, 8}, {22, 3}, {8, 8}}, 3.2, 1);
      strand(layer, new double[][] {{70, 22}, {76, 10}, {62, 0}, {48, 6}, {32, 1}, {18, 6}}, 2.2, .8);
      strand(layer, new double[][] {{72, 14}, {78, 6}, {81, 1}}, 1.8, .8);
    });
    int[][] leaves = {{10, 6, 230, 9, 0}, {22, 0, 280, 7, 1}, {0, 14, 200, 7, 0}, {36, 4, 300, 7, 0}, {80, 0, 320, 7, 0}, {78, 20, 20, 9, 0}, {78, 36, 60, 8, 1}, {75, 48, 100, 7, 0},
        {4, 34, 190, 9, 0}, {-2, 46, 160, 8, 1}, {3, 58, 210, 7, 0}, {18, 78, 230, 8, 0}, {36, 72, 280, 7, 1}, {52, 78, 300, 9, 0}, {74, 64, 340, 9, 0}, {79, 74, 20, 7, 1}, {60, 3, 260, 6, 2}, {8, 72, 170, 7, 2}};
    for (int[] at : leaves) {
      Foliage.maple(c, at[0], at[1], at[2] + sway(frame, 9, at[0] * .11 + at[1] * .07), at[3], List.of(Foliage.RED, Foliage.ORANGE, Foliage.GOLD).get(at[4]));
    }
    return c;
  }

  private void falling(Canvas c, int frame, int x, double y, double phase, int[] tones) {
    if (y < 82) {
      Foliage.maple(c, x + round(sway(frame, 3, phase, 2)), round(y), frame * 22.5, 5, tones);
    }
  }

  /** Smooth line through all points that gets thinner. */
  private static void strand(Canvas c, double[][] way, double start, double end) {
    int steps = 24;
    int total = (way.length - 1) * steps;
    for (int i = 0; i <= total; i++) {
      int part = Math.min(way.length - 2, i / steps);
      double t = (double) (i - part * steps) / steps;
      double[] a = way[Math.max(0, part - 1)];
      double[] b = way[part];
      double[] d = way[part + 1];
      double[] e = way[Math.min(way.length - 1, part + 2)];
      double x = curve(a[0], b[0], d[0], e[0], t);
      double y = curve(a[1], b[1], d[1], e[1], t);
      double r = start + (end - start) * i / total + Math.sin(i * .37) * .3;
      int reach = (int) Math.ceil(r);
      for (int dy = -reach; dy <= reach; dy++) {
        for (int dx = -reach; dx <= reach; dx++) {
          if (dx * dx + dy * dy <= r * r + .2) {
            double light = 1.6 - (dx + dy) / Math.max(1, r) * .9 + (Math.sin(i * .5 + dy * 1.4) > .6 ? -.9 : 0);
            c.px(round(x) + dx, round(y) + dy, BARK[Math.max(0, Math.min(3, round(light)))]);
          }
        }
      }
    }
  }

  private static double curve(double a, double b, double c, double d, double t) {
    return .5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
  }
}
