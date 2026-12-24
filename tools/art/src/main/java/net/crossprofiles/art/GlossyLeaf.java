package net.crossprofiles.art;

/**
 * Big leaf with a glowing rim. {@code bend} curves its middle, and the angle is in radians.
 * Tones: deep, dark, base, light, shine, rim, vein.
 */
record GlossyLeaf(int x, int y, double angle, double length, double width, double bend) {

  private double along(int px, int py) {
    return (px - this.x) * Math.cos(this.angle) + (py - this.y) * Math.sin(this.angle);
  }

  /** Position between the stem and the tip. */
  private double t(int px, int py) {
    return Math.max(0.0, this.along(px, py) / this.length);
  }

  /** Distance to the middle of the leaf. */
  private double across(int px, int py) {
    return (py - this.y) * Math.cos(this.angle) - (px - this.x) * Math.sin(this.angle)
        - this.bend * Math.sin(Math.PI * this.t(px, py));
  }

  /** Round shoulders at the stem, a short soft tip at the end. */
  private double half(double t) {
    double shoulder = t < .22 ? Math.pow(t / .22, .5) : 1.0;
    return this.width * Math.min(1.0, shoulder) * (1 - Math.pow(Math.max(0.0, (t - .42) / .58), 2.1));
  }

  boolean covers(int px, int py) {
    double t = this.along(px, py) / this.length;
    return t >= -.02 && t <= 1 && Math.abs(this.across(px, py)) <= this.half(Math.max(0.0, t));
  }

  private boolean atEdge(int px, int py) {
    for (int[] step : Decoration.AROUND) {
      if (!this.covers(px + step[0], py + step[1])) {
        return true;
      }
    }
    return false;
  }

  int tone(int px, int py) {
    double t = this.t(px, py);
    double v = this.across(px, py);
    double k = v / Math.max(1.0, this.half(t));
    double rib = this.along(px, py) - Math.abs(v) * .75;
    if (this.atEdge(px, py)) {
      return v < 0 || t > .8 ? 5 : 3;
    }
    if (Math.abs(v) < .6 && t < .93) {
      return 6;
    }
    if (rib - Math.floor(rib / 6.5) * 6.5 < .9 && Math.abs(k) < .82 && t > .12 && t < .85) {
      return v < 0 ? 3 : 2;
    }
    if (v < 0) {
      return k > -.72 && k < -.38 && t > .25 && t < .62 ? 4 : k < -.3 ? 3 : 2;
    }
    return k < .3 ? 2 : k < .72 ? 1 : 0;
  }

  /** @param angle direction in degrees, where 0 points to the right and 90 down */
  static void draw(Canvas c, int edge, int x, int y, double angle, double length, double width, double bend, int[] tones) {
    Decoration.outlined(c, edge, layer -> {
      GlossyLeaf leaf = new GlossyLeaf(x, y, Math.toRadians(angle), length, width, bend);
      int reach = (int) (length + width) + 3;
      for (int py = y - reach; py <= y + reach; py++) {
        for (int px = x - reach; px <= x + reach; px++) {
          if (leaf.covers(px, py)) {
            layer.px(px, py, tones[leaf.tone(px, py)]);
          }
        }
      }
    });
  }
}
