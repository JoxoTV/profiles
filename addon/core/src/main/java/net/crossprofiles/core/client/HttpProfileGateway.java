package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.labymod.api.Laby;

/**
 * Async HTTP client for the central Cross Profiles backend.
 * Requests run on a dedicated executor so the Minecraft render thread never waits.
 *
 * <p>Addon Store guideline: this class talks to the configured backend because
 * cross-server profiles, coins, reputation, comments and frames cannot work offline
 * across servers. It sends only the viewing player's UUID/name and the profile
 * action the player just triggered.
 */
public final class HttpProfileGateway implements ProfileGateway {

  private static final Gson GSON = new Gson();

  private final CrossProfilesAddon addon;
  private final HttpClient httpClient;
  private final ExecutorService executor;

  public HttpProfileGateway(CrossProfilesAddon addon) {
    this.addon = addon;
    this.executor = Executors.newFixedThreadPool(2, runnable -> {
      Thread thread = new Thread(runnable, "crossprofiles-http");
      thread.setDaemon(true);
      return thread;
    });
    this.httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(3))
        .executor(this.executor)
        .build();
  }

  @Override
  public boolean isOfflinePreview() {
    return false;
  }

  @Override
  public void ping(Consumer<Boolean> callback) {
    this.executor.execute(() -> {
      boolean ok = false;
      try {
        HttpResponse<String> response = this.send("GET", "/health", null, false);
        ok = response.statusCode() >= 200 && response.statusCode() < 300;
      } catch (Exception ignored) {
        ok = false;
      }
      boolean result = ok;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(result));
    });
  }

  @Override
  public void loadConfig(Consumer<EconomyConfig> callback) {
    this.get("/v1/config", EconomyConfig.class, callback, EconomyConfig::new);
  }

  @Override
  public void loadFrames(Consumer<List<FrameInfo>> callback) {
    this.executor.execute(() -> {
      List<FrameInfo> frames = FrameCatalogFallback.frames();
      try {
        HttpResponse<String> response = this.send("GET", "/v1/frames", null, false);
        if (response.statusCode() < 300) {
          JsonObject object = GSON.fromJson(response.body(), JsonObject.class);
          frames = net.crossprofiles.core.ui.FrameCatalog.onlyKnown(
              GSON.fromJson(object.get("frames"), new TypeToken<List<FrameInfo>>() {
              }.getType())
          );
        }
      } catch (Exception exception) {
        this.addon.logger().warn("Failed to load frames: {}", exception.getMessage());
      }
      List<FrameInfo> result = frames;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(result));
    });
  }

  @Override
  public void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.executor.execute(() -> {
      try {
        String encoded = URLEncoder.encode(idOrName, StandardCharsets.UTF_8);
        HttpResponse<String> response = this.send("GET", "/v1/profiles/" + encoded, null, true);
        if (response.statusCode() >= 300) {
          String message = this.errorMessage(response.body());
          Laby.labyAPI().minecraft().executeOnRenderThread(() -> error.accept(message));
          return;
        }
        Profile profile = GSON.fromJson(response.body(), Profile.class);
        if (profile != null) {
          profile.bio = BioSanitizer.clean(profile.bio);
        }
        Laby.labyAPI().minecraft().executeOnRenderThread(() -> success.accept(profile));
      } catch (Exception exception) {
        Laby.labyAPI().minecraft().executeOnRenderThread(
            () -> error.accept(exception.getMessage() == null ? "offline" : exception.getMessage())
        );
      }
    });
  }

  @Override
  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("seconds", seconds);
    this.postAction("/v1/playtime/heartbeat", body, callback);
  }

  @Override
  public void giveRep(String targetId, int amount, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("amount", amount);
    this.postAction("/v1/profiles/" + encode(targetId) + "/rep", body, callback);
  }

  @Override
  public void postComment(String targetId, String message, int coinCost, Consumer<ActionResult> callback) {
    this.postComment(targetId, message, coinCost, false, callback);
  }

  @Override
  public void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("message", message);
    body.addProperty("coinCost", coinCost);
    body.addProperty("negative", negative);
    int delta = (coinCost / 5) * (negative ? -1 : 1);
    body.addProperty("repDelta", delta);
    this.postAction("/v1/profiles/" + encode(targetId) + "/comments", body, callback);
  }

  @Override
  public void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("rank", rank);
    this.postAction("/v1/profiles/" + encode(targetId) + "/rank", body, callback);
  }

  @Override
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.executor.execute(() -> {
      ActionResult result = new ActionResult();
      try {
        HttpResponse<String> response = this.send("DELETE", "/v1/comments/" + encode(commentId), null, true);
        result = this.parseAction(response);
      } catch (Exception exception) {
        result.ok = false;
        result.error = exception.getMessage();
      }
      ActionResult done = result;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(done));
    });
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    if (bio != null) {
      body.addProperty("bio", bio);
    }
    if (favoriteName != null) {
      body.addProperty("favoriteName", favoriteName);
    }
    this.executor.execute(() -> {
      ActionResult result = new ActionResult();
      try {
        HttpResponse<String> response = this.send("PUT", "/v1/me", GSON.toJson(body), true);
        result = this.parseAction(response);
        if (result.ok) {
          result.profile = GSON.fromJson(response.body(), Profile.class);
        }
      } catch (Exception exception) {
        result.ok = false;
        result.error = exception.getMessage();
      }
      ActionResult done = result;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(done));
    });
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    JsonObject body = new JsonObject();
    body.addProperty("coins", coins);
    this.executor.execute(() -> {
      ActionResult result = new ActionResult();
      try {
        HttpResponse<String> response = this.send("POST", "/v1/me/coins", GSON.toJson(body), true);
        result = this.parseAction(response);
        if (result.ok) {
          result.profile = GSON.fromJson(response.body(), Profile.class);
        }
      } catch (Exception exception) {
        result.ok = false;
        result.error = exception.getMessage();
      }
      ActionResult done = result;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(done));
    });
  }

  @Override
  public void buyFrame(String frameId, Consumer<ActionResult> callback) {
    this.postAction("/v1/frames/" + encode(frameId) + "/buy", new JsonObject(), callback);
  }

  @Override
  public void equipFrame(String frameId, Consumer<ActionResult> callback) {
    this.postAction("/v1/frames/" + encode(frameId) + "/equip", new JsonObject(), callback);
  }

  private void postAction(String path, JsonObject body, Consumer<ActionResult> callback) {
    this.executor.execute(() -> {
      ActionResult result = new ActionResult();
      try {
        HttpResponse<String> response = this.send("POST", path, GSON.toJson(body), true);
        result = this.parseAction(response);
      } catch (Exception exception) {
        result.ok = false;
        result.error = exception.getMessage();
      }
      ActionResult done = result;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(done));
    });
  }

  private <T> void get(String path, Class<T> type, Consumer<T> callback, java.util.function.Supplier<T> fallback) {
    this.executor.execute(() -> {
      T value = fallback.get();
      try {
        HttpResponse<String> response = this.send("GET", path, null, false);
        if (response.statusCode() < 300) {
          value = GSON.fromJson(response.body(), type);
        }
      } catch (Exception exception) {
        this.addon.logger().warn("GET {} failed: {}", path, exception.getMessage());
      }
      T result = value;
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(result));
    });
  }

  private HttpResponse<String> send(String method, String path, String body, boolean auth) throws Exception {
    String base = this.addon.configuration().backendUrl().get();
    if (base.endsWith("/")) {
      base = base.substring(0, base.length() - 1);
    }
    HttpRequest.Builder builder = HttpRequest.newBuilder()
        .uri(URI.create(base + path))
        .timeout(Duration.ofSeconds(6))
        .header("Accept", "application/json");
    if (auth) {
      UUID uuid = SessionIdentity.uuid();
      builder.header("X-Player-UUID", uuid == null ? "" : uuid.toString());
      builder.header("X-Player-Name", SessionIdentity.name());
      String token = this.addon.configuration().apiToken().get();
      if (token != null && !token.isEmpty()) {
        builder.header("X-Api-Token", token);
      }
    }
    if (body != null) {
      builder.header("Content-Type", "application/json");
      builder.method(method, HttpRequest.BodyPublishers.ofString(body));
    } else if ("DELETE".equals(method) || "PATCH".equals(method) || "PUT".equals(method) || "POST".equals(method)) {
      builder.method(method, HttpRequest.BodyPublishers.noBody());
    } else {
      builder.method(method, HttpRequest.BodyPublishers.noBody());
    }
    return this.httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
  }

  private ActionResult parseAction(HttpResponse<String> response) {
    ActionResult result = GSON.fromJson(response.body(), ActionResult.class);
    if (result == null) {
      result = new ActionResult();
    }
    result.ok = response.statusCode() >= 200 && response.statusCode() < 300;
    if (!result.ok && (result.error == null || result.error.isEmpty())) {
      result.error = this.errorMessage(response.body());
    }
    return result;
  }

  private String errorMessage(String body) {
    try {
      JsonObject object = GSON.fromJson(body, JsonObject.class);
      if (object != null && object.has("error")) {
        return object.get("error").getAsString();
      }
    } catch (Exception ignored) {
      // Fall through to the raw body.
    }
    return body == null || body.isEmpty() ? "request_failed" : body;
  }

  private static String encode(String value) {
    return URLEncoder.encode(value, StandardCharsets.UTF_8);
  }

  private static final class FrameCatalogFallback {
    private static List<FrameInfo> frames() {
      return net.crossprofiles.core.ui.FrameCatalog.all();
    }
  }
}
