package net.crossprofiles.backend;

import static net.crossprofiles.backend.TestBackend.ALICE;
import static net.crossprofiles.backend.TestBackend.BOB;
import static net.crossprofiles.backend.TestBackend.FOUNDER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Sends real requests and reads the answers with the same classes as the addon. */
class ApiServerTest {

  private final Gson gson = new Gson();
  private final HttpClient client = HttpClient.newHttpClient();
  private TestBackend backend;
  private ApiServer server;

  @BeforeEach
  void start() throws IOException {
    this.restart(Map.of());
  }

  private void restart(Map<String, String> settings) throws IOException {
    this.backend = new TestBackend(settings);
    this.server = new ApiServer(this.backend.service, this.backend.settings, this.backend);
    this.server.start();
  }

  @AfterEach
  void stop() {
    this.server.stop();
    this.backend.database.close();
  }

  private HttpResponse<String> send(String method, String path, Player player, String body, String... headers) throws Exception {
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + this.server.port() + path))
        .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
    if (player != null) {
      request.header("X-Player-UUID", player.uuid()).header("X-Player-Name", player.username());
    }
    if (headers.length > 0) {
      request.headers(headers);
    }
    return this.client.send(request.build(), HttpResponse.BodyHandlers.ofString());
  }

  private Profile profile(Player player, Player viewer) throws Exception {
    return this.gson.fromJson(this.send("GET", "/v1/profiles/" + player.uuid(), viewer, null).body(), Profile.class);
  }

  private void refused(int status, String code, HttpResponse<String> response) {
    ActionResult result = this.gson.fromJson(response.body(), ActionResult.class);
    assertEquals(status + " " + code, response.statusCode() + " " + result.code);
    assertFalse(result.error.isEmpty());
  }

  @Test
  void statusAndRulesAreOpen() throws Exception {
    assertEquals(200, this.send("GET", "/health", null, null).statusCode());
    EconomyConfig rules = this.gson.fromJson(this.send("GET", "/v1/config", null, null).body(), EconomyConfig.class);
    assertEquals(100, rules.bioMaxLength);
    assertEquals(100, rules.startingCoins);
    assertTrue(this.send("GET", "/v1/decorations", null, null).body().contains("{\"id\":\"suit\",\"price\":10000}"));
  }

  @Test
  void oneVisitFromTheFirstHeartbeatToTheShop() throws Exception {
    assertEquals(200, this.send("POST", "/v1/playtime/heartbeat", ALICE, "{\"seconds\":30}").statusCode());
    assertEquals(200, this.send("POST", "/v1/playtime/heartbeat", BOB, "{\"seconds\":30}").statusCode());
    HttpResponse<String> comment = this.send("POST", "/v1/profiles/%40Bob/comments", ALICE, "{\"message\":\"Hallo Bob\",\"coinCost\":20,\"negative\":true}");
    assertEquals(201, comment.statusCode());
    Profile bob = this.profile(BOB, ALICE);
    assertEquals("Hallo Bob", bob.comments.get(0).message);
    assertEquals(-4, bob.rep);
    assertEquals(80, bob.viewer.coins);
    assertEquals(null, bob.coins);
    assertEquals(200, this.send("DELETE", "/v1/comments/" + bob.comments.get(0).id, BOB, null).statusCode());

    this.backend.giveCoins(ALICE, 4000);
    assertEquals(200, this.send("POST", "/v1/decorations/kasa/buy", ALICE, null).statusCode());
    assertEquals("kasa", this.profile(ALICE, ALICE).equippedDecoration);
    assertEquals(200, this.send("POST", "/v1/decorations/none/equip", ALICE, null).statusCode());
    this.refused(400, "not_owned", this.send("POST", "/v1/frames/stone/equip", ALICE, null));
    this.refused(404, "unknown_frame", this.send("POST", "/v1/frames/lava/buy", ALICE, null));
  }

  @Test
  void aChangedProfileComesBackInTheAnswer() throws Exception {
    HttpResponse<String> response = this.send("PATCH", "/v1/me", ALICE, "{\"bio\":\"Hi \\u00e4\",\"favoriteName\":\"@Stranger\"}");
    ActionResult result = this.gson.fromJson(response.body(), ActionResult.class);
    assertEquals("Hi ä", result.profile.bio);
    assertEquals("Stranger", result.profile.favorite.username);
  }

  @Test
  void onlyTheFounderManagesPlayers() throws Exception {
    this.backend.join(BOB);
    assertEquals(200, this.send("POST", "/v1/me/coins", FOUNDER, "{\"coins\":5000}").statusCode());
    assertEquals(200, this.send("POST", "/v1/profiles/Bob/rank", FOUNDER, "{\"rank\":\"VIP\"}").statusCode());
    assertEquals(200, this.send("DELETE", "/v1/profiles/Bob/badges/og", FOUNDER, null).statusCode());
    assertEquals("VIP", this.profile(BOB, null).rank);
    assertTrue(this.profile(BOB, null).badges.isEmpty());
    assertEquals(200, this.send("PUT", "/v1/profiles/Bob/badges/custom%3Afire%3ABester%20Builder", FOUNDER, null).statusCode());
    assertEquals(List.of("custom:fire:Bester Builder"), this.profile(BOB, null).badges);
    assertEquals(200, this.send("DELETE", "/v1/profiles/Bob/badges/custom%3Afire%3A", FOUNDER, null).statusCode());
    assertEquals(200, this.send("PUT", "/v1/profiles/Bob/badges/OG", FOUNDER, null).statusCode());
    assertTrue(this.send("POST", "/v1/profiles/Bob/bugs", FOUNDER, "{\"amount\":5}").body().contains("\"bugs\":5"));
    assertEquals(List.of("og", "bughunter2"), this.profile(BOB, null).badges);
    this.refused(403, "forbidden", this.send("POST", "/v1/profiles/Bob/rank", ALICE, "{\"rank\":\"VIP\"}"));
  }

  @Test
  void brokenRequestsAreRefused() throws Exception {
    this.refused(401, "unauthorized", this.send("POST", "/v1/frames/stone/buy", null, null));
    this.refused(400, "invalid_identity", this.send("PATCH", "/v1/me", new Player("abc", "Alice"), "{}"));
    this.refused(400, "invalid_json", this.send("PATCH", "/v1/me", ALICE, "{not-json"));
    this.refused(400, "invalid_json", this.send("PATCH", "/v1/me", ALICE, "{\"bio\":[1]}"));
    this.refused(400, "invalid_number", this.send("POST", "/v1/playtime/heartbeat", ALICE, "{\"seconds\":\"viele\"}"));
    this.refused(413, "too_large", this.send("PATCH", "/v1/me", ALICE, "{\"bio\":\"" + "a".repeat(40_000) + "\"}"));
    this.refused(404, "not_found", this.send("GET", "/v1/nothing", ALICE, null));
  }

  @Test
  void tooManyRequestsAreRefused() throws Exception {
    for (int i = 0; i < 10; i++) {
      this.send("POST", "/v1/frames/stone/buy", ALICE, null);
    }
    this.refused(429, "rate_limited", this.send("POST", "/v1/frames/stone/buy", ALICE, null));
    assertEquals(200, this.send("POST", "/v1/frames/default_gray/equip", ALICE, null).statusCode());
  }

  @Test
  void aTokenLocksTheBackend() throws Exception {
    this.stop();
    this.restart(Map.of("API_TOKEN", "geheim"));
    this.refused(401, "unauthorized", this.send("GET", "/v1/profiles/Stranger", null, null));
    HttpResponse<String> response = this.send("GET", "/v1/profiles/Stranger", null, null, "X-Api-Token", "geheim");
    assertEquals("Stranger", this.gson.fromJson(response.body(), JsonObject.class).get("username").getAsString());
  }
}
