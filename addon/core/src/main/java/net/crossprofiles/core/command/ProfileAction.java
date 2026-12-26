package net.crossprofiles.core.command;

import java.util.List;
import java.util.Locale;

/** What can follow after /profile. The first word is the key of its texts, and all of them can be typed. */
public enum ProfileAction {
  HELP("help", "hilfe"),
  LANGUAGE("language", "sprache"),
  RANK("rank", "rang", "ranks", "ränge", "raenge"),
  BADGE("badge", "abzeichen", "badges"),
  EMOJIS("emojis", "emoji"),
  TEAM("team", "staff"),
  REPORT("report", "melden", "reports", "reporten"),
  BIRTHDAY("birthday", "geburtstag"),
  BUG("bug", "bugs", "bugreport", "fehler"),
  WEB("web", "website", "webseite"),
  DISCORD("discord", "dc", "support", "ticket"),
  APPLY("apply", "bewerben", "bewerbung", "bewerbungen", "bewirb", "application", "join"),
  GITHUB("github"),
  TUTORIAL("tutorial", "intro", "einführung", "anleitung", "samouczek", "tutoriel"),
  VERSION("version"),
  COINS("coins");

  private final List<String> words;

  ProfileAction(String... words) {
    this.words = List.of(words);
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
