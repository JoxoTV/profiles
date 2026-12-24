package net.crossprofiles.art;

import java.util.HashMap;
import java.util.Map;

/** Colors are plain 0xRRGGBB numbers, written as short hex texts. */
final class Palette {

  private Palette() {
  }

  static int rgb(String hex) {
    return Integer.parseInt(hex, 16);
  }

  /** Several colors separated by spaces, usually from dark to light. */
  static int[] ramp(String text) {
    String[] parts = text.trim().split("\\s+");
    int[] colors = new int[parts.length];
    for (int i = 0; i < parts.length; i++) {
      colors[i] = rgb(parts[i]);
    }
    return colors;
  }

  /** Gives every character of a sprite its color. */
  static Map<Character, Integer> key(String characters, String text) {
    int[] colors = ramp(text);
    Map<Character, Integer> key = new HashMap<>();
    for (int i = 0; i < characters.length(); i++) {
      key.put(characters.charAt(i), colors[i]);
    }
    return key;
  }

  /** Color between two others. Part 0 is the first one and part 1 the second one. */
  static int mix(int from, int to, double part) {
    int mixed = 0;
    for (int shift = 0; shift <= 16; shift += 8) {
      int a = from >> shift & 0xFF;
      int b = to >> shift & 0xFF;
      mixed |= (int) Math.round(a + (b - a) * Math.max(0, Math.min(1, part))) << shift;
    }
    return mixed;
  }
}
