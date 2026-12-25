package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** Small pictures for the background of the website. They have their real size, and the website makes them bigger. */
final class SitePictures {

  private static final int GROUND_WIDTH = 240;
  private static final int GROUND_HEIGHT = 30;
  private static final int[][] DITHER = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};
  private static final int FADE_HEIGHT = 200;
  private static final int HILLS_WIDTH = 400;
  private static final int HILLS_HEIGHT = 84;

  private static final String LEAF = """
      ....gG
      ..gGGg
      .gGHGg
      gGHGg.
      gGGg..
      sg....
      """;

  private static final String PETAL = """
      .pPP
      pPwP
      pPP.
      """;

  private static final String STAR = """
      ...y...
      ...y...
      ..yWy..
      yyWWWyy
      ..yWy..
      ...y...
      ...y...
      """;

  private static final String DOT = """
      gG
      Gg
      """;

  private SitePictures() {
  }

  static Map<String, BufferedImage> all() {
    Map<Character, Integer> cloud = key("DMHh", "c8daf4 dfeafb f2f8ff ffffff");
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("cloud-wide", Canvas.of(Sprites.CLOUD_WIDE, cloud).image());
    all.put("cloud-small", Canvas.of(Sprites.CLOUD_SMALL, cloud).image());
    all.put("bee", Canvas.of(Sprites.BEE, key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff")).image());
    all.put("leaf", Canvas.of(LEAF, key("gGHs", "3f7a22 6cab34 a4d45c 5a3a1c")).image());
    all.put("petal", Canvas.of(PETAL, key("pPw", "f08cac fcb8cc ffe4ec")).image());
    all.put("star", Canvas.of(STAR, key("yW", "f8c838 fff0a0")).image());
    all.put("daisy", Canvas.of(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c")).image());
    all.put("dot", Canvas.of(DOT, key("gG", "c4c8d8 dcdfea")).image());
    all.put("ground", ground().image());
    all.put("fade", fade());
    all.put("mountains", mountains().image());
    all.put("hills", hills().image());
    all.put("trees", trees().image());
    all.put("sun", sun().image());
    all.put("head", ReadmePictures.head());
    return all;
  }

  /** Meadow for the lower end of the page. It repeats without a visible edge. */
  private static Canvas ground() {
    ArtRandom random = new ArtRandom(ArtRandom.seed("website"));
    int[] leaves = ramp("2f5a1f 4a7f28 6c9f34 94c448 bcdf70");
    Canvas c = new Canvas(GROUND_WIDTH, GROUND_HEIGHT);
    c.rect(0, 22, GROUND_WIDTH, 8, leaves[1]);
    Plants.grass(c, random, 0, GROUND_WIDTH - 2, 26, 4, 9, leaves);
    Map<Character, Integer> mushroom = key("rRdwsS", "4a1512 d8543c 9c3028 fff0dc 7a5f46 ecd8b4");
    c.stamp(Sprites.MUSHROOM_BIG, mushroom, 34, 11);
    c.stamp(Sprites.MUSHROOM_SMALL, mushroom, 52, 18);
    c.stamp(Sprites.MUSHROOM_SMALL, mushroom, 176, 18, true);
    c.stamp(Sprites.CAT_SMALL, key("kKLE", "1c1b22 6b6977 a3a1ad e0bd62"), 118, 13);
    int[] daisies = {8, 74, 98, 150, 200, 222};
    for (int i = 0; i < daisies.length; i++) {
      c.stamp(Sprites.DAISY, key("wyY", i % 2 == 0 ? "ffffff d08a1c ffd85c" : "f8b0c8 d08a1c ffd85c"), daisies[i], 17 + i % 2);
    }
    return c;
  }

  // --- landscape: the website gives these shapes their colors ---

  /** Height of a line that starts and ends at the same place. */
  private static double wave(int x, int times, double shift) {
    return Math.sin((double) x / HILLS_WIDTH * Math.TAU * times + shift);
  }

  private static Canvas mountains() {
    Canvas c = new Canvas(HILLS_WIDTH, HILLS_HEIGHT);
    int[][] peaks = {{28, 12, 60}, {92, 30, 46}, {150, 4, 72}, {222, 26, 52}, {286, 10, 64}, {356, 22, 54}};
    for (int x = 0; x < HILLS_WIDTH; x++) {
      int top = HILLS_HEIGHT;
      for (int[] peak : peaks) {
        int far = Math.abs(x - peak[0]);
        far = Math.min(far, HILLS_WIDTH - far);
        // Every slope goes down in steps of two pixels.
        top = Math.min(top, peak[1] + far / 2 * 2 * (HILLS_HEIGHT - peak[1]) / peak[2]);
      }
      c.rect(x, top, 1, HILLS_HEIGHT - top, 0);
    }
    return c;
  }

  private static Canvas hills() {
    Canvas c = new Canvas(HILLS_WIDTH, HILLS_HEIGHT);
    for (int x = 0; x < HILLS_WIDTH; x++) {
      int top = (int) Math.round(48 + wave(x, 2, .6) * 9 + wave(x, 5, 2) * 4);
      c.rect(x, top, 1, HILLS_HEIGHT - top, 0);
    }
    for (int i = 0; i < 9; i++) {
      int x = 14 + i * 43 + i * 17 % 11;
      tree(c, x, (int) Math.round(48 + wave(x, 2, .6) * 9 + wave(x, 5, 2) * 4) + 1, i % 3 == 1 ? 3 : 4);
    }
    return c;
  }

  private static Canvas trees() {
    Canvas c = new Canvas(HILLS_WIDTH, HILLS_HEIGHT);
    for (int x = 0; x < HILLS_WIDTH; x++) {
      int top = (int) Math.round(68 + wave(x, 3, 1.4) * 5 + wave(x, 7, 0) * 2);
      c.rect(x, top, 1, HILLS_HEIGHT - top, 0);
    }
    for (int i = 0; i < 11; i++) {
      int x = 8 + i * 36 + i * 23 % 13;
      tree(c, x, (int) Math.round(68 + wave(x, 3, 1.4) * 5 + wave(x, 7, 0) * 2) + 2, 5 + i * 5 % 3);
    }
    return c;
  }

  /** Fir tree with some floors of branches. */
  private static void tree(Canvas c, int x, int ground, int floors) {
    c.rect(x, ground - 4, 2, 4, 0);
    int y = ground - 4;
    for (int floor = 0; floor < floors; floor++) {
      int half = floors + 1 - floor;
      for (int row = 0; row < 4; row++) {
        int width = Math.max(0, half - row);
        c.rect(x - width, y - row, 2 + width * 2, 1, 0);
      }
      y -= 3;
    }
    c.rect(x, y - 2, 2, 3, 0);
  }

  private static Canvas sun() {
    Canvas c = new Canvas(26, 26);
    for (int y = 0; y < 26; y++) {
      for (int x = 0; x < 26; x++) {
        double far = Math.hypot(x - 12.5, y - 12.5);
        if (far < 12.6) {
          c.px(x, y, Palette.rgb(far > 11 ? "ffdf80" : x + y < 20 ? "fffbe4" : "fff0b4"));
        }
      }
    }
    return c;
  }

  /** Pattern that gets thinner from the top to the bottom. The website uses it as a mask for its colors. */
  private static BufferedImage fade() {
    BufferedImage image = new BufferedImage(4, FADE_HEIGHT, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < FADE_HEIGHT; y++) {
      for (int x = 0; x < 4; x++) {
        boolean filled = 1 - (double) y / FADE_HEIGHT > (DITHER[y % 4][x] + .5) / 16;
        image.setRGB(x, y, filled ? 0xFF000000 : 0);
      }
    }
    return image;
  }
}
