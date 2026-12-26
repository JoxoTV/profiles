package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;

/** Wreath of sunflowers that nod a little, with a bee that visits them. */
final class SunflowerDecoration extends Decoration {

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double[][] leaves = {{12, 6, 150, 18, 6}, {28, 0, -160, 14, 5}, {66, 4, -10, 15, 6}, {76, 20, 60, 14, 6}, {2, 22, 120, 15, 5}, {3, 62, 200, 12, 6}, {22, 76, 170, 16, 6}, {44, 78, 10, 18, 6}, {70, 70, 30, 14, 6}, {75, 54, -40, 13, 5}, {34, 76, 100, 9, 4}};
    for (double[] at : leaves) {
      Blooms.leaf(c, at[0], at[1], at[2] + sway(frame, 4, at[0] * .1), at[3], at[4], Blooms.LEAF);
    }
    double[][] flowers = {{31, 4, 7}, {15, 2, 8}, {0, 11, 9}, {51, 4, 8}, {77, 27, 8}, {68, 9, 12}, {-1, 45, 8}, {77, 44, 7}, {38, 77, 8}, {56, 75, 9}, {72, 63, 11}, {4, 62, 11}, {20, 74, 10}};
    for (double[] at : flowers) {
      double phase = at[0] * .09 + at[1] * .05;
      Blooms.sunflower(c, at[0] + sway(frame, .7, phase), at[1] + sway(frame, .5, phase + 1), at[2], sway(frame, 6, phase));
    }
    // The bee flies an eight between the flowers on the right.
    double part = (double) frame / FRAMES * Math.TAU;
    int x = round(79 + Math.sin(part) * 2);
    int y = round(-2 + Math.sin(part * 2) * 3);
    c.stamp(Sprites.BEE, key("kyYwW", frame % 2 == 0 ? "2c1409 e09a1c ffd040 bcdce4 f4ffff" : "2c1409 e09a1c ffd040 e4f4f8 bcdce4"), x - 8, y - 6);
    return c;
  }
}
