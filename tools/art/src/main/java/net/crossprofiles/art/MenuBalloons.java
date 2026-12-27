package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;

/** Three hot-air balloons in different colors. */
final class MenuBalloons {

  static final int WIDE = 30;
  static final int HIGH = 44;

  private MenuBalloons() {
  }

  static BufferedImage sheet() {
    int[][][] colors = {{ramp("7c1c2c c83c48 f07070 ffb0a4"), ramp("b48c5c e8d0a0 fff4d8 ffffff")}, {ramp("1c3c7c 3c74c4 6ca8f0 b4dcff"), ramp("a47818 e8b838 ffe07c fff8cc")}, {ramp("1c5c3c 3c9c60 74cc88 bcf0b4"), ramp("5c2c7c 9c58bc cc90e4 f0d0ff")}};
    Canvas sheet = new Canvas(WIDE * colors.length, HIGH);
    for (int i = 0; i < colors.length; i++) {
      int[][] tones = colors[i];
      Canvas c = new Canvas(WIDE, HIGH);
      Decoration.outlined(c, rgb("241424"), layer -> {
        for (int y = 1; y < 30; y++) {
          double v = (y - 13) / 13.0;
          double half = v < 0 ? Math.sqrt(1 - v * v) * 13 : Math.max(3.4, Math.cos(v * 1.22) * 13);
          for (int x = 0; x < WIDE; x++) {
            double u = (x - 14.5) / half;
            if (Math.abs(u) > 1) {
              continue;
            }
            int stripe = (int) Math.floor((Math.asin(u) / Math.PI + .5) * 7);
            double light = 2.6 - u * .9 - v * .5;
            layer.px(x, y, tones[Math.floorMod(stripe, 2)][Math.max(0, Math.min(3, (int) Math.round(light)))]);
          }
        }
        layer.rect(11, 36, 8, 6, rgb("8c5c30"));
        layer.rect(11, 36, 8, 2, rgb("c89458"));
      });
      for (int y = 31; y < 36; y++) {
        c.px(11, y, rgb("4c3020"));
        c.px(18, y, rgb("4c3020"));
      }
      c.rect(14, 31, 2, 2, rgb("ffd050"));
      sheet.over(c, i * WIDE, 0);
    }
    return sheet.image();
  }
}
