package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Cozy room out of wood for the animal, with a big window, a fire, plants, and toys. */
final class PetScene extends PageScene {

  private static final int[] WOOD = ramp("3c1c0c 6c3c1c 945a2c b87c44 dca468 f4cc94");
  private static final int[] DARK = ramp("200e08 3c1e10 5a3018 784624 986038");

  PetScene(Map<String, BufferedImage> all) {
    super("pets", all);
  }

  void draw() {
    Canvas far = canvas();
    // What one sees through the window.
    this.heaven(far, 130, "5c9cec 84bcf8 b0dcfc dcf4ff fff4dc");
    this.disc(far, 108, 52, 10, ramp("ffe88c fff0a0 fffbd0 ffffff"), false);
    int haze = rgb("d4ecf4");
    this.range(far, new int[][] {{58, 124, 70}, {120, 130, 70}}, ramp("6c94b4 84acc4 a0c4d4 c0dce4 e0f0f4"), ramp("b4d0e8 e4f0fc ffffff"), 14, haze, .3);
    int[] grass = ramp("2c7030 48943c 74b850 a4d870 d4f4a0");
    Line hill = x -> DOWN + 100 + (int) Math.round(Math.sin(x / 20.0) * 4);
    this.hill(far, x -> hill.at(Math.min(x, WIDE)), grass, .1, true);
    for (int[] at : new int[][] {{44, 26}, {68, 32}, {132, 28}}) {
      Scenery.tree(far, this.random, EDGE + at[0], hill.at(at[0]) + 3, at[1], ramp("3c1c1c 6c3c34 9c6450"), at[0] == 68 ? ramp("b04c74 d8749c f49cbc fcc4d8 fff0f4") : ramp("1c5020 2c7030 48943c 74b850 acdc78"));
    }
    this.layer("far", far);

    Canvas middle = canvas();
    int floor = 178;
    for (int y = 0; y < floor; y++) {
      for (int x = 0; x < WIDE; x++) {
        int plank = y / 15;
        double grain = Noise.line(x / 21.0 + plank * 9.3) + Noise.line(x / 6.0 + y * 1.9) * .4;
        int row = y % 15;
        double light = (row == 0 ? .2 : row == 1 ? 2.6 : row == 14 ? .9 : 1.7) + (grain > .95 ? -.6 : grain < .4 ? .5 : 0);
        double lamp = Math.max(0, 1 - Math.hypot(x - 96, y - 96) / 210);
        middle.px(EDGE + x, DOWN + y, tone(DARK, light + lamp * 1.1 + (threshold(x, y) - .5) * .5));
      }
    }
    for (int y = floor; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        int depth = y - floor;
        double wide = 26 + depth * .5;
        double place = (x - 183) / wide + 40;
        int board = (int) Math.floor(place);
        boolean seam = place - board < 1.6 / wide || depth == 0;
        double grain = Noise.line(y / 9.0 + board * 7.7) + Noise.line(x / 3.0 + y / 13.0) * .35;
        middle.px(EDGE + x, DOWN + y, seam ? WOOD[0] : tone(WOOD, 2.1 + depth * .02 + (grain > .9 ? -.7 : grain < .4 ? .6 : 0) + (board % 3 == 0 ? .5 : 0) + (threshold(x, y) - .5) * .4));
      }
    }
    middle.rect(EDGE, DOWN + floor - 5, WIDE, 5, WOOD[1]);
    middle.rect(EDGE, DOWN + floor - 5, WIDE, 1, WOOD[4]);
    middle.rect(EDGE, DOWN + floor - 1, WIDE, 1, WOOD[0]);
    this.window(middle, 38, 44, 106, 72);
    this.shelf(middle, 8, 92, 24);
    this.rug(middle, 86, 212, 74, 19);
    this.basket(middle, EDGE + 18, DOWN + 206);
    this.layer("middle", middle);

    Canvas near = canvas();
    this.plant(near, EDGE + 6, DOWN + 236, 46);
    this.toys(near);
    this.layer("near", near);
  }

  private void window(Canvas c, int x, int y, int w, int h) {
    for (int yy = y; yy < y + h; yy++) {
      for (int xx = x; xx < x + w; xx++) {
        c.clear(EDGE + xx, DOWN + yy);
      }
    }
    int[] frame = WOOD;
    for (int[] bar : new int[][] {{x - 6, y - 6, w + 12, 6}, {x - 6, y + h, w + 12, 6}, {x - 6, y - 6, 6, h + 12}, {x + w, y - 6, 6, h + 12}, {x + w / 2 - 2, y, 4, h}, {x, y + h / 2 - 2, w, 4}}) {
      c.rect(EDGE + bar[0], DOWN + bar[1], bar[2], bar[3], frame[3]);
      c.rect(EDGE + bar[0], DOWN + bar[1], bar[2], 1, frame[5]);
      c.rect(EDGE + bar[0], DOWN + bar[1] + bar[3] - 1, bar[2], 1, frame[1]);
      c.rect(EDGE + bar[0], DOWN + bar[1], 1, bar[3], frame[4]);
      c.rect(EDGE + bar[0] + bar[2] - 1, DOWN + bar[1], 1, bar[3], frame[1]);
    }
    c.rect(EDGE + x - 11, DOWN + y + h + 6, w + 22, 4, frame[4]);
    c.rect(EDGE + x - 11, DOWN + y + h + 9, w + 22, 1, frame[0]);
    // Curtains at both sides.
    int[] cloth = ramp("5c1c2c 8c3040 b84c54 dc7470 f8a898");
    for (int side = 0; side < 2; side++) {
      for (int yy = -12; yy < h + 12; yy++) {
        int wide = 15 - (int) Math.round(Math.sin(Math.max(0, yy) / (double) h * Math.PI) * 6) + (yy > h - 6 ? 2 : 0);
        for (int i = 0; i < wide; i++) {
          int px = side == 0 ? x - 13 + i : x + w + 12 - i;
          double fold = Math.sin(i * 1.5 + yy * .03) * .9;
          c.px(EDGE + px, DOWN + y + yy, tone(cloth, 2.1 + fold - (yy > h + 9 ? 1 : 0)));
        }
      }
    }
    c.rect(EDGE + x - 18, DOWN + y - 14, w + 36, 3, rgb("c89038"));
    c.rect(EDGE + x - 18, DOWN + y - 14, w + 36, 1, rgb("ffdc80"));
    for (int end : new int[] {x - 20, x + w + 17}) {
      c.rect(EDGE + end, DOWN + y - 15, 4, 5, rgb("e8b048"));
    }
  }

  private void shelf(Canvas c, int x, int y, int w) {
    c.rect(EDGE + x - 2, DOWN + y, w, 3, WOOD[4]);
    c.rect(EDGE + x - 2, DOWN + y + 2, w, 2, WOOD[1]);
    int[] books = ramp("b83c3c 3c74b8 48a058 d8a030 8c50b0");
    for (int i = 0; i < 5; i++) {
      int high = 9 + i * 5 % 4;
      c.rect(EDGE + x + i * 4, DOWN + y - high, 3, high, books[i]);
      c.rect(EDGE + x + i * 4, DOWN + y - high + 2, 3, 1, rgb("ffe8a0"));
      c.rect(EDGE + x + i * 4, DOWN + y - high, 1, high, Palette.mix(books[i], rgb("ffffff"), .35));
    }
  }

  private void rug(Canvas c, int x, int y, int rx, int ry) {
    int[][] rings = {ramp("5c1c2c 8c3040 b84c54 dc7470"), ramp("7c5c2c c89c50 ecc87c fce8b0"), ramp("1c4c5c 2c7c8c 4cacb4 88dcd8"), ramp("7c5c2c c89c50 ecc87c fce8b0"), ramp("5c1c2c 8c3040 b84c54 dc7470")};
    for (int dy = -ry; dy <= ry; dy++) {
      for (int dx = -rx; dx <= rx; dx++) {
        double far = Math.hypot((double) dx / rx, (double) dy / ry);
        if (far <= 1) {
          int[] tones = rings[Math.min(4, (int) ((1 - far) * 6))];
          c.px(EDGE + x + dx, DOWN + y + dy, tone(tones, 1.8 + (Math.floorMod(dx + dy * 2, 3) == 0 ? -.6 : .2) + (threshold(dx, dy) - .5) * .5 - (far > .97 ? 1.2 : 0)));
        }
      }
    }
    for (int i = -rx; i <= rx; i += 5) {
      int edge = (int) Math.round(ry * Math.sqrt(1 - Math.pow((double) i / (rx + 1), 2)));
      c.rect(EDGE + x + i, DOWN + y + edge, 1, 3, rgb("fce8b0"));
    }
  }

  /** Basket with a pillow, where a tired animal can sleep. */
  private void basket(Canvas c, int x, int ground) {
    int[] straw = ramp("5c3414 8c5824 bc8440 e4b46c fcdca0");
    int[] pillow = ramp("2c3c74 4c68ac 7c9cdc b0ccf8 e4f0ff");
    Decoration.outlined(c, straw[0], layer -> {
      Shape.smooth(layer, Shape.ellipse(x, ground - 10, 22, 8), straw, (px, py) -> 1.6);
      Shape.smooth(layer, Shape.ellipse(x, ground - 10, 18, 5.6), pillow, (px, py) -> 2.6 - (py - ground + 10) * .2);
      for (int yy = 0; yy < 11; yy++) {
        int half = 22 - yy / 3;
        for (int xx = -half; xx <= half; xx++) {
          int low = (int) Math.round(Math.sqrt(1 - Math.pow((double) xx / (half + 1), 2)) * 5);
          layer.px(x + xx, ground - 13 + yy + low, straw[Math.floorMod(xx / 3 + yy / 2, 2) == 0 ? 3 : yy < 2 ? 4 : 2]);
        }
      }
    });
  }

  private void plant(Canvas c, int x, int ground, int high) {
    int[] pot = ramp("5c2414 8c3c20 bc5c34 e08858 f8bc90");
    int[] leaf = ramp("0c3018 1c5c30 38883c 64b44c a0dc70 d4f4a4");
    for (int i = 0; i < 11; i++) {
      double turn = 200 + i * 14;
      Blooms.leaf(c, x + 6 + (i - 5) * .8, ground - 18, turn, high * (.5 + i * 7 % 5 * .08), 7, leaf);
    }
    Decoration.outlined(c, pot[0], layer -> {
      for (int yy = 0; yy < 18; yy++) {
        int half = 11 - yy / 4;
        for (int xx = -half; xx <= half; xx++) {
          layer.px(x + 6 + xx, ground - 18 + yy, pot[yy < 4 ? 4 : xx < -half / 2 ? 4 : xx > half / 2 ? 1 : 2]);
        }
      }
    });
  }

  private void toys(Canvas c) {
    int[] red = ramp("4c0810 a81c2c e03c48 ff7c80 ffc4c0");
    Decoration.outlined(c, red[0], layer -> Shape.smooth(layer, Shape.ellipse(EDGE + 152, DOWN + 222, 7, 7), red, (x, y) -> 2.8 - (x - EDGE - 152 + y - DOWN - 222) * .16));
    c.rect(EDGE + 146, DOWN + 221, 13, 2, rgb("fff4e0"));
    // A ball of wool with a loose thread.
    int[] wool = ramp("1c4c5c 2c7c8c 4cacb4 88dcd8 d8fcf4");
    Decoration.outlined(c, wool[0], layer -> Shape.smooth(layer, Shape.ellipse(EDGE + 40, DOWN + 228, 6, 5.6), wool, (x, y) -> 2.6 - (y - DOWN - 228) * .2 + (Math.floorMod((int) (x + y * 1.4), 4) == 0 ? -1 : 0)));
    for (int i = 0; i < 26; i++) {
      c.px(EDGE + 45 + i, DOWN + 231 + (int) Math.round(Math.sin(i / 3.6) * 2), wool[2]);
    }
  }
}
