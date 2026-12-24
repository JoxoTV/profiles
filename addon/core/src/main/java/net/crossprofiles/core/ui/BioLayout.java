package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Bio box limits and wrapping. The box shows four lines at a time and scrolls when the text is longer.
 * A bio never has more than 100 characters.
 */
public final class BioLayout {

  public static final int VISIBLE_LINES = 4;
  public static final int MAX_LENGTH = 100;
  public static final float TEXT_X = GuiSlots.BIO[0] + 8.0F;
  public static final float TEXT_Y = GuiSlots.BIO[1] + 14.0F;
  public static final float TEXT_W = GuiSlots.BIO[2] - 16.0F;
  public static final float TEXT_SCALE = 1.0F;
  public static final float LINE_HEIGHT = 9.0F;
  /** Thin bar right of the text. It only shows up when there is something to scroll. */
  public static final float[] SCROLLBAR = {TEXT_X + TEXT_W + 1.0F, TEXT_Y - 1.0F, 3.0F, VISIBLE_LINES * LINE_HEIGHT};

  private BioLayout() {
  }

  public static int limit(int configured) {
    int value = configured <= 0 ? MAX_LENGTH : configured;
    return Math.min(value, MAX_LENGTH);
  }

  public static List<String> wrap(String text, float maxWidth, TextWrap.Width measure) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
    String[] paragraphs = normalized.split("\n", -1);
    for (int i = 0; i < paragraphs.length; i++) {
      List<String> wrapped = TextWrap.wrap(paragraphs[i], maxWidth, measure);
      for (int line = 0; line < wrapped.size(); line++) {
        lines.add(wrapped.get(line));
      }
    }
    if (lines.isEmpty()) {
      lines.add("");
    }
    return lines;
  }

  /** Highest first line, so the last line of the text ends at the bottom of the box. */
  public static int maxScroll(int lines) {
    return Math.max(0, lines - VISIBLE_LINES);
  }

  public static String clamp(String text, int maxLength) {
    String value = text == null ? "" : text;
    return value.length() > maxLength ? value.substring(0, maxLength) : value;
  }
}
