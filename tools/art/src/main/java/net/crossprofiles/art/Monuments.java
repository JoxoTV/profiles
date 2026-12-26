package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

/** Pyramids, ruins, machines, and strange plants of the landscapes that belong to the newer frames. */
final class Monuments {

  private Monuments() {
  }

  // --- desert ---

  /** House of clay with a flat roof, a door, lit windows, and a striped cloth over its door. */
  static void clayHouse(Canvas c, int x, int ground, int width, int height, int[] wall, String cloth) {
    for (int y = ground - height; y < ground + 3; y++) {
      for (int dx = 0; dx < width; dx++) {
        int row = y - ground + height;
        boolean gap = row < 3 && Math.floorMod(dx, 6) > 3;
        double light = wall.length * .42 + dx * 1.5 / width + (Noise.line(x + dx / 3.0 + row * .4) - .5) * 1.1 + (row == 3 ? 1 : row == 4 ? -.8 : 0);
        if (!gap) {
          c.px(x + dx, y, tone(wall, light));
        }
      }
    }
    for (int beam = 4; beam < width - 3; beam += 7) {
      c.rect(x + beam, ground - height + 6, 2, 2, rgb("5c3414"));
    }
    int door = x + width / 2 - 4;
    arch(c, door, ground, 8, Math.min(15, height - 12), "e89030", "ffc860");
    for (int window : new int[] {4, width - 9}) {
      if (height > 24) {
        arch(c, x + window, ground - height + 18, 5, 7, "f8a83c", "ffe08c");
      }
    }
    int[] stripes = {rgb(cloth), rgb("fff0d0")};
    for (int dx = -4; dx < 13; dx++) {
      for (int row = 0; row < 5; row++) {
        c.px(door + dx, ground - Math.min(15, height - 12) - 5 + row + Math.abs(dx - 4) / 5, row == 4 && dx % 2 == 0 ? mix(stripes[0], 0, .3) : stripes[Math.floorMod(dx / 2, 2)]);
      }
    }
  }

  /** Opening with a round top, and light behind it. */
  private static void arch(Canvas c, int x, int ground, int width, int height, String low, String high) {
    c.notched(x - 1, ground - height - 1, width + 2, height + 1, 2, rgb("4c2c14"));
    c.rect(x - 1, ground - 4, width + 2, 4, rgb("4c2c14"));
    c.notched(x, ground - height, width, height, 2, rgb(high));
    c.rect(x, ground - height / 2, width, height / 2, rgb(low));
  }

  /** Dome with a golden tip. */
  private static void dome(Canvas c, int x, int bottom, int half, int[] tones) {
    int high = half * 5 / 4;
    for (int row = 0; row < high; row++) {
      double part = (double) row / high;
      double wide = half * (part < .25 ? part * 1.5 + .05 : Math.sin(Math.min(1, .42 + (part - .25) * .85) * Math.PI / 2)) * (part > .85 ? 1 - (part - .85) * .9 : 1);
      for (int dx = (int) -wide; dx <= wide; dx++) {
        double rib = Math.abs(Math.sin(Math.asin(Math.max(-1, Math.min(1, dx / (wide + .5)))) * 3.5));
        c.px(x + dx, bottom - high + row, tone(tones, 1 + rib * 1.4 + dx * 1.6 / half));
      }
    }
    c.rect(x, bottom - high - 7, 1, 8, rgb("e8a828"));
    c.rect(x - 1, bottom - high - 4, 3, 3, rgb("ffd860"));
    c.px(x - 1, bottom - high - 4, rgb("fff4b0"));
  }

  /** Palace of a desert city: a hall with a big dome between slim towers with small ones. */
  static void palace(Canvas c, int x, int ground, int[] wall, int[] roof) {
    int[][] towers = {{-58, 74, 7}, {58, 74, 7}, {-34, 56, 6}, {34, 56, 6}};
    for (int[] tower : towers) {
      slimTower(c, x + tower[0], ground, tower[1], tower[2], wall, roof);
    }
    for (int[] part : new int[][] {{46, 30}, {24, 46}}) {
      for (int y = ground - part[1]; y < ground + 4; y++) {
        for (int dx = -part[0]; dx <= part[0]; dx++) {
          int row = y - ground + part[1];
          if (row > 2 || Math.floorMod(dx + 60, 6) < 4) {
            c.px(x + dx, y, tone(wall, wall.length * .45 + dx * 1.1 / part[0] + (Noise.line(x + dx / 4.0 + row * .5) - .5) + (row == 3 ? 1 : row == 5 ? -1 : 0)));
          }
        }
      }
    }
    dome(c, x, ground - 45, 21, roof);
    arch(c, x - 7, ground + 3, 15, 27, "e88c2c", "ffc458");
    c.rect(x, ground - 23, 1, 26, rgb("8c4c18"));
    for (int side : new int[] {-1, 1}) {
      arch(c, x + side * 17 - 3, ground - 22, 6, 11, "f0a038", "ffdc80");
      arch(c, x + side * 35 - 3, ground - 5, 7, 13, "f0a038", "ffdc80");
    }
  }

  private static void slimTower(Canvas c, int x, int ground, int height, int half, int[] wall, int[] roof) {
    for (int y = ground - height; y < ground + 4; y++) {
      int row = y - ground + height;
      int wide = half + (row > 8 && row < 12 ? 2 : 0);
      for (int dx = -wide; dx <= wide; dx++) {
        c.px(x + dx, y, tone(wall, wall.length * .45 + dx * 1.7 / wide + (row == 12 ? -1 : 0) + (row % 16 == 15 ? -.7 : 0)));
      }
    }
    arch(c, x - 2, ground - height + 8, 5, 7, "f0a038", "ffdc80");
    arch(c, x - 1, ground - height + 32, 3, 8, "f0a038", "ffdc80");
    dome(c, x, ground - height + 1, half + 1, roof);
  }

  /** Tent with stripes and a small flag. */
  static void tent(Canvas c, int x, int ground, int half, int height, String cloth) {
    int[] red = {mix(rgb(cloth), 0, .35), rgb(cloth), mix(rgb(cloth), 0xffffff, .25)};
    int[] white = ramp("c49c74 f0d8b0 fff4dc");
    for (int row = 0; row <= height; row++) {
      double part = (double) row / height;
      double wide = half * (part < .55 ? part * 1.35 : .74 + (part - .55) * .58);
      for (int dx = (int) -wide; dx <= wide; dx++) {
        int stripe = (int) Math.floor((dx / (wide + .5) + 1) * 4);
        c.px(x + dx, ground - height + row, (stripe % 2 == 0 ? red : white)[dx > wide * .35 ? 2 : dx > -wide * .4 ? 1 : 0]);
      }
    }
    for (int row = 0; row < height / 2; row++) {
      c.rect(x - row / 4, ground - height / 2 + row, row / 2 + 1, 1, rgb(row < height / 5 ? "ffc458" : "c86c20"));
    }
    c.rect(x, ground - height - 7, 1, 8, rgb("6c4020"));
    c.rect(x + 1, ground - height - 7, 6, 3, red[1]);
  }

  /** Table mountain whose walls have stripes of different stone. */
  static void mesa(Canvas c, int x, int top, int half, int bottom, int[] tones, int haze, double pale) {
    double wild = x * .7;
    for (int dx = -half - 40; dx <= half + 40; dx++) {
      double out = Math.max(0, Math.abs(dx) - half);
      int from = top + (int) Math.round(Math.pow(out / 40, .5) * (bottom - top) * .75 + (Noise.line(wild + dx / 9.0) - .5) * 6 + (out > 0 ? out * .6 : 0));
      for (int y = from; y < c.height; y++) {
        double stripe = Noise.line(wild + (y + (Noise.line(wild + dx / 21.0) - .5) * 8) / 5.0);
        double crack = Noise.line(wild + 60 + dx / 3.0) * .7 + Noise.line(wild + 90 + dx / 11.0) * .6;
        double light = tones.length * .3 + stripe * 1.9 + (crack - .6) * 2 + (dx > 0 ? .8 : -.3) + (y - from < 2 ? 1.2 : 0);
        double mist = pale + Math.max(0, Math.min(1, (y - 130) / 130.0)) * (1 - pale) * .8;
        c.px(x + dx, y, mix(tone(tones, light), haze, Math.floor(mist * 10 + threshold(x + dx, y)) / 10));
      }
    }
  }

  static void palm(Canvas c, int x, int ground, int size, int lean) {
    palm(c, x, ground, size, lean * size / 4, size);
  }

  /** Palm tree with a bent trunk and hanging leaves. {@code bend} is how far its top stands to the side of its foot. */
  static void palm(Canvas c, int x, int ground, int height, int bend, int size) {
    int[] bark = ramp("4c2c14 7c5028 ac7c44");
    int[] leaf = ramp("1c4418 34681c 5c9428 90c03c c8e468");
    int topX = x + bend;
    int topY = ground - height;
    for (int i = 0; i <= height; i++) {
      double part = (double) i / height;
      int px = (int) Math.round(x + bend * part * part);
      int wide = Math.max(2, (int) Math.round(size / 15.0 * (1.35 - part * .6)));
      for (int dx = 0; dx < wide; dx++) {
        c.px(px - wide / 2 + dx, ground - i, i % 4 == 0 ? bark[0] : bark[dx < wide / 2 ? 1 : 2]);
      }
    }
    for (double[] way : new double[][] {{-.62, -.12, .5}, {.64, -.14, .5}, {-.5, -.36, .24}, {.52, -.38, .22}, {-.2, -.46, .02}, {.24, -.46, .04}, {-.34, .1, .56}, {.36, .08, .56}}) {
      int steps = size;
      for (int i = 0; i <= steps; i++) {
        double t = (double) i / steps;
        double px = topX + way[0] * size * t;
        double py = topY + way[1] * size * Math.sin(t * 2.2) + way[2] * size * t * t;
        int hang = (int) Math.round(Math.sin(Math.min(1, t * 1.15 + .12) * Math.PI) * size / 9.0) + 1;
        for (int row = 0; row <= hang; row++) {
          if (row < 2 || (i + row) % 3 != 0) {
            c.px(px, py + row, tone(leaf, 3.8 - row * 3.4 / hang + (way[0] > 0 ? .5 : -.4)));
          }
        }
      }
    }
    for (int nut : new int[] {-2, 1}) {
      c.rect(topX + nut, topY + 1, 3, 3, bark[0]);
      c.px(topX + nut + 1, topY + 1, bark[2]);
    }
  }

  /** Column with a base and a capital. A broken one ends in a rough edge. */
  static void column(Canvas c, int x, int ground, int height, int half, int[] tones, boolean broken) {
    for (int y = ground - height; y < ground + 3; y++) {
      int row = y - ground + height;
      boolean foot = y > ground - 4;
      boolean head = !broken && row < 5;
      int wide = half + (foot || head ? 2 : 0);
      for (int dx = -wide; dx <= wide; dx++) {
        if (broken && row < Noise.line(x + dx * .6) * 7) {
          continue;
        }
        boolean groove = !foot && !head && Math.floorMod(dx + 60, 3) == 0;
        double light = tones.length * .5 + dx * 1.7 / wide - (groove ? 1 : 0) - (row % 13 == 12 && !foot ? 1 : 0) + (row == 0 || y == ground - 3 ? 1 : 0) + (Noise.line(x + dx * .4 + y * .3) - .5);
        c.px(x + dx, y, tone(tones, light));
      }
    }
  }

  // --- north ---

  /** Curtains of light in the night. They repeat after the width of the picture. */
  static void aurora(Canvas c, String text, int top, double shift) {
    int[] tones = ramp(text);
    for (int x = 0; x < c.width; x++) {
      double part = (double) x / c.width * Math.TAU;
      double base = top + Math.sin(part * 2 + shift) * 34 + Math.sin(part * 5 + shift * 2) * 12;
      double power = .5 + .5 * Math.sin(part * 3 + shift * 3);
      double ray = .55 + .45 * Math.abs(Math.sin(part * 31 + Math.sin(part * 7) * 3));
      int high = (int) (56 + power * 80);
      for (int row = 0; row < high; row++) {
        double along = 1 - (double) row / high;
        double strong = along * along * ray * (.35 + power * .65) * (row < 5 ? row / 5.0 : 1);
        if (strong > threshold(x, row) * .72 + .08) {
          int y = (int) base - row;
          c.px(x, y, tone(tones, tones.length - .2 - (double) row / high * tones.length));
        }
      }
    }
  }

  static void igloo(Canvas c, int x, int ground, int half) {
    int[] ice = ramp("4c6ca4 7494c8 a4c4e8 d0e8fa f8fdff");
    for (int part = 0; part < 2; part++) {
      int middle = part == 0 ? x : x + half * 9 / 10;
      int wide = part == 0 ? half : half * 2 / 5;
      for (int dy = 0; dy <= wide; dy++) {
        int reach = (int) Math.round(Math.sqrt(wide * wide - dy * dy));
        for (int dx = -reach; dx <= reach; dx++) {
          int line = dy / 5;
          boolean gap = dy % 5 == 0 || Math.floorMod(dx + line * 4, 9) == 0;
          c.px(middle + dx, ground - dy, tone(ice, 2.4 + dx * 1.2 / wide + dy * .9 / wide - (gap ? 1.1 : 0)));
        }
      }
    }
    int door = x + half * 9 / 10;
    int open = half / 4;
    for (int dy = 0; dy <= open; dy++) {
      int reach = (int) Math.round(Math.sqrt(open * open - dy * dy));
      c.rect(door - reach, ground - dy, reach * 2 + 1, 1, rgb(dy < open / 2 ? "ffc050" : "f09030"));
    }
  }

  /** High house of a city at night. Some of its windows are lit, and a red light blinks on its antenna. */
  static void highHouse(Canvas c, int x, int ground, int width, int height, int[] tones, String light, int roof) {
    for (int y = ground - height; y < ground + 3; y++) {
      for (int dx = 0; dx < width; dx++) {
        c.px(x + dx, y, tone(tones, tones.length * .3 + dx * 1.5 / width + (dx == 0 || y == ground - height ? 1 : 0) - (dx == width - 1 ? 1 : 0)));
      }
    }
    int glow = rgb(light);
    for (int row = 4; row < height - 4; row += 6) {
      for (int dx = 3; dx < width - 3; dx += 5) {
        double chance = Noise.line(x * .37 + dx * 1.9 + row * 2.3);
        if (chance > .42) {
          c.rect(x + dx, ground - height + row, 2, 3, chance > .72 ? mix(glow, 0xffffff, .45) : chance > .55 ? glow : mix(glow, tones[1], .45));
        } else {
          c.rect(x + dx, ground - height + row, 2, 3, tones[0]);
        }
      }
    }
    if (roof == 1) {
      for (int step = 1; step < 4; step++) {
        c.rect(x + step * width / 9, ground - height - step * 4, width - step * width * 2 / 9, 4, tones[1]);
        c.rect(x + step * width / 9, ground - height - step * 4, width - step * width * 2 / 9, 1, tones[3]);
      }
    }
    if (roof > 0) {
      int top = ground - height - (roof == 1 ? 13 : 0);
      c.rect(x + width / 2, top - 14, 1, 14, tones[3]);
      c.rect(x + width / 2 - 1, top - 16, 3, 3, rgb("ff4848"));
      c.px(x + width / 2, top - 15, rgb("ffd0c0"));
    }
  }

  /** Bridge with two towers whose ropes carry little lamps. */
  static void cityBridge(Canvas c, int x, int y, int width, int height, int[] tones) {
    int[] towers = {x + width / 5, x + width * 4 / 5};
    for (int dx = 0; dx < width; dx++) {
      double between = (double) (x + dx - towers[0]) / (towers[1] - towers[0]);
      double sag = between < 0 ? 1 + between * 3 : between > 1 ? 1 - (between - 1) * 3 : Math.pow(between * 2 - 1, 2);
      int rope = y - 5 - (int) Math.round(Math.max(0, sag) * (height - 8));
      c.rect(x + dx, rope, 1, 2, tones[3]);
      if (dx % 8 == 0) {
        c.rect(x + dx, rope, 1, y - rope, tones[2]);
      }
      if (dx % 16 == 0) {
        c.rect(x + dx - 1, rope - 1, 3, 3, rgb("ffd868"));
        c.px(x + dx, rope, rgb("fffbe0"));
      }
      c.rect(x + dx, y, 1, 5, tones[dx % 20 < 10 ? 2 : 1]);
      c.rect(x + dx, y, 1, 1, tones[4]);
      if (dx % 12 == 4) {
        c.rect(x + dx, y + 2, 2, 1, rgb("ffe08c"));
      }
    }
    for (int tower : towers) {
      for (int side : new int[] {-6, 3}) {
        c.rect(tower + side, y - height, 4, height + 26, tones[2]);
        c.rect(tower + side, y - height, 1, height + 26, tones[4]);
        c.rect(tower + side + 3, y - height, 1, height + 26, tones[1]);
      }
      for (int bar = 4; bar < height; bar += 14) {
        c.rect(tower - 3, y - height + bar, 7, 3, tones[3]);
      }
      c.rect(tower - 7, y - height - 2, 15, 3, tones[4]);
    }
  }

  /** Lamp on a post, with a soft shine around it. */
  static void lampPost(Canvas c, int x, int ground, int height, int[] iron, int[] light) {
    for (int dy = -13; dy <= 13; dy++) {
      for (int dx = -13; dx <= 13; dx++) {
        double far = Math.hypot(dx, dy);
        if (far > 6 && far < 13 && threshold(x + dx, dy) < (13 - far) / 18) {
          c.px(x + dx, ground - height + dy, light[1]);
        }
      }
    }
    c.rect(x - 1, ground - height, 3, height + 3, iron[1]);
    c.rect(x + 1, ground - height, 1, height + 3, iron[3]);
    FrameParts.block(c, x - 5, ground - height - 5, 11, 11, iron);
    c.rect(x - 3, ground - height - 3, 7, 7, light[1]);
    c.rect(x - 2, ground - height - 2, 5, 5, light[2]);
    c.rect(x - 1, ground - height - 1, 3, 3, light[3]);
  }

  // --- nether ---

  /** Bridge of a fortress on high pillars, with a parapet and glowing windows. */
  static void fortress(Canvas c, int x, int top, int width, int[] brick) {
    int height = 30;
    for (int pillar = x + 8; pillar < x + width - 12; pillar += 46) {
      for (int y = top + height; y < c.height; y++) {
        int row = y - top - height;
        int half = 7 + Math.max(0, 14 - row) * 2 / 3;
        for (int dx = -half; dx <= half; dx++) {
          c.px(pillar + 8 + dx, y, tone(brick, brickLight(pillar + dx, y, brick) + dx * .9 / half));
        }
      }
    }
    for (int y = top - 5; y < top + height; y++) {
      for (int dx = 0; dx < width; dx++) {
        if (y >= top || dx % 12 < 7) {
          c.px(x + dx, y, tone(brick, brickLight(x + dx, y, brick) + (y == top || y == top - 5 ? 1.2 : y > top + height - 4 ? -1 : 0)));
        }
      }
    }
    for (int window = x + 16; window < x + width - 12; window += 23) {
      c.notched(window - 1, top + 8, 9, 15, 3, brick[0]);
      c.notched(window, top + 9, 7, 13, 2, rgb("e8641c"));
      c.notched(window + 1, top + 12, 5, 9, 1, rgb("ffb83c"));
      c.rect(window + 3, top + 9, 1, 13, brick[0]);
    }
  }

  private static double brickLight(int x, int y, int[] tones) {
    int line = Math.floorDiv(y, 4);
    boolean gap = Math.floorMod(y, 4) == 3 || Math.floorMod(x + line % 2 * 4, 8) == 0;
    return tones.length * .45 + (Noise.line((x + line % 2 * 4) / 8 * 3.3 + line * 7.1) - .5) * 1.4 - (gap ? 1 : 0);
  }

  /** Huge fungus like a tree, with lamps that glow between its warts, and vines that hang down from it. */
  static void fungus(Canvas c, ArtRandom random, int x, int ground, int size, int[] cap, int[] stem) {
    Scenery.tree(c, random, x, ground, size, stem, cap);
    int reach = size / 2;
    for (int vine = -3; vine <= 3; vine++) {
      Plants.vine(c, random, x + vine * reach / 4, ground - size * 4 / 5 + Math.abs(vine) * size / 30, size / 6 + random.below(Math.max(1, size / 5)), cap[1], cap, 2);
    }
    int lamp = size > 90 ? 6 : size > 60 ? 4 : 3;
    for (int[] at : new int[][] {{-34, 92}, {-12, 108}, {14, 96}, {36, 88}, {-24, 76}, {4, 82}, {26, 110}}) {
      int lx = x + at[0] * size / 100;
      int ly = ground - at[1] * size / 100;
      c.notched(lx - 1, ly - 1, lamp + 2, lamp + 2, 1, rgb("c04c14"));
      c.notched(lx, ly, lamp, lamp, 1, rgb("ffc850"));
      c.rect(lx + 1, ly + 1, Math.max(1, lamp - 2), Math.max(1, lamp - 2), rgb("fffbe0"));
    }
  }

  // --- the end ---

  /** Pillar of obsidian with a crystal in a cage of fire. */
  static void pillar(Canvas c, int x, int ground, int half, int height) {
    int[] stone = ramp("06040c 120c20 20163a 34265a 523c84");
    for (int y = ground - height; y < ground + 6; y++) {
      for (int dx = -half; dx <= half; dx++) {
        double light = 1.4 + dx * 1.5 / half + (Noise.line(x + dx / 4 * 2.1 + y / 5 * 3.7) - .5) * 2.6 + (y - ground + height < 2 ? 1.4 : 0);
        c.px(x + dx, y, tone(stone, light));
      }
    }
    int cy = ground - height - 9;
    for (int dy = -12; dy <= 12; dy++) {
      for (int dx = -12; dx <= 12; dx++) {
        double far = Math.hypot(dx, dy);
        if (far < 12 && threshold(x + dx, cy + dy) < (12 - far) / 16) {
          c.px(x + dx, cy + dy, rgb("b04cd0"));
        }
      }
    }
    c.rect(x - 4, ground - height - 3, 9, 3, stone[1]);
    c.rect(x - 4, ground - height - 3, 9, 1, stone[4]);
    int[] crystal = ramp("8c2ca8 d868e8 ffb8fc ffffff");
    for (int dy = -6; dy <= 6; dy++) {
      int reach = 6 - Math.abs(dy);
      for (int dx = -reach; dx <= reach; dx++) {
        c.px(x + dx, cy + dy, crystal[Math.abs(dx) + Math.abs(dy) == 6 ? 0 : dx - dy > 2 ? 2 : Math.abs(dx) + Math.abs(dy) < 2 ? 3 : 1]);
      }
    }
  }

  /** Plant of the end that branches again and again and blooms at its tips. */
  static void chorus(Canvas c, int x, int ground, int size, int side) {
    int[] stalk = ramp("2a1230 5c3a68 855a90 b088b6");
    int step = Math.max(6, size / 5);
    int half = Math.max(1, size / 30);
    grow(c, x, ground + 2, 0, 5, step, half, side, stalk);
  }

  private static void grow(Canvas c, int x, int y, int depth, int limit, int step, int half, int side, int[] tones) {
    c.rect(x - half, y - step, half * 2 + 1, step + 1, tones[2]);
    c.rect(x - half, y - step, 1, step + 1, tones[1]);
    c.rect(x + half, y - step, 1, step + 1, tones[3]);
    c.rect(x - half - 1, y - 1, half * 2 + 3, 2, tones[1]);
    c.rect(x - half - 1, y - 1, half * 2 + 3, 1, tones[2]);
    int top = y - step;
    if (depth >= limit - 1) {
      int r = half + 2;
      c.notched(x - r - 1, top - r * 2 - 1, r * 2 + 3, r * 2 + 3, 2, rgb("4c2c58"));
      c.notched(x - r, top - r * 2, r * 2 + 1, r * 2 + 1, 1, rgb("fcf4fc"));
      c.rect(x - r + 1, top - r - 1, r * 2 - 1, r, rgb("dcc4e4"));
      c.rect(x - half + 1, top - r - half, half * 2 - 1, half * 2 - 1, rgb("a058c0"));
      return;
    }
    if (depth % 2 == 0 && depth > 0 || depth == 1) {
      for (int way : depth == 1 ? new int[] {side} : new int[] {-1, 1}) {
        int far = step * (depth == 1 ? 9 : 7) / 10 * way;
        c.rect(Math.min(x, x + far), top - half, Math.abs(far) + 1, half * 2 + 1, tones[2]);
        c.rect(Math.min(x, x + far), top - half, Math.abs(far) + 1, 1, tones[3]);
        c.rect(Math.min(x, x + far), top + half, Math.abs(far) + 1, 1, tones[1]);
        grow(c, x + far, top, depth + 1, limit, step * 9 / 10, half, -way, tones);
      }
      if (depth == 2) {
        return;
      }
    }
    grow(c, x, top, depth + 1, limit, step, half, -side, tones);
  }

  /** Tower of a city at the end of the world: floors that get wider at the top, with windows and rods of light. */
  static void endTower(Canvas c, int x, int ground, int half, int floors, int[] brick, int[] purpur) {
    int y = ground;
    for (int floor = 0; floor < floors; floor++) {
      int wide = floor % 2 == 0 ? half : half + 5;
      int high = floor % 2 == 0 ? 20 : 14;
      int[] tones = floor % 2 == 0 ? brick : purpur;
      for (int row = 0; row < high; row++) {
        for (int dx = -wide; dx <= wide; dx++) {
          c.px(x + dx, y - row, tone(tones, brickLight(x + dx, y - row, tones) + dx * .8 / wide + (row == high - 1 ? 1.2 : row == 0 ? -1 : 0)));
        }
      }
      if (floor % 2 == 1) {
        for (int dx = -wide + 3; dx < wide - 3; dx += 8) {
          c.notched(x + dx, y - high + 4, 5, 7, 1, rgb("3c1c48"));
          c.rect(x + dx + 1, y - high + 5, 3, 5, rgb("ffb0f8"));
          c.rect(x + dx + 1, y - high + 5, 3, 1, rgb("ffffff"));
        }
      }
      y -= high;
    }
    for (int rod : new int[] {-half, 0, half}) {
      c.rect(x + rod - 1, y - 12, 3, 13, rgb("d8c0ec"));
      c.rect(x + rod, y - 12, 1, 13, rgb("ffffff"));
      c.rect(x + rod - 1, y - 1, 3, 2, rgb("6c5080"));
    }
  }

  // --- sea ---

  /** Wreck that leans to the side. Its hull has a hole, and one mast is still there. */
  static void wreck(Canvas c, int x, int ground, int half) {
    int[] wood = ramp("1c1c24 34302e 54483c 786650 a08c6c");
    for (int dx = -half; dx <= half; dx++) {
      double side = (double) dx / half;
      int deck = ground - (int) Math.round(half * (.34 + .3 * side * side + .16 * side));
      int keel = ground + 5 - (int) Math.round(Math.pow(Math.abs(side), 3) * half * .22);
      for (int y = deck; y < keel; y++) {
        double hole = Math.hypot((dx - half * .22) / (half * .2), (y - ground + half * .2) / (half * .13)) + (Noise.line(dx * .7 + y * .5) - .5) * .5;
        int row = y - deck;
        boolean rib = Math.floorMod(dx, 9) < 2;
        double light = hole < 1 ? rib ? 1 : -1 : 2 + side * .8 - (row % 5 == 4 ? 1.2 : 0) + (row < 3 ? 1.2 : 0) + (Noise.line(dx / 7.0 + row / 5 * 5.3) - .5) * 1.6;
        c.px(x + dx, y, tone(wood, light));
      }
    }
    Plants.branch(c, x - half / 5, ground - half / 3, x - half / 6, ground - half * 4 / 5, x - half / 12, ground - half * 5 / 4, half / 11.0, half / 20.0, new int[] {wood[1], wood[2], wood[3]});
    c.rect(x - half * 2 / 5, ground - half, half * 3 / 5, 2, wood[3]);
    c.rect(x - half * 2 / 5, ground - half + 2, half * 3 / 5, 1, wood[0]);
    int[] sail = ramp("5c7c84 8cacac bcd4cc");
    for (int dx = 0; dx < half * 2 / 5; dx++) {
      int end = half / 4 + (int) (Noise.line(dx / 2.0) * half / 5);
      for (int row = 0; row < end; row++) {
        c.px(x - half * 3 / 8 + dx, ground - half + 3 + row, tone(sail, 1.2 + Noise.line(dx / 4.0) * 1.6 - (row > end - 3 ? 1 : 0)));
      }
    }
  }
}
