package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** The newest landscapes: a forest in autumn, a lake under a black sun, a moon, a field of sunflowers, and islands in the wind. */
final class SiteSeasons extends Landscape {

  private SiteSeasons(String frame, Map<String, BufferedImage> all) {
    super(frame, all);
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    new SiteSeasons("autumn", all).autumn();
    new SiteSeasons("eclipse", all).eclipse();
    new SiteSeasons("planets", all).planets();
    new SiteSeasons("sunflower", all).sunflowers();
    new SiteSeasons("wind", all).wind();
    return all;
  }

  // --- landscapes ---

  /** Colorful forest at a lake in the evening light, with a cabin, a bench, and pumpkins. */
  private void autumn() {
    this.sky("6c7cb4 9c90bc c8a4b4 ecb89c fccc94 ffdca4 ffecc4", false);
    this.sun("ffb860 ffe098 fffae0");
    this.clouds("c08c94 dcac9c f0c8a8 fce4c4 fffaec");
    int haze = rgb("fcdcb0");
    int[] trunk = ramp("34180e 5c3420 8c5834");
    int[] red = ramp("6c1410 a42c18 d8502c f4804c ffb888");
    int[] orange = ramp("803008 b85010 e87c20 fca84c ffd890");
    int[] gold = ramp("845008 b87c10 e8ac28 fcd058 fff0a4");
    int[][] crowns = {red, orange, gold};
    Canvas far = canvas();
    this.range(far, new int[][] {{120, 98, 190}, {380, 78, 210}, {640, 96, 190}, {880, 86, 200}}, ramp("8c6c94 a484a4 bc9cb4 d4b4c0 ecd0cc"), null, 0, haze, .4);
    this.range(far, new int[][] {{62, 76, 190}, {250, 40, 240}, {516, 70, 200}, {760, 48, 230}}, ramp("7c4c54 985c54 b8745c d49470 ecb88c"), ramp("d8c0d4 f0e0ec ffffff"), 44, haze, .05);
    for (int[] at : new int[][] {{430, 40}, {444, 46}, {458, 52}, {416, 47}, {402, 54}, {820, 30}, {836, 37}, {806, 36}}) {
      Props.bird(far, EDGE + at[0], at[1], "5c4460");
    }
    this.save("far", far);

    Canvas middle = canvas();
    Line back = waves(172, 11, 2, .7, 6, 4);
    this.hill(middle, back, ramp("a87840 bc8c4c cca45c dcbc70 e8d08c f4e4b0"), .15, true);
    for (int i = 0; i < 34; i++) {
      int x = 6 + i * 28 + this.random.below(16);
      Scenery.tree(middle, this.random, EDGE + x, back.at(x) + 3, 20 + i * 7 % 13, trunk, crowns[i * 5 % 3]);
    }
    this.water(middle, 204, ramp("3c5c84 54789c 7498b0 a0b8bc dccca8 fff0c8"));
    Canvas plain = middle.blank();
    plain.over(middle);
    int[] grass = ramp("6c5c20 8c7828 b09434 ccb048 e4cc68 f8e89c");
    this.shore(middle, 90, 214, 128, grass);
    this.shore(middle, 470, 212, 112, grass);
    this.shore(middle, 800, 214, 138, grass);
    Buildings.smoke(middle, EDGE + 496, 158, ramp("e8d0c0 fff8ec"));
    Buildings.house(middle, EDGE + 456, 206, 46, 20, new Buildings.Style(ramp("5c2418 8c3c24 b85c34"), ramp("4c2c18 744824 9c6c38 c49454"), null, true));
    for (int[] at : new int[][] {{8, 56, 0}, {52, 70, 1}, {110, 54, 2}, {168, 62, 0}, {388, 60, 2}, {426, 48, 0}, {540, 64, 1}, {690, 60, 0}, {742, 74, 2}, {800, 56, 1}, {856, 68, 0}, {906, 52, 2}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], 209, at[1], trunk, crowns[at[2]]);
    }
    Props.mirror(middle, plain, 229, .6);
    int[] planks = ramp("34180e 5c3420 84502c b07c48 dcb078");
    Props.jetty(middle, EDGE + 548, EDGE + 622, 216, planks);
    Props.boat(middle, EDGE + 654, 240, planks);
    Props.boat(middle, EDGE + 250, 246, planks);
    this.fallen(middle, x -> 214, 150, 60);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(266, 9, 2, 1.4, 4, 5);
    Scenery.crooked(near, this.random, EDGE + 84, line.at(84) + 4, 118, 1, trunk, orange);
    Scenery.tree(near, this.random, EDGE + 330, line.at(330) + 4, 92, trunk, gold);
    Scenery.crooked(near, this.random, EDGE + 640, line.at(640) + 4, 124, -1, trunk, red);
    Scenery.tree(near, this.random, EDGE + 880, line.at(880) + 4, 100, trunk, orange);
    this.hill(near, line, ramp("54501c 746828 988434 b8a048 d4bc60 f0dc90"), 0, true);
    int[] cap = ramp("6c1414 a02c20 d04830 f07850 ffb088");
    for (int[] at : new int[][] {{196, 30}, {222, 20}, {520, 26}, {764, 34}, {790, 20}}) {
      Scenery.mushroom(near, this.random, EDGE + at[0], line.at(at[0]) + 6, at[1], cap, false);
    }
    for (int[] at : new int[][] {{560, 13, 0}, {584, 9, 0}, {822, 10, 0}}) {
      Props.pumpkin(near, EDGE + at[0], line.at(at[0]) + 9, at[1], at[2] == 1);
    }
    this.bushes(near, line, new int[] {146, 470, 940}, 17, red);
    this.bushes(near, line, new int[] {178, 706}, 14, gold);
    this.bushes(near, line, new int[] {500, 736, 6}, 13, orange);
    Props.bench(near, EDGE + 418, line.at(418) + 10, ramp("34180e 5c3420 84502c b07c48 dcb078"));
    for (int x : new int[] {376, 610}) {
      Monuments.lampPost(near, EDGE + x, line.at(x) + 6, 46, ramp("1c1410 34261c 544030 7c6450 ac9478"), ramp("7c4c1c f8a838 ffd868 fffbe0"));
    }
    this.fallen(near, x -> line.at(x) + 6, 260, 60);
    this.save("near", near);
  }

  /** Leaves that lie in the grass. */
  private void fallen(Canvas c, Line line, int count, int depth) {
    for (int i = 0; i < count; i++) {
      int x = this.random.below(WIDTH);
      Foliage.scatter(c, this.random, 1, EDGE + x, line.at(x) + this.random.below(depth), 1, 1);
    }
  }

  /** Dark lake between bare trees and an old castle. The black sun draws a silver line around everything. */
  private void eclipse() {
    this.sky("040408 0a0a12 13131e 1e1e2c 2c2c3e 404056 585872", true);
    Canvas sun = new Canvas(80, 80);
    Skies.eclipse(sun, 39.5, 39.5, 20, 215, .85, EclipseTheme.CROWN, rgb("020206"));
    this.all.put("sun-" + this.frame, sun.image());
    this.clouds("14141c 22222e 343444 4c4c60 7c7c94");
    int haze = rgb("4a4a62");
    Canvas far = canvas();
    this.range(far, new int[][] {{110, 90, 170}, {360, 70, 190}, {620, 92, 180}, {860, 76, 190}}, ramp("20202c 2c2c3c 3c3c50 505068 74748c"), null, 0, haze, .35);
    this.range(far, new int[][] {{52, 66, 180}, {240, 28, 220}, {500, 60, 190}, {750, 36, 220}}, ramp("101018 1a1a26 282838 3c3c50 60607a"), ramp("50506a 9c9cb8 dcdcf0 ffffff"), 40, haze, .02);
    Props.rim(far, rgb("e8e8fa"), .55);
    // Black clouds hang between the mountains. The sun behind them gives them a silver edge.
    int[] black = ramp("12121a 1e1e2a 2c2c3c 3e3e52");
    for (int[] at : new int[][] {{96, 172, 11}, {392, 150, 8}, {664, 174, 11}, {872, 152, 9}, {540, 196, 6}, {250, 196, 7}}) {
      Props.cloud(far, EDGE + at[0], at[1], at[2] / 10.0, black, rgb("d4d4ec"), at[0] % 4 == 0);
    }
    for (int[] at : new int[][] {{196, 58}, {214, 72}, {300, 50}, {318, 66}, {284, 78}, {560, 96}, {580, 84}}) {
      Props.bat(far, EDGE + at[0], at[1], "8c8cac", at[0] % 4 == 0);
    }
    this.save("far", far);

    int[] stone = ramp("0e0e16 1c1c28 2c2c3c 424256 646480 9898b4");
    Canvas middle = canvas();
    Line back = waves(176, 10, 2, 1.9, 5, 4);
    this.hill(middle, back, ramp("14141e 1c1c28 262634 323244 44445a 6c6c88"), 0, true);
    Buildings.castle(middle, EDGE + 250, back.at(250) + 4, stone, ramp("08080e 16161f 242430 34344a"));
    for (int[] at : new int[][] {{40, 50, 1}, {96, 38, -1}, {400, 44, -1}, {620, 52, 1}, {700, 36, -1}, {880, 48, 1}}) {
      bare(middle, EDGE + at[0], back.at(at[0]) + 4, at[1], at[2]);
    }
    Props.rim(middle, rgb("dcdcf4"), .6);
    int[] iron = ramp("06060a 1a1a24 34344a 5c5c78");
    int[] white = ramp("9c9cc0 dcdcf4 ffffff");
    for (int x : new int[] {150, 344, 470, 560, 780}) {
      Props.lantern(middle, EDGE + x, back.at(x) + 8, 24, iron, white);
    }
    Props.fog(middle, this.noise, 176, 214, rgb("8484a4"), .7);
    this.water(middle, 212, ramp("08080e 101018 1a1a26 2a2a3a 4c4c64 9c9cb8"));
    Canvas plain = middle.blank();
    plain.over(middle);
    Props.mirror(middle, plain, 213, .75);
    // The light of the ring lies on the water.
    for (int y = 214; y < HEIGHT; y++) {
      for (int dx = -46; dx <= 46; dx++) {
        double strong = (1 - Math.abs(dx) / 46.0) * (1 - (y - 214.0) / 130);
        if (this.noise.at(520 + dx, y * 3, 16, 4) > .8 - strong * .5) {
          middle.px(EDGE + 520 + dx, y, EclipseTheme.SILVER[strong > .6 ? 4 : strong > .3 ? 2 : 0]);
        }
      }
    }
    for (int[] at : new int[][] {{130, 20, 16}, {164, 12, 9}, {720, 24, 20}, {760, 14, 10}}) {
      Scenery.rock(middle, EDGE + at[0], 222, at[1], at[2], stone, null);
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(266, 9, 2, .6, 4, 5);
    bare(near, EDGE + 90, line.at(90) + 6, 130, 1);
    bare(near, EDGE + 600, line.at(600) + 6, 112, -1);
    bare(near, EDGE + 900, line.at(900) + 6, 90, 1);
    Props.rim(near, rgb("dcdcf4"), .5);
    this.hill(near, line, ramp("0c0c13 14141d 1e1e2a 2a2a3a 3e3e52 7c7c98"), 0, true);
    int[] glow = ramp("44445e 74748e a8a8c4 dcdcf0 ffffff");
    for (int[] at : new int[][] {{180, 40}, {204, 26}, {420, 46}, {452, 30}, {740, 38}, {770, 24}}) {
      Scenery.crystals(near, EDGE + at[0], line.at(at[0]) + 6, at[1], glow);
    }
    for (int[] at : new int[][] {{300, 26, 22}, {336, 14, 12}, {520, 20, 16}, {830, 28, 24}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], stone, null);
    }
    for (int x : new int[] {250, 380, 690, 960 - 24}) {
      Props.lantern(near, EDGE + x, line.at(x) + 8, 38, iron, white);
    }
    this.stem = "5c5c78";
    this.flowers(near, line, 60, "8c8ca8 c4c4dc f4f4ff", "ffffff");
    this.save("near", near);
  }

  /** Old tree without leaves. The side that looks to the sun has a bright edge. */
  static void bare(Canvas c, int x, int ground, int size, int lean) {
    int[] bark = ramp("0a0a10 1a1a24 5c5c76");
    int middle = x;
    Decoration.outlined(c, rgb("050508"), layer -> {
      Plants.branch(layer, middle, ground, middle + lean * size / 8, ground - size / 2, middle + lean * size / 5, ground - size, size / 11.0 + 1, 1, bark);
      int[][] arms = {{45, 38, 74}, {52, -34, 80}, {62, 30, 92}, {70, -24, 98}, {78, 18, 108}};
      for (int[] arm : arms) {
        int y = ground - size * arm[0] / 100;
        int from = middle + lean * size * arm[0] / 640;
        int end = from + lean * size * arm[1] / 100;
        int top = ground - size * arm[2] / 100;
        Plants.branch(layer, from, y, (from + end) / 2, y - 2, end, top, size / 26.0 + 1, .8, bark);
        Plants.branch(layer, (from + end) / 2, (y + top) / 2 + 1, end, (y + top) / 2 + 2, end + lean * arm[1] * size / 460, (y + top) / 2 - size / 14, 1.2, .8, bark);
      }
    });
  }

  /** Bright moon with craters and a small station. Big planets rise behind its hills. */
  private void planets() {
    this.sky("0c0e1e 14172e 1e2242 2c3058 40446e 5c5e88 8486ac", true);
    Canvas sun = new Canvas(80, 80);
    Skies.ring(sun, 39.5, 39.5, 27, 39, .3, -18, ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff"), false);
    Skies.planet(sun, 39.5, 39.5, 22, PlanetTheme.PLANET, -18, 3.1);
    Skies.ring(sun, 39.5, 39.5, 27, 39, .3, -18, ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff"), true);
    this.all.put("sun-" + this.frame, sun.image());
    this.clouds("343858 484c70 64688c 8c90b0 c0c4dc");
    int haze = rgb("8486ac");
    Canvas far = canvas();
    int[] ring = ramp("5c5c8c 8c8cb8 bcbcdc ececfc");
    Skies.ring(far, EDGE + 300, 92, 74, 104, .24, -16, ring, false);
    Skies.planet(far, EDGE + 300, 92, 58, PlanetTheme.LILAC, 22, 8.4);
    Skies.ring(far, EDGE + 300, 92, 74, 104, .24, -16, ring, true);
    Props.satellite(far, EDGE + 520, 74);
    Skies.planet(far, EDGE + 700, 60, 24, PlanetTheme.PLANET, -30, 5.2);
    Skies.planet(far, EDGE + 752, 96, 9, ramp("6c4c4c a07468 d4a48c f4d4b4 fff4dc"), 12, 2.6);
    this.range(far, new int[][] {{60, 150, 150}, {260, 160, 170}, {470, 142, 160}, {690, 158, 170}, {900, 146, 160}}, ramp("44486c 5c6084 787ca0 989cbc c0c4dc"), null, 0, haze, .2);
    this.save("far", far);

    int[] dust = ramp("54587c 6c7094 8c90b0 acb0cc ccd0e4 eceefa");
    int[] rock = ramp("3c4060 54587c 74789c 989cbc c0c4dc");
    Canvas middle = canvas();
    Line back = waves(184, 12, 2, 1.1, 5, 5);
    this.hill(middle, back, ramp("646890 7c80a4 9498b8 b0b4d0 ccd0e4 e8eaf8"), .1, false);
    craters(middle, EDGE, back, new int[][] {{120, 24, 26}, {340, 30, 18}, {600, 26, 26}, {860, 34, 20}});
    Line front = waves(214, 10, 2, 2.9, 4, 5);
    this.hill(middle, front, dust, 0, false);
    craters(middle, EDGE, front, new int[][] {{60, 40, 30}, {300, 34, 40}, {560, 46, 34}, {780, 36, 44}, {920, 26, 24}});
    dome(middle, EDGE + 430, front.at(430) + 5, 30);
    dome(middle, EDGE + 478, front.at(478) + 5, 19);
    middle.rect(EDGE + 444, front.at(456) - 4, 26, 8, rgb("5c6084"));
    middle.rect(EDGE + 444, front.at(456) - 4, 26, 2, rgb("ccd0e4"));
    Props.rover(middle, EDGE + 566, front.at(566) + 10);
    middle.rect(EDGE + 620, front.at(620) - 24, 1, 30, rgb("f4f6ff"));
    middle.rect(EDGE + 621, front.at(620) - 24, 15, 9, rgb("4c5a9c"));
    middle.rect(EDGE + 621, front.at(620) - 24, 15, 2, rgb("7c8cd0"));
    middle.rect(EDGE + 626, front.at(620) - 21, 4, 4, rgb("ffffff"));
    rocket(middle, EDGE + 660, front.at(660) + 6);
    for (int[] at : new int[][] {{190, 20, 18}, {214, 12, 10}, {720, 18, 16}, {870, 22, 20}}) {
      Scenery.rock(middle, EDGE + at[0], front.at(at[0]) + 6, at[1], at[2], rock, null);
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(268, 8, 2, .4, 4, 5);
    int[][] glow = {ramp("4c3c8c 7c68c0 b09ce8 dcd0ff ffffff"), ramp("3c5c9c 6490cc 98c4f0 d0ecff ffffff")};
    for (int[] at : new int[][] {{110, 56, 0}, {140, 36, 1}, {540, 60, 1}, {576, 40, 0}, {850, 48, 0}}) {
      Scenery.crystals(near, EDGE + at[0], line.at(at[0]) + 6, at[1], glow[at[2]]);
    }
    this.hill(near, line, ramp("5c6084 747898 9094b4 b0b4d0 d0d4e8 f4f6ff"), 0, false);
    craters(near, EDGE, line, new int[][] {{40, 44, 30}, {240, 60, 42}, {460, 50, 30}, {690, 64, 46}, {900, 46, 34}});
    dome(near, EDGE + 196, line.at(196) + 10, 34);
    Props.rover(near, EDGE + 420, line.at(420) + 14);
    for (int[] at : new int[][] {{320, 30, 28}, {360, 18, 14}, {630, 24, 20}, {780, 34, 32}, {820, 16, 12}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], rock, null);
    }
    this.save("near", near);
  }

  /** Flat holes with a bright rim, seen from the side. Every one has its place, half of its width, and its distance to the edge of the hill. */
  static void craters(Canvas c, int left, Line line, int[][] places) {
    for (int[] at : places) {
      int y = line.at(at[0]) + at[2];
      double high = at[1] * .24;
      for (int dy = (int) -high - 3; dy <= high + 3; dy++) {
        for (int dx = -at[1] - 4; dx <= at[1] + 4; dx++) {
          double far = Math.hypot((double) dx / at[1], dy / high);
          int px = left + at[0] + dx;
          if (far < .84) {
            c.px(px, y + dy, tone(ramp("4c5074 5c6084 6c7094 8084a4"), 2.2 + dy / high * 1.6 + dx * .4 / at[1] + (threshold(px, y + dy) - .5)));
          } else if (far < 1) {
            c.px(px, y + dy, dy < 0 ? rgb("a4a8c8") : rgb("f4f6ff"));
          }
        }
      }
    }
  }

  /** Station with a round roof out of glass. */
  static void dome(Canvas c, int x, int ground, int half) {
    int[] glass = ramp("2c4c84 4878b0 78acdc b4dcf8 f0fcff");
    Decoration.outlined(c, rgb("24263c"), layer -> {
      for (int dy = 0; dy <= half; dy++) {
        for (int dx = -half; dx <= half; dx++) {
          if (Math.hypot(dx, dy * 1.12) <= half) {
            boolean frame = Math.floorMod(dx + (dy * dx > 0 ? dy / 3 : -dy / 3), 11) == 0 || dy % 9 == 0;
            double light = 1.6 - (dx - dy) * 1.4 / half + (threshold(x + dx, dy) - .5) * .7;
            layer.px(x + dx, ground - 7 - dy, frame ? rgb("dfe2f2") : tone(glass, light));
          }
        }
      }
      layer.rect(x - half - 2, ground - 7, half * 2 + 5, 8, rgb("9ca0c0"));
      layer.rect(x - half - 2, ground - 7, half * 2 + 5, 2, rgb("f0f2fc"));
      for (int dx = -half + 3; dx < half - 2; dx += 7) {
        layer.rect(x + dx, ground - 4, 3, 3, rgb("ffd870"));
      }
    });
  }

  /** White rocket with red fins that stands on the ground. */
  static void rocket(Canvas c, int x, int ground) {
    int middle = x;
    Decoration.outlined(c, rgb("24263c"), layer -> {
      for (int row = 0; row < 58; row++) {
        double part = row / 58.0;
        int half = (int) Math.round(9 * Math.sin(Math.PI * Math.min(.72, part * .86 + .02)) / Math.sin(Math.PI * .5));
        for (int dx = -half; dx <= half; dx++) {
          double light = 3.2 - (dx + half) * 2.6 / Math.max(1, half * 2);
          layer.px(middle + dx, ground - 68 + row, row < 14 ? tone(ramp("8c2434 c43c48 e86064 ff9c98"), light) : tone(ramp("8488a8 b4b8d0 dcdff0 ffffff"), light));
        }
      }
      for (int side : new int[] {-1, 1}) {
        for (int i = 0; i < 18; i++) {
          int wide = Math.min(9, i / 2 + 1);
          layer.rect(side > 0 ? middle + 6 : middle - 6 - wide, ground - 22 + i, wide, 1, rgb(side > 0 ? "a83040" : "e86064"));
        }
      }
      layer.rect(middle - 4, ground - 10, 9, 6, rgb("54587c"));
    });
    Shape.smooth(c, Shape.ellipse(middle, ground - 44, 4.6, 4.6), ramp("8488a8 e8eaf8"), (px, py) -> 1.2);
    Shape.smooth(c, Shape.ellipse(middle, ground - 44, 3, 3), ramp("2c4c84 5c9cd8 c8ecff"), (px, py) -> 1.2 - (px - middle + py - ground + 44) * .3);
  }

  /** Summer day over fields of sunflowers, with a red barn and a windmill. */
  private void sunflowers() {
    this.sky("4c9ce4 68b0ee 88c4f4 a8d6f8 c8e6f8 e4f2ec fdf6d8", false);
    this.sun("ffd84c fff094 fffde0");
    this.clouds("9cc8e8 c4e0f4 e0f0fa f8fcff ffffff");
    int haze = rgb("e8f2d8");
    Canvas far = canvas();
    this.range(far, new int[][] {{100, 128, 220}, {350, 116, 230}, {620, 130, 210}, {870, 120, 220}}, ramp("6ca4a8 84b8b0 a0ccb8 bcdcc4 d8ecd4"), null, 0, haze, .4);
    this.range(far, new int[][] {{220, 150, 220}, {500, 142, 210}, {744, 152, 220}, {884, 146, 200}}, ramp("4c8850 649c58 80b068 a0c47c c4dc9c"), null, 0, haze, .15);
    this.save("far", far);

    int[] trunk = ramp("3c2810 644420 946c38");
    int[] leaves = ramp("28541c 40782a 60a03c 8cc454 bce47c");
    Canvas middle = canvas();
    Line back = waves(178, 11, 2, .3, 5, 4);
    this.hill(middle, back, ramp("5c8c34 74a040 90b450 acc864 c8dc80 e4f0a8"), .12, true);
    this.field(middle, back, 0, WIDTH, 9, 10, 4);
    Line front = waves(210, 11, 2, 2.2, 4, 5);
    this.hill(middle, front, ramp("3c6c24 548430 70a040 90b850 b0cc64 d4e48c"), 0, true);
    Buildings.windmill(middle, EDGE + 250, front.at(250) + 3, 66, ramp("948c80 bcb4a4 e0d8c8 fffcf0"), ramp("4c3018 744c24 a47434 cca054"));
    Buildings.house(middle, EDGE + 560, front.at(590) + 3, 62, 28, new Buildings.Style(ramp("4c3c3c 6c5854 90786c"), ramp("7c1c18 a83024 cc4c38 e87c60"), null, false));
    this.stream(middle, front, 500, 70, ramp("3c84b8 58a4d0 84c4e4 b8e4f4 f4ffff"), ramp("3c6c24 d4e48c"));
    Buildings.fence(middle, EDGE + 632, EDGE + 730, x -> front.at(Math.floorMod(x - EDGE, WIDTH)) + 8, ramp("8c7454 bca47c ecdcb4"));
    for (int[] at : new int[][] {{40, 48}, {330, 44}, {380, 54}, {760, 50}, {920, 46}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], front.at(at[0]) + 3, at[1], trunk, leaves);
    }
    this.field(middle, front, 60, 230, 16, 12, 5);
    this.field(middle, front, 392, 470, 16, 12, 5);
    Props.scarecrow(middle, EDGE + 150, front.at(150) + 24);
    for (int[] at : new int[][] {{690, 12, 34}, {726, 9, 26}, {330, 11, 40}}) {
      Props.bale(middle, EDGE + at[0], front.at(at[0]) + at[2], at[1]);
    }
    this.field(middle, front, 780, 910, 16, 12, 5);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(266, 9, 2, 1.7, 4, 5);
    Scenery.tree(near, this.random, EDGE + 480, line.at(480) + 4, 112, trunk, leaves);
    int[][] tall = {{20, 74, 12}, {48, 100, 15}, {80, 82, 13}, {112, 60, 10}, {200, 66, 11}, {232, 92, 14}, {266, 72, 12}, {360, 58, 10}, {590, 78, 13}, {624, 104, 16}, {660, 84, 13}, {694, 62, 11}, {790, 70, 12}, {826, 96, 15}, {862, 76, 12}, {930, 62, 11}};
    for (int[] at : tall) {
      Scenery.sunflower(near, EDGE + at[0], line.at(at[0]) + 5, at[1] - 4, at[2] / 2);
      Blooms.sunflower(near, EDGE + at[0], line.at(at[0]) + 9 - at[1], at[2], at[0]);
    }
    this.hill(near, line, ramp("2c5c1c 407828 5c9434 7cb044 a0c858 d0e88c"), 0, true);
    this.bushes(near, line, new int[] {150, 310, 420, 550, 740, 900}, 15, leaves);
    for (int x : new int[] {330, 720}) {
      Buildings.hive(near, EDGE + x, line.at(x) + 4);
    }
    this.flowers(near, line, 100, "ffffff ffe060 ff9c4c f8b8d0", "d08a1c");
    String[] wings = {"34180a ff9c3c fff0c0 c8601c", "1c2c5c 58a8f0 f0faff 3068b8", "4c1440 f07cc0 fff0fa b84488"};
    int[][] flying = {{150, 60}, {308, 74}, {418, 52}, {560, 84}, {744, 58}, {900, 70}};
    for (int i = 0; i < flying.length; i++) {
      Props.butterfly(near, EDGE + flying[i][0], line.at(flying[i][0]) - flying[i][1], wings[i % 3]);
    }
    this.save("near", near);
  }

  /** Rows of small sunflowers on a slope. */
  private void field(Canvas c, Line line, int from, int to, int stem, int step, int size) {
    for (int row = 0; row < 3; row++) {
      for (int x = from + row * step / 3; x < to; x += step) {
        int y = line.at(Math.floorMod(x, WIDTH)) + 5 + row * (4 + size);
        Scenery.sunflower(c, EDGE + x, y, stem + this.random.below(3), size);
      }
    }
  }

  /** Green islands high above the clouds, with windmills and balloons. The wind can be seen everywhere. */
  private void wind() {
    this.sky("3c98d8 58ace4 78c0ee 9cd4f4 bce4f8 d8f0fa ecfafc", false);
    this.sun("fff0b0 fffad8 ffffff");
    this.clouds("8cc4e4 b4dcf0 d4ecf8 f0faff ffffff");
    int[] grass = ramp("2c7448 44945c 68b474 98d490 ccf0b4");
    int[] stone = ramp("4c5c7c 647894 8098ac a0b8c4 c4d8dc e4f0f0");
    int[] palest = ramp("74b0a8 90c4b8 acd8c8 c8e8d8 e4f8ec");
    Canvas far = canvas();
    for (int[] at : new int[][] {{120, 96, 34}, {330, 66, 24}, {540, 108, 42}, {770, 76, 28}, {900, 116, 20}}) {
      Scenery.island(far, EDGE + at[0], at[1], at[2], palest, ramp("8cb0c8 a0c0d4 b4d0de c8dee8 dcecf2 f0f8fa"));
    }
    gust(far, EDGE + 180, 60, 90, 9, 0, true, 3.4);
    gust(far, EDGE + 620, 50, 100, 10, 0, false, 3.4);
    balloon(far, EDGE + 440, 54, 15, "e85c5c", "fff0dc");
    balloon(far, EDGE + 850, 44, 11, "f0a830", "fff8e0");
    this.cloudSea(far, 214, 34, ramp("8cc0dc a4d0e6 bcdeee d4ecf6 ecf8fc"));
    this.save("far", far);

    int[] trunk = ramp("4c3020 7c5434 ac8054");
    int[] leaves = ramp("28643c 408c4c 64b064 94d484 c8f4b0");
    Canvas middle = canvas();
    for (int[] at : new int[][] {{110, 140, 74}, {320, 104, 42}, {520, 152, 96}, {770, 118, 60}, {910, 162, 40}, {660, 84, 22}}) {
      Scenery.island(middle, EDGE + at[0], at[1], at[2], grass, stone);
    }
    int[] walls = ramp("a09488 c4baac e4dccc fffcf4");
    int[] roof = ramp("8c3434 b84c44 dc7460 f8a888");
    Buildings.windmill(middle, EDGE + 84, 139, 58, walls, roof);
    Buildings.windmill(middle, EDGE + 320, 103, 40, walls, ramp("2c5c84 3c80ac 60a8cc 98d4ec"));
    Buildings.windmill(middle, EDGE + 548, 150, 70, walls, roof);
    Buildings.windmill(middle, EDGE + 786, 117, 50, walls, ramp("2c5c84 3c80ac 60a8cc 98d4ec"));
    for (int[] at : new int[][] {{136, 139, 36}, {484, 151, 42}, {452, 153, 30}, {736, 118, 34}, {912, 161, 32}, {598, 151, 28}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], at[1], at[2], trunk, leaves);
    }
    this.fall(middle, EDGE + 512, 164, 8);
    this.fall(middle, EDGE + 122, 150, 6);
    balloon(middle, EDGE + 226, 84, 20, "4c9ce0", "f0faff");
    balloon(middle, EDGE + 420, 60, 14, "8c5cc8", "ffe8ff");
    gust(middle, EDGE + 180, 176, 120, 12, 0, true, 5);
    gust(middle, EDGE + 600, 96, 100, 10, 0, false, 4.4);
    gust(middle, EDGE + 840, 70, 80, 9, 0, true, 4);
    for (int[] at : new int[][] {{250, 40}, {264, 46}, {236, 47}, {600, 60}, {614, 54}, {628, 61}, {870, 56}}) {
      Props.bird(middle, EDGE + at[0], at[1], "ffffff");
    }
    this.cloudSea(middle, 236, 40, ramp("7cb8d8 9ccce4 bce0ee dcf0f8 f8fdff"));
    this.save("middle", middle);

    Canvas near = canvas();
    for (int[] at : new int[][] {{160, 222, 70}, {600, 210, 84}, {860, 236, 48}}) {
      Scenery.island(near, EDGE + at[0], at[1], at[2], grass, stone);
    }
    Buildings.windmill(near, EDGE + 190, 221, 92, walls, roof);
    Scenery.tree(near, this.random, EDGE + 122, 222, 60, trunk, leaves);
    Scenery.tree(near, this.random, EDGE + 560, 210, 66, trunk, leaves);
    Buildings.house(near, EDGE + 600, 211, 44, 20, new Buildings.Style(ramp("2c5c84 3c80ac 60a8cc"), ramp("b0a490 d0c4b0 ece4d4 fffcf4"), null, false));
    Scenery.tree(near, this.random, EDGE + 866, 236, 50, trunk, leaves);
    gust(near, EDGE + 270, 188, 150, 14, 0, true, 6);
    gust(near, EDGE + 330, 236, 110, 10, 0, false, 4.6);
    gust(near, EDGE + 700, 200, 90, 11, 0, true, 5);
    Props.kite(near, EDGE + 470, 170, 12, "e85c5c", "ffd860");
    Props.kite(near, EDGE + 760, 176, 10, "8c5cc8", "6cd4c0");
    this.cloudSea(near, 288, 46, ramp("88c0dc a8d4e8 c8e6f2 e4f4fb ffffff"));
    this.save("near", near);
  }

  static void gust(Canvas c, int x, int y, double length, double curl, double turn, boolean up, double width) {
    Decoration.outlined(c, rgb("5c9cc0"), layer -> Skies.gust(layer, x, y, length, curl, turn, up, width, WindTheme.AIR));
  }

  /** Hot air balloon with stripes and a basket. */
  static void balloon(Canvas c, int x, int y, int r, String color, String other) {
    int[] first = ramp(color);
    int middle = x;
    Decoration.outlined(c, rgb("24466c"), layer -> {
      int basket = y + (int) (r * 1.9);
      for (int side : new int[] {-1, 1}) {
        Plants.branch(layer, middle + side * r / 2, y + r, middle + side * r / 3, y + (int) (r * 1.4), middle + side * r / 5, basket, 1, 1, ramp("7c5434 a47848 d0a874"));
      }
      layer.rect(middle - r / 4, basket, r / 2 + 1, Math.max(4, r / 3), rgb("a47040"));
      layer.rect(middle - r / 4, basket, r / 2 + 1, 1, rgb("e0b478"));
      for (int dy = -r; dy <= r * 1.35; dy++) {
        double half = dy < r * .3 ? Math.sqrt(Math.max(0, r * r - dy * dy)) : r * .954 * (1 - (dy - r * .3) / (r * 1.05) * .72);
        for (int dx = (int) -half; dx <= half; dx++) {
          double turn = Math.asin(Math.max(-1, Math.min(1, dx / Math.max(1, half))));
          boolean stripe = Math.floorMod((int) Math.floor((turn + Math.PI / 2) / Math.PI * 7), 2) == 0;
          double light = (dx + dy * .5) / r;
          int base = stripe ? first[0] : rgb(other);
          layer.px(middle + dx, y + dy, light < -.62 ? Palette.mix(base, 0xffffff, .4) : light > .55 ? Palette.mix(base, rgb("28406c"), .34) : light > .1 ? Palette.mix(base, rgb("28406c"), .12) : base);
        }
      }
    });
  }



  /** Fog out of stars in space, and dark clouds around the black sun. */
  @Override
  void paint(Canvas sky) {
    boolean space = this.frame.equals("planets");
    if (!space && !this.frame.equals("eclipse")) {
      return;
    }
    Noise soft = new Noise("nebula " + this.frame, sky.width);
    int[] tones = space ? ramp("2c2050 4c2c74 7c3c94 b45cb0 e898cc ffdcf0") : ramp("16161f 20202c 2c2c3c 3c3c50 505068 686884");
    int[] cold = ramp("14284c 1c4070 286498 4c94c0 90c8e0 e0f8ff");
    for (int y = 0; y < SKY_HEIGHT; y++) {
      for (int x = 0; x < sky.width; x++) {
        // The bands rise slowly to the right, and wide waves tear them apart.
        double bend = Math.sin((double) x / sky.width * Math.TAU) * 40 + Math.sin((double) x / sky.width * Math.TAU * 2 + 1) * 18;
        double cloud = soft.at(x, y, 80, 60) * .5 + soft.at(x, y, 32, 24) * .3 + soft.at(x, y, 12, 9) * .2;
        double upper = Math.exp(-Math.pow((y - 170 - bend) / 80, 2));
        double lower = Math.exp(-Math.pow((y - 350 + bend) / 70, 2));
        double light = (cloud - .34) * 2.2 * Math.max(upper, lower);
        double step = light * tones.length + (threshold(x, y) - .5) * .9;
        if (step > .6) {
          int[] colors = space && lower > upper ? cold : tones;
          double wide = Math.min(1, step / 3);
          int below = sky.color(x, y);
          sky.px(x, y, Palette.mix(below, colors[(int) Math.min(colors.length - 1, step)], (space ? .52 : .8) * wide));
        }
      }
    }
    int[] light = ramp("9ca4d4 ccd4f4 ffffff");
    for (int i = 0; i < 240; i++) {
      sky.px(this.random.below(sky.width), 60 + this.random.below(420), light[this.random.below(3)]);
    }
  }
}
