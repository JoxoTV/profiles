package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiFaces.DARK;
import static net.crossprofiles.art.EmojiFaces.MOUTH;
import static net.crossprofiles.art.EmojiFaces.OPEN;
import static net.crossprofiles.art.EmojiFaces.TEETH;
import static net.crossprofiles.art.EmojiFaces.TONGUE;
import static net.crossprofiles.art.EmojiFaces.YELLOW;
import static net.crossprofiles.art.EmojiFaces.cheeks;
import static net.crossprofiles.art.EmojiFaces.closedEyes;
import static net.crossprofiles.art.EmojiFaces.eyes;
import static net.crossprofiles.art.EmojiFaces.head;
import static net.crossprofiles.art.EmojiFaces.laugh;
import static net.crossprofiles.art.EmojiFaces.openMouth;
import static net.crossprofiles.art.EmojiFaces.redHeart;
import static net.crossprofiles.art.EmojiFaces.smile;
import static net.crossprofiles.art.EmojiFaces.tear;
import static net.crossprofiles.art.EmojiPen.GOLD;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.RED;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.drop;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.glow;
import static net.crossprofiles.art.EmojiPen.moved;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.pair;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.rest;
import static net.crossprofiles.art.EmojiPen.stamp;
import static net.crossprofiles.art.EmojiPen.swing;
import static net.crossprofiles.art.EmojiPen.turned;
import static net.crossprofiles.art.EmojiPen.within;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;

/** More faces for every mood. */
final class EmojiMoods {

  private static final String[] WHITE_EYE = {".####.", "#wwww#", "#wwww#", "#wwww#", "#wwww#", ".####."};
  private static final int EYE_EDGE = rgb("8c4410");
  private static final int[] HAND = YELLOW.tones();

  private EmojiMoods() {
  }

  // --- calm ---

  static void smirk(EmojiCanvas c, double time) {
    head(c, YELLOW);
    pair(c, 5, 7, DARK, "#####", ".....", "####.", "####.");
    stamp(c, 13, 5, DARK, "..####", "##....");
    stamp(c, 9, 15, DARK, "........#", ".......##", "########.");
  }

  static void eyeRoll(EmojiCanvas c, double time) {
    head(c, YELLOW);
    pair(c, 4, 5, EYE_EDGE, WHITE_EYE);
    // The pupils wander over the upper edge.
    int x = (int) Math.round(swing(time, 0) * 1.2);
    int y = time < .5 ? 0 : 1;
    for (int left : new int[] {6, 16}) {
      c.pixel(left + x, 6 + y, DARK);
      c.pixel(left + 1 + x, 6 + y, DARK);
      c.pixel(left + x, 7 + y, DARK);
      c.pixel(left + 1 + x, 7 + y, DARK);
    }
    stamp(c, 8, 17, DARK, ".######.", "#......#");
  }

  static void neutral(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 7);
    stamp(c, 7, 16, DARK, "##########", "##########");
  }

  static void suspicious(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 8);
    stamp(c, 4, 6, DARK, "######");
    stamp(c, 14, 2, DARK, ".####.", "##..##", "#....#");
    stamp(c, 7, 17, DARK, "#########.", ".........#");
  }

  static void monocle(EmojiCanvas c, double time) {
    suspicious(c, time);
    outlined(c, "5c3004", layer -> fill(layer, ellipse(33.4, 19, 8.4, 8.4).without(ellipse(33.4, 19, 5.6, 5.6)), GOLD, (x, y) -> 6 - (y - 12) * .2));
    flat(c, line(40, 25, 42, 40, 1.4), GOLD[4]);
    stamp(c, 15, 7, rgb("d8f0ff"), "#", "#");
  }

  static void nerd(EmojiCanvas c, double time) {
    head(c, YELLOW);
    int frame = rgb("282838");
    pair(c, 3, 5, frame, ".######", "##wwww#", "#wwwww#", "#wwwww#", "#wwwww#", "##wwww#", ".######");
    stamp(c, 10, 7, frame, "####");
    pair(c, 5, 7, DARK, ".##", ".##", ".##");
    pair(c, 6, 7, WHITE, "#");
    smile(c, 13, DARK);
    outlined(c, "8c4410", layer -> stamp(layer, 9, 17, rgb("c8d0e0"), "ww#ww", "ww#ww", "ww#ww"));
  }

  static void shush(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 6);
    pair(c, 5, 3, DARK, "####");
    stamp(c, 8, 15, DARK, "##....##", "..####..");
    Shape finger = roundBox(20, 25, 27, 44, 3.2).and(roundBox(13, 38, 32, 47, 4));
    part(c, "b8700c", finger, HAND, (x, y) -> 6 - (y - 25) * .16);
    stamp(c, 10, 19, rgb("c87808"), "....#", ".....", "....#");
  }

  // --- happy ---

  static void upside(EmojiCanvas c, double time) {
    EmojiCanvas face = new EmojiCanvas();
    pair(face, 6, 6, DARK, OPEN);
    smile(face, 13, DARK);
    head(c, YELLOW);
    c.over(face.upsideDown());
  }

  static void cowboy(EmojiCanvas c, double time) {
    head(c, YELLOW, 27.4, 18.8);
    eyes(c, 11);
    laugh(c, 32, 10.6, 8.6);
    int[] leather = ramp("6c3410 8c4c1c ac6830 cc8848 e8b070 fcd8a4");
    Shape brim = ellipse(MID, 15.4, 23, 4.6).without((x, y) -> y < 13.4 - Math.abs(x - MID) * .1);
    Shape top = roundBox(11, 1, 36, 16, 5).without(ellipse(MID, 0, 5, 3.4));
    part(c, "3c1c08", top, leather, (x, y) -> 4 - (y - 2) * .1 - (x - 14) * .05);
    flat(c, within((x, y) -> y > 9.6 && y < 13, top), rgb("d82c3c"));
    part(c, "3c1c08", brim, leather, (x, y) -> 4 - (y - 12) * .3);
  }

  static void angel(EmojiCanvas c, double time) {
    head(c, YELLOW, 27, 19);
    closedEyes(c, 11, true);
    cheeks(c, .5);
    smile(c, 16, DARK);
    moved(c, 0, Math.rint(swing(time, 0) * .7) * EmojiCanvas.PIXEL, layer -> {
      Shape ring = ellipse(MID, 7, 14, 4.8).without(ellipse(MID, 7, 9.6, 2.2));
      part(layer, "2c78c8", ring, ramp("50a8f0 88ccff c4e8ff ffffff"), (x, y) -> 2.8 - (y - 4) * .3);
    });
  }

  static void inLove(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 8, true);
    cheeks(c, 1);
    smile(c, 13, DARK);
    double[][] places = {{7, 10, 5.6, 0}, {40, 14, 6.4, .35}, {38, 38, 5, .7}, {8, 37, 4.6, .15}};
    for (double[] place : places) {
      redHeart(c, place[0], place[1], place[2] + swing(time, place[3]) * 1);
    }
  }

  static void hug(EmojiCanvas c, double time) {
    head(c, YELLOW, 21, 18.6);
    closedEyes(c, 6, true);
    cheeks(c, .6);
    laugh(c, 22, 10.6, 9.4);
    for (boolean right : new boolean[] {false, true}) {
      Shape hand = roundBox(4, 32, 18, 46, 5).and(line(6, 34, 4, 27, 4.4)).and(line(10.6, 33, 9.6, 25.6, 4.4)).and(line(15, 33, 15, 26.6, 4.4));
      part(c, "b8700c", right ? (x, y) -> hand.contains(47 - x, y) : hand, HAND, (x, y) -> 6.4 - (y - 26) * .16);
    }
  }

  static void salute(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 9);
    smile(c, 14, DARK);
    Shape hand = line(18, 9, 40, 9, 6.4).and(line(38, 8, 42, 20, 7));
    part(c, "b8700c", hand, HAND, (x, y) -> 6 - (y - 6) * .24);
    stamp(c, 10, 4, rgb("c87808"), "..########");
  }

  static void rich(EmojiCanvas c, double time) {
    head(c, YELLOW);
    int green = rgb("1c8c34");
    pair(c, 5, 4, green, "..#..", ".####", "#.#..", ".###.", "..#.#", "####.", "..#..");
    laugh(c, 25, 13, 9);
    // The banknote waves a little.
    double wave = Math.rint(swing(time, 0)) * EmojiCanvas.PIXEL * .5;
    Shape note = roundBox(15, 31, 33, 46, 1);
    moved(c, wave, 0, layer -> {
      part(layer, "0c4418", note, ramp("38a04c 5cc46c 90e498 c8f8c8"), (x, y) -> 2.8 - (y - 31) * .1);
      stamp(layer, 10, 17, green, ".##.", "#...", ".##.", "...#", ".##.");
    });
  }

  static void drool(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 7, true);
    cheeks(c, .5);
    laugh(c, 26, 12, 10);
    tear(c, drop(33, 30, 15), 33, 38);
  }

  // --- wild ---

  static void zany(EmojiCanvas c, double time) {
    head(c, YELLOW);
    stamp(c, 3, 4, EYE_EDGE, "..####..", ".#wwww#.", "#wwwwww#", "#wwwwww#", "#wwwwww#", "#wwwwww#", ".#wwww#.", "..####..");
    stamp(c, 14, 6, EYE_EDGE, WHITE_EYE);
    double angle = time * Math.TAU;
    int x = (int) Math.round(Math.cos(angle) * 1.5);
    int y = (int) Math.round(Math.sin(angle) * 1.5);
    stamp(c, 6 + x, 7 + y, DARK, "##", "##");
    stamp(c, 16 - (int) Math.round(x * .6), 8 - (int) Math.round(y * .6), DARK, "##", "##");
    laugh(c, 28, 11, 8);
    outlined(c, "b02038", layer -> fill(layer, roundBox(22, 30, 30.6, 43, 4.2), TONGUE, (px, py) -> 3.2 - (py - 30) * .14));
  }

  static void clown(EmojiCanvas c, double time) {
    int[] hair = ramp("a81430 d82840 f85058 ff9090");
    for (double x : new double[] {6, 41}) {
      part(c, "5c0818", ellipse(x, 17, 6.4, 7).and(ellipse(x + (x < 20 ? 1 : -1), 27, 5, 5)), hair, (px, py) -> 2.8 - (py - 10) * .1);
    }
    part(c, "a8a0a8", ellipse(MID, 25, 18.6, 19.4), ramp("d8ccd0 ece4e8 f8f4f6 ffffff"), (x, y) -> 3.4 - Math.hypot(x - 18, y - 14) * .06);
    int blue = rgb("3898f0");
    pair(c, 7, 6, blue, ".#.", "###", "###", "###", "###", ".#.");
    pair(c, 7, 8, DARK, "###", "###");
    part(c, "8c0c1c", ellipse(MID, 27, 5, 5), RED, (x, y) -> 5.4 - Math.hypot(x - 22, y - 24) * .4);
    Shape mouth = openMouth(32, 12, 8.4);
    outlined(c, "8c0c1c", layer -> {
      flat(layer, mouth, rgb("e83048"));
      fill(layer, within(openMouth(33.6, 8.6, 4.4), mouth), TEETH, (x, y) -> 2);
    });
  }

  static void melting(EmojiCanvas c, double time) {
    double sink = Math.rint(Math.max(0, swing(time, 0)) * 1.4) * EmojiCanvas.PIXEL * .5;
    Shape puddle = ellipse(MID, 42.6, 21.6, 4.6);
    Shape body = ellipse(MID, 23 + sink, 19.4, 19.4).and(roundBox(6, 26, 41, 43, 4)).and(puddle);
    part(c, YELLOW.outline(), body, YELLOW.tones(), (x, y) -> 5.7 - Math.hypot(x - MID, y - 12) * .15);
    moved(c, 0, sink, layer -> {
      pair(layer, 6, 7, DARK, OPEN);
      stamp(layer, 6, 14, DARK, "#..........", "##.......##", ".##.....##.", "..#######..");
    });
    glow(c, 14, 41, 8, 2, "ffffff", .5);
  }

  static void swear(EmojiCanvas c, double time) {
    int dark = rgb("4c080c");
    moved(c, Math.rint(swing(time * 2, .1)) * .7 * EmojiCanvas.PIXEL, 0, layer -> {
      head(layer, EmojiFaces.ANGRY, MID, 18.6);
      pair(layer, 4, 5, dark, "##....", ".###..", "...###");
      pair(layer, 6, 8, dark, "###", "###", ".#.");
      outlined(layer, "000000", bar -> flat(bar, roundBox(4, 28, 43, 38, 1), rgb("181820")));
      String[][] signs = {{"#.#", "###", "#.#", "###"}, {".##", "#..", ".##", "##."}, {"#", "#", ".", "#"}, {"#.#", ".#.", "#.#", "..."}};
      int shift = (int) (time * 4);
      for (int i = 0; i < 5; i++) {
        stamp(layer, 3 + i * 4, 15, rgb(i % 2 == 0 ? "ffffff" : "ffd848"), signs[(i + shift) % signs.length]);
      }
    });
  }

  // --- unhappy ---

  static void pleading(EmojiCanvas c, double time) {
    head(c, YELLOW);
    pair(c, 4, 6, DARK, ".####.", "######", "######", "######", "######", ".####.");
    pair(c, 5, 7, WHITE, "##", "##");
    pair(c, 8, 10, rgb(swing(time, 0) > 0 ? "c4e4ff" : "8c6040"), "#");
    pair(c, 4, 3, DARK, "...##", ".##..");
    stamp(c, 9, 17, DARK, ".####.", "#....#");
    if (time > .4) {
      tear(c, drop(9, 24 + (time - .4) * 12, 7), 9, 28 + (time - .4) * 12);
    }
  }

  static void scream(EmojiCanvas c, double time) {
    head(c, new EmojiFaces.Skin("3c70b8", ramp("f0b030 ffcc44 ffdc58 ffe470 e0e8a0 a8d4e8 88c0f4 a8d8ff")), MID, 21);
    pair(c, 5, 5, EYE_EDGE, WHITE_EYE);
    pair(c, 7, 7, DARK, "##", "##");
    Shape mouth = ellipse(MID, 33.6, 5.4, 8.4);
    outlined(c, "5c1410", layer -> fill(layer, mouth, MOUTH, (x, y) -> (y - 25) * .14));
    for (boolean right : new boolean[] {false, true}) {
      Shape hand = roundBox(3, 26, 11, 46, 4).and(line(8, 28, 11, 21, 4.4));
      part(c, "b8700c", right ? (x, y) -> hand.contains(47 - x, y) : hand, HAND, (x, y) -> 5.8 - (y - 24) * .12);
    }
  }

  static void heat(EmojiCanvas c, double time) {
    head(c, EmojiFaces.ANGRY, MID, 21);
    int dark = rgb("5c080c");
    pair(c, 5, 8, dark, "#####", "..##.");
    laugh(c, 25, 11, 8.4);
    outlined(c, "8c1020", layer -> fill(layer, roundBox(18.6, 29, 28.4, 43, 4.6), TONGUE, (x, y) -> 3.4 - (y - 29) * .14));
    for (int i = 0; i < 2; i++) {
      double way = (time + i * .5) % 1;
      double x = i == 0 ? 7 : 40;
      tear(c, drop(x, 6 + way * 24, 8), x, 10 + way * 24);
    }
  }

  static void yawn(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 7, false);
    double wide = 5 + Math.max(0, swing(time, 0)) * 2.4;
    outlined(c, "8c4410", layer -> {
      Shape mouth = ellipse(MID, 33, wide, wide * 1.15);
      fill(layer, mouth, MOUTH, (x, y) -> (y - 26) * .16);
      fill(layer, within(ellipse(MID, 33 + wide, wide * .8, 3.4), mouth), TONGUE, (x, y) -> 2);
    });
    Shape hand = roundBox(28, 33, 42, 46, 4).and(line(31, 34, 27, 30, 4)).and(line(35, 34, 32, 28, 4));
    part(c, "b8700c", hand, HAND, (x, y) -> 6 - (y - 28) * .16);
  }

  static void happyTear(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 7);
    smile(c, 13, DARK);
    double way = time < .3 ? 0 : (time - .3) / .7;
    tear(c, drop(35, 23 + way * way * 14, 9), 35, 28 + way * way * 14);
  }

  // --- others ---

  static void alien(EmojiCanvas c, double time) {
    Shape skull = (x, y) -> {
      double part = (y - 3) / 42;
      return part >= 0 && part <= 1 && Math.abs(x - MID) <= 20 * Math.pow(Math.sin(Math.PI * Math.pow(part, .62)), .72);
    };
    part(c, "1c5c2c", skull, ramp("3c9c4c 58c064 78dc7c 9cf098 c4fcb8 ecffe0"), (x, y) -> 4.6 - Math.hypot(x - 17, y - 12) * .11);
    Shape eye = turned(ellipse(14.6, 25, 6, 8.4), 14.6, 25, -32);
    for (boolean right : new boolean[] {false, true}) {
      flat(c, right ? (x, y) -> eye.contains(47 - x, y) : eye, rgb("10141c"));
    }
    pair(c, 5, 10, rgb("8cb8ff"), "##", "#.");
    stamp(c, 9, 19, rgb("1c5c2c"), "#....#", ".####.");
  }

  static void poop(EmojiCanvas c, double time) {
    int[] brown = ramp("5c3014 7c4420 9c5c30 bc7c48 d8a070 f0c8a0");
    Shape pile = ellipse(MID, 38, 20, 7.6).and(ellipse(MID, 27.4, 15, 7.4)).and(ellipse(MID, 17.4, 9.6, 6.4)).and(polygon(17, 15, 24, 2, 30, 6, 31, 15));
    part(c, "341808", pile, brown, (x, y) -> 3.8 - (x - 10) * .05 - rest(y - 2, 10.4) * .14);
    pair(c, 6, 10, EYE_EDGE, ".###.", "#www#", "#www#", "#www#", ".###.");
    pair(c, 8, 12, DARK, "##", "##");
    laugh(c, 33, 8.6, 7);
  }
}
