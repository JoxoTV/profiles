package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Small things that make the landscapes behind the website come alive. Every place is the lower middle of a thing. */
final class Props {

  private static final String BAT = """
      k.........k
      kk..k.k..kk
      kkkkkkkkkkk
      .kkkkkkkkk.
      .k.kkkkk.k.
      ....kkk....
      .....k.....
      """;

  private static final String BIRD = """
      kk.....kk
      .kkk.kkk.
      ...kkk...
      ....k....
      """;

  private static final String BUTTERFLY = """
      .oo...oo.
      oWoo.ooWo
      ooookoooo
      .oookooo.
      ..odkdo..
      .od.k.do.
      """;

  private Props() {
  }

  // --- things in the air ---

  static void bat(Canvas c, int x, int y, String color, boolean turned) {
    c.stamp(BAT, Map.of('k', rgb(color)), x, y, turned);
  }

  static void bird(Canvas c, int x, int y, String color) {
    c.stamp(BIRD, Map.of('k', rgb(color)), x, y);
  }

  static void butterfly(Canvas c, int x, int y, String colors) {
    c.stamp(BUTTERFLY, key("koWd", colors), x, y);
  }

  private static final double[][] CLOUD = {{15, 34, 12}, {33, 24, 17}, {59, 21, 20}, {84, 27, 16}, {104, 34, 12}, {114, 38, 8}, {24, 38, 10}, {37, 38, 10}, {49, 40, 10}, {64, 40, 10}, {78, 38, 11}, {92, 39, 9}};

  /**
   * One flat cloud like the ones that fly over the website.
   *
   * @param x its middle
   * @param tones four colors from the shadow to the light
   * @param edge color of a thin line at its upper edge
   */
  static void cloud(Canvas c, double x, double y, double size, int[] tones, int edge, boolean turned) {
    List<double[]> balls = new ArrayList<>();
    for (double[] ball : CLOUD) {
      balls.add(new double[] {x + (turned ? 62 - ball[0] : ball[0] - 62) * size, y + (ball[1] - 26) * size, ball[2] * size});
    }
    Canvas layer = c.blank();
    Scenery.cloud(layer, balls, tones);
    rim(layer, edge, .8);
    c.over(layer);
  }

  /** Kite with a long tail of ribbons. */
  static void kite(Canvas c, int x, int y, int size, String color, String other) {
    int[] ribbons = {rgb(color), rgb(other)};
    Decoration.outlined(c, rgb("24466c"), layer -> {
      for (int row = -size; row <= size * 3 / 2; row++) {
        int half = row < 0 ? size + row : size - row * 2 / 3;
        for (int dx = -half; dx <= half; dx++) {
          int base = dx < 0 == row < 0 ? ribbons[0] : ribbons[1];
          layer.px(x + dx, y + row, dx == 0 || row == 0 ? rgb("fff8e8") : dx + row < 0 ? mix(base, 0xffffff, .22) : mix(base, rgb("28406c"), .1));
        }
      }
      for (int row = 0; row < size * 3; row++) {
        int px = x + (int) Math.round(Math.sin(row * .34) * 3) - row / 3;
        layer.px(px, y + size * 3 / 2 + row, rgb("f4fcff"));
        if (row % 7 == 4) {
          layer.rect(px - 2, y + size * 3 / 2 + row - 1, 2, 3, ribbons[row / 7 % 2]);
          layer.rect(px + 1, y + size * 3 / 2 + row - 1, 2, 3, ribbons[row / 7 % 2]);
        }
      }
    });
  }

  /** Round station in space with two wings that collect light. */
  static void satellite(Canvas c, int x, int y) {
    Decoration.outlined(c, rgb("10121e"), layer -> {
      for (int side : new int[] {-1, 1}) {
        for (int dx = 5; dx < 24; dx++) {
          for (int dy = -5; dy <= 5; dy++) {
            int color = dx % 6 == 4 || dy == 0 ? rgb("a8c4ec") : rgb(dx + dy * side < 14 ? "3c68b8" : "2c4c94");
            layer.px(x + side * dx, y + dy, Math.abs(dy) == 5 ? rgb("d4dcf4") : color);
          }
        }
        layer.rect(x + side * 5 - 1, y - 1, 3, 2, rgb("9ca0c0"));
      }
      Shape.fill(layer, Shape.ellipse(x, y, 5, 7), ramp("6c7094 a8acc8 dcdff0 ffffff"), (px, py) -> 2.2 - (px - x + (py - y) * .4) * .3);
      layer.rect(x, y - 13, 1, 6, rgb("d4d8ec"));
      layer.rect(x - 1, y - 14, 3, 2, rgb("ff6c64"));
    });
  }

  // --- things on the ground ---

  static void pumpkin(Canvas c, int x, int ground, int size, boolean face) {
    int[] skin = ramp("7c2c08 b84c0c e87818 ffa030 ffcc70");
    int high = size * 3 / 4;
    Decoration.outlined(c, rgb("3c1408"), layer -> {
      for (int dy = -high; dy <= high; dy++) {
        for (int dx = -size; dx <= size; dx++) {
          if (Math.pow((double) dx / size, 2) + Math.pow((double) dy / high, 2) <= 1) {
            double rib = Math.abs(Math.sin(Math.asin((double) dx / (size + 1)) * 4.2 + 1.57));
            layer.px(x + dx, ground - high + dy, tone(skin, 2.7 + rib * 1.1 - (dx + dy * 1.3) * 1.3 / size + (threshold(x + dx, dy) - .5) * .5));
          }
        }
      }
      layer.rect(x - 1, ground - high * 2 - 3, 3, 4, rgb("4c7028"));
      layer.rect(x + 1, ground - high * 2 - 4, 3, 2, rgb("80a840"));
    });
    if (face) {
      for (int side : new int[] {-1, 1}) {
        for (int row = 0; row < 3; row++) {
          c.rect(x + side * size / 2 - row, ground - high - 3 + row, row * 2 + 1, 1, rgb("ffe880"));
        }
      }
      for (int dx = -size / 2; dx <= size / 2; dx++) {
        c.rect(x + dx, ground - high / 2 - 1 - Math.abs(dx) / 3, 1, Math.floorMod(dx, 3) == 0 ? 1 : 2, rgb("ffe880"));
      }
    }
  }

  /** Round bale of straw. */
  static void bale(Canvas c, int x, int ground, int r) {
    int[] straw = ramp("8a5a18 b88428 dcac40 f4d068 fff0a4");
    Decoration.outlined(c, rgb("4c300c"), layer -> {
      for (int dy = -r; dy <= r; dy++) {
        for (int dx = -r; dx <= r + r / 2; dx++) {
          double far = Math.hypot(dx, dy);
          boolean front = far <= r;
          if (front || dx > 0 && Math.hypot(dx - r * .5, dy) <= r) {
            double turn = front ? Math.sin(far * 1.5 + Math.atan2(dy, dx)) * .9 : Math.sin(dy * 1.7) * .5 - .9;
            layer.px(x + dx, ground - r + dy, tone(straw, 2.4 + turn - (double) dy / r));
          }
        }
      }
    });
  }

  /** Rowing boat on the water, with a lamp at its bow. */
  static void boat(Canvas c, int x, int water, int[] wood) {
    Decoration.outlined(c, wood[0], layer -> {
      for (int row = 0; row < 8; row++) {
        int half = 23 - row * row / 5;
        for (int dx = -half; dx <= half; dx++) {
          int up = dx * dx / 130;
          layer.px(x + dx, water - 8 + row - up, tone(wood, row == 0 ? 4 : row == 3 || row == 6 ? 1.2 : 2.6 - dx * .02));
        }
      }
      layer.rect(x - 9, water - 9, 5, 2, wood[1]);
      layer.rect(x + 6, water - 9, 5, 2, wood[1]);
      layer.rect(x + 20, water - 22, 1, 11, wood[2]);
      layer.rect(x + 16, water - 23, 5, 1, wood[2]);
      layer.rect(x + 15, water - 21, 4, 5, rgb("ffd870"));
      layer.rect(x + 16, water - 20, 2, 3, rgb("fffbe0"));
    });
  }

  /** Wooden way that leads from the land over the water. */
  static void jetty(Canvas c, int from, int to, int y, int[] wood) {
    for (int x = from; x < to; x++) {
      c.rect(x, y, 1, 1, wood[4]);
      c.rect(x, y + 1, 1, 3, Math.floorMod(x, 6) == 0 ? wood[1] : wood[3]);
      c.rect(x, y + 4, 1, 1, wood[0]);
      if (Math.floorMod(x - from, 18) < 3) {
        c.rect(x, y - 5, 1, 17, wood[Math.floorMod(x - from, 18) == 0 ? 3 : 1]);
      }
    }
  }

  /** Car with six wheels that drives over a moon. */
  static void rover(Canvas c, int x, int ground) {
    Decoration.outlined(c, rgb("24263c"), layer -> {
      layer.rect(x - 15, ground - 14, 30, 6, rgb("dcdff0"));
      layer.rect(x - 15, ground - 14, 30, 2, rgb("ffffff"));
      layer.rect(x - 15, ground - 9, 30, 1, rgb("8488a8"));
      layer.rect(x - 13, ground - 19, 17, 2, rgb("78acdc"));
      layer.rect(x - 13, ground - 18, 17, 2, rgb("3c68b8"));
      layer.rect(x - 6, ground - 17, 2, 3, rgb("9ca0c0"));
      layer.rect(x + 10, ground - 25, 2, 11, rgb("b4b8d0"));
      layer.rect(x + 7, ground - 28, 8, 4, rgb("f4f6ff"));
      layer.rect(x + 12, ground - 27, 2, 2, rgb("2c4c84"));
      for (int wheel : new int[] {-12, 0, 12}) {
        Shape.fill(layer, Shape.ellipse(x + wheel, ground - 4, 4, 4), ramp("34364c 54587c 9094b4"), (px, py) -> Math.hypot(px - x - wheel, py - ground + 4) < 1.6 ? 2 : 1 - (py - ground + 4) * .2);
      }
    });
  }

  /** Lantern with white light on an iron post. */
  static void lantern(Canvas c, int x, int ground, int high, int[] iron, int[] light) {
    for (int dy = -13; dy <= 13; dy++) {
      for (int dx = -13; dx <= 13; dx++) {
        double far = Math.hypot(dx, dy);
        if (far < 13 && threshold(x + dx, dy) < (13 - far) / 26) {
          c.px(x + dx, ground - high + 4 + dy, light[0]);
        }
      }
    }
    Decoration.outlined(c, iron[0], layer -> {
      layer.rect(x, ground - high + 9, 2, high - 9, iron[2]);
      layer.rect(x - 2, ground - 3, 6, 3, iron[3]);
      layer.rect(x - 3, ground - high, 8, 9, iron[1]);
      layer.rect(x - 2, ground - high + 1, 6, 7, light[1]);
      layer.rect(x - 1, ground - high + 2, 4, 5, light[2]);
      layer.rect(x - 2, ground - high - 2, 6, 2, iron[3]);
      layer.rect(x, ground - high - 4, 2, 2, iron[2]);
    });
  }

  /** Man out of straw who watches over the field. */
  static void scarecrow(Canvas c, int x, int ground) {
    int[] straw = ramp("8a5a18 b88428 dcac40 f4d068 fff0a4");
    Decoration.outlined(c, rgb("34180a"), layer -> {
      layer.rect(x - 1, ground - 40, 3, 41, rgb("744824"));
      layer.rect(x - 18, ground - 34, 37, 3, rgb("8c5c30"));
      for (int row = 0; row < 16; row++) {
        int half = 7 + row / 5;
        for (int dx = -half; dx <= half; dx++) {
          layer.px(x + dx, ground - 36 + row, rgb(dx == 0 && row % 4 == 1 ? "ffd860" : Math.floorMod(dx, 5) == 0 || row % 5 == 3 ? "842c28" : dx < 2 ? "cc4c3c" : "a83830"));
        }
      }
      for (int side : new int[] {-1, 1}) {
        layer.rect(side < 0 ? x - 15 : x + 8, ground - 36, 8, 7, rgb(side < 0 ? "cc4c3c" : "a83830"));
        for (int i = 0; i < 4; i++) {
          layer.rect(side < 0 ? x - 19 + i : x + 16 + i, ground - 35 + i * 2, 3, 1, straw[2 + i % 3]);
        }
      }
      for (int dx = -8; dx <= 8; dx += 2) {
        layer.rect(x + dx, ground - 20, 1, 3 + Math.floorMod(dx, 3), straw[2 + Math.floorMod(dx, 3)]);
      }
      Shape.fill(layer, Shape.ellipse(x, ground - 43, 7, 6.5), straw, (px, py) -> 3.2 - (px - x + py - ground + 43) * .16);
      layer.rect(x - 11, ground - 50, 23, 2, straw[1]);
      layer.rect(x - 11, ground - 50, 23, 1, straw[3]);
      layer.rect(x - 6, ground - 56, 13, 6, straw[2]);
      layer.rect(x - 6, ground - 56, 8, 1, straw[4]);
      layer.rect(x - 6, ground - 52, 13, 2, rgb("4c78b0"));
    });
    for (int eye : new int[] {-4, 2}) {
      c.rect(x + eye, ground - 45, 2, 2, rgb("34180a"));
    }
    c.rect(x - 3, ground - 40, 6, 1, rgb("6c3414"));
  }

  /** Toy windmill on a stick. */
  static void pinwheel(Canvas c, int x, int ground, int high, int r, String color, String other) {
    int[] colors = {rgb(color), rgb(other)};
    int middle = ground - high;
    Decoration.outlined(c, rgb("1c4058"), layer -> {
      layer.rect(x, middle, 2, high, rgb("e8d4a8"));
      layer.rect(x + 1, middle, 1, high, rgb("b89868"));
      for (int dy = -r; dy <= r; dy++) {
        for (int dx = -r; dx <= r; dx++) {
          double far = Math.hypot(dx, dy);
          double turn = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dy, dx)) + far * 5), 90) / 90.0;
          if (far <= r * (.55 + turn * .5) && far <= r + .3) {
            int blade = Math.floorMod((int) Math.floor((Math.toDegrees(Math.atan2(dy, dx)) + far * 5) / 90), 4);
            layer.px(x + dx, middle + dy, turn > .72 ? mix(colors[blade % 2], 0xffffff, .5) : turn < .3 ? mix(colors[blade % 2], rgb("28406c"), .3) : colors[blade % 2]);
          }
        }
      }
      layer.rect(x, middle, 2, 2, rgb("fff4c0"));
    });
  }

  // --- light ---

  /** Bright line along the upper edges of everything, because the light comes from behind. */
  static void rim(Canvas c, int color, double power) {
    Canvas before = c.blank();
    before.over(c);
    for (int y = 1; y < c.height; y++) {
      for (int x = 1; x < c.width - 1; x++) {
        if (before.filled(x, y) && (!before.filled(x, y - 1) || !before.filled(x + 1, y) && x != Landscape.EDGE + Landscape.WIDTH - 1)) {
          c.px(x, y, mix(before.color(x, y), color, power));
        }
      }
    }
  }

  /**
   * Everything above the water shows up in it again, upside down and torn into stripes by the waves.
   *
   * @param plain the same picture before anything was drawn over the water
   * @param line height at which the reflection starts
   */
  static void mirror(Canvas c, Canvas plain, int line, double power) {
    Canvas before = c.blank();
    before.over(c);
    for (int y = line; y < c.height; y++) {
      double fade = power * (1 - (double) (y - line) / (c.height - line));
      for (int x = 0; x < c.width; x++) {
        int from = line - (int) ((y - line) * 1.15) - 1;
        int side = x + (int) Math.round(Math.sin(y * 1.9 + x * .02) * (1 + (y - line) * .04));
        boolean water = plain.filled(x, y) && before.color(x, y) == plain.color(x, y);
        if (!water || from < 0 || side < 0 || side >= c.width || !before.filled(side, from) || plain.filled(side, from) && before.color(side, from) == plain.color(side, from)) {
          continue;
        }
        if (Noise.line(y * .8 + x / 37.0) > .24) {
          c.px(x, y, mix(before.color(x, y), before.color(side, from), fade));
        }
      }
    }
  }

  /** Thin fog that lies over the lower part of a picture, in stripes that get denser on their way down. */
  static void fog(Canvas c, Noise noise, int from, int to, int color, double power) {
    for (int y = from; y < to; y++) {
      double part = Math.sin(Math.PI * (y - from) / (to - from));
      for (int x = 0; x < c.width; x++) {
        double dense = part * power * (noise.at(x, y, 80, 10) * .7 + noise.at(x, y, 30, 5) * .5);
        double step = Math.floor(dense * 6 + threshold(x, y)) / 6;
        if (step > 0 && c.filled(x, y)) {
          c.px(x, y, mix(c.color(x, y), color, Math.min(.85, step)));
        }
      }
    }
  }
}
