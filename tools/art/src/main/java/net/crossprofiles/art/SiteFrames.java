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
  private static final int ROOM = 8;
  private static final int BEAM = 8;
  private static final int CORNER_WIDTH = 60;
  private static final int CORNER_HEIGHT = 30;
  private static final int MIDDLE = 64;
  private static final int WIDTH = CORNER_WIDTH * 2 + MIDDLE;
  private static final int HEIGHT = CORNER_HEIGHT * 2 + MIDDLE;
  private static final int SMALL = 34;

  /** What grows on a frame. The place is the corner, from the upper left one to the lower right one. */
  private interface Growth {
    void draw(Canvas c, ArtRandom random, Side side);
  }

  /** One corner of a frame. A picture is drawn for the left side and turned around for the right one. */
  private record Side(boolean right, boolean bottom) {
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
      for (int place = 0; place < places[i].length; place++) {
        Canvas growth = new Canvas(WIDTH, HEIGHT);
        growths[i][place].draw(growth, random, places[i][place]);
        onlyCorners(growth);
        c.over(growth);
      }
      all.put("frame-" + names[i] + "-" + frame, ReadmePictures.scaled(c.image(), 2));
    }
    Canvas small = new Canvas(SMALL, SMALL);
    beams(small, random, tones, 1, 6);
    all.put("beam-" + frame, ReadmePictures.scaled(small.image(), 2));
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
    int[] tones = ramp("4c54a8 6c76cc 98a2ec c4ccfc eef0ff");
    Canvas layer = new Canvas(WIDTH, HEIGHT);
    Scenery.puffs(layer, List.of(new double[] {side.x(12), y + 3, 6}, new double[] {side.x(21), y, 8}, new double[] {side.x(32), y + 1, 7}, new double[] {side.x(42), y + 4, 5}), y + 5, tones);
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
}
