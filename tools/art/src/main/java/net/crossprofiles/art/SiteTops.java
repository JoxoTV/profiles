package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What hangs down from the upper edge of the website, one for every frame. All of them repeat without a visible edge. */
final class SiteTops {

  private static final int WIDTH = 960;
  private static final int HEIGHT = 92;
  private static final int EDGE = 60;

  private SiteTops() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("top-default-gray", icicles());
    all.put("top-stone", ceiling());
    all.put("top-honey-oak", honey());
    all.put("top-cherry-blossom", branches());
    all.put("top-starry-sky", stars());
    all.put("top-mossy-forest", leaves());
    return all;
  }

  private static Canvas canvas() {
    return new Canvas(WIDTH + EDGE * 2, HEIGHT);
  }

  private static ArtRandom random(String name) {
    return new ArtRandom(ArtRandom.seed("top " + name));
  }

  /** Soft line that starts and ends at the same place. */
  private static int soft(int x, double middle, double high, int times, double shift) {
    double part = (double) x / WIDTH * Math.TAU;
    return (int) Math.round(middle + Math.sin(part * times + shift) * high + Math.sin(part * (times * 2 + 3) + shift * 2) * high * .6);
  }

  private static BufferedImage icicles() {
    ArtRandom random = random("icicles");
    Canvas c = canvas();
    int[] ice = ramp("5c94d0 84b8ea b0d8f8 dcf0ff ffffff");
    for (int x = 4; x < WIDTH; x += random.between(6, 15)) {
      int start = soft(x, 18, 4, 5, 1) - 2;
      int length = random.between(10, 44);
      double half = 2 + length / 14.0;
      for (int row = 0; row < length; row++) {
        double part = (double) row / length;
        int wide = (int) Math.round(half * Math.pow(1 - part, .8) + (row % 9 < 3 ? .5 : 0));
        for (int dx = -wide; dx <= wide; dx++) {
          c.px(EDGE + x + dx, start + row, Scenery.tone(ice, dx == -wide ? 3.6 : 2.2 - dx * 1.2 / (wide + 1) + part));
        }
      }
    }
    int[] snow = ramp("9cb6de c0d3ee dce8f8 f2f8ff ffffff");
    for (int x = 0; x < WIDTH; x++) {
      int down = soft(x, 18, 4, 5, 1) + (int) (Noise.line(x / 5.0) * (x < WIDTH - 5 ? 4 : 2));
      for (int y = 0; y <= down; y++) {
        double light = 4.4 - Math.max(0, y - down + 9) * .45 + (Noise.line(x / 9.0 + y * .3) - .5) * 1.4;
        c.px(EDGE + x, y, Scenery.tone(snow, light));
      }
    }
    return c.folded(EDGE);
  }

  /** Old wall with moss, vines, and stones that hang down. */
  private static BufferedImage ceiling() {
    ArtRandom random = random("ceiling");
    Canvas c = canvas();
    int[] rock = ramp("2c3135 454c53 616b72 808b92 a2acb0");
    for (int x = 10; x < WIDTH; x += random.between(18, 52)) {
      int length = random.between(12, 40);
      double half = 4 + length / 7.0;
      for (int row = 0; row < length; row++) {
        int wide = (int) Math.round(half * Math.pow(1 - (double) row / length, 1.3) + Noise.line(x + row / 3.0) * 1.4);
        for (int dx = -wide; dx <= wide; dx++) {
          c.px(EDGE + x + dx, 26 + row, Scenery.tone(rock, 1.6 + dx * 1.7 / (wide + 1) + (Noise.line(x + dx * .4 + row / 4.0) - .5) * 1.6));
        }
      }
    }
    for (int row = 0; row < 3; row++) {
      for (int i = 0; i < WIDTH / 30; i++) {
        int x = i * 30 + row % 2 * 15;
        for (int y = 0; y < 10; y++) {
          for (int dx = 0; dx < 30; dx++) {
            boolean gap = y == 9 || dx == 29 || (dx == 0 || dx == 28) && (y == 0 || y == 8);
            double light = 2 + (Noise.line(i * 3.3 + row * 9.1) - .5) * 1.7 + (y == 0 ? 1.1 : y == 8 ? -1 : 0) + (Noise.line((x + dx) * .5 + y * 7.3) - .5) * 1.3;
            c.px(EDGE + x + dx, row * 10 - 3 + y, gap ? rgb("23272a") : Scenery.tone(rock, light));
          }
        }
      }
    }
    int[] moss = ramp("284c22 3e6c2c 5e8e3a 8ab452 b8d678");
    for (int i = 0; i < 26; i++) {
      Plants.vine(c, random, EDGE + 8 + i * 37 + random.below(12), 26, random.between(14, 58), moss[0], moss, 4);
    }
    for (int i = 0; i < 34; i++) {
      Plants.foliage(c, random, moss, 1, Plants.blob(EDGE + random.below(WIDTH), 26 + random.below(4), random.between(7, 20), random.between(3, 7)));
    }
    return c.folded(EDGE);
  }

  private static BufferedImage honey() {
    ArtRandom random = random("honey");
    Canvas c = canvas();
    int[] honey = ramp("9c5006 cc7a0e f0a01e ffc440 ffe07c fffadc");
    double[] wide = new double[WIDTH];
    int[] down = new int[WIDTH];
    for (int x = 0; x < WIDTH; x++) {
      down[x] = soft(x, 19, 4, 7, .4);
    }
    for (int x = 12; x < WIDTH - 10; x += random.between(14, 44)) {
      int half = random.between(3, 8);
      int length = random.between(10, 52);
      int start = soft(x, 19, 4, 7, .4);
      // A drop grows softly out of the edge, and its end is round.
      for (int dx = -half * 3; dx <= half * 3; dx++) {
        int xx = Math.floorMod(x + dx, WIDTH);
        double side = Math.abs(dx) / (double) half;
        int end = side <= 1 ? start + length + (int) Math.round(half * Math.sqrt(1 - side * side)) : start + (int) Math.round(half * 1.4 * Math.pow(Math.max(0, 1 - (side - 1) / 2), 3));
        if (end > down[xx]) {
          down[xx] = end;
          wide[xx] = side <= 1 ? (double) dx / half : 0;
        }
      }
    }
    for (int x = 0; x < WIDTH; x++) {
      int left = down[Math.floorMod(x - 1, WIDTH)];
      int right = down[(x + 1) % WIDTH];
      for (int y = 0; y <= down[x]; y++) {
        boolean edge = y >= down[x] - 1 || y > left || y > right;
        boolean inner = y >= down[x] - 3 || y > down[Math.floorMod(x - 2, WIDTH)] || y > down[(x + 2) % WIDTH];
        double light = 2.9 - wide[x] * 1.2 + (y < 6 ? 1 : 0) + (Noise.line(x / 14.0 + y / 9.0) - .5) * .9;
        boolean shine = y > 20 && wide[x] < -.3 && wide[x] > -.75 && y % 22 < 13;
        c.px(EDGE + x, y, edge ? honey[0] : inner ? honey[1] : shine ? honey[5] : Scenery.tone(honey, light));
      }
    }
    for (int x = 0; x < WIDTH; x += 64) {
      c.rect(EDGE + x + 8, 5, 26, 2, honey[5]);
      c.rect(EDGE + x + 38, 5, 6, 2, honey[5]);
    }
    return c.folded(EDGE);
  }

  private static BufferedImage branches() {
    ArtRandom random = random("branches");
    Canvas c = canvas();
    int[] bark = ramp("341822 5c323e 8c5650");
    int[] pink = ramp("b03c6c d86894 f094b4 fcbccf ffeaf0");
    for (int i = 0; i < 6; i++) {
      int x = EDGE + i * 160;
      Plants.branch(c, x - 10, 5, x + 80, 24, x + 168, 5, 8, 6, bark);
      Plants.branch(c, x + 60, 14, x + 90, 24, x + 104, 44, 4, 1.4, bark);
      Plants.branch(c, x + 20, 10, x + 6, 22, x + 10, 34, 3, 1.2, bark);
    }
    for (int i = 0; i < 44; i++) {
      Plants.foliage(c, random, pink, 1, Plants.blob(EDGE + i * 22 + random.below(12), 5 + random.below(10), random.between(13, 25), random.between(8, 16)));
    }
    for (int i = 0; i < 6; i++) {
      Plants.foliage(c, random, pink, 1, Plants.blob(EDGE + i * 160 + 102, 42, 17, 10), Plants.blob(EDGE + i * 160 + 11, 33, 12, 7));
    }
    Map<Character, Integer> bloom = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    for (int i = 0; i < 40; i++) {
      c.stamp(i % 3 == 0 ? Sprites.SAKURA_SMALL : Sprites.SAKURA, bloom, EDGE + i * 24 + random.below(14), 2 + random.below(20));
    }
    Map<Character, Integer> lantern = key("krRyYdt", "2a0e1c a83048 e0584c f8a848 ffe08c 5a2830 f8c85c");
    for (int i = 0; i < 12; i++) {
      int x = EDGE + 44 + i * 80 + random.below(20);
      int y = random.between(26, 60);
      c.rect(x + 5, 10, 1, y - 10, rgb("2a0e1c"));
      c.stamp(Sprites.LANTERN, lantern, x, y);
    }
    return c.folded(EDGE);
  }

  /** Clouds of the night with stars and moons on strings. */
  private static BufferedImage stars() {
    ArtRandom random = random("stars");
    Canvas c = canvas();
    int[] gold = ramp("8c5410 e09820 ffcc40 ffec9c ffffff");
    for (int i = 0; i < 30; i++) {
      int x = EDGE + 14 + i * 32 + random.below(12);
      int y = random.between(34, 80);
      int size = random.between(5, 8);
      for (int yy = 12; yy < y - size; yy += 3) {
        c.rect(x, yy, 1, 2, rgb("8c9cec"));
      }
      if (i % 4 == 2) {
        Shape moon = Shape.ellipse(x, y, size, size).without(Shape.ellipse(x + size * .55, y - size * .2, size * .85, size * .85));
        Decoration.outlined(c, gold[0], layer -> Shape.fill(layer, moon, gold, (xx, yy) -> 2.6 - (xx - x + yy - y) * .12));
      } else {
        Shape star = (xx, yy) -> {
          double angle = Math.atan2(yy - y, xx - x) + Math.PI / 2;
          double corner = Math.abs(Math.floorMod((long) Math.floor(angle * 5000 / Math.TAU * 5), 5000L) / 5000.0 - .5) * 2;
          return Math.hypot(xx - x, yy - y) <= size * (.46 + .54 * Math.pow(corner, 1.5));
        };
        Decoration.outlined(c, gold[0], layer -> Shape.fill(layer, star, gold, (xx, yy) -> 2.8 - (xx - x + yy - y) * .16));
      }
    }
    int[] cloud = ramp("20265e 2e3678 404a94 5a64b4 8c98e0");
    List<double[]> balls = new ArrayList<>();
    for (int i = 0; i < 40; i++) {
      double x = EDGE + i * 24 + random.below(8);
      double y = random.between(2, 12);
      double r = random.between(14, 24);
      balls.add(new double[] {x, y, r});
      balls.add(new double[] {x < EDGE + WIDTH / 2.0 ? x + WIDTH : x - WIDTH, y, r});
    }
    Canvas sky = new Canvas(c.width, c.height);
    Scenery.puffs(sky, balls, HEIGHT, cloud);
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < EDGE; x++) {
        sky.clear(x, y);
        sky.clear(EDGE + WIDTH + x, y);
      }
    }
    c.over(sky);
    return c.folded(EDGE);
  }

  private static BufferedImage leaves() {
    ArtRandom random = random("leaves");
    Canvas c = canvas();
    int[] green = ramp("184818 286c22 46902c 70b83c a8dc60");
    for (int i = 0; i < 46; i++) {
      Plants.vine(c, random, EDGE + 8 + i * 20 + random.below(12), 14, random.between(18, 74), green[0], green, 4);
    }
    for (int i = 0; i < 62; i++) {
      Plants.foliage(c, random, green, 1, Plants.blob(EDGE + i * 15 + random.below(12), 5 + random.below(10), random.between(14, 24), random.between(8, 18)));
    }
    Map<Character, Integer> daisy = key("wyY", "ffffff d08a1c ffd85c");
    Map<Character, Integer> rose = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    for (int i = 0; i < 40; i++) {
      c.stamp(i % 3 == 0 ? Sprites.SAKURA : Sprites.DAISY, i % 3 == 0 ? rose : daisy, EDGE + i * 24 + random.below(16), 2 + random.below(20));
    }
    return c.folded(EDGE);
  }
}
