package net.crossprofiles.art;

import java.awt.image.BufferedImage;

/**
 * Picture of an emoji in real pixel art. The drawings use positions from 0 to 48, and two of them are one pixel.
 * A pixel belongs to a shape if the shape covers enough of it, so round shapes get clean steps instead of soft edges.
 */
final class EmojiCanvas {

  static final int SIZE = 48;
  static final int PIXELS = 24;
  /** Length of a pixel in the positions of the drawings. */
  static final double PIXEL = (double) SIZE / PIXELS;
  private static final int CHECKS = 5;
  private static final double COVERED = .46;

  private final int[] colors = new int[PIXELS * PIXELS];
  private final boolean[] filled = new boolean[PIXELS * PIXELS];

  /** Picks a color for a pixel with its middle at this place. */
  interface Paint {
    int at(double x, double y);
  }

  /** Picks how strong a color is at a place, from 0 to 1. */
  interface Strength {
    double at(double x, double y);
  }

  private static double middle(int pixel) {
    return (pixel + .5) * PIXEL - .5;
  }

  private static boolean covers(Shape shape, double x, double y) {
    int hits = 0;
    for (int i = 0; i < CHECKS * CHECKS; i++) {
      double dx = ((i % CHECKS + .5) / CHECKS - .5) * PIXEL;
      double dy = ((i / CHECKS + .5) / CHECKS - .5) * PIXEL;
      hits += shape.contains(x + dx, y + dy) ? 1 : 0;
    }
    return hits >= COVERED * CHECKS * CHECKS;
  }

  void paint(Shape shape, Paint paint) {
    for (int i = 0; i < this.colors.length; i++) {
      double x = middle(i % PIXELS);
      double y = middle(i / PIXELS);
      if (covers(shape, x, y)) {
        this.colors[i] = paint.at(x, y);
        this.filled[i] = true;
      }
    }
  }

  /** Mixes a color into everything that is already there, in a few steps like all other colors. */
  void tint(int color, Strength strength) {
    for (int i = 0; i < this.colors.length; i++) {
      double part = Math.rint(Math.min(1, strength.at(middle(i % PIXELS), middle(i / PIXELS))) * 4) / 4;
      if (this.filled[i] && part > 0) {
        this.colors[i] = Palette.mix(this.colors[i], color, part);
      }
    }
  }

  void rect(double x, double y, double width, double height, int color) {
    this.paint((px, py) -> px >= x - .5 && px < x + width - .5 && py >= y - .5 && py < y + height - .5, (px, py) -> color);
  }

  /** One pixel, for small pieces that fly around. */
  void dot(double x, double y, int color) {
    this.pixel((int) Math.floor((x + .5) / PIXEL), (int) Math.floor((y + .5) / PIXEL), color);
  }

  void pixel(int x, int y, int color) {
    if (x >= 0 && x < PIXELS && y >= 0 && y < PIXELS) {
      this.colors[y * PIXELS + x] = color;
      this.filled[y * PIXELS + x] = true;
    }
  }

  void over(EmojiCanvas layer) {
    this.over(layer, 0, 0);
  }

  /** Puts another picture on top and moves it by whole pixels. */
  void over(EmojiCanvas layer, double right, double down) {
    int dx = (int) Math.round(right / PIXEL);
    int dy = (int) Math.round(down / PIXEL);
    for (int i = 0; i < layer.colors.length; i++) {
      if (layer.filled[i]) {
        this.pixel(i % PIXELS + dx, i / PIXELS + dy, layer.colors[i]);
      }
    }
  }

  /** Cuts a hole into everything that is already there. */
  void clear(Shape shape) {
    for (int i = 0; i < this.colors.length; i++) {
      this.filled[i] &= !covers(shape, middle(i % PIXELS), middle(i / PIXELS));
    }
  }

  EmojiCanvas upsideDown() {
    EmojiCanvas turned = new EmojiCanvas();
    for (int i = 0; i < this.colors.length; i++) {
      if (this.filled[i]) {
        turned.pixel(i % PIXELS, PIXELS - 1 - i / PIXELS, this.colors[i]);
      }
    }
    return turned;
  }

  /** One pixel around everything that is there. */
  void outline(int color) {
    boolean[] before = this.filled.clone();
    for (int i = 0; i < before.length; i++) {
      int x = i % PIXELS;
      boolean edge = x > 0 && before[i - 1] || x < PIXELS - 1 && before[i + 1]
          || i >= PIXELS && before[i - PIXELS] || i < before.length - PIXELS && before[i + PIXELS];
      if (edge && !before[i]) {
        this.pixel(x, i / PIXELS, color);
      }
    }
  }

  BufferedImage image() {
    BufferedImage image = new BufferedImage(PIXELS, PIXELS, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < this.colors.length; i++) {
      image.setRGB(i % PIXELS, i / PIXELS, this.filled[i] ? 0xFF000000 | this.colors[i] : 0);
    }
    return image;
  }
}
