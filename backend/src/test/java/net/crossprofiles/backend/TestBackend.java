package net.crossprofiles.backend;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Backend with an empty database in the memory and a clock that only moves when a test says so. */
final class TestBackend implements InstantSource {

  static final Player ALICE = new Player("11111111-1111-4111-8111-111111111111", "Alice");
  static final Player BOB = new Player("22222222-2222-4222-8222-222222222222", "Bob");
  static final Player FOUNDER = new Player("33333333-3333-4333-8333-333333333333", "JoxoTV");
  /** Only the account directory knows this player. */
  static final Player STRANGER = new Player("44444444-4444-4444-8444-444444444444", "Stranger");

  final Database database = Database.open(":memory:");
  final Settings settings;
  final ProfileService service;
  private Instant now;

  TestBackend() {
    this(Map.of());
  }

  TestBackend(Map<String, String> changes) {
    this(Instant.parse("2026-01-10T12:00:00Z"), changes);
  }

  TestBackend(Instant now, Map<String, String> changes) {
    this.now = now;
    Map<String, String> values = new HashMap<>(Map.of("PORT", "0", "HOST", "127.0.0.1", "STARTING_COINS", "100", "MIN_HEARTBEAT_MS", "0"));
    values.putAll(changes);
    this.settings = Settings.of(values);
    PlayerDirectory directory = name -> name.equalsIgnoreCase(STRANGER.username()) || name.equals(STRANGER.uuid())
        ? Optional.of(STRANGER) : Optional.empty();
    this.service = new ProfileService(this.database, this.settings, directory, this);
  }

  @Override
  public Instant instant() {
    return this.now;
  }

  void wait(Duration time) {
    this.now = this.now.plus(time);
  }

  /** The player has been online for a moment, so they have a profile. */
  void join(Player... players) {
    for (Player player : players) {
      this.service.heartbeat(player, 1);
    }
  }

  void giveCoins(Player player, int coins) {
    this.database.update("UPDATE players SET coins = ? WHERE uuid = ?", coins, player.uuid());
  }

  int coins(Player player) {
    return this.service.profile(player.uuid(), player).coins;
  }
}
