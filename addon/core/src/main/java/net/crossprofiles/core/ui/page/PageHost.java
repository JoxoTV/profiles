package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.util.function.Consumer;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Profile;

/** What a page needs from the screen around it. The preview tool has its own one, so every page can be looked at without the game. */
public interface PageHost {

  /** What a page can sound like. */
  enum Sound {
    CLICK,
    OPEN,
    REWARD,
    MAGIC,
    ROCKET,
    BANG,
    WATER,
    PET
  }

  /** @param key full key of a translation */
  String text(String key, Object... arguments);

  /** The profile that is open. */
  Profile profile();

  boolean own();

  /** Name of the player whose profile is open. */
  String name();

  /** Coins of the player at this computer. */
  int coins();

  /** Today in Germany, where the days of the server begin. */
  LocalDate day();

  /** False if the player wants no animations. */
  boolean moving();

  /** Something that this computer has kept for a page, or an empty text. */
  String recall(String key);

  void remember(String key, String value);

  /** Changes something about the player at this computer. */
  void act(String action, String value, Consumer<ActionResult> done);

  /** Strokes the animal of the open profile, or waters its garden. */
  void visit(boolean water, Consumer<ActionResult> done);

  /** Opens another page, or the card if it is null. */
  void open(CardPage page);

  void back();

  void close();

  void play(Sound sound);

  /** Why something did not work, in the language of the player. */
  String problem(ActionResult result);

  /** Tells the player something in a line at the bottom. */
  void say(String message, boolean bad);
}
