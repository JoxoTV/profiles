package net.crossprofiles.core.ui;

/**
 * Profile ranks, default assignments, and the pixel badge drawn in the rank slot.
 * Legacy names from older saves are mapped onto the current rank set.
 */
public final class RankCatalog {

  public static final String[] ALL = {
      "OWNER",
      "MOD",
      "TEAM",
      "LEGEND",
      "VIP+",
      "VIP",
      "MEMBER"
  };

  private static final String FOUNDER_ACCOUNT = "JoxoTV";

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
    if (isFounderAccount(username)) {
      return "OWNER";
    }
    String key = normalizeKey(username);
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

  /** Only this account gives out ranks. The name has to match exactly, because Joxo_TV would be somebody else. */
  public static boolean isFounderAccount(String username) {
    return username != null && FOUNDER_ACCOUNT.equalsIgnoreCase(username.trim());
  }

  public static boolean isOwner(String rank, String username) {
    return "OWNER".equals(mapLegacy(rank)) || isFounderAccount(username);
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

  /** Badge texture: a small pixel sign with the rank name. OWNER is shown as FOUNDER. */
  public static String badgeFile(String rank) {
    String mapped = mapLegacy(rank);
    return switch (mapped == null ? "MEMBER" : mapped) {
      case "OWNER" -> "rank_founder.png";
      case "MOD" -> "rank_mod.png";
      case "TEAM" -> "rank_team.png";
      case "LEGEND" -> "rank_legend.png";
      case "VIP+" -> "rank_vipplus.png";
      case "VIP" -> "rank_vip.png";
      default -> "rank_member.png";
    };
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
    if ("TEAM".equals(key)) {
      return "TEAM";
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
