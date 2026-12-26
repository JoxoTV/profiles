package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Logs in to the server and sends requests. Everything runs in the background, so the game never waits. All methods and
 * callbacks belong to the render thread.
 */
public final class ServerConnection {

  /** What the connection needs from the game. */
  public interface Game {

    /** Address of the server, for example https://api.example.com. */
    String address();

    UUID player();

    /** The pass from LabyMod that proves who is playing, or null while LabyMod is not connected. */
    String pass();

    void onRenderThread(Runnable task);

    void warn(String message);

    void info(String message);
  }

  public interface Answer {
    void accept(int status, String body);
  }

  /** Answer to a login. {@code fresh} is true if the server has seen this player for the first time. */
  private static final class Session {
    private String session;
    private String uuid;
    private boolean fresh;
  }

  private static final Gson GSON = new Gson();
  private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
  private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(6);
  private static final int UNAUTHORIZED = 401;

  private final Game game;
  // The client has its own threads. With a shared pool, waiting requests could block each other. It never follows the
  // server to another address, because the pass must not go anywhere else.
  private final HttpClient client = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).build();
  private final ExecutorService executor = Executors.newFixedThreadPool(2, task -> {
    Thread thread = new Thread(task, "crossprofiles-http");
    thread.setDaemon(true);
    return thread;
  });
  private Session session;
  /** The last problem with the login, so the log does not fill with the same line. */
  private String problem = "";
  private volatile boolean closed;

  public ServerConnection(Game game) {
    this.game = game;
  }

  public void close() {
    this.closed = true;
    this.executor.shutdownNow();
    this.client.shutdownNow();
  }

  /** Logs in if that is necessary, and reports whether the server answers. */
  public void connect(Consumer<Boolean> callback) {
    if (this.loggedIn()) {
      this.send("GET", "/health", null, (status, body) -> callback.accept(status < 300), problem -> callback.accept(false));
      return;
    }
    this.session = null;
    String pass = this.game.pass();
    if (pass == null) {
      this.refused("LabyMod has no pass for this account yet");
      callback.accept(false);
      return;
    }
    JsonObject login = new JsonObject();
    login.addProperty("token", pass);
    this.send("POST", "/v1/login", login, (status, body) -> {
      this.session = status < 300 ? parse(body) : null;
      if (this.loggedIn()) {
        if (!this.problem.isEmpty()) {
          this.game.info("Logged in to the server");
        }
        this.problem = "";
      } else {
        this.refused("the server answered with " + status);
      }
      callback.accept(this.loggedIn());
    }, problem -> callback.accept(false));
  }

  private void refused(String reason) {
    if (!reason.equals(this.problem)) {
      this.problem = reason;
      this.game.warn("Not logged in: " + reason);
    }
  }

  /** True only once after the first login of a player, so their texts can move to the server. */
  public boolean takeFresh() {
    boolean fresh = this.session != null && this.session.fresh;
    if (fresh) {
      this.session.fresh = false;
    }
    return fresh;
  }

  public void forget() {
    this.session = null;
  }

  /** Players can change their account while the game runs. Then the session belongs to somebody else. */
  private boolean loggedIn() {
    UUID player = this.game.player();
    return this.session != null && this.session.session != null && player != null && player.toString().equals(this.session.uuid);
  }

  private static Session parse(String body) {
    try {
      return GSON.fromJson(body, Session.class);
    } catch (JsonParseException exception) {
      return null;
    }
  }

  /** Sends one request. If the session is over, it logs in again and repeats the request once. */
  public void request(String method, String path, JsonObject body, Answer answer, Consumer<String> unreachable) {
    if (!this.loggedIn()) {
      this.repeat(method, path, body, answer, unreachable);
      return;
    }
    this.send(method, path, body, (status, text) -> {
      if (status == UNAUTHORIZED) {
        this.session = null;
        this.repeat(method, path, body, answer, unreachable);
      } else {
        answer.accept(status, text);
      }
    }, unreachable);
  }

  private void repeat(String method, String path, JsonObject body, Answer answer, Consumer<String> unreachable) {
    this.connect(connected -> {
      if (connected) {
        this.send(method, path, body, answer, unreachable);
      } else {
        unreachable.accept("no login");
      }
    });
  }

  /** Exactly one of the two callbacks runs on the render thread afterwards. */
  private void send(String method, String path, JsonObject body, Answer answer, Consumer<String> unreachable) {
    if (this.closed) {
      return;
    }
    HttpRequest request;
    try {
      request = this.build(method, path, body);
    } catch (IllegalArgumentException exception) {
      this.game.warn(exception.getMessage());
      unreachable.accept(exception.getMessage());
      return;
    }
    this.executor.execute(() -> {
      Runnable result;
      try {
        HttpResponse<String> response = this.client.send(request, HttpResponse.BodyHandlers.ofString());
        result = () -> answer.accept(response.statusCode(), response.body());
      } catch (IOException exception) {
        String problem = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
        this.game.warn(method + " " + path + " failed: " + problem);
        result = () -> unreachable.accept(problem);
      } catch (InterruptedException exception) {
        // The addon is shutting down.
        return;
      }
      if (!this.closed) {
        this.game.onRenderThread(result);
      }
    });
  }

  private HttpRequest build(String method, String path, JsonObject body) {
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(this.base() + path)).timeout(REQUEST_TIMEOUT).header("Accept", "application/json");
    if (this.session != null) {
      request.header("Authorization", "Bearer " + this.session.session);
    }
    if (body == null) {
      return request.method(method, BodyPublishers.noBody()).build();
    }
    return request.header("Content-Type", "application/json").method(method, BodyPublishers.ofString(GSON.toJson(body))).build();
  }

  /** Without encryption, others could read the pass on its way. Only a server on this computer does not need it. */
  private String base() {
    String url = this.game.address();
    String base = url == null ? "" : url.trim();
    if (base.endsWith("/")) {
      base = base.substring(0, base.length() - 1);
    }
    if (!base.startsWith("https://") && !base.matches("http://(localhost|127\\.0\\.0\\.1)(:\\d+)?")) {
      throw new IllegalArgumentException("The address of the server has to start with https://");
    }
    return base;
  }
}
