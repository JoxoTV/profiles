package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;

/** Spring flowers that climb up at the left side: white and violet tulips, orange roses, and many round leaves. */
final class TulipDecoration extends Decoration {

  private static final int[] VIOLET = ramp("241440 7c5cb4 b49ce4 e0d4fc ffffff");
  private static final int[] PINK = ramp("4c1430 b44c84 ec88b4 ffc4dc fff4f8");
  private static final int[] ORANGE = ramp("4c1408 b43c1c ec7038 ffa868 ffe0b0");
  private static final int[] LEAF = ramp("10301c 1c5c34 34884c 64b468 a4e08c d8f8b4");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double[][] leaves = {{4, 28, 200, 13, 5}, {8, 44, 160, 13, 5}, {6, 40, 230, 12, 5}, {4, 56, 190, 14, 6}, {8, 64, 140, 14, 6}, {16, 70, 100, 13, 6}, {24, 72, 70, 13, 5}, {30, 72, 120, 12, 5}, {38, 72, 60, 13, 5}, {46, 73, 100, 11, 5},
        {52, 72, 30, 13, 5}, {60, 74, 70, 11, 5}, {66, 72, 10, 14, 5}, {2, 70, 170, 12, 5}, {12, 62, 60, 10, 4}, {32, 74, 20, 12, 4}, {8, 18, 240, 11, 4}, {14, 8, 210, 11, 4}};
    for (double[] at : leaves) {
      Blooms.leaf(c, at[0], at[1], at[2] + sway(frame, 5, at[0] * .12 + at[1] * .05), at[3], at[4], LEAF);
    }
    double[][] tulips = {{17, 0, 9, 14, 0}, {2, 12, 8.5, -16, 0}, {-3, 30, 8, -24, 1}, {14, 24, 7.5, 10, 0}, {4, 46, 7.5, -10, 1}, {70, 66, 8, 20, 0}, {80, 74, 6.5, 32, 1}};
    for (double[] at : tulips) {
      double phase = at[0] * .1 + at[1] * .04;
      Blooms.tulip(c, at[0] + sway(frame, 1, phase), at[1], at[2], at[3] + sway(frame, 5, phase), at[4] == 0 ? VIOLET : PINK);
    }
    double[][] roses = {{0, 60, 8}, {15, 62, 7}, {10, 76, 8.5}, {27, 72, 8}, {44, 78, 7}, {57, 76, 6.5}, {36, 82, 5}};
    for (double[] at : roses) {
      Blooms.rose(c, at[0], at[1] + sway(frame, .6, at[0] * .2), at[2], ORANGE);
    }
    this.butterfly(c, frame);
    return c;
  }

  /** Flutters at the upper right side. */
  private void butterfly(Canvas c, int frame) {
    double part = (double) frame / FRAMES * Math.TAU;
    int x = round(68 + Math.cos(part) * 9);
    int y = round(4 + Math.sin(part * 2) * 5);
    String open = """
        .kk...kk.
        kBbk.kbBk
        kBbbkbbBk
        kBbwkwbBk
        .kbbkbbk.
        .kBbkbBk.
        ..kk.kk..
        """;
    String closed = """
        ...k.k...
        ..kbkbk..
        ..kbkbk..
        ..kwkwk..
        ..kbkbk..
        ...kkk...
        ....k....
        """;
    c.stamp(frame % 2 == 0 ? open : closed, key("kbBw", "101c44 70b8ff 3c74e4 e4f4ff"), x - 4, y - 3);
  }
}
