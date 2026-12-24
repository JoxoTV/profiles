package net.crossprofiles.core.ui;

/**
 * Profile ranks, default assignments, and the pixel badge drawn in the rank slot.
 * Legacy names from older saves are mapped onto the current rank set.
 */
public final class RankCatalog {

  public static final String[] ALL = {
      "OWNER",
      "MOD",
      "LEGEND",
      "VIP+",
      "VIP",
      "MEMBER"
  };

  private RankCatalog() {
  }

  public static String normalizeKey(String username) {
    if (username == null) {
      return "";
    }
    String lower = username.trim().toLowerCase();
    StringBuilder key = new StringBuilder();
    for (int i = 0; i < lower.length(); i++) {
      char ch = lower.charAt(i);
      if (ch == ' ' || ch == '_') {
        continue;
      }
      key.append(ch);
    }
    return key.toString();
  }

  public static String defaultRank(String username) {
    String key = normalizeKey(username);
    if ("joxotv".equals(key)) {
      return "OWNER";
    }
    if ("donspero".equals(key) || "donspettro".equals(key)) {
      return "VIP+";
    }
    return "MEMBER";
  }

  public static String canonical(String rank, String username) {
    String mapped = mapLegacy(rank);
    if (mapped == null || "MEMBER".equals(mapped)) {
      return defaultRank(username);
    }
    return mapped;
  }

  public static boolean isRank(String rank) {
    return mapLegacy(rank) != null;
  }

  public static boolean canManage(String rank) {
    String mapped = mapLegacy(rank);
    return "OWNER".equals(mapped);
  }

  public static boolean isOwner(String rank, String username) {
    return "OWNER".equals(mapLegacy(rank)) || "joxotv".equals(normalizeKey(username));
  }

  public static String next(String rank) {
    String current = mapLegacy(rank);
    for (int i = 0; i < ALL.length; i++) {
      if (ALL[i].equals(current)) {
        return ALL[(i + 1) % ALL.length];
      }
    }
    return ALL[0];
  }

  public static String badgeFile(String rank) {
    String mapped = mapLegacy(rank);
    if ("OWNER".equals(mapped)) {
      return "icon_rank_owner.png";
    }
    if ("MOD".equals(mapped)) {
      return "icon_rank_mod.png";
    }
    if ("LEGEND".equals(mapped)) {
      return "icon_rank_legend.png";
    }
    if ("VIP+".equals(mapped)) {
      return "icon_rank_vipplus.png";
    }
    if ("VIP".equals(mapped)) {
      return "icon_rank_vip.png";
    }
    return "icon_rank_member.png";
  }

  public static String crestFile(String rank) {
    return badgeFile(rank);
  }

  public static String display(String rank, String username) {
    return canonical(rank, username);
  }

  private static String mapLegacy(String rank) {
    if (rank == null) {
      return null;
    }
    String key = rank.trim().toUpperCase();
    if ("OWNER".equals(key) || "FOUNDER".equals(key) || "ADMIN".equals(key)) {
      return "OWNER";
    }
    if ("MOD".equals(key)) {
      return "MOD";
    }
    if ("LEGEND".equals(key)) {
      return "LEGEND";
    }
    if ("VIP+".equals(key) || "VIPPLUS".equals(key)) {
      return "VIP+";
    }
    if ("VIP".equals(key) || "UNTERSTÜTZER".equals(key) || "UNTERSTUETZER".equals(key)) {
      return "VIP";
    }
    if ("MEMBER".equals(key) || "MITGLIED".equals(key)) {
      return "MEMBER";
    }
    return null;
  }
}
