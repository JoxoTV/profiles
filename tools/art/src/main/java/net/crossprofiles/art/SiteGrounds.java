package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/** The ground at the lower end of the website, one for every frame. All of them repeat without a visible edge. */
final class SiteGrounds {

  private static final int WIDTH = 240;
  private static final int HEIGHT = 30;
  /** From here on, the soil fills everything. */
  private static final int SOIL = 22;

  private static final String SNOWMAN = """
      ....kkkkkk....
      ....kKKKKk....
      ....krrrrk....
      ..kkkkkkkkkk..
      ....wWWWWs....
      ...wWkWWkWs...
      ...wWWooooo...
      ....wWWWWs....
      b..rrrrrrrr..b
      .b.wWWWrRWs.b.
      ..bWWWkWrRsb..
      ..wWWWWWWWWs..
      ..wWWWkWWWWs..
      ..wWWWWWWWss..
      ...swwwwsss...
      """;

  private static final String TORCH = """
      ..y..
      .yYy.
      .oYo.
      .oyo.
      ..b..
      ..bB.
      ..bB.
      ..bB.
      ..bB.
      """;

  private static final String STONE_LANTERN = """
      .....kk.....
      ..kkkggkkk..
      kkgGGGGGGgkk
      ...kkkkkk...
      ...kyYYyk...
      ...kyYYyk...
      ...kyyyyk...
      ..kgGGGGgk..
      ....kgGk....
      ....kgGk....
      ....kgGk....
      ..kkgGGgkk..
      .kgGGGGGGgk.
      """;

  private static final String ROCKET = """
      ....rr....
      ...rRRr...
      ..rRRRrr..
      ..wWWWws..
      ..wkkkws..
      ..wkCkws..
      ..wkkkws..
      ..wWWWws..
      ..wWWWws..
      .rwWWWwsr.
      rRwWWWwsrr
      rRwWWwwsrr
      r..kkkk..r
      ...oyyo...
      """;

  private SiteGrounds() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    all.put("default-gray", snow());
    all.put("stone", cave());
    all.put("honey-oak", honey());
    all.put("cherry-blossom", blossom());
    all.put("starry-sky", moon());
    all.put("mossy-forest", meadow());
    return all;
  }

  private static ArtRandom random(String name) {
    return new ArtRandom(ArtRandom.seed("ground " + name));
  }

  /** Height of a soft line that starts and ends at the same place. */
  private static int soft(int x, int top, int high) {
    return top + (int) Math.round((Math.sin((double) x / WIDTH * Math.TAU * 3) + Math.sin((double) x / WIDTH * Math.TAU * 7 + 1)) * high / 2);
  }

  private static Canvas soil(String color) {
    Canvas c = new Canvas(WIDTH, HEIGHT);
    c.rect(0, SOIL, WIDTH, HEIGHT - SOIL, rgb(color));
    return c;
  }

  /** Small stones in the soil. */
  private static void stones(Canvas c, ArtRandom random, int count, int[] tones) {
    for (int i = 0; i < count; i++) {
      int x = random.below(WIDTH - 5);
      int y = SOIL + 3 + random.below(4);
      c.rect(x, y, random.between(2, 5), 1, tones[1]);
      c.rect(x, y + 1, random.between(1, 4), 1, tones[0]);
    }
  }

  private static Canvas snow() {
    ArtRandom random = random("snow");
    Canvas c = soil("56617a");
    stones(c, random, 26, ramp("49536a 6c7892"));
    Map<Character, Integer> fir = key("dgGwWb", "26483c 36685a 4c8872 dce8f8 ffffff 5a3c28");
    for (int[] at : new int[][] {{18, 5}, {33, 3}, {142, 4}, {204, 5}, {219, 4}}) {
      fir(c, at[0], 23, at[1], fir);
    }
    c.stamp(SNOWMAN, key("kKrRwWsob", "22202c 3c3a4c b8303a e05058 e4eefc ffffff b8c8e4 f08a28 6a4a30"), 86, 6);
    for (int x = 0; x < WIDTH; x++) {
      int top = soft(x, 20, 1);
      c.rect(x, top, 1, 1, rgb("ffffff"));
      c.rect(x, top + 1, 1, 3, rgb("f2f7ff"));
      c.rect(x, top + 4, 1, 1 + (x * 7 % 5 == 0 ? 1 : 0), rgb("c4d2ea"));
    }
    return c;
  }

  private static void fir(Canvas c, int x, int ground, int floors, Map<Character, Integer> key) {
    c.rect(x, ground - 3, 2, 3, key.get('b'));
    int y = ground - 3;
    for (int floor = 0; floor < floors; floor++) {
      int half = floors + 1 - floor;
      for (int row = 0; row < 3; row++) {
        int width = Math.max(0, half - row);
        c.rect(x - width, y - row, 2 + width * 2, 1, key.get(row == 0 ? 'd' : 'g'));
        c.rect(x - width, y - row, 1 + width, 1, key.get(row == 2 ? 'W' : row == 1 ? 'G' : 'd'));
      }
      c.px(x - half, y, key.get('w'));
      y -= 3;
    }
    c.rect(x, y - 1, 2, 2, key.get('W'));
  }

  private static Canvas cave() {
    ArtRandom random = random("cave");
    int[] rock = ramp("3a3d44 4d5157 666b73 858b93 a9aeb4");
    Canvas c = soil("4d5157");
    for (int[] at : new int[][] {{12, 13}, {20, 8}, {66, 10}, {73, 6}, {128, 15}, {137, 9}, {186, 8}, {194, 13}, {228, 7}}) {
      spike(c, at[0], at[1], rock);
    }
    // Two rows of blocks, and some of them have ores.
    int[] ores = {rgb("4fe0dc"), rgb("f4c84a"), rgb("e0a888"), rgb("3ccf6a"), rgb("22242a")};
    for (int row = 0; row < 2; row++) {
      int width = 12;
      for (int i = 0; i <= WIDTH / width; i++) {
        int x = i * width - row * 6;
        int y = 19 + row * 6;
        c.rect(x, y, width - 1, 5, rock[1 + (i * 5 + row * 3) % 2]);
        c.rect(x, y, width - 1, 1, rock[row == 0 ? 4 : 3]);
        c.rect(x, y + 5, width, 1, rock[0]);
        c.rect(x + width - 1, y, 1, 6, rock[0]);
        if ((i % (WIDTH / width) * 7 + row * 4) % 9 < 2) {
          int ore = ores[(i % (WIDTH / width) + row * 2) % ores.length];
          c.rect(x + 3, y + 2, 2, 1, ore);
          c.rect(x + 7, y + 3, 2, 1, ore);
          c.px(x + 6, y + 1, ore);
        }
      }
    }
    int[] moss = ramp("38562c 4f7a3a 74a050 9cc470");
    for (int i = 0; i < 14; i++) {
      int x = i * 17 + random.below(6);
      c.rect(x, 18, random.between(4, 9), 1, moss[2]);
      c.rect(x + 1, 19, random.between(2, 6), 1, moss[1]);
      c.px(x + 2, 20, moss[1]);
    }
    Map<Character, Integer> torch = key("yYobB", "ffd85c fff6c0 f08a28 8a5c34 5c3a1e");
    c.stamp(TORCH, torch, 44, 10);
    c.stamp(TORCH, torch, 164, 10);
    for (int x : new int[] {52, 100, 212}) {
      c.stamp(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c"), x, 13);
    }
    return c;
  }

  private static void spike(Canvas c, int x, int height, int[] rock) {
    for (int row = 0; row < height; row++) {
      int half = row * 4 / height;
      c.rect(x - half, 19 - height + row, 1 + half * 2, 1, rock[2]);
      c.rect(x - half, 19 - height + row, Math.max(1, half), 1, rock[3]);
      c.px(x + half, 19 - height + row, rock[1]);
    }
  }

  private static Canvas honey() {
    ArtRandom random = random("honey");
    int[] straw = ramp("8a5a14 c08420 e4ac34 f8d060 fff0a0");
    Canvas c = soil("7a4a1c");
    stones(c, random, 24, ramp("64390f 94602c"));
    Map<Character, Integer> hive = key("kbBdyYa", "3c2008 8a5a20 c08838 5c3810 e09a1c ffc840 b87414");
    c.stamp(Sprites.HIVE, hive, 26, 4);
    Map<Character, Integer> jar = key("kRwGHLdhcay", "3c2008 d04848 fff4e0 ffd860 f0a020 fff0a0 b86c10 d88818 fff4d0 e0901c ffd040");
    c.stamp(Sprites.HONEY_JAR_SMALL, jar, 130, 7);
    c.stamp(Sprites.HONEY_JAR_SMALL, jar, 146, 8);
    c.rect(0, 21, WIDTH, 3, straw[1]);
    Plants.grass(c, random, 0, WIDTH - 2, 24, 4, 9, straw);
    for (int[] at : new int[][] {{66, 14}, {84, 8}, {106, 13}, {176, 9}, {194, 14}, {218, 10}}) {
      sunflower(c, at[0], at[1]);
    }
    return c;
  }

  private static void sunflower(Canvas c, int x, int height) {
    c.rect(x, 24 - height, 1, height, rgb("5c8a28"));
    c.rect(x + 1, 20, 2, 1, rgb("7cb038"));
    c.rect(x - 2, 18, 2, 1, rgb("7cb038"));
    c.notched(x - 3, 21 - height, 7, 7, 2, rgb("ffc828"));
    c.rect(x - 2, 21 - height, 3, 1, rgb("ffe878"));
    c.notched(x - 1, 23 - height, 3, 3, 0, rgb("6a3c10"));
    c.px(x - 1, 23 - height, rgb("94602c"));
  }

  private static Canvas blossom() {
    ArtRandom random = random("blossom");
    Canvas c = soil("8a3f5c");
    stones(c, random, 24, ramp("74304a a45674"));
    int[] trunk = ramp("4a2430 74404a 9c6460");
    int[] pink = ramp("c8587e e88aa8 f8b0c6 ffd4e0 fff0f4");
    for (int[] at : new int[][] {{34, 1}, {150, -1}}) {
      Plants.branch(c, at[0], 23, at[0] + at[1] * 2, 14, at[0] + at[1] * 4, 9, 4, 2, trunk);
      Plants.foliage(c, random, pink, Plants.blob(at[0] - 5, 9, 9, 5), Plants.blob(at[0] + 8, 8, 9, 5), Plants.blob(at[0] + 1, 6, 9, 5));
    }
    Map<Character, Integer> lantern = key("kgGyY", "4a3a48 8c8498 bcb4c4 ffb84a ffe8a0");
    c.stamp(STONE_LANTERN, lantern, 88, 9);
    c.stamp(STONE_LANTERN, lantern, 206, 9);
    c.rect(0, 21, WIDTH, 3, pink[0]);
    Plants.grass(c, random, 0, WIDTH - 2, 24, 3, 6, ramp("a8446a d06c92 ec94b0 fab8cc ffdce6"));
    Map<Character, Integer> bloom = key("pPwy", "f08cac fcb8cc fff4f8 ffc850");
    for (int i = 0; i < 9; i++) {
      c.stamp(i % 2 == 0 ? Sprites.SAKURA : Sprites.SAKURA_SMALL, bloom, 6 + i * 26 + i * 5 % 9, 16 + i % 2 * 2);
    }
    return c;
  }

  private static Canvas moon() {
    ArtRandom random = random("moon");
    int[] rock = ramp("232860 2f3570 454e98 6a76c4 98a6e8");
    Canvas c = soil("2f3570");
    stones(c, random, 24, ramp("232860 454e98"));
    for (int x = 0; x < WIDTH; x++) {
      int top = soft(x, 20, 1);
      c.rect(x, top, 1, 1, rock[4]);
      c.rect(x, top + 1, 1, 2, rock[3]);
      c.rect(x, top + 3, 1, 1 + (x * 5 % 4 == 0 ? 1 : 0), rock[2]);
    }
    for (int x : new int[] {28, 110, 170, 222}) {
      c.rect(x + 1, soft(x + 5, 20, 1), 10, 1, rock[1]);
      c.rect(x, soft(x + 5, 20, 1) + 1, 12, 2, rock[2]);
      c.rect(x + 2, soft(x + 5, 20, 1) + 3, 8, 1, rock[4]);
    }
    int[] ice = ramp("2c7ca8 4cc0e0 a4f0ff");
    int[] violet = ramp("6a3cb4 a470ec dcc0ff");
    for (int[] at : new int[][] {{8, 13, 0}, {15, 8, 1}, {62, 9, 1}, {69, 15, 1}, {76, 7, 0}, {142, 12, 0}, {150, 8, 0}, {200, 14, 1}, {207, 9, 0}}) {
      crystal(c, at[0], at[1], at[2] == 0 ? ice : violet);
    }
    c.stamp(ROCKET, key("rRwWskCoy", "a82c3c e8505c dce4f8 ffffff a8b4d8 2c3058 7ce4f8 f08a28 ffe070"), 92, 6);
    c.stamp(Sprites.STAR_MID, starKey(), 48, 4);
    c.stamp(Sprites.STAR_MID, starKey(), 184, 7);
    return c;
  }

  private static Map<Character, Integer> starKey() {
    int gold = rgb("f8c838");
    return Sprites.STAR_MID.chars().filter(pixel -> pixel != '.' && pixel != '\n').distinct().boxed()
        .collect(java.util.stream.Collectors.toMap(pixel -> (char) (int) pixel, pixel -> gold));
  }

  private static void crystal(Canvas c, int x, int height, int[] tones) {
    for (int row = 0; row < height; row++) {
      int width = Math.min(5, 1 + row * 2 / 2);
      int left = x + (5 - width) / 2;
      int y = 22 - height + row;
      c.rect(left, y, width, 1, tones[1]);
      c.rect(left, y, Math.max(1, width / 3), 1, tones[2]);
      c.px(left + width - 1, y, tones[0]);
    }
  }

  private static Canvas meadow() {
    ArtRandom random = new ArtRandom(ArtRandom.seed("website"));
    int[] leaves = ramp("2f5a1f 4a7f28 6c9f34 94c448 bcdf70");
    Canvas c = soil("4a7f28");
    Plants.grass(c, random, 0, WIDTH - 2, 26, 4, 9, leaves);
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
}
