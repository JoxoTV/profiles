package net.crossprofiles.core.client;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Shared DTOs used by both the HTTP backend client and the local preview store.
 * Keep field names aligned with backend JSON so Gson can parse them directly.
 */
public final class ProfileModels {

  private ProfileModels() {
  }

  public static final class FavoritePerson {
    public String uuid;
    public String username = "Nobody";
  }

  public static final class Comment {
    public String id;
    public String authorUuid;
    public String authorName;
    public String message;
    public long createdAt;
    public int coinCost = 5;
    public int repGranted = 1;
  }

  public static final class Viewer {
    public String uuid;
    public String username;
    public int coins;
    public List<String> ownedFrames = new ArrayList<>();
    public String equippedFrame = "default_gray";
    public List<String> ownedDecorations = new ArrayList<>();
    public String rank = "MEMBER";
  }

  public static final class Profile {
    public String uuid;
    public String username;
    public String bio = "";
    public FavoritePerson favorite = new FavoritePerson();
    public boolean coinsVisible;
    public Integer coins;
    public int rep;
    public int streak;
    public String rank = "MEMBER";
    public String equippedFrame = "default_gray";
    public List<String> ownedFrames = new ArrayList<>();
    public String equippedDecoration = "none";
    public List<String> ownedDecorations = new ArrayList<>();
    public List<String> badges = new ArrayList<>();
    public int commentCount;
    public List<Comment> comments = new ArrayList<>();
    public long playtimeSeconds;
    public Viewer viewer;
  }

  public static final class EconomyConfig {
    public int coinsPerInterval = 10;
    public int playtimeIntervalSeconds = 600;
    public int commentCost = 5;
    public int repCoinsPerPoint = 1;
    public int maxRepPerRequest = 100;
    public int bioMaxLength = 100;
    public int commentMaxLength = 180;
    public int startingCoins = 500;
  }

  /** Something the shop sells. Its name comes from the translations. */
  public static final class FrameInfo {
    public final String id;
    public final int price;

    public FrameInfo(String id, int price) {
      this.id = id;
      this.price = price;
    }
  }

  public static final class ActionResult {
    /** True when the backend did not answer at all. Never part of the JSON. */
    public transient boolean unreachable;
    public boolean ok;
    public String error;
    public String code;
    public int coins;
    public int targetRep;
    public int commentCount;
    public String equippedFrame;
    public List<String> ownedFrames = new ArrayList<>();
    public Profile profile;
    public Comment comment;
  }

  public static UUID parseUuid(String raw) {
    if (raw == null || raw.isEmpty()) {
      return null;
    }
    String value = raw.trim();
    if (value.length() == 32 && value.indexOf('-') < 0) {
      value = value.substring(0, 8) + "-" + value.substring(8, 12) + "-" + value.substring(12, 16)
          + "-" + value.substring(16, 20) + "-" + value.substring(20);
    }
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }

  public static UUID realUuid(UUID uuid) {
    if (uuid == null || uuid.version() != 4) {
      return null;
    }
    return uuid;
  }

  public static UUID realUuid(String raw) {
    return realUuid(parseUuid(raw));
  }

  public static boolean looksLikeUuid(String value) {
    return parseUuid(value) != null;
  }
}
