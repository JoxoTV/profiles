package net.crossprofiles.art;

import static java.util.Map.entry;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Rank signs in the same pixel grid and with the same kind of materials as the frames. A sign has a dark outline,
 * a bright rim with stepped corners, and a textured face with bold letters. Both ends are darker and carry two rivets.
 */
final class RankSigns {

  private static final int WIDTH = 74;
  private static final int HEIGHT = 15;
  /** Width of the dark ends. */
  private static final int END = 4;

  private enum Texture {
    WOOD, PLATE, SPARKLE, STARS
  }

  /** Rim tones: shade, base, light. Face tones: dark, shade, base, light. */
  private record Sign(String text, int[] rim, int[] face, int letters, Texture texture) {
  }

  private static final Map<String, Sign> SIGNS = new LinkedHashMap<>();

  static {
    sign("founder", "FOUNDER", "b4741c f0b63c ffe590", "5c1220 8e1f2c b8303a d4504c", "fff2cc", Texture.SPARKLE);
    sign("mod", "MOD", "7f9cc4 bcd2ee f0f7ff", "152a5e 214488 2f62b8 4c86da", "f4faff", Texture.PLATE);
    sign("team", "TEAM", "d07c74 ffb4a6 ffe6dc", "7c1e28 d24850 f66c6a ff9c92", "fffaf2", Texture.PLATE);
    sign("legend", "LEGEND", "9a5cc8 d8a0f0 fae0ff", "2c1250 481f7c 6a30a8 8c4ccc", "fdeeff", Texture.STARS);
    sign("vipplus", "VIP+", "c06a1c f6ae4a ffe6a0", "7c2c0c b04c14 d8701e f0943a", "fff6dc", Texture.SPARKLE);
    sign("vip", "VIP", "4e9c4c 9cd884 dcf8bc", "0f3c26 1c5e36 2c8248 48a45c", "f2ffe8", Texture.PLATE);
    sign("member", "MEMBER", "a07c50 d8b888 f6e4c0", "3e2414 5e3a20 805230 9c6a40", "fff4de", Texture.WOOD);
  }

  /** Letters with two pixel wide stems, seven rows each. */
  private static final Map<Character, String> FONT = Map.ofEntries(
      entry('A', ".####.|##..##|##..##|######|##..##|##..##|##..##"),
      entry('B', "#####.|##..##|##..##|#####.|##..##|##..##|#####."),
      entry('D', "#####.|##..##|##..##|##..##|##..##|##..##|#####."),
      entry('E', "######|##....|##....|#####.|##....|##....|######"),
      entry('F', "######|##....|##....|#####.|##....|##....|##...."),
      entry('G', ".#####|##....|##....|##.###|##..##|##..##|.#####"),
      entry('I', "####|.##.|.##.|.##.|.##.|.##.|####"),
      entry('L', "##....|##....|##....|##....|##....|##....|######"),
      entry('M', "##...##|###.###|#######|##.#.##|##...##|##...##|##...##"),
      entry('N', "##..##|###.##|######|##.###|##..##|##..##|##..##"),
      entry('O', ".####.|##..##|##..##|##..##|##..##|##..##|.####."),
      entry('P', "#####.|##..##|##..##|#####.|##....|##....|##...."),
      entry('R', "#####.|##..##|##..##|#####.|####..|##.##.|##..##"),
      entry('S', ".#####|##....|##....|.####.|....##|....##|#####."),
      entry('T', "######|..##..|..##..|..##..|..##..|..##..|..##.."),
      entry('U', "##..##|##..##|##..##|##..##|##..##|##..##|.####."),
      entry('V', "##..##|##..##|##..##|##..##|##..##|.####.|..##.."),
      entry('+', "......|..##..|..##..|######|..##..|..##..|......")
  );

  private RankSigns() {
  }

  private static void sign(String id, String text, String rim, String face, String letters, Texture texture) {
    SIGNS.put(id, new Sign(text, ramp(rim), ramp(face), rgb(letters), texture));
  }

  /** Designer is a badge in the game. On the website, designers belong to the team, so they get a sign, too. */
  static Canvas designer() {
    return draw("designer", new Sign("DESIGNER", ramp("3f8f8c 8ce0d4 dcfff6"), ramp("0c3a40 14585c 1f7f80 38a8a4"), rgb("f0fffb"), Texture.SPARKLE));
  }

  /** All signs, from the highest to the lowest rank. */
  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    SIGNS.forEach((id, sign) -> all.put(id, draw(id, sign)));
    return all;
  }

  private static Canvas draw(String id, Sign sign) {
    int[] rim = sign.rim;
    int[] face = sign.face;
    int inner = textWidth(sign.text) + 2 * (END + 2);
    int width = inner + 4;
    int left = (WIDTH - width) / 2;
    Canvas c = new Canvas(WIDTH, HEIGHT);
    c.notched(left, 0, width, HEIGHT, 2, third(face[0]));
    c.notched(left + 1, 1, width - 2, HEIGHT - 2, 2, rim[1]);
    c.rect(left + 3, 1, width - 6, 1, rim[2]);
    c.rect(left + 1, 3, 1, 5, rim[2]);
    c.rect(left + 3, HEIGHT - 2, width - 6, 1, rim[0]);
    c.rect(left + width - 2, 7, 1, 5, rim[0]);

    int x = left + 2;
    int y = 2;
    int h = HEIGHT - 4;
    // The face corners stay on the rim, so the steps of the sign are visible.
    c.lock(x, y, 1, 1);
    c.lock(x + inner - 1, y, 1, 1);
    c.lock(x, y + h - 1, 1, 1);
    c.lock(x + inner - 1, y + h - 1, 1, 1);
    c.rect(x, y, inner, h, face[2]);
    texture(c, new ArtRandom(ArtRandom.seed(id)), sign.texture, x, y, inner, h, face);
    c.rect(x, y, inner, 1, face[3]);
    c.rect(x, y + h - 2, inner, 2, face[1]);
    for (int end : new int[] {x, x + inner - END}) {
      c.rect(end, y, END, h, face[1]);
      c.rect(end, y, END, 1, face[2]);
      c.rect(end, y + h - 2, END, 2, face[0]);
      for (int rivet : new int[] {y + 2, y + h - 5}) {
        c.rect(end + 1, rivet, 2, 2, face[0]);
        c.px(end + 1, rivet, rim[1]);
      }
    }
    write(c, sign.text, x + END + 3, y + 3, face[0]);
    write(c, sign.text, x + END + 2, y + 2, sign.letters);
    return c;
  }

  /** A few flat specks, like the grain and the stars in the frames. */
  private static void texture(Canvas c, ArtRandom random, Texture texture, int x, int y, int w, int h, int[] face) {
    switch (texture) {
      case WOOD -> {
        c.rect(x, y + 3, w, 1, face[1]);
        c.rect(x, y + 7, w, 1, face[1]);
        int[] rows = {1, 2, 5, 6};
        for (int i = 0; i < w / 7; i++) {
          int gx = x + random.below(w - 5);
          int gy = y + rows[random.below(rows.length)];
          int length = random.between(3, 6);
          c.rect(gx, gy, length, 1, random.chance(.4) ? face[3] : face[1]);
        }
      }
      case PLATE -> {
        for (int stripe = -h; stripe < w; stripe += 9) {
          for (int row = 1; row < h - 2; row++) {
            for (int dx = stripe + row; dx < stripe + row + 2; dx++) {
              if (dx >= 0 && dx < w) {
                c.px(x + dx, y + h - 2 - row, face[3]);
              }
            }
          }
        }
      }
      default -> {
        for (int i = 0; i < w / 5; i++) {
          int sx = x + i * 5 + random.below(4);
          int sy = y + random.between(1, h - 3);
          c.px(sx, sy, face[3]);
          if (texture == Texture.STARS && i % 2 == 1) {
            int[][] around = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] step : around) {
              int px = sx + step[0];
              int py = sy + step[1];
              if (px >= x && px < x + w && py > y && py < y + h - 2) {
                c.px(px, py, face[3]);
              }
            }
          }
        }
      }
    }
  }

  private static void write(Canvas c, String text, int x, int y, int color) {
    for (char letter : text.toCharArray()) {
      String[] rows = FONT.get(letter).split("\\|");
      for (int row = 0; row < rows.length; row++) {
        for (int dx = 0; dx < rows[row].length(); dx++) {
          if (rows[row].charAt(dx) == '#') {
            c.px(x + dx, y + row, color);
          }
        }
      }
      x += rows[0].length() + 1;
    }
  }

  private static int textWidth(String text) {
    int width = -1;
    for (char letter : text.toCharArray()) {
      width += FONT.get(letter).indexOf('|') + 1;
    }
    return width;
  }

  private static int third(int color) {
    return (color >> 16 & 0xFF) / 3 << 16 | (color >> 8 & 0xFF) / 3 << 8 | (color & 0xFF) / 3;
  }
}
