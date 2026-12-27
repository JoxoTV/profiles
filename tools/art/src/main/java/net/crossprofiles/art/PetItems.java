package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Things that the animals wear. They are set pixel by pixel in two sizes, one for young animals and small heads, and one for all others. */
final class PetItems {

  static final int COUNT = 7;

  private static final Map<Character, Integer> SATIN = key("kdrRW", "5c0c2c b01c50 e83c74 ff7ca4 ffd4e4");
  private static final String[] BOW = {"""
      .kkk.........kkk.
      kRRrkk.....kkrRRk
      kRWRrrkkkkkrrRWRk
      kRRRrddRWRddrRRRk
      krRrrdkrRrkdrrRrk
      krrrddkdrdkddrrrk
      .krrkkrkkkrkkrrk.
      ..kk.kRrkrRk.kk..
      ....kRrk.krRk....
      ....krk...krk....
      .....k.....k.....
      """, """
      .kk.....kk.
      kRRkkkkkRRk
      kRWrdRdrWRk
      krrddrddrrk
      .kkkrkrkkk.
      ...kRkRk...
      ....k.k....
      """};

  private static final Map<Character, Integer> SHADES = key("kvpoyw", "14101e 34185c 9038a8 ff7c54 ffd078 ffffff");
  private static final String[] LENS = {"""
      kkkkkkkkk
      kvwwvvvvk
      kvwvvvvpk
      kppppppok
      kpppooook
      .koooyyk.
      ..kkkkk..
      """, """
      kkkkkk
      kvwvvk
      kpwppk
      kpoook
      .kkkk.
      """};

  private static final Map<Character, Integer> FELT = key("kabcCwdrRWgGY", "14101e 2a2244 3c3260 56488a 8070bc c4b4f4 6c1024 b01c38 e8405c ff9cac b87818 f0b838 ffe898");
  private static final String[] HAT = {"""
      ....kkkkkkkkkkk....
      ...kcCCccccccbbk...
      ...kcCwccccbbbak...
      ...kbCwccccbbbak...
      ....kCwcccbbbak....
      ....kbCccccbbak....
      ....krRWGYGrrdk....
      ....kRWRGkGrrdk....
      ....krRRGYGrddk....
      .kkkkaaaaaaaaakkkk.
      kCCCcccccccbbbbbaak
      .kkaabbbbbbbbaaakk.
      ...kkkkkkkkkkkkk...
      """, """
      ...kkkkkkk...
      ..kcCcccbak..
      ..kcwcccbak..
      ...kCccbak...
      ...kRYGrrk...
      ...krGgrdk...
      .kkkaaaaakkk.
      kCCcccbbbbaak
      .kkkkkkkkkkk.
      """};

  private static final Map<Character, Integer> WOOL = key("krRLgfF", "4c0810 a01828 e03c48 ff8488 7484ac ccd8f0 ffffff");
  private static final String[] SANTA = {"""
      .......kkkkkkk........
      .....kkLLRRRRRkk......
      ....kLLLRRRRRRRRkk....
      ...kLLRRRRRRRRRRRRk...
      ...kLRRRRRRkkrRRRRRk..
      ..kLLRRRRRRRkkrRRRRk..
      ..kLRRRRRRRRrkkrRRRk..
      .kLLRRRRRRRRrrk.krRRk.
      .kLRRRRRRRRRrrk.ggggg.
      .kLRRRRRRRRRrrkgFFFFfg
      .ggggggggggggggFFFFFfg
      gFFFFFFfFFFFFffgFFFffg
      gFFfFFFFFFfFFFfgfffffg
      gfFFFFfFFFFFfffg.gggg.
      .gggggggggggggg.......
      """, """
      ....kkkkk.....
      ..kkLLRRRkk...
      .kLLRRRRRRRk..
      .kLRRRkkrRRRk.
      kLRRRRRrkkrRk.
      kLRRRRRrrkggg.
      ggggggggggFFfg
      gFFFfFFFfgFFfg
      gfFFFFfFfg.gg.
      .gggggggg.....
      """};

  private static final Map<Character, Integer> JEWELS = key("kdgGWRrBbNn", "5c3408 b87010 f0b030 ffe078 ffffff ff6c88 c01c44 7cb8ff 2c68d8 6cf0a0 1c9c5c");
  private static final String[] CROWN = {"""
      ........k........
      .kk....kWk....kk.
      kWWk...kGk...kWWk
      .kGk..kGGgk..kGk.
      .kGgk.kGggk.kGgk.
      .kGggkGGggdkGggk.
      .kGggGGgggggggddk
      .kGgRrgGbBggNngdk
      .kGgrrggbbggnngdk
      .kggggggggggggddk
      .kGWGGGGGGGGGGggk
      .kddddddddddddddk
      ..kkkkkkkkkkkkkk.
      """, """
      .k...k...k.
      kWk.kWk.kWk
      kGkkGgkkGgk
      kGggGggggdk
      kGRrgBbgNdk
      kggggggggdk
      kGWGGGGGggk
      .kkkkkkkkk.
      """};

  /** Small blossoms for a wreath: petal, shaded petal, and the heart. */
  private static final String[] BLOSSOM = {"""
      .PWP.
      WPyPP
      PyYyP
      PPyPD
      .DDP.
      """, """
      .WP.
      WYyP
      PyYD
      .PD.
      """};
  private static final String[] PETALS = {"ff94bc d84888 ffd8e8 f8b028 fff0a0", "f4f4ff b0b8dc ffffff f0a020 ffe060", "8c9cff 4c54cc d0d8ff ffd040 fff4b0", "ffd048 dc8c10 fff0a8 a85414 dc8c3c"};

  private PetItems() {
  }

  /** @param rig the animal while it stands still. It knows where its head and its neck are */
  static Canvas draw(int item, String kind, PetRig rig) {
    Canvas c = new Canvas(PetRig.SIZE, PetRig.SIZE);
    int[] at = rig.places();
    double s = rig.scale;
    double head = width(kind) * s * rig.head();
    // Small heads get the small version.
    int size = head > 8.2 ? 0 : 1;
    boolean frog = kind.equals("frog");
    boolean snail = kind.equals("snail");
    double middle = at[0];
    double top = at[1];
    double looks = top + eyes(kind) * s * rig.head();
    double apart = 5.2 * s * rig.head();
    if (frog || snail) {
      // Their eyes stand above the head, so everything rests on them.
      double left = rig.x(frog ? -7 * rig.head() : -17.4);
      double right = rig.x(frog ? 7 * rig.head() : -9);
      double height = frog ? 23.4 + (rig.head() - 1) * 5 : 25.5 + (rig.head() - 1) * 3;
      middle = (left + right) / 2;
      apart = (right - left) / 2;
      looks = rig.y(height);
      top = rig.y(height + (frog ? 4.9 * rig.head() : 2.7));
    } else if (kind.equals("ghost")) {
      // It nearly fills its picture, so hats sit deeper on it.
      top += 5.4 * s;
    } else if (kind.equals("turtle")) {
      apart = 3 * s * rig.head();
      middle -= 1;
    }
    int x = (int) Math.round(middle + (snail ? .4 : 0));
    int y = (int) Math.round(top) - (frog ? 2 : snail ? 1 : 0);
    switch (item) {
      case 0 -> {
        if (snail) {
          put(c, BOW[1], SATIN, at[2], at[3] + 5);
        } else {
          put(c, BOW[size], SATIN, x, frog ? y + 5 : at[1] + (size == 0 ? 6 : 4));
        }
      }
      case 1 -> scarf(c, at[2] + (snail ? 1 : 0), snail ? at[3] + 1 : at[3], neck(kind) * s + 1, s);
      case 2 -> wreath(c, x, snail ? at[1] - 2 : frog ? y + 1 : at[1] + 1, snail ? head + 1 : head, size);
      case 3 -> glasses(c, middle, looks, apart, size);
      case 4 -> put(c, HAT[size], FELT, x, y + (frog || size == 1 ? 3 : 4));
      case 5 -> put(c, SANTA[size], WOOL, x + (size == 0 ? 3 : 2), y + (frog || size == 1 ? 3 : 5));
      default -> put(c, CROWN[size], JEWELS, x, y + (size == 0 ? 3 : 2));
    }
    return c;
  }

  /** @param middle where the middle of the picture stands, and {@code bottom} is its lower edge */
  private static void put(Canvas c, String art, Map<Character, Integer> key, int middle, int bottom) {
    Canvas picture = Canvas.of(art, key);
    c.over(picture, middle - picture.width / 2, Math.max(0, bottom - picture.height));
  }

  /** Half of the width of a head. */
  private static double width(String kind) {
    return switch (kind) {
      case "turtle" -> 7;
      case "snail" -> 5;
      case "bat" -> 9;
      default -> 11;
    };
  }

  private static double neck(String kind) {
    return switch (kind) {
      case "turtle" -> 4.6;
      case "snail" -> 5;
      case "octopus" -> 9.4;
      case "frog" -> 10.4;
      case "ghost" -> 12;
      default -> 7.4;
    };
  }

  /** How far the eyes are below the top of the head. */
  private static double eyes(String kind) {
    return switch (kind) {
      case "turtle" -> 5.4;
      case "octopus" -> 12.4;
      case "ghost" -> 11.4;
      case "fox" -> 7;
      default -> 8;
    };
  }

  /** Knitted scarf with stripes. Its end hangs down in front and has a fringe. */
  private static void scarf(Canvas c, double x, double y, double half, double s) {
    int[] red = ramp("8c1424 c42c3c ec5058 ff9490");
    int[] cream = ramp("b08c6c e4c8a0 fff0d4 ffffff");
    int edge = rgb("4c0810");
    int thick = s > .85 ? 5 : 4;
    int middle = (int) Math.round(x);
    int top = (int) Math.round(y) - thick / 2;
    int reach = (int) Math.round(half);
    int wide = s > .85 ? 5 : 4;
    int left = middle + Math.max(1, reach / 3);
    int length = (int) Math.round(9 * s);
    Decoration.outlined(c, edge, layer -> {
      for (int row = 0; row < length; row++) {
        for (int dx = 0; dx < wide; dx++) {
          int[] tones = (row + 1) % 4 < 2 ? red : cream;
          layer.px(left + dx + (row > length / 2 ? 1 : 0), top + thick + row - 1, tones[dx == 0 ? 3 : dx == wide - 1 ? 0 : 2 - (row % 2 == 0 ? 0 : 1)]);
        }
      }
      for (int dx = 0; dx < wide; dx += 2) {
        layer.px(left + dx + 1, top + thick + length - 1, cream[2]);
        layer.px(left + dx + 1, top + thick + length, cream[1]);
      }
    });
    Decoration.outlined(c, edge, layer -> {
      for (int dx = -reach; dx <= reach; dx++) {
        double side = (double) dx / reach;
        int sag = (int) Math.round((1 - side * side) * 1.8 * s);
        for (int row = 0; row < thick; row++) {
          boolean striped = Math.floorMod(dx + row / 2 + 60, 6) < 3;
          int light = row == 0 ? 3 : row >= thick - 1 ? 0 : Math.abs(side) > .8 ? 1 : 2 - (Math.floorMod(dx + row, 3) == 0 ? 1 : 0);
          layer.px(middle + dx, top + sag + row, (striped ? red : cream)[light]);
        }
      }
    });
    // The knot over the hanging end.
    Decoration.outlined(c, edge, layer -> {
      layer.rect(left, top + 1, wide, thick, red[1]);
      layer.rect(left, top + 1, wide - 1, 2, red[2]);
      layer.rect(left, top + 1, 2, 1, red[3]);
    });
  }

  /** Blossoms next to each other over the forehead, with leaves between them. */
  private static void wreath(Canvas c, double x, double y, double half, int size) {
    int count = size == 0 ? 5 : 3;
    int[] green = ramp("2c7834 54b04c 98e070");
    int wide = size == 0 ? 5 : 4;
    Decoration.outlined(c, rgb("143018"), layer -> {
      double reach = half * .9;
      for (int i = 0; i <= count; i++) {
        double at = (i - count / 2.0) / (count / 2.0);
        int lx = (int) Math.round(x + at * reach);
        int ly = (int) Math.round(y + at * at * half * .34 + (i % 2 == 0 ? -1 : 2));
        layer.rect(lx - 1, ly, 3, 2, green[1]);
        layer.px(lx, ly - 1, green[2]);
        layer.px(lx + 1, ly + 2, green[0]);
      }
      for (int i : size == 0 ? new int[] {0, 4, 1, 3, 2} : new int[] {0, 2, 1}) {
        double at = (i - (count - 1) / 2.0) / ((count - 1) / 2.0);
        int fx = (int) Math.round(x + at * reach * .84 - (wide - 1) / 2.0);
        int fy = (int) Math.round(y + at * at * half * .3 - (wide - 1) / 2.0);
        layer.over(Canvas.of(BLOSSOM[size], key("PDWyY", PETALS[i % PETALS.length])), fx, fy);
      }
    });
  }

  /** Sunglasses with a sunset in them. */
  private static void glasses(Canvas c, double x, double y, double apart, int size) {
    Canvas lens = Canvas.of(LENS[size], SHADES);
    int middle = (int) Math.round(x);
    int half = Math.max(lens.width / 2, (int) Math.round(apart));
    int top = (int) Math.round(y) - lens.height / 2;
    c.rect(middle - half - lens.width / 2 - 1, top + 1, half * 2 + lens.width + 2, size == 0 ? 2 : 1, rgb("14101e"));
    c.rect(middle - half - lens.width / 2 - 1, top + 1, half * 2 + lens.width + 2, 1, rgb("4c4468"));
    c.over(lens, middle - half - lens.width / 2, top);
    c.over(lens, middle + half - (lens.width - 1) / 2, top);
  }
}
