package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;

/** High up in the air: the wind rolls around a bright frame and carries leaves, feathers, and a paper plane along. */
final class WindTheme extends Theme {

  static final int[] MARBLE = ramp("1c4058 5890ac 94c4d8 c4e6f0 ffffff");
  static final int[] AIR = ramp("58a8cc a8e0f0 ffffff");
  private static final int[] DEEP_AIR = ramp("2c6c94 5cb0d0 a0dcec");
  static final int[] CLOUD = ramp("6ca4c4 90c4dc b4dcec d4eef8 ecf9ff ffffff");

  WindTheme() {
    super("wind", "0c2434");
    this.well = ramp("0c2230 12303f 184050 1d4a5c 6cb4cc");
    this.darkWell = ramp("081a26 0e2632 133240 183c4c b0e4f0");
    this.header = ramp("123448 2c6c88 4490ac 60accc b8ecf8");
    this.gold = ramp("2c2410 80682c b49440 d8b85c fff0ac");
    this.fire = ramp("341620 8c3c48 bc5c5c e08474 ffc8ac");
    this.water = ramp("0c2c44 245c8c 3880b4 58a0d0 b0e0fc");
    this.green = ramp("0c2c24 28685c 408c74 60ac8c b0e8c4");
    this.red = ramp("301420 7c3048 ac4c5c d47078 ffb8b4");
    this.closeMark = ramp("ffffff")[0];
    this.tab = ramp("143c50 3c8cac 5cb0cc 84cce0 e4fcff");
    this.tabAlt = ramp("14304c 3c6490 5884b0 78a4cc c0e0f8");
    this.button = ramp("102c3c 2c6078 448098 60a0b8 b0e0f0");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    for (double[][] cloud : new double[][][] {
        {{84, 20, 6}, {95, 17, 8}, {108, 15, 9}, {121, 17, 8}, {132, 20, 6}}, {{296, 20, 6}, {308, 17, 8}, {321, 15, 9}, {334, 18, 7}},
        {{31, 142, 8}, {21, 147, 8}, {13, 153, 5}, {27, 155, 8}, {33, 160, 6}}, {{407, 128, 8}, {417, 133, 8}, {425, 139, 5}, {411, 141, 8}, {405, 146, 6}},
        {{128, 268, 7}, {141, 267, 9}, {155, 268, 8}, {167, 270, 5}}, {{306, 268, 7}, {293, 267, 9}, {279, 268, 8}, {267, 270, 5}}}) {
      Skies.cloud(c, this.outline, CLOUD, null, null, cloud);
    }
    // Weak gusts further away.
    this.gust(c, 60, 12, 44, 5, 0, false, 2.4, DEEP_AIR);
    this.gust(c, 18, 116, 26, 4.5, -90, false, 2.4, DEEP_AIR);
    this.gust(c, 420, 176, 30, 4.5, 90, false, 2.4, DEEP_AIR);
    this.gust(c, 250, 271, 40, 4, 180, false, 2.4, DEEP_AIR);
  }

  private void gust(Canvas c, double x, double y, double length, double curl, double turn, boolean up, double width, int[] tones) {
    Decoration.outlined(c, this.outline, layer -> Skies.gust(layer, x, y, length, curl, turn, up, width, tones));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("205068 286078 307088 3c8098");
    double[][] noise = Materials.noise(random, PW, PH, 60, 16);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        c.px(PX + x, PY + y, Scenery.tone(sky, noise[y][x] * 2.4 + (1 - (double) y / PH) * 1.5 - .3 + (Scenery.threshold(x, y) - .5) * .9));
      }
    }
    border(c, random, MARBLE);
    innerShadow(c, "102c3c");
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    for (double[][] cloud : new double[][][] {
        {{14, 262, 8}, {24, 254, 10}, {37, 256, 10}, {50, 261, 9}, {62, 266, 7}, {74, 270, 4}, {22, 268, 8}, {38, 268, 9}, {54, 270, 6}},
        {{424, 262, 8}, {414, 254, 10}, {401, 256, 10}, {388, 261, 9}, {376, 266, 7}, {364, 270, 4}, {416, 268, 8}, {400, 268, 9}, {384, 270, 6}}}) {
      Skies.cloud(c, this.outline, CLOUD, null, null, cloud);
    }
    // One big gust rolls into every corner.
    this.gust(c, 128, 25, 88, 9.5, 180, false, 4.4, AIR);
    this.gust(c, 142, 18, 66, 6, 180, false, 3.2, AIR);
    this.gust(c, 262, 23, 128, 10, 0, true, 4.4, AIR);
    this.gust(c, 306, 19, 76, 6.5, 0, false, 3.2, AIR);
    this.gust(c, 33, 128, 58, 8, -90, true, 3.6, AIR);
    this.gust(c, 405, 104, 56, 8, 90, true, 3.6, AIR);
    this.gust(c, 30, 172, 48, 9, 90, false, 4, AIR);
    this.gust(c, 408, 196, 36, 9, 90, false, 4, AIR);
    this.gust(c, 90, 262, 74, 8, 0, true, 3.8, AIR);
    this.gust(c, 348, 262, 74, 8, 180, false, 3.8, AIR);
    this.carried(c);
    this.nook(c);
  }

  /** What the wind takes along. */
  private void carried(Canvas c) {
    int[][] leaves = {{150, 9, 20, 0}, {238, 12, 340, 1}, {12, 98, 60, 1}, {426, 88, 120, 0}, {14, 196, 300, 0}, {424, 212, 40, 1}, {214, 272, 10, 0}, {196, 14, 200, 0}};
    int[][] tones = {ramp("1c4c2c 3c8848 70bc58 c4ec88"), ramp("6c3c10 b87820 ecb044 ffe89c")};
    for (int[] at : leaves) {
      Decoration.outlined(c, this.outline, layer -> Decoration.leaf(layer, at[0], at[1], at[2], 8, 2.4, tones[at[3]], Decoration.LeafShape.SLIM));
    }
    String plane = """
        kk..............
        kWkkk...........
        .kWWWkkk........
        .kSWWWWWkkk.....
        ..kSWWWWWWWkkk..
        ..kSSkkkWWWWWWkk
        ...kGkSWWkkkkk..
        ...kGSWkk.......
        ....kkk.........
        """;
    c.stamp(plane, key("kWSG", "0c2434 ffffff b8dcec 78acc4"), 6, 66);
    c.stamp(plane, key("kWSG", "0c2434 ffffff b8dcec 78acc4"), 416, 162, true);
    String feather = """
        .......kk
        .....kkWk
        ...kkWWWk
        ..kWWWWSk
        .kWWWWSk.
        .kWWWSk..
        kWWSSk...
        kWkkk....
        k........
        """;
    c.stamp(feather, key("kWS", "0c2434 ffffff a8d4e8"), 226, 4);
    c.stamp(feather, key("kWS", "0c2434 ffffff a8d4e8"), 176, 262, true);
    FrameParts.dots(c, "ffffff", new int[][] {{8, 118}, {24, 122}, {430, 108}, {412, 92}, {10, 214}, {428, 228}, {186, 6}, {270, 9}, {206, 278}, {244, 279}, {18, 88}, {422, 186}});
  }

  /** Small windmill on a hill below the portrait. */
  private void nook(Canvas c) {
    int x = NOOK.x();
    int y = NOOK.y();
    FrameParts.heap(c, x + 32, y + 15, 30, 5, 2.2, ramp("286048 3c8458 60a868 98d080"));
    int[] wood = ramp("4c2c1c 8c5c3c c49468 f0d0a0");
    for (int row = 0; row < 11; row++) {
      int half = 2 + row / 4;
      c.rect(x + 32 - half, y + 2 + row, half * 2 + 1, 1, wood[2]);
      c.px(x + 32 - half, y + 2 + row, wood[3]);
      c.px(x + 32 + half, y + 2 + row, wood[1]);
    }
    c.rect(x + 31, y + 9, 3, 4, wood[0]);
    c.rect(x + 29, y + 1, 7, 2, ramp("b04c48")[0]);
    c.rect(x + 30, y, 5, 1, ramp("d87068")[0]);
    for (int[] arm : new int[][] {{1, -1}, {1, 1}, {-1, 1}, {-1, -1}}) {
      for (int i = 1; i <= 6; i++) {
        c.px(x + 32 + arm[0] * i, y + 4 + arm[1] * i, wood[0]);
        if (i > 1) {
          c.px(x + 32 + arm[0] * i - arm[1], y + 4 + arm[1] * i, ramp("ffffff")[0]);
        }
      }
    }
    c.px(x + 32, y + 4, wood[0]);
    Skies.gust(c, x + 4, y + 6, 11, 2.4, 0, true, 1.5, AIR);
    Skies.gust(c, x + 45, y + 4, 9, 2.4, 0, false, 1.5, AIR);
  }
}
