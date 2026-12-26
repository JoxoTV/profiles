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
    Canvas c = area();
    double swing = sway(frame, 1.8);
    Canvas cloth = area();
    cloth(cloth, swing);
    outlined(c, EDGE, layer -> layer.over(cloth));
    outlined(c, EDGE, layer -> fluff(layer, 13, 15, 60, 17));
    // The end of the hat falls over the fur, so it is in front of it.
    Canvas front = area();
    front.over(cloth);
    for (int y = -MARGIN; y < SIZE + MARGIN; y++) {
      for (int x = -MARGIN; x < SIZE + MARGIN; x++) {
        if (x < 53 + Math.max(0, y - 12) * .55) {
          front.clear(x, y);
        }
      }
    }
    outlined(c, EDGE, layer -> layer.over(front));
    // No seam above the fur, where both parts are the same cloth.
    for (int y = 11; y < SIZE + MARGIN; y++) {
      for (int x = -MARGIN; x < SIZE + MARGIN; x++) {
        cloth.clear(x, y);
      }
    }
    c.over(cloth);
    double bx = 69 + swing;
    outlined(c, EDGE, layer -> Shape.fill(layer, Shape.ellipse(bx, 37, 5.4, 5.4), FUR, (x, y) -> 2.5 - (x - bx + y - 37) * .18));
    for (int i = 0; i < 8; i++) {
      double fall = ((double) frame / FRAMES + i * .37) % 1;
      int x = i % 2 == 0 ? 2 + i * 2 : 50 + i * 2;
      c.px(x + Math.sin(fall * Math.TAU + i) * 2, 24 + fall * 50, FUR[3]);
      if (i % 3 == 0) {
        c.px(x + 1 + Math.sin(fall * Math.TAU + i) * 2, 24 + fall * 50, FUR[1]);
      }
    }
    return c;
  }

  /** A wide cone of soft cloth. It folds at the top, gets thinner all the way, and hangs down beside the face. */
  private static void cloth(Canvas c, double swing) {
    double[] points = {14, 17, 15, 12, 19, 8, 25, 5, 32, 2.6, 40, 1.5, 48, 1.6, 55, 3.4, 61, 7, 65.6, 12, 69, 18, 71.4, 25, 72.6, 32,
        67.4, 34, 66, 29, 64, 24.6, 61, 20.6, 57, 17.6, 52, 16.4};
    for (int i = 0; i < points.length; i += 2) {
      points[i] += swing * Math.max(0, points[i + 1] - 12) / 21;
    }
    Shape cloth = Shape.polygon(points);
    Shape.fill(c, cloth, RED, (x, y) -> 3.5 - (y - 2) * .05 - Math.max(0, 56 - x) * Math.max(0, y - 6) * .003);
    // Folds that start where the hat bends, and get lost in the cloth.
    double[][] folds = {{55, 15, 43, 6, 1.5}, {56, 15, 51, 5, 1.3}, {58, 16.6, 60, 9, 1.4}, {60.6, 19.4, 66, 15, 1.3}, {63.4, 23, 68.6, 21.4, 1.2}, {30, 13, 24, 9, 1.3}, {40, 14, 34, 7, 1.2}};
    for (double[] fold : folds) {
      Shape line = Shape.line(fold[0], fold[1], fold[2], fold[3], fold[4]);
      Shape.smooth(c, (x, y) -> line.contains(x, y) && cloth.contains(x, y), RED, (x, y) -> 1.1 + Math.hypot(x - fold[0], y - fold[1]) * .1);
      Shape lit = Shape.line(fold[0] - 1, fold[1] - 1.6, fold[2] - 1, fold[3] - 1.6, .9);
      Shape.smooth(c, (x, y) -> lit.contains(x, y) && cloth.contains(x, y), RED, (x, y) -> 3.2);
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
