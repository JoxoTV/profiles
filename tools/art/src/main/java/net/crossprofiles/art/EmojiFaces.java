package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiPen.BONE;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.RED;
import static net.crossprofiles.art.EmojiPen.WATER;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.arc;
import static net.crossprofiles.art.EmojiPen.drop;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.glow;
import static net.crossprofiles.art.EmojiPen.heart;
import static net.crossprofiles.art.EmojiPen.moved;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.rest;
import static net.crossprofiles.art.EmojiPen.star;
import static net.crossprofiles.art.EmojiPen.swing;
import static net.crossprofiles.art.EmojiPen.turned;
import static net.crossprofiles.art.EmojiPen.twinkle;
import static net.crossprofiles.art.EmojiPen.within;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;

/** Emojis with a face. */
final class EmojiFaces {

  /** Colors of a head from the shadow to the light. */
  private record Skin(String outline, int[] tones) {
  }

  private static final Skin YELLOW = new Skin("d07a0c", ramp("f0920c fba81c ffbc28 ffcc34 ffd944 ffe55c fff08a fff8c0"));
  private static final Skin ANGRY = new Skin("a01418", ramp("f8a030 f88430 f46430 ee4430 e42c30 e83838 f05c50 f88c78"));
  private static final Skin SICK = new Skin("4c8020", ramp("5c9c24 70b430 88c83c 9cd84c b0e45c c4ee78 daf6a0 eefccc"));
  private static final Skin DEVIL = new Skin("5c2ca0", ramp("6c34b8 7c40cc 8c50dc 9c60e8 ac74f0 c090f8 d8b4ff ecd8ff"));
  private static final Skin COLD = new Skin("2c78c8", ramp("3c90e0 50a4ec 68b8f4 84ccfa 9cdafe b8e8ff d4f4ff effcff"));
  private static final Skin GHOST = new Skin("8c94c0", ramp("a4acd4 b8c0e4 ccd4f0 dce2f8 eaeefc f4f6ff fafbff ffffff"));
  private static final Skin FUR = new Skin("b86010", ramp("d87818 ea8c24 f8a034 ffb248 ffc260 ffd280 ffe2a8 fff2d0"));
  private static final int DARK = rgb("5c300c");
  private static final int[] EYE = ramp("6c3c10 54280a 3c1a06");
  private static final int[] MOUTH = ramp("8c2818 741c14 5c1410");
  private static final int[] TONGUE = ramp("d83048 ec4860 fa6478 ff8494");
  private static final int[] TEETH = ramp("d8dce8 f0f2f8 ffffff");

  private EmojiFaces() {
  }

  // --- parts ---

  private static void head(EmojiCanvas c, Skin skin) {
    head(c, skin, MID, 21.6);
  }

  /** Ball with light from above and a reflection on the forehead. */
  private static void head(EmojiCanvas c, Skin skin, double cy, double radius) {
    part(c, skin.outline, ellipse(MID, cy, radius, radius), skin.tones, (x, y) -> 5.7 - Math.hypot(x - MID, (y - cy + radius * .55) * .95) * 3.9 / radius);
    Shape shine = ellipse(MID, cy - radius * .66, radius * .58, radius * .24);
    c.tint(WHITE, (x, y) -> shine.contains(x, y) ? .34 * (1 - (y - cy + radius * .9) / (radius * .5)) : 0);
  }

  private static void cheeks(EmojiCanvas c, double strength) {
    glow(c, 9.4, 28, 5.4, 4, "ff5c48", strength);
    glow(c, 37.6, 28, 5.4, 4, "ff5c48", strength);
  }

  private static void eye(EmojiCanvas c, double x, double y) {
    fill(c, ellipse(x, y, 3.1, 4.8), EYE, (px, py) -> 1 + (y - py) * .2);
  }

  private static void eyes(EmojiCanvas c) {
    eye(c, 15.6, 18.6);
    eye(c, 31.4, 18.6);
  }

  /** Laughing eyes bow up, and sleeping eyes bow down. */
  private static void closedEyes(EmojiCanvas c, double y, boolean laughing) {
    closedEye(c, 14.6, y, laughing);
    closedEye(c, 32.4, y, laughing);
  }

  private static void closedEye(EmojiCanvas c, double x, double y, boolean laughing) {
    double middle = laughing ? y + 2.4 : y - 2;
    flat(c, arc(x, middle, 4.8, 4.6, 2.7, !laughing).and(ellipse(x - 4.8, middle, 1.35, 1.35)).and(ellipse(x + 4.8, middle, 1.35, 1.35)), DARK);
  }

  private static void stroke(EmojiCanvas c, double x0, double y0, double x1, double y1, double width) {
    flat(c, line(x0, y0, x1, y1, width), DARK);
  }

  private static Shape openMouth(double top, double half, double depth) {
    return (x, y) -> y >= top && y <= top + depth && Math.abs(x - MID) <= half * Math.sqrt(1 - Math.pow((y - top) / (depth + .6), 2));
  }

  /** Laughing mouth with teeth and a tongue. */
  private static void laugh(EmojiCanvas c, double top, double half, double depth) {
    Shape mouth = openMouth(top, half, depth);
    outlined(c, "8c4410", .7, layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - top) / depth * 2);
      fill(layer, within(ellipse(MID, top + depth + 1.4, half * .66, depth * .56), mouth), TONGUE, (x, y) -> 3 - (y - top - depth * .5) * .4);
      fill(layer, within((x, y) -> y <= top + depth * .3, mouth), TEETH, (x, y) -> 2);
    });
  }

  private static void smile(EmojiCanvas c, double y, double half) {
    flat(c, arc(MID, y, half, half * .66, 2.8, true).and(ellipse(MID - half, y, 1.4, 1.4)).and(ellipse(MID + half, y, 1.4, 1.4)), DARK);
  }

  private static void frown(EmojiCanvas c, double y, double half, int color) {
    flat(c, arc(MID, y, half, half * .66, 2.8, false).and(ellipse(MID - half, y, 1.4, 1.4)).and(ellipse(MID + half, y, 1.4, 1.4)), color);
  }

  private static void tear(EmojiCanvas c, Shape shape, double x, double y) {
    outlined(c, "2c78d0", .7, layer -> fill(layer, shape, WATER, (px, py) -> 3.4 - Math.hypot(px - x, py - y + 3) * .16));
  }

  // --- laughing ---

  static void happy(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c);
    laugh(c, 26.4, 13.4, 12.4);
  }

  static void lol(EmojiCanvas c, double time) {
    double hop = swing(time * 2, 0);
    moved(c, 0, hop, layer -> {
      head(layer, YELLOW);
      closedEyes(layer, 16.4, true);
      laugh(layer, 25, 13.6, 13.4);
    });
    for (int side = 0; side < 2; side++) {
      double x = side == 0 ? 6.4 : 40.6;
      double y = 27 + hop + swing(time, side * .5) * 1.2;
      tear(c, turned(drop(x, y - 7, 13.6), x, y, side == 0 ? 42 : -42), x, y);
    }
  }

  static void grin(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 16.4, true);
    Shape mouth = openMouth(25.6, 13.6, 11.6);
    outlined(c, "8c4410", .9, layer -> {
      fill(layer, mouth, TEETH, (x, y) -> 2.4 - (y - 26) * .08);
      flat(layer, within((x, y) -> Math.abs(y - 30.6) < .4 || Math.abs(rest(x - MID + 2.6, 5.2) - 2.6) > 2.3, mouth), rgb("b8bccc"));
    });
  }

  static void sweat(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 16.8, true);
    laugh(c, 26, 12.8, 12);
    tear(c, turned(drop(38.6, 2, 15), 38.6, 9, -14), 38.6, 11);
  }

  static void blush(EmojiCanvas c, double time) {
    head(c, YELLOW);
    cheeks(c, .85);
    closedEyes(c, 18, true);
    smile(c, 27, 8.8);
  }

  static void wink(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eye(c, 15.6, 18.6);
    if (time < .25) {
      eye(c, 31.4, 18.6);
    } else {
      closedEye(c, 32, 18, true);
    }
    smile(c, 27, 11);
  }

  static void tongue(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eye(c, 15.6, 17.4);
    closedEye(c, 32, 17, true);
    laugh(c, 25.6, 12.6, 9);
    Shape shape = turned(roundBox(19.6, 28, 30, 43, 5.2), 25, 30, -6);
    outlined(c, "b02038", .8, layer -> fill(layer, shape, TONGUE, (x, y) -> 3.4 - (y - 28) * .12));
    flat(c, turned(line(24.8, 30, 24.8, 38, 1), 25, 30, -6), rgb("d83048"));
  }

  static void cool(EmojiCanvas c, double time) {
    head(c, YELLOW);
    Shape glasses = roundBox(4.6, 12.6, 22, 24, 5).and(roundBox(25, 12.6, 42.4, 24, 5)).and((x, y) -> y >= 12.6 && y <= 15.4 && x >= 3 && x <= 44)
        .without((x, y) -> y < 14 && (x < 2.6 || x > 44.4));
    outlined(c, "101018", .6, layer -> fill(layer, glasses, ramp("4c4c60 2c2c3c 181822 0c0c12"), (x, y) -> 1 + (y - 12) * .2));
    // Light runs over the glasses.
    double shine = -4 + time * 66;
    c.tint(rgb("b8d8ff"), (x, y) -> {
      double off = Math.abs(x + (y - 14) * .7 - shine);
      return glasses.contains(x, y) && y > 14 && (off < 2.4 || Math.abs(x + (y - 14) * .7 - shine - 5) < .8) ? .75 : 0;
    });
    flat(c, line(9, 15.4, 14, 15.4, 1.2).and(line(29.4, 15.4, 34.4, 15.4, 1.2)), rgb("8088a4"));
    flat(c, arc(24, 30.4, 9, 5.6, 2.8, true).without((x, y) -> x < 17).and(ellipse(33, 30.4, 1.4, 1.4)).and(ellipse(17, 34, 1.4, 1.4)), DARK);
  }

  // --- in love ---

  private static void redHeart(EmojiCanvas c, double x, double y, double size) {
    outlined(c, "a81428", .7, layer -> fill(layer, heart(x, y, size), RED, (px, py) -> 4.2 - (py - y) * 1.6 / size - (px - x) * .8 / size));
    glow(c, x - size * .46, y - size * .42, size * .34, size * .26, "ffffff", .75);
  }

  static void love(EmojiCanvas c, double time) {
    head(c, YELLOW);
    double size = 7.8 + swing(time * 2, 0) * .8;
    redHeart(c, 13.4, 17, size);
    redHeart(c, 33.6, 17, size);
    laugh(c, 27, 12.6, 12);
  }

  static void kiss(EmojiCanvas c, double time) {
    head(c, YELLOW);
    cheeks(c, .4);
    eye(c, 15.6, 18.4);
    closedEye(c, 31.4, 18.4, true);
    flat(c, arc(21.6, 29.4, 3, 2.6, 2.3, true).and(arc(21.6, 29.4, 3, 2.6, 2.3, false)).without((x, y) -> x < 21.4)
        .and(arc(21.6, 34.6, 3, 2.6, 2.3, true).and(arc(21.6, 34.6, 3, 2.6, 2.3, false)).without((x, y) -> x < 21.4)), DARK);
    // The heart leaves the mouth and grows on its way.
    double way = time < .15 ? 0 : (time - .15) / .85;
    if (way > 0) {
      redHeart(c, 29 + way * 10 + swing(way, 0) * 1.6, 33 - way * 18, 2.8 + way * 5);
    }
  }

  static void starEyes(EmojiCanvas c, double time) {
    head(c, YELLOW);
    for (double x : new double[] {13.4, 33.6}) {
      Shape star = turned(star(x, 17.4, 9.4 + swing(time * 2, 0) * .6, 4.4), x, 17.4, swing(time, 0) * 12);
      outlined(c, "d04c10", .8, layer -> fill(layer, star, ramp("f07818 fc9c28 ffc040 ffe880 ffffff"), (px, py) -> 3 - Math.hypot(px - x + 2, py - 14.6) * .24));
    }
    laugh(c, 27, 12.6, 12);
  }

  // --- thinking and tired ---

  static void thinking(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eye(c, 16, 19);
    eye(c, 31, 18);
    flat(c, arc(15.4, 12.4, 5, 2.4, 2.2, false), DARK);
    stroke(c, 26.6, 9.4, 35, 7.4, 2.2);
    stroke(c, 21, 31, 31.6, 29, 2.7);
    Shape hand = roundBox(6, 33.6, 24.4, 46, 5).and(line(9.4, 28, 11.4, 37, 5.2)).and(line(11, 35, 27, 34.6, 4.6));
    part(c, "d07a0c", hand, YELLOW.tones, (x, y) -> 5.8 - (y - 28) * .2);
    for (int i = 0; i < 2; i++) {
      flat(c, line(15, 38.4 + i * 3.6, 23, 38 + i * 3.6, .9), rgb("d8860c"));
    }
  }

  static void sleep(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 22, false);
    double breath = 3 + swing(time, 0) * .8;
    outlined(c, "8c4410", .6, layer -> fill(layer, ellipse(MID, 34, breath, breath), MOUTH, (x, y) -> 1));
    for (int i = 0; i < 2; i++) {
      double way = (time + i * .5) % 1;
      double size = 4.6 + way * 5.4;
      double x = 26 + way * 10;
      double y = 13.4 - way * 12;
      Shape z = line(x, y, x + size, y, 2).and(line(x + size, y, x, y + size, 2)).and(line(x, y + size, x + size, y + size, 2));
      outlined(c, "2860b8", .7, layer -> flat(layer, z, rgb("8cd0ff")));
    }
  }

  static void wow(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eye(c, 15.6, 19);
    eye(c, 31.4, 19);
    flat(c, arc(14.6, 11.4, 4.8, 3, 2.2, false).and(arc(32.4, 11.4, 4.8, 3, 2.2, false)), DARK);
    Shape mouth = ellipse(MID, 34.2, 5.8, 6.8);
    outlined(c, "8c4410", .7, layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - 27) * .16);
      fill(layer, within(ellipse(MID, 40, 4.6, 3.6), mouth), TONGUE, (x, y) -> 2);
    });
  }

  // --- unhappy ---

  private static void sadBrows(EmojiCanvas c, double y) {
    stroke(c, 9.6, y + 3, 17, y, 2.2);
    stroke(c, 30, y, 37.4, y + 3, 2.2);
  }

  static void sad(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eye(c, 15.6, 20);
    eye(c, 31.4, 20);
    sadBrows(c, 9.4);
    frown(c, 36.4, 7.6, DARK);
    // The tear grows below the eye and falls.
    double way = Math.max(0, time - .3) / .7;
    double height = Math.min(12, 6 + time * 20);
    tear(c, drop(34.4, 23.4 + way * way * 12, height), 34.4, 23 + way * way * 12 + height * .6);
  }

  static void sob(EmojiCanvas c, double time) {
    head(c, YELLOW);
    Shape head = ellipse(MID, MID, 21.6, 21.6);
    for (double x : new double[] {13.4, 33.6}) {
      Shape stream = within((px, py) -> py >= 21 && Math.abs(px - x) <= 3.6 + (py - 21) * .03, head.and((px, py) -> py > 34 && py < 46 - Math.abs(px - x) * .3));
      outlined(c, "3c8ce0", .6, layer -> {
        fill(layer, stream, WATER, (px, py) -> 2.8);
        // Bright waves run down.
        layer.tint(WHITE, (px, py) -> rest((py - Math.abs(px - x) * .6) / 8 - time, 1) < .3 ? .7 : 0);
      });
    }
    closedEyes(c, 19.6, false);
    sadBrows(c, 9);
    Shape mouth = (x, y) -> openMouth(26, 7, 10.6).contains(x, 63.6 - y);
    outlined(c, "8c4410", .7, layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - 27) * .16);
      fill(layer, within(ellipse(MID, 38.4, 5, 3.4), mouth), TONGUE, (x, y) -> 2);
    });
  }

  static void angry(EmojiCanvas c, double time) {
    int dark = rgb("5c0c10");
    moved(c, swing(time * 2, 0) * .9, 0, layer -> {
      head(layer, ANGRY);
      flat(layer, ellipse(15.8, 22.4, 3, 3.8).and(ellipse(31.2, 22.4, 3, 3.8)), dark);
      flat(layer, line(8, 13, 19.4, 18.6, 3.2).and(line(39, 13, 27.6, 18.6, 3.2)), dark);
      frown(layer, 36.8, 8, dark);
    });
  }

  static void sick(EmojiCanvas c, double time) {
    head(c, SICK);
    glow(c, 9, 30, 6, 5, "3c8020", .5);
    glow(c, 38, 30, 6, 5, "3c8020", .5);
    int dark = rgb("2c4c10");
    flat(c, ellipse(15.6, 20.6, 3, 3.6).and(ellipse(31.4, 20.6, 3, 3.6)), dark);
    flat(c, line(9.6, 12, 17.6, 14.8, 2.2).and(line(37.4, 12, 29.4, 14.8, 2.2)), dark);
    flat(c, (x, y) -> x >= 13 && x <= 34 && Math.abs(y - 33.4 - Math.sin((x - 13) / 21 * Math.TAU * 1.5) * 2.2) <= 1.4, dark);
  }

  static void cold(EmojiCanvas c, double time) {
    moved(c, swing(time * 4, .06) * .9, 0, layer -> {
      head(layer, COLD);
      cheeks(layer, .5);
      int dark = rgb("143c70");
      flat(layer, ellipse(15.6, 19, 3, 4.4).and(ellipse(31.4, 19, 3, 4.4)), dark);
      flat(layer, line(9.6, 12, 17, 9.4, 2.2).and(line(37.4, 12, 30, 9.4, 2.2)), dark);
      Shape mouth = roundBox(12.4, 28, 34.6, 36, 3.4);
      outlined(layer, "143c70", .9, teeth -> {
        fill(teeth, mouth, TEETH, (x, y) -> 2.2);
        flat(teeth, within((x, y) -> Math.abs(y - 32) < .4 || Math.abs(rest(x - MID + 2.2, 4.4) - 2.2) > 1.9, mouth), rgb("8ca4c8"));
      });
      for (double[] ice : new double[][] {{12.4, 40, 6}, {17.4, 42.6, 4}, {29, 42.6, 4.6}, {34, 40.4, 6.4}}) {
        Shape icicle = (x, y) -> y >= ice[1] - 2 && y <= ice[1] + ice[2] && Math.abs(x - ice[0]) <= 2.7 * (1 - (y - ice[1] + 2) / (ice[2] + 2));
        outlined(layer, "2c78c8", .6, shape -> fill(shape, icicle, WATER, (x, y) -> 4.4));
      }
    });
  }

  // --- wild ---

  static void partyFace(EmojiCanvas c, double time) {
    head(c, YELLOW, 26.4, 19.6);
    closedEyes(c, 21, true);
    Shape hat = polygon(15.6, 1.4, 31, 10.4, 9, 17.4);
    part(c, "7030a0", hat, ramp("8c40c0 a858dc c078f0 d8a0ff"), (x, y) -> 3 - (x - 11) * .12);
    flat(c, within((x, y) -> rest(y * 1.1 - x * .36, 6.4) < 2.4, hat), rgb("ffd848"));
    fill(c, ellipse(15.4, 2.6, 2.7, 2.7), RED, (x, y) -> 5 - (y - 1) * .5);
    // The blower rolls out and back in.
    double length = 6 + Math.max(0, swing(time, 0)) * 11;
    Shape blower = line(26, 36, 26 + length, 35, 4.2).and(ellipse(26 + length, 33.8, 3.5, 3.5));
    outlined(c, "1c6cb0", .7, layer -> {
      fill(layer, blower, ramp("2c98e0 58c0ff a0e4ff"), (x, y) -> 1.6);
      flat(layer, within((x, y) -> rest(x, 5) < 2, blower), rgb("ff5c70"));
    });
    fill(c, ellipse(24, 36.2, 2.7, 2.4), MOUTH, (x, y) -> 1);
    String[] colors = {"ff4c5c", "40b8ff", "5cd860", "ff9c2c", "c070f0"};
    for (int i = 0; i < 9; i++) {
      double way = (time + i * .37) % 1;
      double x = rest(i * 13 + 34, 46) + swing(way, 0) * 1.5;
      c.rect(x, way * 46, i % 2 == 0 ? 1.8 : 2.8, i % 2 == 0 ? 2.8 : 1.8, rgb(colors[i % colors.length]));
    }
  }

  static void mindBlown(EmojiCanvas c, double time) {
    double push = .88 + Math.max(0, swing(time, 0)) * .12;
    Shape cloud = ellipse(MID, 9, 11 * push, 7 * push).and(ellipse(MID - 9.6 * push, 12, 7 * push, 5.4 * push)).and(ellipse(MID + 9.6 * push, 12, 7 * push, 5.4 * push))
        .and(roundBox(MID - 6, 10, MID + 6, 27, 2));
    part(c, "d05010", cloud, ramp("f07018 fc9028 ffb040 ffcc60 ffe490 fff6cc"), (x, y) -> 4.8 - Math.hypot(x - MID, y - 7) * .22);
    Shape rest = ellipse(MID, 25.6, 20.6, 20.6).without((x, y) -> y < 20 + Math.abs(rest(x + 1.5, 7) - 3.5));
    part(c, YELLOW.outline, rest, YELLOW.tones, (x, y) -> 5.4 - (y - 18) * .15);
    for (double x : new double[] {15, 32}) {
      outlined(c, "8c4410", .7, layer -> fill(layer, ellipse(x, 29.4, 4.6, 4.8), TEETH, (px, py) -> 2));
      flat(c, ellipse(x, 29.4, 1.7, 1.9), DARK);
    }
    outlined(c, "8c4410", .7, layer -> fill(layer, ellipse(MID, 39, 4.4, 3.6), MOUTH, (x, y) -> 1));
    for (int i = 0; i < 7; i++) {
      double way = (time + i / 7.0) % 1;
      double angle = Math.toRadians(-172 + i * 27);
      flat(c, ellipse(MID + Math.cos(angle) * (10 + way * 13), 13 + Math.sin(angle) * (8 + way * 8) + way * way * 5, 1.3 - way * .5, 1.3 - way * .5), rgb(i % 2 == 0 ? "ffc838" : "ff7c28"));
    }
  }

  static void dizzy(EmojiCanvas c, double time) {
    head(c, YELLOW);
    for (double x : new double[] {14, 33}) {
      flat(c, (px, py) -> {
        double radius = Math.hypot(px - x, py - 19);
        double winding = rest(radius / 3.5 - Math.atan2(py - 19, px - x) / Math.TAU + time, 1);
        return radius < 7.2 && winding < .48;
      }, DARK);
    }
    flat(c, (x, y) -> x >= 13 && x <= 34 && Math.abs(y - 35 - Math.sin((x - 13) / 21 * Math.TAU * 1.5 + time * Math.TAU) * 2) <= 1.4, DARK);
    for (int i = 0; i < 3; i++) {
      double angle = (time + i / 3.0) * Math.TAU;
      double size = 3.4 + Math.sin(angle) * .8;
      Shape star = star(MID + Math.cos(angle) * 18, 5.4 + Math.sin(angle) * 3, size, size * .45);
      outlined(c, "c86c10", .6, layer -> flat(layer, star, rgb("fff0a0")));
    }
  }

  // --- others ---

  static void devil(EmojiCanvas c, double time) {
    for (boolean right : new boolean[] {false, true}) {
      Shape horn = ellipse(8.4, 9, 8, 9.6).without(ellipse(13.6, 3.6, 8.4, 9)).and(polygon(4, 12, 14, 8, 15, 17, 6, 18));
      part(c, "5c2ca0", right ? (x, y) -> horn.contains(47 - x, y) : horn, DEVIL.tones, (x, y) -> 5 - y * .2);
    }
    head(c, DEVIL, 26, 19.8);
    int dark = rgb("34106c");
    flat(c, ellipse(16, 25.4, 2.9, 4).and(ellipse(31, 25.4, 2.9, 4)), dark);
    flat(c, line(9.4, 17, 19.4, 21.4, 2.9).and(line(37.6, 17, 27.6, 21.4, 2.9)), dark);
    flat(c, arc(MID, 32, 9.6, 6.6, 2.8, true).and(ellipse(MID - 9.6, 32, 1.4, 1.4)).and(ellipse(MID + 9.6, 32, 1.4, 1.4)), dark);
  }

  static void robot(EmojiCanvas c, double time) {
    int[] steel = ramp("788098 9098b0 a8b0c8 c0c8dc d4dcec e4eaf6 f2f6fc ffffff");
    String outline = "5c6480";
    part(c, outline, roundBox(22, 5, 25, 13, 0), steel, (x, y) -> 3);
    part(c, "a81428", ellipse(MID, 4.6, 3.4, 3.4), RED, (x, y) -> 5 - (y - 2) * .5);
    part(c, "a81428", roundBox(1.4, 21, 46, 32, 3), RED, (x, y) -> 4.4 - (y - 21) * .14);
    part(c, outline, roundBox(5, 11, 42, 44.6, 8), steel, (x, y) -> 6.4 - (y - 11) * .11);
    for (double x : new double[] {15, 32}) {
      outlined(c, "3c4460", .9, layer -> fill(layer, ellipse(x, 22.6, 5.6, 5.6), ramp("1c6cc0 2c98f0 58c4ff b0ecff"), (px, py) -> 2.8 - Math.hypot(px - x + 1.6, py - 20.6) * .4));
      glow(c, x - 1.8, 20.4, 2, 1.8, "ffffff", 1);
    }
    part(c, outline, polygon(MID, 26.6, MID + 3, 31.4, MID - 3, 31.4), steel, (x, y) -> 2.4);
    Shape mouth = roundBox(12.6, 34.4, 34.4, 40.4, 2);
    outlined(c, "3c4460", .9, layer -> {
      fill(layer, mouth, TEETH, (x, y) -> 2);
      flat(layer, within((x, y) -> rest(x - 12.6, 4.4) < .9, mouth), rgb("5c6480"));
    });
  }

  static void cat(EmojiCanvas c, double time) {
    for (boolean right : new boolean[] {false, true}) {
      Shape ear = polygon(4.4, 2, 21, 9, 5, 26);
      Shape inside = polygon(7.6, 7, 16, 10.6, 8, 19);
      part(c, FUR.outline, right ? (x, y) -> ear.contains(47 - x, y) : ear, FUR.tones, (x, y) -> 4.4 - y * .1);
      fill(c, right ? (x, y) -> inside.contains(47 - x, y) : inside, ramp("f07c8c ffa0ac ffc0c8"), (x, y) -> 1.2);
    }
    Shape head = ellipse(MID, 27.4, 21, 17.8);
    part(c, FUR.outline, head, FUR.tones, (x, y) -> 5.8 - Math.hypot(x - MID, y - 16) * .17);
    flat(c, within(line(MID, 9, MID, 16, 2.4).and(line(17.6, 10, 18.6, 15, 2.2)).and(line(29.4, 10, 28.4, 15, 2.2)), head), rgb("d87818"));
    for (double x : new double[] {14.6, 32.4}) {
      fill(c, ellipse(x, 24.6, 3.4, 4.6), EYE, (px, py) -> 1.4);
      flat(c, ellipse(x + 1, 22.8, 1.2, 1.4), WHITE);
    }
    fill(c, ellipse(19.8, 34.4, 4.6, 3.8).and(ellipse(27.2, 34.4, 4.6, 3.8)), ramp("ffe8c0 fff8ec ffffff"), (x, y) -> 1.6);
    fill(c, polygon(20.4, 29.6, 26.6, 29.6, 23.5, 33.6), ramp("f06078 ff8c9c"), (x, y) -> .7);
    flat(c, arc(20.6, 33.8, 2.9, 2.8, 1.4, true).and(arc(26.4, 33.8, 2.9, 2.8, 1.4, true)), DARK);
    for (double y : new double[] {31, 35}) {
      double end = y == 31 ? y - 1.6 : y + 1.6;
      flat(c, line(2, end, 12.4, y, .9).and(line(45, end, 34.6, y, .9)), rgb("fff8ec"));
    }
  }

  static void ghost(EmojiCanvas c, double time) {
    double lift = swing(time, 0) * 1.8;
    Shape body = (x, y) -> {
      double top = y - 3.4 - lift;
      double half = top < 18.6 ? 17.6 * Math.sqrt(Math.max(0, 1 - Math.pow((18.6 - top) / 18.6, 2))) : 17.6 + (top - 18.6) * .05;
      return top >= 0 && Math.abs(x - MID) <= half && y <= 41 + lift * .4 + Math.sin(x / 36 * Math.TAU * 3 + time * Math.TAU) * 2.4;
    };
    part(c, GHOST.outline, body, GHOST.tones, (x, y) -> 6 - Math.hypot(x - 18, y - 12) * .12);
    moved(c, 0, lift, layer -> {
      int dark = rgb("30304c");
      flat(layer, ellipse(16.4, 18.4, 3.2, 4.8).and(ellipse(30.6, 18.4, 3.2, 4.8)), dark);
      flat(layer, ellipse(17.4, 16.4, 1.1, 1.3).and(ellipse(31.6, 16.4, 1.1, 1.3)), WHITE);
      Shape mouth = ellipse(MID, 29, 4.2, 5);
      flat(layer, mouth, dark);
      fill(layer, within(ellipse(MID, 33, 3.4, 3), mouth), TONGUE, (x, y) -> 2);
    });
    glow(c, 10.4, 25 + lift, 4, 2.6, "ff7c9c", .7);
    glow(c, 36.6, 25 + lift, 4, 2.6, "ff7c9c", .7);
  }

  static void skull(EmojiCanvas c, double time) {
    String outline = "7c84a0";
    part(c, outline, roundBox(12.6, 28, 34.4, 45, 4.4), BONE, (x, y) -> 5 - (y - 28) * .15);
    Shape top = ellipse(MID, 20, 20, 17.6).and(roundBox(6, 20, 41, 34, 7));
    part(c, outline, top, BONE, (x, y) -> 6 - Math.hypot(x - 18, y - 9) * .13);
    fill(c, roundBox(14, 30, 33, 37, 1), BONE, (x, y) -> 4);
    int dark = rgb("30344c");
    flat(c, ellipse(14.6, 22, 5.8, 6.2).and(ellipse(32.4, 22, 5.8, 6.2)), dark);
    flat(c, polygon(MID, 27, MID + 3.4, 33.2, MID - 3.4, 33.2), dark);
    flat(c, line(18, 38, 18, 45, 1.2).and(line(MID, 38, MID, 45, 1.2)).and(line(29, 38, 29, 45, 1.2)), rgb("7c84a0"));
  }
}
