package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Fireworks that burst, and the rockets that carry them. Tones of a burst: dark, base, light, bright. */
final class Burst {

  static final int[] RED = ramp("8c1428 f03c4c ff8c84 fff0e0");
  static final int[] GOLD = ramp("8c4c08 f8a820 ffe070 fffce0");
  static final int[] GREEN = ramp("0c5c34 2cd468 98ffa0 f0ffe8");
  static final int[] BLUE = ramp("1c3c9c 3c8cff 98d8ff f0fcff");
  static final int[] VIOLET = ramp("581c94 b454ff e4acff fcf0ff");
  static final int[] PINK = ramp("8c1c6c ff54b8 ffb0dc fff0fa");

  /** Shapes that a burst can have. */
  enum Kind {
    /** Long rays that end in bright balls. */
    FLOWER,
    /** Balls in two rings. */
    RING,
    /** Threads that fall down like the branches of a willow. */
    WILLOW,
    STAR
  }

  private Burst() {
  }

  /** Big burst in two colors in front of a round shine. */
  static void grand(Canvas c, double x, double y, double size, Kind kind, int[] tones, int[] inner) {
    grand(c, x, y, size, kind, tones, inner, .3);
  }

  /** @param edge how much of the shine is left at its edge. With zero, it ends softly in the night */
  static void grand(Canvas c, double x, double y, double size, Kind kind, int[] tones, int[] inner, double edge) {
    int glow = Palette.mix(tones[0], rgb("08040f"), .35);
    for (int dy = (int) -size - 2; dy <= size + 2; dy++) {
      for (int dx = (int) -size - 2; dx <= size + 2; dx++) {
        double far = Math.hypot(dx, dy) / (size + 2);
        if (far < 1) {
          double part = Scenery.threshold((int) x + dx, (int) y + dy);
          if (part < edge + 1 - far * (edge > 0 ? .95 : 1.02)) {
            c.px(x + dx, y + dy, part < .5 - far * .5 ? tones[0] : glow);
          }
        }
      }
    }
    int rays = kind == Kind.RING ? 18 : 20;
    for (int ray = 0; ray < rays; ray++) {
      double angle = ray * Math.TAU / rays;
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      double reach = kind == Kind.FLOWER ? ray % 2 == 0 ? size : size * .78 : size;
      double from = kind == Kind.RING ? size * .74 : size * .38;
      for (double way = from; way < reach; way += .4) {
        double part = way / size;
        double fall = kind == Kind.WILLOW ? part * part * part * size * .34 : 0;
        c.px((int) Math.round(x + cos * way), (int) Math.round(y + sin * way + fall), tones[part < .62 ? 1 : 2]);
      }
      double drop = kind == Kind.WILLOW ? size * .34 : 0;
      ball(c, x + cos * reach, y + sin * reach + drop, 1, tones, 0);
      if (ray % 2 == 0) {
        double near = size * .34;
        ball(c, x + Math.cos(angle + .16) * near, y + Math.sin(angle + .16) * near, size > 15 ? 1 : 0, inner, 0);
      }
    }
    for (int dy = -2; dy <= 2; dy++) {
      int reach = 2 - Math.abs(dy);
      c.rect((int) Math.round(x) - reach, (int) Math.round(y) + dy, reach * 2 + 1, 1, inner[dy == 0 ? 3 : 2]);
    }
  }

  /** @param open how far the burst has opened, from zero to one. After one, it goes out until two */
  static void draw(Canvas c, double x, double y, double size, Kind kind, int[] tones, double open) {
    double grow = Math.min(1, open);
    double fade = Math.max(0, open - 1);
    int rays = kind == Kind.RING ? 14 : kind == Kind.STAR ? 5 : size > 13 ? 16 : 12;
    double r = size * Math.sqrt(grow);
    for (int ray = 0; ray < rays; ray++) {
      double angle = ray * Math.TAU / rays - Math.PI / 2 + (kind == Kind.RING ? .1 : 0);
      double cos = Math.cos(angle);
      double sin = Math.sin(angle);
      double reach = kind == Kind.FLOWER && ray % 2 == 1 ? r * .72 : r;
      if (kind == Kind.STAR) {
        // The five tips are joined by lines, so the burst looks like a star.
        double next = angle + Math.TAU * 2 / 5;
        for (double way = 0; way <= 1; way += .5 / size) {
          double px = x + (cos + (Math.cos(next) - cos) * way) * r;
          double py = y + (sin + (Math.sin(next) - sin) * way) * r;
          if (fade == 0 || ((int) (way * size) + ray) % 3 != 0) {
            c.px((int) Math.round(px), (int) Math.round(py), tones[way < .12 || way > .88 ? 3 : 2]);
          }
        }
        ball(c, x + cos * r, y + sin * r, size > 9 ? 1 : 0, tones, fade);
        continue;
      }
      if (kind != Kind.RING) {
        for (double way = reach * .2 + fade * reach * .6; way < reach; way += .5) {
          double part = way / reach;
          double fall = kind == Kind.WILLOW ? part * part * size * .62 : part * part * fade * 3;
          boolean gap = kind == Kind.FLOWER ? (int) way % 3 == 2 : (int) (way * 1.2 + ray) % 4 == 3;
          if (!gap) {
            c.px((int) Math.round(x + cos * way), (int) Math.round(y + sin * way + fall), tones[part < .35 ? 2 : part < .75 ? 1 : kind == Kind.WILLOW ? 2 : 1]);
          }
        }
      }
      double drop = kind == Kind.WILLOW ? size * .62 : fade * 3;
      ball(c, x + cos * reach, y + sin * reach + drop, size > 11 && kind != Kind.WILLOW ? 1 : 0, tones, fade);
      if (kind == Kind.RING) {
        ball(c, x + Math.cos(angle + .22) * r * .55, y + Math.sin(angle + .22) * r * .55 + drop, 0, tones, fade);
      }
    }
    if (fade < .3) {
      ball(c, x, y, size > 9 ? 1 : 0, tones, 0);
    }
  }

  private static void ball(Canvas c, double x, double y, int half, int[] tones, double fade) {
    int px = (int) Math.round(x);
    int py = (int) Math.round(y);
    if (half > 0 && fade < .5) {
      c.rect(px - 1, py, 3, 1, tones[2]);
      c.rect(px, py - 1, 1, 3, tones[2]);
      c.px(px, py, tones[3]);
    } else {
      c.px(px, py, tones[fade < .4 ? 3 : fade < .8 ? 2 : 0]);
      if (fade < .4) {
        c.px(px + 1, py, tones[2]);
      }
    }
  }

  /** Rocket with a pointed tip, golden rings, a body with a bent stripe, fins, and a stick. It is 7 pixels wide and stands upright. */
  static void rocket(Canvas c, int x, int y, int[] tones, int stick) {
    Decoration.outlined(c, rgb("14101c"), layer -> {
      if (stick > 0) {
        layer.rect(x, y + 13, 1, stick, rgb("e0b070"));
        layer.rect(x + 1, y + 14, 1, stick - 1, rgb("8c5830"));
      }
      int[] cone = {0, 1, 1, 2};
      for (int row = 0; row < cone.length; row++) {
        layer.rect(x - cone[row], y + row, cone[row] * 2 + 1, 1, tones[1]);
        layer.px(x - cone[row], y + row, tones[3]);
        layer.px(x + cone[row], y + row, tones[row == 0 ? 3 : 0]);
      }
      for (int row = 5; row < 12; row++) {
        for (int dx = -2; dx <= 2; dx++) {
          boolean stripe = Math.floorMod(row + dx, 6) < 3;
          int light = rgb(dx == 2 ? "c4b0c8" : dx == -2 ? "ffffff" : "fff0dc");
          layer.px(x + dx, y + row, stripe ? tones[dx == -2 ? 2 : dx == 2 ? 0 : 1] : light);
        }
      }
      for (int row : new int[] {4, 12}) {
        layer.rect(x - 2, y + row, 5, 1, GOLD[2]);
        layer.px(x - 2, y + row, GOLD[3]);
        layer.px(x + 2, y + row, GOLD[0]);
      }
      for (int side : new int[] {-1, 1}) {
        layer.rect(x + side * 3, y + 10, 1, 4, tones[side < 0 ? 2 : 0]);
        layer.px(x + side * 2, y + 13, tones[side < 0 ? 1 : 0]);
      }
    });
  }

  /**
   * Rocket that flies to one side, with fins, a flame, and a trail of sparks. It is 7 pixels high and 44 pixels long.
   *
   * @param tip place of its tip
   * @param way 1 for a flight to the right and -1 for one to the left
   */
  static void flying(Canvas c, int tip, int y, int way, int[] tones) {
    ArtRandom random = new ArtRandom(tip * 31 + y);
    for (int i = 0; i < 46; i++) {
      // Sparks get fewer, darker, and wider apart the farther away the rocket is.
      double far = random.next();
      int x = tip - way * (22 + (int) (far * 22));
      int off = (int) Math.round((random.next() - .5) * (2 + far * 5));
      c.px(x, y + off, GOLD[far < .25 ? 3 : far < .5 ? 2 : far < .8 ? 1 : 0]);
    }
    Decoration.outlined(c, rgb("0c0814"), layer -> {
      int[] nose = {0, 1, 1, 2, 2};
      for (int i = 0; i < nose.length; i++) {
        layer.rect(tip - way * i, y - nose[i], 1, nose[i] * 2 + 1, tones[1]);
        layer.px(tip - way * i, y - nose[i], tones[3]);
      }
      for (int i = 5; i < 17; i++) {
        int x = tip - way * i;
        boolean stripe = i % 6 < 3;
        layer.rect(x, y - 2, 1, 5, stripe ? rgb("fff4e0") : tones[1]);
        layer.px(x, y - 2, stripe ? rgb("ffffff") : tones[2]);
        layer.px(x, y + 2, stripe ? rgb("c8b0c0") : tones[0]);
      }
      for (int i = 0; i < 4; i++) {
        int x = tip - way * (14 + i);
        layer.rect(x, y - 3 - i / 2, 1, 1 + i / 2, tones[2]);
        layer.rect(x, y + 3, 1, 1 + i / 2, tones[0]);
      }
      layer.rect(way > 0 ? tip - 18 : tip + 17, y - 1, 2, 3, GOLD[1]);
    });
    for (int i = 19; i < 24; i++) {
      int half = i < 21 ? 1 : 0;
      c.rect(tip - way * i, y - half, 1, half * 2 + 1, GOLD[i < 20 ? 3 : i < 22 ? 2 : 1]);
    }
  }
}
