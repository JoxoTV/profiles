package net.crossprofiles.core.shared;

import java.util.Locale;

/** Small things that an animal can wear. They are free, as soon as it has reached their level. */
public enum PetItem {
  BOW(3),
  SCARF(8),
  FLOWERS(12),
  GLASSES(18),
  HAT(24),
  SANTA(28),
  CROWN(35),
  WINGS(45);

  private final int level;
  private final String key = this.name().toLowerCase(Locale.ROOT);

  PetItem(int level) {
    this.level = level;
  }

  public int level() {
    return this.level;
  }

  public String key() {
    return this.key;
  }

  /** Whether an animal of this kind can wear it at all. */
  public boolean fits(PetKind kind) {
    return this != WINGS || !kind.winged();
  }

  /** The thing with this key, or null. */
  public static PetItem of(String key) {
    for (PetItem item : values()) {
      if (item.key.equals(key)) {
        return item;
      }
    }
    return null;
  }
}
