package net.crossprofiles.core;

import java.util.List;
import java.util.Locale;

/** Language of the profile, the badges, and the command replies. */
public enum ProfilesLanguage {
  /** The language that LabyMod uses. */
  AUTO(null, "auto"),
  GERMAN("de_de", "deutsch", "de", "german"),
  ENGLISH("en_us", "english", "en", "englisch"),
  TURKISH("tr_tr", "türkçe", "tr", "turkce", "turkish", "türkisch"),
  POLISH("pl_pl", "polski", "pl", "polish", "polnisch"),
  FRENCH("fr_fr", "français", "fr", "francais", "french", "französisch"),
  SPANISH("es_es", "español", "es", "espanol", "spanish", "spanisch"),
  DANISH("da_dk", "dansk", "da", "danish", "dänisch"),
  SWEDISH("sv_se", "svenska", "sv", "swedish", "schwedisch"),
  DUTCH("nl_nl", "nederlands", "nl", "dutch", "niederländisch"),
  PORTUGUESE("pt_br", "português", "pt", "portugues", "portuguese", "portugiesisch");

  private final String file;
  /** What players can type. The first word is the usual one. */
  private final List<String> words;

  ProfilesLanguage(String file, String... words) {
    this.file = file;
    this.words = List.of(words);
  }

  /** Name of the translation file, or null for LabyMod's own language. */
  public String file() {
    return this.file;
  }

  /** The word for the command. */
  public String word() {
    return this.words.get(0);
  }

  /** The language after this one. After the last one, it starts again. */
  public ProfilesLanguage next() {
    return values()[(this.ordinal() + 1) % values().length];
  }

  /** Name of the language in the language itself. */
  public String title() {
    return this.word().substring(0, 1).toUpperCase(Locale.ROOT) + this.word().substring(1);
  }

  /** Returns null for a language that Profiles does not speak. */
  public static ProfilesLanguage parse(String word) {
    for (ProfilesLanguage language : values()) {
      if (language.words.contains(word.toLowerCase(Locale.ROOT))) {
        return language;
      }
    }
    return null;
  }
}
