package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Colorful butterflies from the garden that fly around the head and rest on small star flowers. */
final class ButterflyDecoration extends Decoration {

  private static final String OPEN = """
      ..kkk.....kkk..
      .kBBbk...kbBBk.
      kBwwBbk.kbBwwBk
      kBwBBbk.kbBBwBk
      kBBBbbkkkbbBBBk
      .kbbbbkhkbbbbk.
      ..kkdddhdddkk..
      ..kdDDdhdDDdk..
      .kdDwDdhdDwDdk.
      .kdDDdkhkdDDdk.
      ..kddk.k.kddk..
      ...kk.....kk...
      """;
  private static final String HALF = """
      ...kkk...kkk...
      ...kBbk.kbBk...
      ..kBwBk.kBwBk..
      ..kBBbk.kbBBk..
      ..kBBbkkkbBBk..
      ...kbbkhkbbk...
      ...kkddhddkk...
      ...kdDdhdDdk...
      ...kDwdhdwDk...
      ...kdDkhkDdk...
      ....kk.k.kk....
      """;
  private static final String CLOSED = """
      .....k...k.....
      ....kBk.kBk....
      ....kBk.kBk....
      ....kwk.kwk....
      ....kBbkbBk....
      ....kbbhbbk....
      .....kdhdk.....
      .....kDhDk.....
      .....kwhwk.....
      .....kDkDk.....
      ......k.k......
      """;
  private static final int[] STEM = ramp("16301c 2c6430 54a04c 98d878");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    // Small star flowers at the lower corners.
    int[][] flowers = {{-4, 78, 0}, {8, 84, 1}, {22, 86, 0}, {54, 86, 1}, {68, 84, 0}, {80, 78, 1}};
    for (int[] at : flowers) {
      double lean = sway(frame, 1.2, at[0] * .1);
      outlined(c, rgb("0c1c10"), layer -> {
        Plants.branch(layer, at[0], 90, at[0], at[1] + 5, round(at[0] + lean), at[1], 1.4, 1, STEM);
        Skies.dot(layer, at[0] + 3, at[1] + 7, 1.6, STEM[2]);
        Skies.dot(layer, at[0] - 3, at[1] + 6, 1.6, STEM[3]);
      });
      int petal = rgb(at[2] == 0 ? "ffe88c" : "c4e4ff");
      int x = round(at[0] + lean);
      outlined(c, rgb(at[2] == 0 ? "7c4c0c" : "28447c"), layer -> {
        for (int[] d : new int[][] {{0, -3}, {0, -2}, {0, 2}, {0, 3}, {-3, 0}, {-2, 0}, {2, 0}, {3, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}, {0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
          layer.px(x + d[0], at[1] + d[1], petal);
        }
        layer.px(x, at[1], rgb("ffffff"));
      });
    }
    String[] colors = {"14183c 4c8cf4 8cc4ff ffffff 2c5cc4 5c94f0 3c2c1c", "3c1408 f47c24 ffb85c fff4dc c4480c f08c34 2c1c14", "2c1040 b45cec dca4ff ffffff 7c30b4 b06ce4 241c30", "0c3420 34bc74 8cf0ac ffffff 188450 44c884 1c2c1c"};
    double[][] ways = {{-2, 14, 8, 7, 0}, {77, 22, 7, 9, 1.7}, {2, 54, 7, 6, 3.2}, {74, 60, 8, 6, 4.6}};
    for (int i = 0; i < ways.length; i++) {
      double turn = (double) frame / FRAMES * Math.TAU + ways[i][4];
      int x = round(ways[i][0] + Math.cos(turn) * ways[i][2] * .6);
      int y = round(ways[i][1] + Math.sin(turn * 2) * ways[i][3] * .5);
      int wing = Math.floorMod(frame + i, 4);
      c.stamp(wing == 0 ? OPEN : wing == 2 ? CLOSED : HALF, key("kbBwdDh", colors[i]), x - 7, y - 5);
    }
    for (int i = 0; i < 6; i++) {
      int glow = twinkle(frame, i * 3);
      if (glow > 0) {
        cross(c, new int[] {14, 62, -8, 84, 20, 56}[i], new int[] {-6, -4, 34, 42, 92, 92}[i], 1, rgb("fff4b8"));
      }
    }
    return c;
  }
}
