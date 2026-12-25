package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Map;

/** Pixel canvas: whole pixels in flat colors, without blur and without half-transparent edges. */
final class Canvas {

  final int width;
  final int height;
  private final int[] colors;
  private final boolean[] filled;
  private final boolean[] locked;

  Canvas(int width, int height) {
    this.width = width;
    this.height = height;
    this.colors = new int[width * height];
    this.filled = new boolean[width * height];
    this.locked = new boolean[width * height];
  }

  void px(int x, int y, int color) {
    if (x < 0 || x >= this.width || y < 0 || y >= this.height || this.locked[y * this.width + x]) {
      return;
    }
    this.colors[y * this.width + x] = color;
    this.filled[y * this.width + x] = true;
  }

  void px(double x, double y, int color) {
    this.px((int) x, (int) y, color);
  }

  void rect(int x, int y, int w, int h, int color) {
    for (int yy = y; yy < y + h; yy++) {
      for (int xx = x; xx < x + w; xx++) {
        this.px(xx, yy, color);
      }
    }
  }

  /** Rectangle whose corners are stepped off by {@code cut} pixels. */
  void notched(int x, int y, int w, int h, int cut, int color) {
    for (int row = 0; row < h; row++) {
      int inset = Math.max(0, cut - Math.min(row, h - 1 - row));
      this.rect(x + inset, y + row, w - inset * 2, 1, color);
    }
  }

  boolean filled(int x, int y) {
    return this.filled[y * this.width + x];
  }

  void clear(int x, int y) {
    this.filled[y * this.width + x] = false;
  }

  /** Protects an area from everything that is drawn afterwards. */
  void lock(int x, int y, int w, int h) {
    for (int yy = Math.max(0, y); yy < Math.min(this.height, y + h); yy++) {
      for (int xx = Math.max(0, x); xx < Math.min(this.width, x + w); xx++) {
        this.locked[yy * this.width + xx] = true;
      }
    }
  }

  void unlock() {
    Arrays.fill(this.locked, false);
  }

  /** Draws a sprite made of text. Dots and spaces are transparent, all other characters are looked up. */
  void stamp(String art, Map<Character, Integer> key, int x, int y, boolean flip) {
    String[] rows = rows(art);
    int widest = widest(rows);
    for (int dy = 0; dy < rows.length; dy++) {
      for (int dx = 0; dx < rows[dy].length(); dx++) {
        char pixel = rows[dy].charAt(dx);
        if (pixel != '.' && pixel != ' ') {
          this.px(x + (flip ? widest - 1 - dx : dx), y + dy, key.get(pixel));
        }
      }
    }
  }

  void stamp(String art, Map<Character, Integer> key, int x, int y) {
    this.stamp(art, key, x, y, false);
  }

  /** Draws another canvas of the same size on top. */
  void over(Canvas layer) {
    for (int i = 0; i < this.colors.length; i++) {
      if (layer.filled[i]) {
        this.colors[i] = layer.colors[i];
        this.filled[i] = true;
      }
    }
  }

  /** Draws a smaller canvas at a place. */
  void over(Canvas part, int x, int y) {
    for (int i = 0; i < part.colors.length; i++) {
      if (part.filled[i]) {
        this.px(x + i % part.width, y + i / part.width, part.colors[i]);
      }
    }
  }

  /** One dark pixel around the whole silhouette, so it reads on any background. */
  void outline(int color) {
    boolean[] before = this.filled.clone();
    for (int y = 0; y < this.height; y++) {
      for (int x = 0; x < this.width; x++) {
        int i = y * this.width + x;
        boolean edge = x > 0 && before[i - 1] || x < this.width - 1 && before[i + 1]
            || y > 0 && before[i - this.width] || y < this.height - 1 && before[i + this.width];
        if (edge && !before[i]) {
          this.colors[i] = color;
          this.filled[i] = true;
        }
      }
    }
  }

  BufferedImage image() {
    BufferedImage image = new BufferedImage(this.width, this.height, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < this.colors.length; i++) {
      image.setRGB(i % this.width, i / this.width, this.filled[i] ? 0xFF000000 | this.colors[i] : 0);
    }
    return image;
  }

  /** Picture without its left and right edge. What was drawn there comes back in on the other side, so the picture can repeat. */
  BufferedImage folded(int edge) {
    BufferedImage wide = this.image();
    int inner = this.width - edge * 2;
    BufferedImage image = new BufferedImage(inner, this.height, BufferedImage.TYPE_INT_ARGB);
    image.setRGB(0, 0, inner, this.height, wide.getRGB(edge, 0, inner, this.height, null, 0, inner), 0, inner);
    for (int y = 0; y < this.height; y++) {
      for (int x = 0; x < edge; x++) {
        if (this.filled(x, y)) {
          image.setRGB(inner - edge + x, y, wide.getRGB(x, y));
        }
        if (this.filled(edge + inner + x, y)) {
          image.setRGB(x, y, wide.getRGB(edge + inner + x, y));
        }
      }
    }
    return image;
  }

  /** Canvas in the size of a sprite with the sprite on it. */
  static Canvas of(String art, Map<Character, Integer> key) {
    String[] rows = rows(art);
    Canvas canvas = new Canvas(widest(rows), rows.length);
    canvas.stamp(art, key, 0, 0);
    return canvas;
  }

  private static String[] rows(String art) {
    return art.strip().split("\n");
  }

  private static int widest(String[] rows) {
    int widest = 0;
    for (String row : rows) {
      widest = Math.max(widest, row.length());
    }
    return widest;
  }
}
