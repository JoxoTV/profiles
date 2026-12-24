package net.crossprofiles.backend;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;

/** The HTTP interface. It reads requests, checks who sent them, and hands them to the {@link ProfileService}. */
final class ApiServer {

  private static final int MAX_BODY_BYTES = 32 * 1024;

  private interface Handler {
    Object handle(Request request);
  }

  /** One address. Parts in curly brackets stand for any text. */
  private record Route(String method, String[] path, Handler handler) {

    private boolean matches(String method, String[] requested) {
      if (!this.method.equals(method) || this.path.length != requested.length) {
        return false;
      }
      for (int i = 0; i < requested.length; i++) {
        if (!this.path[i].startsWith("{") && !this.path[i].equals(requested[i])) {
          return false;
        }
      }
      return true;
    }
  }

  private final ProfileService service;
  private final Settings settings;
  private final RateLimiter limiter;
  private final Gson gson = new Gson();
  private final List<Route> routes = new ArrayList<>();
  private final HttpServer server;
  private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

  ApiServer(ProfileService service, Settings settings, InstantSource clock) throws IOException {
    this.service = service;
    this.settings = settings;
    this.limiter = new RateLimiter(clock);
    this.addRoutes();
    // Connections that send nothing are closed after a while.
    System.setProperty("sun.net.httpserver.maxReqTime", "30");
    System.setProperty("sun.net.httpserver.maxRspTime", "30");
    this.server = HttpServer.create(new InetSocketAddress(settings.host(), settings.port()), 0);
    this.server.setExecutor(this.executor);
    this.server.createContext("/", this::answer);
  }

  void start() {
    this.server.start();
  }

  void stop() {
    this.server.stop(1);
    this.executor.shutdown();
  }

  int port() {
    return this.server.getAddress().getPort();
  }

  private void addRoutes() {
    this.route("GET", "/health", request -> Map.of("ok", true, "service", "profiles-backend"));
    this.route("GET", "/v1/config", request -> this.settings.economy());
    this.route("GET", "/v1/profiles/{id}", request -> this.service.profile(request.part(2), this.viewer(request)));
    this.route("POST", "/v1/profiles/{id}/comments", request -> {
      Player player = this.player(request, "comment", 10);
      Integer cost = request.has("coinCost") ? (Integer) request.number("coinCost", -1) : null;
      return this.service.postComment(player, request.part(2), request.text("message", ""), cost, request.flag("negative"));
    });
    this.route("DELETE", "/v1/comments/{id}", request ->
        this.service.deleteComment(this.player(request, "delete", 20), request.part(2)));
    this.route("POST", "/v1/playtime/heartbeat", request ->
        this.service.heartbeat(this.player(request, "heartbeat", 8), request.number("seconds", 0)));
    this.route("PATCH", "/v1/me", request -> {
      Player player = this.player(request, "edit", 20);
      return changed(this.service.updateSelf(player, request.text("bio", null), request.text("favoriteName", null)));
    });
    this.route("POST", "/v1/me/coins", request ->
        changed(this.service.setCoins(this.player(request, "founder", 60), request.number("coins", -1))));
    this.route("POST", "/v1/profiles/{id}/rank", request ->
        this.service.setRank(this.player(request, "founder", 60), request.part(2), request.text("rank", "")));
    this.route("PUT", "/v1/profiles/{id}/badges/{badge}", request ->
        this.service.setBadge(this.player(request, "founder", 60), request.part(2), request.part(4), true));
    this.route("DELETE", "/v1/profiles/{id}/badges/{badge}", request ->
        this.service.setBadge(this.player(request, "founder", 60), request.part(2), request.part(4), false));
    this.route("POST", "/v1/profiles/{id}/bugs", request ->
        this.service.addBugs(this.player(request, "founder", 60), request.part(2), request.number("amount", 1)));
    for (Catalog catalog : Catalog.values()) {
      String shop = "/v1/" + catalog.name().toLowerCase(Locale.ROOT);
      this.route("GET", shop, request -> catalog.items());
      this.route("POST", shop + "/{item}/buy", request ->
          this.service.buy(this.player(request, "buy", 10), catalog, request.part(2)));
      this.route("POST", shop + "/{item}/equip", request ->
          this.service.equip(this.player(request, "equip", 20), catalog, request.part(2)));
    }
  }

  private void route(String method, String path, Handler handler) {
    this.routes.add(new Route(method, path.substring(1).split("/"), handler));
  }

  private static ActionResult changed(ProfileModels.Profile profile) {
    ActionResult result = ActionResult.done();
    result.profile = profile;
    return result;
  }

  // --- who is asking ---

  /** The player who sent the request. Every kind of action has its own limit per minute. */
  private Player player(Request request, String action, int perMinute) {
    Player player = this.viewer(request);
    if (player == null) {
      throw new ApiException(401, "unauthorized", "Missing player identity headers");
    }
    if (!this.limiter.allow(action + ":" + player.uuid(), perMinute)) {
      throw new ApiException(429, "rate_limited", "Too many requests");
    }
    return player;
  }

  /** The player who sent the request, or null if it does not say so. */
  private Player viewer(Request request) {
    byte[] expected = this.settings.apiToken().getBytes(StandardCharsets.UTF_8);
    byte[] sent = request.header("X-Api-Token").getBytes(StandardCharsets.UTF_8);
    if (expected.length > 0 && !MessageDigest.isEqual(expected, sent)) {
      throw new ApiException(401, "unauthorized", "Invalid API token");
    }
    String rawUuid = request.header("X-Player-UUID");
    String name = request.header("X-Player-Name");
    if (rawUuid.isEmpty() || name.isEmpty()) {
      return null;
    }
    UUID uuid = ProfileModels.parseUuid(rawUuid);
    if (uuid == null || !PlayerNames.isValid(name)) {
      throw new ApiException(400, "invalid_identity", "Invalid player identity headers");
    }
    return new Player(uuid.toString(), name);
  }

  // --- transport ---

  private void answer(HttpExchange exchange) throws IOException {
    int status = 200;
    Object answer;
    try {
      answer = this.handle(exchange);
      status = "POST".equals(exchange.getRequestMethod()) && answer instanceof ProfileService.CommentReport ? 201 : 200;
    } catch (ApiException refused) {
      status = refused.status();
      answer = Map.of("error", refused.getMessage(), "code", refused.code());
    } catch (RuntimeException broken) {
      broken.printStackTrace();
      status = 500;
      answer = Map.of("error", "Internal server error", "code", "internal");
    }
    byte[] body = this.gson.toJson(answer).getBytes(StandardCharsets.UTF_8);
    try (exchange) {
      exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
      exchange.sendResponseHeaders(status, body.length);
      exchange.getResponseBody().write(body);
    }
  }

  private Object handle(HttpExchange exchange) throws IOException {
    Request request = new Request(exchange, this.body(exchange));
    for (Route route : this.routes) {
      if (route.matches(exchange.getRequestMethod(), request.path())) {
        return route.handler.handle(request);
      }
    }
    throw new ApiException(404, "not_found", "Unknown address");
  }

  private JsonObject body(HttpExchange exchange) throws IOException {
    byte[] bytes = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
    if (bytes.length > MAX_BODY_BYTES) {
      throw new ApiException(413, "too_large", "Request is too large");
    }
    if (bytes.length == 0) {
      return new JsonObject();
    }
    try {
      return this.gson.fromJson(new String(bytes, StandardCharsets.UTF_8), JsonObject.class);
    } catch (JsonParseException exception) {
      throw new ApiException(400, "invalid_json", "Invalid JSON body");
    }
  }
}
