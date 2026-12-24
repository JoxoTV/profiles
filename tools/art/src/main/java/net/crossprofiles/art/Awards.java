package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small badges in the box below the player head. The letters of OG are as big as the pixels of the frame. The other
 * badges have twelve pixels on eight, so they show more details. BadgeCatalog.java in the addon lists the same ids.
 */
final class Awards {

  // Letters with two pixel wide strokes.
  private static final String[] O = {".###.", "##.##", "##.##", "##.##", ".###."};
  private static final String[] G = {".####", "##...", "##.##", "##.##", ".####"};

  /** Beetle from above, with eyes, a shining shell, and spots. The shell has stripes, so the highest level is a rainbow. */
  private static final String BEETLE = """
      ..l......l..
      ...l.oo.l...
      ....ohho....
      l..oehheo..l
      .lohhhhhhol.
      ..o1wmn45o..
      l.o1wmn45o.l
      .lo12mn3sol.
      ..os2mn45o..
      .lo12mns5ol.
      l..o2mn4o..l
      ....oooo....
      """;

  private Awards() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    all.put("og", og());
    all.put("staff", tools());
    all.put("bughunter1", beetle("878d97 1c1f24 5a606a", "ffffff c8cdd5 aab0ba 9096a0 7e848e 6a707a"));
    all.put("bughunter2", beetle("4cae52 0c2412 247434", "f4ffd8 9cf07c 6cdc5c 48c04c 36a442 288838"));
    all.put("bughunter3", beetle("d8982c 2e1804 a06414", "fffff0 ffe878 ffd044 fcb82c e89c20 c47c14"));
    all.put("bughunter4", beetle("e4e0f8 1a1430 7c70b0", "ffffff ff5454 ff9c30 f8e040 48c8ff b468ff"));
    return all;
  }

  /**
   * @param body legs, outline, and head
   * @param shell shine and the stripes from left to right
   */
  private static Canvas beetle(String body, String shell) {
    int[] parts = ramp(body);
    Map<Character, Integer> key = key("w12345", shell);
    key.put('3', key.get('4'));
    key.put('l', parts[0]);
    key.put('o', parts[1]);
    key.put('m', parts[1]);
    key.put('s', parts[1]);
    key.put('h', parts[2]);
    key.put('n', ramp(shell)[3]);
    key.put('e', rgb("ffffff"));
    return Canvas.of(BEETLE, key);
  }

  /** Crossed wrench and hammer. */
  private static Canvas tools() {
    int outline = rgb("14163c");
    int[] steel = ramp("8c96d8 c4ccff f4f6ff");
    int[] head = ramp("3c48c8 5c6cf8 98a6ff");
    int[] handle = ramp("7c4a24 b87838 e8ac60");
    Canvas c = new Canvas(12, 12);
    Decoration.outlined(c, outline, layer -> {
      for (int y = 1; y < 11; y++) {
        for (int x = 1; x < 11; x++) {
          double along = (x + y) / 2.0;
          double across = x - y;
          boolean jaw = Math.hypot(x - 2.6, y - 2.6) < 2.3 && !(along < 2.6 && Math.abs(across) < 1);
          boolean shaft = along >= 3 && along <= 9.6 && Math.abs(across) < 1.5;
          boolean end = Math.hypot(x - 9.2, y - 9.2) < 1.5;
          if (jaw || shaft || end) {
            layer.px(x, y, steel[across > 0 ? 2 : across < 0 ? 0 : 1]);
          }
        }
      }
    });
    Decoration.outlined(c, outline, layer -> {
      for (int y = 1; y < 11; y++) {
        for (int x = 1; x < 11; x++) {
          // Direction of the handle from the lower left to the upper right, and across it.
          double along = (x - y) / 2.0;
          double across = x + y - 11;
          if (along >= -4.5 && along < 2 && Math.abs(across) < 1.5) {
            layer.px(x, y, handle[across < 0 ? 2 : across > 0 ? 0 : 1]);
          }
          if (along >= 2 && along <= 4 && across >= -4 && across <= 5) {
            layer.px(x, y, head[along >= 3.5 ? 2 : along >= 2.5 ? 1 : 0]);
          }
        }
      }
    });
    return c;
  }

  /** Polished gold letters: bright on top and warm below. */
  private static Canvas og() {
    Canvas c = new Canvas(13, 7);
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
