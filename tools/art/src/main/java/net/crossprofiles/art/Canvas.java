package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Pixel canvas: whole pixels in flat colors, without blur and without half-transparent edges. */
final class Canvas {

  /** Sparkles have five pixels or less. */
  private static final int CRUMB = 6;

  final int width;
  final int height;
  /** Room on all four sides for things that reach beyond the picture. There, the places are below zero or too high. */
  final int margin;
  private final int[] colors;
  private final boolean[] filled;
  private final boolean[] locked;

  Canvas(int width, int height) {
    this(width, height, 0);
  }

  Canvas(int width, int height, int margin) {
    this.width = width + margin * 2;
    this.height = height + margin * 2;
    this.margin = margin;
    this.colors = new int[this.width * this.height];
    this.filled = new boolean[this.colors.length];
    this.locked = new boolean[this.colors.length];
  }

  /** Empty canvas with the same size. */
  Canvas blank() {
    return new Canvas(this.width - this.margin * 2, this.height - this.margin * 2, this.margin);
  }

  Canvas copy() {
    Canvas copy = this.blank();
    copy.over(this);
    return copy;
  }

  void px(int x, int y, int color) {
    int column = x + this.margin;
    int row = y + this.margin;
    if (column < 0 || column >= this.width || row < 0 || row >= this.height || this.locked[row * this.width + column]) {
      return;
    }
    this.colors[row * this.width + column] = color;
    this.filled[row * this.width + column] = true;
  }

  void px(double x, double y, int color) {
    this.px((int) Math.floor(x), (int) Math.floor(y), color);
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
    return this.filled[(y + this.margin) * this.width + x + this.margin];
  }

  int color(int x, int y) {
    return this.colors[(y + this.margin) * this.width + x + this.margin];
  }

  void clear(int x, int y) {
    this.filled[(y + this.margin) * this.width + x + this.margin] = false;
  }

  /** Protects an area from everything that is drawn afterwards. */
  void lock(int x, int y, int w, int h) {
    for (int yy = Math.max(0, y + this.margin); yy < Math.min(this.height, y + this.margin + h); yy++) {
      for (int xx = Math.max(0, x + this.margin); xx < Math.min(this.width, x + this.margin + w); xx++) {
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

  /** The same picture in the middle of its canvas. Loose sparkles around it do not count. */
  Canvas centered() {
    Canvas main = new Canvas(this.width, this.height);
    main.over(this, 0, 0);
    main.removeCrumbs(CRUMB);
    int left = this.width;
    int right = -1;
    int top = this.height;
    int bottom = -1;
    for (int i = 0; i < main.filled.length; i++) {
      if (main.filled[i]) {
        left = Math.min(left, i % this.width);
        right = Math.max(right, i % this.width);
        top = Math.min(top, i / this.width);
        bottom = Math.max(bottom, i / this.width);
      }
    }
    Canvas moved = new Canvas(this.width, this.height);
    moved.over(this, (this.width - 1 - left - right) / 2, (this.height - 1 - top - bottom) / 2);
    return moved;
  }

  /** Clears everything that hangs loose and has fewer pixels than {@code smallest}. */
  void removeCrumbs(int smallest) {
    boolean[] seen = new boolean[this.filled.length];
    for (int start = 0; start < this.filled.length; start++) {
      if (!this.filled[start] || seen[start]) {
        continue;
      }
      List<Integer> piece = new ArrayList<>(List.of(start));
      seen[start] = true;
      for (int next = 0; next < piece.size(); next++) {
        int x = piece.get(next) % this.width;
        int y = piece.get(next) / this.width;
        for (int near = 0; near < 9; near++) {
          int column = x + near % 3 - 1;
          int row = y + near / 3 - 1;
          int place = row * this.width + column;
          if (column >= 0 && column < this.width && row >= 0 && row < this.height && this.filled[place] && !seen[place]) {
            seen[place] = true;
            piece.add(place);
          }
        }
      }
      if (piece.size() < smallest) {
        piece.forEach(place -> this.filled[place] = false);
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
