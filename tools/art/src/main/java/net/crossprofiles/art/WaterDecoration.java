package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Ring of water that runs around the head, with floating and jumping drops. */
final class WaterDecoration extends Decoration {

  // Tones: deep, dark, base, light, foam.
  private static final int[] WATER = ramp("0c4a6c 1280a0 20b6cc 78ecec f2ffff");
  private static final int EDGE = rgb("06304a");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    outlined(c, EDGE, layer -> ring(layer, (double) frame / FRAMES * Math.TAU));
    double[][] drops = {{4, 37, 2.2, 0}, {5, 25, 3, 1.5}, {9, 15, 1.6, 3}, {57, 7, 1.7, .8}, {50, 4, 1.2, 2.4}, {44, 2, .8, 4}};
    for (double[] drop : drops) {
      double x = drop[0] + sway(frame, .9, drop[3]);
      double y = drop[1] + sway(frame, 1.5, drop[3] + 1);
      outlined(c, EDGE, layer -> drop(layer, x, y, drop[2]));
    }
    // Drops that jump out of the ring.
    int[][] jumps = {{20, 62}, {54, 63}, {38, 68}, {66, 50}};
    for (int i = 0; i < jumps.length; i++) {
      int step = (frame + i * 4) % FRAMES;
      if (step < 8) {
        double x = jumps[i][0] + (step - 4) * (i % 2 == 1 ? .5 : -.5);
        double y = jumps[i][1] - step * (7 - step) * .75;
        c.px(x, y, WATER[4]);
        c.px(x, y + 1, WATER[3]);
      }
    }
    return c;
  }

  private static void ring(Canvas c, double turn) {
    for (int py = -MARGIN; py < SIZE + MARGIN; py++) {
      for (int px = -MARGIN; px < SIZE + MARGIN; px++) {
        double dx = px - MID + .5;
        double dy = py - MID + .5;
        double r = Math.hypot(dx, dy);
        // 0 is right, 90 is below, 180 is left.
        double angle = (Math.toDegrees(Math.atan2(dy, dx)) + 360) % 360;
        if (angle >= 172 && angle <= 314) {
          continue;
        }
        // 0 is the upper right end, 1 the left end.
        double at = (angle + 46) % 360 / 218;
        double body = 1.1 + 4.6 * Math.pow(Math.sin(Math.PI * Math.min(1, Math.pow(at, 1.25))), 1.1);
        double wave = Math.sin(Math.toRadians(angle) * 7 - turn * 2) * .9 + Math.sin(Math.toRadians(angle) * 4 + turn) * .7;
        double inner = 36.6 - body - Math.max(0, wave) * Math.min(1, at * 2);
        double outer = 37 + Math.min(0, wave) * .4;
        if (r < inner || r > outer) {
          continue;
        }
        double k = (r - inner) / Math.max(1, outer - inner);
        boolean crest = Math.sin(Math.toRadians(angle) * 5 - turn * 2) > .72 && body > 2.4;
        c.px(px, py, WATER[crest && k < .42 ? 4 : k < .25 ? 3 : k < .6 ? 2 : k < .86 ? 1 : 0]);
      }
    }
  }

  private static void drop(Canvas c, double x, double y, double r) {
    for (int py = (int) (y - r) - 2; py < (int) (y + r) + 3; py++) {
      for (int px = (int) (x - r) - 1; px < (int) (x + r) + 2; px++) {
        if (Math.hypot(px - x, (py - y) * .8) <= r) {
          boolean lit = px <= x - r * .2 && py <= y - r * .2;
          c.px(px, py, WATER[lit ? 4 : py < y + r * .6 ? 2 : 1]);
        }
      }
    }
  }
}
