package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Night sky with a crescent moon, white stars, small clouds, and shooting stars. */
final class NightTheme extends Theme {

  private static final int[] STEEL = ramp("12143a 2a2f6e 3f4690 5a63b4 949ee4");
  /** Order in which a dithered area switches to the next color. */
  private static final int[][] DITHER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};

  NightTheme() {
    super("starry_sky", "0a0a20");
    this.well = ramp("0c0e28 11143a 1b2050 222860 6a74c0");
    this.darkWell = ramp("080a1e 0b0e2a 12163c 171c48 6a74c0");
    this.header = ramp("0c0e28 262a66 383e88 4c54a6 8e98de");
    this.gold = ramp("241a30 5e4040 8a6640 ac8448 f8dc90");
    this.fire = ramp("240e30 6a2450 a03c58 cc5c5c f89c78");
    this.water = ramp("0a1a34 1c4470 2c6894 408cb0 86d0dc");
    this.green = ramp("0a2030 1a4e54 28746a 3c9a7e 86d8a0");
    this.red = ramp("1e0a28 541c48 82305a a8486a e4889a");
    this.closeMark = rgb("fff0dc");
    this.tab = ramp("0e1036 2c3482 404ca4 5866c0 9caaf0");
    this.tabAlt = ramp("1a0e36 46287a 60409a 7a58b4 b498e4");
    this.button = ramp("0a0c26 2a2e6c 3c428a 5058a4 868ed4");
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("171a4c 1c2058 232867 2b3076");
    double[][] noise = Materials.noise(random, PW, PH, 40, 22);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        double value = (double) y / PH * 2.4 + noise[y][x] * .9 - .3;
        double rest = value - Math.floor(value);
        double push = rest > .35 && rest < .85 ? DITHER[y % 4][x % 4] / 16.0 : rest >= .85 ? 1 : 0;
        c.px(PX + x, PY + y, sky[Math.max(0, Math.min(3, (int) (value + push)))]);
      }
    }
    int[] stars = ramp("7a84d8 c4caf4 ffffff");
    for (int i = 0; i < 60; i++) {
      int x = PX + random.between(9, PW - 9);
      int y = PY + random.between(9, PH - 9);
      c.px(x, y, stars[random.below(3)]);
    }
    border(c, random, STEEL);
    innerShadow(c, "0e1036");
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    c.stamp(Sprites.MOON, key("mMs", "e8c878 fff4d0 d8b870"), 8, 4);
    this.stars(c);
    this.shootingStars(c);
    this.clouds(c);
  }

  private void stars(Canvas c) {
    Map<Character, Integer> white = key("mMW", "a8b0e0 ffffff ffffff");
    int[][] middle = {{74, 9}, {236, 10}, {300, 4}, {426, 58}, {420, 150}, {407, 206}, {26, 106}, {9, 142},
        {126, 270}, {330, 270}, {98, 141}, {104, 148}};
    for (int[] at : middle) {
      c.stamp(Sprites.STAR_MID, white, at[0], at[1]);
    }
    int[][] big = {{128, 5}, {352, 8}, {409, 84}, {420, 236}, {12, 62}, {22, 222}, {206, 267}};
    for (int[] at : big) {
      c.stamp(Sprites.STAR_BIG, white, at[0], at[1]);
    }
    int[][] dots = {{44, 8}, {160, 13}, {268, 5}, {334, 13}, {414, 120}, {430, 104}, {404, 180}, {429, 196}, {30, 80},
        {6, 92}, {30, 136}, {10, 206}, {32, 246}, {168, 274}, {256, 270}, {296, 266}, {372, 272}};
    for (int[] at : dots) {
      c.px(at[0], at[1], rgb("ffffff"));
    }
  }

  /** The head is a white star, the tail runs up and to the right. */
  private void shootingStars(Canvas c) {
    int[] tail = ramp("ffffff c4caf4 8c96e8 5a63b4");
    int[][] stars = {{57, 149, 24}, {292, 166, 26}, {180, 14, 22}, {8, 182, 22}, {406, 52, 20}, {272, 277, 24}};
    for (int[] star : stars) {
      for (int i = 0; i < star[2]; i++) {
        c.px(star[0] + i, star[1] - i / 2, tail[i * 4 / star[2]]);
        if (i < star[2] / 2) {
          c.px(star[0] + i, star[1] - i / 2 + 1, rgb("a8b0e0"));
        }
      }
      c.stamp(Sprites.STAR_BIG, key("mMW", "a8b0e0 ffffff ffffff"), star[0] - 3, star[1] - 3);
    }
  }

  private void clouds(Canvas c) {
    Map<Character, Integer> tones = key("DMHh", "4a54a8 7480d2 a4aeee d4daff");
    c.stamp(Sprites.CLOUD_SMALL, tones, 50, 13);
    c.stamp(Sprites.CLOUD_WIDE, tones, 200, 11);
    c.stamp(Sprites.CLOUD_SMALL, tones, 384, 12, true);
    c.stamp(Sprites.CLOUD_SMALL, tones, 8, 160, true);
    c.stamp(Sprites.CLOUD_WIDE, tones, 404, 170, true);
    c.stamp(Sprites.CLOUD_WIDE, tones, 50, 260, true);
    c.stamp(Sprites.CLOUD_SMALL, tones, 146, 263);
    c.stamp(Sprites.CLOUD_WIDE, tones, 366, 261);
  }
}
