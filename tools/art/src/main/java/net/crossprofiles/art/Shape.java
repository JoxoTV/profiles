package net.crossprofiles.art;

import java.awt.geom.Path2D;

/** An area of a picture that can be filled with many small tones. */
interface Shape {

  boolean contains(double x, double y);

  default Shape and(Shape other) {
    return (x, y) -> this.contains(x, y) || other.contains(x, y);
  }

  default Shape without(Shape other) {
    return (x, y) -> this.contains(x, y) && !other.contains(x, y);
  }

  /** Picks a tone from the ramp of a shape, where 0 is the darkest. */
  interface Tone {
    double at(int x, int y);
  }

  static Shape ellipse(double cx, double cy, double rx, double ry) {
    return (x, y) -> Math.pow((x - cx) / rx, 2) + Math.pow((y - cy) / ry, 2) <= 1;
  }

  static Shape line(double x0, double y0, double x1, double y1, double width) {
    double length = Math.pow(x1 - x0, 2) + Math.pow(y1 - y0, 2);
    return (x, y) -> {
      double t = Math.max(0, Math.min(1, ((x - x0) * (x1 - x0) + (y - y0) * (y1 - y0)) / length));
      return Math.hypot(x - x0 - (x1 - x0) * t, y - y0 - (y1 - y0) * t) <= width / 2;
    };
  }

  static Shape roundBox(double left, double top, double right, double bottom, double radius) {
    return (x, y) -> {
      double dx = Math.max(0, Math.max(left + radius - x, x - right + radius));
      double dy = Math.max(0, Math.max(top + radius - y, y - bottom + radius));
      return x >= left && x <= right && y >= top && y <= bottom && Math.hypot(dx, dy) <= radius;
    };
  }

  /**
   * Area with soft edges. The first two numbers are the start, and six more follow for every curve: two points that pull it, and
   * its end.
   */
  static Shape curves(double... points) {
    Path2D path = new Path2D.Double();
    path.moveTo(points[0], points[1]);
    for (int i = 2; i < points.length; i += 6) {
      path.curveTo(points[i], points[i + 1], points[i + 2], points[i + 3], points[i + 4], points[i + 5]);
    }
    path.closePath();
    return path::contains;
  }

  /** Area between straight lines. The points stand one after the other, as x and y. */
  static Shape polygon(double... points) {
    return (x, y) -> {
      boolean inside = false;
      for (int i = 0, last = points.length - 2; i < points.length; last = i, i += 2) {
        boolean crosses = points[i + 1] > y != points[last + 1] > y;
        if (crosses && x < (points[last] - points[i]) * (y - points[i + 1]) / (points[last + 1] - points[i + 1]) + points[i]) {
          inside = !inside;
        }
      }
      return inside;
    };
  }

  /** Star with five tips that stands on two of them. */
  static Shape star(double cx, double cy, double outer, double inner) {
    double[] points = new double[20];
    for (int i = 0; i < 10; i++) {
      double angle = -Math.PI / 2 + i * Math.PI / 5;
      double far = i % 2 == 0 ? outer : inner;
      points[i * 2] = cx + Math.cos(angle) * far;
      points[i * 2 + 1] = cy + Math.sin(angle) * far;
    }
    return polygon(points);
  }

  /** Star with round tips. */
  static Shape softStar(double cx, double cy, double outer, double inner, double round) {
    Shape star = star(cx, cy, outer - round, inner - round * .55);
    for (int i = 0; i < 10; i++) {
      double from = -Math.PI / 2 + i * Math.PI / 5;
      double to = from + Math.PI / 5;
      double near = (i % 2 == 0 ? outer - round : inner - round * .55);
      double far = (i % 2 == 0 ? inner - round * .55 : outer - round);
      star = star.and(line(cx + Math.cos(from) * near, cy + Math.sin(from) * near, cx + Math.cos(to) * far, cy + Math.sin(to) * far, round * 2));
    }
    return star;
  }

  /** Starts with a tip at the top and is widest at the bottom. */
  static Shape cone(double cx, double top, double bottom, double half) {
    return (x, y) -> y >= top && y <= bottom && Math.abs(x - cx) <= half * (y - top) / (bottom - top) + .3;
  }

  /** Triangle that points to the right, like the button that starts a video. */
  static Shape play(double left, double cy, double size) {
    return (x, y) -> x >= left && x <= left + size && Math.abs(y - cy) <= (left + size - x) * .6 + .3;
  }

  /**
   * Fills a shape with many small pixels, like the leaves around the forest frame. Its upper left edge catches the
   * light, and the lower right edge lies in the shadow.
   */
  static void fill(Canvas c, Shape shape, int[] tones, Tone tone) {
    ArtRandom random = new ArtRandom(7);
    for (int y = -c.margin; y < c.height - c.margin; y++) {
      for (int x = -c.margin; x < c.width - c.margin; x++) {
        double grain = grain(random);
        if (shape.contains(x, y)) {
          double light = tone.at(x, y) + grain;
          light += !shape.contains(x - 1, y - 1) ? 1 : 0;
          light -= !shape.contains(x + 1, y + 1) ? 1 : 0;
          c.px(x, y, tones[Math.max(0, Math.min(tones.length - 1, (int) Math.floor(light)))]);
        }
      }
    }
  }

  /** Fills a shape with clean tones and without any grain, for small signs. */
  static void smooth(Canvas c, Shape shape, int[] tones, Tone tone) {
    for (int y = -c.margin; y < c.height - c.margin; y++) {
      for (int x = -c.margin; x < c.width - c.margin; x++) {
        if (shape.contains(x, y)) {
          double light = tone.at(x, y) + (!shape.contains(x - 1, y - 1) ? 1 : 0) - (!shape.contains(x + 1, y + 1) ? 1 : 0);
          c.px(x, y, tones[Math.max(0, Math.min(tones.length - 1, (int) Math.floor(light)))]);
        }
      }
    }
  }

  /** Fills a shape with clean tones, and its edges look like the rest. */
  static void flat(Canvas c, Shape shape, int[] tones, Tone tone) {
    for (int y = -c.margin; y < c.height - c.margin; y++) {
      for (int x = -c.margin; x < c.width - c.margin; x++) {
        if (shape.contains(x, y)) {
          c.px(x, y, tones[Math.max(0, Math.min(tones.length - 1, (int) Math.floor(tone.at(x, y))))]);
        }
      }
    }
  }

  /** Small change of the light that is different for every pixel. */
  static double grain(ArtRandom random) {
    double value = random.next();
    return value < .12 ? -1.1 : value > .9 ? 1.1 : (value - .5) * .9;
  }
}
