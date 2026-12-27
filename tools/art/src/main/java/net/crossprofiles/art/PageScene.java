package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;

import java.awt.image.BufferedImage;
import java.util.Map;

/**
 * Landscape behind a page of the addon. Its layers move a little with the mouse, so every one of them is wider and higher
 * than the page. The pictures are small, so nothing here repeats.
 */
abstract class PageScene extends Landscape {

  /** Size of a layer. The page shows {@link #REACH} pixels less on every side. */
  static final int WIDE = 366;
  static final int HIGH = 239;
  static final int REACH = 8;
  static final int REACH_Y = 4;
  /** The landscapes stand this far down on their canvas. */
  static final int DOWN = 60;

  PageScene(String page, Map<String, BufferedImage> all) {
    super(page, all);
  }

  /** Keeps the visible part of a canvas as a texture. */
  void layer(String name, Canvas c) {
    Canvas part = new Canvas(WIDE, HIGH);
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        if (c.filled(EDGE + x, DOWN + y)) {
          part.px(x, y, c.color(EDGE + x, DOWN + y));
        }
      }
    }
    this.all.put("page_" + this.frame + "_" + name, part.image());
  }

  /** Sky from the upper edge down to a line, in a pattern of pixels. */
  void heaven(Canvas c, int bottom, String text) {
    int[] colors = ramp(text);
    for (int y = 0; y < HIGH + 2; y++) {
      double place = Math.min(1, (double) y / bottom) * (colors.length - 1) * 4;
      int step = Math.min((colors.length - 1) * 4 - 1, (int) place);
      int upper = mix(colors[step / 4], colors[step / 4 + 1], step % 4 / 4.0);
      int lower = mix(colors[(step + 1) / 4], colors[Math.min(colors.length - 1, (step + 1) / 4 + 1)], (step + 1) % 4 / 4.0);
      for (int x = 0; x < WIDE; x++) {
        c.px(EDGE + x, DOWN + y, place - step > threshold(x, y) ? lower : upper);
      }
    }
  }

  void stars(Canvas c, int count, int bottom) {
    int[] light = ramp("5c64ac 8c98e0 c8d0ff ffffff");
    for (int i = 0; i < count; i++) {
      c.px(EDGE + this.random.below(WIDE), DOWN + (int) (this.random.next() * this.random.next() * bottom), light[this.random.below(4)]);
    }
    for (int i = 0; i < count / 16; i++) {
      Decoration.sparkle(c, EDGE + 6 + this.random.below(WIDE - 12), DOWN + 6 + this.random.below(bottom * 2 / 3), 2, rgb("ffffff"), rgb(i % 3 == 0 ? "ffd8a0" : "98a4f0"));
    }
  }

  /** Round light with a soft shine. */
  void disc(Canvas c, int x, int y, int r, int[] tones, boolean craters) {
    for (int dy = -r * 2; dy <= r * 2; dy++) {
      for (int dx = -r * 2; dx <= r * 2; dx++) {
        double far = Math.hypot(dx, dy);
        if (far <= r) {
          double light = tones.length - 1.4 - Math.hypot(dx + r * .3, dy + r * .3) / r * 1.1;
          if (craters) {
            light += (Noise.line(dx / 3.0 + 9) + Noise.line(dy / 3.0 + 40) - 1) * 1.2;
          }
          c.px(EDGE + x + dx, DOWN + y + dy, Scenery.tone(tones, Math.max(1, light) + threshold(dx, dy) - .5));
        } else if (far < r * 1.9 && threshold(dx, dy) < (r * 1.9 - far) / r * .55) {
          c.px(EDGE + x + dx, DOWN + y + dy, tones[0]);
        }
      }
    }
  }
}
