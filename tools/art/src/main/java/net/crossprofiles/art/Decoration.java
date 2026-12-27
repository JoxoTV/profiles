package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Animation around the player head. The pictures of one loop lie side by side in one sheet and are drawn over the
 * head, which covers the 48 pixels in the middle. DecorationCatalog.java in the addon uses the same numbers and ids.
 */
abstract class Decoration {

  static final int SIZE = 76;
  /** Clear room around it, so nothing is cut off that flies away from the head. */
  static final int MARGIN = 14;
  static final int WIDE = SIZE + MARGIN * 2;
  static final int FRAMES = 16;
  static final double MID = SIZE / 2.0;
  /** Falling leaves, drops, and sparks are smaller than this. */
  private static final int LOOSE = 56;

  /** Four steps to the direct neighbours of a pixel. */
  static final int[][] AROUND = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

  private static final int[] TWINKLE = {1, 2, 3, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};

  static Map<String, Decoration> all() {
    Map<String, Decoration> all = new LinkedHashMap<>();
    all.put("leaves", new JungleDecoration());
    all.put("autumn", new AutumnDecoration());
    all.put("water", new WaterDecoration());
    all.put("kasa", new KasaDecoration());
    all.put("clouds", new CloudDecoration());
    all.put("terrarium", new TerrariumDecoration());
    all.put("suit", new SuitDecoration());
    all.put("cat", new CatDecoration());
    all.put("snowfall", new SnowfallDecoration());
    all.put("reef", new ReefDecoration());
    all.put("pharaoh", new PharaohDecoration());
    all.put("storm", new StormDecoration());
    all.put("fire", new FireDecoration());
    all.put("halo", new HaloDecoration());
    all.put("dragon", new DragonDecoration());
    all.put("rockets", new RocketDecoration());
    all.put("santa", new SantaDecoration());
    all.put("bunny", new BunnyDecoration());
    all.put("party", new PartyDecoration());
    all.put("leafcat", new LeafCatDecoration());
    all.put("maple", new MapleDecoration());
    all.put("eclipse", new EclipseDecoration());
    all.put("planets", new PlanetDecoration());
    all.put("sunflower", new SunflowerDecoration());
    all.put("tulips", new TulipDecoration());
    all.put("wind", new WindDecoration());
    all.put("vines", new VineDecoration());
    all.put("butterflies", new ButterflyDecoration());
    all.put("blossoms", new BlossomDecoration());
    return all;
  }

  /** One picture of the loop. The last one has to lead back to the first one. */
  abstract Canvas draw(int frame);

  /** For players who have switched off the animations. Nothing hangs in the air. */
  final BufferedImage still() {
    Canvas picture = this.draw(this.stillFrame());
    picture.removeCrumbs(LOOSE);
    return picture.image();
  }

  /** The picture of the loop that looks best without moving. */
  int stillFrame() {
    return 2;
  }

  final BufferedImage sheet() {
    BufferedImage sheet = new BufferedImage(WIDE * FRAMES, WIDE, BufferedImage.TYPE_INT_ARGB);
    for (int frame = 0; frame < FRAMES; frame++) {
      BufferedImage picture = this.draw(frame).image();
      sheet.setRGB(frame * WIDE, 0, WIDE, WIDE, picture.getRGB(0, 0, WIDE, WIDE, null, 0, WIDE), 0, WIDE);
    }
    return sheet;
  }

  static Canvas area() {
    return new Canvas(SIZE, SIZE, MARGIN);
  }

  // --- movement ---

  /** Swings once per loop between minus and plus {@code amount}. */
  static double sway(int frame, double amount, double phase) {
    return sway(frame, amount, phase, 1);
  }

  static double sway(int frame, double amount, double phase, int turns) {
    return Math.sin((double) frame / FRAMES * Math.TAU * turns + phase) * amount;
  }

  static double sway(int frame, double amount) {
    return sway(frame, amount, 0.0);
  }

  /** Brightness of a sparkle that lights up once per loop, from 0 to 3. */
  static int twinkle(int frame, int phase) {
    return TWINKLE[(frame + phase) % FRAMES];
  }

  // --- drawing ---

  /** Draws one object with its own dark outline, so neighbours stay apart. */
  static void outlined(Canvas target, int color, Consumer<Canvas> object) {
    Canvas layer = target.blank();
    object.accept(layer);
    layer.outline(color);
    target.over(layer);
  }

  /** Glow 0 is off, 1 a dot, 2 a small cross, and 3 a large cross. */
  static void sparkle(Canvas c, int x, int y, int glow, int white, int soft) {
    if (glow >= 1) {
      c.px(x, y, white);
    }
    if (glow >= 2) {
      cross(c, x, y, 1, glow >= 3 ? white : soft);
    }
    if (glow >= 3) {
      cross(c, x, y, 2, soft);
    }
  }

  static void cross(Canvas c, int x, int y, int distance, int color) {
    for (int[] step : AROUND) {
      c.px(x + step[0] * distance, y + step[1] * distance, color);
    }
  }

  static int round(double value) {
    return (int) Math.rint(value);
  }

  // --- leaves ---

  enum LeafShape {
    BROAD, SLIM, OAK
  }

  /** Leaf from its stem at (x, y) in the direction of the angle. Tones: dark, base, light, vein. */
  static void leaf(Canvas c, double x, double y, double angle, double length, double width, int[] tones, LeafShape shape) {
    double cos = Math.cos(Math.toRadians(angle));
    double sin = Math.sin(Math.toRadians(angle));
    int reach = (int) (length + width) + 2;
    for (int py = (int) y - reach; py <= (int) y + reach; py++) {
      for (int px = (int) x - reach; px <= (int) x + reach; px++) {
        double along = (px - x) * cos + (py - y) * sin;
        double across = (py - y) * cos - (px - x) * sin;
        double t = along / length;
        if (t < 0 || t > 1) {
          continue;
        }
        double half = switch (shape) {
          case OAK -> width * Math.sin(Math.PI * Math.pow(t, .75)) * (.78 + .3 * Math.cos(t * 4 * Math.TAU + 2.6)) + .3;
          case SLIM -> width * Math.sin(Math.PI * t);
          case BROAD -> width * Math.sin(Math.PI * Math.pow(t, .58));
        };
        double off = Math.abs(across);
        if (off > half) {
          continue;
        }
        double rib = along - off * 1.1;
        boolean onRib = shape != LeafShape.SLIM && off > .8 && rib - Math.floor(rib / 5) * 5 < 1;
        int tone;
        if (off < .55 && t < .92) {
          tone = 3;
        } else if (half - off < 1.05 && across < 0) {
          tone = 2;
        } else if (onRib) {
          tone = across > 0 ? 0 : 3;
        } else {
          tone = across < -half * .45 ? 2 : across < half * .4 ? 1 : 0;
        }
        c.px(px, py, tones[tone]);
      }
    }
  }
}
