package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Village on snowy terraces in the night before Christmas. The doors of the calendar stand on its terraces. */
final class ChristmasScene extends PageScene {

  private static final int[] SNOW = ramp("4c6cac 7494cc a4c0e8 d0e2fa f0f8ff ffffff");
  private static final int[] CAP = ramp("a4bce0 e0ecfc ffffff");
  private static final int[] FIR = ramp("0c2430 143c44 1c5850 307c60 58a878");
  private static final int[] GOLD = ramp("7c4c10 c08018 f0b42c ffdc6c fff8cc");
  private static final int[] LIGHTS = ramp("ff5c50 ffd24a 5cd878 5cb8ff ff8ce0");
  /** Height of the terraces, where the doors stand. The same numbers live in ChristmasPage. */
  static final int[] TERRACES = {80, 122, 164, 206};

  ChristmasScene(Map<String, BufferedImage> all) {
    super("christmas", all);
  }

  void draw() {
    Canvas far = canvas();
    this.heaven(far, 150, "0c1238 141e54 1e3078 32509c 5480bc 88b0d8");
    this.stars(far, 170, 120);
    Canvas lights = new Canvas(WIDE, 130);
    Monuments.aurora(lights, "1c4878 288c98 48c8a0 94f0b4", 84, 1.7);
    for (int y = 0; y < 130; y++) {
      for (int x = 0; x < WIDE; x++) {
        if (lights.filled(x, y) && threshold(x + 1, y + 2) < .62) {
          far.px(EDGE + x, DOWN + y - 14, lights.color(x, y));
        }
      }
    }
    this.disc(far, 318, 46, 15, ramp("5c78b4 c8d4f0 e8eeff ffffff"), true);
    int haze = rgb("7ca4d0");
    this.range(far, new int[][] {{20, 118, 90}, {118, 106, 100}, {236, 112, 96}, {350, 104, 100}}, ramp("243c74 345088 48689c 6484b4 88a4cc"), ramp("7c9ccc b8d0f0 e8f4ff"), 26, haze, .25);
    this.range(far, new int[][] {{66, 96, 110}, {182, 80, 130}, {300, 98, 104}}, ramp("16285c 223c74 345490 4c70a8 7494c4"), ramp("6c90c8 b0ccf0 f0f8ff"), 40, haze, .06);
    this.layer("far", far);

    Canvas middle = canvas();
    Line back = x -> DOWN + 74 + (int) Math.round(Math.abs(x - 183) * .06 + Math.sin(x / 21.0) * 2.5);
    this.forest(middle, back, 86, 14, 28, FIR, CAP);
    this.hill(middle, x -> back.at(Math.min(x, WIDE)), new int[] {SNOW[0], SNOW[1], SNOW[2], SNOW[3], SNOW[4]}, .05, false);
    int[] brown = ramp("4c2c18 744824 9c6c38 c49454");
    int[] roof = ramp("5c2020 8c3430 b85048");
    Buildings.smoke(middle, EDGE + 44, DOWN + 38, ramp("8ca4cc c8d8f0"));
    Buildings.house(middle, EDGE + 14, DOWN + 84, 34, 16, new Buildings.Style(roof, brown, CAP, true));
    Buildings.church(middle, EDGE + 292, DOWN + 84, new Buildings.Style(ramp("243c5c 385880 5480ac"), ramp("6c5c54 948074 bcaa9c dccfc0"), CAP, false));
    // Every terrace covers the feet of the one behind it.
    for (int i = 0; i < TERRACES.length; i++) {
      this.terrace(middle, i);
    }
    this.layer("middle", middle);

    Canvas near = canvas();
    int ground = DOWN + 214;
    for (int x = 0; x < WIDE; x++) {
      int top = ground + (int) Math.round(Math.sin(x / 34.0 + 1) * 4 + Math.sin(x / 13.0) * 1.5 - Math.pow(Math.abs(x - 183) / 183.0, 2) * 12);
      for (int y = top; y < DOWN + HIGH; y++) {
        double light = 5.2 - (y - top) * .11 + (this.noise.at(x, y, 40, 9) - .5) * 2 + (this.noise.at(x, y, 9, 3) - .5);
        near.px(EDGE + x, y, y == top ? SNOW[5] : tone(SNOW, light + threshold(x, y) - .5));
      }
    }
    Scenery.fir(near, this.random, EDGE + 4, DOWN + 218, 62, FIR, CAP);
    Scenery.fir(near, this.random, EDGE + 362, DOWN + 218, 66, FIR, CAP);
    this.christmasTree(near, EDGE + 38, DOWN + 222, 52);
    this.snowman(near, EDGE + 328, DOWN + 226);
    for (int[] at : new int[][] {{58, 224, 0}, {14, 229, 1}, {70, 230, 2}, {50, 234, 3}, {290, 230, 4}, {302, 234, 0}}) {
      this.parcel(near, EDGE + at[0], DOWN + at[1], 9 + at[2] % 3 * 2, at[2]);
    }
    for (int[] at : new int[][] {{96, 226, 1}, {272, 226, -1}}) {
      this.cane(near, EDGE + at[0], DOWN + at[1], at[2]);
    }
    this.layer("near", near);
  }

  /** Step in the hill with a round edge out of snow, and a shaded wall of ice and stone below it. */
  private void terrace(Canvas c, int step) {
    int base = DOWN + TERRACES[step];
    double wild = step * 31;
    for (int x = 0; x < WIDE; x++) {
      double side = Math.abs(x - 183) / 183.0;
      int top = base - 3 + (int) Math.round((Noise.line(wild + x / 24.0) - .5) * 3 + Math.pow(side, 3) * 9);
      int thick = 7 + (int) Math.round(Noise.line(wild + 9 + x / 9.0) * 4 + (Math.floorMod(x + step * 5, 11) == 0 ? 2 : 0));
      for (int y = top; y < DOWN + HIGH; y++) {
        int depth = y - top;
        if (depth < thick) {
          c.px(EDGE + x, y, SNOW[depth == 0 ? 5 : depth < 3 ? 4 : depth < thick - 2 ? 3 : 2]);
        } else {
          double light = 3.6 - (depth - thick) * .09 + (this.noise.at(x, y, 30, 7) - .5) * 2.4 + (this.noise.at(x, y, 7, 3) - .5) * 1.2;
          c.px(EDGE + x, y, tone(SNOW, Math.min(3.4, Math.max(.6, light)) + threshold(x, y) - .5));
        }
        if (depth >= thick && depth < thick + 3 && Math.floorMod(x * 7 + step * 3, 13) < 1) {
          c.px(EDGE + x, y, rgb("dcf0ff"));
        }
      }
    }
  }

  /** Decorated with balls, lights, and a star. */
  private void christmasTree(Canvas c, int x, int ground, int height) {
    Canvas tree = new Canvas(80, height + 14);
    Scenery.fir(tree, this.random, 40, height + 10, height, ramp("0c3428 145038 1c7044 38985c 74cc84"), null);
    tree.outline(rgb("06201c"));
    int[] colors = ramp("e83c3c f8c840 58a8f8 f070c8 f8f8ff");
    for (int row = 0; row < 6; row++) {
      int y = 24 + row * (height - 26) / 6;
      int half = 4 + row * 3;
      for (int i = -half; i <= half; i++) {
        int yy = y + (half * half - i * i) / (half * 3 + 1);
        if (tree.filled(40 + i, yy)) {
          tree.px(40 + i, yy, rgb(Math.floorMod(i, 3) == 0 ? "fff0a0" : "e0a830"));
        }
      }
      for (int i = 0; i < 2 + row / 2; i++) {
        int ball = 40 - half + 2 + i * (half * 2 - 2) / Math.max(1, 1 + row / 2);
        if (tree.filled(ball, y + 6)) {
          Skies.dot(tree, ball, y + 6, 1.8, colors[(row + i * 2) % 5]);
          tree.px(ball - 1, y + 5, rgb("ffffff"));
        }
      }
    }
    Decoration.outlined(tree, GOLD[0], layer -> Shape.fill(layer, Shape.star(40, 9, 7, 3), GOLD, (px, py) -> 3.4 - (px - 40 + py - 9) * .16));
    c.over(tree, x - 40, ground - height - 10);
  }

  /** Friendly snowman with a hat, a scarf, and arms out of twigs. */
  private void snowman(Canvas c, int x, int ground) {
    int[] white = ramp("6c84bc a4bce4 d4e4fa f4f9ff ffffff");
    int edge = rgb("24345c");
    for (int side : new int[] {-1, 1}) {
      Plants.branch(c, x + side * 8, ground - 19, x + side * 13, ground - 22, x + side * 17, ground - 26, 1.2, 1, ramp("4c2c18 6c4428 6c4428"));
      Plants.branch(c, x + side * 14, ground - 24, x + side * 16, ground - 23, x + side * 18, ground - 22, 1, 1, ramp("4c2c18 6c4428 6c4428"));
    }
    for (double[] ball : new double[][] {{0, -9, 11, 10}, {0, -23, 8, 7.4}, {0, -35, 6.6, 6.2}}) {
      Decoration.outlined(c, edge, layer -> Shape.fill(layer, Shape.ellipse(x + ball[0], ground + ball[1], ball[2], ball[3]), white, (px, py) -> 3.2 - (px - x + py - ground - ball[1]) * .13));
    }
    int coal = rgb("1c2030");
    for (int[] at : new int[][] {{-3, -37}, {2, -37}, {0, -24}, {0, -20}, {0, -11}}) {
      c.rect(x + at[0], ground + at[1], 2, 2, coal);
    }
    for (int i = 0; i < 5; i++) {
      c.px(x - 2 + i, ground - 32 + (i == 0 || i == 4 ? -1 : 0), coal);
    }
    c.rect(x + 1, ground - 35, 5, 2, rgb("f08828"));
    c.px(x + 6, ground - 35, rgb("ffb060"));
    Decoration.outlined(c, rgb("4c0810"), layer -> {
      layer.rect(x - 6, ground - 30, 13, 3, rgb("d02c38"));
      layer.rect(x - 6, ground - 30, 13, 1, rgb("ff7480"));
      layer.rect(x + 3, ground - 27, 3, 8, rgb("d02c38"));
      layer.rect(x + 3, ground - 21, 3, 1, rgb("ffffff"));
    });
    Decoration.outlined(c, rgb("0c0c18"), layer -> {
      layer.rect(x - 8, ground - 42, 17, 2, rgb("34344c"));
      layer.rect(x - 5, ground - 51, 11, 9, rgb("34344c"));
      layer.rect(x - 5, ground - 51, 2, 9, rgb("5c5c7c"));
      layer.rect(x - 5, ground - 44, 11, 2, rgb("d02c38"));
    });
  }

  void parcel(Canvas c, int x, int ground, int size, int kind) {
    int[][] papers = {ramp("6c1018 b82430 e84848 ff8878"), ramp("103c6c 2068b0 409ce0 8cd0ff"), ramp("104c28 208844 44bc64 94e894"), ramp("4c1c6c 8038ac b064dc dca4ff"), ramp("7c4808 c88018 f4b434 ffe08c")};
    int[] bows = ramp("ffd850 ff5058 ffd850 6cd8f8 e83c48");
    int[] paper = papers[kind];
    int high = size * 3 / 4;
    c.rect(x - 1, ground - high - 1, size + 2, high + 2, paper[0]);
    for (int yy = 0; yy < high; yy++) {
      for (int xx = 0; xx < size; xx++) {
        c.px(x + xx, ground - high + yy, paper[yy < 2 ? 3 : xx > size * 2 / 3 ? 1 : 2]);
      }
    }
    int middle = x + size / 2;
    c.rect(middle, ground - high, 2, high, bows[kind]);
    c.rect(x, ground - high / 2 - 1, size, 1, bows[kind]);
    c.rect(middle - 2, ground - high - 3, 2, 2, bows[kind]);
    c.rect(middle + 2, ground - high - 3, 2, 2, bows[kind]);
    c.rect(middle, ground - high - 2, 2, 1, bows[kind]);
  }

  private void cane(Canvas c, int x, int ground, int way) {
    Decoration.outlined(c, rgb("5c1020"), layer -> {
      for (int i = 0; i < 30; i++) {
        double y = ground - i;
        double xx = x;
        if (i > 20) {
          double turn = (i - 20) / 10.0 * Math.PI;
          xx = x + way * (4 - Math.cos(turn) * 4);
          y = ground - 20 - Math.sin(turn) * 4;
        }
        layer.rect((int) Math.round(xx), (int) Math.round(y), 3, 1, rgb(i / 3 % 2 == 0 ? "f04050" : "ffffff"));
      }
    });
  }

  static int light(int i) {
    return LIGHTS[Math.floorMod(i, LIGHTS.length)];
  }
}
