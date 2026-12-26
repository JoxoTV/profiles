package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Striped headdress of a pharaoh with a golden band, a cobra that sways, and a braided beard. */
final class PharaohDecoration extends Decoration {

  private static final int[] GOLD = ramp("7c4808 b8780c e8b020 ffdc54 fff8b4");
  private static final int[] BLUE = ramp("0c1c58 183494 2858d0 5c90f4 a8ccff");
  private static final int[] TURQUOISE = ramp("0c5458 1c9490 58dccc c8fff0");
  private static final int EDGE = rgb("1c1004");

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    outlined(c, EDGE, layer -> cloth(layer, frame));
    outlined(c, EDGE, layer -> band(layer, frame));
    outlined(c, EDGE, layer -> beard(layer));
    outlined(c, EDGE, layer -> cobra(layer, sway(frame, 1.6), frame));
    int[][] lights = {{8, 30, 0}, {67, 44, 6}, {24, 9, 10}, {55, 15, 3}};
    for (int[] light : lights) {
      sparkle(c, light[0], light[1], twinkle(frame, light[2]), GOLD[4], GOLD[3]);
    }
    return c;
  }

  /** The cloth lies over the head and falls down at both sides. A light runs over its stripes. */
  private static void cloth(Canvas c, int frame) {
    double shine = (double) frame / FRAMES * 110 - 15;
    for (int y = 3; y < 73; y++) {
      double outer = y < 16 ? 17 + 15.5 * Math.sqrt(1 - Math.pow((16 - y) / 13.0, 2)) : 32.5 + (y - 16) * .085;
      double inner = y < 20 ? 0 : 22 - Math.max(0, y - 52) * .28;
      for (int x = 0; x < SIZE; x++) {
        double off = Math.abs(x + .5 - MID);
        if (off > outer || off < inner) {
          continue;
        }
        double along = y - off * (y < 20 ? .75 : .28);
        boolean gold = Math.floorMod((int) Math.floor(along / 4), 2) == 0;
        double fold = Math.sin(off * .9) * .5;
        double light = 2 + fold - (off > outer - 2.5 ? 1 : 0) + (off < inner + 1.5 && y >= 20 ? 1 : 0) - (Math.floorMod((int) Math.floor(along), 4) == 3 ? .8 : 0);
        if (Math.abs(along - shine) < 4) {
          light += 1;
        }
        int tone = Math.max(0, Math.min(4, (int) Math.round(light)));
        c.px(x, y, gold ? GOLD[tone] : BLUE[tone]);
      }
    }
  }

  private static void band(Canvas c, int frame) {
    for (int x = 13; x < 63; x++) {
      double off = Math.abs(x + .5 - MID) / 25;
      int y = 15 + round(off * off * 3);
      c.rect(x, y, 1, 5, GOLD[2]);
      c.px(x, y, GOLD[4]);
      c.px(x, y + 4, GOLD[0]);
      if (Math.floorMod(x, 6) < 3) {
        c.rect(x, y + 1, 1, 3, TURQUOISE[Math.floorMod(x / 6 + frame / 4, 4) == 0 ? 2 : 1]);
      }
    }
  }

  private static void beard(Canvas c) {
    for (int y = 60; y < 75; y++) {
      int half = y < 63 ? 5 : y > 72 ? 4 : 3;
      for (int dx = -half; dx < half; dx++) {
        boolean gold = Math.floorMod(y + Math.abs(dx), 4) < 2;
        c.px(MID + dx, y, gold ? GOLD[dx < 0 ? 3 : 2] : BLUE[dx < 0 ? 2 : 1]);
      }
    }
  }

  /** Snake that rises from the band and spreads its neck. */
  private static void cobra(Canvas c, double sway, int frame) {
    for (int row = 0; row < 15; row++) {
      double part = row / 14.0;
      double x = MID + sway * part * part;
      double half = row < 3 ? 1.6 : 1.6 + 4 * Math.sin(Math.min(1, (row - 2) / 9.0) * Math.PI);
      for (double dx = -half; dx <= half; dx += .5) {
        boolean belly = Math.abs(dx) < half * .45;
        c.px(x + dx, 18 - row, belly ? row % 2 == 0 ? TURQUOISE[2] : TURQUOISE[1] : GOLD[dx < 0 ? 4 : 2]);
      }
    }
    int hx = round(MID + sway);
    c.rect(hx - 3, 1, 6, 4, GOLD[3]);
    c.rect(hx - 2, 0, 4, 1, GOLD[4]);
    c.rect(hx - 3, 4, 6, 1, GOLD[1]);
    c.px(hx - 2, 2, rgb("c81c1c"));
    c.px(hx + 1, 2, rgb("c81c1c"));
    if (frame % 8 < 3) {
      c.rect(hx - 1, 5, 1, 2, rgb("e83838"));
    }
  }
}
