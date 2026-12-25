package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Frames around the boxes of the website, the moving tools of the team, and the logo of Discord. */
final class SiteParts {

  private static final int CORNER = 16;
  private static final int FRAME = CORNER * 2 + 4;
  /** The pictures of the tools have room for paint and sparks that fly around. */
  private static final int TOOL = 36;
  private static final int AROUND = 6;
  private static final int PAINT_FRAMES = 18;
  private static final int SPARK_FRAMES = 8;

  private static final String DISCORD = """
      ......##......##......
      ...################...
      ...################...
      ..##################..
      ..##################..
      .####################.
      .####################.
      .#####..######..#####.
      ######...####...######
      #####....####....#####
      ######...####...######
      #######.######.#######
      ######################
      ######################
      .#####.########.#####.
      ..#####........#####..
      ....##..........##....
      """;

  private SiteParts() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    // Five tones of a beam from dark to light, and four or five of the ornaments on its corners.
    all.put("frame-default-gray", frame("1e2433 465470 6c7c9c 94a6c4 ccd8ec", Corner.PLATE, "3c78b8 6cb0e8 b4e0ff ffffff"));
    all.put("frame-stone", frame("1f2326 454d53 687278 8c979c b8c0c2", Corner.MOSS, "284c22 3e6c2c 5e8e3a 8ab452 b8d678"));
    all.put("frame-honey-oak", frame("321806 6c380e 9c5c1c c8842c f0b45c", Corner.PLATE, "c0700c f0a820 ffd45c fff4c0"));
    all.put("frame-cherry-blossom", frame("34101e 742a40 a04864 c86c88 eca0b4", Corner.BLOSSOM, "a83464 f088ac fcb8cc fff0f4"));
    all.put("frame-starry-sky", frame("0e1036 2a3078 444ea4 6874cc a0acf4", Corner.STAR, "8c5410 f0a828 ffd850 fff4b8"));
    all.put("frame-mossy-forest", frame("24140a 54361a 7c542a a87840 d4a868", Corner.MOSS, "184818 286c22 46902c 70b83c a8dc60"));

    all.put("paint", paint());
    all.put("sparks", sparks());
    all.put("discord", discord().image());
    return all;
  }

  // --- frames ---

  /** What sits on the corners of a frame. */
  private enum Corner {
    PLATE, MOSS, BLOSSOM, STAR
  }

  /** Frame that is cut into nine parts: four corners with an ornament, and beams that stretch between them. */
  private static BufferedImage frame(String beam, Corner corner, String ornament) {
    int[] tones = ramp(beam);
    int[] top = {0, 4, 3, 3, 2, 2, 1, 0};
    int[] bottom = {0, 3, 2, 2, 1, 1, 1, 0};
    Canvas c = new Canvas(FRAME, FRAME);
    for (int i = 0; i < top.length; i++) {
      c.rect(6, 3 + i, FRAME - 12, 1, tones[top[i]]);
      c.rect(3 + i, 6, 1, FRAME - 12, tones[top[i]]);
      c.rect(6, FRAME - 11 + i, FRAME - 12, 1, tones[bottom[i]]);
      c.rect(FRAME - 11 + i, 6, 1, FRAME - 12, tones[bottom[i]]);
    }
    int[] light = ramp(ornament);
    int far = FRAME - CORNER;
    for (int[] at : new int[][] {{0, 0}, {far, 0}, {0, far}, {far, far}}) {
      // An own small canvas, so nothing of a corner gets onto the beams that stretch.
      Canvas part = new Canvas(CORNER, CORNER);
      corner(part, corner, tones, light, at[0] * 31L + at[1] + 5);
      c.over(part, at[0], at[1]);
    }
    return ReadmePictures.scaled(c.image(), 2);
  }

  private static void corner(Canvas c, Corner corner, int[] tones, int[] light, long seed) {
    // A block that holds the two beams together.
    c.notched(0, 0, CORNER, CORNER, 2, tones[0]);
    for (int dy = 1; dy < CORNER - 1; dy++) {
      for (int dx = 1; dx < CORNER - 1; dx++) {
        if (dx + dy > 2 && CORNER * 2 - 2 - dx - dy > 2 && Math.abs(dx - dy) < CORNER - 3) {
          double shade = 3.6 - (dx + dy) * .16 + (dx == 1 || dy == 1 ? 1 : 0) - (dx == CORNER - 2 || dy == CORNER - 2 ? .9 : 0);
          c.px(dx, dy, tones[Math.max(1, Math.min(4, (int) shade))]);
        }
      }
    }
    double cx = (CORNER - 1) / 2.0;
    double cy = cx;
    switch (corner) {
      case PLATE -> {
        Shape.fill(c, Shape.ellipse(cx, cy, 4.6, 4.6), new int[] {tones[0]}, (xx, yy) -> 0);
        Shape.fill(c, Shape.ellipse(cx, cy, 3.6, 3.6), light, (xx, yy) -> 2.1 - (xx - cx + yy - cy) * .34);
        c.rect((int) cx - 1, (int) cy - 1, 2, 1, rgb("ffffff"));
      }
      case MOSS -> {
        ArtRandom random = new ArtRandom(seed);
        Plants.foliage(c, random, light, 1.1, Plants.blob(6, 5, 6, 5), Plants.blob(10, 10, 5, 4), Plants.blob(4, 10, 4, 4));
      }
      case BLOSSOM -> {
        for (int petal = 0; petal < 5; petal++) {
          double angle = petal * Math.TAU / 5 - Math.PI / 2;
          double px = cx + Math.cos(angle) * 4;
          double py = cy + Math.sin(angle) * 4;
          Decoration.outlined(c, light[0], layer -> Shape.fill(layer, Shape.ellipse(px, py, 3, 3), new int[] {light[1], light[2], light[3]}, (xx, yy) -> 1.7 - (xx - px + yy - py) * .2));
        }
        Shape.fill(c, Shape.ellipse(cx, cy, 1.8, 1.8), ramp("f0a030 ffdc60"), (xx, yy) -> 1.2);
      }
      case STAR -> {
        Shape star = (xx, yy) -> Math.pow(Math.abs(xx - cx) / 7.6, .62) + Math.pow(Math.abs(yy - cy) / 7.6, .62) <= 1 || Math.hypot(xx - cx, yy - cy) < 3.4;
        Decoration.outlined(c, light[0], layer -> Shape.fill(layer, star, new int[] {light[1], light[2], light[3]}, (xx, yy) -> 1.7 - (xx - cx + yy - cy) * .22));
        c.rect((int) cx - 1, (int) cy - 1, 2, 2, rgb("ffffff"));
      }
    }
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

  /** The Discord logo in pixels, with a bright upper and a dark lower edge. */
  private static Canvas discord() {
    Canvas shape = Canvas.of(DISCORD, Map.of('#', 0));
    Canvas c = new Canvas(shape.width + 2, shape.height + 3);
    int[] tones = ramp("2c3494 4752d0 5865f2 7f8aff a9b2ff");
    c.stamp(DISCORD, Map.of('#', tones[0]), 1, 2);
    c.outline(tones[0]);
    for (int y = 0; y < shape.height; y++) {
      for (int x = 0; x < shape.width; x++) {
        if (shape.filled(x, y)) {
          boolean above = y > 0 && shape.filled(x, y - 1);
          boolean below = y < shape.height - 1 && shape.filled(x, y + 1);
          c.px(x + 1, y + 1, tones[!above ? 4 : !below ? 1 : y < 5 ? 3 : 2]);
        }
      }
    }
    // The eyes are white, so the face can be seen on every background.
    for (int y = 6; y < 12; y++) {
      for (int x = 5; x < 17; x++) {
        if (!shape.filled(x, y)) {
          c.px(x + 1, y + 1, rgb("ffffff"));
        }
      }
    }
    return c;
  }
}
