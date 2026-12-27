package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Small animals that live on the pages: rabbits, butterflies, and bees. */
final class PageAnimals {

  static final int RABBIT_WIDE = 34;
  static final int RABBIT_HIGH = 32;
  private static final int[] FUR = ramp("4c2c1c 9c6c48 c89468 e8bc90 fce4c8");
  private static final int[] BELLY = ramp("b89478 e8d4c0 fff4e8 ffffff");

  private PageAnimals() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas rabbits = new Canvas(RABBIT_WIDE * 6, RABBIT_HIGH * 2);
    for (int picture = 0; picture < 6; picture++) {
      Canvas c = new Canvas(30, 28, 2);
      if (picture < 2) {
        sitting(c, picture == 1);
      } else {
        jumping(c, picture - 2);
      }
      rabbits.over(c, picture * RABBIT_WIDE, 0);
      rabbits.over(turned(c), picture * RABBIT_WIDE, RABBIT_HIGH);
    }
    all.put("easter_rabbit", rabbits.image());

    int[][] wings = {ramp("101c4c 2c5cc4 5c9cf8 a8d8ff ffffff"), ramp("4c1808 cc5010 fc9430 ffcc70 fff4dc"), ramp("2c1048 8438bc bc70f0 e4b8ff ffffff"), ramp("4c4408 c8a010 fce040 fff4a0 ffffff")};
    Canvas butterflies = new Canvas(17 * 4, 17 * wings.length);
    for (int kind = 0; kind < wings.length; kind++) {
      for (int picture = 0; picture < 4; picture++) {
        Canvas c = new Canvas(17, 17);
        Blooms.butterfly(c, 8, 9, 6.4, new double[] {1, .55, .1, .55}[picture], kind % 2 == 0 ? -14 : 14, wings[kind]);
        butterflies.over(c, picture * 17, kind * 17);
      }
    }
    all.put("page_butterflies", butterflies.image());

    Canvas bees = new Canvas(17 * 4, 14);
    for (int picture = 0; picture < 4; picture++) {
      Canvas c = new Canvas(17, 14);
      bee(c, picture % 2 == 1);
      bees.over(picture < 2 ? c : turned(c), picture * 17, 0);
    }
    all.put("page_bees", bees.image());
  }

  static Canvas turned(Canvas c) {
    Canvas turned = new Canvas(c.width, c.height);
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (c.filled(x - c.margin, y - c.margin)) {
          turned.px(c.width - 1 - x, y, c.color(x - c.margin, y - c.margin));
        }
      }
    }
    return turned;
  }

  /** Looks to the left. */
  private static void sitting(Canvas c, boolean twitches) {
    ear(c, 11, 9, twitches ? -22 : -6);
    ear(c, 15, 9, twitches ? 4 : 10);
    part(c, Shape.ellipse(18, 19.5, 7.6, 6.8), FUR, 18, 19);
    Decoration.outlined(c, BELLY[0], layer -> Skies.dot(layer, 25.4, 21, 2.6, BELLY[3]));
    part(c, Shape.ellipse(11, 13.4, 5.8, 5.2), FUR, 11, 13);
    Shape.smooth(c, Shape.ellipse(8.4, 15.6, 2.6, 2.2), BELLY, (x, y) -> 2.4);
    Shape.smooth(c, Shape.ellipse(13.6, 21.4, 2.8, 3.8), BELLY, (x, y) -> 2.2 - (y - 21) * .2);
    part(c, Shape.ellipse(19.6, 24.4, 5, 2), FUR, 19, 24);
    part(c, Shape.ellipse(11.6, 24.8, 3, 1.6), FUR, 11, 24);
    face(c, 8, 12);
  }

  private static void jumping(Canvas c, int step) {
    double stretch = new double[] {0, 1, 1.6, .7}[step];
    double lift = new double[] {0, 1.4, .8, -.4}[step];
    ear(c, 12 - stretch, 9 - lift, 34 + stretch * 6);
    ear(c, 14 - stretch, 9.6 - lift, 48 + stretch * 6);
    part(c, Shape.ellipse(17.4, 17.4 - lift * .5, 8 + stretch * .8, 5.4 - stretch * .5), FUR, 17, 17);
    Decoration.outlined(c, BELLY[0], layer -> Skies.dot(layer, 25.8, 15.6 - lift * .4, 2.4, BELLY[3]));
    part(c, Shape.ellipse(9.4 - stretch * .6, 13.4 - lift, 5.2, 4.7), FUR, 9, 13);
    Shape.smooth(c, Shape.ellipse(7 - stretch * .6, 15.4 - lift, 2.4, 2), BELLY, (x, y) -> 2.4);
    leg(c, 11, 21, 8 - stretch * 3, 24.4 - lift);
    leg(c, 13, 21, 12 - stretch * 2, 24.8 - lift);
    leg(c, 21, 21, 20 + stretch * 3.4, 25 - lift);
    leg(c, 23, 20, 23.4 + stretch * 2.4, 24.6 - lift);
    face(c, (int) Math.round(6 - stretch * .6), (int) Math.round(12 - lift));
  }

  private static void part(Canvas c, Shape shape, int[] tones, double cx, double cy) {
    Decoration.outlined(c, tones[0], layer -> Shape.fill(layer, shape, tones, (x, y) -> 2.8 - (x - cx + (y - cy) * 1.5) * .16));
  }

  private static void ear(Canvas c, double x, double y, double lean) {
    double turn = Math.toRadians(lean);
    Decoration.outlined(c, FUR[0], layer -> {
      for (double at = 0; at <= 9; at += .4) {
        double half = 1.9 * Math.sin(Math.PI * (.2 + at / 9 * .72));
        for (double off = -half; off <= half; off += .4) {
          layer.px(x + Math.sin(turn) * at + Math.cos(turn) * off, y - Math.cos(turn) * at + Math.sin(turn) * off, Math.abs(off) < half * .45 && at > 1 && at < 7.4 ? rgb("f4a8a8") : FUR[off < 0 ? 3 : 2]);
        }
      }
    });
  }

  private static void leg(Canvas c, double x0, double y0, double x1, double y1) {
    Decoration.outlined(c, FUR[0], layer -> {
      for (double at = 0; at <= 1; at += .08) {
        Skies.dot(layer, x0 + (x1 - x0) * at, y0 + (y1 - y0) * at, 1.3, at > .8 ? BELLY[2] : FUR[2]);
      }
    });
  }

  private static void face(Canvas c, int x, int y) {
    c.rect(x, y, 2, 3, rgb("2c140c"));
    c.px(x, y, rgb("ffffff"));
    c.rect(x - 3, y + 2, 2, 1, rgb("f08890"));
    c.px(x + 2, y + 3, rgb("f4b0a0"));
  }

  /** Round bee that flies to the left. */
  static void bee(Canvas c, boolean down) {
    int[] glass = ramp("6c94b4 bce0f4 ecf8ff ffffff");
    for (int i = 0; i < 2; i++) {
      double x = 7.4 + i * 3;
      double y = down ? 5.4 : 3.4;
      Decoration.outlined(c, glass[0], layer -> Shape.fill(layer, Shape.ellipse(x, y, 2.2, down ? 1.6 : 2.8), glass, (px, py) -> 2.4 - (py - y) * .3));
    }
    int[] gold = ramp("2c1808 c87c14 f8b828 ffdc64 fff4b0");
    Decoration.outlined(c, gold[0], layer -> Shape.fill(layer, Shape.ellipse(8.4, 8.6, 5.2, 3.8), gold, (x, y) -> 2.8 - (x - 8 + (y - 8) * 1.6) * .18));
    for (int[] stripe : new int[][] {{7, 6, 6}, {8, 6, 6}, {11, 6, 5}}) {
      for (int row = 0; row < stripe[2]; row++) {
        if (c.filled(stripe[0], stripe[1] + row - 1) && c.color(stripe[0], stripe[1] + row - 1) != gold[0]) {
          c.px(stripe[0], stripe[1] + row - 1, rgb("3c2410"));
        }
      }
    }
    c.rect(4, 7, 1, 2, rgb("1c0c04"));
    c.px(4, 7, rgb("ffffff"));
    c.px(5, 10, rgb("f09060"));
    c.px(4, 4, gold[0]);
    c.px(3, 3, gold[0]);
    c.rect(14, 8, 1, 1, gold[0]);
  }
}
