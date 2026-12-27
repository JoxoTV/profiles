package net.crossprofiles.site;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Texts of the website that the addon does not have itself. Every language has a file in resources/texts.
 *
 * @param language two letters, for example de
 * @param name name of the language in the language itself
 * @param addon name of its translation file in the addon
 */
record SiteTexts(String language, String name, String addon, Map<String, String> texts) {

  private static final Pattern PAIR = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

  /** All languages in the order of the menu. German has the main address of the website. */
  static List<SiteTexts> all() throws IOException {
    return List.of(load("de", "Deutsch", "de_de"), load("en", "English", "en_us"), load("tr", "Türkçe", "tr_tr"),
        load("pl", "Polski", "pl_pl"), load("fr", "Français", "fr_fr"), load("es", "Español", "es_es"), load("da", "Dansk", "da_dk"), load("sv", "Svenska", "sv_se"),
        load("nl", "Nederlands", "nl_nl"), load("pt", "Português", "pt_br"));
  }

  private static SiteTexts load(String language, String name, String addon) throws IOException {
    Map<String, String> texts = new HashMap<>();
    try (InputStream file = SiteTexts.class.getResourceAsStream("/texts/" + language + ".json")) {
      Matcher pair = PAIR.matcher(new String(file.readAllBytes(), StandardCharsets.UTF_8));
      while (pair.find()) {
        texts.put(pair.group(1), pair.group(2).replace("\\\"", "\""));
      }
    }
    return new SiteTexts(language, name, addon, texts);
  }

  /** Folder of this language below the main address, or an empty text for the first one. */
  String folder() {
    return this.language.equals("de") ? "" : this.language + "/";
  }

  String get(String key) {
    String text = this.texts.get(key);
    if (text == null) {
      throw new IllegalArgumentException("missing text " + key + " in " + this.name);
    }
    return text;
  }
}
