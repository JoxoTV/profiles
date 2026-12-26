package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.Map;

/** Purpur palace at the end of the world: chorus plants on floating islands, violet bloom, and crystals. */
final class EndTheme extends Theme {

  static final int[] END_STONE = ramp("3c3826 8c8658 bcb67e dcd8a0 f6f4cc");
  static final int[] PURPUR = ramp("2c1230 6c3c74 985c9c c08cc4 f0c4f0");
  private static final int[] BLOOM = ramp("2c1450 502480 7c44b8 ac74e8 e0b4ff");
  private static final int[] OBSIDIAN = ramp("08060e 1a1230 2c2048 44346c 6c549c");
  private static final Map<Character, Integer> SPARK = key("pP", "a864d8 f0c0ff");

  static final String FLOWER = """
      ..kkkk..
      .kWWWwk.
      kWWppWwk
      kWpvvpwk
      kWpvvpwk
      kwWppwwk
      .kwwwwk.
      ..kkkk..
      """;

  static final String CRYSTAL = """
      .....kk.....
      ....kPPk....
      ...kPWWpk...
      ..kPWWPppk..
      .kPWWPPPppk.
      kPWPPkkPPppk
      kPPPPkkPppvk
      .kPPPPPppvk.
      ..kPPPppvk..
      ...kPppvk...
      ....kpvk....
      .....kk.....
      """;

  static final String EYE = """
      ..kkkkkk..
      .kdggggdk.
      kdgGGGGgdk
      kgGGkkWGgk
      kgGGkkGGgk
      kgGGkkGGgk
      kgGGkkGGgk
      kdgGGGGgdk
      .kdggggdk.
      ..kkkkkk..
      """;

  private static final String EGG = """
      .....kk.....
      ....kvVk....
      ...kvVpvk...
      ..kvvvvvvk..
      ..kvPvvVvk..
      .kvvvvvvpvk.
      .kvVpvvvvvk.
      kvvvvvPvvVvk
      kvPvvvvvvvvk
      kvvvvVvvpvvk
      .kvpvvvvvvk.
      ..kkkkkkkk..
      """;

  EndTheme() {
    super("the_end", "0e0814");
    this.well = ramp("120a1a 180e22 221530 2c1c3c a87cc8");
    this.darkWell = ramp("0a0610 100a18 180f22 20152c e0b0f8");
    this.header = ramp("1a0c20 4c2c54 68406f 88588e c494c8");
    this.gold = ramp("2c2410 6c5c28 948040 b8a45c f0e4a0");
    this.fire = ramp("240a2c 6c2070 943090 bc4cb0 f09ce0");
    this.water = ramp("08201c 14504a 1c7060 2c9880 7ce4bc");
    this.green = ramp("0a201c 1c5046 2c6e5c 429478 90dcb0");
    this.red = ramp("200a24 5c1c50 84305e ac4a70 e88ca0");
    this.closeMark = rgb("fff4f8");
    this.tab = ramp("1c0c28 542c74 744098 945cb8 cc9ce8");
    this.tabAlt = ramp("26221a 6c6644 8c865a aca674 e0dca8");
    this.button = ramp("120a18 3c2648 543862 6e4e7e a886b8");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    Plants.foliage(c, random, new int[] {BLOOM[0], BLOOM[1]}, .8, blob(54, 18, 28, 10), blob(384, 18, 28, 10), blob(130, 16, 24, 6), blob(308, 16, 24, 6),
        blob(PX - 2, 88, 8, 22), blob(R + 2, 88, 8, 22), blob(110, 265, 34, 5), blob(330, 265, 34, 5));
    int[] ground = ramp("6c6844 8c8658 bcb67e dcd8a0 f6f4cc");
    int[] rock = ramp("4c4634 6c6448 8c845c a8a074 c4bc8c dcd4a8");
    Scenery.island(c, 26, 256, 25, ground, rock);
    Scenery.island(c, 412, 256, 25, ground, rock);
    chorus(c, 19, 252, 1, 132);
    chorus(c, 419, 252, -1, 150);
  }

  /** Plant with knots in its stalk. Its arms go out in turn to both sides, and each of them carries a flower. */
  private static void chorus(Canvas c, int x, int ground, int side, int height) {
    int[] tones = ramp("4c2c58 7c5088 a878b0 d4a8d8");
    int[][] arms = {{side * -11, 26, 20}, {side * 11, 48, 26}, {side * -11, 78, 18}, {side * 10, 100, 16}};
    stalk(c, x, ground, ground - height, tones);
    for (int[] arm : arms) {
      int y = ground - arm[1];
      c.rect(Math.min(x, x + arm[0]), y - 2, Math.abs(arm[0]) + 1, 5, tones[1]);
      c.rect(Math.min(x, x + arm[0]), y - 2, Math.abs(arm[0]) + 1, 2, tones[2]);
      c.rect(Math.min(x, x + arm[0]), y - 2, Math.abs(arm[0]) + 1, 1, tones[3]);
      stalk(c, x + arm[0], y + 1, y - arm[2], tones);
      c.stamp(FLOWER, flower(), x + arm[0] - 4, y - arm[2] - 6);
    }
    c.stamp(FLOWER, flower(), x - 4, ground - height - 6);
  }

  private static void stalk(Canvas c, int x, int bottom, int top, int[] tones) {
    for (int y = top; y <= bottom; y++) {
      int half = Math.floorMod(bottom - y, 12) < 3 ? 3 : 2;
      c.rect(x - half, y, half * 2 + 1, 1, tones[1]);
      c.rect(x - half + 1, y, half + 1, 1, tones[2]);
      c.px(x - half + 1, y, tones[3]);
      c.px(x + half, y, tones[0]);
    }
  }

  private static Map<Character, Integer> flower() {
    return key("kWwpv", "4c2c58 fcf4fc dcc4e4 c084d0 8c4ca4");
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    int[] sky = ramp("150c20 1c112b 241736 2e1e44");
    double[][] noise = Materials.noise(random, PW, PH, 34, 20);
    for (int y = 0; y < PH; y++) {
      for (int x = 0; x < PW; x++) {
        double value = noise[y][x] * 3.4 - .2 + (Scenery.threshold(x, y) - .5) * .9;
        c.px(PX + x, PY + y, Scenery.tone(sky, value));
      }
    }
    int[] stars = ramp("6c5488 a88cc4 e8d4f8");
    for (int i = 0; i < 90; i++) {
      c.px(PX + random.between(9, PW - 9), PY + random.between(9, PH - 9), stars[random.below(3)]);
    }
    border(c, random, PURPUR);
    innerShadow(c, "0e0814");
    for (int x : new int[] {PX - 4, R - 14}) {
      for (int y : new int[] {PY - 4, B - 14}) {
        FrameParts.block(c, x, y, 18, 18, OBSIDIAN);
        c.stamp(CRYSTAL, crystal(), x + 3, y + 3);
      }
    }
  }

  private static Map<Character, Integer> crystal() {
    return key("kPWpv", "2c0c3c f08cf4 ffffff b850d8 7c2ca4");
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    for (int[] vine : new int[][] {{70, 12}, {92, 18}, {118, 10}, {146, 14}, {292, 14}, {318, 10}, {346, 18}, {368, 12}}) {
      Plants.vine(c, random, vine[0], PY + 4, vine[1], BLOOM[1], BLOOM, 2);
    }
    Plants.foliage(c, random, BLOOM, blob(70, 17, 17, 6), blob(98, 17, 14, 5), blob(130, 17, 16, 5));
    Plants.foliage(c, random, BLOOM, blob(368, 17, 17, 6), blob(340, 17, 14, 5), blob(308, 17, 16, 5));
    Plants.foliage(c, random, BLOOM, .9, blob(PX - 1, 76, 5, 13), blob(PX - 1, 100, 5, 12), blob(R, 76, 5, 13), blob(R, 100, 5, 12));
    Plants.foliage(c, random, BLOOM, .9, blob(84, B, 20, 5), blob(118, B + 1, 15, 4), blob(354, B, 20, 5), blob(320, B + 1, 15, 4), blob(219, B, 20, 4));
    for (int[] at : new int[][] {{64, 8}, {92, 11}, {126, 9}, {366, 8}, {338, 11}, {304, 9}, {30, 70}, {31, 96}, {398, 72}, {399, 98}, {78, 257}, {112, 260}, {350, 257}, {316, 260}, {215, 259}}) {
      c.stamp(FLOWER, flower(), at[0], at[1]);
    }
    // A big crystal on a pedestal in the middle of the upper beam.
    Plants.foliage(c, random, BLOOM, blob(202, 17, 13, 5), blob(236, 17, 13, 5));
    FrameParts.block(c, 210, 12, 18, 9, OBSIDIAN);
    c.stamp(CRYSTAL, crystal(), 213, 1);
    Map<Character, Integer> white = key("mMW", "c0a0d8 fff4ff ffffff");
    for (int[] at : new int[][] {{10, 24}, {24, 52}, {6, 96}, {426, 20}, {410, 50}, {430, 82}, {168, 6}, {262, 7}, {150, 274}, {268, 274}}) {
      c.stamp(at[0] % 4 == 0 ? Sprites.STAR_MID : Sprites.STAR_BIG, white, at[0], at[1]);
    }
    Plants.scatter(c, random, 16, 2, 20, 30, 120, Sprites.PETALS, SPARK);
    Plants.scatter(c, random, 16, 406, 20, 28, 110, Sprites.PETALS, SPARK);
    Plants.scatter(c, random, 12, 140, 268, 160, 12, Sprites.PETALS, SPARK);
    int x = NOOK.x();
    int floor = NOOK.y() + NOOK.h();
    FrameParts.block(c, x + 19, floor - 5, 26, 5, OBSIDIAN);
    c.stamp(EGG, key("kvVpP", "08040c 1c1026 3c2454 6c3c94 a864d8"), x + 26, floor - 16);
    c.stamp(CRYSTAL, crystal(), x + 4, floor - 14);
    c.stamp(CRYSTAL, crystal(), x + 48, floor - 14);
  }
}
