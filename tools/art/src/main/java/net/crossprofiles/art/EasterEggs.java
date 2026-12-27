package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.Map;

/** The five eggs of the hunt. Every row is an egg, and every column shows it: whole, with a crack, and open with golden light. */
final class EasterEggs {

  static final int WIDE = 24;
  static final int HIGH = 32;
  static final int PICTURES = 4;
  private static final int[][] TONES = {ramp("7c1c3c d84870 fc84a4 ffbccc fff4f4"), ramp("14407c 3c88dc 74b8fc b4e0ff f4fcff"), ramp("6c4404 d89c20 fcd050 ffec98 fffce4"), ramp("3c1c6c 8454cc b48cf4 dcc4ff fcf4ff"),
      ramp("0c5030 2ca060 60d08c b0f4c0 f4fff4")};
  private static final int[] LIGHT = ramp("ffffff ffe070 ffffff 98f0c8 ffb0d0");

  private EasterEggs() {
  }

  /** Small egg with a pattern. */
  static void egg(Canvas c, double cx, double cy, double r, int kind) {
    Decoration.outlined(c, TONES[kind][0], layer -> shell(layer, cx, cy, r, kind, -99, 99));
  }

  private static void shell(Canvas c, double cx, double cy, double r, int kind, double from, double to) {
    for (int y = (int) (cy - r * 1.6); y <= cy + r * 1.4; y++) {
      for (int x = (int) (cx - r - 1); x <= cx + r + 1; x++) {
        double v = (y - cy) / r;
        double wide = v < 0 ? Math.sqrt(Math.max(0, 1 - Math.pow(v / 1.38, 2))) : Math.sqrt(Math.max(0, 1 - Math.pow(v / 1.08, 2)));
        double u = (x - cx) / r;
        double zig = Math.abs(Math.floorMod(x, 6) - 3) * .8;
        if (Math.abs(u) > wide || y - cy < from + zig || y - cy >= to + zig) {
          continue;
        }
        int tone = (int) Math.round(2.6 - (u + v * .7) * 1.1);
        int color = TONES[kind][Math.max(1, Math.min(4, tone))];
        boolean band = switch (kind) {
          case 0 -> Math.abs(v + .1 - Math.abs(((u * 2.4) % 1 + 1) % 1 - .5) * .5) < .12;
          case 1 -> Math.hypot(((u * 1.7 + 5) % 1) - .5, ((v * 1.7 + 5.3) % 1) - .5) < .24;
          case 2 -> Math.abs(v - .35) < .11 || Math.abs(v + .45) < .11;
          case 3 -> Math.abs(((u + v + 5) * 1.4) % 1 - .5) < .14;
          default -> Math.abs(v) < .3 && Math.abs(((u * 1.6 + 5) % 1) - .5) < .3 - Math.abs(v);
        };
        c.px(x, y, band && r > 3.5 ? Palette.mix(LIGHT[kind], TONES[kind][1], u + v > .9 ? .35 : 0) : color);
      }
    }
    if (from < -50 && r > 5) {
      c.rect((int) Math.round(cx - r * .45), (int) Math.round(cy - r * .85), 2, 3, rgb("ffffff"));
    }
  }

  static void draw(Map<String, BufferedImage> all) {
    Canvas sheet = new Canvas(WIDE * PICTURES, HIGH * 5);
    for (int kind = 0; kind < 5; kind++) {
      for (int picture = 0; picture < PICTURES; picture++) {
        Canvas c = new Canvas(WIDE, HIGH);
        int eggs = kind;
        double r = 7.6;
        double cy = 20;
        if (picture == 0) {
          egg(c, 11.5, cy, r, eggs);
        } else if (picture == 1) {
          egg(c, 11.5, cy, r, eggs);
          for (int x = 5; x <= 18; x++) {
            c.px(x, (int) cy - 2 + (int) (Math.abs(Math.floorMod(x, 6) - 3) * .8), TONES[eggs][0]);
          }
        } else {
          // The upper half flies away, and light shines out of the lower one.
          int up = 6;
          int away = 1;
          Decoration.outlined(c, TONES[eggs][0], layer -> shell(layer, 11.5, cy, r, eggs, -1, 99));
          int[] shine = ramp("f8b830 ffe070 fff8c0 ffffff");
          for (int x = 5; x <= 18; x++) {
            int edge = (int) cy - 1 + (int) (Math.abs(Math.floorMod(x, 6) - 3) * .8);
            for (int y = edge - 4; y < edge; y++) {
              if (Math.hypot(x - 11.5, (y - cy + 1) * 1.4) < 7.4) {
                c.px(x, y, shine[Math.min(3, Math.abs(x - 11.5) < 3 ? 3 : Math.abs(x - 11.5) < 5 ? 2 : 1)]);
              }
            }
          }
          if (picture == 3) {
            sheet.over(c, picture * WIDE, kind * HIGH);
            continue;
          }
          Decoration.outlined(c, TONES[eggs][0], layer -> {
            Canvas top = layer.blank();
            shell(top, 11.5, cy, r, eggs, -99, -2);
            for (int y = 0; y < HIGH; y++) {
              for (int x = 0; x < WIDE; x++) {
                if (top.filled(x, y)) {
                  layer.px(x + away * 2, y - up + (x - 11) * away / 5, top.color(x, y));
                }
              }
            }
          });
        }
        sheet.over(c, picture * WIDE, kind * HIGH);
      }
    }
    all.put("easter_eggs", sheet.image());
  }
}
