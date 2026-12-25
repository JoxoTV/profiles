package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiPen.BONE;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.RED;
import static net.crossprofiles.art.EmojiPen.WATER;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.drop;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.glow;
import static net.crossprofiles.art.EmojiPen.heart;
import static net.crossprofiles.art.EmojiPen.moved;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.pair;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.rest;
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
  private static final int DARK = rgb("4c2408");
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
    glow(c, 8, 28, 5, 3.4, "ff5c48", strength);
    glow(c, 39, 28, 5, 3.4, "ff5c48", strength);
  }

  private static final String[] OPEN = {".#.", "###", "###", "###", ".#."};
  private static final String[] LAUGHING = {".###.", "##.##", "#...#"};
  private static final String[] SLEEPING = {"#...#", "##.##", ".###."};

  private static void eyes(EmojiCanvas c, int y) {
    pair(c, 6, y, DARK, OPEN);
  }

  /** Laughing eyes bow up, and sleeping eyes bow down. */
  private static void closedEyes(EmojiCanvas c, int y, boolean laughing) {
    pair(c, 5, y, DARK, laughing ? LAUGHING : SLEEPING);
  }

  private static Shape openMouth(double top, double half, double depth) {
    return (x, y) -> y >= top && y <= top + depth && Math.abs(x - MID) <= half * Math.sqrt(1 - Math.pow((y - top) / (depth + .6), 2));
  }

  /** Laughing mouth with teeth and a tongue. */
  private static void laugh(EmojiCanvas c, double top, double half, double depth) {
    Shape mouth = openMouth(top, half, depth);
    outlined(c, "8c4410", layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - top) / depth * 2);
      fill(layer, within(ellipse(MID, top + depth + 1.4, half * .66, depth * .56), mouth), TONGUE, (x, y) -> 3 - (y - top - depth * .5) * .4);
      fill(layer, within((x, y) -> y <= top + depth * .3, mouth), TEETH, (x, y) -> 2);
    });
  }

  private static void smile(EmojiCanvas c, int y, int color) {
    pair(c, 6, y, color, "#.....", "##....", ".##...", "..####");
  }

  private static void frown(EmojiCanvas c, int y, int color) {
    pair(c, 7, y, color, "..###", ".##..", "##...", "#....");
  }

  private static void tear(EmojiCanvas c, Shape shape, double x, double y) {
    outlined(c, "2c78d0", layer -> fill(layer, shape, WATER, (px, py) -> 3.4 - Math.hypot(px - x, py - y + 3) * .16));
  }

  // --- laughing ---

  static void happy(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 6);
    laugh(c, 26, 13.4, 12.4);
  }

  static void lol(EmojiCanvas c, double time) {
    double hop = Math.rint(swing(time * 2, .1)) * EmojiCanvas.PIXEL * .5;
    head(c, YELLOW);
    closedEyes(c, 7, true);
    laugh(c, 24, 13.6, 14);
    for (int side = 0; side < 2; side++) {
      double x = side == 0 ? 6 : 41;
      double y = 27 + (side == 0 ? hop : -hop) * 2;
      tear(c, turned(drop(x, y - 7, 14), x, y, side == 0 ? 42 : -42), x, y);
    }
  }

  static void grin(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 7, true);
    Shape mouth = openMouth(26, 13.6, 11.6);
    outlined(c, "8c4410", layer -> {
      fill(layer, mouth, TEETH, (x, y) -> 1.9);
      flat(layer, within((x, y) -> Math.abs(y - 31.5) < 1 || Math.abs(rest(x - 1.5, 6) - 3) < 1, mouth), rgb("bcc0d4"));
    });
  }

  static void sweat(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 7, true);
    laugh(c, 26, 12.8, 12);
    tear(c, turned(drop(38.6, 2, 15), 38.6, 9, -14), 38.6, 11);
  }

  static void blush(EmojiCanvas c, double time) {
    head(c, YELLOW);
    cheeks(c, 1);
    closedEyes(c, 8, true);
    smile(c, 13, DARK);
  }

  static void wink(EmojiCanvas c, double time) {
    head(c, YELLOW);
    if (time < .25) {
      eyes(c, 6);
    } else {
      stamp(c, 6, 6, DARK, OPEN);
      stamp(c, 14, 7, DARK, LAUGHING);
      stamp(c, 14, 4, DARK, "####");
    }
    smile(c, 13, DARK);
  }

  static void tongue(EmojiCanvas c, double time) {
    head(c, YELLOW);
    stamp(c, 6, 6, DARK, OPEN);
    stamp(c, 14, 7, DARK, LAUGHING);
    laugh(c, 26, 12.6, 8);
    outlined(c, "b02038", layer -> fill(layer, roundBox(19, 28, 28.6, 42, 4.6), TONGUE, (x, y) -> 3.2 - (y - 28) * .14));
    stamp(c, 12, 15, rgb("d83048"), "#", "#", "#");
  }

  static void cool(EmojiCanvas c, double time) {
    head(c, YELLOW);
    int black = rgb("14141c");
    pair(c, 2, 6, black, "##########", ".#########", ".########.", ".########.", "..######..", "...####...");
    pair(c, 4, 7, rgb("4c5068"), "####");
    // Light runs over the glasses.
    int shine = (int) (time * 8) * 4 - 6;
    for (int y = 7; y < 12; y++) {
      for (int x = shine - y + 7; x < shine - y + 10; x++) {
        boolean glass = x > 3 && x < 11 && y < 10 + Math.min(x - 3, 11 - x) || x > 12 && x < 20 && y < 10 + Math.min(x - 12, 20 - x);
        if (glass && x != shine - y + 8) {
          c.pixel(x, y, rgb("b8d8ff"));
        }
      }
    }
    stamp(c, 8, 15, DARK, "........##", "##.....##.", ".#######..");
  }

  // --- in love ---

  private static void redHeart(EmojiCanvas c, double x, double y, double size) {
    outlined(c, "a81428", layer -> fill(layer, heart(x, y, size), RED, (px, py) -> 4.2 - (py - y) * 1.6 / size - (px - x) * .8 / size));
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
    cheeks(c, .6);
    stamp(c, 6, 6, DARK, OPEN);
    stamp(c, 14, 7, DARK, LAUGHING);
    stamp(c, 10, 14, DARK, "##.", "..#", "##.", "..#", "##.");
    // The heart leaves the mouth and grows on its way.
    double way = time < .15 ? 0 : (time - .15) / .85;
    if (way > 0) {
      redHeart(c, 30 + way * 8 + swing(way, 0) * 1.6, 32 - way * 18, 3.4 + way * 4.6);
    }
  }

  static void starEyes(EmojiCanvas c, double time) {
    head(c, YELLOW);
    boolean big = swing(time * 2, 0) > .3;
    outlined(c, "a83c04", layer -> {
      pair(layer, 3, 5, rgb("ffa020"), "...#...", "..###..", "#######", ".#####.", ".#####.", "##...##");
      pair(layer, 4, 6, rgb(big ? "fff4b0" : "ffd848"), "..#...", "..###.", "..#...");
    });
    laugh(c, 26, 12.6, 12.4);
    if (big) {
      twinkle(c, 4, 6, 2);
      twinkle(c, 42, 8, 2);
    }
  }

  // --- thinking and tired ---

  static void thinking(EmojiCanvas c, double time) {
    head(c, YELLOW);
    pair(c, 6, 8, DARK, OPEN);
    stamp(c, 5, 5, DARK, ".####", "#....");
    stamp(c, 14, 3, DARK, ".####", "#....");
    stamp(c, 10, 15, DARK, "....###", "####...");
    Shape hand = roundBox(5, 34, 23, 46, 3).and(line(8, 28, 9, 38, 5)).and(line(11, 35, 26, 35, 3.6));
    part(c, "8c4c08", hand, YELLOW.tones, (x, y) -> 5.8 - (y - 28) * .2);
    stamp(c, 7, 19, rgb("c87808"), "#####", ".....", ".####");
  }

  static void sleep(EmojiCanvas c, double time) {
    head(c, YELLOW);
    closedEyes(c, 10, false);
    double breath = 3.4 + swing(time, 0) * 1.2;
    outlined(c, "8c4410", layer -> fill(layer, ellipse(MID, 34, breath, breath), MOUTH, (x, y) -> 1));
    for (int i = 0; i < 2; i++) {
      double way = (time + i * .5) % 1;
      boolean big = way > .45;
      int x = 13 + (int) (way * 5);
      int y = 7 - (int) (way * 6);
      outlined(c, "2860b8", layer -> stamp(layer, x, y, rgb("9cd8ff"), big ? new String[] {"#####", "...#.", "..#..", ".#...", "#####"} : new String[] {"###", ".#.", "###"}));
    }
  }

  static void wow(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 7);
    pair(c, 5, 3, DARK, ".###", "#...");
    Shape mouth = ellipse(MID, 34.2, 5.8, 6.8);
    outlined(c, "8c4410", layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - 27) * .16);
      fill(layer, within(ellipse(MID, 40, 4.6, 3.6), mouth), TONGUE, (x, y) -> 2);
    });
  }

  // --- unhappy ---

  private static void sadBrows(EmojiCanvas c, int y) {
    pair(c, 4, y, DARK, "...##", ".##..", "#....");
  }

  static void sad(EmojiCanvas c, double time) {
    head(c, YELLOW);
    eyes(c, 8);
    sadBrows(c, 4);
    frown(c, 15, DARK);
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
      outlined(c, "3c8ce0", layer -> {
        fill(layer, stream, WATER, (px, py) -> 2.8);
        // Bright waves run down.
        layer.tint(WHITE, (px, py) -> rest((py - Math.abs(px - x) * .6) / 8 - time, 1) < .3 ? 1 : 0);
      });
    }
    closedEyes(c, 8, false);
    sadBrows(c, 4);
    Shape mouth = (x, y) -> openMouth(26, 7, 10.6).contains(x, 63.6 - y);
    outlined(c, "8c4410", layer -> {
      fill(layer, mouth, MOUTH, (x, y) -> (y - 27) * .16);
      fill(layer, within(ellipse(MID, 38.4, 5, 3.4), mouth), TONGUE, (x, y) -> 2);
    });
  }

  static void angry(EmojiCanvas c, double time) {
    int dark = rgb("4c080c");
    moved(c, Math.rint(swing(time * 2, .1)) * .7 * EmojiCanvas.PIXEL, 0, layer -> {
      head(layer, ANGRY, MID, 20);
      pair(layer, 4, 6, dark, "##....", ".###..", "...###");
      pair(layer, 6, 9, dark, "###", "###", ".#.");
      frown(layer, 15, dark);
    });
  }

  static void sick(EmojiCanvas c, double time) {
    head(c, SICK);
    glow(c, 8, 29, 6, 4.4, "3c8020", .7);
    glow(c, 39, 29, 6, 4.4, "3c8020", .7);
    int dark = rgb("2c4c10");
    pair(c, 5, 6, dark, "##...", ".####", ".###.", ".###.", "..#..");
    stamp(c, 6, 16, dark, ".##...##...#", "#..#.#..#.#.", "....#....#..");
  }

  static void cold(EmojiCanvas c, double time) {
    int dark = rgb("143c70");
    moved(c, swing(time * 4, .06) > 0 ? EmojiCanvas.PIXEL / 2 : -EmojiCanvas.PIXEL / 2, 0, layer -> {
      head(layer, COLD, MID, 20);
      cheeks(layer, .8);
      pair(layer, 6, 7, dark, OPEN);
      pair(layer, 4, 3, dark, "...##", ".##..", "#....");
      outlined(layer, "143c70", teeth -> pair(teeth, 7, 14, rgb("9cb0d0"), "w#w#w", "#####", "w#w#w"));
      outlined(layer, "2c78c8", ice -> stamp(ice, 6, 19, rgb("a8e0ff"), "w#..w#..w#", "w#..#...w#", "#.......w.", "........#."));
    });
  }

  // --- wild ---

  static void partyFace(EmojiCanvas c, double time) {
    head(c, YELLOW, 26.4, 19.6);
    closedEyes(c, 10, true);
    Shape hat = polygon(15.6, 1.4, 31, 10.4, 9, 17.4);
    part(c, "7030a0", hat, ramp("8c40c0 a858dc c078f0 d8a0ff"), (x, y) -> 3 - (x - 11) * .12);
    flat(c, within((x, y) -> rest(y * 1.1 - x * .36, 6.4) < 2.4, hat), rgb("ffd848"));
    fill(c, ellipse(15.4, 2.6, 2.7, 2.7), RED, (x, y) -> 5 - (y - 1) * .5);
    // The blower rolls out and back in.
    double length = 6 + Math.max(0, swing(time, 0)) * 11;
    Shape blower = line(26, 36, 26 + length, 35, 4.2).and(ellipse(26 + length, 33.8, 3.5, 3.5));
    outlined(c, "1c6cb0", layer -> {
      fill(layer, blower, ramp("2c98e0 58c0ff a0e4ff"), (x, y) -> 1.6);
      flat(layer, within((x, y) -> rest(x, 5) < 2, blower), rgb("ff5c70"));
    });
    fill(c, ellipse(24, 36.2, 2.7, 2.4), MOUTH, (x, y) -> 1);
    String[] colors = {"ff4c5c", "40b8ff", "5cd860", "ff9c2c", "c070f0"};
    for (int i = 0; i < 9; i++) {
      double way = (time + i * .37) % 1;
      double x = rest(i * 13 + 34, 46) + swing(way, 0) * 1.5;
      c.dot(x, way * 46, rgb(colors[i % colors.length]));
    }
  }

  static void mindBlown(EmojiCanvas c, double time) {
    double push = .88 + Math.max(0, swing(time, 0)) * .12;
    Shape cloud = ellipse(MID, 9, 11 * push, 7 * push).and(ellipse(MID - 9.6 * push, 12, 7 * push, 5.4 * push)).and(ellipse(MID + 9.6 * push, 12, 7 * push, 5.4 * push))
        .and(roundBox(MID - 6, 10, MID + 6, 27, 2));
    part(c, "d05010", cloud, ramp("f07018 fc9028 ffb040 ffcc60 ffe490 fff6cc"), (x, y) -> 4.8 - Math.hypot(x - MID, y - 7) * .22);
    Shape rest = ellipse(MID, 25.6, 20.6, 20.6).without((x, y) -> y < 20 + Math.abs(rest(x + 1.5, 7) - 3.5));
    part(c, YELLOW.outline, rest, YELLOW.tones, (x, y) -> 5.4 - (y - 18) * .15);
    pair(c, 4, 12, rgb("8c4410"), ".####.", "#wwww#", "#wwww#", "#w##w#", "#wwww#", ".####.");
    pair(c, 6, 14, DARK, "##", "##");
    outlined(c, "8c4410", layer -> fill(layer, ellipse(MID, 40, 3.6, 3.2), MOUTH, (x, y) -> 1));
    for (int i = 0; i < 7; i++) {
      double way = (time + i / 7.0) % 1;
      double angle = Math.toRadians(-172 + i * 27);
      c.dot(MID + Math.cos(angle) * (10 + way * 13), 13 + Math.sin(angle) * (8 + way * 8) + way * way * 5, rgb(i % 2 == 0 ? "ffc838" : "ff7c28"));
    }
  }

  /** Eyes with a spiral. It turns by a quarter four times. */
  private static final String[] SPIRAL = {".#####.", "#.....#", "#.###.#", "#.#.#.#", "#.#..#.", "#..##..", ".#....."};

  static void dizzy(EmojiCanvas c, double time) {
    head(c, YELLOW);
    int quarters = (int) (time * 4);
    for (int y = 0; y < 7; y++) {
      for (int x = 0; x < 7; x++) {
        int fromX = quarters == 0 ? x : quarters == 1 ? y : quarters == 2 ? 6 - x : 6 - y;
        int fromY = quarters == 0 ? y : quarters == 1 ? 6 - x : quarters == 2 ? 6 - y : x;
        if (SPIRAL[fromY].charAt(fromX) == '#') {
          c.pixel(3 + x, 6 + y, DARK);
          c.pixel(14 + x, 6 + y, DARK);
        }
      }
    }
    stamp(c, 6, 16, DARK, ".##...##...#", "#..#.#..#.#.", "....#....#..");
    for (int i = 0; i < 3; i++) {
      double angle = (time + i / 3.0) * Math.TAU;
      twinkle(c, MID + Math.cos(angle) * 19, 5 + Math.sin(angle) * 3, 2);
    }
  }

  // --- others ---

  static void devil(EmojiCanvas c, double time) {
    outlined(c, "34106c", layer -> {
      pair(layer, 1, 1, DEVIL.tones[4], "#.....", "##....", "###...", "#####.", ".#####", "..####");
      pair(layer, 1, 1, DEVIL.tones[6], "#", "#", "#", "##");
    });
    head(c, DEVIL, 26, 19.8);
    int dark = rgb("280858");
    pair(c, 4, 8, dark, "##....", ".###..", "...###");
    pair(c, 6, 11, dark, "###", "###", ".#.");
    smile(c, 15, dark);
    stamp(c, 8, 17, dark, "w......w");
  }

  static void robot(EmojiCanvas c, double time) {
    int[] steel = ramp("788098 9098b0 a8b0c8 c0c8dc d4dcec e4eaf6 f2f6fc ffffff");
    String outline = "5c6480";
    part(c, outline, roundBox(22, 5, 25, 13, 0), steel, (x, y) -> 3);
    part(c, "a81428", ellipse(MID, 4.6, 3.4, 3.4), RED, (x, y) -> 5 - (y - 2) * .5);
    part(c, "a81428", roundBox(1.4, 21, 46, 32, 3), RED, (x, y) -> 4.4 - (y - 21) * .14);
    part(c, outline, roundBox(5, 11, 42, 44.6, 8), steel, (x, y) -> 6.4 - (y - 11) * .11);
    outlined(c, "3c4460", layer -> {
      pair(layer, 5, 9, rgb("38b0ff"), "#####", "#####", "#####", "#####");
      pair(layer, 6, 9, rgb("a8e4ff"), "###", "###");
      stamp(layer, 6, 9, WHITE, "##");
      stamp(layer, 14, 9, WHITE, "##");
    });
    outlined(c, "3c4460", layer -> pair(layer, 6, 17, rgb("788098"), "w#w#ww", "w#w#ww", "w#w#ww"));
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
    stamp(c, 8, 5, rgb("c86810"), "#..##..#", "#..##..#", "...##...");
    pair(c, 6, 10, DARK, "###", "###", "###", ".#.");
    pair(c, 7, 10, WHITE, "#");
    fill(c, ellipse(MID, 35, 7.4, 4.4), ramp("ffe8c0 fff8ec ffffff"), (x, y) -> 1.4);
    pair(c, 10, 15, rgb("f06078"), "##");
    pair(c, 8, 16, DARK, "...#", "#..#", ".##.");
    pair(c, 0, 14, rgb("fff8ec"), "##...", "..##.", ".....", "..##.", "##...");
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
      pair(layer, 7, 7, dark, "###", "###", "###", "###", ".#.");
      stamp(layer, 7, 7, WHITE, "#.......#");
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
