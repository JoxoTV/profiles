package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * The 24 doors of the calendar: doors out of wood, windows with shutters, parcels, round doors, and small cabins. Every row of
 * the sheet is a door, and every column shows it a little more open.
 */
final class ChristmasDoors {

  static final int WIDE = 40;
  static final int HIGH = 42;
  static final int BIG_WIDE = 72;
  static final int BIG_HIGH = 84;
  static final int PICTURES = 4;
  /** After them, there is a golden line around the closed door. */
  private static final int COLUMNS = PICTURES + 1;
  /** Width of the leaf on every picture. */
  private static final double[] OPEN = {1, .72, .38, .16};

  private static final int[] SNOW = ramp("a4bce0 dcecfc ffffff");
  private static final int[] SHINE = ramp("c87818 f0a828 ffd050 fff0a0 fffce0");
  private static final int DARK = rgb("1c1008");
  private static final int[][] WOODS = {ramp("34180c 6c3c1c 94582c b87c44 dcac70"), ramp("380c10 7c1c20 b02c2c d84c40 f88870"), ramp("0c2818 18502c 247440 3c9c58 80cc84"),
      ramp("0c1c40 1c3c7c 2c5cac 4c88d4 90c0f4"), ramp("2c1838 54306c 7c4c9c a474c4 d0a8e4"), ramp("402008 845010 b87820 e0a438 fcd478"), ramp("2c3440 5c6878 8c9cac b8c8d4 e4f0f8")};
  /** Bold digits that everybody can read. */
  private static final String[] DIGITS = {
      ".###.##.####.####.####.####.##.###.", "..##..###.####...##...##...##...##.", "####....##...##..##..##..##...#####", "####....##...##.###....##...######.",
      "##.####.####.#######...##...##...##", "#######...####....##...##...######.", ".###.##...##...####.##.####.##.###.", "#####...##...##..##...##..##...##..",
      ".###.##.####.##.###.##.####.##.###.", ".###.##.####.##.####...##...##.###."
  };

  /** What a door consists of: what stays in its place, and the leaf that opens. */
  private record Parts(Canvas frame, Canvas leaf, Canvas front, int left, int top, int wide, int high, boolean lid) {
  }

  private ChristmasDoors() {
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas sheet = new Canvas(WIDE * COLUMNS, HIGH * 23);
    for (int day = 1; day <= 23; day++) {
      Parts parts = door(day);
      for (int picture = 0; picture < PICTURES; picture++) {
        sheet.over(picture(parts, picture), picture * WIDE, (day - 1) * HIGH);
      }
      sheet.over(shine(picture(parts, 0)), PICTURES * WIDE, (day - 1) * HIGH);
    }
    all.put("christmas_doors", sheet.image());
    Canvas big = new Canvas(BIG_WIDE * COLUMNS, BIG_HIGH);
    Parts parts = portal();
    for (int picture = 0; picture < PICTURES; picture++) {
      big.over(picture(parts, picture), picture * BIG_WIDE, 0);
    }
    big.over(shine(picture(parts, 0)), PICTURES * BIG_WIDE, 0);
    all.put("christmas_portal", big.image());
  }

  private static Canvas shine(Canvas door) {
    Canvas line = door.blank();
    for (int y = 0; y < door.height; y++) {
      for (int x = 0; x < door.width; x++) {
        if (door.filled(x, y)) {
          continue;
        }
        double near = 9;
        for (int dy = -2; dy <= 2; dy++) {
          for (int dx = -2; dx <= 2; dx++) {
            boolean inside = x + dx >= 0 && y + dy >= 0 && x + dx < door.width && y + dy < door.height;
            near = inside && door.filled(x + dx, y + dy) ? Math.min(near, Math.hypot(dx, dy)) : near;
          }
        }
        if (near < 2.3) {
          line.px(x, y, near < 1.2 ? SHINE[4] : near < 1.8 ? SHINE[2] : SHINE[1]);
        }
      }
    }
    return line;
  }

  private static Canvas picture(Parts parts, int picture) {
    Canvas c = parts.frame.blank();
    c.over(parts.frame);
    if (picture == 0) {
      c.over(parts.leaf);
    } else if (parts.lid) {
      // The lid of a parcel flies up a little and leans to the side.
      int up = new int[] {0, 3, 8, 11}[picture];
      for (int y = 0; y < c.height; y++) {
        for (int x = 0; x < c.width; x++) {
          if (parts.leaf.filled(x, y)) {
            c.px(x + picture - 1, y - up + (x - parts.left) * picture / 9, parts.leaf.color(x, y));
          }
        }
      }
    } else {
      double wide = parts.wide * OPEN[picture];
      for (int y = parts.top; y < parts.top + parts.high; y++) {
        for (int i = 0; i < wide; i++) {
          int from = parts.left + (int) (i / OPEN[picture]);
          if (parts.leaf.filled(from, y)) {
            c.px(parts.left + i, y, Palette.mix(parts.leaf.color(from, y), DARK, picture * .12));
          }
        }
        int edge = parts.left + (int) Math.ceil(wide);
        if (parts.leaf.filled(parts.left + parts.wide / 2, y) && picture > 0) {
          c.px(edge, y, DARK);
        }
      }
    }
    c.over(parts.front);
    return c;
  }

  private static Parts door(int day) {
    int kind = new int[] {0, 1, 2, 3, 4, 2, 0, 1, 3, 0, 4, 2, 1, 0, 3, 2, 1, 4, 0, 3, 1, 2, 0}[day - 1];
    int color = new int[] {1, 2, 0, 3, 0, 1, 2, 3, 5, 4, 1, 3, 1, 0, 2, 2, 4, 3, 3, 1, 5, 4, 5}[day - 1];
    int[] wood = WOODS[color];
    int[] other = WOODS[(color + 3) % WOODS.length];
    return switch (kind) {
      case 0 -> wooden(day, wood);
      case 1 -> window(day, wood);
      case 2 -> parcel(day, wood, other);
      case 3 -> round(day, wood);
      default -> cabin(day, wood);
    };
  }

  /** Golden light that shines out of an open door. */
  private static void inside(Canvas c, Shape hole, double cx, double cy, double size) {
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (hole.contains(x + .5, y + .5)) {
          double far = Math.hypot(x - cx, (y - cy) * .8) / size;
          c.px(x, y, Scenery.tone(SHINE, 4.6 - far * 4.4 + threshold(x, y) - .5));
        }
      }
    }
  }

  private static void planks(Canvas c, Shape shape, int[] wood, int step) {
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (shape.contains(x + .5, y + .5)) {
          int place = Math.floorMod(x, step);
          double grain = Noise.line(x / step * 7 + y / 3.0) + Noise.line(x * 3.1 + y / 9.0) * .4;
          c.px(x, y, wood[place == 0 ? 1 : place == 1 ? 3 : grain > .95 ? 3 : 2]);
        }
      }
    }
  }

  private static void ring(Canvas c, Shape outer, Shape inner, int[] tones) {
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        if (outer.contains(x + .5, y + .5) && !inner.contains(x + .5, y + .5)) {
          boolean edge = !outer.contains(x - .5, y + .5) || !outer.contains(x + .5, y - .5);
          boolean low = !outer.contains(x + 1.5, y + .5) || !outer.contains(x + .5, y + 1.5);
          c.px(x, y, tones[edge ? 4 : low ? 1 : Math.floorMod(x + y, 5) == 0 ? 2 : 3]);
        }
      }
    }
  }

  /** Soft snow on everything that looks up. */
  private static void snowy(Canvas c, int from, int to, java.util.function.IntUnaryOperator top, int thick, double wild) {
    for (int x = from; x < to; x++) {
      int y = top.applyAsInt(x);
      int deep = thick + (int) Math.round((Noise.line(wild + x / 3.5) - .5) * 4);
      boolean edge = x == from || x == to - 1;
      for (int row = edge ? 1 : 0; row < Math.max(2, deep); row++) {
        c.px(x, y - 2 + row, SNOW[row == 0 ? 2 : row >= deep - 1 ? 0 : 1 + (row < 2 ? 1 : 0)]);
      }
    }
  }

  private static void heap(Canvas c, int from, int to, int ground, double wild) {
    for (int x = from; x < to; x++) {
      double side = (double) (x - from) / (to - from - 1) * 2 - 1;
      int up = (int) Math.round((1 - side * side) * 2.4 + Noise.line(wild + x / 3.0) * 2);
      for (int row = 0; row <= up; row++) {
        c.px(x, ground - row, SNOW[row == up ? 2 : row == 0 ? 0 : 1]);
      }
    }
  }

  /** Number on a small sign. */
  static void number(Canvas c, int day, double cx, double cy, int plate, int rim) {
    String text = String.valueOf(day);
    int wide = text.length() * 6 - 1;
    int left = (int) Math.round(cx - wide / 2.0);
    int top = (int) Math.round(cy - 3.5);
    if (plate >= 0) {
      c.notched(left - 3, top - 3, wide + 6, 13, 1, rim);
      c.notched(left - 2, top - 2, wide + 4, 11, 1, plate);
    }
    for (int i = 0; i < text.length(); i++) {
      String digit = DIGITS[text.charAt(i) - '0'];
      for (int at = 0; at < 35; at++) {
        if (digit.charAt(at) == '#') {
          c.px(left + i * 6 + at % 5, top + at / 5, rgb(at / 5 < 3 ? "fffdf0" : "ffe49c"));
        }
      }
    }
  }

  /** Whether a pixel of a digit is lit. */
  static boolean lit(int digit, int x, int y) {
    return x >= 0 && x < 5 && y >= 0 && y < 7 && DIGITS[digit].charAt(y * 5 + x) == '#';
  }

  /** Wreath out of fir with red berries and a bow. */
  private static void wreath(Canvas c, double cx, double cy, double r) {
    int[] green = ramp("0c2c1c 1c5430 308048 5cb468");
    for (int y = (int) (cy - r - 3); y <= cy + r + 3; y++) {
      for (int x = (int) (cx - r - 3); x <= cx + r + 3; x++) {
        double far = Math.hypot(x - cx, y - cy);
        double wild = Noise.line(Math.atan2(y - cy, x - cx) * 5 + 20) * 1.3;
        if (far > r - 1.6 - wild * .4 && far < r + 1.2 + wild) {
          c.px(x, y, green[far > r + 1 ? 0 : (x + y) % 3 == 0 ? 3 : y < cy ? 2 : 1]);
        }
      }
    }
    for (int i = 0; i < 6; i++) {
      double turn = i * Math.TAU / 6 + .5;
      c.px((int) Math.round(cx + Math.cos(turn) * r), (int) Math.round(cy + Math.sin(turn) * r), rgb(i % 2 == 0 ? "ff4848" : "ffd850"));
    }
    int bx = (int) Math.round(cx);
    int by = (int) Math.round(cy + r);
    for (int side : new int[] {-1, 1}) {
      c.rect(bx + (side < 0 ? -3 : 1), by - 1, 3, 3, rgb("d02834"));
      c.px(bx + side * 3, by - 1, rgb("ff7878"));
      c.rect(bx + side * 2, by + 2, 1, 2, rgb("a01828"));
    }
    c.rect(bx, by - 1, 1, 3, rgb("ff5860"));
  }

  private static Shape arch(double left, double top, double right, double bottom) {
    double half = (right - left) / 2;
    double middle = left + half;
    return (x, y) -> x >= left && x <= right && y <= bottom && (y >= top + half * .7 || Math.pow((x - middle) / half, 2) + Math.pow((y - top - half * .7) / (half * .7), 2) <= 1);
  }

  private static Parts wooden(int day, int[] wood) {
    Canvas frame = new Canvas(WIDE, HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    Shape outer = arch(6, 5, 34, 39);
    Shape hole = arch(9, 8, 31, 39);
    ring(frame, outer, hole, WOODS[day % 2 == 0 ? 0 : 6]);
    frame.outline(DARK);
    inside(frame, hole, 20, 27, 17);
    planks(leaf, hole, wood, 4);
    leaf.outline(DARK);
    for (int y : new int[] {17, 34}) {
      leaf.rect(9, y, 15, 2, rgb("2c3038"));
      leaf.rect(9, y, 14, 1, rgb("78808c"));
    }
    leaf.rect(27, 26, 2, 3, rgb("ffd850"));
    leaf.px(27, 26, rgb("fffce0"));
    if (day % 3 != 0) {
      wreath(leaf, 20, 21.5, 7.5);
      number(leaf, day, 20, 21.5, -1, 0);
    } else {
      number(leaf, day, 20, 23, wood[0], wood[4]);
    }
    snowy(front, 5, 35, x -> 6 + (int) Math.round(Math.pow(Math.abs(x - 19.5) / 14.5, 2.4) * 8), 5, day * 7);
    heap(front, 3, 37, 41, day * 3);
    return new Parts(frame, leaf, front, 9, 8, 22, 31, false);
  }

  private static Parts window(int day, int[] wood) {
    Canvas frame = new Canvas(WIDE, HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    Shape outer = roundBox(8, 7, 32, 35);
    Shape hole = roundBox(10, 9, 30, 33);
    ring(frame, outer, hole, WOODS[0]);
    // Shutters at both sides.
    for (int side : new int[] {-1, 1}) {
      int left = side < 0 ? 2 : 32;
      for (int y = 8; y < 34; y++) {
        for (int x = left; x < left + 6; x++) {
          boolean rim = y < 10 || y > 31 || x == left || x == left + 5;
          frame.px(x, y, wood[rim ? 3 : y % 3 == 0 ? 1 : 2]);
        }
      }
    }
    frame.rect(5, 35, 30, 3, WOODS[0][2]);
    frame.rect(5, 35, 30, 1, WOODS[0][4]);
    frame.outline(DARK);
    inside(frame, hole, 20, 23, 15);
    // Warm glass with ice in its corners.
    for (int y = 9; y < 33; y++) {
      for (int x = 10; x < 30; x++) {
        double far = Math.hypot(x - 20, y - 24) / 15;
        leaf.px(x, y, Palette.mix(rgb("ffe08c"), rgb("d07820"), Math.min(1, Math.floor(far * 5 + threshold(x, y)) / 6)));
        double corner = Math.min(x - 9, 30 - x) + Math.min(y - 8, 33 - y);
        if (corner < 6 && Noise.line(x * 1.3 + y * 2.1 + day) > .35) {
          leaf.px(x, y, rgb(corner < 4 ? "f4fcff" : "bce0f4"));
        }
      }
    }
    leaf.rect(19, 9, 2, 24, WOODS[0][3]);
    leaf.rect(10, 20, 20, 2, WOODS[0][3]);
    leaf.rect(20, 9, 1, 24, WOODS[0][1]);
    leaf.rect(10, 21, 20, 1, WOODS[0][1]);
    number(leaf, day, 20, 20.5, wood[0], wood[4]);
    snowy(front, 7, 33, x -> 7, 4, day * 5);
    snowy(front, 4, 36, x -> 35, 4, day * 9);
    heap(front, 6, 34, 41, day);
    front.rect(12, 38, 3, 2, WOODS[0][1]);
    front.rect(25, 38, 3, 2, WOODS[0][1]);
    return new Parts(frame, leaf, front, 10, 9, 20, 24, false);
  }

  private static Shape roundBox(double left, double top, double right, double bottom) {
    return (x, y) -> x >= left && x <= right && y >= top && y <= bottom;
  }

  private static Parts parcel(int day, int[] paper, int[] bow) {
    Canvas frame = new Canvas(WIDE, HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    for (int y = 17; y < 40; y++) {
      for (int x = 5; x < 35; x++) {
        boolean dots = Math.floorMod(x * 2 + y, 9) == 0 && Math.floorMod(y, 4) == 1;
        frame.px(x, y, dots ? paper[4] : paper[x < 8 ? 4 : x > 28 ? 1 : y > 36 ? 1 : 2]);
      }
    }
    inside(frame, roundBox(7, 14, 33, 19), 20, 17, 13);
    frame.rect(5, 17, 2, 23, paper[3]);
    frame.rect(17, 20, 6, 20, bow[2]);
    frame.rect(17, 20, 2, 20, bow[4]);
    frame.rect(22, 20, 1, 20, bow[1]);
    frame.outline(DARK);
    for (int y = 12; y < 20; y++) {
      for (int x = 3; x < 37; x++) {
        leaf.px(x, y, paper[y < 14 ? 4 : y > 17 ? 1 : 3]);
      }
    }
    leaf.rect(17, 12, 6, 8, bow[3]);
    leaf.rect(17, 12, 2, 8, bow[4]);
    for (int side : new int[] {-1, 1}) {
      Shape loop = Shape.ellipse(20 + side * 6, 8, 5.4, 3.8);
      Shape.fill(leaf, loop, new int[] {bow[1], bow[2], bow[3], bow[4]}, (x, y) -> 2.6 - (y - 6) * .5 - side * (x - 20 - side * 6) * .1);
      leaf.rect(20 + side * 6 - 2, 8, 4, 2, bow[0]);
    }
    leaf.rect(18, 7, 4, 5, bow[3]);
    leaf.rect(18, 7, 4, 1, bow[4]);
    leaf.outline(DARK);
    number(front, day, 20, 29.5, paper[0], bow[4]);
    heap(front, 2, 38, 41, day * 3);
    return new Parts(frame, leaf, front, 3, 3, 34, 17, true);
  }

  private static Parts round(int day, int[] wood) {
    Canvas frame = new Canvas(WIDE, HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    Shape outer = Shape.ellipse(20, 23, 16.5, 16.5);
    Shape hole = Shape.ellipse(20, 23, 12.5, 12.5);
    int[] stone = ramp("2c3040 565e74 848ca4 b0b8cc e0e8f4");
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        if (outer.contains(x, y) && !hole.contains(x, y)) {
          double turn = (Math.atan2(y - 23, x - 20) + Math.PI) / Math.TAU * 16;
          boolean gap = turn - Math.floor(turn) < .14;
          frame.px(x, y, stone[gap ? 0 : 2 + (Math.floorMod((int) turn, 3) == 0 ? 1 : 0) + (y < 12 ? 1 : y > 34 ? -1 : 0)]);
        }
      }
    }
    frame.outline(DARK);
    inside(frame, hole, 20, 25, 14);
    planks(leaf, hole, wood, 5);
    ring(leaf, hole, Shape.ellipse(20, 23, 10.8, 10.8), wood);
    leaf.outline(DARK);
    leaf.rect(28, 22, 2, 3, rgb("ffd850"));
    leaf.px(28, 22, rgb("fffce0"));
    number(leaf, day, 19, 23, wood[0], wood[4]);
    snowy(front, 6, 34, x -> 7 + (int) Math.round(Math.pow(Math.abs(x - 19.5) / 14, 2) * 9), 4, day * 7);
    heap(front, 2, 38, 41, day * 2);
    return new Parts(frame, leaf, front, 7, 10, 26, 27, false);
  }

  private static Parts cabin(int day, int[] wood) {
    Canvas frame = new Canvas(WIDE, HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    int[] logs = WOODS[0];
    for (int y = 17; y < 40; y++) {
      for (int x = 5; x < 35; x++) {
        frame.px(x, y, logs[Math.floorMod(y, 5) == 0 ? 0 : Math.floorMod(y, 5) == 1 ? 3 : 2]);
      }
    }
    for (int row = 0; row < 16; row++) {
      int half = 3 + row;
      for (int x = 20 - half; x < 20 + half; x++) {
        frame.px(x, 3 + row, wood[row % 4 == 3 ? 1 : Math.floorMod(x + row / 4 * 3, 6) == 0 ? 1 : x < 20 ? 3 : 2]);
      }
    }
    frame.outline(DARK);
    Shape hole = arch(11, 18, 29, 39);
    ring(frame, arch(9, 16, 31, 39), hole, wood);
    inside(frame, hole, 20, 31, 13);
    planks(leaf, hole, WOODS[(day + 1) % 3 == 0 ? 5 : 6], 4);
    leaf.outline(DARK);
    number(leaf, day, 20, 28, wood[0], wood[4]);
    leaf.rect(26, 34, 2, 2, rgb("ffd850"));
    for (int row = 0; row < 15; row++) {
      int half = 3 + row;
      double wild = Noise.line(day + row * .6);
      int thick = 3 + (int) (wild * 3);
      for (int side : new int[] {-1, 1}) {
        for (int i = 0; i < thick; i++) {
          front.px(side < 0 ? 20 - half + i : 19 + half - i, 3 + row, SNOW[i == 0 ? 2 : i == thick - 1 ? 0 : 1]);
        }
      }
    }
    front.rect(17, 1, 6, 3, SNOW[2]);
    front.rect(18, 4, 4, 1, SNOW[1]);
    for (int i = 0; i < 7; i++) {
      int x = 4 + i * 5;
      front.rect(x, 19 + (i == 0 || i == 6 ? -1 : 0), 2, 2, ChristmasScene.light(i + day));
      front.px(x, 19 + (i == 0 || i == 6 ? -1 : 0), rgb("ffffff"));
    }
    heap(front, 2, 38, 41, day * 2);
    return new Parts(frame, leaf, front, 11, 18, 18, 21, false);
  }

  /** The last door is a big gate with a star, garlands, candy canes, and two lanterns. */
  private static Parts portal() {
    Canvas frame = new Canvas(BIG_WIDE, BIG_HIGH);
    Canvas leaf = frame.blank();
    Canvas front = frame.blank();
    int[] gold = ramp("7c4c10 c08018 f0b42c ffdc6c fff8cc");
    int[] stone = ramp("2c3040 565e74 848ca4 b0b8cc e0e8f4");
    Shape outer = arch(8, 16, 64, 81);
    Shape hole = arch(15, 23, 57, 81);
    for (int y = 0; y < BIG_HIGH; y++) {
      for (int x = 0; x < BIG_WIDE; x++) {
        if (outer.contains(x + .5, y + .5) && !hole.contains(x + .5, y + .5)) {
          boolean gap = y > 42 ? Math.floorMod(y, 8) == 0 : Math.floorMod((int) Math.round(Math.atan2(y - 44, x - 36) * 9), 5) == 0;
          frame.px(x, y, stone[gap ? 1 : 2 + (x < 36 ? 1 : 0) + (Noise.line(x * .7 + y * 1.3) > .7 ? 1 : 0)]);
        }
      }
    }
    frame.outline(DARK);
    inside(frame, hole, 36, 56, 34);
    planks(leaf, hole, WOODS[1], 6);
    ring(leaf, hole, arch(17, 25, 55, 81), gold);
    leaf.outline(DARK);
    leaf.rect(35, 24, 2, 57, WOODS[1][0]);
    leaf.rect(37, 24, 1, 57, WOODS[1][4]);
    for (int y : new int[] {36, 70}) {
      for (int side : new int[] {0, 1}) {
        int x = side == 0 ? 18 : 42;
        leaf.rect(x, y, 13, 3, gold[1]);
        leaf.rect(x, y, 13, 1, gold[4]);
      }
    }
    leaf.rect(31, 58, 3, 5, gold[3]);
    leaf.rect(39, 58, 3, 5, gold[3]);
    wreath(leaf, 36, 50, 12);
    big(leaf, 36, 50);
    // Garland with lights around the arch.
    int[] green = ramp("0c2c1c 1c5430 308048 5cb468");
    for (int i = 0; i <= 140; i++) {
      double part = i / 140.0;
      double x;
      double y;
      if (part < .3) {
        x = 11;
        y = 80 - part / .3 * 40;
      } else if (part > .7) {
        x = 61;
        y = 40 + (part - .7) / .3 * 40;
      } else {
        double turn = Math.PI * (1 + (part - .3) / .4);
        x = 36 + Math.cos(turn) * 25;
        y = 40 + Math.sin(turn) * 20;
      }
      Skies.dot(front, x + (Noise.line(i * .7) - .5) * 1.6, y, 2.2 + Noise.line(i * .4) * .8, green[1 + i % 3]);
      if (i % 9 == 4) {
        Skies.dot(front, x, y, 1.6, ChristmasScene.light(i / 9));
        front.px((int) x, (int) y - 1, rgb("ffffff"));
      }
    }
    front.outline(rgb("06180e"));
    snowy(front, 9, 63, x -> 17 + (int) Math.round(Math.pow(Math.abs(x - 35.5) / 28, 2.4) * 18), 5, 77);
    Decoration.outlined(front, gold[0], layer -> Shape.fill(layer, Shape.star(36, 11, 10.4, 4.6), gold, (x, y) -> 3.6 - (x - 36 + y - 11) * .12));
    heap(front, 2, 70, 83, 5);
    return new Parts(frame, leaf, front, 15, 23, 42, 58, false);
  }

  /** The number 24 in double size. */
  private static void big(Canvas c, int cx, int cy) {
    Decoration.outlined(c, rgb("4c0810"), layer -> {
      for (int i = 0; i < 2; i++) {
        String digit = DIGITS[i == 0 ? 2 : 4];
        for (int at = 0; at < 35; at++) {
          if (digit.charAt(at) == '#') {
            layer.rect(cx - 11 + i * 12 + at % 5 * 2, cy - 7 + at / 5 * 2, 2, 2, rgb(at / 5 < 3 ? "fffdf0" : "ffdc78"));
          }
        }
      }
    });
  }
}
