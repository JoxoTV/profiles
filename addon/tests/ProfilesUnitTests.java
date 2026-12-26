package net.crossprofiles.core;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.command.CommandSuggestions;
import net.crossprofiles.core.command.ProfileAction;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.CommentText;
import net.crossprofiles.core.shared.DailyStreak;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.IdleTimer;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.Shop;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.BioLayout;
import net.crossprofiles.core.ui.CardSize;
import net.crossprofiles.core.ui.CommentOrder;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.PlayerLookup;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.ShopArt;
import net.crossprofiles.core.ui.TextDraft;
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
    emojis();
    commentsAndEconomy();
    commentOrder();
    idleTimer();
    streaks();
    guiSlotsAndPalette();
    badges();
    textures();
    catalogs();
    shop();
    commandSuggestions();
    editState();
    playerLookup();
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
    check("VIP+".equals(RankCatalog.canonical("Mitglied", "DonSpero")), "legacy MEMBER still yields default VIP+");
    check(RankCatalog.isFounderAccount("JoxoTV") && RankCatalog.isFounderAccount("joxotv"), "JoxoTV can manage ranks");
    check(!RankCatalog.isFounderAccount("Alice") && !RankCatalog.isFounderAccount(null), "nobody else can manage ranks");
    check(!RankCatalog.isFounderAccount("Joxo_TV") && "MEMBER".equals(RankCatalog.defaultRank("Joxo_TV")), "a similar name is a different player");
    check("OWNER".equals(RankCatalog.canonical("ADMIN", "Alice")) && !RankCatalog.isFounderAccount("Alice"), "even the rank FOUNDER does not give the rights of JoxoTV");
    check("rank_founder.png".equals(RankCatalog.badgeFile("OWNER")), "owner shows the founder badge");
    check("rank_vipplus.png".equals(RankCatalog.badgeFile("VIP+")), "vip+ badge file");
    check("rank_member.png".equals(RankCatalog.badgeFile("unknown")), "unknown rank uses member badge");
    check("TEAM".equals(RankCatalog.canonical("team", "Alice")) && "rank_team.png".equals(RankCatalog.badgeFile("TEAM")), "team members have their own rank");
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
    for (String insult : List.of("Du Hurensohn", "du bist ein ARSCHLOCH!", "4rschl0ch", "H u r e", "h.u.r.e", "huuuure", "Hure69", "hure123", "Idiot!", "Fick dich", "f1ck d1ch",
        "Mi$$geburt", "you are a b!tch", "motherfucker", "niggger", "Hundesöhne und Hundesohn", "NEGGER", "Neger", "n1gga", "N*gger", "h*re", "f*tze", "b*tch", "huso", "HDF du", "stfu", "Hurrensohn", "Hurensonn", "Arschlch", "fck you", "Spacko", "ass hole", "Dumme Sau", "du Opfer", "halt die Fresse", "Halt's Maul", "Verpiss dich!", "amk", "kurwa", "Sohn einer Hure", "Loser", "Schwachkopf", "Hur:heart:ensohn", "Vollidiot :happy:")) {
      check(BioSanitizer.clean(insult).equals(BioSanitizer.LOCKED), insult + " is locked");
    }
    for (String harmless : List.of("Marsch auf den Berg", "Barsch und Lachs", "Schlamperei im Haus", "Ich komme aus Nigeria", "spastische Spinalparalyse", "grass hole in the ground",
        "Klasse Analyse, Assistent!", "Fan von Johnny Depp", "Uhren sind toll", "Hurra, 1000 Level!", "He sniggered", "Scunthorpe United", "Ich baue gern und mag Pixel-Art :heart:", "Massage und Passage", "1337 Punkte", "Montenegro und Niger", "Negativ denken", "5 * 3 = 15", "*** Hallo ***", "* wichtig *", "Regenbogen", "Megger und Bagger", "Headshot HS",
        "Ich spiele auf Hypixel", "Der Neffe vom Jaeger", "Hundesport", "Hase und Igel", "nice builds", "Big fan of redstone", "Schule nervt", "Nordseekueste", "Fackeln", "Er flickt Netze", "I need a diamond hoe", "FCK Fan", "Ich bin Nigar", "fette Sauce", "dumme Frage", "Gruess deine Mutter", "Maine Coon", "Pute mit Reis", "Der Schwanz der Katze", "Ich bin schwul", "Ich bin gay und stolz",
        "Mein Opa ist Jude", "Bei uns wohnt eine Kuh", "halt dich fest", "Assistent", "Passat", "Klassik", "Ich bin behindert", "Nutella", "Penne mit Pesto", "Spaten", "Dickes Buch", "Hallo ihr Lieben")) {
      check(!BioSanitizer.clean(harmless).equals(BioSanitizer.LOCKED), harmless + " stays");
    }
    check(BioSanitizer.clean(BioSanitizer.LOCKED).equals(BioSanitizer.LOCKED), "a locked bio stays locked");

    check(ProfileModels.looksLikeUuid("11111111-1111-4111-8111-111111111111"), "dashed UUID is detected");
    check(ProfileModels.looksLikeUuid("11111111111141118111111111111111"), "plain UUID is detected");
    check(!ProfileModels.looksLikeUuid("Alice"), "player names are not UUIDs");
    check(ProfileModels.realUuid("11111111-1111-4111-8111-111111111111") != null, "version 4 UUID is accepted");
    check(ProfileModels.realUuid("11111111-1111-1111-8111-111111111111") == null, "non-v4 UUID is rejected");
    check(!ProfileModels.looksLikeUuid(null) && !ProfileModels.looksLikeUuid("1-1-1-1-1"), "short forms are not UUIDs");
    check(PlayerNames.isValid("kleiner_Dino") && !PlayerNames.isValid("bad-name") && !PlayerNames.isValid("this_name_is_too_long"), "only real player names are valid");
  }

  private static void emojis() {
    String happy = EmojiCatalog.encode(":happy:");
    check(happy.length() == 1 && EmojiCatalog.of(happy.charAt(0)).name().equals("happy"), "a name becomes one character");
    check(EmojiCatalog.encode("Hi :HAPPY::fire: um 12:30: :nope: :").equals("Hi " + happy + EmojiCatalog.encode(":fire:") + " um 12:30: :nope: :"), "only known names change");
    check(EmojiCatalog.encode("\uD83D\uDE04").equals(happy) && EmojiCatalog.encode("\u2764\uFE0F").equals(EmojiCatalog.encode(":heart:")), "pasted emojis change, too");
    check(BioSanitizer.clean("Hallo :smile:").equals("Hallo " + happy), "stored names become emojis");
    check(EmojiCatalog.of('a') == null && EmojiCatalog.of((char) (happy.charAt(0) + EmojiCatalog.all().size())) == null, "other characters are no emojis");
    Set<String> names = new HashSet<>();
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      for (String name : emoji.names()) {
        check(names.add(name), name + " belongs to one emoji");
        check(EmojiCatalog.encode(":" + name + ":").equals(String.valueOf(emoji.sign())), name + " can be typed");
      }
    }
    check("ha".equals(EmojiCatalog.openName("Hi :Ha")) && "".equals(EmojiCatalog.openName(":")) && "".equals(EmojiCatalog.openName(happy + ":")), "a colon starts a name");
    check(EmojiCatalog.openName("Uhr:") == null && EmojiCatalog.openName("a : b") == null && EmojiCatalog.openName("a") == null, "a normal colon does not");

    ProfileEditState.Limits limits = new ProfileEditState.Limits(10, 10);
    ProfileEditState edit = new ProfileEditState();
    edit.startBio("Hi", 0L);
    edit.paste(" :Fir", limits);
    check(edit.emojis.size() == 1 && edit.emojis.get(0).name().equals("fire"), "the picker shows what fits");
    edit.pickEmoji(0, limits);
    check(edit.bioDraft.equals("Hi " + EmojiCatalog.encode(":fire:")) && edit.emojis.isEmpty(), "a choice replaces the typed name and closes the picker");
    edit.backspace();
    check(edit.bioDraft.equals("Hi "), "one key press removes an emoji");
    edit.toggleEmojis();
    for (int i = 0; i < 20; i++) {
      edit.pickEmoji(0, limits);
    }
    check(edit.bioDraft.length() == 10 && edit.emojis.size() == EmojiCatalog.all().size(), "the button keeps the picker open, and the limit stays");
    edit.toggleEmojis();
    check(edit.emojis.isEmpty(), "the button closes it again");
    edit.toggleEmojis();
    edit.stopEditing();
    check(edit.emojis.isEmpty(), "the picker closes with the editor");

    float[] last = GuiSlots.emojiCell(false, EmojiCatalog.all().size(), EmojiCatalog.all().size() - 1);
    float[] picker = GuiSlots.emojiPicker(false, EmojiCatalog.all().size());
    check(inside(last, picker) && last[1] + last[3] + 11 <= picker[1] + picker[3], "all emojis and the name fit into the picker");
    check(picker[1] + picker[3] <= GuiSlots.list(true)[1] + GuiSlots.list(true)[3], "the picker ends inside of the profile");
    check(GuiSlots.emojiPicker(false, 1)[3] < GuiSlots.emojiPicker(false, 11)[3] && GuiSlots.emojiPicker(false, 1) == GuiSlots.emojiPicker(false, 10), "few emojis need a small picker");
    check(inside(GuiSlots.EMOJI_BUTTON, GuiSlots.BIO) && GuiSlots.EMOJI_BUTTON[0] + GuiSlots.EMOJI_BUTTON[2] <= GuiSlots.BIO_EDIT[0], "the button stands next to the save button");
  }

  private static void bioWrapping() {
    TextDraft session = new TextDraft();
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

    String fiveLines = "aaaa bbbb cccc dddd eeee ffff gggg hhhh iiii";
    check(BioLayout.wrap(fiveLines, 9.0F, chars).size() == 5, "long bios wrap past four lines");
    check(BioLayout.maxScroll(5) == 1 && BioLayout.maxScroll(4) == 0 && BioLayout.maxScroll(1) == 0, "only bios with more than four lines scroll");
    check(fiveLines.equals(BioLayout.clamp(fiveLines, 100)), "saving keeps the lines below the box");
    check(BioLayout.clamp("a".repeat(130), 100).length() == 100, "clamp keeps the 100 character cap");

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
    check("Hallo".equals(TextWrap.ellipsize("Hallo", 5.0F, chars)), "short text is not cut");
    check("Hal...".equals(TextWrap.ellipsize("Hallo Welt", 6.0F, chars)), "long text is cut with dots");
  }

  private static void commentsAndEconomy() {
    ZoneId berlin = ZoneId.of("Europe/Berlin");
    check("24.12.2026".equals(CommentDate.format(1798142870706L, berlin)), "comments show the day they were written");
    check("25.12.2026".equals(CommentDate.format(1798153200000L, berlin)), "the day changes at midnight of the player");
    check(CommentDate.format(0L, berlin).isEmpty(), "comments without a time show no date");

    check(CommentEconomy.validTier(5), "5 coins is a valid comment tier");
    check(CommentEconomy.validTier(500), "500 coins is a valid comment tier");
    check(!CommentEconomy.validTier(7), "7 coins is not a valid comment tier");
    check(CommentEconomy.repDelta(5, false) == 1, "5 coins grant 1 rep");
    check(CommentEconomy.repDelta(20, false) == 4, "20 coins grant 4 rep");
    check(CommentEconomy.repDelta(50, true) == -10, "50 coins can remove 10 rep");
    check(CommentEconomy.repDelta(500, false) == 100, "500 coins grant 100 rep");
    check(CommentEconomy.TIERS.length == 5, "UI still offers five comment tiers");
    check(CommentEconomy.TIERS[0] == 5 && CommentEconomy.TIERS[4] == 500, "UI tiers match the economy");

    check(CommentText.clean("  Hallo :fire:  ", 180).equals("Hallo " + EmojiCatalog.typed("fire").sign()), "names in a comment turn into emojis");
    check(CommentText.clean("a".repeat(200), 180).length() == 180 && CommentText.clean(null, 180).isEmpty(), "comments are cut to the limit");
    check(CommentText.problem(CommentText.clean("Cooles Profil!", 180)) == null, "a friendly comment is fine");
    check("empty_comment".equals(CommentText.problem(CommentText.clean("   ", 180))), "an empty comment is refused");
    for (String insult : List.of("Du Hurensohn", "4rschl0ch", "h.u.r.e", "Hur:heart:ensohn")) {
      check("insult".equals(CommentText.problem(CommentText.clean(insult, 180))), "the insult " + insult + " is refused in comments, too");
    }
  }

  private static void commentOrder() {
    ProfileModels.Comment old = comment(1L, 100, false);
    ProfileModels.Comment bad = comment(2L, -4, false);
    ProfileModels.Comment fresh = comment(3L, 1, false);
    List<ProfileModels.Comment> stored = List.of(old, bad, fresh);
    check(CommentOrder.NEWEST.apply(stored).equals(List.of(fresh, bad, old)), "the newest comment comes first");
    check(CommentOrder.BEST.apply(stored).equals(List.of(old, fresh, bad)), "the comment with the most reputation comes first");
    check(CommentOrder.POSITIVE.apply(stored).equals(List.of(fresh, old)), "bad comments can be left out");
    ProfileModels.Comment pinned = comment(0L, 4, true);
    for (CommentOrder order : CommentOrder.values()) {
      check(order.apply(List.of(old, bad, pinned, fresh)).get(0) == pinned, "the pinned comment is always the first one");
    }
    check(CommentOrder.NEWEST.next().next().next() == CommentOrder.NEWEST, "after the last order, the first one comes again");
  }

  private static ProfileModels.Comment comment(long createdAt, int rep, boolean pinned) {
    ProfileModels.Comment comment = new ProfileModels.Comment();
    comment.createdAt = createdAt;
    comment.repGranted = rep;
    comment.pinned = pinned;
    return comment;
  }

  private static void idleTimer() {
    IdleTimer idle = new IdleTimer();
    long minute = 60_000L;
    idle.reset(1_000L);
    idle.update(1, 64, 1, 90, 0, 1_000L);
    idle.update(1, 64, 1, 90, 0, 4 * minute);
    check(!idle.away(4 * minute), "somebody who rests for four minutes is still there");
    check(idle.away(1_000L + 5 * minute), "after five minutes without moving, somebody is away");
    idle.update(1, 64, 1, 91, 0, 6 * minute);
    check(!idle.away(6 * minute), "looking around counts as moving");
    idle.update(2, 64, 1, 91, 0, 8 * minute);
    check(!idle.away(12 * minute) && idle.away(13 * minute), "the time starts again with every step");
  }

  private static void streaks() {
    LocalDate today = LocalDate.of(2026, 12, 22);
    check(DailyStreak.next(0, "", today) == 0 && DailyStreak.next(0, "2026-12-21", today) == 1, "the first login starts at 0, and the next day makes 1");
    check(DailyStreak.next(1, "2026-12-21", today) == 2, "consecutive day increments");
    check(DailyStreak.next(2, "2026-12-22", today) == 2, "same day stays unchanged");
    check(DailyStreak.next(4, "2026-12-19", today) == 0, "missed day resets to 0");
    check(DailyStreak.next(0, "2026-12-22", today) == 0, "reset streak stays 0 for the rest of that day");
    check(DailyStreak.next(5, "2026-12-31", LocalDate.of(2027, 1, 1)) == 6, "the streak survives New Year");
  }

  private static void guiSlotsAndPalette() {
    float[][] shared = {
        GuiSlots.CLOSE, GuiSlots.PORTRAIT, GuiSlots.FLAME, GuiSlots.REP,
        GuiSlots.RANK, GuiSlots.BIO, GuiSlots.FAVORITE, GuiSlots.COMMENTS_TAB, GuiSlots.PAGER_PREV,
        GuiSlots.PAGER_LABEL, GuiSlots.PAGER_NEXT, GuiSlots.ORDER
    };
    noOverlap("own profile", shared, GuiSlots.HEADER, GuiSlots.COIN, GuiSlots.FRAMES_TAB, GuiSlots.DECO_TAB, GuiSlots.OWN_LIST);
    noOverlap("visited profile", shared, GuiSlots.VISITOR_HEADER, GuiSlots.LIST, GuiSlots.INPUT, GuiSlots.SEND);
    check(inside(GuiSlots.BIO_EDIT, GuiSlots.BIO), "bio edit button sits in the bio box");
    check(inside(GuiSlots.FAVORITE_EDIT, GuiSlots.FAVORITE), "favorite edit button sits in the favorite box");
    check(inside(GuiSlots.FAVORITE_FIELD, GuiSlots.FAVORITE), "favorite input sits in the favorite box");
    check(inside(GuiSlots.COMMENT_FIELD, GuiSlots.INPUT) && inside(GuiSlots.SIGN_TOGGLE, GuiSlots.INPUT), "comment input and sign toggle sit in the comment bar");
    check(GuiSlots.SIGN_TOGGLE[0] >= GuiSlots.COMMENT_FIELD[0] + GuiSlots.COMMENT_FIELD[2], "sign toggle does not cover the input");
    noOverlap("comment bar", new float[][] {GuiSlots.COMMENT_FIELD, GuiSlots.COMMENT_EMOJI}, GuiSlots.SIGN_TOGGLE);
    check(inside(GuiSlots.COMMENT_EMOJI, GuiSlots.INPUT), "the emoji button sits in the comment bar");
    for (int count : new int[] {1, 11, EmojiCatalog.all().size()}) {
      float[] picker = GuiSlots.emojiPicker(true, count);
      noOverlap("comment emojis", new float[][] {picker, GuiSlots.INPUT}, GuiSlots.TIER_POPUP);
      check(inside(picker, new float[] {49, 30, 340, 220}), "the emojis for a comment stay in the card");
      for (int i = 0; i < count; i++) {
        check(inside(GuiSlots.emojiCell(true, count, i), picker), "every emoji stays in the picker");
      }
    }
    check(inside(GuiSlots.QUESTION_YES, GuiSlots.QUESTION) && inside(GuiSlots.QUESTION_NO, GuiSlots.QUESTION), "both answers sit in the question");
    noOverlap("question", new float[][] {GuiSlots.QUESTION_YES}, GuiSlots.QUESTION_NO);
    check(BioLayout.TEXT_Y + BioLayout.VISIBLE_LINES * BioLayout.LINE_HEIGHT <= GuiSlots.BIO_EDIT[1], "bio text ends above the edit button");
    check(inside(BioLayout.SCROLLBAR, GuiSlots.BIO) && BioLayout.SCROLLBAR[0] >= BioLayout.TEXT_X + BioLayout.TEXT_W, "bio scrollbar sits in the box next to the text");
    check(GuiSlots.RANK[2] >= GuiSlots.BADGE_W && GuiSlots.RANK[3] >= GuiSlots.BADGE_H, "rank badge fits its slot");

    for (boolean own : new boolean[] {true, false}) {
      for (int row = 0; row < GuiSlots.commentsPerPage(own); row++) {
        float[] slot = GuiSlots.commentRow(own, row);
        check(inside(slot, GuiSlots.list(own)), "comment rows stay in the list");
        check(inside(GuiSlots.deleteButton(own, row), slot) && inside(GuiSlots.secondButton(own, row), slot), "both buttons stay in their row");
        noOverlap("comment buttons", new float[][] {GuiSlots.deleteButton(own, row)}, GuiSlots.secondButton(own, row));
      }
    }
    for (Catalog shop : Catalog.values()) {
      for (int i = 0; i < GuiSlots.itemsPerPage(shop); i++) {
        check(inside(GuiSlots.shopCard(shop, i), GuiSlots.OWN_LIST), "shop cards stay in the list");
        check(inside(GuiSlots.shopButton(shop, i), GuiSlots.shopCard(shop, i)), "shop buttons stay in their card");
      }
    }
    for (int i = 0; i < GuiSlots.itemsPerPage(Catalog.DECORATIONS); i++) {
      float[] preview = GuiSlots.decorationPreview(i);
      check(inside(preview, GuiSlots.shopCard(Catalog.DECORATIONS, i)), "decoration pictures stay in their card");
      check(preview[1] + preview[3] + 9 <= GuiSlots.shopButton(Catalog.DECORATIONS, i)[1], "the name fits between the decoration and the button");
    }
    for (float[] slot : new float[][] {GuiSlots.HEADER, GuiSlots.VISITOR_HEADER, GuiSlots.CLOSE, GuiSlots.PORTRAIT, GuiSlots.LIST, GuiSlots.OWN_LIST, GuiSlots.INPUT, GuiSlots.SEND}) {
      check(inside(slot, new float[] {49, 30, 340, 220}), "every box keeps its distance to the frame border");
    }
    float[] title = GuiSlots.VISITOR_TITLE;
    check(inside(title, GuiSlots.VISITOR_HEADER) && title[0] + title[2] / 2 == GuiSlots.CANVAS_W / 2, "visitors see the name in the middle of the card");
    // The tier popup has to touch the send button, or it closes while the mouse moves over.
    check(GuiSlots.TIER_POPUP[1] + GuiSlots.TIER_POPUP[3] == GuiSlots.SEND[1], "tier popup touches the send button");

    check(GuiSlots.pages(6, GuiSlots.itemsPerPage(Catalog.FRAMES)) == 2, "six frames need two shop pages");
    check(GuiSlots.pages(3, 3) == 1, "three frames stay on one page");
    check(GuiSlots.pages(4, GuiSlots.commentsPerPage(true)) == 2, "the fourth comment opens a second page on the own profile");
    check(GuiSlots.pages(3, GuiSlots.commentsPerPage(false)) == 2, "the third comment opens a second page for visitors");
    check(GuiSlots.pages(0, 3) == 1, "an empty list still has one page");

    check(ProfilePalette.of("default") == ProfilePalette.of("default_gray"), "legacy default uses the gray palette");
    check(ProfilePalette.of("lava") == ProfilePalette.of("default_gray"), "unknown frames use the gray palette");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      check("default_gray".equals(frame.id()) || ProfilePalette.of(frame.id()) != ProfilePalette.of("default_gray"), frame.id() + " has its own palette");
    }

    check(Painter.fitScale(640.0F, 360.0F, 3.0F) == 1.0F, "1080p at GUI scale 3 shows the frame in full size");
    check(Painter.fitScale(480.0F, 270.0F, 4.0F) == 0.75F, "GUI scale 4 snaps to three monitor pixels per texture pixel");
    check(Painter.fitScale(427.0F, 240.0F, 2.0F) > 0.7F, "small windows do not snap down to half size");
    check(Painter.fitScale(960.0F, 540.0F, 2.0F, CardSize.LARGE) == 1.5F, "a large card uses the room on the screen");
    check(Painter.fitScale(640.0F, 360.0F, 3.0F, CardSize.SMALL) == 2.0F / 3.0F, "a small card has one monitor pixel less per texture pixel");
    check(Painter.fitScale(427.0F, 240.0F, 2.0F, CardSize.SMALL) >= 0.55F, "a small card stays readable");
    for (boolean own : new boolean[] {true, false}) {
      check(inside(GuiSlots.gear(own), own ? GuiSlots.HEADER : GuiSlots.VISITOR_HEADER), "the gear sits on the name plate");
      for (int row = 0; row < GuiSlots.SETTING_ROWS; row++) {
        check(inside(GuiSlots.settingButton(own, row), GuiSlots.settings(own)), "the buttons stay in the settings");
      }
    }
  }

  private static void badges() {
    check("og".equals(BadgeCatalog.canonical(" OG ")) && BadgeCatalog.canonical("king") == null && BadgeCatalog.canonical(null) == null, "only listed badges exist");
    for (String own : List.of("staff", "bughunter4", "custom", "custom:nope:Text", "custom:fire")) {
      check(BadgeCatalog.canonical(own) == null, "nobody can give away " + own);
    }
    check("creator".equals(BadgeCatalog.canonical("CREATOR")) && "Creator".equals(BadgeCatalog.typedName("creator")), "players see the usual spelling");
    check(BadgeCatalog.shown(null, "JoxoTV", null, 0).equals(ids(BadgeCatalog.all())), "the founder wears every badge to check them");
    check(BadgeCatalog.shown(List.of("beta", "flame", "staff", "og"), "Alex", null, 5).equals(List.of("og", "beta", "flame", "bughunter2")), "kept badges and the bug hunter stand in the usual order");
    check("flame".equals(BadgeCatalog.canonical("Dauerbrenner")) && "flame".equals(BadgeCatalog.canonical("flame")), "badges have an English and a German name");
    check(BadgeCatalog.typedNames(true).contains("Plaudertasche") && BadgeCatalog.typedNames(false).contains("Chatterbox"), "the names follow the language");
    String custom = BadgeCatalog.customId(EmojiCatalog.typed(":fire:"), "  Bester   Builder: Nr. 1 \u00A7c ");
    check(custom.equals("custom:fire:Bester Builder: Nr. 1 c") && custom.equals(BadgeCatalog.canonical(custom)), "an own badge keeps its cleaned text");
    check(BadgeCatalog.customId(EmojiCatalog.typed("fire"), "x".repeat(99)).equals("custom:fire:" + "x".repeat(BadgeCatalog.CUSTOM_LENGTH)), "own texts have a limit");
    check(BadgeCatalog.place(custom).equals("custom:fire:") && BadgeCatalog.place("og").equals("og"), "every emoji is a place of its own");
    check(BadgeCatalog.available(custom, Instant.MAX) && !BadgeCatalog.available("custom:fire:", Instant.EPOCH), "an own badge needs a text");
    check(BadgeCatalog.shown(List.of("beta", custom, "og"), "Alex", null, 0).equals(List.of("og", custom, "beta")), "own badges stand near the front");
    BadgeCatalog.Badge shownCustom = BadgeCatalog.of(List.of("king", custom)).get(0);
    check(shownCustom.custom().text().equals("Bester Builder: Nr. 1 c") && shownCustom.custom().emoji().name().equals("fire"), "an own badge has its emoji and its text");
    check(EmojiCatalog.typed("\uD83D\uDD25").name().equals("fire") && EmojiCatalog.typed("king:") != null && EmojiCatalog.typed("nope") == null, "emojis can be typed in every form");
    check(BadgeCatalog.earned(99, 29, 999).isEmpty(), "nothing comes before the goal");
    check(BadgeCatalog.earned(100, 30, 1000).equals(List.of("favorite", "flame", "chatterbox")), "reached goals give their badges");
    check(BadgeCatalog.shown(List.of(), "Joxo_TV", "MEMBER", 0).isEmpty(), "a similar name gets nothing");
    check(BadgeCatalog.shown(List.of("og", "king", "og"), "Alex", "VIP", 0).equals(List.of("og")), "unknown badges and duplicates are dropped");
    for (String rank : RankCatalog.ALL) {
      boolean staff = List.of("OWNER", "MOD", "TEAM").contains(rank);
      check(BadgeCatalog.shown(null, "Alex", rank, 0).equals(staff ? List.of("staff") : List.of()), rank + " and the staff badge");
    }
    int[][] levels = {{0, 0}, {1, 1}, {4, 1}, {5, 2}, {9, 2}, {10, 3}, {19, 3}, {20, 4}, {500, 4}};
    for (int[] level : levels) {
      List<String> expected = level[1] == 0 ? List.of() : List.of("bughunter" + level[1]);
      check(BadgeCatalog.shown(null, "Alex", null, level[0]).equals(expected), level[0] + " bugs give exactly one level");
    }
    for (int[] goal : new int[][] {{1, 1}, {2, 5}, {3, 10}, {4, 20}}) {
      String badge = "bughunter" + goal[0];
      check(BadgeCatalog.bugGoal(badge) == goal[1], badge + " needs " + goal[1] + " bugs");
      check(BadgeCatalog.shown(null, "Alex", null, goal[1]).contains(badge) && !BadgeCatalog.shown(null, "Alex", null, goal[1] - 1).contains(badge), badge + " comes with exactly this bug");
    }
    check(BadgeCatalog.bugGoal("og") == 0, "other badges have nothing to do with bugs");
    check(BadgeCatalog.of(null).isEmpty(), "a profile without badges has an empty box");

    Instant lastMoment = ZonedDateTime.of(2027, 3, 1, 23, 59, 59, 0, ZoneId.of("Europe/Berlin")).toInstant();
    check(BadgeCatalog.available("OG", lastMoment), "OG is available through March 1, 2027");
    check(!BadgeCatalog.available("og", lastMoment.plusSeconds(1)), "OG is gone from March 2, 2027 on");
    check(BadgeCatalog.earnsOg(true, List.of(), List.of(), lastMoment), "whoever uses Profiles in time gets OG");
    check(!BadgeCatalog.earnsOg(false, List.of(), List.of(), lastMoment), "nobody gets OG because somebody looked at their profile");
    check(!BadgeCatalog.earnsOg(true, List.of(), List.of(), lastMoment.plusSeconds(1)), "whoever comes later gets no OG");
    check(!BadgeCatalog.earnsOg(true, List.of("og"), List.of(), lastMoment) && !BadgeCatalog.earnsOg(true, List.of(), List.of("og"), lastMoment), "OG comes once, and not after JoxoTV took it away");
    check(!BadgeCatalog.available("king", lastMoment), "an unknown badge is never available");
    check(BadgeCatalog.available("beta", lastMoment.plusSeconds(1)), "the other badges have no end");

    // The widest five badges have to fit between the arrows.
    float[] widths = new float[BadgeCatalog.all().size()];
    for (int i = 0; i < widths.length; i++) {
      widths[i] = BadgeCatalog.all().get(i).width();
    }
    Arrays.sort(widths);
    float widest = BadgeCatalog.GAP * (BadgeCatalog.VISIBLE - 1);
    for (int i = 1; i <= BadgeCatalog.VISIBLE; i++) {
      widest += widths[widths.length - i];
    }
    check(GuiSlots.BADGES_LEFT[0] + GuiSlots.BADGES_LEFT[2] + 1 + widest <= GuiSlots.BADGES_RIGHT[0], "five badges fit between the arrows");
    check(inside(GuiSlots.BADGES_LEFT, GuiSlots.BADGES) && inside(GuiSlots.BADGES_RIGHT, GuiSlots.BADGES), "the arrows sit in the box");
    check(BadgeCatalog.maxScroll(5) == 0 && BadgeCatalog.maxScroll(7) == 2, "only more than five badges scroll");
    ProfileEditState edit = new ProfileEditState();
    edit.scrollBadges(5, 7);
    check(edit.badgeScroll == 2, "scrolling stops at the last badge");
    edit.scrollBadges(-9, 7);
    check(edit.badgeScroll == 0, "scrolling stops at the first badge");

    float decorationEnd = GuiSlots.DECORATION[1] + GuiSlots.DECORATION[3];
    check(GuiSlots.BADGES[1] >= decorationEnd, "the head decoration does not cover the badges");
    check(GuiSlots.BADGES[1] + GuiSlots.BADGES[3] <= GuiSlots.COMMENTS_TAB[1], "the badges end above the tabs");
  }

  private static List<String> ids(List<BadgeCatalog.Badge> badges) {
    List<String> ids = new ArrayList<>();
    for (BadgeCatalog.Badge badge : badges) {
      ids.add(badge.id());
    }
    return ids;
  }

  private static void textures() {
    String folder = System.getProperty("profiles.textures");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      texture(folder, ShopArt.frame(frame.id(), true), GuiSlots.CANVAS_W, GuiSlots.CANVAS_H);
      texture(folder, ShopArt.frame(frame.id(), false), GuiSlots.CANVAS_W, GuiSlots.CANVAS_H);
      texture(folder, ShopArt.frameThumbnail(frame.id()), GuiSlots.THUMB_W, GuiSlots.THUMB_H);
    }
    for (ShopItem decoration : Catalog.DECORATIONS.items()) {
      if (decoration.price() > 0) {
        texture(folder, ShopArt.decoration(decoration.id()), ShopArt.DECORATION_SIZE * ShopArt.DECORATION_PICTURES, ShopArt.DECORATION_SIZE);
      }
    }
    for (BadgeCatalog.Badge badge : BadgeCatalog.all()) {
      texture(folder, badge.file(), badge.width() * 3, badge.height() * 3);
      check(badge.height() <= GuiSlots.BADGES[3] - 2, badge.id() + " fits into the box");
    }
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      texture(folder, emoji.file(), EmojiCatalog.Emoji.SIZE * emoji.pictures(), EmojiCatalog.Emoji.SIZE);
      check(emoji.picture(Long.MAX_VALUE) < emoji.pictures() && emoji.picture(0L) == 0, "the movement of " + emoji.name() + " repeats");
    }
    for (CommentOrder order : CommentOrder.values()) {
      texture(folder, order.icon(), 8, 8);
    }
    texture(folder, "icon_pin.png", 8, 8);
    texture(folder, "icon_gear.png", 8, 8);
    for (String rank : RankCatalog.ALL) {
      texture(folder, RankCatalog.badgeFile(rank), GuiSlots.BADGE_W, GuiSlots.BADGE_H);
    }
  }

  private static void texture(String folder, String name, float width, float height) {
    try {
      BufferedImage image = ImageIO.read(new File(folder, name));
      check(image.getWidth() == width && image.getHeight() == height, name + " has the size the layout expects");
    } catch (IOException exception) {
      throw new AssertionError("missing texture " + name, exception);
    }
  }

  private static boolean inside(float[] inner, float[] outer) {
    return inner[0] >= outer[0] && inner[1] >= outer[1]
        && inner[0] + inner[2] <= outer[0] + outer[2] && inner[1] + inner[3] <= outer[1] + outer[3];
  }

  private static void noOverlap(String name, float[][] shared, float[]... extra) {
    List<float[]> slots = new ArrayList<>(List.of(shared));
    slots.addAll(List.of(extra));
    for (int i = 0; i < slots.size(); i++) {
      for (int j = i + 1; j < slots.size(); j++) {
        float[] a = slots.get(i);
        float[] b = slots.get(j);
        boolean apart = a[0] + a[2] <= b[0] || b[0] + b[2] <= a[0] || a[1] + a[3] <= b[1] || b[1] + b[3] <= a[1];
        check(apart, name + ": slots " + i + " and " + j + " overlap");
      }
    }
  }

  private static void catalogs() {
    check(prices(Catalog.FRAMES).equals(
        "default_gray 0, stone 100, honey_oak 2000, cherry_blossom 2000, desert 3000, snow 3000, starry_sky 5000, ocean 5000, nether 7500, mossy_forest 10000, the_end 10000"), "frames and their prices");
    check(prices(Catalog.DECORATIONS).equals(
        "none 0, leaves 500, autumn 1000, cat 1500, halo 2000, water 2500, snowfall 3000, reef 3500, kasa 4000, pharaoh 4500, clouds 5000, storm 6000, fire 6500, terrarium 7500, suit 10000, dragon 10000"), "decorations and their prices");
    for (Catalog shop : Catalog.values()) {
      for (int i = 1; i < shop.items().size(); i++) {
        check(shop.items().get(i - 1).price() <= shop.items().get(i).price(), "every shop starts with the cheapest item");
      }
    }
    check("default_gray".equals(Catalog.FRAMES.canonical("default")), "the old name of the gray frame still works");
    check("stone".equals(Catalog.FRAMES.canonical("  stone  ")), "spaces around an id do not matter");
    check("default_gray".equals(Catalog.FRAMES.canonical("lava")) && Catalog.FRAMES.find("lava") == null, "unknown frames count as gray");
    check("none".equals(Catalog.DECORATIONS.canonical(null)) && "none".equals(Catalog.DECORATIONS.canonical("lava")), "unknown decorations count as none");
    check(Catalog.DECORATIONS.cleanOwned(null).equals(List.of("none")), "old profiles own no decoration");
    check(Catalog.DECORATIONS.cleanOwned(List.of("water", "lava", "water")).equals(List.of("none", "water")), "unknown and double items are dropped");
    check(Catalog.FRAMES.cleanOwned(null, "JoxoTV").equals(Catalog.FRAMES.ids()), "the founder owns everything");
    check(Catalog.FRAMES.cleanOwned(null, "Joxo_TV").size() == 1, "a similar name owns nothing");
    check(ShopArt.decorationPicture(0L) == 0 && ShopArt.decorationPicture(140L) == 1 && ShopArt.decorationPicture(140L * 16) == 0, "the animation loops");
  }

  private static String prices(Catalog shop) {
    List<String> prices = new ArrayList<>();
    for (ShopItem item : shop.items()) {
      prices.add(item.id() + " " + item.price());
    }
    return String.join(", ", prices);
  }

  private static void shop() {
    check(!Shop.asksFirst(Catalog.DECORATIONS.find("leaves")) && Shop.asksFirst(Catalog.FRAMES.find("mossy_forest")), "only expensive things need a second yes");
    List<String> gray = List.of("default_gray");
    check("unknown_frame".equals(Shop.buy(Catalog.FRAMES, gray, 5000, "lava").error()), "buying something unknown is rejected");
    check("insufficient_coins".equals(Shop.buy(Catalog.FRAMES, gray, 9999, "mossy_forest").error()), "buying without enough coins is rejected");
    Shop.Outcome moss = Shop.buy(Catalog.FRAMES, gray, 12500, "mossy_forest");
    check(moss.ok() && moss.coins() == 2500 && "mossy_forest".equals(moss.equipped()), "buying spends the coins and puts the item on");
    check(moss.owned().equals(List.of("default_gray", "mossy_forest")) && gray.size() == 1, "the bought item is added to a copy");
    Shop.Outcome again = Shop.buy(Catalog.FRAMES, moss.owned(), 50_000, "mossy_forest");
    check("already_owned".equals(again.error()) && again.coins() == 50_000, "nothing is sold twice");

    check("not_owned".equals(Shop.equip(Catalog.FRAMES, gray, 0, "honey_oak").error()), "only owned items can be worn");
    check("unknown_frame".equals(Shop.equip(Catalog.DECORATIONS, null, 0, "lava").error()), "unknown items cannot be worn");
    check("mossy_forest".equals(Shop.equip(Catalog.FRAMES, moss.owned(), 7, "mossy_forest").equipped()), "an owned item can be worn");
    check("default_gray".equals(Shop.equip(Catalog.FRAMES, null, 0, "default").equipped()), "the gray frame can always be worn");
    check("none".equals(Shop.equip(Catalog.DECORATIONS, null, 0, "none").equipped()), "a decoration can always be taken off");

    Profile profile = new Profile();
    profile.own(Catalog.DECORATIONS, List.of("none", "suit"));
    profile.equip(Catalog.DECORATIONS, "suit");
    check("suit".equals(profile.equippedDecoration) && "default_gray".equals(profile.equipped(Catalog.FRAMES)), "both shops are kept apart");
  }

  private static void commandSuggestions() {
    Map<ProfileAction, String> everybody = new EnumMap<>(Map.of(ProfileAction.HELP, "hilfe", ProfileAction.RANK, "rang", ProfileAction.BADGE, "abzeichen", ProfileAction.LANGUAGE, "sprache", ProfileAction.BUG, "bug",
        ProfileAction.TEAM, "team", ProfileAction.DISCORD, "discord", ProfileAction.APPLY, "bewerben", ProfileAction.VERSION, "version"));
    Map<ProfileAction, String> founder = new EnumMap<>(everybody);
    founder.put(ProfileAction.COINS, "coins");
    List<String> players = List.of("Alex", "JoxoTV");
    List<String> badges = List.of("OG", "Beta");
    CommandSuggestions player = new CommandSuggestions(everybody, false, "weg", players, badges);
    CommandSuggestions joxo = new CommandSuggestions(founder, true, "weg", players, badges);

    check(player.after(new String[] {""}).equals(List.of("hilfe", "sprache", "rang", "abzeichen", "team", "bug", "discord", "bewerben", "version", "Alex", "JoxoTV")), "everybody sees the open commands and the players");
    check(joxo.after(new String[] {"r"}).equals(List.of("hilfe", "sprache", "rang", "abzeichen", "team", "bug", "discord", "bewerben", "version", "coins", "Alex", "JoxoTV")), "the founder sees everything");
    check(joxo.after(new String[] {"rang", ""}).equals(players), "a rank starts with the player");
    check(joxo.after(new String[] {"RANK", "Alex", ""}).equals(List.of("FOUNDER", "TEAM", "MOD", "DESIGNER", "LEGEND", "VIP+", "VIP", "MEMBER")), "then all ranks are shown, also after the English word");
    check(joxo.after(new String[] {"rang", "Alex", "VIP", ""}).isEmpty(), "nothing follows after the rank");
    check(joxo.after(new String[] {"badge", "Alex", ""}).containsAll(List.of("OG", "Beta", ":fire:")), "badges and emojis for own badges are shown");
    check(ProfileAction.of("Website") == ProfileAction.WEB && ProfileAction.of("apply") == ProfileAction.APPLY && ProfileAction.of("bewerben") == ProfileAction.APPLY, "pages have an English and a German word");
    check(ProfileAction.of("Ränge") == ProfileAction.RANK && ProfileAction.of("badges") == ProfileAction.BADGE && ProfileAction.of("bewerbung") == ProfileAction.APPLY, "other words for the same page work, too");
    for (String word : List.of("bug", "fehler", "bugreport")) {
      check(ProfileAction.of(word) == ProfileAction.BUG, word + " opens the page for bugs and not a player");
    }
    for (String word : List.of("report", "Report", "melden")) {
      check(ProfileAction.of(word) == ProfileAction.REPORT, word + " reports a player and does not open one");
    }
    everybody.put(ProfileAction.REPORT, "melden");
    check(new CommandSuggestions(everybody, false, "weg", players, badges).after(new String[] {"melden", ""}).equals(players), "everybody can report a player");
    for (String word : List.of("bewerben", "Bewerben", "bewerbung", "bewirb", "apply", "application")) {
      check(ProfileAction.of(word) == ProfileAction.APPLY, word + " opens the page for applications and not a player");
    }
    for (String word : List.of("rang", "abzeichen", "bug", "rank", "badge")) {
      check(player.after(new String[] {word, ""}).isEmpty() && !joxo.after(new String[] {word, ""}).isEmpty(), "only JoxoTV gets names after " + word);
    }
    check(!player.after(new String[] {""}).contains("coins"), "nobody else sees the command for coins");
    check(player.after(new String[] {"discord", ""}).isEmpty(), "nothing follows after a page");
    check(player.after(new String[] {"bug", ""}).isEmpty(), "the word alone opens the page for reports");
    check(joxo.after(new String[] {"bug", ""}).equals(players) && joxo.after(new String[] {"bugs", "Alex", ""}).contains("1"), "bugs are counted for a player");
    check(joxo.after(new String[] {"badge", "Alex", "OG", ""}).equals(List.of("weg")), "a badge can be taken away");
    check(player.after(new String[] {"language", ""}).equals(List.of("deutsch", "english", "auto")), "both languages are shown");
    check(player.after(new String[] {"rang", ""}).isEmpty() && player.after(new String[] {"Alex", ""}).isEmpty(), "nobody else gets help with ranks");
    for (String rank : RankCatalog.typedNames()) {
      check(RankCatalog.isRank(rank), rank + " can be typed");
    }
  }

  private static void editState() {
    ProfileEditState edit = new ProfileEditState();
    ProfileEditState.Limits limits = new ProfileEditState.Limits(10, 5);
    check(!edit.isTyping(), "fresh state is not typing");

    edit.startBio("Hi", 0L);
    check(edit.focused == ProfileEditState.Focus.BIO && edit.isTyping(), "bio editing focuses the bio field");
    edit.type('!', 100L, limits);
    edit.type('!', 105L, limits);
    check("Hi!".equals(edit.bioDraft), "one key press that arrives twice types one letter");
    edit.type('!', 200L, limits);
    check("Hi!!".equals(edit.bioDraft), "two real key presses type two letters");
    edit.refresh("vom Server", "Alex");
    check("Hi!!".equals(edit.bioDraft) && "Alex".equals(edit.favoriteDraft), "loading data keeps the open draft");
    edit.selectAll();
    edit.paste("Neu\r\nhier und noch mehr", limits);
    check("Neu hier u".equals(edit.bioDraft), "pasting replaces the selection, joins lines, and respects the limit");
    edit.backspace();
    check("Neu hier ".equals(edit.bioDraft), "backspace removes one letter");
    edit.stopEditing();
    edit.refresh("vom Server", "Alex");
    check("vom Server".equals(edit.bioDraft) && !edit.isTyping(), "escape drops the draft");

    edit.startFavorite("");
    edit.paste("kleiner Dino", limits);
    check("kleinerDino".equals(edit.favoriteDraft), "player names have no spaces");
    check(edit.bioDraft.equals("vom Server"), "typing a favorite leaves the bio alone");
    edit.stopEditing();
    edit.focused = ProfileEditState.Focus.COMMENT;
    edit.paste("123456789", limits);
    check("12345".equals(edit.commentDraft), "comments stop at the configured length");
    edit.focused = ProfileEditState.Focus.NONE;
    edit.type('x', 900L, limits);
    check("12345".equals(edit.commentDraft), "typing without a focused field does nothing");

    ProfileEditState comment = new ProfileEditState();
    ProfileEditState.Limits longer = new ProfileEditState.Limits(100, 20);
    comment.focused = ProfileEditState.Focus.COMMENT;
    comment.paste("GG :fi", longer);
    check(comment.emojis.size() == EmojiCatalog.search("fi").size() && !comment.emojis.isEmpty(), "the emojis show up while somebody types a name in a comment");
    comment.pickEmoji(0, longer);
    check(comment.commentDraft.equals("GG " + EmojiCatalog.search("fi").get(0).sign()) && comment.emojis.isEmpty(), "a chosen emoji replaces the name");
    comment.clearComment();
    check(comment.commentDraft.isEmpty() && !comment.isTyping(), "the field is empty after sending");
    comment.toggleEmojis();
    check(comment.focused == ProfileEditState.Focus.COMMENT && comment.emojis.size() == EmojiCatalog.all().size(), "the button opens all emojis and the field");
    comment.stopEditing();
    check(comment.emojis.isEmpty(), "leaving the field closes the emojis");
    comment.startComment("7", "Alt");
    comment.paste("er Text", longer);
    check("7".equals(comment.changedComment()) && "Alter Text".equals(comment.commentDraft), "an old comment can be changed");
    comment.clearComment();
    check(comment.changedComment() == null && comment.commentDraft.isEmpty(), "somebody can stop changing a comment");

    ProfileEditState trying = new ProfileEditState();
    trying.openTab(ProfileEditState.Tab.FRAMES);
    trying.tryOn(Catalog.FRAMES, "stone", "default_gray");
    trying.openTab(ProfileEditState.Tab.DECORATIONS);
    trying.tryOn(Catalog.DECORATIONS, "suit", "none");
    check("stone".equals(trying.tried(Catalog.FRAMES)) && "suit".equals(trying.tried(Catalog.DECORATIONS)), "a frame and a decoration can be tried on together");
    trying.tryOn(Catalog.DECORATIONS, "suit", "none");
    check(trying.tried(Catalog.DECORATIONS) == null && trying.isTrying(), "a second click takes it off again");
    trying.tryOn(Catalog.FRAMES, "default_gray", "default_gray");
    check(!trying.isTrying(), "a click on the own frame shows it again");
    trying.tryOn(Catalog.FRAMES, "stone", "default_gray");
    trying.openTab(ProfileEditState.Tab.COMMENTS);
    check(!trying.isTrying(), "the comments show the profile as it really is");

    ProfileEditState bio = new ProfileEditState();
    ProfileEditState.Limits hundred = new ProfileEditState.Limits(100, 5);
    bio.startBio("", 0L);
    bio.paste("w".repeat(120), hundred);
    check(bio.bioDraft.length() == 100, "all 100 characters can be typed, no matter how many lines they need");
    bio.clampBioScroll(7);
    check(bio.bioScroll == 3, "the box follows the caret while typing");
    bio.scrollBio(-1, 7);
    bio.clampBioScroll(7);
    check(bio.bioScroll == 2, "the mouse wheel scrolls away from the caret");
    bio.scrollBio(-9, 7);
    check(bio.bioScroll == 0, "scrolling stops at the first line");
    bio.scrollBio(9, 7);
    check(bio.bioScroll == 3, "scrolling stops at the last line");
    bio.scrollBio(-3, 7);
    bio.backspace();
    bio.clampBioScroll(6);
    check(bio.bioScroll == 2, "typing jumps back to the caret");
    bio.stopEditing();
    bio.clampBioScroll(6);
    check(bio.bioScroll == 0, "closing the editor shows the start of the bio");

    edit.showPage(4, 2);
    check(edit.page() == 1, "the last page is the end");
    edit.tab = ProfileEditState.Tab.DECORATIONS;
    check(edit.page() == 0, "every tab has its own page");
    edit.showPage(-1, 4);
    check(edit.page() == 0, "the first page is the start");
    edit.tab = ProfileEditState.Tab.COMMENTS;
    check(edit.page() == 1, "a tab remembers its page");
    edit.hoveredTier = 3;
    check(edit.activeTierCoins() == 100, "hovered tier selects 100 coins");
    edit.hoveredTier = -1;
    check(edit.activeTierCoins() == 5, "the cheapest tier is the default");

    TextDraft session = new TextDraft();
    session.begin("Alt");
    session.selectAll();
    session.type('N', 280);
    check("N".equals(session.draft()), "typing replaces a select-all draft");
    session.cancel();
    check("Alt".equals(session.draft()) && !session.editing(), "escape restores the saved bio");
  }

  private static void playerLookup() {
    UUID alex = UUID.fromString("11111111-1111-4111-8111-111111111111");
    UUID offline = UUID.nameUUIDFromBytes("OfflinePlayer:alex".getBytes(StandardCharsets.UTF_8));
    int[] requests = {0};
    List<Consumer<String>> pending = new ArrayList<>();
    PlayerLookup lookup = new PlayerLookup(new PlayerLookup.Source() {
      @Override
      public void name(UUID uuid, Consumer<String> callback) {
        requests[0]++;
        pending.add(callback);
      }

      @Override
      public void uuid(String name, Consumer<UUID> callback) {
        requests[0]++;
        callback.accept("steve".equals(name) ? offline : null);
      }
    });
    check(lookup.nameOf(alex) == null && lookup.nameOf(alex) == null && requests[0] == 1, "an open request is not sent twice");
    pending.get(0).accept("Alex");
    check("Alex".equals(lookup.nameOf(alex)), "the answer is remembered");
    check(alex.equals(lookup.uuidOf("@alex")) && requests[0] == 1, "a known name also answers the reverse lookup");
    check(lookup.nameOf(offline) == null && lookup.nameOf(null) == null && requests[0] == 1, "made-up UUIDs are never requested");
    check(lookup.uuidOf("Player") == null && lookup.uuidOf("") == null && requests[0] == 1, "placeholders are never requested");
    check(lookup.uuidOf("Steve") == null && requests[0] == 2, "a made-up UUID is not accepted as an answer");
    check(PlayerNames.isNobody("Niemand") && PlayerNames.isNobody(null) && !PlayerNames.isNobody("Alex"), "nobody is detected");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
    passed++;
  }
}
