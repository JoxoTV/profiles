package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/** Everything around the farm: snow on the plants, nice things for the garden, weeds on places for sale, and the market. */
final class FarmArt extends PageScene {

  static final int THING_WIDE = 64;
  static final int THING_HIGH = 72;
  /** The same order as in the addon. */
  private static final List<String> THINGS = List.of("gnome", "lanterns", "bench", "birdhouse", "scarecrow", "beehive", "flamingo", "fountain", "arch", "statue");
  private static final int FOOT = 68;

  private FarmArt(Map<String, BufferedImage> all) {
    super("market", all);
  }

  static void draw(Map<String, BufferedImage> all) {
    for (String sheet : new String[] {"garden_flowers", "garden_trees", "garden_wild"}) {
      int high = sheet.equals("garden_flowers") ? GardenPlants.HIGH : sheet.equals("garden_trees") ? GardenTrees.HIGH : GardenTools.WILD_SIZE;
      all.put(sheet + "_snow", snowed(all.get(sheet), high));
    }
    Canvas things = new Canvas(THING_WIDE * THINGS.size(), THING_HIGH);
    for (int i = 0; i < THINGS.size(); i++) {
      things.over(thing(THINGS.get(i)), i * THING_WIDE, 0);
    }
    all.put("garden_things", things.image());
    all.put("garden_weeds", weeds());
    new FarmArt(all).market();
  }

  /** Snow lies on everything that looks up, and the colors get cold. */
  private static BufferedImage snowed(BufferedImage sheet, int high) {
    int wide = sheet.getWidth();
    BufferedImage cold = new BufferedImage(wide, sheet.getHeight(), BufferedImage.TYPE_INT_ARGB);
    int[] snow = ramp("9cb8e0 d0e4fc f4faff ffffff");
    for (int x = 0; x < wide; x++) {
      int depth = 99;
      for (int y = 0; y < sheet.getHeight(); y++) {
        int color = sheet.getRGB(x, y);
        boolean start = y % high == 0;
        if (color >>> 24 == 0) {
          depth = 0;
          continue;
        }
        depth = start ? 0 : depth;
        // The thickness changes softly along a branch, and a dark line stays between the snow and the leaf.
        int thick = 2 + (int) Math.round(Noise.line(x / 3.0 + y / high * 7) * 2.4);
        boolean lies = depth < thick && y % high < high - 4;
        int pixel = lies ? snow[depth == 0 ? 3 : depth == thick - 1 ? 1 : 2] : Palette.mix(color & 0xFFFFFF, rgb("a8c4f0"), .24);
        cold.setRGB(x, y, 0xFF000000 | pixel & 0xFFFFFF);
        depth++;
        if (!lies && Noise.line(x / 3 * 7.31 + y / 2 * 13.7) > .88) {
          // Smaller patches lie deeper in the leaves.
          cold.setRGB(x, y, 0xFF000000 | snow[1] & 0xFFFFFF);
        }
      }
    }
    return cold;
  }

  // --- nice things ---

  private static final String GNOME = """
      .......kk........
      ......kRRk.......
      .....kRRRk.......
      .....kRWRRk......
      ....kRRRRrk......
      ....kRRRRRrk.....
      ...kRRRRRRrk.....
      ...kRRRRRRrrk....
      ..kRRRRRRRRrrk...
      ..krrrrrrrrrrk...
      ...kSSkSSkSsk....
      ...kSSSnSSSsk....
      ..kwwSnnnSwwwk...
      ..kwwwwwwwwwfk...
      ..kwwwwwwwwffk...
      .kbkwwwwwwwfkbk..
      kbBkkwwwwwfkkBbk.
      kbBBkkwwwfkkBBbk.
      .kbBBBkwfkBBBbk..
      .kSkBBBkkBBBkSk..
      ..kkgggggyggkk...
      ...kbBBBBBBbk....
      ...kbBBkkBBbk....
      ..kddddkkddddk...
      ..kkkkkkkkkkkk...
      """;

  private static Canvas thing(String kind) {
    Canvas c = new Canvas(THING_WIDE, THING_HIGH);
    int x = THING_WIDE / 2;
    int[] wood = ramp("34180c 6c4424 9c6838 c49054 ecc48c");
    int[] stone = ramp("3c4050 6c7084 9ca0b4 c8ccdc f0f2fa");
    ArtRandom random = new ArtRandom(ArtRandom.seed("thing " + kind));
    switch (kind) {
      case "gnome" -> c.stamp(GNOME, Palette.key("kRrWSsnwfbBgydC", "2c1420 f04848 b82434 ff9c94 fcc8a0 e0986c f0806c ffffff c8cce0 28508c 4480d0 6c4424 ffd84c 5c3418 000000"), x - 9, FOOT - 24);
      case "lanterns" -> {
        for (int side : new int[] {-1, 1}) {
          Props.lantern(c, x + side * 15, FOOT, side < 0 ? 38 : 30, ramp("14141c 2c2c3c 4c4c60 78788c"), ramp("ffd878 ffc040 fff4b4"));
        }
      }
      case "bench" -> Props.bench(c, x, FOOT, wood);
      case "birdhouse" -> {
        Decoration.outlined(c, wood[0], layer -> {
          layer.rect(x - 2, FOOT - 30, 4, 31, wood[2]);
          layer.rect(x - 2, FOOT - 30, 1, 31, wood[3]);
        });
        int[] wall = ramp("1c4c5c 3c8ca0 6cc4d0 a8ecec");
        Decoration.outlined(c, wall[0], layer -> {
          for (int row = 0; row < 16; row++) {
            for (int dx = -9; dx <= 9; dx++) {
              layer.px(x + dx, FOOT - 45 + row, wall[dx < -5 ? 3 : dx < 5 ? 2 : 1]);
            }
          }
        });
        c.notched(x - 3, FOOT - 41, 7, 7, 2, rgb("14202c"));
        c.rect(x - 1, FOOT - 33, 3, 1, wood[3]);
        int[] roof = ramp("5c1418 a82c30 e05048 ff9080");
        Decoration.outlined(c, roof[0], layer -> {
          for (int row = 0; row < 9; row++) {
            layer.rect(x - 3 - row * 10 / 9, FOOT - 54 + row, 7 + row * 20 / 9, 1, roof[row % 3 == 2 ? 1 : row < 3 ? 3 : 2]);
          }
        });
        Decoration.outlined(c, rgb("2c1c10"), layer -> {
          layer.rect(x + 11, FOOT - 34, 6, 5, rgb("ff8c50"));
          layer.rect(x + 14, FOOT - 38, 5, 5, rgb("5c98e0"));
          layer.px(x + 19, FOOT - 36, rgb("ffc040"));
          layer.px(x + 17, FOOT - 37, rgb("101018"));
          layer.rect(x + 9, FOOT - 33, 3, 2, rgb("3c70b8"));
        });
        c.rect(x + 8, FOOT - 29, 12, 2, wood[3]);
      }
      case "scarecrow" -> Props.scarecrow(c, x, FOOT);
      case "beehive" -> {
        Buildings.hive(c, x, FOOT - 7);
        for (int[] bee : new int[][] {{-20, 26}, {17, 33}, {21, 17}}) {
          Decoration.outlined(c, rgb("2c1c08"), layer -> {
            layer.rect(x + bee[0], FOOT - bee[1], 5, 3, rgb("ffc82c"));
            layer.rect(x + bee[0] + 2, FOOT - bee[1], 1, 3, rgb("2c1c08"));
            layer.rect(x + bee[0] + 1, FOOT - bee[1] - 2, 3, 2, rgb("e8f6ff"));
          });
        }
      }
      case "flamingo" -> {
        int[] pink = ramp("7c1c48 d85890 fc8cb8 ffb8d4 ffe4f0");
        c.rect(x + 1, FOOT - 24, 1, 24, rgb("d86890"));
        c.rect(x + 5, FOOT - 24, 1, 14, rgb("d86890"));
        c.rect(x + 2, FOOT - 10, 4, 1, rgb("d86890"));
        c.rect(x - 1, FOOT, 5, 1, rgb("a83c68"));
        Decoration.outlined(c, pink[0], layer -> {
          for (int i = 0; i <= 40; i++) {
            double t = i / 40.0;
            double nx = x - 8 - Math.sin(t * Math.PI * 1.05) * 8 * (t < .5 ? 1 : .8) + t * 1;
            double ny = FOOT - 30 - t * 24;
            Skies.dot(layer, nx, ny, 2.1 - t * .4, pink[t > .5 ? 3 : 2]);
          }
        });
        Decoration.outlined(c, pink[0], layer -> Shape.smooth(layer, Shape.ellipse(x + 2, FOOT - 30, 12, 7), pink, (px, py) -> 2.8 - (px - x) * .06 - (py - FOOT + 30) * .16));
        Decoration.outlined(c, pink[0], layer -> Shape.smooth(layer, Shape.polygon(x + 4, FOOT - 34, x + 19, FOOT - 37, x + 14, FOOT - 28, x + 4, FOOT - 27), pink, (px, py) -> 1.9 - (py - FOOT + 32) * .1));
        Decoration.outlined(c, pink[0], layer -> Shape.smooth(layer, Shape.ellipse(x - 8, FOOT - 55, 3.8, 3.2), pink, (px, py) -> 3));
        Decoration.outlined(c, rgb("2c1420"), layer -> {
          layer.rect(x - 14, FOOT - 55, 4, 2, rgb("fff0d8"));
          layer.rect(x - 15, FOOT - 53, 3, 3, rgb("2c1420"));
        });
        c.px(x - 9, FOOT - 56, rgb("101018"));
      }
      case "fountain" -> {
        int[] water = ramp("2c6cb0 58a8e8 94d4fc d8f4ff");
        for (int[] bowl : new int[][] {{0, 26, 10}, {22, 15, 6}}) {
          int y = FOOT - bowl[0];
          int half = bowl[1];
          Decoration.outlined(c, stone[0], layer -> {
            for (int row = 0; row < bowl[2]; row++) {
              int wide = bowl[0] == 0 ? half - (row > 6 ? 1 : 0) : half - row * 2;
              for (int dx = -wide; dx <= wide; dx++) {
                layer.px(x + dx, y - bowl[2] + row, tone(stone, 3.1 - (dx + half) * 2.2 / (half * 2) + (row == 0 ? 1 : row == 1 ? -.9 : 0) + (Noise.line(dx * .5 + row * 1.3) - .5) * .8));
              }
            }
          });
          Shape.fill(c, Shape.ellipse(x, y - bowl[2] - 1, half - 2, bowl[0] == 0 ? 3 : 2), water, (px, py) -> 1.6 + (Noise.line(px * .6 + py * 2) - .5) * 2);
        }
        Decoration.outlined(c, stone[0], layer -> {
          layer.rect(x - 3, FOOT - 22, 7, 12, stone[2]);
          layer.rect(x - 3, FOOT - 22, 2, 12, stone[4]);
          layer.rect(x - 2, FOOT - 36, 5, 8, stone[2]);
          layer.rect(x - 2, FOOT - 36, 1, 8, stone[4]);
        });
        for (int side : new int[] {-1, 1}) {
          for (int i = 0; i <= 30; i++) {
            double t = i / 30.0;
            c.px(x + side * (1 + t * 11), FOOT - 38 - Math.sin(t * Math.PI * .72) * 13 + t * t * 20, water[2 + i % 2]);
            c.px(x + side * (13 + t * 7), FOOT - 28 + t * t * 18, water[2 + (i + 1) % 2]);
          }
        }
        c.rect(x, FOOT - 52, 1, 15, water[3]);
        Decoration.sparkle(c, x, FOOT - 54, 2, rgb("ffffff"), water[2]);
      }
      case "arch" -> {
        int[] white = ramp("5c6478 b4bccc e4e8f4 ffffff");
        Decoration.outlined(c, white[0], layer -> {
          for (double turn = 0; turn <= Math.PI; turn += .01) {
            for (int wide = 0; wide < 3; wide++) {
              layer.px(x - Math.cos(turn) * (25 - wide), FOOT - 38 - Math.sin(turn) * (25 - wide), white[3 - wide]);
              layer.px(x - Math.cos(turn) * (19 - wide), FOOT - 38 - Math.sin(turn) * (19 - wide), white[3 - wide]);
            }
          }
          for (int side : new int[] {-1, 1}) {
            for (int post : new int[] {24, 18}) {
              layer.rect(x + side * post - 1, FOOT - 38, 3, 39, white[2]);
              layer.rect(x + side * post - 1, FOOT - 38, 1, 39, white[3]);
            }
            for (int row = 0; row < 6; row++) {
              layer.rect(x + (side < 0 ? -23 : 18), FOOT - 34 + row * 6, 5, 1, white[1]);
            }
          }
        });
        int[] leaf = {rgb("0c3018"), rgb("1c5c28"), rgb("34883c"), rgb("60b450"), rgb("a0dc78"), rgb("a0dc78")};
        for (int i = 0; i < 34; i++) {
          double turn = Math.PI * i / 33;
          double lx = i < 6 ? x - 22 : i > 27 ? x + 22 : x - Math.cos((i - 6) / 21.0 * Math.PI) * 22;
          double ly = i < 6 ? FOOT - 2 - i * 6 : i > 27 ? FOOT - 38 + (i - 27) * 6 : FOOT - 38 - Math.sin((i - 6) / 21.0 * Math.PI) * 22;
          Blooms.leaf(c, lx, ly, i * 97 % 360, 6, 3, leaf);
          if (i % 2 == 0) {
            Blooms.rose(c, lx + random.below(5) - 2, ly + random.below(5) - 2, 3, i % 4 == 0 ? ramp("6c1030 c83060 f46c94 ffa8c0 ffe0e8") : ramp("7c4c5c e0a8b8 fcd8e0 fff0f4 ffffff"));
          }
        }
      }
      default -> {
        Decoration.outlined(c, stone[0], layer -> {
          for (int row = 0; row < 18; row++) {
            int half = row < 3 || row > 14 ? 15 : 12;
            for (int dx = -half; dx <= half; dx++) {
              layer.px(x + dx, FOOT - 17 + row, tone(stone, 3.2 - (dx + half) * 1.9 / (half * 2) + (row == 0 ? 1 : 0) + (Noise.line(dx * .4 + row) - .5) * .8));
            }
          }
          layer.rect(x - 7, FOOT - 11, 15, 6, rgb("e8b030"));
          layer.rect(x - 6, FOOT - 10, 13, 4, rgb("5c3c08"));
        });
        // A cat out of gold.
        int[] gold = ramp("5c3404 b87810 f0b028 ffdc6c fffcc8");
        PetRig cat = new PetRig(2, PetRig.IDLE, gold, gold, gold);
        PetArt.sculpture(cat);
        c.over(cat.c, x - 24, FOOT - 63);
        for (int[] spark : new int[][] {{14, 14}, {49, 22}, {45, 38}}) {
          Decoration.sparkle(c, spark[0], spark[1], 2, rgb("ffffff"), gold[3]);
        }
      }
    }
    return c;
  }

  // --- places for sale ---

  /** Wild plants that cover a bed or the hole for a tree. */
  private static BufferedImage weeds() {
    Canvas c = new Canvas(120, 34);
    ArtRandom random = new ArtRandom(ArtRandom.seed("weeds"));
    int[] dark = ramp("1c4420 34702c 549440 80bc58 b4e080");
    int[] dry = ramp("3c3414 5c5020 8c7c34 b8a850 dccc80");
    for (int[] place : new int[][] {{4, 56, 31}, {74, 106, 29}}) {
      for (int i = 0; i < (place[1] - place[0]) * 5 / 4; i++) {
        int x = place[0] + i * 4 / 5 + random.below(3);
        int high = 9 + random.below(13);
        int[] tones = i % 4 == 0 ? dry : dark;
        double lean = (random.next() - .5) * 9;
        Decoration.outlined(c, dark[0], layer -> {
          for (int row = 0; row < high; row++) {
            double part = (double) row / high;
            layer.px(x + lean * part * part, place[2] - row, tones[Math.min(4, 1 + (int) (part * 3.4))]);
          }
        });
        if (i % 11 == 0) {
          c.rect(x + (int) lean, place[2] - high - 1, 2, 2, rgb(i % 3 == 0 ? "fff0a0" : "e8e8ff"));
        }
      }
    }
    return c.image();
  }

  // --- the market ---

  /** Stall with a striped roof, shelves with jars, lights, and crates at both sides. */
  private void market() {
    Canvas far = canvas();
    this.heaven(far, 150, "f08c5c f8ac74 fccc94 ffe4b8 fff4d8");
    this.disc(far, 300, 66, 15, ramp("ffc878 ffe0a0 fff4cc ffffff"), false);
    int[] hill = ramp("7c5c70 947088 b08c98 ccaca8");
    for (int x = 0; x < WIDE; x++) {
      int top = 96 + (int) Math.round(Math.sin(x / 40.0) * 9 + Math.sin(x / 17.0 + 1) * 4);
      for (int y = top; y < HIGH; y++) {
        far.px(EDGE + x, DOWN + y, tone(hill, 3 - (y - top) * .05 + (threshold(x, y) - .5) * .6));
      }
    }
    this.layer("far", far);

    Canvas middle = canvas();
    int[] wood = ramp("2c140c 5c341c 84502c a87040 cc9860");
    for (int y = 58; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        int plank = y / 14;
        boolean gap = y % 14 == 0;
        double light = gap ? 0 : 1.7 + (Noise.line(plank * 7.7) - .5) * 1.2 + (Noise.line(x / 11.0 + plank * 31) - .5) * 1.5 + (y % 14 == 1 ? .8 : 0) - (y > 200 ? .8 : 0);
        middle.px(EDGE + x, DOWN + y, tone(wood, light + (threshold(x, y) - .5) * .3));
      }
    }
    for (int post : new int[] {8, 350}) {
      middle.rect(EDGE + post, DOWN + 40, 9, HIGH, wood[2]);
      middle.rect(EDGE + post, DOWN + 40, 2, HIGH, wood[4]);
      middle.rect(EDGE + post + 7, DOWN + 40, 2, HIGH, wood[0]);
    }
    // The roof out of cloth with a round edge.
    int[] red = ramp("6c1420 b02838 e04c50 ff8c84");
    int[] white = ramp("a89c90 dcd0c0 f8f0e0 ffffff");
    for (int x = 0; x < WIDE; x++) {
      int stripe = Math.floorDiv(x + 8, 24);
      int in = Math.floorMod(x + 8, 24);
      int[] tones = stripe % 2 == 0 ? red : white;
      int low = 54 + (int) Math.round(Math.sqrt(Math.max(0, 1 - Math.pow((in - 11.5) / 12, 2))) * 11);
      for (int y = 10; y < low; y++) {
        double light = 2.6 - (y - 10) * .022 - Math.abs(in - 9) * .06 + (y > 52 ? -.8 : 0) + (y == 52 || y == 53 ? -1 : 0);
        middle.px(EDGE + x, DOWN + y, y >= low - 1 ? tones[0] : tone(tones, light));
      }
    }
    middle.rect(EDGE, DOWN + 8, WIDE, 4, wood[3]);
    middle.rect(EDGE, DOWN + 8, WIDE, 1, wood[4]);
    this.layer("middle", middle);

    Canvas near = canvas();
    for (int side : new int[] {-1, 1}) {
      int left = side < 0 ? 2 : WIDE - 52;
      Decoration.outlined(near, wood[0], layer -> {
        for (int y = 0; y < 26; y++) {
          for (int x = 0; x < 50; x++) {
            boolean gap = y % 9 == 8;
            layer.px(EDGE + left + x, DOWN + HIGH - 26 + y, gap ? wood[0] : wood[x < 4 || x > 45 ? 3 : y % 9 == 0 ? 4 : 2]);
          }
        }
      });
      for (int i = 0; i < 7; i++) {
        int fx = EDGE + left + 6 + i * 6;
        int fy = DOWN + HIGH - 28 - i % 2 * 3;
        int[] fruit = side < 0 ? ramp("6c0c14 c82028 f04840 ffb8a0") : ramp("6c2c04 e0700c ff9c30 ffdc98");
        Decoration.outlined(near, fruit[0], layer -> Shape.smooth(layer, Shape.ellipse(fx, fy, 4.4, 4.2), fruit, (px, py) -> 2.4 - (px - fx + py - fy) * .22));
        near.rect(fx, fy - 6, 1, 2, rgb("5c3c18"));
        near.rect(fx + 1, fy - 6, 2, 1, rgb("60b450"));
      }
    }
    this.layer("near", near);
  }
}
