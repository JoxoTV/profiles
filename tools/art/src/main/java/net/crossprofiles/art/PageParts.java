package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Small things that several pages use: a shine, a coin that turns, and big golden digits. */
final class PageParts {

  private static final int[] GOLD = ramp("4c2404 a86410 f0a828 ffd860 fff4b4 ffffff");
  static final int COIN = 14;
  static final int COIN_PICTURES = 8;
  static final int DIGIT_WIDE = 18;
  static final int DIGIT_HIGH = 26;

  private PageParts() {
  }

  static void draw(Map<String, BufferedImage> all) {
    all.put("page_glow", glow());
    all.put("page_coin", coin());
    all.put("page_digits", digits());
  }

  /** White shine whose middle is clear and whose edge gets thinner. The addon gives it a color. */
  private static BufferedImage glow() {
    BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < 64; y++) {
      for (int x = 0; x < 64; x++) {
        double part = Math.max(0, 1 - Math.hypot(x - 31.5, y - 31.5) / 31);
        int alpha = (int) (Math.floor(part * part * 9 + Scenery.threshold(x, y) * .9) / 9 * 235);
        image.setRGB(x, y, Math.min(255, alpha) << 24 | 0xFFFFFF);
      }
    }
    return image;
  }

  private static BufferedImage coin() {
    Canvas sheet = new Canvas(COIN * COIN_PICTURES, COIN);
    for (int picture = 0; picture < COIN_PICTURES; picture++) {
      double width = Math.max(.18, Math.abs(Math.cos(picture * Math.PI / COIN_PICTURES)));
      Canvas c = new Canvas(COIN, COIN);
      for (int y = 0; y < COIN; y++) {
        for (int x = 0; x < COIN; x++) {
          double u = (x - 6.5) / width / 5.6;
          double v = (y - 6.5) / 5.6;
          double far = Math.hypot(u, v);
          if (far <= 1) {
            boolean sign = Math.abs(u) + Math.abs(v) < .46;
            c.px(x, y, GOLD[far > .78 ? u + v < 0 ? 4 : 1 : sign ? u + v < -.1 ? 5 : 1 : u + v < -.3 ? 4 : u + v > .5 ? 2 : 3]);
          }
        }
      }
      c.outline(GOLD[0]);
      sheet.over(c, picture * COIN, 0);
    }
    return sheet.image();
  }

  /** The digits 0 to 9 and a colon. */
  private static BufferedImage digits() {
    Canvas sheet = new Canvas(DIGIT_WIDE * 11, DIGIT_HIGH);
    for (int digit = 0; digit < 11; digit++) {
      Canvas c = new Canvas(DIGIT_WIDE, DIGIT_HIGH);
      int place = digit;
      Decoration.outlined(c, GOLD[0], layer -> {
        for (int y = 0; y < 21; y++) {
          for (int x = 0; x < 15; x++) {
            boolean on = place == 10 ? x > 4 && x < 9 && (y > 3 && y < 8 || y > 12 && y < 17) : ChristmasDoors.lit(place, x / 3, y / 3);
            if (on) {
              boolean left = place < 10 && (x % 3 == 0 && !ChristmasDoors.lit(place, x / 3 - 1, y / 3) || y % 3 == 0 && !ChristmasDoors.lit(place, x / 3, y / 3 - 1));
              boolean low = place < 10 && (x % 3 == 2 && !ChristmasDoors.lit(place, x / 3 + 1, y / 3) || y % 3 == 2 && !ChristmasDoors.lit(place, x / 3, y / 3 + 1));
              layer.px(x + 1, y + 2, left ? GOLD[5] : low ? GOLD[1] : GOLD[y < 9 ? 4 : y < 15 ? 3 : 2]);
            }
          }
        }
      });
      sheet.over(c, digit * DIGIT_WIDE, 0);
    }
    return sheet.image();
  }
}
