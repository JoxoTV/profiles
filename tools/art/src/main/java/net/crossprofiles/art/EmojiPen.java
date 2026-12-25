package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;

import java.util.function.Consumer;

/** Shapes and ways to draw that the emojis share. */
final class EmojiPen {

  static final double MID = (EmojiCanvas.SIZE - 1) / 2.0;
  static final int WHITE = rgb("ffffff");
  static final int[] GOLD = ramp("a85a08 c87810 e4981c f4b02c fcc43c ffd650 ffe678 fff2a8 fffce0");
  static final int[] RED = ramp("8c0c1c b01424 d01c2c e82c3c f8404c ff6068 ff8c90 ffc0c4");
  static final int[] WATER = ramp("1c60b8 3488e0 58acf8 8cd0ff c4ecff ffffff");
  static final int[] BONE = ramp("70748c 9094ac b0b4c8 ccd0e0 e4e8f4 f6f8ff ffffff");

  /** Draws an emoji at a moment of its movement, from 0 to 1. */
  interface Drawing {
    void draw(EmojiCanvas c, double time);
  }

  private EmojiPen() {
  }

  /** Swings between -1 and 1 and ends where it started. */
  static double swing(double time, double shift) {
    return Math.sin((time + shift) * Math.TAU);
  }

  // --- shapes ---

  static Shape within(Shape shape, Shape border) {
    return (x, y) -> shape.contains(x, y) && border.contains(x, y);
  }

  /** Part of a ring: the lower half looks like a smile, the upper half like a closed laughing eye. */
  static Shape arc(double cx, double cy, double rx, double ry, double width, boolean lower) {
    return (x, y) -> (lower ? y >= cy : y <= cy)
        && Math.abs(Math.hypot((x - cx) / rx, (y - cy) / ry) - 1) * Math.min(rx, ry) <= width / 2;
  }

  static Shape polygon(double... corners) {
    return (x, y) -> {
      boolean inside = false;
      for (int i = 0, j = corners.length - 2; i < corners.length; j = i, i += 2) {
        boolean crosses = corners[i + 1] > y != corners[j + 1] > y;
        if (crosses && x < (corners[j] - corners[i]) * (y - corners[i + 1]) / (corners[j + 1] - corners[i + 1]) + corners[i]) {
          inside = !inside;
        }
      }
      return inside;
    };
  }

  static Shape star(double cx, double cy, double outer, double inner) {
    double[] corners = new double[20];
    for (int i = 0; i < 10; i++) {
      double radius = i % 2 == 0 ? outer : inner;
      corners[i * 2] = cx + Math.sin(Math.PI * i / 5) * radius;
      corners[i * 2 + 1] = cy - Math.cos(Math.PI * i / 5) * radius;
    }
    return polygon(corners);
  }

  /** Heart whose middle is at this point. Its half width is {@code size}. */
  static Shape heart(double cx, double cy, double size) {
    return (px, py) -> {
      double x = Math.abs(px - cx) / size;
      double y = (py - cy) / size;
      boolean lobe = Math.hypot((x - .48) / .52, (y + .38) / .52) <= 1;
      return lobe || y >= -.38 && y <= .92 && x <= Math.pow(1 - (y + .38) / 1.3, .66);
    };
  }

  static Shape drop(double cx, double top, double height) {
    double radius = height * .34;
    return ellipse(cx, top + height - radius, radius, radius)
        .and((x, y) -> y >= top && y <= top + height - radius && Math.abs(x - cx) <= radius * Math.pow((y - top) / (height - radius), 1.3) + .4);
  }

  static Shape turned(Shape shape, double cx, double cy, double degrees) {
    double cos = Math.cos(Math.toRadians(degrees));
    double sin = Math.sin(Math.toRadians(degrees));
    return (x, y) -> shape.contains(cx + (x - cx) * cos + (y - cy) * sin, cy + (y - cy) * cos - (x - cx) * sin);
  }

  /** The same shape, but smaller or bigger. Its middle stays at the same place. */
  static Shape scaled(Shape shape, double cx, double cy, double size) {
    return (x, y) -> shape.contains(cx + (x - cx) / size, cy + (y - cy) / size);
  }

  /** Rest of a division that is never negative, for stripes. */
  static double rest(double value, double length) {
    return value - Math.floor(value / length) * length;
  }

  // --- drawing ---

  /** How bright a place is. 0 is the first color of a ramp. */
  interface Light {
    double at(double x, double y);
  }

  /** Fills a shape with a few tones and grain, like the frames. Its upper left edge is bright and the lower right one dark. */
  static void fill(EmojiCanvas c, Shape shape, int[] tones, Light light) {
    c.paint(shape, (x, y) -> {
      double pixel = EmojiCanvas.PIXEL;
      double edge = shape.contains(x + pixel, y + pixel) ? 0 : -1;
      double shine = shape.contains(x - pixel, y - pixel) ? 0 : .8;
      int tone = (int) Math.floor(light.at(x, y) + edge + shine + grain(x, y));
      return tones[Math.max(0, Math.min(tones.length - 1, tone))];
    });
  }

  /** Small change of the light that always stays the same at the same place, so nothing flickers. */
  private static double grain(double x, double y) {
    ArtRandom random = new ArtRandom((int) (x * 31 + y * 1009) + 17);
    random.next();
    return Shape.grain(random) * .8 + .5;
  }

  /** Filled shape in a single color. */
  static void flat(EmojiCanvas c, Shape shape, int color) {
    c.paint(shape, (x, y) -> color);
  }

  /** Soft round spot of color, for red cheeks and reflections. */
  static void glow(EmojiCanvas c, double cx, double cy, double rx, double ry, String color, double strength) {
    c.tint(rgb(color), (x, y) -> strength * (1 - Math.pow((x - cx) / rx, 2) - Math.pow((y - cy) / ry, 2)));
  }

  /** Filled shape with a dark outline. */
  static void part(EmojiCanvas c, String outline, Shape shape, int[] tones, Light light) {
    outlined(c, outline, layer -> fill(layer, shape, tones, light));
  }

  /** Sets single pixels by hand. A # gets the color, w is white, and every other sign stays empty. */
  static void stamp(EmojiCanvas c, int x, int y, int color, String... rows) {
    for (int row = 0; row < rows.length; row++) {
      for (int column = 0; column < rows[row].length(); column++) {
        char sign = rows[row].charAt(column);
        if (sign == '#' || sign == 'w') {
          c.pixel(x + column, y + row, sign == 'w' ? WHITE : color);
        }
      }
    }
  }

  /** The same stamp on the left and, mirrored, on the right side. */
  static void pair(EmojiCanvas c, int x, int y, int color, String... rows) {
    stamp(c, x, y, color, rows);
    for (int row = 0; row < rows.length; row++) {
      stamp(c, EmojiCanvas.PIXELS - x - rows[row].length(), y + row, color, new StringBuilder(rows[row]).reverse().toString());
    }
  }

  /** Something with a dark outline of one pixel. */
  static void outlined(EmojiCanvas c, String outline, Consumer<EmojiCanvas> drawing) {
    EmojiCanvas layer = new EmojiCanvas();
    drawing.accept(layer);
    layer.outline(Palette.mix(rgb(outline), 0x120400, .6));
    c.over(layer);
  }

  /** Draws something and moves it afterwards. */
  static void moved(EmojiCanvas c, double right, double down, Consumer<EmojiCanvas> drawing) {
    EmojiCanvas layer = new EmojiCanvas();
    drawing.accept(layer);
    c.over(layer, right, down);
  }

  /** Star of light: a dot, a small cross, or a cross with long rays. */
  static void twinkle(EmojiCanvas c, double x, double y, double size) {
    if (size < 1) {
      return;
    }
    c.dot(x, y, WHITE);
    for (int far = 1; far <= (size > 3 ? 2 : size > 1.8 ? 1 : 0); far++) {
      int color = far == 1 && size > 3 ? WHITE : rgb("ffe890");
      double way = far * EmojiCanvas.PIXEL;
      c.dot(x - way, y, color);
      c.dot(x + way, y, color);
      c.dot(x, y - way, color);
      c.dot(x, y + way, color);
    }
  }
}
