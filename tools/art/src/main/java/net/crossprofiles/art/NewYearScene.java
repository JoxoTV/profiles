package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Town at a frozen lake in the last night of the year. The clock of its tower is just before midnight. */
final class NewYearScene extends PageScene {

  private static final int[] SNOW = ramp("34407c 545ca0 7c84c4 acb4e4 d8dcfa ffffff");
  private static final int[] CAP = ramp("7c88c0 c8d0f4 ffffff");
  private static final int[] FIR = ramp("0a1428 101f3c 18304c 28485c 487c84");

  NewYearScene(Map<String, BufferedImage> all) {
    super("new_year", all);
  }

  void draw() {
    Canvas far = canvas();
    this.heaven(far, 170, "080a20 0e1034 181848 2a205c 482c70 743c78 a4547c");
    this.stars(far, 260, 150);
    int haze = rgb("5c3c74");
    this.range(far, new int[][] {{40, 160, 90}, {150, 150, 96}, {262, 158, 90}, {356, 148, 90}}, ramp("141438 1c1c48 28285c 383470 504488"), ramp("4c4c88 7c78b0 acaad8"), 16, haze, .2);
    this.layer("far", far);

    Canvas middle = canvas();
    Line back = x -> DOWN + 132 + (int) Math.round(Math.sin(x / 40.0) * 4);
    this.forest(middle, back, 90, 14, 30, FIR, CAP);
    this.hill(middle, back, new int[] {SNOW[0], SNOW[1], SNOW[2], SNOW[3]}, 0, false);
    int[] stone = ramp("2c2c48 484868 6c6c90 9494b8");
    int[] brown = ramp("2c1c20 4c3230 744c40 a47858");
    int[][] roofs = {ramp("2c1838 48285c 6c4084"), ramp("401828 6c2838 984450"), ramp("142c48 1c4868 346c94")};
    int[][] houses = {{4, 150, 34, 18, 0, 1}, {46, 144, 28, 16, 1, 0}, {84, 150, 36, 20, 2, 1}, {212, 150, 34, 18, 1, 1}, {256, 144, 28, 16, 0, 0}, {292, 150, 38, 20, 2, 1}, {338, 146, 30, 16, 1, 0}};
    for (int[] at : houses) {
      Buildings.house(middle, EDGE + at[0], DOWN + at[1], at[2], at[3], new Buildings.Style(roofs[at[4]], at[5] == 1 ? brown : stone, CAP, at[5] == 1));
    }
    this.clockTower(middle, EDGE + 166, DOWN + 152, stone, roofs[0]);
    // The lake mirrors the town.
    int top = DOWN + 160;
    int[] ice = ramp("10143c 1c2458 2c3878 4c549c 7c80c4 b4b8ec");
    for (int x = 0; x < WIDE; x++) {
      int shore = top + (int) Math.round(Math.sin(x / 17.0) * 1.6);
      for (int y = shore; y < DOWN + HIGH; y++) {
        double wave = this.noise.at(x, y, 34, 2) * .6 + this.noise.at(x, y, 9, 1) * .4;
        int mirrored = shore - (y - shore) - 2;
        boolean shine = threshold(x, y) < .5 - (y - shore) * .006 && middle.filled(EDGE + x, mirrored);
        int color = tone(ice, 1.2 + (wave - .5) * 7);
        middle.px(EDGE + x, y, y < shore + 2 ? SNOW[5 - (y - shore)] : shine ? Palette.mix(middle.color(EDGE + x, mirrored), ice[1], .45) : color);
      }
    }
    this.layer("middle", middle);

    Canvas near = canvas();
    for (int x = 0; x < WIDE; x++) {
      double side = Math.abs(x - 183) / 183.0;
      int ground = DOWN + 212 - (int) Math.round(Math.pow(side, 2) * 14 + Math.sin(x / 19.0) * 1.6);
      for (int y = ground; y < DOWN + HIGH; y++) {
        double light = 5 - (y - ground) * .13 + (this.noise.at(x, y, 30, 8) - .5) * 2;
        near.px(EDGE + x, y, y == ground ? SNOW[5] : tone(SNOW, light + threshold(x, y) - .5));
      }
    }
    Scenery.fir(near, this.random, EDGE + 4, DOWN + 208, 70, FIR, CAP);
    Scenery.fir(near, this.random, EDGE + 362, DOWN + 208, 74, FIR, CAP);
    int[] iron = ramp("0c0c1c 24243c 3c3c5c 5c5c84 8888b0");
    int[] lamp = ramp("7c4c1c f8a838 ffd868 fffbe0");
    Monuments.lampPost(near, EDGE + 40, DOWN + 208, 40, iron, lamp);
    Monuments.lampPost(near, EDGE + 326, DOWN + 208, 40, iron, lamp);
    this.battery(near, EDGE + 66, DOWN + 220);
    this.battery(near, EDGE + 276, DOWN + 220);
    for (int[] at : new int[][] {{99, 222, 0}, {53, 220, 1}, {262, 222, 2}, {309, 220, 0}}) {
      this.bottle(near, EDGE + at[0], DOWN + at[1], at[2]);
    }
    this.layer("near", near);
  }

  private void clockTower(Canvas c, int x, int ground, int[] stone, int[] roof) {
    int wide = 34;
    int high = 62;
    for (int y = ground - high; y < ground + 3; y++) {
      for (int xx = 0; xx < wide; xx++) {
        boolean gap = Math.floorMod(ground - y, 6) == 0 || Math.floorMod(xx + (ground - y) / 6 * 5, 10) == 0;
        c.px(x + xx, y, tone(stone, (gap ? .8 : 2) + xx * 1.4 / wide - (y < ground - high + 4 ? 1 : 0)));
      }
    }
    c.rect(x - 2, ground - high - 2, wide + 4, 3, stone[3]);
    c.rect(x - 2, ground - high - 4, wide + 4, 2, SNOW[5]);
    for (int row = 0; row < 40; row++) {
      int half = 1 + row * (wide / 2 + 1) / 40;
      for (int dx = -half; dx < half; dx++) {
        boolean snow = Noise.line(row / 5.0 + dx / 7.0) > .52 && dx < half * .5;
        c.px(x + wide / 2 + dx, ground - high - 44 + row, snow ? SNOW[dx < 0 ? 5 : 4] : tone(roof, 1.6 - (double) dx / half + (row % 5 == 4 ? -1 : 0)));
      }
    }
    c.rect(x + wide / 2 - 1, ground - high - 52, 2, 9, rgb("f8c84c"));
    c.rect(x + wide / 2 - 2, ground - high - 50, 4, 2, rgb("ffe894"));
    // Bright dial with golden marks.
    int cx = x + wide / 2;
    int cy = ground - high + 18;
    for (int dy = -20; dy <= 20; dy++) {
      for (int dx = -20; dx <= 20; dx++) {
        double far = Math.hypot(dx, dy);
        if (far <= 13) {
          c.px(cx + dx, cy + dy, far > 12 ? rgb("2c1c10") : far > 10.4 ? rgb(dx + dy < 0 ? "ffe48c" : "c8842c") : rgb(far > 7 ? "fff0c0" : "fffbe8"));
        } else if (far < 20 && threshold(dx, dy) < (20 - far) / 16) {
          c.px(cx + dx, cy + dy, rgb("f8c060"));
        }
      }
    }
    for (int i = 0; i < 12; i++) {
      double turn = i * Math.TAU / 12;
      c.px((int) Math.round(cx + Math.sin(turn) * 8.6), (int) Math.round(cy - Math.cos(turn) * 8.6), rgb("7c4c1c"));
    }
    Plants.branch(c, cx, cy, cx - 1, cy - 4, cx - 2, cy - 7, 1.4, 1.2, ramp("2c1c10 2c1c10 2c1c10"));
    Plants.branch(c, cx, cy, cx - 1, cy - 3, cx - 3, cy - 4, 1.6, 1.4, ramp("2c1c10 2c1c10 2c1c10"));
    Buildings.door(c, cx - 6, ground + 2, 12, 17);
    Buildings.window(c, cx - 3, ground - 27, 6, 7, "ffd870");
  }

  /** Box with a dozen tubes, ready to be lit. */
  private void battery(Canvas c, int x, int ground) {
    Decoration.outlined(c, rgb("140c20"), layer -> {
      for (int i = 0; i < 6; i++) {
        String[] tones = {"f04858 ff9088", "48a0f0 98d8ff", "f8c040 ffe898"};
        int[] tube = ramp(tones[i % 3]);
        layer.rect(x + 2 + i * 4, ground - 17 - i % 2 * 2, 3, 9, tube[0]);
        layer.rect(x + 2 + i * 4, ground - 17 - i % 2 * 2, 1, 9, tube[1]);
      }
      layer.rect(x, ground - 11, 28, 12, rgb("a83454"));
      layer.rect(x, ground - 11, 28, 2, rgb("e46078"));
      layer.rect(x, ground - 1, 28, 2, rgb("742040"));
      for (int i = 0; i < 4; i++) {
        Skies.dot(layer, x + 4 + i * 7, ground - 5, 1.7, rgb("ffd850"));
      }
    });
  }

  /** Rocket in a bottle that stands in the snow. */
  private void bottle(Canvas c, int x, int ground, int color) {
    int[] paper = new int[][] {ramp("8c1428 f03c4c ff8c84"), ramp("1c3c9c 3c8cff 98d8ff"), ramp("581c94 b454ff e4acff")}[color];
    Decoration.outlined(c, rgb("140c20"), layer -> {
      layer.rect(x + 2, ground - 22, 1, 18, rgb("c89c60"));
      layer.rect(x, ground - 28, 5, 11, paper[1]);
      layer.rect(x, ground - 28, 1, 11, paper[2]);
      layer.rect(x + 4, ground - 28, 1, 11, paper[0]);
      layer.rect(x, ground - 24, 5, 2, rgb("ffe070"));
      for (int row = 0; row < 4; row++) {
        layer.rect(x + 2 - row * 3 / 4, ground - 32 + row, 1 + row * 3 / 4 * 2, 1, rgb("ffd850"));
      }
      layer.rect(x - 1, ground - 7, 7, 8, rgb("2c8454"));
      layer.rect(x, ground - 7, 1, 8, rgb("8ce0a8"));
      layer.rect(x + 1, ground - 11, 3, 4, rgb("2c8454"));
    });
  }
}
