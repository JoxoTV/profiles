package net.crossprofiles.core.shared;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Badges in the box below the player head. The pictures come from Awards.java in tools/art. */
public final class BadgeCatalog {

  /** One badge. All pictures have the same height, only the width differs. */
  public record Badge(String id, float width) {

    public String file() {
      return "badge_" + this.id + ".png";
    }
  }

  public static final float HEIGHT = 7.0F;
  public static final float GAP = 2.0F;
  /** Room for the "+3" that stands for badges that do not fit. */
  public static final float MORE_WIDTH = 14.0F;
  public static final String OG = "og";
  /** Everybody who uses Profiles up to and including March 1, 2027 (German time) gets OG. Later nobody can get it. */
  public static final Instant OG_ENDS = Instant.parse("2027-03-01T23:00:00Z");

  private static final List<Badge> ALL = List.of(new Badge(OG, 13.0F));

  private BadgeCatalog() {
  }

  /** The badges as players type them. */
  public static List<String> typedNames() {
    List<String> names = new ArrayList<>();
    for (Badge badge : ALL) {
      names.add(badge.id.toUpperCase(Locale.ROOT));
    }
    return names;
  }

  public static boolean known(String id) {
    return canonical(id) != null;
  }

  /** Id in its stored form, or null for an unknown badge. */
  public static String canonical(String id) {
    for (Badge badge : ALL) {
      if (id != null && badge.id.equalsIgnoreCase(id.trim())) {
        return badge.id;
      }
    }
    return null;
  }

  /** False once a badge can no longer be given to anybody. Players who already have it keep it. */
  public static boolean available(String id, Instant now) {
    return known(id) && (!OG.equals(canonical(id)) || now.isBefore(OG_ENDS));
  }

  /** Known badges of a player without duplicates. The founder account always has OG. */
  public static List<String> clean(List<String> ids, String username) {
    List<String> clean = new ArrayList<>();
    for (Badge badge : ALL) {
      boolean given = ids != null && ids.contains(badge.id);
      if (given || OG.equals(badge.id) && RankCatalog.isFounderAccount(username)) {
        clean.add(badge.id);
      }
    }
    return clean;
  }

  public static List<Badge> of(List<String> ids) {
    List<Badge> badges = new ArrayList<>();
    for (Badge badge : ALL) {
      if (ids != null && ids.contains(badge.id)) {
        badges.add(badge);
      }
    }
    return badges;
  }

  /** How many badges fit side by side. If not all do, there is room left for the "+3" label. */
  public static int fitting(List<Badge> badges, float width) {
    if (width(badges, badges.size()) <= width) {
      return badges.size();
    }
    int count = badges.size();
    while (count > 0 && width(badges, count) + GAP + MORE_WIDTH > width) {
      count--;
    }
    return count;
  }

  /** Width of the first {@code count} badges with the gaps between them. */
  public static float width(List<Badge> badges, int count) {
    float width = Math.max(0, count - 1) * GAP;
    for (int i = 0; i < count; i++) {
      width += badges.get(i).width;
    }
    return width;
  }
}
