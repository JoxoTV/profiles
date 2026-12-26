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
      Burst.grand(c, x, 264, 15, Burst.Kind.values()[(i + 1) % 3], colors[(i + 3) % 7], colors[(i + 5) % 7]);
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
      int[] tops = {232, 224, 229, 234};
      for (int i = 0; i < 4; i++) {
        Burst.rocket(c, left + 6 + i * 9, tops[side == 0 ? i : 3 - i], colors[(i + side * 3) % colors.length], 20);
      }
      box(c, left, 258, 40, 20, side == 0 ? Burst.RED : Burst.BLUE);
    }
    int[] sparks = ramp("ff8c84 ffe070 98d8ff e4acff 98ffa0 ffffff");
    for (int i = 0; i < 90; i++) {
      int x = i % 3 == 0 ? random.between(4, 34) : i % 3 == 1 ? random.between(404, 434) : random.between(40, 400);
      int y = i % 3 < 2 ? random.between(4, 226) : i % 2 == 0 ? random.between(1, 14) : random.between(266, 281);
      c.px(x, y, sparks[random.below(sparks.length)]);
    }
    this.nook(c);
  }

  /** What belongs to the last night of the year: a rocket, a volcano, a sparkler, and a pig that brings luck. */
  private void nook(Canvas c) {
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    Burst.rocket(c, x + 5, floor - 16, Burst.RED, 3);
    volcano(c, x + 20, floor);
    // Sparkler with a hot, white middle.
    Decoration.outlined(c, rgb("14101c"), layer -> Plants.branch(layer, x + 33, floor - 1, x + 35, floor - 4, x + 38, floor - 8, 1, 1, ramp("6c5870 a894a8 e4d4e0")));
    for (int ray = 0; ray < 14; ray++) {
      double angle = ray * Math.TAU / 14 + .2;
      double length = ray % 2 == 0 ? 6.6 : 4.4;
      for (double far = 1.5; far <= length; far += .5) {
        c.px(Math.floor(x + 39 + Math.cos(angle) * far + .5), Math.floor(floor - 9 + Math.sin(angle) * far + .5), GOLD[far < length * .45 ? 4 : far < length * .8 ? 3 : 2]);
      }
    }
    c.rect(x + 38, floor - 10, 3, 3, rgb("ffffff"));
    String pig = """
        ..kk....kk...
        .kPPk..kPPk..
        .kPPPPPPPPPkk.
        kPPkPPPkPPPPPk
        kPPPnnnPPPPPPk
        kPPnknknPPPPPk
        kSPPnnnPPPPPSk
        .kSPPPPPPPPSSk
        .kPPkkkkPPkPPk
        ..kk....kk.kk.
        """;
    c.stamp(pig, Palette.key("kPnS", "3c1024 ffa8c0 ff78a0 e07898"), x + 49, floor - 10);
    // Lucky clover in its mouth.
    int[] clover = ramp("146c2c 38c054 a4f484");
    for (int[] leaf : new int[][] {{-2, -2}, {1, -2}, {-2, 1}, {1, 1}}) {
      c.rect(x + 47 + leaf[0], floor - 4 + leaf[1], 2, 2, clover[1]);
    }
    c.px(x + 45, floor - 6, clover[2]);
    c.px(x + 48, floor - 6, clover[2]);
    c.px(x + 47, floor - 4, clover[0]);
  }

  /** Lacquered chest with golden fittings and a star, in which the rockets stand. */
  static void box(Canvas c, int x, int y, int w, int h, int[] tones) {
    int dark = rgb("14101c");
    c.rect(x, y, w, h, dark);
    // Boards that catch the light from the upper left.
    for (int dx = 1; dx < w - 1; dx++) {
      int board = (dx - 1) % 7;
      for (int dy = 4; dy < h - 1; dy++) {
        int tone = board == 6 ? 0 : dy < 6 || board == 0 ? 2 : 1;
        c.px(x + dx, y + dy, dy > h - 4 ? Palette.mix(tones[0], dark, .45) : tone == 1 && (dx * 5 + dy * 3) % 17 == 0 ? tones[0] : tones[tone]);
      }
    }
    // The rim is wider than the chest.
    c.rect(x - 1, y - 1, w + 2, 6, dark);
    c.rect(x, y, w, 1, GOLD[4]);
    c.rect(x, y + 1, w, 2, GOLD[2]);
    c.rect(x, y + 3, w, 1, GOLD[1]);
    for (int dx = 3; dx < w - 2; dx += 6) {
      c.px(x + dx, y + 1, GOLD[4]);
      c.px(x + dx, y + 2, GOLD[1]);
    }
    // Golden corners.
    for (int side : new int[] {0, 1}) {
      for (int i = 0; i < 6; i++) {
        int left = side == 0 ? x + 1 : x + w - 1 - (6 - i);
        c.rect(left, y + h - 2 - i, 6 - i, 1, GOLD[i == 0 ? 1 : 2]);
        c.px(side == 0 ? x + 1 : x + w - 2, y + h - 2 - i, GOLD[side == 0 ? 3 : 1]);
      }
      c.px(side == 0 ? x + 3 : x + w - 4, y + h - 4, GOLD[4]);
    }
    // Round plate with a star.
    int mx = x + w / 2;
    int my = y + 5 + (h - 5) / 2;
    for (int dy = -6; dy <= 6; dy++) {
      for (int dx = -6; dx <= 6; dx++) {
        double far = Math.hypot(dx, dy);
        if (far <= 6.3) {
          c.px(mx + dx, my + dy, far > 5.3 ? dark : far > 4.3 ? GOLD[dx + dy < 0 ? 3 : 1] : LACQUER[1]);
        }
      }
    }
    Shape.smooth(c, Shape.star(mx, my, 4.2, 1.9), GOLD, (px, py) -> 3.4 - (py - my) * .2);
  }

  /** Little volcano with bent stripes that sprays a fountain of golden and pink sparks. */
  static void volcano(Canvas c, int x, int ground) {
    int[] paper = Burst.VIOLET;
    c.stamp("""
        ....p.....w.....p....
        .p....y...y...y....p.
        ...y...w.yWy.w...y...
        p....y...yWy...y....p
        ..y....w.yWy.w....y..
        ....w...wWWWw...w....
        .......w.yWy.w.......
        .........yWy.........
        """, Palette.key("pwyW", "ff8cd0 fff4c8 ffc83c ffffff"), x - 10, ground - 16);
    for (int row = 0; row < 8; row++) {
      int half = 1 + (row * 5 + 3) / 7;
      c.rect(x - half - 1, ground - 8 + row, half * 2 + 3, 1, rgb("14101c"));
      for (int dx = -half; dx <= half; dx++) {
        boolean stripe = Math.floorMod(dx + row, 5) < 2;
        c.px(x + dx, ground - 8 + row, row == 0 ? GOLD[4] : row == 1 || row == 7 ? GOLD[dx > half - 1 ? 1 : 2] : stripe ? rgb("fff0dc") : paper[dx < -half / 2 ? 2 : dx > half / 2 ? 0 : 1]);
      }
    }
  }
}
