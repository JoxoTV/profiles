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
      WWWWWWWWW..
      WWWWWWWWWW.
      WWWWWWWWWWW
      WWWW...WWWW
      WWWW....WWW
      WWWW....WWW
      WWWW...WWWW
      WWWWWWWWWWW
      WWWWWWWWWW.
      WWWWWWWWW..
      WWWW.......
      WWWW.......
      WWWW.......
      WWWW.......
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
    all.put("step-3", keycap().image());
    all.put("flag-de", flag("202020 dc2c2c ffcc28", "de").image());
    all.put("flag-en", flag("24408c d42c3c ffffff", "en").image());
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

  /** Four parts of a puzzle in four colors. The last one is just being added. */
  private static Canvas puzzle() {
    Canvas c = new Canvas(STEP, STEP);
    Shape right = Shape.ellipse(29, 21, 4.6, 4.6).and(Shape.roundBox(24, 19, 28, 23, 0));
    Shape down = Shape.ellipse(38, 33, 4.6, 4.6).and(Shape.roundBox(36, 28, 40, 33, 0));
    Shape left = Shape.ellipse(24, 42, 4.6, 4.6).and(Shape.roundBox(25, 40, 29, 44, 0));
    Shape up = Shape.ellipse(15, 28, 4.6, 4.6).and(Shape.roundBox(13, 29, 17, 34, 0));
    Shape green = Shape.roundBox(4, 11, 25, 31, 2).and(right).without(grown(15, 28));
    Shape yellow = Shape.roundBox(4, 33, 26, 53, 2).and(up).without(grown(24, 42));
    Shape red = Shape.roundBox(28, 33, 49, 53, 2).and(left).without(grown(38, 33));
    // The blue part comes from the upper right.
    Shape blue = Shape.roundBox(28, 11, 49, 31, 2).and(down).without(grown(29, 21));
    bevel(c, yellow, "9c6408 d89418 f8bc34 ffd868 fff4b8", "3c2404");
    bevel(c, red, "7c1c24 b83038 e05050 f47c74 ffc0b0", "340c10");
    bevel(c, green, "1c6028 2c8c38 48b850 78dc78 c4fcb8", "0c2c10");
    bevel(c, (x, y) -> blue.contains(x - 4, y + 7), "1c3c8c 2c5cc0 4884ec 78acfc c4e0ff", "0c1c44");
    for (int[] shine : new int[][] {{8, 15, 0xe4ffdc}, {8, 37, 0xfffbe0}, {31, 46, 0xffe0d8}, {43, 8, 0xe8f4ff}}) {
      c.rect(shine[0], shine[1], 5, 2, shine[2]);
      c.rect(shine[0], shine[1] + 2, 2, 3, shine[2]);
    }
    return c;
  }

  /** Room for the round end of the part next to it. */
  private static Shape grown(double x, double y) {
    return Shape.ellipse(x, y, 5.6, 5.6);
  }

  /** Magnifying glass of steel. It has found the P of Profiles. */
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
    c.stamp(LETTER_P, Map.of('W', rgb("1c3c74")), 17, 16);
    c.stamp(LETTER_P, Map.of('W', rgb("ffffff")), 16, 15);
    return c;
  }

  /** The key that opens the profile, as it looks on a keyboard for games: a high cap that shines from below. */
  private static Canvas keycap() {
    Canvas c = new Canvas(STEP, STEP);
    Shape cap = (x, y) -> {
      // The cap gets wider on its way down.
      double wide = 20.5 + Math.max(0, y - 6) * .12;
      return y >= 4 && y <= 49 && Math.abs(x - 27.5) <= wide - Math.max(0, 7 - y) - Math.max(0, y - 47);
    };
    // Light in all colors that comes out below the key.
    int[] light = ramp("ff5c8c ff9c4c ffe05c 6ce47c 4cc8fc 8c7cfc e06cf0");
    for (int x = 3; x < 53; x++) {
      int color = Palette.mix(light[(x - 3) / 8 % 7], light[((x - 3) / 8 + 1) % 7], (x - 3) % 8 / 8.0);
      c.rect(x, 48, 1, x < 5 || x > 50 ? 3 : 5, color);
      if (x > 5 && x < 50) {
        c.px(x, 53, Palette.mix(color, 0xffffff, .55));
      }
    }
    Decoration.outlined(c, rgb("0a0c14"), layer -> Shape.smooth(layer, cap, ramp("1c202c 2a3040 3a4256 4e586e 6a768e"), (x, y) -> y > 42 ? 1.2 : x < 11 ? 3.2 : x > 44 ? .8 : 2.3));
    Decoration.outlined(c, rgb("232838"), layer -> bevel(layer, Shape.roundBox(10, 5, 45, 41, 4), "56627c 66728c 78859f 94a2bc d4e0f4", "232838"));
    // The middle is a little hollow, so a finger does not slip.
    Shape hollow = Shape.roundBox(14, 9, 41, 37, 6);
    Shape.smooth(c, hollow, ramp("66728c 6e7a95 8491ab a4b2cc"), (x, y) -> !hollow.contains(x - 1, y - 1) ? -1 : !hollow.contains(x + 1, y + 1) ? 3.4 : y > 30 ? 1.6 : 1);
    c.stamp(LETTER_P, Map.of('W', rgb("2c3448")), 23, 18);
    c.stamp(LETTER_P, Map.of('W', rgb("ffffff")), 22, 16);
    return c;
  }

  /** Small flag that waves a little. */
  private static Canvas flag(String colors, String language) {
    int[] tones = ramp(colors);
    Canvas c = new Canvas(22, 16);
    for (int x = 0; x < 20; x++) {
      int wave = (int) Math.round(Math.sin(x / 3.4));
      for (int y = 0; y < 12; y++) {
        int color;
        if (language.equals("de")) {
          color = tones[y / 4];
        } else {
          double slant = Math.abs(Math.abs(x - 9.5) * .6 - Math.abs(y - 5.5));
          boolean cross = x > 7 && x < 12 || y > 3 && y < 8;
          color = x > 8 && x < 11 || y > 4 && y < 7 ? tones[1] : cross || slant < 1.2 ? tones[2] : tones[0];
        }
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

  /** The Discord logo in fine pixels, with light from above, a reflection, and shining eyes. */
  private static Canvas discord() {
    String[] rows = DISCORD.strip().split("\n");
    int half = rows[0].length();
    int width = half * 2;
    Canvas shape = new Canvas(width, rows.length);
    for (int y = 0; y < rows.length; y++) {
      for (int x = 0; x < half; x++) {
        if (rows[y].charAt(x) == '#') {
          shape.px(x, y, 0);
          shape.px(width - 1 - x, y, 0);
        }
      }
    }
    int[] tones = ramp("3038a0 434cc4 5058dc 5865f2 6c78fa 8893ff b0b8ff dce0ff");
    int[] eye = ramp("aab2ec dfe3ff ffffff");
    Canvas c = new Canvas(width + 4, rows.length + 6);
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
