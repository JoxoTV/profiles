package net.crossprofiles.core.client;

import java.util.function.Consumer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;

/**
 * Everything a player can do with profiles. The backend and the local store both offer it.
 * No method waits: the callback runs later on the render thread.
 */
public interface ProfileGateway {

  void deleteComment(String commentId, Consumer<ActionResult> callback);

  /** Changes the text of your own comment. Its price and its reputation stay as they are. */
  void editComment(String commentId, String message, Consumer<ActionResult> callback);

  /** Moves a comment on your own profile to the top, or back to its place. Only one can be at the top. */
  void pinComment(String commentId, boolean pinned, Consumer<ActionResult> callback);

  /** Changes your own profile. A value that is null stays as it is. */
  void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback);

  /** Changes the dot and the text next to it. A value that is null stays as it is. */
  void setStatus(Presence presence, String text, Consumer<ActionResult> callback);

  /**
   * Sets your name on a platform. An empty name removes it.
   *
   * @param shown whether others see it on your card
   */
  void setLink(Platform platform, String name, boolean shown, Consumer<ActionResult> callback);

  /** @param birthday day and month, for example 12-24 */
  void setBirthday(String birthday, Consumer<ActionResult> callback);

  /** Picks up the reward of today. */
  void claimReward(Consumer<ActionResult> callback);

  void claimTask(DailyTask task, Consumer<ActionResult> callback);

  /** Counts something that the player did for a task. For visits, {@code profile} is the UUID of the player, otherwise null. */
  void progress(DailyTask task, String profile, Consumer<ActionResult> callback);

  /** Does something with the festivals, the animals, the garden, or the museum. {@link net.crossprofiles.core.shared.Extras} knows all actions. */
  void extra(String action, String value, Consumer<ActionResult> callback);

  /** Strokes the animal of a player. This can be your own one. */
  void stroke(String targetId, Consumer<ActionResult> callback);

  /** Waters the garden of another player. */
  void water(String targetId, Consumer<ActionResult> callback);

  void buy(Catalog catalog, String itemId, Consumer<ActionResult> callback);

  void equip(Catalog catalog, String itemId, Consumer<ActionResult> callback);

  /** Puts something on your list of wishes, or takes it off. */
  void setWish(Present present, boolean wished, Consumer<ActionResult> callback);

  /** Buys something for another player. */
  void give(String targetId, Present present, Consumer<ActionResult> callback);

  /** You have looked at the presents that waited for you. */
  void unpack(Consumer<ActionResult> callback);

  /** Exchanges a code for coins or for something from a shop. */
  void redeem(String code, Consumer<ActionResult> callback);

  void setCoins(int coins, Consumer<ActionResult> callback);

  void setRank(String targetId, String rank, Consumer<ActionResult> callback);

  /** Gives a badge to a player or takes it away. */
  void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback);

  /** Counts bugs that a player has found. A negative amount takes some back. */
  void addBugs(String targetId, int amount, Consumer<ActionResult> callback);
}
