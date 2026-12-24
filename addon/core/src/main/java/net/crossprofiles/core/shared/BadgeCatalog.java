package net.crossprofiles.core.shared;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Badges in the box below the player head. The pictures come from Awards.java in tools/art. */
public final class BadgeCatalog {

  /** How hard a badge is to get. */
  public enum Rarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC
  }

  /** How players get a badge. */
  public enum Way {
    /** Follows from the rank or the found bugs, and goes away with them. */
    FOLLOWS,
    /** Comes by itself after a goal, and stays forever. */
    EARNED,
    /** JoxoTV gives it. */
    GIVEN
  }

  /** One badge with the size of its picture in the box. */
  public record Badge(String id, float width, float height, Rarity rarity, Way way) {

    public String file() {
      return "badge_" + this.id + ".png";
    }
  }

  public static final float GAP = 2.0F;
  /** Badges side by side in the box. With more of them, the box can be scrolled. */
  public static final int VISIBLE = 5;
  /** Everybody who uses Profiles up to and including March 1, 2027 (German time) gets OG. Later nobody can get it. */
  public static final Instant OG_ENDS = Instant.parse("2027-03-01T23:00:00Z");
  public static final String OG = "og";
  /** Comes with the rank and cannot be given to anybody. */
  public static final String STAFF = "staff";

  /** Goals of the badges that players earn. */
  public static final int CHATTERBOX_COMMENTS = 100;
  public static final int FLAME_DAYS = 30;
  public static final int FAVORITE_REP = 1000;

  private static final String CHATTERBOX = "chatterbox";
  private static final String FLAME = "flame";
  private static final String FAVORITE = "favorite";
  private static final String BUG_HUNTER = "bughunter";
  /** Found bugs for the gray, the green, the golden, and the rainbow level. A new level replaces the old one. */
  private static final int[] BUG_HUNTER_LEVELS = {1, 5, 10, 20};

  private static final List<Badge> ALL = List.of(
      new Badge(OG, 12.0F, 7.0F, Rarity.RARE, Way.GIVEN),
      square(STAFF, Rarity.LEGENDARY, Way.FOLLOWS),
      square("champion", Rarity.MYTHIC, Way.GIVEN),
      square("designer", Rarity.LEGENDARY, Way.GIVEN),
      square("creator", Rarity.EPIC, Way.GIVEN),
      square("beta", Rarity.EPIC, Way.GIVEN),
      square(FAVORITE, Rarity.EPIC, Way.EARNED),
      square(FLAME, Rarity.RARE, Way.EARNED),
      square(CHATTERBOX, Rarity.UNCOMMON, Way.EARNED),
      square(BUG_HUNTER + 1, Rarity.COMMON, Way.FOLLOWS),
      square(BUG_HUNTER + 2, Rarity.UNCOMMON, Way.FOLLOWS),
      square(BUG_HUNTER + 3, Rarity.EPIC, Way.FOLLOWS),
      square(BUG_HUNTER + 4, Rarity.MYTHIC, Way.FOLLOWS)
  );

  private BadgeCatalog() {
  }

  private static Badge square(String id, Rarity rarity, Way way) {
    return new Badge(id, 8.0F, 8.0F, rarity, way);
  }

  public static List<Badge> all() {
    return ALL;
  }

  /** The badges that JoxoTV can give to somebody, as players type them. All others come by themselves. */
  public static List<String> typedNames() {
    return List.of("OG", "Beta", "Creator", "Designer", "Champion");
  }

  /** The typed name in its usual spelling, or null for an unknown badge and for one that nobody can give away. */
  public static String typedName(String typed) {
    for (String name : typedNames()) {
      if (typed != null && name.equalsIgnoreCase(typed.trim())) {
        return name;
      }
    }
    return null;
  }

  /** Id in its stored form, or null for an unknown badge and for one that nobody can give away. */
  public static String canonical(String typed) {
    String name = typedName(typed);
    return name == null ? null : name.toLowerCase(Locale.ROOT);
  }

  /** The badges that these numbers earn. Who has reached a goal once keeps the badge. */
  public static List<String> earned(int commentedProfiles, int streak, int rep) {
    List<String> earned = new ArrayList<>();
    if (rep >= FAVORITE_REP) {
      earned.add(FAVORITE);
    }
    if (streak >= FLAME_DAYS) {
      earned.add(FLAME);
    }
    if (commentedProfiles >= CHATTERBOX_COMMENTS) {
      earned.add(CHATTERBOX);
    }
    return earned;
  }

  /** False once a badge can no longer be given to anybody. Players who already have it keep it. */
  public static boolean available(String id, Instant now) {
    String badge = canonical(id);
    return badge != null && (!badge.equals(OG) || now.isBefore(OG_ENDS));
  }

  /** Bugs that count for a player. The founder has at least as many as the highest level needs. */
  public static int countedBugs(int bugs, String username) {
    int highest = BUG_HUNTER_LEVELS[BUG_HUNTER_LEVELS.length - 1];
    return RankCatalog.isFounderAccount(username) ? Math.max(bugs, highest) : bugs;
  }

  /**
   * What a player shows, in the order of the catalog.
   *
   * @param kept stored badges that the player was given or has earned
   */
  public static List<String> shown(List<String> kept, String username, String rank, int bugs) {
    // JoxoTV wears every badge to check how they look.
    boolean founder = RankCatalog.isFounderAccount(username);
    String bugHunter = bugHunter(bugs);
    List<String> shown = new ArrayList<>();
    for (Badge badge : ALL) {
      boolean follows = badge.id.equals(STAFF) ? RankCatalog.isStaff(rank, username) : badge.id.equals(bugHunter);
      boolean has = badge.way == Way.FOLLOWS ? follows : kept != null && kept.contains(badge.id);
      if (founder || has) {
        shown.add(badge.id);
      }
    }
    return shown;
  }

  /** The bug hunter badge for this number of found bugs, or an empty text without any. */
  private static String bugHunter(int bugs) {
    int level = 0;
    while (level < BUG_HUNTER_LEVELS.length && bugs >= BUG_HUNTER_LEVELS[level]) {
      level++;
    }
    return level == 0 ? "" : BUG_HUNTER + level;
  }

  /** The badges with these ids, in the order of the catalog. */
  public static List<Badge> of(List<String> ids) {
    List<Badge> badges = new ArrayList<>();
    for (Badge badge : ALL) {
      if (ids != null && ids.contains(badge.id)) {
        badges.add(badge);
      }
    }
    return badges;
  }

  /** Highest first badge, so the last one ends at the right side of the box. */
  public static int maxScroll(int badges) {
    return Math.max(0, badges - VISIBLE);
  }
}
