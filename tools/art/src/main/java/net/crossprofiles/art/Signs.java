package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The signs of the platforms, as small as the items of Minecraft: 16 pixels with a black outline. Every pixel is drawn twice as big, so
 * a sign fills eleven pixels of the frame. There is also a gray one for a platform on which a player has no name yet.
 */
final class Signs {

  static final int SIZE = 33;
  private static final int GRID = 16;
  private static final int EMPTY = -1;
  private static final int BLACK = rgb("000000");
  private static final int WHITE = rgb("ffffff");
  private static final int SILVER = rgb("c8ccdc");

  private static final String DISCORD = """
      ...##....##...
      ..##########..
      .############.
      .############.
      ##############
      ###WW####WW###
      ###WW####WW###
      ###SS####SS###
      ##############
      ###.######.###
      .###......###.
      ..##......##..
      """;
  private static final String YOUTUBE = """
      .############.
      ##############
      #####W########
      #####WWW######
      #####WWWWW####
      #####WWWWS####
      #####WWS######
      #####S########
      ##############
      .############.
      """;
  private static final String TWITCH = """
      ..###########
      .##WWWWWWWWW#
      ###WWWWWWWWW#
      ###WWW#WW#WW#
      ###WWW#WW#WW#
      ###WWW#WW#WW#
      ###WWWWWWWWW#
      ###WWWWWWWWS#
      ###WWWWWWWS##
      ####SWWSSS##.
      #####WS####..
      .#########...
      ...###.......
      ...##........
      """;
  /** Only the white note. Its two colors are the same note, moved to both sides. */
  private static final String TIKTOK = """
      ......WWW...
      ......WWW...
      ......WWWW..
      ......WWWWWW
      ..WWW.WWWWWW
      .WWWW.WWW.WW
      WWWW..WWW...
      WWW...WWW...
      WWW...WWW...
      WWWW.WWWW...
      .WWWWWWW....
      ..WWWWW.....
      """;
  private static final String INSTAGRAM = """
      .############.
      ##############
      ###WWWWWWWW###
      ##W########W##
      ##W######W#W##
      ##W##WWWW##W##
      ##W##W##W##W##
      ##W##W##W##W##
      ##W##WWWW##W##
      ##W########W##
      ##W########W##
      ###WWWWWWWW###
      ##############
      .############.
      """;
  private static final String X = """
      WWWWW.....WW.
      WKKKWW...WW..
      .WKKKWW.WW...
      .WWKKKWWW....
      ..WWKKKW.....
      ...WWKKKW....
      ....WWKKKW...
      ...WWWWKKKW..
      ..WW..WWKKKW.
      .WW....WWKKKW
      WW......WWWWW
      """;
  private static final String SNAPCHAT = """
      .############.
      #####KKKK#####
      ####KWWWWK####
      ###KWWWWWWK###
      ###KWWWWWWK###
      ##KKWWWWWWKK##
      #KWWWWWWWWWWK#
      ##KKWWWWWWKK##
      ###KWWWWWWK###
      ##KWWWWWWWWK##
      #KWWWWWWWWWWK#
      ##KKKSWWSKKK##
      #####KKKK#####
      .############.
      """;
  private static final String KICK = """
      ####...####
      ####..#####
      ####.#####.
      #########..
      ########...
      #######....
      #######....
      ########...
      #########..
      ####.#####.
      ####..#####
      ####...####
      """;
  private static final String GITHUB = """
      ....WWWWWW....
      ..WWWWWWWWWW..
      .WWWWWWWWWWWW.
      .WKWWWWWWWWKW.
      WWKKKWWWWKKKWW
      WWKKKKKKKKKKWW
      WWKKKKKKKKKKWW
      WWKKKKKKKKKKWW
      WWKKKKKKKKKKWW
      WWWKKKKKKKKWWW
      WKKWWKKKKWWWSS
      .WKKKKKKKKWSS.
      ..WWSKKKKSSS..
      ....SKKKKS....
      """;
  private static final String STEAM = """
      ....######....
      ..#######WWW..
      .#######W###W.
      .######W#WWW#W
      #######W#WWW#W
      #######W#WWW#W
      ########W###W#
      WW#####WWWWW##
      #WWW#WWWWW####
      ##WWWWWW######
      ###W##WW######
      .##W##W######.
      ..##WW######..
      ....######....
      """;
  private static final String REDDIT = """
      ....######....
      ..#######WW#..
      .######WWWW##.
      .######W##W##.
      #######W######
      #WW#WWWWWW#WW#
      #WWWWWWWWWWWW#
      ##WWOOWWOOWW##
      ##WWOOWWOOWW##
      ##WWWWWWWWWW##
      .##WWKWWKWW##.
      .###SWKKWS###.
      ..###SSSS###..
      ....######....
      """;
  private static final String SPOTIFY = """
      ....######....
      ..##########..
      .############.
      .#KKKKKKKK###.
      #KK######KKK##
      ###########K##
      ##KKKKKKK#####
      ##K#####KKK###
      ##############
      ###KKKKKK#####
      ########KK####
      .############.
      ..##########..
      ....######....
      """;

  private Signs() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> colored = new LinkedHashMap<>();
    colored.put("discord", sign(DISCORD, "8c98ff", "5865f2", "3c48c4"));
    colored.put("youtube", sign(YOUTUBE, "ff7068", "f42028", "b40c18"));
    colored.put("twitch", sign(TWITCH, "b888ff", "9146ff", "6424c8"));
    colored.put("tiktok", note());
    colored.put("instagram", instagram());
    colored.put("x", sign(X, "ffffff", "ffffff", "ffffff"));
    colored.put("snapchat", sign(SNAPCHAT, "fffc90", "fff000", "dcc000"));
    colored.put("kick", sign(KICK, "a4ff80", "53fc18", "2cb808"));
    colored.put("spotify", sign(SPOTIFY, "78f8a0", "1ed760", "109c40"));
    colored.put("steam", sign(STEAM, "3c9ce0", "1c6cb4", "123c78"));
    colored.put("reddit", sign(REDDIT, "ff8c50", "ff4500", "c43000"));
    colored.put("github", sign(GITHUB, "ffffff", "ffffff", "ffffff"));
    Map<String, Canvas> all = new LinkedHashMap<>();
    colored.forEach((key, sign) -> {
      all.put("icon_" + key, big(sign));
      all.put("icon_" + key + "_off", big(gray(sign)));
    });
    return all;
  }

  private interface Paint {
    /** Color of a pixel, or {@link #EMPTY}. */
    int at(char letter, int x, int y, int height);
  }

  /** The main color is bright in the upper two rows and dark in the lower three, like a small plate. */
  private static Canvas sign(String art, String light, String main, String dark) {
    return paint(art, (letter, x, y, height) -> letter == '#' ? rgb(y < 2 ? light : y < height - 3 ? main : dark) : fixed(letter));
  }

  private static int fixed(char letter) {
    return switch (letter) {
      case 'W' -> WHITE;
      case 'S' -> SILVER;
      case 'K' -> BLACK;
      case 'O' -> rgb("ff4500");
      default -> EMPTY;
    };
  }

  /** From yellow at the bottom left over red to violet at the top right. */
  private static Canvas instagram() {
    int[] tones = Palette.ramp("ffd050 ffa03c ff6c34 f43c50 e02c80 b82cb0 8438d0");
    return paint(INSTAGRAM, (letter, x, y, height) -> letter == '#' ? tones[Math.min(tones.length - 1, (x + height - 1 - y) / 4)] : fixed(letter));
  }

  private static Canvas paint(String art, Paint paint) {
    String[] rows = art.strip().lines().map(String::strip).toArray(String[]::new);
    int width = rows[0].length();
    Canvas c = new Canvas(GRID, GRID);
    int left = (GRID - width) / 2;
    int top = (GRID - rows.length) / 2;
    for (int y = 0; y < rows.length; y++) {
      for (int x = 0; x < rows[y].length(); x++) {
        int color = paint.at(rows[y].charAt(x), x, y, rows.length);
        if (color != EMPTY) {
          c.px(left + x, top + y, color);
        }
      }
    }
    c.outline(BLACK);
    return c;
  }

  private static Canvas note() {
    String[] rows = TIKTOK.strip().lines().map(String::strip).toArray(String[]::new);
    Canvas c = new Canvas(GRID, GRID);
    for (int[] layer : new int[][] {{1, rgb("25f4ee")}, {3, rgb("fe2c55")}, {2, WHITE}}) {
      for (int y = 0; y < rows.length; y++) {
        for (int x = 0; x < rows[y].length(); x++) {
          if (rows[y].charAt(x) == 'W') {
            c.px(layer[0] + x, layer[0] + y, layer[1]);
          }
        }
      }
    }
    c.outline(BLACK);
    return c;
  }

  private static Canvas gray(Canvas sign) {
    Canvas c = new Canvas(GRID, GRID);
    for (int y = 0; y < GRID; y++) {
      for (int x = 0; x < GRID; x++) {
        if (sign.filled(x, y)) {
          int color = sign.color(x, y);
          int bright = ((color >> 16 & 0xFF) * 3 + (color >> 8 & 0xFF) * 5 + (color & 0xFF) * 2) / 10;
          int tone = bright < 4 ? 0 : 0x38 + bright * 0x60 / 0xFF;
          c.px(x, y, tone << 16 | tone << 8 | Math.min(0xFF, tone + tone / 8));
        }
      }
    }
    return c;
  }

  private static Canvas big(Canvas sign) {
    Canvas c = new Canvas(SIZE, SIZE);
    for (int y = 0; y < GRID; y++) {
      for (int x = 0; x < GRID; x++) {
        if (sign.filled(x, y)) {
          c.rect(x * 2, y * 2, 2, 2, sign.color(x, y));
        }
      }
    }
    return c.centered();
  }
}
