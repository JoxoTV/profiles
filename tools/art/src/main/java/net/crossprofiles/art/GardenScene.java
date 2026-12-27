package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** The garden of a player in spring, summer, autumn, and winter. The beds and the holes for the trees are empty here. */
final class GardenScene extends PageScene {

  /** Middle of the places on a layer. The same numbers live in GardenPage. */
  static final int[] TREES = {48, 140, 226, 318};
  static final int TREE_GROUND = 128;
  static final int[] BEDS = {44, 99, 154, 212, 267, 322};
  static final int[] BED_GROUND = {174, 218};
  private static final String[] SEASONS = {"spring", "summer", "autumn", "winter", "glass"};

  private final int season;

  private GardenScene(int season, Map<String, BufferedImage> all) {
    super("garden_" + SEASONS[season], all);
    this.season = season;
  }

  static void draw(Map<String, BufferedImage> all) {
    for (int season = 0; season < 4; season++) {
      new GardenScene(season, all).draw();
    }
    new GardenScene(4, all).glassHouse();
  }

  private int[] pick(String... ramps) {
    return ramp(ramps[this.season]);
  }

  private void draw() {
    Canvas far = canvas();
    this.heaven(far, 120, new String[] {"54a4f0 7cc0fc b0dcff dcf4ff fff4e8", "3c94ec 64b4f8 98d4ff c8ecff f0fcff", "5c7cc0 8c98cc c8acb8 f4c4a4 ffe4b4", "6c8cc0 94acd4 b8cce8 d8e4f4 f0f4fc"}[this.season]);
    this.disc(far, 306, 40, 13, this.pick("ffe88c fff0a0 fffbd0 ffffff", "ffdc6c ffec90 fff8c4 ffffff", "ffb860 ffd890 fff0b8 ffffe8", "f8e8c8 fff4dc fffcf0 ffffff"), false);
    int[] cloud = this.pick("b4d8f4 dcf0ff ffffff ffffff", "b4d8f4 dcf0ff ffffff ffffff", "c89cac e8bcb4 fcdcc8 fff4e4", "a4b4d0 c4d0e4 e4ecf8 ffffff");
    for (double[][] balls : new double[][][] {{{50, 40, 9}, {64, 33, 13}, {82, 35, 11}, {97, 41, 8}}, {{200, 34, 7}, {212, 28, 10}, {226, 31, 9}}, {{340, 58, 6}, {350, 54, 8}, {362, 58, 7}}}) {
      List<double[]> moved = new ArrayList<>();
      for (double[] ball : balls) {
        moved.add(new double[] {EDGE + ball[0], DOWN + ball[1], ball[2]});
      }
      Scenery.cloud(far, moved, cloud);
    }
    int[] rock = this.pick("7c94b0 94acc4 b0c4d4 ccdce4 e8f0f4", "7494a4 8cacb8 a8c4cc c8dce0 e4f0f0", "8c7c98 a894a8 c4acb4 dcc8c4 f4e4d4", "7c90b8 94a8cc b4c4e0 d0dcf0 ecf2fc");
    this.range(far, new int[][] {{70, 122, 110}, {200, 112, 120}, {320, 124, 100}}, rock, ramp("c4d8ec e8f2fc ffffff"), this.season == 3 ? 44 : 14, rgb(new String[] {"dcecf4", "d4ecf4", "f0d0b8", "dce6f4"}[this.season]), .3);
    this.layer("far", far);

    int[] grass = this.pick("24601c 3a7c28 54983a 78b850 a4d870 d4f4a0", "1c5820 2c7428 409034 60ac44 8cc85c c0e88c", "5c4c18 7c6824 9c8434 bca048 d8c068 f4e09c", "7890bc 94acd4 b4c8e8 d0e0f8 e8f2ff ffffff");
    this.layer("middle", this.field(0, grass));
    this.layer("middle_3", this.field(2, grass));
    this.layer("middle_4", this.field(3, grass));
    this.layer("park", this.park(grass));
    this.near(grass);
  }

  private Line line() {
    return x -> DOWN + 108 + (int) Math.round(Math.sin(x / 70.0 + 2) * 2);
  }

  /** Trees, a fence, and the meadow in front of it. */
  private Canvas meadow(int[] grass) {
    boolean winter = this.season == 3;
    Canvas middle = canvas();
    Line back = x -> DOWN + 92 + (int) Math.round(Math.sin(x / 44.0 + .6) * 6 + Math.sin(x / 19.0) * 1.5);
    int[] trunk = ramp("34180e 5c3420 8c5834");
    int[][] crowns = {this.pick("b04c74 d8749c f49cbc fcc4d8 fff0f4", "1c5020 2c7030 48943c 74b850 acdc78", "803008 b85010 e87c20 fca84c ffd890", "6c84b4 94acd4 bcd0ec e0ecfc ffffff"),
        this.pick("1c5c28 34803c 54a44c 84c868 c0ec94", "14481c 24682c 3c8c3c 68b050 9cd474", "6c1410 a42c18 d8502c f4804c ffb888", "6c84b4 94acd4 bcd0ec e0ecfc ffffff")};
    this.hill(middle, x -> back.at(Math.min(x, WIDE)), new int[] {grass[2], grass[3], grass[4], grass[5]}, .18, !winter);
    for (int i = 0; i < 17; i++) {
      int x = 6 + i * 23 + this.random.below(8);
      if (winter && i % 2 == 0) {
        Scenery.fir(middle, this.random, EDGE + x, back.at(x) + 4, 26 + i * 7 % 12, ramp("0c2430 143c44 1c5850 307c60 58a878"), ramp("a4bce0 e0ecfc ffffff"));
      } else {
        Scenery.tree(middle, this.random, EDGE + x, back.at(x) + 4, 24 + i * 5 % 11, trunk, crowns[i % 2]);
      }
    }
    Line line = this.line();
    this.hill(middle, x -> line.at(Math.min(x, WIDE)), new int[] {grass[1], grass[2], grass[3], grass[4], grass[5]}, .04, !winter);
    int[] planks = winter ? ramp("5c4c44 8c7868 bca894 e8dccc") : ramp("6c4c34 9c7450 c8a074 ecd0a4");
    Buildings.fence(middle, EDGE + 2, EDGE + 366, x -> line.at(x - EDGE) + 6, planks);
    return middle;
  }

  /** @param field 0 with a house, 2 with a windmill, and 3 with a barn. Number 1 is the greenhouse, which has its own scene */
  private Canvas field(int field, int[] grass) {
    boolean winter = this.season == 3;
    Canvas middle = this.meadow(grass);
    Line line = this.line();
    int[] snow = winter ? ramp("a4bce0 e0ecfc ffffff") : null;
    if (field == 0) {
      Buildings.house(middle, EDGE + 172, DOWN + 118, 34, 18, new Buildings.Style(ramp("6c2c1c 9c4830 cc6c48"), ramp("5c4028 846040 b08c60 dcbc8c"), snow, true));
    } else if (field == 2) {
      Buildings.windmill(middle, EDGE + 183, DOWN + 114, 40, ramp("7c6c5c a89880 d4c4a8 f0e4cc"), winter ? ramp("a4bce0 c4d8f0 f0f6ff ffffff") : ramp("6c2418 9c3c28 cc6444 ec9470"));
    } else {
      Buildings.house(middle, EDGE + 158, DOWN + 118, 56, 24, new Buildings.Style(ramp("3c3c48 5c5c6c 8c8c9c"), ramp("6c1414 9c2420 c83c30 e86c54"), snow, false));
    }
    this.path(middle);
    for (int x : TREES) {
      this.hole(middle, x, TREE_GROUND, grass);
    }
    for (int row = 0; row < BED_GROUND.length; row++) {
      for (int x : BEDS) {
        this.bed(middle, x, BED_GROUND[row], winter);
      }
    }
    if (!winter) {
      this.meadow(middle, line);
    }
    if (this.season == 2) {
      for (int i = 0; i < 150; i++) {
        int x = this.random.below(WIDE);
        int y = line.at(x) + 8 + this.random.below(110);
        middle.rect(EDGE + x, y, 2, 1, rgb(new String[] {"d8502c", "f0a02c", "b85010", "f8c848"}[i % 4]));
      }
    }
    return middle;
  }

  /** The park has a hedge, paths out of gravel, a round place in the middle, and a pond. The nice things of the player stand on it. */
  private Canvas park(int[] grass) {
    boolean winter = this.season == 3;
    Canvas middle = this.meadow(grass);
    Line line = this.line();
    int[] leaf = this.pick("14401c 206030 34843c 58a848 90d468", "10381c 1c5828 2c7434 4c983c 84c454", "5c2c10 8c4818 b86c24 d89438 f4c868", "5c78a8 84a0cc b0c8e8 dcecfc ffffff");
    for (int x = 0; x < WIDE; x++) {
      if (Math.abs(x - 183) < 13) {
        continue;
      }
      int top = line.at(x) - 9 + (int) Math.round(Noise.line(x / 3.1) * 2.6);
      int low = line.at(x) + 6;
      for (int y = top; y <= low; y++) {
        double light = 3.4 - (y - top) * .2 + (this.noise.at(x, y, 5, 4) - .5) * 3 + (threshold(x, y) - .5) * .6;
        middle.px(EDGE + x, y, y == low ? leaf[0] : tone(leaf, light));
      }
      if (!winter && this.season != 2 && x % 9 == 4) {
        this.blossom(middle, x, line.at(x) - 4 + x * 7 % 6, x / 9 % 3);
      }
    }
    int[] gravel = winter ? ramp("90a4c8 b0c4e0 cddcf0 e8f2ff ffffff") : ramp("8c7450 b0946c ccb48c e4d2ac f6ead0");
    int[] edge = winter ? ramp("6c80a8 a8bcdc") : ramp("5c4c38 9c8864");
    for (int y = 104; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double way = Math.abs(x - 183 - Math.sin(y / 15.0) * 1.5) - (y < 190 ? 10 + (y - 110) * .06 : 17 + (y - 190) * .16);
        double cross = Math.abs(y - 163 - Math.sin(x / 38.0) * 2.5) - 6.4;
        double place = (Math.hypot((x - 183) / 50.0, (y - 206) / 18.0) - 1) * 18;
        double slab = Math.min((Math.hypot((x - 58) / 32.0, (y - 215) / 7.0) - 1) * 7, (Math.hypot((x - 251) / 25.0, (y - 215) / 6.0) - 1) * 6);
        double far = Math.min(Math.min(way, cross), Math.min(place, slab)) + (Noise.line(x / 4.0 + y / 7.0) - .5) * 1.6;
        if (far < 0) {
          double grain = Noise.line(x * 1.9 + y * 7.3);
          middle.px(EDGE + x, DOWN + y, tone(gravel, 2.3 + (grain - .5) * 1.7 + (threshold(x, y) - .5) * .5));
        } else if (far < 1.5) {
          middle.px(EDGE + x, DOWN + y, edge[(x + y) / 3 % 2]);
        }
      }
    }
    this.pond(middle, 346, 208, 38, 18, winter);
    if (!winter) {
      this.meadow(middle, line);
      // Small flowers around the round place and in front of the hedge.
      for (int i = 0; i < 30; i++) {
        double turn = i * Math.TAU / 30;
        int x = (int) Math.round(183 + Math.cos(turn) * 57);
        int y = (int) Math.round(206 + Math.sin(turn) * 23);
        if (Math.abs(x - 183) > 24 && y < HIGH - 6) {
          this.blossom(middle, x, DOWN + y, i % 3);
        }
      }
    }
    return middle;
  }

  /** One small flower with a leaf. */
  private void blossom(Canvas c, int x, int y, int kind) {
    int petal = rgb(this.season == 2 ? new String[] {"f08c28", "e8c040", "c84c2c"}[kind] : new String[] {"ff8cc0", "ffffff", "b48cf8"}[kind]);
    c.rect(EDGE + x - 1, y + 2, 3, 1, rgb("24602c"));
    c.rect(EDGE + x - 1, y, 3, 1, petal);
    c.rect(EDGE + x, y - 1, 1, 3, petal);
    c.px(EDGE + x, y, rgb("ffd84c"));
  }

  private void near(int[] grass) {
    boolean winter = this.season == 3;
    Canvas near = canvas();
    for (int x = 0; x < WIDE; x++) {
      int high = 4 + (int) Math.round(Noise.line(x / 6.0 + this.season * 40) * 9 + Math.pow(Math.abs(x - 183) / 183.0, 4) * 9);
      for (int i = 0; i < high; i++) {
        int y = HIGH - 1 - i;
        near.px(EDGE + x, DOWN + y, i == high - 1 ? grass[5] : tone(grass, 1.4 + i * .28 + (threshold(x, y) - .5)));
      }
      if (!winter && x % 3 == 0) {
        int blade = high + 2 + this.random.below(5);
        for (int i = high; i < blade; i++) {
          near.px(EDGE + x, DOWN + HIGH - 1 - i, grass[Math.min(5, 2 + (i - high))]);
        }
      }
    }
    int[] bush = this.pick("1c5020 2c7030 48943c 74b850 acdc78", "14481c 24682c 3c8c3c 68b050 9cd474", "6c1410 a42c18 d8502c f4804c ffb888", "6c84b4 94acd4 bcd0ec e0ecfc ffffff");
    Scenery.bush(near, this.random, EDGE + 3, DOWN + 238, 26, bush);
    Scenery.bush(near, this.random, EDGE + 364, DOWN + 238, 26, bush);
    this.layer("near", near);
  }

  /** Greenhouse out of glass and white iron. Outside, there is always the same quiet meadow. */
  private void glassHouse() {
    Canvas far = canvas();
    this.heaven(far, 130, "74b4e8 9cd0f4 c4e8fc e4f8ff f4fffc");
    for (int i = 0; i < 26; i++) {
      int x = i * 15 + this.random.below(9);
      int high = 30 + this.random.below(26);
      int[] pale = i % 3 == 0 ? ramp("8cbcb4 a4d0bc bce0c8 d4f0d8") : ramp("9cccbc b0dcc4 c8ecd0 dcf8e0");
      Shape.fill(far, Shape.ellipse(EDGE + x, DOWN + 118 - high * .3, 13, high * .7), pale, (px, py) -> 2.4 - (py - DOWN - 90) * .03 - (px - EDGE - x) * .05);
    }
    this.layer("far", far);

    Canvas middle = canvas();
    int[] iron = ramp("5c7c74 94b4a8 c8e0d4 f0fff8 ffffff");
    int floor = 116;
    // Light that runs over the panes.
    for (int y = 0; y < floor; y++) {
      for (int x = 0; x < WIDE; x++) {
        int place = Math.floorMod(x + y, 74);
        if (place < 9 && threshold(x, y) < .34 || place > 13 && place < 16 && threshold(x, y) < .5) {
          middle.px(EDGE + x, DOWN + y, rgb("ffffff"));
        }
      }
    }
    for (int i = 0; i <= 12; i++) {
      int x = 3 + i * 30;
      boolean strong = i % 3 == 0;
      for (int y = 0; y < floor; y++) {
        middle.rect(EDGE + x, DOWN + y, strong ? 4 : 2, 1, iron[strong ? 2 : 1]);
        middle.px(EDGE + x, DOWN + y, iron[strong ? 4 : 3]);
        if (strong) {
          middle.px(EDGE + x + 3, DOWN + y, iron[0]);
        }
      }
    }
    for (int beam : new int[] {20, 58}) {
      for (int x = 0; x < WIDE; x++) {
        int y = beam + (int) Math.round(Math.pow((x - 183) / 183.0, 2) * 13);
        middle.rect(EDGE + x, DOWN + y, 1, 3, iron[2]);
        middle.px(EDGE + x, DOWN + y, iron[4]);
        middle.px(EDGE + x, DOWN + y + 2, iron[0]);
      }
    }
    int[] brick = ramp("5c2c20 8c4430 b8644c dc8c70 f4b898");
    for (int y = floor - 16; y < floor; y++) {
      for (int x = 0; x < WIDE; x++) {
        int row = (y - floor + 16) / 5;
        boolean gap = (y - floor + 16) % 5 == 0 || Math.floorMod(x + row % 2 * 6, 12) == 0;
        middle.px(EDGE + x, DOWN + y, gap ? brick[0] : tone(brick, 1.8 + (Noise.line((x + row % 2 * 6) / 12 * 3.7 + row * 9) - .5) * 1.8));
      }
    }
    middle.rect(EDGE, DOWN + floor - 18, WIDE, 3, iron[3]);
    middle.rect(EDGE, DOWN + floor - 16, WIDE, 1, iron[0]);
    int[] tile = ramp("8c7c68 b0a088 ccbca0 e4d8bc f8f0dc");
    for (int y = floor; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double depth = y - floor + 26;
        double tx = (x - 183) / depth * 5 + 60;
        double ty = 260 / depth;
        boolean gap = tx - Math.floor(tx) < .07 || ty - Math.floor(ty) < .06;
        middle.px(EDGE + x, DOWN + y, gap ? tile[0] : tone(tile, 2.2 + (Noise.line(Math.floor(tx) * 5.1 + Math.floor(ty) * 9.7) - .5) * 1.9 + (threshold(x, y) - .5) * .5));
      }
    }
    // Hanging plants and warm lamps below the beam.
    for (int i = 0; i < 6; i++) {
      int x = 34 + i * 60;
      int y = 62 + (int) Math.round(Math.pow((x - 183) / 183.0, 2) * 13);
      if (i % 2 == 0) {
        middle.rect(EDGE + x, DOWN + y, 1, 8, rgb("5c4028"));
        Decoration.outlined(middle, rgb("3c1c10"), layer -> layer.rect(EDGE + x - 5, DOWN + y + 8, 11, 5, rgb("c87048")));
        for (int leaf = -2; leaf <= 2; leaf++) {
          Blooms.leaf(middle, EDGE + x + leaf * 2, DOWN + y + 9, 90 - leaf * 34, 11, 3, new int[] {rgb("0c3018"), rgb("1c5c28"), rgb("34883c"), rgb("60b450"), rgb("a0dc78"), rgb("a0dc78")});
        }
      } else {
        for (int dy = -11; dy <= 11; dy++) {
          for (int dx = -11; dx <= 11; dx++) {
            if (Math.hypot(dx, dy) < 11 && threshold(x + dx, dy) < (11 - Math.hypot(dx, dy)) / 20) {
              middle.px(EDGE + x + dx, DOWN + y + 10 + dy, rgb("ffe89c"));
            }
          }
        }
        middle.rect(EDGE + x, DOWN + y, 1, 7, iron[0]);
        middle.rect(EDGE + x - 4, DOWN + y + 7, 9, 2, iron[0]);
        middle.rect(EDGE + x - 2, DOWN + y + 9, 5, 4, rgb("fff4b4"));
      }
    }
    for (int x : TREES) {
      this.hole(middle, x, TREE_GROUND, ramp("5c5044 7c6c58 a08c70 c4b090 dcccac f0e4c8"));
    }
    for (int ground : BED_GROUND) {
      for (int x : BEDS) {
        this.bed(middle, x, ground, false);
      }
    }
    this.layer("middle", middle);

    Canvas near = canvas();
    int[] leaves = ramp("0c3418 1c5c2c 34883c 60b04c a0d870");
    Scenery.bush(near, this.random, EDGE + 3, DOWN + 238, 26, leaves);
    Scenery.bush(near, this.random, EDGE + 364, DOWN + 238, 26, leaves);
    this.layer("near", near);
  }

  /** Path with stones between the two rows of beds. */
  private void path(Canvas c) {
    int[] stone = this.season == 3 ? ramp("7484a4 98a8c4 bcc8dc dce4f0 ffffff") : ramp("6c6458 948c7c b8b0a0 d8d4c4 f4f0e4");
    for (int i = 0; i < 26; i++) {
      double at = i / 25.0;
      int x = (int) (8 + at * 350);
      int y = (int) (189 + Math.sin(at * 9) * 2.4 + i % 2 * 3);
      Decoration.outlined(c, stone[0], layer -> Shape.smooth(layer, Shape.ellipse(EDGE + x, DOWN + y, 5.4, 2.8), stone, (px, py) -> 3 - (py - DOWN - y) * .6));
    }
    for (int i = 0; i < 8; i++) {
      int y = 124 + i * 9;
      int x = 188 + (int) (Math.sin(i * .8) * 4) + (i % 2) * 6 - 3;
      double wide = 4.4 + i * .2;
      Decoration.outlined(c, stone[0], layer -> Shape.smooth(layer, Shape.ellipse(EDGE + x, DOWN + y, wide, 2.4), stone, (px, py) -> 3 - (py - DOWN - y) * .6));
    }
  }

  private void pond(Canvas c, int x, int y, int half, int deep, boolean winter) {
    int[] water = winter ? ramp("8cb4dc b4d4f0 d4ecfc f4fcff ffffff") : ramp("3c84c8 5ca4e4 84c4f8 b8e4ff f0fcff");
    int[] stone = ramp("5c5c64 84848c a8a8b0 ccccd4 ececf0");
    for (int dy = -deep; dy <= deep; dy++) {
      for (int dx = -half; dx <= half; dx++) {
        double far = Math.hypot((double) dx / half, (double) dy / deep);
        if (far <= 1) {
          int color = far > .88 ? stone[Math.floorMod((int) (Math.atan2(dy, dx) * 6), 2) + (dy < 0 ? 2 : 1)] : tone(water, (this.noise.at(x + dx, y + dy, 12, 2) + this.noise.at(x + dx, y + dy, 5, 1) - 1) * 4 + 1.6);
          c.px(EDGE + x + dx, DOWN + y + dy, color);
        }
      }
    }
    if (!winter) {
      for (int[] lily : new int[][] {{-12, 2}, {4, -4}, {-2, 5}}) {
        c.notched(EDGE + x + lily[0], DOWN + y + lily[1], 8, 3, 1, rgb("3c8c3c"));
        c.rect(EDGE + x + lily[0] + 2, DOWN + y + lily[1], 4, 1, rgb("8cd068"));
      }
      c.rect(EDGE + x - 10, DOWN + y, 3, 2, rgb("ffb0d0"));
      c.px(EDGE + x - 9, DOWN + y - 1, rgb("ffffff"));
    }
  }

  /** Round place with earth for a tree. */
  private void hole(Canvas c, int x, int y, int[] grass) {
    int[] earth = this.season == 3 ? ramp("5c5464 7c7484 a4a0b0 d0d0dc") : ramp("34200f 54361c 74502c 94703f");
    for (int dy = -6; dy <= 6; dy++) {
      for (int dx = -19; dx <= 19; dx++) {
        double far = Math.hypot(dx / 19.0, dy / 6.0);
        if (far <= 1) {
          c.px(EDGE + x + dx, DOWN + y + dy, far > .86 ? grass[dy < 0 ? 1 : 5] : tone(earth, 1.5 + (Noise.line(dx * .9 + dy * 2.3 + x) - .5) * 2.6 - dy * .05));
        }
      }
    }
  }

  /** Raised bed with a frame out of wood. */
  private void bed(Canvas c, int x, int ground, boolean winter) {
    int[] wood = ramp("34180c 6c4424 9c6838 c49054 ecc48c");
    int[] earth = winter ? ramp("5c5464 847c90 b4b0c4 e4e8f4") : ramp("2c1a0c 4c301a 6c4828 8c6640");
    int half = 24;
    int left = EDGE + x - half;
    int top = DOWN + ground - 11;
    Decoration.outlined(c, wood[0], layer -> {
      for (int yy = 0; yy < 10; yy++) {
        for (int xx = 0; xx < half * 2; xx++) {
          double light = 1.5 + (Noise.line(xx * .8 + yy * 2.7 + x) - .5) * 2.8 - (yy < 2 ? .8 : 0);
          layer.px(left + xx, top + yy, tone(earth, light));
        }
      }
      layer.rect(left - 1, top - 2, half * 2 + 2, 2, wood[4]);
      layer.rect(left - 2, top - 2, 3, 17, wood[3]);
      layer.rect(left + half * 2 - 1, top - 2, 3, 17, wood[1]);
      layer.rect(left - 2, top + 8, half * 2 + 4, 7, wood[2]);
      layer.rect(left - 2, top + 8, half * 2 + 4, 1, wood[4]);
      layer.rect(left - 2, top + 14, half * 2 + 4, 1, wood[1]);
      for (int xx = 5; xx < half * 2; xx += 9) {
        layer.rect(left + xx, top + 10 + xx % 2 * 2, 5, 1, wood[1]);
      }
      if (winter) {
        layer.rect(left - 2, top - 3, half * 2 + 4, 2, rgb("ffffff"));
        layer.rect(left - 2, top + 7, half * 2 + 4, 2, rgb("f0f6ff"));
      }
    });
  }

  private void meadow(Canvas c, Line line) {
    String[] colors = this.season == 0 ? new String[] {"ffffff", "ffe070", "ffb4d0", "c4b0ff"} : this.season == 1 ? new String[] {"ff7468", "ffe070", "ffffff", "88b4ff"} : new String[] {"d8a030", "c86030", "f0d080", "e8b850"};
    for (int i = 0; i < 90; i++) {
      int x = this.random.below(WIDE);
      int y = line.at(x) + 10 + this.random.below(118);
      if (c.color(EDGE + x, y) != 0) {
        c.rect(EDGE + x, y, 2, 2, rgb(colors[i % 4]));
      }
    }
  }
}
