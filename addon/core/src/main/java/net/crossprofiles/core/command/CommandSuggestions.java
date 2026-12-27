package net.crossprofiles.core.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.RankCatalog;

/**
 * Suggestions above the chat while somebody types /profile. LabyMod hides the ones that do not
 * start with the typed letters.
 */
public final class CommandSuggestions {

  private static final List<String> LANGUAGES = List.of("deutsch", "english", "türkçe", "polski", "français", "español", "auto");
  private static final List<String> BUGS = List.of("1", "5", "-1");
  private static final List<String> COINS = List.of("1000", "10000", "100000");

  private final Map<ProfileAction, String> words;
  private final List<String> festivals;
  private final boolean founder;
  private final String removeWord;
  private final List<String> players;
  private final List<String> badges;

  /**
   * @param words the actions that this player may use, with their words in the current language
   * @param festivals words for the festivals in the current language
   * @param founder true for JoxoTV, who gives out ranks and badges and counts bugs
   * @param removeWord word that takes a badge away
   * @param players names of the players on this server
   * @param badges names of the badges that can be given away
   */
  public CommandSuggestions(Map<ProfileAction, String> words, List<String> festivals, boolean founder, String removeWord, List<String> players, List<String> badges) {
    this.words = words;
    this.festivals = festivals;
    this.founder = founder;
    this.removeWord = removeWord;
    this.players = players;
    this.badges = new ArrayList<>(badges);
    // An emoji starts a badge with an own text.
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      this.badges.add(":" + emoji.name() + ":");
    }
  }

  /** @param typed everything after /profile. The last word is the one that is being typed, and it can be empty. */
  public List<String> after(String[] typed) {
    if (typed.length <= 1) {
      List<String> all = new ArrayList<>(this.words.values());
      all.addAll(this.festivals);
      all.addAll(this.players);
      return all;
    }
    ProfileAction action = ProfileAction.of(typed[0]);
    if (action == null || !this.words.containsKey(action)) {
      return List.of();
    }
    // For everybody else, these words alone open a page.
    if (!this.founder && (action == ProfileAction.RANK || action == ProfileAction.BADGE || action == ProfileAction.BUG)) {
      return List.of();
    }
    return switch (action) {
      case HELP, BIRTHDAY, EMOJIS, TEAM, WEB, DISCORD, APPLY, GITHUB, TUTORIAL, VERSION -> List.of();
      case REPORT -> typed.length == 2 ? this.players : List.of();
      case LANGUAGE -> typed.length == 2 ? LANGUAGES : List.of();
      case COINS -> typed.length == 2 ? COINS : List.of();
      case RANK -> switch (typed.length) {
        case 2 -> this.players;
        case 3 -> RankCatalog.typedNames();
        default -> List.of();
      };
      case BUG -> switch (typed.length) {
        case 2 -> this.players;
        case 3 -> BUGS;
        default -> List.of();
      };
      case BADGE -> switch (typed.length) {
        case 2 -> this.players;
        case 3 -> this.badges;
        case 4 -> List.of(this.removeWord);
        default -> List.of();
      };
    };
  }
}
