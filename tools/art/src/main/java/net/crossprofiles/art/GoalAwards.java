package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.cone;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.fill;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.polygon;
import static net.crossprofiles.art.Shape.roundBox;
import static net.crossprofiles.art.Shape.smooth;

/** Badges for goals that take a while: long streaks, many profiles, servers, hours, tasks, coins, presents, and visitors. */
final class GoalAwards {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;
  private static final int WHITE = rgb("ffffff");
  private static final int[] GOLD = ramp("6e3808 98560e c47a1a e69e2a fabe40 ffd85e fff09c fffde4");

  private GoalAwards() {
  }

  /** One part with its own outline and a rough surface. */
  private static void part(Canvas c, String outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, rgb(outline), layer -> fill(layer, shape, tones, tone));
  }

  /** One part with its own outline and a clean surface. */
  private static void clean(Canvas c, String outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, rgb(outline), layer -> smooth(layer, shape, tones, tone));
  }

  /** Blue fire of the souls for a very long streak. */
  static Canvas soulFlame() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tongue = (x, y) -> y >= 1 && y <= 15 && Math.abs(x - MID - Math.sin((15 - y) / 4.5) * 2.2) <= 7.4 * Math.pow((y - 1) / 14, .95) + .4;
    Shape fire = tongue.and(ellipse(MID, 15.4, 8, 6.9)).and(cone(4.8, 7, 15, 2.2)).and(cone(18.6, 9, 16, 1.8));
    part(c, "021a30", fire, ramp("084878 0c74a8 14a0cc 30c8e4 6ce4f4 b0f8ff"), (x, y) -> 4.6 - y / 7.0 + (11 - x) * .08);
    fill(c, cone(11.8, 8, 16, 5).and(ellipse(11.7, 16.8, 5, 4.8)), ramp("58d8f0 8cecfc b4f8ff d8feff"), (x, y) -> y / 8.0);
    fill(c, cone(11.8, 13, 18, 2.6).and(ellipse(11.8, 18.4, 2.7, 2.9)), ramp("e0fcff f4ffff ffffff"), (x, y) -> (y - 12) / 3.4);
    c.px(17, 4, rgb("6ce4f4"));
    c.px(6, 3, rgb("30c8e4"));
    c.px(20, 6, rgb("b0f8ff"));
    c.px(3, 9, rgb("6ce4f4"));
    return c;
  }

  /** Golden compass whose red needle points to the next profile. */
  static Canvas compass() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, "341602", roundBox(10, 0.6, 13, 3, 1), GOLD, (x, y) -> 5 - (x - 10));
    part(c, "341602", ellipse(MID, 13, 10, 9.6), GOLD, (x, y) -> 5 - (x - MID + y - 13) * .16);
    clean(c, "6e3808", ellipse(MID, 13, 7, 6.8), ramp("b8c8d8 d8e4ec eef6fa ffffff"), (x, y) -> 2.8 - (x - MID + y - 13) * .1);
    for (int[] t : new int[][] {{11, 7}, {12, 7}, {11, 19}, {12, 19}, {5, 13}, {18, 13}}) {
      c.px(t[0], t[1], rgb("4c5870"));
    }
    Shape red = polygon(16.4, 7.8, 13.6, 14.4, 10.2, 11.2), gray = polygon(6.8, 18.4, 13.4, 14.6, 10, 11.4);
    clean(c, "38020e", red, ramp("a41424 dc2c3c ff6c74"), (x, y) -> 1.6);
    clean(c, "1c2030", gray, ramp("4c5468 8490a8 bcc8dc"), (x, y) -> 1.2);
    c.rect(11, 12, 2, 2, GOLD[6]);
    c.px(12, 13, GOLD[2]);
    c.px(5, 8, WHITE);
    c.px(6, 7, WHITE);
    return c;
  }

  /** Globe on a golden stand. */
  static Canvas globe() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape arm = ellipse(10.5, 10, 10.8, 10.4).without(ellipse(10.5, 10, 9.2, 8.8)).without((x, y) -> x < 11.5 - (y - 10) * .55);
    part(c, "341602", arm, GOLD, (x, y) -> 5.4 - y * .14);
    part(c, "341602", roundBox(9.6, 19, 13, 21, 0).and(roundBox(5.6, 21, 17.4, 22.2, 1)), GOLD, (x, y) -> 5 - (x - 6) * .2);
    Shape ball = ellipse(10, 10, 8, 8);
    clean(c, "04143a", ball, ramp("0c3c84 1860b8 2c88e4 50aefa 8cd2ff d8f2ff"), (x, y) -> 3.4 - (x - 10 + y - 10) * .16);
    Shape land = ellipse(6.6, 7, 3.4, 2.6).and(ellipse(8, 10, 2.2, 2.4)).and(ellipse(9.4, 14.4, 2, 3)).and(ellipse(14.4, 7.6, 2.8, 2.2)).and(ellipse(15.4, 12, 2.2, 2.8)).and(ellipse(12.4, 4, 2, 1));
    Shape inside = ellipse(10, 10, 7.6, 7.6);
    smooth(c, (x, y) -> land.contains(x, y) && inside.contains(x, y), ramp("146c28 1f9434 38c04c 74e468 b0f890"), (x, y) -> 2.8 - (x - 10 + y - 10) * .12);
    c.rect(5, 4, 2, 1, WHITE);
    c.px(4, 5, WHITE);
    return c;
  }

  /** Hourglass with running sand. */
  static Canvas hourglass() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape glass = (x, y) -> { double d = Math.abs(y - MID); return d <= 8 && Math.abs(x - MID) <= 1.2 + Math.pow(d / 8, 1.25) * 5.6; };
    clean(c, "0a1c24", glass, ramp("6c98ac a4ccdc d4f0f8 f4fcff"), (x, y) -> 2.6 - (x - 6) * .12);
    Shape sand = (x, y) -> glass.contains(x - 1, y) && glass.contains(x + 1, y) && (y > 7 && y < MID || y > 16.6 - (3.4 - Math.abs(x - MID)) * .55);
    smooth(c, sand, ramp("b06c14 dc9428 f8bc48 ffdc80"), (x, y) -> 2.6 - (x - 8) * .16);
    for (int y = 12; y < 17; y++) c.px(y % 2 == 0 ? 11 : 12, y, rgb("ffdc80"));
    part(c, "341602", roundBox(3, 1, 20, 3.4, 1), GOLD, (x, y) -> 5.6 - (x - 4) * .2);
    part(c, "341602", roundBox(3, 19.6, 20, 22, 1), GOLD, (x, y) -> 5 - (x - 4) * .2);
    for (int x : new int[] {4, 19}) {
      Decoration.outlined(c, rgb("341602"), l -> l.rect(x - (x > 10 ? 1 : 0), 5, 2, 13, GOLD[4]));
      c.rect(x - (x > 10 ? 1 : 0), 5, 1, 13, GOLD[6]);
    }
    c.rect(8, 5, 1, 3, WHITE);
    return c;
  }

  /** Rooster with a red comb, the opposite of the owl. */
  static Canvas rooster() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] red = ramp("7c0c18 b81c28 e83c40 ff7c78");
    part(c, "38020e", ellipse(8.4, 4.6, 2.6, 3).and(ellipse(12.4, 3.6, 2.6, 3)).and(ellipse(16, 5, 2.3, 2.8)).and(roundBox(7, 5, 17, 8, 1)), red, (x, y) -> 2.6 - (y - 2) * .2);
    Shape neck = (x, y) -> y >= 10 && y <= 22.4 && x >= 7.4 - (y - 10) * .1 && x <= 17.4 + (y - 10) * .42 - (y > 20 && ((int) x) % 4 == 0 ? 1.5 : 0) && (y < 21 || ((int) x) % 4 != 1);
    part(c, "3c1c04", neck, ramp("9c4c10 cc7420 f09c38 ffc468 ffe4a4"), (x, y) -> 3.4 - (y - 10) * .16 + (Math.floorMod((int) (x + y * .5), 4) == 0 ? -1 : 0));
    clean(c, "3c2c1c", ellipse(12, 10.4, 5.8, 5.4), ramp("d8c8b0 f0e4d0 fffaf0 ffffff"), (x, y) -> 2.6 - (x - 8) * .1 - (y - 8) * .1);
    part(c, "38020e", ellipse(8.2, 17, 2, 2.8), red, (x, y) -> 2.4 - (y - 15) * .2);
    part(c, "5c2c04", polygon(8.4, 8.4, 1.4, 11.8, 8.4, 14.2), ramp("c87808 f0a818 ffd048 fff09c"), (x, y) -> y < 11.8 ? 2.6 : 1);
    c.rect(11, 8, 3, 3, rgb("20120c"));
    c.px(11, 8, WHITE);
    c.px(13, 10, rgb("6c4c34"));
    c.rect(13, 12, 2, 1, rgb("ffb4a0"));
    return c;
  }

  /** Busy bee with a friendly face. */
  static Canvas bee() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] wing = ramp("78b4dc a8d8f4 d8f2ff ffffff");
    clean(c, "143048", ellipse(9, 5.6, 3.6, 4.6), wing, (x, y) -> 2.4 - (y - 4) * .16);
    clean(c, "143048", ellipse(15, 5.4, 4, 4.6), wing, (x, y) -> 2.8 - (y - 4) * .16);
    part(c, "1c1008", polygon(19.6, 12, 23, 14.4, 19.6, 16.6), ramp("2c1c10 4c3420"), (x, y) -> 1);
    Shape body = ellipse(11, 14.4, 9.6, 6.8);
    part(c, "2c1804", body, ramp("b86c08 e09418 f8bc30 ffdc58 fff09c"), (x, y) -> 3.8 - (y - 8) * .24);
    fill(c, (x, y) -> body.contains(x, y) && (Math.abs(x - 11.5 + (y - 14) * .08) <= 1.5 || Math.abs(x - 16.5 + (y - 14) * .16) <= 1.4), ramp("180e08 2c1c10 4c3420"), (x, y) -> 1.8 - (y - 9) * .12);
    c.rect(5, 12, 2, 3, rgb("180e08"));
    c.px(5, 12, WHITE);
    c.rect(3, 16, 2, 1, rgb("ff9c6c"));
    c.rect(6, 17, 2, 1, rgb("7c3c10"));
    c.px(5, 16, rgb("7c3c10"));
    c.px(8, 16, rgb("7c3c10"));
    for (int[] a : new int[][] {{5, 7}, {4, 6}, {3, 5}, {8, 7}, {7, 6}, {7, 5}}) {
      c.px(a[0], a[1], rgb("2c1804"));
    }
    c.rect(2, 4, 2, 2, rgb("2c1804"));
    c.rect(6, 3, 2, 2, rgb("2c1804"));
    return c;
  }

  /** Piggy bank with a golden coin. */
  static Canvas pig() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] pink = ramp("a43c5c d05c80 f084a4 ffacc4 ffd0dc fff0f4");
    clean(c, "3c1c02", ellipse(12.5, 4.6, 4, 4), GOLD, (x, y) -> 5.4 - (x - 12 + y - 4) * .3);
    c.rect(12, 3, 1, 4, GOLD[2]);
    c.rect(13, 3, 1, 4, GOLD[7]);
    for (int[] t : new int[][] {{22, 11}, {23, 12}, {22, 13}, {21, 12}}) {
      c.px(t[0], t[1], rgb("d05c80"));
    }
    for (int x : new int[] {6, 15}) part(c, "4c1428", roundBox(x, 18, x + 3, 22.4, .5), pink, (px, py) -> 1.6);
    part(c, "4c1428", polygon(6, 11, 6.4, 5.6, 11, 9), pink, (x, y) -> 2.2);
    Shape body = ellipse(12.4, 14, 9.2, 6.8);
    part(c, "4c1428", body, pink, (x, y) -> 4.2 - (y - 8) * .2 - (x - 12) * .04);
    part(c, "4c1428", roundBox(1.4, 12.6, 5.4, 17.4, 1.6), pink, (x, y) -> 3.6 - (y - 12) * .2);
    c.rect(2, 14, 1, 2, rgb("8c2c48"));
    c.rect(4, 14, 1, 2, rgb("8c2c48"));
    c.rect(7, 11, 2, 2, rgb("240a14"));
    c.px(7, 11, WHITE);
    c.rect(9, 8, 7, 1, rgb("4c1428"));
    c.rect(7, 15, 2, 1, rgb("ff7c9c"));
    return c;
  }

  /** Clock shortly before twelve, with fireworks around it. */
  static Canvas midnight() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[][] corner = {{3, 4}, {20, 4}, {3, 20}, {20, 20}};
    int[][] tones = {Burst.PINK, Burst.GREEN, Burst.BLUE, Burst.RED};
    for (int i = 0; i < 4; i++) {
      int x = corner[i][0], y = corner[i][1];
      int[] t = tones[i];
      for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
        c.px(x + d[0] * 2, y + d[1] * 2, t[2]);
        c.px(x + d[0] * 3, y + d[1] * 3, t[3]);
      }
      for (int[] d : new int[][] {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
        c.px(x + d[0], y + d[1], t[2]);
        c.px(x + d[0] * 2, y + d[1] * 2, t[3]);
      }
      c.px(x, y, WHITE);
    }
    part(c, "24103c", ellipse(MID, MID, 9.4, 9.4), GOLD, (x, y) -> 5.2 - (x - MID + y - MID) * .16);
    clean(c, "6e3808", ellipse(MID, MID, 6.8, 6.8), ramp("c8c0dc e4def0 f6f2fc ffffff"), (x, y) -> 2.8 - (x - MID + y - MID) * .1);
    int dark = rgb("241c44");
    c.rect(11, 5, 2, 1, dark);
    c.rect(11, 18, 2, 1, dark);
    c.rect(5, 11, 1, 2, dark);
    c.rect(18, 11, 1, 2, dark);
    for (int[] t : new int[][] {{15, 6}, {17, 8}, {17, 15}, {15, 17}, {8, 17}, {6, 15}, {6, 8}}) {
      c.px(t[0], t[1], rgb("9088b0"));
    }
    c.rect(11, 8, 2, 5, dark);
    for (int[] t : new int[][] {{11, 11}, {10, 10}, {10, 9}, {9, 8}, {9, 7}, {8, 6}}) {
      c.px(t[0], t[1], rgb("dc2c3c"));
    }
    c.rect(11, 11, 2, 2, GOLD[4]);
    c.px(11, 11, GOLD[7]);
    return c;
  }

  /** Page of a calendar with a green check mark. */
  static Canvas calendar() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "20242c", roundBox(2, 4, 21, 22, 1.6), ramp("a8b4c4 ccd4e0 eaf0f6 ffffff"), (x, y) -> 3.6 - (y - 6) * .08 - (x - 3) * .03);
    part(c, "38020e", roundBox(2, 3, 21, 8, 1.6), ramp("8c1020 c02030 e84048 ff8080"), (x, y) -> 2.8 - (y - 3) * .32);
    for (int x : new int[] {6, 15}) {
      Decoration.outlined(c, rgb("20242c"), l -> l.rect(x, 1, 2, 4, rgb("c4ccdc")));
      c.rect(x, 1, 1, 4, WHITE);
    }
    for (int y = 11; y <= 20; y += 3) for (int x = 4; x <= 19; x += 3) c.rect(x, y, 2, 1, rgb("b4c0d0"));
    Shape check = line(6.6, 14.6, 10.4, 18.4, 3.2).and(line(10.4, 18.4, 18, 10.4, 3.2));
    part(c, "0a3414", check, ramp("14782c 24a840 48d460 9cf8a0"), (x, y) -> 2.6 - (y - 12) * .12);
    return c;
  }

  private static Shape heart(double x, double y, double k) {
    Shape tip = (px, py) -> py >= y && py <= y + 9 * k && Math.abs(px - x) <= 7 * k * Math.pow(Math.max(0, 1 - (py - y) / (9 * k)), .68);
    return ellipse(x - 3.4 * k, y - .4 * k, 3.7 * k, 3.7 * k).and(ellipse(x + 3.4 * k, y - .4 * k, 3.7 * k, 3.7 * k)).and(tip);
  }

  /** Two hearts that belong together. */
  static Canvas halves() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, "04143a", heart(15.6, 6, .96), ramp("0c3c84 1860b8 2c88e4 50aefa 8cd2ff c4ecff"), (x, y) -> 4.4 - (x - 11) * .12 - (y - 2) * .16);
    c.rect(18, 3, 2, 1, WHITE);
    c.px(20, 4, rgb("c4ecff"));
    part(c, "38020e", heart(8.6, 11.6, 1.12), ramp("6c0818 9c1228 cc1c38 ec3450 fc5c70 ff94a0"), (x, y) -> 4.5 - (x - 2) * .13 - (y - 7) * .14);
    fill(c, line(2.6, 12, 3, 9.6, 1.8).and(line(3, 9.6, 4.8, 8.4, 1.5)), ramp("ffd4da ffffff"), (x, y) -> 1.6);
    Decoration.sparkle(c, 20, 18, 2, WHITE, rgb("ffd4da"));
    return c;
  }

  /** Violet present with a golden bow. */
  static Canvas gift() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] violet = ramp("341064 541c98 7c34cc a45cf0 cc98ff");
    part(c, "1c0438", roundBox(3, 11, 20, 22, .6), violet, (x, y) -> 3.2 - (y - 11) * .14 - (x - 4) * .06);
    part(c, "1c0438", roundBox(1.6, 7.6, 21.4, 11.4, .8), violet, (x, y) -> 4 - (y - 8) * .3 - (x - 4) * .04);
    part(c, "341602", (x, y) -> Math.abs(x - MID) <= 2 && y >= 7.6 && y <= 22, GOLD, (x, y) -> 5 - (x - 10) * .5 - (y > 11 ? .8 : 0));
    Shape loops = ellipse(7.4, 4.6, 4, 2.8).without(ellipse(7, 4.6, 1.8, 1)).and(ellipse(15.6, 4.6, 4, 2.8).without(ellipse(16, 4.6, 1.8, 1)));
    part(c, "341602", loops, GOLD, (x, y) -> 5.4 - (y - 2) * .5);
    part(c, "341602", roundBox(10, 4, 13, 7.4, 1), GOLD, (x, y) -> 6 - (y - 4) * .5);
    c.rect(4, 13, 1, 4, rgb("e4c4ff"));
    c.px(4, 18, rgb("e4c4ff"));
    return c;
  }

  /** Star with sunglasses. */
  static Canvas celebrity() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, "341602", Shape.star(MID, 12.8, 11.9, 6.2), GOLD, (x, y) -> 5.4 - (x - MID + y - 10) * .13);
    int black = rgb("16161c");
    c.rect(5, 10, 14, 1, black);
    c.rect(5, 11, 6, 3, black);
    c.rect(13, 11, 6, 3, black);
    c.rect(6, 14, 4, 1, black);
    c.rect(14, 14, 4, 1, black);
    for (int x : new int[] {6, 14}) {
      c.px(x, 11, rgb("8cd2ff"));
      c.px(x + 1, 11, rgb("50aefa"));
      c.px(x, 12, rgb("50aefa"));
    }
    c.rect(10, 16, 4, 1, rgb("6e3808"));
    c.px(14, 15, rgb("6e3808"));
    Decoration.sparkle(c, 21, 3, 2, WHITE, rgb("fff2b0"));
    Decoration.sparkle(c, 2, 4, 1, WHITE, rgb("fff2b0"));
    return c;
  }
}
