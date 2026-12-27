package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.curves;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.flat;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.polygon;
import static net.crossprofiles.art.Shape.roundBox;
import static net.crossprofiles.art.Shape.smooth;

import java.util.LinkedHashMap;
import java.util.Map;

/** Icons on the stat plates and the buttons, with clean areas. Like the badges, they have three pixels for every pixel of the frame. */
final class Icons {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;
  private static final int WHITE = rgb("ffffff");
  private static final int DARK = rgb("16181f");
  private static final int BLACK = rgb("000000");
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
    icons.put("icon_wish", heart("a80c30 e82848 ff5c74", "ffffff"));
    icons.put("icon_wish_off", heart("34343e 50505e 6c6c7c", "a8a8b8"));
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
    icons.put("icon_back", back());
    icons.put("icon_menu", menu());
    icons.put("icon_shop", bag());
    icons.put("icon_pets", CozyAwards.paw());
    icons.put("icon_paw", CozyAwards.blackPaw());
    icons.put("icon_garden", pot());
    icons.put("icon_clover", clover());
    icons.put("icon_basket", basket());
    icons.put("icon_market", stall());
    icons.put("icon_museum", temple());
    icons.put("icon_news", newspaper());
    icons.put("icon_events", GoalAwards.calendar());
    icons.put("icon_updates", rise());
    icons.put("icon_development", hammer());
    icons.put("icon_announcements", megaphone());
    icons.put("icon_behind", PlayerAwards.clapperboard());
    icons.put("icon_badges", rosette());
    icons.put("icon_check", check());
    icons.put("icon_left", turn(false));
    icons.put("icon_right", turn(true));
    icons.put("icon_more_left", arrow(false));
    icons.put("icon_more_right", arrow(true));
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
  private static Canvas heart(String tones, String light) {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape heart = curves(MID, 21.6, 5.4, 17, 1, 12.8, 1, 7.6, 1, 3.8, 3.7, 1.6, 6.5, 1.6, 8.8, 1.6, 10.6, 2.9, MID, 5, 12.4, 2.9, 14.2, 1.6, 16.5, 1.6,
        19.3, 1.6, 22, 3.8, 22, 7.6, 22, 12.8, 17.6, 17, MID, 21.6);
    Shape inside = (x, y) -> heart.contains(x + 2.2, y + 2.2);
    part(c, BLACK, heart, ramp(tones), (x, y) -> !inside.contains(x, y) ? 0 : heart.contains(x - 1.4, y - 1.6) ? 1 : 2);
    c.rect(4, 5, 2, 4, rgb(light));
    c.rect(5, 4, 3, 2, rgb(light));
    return c;
  }

  /** Green box with a golden ribbon. */
  private static Canvas gift() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] paper = ramp("0c7040 16a058 30cc74 74f0a4 d4ffe4");
    for (int side : new int[] {-1, 1}) {
      Shape loop = roundBox(MID + side * 4.6 - 4, 1, MID + side * 4.6 + 4, 6.6, 2.6);
      part(c, BLACK, loop, GOLD, (x, y) -> y < 2 ? 5 : y < 5 ? 4 : 3);
      c.rect((int) Math.round(MID + side * 4.6 - 1.5), 3, 3, 2, BLACK);
    }
    part(c, BLACK, roundBox(4, 12, 19, 22, 1), paper, (x, y) -> x < 6 ? 3 : x < 14 ? y < 19 ? 2 : 1 : y < 19 ? 1 : 0);
    part(c, BLACK, roundBox(2, 7, 21, 11, .8), paper, (x, y) -> y < 8 ? 4 : y < 10 ? 3 : 2);
    for (int[] bow : new int[][] {{7, 5}, {12, 11}}) {
      c.rect(10, bow[0], 4, bow[1], GOLD[4]);
      c.rect(10, bow[0], 1, bow[1], GOLD[6]);
      c.rect(13, bow[0], 1, bow[1], GOLD[2]);
    }
    part(c, BLACK, roundBox(9.6, 3, 13.4, 6.6, 1), GOLD, (x, y) -> y < 4 ? 6 : x < 12 ? 4 : 3);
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

  /** Yellow pencil with three sides, a metal band, and a pink rubber. It leans by exactly 45 degrees, so all steps are even. */
  private static Canvas pencil() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] wood = ramp("c88848 f0c080 ffe4b0");
    int[] body = ramp("d87008 ffb818 ffe868");
    int[] rubber = ramp("c83460 ff7c9c ffc4d0");
    int[] metal = ramp("7884a0 b8c4d8 ffffff");
    Decoration.outlined(c, BLACK, layer -> {
      for (int y = 1; y < SIZE - 1; y++) {
        for (int x = 1; x < SIZE - 1; x++) {
          int along = x - y + 21;
          int across = x + y - 23;
          if (along < 0 || along > 38 || Math.abs(across) > Math.min(5, along / 2 + 1) || along > 36 && Math.abs(across) > 4) {
            continue;
          }
          int side = across < -1 ? 2 : across < 2 ? 1 : 0;
          int[] tones = along < 11 ? wood : along < 27 ? body : along < 31 ? metal : rubber;
          layer.px(x, y, along < 5 ? rgb("26262e") : tones[side]);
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
    Shape hub = ellipse(MID, MID, 5.6, 5.6);
    part(c, BLACK, wheel, STEEL, (x, y) -> hub.contains(x, y) ? x + y < 2 * MID ? 1 : 2 : !wheel.contains(x - 1, y - 1) ? 5 : x + y < 2 * MID ? 4 : !wheel.contains(x + 1, y + 1) ? 2 : 3);
    return c;
  }

  private static Canvas friends() {
    Canvas c = new Canvas(SIZE, SIZE);
    person(c, 16.4, 6.2, "c4540e ff8c28 ffc078", "7c3c10 b86428");
    person(c, 7.4, 8.4, "1c48b0 3c84ff 98c8ff", "1c1410 4c3420");
    return c;
  }

  private static void person(Canvas c, double x, double y, String shirt, String hair) {
    Shape body = roundBox(x - 6.4, y + 5.4, x + 6.4, y + 22, 5).and(roundBox(x - 6.4, y + 10, x + 6.4, 21.8, .6)).without((px, py) -> py > 21.8);
    part(c, BLACK, body, ramp(shirt), (px, py) -> py < y + 7.4 ? 2 : px < x + 3 ? 1 : 0);
    Shape head = roundBox(x - 4.8, y - 5, x + 4.8, y + 4.6, 2.6);
    part(c, BLACK, head, ramp("e0a070 ffd0a0"), (px, py) -> px < x + 3 && py < y + 3 ? 1 : 0);
    flat(c, head.without((px, py) -> py > y - 1.4 && (px > x - 3.4 && px < x + 3.4 || py > y + .4)), ramp(hair), (px, py) -> py < y - 3 && px < x + 2 ? 1 : 0);
    for (int side : new int[] {-2, 2}) {
      c.rect((int) Math.round(x) + side - (side > 0 ? 1 : 0), (int) Math.round(y), 1, 2, BLACK);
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

  /** Nine small tiles, for everything that there is. */
  private static Canvas menu() {
    Canvas c = new Canvas(SIZE, SIZE);
    String[] tiles = {"ff6c5c", "ffb43c", "ffe45c", "7cdc5c", "4ccca4", "5cb4ff", "7c8cff", "c07cff", "ff84c8"};
    for (int i = 0; i < tiles.length; i++) {
      int x = 2 + i % 3 * 7;
      int y = 2 + i / 3 * 7;
      int color = rgb(tiles[i]);
      c.rect(x, y, 6, 6, DARK);
      c.rect(x + 1, y + 1, 4, 4, color);
      c.rect(x + 1, y + 1, 4, 1, Palette.mix(color, WHITE, .6));
      c.rect(x + 1, y + 4, 4, 1, Palette.mix(color, BLACK, .3));
    }
    return c;
  }

  /** Shopping bag with a coin on it. */
  private static Canvas bag() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape handle = ellipse(11.5, 8, 5.4, 6).without(ellipse(11.5, 8.6, 3.4, 4.4));
    part(c, rgb("2c1408"), handle, ramp("6c4420 a47038 d8a45c f4d090"), (x, y) -> 2.4 - (x - 11) * .1);
    part(c, rgb("3c0c14"), polygon(3, 8, 20.4, 8, 22, 22, 1.4, 22), ramp("8c1c2c c03440 e8545c ff8c88 ffc4bc"), (x, y) -> 3.4 - (x - 5) * .1 - (y - 8) * .06);
    part(c, GOLD_EDGE, ellipse(11.7, 15.4, 4, 4), GOLD, (x, y) -> 4.4 - (x - 11 + y - 15) * .4);
    return c;
  }

  /** Flower in a pot. */
  private static Canvas pot() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] green = ramp("1c5c30 38883c 64b44c a0dc70");
    part(c, rgb("0c2814"), ellipse(7, 13.4, 3.6, 1.9).and(ellipse(16.4, 12.2, 3.6, 1.9)).and(roundBox(10.8, 9, 12.6, 17, 0)), green, (x, y) -> 2.4 - (y - 12) * .3);
    for (int i = 0; i < 6; i++) {
      double turn = i * Math.PI / 3 + .4;
      double px = 11.6 + Math.cos(turn) * 3.6;
      double py = 6 + Math.sin(turn) * 3.6;
      part(c, rgb("5c1038"), ellipse(px, py, 2.4, 2.4), ramp("c03c78 ec6ca4 ff9cc4 ffd0e4"), (x, y) -> 2.6 - (x - px + y - py) * .4);
    }
    part(c, GOLD_EDGE, ellipse(11.6, 6, 2.2, 2.2), GOLD, (x, y) -> 4.6 - (x - 11 + y - 6) * .5);
    part(c, rgb("34140c"), roundBox(4.4, 15.4, 19, 18.2, 0).and(polygon(5.8, 18, 17.6, 18, 16.4, 22.6, 7, 22.6)), ramp("7c3420 b0542c d87c48 f4b080"), (x, y) -> y < 18 ? 2.8 - (x - 6) * .06 : 2 - (x - 8) * .12);
    return c;
  }

  /** Four leaves in the shape of hearts, the money of the garden. */
  private static Canvas clover() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] green = ramp("187030 2ca044 50cc5c 98f08c");
    part(c, rgb("0c3418"), Shape.line(12, 12, 16.4, 21.6, 1.2), green, (x, y) -> 1.2);
    for (int i = 0; i < 4; i++) {
      double turn = Math.PI / 4 + i * Math.PI / 2;
      double px = 11.5 + Math.cos(turn) * 5.6;
      double py = 10.6 + Math.sin(turn) * 5.6;
      double side = turn + Math.PI / 2;
      Shape heart = ellipse(px + Math.cos(side) * 2.4, py + Math.sin(side) * 2.4, 3.3, 3.3).and(ellipse(px - Math.cos(side) * 2.4, py - Math.sin(side) * 2.4, 3.3, 3.3))
          .and(polygon(11.5, 10.6, px + Math.cos(side) * 4.9, py + Math.sin(side) * 4.9, px + Math.cos(turn) * 1.6, py + Math.sin(turn) * 1.6, px - Math.cos(side) * 4.9, py - Math.sin(side) * 4.9));
      part(c, rgb("0c3418"), heart, green, (x, y) -> 2.5 - (x - px + y - py) * .26);
      for (int far = 2; far < 6; far++) {
        c.px(11.5 + Math.cos(turn) * far, 10.6 + Math.sin(turn) * far, green[3]);
      }
    }
    return c;
  }

  /** Crate with a carrot, an apple, and a salad. */
  private static Canvas basket() {
    Canvas c = new Canvas(SIZE, SIZE);
    int edge = rgb("2c140c");
    part(c, rgb("5c0c14"), ellipse(7.4, 9, 3.6, 3.4), ramp("a81c28 e83c40 ff7c74 ffc0b0"), (x, y) -> 2.4 - (x - 7 + y - 9) * .3);
    part(c, rgb("6c3404"), ellipse(15.8, 9, 3.6, 3.4), ramp("d0700c f89c24 ffc45c ffe8a8"), (x, y) -> 2.4 - (x - 15 + y - 9) * .3);
    part(c, rgb("0c3418"), ellipse(11.6, 7, 3.4, 3.4), ramp("207c34 40b04c 80dc70 c8f8b0"), (x, y) -> 2.4 - (x - 11 + y - 7) * .3);
    part(c, edge, polygon(2, 11, 21.4, 11, 19, 21.6, 4.4, 21.6), ramp("8c5424 b8783c dca45c f8d08c"), (x, y) -> (Math.floorMod(x, 4) < 2 == Math.floorMod(y, 4) < 2 ? 1 : 2) - (x - 6) * .03);
    part(c, edge, roundBox(1.2, 10, 22, 12.6, 0), ramp("8c5424 b8783c dca45c f8d08c"), (x, y) -> 3 - (x - 4) * .06);
    return c;
  }

  /** Green plate with an arrow that points up. */
  private static Canvas rise() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, rgb("0c3418"), roundBox(1.6, 1.6, 21.4, 21.4, 4.4), ramp("187030 2ca044 50cc5c 98f08c"), (x, y) -> 2.4 - (y - 4) * .07);
    part(c, rgb("0c3418"), polygon(11.5, 4.4, 18.6, 11.8, 14.4, 11.8, 14.4, 18.4, 8.6, 18.4, 8.6, 11.8, 4.4, 11.8), ramp("c8dcc8 ffffff"), (x, y) -> y > 16 ? 0 : 1);
    return c;
  }

  private static Canvas hammer() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, rgb("2c140c"), line(5, 20, 14.6, 8.4, 3.8), ramp("6c4424 9c6838 c89058 ecc48c"), (x, y) -> 2.2 - (x + y - 24) * .1);
    part(c, DARK, polygon(6.6, 6.4, 11.4, 1.8, 21.6, 10.4, 17.6, 15.2, 14.8, 12.6, 12.4, 10.2, 9.6, 9.4), STEEL, (x, y) -> 3.4 - (x + y - 20) * .1);
    return c;
  }

  private static Canvas megaphone() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, rgb("5c1c08"), roundBox(6, 13.4, 9.6, 20.6, 1.2), ramp("a85008 e88818 fcb840"), (x, y) -> 1.4);
    part(c, rgb("5c1c08"), polygon(5, 8.4, 16.6, 2.6, 16.6, 19.4, 5, 14.2), ramp("a85008 e88818 fcb840 ffe08c"), (x, y) -> 2.6 - (y - 8) * .16);
    part(c, rgb("5c1c08"), roundBox(1.6, 8, 5.2, 14.4, 1.6), ramp("982030 e04450 ff8c84"), (x, y) -> 1.7 - (y - 11) * .1);
    part(c, rgb("5c1c08"), ellipse(17.2, 11, 2.2, 8.4), ramp("e88818 ffe08c fffbdc"), (x, y) -> 1.6);
    for (int side : new int[] {-1, 0, 1}) {
      flat(c, line(20.6, 11 + side * 4.6, 22.8, 11 + side * 6.4, 1.2), new int[] {WHITE}, (x, y) -> 0);
    }
    return c;
  }

  /** Stall with a striped roof. */
  private static Canvas stall() {
    Canvas c = new Canvas(SIZE, SIZE);
    int edge = rgb("2c140c");
    int[] wood = ramp("6c4424 9c6838 c89058 ecc48c");
    part(c, edge, roundBox(3.4, 8, 5.4, 21.6, 0).and(roundBox(17.6, 8, 19.6, 21.6, 0)), wood, (x, y) -> 1.6);
    part(c, edge, roundBox(2, 15, 21, 18.4, 0), wood, (x, y) -> y < 16 ? 3 : 1.8);
    for (int i = 0; i < 4; i++) {
      double px = 6.6 + i * 3.2;
      part(c, rgb("5c0c14"), ellipse(px, 13.6, 1.5, 1.5), i % 2 == 0 ? ramp("a81c28 e83c40 ff9c94") : ramp("d0700c f89c24 ffe08c"), (x, y) -> 1.4 - (x - px) * .3);
    }
    Decoration.outlined(c, edge, layer -> {
      for (int x = 1; x < 22; x++) {
        int stripe = (x - 1) / 3;
        int[] tones = stripe % 2 == 0 ? ramp("a82030 e04450 ff8c8c") : ramp("c8bca8 f8f0e0 ffffff");
        int low = 9 + ((x - 1) % 3 == 1 ? 1 : 0);
        for (int y = 2; y <= low; y++) {
          layer.px(x, y, tones[y < 4 ? 2 : y > 7 ? 0 : 1]);
        }
      }
    });
    return c;
  }

  /** Old building with columns. */
  private static Canvas temple() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] stone = ramp("6c6c88 9c9cb4 ccccdc f0f0f8 ffffff");
    int edge = rgb("202030");
    part(c, edge, polygon(11.5, 1.6, 22, 8.4, 1, 8.4), stone, (x, y) -> 3.4 - (x - 6) * .1);
    part(c, edge, roundBox(1.6, 8.4, 21.4, 10.4, 0), stone, (x, y) -> 2.2);
    for (int x0 : new int[] {4, 9, 14, 19}) {
      part(c, edge, roundBox(x0 - 1.6, 10.4, x0 + 1, 18, 0), stone, (x, y) -> 3.6 - (x - x0 + 1.6) * .9);
    }
    part(c, edge, roundBox(2, 18, 21, 19.6, 0).and(roundBox(.8, 19.6, 22.2, 21.8, 0)), stone, (x, y) -> y < 19.6 ? 3 : 2);
    c.rect(10, 5, 3, 2, rgb("ffd458"));
    return c;
  }

  /** Folded newspaper with a picture and lines. */
  private static Canvas newspaper() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] paper = ramp("a8a490 d8d4c0 f4f0e0 ffffff");
    part(c, rgb("2c2820"), roundBox(18, 6.4, 22, 21, 1), paper, (x, y) -> 1.2);
    part(c, rgb("2c2820"), roundBox(1.6, 2.4, 18.6, 21, 1), paper, (x, y) -> 2.8 - (x + y - 10) * .03);
    c.rect(4, 5, 13, 3, rgb("c83840"));
    c.rect(4, 5, 13, 1, rgb("ff8080"));
    c.rect(4, 10, 6, 5, rgb("3c84c8"));
    c.rect(4, 13, 6, 2, rgb("54b04c"));
    c.rect(8, 11, 1, 1, rgb("ffe45c"));
    for (int y : new int[] {10, 12, 14}) {
      c.rect(12, y, 5, 1, rgb("70685c"));
    }
    c.rect(4, 17, 13, 1, rgb("70685c"));
    c.rect(4, 19, 10, 1, rgb("70685c"));
    return c;
  }

  /** Medal with a ribbon. */
  private static Canvas rosette() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, rgb("0c1c4c"), polygon(6, 13, 11, 13, 9, 22.6, 6.6, 20, 3.4, 21.4), ramp("1c48a4 3c78dc 74acff b8dcff"), (x, y) -> 2.4 - (x - 5) * .2);
    part(c, rgb("0c1c4c"), polygon(17, 13, 12, 13, 14, 22.6, 16.4, 20, 19.6, 21.4), ramp("1c48a4 3c78dc 74acff b8dcff"), (x, y) -> 1.8 - (x - 15) * .2);
    part(c, GOLD_EDGE, Shape.softStar(11.5, 9, 9, 7.2, .4).and(ellipse(11.5, 9, 7.6, 7.6)), GOLD, (x, y) -> 4 - (x - 11.5 + y - 9) * .2);
    part(c, GOLD_EDGE, Shape.star(11.5, 9.4, 4.8, 2.2), ramp("dc8c1c ffd458 fff4b0 ffffff"), (x, y) -> 2.8 - (y - 8) * .2);
    return c;
  }

  /** Arrow with a shaft that leads back. */
  private static Canvas back() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape arrow = line(4.6, 11.5, 11.4, 4.7, 5).and(line(4.6, 11.5, 11.4, 18.3, 5)).and(line(5, 11.5, 19.6, 11.5, 5));
    part(c, GOLD_EDGE, arrow, GOLD, (x, y) -> 5.2 - (y - 3) * .24);
    return c;
  }

  /** Thick green check mark. */
  private static Canvas check() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape mark = polygon(1.6, 12.4, 5.4, 8.6, 9.4, 12.6, 18.4, 3.4, 22.2, 7.2, 9.4, 20.2);
    part(c, rgb("06280c"), mark, ramp("0e5c1c 1c8c2c 38b844 68dc60 a8f890 e8ffd8"), (x, y) -> 4 - (y - 4) * .16);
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

  /** Two thick strokes that lead to the next page. */
  private static Canvas turn(boolean right) {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape left = line(7.4, 11.5, 15, 3.9, 5.4).and(line(7.4, 11.5, 15, 19.1, 5.4));
    part(c, rgb("2c140c"), right ? (x, y) -> left.contains(SIZE - 1 - x, y) : left, ramp("c8a878 e8d0a0 fcecc8 fffaf0"), (x, y) -> 3.4 - (y - 3) * .14);
    return c;
  }
}
