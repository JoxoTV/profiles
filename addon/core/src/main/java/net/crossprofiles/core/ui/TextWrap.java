package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Wraps profile text to a pixel width. Words that are wider than the box
 * are broken between characters so nothing runs past the right edge.
 */
public final class TextWrap {

  public interface Width {
    float width(String text);
  }

  private TextWrap() {
  }

  public static List<String> wrap(String text, float maxWidth, Width measure) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    if (text.trim().isEmpty()) {
      lines.add(text);
      return lines;
    }
    String[] words = text.split(" ", -1);
    String current = "";
    for (int i = 0; i < words.length; i++) {
      String word = words[i];
      if (word.isEmpty()) {
        String spaced = current.isEmpty() ? " " : current + " ";
        if (measure.width(spaced) <= maxWidth || current.isEmpty()) {
          current = spaced;
        } else {
          lines.add(current);
          current = "";
        }
        continue;
      }
      List<String> pieces = breakWord(word, maxWidth, measure);
      for (int p = 0; p < pieces.size(); p++) {
        String piece = pieces.get(p);
        String trial = current.isEmpty() ? piece : current + " " + piece;
        if (measure.width(trial) <= maxWidth) {
          current = trial;
        } else {
          if (!current.isEmpty()) {
            lines.add(current);
          }
          current = piece;
        }
      }
    }
    if (!current.isEmpty() || lines.isEmpty()) {
      lines.add(current);
    }
    return lines;
  }

  /** Cuts the text to the width and marks the cut with three dots. */
  public static String ellipsize(String text, float maxWidth, Width measure) {
    if (measure.width(text) <= maxWidth) {
      return text;
    }
    int end = text.length();
    while (end > 0 && measure.width(text.substring(0, end) + "...") > maxWidth) {
      end--;
    }
    return text.substring(0, end).stripTrailing() + "...";
  }

  private static List<String> breakWord(String word, float maxWidth, Width measure) {
    List<String> pieces = new ArrayList<>();
    if (measure.width(word) <= maxWidth) {
      pieces.add(word);
      return pieces;
    }
    StringBuilder piece = new StringBuilder();
    for (int i = 0; i < word.length(); i++) {
      char next = word.charAt(i);
      String trial = piece.toString() + next;
      if (piece.length() > 0 && measure.width(trial) > maxWidth) {
        pieces.add(piece.toString());
        piece.setLength(0);
      }
      piece.append(next);
    }
    if (piece.length() > 0) {
      pieces.add(piece.toString());
    }
    return pieces;
  }
}
