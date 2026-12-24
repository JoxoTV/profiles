package net.crossprofiles.backend;

import java.time.InstantSource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.RankCatalog;

/** All database queries. The rules for them are in {@link ProfileService}. */
final class PlayerStore {

  private final Database database;
  private final InstantSource clock;
  private final int startingCoins;

  PlayerStore(Database database, InstantSource clock, int startingCoins) {
    this.database = database;
    this.clock = clock;
    this.startingCoins = startingCoins;
  }

  // --- players ---

  Optional<PlayerRow> byUuid(String uuid) {
    return this.database.first("SELECT * FROM players WHERE uuid = ?", PlayerRow::read, uuid);
  }

  Optional<PlayerRow> byName(String username) {
    return this.database.first("SELECT * FROM players WHERE username_lower = ?", PlayerRow::read, lower(username));
  }

  PlayerRow require(String uuid) {
    return this.byUuid(uuid).orElseThrow(ApiException::profileNotFound);
  }

  /** The stored player with their current name. Somebody new gets a profile with the starting coins. */
  PlayerRow ensure(Player player) {
    return this.database.transaction(() -> {
      Optional<PlayerRow> stored = this.byUuid(player.uuid());
      if (stored.isPresent() && stored.get().username().equals(player.username())) {
        return stored.get();
      }
      // Names can move to another account. The old owner keeps the profile under a neutral name.
      this.byName(player.username()).filter(other -> !other.uuid().equals(player.uuid()))
          .ifPresent(other -> this.rename(other.uuid(), "user_" + other.uuid().substring(0, 8)));
      if (stored.isPresent()) {
        this.rename(player.uuid(), player.username());
      } else {
        long now = this.clock.millis();
        this.database.update("""
            INSERT INTO players (uuid, username, username_lower, rank, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)""",
            player.uuid(), player.username(), lower(player.username()), RankCatalog.defaultRank(player.username()), now, now);
        this.addCoins(player.uuid(), this.startingCoins, "starting_coins");
      }
      return this.require(player.uuid());
    });
  }

  private void rename(String uuid, String username) {
    this.database.update("UPDATE players SET username = ?, username_lower = ? WHERE uuid = ?", username, lower(username), uuid);
  }

  void setTexts(String uuid, String bio, String favoriteUuid, String favoriteName) {
    this.database.update("UPDATE players SET bio = ?, favorite_uuid = ?, favorite_name = ?, updated_at = ? WHERE uuid = ?",
        bio, favoriteUuid, favoriteName, this.clock.millis(), uuid);
  }

  void setRank(String uuid, String rank) {
    this.database.update("UPDATE players SET rank = ?, updated_at = ? WHERE uuid = ?", rank, this.clock.millis(), uuid);
  }

  void addPlaytime(String uuid, int seconds, int uncreditedSeconds, String today, int streak) {
    this.database.update("""
        UPDATE players SET total_playtime_seconds = total_playtime_seconds + ?, uncredited_seconds = ?,
          last_heartbeat_at = ?, last_active_date = ?, streak = ? WHERE uuid = ?""",
        seconds, uncreditedSeconds, this.clock.millis(), today, streak, uuid);
  }

  void setBugs(String uuid, int bugs) {
    this.database.update("UPDATE players SET bugs = ? WHERE uuid = ?", bugs, uuid);
  }

  void addRep(String uuid, int rep) {
    this.database.update("UPDATE players SET rep = rep + ? WHERE uuid = ?", rep, uuid);
  }

  /** Changes the balance and writes down why. */
  void addCoins(String uuid, int coins, String reason) {
    this.database.update("UPDATE players SET coins = coins + ? WHERE uuid = ?", coins, uuid);
    this.database.update("INSERT INTO coin_ledger (uuid, delta, reason, created_at) VALUES (?, ?, ?, ?)",
        uuid, coins, reason, this.clock.millis());
  }

  // --- shops ---

  List<String> owned(String uuid, Catalog catalog) {
    boolean frames = catalog == Catalog.FRAMES;
    return this.database.all(frames
        ? "SELECT frame_id FROM owned_frames WHERE uuid = ? ORDER BY purchased_at, rowid"
        : "SELECT decoration_id FROM owned_decorations WHERE uuid = ? ORDER BY purchased_at, rowid", row -> row.getString(1), uuid);
  }

  void addOwned(String uuid, Catalog catalog, String itemId) {
    this.database.update(catalog == Catalog.FRAMES
        ? "INSERT INTO owned_frames (uuid, frame_id, purchased_at) VALUES (?, ?, ?)"
        : "INSERT INTO owned_decorations (uuid, decoration_id, purchased_at) VALUES (?, ?, ?)", uuid, itemId, this.clock.millis());
  }

  void setEquipped(String uuid, Catalog catalog, String itemId) {
    this.database.update(catalog == Catalog.FRAMES
        ? "UPDATE players SET equipped_frame = ? WHERE uuid = ?"
        : "UPDATE players SET equipped_decoration = ? WHERE uuid = ?", itemId, uuid);
  }

  // --- badges ---

  /** The badges of a player with the time at which they showed up first. */
  Map<String, Long> badges(PlayerRow player) {
    List<String> given = this.database.all("SELECT badge_id FROM player_badges WHERE uuid = ? AND taken = 0 ORDER BY given_at, rowid",
        row -> row.getString(1), player.uuid());
    Map<String, Long> badges = new LinkedHashMap<>();
    for (String badge : BadgeCatalog.shown(given, player.username(), player.rank(), player.bugs())) {
      this.offerBadge(player.uuid(), badge);
      badges.put(badge, this.database.first("SELECT given_at FROM player_badges WHERE uuid = ? AND badge_id = ?",
          row -> row.getLong(1), player.uuid(), badge).orElseThrow());
    }
    return badges;
  }

  /** Gives a badge, unless somebody took it away on purpose. */
  void offerBadge(String uuid, String badge) {
    this.database.update("INSERT OR IGNORE INTO player_badges (uuid, badge_id, given_at) VALUES (?, ?, ?)", uuid, badge, this.clock.millis());
  }

  /** Gives the badges whose goals a player has reached. They stay, also when the numbers go down again. */
  void giveEarnedBadges(PlayerRow player) {
    int comments = this.database.first("SELECT COUNT(*) FROM comments WHERE author_uuid = ?", row -> row.getInt(1), player.uuid()).orElse(0);
    for (String badge : BadgeCatalog.earned(comments, player.streak(), player.rep())) {
      this.offerBadge(player.uuid(), badge);
    }
  }

  /** A taken badge keeps its row, so it does not come back by itself. */
  void setBadge(String uuid, String badge, boolean given) {
    // JoxoTV can change the text of a badge, so all others with the same emoji go away.
    String place = BadgeCatalog.place(badge);
    if (place.endsWith(":")) {
      this.database.update("DELETE FROM player_badges WHERE uuid = ? AND substr(badge_id, 1, ?) = ?", uuid, place.length(), place);
    }
    this.database.update("INSERT OR REPLACE INTO player_badges (uuid, badge_id, given_at, taken) VALUES (?, ?, ?, ?)",
        uuid, badge, this.clock.millis(), given ? 0 : 1);
  }

  // --- comments ---

  /** A comment together with the profile it belongs to. */
  record StoredComment(String profileUuid, Comment comment) {
  }

  List<Comment> comments(String profileUuid) {
    return this.database.all("SELECT * FROM comments WHERE profile_uuid = ? ORDER BY created_at DESC, rowid DESC",
        PlayerStore::readComment, profileUuid);
  }

  Optional<StoredComment> comment(String id) {
    return this.database.first("SELECT * FROM comments WHERE id = ?",
        row -> new StoredComment(row.getString("profile_uuid"), readComment(row)), id);
  }

  boolean hasComment(String profileUuid, String authorUuid) {
    return this.database.first("SELECT 1 FROM comments WHERE profile_uuid = ? AND author_uuid = ?",
        row -> true, profileUuid, authorUuid).isPresent();
  }

  void addComment(String profileUuid, Comment comment) {
    this.database.update("""
        INSERT INTO comments (id, profile_uuid, author_uuid, author_name, message, created_at, coin_cost, rep_granted)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
        comment.id, profileUuid, comment.authorUuid, comment.authorName, comment.message, comment.createdAt,
        comment.coinCost, comment.repGranted);
  }

  void removeComment(String id) {
    this.database.update("DELETE FROM comments WHERE id = ?", id);
  }

  private static Comment readComment(java.sql.ResultSet row) throws java.sql.SQLException {
    Comment comment = new Comment();
    comment.id = row.getString("id");
    comment.authorUuid = row.getString("author_uuid");
    comment.authorName = row.getString("author_name");
    comment.message = row.getString("message");
    comment.createdAt = row.getLong("created_at");
    comment.coinCost = row.getInt("coin_cost");
    comment.repGranted = row.getInt("rep_granted");
    return comment;
  }

  private static String lower(String username) {
    return username.toLowerCase(Locale.ROOT);
  }
}
