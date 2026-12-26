package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Small dragon that sits on the head. It beats its wings, blinks, and sneezes a little fire. */
final class DragonDecoration extends Decoration {

  private static final Map<Character, Integer> SKIN = key("kbBLyYWe", "1c0c38 4c2490 7c40cc b07cf4 f0b850 ffe09c ffffff 28e0a8");
  private static final int[] WING = ramp("5c1c70 9c34a0 dc60c8 ffa8e8");
  private static final int[] FIRE = ramp("dc440c fc8c20 ffd048 fffbd0");
  private static final int EDGE = rgb("1c0c38");

  private static final String DRAGON = """
      ...kk...kk........................
      ..kYyk.kYyk.......................
      ..kYyk.kYyk....k...k...k..........
      ..kkLkkkLkk...kYk.kYk.kYk.........
      .kBLLLLLLLBk.kkBBkkBBkkBBkk.......
      kBBLLLLLLLBBkBBLLLLLLLLLBBBkk.....
      kBeekBBBeekBkBLLLLLLLLLLBBBBbk....
      kBekkBBBekkBkBBBBBBBBBBBBBBBbbk...
      kBBBBBBBBBBBkBBBBBBBBBBBBBBBbbk...
      kBBkBBBBkBBBkBBBBBBBBBBBBBBBbbbk..
      kbBBBBBBBBBbkBBBBBBBBBBBBBBBbbbk..
      .kbkWkkWkkbbkyyyyBBBBBBBBBBbbbk...
      ..kkkkkkkkkkkYYYyyBBBkkkBBBbbk....
      ....kYYk.kYYkkkkkkkkkk.kkYYYk.....
      ....kWWk.kWWk..........kWWWk......
      ....kkkk.kkkk..........kkkkk......
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double beat = sway(frame, 4.5, 0, 2);
    outlined(c, EDGE, layer -> wing(layer, 43, 9, beat, .8));
    outlined(c, EDGE, layer -> tail(layer, frame));
    c.stamp(DRAGON, SKIN, 14, 2);
    outlined(c, EDGE, layer -> wing(layer, 37, 11, beat, 1));
    if (frame == 5 || frame == 6) {
      for (int eye : new int[] {16, 22}) {
        c.rect(eye, 8, 3, 1, SKIN.get('B'));
        c.rect(eye, 9, 3, 1, EDGE);
      }
    }
    for (int old = Math.max(0, frame - 11); old < Math.min(5, frame - 9); old++) {
      int x = 11 - old * 2;
      int y = 13 + old;
      double r = 2.4 - old * .3;
      double heat = 2.4 - old * .4;
      outlined(c, rgb("7c1c04"), layer -> Shape.smooth(layer, Shape.ellipse(x, y, r, r), FIRE, (px, py) -> heat - (px - x + py - y) * .3));
    }
    return c;
  }

  /** Wing with three fingers and skin between them. */
  private static void wing(Canvas c, int x, int y, double beat, double size) {
    double[][] tips = {{8, -12 - beat * .3}, {21, -8 - beat}, {28, 0 - beat * 1.2}, {24, 8 - beat * .7}};
    for (int i = 0; i < tips.length - 1; i++) {
      double ax = x + tips[i][0] * size;
      double ay = Math.max(1, y + tips[i][1] * size);
      double bx = x + tips[i + 1][0] * size;
      double by = Math.max(1, y + tips[i + 1][1] * size);
      int part = i;
      Shape.smooth(c, triangle(x, y, ax, ay, bx, by).without(Shape.ellipse((ax + bx) / 2 + 2, (ay + by) / 2 - 1, 4, 3.4)), WING, (px, py) -> 2.2 - part * .5 + (px - x) * .02);
      Shape.smooth(c, Shape.line(x, y, ax, ay, 1.5), WING, (px, py) -> 3);
    }
  }

  private static Shape triangle(double ax, double ay, double bx, double by, double cx, double cy) {
    return (x, y) -> {
      double first = (bx - ax) * (y - ay) - (by - ay) * (x - ax);
      double second = (cx - bx) * (y - by) - (cy - by) * (x - bx);
      double third = (ax - cx) * (y - cy) - (ay - cy) * (x - cx);
      return first >= 0 && second >= 0 && third >= 0 || first <= 0 && second <= 0 && third <= 0;
    };
  }

  /** Short tail that hangs over the side of the head and ends like an arrow. */
  private static void tail(Canvas c, int frame) {
    double swing = sway(frame, 2.5, 1);
    for (int i = 0; i <= 50; i++) {
      double t = i / 50.0;
      double x = (1 - t) * (1 - t) * 42 + 2 * (1 - t) * t * 64 + t * t * (63 + swing);
      double y = (1 - t) * (1 - t) * 13 + 2 * (1 - t) * t * 10 + t * t * 25;
      double half = 2.6 - t * 1.4;
      Shape.smooth(c, Shape.ellipse(x, y, half, half), new int[] {SKIN.get('b'), SKIN.get('B'), SKIN.get('L')}, (px, py) -> 1.4);
    }
    int tx = round(63 + swing);
    for (int row = 0; row < 6; row++) {
      int wide = row < 2 ? row + 2 : 5 - row;
      c.rect(tx - wide, 25 + row, wide * 2 + 1, 1, SKIN.get(row < 2 ? 'L' : 'B'));
    }
  }
}
