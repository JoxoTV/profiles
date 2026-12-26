package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** What hangs down from the upper edge of the website for the newest frames. All of them repeat without a visible edge. */
final class SeasonTops {

  private static final int WIDTH = 960;
  private static final int HEIGHT = 92;
  private static final int EDGE = 60;

  private SeasonTops() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("top-autumn", autumn());
    all.put("top-eclipse", storm());
    all.put("top-planets", planets());
    all.put("top-sunflower", sunflowers());
    all.put("top-wind", wind());
    return all;
  }

  private static Canvas canvas() {
    return new Canvas(WIDTH + EDGE * 2, HEIGHT);
  }

  private static ArtRandom random(String name) {
    return new ArtRandom(ArtRandom.seed("top " + name));
  }

  /** Branches of a tree in autumn, and big leaves that hang on thin stems. */
  private static BufferedImage autumn() {
    ArtRandom random = random("autumn");
    Canvas c = canvas();
    int[][] crowns = {ramp("6c1410 a42c18 d8502c f4804c ffb888"), ramp("803008 b85010 e87c20 fca84c ffd890"), ramp("845008 b87c10 e8ac28 fcd058 fff0a4")};
    int[][] tones = {Foliage.RED, Foliage.ORANGE, Foliage.GOLD};
    for (int i = 0; i < 32; i++) {
      int x = EDGE + 8 + i * 30 + random.below(12);
      int y = random.between(34, 74);
      double way = random.between(-3, 3);
      for (int row = 8; row < y; row++) {
        c.px(x + (int) Math.round(Math.sin(row / 11.0 + i) * way * row / y), row, rgb(row % 5 == 0 ? "8c5430" : "5c3018"));
      }
      Foliage.maple(c, x + (int) Math.round(Math.sin(y / 11.0 + i) * way), y + 4, 180 + random.between(-24, 24), random.between(11, 17), tones[i % 3]);
    }
    for (int i = 0; i < 62; i++) {
      // The colors change slowly along the edge.
      int color = Math.floorMod((int) Math.floor(i / 62.0 * 9 + random.next() * .9), 3);
      Plants.foliage(c, random, crowns[color], 1, Plants.blob(EDGE + i * 15 + random.below(12), 5 + random.below(10), random.between(14, 24), random.between(8, 17)));
    }
    Foliage.scatter(c, random, 60, EDGE, 0, WIDTH, 24);
    return c.folded(EDGE);
  }

  /** Three rows of black clouds with silver edges. */
  private static BufferedImage storm() {
    ArtRandom random = random("storm");
    Canvas c = canvas();
    row(c, random, 9, 6, .95, ramp("1a1a25 262635 36364a 4a4a62"), rgb("e4e4f8"));
    row(c, random, 9, 24, .9, ramp("14141d 1e1e2a 2c2c3c 3c3c50"), rgb("c4c4dc"));
    row(c, random, 8, 42, .85, ramp("0c0c12 13131b 1c1c27 28283a"), rgb("a4a4c0"));
    for (int i = 0; i < 16; i++) {
      Decoration.sparkle(c, EDGE + 30 + i * 60 + random.below(26), random.between(56, 84), 2 + i % 3 / 2, rgb("ffffff"), rgb("a8a8cc"));
    }
    return c.folded(EDGE);
  }

  /** Row of flat clouds that overlap. Their upper edges reach out of the picture. */
  private static void row(Canvas c, ArtRandom random, int count, int middle, double size, int[] tones, int edge) {
    for (int i = 0; i < count; i++) {
      double x = EDGE + (i + .5) * WIDTH / count + random.between(-7, 7);
      double y = middle + random.between(-4, 4);
      double big = size * (.85 + random.next() * .3);
      boolean turned = random.chance(.5);
      Canvas layer = c.blank();
      for (int way : new int[] {-WIDTH, 0, WIDTH}) {
        Props.cloud(layer, x + way, y, big, tones, edge, turned);
      }
      inside(layer);
      c.over(layer);
    }
  }

  /** Whatever lies over the edge would come back on the other side. */
  private static void inside(Canvas layer) {
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < EDGE; x++) {
        layer.clear(x, y);
        layer.clear(EDGE + WIDTH + x, y);
      }
    }
  }

  /** Planets, moons, and stars on thin threads below a silver rail. */
  private static BufferedImage planets() {
    ArtRandom random = random("planets");
    Canvas c = canvas();
    int[][] tones = {PlanetTheme.PLANET, PlanetTheme.LILAC, ramp("34486c 4c6c98 6c94c0 94bcdc c4e0f0 ecf8ff"), ramp("5c3c44 8c5c54 b88468 dcb088 f4d8b0 fff4dc")};
    int[] ring = ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff");
    for (int i = 0; i < 24; i++) {
      int x = EDGE + 20 + i * 40 + random.below(10);
      int y = i % 2 == 0 ? random.between(44, 66) : random.between(26, 46);
      for (int row = 10; row < y; row++) {
        c.px(x, row, rgb(row % 4 == 0 ? "f4f4ff" : "9094b4"));
      }
      if (i % 2 == 1) {
        Decoration.sparkle(c, x, y + 3, 4, rgb("ffffff"), rgb("ffe08a"));
        continue;
      }
      double r = 7 + random.next() * 6;
      int[] color = tones[i / 2 % 4];
      double tilt = random.between(-28, 28);
      boolean ringed = i / 2 % 3 == 0;
      Decoration.outlined(c, rgb("10121e"), layer -> {
        if (ringed) {
          Skies.ring(layer, x, y + r, r * 1.3, r * 1.9, .28, tilt, ring, false);
        }
        Skies.planet(layer, x, y + r, r, color, tilt, x * .37);
        if (ringed) {
          Skies.ring(layer, x, y + r, r * 1.3, r * 1.9, .28, tilt, ring, true);
        }
      });
    }
    int[] silver = PlanetTheme.SILVER;
    for (int x = 0; x < WIDTH; x++) {
      for (int y = 0; y < 12; y++) {
        c.px(EDGE + x, y, silver[y == 0 ? 4 : y < 3 ? 3 : y < 8 ? 2 : y < 11 ? 1 : 0]);
      }
      if (x % 40 == 20) {
        Shape.smooth(c, Shape.ellipse(EDGE + x, 5.5, 3, 3), ramp("4c5070 a4a8c4 f4f6ff"), (xx, yy) -> 1.4 - (yy - 5) * .5);
      }
      if (x % 40 == 0) {
        c.rect(EDGE + x, 1, 1, 10, silver[1]);
      }
    }
    return c.folded(EDGE);
  }

  /** Garland of sunflowers and leaves around a beam. */
  private static BufferedImage sunflowers() {
    ArtRandom random = random("sunflowers");
    Canvas c = canvas();
    int[] green = ramp("28541c 40782a 60a03c 8cc454 bce47c");
    for (int x = 0; x < WIDTH; x++) {
      for (int y = 0; y < 10; y++) {
        double grain = Noise.line(Math.floorMod(x, WIDTH) / 9.0 * (x > WIDTH - 9 ? 0 : 1) + y * 3.7);
        c.px(EDGE + x, y, SunflowerTheme.FENCE[y == 0 ? 4 : y == 9 ? 0 : grain > .6 ? 3 : grain > .3 ? 2 : 1]);
      }
    }
    for (int i = 0; i < 40; i++) {
      Plants.vine(c, random, EDGE + 8 + i * 24 + random.below(14), 12, random.between(14, 60), green[0], green, 4);
    }
    for (int i = 0; i < 12; i++) {
      Plants.foliage(c, random, green, 1, Plants.blob(EDGE + i * 80 + 20, 8, random.between(24, 34), random.between(8, 12)), Plants.blob(EDGE + i * 80 + 58, 5, 18, 7));
    }
    for (int i = 0; i < 24; i++) {
      boolean big = i % 2 == 0;
      int x = EDGE + 20 + i * 40 + random.below(8);
      double r = big ? 12 + random.next() * 3 : 7 + random.next() * 2;
      int y = big ? 17 + random.below(5) : 34 + random.below(12);
      if (!big) {
        for (int row = 8; row < y; row++) {
          c.rect(x, row, 2, 1, green[row % 3 == 0 ? 2 : 1]);
        }
      }
      Blooms.leaf(c, x - r * .6, y + 2, 150, r * 1.5, r * .7, Blooms.LEAF);
      Blooms.leaf(c, x + r * .6, y + 2, 30, r * 1.5, r * .7, Blooms.LEAF);
      Blooms.sunflower(c, x, y, r, i * 17);
    }
    return c.folded(EDGE);
  }

  /** White clouds, and flags on a line that flutter in the wind. */
  private static BufferedImage wind() {
    ArtRandom random = random("wind");
    Canvas c = canvas();
    String[] colors = {"e85c5c", "f0a830", "68b86c", "4c9ce0", "8c5cc8"};
    for (int x = 0; x < WIDTH; x++) {
      double part = Math.floorMod(x, 160) / 160.0;
      int y = 22 + (int) Math.round(Math.sin(part * Math.PI) * 20);
      c.rect(EDGE + x, y, 1, 2, rgb("f4fcff"));
      c.px(EDGE + x, y + 2, rgb("5c9cc0"));
    }
    for (int i = 0; i < 30; i++) {
      int left = i * 32 + 5;
      int base = rgb(colors[i % colors.length]);
      for (int dx = 0; dx < 22; dx++) {
        double part = Math.floorMod(left + dx, 160) / 160.0;
        int y = 24 + (int) Math.round(Math.sin(part * Math.PI) * 20);
        // The cloth ends in two tips and moves in waves.
        int high = 22 - Math.abs(11 - dx) + (int) Math.round(Math.sin(dx * .55 + i) * 1.6);
        for (int row = 0; row < high; row++) {
          double wave = Math.sin(dx * .6 + row * .16 + i);
          int color = wave > .55 ? Palette.mix(base, 0xffffff, .38) : wave < -.55 ? Palette.mix(base, rgb("28406c"), .28) : base;
          c.px(EDGE + left + dx, y + row, row == high - 1 ? Palette.mix(base, rgb("1c2c4c"), .45) : color);
        }
      }
    }
    for (int i = 0; i < 6; i++) {
      SiteSeasons.gust(c, EDGE + 36 + i * 160, 70 + i % 2 * 6, 56 + random.below(20), 6, 0, i % 2 == 0, 3.4);
    }
    row(c, random, 11, -2, .8, ramp("98c8e0 bce0f0 dcf0f9 f4fcff"), rgb("ffffff"));
    row(c, random, 10, 13, .7, ramp("88bedb acd6ea d0eaf6 ecf9fe"), rgb("ffffff"));
    return c.folded(EDGE);
  }

}
