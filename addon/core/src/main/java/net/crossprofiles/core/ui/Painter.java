package net.crossprofiles.core.ui;

/**
 * Draws in frame coordinates (see {@link GuiSlots}) and converts them to the screen.
 * Positions and font sizes snap to real monitor pixels, so pixel art and text stay sharp.
 */
public final class Painter {

  /** Visible height of the Minecraft font: 7 pixel capitals plus the shadow. */
  private static final float GLYPH_HEIGHT = 8.0F;
  /** Every version of Minecraft draws these letters in another height. Here, they are as high as all others, and their dots stand above the line. */
  private static final String DOTTED_LETTERS = "\u00C4\u00D6\u00DC\u00C5";
  private static final int[][] DOTTED_ROWS = {
      {0b01010, 0, 0b01110, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001, 0b10001},
      {0b01010, 0, 0b01110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110},
      {0b01010, 0, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110},
      {0b00100, 0b01010, 0b01110, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001, 0b10001}
  };
  /** Rows that a dotted letter stands higher than the line. */
  private static final int DOTS = 2;
  /** In lower buttons, a text with such a letter gets a smaller font, so its dots have room. */
  private static final float DOTTED_HEIGHT = 15.0F;
  private static final float DOTTED_SCALE = 0.67F;
  private static final float MIN_TEXT_SCALE = 0.5F;
  private static final int WHITE = 0xFFFFFFFF;
  /** Pixels of the monitor that stay free next to a large card, both sides together. */
  private static final float LARGE_GAP = 16.0F;
  /** Part of the free room that the normal card uses. */
  private static final float NORMAL_PART = 0.85F;
  /** How far a button goes down. */
  private static final float PRESS_DEPTH = 2.0F;
  /** Below this scale, nobody can read the texts anymore. */
  private static final float MIN_SCALE = 0.55F;

  private final Surface surface;
  private final float originX;
  private final float originY;
  private final float scale;
  private final float guiScale;
  /** Everything moves by this much and gets this solid, while a card opens. */
  private float moveX;
  private float moveY;
  private float solid = 1.0F;
  private float[] pressed;
  /** The pressed button after it has been drawn. */
  private float[] sunken;

  public Painter(Surface surface, float originX, float originY, float scale, float guiScale) {
    this.surface = surface;
    this.originX = originX;
    this.originY = originY;
    this.scale = scale;
    this.guiScale = guiScale <= 0.0F ? 1.0F : guiScale;
  }

  /**
   * Largest frame scale that fits the screen. It prefers whole monitor pixels per texture pixel
   * and only gives that up when the frame would shrink by more than 15 percent.
   */
  public static float fitScale(float screenWidth, float screenHeight, float guiScale) {
    return fitScale(screenWidth, screenHeight, guiScale, CardSize.NORMAL);
  }

  /** Every size is clearly bigger than the one before, on every screen. A small card has one monitor pixel less per texture pixel. */
  public static float fitScale(float screenWidth, float screenHeight, float guiScale, CardSize size) {
    float gap = LARGE_GAP / guiScale;
    float whole = quarters(room(screenWidth - gap, screenHeight - gap), guiScale);
    if (size == CardSize.HUGE) {
      return Math.max(whole, quarters(Math.min(screenWidth / GuiSlots.BODY_W, screenHeight / GuiSlots.BODY_H), guiScale));
    }
    float fit = Math.max(MIN_SCALE, Math.min(Math.min(1.0F, whole * 0.9F), room(screenWidth - 8.0F, screenHeight - 28.0F)));
    float crisp = (float) Math.floor(fit * guiScale + 0.001F) / guiScale;
    // Large screens have room for more than one monitor pixel per unit of the interface.
    float normal = Math.max(crisp >= fit * 0.85F ? crisp : fit, Math.round(whole * guiScale * NORMAL_PART) / guiScale);
    if (size == CardSize.LARGE) {
      return Math.max(normal, whole);
    }
    if (size == CardSize.NORMAL) {
      return normal;
    }
    float smaller = (Math.round(normal * guiScale) - 1) / guiScale;
    return smaller >= MIN_SCALE ? smaller : Math.max(MIN_SCALE, normal * 0.8F);
  }

  /** Quarters of a monitor pixel let the card grow where a whole one has no room. */
  private static float quarters(float scale, float guiScale) {
    return (float) Math.floor(scale * guiScale * 4.0F + 0.001F) / 4.0F / guiScale;
  }

  private static float room(float width, float height) {
    return Math.min(width / GuiSlots.CANVAS_W, height / GuiSlots.CANVAS_H);
  }

  /** Upper edge of the screen. It lies below zero, unless a huge card sticks out at the top. */
  public float screenTop() {
    return -this.originY / this.scale;
  }

  /**
   * Moves and fades everything that is drawn from now on.
   *
   * @param solid 1 is normal, and 0 is invisible
   */
  public void drift(float x, float y, float solid) {
    this.moveX = x;
    this.moveY = y;
    this.solid = Math.max(0.0F, Math.min(1.0F, solid));
  }

  private int faded(int color) {
    return this.solid >= 1.0F ? color : Math.round((color >>> 24) * this.solid) << 24 | color & 0xFFFFFF;
  }

  // --- the button that somebody presses ---

  /** Tells which button goes down, or null. Whatever lies on top of the last buttons calls it again, so it does not move with them. */
  public void press(float[] slot) {
    this.pressed = slot;
    this.sunken = null;
  }

  /** Whether this button goes down right now. Everything that is drawn on it afterwards goes down with it. */
  public boolean sinks(float[] slot) {
    boolean down = this.pressed != null && slot[0] == this.pressed[0] && slot[1] == this.pressed[1] && slot[2] == this.pressed[2];
    if (down) {
      this.sunken = slot;
    }
    return down;
  }

  private float down(float x, float y) {
    return this.sunken != null && GuiSlots.contains(this.sunken, x, y) ? PRESS_DEPTH : 0.0F;
  }

  public void texture(String file, float x, float y, float width, float height) {
    this.surface.texture(file, this.x(x), this.y(y + this.down(x, y)), width * this.scale, height * this.scale, this.faded(WHITE));
  }

  public void sprite(String file, int index, int count, int pixels, float x, float y, float size) {
    this.surface.sprite(file, index, count, pixels, this.x(x), this.y(y + this.down(x, y)), size * this.scale, size * this.scale, this.faded(WHITE));
  }

  /** One picture of a sheet with rows and columns. */
  public void part(Sheet sheet, int column, int row, float x, float y, float scale, int color) {
    this.surface.part(sheet.file(), sheet.width() * sheet.columns(), sheet.height() * sheet.rows(), column * sheet.width(), row * sheet.height(), sheet.width(), sheet.height(),
        this.x(x), this.y(y + this.down(x, y)), sheet.width() * scale * this.scale, sheet.height() * scale * this.scale, this.faded(color));
  }

  /** Any piece of a picture, in any size. */
  public void piece(String file, int sheetWidth, int sheetHeight, int left, int top, int pixelsWide, int pixelsHigh, float x, float y, float width, float height, int color) {
    this.surface.part(file, sheetWidth, sheetHeight, left, top, pixelsWide, pixelsHigh, this.x(x), this.y(y), width * this.scale, height * this.scale, this.faded(color));
  }

  public void part(Sheet sheet, int column, int row, float x, float y) {
    this.part(sheet, column, row, x, y, 1.0F, 0xFFFFFFFF);
  }

  /**
   * Many pictures of the same size in one file.
   *
   * @param width size of one picture in pixels
   */
  public record Sheet(String file, int columns, int rows, int width, int height) {
  }

  /** Decoration that moves, or stands still if the player wants that. */
  public void decoration(String id, boolean moving, long time, float x, float y, float size) {
    if (moving) {
      this.sprite(ShopArt.decoration(id), ShopArt.decorationPicture(time), ShopArt.DECORATION_PICTURES, ShopArt.DECORATION_SIZE, x, y, size);
    } else {
      this.texture(ShopArt.stillDecoration(id), x, y, size, size);
    }
  }

  public void head(String uuid, String username, boolean self, float x, float y, float size) {
    this.surface.head(uuid, username, self, this.x(x), this.y(y), size * this.scale, size * this.scale, this.faded(WHITE));
  }

  public void rect(float x, float y, float width, float height, int color) {
    if (width > 0.0F && height > 0.0F) {
      this.surface.rect(this.x(x), this.y(y), width * this.scale, height * this.scale, this.faded(color));
    }
  }

  public void pushClip(float x, float y, float width, float height) {
    this.surface.pushClip(this.x(x), this.y(y), width * this.scale, height * this.scale);
  }

  public void popClip() {
    this.surface.popClip();
  }

  // --- text ---

  /** Text width in frame pixels. */
  public float textWidth(String text, float textScale) {
    return text == null || text.isEmpty() ? 0.0F : this.surface.textWidth(text) * this.crisp(textScale);
  }

  /** Nearest font scale with whole monitor pixels per font pixel, if that is close enough. */
  float crisp(float textScale) {
    float pixels = textScale * this.scale * this.guiScale;
    float whole = Math.max(1.0F, Math.round(pixels));
    return Math.abs(whole - pixels) <= pixels * 0.2F ? whole / (this.scale * this.guiScale) : textScale;
  }

  /** Shrinks the font in small steps until the text fits. */
  public float fitText(String text, float maxWidth, float textScale) {
    float fitted = textScale;
    while (fitted > MIN_TEXT_SCALE && this.textWidth(text, fitted) > maxWidth) {
      fitted -= 0.05F;
    }
    return fitted;
  }

  /** Text with its top edge at y. */
  public void text(String text, float x, float y, int color, float textScale) {
    if (text == null || text.isEmpty()) {
      return;
    }
    float size = this.crisp(textScale);
    float top = y + this.down(x, y);
    int from = 0;
    for (int i = 0; i < text.length(); i++) {
      int letter = DOTTED_LETTERS.indexOf(text.charAt(i));
      if (letter >= 0) {
        this.plain(text.substring(from, i), x + this.textWidth(text.substring(0, from), textScale), top, color, size);
        float left = x + this.textWidth(text.substring(0, i), textScale);
        this.letter(DOTTED_ROWS[letter], left + size, top + (1 - DOTS) * size, color >> 2 & 0x3F3F3F | color & 0xFF000000, size);
        this.letter(DOTTED_ROWS[letter], left, top - DOTS * size, color, size);
        from = i + 1;
      }
    }
    this.plain(text.substring(from), x + this.textWidth(text.substring(0, from), textScale), top, color, size);
  }

  private void plain(String text, float x, float top, int color, float size) {
    // The font draws a color that is nearly invisible as if it was solid.
    if (!text.isEmpty() && this.solid > 0.05F) {
      this.surface.text(text, this.x(x), this.y(top), this.faded(color), size * this.scale);
    }
  }

  private void letter(int[] rows, float x, float top, int color, float size) {
    for (int row = 0; row < rows.length; row++) {
      for (int column = 0; column < 5; column++) {
        if ((rows[row] >> 4 - column & 1) == 1) {
          this.rect(x + column * size, top + row * size, size, size, color);
        }
      }
    }
  }

  /** Left aligned, vertically centered in the given height. */
  public void left(String text, float x, float y, float height, int color, float textScale) {
    this.text(text, x, y + (height - GLYPH_HEIGHT * this.crisp(textScale)) / 2.0F, color, textScale);
  }

  public void centered(String text, float x, float y, float width, float height, int color, float textScale) {
    float fitted = this.fitText(text, width - 2.0F, roomForDots(text, height, textScale));
    this.label(text, x + (width - this.textWidth(text, fitted)) / 2.0F, y, height, color, fitted);
  }

  /** Left aligned text on a button. The dots of big letters belong to the middle, too, so the text moves down a little. */
  public void label(String text, float x, float y, float height, int color, float textScale) {
    this.left(text, x, y + (dotted(text) ? this.crisp(textScale) * DOTS / 2.0F : 0.0F), height, color, textScale);
  }

  /** Font size for a text on a button: smaller if a letter needs room for its dots. */
  public static float roomForDots(String text, float height, float textScale) {
    return dotted(text) && height < DOTTED_HEIGHT ? Math.min(textScale, DOTTED_SCALE) : textScale;
  }

  private static boolean dotted(String text) {
    for (int i = 0; text != null && i < text.length(); i++) {
      if (DOTTED_LETTERS.indexOf(text.charAt(i)) >= 0) {
        return true;
      }
    }
    return false;
  }

  public void centered(String text, float[] slot, int color, float textScale) {
    this.centered(text, slot[0], slot[1], slot[2], slot[3], color, textScale);
  }

  // --- small parts drawn in code, in the same style as the baked plates ---

  /** Raised button: notched outline, light top edge, dark lip at the bottom. */
  public void button(float[] slot, ProfilePalette.Tones tones, boolean hovered) {
    // A pressed button moves over its own lip, so its bottom stays where it is.
    float sunk = this.sinks(slot) ? PRESS_DEPTH : 0.0F;
    float x = slot[0];
    float y = slot[1] + sunk;
    float w = slot[2];
    float h = slot[3] - sunk;
    float lip = 2.0F - sunk;
    this.rect(x + 1, y, w - 2, h, tones.outline());
    this.rect(x, y + 1, w, h - 2, tones.outline());
    this.rect(x + 1, y + 1, w - 2, h - 2, hovered ? tones.light() : tones.base());
    this.rect(x + 1, y + 1, w - 2, 1, sunk > 0.0F ? tones.shade() : hovered ? 0xFFFFFFFF : tones.light());
    this.rect(x + 1, y + h - 1 - lip, w - 2, lip, tones.shade());
  }

  /** Recessed card: rim, dark outline, flat fill. */
  public void card(float[] slot, int rim, int fill) {
    float x = slot[0];
    float y = slot[1];
    float w = slot[2];
    float h = slot[3];
    this.rect(x + 1, y, w - 2, h, rim);
    this.rect(x, y + 1, w, h - 2, rim);
    this.rect(x + 1, y + 1, w - 2, h - 2, fill);
  }

  private float x(float local) {
    return this.snap(this.originX + (local + this.moveX) * this.scale);
  }

  private float y(float local) {
    return this.snap(this.originY + (local + this.moveY) * this.scale);
  }

  private float snap(float value) {
    return Math.round(value * this.guiScale) / this.guiScale;
  }
}
