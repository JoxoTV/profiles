package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/**
 * Japanese bamboo hat that bows forward, with its chin cord as a ring around the head and a blue ribbon.
 * The hat is a real cone in space, so the brim opens when it bows.
 */
final class KasaDecoration extends Decoration {

  private static final int[] BAMBOO = ramp("3e2c10 604819 876a2a ae8c3e cfae58 e8cf82 faebb8");
  private static final int[] CORD = ramp("4a3418 74562a 9e7c44 c8a86a");
  private static final int[] RIBBON = ramp("16305c 24509a 3c7cd0 84b8f0");
  private static final int EDGE = rgb("1e1406");

  private static final double RADIUS = 31.0;
  private static final double HEIGHT = 15.5;
  /** Length of the straw from the tip to the brim. */
  private static final double SLANT = Math.hypot(RADIUS, HEIGHT);

  @Override
  Canvas draw(int frame) {
    // 0 is upright, 1 is the deepest bow. The hat stays a moment at both ends.
    double wave = Math.sin((double) frame / FRAMES * Math.TAU);
    double bow = .5 + .5 * Math.signum(wave) * Math.pow(Math.abs(wave), .8);
    Canvas c = area();
    outlined(c, EDGE, layer -> cord(layer, frame));
    outlined(c, EDGE, layer -> ribbon(layer, frame));
    outlined(c, EDGE, layer -> hat(layer, Math.toRadians(5 + 15 * bow), Math.toRadians(sway(frame, 2, 1.2)), 18 + bow));
    return c;
  }

  /** Looks at every pixel along the line of sight and finds the point where it meets the cone. */
  private static void hat(Canvas c, double pitch, double roll, double brimY) {
    for (int py = -MARGIN; py < SIZE + MARGIN; py++) {
      for (int px = -MARGIN; px < SIZE + MARGIN; px++) {
        double sx = px + .5 - MID;
        double sy = py + .5 - brimY;
        double x = sx * Math.cos(roll) + sy * Math.sin(roll);
        double y = sy * Math.cos(roll) - sx * Math.sin(roll);
        double z = depth(x, y, pitch);
        // The same point as the hat sees it: its height above the brim and how far it lies in front of the middle.
        double up = z * Math.sin(pitch) - y * Math.cos(pitch);
        double front = z * Math.cos(pitch) + y * Math.sin(pitch);
        if (up >= 0 && up <= HEIGHT) {
          c.px(px, py, BAMBOO[bamboo(x, front, (1 - up / HEIGHT) * SLANT)]);
        }
      }
    }
  }

  /** Solves the equation of the cone for the point that is closest to the viewer. NaN if the line misses it. */
  private static double depth(double x, double y, double pitch) {
    double sin = Math.sin(pitch);
    double cos = Math.cos(pitch);
    double slope = RADIUS / HEIGHT;
    double reach = RADIUS + slope * y * cos;
    double a = cos * cos - slope * slope * sin * sin;
    double b = y * sin * cos + reach * slope * sin;
    double d = x * x + y * y * sin * sin - reach * reach;
    return (-b + Math.sqrt(b * b - a * d)) / a;
  }

  /**
   * Bamboo strips run from the tip to the brim. Every strip has the knots of a real bamboo cane, and two
   * woven rings hold them together. {@code down} is the way from the tip along the surface.
   */
  private static int bamboo(double x, double front, double down) {
    double around = Math.atan2(x, front);
    double side = Math.abs(Math.sin(around));
    if (down > SLANT - 2.6) {
      // Rope that is wound around the brim.
      boolean turn = Math.floorMod((int) Math.floor(Math.toDegrees(around) / 6), 2) == 0;
      return side > .8 ? turn ? 6 : 5 : turn ? 5 : 3;
    }
    if (down < 4.4) {
      return x < 0 ? 6 : 4;
    }
    // Light comes from above and grazes the two slopes, the front stays darker.
    double light = .32 + .42 * Math.pow(side, 3) - .07 * Math.sin(around);
    for (double ring : new double[] {13, 25}) {
      if (Math.abs(down - ring) < 1.2) {
        // Woven ring: it goes over and under the strips.
        boolean over = Math.floorMod((int) Math.floor(Math.toDegrees(around) / 12), 2) == 0;
        return tone(light + (over ? .24 : -.1));
      }
    }
    double angle = down < 13 ? 36 : 18;
    double strips = Math.toDegrees(around) / angle + .5;
    int strip = (int) Math.floor(strips);
    double across = strips - strip;
    // Width of a strip on the screen. Near the sides, the strips lie almost in one line and lose their details.
    double width = Math.toRadians(angle) * down * RADIUS / SLANT * Math.max(.25, Math.abs(Math.cos(around)));
    if (width > 2.4 && across * width < 1) {
      return tone(light - .24);
    }
    double knot = (down + Math.floorMod(strip * 4, 11)) % 11;
    if (width > 2 && knot < 1) {
      return tone(light + .2);
    }
    if (width > 2 && knot < 2) {
      return tone(light - .12);
    }
    // Every strip is round, so it is brighter on its left side.
    return tone(light + (width > 2.4 && across < .55 ? .1 : 0));
  }

  private static int tone(double light) {
    return Math.max(0, Math.min(BAMBOO.length - 1, (int) (light * BAMBOO.length)));
  }

  /** The cord follows the square head at a small distance. */
  private static void cord(Canvas c, int frame) {
    // A soft light runs around the cord.
    double light = -(double) frame / FRAMES * 360;
    for (int py = 16; py < SIZE + MARGIN; py++) {
      for (int px = -MARGIN; px < SIZE + MARGIN; px++) {
        double dx = px + .5 - MID;
        double dy = py + .5 - MID;
        double r = Math.pow(Math.pow(Math.abs(dx), 4) + Math.pow(Math.abs(dy), 4), .25);
        if (r < 28.4 || r > 30.6) {
          continue;
        }
        double angle = Math.toDegrees(Math.atan2(dy, dx));
        double away = Math.abs(Math.floorMod(Math.round(angle - light) + 180, 360) - 180);
        int tone = r > 29.6 || dy > 20 ? 1 : 2;
        // Twisted threads.
        if (Math.floorMod(px + py, 3) == 0) {
          tone--;
        }
        c.px(px, py, CORD[Math.min(CORD.length - 1, away < 16 ? tone + 1 : tone)]);
      }
    }
  }

  /** Knot on the left side of the cord with two loose ends. */
  private static void ribbon(Canvas c, int frame) {
    end(c, frame, 0.0, 7.5, 21);
    end(c, frame, 1.3, 1.5, 16);
    c.rect(6, 43, 6, 5, RIBBON[1]);
    c.rect(6, 43, 5, 1, RIBBON[3]);
    c.rect(7, 44, 3, 2, RIBBON[2]);
    c.rect(7, 47, 5, 1, RIBBON[0]);
  }

  private static void end(Canvas c, int frame, double phase, double drift, int length) {
    double turn = (double) frame / FRAMES * Math.TAU;
    for (int i = 0; i < length; i++) {
      double t = (double) i / length;
      int x = round(7 + drift * t * 1.4 + Math.sin(t * 5 - turn + phase) * 2.2 * t);
      double lit = Math.cos(t * 5 - turn + phase);
      c.px(x, 47 + i, RIBBON[lit > .3 ? 3 : 2]);
      c.px(x + 1, 47 + i, RIBBON[lit > -.4 ? 2 : 1]);
      c.px(x + 2, 47 + i, RIBBON[lit > .5 ? 1 : 0]);
    }
  }
}
