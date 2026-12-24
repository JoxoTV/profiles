package net.crossprofiles.core.client;

import java.util.function.Consumer;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.Profile;

/**
 * Abstraction over the central backend and the local offline preview store.
 * All methods are asynchronous and must never be called in a way that blocks the render thread
 * after the callback is scheduled back onto it by the caller.
 */
public interface ProfileGateway {

  boolean isOfflinePreview();

  void ping(Consumer<Boolean> callback);

  void loadConfig(Consumer<EconomyConfig> callback);

  void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error);

  void heartbeat(int seconds, Consumer<ActionResult> callback);

  void giveRep(String targetId, int amount, Consumer<ActionResult> callback);

  void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback);

  void setRank(String targetId, String rank, Consumer<ActionResult> callback);

  /** Gives a badge to a player or takes it away. */
  void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback);

  void deleteComment(String commentId, Consumer<ActionResult> callback);

  void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback);

  void setCoins(int coins, Consumer<ActionResult> callback);

  void buyFrame(String frameId, Consumer<ActionResult> callback);

  void equipFrame(String frameId, Consumer<ActionResult> callback);

  void buyDecoration(String decorationId, Consumer<ActionResult> callback);

  void equipDecoration(String decorationId, Consumer<ActionResult> callback);
}
