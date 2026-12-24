package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Bio box rules shared by the profile screen and the headless checks:
 * 100 characters, at most 3 wrapped lines.
 */
public final class BioLayout {

  public static final int MAX_LENGTH = 100;
  public static final int MAX_LINES = 3;

  private BioLayout() {
  }

  public static List<String> wrap(String text, float maxWidth, TextWrap.Width measure) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
    String[] paragraphs = normalized.split("\n", -1);
    for (String paragraph : paragraphs) {
      lines.addAll(TextWrap.wrap(paragraph, maxWidth, measure));
    }
    if (lines.isEmpty()) {
      lines.add("");
    }
    return lines;
  }

  public static boolean fits(String text, float maxWidth, TextWrap.Width measure) {
    String value = text == null ? "" : text;
    if (value.length() > MAX_LENGTH) {
      return false;
    }
    return wrap(value, maxWidth, measure).size() <= MAX_LINES;
  }

  public static String clamp(String text, float maxWidth, TextWrap.Width measure) {
    String value = text == null ? "" : text;
    if (value.length() > MAX_LENGTH) {
      value = value.substring(0, MAX_LENGTH);
    }
    while (!value.isEmpty() && !fits(value, maxWidth, measure)) {
      value = value.substring(0, value.length() - 1);
    }
    return value;
  }
}
