package net.crossprofiles.core.shared;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Badges in the box below the player head. The pictures come from Awards.java in tools/art. */
public final class BadgeCatalog {

  /** How hard a badge is to get. */
  public enum Rarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC
  }

  /** One badge with the size of its picture in the box. */
  public record Badge(String id, float width, float height, Rarity rarity) {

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

  private static final String BUG_HUNTER = "bughunter";
  /** Found bugs for the gray, the green, the golden, and the rainbow level. A new level replaces the old one. */
  private static final int[] BUG_HUNTER_LEVELS = {1, 5, 10, 20};

  private static final List<Badge> ALL = List.of(
      new Badge(OG, 12.0F, 7.0F, Rarity.RARE),
      new Badge(STAFF, 8.0F, 8.0F, Rarity.LEGENDARY),
      new Badge(BUG_HUNTER + 1, 8.0F, 8.0F, Rarity.COMMON),
      new Badge(BUG_HUNTER + 2, 8.0F, 8.0F, Rarity.UNCOMMON),
      new Badge(BUG_HUNTER + 3, 8.0F, 8.0F, Rarity.EPIC),
      new Badge(BUG_HUNTER + 4, 8.0F, 8.0F, Rarity.MYTHIC)
  );

  private BadgeCatalog() {
  }

  public static List<Badge> all() {
    return ALL;
  }

  /** The badges that JoxoTV can give to somebody, as players type them. All others come by themselves. */
  public static List<String> typedNames() {
    return List.of("OG");
  }

  /** Id in its stored form, or null for an unknown badge and for one that nobody can give away. */
  public static String canonical(String id) {
    return id != null && OG.equalsIgnoreCase(id.trim()) ? OG : null;
  }

  /** False once a badge can no longer be given to anybody. Players who already have it keep it. */
  public static boolean available(String id, Instant now) {
    return canonical(id) != null && now.isBefore(OG_ENDS);
  }

  /** Bugs that count for a player. The founder has at least as many as the highest level needs. */
  public static int countedBugs(int bugs, String username) {
    int highest = BUG_HUNTER_LEVELS[BUG_HUNTER_LEVELS.length - 1];
    return RankCatalog.isFounderAccount(username) ? Math.max(bugs, highest) : bugs;
  }

  /** What a player shows: the given badges, and the ones that come with the rank and the found bugs. */
  public static List<String> shown(List<String> given, String username, String rank, int bugs) {
    List<String> shown = new ArrayList<>();
    if (RankCatalog.isFounderAccount(username)) {
      // JoxoTV wears every badge to check how they look.
      for (Badge badge : ALL) {
        shown.add(badge.id);
      }
      return shown;
    }
    if (given != null && given.contains(OG)) {
      shown.add(OG);
    }
    if (RankCatalog.isStaff(rank, username)) {
      shown.add(STAFF);
    }
    int level = 0;
    while (level < BUG_HUNTER_LEVELS.length && bugs >= BUG_HUNTER_LEVELS[level]) {
      level++;
    }
    if (level > 0) {
      shown.add(BUG_HUNTER + level);
    }
    return shown;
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
