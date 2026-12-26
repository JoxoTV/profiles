package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.curves;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.flat;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.play;
import static net.crossprofiles.art.Shape.polygon;
import static net.crossprofiles.art.Shape.roundBox;
import static net.crossprofiles.art.Shape.smooth;

import java.util.LinkedHashMap;
import java.util.Map;

/** Icons on the stat plates and the buttons, with clean areas. Like the badges, they have three pixels for every pixel of the frame. */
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
    icons.put("icon_rep", star(45));
    icons.put("icon_coins", coins());
    icons.put("icon_coin", coin());
    icons.put("icon_wish", heart("38020e", "6c0818 9c1228 cc1c38 ec3450 fc5c70 ff94a0", "ffffff"));
    icons.put("icon_wish_off", heart("101014", "26262e 34343e 44444f 555562 6a6a78 848494", "a8a8b8"));
    icons.put("icon_gift", gift());
    icons.put("icon_lock", lock());
    icons.put("icon_edit", pencil());
    icons.put("icon_gear", gear());
    icons.put("icon_friends", friends());
    icons.put("icon_pin", pin());
    icons.put("icon_reply", reply());
    icons.put("icon_report", flag());
    icons.put("icon_shield", shield());
    icons.put("icon_sort_newest", clock());
    icons.put("icon_sort_best", star(SIZE));
    icons.put("icon_sort_positive", plus());
    icons.put("icon_sort_negative", minus());
    icons.put("icon_more_left", arrow(false));
    icons.put("icon_more_right", arrow(true));
    icons.put("icon_discord", discord());
    icons.put("icon_youtube", youtube());
    icons.put("icon_twitch", twitch());
    icons.put("icon_tiktok", tiktok());
    // So they also stand in the middle of their buttons.
    icons.replaceAll((name, icon) -> icon.centered());
    return icons;
  }

  private static void part(Canvas c, int outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, outline, layer -> smooth(layer, shape, tones, tone));
  }

  // --- stat plates ---

  private static Canvas flame() {
    Canvas c = new Canvas(42, 45);
    fire(c, 1, "4c0a06", "a4180e cc2814 ec401c ff5c22 ff7c30 ffa050", "f47c10 ff9c1c ffb82c ffd040 ffe068", "ffdc58 ffee90 fff8c8");
    return c;
  }

  /**
   * Fire with a big and a small tongue, and layers of heat inside each other.
   *
   * @param size 1 for a fire that is 42 pixels wide and 45 pixels high
   */
  static void fire(Canvas c, double size, String outline, String outside, String warm, String hot) {
    Shape fire = curves(23, 1.4, 24, 8, 31.4, 12, 35.4, 18.4, 39.6, 25, 40.2, 32, 36.2, 37.4, 32.8, 41.8, 27.4, 43, 20.8, 43, 13.6, 43, 7.8, 41, 4.4, 36.4,
        .8, 31, 1.6, 24.6, 4.8, 19.6, 6.4, 17, 7.2, 14.4, 6.8, 11, 10.6, 13.2, 12.6, 16.4, 13, 20, 18, 16, 21.8, 9, 23, 1.4);
    Shape middle = curves(23.4, 14.6, 24.8, 20, 30.4, 22.6, 32.2, 28.4, 34, 34.8, 29.4, 40.6, 20.8, 40.6, 13, 40.6, 8, 36, 9.2, 29.6, 9.8, 26.6, 11.2, 25, 11.8, 22.8,
        14, 24, 15, 25.6, 15.4, 27.4, 19.4, 24.2, 22.4, 20, 23.4, 14.6);
    Shape inside = curves(21.4, 26.6, 22.6, 30, 27, 31.4, 27.2, 35.4, 27.2, 38.8, 24.6, 40.4, 20.8, 40.4, 17, 40.4, 14.4, 38.8, 14.4, 35.4, 14.4, 32, 20, 31, 21.4, 26.6);
    part(c, rgb(outline), scaled(fire, size), ramp(outside), (x, y) -> 4.4 - y / size / 19 - (x / size - 20) * .02);
    smooth(c, scaled(middle, size), ramp(warm), (x, y) -> 1.2 + (y / size - 14) / 15);
    int[] light = ramp(hot);
    flat(c, scaled(inside, size), light, (x, y) -> 0);
    flat(c, scaled(ellipse(20.8, 35.6, 4.7, 3.8).and(Shape.cone(21, 30, 35, 3.4)), size), light, (x, y) -> 1);
    flat(c, scaled(ellipse(20.8, 36.4, 2.6, 2.2), size), light, (x, y) -> 2);
  }

  private static Shape scaled(Shape shape, double size) {
    return (x, y) -> shape.contains(x / size, y / size);
  }

  /** Round star whose tips are folded, so every second side catches the light. */
  private static Canvas star(int size) {
    Canvas c = new Canvas(size, size);
    double mid = (size - 1) / 2.0;
    double cy = mid + size * .03;
    double round = size * .05;
    Shape star = Shape.softStar(mid, cy, size * .49, size * .255, round);
    int[] tones = ramp("a85408 d67e14 f5a523 ffc23a ffd85c ffea94 fffbdc");
    part(c, GOLD_EDGE, star, tones, (x, y) -> {
      double turn = (Math.atan2(y - cy, x - mid) + Math.PI / 2 + Math.TAU) / (Math.PI / 5);
      return ((int) turn % 2 == 1 ? 4.5 : 2.6) - (y - cy) * .9 / size;
    });
    double unit = size / 45.0;
    flat(c, line(mid - 3.4 * unit, cy - 8 * unit, mid - 1.6 * unit, cy - 14 * unit, 1.6 + unit), new int[] {WHITE}, (x, y) -> 0);
    return c;
  }

  // --- coins ---

  /** One coin with a star, for the prices. */
  private static Canvas coin() {
    Canvas c = new Canvas(SIZE, SIZE);
    standing(c, MID, MID, 10.6);
    return c;
  }

  /** Loose pile of coins with grooves around their edges. The one at the top shows a star. */
  private static Canvas coins() {
    Canvas c = new Canvas(42, 42);
    int[] shifts = {3, 0, 5, 2, 3};
    double half = 16;
    for (int i = 0; i < shifts.length; i++) {
      double middle = shifts[i] + 17.5;
      int top = 31 - i * 6;
      Shape face = ellipse(middle, top, half, 5);
      Shape side = (x, y) -> Math.abs(x - middle) <= half && y >= top && face.contains(x, y - Math.min(5, y - top));
      Decoration.outlined(c, GOLD_EDGE, layer -> {
        smooth(layer, side, GOLD, (x, y) -> 3.1 - (x - middle) * .112 + (Math.floorMod(x, 3) == 0 ? -1.2 : 0));
        smooth(layer, face, GOLD, (x, y) -> 4.7 - (x - middle) * .056);
        smooth(layer, ellipse(middle, top, half - 3, 3.5), GOLD, (x, y) -> 3.3 + (x - middle) * .056);
        smooth(layer, ellipse(middle, top, half - 4.1, 2.8), GOLD, (x, y) -> 4.2 - (x - middle) * .045);
      });
    }
    for (int[] dot : new int[][] {{20, 5, 1}, {19, 6, 3}, {15, 7, 11}, {17, 8, 7}, {16, 9, 3}, {22, 9, 3}}) {
      c.rect(dot[0], dot[1], dot[2], 1, GOLD[1]);
    }
    Decoration.sparkle(c, 35, 4, 3, WHITE, rgb("fff2b0"));
    return c;
  }

  /** Coin that is seen from the front, with a bright rim and a raised star that throws a shadow. */
  private static void standing(Canvas c, double cx, double cy, double radius) {
    Decoration.outlined(c, GOLD_EDGE, layer -> flat(layer, ellipse(cx, cy, radius, radius), GOLD, (x, y) -> {
      double down = (x - cx + y - cy) / radius;
      return down < -.75 ? 6 : down < .35 ? 5 : down < 1 ? 3 : 2;
    }));
    double inner = radius - 2.2;
    flat(c, ellipse(cx, cy, inner, inner), GOLD, (x, y) -> 2);
    flat(c, ellipse(cx + .7, cy + .7, inner - .8, inner - .8), GOLD, (x, y) -> 3);
    Shape star = Shape.star(cx, cy + .5, radius * .68, radius * .32);
    flat(c, (x, y) -> star.contains(x - 1, y - 1), GOLD, (x, y) -> 1);
    flat(c, star, GOLD, (x, y) -> x + y < cx + cy ? 6 : 5);
  }

  // --- shop ---

  /** Heart for a wish: red when it is on the list, and gray when it is not. */
  private static Canvas heart(String outline, String tones, String light) {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape heart = curves(MID, 21.6, 5.4, 17, 1, 12.8, 1, 7.6, 1, 3.8, 3.7, 1.6, 6.5, 1.6, 8.8, 1.6, 10.6, 2.9, MID, 5, 12.4, 2.9, 14.2, 1.6, 16.5, 1.6,
        19.3, 1.6, 22, 3.8, 22, 7.6, 22, 12.8, 17.6, 17, MID, 21.6);
    Decoration.outlined(c, rgb(outline), layer -> smooth(layer, heart, ramp(tones), (x, y) -> 4.6 - Math.hypot(x - 7, y - 5) * .21));
    flat(c, line(4.6, 8.4, 6.4, 5, 2.4), new int[] {rgb(light)}, (x, y) -> 0);
    return c;
  }

  /** Violet box with a golden ribbon. */
  private static Canvas gift() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] paper = ramp("4c1c9c 6a2cc8 8a48ec a870ff c89cff e8d4ff");
    int edge = rgb("1c0840");
    for (int side : new int[] {-1, 1}) {
      Shape loop = curves(MID, 7, MID + side * 2, 2, MID + side * 5, .4, MID + side * 7.6, 1.6, MID + side * 9.6, 3, MID + side * 8, 7, MID, 7);
      part(c, GOLD_EDGE, loop, GOLD, (x, y) -> 4.4 - (x - MID) * .1 - y * .1);
      flat(c, ellipse(MID + side * 5.4, 4.2, 1.7, 1.1), GOLD, (x, y) -> 1);
    }
    part(c, edge, roundBox(3, 11, 20, 21.6, 1.4), paper, (x, y) -> x < 8 ? 3 : x < 15 ? 2 : 1);
    part(c, edge, roundBox(1.4, 7.4, 21.6, 11.6, 1.2), paper, (x, y) -> x < 9 ? 4 : x < 16 ? 3 : 2);
    c.rect(10, 7, 4, 15, GOLD[4]);
    c.rect(10, 7, 1, 15, GOLD[5]);
    c.rect(13, 7, 1, 15, GOLD[2]);
    c.rect(10, 12, 4, 1, GOLD[1]);
    part(c, GOLD_EDGE, roundBox(9.6, 4, 13.4, 7.4, 1.2), GOLD, (x, y) -> 4.6 - (x - 10) * .3);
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
    int[] wood = ramp("b87c40 e0ac70 fcdca4 fff0d0");
    int[] body = ramp("c05808 e88410 ffb420 ffd850 fff2a0");
    int[] rubber = ramp("b03c60 e4688c ff9cb4 ffd0dc");
    Decoration.outlined(c, rgb("2a1408"), layer -> {
      for (int y = 0; y < SIZE; y++) {
        for (int x = 0; x < SIZE; x++) {
          double along = (x - 1 + 22 - y) / Math.sqrt(2);
          double across = (x - 1 - 22 + y) / Math.sqrt(2);
          double wide = Math.min(4.6, .7 + along * .56);
          if (along < 0 || Math.abs(across) > wide || along > 26.4 && Math.hypot(along - 26.4, across) > 3) {
            continue;
          }
          int color;
          if (along < 3.2) {
            color = rgb(across < 0 ? "605c70" : "2c2834");
          } else if (along < 8.2 + (Math.abs(across) < 1.6 ? 1 : -.4)) {
            color = Scenery.tone(wood, across < -1 ? 2.8 : across < 1.4 ? 1.9 : .8);
          } else if (along < 18.6) {
            // Three sides of the pencil: bright, plain, and dark.
            color = Scenery.tone(body, across < -1.6 ? 3.7 : across < 1.6 ? 2.3 : 1);
          } else if (along < 22.4) {
            color = Scenery.tone(STEEL, (across < -1.6 ? 4.2 : across < 1.6 ? 3 : 1.8) - ((int) along == 20 ? 1.4 : 0));
          } else {
            color = Scenery.tone(rubber, across < -1.6 ? 2.9 : across < 1.6 ? 1.9 : .9);
          }
          layer.px(x, y, color);
        }
      }
    });
    return c;
  }

  /** Steel wheel with eight teeth. */
  private static Canvas gear() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape wheel = (x, y) -> {
      double far = Math.hypot(x - MID, y - MID);
      boolean solid = far <= 7.7;
      for (int i = 0; i < 4 && !solid; i++) {
        double angle = i * Math.PI / 4;
        double along = Math.abs((x - MID) * Math.cos(angle) + (y - MID) * Math.sin(angle));
        double across = Math.abs((y - MID) * Math.cos(angle) - (x - MID) * Math.sin(angle));
        solid = along <= 10.7 && across <= 2.7 - Math.max(0, along - 8) * .22;
      }
      return solid && far > 3.3;
    };
    part(c, DARK, wheel, STEEL, (x, y) -> 3.6 - (x - MID + y - MID) * .09);
    return c;
  }

  private static Canvas friends() {
    Canvas c = new Canvas(SIZE, SIZE);
    person(c, 16.4, 6.6, "4c1c04", "c4540e ec7c20 ff9c40 ffbc74", "6c3410 94501c b87038");
    person(c, 7.6, 8.8, "0c1c4c", "2450b8 3c74e4 5c94fc 8cb8ff", "241810 443020 60483a");
    return c;
  }

  private static void person(Canvas c, double x, double y, String outline, String shirt, String hair) {
    Shape body = roundBox(x - 6.4, y + 5.4, x + 6.4, y + 22, 5).and(roundBox(x - 6.4, y + 10, x + 6.4, 21.8, .6)).without((px, py) -> py > 21.8);
    part(c, rgb(outline), body, ramp(shirt), (px, py) -> px < x - 1 ? 2 : 1);
    Shape head = roundBox(x - 4.6, y - 4.8, x + 4.6, y + 4.4, 3);
    part(c, rgb(outline), head, ramp("d89868 f4c090 ffdcb4"), (px, py) -> 1.4);
    flat(c, head.without((px, py) -> py > y - 1.4 && (px > x - 3.2 && px < x + 3.2 || py > y + .8)), ramp(hair), (px, py) -> py < y - 3 && px < x + 1 ? 2 : 1);
    for (int side : new int[] {-2, 2}) {
      c.rect((int) Math.round(x) + side - (side > 0 ? 1 : 0), (int) Math.round(y), 1, 2, rgb(outline));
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

  /** Bent arrow that leads back to the one who has written. */
  private static Canvas reply() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tip = polygon(1, 9.6, 10, 1.4, 10, 17.8);
    Shape bow = curves(9, 6.6, 17.6, 6.6, 22.4, 11.6, 22.2, 21.6, 19.4, 15.6, 15.6, 12.8, 9, 12.8, 9, 12, 9, 8, 9, 6.6);
    part(c, rgb("06203c"), tip.and(bow), ramp("1c5cb0 2c7cdc 4ca4fc 84c8ff c4e6ff"), (x, y) -> 3.2 - (y - 2) * .1);
    return c;
  }

  private static Canvas flag() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, DARK, roundBox(3.4, 1.4, 5.8, 22, .8), STEEL, (x, y) -> x < 5 ? 4 : 2);
    Shape cloth = curves(6.6, 2.6, 11, .8, 14.6, 5.4, 21.4, 2.8, 20.4, 6, 20.4, 10, 21.4, 13.4, 14.6, 16, 11, 11.6, 6.6, 13.4, 6.6, 10, 6.6, 6, 6.6, 2.6);
    part(c, rgb("38040a"), cloth, ramp("8c1018 c01c26 ec3a3e ff6c60 ffa090"), (x, y) -> x < 11 ? 3 : x < 16 ? 1.9 : 2.8);
    return c;
  }

  private static Canvas shield() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape shape = curves(MID, 1, 14.6, 3.4, 17.8, 4, 21, 3.8, 21.6, 12.6, 18.6, 19, MID, 22, 4.4, 19, 1.4, 12.6, 2, 3.8, 5.2, 4, 8.4, 3.4, MID, 1);
    part(c, rgb("08183c"), shape, ramp("1c48a0 2c68d0 4c90f8 8cbcff c8e0ff"), (x, y) -> x < MID ? 3 : 1.6);
    c.rect(10, 6, 3, 8, WHITE);
    c.rect(10, 16, 3, 3, WHITE);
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

  /** Only the bar of the plus, in red. */
  private static Canvas minus() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, rgb("300806"), roundBox(1.6, 7.6, 21.4, 15.4, 2), ramp("6c140e a4241a d43c2c f06450 ff9c88 ffe0d8"), (x, y) -> 3.4 - (x - MID) * .06 - (y - MID) * .22);
    c.rect(3, 9, 5, 1, rgb("ffe0d8"));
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
