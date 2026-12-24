package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.EmojiCatalog;

/** Measures and draws a line of text with emojis between the letters. */
final class EmojiText {

  /** Emojis are as high as the letters. */
  private static final float SIZE = 8.0F;
  private static final float ADVANCE = SIZE + 1.0F;

  private EmojiText() {
  }

  static float width(Painter painter, String text) {
    float width = 0.0F;
    int start = 0;
    for (int i = 0; i < text.length(); i++) {
      if (EmojiCatalog.of(text.charAt(i)) != null) {
        width += painter.textWidth(text.substring(start, i), BioLayout.TEXT_SCALE) + ADVANCE;
        start = i + 1;
      }
    }
    return width + painter.textWidth(text.substring(start), BioLayout.TEXT_SCALE);
  }

  /** Text with its top edge at y. The time in milliseconds moves the emojis. */
  static void draw(Painter painter, String text, float left, float y, int color, long time) {
    float x = left;
    int start = 0;
    for (int i = 0; i < text.length(); i++) {
      EmojiCatalog.Emoji emoji = EmojiCatalog.of(text.charAt(i));
      if (emoji != null) {
        String letters = text.substring(start, i);
        painter.text(letters, x, y, color, BioLayout.TEXT_SCALE);
        x += painter.textWidth(letters, BioLayout.TEXT_SCALE);
        painter.sprite(emoji.smallFile(), emoji.picture(time), emoji.pictures(), EmojiCatalog.Emoji.SMALL_SIZE, x, y, SIZE);
        x += ADVANCE;
        start = i + 1;
      }
    }
    painter.text(text.substring(start), x, y, color, BioLayout.TEXT_SCALE);
  }
}
