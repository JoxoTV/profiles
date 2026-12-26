package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Ears of a rabbit that twitch, a wreath of spring flowers, and painted eggs in the grass. */
final class BunnyDecoration extends Decoration {

  private static final int[] FUR = ramp("a89488 d4c4b8 f4ece4 ffffff");
  private static final int[] SKIN = ramp("e08498 ffb4c0 ffd8dc");
  private static final int[] GRASS = ramp("2c6420 4c9430 80c448 b8e870");
  private static final int EDGE = rgb("44342c");

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    double twitch = frame % 8 < 2 ? 2.5 : sway(frame, .8);
    outlined(c, EDGE, layer -> ear(layer, 26, 11, 20 - twitch * .5, 1));
    // The right ear hangs down after the first half.
    outlined(c, EDGE, layer -> {
      ear(layer, 49, 11, 53 + twitch * .4, 3);
      Shape.fill(layer, Shape.line(54, 4, 64 + twitch, 11, 8), FUR, (x, y) -> 2.2 - (y - 7) * .16);
      Shape.fill(layer, Shape.line(56, 6, 62 + twitch, 10, 3.4), SKIN, (x, y) -> 1.4);
    });
    int[][] flowers = {{14, 17}, {22, 15}, {30, 14}, {38, 14}, {46, 14}, {54, 15}, {62, 17}};
    for (int i = 0; i < flowers.length - 1; i++) {
      Shape.fill(c, Shape.line(flowers[i][0], flowers[i][1], flowers[i + 1][0], flowers[i + 1][1], 4), GRASS, (x, y) -> 1.6);
    }
    String[] colors = {"d84c84 ff8cb8 ffd0e0", "d89018 ffd040 fff4a8", "5c74d8 8cacff d4e4ff"};
    for (int i = 0; i < flowers.length; i++) {
      int[] petal = ramp(colors[i % 3]);
      int x = flowers[i][0];
      int y = flowers[i][1];
      outlined(c, EDGE, layer -> {
        for (int leaf = 0; leaf < 5; leaf++) {
          double angle = leaf * Math.TAU / 5 - Math.PI / 2;
          Shape.fill(layer, Shape.ellipse(x + Math.cos(angle) * 2.2, y + Math.sin(angle) * 2.2, 1.7, 1.7), petal, (px, py) -> 1.6);
        }
        layer.rect(x, y, 1, 1, rgb("fff8d0"));
      });
    }
    for (int side : new int[] {0, 1}) {
      ArtRandom random = new ArtRandom(4 + side);
      int left = side == 0 ? 1 : 51;
      Plants.grass(c, random, left, left + 24, 75, 7, 12, GRASS);
      egg(c, left + 7, 69, side == 0 ? "c83c70 ff78a8 ffc4d8" : "2c70c8 60b0ff c0e4ff", frame);
      egg(c, left + 17, 70, side == 0 ? "c88c14 ffd048 fff4b0" : "6c3cb8 b080f8 e4d0ff", frame + 8);
      Plants.grass(c, random, left, left + 24, 75, 4, 6, GRASS);
    }
    return c;
  }

  private static void ear(Canvas c, int x, int y, double topX, double topY) {
    Shape.fill(c, Shape.line(x, y, topX, topY + 4, 10), FUR, (px, py) -> 2.4 - (px - x) * .14);
    Shape.fill(c, Shape.line(x, y, topX, topY + 4, 4.6), SKIN, (px, py) -> 1.4 - (py - y) * .03);
  }

  private static void egg(Canvas c, int x, int y, String colors, int frame) {
    int[] tones = ramp(colors);
    double tilt = sway(frame, .7);
    outlined(c, EDGE, layer -> Shape.smooth(layer, (px, py) -> Math.pow((px - x - tilt * (y + 5 - py) * .12) / (4.4 + (py - y) * .1), 2) + Math.pow((py - y) / 5.6, 2) <= 1, tones, (px, py) -> {
      int band = Math.floorMod(py - y + 20, 5);
      return band == 0 ? 2 : band == 3 && Math.floorMod(px, 3) == 0 ? 2 : 1.3 - (px - x) * .12;
    }));
  }
}
