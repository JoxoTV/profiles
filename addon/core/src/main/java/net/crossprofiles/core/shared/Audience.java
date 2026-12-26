package net.crossprofiles.core.shared;

import java.util.Locale;

/** Who may write comments on a profile. */
public enum Audience {
  ALL,
  FRIENDS,
  NOBODY;

  private final String key = this.name().toLowerCase(Locale.ROOT);

  /** Part of the names in the translations, and the short form for the server. */
  public String key() {
    return this.key;
  }

  public Audience next() {
    return values()[(this.ordinal() + 1) % values().length];
  }

  /** Everybody, if the key is unknown. */
  public static Audience of(String key) {
    for (Audience audience : values()) {
      if (audience.key.equals(key)) {
        return audience;
      }
    }
    return ALL;
  }
}
