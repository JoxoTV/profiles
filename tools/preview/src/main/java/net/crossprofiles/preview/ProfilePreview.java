package net.crossprofiles.preview;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Gift;
import net.crossprofiles.core.shared.ProfileModels.Place;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Ranking;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.CommentOrder;
import net.crossprofiles.core.ui.FriendRow;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfileView;
import net.crossprofiles.core.ui.WindowSlots;

/**
 * Renders the real {@link ProfileView} into PNG files without Minecraft.
 * Arguments: assets folder of the addon, Minecraft client jar with the font and the skins, output folder.
 */
public final class ProfilePreview {

  private static final int GUI_SCALE = 3;
  private static final String LONG_BIO = "MMMMMMMMMMMM WWWWWWWWWWWW Hier steht eine lange Beschreibung MMMMMMMMMMMMMMMM WWWWWWWWWWWWWWW Ende.!";

  private final Assets assets;
  private final Map<String, String> texts;

  private ProfilePreview(Assets assets, String language) throws IOException {
    this.assets = assets;
    this.texts = assets.texts(language);
  }

  public static void main(String[] args) throws IOException {
    Assets assets = new Assets(Path.of(args[0]), Path.of(args[1]));
    ProfilePreview preview = new ProfilePreview(assets, "de_de");
    File out = Files.createDirectories(Path.of(args[2])).toFile();
    for (String language : List.of("en_us", "tr_tr", "pl_pl", "fr_fr", "es_es", "da_dk", "sv_se", "nl_nl", "pt_br")) {
      new ProfilePreview(assets, language).language(out, language);
    }
    int rank = 0;
    for (ShopItem frame : Catalog.FRAMES.items()) {
      preview.save(scene(frame.id(), false, RankCatalog.ALL.get(++rank % RankCatalog.ALL.size())), new File(out, frame.id() + "_visitor.png"));
      preview.save(scene(frame.id(), true, "OWNER"), new File(out, frame.id() + "_own.png"));
      ProfileView.Scene shop = scene(frame.id(), true, "OWNER");
      shop.edit.tab = ProfileEditState.Tab.FRAMES;
      preview.save(shop, new File(out, frame.id() + "_shop.png"));
    }
    ProfileView.Scene shopEnd = scene("stone", true, "OWNER");
    shopEnd.edit.tab = ProfileEditState.Tab.FRAMES;
    shopEnd.edit.showPage(1, 2);
    shopEnd.wardrobe.ownedFrames = List.of("default_gray", "stone");
    shopEnd.coins = 6_000;
    preview.save(shopEnd, new File(out, "state_shop_page2.png"));
    for (int page = 0; page < 2; page++) {
      ProfileView.Scene decorations = scene("honey_oak", true, "OWNER");
      decorations.edit.tab = ProfileEditState.Tab.DECORATIONS;
      decorations.edit.showPage(page, 2);
      decorations.profile.equippedDecoration = "leaves";
      decorations.wardrobe.ownedDecorations = List.of("none", "leaves");
      decorations.coins = 3_000;
      decorations.time = 330L;
      preview.save(decorations, new File(out, "state_decorations" + (page + 1) + ".png"));
    }
    ProfileView.Scene badge = scene("mossy_forest", true, "OWNER");
    badge.profile.equippedDecoration = "suit";
    badge.time = 330L;
    badge.mouseX = 81;
    badge.mouseY = 131;
    preview.save(badge, new File(out, "state_badge.png"));
    // How far it is to the next level.
    String[][] levels = {{"state_badge_next", "generous3"}, {"state_badge_next_hours", "veteran2"}, {"state_badge_top", "favorite5"}, {"state_badge_next_days", "flame"}};
    for (String[] level : levels) {
      ProfileView.Scene next = scene("planets", true, "VIP");
      next.profile.username = "Alex";
      next.profile.badges = List.of(level[1], "og");
      next.profile.given = 14;
      next.profile.playtimeSeconds = 73L * 3600L;
      next.profile.rep = 12_450;
      next.time = 330L;
      next.mouseX = 60;
      next.mouseY = 131;
      preview.save(next, new File(out, level[0] + ".png"));
    }
    badge.profile.badges = List.of("og", "staff", "bughunter1", "bughunter2", "bughunter3", "bughunter4");
    badge.profile.equippedDecoration = "autumn";
    badge.edit.badgeScroll = 1;
    preview.save(badge, new File(out, "state_badge_scroll.png"));
    ProfileView.Scene custom = scene("honey_oak", false, "VIP");
    custom.profile.badges = List.of("og", "custom:fire:Bester Builder", "custom:rocket:Erster Tester", "champion", "beta");
    custom.time = 500L;
    custom.mouseX = 69;
    custom.mouseY = 131;
    preview.save(custom, new File(out, "state_custom_badge.png"));
    ProfileView.Scene secondPage = scene("stone", true, "OWNER");
    secondPage.edit.showPage(1, 2);
    preview.save(secondPage, new File(out, "state_comments_page2.png"));
    ProfileView.Scene editing = scene("mossy_forest", true, "OWNER");
    editing.edit.editingBio = true;
    editing.edit.editingFavorite = true;
    editing.edit.bioDraft = LONG_BIO;
    editing.edit.bioScroll = 9;
    editing.edit.favoriteDraft = "ein_sehr_langer_N";
    editing.status = "Beschreibung gespeichert.";
    preview.save(editing, new File(out, "state_editing.png"));
    ProfileView.Scene emojis = scene("starry_sky", true, "OWNER");
    emojis.edit.startBio(EmojiCatalog.encode("Hey :happy: ich bin Joxo! :crown: Ich mag :heart: Pixel-Art :fire: und :swords: PvP. Bis bald :cool:"), 0L);
    emojis.edit.toggleEmojis();
    emojis.mouseX = 175;
    emojis.mouseY = 160;
    preview.save(emojis, new File(out, "state_emojis.png"));
    emojis.edit.scrollEmojis(5);
    preview.save(emojis, new File(out, "state_emojis_still.png"));
    emojis.edit.paste(" :s", new ProfileEditState.Limits(100, 100));
    preview.save(emojis, new File(out, "state_emoji_search.png"));
    ProfileView.Scene longBio = scene("cherry_blossom", false, "MEMBER");
    longBio.bio = LONG_BIO;
    preview.save(longBio, new File(out, "state_long_bio.png"));
    ProfileView.Scene picker = scene("starry_sky", false, "LEGEND");
    picker.edit.pickerOpen = true;
    picker.edit.hoveredTier = 2;
    picker.edit.negativeRep = true;
    picker.edit.commentDraft = "Ein Kommentar, der laenger ist als das Eingabefeld selbst";
    picker.edit.focused = ProfileEditState.Focus.COMMENT;
    preview.save(picker, new File(out, "state_picker.png"));
    ProfileView.Scene empty = scene("honey_oak", false, "MEMBER");
    empty.profile.comments.clear();
    empty.profile.commentCount = 0;
    empty.comments = List.of();
    empty.favoriteName = "";
    empty.favoriteLabel = "Niemand";
    empty.bio = "";
    preview.save(empty, new File(out, "state_empty.png"));
    preview.comments(out);
    preview.shopping(out);
    preview.windows(out);
    preview.links(out);
    preview.friends(out);
    preview.presents(out);
    for (boolean own : new boolean[] {true, false}) {
      ProfileView.Scene settings = scene(own ? "ocean" : "nether", own, "LEGEND");
      settings.edit.window = ProfileEditState.Window.SETTINGS;
      settings.sounds = own;
      settings.mouseX = 250;
      settings.mouseY = 95;
      preview.save(settings, new File(out, "state_settings" + (own ? "" : "_visitor") + ".png"));
    }
  }

  /** The places with the longest texts, to see whether they fit in every language. */
  private void language(File out, String language) throws IOException {
    for (int i = 0; i < 11; i++) {
      boolean own = i != 1 && i != 10;
      ProfileView.Scene scene = scene(i % 2 == 0 ? "fireworks" : "ocean", own, "VIP");
      scene.version = "1.10.0";
      scene.profile.status = "busy";
      scene.profile.daily = new Daily();
      scene.profile.daily.begin(LocalDate.of(2026, 12, 27));
      scene.profile.daily.add(DailyTask.PLAY, 34);
      switch (i) {
        case 0 -> scene.edit.statusOpen = true;
        case 1 -> {
          scene.edit.window = ProfileEditState.Window.SETTINGS;
          scene.language = this.texts.get("profiles.settings.language.entries.german");
        }
        case 2 -> scene.edit.window = ProfileEditState.Window.REWARDS;
        case 3 -> scene.edit.window = ProfileEditState.Window.NEWS;
        case 4 -> scene.edit.window = ProfileEditState.Window.BIRTHDAY;
        case 6 -> {
          scene.edit.window = ProfileEditState.Window.CONNECT;
          scene.newcomer = false;
        }
        case 7 -> scene.edit.window = ProfileEditState.Window.DELETE;
        case 9 -> scene.edit.window = ProfileEditState.Window.TOP;
        case 10 -> scene.edit.startReport(null);
        case 8 -> {
          scene.edit.window = ProfileEditState.Window.SETTINGS;
          scene.connected = true;
        }
        default -> {
          scene.edit.openTab(ProfileEditState.Tab.DECORATIONS);
          scene.edit.showPage(1, 9);
          scene.edit.asking = scene.shops.get(Catalog.DECORATIONS).get(6);
        }
      }
      this.save(scene, new File(out, "language_" + language.substring(0, 2) + "_" + i + ".png"));
    }
  }

  private void friends(File out) throws IOException {
    ProfileView.Scene scene = scene("nether", true, "VIP");
    scene.edit.window = ProfileEditState.Window.FRIENDS;
    scene.friends = new ArrayList<>();
    String[] names = {"DonSpero", "Ella", "kleiner_Dino", "Luna", "Notch_Fan99", "Alex", "Max", "Mia", "Kai", "Steve", "BuilderBen", "RedstoneRudi", "EinSehrLangerNam", "Zoe", "Tim", "Pia", "Ole", "Ida"};
    for (int i = 0; i < names.length; i++) {
      scene.friends.add(new FriendRow("0", names[i], Presence.values()[i < 3 ? 0 : i < 5 ? 1 : i < 7 ? 2 : 3]));
    }
    scene.mouseX = 260;
    scene.mouseY = 80;
    this.save(scene, new File(out, "window_friends.png"));
    ProfileView.Scene birthday = scene("cherry_blossom", true, "VIP");
    birthday.edit.window = ProfileEditState.Window.BIRTHDAY;
    birthday.time = 1700L;
    this.save(birthday, new File(out, "window_birthday.png"));
    ProfileView.Scene dragon = scene("the_end", true, "OWNER");
    dragon.profile.equippedDecoration = "dragon";
    dragon.profile.status = "online";
    dragon.profile.links.put("discord", "joxotv");
    dragon.profile.links.put("twitch", "joxotv");
    this.save(dragon, new File(out, "state_dragon.png"));
    ProfileView.Scene shop = scene("snow", true, "VIP");
    shop.edit.openTab(ProfileEditState.Tab.DECORATIONS);
    shop.edit.showPage(1, 9);
    shop.time = 330L;
    this.save(shop, new File(out, "state_season.png"));
  }

  /** The windows that open on top of the card, and the menu for the status. */
  private void windows(File out) throws IOException {
    String[] frames = {"desert", "snow", "honey_oak", "the_end", "cherry_blossom", "mossy_forest", "starry_sky"};
    for (int i = 0; i < frames.length; i++) {
      ProfileView.Scene scene = scene(frames[i], true, "VIP");
      scene.version = "1.10.0";
      scene.profile.status = "online";
      scene.profile.statusText = EmojiCatalog.encode("Spiele BedWars");
      scene.profile.links.put("youtube", "JoxoTV");
      scene.profile.links.put("discord", "joxotv");
      scene.profile.daily = new Daily();
      scene.profile.daily.begin(LocalDate.of(2026, 12, 24 + i));
      scene.profile.daily.add(DailyTask.VISIT, 2);
      scene.profile.daily.add(DailyTask.PLAY, 34);
      scene.mouseX = 120;
      scene.mouseY = 150;
      switch (i) {
        case 0 -> scene.edit.statusOpen = true;
        case 1 -> scene.edit.window = ProfileEditState.Window.REWARDS;
        case 2 -> scene.edit.startLink(Platform.YOUTUBE, "JoxoTV");
        case 3 -> scene.edit.window = ProfileEditState.Window.NEWS;
        default -> {
          scene.edit.window = ProfileEditState.Window.INTRO;
          scene.edit.introStep = i - 4;
        }
      }
      this.save(scene, new File(out, "window_" + i + ".png"));
    }
  }

  /** The names on other platforms: on the own card, on the card of somebody else, and the list of all platforms. */
  private void links(File out) throws IOException {
    for (int i = 0; i < 4; i++) {
      ProfileView.Scene scene = scene(i == 2 ? "honey_oak" : "starry_sky", i != 1, "VIP");
      for (Platform platform : i == 3 ? List.of(Platform.TIKTOK) : List.of(Platform.DISCORD, Platform.YOUTUBE, Platform.TIKTOK, Platform.INSTAGRAM, Platform.X, Platform.GITHUB)) {
        scene.profile.links.put(platform.key(), "JoxoTV");
      }
      scene.profile.hiddenLinks.add(Platform.X.key());
      scene.edit.linkScroll = i == 0 ? 1 : 0;
      scene.mouseX = i == 2 ? 100 : 145;
      scene.mouseY = 140;
      if (i == 2) {
        scene.edit.window = ProfileEditState.Window.LINKS;
      }
      this.save(scene, new File(out, "links_" + i + ".png"));
    }
  }

  /** Emojis, long texts, the pinned comment, and the change of your own comment. */
  private void comments(File out) throws IOException {
    ProfileView.Scene own = scene("honey_oak", true, "OWNER");
    own.profile.comments.get(1).message = EmojiCatalog.encode(":fire: " + own.profile.comments.get(1).message + " :swords:");
    own.profile.comments.get(0).message = EmojiCatalog.encode("Mega :heart: cooles Profil! :crown:");
    own.profile.comments.get(1).pinned = true;
    own.edit.order = CommentOrder.BEST;
    own.comments = CommentOrder.BEST.apply(own.profile.comments);
    own.time = 500L;
    own.mouseX = 150;
    own.mouseY = 190;
    this.save(own, new File(out, "state_comment_long.png"));
    own.mouseX = 316;
    own.mouseY = 160;
    this.save(own, new File(out, "state_comment_order.png"));
    own.mouseX = 361;
    own.mouseY = 210;
    this.save(own, new File(out, "state_comment_pin.png"));
    ProfileView.Scene change = scene("starry_sky", false, "MEMBER");
    change.manageable = comment -> comment.authorName.equals("Luna");
    change.profile.comments.get(3).editedAt = 1L;
    change.edit.startComment("1", EmojiCatalog.encode("GG :trophy: gut gespielt"));
    this.save(change, new File(out, "state_comment_change.png"));
    ProfileView.Scene emojis = scene("cherry_blossom", false, "VIP");
    emojis.edit.paste("Hey :wave: ", new ProfileEditState.Limits(100, 180));
    emojis.edit.toggleEmojis();
    emojis.edit.paste("Hey :wave: ", new ProfileEditState.Limits(100, 180));
    emojis.edit.toggleEmojis();
    emojis.edit.toggleEmojis();
    emojis.status = "Beleidigungen sind verboten.";
    emojis.statusBad = true;
    this.save(emojis, new File(out, "state_comment_emojis.png"));
  }

  /** Something that is only tried on, and the question before an expensive purchase. */
  private void shopping(File out) throws IOException {
    ProfileView.Scene shop = scene("default_gray", true, "OWNER");
    shop.edit.openTab(ProfileEditState.Tab.DECORATIONS);
    shop.edit.tryOn(Catalog.DECORATIONS, "autumn", "none");
    shop.edit.openTab(ProfileEditState.Tab.FRAMES);
    shop.edit.tryOn(Catalog.FRAMES, "honey_oak", "default_gray");
    shop.time = 330L;
    shop.coins = 12_000;
    shop.mouseX = 220;
    shop.mouseY = 190;
    this.save(shop, new File(out, "state_try_on.png"));
    shop.edit.asking = Catalog.FRAMES.find("mossy_forest");
    shop.mouseX = 160;
    shop.mouseY = 150;
    this.save(shop, new File(out, "state_question.png"));
  }

  private void presents(File out) throws IOException {
    ProfileView.Scene present = scene("cherry_blossom", false, "VIP");
    present.together = true;
    present.coins = 5_000;
    present.time = 330L;
    present.profile.wishes = List.of("decorations/cat", "frames/snow", "decorations/dragon");
    present.presents = Present.offered(present.profile.wishes, present.profile, present.day, Map.of());
    this.save(present, new File(out, "present_visitor.png"));
    present.edit.window = ProfileEditState.Window.PRESENTS;
    this.save(present, new File(out, "present_list.png"));
    present.edit.presentPage = 2;
    this.save(present, new File(out, "present_page3.png"));
    present.edit.giving = present.presents.get(1);
    this.save(present, new File(out, "present_question.png"));
    for (String item : List.of("decorations/cat", "frames/snow")) {
      ProfileView.Scene unpack = scene("honey_oak", true, "OWNER");
      Gift gift = new Gift();
      gift.from = "kleiner_Dino";
      gift.item = item;
      unpack.profile.gifts = List.of(gift);
      unpack.time = 900L;
      unpack.edit.window = ProfileEditState.Window.UNPACK;
      this.save(unpack, new File(out, "present_unpack_" + item.substring(item.indexOf('/') + 1) + ".png"));
    }
    ProfileView.Scene code = scene("starry_sky", true, "OWNER");
    code.together = true;
    code.profile.daily = new Daily();
    code.profile.daily.begin(code.day);
    code.edit.window = ProfileEditState.Window.REWARDS;
    this.save(code, new File(out, "present_rewards.png"));
    code.edit.startCode();
    code.edit.linkDraft = "SILVESTER26";
    this.save(code, new File(out, "present_code.png"));
    for (ProfileEditState.Window window : List.of(ProfileEditState.Window.CONNECT, ProfileEditState.Window.DELETE)) {
      ProfileView.Scene question = scene("ocean", true, "OWNER");
      question.edit.window = window;
      question.newcomer = true;
      this.save(question, new File(out, "online_" + window.name().toLowerCase(Locale.ROOT) + ".png"));
    }
    ProfileView.Scene row = scene("default_gray", true, "OWNER");
    row.together = true;
    row.profile.badges = List.of("nightowl", "earlybird", "birthday", "favorite5", "veteran5", "og");
    row.profile.equippedDecoration = "autumn";
    row.animations = false;
    this.save(row, new File(out, "badges_arrows.png"));
    this.save(row, new File(out, "size_large.png"), 1.25F);
    row.pressed = WindowSlots.menu(true);
    this.save(row, new File(out, "pressed_wishes.png"));
    row.pressed = GuiSlots.BIO_EDIT;
    this.save(row, new File(out, "pressed_edit.png"));
    row.pressed = GuiSlots.COIN;
    this.save(row, new File(out, "pressed_coins.png"));
    row.pressed = null;
    this.save(row, new File(out, "size_small.png"), 2.0F / 3.0F);
    row.profile.badges = List.of("og", "favorite1", "flame");
    row.edit.tab = ProfileEditState.Tab.DECORATIONS;
    this.save(row, new File(out, "badges_few.png"));
    this.others(out);
    ProfileView.Scene stranger = scene("default_gray", false, "MEMBER");
    stranger.together = true;
    stranger.profile.absent = true;
    stranger.profile.commentCount = 0;
    stranger.comments = List.of();
    this.save(stranger, new File(out, "online_absent.png"));
    ProfileView.Scene wishes = scene("nether", true, "OWNER");
    wishes.together = true;
    wishes.profile.wishes = List.of("frames/stone", "frames/snow");
    wishes.presents = Present.offered(List.of(), wishes.profile, wishes.day, Map.of());
    wishes.edit.window = ProfileEditState.Window.PRESENTS;
    this.save(wishes, new File(out, "present_wishes.png"));
    for (ProfileEditState.Tab tab : List.of(ProfileEditState.Tab.FRAMES, ProfileEditState.Tab.DECORATIONS)) {
      ProfileView.Scene shop = scene("mossy_forest", true, "OWNER");
      shop.together = true;
      shop.edit.tab = tab;
      shop.profile.wishes = List.of("frames/stone", "decorations/autumn");
      this.save(shop, new File(out, "present_wish_" + tab.name().toLowerCase(Locale.ROOT) + ".png"));
    }
  }

  /** Answers, reports, blocked players, and the ranking. */
  private void others(File out) throws IOException {
    ProfileView.Scene own = scene("mossy_forest", true, "OWNER");
    own.together = true;
    own.profile.comments.get(3).reply = "Danke dir :) Bis morgen auf dem Server!";
    own.profile.comments.get(1).reply = "Gern! Und danach holen wir uns noch die Elytra, versprochen. Ich bringe die Raketen mit!";
    float[] row = GuiSlots.commentRow(true, 0);
    own.mouseX = row[0] + 280;
    own.mouseY = row[1] + 10;
    this.save(own, new File(out, "others_reply.png"));
    own.mouseX = -1;
    own.edit.startReply(own.profile.comments.get(0));
    own.edit.replyDraft = "Deins auch!";
    this.save(own, new File(out, "others_reply_window.png"));
    own.edit.closeWindow();
    own.edit.window = ProfileEditState.Window.TOP;
    own.ranking = new Ranking();
    String[] names = {"JoxoTV", "Luna", "kleiner_Dino", "Notch_Fan99", "DonSpero", "Ein_Langer_Name16", "Mia", "Max", "Ella"};
    for (int i = 0; i < names.length; i++) {
      Place place = new Place();
      place.uuid = "0";
      place.username = names[i];
      place.value = 12_840 / (i + 1);
      own.ranking.rep.add(place);
    }
    own.ranking.own = new int[] {1, 14, 0};
    this.save(own, new File(out, "others_top.png"));
    ProfileView.Scene other = scene("ocean", false, "VIP");
    other.together = true;
    other.profile.since = 1798142870706L;
    other.profile.lastSeen = System.currentTimeMillis() - 7_300_000L;
    other.profile.visitors = 37;
    other.mouseX = GuiSlots.PORTRAIT[0] + 20;
    other.mouseY = GuiSlots.PORTRAIT[1] + 20;
    this.save(other, new File(out, "others_times.png"));
    float[] line = GuiSlots.commentRow(false, 1);
    other.mouseX = line[0] + 200;
    other.mouseY = line[1] + 10;
    this.save(other, new File(out, "others_hover.png"));
    other.mouseX = -1;
    other.edit.window = ProfileEditState.Window.PROTECT;
    this.save(other, new File(out, "others_protect.png"));
    other.edit.startReport(null);
    this.save(other, new File(out, "others_report.png"));
    other.edit.closeWindow();
    other.profile.blocked = true;
    this.save(other, new File(out, "others_blocked.png"));
  }

  private static ProfileView.Scene scene(String frame, boolean own, String rank) {
    ProfileView.Scene scene = new ProfileView.Scene();
    Profile profile = new Profile();
    profile.extras = new Extras();
    profile.uuid = "0";
    profile.username = own ? "JoxoTV" : "Alex";
    profile.rank = rank;
    profile.equippedFrame = frame;
    profile.rep = own ? 1284 : -12;
    profile.streak = own ? 27 : 3;
    profile.comments.add(comment("kleiner_Dino", "Mega cooles Profil!", 5));
    profile.comments.add(comment("DonSpero", "Danke für die Hilfe gestern auf dem Server, ohne dich haette ich den Drachen nie geschafft. Naechstes Mal bauen wir zusammen die Burg fertig und danach gehts ins End, versprochen!", 100));
    profile.comments.add(comment("Notch_Fan99", "Nicht so nett gewesen :(", -4));
    profile.comments.add(comment("Luna", "GG", 1));
    profile.commentCount = 4;
    scene.comments = CommentOrder.NEWEST.apply(profile.comments);
    scene.day = LocalDate.of(2026, 12, 24);
    for (Catalog shop : Catalog.values()) {
      scene.shops.put(shop, shop.forSale(List.of(), scene.day, Map.of()));
    }
    profile.badges = BadgeCatalog.shown(List.of("og"), profile.username, rank, 7);
    profile.bugs = 7;
    for (String badge : profile.badges) {
      profile.badgeDates.put(badge, 1798142870706L);
    }
    scene.profile = profile;
    scene.edit = new ProfileEditState();
    scene.own = own;
    scene.username = profile.username;
    scene.favoriteName = "DonSpero";
    scene.favoriteLabel = "@DonSpero";
    scene.bio = "Hey, ich bin Joxo! Ich baue gern und mag Pixel-Art. Schreib mir einfach auf dem Server.";
    scene.coins = 450;
    scene.wardrobe.ownedFrames = List.of("default_gray", "mossy_forest", frame);
    scene.manageable = comment -> own;
    scene.caretVisible = true;
    return scene;
  }

  private static Comment comment(String author, String message, int rep) {
    Comment comment = new Comment();
    comment.authorName = author;
    comment.message = message;
    comment.repGranted = rep;
    comment.createdAt = 1798142870706L - Math.abs(rep) * 86_400_000L;
    return comment;
  }

  private void save(ProfileView.Scene scene, File file) throws IOException {
    this.save(scene, file, 1.0F);
  }

  private void save(ProfileView.Scene scene, File file, float scale) throws IOException {
    int width = (int) GuiSlots.CANVAS_W + 16;
    int height = (int) GuiSlots.CANVAS_H + 12;
    BufferedImage image = new BufferedImage((int) (width * GUI_SCALE * scale), (int) (height * GUI_SCALE * scale), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    g.setColor(new Color(0x4B5A6E));
    g.fillRect(0, 0, image.getWidth(), image.getHeight());
    ProfileView view = new ProfileView((key, arguments) -> String.format(this.texts.getOrDefault(key, key), arguments));
    view.draw(new Painter(new ImageSurface(g, this.assets, GUI_SCALE), 8, 6, scale, GUI_SCALE), scene);
    ImageIO.write(image, "png", file);
  }
}
