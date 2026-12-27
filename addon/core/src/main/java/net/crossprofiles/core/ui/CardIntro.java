package net.crossprofiles.core.ui;

/**
 * The first seconds of a card: the world around it gets dark, its frame comes in one of six ways, and then everything on it
 * finds its place and turns into the usual card. Nothing here changes the card itself, so it can end at any time.
 */
final class CardIntro {

  /** While the card is still on its way from the server, the intro stays at this point. */
  static final float WAITS_AT = 0.1F;
  /** When the frame is complete, and when the first thing on it shows up. */
  private static final float BUILT = 0.56F;
  private static final float CONTENT = 0.46F;
  private static final float STEP = 0.055F;
  private static final float LENGTH = 0.2F;
  private static final int PIXELS_WIDE = 450;
  private static final int PIXELS_HIGH = 295;
  private static final int CELL = 25;
  /** One leaf in the picture of the book. */
  private static final int LEAF_WIDE = 150;
  private static final int LEAF_HIGH = 196;
  private static final float LEFT = -GuiSlots.FRAME_ROOM;
  private static final float TOP = -GuiSlots.FRAME_ROOM;
  private static final float MIDDLE_X = GuiSlots.CANVAS_W / 2.0F;
  private static final float MIDDLE_Y = GuiSlots.CANVAS_H / 2.0F;
  /** Outer edge of the panel, where lights run around it. */
  private static final float[] EDGE = {40, 21, 358, 238};
  private static final int WHITE = 0xFFFFFFFF;

  private final Painter p;
  private float t;
  private long time;
  private String style = "";
  private ProfilePalette.Theme theme;

  CardIntro(Painter painter) {
    this.p = painter;
  }

  /** Slow at the end. */
  private static float out(float part) {
    float left = 1.0F - Math.max(0.0F, Math.min(1.0F, part));
    return 1.0F - left * left * left;
  }

  /** Goes a little too far and comes back. */
  private static float bounce(float part) {
    float place = Math.max(0.0F, Math.min(1.0F, part)) - 1.0F;
    return 1.0F + place * place * (2.7F * place + 1.7F);
  }

  private static float part(float t, float from, float to) {
    return Math.max(0.0F, Math.min(1.0F, (t - from) / (to - from)));
  }

  /** The same number between 0 and 1 for the same thing, every time. */
  private static float chance(int i) {
    int mixed = i * 0x9E3779B9;
    mixed ^= mixed >>> 15;
    return (mixed * 0x85EBCA6B >>> 8) / (float) 0xFFFFFF;
  }

  private static int alpha(int color, float solid) {
    return Math.round(255 * Math.max(0.0F, Math.min(1.0F, solid))) << 24 | color & 0xFFFFFF;
  }

  /**
   * Draws the landscape and the frame.
   *
   * @param t how much of the intro is over, from 0 to 1
   * @param scenery draws the landscape
   * @param file picture of the frame
   */
  void frame(String chosen, float t, long now, ProfilePalette.Theme colors, Runnable scenery, String file) {
    this.t = t;
    this.time = now;
    this.style = chosen;
    this.theme = colors;
    if (t >= BUILT) {
      scenery.run();
      this.whole(file, 0, 0, 1.0F, 1.0F);
      return;
    }
    float built = part(t, WAITS_AT, BUILT);
    if (built > 0.0F) {
      switch (chosen) {
        case "classic" -> this.classic(built, scenery, file);
        case "portal" -> this.portal(built, scenery, file);
        case "magic" -> this.magic(built, scenery, file);
        case "book" -> this.book(built, scenery, file);
        case "dimension" -> this.dimension(built, scenery, file);
        default -> this.pixels(built, scenery, file);
      }
      this.p.drift(0, 0, 1);
    }
  }

  /** Moves and fades the next thing on the card. Number 0 comes first. */
  void place(int number) {
    float shown = part(this.t, CONTENT + number * STEP, CONTENT + number * STEP + LENGTH);
    boolean side = number % 2 == 1;
    this.p.drift(side ? (1 - out(shown)) * (number % 4 == 1 ? -14 : 14) : 0, side ? 0 : (1 - bounce(shown)) * -12, out(shown));
  }

  void done() {
    this.p.drift(0, 0, 1);
  }

  /** Sparks above everything. */
  void sparkle() {
    float gather = part(this.t, 0.0F, WAITS_AT * 0.7F) * (1 - part(this.t, WAITS_AT + 0.02F, WAITS_AT + 0.3F));
    int[] colors = this.colors();
    if (gather > 0) {
      // Small lights come together before anything else happens. They keep circling while the card is on its way.
      for (int i = 0; i < 56; i++) {
        double turn = i * 2.4 + this.time / 520.0;
        double far = 26 + 170 * (1 - gather) + chance(i) * 34 + Math.sin(this.time / 300.0 + i) * 4;
        this.p.rect(MIDDLE_X + (float) (Math.cos(turn) * far * 1.4), MIDDLE_Y + (float) (Math.sin(turn) * far * 0.85), 1 + i % 2, 1 + i % 2, alpha(colors[i % colors.length], gather * (0.5F + 0.5F * chance(i + 99))));
      }
    }
    float glitter = part(this.t, BUILT - 0.06F, 1.0F);
    if (glitter > 0 && glitter < 1) {
      // A light runs once around the finished frame.
      for (int i = 0; i < 40; i++) {
        float[] at = this.around(glitter * 1.15F - i * 0.006F);
        if (glitter * 1.15F - i * 0.006F > 0 && glitter * 1.15F - i * 0.006F < 1) {
          this.p.rect(at[0] - 1, at[1] - 1, i < 4 ? 3 : 2, i < 4 ? 3 : 2, alpha(i < 5 ? 0xFFFFFF : colors[i % colors.length], 1 - i / 40.0F));
        }
      }
      for (int i = 0; i < 44; i++) {
        float own = part(glitter, chance(i) * 0.45F, chance(i) * 0.45F + 0.55F);
        if (own > 0 && own < 1) {
          float[] at = this.around(chance(i + 7));
          float up = own * 26 * (0.4F + chance(i + 31));
          this.p.rect(at[0] + (chance(i + 3) - 0.5F) * 30 * own, at[1] - up, 1 + i % 2, 1 + i % 2, alpha(colors[i % colors.length], 1 - own));
        }
      }
    }
  }

  private int[] colors() {
    return switch (this.style) {
      case "portal" -> new int[] {0xB060FF, 0xE0A0FF, 0x7030D0, 0xFFFFFF};
      case "magic" -> new int[] {0xFFE07A, 0xFF9CD8, 0x90E0FF, 0xFFFFFF};
      case "book" -> new int[] {0xF0D8A0, 0xD8A860, 0xFFFFFF};
      case "dimension" -> new int[] {0x40F0FF, 0xFF50A0, 0xFFFFFF};
      default -> new int[] {this.theme.button().light() & 0xFFFFFF, this.theme.cardRim() & 0xFFFFFF, 0xFFE07A, 0xFFFFFF};
    };
  }

  /** Point on the edge of the panel, from 0 to 1 clockwise. */
  private float[] around(float place) {
    float way = (place - (float) Math.floor(place)) * 2 * (EDGE[2] + EDGE[3]);
    if (way < EDGE[2]) {
      return new float[] {EDGE[0] + way, EDGE[1]};
    }
    way -= EDGE[2];
    if (way < EDGE[3]) {
      return new float[] {EDGE[0] + EDGE[2], EDGE[1] + way};
    }
    way -= EDGE[3];
    if (way < EDGE[2]) {
      return new float[] {EDGE[0] + EDGE[2] - way, EDGE[1] + EDGE[3]};
    }
    return new float[] {EDGE[0], EDGE[1] + EDGE[3] - (way - EDGE[2])};
  }

  // --- parts of the frame ---

  private void whole(String file, float x, float y, float scale, float solid) {
    this.piece(file, 0, 0, PIXELS_WIDE, PIXELS_HIGH, MIDDLE_X + (LEFT - MIDDLE_X) * scale + x, MIDDLE_Y + (TOP - MIDDLE_Y) * scale + y, PIXELS_WIDE * scale, PIXELS_HIGH * scale, alpha(0xFFFFFF, solid));
  }

  private void piece(String file, int left, int top, int wide, int high, float x, float y, float width, float height, int color) {
    this.piece(file, PIXELS_WIDE, PIXELS_HIGH, left, top, wide, high, x, y, width, height, color);
  }

  private void piece(String file, int sheetWide, int sheetHigh, int left, int top, int wide, int high, float x, float y, float width, float height, int color) {
    if (width > 0.4F && height > 0.4F && color >>> 24 != 0) {
      this.p.piece(file, sheetWide, sheetHigh, left, top, wide, high, x, y, width, height, color);
    }
  }

  /** The landscape in a window that opens. */
  private void window(Runnable scenery, float x, float y, float width, float height, float solid) {
    if (width > 1 && height > 1) {
      this.p.pushClip(x, y, width, height);
      this.p.drift(0, 0, solid);
      scenery.run();
      this.p.drift(0, 0, 1);
      this.p.popClip();
    }
  }

  // --- the six ways ---

  /** Fades in and comes a little closer. */
  private void classic(float part, Runnable scenery, String file) {
    float shown = out(part);
    this.p.drift(0, (1 - shown) * 10, shown);
    scenery.run();
    this.p.drift(0, 0, 1);
    this.whole(file, 0, (1 - shown) * 10, 0.94F + 0.06F * shown, shown);
  }

  /** Every small square flies in from its own side, first the edge and then the middle. */
  private void pixels(float part, Runnable scenery, String file) {
    this.window(scenery, EDGE[0], EDGE[1], EDGE[2], EDGE[3], out(part(part, 0.35F, 1.0F)));
    int columns = PIXELS_WIDE / CELL;
    int rows = (PIXELS_HIGH + CELL - 1) / CELL;
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        int i = row * columns + column;
        int high = Math.min(CELL, PIXELS_HIGH - row * CELL);
        float inner = Math.min(Math.min(column, columns - 1 - column) / 8.0F, Math.min(row, rows - 1 - row) / 5.0F);
        float start = Math.min(0.62F, inner * 0.4F + chance(i) * 0.36F);
        float own = part(part, start, start + 0.36F);
        if (own <= 0) {
          continue;
        }
        float size = Math.min(1.0F, 0.15F + 0.85F * out(own));
        float away = (1 - out(own)) * (50 + 70 * chance(i + 5));
        double turn = chance(i + 11) * Math.PI * 2;
        float x = LEFT + column * CELL + (float) Math.cos(turn) * away + CELL * (1 - size) / 2;
        float y = TOP + row * CELL + (float) Math.sin(turn) * away + high * (1 - size) / 2;
        this.piece(file, column * CELL, row * CELL, CELL, high, x, y, CELL * size, high * size, alpha(0xFFFFFF, Math.min(1, own * 2.4F)));
        if (own < 0.7F && i % 3 == 0) {
          this.p.rect(x + CELL * size / 2, y + high * size / 2, 2, 2, alpha(this.colors()[i % 4], 1 - own));
        }
      }
    }
  }

  /** A portal opens, and the card comes out of it. */
  private void portal(float part, Runnable scenery, String file) {
    float open = out(part(part, 0.0F, 0.42F)) * (1 - part(part, 0.72F, 1.0F) * 0.999F);
    float grown = bounce(part(part, 0.3F, 1.0F));
    int[] tones = {0x2C0C5C, 0x5018A0, 0x8038E0, 0xB470FF, 0xE8C8FF};
    for (int ring = 0; ring < 5; ring++) {
      float far = (128 - ring * 21) * open;
      int points = Math.max(12, (int) (far * 1.5F));
      for (int i = 0; i < points; i++) {
        double turn = i * Math.PI * 2 / points + this.time / (420.0 + ring * 60) * (ring % 2 == 0 ? 1 : -1);
        float wave = (float) Math.sin(turn * 5 + this.time / 130.0) * 4;
        this.p.rect(MIDDLE_X + (float) Math.cos(turn) * (far + wave) * 1.25F, MIDDLE_Y + (float) Math.sin(turn) * (far + wave) * 0.82F, 5, 5, alpha(tones[ring], 0.9F));
      }
    }
    for (int i = 0; i < 34; i++) {
      double turn = i * 2.4 + this.time / 260.0;
      float far = (1 - (this.time / 9 + i * 29) % 100 / 100.0F) * 140 * open;
      this.p.rect(MIDDLE_X + (float) Math.cos(turn) * far * 1.25F, MIDDLE_Y + (float) Math.sin(turn) * far * 0.82F, 2, 2, alpha(tones[2 + i % 3], open));
    }
    if (part > 0.3F) {
      float solid = part(part, 0.3F, 0.5F);
      float wide = EDGE[2] * Math.min(1, grown);
      float high = EDGE[3] * Math.min(1, grown);
      this.window(scenery, MIDDLE_X - wide / 2, EDGE[1] + EDGE[3] / 2 - high / 2, wide, high, solid);
      this.whole(file, 0, 0, grown, solid);
    }
  }

  /** A star flies around twice, and the frame appears where it has been. */
  private void magic(float part, Runnable scenery, String file) {
    float way = part * 1.25F;
    this.window(scenery, EDGE[0], EDGE[1], EDGE[2], EDGE[3], out(part(part, 0.4F, 1.0F)));
    int columns = PIXELS_WIDE / CELL;
    int rows = (PIXELS_HIGH + CELL - 1) / CELL;
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        int high = Math.min(CELL, PIXELS_HIGH - row * CELL);
        float x = LEFT + column * CELL;
        float y = TOP + row * CELL;
        double turn = Math.atan2(y + high / 2.0F - MIDDLE_Y, x + CELL / 2.0F - MIDDLE_X) / Math.PI / 2 + 0.25;
        float reached = (float) (turn - Math.floor(turn));
        float own = part(way, reached, reached + 0.24F);
        this.piece(file, column * CELL, row * CELL, CELL, high, x, y - (1 - out(own)) * 6, CELL, high, alpha(0xFFFFFF, out(own)));
      }
    }
    int[] colors = this.colors();
    for (int i = 0; i < 46; i++) {
      float place = way - i * 0.008F;
      if (place < 0 || way > 1.12F) {
        continue;
      }
      double turn = (place - 0.25) * Math.PI * 2;
      float wild = i == 0 ? 0 : (chance(i) - 0.5F) * i * 0.6F;
      float x = MIDDLE_X + (float) Math.cos(turn) * 176 + wild;
      float y = MIDDLE_Y + (float) Math.sin(turn) * 112 + wild + i * 0.3F;
      if (i == 0) {
        this.p.rect(x - 6, y, 13, 1, 0xFFFFF4B0);
        this.p.rect(x, y - 6, 1, 13, 0xFFFFF4B0);
        this.p.rect(x - 3, y - 1, 7, 3, 0xFFFFE07A);
        this.p.rect(x - 1, y - 3, 3, 7, 0xFFFFE07A);
        this.p.rect(x - 1, y - 1, 3, 3, WHITE);
      } else {
        this.p.rect(x, y, 1 + i % 3, 1 + i % 3, alpha(colors[i % 4], 1 - i / 46.0F));
      }
    }
  }

  /** An old book comes up, opens, its pages turn over, and the last ones are the card. */
  private void book(float part, Runnable scenery, String file) {
    float up = out(part(part, 0.0F, 0.18F));
    float cover = smooth(part(part, 0.14F, 0.38F));
    float grown = smooth(part(part, 0.14F, 0.5F));
    // The closed book is one page wide. While it opens, its spine moves to the middle.
    float half = 118 + (EDGE[2] / 2 - 118) * grown;
    float high = 154 + (EDGE[3] - 154) * grown;
    float spine = MIDDLE_X - half / 2 * (1 - cover);
    float middle = EDGE[1] + EDGE[3] / 2 + (1 - up) * 46 + (this.time > 0 ? (float) Math.sin(part * 9) * 2 * (1 - grown) : 0);
    float gone = part(part, 0.7F, 0.9F);
    float last = smooth(part(part, 0.5F, 0.88F));
    this.glow(spine - half * part(cover, 0.5F, 1.0F), middle, half * (1 + part(cover, 0.5F, 1.0F)), high, up * (1 - gone));

    // The leather under all pages, and how thick the book is.
    this.leaf(1, spine, middle, half + 4, high + 8, 0, up * (1 - gone), 0xFFFFFF);
    for (int i = 3; i >= 0; i--) {
      this.leaf(2, spine, middle + i * 0.7F, half + i, high, 0, up * (1 - gone), i == 0 ? 0xFFFFFF : i % 2 == 0 ? 0xD8C8B0 : 0xA89474);
    }
    if (cover > 0.5F) {
      this.leaf(1, spine, middle, half + 4, high + 8, 1, 1 - gone, 0xFFFFFF);
    }
    // From here on, the right half of the card lies under the last page.
    float shown = part(part, 0.5F, 0.57F);
    if (shown > 0) {
      this.window(scenery, MIDDLE_X, EDGE[1], EDGE[2] / 2, EDGE[3], shown);
      this.piece(file, PIXELS_WIDE / 2, 0, PIXELS_WIDE / 2, PIXELS_HIGH, MIDDLE_X, TOP, PIXELS_WIDE / 2.0F, PIXELS_HIGH, alpha(0xFFFFFF, shown));
    }
    if (cover > 0 && cover < 1) {
      this.leaf(cover < 0.5F ? 0 : 1, spine, middle, half + 4, high + 8, cover, 1, 0xFFFFFF);
    } else if (cover <= 0) {
      this.leaf(0, spine, middle, half + 4, high + 8, 0, up, 0xFFFFFF);
    }
    for (int i = 0; i < 5; i++) {
      float own = smooth(part(part, 0.26F + i * 0.045F, 0.52F + i * 0.045F));
      if (own > 0.5F && (own < 1 || i == 4)) {
        this.leaf(2, spine, middle, half, high, own, 1 - gone, 0xFFFFFF);
      }
    }
    // On the right, the pages that turn later lie further down. The last one has the left half of the card on its back.
    if (last > 0 && last < 0.5F) {
      this.leaf(2, spine, middle, half, high, last, 1, 0xFFFFFF);
    }
    for (int i = 4; i >= 0; i--) {
      float own = smooth(part(part, 0.26F + i * 0.045F, 0.52F + i * 0.045F));
      if (own > 0 && own <= 0.5F) {
        this.leaf(2, spine, middle, half, high, own, 1, 0xFFFFFF);
      }
    }
    if (last < 0.5F) {
      return;
    }
    float side = -(float) Math.cos(last * Math.PI);
    float reach = EDGE[2] / 2 * side;
    this.window(scenery, MIDDLE_X - reach, EDGE[1], reach, EDGE[3], 1);
    this.strips(file, PIXELS_WIDE, PIXELS_HIGH, 0, PIXELS_WIDE / 2, PIXELS_HIGH, MIDDLE_X, TOP + PIXELS_HIGH / 2.0F, PIXELS_WIDE / 2.0F, PIXELS_HIGH, last, 1, 0xFFFFFF);
  }

  /** Slow at both ends. */
  private static float smooth(float part) {
    return part * part * (3 - 2 * part);
  }

  /** Light behind the book. */
  private void glow(float left, float middle, float wide, float high, float solid) {
    for (int i = 0; i < 5; i++) {
      float more = 34 - i * 7;
      this.p.rect(left - more, middle - high / 2 - more * 0.6F, wide + more * 2, high + more * 1.2F, alpha(0xFFD890, solid * 0.05F));
    }
  }

  /** One leaf of the book: 0 is its cover, 1 the inside of the cover, and 2 a page. */
  private void leaf(int kind, float spine, float middle, float wide, float high, float turned, float solid, int color) {
    this.strips("intro_book.png", LEAF_WIDE * 3, LEAF_HIGH, kind * LEAF_WIDE, LEAF_WIDE, LEAF_HIGH, spine, middle, wide, high, turned, solid, color);
  }

  /**
   * Something flat that turns around the spine. Its free side comes closer while it stands up, so it gets higher there.
   *
   * @param turned 0 lies on the right, and 1 lies on the left
   */
  private void strips(String file, int sheetWide, int sheetHigh, int from, int pixels, int pixelsHigh, float spine, float middle, float wide, float high, float turned, float solid, int color) {
    boolean flat = turned <= 0 || turned >= 1;
    boolean left = turned > 0.5F;
    float side = (float) Math.cos(turned * Math.PI);
    float stands = (float) Math.sin(turned * Math.PI);
    int parts = flat ? 1 : 10;
    float light = left ? 1 - stands * 0.42F : 1 - stands * 0.22F;
    for (int i = 0; i < parts; i++) {
      int first = pixels * i / parts;
      int next = pixels * (i + 1) / parts;
      // The page bends a little.
      float bend = stands * 0.18F;
      float near = first / (float) pixels;
      float far = next / (float) pixels;
      float start = near * (1 - bend) + near * near * bend;
      float end = far * (1 - bend) + far * far * bend;
      float x = spine + side * wide * start;
      float width = Math.abs(side) * wide * (end - start);
      float more = stands * 15 * (near + far) / 2;
      float shade = Math.max(0.0F, Math.min(1.0F, light - (flat ? 0 : (1 - near) * stands * 0.16F)));
      int tint = Math.round((color >> 16 & 0xFF) * shade) << 16 | Math.round((color >> 8 & 0xFF) * shade) << 8 | Math.round((color & 0xFF) * shade);
      int column = left ? pixels - next : first;
      this.piece(file, sheetWide, sheetHigh, from + column, 0, next - first, pixelsHigh, left ? x - width : x, middle - high / 2 - more, width + (flat ? 0 : 0.35F), high + more * 2, alpha(tint, solid));
    }
  }

  /** Strips slide in from both sides like a picture that finds its signal. */
  private void dimension(float part, Runnable scenery, String file) {
    this.window(scenery, EDGE[0], EDGE[1], EDGE[2], EDGE[3], out(part(part, 0.45F, 1.0F)));
    int strip = 12;
    int rows = (PIXELS_HIGH + strip - 1) / strip;
    for (int row = 0; row < rows; row++) {
      int high = Math.min(strip, PIXELS_HIGH - row * strip);
      float start = chance(row + 3) * 0.4F;
      float own = part(part, start, start + 0.55F);
      if (own <= 0) {
        continue;
      }
      float away = (1 - out(own)) * (row % 2 == 0 ? -260 : 260);
      float shake = own < 1 && (this.time / 40 + row * 7) % 9 == 0 ? (chance((int) (this.time / 40) + row) - 0.5F) * 16 : 0;
      float x = LEFT + away + shake;
      float y = TOP + row * strip;
      float ghost = (1 - own) * 12 + 2;
      if (own < 0.98F) {
        this.piece(file, 0, row * strip, PIXELS_WIDE, high, x - ghost, y, PIXELS_WIDE, high, alpha(0x40F0FF, 0.5F * own));
        this.piece(file, 0, row * strip, PIXELS_WIDE, high, x + ghost, y, PIXELS_WIDE, high, alpha(0xFF4090, 0.5F * own));
      }
      this.piece(file, 0, row * strip, PIXELS_WIDE, high, x, y, PIXELS_WIDE, high, alpha(0xFFFFFF, Math.min(1, own * 1.8F)));
      if ((this.time / 50 + row) % 6 == 0) {
        this.p.rect(EDGE[0], y, EDGE[2], 1, alpha(0x80F8FF, 0.6F * (1 - own)));
      }
    }
  }
}
