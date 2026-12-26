package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Cabin in the snow: spruce wood under a thick layer of snow, icicles, warm lanterns, firs, and a snowman. */
final class SnowTheme extends Theme {

  static final int[] SPRUCE = ramp("20120a 4c2f1a 6e4828 8e6238 bc9058");
  private static final int[] SNOW = ramp("a4bce0 e0ecfc ffffff");
  private static final int[] ICE = ramp("4c90c4 98d0f0 e8faff");
  private static final int[] FIR = ramp("0c2c28 174438 24604a 3a805c 60a47c");

  private static final String LANTERN = """
      ...kk...
      ..k..k..
      ...kk...
      .kkkkkk.
      kGGGGGgk
      .kyYYyk.
      .kYWWYk.
      .kYWWYk.
      .kyYYyk.
      kGGGGGgk
      .kkkkkk.
      """;

  static final String FLAKE = """
      ...w...
      .w.w.w.
      ..www..
      wwwWwww
      ..www..
      .w.w.w.
      ...w...
      """;

  static final String SNOWMAN = """
      ....kkkkk....
      ....kddDk....
      ....krrrk....
      ..kkkkkkkkk..
      ...kWWWWwk...
      ..kWkWWkWwk..
      ..kWWWooowk..
      ...kWWWwwk...
      ...krrRrrkk..
      ..kWWWWrRwk..
      bbkWWkWrrwkbb
      .kWWWWWWwwwk.
      .kWWWkWWwwwk.
      .kWWWWWwwwwk.
      ..kwwwwwwwk..
      ...kkkkkkk...
      """;

  SnowTheme() {
    super("snow", "0c1420");
    this.well = ramp("121019 1a1724 28242f 322d3a a8c4e4");
    this.darkWell = ramp("0c0b12 13111a 1e1b26 26222f a8c4e4");
    this.header = ramp("180e08 4c2e18 6a4426 8a5e36 c49a64");
    this.gold = ramp("2c1c08 7c5010 a87418 d09c28 ffe07c");
    this.fire = ramp("2c0a08 842018 b43424 dc5434 ffa07c");
    this.water = ramp("0c1c34 24508c 3870b0 5094d0 acdcfc");
    this.green = ramp("0a2018 1c4c34 2c6c48 409060 94d4a0");
    this.red = ramp("260808 6c1418 9c2424 c84038 f88c78");
    this.closeMark = rgb("fff8f0");
    this.tab = ramp("0c1c34 2c5488 4070ac 5890cc b8e0fc");
    this.tabAlt = ramp("180e08 4a3020 684830 886344 c09870");
    this.button = ramp("180e08 482c18 624024 805838 b88c5c");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Scenery.fir(c, random, 18, 274, 62, FIR, SNOW);
    Scenery.fir(c, random, 32, 278, 44, FIR, SNOW);
    Scenery.fir(c, random, 419, 274, 68, FIR, SNOW);
    Scenery.fir(c, random, 405, 278, 48, FIR, SNOW);
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.planks(c, random, PX, PY, PW, PH, ramp("20140d 38241a 493122 5a3e2c"), 14);
    border(c, random, SPRUCE);
    innerShadow(c, "1c110a");
    for (int x : new int[] {PX - 3, R - 13}) {
      for (int y : new int[] {PY - 3, B - 13}) {
        // The ends of two logs that lie on each other.
        FrameParts.block(c, x, y, 16, 16, SPRUCE);
        c.notched(x + 2, y + 2, 12, 12, 3, SPRUCE[1]);
        c.notched(x + 3, y + 3, 10, 10, 2, rgb("c89c64"));
        c.notched(x + 5, y + 5, 6, 6, 1, rgb("a47844"));
        c.notched(x + 6, y + 6, 4, 4, 1, rgb("d8b078"));
        c.rect(x + 7, y + 7, 2, 2, rgb("8c6034"));
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    FrameParts.icicles(c, 62, PY + 6, ICE, 5, 9, 4, 7, 3);
    FrameParts.icicles(c, 168, PY + 6, ICE, 3, 6, 4);
    FrameParts.icicles(c, 238, PY + 6, ICE, 4, 8, 5, 3, 6);
    FrameParts.icicles(c, 340, PY + 6, ICE, 4, 10, 6, 3, 8);
    FrameParts.layer(c, PX - 6, R + 6, PY - 1, 7, 2, SNOW);
    FrameParts.layer(c, PX + 60, PX + 150, PY - 3, 5, 14, SNOW);
    FrameParts.layer(c, 270, 370, PY - 3, 5, 31, SNOW);
    FrameParts.layer(c, PX + 8, R - 8, B - 8, 2, 77, SNOW);
    for (int[] heap : new int[][] {{26, 280, 27, 17}, {68, 280, 34, 10}, {130, 280, 40, 5}, {412, 280, 27, 17}, {370, 280, 34, 10}, {308, 280, 40, 5}}) {
      FrameParts.heap(c, heap[0], heap[1], heap[2], heap[3], heap[0], ramp("8cacd8 bcd4f0 e4f0fc ffffff"));
    }
    Map<Character, Integer> lamp = key("kGgyYW", "1c1820 6c6878 484454 e88c1c ffc84c fff8d0");
    for (int[] at : new int[][] {{26, 58}, {404, 58}}) {
      int side = at[0] < 200 ? 1 : -1;
      c.rect(side > 0 ? at[0] + 2 : at[0] - 4, at[1] - 3, 10, 3, SPRUCE[1]);
      c.rect(side > 0 ? at[0] + 2 : at[0] - 4, at[1] - 3, 10, 1, SPRUCE[4]);
      c.stamp(LANTERN, lamp, at[0], at[1]);
    }
    Map<Character, Integer> flake = key("wW", "c8dcf8 ffffff");
    for (int[] at : new int[][] {{8, 20}, {20, 104}, {4, 140}, {424, 24}, {412, 112}, {428, 150}, {14, 44}}) {
      c.stamp(FLAKE, flake, at[0], at[1]);
    }
    FrameParts.dots(c, "f4faff", new int[][] {{26, 30}, {5, 74}, {29, 88}, {10, 124}, {28, 136}, {16, 166}, {408, 36}, {432, 60}, {420, 84}, {434, 106}, {406, 132}, {422, 168}});
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    FrameParts.layer(c, x, x + 64, floor - 1, 3, 4, SNOW);
    c.stamp(SNOWMAN, key("kdDrRWwob", "1c1c2c 2c2c3c 4c4c60 b82828 e85848 ffffff c4d8f0 f88c28 5c3c20"), x + 25, floor - 16);
    Scenery.fir(c, random, x + 10, floor - 1, 15, FIR, SNOW);
    Scenery.fir(c, random, x + 54, floor - 1, 13, FIR, SNOW);
  }
}
