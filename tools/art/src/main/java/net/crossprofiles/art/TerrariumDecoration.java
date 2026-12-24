package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Glass jar around the head with water, stones, plants, fireflies, and small stars. */
final class TerrariumDecoration extends Decoration {

  private static final int[] GLASS = ramp("54708a 8cb0c8 c4e0ee ffffff");
  private static final int[] STONE = ramp("4c5a60 78888c a8b8b8 d4e0dc");
  private static final int[] GREEN = ramp("1c5c34 34904a 74c860 c4f08c");
  private static final int GREEN_EDGE = rgb("12331f");

  /** Letters: dark, base, light, heart. */
  private static final String FLOWER = """
      .llb.
      lllbb
      llhbd
      bbbbd
      .bdd.
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    Canvas ground = new Canvas(SIZE, SIZE);
    water(ground, frame);
    stones(ground);
    c.over(ground);
    plants(c, sway(frame, 1.5));
    // Nothing grows through the glass.
    for (int y = 0; y < SIZE; y++) {
      for (int x = 0; x < SIZE; x++) {
        if (Math.abs(x - MID + .5) > half(y) - 1) {
          c.clear(x, y);
        }
      }
    }
    c.over(jar(frame));
    fireflies(c, frame);
    int[][] stars = {{14, 20, 0}, {58, 12, 5}, {66, 27, 10}, {30, 9, 13}, {10, 33, 8}, {47, 67, 3}, {27, 68, 11}};
    for (int[] star : stars) {
      sparkle(c, star[0], star[1], Math.max(1, twinkle(frame, star[2])), rgb("ffffff"), rgb("bfe8ff"));
    }
    return c;
  }

  /** Half width of the jar at a height. */
  private static double half(int y) {
    if (y < 5 || y > 74) {
      return 0;
    }
    if (y < 24) {
      return 17 + 18.5 * Math.sqrt(Math.max(0, 1 - Math.pow((24 - y) / 19.0, 2)));
    }
    if (y < 56) {
      return 35.5;
    }
    return 25 + 10.5 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 56) / 18.0, 2)));
  }

  private static void water(Canvas c, int frame) {
    for (int y = 62; y < 74; y++) {
      double w = half(y) - 2;
      for (int x = (int) (MID - w); x < (int) (MID + w); x++) {
        int surface = 62 + round(.6 + sway(frame, .7, x * .45));
        if (y >= surface) {
          c.px(x, y, rgb(y == surface ? "d8f6f4" : y < 67 ? "5cb4b8" : "3c8c98"));
        }
      }
    }
  }

  private static void stones(Canvas c) {
    double[][] stones = {{13, 71, 3}, {20, 72, 3.4}, {28, 72, 2.6}, {35, 73, 3}, {42, 72, 2.6}, {49, 73, 3},
        {56, 72, 3.2}, {63, 70, 3}, {24, 74, 3}, {45, 75, 3}};
    for (double[] stone : stones) {
      double x = stone[0];
      double y = stone[1];
      double r = stone[2];
      for (int py = (int) (y - r); py <= (int) (y + r); py++) {
        for (int px = (int) (x - r); px <= (int) (x + r); px++) {
          if (py < 74 && Math.hypot(px - x, (py - y) * 1.3) <= r && Math.abs(px - MID) < half(py) - 1) {
            c.px(px, py, STONE[py > y + r * .4 ? 0 : py < y - r * .45 ? 3 : px < x ? 2 : 1]);
          }
        }
      }
    }
  }

  private static void plants(Canvas c, double sway) {
    int[][] blades = {{6, 64, -84, 13}, {10, 66, -70, 11}, {14, 67, -58, 9}, {18, 68, -76, 8}, {3, 60, -88, 12}};
    for (int[] blade : blades) {
      outlined(c, GREEN_EDGE, layer -> leaf(layer, blade[0], blade[1], blade[2] + sway, blade[3], 1.7, GREEN, LeafShape.SLIM));
    }
    // Climbing plant on the right.
    for (int i = 0; i < 30; i++) {
      c.px(68 + round(Math.sin(i / 6.0) * 1.6 + sway * i / 40), 66 - i, GREEN[i % 2]);
    }
    int[][] leaves = {{67, 58, 200}, {69, 52, -30}, {66, 47, 205}, {69, 41, -50}, {67, 37, 215}, {64, 64, 210}, {62, 66, 250}};
    for (int[] leaf : leaves) {
      outlined(c, GREEN_EDGE, layer -> leaf(layer, leaf[0] + sway * .3, leaf[1], leaf[2] + sway * 2, 8, 2.8, GREEN, LeafShape.BROAD));
    }
    int x = round(sway * .4);
    flower(c, 7 + x, 46, "8c3a78 c868b0 f4a8dc fff0a0");
    flower(c, 12 + x, 50, "8c3a78 d078b8 fcc0e8 fff0a0");
    flower(c, 5 + x, 53, "8c3a78 c868b0 f4a8dc fff0a0");
    flower(c, 13 + x, 57, "901c2c d8384c ff7c80 ffe07a");
    flower(c, 8 + x, 60, "901c2c d8384c ff7c80 ffe07a");
  }

  private static void flower(Canvas c, int x, int y, String tones) {
    outlined(c, rgb("3c1430"), layer -> layer.stamp(FLOWER, key("dblh", tones), x - 2, y - 2));
  }

  private static Canvas jar(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    for (int y = 5; y < 75; y++) {
      double w = half(y);
      double reach = Math.max(2, Math.abs(w - half(y < 40 ? y - 1 : y + 1)) + 1.5);
      for (int x = 0; x < SIZE; x++) {
        double off = Math.abs(x - MID + .5);
        if (off > w - reach && off <= w) {
          boolean left = x < MID;
          boolean outside = off > w - 1.1;
          c.px(x, y, GLASS[left && outside ? 2 : left || !outside ? 1 : 0]);
        }
      }
    }
    // Lid and foot.
    c.rect(31, 1, 14, 5, GLASS[1]);
    c.rect(32, 0, 12, 1, GLASS[2]);
    c.rect(31, 5, 14, 1, GLASS[0]);
    c.rect(33, 2, 3, 2, GLASS[3]);
    c.rect(20, 73, 36, 2, GLASS[1]);
    c.rect(20, 73, 36, 1, GLASS[2]);
    // Fixed reflections.
    for (int y = 17; y < 36; y++) {
      c.px(MID - half(y) + 3, y, GLASS[3]);
    }
    for (int y = 60; y < 66; y++) {
      c.px(MID + half(y) - 3, y, GLASS[2]);
    }
    // A light moves down over the glass.
    int shine = frame * 5 - 8;
    for (int y = Math.max(6, shine); y < Math.min(74, shine + 7); y++) {
      c.px(MID - half(y), y, GLASS[3]);
      c.px(MID + half(y) - 1, y, GLASS[3]);
    }
    c.outline(rgb("26364a"));
    return c;
  }

  private static void fireflies(Canvas c, int frame) {
    int[][] places = {{22, 56}, {55, 50}, {31, 60}, {48, 59}, {60, 32}, {17, 38}};
    for (int i = 0; i < places.length; i++) {
      int x = round(places[i][0] + sway(frame, 2.4, i * 1.7));
      int y = round(places[i][1] + sway(frame, 1.8, i * 2.3 + 1));
      int step = (frame + i * 5) % FRAMES;
      if (step < 11) {
        c.px(x, y, rgb("fffbb0"));
        if (step >= 3 && step <= 7) {
          cross(c, x, y, 1, rgb("d8c83c"));
        }
      }
    }
  }
}
