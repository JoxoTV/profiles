package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The moving tools of the team, the logo of Discord, and the flags of the languages on the website. */
final class SiteParts {

  /** The pictures of the tools have room for paint and sparks that fly around. */
  private static final int TOOL = 36;
  private static final int AROUND = 6;
  private static final int PAINT_FRAMES = 18;
  private static final int SPARK_FRAMES = 8;

  /** Left half of the Discord logo. The right half is the same. */
  private static final String DISCORD = """
      .................###........
      ..............#######.......
      ...........##########.......
      .........###################
      ........####################
      .......#####################
      .......#####################
      ......######################
      ......######################
      .....#######################
      .....#######################
      ....########################
      ....########################
      ...#########################
      ...#########################
      ...#########################
      ..##########################
      ..##########################
      ..###############....#######
      .##############.......######
      .##############........#####
      .#############.........#####
      .#############..........####
      .#############..........####
      ##############..........####
      ##############.........#####
      ##############.........#####
      ###############.......######
      ################.....#######
      ############################
      ############################
      ############################
      ############################
      ############################
      ############################
      #############..#############
      .#############....##########
      ...#############......######
      ....#############...........
      ......###########...........
      ........########............
      ..........#####.............
      .............##.............
      """;

  private static final String GITHUB = """
      ......WWWWWW......
      ....WWWWWWWWWW....
      ...WWWWWWWWWWWW...
      ..WW.WWWWWWWW.WW..
      .WWW..W....W..WWW.
      .WWW..........WWW.
      WWW............WWW
      WWW............WWW
      WWW............WWW
      WWW............WWW
      WWWW..........WWWW
      .WWWW........WWWW.
      .W.WWWW....WWWWWW.
      .WW..WW....WWWWWW.
      ..WWW......WWWWW..
      ...WWWW....WWWW...
      ....WWW....WWW....
      ......W....W......
      """;

  private static final String LETTER = """
      ...WWWW...
      ...WWWW...
      ..WWWWWW..
      ..WW..WW..
      .WWW..WWW.
      .WWWWWWWW.
      .WWWWWWWW.
      WWW....WWW
      WWW....WWW
      WWW....WWW
      """;

  private static final String LETTER_P = """
      WWWWWWWWWWWWWWW...
      WWWWWWWWWWWWWWWWW.
      WWWWWWWWWWWWWWWWW.
      WWWWWWWWWWWWWWWWWW
      WWWWWWWWWWWWWWWWWW
      WWWWWW.....WWWWWWW
      WWWWWW......WWWWWW
      WWWWWW......WWWWWW
      WWWWWW......WWWWWW
      WWWWWW.....WWWWWWW
      WWWWWWWWWWWWWWWWWW
      WWWWWWWWWWWWWWWWWW
      WWWWWWWWWWWWWWWWW.
      WWWWWWWWWWWWWWWWW.
      WWWWWWWWWWWWWWW...
      WWWWWW............
      WWWWWW............
      WWWWWW............
      WWWWWW............
      WWWWWW............
      WWWWWW............
      WWWWWW............
      """;

  private SiteParts() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("paint", paint());
    all.put("sparks", sparks());
    all.put("discord", discord().image());
    all.put("icon-github", icon(GITHUB, "b8bcc8 e8eaf0 ffffff").image());
    all.put("icon-font", letter().image());
    all.put("step-1", puzzle().image());
    all.put("step-2", search().image());
    all.put("key", keycap());
    all.put("flag-de", flag("202020 dc2c2c ffcc28", "de").image());
    all.put("flag-en", flag("24408c d42c3c ffffff", "en").image());
    all.put("flag-tr", flag("e0242c ffffff", "tr").image());
    all.put("flag-pl", flag("ffffff dc2440", "pl").image());
    all.put("flag-fr", flag("2444a4 ffffff ec3440", "fr").image());
    all.put("flag-es", flag("c4202c ffc42c", "es").image());
    all.put("flag-da", flag("cc1c34 ffffff", "da").image());
    all.put("flag-sv", flag("1c6cb0 ffd02c", "sv").image());
    all.put("flag-nl", flag("bc2434 ffffff 24489c", "nl").image());
    all.put("flag-pt", flag("1c9c4c ffdc2c 24448c ffffff", "pt").image());
    return all;
  }

  // --- tools ---

  /** The brush dabs into three colors, and every time some paint splashes around. */
  private static BufferedImage paint() {
    Canvas board = PlayerAwards.board();
    List<String> paints = List.of("8c1420 e03040 ff8c90", "a86808 f8c030 fff098", "143c98 3880f0 98ccff");
    // How far the tip of the brush is away from its place at rest, once for every picture.
    int[][] way = {{0, 0}, {-3, -4}, {-5, -3}, {-5, -1}, {-5, -2}, {-4, -5}, {-3, -8}, {-2, -7}, {-2, -5}, {-2, -6}, {-2, -8}, {-3, -5},
        {-4, -1}, {-4, 2}, {-4, 1}, {-3, -2}, {-1, -3}, {0, -1}};
    BufferedImage sheet = new BufferedImage(TOOL * PAINT_FRAMES, TOOL, BufferedImage.TYPE_INT_ARGB);
    for (int frame = 0; frame < PAINT_FRAMES; frame++) {
      int dabs = frame < 3 ? 0 : (frame - 3) / 5 + 1;
      copy(sheet, board.image(), frame * TOOL + AROUND, AROUND, frame);
      drops(sheet, frame, paints, way);
      copy(sheet, PlayerAwards.brush(paints.get(Math.min(2, Math.max(0, dabs - 1)))).image(), frame * TOOL + AROUND + way[frame][0], AROUND + way[frame][1], frame);
    }
    return sheet;
  }

  private static void drops(BufferedImage sheet, int frame, List<String> paints, int[][] way) {
    for (int dab = 0; dab < 3; dab++) {
      int start = 3 + dab * 5;
      int age = frame - start;
      if (age < 0 || age > 5) {
        continue;
      }
      int[] tones = ramp(paints.get(dab));
      double x = AROUND + 9 + way[start][0];
      double y = AROUND + 15 + way[start][1];
      for (int i = 0; i < 9; i++) {
        double angle = Math.PI * (1.08 + i * .105);
        double speed = 1.9 + i * 7 % 5 * .42;
        double far = age + .6;
        int dx = (int) Math.round(x + Math.cos(angle) * speed * far * 1.15);
        int dy = (int) Math.round(y + Math.sin(angle) * speed * far + .42 * far * far);
        int size = age < 4 && i % 3 != 1 ? 2 : 1;
        dot(sheet, frame, dx, dy, size, tones[1]);
        dot(sheet, frame, dx, dy, 1, tones[2]);
      }
    }
  }

  /** Sign in one color with a bright upper edge, a dark lower edge, and an outline. */
  private static Canvas icon(String art, String colors) {
    int[] tones = ramp(colors);
    Canvas shape = Canvas.of(art, Map.of('W', 0));
    Canvas c = new Canvas(shape.width + 2, shape.height + 2);
    for (int y = 0; y < shape.height; y++) {
      for (int x = 0; x < shape.width; x++) {
        if (shape.filled(x, y)) {
          boolean above = y > 0 && shape.filled(x, y - 1);
          boolean below = y < shape.height - 1 && shape.filled(x, y + 1);
          c.px(x + 1, y + 1, tones[!above ? 2 : !below ? 0 : 1]);
        }
      }
    }
    c.outline(rgb("16181f"));
    return c;
  }

  /** Golden letter in the middle of a small blue tile, for the font of the website. */
  private static Canvas letter() {
    Canvas c = new Canvas(20, 20);
    bevel(c, Shape.roundBox(1, 1, 18, 18, 3), "7c4c0c b87418 e8a428 ffcc50 fff0ac", "10142c");
    bevel(c, Shape.roundBox(3, 3, 16, 16, 1), "18204c 222e6c 2c3c88 3a4ea4 5068c4", "18204c");
    c.stamp(LETTER, Map.of('W', rgb("ffd45c")), 5, 5);
    for (int x = 8; x < 12; x++) {
      c.px(x, 5, rgb("fff6c8"));
    }
    return c;
  }

  // --- pictures of the steps ---

  private static final int STEP = 56;
  /** So many pixels does the key go down. */
  private static final int KEY_WAY = 6;

  /** Part with two bright lines on its upper left side and two dark ones on its lower right side. Tones from dark to light. */
  private static void bevel(Canvas c, Shape shape, String colors, String outline) {
    int[] tones = ramp(colors);
    Decoration.outlined(c, rgb(outline), layer -> {
      for (int y = 0; y < c.height; y++) {
        for (int x = 0; x < c.width; x++) {
          if (shape.contains(x, y)) {
            int tone = 2;
            if (!shape.contains(x - 1, y - 1)) {
              tone = 4;
            } else if (!shape.contains(x + 1, y + 1)) {
              tone = 0;
            } else if (!shape.contains(x - 2, y - 2)) {
              tone = 3;
            } else if (!shape.contains(x + 2, y + 2)) {
              tone = 1;
            }
            layer.px(x, y, tones[tone]);
          }
        }
      }
    });
  }

  /** Yellow part of a puzzle with a knob at the top and one on the right. */
  private static Canvas puzzle() {
    Canvas c = new Canvas(STEP, STEP);
    Shape up = Shape.ellipse(21.5, 9.5, 6.6, 6.6).and(Shape.roundBox(18, 12, 25, 20, 0));
    Shape right = Shape.ellipse(45.5, 33.5, 6.6, 6.6).and(Shape.roundBox(36, 30, 43, 37, 0));
    Shape part = Shape.roundBox(4, 16, 39, 51, 3).and(up).and(right).without(Shape.ellipse(6, 33.5, 6.4, 6.4)).without(Shape.ellipse(21.5, 49, 6.4, 6.4));
    bevel(c, part, "a86c08 dc9c1c fcc03c ffdc70 fff6c0", "3c2404");
    // Reflections of the light.
    c.rect(8, 20, 7, 2, rgb("fffbe0"));
    c.rect(8, 22, 2, 4, rgb("fffbe0"));
    c.rect(18, 6, 3, 2, rgb("fffbe0"));
    return c;
  }

  /** Magnifying glass of steel. */
  private static Canvas search() {
    Canvas c = new Canvas(STEP, STEP);
    bevel(c, Shape.line(40, 40, 50, 50, 8.4), "1c1f28 2c303c 3e4452 565e70 7c869c", "0c0e14");
    for (int i = 0; i < 3; i++) {
      Shape grip = Shape.line(40 + i * 4, 46 + i * 4 - 1, 46 + i * 4 - 1, 40 + i * 4, 1);
      Shape.smooth(c, grip, new int[] {rgb("14161e")}, (x, y) -> 0);
    }
    bevel(c, Shape.line(35, 35, 39, 39, 6), "5c6474 848ea0 b0bac8 d4dce8 ffffff", "1c2028");
    bevel(c, Shape.ellipse(21.5, 21.5, 19, 19), "4c5464 747e90 a0aabc c8d2e0 f8fcff", "1a1e28");
    Shape glass = Shape.ellipse(21.5, 21.5, 14, 14);
    Decoration.outlined(c, rgb("2c3444"), layer -> {
      int[] sky = ramp("2c68b8 3c84d8 58a4f0 84c4fc");
      for (int y = 0; y < STEP; y++) {
        for (int x = 0; x < STEP; x++) {
          if (glass.contains(x, y)) {
            int stripe = x + y;
            boolean shine = stripe > 27 && stripe < 32 || stripe > 34 && stripe < 36;
            layer.px(x, y, shine ? rgb("b8e0ff") : sky[Math.max(0, Math.min(3, 3 - (y - 8) / 7))]);
          }
        }
      }
    });
    return c;
  }

  /** The key on its way down, one picture for every pixel. */
  private static BufferedImage keycap() {
    BufferedImage sheet = new BufferedImage(STEP * (KEY_WAY + 1), STEP, BufferedImage.TYPE_INT_ARGB);
    for (int down = 0; down <= KEY_WAY; down++) {
      BufferedImage picture = keycap(down).image();
      sheet.setRGB(down * STEP, 0, STEP, STEP, picture.getRGB(0, 0, STEP, STEP, null, 0, STEP), 0, STEP);
    }
    return sheet;
  }

  /**
   * Gray key of a keyboard: a bright top with a rim, and slanted sides that get wider on their way down.
   *
   * @param down how many pixels somebody has pressed it down
   */
  private static Canvas keycap(int down) {
    Canvas c = new Canvas(STEP, STEP);
    int size = 50;
    int left = (STEP - size) / 2;
    int up = (STEP - size) / 2;
    int face = size - 12;
    int high = size - 14;
    int dark = rgb("3a383c");
    // Dark edge with stepped corners. It starts a little lower than the top.
    for (int y = 6; y < size; y++) {
      int inset = Math.max(0, Math.max(8 - y, y - size + 4));
      c.rect(left + inset, up + y, size - inset * 2, 1, dark);
    }
    // The left side is in the light, the right one in the shadow, and the front gets darker below.
    int[] sides = ramp("626066 706e74 7e7c82 8e8c92 a09ea4");
    int line = rgb("565459");
    for (int y = 2 + down; y < size - 2; y++) {
      int inset = y - down < 9 ? 6 - (y - down - 1) / 2 : Math.max(2, y - size + 6);
      for (int x = inset; x < size - inset; x++) {
        boolean front = y >= high + down && x > 6 - (y - high - down + 1) / 2 && x < size - 7 + (y - high - down + 1) / 2;
        double light = front ? 3.4 - (y - high) * .22 - down * .08 : x < size / 2 ? 3.6 - y * .025 : 1.7 - y * .02;
        c.px(left + x, up + y, Scenery.tone(sides, light));
      }
      c.px(left + inset, up + y, line);
      c.px(left + size - 1 - inset, up + y, line);
    }
    c.rect(left + 4, up + size - 3, size - 8, 1, line);
    // The two edges between the front and the sides.
    for (int y = 0; y < 9 && high + down + y < size - 2; y++) {
      int x = 6 - (y + 1) / 2;
      c.px(left + x, up + high + down + y, line);
      c.px(left + size - 1 - x, up + high + down + y, line);
    }
    // The top is bright above and gets darker below. A reflection lies across it, and it has a fine grain.
    int[] tops = ramp("a9a7ad b6b4ba c3c1c6 d0ced3 dddbe0 ebeaee ffffff");
    ArtRandom random = new ArtRandom(21);
    for (int y = 0; y < high; y++) {
      int inset = y == 0 ? 2 : y < 3 ? 1 : Math.max(0, y - high + 3);
      for (int x = inset; x < face - inset; x++) {
        double light = 4.1 - y * .062 - down * .05;
        int slope = x + y;
        light += slope > 43 && slope < 50 || slope > 52 && slope < 55 ? .8 : 0;
        double grain = random.next();
        light += grain < .035 ? -1 : grain > .975 ? 1 : 0;
        // A rim of two pixels: bright on the upper left side, dark on the lower right side.
        light = y == 0 || x == inset ? 5.2 : y == 1 || x == inset + 1 ? 4.6 : x == face - 1 - inset ? .4 : x == face - 2 - inset || y == high - 3 ? 1.3 : light;
        light = y == high - 1 || y > high - 4 && (x == inset || x == face - 1 - inset) ? 6.5 : light;
        c.px(left + 6 + x, up + down + y, Scenery.tone(tops, light));
      }
    }
    c.rect(left + 6, up + down + high - 1, 2, 1, line);
    c.rect(left + 4 + face, up + down + high - 1, 2, 1, line);
    // The letter stands exactly in the middle. It lies a little deeper, so light falls on its lower right edge.
    Canvas letter = Canvas.of(LETTER_P, Map.of('W', 0));
    int startX = left + 6 + (face - letter.width) / 2;
    int startY = up + down + (high - letter.height) / 2;
    int[] inks = ramp("141216 232126 312f35 45434a");
    for (int layer = 1; layer >= 0; layer--) {
      for (int y = 0; y < letter.height; y++) {
        for (int x = 0; x < letter.width; x++) {
          if (letter.filled(x, y)) {
            boolean upper = y == 0 || !letter.filled(x, y - 1) || x == 0 || !letter.filled(x - 1, y);
            boolean lower = y == letter.height - 1 || !letter.filled(x, y + 1) || x == letter.width - 1 || !letter.filled(x + 1, y);
            int ink = upper ? inks[0] : lower ? inks[3] : y < letter.height / 2 ? inks[1] : inks[2];
            c.px(startX + x + layer, startY + y + layer, layer == 1 ? rgb("f6f5f8") : ink);
          }
        }
      }
    }
    return c;
  }

  /** Small flag that waves a little. */
  private static Canvas flag(String colors, String language) {
    int[] tones = ramp(colors);
    Canvas c = new Canvas(22, 16);
    for (int x = 0; x < 20; x++) {
      int wave = (int) Math.round(Math.sin(x / 3.4));
      for (int y = 0; y < 12; y++) {
        int color = switch (language) {
          case "de" -> tones[y / 4];
          case "pl" -> tones[y / 6];
          case "fr" -> tones[Math.min(2, x / 7)];
          case "es" -> tones[y < 3 || y > 8 ? 0 : 1];
          case "nl" -> tones[y / 4];
          case "da", "sv" -> tones[x > 5 && x < 9 || y > 4 && y < 7 ? 1 : 0];
          case "pt" -> {
            double middle = Math.hypot(x - 9.5, y - 5.5);
            boolean band = middle < 3.2 && Math.abs(y - 5.2 - (x - 9.5) * .18) < .6;
            yield tones[band ? 3 : middle < 3.2 ? 2 : Math.abs(x - 9.5) / 8.4 + Math.abs(y - 5.5) / 5 <= 1 ? 1 : 0];
          }
          case "tr" -> {
            boolean moon = Math.hypot(x - 7, y - 5.5) < 3.7 && Math.hypot(x - 8.4, y - 5.5) >= 2.9;
            boolean star = x == 12 && y > 3 && y < 8 || y > 4 && y < 7 && x > 10 && x < 14;
            yield tones[moon || star ? 1 : 0];
          }
          default -> {
            double slant = Math.abs(Math.abs(x - 9.5) * .6 - Math.abs(y - 5.5));
            boolean cross = x > 7 && x < 12 || y > 3 && y < 8;
            yield x > 8 && x < 11 || y > 4 && y < 7 ? tones[1] : cross || slant < 1.2 ? tones[2] : tones[0];
          }
        };
        c.px(1 + x, 2 + y + wave, Palette.mix(color, Math.cos(x / 3.4) > 0 ? 0xffffff : 0, .12));
      }
    }
    c.outline(rgb("2a2119"));
    return c;
  }

  /** Small sparks that jump away from the place where two tools hit each other. */
  private static BufferedImage sparks() {
    int[] tones = ramp("fff8d0 ffd84c f08a28");
    BufferedImage sheet = new BufferedImage(TOOL * SPARK_FRAMES, TOOL, BufferedImage.TYPE_INT_ARGB);
    for (int frame = 3; frame < SPARK_FRAMES; frame++) {
      int age = frame - 3;
      for (int i = 0; i < 10; i++) {
        double angle = Math.PI * (1.02 + i * .107);
        double far = 3 + (age + .5) * (2.1 + i * 3 % 4 * .5);
        dot(sheet, frame, (int) Math.round(TOOL / 2.0 + Math.cos(angle) * far), (int) Math.round(TOOL / 2.0 - 1 + Math.sin(angle) * far + age * age * .35), age < 2 ? 2 : 1, tones[Math.min(2, age / 2 + i % 2)]);
      }
    }
    return sheet;
  }

  private static void dot(BufferedImage sheet, int frame, int x, int y, int size, int color) {
    for (int xx = x; xx < x + size; xx++) {
      for (int yy = y; yy < y + size; yy++) {
        if (xx >= 0 && xx < TOOL && yy >= 0 && yy < TOOL) {
          sheet.setRGB(frame * TOOL + xx, yy, 0xFF000000 | color);
        }
      }
    }
  }

  /** Copies the filled pixels and keeps them inside the picture they belong to. */
  private static void copy(BufferedImage sheet, BufferedImage part, int left, int top, int frame) {
    for (int y = 0; y < part.getHeight(); y++) {
      for (int x = 0; x < part.getWidth(); x++) {
        int color = part.getRGB(x, y);
        int column = left + x;
        if (color != 0 && column >= frame * TOOL && column < (frame + 1) * TOOL && top + y >= 0 && top + y < TOOL) {
          sheet.setRGB(column, top + y, color);
        }
      }
    }
  }

  /** Only the outline of the logo, with holes for the eyes. */
  static Canvas discordShape() {
    String[] rows = DISCORD.strip().split("\n");
    int half = rows[0].length();
    Canvas shape = new Canvas(half * 2, rows.length);
    for (int y = 0; y < rows.length; y++) {
      for (int x = 0; x < half; x++) {
        if (rows[y].charAt(x) == '#') {
          shape.px(x, y, 0);
          shape.px(shape.width - 1 - x, y, 0);
        }
      }
    }
    return shape;
  }

  /** The Discord logo in fine pixels, with light from above, a reflection, and shining eyes. */
  private static Canvas discord() {
    Canvas shape = discordShape();
    int width = shape.width;
    int[] tones = ramp("3038a0 434cc4 5058dc 5865f2 6c78fa 8893ff b0b8ff dce0ff");
    int[] eye = ramp("aab2ec dfe3ff ffffff");
    Canvas c = new Canvas(width + 4, shape.height + 6);
    // A dark edge, and a shadow below it.
    for (int[] way : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {0, 2}, {0, 3}, {1, 2}, {-1, 2}}) {
      c.over(recolored(shape, rgb("1e2470")), 2 + way[0], 2 + way[1]);
    }
    for (int y = 0; y < shape.height; y++) {
      for (int x = 0; x < width; x++) {
        if (!shape.filled(x, y)) {
          if (y > 15 && y < 29 && x > 10 && x < width - 11) {
            c.px(x + 2, y + 2, Scenery.tone(eye, 2.7 - (y - 17) * .14));
          }
          continue;
        }
        double light = 4.5 - y * .068;
        double shine = Math.pow((x - 15) / 11.0, 2) + Math.pow((y - 9) / 4.2, 2);
        light += shine < 1 ? (1 - shine) * 2.4 : 0;
        light += y == 0 || !shape.filled(x, y - 1) ? 2 : y == 1 || !shape.filled(x, y - 2) ? 1 : 0;
        light -= y == shape.height - 1 || !shape.filled(x, y + 1) ? 2 : 0;
        light -= x == width - 1 || !shape.filled(x + 1, y) ? 1 : 0;
        c.px(x + 2, y + 2, Scenery.tone(tones, light));
      }
    }
    return c;
  }

  private static Canvas recolored(Canvas shape, int color) {
    Canvas c = new Canvas(shape.width, shape.height);
    for (int y = 0; y < shape.height; y++) {
      for (int x = 0; x < shape.width; x++) {
        if (shape.filled(x, y)) {
          c.px(x, y, color);
        }
      }
    }
    return c;
  }
}
