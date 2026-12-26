package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;

import java.util.Map;

/** White planets over a sea of clouds, somewhere far away. */
final class PlanetTheme extends Theme {

  static final int[] SILVER = ramp("2c2e40 686c88 a4a8c4 d4d8ec ffffff");
  static final int[] PLANET = ramp("34364c 4e5070 6e7194 9094b4 b0b4d0 ccd0e6 e6e8f6 ffffff");
  static final int[] LILAC = ramp("4c4268 685a88 8878a8 a898c4 c8bade e2d8f2 f8f2ff");
  static final int[] MIST = ramp("686a8c 8a8cb0 acaed0 cacce6 e2e3f4 f2f3fc ffffff");
  private static final int OUTLINE = ramp("10101e")[0];
  private static final int[] RING = ramp("5c5e7c 8486a8 aeb0cc d2d4e8 f2f2fc ffffff");

  PlanetTheme() {
    super("planets", "10101e");
    this.well = ramp("10121e 171a2a 20243a 282d46 7c82a4");
    this.darkWell = ramp("0a0c16 10121e 181b2c 1f2338 b4b8d4");
    this.header = ramp("1a1c2c 4a4e6c 6c7090 8c90b0 d8dcf0");
    this.gold = ramp("28222c 6c5c5c 9c8878 c4ae94 fcf0d4");
    this.fire = ramp("28141e 6c3850 985470 bc748c f4b8c4");
    this.water = ramp("141c30 34507c 5074a0 7098bc b8dcf0");
    this.green = ramp("122420 2c5c50 48846c 68a88c b4e4c4");
    this.red = ramp("281020 6c2c48 984460 bc6480 f4acc0");
    this.closeMark = ramp("ffffff")[0];
    this.tab = ramp("1c1e30 5c6080 8488a8 a8accc f4f6ff");
    this.tabAlt = ramp("201a30 50446c 746490 9484b0 d4c8ec");
    this.button = ramp("161828 44486a 64688a 868aac d0d4ec");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    cloud(c, LILAC, new double[][] {{144, 20, 6}, {155, 17, 8}, {168, 14, 9}, {181, 17, 8}, {192, 20, 6}});
    cloud(c, LILAC, new double[][] {{276, 20, 6}, {288, 17, 8}, {301, 15, 9}, {314, 18, 7}});
    cloud(c, LILAC, new double[][] {{31, 98, 9}, {20, 104, 9}, {11, 112, 6}, {27, 113, 9}, {33, 120, 6}, {18, 116, 6}});
    cloud(c, LILAC, new double[][] {{407, 98, 9}, {418, 104, 9}, {427, 112, 6}, {411, 113, 9}, {405, 120, 6}, {420, 116, 6}});
    cloud(c, LILAC, new double[][] {{32, 220, 9}, {21, 227, 9}, {12, 236, 7}, {26, 238, 10}, {33, 230, 9}, {18, 244, 7}});
    cloud(c, LILAC, new double[][] {{406, 220, 9}, {417, 227, 9}, {426, 236, 7}, {412, 238, 10}, {405, 230, 9}, {420, 244, 7}});
    cloud(c, LILAC, new double[][] {{98, 268, 6}, {111, 266, 9}, {126, 267, 10}, {141, 268, 8}, {153, 270, 5}});
    cloud(c, LILAC, new double[][] {{340, 268, 6}, {327, 266, 9}, {312, 267, 10}, {297, 268, 8}, {285, 270, 5}});
  }

  private static void cloud(Canvas c, int[] tones, double[][] balls) {
    Skies.cloud(c, OUTLINE, tones, null, null, balls);
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("1a1d30 21253c 2a2f4a 343a5a");
    double[][] noise = Materials.noise(random, PW, PH, 46, 24);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        c.px(PX + x, PY + y, Scenery.tone(sky, noise[y][x] * 2.6 + (double) y / PH * 1.4 - .4 + (Scenery.threshold(x, y) - .5) * .9));
      }
    }
    int[] stars = ramp("8c90b4 ccd0ec ffffff");
    for (int i = 0; i < 100; i++) {
      c.px(PX + random.between(9, PW - 9), PY + random.between(9, PH - 9), stars[random.below(3)]);
    }
    border(c, random, SILVER);
    innerShadow(c, "10121e");
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    // The big one with its ring, and two that are further away.
    Skies.ring(c, 35, 26, 22, 32, .26, -20, RING, false);
    Decoration.outlined(c, this.outline, layer -> Skies.planet(layer, 35, 26, 18, PLANET, -20, 3.1));
    Skies.ring(c, 35, 26, 22, 32, .26, -20, RING, true);
    Decoration.outlined(c, this.outline, layer -> Skies.planet(layer, 416, 22, 13, LILAC, 24, 8.4));
    Decoration.outlined(c, this.outline, layer -> Skies.planet(layer, 390, 10, 5, PLANET, 10, 5.2));
    cloud(c, MIST, new double[][] {{10, 54, 4}, {19, 50, 7}, {31, 49, 8}, {42, 53, 5}, {26, 55, 5}});
    cloud(c, MIST, new double[][] {{400, 43, 4}, {409, 40, 6}, {420, 40, 7}, {430, 44, 4}, {415, 45, 4}});
    cloud(c, MIST, new double[][] {{11, 160, 4}, {19, 156, 7}, {29, 158, 6}, {35, 161, 4}});
    cloud(c, MIST, new double[][] {{427, 154, 4}, {419, 150, 7}, {409, 152, 6}, {403, 155, 4}});
    cloud(c, MIST, new double[][] {{14, 262, 8}, {24, 253, 10}, {37, 255, 10}, {50, 261, 9}, {62, 266, 7}, {73, 270, 4}, {22, 267, 9}, {38, 268, 9}, {54, 270, 6}});
    cloud(c, MIST, new double[][] {{424, 262, 8}, {414, 253, 10}, {401, 255, 10}, {388, 261, 9}, {376, 266, 7}, {365, 270, 4}, {416, 267, 9}, {400, 268, 9}, {384, 270, 6}});
    cloud(c, MIST, new double[][] {{192, 271, 5}, {203, 266, 8}, {217, 262, 10}, {231, 266, 8}, {242, 271, 5}, {217, 270, 8}});
    this.stars(c);
    this.nook(c);
  }

  private void stars(Canvas c) {
    Map<Character, Integer> white = key("mMW", "a8acd0 ecf0ff ffffff");
    for (int[] at : new int[][] {{92, 5}, {118, 9}, {246, 4}, {344, 6}, {8, 76}, {424, 68}, {12, 134}, {420, 128}, {14, 184}, {422, 180}}) {
      c.stamp(Sprites.STAR_BIG, white, at[0], at[1]);
    }
    for (int[] at : new int[][] {{76, 9}, {276, 7}, {366, 5}, {22, 72}, {410, 80}, {8, 200}, {428, 196}, {164, 274}, {270, 275}}) {
      c.stamp(Sprites.STAR_MID, white, at[0], at[1]);
    }
    FrameParts.dots(c, "ffffff", new int[][] {{106, 4}, {140, 7}, {226, 8}, {262, 11}, {312, 5}, {6, 88}, {432, 62}, {20, 88}, {28, 176}, {432, 172}, {8, 172}, {408, 172}, {22, 204}, {414, 202}, {142, 279}, {300, 279}});
  }

  /** Astronaut who floats below the portrait. */
  private void nook(Canvas c) {
    String astronaut = """
        ...kkkkkk...........
        ..kWWWWWWk..........
        .kWkkkkkkWk.kkk.....
        .kWkbbBBkWkkGGGk.kk.
        .kWkbbbBkWkGGGgkkWWk
        .kWWkkkkWWkkkkkkWWk.
        ..kSWWWWSkWWWWWWSk..
        ...kkkkkkWWrWWWSk...
        ....kWWk.kSWWWSkkk..
        .....kk..kWWkkWWWWk.
        .........kWWk.kkSWk.
        ..........kk....kk..
        """;
    Decoration.outlined(c, this.outline, layer -> layer.stamp(astronaut, key("kWSbBGgr", "24263c ffffff b4b8d4 24407c 8cc8ff c8ccdc 8c90ac f05c5c"), NOOK.x() + 22, NOOK.y() + 2));
    Map<Character, Integer> white = key("mMW", "a8acd0 ecf0ff ffffff");
    c.stamp(Sprites.STAR_MID, white, NOOK.x() + 6, NOOK.y() + 3);
    c.stamp(Sprites.STAR_BIG, white, NOOK.x() + 50, NOOK.y() + 6);
    Skies.planet(c, NOOK.x() + 12, NOOK.y() + 11, 3.4, LILAC, 20, 4.4);
  }
}
