package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/**
 * Italian suit with a rose, a silk tie, and a coppola, the flat cap from Sicily. The suit breathes,
 * the tie swings, and the cap greets by dipping its visor.
 */
final class SuitDecoration extends Decoration {

  private static final int[] TWEED = ramp("16171b 25272d 373a42 4d515a 686d77 8b919b b9bfc7");
  /** Thin blue threads that cross the tweed. */
  private static final int[] CHECK = ramp("1b2536 2a3a54 3f5678 5c78a2");
  private static final int[] CLOTH = ramp("0c111f 151d33 1f2a48 2d3c62 465a8a");
  private static final int[] SATIN = ramp("090d18 111829 1c2742 30406a 6278ac");
  private static final int[] SHIRT = ramp("9a98a4 c6c4cc e6e4e8 ffffff");
  private static final int[] TIE = ramp("4c0e18 7e1826 b02a38 dc5458");
  private static final int[] GOLD = ramp("8a5a18 e0a83c fff0a8");
  private static final int COLLAR_END = 26;
  private static final int EDGE = rgb("06070c");
  /** Soft edge between the white parts of the shirt. */
  private static final int SHADE = rgb("5c5a68");

  private static final String ROSE = """
      .rRr.
      rRPRr
      RPdPR
      rRPRd
      grrdG
      .gG..
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    int breath = round(sway(frame, .8));
    outlined(c, EDGE, layer -> jacket(layer, breath));
    c.rect(27, 63, 22, 13, SHIRT[1]);
    outlined(c, SHADE, SuitDecoration::collar);
    outlined(c, EDGE, layer -> tie(layer, sway(frame, 1.7, .9)));
    lapel(c, breath, false);
    lapel(c, breath, true);
    outlined(c, EDGE, layer -> layer.stamp(ROSE, key("rRPdgG", "a01424 d42c38 ff7470 6a0c18 2c6a34 4c9c48"), 11, 65 - breath));
    pocketSquare(c, breath);
    clip(c, frame);
    // The visor dips quickly and comes back slowly, like a greeting.
    double greet = Math.pow(.5 + .5 * Math.sin((double) frame / FRAMES * Math.TAU), 2);
    outlined(c, EDGE, layer -> visor(layer, greet, tilt(frame)));
    outlined(c, EDGE, layer -> crown(layer, greet, tilt(frame)));
    return c;
  }

  // --- suit ---

  /**
   * The jacket reaches under the corners of the head and up to the edge of the picture. In front of the head it stays
   * behind the collar, also while it rises.
   */
  private static void jacket(Canvas c, int breath) {
    for (int x = 0; x < SIZE; x++) {
      double off = Math.abs(x + .5 - MID);
      // Padded shoulders that end in round sleeves.
      double top = off < 17 ? 66 : off < 27 ? 55.5 + Math.pow((off - 17) / 10, 2) * 1.5
          : off < 33 ? 57 + Math.pow((off - 27) / 6, 1.5) * 2.5 : 59.5 + Math.pow((off - 33) / 4.5, 2.2) * 8;
      int highest = off < COLLAR_END ? round(collarTop(off - .5)) + 1 : 0;
      for (int y = Math.max(highest, round(top) - breath); y < SIZE; y++) {
        double depth = y + breath - top;
        int tone = depth < 1.4 ? 4 : depth < 3 ? 3 : off > 34 ? 1 : 2;
        if (tone == 2 && Math.floorMod(round(off), 4) == 0) {
          tone = 3;
        }
        // Seam of the sleeve.
        if (Math.abs(off - 31 - depth * .05) < .6 && depth > 2) {
          tone = 0;
        }
        c.px(x, y, CLOTH[tone]);
      }
    }
  }

  /** Wide satin lapel with a peak that points to the shoulder. */
  private static void lapel(Canvas target, int breath, boolean right) {
    outlined(target, EDGE, c -> {
      for (int y = 56; y < SIZE; y++) {
        // Distances to the middle at this height.
        double inner = 23.5 - (y - 56) * .95;
        double outer = y < 64 ? 25.5 + (y - 56) * .1 : y < 66 ? 30 : 30 - (y - 66) * 1.15;
        for (int off = round(inner); off < round(outer); off++) {
          double k = (off - inner) / Math.max(1, outer - inner);
          int tone = k < .16 ? 4 : k < .5 ? 3 : k < .8 ? 2 : 1;
          if (y == 64) {
            tone = 4;
          } else if (off == round(outer) - 2 && y % 2 == 0 && y > 66) {
            // Stitches along the edge.
            tone = 4;
          }
          c.px(right ? SIZE / 2 + off : SIZE / 2 - 1 - off, y - breath, SATIN[right ? Math.max(1, tone - 1) : tone]);
        }
      }
    });
  }

  /** Upper edge of the collar at this distance to the middle. */
  private static double collarTop(double off) {
    return 62 - Math.pow(Math.max(0, off) / 25, 1.8) * 10;
  }

  /** Two starched collar wings that meet over the knot. They are wider than the head, so no corner sticks out. */
  private static void collar(Canvas c) {
    for (int side = 0; side < 2; side++) {
      for (int off = 2; off < COLLAR_END; off++) {
        double top = collarTop(off);
        double bottom = off < 10 ? 64.5 + off * .62 : 70.7 - (off - 10) * .84;
        for (int y = round(top); y < round(bottom); y++) {
          double k = (y - top) / (bottom - top);
          int tone = k < .3 ? 3 : k < .72 ? 2 : 1;
          if (side == 1) {
            tone--;
          }
          c.px(side == 0 ? SIZE / 2 - 1 - off : SIZE / 2 + off, y, SHIRT[tone]);
        }
      }
    }
  }

  /** A full knot between the collar wings and the tie below it. */
  private static void tie(Canvas c, double swing) {
    for (int y = 62; y < SIZE; y++) {
      int down = y - 62;
      boolean knot = down < 6;
      double half = knot ? 5.4 - down * .38 : 2.8 + (down - 6) * .32;
      double middle = MID + (knot ? 0 : swing * (down - 6) / 8);
      for (int x = round(middle - half); x < round(middle + half); x++) {
        double k = (x + .5 - middle) / half;
        int tone = k < -.45 ? 3 : k < .4 ? 2 : 1;
        // Woven stripes.
        if (Math.floorMod(knot ? x - y : x + y, 4) == 0) {
          tone--;
        }
        c.px(x, y, TIE[down == 5 ? 0 : Math.max(0, tone)]);
      }
    }
  }

  private static void clip(Canvas c, int frame) {
    c.rect(34, 72, 8, 1, GOLD[1]);
    c.rect(34, 73, 8, 1, GOLD[0]);
    c.px(35, 72, GOLD[2]);
    sparkle(c, 35, 72, twinkle(frame, 6), GOLD[2], GOLD[1]);
  }

  private static void pocketSquare(Canvas c, int breath) {
    int y = 71 - breath;
    c.rect(56, y, 9, 1, EDGE);
    int[] folds = {1, 2, 1, 3, 2, 3, 1};
    for (int i = 0; i < folds.length; i++) {
      c.rect(57 + i, y - folds[i], 1, folds[i], SHIRT[i % 2 == 0 ? 3 : 2]);
    }
  }

  // --- cap ---

  private static double tilt(int frame) {
    return Math.toRadians(-4 + sway(frame, 2.6, .7));
  }

  /** Calls back with every pixel and its position relative to the cap, which sits slightly tilted on the head. */
  private interface CapPixel {
    void at(int px, int py, double x, double y);
  }

  private static void turned(double tilt, double drop, CapPixel pixel) {
    for (int py = 0; py < 40; py++) {
      for (int px = 0; px < SIZE; px++) {
        double x = px + .5 - MID;
        double y = py + .5 - 20 - drop;
        pixel.at(px, py, x * Math.cos(tilt) + y * Math.sin(tilt), y * Math.cos(tilt) - x * Math.sin(tilt));
      }
    }
  }

  /** Soft crown of eight panels that meet under a button. It is fuller at the back and hangs over the visor. */
  private static void crown(Canvas c, double greet, double tilt) {
    turned(tilt, greet, (px, py, x, y) -> {
      if (Math.abs(x) < 3 && y > -17 && y < -14.6) {
        c.px(px, py, TWEED[y < -15.8 ? 5 : x < 0 ? 4 : 2]);
        return;
      }
      double side = x / 31.5;
      if (Math.abs(side) >= 1) {
        return;
      }
      // The cap falls a little to its right side, like a real coppola.
      double top = -15 * Math.pow(1 - Math.pow(Math.abs(side), 2.5), .55) + side * .8;
      double bottom = 5 * Math.pow(1 - Math.pow(Math.abs(side), 5), .5) + greet * 1.3 * (1 - side * side);
      if (y >= top && y <= bottom) {
        tweed(c, px, py, x, y, (y - top) / (bottom - top), side);
      }
    });
  }

  private static void tweed(Canvas c, int px, int py, double x, double y, double depth, double side) {
    // Seams run from the button to the edge, like the lines of longitude on a globe.
    double width = 31.5 * Math.sin(Math.min(1, .12 + depth * 1.05) * Math.PI / 2);
    double panel = Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, x / width)))) / 38;
    double offSeam = panel - Math.rint(panel);
    // Light from the upper left, with a soft shadow at the lower edge.
    double light = .7 - .2 * side - .46 * Math.pow(depth, 1.6) + (depth < .1 ? .14 : 0);
    if (depth > .9) {
      // Hem above the visor.
      c.px(px, py, TWEED[side < .3 ? 1 : 0]);
      return;
    }
    if (Math.abs(offSeam) * 38 / 57.3 * width < .55) {
      c.px(px, py, TWEED[Math.max(0, (int) (light * TWEED.length) - 2)]);
      return;
    }
    // Every panel is a little cushion with light on its left side.
    light += offSeam > 0 && offSeam < .3 ? .08 : 0;
    // Fine check: one line in each direction for every panel.
    boolean across = Math.floorMod(round(depth * 22), 7) == 3;
    boolean down = Math.abs(Math.abs(offSeam) - .5) < .035;
    if (across || down) {
      c.px(px, py, CHECK[Math.max(0, Math.min(CHECK.length - 1, (int) (light * CHECK.length)))]);
      return;
    }
    // Herringbone: the slanted threads change their direction every three pixels.
    int thread = Math.floorMod(px / 3 % 2 == 0 ? px + py : py - px, 3);
    light += thread == 0 ? -.07 : thread == 1 ? .04 : 0;
    c.px(px, py, TWEED[Math.max(1, Math.min(TWEED.length - 1, (int) (light * TWEED.length)))]);
  }

  /** Short stiff visor with a leather edge. It comes forward when the cap greets. */
  private static void visor(Canvas c, double greet, double tilt) {
    turned(tilt, greet, (px, py, x, y) -> {
      double side = x / 25;
      if (Math.abs(side) >= 1 || y < 0) {
        return;
      }
      double bottom = 2 + (7.6 + greet * 2.4) * Math.pow(1 - side * side, .55);
      double fromEdge = bottom - y;
      if (fromEdge < 0) {
        return;
      }
      int tone = fromEdge < 1.1 ? 5 : fromEdge < 2.1 ? 0 : side < -.45 ? 4 : side < .1 ? 3 : 2;
      c.px(px, py, TWEED[side > .4 && tone > 1 ? tone - 1 : tone]);
    });
  }
}
