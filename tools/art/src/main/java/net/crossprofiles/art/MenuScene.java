package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Valley in the evening light with a castle, a lake, and balloons. It lies behind the menu and all lists. */
final class MenuScene extends PageScene {

  MenuScene(Map<String, BufferedImage> all) {
    super("menu", all);
  }

  void draw() {
    Canvas far = canvas();
    this.heaven(far, 170, "24306c 44489c 7c64b8 bc80bc f0a4a8 ffcc9c ffe8b8");
    this.stars(far, 90, 60);
    this.disc(far, 250, 104, 16, ramp("ffb870 ffd890 fff0b8 ffffe8"), false);
    int[] cloud = ramp("9c78b4 d09cc0 f8c4c0 ffe8d4");
    for (double[][] balls : new double[][][] {{{40, 54, 8}, {54, 46, 12}, {72, 48, 11}, {86, 55, 8}}, {{296, 44, 7}, {308, 38, 10}, {322, 41, 9}}, {{160, 30, 6}, {170, 26, 8}, {182, 30, 7}}}) {
      java.util.List<double[]> moved = new java.util.ArrayList<>();
      for (double[] ball : balls) {
        moved.add(new double[] {EDGE + ball[0], DOWN + ball[1], ball[2]});
      }
      Scenery.cloud(far, moved, cloud);
    }
    int haze = rgb("f0b8b0");
    this.range(far, new int[][] {{30, 142, 90}, {140, 130, 110}, {330, 134, 100}}, ramp("5c4c8c 7c649c a080ac c4a0bc e4c4cc"), ramp("c4a8cc e8d4e4 fff4f4"), 22, haze, .25);
    this.layer("far", far);

    Canvas middle = canvas();
    int[] grass = ramp("1c3c3c 28584c 3c785c 60a070 98c88c d8ecb0");
    Line back = x -> DOWN + 128 + (int) Math.round(Math.sin(x / 40.0 + 1) * 8);
    this.hill(middle, x -> back.at(Math.min(x, WIDE)), new int[] {grass[1], grass[2], grass[3], grass[4]}, .2, true);
    Buildings.castle(middle, EDGE + 64, back.at(90) + 6, ramp("4c4464 706888 9c94ac c8c0cc f0e8e4"), ramp("5c2444 8c3c5c bc6078"));
    int[] trunk = ramp("2c1420 4c2830 74443c");
    for (int[] at : new int[][] {{12, 34}, {34, 28}, {196, 30}, {216, 36}, {338, 34}, {358, 28}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], back.at(at[0]) + 4, at[1], trunk, at[0] % 4 == 0 ? ramp("6c3c18 a4642c d49444 f4c46c fce8ac") : ramp("143c34 24584c 3c7c5c 64a470 a4d08c"));
    }
    int top = DOWN + 154;
    int[] water = ramp("3c4888 5c68ac 8c8cc4 c4a8cc f4ccc4 fff0d8");
    for (int x = 0; x < WIDE; x++) {
      int shore = top + (int) Math.round(Math.sin(x / 25.0) * 3);
      for (int y = shore; y < DOWN + HIGH; y++) {
        double wave = this.noise.at(x, y, 34, 2) * .6 + this.noise.at(x, y, 9, 1) * .4;
        double sun = Math.max(0, 1 - Math.abs(x - 250) / (16.0 + (y - shore) * .5));
        middle.px(EDGE + x, y, y < shore + 2 ? grass[5] : tone(water, 1.4 + (wave - .5) * 7 + sun * 2.6 + (threshold(x, y) - .5) * .6));
      }
    }
    Props.boat(middle, EDGE + 176, DOWN + 176, ramp("2c1410 54301c 845030 b88050 e4b888"));
    this.layer("middle", middle);

    Canvas near = canvas();
    Line line = x -> DOWN + 208 - (int) Math.round(Math.pow(Math.abs(x - 183) / 183.0, 2) * 18 + Math.sin(x / 22.0) * 2);
    for (int x = 0; x < WIDE; x++) {
      for (int y = line.at(x); y < DOWN + HIGH; y++) {
        double light = 4.2 - (y - line.at(x)) * .09 + (this.noise.at(x, y, 26, 8) - .5) * 2.2 + (this.noise.at(x, y, 2, 5) - .5) * 1.4;
        near.px(EDGE + x, y, y == line.at(x) ? grass[5] : tone(grass, light + threshold(x, y) - .5));
      }
    }
    Scenery.bush(near, this.random, EDGE + 16, DOWN + 214, 26, ramp("143c34 24584c 3c7c5c 64a470 a4d08c"));
    Scenery.bush(near, this.random, EDGE + 350, DOWN + 214, 28, ramp("143c34 24584c 3c7c5c 64a470 a4d08c"));
    this.layer("near", near);
  }
}
