package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;

/** Big flowers with single petals: sunflowers, tulips, and roses, together with their leaves. */
final class Blooms {

  static final int[] PETALS = ramp("8c4404 c87408 f0a414 ffcc30 ffe878 fff8c4");
  private static final int[] SEEDS = ramp("1c0c06 34180a 50280e 744014 a06420");
  static final int[] LEAF = ramp("16300c 28541a 408028 64a838 9ccc58 d0ec90");
  private static final int EDGE = ramp("1c0e04")[0];

  private Blooms() {
  }

  /**
   * Sunflower that is seen from the front.
   *
   * @param turn rotates the petals, in degrees
   */
  static void sunflower(Canvas target, double cx, double cy, double r, double turn) {
    Canvas c = target.blank();
    int count = r > 9 ? 16 : r > 6 ? 13 : 10;
    // Two rings of petals. The ones behind are darker and look out between the ones in front.
    for (int ring = 0; ring < 2; ring++) {
      for (int i = 0; i < count; i++) {
        double angle = turn + (i + ring * .5) * 360 / count;
        double wild = Noise.line(i * 3.1 + ring * 40 + cx * .7) - .5;
        petal(c, cx, cy, angle + wild * 9, r * (ring == 0 ? 1 : .93) * (1 + wild * .14), r * (count > 13 ? .19 : .22), ring);
      }
    }
    double core = r * .43;
    for (int y = (int) (cy - core) - 1; y <= cy + core + 1; y++) {
      for (int x = (int) (cx - core) - 1; x <= cx + core + 1; x++) {
        double far = Math.hypot(x - cx, y - cy) / core;
        if (far > 1.04) {
          continue;
        }
        double tone = far > .82 ? 1.2 : far > .55 ? 2.7 : far > .3 ? 1.9 : .9;
        tone += ((x + y) % 2 == 0 ? .7 : -.5) - ((x - cx) + (y - cy)) / core * .5;
        c.px(x, y, SEEDS[Math.max(0, Math.min(SEEDS.length - 1, (int) Math.round(tone)))]);
      }
    }
    c.outline(EDGE);
    target.over(c);
  }

  private static void petal(Canvas c, double cx, double cy, double angle, double length, double width, int ring) {
    double cos = Math.cos(Math.toRadians(angle));
    double sin = Math.sin(Math.toRadians(angle));
    int reach = (int) length + 2;
    for (int y = (int) cy - reach; y <= cy + reach; y++) {
      for (int x = (int) cx - reach; x <= cx + reach; x++) {
        double along = ((x - cx) * cos + (y - cy) * sin) / length;
        double across = (y - cy) * cos - (x - cx) * sin;
        if (along < .2 || along > 1) {
          continue;
        }
        double part = (along - .2) / .8;
        double half = width * Math.pow(Math.sin(Math.PI * Math.min(1, part * .78 + .16)), .8) * (part > .8 ? Math.sqrt(Math.max(0, (1 - part) / .2)) : 1);
        if (Math.abs(across) > half + .25) {
          continue;
        }
        double light = (ring == 0 ? 1.1 : 2.9) + part * 1.1 - (Math.abs(across) < .5 && part < .7 ? 1 : 0) - across / Math.max(1, width) * .8 - sin * .7;
        c.px(x, y, PETALS[Math.max(0, Math.min(PETALS.length - 1, (int) Math.round(light)))]);
      }
    }
  }

  /** Broad leaf with a bright rib. */
  static void leaf(Canvas target, double x, double y, double angle, double length, double width, int[] tones) {
    Canvas c = target.blank();
    Decoration.leaf(c, x, y, angle, length, width, new int[] {tones[1], tones[2], tones[3], tones[4]}, Decoration.LeafShape.BROAD);
    c.outline(tones[0]);
    target.over(c);
  }

  /**
   * Tulip that is seen from the side.
   *
   * @param lean how far it leans to the side, in degrees
   * @param tones outline, dark, base, light, bright
   */
  static void tulip(Canvas target, double x, double y, double size, double lean, int[] tones) {
    Canvas c = target.blank();
    double cos = Math.cos(Math.toRadians(lean));
    double sin = Math.sin(Math.toRadians(lean));
    int reach = (int) (size * 1.7) + 2;
    for (int py = (int) y - reach; py <= y + reach; py++) {
      for (int px = (int) x - reach; px <= x + reach; px++) {
        double u = ((px - x) * cos + (py - y) * sin) / size;
        double v = (-(px - x) * sin + (py - y) * cos) / size;
        // Three petals: one in the middle and one at each side, open at the top.
        double cup = v < -.1 ? .62 + (v + .1) * -.06 : Math.sqrt(Math.max(0, 1 - Math.pow((v + .1) / .86, 2))) * .64;
        double tip = -.98 + Math.abs(Math.abs(u) - .42) * .9;
        double middle = -.8 + Math.abs(u) * 1.1;
        boolean inside = v < .8 && Math.abs(u) <= cup && (v >= tip || v >= middle);
        if (!inside) {
          continue;
        }
        boolean front = v >= middle && Math.abs(u) < .4 - Math.max(0, v) * .2;
        double light = (front ? 2.9 : 1.9) - u * 1.3 - v * .9 - (Math.abs(Math.abs(u) - .4) < .08 && v > middle - .1 ? 1.2 : 0);
        c.px(px, py, tones[Math.max(1, Math.min(4, (int) Math.round(light)))]);
      }
    }
    c.outline(tones[0]);
    target.over(c);
  }

  /** Round flower with petals that lie around each other, like a rose or a camellia. */
  static void rose(Canvas target, double cx, double cy, double r, int[] tones) {
    Canvas c = target.blank();
    for (int y = (int) (cy - r) - 1; y <= cy + r + 1; y++) {
      for (int x = (int) (cx - r) - 1; x <= cx + r + 1; x++) {
        double far = Math.hypot(x - cx, y - cy);
        double angle = Math.atan2(y - cy, x - cx);
        if (far > r * (.92 + .1 * Math.cos(angle * 5))) {
          continue;
        }
        double curl = far / r * 2.6 + angle / Math.TAU * 1.0;
        double fold = curl - Math.floor(curl);
        double light = 2.6 - (x - cx + y - cy) / r * .8 + (fold > .72 ? -1.7 : fold > .45 ? .1 : .8);
        c.px(x, y, tones[Math.max(1, Math.min(4, (int) Math.round(light)))]);
      }
    }
    c.outline(tones[0]);
    target.over(c);
  }

  /**
   * Butterfly from above.
   *
   * @param open how far the wings are open, from 0 to 1
   * @param tones outline, dark rim, base, light, and spots
   */
  static void butterfly(Canvas c, double x, double y, double size, double open, double lean, int[] tones) {
    double cos = Math.cos(Math.toRadians(lean));
    double sin = Math.sin(Math.toRadians(lean));
    double width = .3 + open * .7;
    int reach = (int) size + 3;
    Decoration.outlined(c, tones[0], layer -> {
      for (int py = (int) y - reach; py <= (int) y + reach; py++) {
        for (int px = (int) x - reach; px <= (int) x + reach; px++) {
          double u = Math.abs((px - x) * cos + (py - y) * sin) / width / size;
          double v = ((py - y) * cos - (px - x) * sin) / size;
          double upper = Math.pow((u - .52) / .5, 2) + Math.pow((v + .34 + (u - .5) * .3) / .44, 2);
          double lower = Math.pow((u - .38) / .36, 2) + Math.pow((v - .36 - (u - .4) * .2) / .36, 2);
          double part = Math.min(upper, lower);
          if (part > 1) {
            continue;
          }
          boolean spot = upper < 1 ? Math.hypot(u - .74, v + .5) < .13 : Math.hypot(u - .46, v - .42) < .12;
          layer.px(px, py, spot ? tones[4] : part > .62 ? tones[1] : part > .22 ? tones[2] : tones[3]);
        }
      }
    });
    for (double part = -.55; part <= .5; part += .4 / size) {
      Skies.dot(c, x - sin * part * size, y + cos * part * size, 1, tones[0]);
    }
    for (int side : new int[] {-1, 1}) {
      for (double part = 0; part <= 1; part += .5 / size) {
        double u = side * part * part * .3 * size;
        double v = (-.55 - part * .4) * size;
        c.px((int) Math.round(x + u * cos - v * sin), (int) Math.round(y + v * cos + u * sin), tones[0]);
      }
    }
  }
}
