package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.function.Consumer;

/** Borders around the pages, with a sign for the title. Their middle is empty, so the landscape shows through. */
final class PageFrames {

  static final int WIDE = 386;
  static final int HIGH = 267;
  /** The border starts here, and what sticks out of it has this much room. */
  static final int ROOM = 8;
  static final int THICK = 10;
  /** The sign: left, top, width, height. */
  static final int[] SIGN = {98, 4, 190, 30};
  private static final int[] GOLD = ramp("5c3408 a86c14 e8a830 ffd868 fff4b4");

  private PageFrames() {
  }

  static void draw(Map<String, BufferedImage> all) {
    int[] spruce = ramp("1c0e08 4c2c18 6e4828 8e6238 bc9058");
    all.put("page_christmas", frame("christmas", spruce, GOLD, PageFrames::christmas));
    all.put("page_new_year", frame("new_year", ramp("0c0a1c 2c2448 463a6c 685894 9c8cc8"), GOLD, PageFrames::newYear));
    all.put("page_easter", frame("easter", ramp("3c2010 7c5030 a87848 d0a470 f4d4a4"), ramp("6c2040 b84c78 ec88ac ffc0d4 fff0f4"), PageFrames::easter));
    all.put("page_pets", frame("pets", ramp("2c140a 5c3418 8c5428 b87c44 e4b078"), ramp("0c3c40 1c7478 38acac 78dcd4 d0fcf4"), PageFrames::pets));
    all.put("page_garden", frame("garden", ramp("2c1a0c 5c3c20 8c6034 bc8c54 e8c48c"), ramp("143c18 2c6c2c 4c9c40 84c864 ccf49c"), PageFrames::garden));
    all.put("page_market", frame("market", ramp("2c140c 5c341c 84502c a87040 cc9860"), GOLD, c -> {
    }));
    all.put("page_museum", frame("museum", ramp("1c1a24 3c3a48 5c5a70 84829a b8b6c8"), GOLD, c -> {
    }));
    all.put("page_menu", frame("menu", ramp("1c1024 44284c 6c4470 9c6c98 d0a8c4"), GOLD, c -> {
    }));
  }

  private static BufferedImage frame(String name, int[] wood, int[] metal, Consumer<Canvas> things) {
    Canvas c = new Canvas(WIDE, HIGH);
    int right = WIDE - ROOM;
    int bottom = HIGH - ROOM;
    ArtRandom random = new ArtRandom(ArtRandom.seed("page " + name));
    for (int y = ROOM; y < bottom; y++) {
      for (int x = ROOM; x < right; x++) {
        int depth = Math.min(Math.min(x - ROOM, right - 1 - x), Math.min(y - ROOM, bottom - 1 - y));
        if (depth >= THICK) {
          continue;
        }
        boolean flat = Math.min(y - ROOM, bottom - 1 - y) <= Math.min(x - ROOM, right - 1 - x);
        int along = flat ? x : y;
        double grain = Noise.line(along / 13.0 + depth * 4.7) + Noise.line(along / 4.0 + depth * 9.1) * .5;
        int tone = depth == 0 || depth == THICK - 1 ? 0 : depth == 1 ? 4 : depth == THICK - 2 ? 1 : grain > 1.05 ? 1 : grain < .42 ? 3 : 2;
        boolean joint = Math.floorMod(along + (flat ? 0 : 31), 74) == 0 && depth > 0 && depth < THICK - 1;
        c.px(x, y, wood[joint ? 0 : tone]);
      }
    }
    for (int corner = 0; corner < 4; corner++) {
      int x = corner % 2 == 0 ? ROOM - 1 : right - 15;
      int y = corner < 2 ? ROOM - 1 : bottom - 15;
      plate(c, x, y, 16, 16, metal);
      Skies.dot(c, x + 7.5, y + 7.5, 2.2, metal[1]);
      Skies.dot(c, x + 7, y + 7, 1.4, metal[4]);
    }
    for (int i = 1; i < 5; i++) {
      c.px(ROOM + 4, ROOM + 20 + i * 42 + random.below(4), wood[0]);
      c.px(right - 5, ROOM + 20 + i * 42 + random.below(4), wood[0]);
    }
    things.accept(c);
    sign(c, wood, metal);
    if (name.equals("christmas")) {
      snow(c, SIGN[0] - 1, SIGN[0] + SIGN[2] + 1, SIGN[1], 4, 3.7);
    }
    return c.image();
  }

  private static void plate(Canvas c, int x, int y, int w, int h, int[] metal) {
    c.notched(x, y, w, h, 2, metal[0]);
    c.notched(x + 1, y + 1, w - 2, h - 2, 1, metal[2]);
    c.rect(x + 2, y + 1, w - 4, 1, metal[4]);
    c.rect(x + 1, y + 2, 1, h - 4, metal[3]);
    c.rect(x + 2, y + h - 2, w - 4, 1, metal[1]);
  }

  private static void sign(Canvas c, int[] wood, int[] metal) {
    int x = SIGN[0];
    int y = SIGN[1];
    int w = SIGN[2];
    int h = SIGN[3];
    c.notched(x - 1, y - 1, w + 2, h + 2, 3, wood[0]);
    c.notched(x, y, w, h, 2, metal[2]);
    c.notched(x + 1, y + 1, w - 2, h - 2, 2, metal[1]);
    for (int yy = 2; yy < h - 2; yy++) {
      for (int xx = 2; xx < w - 2; xx++) {
        double grain = Noise.line((x + xx) / 17.0 + yy / 9 * 5) + Noise.line((x + xx) / 5.0 + yy * 3.3) * .4;
        int color = wood[yy == 2 ? 2 : yy == h - 3 || yy % 9 == 1 ? 0 : 1];
        c.px(x + xx, y + yy, grain > .95 && yy > 2 ? Palette.mix(color, wood[0], .22) : color);
      }
    }
    c.rect(x + 2, y, w - 4, 1, metal[4]);
    for (int side : new int[] {x + 5, x + w - 7}) {
      for (int row : new int[] {y + 5, y + h - 7}) {
        c.rect(side, row, 2, 2, metal[3]);
        c.px(side, row, metal[4]);
      }
    }
  }

  private static void snow(Canvas c, int from, int to, int y, int thick, double wild) {
    int[] snow = ramp("a4bce0 dcecfc ffffff");
    for (int x = from; x < to; x++) {
      double edge = Math.min(1, Math.min(x - from, to - 1 - x) / 4.0);
      int deep = (int) Math.round((thick + (Noise.line(wild + x / 5.0) - .4) * 5) * (.4 + edge * .6));
      int up = (int) Math.round((2.4 + Noise.line(wild + 40 + x / 11.0) * 2.4) * edge);
      for (int row = -up; row < Math.max(1, deep); row++) {
        c.px(x, y + row, snow[row == -up ? 2 : row >= deep - 1 ? 0 : row > deep - 3 ? 1 : 2]);
      }
      if (Math.floorMod(x * 7, 23) == 0 && deep > 2) {
        for (int row = 0; row < 3 + Math.floorMod(x, 4); row++) {
          c.px(x, y + deep + row, rgb(row < 2 ? "c8e4fc" : "8cbcec"));
        }
      }
    }
  }

  private static void christmas(Canvas c) {
    int[] green = ramp("06201a 124034 1c6848 3c9464 7cc890");
    // Garland that hangs in bows below the upper edge.
    for (int[] bow : new int[][] {{14, 100}, {286, 372}}) {
      Canvas twig = c.blank();
      int parts = 2;
      for (int part = 0; part < parts; part++) {
        double from = bow[0] + (double) (bow[1] - bow[0]) * part / parts;
        double to = bow[0] + (double) (bow[1] - bow[0]) * (part + 1) / parts;
        for (int i = 0; i <= 60; i++) {
          double at = i / 60.0;
          double x = from + (to - from) * at;
          double y = 17 + Math.sin(at * Math.PI) * 9;
          for (int needle = 0; needle < 3; needle++) {
            double turn = (Noise.line(i * 1.7 + needle * 11 + part * 5) - .5) * 5;
            twig.px(x + turn, y + (Noise.line(i * 2.3 + needle * 7) - .5) * 6, green[1 + (i + needle) % 4]);
          }
          Skies.dot(twig, x, y, 1.7, green[2]);
        }
      }
      twig.outline(green[0]);
      c.over(twig);
      for (int part = 0; part <= parts; part++) {
        bow(c, bow[0] + (bow[1] - bow[0]) * part / parts, 17);
      }
    }
    snow(c, ROOM + 1, WIDE - ROOM - 1, ROOM + 1, 3, 1.3);
    snow(c, ROOM + 11, WIDE - ROOM - 11, HIGH - ROOM - THICK + 1, 2, 8.1);
  }

  private static void bow(Canvas c, int x, int y) {
    Decoration.outlined(c, rgb("4c0810"), layer -> {
      for (int side : new int[] {-1, 1}) {
        layer.rect(x + (side < 0 ? -5 : 1), y - 2, 4, 4, rgb("d42838"));
        layer.rect(x + (side < 0 ? -5 : 1), y - 2, 4, 1, rgb("ff7884"));
        layer.rect(x + side * 2, y + 2, 1, 4, rgb("b01c2c"));
      }
      layer.rect(x - 1, y - 1, 2, 3, rgb("ff5464"));
    });
  }

  private static void newYear(Canvas c) {
    // Bunting with small flags, and stars in the corners.
    String[] colors = {"f04858", "f8c040", "48a0f0", "b460f0", "48d088"};
    for (int[] line : new int[][] {{16, 98}, {288, 370}}) {
      for (int x = line[0]; x < line[1]; x++) {
        double at = (double) (x - line[0]) / (line[1] - line[0]);
        c.px(x, 18 + (int) Math.round(Math.sin(at * Math.PI) * 8), rgb("e8dcff"));
      }
      for (int i = 0; i < 8; i++) {
        double at = (i + .5) / 8;
        int x = (int) Math.round(line[0] + (line[1] - line[0]) * at);
        int y = 19 + (int) Math.round(Math.sin(at * Math.PI) * 8);
        int color = rgb(colors[i % 5]);
        Decoration.outlined(c, rgb("100c20"), layer -> {
          for (int row = 0; row < 6; row++) {
            layer.rect(x - 3 + row / 2, y + row, 7 - row / 2 * 2, 1, row == 0 ? Palette.mix(color, rgb("ffffff"), .5) : color);
          }
        });
      }
    }
    for (int[] at : new int[][] {{12, 252}, {374, 252}}) {
      Decoration.outlined(c, GOLD[0], layer -> Shape.fill(layer, Shape.star(at[0], at[1], 10, 4.4), GOLD, (x, y) -> 3.4 - (x - at[0] + y - at[1]) * .13));
    }
  }

  private static void easter(Canvas c) {
    int[] leaves = ramp("10301c 1c5c30 38883c 64b44c a0dc70 d4f4a4");
    for (int i = 0; i < 22; i++) {
      double x = i < 11 ? 16 + i * 8 : 288 + (i - 11) * 8;
      Blooms.leaf(c, x, 13 + Math.sin(i * 1.9) * 2, 40 + i * 53 % 100, 8, 4, leaves);
    }
    int[][] roses = {ramp("6c1c3c c44c78 f088ac ffc4d8 fff4f8"), ramp("6c4408 d09c24 fcd45c fff0a8 ffffff"), ramp("3c2468 7c5cc4 b49cf0 e0d4ff ffffff")};
    int[][] flowers = {{14, 12, 0}, {30, 14, 1}, {46, 12, 2}, {62, 15, 0}, {78, 12, 1}, {92, 15, 2}, {294, 14, 2}, {310, 12, 0}, {326, 15, 1}, {342, 12, 2}, {358, 14, 0}, {373, 12, 1}, {13, 252, 1}, {24, 256, 0}, {373, 252, 2}, {362, 256, 1}};
    for (int[] at : flowers) {
      Blooms.rose(c, at[0], at[1], 5.4, roses[at[2]]);
    }
  }

  /** Prints of paws on the border. */
  private static void pets(Canvas c) {
    int[] places = {30, 54, 78, 302, 326, 350};
    for (int i = 0; i < places.length; i++) {
      paw(c, places[i], 14 - i % 2 * 2, rgb("f4d49c"));
      paw(c, places[i] + 6, HIGH - 14 + i % 2 * 2, rgb("f4d49c"));
    }
  }

  private static void paw(Canvas c, int x, int y, int color) {
    c.rect(x - 1, y, 4, 3, color);
    c.rect(x - 2, y + 1, 6, 1, color);
    for (int[] toe : new int[][] {{-3, -1}, {-1, -3}, {2, -3}, {4, -1}}) {
      c.rect(x + toe[0], y + toe[1], 1, 2, color);
    }
  }

  /** Ivy that grows around the border. */
  private static void garden(Canvas c) {
    int[] leaves = ramp("0c2c14 1c5424 2f7a30 54a040 8cd05c c8f090");
    for (int i = 0; i < 52; i++) {
      double at = i * 7.4;
      boolean left = i % 2 == 0;
      double x = i < 20 ? (left ? 16 + at * .62 : WIDE - 16 - at * .62) : left ? 13 + Math.sin(i) * 3 : WIDE - 14 + Math.sin(i) * 3;
      double y = i < 20 ? 13 + Math.sin(i * 1.7) * 3 : 20 + (i - 20) * 7;
      Blooms.leaf(c, x, y, i * 67 % 360, 7.4, 4, leaves);
    }
    int[][] roses = {ramp("6c1c3c c44c78 f088ac ffc4d8 fff4f8"), ramp("6c4408 d09c24 fcd45c fff0a8 ffffff"), ramp("5c6c9c c4d0ec f4f8ff ffffff ffffff")};
    int[][] flowers = {{18, 14, 0}, {44, 13, 2}, {76, 15, 1}, {310, 14, 1}, {340, 13, 0}, {368, 15, 2}, {13, 74, 1}, {13, 140, 0}, {WIDE - 13, 90, 2}, {WIDE - 13, 160, 1}, {13, 206, 2}, {WIDE - 13, 220, 0}};
    for (int[] at : flowers) {
      Blooms.rose(c, at[0], at[1], 4.6, roses[at[2]]);
    }
  }
}
