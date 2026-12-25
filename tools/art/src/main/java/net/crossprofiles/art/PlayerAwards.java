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
}
