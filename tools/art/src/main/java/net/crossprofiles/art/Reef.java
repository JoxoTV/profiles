package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Corals and plants of the sea. Every one of them has a dark edge, so it stands out from its neighbours. */
final class Reef {

  private static final int EDGE = rgb("0a1c24");
  /** Tones: dark, base, light, bright. */
  static final int[] PINK = ramp("8c2458 d04884 f47cac ffc0d8");
  static final int[] ORANGE = ramp("943008 dc5c18 ff9040 ffc88c");
  static final int[] VIOLET = ramp("4c2080 8044bc b078e4 dcb8ff");
  static final int[] GOLD = ramp("8c5c08 d49c18 fcd040 fff0a0");
  static final int[] BLUE = ramp("1c3c8c 3468d4 60a0fc b0d8ff");
  static final int[] WEED = ramp("0c3c34 1c6c50 38a064 80d880");

  private Reef() {
  }

  /** Several thick tubes that grow side by side, each with an opening at the top. */
  static void tubes(Canvas c, int x, int ground, int size, int[] tones) {
    int wide = Math.max(4, size / 4);
    int[][] parts = {{-9, 60}, {9, 66}, {-4, 88}, {5, 100}, {0, 48}};
    for (int[] part : parts) {
      double left = x + part[0] * wide / 7.0 - wide / 2.0;
      int top = ground - size * part[1] / 100;
      Decoration.outlined(c, EDGE, layer -> {
        Shape.smooth(layer, Shape.roundBox(left, top, left + wide, ground + 1, wide / 2.0), tones, (px, py) -> 1.9 - (px - left - wide / 2.0) * 1.7 / wide);
        layer.rect((int) Math.round(left + 1.4), top + 1, Math.max(2, wide - 2), Math.max(1, wide / 4), mix(tones[0], EDGE, .5));
      });
    }
  }

  /** Round coral with the winding furrows of a brain. */
  static void brain(Canvas c, int x, int ground, int half, int[] tones) {
    Shape dome = Shape.ellipse(x, ground, half, half * .86);
    Decoration.outlined(c, EDGE, layer -> Shape.smooth(layer, (px, py) -> py <= ground && dome.contains(px, py), tones, (px, py) -> {
      double furrow = Math.sin(px * .95 + Math.sin(py * .8) * 2.1) + Math.sin(py * .9 + Math.sin(px * .7) * 1.8);
      return (furrow > 1.05 ? .4 : 1.9) - (px - x + py - ground + half * .5) * 1.1 / half;
    }));
  }

  /** Flat coral that opens like a fan, with holes between its veins. */
  static void fan(Canvas c, int x, int ground, int size, int lean, int[] tones) {
    double cx = x + lean * size * .16;
    double cy = ground - size * .56;
    Decoration.outlined(c, EDGE, layer -> {
      Shape.smooth(layer, Shape.ellipse(cx, cy, size * .48, size * .46), tones, (px, py) -> {
        double angle = Math.atan2(px - x, ground - py);
        double far = Math.hypot(px - x, py - ground);
        boolean vein = Math.abs(Math.sin(angle * 8)) < .28 || Math.abs(Math.sin(far * .62 + angle * 3)) < .3;
        return vein ? 2.6 : .6 + far * .9 / size;
      });
      Plants.branch(layer, x, ground, x, ground - size / 8, (int) cx, ground - size / 3, size / 9.0 + 1, size / 14.0 + 1, new int[] {tones[0], tones[1], tones[2]});
    });
  }

  /** Coral with short thick arms and round tips. */
  static void arms(Canvas c, int x, int ground, int size, int[] tones) {
    int[] bark = {tones[0], tones[1], tones[2]};
    double thick = Math.max(3, size / 6.5);
    Decoration.outlined(c, EDGE, layer -> {
      for (int[] arm : new int[][] {{-42, 52, -34, 22}, {44, 60, 34, 24}, {-18, 86, -20, 44}, {20, 96, 12, 50}}) {
        int ex = x + arm[0] * size / 100;
        int ey = ground - arm[1] * size / 100;
        Plants.branch(layer, x, ground, x + arm[2] * size / 100, ground - arm[3] * size / 100, ex, ey, thick, thick * .82, bark);
        Shape.smooth(layer, Shape.ellipse(ex, ey, thick * .62, thick * .62), tones, (px, py) -> 2.4 - (px - ex + py - ey) * .4);
      }
    });
  }

  /** Bunch of broad blades that sway. The place of the blades is how far their tips lean to the side. */
  static void blades(Canvas c, int x, int ground, int height, int[] tones, double... leans) {
    for (int i = 0; i < leans.length; i++) {
      double lean = leans[i];
      int high = (int) Math.round(height * (1 - .16 * (i % 3)));
      double foot = x + (i - (leans.length - 1) / 2.0) * Math.min(6, height * .07);
      Decoration.outlined(c, EDGE, layer -> {
        for (int row = 0; row <= high; row++) {
          double part = (double) row / high;
          double middle = foot + lean * height * part * part + Math.sin(part * 7 + lean * 9) * height * .035 * part;
          double half = Math.max(.6, Math.min(3.4, height * .052) * Math.pow(Math.sin(Math.PI * Math.min(1, part * .86 + .13)), .7));
          for (int px = (int) Math.round(middle - half); px <= Math.round(middle + half); px++) {
            double side = (px - middle) / half;
            layer.px(px, ground - row, tones[Math.abs(side) < .22 ? 3 : side < -.2 ? 2 : side > .6 ? 0 : 1]);
          }
        }
      });
    }
  }
}
