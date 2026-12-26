package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.mix;

/** Round things in the sky with real light on them: planets, rings, billowing clouds, and a sun behind a black moon. */
final class Skies {

  /** Where the light comes from, and how far it reaches. */
  record Light(double x, double y, double reach) {
  }

  private Skies() {
  }

  /** Dithered step between the tones, so round things look round with a few colors. */
  private static int pick(int[] tones, double light, int x, int y) {
    double value = light * (tones.length - 1) + (Scenery.threshold(x, y) - .5) * .9;
    return tones[Math.max(0, Math.min(tones.length - 1, (int) Math.round(value)))];
  }

  /**
   * Planet with stripes that bend around it and swirl a little.
   *
   * @param tilt angle of the stripes in degrees
   * @param wild number that makes the stripes of every planet different
   */
  static void planet(Canvas c, double cx, double cy, double r, int[] tones, double tilt, double wild) {
    double cos = Math.cos(Math.toRadians(tilt));
    double sin = Math.sin(Math.toRadians(tilt));
    for (int y = (int) (cy - r) - 1; y <= cy + r + 1; y++) {
      for (int x = (int) (cx - r) - 1; x <= cx + r + 1; x++) {
        double nx = (x - cx) / r;
        double ny = (y - cy) / r;
        double flat = nx * nx + ny * ny;
        if (flat > 1) {
          continue;
        }
        double nz = Math.sqrt(1 - flat);
        double along = nx * cos + ny * sin;
        double across = ny * cos - nx * sin;
        double swirl = Noise.line(wild + along * 2.2 + across * 1.6) * .34;
        double stripe = Noise.line(wild * 3 + (across + swirl) * r * .42) * .34 + Noise.line(wild * 7 + (across + swirl * .6) * r * .9) * .16;
        double light = Math.max(0, nx * -.52 + ny * -.58 + nz * .63);
        c.px(x, y, pick(tones, .08 + light * .72 + (stripe - .25) * (.35 + light * .5), x, y));
      }
    }
  }

  /** Half of a flat ring around a planet: the one behind it, or the one in front of it. */
  static void ring(Canvas c, double cx, double cy, double inner, double outer, double flat, double tilt, int[] tones, boolean front) {
    double cos = Math.cos(Math.toRadians(tilt));
    double sin = Math.sin(Math.toRadians(tilt));
    int reach = (int) outer + 2;
    for (int y = (int) cy - reach; y <= cy + reach; y++) {
      for (int x = (int) cx - reach; x <= cx + reach; x++) {
        double along = (x - cx) * cos + (y - cy) * sin;
        double across = ((y - cy) * cos - (x - cx) * sin) / flat;
        double far = Math.hypot(along, across);
        if (far < inner || far > outer || across > 0 != front) {
          continue;
        }
        double part = (far - inner) / (outer - inner);
        if (part > .58 && part < .68) {
          continue;
        }
        c.px(x, y, pick(tones, .3 + Noise.line(far * .7) * .4 + (part < .58 ? .25 : 0) - (front ? 0 : .12), x, y));
      }
    }
  }

  /**
   * Soft cloud out of a few balls (x, y, radius), like the ones around the head: the light lies on its upper edge, and it gets darker
   * in wide bands towards its lower side. Close to the other light, the edges that look to it shine.
   *
   * @param tones from the shadow to the brightest edge
   */
  static void cloud(Canvas target, int outline, int[] tones, Light glow, int[] glowing, double[]... balls) {
    Decoration.outlined(target, outline, c -> {
      int last = tones.length - 1;
      for (int y = -c.margin; y < c.height - c.margin; y++) {
        for (int x = -c.margin; x < c.width - c.margin; x++) {
          if (!covers(balls, x, y)) {
            continue;
          }
          int depth = 0;
          while (depth < 26 && covers(balls, Math.rint(x - depth * .4), y - depth)) {
            depth++;
          }
          double light = last - (depth <= 1 ? 0 : depth <= 3 ? 1 : depth <= 7 ? 2 : depth <= 12 ? 3 : depth <= 18 ? 4 : 5);
          if (depth > 2) {
            light += folds(balls, x, y);
          }
          int color = tones[(int) Math.max(0, Math.min(last, light))];
          if (glow != null) {
            double far = Math.max(1, Math.hypot(glow.x - x, glow.y - y));
            double near = Math.exp(-far / glow.reach);
            int edge = 0;
            while (edge < 4 && covers(balls, Math.rint(x + (glow.x - x) / far * edge), Math.rint(y + (glow.y - y) / far * edge))) {
              edge++;
            }
            double shine = near * (edge <= 1 ? 1.9 : edge == 2 ? 1.25 : edge == 3 ? .8 : .28);
            if (shine > .22) {
              color = glowing[Math.min(glowing.length - 1, (int) ((shine - .22) * glowing.length))];
            }
          }
          c.px(x, y, color);
        }
      }
    });
  }

  private static boolean covers(double[][] balls, double x, double y) {
    for (double[] ball : balls) {
      double dx = x - ball[0];
      double dy = y - ball[1];
      if (dx * dx + dy * dy <= ball[2] * ball[2] + .5) {
        return true;
      }
    }
    return false;
  }

  /** The upper edges of the balls inside the cloud catch some light, and there is a little shadow behind them. */
  private static double folds(double[][] balls, int x, int y) {
    double change = 0;
    for (double[] ball : balls) {
      double r = ball[2];
      double far = Math.hypot(x - ball[0], y - ball[1]);
      double up = y - ball[1] + (x - ball[0]) * .45;
      if (up < -r * .4 && r > 2.5) {
        change += far >= r - 2.2 && far <= r ? 1 : far > r && far <= r + 1.3 ? -1 : 0;
      }
    }
    return Math.max(-1, Math.min(1, change));
  }

  /**
   * Black moon in front of the sun: a thin white ring, one bright spot like a diamond, and a crown of light around it.
   *
   * @param spot direction of the bright spot in degrees
   * @param power how far the crown reaches, 1 is usual
   */
  static void eclipse(Canvas c, double cx, double cy, double r, double spot, double power, int[] crown, int moon) {
    int reach = (int) (r * 1.9 * power) + 3;
    for (int y = (int) cy - reach; y <= cy + reach; y++) {
      for (int x = (int) cx - reach; x <= cx + reach; x++) {
        double far = Math.hypot(x - cx, y - cy);
        double angle = Math.atan2(y - cy, x - cx);
        double near = Math.max(0, Math.cos(angle - Math.toRadians(spot)));
        double wide = r * .1 + r * .13 * Math.pow(near, 6);
        if (far < r) {
          double inside = r - far;
          c.px(x, y, inside < r * .1 * (1 + near) && near > .55 ? mix(moon, crown[crown.length - 2], .55 * (1 - inside / (r * .2))) : moon);
          continue;
        }
        double out = far - r;
        double rays = .72 + .5 * Noise.line(angle * 5.2 + 40) + .25 * Noise.line(angle * 13 + 80);
        double light = out <= wide ? 1.2 : 1.05 * Math.exp(-(out - wide) / (r * .26 * rays * power)) * (.62 + .5 * Math.pow(near, 3));
        double step = light + (Scenery.threshold(x, y) - .5) * .16;
        if (step > .16) {
          c.px(x, y, crown[Math.max(0, Math.min(crown.length - 1, (int) ((step - .16) * crown.length)))]);
        }
      }
    }
  }

  /**
   * Breath of wind: a long, soft line that rolls up at its end.
   *
   * @param turn direction in which it blows, in degrees
   * @param up whether it rolls up to the left side of its way
   * @param tones shadow, base, light
   */
  static void gust(Canvas target, double x, double y, double length, double curl, double turn, boolean up, double width, int[] tones) {
    double[][] way = gustWay(length, curl, up);
    double cos = Math.cos(Math.toRadians(turn));
    double sin = Math.sin(Math.toRadians(turn));
    for (int pass = 0; pass < 3; pass++) {
      for (int i = 0; i < way.length; i++) {
        double part = (double) i / (way.length - 1);
        double r = width / 2 * Math.min(1, Math.min(part * 3.4 + .1, (1 - part) * 7 + .45));
        double px = x + way[i][0] * cos - way[i][1] * sin;
        double py = y + way[i][0] * sin + way[i][1] * cos;
        if (pass == 0) {
          dot(target, px + .5, py + .8, r, tones[0]);
        } else if (pass == 1) {
          dot(target, px, py, r, tones[1]);
        } else if (r > .8) {
          dot(target, px - .4, py - .5, r * .45, tones[2]);
        }
      }
    }
  }

  /** Points of the line before it is turned: a wave, and then a spiral that gets tighter. */
  static double[][] gustWay(double length, double curl, boolean up) {
    int straight = (int) (length * 2);
    int round = (int) (curl * 17);
    double[][] way = new double[straight + round][];
    int side = up ? -1 : 1;
    for (int i = 0; i < straight; i++) {
      double part = (double) i / straight;
      way[i] = new double[] {part * length, Math.sin(part * Math.PI * 2) * length * .035 * (1 - part)};
    }
    for (int i = 0; i < round; i++) {
      double part = (double) i / round;
      double angle = part * Math.PI * 3.1;
      double r = curl * (1 - part * .72);
      way[straight + i] = new double[] {length + Math.sin(angle) * r, side * (curl - Math.cos(angle) * r)};
    }
    return way;
  }

  static void dot(Canvas c, double x, double y, double r, int color) {
    int reach = (int) Math.ceil(r);
    for (int dy = -reach; dy <= reach; dy++) {
      for (int dx = -reach; dx <= reach; dx++) {
        double ox = Math.rint(x) + dx - x;
        double oy = Math.rint(y) + dy - y;
        if (ox * ox + oy * oy <= r * r + .12) {
          c.px((int) Math.rint(x) + dx, (int) Math.rint(y) + dy, color);
        }
      }
    }
  }
}
