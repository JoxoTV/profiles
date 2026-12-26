package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Ender dragon that holds on to the head. Its black wings spread behind it, its eyes glow, and it breathes purple dust. */
final class DragonDecoration extends Decoration {

  private static final int[] SCALES = ramp("0a0a0e 141419 202027 2e2e37 41414c 5c5c6a");
  private static final int[] SKIN = ramp("121217 1c1c23 282831 373742 4a4a57");
  private static final int[] BONE = ramp("26262e 3a3a45 565664 7c7c8c");
  private static final int[] HORN = ramp("50505c 7c7c8a a8a8b6 d4d4de");
  private static final int[] BREATH = ramp("5c0c90 9c1cd8 d44cfc f49cff ffe4ff");
  private static final int EDGE = rgb("020204");
  private static final Map<Character, Integer> FACE = key("kabcdegGpPW", "020204 0f0f14 18181e 23232b 32323c 4a4a57 6c6c7a a8a8b6 7a10b4 d83cfc ffd8ff");

  /** The head from the front, square like in the game. */
  private static final String HEAD = """
      ..kkkk...........kkkk..
      ..kGgk...........kgGk..
      ..kggkk.........kkggk..
      ..kgkckkkkkkkkkkkckgk..
      .kkckcdcedcccdedccckckk
      .kbccdccbcdcdcbccdccbk.
      .kcdcbccdcceccdccbcdck.
      .kbkkkkkbcddccbkkkkkbk.
      .kckppPWkcdcdckWPppkck.
      .kbkkpPPkbcdcbkPPpkkbk.
      .kcbbkkkkcdedckkkkbbck.
      .kbcabbkkkkkkkkkbbacbk.
      ..kkbakcdedeeedcckabkk.
      ....kkkdcddededddkkk...
      ......kdgkdcdckgdk.....
      ......kcddcccdcdck.....
      ......kkkkkkkkkkkk.....
      ......kGkbabbabkGk.....
      ......kkkcbccbckkk.....
      ........kkkkkkkk.......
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
    claws(c);
    int nod = round(sway(frame, .8, 1));
    c.stamp(HEAD, FACE, 26, 1 + nod);
    if (frame == 5 || frame == 6) {
      for (int eye : new int[] {30, 41}) {
        c.rect(eye, 9 + nod, 4, 2, SCALES[2]);
        c.rect(eye, 10 + nod, 4, 1, EDGE);
      }
    }
    dust(c, frame);
    if (frame >= 8) {
      breathe(c, frame - 8);
    }
    return c;
  }

  /** Two shoulders, and gray claws that hold on to the hair. */
  private static void claws(Canvas c) {
    for (int side : new int[] {-1, 1}) {
      int x = 37 + side * 14;
      outlined(c, EDGE, layer -> Shape.fill(layer, Shape.roundBox(x - 5, 13, x + 5, 20, 1), SCALES, (px, py) -> 3.4 - (py - 13) * .24));
      for (int toe = -1; toe <= 1; toe++) {
        int left = x + toe * 4;
        outlined(c, EDGE, layer -> Shape.smooth(layer, (px, py) -> py >= 19 && py <= 24 && Math.abs(px - left) <= (25 - py) * .36, HORN, (px, py) -> 2.6 - (py - 19) * .4));
      }
    }
  }

  /** Four long bones with gray skin between them. */
  private static void wing(Canvas c, int side, double beat) {
    double wx = 37 + side * 24;
    double wy = 4 + beat * .3;
    double[][] tips = {{37 + side * 36.5, 1 + beat * .8}, {37 + side * 38, 17 + beat * 1.2}, {37 + side * 35, 32 + beat}, {37 + side * 27, 44 + beat * .6}};
    outlined(c, EDGE, layer -> {
      Shape.fill(layer, Shape.polygon(wx, wy, 37 + side * 7, 13, 37 + side * 7, 34, tips[3][0], tips[3][1]), SKIN, (x, y) -> 2);
      for (int i = 0; i < tips.length - 1; i++) {
        double[] a = tips[i];
        double[] b = tips[i + 1];
        double cx = (a[0] + b[0]) / 2 + side * 2.4;
        double cy = (a[1] + b[1]) / 2 + 1.4;
        int part = i;
        Shape.fill(layer, Shape.polygon(wx, wy, a[0], a[1], b[0], b[1]).without(Shape.ellipse(cx, cy, 4.4, 5.4)), SKIN,
            (x, y) -> 3.6 - part * .5 - Math.hypot(x - wx, y - wy) * .02);
      }
      for (double[] tip : tips) {
        Shape.smooth(layer, Shape.line(wx, wy, tip[0], tip[1], 2), BONE, (x, y) -> 2.4);
      }
      Shape.fill(layer, Shape.line(37 + side * 9, 14, wx, wy, 4.6), SCALES, (x, y) -> 3.6);
      Shape.smooth(layer, Shape.line(wx, wy, wx - side * 1.6, wy - 4, 1.8), HORN, (x, y) -> 2);
    });
  }

  /** The tail gets thinner in small blocks, and every block has a thorn. */
  private static void tail(Canvas c, int frame) {
    double swing = sway(frame, 2.4, 1);
    outlined(c, EDGE, layer -> {
      for (int i = 0; i <= 24; i++) {
        double t = i / 24.0;
        double u = 1 - t;
        double x = u * u * u * 44 + 3 * u * u * t * 50 + 3 * u * t * t * (82 + swing * .5) + t * t * t * (67 + swing);
        double y = u * u * u * 54 + 3 * u * u * t * 76 + 3 * u * t * t * 74 + t * t * t * 47;
        double half = 3.7 - t * 2;
        if (i % 4 == 2) {
          Shape.smooth(layer, Shape.line(x, y, x + 3.4 * t + 1, y + 4.4 * u + .6, 2), HORN, (px, py) -> 1.4);
        }
        Shape.fill(layer, Shape.roundBox(x - half, y - half, x + half, y + half, .6), SCALES, (px, py) -> 3.4 - (px - x + py - y) * .3);
      }
    });
  }

  /** Small purple squares like the ones around things from the End. */
  private static void dust(Canvas c, int frame) {
    int[][] places = {{5, 50, 0}, {10, 62, 5}, {3, 66, 9}, {70, 30, 3}, {66, 40, 11}, {8, 44, 13}, {72, 60, 7}, {58, 70, 2}};
    for (int[] place : places) {
      int age = Math.floorMod(frame + place[2], FRAMES);
      if (age < 9) {
        int size = age > 1 && age < 6 ? 2 : 1;
        c.rect(place[0], place[1] - age, size, size, BREATH[age < 3 ? 3 : age < 6 ? 2 : 1]);
      }
    }
  }

  /** Purple dust out of the mouth. It spreads to both sides and fades away. */
  private static void breathe(Canvas c, int age) {
    for (int i = 0; i < 9; i++) {
      double far = (age - i * .35) * 2.6;
      if (far < 1 || far > 19) {
        continue;
      }
      int side = i % 2 == 0 ? -1 : 1;
      double x = 37 + side * far * (.55 + i * .06);
      double y = 20 + far * .16 + i % 3 * 1.6;
      int size = far < 6 ? 2 : far < 13 ? 3 : 2;
      int heat = far < 5 ? 4 : far < 9 ? 3 : far < 14 ? 2 : 1;
      c.rect((int) x, (int) y, size, size, BREATH[heat]);
      c.px((int) x, (int) y, BREATH[Math.min(4, heat + 1)]);
    }
  }
}
