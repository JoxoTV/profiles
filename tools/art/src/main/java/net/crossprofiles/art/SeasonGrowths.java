package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import net.crossprofiles.art.SiteFrames.Side;

/** What grows on the corners of the newest frames around the boxes of the website. */
final class SeasonGrowths {

  private SeasonGrowths() {
  }

  // --- autumn ---

  /** Twig with big leaves of different colors. */
  static void leaves(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int way = side.right() ? 1 : -1;
    Decoration.outlined(c, rgb("2a100a"), layer -> Plants.branch(layer, side.x(9), y + 9, side.x(16), y - 1, side.x(52), y + 1, 2.4, 1, ramp("5a2814 844020 ac5e2e")));
    Foliage.maple(c, side.x(46), y, way * 70, 8, Foliage.RED);
    Foliage.maple(c, side.x(37), y + 3, way * -30, 9, Foliage.GOLD);
    Foliage.maple(c, side.x(28), y - 1, way * 40, 10, Foliage.ORANGE);
    Foliage.maple(c, side.x(10), y + 10, way * 100, 9, Foliage.GOLD);
    Foliage.maple(c, side.x(17), y + 2, way * -15, 13, Foliage.RED);
  }

  static void forest(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int way = side.right() ? 1 : -1;
    int[] cap = ramp("6c1414 a02c20 d04830 f07850 ffb088");
    Scenery.mushroom(c, random, side.x(30), y + 2, 17, cap, false);
    Scenery.mushroom(c, random, side.x(42), y + 2, 11, cap, false);
    Foliage.maple(c, side.x(51), y + 1, way * 80, 7, Foliage.GOLD);
    Foliage.maple(c, side.x(17), y, way * 30, 11, Foliage.ORANGE);
  }

  static void maples(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int way = side.right() ? 1 : -1;
    Foliage.maple(c, side.x(42), y + 2, way * 60, 9, Foliage.RED);
    Foliage.maple(c, side.x(30), y + 1, way * -20, 11, Foliage.GOLD);
    Foliage.maple(c, side.x(16), y + 3, way * 35, 14, Foliage.ORANGE);
  }

  // --- eclipse ---

  static void darkCloud(Canvas c, ArtRandom random, Side side) {
    cloud(c, side, "08080d", EclipseTheme.SMOKE, new Skies.Light(side.x(60), side.y() + 30, 60), EclipseTheme.SILVER);
  }

  static void whiteCrystals(Canvas c, ArtRandom random, Side side) {
    int[] glow = ramp("44445e 74748e a8a8c4 dcdcf0 ffffff");
    Scenery.crystals(c, side.x(18), side.y() + 2, 22, glow);
    Scenery.crystals(c, side.x(38), side.y() + 2, 15, glow);
  }

  static void blackSun(Canvas c, ArtRandom random, Side side) {
    Skies.eclipse(c, side.x(16), side.y() + 4, 7, side.right() ? 215 : 325, .5, EclipseTheme.CROWN, rgb("020206"));
    Decoration.sparkle(c, side.x(36), side.y() + 3, 3, rgb("ffffff"), rgb("a8a8cc"));
    Decoration.sparkle(c, side.x(47), side.y() + 5, 2, rgb("ffffff"), rgb("a8a8cc"));
  }

  // --- planets ---

  static void planet(Canvas c, ArtRandom random, Side side) {
    ringed(c, side.x(18), side.y() + 3, 8, side.right() ? 18 : -18, PlanetTheme.PLANET);
    ball(c, side.x(41), side.y() + 4, 5, PlanetTheme.LILAC);
  }

  static void moons(Canvas c, ArtRandom random, Side side) {
    ball(c, side.x(15), side.y() + 2, 7, PlanetTheme.LILAC);
    ball(c, side.x(31), side.y() + 4, 4, ramp("5c3c44 8c5c54 b88468 dcb088 f4d8b0 fff4dc"));
    Decoration.sparkle(c, side.x(43), side.y() + 3, 3, rgb("ffffff"), rgb("ffe08a"));
  }

  static void mist(Canvas c, ArtRandom random, Side side) {
    cloud(c, side, "10101e", PlanetTheme.MIST, null, null);
    Decoration.sparkle(c, side.x(51), side.y() + 4, 2, rgb("ffffff"), rgb("ffe08a"));
  }

  private static void ball(Canvas c, int x, int y, double r, int[] tones) {
    Decoration.outlined(c, rgb("10101e"), layer -> Skies.planet(layer, x, y, r, tones, -14, x * .4));
  }

  private static void ringed(Canvas c, int x, int y, double r, double tilt, int[] tones) {
    int[] ring = ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff");
    Decoration.outlined(c, rgb("10101e"), layer -> {
      Skies.ring(layer, x, y, r * 1.35, r * 1.95, .28, tilt, ring, false);
      Skies.planet(layer, x, y, r, tones, tilt, 3.1);
      Skies.ring(layer, x, y, r * 1.35, r * 1.95, .28, tilt, ring, true);
    });
  }

  // --- sunflowers ---

  static void sunflowers(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] green = ramp("28541c 40782a 60a03c 8cc454 bce47c");
    for (int i = 0; i < 5; i++) {
      Plants.vine(c, random, side.x(14 + i * 7), y + 6, random.between(4, 9), green[0], green, 1);
    }
    Plants.foliage(c, random, green, 1.1, Plants.blob(side.x(14), y + 3, 11, 6), Plants.blob(side.x(32), y + 1, 13, 4));
    Blooms.sunflower(c, side.x(44), y + 3, 6, 20);
    Blooms.sunflower(c, side.x(31), y + 1, 7, 50);
    Blooms.sunflower(c, side.x(15), y + 3, 9, 0);
  }

  static void meadow(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int[] green = ramp("28541c 40782a 60a03c 8cc454 bce47c");
    Scenery.sunflower(c, side.x(18), y + 2, 9, 5);
    Scenery.sunflower(c, side.x(33), y + 2, 11, 5);
    Scenery.sunflower(c, side.x(46), y + 2, 7, 4);
    int from = Math.min(side.x(10), side.x(54));
    Plants.grass(c, random, from, from + 44, y + 2, 3, 7, green);
  }

  // --- wind ---

  static void gusts(Canvas c, ArtRandom random, Side side) {
    int y = side.y();
    int x = side.x(52);
    Decoration.outlined(c, rgb("24668c"), layer -> Skies.gust(layer, x, y + 7, 34, 6, side.right() ? 0 : 180, side.right(), 3.4, WindTheme.AIR));
    Decoration.outlined(c, rgb("24668c"), layer -> Skies.gust(layer, side.x(56), y + 4, 16, 3.4, side.right() ? 0 : 180, side.right(), 2.4, WindTheme.AIR));
  }

  static void breeze(Canvas c, ArtRandom random, Side side) {
    whiteCloud(c, random, side);
    Decoration.outlined(c, rgb("24668c"), layer -> Skies.gust(layer, side.x(57), side.y() + 7, 16, 4, side.right() ? 0 : 180, side.right(), 2.6, WindTheme.AIR));
  }

  static void whiteCloud(Canvas c, ArtRandom random, Side side) {
    cloud(c, side, "3c7898", WindTheme.CLOUD, null, null);
  }

  /** Cloud that sits on a corner. */
  private static void cloud(Canvas c, Side side, String outline, int[] tones, Skies.Light light, int[] shine) {
    int y = side.y();
    Skies.cloud(c, rgb(outline), tones, light, shine, new double[][] {{side.x(10), y + 3, 6}, {side.x(20), y, 8}, {side.x(32), y + 1, 7}, {side.x(42), y + 3, 5}, {side.x(26), y + 5, 5}, {side.x(37), y + 5, 4}});
  }
}
