package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/**
 * Helps to draw an animal in all of its sizes. The middle of the animal is 0, its feet stand at height 0, and everything is
 * measured for a grown one.
 */
final class PetRig {

  static final int SIZE = 48;
  /** Pictures of an animal, side by side. The last three show what only this kind can do. */
  static final int POSES = 8;
  static final int IDLE = 0;
  static final int BREATH = 1;
  static final int BLINK = 2;
  static final int SLEEP = 3;
  static final int HAPPY = 4;
  static final int ACT = 5;

  /** How an animal looks at. */
  enum Eyes {
    OPEN,
    CLOSED,
    HAPPY,
    WIDE
  }

  private static final double[] SCALES = {.64, .8, .92, 1, 1};
  private static final double GROUND = 45;

  final Canvas c = new Canvas(SIZE, SIZE);
  final int stage;
  final int pose;
  final double scale;
  /** Main color, belly, and the color of marks. Every ramp goes from the outline to the brightest tone. */
  final int[] fur;
  final int[] soft;
  final int[] accent;
  double lift;
  double shift;
  private double[] head = {0, 30};
  private double[] neck = {0, 16};
  boolean bare;

  PetRig(int stage, int pose, int[] fur, int[] soft, int[] accent) {
    this.stage = stage;
    this.pose = pose;
    this.scale = SCALES[stage];
    this.fur = fur;
    this.soft = soft;
    this.accent = accent;
  }

  boolean marked() {
    return this.stage >= 3;
  }

  boolean master() {
    return this.stage == 4;
  }

  /** The head of a young animal is bigger. */
  double head() {
    return this.stage == 0 ? 1.2 : this.stage == 1 ? 1.08 : 1;
  }

  boolean is(int pose) {
    return this.pose == pose;
  }

  double x(double x) {
    return SIZE / 2.0 - .5 + (x + this.shift) * this.scale;
  }

  double y(double y) {
    return GROUND - (y + this.lift) * this.scale;
  }

  /** Remembers where the top of the head and the neck are, for the things that the animal wears. */
  void anchors(double headX, double headY, double neckX, double neckY) {
    this.head = new double[] {this.x(headX), this.y(headY)};
    this.neck = new double[] {this.x(neckX), this.y(neckY)};
  }

  int[] places() {
    return new int[] {(int) Math.round(this.head[0]), (int) Math.round(this.head[1]), (int) Math.round(this.neck[0]), (int) Math.round(this.neck[1]), this.bare ? 1 : 0};
  }

  // --- parts ---

  void ball(double x, double y, double rx, double ry, int[] tones) {
    this.shape(Shape.ellipse(this.x(x), this.y(y), Math.max(1, rx * this.scale), Math.max(1, ry * this.scale)), this.x(x), this.y(y), rx * this.scale, ry * this.scale, tones);
  }

  private void shape(Shape shape, double cx, double cy, double rx, double ry, int[] tones) {
    Decoration.outlined(this.c, tones[0], layer -> Shape.smooth(layer, shape, tones, (px, py) -> shade(px, py, cx, cy, rx, ry)));
  }

  private static double shade(double px, double py, double cx, double cy, double rx, double ry) {
    double light = 2.55 - (px - cx) / Math.max(3, rx) * .55 - (py - cy) / Math.max(3, ry) * 1.05;
    return Math.max(1, light);
  }

  /** The same without a line around it, for marks and bellies. */
  void patch(double x, double y, double rx, double ry, int[] tones) {
    double cx = this.x(x);
    double cy = this.y(y);
    Shape shape = Shape.ellipse(cx, cy, Math.max(.8, rx * this.scale), Math.max(.8, ry * this.scale));
    Shape.smooth(this.c, (px, py) -> shape.contains(px, py) && this.inside(px, py), tones, (px, py) -> shade(px, py, cx, cy, rx * this.scale, ry * this.scale));
  }

  private boolean inside(double x, double y) {
    int px = (int) x;
    int py = (int) y;
    return px >= 0 && py >= 0 && px < SIZE && py < SIZE && this.c.filled(px, py);
  }

  /** @param corners places in the measures of the animal */
  void poly(int[] tones, double light, double... corners) {
    double[] moved = this.moved(corners);
    Shape shape = Shape.polygon(moved);
    Decoration.outlined(this.c, tones[0], layer -> Shape.smooth(layer, shape, tones, (px, py) -> light - (py - moved[1]) * .03));
  }

  void flat(int color, double... corners) {
    Shape shape = Shape.polygon(this.moved(corners));
    for (int py = 0; py < SIZE; py++) {
      for (int px = 0; px < SIZE; px++) {
        if (shape.contains(px, py)) {
          this.c.px(px, py, color);
        }
      }
    }
  }

  private double[] moved(double[] corners) {
    double[] moved = new double[corners.length];
    for (int i = 0; i < corners.length; i++) {
      moved[i] = i % 2 == 0 ? this.x(corners[i]) : this.y(corners[i]);
    }
    return moved;
  }

  /** Soft line through three places that gets thinner or thicker. */
  void limb(double x0, double y0, double x1, double y1, double x2, double y2, double start, double end, int[] tones) {
    Decoration.outlined(this.c, tones[0], layer -> {
      for (int i = 0; i <= 60; i++) {
        double t = i / 60.0;
        double x = (1 - t) * (1 - t) * x0 + 2 * t * (1 - t) * x1 + t * t * x2;
        double y = (1 - t) * (1 - t) * y0 + 2 * t * (1 - t) * y1 + t * t * y2;
        double r = Math.max(.7, (start + (end - start) * t) * this.scale);
        Skies.dot(layer, this.x(x), this.y(y), r, tones[2]);
      }
      for (int i = 0; i <= 60; i++) {
        double t = i / 60.0;
        double x = (1 - t) * (1 - t) * x0 + 2 * t * (1 - t) * x1 + t * t * x2;
        double y = (1 - t) * (1 - t) * y0 + 2 * t * (1 - t) * y1 + t * t * y2;
        double r = Math.max(.5, (start + (end - start) * t) * this.scale * .5);
        Skies.dot(layer, this.x(x) - r * .5, this.y(y) - r * .5, r, tones[3]);
      }
    });
  }

  /** Thin line without an edge, for whiskers, mouths, and marks. */
  void line(int color, double... places) {
    for (int i = 0; i + 3 < places.length; i += 2) {
      double x0 = this.x(places[i]);
      double y0 = this.y(places[i + 1]);
      double x1 = this.x(places[i + 2]);
      double y1 = this.y(places[i + 3]);
      int steps = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))) + 1;
      for (int step = 0; step <= steps; step++) {
        double t = (double) step / steps;
        this.c.px((int) Math.round(x0 + (x1 - x0) * t), (int) Math.round(y0 + (y1 - y0) * t), color);
      }
    }
  }

  void dot(double x, double y, double r, int color) {
    Skies.dot(this.c, this.x(x), this.y(y), Math.max(.6, r * this.scale), color);
  }

  void px(double x, double y, int dx, int dy, int color) {
    this.c.px((int) Math.round(this.x(x)) + dx, (int) Math.round(this.y(y)) + dy, color);
  }

  void rect(double x, double y, int dx, int dy, int w, int h, int color) {
    this.c.rect((int) Math.round(this.x(x)) + dx, (int) Math.round(this.y(y)) + dy, w, h, color);
  }

  // --- faces ---

  /** Two big eyes at the same height. */
  void eyes(double left, double right, double y, int iris, Eyes look) {
    this.eye(left, y, iris, look);
    this.eye(right, y, iris, look);
  }

  void eye(double x, double y, int iris, Eyes look) {
    int dark = rgb("160c14");
    int size = this.stage == 0 ? 4 : this.scale > .95 ? 5 : 4;
    int px = (int) Math.round(this.x(x)) - 2;
    int py = (int) Math.round(this.y(y)) - size / 2;
    switch (look) {
      case OPEN, WIDE -> {
        this.c.notched(px, py, 4, size, 1, dark);
        this.c.rect(px + 1, py + size - 2, 2, 1, iris);
        this.c.rect(px, py + 1, 2, size > 4 ? 2 : 1, rgb("ffffff"));
        this.c.px(px + 1, py + 1, rgb("ffffff"));
        if (look == Eyes.WIDE) {
          this.c.px(px + 3, py + size - 2, rgb("ffffff"));
        }
      }
      case CLOSED -> {
        this.c.rect(px, py + size / 2, 1, 1, dark);
        this.c.rect(px + 1, py + size / 2 + 1, 2, 1, dark);
        this.c.rect(px + 3, py + size / 2, 1, 1, dark);
      }
      case HAPPY -> {
        this.c.rect(px, py + size / 2 + 1, 1, 1, dark);
        this.c.rect(px + 1, py + size / 2, 2, 1, dark);
        this.c.rect(px + 3, py + size / 2 + 1, 1, 1, dark);
        this.c.rect(px - 1, py + size / 2 + 2, 1, 1, dark);
        this.c.rect(px + 4, py + size / 2 + 2, 1, 1, dark);
      }
    }
  }

  void cheeks(double left, double right, double y) {
    for (double x : new double[] {left, right}) {
      this.rect(x, y, -1, 0, 3, 2, rgb("ff9a9a"));
    }
  }

  /** Mouth of a cat, or an open one if it is happy. */
  void mouth(double x, double y, boolean open) {
    int dark = rgb("3c1418");
    if (open) {
      this.rect(x, y, -2, 0, 5, 1, dark);
      this.rect(x, y, -1, 1, 3, 2, rgb("e85c70"));
      this.px(x, y, -2, 1, dark);
      this.px(x, y, 2, 1, dark);
      this.rect(x, y, -1, 3, 3, 1, dark);
      return;
    }
    this.px(x, y, -2, 0, dark);
    this.px(x, y, -1, 1, dark);
    this.px(x, y, 0, 0, dark);
    this.px(x, y, 1, 1, dark);
    this.px(x, y, 2, 0, dark);
  }

  void nose(double x, double y, int color) {
    this.rect(x, y, -1, 0, 3, 1, color);
    this.px(x, y, 0, 1, color);
  }

  /** Golden medal on a ribbon, which only a master wears. */
  void medal(double x, double y) {
    int[] gold = ramp("5c3408 b87818 f0b838 ffe080 ffffff");
    Decoration.outlined(this.c, gold[0], layer -> {
      Skies.dot(layer, this.x(x), this.y(y), 2.3, gold[2]);
      layer.px((int) Math.round(this.x(x)) - 1, (int) Math.round(this.y(y)) - 1, gold[4]);
      layer.px((int) Math.round(this.x(x)) + 1, (int) Math.round(this.y(y)) + 1, gold[1]);
    });
  }

  /** Small letters of sleep are drawn by the addon, so here the animal only lies down. */
  static Eyes look(PetRig rig) {
    return rig.is(BLINK) || rig.is(SLEEP) ? Eyes.CLOSED : rig.is(HAPPY) ? Eyes.HAPPY : Eyes.OPEN;
  }
}
