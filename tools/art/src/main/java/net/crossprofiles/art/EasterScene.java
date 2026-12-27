package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Spring meadow with cherry trees and a brook. Five eggs hide between its plants. */
final class EasterScene extends PageScene {

  private static final int[] GRASS = ramp("24601c 3a7c28 54983a 78b850 a4d870 d4f4a0");
  private static final int[] TRUNK = ramp("3c1c1c 6c3c34 9c6450");
  private static final int[] BLOSSOM = ramp("b04c74 d8749c f49cbc fcc4d8 fff0f4");
  private static final int[] LEAF = ramp("1c5020 2c7030 48943c 74b850 acdc78");

  EasterScene(Map<String, BufferedImage> all) {
    super("easter", all);
  }

  void draw() {
    Canvas far = canvas();
    this.heaven(far, 130, "4c9cec 74b8f8 9cd0fc c4e8ff e8f8ff fffbe8");
    // Rays of the sun reach over the whole sky.
    for (int y = 0; y < 150; y++) {
      for (int x = 0; x < WIDE; x++) {
        double turn = Math.atan2(y - 36, x - 60) * 18 / Math.TAU + .6;
        double far2 = Math.hypot(x - 60, y - 36);
        if (Math.floorMod((int) Math.floor(turn), 2) == 0 && far2 > 26 && threshold(x, y) < .3 - far2 / 800) {
          far.px(EDGE + x, DOWN + y, rgb("fffbdc"));
        }
      }
    }
    this.disc(far, 60, 36, 15, ramp("ffe88c fff0a0 fffbd0 ffffff"), false);
    int[] cloud = ramp("b4d8f4 dcf0ff ffffff ffffff");
    for (double[][] balls : new double[][][] {{{150, 40, 9}, {164, 33, 13}, {182, 35, 11}, {197, 41, 8}}, {{276, 56, 8}, {290, 48, 13}, {308, 50, 11}, {322, 57, 8}}, {{228, 24, 6}, {238, 20, 9}, {250, 24, 7}}}) {
      java.util.List<double[]> moved = new java.util.ArrayList<>();
      for (double[] ball : balls) {
        moved.add(new double[] {EDGE + ball[0], DOWN + ball[1], ball[2]});
      }
      Scenery.cloud(far, moved, cloud);
    }
    int haze = rgb("d4ecf0");
    this.range(far, new int[][] {{110, 134, 110}, {250, 128, 120}, {350, 140, 90}}, ramp("6ca4a0 84b8a8 9cccb0 b8dcbc d4ecd0"), null, 0, haze, .35);
    this.layer("far", far);

    Canvas middle = canvas();
    Line back = x -> DOWN + 108 + (int) Math.round(Math.sin(x / 46.0 + .6) * 9 + Math.sin(x / 19.0) * 2);
    this.hill(middle, x -> back.at(Math.min(x, WIDE)), new int[] {GRASS[2], GRASS[3], GRASS[4], GRASS[5]}, .22, true);
    for (int[] at : new int[][] {{18, 30}, {44, 36}, {134, 28}, {226, 34}, {252, 28}, {338, 36}, {360, 30}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], back.at(at[0]) + 3, at[1], TRUNK, at[0] % 4 == 0 ? BLOSSOM : LEAF);
    }
    Buildings.windmill(middle, EDGE + 296, back.at(296) + 3, 42, ramp("a89c8c c8bcac e4dccc fffaf0"), ramp("7c2c34 a84848 d47060"));
    Buildings.house(middle, EDGE + 76, back.at(90) + 3, 34, 16, new Buildings.Style(ramp("8c3c2c b85c40 e08458"), ramp("a8947c c8b498 e4d4b8 fff4e0"), null, false));
    Line front = x -> DOWN + 146 + (int) Math.round(Math.sin(x / 60.0 + 2) * 6 + Math.sin(x / 23.0) * 2);
    this.hill(middle, x -> front.at(Math.min(x, WIDE)), new int[] {GRASS[1], GRASS[2], GRASS[3], GRASS[4], GRASS[5]}, .06, true);
    this.brook(middle, front);
    Buildings.fence(middle, EDGE + 4, EDGE + 118, x -> front.at(x - EDGE) + 5, ramp("6c4c34 9c7450 c8a074 ecd0a4"));
    Buildings.fence(middle, EDGE + 250, EDGE + 364, x -> front.at(x - EDGE) + 5, ramp("6c4c34 9c7450 c8a074 ecd0a4"));
    Scenery.tree(middle, this.random, EDGE + 146, DOWN + 186, 96, TRUNK, BLOSSOM);
    this.flowers(middle, front, 60);
    this.layer("middle", middle);

    Canvas near = canvas();
    Line line = x -> DOWN + 206 + (int) Math.round(Math.sin(x / 38.0 + 1) * 4 - Math.pow(Math.abs(x - 183) / 183.0, 2) * 10);
    for (int x = 0; x < WIDE; x++) {
      for (int y = line.at(x); y < DOWN + HIGH; y++) {
        double light = 4.8 - (y - line.at(x)) * .1 + (this.noise.at(x, y, 26, 8) - .5) * 2.2 + (this.noise.at(x, y, 2, 5) - .5) * 1.4;
        near.px(EDGE + x, y, y == line.at(x) ? GRASS[5] : tone(GRASS, light + threshold(x, y) - .5));
      }
    }
    // Big trunk at the right edge, with one egg behind it.
    Scenery.tree(near, this.random, EDGE + 338, DOWN + 214, 150, TRUNK, BLOSSOM);
    for (int[] bush : new int[][] {{46, 222, 30}, {74, 224, 21}, {20, 222, 24}}) {
      Scenery.bush(near, this.random, EDGE + bush[0], DOWN + bush[1], bush[2], LEAF);
    }
    int[][] tulips = {{176, 4}, {184, 1}, {192, 5}, {200, 0}, {208, 3}, {216, 6}, {224, 2}, {286, 3}, {294, 0}, {104, 2}, {112, 5}};
    int[][] colors = {ramp("5c1020 c02840 f05868 ff98a0 ffdce0"), ramp("6c3c08 d08c18 fcc83c ffe888 fffbdc"), ramp("4c1c5c 9444b8 c880e4 e8bcfc fff4ff"), ramp("7c2c50 d8609c fc9cc4 ffd0e4 ffffff")};
    for (int[] at : tulips) {
      int x = at[0];
      int high = 13 + at[1];
      int ground = line.at(x) + 5;
      near.rect(EDGE + x, ground - high, 1, high, rgb("2c7030"));
      Blooms.leaf(near, EDGE + x, ground, -70, 9, 2.6, ramp("1c4c20 2c7030 48943c 74b850 acdc78 d4f4a0"));
      Blooms.tulip(near, EDGE + x, ground - high - 2, 4.6, (at[1] - 3) * 4, colors[at[1] % 4]);
    }
    for (int i = 0; i < 70; i++) {
      int x = this.random.below(WIDE);
      int y = line.at(x) + 6 + this.random.below(20);
      int petal = rgb(new String[] {"ffffff", "ffe070", "ffb4d0", "c4b0ff"}[this.random.below(4)]);
      near.rect(EDGE + x - 1, y, 3, 1, petal);
      near.rect(EDGE + x, y - 1, 1, 3, petal);
      near.px(EDGE + x, y, rgb("f8b030"));
    }
    this.basket(near, EDGE + 252, DOWN + 222);
    this.layer("near", near);
  }

  /** Narrow brook with stones at its edge. */
  private void brook(Canvas c, Line line) {
    int[] water = ramp("3c84c8 5ca4e4 84c4f8 b8e4ff f0fcff");
    for (int y = line.at(232) + 1; y < DOWN + HIGH; y++) {
      double part = (double) (y - line.at(232)) / 90;
      double middle = 232 + Math.sin(part * 5) * (8 + part * 26);
      double half = 3 + part * 13;
      for (int dx = (int) -half - 2; dx <= half + 2; dx++) {
        int x = (int) Math.round(middle) + dx;
        double wave = this.noise.at(Math.floorMod(x, WIDTH), y, 14, 2) * .6 + this.noise.at(Math.floorMod(x, WIDTH), y, 5, 1) * .4;
        c.px(EDGE + x, y, Math.abs(dx) > half - .5 ? rgb(dx < 0 ? "b8a888" : "8c7c64") : tone(water, wave * 6 - .6));
      }
    }
  }

  private void flowers(Canvas c, Line line, int count) {
    for (int i = 0; i < count; i++) {
      int x = this.random.below(WIDE);
      int y = line.at(x) + 10 + this.random.below(46);
      int petal = rgb(new String[] {"ffffff", "ffe884", "ffc4dc", "d4c4ff"}[i % 4]);
      c.rect(EDGE + x, y, 2, 2, petal);
      c.px(EDGE + x, y + 2, rgb("3a7c28"));
    }
  }

  /** Basket with colorful eggs in green grass. */
  private void basket(Canvas c, int x, int ground) {
    int[] straw = ramp("5c3414 8c5824 bc8440 e4b46c fcdca0");
    Decoration.outlined(c, straw[0], layer -> {
      for (int i = 0; i <= 40; i++) {
        double turn = Math.PI * i / 40;
        layer.rect((int) Math.round(x + 14 - Math.cos(turn) * 12), (int) Math.round(ground - 13 - Math.sin(turn) * 14), 2, 2, straw[i % 4 < 2 ? 3 : 2]);
      }
    });
    int[][] eggs = {{4, 0}, {11, 1}, {18, 2}, {24, 3}};
    for (int[] egg : eggs) {
      EasterEggs.egg(c, x + egg[0], ground - 13, 4.4, egg[1]);
    }
    Decoration.outlined(c, straw[0], layer -> {
      for (int yy = 0; yy < 12; yy++) {
        int inset = yy / 4;
        for (int xx = inset; xx < 29 - inset; xx++) {
          layer.px(x + xx, ground - 11 + yy, straw[Math.floorMod(xx / 3 + yy / 2, 2) == 0 ? 3 : yy < 2 ? 4 : 2]);
        }
      }
    });
  }
}
