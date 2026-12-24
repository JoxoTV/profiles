package net.crossprofiles.art;

/** Surfaces of the frames: earth, wood, stone, and the plates and boxes of the interface. */
final class Materials {

  private Materials() {
  }

  /** Smooth noise between zero and one. It only picks between flat palette colors. */
  static double[][] noise(ArtRandom random, int w, int h, int cellX, int cellY) {
    double[][] grid = new double[h / cellY + 3][w / cellX + 3];
    for (double[] row : grid) {
      for (int x = 0; x < row.length; x++) {
        row[x] = random.next();
      }
    }
    double[][] noise = new double[h][w];
    for (int y = 0; y < h; y++) {
      double fy = (double) y / cellY - y / cellY;
      for (int x = 0; x < w; x++) {
        double fx = (double) x / cellX - x / cellX;
        double[] top = grid[y / cellY];
        double[] bottom = grid[y / cellY + 1];
        int left = x / cellX;
        noise[y][x] = (top[left] * (1 - fx) + top[left + 1] * fx) * (1 - fy)
            + (bottom[left] * (1 - fx) + bottom[left + 1] * fx) * fy;
      }
    }
    return noise;
  }

  static void dirt(Canvas c, ArtRandom random, int x, int y, int w, int h, int[] tones, int[] pebbles) {
    double[][] noise = noise(random, w, h, 13, 9);
    for (int yy = 0; yy < h; yy++) {
      for (int xx = 0; xx < w; xx++) {
        double n = noise[yy][xx];
        c.px(x + xx, y + yy, n < .36 ? tones[0] : n > .68 ? tones[2] : tones[1]);
      }
    }
    for (int i = 0; i < w * h / 900; i++) {
      int px = x + random.between(2, w - 6);
      int py = y + random.between(2, h - 5);
      c.rect(px + 1, py, 3, 1, pebbles[2]);
      c.rect(px, py + 1, 5, 1, pebbles[1]);
      c.rect(px + 1, py + 2, 4, 1, pebbles[0]);
    }
  }

  /** Tones: gap, dark grain, base, light grain. */
  static void planks(Canvas c, ArtRandom random, int x, int y, int w, int h, int[] tones, int plank) {
    for (int row = 0; row < h; row += plank) {
      int rowHeight = Math.min(plank, h - row);
      c.rect(x, y + row, w, rowHeight, tones[2]);
      c.rect(x, y + row, w, 1, tones[3]);
      if (rowHeight == plank) {
        c.rect(x, y + row + plank - 1, w, 1, tones[0]);
      }
      for (int i = 0; i < w / 16; i++) {
        int length = random.between(6, 26);
        int gx = random.below(Math.max(1, w - length));
        int gy = random.between(2, Math.max(3, rowHeight - 2));
        if (gy < rowHeight - 1) {
          c.rect(x + gx, y + row + gy, length, 1, random.chance(.7) ? tones[1] : tones[3]);
        }
      }
      int joint = random.between(20, Math.max(21, w - 20));
      if (rowHeight == plank && w > 60) {
        c.rect(x + joint, y + row, 1, plank, tones[0]);
        for (int side : new int[] {-3, 3}) {
          c.px(x + joint + side, y + row + 2, tones[0]);
          c.px(x + joint + side, y + row + plank - 4, tones[0]);
        }
      }
    }
  }

  /** Tones: mortar, shade, base, light. */
  static void bricks(Canvas c, ArtRandom random, int x, int y, int w, int h, int[] tones, int brickW, int brickH) {
    c.rect(x, y, w, h, tones[0]);
    for (int row = 0; row * brickH < h; row++) {
      int top = row * brickH;
      for (int xx = -(brickW / 2) * (row % 2); xx < w; xx += brickW) {
        int x0 = Math.max(0, xx);
        int x1 = Math.min(w, xx + brickW - 1);
        int y1 = Math.min(h, top + brickH - 1);
        if (x1 - x0 < 2 || y1 - top < 2) {
          continue;
        }
        c.rect(x + x0, y + top, x1 - x0, y1 - top, random.chance(.75) ? tones[2] : tones[1]);
        c.rect(x + x0, y + top, x1 - x0 - 1, 1, tones[3]);
        c.rect(x + x0, y + top, 1, y1 - top - 1, tones[3]);
        c.rect(x + x0 + 1, y + y1 - 1, x1 - x0 - 1, 1, tones[1]);
        for (int i = 0; i < 2; i++) {
          int sx = random.between(x0, x1);
          int sy = random.between(top, y1);
          c.rect(x + sx, y + sy, Math.min(2, x1 - sx), 1, tones[1]);
        }
        if (random.chance(.16) && x1 - x0 > 9) {
          int cx = x + x0 + random.between(3, x1 - x0 - 4);
          for (int cy = y + top; cy < y + y1; cy++) {
            c.px(cx, cy, tones[0]);
            cx += random.between(-1, 2);
          }
        }
      }
    }
  }

  /** Horizontal beam. Tones: outline, dark, base, light, bright. */
  static void beamAcross(Canvas c, ArtRandom random, int x, int y, int w, int h, int[] tones) {
    c.rect(x, y, w, h, tones[2]);
    c.rect(x, y, w, 1, tones[4]);
    c.rect(x, y + 1, w, 1, tones[3]);
    c.rect(x, y + h - 2, w, 1, tones[1]);
    c.rect(x, y + h - 1, w, 1, tones[0]);
    for (int i = 0; i < w / 9; i++) {
      int length = random.between(4, 18);
      int gx = x + random.below(Math.max(1, w - length));
      int gy = y + random.between(2, h - 2);
      c.rect(gx, gy, length, 1, random.chance(.6) ? tones[1] : tones[3]);
    }
  }

  static void beamDown(Canvas c, ArtRandom random, int x, int y, int w, int h, int[] tones) {
    c.rect(x, y, w, h, tones[2]);
    c.rect(x, y, 1, h, tones[4]);
    c.rect(x + 1, y, 1, h, tones[3]);
    c.rect(x + w - 2, y, 1, h, tones[1]);
    c.rect(x + w - 1, y, 1, h, tones[0]);
    for (int i = 0; i < h / 9; i++) {
      int length = random.between(4, 18);
      int gx = x + random.between(2, w - 2);
      int gy = y + random.below(Math.max(1, h - length));
      c.rect(gx, gy, 1, length, random.chance(.6) ? tones[1] : tones[3]);
    }
  }

  /** Recessed box. Tones: outline, shadow, fill, speck, rim. */
  static void well(Canvas c, ArtRandom random, Slot slot, int[] tones, boolean plain) {
    int x = slot.x();
    int y = slot.y();
    int w = slot.w();
    int h = slot.h();
    c.notched(x - 1, y - 1, w + 2, h + 2, 2, tones[4]);
    c.notched(x, y, w, h, 2, tones[0]);
    c.notched(x + 1, y + 1, w - 2, h - 2, 1, tones[2]);
    c.rect(x + 2, y + 1, w - 4, 2, tones[1]);
    c.rect(x + 1, y + 2, 1, h - 4, tones[1]);
    if (plain) {
      return;
    }
    double[][] noise = noise(random, w, h, 17, 6);
    for (int yy = 4; yy < h - 3; yy++) {
      for (int xx = 3; xx < w - 3; xx++) {
        if (noise[yy][xx] > .8) {
          c.px(x + xx, y + yy, tones[3]);
        }
      }
    }
  }

  /** Raised plate. Tones: outline, shade, dark, base, light. */
  static void plate(Canvas c, ArtRandom random, Slot slot, int[] tones, boolean rivets, boolean plain) {
    int x = slot.x();
    int y = slot.y();
    int w = slot.w();
    int h = slot.h();
    c.notched(x, y, w, h, 2, tones[0]);
    c.notched(x + 1, y + 1, w - 2, h - 2, 1, tones[3]);
    c.rect(x + 2, y + 1, w - 4, 1, tones[4]);
    c.rect(x + 1, y + 2, 1, h - 6, tones[4]);
    c.rect(x + w - 2, y + 2, 1, h - 5, tones[2]);
    c.rect(x + 1, y + h - 4, w - 2, 1, tones[2]);
    c.rect(x + 1, y + h - 3, w - 2, 1, tones[1]);
    c.rect(x + 2, y + h - 2, w - 4, 1, tones[1]);
    if (plain) {
      return;
    }
    for (int i = 0; i < w * h / 260; i++) {
      int length = random.between(3, 9);
      int gx = x + random.between(3, Math.max(4, w - length - 3));
      int gy = y + random.between(3, Math.max(4, h - 5));
      c.rect(gx, gy, length, 1, tones[2]);
    }
    if (rivets && h > 18) {
      for (int rx : new int[] {x + 3, x + w - 5}) {
        for (int ry : new int[] {y + 3, y + h - 7}) {
          c.rect(rx, ry, 2, 2, tones[1]);
          c.px(rx, ry, tones[4]);
        }
      }
    }
  }
}
