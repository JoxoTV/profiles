package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Landscapes behind the profile card, in three layers for every frame. They are a window into the worlds of the website, with some
 * more things that fit to the frame. Every layer is bigger than the inside of the card, so it can move with the mouse without an edge.
 */
final class CardScenes {

  /** Size of a layer. The card shows {@link #REACH} pixels less on every side. */
  static final int WIDE = 382;
  static final int HIGH = 250;
  static final int REACH = 14;
  static final int REACH_Y = 9;
  /** How bright a world is at most on average, from 0 to 255. */
  private static final double BRIGHTEST = 104;

  /** Left and upper edge of the window into the world of every frame. */
  private static final Map<String, int[]> WINDOWS = Map.ofEntries(
      Map.entry("default_gray", new int[] {300, 44}), Map.entry("stone", new int[] {170, 18}), Map.entry("mossy_forest", new int[] {480, 52}),
      Map.entry("honey_oak", new int[] {290, 62}), Map.entry("starry_sky", new int[] {392, 10}), Map.entry("cherry_blossom", new int[] {392, 16}),
      Map.entry("desert", new int[] {180, 44}), Map.entry("snow", new int[] {150, 26}), Map.entry("ocean", new int[] {80, 60}),
      Map.entry("nether", new int[] {370, 60}), Map.entry("fireworks", new int[] {230, 6}), Map.entry("the_end", new int[] {20, 30}),
      Map.entry("autumn", new int[] {440, 40}), Map.entry("eclipse", new int[] {150, 12}), Map.entry("planets", new int[] {190, 16}),
      Map.entry("sunflower", new int[] {150, 64}), Map.entry("wind", new int[] {400, 16}));

  private CardScenes() {
  }

  /** Names like far-stone, middle-stone, and near-stone, with the pictures of the layers. */
  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> worlds = new HashMap<>(SiteLandscapes.all());
    worlds.putAll(SiteWorlds.all());
    worlds.putAll(SiteSeasons.all());
    Map<String, BufferedImage> scenes = new LinkedHashMap<>();
    for (Map.Entry<String, int[]> window : WINDOWS.entrySet()) {
      String id = window.getKey();
      String world = id.replace('_', '-');
      int left = window.getValue()[0];
      int top = window.getValue()[1];
      BufferedImage far = new BufferedImage(WIDE, HIGH, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = far.createGraphics();
      BufferedImage sky = worlds.get("sky-" + world);
      int depth = Math.max(0, sky.getHeight() - worlds.get("far-" + world).getHeight());
      for (int x = -Math.floorMod(left / 3, sky.getWidth()); x < WIDE; x += sky.getWidth()) {
        g.drawImage(sky, x, -depth - top, null);
      }
      light(g, worlds, world, id);
      g.dispose();
      Canvas more = new Canvas(WIDE, HIGH);
      behind(more, id);
      over(far, more.image());
      over(far, window(worlds.get("far-" + world), left, top));
      more = new Canvas(WIDE, HIGH);
      between(more, id);
      over(far, more.image());
      BufferedImage middle = window(worlds.get("middle-" + world), left, top);
      BufferedImage near = window(worlds.get("near-" + world), left, top);
      more = new Canvas(WIDE, HIGH);
      front(more, id);
      over(near, more.image());
      double shade = shade(far, middle, near);
      for (BufferedImage layer : new BufferedImage[] {far, middle, near}) {
        darken(layer, shade);
      }
      scenes.put("far-" + id, far);
      scenes.put("middle-" + id, middle);
      scenes.put("near-" + id, near);
    }
    return scenes;
  }

  /** Bright worlds get darker, so the texts stay easy to read and nothing shines between the plates. */
  private static double shade(BufferedImage... layers) {
    BufferedImage whole = new BufferedImage(WIDE, HIGH, BufferedImage.TYPE_INT_ARGB);
    double sum = 0;
    for (BufferedImage layer : layers) {
      over(whole, layer);
    }
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        int color = whole.getRGB(x, y);
        sum += (color >> 16 & 0xFF) * .3 + (color >> 8 & 0xFF) * .59 + (color & 0xFF) * .11;
      }
    }
    return Math.min(1, BRIGHTEST / (sum / (WIDE * HIGH)));
  }

  private static void darken(BufferedImage layer, double shade) {
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        int color = layer.getRGB(x, y);
        int blue = (int) ((color & 0xFF) * (shade + (1 - shade) * .14));
        layer.setRGB(x, y, color & 0xFF000000 | (int) ((color >> 16 & 0xFF) * shade) << 16 | (int) ((color >> 8 & 0xFF) * shade) << 8 | blue);
      }
    }
  }

  /** The sun or the moon, and some clouds. */
  private static void light(Graphics2D g, Map<String, BufferedImage> worlds, String world, String id) {
    BufferedImage sun = worlds.get("sun-" + world);
    if (sun != null && !id.equals("ocean")) {
      g.drawImage(sun, id.equals("eclipse") || id.equals("the_end") ? 262 : 246, id.equals("desert") ? 58 : 46, null);
    }
    BufferedImage wide = worlds.get("cloud-wide-" + world);
    BufferedImage small = worlds.get("cloud-small-" + world);
    if (wide != null && small != null && !id.equals("ocean")) {
      g.drawImage(wide, 30, 60, null);
      g.drawImage(small, 176, 44, null);
      g.drawImage(small, 312, 92, null);
      g.drawImage(wide, 210, 112, null);
    }
  }

  /** Part of a layer. The worlds repeat, so the window can go over their edge. */
  private static BufferedImage window(BufferedImage layer, int left, int top) {
    BufferedImage part = new BufferedImage(WIDE, HIGH, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < HIGH; y++) {
      for (int x = 0; x < WIDE; x++) {
        if (y + top < layer.getHeight()) {
          part.setRGB(x, y, layer.getRGB(Math.floorMod(x + left, layer.getWidth()), y + top));
        }
      }
    }
    return part;
  }

  static void over(BufferedImage below, BufferedImage above) {
    Graphics2D g = below.createGraphics();
    g.drawImage(above, 0, 0, null);
    g.dispose();
  }

  // --- things that only the cards have ---

  /** In the sky, behind the farthest hills. */
  private static void behind(Canvas c, String id) {
    switch (id) {
      case "starry_sky", "planets" -> {
        galaxy(c, 92, 84, 34, .5, id.equals("planets") ? "2c3464 5468a8 9cb0ec e8f0ff" : "4c3084 8c58c8 d49cf4 fff0ff");
        galaxy(c, 318, 60, 20, -.7, "2c4c84 4c88c4 98d4f4 f0ffff");
      }
      case "ocean" -> {
        // Light falls through the water in broad rays.
        for (int[] ray : new int[][] {{40, 26}, {112, 16}, {176, 34}, {262, 20}, {330, 28}}) {
          for (int y = 0; y < HIGH; y++) {
            for (int x = 0; x < ray[1]; x++) {
              double soft = Math.min(x, ray[1] - x) / (ray[1] / 2.0) * (1 - (double) y / HIGH) * .62;
              if (threshold(x + y / 3, y) < soft) {
                c.px(ray[0] + x + y / 3, y, rgb(y < 70 ? "a4ecf4" : "6cccdc"));
              }
            }
          }
        }
      }
      default -> {
      }
    }
  }

  /** On the farthest hills, but behind everything else. */
  private static void between(Canvas c, String id) {
    if (id.equals("desert")) {
      int[] stone = ramp("a4603c c88450 e8ac68 fcd48c");
      for (int[] pyramid : new int[][] {{306, 206, 84}, {238, 206, 58}, {362, 206, 50}}) {
        int height = pyramid[2];
        int top = pyramid[1] - height;
        for (int row = 0; row < height + 20; row++) {
          int half = (int) (row * 1.12);
          for (int dx = -half; dx <= half; dx++) {
            boolean light = dx < half * .32 - 1;
            boolean gap = row % 6 == 5 || Math.floorMod(dx + row / 6 % 2 * 5, 10) == 0;
            c.px(pyramid[0] + dx, top + row, stone[Math.max(0, (light ? 2 : 0) + (gap ? 0 : 1))]);
          }
        }
      }
    }
  }

  /** In front of everything, where the ground is. */
  private static void front(Canvas c, String id) {
    if (id.equals("desert")) {
      for (int[] at : new int[][] {{12, 222}, {70, 232}, {330, 226}, {300, 236}}) {
        c.over(GardenPlants.grown("cactus"), at[0] - 18, at[1] - 45);
      }
    }
  }

  /** Spiral with bright stars in its arms. */
  private static void galaxy(Canvas c, int x, int y, int r, double tilt, String colors) {
    int[] tones = ramp(colors);
    for (int dy = -r; dy <= r; dy++) {
      for (int dx = -r; dx <= r; dx++) {
        double u = dx * Math.cos(tilt) + dy * Math.sin(tilt);
        double v = (dy * Math.cos(tilt) - dx * Math.sin(tilt)) * 2.1;
        double far = Math.hypot(u, v) / r;
        if (far > 1) {
          continue;
        }
        double arm = Math.cos(Math.atan2(v, u) * 2 - far * 8.5) * .5 + .5;
        double light = far < .16 ? 1 : (1 - far) * (arm * .95 + .1);
        if (light > threshold(x + dx, y + dy) * .9) {
          c.px(x + dx, y + dy, tones[Math.min(3, (int) (light * 4.2))]);
        }
      }
    }
  }
}
