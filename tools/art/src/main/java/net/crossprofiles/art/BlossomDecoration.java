package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Glowing crystal flowers from the garden. Their petals float around the head. */
final class BlossomDecoration extends Decoration {

  private static final int[][] GLOW = {ramp("143c6c 2c88c8 6cd4f8 c0f8ff ffffff"), ramp("4c1c6c 9c4ccc dc94f8 fcd8ff ffffff")};
  private static final int[] LEAF = ramp("0c2838 185068 2c8494 60bcb8 a8ecdc e0fff4");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double[][] leaves = {{0, 70, 200}, {6, 80, 150}, {16, 84, 110}, {28, 86, 60}, {48, 86, 120}, {60, 84, 70}, {70, 80, 30}, {76, 70, -20}, {-2, 56, 220}, {78, 56, -40}};
    for (double[] at : leaves) {
      Blooms.leaf(c, at[0], at[1], at[2] + sway(frame, 5, at[0] * .1), 12, 5.4, LEAF);
    }
    double[][] flowers = {{-1, 62, 9, 0}, {12, 78, 10, 1}, {30, 84, 7.5, 0}, {48, 84, 7.5, 1}, {65, 78, 10, 0}, {77, 62, 9, 1}, {-3, 44, 6, 1}, {79, 44, 6, 0}};
    for (int i = 0; i < flowers.length; i++) {
      this.crystal(c, flowers[i][0], flowers[i][1], flowers[i][2] * (1 + sway(frame, .05, i)), GLOW[(int) flowers[i][3]], i * 20 + sway(frame, 5, i), frame + i * 2);
    }
    // Petals rise and turn on their way around the head.
    for (int i = 0; i < 9; i++) {
      double part = Math.floorMod(frame * 2 + i * 11, 32) / 32.0 + i / 9.0 * .03;
      double angle = Math.PI * (.95 + part * 1.15) + (i % 2 == 0 ? 0 : -.1);
      double far = 43 + Math.sin(i * 2.1) * 4;
      int x = round(37.5 + Math.cos(angle) * far);
      int y = round(38 + Math.sin(angle) * far * 1.02);
      if (y > 56) {
        continue;
      }
      int[] tones = GLOW[i % 2];
      boolean flat = Math.floorMod(frame + i, 4) < 2;
      outlined(c, tones[0], layer -> {
        layer.rect(x - 1, y - (flat ? 0 : 1), 3, flat ? 1 : 3, tones[2]);
        layer.px(x, y - (flat ? 1 : 2), tones[3]);
        layer.px(x - 1, y, tones[3]);
      });
    }
    return c;
  }

  private void crystal(Canvas c, double cx, double cy, double r, int[] tones, double turn, int frame) {
    int reach = round(r) + 4;
    for (int dy = -reach; dy <= reach; dy++) {
      for (int dx = -reach; dx <= reach; dx++) {
        double far = Math.hypot(dx, dy);
        if (far < r + 3.4 && Scenery.threshold(round(cx) + dx, round(cy) + dy) < (r + 3.4 - far) / 9) {
          c.px(round(cx) + dx, round(cy) + dy, tones[1]);
        }
      }
    }
    outlined(c, tones[0], layer -> {
      for (int dy = -reach; dy <= reach; dy++) {
        for (int dx = -reach; dx <= reach; dx++) {
          double far = Math.hypot(dx, dy);
          double angle = Math.atan2(dy, dx) - Math.toRadians(turn);
          double wedge = Math.abs(Math.floorMod((int) Math.round(Math.toDegrees(angle)), 60) - 30) / 30.0;
          if (far <= r * (.4 + wedge * .62)) {
            boolean lit = Math.floorMod((int) Math.round(Math.toDegrees(angle)), 60) < 30;
            layer.px(round(cx) + dx, round(cy) + dy, far < r * .26 ? rgb(twinkle(frame, 0) > 0 ? "ffffff" : "fff4b8") : tones[Math.min(4, (lit ? 3 : 2) - (far > r * .75 && !lit ? 1 : 0) + (wedge > .9 && lit ? 1 : 0))]);
          }
        }
      }
    });
  }
}
