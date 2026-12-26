package net.crossprofiles.art;

import static net.crossprofiles.art.EmojiFaces.DARK;
import static net.crossprofiles.art.EmojiFaces.TONGUE;
import static net.crossprofiles.art.EmojiPen.MID;
import static net.crossprofiles.art.EmojiPen.WHITE;
import static net.crossprofiles.art.EmojiPen.fill;
import static net.crossprofiles.art.EmojiPen.flat;
import static net.crossprofiles.art.EmojiPen.glow;
import static net.crossprofiles.art.EmojiPen.outlined;
import static net.crossprofiles.art.EmojiPen.pair;
import static net.crossprofiles.art.EmojiPen.part;
import static net.crossprofiles.art.EmojiPen.polygon;
import static net.crossprofiles.art.EmojiPen.stamp;
import static net.crossprofiles.art.EmojiPen.turned;
import static net.crossprofiles.art.EmojiPen.within;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;

/** Heads of animals. */
final class EmojiAnimals {

  private static final int[] SNOW = ramp("a8b0c4 c8cede e0e4ee f0f3f8 fbfcff ffffff");

  private EmojiAnimals() {
  }

  private static Shape mirrored(Shape shape) {
    return shape.and((x, y) -> shape.contains(47 - x, y));
  }

  static void dog(EmojiCanvas c, double time) {
    int[] fur = ramp("8c5020 b06c30 d08c48 e8ac6c f4c890 ffe4bc");
    int[] ears = ramp("4c2810 6c3c18 8c5428 ac7040");
    part(c, "3c1c08", ellipse(MID, 25, 18, 19.4), fur, (x, y) -> 4.8 - Math.hypot(x - MID, y - 14) * .12);
    part(c, "3c1c08", mirrored(turned(ellipse(7, 19, 5.6, 13), 7, 19, 12)), ears, (x, y) -> 3 - (y - 8) * .1);
    fill(c, ellipse(MID, 34, 11, 8.6), SNOW, (x, y) -> 4.4 - (y - 28) * .12);
    pair(c, 7, 9, DARK, "###", "###", "###", ".#.");
    pair(c, 8, 9, WHITE, "#");
    pair(c, 9, 14, DARK, ".##", "..#");
    outlined(c, "b02038", layer -> fill(layer, roundBox(20, 36, 27.4, 45, 3.4), TONGUE, (x, y) -> 3 - (y - 36) * .2));
    pair(c, 7, 17, DARK, "#...#", ".###.");
  }

  static void panda(EmojiCanvas c, double time) {
    int[] black = ramp("14141c 24242e 383846 50505f");
    part(c, "08080c", mirrored(ellipse(8.4, 9, 6.8, 6.8)), black, (x, y) -> 2.6 - (y - 4) * .16);
    part(c, "505868", ellipse(MID, 26, 21, 19), SNOW, (x, y) -> 5 - Math.hypot(x - 18, y - 14) * .09);
    fill(c, mirrored(turned(ellipse(14.6, 23, 5.8, 7), 14.6, 23, 28)), black, (x, y) -> 1.8);
    pair(c, 7, 10, WHITE, "##", "##");
    pair(c, 7, 11, DARK, ".#");
    pair(c, 10, 15, rgb("14141c"), "##", ".#");
    pair(c, 8, 17, rgb("14141c"), "#..#", ".##.");
    glow(c, 8, 33, 4, 3, "ff8c9c", .6);
    glow(c, 39, 33, 4, 3, "ff8c9c", .6);
  }

  static void fox(EmojiCanvas c, double time) {
    int[] fur = ramp("a83c08 cc5410 ec7424 fc9444 ffb468 ffd49c");
    part(c, "4c1804", mirrored(polygon(3, 1, 19, 11, 6, 26)), fur, (x, y) -> 3.6 - y * .06);
    fill(c, mirrored(polygon(6.6, 7, 14.4, 12, 8.4, 19)), ramp("2c1410 48241c"), (x, y) -> 1);
    Shape head = (x, y) -> y >= 9 && y <= 45 && Math.abs(x - MID) <= (y < 26 ? 20.6 - Math.pow((26 - y) / 17, 2) * 8 : 20.6 * Math.pow((45.6 - y) / 19.6, .74));
    part(c, "4c1804", head, fur, (x, y) -> 4.4 - Math.hypot(x - MID, y - 14) * .1);
    Shape cheek = within(mirrored(ellipse(9, 35, 13, 9.6)), head);
    fill(c, cheek, SNOW, (x, y) -> 4.6 - (y - 28) * .12);
    pair(c, 6, 11, DARK, "###", "###", ".##");
    pair(c, 7, 11, WHITE, "#");
    flat(c, ellipse(MID, 42, 4, 3), rgb("20120c"));
    pair(c, 11, 20, WHITE, "#");
  }

  static void frog(EmojiCanvas c, double time) {
    int[] green = ramp("286c1c 3c8c28 58b038 78d050 a0e878 ccfcac");
    part(c, "103408", mirrored(ellipse(12, 11, 8.4, 8.4)), green, (x, y) -> 3.8 - (y - 6) * .1);
    part(c, "103408", ellipse(MID, 28, 21.6, 17), green, (x, y) -> 4.6 - Math.hypot(x - MID, y - 18) * .11);
    fill(c, mirrored(ellipse(12, 10.6, 5.4, 5.6)), SNOW, (x, y) -> 4);
    pair(c, 5, 4, DARK, "###", "###", "###");
    pair(c, 5, 4, WHITE, "#");
    pair(c, 4, 14, rgb("103408"), "#.......", "##......", ".###....", "...#####");
    pair(c, 10, 11, rgb("286c1c"), "#");
    glow(c, 8, 26, 4.4, 3, "ff8c7c", .7);
    glow(c, 39, 26, 4.4, 3, "ff8c7c", .7);
  }

  static void bunny(EmojiCanvas c, double time) {
    Shape ear = turned(ellipse(14.6, 12, 5, 12), 14.6, 24, -6);
    part(c, "685868", mirrored(ear), SNOW, (x, y) -> 4.6 - y * .04);
    fill(c, mirrored(turned(ellipse(14.6, 13, 2.4, 8.4), 14.6, 24, -6)), ramp("f090a8 ffb4c4 ffd0dc"), (x, y) -> 1.6);
    part(c, "685868", ellipse(MID, 31.4, 18, 14.4), SNOW, (x, y) -> 5 - Math.hypot(x - 18, y - 22) * .1);
    pair(c, 7, 13, DARK, "##", "##", "##");
    pair(c, 7, 13, WHITE, "#");
    pair(c, 11, 16, rgb("f06888"), "#");
    pair(c, 9, 17, DARK, "..#", "##.");
    outlined(c, "685868", layer -> stamp(layer, 11, 19, WHITE, "##", "##"));
    glow(c, 11, 35, 4, 3, "ff8cac", .8);
    glow(c, 36, 35, 4, 3, "ff8cac", .8);
  }

  static void monkey(EmojiCanvas c, double time) {
    int[] fur = ramp("4c2810 6c3c1c 8c5430 ac7044 cc905c");
    int[] skin = ramp("c08050 dca070 f0c090 ffdcb4 fff0d8");
    part(c, "2c1408", mirrored(ellipse(5.4, 25, 5, 6.4)), skin, (x, y) -> 2.6);
    part(c, "2c1408", ellipse(MID, 24, 18.6, 20), fur, (x, y) -> 3.8 - Math.hypot(x - MID, y - 12) * .1);
    fill(c, mirrored(ellipse(17, 19, 7.6, 8)).and(ellipse(MID, 33, 12.6, 10)), skin, (x, y) -> 3.8 - (y - 14) * .06);
    // It does not want to see anything.
    Shape hand = turned(ellipse(15.4, 19, 8.6, 7.6), 15.4, 19, 14);
    part(c, "2c1408", mirrored(hand), ramp("8c5830 b07848 cc9864 e4b884 f8d8ac"), (x, y) -> 4 - (y - 12) * .16);
    for (double x : new double[] {10.4, 15, 19.6}) {
      Shape gap = turned(line(x, 14, x, 20, 1), 15.4, 19, 14);
      flat(c, mirrored(gap), rgb("7c4824"));
    }
    pair(c, 10, 15, DARK, "#");
    pair(c, 8, 18, DARK, "#...", ".###");
  }
}
