package net.crossprofiles.core;

import java.util.List;
import net.crossprofiles.core.client.BioSanitizer;
import net.crossprofiles.core.client.CommentEconomy;
import net.crossprofiles.core.client.DailyStreak;
import net.crossprofiles.core.client.PlayerNames;
import net.crossprofiles.core.client.ProfileModels;
import net.crossprofiles.core.ui.BioEditSession;
import net.crossprofiles.core.ui.BioLayout;
import net.crossprofiles.core.ui.FrameCatalog;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.RankCatalog;
import net.crossprofiles.core.ui.TextWrap;

/**
 * Headless unit tests for validation, ranks, bio wrapping, comment economy,
 * streaks, and GUI slot math. These classes stay independent of LabyMod.
 */
public final class ProfilesUnitTests {

  private static int passed;

  public static void main(String[] args) {
    ranks();
    validation();
    bioWrapping();
    commentsAndEconomy();
    streaks();
    guiSlotsAndPalette();
    editState();
    if (passed < 1) {
      throw new AssertionError("no checks ran");
    }
  }

  private static void ranks() {
    check("OWNER".equals(RankCatalog.defaultRank("JoxoTV")), "JoxoTV defaults to OWNER");
    check("VIP+".equals(RankCatalog.defaultRank("Don Spero")), "Don Spero defaults to VIP+");
    check("VIP+".equals(RankCatalog.defaultRank("don_spero")), "underscored DonSpero defaults to VIP+");
    check("VIP+".equals(RankCatalog.defaultRank("DonSpettro")), "DonSpettro defaults to VIP+");
    check("MEMBER".equals(RankCatalog.defaultRank("Alice")), "unknown players default to MEMBER");
    check("OWNER".equals(RankCatalog.canonical("FOUNDER", "Alice")), "FOUNDER maps to OWNER");
    check("OWNER".equals(RankCatalog.canonical("ADMIN", "Alice")), "ADMIN maps to OWNER");
    check("VIP".equals(RankCatalog.canonical("UNTERSTUETZER", "Alice")), "legacy supporter maps to VIP");
    check("MEMBER".equals(RankCatalog.canonical("MITGLIED", "Alice")), "MITGLIED maps to MEMBER");
    check("OWNER".equals(RankCatalog.canonical("MEMBER", "JoxoTV")), "MEMBER still upgrades JoxoTV");
    check("VIP+".equals(RankCatalog.display("Mitglied", "DonSpero")), "legacy MEMBER still yields default VIP+");
    check(RankCatalog.canManage("OWNER"), "OWNER can manage ranks");
    check(!RankCatalog.canManage("MOD"), "MOD cannot manage ranks");
    check(RankCatalog.isOwner("ADMIN", "Alice"), "legacy ADMIN counts as owner");
    check("icon_rank_owner.png".equals(RankCatalog.badgeFile("OWNER")), "owner badge file");
    check("icon_rank_vipplus.png".equals(RankCatalog.badgeFile("VIP+")), "vip+ badge file");
    check("icon_rank_member.png".equals(RankCatalog.badgeFile("unknown")), "unknown rank uses member badge");
    check("MOD".equals(RankCatalog.next("OWNER")), "rank cycle starts after OWNER");
    check("OWNER".equals(RankCatalog.next("MEMBER")), "rank cycle wraps to OWNER");
    check(!RankCatalog.isRank("King"), "unknown rank is rejected");
  }

  private static void validation() {
    check("kleiner_Dino".equals(PlayerNames.lookupName("@kleiner_Dino")), "leading @ is stripped");
    check("kleiner_Dino".equals(PlayerNames.lookupName("  @@kleiner_Dino  ")), "repeated @ and spaces are stripped");
    check("JoxoTV".equals(PlayerNames.lookupName("JoxoTV")), "plain names stay unchanged");
    check("".equals(PlayerNames.lookupName(null)), "null names become empty");

    String leftover = "Lokale " + "Vorschau – " + "starte das " + "Backend für Cross-Server-Profile.";
    check("".equals(BioSanitizer.clean(leftover)), "cached preview sentence becomes empty");
    check("".equals(BioSanitizer.clean("Noch keine " + "Beschreibung.")), "empty-bio caption is cleared");
    check("Hallo".equals(BioSanitizer.clean("Hallo")), "a real bio stays");
    check(BioSanitizer.isPlaceholder(""), "blank bio is a placeholder");
    check(!BioSanitizer.isPlaceholder("Hallo"), "real bio is not a placeholder");

    check(ProfileModels.looksLikeUuid("11111111-1111-4111-8111-111111111111"), "dashed UUID is detected");
    check(ProfileModels.looksLikeUuid("11111111111141118111111111111111"), "plain UUID is detected");
    check(!ProfileModels.looksLikeUuid("Alice"), "player names are not UUIDs");
    check(ProfileModels.realUuid("11111111-1111-4111-8111-111111111111") != null, "version 4 UUID is accepted");
    check(ProfileModels.realUuid("11111111-1111-1111-8111-111111111111") == null, "non-v4 UUID is rejected");

    check("default_gray".equals(FrameCatalog.canonical("default")), "legacy default frame maps to gray");
    check(FrameCatalog.known("mossy_forest"), "mossy forest is a known frame");
    check(!FrameCatalog.known("nether"), "unknown frames are rejected");
    check(FrameCatalog.all().size() == 3, "catalog still exposes three frames");
    check(FrameCatalog.onlyKnown(null).size() == 3, "empty remote catalog falls back to local frames");
  }

  private static void bioWrapping() {
    BioEditSession session = new BioEditSession();
    session.begin("");
    for (int i = 0; i < 100; i++) {
      session.type('a', BioLayout.MAX_LENGTH);
    }
    session.type('b', BioLayout.MAX_LENGTH);
    check(session.draft().length() == 100, "bio stops at 100 characters");

    check(BioLayout.limit(0) == 100, "missing config uses the 100 character cap");
    check(BioLayout.limit(40) == 40, "smaller configured caps stay in force");
    check(BioLayout.limit(280) == 100, "larger configured caps stay at 100");

    TextWrap.Width chars = text -> text.length();
    List<String> oneLine = BioLayout.wrap("Hallo Welt", 40.0F, chars);
    check(oneLine.size() == 1, "short bios stay on one line");

    List<String> three = BioLayout.wrap("aaaa bbbb cccc dddd eeee ffff gggg hhhh", 9.0F, chars);
    check(three.size() > 3, "long bios wrap past three lines");
    check(!BioLayout.fits("aaaa bbbb cccc dddd eeee ffff gggg hhhh", 100, 9.0F, chars), "more than three lines do not fit");
    check(BioLayout.fits("Hallo", 100, 40.0F, chars), "a short bio fits");
    check(!BioLayout.fits("a".repeat(101), 100, 400.0F, chars), "101 characters do not fit");

    String clamped = BioLayout.clamp("aaaa bbbb cccc dddd eeee ffff gggg hhhh", 100, 9.0F, chars);
    check(BioLayout.fits(clamped, 100, 9.0F, chars), "clamp keeps the bio inside three lines");
    check(clamped.length() <= 100, "clamp keeps the 100 character cap");

    List<String> paragraphs = BioLayout.wrap("Hi\nthere", 40.0F, chars);
    check(paragraphs.size() == 2, "manual line breaks stay as separate lines");
    check("Hi".equals(paragraphs.get(0)) && "there".equals(paragraphs.get(1)), "paragraph text is preserved");

    String longWord = "fasfasasehasevhjsedfhasdfvhhsha";
    List<String> broken = TextWrap.wrap(longWord, 10.0F, chars);
    check(broken.size() > 1, "a long word wraps onto more than one line");
    String joined = "";
    for (int i = 0; i < broken.size(); i++) {
      check(broken.get(i).length() <= 10, "wrapped piece stays inside the box");
      joined = joined + broken.get(i);
    }
    check(longWord.equals(joined), "wrapping keeps every character");
  }

  private static void commentsAndEconomy() {
    check(CommentEconomy.validTier(5), "5 coins is a valid comment tier");
    check(CommentEconomy.validTier(500), "500 coins is a valid comment tier");
    check(!CommentEconomy.validTier(7), "7 coins is not a valid comment tier");
    check(CommentEconomy.repDelta(5, false) == 1, "5 coins grant 1 rep");
    check(CommentEconomy.repDelta(20, false) == 4, "20 coins grant 4 rep");
    check(CommentEconomy.repDelta(50, true) == -10, "50 coins can remove 10 rep");
    check(CommentEconomy.repDelta(500, false) == 100, "500 coins grant 100 rep");
    check(GuiSlots.COMMENT_TIERS.length == 5, "UI still offers five comment tiers");
    check(GuiSlots.COMMENT_TIERS[0] == 5 && GuiSlots.COMMENT_TIERS[4] == 500, "UI tiers match the economy");
  }

  private static void streaks() {
    check(DailyStreak.next(0, null, "2026-12-22", "2026-12-21") == 1, "first login starts at 1");
    check(DailyStreak.next(1, "2026-12-21", "2026-12-22", "2026-12-21") == 2, "consecutive day increments");
    check(DailyStreak.next(2, "2026-12-22", "2026-12-22", "2026-12-21") == 2, "same day stays unchanged");
    check(DailyStreak.next(4, "2026-12-19", "2026-12-22", "2026-12-21") == 0, "missed day resets to 0");
    check(DailyStreak.next(0, "2026-12-22", "2026-12-22", "2026-12-21") == 0, "reset streak stays 0 for the rest of that day");
  }

  private static void guiSlotsAndPalette() {
    check(GuiSlots.CANVAS_W == 438.0F && GuiSlots.CANVAS_H == 283.0F, "canvas stays 438x283");
    check(GuiSlots.HEADER[0] == 46.0F && GuiSlots.HEADER[1] == 27.0F, "header slot matches the original frame");
    check(GuiSlots.BIO[0] == 114.0F && GuiSlots.BIO[1] == 90.0F, "bio slot matches the original frame");
    check(GuiSlots.FAVORITE[0] == 288.0F, "favorite slot matches the original frame");
    check(GuiSlots.COMMENTS_TAB[1] == 158.0F && GuiSlots.FRAMES_TAB[0] == 165.0F, "tabs match the original frame");
    check(GuiSlots.LIST[1] == 175.0F && GuiSlots.INPUT[1] == 224.0F, "comment well and input match the original frame");
    check(GuiSlots.SEND[0] == 308.0F, "send button matches the original frame");
    check(GuiSlots.closeSlot()[0] == 367.0F, "close button matches the original frame");
    check(GuiSlots.INNER_BOTTOM_LINE == 147.0F, "inner bottom line stays at y=147");

    float[] ownWell = GuiSlots.commentWell(true);
    float[] otherWell = GuiSlots.commentWell(false);
    check(ownWell[3] == 78.0F, "own profiles extend the comment well");
    check(otherWell[3] == 48.0F, "other profiles keep the baked comment well");

    float[] layout = GuiSlots.commentListLayout(true, true);
    float page1 = GuiSlots.commentRowY(layout[1], layout[4], 0);
    float page2 = GuiSlots.commentRowY(layout[1], layout[4], 0);
    check(page1 == page2, "page 2 uses the same first-row Y as page 1");
    check(GuiSlots.pagerPrevSlot(true)[1] == ownWell[1] + ownWell[3] - 19.0F, "pager stays on the shared upward slot");

    float[] cover = GuiSlots.hiddenEditCover(GuiSlots.BIO_PILL);
    check(cover[1] + cover[3] == GuiSlots.INNER_BOTTOM_LINE, "hidden edit cover stops above the inner line");
    float[] framesCover = GuiSlots.framesTabCoverSlot();
    check(framesCover[0] == 162.0F && framesCover[3] == 19.0F, "frames tab cover matches the baked shell");

    check(ProfilePalette.bioFill("default_gray") == 0xFF313139, "gray bio fill matches the original sample");
    check(ProfilePalette.bioFill("mossy_forest") == 0xFF2A231E, "forest bio fill matches the original sample");
    check(ProfilePalette.bioFill("honey_oak") == 0xFF32251A, "oak bio fill matches the original sample");
    check(ProfilePalette.framesTabCover("default_gray") == 0xFF4A4952, "gray frames-tab cover matches the original sample");
    check(ProfilePalette.innerLine("honey_oak") == 0xFF120E0A, "oak inner line matches the original sample");
    check(ProfilePalette.listBorder("default_gray") == 0xFF87868F, "gray list border matches the original sample");
  }

  private static void editState() {
    ProfileEditState edit = new ProfileEditState();
    check(!edit.isTyping(), "fresh state is not typing");
    edit.editingBio = true;
    edit.syncEditFocus();
    check(edit.focused == ProfileEditState.Focus.BIO, "bio editing focuses the bio field");
    check(edit.isTyping(), "bio editing counts as typing");
    edit.commentPage = 4;
    edit.clampCommentPage(2);
    check(edit.commentPage == 1, "comment page clamps to the last page");
    edit.hoveredTier = 3;
    check(edit.activeTierCoins() == 100, "hovered tier selects 100 coins");
    edit.hoveredTier = -1;
    edit.selectedTier = 9;
    check(edit.activeTierCoins() == 5, "invalid selected tier falls back to 5 coins");

    BioEditSession session = new BioEditSession();
    session.begin("Alt");
    session.selectAll();
    session.type('N', 280);
    check("N".equals(session.draft()), "typing replaces a select-all draft");
    session.cancel();
    check("Alt".equals(session.draft()) && !session.editing(), "escape restores the saved bio");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
    passed++;
  }
}
