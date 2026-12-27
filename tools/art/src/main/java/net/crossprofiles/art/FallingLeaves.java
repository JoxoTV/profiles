package net.crossprofiles.art;

import java.awt.image.BufferedImage;

/** Leaves that turn over and over while they fall. Every row is another leaf, and its pictures stand side by side. */
final class FallingLeaves {

  static final int SIZE = 23;
  static final int PICTURES = 12;
  static final int KINDS = 3;

  /** Direction from the tip in degrees, and the length of every lobe. */
  private static final double[][] LOBES = {{0, 1.02}, {52, .92}, {-52, .92}, {108, .66}, {-108, .66}};
  private static final int[][] TONES = {Foliage.RED, Foliage.GOLD, Foliage.ORANGE};

  private FallingLeaves() {
  }

  static BufferedImage sheet() {
    Canvas c = new Canvas(SIZE * PICTURES, SIZE * KINDS);
    for (int kind = 0; kind < KINDS; kind++) {
      for (int picture = 0; picture < PICTURES; picture++) {
        Canvas one = new Canvas(SIZE, SIZE);
        leaf(one, kind, (picture + .5) / PICTURES);
        one.outline(TONES[kind][0]);
        c.over(one, picture * SIZE, kind * SIZE);
      }
    }
    return c.image();
  }

  /** @param turn how far the leaf has turned over, from 0 to 1 */
  private static void leaf(Canvas c, int kind, double turn) {
    double middle = (SIZE - 1) / 2.0;
    // It rolls over its long side and swings a little at the same time.
    double flip = Math.cos(turn * Math.TAU);
    double lean = Math.toRadians(new double[] {24, -34, -18}[kind]) + Math.sin(turn * Math.TAU) * .4;
    double width = Math.max(.36, Math.abs(flip));
    boolean oak = kind == 1;
    double size = oak ? 9.4 : 9.6;
    int[] tones = TONES[kind];
    for (int y = 0; y < SIZE; y++) {
      for (int x = 0; x < SIZE; x++) {
        double dx = x - middle;
        double dy = y - middle + (oak ? 0 : -1.2);
        double side = dx * Math.cos(lean) + dy * Math.sin(lean);
        double u = side / width;
        double v = dy * Math.cos(lean) - dx * Math.sin(lean);
        boolean inside = oak ? oak(u, v, size) : maple(u, v, size);
        if (!inside) {
          double bend = (v - size * .4) * .12;
          if (v > 0 && v < size * (oak ? 1.05 : .95) && Math.abs(side - bend) < .55) {
            c.px(x, y, tones[1]);
          }
          continue;
        }
        // One half lies in the light, and the other one in the shade. The back is a little darker.
        boolean lit = side * flip < 0;
        int tone = (lit ? 3 : 2) - (flip < 0 ? 1 : 0);
        if (vein(u, v, side, size, oak)) {
          tone = flip < 0 ? tone + 1 : lit ? 4 : 1;
        }
        c.px(x, y, tones[Math.max(1, Math.min(4, tone))]);
      }
    }
  }

  private static boolean maple(double u, double v, double size) {
    double far = Math.hypot(u, v);
    double direction = Math.toDegrees(Math.atan2(u, -v));
    double reach = size * .4;
    for (double[] lobe : LOBES) {
      double off = Math.abs(direction - lobe[0]);
      reach = Math.max(reach, size * lobe[1] * (1 - Math.min(off, 360 - off) / 38));
    }
    return far <= reach;
  }

  /** Long leaf with round bays at both sides. */
  private static boolean oak(double u, double v, double size) {
    double part = (v + size) / (size * 1.55);
    if (part < 0 || part > 1) {
      return false;
    }
    double half = size * .56 * Math.sin(Math.PI * Math.pow(part, .85)) * (.8 + .28 * Math.cos(part * 4 * Math.TAU + 2.4)) + .3;
    return Math.abs(u) <= half;
  }

  private static boolean vein(double u, double v, double side, double size, boolean oak) {
    if (Math.abs(side) < .5 && v > -size * .78) {
      return true;
    }
    if (oak) {
      double rib = v + Math.abs(u) * .9 + 40;
      return rib - Math.floor(rib / 4) * 4 < .9 && Math.abs(u) < size * .4;
    }
    double far = Math.hypot(u, v);
    double off = Math.abs(Math.abs(Math.toDegrees(Math.atan2(u, -v))) - 52);
    return far > 1 && far < size * .7 && Math.toRadians(off) * far < .55;
  }
}
