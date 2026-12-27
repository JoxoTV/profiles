package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Vines from the garden that climb around the head, with flowers that only open in the moonlight. */
final class VineDecoration extends Decoration {

  private static final int[] LEAF = ramp("0c2c2c 185048 2c7c60 50ac78 8cdc98 ccffc4");
  private static final int[] WOOD = ramp("142418 2c4c2c 4c7440");
  private static final int[] MOON = ramp("2c2860 6c64c0 a8a4f0 dcdcff ffffff");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    outlined(c, rgb("081414"), layer -> {
      for (int side : new int[] {-1, 1}) {
        for (int step = 0; step < 92; step++) {
          double part = step / 91.0;
          double x = 37.5 + side * (34 + Math.sin(part * 9 + side) * 3.4);
          double y = 80 - part * 78;
          Skies.dot(layer, x, y, 1.9 - part * .7, WOOD[step % 5 < 2 ? 1 : 2]);
        }
      }
      for (int step = 0; step < 70; step++) {
        double part = step / 69.0;
        Skies.dot(layer, 4 + part * 68, 3 - Math.sin(part * Math.PI) * 6 + Math.sin(part * 14) * 1.4, 1.4, WOOD[step % 5 < 2 ? 1 : 2]);
      }
    });
    for (int i = 0; i < 9; i++) {
      for (int side : new int[] {-1, 1}) {
        double y = 74 - i * 8.6;
        double x = 37.5 + side * (35 + Math.sin((80 - y) / 78 * 9 + side) * 3.4);
        double out = side * (i % 2 == 0 ? 1 : -1);
        Blooms.leaf(c, x, y, (out > 0 ? -24 : 204) + sway(frame, 6, i + side), 9.5, 5.4, LEAF);
      }
    }
    for (int i = 0; i < 6; i++) {
      Blooms.leaf(c, 10 + i * 11, 1 - Math.sin(i / 5.0 * Math.PI) * 5, (i % 2 == 0 ? 70 : -70) + sway(frame, 6, i), 8, 4.8, LEAF);
    }
    double[][] flowers = {{0, 66, 6}, {4, 34, 5}, {75, 52, 6}, {70, 18, 5}, {18, -2, 5}, {56, -3, 5.4}, {76, 78, 5}, {8, 80, 4.6}};
    for (int i = 0; i < flowers.length; i++) {
      this.flower(c, flowers[i][0], flowers[i][1] + sway(frame, .7, i), flowers[i][2] * (1 + sway(frame, .07, i * 1.3)), frame + i * 2);
    }
    for (int i = 0; i < 7; i++) {
      double rise = Math.floorMod(frame * 3 + i * 23, 48) / 48.0;
      int light = rise < .15 || rise > .8 ? 2 : 4;
      c.px(round((i % 2 == 0 ? -2 : 74) + Math.sin(rise * 8 + i) * 5), round(76 - rise * 70), MOON[light]);
    }
    return c;
  }

  private void flower(Canvas c, double cx, double cy, double r, int frame) {
    for (int dy = -8; dy <= 8; dy++) {
      for (int dx = -8; dx <= 8; dx++) {
        double far = Math.hypot(dx, dy);
        if (far < r + 2.6 && Scenery.threshold(round(cx) + dx, round(cy) + dy) < (r + 2.6 - far) / 7) {
          c.px(round(cx) + dx, round(cy) + dy, MOON[1]);
        }
      }
    }
    outlined(c, MOON[0], layer -> {
      for (int dy = -8; dy <= 8; dy++) {
        for (int dx = -8; dx <= 8; dx++) {
          double far = Math.hypot(dx, dy);
          double petal = Math.abs(Math.cos(Math.atan2(dy, dx) * 2.5));
          if (far <= r * (.45 + petal * .6)) {
            layer.px(round(cx) + dx, round(cy) + dy, far < 1.3 ? rgb(twinkle(frame, 0) > 0 ? "fffbe0" : "ffe07a") : MOON[far < r * .5 ? 4 : petal > .6 ? 3 : 2]);
          }
        }
      }
    });
  }
}
