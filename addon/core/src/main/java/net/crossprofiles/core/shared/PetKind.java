package net.crossprofiles.core.shared;

import java.util.List;
import java.util.Locale;

/** The animals that can live on a card, with their prices and colors. The first animal of a player is free. */
public enum PetKind {
  SNAIL(800, false, "brown", "pink", "blue", "green", "gold"),
  CAT(1000, false, "orange", "black", "white", "gray", "tabby"),
  FROG(1200, false, "green", "blue", "yellow", "red", "brown"),
  BEE(1500, true, "yellow", "orange", "pink", "blue", "white"),
  TURTLE(1500, false, "green", "brown", "blue", "gold", "gray"),
  FOX(2000, false, "orange", "white", "black", "gray", "brown"),
  BAT(2500, true, "brown", "black", "white", "purple", "red"),
  OCTOPUS(3000, false, "pink", "blue", "orange", "purple", "green"),
  GHOST(3500, false, "white", "blue", "pink", "green", "black"),
  DRAGON(6000, true, "red", "green", "black", "purple", "ice");

  /** Levels at which the colors are free to use. */
  private static final int[] COLOR_LEVELS = {1, 5, 15, 30, 45};

  private final int price;
  private final boolean winged;
  private final List<String> colors;
  private final String key = this.name().toLowerCase(Locale.ROOT);

  PetKind(int price, boolean winged, String... colors) {
    this.price = price;
    this.winged = winged;
    this.colors = List.of(colors);
  }

  public int price() {
    return this.price;
  }

  /** It has wings of its own, so it cannot put on others. */
  public boolean winged() {
    return this.winged;
  }

  public List<String> colors() {
    return this.colors;
  }

  public String key() {
    return this.key;
  }

  /** Level at which this color is free to use. */
  public static int colorLevel(int index) {
    return COLOR_LEVELS[index];
  }

  /** The animal with this key, or null. */
  public static PetKind of(String key) {
    for (PetKind kind : values()) {
      if (kind.key.equals(key)) {
        return kind;
      }
    }
    return null;
  }
}
