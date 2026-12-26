package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.labymod.api.Laby;

/**
 * Talks to the backend that all players share. Requests run in the background, so the game never waits for them.
 *
 * <p>Addon Store guideline: profiles, coins, comments, and frames can only be the same on every server if one
 * backend keeps them. This class sends the UUID and name of the player and the action that they just started.
 */
public final class HttpProfileGateway implements ProfileGateway {

  private static final Gson GSON = new Gson();
  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
  private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(6);

  private final CrossProfilesAddon addon;
  // The client has its own threads. With a shared pool, waiting requests could block each other.
  private final HttpClient client = HttpClient.newBuilder()
      .connectTimeout(CONNECT_TIMEOUT)
      .followRedirects(HttpClient.Redirect.NORMAL)
      .build();
  private final ExecutorService executor = Executors.newFixedThreadPool(2, task -> {
    Thread thread = new Thread(task, "crossprofiles-http");
    thread.setDaemon(true);
    return thread;
  });
  private volatile boolean closed;

  public HttpProfileGateway(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  public void close() {
    this.closed = true;
    this.executor.shutdownNow();
    this.client.shutdownNow();
  }

  // --- reading ---

  /** Reports whether the backend answers. */
  public void ping(Consumer<Boolean> callback) {
    this.request("GET", "/health", null, (status, body) -> callback.accept(status < 300), problem -> callback.accept(false));
  }

  /** Only calls back if the backend has answered. */
  public void loadConfig(Consumer<EconomyConfig> callback) {
    this.request("GET", "/v1/config", null, (status, body) -> {
      EconomyConfig config = status < 300 ? this.parse(body, EconomyConfig.class) : null;
      if (config != null) {
        callback.accept(config);
      }
    }, problem -> {
    });
  }

  public void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.request("GET", "/v1/profiles/" + encode(idOrName), null, (status, body) -> {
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

  @Override
  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("seconds", seconds);
    this.action("POST", "/v1/playtime/heartbeat", body, callback);
  }

  @Override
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
  public void setLink(Platform platform, String name, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("name", name);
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

  private static String shopPath(Catalog catalog, String itemId) {
    return "/v1/" + catalog.name().toLowerCase(Locale.ROOT) + "/" + encode(itemId);
  }

  private void action(String method, String path, JsonObject body, Consumer<ActionResult> callback) {
    this.request(method, path, body, (status, answer) -> callback.accept(this.parseAction(status, answer)), problem -> {
      ActionResult result = ActionResult.failed(problem);
      result.unreachable = true;
      callback.accept(result);
    });
  }

  // --- transport ---

  private interface Answer {
    void accept(int status, String body);
  }

  /** Sends one request in the background. Exactly one of the two callbacks runs on the render thread afterwards. */
  private void request(String method, String path, JsonObject body, Answer answer, Consumer<String> unreachable) {
    if (this.closed) {
      return;
    }
    this.executor.execute(() -> {
      Runnable result;
      try {
        HttpResponse<String> response = this.client.send(this.build(method, path, body), HttpResponse.BodyHandlers.ofString());
        result = () -> answer.accept(response.statusCode(), response.body());
      } catch (IOException | IllegalArgumentException exception) {
        String problem = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
        this.addon.logger().warn("{} {} failed: {}", method, path, problem);
        result = () -> unreachable.accept(problem);
      } catch (InterruptedException exception) {
        // The addon is shutting down.
        return;
      }
      if (!this.closed) {
        Laby.labyAPI().minecraft().executeOnRenderThread(result);
      }
    });
  }

  private HttpRequest build(String method, String path, JsonObject body) {
    UUID uuid = SessionIdentity.uuid();
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(this.base() + path))
        .timeout(REQUEST_TIMEOUT)
        .header("Accept", "application/json")
        .header("X-Player-UUID", uuid == null ? "" : uuid.toString())
        .header("X-Player-Name", SessionIdentity.name());
    String token = this.addon.configuration().apiToken().get();
    if (token != null && !token.isEmpty()) {
      request.header("X-Api-Token", token);
    }
    if (body == null) {
      return request.method(method, BodyPublishers.noBody()).build();
    }
    return request.header("Content-Type", "application/json").method(method, BodyPublishers.ofString(GSON.toJson(body))).build();
  }

  private String base() {
    String url = this.addon.configuration().backendUrl().get();
    String base = url == null ? "" : url.trim();
    if (!base.startsWith("http://") && !base.startsWith("https://")) {
      throw new IllegalArgumentException("The address of the backend must start with http:// or https://");
    }
    return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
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
