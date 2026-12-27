package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** The old book of one intro: its cover, the inside of the cover, and a page. The spine is on the left. */
final class BookArt {

  /** The same numbers live in CardIntro in the addon. */
  private static final int WIDE = 150;
  private static final int HIGH = 196;
  private static final int[] LEATHER = ramp("1c0a08 34120e 541e16 742c1e 944028 b45c38");
  private static final int[] GOLD = ramp("4c2c08 8c5810 c88c20 f0bc40 fce48c fffbe0");
  private static final int[] PAPER = ramp("a07c4c c8a470 e0c494 ecd8b0 f6e8cc fdf6e4");

  private BookArt() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas sheet = new Canvas(WIDE * 3, HIGH);
    sheet.over(cover(), 0, 0);
    sheet.over(inside(), WIDE, 0);
    sheet.over(page(), WIDE * 2, 0);
    all.put("intro_book", sheet.image());
  }

  /** Leather with some wear. */
  private static Canvas leather() {
    Canvas c = new Canvas(WIDE, HIGH);
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double edge = Math.min(Math.min(x, WIDE - 1 - x), Math.min(y, HIGH - 1 - y));
        double worn = (Noise.line(x / 9.0 + Noise.line(y / 13.0) * 4) + Noise.line(y / 7.0 + 40 + x / 31.0) - 1) * 1.5;
        double light = edge == 0 ? 0 : 2.4 + worn + (y < 3 || x < 2 ? 1.2 : 0) - (y > HIGH - 5 ? 1 : 0) - Math.max(0, 5 - edge) * .1 + (threshold(x, y) - .5) * .9;
        c.px(x, y, tone(LEATHER, light));
      }
    }
    c.clear(WIDE - 1, 0);
    c.clear(WIDE - 1, HIGH - 1);
    return c;
  }

  private static void frame(Canvas c, int left, int top, int right, int bottom) {
    for (int x = left; x <= right; x++) {
      c.px(x, top, GOLD[x % 7 == 0 ? 5 : 3]);
      c.px(x, top + 1, GOLD[1]);
      c.px(x, bottom - 1, GOLD[2]);
      c.px(x, bottom, GOLD[1]);
    }
    for (int y = top; y <= bottom; y++) {
      c.px(left, y, GOLD[y % 9 == 0 ? 5 : 3]);
      c.px(left + 1, y, GOLD[1]);
      c.px(right - 1, y, GOLD[2]);
      c.px(right, y, GOLD[1]);
    }
  }

  private static Canvas cover() {
    Canvas c = leather();
    // The spine with three ribs.
    for (int y = 1; y < HIGH - 1; y++) {
      for (int x = 1; x < 13; x++) {
        boolean rib = Math.floorMod(y - 24, 48) < 5;
        double light = 2.2 + Math.sin((x - 1) / 11.0 * Math.PI) * 1.6 + (rib ? Math.floorMod(y - 24, 48) == 0 ? 1.6 : Math.floorMod(y - 24, 48) == 4 ? -1.6 : .5 : 0);
        c.px(x, y, tone(LEATHER, light + (threshold(x, y) - .5) * .7));
      }
      c.px(13, y, LEATHER[0]);
      c.px(14, y, LEATHER[1]);
    }
    frame(c, 22, 10, WIDE - 10, HIGH - 11);
    frame(c, 27, 15, WIDE - 15, HIGH - 16);
    int middle = (22 + WIDE - 10) / 2;
    // Metal corners with a rivet.
    for (int side = 0; side < 4; side++) {
      boolean right = side % 2 == 1;
      boolean low = side > 1;
      if (!right) {
        continue;
      }
      for (int y = 0; y < 30; y++) {
        for (int x = 0; x < 30 - y; x++) {
          int px = WIDE - 1 - x;
          int py = low ? HIGH - 1 - y : y;
          boolean rim = x == 0 || y == 0 || x + y == 29;
          if (x + y > 0) {
            c.px(px, py, rim ? GOLD[0] : tone(GOLD, 3.3 - (x + y) * .07 + (low ? -.5 : .4) + (x + y == 28 ? -1.2 : x + y == 27 ? 1 : 0) + (threshold(px, py) - .5) * .8));
          }
        }
      }
      int rx = WIDE - 9;
      int ry = low ? HIGH - 9 : 8;
      Decoration.outlined(c, GOLD[0], layer -> Shape.smooth(layer, Shape.ellipse(rx, ry, 2.6, 2.6), GOLD, (x, y) -> 4 - (y - ry) * .8));
    }
    // A ring with a green stone, and rays around it.
    int cy = 82;
    for (int i = 0; i < 16; i++) {
      double turn = i * Math.PI / 8;
      double far = i % 2 == 0 ? 40 : 33;
      Shape ray = Shape.line(middle + Math.cos(turn) * 25, cy + Math.sin(turn) * 25, middle + Math.cos(turn) * far, cy + Math.sin(turn) * far, i % 2 == 0 ? 2.6 : 1.8);
      Shape.fill(c, ray, GOLD, (x, y) -> 3 - (y - cy) * .03);
    }
    Decoration.outlined(c, GOLD[0], layer -> Shape.smooth(layer, Shape.ellipse(middle, cy, 22, 22).without(Shape.ellipse(middle, cy, 16, 16)), GOLD, (x, y) -> 3.2 - (x - middle + y - cy) * .07));
    int[] stone = ramp("06301c 0c5c34 189454 40cc7c 98f4b8 f0fff4");
    Decoration.outlined(c, ramp("041c10")[0], layer -> Shape.smooth(layer, Shape.polygon(middle, cy - 13, middle + 11, cy - 5, middle + 11, cy + 5, middle, cy + 13, middle - 11, cy + 5, middle - 11, cy - 5), stone,
        (x, y) -> (Math.abs(x - middle) < 5 && Math.abs(y - cy) < 6 ? 3.6 : x < middle ? y < cy ? 4.4 : 2.4 : y < cy ? 2.8 : 1) - (y - cy) * .05));
    c.rect(middle - 6, cy - 6, 3, 2, stone[5]);
    c.rect(middle - 6, cy - 4, 1, 2, stone[5]);
    // The title is only a shimmer of golden letters.
    ArtRandom random = new ArtRandom(77);
    for (int row = 0; row < 3; row++) {
      int half = new int[] {38, 30, 18}[row];
      for (int x = middle - half; x < middle + half; x += 6) {
        for (int k = 0; k < 7; k++) {
          int px = x + random.below(4);
          int py = 140 + row * 11 + k;
          c.px(px, py, GOLD[k < 3 ? 4 : 3]);
          c.px(x, py, GOLD[k < 3 ? 4 : 2]);
        }
      }
    }
    // The strap that keeps the book closed.
    Decoration.outlined(c, LEATHER[0], layer -> {
      layer.rect(WIDE - 26, 92, 25, 14, LEATHER[4]);
      layer.rect(WIDE - 26, 92, 25, 2, LEATHER[5]);
      layer.rect(WIDE - 26, 104, 25, 2, LEATHER[2]);
    });
    Decoration.outlined(c, GOLD[0], layer -> {
      layer.notched(WIDE - 34, 89, 14, 20, 2, GOLD[3]);
      layer.rect(WIDE - 32, 90, 10, 2, GOLD[5]);
      layer.rect(WIDE - 32, 106, 10, 2, GOLD[1]);
      layer.rect(WIDE - 29, 96, 4, 4, GOLD[0]);
      layer.rect(WIDE - 28, 99, 2, 5, GOLD[0]);
    });
    return c;
  }

  /** The inside of the cover: leather around a dark paper with small stars. */
  private static Canvas inside() {
    Canvas c = leather();
    int[] blue = ramp("141034 201a4c 302868 483c8c");
    for (int y = 7; y < HIGH - 7; y++) {
      for (int x = 7; x < WIDE - 7; x++) {
        double far = Math.min(Math.min(x - 7, WIDE - 8 - x), Math.min(y - 7, HIGH - 8 - y));
        c.px(x, y, tone(blue, 1.6 + (Noise.line(x / 17.0 + y / 23.0) - .5) * 1.6 - Math.max(0, 6 - far) * .25 + (threshold(x, y) - .5) * .8));
      }
    }
    for (int row = 0; row < 8; row++) {
      for (int column = 0; column < 6; column++) {
        int x = 20 + column * 22 + row % 2 * 11 - 5;
        int y = 20 + row * 22;
        if (x < WIDE - 12) {
          c.rect(x - 1, y, 3, 1, GOLD[3]);
          c.rect(x, y - 1, 1, 3, GOLD[3]);
          c.px(x, y, GOLD[5]);
        }
      }
    }
    return c;
  }

  /** An old page with lines and a small picture. Both sides look the same. */
  private static Canvas page() {
    Canvas c = new Canvas(WIDE, HIGH);
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double edge = Math.min(Math.min(x, WIDE - 1 - x), Math.min(y, HIGH - 1 - y));
        double spot = Noise.line(x / 15.0 + Noise.line(y / 11.0) * 5) * Noise.line(y / 19.0 + 9) * 1.6;
        c.px(x, y, tone(PAPER, edge == 0 ? 1 : 4.3 - spot - Math.max(0, 9 - edge) * .19 + (threshold(x, y) - .5) * .7));
      }
    }
    int[] ink = ramp("5c4028 846040 b08c60");
    ArtRandom random = new ArtRandom(5);
    for (int row = 0; row < 15; row++) {
      int y = 20 + row * 11;
      if (row >= 5 && row < 10) {
        continue;
      }
      for (int x = 20; x < (row == 4 || row == 14 ? 90 : 128); ) {
        int word = 4 + random.below(12);
        for (int k = 0; k < word && x + k < 130; k++) {
          c.px(x + k, y + (k * 7 + row) % 3 - 1, ink[1]);
          c.px(x + k, y + 1, ink[k % 3 == 0 ? 0 : 1]);
        }
        x += word + 4;
      }
    }
    // A drawing of mountains with a sun.
    for (int x = 34; x < 116; x++) {
      int top = 116 - (int) (Math.max(0, 26 - Math.abs(x - 62)) + Math.max(0, 18 - Math.abs(x - 90)) * .9);
      for (int y = top; y < 122; y++) {
        c.px(x, y, y == top ? ink[0] : (x + y) % 4 == 0 ? ink[1] : tone(ink, 2.2));
      }
      c.px(x, 124, ink[0]);
    }
    Shape.fill(c, Shape.ellipse(100, 84, 6, 6), new int[] {ink[2], ink[1]}, (x, y) -> 1);
    return c;
  }
}
