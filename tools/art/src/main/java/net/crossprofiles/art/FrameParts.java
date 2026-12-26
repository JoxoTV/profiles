package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.rgb;

/** Parts that several frames share: blocks, things that run or hang over an edge, and heaps on the ground. */
final class FrameParts {

  private FrameParts() {
  }

  /** Raised block. Tones: outline, shade, base, light, bright. */
  static void block(Canvas c, int x, int y, int w, int h, int[] tones) {
    c.rect(x, y, w, h, tones[0]);
    c.rect(x + 1, y + 1, w - 2, h - 2, tones[2]);
    c.rect(x + 1, y + 1, w - 3, 1, tones[4]);
    c.rect(x + 1, y + 1, 1, h - 3, tones[4]);
    c.rect(x + 2, y + h - 2, w - 3, 1, tones[1]);
    c.rect(x + w - 2, y + 2, 1, h - 3, tones[1]);
  }

  /** Something thick that runs over an edge, with one drop for every length. Tones: outline, shade, base, light, bright. */
  static void drips(Canvas c, int[] tones, int left, int y, int... lengths) {
    int width = 5;
    int total = lengths.length * width;
    c.rect(left, y - 2, total, 5, tones[2]);
    c.rect(left + 1, y - 3, total - 2, 1, tones[3]);
    for (int i = 0; i < lengths.length; i++) {
      int x = left + i * width;
      int length = lengths[i];
      c.rect(x, y + 2, width, Math.max(1, length - 1), tones[2]);
      c.rect(x + 1, y + 1 + length, width - 2, 1, tones[2]);
      c.rect(x + width - 1, y + 2, 1, Math.max(1, length - 1), tones[1]);
      c.rect(x + 1, y + 2 + length, width - 2, 1, tones[0]);
      c.px(x, y + 1 + length, tones[0]);
      c.px(x + width - 1, y + 1 + length, tones[0]);
      if (length > 4) {
        c.rect(x + 1, y, 1, length - 1, tones[4]);
        c.rect(x + 2, y + length - 1, 1, 1, tones[3]);
      }
    }
    c.rect(left + 2, y - 2, Math.max(2, total / 3), 1, tones[4]);
  }

  /** Soft layer on an edge, for example snow or sand. It gets thinner towards both ends. Tones: shade, base, light. */
  static void layer(Canvas c, int from, int to, int y, int thick, double wild, int[] tones) {
    for (int x = from; x < to; x++) {
      double end = Math.min(1, Math.min(x - from + 1, to - x) / 7.0);
      int high = (int) Math.round((thick * .55 + Noise.line(wild + x / 9.0) * thick * .75) * Math.sqrt(end));
      int low = (int) Math.round(Noise.line(wild + 50 + x / 4.0) * 3 * end);
      for (int row = -high; row <= low; row++) {
        c.px(x, y + row, row == -high ? tones[2] : row >= low - 1 && low > 0 ? tones[0] : tones[1]);
      }
    }
  }

  /** Heap on the ground: a round hill that is highest in the middle. */
  static void heap(Canvas c, int middle, int ground, int half, int height, double wild, int[] tones) {
    for (int dx = -half; dx <= half; dx++) {
      double side = (double) dx / half;
      int top = ground - (int) Math.round(height * Math.sqrt(Math.max(0, 1 - side * side)) * (.8 + .35 * Noise.line(wild + dx / 6.0)));
      for (int y = top; y <= ground; y++) {
        double light = tones.length - .4 - (y - top) * 2.2 / height + side * -.9 + (Noise.line(wild + dx * .5 + y * 1.3) - .5) * 1.4;
        c.px(middle + dx, y, y == top ? tones[tones.length - 1] : Scenery.tone(tones, light));
      }
    }
  }

  /** Icicles of different lengths. Tones: shade, base, light. */
  static void icicles(Canvas c, int left, int y, int[] tones, int... lengths) {
    int x = left;
    for (int length : lengths) {
      int width = length > 7 ? 4 : 3;
      for (int row = 0; row < length; row++) {
        int wide = Math.max(1, Math.round(width * (1 - (float) row / length)));
        c.rect(x + (width - wide) / 2, y + row, wide, 1, tones[1]);
        c.px(x + (width - wide) / 2, y + row, tones[2]);
        if (wide > 2) {
          c.px(x + (width - wide) / 2 + wide - 1, y + row, tones[0]);
        }
      }
      x += width + (length % 3 == 0 ? 2 : 1);
    }
  }

  static void dots(Canvas c, String color, int[][] places) {
    for (int[] at : places) {
      c.px(at[0], at[1], rgb(color));
    }
  }
}
