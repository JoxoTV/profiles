package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/** One picture for every topic of the news and for every event: a landscape of the addon with one big thing in front of it. */
final class NewsArt {

  static final int WIDE = 234;
  static final int HIGH = 132;
  static final List<String> ALL = List.of("update", "frames", "pets", "garden", "market", "museum", "badges", "christmas", "new_year", "easter", "team");

  private static final int[] GOLD = ramp("4c2c08 8c5810 c88c20 f0bc40 fce48c fffbe0");
  private static final int[] WOOD = ramp("2c140c 5c341c 84502c a87040 cc9860 ecc48c");
  private static final int[] SNOW = ramp("8ca8d8 bcd0f0 e4eeff ffffff");

  private final Path textures;
  private final Map<String, BufferedImage> pieces = new HashMap<>();
  private final ArtRandom random = new ArtRandom(2612);
  private Canvas c;

  private NewsArt(Path textures) {
    this.textures = textures;
  }

  /** @param textures folder with all other pictures of the addon. The new ones go there, too */
  static void draw(Path textures) throws IOException {
    NewsArt art = new NewsArt(textures);
    for (String picture : ALL) {
      art.c = new Canvas(WIDE, HIGH);
      switch (picture) {
        case "frames" -> art.frames();
        case "pets" -> art.pets();
        case "garden" -> art.garden();
        case "market" -> art.market();
        case "museum" -> art.museum();
        case "badges" -> art.badges();
        case "christmas" -> art.christmas();
        case "new_year" -> art.newYear();
        case "easter" -> art.easter();
        case "team" -> art.team();
        default -> art.update();
      }
      PictureFiles.png(textures.resolve("news_" + picture + ".png"), art.c.image());
    }
  }

  // --- pieces of other pictures ---

  private BufferedImage picture(String name) {
    return this.pieces.computeIfAbsent(name, key -> {
      try {
        return ImageIO.read(this.textures.resolve(key + ".png").toFile());
      } catch (IOException exception) {
        throw new UncheckedIOException(key, exception);
      }
    });
  }

  /** Puts all layers of a page behind everything. */
  private void scene(String page, int left, int top, String... layers) {
    for (String layer : layers) {
      this.piece("page_" + page + "_" + layer, left, top, WIDE, HIGH, 0, 0, 1);
    }
  }

  private void piece(String name, int left, int top, int wide, int high, int x, int y, int size) {
    BufferedImage image = this.picture(name);
    for (int py = 0; py < high; py++) {
      for (int px = 0; px < wide; px++) {
        if (left + px < image.getWidth() && top + py < image.getHeight() && left + px >= 0 && top + py >= 0) {
          int color = image.getRGB(left + px, top + py);
          if (color >>> 24 > 127) {
            this.c.rect(x + px * size, y + py * size, size, size, color);
          }
        }
      }
    }
  }

  private void whole(String name, int x, int y, int size) {
    BufferedImage image = this.picture(name);
    this.piece(name, 0, 0, image.getWidth(), image.getHeight(), x, y, size);
  }

  /** An adult animal. The pose is one of those in its sheet. */
  private void pet(String kind, int pose, int middle, int ground) {
    this.shadow(middle, ground, 15);
    this.piece("pet_" + kind, pose * PetRig.SIZE, 3 * PetRig.SIZE, PetRig.SIZE, PetRig.SIZE, middle - PetRig.SIZE / 2, ground - PetRig.SIZE + 3, 1);
  }

  private boolean inside(int x, int y) {
    return x >= 0 && y >= 0 && x < WIDE && y < HIGH;
  }

  private void shadow(int x, int y, int half) {
    for (int dy = -3; dy <= 3; dy++) {
      for (int dx = -half; dx <= half; dx++) {
        double far = Math.hypot((double) dx / half, dy / 3.4);
        if (far < 1 && this.inside(x + dx, y + dy)) {
          this.c.px(x + dx, y + dy, Palette.mix(this.c.color(x + dx, y + dy), rgb("08080c"), far < .7 ? .42 : .22));
        }
      }
    }
  }

  /** Soft round light. */
  private void light(int x, int y, int r, int color, double power) {
    for (int dy = -r; dy <= r; dy++) {
      for (int dx = -r; dx <= r; dx++) {
        double far = Math.hypot(dx, dy) / r;
        if (far < 1 && this.inside(x + dx, y + dy)) {
          double step = Math.floor((1 - far) * 5 + threshold(x + dx, y + dy)) / 5;
          this.c.px(x + dx, y + dy, Palette.mix(this.c.color(x + dx, y + dy), color, Math.min(1, step * power)));
        }
      }
    }
  }

  // --- the events ---

  /** Snowy tree with lights and presents. */
  private void christmas() {
    this.scene("christmas", 128, 0, "far", "middle");
    int x = 88;
    int ground = 124;
    this.light(x, 66, 78, rgb("ffc060"), .5);
    this.shadow(x, ground + 1, 40);
    Scenery.fir(this.c, this.random, x, ground, 108, ramp("0a2c20 124430 1c6040 2c8450 4cac68"), ramp("a8c4ec dce8fc ffffff"));
    String[] balls = {"e03840", "f8b830", "4090f0", "e060b0", "f4f4ff"};
    int number = 0;
    for (int row = 0; row < 7; row++) {
      double wide = 5 + row * 3.6;
      int y = 32 + row * 13;
      // A golden garland hangs between the balls.
      for (int dx = (int) -wide; dx <= wide; dx++) {
        int gy = y + 5 + (int) Math.round(Math.cos(dx / wide * 1.4) * 3) - dx / 9;
        if (this.inside(x + dx, gy)) {
          this.c.px(x + dx, gy, GOLD[Math.floorMod(dx, 3) == 0 ? 5 : 3]);
        }
      }
      for (int i = 0; i <= row / 2 + 1; i++) {
        int bx = (int) Math.round(x - wide * .8 + wide * 1.6 * (i + .5 * (row % 2)) / (row / 2 + 1.5));
        int[] tones = {Palette.mix(rgb(balls[number % 5]), rgb("200818"), .55), rgb(balls[number % 5]), Palette.mix(rgb(balls[number % 5]), rgb("ffffff"), .6), rgb("ffffff")};
        this.ball(bx, y + 9, row > 3 ? 3 : 2, tones);
        number++;
      }
    }
    Decoration.outlined(this.c, GOLD[1], layer -> Shape.smooth(layer, Shape.star(x, 17, 11, 5), GOLD, (px, py) -> 4.4 - (py - 17) * .1));
    this.light(x, 17, 24, rgb("ffe890"), .45);
    this.present(38, 124, 28, 20, "3c78dc", "f8d050");
    this.present(118, 124, 24, 26, "d83440", "f8f0e0");
    this.present(60, 127, 18, 13, "f0a828", "d83440");
    this.present(140, 126, 26, 16, "38a454", "ffffff");
    for (int i = 0; i < 100; i++) {
      int size = i % 9 == 0 ? 2 : 1;
      this.c.rect(this.random.below(WIDE), this.random.below(HIGH), size, size, SNOW[2 + i % 2]);
    }
  }

  private void ball(int x, int y, int r, int[] tones) {
    Decoration.outlined(this.c, tones[0], layer -> {
      for (int dy = -r; dy <= r; dy++) {
        for (int dx = -r; dx <= r; dx++) {
          if (dx * dx + dy * dy <= r * r + 1) {
            layer.px(x + dx, y + dy, tones[dx + dy < -r / 2 ? 2 : 1]);
          }
        }
      }
      layer.px(x - r / 2, y - r / 2, tones[3]);
    });
  }

  private void present(int x, int ground, int wide, int high, String paper, String band) {
    int base = rgb(paper);
    int[] tones = {Palette.mix(base, rgb("100818"), .5), Palette.mix(base, rgb("100818"), .22), base, Palette.mix(base, rgb("ffffff"), .35)};
    int ribbon = rgb(band);
    int dark = Palette.mix(ribbon, rgb("301020"), .35);
    int bright = Palette.mix(ribbon, rgb("ffffff"), .6);
    this.shadow(x + wide / 2, ground, wide / 2 + 3);
    Decoration.outlined(this.c, Palette.mix(base, rgb("100818"), .75), layer -> {
      for (int py = 0; py < high; py++) {
        for (int px = 0; px < wide; px++) {
          boolean lid = py < 5;
          int in = lid ? 0 : 1;
          if (px >= in && px < wide - in) {
            layer.px(x + px, ground - high + py, tones[lid ? py == 0 ? 3 : 2 : py == 5 ? 0 : px > wide * 3 / 4 ? 1 : (px / 3 + py / 3) % 4 == 0 ? 3 : 2]);
          }
        }
      }
      layer.rect(x + wide / 2 - 2, ground - high, 4, high, ribbon);
      layer.rect(x + wide / 2 - 2, ground - high, 1, high, bright);
      layer.rect(x + wide / 2 + 1, ground - high + 5, 1, high - 5, dark);
      for (int side : new int[] {-1, 1}) {
        for (int dx = 0; dx < 7; dx++) {
          int up = dx < 2 ? dx + 2 : dx < 5 ? 5 : 3;
          layer.rect(x + wide / 2 + (side < 0 ? -dx - 1 : dx), ground - high - up, 1, up - (dx > 5 ? 1 : 0), dx == 3 || dx == 2 ? dark : ribbon);
          layer.px(x + wide / 2 + (side < 0 ? -dx - 1 : dx), ground - high - up, bright);
        }
      }
      layer.rect(x + wide / 2 - 2, ground - high - 3, 4, 4, bright);
    });
  }

  /** A rocket between bursts of light over the village with the clock. */
  private void newYear() {
    this.scene("new_year", 66, 34, "far", "middle");
    Burst.grand(this.c, 46, 34, 27, Burst.Kind.FLOWER, Burst.RED, Burst.GOLD, 0);
    Burst.grand(this.c, 200, 30, 25, Burst.Kind.RING, Burst.BLUE, Burst.VIOLET, 0);
    Burst.grand(this.c, 206, 86, 16, Burst.Kind.FLOWER, Burst.GREEN, Burst.GOLD, 0);
    Burst.grand(this.c, 24, 88, 14, Burst.Kind.RING, Burst.PINK, Burst.GOLD, 0);
    // The rocket flies up to the right, so it is drawn along its own axis.
    double turn = .5;
    double cos = Math.cos(turn);
    double sin = Math.sin(turn);
    double cx = 104;
    double cy = 52;
    int[] flame = ramp("a82410 e85418 f89428 fcd048 fff8c8");
    for (int i = 0; i < 620; i++) {
      double way = 30 + Math.pow(this.random.next(), 1.3) * 66;
      double wide = (this.random.next() - .5) * (8 + (way - 30) * .26);
      int size = way < 48 ? 3 : way < 66 ? 2 : 1;
      this.c.rect((int) (cx - sin * way + cos * wide), (int) (cy + cos * way + sin * wide), size, size, flame[Math.max(0, Math.min(4, (int) (5.2 - (way - 30) / 14)))]);
    }
    Decoration.outlined(this.c, rgb("2c0814"), layer -> {
      // The stick, the fins, the body with stripes, and the tip.
      this.turned(layer, cx, cy, cos, sin, -1.5, 20, 1.5, 52, (u, v) -> WOOD[u < 0 ? 4 : 2]);
      this.turned(layer, cx, cy, cos, sin, -19, 8, 19, 32, (u, v) -> Math.abs(u) > 9 && Math.abs(u) < 10 + (v - 8) * .42 ? rgb(u < 0 ? "f8c848" : "c88820") : 0);
      this.turned(layer, cx, cy, cos, sin, -10, -22, 10, 28, (u, v) -> {
        boolean red = Math.floorMod((int) Math.floor((v + u * .7 + 40) / 9), 2) == 0;
        double shine = 1.6 - Math.abs(u + 4) * .2 - (u > 5 ? .5 : 0);
        return tone(red ? ramp("7c1024 b81c34 e83848 ff7c7c") : ramp("a08890 d8c4c8 fff4f0 ffffff"), 1.4 + shine);
      });
      this.turned(layer, cx, cy, cos, sin, -10, -24, 10, -20, (u, v) -> GOLD[u < -3 ? 5 : u < 4 ? 3 : 2]);
      this.turned(layer, cx, cy, cos, sin, -13, -44, 13, -24, (u, v) -> Math.abs(u) <= (v + 44) * .64 ? tone(ramp("1c2c84 2c4cc8 4c84f4 a0ccff"), 2.6 - u * .16) : 0);
      this.turned(layer, cx, cy, cos, sin, -10, 26, 10, 30, (u, v) -> GOLD[u < -3 ? 4 : u < 4 ? 2 : 1]);
    });
    Decoration.sparkle(this.c, 128, 22, 3, rgb("ffffff"), rgb("ffe070"));
    Decoration.sparkle(this.c, 74, 14, 2, rgb("ffffff"), rgb("98d8ff"));
    Decoration.sparkle(this.c, 166, 70, 2, rgb("ffffff"), rgb("ffb0dc"));
  }

  private interface Paint {
    /** Color at a point on the thing itself, or 0. */
    int at(double u, double v);
  }

  private void turned(Canvas layer, double cx, double cy, double cos, double sin, double left, double top, double right, double bottom, Paint paint) {
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double u = (x - cx) * cos + (y - cy) * sin;
        double v = -(x - cx) * sin + (y - cy) * cos;
        if (u >= left && u <= right && v >= top && v <= bottom) {
          int color = paint.at(u, v);
          if (color != 0) {
            layer.px(x, y, color);
          }
        }
      }
    }
  }

  /** A big rabbit between painted eggs. */
  private void easter() {
    this.scene("easter", 106, 88, "far", "middle");
    int[] fur = ramp("6c4428 a87448 d8a470 f0cc9c fce8cc fffaf0");
    int[] belly = ramp("c8a884 ecd8bc fff4e4 ffffff");
    int[] pink = ramp("c05878 f090a8 ffc4d0");
    int x = 82;
    this.shadow(x, 124, 34);
    int edge = rgb("4c2c1c");
    Decoration.outlined(this.c, edge, layer -> {
      Shape.smooth(layer, Shape.ellipse(x + 24, 108, 8, 8), belly, (px, py) -> 2.4 - (py - 108) * .12);
      Shape.smooth(layer, Shape.curves(x + 4, 50, x + 6, 30, x + 14, 6, x + 21, 5, x + 27, 10, x + 22, 36, x + 15, 54), fur, (px, py) -> 2.8 - (px - x - 14) * .1);
      Shape.smooth(layer, Shape.curves(x - 15, 54, x - 26, 36, x - 31, 10, x - 22, 4, x - 14, 6, x - 7, 30, x - 4, 50), fur, (px, py) -> 3.6 - (px - x + 14) * .1);
      Shape.smooth(layer, Shape.curves(x - 13, 48, x - 20, 34, x - 25, 14, x - 21, 11, x - 15, 14, x - 10, 32, x - 8, 48), pink, (px, py) -> 1.5);
      Shape.smooth(layer, Shape.curves(x + 8, 48, x + 10, 32, x + 16, 14, x + 20, 12, x + 23, 18, x + 18, 36, x + 13, 48), pink, (px, py) -> 1.2);
    });
    Decoration.outlined(this.c, edge, layer -> Shape.smooth(layer, Shape.ellipse(x, 102, 26, 23), fur, (px, py) -> 3.2 - (px - x) * .05 - (py - 102) * .05));
    Shape.smooth(this.c, Shape.ellipse(x - 2, 106, 15, 17), belly, (px, py) -> 2.2 - (py - 106) * .06);
    Decoration.outlined(this.c, edge, layer -> Shape.smooth(layer, Shape.ellipse(x, 65, 24, 20), fur, (px, py) -> 3.4 - (px - x) * .05 - (py - 65) * .07));
    Shape.smooth(this.c, Shape.ellipse(x - 6, 74, 8, 6).and(Shape.ellipse(x + 6, 74, 8, 6)), belly, (px, py) -> 2.6 - (py - 74) * .1);
    for (int side : new int[] {-1, 1}) {
      int ex = x + side * 11;
      this.c.rect(ex - 3, 58, 6, 9, rgb("28141c"));
      this.c.rect(ex - 2, 57, 4, 11, rgb("28141c"));
      this.c.rect(ex - 2, 59, 3, 3, rgb("ffffff"));
      this.c.px(ex + 1, 65, rgb("a87890"));
      this.c.rect(ex + side * 5 - 2, 70, 5, 2, pink[2]);
      for (int hair = 0; hair < 3; hair++) {
        for (int k = 0; k < 9; k++) {
          this.c.px(x + side * (15 + k), 73 + hair * 3 + (hair - 1) * k / 4, fur[0]);
        }
      }
    }
    this.c.rect(x - 2, 69, 5, 2, pink[0]);
    this.c.rect(x - 1, 71, 3, 1, pink[0]);
    this.c.rect(x, 72, 1, 3, edge);
    this.c.rect(x - 3, 75, 3, 1, edge);
    this.c.rect(x + 1, 75, 3, 1, edge);
    this.c.rect(x - 1, 76, 3, 4, rgb("ffffff"));
    for (int side : new int[] {-1, 1}) {
      Decoration.outlined(this.c, edge, layer -> Shape.smooth(layer, Shape.ellipse(x + side * 15, 122, 13, 6), fur, (px, py) -> 3.8 - (py - 122) * .2));
      this.c.rect(x + side * 15 - 5, 122, 3, 3, pink[1]);
      this.c.rect(x + side * 15, 121, 3, 3, pink[1]);
    }
    // It holds one egg in its paws.
    this.egg(x - 2, 100, 11, 14, "f06898 ff9cc0 ffd0e0", "fff4a0", 0);
    for (int side : new int[] {-1, 1}) {
      Decoration.outlined(this.c, edge, layer -> Shape.smooth(layer, Shape.ellipse(x - 2 + side * 13, 102, 6, 5), fur, (px, py) -> 3.6 - (py - 102) * .2));
    }
    this.egg(26, 113, 12, 15, "3c8ce4 74b8fc b8e0ff", "ffffff", 1);
    this.egg(136, 114, 12, 15, "f0a020 fcc848 ffe8a0", "e85468", 2);
    this.egg(164, 118, 9, 11, "58b848 90dc74 ccf8b4", "ffffff", 0);
    this.egg(48, 121, 7, 9, "9c60dc c494f8 e8ccff", "ffe070", 2);
  }

  private void egg(int x, int y, int half, int high, String colors, String other, int pattern) {
    int[] tones = ramp(colors);
    int second = rgb(other);
    int dark = Palette.mix(tones[0], rgb("180818"), .6);
    this.shadow(x, y + high, half + 2);
    Decoration.outlined(this.c, dark, layer -> {
      for (int dy = -high; dy <= high; dy++) {
        double narrow = dy < 0 ? 1 - Math.pow(-dy / (double) high, 2) * .12 : 1;
        for (int dx = -half; dx <= half; dx++) {
          if (Math.pow(dx / (half * narrow), 2) + Math.pow(dy / (double) high, 2) <= 1) {
            double light = 1.6 - dx * .8 / half - dy * .7 / high;
            boolean drawn = switch (pattern) {
              case 0 -> Math.abs(dy) < 3 || Math.abs(Math.floorMod(dx + 60, 6) - 3) + Math.abs(Math.abs(dy) - high / 2.0) < 2;
              case 1 -> Math.floorMod(dy + 60 + Math.abs(Math.floorMod(dx + 60, 6) - 3), 8) < 3;
              default -> Math.pow(Math.floorMod(dx + 63, 8) - 3.5, 2) + Math.pow(Math.floorMod(dy + 64, 8) - 3.5, 2) < 6;
            };
            layer.px(x + dx, y + dy, drawn ? light < .9 ? Palette.mix(second, dark, .3) : second : tone(tones, light));
          }
        }
      }
      layer.rect(x - half / 2, y - high / 2 - 1, 2, 3, rgb("ffffff"));
    });
  }

  // --- parts of the addon ---

  private void pets() {
    this.scene("pets", 0, 100, "far", "middle");
    this.light(116, 80, 100, rgb("ffd890"), .32);
    this.pet("turtle", 0, 30, 104);
    this.pet("octopus", 0, 204, 104);
    this.pet("cat", 0, 74, 114);
    this.pet("fox", 0, 164, 114);
    this.pet("dragon", 0, 119, 124);
    this.piece("pet_bee", 0, 3 * PetRig.SIZE, PetRig.SIZE, PetRig.SIZE, 176, 20, 1);
    this.piece("pet_ghost", 0, 3 * PetRig.SIZE, PetRig.SIZE, PetRig.SIZE, 128, 14, 1);
    int[] heart = ramp("8c1434 e03c64 ff88a4 ffffff");
    for (int[] at : new int[][] {{94, 60}, {60, 50}, {146, 68}}) {
      Decoration.outlined(this.c, heart[0], layer -> {
        layer.rect(at[0] - 3, at[1] - 2, 3, 3, heart[1]);
        layer.rect(at[0] + 1, at[1] - 2, 3, 3, heart[1]);
        layer.rect(at[0] - 3, at[1], 7, 2, heart[1]);
        layer.rect(at[0] - 2, at[1] + 2, 5, 1, heart[1]);
        layer.rect(at[0] - 1, at[1] + 3, 3, 1, heart[1]);
        layer.px(at[0], at[1] + 4, heart[1]);
        layer.rect(at[0] - 2, at[1] - 1, 1, 1, heart[3]);
      });
    }
  }

  /** The same places as in the garden of the addon, only with everything in bloom. */
  private void garden() {
    int left = 88;
    int top = 50;
    this.scene("garden_spring", left, top, "far", "middle");
    int[][] trees = {{140, 1}, {226, 4}};
    for (int[] tree : trees) {
      this.piece("garden_trees", 4 * GardenTrees.WIDE, tree[1] * GardenTrees.HIGH, GardenTrees.WIDE, GardenTrees.HIGH, tree[0] - left - GardenTrees.WIDE / 2, 128 - top - 82, 1);
    }
    int[] beds = {99, 154, 212, 267, 322};
    int[] kinds = {2, 8, 20, 5, 12};
    int[][] places = {{-8, -5}, {8, -5}, {-14, 1}, {13, 1}, {-1, 2}};
    for (int i = 0; i < beds.length; i++) {
      for (int[] place : places) {
        this.piece("garden_flowers", 8 * GardenPlants.WIDE, kinds[i] * GardenPlants.HIGH, GardenPlants.WIDE, GardenPlants.HIGH, beds[i] - left - 18 + place[0], 171 - top - 45 + place[1], 1);
      }
    }
  }

  private void market() {
    this.scene("market", 66, 4, "far", "middle");
    this.light(116, 72, 88, rgb("ffd080"), .4);
    for (int x = 10; x < WIDE - 10; x++) {
      for (int y = 88; y < HIGH; y++) {
        int plank = (y - 96) / 12;
        this.c.px(x, y, y < 92 ? WOOD[5 - (y - 88) / 2] : y < 96 ? WOOD[1] : tone(WOOD, ((y - 96) % 12 == 0 ? 0 : 2.4) + (Noise.line(x / 8.0 + plank * 19) - .5) * 1.4 + (threshold(x, y) - .5) * .4));
      }
    }
    for (int[] crate : new int[][] {{18, 0}, {172, 1}}) {
      Decoration.outlined(this.c, WOOD[0], layer -> {
        int[] fruit = crate[1] == 0 ? ramp("7c1018 c82830 f05850 ffb0a0") : ramp("a85008 e88818 fcb840 ffe8a0");
        for (int row = 0; row < 2; row++) {
          for (int i = 0; i < 5 - row; i++) {
            int fx = crate[0] + 5 + i * 9 + row * 4;
            int fy = 68 - row * 7;
            Shape.smooth(layer, Shape.ellipse(fx, fy, 4.6, 4.6), fruit, (px, py) -> 1.9 - (px - fx + py - fy) * .14);
          }
        }
        layer.rect(crate[0], 71, 46, 17, WOOD[3]);
        layer.rect(crate[0], 71, 46, 2, WOOD[5]);
        layer.rect(crate[0], 79, 46, 1, WOOD[1]);
        layer.rect(crate[0], 71, 3, 17, WOOD[2]);
        layer.rect(crate[0] + 43, 71, 3, 17, WOOD[2]);
      });
    }
    Props.pumpkin(this.c, 86, 88, 14, false);
    Props.pumpkin(this.c, 110, 89, 10, false);
    this.piece("garden_flowers", 8 * GardenPlants.WIDE, 5 * GardenPlants.HIGH, GardenPlants.WIDE, GardenPlants.HIGH, 122, 43, 1);
    // A sign with a clover shows what everything costs.
    Decoration.outlined(this.c, WOOD[0], layer -> {
      layer.notched(92, 98, 50, 30, 2, rgb("e8cc94"));
      layer.rect(94, 98, 46, 2, rgb("fff0c4"));
      layer.rect(94, 126, 46, 2, rgb("b88c50"));
    });
    this.whole("icon_clover", 105, 101, 1);
  }

  private void museum() {
    this.scene("museum", 66, 60, "far", "middle");
    this.light(116, 60, 74, rgb("a8c8ff"), .3);
    for (int side : new int[] {-1, 1}) {
      this.whole("museum_case", 117 + side * 74 - 37, 38, 1);
      this.whole(side < 0 ? "badge_veteran5" : "badge_favorite5", 117 + side * 74 - 12, 58, 1);
    }
    this.whole("museum_case", 80, 44, 1);
    this.whole("badge_champion", 105, 64, 1);
  }

  private void badges() {
    this.scene("menu", 0, 0, "far", "middle");
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        this.c.px(x, y, Palette.mix(this.c.color(x, y), rgb("14123c"), .35));
      }
    }
    this.light(117, 66, 92, rgb("ffd870"), .6);
    this.whole("badge_veteran5", 20, 48, 2);
    this.whole("badge_favorite5", 166, 48, 2);
    this.whole("badge_champion", 81, 28, 3);
    for (int[] at : new int[][] {{76, 26}, {160, 30}, {68, 104}, {168, 108}, {40, 34}, {200, 36}}) {
      Decoration.sparkle(this.c, at[0], at[1], 3, rgb("ffffff"), rgb("ffe070"));
    }
  }

  private void frames() {
    for (String layer : new String[] {"far", "middle", "near"}) {
      this.piece("scene_" + layer + "_cherry_blossom", 74, 60, WIDE, HIGH, 0, 0, 1);
    }
    this.light(117, 66, 100, rgb("ffb0d8"), .16);
    this.whole("thumb_starry_sky", 6, 22, 1);
    this.whole("thumb_ocean", 160, 22, 1);
    this.whole("thumb_nether", 6, 72, 1);
    this.whole("thumb_sunflower", 160, 72, 1);
    this.whole("thumb_cherry_blossom", 49, 22, 2);
  }

  /** Desk of a painter, on which a new frame comes into being. */
  private void team() {
    this.scene("pets", 132, 84, "far", "middle");
    this.light(112, 50, 90, rgb("ffd890"), .5);
    this.shadow(100, 124, 60);
    Decoration.outlined(this.c, WOOD[0], layer -> {
      // Three legs and a board.
      Shape.smooth(layer, Shape.line(100, 6, 48, 124, 5), WOOD, (x, y) -> 3);
      Shape.smooth(layer, Shape.line(100, 6, 152, 124, 5), WOOD, (x, y) -> 2);
      layer.rect(28, 98, 144, 6, WOOD[4]);
      layer.rect(28, 102, 144, 2, WOOD[2]);
      layer.rect(28, 8, 144, 90, rgb("f8f0dc"));
      layer.rect(28, 8, 144, 1, rgb("ffffff"));
      layer.rect(171, 8, 1, 90, rgb("c8b890"));
    });
    // The left part has colors, and the right one is still a sketch.
    BufferedImage thumb = this.picture("thumb_mossy_forest");
    for (int y = 0; y < thumb.getHeight(); y++) {
      for (int x = 0; x < thumb.getWidth(); x++) {
        int color = thumb.getRGB(x, y);
        if (color >>> 24 < 128) {
          continue;
        }
        int gray = ((color >> 16 & 0xFF) * 3 + (color >> 8 & 0xFF) * 5 + (color & 0xFF) * 2) / 10;
        boolean done = x + y / 3 < 48;
        this.c.rect(32 + x * 2, 9 + y * 2, 2, 2, done ? color : Palette.mix(rgb("f8f0dc"), rgb("5c5048"), Math.max(0, 1 - gray / 110.0) * .8));
      }
    }
    // Pots with paint, and a brush that is at work.
    int pot = 0;
    for (String paint : new String[] {"e84858", "48b860", "4890f0"}) {
      int x = 178 + pot * 17;
      int color = rgb(paint);
      Decoration.outlined(this.c, rgb("1c2030"), layer -> {
        layer.rect(x, 110, 13, 14, rgb("a8b0c4"));
        layer.rect(x, 110, 3, 14, rgb("dce4f0"));
        layer.rect(x + 11, 110, 2, 14, rgb("6c7488"));
        layer.rect(x, 108, 13, 4, color);
        layer.rect(x + 2, 108, 5, 1, Palette.mix(color, rgb("ffffff"), .5));
        layer.rect(x + 3, 112, 3, 6, color);
      });
      pot++;
    }
    Decoration.outlined(this.c, rgb("2c140c"), layer -> {
      Shape.smooth(layer, Shape.line(142, 56, 196, 26, 5), WOOD, (x, y) -> 4);
      Shape.smooth(layer, Shape.line(134, 60, 142, 56, 7), ramp("787f90 b4bccc e8eef8"), (x, y) -> 1.4);
      Shape.smooth(layer, Shape.polygon(120, 66, 132, 55, 136, 64), ramp("1c6030 38a050 78dc80"), (x, y) -> 1.4);
    });
  }

  /** A chest from which the new things fly out. */
  private void update() {
    this.scene("menu", 66, 92, "far", "middle", "near");
    int x = 117;
    this.light(x, 66, 96, rgb("ffe080"), .75);
    this.shadow(x, 124, 48);
    Decoration.outlined(this.c, WOOD[0], layer -> {
      for (int y = 0; y < 34; y++) {
        for (int dx = -40; dx < 40; dx++) {
          layer.px(x + dx, 90 + y, tone(WOOD, (y % 11 == 0 ? .4 : 2.8) - Math.max(0, dx) * .02 + (Noise.line(dx / 7.0 + y / 11 * 13) - .5) * 1.6));
        }
      }
      // The lid stands open behind it.
      for (int y = 0; y < 22; y++) {
        int half = 40 - Math.max(0, 6 - y);
        for (int dx = -half; dx < half; dx++) {
          layer.px(x + dx, 52 + y, tone(WOOD, (y > 4 ? .8 : 3) + (Noise.line(dx / 7.0 + 90) - .5) * 1.2));
        }
      }
    });
    for (int dx = -38; dx < 38; dx++) {
      for (int y = 74; y < 90; y++) {
        this.c.px(x + dx, y, tone(ramp("c87818 f0b030 fcd860 fff4b0 ffffff"), 4.4 - Math.abs(dx) * .07 - (y - 74) * .05 + (threshold(x + dx, y) - .5)));
      }
    }
    for (int[] band : new int[][] {{-40, 6}, {34, 6}, {-6, 12}}) {
      this.c.rect(x + band[0], 90, band[1], 34, GOLD[3]);
      this.c.rect(x + band[0], 90, 1, 34, GOLD[5]);
      this.c.rect(x + band[0] + band[1] - 1, 90, 1, 34, GOLD[1]);
      this.c.rect(x + band[0], 52, band[1], 5, GOLD[3]);
    }
    this.c.rect(x - 40, 88, 80, 3, GOLD[4]);
    this.c.rect(x - 40, 91, 80, 1, GOLD[1]);
    Decoration.outlined(this.c, GOLD[0], layer -> {
      layer.notched(x - 7, 94, 14, 15, 2, GOLD[4]);
      layer.rect(x - 2, 99, 4, 3, GOLD[0]);
      layer.rect(x - 1, 101, 2, 5, GOLD[0]);
    });
    this.whole("icon_pets", 60, 26, 1);
    this.whole("icon_garden", 92, 8, 1);
    this.whole("icon_events", 122, 12, 1);
    this.whole("icon_museum", 152, 28, 1);
    this.whole("icon_clover", 38, 58, 1);
    this.whole("icon_gift", 174, 60, 1);
    for (int[] at : new int[][] {{84, 44}, {150, 58}, {117, 44}, {58, 84}, {186, 40}, {30, 36}}) {
      Decoration.sparkle(this.c, at[0], at[1], 2, rgb("ffffff"), rgb("fff0a0"));
    }
  }
}
