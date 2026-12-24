package net.crossprofiles.backend;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;

/** Asks Laby.net first and Mojang second. Answers are kept for one minute, also the ones that found nobody. */
final class MojangDirectory implements PlayerDirectory {

  private static final Duration TIMEOUT = Duration.ofSeconds(5);
  private static final long KEEP_MS = 60_000L;
  private static final int MAX_ENTRIES = 512;

  private record Answer(Optional<Player> player, long until) {
  }

  private final Gson gson = new Gson();
  private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
  private final String labyNetToken;
  private final Map<String, Answer> cache = new LinkedHashMap<>() {
    private static final long serialVersionUID = 1L;

    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Answer> eldest) {
      return this.size() > MAX_ENTRIES;
    }
  };

  MojangDirectory(String labyNetToken) {
    this.labyNetToken = labyNetToken;
  }

  @Override
  public Optional<Player> find(String nameOrUuid) {
    UUID uuid = ProfileModels.parseUuid(nameOrUuid);
    if (uuid == null && !PlayerNames.isValid(nameOrUuid)) {
      return Optional.empty();
    }
    String key = uuid == null ? nameOrUuid.toLowerCase(Locale.ROOT) : uuid.toString();
    synchronized (this.cache) {
      Answer known = this.cache.get(key);
      if (known != null && known.until > System.currentTimeMillis()) {
        return known.player;
      }
    }
    Optional<Player> player = this.ask("https://laby.net/api/v3/user/" + key + "/uuid", "uuid", this.labyNetToken);
    if (player.isEmpty()) {
      player = this.ask(uuid == null
          ? "https://api.minecraftservices.com/minecraft/profile/lookup/name/" + key
          : "https://sessionserver.mojang.com/session/minecraft/profile/" + key.replace("-", ""), "id", "");
    }
    synchronized (this.cache) {
      this.cache.put(key, new Answer(player, System.currentTimeMillis() + KEEP_MS));
    }
    return player;
  }

  private Optional<Player> ask(String url, String uuidField, String token) {
    HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
        .timeout(TIMEOUT)
        .header("Accept", "application/json")
        .header("User-Agent", "CrossProfiles/1.0 (LabyMod addon backend)");
    if (!token.isEmpty()) {
      request.header("Authorization", "Bearer " + token);
    }
    try {
      HttpResponse<String> response = this.client.send(request.build(), HttpResponse.BodyHandlers.ofString());
      JsonObject body = response.statusCode() == 200 ? this.gson.fromJson(response.body(), JsonObject.class) : null;
      if (body == null || !body.has(uuidField) || !body.has("name")) {
        return Optional.empty();
      }
      UUID uuid = ProfileModels.parseUuid(body.get(uuidField).getAsString());
      return uuid == null ? Optional.empty() : Optional.of(new Player(uuid.toString(), body.get("name").getAsString()));
    } catch (IOException | JsonParseException | IllegalStateException | UnsupportedOperationException exception) {
      return Optional.empty();
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      return Optional.empty();
    }
  }
}
