package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Dark clouds over the head. Rain falls from them, and lightning strikes twice in every loop. */
final class StormDecoration extends Decoration {

  private static final int[] DARK = ramp("1c1f30 2c3048 414762 5c6484 7e88a8 a4b0cc");
  private static final int[] FLASH = ramp("3c4470 5c68a0 8090cc a8b8ec d0dcff ffffff");
  private static final int[] BOLT = ramp("e88c10 ffd038 fff8b0 ffffff");
  private static final int[] RAIN = ramp("3c74c4 78b4f0 d0ecff");
  private static final int EDGE = rgb("0a0c18");

  /** The brightest moment of the lightning. */
  @Override
  int stillFrame() {
    return 3;
  }

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    for (int i = 0; i < 16; i++) {
      // Rain at both sides of the face and only a little in front of it.
      int x = i < 7 ? 1 + i * 2 : i < 14 ? 62 + (i - 7) * 2 : 26 + (i - 14) * 22;
      int step = (frame * 2 + i * 7) % FRAMES;
      int y = 20 + step * 7 / 2;
      if (y < 72) {
        c.px(x, y, RAIN[2]);
        c.px(x, y + 1, RAIN[1]);
        c.px(x, y + 2, RAIN[1]);
        c.px(x, y + 3, RAIN[0]);
      } else {
        c.px(x - 1, 73, RAIN[1]);
        c.px(x + 1, 73, RAIN[1]);
      }
    }
    boolean left = frame >= 2 && frame < 5;
    boolean right = frame >= 10 && frame < 13;
    if (left) {
      outlined(c, rgb("a84c08"), layer -> bolt(layer, 12, 16, -1, frame - 2));
    }
    if (right) {
      outlined(c, rgb("a84c08"), layer -> bolt(layer, 64, 16, 1, frame - 10));
    }
    double a = sway(frame, 1.2);
    CloudDecoration.cloud(c, right ? FLASH : DARK, a, CloudDecoration.Glow.NONE, new double[][] {{44, 9, 7}, {54, 8, 8}, {64, 12, 8}, {71, 17, 5}, {58, 16, 6}, {48, 15, 5}});
    CloudDecoration.cloud(c, left ? FLASH : DARK, -a, CloudDecoration.Glow.NONE, new double[][] {{5, 17, 5}, {12, 12, 8}, {22, 8, 8}, {33, 8, 7}, {18, 17, 6}, {28, 15, 5}, {39, 12, 5}});
    return c;
  }

  /** Bolt that jumps to the side twice on its way down. It gets thinner before it goes out. */
  private static void bolt(Canvas c, int x, int y, int side, int age) {
    int[][] way = {{0, 0}, {-3, 13}, {3, 13}, {-2, 30}, {3, 29}, {-5, 54}};
    for (int i = 0; i < way.length - 1; i++) {
      boolean step = i % 2 == 1;
      double width = (age == 1 ? 4.4 : 3) - i * .4;
      Shape part = Shape.line(x + side * way[i][0], y + way[i][1], x + side * way[i + 1][0], y + way[i + 1][1], step ? 2 : width);
      Shape.smooth(c, part, BOLT, (px, py) -> age == 1 ? 2.4 : 1.6);
    }
  }
}
