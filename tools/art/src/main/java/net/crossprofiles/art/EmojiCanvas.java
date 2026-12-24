package net.crossprofiles.art;

import java.awt.image.BufferedImage;

/**
 * Picture of an emoji. Everything is drawn four times as fine as the result and becomes smaller at the end, so round
 * shapes get soft edges. All positions belong to the finished picture with 48 pixels.
 */
final class EmojiCanvas {

  static final int SIZE = 48;
  private static final int FINE = 4;
  private static final int WIDTH = SIZE * FINE;

  private final int[] colors = new int[WIDTH * WIDTH];
  private final boolean[] filled = new boolean[WIDTH * WIDTH];

  /** Picks a color for a place in the picture. */
  interface Paint {
    int at(double x, double y);
  }

  /** Picks how strong a color is at a place, from 0 to 1. */
  interface Strength {
    double at(double x, double y);
  }

  private static double place(int fine) {
    return (fine + .5) / FINE - .5;
  }

  void paint(Shape shape, Paint paint) {
    for (int i = 0; i < this.colors.length; i++) {
      double x = place(i % WIDTH);
      double y = place(i / WIDTH);
      if (shape.contains(x, y)) {
        this.colors[i] = paint.at(x, y);
        this.filled[i] = true;
      }
    }
  }

  /** Mixes a color into everything that is already there. */
  void tint(int color, Strength strength) {
    for (int i = 0; i < this.colors.length; i++) {
      if (this.filled[i]) {
        double part = strength.at(place(i % WIDTH), place(i / WIDTH));
        this.colors[i] = part <= 0 ? this.colors[i] : Palette.mix(this.colors[i], color, Math.min(1, part));
      }
    }
  }

  void rect(double x, double y, double width, double height, int color) {
    this.paint((px, py) -> px >= x - .5 && px < x + width - .5 && py >= y - .5 && py < y + height - .5, (px, py) -> color);
  }

  void over(EmojiCanvas layer) {
    this.over(layer, 0, 0);
  }

  /** Puts another picture on top and moves it a little. */
  void over(EmojiCanvas layer, double right, double down) {
    int dx = (int) Math.round(right * FINE);
    int dy = (int) Math.round(down * FINE);
    for (int y = Math.max(0, dy); y < Math.min(WIDTH, WIDTH + dy); y++) {
      for (int x = Math.max(0, dx); x < Math.min(WIDTH, WIDTH + dx); x++) {
        int from = (y - dy) * WIDTH + x - dx;
        if (layer.filled[from]) {
          this.colors[y * WIDTH + x] = layer.colors[from];
          this.filled[y * WIDTH + x] = true;
        }
      }
    }
  }

  EmojiCanvas upsideDown() {
    EmojiCanvas turned = new EmojiCanvas();
    for (int i = 0; i < this.colors.length; i++) {
      int to = (WIDTH - 1 - i / WIDTH) * WIDTH + i % WIDTH;
      turned.colors[to] = this.colors[i];
      turned.filled[to] = this.filled[i];
    }
    return turned;
  }

  /** Line around everything that is there. */
  void outline(int color, double width) {
    boolean[] before = this.filled.clone();
    int reach = (int) Math.round(width * FINE);
    for (int i = 0; i < before.length; i++) {
      if (!before[i] && near(before, i % WIDTH, i / WIDTH, reach)) {
        this.colors[i] = color;
        this.filled[i] = true;
      }
    }
  }

  private static boolean near(boolean[] filled, int x, int y, int reach) {
    for (int dy = -reach; dy <= reach; dy++) {
      for (int dx = -reach; dx <= reach; dx++) {
        boolean inside = x + dx >= 0 && x + dx < WIDTH && y + dy >= 0 && y + dy < WIDTH && dx * dx + dy * dy <= reach * reach;
        if (inside && filled[(y + dy) * WIDTH + x + dx]) {
          return true;
        }
      }
    }
    return false;
  }

  /** The finished picture. Every pixel is the mean of a small square. */
  BufferedImage image(int size) {
    int square = WIDTH / size;
    BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < size; y++) {
      for (int x = 0; x < size; x++) {
        int count = 0;
        int[] sums = new int[3];
        for (int i = 0; i < square * square; i++) {
          int from = (y * square + i / square) * WIDTH + x * square + i % square;
          if (this.filled[from]) {
            count++;
            for (int channel = 0; channel < 3; channel++) {
              sums[channel] += this.colors[from] >> channel * 8 & 0xFF;
            }
          }
        }
        if (count > 0) {
          image.setRGB(x, y, count * 255 / (square * square) << 24 | sums[2] / count << 16 | sums[1] / count << 8 | sums[0] / count);
        }
      }
    }
    return image;
  }
}
