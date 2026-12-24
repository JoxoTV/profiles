package net.crossprofiles.backend;

import java.sql.ResultSet;
import java.sql.SQLException;
import net.crossprofiles.core.shared.Catalog;

/** One player as stored in the database. */
record PlayerRow(
    String uuid,
    String username,
    String bio,
    String favoriteUuid,
    String favoriteName,
    int coins,
    int rep,
    int streak,
    String rank,
    String lastActiveDate,
    String equippedFrame,
    String equippedDecoration,
    long playtimeSeconds,
    int uncreditedSeconds,
    long lastHeartbeatAt,
    int bugs
) {

  static PlayerRow read(ResultSet row) throws SQLException {
    return new PlayerRow(
        row.getString("uuid"),
        row.getString("username"),
        row.getString("bio"),
        row.getString("favorite_uuid"),
        row.getString("favorite_name"),
        row.getInt("coins"),
        row.getInt("rep"),
        row.getInt("streak"),
        row.getString("rank"),
        row.getString("last_active_date"),
        row.getString("equipped_frame"),
        row.getString("equipped_decoration"),
        row.getLong("total_playtime_seconds"),
        row.getInt("uncredited_seconds"),
        row.getLong("last_heartbeat_at"),
        row.getInt("bugs")
    );
  }

  String equipped(Catalog catalog) {
    return catalog == Catalog.FRAMES ? this.equippedFrame : this.equippedDecoration;
  }
}
