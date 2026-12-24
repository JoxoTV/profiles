package net.crossprofiles.core.shared;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Badges in the box below the player head. The pictures come from Awards.java in tools/art. */
public final class BadgeCatalog {

  /** How hard a badge is to get. */
  public enum Rarity {
    COMMON, RARE, EPIC, MYTHIC
  }

  /** One badge. All pictures have the same height, only the width differs. */
  public record Badge(String id, float width, Rarity rarity) {

    public String file() {
      return "badge_" + this.id + ".png";
    }
  }

  public static final float HEIGHT = 7.0F;
  public static final float GAP = 2.0F;
  /** Badges side by side in the box. With more of them, the box can be scrolled. */
  public static final int VISIBLE = 4;
  /** Everybody who uses Profiles up to and including March 1, 2027 (German time) gets OG. Later nobody can get it. */
  public static final Instant OG_ENDS = Instant.parse("2027-03-01T23:00:00Z");
  public static final String OG = "og";
  /** Comes with the rank and cannot be given to anybody. */
  public static final String STAFF = "staff";

  private static final String BUG_HUNTER = "bughunter";
  /** From gray over green and gold to all colors. Players show their highest level. */
  private static final int BUG_HUNTER_LEVELS = 4;

  private static final List<Badge> ALL = List.of(
      new Badge(OG, 13.0F, Rarity.EPIC),
      new Badge(STAFF, 9.0F, Rarity.MYTHIC),
      new Badge(BUG_HUNTER + 1, 9.0F, Rarity.COMMON),
      new Badge(BUG_HUNTER + 2, 9.0F, Rarity.RARE),
      new Badge(BUG_HUNTER + 3, 9.0F, Rarity.EPIC),
      new Badge(BUG_HUNTER + 4, 9.0F, Rarity.MYTHIC)
  );

  private BadgeCatalog() {
  }

  public static List<Badge> all() {
    return ALL;
  }

  /** The badges that JoxoTV can give to somebody, as players type them. */
  public static List<String> typedNames() {
    List<String> names = new ArrayList<>();
    for (Badge badge : ALL) {
      if (!badge.id.equals(STAFF)) {
        names.add(badge.id.toUpperCase(Locale.ROOT));
      }
    }
    return names;
  }

  /** Id in its stored form, or null for an unknown badge and for one that nobody can give away. */
  public static String canonical(String id) {
    for (String name : typedNames()) {
      if (id != null && name.equalsIgnoreCase(id.trim())) {
        return name.toLowerCase(Locale.ROOT);
      }
    }
    return null;
  }

  /** False once a badge can no longer be given to anybody. Players who already have it keep it. */
  public static boolean available(String id, Instant now) {
    String badge = canonical(id);
    return badge != null && (!badge.equals(OG) || now.isBefore(OG_ENDS));
  }

  /** What a player really shows: the given badges, and the ones that come with the account and its rank. */
  public static List<String> shown(List<String> given, String username, String rank) {
    boolean founder = RankCatalog.isFounderAccount(username);
    List<String> shown = new ArrayList<>();
    if (founder || has(given, OG)) {
      shown.add(OG);
    }
    if (RankCatalog.isStaff(rank, username)) {
      shown.add(STAFF);
    }
    for (int level = BUG_HUNTER_LEVELS; level > 0; level--) {
      if (founder || has(given, BUG_HUNTER + level)) {
        shown.add(BUG_HUNTER + level);
        break;
      }
    }
    return shown;
  }

  private static boolean has(List<String> given, String id) {
    return given != null && given.contains(id);
  }

  /** The badges with these ids, in the order of the catalog. */
  public static List<Badge> of(List<String> ids) {
    List<Badge> badges = new ArrayList<>();
    for (Badge badge : ALL) {
      if (has(ids, badge.id)) {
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
