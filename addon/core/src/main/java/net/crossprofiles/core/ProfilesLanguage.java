package net.crossprofiles.core;

import java.util.Locale;

/** Language of the profile, the badges, and the command replies. */
public enum ProfilesLanguage {
  /** The language that LabyMod uses. */
  AUTO(null),
  GERMAN("de_de"),
  ENGLISH("en_us");

  private final String file;

  ProfilesLanguage(String file) {
    this.file = file;
  }

  /** Name of the translation file, or null for LabyMod's own language. */
  public String file() {
    return this.file;
  }

  /** Understands de, deutsch, en, english, auto, and similar words. Returns null for anything else. */
  public static ProfilesLanguage parse(String word) {
    return switch (word.toLowerCase(Locale.ROOT)) {
      case "de", "deutsch", "german" -> GERMAN;
      case "en", "englisch", "english" -> ENGLISH;
      case "auto" -> AUTO;
      default -> null;
    };
  }
}
