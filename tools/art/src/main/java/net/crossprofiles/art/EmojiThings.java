package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiPen.GOLD;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.RED;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.arc;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.glow;
import static net.crossprofiles.art.EmojiPen.heart;
import static net.crossprofiles.art.EmojiPen.moved;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.rest;
import static net.crossprofiles.art.EmojiPen.stamp;
import static net.crossprofiles.art.EmojiPen.star;
import static net.crossprofiles.art.EmojiPen.scaled;
import static net.crossprofiles.art.EmojiPen.swing;
import static net.crossprofiles.art.EmojiPen.turned;
import static net.crossprofiles.art.EmojiPen.twinkle;
import static net.crossprofiles.art.EmojiPen.within;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;


/** Emojis without a face. */
final class EmojiThings {

  private static final int[] SKIN = ramp("d07c0c e89818 f8ae24 ffc234 ffd048 ffdc60 ffe884 fff4b4");
  private static final int[] SLEEVE = ramp("14286c 1c3c90 2854b8 3c74e0 5c98f8 8cbcff");
  private static final String[] CONFETTI = {"ff4c5c", "40c8ff", "ffd040", "68e060", "ff8c3c", "d070f0"};

  private EmojiThings() {
  }

  // --- hearts ---

  static void heartBeat(EmojiCanvas c, double time) {
    // Two quick beats and a pause.
    double beat = Math.max(0, Math.sin(time * Math.TAU * 2)) * (time < .5 ? 1.8 : 0);
    double size = 20 + beat;
    part(c, "98101c", heart(MID, 24, size), RED, (x, y) -> 5 - (x - 8) * .06 - (y - 6) * .07);
    Shape streak = line(MID - size * .74, 20, MID - size * .68, 14, 3.4).and(line(MID - size * .68, 14, MID - size * .42, 9.4, 3.4));
    fill(c, streak, ramp("ffd4da ffffff"), (x, y) -> 1.6);
    flat(c, ellipse(MID - size * .7, 26, 1.8, 1.8), rgb("ffd4da"));
  }

  static void brokenHeart(EmojiCanvas c, double time) {
    Shape heart = heart(MID, 24, 15.4);
    Shape left = (x, y) -> {
      int row = (int) Math.floor(y / 7);
      double zigzag = MID + (row % 2 == 0 ? -3 + y % 7 : 3 - y % 7 + 1);
      return x < zigzag;
    };
    int[] tones = ramp("380414 5c0820 840c30 ac1c40 d03858 e85c78 f88ca0 ffb8c4");
    moved(c, -3, 0, layer -> part(layer, "780c28", turned(within(heart, left), MID, 44, -5), tones, (x, y) -> 5 - (x - 8) * .06 - (y - 6) * .07));
    moved(c, 3, 1, layer -> part(layer, "780c28", turned(heart.without(left), MID, 44, 5), tones, (x, y) -> 4.6 - (x - 8) * .05 - (y - 6) * .07));
    fill(c, line(8, 20, 9, 15, 3).and(line(9, 15, 12.4, 12.4, 3)), ramp("ffb8c4 ffe4e8"), (x, y) -> 1.4);
  }

  // --- light ---

  static void flame(EmojiCanvas c, double time) {
    double lean = swing(time, 0) * 2.4;
    Shape tongue = (x, y) -> y >= 2 && y <= 31
        && Math.abs(x - MID - Math.sin((31 - y) / 9 + time * Math.TAU) * 3.4 * (31 - y) / 29 - lean * (31 - y) / 29) <= 15 * Math.pow((y - 2) / 29, .95) + .8;
    double left = 14 + swing(time, .3) * 3;
    double right = 19 + swing(time, .7) * 3;
    Shape fire = tongue.and(ellipse(MID, 31.4, 16.4, 13.6)).and(Shape.cone(9.4, left, 31, 5)).and(Shape.cone(38, right, 33, 4));
    part(c, "d04010", fire, ramp("8e1c0c b02812 cc3a18 e65420 f87028 ff8c38 ffa850 ffc878"), (x, y) -> 5.6 - y / 11.0 + (22 - x) * .04);
    double inner = 17 + swing(time, .5) * 2;
    fill(c, within(Shape.cone(24, inner, 33, 10).and(ellipse(24, 34.4, 10.4, 9.4)), fire), ramp("f08820 f89824 fcac2c ffc03c ffd450 ffe470"), (x, y) -> (y - 14) / 6.0);
    double core = 27 + swing(time, .8) * 1.6;
    fill(c, Shape.cone(24, core, 37, 5.4).and(ellipse(24, 38, 5.6, 5.4)), ramp("ffe470 fff0a0 fffad8 ffffff"), (x, y) -> (y - 25) / 4.6);
    for (int i = 0; i < 3; i++) {
      double way = (time + i / 3.0) % 1;
      int x = new int[] {12, 34, 40}[i] + (int) Math.round(swing(way, 0) * 1.4);
      c.dot(x, 16 - (int) (way * 14), rgb(way < .5 ? "ffd860" : "ff8c30"));
    }
  }

  static void starShine(EmojiCanvas c, double time) {
    Shape star = star(MID, 25.4, 22.5, 10.6);
    part(c, "d08a10", star, GOLD, (x, y) -> 6.4 - (x + y - 24) * .07);
    // Edges run from the middle to every tip.
    for (int i = 0; i < 5; i++) {
      double angle = Math.PI * 2 * i / 5;
      flat(c, within(line(MID, 25.4, MID + Math.sin(angle) * 17, 25.4 - Math.cos(angle) * 17, 1), star), GOLD[7]);
    }
    double shine = -12 + time * 100;
    flat(c, within((x, y) -> Math.abs(x + y * .7 - shine) < 2.4, star), GOLD[8]);
    twinkle(c, 8, 9, 1 + 3 * Math.max(0, swing(time, .1)));
    twinkle(c, 41, 39, 1 + 3 * Math.max(0, swing(time, .6)));
  }

  static void lightning(EmojiCanvas c, double time) {
    boolean flash = time > .6 && time < .8;
    Shape bolt = polygon(28, 1, 9, 26, 21, 26, 16, 47, 39, 18, 26, 18, 34, 1);
    part(c, "d8860c", bolt, flash ? ramp("ffe470 fff0a0 fffad8 ffffff") : ramp("d07c0c f0a010 fcc020 ffd83c ffea68 fff6a8 ffffff"),
        (x, y) -> flash ? 2.6 : 4.6 - (x - 10) * .07 - y * .02);
    if (time > .5) {
      twinkle(c, 7, 12, flash ? 4 : 2);
      twinkle(c, 41, 34, flash ? 4 : 2);
    }
  }

  // --- hands ---

  static void thumbUp(EmojiCanvas c, double time) {
    String outline = "b8700c";
    part(c, outline, line(25.4, 7, 21, 23, 8.6).and(roundBox(15, 20, 28, 42, 4)), SKIN, (x, y) -> 6.4 - y / 13.0);
    for (int i = 0; i < 4; i++) {
      double top = 19 + i * 6;
      double right = i == 1 ? 43 : i == 3 ? 38 : 41.4;
      part(c, outline, roundBox(23, top, right, top + 6.4, 3), SKIN, (x, y) -> 6 - (y - top) * .4);
    }
    fill(c, line(24.6, 7.6, 23.4, 12, 2.4), ramp("ffe470 fff8c8"), (x, y) -> 1.6);
    part(c, "0a1440", roundBox(3, 20, 13, 45, 2), SLEEVE, (x, y) -> 4.2 - (y - 20) / 11.0);
    flat(c, ellipse(8, 39, 1.8, 1.8), GOLD[6]);
  }

  static void thumbDown(EmojiCanvas c, double time) {
    EmojiCanvas up = new EmojiCanvas();
    thumbUp(up, time);
    c.over(up.upsideDown());
  }

  static void wave(EmojiCanvas c, double time) {
    // One pixel to the right, so the outline of the hand has room on both sides.
    moved(c, EmojiCanvas.PIXEL, 0, layer -> hand(layer, time));
  }

  private static void hand(EmojiCanvas c, double time) {
    double angle = swing(time, 0) * 9;
    String outline = "b8700c";
    double[][] fingers = {{14, 24, 9, 12}, {19, 22, 17, 7}, {25, 22, 25.4, 7}, {30.4, 24, 33, 11}};
    for (double[] finger : fingers) {
      part(c, outline, turned(line(finger[0], finger[1], finger[2], finger[3], 6.2), MID, 46, angle), SKIN, (x, y) -> 6.6 - y * .06);
    }
    part(c, outline, turned(line(30, 36, 38.6, 27, 6.4), MID, 46, angle), SKIN, (x, y) -> 5.4);
    Shape palm = turned(roundBox(11, 20, 33.6, 43, 8), MID, 46, angle);
    outlined(c, outline, layer -> fill(layer, within(palm, (x, y) -> y > 27), SKIN, (x, y) -> 6 - (y - 18) * .1));
    fill(c, palm, SKIN, (x, y) -> 6 - (y - 18) * .1);
    flat(c, turned(line(16, 31, 27, 29, 1.2).and(line(17, 36, 24, 35.4, 1.2)), MID, 46, angle), SKIN[1]);
  }

  // --- party and prizes ---

  static void party(EmojiCanvas c, double time) {
    Shape cone = polygon(2, 46, 13, 17, 31, 35);
    part(c, "6c2490", cone, ramp("6c2490 8834ac a84cd0 c468ec dc90fc f0bcff"), (x, y) -> 4 - (x + y - 44) * .12);
    flat(c, within((x, y) -> rest(x - y + 48, 13) < 5, cone), rgb("ffd040"));
    flat(c, within((x, y) -> rest(x - y + 48, 13) < 5 && x + y < 45, cone), rgb("fff0a0"));
    part(c, "6c2490", turned(ellipse(22, 26, 13.4, 4), 22, 26, 45), ramp("3c1054 54187c 6c2490"), (x, y) -> 1.4);
    // Every piece flies out of the cone in its own direction.
    for (int i = 0; i < 16; i++) {
      double way = (time + i * .37) % 1;
      double angle = Math.toRadians(-100 + i * 7.4);
      double distance = 6 + way * (20 + i % 4 * 4);
      int x = (int) Math.round(24 + Math.cos(angle) * distance);
      int y = (int) Math.round(24 + Math.sin(angle) * distance + way * way * 9);
      boolean flat = (int) (way * 6 + i) % 2 == 0;
      c.rect(x, y, flat ? 4 : 2, flat ? 2 : 4, rgb(CONFETTI[i % CONFETTI.length]));
    }
  }

  static void crown(EmojiCanvas c, double time) {
    String outline = "b8700c";
    fill(c, ellipse(MID, 38, 19, 3), ramp("5c0416 840c20"), (x, y) -> 1);
    Shape crown = polygon(3, 14, 13, 25, 23.8, 7, 34.6, 25, 45, 14, 41, 42, 7, 42);
    part(c, outline, crown, GOLD, (x, y) -> 7 - (y - 8) * .1 - (x - MID) * .03);
    outlined(c, outline, layer -> fill(layer, roundBox(6, 35, 41, 42, 1), GOLD, (x, y) -> 6 - (y - 35) * .4));
    for (double[] ball : new double[][] {{23.8, 6}, {4, 13}, {43.4, 13}}) {
      part(c, outline, ellipse(ball[0], ball[1], 2.8, 2.8), GOLD, (x, y) -> 7 - (y - ball[1]) * .6);
    }
    outlined(c, "8c0c1c", layer -> fill(layer, polygon(23.8, 18, 29, 25, 23.8, 32, 18.6, 25), RED, (x, y) -> 5 - (x + y - 45) * .2));
    c.rect(22, 21, 2, 2, WHITE);
    stamp(c, 5, 19, rgb("3c98f8"), "#...........#");
    stamp(c, 8, 19, rgb("38c868"), "#.....#");
  }

  static void trophy(EmojiCanvas c, double time) {
    String outline = "a8640c";
    Shape handles = ellipse(10, 14, 8.4, 8.4).without(ellipse(10, 14, 4.4, 4.6)).and(ellipse(37, 14, 8.4, 8.4).without(ellipse(37, 14, 4.4, 4.6)));
    part(c, outline, handles, GOLD, (x, y) -> 5.4 - (y - 6) * .2);
    part(c, outline, roundBox(20.4, 27, 26.6, 38, 0), GOLD, (x, y) -> 5.6 - (x - 20) * .5);
    part(c, outline, ellipse(MID, 31, 5, 2.4), GOLD, (x, y) -> 6 - (x - 19) * .3);
    Shape cup = (x, y) -> y >= 3 && y <= 29 && Math.abs(x - MID) <= (y < 14 ? 13.2 : 13.2 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 14) / 15.4, 2))));
    part(c, outline, cup, GOLD, (x, y) -> 7 - (y - 4) / 8.0 - Math.abs(x - 18) * .14);
    fill(c, roundBox(11, 3, 36, 5, .6), GOLD, (x, y) -> 7.4);
    part(c, "382040", roundBox(11, 37, 36, 45, 2), ramp("241428 382040 503058 6c4a74 8c6898"), (x, y) -> 3.6 - (y - 37) * .3);
    fill(c, roundBox(17, 39, 30, 42, .6), GOLD, (x, y) -> 5);
    fill(c, star(MID, 14.4, 7, 3.2), ramp("fffde4 ffffff"), (x, y) -> 1);
    flat(c, line(14.4, 8, 14.8, 16, 1.8), GOLD[8]);
  }

  static void diamond(EmojiCanvas c, double time) {
    Shape gem = polygon(12, 5, 36, 5, 46, 18, 24, 45, 2, 18);
    int[] tones = ramp("0868a0 1088c0 1ca8dc 3cc4f0 70dcfc a4f0ff d4faff ffffff");
    part(c, "1878b0", gem, tones, (x, y) -> {
      // Every facet has its own light.
      double off = x - MID;
      if (y < 18) {
        double slant = (y - 5) / 13.0;
        return off < -12 + slant * 2 ? 4.4 : off < -5 - slant * 5 ? 5.6 : off < 5 + slant * 5 ? 6.4 : off < 13 ? 4.8 : 3.6;
      }
      double part = off / Math.max(1, (45 - y) * .82);
      return part < -.5 ? 4.6 : part < 0 ? 5.4 : part < .5 ? 3.4 : 2;
    });
    flat(c, within(line(2, 18, 46, 18, 1.2).and(line(12, 18, 24, 45, .9)).and(line(35, 18, 24, 45, .9)).and(line(12, 5, 13, 18, .9)).and(line(35, 5, 34, 18, .9)), gem), tones[6]);
    double shine = -10 + time * 90;
    flat(c, within((x, y) -> Math.abs(x + y * .6 - shine) < 2.2, gem), WHITE);
    twinkle(c, 9, 7, 1 + 3.4 * Math.max(0, swing(time, .05)));
    twinkle(c, 40, 33, 1 + 3.4 * Math.max(0, swing(time, .55)));
  }

  // --- swords ---

  static void swords(EmojiCanvas c, double time) {
    // The swords move apart and strike against each other, which sprays sparks.
    int apart = time < .13 ? 0 : time < .4 ? 1 : 0;
    sword(c, true, apart);
    sword(c, false, apart);
    if (time > .45) {
      double way = (time - .45) / .55;
      twinkle(c, MID, 21, 4 * (1 - way));
      for (int i = 0; i < 7; i++) {
        double angle = Math.toRadians(-170 + i * 27);
        c.dot(MID + Math.cos(angle) * (6 + way * 14), 20 + Math.sin(angle) * (6 + way * 12) + way * way * 6, rgb(i % 2 == 0 ? "fff0a0" : "ffb040"));
      }
    }
  }

  /** One sword from the lower corner to the opposite upper corner. It follows the diagonal, so its edges are clean. */
  private static void sword(EmojiCanvas c, boolean mirrored, int apart) {
    int[] steel = ramp("6c7c9c 98a8c4 c4d0e4 e8f0fa ffffff");
    outlined(c, "2c3450", layer -> {
      for (int i = 0; i < EmojiCanvas.PIXELS * EmojiCanvas.PIXELS; i++) {
        int x = i % EmojiCanvas.PIXELS;
        int up = EmojiCanvas.PIXELS - 1 - i / EmojiCanvas.PIXELS;
        int along = x + up;
        int across = x - up;
        int side = Math.abs(across);
        int color = -1;
        if (along >= 17 && along <= 42 && side <= Math.min(2, 42 - along)) {
          color = steel[across < -1 ? 4 : across < 0 ? 3 : across == 0 ? 1 : across == 1 ? 2 : 0];
        } else if (along >= 14 && along <= 16 && side <= 8) {
          color = GOLD[along == 16 ? 7 : side > 6 ? 6 : along == 15 ? 5 : 3];
        } else if (along >= 9 && along <= 13 && side <= 1) {
          color = rgb(along / 2 % 2 == 0 ? "8c4c1c" : "b87838");
        } else if (along >= 5 && along <= 8 && side <= 2) {
          color = GOLD[along > 6 ? 6 : 4];
        }
        if (color >= 0) {
          int column = x - apart;
          layer.pixel(mirrored ? EmojiCanvas.PIXELS - 1 - column : column, i / EmojiCanvas.PIXELS, color);
        }
      }
    });
  }

  // --- others ---

  static void blossom(EmojiCanvas c, double time) {
    for (int i = 0; i < 5; i++) {
      double angle = Math.toRadians(i * 72);
      double cx = MID + Math.sin(angle) * 12.6;
      double cy = 24.6 - Math.cos(angle) * 12.6;
      Shape notch = ellipse(MID + Math.sin(angle) * 23, 24.6 - Math.cos(angle) * 23, 2.8, 2.8);
      part(c, "d8608c", ellipse(cx, cy, 9.6, 9.6).without(notch), ramp("c84878 dc6890 ec88a8 f8a8c0 fcc4d4 ffdce6 fff0f4"),
          (x, y) -> 1 + Math.hypot(x - MID, y - 24.6) * .24);
    }
    for (int i = 0; i < 10; i++) {
      double angle = Math.toRadians(i * 36 + 18);
      double far = i % 2 == 0 ? 10 : 7.6;
      flat(c, line(MID, 24.6, MID + Math.sin(angle) * far, 24.6 - Math.cos(angle) * far, 1), rgb("c84878"));
      flat(c, ellipse(MID + Math.sin(angle) * far, 24.6 - Math.cos(angle) * far, 1.3, 1.3), rgb("ffd84c"));
    }
    part(c, "c84878", ellipse(MID, 24.6, 3.6, 3.6), GOLD, (x, y) -> 6 - (y - 21) * .3);
  }

  static void music(EmojiCanvas c, double time) {
    int[] violet = ramp("38107c 5420ac 7038d8 9058f4 b484ff d8b8ff f0e4ff");
    moved(c, 0, swing(time, 0) * 1.6, layer -> {
      Shape pair = roundBox(14, 8, 17, 36, 0).and(roundBox(35, 4, 38, 32, 0)).and(polygon(14, 8, 38, 3, 38, 11, 14, 16))
          .and(turned(ellipse(11, 37, 6.4, 4.8), 11, 37, -20)).and(turned(ellipse(32, 33, 6.4, 4.8), 32, 33, -20));
      part(layer, "4c1ca0", pair, violet, (x, y) -> 5 - y * .06);
    });
    for (int i = 0; i < 2; i++) {
      double way = (time + i * .5) % 1;
      int x = (i == 0 ? 3 : 42) + (int) Math.round(swing(way, 0) * 1.6);
      int y = 28 - (int) (way * 24);
      outlined(c, "1880c0", layer -> {
        layer.rect(x, y + 5, 3, 2, rgb("58d8ff"));
        layer.rect(x + 2, y, 1, 6, rgb("58d8ff"));
        layer.rect(x + 3, y, 1, 2, rgb("58d8ff"));
      });
    }
  }

  static void hundred(EmojiCanvas c, double time) {
    Shape one = line(7, 14, 11, 9, 4).and(line(11, 9, 8, 28, 4.4));
    Shape zeros = ring(22.6, 18).and(ring(37.6, 16));
    Shape lines = line(8, 38, 40, 33, 3.4).and(line(14, 44, 36, 40.4, 3));
    part(c, "a81020", one.and(zeros).and(lines), ramp("a80c1c c81c28 e4303c f8505c ff7c80 ffb0b0"), (x, y) -> 4 - (y - 8) * .06);
  }

  private static Shape ring(double cx, double cy) {
    return turned(ellipse(cx, cy, 6.8, 11).without(ellipse(cx, cy, 2.4, 6.6)), cx, cy, 10);
  }

  static void rocket(EmojiCanvas c, double time) {
    for (int i = 0; i < 5; i++) {
      double way = (time + i * .43) % 1;
      int x = (int) (44 - way * 50 + i * 9) % 48;
      int y = (int) (4 + way * 46 + i * 5) % 48;
      c.rect(x, y, 1, 1, rgb("c4ecff"));
      c.rect(x - 1, y + 1, 1, 1, rgb("6c9cd8"));
    }
    double jitter = swing(time * 4, .06) * .6;
    String outline = "5c6888";
    double fire = 41 + swing(time * 2, .1) * 3.4;
    turnedPart(c, "e05818", ellipse(MID, 35, 4.6, 5).and(polygon(MID - 4.6, 35, MID + 4.6, 35, MID, fire + 6)), ramp("f06c18 f89828 ffc440 ffec90"), (x, y) -> 2, jitter);
    Shape fins = polygon(MID - 5, 21, MID - 13, 34, MID - 4, 33).and(polygon(MID + 5, 21, MID + 13, 34, MID + 4, 33));
    turnedPart(c, outline, fins, RED, (x, y) -> 4, jitter);
    Shape body = (x, y) -> y >= -2 && y <= 33 && Math.abs(x - MID) <= 7.6 * Math.sqrt(Math.max(0, 1 - Math.pow((y - 20) / 22.6, 2)));
    turnedPart(c, outline, body, EmojiPen.BONE, (x, y) -> 5.4 - (y - 10) * .07, jitter);
    turnedPart(c, null, within(body, (x, y) -> y < 7), RED, (x, y) -> 5, jitter);
    turnedPart(c, outline, ellipse(MID, 15, 3.4, 3.4), ramp("1c60b8 3c98f8 a8dcff"), (x, y) -> 1.7, jitter);
  }

  /** Part of the rocket, which stands upright in its own drawing and flies to the upper right. */
  private static void turnedPart(EmojiCanvas c, String outline, Shape shape, int[] tones, EmojiPen.Light light, double jitter) {
    Shape turned = turned((x, y) -> shape.contains(x - jitter, y), MID, 23.5, 45);
    if (outline == null) {
      fill(c, turned, tones, light);
    } else {
      part(c, outline, turned, tones, light);
    }
  }

  static void sparkles(EmojiCanvas c, double time) {
    double[][] stars = {{19, 26, 18, 0}, {37, 11, 9.4, .35}, {38, 37, 8, .7}};
    for (double[] star : stars) {
      double size = star[2] * (.82 + .18 * swing(time, star[3]));
      Shape shape = (x, y) -> Math.sqrt(Math.abs(x - star[0])) + Math.sqrt(Math.abs(y - star[1])) <= Math.sqrt(size);
      Shape soft = shape.and(ellipse(star[0], star[1], size * .28, size * .28));
      part(c, "d88c10", soft, ramp("d88c10 f0ac24 ffcc40 ffe470 fff6b8 ffffff"), (x, y) -> 4.6 - Math.hypot(x - star[0], y - star[1]) * 2.6 / size);
    }
  }

  static void bomb(EmojiCanvas c, double time) {
    int[] iron = ramp("0c0e18 161a28 22283c 343c54 505c7c 7c8cb0");
    part(c, "0c0e18", turned(roundBox(25, 9, 34, 16, 1), 30, 14, 32), iron, (x, y) -> 3);
    part(c, "0c0e18", ellipse(20, 29, 17, 16.4), iron, (x, y) -> 3.8 - (x + y - 34) * .1);
    fill(c, turned(ellipse(12, 21, 4.4, 2.4), 12, 21, -40), ramp("a8b8dc ffffff"), (x, y) -> 1.2);
    outlined(c, "8c5c28", layer -> flat(layer, arc(38, 9, 5.4, 5, 2, false).without((x, y) -> x > 39.4), rgb("c89858")));
    double glow = 3 + swing(time * 2, 0);
    fill(c, star(40, 6, glow + 3, glow * .6), ramp("ff7c20 ffb838 ffec80 ffffff"), (x, y) -> 3.4 - Math.hypot(x - 40, y - 6) * .6);
    for (int i = 0; i < 4; i++) {
      double way = (time + i * .25) % 1;
      double angle = Math.toRadians(i * 90 + 30);
      c.rect((int) (40 + Math.cos(angle) * (4 + way * 6)), (int) (7 + Math.sin(angle) * (4 + way * 6)), 1, 1, rgb("ffd860"));
    }
  }

  static void coin(EmojiCanvas c, double time) {
    double turn = Math.cos(time * Math.TAU);
    double half = Math.max(3, Math.abs(turn) * 19);
    double edge = 3.4 * Math.signum(turn) * (1 - Math.abs(turn));
    part(c, "b8700c", ellipse(MID + edge, 24, half, 20), GOLD, (x, y) -> 2.4);
    part(c, "b8700c", ellipse(MID, 24, half, 20), GOLD, (x, y) -> 6 - (y - 6) * .08);
    if (half > 7) {
      double inner = half * .74;
      fill(c, ellipse(MID, 24, inner, 15), GOLD, (x, y) -> 3.6 + (y - 10) * .07);
      fill(c, (x, y) -> star(MID, 24.6, 10.6, 5).contains(MID + (x - MID) * 19 / half, y), GOLD, (x, y) -> 7);
    }
    if (time < .12 || time > .88) {
      twinkle(c, 11, 10, 4);
    }
  }

  static void bell(EmojiCanvas c, double time) {
    // It swings only as far as its picture is wide.
    double angle = swing(time, 0) * 8;
    double size = .76;
    String outline = "b8700c";
    part(c, outline, turned(scaled(ellipse(MID - swing(time, .1) * 3, 41, 4.4, 4), MID, 6, size), MID, 5, angle), GOLD, (x, y) -> 4);
    part(c, outline, turned(scaled(ellipse(MID, 6, 3.6, 3.6), MID, 6, size), MID, 5, angle), GOLD, (x, y) -> 6);
    Shape bell = (x, y) -> y >= 7 && y <= 37 && Math.abs(x - MID) <= (y < 18 ? 11 * Math.sqrt(1 - Math.pow((18 - y) / 11.4, 2)) : 11 + Math.pow((y - 18) / 19, 2) * 6.4);
    part(c, outline, turned(scaled(bell, MID, 6, size), MID, 5, angle), GOLD, (x, y) -> 6.6 - (x - 14) * .14);
    outlined(c, outline, layer -> fill(layer, turned(scaled(roundBox(4.6, 33.6, 42.4, 38, 2), MID, 6, size), MID, 5, angle), GOLD, (x, y) -> 6 - (x - 10) * .07));
    fill(c, turned(scaled(line(16, 16, 14.6, 28, 2.4), MID, 6, size), MID, 5, angle), ramp("fff2a8 fffde4"), (x, y) -> 1);
    if (Math.abs(angle) > 4.5) {
      boolean right = angle < 0;
      Shape ring = within(arc(0, 0, 6, 8, 2, true).and(arc(0, 0, 6, 8, 2, false)), (x, y) -> x > 2);
      flat(c, right ? (x, y) -> ring.contains(x - 34, y - 15) : (x, y) -> ring.contains(13 - x, y - 15), rgb("ffe470"));
    }
  }

  static void snowflake(EmojiCanvas c, double time) {
    String[] quarter = {
        "...........#", "........#..#", ".........#.#", "...#......##", "....#......#", ".#..##..#..#",
        "..#.###..#.#", "...#.##...##", ".....####..#", ".#.....##..#", "..#.#...####", "############"};
    boolean bright = time < .5;
    outlined(c, "2c6cb8", layer -> {
      for (int y = 0; y < 12; y++) {
        for (int x = 0; x < 12; x++) {
          if (quarter[y].charAt(x) == '#') {
            int color = rgb(x + y > 18 ? "ffffff" : (x + y) % 4 < 2 == bright ? "c8f0ff" : "8cd0ff");
            layer.pixel(x, y, color);
            layer.pixel(22 - x, y, color);
            layer.pixel(x, 22 - y, color);
            layer.pixel(22 - x, 22 - y, color);
          }
        }
      }
    });
    twinkle(c, bright ? 7 : 39, bright ? 9 : 37, 3.4 * Math.abs(swing(time, 0)));
  }

  static void gift(EmojiCanvas c, double time) {
    double jump = Math.max(0, swing(time, 0)) * 6;
    int[] green = ramp("0c4420 146430 208c44 34b45c 5ccc7c 90ecac");
    if (jump > 1) {
      for (int i = 0; i < 5; i++) {
        double angle = Math.toRadians(-150 + i * 30);
        twinkle(c, (int) (MID + Math.cos(angle) * (8 + jump)), (int) (24 + Math.sin(angle) * (4 + jump * 2.6)), 1 + jump * .5);
      }
    }
    part(c, "146430", roundBox(5, 26, 42, 45, 2), green, (x, y) -> 4 - (y - 26) / 8.0);
    fill(c, roundBox(19, 26, 28, 45, 0), GOLD, (x, y) -> 6 - (y - 26) / 8.0);
    if (jump > 1) {
      c.rect(6, 26, 36, 2, rgb("063014"));
    }
    moved(c, 0, 4 - jump, layer -> {
      Shape bow = ellipse(15.6, 8.6, 7.4, 5).without(ellipse(16, 9, 3, 1.8)).and(ellipse(31.4, 8.6, 7.4, 5).without(ellipse(31, 9, 3, 1.8)));
      part(layer, "b8700c", bow, GOLD, (x, y) -> 6.4 - (y - 4) * .3);
      part(layer, "146430", roundBox(2, 14, 45, 23, 2), green, (x, y) -> 5 - (y - 14) * .24);
      fill(layer, roundBox(19, 14, 28, 23, 0), GOLD, (x, y) -> 7 - (y - 14) * .2);
      part(layer, "b8700c", ellipse(MID, 11, 3.4, 3.4), GOLD, (x, y) -> 6);
    });
  }
}
