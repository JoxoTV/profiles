package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Golden ring that floats over the head, with a soft shine and a light that runs around it. */
final class HaloDecoration extends Decoration {

  private static final int[] GOLD = ramp("a8640c e8a41c ffd44c fff0a0 ffffff");
  private static final int EDGE = rgb("5c3004");
  private static final double WIDE = 23;
  private static final double HIGH = 5.6;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    int y = 7 + round(sway(frame, 1.2));
    outlined(c, EDGE, layer -> ring(layer, y, frame));
    // Specks of light rise from the ring and go out.
    for (int i = 0; i < 7; i++) {
      int step = (frame + i * 5) % FRAMES;
      double angle = i * Math.TAU / 7 + .4;
      if (step < 9) {
        c.px(MID + Math.cos(angle) * (WIDE + 5), y + 8 + Math.sin(angle) * 5 - step, GOLD[step < 4 ? 4 : 2]);
      }
    }
    int[][] lights = {{8, 10, 0}, {67, 13, 6}, {25, 2, 10}, {53, 14, 3}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], twinkle(frame, light[2]), GOLD[4], GOLD[3]);
    }
    return c;
  }

  private static void ring(Canvas c, int y, int frame) {
    double light = (double) frame / FRAMES * Math.TAU;
    for (int py = y - 8; py <= y + 8; py++) {
      for (int px = 0; px < SIZE; px++) {
        double dx = (px + .5 - MID) / WIDE;
        double dy = (py + .5 - y) / HIGH;
        double far = Math.hypot(dx, dy);
        double inner = dy > 0 ? .7 : .78;
        if (far > 1 || far < inner) {
          continue;
        }
        double angle = Math.atan2(dy, dx);
        // The front is thicker and brighter than the back.
        int tone = dy > .1 ? 2 : 1;
        tone += far < inner + .1 ? 1 : far > .95 ? -1 : 0;
        tone += Math.cos(angle - light) > .86 ? 2 : Math.cos(angle - light) > .6 ? 1 : 0;
        c.px(px, py, GOLD[Math.max(0, Math.min(4, tone))]);
      }
    }
  }
}
