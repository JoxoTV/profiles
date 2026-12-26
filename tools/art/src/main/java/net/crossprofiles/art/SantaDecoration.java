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
    double swing = sway(frame, 3);
    outlined(c, EDGE, layer -> hat(layer, swing));
    outlined(c, EDGE, layer -> fluff(layer, 12, 15, 64, 17));
    outlined(c, EDGE, layer -> Shape.fill(layer, Shape.ellipse(68 + swing, 35, 5, 5), FUR, (x, y) -> 2.6 - (x - 68 - swing + y - 35) * .2));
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

  /** The hat rises from the left side, bends over at the top, and falls down on the right. */
  private static void hat(Canvas c, double swing) {
    for (int i = 0; i <= 160; i++) {
      double t = i / 160.0;
      double x = t < .5 ? 36 + t * 2 * 10 : 46 + (t - .5) * 2 * (22 + swing);
      double y = t < .5 ? 13 - t * 2 * 5 : 8 + Math.pow((t - .5) * 2, 1.8) * 25;
      double half = t < .5 ? 23 - t * 2 * 13 : 10 - (t - .5) * 2 * 6.5;
      for (double dy = -half; dy <= half; dy += .5) {
        double reach = Math.sqrt(Math.max(0, half * half - dy * dy));
        for (double dx = -reach; dx <= reach; dx += .5) {
          double py = y + dy * (t < .5 ? .5 : .8);
          if (py > 1 && (t > .5 || py < 16)) {
            c.px(x + dx, py, Scenery.tone(RED, 2.4 - (dx * .5 + dy) * 1.6 / half));
          }
        }
      }
    }
    // Folds in the cloth.
    for (int i = 0; i < 9; i++) {
      c.px(47 + i, 8 + i * i / 9, RED[1]);
      c.px(34 + i, 5 + i / 4, RED[4]);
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
