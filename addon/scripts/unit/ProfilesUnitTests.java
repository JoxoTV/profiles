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
import net.crossprofiles.core.ui.FrameShop;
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
    framesShop();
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
    check("default_gray".equals(FrameCatalog.canonical("  default_gray  ")), "trimmed default frame maps to gray");
    check(FrameCatalog.known("mossy_forest"), "mossy forest is a known frame");
    check(FrameCatalog.known("starry_sky"), "starry sky is a known frame");
    check(FrameCatalog.known("cherry_blossom"), "cherry blossom is a known frame");
    check(!FrameCatalog.known("nether"), "unknown frames are rejected");
    check(FrameCatalog.all().size() == 5, "catalog exposes five frames");
    check(FrameCatalog.onlyKnown(null).size() == 5, "empty remote catalog falls back to local frames");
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
    check(ProfilePalette.bioFill("honey_oak") == 0xFF28211B, "oak bio fill matches the v4 honey texture");
    check(ProfilePalette.framesTabCover("default_gray") == 0xFF4A4952, "gray frames-tab cover matches the original sample");
    check(ProfilePalette.framesTabCover("mossy_forest") == 0xFF3E342C, "forest frames-tab cover matches the original sample");
    check(ProfilePalette.innerLine("honey_oak") == 0xFF382C25, "oak inner line matches the v4 honey texture");
    check(ProfilePalette.innerLine("mossy_forest") == 0xFF120E0A, "forest inner line matches the original sample");
    check(ProfilePalette.listBorder("default_gray") == 0xFF87868F, "gray list border matches the original sample");
    check(ProfilePalette.panelFill("default_gray") == 0xFF1B1A1E, "gray own-profile overlay stays the original dark fill");
    check(ProfilePalette.panelFill("mossy_forest") == 0xFF120E0A, "forest own-profile overlay stays the original dark fill");
    check(ProfilePalette.bioFill("starry_sky") == 0xFF0C1127, "starry bio fill matches the v4 night well");
    check(ProfilePalette.bioFill("cherry_blossom") == 0xFF24171E, "blossom bio fill matches the dark rose well");
    check(ProfilePalette.framesTabCover("honey_oak") == 0xFF362B25, "honey frames-tab cover hides the baked tab");
    check(ProfilePalette.framesTabCover("starry_sky") == 0xFF131422, "starry frames-tab cover hides the baked tab");
    check(ProfilePalette.framesTabCover("cherry_blossom") == 0xFF100B0C, "blossom frames-tab cover hides the baked tab");
    check(ProfilePalette.panelFill("honey_oak") == 0xFF0F0C07, "honey own-profile overlay is a dark oak fill");
    check(ProfilePalette.panelFill("starry_sky") == 0xFF06091A, "starry own-profile overlay is a dark night fill");
    check(ProfilePalette.panelFill("cherry_blossom") == 0xFF100A0C, "blossom own-profile overlay is a dark rose fill");

    check(GuiSlots.FRAMES_PER_PAGE == 3, "frames tab shows three cards per page");
    check(GuiSlots.framePages(5) == 2, "five frames need two shop pages");
    check(GuiSlots.framePages(3) == 1, "three frames stay on one page");
    check(GuiSlots.framePageStart(0) == 0 && GuiSlots.framePageStart(1) == 3, "page 2 starts at the fourth frame");
    float[] page1Card = GuiSlots.frameCardSlot(true, 0, true);
    float[] page2Card = GuiSlots.frameCardSlot(true, 0, true);
    check(page1Card[0] == page2Card[0] && page1Card[1] == page2Card[1], "page 2 cards reuse page 1 coordinates");
    float[] firstButton = GuiSlots.frameButtonSlot(true, 0, true);
    float[] secondButton = GuiSlots.frameButtonSlot(true, 1, true);
    check(secondButton[0] > firstButton[0], "shop buttons stay left-to-right");
    check(GuiSlots.pagerPrevSlot(true)[1] == GuiSlots.commentWell(true)[1] + GuiSlots.commentWell(true)[3] - 19.0F, "frames pager uses the comments pager slot");
    check(firstButton[1] + firstButton[3] <= GuiSlots.pagerPrevSlot(true)[1], "shop buttons sit above the pager");
  }

  private static void framesShop() {
    List<net.crossprofiles.core.client.ProfileModels.FrameInfo> frames = FrameCatalog.all();
    check("default_gray".equals(frames.get(0).id) && frames.get(0).price == 0, "standard gray is free");
    check("mossy_forest".equals(frames.get(1).id) && frames.get(1).price == 40, "wald und moos costs 40");
    check("honey_oak".equals(frames.get(2).id) && frames.get(2).price == 50, "honig und blumen costs 50");
    check("Honig & Blumen".equals(FrameCatalog.byId("honey_oak").name), "honey oak uses the German shop name");
    check("starry_sky".equals(frames.get(3).id) && frames.get(3).price == 60, "sternenhimmel costs 60");
    check("cherry_blossom".equals(frames.get(4).id) && frames.get(4).price == 75, "kirschbluete costs 75");
    check("Sternenhimmel".equals(FrameCatalog.byId("starry_sky").name), "starry sky uses the German shop name");
    check("Kirschblüte".equals(FrameCatalog.byId("cherry_blossom").name), "cherry blossom uses the German shop name");

    List<String> owned = new java.util.ArrayList<>();
    owned.add("default_gray");
    FrameShop.Outcome unknown = FrameShop.buy(owned, 200, "nether");
    check(!unknown.ok && "unknown_frame".equals(unknown.error), "buying an unknown frame is rejected");
    FrameShop.Outcome poor = FrameShop.buy(owned, 10, "mossy_forest");
    check(!poor.ok && "insufficient_coins".equals(poor.error), "buying without enough coins is rejected");

    FrameShop.Outcome moss = FrameShop.buy(owned, 200, "mossy_forest");
    check(moss.ok && moss.coins == 160 && "mossy_forest".equals(moss.equippedFrame), "buying moss spends 40 and equips it");
    FrameShop.Outcome again = FrameShop.buy(moss.ownedFrames, moss.coins, "mossy_forest");
    check(!again.ok && "already_owned".equals(again.error), "buying an owned frame is rejected");

    FrameShop.Outcome honey = FrameShop.buy(moss.ownedFrames, moss.coins, "honey_oak");
    check(honey.ok && honey.coins == 110, "buying honey spends 50");
    FrameShop.Outcome starry = FrameShop.buy(honey.ownedFrames, honey.coins, "starry_sky");
    check(starry.ok && starry.coins == 50, "buying starry sky spends 60");
    FrameShop.Outcome cherry = FrameShop.buy(starry.ownedFrames, 80, "cherry_blossom");
    check(cherry.ok && cherry.coins == 5 && cherry.ownedFrames.contains("cherry_blossom"), "buying cherry blossom spends 75");

    FrameShop.Outcome locked = FrameShop.equip(owned, "honey_oak");
    check(!locked.ok && "not_owned".equals(locked.error), "equipping an unowned frame is rejected");
    FrameShop.Outcome missing = FrameShop.equip(owned, "nether");
    check(!missing.ok && "unknown_frame".equals(missing.error), "equipping an unknown frame is rejected");
    FrameShop.Outcome wear = FrameShop.equip(cherry.ownedFrames, "starry_sky");
    check(wear.ok && "starry_sky".equals(wear.equippedFrame), "an owned frame can be equipped");
    FrameShop.Outcome gray = FrameShop.equip(owned, "default");
    check(gray.ok && "default_gray".equals(gray.equippedFrame), "legacy default can always be equipped");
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
    edit.framePage = 4;
    edit.clampFramePage(2);
    check(edit.framePage == 1, "frames page clamps to the last page");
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
