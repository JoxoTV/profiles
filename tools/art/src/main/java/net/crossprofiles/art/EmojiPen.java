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

  /** Rest of a division that is never negative, for stripes. */
  static double rest(double value, double length) {
    return value - Math.floor(value / length) * length;
  }

  // --- drawing ---

  /** How bright a place is. 0 is the first color of a ramp, and places between two colors get a mixture. */
  interface Light {
    double at(double x, double y);
  }

  private static int tone(int[] tones, double light) {
    double place = Math.max(0, Math.min(tones.length - 1.001, light));
    int index = (int) place;
    return tones.length == 1 ? tones[0] : Palette.mix(tones[index], tones[index + 1], place - index);
  }

  /** Fills a shape with a soft gradient. Its lower right edge is a little darker. */
  static void fill(EmojiCanvas c, Shape shape, int[] tones, Light light) {
    c.paint(shape, (x, y) -> {
      double edge = shape.contains(x + 1.1, y + 1.3) ? 0 : -.7;
      double shine = shape.contains(x - .9, y - 1.1) ? 0 : .5;
      return tone(tones, light.at(x, y) + edge + shine);
    });
  }

  /** Filled shape in a single color. */
  static void flat(EmojiCanvas c, Shape shape, int color) {
    c.paint(shape, (x, y) -> color);
  }

  /** Soft round spot of color, for red cheeks and reflections. */
  static void glow(EmojiCanvas c, double cx, double cy, double rx, double ry, String color, double strength) {
    c.tint(rgb(color), (x, y) -> strength * (1 - Math.pow((x - cx) / rx, 2) - Math.pow((y - cy) / ry, 2)));
  }

  /** Filled shape with a thin outline. */
  static void part(EmojiCanvas c, String outline, Shape shape, int[] tones, Light light) {
    outlined(c, outline, 1.1, layer -> fill(layer, shape, tones, light));
  }

  static void outlined(EmojiCanvas c, String outline, double width, Consumer<EmojiCanvas> drawing) {
    EmojiCanvas layer = new EmojiCanvas();
    drawing.accept(layer);
    layer.outline(rgb(outline), width);
    c.over(layer);
  }

  /** Draws something and moves it afterwards. */
  static void moved(EmojiCanvas c, double right, double down, Consumer<EmojiCanvas> drawing) {
    EmojiCanvas layer = new EmojiCanvas();
    drawing.accept(layer);
    c.over(layer, right, down);
  }

  /** Star of light with four rays of this length. */
  static void twinkle(EmojiCanvas c, double x, double y, double size) {
    if (size > .8) {
      double length = size * 1.5;
      flat(c, (px, py) -> Math.sqrt(Math.abs(px - x)) + Math.sqrt(Math.abs(py - y)) <= Math.sqrt(length), rgb("fff6c8"));
      flat(c, ellipse(x, y, length * .26, length * .26), WHITE);
    }
  }
}
