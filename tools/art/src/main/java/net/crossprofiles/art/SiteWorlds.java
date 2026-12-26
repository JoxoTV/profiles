package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** The landscapes of the frames that came later: desert, snow at night, sea, Nether, fireworks, and End. */
final class SiteWorlds extends Landscape {

  private SiteWorlds(String frame, Map<String, BufferedImage> all) {
    super(frame, all);
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    new SiteWorlds("desert", all).desert();
    new SiteWorlds("snow", all).north();
    new SiteWorlds("ocean", all).ocean();
    new SiteWorlds("nether", all).nether();
    new SiteWorlds("fireworks", all).festival();
    new SiteWorlds("the-end", all).end();
    return all;
  }

  // --- landscapes ---

  /** City at an oasis in the evening: domes and towers with warm light, palms at the water, and red canyons behind them. */
  private void desert() {
    this.sky("34407c 5c4c90 945894 cc6c84 f08c6c fcb474 ffe0a0", false);
    this.sun("ff9440 ffcc70 fff6d4");
    this.clouds("94506c c46c74 ec9478 fcc08c ffe4b4");
    int haze = rgb("f8b47c");
    Canvas far = canvas();
    for (int[] at : new int[][] {{60, 92, 54}, {240, 124, 26}, {420, 84, 40}, {600, 116, 60}, {800, 88, 34}, {910, 128, 30}}) {
      Monuments.mesa(far, EDGE + at[0], at[1], at[2], 250, ramp("7c3854 984858 b85c5c d87c68 f0a078"), haze, .3);
    }
    for (int[] at : new int[][] {{150, 150, 60}, {330, 160, 46}, {520, 146, 40}, {720, 154, 58}}) {
      Monuments.mesa(far, EDGE + at[0], at[1], at[2], 260, ramp("6c2c38 8c3c38 b05440 d47448 f49c5c"), haze, .1);
    }
    this.save("far", far);

    int[] sand = ramp("a05c30 bc743c d49048 ecb05c fccc7c ffe8a8");
    int[] wall = ramp("7c4824 a46830 c88c44 e8b464 fcd894 fff2c4");
    int[] tiles = ramp("0c4858 187484 2ca4a4 6cd4c0 c0f8e0");
    int[] scrub = ramp("2c5420 44782c 6ca038 a0c84c d8ec80");
    Canvas middle = canvas();
    Line back = waves(188, 10, 2, .5, 6, 3);
    this.hill(middle, back, ramp("a86038 c07844 d89450 ecb064 fcc87c ffe0a0"), .15, false);
    for (int[] at : new int[][] {{30, 34, 1}, {58, 44, -1}, {610, 38, 1}, {850, 46, 1}, {884, 34, -1}, {930, 40, 1}}) {
      Monuments.palm(middle, EDGE + at[0], back.at(at[0]) + 3, at[1], at[2]);
    }
    Line front = waves(214, 9, 2, 2.4, 5, 5);
    String[] cloths = {"c83c3c", "2c8ca0", "e89028", "8c4cac"};
    int[][] houses = {{130, 34, 34}, {166, 28, 26}, {196, 36, 40}, {338, 34, 30}, {374, 40, 42}, {416, 30, 28}, {448, 34, 34}, {500, 36, 28}};
    for (int i = 0; i < houses.length; i++) {
      Monuments.clayHouse(middle, EDGE + houses[i][0], front.at(houses[i][0] + 16) + 4, houses[i][1], houses[i][2], wall, cloths[i % 4]);
    }
    Monuments.palace(middle, EDGE + 288, front.at(288) + 4, wall, tiles);
    this.hill(middle, front, sand, 0, false);
    this.pond(middle, 700, 236, 118);
    for (int[] at : new int[][] {{588, 62, 1}, {612, 46, -1}, {806, 70, -1}, {828, 50, 1}, {776, 42, 1}, {104, 56, 1}, {240, 44, -1}, {326, 48, 1}, {478, 58, -1}, {540, 48, 1}}) {
      Monuments.palm(middle, EDGE + at[0], front.at(at[0]) + 7, at[1], at[2]);
    }
    Monuments.tent(middle, EDGE + 872, front.at(872) + 8, 24, 34, "c83c3c");
    Monuments.tent(middle, EDGE + 922, front.at(922) + 8, 19, 27, "2c8ca0");
    this.bushes(middle, front, new int[] {92, 226, 354, 492, 570, 846, 948}, 9, scrub);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(264, 10, 2, 1.1, 5, 5);
    for (int[] at : new int[][] {{66, 132, 1}, {104, 90, -1}, {676, 140, -1}, {722, 96, 1}}) {
      Monuments.palm(near, EDGE + at[0], line.at(at[0]) + 6, at[1], at[2]);
    }
    int[] rock = ramp("6c3420 944c2c bc6c3c dc9454 f4bc7c");
    for (int[] at : new int[][] {{190, 28, 30}, {232, 17, 16}, {560, 24, 24}, {900, 30, 34}, {940, 18, 18}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], rock, null);
    }
    this.hill(near, line, ramp("8c4c28 a86434 c48044 dc9c54 f0bc70 fcdc9c"), 0, false);
    this.bushes(near, line, new int[] {30, 130, 270, 380, 460, 620, 650, 750, 800, 870}, 15, scrub);
    for (int part = 0; part < WIDTH; part += 48) {
      Plants.grass(near, this.random, EDGE + part, EDGE + part + 40, line.at(part + 20) + 12, 6, 14, scrub);
    }
    for (int[] at : new int[][] {{150, 22}, {330, 40}, {372, 24}, {500, 34}, {600, 20}, {780, 30}, {846, 42}}) {
      DesertTheme.agave(near, EDGE + at[0], line.at(at[0]) + 12, at[1], at[1] > 28);
    }
    for (int[] at : new int[][] {{296, 22}, {312, 15}, {440, 18}, {536, 24}, {556, 16}, {820, 18}}) {
      DesertTheme.jar(near, EDGE + at[0], line.at(at[0]) + 13, at[1]);
    }
    this.save("near", near);
  }

  /** Small lake with a green shore. */
  private void pond(Canvas c, int x, int y, int half) {
    int[] water = ramp("1c7c94 34a4b0 5cc8c4 98e8d8 e0fff4");
    int[] green = ramp("4c7424 74982c a0bc44 ccd870");
    for (int dy = -half / 5; dy <= half / 5; dy++) {
      for (int dx = -half; dx <= half; dx++) {
        double far = Math.pow((double) dx / half, 2) + Math.pow(dy * 5.0 / half, 2) + (Noise.line(dx / 7.0 + dy * .4) - .5) * .16;
        if (far < 1) {
          double wave = noise.at(x + dx, y + dy, 24, 2) * .6 + noise.at(x + dx, y + dy, 6, 1) * .4;
          c.px(EDGE + x + dx, y + dy, far > .88 ? green[dy < 0 ? 1 : 3] : far > .8 ? water[4] : tone(water, wave * 5.6 - .6));
        }
      }
    }
    for (int i = 0; i < 26; i++) {
      double angle = i * Math.TAU / 26;
      int px = (int) Math.round(EDGE + x + Math.cos(angle) * half * .97);
      int py = (int) Math.round(y + Math.sin(angle) * half / 5.0);
      Plants.grass(c, this.random, px - 5, px + 6, py + 2, 4, 9, green);
    }
  }

  /** Lines that the water has drawn into the sand. */
  private void ripples(Canvas c, Line line, int[] tones, int depth) {
    for (int row = 0; row < 6; row++) {
      for (int x = 0; x < WIDTH; x++) {
        double part = (double) x / WIDTH * Math.TAU;
        int y = line.at(x) + 8 + row * depth / 5 + (int) Math.round(Math.sin(part * (9 + row * 2) + row) * 2.4);
        if (this.noise.at(x, row * 9, 60, 8) > .48) {
          c.px(EDGE + x, y, tones[tones.length - 1]);
          c.px(EDGE + x, y + 1, tones[1]);
        }
      }
    }
  }

  /** Huts and an igloo at a frozen lake, under northern lights. */
  private void north() {
    this.sky("0c1838 122450 1c3868 2c5080 44709c 6c98b8 a4c8d8", true);
    this.moon("8494c0 b0bcdc d4dcf2 eef2fd ffffff", "6c84b8");
    this.clouds("2c4470 3c5888 54749c 7898b8 a4bfd4");
    int haze = rgb("7ca6c2");
    int[] rock = ramp("1c2c50 28406c 3c5c88 5478a0 7898b8");
    int[] snow = ramp("5c84b4 88accc b8d4e8 e4f2fa");
    Canvas far = canvas();
    this.range(far, new int[][] {{100, 90, 190}, {380, 74, 210}, {650, 96, 180}, {890, 80, 200}}, rock, snow, 70, haze, .35);
    this.range(far, new int[][] {{240, 40, 230}, {520, 60, 200}, {780, 34, 240}}, rock, snow, 104, haze, 0);
    this.save("far", far);

    int[] ground = ramp("44689c 5c84b4 7ca4cc a0c4e0 c4e0f0 e4f4fc");
    int[] white = ramp("6c94c4 a4c4e4 d8ecf8 ffffff");
    int[] dark = ramp("0c2430 143844 20505c 346c74");
    Canvas middle = canvas();
    Line back = waves(176, 12, 2, .7, 6, 5);
    this.hill(middle, back, ground, .25, false);
    this.forest(middle, back, 44, 24, 46, ramp("244c64 346078 4c7c90 6c9cac"), ramp("88acd0 b8d4e8 dcecf6"));
    Line front = waves(208, 10, 2, 2.2, 5, 5);
    this.hill(middle, front, ground, 0, false);
    this.frozen(middle, 610, 238, 130);
    Buildings.Style wood = new Buildings.Style(ramp("4c2c28 683c34 885444"), ramp("38241c 543828 74503a 98704e"), white, true);
    Buildings.smoke(middle, EDGE + 262, front.at(250) - 54, ramp("6c8cb0 94b0cc"));
    Buildings.house(middle, EDGE + 226, front.at(250) + 3, 48, 22, wood);
    Buildings.house(middle, EDGE + 306, front.at(326) + 3, 40, 18, wood);
    Buildings.house(middle, EDGE + 800, front.at(820) + 3, 44, 20, wood);
    Monuments.igloo(middle, EDGE + 420, front.at(420) + 6, 24);
    Monuments.igloo(middle, EDGE + 476, front.at(476) + 5, 15);
    int[] iron = ramp("10141c 242c3c 3c4860 6c7c98 a4b4cc");
    int[] light = ramp("7c4c1c f8a838 ffd868 fffbe0");
    for (int x : new int[] {210, 290, 372, 778, 862}) {
      Monuments.lampPost(middle, EDGE + x, front.at(x) + 5, 24, iron, light);
    }
    this.firs(middle, front, new int[][] {{30, 62}, {62, 46}, {140, 58}, {168, 40}, {540, 44}, {722, 54}, {752, 40}, {900, 64}, {934, 48}}, dark, white);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(262, 10, 2, .4, 4, 5);
    this.firs(near, line, new int[][] {{40, 122}, {88, 90}, {130, 62}, {520, 96}, {560, 128}, {606, 80}, {868, 110}, {914, 76}}, ramp("081c28 102c38 1c444c 306064"), white);
    this.hill(near, line, ground, 0, false);
    for (int[] at : new int[][] {{210, 22, 18}, {244, 13, 10}, {400, 26, 22}, {700, 20, 16}, {736, 13, 10}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 6, at[1], at[2], ramp("243c60 3c5880 5c7ca4 84a4c4"), white);
    }
    for (int x : new int[] {310, 466, 790}) {
      near.stamp(SnowTheme.SNOWMAN, key("kdDrRWwob", "1c1c2c 2c2c3c 4c4c60 b82828 e85848 ffffff c4d8f0 f88c28 5c3c20"), EDGE + x, line.at(x + 6) - 12);
      Monuments.lampPost(near, EDGE + x + 26, line.at(x + 26) + 4, 36, iron, light);
    }
    this.save("near", near);
  }

  /** Lake of ice with cracks and a snowy edge. */
  private void frozen(Canvas c, int x, int y, int half) {
    int[] ice = ramp("3c74a4 5c9cc4 88c4dc bce4f0 f0ffff");
    for (int dy = -half / 5; dy <= half / 5; dy++) {
      for (int dx = -half; dx <= half; dx++) {
        double far = Math.pow((double) dx / half, 2) + Math.pow(dy * 5.0 / half, 2) + (Noise.line(dx / 8.0 + dy * .3) - .5) * .14;
        if (far < 1) {
          double crack = Math.abs(Noise.line(dx / 13.0 + dy / 4.0) - .5);
          double shine = Noise.line((dx - dy * 3) / 17.0 + 40);
          c.px(EDGE + x + dx, y + dy, far > .9 ? rgb("e4f4fc") : crack < .025 ? ice[4] : tone(ice, shine * 3.6 + .4));
        }
      }
    }
  }

  /** Sunken temple and an old wreck between corals and high kelp. */
  private void ocean() {
    this.sky("c0f8f0 84e4e4 50c4d4 2ca0c0 1c7ca8 185c90 144478", false);
    this.sun("b8f4f0 e0fcf8 ffffff");
    this.fishes();
    int haze = rgb("1c6c9c");
    Canvas far = canvas();
    int[] deep = ramp("164c7c 1c5c8c 266c9c 347eac 4694bc");
    this.range(far, new int[][] {{110, 120, 180}, {360, 104, 190}, {620, 126, 170}, {870, 110, 190}}, deep, null, 0, haze, .3);
    for (int i = 0; i < 26; i++) {
      int x = i * 37 + this.random.below(18);
      Reef.blades(far, EDGE + x, 330, 90 + this.random.below(90), Reef.WEED, .05, -.05);
    }
    this.tint(far, rgb("1c6090"), .62);
    this.save("far", far);

    int[] sand = ramp("2c7484 4c9498 78b4a8 a8d0b8 cce4c4 ecf6d8");
    int[] ruin = ramp("0c3438 1c5454 347874 589c90 8cc8b4 c4ecd4");
    Canvas middle = canvas();
    Line back = waves(196, 12, 2, 1.1, 6, 4);
    this.hill(middle, back, ramp("246c84 348094 4c98a4 6cb0b0 90c8bc b4dcc8"), .1, false);
    Line front = waves(222, 11, 2, .3, 5, 5);
    for (int[] at : new int[][] {{200, 74, 6}, {236, 78, 6}, {272, 76, 6}, {308, 42, 6}, {344, 76, 6}, {390, 30, 6}}) {
      Monuments.column(middle, EDGE + at[0], front.at(at[0]) + 8, at[1], at[2], ruin, at[1] < 60);
    }
    for (int x = 188; x < 288; x++) {
      for (int row = 0; row < 10; row++) {
        middle.px(EDGE + x, front.at(236) - 78 + row, tone(ruin, 3.2 - row * .22 + (x % 12 == 0 || row == 9 ? -1.4 : 0) + (Noise.line(x / 5.0 + row) - .5) * 1.4));
      }
    }
    for (int row = 0; row < 22; row++) {
      middle.rect(EDGE + 236 - row * 2, front.at(236) - 100 + row, row * 4 + 4, 1, tone(ruin, 3 + (Noise.line(row * .7) - .5) * 1.6 - (row == 21 ? 1 : 0)));
    }
    middle.notched(EDGE + 230, front.at(236) - 92, 15, 10, 3, rgb("c8f8e8"));
    Monuments.wreck(middle, EDGE + 640, front.at(640) + 6, 70);
    this.hill(middle, front, sand, 0, false);
    for (int[] at : new int[][] {{40, 110}, {58, 86}, {78, 124}, {440, 100}, {460, 130}, {482, 92}, {780, 116}, {800, 88}, {900, 104}}) {
      Reef.blades(middle, EDGE + at[0], front.at(at[0]) + 6, at[1], Reef.WEED, .05, -.06, .02);
    }
    int[][][] corals = {{{110, 34}, {420, 28}, {520, 36}, {736, 30}, {856, 36}}, {{140, 26}, {180, 20}, {546, 24}, {760, 22}, {930, 28}}};
    for (int kind = 0; kind < 2; kind++) {
      for (int[] at : corals[kind]) {
        this.coral(middle, EDGE + at[0], front.at(at[0]) + 6, at[1], at[0] / 10 + kind);
      }
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(266, 9, 2, 2, 4, 5);
    for (int[] at : new int[][] {{30, 190}, {54, 150}, {84, 206}, {590, 170}, {616, 214}, {644, 160}, {880, 186}}) {
      Reef.blades(near, EDGE + at[0], line.at(at[0]) + 8, at[1], Reef.WEED, .05, -.06, .02);
    }
    int[] stone = ramp("1c3c48 2c5860 447878 689c94 98c4b0");
    int[] weed = ramp("1c4c34 2c7048 48985c 80c878 b4e49c");
    for (int[] at : new int[][] {{150, 34, 44}, {200, 22, 24}, {420, 30, 36}, {720, 38, 50}, {772, 24, 26}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], stone, weed);
    }
    this.hill(near, line, ramp("8c7c50 a89460 c4b078 dccc94 f0e4b4 fcf8d4"), 0, false);
    this.ripples(near, line, ramp("8c7c50 a89460 c4b078 dccc94 f0e4b4 fcf8d4"), 40);
    for (int[] at : new int[][] {{120, 50, 0}, {240, 62, 1}, {290, 40, 3}, {360, 54, 2}, {470, 66, 4}, {520, 44, 0}, {680, 58, 3}, {820, 64, 2}, {930, 48, 1}}) {
      this.coral(near, EDGE + at[0], line.at(at[0]) + 12, at[1], at[2]);
    }
    Map<Character, Integer> star = key("kOoy", "5c1c10 ff8c5c d8542c ffd8a8");
    for (int x : new int[] {66, 330, 570, 860}) {
      near.stamp(OceanTheme.STARFISH, star, EDGE + x, line.at(x) + 14);
    }
    this.save("near", near);
  }

  /** One of four kinds of coral in one of five colors. */
  private void coral(Canvas c, int x, int ground, int size, int kind) {
    int[] tones = new int[][] {Reef.PINK, Reef.ORANGE, Reef.VIOLET, Reef.GOLD, Reef.BLUE}[kind % 5];
    switch (kind % 4) {
      case 0 -> Reef.fan(c, x, ground, size, kind % 2 == 0 ? 1 : -1, tones);
      case 1 -> Reef.tubes(c, x, ground, size * 3 / 4, tones);
      case 2 -> Reef.brain(c, x, ground, size * 2 / 5, tones);
      default -> Reef.arms(c, x, ground, size * 4 / 5, tones);
    }
  }

  /** Swarms of small fish swim where the other landscapes have clouds. */
  private void fishes() {
    String[] colors = {"3a1408 ff9438 d85c14 fff4e8", "0c2440 58b4f8 2c78cc ffe458", "3c2408 ffe058 dc9c1c ffffff", "4c1040 f07cc4 b83c8c ffe4f4"};
    int[][][] swarms = {{{6, 20, 0}, {26, 8, 0}, {30, 28, 0}, {50, 16, 0}, {54, 38, 0}, {74, 6, 0}, {78, 26, 0}, {98, 16, 0}, {102, 36, 0}}, {{4, 6, 1}, {24, 18, 1}, {8, 28, 1}, {44, 4, 1}, {48, 26, 2}, {60, 14, 1}}};
    int[][] sizes = {{124, 52}, {78, 38}};
    for (int i = 0; i < 2; i++) {
      Canvas c = new Canvas(sizes[i][0], sizes[i][1]);
      for (int[] fish : swarms[i]) {
        c.stamp(OceanTheme.FISH, key("kOoW", colors[(fish[2] + i) % colors.length]), fish[0], fish[1], true);
      }
      this.all.put((i == 0 ? "cloud-wide-" : "cloud-small-") + this.frame, c.image());
    }
  }

  /** Colors everything a little, as if it were far away in the water. */
  private void tint(Canvas c, int color, double part) {
    BufferedImage image = c.image();
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (c.filled(x, y)) {
          c.px(x, y, mix(image.getRGB(x, y) & 0xFFFFFF, color, part));
        }
      }
    }
  }

  /** Fortress over a sea of lava, with falls of fire and forests of huge fungi. */
  private void nether() {
    this.sky("1c0408 2c080c 480c10 6c1414 94241a c04424 ec7830", false);
    this.sun("c03c14 f0882c ffd060");
    this.clouds("2c0c10 40141a 582028 743038 904450");
    Canvas ghasts = new Canvas(78, 38);
    Map<Character, Integer> white = key("kWwgdr", "3a3440 f4f0f0 d8d0d8 a89cac 8c8090 d87070");
    ghasts.stamp(NetherTheme.GHAST, white, 6, 14);
    ghasts.stamp(NetherTheme.GHAST, white, 48, 4, true);
    this.all.put("cloud-small-" + this.frame, ghasts.image());
    int[] fire = ramp("a82404 dc4c10 f88424 ffc040 fff0a0");
    int haze = rgb("b84824");
    Canvas far = canvas();
    int[] rack = ramp("2c0a10 401018 581a20 74282c 903c38");
    this.range(far, new int[][] {{90, 70, 170}, {340, 92, 150}, {600, 60, 180}, {840, 84, 170}}, rack, null, 0, haze, .25);
    for (int[] at : new int[][] {{84, 96, 8}, {350, 112, 6}, {590, 88, 10}, {846, 106, 7}}) {
      this.fall(far, EDGE + at[0], at[1], at[2], fire);
    }
    this.save("far", far);

    int[] brick = ramp("120608 200c10 321418 482024 643034 844848");
    int[] crimson = NetherTheme.WART;
    int[] teal = ramp("083434 0c5c58 14847c 34b4a4 80e4cc");
    int[] wood = ramp("3c1428 6c2c4c a0547c");
    int[] pale = ramp("0c2c34 1c5c5c 40988c");
    int[] basalt = ramp("1a1216 261a20 34242c 463440 5c4654 786070");
    Canvas middle = canvas();
    this.water(middle, 212, ramp("a82404 d4480c f07818 fca434 ffd060 fff0a0"));
    Monuments.fortress(middle, EDGE + 420, 122, 330, brick);
    for (int[] at : new int[][] {{120, 214, 120}, {330, 220, 60}, {870, 214, 100}}) {
      this.island(middle, at[0], at[1], at[2], basalt, at[0] == 870 ? teal : crimson);
    }
    for (int[] at : new int[][] {{50, 58}, {92, 80}, {146, 66}, {192, 50}, {330, 54}}) {
      Monuments.fungus(middle, this.random, EDGE + at[0], 210, at[1], crimson, wood);
    }
    for (int[] at : new int[][] {{810, 56}, {858, 82}, {910, 62}}) {
      Monuments.fungus(middle, this.random, EDGE + at[0], 210, at[1], teal, pale);
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(262, 11, 2, .9, 5, 5);
    Monuments.fungus(near, this.random, EDGE + 90, line.at(90) + 4, 132, crimson, wood);
    Monuments.fungus(near, this.random, EDGE + 700, line.at(700) + 4, 120, teal, pale);
    int[] column = ramp("141016 2a232d 3d3442 554a5b 7d7086");
    Map<Character, Integer> flame = key("royW", "d8380c f87c18 ffc83c fff8c8");
    for (int[] at : new int[][] {{250, 60}, {264, 44}, {278, 74}, {292, 36}, {470, 48}, {484, 70}, {498, 40}, {850, 66}, {864, 46}, {878, 56}}) {
      Materials.beamDown(near, this.random, EDGE + at[0], line.at(at[0]) - at[1], 14, at[1] + 20, column);
      near.rect(EDGE + at[0], line.at(at[0]) - at[1], 14, 2, column[4]);
      if (at[1] > 44) {
        near.stamp(NetherTheme.FLAME, flame, EDGE + at[0] + 2, line.at(at[0]) - at[1] - 13, at[0] % 4 == 0);
      }
    }
    this.hill(near, line, basalt, 0, false);
    this.stream(near, line, 380, 60, fire, ramp("1a1216 8c1c04"));
    this.stream(near, line, 600, 40, fire, ramp("1a1216 8c1c04"));
    this.bushes(near, line, new int[] {30, 150, 200, 330, 540}, 14, crimson);
    this.bushes(near, line, new int[] {660, 760, 930}, 14, teal);
    this.save("near", near);
  }

  /** Flat island of dark stone with a colored carpet on it. */
  private void island(Canvas c, int x, int y, int half, int[] stone, int[] carpet) {
    for (int dx = -half; dx <= half; dx++) {
      double round = Math.sqrt(1 - Math.pow((double) dx / (half + 1), 2));
      int top = y - (int) Math.round(8 * round + Noise.line(x + dx / 9.0) * 3 * round);
      int end = y + (int) Math.round(16 * round + this.noise.at(x + dx, 0, 8, 1) * 4);
      for (int yy = top; yy < end; yy++) {
        boolean cover = yy < top + 5 + Noise.line(dx / 3.0 + 9) * 5;
        double light = 3 - (yy - top) * .1 + (Noise.line(x + dx * .6 + yy * .9) - .5) * 2;
        c.px(EDGE + x + dx, yy, cover ? tone(carpet, yy == top ? 4 : light - .4) : tone(stone, light));
      }
      c.rect(EDGE + x + dx, end, 1, 2, rgb("fff0a0"));
    }
  }

  /** City at a river on New Year's Eve. Fireworks burst over its lights and shine on the water. */
  private void festival() {
    this.sky("06061c 0c0c2c 14143e 201c54 342866 503470 74406c", true);
    this.moon("7c84c0 a8b0dc ccd4f4 e8ecfe ffffff", "5058a0");
    this.clouds("14142c 1e1e3e 2c2a54 403a6c 5c5088");
    int[] back = ramp("16143a 1e1c4a 28265c 34306e 443c80");
    Canvas far = canvas();
    Object[][] bursts = {{96, 60, 38, Burst.Kind.FLOWER, Burst.RED, Burst.GOLD}, {206, 104, 26, Burst.Kind.RING, Burst.BLUE, Burst.PINK}, {318, 46, 34, Burst.Kind.WILLOW, Burst.GOLD, Burst.RED}, {430, 92, 28, Burst.Kind.FLOWER, Burst.GREEN, Burst.GOLD},
        {540, 52, 40, Burst.Kind.FLOWER, Burst.VIOLET, Burst.GREEN}, {650, 104, 26, Burst.Kind.RING, Burst.GOLD, Burst.RED}, {756, 54, 36, Burst.Kind.WILLOW, Burst.PINK, Burst.BLUE}, {872, 88, 32, Burst.Kind.FLOWER, Burst.BLUE, Burst.GOLD}};
    for (Object[] burst : bursts) {
      Burst.grand(far, EDGE + (Integer) burst[0], (Integer) burst[1], (Integer) burst[2], (Burst.Kind) burst[3], (int[]) burst[4], (int[]) burst[5], 0);
    }
    for (int x = 0; x < WIDTH; x += 30) {
      int width = 24 + this.random.below(12);
      Monuments.highHouse(far, EDGE + x, 236, width, 46 + this.random.below(58), back, "8c78b8", this.random.below(9) == 0 ? 2 : 0);
    }
    far.rect(EDGE, 236, WIDTH, HEIGHT - 236, back[0]);
    this.save("far", far);

    int[] house = ramp("0c0c24 16163a 222250 302e66 44407e");
    Canvas middle = canvas();
    for (int x = 4; x < WIDTH - 20; x += 40) {
      boolean gap = x > 330 && x < 610;
      if (!gap) {
        Monuments.highHouse(middle, EDGE + x, 222, 30 + this.random.below(10), 54 + this.random.below(66), house, this.random.chance(.7) ? "ffc85c" : "8cdcff", this.random.below(3));
      }
    }
    this.water(middle, 222, ramp("0a0c2c 12163e 1c2252 2a3068 40468a 6468b0"));
    this.reflections(middle, 224, bursts);
    Monuments.cityBridge(middle, EDGE + 300, 214, 350, 78, ramp("0c0c1c 24243c 3c3c5c 5c5c84 9494bc"));
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(268, 7, 2, .8, 3, 5);
    int[] leaves = ramp("0c1c24 143038 1e444c 2c5c5c 3c7870");
    for (int[] at : new int[][] {{70, 70}, {250, 60}, {520, 76}, {700, 58}, {900, 66}}) {
      Scenery.tree(near, this.random, EDGE + at[0], line.at(at[0]) + 4, at[1], ramp("1c1420 342634 503c48"), leaves);
    }
    int[] grass = ramp("101c2c 182a38 223c46 2e5054 40686a 588484");
    this.hill(near, line, grass, 0, true);
    int[] iron = ramp("0a0a14 1c1c2c 34344c 5c5c7c 8c8cac");
    int[] light = ramp("7c4c1c f8a838 ffd868 fffbe0");
    for (int x : new int[] {30, 150, 330, 430, 610, 800, 940}) {
      Monuments.lampPost(near, EDGE + x, line.at(x) + 4, 44, iron, light);
    }
    int[][] colors = {Burst.RED, Burst.BLUE, Burst.GOLD, Burst.GREEN, Burst.PINK, Burst.VIOLET};
    int[] places = {108, 200, 380, 470, 566, 660, 750, 850};
    for (int i = 0; i < places.length; i++) {
      int y = line.at(places[i]) + 12;
      if (i % 2 == 0) {
        for (int j = 0; j < 4; j++) {
          Burst.rocket(near, EDGE + places[i] + 5 + j * 8, y - 34 + j % 2 * 5, colors[(i + j) % 6], 16);
        }
        FireworksTheme.box(near, EDGE + places[i], y - 14, 36, 18, colors[i % 6]);
      } else {
        FireworksTheme.fountain(near, EDGE + places[i], y);
      }
    }
    this.save("near", near);
  }

  /** The bursts shine on the water below them, in stripes that the waves move apart. */
  private void reflections(Canvas c, int top, Object[][] bursts) {
    for (Object[] burst : bursts) {
      int x = (Integer) burst[0];
      int size = (Integer) burst[2];
      int[] tones = (int[]) burst[4];
      for (int y = top; y < HEIGHT; y += 1) {
        double fade = 1 - (double) (y - top) / (HEIGHT - top);
        double half = size * .7 * (.5 + fade * .6);
        for (int dx = (int) -half; dx <= half; dx++) {
          double wave = this.noise.at(x + dx, y * 3, 16, 4);
          double strong = (1 - Math.abs(dx) / half) * fade;
          if (wave > .74 - strong * .4) {
            int px = Math.floorMod(x + dx, WIDTH);
            c.px(EDGE + px, y, tones[strong > .6 && wave > .7 ? 2 : strong > .25 ? 1 : 0]);
          }
        }
      }
    }
  }

  /** Islands in the void with pillars of obsidian, a city of purpur, and chorus plants. */
  private void end() {
    this.sky("08060e 0e0a18 161024 201832 2c2244 3c3058 54446e", true);
    this.eclipse();
    this.clouds("1c1430 281e40 382c58 4c3e74 645494");
    int[] pale = ramp("44386c 584884 70609c 8c7cb4 ac9cd0");
    int[] stone = ramp("38344c 4a4460 5c5672 706a84 868098 a09aac");
    Canvas far = canvas();
    for (int[] at : new int[][] {{70, 116, 44}, {230, 80, 26}, {380, 134, 60}, {560, 70, 30}, {700, 120, 50}, {880, 90, 36}}) {
      Scenery.island(far, EDGE + at[0], at[1], at[2], pale, stone);
    }
    for (int[] at : new int[][] {{60, 114, 24}, {88, 116, 36}, {380, 132, 50}, {712, 118, 40}}) {
      Monuments.chorus(far, EDGE + at[0], at[1], at[2], at[0] % 20 == 0 ? 1 : -1);
    }
    this.cloudSea(far, 236, 34, ramp("3c3058 463a66 544674 665888 7c6ea0"));
    this.save("far", far);

    int[] bloom = ramp("3c2464 5c3890 8858c0 b484e8 e0bcff");
    int[] under = ramp("4c4634 6c6448 8c845c a8a074 c4bc8c dcd4a8");
    int[] brick = EndTheme.END_STONE;
    int[] purpur = ramp("2c1230 744478 a070a4 c494c6 ecc8ec");
    Canvas middle = canvas();
    for (int[] at : new int[][] {{140, 168, 110}, {420, 120, 46}, {640, 176, 130}, {880, 140, 60}, {300, 200, 40}}) {
      Scenery.island(middle, EDGE + at[0], at[1], at[2], bloom, under);
    }
    for (int[] at : new int[][] {{70, 9, 74}, {112, 11, 100}, {170, 10, 86}, {214, 8, 60}}) {
      Monuments.pillar(middle, EDGE + at[0], 164, at[1], at[2]);
    }
    Monuments.endTower(middle, EDGE + 600, 172, 14, 5, brick, purpur);
    Monuments.endTower(middle, EDGE + 650, 172, 10, 3, brick, purpur);
    Monuments.endTower(middle, EDGE + 880, 138, 11, 4, brick, purpur);
    for (int[] at : new int[][] {{710, 172, 62}, {740, 172, 44}, {548, 172, 50}, {420, 118, 54}, {300, 198, 40}, {910, 138, 36}}) {
      Monuments.chorus(middle, EDGE + at[0], at[1], at[2], at[0] % 20 == 0 ? 1 : -1);
    }
    for (int[] at : new int[][] {{182, 176, 7}, {676, 188, 8}, {404, 128, 5}, {900, 150, 6}}) {
      this.fall(middle, EDGE + at[0], at[1], at[2], ramp("5c2c94 8c50cc c088f4 e8c8ff ffffff"));
    }
    this.cloudSea(middle, 262, 40, ramp("241a3c 30244c 40325e 544476 6c5a92"));
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(264, 10, 2, 1.6, 5, 5);
    for (int[] at : new int[][] {{60, 120}, {120, 84}, {520, 110}, {570, 140}, {630, 90}, {900, 100}}) {
      Monuments.chorus(near, EDGE + at[0], line.at(at[0]) + 4, at[1], at[0] % 20 == 0 ? 1 : -1);
    }
    Monuments.pillar(near, EDGE + 330, line.at(330) + 8, 18, 104);
    Monuments.pillar(near, EDGE + 790, line.at(790) + 8, 15, 74);
    this.hill(near, line, ramp("2c1c4c 40286c 5c3c8c 7c58ac a07ccc c8a8ec"), 0, true);
    this.bushes(near, line, new int[] {24, 166, 280, 470, 670, 850, 940}, 13, bloom);
    this.flowers(near, line, 70, "ffd8ff c48cf4 fff4ff a0f0e0", "fff0a0");
    Map<Character, Integer> crystal = key("kPWpv", "2c0c3c f08cf4 ffffff b850d8 7c2ca4");
    for (int x : new int[] {204, 408, 446, 724, 872}) {
      near.stamp(EndTheme.CRYSTAL, crystal, EDGE + x, line.at(x + 6) - 7);
    }
    for (int[] at : new int[][] {{190, 24, 20}, {226, 14, 10}, {430, 20, 16}, {700, 26, 22}, {736, 15, 11}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], under, null);
    }
    this.save("near", near);
  }

  /** Black sun with a ring of violet light. */
  private void eclipse() {
    Canvas c = new Canvas(80, 80);
    int[] ring = ramp("4c2470 8c44b8 cc84ec f8dcff");
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double far = Math.hypot(x - 39.5, y - 39.5);
        double wild = Math.sin(Math.atan2(y - 39.5, x - 39.5) * 9) * 2.5;
        if (far < 19) {
          c.px(x, y, rgb(far < 16 ? "050308" : "140a1e"));
        } else if (far < 22) {
          c.px(x, y, ring[3]);
        } else if (far < 25) {
          c.px(x, y, ring[2]);
        } else if (far < 39 + wild && threshold(x, y) < (39 + wild - far) / 15) {
          c.px(x, y, ring[far < 30 ? 1 : 0]);
        }
      }
    }
    this.all.put("sun-" + this.frame, c.image());
  }

  @Override
  void paint(Canvas sky) {
    if (this.frame.equals("snow")) {
      Monuments.aurora(sky, "2c7c6c 40b48c 74e0a4 c4fcc8", 190, .4);
      Monuments.aurora(sky, "4c4c9c 7c6cc4 a894e0 dcc4f8", 118, 2.3);
    } else if (this.frame.equals("ocean")) {
      // Light falls into the water in broad beams.
      for (int y = 0; y < 330; y++) {
        for (int x = 0; x < sky.width; x++) {
          double beam = Math.sin((x + y / 2.0) * Math.PI / 4);
          if (beam > .5 && threshold(x, y) < .34 * (1 - y / 330.0)) {
            sky.px(x, y, rgb("d8fcf4"));
          }
        }
      }
    }
  }
}
