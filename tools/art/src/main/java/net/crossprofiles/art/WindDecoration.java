package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Whirl of air: three breaths of wind chase each other around the head and take leaves along. */
final class WindDecoration extends Decoration {

  private static final int EDGE = rgb("0c2434");
  private static final int[][] LEAVES = {ramp("1c4c2c 3c8848 70bc58 c4ec88"), ramp("6c3c10 b87820 ecb044 ffe89c"), ramp("742c1c c0542c f08c4c ffd090")};

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double turn = frame * 360.0 / FRAMES;
    double a = sway(frame, 1);
    Skies.cloud(c, EDGE, WindTheme.CLOUD, null, null, EclipseDecoration.moved(a, new double[][] {{-6, 78, 3}, {0, 74, 5}, {8, 72, 6}, {17, 75, 5}, {25, 79, 3}}));
    Skies.cloud(c, EDGE, WindTheme.CLOUD, null, null, EclipseDecoration.moved(-a, new double[][] {{56, 8, 3}, {63, 4, 5}, {72, 3, 6}, {80, 6, 4}, {68, 8, 4}}));
    outlined(c, EDGE, layer -> this.breath(layer, turn, 38.5, 118, 4.2, 0));
    outlined(c, EDGE, layer -> this.breath(layer, turn + 120, 40.5, 104, 3.4, 1));
    outlined(c, EDGE, layer -> this.breath(layer, turn + 240, 38.5, 118, 4.2, 2));
    outlined(c, EDGE, layer -> this.breath(layer, turn + 62, 37, 58, 2, 3));
    outlined(c, EDGE, layer -> this.breath(layer, turn + 190, 38, 50, 2, 4));
    for (int i = 0; i < 5; i++) {
      double angle = Math.toRadians(turn + 30 + i * 72);
      double far = 43 + sway(frame, 1.5, i * 1.7, 2);
      int[] tones = LEAVES[i % 3];
      double x = MID + Math.cos(angle) * far;
      double y = MID + Math.sin(angle) * far;
      double lean = turn + i * 72 + 120 + sway(frame, 25, i, 2);
      outlined(c, EDGE, layer -> leaf(layer, x - Math.cos(Math.toRadians(lean)) * 3.5, y - Math.sin(Math.toRadians(lean)) * 3.5, lean, 8, 2.4, tones, LeafShape.SLIM));
    }
    return c;
  }

  /** Part of a circle that is thick in front and rolls up there, and thin at its end. */
  private void breath(Canvas c, double head, double radius, double length, double width, int number) {
    int steps = (int) (length * 2);
    double curl = width > 3 ? 4.2 : 0;
    int round = (int) (curl * 13);
    for (int pass = 0; pass < 3; pass++) {
      for (int i = 0; i <= steps + round; i++) {
        double x;
        double y;
        double part = Math.min(1, (double) i / steps);
        if (i <= steps) {
          double angle = Math.toRadians(head - length + part * length);
          double far = radius + Math.sin(part * Math.PI * 1.6 + number) * 1.2;
          x = MID + Math.cos(angle) * far;
          y = MID + Math.sin(angle) * far;
        } else {
          // The tip rolls up to the outside.
          double rolled = (double) (i - steps) / round;
          double angle = Math.toRadians(head);
          double far = radius + Math.sin(Math.PI * 1.6 + number) * 1.2;
          double r = curl * (1 - rolled * .7);
          double bow = rolled * Math.PI * 2.7;
          double forward = Math.sin(bow) * r;
          double outward = curl - Math.cos(bow) * r;
          x = MID + Math.cos(angle) * (far + outward) - Math.sin(angle) * forward;
          y = MID + Math.sin(angle) * (far + outward) + Math.cos(angle) * forward;
        }
        double tip = i <= steps ? 1 : 1 - (double) (i - steps) / round * .5;
        double r = width / 2 * Math.min(1, part * 1.5 + .15) * tip;
        int color = WindTheme.AIR[pass];
        double shift = pass == 0 ? .6 : pass == 1 ? 0 : -.4;
        double size = pass == 2 ? r * .45 : r;
        if (pass < 2 || r > .8) {
          Skies.dot(c, x + shift, y + shift, size, color);
        }
      }
    }
  }
}
