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

  /** Honeycomb whose cells overflow. The honey is thick and shines, and bees fly around it. */
  private static BufferedImage honey() {
    ArtRandom random = random("honey");
    Canvas c = canvas();
    comb(c, random);
    int[] tones = ramp("8c4404 b8640a dc8a16 f4a820 ffc23c ffd864 ffec9c fffbe0");
    // How far the honey reaches at every place, and where the middle of the drop is.
    double[] down = new double[WIDTH];
    double[] middle = new double[WIDTH];
    double[] wide = new double[WIDTH];
    for (int x = 0; x < WIDTH; x++) {
      down[x] = 20 + Math.sin((double) x / WIDTH * Math.TAU * 5) * 4 + Math.sin((double) x / WIDTH * Math.TAU * 13 + 1) * 3;
      wide[x] = 1;
    }
    double[] edge = down.clone();
    for (int x = 14; x < WIDTH - 12; x += random.between(16, 46)) {
      double half = 3 + random.next() * 5;
      double length = 8 + random.next() * random.next() * 50;
      for (int dx = (int) (-half * 4); dx <= half * 4; dx++) {
        int place = Math.floorMod(x + dx, WIDTH);
        double side = Math.abs(dx) / half;
        // The end is a round bead, and the neck above it is thinner and gets wider at the top.
        double end = side <= 1 ? edge[Math.floorMod(x, WIDTH)] + length + half * 1.3 * Math.sqrt(1 - side * side) : edge[place] + 9 * Math.pow(Math.max(0, 1 - (side - 1) / 3), 2.4);
        if (end > down[place]) {
          down[place] = end;
          middle[place] = side <= 1 ? dx / half : 0;
          wide[place] = side <= 1 ? 0 : 1;
        }
      }
      if (random.chance(.35)) {
        bead(c, EDGE + x, (int) (edge[x] + length + half * 1.3 + random.between(8, 20)), 1.6 + random.next() * 1.4, tones);
      }
    }
    for (int x = 0; x < WIDTH; x++) {
      int top = 9 + (int) (Noise.line(x / 11.0) * (x > WIDTH - 11 ? (WIDTH - x) / 11.0 : 1) * 6);
      int end = (int) Math.round(down[x]);
      int left = (int) Math.round(down[Math.floorMod(x - 1, WIDTH)]);
      int right = (int) Math.round(down[(x + 1) % WIDTH]);
      for (int y = top; y <= end; y++) {
        double light;
        boolean drop = wide[x] == 0 && y > edge[x];
        if (y == end || y > left || y > right) {
          light = 0;
        } else if (drop) {
          // Round like glass: dark at the sides, bright inside, and a white reflection on the left.
          double side = middle[x];
          light = 4.6 - side * side * 3.6 - side * .8 + (end - y < 6 ? (6 - end + y) * .22 : 0);
          light = side > -.62 && side < -.2 && y < end - 5 && (y - x) % 17 != 0 ? 7 : light;
        } else {
          double below = end - y;
          light = 4.2 + (y - top < 2 ? 2 : 0) - (below < 4 ? (4 - below) * .8 : 0) + (Noise.line(x / 17.0 + y / 7.0) - .5) * 1.8;
        }
        c.px(EDGE + x, y, Scenery.tone(tones, light + (Scenery.threshold(x, y) - .5) * .7));
      }
    }
    // Reflections and small bubbles in the honey.
    for (int i = 0; i < 26; i++) {
      int x = EDGE + i * 37 + random.below(20);
      int y = 15 + random.below(4);
      c.rect(x, y, random.between(3, 9), 1, tones[7]);
      c.rect(x + 1, y + 1, 3, 1, tones[6]);
      c.px(x + 14, y + 3, tones[7]);
      c.px(x + 15, y + 4, tones[2]);
    }
    Map<Character, Integer> bee = key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff");
    int[][] bees = {{40, 5}, {196, 40}, {310, 2}, {468, 52}, {612, 6}, {734, 44}, {866, 3}};
    for (int i = 0; i < bees.length; i++) {
      c.stamp(Sprites.BEE, bee, EDGE + bees[i][0], bees[i][1], i % 2 == 0);
    }
    return c.folded(EDGE);
  }

  /** Cells side by side. Most of them are full, some have a lid of wax, and some are empty. */
  private static void comb(Canvas c, ArtRandom random) {
    int[] wax = ramp("6c3406 94540e c07c1c e4a83c f8d078");
    int[] cells = new int[WIDTH / 12 * 4];
    for (int i = 0; i < cells.length; i++) {
      cells[i] = random.below(6);
    }
    for (int y = 0; y < 28; y++) {
      for (int x = 0; x < WIDTH; x++) {
        // Nearest middle of a cell. The cells of every second row are moved by a half.
        double best = 99;
        double second = 99;
        int kind = 0;
        double dx = 0;
        double dy = 0;
        for (int row = y / 10 - 1; row <= y / 10 + 1; row++) {
          for (int column = x / 12 - 1; column <= x / 12 + 1; column++) {
            double cx = column * 12 + (Math.floorMod(row, 2) == 0 ? 6 : 12);
            double cy = row * 10 + 4;
            double far = Math.hypot(x - cx, y - cy);
            if (far < best) {
              second = best;
              best = far;
              kind = cells[Math.floorMod(row, 4) * (WIDTH / 12) + Math.floorMod(column, WIDTH / 12)];
              dx = x - cx;
              dy = y - cy;
            } else if (far < second) {
              second = far;
            }
          }
        }
        double rim = second - best;
        int color;
        if (rim < 2.4) {
          color = wax[rim < 1 ? 3 : dy < 0 ? 4 : 1];
        } else if (kind == 0) {
          color = rgb(dy < -1 ? "2c1404" : "4a2408");
        } else if (kind == 1) {
          color = wax[dx + dy < -2 ? 4 : dx + dy > 4 ? 2 : 3];
        } else {
          color = rgb(dx + dy * 1.4 < -4 ? "ffe88c" : dy < 1 ? "f8b02c" : "d07c10");
        }
        c.px(EDGE + x, y, color);
      }
    }
  }

  /** Drop that falls. */
  private static void bead(Canvas c, int x, int y, double r, int[] tones) {
    Shape bead = Shape.ellipse(x, y, r, r * 1.35).and((xx, yy) -> Math.abs(xx - x) < .6 && yy < y && yy > y - r * 2.4);
    Decoration.outlined(c, tones[0], layer -> Shape.fill(layer, bead, tones, (xx, yy) -> 4.4 - (xx - x + yy - y) * .6));
    c.px(x - 1, y - 1, tones[7]);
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
    // These clouds hang from above, so the bank is drawn upside down.
    List<double[]> turned = new ArrayList<>();
    balls.forEach(ball -> turned.add(new double[] {ball[0], HEIGHT - 1 - ball[1], ball[2]}));
    Canvas bank = new Canvas(c.width, c.height);
    Scenery.bank(bank, turned, new int[] {cloud[0], cloud[1], cloud[2], cloud[4]}, 3.4);
    BufferedImage picture = bank.image();
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < c.width; x++) {
        if (bank.filled(x, HEIGHT - 1 - y)) {
          sky.px(x, y, picture.getRGB(x, HEIGHT - 1 - y) & 0xFFFFFF);
        }
      }
    }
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
