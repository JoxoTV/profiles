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

  /** Black clouds whose lower edges shine, because the ring of the sun is below them. */
  private static BufferedImage storm() {
    ArtRandom random = random("storm");
    Canvas c = canvas();
    // The clouds are turned around later, so the light has to come from above here.
    Skies.Light light = new Skies.Light(EDGE + WIDTH / 2, -2400, 5200);
    c.over(bank(c, random, 15, 20, 30, 26, rgb("08080d"), ramp("0c0c12 14141c 1e1e29 2c2c3a 44445a 7c7c98"), null));
    c.over(bank(c, random, 21, 12, 22, 12, rgb("08080d"), ramp("14141d 1f1f2b 2d2d3c 424256 6c6c88 c8c8dc"), light));
    for (int i = 0; i < 16; i++) {
      Decoration.sparkle(c, EDGE + 30 + i * 60 + random.below(26), random.between(56, 84), 2 + i % 3 / 2, rgb("ffffff"), rgb("a8a8cc"));
    }
    return c.folded(EDGE);
  }

  /**
   * Clouds over the whole width that hang down from the upper edge. They are drawn like usual ones and then turned around, so their
   * lower edges are the bright ones.
   *
   * @param low height of their middle
   * @param size of the biggest balls
   */
  private static Canvas bank(Canvas c, ArtRandom random, int count, int low, int size, int wild, int outline, int[] tones, Skies.Light light) {
    double[][] balls = new double[count * 6][];
    for (int i = 0; i < count; i++) {
      double x = (double) i * WIDTH / count + random.between(-6, 6);
      double r = size * (.7 + random.next() * .35);
      double y = low + random.below(wild);
      // Two small ones at its sides make every ball look like a cloud of its own.
      double[][] group = {{x, y, r}, {x - r * .8, y - r * .3, r * .62}, {x + r * .75, y - r * .2, r * .56}};
      for (int j = 0; j < group.length; j++) {
        double[] ball = group[j];
        double top = HEIGHT - 1 - (ball[1] - size * .55);
        balls[i * 6 + j * 2] = new double[] {EDGE + ball[0], top, ball[2]};
        // The same ball on the other side, so the clouds go on without a break.
        balls[i * 6 + j * 2 + 1] = new double[] {EDGE + (ball[0] < WIDTH / 2.0 ? ball[0] + WIDTH : ball[0] - WIDTH), top, ball[2]};
      }
    }
    Canvas layer = c.blank();
    Skies.cloud(layer, outline, tones, light, light == null ? null : EclipseTheme.SILVER, balls);
    inside(layer);
    Canvas turned = c.blank();
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < layer.width; x++) {
        if (layer.filled(x, HEIGHT - 1 - y)) {
          turned.px(x, y, layer.color(x, HEIGHT - 1 - y));
        }
      }
    }
    return turned;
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
    c.over(bank(c, random, 17, 13, 22, 14, rgb("4c88ac"), ramp("6ca4c4 84b8d4 9ccce0 b8dcec d4eef8 ecf9ff"), null));
    c.over(bank(c, random, 25, 8, 17, 6, rgb("4c88ac"), WindTheme.CLOUD, null));
    return c.folded(EDGE);
  }

}
