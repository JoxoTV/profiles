package net.crossprofiles.discord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the whole setup against a small copy of Discord that remembers everything. */
class DiscordSetupTest {

  private static final Path ASSETS = Path.of("../../assets");
  private static final Path TEXTURES = Path.of("../../addon/core/src/main/resources/assets/profiles/textures/gui");

  private final Map<String, JsonArray> lists = new TreeMap<>();
  private final List<String> changes = new ArrayList<>();
  private final List<String> refused = new ArrayList<>();
  private HttpServer discord;
  private int servers = 1;
  private int nextId = 100;
  private boolean busy = true;

  @BeforeEach
  void start() throws IOException {
    this.discord = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    this.discord.createContext("/", this::answer);
    this.discord.start();
  }

  @AfterEach
  void stop() {
    this.discord.stop(0);
  }

  private void answer(HttpExchange exchange) throws IOException {
    String method = exchange.getRequestMethod();
    String path = exchange.getRequestURI().getPath();
    String sent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    int status = 200;
    JsonElement result = new JsonObject();
    if (!"Bot secret".equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
      status = 401;
    } else if (this.busy) {
      // Discord asks for a short break at the first request.
      this.busy = false;
      status = 429;
      result.getAsJsonObject().addProperty("retry_after", .01);
    } else if (this.refused.contains(path)) {
      status = 400;
    } else if (path.equals("/users/@me")) {
      result.getAsJsonObject().addProperty("id", "7");
    } else if (path.equals("/users/@me/guilds")) {
      JsonArray guilds = new JsonArray();
      for (int i = 0; i < this.servers; i++) {
        guilds.add(JsonParser.parseString("{\"id\":\"1\"}"));
      }
      result = guilds;
    } else if (method.equals("GET") && !path.equals("/guilds/1")) {
      result = this.lists.computeIfAbsent(path, key -> new JsonArray());
    } else if (method.equals("POST")) {
      this.changes.add(method + " " + path);
      JsonObject created = JsonParser.parseString(sent).getAsJsonObject();
      created.addProperty("id", Integer.toString(this.nextId++));
      created.addProperty("code", "profiles");
      created.add("author", JsonParser.parseString("{\"id\":\"7\"}"));
      if (path.endsWith("/emojis")) {
        created.addProperty("animated", created.get("image").getAsString().startsWith("data:image/gif"));
      }
      this.lists.computeIfAbsent(path, key -> new JsonArray()).add(created);
      result = created;
    }
    byte[] body = result.toString().getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
    exchange.close();
  }

  private DiscordSetup setup() {
    return new DiscordSetup(new DiscordApi("http://127.0.0.1:" + this.discord.getAddress().getPort(), "secret"), ASSETS, TEXTURES);
  }

  private JsonObject find(String list, String name) {
    for (JsonElement entry : this.lists.get(list)) {
      if (entry.getAsJsonObject().get("name").getAsString().equals(name)) {
        return entry.getAsJsonObject();
      }
    }
    throw new AssertionError("missing " + name);
  }

  @Test
  void buildsTheWholeServerAndChangesNothingTheSecondTime() throws Exception {
    DiscordSetup setup = this.setup();
    assertEquals("https://discord.gg/profiles", setup.run());
    assertEquals(List.of(), setup.open());
    assertEquals(ServerPlan.ROLES.size(), this.lists.get("/guilds/1/roles").size());
    assertEquals(50, this.lists.get("/guilds/1/emojis").size());
    assertEquals(4, this.lists.get("/guilds/1/auto-moderation/rules").size());
    int channels = ServerPlan.CATEGORIES.size();
    for (ServerPlan.Category category : ServerPlan.CATEGORIES) {
      channels += category.channels().size();
    }
    assertEquals(channels, this.lists.get("/guilds/1/channels").size());

    this.changes.clear();
    this.setup().run();
    this.changes.removeIf(change -> change.endsWith("/invites"));
    assertEquals(List.of(), this.changes);
  }

  @Test
  void onlyTheTeamSeesTheTeamChannels() throws Exception {
    this.setup().run();
    JsonArray rules = this.find("/guilds/1/channels", ServerPlan.TEAM_CHAT).getAsJsonArray("permission_overwrites");
    JsonObject everybody = rules.get(0).getAsJsonObject();
    assertEquals("1", everybody.get("id").getAsString());
    assertTrue((everybody.get("deny").getAsLong() & ServerPlan.VIEW) != 0);
    assertEquals(this.find("/guilds/1/roles", ServerPlan.FOUNDER).get("id"), rules.get(1).getAsJsonObject().get("id"));
    assertEquals(0, this.find("/guilds/1/channels", ServerPlan.CHAT).getAsJsonArray("permission_overwrites").size());
  }

  @Test
  void textsLinkToChannelsAndUseTheEmojis() throws Exception {
    this.setup().run();
    for (ServerPlan.Category category : ServerPlan.CATEGORIES) {
      for (ServerPlan.Channel channel : category.channels()) {
        if (!channel.message().isEmpty()) {
          String id = this.find("/guilds/1/channels", channel.name()).get("id").getAsString();
          String text = this.lists.get("/channels/" + id + "/messages").get(0).getAsJsonObject().get("content").getAsString();
          assertTrue(text.length() <= 2000, channel.name());
          assertFalse(text.contains("{") || text.matches("(?s).*(?<![<a]):[a-z]+:.*"), text);
        }
      }
    }
    String welcome = this.find("/guilds/1/channels", ServerPlan.WELCOME).get("id").getAsString();
    String text = this.lists.get("/channels/" + welcome + "/messages").get(0).getAsJsonObject().get("content").getAsString();
    assertTrue(text.contains("<a:wave:") && text.contains("<#" + this.find("/guilds/1/channels", "🎫・ticket").get("id").getAsString() + ">"), text);
  }

  @Test
  void refusedExtrasAreReported() throws Exception {
    this.refused.add("/guilds/1/onboarding");
    DiscordSetup setup = this.setup();
    setup.run();
    assertEquals(1, setup.open().size());
    assertTrue(setup.open().get(0).startsWith("questions for new members"));
  }

  @Test
  void neverChoosesBetweenSeveralServers() {
    this.servers = 2;
    assertThrows(IOException.class, () -> this.setup().run());
    assertEquals(List.of(), this.changes);
  }
}
