package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Fortress in the Nether, grown over by a huge red fungus whose lamps glow, with lava, fire, and small ghasts. */
final class NetherTheme extends Theme {

  static final int[] BLACKSTONE = ramp("141016 2a232d 3d3442 554a5b 7d7086");
  static final int[] LAVA = ramp("8c1c04 d8480c f88418 ffc040 fff0a0");
  static final int[] WART = ramp("4c0a14 7c1420 b42430 e04840 ff8c6c");
  private static final int[] STEM = ramp("2c0e20 5c2440 8c4464");
  private static final int[] GOLD = ramp("3a1c06 a8680c e8a81c ffd84c fff4a8");
  private static final Map<Character, Integer> EMBER = key("pP", "f87c18 ffd060");

  static final String FLAME = """
      ....r.....
      ...rr.....
      ...rrr..r.
      .r.rorr.r.
      .rrroorrr.
      .rooooorrr
      rroooyoorr
      rooyyyyoor
      rooyyyyyor
      royyWWyyor
      royWWWWyor
      .oyWWWWyo.
      ..oyyyyo..
      """;

  /** Lamp that grows between the warts of the fungus. */
  static final String LIGHT = """
      .oooo.
      oyYYyo
      oYWWYo
      oYWWYo
      oyYYyo
      .oooo.
      """;

  static final String LANTERN = """
      ....k....
      ....k....
      ...kgk...
      ..kgGgk..
      .kkkkkkk.
      kgGGGGGgk
      .koyyyok.
      .kyYWYyk.
      .kyWWWyk.
      .kyYWYyk.
      .koyyyok.
      kgGGGGGgk
      .kkkkkkk.
      """;

  static final String GHAST = """
      ..kkkkkkkkkkkk..
      .kWWWWWWWWWWwgk.
      kWWWWWWWWWWWWwgk
      kWWddWWWWWddWwgk
      kWWkkkWWWkkkWwgk
      kWWWrWWWWWrWWwgk
      kWWWrWkkkWrWwwgk
      kWWWWWkrkWWWwwgk
      kWWWWWkkkWWwwggk
      kWWWWWWWWwwwwggk
      kwwwwwwwwwwggggk
      kgkwgkwgkkwgkwgk
      kgk.gk.wgk.gkkgk
      .k..gk.kgk.gk.k.
      ....gk..k..kk...
      ....k...........
      """;

  static final String FUNGUS = """
      ....kkkkk....
      ..kkRRrRRkk..
      .kRRoRRRRrrk.
      kRRRRRRoRRrrk
      kRoRRrRRRRrdk
      kdrRRRRRrrddk
      .kkddkkkddkk.
      ...kksSskk...
      ....ksSsk....
      ....ksSsk....
      ...kssSssk...
      ...kkkkkkk...
      """;

  NetherTheme() {
    super("nether", "12080a");
    this.well = ramp("16080b 1e0c10 2e1217 38181d a04838");
    this.darkWell = ramp("0e0507 160a0c 200d11 281216 e8881c");
    this.header = ramp("16080b 541820 74242c 98343c e47860");
    this.gold = ramp("3a1c06 86480a b4740e d8981c ffdc54");
    this.fire = ramp("300804 8c2408 bc3c0c e45c14 ffa848");
    this.water = ramp("0c2024 184c50 22686a 2f8a86 74d0c0");
    this.green = ramp("0c2420 14504a 1c6e62 2c927c 74d4b0");
    this.red = ramp("200608 6a1014 981a1c c43028 f4785a");
    this.closeMark = rgb("ffe8b8");
    this.tab = ramp("2c0c04 8c300c bc4c10 e0701c ffb454");
    this.tabAlt = ramp("1c0c18 4c2440 6c3858 8c5074 c488ac");
    this.button = ramp("140a0e 4c1a22 6a2a32 8a3c42 cc7470");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    // The fungus grows up at the left side, like a tree.
    Plants.branch(c, 19, 268, 9, 150, 34, 14, 13, 6, STEM);
    Plants.branch(c, 15, 190, 4, 168, 5, 140, 5, 2, STEM);
    Plants.branch(c, 18, 262, 8, 270, 3, 276, 7, 3, STEM);
    Plants.branch(c, 21, 262, 28, 270, 38, 276, 7, 3, STEM);
    Plants.foliage(c, random, new int[] {WART[0], WART[1]}, .8, blob(42, 16, 34, 13), blob(108, 15, 34, 8), blob(10, 134, 9, 11), blob(394, 262, 30, 10), blob(36, 262, 26, 9),
        blob(200, 264, 44, 5), blob(PX - 2, 206, 7, 16), blob(R + 2, 60, 8, 20));
    for (int[] column : new int[][] {{406, 214, 11}, {417, 232, 11}, {427, 248, 10}}) {
      Materials.beamDown(c, random, column[0], column[1], column[2], 279 - column[1], BLACKSTONE);
      c.rect(column[0], column[1], column[2], 2, BLACKSTONE[4]);
    }
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.bricks(c, random, PX, PY, PW, PH, ramp("180a0d 2c1116 3c181d 502428"), 16, 8);
    border(c, random, BLACKSTONE);
    innerShadow(c, "140709");
    for (int x : new int[] {PX - 3, R - 13}) {
      for (int y : new int[] {PY - 3, B - 13}) {
        FrameParts.block(c, x, y, 16, 16, BLACKSTONE);
        FrameParts.block(c, x + 3, y + 3, 10, 10, GOLD);
        c.rect(x + 6, y + 6, 4, 4, GOLD[0]);
        c.rect(x + 6, y + 6, 3, 3, LAVA[2]);
      }
    }
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    FrameParts.drips(c, LAVA, 246, PY - 1, 4, 9, 5, 12, 4, 7, 3);
    FrameParts.drips(c, LAVA, 330, PY - 1, 3, 7, 11, 5, 3);
    FrameParts.drips(c, LAVA, R - 9, 118, 26, 14);
    Plants.branch(c, 26, 36, 84, 8, 206, 20, 8, 2, STEM);
    for (int[] vine : new int[][] {{8, 30, 34}, {20, 28, 22}, {54, 22, 16}, {70, 20, 24}, {94, 20, 14}, {132, 19, 20}, {150, 19, 12}, {192, 20, 16}, {4, 142, 22}, {14, 142, 14}, {R + 5, 76, 26}, {R + 11, 70, 16}}) {
      Plants.vine(c, random, vine[0], vine[1], vine[2], WART[1], WART, 2);
    }
    Plants.foliage(c, random, WART, blob(38, 18, 26, 11), blob(72, 14, 18, 7), blob(33, 42, 8, 13));
    Plants.foliage(c, random, WART, blob(122, 14, 20, 6), blob(150, 17, 13, 4), blob(196, 18, 14, 4));
    Plants.foliage(c, random, WART, blob(10, 134, 8, 8), blob(PX - 3, 208, 5, 11), blob(R + 2, 58, 6, 14));
    Plants.foliage(c, random, WART, blob(36, 260, 20, 8), blob(66, 264, 18, 5), blob(396, 262, 18, 7), blob(364, 264, 18, 5));
    Plants.foliage(c, random, WART, .9, blob(196, 263, 22, 4), blob(236, 264, 16, 3));
    Map<Character, Integer> light = key("oyYW", "c04c14 f89830 ffd060 fffbe0");
    for (int[] at : new int[][] {{22, 8}, {44, 16}, {60, 6}, {30, 38}, {82, 11}, {116, 8}, {136, 13}, {192, 13}, {6, 130}, {30, 200}, {400, 48}, {24, 254}, {48, 260}, {74, 260}, {386, 258}, {360, 260}, {200, 259}}) {
      c.stamp(LIGHT, light, at[0], at[1]);
    }
    Map<Character, Integer> lantern = key("kgGoyYW", "140c10 5c5060 9c90a0 d8641c f8a030 ffd868 fffbe0");
    c.stamp(LANTERN, lantern, 18, 54);
    c.stamp(LANTERN, lantern, R + 14, 88);
    Map<Character, Integer> fire = key("royW", "d8380c f87c18 ffc83c fff8c8");
    c.stamp(FLAME, fire, 406, 201);
    c.stamp(FLAME, fire, 417, 219, true);
    c.stamp(FLAME, fire, 427, 235);
    Map<Character, Integer> ghast = key("kWwgdr", "3a3440 f4f0f0 d8d0d8 a89cac 8c8090 d87070");
    c.stamp(GHAST, ghast, 414, 24, true);
    c.stamp(GHAST, ghast, 418, 164, true);
    Plants.scatter(c, random, 16, 2, 60, 34, 200, Sprites.PETALS, EMBER);
    Plants.scatter(c, random, 14, 404, 20, 30, 190, Sprites.PETALS, EMBER);
    Plants.scatter(c, random, 8, 230, 3, 160, 10, Sprites.PETALS, EMBER);
    this.nook(c);
  }

  /** Small lake of lava between two fungi. */
  private void nook(Canvas c) {
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    c.rect(x + 14, floor - 4, 36, 4, BLACKSTONE[1]);
    c.rect(x + 16, floor - 4, 32, 2, LAVA[2]);
    c.rect(x + 19, floor - 4, 9, 1, LAVA[4]);
    c.rect(x + 34, floor - 3, 8, 1, LAVA[3]);
    c.stamp(FUNGUS, key("kRrodsS", "2c0810 dc4438 a8242c ffc050 6c101c b89080 f0d4bc"), x + 1, floor - 12);
    c.stamp(FUNGUS, key("kRrodsS", "06242c 30b0a0 14807c ffc050 0c5458 7c5c8c b894c4"), x + 50, floor - 12);
    c.stamp(FLAME, key("royW", "d8380c f87c18 ffc83c fff8c8"), x + 27, floor - 14);
  }
}
