package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;

import java.util.List;
import java.util.Map;

/** Fallen leaves in the colors of autumn, one by one or as a deep pile. */
final class Foliage {

  // Tones: shadow, dark, base, light, vein.
  static final int[] RED = ramp("4c0c0c 8c1c14 cc3420 f05c30 ffa060");
  static final int[] ORANGE = ramp("5c1c08 a8400c e4701c ff9c34 ffd07c");
  static final int[] GOLD = ramp("6c3408 b8680c ec9c1c ffc844 fff0a0");
  static final int[] RUST = ramp("34100a 642410 98401a c4602c f09858");
  static final List<int[]> MIXED = List.of(ORANGE, RED, ORANGE, GOLD, RUST, ORANGE);

  /** Leaves of maple, oak, beech, and some that only show their side. Every one lies in four directions. */
  private static final List<String> LEAVES = List.of("""
      ....l....
      .l.lvl.l.
      .llbvbll.
      ..lbvbb..
      lbbvvvbbd
      .lbbvbbd.
      ..bdvdd..
      .b..v..d.
      ....v....
      """, """
      ......ll.
      ...llbbv.
      .l.lbbvl.
      llbbbvbb.
      .bbbvbbd.
      lbbvbbd..
      bbvbbdd..
      .vbdd....
      v........
      """, """
      ....llll
      ..llbbvb
      .lbbbvbb
      lbbbvbbd
      lbbvbbd.
      bbvbbd..
      bvbdd...
      v.......
      """, """
      ..l..l...
      .lbllbl..
      lbbvbbvll
      vvvvvvvvb
      dbbvbbvbd
      .dbddbd..
      ..d..d...
      """, """
      ...ll
      .llvb
      lbvbd
      bvbd.
      v....
      """);
  private static final List<String> SMALL = List.of(".l.\nlvb\n.vd", "ll.\nbvb\n.dd", "..l\nlvb\nbd.");

  private Foliage() {
  }

  /** One leaf with its middle at this place. */
  static void leaf(Canvas c, ArtRandom random, int x, int y, int[] tones, int shade) {
    String art = LEAVES.get(random.below(LEAVES.size()));
    stamp(c, random, art, x, y, tones, shade);
  }

  private static void stamp(Canvas c, ArtRandom random, String art, int x, int y, int[] tones, int shade) {
    boolean flip = random.chance(.5);
    boolean turn = random.chance(.35);
    String[] rows = art.strip().lines().map(String::strip).toArray(String[]::new);
    int width = rows[0].length();
    for (int row = 0; row < rows.length; row++) {
      for (int column = 0; column < width; column++) {
        char letter = rows[turn ? rows.length - 1 - row : row].charAt(flip ? width - 1 - column : column);
        int tone = "dblv".indexOf(letter);
        if (tone >= 0) {
          c.px(x - width / 2 + column, y - rows.length / 2 + row, tones[Math.max(0, tone + 1 - shade)]);
        }
      }
    }
  }

  /**
   * Deep pile of leaves: the ones at the bottom lie in the shadow, and the ones on top catch the light. Every leaf has a dark edge of its
   * own, so the pile does not become one mass.
   */
  static void pile(Canvas c, ArtRandom random, double density, List<int[]> colors, Plants.Blob... blobs) {
    for (int layer = 0; layer < 4; layer++) {
      double shrink = 1.02 - layer * .07;
      for (Plants.Blob blob : blobs) {
        int count = (int) Math.ceil(blob.rx() * blob.ry() * density * (layer == 0 ? .11 : .075));
        for (int i = 0; i < count; i++) {
          double angle = random.next() * Math.TAU;
          double far = Math.sqrt(random.next()) * shrink;
          int x = blob.x() + (int) Math.rint(Math.cos(angle) * far * blob.rx());
          int y = blob.y() + (int) Math.rint(Math.sin(angle) * far * blob.ry());
          int[] tones = colors.get(random.below(colors.size()));
          int shade = layer == 0 ? 3 : layer == 1 ? 2 : layer == 2 ? 1 : 0;
          Canvas one = c.blank();
          leaf(one, random, x, y, tones, shade);
          if (layer > 0) {
            one.outline(tones[0]);
          }
          c.over(one);
        }
      }
    }
  }

  /** Single leaves that lie around or fly through the air. */
  static void scatter(Canvas c, ArtRandom random, int count, int x, int y, int w, int h) {
    for (int i = 0; i < count; i++) {
      int[] tones = MIXED.get(random.below(MIXED.size()));
      stamp(c, random, SMALL.get(random.below(SMALL.size())), x + random.below(Math.max(1, w)), y + random.below(Math.max(1, h)), tones, 0);
    }
  }

  /** Big maple leaf that lies on top of everything. */
  static void maple(Canvas c, int x, int y, double angle, int size, int[] tones) {
    Canvas one = c.blank();
    AutumnDecoration.maple(one, x, y, angle, size, new int[] {tones[1], tones[2], tones[3], tones[4]});
    one.outline(tones[0]);
    c.over(one);
  }

  // --- the black cat ---

  private static final Map<Character, Integer> FUR = Palette.key("kfhHeEyYoOpwn", "0c0608 1e1214 382426 5c3c38 5c2c30 8c4c4c c87410 ffb41c ffe05c fff4b0 08060a ffffff a85058");

  /** Looks out of the leaves. */
  static final String HEAD = """
      ..kk....................kk..
      ..khk..................khk..
      .khhhk................khhhk.
      .kheehk..............kheehk.
      .khEeehk............kheeEhk.
      .kheEeehkkkkkkkkkkkkheeEehk.
      .kheeefhhhHHHHHHHHhhhfeeehk.
      .khefffhhfhHHHHHHhfhhfffehk.
      .khffffffffhHHHHhffffffffhk.
      khffffkkkkffffffffkkkkffffhk
      khfffkyyyykffffffkyyyykfffhk
      khffkyYYYYykffffkyYYYYykffhk
      kfffkyYppOYykffkyYOppYykfffk
      kfffkyYpppwYkffkYwpppYykfffk
      kfffkyYppppYkffkYppppYykfffk
      kfffkyYYppYykffkyYppYYykfffk
      .kfffkyYYYykffffkyYYYykfffk.
      .khfffkkkkkfnnnnfkkkkkfffhk.
      ..khffffffffknnkffffffffhk..
      ..HHkfffffffkkkkfffffffkHH..
      HH..kkffffffffffffffffkk..HH
      ......kkkkffffffffkkkk......
      ..........kkkkkkkk..........
      """;

  /** Stands up out of the leaves behind the cat. */
  static final String TAIL = """
      ......kkkkk...
      ....kkhHHhhk..
      ...khHHhffffk.
      ..khHhffffffk.
      ..khhffffffffk
      .khhfffffffffk
      .khffffffffffk
      .khfffffffffk.
      khhfffffffffk.
      khffffffffkk..
      khfffffffk....
      khffffffk.....
      khffffffk.....
      .khfffffk.....
      .khffffffk....
      """;

  static void stamp(Canvas c, String art, int x, int y) {
    c.stamp(art, FUR, x, y);
  }

  static Map<Character, Integer> fur() {
    return FUR;
  }
}
