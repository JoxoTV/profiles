package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Black sun over black storm clouds. Only the edges that look to it shine in silver. */
final class EclipseTheme extends Theme {

  static final int[] IRON = ramp("08080c 1a1a22 2c2c38 444454 8c8ca4");
  static final int[] SMOKE = ramp("1c1c27 2a2a38 3c3c4d 525265 6e6e86 9494ae c4c4d8");
  private static final int[] FAR = ramp("101018 191922 252530 333340 444454 5c5c6e");
  static final int[] SILVER = ramp("6c6c84 9c9cb4 ccccdc f0f0fa ffffff");
  static final int[] CROWN = ramp("1c1c28 34344a 5c5c78 9494b0 ccccdf f4f4ff ffffff");
  static final Skies.Light SUN = new Skies.Light(411, 25, 105);
  private static final int NIGHT = rgb("020206");

  EclipseTheme() {
    super("eclipse", "040408");
    this.well = ramp("07070b 0d0d13 16161e 1c1c26 5c5c70");
    this.darkWell = ramp("040408 09090e 101017 15151d 8c8ca4");
    this.header = ramp("0a0a10 24242f 383846 4e4e60 9c9cb4");
    this.gold = ramp("14141a 4a4238 7c6e50 a89668 f0e0a8");
    this.fire = ramp("12080c 44202a 743440 9c4c54 e0909a");
    this.water = ramp("080c14 20304a 34506e 4c7090 94bcd8");
    this.green = ramp("08120e 1c3c30 2c5c48 407c60 8cc4a4");
    this.red = ramp("14060a 481820 7c2832 a84048 ec8c90");
    this.closeMark = rgb("ffffff");
    this.tab = ramp("0c0c14 34344a 50506c 70708e c8c8e4");
    this.tabAlt = ramp("0a0a10 26262f 3a3a48 505060 9090a4");
    this.button = ramp("08080c 26262f 3c3c49 54546a a4a4bc");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    // Dark ones in the distance look out behind the frame.
    this.cloud(c, FAR, new double[][] {{104, 20, 6}, {115, 17, 8}, {128, 14, 9}, {141, 17, 8}, {152, 20, 6}});
    this.cloud(c, FAR, new double[][] {{316, 20, 6}, {328, 17, 8}, {341, 15, 9}, {354, 18, 7}});
    this.cloud(c, FAR, new double[][] {{31, 98, 9}, {20, 104, 9}, {11, 112, 6}, {27, 113, 9}, {33, 120, 6}, {18, 116, 6}});
    this.cloud(c, FAR, new double[][] {{407, 102, 9}, {418, 104, 9}, {427, 112, 6}, {411, 113, 9}, {405, 120, 6}, {420, 116, 6}});
    this.cloud(c, FAR, new double[][] {{32, 220, 9}, {21, 227, 9}, {12, 236, 7}, {26, 238, 10}, {33, 230, 9}, {18, 244, 7}});
    this.cloud(c, FAR, new double[][] {{406, 220, 9}, {417, 227, 9}, {426, 236, 7}, {412, 238, 10}, {405, 230, 9}, {420, 244, 7}});
    this.cloud(c, FAR, new double[][] {{98, 268, 6}, {111, 266, 9}, {126, 267, 10}, {141, 268, 8}, {153, 270, 5}});
    this.cloud(c, FAR, new double[][] {{340, 268, 6}, {327, 266, 9}, {312, 267, 10}, {297, 268, 8}, {285, 270, 5}});
  }

  private void cloud(Canvas c, int[] tones, double[][] balls) {
    Skies.cloud(c, this.outline, tones, SUN, SILVER, balls);
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("0a0a10 0f0f17 15151f 1c1c28");
    double[][] noise = Materials.noise(random, PW, PH, 44, 20);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        double near = Math.exp(-Math.hypot(PX + x - SUN.x(), PY + y - SUN.y()) / 130);
        c.px(PX + x, PY + y, Scenery.tone(sky, noise[y][x] * 2.2 + near * 2.4 - .2 + (Scenery.threshold(x, y) - .5) * .9));
      }
    }
    int[] stars = ramp("6c6c88 a8a8c4 ffffff");
    for (int i = 0; i < 70; i++) {
      c.px(PX + random.between(9, PW - 9), PY + random.between(9, PH - 9), stars[random.below(3)]);
    }
    border(c, random, IRON);
    innerShadow(c, "040408");
    // A thin edge of light that gets weaker with the distance to the sun.
    for (int x = PX; x < R; x++) {
      double near = Math.exp(-Math.abs(x - SUN.x()) / 170);
      c.px(x, PY, Palette.mix(IRON[3], SILVER[4], near));
    }
    for (int y = PY; y < B; y++) {
      double near = Math.exp(-Math.abs(y - SUN.y()) / 120);
      c.px(R - 1, y, Palette.mix(IRON[2], SILVER[4], near));
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    Skies.eclipse(c, SUN.x(), SUN.y(), 14, 200, .7, CROWN, NIGHT);
    // The big bank at the upper left.
    this.cloud(c, SMOKE, new double[][] {{12, 41, 6}, {21, 33, 9}, {33, 22, 11}, {47, 16, 11}, {61, 17, 9}, {73, 21, 7}, {84, 25, 4}, {25, 43, 7}, {36, 35, 8}, {54, 24, 7}});
    // In front of the sun, so it rises out of the clouds.
    this.cloud(c, SMOKE, new double[][] {{396, 51, 4}, {405, 47, 7}, {416, 46, 8}, {426, 49, 6}, {431, 52, 3}, {412, 53, 6}, {422, 54, 5}});
    this.cloud(c, SMOKE, new double[][] {{11, 160, 4}, {19, 156, 7}, {29, 158, 6}, {35, 161, 4}});
    this.cloud(c, SMOKE, new double[][] {{427, 166, 4}, {419, 162, 7}, {409, 164, 6}, {403, 167, 4}});
    this.cloud(c, SMOKE, new double[][] {{14, 262, 8}, {24, 253, 10}, {37, 255, 10}, {50, 261, 9}, {62, 266, 7}, {73, 270, 4}, {22, 267, 9}, {38, 268, 9}, {54, 270, 6}});
    this.cloud(c, SMOKE, new double[][] {{424, 262, 8}, {414, 253, 10}, {401, 255, 10}, {388, 261, 9}, {376, 266, 7}, {365, 270, 4}, {416, 267, 9}, {400, 268, 9}, {384, 270, 6}});
    this.cloud(c, SMOKE, new double[][] {{192, 271, 5}, {203, 266, 8}, {217, 262, 10}, {231, 266, 8}, {242, 271, 5}, {217, 270, 8}});
    this.stars(c);
    this.nook(c);
  }

  private void stars(Canvas c) {
    Map<Character, Integer> white = key("mMW", "8c8ca8 dcdcf0 ffffff");
    for (int[] at : new int[][] {{188, 6}, {252, 5}, {296, 7}, {10, 64}, {424, 74}, {12, 134}, {420, 140}, {14, 184}, {422, 190}}) {
      c.stamp(Sprites.STAR_BIG, white, at[0], at[1]);
    }
    for (int[] at : new int[][] {{216, 9}, {274, 7}, {168, 10}, {20, 78}, {412, 88}, {8, 200}, {428, 206}, {158, 274}, {268, 275}}) {
      c.stamp(Sprites.STAR_MID, white, at[0], at[1]);
    }
    FrameParts.dots(c, "ffffff", new int[][] {{204, 4}, {236, 12}, {312, 5}, {100, 8}, {8, 76}, {30, 66}, {430, 66}, {408, 76}, {28, 176}, {8, 172}, {410, 180}, {432, 182}, {22, 204}, {180, 278}, {288, 279}});
  }

  /** The moon comes closer to the sun, step by step. */
  private void nook(Canvas c) {
    int y = NOOK.y() + 8;
    for (int i = 0; i < 5; i++) {
      int x = NOOK.x() + 7 + i * 12 + (i == 4 ? 1 : 0);
      double shift = (4 - i) * 2.4;
      if (i == 4) {
        Skies.eclipse(c, x, y, 4.2, 220, .75, CROWN, NIGHT);
        continue;
      }
      for (int dy = -4; dy <= 4; dy++) {
        for (int dx = -4; dx <= 4; dx++) {
          if (Math.hypot(dx, dy) <= 4.3) {
            boolean covered = Math.hypot(dx + shift, dy + shift * .3) <= 4.4;
            c.px(x + dx, y + dy, covered ? rgb("16161f") : dx + dy < -2 ? SILVER[4] : SILVER[3]);
          }
        }
      }
    }
  }
}
