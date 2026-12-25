package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.tone;

/** Houses, towers, and bridges of the landscapes. */
final class Buildings {

  private Buildings() {
  }

  static void window(Canvas c, int x, int y, int width, int height, String light) {
    int glow = rgb(light);
    c.rect(x - 1, y - 1, width + 2, height + 2, rgb("4a2f1c"));
    c.rect(x, y, width, height, glow);
    c.rect(x, y, width, 1, Palette.mix(glow, 0xffffff, .6));
    c.rect(x, y + height - 1, width, 1, Palette.mix(glow, rgb("d8701c"), .5));
    c.rect(x + width / 2, y, 1, height, rgb("7a5430"));
    c.rect(x, y + height / 2, width, 1, rgb("7a5430"));
    c.rect(x - 1, y + height + 1, width + 2, 1, rgb("8a6440"));
  }

  static void door(Canvas c, int x, int ground, int width, int height) {
    int[] wood = ramp("3c2414 6a4224 8c5c34 ac7848");
    c.notched(x - 1, ground - height - 1, width + 2, height + 1, 2, wood[0]);
    c.notched(x, ground - height, width, height, 2, wood[1]);
    c.rect(x, ground - 3, width, 3, wood[1]);
    for (int xx = x + 1; xx < x + width; xx += 2) {
      c.rect(xx, ground - height + 1, 1, height - 1, wood[2]);
    }
    c.px(x + width - 2, ground - height / 2, rgb("ffd050"));
  }

  /** Look of a house: tones of its roof and its walls, and thick snow on the roof if there are tones for it. */
  record Style(int[] roof, int[] walls, int[] snow, boolean logs) {
  }

  /** House with a steep roof of shingles, a chimney, a door, and warm windows. */
  static void house(Canvas c, int x, int ground, int width, int wall, Style style) {
    int top = ground - wall;
    int[] walls = style.walls;
    for (int y = top; y < ground + 3; y++) {
      for (int xx = 0; xx < width; xx++) {
        int row = Math.floorMod(ground - y, 4);
        double light = 1.5 + xx * 1.1 / width + (y < top + 4 ? -1.2 : 0);
        light += style.logs ? row == 0 ? -1.3 : row == 3 ? .7 : 0 : Math.floorMod(xx + (ground - y) / 4 * 5, 9) == 0 || row == 0 ? -.8 : 0;
        c.px(x + xx, y, tone(walls, light));
      }
    }
    int[] beam = ramp("4a2f1c 7a5430");
    for (int post : new int[] {0, width - 2}) {
      c.rect(x + post, top, 2, wall + 3, beam[0]);
      c.rect(x + post + 1, top, 1, wall + 3, beam[1]);
    }
    c.rect(x - 1, ground + 2, width + 2, 2, rgb("6c6864"));
    // chimney
    int high = wall * 11 / 10 + 2;
    int pipe = x + width * 3 / 4;
    for (int y = top - high - 5; y < top; y++) {
      c.rect(pipe, y, 6, 1, rgb(Math.floorMod(y, 3) == 0 ? "5c3c34" : "8c5c4c"));
      c.rect(pipe + 4, y, 2, 1, rgb(Math.floorMod(y, 3) == 0 ? "7c5044" : "b07c64"));
    }
    c.rect(pipe - 1, top - high - 6, 8, 2, style.snow == null ? rgb("6c4c40") : style.snow[2]);
    // roof with rows of round shingles
    for (int row = 0; row <= high; row++) {
      double part = (double) row / high;
      int inset = (int) Math.round((1 - part) * (1 - part * .12) * width * .3);
      int y = top - high + row + 2;
      for (int xx = -4 + inset; xx < width + 4 - inset; xx++) {
        int line = row / 4;
        int place = Math.floorMod(xx + line * 3, 6);
        double light = 1.4 + xx * 1.3 / width + (row % 4 == 3 ? -1.3 : place == 0 ? -.8 : place == 3 && row % 4 == 1 ? .8 : 0);
        c.px(x + xx, y, tone(style.roof, light));
      }
    }
    c.rect(x - 4, top + 3, width + 8, 1, style.roof[0]);
    if (style.snow != null) {
      for (int xx = -5; xx < width + 5; xx++) {
        double wave = Noise.line((x + xx) / 4.0) * 5;
        for (int row = -2; row <= high; row++) {
          double part = (double) Math.max(0, row) / high;
          int inset = (int) Math.round((1 - part) * (1 - part * .12) * width * .3) - 1;
          boolean inside = xx >= -4 + inset && xx < width + 4 - inset;
          if (inside && row < high - 1 - wave) {
            double light = 1.3 + xx * .9 / width - (row > high - 4 - wave ? 1 : 0) + (row < 1 ? .8 : 0) + (Noise.line((xx + row * 2) / 5.0) - .5) * .9;
            c.px(x + xx, top - high + row + 2, tone(style.snow, light));
          }
        }
        if (xx >= -4 && xx < width + 4) {
          // Snow and small icicles on the lower edge of the roof.
          c.rect(x + xx, top + 2, 1, 1 + (Math.floorMod(xx, 5) == 0 ? 3 : 0), Math.floorMod(xx, 5) == 0 ? rgb("b8dcf8") : style.snow[2]);
        }
      }
    }
    int middle = x + width / 2;
    door(c, middle - 4, ground + 2, 8, Math.min(14, wall - 3));
    window(c, x + 5, top + 6, 7, 7, "ffd870");
    window(c, x + width - 12, top + 6, 7, 7, "ffd870");
    if (wall > 14 && high > 16) {
      window(c, middle - 2, top - high / 2 - 1, 5, 5, "ffe090");
    }
  }

  static void church(Canvas c, int x, int ground, Style style) {
    house(c, x + 18, ground, 42, 20, style);
    int[] walls = style.walls;
    int top = ground - 48;
    for (int y = top; y < ground + 3; y++) {
      for (int xx = 0; xx < 20; xx++) {
        boolean gap = Math.floorMod(ground - y, 5) == 0 || Math.floorMod(xx + (ground - y) / 5 * 4, 8) == 0;
        c.px(x + xx, y, tone(walls, (gap ? .6 : 1.7) + xx * 1.4 / 20 - (y < top + 3 ? 1 : 0)));
      }
    }
    spire(c, x + 10, top, 13, 40, style.roof);
    if (style.snow != null) {
      for (int row = 6; row < 40; row += 8) {
        int half = 13 * row / 40;
        c.rect(x + 10, top - 40 + row, half, 2, style.snow[2]);
        c.rect(x + 10 + half / 3, top - 38 + row, half / 2, 1, style.snow[1]);
      }
    }
    c.rect(x + 10, top - 51, 1, 12, rgb("e8b840"));
    c.rect(x + 7, top - 48, 7, 1, rgb("e8b840"));
    c.notched(x + 5, top + 5, 11, 14, 4, rgb("3a2a24"));
    c.notched(x + 7, top + 9, 7, 6, 2, rgb("e8a828"));
    c.rect(x + 6, top + 14, 9, 2, rgb("ffd860"));
    window(c, x + 7, top + 26, 6, 8, "ffd870");
  }

  /** Round pointed roof with a bright side and rows of tiles. */
  static void spire(Canvas c, int x, int bottom, int half, int height, int[] roof) {
    for (int row = 0; row <= height; row++) {
      double part = (double) row / height;
      double wide = half * (part * .86 + part * part * part * .24);
      for (int dx = (int) -wide; dx <= wide; dx++) {
        int line = row % 5;
        double light = 1.5 + dx * 1.5 / (wide + 1) + (line == 4 ? -1.1 : Math.floorMod(dx + row / 5 * 2, 4) == 0 ? -.5 : 0);
        c.px(x + dx, bottom - height + row, tone(roof, light));
      }
    }
  }

  /** Round tower of stones with a balcony on small arches and a pointed roof with a flag. */
  static void tower(Canvas c, int x, int ground, int half, int height, int[] stone, int[] roof) {
    int top = ground - height;
    for (int y = top; y < ground + 4; y++) {
      int line = Math.floorDiv(ground - y, 5);
      int row = Math.floorMod(ground - y, 5);
      for (int dx = -half; dx <= half; dx++) {
        double side = (double) dx / (half + 1);
        // The stones get narrower at both sides, so the tower looks round.
        int place = (int) Math.floor(Math.asin(side) * half * 1.25 + 60 + line % 2 * 4);
        boolean gap = row == 0 || Math.floorMod(place, 8) == 0;
        double light = stone.length * .46 + Math.sin(side * 1.5 - .1) * 1.5 + (gap ? -1 : 0) + (Noise.line(place / 8 * 3.7 + line * 5.3 + x) - .5) * 1.3 - (Math.abs(side) > .9 && side < 0 ? .6 : 0);
        c.px(x + dx, y, tone(stone, light));
      }
    }
    for (int dx = -half - 3; dx <= half + 3; dx++) {
      double light = stone.length * .55 + dx * 1.7 / (half + 3);
      int tooth = Math.floorMod(dx + 60, 6) < 4 ? 4 : 0;
      for (int y = top - 5 - tooth; y < top + 4; y++) {
        c.px(x + dx, y, tone(stone, light + (y == top - 5 - tooth ? 1 : y == top ? -1.2 : 0)));
      }
      if (Math.floorMod(dx + 60, 5) < 2) {
        c.rect(x + dx, top + 4, 1, 3, tone(stone, light - 1));
      } else {
        c.rect(x + dx, top + 4, 1, 2, stone[0]);
      }
    }
    int cone = half * 5 / 2 + 6;
    spire(c, x, top - 6, half + 2, cone, roof);
    int tip = top - 6 - cone;
    c.rect(x, tip - 11, 1, 12, rgb("4a4c54"));
    for (int i = 0; i < 10; i++) {
      int wave = (int) Math.round(Math.sin(i * .7) * 1.4);
      c.rect(x + 1 + i, tip - 11 + wave, 1, 6 - i / 3, roof[i % 5 < 3 ? 2 : 1]);
    }
    for (int y = top + 13; y < ground - 14; y += 24) {
      slit(c, x + (y / 24 % 2 == 0 ? 1 : -2), y);
    }
  }

  private static void slit(Canvas c, int x, int y) {
    c.notched(x - 2, y - 1, 5, 11, 1, rgb("3c3e44"));
    c.notched(x - 1, y, 3, 9, 1, rgb("ffc850"));
    c.rect(x, y + 1, 2, 4, rgb("fff0a8"));
  }

  /** Castle with five towers and a gate. */
  static void castle(Canvas c, int x, int ground, int[] stone, int[] roof) {
    tower(c, x - 26, ground - 12, 9, 62, stone, roof);
    tower(c, x + 30, ground - 12, 8, 50, stone, roof);
    tower(c, x, ground - 14, 13, 82, stone, roof);
    for (int y = ground - 36; y < ground + 5; y++) {
      for (int xx = x - 58; xx <= x + 58; xx++) {
        int line = Math.floorDiv(ground - y, 5);
        boolean gap = Math.floorMod(ground - y, 5) == 0 || Math.floorMod(xx + line % 2 * 4, 8) == 0;
        boolean tooth = y >= ground - 32 || Math.floorMod(xx, 7) < 4;
        if (tooth) {
          double light = stone.length * .5 + (gap ? -1 : 0) + (xx - x) * .7 / 58 + (Noise.line((xx + line % 2 * 4) / 8 * 3.1 + line * 7.7) - .5) * 1.3 + (y < ground - 31 ? .7 : 0);
          c.px(xx, y, tone(stone, light));
        }
      }
    }
    tower(c, x - 58, ground, 10, 44, stone, roof);
    tower(c, x + 58, ground, 10, 38, stone, roof);
    c.notched(x - 11, ground - 25, 23, 31, 7, stone[stone.length - 1]);
    c.notched(x - 9, ground - 23, 19, 29, 6, rgb("2a2422"));
    for (int bar = x - 8; bar <= x + 8; bar += 4) {
      c.rect(bar, ground - 21 + Math.abs(bar - x) / 3, 1, 14, rgb("7c7874"));
    }
    for (int line = ground - 18; line < ground - 8; line += 4) {
      c.rect(x - 8, line, 17, 1, rgb("5c5854"));
    }
    for (int side : new int[] {-1, 1}) {
      int banner = x + side * 26 - 4;
      c.rect(banner, ground - 28, 9, 17, roof[1]);
      c.rect(banner + 6, ground - 28, 3, 17, roof[2]);
      c.rect(banner, ground - 28, 9, 1, rgb("ffd860"));
      c.rect(banner + 3, ground - 22, 3, 3, rgb("ffd860"));
      c.rect(banner + 3, ground - 11, 3, 3, roof[1]);
    }
  }

  static void windmill(Canvas c, int x, int ground, int height, int[] walls, int[] roof) {
    int top = ground - height;
    for (int y = top; y < ground + 4; y++) {
      double part = (double) (y - top) / height;
      double half = 9 + part * part * 3 + part * 5;
      for (int dx = (int) -half; dx <= half; dx++) {
        double side = dx / (half + 1);
        int line = Math.floorDiv(ground - y, 5);
        boolean gap = Math.floorMod(ground - y, 5) == 0 || Math.floorMod((int) (Math.asin(side) * 14) + 60 + line % 2 * 4, 8) == 0;
        c.px(x + dx, y, tone(walls, 1.9 + Math.sin(side * 1.5) * 1.5 + (gap ? -.7 : 0)));
      }
    }
    c.rect(x - 11, top - 1, 23, 3, roof[0]);
    for (int row = 0; row < 15; row++) {
      int half = (int) Math.round(11 * Math.sqrt(1 - Math.pow(1 - (row + .5) / 15, 2)));
      for (int dx = -half; dx <= half; dx++) {
        c.px(x + dx, top - 15 + row, tone(roof, 1.4 + dx * 1.4 / 12 + (row % 4 == 3 ? -1 : 0)));
      }
    }
    door(c, x - 4, ground + 3, 9, 15);
    window(c, x - 3, top + 22, 6, 7, "ffe08a");
    int hub = top - 3;
    for (int blade = 0; blade < 4; blade++) {
      double angle = blade * Math.PI / 2 + .5;
      double dx = Math.cos(angle);
      double dy = Math.sin(angle);
      for (double far = 9; far < 40; far += .5) {
        for (double wide = 0; wide < 9; wide += .5) {
          boolean frame = wide < 1 || wide > 8 || (int) far % 6 == 0;
          c.px((int) Math.round(x + dx * far - dy * wide), (int) Math.round(hub + dy * far + dx * wide), rgb(frame ? "8a5c34" : (int) (far + wide) % 6 < 3 ? "fff8e4" : "f0dcb4"));
        }
      }
      for (double far = 0; far < 41; far += .5) {
        c.rect((int) Math.round(x + dx * far), (int) Math.round(hub + dy * far), 2, 2, rgb("5c3a1c"));
      }
    }
    Shape.fill(c, Shape.ellipse(x + .5, hub + .5, 3.4, 3.4), ramp("4a2c14 8a5c34 d8a060"), (xx, yy) -> 1.4);
  }

  /** Basket of straw in which bees live. */
  static void hive(Canvas c, int x, int ground) {
    int[] straw = ramp("6c3c0c a06818 d09428 f0bc48 ffe084");
    int height = 20;
    for (int row = 0; row < height; row++) {
      double part = (double) row / height;
      double half = 13 * Math.sqrt(1 - Math.pow(1 - part, 2.2)) + 1;
      for (int dx = (int) -half; dx <= half; dx++) {
        int ring = row % 5;
        c.px(x + dx, ground - height + row, tone(straw, 2.2 + dx * 1.6 / 14 + (ring == 4 ? -1.7 : ring == 1 ? .8 : 0) + ((dx + row) % 4 == 0 ? -.4 : 0)));
      }
    }
    c.notched(x - 4, ground - 9, 8, 7, 2, rgb("3c2008"));
    c.rect(x - 16, ground, 32, 2, rgb("a06c34"));
    c.rect(x - 16, ground + 2, 32, 1, rgb("5c3814"));
    c.rect(x - 13, ground + 3, 3, 5, rgb("7a4c20"));
    c.rect(x + 10, ground + 3, 3, 5, rgb("7a4c20"));
  }

  static void fence(Canvas c, int from, int to, java.util.function.IntUnaryOperator ground, int[] wood) {
    for (int x = from; x < to; x++) {
      int y = ground.applyAsInt(x);
      c.rect(x, y - 9, 1, 2, wood[1]);
      c.px(x, y - 9, wood[2]);
      c.rect(x, y - 5, 1, 2, wood[1]);
      if (Math.floorMod(x, 12) < 3) {
        c.rect(x, y - 12, 1, 14, wood[Math.floorMod(x, 12)]);
      }
    }
  }

  /** Smoke that goes up in a soft curve. */
  static void smoke(Canvas c, int x, int y, int[] tones) {
    for (int i = 0; i < 34; i++) {
      double part = i / 34.0;
      double wide = 2 + part * 5;
      int px = (int) Math.round(x + Math.sin(part * 7) * (2 + part * 6) + part * 8);
      Shape puff = Shape.ellipse(px, y - i * 1.35, wide, wide * .8);
      for (int yy = y - 60; yy <= y + 4; yy++) {
        for (int xx = px - 9; xx <= px + 9; xx++) {
          if (puff.contains(xx, yy) && Scenery.threshold(xx, yy) > part * 1.05) {
            c.px(xx, yy, tones[xx > px ? 1 : 0]);
          }
        }
      }
    }
  }

  // --- Japan ---

  /** Red gate with a curved roof and a rope. */
  static void gate(Canvas c, int x, int ground, int width, int height) {
    int[] red = ramp("6c1424 a02838 d04450 f07868");
    int top = ground - height;
    for (int post : new int[] {8, width - 14}) {
      for (int dx = 0; dx < 6; dx++) {
        c.rect(x + post + dx, top + 6, 1, height - 4, red[dx == 0 ? 0 : dx < 3 ? 1 : dx < 5 ? 2 : 3]);
      }
      c.rect(x + post - 1, ground - 4, 8, 7, rgb("2c2028"));
      c.rect(x + post + 4, ground - 4, 3, 7, rgb("54404c"));
    }
    c.rect(x + 3, top + 15, width - 6, 5, red[1]);
    c.rect(x + 3, top + 15, width - 6, 1, red[3]);
    c.rect(x + 3, top + 19, width - 6, 1, red[0]);
    for (int dx = -5; dx <= width + 4; dx++) {
      double side = (dx - width / 2.0) / (width / 2.0 + 5);
      int bend = (int) Math.round(-Math.pow(Math.abs(side), 2.6) * 6);
      c.rect(x + dx, top + 4 + bend, 1, 4, red[2]);
      c.rect(x + dx, top + 7 + bend, 1, 1, red[0]);
      c.rect(x + dx, top + 1 + bend, 1, 3, rgb("2c2028"));
      c.px(x + dx, top + 1 + bend, rgb("6c5864"));
    }
    c.rect(x + width / 2 - 4, top + 8, 8, 8, rgb("2c2028"));
    c.rect(x + width / 2 - 3, top + 9, 6, 6, rgb("f0c050"));
    for (int dx = 14; dx < width - 13; dx++) {
      int sag = (int) Math.round(Math.sin((dx - 14) * Math.PI / (width - 28)) * 5);
      c.rect(x + dx, top + 21 + sag, 1, 3, rgb((dx & 3) < 2 ? "fff0d8" : "d8b88c"));
      if (dx % 9 == 5) {
        c.rect(x + dx, top + 24 + sag, 2, 4, rgb("ffffff"));
        c.rect(x + dx + 1, top + 28 + sag, 2, 3, rgb("e8e0f0"));
      }
    }
  }

  /** Tower with one curved roof above the other. */
  static void pagoda(Canvas c, int x, int ground, int floors) {
    int[] roof = ramp("2c1c3c 4c3464 705088 9c78b0");
    int y = ground;
    for (int floor = 0; floor < floors; floor++) {
      int half = 10 + (floors - floor) * 3;
      for (int dx = -half; dx <= half; dx++) {
        c.rect(x + dx, y - 12, 1, 14, rgb(dx > half / 3 ? "fff4ec" : dx < -half / 2 ? "dcc0c4" : "f4dcd8"));
      }
      for (int post = -half; post <= half; post += half) {
        c.rect(x + post - 1, y - 12, 3, 14, rgb("a02838"));
        c.rect(x + post + 1, y - 12, 1, 14, rgb("e06060"));
      }
      c.rect(x - half, y - 3, half * 2 + 1, 1, rgb("a02838"));
      window(c, x - half / 2 - 2, y - 9, 4, 5, "ffc860");
      window(c, x + half / 2 - 1, y - 9, 4, 5, "ffc860");
      int wide = half + 9;
      for (int dx = -wide; dx <= wide; dx++) {
        double side = Math.abs((double) dx / wide);
        int bend = (int) Math.round(-Math.pow(side, 3) * 5);
        int high = (int) Math.round(9 * Math.pow(1 - side, .7)) + 2;
        for (int row = 0; row < high; row++) {
          double light = 1.4 + (dx > 0 ? .8 : 0) + (Math.floorMod(dx, 4) == 0 ? -.9 : 0) + (row == high - 1 ? .9 : 0);
          c.px(x + dx, y - 12 + bend - row, tone(roof, light));
        }
        c.px(x + dx, y - 11 + bend, rgb("f0b84a"));
      }
      y -= 22;
    }
    c.rect(x, y - 16, 1, 18, rgb("f0b84a"));
    for (int ring = 0; ring < 4; ring++) {
      c.rect(x - 3 + ring / 2, y - 3 - ring * 3, 7 - ring / 2 * 2, 1, rgb("ffd878"));
    }
  }

  /** Red bridge that rises softly in the middle, with posts and golden caps. */
  static void bridge(Canvas c, int x, int y, int half, int high) {
    int[] red = ramp("6c1424 a02838 d04450 f07868");
    for (int dx = -half; dx <= half; dx++) {
      double side = (double) dx / half;
      int up = y - (int) Math.round(high * (1 + Math.cos(side * Math.PI)) / 2);
      if (Math.abs(dx) < half * 7 / 10) {
        int arch = (int) Math.round(Math.sqrt(1 - Math.pow(side / .7, 2)) * high * .75);
        for (int yy = up + 5; yy < y + 7 - arch; yy++) {
          c.px(x + dx, yy, red[0]);
        }
      } else {
        c.rect(x + dx, up + 5, 1, y + 7 - up - 5, red[0]);
      }
      c.rect(x + dx, up, 1, 1, rgb("f8c89c"));
      c.rect(x + dx, up + 1, 1, 2, red[2]);
      c.rect(x + dx, up + 3, 1, 2, red[1]);
      c.rect(x + dx, up - 12, 1, 1, red[3]);
      c.rect(x + dx, up - 11, 1, 2, red[2]);
      c.rect(x + dx, up - 6, 1, 1, red[2]);
      c.rect(x + dx, up - 5, 1, 1, red[0]);
      if (Math.floorMod(dx, 5) == 0) {
        c.rect(x + dx, up - 10, 1, 10, red[1]);
      }
    }
    for (int post = -half; post <= half; post += half / 3) {
      int up = y - (int) Math.round(high * (1 + Math.cos((double) post / half * Math.PI)) / 2);
      c.rect(x + post - 1, up - 14, 4, 17, red[1]);
      c.rect(x + post + 1, up - 14, 1, 17, red[2]);
      c.rect(x + post + 2, up - 14, 1, 17, red[3]);
      c.notched(x + post - 2, up - 18, 6, 4, 1, rgb("e8a838"));
      c.rect(x + post, up - 18, 2, 1, rgb("fff0a8"));
    }
  }

  // --- stars ---

  /** White dome with a telescope that looks at the stars. */
  static void observatory(Canvas c, int x, int ground) {
    int[] wall = ramp("3c4484 6470b4 98a4e0 ccd4fc ffffff");
    for (int y = ground - 20; y < ground + 4; y++) {
      for (int dx = -23; dx <= 23; dx++) {
        boolean gap = Math.floorMod(ground - y, 6) == 0 || Math.floorMod(dx + Math.floorDiv(ground - y, 6) % 2 * 5, 10) == 0;
        c.px(x + dx, y, tone(wall, 2.3 + Math.sin(dx / 23.0 * 1.4) * 1.7 + (gap ? -.7 : 0)));
      }
    }
    for (int dy = 0; dy <= 24; dy++) {
      int half = (int) Math.round(Math.sqrt(24.5 * 24.5 - dy * dy));
      for (int dx = -half; dx <= half; dx++) {
        double light = (dx * .5 + dy * .5 + Math.sqrt(Math.max(0, 600 - dx * dx - dy * dy)) * .5) / 24;
        c.px(x + dx, ground - 22 - dy, tone(wall, light * 4.6 + .6 + (Scenery.threshold(x + dx, dy) - .5) * .7 + (Math.floorMod(dx + 60, 12) == 0 ? -.6 : 0)));
      }
    }
    c.rect(x - 26, ground - 23, 53, 3, wall[3]);
    c.rect(x - 26, ground - 21, 53, 1, wall[1]);
    for (int dy = 4; dy < 24; dy++) {
      int left = (int) Math.round(x + 3 + dy * .1);
      c.rect(left, ground - 22 - dy, 8 - dy / 6, 1, rgb("141840"));
    }
    for (double far = 0; far < 28; far += .5) {
      for (double wide = -3; wide <= 3; wide += .5) {
        int px = (int) Math.round(x + 5 + far * .72 - wide * .7);
        int py = (int) Math.round(ground - 34 - far * .7 - wide * .72);
        int color = far > 25 ? rgb("ffe07a") : (int) far % 9 == 0 ? wall[0] : wall[wide < -1 ? 4 : wide < 1.5 ? 3 : 1];
        c.px(px, py, color);
      }
    }
    door(c, x - 4, ground + 3, 9, 15);
    window(c, x - 17, ground - 13, 6, 6, "ffd85c");
    window(c, x + 11, ground - 13, 6, 6, "ffd85c");
  }

  /** House on a branch with a ladder and a lamp. */
  static void treehouse(Canvas c, int x, int y, int ladder) {
    int[] wood = ramp("4a2c14 7a5028 a87840 d0a060");
    for (int dx = -8; dx < 48; dx++) {
      c.rect(x + dx, y + 2, 1, 3, wood[Math.floorMod(dx, 6) == 0 ? 0 : 2]);
      c.px(x + dx, y + 5, wood[0]);
    }
    for (int post = 0; post < 14; post++) {
      c.rect(x - post / 2 + 8, y + 5 + post, 2, 1, wood[1]);
    }
    house(c, x, y - 1, 38, 17, new Style(ramp("6c2418 a43c28 cc6040 f09468"), wood, null, true));
    for (int row = 0; row < ladder; row++) {
      int sway = (int) Math.round(Math.sin(row / 9.0) * 1.5);
      c.px(x - 5 + sway, y + 5 + row, rgb("d8b888"));
      c.px(x + 2 + sway, y + 5 + row, rgb("d8b888"));
      if (row % 5 == 3) {
        c.rect(x - 5 + sway, y + 5 + row, 8, 1, wood[3]);
        c.rect(x - 5 + sway, y + 6 + row, 8, 1, wood[1]);
      }
    }
    for (int dx = 38; dx < 47; dx += 4) {
      c.rect(x + dx, y - 6, 1, 8, wood[1]);
    }
    c.rect(x + 38, y - 6, 10, 1, wood[3]);
  }
}
