package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The lower end of the website, one for every frame: the last bit of the meadow, and the soil below it. */
final class SiteGrounds {

  private static final int WIDTH = 480;
  private static final int HEIGHT = 108;
  private static final int EDGE = 60;
  /** From here on, the soil fills everything. */
  private static final int SOIL = 52;
  private static final int DEEP = 160;

  private static final String TORCH = """
      ...y...
      ..yY...
      ..yYy..
      .oYWyo.
      .oyWyo.
      ..oyo..
      ..kbk..
      ..kBk..
      ..kbk..
      ..kBk..
      ..kbk..
      ..kBk..
      ..kbk..
      ..kBk..
      """;

  private static final String STONE_LANTERN = """
      .......kk.......
      .....kkGGkk.....
      ..kkkGGGggGkkk..
      kkgGGGGGGGGGGgkk
      k.kkkkkkkkkkkk.k
      ....kgyyyygk....
      ....kyYYYYyk....
      ....kyYWWYyk....
      ....kyYWWYyk....
      ....kgyYYygk....
      ...kkkkkkkkkk...
      ..kgGGGGGGGGgk..
      ...kkgGGGGgkk...
      .....kgGGgk.....
      .....kgGGgk.....
      .....kgGGgk.....
      .....kgGGgk.....
      .....kgGGgk.....
      ...kkgGGGGgkk...
      ..kgGGGGGGGGgk..
      .kkkkkkkkkkkkkk.
      """;

  private static final String BONE = """
      .WW.....WW.
      WWWW...WWWW
      WWWWWWWWWWs
      .sWWWWWWWs.
      WWWsssssWWW
      Wss.....sss
      .s.......s.
      """;

  private static final String WORM = """
      ...ppp.......pPP
      ..pPPPp.....pPkP
      .pPp.pPp...pPp..
      pPp...pPppppPp..
      pp.....pPPPPp...
      """;

  private final ArtRandom random;
  private final Noise noise;
  private final Canvas c = new Canvas(WIDTH + EDGE * 2, HEIGHT);
  private final int[] earth;

  private SiteGrounds(String frame, String earth) {
    this.random = new ArtRandom(ArtRandom.seed("ground " + frame));
    this.noise = new Noise("soil " + frame, WIDTH);
    this.earth = ramp(earth);
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    add(all, "default-gray", new SiteGrounds("default-gray", "3a4660 46536f 525f7c 60708e").snow(), "6c7c9c 8c9cba acbcd4", "");
    add(all, "stone", new SiteGrounds("stone", "33373c 3f444a 4b5157 585f65").rocks(), "646c74 808a90 a0a8ac", "4fe0dc f4c84a 3ccf6a e0a888");
    add(all, "honey-oak", new SiteGrounds("honey-oak", "50300f 623c14 744a1a 885a24").honey(), "8c6030 ac7c44 cc9c60", "ffc840 f0a020");
    add(all, "cherry-blossom", new SiteGrounds("cherry-blossom", "472631 57303d 683a49 7a4857").blossom(), "845464 a07080 bc909c", "f8a8c0 ffd0dc");
    add(all, "starry-sky", new SiteGrounds("starry-sky", "1a1d50 232760 2d3270 393f84").moon(), "3f4690 5a64b4 7c88d4", "4cc0e0 a470ec ff8cd8");
    add(all, "mossy-forest", new SiteGrounds("mossy-forest", "3a2412 4a2f19 5a3b21 6c4a2c").meadow(), "70543a 8c7050 ac9070", "ff8c60 ffd060");
    add(all, "desert", new SiteGrounds("desert", "6c3c1c 804a24 965a2e ac6c3a").oasis(), "a06838 bc8450 d8a470", "2ca4a4 ffd050 6cd4c0");
    add(all, "snow", new SiteGrounds("snow", "24304c 2e3c5c 3a4a6e 485a82").northernSnow(), "5c7098 7c90b8 9cb0d4", "7ce4ff c4a4ff");
    add(all, "ocean", new SiteGrounds("ocean", "5c5438 6c6444 7e7652 928a62").seabed(), "4c7878 6c9890 90b8a8", "ff8cb0 ffffff 58c8f8");
    add(all, "nether", new SiteGrounds("nether", "2c0c12 3a1218 4a1a20 5c242a").crimson(), "3d3442 554a5b 7d7086", "ffd040 fff4f4 ffa020");
    add(all, "the-end", new SiteGrounds("the-end", "8c8658 a09a68 b4ae7a c8c48e").bloom(), "aaa470 c4be88 dcd8a4", "d868e8 34a080 7c40cc");
    add(all, "fireworks", new SiteGrounds("fireworks", "1a1830 24213e 2e2a4e 3a3560").party(), "4c4870 625c8c 807ab0", "f03c4c f8a820 3c8cff ff54b8");
    add(all, "autumn", new SiteGrounds("autumn", "3c1e10 4e2a16 623a1e 764a28").autumn(), "6c4c38 8c6850 ac8868", "ff9c34 ffd050 f05c30");
    add(all, "eclipse", new SiteGrounds("eclipse", "0e0e15 16161f 20202b 2c2c3a").eclipse(), "3c3c50 585872 8484a0", "ffffff c4c4dc 9c9cc0");
    add(all, "planets", new SiteGrounds("planets", "3c4060 484c70 585c82 6c7096").planets(), "74789c 9094b4 b4b8d4", "b09ce8 98c4f0 ffffff");
    add(all, "sunflower", new SiteGrounds("sunflower", "44280f 583616 6e4820 825a2c").sunflowers(), "7c5c3c 9c7c54 bc9c70", "ffcc30 ff9c4c");
    add(all, "wind", new SiteGrounds("wind", "50607c 60728c 74889e 8ca0b2").wind(), "8098ac a4b8c8 c8d8e0", "7ce4ff ffffff ffe08a");
    return all;
  }

  private static void add(Map<String, BufferedImage> all, String frame, SiteGrounds ground, String stones, String finds) {
    all.put("ground-" + frame, ground.c.folded(EDGE));
    all.put("soil-" + frame, ground.deep(ramp(stones), finds));
  }

  // --- soil ---

  /** Layers of soil. The first rows are the same as the last ones of the ground, so nobody sees where they meet. */
  private int soil(int x, int y) {
    double light = 1.9 + (this.noise.at(x, y, 40, 5) - .5) * 3 + (this.noise.at(x, y, 10, 2) - .5) * 2 + (this.noise.at(x, y, 2, 2) - .5) * 1.3;
    return tone(this.earth, light);
  }

  private BufferedImage deep(int[] stones, String finds) {
    Canvas deep = new Canvas(WIDTH + EDGE * 2, DEEP);
    for (int x = 0; x < WIDTH; x++) {
      for (int y = 0; y < DEEP; y++) {
        deep.px(EDGE + x, y, this.soil(x, y % DEEP));
      }
    }
    for (int i = 0; i < 46; i++) {
      double rx = 3 + this.random.next() * 8;
      double ry = rx * (.5 + this.random.next() * .3);
      int x = EDGE + this.random.below(WIDTH);
      int y = 10 + this.random.below(DEEP - 20);
      Shape stone = Shape.ellipse(x, y, rx, ry);
      Shape.fill(deep, Shape.ellipse(x, y + 1.6, rx + 1, ry + .6), new int[] {this.earth[0]}, (xx, yy) -> 0);
      Shape.fill(deep, stone, stones, (xx, yy) -> 1.3 + (xx - x - (yy - y) * 1.6) * .14);
    }
    if (!finds.isEmpty()) {
      int[] colors = ramp(finds);
      for (int i = 0; i < 16; i++) {
        int x = EDGE + 8 + i * 30 + this.random.below(16);
        int y = 12 + this.random.below(DEEP - 30);
        int color = colors[i % colors.length];
        for (int[] gem : new int[][] {{0, 0, 4}, {6, 3, 3}, {2, 7, 2}, {-4, 5, 2}}) {
          deep.notched(x + gem[0], y + gem[1], gem[2] + 1, gem[2] + 1, 1, color);
          deep.px(x + gem[0] + 1, y + gem[1] + 1, rgb("ffffff"));
          deep.rect(x + gem[0] + 1, y + gem[1] + gem[2], gem[2] - 1, 1, Palette.mix(color, 0, .35));
        }
      }
    }
    deep.stamp(BONE, key("Ws", "f0e8d8 b8ac94"), EDGE + 90, 84);
    deep.stamp(BONE, key("Ws", "f0e8d8 b8ac94"), EDGE + 330, 38, true);
    deep.stamp(WORM, key("pPk", "b85868 f0a0a8 3c1c24"), EDGE + 210, 110);
    deep.stamp(WORM, key("pPk", "b85868 f0a0a8 3c1c24"), EDGE + 430, 92, true);
    return deep.folded(EDGE);
  }

  /** Height of the meadow at a place. */
  private static int line(int x) {
    double part = (double) x / WIDTH * Math.TAU;
    return SOIL - 9 + (int) Math.round(Math.sin(part * 2 + 1) * 2.4 + Math.sin(part * 5) * 1.5);
  }

  /**
   * The soil below the meadow. The turf ends in uneven clumps, blades and roots hang over its edge, stones stick in the
   * soil, and the shadow under the turf gets softer on its way down.
   */
  private void land(int[] tones, int thick, int[] stones) {
    int last = tones.length - 1;
    int[] root = {Palette.mix(this.earth[3], tones[0], .25), Palette.mix(this.earth[3], 0xffffff, .22)};
    int[] ends = new int[WIDTH];
    for (int x = 0; x < WIDTH; x++) {
      int top = line(x);
      ends[x] = top + thick + (int) (this.noise.at(x, 3, 30, 4) * 13 + this.noise.at(x, 9, 8, 4) * 6 + this.noise.at(x, 5, 2, 4) * 2);
      for (int y = top; y < HEIGHT; y++) {
        double deep = (double) (y - ends[x]) / 26;
        int ground = this.soil(x, y - HEIGHT + DEEP);
        if (y >= ends[x]) {
          // Dark right under the turf, and as bright as the rest further down.
          double shadow = Math.max(0, 1 - deep) * .62;
          c.px(EDGE + x, y, Palette.mix(ground, this.earth[0], Math.floor(shadow * 6 + Scenery.threshold(x, y)) / 6));
        }
      }
    }
    for (int i = 0; i < 38; i++) {
      double rx = 2.5 + this.random.next() * 7;
      double ry = rx * (.55 + this.random.next() * .3);
      int x = this.random.below(WIDTH);
      double cx = EDGE + x;
      double cy = ends[x] + ry * .4 + this.random.next() * this.random.next() * 34;
      Shape.fill(this.c, Shape.ellipse(cx, cy + 1.4, rx + 1, ry + .7), new int[] {this.earth[0]}, (xx, yy) -> 0);
      Shape.fill(this.c, Shape.ellipse(cx, cy, rx, ry), stones, (xx, yy) -> 1.2 + (xx - cx - (yy - cy) * 1.6) * .15);
    }
    for (int i = 0; i < 46; i++) {
      int x = this.random.below(WIDTH);
      int length = this.random.between(5, 20);
      double wild = this.random.next() * 60;
      for (int row = 0; row < length; row++) {
        int px = EDGE + x + (int) Math.round((Noise.line(wild + row / 4.0) - .5) * 7);
        c.px(px, ends[x] - 1 + row, root[row < length / 2 ? 0 : 1]);
        if (row == length / 2 && length > 11) {
          c.rect(px + 1, ends[x] + row, 2, 1, root[1]);
          c.px(px + 3, ends[x] + row + 1, root[1]);
        }
      }
    }
    for (int x = 0; x < WIDTH; x++) {
      int top = line(x);
      for (int y = top; y < ends[x]; y++) {
        double part = (double) (y - top) / (ends[x] - top);
        double light = last + .3 - part * (last + .4) + (this.noise.at(x, y, 10, 5) - .5) * 2 + (this.noise.at(x, y, 2, 4) - .5) * 1.4;
        c.px(EDGE + x, y, tone(tones, y == top ? last : light));
      }
    }
    // Blades that hang over the edge.
    for (int x = 0; x < WIDTH; x += this.random.between(2, 5)) {
      int length = this.random.between(2, 6);
      for (int row = 0; row < length; row++) {
        c.px(EDGE + x, ends[x] - 1 + row, tones[Math.min(last, row < length / 2 ? 1 : 0)]);
      }
    }
  }

  private void grass(int low, int high, int[] tones) {
    for (int part = 0; part < WIDTH; part += 40) {
      Plants.grass(this.c, this.random, EDGE + part, EDGE + part + 38, line(part + 20) + 4, low, high, tones);
    }
  }

  // --- grounds ---

  private SiteGrounds snow() {
    int[] white = ramp("a4bce0 c4d6ef e0ebf9 f4f9ff ffffff");
    int[] fir = ramp("123038 1c484a 2c665e 467f72");
    for (int[] at : new int[][] {{40, 40}, {66, 28}, {238, 38}, {398, 44}, {426, 30}, {452, 22}}) {
      Scenery.fir(this.c, this.random, EDGE + at[0], line(at[0]) + 5, at[1], fir, ramp("b4c8e8 e4eefa ffffff"));
    }
    this.snowman(EDGE + 150, line(150) + 4);
    this.snowman(EDGE + 330, line(330) + 4);
    this.land(white, 10, ramp("6c7c9c 8c9cba acbcd4"));
    return this;
  }

  private void snowman(int x, int ground) {
    int[] snow = ramp("94acd4 bcd0ec dfeafa f6faff ffffff");
    for (int side : new int[] {-1, 1}) {
      for (int i = 0; i < 11; i++) {
        this.c.rect(x + side * (7 + i), ground - 19 - i * 2 / 3, 2, 1, rgb("5c3c24"));
      }
      this.c.rect(x + side * 17, ground - 30, 1, 5, rgb("5c3c24"));
    }
    for (double[] ball : new double[][] {{8, 11, 10}, {21, 8.4, 7.6}, {33, 6.4, 6}}) {
      Shape.fill(this.c, Shape.ellipse(x, ground - ball[0], ball[1], ball[2]), snow, (xx, yy) -> 2.8 + (xx - x - (yy - ground + ball[0]) * 1.2) * .13);
    }
    this.c.rect(x - 7, ground - 28, 15, 3, rgb("c43c44"));
    this.c.rect(x - 7, ground - 28, 15, 1, rgb("f07070"));
    this.c.rect(x + 3, ground - 25, 4, 8, rgb("c43c44"));
    this.c.rect(x + 6, ground - 25, 1, 8, rgb("8c2430"));
    this.c.rect(x - 8, ground - 39, 17, 2, rgb("24222e"));
    this.c.rect(x - 5, ground - 48, 11, 9, rgb("34323e"));
    this.c.rect(x + 3, ground - 48, 2, 9, rgb("5c5a6a"));
    this.c.rect(x - 5, ground - 41, 11, 2, rgb("c43c44"));
    for (int eye : new int[] {-3, 2}) {
      this.c.rect(x + eye, ground - 36, 2, 2, rgb("24222e"));
    }
    this.c.rect(x, ground - 34, 6, 2, rgb("f08a28"));
    this.c.rect(x + 5, ground - 33, 3, 1, rgb("d06c14"));
    for (int button : new int[] {24, 19, 13, 7}) {
      this.c.rect(x - 1, ground - button, 2, 2, rgb("34323e"));
    }
  }

  private SiteGrounds rocks() {
    int[] rock = ramp("33383d 4c535a 68727a 87929a a8b2b6");
    int[] moss = ramp("2c5226 44722f 68963e 94bc58 bcd87c");
    for (int[] at : new int[][] {{30, 20, 26}, {62, 13, 15}, {250, 24, 32}, {284, 14, 17}, {410, 17, 22}}) {
      Scenery.rock(this.c, EDGE + at[0], line(at[0]) + 8, at[1], at[2], rock, moss);
    }
    this.land(moss, 9, ramp("646c74 808a90 a0a8ac"));
    Map<Character, Integer> torch = key("yYWobBk", "ffc83c ffe880 ffffff f07818 6a4424 9c6c3c 2c1a0c");
    for (int x : new int[] {110, 200, 350, 460}) {
      this.c.stamp(TORCH, torch, EDGE + x, line(x) - 13);
    }
    this.grass(4, 10, ramp("2c5226 44722f 68963e 94bc58 bcd87c"));
    this.flowers(new String[] {"ffffff d08a1c ffd85c"}, 12);
    return this;
  }

  private SiteGrounds honey() {
    int[] straw = ramp("8a5410 b87818 dca030 f4c650 ffe894");
    Map<Character, Integer> hive = key("kbBdyYa", "3c2008 8a5a20 c08838 5c3810 e09a1c ffc840 b87414");
    for (int x : new int[] {40, 290}) {
      this.c.stamp(Sprites.HIVE, hive, EDGE + x, line(x + 12) - 17);
    }
    Map<Character, Integer> jar = key("kRwGHLdhcay", "3c2008 d04848 fff4e0 ffd860 f0a020 fff0a0 b86c10 d88818 fff4d0 e0901c ffd040");
    for (int x : new int[] {78, 94, 330, 400}) {
      this.c.stamp(Sprites.HONEY_JAR_SMALL, jar, EDGE + x, line(x + 6) - 13);
    }
    for (int[] at : new int[][] {{14, 32, 7}, {130, 40, 9}, {148, 28, 7}, {200, 34, 8}, {250, 26, 7}, {368, 38, 9}, {430, 30, 8}, {452, 40, 9}}) {
      Scenery.sunflower(this.c, EDGE + at[0], line(at[0]) + 4, at[1], at[2]);
    }
    this.land(straw, 8, ramp("8c6030 ac7c44 cc9c60"));
    this.grass(6, 14, straw);
    Map<Character, Integer> bee = key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff");
    for (int[] at : new int[][] {{66, 14}, {174, 8}, {310, 10}, {410, 16}}) {
      this.c.stamp(Sprites.BEE, bee, EDGE + at[0], at[1]);
    }
    return this;
  }

  private SiteGrounds blossom() {
    int[] trunk = ramp("3c1c28 643844 946058");
    int[] pink = ramp("b84470 dc7098 f498b8 fcc0d2 ffe6ee");
    for (int[] at : new int[][] {{60, 34}, {210, 38}, {380, 32}}) {
      Scenery.tree(this.c, this.random, EDGE + at[0], line(at[0]) + 4, at[1], trunk, pink);
    }
    Map<Character, Integer> lantern = key("kgGyYW", "443844 8c8498 c4bccc f09c38 ffd870 fffbe0");
    for (int x : new int[] {120, 290, 440}) {
      this.c.stamp(STONE_LANTERN, lantern, EDGE + x, line(x + 8) - 17);
    }
    this.land(ramp("5c7c44 7c9c58 a0bc74 c4d898 e2eebc"), 8, ramp("845464 a07080 bc909c"));
    this.grass(5, 11, ramp("5c7c44 7c9c58 a0bc74 c4d898 e2eebc"));
    Map<Character, Integer> bloom = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    for (int i = 0; i < 22; i++) {
      int x = 8 + i * 21 + this.random.below(12);
      this.c.stamp(i % 3 == 0 ? Sprites.SAKURA_SMALL : Sprites.SAKURA, bloom, EDGE + x, line(x) - 4 + this.random.below(8));
    }
    return this;
  }

  private SiteGrounds moon() {
    int[][] glow = {ramp("1c5c98 2c94d0 50c4f0 98ecff f0ffff"), ramp("4c2898 7c4cd0 a87cf0 d4b0ff faf0ff"), ramp("8c2c80 cc4cb0 f084d4 ffb8ec fff0fc")};
    int[] places = {30, 104, 176, 262, 330, 420};
    for (int i = 0; i < places.length; i++) {
      Scenery.crystals(this.c, EDGE + places[i], line(places[i]) + 4, 24 + i * 7 % 16, glow[i % 3]);
    }
    int[] dust = ramp("343a80 4a53a4 6b76c8 929ce4 c4ccff");
    for (int[] at : new int[][] {{66, 12, 10}, {216, 15, 13}, {380, 13, 11}}) {
      Scenery.rock(this.c, EDGE + at[0], line(at[0]) + 7, at[1], at[2], ramp("262a68 363c84 4c54a2 6a74c0 929ce0"), null);
    }
    this.land(dust, 9, ramp("3f4690 5a64b4 7c88d4"));
    for (int x : new int[] {52, 140, 240, 300, 456}) {
      int y = line(x) + 4;
      Shape.fill(this.c, Shape.ellipse(EDGE + x, y, 9, 2.6), ramp("2c3174 3c428c"), (xx, yy) -> yy < y ? 0 : 1);
      this.c.rect(EDGE + x - 6, y + 3, 13, 1, dust[4]);
    }
    for (int[] at : new int[][] {{78, 12}, {150, 20}, {286, 8}, {362, 18}, {450, 10}}) {
      Decoration.sparkle(this.c, EDGE + at[0], at[1], 3, rgb("ffffff"), rgb("ffe08a"));
    }
    return this;
  }

  private SiteGrounds meadow() {
    int[] green = ramp("1f5a1c 34782a 549a38 80be4c b0dc70");
    int[] red = ramp("6c1414 a02c20 d04830 f07850 ffb088");
    int[] violet = ramp("3c1c60 603488 8c54b4 b884d8 e0b8f4");
    for (int[] at : new int[][] {{46, 34}, {74, 20}, {330, 30}, {190, 18}}) {
      Scenery.mushroom(this.c, this.random, EDGE + at[0], line(at[0]) + 5, at[1], red, at[1] > 32);
    }
    for (int[] at : new int[][] {{240, 28}, {262, 18}, {440, 24}}) {
      Scenery.mushroom(this.c, this.random, EDGE + at[0], line(at[0]) + 5, at[1], violet, false);
    }
    Map<Character, Integer> fern = key("gG", "2c6a24 5ca83c");
    for (int x : new int[] {110, 160, 296, 392}) {
      this.c.stamp(Sprites.FERN, fern, EDGE + x, line(x) - 11, x % 4 == 0);
    }
    for (int x : new int[] {14, 218, 366, 470}) {
      Scenery.bush(this.c, this.random, EDGE + x, line(x) + 6, 11, green);
    }
    this.land(green, 9, ramp("70543a 8c7050 ac9070"));
    this.grass(6, 13, green);
    this.flowers(new String[] {"ffffff d08a1c ffd85c", "f8b0c8 d08a1c ffd85c"}, 18);
    return this;
  }

  private SiteGrounds oasis() {
    int[] scrub = ramp("2c5420 44782c 6ca038 a0c84c d8ec80");
    for (int[] at : new int[][] {{30, 34, 1}, {52, 24, -1}, {226, 36, -1}, {410, 34, 1}, {436, 24, -1}}) {
      Monuments.palm(this.c, EDGE + at[0], line(at[0]) + 5, at[1], at[2]);
    }
    for (int[] at : new int[][] {{96, 14}, {180, 18}, {290, 16}, {352, 13}, {466, 15}}) {
      DesertTheme.agave(this.c, EDGE + at[0], line(at[0]) + 6, at[1], at[1] > 15);
    }
    this.land(ramp("b4743c cc9050 e4ac68 f8cc8c ffe8b4"), 8, ramp("a06838 bc8450 d8a470"));
    for (int[] at : new int[][] {{120, 16}, {134, 11}, {262, 14}, {318, 17}, {388, 12}}) {
      DesertTheme.jar(this.c, EDGE + at[0], line(at[0]) + 7, at[1]);
    }
    this.grass(4, 9, scrub);
    return this;
  }

  private SiteGrounds northernSnow() {
    int[] fir = ramp("0c2430 143844 20505c 346c74");
    int[] white = ramp("6c94c4 a4c4e4 d8ecf8 ffffff");
    for (int[] at : new int[][] {{26, 44}, {54, 30}, {214, 40}, {240, 28}, {376, 46}, {404, 32}, {452, 26}}) {
      Scenery.fir(this.c, this.random, EDGE + at[0], line(at[0]) + 5, at[1], fir, white);
    }
    this.snowman(EDGE + 130, line(130) + 4);
    this.snowman(EDGE + 310, line(310) + 4);
    for (int x : new int[] {92, 180, 278, 346, 480}) {
      Monuments.lampPost(this.c, EDGE + x, line(x) + 4, 26, ramp("10141c 242c3c 3c4860 6c7c98 a4b4cc"), ramp("7c4c1c f8a838 ffd868 fffbe0"));
    }
    this.land(ramp("6c90c4 94b4dc bcd6f0 e0effc ffffff"), 10, ramp("5c7098 7c90b8 9cb0d4"));
    return this;
  }

  private SiteGrounds seabed() {
    for (int[] at : new int[][] {{20, 44}, {150, 40}, {262, 46}, {392, 42}, {470, 38}}) {
      Reef.blades(this.c, EDGE + at[0], line(at[0]) + 6, at[1], Reef.WEED, .06, -.08, .03);
    }
    Reef.fan(this.c, EDGE + 60, line(60) + 5, 34, 1, Reef.VIOLET);
    Reef.fan(this.c, EDGE + 334, line(334) + 5, 36, -1, Reef.PINK);
    this.land(ramp("a89460 c4b078 dccc94 f0e4b4 fffae0"), 8, ramp("4c7878 6c9890 90b8a8"));
    Object[][] corals = {{100, 20, Reef.ORANGE}, {230, 18, Reef.GOLD}, {430, 20, Reef.PINK}};
    for (Object[] coral : corals) {
      int x = (Integer) coral[0];
      Reef.tubes(this.c, EDGE + x, line(x) + 6, (Integer) coral[1], (int[]) coral[2]);
    }
    for (int x : new int[] {128, 300, 452}) {
      Reef.brain(this.c, EDGE + x, line(x) + 6, 9, x == 300 ? Reef.BLUE : Reef.PINK);
    }
    for (int x : new int[] {196, 368}) {
      Reef.arms(this.c, EDGE + x, line(x) + 6, 18, x == 196 ? Reef.BLUE : Reef.VIOLET);
    }
    for (int x : new int[] {40, 176, 280, 410}) {
      this.c.stamp(OceanTheme.STARFISH, key("kOoy", "5c1c10 ff8c5c d8542c ffd8a8"), EDGE + x, line(x) - 2);
    }
    return this;
  }

  private SiteGrounds crimson() {
    int[] stem = ramp("3c1428 6c2c4c a0547c");
    for (int[] at : new int[][] {{56, 36}, {240, 40}, {420, 36}}) {
      Monuments.fungus(this.c, this.random, EDGE + at[0], line(at[0]) + 4, at[1], NetherTheme.WART, stem);
    }
    for (int x : new int[] {110, 180, 306, 366, 470}) {
      this.c.stamp(NetherTheme.FLAME, key("royW", "d8380c f87c18 ffc83c fff8c8"), EDGE + x, line(x) - 11, x % 4 == 0);
    }
    this.land(NetherTheme.WART, 9, ramp("3d3442 554a5b 7d7086"));
    Map<Character, Integer> red = key("kRrodsS", "2c0810 dc4438 a8242c ffc050 6c101c b89080 f0d4bc");
    Map<Character, Integer> teal = key("kRrodsS", "06242c 30b0a0 14807c ffc050 0c5458 7c5c8c b894c4");
    for (int x : new int[] {20, 140, 206, 284, 340, 444}) {
      this.c.stamp(NetherTheme.FUNGUS, x % 4 == 0 ? red : teal, EDGE + x, line(x + 6) - 8);
    }
    return this;
  }

  private SiteGrounds party() {
    int[][] colors = {Burst.RED, Burst.BLUE, Burst.GOLD, Burst.GREEN, Burst.PINK, Burst.VIOLET};
    int[] boxes = {30, 180, 330, 430};
    for (int i = 0; i < boxes.length; i++) {
      int y = line(boxes[i] + 18) + 5;
      for (int j = 0; j < 4; j++) {
        Burst.rocket(this.c, EDGE + boxes[i] + 5 + j * 8, y - 34 + j % 2 * 5, colors[(i * 2 + j) % 6], 16);
      }
      FireworksTheme.box(this.c, EDGE + boxes[i], y - 14, 36, 18, colors[(i * 2) % 6]);
    }
    for (int x : new int[] {100, 250, 292, 400}) {
      Monuments.lampPost(this.c, EDGE + x, line(x) + 4, 26, ramp("0a0a14 1c1c2c 34344c 5c5c7c 8c8cac"), ramp("7c4c1c f8a838 ffd868 fffbe0"));
    }
    this.land(ramp("16283a 1e3a48 2a5058 3a6a6c 548886"), 9, ramp("4c4870 625c8c 807ab0"));
    this.grass(5, 11, ramp("16283a 1e3a48 2a5058 3a6a6c 548886"));
    for (int x : new int[] {130, 156, 230, 310, 474}) {
      FireworksTheme.volcano(this.c, EDGE + x, line(x) + 4);
    }
    // Confetti that lies in the grass.
    for (int i = 0; i < 70; i++) {
      int x = this.random.below(WIDTH);
      this.c.rect(EDGE + x, line(x) + this.random.below(9), 2, 1, colors[i % 6][1 + i % 2]);
    }
    return this;
  }

  private SiteGrounds bloom() {
    int[] violet = ramp("3c2464 5c3890 8858c0 b484e8 e0bcff");
    for (int[] at : new int[][] {{44, 44, 1}, {200, 40, -1}, {352, 46, 1}, {452, 36, -1}}) {
      Monuments.chorus(this.c, EDGE + at[0], line(at[0]) + 4, at[1], at[2]);
    }
    for (int x : new int[] {100, 256, 304, 410}) {
      Scenery.crystals(this.c, EDGE + x, line(x) + 4, 24, ramp("4c2898 7c4cd0 a87cf0 d4b0ff faf0ff"));
    }
    this.land(violet, 9, ramp("aaa470 c4be88 dcd8a4"));
    this.grass(5, 11, violet);
    Map<Character, Integer> flower = key("kWwpv", "4c2c58 fcf4fc dcc4e4 c084d0 8c4ca4");
    for (int i = 0; i < 14; i++) {
      int x = 8 + i * 34 + this.random.below(14);
      this.c.stamp(EndTheme.FLOWER, flower, EDGE + x, line(x) - 5 + this.random.below(6));
    }
    return this;
  }

  /** Heaps of leaves between colorful trees, and a black cat that looks out of one of them. */
  private SiteGrounds autumn() {
    int[] trunk = ramp("34180e 5c3420 8c5834");
    int[][] crowns = {ramp("6c1410 a42c18 d8502c f4804c ffb888"), ramp("803008 b85010 e87c20 fca84c ffd890"), ramp("845008 b87c10 e8ac28 fcd058 fff0a4")};
    for (int[] at : new int[][] {{34, 32, 1}, {196, 29, 0}, {330, 32, 2}, {446, 28, 1}}) {
      Scenery.tree(this.c, this.random, EDGE + at[0], line(at[0]) + 4, at[1], trunk, crowns[at[2]]);
    }
    int cat = line(110) + 6;
    Foliage.stamp(this.c, Foliage.TAIL, EDGE + 130, cat - 30);
    Foliage.stamp(this.c, Foliage.HEAD, EDGE + 92, cat - 33);
    int[] cap = ramp("6c1414 a02c20 d04830 f07850 ffb088");
    for (int[] at : new int[][] {{70, 18}, {240, 22}, {260, 14}, {388, 20}}) {
      Scenery.mushroom(this.c, this.random, EDGE + at[0], line(at[0]) + 5, at[1], cap, false);
    }
    int[] grass = ramp("54501c 746828 988434 b8a048 d4bc60");
    this.land(grass, 9, ramp("6c4c38 8c6850 ac8868"));
    this.grass(5, 11, grass);
    for (int[] at : new int[][] {{110, 38, 14}, {288, 26, 9}, {474, 20, 8}}) {
      Foliage.pile(this.c, this.random, 1.1, Foliage.MIXED, Plants.blob(EDGE + at[0], line(at[0]) + 4, at[1], at[2]));
    }
    for (int[] at : new int[][] {{164, 10, 1}, {182, 7, 0}, {362, 10, 0}, {420, 8, 0}}) {
      Props.pumpkin(this.c, EDGE + at[0], line(at[0]) + 6, at[1], at[2] == 1);
    }
    for (int i = 0; i < 90; i++) {
      int x = this.random.below(WIDTH);
      Foliage.scatter(this.c, this.random, 1, EDGE + x, line(x) - 1 + this.random.below(9), 1, 1);
    }
    return this;
  }

  /** Bare trees, boulders, and white crystals. */
  private SiteGrounds eclipse() {
    int[] stone = ramp("0e0e16 1c1c28 2c2c3c 424256 646480 9898b4");
    for (int[] at : new int[][] {{44, 36, 1}, {214, 34, -1}, {366, 37, 1}, {452, 30, -1}}) {
      SiteSeasons.bare(this.c, EDGE + at[0], line(at[0]) + 5, at[1], at[2]);
    }
    for (int[] at : new int[][] {{96, 30}, {112, 20}, {270, 32}, {288, 22}, {410, 26}}) {
      Scenery.crystals(this.c, EDGE + at[0], line(at[0]) + 4, at[1], ramp("44445e 74748e a8a8c4 dcdcf0 ffffff"));
    }
    for (int[] at : new int[][] {{150, 18, 16}, {174, 11, 9}, {320, 16, 14}, {430, 12, 10}}) {
      Scenery.rock(this.c, EDGE + at[0], line(at[0]) + 7, at[1], at[2], stone, null);
    }
    Props.rim(this.c, rgb("dcdcf4"), .5);
    for (int x : new int[] {74, 192, 344, 480 - 16}) {
      Props.lantern(this.c, EDGE + x, line(x) + 5, 27, ramp("06060a 1a1a24 34344a 5c5c78"), ramp("9c9cc0 dcdcf4 ffffff"));
    }
    int[] grass = ramp("14141d 20202c 30303f 48485c 8c8ca8");
    this.land(grass, 9, ramp("3c3c50 585872 8484a0"));
    this.grass(4, 10, grass);
    this.flowers(new String[] {"d8d8ec 7c7c98 ffffff"}, 12);
    return this;
  }

  /** The ground of the moon with a station, a rocket, and craters. */
  private SiteGrounds planets() {
    SiteSeasons.dome(this.c, EDGE + 70, line(70) + 4, 24);
    SiteSeasons.dome(this.c, EDGE + 110, line(110) + 4, 15);
    SiteSeasons.dome(this.c, EDGE + 374, line(374) + 4, 20);
    int[][] glow = {ramp("4c3c8c 7c68c0 b09ce8 dcd0ff ffffff"), ramp("3c5c9c 6490cc 98c4f0 d0ecff ffffff")};
    for (int[] at : new int[][] {{160, 30, 0}, {176, 20, 1}, {300, 32, 1}, {316, 22, 0}, {436, 28, 0}}) {
      Scenery.crystals(this.c, EDGE + at[0], line(at[0]) + 4, at[1], glow[at[2]]);
    }
    Props.rover(this.c, EDGE + 240, line(240) + 2);
    for (int[] at : new int[][] {{26, 13, 12}, {206, 18, 16}, {258, 12, 10}, {462, 14, 12}}) {
      Scenery.rock(this.c, EDGE + at[0], line(at[0]) + 7, at[1], at[2], ramp("3c4060 54587c 74789c 989cbc c0c4dc"), null);
    }
    this.land(ramp("747898 9094b4 b0b4d0 d0d4e8 f4f6ff"), 12, ramp("74789c 9094b4 b4b8d4"));
    for (int[] at : new int[][] {{44, 12}, {196, 16}, {340, 14}, {410, 11}}) {
      int y = line(at[0]) + 6;
      Shape.fill(this.c, Shape.ellipse(EDGE + at[0], y, at[1], 3), ramp("5c6084 787ca0"), (xx, yy) -> yy < y ? 0 : 1);
      this.c.rect(EDGE + at[0] - at[1] * 2 / 3, y + 3, at[1] * 4 / 3, 1, rgb("ffffff"));
    }
    for (int[] at : new int[][] {{40, 10}, {150, 14}, {210, 6}, {280, 18}, {420, 9}}) {
      Decoration.sparkle(this.c, EDGE + at[0], at[1], 3, rgb("ffffff"), rgb("c4ccff"));
    }
    return this;
  }

  /** Tall sunflowers behind a white fence. */
  private SiteGrounds sunflowers() {
    int[][] places = {{16, 28, 6}, {38, 37, 8}, {62, 30, 7}, {152, 31, 7}, {176, 37, 8}, {200, 28, 6}, {262, 35, 7}, {286, 28, 6}, {368, 33, 7}, {392, 38, 8}, {418, 30, 6}, {462, 34, 7}};
    for (int[] at : places) {
      Scenery.sunflower(this.c, EDGE + at[0], line(at[0]) + 4, at[1] - 4, 3);
      Blooms.sunflower(this.c, EDGE + at[0], line(at[0]) + 6 - at[1], at[2], at[0]);
    }
    Buildings.fence(this.c, EDGE + 84, EDGE + 140, x -> line(Math.floorMod(x - EDGE, WIDTH)) + 5, ramp("8c7454 bca47c ecdcb4"));
    Buildings.fence(this.c, EDGE + 306, EDGE + 354, x -> line(Math.floorMod(x - EDGE, WIDTH)) + 5, ramp("8c7454 bca47c ecdcb4"));
    Props.bale(this.c, EDGE + 106, line(106) + 6, 10);
    Props.bale(this.c, EDGE + 326, line(326) + 6, 11);
    Props.butterfly(this.c, EDGE + 116, 8, "34180a ff9c3c fff0c0 c8601c");
    Props.butterfly(this.c, EDGE + 228, 12, "1c2c5c 58a8f0 f0faff 3068b8");
    Props.butterfly(this.c, EDGE + 346, 6, "4c1440 f07cc0 fff0fa b84488");
    int[] green = ramp("2c5c1c 407828 5c9434 7cb044 a0c858");
    this.land(green, 9, ramp("7c5c3c 9c7c54 bc9c70"));
    this.grass(5, 12, green);
    this.flowers(new String[] {"ffffff d08a1c ffd85c", "ffd850 b8680c fff4b0"}, 16);
    return this;
  }

  /** Meadow with toy windmills. The wind blows over the grass. */
  private SiteGrounds wind() {
    int[][] wheels = {{66, 28, 9}, {90, 20, 7}, {232, 29, 9}, {258, 21, 7}, {384, 28, 9}, {408, 19, 6}};
    String[][] colors = {{"e85c5c", "ffd860"}, {"4c9ce0", "d4f4ff"}, {"8c5cc8", "ffa8d8"}};
    for (int i = 0; i < wheels.length; i++) {
      Props.pinwheel(this.c, EDGE + wheels[i][0], line(wheels[i][0]) + 4, wheels[i][1], wheels[i][2], colors[i % 3][0], colors[i % 3][1]);
    }
    int[] leaves = ramp("28643c 408c4c 64b064 94d484 c8f4b0");
    for (int[] at : new int[][] {{22, 28}, {150, 32}, {310, 30}, {460, 27}}) {
      Scenery.tree(this.c, this.random, EDGE + at[0], line(at[0]) + 4, at[1], ramp("4c3020 7c5434 ac8054"), leaves);
    }
    int[] grass = ramp("2c7448 44945c 68b474 98d490 ccf0b4");
    this.land(grass, 9, ramp("8098ac a4b8c8 c8d8e0"));
    this.grass(5, 11, grass);
    this.flowers(new String[] {"ffffff 7cc4e4 fff0a0", "c8ecfc 5cacd4 ffffff"}, 16);
    SiteSeasons.gust(this.c, EDGE + 170, 36, 44, 7, 0, true, 3.4);
    SiteSeasons.gust(this.c, EDGE + 334, 28, 38, 6, 0, false, 3);
    return this;
  }

  private void flowers(String[] colors, int count) {
    for (int i = 0; i < count; i++) {
      int x = i * WIDTH / count + this.random.below(16);
      this.c.stamp(Sprites.DAISY, key("wyY", List.of(colors).get(i % colors.length)), EDGE + x, line(x) - 6 + this.random.below(8));
    }
  }
}
