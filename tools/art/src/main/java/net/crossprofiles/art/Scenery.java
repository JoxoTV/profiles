package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.List;

/** Trees, rocks, clouds, and islands of the landscapes. Their light comes from the upper right, like the sun. */
final class Scenery {

  private static final int[][] DITHER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

  private Scenery() {
  }

  /** Tone of a ramp. Lights outside of it give its first or its last tone. */
  static int tone(int[] tones, double light) {
    return tones[Math.max(0, Math.min(tones.length - 1, (int) Math.floor(light)))];
  }

  /** Between zero and one, in a pattern of pixels that blends two tones. */
  static double threshold(int x, int y) {
    return (DITHER[Math.floorMod(y, 4)][Math.floorMod(x, 4)] + .5) / 16;
  }

  // --- plants ---

  /** Fir whose branches hang down a little. Snow lies on them if there are tones for it. */
  static void fir(Canvas c, ArtRandom random, int x, int ground, int height, int[] tones, int[] snow) {
    int trunk = Math.max(1, height / 22);
    c.rect(x - trunk / 2, ground - height / 8, trunk + 1, height / 8 + 2, rgb("3c2618"));
    c.rect(x + trunk / 2, ground - height / 8, 1, height / 8 + 2, rgb("6a4830"));
    int floors = Math.max(4, height / 9);
    double wild = random.next() * 100;
    for (int floor = 0; floor < floors; floor++) {
      // From the lowest branches to the tip, so the upper ones hang over the lower ones.
      double up = (double) floor / floors;
      double half = Math.max(1.5, height * .27 * (1 - up) * (.92 + .16 * Noise.line(wild + floor * 3)));
      double bottom = ground - height * .09 - (height * .88) * up;
      double deep = height * .88 / floors * 1.75;
      for (int dx = (int) -half - 1; dx <= half + 1; dx++) {
        double side = dx / (half + .8);
        double tooth = Noise.line(wild + floor * 7 + dx * .8) * 2.6;
        int end = (int) Math.round(bottom + side * side * 2.2 - tooth + 1.2);
        int start = (int) Math.round(bottom - deep * (1 - Math.abs(side) * .92));
        for (int y = start; y <= end; y++) {
          double part = (y - start + .5) / Math.max(1, end - start + 1);
          double light = .7 + side * 1.1 + part * 1.7 + (Noise.line(wild + dx * .9 + y * .35) - .5) * 1.8 - (y == end ? 1 : 0);
          int color = tone(tones, light);
          if (snow != null && part < .5 + Noise.line(wild + dx * .5 + floor * 11) * .36) {
            color = snow[side < -.35 || part > .55 ? 0 : side < .15 ? 1 : 2];
          }
          c.px(x + dx, y, color);
        }
      }
    }
    c.rect(x, ground - height, 1, 4, snow == null ? tones[tones.length - 1] : snow[2]);
  }

  /** Tree with a round crown that is made of many small leaves. */
  static void tree(Canvas c, ArtRandom random, int x, int ground, int size, int[] trunk, int[] leaves) {
    int top = ground - size;
    int reach = size * 3 / 10;
    boughs(c, x, ground, size, 0, trunk, new int[][] {{x - reach, top + size / 7}, {x + reach, top + size / 8}, {x, top - size / 8}});
    crown(c, random, x, top, size * 5 / 9, leaves);
  }

  /**
   * Trunk with roots and bark that splits into boughs. Every bough grows out of the trunk and ends inside the crown.
   *
   * @param lean how far the trunk bends to the side in the middle
   * @param ends where the boughs end, and the last one goes on from the trunk
   */
  private static void boughs(Canvas c, int x, int ground, int size, int lean, int[] trunk, int[][] ends) {
    double thick = Math.max(1.5, size / 13.0);
    int[] bark = {Palette.mix(trunk[0], 0, .3), trunk[0], Palette.mix(trunk[0], trunk[1], .55), trunk[1], Palette.mix(trunk[1], trunk[2], .55), trunk[2]};
    int[] last = ends[ends.length - 1];
    double[] way = {x, ground + 2, x - lean * 1.7, ground - size * .46, last[0], last[1]};
    for (int side : new int[] {-1, 1}) {
      if (size > 30) {
        limb(c, new double[] {x + side * thick * .3, ground - size * .07, x + side * thick * 1.2, ground, x + side * thick * 2.6, ground + 4}, thick * .55, .6, bark);
      }
    }
    for (int i = 0; i < ends.length - 1; i++) {
      // Lower boughs start lower. They first go to the side and then bend up into the leaves.
      double part = .46 + i * .12;
      double startX = curve(way[0], way[2], way[4], part);
      double startY = curve(way[1], way[3], way[5], part);
      double[] bough = {startX, startY, startX + (ends[i][0] - startX) * .72, startY + (ends[i][1] - startY) * .3, ends[i][0], ends[i][1]};
      if (size > 40) {
        // Two thin twigs leave every bough.
        for (double at : new double[] {.45, .66}) {
          double twigX = curve(bough[0], bough[2], bough[4], at);
          double twigY = curve(bough[1], bough[3], bough[5], at);
          double wide = (ends[i][0] - startX) * (at < .5 ? .3 : .42);
          limb(c, new double[] {twigX, twigY, twigX + wide * .6, twigY - size * .03, twigX + wide, twigY - size * (at < .5 ? .2 : .12)}, Math.max(.8, thick * .22), .5, bark);
        }
      }
      limb(c, bough, thick * (.62 - i * .06), Math.max(.7, thick * .2), bark);
    }
    limb(c, way, thick, Math.max(.8, thick * .3), bark);
    if (size > 70) {
      // A knot in the bark.
      double knotX = curve(way[0], way[2], way[4], .24) + thick * .15;
      double knotY = curve(way[1], way[3], way[5], .24);
      Shape.fill(c, Shape.ellipse(knotX, knotY, thick * .34, thick * .5), new int[] {bark[4]}, (xx, yy) -> 0);
      Shape.fill(c, Shape.ellipse(knotX, knotY, thick * .2, thick * .34), new int[] {bark[0]}, (xx, yy) -> 0);
    }
  }

  private static double curve(double from, double over, double to, double part) {
    return (1 - part) * (1 - part) * from + 2 * (1 - part) * part * over + part * part * to;
  }

  /** Part of a tree along a curve. It gets thinner on its way, and its bark has long cracks. The right side is in the light. */
  private static void limb(Canvas c, double[] way, double start, double end, int[] bark) {
    double length = Math.hypot(way[2] - way[0], way[3] - way[1]) + Math.hypot(way[4] - way[2], way[5] - way[3]);
    int steps = (int) (length * 2.5) + 2;
    for (int i = 0; i <= steps; i++) {
      double part = (double) i / steps;
      double x = curve(way[0], way[2], way[4], part);
      double y = curve(way[1], way[3], way[5], part);
      double nextX = curve(way[0], way[2], way[4], part + .01) - x;
      double nextY = curve(way[1], way[3], way[5], part + .01) - y;
      double far = Math.max(1e-6, Math.hypot(nextX, nextY));
      // It is wider where it starts, like at the roots.
      double radius = start + (end - start) * Math.pow(part, .8) + start * .5 * Math.pow(1 - part, 9);
      for (double across = -radius; across <= radius; across += .4) {
        double px = x - nextY / far * across;
        double py = y + nextX / far * across;
        double side = across / Math.max(.8, radius);
        double toLight = side * (-nextY / far * .9 - nextX / far * .45);
        double crack = radius < 1.6 ? .5 : Noise.line(across * 1.15 + 40 + Math.sin(part * length / 9) * .5 + Math.floor(part * length / 11) * 3.7);
        c.px((int) Math.round(px), (int) Math.round(py), tone(bark, 2.6 + toLight * 2.4 + (crack - .5) * 2.6));
      }
    }
  }

  /** Several groups of leaves. The lower ones are in the shadow of the upper ones. */
  static void crown(Canvas c, ArtRandom random, int x, int y, int r, int[] leaves) {
    int[] shadow = {leaves[0], leaves[1], leaves[Math.min(2, leaves.length - 1)]};
    Plants.foliage(c, random, shadow, .9, Plants.blob(x - r * 3 / 5, y + r / 4, r * 3 / 5, r * 2 / 5), Plants.blob(x + r * 3 / 5, y + r / 4, r * 3 / 5, r * 2 / 5),
        Plants.blob(x, y + r / 5, r * 3 / 5, r * 2 / 5));
    for (int[] at : new int[][] {{-68, -4, 40, 30}, {70, -8, 40, 30}, {-34, -36, 44, 34}, {38, -40, 46, 34}, {2, -8, 44, 32}, {4, -60, 40, 28}}) {
      Plants.foliage(c, random, leaves, 1, Plants.blob(x + at[0] * r / 100, y + at[1] * r / 100, Math.max(3, at[2] * r / 100), Math.max(2, at[3] * r / 100)));
    }
  }

  /** Old crooked tree whose crown grows in separate clouds. */
  static void crooked(Canvas c, ArtRandom random, int x, int ground, int size, int lean, int[] trunk, int[] leaves) {
    int top = ground - size;
    int[][] ends = {{x - lean * size * 5 / 8, top + size / 6}, {x + lean * size / 2, top + size / 7}, {x + lean * size / 20, top}};
    boughs(c, x, ground, size, lean * size / 6, trunk, ends);
    crown(c, random, ends[0][0], top + size / 8, size / 3, leaves);
    crown(c, random, ends[1][0], top + size / 9, size / 3, leaves);
    crown(c, random, ends[2][0], top - size / 12, size * 2 / 5, leaves);
  }

  static void bush(Canvas c, ArtRandom random, int x, int ground, int size, int[] leaves) {
    Plants.foliage(c, random, leaves, 1.1, Plants.blob(x - size / 3, ground - size / 4, size * 3 / 5, size * 2 / 5), Plants.blob(x + size / 2, ground - size / 4, size / 2, size / 3),
        Plants.blob(x + size / 8, ground - size / 2, size * 3 / 5, size * 2 / 5));
  }

  /** Mushroom that is as big as a tree, with white dots on its cap. Some of them have a door and a window. */
  static void mushroom(Canvas c, ArtRandom random, int x, int ground, int size, int[] cap, boolean home) {
    int[] stem = ramp("a08460 c8b088 e8d8b4 fff4dc");
    int wide = size * 5 / 9;
    int high = size * 4 / 9;
    int top = ground - size + high;
    for (int y = top - 3; y < ground + 3; y++) {
      double part = (double) (y - top) / (ground - top);
      double half = size * (home ? .17 : .1) * (.86 + .4 * part * part);
      for (int dx = (int) -half; dx <= half; dx++) {
        c.px(x + dx, y, tone(stem, 1.7 + dx * 1.5 / (half + 1) - (part < .3 ? (1 - part * 3) * 1.6 : 0) + (Noise.line(dx * .7 + y * .06) - .5) * .9));
      }
    }
    for (int row = 0; row <= high + 3; row++) {
      double part = (double) row / high;
      double half = row <= high ? wide * Math.pow(1 - Math.pow(1 - part, 2.3), .52) : wide * (1 - (row - high) * .11);
      for (int dx = (int) -half; dx <= half; dx++) {
        double side = dx / (double) wide;
        // The lower edge bends down at both sides, and there the lamellas are visible.
        int y = ground - size + row + (int) Math.round(side * side * 3 * part);
        boolean below = row > high - 1;
        double light = below ? .4 + (Math.floorMod(dx, 3) == 0 ? .9 : 0) : cap.length - 1.6 - part * 2.4 + side * 1.2 + Shape.grain(random) * .45;
        // Two pixels high, so no hole stays where the edge bends down.
        c.rect(x + dx, y, 1, 2, below ? tone(stem, light) : tone(cap, light));
      }
    }
    for (int[] dot : new int[][] {{-52, 62, 9}, {-18, 30, 11}, {26, 48, 12}, {62, 70, 8}, {-28, 76, 7}, {8, 12, 7}}) {
      double r = dot[2] * wide / 100.0;
      Shape spot = Shape.ellipse(x + dot[0] * wide / 100.0, ground - size + dot[1] * high / 100.0, r * 1.25, r);
      Shape.fill(c, spot, ramp("e8ccb4 fff0dc ffffff"), (xx, yy) -> 1.6);
    }
    if (home) {
      Buildings.door(c, x - 3, ground + 1, 7, 11);
      Buildings.window(c, x + size / 12, top + 5, 5, 5, "ffd870");
    }
  }

  /** Sunflower that looks at the visitor. */
  static void sunflower(Canvas c, int x, int ground, int height, int size) {
    int[] green = ramp("3c5c18 5c8424 80a838 a8cc50");
    int top = ground - height;
    for (int y = top; y < ground + 3; y++) {
      int sway = (int) Math.round(Math.sin((y - top) * 2.4 / height) * height * .05);
      c.rect(x + sway - 1, y, 1, 1, green[0]);
      c.rect(x + sway, y, 1, 1, green[2]);
      c.rect(x + sway + 1, y, 1, 1, green[1]);
    }
    for (int i = 0; i < Math.max(2, height / 16); i++) {
      int side = i % 2 == 0 ? 1 : -1;
      int y = ground - 8 - i * 13;
      for (int step = 1; step < 10; step++) {
        int wide = step < 4 ? step : 7 - step / 2;
        int leafY = y - (int) Math.round(Math.sin(step * .32) * 5);
        c.rect(x + side * step + 1, leafY - wide / 2, 1, wide, green[side > 0 ? 2 : 1]);
        c.px(x + side * step + 1, leafY - wide / 2, green[3]);
        c.px(x + side * step + 1, leafY + (wide - 1) / 2, green[0]);
      }
    }
    int[] petal = ramp("b86808 e89814 ffc020 ffdc48 fff09c");
    for (int dy = -size; dy <= size; dy++) {
      for (int dx = -size; dx <= size; dx++) {
        double far = Math.hypot(dx, dy) / size;
        double ray = Math.cos(Math.atan2(dy, dx) * 13);
        if (far <= .86 + .14 * ray) {
          double light = 2.1 + ray * 1.2 + (dx - dy) * .5 / size - (far < .55 ? 1.2 : 0);
          int seeds = far > .4 ? rgb("4a2408") : (dx + dy & 1) == 0 ? rgb(dx - dy > 0 ? "a86c2c" : "8c5420") : rgb("5c300c");
          c.px(x + dx, top + dy, far < .48 ? seeds : tone(petal, light));
        }
      }
    }
  }

  // --- rocks and islands ---

  /** Boulder with round edges, cracks, and moss or snow on top. */
  static void rock(Canvas c, int x, int ground, int half, int height, int[] tones, int[] cover) {
    double wild = x * .37;
    for (int dx = -half; dx <= half; dx++) {
      double side = (double) dx / half;
      double up = height * Math.pow(1 - Math.pow(Math.abs(side), 2.4), .55) * (.86 + .24 * Noise.line(wild + dx / 7.0));
      int top = ground - (int) Math.round(up);
      int thick = cover == null ? 0 : (int) (2 + Noise.line(wild + 40 + dx / 3.0) * 4 * (1 - Math.abs(side) * .5));
      // The lower edge is round, too, so the rock lies in the ground and not on it.
      int end = ground + 3 - (int) Math.round(Math.pow(side, 4) * Math.min(7, height * .3) + Noise.line(wild + 33 + dx / 4.0) * 2);
      for (int y = top; y < end; y++) {
        int depth = y - top;
        double crack = Noise.line(wild + 9 + (dx + depth * .6) / 5.0) + Noise.line(wild + 70 + (depth - dx * .3) / 6.0);
        double light = tones.length * .5 + side * 1.6 - depth * 1.5 / height + (crack - 1) * 1.6 + (depth < 2 ? .8 : 0);
        c.px(x + dx, y, depth < thick ? tone(cover, cover.length - 1 - depth * .7 + side * .8) : tone(tones, light));
      }
    }
  }

  /** Crystals that grow in a bunch, with bright edges. */
  static void crystals(Canvas c, int x, int ground, int height, int[] tones) {
    int[][] parts = {{-34, 52, -10}, {34, 60, 10}, {-17, 76, -5}, {18, 84, 6}, {0, 100, 0}};
    for (int[] part : parts) {
      int tall = height * part[1] / 100;
      double half = Math.max(2, height * .075 * (.7 + part[1] / 300.0));
      for (int row = 0; row < tall; row++) {
        double tip = Math.min(1, row / (half * 1.9));
        int y = ground - tall + row + 2;
        double mid = x + part[0] * height / 100.0 * .55 + part[2] * height / 100.0 * (1 - (double) row / tall);
        int left = (int) Math.round(mid - half * tip);
        int right = (int) Math.round(mid + half * tip);
        int edge = (int) Math.round(mid + half * .25 * tip);
        for (int xx = left; xx <= right; xx++) {
          int color = xx == left ? tones[0] : xx < edge ? tones[1] : xx == edge ? tones[4] : xx == right ? tones[1] : tones[3];
          boolean shine = (row + xx * 2) % 23 < 3 && xx > edge;
          c.px(xx, y, shine ? tones[4] : row > tall * 3 / 4 && xx != edge ? tones[xx < edge ? 0 : 2] : color);
        }
      }
    }
  }

  /** Island that floats in the air: a round meadow, and below it a rough rock that ends in several tips. */
  static void island(Canvas c, int x, int y, int half, int[] grass, int[] stone) {
    double wild = x * .53 + y;
    for (int dx = -half; dx <= half; dx++) {
      double side = (double) dx / half;
      double round = Math.sqrt(1 - side * side);
      int top = y - (int) Math.round(half * .1 * round + Noise.line(wild + dx / 9.0) * 3 * round);
      int rim = y + (int) Math.round(half * .13 * round);
      double lobes = .62 + .3 * Noise.line(wild + 30 + dx / (half * .22)) + .22 * Noise.line(wild + 60 + dx / 5.0);
      int deep = (int) Math.round(half * 1.02 * Math.pow(1 - Math.pow(Math.abs(side), 1.7), .9) * lobes);
      for (int row = 0; row < deep; row++) {
        double part = (double) row / Math.max(1, half);
        double crack = Noise.line(wild + 11 + (dx - row * .35) / 6.0) * .8 + Noise.line(wild + 90 + (row + dx * .25) / 5.0) * .7;
        double light = 2.5 + side * 1.7 - part * 1.9 + (crack - .75) * 2.2 - (row < 3 ? 1 : 0) + (row == deep - 1 ? -.8 : 0);
        c.px(x + dx, rim + row, tone(stone, light));
      }
      int hang = 2 + (int) (Noise.line(wild + 50 + dx / 2.0) * 6 * round);
      for (int yy = top; yy < rim + hang; yy++) {
        double light = yy == top ? grass.length : yy < rim ? grass.length - 2.2 + side * .7 + (Noise.line(wild + dx * .4 + yy * 1.7) - .5) * 1.8 : 1.6 - (yy - rim) * .35 + side * .5;
        c.px(x + dx, yy, tone(grass, light));
      }
    }
  }

  // --- clouds ---

  private static boolean inside(List<double[]> balls, double x, double y) {
    for (double[] ball : balls) {
      if (Math.pow(x - ball[0], 2) + Math.pow((y - ball[1]) * 1.12, 2) <= ball[2] * ball[2]) {
        return true;
      }
    }
    return false;
  }

  /**
   * Flat cloud like in an old game: one shape with a bright edge at the top and two soft shadows at the bottom. The
   * shape is made of circles, and each of them is its place and its radius.
   */
  static void cloud(Canvas c, List<double[]> balls, int[] tones) {
    double top = c.height;
    double end = 0;
    for (double[] ball : balls) {
      top = Math.min(top, ball[1] - ball[2]);
      end = Math.max(end, ball[1] + ball[2]);
    }
    double high = end - top;
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (inside(balls, x, y)) {
          // The same shape a little higher is brighter, so every curve comes back inside of the cloud.
          int tone = !inside(balls, x + 1, y + high * .13) ? 0 : !inside(balls, x + 2, y + high * .3) ? 1 : inside(balls, x, y - 2) ? 2 : 3;
          c.px(x, y, tones[tone]);
        }
      }
    }
  }

  /** Flat bank of clouds that covers everything below it. Its color gets darker in curved stripes. */
  static void bank(Canvas c, List<double[]> balls, int[] tones, double step) {
    for (int x = 0; x < c.width; x++) {
      boolean below = false;
      for (int y = 0; y < c.height; y++) {
        below |= inside(balls, x, y);
        if (below) {
          int tone = tones.length - 1;
          double deep = 2;
          for (int stripe = 1; tone > 0 && (inside(balls, x, y - deep) || !inside(balls, x, y) || y - deep > highest(balls, x)); stripe++) {
            tone--;
            deep += step * stripe;
          }
          c.px(x, y, tones[tone]);
        }
      }
    }
  }

  /** Upper edge of the circles at a place. */
  private static double highest(List<double[]> balls, double x) {
    double top = 1e6;
    for (double[] ball : balls) {
      double left = ball[2] * ball[2] - Math.pow(x - ball[0], 2);
      top = left < 0 ? top : Math.min(top, ball[1] - Math.sqrt(left) / 1.12);
    }
    return top;
  }

  /** Planet with stripes, craters, and a ring that goes around it. */
  static void planet(Canvas c, int x, int y, int size) {
    int[] tones = ramp("6c2c60 983c68 c45c74 e88880 fcb48c ffdcb0");
    int[] ring = ramp("5c50a8 8c80d0 bcb0f0 ece4ff");
    ring(c, x, y, size, ring, true);
    for (int dy = -size; dy <= size; dy++) {
      for (int dx = -size; dx <= size; dx++) {
        double left = size * size - dx * dx - dy * dy;
        if (left >= 0) {
          double light = (dx * .5 - dy * .5 + Math.sqrt(left) * .6) / size;
          double band = Noise.line((dy - dx * .28) / 4.2 + 7) - .5;
          c.px(x + dx, y + dy, tone(tones, light * 3.6 + 1.7 + band * 1.9 + (threshold(x + dx, y + dy) - .5) * .9));
        }
      }
    }
    ring(c, x, y, size, ring, false);
  }

  private static void ring(Canvas c, int x, int y, int size, int[] tones, boolean behind) {
    for (int i = 0; i < 1600; i++) {
      double angle = i * Math.TAU / 1600;
      if (Math.sin(angle) < 0 == behind) {
        for (int line = 0; line < 9; line++) {
          double far = size * 1.42 + line;
          double dx = Math.cos(angle) * far;
          if (line != 5) {
            c.px((int) Math.round(x + dx), (int) Math.round(y + Math.sin(angle) * far * .22 - dx * .3), tones[line < 2 ? 0 : line < 5 ? 2 : line < 7 ? 1 : 3]);
          }
        }
      }
    }
  }
}
