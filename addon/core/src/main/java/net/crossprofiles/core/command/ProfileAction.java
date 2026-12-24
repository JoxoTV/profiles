package net.crossprofiles.core.command;

import java.util.List;
import java.util.Locale;

/** What can follow after /profile. Every action has an English and a German word. */
public enum ProfileAction {
  HELP("help", "hilfe"),
  LANGUAGE("language", "sprache"),
  RANK("rank", "rang"),
  BADGE("badge", "abzeichen"),
  COINS("coins", "coins");

  private final List<String> words;

  ProfileAction(String english, String german) {
    this.words = List.of(english, german);
  }

  /** The action that belongs to a typed word, or null if it is something else, for example a player name. */
  public static ProfileAction of(String word) {
    for (ProfileAction action : values()) {
      if (action.words.contains(word.toLowerCase(Locale.ROOT))) {
        return action;
      }
    }
    return null;
  }

  /** Key of its texts in the translations. */
  public String key() {
    return this.words.get(0);
  }
}
