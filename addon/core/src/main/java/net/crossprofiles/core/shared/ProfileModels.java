package net.crossprofiles.core.shared;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The data that the backend sends to the addon. The field names are the names in the JSON. */
public final class ProfileModels {

  private ProfileModels() {
  }

  /** What somebody owns and wears. */
  public static class Wardrobe {
    public List<String> ownedFrames = new ArrayList<>();
    public String equippedFrame = Catalog.FRAMES.freeId();
    public List<String> ownedDecorations = new ArrayList<>();
    public String equippedDecoration = Catalog.DECORATIONS.freeId();

    public List<String> owned(Catalog catalog) {
      return catalog == Catalog.FRAMES ? this.ownedFrames : this.ownedDecorations;
    }

    public void own(Catalog catalog, List<String> ids) {
      if (catalog == Catalog.FRAMES) {
        this.ownedFrames = ids;
      } else {
        this.ownedDecorations = ids;
      }
    }

    public String equipped(Catalog catalog) {
      return catalog.canonical(catalog == Catalog.FRAMES ? this.equippedFrame : this.equippedDecoration);
    }

    public void equip(Catalog catalog, String id) {
      if (catalog == Catalog.FRAMES) {
        this.equippedFrame = id;
      } else {
        this.equippedDecoration = id;
      }
    }

    /** Takes over a cleaned copy of the things that somebody owns and wears. */
    public void copyFrom(Wardrobe other, String username) {
      for (Catalog catalog : Catalog.values()) {
        this.own(catalog, catalog.cleanOwned(other.owned(catalog), username));
        this.equip(catalog, other.equipped(catalog));
      }
    }
  }

  public static final class Profile extends Wardrobe {
    public String uuid;
    public String username;
    /** This player does not use Profiles online, so nothing is known about them. */
    public boolean absent;
    public String bio = "";
    public FavoritePerson favorite = new FavoritePerson();
    /** Names on other platforms, by the key of the {@link Platform}. */
    public Map<String, String> links = new HashMap<>();
    /** Keys of the platforms that others do not see on the card. Only set on your own profile. */
    public List<String> hiddenLinks = new ArrayList<>();
    /** Key of the {@link Presence}. */
    public String status = Presence.OFFLINE.key();
    public String statusText = "";
    /** Only set on your own profile. */
    public Daily daily;
    /** Month and day, for example 12-24. Only set on your own profile, so nobody else gets to know it. */
    public String birthday;
    /** Only set on your own profile. */
    public Integer coins;
    public int rep;
    public int streak;
    public String rank = RankCatalog.MEMBER;
    public List<String> badges = new ArrayList<>();
    /** When the player got each badge, in milliseconds. */
    public Map<String, Long> badgeDates = new HashMap<>();
    /** Bugs that this player has found. */
    public int bugs;
    public int commentCount;
    public List<Comment> comments = new ArrayList<>();
    public long playtimeSeconds;
    /** Short forms of the things that this player would like to have, see {@link Present}. */
    public List<String> wishes = new ArrayList<>();
    /** Presents that nobody has unpacked yet. Only set on your own profile. */
    public List<Gift> gifts = new ArrayList<>();
    /** When the player came to Profiles and when they were last there, in milliseconds. 0 if they do not want to show it. */
    public long since;
    public long lastSeen;
    /** How many presents this player has given to others. Only set on your own profile, and -1 as long as nobody knows it. */
    public int given = -1;
    /** How many different players have looked at this profile. */
    public int visitors;
    /** Key of the {@link Audience} that may write comments here. */
    public String commentsFrom = Audience.ALL.key();
    /** The player who looks at the profile may write a comment here. */
    public boolean commentsOpen = true;
    /** The player who looks at the profile has blocked this one. */
    public boolean blocked;
    /** Only set on your own profile: others see since when you are here and when you were last there. */
    public boolean showTimes = true;
    /** The player who looks at the profile. */
    public Viewer viewer;
    /** Festivals, animals, garden, and museum. On other profiles, only what everybody may see. Null from an old server. */
    public Extras extras;
  }

  public static final class Viewer extends Wardrobe {
    public String uuid;
    public String username;
    public int coins;
    public String rank = RankCatalog.MEMBER;
    /** Only the animal of the player, for profiles of others. It comes along on a visit. */
    public Extras company;
  }

  /** A present from another player. */
  public static final class Gift {
    public String from;
    /** Short form of the thing, see {@link Present}. */
    public String item;
  }

  /** The best players, in the order of their places. */
  public static final class Ranking {
    public List<Place> rep = new ArrayList<>();
    public List<Place> streak = new ArrayList<>();
    public List<Place> badges = new ArrayList<>();
    /** Your own places in the same order, or 0 if you have none yet. */
    public int[] own = new int[3];
  }

  public static final class Place {
    public String uuid;
    public String username;
    public int value;
  }

  public static final class FavoritePerson {
    public String uuid;
    public String username = PlayerNames.NOBODY;
  }

  public static final class Comment {
    public String id;
    public String authorUuid;
    public String authorName;
    public String message;
    public long createdAt;
    public int coinCost = 5;
    public int repGranted = 1;
    /** When the author changed the text, or 0 if it is still the first one. */
    public long editedAt;
    /** The owner of the profile wants this comment at the top. */
    public boolean pinned;
    /** What the owner of the profile has answered, or null. */
    public String reply;

    /** What the comment did to the reputation. Comments from early versions do not say it. */
    public int rep() {
      return this.repGranted == 0 ? Math.max(1, CommentEconomy.repDelta(this.coinCost, false)) : this.repGranted;
    }
  }

  /** Limits and rewards. The backend can change them without a new version of the addon. */
  public static final class EconomyConfig {
    public int coinsPerInterval = 10;
    public int playtimeIntervalSeconds = 600;
    public int commentCost = 5;
    public int bioMaxLength = 100;
    public int commentMaxLength = 180;
    public int startingCoins = 500;
    /** Seasons that are switched on or off by hand. All others follow the calendar. */
    public Map<String, Boolean> seasons = new HashMap<>();
  }

  /** Answer to something the player did. */
  public static final class ActionResult {
    /** True when the backend did not answer at all. Never part of the JSON. */
    public transient boolean unreachable;
    public boolean ok;
    /** Short reason that the translations know, for example not_owned. */
    public String code;
    public String error;
    /** Coins that the player got from the action. */
    public int earned;
    /** Short form of a thing that the player got from the action, see {@link Present}. */
    public String item;
    /** True on the birthday of the player. */
    public boolean birthday;
    /** Bugs that a player has found in total, if the action changed them. */
    public int bugs;
    /** The changed profile, if the action changed your own one. */
    public Profile profile;
    /** The changed extras and balance, if the action was about the festivals, the animals, or the garden. */
    public Extras extras;
    public Integer coins;

    public static ActionResult done() {
      ActionResult result = new ActionResult();
      result.ok = true;
      return result;
    }

    public static ActionResult failed(String code) {
      ActionResult result = new ActionResult();
      result.code = code;
      result.error = code;
      return result;
    }
  }

  /** Reads a UUID with or without dashes. Returns null for any other text. */
  public static UUID parseUuid(String raw) {
    if (raw == null) {
      return null;
    }
    String value = raw.trim();
    if (value.matches("[0-9a-fA-F]{32}")) {
      value = value.replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})", "$1-$2-$3-$4-$5");
    }
    return value.matches("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}") ? UUID.fromString(value) : null;
  }

  /** The UUID if it belongs to a real Minecraft account. Offline players have a made-up one. */
  public static UUID realUuid(UUID uuid) {
    return uuid != null && uuid.version() == 4 ? uuid : null;
  }

  public static UUID realUuid(String raw) {
    return realUuid(parseUuid(raw));
  }

  public static boolean looksLikeUuid(String value) {
    return parseUuid(value) != null;
  }
}
