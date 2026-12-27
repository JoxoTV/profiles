package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.shared.Audience;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.News;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Ranking;
import net.labymod.api.Laby;

/**
 * Talks to the server that all players share. The addon only uses it after the player has agreed.
 *
 * <p>Addon Store guideline: profiles, coins, comments, and frames can only be the same for everybody if one
 * server keeps them. This class sends the pass from LabyMod and the action that the player just started.
 */
public final class HttpProfileGateway implements ProfileGateway {

  private static final Gson GSON = new Gson();
  private final CrossProfilesAddon addon;
  private final ServerConnection connection;

  public HttpProfileGateway(CrossProfilesAddon addon) {
    this.addon = addon;
    this.connection = new ServerConnection(new ServerConnection.Game() {
      @Override
      public String address() {
        return addon.configuration().backendUrl().get();
      }

      @Override
      public UUID player() {
        return SessionIdentity.uuid();
      }

      @Override
      public String pass() {
        return SessionIdentity.pass();
      }

      @Override
      public void onRenderThread(Runnable task) {
        Laby.labyAPI().minecraft().executeOnRenderThread(task);
      }

      @Override
      public void warn(String message) {
        addon.logger().warn("{}", message);
      }

      @Override
      public void info(String message) {
        addon.logger().info("{}", message);
      }
    });
  }

  public void close() {
    this.connection.close();
  }

  ModerationClient moderation() {
    return new ModerationClient(this.connection);
  }

  /** Logs in if that is necessary, and reports whether the server answers. */
  public void connect(Consumer<Boolean> callback) {
    this.connection.connect(callback);
  }

  /** True only once after the very first login of the player. */
  public boolean takeFresh() {
    return this.connection.takeFresh();
  }

  public void logOut() {
    this.connection.forget();
  }

  // --- reading ---

  /** Only calls back if the backend has answered. */
  public void loadConfig(Consumer<EconomyConfig> callback) {
    this.connection.request("GET", "/v1/config", null, (status, body) -> {
      EconomyConfig config = status < 300 ? this.parse(body, EconomyConfig.class) : null;
      if (config != null) {
        callback.accept(config);
      }
    }, problem -> {
    });
  }

  public void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.connection.request("GET", "/v1/profiles/" + encode(idOrName), null, (status, body) -> {
      Profile profile = status < 300 ? this.parse(body, Profile.class) : null;
      if (profile == null) {
        error.accept(this.parseAction(status, body).error);
        return;
      }
      profile.bio = BioSanitizer.clean(profile.bio);
      success.accept(profile);
    }, error);
  }

  // --- actions ---

  /**
   * Reports playtime, which earns coins and keeps the streak.
   *
   * @param friends how many friends the player has in LabyMod, and {@code servers} on how many servers they have played. Both are for badges
   */
  public void heartbeat(int seconds, int friends, int servers, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("seconds", seconds);
    body.addProperty("friends", friends);
    body.addProperty("servers", servers);
    this.action("POST", "/v1/playtime/heartbeat", body, callback);
  }

  public void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("message", message);
    body.addProperty("coinCost", coinCost);
    body.addProperty("negative", negative);
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/comments", body, callback);
  }

  @Override
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.action("DELETE", "/v1/comments/" + encode(commentId), null, callback);
  }

  @Override
  public void editComment(String commentId, String message, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("message", message);
    this.action("PATCH", "/v1/comments/" + encode(commentId), body, callback);
  }

  @Override
  public void pinComment(String commentId, boolean pinned, Consumer<ActionResult> callback) {
    this.action(pinned ? "PUT" : "DELETE", "/v1/comments/" + encode(commentId) + "/pin", null, callback);
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("bio", bio);
    body.addProperty("favoriteName", favoriteName);
    this.action("PATCH", "/v1/me", body, callback);
  }

  @Override
  public void setStatus(Presence presence, String text, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("presence", presence == null ? null : presence.key());
    body.addProperty("text", text);
    this.action("PATCH", "/v1/me/status", body, callback);
  }

  @Override
  public void setLink(Platform platform, String name, boolean shown, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("name", name);
    body.addProperty("shown", shown);
    this.action("PUT", "/v1/me/links/" + platform.key(), body, callback);
  }

  @Override
  public void setBirthday(String birthday, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("birthday", birthday);
    this.action("PUT", "/v1/me/birthday", body, callback);
  }

  @Override
  public void claimReward(Consumer<ActionResult> callback) {
    this.action("POST", "/v1/me/reward", null, callback);
  }

  @Override
  public void claimTask(DailyTask task, Consumer<ActionResult> callback) {
    this.action("POST", "/v1/me/tasks/" + task.key() + "/claim", null, callback);
  }

  @Override
  public void progress(DailyTask task, String profile, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("profile", profile);
    this.action("POST", "/v1/me/tasks/" + task.key() + "/progress", body, callback);
  }

  @Override
  public void extra(String action, String value, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("action", action);
    body.addProperty("value", value);
    this.action("POST", "/v1/me/extras", body, callback);
  }

  @Override
  public void stroke(String targetId, Consumer<ActionResult> callback) {
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/stroke", null, callback);
  }

  @Override
  public void water(String targetId, Consumer<ActionResult> callback) {
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/water", null, callback);
  }

  @Override
  public void buy(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.action("POST", shopPath(catalog, itemId) + "/buy", null, callback);
  }

  @Override
  public void equip(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.action("POST", shopPath(catalog, itemId) + "/equip", null, callback);
  }

  @Override
  public void setWish(Present present, boolean wished, Consumer<ActionResult> callback) {
    this.action(wished ? "PUT" : "DELETE", "/v1/me/wishes/" + present.key(), null, callback);
  }

  @Override
  public void give(String targetId, Present present, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("item", present.key());
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/gifts", body, callback);
  }

  @Override
  public void unpack(Consumer<ActionResult> callback) {
    this.action("DELETE", "/v1/me/gifts", null, callback);
  }

  @Override
  public void redeem(String code, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("code", code);
    this.action("POST", "/v1/codes/redeem", body, callback);
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("coins", coins);
    this.action("POST", "/v1/me/coins", body, callback);
  }

  @Override
  public void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("rank", rank);
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/rank", body, callback);
  }

  @Override
  public void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback) {
    this.action(given ? "PUT" : "DELETE", "/v1/profiles/" + encode(targetId) + "/badges/" + encode(badgeId), null, callback);
  }

  @Override
  public void addBugs(String targetId, int amount, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("amount", amount);
    this.action("POST", "/v1/profiles/" + encode(targetId) + "/bugs", body, callback);
  }

  /** Answers a comment on your own profile. An empty text takes the answer away. */
  public void reply(String commentId, String message, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("message", message);
    this.action("PUT", "/v1/comments/" + encode(commentId) + "/reply", body, callback);
  }

  /** @param commentId the comment, or null for the whole profile */
  public void report(String commentId, String profileUuid, String reason, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("reason", reason);
    this.action("POST", commentId == null ? "/v1/profiles/" + encode(profileUuid) + "/report" : "/v1/comments/" + encode(commentId) + "/report", body, callback);
  }

  public void setBlocked(String uuid, boolean blocked, Consumer<ActionResult> callback) {
    this.action(blocked ? "PUT" : "DELETE", "/v1/me/blocked/" + encode(uuid), null, callback);
  }

  /**
   * Changes who may write comments. Everything that is null stays as it is.
   *
   * @param friends UUIDs of the friends in LabyMod. Only sent if nobody else may write comments
   */
  public void setPrivacy(Audience commentsFrom, List<String> friends, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("commentsFrom", commentsFrom == null ? null : commentsFrom.key());
    if (friends != null) {
      body.add("friends", GSON.toJsonTree(friends));
    }
    this.action("PATCH", "/v1/me/privacy", body, callback);
  }

  /** Only calls back if the server has answered. */
  public void loadRanking(Consumer<Ranking> callback) {
    this.connection.request("GET", "/v1/ranking", null, (status, body) -> {
      Ranking ranking = status < 300 ? this.parse(body, Ranking.class) : null;
      if (ranking != null) {
        callback.accept(ranking);
      }
    }, problem -> {
    });
  }

  /** Posts of the news in this language. Only calls back if the server has answered. */
  public void loadNews(String language, Consumer<List<News.Post>> callback) {
    this.connection.request("GET", "/v1/news?lang=" + encode(language), null, (status, body) -> {
      News.Post[] posts = status < 300 ? this.parse(body, News.Post[].class) : null;
      if (posts != null) {
        callback.accept(List.of(posts));
      }
    }, problem -> {
    });
  }

  /** Deletes everything that the server knows about the player. */
  public void deleteMe(Consumer<ActionResult> callback) {
    this.action("DELETE", "/v1/me", null, callback);
  }

  private static String shopPath(Catalog catalog, String itemId) {
    return "/v1/" + catalog.name().toLowerCase(Locale.ROOT) + "/" + encode(itemId);
  }

  private void action(String method, String path, JsonObject body, Consumer<ActionResult> callback) {
    this.connection.request(method, path, body, (status, answer) -> callback.accept(this.parseAction(status, answer)), problem -> {
      ActionResult result = ActionResult.failed(problem);
      result.unreachable = true;
      callback.accept(result);
    });
  }

  private ActionResult parseAction(int status, String body) {
    ActionResult result = this.parse(body, ActionResult.class);
    if (result == null) {
      result = new ActionResult();
    }
    result.ok = status < 300;
    if (!result.ok && result.error == null) {
      result.error = "request_failed";
    }
    return result;
  }

  private <T> T parse(String body, Class<T> type) {
    try {
      return GSON.fromJson(body, type);
    } catch (JsonParseException exception) {
      this.addon.logger().warn("The backend sent something unreadable: {}", exception.getMessage());
      return null;
    }
  }

  private static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
  }
}
