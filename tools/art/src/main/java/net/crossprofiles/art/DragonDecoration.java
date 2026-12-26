package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Dragon that perches on the head. Its wings spread behind it, its tail curls out below, and it snorts fire. */
final class DragonDecoration extends Decoration {

  private static final int[] SCALES = ramp("24103c 3c1c68 5c2c9c 8048cc a878f0 d0b0ff");
  private static final int[] BELLY = ramp("8c5418 cc8c2c f4c050 ffe494");
  private static final int[] SKIN = ramp("3c0c3c 6c1860 9c2c88 cc4cac f080cc ffb4e4");
  private static final int[] CLAW = ramp("a88c60 e8d4a4 fffbe8");
  private static final int[] FIRE = ramp("c0300c f46c1c ffb030 ffe870 ffffff");
  private static final int EDGE = rgb("12081e");
  private static final Map<Character, Integer> FACE = key("kdbBLHyYWeEr", "12081e 24103c 3c1c68 5c2c9c 8048cc a878f0 a87c44 e8c888 fffbe8 ffb020 ffee70 7c1428");

  private static final String HEAD = """
      .kk...............kk.
      kWYk.............kYWk
      kYYyk...........kyYYk
      .kYyyk.........kyyYk.
      .kyYyykk.kkk.kkyyYyk.
      ..kkyyykkBLBkkyyykk..
      ....kkkkBLHLBkkkk....
      .kk.kbBBBLHLBBBbk.kk.
      kBbkbBBBBLHLBBBBbkbBk
      kBBbkkkBBLHLBBkkkbBBk
      .kBbkEekkBLBkkeEkbBk.
      ..kkbkeEkBLBkEekbkk..
      ...kbBkkBBLBBkkBbk...
      ....kbBBBLHLBBBbk....
      ....kBLLLLHLLLLBk....
      ....kBLkkLLLkkLBk....
      ....kbBLLLLLLLBbk....
      .....kWkkkkkkkWk.....
      .....kWkrrrrrkWk.....
      ......k.kkkkk.k......
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double beat = sway(frame, 3.4, 0, 2);
    Canvas behind = new Canvas(SIZE, SIZE);
    for (int side : new int[] {-1, 1}) {
      wing(behind, side, beat);
    }
    tail(behind, frame);
    // The wings and the tail are behind the head of the player.
    for (int y = 15; y < 62; y++) {
      for (int x = 14; x < 62; x++) {
        behind.clear(x, y);
      }
    }
    c.over(behind);
    body(c);
    double nod = sway(frame, .8, 1);
    c.stamp(HEAD, FACE, 27, 1 + round(nod));
    if (frame == 5 || frame == 6) {
      for (int eye : new int[] {32, 40}) {
        c.rect(eye, 11 + round(nod), 3, 2, SCALES[2]);
        c.rect(eye, 12 + round(nod), 3, 1, EDGE);
      }
    }
    if (frame >= 9 && frame < 15) {
      snort(c, frame - 9);
    }
    return c;
  }

  /** Chest with golden plates, and claws that hold on to the hair. */
  private static void body(Canvas c) {
    Shape chest = Shape.ellipse(37, 17, 10, 7.4);
    outlined(c, EDGE, layer -> Shape.fill(layer, chest, SCALES, (x, y) -> 2.8 - (x - 37) * .1 - (y - 16) * .1));
    Shape.fill(c, Shape.ellipse(37, 20, 5.2, 5).without((x, y) -> y > 24), BELLY, (x, y) -> Math.floorMod(y, 3) == 0 ? .3 : 2.4 - Math.abs(x - 37) * .2);
    for (int side : new int[] {-1, 1}) {
      int x = 37 + side * 11;
      outlined(c, EDGE, layer -> Shape.fill(layer, Shape.ellipse(x, 18, 5, 4.4), SCALES, (px, py) -> 3 - (px - x) * .12 - (py - 18) * .2));
      for (int toe = -1; toe <= 1; toe++) {
        int left = x + toe * 3;
        outlined(c, EDGE, layer -> Shape.smooth(layer, (px, py) -> py >= 20 && py <= 25 && Math.abs(px - left) <= (26 - py) * .34, CLAW, (px, py) -> 2.4 - (py - 20) * .3));
      }
    }
  }

  /** Four fingers with skin between them. A horn stands where they meet. */
  private static void wing(Canvas c, int side, double beat) {
    double wx = 37 + side * 24;
    double wy = 4 + beat * .3;
    double[][] tips = {{37 + side * 36.5, 1 + beat * .8}, {37 + side * 38, 17 + beat * 1.2}, {37 + side * 35, 32 + beat}, {37 + side * 27, 44 + beat * .6}};
    outlined(c, EDGE, layer -> {
      Shape.fill(layer, Shape.polygon(wx, wy, 37 + side * 7, 13, 37 + side * 7, 34, tips[3][0], tips[3][1]), SKIN, (x, y) -> 1.7);
      for (int i = 0; i < tips.length - 1; i++) {
        double[] a = tips[i];
        double[] b = tips[i + 1];
        double cx = (a[0] + b[0]) / 2 + side * 2.4;
        double cy = (a[1] + b[1]) / 2 + 1.4;
        int part = i;
        Shape.fill(layer, Shape.polygon(wx, wy, a[0], a[1], b[0], b[1]).without(Shape.ellipse(cx, cy, 4.4, 5.4)), SKIN,
            (x, y) -> 3.4 - part * .5 - Math.hypot(x - wx, y - wy) * .03);
      }
      for (double[] tip : tips) {
        Shape.smooth(layer, Shape.line(wx, wy, tip[0], tip[1], 1.9), SCALES, (x, y) -> 3.4);
      }
      Shape.fill(layer, Shape.line(37 + side * 9, 14, wx, wy, 4.4), SCALES, (x, y) -> 3.2);
      Shape.smooth(layer, Shape.line(wx, wy, wx - side * 1.6, wy - 4, 1.6), CLAW, (x, y) -> 2);
    });
  }

  /** The end of the tail with its thorns and a tip like an arrow. */
  private static void tail(Canvas c, int frame) {
    double swing = sway(frame, 2.4, 1);
    outlined(c, EDGE, layer -> {
      for (int i = 0; i <= 60; i++) {
        double t = i / 60.0;
        double u = 1 - t;
        double x = u * u * u * 44 + 3 * u * u * t * 50 + 3 * u * t * t * (82 + swing * .5) + t * t * t * (67 + swing);
        double y = u * u * u * 54 + 3 * u * u * t * 76 + 3 * u * t * t * 74 + t * t * t * 51;
        double half = 3.6 - t * 2.1;
        if (i % 12 == 6) {
          Shape.smooth(layer, Shape.line(x, y, x + 3, y + 3.4 - t * 3, 1.8), CLAW, (px, py) -> 1.6);
        }
        Shape.fill(layer, Shape.ellipse(x, y, half, half), SCALES, (px, py) -> 3 - (px - x + py - y) * .3);
      }
      double tx = 67 + swing;
      Shape.fill(layer, Shape.polygon(tx, 42, tx + 5.4, 50.6, tx, 48.8, tx - 5.4, 50.6), SKIN, (x, y) -> 3.6 - (x - tx) * .3);
    });
  }

  /** Two small flames out of the nose. They get bigger, and then they fade away. */
  private static void snort(Canvas c, int age) {
    for (int side : new int[] {-1, 1}) {
      for (int i = 0; i < 3; i++) {
        double far = 7 + age * 2.2 - i * 3;
        if (far < 6) {
          continue;
        }
        double x = 37 + side * far;
        double y = 17.4 + far * .12 - age * .3;
        double r = Math.max(.6, 2.6 - i * .5 - Math.max(0, age - 3) * .6);
        double heat = 3.4 - i * .7 - age * .3;
        outlined(c, rgb("641404"), layer -> Shape.smooth(layer, Shape.ellipse(x, y, r * 1.2, r), FIRE, (px, py) -> heat - Math.hypot(px - x, py - y) * .5));
      }
    }
  }
}
