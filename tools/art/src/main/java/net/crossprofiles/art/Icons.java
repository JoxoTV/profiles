package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.fill;
import static net.crossprofiles.art.Shape.flat;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.play;
import static net.crossprofiles.art.Shape.polygon;
import static net.crossprofiles.art.Shape.roundBox;
import static net.crossprofiles.art.Shape.smooth;

import java.util.LinkedHashMap;
import java.util.Map;

/** Icons on the stat plates and the buttons. Like the badges, they have three pixels for every pixel of the frame. */
final class Icons {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;
  /** The signs of the platforms are a little bigger. */
  private static final int SIGN = 27;
  private static final int WHITE = rgb("ffffff");
  private static final int DARK = rgb("16181f");
  private static final int GOLD_EDGE = rgb("3c1c02");
  private static final int[] GOLD = ramp("7a3c06 b0640e dc8c1c f8b430 ffd458 ffec98 fffbdc");
  private static final int[] STEEL = ramp("3c4254 6a7288 98a2b8 c4ccdc e8eef8 ffffff");

  private Icons() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> icons = new LinkedHashMap<>();
    icons.put("icon_streak", flame());
    icons.put("icon_rep", star(45, 2.2));
    icons.put("icon_coins", coins());
    icons.put("icon_coin", coin());
    icons.put("icon_wish", heart("38020e", "6c0818 9c1228 cc1c38 ec3450 fc5c70 ff94a0", "ffffff"));
    icons.put("icon_wish_off", heart("101014", "26262e 34343e 44444f 555562 6a6a78 848494", "a8a8b8"));
    icons.put("icon_lock", lock());
    icons.put("icon_edit", pencil());
    icons.put("icon_gear", gear());
    icons.put("icon_friends", friends());
    icons.put("icon_pin", pin());
    icons.put("icon_sort_newest", clock());
    icons.put("icon_sort_best", star(SIZE, 1.2));
    icons.put("icon_sort_positive", plus());
    icons.put("icon_more_left", arrow(false));
    icons.put("icon_more_right", arrow(true));
    icons.put("icon_discord", discord());
    icons.put("icon_youtube", youtube());
    icons.put("icon_twitch", twitch());
    icons.put("icon_tiktok", tiktok());
    return icons;
  }

  private static void part(Canvas c, int outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, outline, layer -> fill(layer, shape, tones, tone));
  }

  // --- stat plates ---

  /** Fire with three layers of heat. */
  private static Canvas flame() {
    Canvas c = new Canvas(42, 45);
    double mid = 20.5;
    Shape tongue = (x, y) -> y >= 2 && y <= 29 && Math.abs(x - mid - Math.sin((29 - y) / 8.4) * 4) <= 14 * Math.pow((y - 2) / 27, .95) + .6;
    Shape fire = tongue.and(ellipse(mid, 29.4, 15.4, 13)).and(Shape.cone(7, 13, 29, 4.4)).and(Shape.cone(34.4, 16, 31, 3.6));
    part(c, rgb("3a0a04"), fire, ramp("8e1c0c c0301a e04a20 f46c28 ff8c38 ffae58 ffd08c"), (x, y) -> 5.2 - y / 11.0 + (18 - x) * .05);
    fill(c, Shape.cone(21, 15, 31, 9.4).and(ellipse(20.8, 32, 9.6, 8.8)), ramp("f08820 f8a828 ffc83c ffe060"), (x, y) -> y / 15.0);
    fill(c, Shape.cone(21, 24, 34, 5).and(ellipse(21, 35, 5.2, 5.2)), ramp("ffe470 fff4a8 ffffff"), (x, y) -> (y - 22) / 6.4);
    for (int[] spark : new int[][] {{31, 6, 2}, {9, 5, 1}, {37, 11, 1}, {33, 2, 1}}) {
      c.rect(spark[0], spark[1], spark[2], spark[2], rgb(spark[2] == 2 ? "ffb040" : "ffd860"));
    }
    return c;
  }

  /** Star whose tips are folded, so every second side catches the light. */
  private static Canvas star(int size, double shine) {
    Canvas c = new Canvas(size, size);
    double mid = (size - 1) / 2.0;
    double cy = mid + size * .035;
    int[] tones = ramp("9a500a c87412 e8961c fbb62c ffd04c ffe680 fff8c8");
    part(c, GOLD_EDGE, Shape.star(mid, cy, size * .5, size * .23), tones, (x, y) -> {
      double turn = (Math.atan2(y - cy, x - mid) + Math.PI / 2 + Math.TAU) / (Math.PI / 5);
      boolean lit = (int) turn % 2 == 1;
      return (lit ? 4.6 : 2.7) - (x - mid + y - cy) * 1.6 / size;
    });
    Decoration.sparkle(c, (int) (size * .36), (int) (size * .4), (int) shine, WHITE, rgb("fff8c8"));
    return c;
  }

  // --- coins ---

  /** One coin with a star, for the prices. */
  private static Canvas coin() {
    Canvas c = new Canvas(SIZE, SIZE);
    standing(c, MID, MID, 10.6);
    return c;
  }

  /**
   * Low pile of coins, and one with a star that stands in front of it. A small card leaves out the middle one of every three
   * rows and columns, so all dark lines lie on the others.
   */
  private static Canvas coins() {
    Canvas c = new Canvas(42, 36);
    lying(c, 10.5, 30);
    lying(c, 12, 24);
    lying(c, 10.5, 18);
    standing(c, 26.5, 17.5, 14);
    return c;
  }

  /** Coin that is seen from the side, with grooves around its edge. */
  private static void lying(Canvas c, double mid, int bottom) {
    double half = 9.5;
    Shape side = (x, y) -> {
      double away = Math.abs(x - mid);
      int round = away > half - 1 ? 2 : away > half * .55 ? 1 : 0;
      return away <= half && y >= bottom - 7 && y < bottom - round;
    };
    Decoration.outlined(c, GOLD_EDGE, layer -> {
      flat(layer, side, GOLD, (x, y) -> 3.7 - (x - mid) * .16 - (Math.floorMod(x, 6) < 2 ? 1.4 : 0));
      smooth(layer, ellipse(mid, bottom - 7, half, 2.6), GOLD, (x, y) -> 4.8 - (x - mid) * .1);
      flat(layer, ellipse(mid, bottom - 7, half - 3, 1.2), GOLD, (x, y) -> 3.3);
    });
  }

  /** Coin that is seen from the front, with a bright rim and a raised star that throws a shadow. */
  private static void standing(Canvas c, double cx, double cy, double radius) {
    Shape.Tone shade = (x, y) -> (x - cx + y - cy) * .05;
    Decoration.outlined(c, GOLD_EDGE, layer -> smooth(layer, ellipse(cx, cy, radius, radius), GOLD, (x, y) -> 4.4 - shade.at(x, y) * 2.2));
    smooth(c, ellipse(cx, cy, radius - 2, radius - 2), GOLD, (x, y) -> 2.4);
    flat(c, ellipse(cx, cy, radius - 2.9, radius - 2.9), GOLD, (x, y) -> 3.4 - shade.at(x, y));
    Shape star = Shape.star(cx, cy + .6, radius * .715, radius * .325);
    flat(c, (x, y) -> star.contains(x - 1, y - 1) || star.contains(x, y - 1) || star.contains(x - 1, y), GOLD, (x, y) -> 1);
    flat(c, star, GOLD, (x, y) -> 6 - shade.at(x, y));
  }

  // --- shop ---

  /** Heart for a wish: red when it is on the list, and gray when it is not. */
  private static Canvas heart(String outline, String tones, String light) {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tip = (x, y) -> y >= 8 && y <= 21.8 && Math.abs(x - MID) <= 10.9 * Math.pow(1 - (y - 8) / 14, .66);
    Shape heart = ellipse(6.3, 7.6, 5.6, 5.8).and(ellipse(16.7, 7.6, 5.6, 5.8)).and(tip);
    Decoration.outlined(c, rgb(outline), layer -> smooth(layer, heart, ramp(tones), (x, y) -> 4.3 - (x - 4) * .1 - (y - 3) * .12));
    flat(c, line(3.6, 10, 4, 7, 2).and(line(4, 7, 6.6, 4.6, 2)), new int[] {rgb(light)}, (x, y) -> 0);
    return c;
  }

  private static Canvas lock() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape bow = ellipse(MID, 8.6, 6.6, 7.6).without(ellipse(MID, 8.8, 3.3, 4.6)).without((x, y) -> y > 12);
    part(c, DARK, bow, STEEL, (x, y) -> 3.4 - (x - MID) * .16);
    part(c, GOLD_EDGE, roundBox(2.4, 10.4, 20.6, 22.4, 3), GOLD, (x, y) -> 4.7 - (y - 10) * .16 - (x - MID) * .06);
    for (int x : new int[] {4, 18}) {
      c.px(x, 12, GOLD[6]);
      c.px(x, 20, GOLD[1]);
    }
    smooth(c, ellipse(MID, 15, 2.2, 2.2).and(Shape.cone(MID, 14, 20, 1.8)), ramp("2a1002 4a2006"), (x, y) -> 1.4);
    return c;
  }

  // --- buttons ---

  /** Yellow pencil with three sides, a metal band, and a pink rubber. */
  private static Canvas pencil() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] wood = ramp("b07838 dca464 f8d098 ffe8c4");
    int[] body = ramp("b86808 e89818 ffc030 ffdc60 fff4b0");
    int[] rubber = ramp("a83858 dc6084 ff94ac ffc8d4");
    Decoration.outlined(c, rgb("2a1408"), layer -> {
      for (int y = 0; y < SIZE; y++) {
        for (int x = 0; x < SIZE; x++) {
          double along = (x - 1.6 + 21.4 - y) / Math.sqrt(2);
          double across = (x - 1.6 - 21.4 + y) / Math.sqrt(2);
          if (along < 0 || along > 26 || Math.abs(across) > Math.min(3.5, .5 + along * .5)) {
            continue;
          }
          double light = -across * .55;
          int color;
          if (along < 3) {
            color = rgb(across < 0 ? "585464" : "2c2834");
          } else if (along < 7.4 + (Math.abs(across) < 1.2 ? -1 : .6)) {
            color = Scenery.tone(wood, 2 + light);
          } else if (along < 18.4) {
            color = Scenery.tone(body, across < -1.2 ? 3.6 : across < 1.2 ? 2.4 : 1.2);
          } else if (along < 21.6) {
            color = Scenery.tone(STEEL, 3.2 + light - ((int) along == 19 ? 1.6 : 0));
          } else {
            color = Scenery.tone(rubber, 2 + light);
          }
          layer.px(x, y, color);
        }
      }
    });
    return c;
  }

  /** Steel wheel with eight teeth and a groove around its hole. */
  private static Canvas gear() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape wheel = (x, y) -> {
      double far = Math.hypot(x - MID, y - MID);
      double turn = Math.atan2(y - MID, x - MID) / Math.TAU * 8 + 8.5;
      double tooth = Math.abs(turn - Math.floor(turn) - .5);
      return far <= (tooth < .25 ? 10.9 : 8.2) && far > 3.4;
    };
    part(c, DARK, wheel, STEEL, (x, y) -> 3.3 - (x - MID + y - MID) * .11);
    Shape groove = ellipse(MID, MID, 6.4, 6.4).without(ellipse(MID, MID, 5.4, 5.4));
    smooth(c, groove, STEEL, (x, y) -> .9 + (x - MID + y - MID) * .1);
    return c;
  }

  /** Two friends, and a green dot for somebody who is there. */
  private static Canvas friends() {
    Canvas c = new Canvas(SIZE, SIZE);
    person(c, 15.6, 6.4, "4c1c04", "b84c10 f08028 ffb060 ffdca8", "5c2c10 8c4c20 b87038");
    person(c, 7.8, 8.4, "0c1c4c", "2450b8 3c7cf0 78b0ff b8dcff", "1c1410 3c2c20 60483a");
    part(c, rgb("063c14"), ellipse(19.4, 19.4, 3.1, 3.1), ramp("1c9c34 34cc4c 7cf484 d4ffd0"), (x, y) -> 2.3 - (x - 19 + y - 19) * .3);
    return c;
  }

  private static void person(Canvas c, double x, double y, String outline, String shirt, String hair) {
    Shape body = (px, py) -> py >= y + 5 && py <= 22 && Math.abs(px - x) <= 6.6 * Math.sqrt(1 - Math.pow(Math.max(0, y + 10.5 - py) / 6, 2)) + .1;
    part(c, rgb(outline), body, ramp(shirt), (px, py) -> 2.6 - (py - y - 5) * .14 - (px - x) * .12);
    Shape head = roundBox(x - 4.2, y - 4.4, x + 4.2, y + 4.4, 2.4);
    part(c, rgb(outline), head, ramp("b87848 e8b07c ffd8ac fff0d8"), (px, py) -> 2.3 - (px - x + py - y) * .16);
    fill(c, head.without((px, py) -> py > y - 1.6 && (px > x - 3 || py > y + .6)), ramp(hair), (px, py) -> 1.7 - (px - x) * .1);
    for (int side : new int[] {-2, 1}) {
      c.rect((int) Math.round(x) + side, (int) Math.round(y), 1, 2, rgb(outline));
    }
  }

  /** Red pin that keeps a comment at the top. */
  private static Canvas pin() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] red = ramp("6c0c14 a81c24 dc3438 f86058 ffa090 ffe0d4");
    int edge = rgb("30060a");
    part(c, DARK, line(MID, 14, MID, 21.6, 1.8), STEEL, (x, y) -> 3.4 - (y - 14) * .16);
    part(c, edge, ellipse(MID, 13.4, 8, 3.2), red, (x, y) -> 3 - (x - MID) * .16);
    part(c, edge, roundBox(8.4, 4, 14.6, 13, 1).and((x, y) -> y > 9 && y < 13 && Math.abs(x - MID) < 3.4 + (y - 9) * .7), red, (x, y) -> 3.2 - (x - MID) * .42);
    part(c, edge, ellipse(MID, 4, 6.4, 2.8), red, (x, y) -> 4 - (x - MID) * .16);
    c.rect(8, 3, 3, 1, WHITE);
    c.rect(9, 7, 1, 4, red[4]);
    return c;
  }

  private static Canvas clock() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, DARK, ellipse(MID, MID, 10.8, 10.8), ramp("243c80 3c64c4 5c90f0 94c0ff d4e8ff"), (x, y) -> 2.8 - (x - MID + y - MID) * .1);
    smooth(c, ellipse(MID, MID, 8.2, 8.2), ramp("b8c4dc dce4f4 f8faff ffffff"), (x, y) -> 2.4 - (x - MID + y - MID) * .06);
    int ink = rgb("28304c");
    for (int[] tick : new int[][] {{11, 4, 2, 2}, {11, 18, 2, 2}, {4, 11, 2, 2}, {18, 11, 2, 2}}) {
      c.rect(tick[0], tick[1], tick[2], tick[3], rgb("8c9cc0"));
    }
    c.rect(11, 6, 2, 7, ink);
    c.rect(11, 11, 6, 2, ink);
    c.rect(11, 11, 2, 2, rgb("e8404c"));
    return c;
  }

  private static Canvas plus() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape plus = roundBox(7.6, 1.6, 15.4, 21.4, 2).and(roundBox(1.6, 7.6, 21.4, 15.4, 2));
    part(c, rgb("06280c"), plus, ramp("0e5c1c 1c8c2c 38b844 68dc60 a8f890 e8ffd8"), (x, y) -> 3.6 - (x + y - 23) * .11);
    c.rect(9, 3, 1, 5, rgb("e8ffd8"));
    c.rect(3, 9, 5, 1, rgb("e8ffd8"));
    return c;
  }

  /** Shows that there are more badges on this side. */
  private static Canvas arrow(boolean right) {
    Canvas c = new Canvas(9, 15);
    for (int y = 0; y < 15; y++) {
      for (int x = 0; x < 9; x++) {
        int depth = right ? 8 - x : x;
        if (Math.abs(y - 7) <= depth * .88) {
          c.px(x, y, Scenery.tone(ramp("8c94ac c0c8dc e8ecf8 ffffff"), 3.6 - y * .2));
        }
      }
    }
    return c;
  }

  // --- platforms ---

  private static Canvas discord() {
    Canvas c = new Canvas(SIGN, SIGN);
    int[] blue = ramp("3038a0 434cc4 5865f2 6c78fa 8893ff b0b8ff");
    // The big logo of the website in a smaller size.
    Canvas logo = SiteParts.discordShape();
    int width = 25;
    int height = 19;
    Shape shape = (x, y) -> {
      int px = (int) Math.floor((x - 1 + .5) * logo.width / width);
      int py = (int) Math.floor((y - 4 + .5) * logo.height / height);
      return px >= 0 && py >= 0 && px < logo.width && py < logo.height && logo.filled(px, py);
    };
    Decoration.outlined(c, rgb("141a58"), layer -> {
      smooth(layer, shape, blue, (x, y) -> 3.6 - (y - 4) * .11);
      for (int left : new int[] {8, 15}) {
        smooth(layer, ellipse(left + 1.5, 14, 2.1, 2.6), ramp("c4ccff ffffff"), (x, y) -> 1.6);
      }
    });
    return c;
  }

  private static Canvas youtube() {
    Canvas c = new Canvas(SIGN, SIGN);
    Decoration.outlined(c, rgb("4c0408"), layer ->
        smooth(layer, roundBox(1, 4, 25, 22, 5), ramp("9c0c10 cc1418 f02428 ff4440 ff7468 ffb0a4"), (x, y) -> 3.4 - (y - 4) * .13));
    smooth(c, play(11, 14, 8.6), ramp("7c080c 9c0c10"), (x, y) -> .6);
    smooth(c, play(10, 13, 8.6), ramp("d4d8e8 ffffff"), (x, y) -> 1.4);
    return c;
  }

  private static Canvas twitch() {
    Canvas c = new Canvas(SIGN, SIGN);
    double s = 1.08;
    Shape bubble = polygon(6 * s, 0, 1.5 * s, 4.5 * s, 1.5 * s, 19.5 * s, 6.75 * s, 19.5 * s, 6.75 * s, 24 * s, 11.25 * s, 19.5 * s, 15 * s, 19.5 * s, 22.5 * s, 12 * s, 22.5 * s, 0);
    Shape inside = polygon(21 * s, 11.25 * s, 17.25 * s, 15 * s, 13.5 * s, 15 * s, 10.25 * s, 18.25 * s, 10.25 * s, 15 * s, 6.75 * s, 15 * s, 6.75 * s, 1.5 * s, 21 * s, 1.5 * s);
    Decoration.outlined(c, rgb("280a58"), layer -> {
      smooth(layer, (x, y) -> bubble.contains(x - .5, y - .5), ramp("5a24b0 7a38dc 9450f4 ac74ff cca4ff"), (x, y) -> 3 - y * .07);
      smooth(layer, (x, y) -> inside.contains(x - .5, y - .5), ramp("d8ccf4 ffffff"), (x, y) -> 1.5);
    });
    for (int x : new int[] {13, 18}) {
      c.rect(x, 5, 2, 6, rgb("7a38dc"));
    }
    return c;
  }

  /** The note in white with a blue and a red shadow on a black tile. */
  private static Canvas tiktok() {
    Canvas c = new Canvas(SIGN, SIGN);
    Decoration.outlined(c, rgb("000000"), layer ->
        smooth(layer, roundBox(1, 1, 25, 25, 5), ramp("0c0c12 16161e 24242e 3c3c4a"), (x, y) -> 1.7 - y * .04));
    Shape stem = polygon(14, 4, 17.4, 4, 18.2, 6.4, 19.8, 8, 22, 8.8, 22, 12, 19.4, 11.4, 17.4, 10.2, 17.4, 17, 14, 17);
    Shape ring = ellipse(11.8, 17, 5.6, 5.4).without(ellipse(11.8, 17, 2.4, 2.3)).without((x, y) -> x > 12.4 && y < 14.6);
    Shape note = stem.and(ring);
    smooth(c, (x, y) -> note.contains(x + 1, y + 1), ramp("25f4ee"), (x, y) -> 0);
    smooth(c, (x, y) -> note.contains(x - 1, y - 1), ramp("fe2c55"), (x, y) -> 0);
    smooth(c, note, ramp("ffffff"), (x, y) -> 0);
    return c;
  }
}
