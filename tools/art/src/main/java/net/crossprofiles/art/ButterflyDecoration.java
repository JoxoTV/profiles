package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Colorful butterflies from the garden that fly around the head, above a garland with small star flowers. */
final class ButterflyDecoration extends Decoration {

  private static final int[] LEAF = ramp("10301c 1c5c30 38883c 64b44c a0dc70 d4f4a4");
  private static final int[][] WINGS = {ramp("101c4c 2c5cc4 5c9cf8 a8d8ff ffffff"), ramp("4c1808 cc5010 fc9430 ffcc70 fff4dc"), ramp("2c1048 8438bc bc70f0 e4b8ff ffffff"), ramp("0c3424 1c8c54 48cc80 a4f4b8 ffffff")};

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double[][] leaves = {{-2, 60, 230}, {2, 68, 190}, {8, 74, 165}, {16, 78, 150}, {26, 80, 170}, {32, 81, 20}, {44, 81, 160}, {50, 80, 10}, {60, 78, 30}, {68, 74, 15}, {74, 68, -10}, {78, 60, -50}, {4, 72, 60}, {20, 76, 70}, {38, 77, 90}, {56, 76, 110}, {72, 70, 120}};
    for (double[] at : leaves) {
      Blooms.leaf(c, at[0], at[1], at[2] + sway(frame, 5, at[0] * .1), 10, 5, LEAF);
    }
    double[][] flowers = {{-3, 58, 0}, {4, 69, 1}, {15, 77, 0}, {27, 80, 1}, {38, 80, 0}, {49, 80, 1}, {61, 77, 0}, {72, 69, 1}, {79, 58, 0}};
    for (double[] at : flowers) {
      this.star(c, at[0] + sway(frame, .6, at[0] * .1), at[1], at[2] == 0, frame + 8 + (int) at[0]);
    }
    // Every butterfly flies its own loop.
    double[][] ways = {{0, 8, 8, 6, 0, 9}, {76, 16, 7, 8, 1.7, 8.4}, {0, 36, 4, 6, 3.2, 6.8}, {76, 38, 4, 5, 4.6, 7}};
    for (int i = 0; i < ways.length; i++) {
      double turn = (double) frame / FRAMES * Math.TAU + ways[i][4];
      double open = .5 + .5 * Math.cos((frame + i) * Math.TAU / 4);
      Blooms.butterfly(c, ways[i][0] + Math.cos(turn) * ways[i][2] * .7, ways[i][1] + Math.sin(turn * 2) * ways[i][3] * .5, ways[i][5], open, (i % 2 == 0 ? -20 : 20) + Math.sin(turn) * 16, WINGS[i]);
    }
    for (int i = 0; i < 4; i++) {
      if (twinkle(frame, i * 4) > 0) {
        cross(c, new int[] {16, 60, -8, 85}[i], new int[] {-6, -4, 24, 28}[i], 1, rgb("fff4b8"));
      }
    }
    return c;
  }

  private void star(Canvas c, double cx, double cy, boolean gold, int frame) {
    int[] tones = gold ? ramp("7c480c f0a828 ffd860 fff4b8") : ramp("2c3c84 7c98ec b8d0ff ffffff");
    outlined(c, tones[0], layer -> {
      for (int dy = -6; dy <= 6; dy++) {
        for (int dx = -6; dx <= 6; dx++) {
          double far = Math.hypot(dx, dy);
          double petal = Math.abs(Math.cos((Math.atan2(dy, dx) + Math.PI / 2) * 2.5));
          if (far <= 2.2 + petal * 2.9) {
            layer.px(round(cx) + dx, round(cy) + dy, far < 1.3 ? rgb(gold ? "c86414" : "ffd860") : tones[far < 3 ? 3 : dy > 1 ? 1 : 2]);
          }
        }
      }
    });
    if (twinkle(frame, 0) > 2) {
      c.px(round(cx) + 1, round(cy) - 1, rgb("ffffff"));
    }
  }
}
