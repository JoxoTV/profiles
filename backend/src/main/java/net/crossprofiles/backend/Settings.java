package net.crossprofiles.backend;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;

/**
 * Settings of the backend. They come from the file profiles.properties or from environment variables,
 * which win if both are set. DEVELOPMENT.md lists the names.
 *
 * @param apiToken shared secret that the addon has to send, or an empty text for an open backend
 */
record Settings(
    int port,
    String host,
    String databasePath,
    String apiToken,
    String labyNetToken,
    int minHeartbeatMs,
    int maxHeartbeatSeconds,
    EconomyConfig economy
) {

  static Settings load(Map<String, String> environment, Path file) throws IOException {
    Map<String, String> values = new HashMap<>();
    if (Files.exists(file)) {
      Properties properties = new Properties();
      try (Reader reader = Files.newBufferedReader(file)) {
        properties.load(reader);
      }
      properties.forEach((name, value) -> values.put(name.toString(), value.toString()));
    }
    values.putAll(environment);
    return of(values);
  }

  static Settings of(Map<String, String> values) {
    EconomyConfig economy = new EconomyConfig();
    economy.startingCoins = number(values, "STARTING_COINS", economy.startingCoins);
    economy.coinsPerInterval = number(values, "COINS_PER_INTERVAL", economy.coinsPerInterval);
    economy.playtimeIntervalSeconds = Math.max(1, number(values, "PLAYTIME_INTERVAL_SECONDS", economy.playtimeIntervalSeconds));
    economy.commentCost = number(values, "COMMENT_COST", economy.commentCost);
    economy.bioMaxLength = number(values, "BIO_MAX_LENGTH", economy.bioMaxLength);
    economy.commentMaxLength = number(values, "COMMENT_MAX_LENGTH", economy.commentMaxLength);
    return new Settings(
        number(values, "PORT", 3000),
        values.getOrDefault("HOST", "0.0.0.0"),
        values.getOrDefault("DATABASE_PATH", "data/profiles.db"),
        values.getOrDefault("API_TOKEN", "").trim(),
        values.getOrDefault("LABY_NET_TOKEN", "").trim(),
        number(values, "MIN_HEARTBEAT_MS", 10_000),
        number(values, "MAX_HEARTBEAT_CREDIT_SECONDS", 90),
        economy
    );
  }

  private static int number(Map<String, String> values, String name, int fallback) {
    String value = values.getOrDefault(name, "").trim();
    if (value.isEmpty()) {
      return fallback;
    }
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException exception) {
      throw new IllegalArgumentException(name + " has to be a whole number, not \"" + value + "\"");
    }
  }
}
