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

import java.util.Map;

/** Badges for goals that take a while: long streaks, many profiles, servers, hours, tasks, coins, visitors, and presents. */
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

  /** Blue fire of the souls with a golden crown, for a very long streak. */
  static Canvas soulFlame() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tongue = (x, y) -> y >= 1 && y <= 15 && Math.abs(x - MID - Math.sin((15 - y) / 4.5) * 2.2) <= 7.4 * Math.pow((y - 1) / 14, .95) + .4;
    Shape fire = tongue.and(ellipse(MID, 15, 8.4, 7.2)).and(cone(4.4, 6, 15, 2.4)).and(cone(19, 8, 16, 2));
    clean(c, "02122c", fire, ramp("0a3c84 0c5cb4 1484dc 34b4f4 7cdcfc c4f8ff"), (x, y) -> 4.9 - y / 6.4 + (11 - x) * .09);
    smooth(c, cone(11.8, 7, 16, 5.2).and(ellipse(11.7, 16.4, 5.2, 5)), ramp("34b4f4 6cd4fc a4ecff d4faff"), (x, y) -> (y - 5) / 4.4);
    smooth(c, cone(11.8, 12, 18, 3).and(ellipse(11.8, 17.6, 3, 3.2)), ramp("d4faff f4ffff ffffff"), (x, y) -> (y - 11) / 3.0);
    for (int[] spark : new int[][] {{17, 3, 1}, {5, 2, 1}, {20, 5, 0}, {2, 7, 0}, {21, 10, 1}}) {
      c.px(spark[0], spark[1], rgb(spark[2] == 1 ? "c4f8ff" : "34b4f4"));
    }
    return c;
  }

  /** Golden compass whose red needle points to the next profile. */
  static Canvas compass() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "341602", ellipse(MID, 2.4, 2.4, 2.2).without(ellipse(MID, 2.2, .9, .8)), GOLD, (x, y) -> 5);
    clean(c, "341602", ellipse(MID, 13.4, 9.8, 9.4), GOLD, (x, y) -> 5 - (x - MID + y - 13) * .17);
    clean(c, "6e3808", ellipse(MID, 13.4, 7, 6.8), ramp("0c2c5c 14447c 1c5c9c 3480c0"), (x, y) -> 2.4 - (x - MID + y - 13) * .1);
    for (int[] mark : new int[][] {{11, 7}, {12, 7}, {11, 19}, {12, 19}, {5, 13}, {18, 13}}) {
      c.px(mark[0], mark[1], rgb("a8dcff"));
    }
    clean(c, "04142c", polygon(17.4, 7, 13.8, 15, 9.8, 11), ramp("b01828 f03848 ff9098"), (x, y) -> x + y < 24.5 ? 2 : 1);
    clean(c, "04142c", polygon(6, 19.6, 13.6, 15.2, 9.6, 11.2), ramp("98a8c0 dce8f4 ffffff"), (x, y) -> x + y < 24.5 ? 2 : 1);
    c.rect(11, 12, 2, 2, GOLD[6]);
    c.px(12, 13, GOLD[2]);
    c.px(4, 9, WHITE);
    c.px(5, 7, WHITE);
    c.px(6, 6, WHITE);
    return c;
  }

  // --- hours ---

  private static final String[] HOURS = {"10", "50", "100", "250", "500"};
  private static final Map<Character, String[]> DIGITS = Map.of(
      '0', new String[] {"###", "#.#", "#.#", "#.#", "#.#", "###"},
      '1', new String[] {".#", "##", ".#", ".#", ".#", ".#"},
      '2', new String[] {"###", "..#", "..#", "###", "#..", "###"},
      '5', new String[] {"###", "#..", "##.", "..#", "..#", "##."});

  /** Medal with a number of hours. Every level is made of a better material: copper, iron, gold, diamond, and netherite. */
  static Canvas medal(int level) {
    int[] metal = ramp(new String[] {"5c2410 8c3c1c b8582c dc7c48 f0a070 ffc8a0 ffe4cc", "3c404c 5c6474 8890a4 b0b8c8 d0d8e4 eef2f8 ffffff",
        "6e3808 a8680e dc9820 f8c040 ffdc68 fff09c fffde4", "084c5c 0c7c8c 18b0b8 40dcd8 84f4ec c4fffa ffffff", "14101c 281e34 3c3048 544860 706480 9488a4 c8bcd8"}[level - 1]);
    String outline = new String[] {"2c1008", "1c202c", "341602", "04242c", "08040c"}[level - 1];
    int[] cloth = ramp(new String[] {"2c5c1c 48902c 6cbc48 a4e07c", "14387c 2458b8 4484e8 88b8ff", "8c1024 c81c34 ec4050 ff8088", "4c148c 7428c8 a050f0 cc98ff", "a06808 dc9c18 ffc83c ffe890"}[level - 1]);
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, outline, polygon(5.4, -.6, 17.6, -.6, 17.6, 5, 13.6, 9, 9.4, 9, 5.4, 5), cloth, (x, y) -> 2.8 - (x - 6) * .12);
    c.rect(10, 0, 3, 8, level == 5 ? rgb("5c2c8c") : rgb("fff4ec"));
    c.rect(12, 0, 1, 8, level == 5 ? rgb("3c1864") : rgb("d8c8c4"));
    clean(c, outline, ellipse(MID, 14.6, 8.7, 8.4), metal, (x, y) -> 4.6 - (x - MID + y - 14) * .17);
    clean(c, outline, ellipse(MID, 14.6, 6.9, 6.6), metal, (x, y) -> 3.4 - (x - MID + y - 14) * .06);
    String hours = HOURS[level - 1];
    int width = -1;
    for (char digit : hours.toCharArray()) {
      width += DIGITS.get(digit)[0].length() + 1;
    }
    int left = 12 - (width + 1) / 2;
    int ink = level == 5 ? rgb("ffd860") : rgb(outline);
    for (char digit : hours.toCharArray()) {
      String[] rows = DIGITS.get(digit);
      for (int y = 0; y < rows.length; y++) {
        for (int x = 0; x < rows[y].length(); x++) {
          if (rows[y].charAt(x) == '#') {
            c.px(left + x, 12 + y, ink);
          }
        }
      }
      left += rows[0].length() + 1;
    }
    c.px(6, 9, WHITE);
    c.px(5, 10, WHITE);
    if (level > 2) {
      Decoration.sparkle(c, 20, 8, 2, WHITE, metal[5]);
    }
    if (level > 3) {
      Decoration.sparkle(c, 3, 20, 2, WHITE, metal[5]);
    }
    return c;
  }

  // --- reputation ---

  /** Every level of the heart is finer: small and pink, red, golden, a diamond with a crown, and one with wings. */
  static Canvas reputation(int level) {
    Canvas c = new Canvas(SIZE, SIZE);
    int[][] tones = {ramp("a83c64 dc6890 ff98b8 ffc4d8 ffe4ee"), ramp("6c0818 9c1228 cc1c38 ec3450 fc5c70 ff94a0"), GOLD,
        ramp("0c5c74 1890a8 34c4d4 78e8ec b4faf8 e8ffff"), ramp("5c1494 9c28d0 dc48e4 ff78c8 ffb8d8 ffecf4")};
    String outline = new String[] {"4c1428", "38020e", "341602", "04283c", "24083c"}[level - 1];
    double size = new double[] {1.02, 1.42, 1.42, 1.28, 1.02}[level - 1];
    double top = new double[] {8.4, 7.4, 7.4, 10.4, 10}[level - 1];
    if (level == 5) {
      int[] feathers = ramp("a8b4e0 ccd8f8 eef4ff ffffff");
      for (int side : new int[] {-1, 1}) {
        Shape wing = line(MID + side * 5, 14, MID + side * 10.4, 5, 3.4).and(line(MID + side * 5, 15, MID + side * 10.8, 9.4, 3)).and(line(MID + side * 5, 16, MID + side * 9.6, 13.4, 2.8));
        clean(c, "2c3468", wing, feathers, (x, y) -> 2.6 - (y - 6) * .12 + (Math.floorMod(x + y, 4) == 0 ? -1 : 0));
      }
    }
    Shape heart = heart(MID, top, size);
    double light = level == 3 ? 5.6 : 4.3;
    clean(c, outline, heart, tones[level - 1], (x, y) -> light - (x - 4) * .11 - (y - top + 4) * .13);
    if (level == 4) {
      // Cut edges of the diamond.
      for (int[] edge : new int[][] {{11, 11}, {12, 11}, {10, 12}, {13, 12}, {9, 13}, {14, 13}, {8, 12}, {15, 12}}) {
        c.px(edge[0], edge[1] + 1, tones[3][5]);
      }
    }
    fill(c, line(MID - size * 5.4, top + size, MID - size * 5, top - size * 1.2, 1.7).and(line(MID - size * 5, top - size * 1.2, MID - size * 3.4, top - size * 2.6, 1.6)),
        ramp("ffffff"), (x, y) -> 0);
    if (level >= 4) {
      Shape crown = polygon(6.4, 1, 9.4, 3.4, MID, -.6, 13.6, 3.4, 16.6, 1, 15.6, 6.6, 7.4, 6.6);
      clean(c, "341602", crown, GOLD, (x, y) -> 6.2 - y * .4);
      c.px(9, 5, rgb("e83048"));
      c.px(14, 5, rgb("3c98f8"));
      c.rect(11, 5, 2, 1, rgb("48d068"));
    }
    if (level == 3 || level == 4) {
      Decoration.sparkle(c, 21, level == 3 ? 3 : 5, 2, WHITE, rgb("fff2b0"));
      Decoration.sparkle(c, 2, 19, 2, WHITE, rgb("fff2b0"));
    }
    return c;
  }

  /** Three colorful bursts, like in the night of the new year. */
  static Canvas firework() {
    Canvas c = new Canvas(SIZE, SIZE);
    Decoration.outlined(c, rgb("1c0c34"), layer -> {
      burst(layer, 12, 9, 9, Burst.PINK, Burst.GOLD);
      burst(layer, 5, 18, 5, Burst.BLUE, Burst.BLUE);
      burst(layer, 18, 19, 4, Burst.GREEN, Burst.GREEN);
    });
    return c;
  }

  /** Rays around a bright middle. Every second one is shorter and has the other colors. */
  private static void burst(Canvas c, int cx, int cy, int radius, int[] tones, int[] others) {
    int rays = radius > 6 ? 16 : 8;
    for (int ray = 0; ray < rays; ray++) {
      double angle = Math.TAU * ray / rays;
      boolean shorter = ray % 2 == 1;
      double end = shorter && rays > 8 ? radius * .68 : radius;
      int[] ramp = shorter ? others : tones;
      for (double far = 1.5; far <= end; far += .5) {
        double part = far / end;
        c.px((int) Math.round(cx + Math.cos(angle) * far), (int) Math.round(cy + Math.sin(angle) * far), ramp[part > .84 ? 3 : part > .5 ? 2 : 1]);
      }
    }
    int core = radius > 6 ? 3 : 1;
    fill(c, ellipse(cx, cy, core * .8, core * .8), ramp("ffe890 ffffff"), (x, y) -> 1.4);
  }

  /** Page of a calendar with a big seven and a green check mark. */
  static Canvas calendar() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "20242c", roundBox(1.6, 4, 20.4, 22, 1.6), ramp("a8b4c8 ccd6e4 eef3f8 ffffff"), (x, y) -> 3.7 - (y - 6) * .05);
    clean(c, "38020e", roundBox(1.6, 3, 20.4, 8, 1.6), ramp("8c1020 c42434 f04c54 ff9090"), (x, y) -> 2.9 - (y - 3) * .3);
    for (int x : new int[] {5, 14}) {
      Decoration.outlined(c, rgb("20242c"), layer -> layer.rect(x, 1, 2, 4, rgb("b4bed0")));
      c.rect(x, 1, 1, 4, WHITE);
    }
    int ink = rgb("2c3a5c");
    c.rect(6, 11, 8, 2, ink);
    c.rect(12, 13, 2, 2, ink);
    c.rect(10, 15, 2, 2, ink);
    c.rect(9, 17, 2, 3, ink);
    part(c, "0a3414", line(14.6, 18, 17, 20.4, 2.8).and(line(17, 20.4, 21.6, 15, 2.8)), ramp("1c9034 38cc54 94f8a0"), (x, y) -> 1.7);
    return c;
  }

  private static Shape heart(double x, double y, double k) {
    Shape tip = (px, py) -> py >= y && py <= y + 9 * k && Math.abs(px - x) <= 7 * k * Math.pow(Math.max(0, 1 - (py - y) / (9 * k)), .68);
    return ellipse(x - 3.4 * k, y - .4 * k, 3.7 * k, 3.7 * k).and(ellipse(x + 3.4 * k, y - .4 * k, 3.7 * k, 3.7 * k)).and(tip);
  }

  /** A pink and a blue heart that hold together with a golden ring. */
  static Canvas hearts() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "04143a", heart(15.8, 6, .98), ramp("0c3c84 1864c0 3494ec 64bcfc a8deff e4f8ff"), (x, y) -> 4.5 - (x - 11) * .13 - (y - 2) * .17);
    c.rect(12, 3, 2, 1, WHITE);
    clean(c, "3c0420", heart(8.4, 11.4, 1.1), ramp("8c0c40 c81c5c f04484 ff7cac ffb4d0 ffe4ee"), (x, y) -> 4.5 - (x - 2) * .14 - (y - 7) * .15);
    c.rect(3, 9, 2, 1, WHITE);
    c.rect(2, 10, 1, 2, WHITE);
    Decoration.sparkle(c, 20, 18, 2, WHITE, rgb("ffd4e4"));
    Decoration.sparkle(c, 3, 3, 1, WHITE, rgb("d4ecff"));
    return c;
  }

  /** Smiling star with sunglasses. */
  static Canvas celebrity() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "341602", Shape.star(MID, 12.9, 12.2, 6.8), GOLD, (x, y) -> 5.6 - (x - MID + y - 10) * .13);
    int black = rgb("14141c");
    c.rect(4, 9, 16, 2, black);
    for (int left : new int[] {5, 13}) {
      c.rect(left, 10, 6, 4, black);
      c.rect(left + 1, 14, 4, 1, black);
      c.rect(left + 1, 10, 2, 1, rgb("a8e4ff"));
      c.rect(left + 1, 11, 1, 1, rgb("4c9cec"));
      c.px(left + 4, 12, rgb("38406c"));
    }
    int mouth = rgb("6e3808");
    c.rect(10, 17, 4, 1, mouth);
    c.px(9, 16, mouth);
    c.px(14, 16, mouth);
    Decoration.sparkle(c, 21, 3, 2, WHITE, rgb("fff2b0"));
    Decoration.sparkle(c, 2, 3, 1, WHITE, rgb("fff2b0"));
    return c;
  }

  // --- presents ---

  /** Every level of presents is bigger and finer than the one before: a parcel, three boxes, and one full of stars. */
  static Canvas present(int level) {
    return switch (level) {
      case 1 -> parcel();
      case 2 -> box(3, 9, "06280e", "0c4c1c 187c30 30ac4c 68d87c b4f8bc", "7c8898 b8c4d0 e8f0f8 ffffff", 0);
      case 3 -> box(2, 8, "04143a", "0c2c74 1850b0 2c80e4 60b0fc b4deff", "8c1024 d42840 ff6070 ffb0b4", 1);
      case 4 -> box(1, 7, "3c1c02", "98560e d08820 f8bc38 ffe070 fff8c8", "5c0c84 9c2ccc d068f8 f0b8ff", 2);
      default -> galaxy();
    };
  }

  /** Small brown parcel with a string around it. */
  private static Canvas parcel() {
    Canvas c = new Canvas(SIZE, SIZE);
    clean(c, "2c1808", roundBox(3, 9, 20, 21, .8), ramp("7c4c24 a87040 cc9860 e8bc88 f8dcb0"), (x, y) -> 3.3 - (y - 9) * .12 - (x - 4) * .05);
    int string = rgb("f8f0e0");
    int shade = rgb("a89078");
    c.rect(11, 9, 1, 12, string);
    c.rect(12, 9, 1, 12, shade);
    c.rect(3, 14, 18, 1, string);
    c.rect(3, 15, 18, 1, shade);
    clean(c, "2c1808", ellipse(8.4, 6.6, 3, 1.9).without(ellipse(8.2, 6.6, 1.4, .6)).and(ellipse(15, 6.6, 3, 1.9).without(ellipse(15.2, 6.6, 1.4, .6))), ramp("a89078 f8f0e0 ffffff"), (x, y) -> 1.6);
    c.rect(11, 7, 2, 2, string);
    clean(c, "38020e", heart(6.8, 11.6, .3), ramp("e83048"), (x, y) -> 0);
    return c;
  }

  /**
   * Box with a lid and a ribbon.
   *
   * @param left left edge of the lid
   * @param top upper edge of the lid
   * @param stars number of sparkles around it
   */
  private static Canvas box(int left, int top, String outline, String paper, String ribbon, int stars) {
    Canvas c = new Canvas(SIZE, SIZE);
    int right = 23 - left;
    int[] tones = ramp(paper);
    int[] band = ramp(ribbon);
    clean(c, outline, roundBox(left + 1, top + 4, right - 1, 22, .6), tones, (x, y) -> 2.7 - (y - top - 4) * .1 - (x - 4) * .05);
    clean(c, outline, roundBox(left, top, right, top + 4, .8), tones, (x, y) -> 3.7 - (y - top) * .3 - (x - 4) * .03);
    for (int[] dot : new int[][] {{left + 3, top + 7}, {right - 4, top + 7}, {left + 5, top + 11}, {right - 6, top + 11}}) {
      c.px(dot[0], dot[1], tones[4]);
    }
    clean(c, outline, (x, y) -> Math.abs(x - MID) <= 1.6 && y >= top && y <= 22, band, (x, y) -> x < MID ? 2.6 : 1.4);
    int bow = top - 3;
    Shape loops = ellipse(7.6, bow, 4.2, 2.9).without(ellipse(7.2, bow, 1.8, 1)).and(ellipse(15.4, bow, 4.2, 2.9).without(ellipse(15.8, bow, 1.8, 1)));
    clean(c, outline, loops, band, (x, y) -> 2.9 - (y - bow + 2) * .35);
    clean(c, outline, roundBox(10, bow - 1, 13, bow + 2, 1), band, (x, y) -> 3 - (y - bow) * .5);
    if (stars > 0) {
      Decoration.sparkle(c, 21, 4, 2, WHITE, rgb("fff2b0"));
    }
    if (stars > 1) {
      Decoration.sparkle(c, 2, 3, 2, WHITE, rgb("fff2b0"));
      Decoration.sparkle(c, 20, 15, 1, WHITE, WHITE);
    }
    return c;
  }

  /** Open box from the night sky. Light and colorful stars rise out of it. */
  private static Canvas galaxy() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] light = ramp("ffb040 ffd860 fff4a8 ffffff");
    for (int ray : new int[] {-2, -1, 0, 1, 2}) {
      for (int y = 1 + Math.abs(ray) * 2; y < 12; y++) {
        double x = MID + ray * (12.6 - y) * .5;
        c.rect((int) Math.round(x), y, ray == 0 ? 2 : 1, 1, light[y > 9 ? 3 : y > 6 ? 2 : y > 3 ? 1 : 0]);
      }
    }
    clean(c, "ffd860", ellipse(MID, 11, 7.6, 2.4), ramp("fff4a8 ffffff"), (x, y) -> 1.4);
    int[] night = ramp("140c44 28187c 4830b4 7c58e4 b094ff");
    clean(c, "0c0628", roundBox(2.4, 12, 20.6, 22, .6), night, (x, y) -> 2.4 - (y - 12) * .1 + Math.sin(x * .7 + y * .5) * .8);
    // Its lid leans against the side.
    clean(c, "0c0628", roundBox(1, 10.6, 22, 13, .6).without(roundBox(5, 0, 18, 11.4, 0)), night, (x, y) -> 3.4);
    clean(c, "341602", (x, y) -> Math.abs(x - MID) <= 1.6 && y >= 13 && y <= 22, GOLD, (x, y) -> x < MID ? 6 : 4);
    for (int[] star : new int[][] {{5, 15}, {7, 18}, {4, 20}, {8, 21}, {16, 15}, {18, 18}, {15, 20}}) {
      c.px(star[0], star[1], WHITE);
    }
    Decoration.sparkle(c, 6, 18, 2, WHITE, rgb("b094ff"));
    Decoration.sparkle(c, 17, 17, 2, WHITE, rgb("b094ff"));
    clean(c, "3c0420", Shape.star(4.6, 5.4, 4.2, 2), ramp("e03888 ff80b8 ffd0e4"), (x, y) -> 1.9 - (x + y - 11) * .2);
    clean(c, "04143a", Shape.star(18.6, 5.2, 4.4, 2.1), ramp("1c74d8 58b8fc c0ecff"), (x, y) -> 1.9 - (x + y - 22) * .2);
    clean(c, "341602", Shape.star(MID, 4.4, 4.6, 2.2), GOLD, (x, y) -> 5.6);
    return c;
  }
}
