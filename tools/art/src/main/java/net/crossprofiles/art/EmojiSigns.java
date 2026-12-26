package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiPen.GOLD;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.RED;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.heart;
import static net.crossprofiles.art.EmojiPen.moved;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.stamp;
import static net.crossprofiles.art.EmojiPen.swing;
import static net.crossprofiles.art.EmojiPen.turned;
import static net.crossprofiles.art.EmojiPen.twinkle;
import static net.crossprofiles.art.EmojiPen.within;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;

import java.util.function.Consumer;

/** More hands and hearts, the sky, and small signs. */
final class EmojiSigns {

  private static final int[] SKIN = ramp("d07c0c e89818 f8ae24 ffc234 ffd048 ffdc60 ffe884 fff4b4");
  private static final String EDGE = "b8700c";

  private EmojiSigns() {
  }

  // --- hands ---

  private static void finger(EmojiCanvas c, double x0, double y0, double x1, double y1, double width) {
    part(c, EDGE, line(x0, y0, x1, y1, width), SKIN, (x, y) -> 6 - (y - Math.min(y0, y1)) * .08 - (x - x0) * .08);
  }

  /** Hand from the side that leans to the right. The fingers stand close together. */
  private static void palm(EmojiCanvas c, double x, double y, double tilt, boolean front) {
    Shape hand = roundBox(x - 7, y - 19, x + 7, y + 14, 6.6);
    Shape thumb = line(x - 6, y + 4, x - 11, y - 6, 5.6);
    part(c, EDGE, turned(front ? hand.and(thumb) : hand, x, y, tilt), SKIN, (px, py) -> (front ? 6.4 : 4.6) - (py - y + 18) * .09);
    if (front) {
      for (int i = -1; i <= 1; i++) {
        flat(c, turned(line(x + i * 3.6, y - 17 + Math.abs(i) * 2, x + i * 3.6, y - 4, .9), x, y, tilt), rgb("c87808"));
      }
    }
  }

  static void clap(EmojiCanvas c, double time) {
    double apart = Math.rint(Math.max(0, swing(time * 2, .25)) * 2) * EmojiCanvas.PIXEL;
    moved(c, apart, -apart * .5, layer -> palm(layer, 28, 27, 32, false));
    moved(c, -apart * .5, 0, layer -> palm(layer, 21, 29, 32, true));
    if (apart < 1) {
      for (double[] ray : new double[][] {{6, 13, 10, 17}, {12, 4, 15, 10}, {22, 1, 23, 6}}) {
        flat(c, line(ray[0], ray[1], ray[2], ray[3], 2), rgb("ffe890"));
      }
    }
  }

  static void pray(EmojiCanvas c, double time) {
    for (double[] ray : new double[][] {{4, 10, 9, 14}, {13, 2, 15, 8}, {43, 10, 38, 14}, {34, 2, 32, 8}}) {
      flat(c, line(ray[0], ray[1], ray[2], ray[3], 2), rgb("ffe078"));
    }
    int[] sleeve = ramp("14286c 1c3c90 2854b8 3c74e0 5c98f8 8cbcff");
    for (boolean right : new boolean[] {true, false}) {
      Shape hand = polygon(MID, 5, MID - 5, 7, 15, 25, 10, 34, 17, 43, MID, 37);
      Shape arm = polygon(9, 33, 18, 42, 13, 48, 2, 42);
      part(c, "0a1440", right ? (x, y) -> arm.contains(47 - x, y) : arm, sleeve, (x, y) -> 3.6 - (y - 34) * .1);
      part(c, EDGE, right ? (x, y) -> hand.contains(47 - x, y) : hand, SKIN, (x, y) -> (right ? 4.4 : 6) - (y - 6) * .06);
    }
  }

  static void ok(EmojiCanvas c, double time) {
    finger(c, 27, 28, 24, 5, 6);
    finger(c, 33, 29, 33, 6, 6);
    finger(c, 38, 31, 42, 11, 5.6);
    part(c, EDGE, roundBox(17, 26, 41, 46, 8), SKIN, (x, y) -> 6 - (y - 26) * .16);
    Shape ring = ellipse(14, 26, 10, 10).without(ellipse(13.6, 26, 5, 5));
    part(c, EDGE, ring, SKIN, (x, y) -> 6.4 - (y - 16) * .14);
  }

  static void peace(EmojiCanvas c, double time) {
    finger(c, 20, 28, 12, 4, 7);
    finger(c, 27, 28, 35, 4, 7);
    part(c, EDGE, roundBox(12, 24, 36, 46, 8), SKIN, (x, y) -> 6 - (y - 24) * .16);
    finger(c, 32, 29, 33, 35, 7);
    finger(c, 15, 33, 27, 32, 7);
  }

  static void muscle(EmojiCanvas c, double time) {
    double strong = Math.rint(Math.max(0, swing(time, 0)) * 2) * 1.2;
    // Upper arm with a round biceps, then the lower arm with the fist in front of it.
    Shape upper = line(13, 39, 47, 40, 13).and(ellipse(29, 32 - strong * .5, 9, 7.6 + strong));
    part(c, EDGE, upper, SKIN, (x, y) -> 6.4 - (y - 22) * .14 - (x - 14) * .02);
    part(c, EDGE, line(11, 38, 15, 16, 11).and(ellipse(11, 39, 7, 6.6)), SKIN, (x, y) -> 6.2 - (y - 12) * .09);
    part(c, EDGE, roundBox(9, 3, 28, 17, 5), SKIN, (x, y) -> 6.6 - (y - 3) * .18);
    stamp(c, 7, 3, rgb("c87808"), "#..#..#", "#..#..#", "#..#..#");
    if (strong > 1.6) {
      twinkle(c, 40, 18, 3);
      twinkle(c, 35, 8, 2);
    }
  }

  static void eyes(EmojiCanvas c, double time) {
    // They look to the left, then to the right.
    double look = time < .5 ? -3.4 : 3.4;
    for (double x : new double[] {12, 35}) {
      part(c, "404858", ellipse(x, MID, 9.6, 14), ramp("b8c4d8 dce4f0 f4f8ff ffffff"), (px, py) -> 3.4 - Math.hypot(px - x + 3, py - 16) * .1);
      flat(c, ellipse(x + look, MID + 1, 5, 6.6), rgb("1c1814"));
      flat(c, ellipse(x + look - 1.4, MID - 2, 1.8, 1.8), WHITE);
    }
  }

  // --- hearts ---

  private static void colored(EmojiCanvas c, double time, String outline, String tones, String light) {
    double size = 20 + Math.max(0, Math.sin(time * Math.TAU * 2)) * (time < .5 ? 1.8 : 0);
    part(c, outline, heart(MID, 24, size), ramp(tones), (x, y) -> 5 - (x - 8) * .06 - (y - 6) * .07);
    Shape streak = line(MID - size * .74, 20, MID - size * .68, 14, 3.4).and(line(MID - size * .68, 14, MID - size * .42, 9.4, 3.4));
    flat(c, streak, rgb(light));
    flat(c, ellipse(MID - size * .7, 26, 1.8, 1.8), rgb(light));
  }

  static void blueHeart(EmojiCanvas c, double time) {
    colored(c, time, "0c2c78", "10388c 1c50b4 2c6cdc 408cf4 64acff 90c8ff b8e0ff dcf0ff", "e4f4ff");
  }

  static void greenHeart(EmojiCanvas c, double time) {
    colored(c, time, "0c4c18", "10601c 1c8028 2ca438 44c44c 68dc68 98f090 c0ffb8 e4ffdc", "ecffe4");
  }

  static void yellowHeart(EmojiCanvas c, double time) {
    colored(c, time, "985008", "b86c08 d88c10 f4ac1c ffc830 ffdc50 ffec80 fff6b0 fffce0", "fffff0");
  }

  static void purpleHeart(EmojiCanvas c, double time) {
    colored(c, time, "38106c", "481484 6420ac 8434d4 a050f0 bc78ff d4a0ff e8c4ff f8e8ff", "f8ecff");
  }

  static void blackHeart(EmojiCanvas c, double time) {
    colored(c, time, "08080c", "101016 1a1a22 262630 343440 464654 5c5c6c 787888 9898a8", "b4b4c4");
  }

  // --- sky ---

  static void sun(EmojiCanvas c, double time) {
    double angle = time * 45;
    for (int i = 0; i < 8; i++) {
      double turn = Math.toRadians(angle + i * 45);
      double far = i % 2 == 0 ? 22.4 : 20.4;
      Shape ray = line(MID + Math.cos(turn) * 15, MID + Math.sin(turn) * 15, MID + Math.cos(turn) * far, MID + Math.sin(turn) * far, 4);
      part(c, "c87010", ray, ramp("f0a018 ffc838 ffe470"), (x, y) -> 1.8);
    }
    part(c, "c87010", ellipse(MID, MID, 12.6, 12.6), GOLD, (x, y) -> 7 - Math.hypot(x - 20, y - 19) * .22);
  }

  static void moon(EmojiCanvas c, double time) {
    Shape moon = ellipse(22, 24, 19.6, 19.6).without(ellipse(32, 18, 16.6, 16.6));
    part(c, "a8740c", moon, GOLD, (x, y) -> 7 - (x - 4) * .1 - (y - 8) * .05);
    flat(c, within(ellipse(10, 29, 2.4, 2.4).and(ellipse(17, 37, 1.8, 1.8)).and(ellipse(8, 21, 1.4, 1.4)), moon), GOLD[4]);
    twinkle(c, 31, 14, 1 + 3 * Math.max(0, swing(time, 0)));
    twinkle(c, 40, 25, 1 + 3 * Math.max(0, swing(time, .35)));
    twinkle(c, 32, 32, 1 + 2 * Math.max(0, swing(time, .7)));
  }

  static void rainbow(EmojiCanvas c, double time) {
    String[] colors = {"f04050", "ff9434", "ffd840", "50d060", "3c98f8", "9c5cf0"};
    outlined(c, "4c3468", layer -> {
      for (int i = 0; i < colors.length; i++) {
        double radius = 21.8 - i * 2.2;
        flat(layer, within(ellipse(MID, 34, radius, radius), (x, y) -> y <= 35), rgb(colors[i]));
      }
    });
    c.clear(within(ellipse(MID, 34, 8.4, 8.4), (x, y) -> y <= 37));
    for (double x : new double[] {8.4, 38.6}) {
      Shape cloud = ellipse(x, 37, 7, 5.4).and(ellipse(x + (x < MID ? 5 : -5), 38.6, 5, 4)).and(ellipse(x + (x < MID ? -3 : 3), 39, 5, 4));
      part(c, "788cc0", cloud, ramp("b8c8e8 dce8f8 f4f8ff ffffff"), (px, py) -> 3.4 - (py - 32) * .2);
    }
  }

  // --- things ---

  static void pizza(EmojiCanvas c, double time) {
    Shape slice = polygon(4, 12, 43, 12, 24, 46);
    part(c, "7c3808", slice, ramp("e89020 f8b038 ffcc50 ffe078 fff0a8"), (x, y) -> 3.8 - (x - 8) * .05 - (y - 12) * .02);
    part(c, "5c2c08", roundBox(2, 5, 45, 13, 4), ramp("8c4c14 b46c24 d89040 f0b868 ffdca0"), (x, y) -> 3.8 - (y - 5) * .3);
    for (double[] slot : new double[][] {{15, 20, 4.4}, {31, 19, 4}, {23.6, 31, 4}}) {
      part(c, "7c1408", within(ellipse(slot[0], slot[1], slot[2], slot[2]), slice), RED, (x, y) -> 4 - (y - slot[1]) * .3);
    }
    for (int[] leaf : new int[][] {{11, 11}, {9, 15}, {13, 18}, {18, 12}}) {
      c.pixel(leaf[0], leaf[1], rgb("40a030"));
    }
  }

  static void controller(EmojiCanvas c, double time) {
    int[] gray = ramp("202430 303648 444c64 5c6684 7c88a8 a4b0cc");
    Shape body = roundBox(5, 14, 42, 32, 8).and(ellipse(9, 31, 7.6, 10)).and(ellipse(38, 31, 7.6, 10)).without(ellipse(MID, 41, 9.4, 8));
    part(c, "0c0e18", body, gray, (x, y) -> 4.4 - (y - 14) * .13);
    stamp(c, 5, 10, rgb("e8ecf8"), ".##.", "####", "####", ".##.");
    // One button after the other lights up.
    String[] colors = {"ffd840", "f04858", "50d868", "48a4ff"};
    int[][] places = {{17, 9}, {19, 11}, {17, 13}, {15, 11}};
    for (int i = 0; i < 4; i++) {
      boolean lit = (int) (time * 4) == i;
      outlined(c, "0c0e18", stampAt(places[i], rgb(colors[i])));
      if (lit) {
        c.pixel(places[i][0], places[i][1], WHITE);
        c.pixel(places[i][0] + 1, places[i][1], WHITE);
      }
    }
    stamp(c, 11, 9, rgb("a4b0cc"), "##");
  }

  private static Consumer<EmojiCanvas> stampAt(int[] place, int color) {
    return layer -> stamp(layer, place[0], place[1], color, "##", "##");
  }

  static void check(EmojiCanvas c, double time) {
    part(c, "0c4418", roundBox(3, 3, 44, 44, 7), ramp("1c8030 2c9c40 44bc54 64d870 94f098 c8ffc4"), (x, y) -> 4.6 - (y - 3) * .06 - (x - 3) * .02);
    outlined(c, "14682c", layer -> flat(layer, line(12, 25, 20, 33, 6).and(line(20, 33, 35, 14, 6)), WHITE));
  }

  static void cross(EmojiCanvas c, double time) {
    Shape cross = line(9, 9, 38, 38, 9.6).and(line(38, 9, 9, 38, 9.6));
    part(c, "6c0814", cross, RED, (x, y) -> 5.6 - (y - 4) * .07 - (x - 4) * .03);
    flat(c, line(9, 9, 14, 14, 2.4), rgb("ffc0c4"));
  }
}
