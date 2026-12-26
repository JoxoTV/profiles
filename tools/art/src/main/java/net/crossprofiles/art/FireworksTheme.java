package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Night of fireworks: they burst all around a black frame with golden edges, over boxes full of rockets. */
final class FireworksTheme extends Theme {

  static final int[] LACQUER = ramp("08060c 1c1826 2e283c 463e5a 7c6c98");
  static final int[] GOLD = ramp("3a2006 a8700c f0b428 ffdc64 fff8c4");

  FireworksTheme() {
    super("fireworks", "06040c");
    this.well = ramp("0a0814 100c1e 191430 221c40 d09c38");
    this.darkWell = ramp("06040c 0a0814 110d20 18132c ffcc4c");
    this.header = ramp("0e0a18 2c2444 40355e 584a7e 9c8ac8");
    this.gold = ramp("3a2006 8c5c08 bc8410 e4ac20 ffe880");
    this.fire = ramp("300610 8c1430 c42440 f04c58 ffa89c");
    this.water = ramp("0a1838 1c4494 2c68cc 4490f4 a4dcff");
    this.green = ramp("08200c 14602c 228c44 38c064 a4f8a8");
    this.red = ramp("28060c 74141c ac2028 dc3c40 ff9c8c");
    this.closeMark = rgb("fff8e8");
    this.tab = ramp("240a34 641c84 902cb8 bc4ce4 f0acff");
    this.tabAlt = ramp("0e0a18 342a50 4a3e6c 665894 a898d4");
    this.button = ramp("0e0a18 30284a 463c66 5e5286 a090cc");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    // The biggest ones burst behind the frame, so their light comes out all around it.
    Burst.grand(c, 28, 34, 27, Burst.Kind.FLOWER, Burst.RED, Burst.GOLD);
    Burst.grand(c, 410, 34, 27, Burst.Kind.FLOWER, Burst.BLUE, Burst.PINK);
    Burst.grand(c, 22, 88, 21, Burst.Kind.RING, Burst.GREEN, Burst.GOLD);
    Burst.grand(c, 416, 90, 21, Burst.Kind.RING, Burst.GOLD, Burst.RED);
    Burst.grand(c, 22, 140, 21, Burst.Kind.WILLOW, Burst.GOLD, Burst.PINK);
    Burst.grand(c, 416, 142, 21, Burst.Kind.WILLOW, Burst.VIOLET, Burst.GREEN);
    Burst.grand(c, 22, 196, 21, Burst.Kind.FLOWER, Burst.PINK, Burst.BLUE);
    Burst.grand(c, 416, 198, 21, Burst.Kind.FLOWER, Burst.GREEN, Burst.GOLD);
    int[][] colors = {Burst.GOLD, Burst.VIOLET, Burst.GREEN, Burst.PINK, Burst.BLUE, Burst.RED, Burst.GOLD};
    for (int i = 0; i < 7; i++) {
      int x = 82 + i * 46;
      Burst.grand(c, x, 17, 16, Burst.Kind.values()[i % 3], colors[i], colors[(i + 2) % 7]);
      Burst.grand(c, x, 266, 15, Burst.Kind.values()[(i + 1) % 3], colors[(i + 3) % 7], colors[(i + 5) % 7]);
    }
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("0e0a1c 141028 1c1636 261d46");
    double[][] noise = Materials.noise(random, PW, PH, 36, 24);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        c.px(PX + x, PY + y, Scenery.tone(sky, noise[y][x] * 2.4 + (double) y / PH * 1.6 - .3 + (Scenery.threshold(x, y) - .5) * .9));
      }
    }
    int[] sparks = ramp("ff8c84 ffe070 98d8ff e4acff 98ffa0 ffffff");
    for (int i = 0; i < 130; i++) {
      c.px(PX + random.between(9, PW - 9), PY + random.between(9, PH - 9), sparks[random.below(sparks.length)]);
    }
    border(c, random, LACQUER);
    innerShadow(c, "06040c");
    // Thin golden lines along both sides of the border.
    for (int inset : new int[] {1, 6}) {
      c.rect(PX + inset, PY + inset, PW - inset * 2, 1, GOLD[inset == 1 ? 3 : 1]);
      c.rect(PX + inset, B - 1 - inset, PW - inset * 2, 1, GOLD[inset == 1 ? 1 : 2]);
      c.rect(PX + inset, PY + inset, 1, PH - inset * 2, GOLD[inset == 1 ? 3 : 1]);
      c.rect(R - 1 - inset, PY + inset, 1, PH - inset * 2, GOLD[inset == 1 ? 1 : 2]);
    }
    for (int x : new int[] {PX - 4, R - 13}) {
      for (int y : new int[] {PY - 4, B - 13}) {
        FrameParts.block(c, x, y, 17, 17, GOLD);
        FrameParts.block(c, x + 3, y + 3, 11, 11, LACQUER);
        Burst.draw(c, x + 8, y + 8, 4, Burst.Kind.FLOWER, Burst.GOLD, 1);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    // Smaller ones shine on top of the border.
    Object[][] bursts = {{150, 21, 9.0, Burst.Kind.STAR, Burst.GOLD}, {288, 21, 9.0, Burst.Kind.STAR, Burst.PINK}, {PX + 3, 114, 9.0, Burst.Kind.FLOWER, Burst.BLUE}, {R - 4, 116, 9.0, Burst.Kind.FLOWER, Burst.RED},
        {PX + 3, 168, 9.0, Burst.Kind.STAR, Burst.GOLD}, {R - 4, 170, 9.0, Burst.Kind.STAR, Burst.GOLD}, {174, 259, 9.0, Burst.Kind.FLOWER, Burst.GREEN}, {264, 259, 9.0, Burst.Kind.FLOWER, Burst.VIOLET}};
    for (Object[] burst : bursts) {
      Burst.draw(c, (Integer) burst[0], (Integer) burst[1], (Double) burst[2], (Burst.Kind) burst[3], (int[]) burst[4], 1);
    }
    int[][] colors = {Burst.RED, Burst.BLUE, Burst.GOLD, Burst.GREEN, Burst.PINK, Burst.VIOLET};
    for (int side : new int[] {0, 1}) {
      int left = side == 0 ? 6 : 392;
      for (int i = 0; i < 5; i++) {
        Burst.rocket(c, left + 6 + i * 7, 234 + (i % 2 == 0 ? 0 : 6) + i % 3 * 2, colors[(i + side * 3) % colors.length], 18);
      }
      box(c, left, 258, 40, 20, side == 0 ? Burst.RED : Burst.BLUE);
    }
    int[] sparks = ramp("ff8c84 ffe070 98d8ff e4acff 98ffa0 ffffff");
    for (int i = 0; i < 90; i++) {
      int x = i % 3 == 0 ? random.between(4, 34) : i % 3 == 1 ? random.between(404, 434) : random.between(40, 400);
      int y = i % 3 < 2 ? random.between(4, 226) : i % 2 == 0 ? random.between(1, 14) : random.between(266, 281);
      c.px(x, y, sparks[random.below(sparks.length)]);
    }
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    Burst.rocket(c, x + 10, floor - 15, Burst.RED, 5);
    Burst.rocket(c, x + 20, floor - 13, Burst.GOLD, 3);
    fountain(c, x + 36, floor);
    Burst.draw(c, x + 54, floor - 8, 7, Burst.Kind.FLOWER, Burst.VIOLET, 1);
  }

  /** Box with stripes and a golden star, in which the rockets stand. */
  static void box(Canvas c, int x, int y, int w, int h, int[] tones) {
    c.rect(x, y, w, h, rgb("14101c"));
    for (int dx = 1; dx < w - 1; dx++) {
      boolean stripe = Math.floorMod(dx, 10) < 5;
      c.rect(x + dx, y + 1, 1, h - 2, stripe ? tones[1] : rgb("fff0dc"));
      c.rect(x + dx, y + h - 4, 1, 3, stripe ? tones[0] : rgb("d0b4b0"));
    }
    c.rect(x + 1, y + 1, w - 2, 2, GOLD[3]);
    c.rect(x + 1, y + 3, w - 2, 1, GOLD[1]);
    c.rect(x + w / 2 - 6, y + 6, 12, 10, rgb("14101c"));
    c.rect(x + w / 2 - 5, y + 7, 10, 8, tones[0]);
    Burst.draw(c, x + w / 2, y + 11, 3, Burst.Kind.FLOWER, Burst.GOLD, 1);
  }

  /** Small volcano that sprays golden sparks. */
  static void fountain(Canvas c, int x, int ground) {
    int[] paper = Burst.PINK;
    for (int row = 0; row < 6; row++) {
      int half = 1 + row * 2 / 3;
      c.rect(x - half - 1, ground - 6 + row, half * 2 + 3, 1, rgb("14101c"));
      c.rect(x - half, ground - 6 + row, half * 2 + 1, 1, paper[row % 3 == 0 ? 2 : 1]);
    }
    int[][] sparks = {{0, 8, 3}, {-1, 10, 2}, {1, 11, 2}, {0, 13, 3}, {-3, 12, 2}, {3, 12, 1}, {-4, 10, 1}, {5, 10, 2}, {-5, 8, 1}, {6, 8, 1}, {-2, 15, 1}, {2, 15, 2}};
    for (int[] spark : sparks) {
      c.px(x + spark[0], ground - spark[1], Burst.GOLD[spark[2]]);
    }
  }
}
