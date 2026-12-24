package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/**
 * Small awards in the box below the player head. Every award is 7 pixels tall, so it keeps some distance to
 * the edge of the box. BadgeCatalog.java in the addon lists the same ids and widths.
 */
final class Awards {

  private static final int HEIGHT = 7;

  // Letters with two pixel wide strokes.
  private static final String[] O = {".###.", "##.##", "##.##", "##.##", ".###."};
  private static final String[] G = {".####", "##...", "##.##", "##.##", ".####"};

  private Awards() {
  }

  static Map<String, Canvas> all() {
    return Map.of("og", og());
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
