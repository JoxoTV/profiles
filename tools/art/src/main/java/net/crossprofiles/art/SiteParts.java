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

  /** The letter A as it looks in the font of the website. */
  private static final String LETTER = """
      ....WWWWWW....
      ....WWWWWW....
      ..WWWWWWWWWW..
      ..WWWWWWWWWW..
      ..WWWW..WWWW..
      ..WWWW..WWWW..
      ..WWWW..WWWW..
      ..WWWWWWWWWW..
      ..WWWWWWWWWW..
      ..WWWW..WWWW..
      ..WWWW..WWWW..
      ..WWWW..WWWW..
      ..WWWW..WWWW..
      """;

  private SiteParts() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("paint", paint());
    all.put("sparks", sparks());
    all.put("discord", discord().image());
    all.put("icon-github", icon(GITHUB, "b8bcc8 e8eaf0 ffffff").image());
    all.put("icon-font", icon(LETTER, "d8901c ffc83c ffe88c").image());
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

  /** Part of a puzzle, as a picture for addons. */
  private static Canvas puzzle() {
    Canvas c = new Canvas(48, 48);
    Shape part = Shape.roundBox(6, 14, 34, 42, 2).and(Shape.ellipse(20, 11, 6, 6)).and(Shape.ellipse(37, 28, 6, 6)).without(Shape.ellipse(6, 28, 5, 5)).without(Shape.ellipse(20, 42, 5, 5));
    Decoration.outlined(c, rgb("0e2c14"), layer -> Shape.fill(layer, part, ramp("1f6c30 2f9444 46b85c 74dc80 b4f8b0"), (x, y) -> 3.4 - (x + y - 24) * .055));
    Decoration.sparkle(c, 12, 19, 2, rgb("ffffff"), rgb("dcffd8"));
    return c;
  }

  /** Magnifying glass that has found a P. */
  private static Canvas search() {
    Canvas c = new Canvas(48, 48);
    Decoration.outlined(c, rgb("2c1608"), layer -> Shape.fill(layer, Shape.line(29, 29, 42, 42, 7), ramp("6a3a14 94581f c48434 ecb860"), (x, y) -> 1.7 + (x - y) * .3));
    Shape glass = Shape.ellipse(19, 19, 15, 15);
    Decoration.outlined(c, rgb("20283c"), layer -> Shape.fill(layer, glass, ramp("5c6c94 8c9cc0 bccae0 eef4ff"), (x, y) -> 2.4 - (x + y - 38) * .06));
    Shape.fill(c, Shape.ellipse(19, 19, 11, 11), ramp("3c78c0 5c9ce0 8cc4f8 c8e8ff"), (x, y) -> 1.9 - (x + y - 38) * .06);
    c.rect(15, 12, 3, 14, rgb("ffffff"));
    c.rect(18, 12, 5, 3, rgb("ffffff"));
    c.rect(18, 18, 5, 3, rgb("ffffff"));
    c.rect(22, 14, 3, 5, rgb("ffffff"));
    c.rect(11, 14, 2, 5, rgb("ffffff"));
    return c;
  }

  /** The key that opens the profile. */
  private static Canvas keycap() {
    Canvas c = new Canvas(48, 48);
    Decoration.outlined(c, rgb("16181f"), layer -> Shape.fill(layer, Shape.roundBox(4, 6, 43, 44, 5), ramp("4a4e5c 6a6f80 8a90a4"), (x, y) -> y > 38 ? .4 : 1.4 - (x - 24) * .03));
    Shape.fill(c, Shape.roundBox(8, 7, 39, 36, 4), ramp("b4bac8 d4d8e4 f0f2f8 ffffff"), (x, y) -> 2.8 - (y - 7) * .06 - (x - 24) * .02);
    int ink = rgb("2a2e3c");
    c.rect(18, 13, 4, 18, ink);
    c.rect(22, 13, 7, 4, ink);
    c.rect(22, 21, 7, 4, ink);
    c.rect(28, 15, 4, 8, ink);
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
