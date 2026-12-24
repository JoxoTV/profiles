package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Big glossy leaves with a band of light and golden dust. */
final class JungleDecoration extends Decoration {

  private static final int[] FRONT = ramp("0c3a2c 125038 1c7448 35a05a 8ce09c d8f27c 9cdc84");
  private static final int[] BACK = ramp("08281f 0c3a2c 125038 1f7c4c 4cb878 a4cc5c 6cb870");
  private static final int EDGE = rgb("061c14");

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double a = sway(frame, 2.4);
    double b = sway(frame, 2.4, 1.5);
    double d = sway(frame, 3, 3.0);
    GlossyLeaf.draw(c, EDGE, 13, 5, 96 + a, 29, 8.5, 2.5, BACK);
    GlossyLeaf.draw(c, EDGE, 6, 14, -9 + b, 35, 8.6, -2.5, FRONT);
    GlossyLeaf.draw(c, EDGE, 60, 4, 38 + d, 15, 4, 1, BACK);
    GlossyLeaf.draw(c, EDGE, 56, 11, 62 + a, 27, 6.6, -2, FRONT);
    GlossyLeaf.draw(c, EDGE, 4, 46, 22 + d, 19, 4.4, -1.4, BACK);
    GlossyLeaf.draw(c, EDGE, 5, 59, -4 + b, 22, 6.4, 1.6, FRONT);
    GlossyLeaf.draw(c, EDGE, 8, 62, 52 + a, 15, 4.6, 1, BACK);
    // A band of light travels from leaf to leaf.
    int[][] lights = {{20, 9, 0}, {33, 10, 13}, {64, 22, 8}, {18, 58, 4}, {9, 28, 10}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], Math.min(2, twinkle(frame, light[2])), rgb("fffff0"), rgb("d8f27c"));
    }
    int[][] dust = {{44, 8}, {70, 44}, {30, 70}, {47, 3}, {24, 50}};
    for (int i = 0; i < dust.length; i++) {
      int up = (frame + i * 3) % FRAMES;
      if (up < 11) {
        c.px(dust[i][0] + sway(frame, 1.6, i), dust[i][1] - up * .5, rgb(up % 4 < 2 ? "f4f0a0" : "b8d860"));
      }
    }
    return c;
  }
}
