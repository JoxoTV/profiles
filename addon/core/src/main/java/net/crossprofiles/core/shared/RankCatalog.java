package net.crossprofiles.core.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Ranks, who gets them by default, and the names that older versions used for them. */
public final class RankCatalog {

  public static final String OWNER = "OWNER";
  public static final String MEMBER = "MEMBER";
  /** From the highest to the lowest rank. */
  public static final List<String> ALL = List.of(OWNER, "MOD", "TEAM", "DESIGNER", "LEGEND", "VIP+", "VIP", MEMBER);

  private static final List<String> STAFF = List.of(OWNER, "MOD", "TEAM");
  private static final String FOUNDER_ACCOUNT = "JoxoTV";
  private static final List<String> EARLY_SUPPORTERS = List.of("donspero", "donspettro");

  private RankCatalog() {
  }

  /** Only this account gives out ranks. The name has to match exactly, because Joxo_TV would be somebody else. */
  public static boolean isFounderAccount(String username) {
    return username != null && FOUNDER_ACCOUNT.equalsIgnoreCase(username.trim());
  }

  public static boolean isOwner(String rank, String username) {
    return OWNER.equals(parse(rank)) || isFounderAccount(username);
  }

  /** Founder, moderators, and team members work for Profiles. */
  public static boolean isStaff(String rank, String username) {
    return STAFF.contains(canonical(rank, username));
  }

  public static boolean isRank(String rank) {
    return parse(rank) != null;
  }

  /** The ranks as players know them. OWNER is called FOUNDER. */
  public static List<String> typedNames() {
    List<String> names = new ArrayList<>(ALL);
    names.set(0, "FOUNDER");
    return names;
  }

  /** Rank in its current form, or null for an unknown word. */
  public static String parse(String rank) {
    String key = rank == null ? "" : rank.trim().toUpperCase(Locale.ROOT);
    return switch (key) {
      case "FOUNDER", "ADMIN" -> OWNER;
      case "VIPPLUS" -> "VIP+";
      case "UNTERSTÜTZER", "UNTERSTUETZER" -> "VIP";
      case "MITGLIED" -> MEMBER;
      default -> ALL.contains(key) ? key : null;
    };
  }

  public static String defaultRank(String username) {
    if (isFounderAccount(username)) {
      return OWNER;
    }
    String key = username == null ? "" : username.toLowerCase(Locale.ROOT).replaceAll("[\\s_]", "");
    return EARLY_SUPPORTERS.contains(key) ? "VIP+" : MEMBER;
  }

  /** Rank that a player really has. Members and unknown ranks get the default of their name. */
  public static String canonical(String rank, String username) {
    String parsed = parse(rank);
    return parsed == null || MEMBER.equals(parsed) ? defaultRank(username) : parsed;
  }

  /** Picture of the rank sign. OWNER is shown as FOUNDER. */
  public static String badgeFile(String rank) {
    String parsed = isRank(rank) ? parse(rank) : MEMBER;
    return "rank_" + (OWNER.equals(parsed) ? "founder" : parsed.toLowerCase(Locale.ROOT).replace("+", "plus")) + ".png";
  }
}
