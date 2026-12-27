package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Hall out of stone bricks with columns, high windows, lanterns, and a carpet. The cases for the exhibits are pictures of their own. */
final class MuseumScene extends PageScene {

  private static final int[] BRICK = ramp("24222c 3c3a48 56546a 74728a 9896ac c4c2d4");
  private static final int[] MARBLE = ramp("5c5868 8c889c b8b4c4 dcd8e4 f4f2f8 ffffff");
  private static final int[] GOLD = ramp("5c3408 a86c14 e8a830 ffd868 fff4b4");

  MuseumScene(Map<String, BufferedImage> all) {
    super("museum", all);
  }

  void draw() {
    Canvas far = canvas();
    this.heaven(far, 120, "101838 1c2c5c 344c88 6078ac 98a8cc");
    this.stars(far, 120, 100);
    this.disc(far, 183, 62, 12, ramp("5c78b4 c8d4f0 e8eeff ffffff"), true);
    this.layer("far", far);

    Canvas middle = canvas();
    int floor = 186;
    for (int y = 0; y < floor; y++) {
      for (int x = 0; x < WIDE; x++) {
        int row = y / 12;
        int column = Math.floorMod(x + row % 2 * 13, 26);
        boolean gap = y % 12 == 0 || column == 0;
        double stone = Noise.line(row * 5.3 + (x + row % 2 * 13) / 26 * 9.7);
        double light = gap ? .3 : 1.7 + (stone - .5) * 1.4 + (y % 12 == 1 || column == 1 ? .8 : y % 12 == 11 || column == 25 ? -.5 : 0) + (Noise.line(x * .9 + y * 1.7) - .5) * .5;
        for (int lamp : new int[] {60, 183, 306}) {
          light += Math.max(0, 1 - Math.hypot((x - lamp) / 74.0, (y - 52) / 74.0)) * 1.5;
        }
        middle.px(EDGE + x, DOWN + y, tone(BRICK, light + (threshold(x, y) - .5) * .4));
      }
    }
    for (int x : new int[] {122, 184, 246}) {
      this.window(middle, x, 46, 30, 42);
    }
    this.ground(middle, floor);
    this.carpet(middle, floor);
    for (int y = 0; y < 7; y++) {
      middle.rect(EDGE, DOWN + floor - 7 + y, WIDE, 1, MARBLE[y == 0 ? 5 : y < 3 ? 3 : y < 6 ? 2 : 0]);
    }
    middle.rect(EDGE, DOWN + floor - 9, WIDE, 2, GOLD[2]);
    middle.rect(EDGE, DOWN + floor - 9, WIDE, 1, GOLD[4]);
    this.layer("middle", middle);

    Canvas near = canvas();
    for (int x : new int[] {12, 354}) {
      this.column(near, x, 224);
    }
    for (int x : new int[] {-1, 1}) {
      this.rope(near, 183 + x * 118);
    }
    this.layer("near", near);
  }

  private void window(Canvas c, int x, int y, int w, int h) {
    int half = w / 2;
    for (int yy = -half - 4; yy < h + 4; yy++) {
      for (int xx = -half - 4; xx <= half + 4; xx++) {
        double far = yy < 0 ? Math.hypot(xx, yy) : Math.abs(xx);
        if (far > half + 4) {
          continue;
        }
        if (far <= half && yy < h) {
          boolean bar = xx == 0 || yy == h / 3 || yy == h * 2 / 3 || yy == 0;
          if (bar) {
            c.px(EDGE + x + xx, DOWN + y + yy, GOLD[1]);
          } else {
            c.clear(EDGE + x + xx, DOWN + y + yy);
          }
        } else {
          c.px(EDGE + x + xx, DOWN + y + yy, MARBLE[far > half + 3 ? 1 : xx < 0 ? 4 : 2]);
        }
      }
    }
    c.rect(EDGE + x - half - 6, DOWN + y + h + 3, w + 13, 4, MARBLE[3]);
    c.rect(EDGE + x - half - 6, DOWN + y + h + 3, w + 13, 1, MARBLE[5]);
    c.rect(EDGE + x - half - 6, DOWN + y + h + 6, w + 13, 1, MARBLE[0]);
  }

  private void ground(Canvas c, int floor) {
    int[] dark = ramp("1c1a28 2c2a3c 44425a 605e78");
    for (int y = floor; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        double depth = y - floor + 11;
        double tx = (x - 183) / (depth * .62) + 50;
        double ty = 96 / depth;
        boolean light = Math.floorMod((int) Math.floor(tx) + (int) Math.floor(ty), 2) == 0;
        double shine = Math.max(0, 1 - Math.abs(x - 183) / 130.0) * .8;
        c.px(EDGE + x, DOWN + y, light ? tone(MARBLE, 1.7 + shine + (this.noise.at(x, y, 14, 4) - .5) * 1.2 + (threshold(x, y) - .5) * .4) : tone(dark, 1.2 + shine * .8 + (this.noise.at(x, y, 14, 4) - .5) * 1.2));
      }
    }
  }

  private void carpet(Canvas c, int floor) {
    int[] red = ramp("4c0c14 80182c b02c40 d85460");
    for (int y = floor; y < HIGH; y++) {
      int half = 26 + (y - floor) * 3 / 4;
      for (int x = 183 - half; x <= 183 + half; x++) {
        int edge = half - Math.abs(x - 183);
        int color = edge < 2 ? GOLD[2] : edge < 4 ? red[0] : edge < 6 ? GOLD[3] : tone(red, 1.7 + (Math.floorMod(x + y, 3) == 0 ? -.5 : .1) + (threshold(x, y) - .5) * .4);
        c.px(EDGE + x, DOWN + y, color);
      }
    }
  }

  /** Round column with a golden ring at both ends. */
  private void column(Canvas c, int x, int ground) {
    Decoration.outlined(c, rgb("24222c"), layer -> {
      for (int y = 0; y < ground; y++) {
        for (int dx = -11; dx <= 11; dx++) {
          double light = 3.4 - Math.abs(dx + 3) * .24 + (Math.floorMod(dx, 5) == 0 ? -.8 : 0);
          layer.px(EDGE + x + dx, DOWN + y, tone(MARBLE, light));
        }
      }
      for (int[] ring : new int[][] {{ground, 15, 5}, {ground + 5, 17, 7}, {24, 14, 4}, {20, 16, 4}}) {
        for (int y = 0; y < ring[2]; y++) {
          for (int dx = -ring[1]; dx <= ring[1]; dx++) {
            layer.px(EDGE + x + dx, DOWN + ring[0] + y, y == 0 ? MARBLE[5] : tone(MARBLE, 3.6 - Math.abs(dx + 4) * .16));
          }
        }
      }
      layer.rect(EDGE + x - 12, DOWN + ground - 4, 25, 3, GOLD[2]);
      layer.rect(EDGE + x - 12, DOWN + ground - 4, 25, 1, GOLD[4]);
      layer.rect(EDGE + x - 12, DOWN + 28, 25, 3, GOLD[2]);
      layer.rect(EDGE + x - 12, DOWN + 28, 25, 1, GOLD[4]);
    });
  }

  /** Red rope between two golden posts. */
  private void rope(Canvas c, int x) {
    int ground = 230;
    int[] red = ramp("4c0c14 80182c c03448 f07080");
    Decoration.outlined(c, red[0], layer -> {
      for (int i = 0; i <= 44; i++) {
        double at = i / 44.0;
        Skies.dot(layer, EDGE + x - 22 + i, DOWN + ground - 20 + Math.sin(at * Math.PI) * 9, 1.6, red[i % 4 < 2 ? 2 : 3]);
      }
    });
    for (int post : new int[] {x - 22, x + 22}) {
      Decoration.outlined(c, GOLD[0], layer -> {
        layer.rect(EDGE + post - 1, DOWN + ground - 22, 3, 23, GOLD[2]);
        layer.rect(EDGE + post - 1, DOWN + ground - 22, 1, 23, GOLD[4]);
        layer.rect(EDGE + post - 4, DOWN + ground, 9, 3, GOLD[2]);
        layer.rect(EDGE + post - 4, DOWN + ground, 9, 1, GOLD[4]);
        Skies.dot(layer, EDGE + post, DOWN + ground - 24, 2.4, GOLD[3]);
      });
    }
  }

  /** Glass case on a pedestal, a shelf for pictures, and a lantern. */
  static void things(Map<String, BufferedImage> all) {
    Canvas c = new Canvas(74, 88);
    Decoration.outlined(c, rgb("1c1a24"), layer -> {
      // The pedestal with a plate for the name.
      for (int y = 58; y < 86; y++) {
        int half = y < 62 || y > 81 ? 32 : 28;
        for (int x = 37 - half; x <= 37 + half; x++) {
          layer.px(x, y, y == 58 || y == 82 ? MARBLE[5] : tone(MARBLE, 3.4 - (x - 8) * .032 - (y - 58) * .02 + (Noise.line(x * .3 + y * .7) - .5) * .8));
        }
      }
      layer.rect(5, 62, 65, 1, MARBLE[1]);
      layer.rect(13, 66, 49, 12, GOLD[1]);
      layer.rect(14, 67, 47, 10, rgb("2c1c10"));
      layer.rect(13, 66, 49, 1, GOLD[4]);
    });
    for (int[] post : new int[][] {{8, 4, 3, 54}, {63, 4, 3, 54}, {8, 2, 58, 4}, {8, 55, 58, 3}}) {
      c.rect(post[0], post[1], post[2], post[3], GOLD[2]);
      c.rect(post[0], post[1], post[2], 1, GOLD[4]);
      c.rect(post[0], post[1], 1, post[3], GOLD[3]);
      c.rect(post[0] + post[2] - 1, post[1], 1, post[3], GOLD[1]);
    }
    all.put("museum_case", c.image());

    Canvas glass = new Canvas(52, 49);
    for (int i = 0; i < 26; i++) {
      for (int wide : new int[] {0, 1, 2, 5, 6}) {
        int x = 30 - i + wide;
        if (x >= 0 && x < 52 && i < 49) {
          glass.px(x, 4 + i, rgb("ffffff"));
        }
      }
    }
    all.put("museum_glass", glass.image());

    Canvas lantern = new Canvas(16, 30);
    int[] iron = ramp("0c0c14 2c2c3c 4c4c60 74748c");
    lantern.rect(7, 0, 2, 9, iron[2]);
    Decoration.outlined(lantern, iron[0], layer -> {
      layer.rect(4, 9, 8, 3, iron[2]);
      layer.rect(3, 12, 10, 12, iron[1]);
      layer.rect(4, 13, 8, 10, rgb("f8a838"));
      layer.rect(5, 14, 6, 8, rgb("ffd868"));
      layer.rect(6, 15, 4, 6, rgb("fffbe0"));
      layer.rect(3, 24, 10, 2, iron[3]);
    });
    all.put("museum_lantern", lantern.image());
  }
}
