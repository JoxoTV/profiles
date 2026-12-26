package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Ring of fire. Its flames lick up and outwards, and sparks fly away from it. */
final class FireDecoration extends Decoration {

  private static final int[] FIRE = ramp("9c1c04 dc440c fc8018 ffbc34 fff08c fffff0");
  private static final int EDGE = rgb("3c0804");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    outlined(c, EDGE, layer -> flames(layer, (double) frame / FRAMES * Math.TAU));
    for (int i = 0; i < 9; i++) {
      int step = (frame + i * 5) % FRAMES;
      double angle = -Math.PI / 2 + (i - 4) * .52;
      double x = MID + Math.cos(angle) * (30 + step * .4) + Math.sin(step * .8 + i) * 1.5;
      double y = MID + Math.sin(angle) * 30 - step * 1.3;
      if (step < 12) {
        c.px(x, y, FIRE[step < 5 ? 4 : step < 9 ? 3 : 1]);
      }
    }
    return c;
  }

  private static void flames(Canvas c, double turn) {
    for (int py = -MARGIN; py < SIZE + MARGIN; py++) {
      for (int px = -MARGIN; px < SIZE + MARGIN; px++) {
        double dx = px + .5 - MID;
        double dy = py + .5 - MID;
        double angle = Math.atan2(dy, dx);
        double r = Math.hypot(dx, dy);
        // Fire goes up: the flames are longest at the top, and at the sides they lean upwards.
        double up = -Math.sin(angle);
        double lean = angle + Math.cos(angle) * (r - 30) * .03;
        double tongue = Math.pow(Math.abs(Math.sin(lean * 7 + Math.sin(turn) * .5)), 1.6) * (.72 + .28 * Math.sin(lean * 3 + turn * 2))
            + .35 * Math.pow(Math.abs(Math.sin(lean * 11.5 - turn)), 2);
        double inner = 29.6 - .8 * Math.sin(lean * 9 + turn * 2);
        double outer = 31.4 + tongue * (4.4 + up * 3.4);
        if (r < inner || r > outer) {
          continue;
        }
        double part = (r - inner) / (outer - inner);
        double heat = 5.4 - part * 5.2 + .7 * Math.sin(lean * 13 + turn * 3);
        c.px(px, py, FIRE[Math.max(0, Math.min(5, (int) heat))]);
      }
    }
  }
}
