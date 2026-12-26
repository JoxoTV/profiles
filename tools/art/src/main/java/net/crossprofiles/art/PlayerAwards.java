package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.cone;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.fill;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.play;
import static net.crossprofiles.art.Shape.roundBox;

/** Badges for things that players do: writing, coming back, being liked, testing, making videos, designing, and winning. */
final class PlayerAwards {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;
  private static final int WHITE = rgb("ffffff");
  private static final int[] GOLD = ramp("6e3808 98560e c47a1a e69e2a fabe40 ffd85e fff09c fffde4");

  private PlayerAwards() {
  }

  /** One part with its own outline. */
  private static void part(Canvas c, String outline, Shape shape, int[] tones, Shape.Tone tone) {
    Decoration.outlined(c, rgb(outline), layer -> fill(layer, shape, tones, tone));
  }

  /** Blue speech bubble with three dots, like somebody who is writing. */
  static Canvas chatterbox() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tail = (x, y) -> y > 14 && y <= 22 && x >= 3.6 + (y - 14) * .1 && x <= 12.5 - (y - 14) * .95;
    Shape bubble = ellipse(MID, 10, 10.8, 8.4).and(tail);
    part(c, "04143a", bubble, ramp("0c3c84 1860b8 2c88e4 50aefa 8cd2ff d8f2ff"), (x, y) -> 4.5 - (y - 2) / 4.6 - (x - MID) * .05);
    for (int x : new int[] {5, 10, 15}) {
      c.rect(x, 9, 3, 3, WHITE);
      c.rect(x, 12, 3, 1, rgb("0c3c84"));
    }
    return c;
  }

  /** Fire with three layers of heat and a few sparks. */
  static Canvas flame() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tongue = (x, y) -> y >= 1 && y <= 15
        && Math.abs(x - MID - Math.sin((15 - y) / 4.5) * 2.2) <= 7.4 * Math.pow((y - 1) / 14, .95) + .4;
    Shape fire = tongue.and(ellipse(MID, 15.4, 8, 6.9)).and(cone(4.8, 7, 15, 2.2)).and(cone(18.6, 9, 16, 1.8));
    part(c, "3a0a04", fire, ramp("8e1c0c c0301a e04a20 f46c28 ff8c38 ffae58"), (x, y) -> 4.6 - y / 7.0 + (11 - x) * .08);
    fill(c, cone(11.8, 8, 16, 5).and(ellipse(11.7, 16.8, 5, 4.8)), ramp("f08820 f8a828 ffc83c ffe060"), (x, y) -> y / 8.0);
    fill(c, cone(11.8, 13, 18, 2.6).and(ellipse(11.8, 18.4, 2.7, 2.9)), ramp("ffe470 fff4a8 ffffff"), (x, y) -> (y - 12) / 3.4);
    c.px(17, 4, rgb("ffb040"));
    c.px(6, 3, rgb("ff8030"));
    c.px(20, 6, rgb("ffd860"));
    return c;
  }

  /** Full red heart with a bright streak of light along its left side. */
  static Canvas heart() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape tip = (x, y) -> y >= 8 && y <= 21.8 && Math.abs(x - MID) <= 10.9 * Math.pow(1 - (y - 8) / 14, .66);
    Shape heart = ellipse(6.3, 7.6, 5.6, 5.8).and(ellipse(16.7, 7.6, 5.6, 5.8)).and(tip);
    part(c, "38020e", heart, ramp("6c0818 9c1228 cc1c38 ec3450 fc5c70 ff94a0"), (x, y) -> 4.3 - (x - 4) * .1 - (y - 3) * .12);
    Shape streak = line(3.4, 10.4, 3.8, 7, 1.9).and(line(3.8, 7, 6.6, 4.4, 1.9));
    fill(c, streak, ramp("ffd4da ffffff"), (x, y) -> 1.6);
    c.rect(4, 13, 2, 2, rgb("ffd4da"));
    return c;
  }

  /** Black clapperboard with white stripes and a button that starts the video. */
  static Canvas clapperboard() {
    Canvas c = new Canvas(SIZE, SIZE);
    String outline = "000000";
    part(c, outline, roundBox(1, 10, 22, 22, 1.4), ramp("131318 1e1e25 2b2b34 3c3c48 5c5c6c 9494a6"), (x, y) -> 3.9 - (y - 10) / 4.2);
    Decoration.outlined(c, rgb(outline), layer -> {
      ArtRandom random = new ArtRandom(5);
      for (int x = 1; x <= 22; x++) {
        // The open arm rises to the right, with slanted stripes.
        double middle = 7.4 - (x - 1) / 21.0 * 4.6;
        for (int y = (int) Math.ceil(middle - 2.2); y <= middle + 2.2; y++) {
          boolean light = Math.floorMod(x + (int) (y - middle), 7) < 4;
          layer.px(x, y, rgb(light ? random.next() < .2 ? "d4d4de" : "ffffff" : random.next() < .3 ? "3c3c48" : "26262e"));
        }
      }
    });
    c.rect(2, 8, 3, 2, rgb("b8b8c8"));
    fill(c, play(8.5, 16, 7.5), ramp("e0e0ea ffffff"), (x, y) -> 1.4);
    // Red light of a running recording.
    c.rect(3, 12, 2, 2, rgb("ff3c4c"));
    c.px(3, 12, rgb("ffb0b8"));
    return c;
  }

  /** Wooden palette with five colors and a brush. */
  static Canvas palette() {
    Canvas c = board();
    c.over(brush());
    return c;
  }

  static Canvas board() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape board = ellipse(10.5, 13.5, 9.8, 8).without(ellipse(13.5, 18, 2.1, 1.7));
    part(c, "2c1608", board, ramp("8c5a2c b07a40 d09c5c e8bc80 f8dcac"), (x, y) -> 3.6 - (y - 6) / 6.0);
    double[][] places = {{4, 13}, {7.4, 9}, {12.6, 8.6}, {5.4, 17.4}, {17, 12.6}};
    String[] colors = {"8c1420 e03040 ff8c90", "a86808 f8c030 fff098", "146c30 34b850 98f0a0", "143c98 3880f0 98ccff", "581c94 a050e8 dcb0ff"};
    for (int i = 0; i < places.length; i++) {
      fill(c, ellipse(places[i][0], places[i][1], 1.9, 1.7), ramp(colors[i]), (x, y) -> 1.4);
    }
    return c;
  }

  static Canvas brush() {
    return brush("8c1420 e03040 ff8c90");
  }

  /** Brush with this paint on its tip. */
  static Canvas brush(String paint) {
    Canvas c = new Canvas(SIZE, SIZE);
    String outline = "160a04";
    part(c, outline, line(21.4, 1.6, 14, 9.6, 2.2), ramp("7a3010 a84c1c d8742c f8a854"), (x, y) -> 2.3);
    part(c, outline, line(13.4, 10.2, 12, 11.8, 2.6), ramp("6c7484 a0a8b8 dce4f0"), (x, y) -> 1.6);
    part(c, outline, line(11, 12.8, 9.4, 14.6, 2.7), ramp(paint), (x, y) -> 1.3);
    return c;
  }

  /** Glass flask with a bubbling green potion, for everybody who tested early versions. */
  static Canvas flask() {
    Canvas c = new Canvas(SIZE, SIZE);
    String outline = "0a1c24";
    Shape body = cone(MID, 1, 21, 9.4).without((x, y) -> y < 8).and(roundBox(9, 3, 14, 10, 0)).and(roundBox(2.6, 18, 20.4, 22, 2));
    part(c, outline, body, ramp("5a8ca0 8cbcd0 bce0ec e4f8fc"), (x, y) -> 2.4 - (x - 6) * .1);
    // The surface of the potion moves a little up and down.
    Shape potion = (x, y) -> y >= 12.5 + Math.sin(x * .9) * .8 && body.contains(x - 1, y) && body.contains(x + 1, y) && y < 21.6;
    fill(c, potion, ramp("146c28 1f9434 38c04c 74e468 c0fc98"), (x, y) -> 3.7 - (y - 12) / 4.4 - (x - MID) * .1);
    part(c, outline, roundBox(7.6, 1, 15.4, 3, .8), ramp("8c5a2c b87c40 dca464 f8d49c"), (x, y) -> 2.6 - (x - 8) * .16);
    int[][] bubbles = {{9, 16}, {13, 14}, {15, 18}, {11, 19}};
    for (int[] bubble : bubbles) {
      c.rect(bubble[0], bubble[1], 2, 2, rgb("a4f484"));
      c.px(bubble[0], bubble[1], WHITE);
    }
    c.rect(10, 5, 1, 5, WHITE);
    c.px(12, 9, rgb("a4f484"));
    c.px(12, 6, rgb("a4f484"));
    Decoration.sparkle(c, 20, 6, 2, WHITE, rgb("c0fc98"));
    return c;
  }

  /** Golden cup with two handles on a dark base. */
  static Canvas trophy() {
    Canvas c = new Canvas(SIZE, SIZE);
    String outline = "341602";
    Shape handles = ellipse(5, 7, 4.2, 4.2).without(ellipse(5, 7, 2, 2.1)).and(ellipse(18, 7, 4.2, 4.2).without(ellipse(18, 7, 2, 2.1)));
    part(c, outline, handles, GOLD, (x, y) -> 4.4 - (y - 3) * .35);
    part(c, outline, roundBox(10, 13, 13, 19, 0), GOLD, (x, y) -> 4 - (x - 10) * .7);
    Shape cup = (x, y) -> y >= 1.5 && y <= 14.5
        && Math.abs(x - MID) <= (y < 7 ? 6.6 : 6.6 * Math.sqrt(1 - Math.pow((y - 7) / 8, 2)));
    part(c, outline, cup, GOLD, (x, y) -> 5.6 - (y - 2) / 5.0 - Math.abs(x - 9) * .22);
    part(c, "14080a", roundBox(6, 18, 17, 22, 1), ramp("2c1a30 4a2e50 6c4a74 9470a0"), (x, y) -> 2.6 - (y - 18) * .4);
    fill(c, (x, y) -> Math.abs(x - MID) + Math.abs(y - 7) * .9 <= 3.2, ramp("ffffff fffde4"), (x, y) -> 1);
    c.rect(11, 6, 2, 2, GOLD[3]);
    Decoration.sparkle(c, 20, 2, 2, WHITE, rgb("fff2b0"));
    return c;
  }

  /** Golden number one in a laurel wreath with a red ribbon. */
  static Canvas anniversary() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] laurel = ramp("2c5410 4c8420 7cb434 b8e060");
    for (int side : new int[] {-1, 1}) {
      for (int i = 0; i < 7; i++) {
        double angle = Math.toRadians(76 - i * 24);
        double x = MID + side * Math.cos(angle) * 9.6;
        double y = 11 + Math.sin(angle) * 9.2;
        double lean = side * 1.7;
        part(c, "142806", line(x - lean, y + 1.4, x + lean * .5, y - 1.6, 2.8), laurel, (px, py) -> 2.4 - (py - y) * .5);
      }
    }
    Shape one = roundBox(10.4, 4, 13.6, 17, .4).and(line(11, 5, 8, 8, 2.4)).and(roundBox(7.6, 15.4, 16.2, 17.6, .4));
    part(c, "3a1c02", one, GOLD, (x, y) -> 5.8 - (y - 4) / 3.4 - (x - 11) * .25);
    part(c, "38020e", line(MID, 20.6, 8, 22.4, 2.4).and(line(MID, 20.6, 15, 22.4, 2.4)), ramp("8c1428 d42c3c ff7c7c"), (x, y) -> 1.6);
    return c;
  }

  /** Open treasure chest full of gold, with a blue gem in the middle. */
  static Canvas chest() {
    Canvas c = new Canvas(SIZE, SIZE);
    int[] wood = ramp("4c240c 74401a a0602c c88444 e8ac68");
    part(c, "1c0c04", roundBox(2, 1.6, 21, 8.6, 3), wood, (x, y) -> 1.6 - (y - 2) * .16 + (Math.floorMod(y, 3) == 0 ? -.8 : 0));
    for (double[] coin : new double[][] {{5, 10}, {9, 8.6}, {14, 8.4}, {18, 10}, {7, 11.6}, {16, 11.8}, {11.5, 11}}) {
      part(c, "6e3808", ellipse(coin[0], coin[1], 2.7, 2.2), GOLD, (x, y) -> 5 - (x - coin[0] + y - coin[1]) * .9);
    }
    part(c, "041c4c", (x, y) -> Math.abs(x - MID) + Math.abs(y - 7.6) * .95 <= 3.6, ramp("1c50c0 3c8cf8 98d0ff ffffff"), (x, y) -> 2.3 - (x - MID + y - 7.6) * .4);
    part(c, "1c0c04", roundBox(1.6, 12.6, 21.4, 22, 1), wood, (x, y) -> 3.2 - (y - 12) * .18 + (Math.floorMod(y, 4) == 0 ? -1 : 0));
    for (int x : new int[] {3, 18}) {
      c.rect(x, 13, 2, 9, GOLD[3]);
      c.rect(x, 13, 1, 9, GOLD[5]);
    }
    part(c, "3a1c02", roundBox(9, 13, 14, 18, .8), GOLD, (x, y) -> 5 - (y - 13) * .7);
    c.rect(11, 15, 1, 2, rgb("3a1c02"));
    Decoration.sparkle(c, 20, 5, 2, WHITE, rgb("fff2b0"));
    return c;
  }

  /** Two friends side by side with a heart between them. */
  static Canvas friends() {
    Canvas c = new Canvas(SIZE, SIZE);
    person(c, 6.6, 9.4, "0c1c4c", "2450b8 3c7cf0 78b0ff b8dcff");
    person(c, 16.6, 9.4, "4c1c04", "b84c10 f08028 ffb060 ffdca8");
    Shape heart = ellipse(10.4, 3.6, 1.7, 1.7).and(ellipse(12.8, 3.6, 1.7, 1.7)).and((x, y) -> y >= 3.8 && y <= 7.6 && Math.abs(x - 11.6) <= (7.8 - y) * .82);
    part(c, "4c0414", heart, ramp("c41c3c fc5070 ffb0bc"), (x, y) -> 1.8 - (y - 3) * .3);
    return c;
  }

  private static void person(Canvas c, double x, double y, String outline, String shirt) {
    Shape body = (px, py) -> py >= y + 5 && py <= 22 && Math.abs(px - x) <= 5.4 * Math.sqrt(1 - Math.pow(Math.max(0, y + 9.5 - py) / 5, 2)) + .1;
    part(c, outline, body, ramp(shirt), (px, py) -> 2.6 - (py - y - 5) * .16 - (px - x) * .14);
    part(c, outline, ellipse(x, y + 1, 3.9, 4), ramp("b87848 e8b07c ffd8ac fff0d8"), (px, py) -> 2.3 - (px - x + py - y) * .24);
    c.rect((int) x - 1, (int) y + 1, 1, 2, rgb(outline));
    c.rect((int) x + 2, (int) y + 1, 1, 2, rgb(outline));
  }

  /** Owl with big yellow eyes in front of the moon. */
  static Canvas owl() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, "141038", ellipse(15.4, 8.6, 7.6, 7.6), ramp("c89838 f0cc60 fff0a8 fffbe0"), (x, y) -> 2.6 - (x - 15 + y - 8) * .12);
    int[] feathers = ramp("3c2444 5c3c64 84588c b088b4 dcc0dc");
    Shape ears = cone(6.4, 3.4, 9, 2.6).and(cone(14.6, 3.4, 9, 2.6));
    part(c, "180c20", ears.and(ellipse(10.5, 14, 7.6, 8.4)), feathers, (x, y) -> 2.6 - (x - 8) * .13 - (y - 8) * .06);
    fill(c, ellipse(10.5, 17.6, 4.4, 4.4), ramp("b088b4 dcc0dc f8e8f8"), (x, y) -> Math.floorMod(x + y * 2, 4) == 0 ? .4 : 1.6);
    for (double x : new double[] {7.2, 13.8}) {
      part(c, "180c20", ellipse(x, 10.4, 3.2, 3.2), ramp("e89c18 ffd83c fff8a8"), (px, py) -> 1.7);
      c.rect((int) x, 10, 2, 2, rgb("180c20"));
      c.px((int) x, 10, WHITE);
    }
    part(c, "180c20", (x, y) -> y >= 12.4 && y <= 15 && Math.abs(x - 10.5) <= (15.2 - y) * .7, ramp("d87c18 ffb040"), (x, y) -> 1.2);
    for (int x : new int[] {8, 12}) {
      c.rect(x, 22, 2, 1, rgb("ffb040"));
    }
    return c;
  }

  /** Birthday cake with pink icing and three burning candles. */
  static Canvas cake() {
    Canvas c = new Canvas(SIZE, SIZE);
    part(c, "3c0c28", roundBox(1.4, 20, 21.6, 22.4, 1), ramp("8494b4 c0ccdc f0f6ff"), (x, y) -> 1.8);
    part(c, "3c0c28", roundBox(2.6, 11, 20.4, 20.4, 1.2), ramp("a8602c d0904c f0c07c ffe4b0"), (x, y) -> 2.8 - (y - 11) * .16 + (Math.floorMod(y, 5) == 1 ? -1.4 : 0));
    Shape icing = (x, y) -> x >= 2.6 && x <= 20.4 && y >= 9.6 && y <= 13.4 + Math.sin(x * 1.15) * 1.6;
    part(c, "3c0c28", icing, ramp("c03c80 f070b0 ffa8d4 ffe0f0"), (x, y) -> 2.8 - (y - 9) * .4);
    int[][] sugar = {{5, 16, 0}, {9, 18, 1}, {13, 16, 2}, {17, 18, 0}, {7, 11, 1}, {12, 10, 2}, {17, 11, 1}};
    String[] colors = {"50c8f8", "ffe050", "78e870"};
    for (int[] dot : sugar) {
      c.rect(dot[0], dot[1], 2, 1, rgb(colors[dot[2]]));
    }
    int i = 0;
    for (int x : new int[] {6, 11, 16}) {
      int[] wax = ramp(new String[] {"1c70c0 50b0f8 b8e4ff", "c07c10 f8c838 fff0a0", "2c8c30 68d058 c8f8b0"}[i++]);
      c.rect(x - 1, 4, 4, 6, rgb("3c0c28"));
      for (int y = 5; y < 10; y++) {
        c.rect(x, y, 2, 1, wax[y % 2 == 0 ? 1 : 2]);
        c.px(x + 1, y, wax[0]);
      }
      c.rect(x, 1, 2, 3, rgb("ffa028"));
      c.rect(x, 2, 2, 2, rgb("ffe860"));
      c.px(x, 0, rgb("ff7820"));
      c.px(x + 1, 3, WHITE);
    }
    return c;
  }
}
