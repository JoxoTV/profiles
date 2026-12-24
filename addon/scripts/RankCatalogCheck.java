import net.crossprofiles.core.ui.RankCatalog;

/** Headless checks for default ranks, legacy names, and owner permissions. */
public final class RankCatalogCheck {

  public static void main(String[] args) {
    check("OWNER".equals(RankCatalog.defaultRank("JoxoTV")), "JoxoTV defaults to OWNER");
    check("OWNER".equals(RankCatalog.defaultRank("joxo tv")), "spaces are ignored in rank keys");
    check("VIP+".equals(RankCatalog.defaultRank("DonSpero")), "DonSpero defaults to VIP+");
    check("VIP+".equals(RankCatalog.defaultRank("Don_Spero")), "underscores are ignored in rank keys");
    check("VIP+".equals(RankCatalog.defaultRank("DonSpettro")), "DonSpettro defaults to VIP+");
    check("MEMBER".equals(RankCatalog.defaultRank("Alice")), "unknown players default to MEMBER");

    check("OWNER".equals(RankCatalog.canonical("FOUNDER", "Alice")), "FOUNDER maps to OWNER");
    check("OWNER".equals(RankCatalog.canonical("ADMIN", "Alice")), "ADMIN maps to OWNER");
    check("VIP".equals(RankCatalog.canonical("UNTERSTUETZER", "Alice")), "legacy supporter maps to VIP");
    check("MEMBER".equals(RankCatalog.canonical("MITGLIED", "Alice")), "MITGLIED maps to MEMBER");
    check("OWNER".equals(RankCatalog.canonical("MEMBER", "JoxoTV")), "MEMBER still upgrades JoxoTV");
    check("MOD".equals(RankCatalog.canonical("MOD", "Alice")), "explicit MOD stays MOD");

    check(RankCatalog.isRank("VIP+"), "VIP+ is a known rank");
    check(RankCatalog.isRank("vipplus"), "VIPPLUS is accepted");
    check(!RankCatalog.isRank("King"), "unknown ranks are rejected");
    check(RankCatalog.canManage("OWNER"), "OWNER can manage ranks");
    check(!RankCatalog.canManage("MOD"), "MOD cannot manage ranks");
    check(RankCatalog.isOwner("MEMBER", "JoxoTV"), "JoxoTV is treated as owner");
    check("MOD".equals(RankCatalog.next("OWNER")), "OWNER cycles to MOD");
    check("OWNER".equals(RankCatalog.next("MEMBER")), "MEMBER cycles to OWNER");
    check("icon_rank_owner.png".equals(RankCatalog.badgeFile("FOUNDER")), "legacy founder uses the owner badge");
    check("icon_rank_vipplus.png".equals(RankCatalog.badgeFile("VIP+")), "VIP+ uses the vipplus badge");
    System.out.println("RankCatalogCheck ok");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
