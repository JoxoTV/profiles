package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small badges in the box below the player head. Every badge is 7 pixels tall, so it keeps some distance to
 * the edge of the box. BadgeCatalog.java in the addon lists the same ids and widths.
 */
final class Awards {

  private static final int HEIGHT = 7;

  // Letters with two pixel wide strokes.
  private static final String[] O = {".###.", "##.##", "##.##", "##.##", ".###."};
  private static final String[] G = {".####", "##...", "##.##", "##.##", ".####"};

  /** Crossed wrench and hammer. */
  private static final String TOOLS = """
      w.w..HH..
      www..HHH.
      .www.hHHH
      ...wwh.HH
      ...hww...
      ..h..www.
      .h....ww.
      """;

  /** Beetle from above. The body has five stripes, so the highest level can show a rainbow. */
  private static final String BEETLE = """
      ..k...k..
      ...hhh...
      k.12345.k
      .k12d45k.
      ..12d45..
      .k12d45k.
      k..2d4..k
      """;

  private Awards() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    all.put("og", og());
    all.put("staff", Canvas.of(TOOLS, key("wHh", "c2caff 5f6ffa 4450d0")));
    all.put("bughunter1", beetle("8a909a", "6c727c", "4a4f58", "e4e7ec c4c9d0 a8aeb8 a0a6b0 80868f"));
    all.put("bughunter2", beetle("3c9c48", "2c7c3a", "1c5228", "c0fc9c 84e868 58d058 4cc850 34a444"));
    all.put("bughunter3", beetle("c88420", "a86414", "7a4408", "fffac0 ffe464 ffcc38 fcbc2c e0941c"));
    all.put("bughunter4", beetle("d8d4ec", "ffffff", "3a3058", "ff5c5c ffb43c 6cf07c 48b8ff c470ff"));
    return all;
  }

  private static Canvas beetle(String legs, String head, String line, String body) {
    return Canvas.of(BEETLE, key("khd12345", legs + " " + head + " " + line + " " + body));
  }

  /** Polished gold letters: bright on top and warm below. */
  private static Canvas og() {
    Canvas c = new Canvas(13, HEIGHT);
    letter(c, O, 1);
    letter(c, G, 7);
    c.outline(rgb("4a2408"));
    return c;
  }

  private static void letter(Canvas c, String[] rows, int left) {
    int[] gold = ramp("fff0a0 ffdc58 ffc834 f0a420 c87818");
    for (int y = 0; y < rows.length; y++) {
      for (int x = 0; x < rows[y].length(); x++) {
        if (rows[y].charAt(x) == '#') {
          c.px(left + x, 1 + y, gold[y]);
        }
      }
    }
  }
}
