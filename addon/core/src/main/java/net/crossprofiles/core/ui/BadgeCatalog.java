package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Badges in the strip below the player head. The ids also live in backend/src/badges.ts,
 * the pictures in addon/tools/art/awards.py. Change them together.
 */
public final class BadgeCatalog {

  /** One badge. All pictures have the same height, only the width differs. */
  public record Badge(String id, float width) {

    public String file() {
      return "badge_" + this.id + ".png";
    }
  }

  public static final float HEIGHT = 11.0F;
  public static final float GAP = 3.0F;
  /** Room for the "+3" that stands for badges that do not fit. */
  public static final float MORE_WIDTH = 14.0F;
  private static final String OG = "og";

  private static final List<Badge> ALL = List.of(new Badge(OG, 17.0F));

  private BadgeCatalog() {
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
    return ids == null ? List.of() : ALL.stream().filter(badge -> ids.contains(badge.id)).toList();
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
