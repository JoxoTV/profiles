package net.crossprofiles.core.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.RankCatalog;

/**
 * Suggestions above the chat while somebody types /profile. LabyMod hides the ones that do not
 * start with the typed letters.
 */
public final class CommandSuggestions {

  private static final List<String> LANGUAGES = List.of("deutsch", "english", "auto");
  private static final List<String> BUGS = List.of("1", "5", "-1");
  private static final List<String> COINS = List.of("1000", "10000", "100000");

  private final Map<ProfileAction, String> words;
  private final String removeWord;
  private final List<String> players;

  /**
   * @param words the actions that this player may use, with their words in the current language
   * @param removeWord word that takes a badge away
   * @param players names of the players on this server
   */
  public CommandSuggestions(Map<ProfileAction, String> words, String removeWord, List<String> players) {
    this.words = words;
    this.removeWord = removeWord;
    this.players = players;
  }

  /** @param typed everything after /profile. The last word is the one that is being typed, and it can be empty. */
  public List<String> after(String[] typed) {
    if (typed.length <= 1) {
      List<String> all = new ArrayList<>(this.words.values());
      all.addAll(this.players);
      return all;
    }
    ProfileAction action = ProfileAction.of(typed[0]);
    if (action == null || !this.words.containsKey(action)) {
      return List.of();
    }
    return switch (action) {
      case HELP -> List.of();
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
        case 3 -> BadgeCatalog.typedNames();
        case 4 -> List.of(this.removeWord);
        default -> List.of();
      };
    };
  }
}
