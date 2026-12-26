package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Red hat with white fur. Its tip with the bobble swings at the side of the head, and a little snow falls. */
final class SantaDecoration extends Decoration {

  private static final int[] RED = ramp("740c18 a81824 d83438 f46058 ffa090");
  private static final int[] FUR = ramp("9cb0d0 ccdaf0 f0f6ff ffffff");
  private static final int EDGE = rgb("2c0810");

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double swing = sway(frame, 2.6);
    Canvas cloth = new Canvas(SIZE, SIZE);
    cap(cloth);
    tip(cloth, swing, 0);
    outlined(c, EDGE, layer -> layer.over(cloth));
    Canvas fur = new Canvas(SIZE, SIZE);
    outlined(fur, EDGE, layer -> fluff(layer, 13, 15, 60, 17));
    c.over(fur);
    // The tip falls over the fur, so it is in front of it. Above the fur, there is no seam between the tip and the cap.
    outlined(c, EDGE, layer -> tip(layer, swing, 40));
    for (int y = 0; y < SIZE; y++) {
      for (int x = 0; x < SIZE; x++) {
        if (fur.filled(x, y)) {
          cloth.clear(x, y);
        }
      }
    }
    c.over(cloth);
    outlined(c, EDGE, layer -> Shape.fill(layer, Shape.ellipse(67.4 + swing, 37, 5.2, 5.2), FUR, (x, y) -> 2.5 - (x - 67 - swing + y - 37) * .18));
    for (int i = 0; i < 8; i++) {
      double fall = ((double) frame / FRAMES + i * .37) % 1;
      int x = i % 2 == 0 ? 2 + i * 2 : 58 + i * 2;
      c.px(x + Math.sin(fall * Math.TAU + i) * 2, 20 + fall * 54, FUR[3]);
      if (i % 3 == 0) {
        c.px(x + 1 + Math.sin(fall * Math.TAU + i) * 2, 20 + fall * 54, FUR[1]);
      }
    }
    return c;
  }

  /** The part that sits on the head. */
  private static void cap(Canvas c) {
    Shape cap = (x, y) -> y >= 1.5 && y <= 16 && Math.abs(x - 38 - (16 - y) * .3) <= 23 * Math.sqrt(1 - Math.pow((16 - y) / 15.5, 2));
    Shape.fill(c, cap, RED, (x, y) -> 3 - (x - 32) * .05 - (y - 6) * .1);
  }

  /**
   * The tip bends at the top of the cap, runs over the fur, and hangs down beside the face.
   *
   * @param from where it starts, between 0 at the cap and 120 at the bobble
   */
  private static void tip(Canvas c, double swing, int from) {
    double[][] way = {{40, 9}, {56, -3}, {67, 12}, {67.4 + swing, 34}};
    for (int i = from; i <= 120; i++) {
      double t = i / 120.0;
      double u = 1 - t;
      double x = u * u * u * way[0][0] + 3 * u * u * t * way[1][0] + 3 * u * t * t * way[2][0] + t * t * t * way[3][0];
      double y = u * u * u * way[0][1] + 3 * u * u * t * way[1][1] + 3 * u * t * t * way[2][1] + t * t * t * way[3][1];
      double half = 7.2 - t * 4.4;
      for (double across = -half; across <= half; across += .5) {
        double reach = Math.sqrt(half * half - across * across);
        for (double down = -reach; down <= reach; down += .5) {
          if (y + down > 1) {
            double light = 2.7 - (across * 1.4 + down * .5) / half - (Math.floorMod(i, 26) < 3 && across > 0 ? .9 : 0);
            c.px(x + across, y + down, Scenery.tone(RED, light));
          }
        }
      }
    }
  }

  private static void fluff(Canvas c, int from, int y, int to, int seed) {
    for (int x = from; x <= to; x += 5) {
      double r = 4 + Noise.line(seed + x * .7) * 1.4;
      int middle = x;
      Shape.fill(c, Shape.ellipse(x, y + Noise.line(x * .5) * 2 - 1, r, r), FUR, (px, py) -> 2.5 - (py - y) * .32 - (px - middle) * .06);
    }
  }
}
