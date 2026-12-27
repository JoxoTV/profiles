package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.polygon;
import static net.crossprofiles.art.Shape.roundBox;
import static net.crossprofiles.art.Shape.smooth;

/** Badges for discovering the addon: a compass, a paw, a frozen card, and a snail. */
final class CozyAwards {

  private static final int SIZE = 24;
  private static final int WHITE = rgb("ffffff");
  private static final int PAW = 36;

  private CozyAwards() {
  }

  private static void part(Canvas c, String outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, rgb(outline), layer -> smooth(layer, shape, tones, tone));
  }

  /** The compass from the game: a gray case, a dark face, and a red needle. */
  static Canvas compass() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] iron = ramp("3c4048 646a74 8c94a0 b8c0ca e0e6ec ffffff");
    part(c, "14161c", ellipse(11.5, 11.5, 10.6, 10.6), iron, (x, y) -> 3 - (x - 11.5 + y - 11.5) * .16);
    smooth(c, ellipse(11.5, 11.5, 8, 8), ramp("0c1018 181e2c 263044 364460"), (x, y) -> 1.2 + (x - 11.5 + y - 11.5) * .1);
    for (int[] mark : new int[][] {{11, 4, 2, 2}, {11, 18, 2, 2}, {4, 11, 2, 2}, {18, 11, 2, 2}}) {
      c.rect(mark[0], mark[1], mark[2], mark[3], rgb("8c9cb8"));
    }
    smooth(c, polygon(16.8, 5.6, 13.6, 13.2, 10, 9.8), ramp("8c1018 d42430 ff5c58 ffb0a4"), (x, y) -> y < 24.5 - x * 1.05 - 1 ? 2.3 : 1.1);
    smooth(c, polygon(6.4, 17.6, 9.8, 10, 13.4, 13.4), ramp("5c6474 a0aabc d8e0ec ffffff"), (x, y) -> y < 24.5 - x * 1.05 ? 2.3 : 1.1);
    c.rect(11, 11, 2, 2, rgb("ffe07a"));
    c.px(11, 11, WHITE);
    c.rect(5, 3, 3, 1, WHITE);
    c.rect(3, 5, 1, 3, WHITE);
    return c;
  }

  /** Paw with soft pads and a little glitter. */
  static Canvas paw() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] fur = ramp("7c3c14 b8642c e8944c ffbe7c ffe0b4");
    Shape pads = ellipse(5, 9.4, 2.7, 3.6).and(ellipse(9, 5.4, 2.7, 3.8)).and(ellipse(14.4, 5.4, 2.7, 3.8)).and(ellipse(18.4, 9.4, 2.7, 3.6));
    Shape palm = ellipse(11.7, 16, 6.4, 4.8).and(ellipse(11.7, 13.6, 4.4, 3.6));
    part(c, "34160a", palm.and(pads), fur, (x, y) -> 3 - (y - (y > 11 ? 14 : 5)) * .3 - (x - 11.5) * .06);
    int[] pink = ramp("b04c5c e47c8c ffaebc ffe0e6");
    smooth(c, ellipse(11.7, 16.4, 4, 2.8).and(ellipse(11.7, 14.6, 2.4, 1.8)), pink, (x, y) -> 2.2 - (y - 15) * .4);
    for (double[] at : new double[][] {{5, 9.8}, {9, 5.8}, {14.4, 5.8}, {18.4, 9.8}}) {
      smooth(c, ellipse(at[0], at[1], 1.4, 1.9), pink, (x, y) -> 2.2 - (y - at[1]) * .5);
    }
    Decoration.sparkle(c, 20, 3, 2, WHITE, rgb("ffe07a"));
    Decoration.sparkle(c, 3, 19, 2, WHITE, rgb("ffe07a"));
    c.px(20, 19, rgb("ffe07a"));
    return c;
  }

  /** Black paw for the title of the card, with soft pads and a little shine. It is finer than the other icons. */
  static Canvas blackPaw() {
    Canvas c = new Canvas(PAW, PAW);
    int[] fur = ramp("050406 0e0c10 1a171d 2a2630 443e4c");
    int[] pad = ramp("1c1820 2e2834 443b49 6c6072");
    // The outer toes lean to the sides.
    double[][] toes = {{5.4, 14.4, 3.6, 5, -.38}, {12.6, 7.6, 3.7, 5.6, -.12}, {22.4, 7.6, 3.7, 5.6, .12}, {29.6, 14.4, 3.6, 5, .38}};
    for (double[] toe : toes) {
      smooth(c, leaning(toe, 1), fur, (x, y) -> 2.5 - (y - toe[1]) * .22 - (x - toe[0]) * .14);
      smooth(c, leaning(new double[] {toe[0], toe[1] + .9, toe[2], toe[3], toe[4]}, .52), pad, (x, y) -> 1.7 - (y - toe[1]) * .28);
      c.rect((int) Math.round(toe[0] - 1.6), (int) Math.round(toe[1] - toe[3] * .62), 2, 1, rgb("b4a8bc"));
    }
    Shape palm = ellipse(17.5, 21.6, 7.4, 6.2).and(ellipse(11.4, 26.6, 5.6, 4.9)).and(ellipse(23.6, 26.6, 5.6, 4.9)).and(ellipse(17.5, 26, 6, 4.4));
    smooth(c, palm, fur, (x, y) -> 2.6 - (y - 22) * .16 - (x - 17.5) * .06);
    Shape soft = ellipse(17.5, 22.8, 4.4, 3.8).and(ellipse(13.2, 26.4, 3.4, 2.8)).and(ellipse(21.8, 26.4, 3.4, 2.8)).and(ellipse(17.5, 25.6, 4, 2.6));
    smooth(c, soft, pad, (x, y) -> 1.8 - (y - 24) * .26);
    c.rect(13, 17, 4, 1, rgb("b4a8bc"));
    c.rect(12, 18, 2, 1, rgb("8c7e92"));
    return c;
  }

  /** Ellipse that is turned around its middle: place, both radii, and the angle. */
  private static Shape leaning(double[] toe, double size) {
    double cos = Math.cos(toe[4]);
    double sin = Math.sin(toe[4]);
    return (x, y) -> Math.pow(((x - toe[0]) * cos + (y - toe[1]) * sin) / (toe[2] * size), 2) + Math.pow(((y - toe[1]) * cos - (x - toe[0]) * sin) / (toe[3] * size), 2) <= 1;
  }

  /** Small card inside of a block of ice, with icicles and a crystal of snow. */
  static Canvas frozen() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] ice = ramp("3c78bc 6cace4 9cd4f8 ccf0ff f4fdff ffffff");
    Shape block = roundBox(1.6, 2.6, 21.4, 17.4, 2.4);
    Shape drops = polygon(3, 17, 6.4, 17, 4.6, 22.4).and(polygon(8, 17, 11, 17, 9.4, 20.6)).and(polygon(12.4, 17, 16, 17, 14.2, 23)).and(polygon(17.4, 17, 20.6, 17, 19, 21));
    part(c, "123c74", block.and(drops), ice, (x, y) -> y > 17 ? 3.6 - (y - 17) * .5 : 2.6 - (x - 11 + y - 10) * .08);
    c.rect(5, 6, 13, 9, rgb("24508c"));
    c.rect(6, 7, 11, 7, rgb("5c94d0"));
    c.rect(7, 8, 3, 3, rgb("e8f8ff"));
    c.rect(11, 8, 5, 1, rgb("c4e8fc"));
    c.rect(11, 10, 4, 1, rgb("c4e8fc"));
    c.rect(7, 12, 9, 1, rgb("94c8f0"));
    for (int i = 0; i < 6; i++) {
      c.px(3 + i, 9 - i, WHITE);
      if (i < 4) {
        c.px(16 + i, 14 - i, rgb("f4fdff"));
      }
    }
    int[][] flake = {{19, 2}, {19, 3}, {19, 4}, {19, 5}, {19, 6}, {17, 4}, {18, 4}, {20, 4}, {21, 4}, {18, 3}, {20, 5}, {18, 5}, {20, 3}};
    for (int[] at : flake) {
      c.px(at[0], at[1], WHITE);
    }
    return c;
  }

  /** Happy snail that takes its time. */
  static Canvas snail() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] skin = ramp("8c6428 c4943c ecc464 ffe49c fff8d4");
    part(c, "3c2408", roundBox(2, 17.4, 21, 21, 1.6).and(ellipse(5, 13.4, 3.8, 4.6)).and(polygon(18, 18, 23, 20.8, 17, 21)), skin, (x, y) -> 3.2 - (y - 12) * .22);
    for (int[] eye : new int[][] {{2, 5}, {7, 4}}) {
      c.rect(eye[0], eye[1], 1, 6, rgb("3c2408"));
      c.rect(eye[0] + 1, eye[1] + 1, 1, 5, rgb("ecc464"));
      c.rect(eye[0] + 2, eye[1] + 1, 1, 5, rgb("3c2408"));
      c.rect(eye[0], eye[1] - 1, 3, 2, rgb("3c2408"));
      c.px(eye[0] + 1, eye[1] - 1, WHITE);
    }
    int[] shell = ramp("6c2c5c a0487c d8749c f8a8bc ffd8dc");
    part(c, "2c0c28", ellipse(13.8, 11.6, 7.6, 7.4), shell, (x, y) -> {
      double far = Math.hypot(x - 13.8, y - 11.6);
      double turn = Math.atan2(y - 11.6, x - 13.8) / Math.TAU * 3.4;
      return 3 - (x - 13.8 + y - 11.6) * .12 - (Math.floorMod((int) Math.round(far - turn), 4) == 0 ? 1.6 : 0);
    });
    c.rect(11, 6, 3, 1, WHITE);
    // Closed eyes and a smile.
    c.rect(3, 13, 2, 1, rgb("3c2408"));
    c.rect(6, 13, 2, 1, rgb("3c2408"));
    c.px(4, 15, rgb("3c2408"));
    c.px(5, 16, rgb("3c2408"));
    c.px(6, 15, rgb("3c2408"));
    c.px(2, 14, rgb("f08c7c"));
    c.px(8, 14, rgb("f08c7c"));
    return c;
  }
}
