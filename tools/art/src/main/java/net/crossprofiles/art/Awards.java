package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small badges in the box below the player head. They have three pixels for every pixel of the frame, so they show
 * a lot of details when they are big. BadgeCatalog.java in the addon lists the same ids and sizes.
 */
final class Awards {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;

  /** An area of the picture. */
  private interface Shape {
    boolean contains(double x, double y);

    default Shape and(Shape other) {
      return (x, y) -> this.contains(x, y) || other.contains(x, y);
    }

    default Shape without(Shape other) {
      return (x, y) -> this.contains(x, y) && !other.contains(x, y);
    }
  }

  /** Picks a tone from the ramp of a shape, where 0 is the darkest. */
  private interface Tone {
    double at(int x, int y);
  }

  private Awards() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    all.put("og", og());
    all.put("staff", tools());
    all.put("bughunter1", beetle("14161a", "565c66 8a919c b8bec8", "767c87", "767c87", "767c87", "767c87", "767c87", "767c87"));
    all.put("bughunter2", beetle("0a200e", "1f6c30 38a048 7cd880", "3cb048", "3cb048", "3cb048", "3cb048", "3cb048", "3cb048"));
    all.put("bughunter3", beetle("2a1602", "9a5c10 d8942c ffdc78", "f0a820", "f0a820", "f0a820", "f0a820", "f0a820", "f0a820"));
    all.put("bughunter4", beetle("171029", "6a5ca8 a89ce0 e8e2ff", "f04848", "f88830", "f4d030", "40cc60", "3c9cf4", "a858f0"));
    return all;
  }

  // --- shapes ---

  private static Shape ellipse(double cx, double cy, double rx, double ry) {
    return (x, y) -> Math.pow((x - cx) / rx, 2) + Math.pow((y - cy) / ry, 2) <= 1;
  }

  private static Shape line(double x0, double y0, double x1, double y1, double width) {
    double length = Math.pow(x1 - x0, 2) + Math.pow(y1 - y0, 2);
    return (x, y) -> {
      double t = Math.max(0, Math.min(1, ((x - x0) * (x1 - x0) + (y - y0) * (y1 - y0)) / length));
      return Math.hypot(x - x0 - (x1 - x0) * t, y - y0 - (y1 - y0) * t) <= width / 2;
    };
  }

  private static Shape roundBox(double left, double top, double right, double bottom, double radius) {
    return (x, y) -> {
      double dx = Math.max(0, Math.max(left + radius - x, x - right + radius));
      double dy = Math.max(0, Math.max(top + radius - y, y - bottom + radius));
      return x >= left && x <= right && y >= top && y <= bottom && Math.hypot(dx, dy) <= radius;
    };
  }

  /**
   * Fills a shape with many small pixels, like the leaves around the forest frame. Its upper left edge catches the
   * light, and the lower right edge lies in the shadow.
   */
  private static void fill(Canvas c, Shape shape, int[] tones, Tone tone) {
    ArtRandom random = new ArtRandom(7);
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double grain = grain(random);
        if (shape.contains(x, y)) {
          double light = tone.at(x, y) + grain;
          light += !shape.contains(x - 1, y - 1) ? 1 : 0;
          light -= !shape.contains(x + 1, y + 1) ? 1 : 0;
          c.px(x, y, tones[Math.max(0, Math.min(tones.length - 1, (int) Math.floor(light)))]);
        }
      }
    }
  }

  /** Small change of the light that is different for every pixel. */
  private static double grain(ArtRandom random) {
    double value = random.next();
    return value < .12 ? -1.1 : value > .9 ? 1.1 : (value - .5) * .9;
  }

  // --- OG ---

  /** Heavy golden letters full of small nuggets, with a polished edge, a band of light, and small stars. */
  private static Canvas og() {
    int[] gold = ramp("6e3808 98560e c47a1a e69e2a fabe40 ffd85e fff09c fffde4");
    int edge = rgb("341602");
    Canvas c = new Canvas(36, 21);
    Shape o = roundBox(1, 2, 16, 18, 6).without(roundBox(6.6, 7.4, 10.4, 12.6, 1.8));
    Shape g = roundBox(19, 2, 34, 18, 6).without(roundBox(24.6, 7.4, 28.4, 12.6, 1.8)).without((x, y) -> x > 27 && y > 7.4 && y < 9.6)
        .and((x, y) -> x >= 27 && x <= 34 && y >= 9.6 && y <= 13);
    Tone polished = (x, y) -> {
      double band = x + y * .8;
      boolean shine = band > 13.5 && band < 16.5 || band > 31 && band < 34 || band > 36 && band < 37.5;
      return 5.4 - (y - 2) / 4.2 + (shine ? 1.5 : 0);
    };
    for (Shape letter : new Shape[] {o, g}) {
      Decoration.outlined(c, edge, layer -> fill(layer, letter, gold, polished));
    }
    Decoration.sparkle(c, 33, 2, 3, rgb("ffffff"), rgb("fff2b0"));
    Decoration.sparkle(c, 3, 17, 2, rgb("ffffff"), rgb("fff2b0"));
    c.px(20, 5, rgb("ffffff"));
    return c;
  }

  // --- staff ---

  /** Crossed wrench and hammer. */
  private static Canvas tools() {
    int outline = rgb("10122e");
    Canvas c = new Canvas(SIZE, SIZE);
    Shape jaw = ellipse(5.6, 5.6, 4.6, 4.6).without(line(0, 0, 5.6, 5.6, 3.4));
    Shape wrench = line(7, 7, 18, 18, 3.8).and(jaw).and(ellipse(18.4, 18.4, 3.4, 3.4)).without(ellipse(18.6, 18.6, 1.1, 1.1));
    Decoration.outlined(c, outline, layer -> fill(layer, wrench, ramp("5c6494 8890c4 b4bce8 dce2ff ffffff"), (x, y) -> 2.4 + (x - y) * .35));

    Shape handle = line(3.6, 19.4, 15, 8, 3);
    Decoration.outlined(c, outline, layer -> {
      fill(layer, handle, ramp("5c3414 8c5424 bc7c3c e0a860 f8d090"), (x, y) -> 2.5 - (x + y - 23) * .5);
      // Leather around the grip.
      for (int y = 14; y < SIZE; y++) {
        for (int x = 0; x < 10; x++) {
          if (handle.contains(x, y) && Math.floorMod(x - y, 4) < 2) {
            layer.px(x, y, rgb(x + y < 23 ? "6a3c4c" : "44222e"));
          }
        }
      }
    });
    // The head lies across the handle: a broad face on the right and a thin peen on the left.
    Shape head = (x, y) -> {
      double along = (x - y) / Math.sqrt(2) - 7.4;
      double across = (x + y - 23) / Math.sqrt(2);
      double thick = across > 4.4 ? 3.1 : across > 3.4 ? 1.9 : across > -3 ? 2.6 : 2.6 + (across + 3) * .42;
      return across > -7 && across < 7 && Math.abs(along) <= thick;
    };
    Decoration.outlined(c, outline, layer -> fill(layer, head, ramp("2c348c 4450cc 5f70f8 8c9cff c4ccff"), (x, y) -> 2.4 + ((x - y) / Math.sqrt(2) - 7.4) * .55));
    return c;
  }

  // --- bug hunter ---

  /**
   * Beetle with a shining shell.
   *
   * @param body dark, middle, and light tone of the legs and the head
   * @param shell colors of the shell from left to right
   */
  private static Canvas beetle(String outline, String body, String... shell) {
    int edge = rgb(outline);
    int[] tones = ramp(body);
    Canvas c = new Canvas(SIZE, SIZE);
    int[][] legs = {{6, 10, 3, 8, 1, 9}, {5, 14, 2, 14, 0, 16}, {6, 18, 3, 20, 2, 23}, {10, 3, 8, 1, 6, 1}};
    for (int[] leg : legs) {
      Shape half = line(leg[0], leg[1], leg[2], leg[3], 1.6).and(line(leg[2], leg[3], leg[4], leg[5], 1.2));
      fill(c, (x, y) -> half.contains(x, y) || half.contains(SIZE - 1 - x, y), tones, (x, y) -> 1.5);
    }
    Decoration.outlined(c, edge, layer -> fill(layer, ellipse(MID, 4.6, 3.2, 2.6), tones, (x, y) -> 1.4));
    for (int eye : new int[] {9, 14}) {
      c.px(eye, 4, rgb("ffffff"));
      c.px(eye, 5, edge);
    }
    Decoration.outlined(c, edge, layer -> fill(layer, ellipse(MID, 8, 5.2, 2.7), tones, (x, y) -> 1.8 - (x - MID) * .12));
    Decoration.outlined(c, edge, layer -> shell(layer, edge, shell));
    return c;
  }

  private static void shell(Canvas c, int edge, String[] colors) {
    Shape shell = ellipse(MID, 15.2, 6.8, 7.4).without((x, y) -> y < 9.6);
    ArtRandom random = new ArtRandom(3);
    int[][] spots = {{8, 13}, {15, 13}, {7, 17}, {16, 17}, {9, 20}, {14, 20}};
    for (int y = 0; y < SIZE; y++) {
      for (int x = 0; x < SIZE; x++) {
        double grain = grain(random) * .11;
        if (!shell.contains(x, y)) {
          continue;
        }
        int color = rgb(colors[Math.max(0, Math.min(colors.length - 1, (int) ((x - 5) / 14.0 * colors.length)))]);
        // Round surface with light from the upper left.
        double light = .14 + grain - (x - MID) * .042 - (y - 14) * .042;
        light += !shell.contains(x - 1, y - 1) ? .16 : 0;
        light -= !shell.contains(x + 1, y + 1) ? .22 : 0;
        boolean spot = false;
        for (int[] at : spots) {
          spot |= Math.hypot(x - at[0], y - at[1]) < 1.2;
        }
        // The shell is split in the middle, and its wings open a little at the end.
        boolean gap = Math.abs(x - MID) < (y > 19 ? 1.6 : .6);
        c.px(x, y, spot ? mix(edge, color, .18) : gap ? x < MID ? edge : mix(color, 0xFFFFFF, .3) : shade(color, Math.rint(light * 9) / 9));
      }
    }
    // Reflection of the sky.
    c.rect(8, 11, 2, 1, 0xFFFFFF);
    c.rect(7, 12, 1, 2, 0xFFFFFF);
  }

  /** Makes a color brighter above zero and darker below it. */
  private static int shade(int color, double light) {
    return light > 0 ? mix(color, 0xFFFFFF, light) : mix(color, 0x000000, -light);
  }

  private static int mix(int from, int to, double part) {
    int mixed = 0;
    for (int shift = 0; shift <= 16; shift += 8) {
      int a = from >> shift & 0xFF;
      int b = to >> shift & 0xFF;
      mixed |= (int) Math.round(a + (b - a) * Math.max(0, Math.min(1, part))) << shift;
    }
    return mixed;
  }
}
