package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Frames around the boxes of the website. They are made of the same wood, stone, and steel as the frames of the addon. The
 * website cuts them into nine parts, so the parts between the corners repeat.
 */
final class SiteFrames {

  /** Room around the beams for what grows out of the frame. */
  static final int ROOM = 8;
  static final int BEAM = 8;
  private static final int CORNER_WIDTH = 60;
  private static final int CORNER_HEIGHT = 30;
  private static final int MIDDLE = 64;
  static final int WIDTH = CORNER_WIDTH * 2 + MIDDLE;
  static final int HEIGHT = CORNER_HEIGHT * 2 + MIDDLE;
  private static final int SMALL = 34;
  private static final int BOARD_WIDTH = 240;
  private static final int BOARD_HEIGHT = 120;

  /** What grows on a frame. The place is the corner, from the upper left one to the lower right one. */
  interface Growth {
    void draw(Canvas c, ArtRandom random, Side side);
  }

  /** One corner of a frame. A picture is drawn for the left side and turned around for the right one. */
  record Side(boolean right, boolean bottom) {
    int x(int fromEdge) {
      return this.right ? WIDTH - 1 - fromEdge : fromEdge;
    }

    /** Upper edge of the beam, or its lower edge at the bottom. */
    int y() {
      return this.bottom ? HEIGHT - ROOM - BEAM : ROOM;
    }
  }

  private static final Side TOP_LEFT = new Side(false, false);
  private static final Side TOP_RIGHT = new Side(true, false);
  private static final Side LOW_LEFT = new Side(false, true);
  private static final Side LOW_RIGHT = new Side(true, true);

  private SiteFrames() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    add(all, "default-gray", ramp("26262c 4a4a54 62626d 7c7c89 a4a4b2"), SiteFrames::snow, SiteFrames::snow, SiteFrames::icicles);
    add(all, "stone", StoneTheme.STONE, SiteFrames::moss, SiteFrames::pebbles, SiteFrames::moss);
    add(all, "honey-oak", HoneyTheme.WOOD, SiteFrames::drips, SiteFrames::flowers, SiteFrames::comb);
    add(all, "cherry-blossom", BlossomTheme.WOOD, SiteFrames::blossoms, SiteFrames::petals, SiteFrames::blossoms);
    add(all, "starry-sky", NightTheme.STEEL, SiteFrames::cloud, SiteFrames::stars, SiteFrames::moon);
    add(all, "mossy-forest", ForestTheme.BARK, SiteFrames::leaves, SiteFrames::mushrooms, SiteFrames::leaves);
    add(all, "desert", DesertTheme.SANDSTONE, SiteFrames::scrub, SiteFrames::agaves, SiteFrames::scrub);
    add(all, "snow", SnowTheme.SPRUCE, SiteFrames::snow, SiteFrames::snow, SiteFrames::icicles);
    add(all, "ocean", OceanTheme.PRISMARINE, SiteFrames::softCorals, SiteFrames::corals, SiteFrames::softCorals);
    add(all, "nether", NetherTheme.BLACKSTONE, SiteFrames::warts, SiteFrames::fungi, SiteFrames::lava);
    add(all, "fireworks", FireworksTheme.LACQUER, SiteFrames::launch, SiteFrames::flight, SiteFrames::sparks);
    add(all, "the-end", EndTheme.PURPUR, SiteFrames::bloom, SiteFrames::crystals, SiteFrames::bloom);
    add(all, "autumn", LeafTheme.WOOD, SeasonGrowths::leaves, SeasonGrowths::forest, SeasonGrowths::maples);
    add(all, "eclipse", EclipseTheme.IRON, SeasonGrowths::darkCloud, SeasonGrowths::whiteCrystals, SeasonGrowths::blackSun);
    add(all, "planets", PlanetTheme.SILVER, SeasonGrowths::planet, SeasonGrowths::moons, SeasonGrowths::mist);
    add(all, "sunflower", SunflowerTheme.FENCE, SeasonGrowths::sunflowers, SeasonGrowths::meadow, SeasonGrowths::sunflowers);
    add(all, "wind", WindTheme.MARBLE, SeasonGrowths::gusts, SeasonGrowths::whiteCloud, SeasonGrowths::breeze);
    return all;
  }

  /** Three frames that are grown over at other places, and a small plain one. */
  private static void add(Map<String, BufferedImage> all, String frame, int[] tones, Growth first, Growth second, Growth third) {
    ArtRandom random = new ArtRandom(ArtRandom.seed("frame " + frame));
    Side[][] places = {{TOP_LEFT, LOW_RIGHT}, {TOP_RIGHT, LOW_LEFT}, {TOP_RIGHT, LOW_RIGHT}};
    Growth[][] growths = {{first, second}, {first, second}, {third, second}};
    String[] names = {"a", "b", "c"};
    for (int i = 0; i < names.length; i++) {
      Canvas c = new Canvas(WIDTH, HEIGHT);
      beams(c, random, tones, ROOM, BEAM);
      if (frame.equals("fireworks")) {
        gild(c);
      }
      for (int place = 0; place < places[i].length; place++) {
        Canvas growth = new Canvas(WIDTH, HEIGHT);
        growths[i][place].draw(growth, random, places[i][place]);
        onlyCorners(growth);
        c.over(growth);
      }
      all.put("frame-" + names[i] + "-" + frame, ReadmePictures.scaled(c.image(), 2));
    }
    all.put("numbers-" + frame, numbers(tones));
    all.put("panel-" + frame, board(frame, false));
    all.put("paper-" + frame, board(frame, true));
    Canvas small = new Canvas(SMALL, SMALL);
    beams(small, random, tones, 1, 6);
    if (frame.equals("fireworks")) {
      lines(small, 2, 5);
    }
    all.put("beam-" + frame, ReadmePictures.scaled(small.image(), 2));
  }

  /** Golden lines along black beams, and a golden plate with a star on every corner. */
  private static void gild(Canvas c) {
    int[] gold = FireworksTheme.GOLD;
    lines(c, ROOM + 1, ROOM + BEAM - 2);
    for (int x : new int[] {ROOM - 1, WIDTH - ROOM - BEAM - 1}) {
      for (int y : new int[] {ROOM - 1, HEIGHT - ROOM - BEAM - 1}) {
        FrameParts.block(c, x, y, BEAM + 2, BEAM + 2, gold);
        c.rect(x + 4, y + 2, 2, 6, gold[4]);
        c.rect(x + 2, y + 4, 6, 2, gold[4]);
        c.rect(x + 4, y + 4, 2, 2, rgb("ffffff"));
      }
    }
  }

  /** One golden line near the outer edge of the beams, and one near the inner edge. */
  private static void lines(Canvas c, int outer, int inner) {
    int[] gold = FireworksTheme.GOLD;
    for (int inset : new int[] {outer, inner}) {
      int upper = gold[inset == outer ? 3 : 1];
      int lower = gold[inset == outer ? 1 : 2];
      c.rect(inset, inset, c.width - inset * 2, 1, upper);
      c.rect(inset, c.height - 1 - inset, c.width - inset * 2, 1, lower);
      c.rect(inset, inset, 1, c.height - inset * 2, upper);
      c.rect(c.width - 1 - inset, inset, 1, c.height - inset * 2, lower);
    }
  }

  // --- signs with numbers ---

  /** Every number is ten pixels high and eight pixels wide, so it stands exactly in the middle of its sign. */
  private static final List<String> NUMBERS = List.of("""
      ...WW...
      ..WWW...
      .WWWW...
      ...WW...
      ...WW...
      ...WW...
      ...WW...
      ...WW...
      .WWWWWW.
      .WWWWWW.
      """, """
      .WWWWWW.
      WWWWWWWW
      WW....WW
      ......WW
      .....WWW
      ...WWWW.
      ..WWW...
      .WWW....
      WWWWWWWW
      WWWWWWWW
      """, """
      .WWWWWW.
      WWWWWWWW
      WW....WW
      ......WW
      ...WWWW.
      ...WWWW.
      ......WW
      WW....WW
      WWWWWWWW
      .WWWWWW.
      """);
  private static final int SIGN = 28;

  /** Three signs of the same wood, stone, or steel side by side: a rim, a dark middle, and a golden number. */
  private static BufferedImage numbers(int[] tones) {
    Canvas c = new Canvas(SIGN * NUMBERS.size(), SIGN);
    for (int i = 0; i < NUMBERS.size(); i++) {
      int left = i * SIGN;
      c.notched(left, 0, SIGN, SIGN, 4, tones[0]);
      for (int y = 1; y < SIGN - 1; y++) {
        int inset = Math.max(1, 5 - Math.min(y, SIGN - 1 - y));
        for (int x = inset; x < SIGN - inset; x++) {
          int edge = Math.min(Math.min(x - inset, SIGN - 1 - inset - x), Math.min(y - 1, SIGN - 2 - y));
          boolean bright = x + y < SIGN - 1;
          int tone = edge == 0 ? bright ? 4 : 1 : edge == 1 ? bright ? 3 : 2 : edge == 2 ? bright ? 2 : 3 : 0;
          c.px(left + x, y, edge < 3 ? tones[tone] : Palette.mix(tones[0], tones[1], .25 + .5 * (SIGN - y) / SIGN));
        }
      }
      c.stamp(NUMBERS.get(i), Map.of('W', rgb("120c08")), left + 10, 10);
      c.stamp(NUMBERS.get(i), Map.of('W', rgb("ffd45c")), left + 10, 9);
      // Light on the upper edge of the number.
      String top = NUMBERS.get(i).lines().findFirst().orElse("");
      for (int x = 0; x < top.length(); x++) {
        if (top.charAt(x) == 'W') {
          c.px(left + 10 + x, 9, rgb("fff6cc"));
        }
      }
    }
    return ReadmePictures.scaled(c.image(), 2);
  }

  // --- what is inside of a frame ---

  /** The same planks, bricks, or soil as behind the card. The bright kind is for longer texts. */
  private static BufferedImage board(String frame, boolean bright) {
    ArtRandom random = new ArtRandom(ArtRandom.seed("board " + frame));
    Canvas c = new Canvas(BOARD_WIDTH, BOARD_HEIGHT);
    switch (frame) {
      case "default-gray" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("2c3240 3c4456 475166 525e76", "f2f6fc", bright), 12);
      case "stone" -> Materials.bricks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("26252d 3b3a45 484753 565461", "f4f6f0", bright), 20, 10);
      case "honey-oak" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("40200f 613419 734022 824b2a", "fff3d8", bright), 12);
      case "cherry-blossom" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("381826 54283a 623044 70394e", "fff2f5", bright), 12);
      case "desert" -> Materials.bricks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("4a3016 65441f 7a5529 946c38", "fff3d8", bright), 24, 12);
      case "snow" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("20140d 38241a 493122 5a3e2c", "f4f8fe", bright), 12);
      case "ocean" -> Materials.bricks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("0c2024 16363a 1e474a 2a5c5c", "eefaf6", bright), 24, 12);
      case "nether" -> Materials.bricks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("180a0d 2c1116 3c181d 502428", "fff2ec", bright), 16, 8);
      case "autumn" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("34170e 502616 6a3620 84482c", "fff4e4", bright), 12);
      case "sunflower" -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("342410 503a1c 6a502a 84683a", "fffbe0", bright), 12);
      case "eclipse" -> night(c, random, tones("0b0b11 12121a 1a1a25 242432", "f4f4fb", bright), bright);
      case "planets" -> night(c, random, tones("1a1d30 21253c 2a2f4a 343a5a", "f4f5fd", bright), bright);
      case "wind" -> Materials.bricks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("1c4c64 24586f 2d6680 387890", "f0fafd", bright), 24, 12);
      case "fireworks" -> night(c, random, tones("0e0a1c 141028 1c1636 261d46", "f6f2ff", bright), bright);
      case "the-end" -> night(c, random, tones("150c20 1c112b 241736 2e1e44", "f8f0ff", bright), bright);
      case "starry-sky" -> night(c, random, tones("171a4c 1c2058 232867 2b3076", "f0f2ff", bright), bright);
      default -> Materials.planks(c, random, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, tones("2c2012 463420 54402a 624c33", "f7f7e6", bright), 12);
    }
    return c.image();
  }

  private static int[] tones(String dark, String paper, boolean bright) {
    int[] tones = ramp(dark);
    for (int i = 0; bright && i < tones.length; i++) {
      tones[i] = Palette.mix(tones[i], rgb(paper), i == 0 ? .84 : .93);
    }
    return tones;
  }

  private static void night(Canvas c, ArtRandom random, int[] tones, boolean bright) {
    Noise noise = new Noise("night", BOARD_WIDTH);
    for (int y = 0; y < BOARD_HEIGHT; y++) {
      for (int x = 0; x < BOARD_WIDTH; x++) {
        // Soft spots would only disturb behind a dark text on a bright board.
        c.px(x, y, bright ? tones[2] : Scenery.tone(tones, noise.at(x, y % 120, 40, 24) * 3.4 + .3));
      }
    }
    int[] light = ramp(bright ? "c4ccf4 a8b4ec ffffff" : "4c549c 6a74bc a4acec");
    for (int i = 0; i < 44; i++) {
      c.px(random.below(BOARD_WIDTH), random.below(BOARD_HEIGHT), light[random.below(3)]);
    }
  }

  /** The parts between the corners repeat, so nothing may grow there. */
  private static void onlyCorners(Canvas c) {
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < WIDTH; x++) {
        if (y >= CORNER_HEIGHT && y < HEIGHT - CORNER_HEIGHT || x >= CORNER_WIDTH && x < WIDTH - CORNER_WIDTH) {
          c.clear(x, y);
        }
      }
    }
  }

  private static void beams(Canvas c, ArtRandom random, int[] tones, int room, int beam) {
    int width = c.width - room * 2;
    int height = c.height - room * 2;
    Materials.beamAcross(c, random, room, room, width, beam, tones);
    Materials.beamAcross(c, random, room, c.height - room - beam, width, beam, tones);
    Materials.beamDown(c, random, room, room + beam - 2, beam, height - beam * 2 + 4, tones);
    Materials.beamDown(c, random, c.width - room - beam, room + beam - 2, beam, height - beam * 2 + 4, tones);
    // The outer corners are a little round.
    for (int x : new int[] {room, c.width - room - 1}) {
      for (int y : new int[] {room, c.height - room - 1}) {
        c.clear(x, y);
      }
    }
    c.outline(tones[0]);
  }

  // --- growth ---

  private static void snow(Canvas c, ArtRandom random, Side side) {
    int[] snow = ramp("a9c0e6 d4e3f7 f2f8ff ffffff");
    if (side.bottom) {
      for (int i = 0; i < 26; i++) {
        double high = 5 * Math.sin(Math.min(1, (26 - i) / 18.0) * Math.PI / 2) + Noise.line(i / 4.0) * 2;
        for (int row = 0; row < high; row++) {
          c.px(side.x(ROOM + BEAM - 1 + i), side.y() - 1 - row, Scenery.tone(snow, 3.4 - (high - row > 2 ? 1.2 : 0) + Noise.line(i * .7) - .5));
        }
      }
      return;
    }
    for (int i = 0; i < 46; i++) {
      double soft = Math.min(1, Math.min(i + 3, 46 - i) / 9.0);
      int high = (int) Math.round((3 + Noise.line(i / 6.0 + 3) * 4) * soft);
      int low = (int) Math.round((2 + Noise.line(i / 3.0 + 20) * 6) * soft);
      for (int row = -high; row < low; row++) {
        c.px(side.x(ROOM - 2 + i), side.y() + row, Scenery.tone(snow, row == low - 1 ? 0 : row > low - 4 ? 1.4 : 2.4 + Noise.line(i * .5 + row) * .9));
      }
    }
  }

  private static void icicles(Canvas c, ArtRandom random, Side side) {
    int[] ice = ramp("6c9cd4 a4ccf0 dcf0ff ffffff");
    for (int i = 0; i < 7; i++) {
      int length = random.between(3, 8);
      for (int row = 0; row < length; row++) {
        int wide = row < length / 2 ? 1 : 0;
        c.px(side.x(ROOM + 6 + i * 6), side.y() + BEAM + row, ice[3]);
        c.px(side.x(ROOM + 6 + i * 6 + wide), side.y() + BEAM + row, ice[1]);
      }
    }
    snow(c, random, side);
  }

  private static void moss(Canvas c, ArtRandom random, Side side) {
    int[] tones = ramp("2f4428 48643a 688a4c 90ac64 b8cc88");
    int y = side.y();
    for (int i = 0; i < 6; i++) {
      Plants.vine(c, random, side.x(14 + i * 6), y + 6, random.between(4, 9), tones[0], tones, 1);
    }
    Plants.foliage(c, random, tones, 1.1, Plants.blob(side.x(13), y + 1, 9, 5), Plants.blob(side.x(26), y, 11, 4), Plants.blob(side.x(38), y + 1, 7, 3), Plants.blob(side.x(10), y + 7, 5, 5));
    c.stamp(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c"), side.x(24) - 3, y - 4);
  }

  private static void pebbles(Canvas c, ArtRandom random, Side side) {
    int[] stone = ramp("3a3d44 5c6068 80858c a8acb0");
    int y = side.y();
    for (int[] at : new int[][] {{22, 6, 4}, {31, 4, 3}, {38, 3, 2}}) {
      Shape pebble = Shape.ellipse(side.x(at[0]), y - at[2] + 1, at[1], at[2]);
      Decoration.outlined(c, rgb("24262c"), layer -> Shape.fill(layer, pebble, stone, (xx, yy) -> 1.9 - (yy - y + at[2]) * .3));
    }
    int from = Math.min(side.x(17), side.x(50));
    Plants.grass(c, random, from, from + 32, y, 3, 6, ramp("2f4428 48643a 688a4c 90ac64"));
  }

  private static void drips(Canvas c, ArtRandom random, Side side) {
    int[] honey = ramp("9c5006 d8840e f8b02c ffd45c fff4b8");
    int y = side.y();
    int[] lengths = {5, 9, 4, 12, 6, 3, 8, 4};
    for (int i = 0; i < 42; i++) {
      double place = i / 5.25;
      int drop = Math.min(7, (int) place);
      double inside = Math.abs(place - drop - .5) * 2;
      double soft = Math.min(1, Math.min(i + 2, 42 - i) / 5.0);
      int down = (int) Math.round((2 + lengths[drop] * Math.sqrt(Math.max(0, 1 - inside * inside * .9))) * soft);
      int x = side.x(ROOM + 1 + i);
      for (int row = -2; row < down; row++) {
        double light = row == down - 1 ? 0 : row == -2 ? 3.6 : inside > .72 ? 1 : inside < .3 && row > 0 && row < down - 3 ? 4 : 2.3;
        c.px(x, y + row, Scenery.tone(honey, light));
      }
    }
  }

  private static void flowers(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] meadow = ramp("38501c 527024 74922f 9cb844");
    Plants.foliage(c, random, meadow, 1.1, Plants.blob(side.x(12), y + 1, 9, 6), Plants.blob(side.x(24), y + 3, 8, 4));
    int from = Math.min(side.x(8), side.x(44));
    Plants.grass(c, random, from, from + 34, y + 4, 4, 8, meadow);
    Map<Character, Integer> golden = key("pPyY", "c0700c ffc83c 8a3c10 c86a20");
    c.stamp(Sprites.BIG_FLOWER, golden, side.x(12) - 4, y - 5);
    c.stamp(Sprites.DAISY, key("wyY", "fff2d4 d08a1c ffd85c"), side.x(24) - 3, y - 2);
    c.stamp(Sprites.DAISY, key("wyY", "fff2d4 d08a1c ffd85c"), side.x(35) - 3, y);
  }

  private static void comb(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] honey = ramp("8a4c08 e08c18 f8b42c ffd85c");
    for (int[] cell : new int[][] {{12, 0}, {21, 0}, {30, 0}, {16, 7}}) {
      Shape hexagon = Shape.ellipse(side.x(cell[0]), y + 2 + cell[1], 4.6, 4.2);
      Decoration.outlined(c, honey[0], layer -> Shape.fill(layer, hexagon, honey, (xx, yy) -> 2.4 - (yy - y - 2 - cell[1]) * .28));
    }
    c.stamp(Sprites.BEE, key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff"), side.x(46) - 6, y - 7);
  }

  private static void blossoms(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Plants.foliage(c, random, BlossomTheme.PINK, 1.15, Plants.blob(side.x(12), y + 2, 10, 7), Plants.blob(side.x(27), y, 10, 5), Plants.blob(side.x(41), y + 1, 8, 4), Plants.blob(side.x(9), y + 9, 6, 5));
    Map<Character, Integer> bloom = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    for (int[] at : new int[][] {{13, -3}, {26, -3}, {39, -2}, {10, 6}}) {
      c.stamp(Sprites.SAKURA, bloom, side.x(at[0]) - 3, y + at[1]);
    }
  }

  private static void petals(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Map<Character, Integer> bloom = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    Plants.foliage(c, random, BlossomTheme.PINK, 1.1, Plants.blob(side.x(13), y + 4, 9, 5));
    for (int[] at : new int[][] {{12, 0}, {23, 2}, {33, 1}, {44, 3}}) {
      c.stamp(at[0] % 2 == 0 ? Sprites.SAKURA : Sprites.SAKURA_SMALL, bloom, side.x(at[0]) - 3, y + at[1]);
    }
  }

  private static void cloud(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Canvas layer = new Canvas(WIDTH, HEIGHT);
    Scenery.cloud(layer, List.of(new double[] {side.x(11), y + 2, 5}, new double[] {side.x(20), y - 1, 7}, new double[] {side.x(32), y, 6.4}, new double[] {side.x(42), y + 3, 4.4}, new double[] {side.x(26), y + 4, 4}, new double[] {side.x(37), y + 4, 3.4}),
        ramp("7c86d8 a8b2f0 d4dafc ffffff"));
    layer.outline(NightTheme.STEEL[0]);
    c.over(layer);
  }

  private static void stars(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    for (int[] at : new int[][] {{14, 3, 3}, {28, 11, 2}, {40, 4, 2}}) {
      Decoration.sparkle(c, side.x(at[0]), y + at[1] - 2, at[2], rgb("ffffff"), rgb("ffe08a"));
    }
  }

  private static void moon(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Shape moon = Shape.ellipse(side.x(16), y + 1, 7.5, 7.5).without(Shape.ellipse(side.x(16) + 4, y - 2, 6.4, 6.4));
    Decoration.outlined(c, NightTheme.STEEL[0], layer -> Shape.fill(layer, moon, ramp("d8a040 f4d070 fff0b8 fffbe8"), (xx, yy) -> 1.9 - (xx - side.x(16)) * .15));
    Decoration.sparkle(c, side.x(32), y + 2, 2, rgb("ffffff"), rgb("ffe08a"));
  }

  private static void leaves(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] green = ramp("1f4a18 347024 549a30 84c444 b4e070");
    for (int i = 0; i < 6; i++) {
      Plants.vine(c, random, side.x(12 + i * 7), y + 6, random.between(4, 9), green[0], green, 1);
    }
    Plants.foliage(c, random, green, 1.15, Plants.blob(side.x(12), y + 2, 10, 7), Plants.blob(side.x(27), y, 11, 5), Plants.blob(side.x(43), y + 1, 9, 4), Plants.blob(side.x(8), y + 9, 5, 5));
    Map<Character, Integer> pink = key("pPwy", "d85888 f490b4 ffe0ec ffd050");
    c.stamp(Sprites.SAKURA, pink, side.x(14) - 3, y - 3);
    c.stamp(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c"), side.x(36) - 3, y - 3);
  }

  private static void mushrooms(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] green = ramp("1f4a18 347024 549a30 84c444");
    Map<Character, Integer> red = key("rRdwsS", "4a1512 d8543c 9c3028 fff0dc 7a5f46 ecd8b4");
    c.stamp(Sprites.MUSHROOM_SMALL, red, side.x(24) - 4, y - 5);
    c.stamp(Sprites.MUSHROOM_SMALL, red, side.x(34) - 4, y - 4, true);
    Plants.foliage(c, random, green, 1.1, Plants.blob(side.x(12), y + 3, 9, 6));
    int from = Math.min(side.x(8), side.x(46));
    Plants.grass(c, random, from, from + 36, y + 4, 3, 7, green);
  }

  private static void scrub(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] tones = ramp("4c5c14 6c801c 94a82c bccc48 e4ec84");
    for (int i = 0; i < 5; i++) {
      Plants.vine(c, random, side.x(12 + i * 7), y + 6, random.between(4, 9), tones[0], tones, 1);
    }
    Plants.foliage(c, random, tones, 1.1, Plants.blob(side.x(12), y + 2, 10, 6), Plants.blob(side.x(27), y, 11, 5), Plants.blob(side.x(41), y + 1, 8, 4));
    c.stamp(DesertTheme.BLOSSOM, key("pPwyY", "b82c64 f46c9c ffc4d8 e8a014 ffe468"), side.x(14) - 4, y - 4);
    c.stamp(DesertTheme.BLOSSOM, key("pPwyY", "c84c10 ff9c3c ffdca0 b85c10 fff0a0"), side.x(34) - 4, y - 5);
  }

  private static void agaves(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    DesertTheme.agave(c, side.x(17), y + 6, 13, false);
    DesertTheme.jar(c, side.x(36), y + 3, 12);
    DesertTheme.jar(c, side.x(47), y + 3, 8);
  }

  private static void softCorals(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] weed = ramp("0c3c3c 14605c 249080 50c49c a4f0c0");
    for (int i = 0; i < 5; i++) {
      Plants.vine(c, random, side.x(18 + i * 7), y + 6, random.between(4, 9), weed[1], weed, 1);
    }
    Plants.foliage(c, random, weed, 1.1, Plants.blob(side.x(34), y, 14, 5), Plants.blob(side.x(47), y + 1, 6, 3));
    Plants.foliage(c, random, side.right ? ramp("8c2c08 c8501c f47c34 ffac60 ffdcac") : ramp("7c1c50 b83878 e8649c ff9cc0 ffd4e4"), 1.15, Plants.blob(side.x(13), y + 2, 10, 7), Plants.blob(side.x(9), y + 10, 5, 6), Plants.blob(side.x(24), y, 7, 4));
  }

  private static void corals(Canvas c, ArtRandom random, Side side) {
    int y = side.y() + 3;
    Reef.tubes(c, side.x(14), y, 16, side.right ? Reef.ORANGE : Reef.GOLD);
    Reef.brain(c, side.x(32), y, 8, side.right ? Reef.VIOLET : Reef.PINK);
    Reef.arms(c, side.x(48), y, 12, Reef.BLUE);
  }

  private static void warts(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    for (int i = 0; i < 6; i++) {
      Plants.vine(c, random, side.x(10 + i * 7), y + 6, random.between(5, 11), NetherTheme.WART[1], NetherTheme.WART, 1);
    }
    Plants.foliage(c, random, NetherTheme.WART, 1.15, Plants.blob(side.x(12), y + 2, 10, 7), Plants.blob(side.x(27), y, 11, 5), Plants.blob(side.x(42), y + 1, 8, 4));
    for (int[] at : new int[][] {{13, -3}, {29, -3}, {43, -1}}) {
      c.stamp(NetherTheme.LIGHT, key("oyYW", "c04c14 f89830 ffd060 fffbe0"), side.x(at[0]) - 3, y + at[1]);
    }
  }

  private static void fungi(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    c.stamp(NetherTheme.FLAME, key("royW", "d8380c f87c18 ffc83c fff8c8"), side.x(30) - 5, y - 10);
    c.stamp(NetherTheme.FUNGUS, key("kRrodsS", "2c0810 dc4438 a8242c ffc050 6c101c b89080 f0d4bc"), side.x(16) - 6, y - 9);
    c.stamp(NetherTheme.FUNGUS, key("kRrodsS", "06242c 30b0a0 14807c ffc050 0c5458 7c5c8c b894c4"), side.x(45) - 6, y - 9);
  }

  private static void lava(Canvas c, ArtRandom random, Side side) {
    FrameParts.drips(c, NetherTheme.LAVA, Math.min(side.x(8), side.x(47)), side.y(), 5, 10, 4, 12, 7, 3, 8, 4);
  }

  /** A rocket flies along the beam, and two small ones have already burst in front of it. */
  private static void launch(Canvas c, ArtRandom random, Side side) {
    int y = side.bottom ? side.y() + BEAM - 1 : side.y();
    int way = side.right ? -1 : 1;
    Burst.flying(c, side.x(40), y, way, side.right ? Burst.BLUE : Burst.RED);
    Burst.draw(c, side.x(50), y, 6, Burst.Kind.FLOWER, side.right ? Burst.PINK : Burst.GOLD, 1);
  }

  /** The same at the bottom, in other colors. */
  private static void flight(Canvas c, ArtRandom random, Side side) {
    int y = side.y() + BEAM - 1;
    int way = side.right ? -1 : 1;
    Burst.flying(c, side.x(41), y, way, side.right ? Burst.VIOLET : Burst.GREEN);
    Burst.draw(c, side.x(51), y, 6, Burst.Kind.FLOWER, side.right ? Burst.GREEN : Burst.RED, 1);
  }

  /** Three small bursts in a row. */
  private static void sparks(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Burst.draw(c, side.x(20), y, 6, Burst.Kind.FLOWER, Burst.GOLD, 1);
    Burst.draw(c, side.x(35), y + 1, 7, Burst.Kind.STAR, Burst.PINK, 1);
    Burst.draw(c, side.x(50), y, 6, Burst.Kind.FLOWER, Burst.BLUE, 1);
  }

  private static void bloom(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] tones = ramp("2c1450 502480 7c44b8 ac74e8 e0b4ff");
    for (int i = 0; i < 6; i++) {
      Plants.vine(c, random, side.x(12 + i * 7), y + 6, random.between(4, 10), tones[1], tones, 1);
    }
    Plants.foliage(c, random, tones, 1.15, Plants.blob(side.x(12), y + 2, 10, 7), Plants.blob(side.x(27), y, 11, 5), Plants.blob(side.x(42), y + 1, 8, 4));
    for (int[] at : new int[][] {{14, -4}, {31, -4}, {44, -2}}) {
      c.stamp(EndTheme.FLOWER, key("kWwpv", "4c2c58 fcf4fc dcc4e4 c084d0 8c4ca4"), side.x(at[0]) - 4, y + at[1]);
    }
  }

  private static void crystals(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    Map<Character, Integer> tones = key("kPWpv", "2c0c3c f08cf4 ffffff b850d8 7c2ca4");
    for (int[] at : new int[][] {{16, -8}, {30, -5}, {44, -7}}) {
      c.stamp(EndTheme.CRYSTAL, tones, side.x(at[0]) - 6, y + at[1]);
    }
  }
}
