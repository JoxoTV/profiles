package net.crossprofiles.core.ui;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Ranking;
import net.crossprofiles.core.shared.ProfileModels.Wardrobe;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;

/**
 * Draws the profile card. It only reads a {@link Scene} and never changes state,
 * so {@link ProfileActivity} stays responsible for input, loading, and saving.
 *
 * <p>Addon Store guideline: slots, icons, and wrapped texts are kept between frames. Only short labels
 * such as coins and rep are built again, because their values can change at any time.
 */
public final class ProfileView {

  /** Looks up a translation. */
  public interface Texts {
    String get(String key, Object... arguments);
  }

  /** Everything one render pass needs. Mouse coordinates are frame coordinates. */
  public static final class Scene {
    public Profile profile;
    public ProfileEditState edit;
    public boolean own;
    public String username = "";
    public UUID favoriteUuid;
    /** Empty when nobody is set, or while the name is still loading. */
    public String favoriteName = "";
    public String favoriteLabel = "";
    public String bio = "";
    public int bioLimit = BioLayout.MAX_LENGTH;
    public int coins;
    /** Things that the player at this computer owns. */
    public Wardrobe wardrobe = new Wardrobe();
    /** Clock for the animations, in milliseconds. */
    public long time;
    /** The comments of the profile in the order that the player has chosen. */
    public List<Comment> comments = List.of();
    /** Comments with buttons: all of them on your own profile, but only your own one on others. */
    public Predicate<Comment> manageable = comment -> false;
    public String status = "";
    /** Settings of the card, as the open panel shows them. */
    public boolean animations = true;
    public boolean sounds = true;
    public CardSize size = CardSize.NORMAL;
    /** Buttons that the player has chosen for the top of their card. */
    public List<MenuItem> bar = MenuItem.usual();
    /** Everything where something new waits. */
    public Set<MenuItem> waiting = Set.of();
    /** How far the open part of the settings has folded out, from 0 to 1. */
    public float fold = 1.0F;
    public boolean intros = true;
    public boolean depth = true;
    public boolean calm;
    /** Milliseconds since the card has opened, or -1 while nothing moves. */
    public long since = -1L;
    /** How much of the intro is over, or 1 if there is none. */
    public float intro = 1.0F;
    /** The intro that belongs to the card. */
    public String introStyle = "classic";
    /** Name of the chosen language, or an empty text for the one of LabyMod. */
    public String language = "";
    /** What the shops have today. */
    public final Map<Catalog, List<ShopItem>> shops = new EnumMap<>(Catalog.class);
    public LocalDate day = LocalDate.now();
    /** Connected with the other players, so there are wishes, presents, and codes. */
    public boolean together;
    /** The player has agreed to the connection, also while the server is away. */
    public boolean connected;
    /** Somebody who opens the card for the first time. */
    public boolean newcomer;
    /** What you can give to the player whose profile is open. */
    public List<Present> presents = List.of();
    /** The best players, or null while they are on their way. */
    public Ranking ranking;
    /** Friends in LabyMod, or null while nobody knows them. */
    public List<FriendRow> friends;
    /** Version of the addon, for the news. */
    public String version = "";
    /** The button that somebody has just clicked, or null. */
    public float[] pressed;
    /** Something did not work, so the status is red. */
    public boolean statusBad;
    public boolean caretVisible;
    public float mouseX = -1.0F;
    public float mouseY = -1.0F;
  }

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  private static final int RED = 0xFFFF8A78;
  private static final int GREEN = 0xFF9BE07A;
  private static final int HOVER = 0x22FFFFFF;
  private static final int PRESSED = 0x50000000;
  /** Font size of dates and long comments. */
  private static final float SMALL = 0.67F;
  private static final Painter.Sheet PAW = new Painter.Sheet("icon_pets.png", 1, 1, 24, 24);
  private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.");

  private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.GERMANY);
  private final Texts texts;
  private Pass pass;
  private Painter bioPainter;
  private String bioText;
  private List<String> bioWrapped = List.of();
  /** Where the animal of the card lives, or null if there is none. */
  private float[] petSlot;

  public ProfileView(Texts texts) {
    this.texts = texts;
  }

  /** Place of the animal next to the name, or null. */
  float[] petSlot() {
    return this.petSlot;
  }

  public void draw(Painter painter, Scene scene) {
    if (this.pass == null || this.pass.p != painter || this.pass.scene != scene) {
      this.pass = new Pass(painter, scene);
    }
    this.pass.draw();
  }

  /** The message at the lower edge of a page. The card shows it at the top. */
  void drawStatus(Painter p, Scene scene) {
    if (scene.status == null || scene.status.isEmpty()) {
      return;
    }
    float width = p.textWidth(scene.status, 1.0F) + 16;
    float[] slot = {(GuiSlots.CANVAS_W - width) / 2.0F, 259.0F, width, 16};
    p.card(slot, scene.statusBad ? RED : GOLD, 0xFF14141C);
    p.centered(scene.status, slot, scene.statusBad ? RED : GOLD, 1.0F);
  }

  /** Short text for a time in the past. After a day, it is the date. */
  static String ago(Texts texts, long then, long now) {
    long minutes = (now - then) / 60_000L;
    if (minutes < 3) {
      return texts.get("profiles.ui.agoNow");
    }
    if (minutes < 60) {
      return texts.get("profiles.ui.agoMinutes", minutes);
    }
    return minutes < 60 * 24 ? texts.get("profiles.ui.agoHours", minutes / 60) : CommentDate.format(then, ZoneId.systemDefault());
  }

  /** Lines of the bio box. The result stays the same until the text or the layout changes. */
  List<String> bioLines(Painter painter, String text) {
    if (this.bioPainter != painter || !text.equals(this.bioText)) {
      this.bioPainter = painter;
      this.bioText = text;
      this.bioWrapped = BioLayout.wrap(text, BioLayout.TEXT_W, part -> EmojiText.width(painter, part, BioLayout.TEXT_SCALE));
    }
    return this.bioWrapped;
  }

  /** Draws one scene, so the methods do not have to hand the same objects around. */
  private final class Pass {

    private final Painter p;
    private final Scene scene;
    private final Map<String, List<String>> longMessages = new HashMap<>();
    private final Map<String, List<String>> wholeMessages = new HashMap<>();
    private final Map<String, String> statusLines = new HashMap<>();
    private Profile profile;
    private ProfileEditState edit;
    private ProfilePalette.Theme theme;
    private BadgeCatalog.Badge hoveredBadge;
    /** Long comment under the mouse, and its row. */
    private Comment hoveredComment;
    private float[] hoveredRow;
    /** Explains the button under the mouse. */
    private String hint;
    private float[] hintSlot;
    private float nameMiddle;
    /** A question is open, so nothing behind it reacts to the mouse. */
    private boolean blocked;
    private final ProfileWindows windows;
    private final CardScenery scenery = new CardScenery();
    private final CardIntro intro;
    private boolean opening;

    private Pass(Painter painter, Scene scene) {
      this.p = painter;
      this.scene = scene;
      this.intro = new CardIntro(painter);
      this.windows = new ProfileWindows(painter, scene, ProfileView.this.texts, ProfileView.this.numbers);
    }

    private void draw() {
      if (this.profile != this.scene.profile) {
        this.longMessages.clear();
        this.wholeMessages.clear();
      }
      this.profile = this.scene.profile;
      this.edit = this.scene.edit;
      this.blocked = this.edit.asking != null || this.edit.window != null;
      this.hoveredComment = null;
      this.hint = null;
      String frame = this.shown(Catalog.FRAMES);
      this.theme = ProfilePalette.of(frame);
      this.p.press(null);
      this.opening = this.scene.intro < 1.0F;
      if (this.opening) {
        this.intro.frame(this.scene.introStyle, this.scene.intro, this.scene.time, this.theme, () -> this.scenery.draw(this.p, this.scene, frame), ShopArt.frame(frame, this.scene.own));
      } else {
        float room = GuiSlots.FRAME_ROOM;
        this.scenery.draw(this.p, this.scene, frame);
        this.p.texture(ShopArt.frame(frame, this.scene.own), -room, -room, GuiSlots.CANVAS_W + room * 2, GuiSlots.CANVAS_H + room * 2);
      }
      this.p.press(this.scene.pressed);
      this.come(0);
      this.drawTopRows();
      this.come(3);
      this.drawBadges();
      this.come(2);
      this.drawBio();
      this.come(5);
      this.drawFavorite();
      this.come(4);
      this.drawTabs();
      Catalog shop = this.openShop();
      if (shop == null) {
        this.drawOrder();
        this.drawComments();
      } else {
        this.drawShop(shop);
      }
      if (!this.scene.own && this.closed() != null) {
        this.p.rect(GuiSlots.SEND[0] + 1, GuiSlots.SEND[1] + 1, GuiSlots.SEND[2] - 2, GuiSlots.SEND[3] - 2, 0xA0101014);
        this.p.left(this.text(this.closed()), GuiSlots.COMMENT_FIELD[0] + 8, GuiSlots.COMMENT_FIELD[1], GuiSlots.COMMENT_FIELD[3], this.theme.mutedText(), 1.0F);
      } else if (!this.scene.own) {
        this.drawCommentBar();
        this.drawTierPopup();
      }
      this.come(6);
      this.drawPet();
      if (this.opening) {
        this.intro.done();
        this.intro.sparkle();
        return;
      }
      this.p.press(this.scene.pressed);
      this.drawWholeComment();
      this.drawEmojiPicker();
      this.drawBadgeInfo();
      this.drawTimes();
      this.drawHint();
      this.drawQuestion(shop);
      this.windows.draw(this.theme);
      this.drawStatus();
    }

    /** While the card opens, everything on it comes one after the other. */
    private void come(int number) {
      if (this.opening) {
        this.intro.place(number);
      }
    }

    /** Why nobody can write here, or null if it is possible. */
    private String closed() {
      return this.profile.absent ? "absentInvite" : this.profile.blocked ? "blockedInfo" : this.profile.commentsOpen ? null : "commentsClosed";
    }

    /** What the card shows from this shop: the thing that somebody tries on, or the one that the player wears. */
    private String shown(Catalog shop) {
      String tried = this.edit.tried(shop);
      return tried == null ? this.profile.equipped(shop) : tried;
    }

    /** Box as wide as the head with up to five badges. If there are more, arrows and the mouse wheel show the others. */
    private void drawBadges() {
      this.hoveredBadge = null;
      float[] slot = GuiSlots.BADGES;
      this.p.card(slot, this.theme.cardRim(), this.theme.cardFill());
      List<BadgeCatalog.Badge> badges = BadgeCatalog.of(this.profile.badges);
      int last = BadgeCatalog.maxScroll(badges.size());
      int first = Math.min(this.edit.badgeScroll, last);
      this.moreBadges(GuiSlots.BADGES_LEFT, false, first > 0);
      this.moreBadges(GuiSlots.BADGES_RIGHT, true, first < last);
      List<BadgeCatalog.Badge> shown = badges.subList(first, Math.min(badges.size(), first + BadgeCatalog.VISIBLE));
      float[] places = GuiSlots.badgePlaces(shown, last > 0);
      for (int i = 0; i < places.length; i++) {
        BadgeCatalog.Badge badge = shown.get(i);
        float[] place = {places[i], slot[1] + thirds((slot[3] - badge.height()) / 2.0F), badge.width(), badge.height()};
        this.badgePicture(badge, place[0], place[1], 1);
        if (this.hovered(place)) {
          this.hoveredBadge = badge;
        }
      }
    }

    /** Full thirds of a pixel keep a picture sharp at the usual scale of three. */
    private static float thirds(float value) {
      return (float) Math.floor(value * 3.0F) / 3.0F;
    }

    private void moreBadges(float[] slot, boolean right, boolean enabled) {
      if (enabled) {
        this.p.texture(right ? "icon_more_right.png" : "icon_more_left.png", slot[0] + (right ? 0 : 1), slot[1] + 2, 3, 5);
      }
    }

    /** Badges that JoxoTV made look like an emoji, and they move like it. */
    private void badgePicture(BadgeCatalog.Badge badge, float x, float y, float size) {
      if (badge.custom() == null) {
        this.p.texture(badge.file(), x, y, badge.width() * size, badge.height() * size);
        return;
      }
      EmojiCatalog.Emoji emoji = badge.custom().emoji();
      this.p.sprite(emoji.file(), emoji.picture(this.scene.time), emoji.pictures(), EmojiCatalog.Emoji.SIZE, x, y, badge.width() * size);
    }

    /** Big picture, name, and meaning of the badge under the mouse. */
    private void drawBadgeInfo() {
      if (this.hoveredBadge == null) {
        return;
      }
      BadgeCatalog.Custom custom = this.hoveredBadge.custom();
      String key = "profiles.badge." + (custom == null ? this.hoveredBadge.id() : "custom");
      String name = custom == null ? ProfileView.this.texts.get(key + ".name") : custom.text();
      String info = ProfileView.this.texts.get(key + ".info");
      if (BadgeCatalog.bugGoal(this.hoveredBadge.id()) > 0 && this.profile.bugs > 0) {
        info += " · " + ProfileView.this.texts.get("profiles.ui.bugsFound", this.profile.bugs);
      }
      String rarity = ProfileView.this.texts.get("profiles.rarity." + this.hoveredBadge.rarity().name().toLowerCase(Locale.ROOT));
      Long date = this.profile.badgeDates == null ? null : this.profile.badgeDates.get(this.hoveredBadge.id());
      String since = date == null ? "" : " · " + this.text("badgeSince") + " " + CommentDate.format(date, ZoneId.systemDefault());
      float picture = this.hoveredBadge.width() * 3;
      float pictureH = this.hoveredBadge.height() * 3;
      BadgeCatalog.Step step = this.scene.own ? BadgeCatalog.step(this.hoveredBadge.id(), this.profile) : null;
      String next = step == null ? "" : this.nextLevel(step);
      float text = Math.max(Math.max(this.p.textWidth(name, 1.0F), this.p.textWidth(info, 1.0F)), Math.max(this.p.textWidth(rarity + since, SMALL), this.p.textWidth(next, SMALL)));
      float[] box = GuiSlots.BADGES;
      float[] card = {box[0], box[1] + box[3] + 2, picture + text + 20, step == null ? 35 : 55};
      this.p.card(card, this.theme.cardRim(), this.theme.cardFill());
      this.badgePicture(this.hoveredBadge, card[0] + 7, card[1] + (float) Math.floor((card[3] - pictureH) / 2.0F), 3);
      float x = card[0] + picture + 14;
      this.p.text(name, x, card[1] + 5, WHITE, 1.0F);
      this.p.text(info, x, card[1] + 15, this.theme.mutedText(), 1.0F);
      this.p.text(rarity, x, card[1] + 26, ProfilePalette.rarity(this.hoveredBadge.rarity()), SMALL);
      this.p.text(since, x + this.p.textWidth(rarity, SMALL), card[1] + 26, this.theme.mutedText(), SMALL);
      if (step != null) {
        this.p.text(next, x, card[1] + 35, step.next() == null ? GOLD : WHITE, SMALL);
        this.levelBar(x, card[1] + 44, text, step);
      }
    }

    /** What comes after a badge, and how much is missing until then. */
    private String nextLevel(BadgeCatalog.Step step) {
      ProfileView.Texts texts = ProfileView.this.texts;
      if (step.next() == null) {
        return this.text("badgeTop");
      }
      String unit = texts.get("profiles.ui.badgeUnits." + step.unit());
      return texts.get("profiles.ui.badgeNext", texts.get("profiles.badge." + step.next() + ".name"), ProfileView.this.numbers.format(step.missing()),
          ProfileView.this.numbers.format(step.reached()), ProfileView.this.numbers.format(step.goal()), unit);
    }

    /** Bar with a field for every level, in the color of its badge. The fields fill up one after the other. */
    private void levelBar(float x, float y, float width, BadgeCatalog.Step step) {
      int count = step.levels().size();
      float field = (width - (count - 1) * 2) / count;
      for (int i = 0; i < count; i++) {
        float left = x + i * (field + 2);
        int color = ProfilePalette.rarity(BadgeCatalog.of(List.of(step.levels().get(i))).get(0).rarity());
        this.p.card(new float[] {left, y, field, 7}, i <= step.level() ? color : this.theme.cardRim(), 0xFF101218);
        float full = (field - 2) * (float) step.done(i);
        this.p.rect(left + 1, y + 1, full, 5, color);
        this.p.rect(left + 1, y + 1, full, 1, 0x80FFFFFF);
        this.p.rect(left + 1, y + 4, full, 2, 0x38000000);
        if (i == step.level() && this.scene.animations && full > 2.0F) {
          // A light runs through the field that fills up right now.
          float place = this.scene.time / 14 % 120 / 60.0F * full;
          this.p.rect(left + 1 + Math.min(place, full - 2), y + 1, place < full - 2 ? 2 : 0, 5, 0x70FFFFFF);
        }
      }
    }

    /** Since when the player is here, when they were last there, and how many have looked at the profile. */
    private void drawTimes() {
      if (!this.scene.together || this.profile.absent || !this.hovered(GuiSlots.PORTRAIT)) {
        return;
      }
      ProfileView.Texts texts = ProfileView.this.texts;
      List<String> lines = new ArrayList<>();
      if (this.profile.since > 0L) {
        lines.add(texts.get("profiles.ui.since", CommentDate.format(this.profile.since, ZoneId.systemDefault())));
      }
      if (this.profile.lastSeen > 0L && !this.scene.own) {
        lines.add(texts.get("profiles.ui.lastSeen", ago(texts, this.profile.lastSeen, System.currentTimeMillis())));
      }
      lines.add(texts.get("profiles.ui.visitors", ProfileView.this.numbers.format(this.profile.visitors)));
      float width = 0.0F;
      for (String line : lines) {
        width = Math.max(width, this.p.textWidth(line, 1.0F));
      }
      float[] slot = GuiSlots.PORTRAIT;
      float[] card = {slot[0] + slot[2] + 3, slot[1] + 2, width + 16, lines.size() * 11 + 9};
      this.p.card(card, this.theme.cardRim(), this.theme.cardFill());
      for (int i = 0; i < lines.size(); i++) {
        this.p.text(lines.get(i), card[0] + 8, card[1] + 6 + i * 11, i == 0 ? GOLD : WHITE, 1.0F);
      }
    }

    private void drawTopRows() {
      this.drawName();
      this.hover(GuiSlots.CLOSE);
      this.iconButton(WindowSlots.gear(this.scene.own), this.theme.button(), "icon_gear.png", this.text("settings"));
      if (!this.scene.own && !this.profile.absent) {
        this.iconButton(WindowSlots.PROTECT_BUTTON, this.theme.button(), "icon_shield.png", this.text("protect"));
        this.iconButton(WindowSlots.GIVE, this.theme.button(), "icon_gift.png", this.text("give"));
        this.iconButton(WindowSlots.menu(false), this.theme.button(), "icon_menu.png", ProfileView.this.texts.get("profiles.menu.title"));
      }
      if (this.scene.own) {
        this.drawBar();
        this.hover(GuiSlots.COIN);
        this.stat(GuiSlots.COIN, "icon_coins.png", 14, 14, 9, 0, ProfileView.this.numbers.format(this.scene.coins));
        this.explain(GuiSlots.COIN, "rewards");
        if (this.profile.daily != null && this.profile.daily.anythingOpen()) {
          // Something waits for the player.
          ProfileWindows.dot(this.p, GuiSlots.COIN[0] + GuiSlots.COIN[2] - 8, GuiSlots.COIN[1] - 2, Presence.BUSY);
        }
      }
      this.stat(GuiSlots.FLAME, "icon_streak.png", 14, 15, 9, 0, this.text("streak") + " " + this.profile.streak);
      String sign = this.profile.rep >= 0 ? "+" : "";
      this.stat(GuiSlots.REP, "icon_rep.png", 15, 15, 8, 0, this.text("rep") + " " + sign + ProfileView.this.numbers.format(this.profile.rep));

      float[] rank = GuiSlots.RANK;
      this.p.texture(
          RankCatalog.badgeFile(RankCatalog.canonical(this.profile.rank, this.scene.username)),
          rank[0] + (rank[2] - GuiSlots.BADGE_W) / 2.0F,
          rank[1] + 3.0F,
          GuiSlots.BADGE_W,
          GuiSlots.BADGE_H
      );
      this.come(1);
      this.p.head(this.profile.uuid, this.scene.username, this.scene.own, GuiSlots.PORTRAIT[0] + 8, GuiSlots.PORTRAIT[1] + 8, 48);
      this.decoration(this.shown(Catalog.DECORATIONS), GuiSlots.DECORATION);
      this.drawStatusLine();
    }

    /** The buttons that the player has chosen, and the one that opens everything else. */
    private void drawBar() {
      List<MenuItem> bar = this.scene.bar;
      boolean hidden = false;
      for (MenuItem item : this.scene.waiting) {
        hidden |= !bar.contains(item);
      }
      for (int i = 0; i < bar.size(); i++) {
        float[] slot = WindowSlots.barButton(i, bar.size());
        this.iconButton(slot, this.theme.button(), bar.get(i).icon(), ProfileView.this.texts.get("profiles.menu.item." + bar.get(i).key()));
        if (this.scene.waiting.contains(bar.get(i))) {
          ProfileWindows.dot(this.p, slot[0] + slot[2] - 5, slot[1] - 2, Presence.BUSY);
        }
      }
      float[] menu = WindowSlots.menu(true);
      this.iconButton(menu, this.theme.button(), "icon_menu.png", ProfileView.this.texts.get("profiles.menu.title"));
      if (hidden) {
        ProfileWindows.dot(this.p, menu[0] + menu[2] - 5, menu[1] - 2, Presence.BUSY);
      }
    }

    /** The title with the animal. On your own card, it stands right before the name, and on the card of somebody else to the left of everything. */
    private void drawName() {
      String name = this.scene.username.toUpperCase(Locale.ROOT);
      String title = ProfileView.this.texts.get("profiles.ui.title", name);
      PetKind kind = PetKind.of(this.profile.extras.pet);
      float[] slot = this.profile.absent ? GuiSlots.VISITOR_TITLE : WindowSlots.title(this.scene.own, this.scene.bar.size());
      if (kind == null && !this.scene.own || this.profile.absent) {
        ProfileView.this.petSlot = null;
        this.plateText(slot, title);
        return;
      }
      int start = this.scene.own ? Math.max(0, title.indexOf(name)) : 0;
      String before = title.substring(0, start).stripTrailing();
      String after = title.substring(start);
      float gap = before.isEmpty() ? 0 : 3;
      float room = CardPet.SIZE + 2 + gap;
      float size = this.p.fitText(before + after, slot[2] - 8 - room, 1.0F);
      float width = this.p.textWidth(before, size) + room + this.p.textWidth(after, size);
      float x = slot[0] + (slot[2] - width) / 2.0F;
      this.p.label(before, x, slot[1], slot[3] - 1, WHITE, size);
      float left = x + this.p.textWidth(before, size) + gap;
      this.p.label(after, left + CardPet.SIZE + 2, slot[1], slot[3] - 1, WHITE, size);
      this.nameMiddle = left + CardPet.SIZE + 2 + this.p.textWidth(this.scene.own ? name : title, size) / 2.0F;
      ProfileView.this.petSlot = new float[] {left, slot[1] + 1, CardPet.SIZE, CardPet.SIZE};
    }

    /** The animal, or on your own card a paw that leads to the first one. */
    private void drawPet() {
      float[] slot = ProfileView.this.petSlot;
      if (slot == null) {
        return;
      }
      PetKind kind = PetKind.of(this.profile.extras.pet);
      Pet pet = kind == null ? null : this.profile.extras.pets.get(kind.key());
      boolean hovered = this.hovered(slot);
      if (pet == null) {
        this.p.part(PAW, 0, 0, slot[0] + 2, slot[1] + 2 - (hovered ? 1 : 0), 0.5F, hovered ? WHITE : 0xA0FFFFFF);
        if (hovered) {
          this.hint = ProfileView.this.texts.get("profiles.pet.first");
          this.hintSlot = slot;
        }
        return;
      }
      CardPet.draw(this.p, kind, pet, slot, this.nameMiddle, hovered, this.scene.animations, this.scene.time, this.scene.calm ? -1L : this.scene.since);
      if (hovered) {
        String name = pet.name.isEmpty() ? ProfileView.this.texts.get("profiles.pet.kind." + kind.key()) : pet.name;
        this.hint = name + " · " + ProfileView.this.texts.get("profiles.pet.level", pet.level());
        this.hintSlot = slot;
      }
    }

    /** Dot and short text below the head. The whole text shows up under the mouse. */
    private void drawStatusLine() {
      float[] slot = WindowSlots.STATUS;
      Presence presence = Presence.of(this.profile.status);
      String text = this.profile.statusText.isEmpty() ? ProfileView.this.texts.get("profiles.status." + presence.key()) : this.profile.statusText;
      this.p.rect(slot[0] + 1, slot[1], slot[2] - 2, slot[3], 0xD0101014);
      ProfileWindows.dot(this.p, slot[0] + 1, slot[1] + 0.5F, presence);
      float width = slot[2] - 12;
      TextWrap.Width measure = part -> EmojiText.width(this.p, part, SMALL);
      String shown = this.statusLines.computeIfAbsent(text, whole -> TextWrap.ellipsize(whole, width, measure));
      EmojiText.draw(this.p, shown, slot[0] + 10, slot[1] + 1.4F, WHITE, SMALL, this.scene.time);
      if (!shown.equals(text) && !this.scene.own && this.hovered(slot)) {
        this.hint = text;
        this.hintSlot = slot;
      }
    }

    /** Names on other platforms, four at a time. On your own card, there are gray icons for missing names and a button for all platforms. */
    private void drawLinks() {
      List<Platform> shown = Platform.onCard(this.profile.links, this.profile.hiddenLinks, this.scene.own);
      int last = Math.max(0, shown.size() - Platform.VISIBLE);
      int first = Math.min(this.edit.linkScroll, last);
      this.moreBadges(WindowSlots.LINKS_LEFT, false, first > 0);
      this.moreBadges(WindowSlots.LINKS_RIGHT, true, first < last);
      for (int i = 0; i < Math.min(Platform.VISIBLE, shown.size()); i++) {
        Platform platform = shown.get(first + i);
        String name = this.profile.links.get(platform.key());
        float[] slot = WindowSlots.link(i);
        boolean hovered = this.hovered(slot);
        // The icon under the mouse jumps up a little.
        this.p.texture(name == null ? platform.grayIcon() : platform.icon(), slot[0], slot[1] - (hovered ? 1 : 0), slot[2], slot[3]);
        if (hovered) {
          String title = ProfileView.this.texts.get("profiles.link." + platform.key());
          this.hint = name == null ? title : title + ": " + name;
          this.hintSlot = slot;
        }
      }
      if (this.scene.own) {
        float[] more = WindowSlots.LINKS_MORE;
        this.p.button(more, this.theme.button(), this.hovered(more));
        this.p.rect(more[0] + 5, more[1] + 2, 1, 5, WHITE);
        this.p.rect(more[0] + 3, more[1] + 4, 5, 1, WHITE);
        if (this.hovered(more)) {
          this.hint = this.text("links");
          this.hintSlot = more;
        }
      }
    }

    private void decoration(String id, float[] slot) {
      if (!Catalog.DECORATIONS.freeId().equals(id)) {
        this.p.decoration(id, this.scene.animations, this.scene.time, slot[0], slot[1], slot[2]);
      }
    }

    /** Icon with its distance to the left edge, moved up by {@code lift}, and a label centered in the rest of the plate. */
    private void stat(float[] slot, String icon, float iconW, float iconH, float left, float lift, String label) {
      float face = slot[3] - 3.0F;
      this.p.texture(icon, slot[0] + left, slot[1] + (float) Math.ceil((face - iconH) / 2.0F) - lift, iconW, iconH);
      this.p.centered(label, slot[0] + left + 1 + iconW, slot[1] + 1, slot[2] - iconW - left - 5, face, WHITE, 1.0F);
    }

    private void drawBio() {
      float[] slot = GuiSlots.BIO;
      this.p.centered(this.text("bioTitle"), slot[0], slot[1] + 3, slot[2], 9, this.theme.mutedText(), 1.0F);
      boolean editing = this.scene.own && this.edit.editingBio;
      String bio = editing ? this.edit.bioDraft : this.scene.bio;
      List<String> lines = ProfileView.this.bioLines(this.p, bio);
      int first = Math.max(0, Math.min(this.edit.bioScroll, BioLayout.maxScroll(lines.size())));
      int end = Math.min(lines.size(), first + BioLayout.VISIBLE_LINES);
      for (int i = first; i < end; i++) {
        EmojiText.draw(this.p, lines.get(i), BioLayout.TEXT_X, bioLineY(i - first), WHITE, BioLayout.TEXT_SCALE, this.scene.time);
      }
      this.bioScrollbar(first, lines.size());
      if (editing) {
        if (end == lines.size()) {
          this.caret(BioLayout.TEXT_X + EmojiText.width(this.p, lines.get(end - 1), BioLayout.TEXT_SCALE), bioLineY(end - 1 - first));
        }
        this.p.left(bio.length() + "/" + this.scene.bioLimit, BioLayout.TEXT_X, GuiSlots.BIO_EDIT[1], GuiSlots.BIO_EDIT[3], this.theme.mutedText(), 1.0F);
      }
      if (editing) {
        this.iconButton(GuiSlots.EMOJI_BUTTON, this.theme.button(), "emoji_happy.png", null);
      } else {
        this.drawLinks();
      }
      this.editButton(GuiSlots.BIO_EDIT, editing);
    }

    private static float bioLineY(int row) {
      return BioLayout.TEXT_Y + row * BioLayout.LINE_HEIGHT;
    }

    private void bioScrollbar(int first, int lines) {
      int max = BioLayout.maxScroll(lines);
      if (max == 0) {
        return;
      }
      float[] bar = BioLayout.SCROLLBAR;
      float handle = Math.max(8.0F, (float) Math.floor(bar[3] * BioLayout.VISIBLE_LINES / lines));
      this.p.rect(bar[0], bar[1], bar[2], bar[3], this.theme.cardFill());
      this.p.rect(bar[0], bar[1] + Math.round((bar[3] - handle) * first / max), bar[2], handle, this.theme.mutedText());
    }

    /** The open picker belongs to the bio on your own profile, and to the comment on others. */
    private boolean overEmojis() {
      int rows = this.edit.visibleEmojiRows();
      return rows > 0 && this.hovered(GuiSlots.emojiPicker(!this.scene.own, rows));
    }

    /** All emojis, or the ones that fit to the typed name. The last line shows the name of the emoji under the mouse. */
    private void drawEmojiPicker() {
      int rows = this.edit.visibleEmojiRows();
      if (rows == 0) {
        return;
      }
      boolean comment = !this.scene.own;
      float[] picker = GuiSlots.emojiPicker(comment, rows);
      this.p.card(picker, this.theme.cardRim(), this.theme.cardFill());
      String hint = this.text("emojiHint");
      for (int row = 0; row < rows; row++) {
        String title = this.edit.emojiRows.get(this.edit.emojiScroll + row).title();
        if (title != null) {
          float[] first = GuiSlots.emojiCell(comment, rows, row, 0);
          this.p.left(this.text(title), first[0] + 2, first[1] + 3, 11, GOLD, 1.0F);
          this.p.rect(first[0] + 2, first[1] + 14, picker[2] - 10, 1, this.theme.divider());
          continue;
        }
        for (int column = 0; column < GuiSlots.EMOJIS_PER_ROW && this.edit.emojiAt(row, column) >= 0; column++) {
          EmojiCatalog.Emoji emoji = this.edit.emojis.get(this.edit.emojiAt(row, column));
          float[] cell = GuiSlots.emojiCell(comment, rows, row, column);
          if (this.hovered(cell)) {
            this.p.rect(cell[0], cell[1], cell[2], cell[3], this.theme.button().base());
            hint = ":" + emoji.name() + ":";
          }
          this.p.sprite(emoji.file(), emoji.picture(this.scene.time), emoji.pictures(), EmojiCatalog.Emoji.SIZE, cell[0] + 0.5F, cell[1] + 0.5F, 16);
        }
      }
      int all = this.edit.emojiRows.size();
      if (all > rows) {
        // Bar that shows how far the list goes on.
        float track = picker[3] - 16;
        this.p.rect(picker[0] + picker[2] - 4, picker[1] + 2, 2, track, 0x50FFFFFF);
        this.p.rect(picker[0] + picker[2] - 4, picker[1] + 2 + track * this.edit.emojiScroll / all, 2, track * rows / all, GOLD);
      }
      this.p.centered(hint, picker[0] + 3, picker[1] + picker[3] - 12, picker[2] - 6, 11, this.theme.mutedText(), 1.0F);
    }

    private void drawFavorite() {
      float[] slot = GuiSlots.FAVORITE;
      this.p.centered(this.text("favorite"), slot[0] + 2, slot[1] + 3, slot[2] - 4, 9, this.theme.mutedText(), 1.0F);
      boolean editing = this.scene.own && this.edit.editingFavorite;
      if (editing) {
        float[] field = GuiSlots.FAVORITE_FIELD;
        this.p.card(field, this.theme.cardRim(), this.theme.cardFill());
        this.field(this.edit.favoriteDraft, field, true);
      } else {
        // Visitors have no edit button, so the head gets its place. Both sizes are full monitor pixels at the usual scale of three.
        float size = this.scene.own ? 88.0F / 3.0F : 112.0F / 3.0F;
        float x = slot[0] + (float) Math.floor((slot[2] - size) * 1.5F) / 3.0F;
        float y = slot[1] + 13;
        this.p.card(new float[] {x - 1, y - 1, size + 2, size + 2}, this.theme.cardRim(), this.theme.cardFill());
        UUID uuid = this.scene.favoriteUuid;
        if (uuid != null || !this.scene.favoriteName.isEmpty()) {
          this.p.head(uuid == null ? null : uuid.toString(), this.scene.favoriteName, false, x, y, size);
        }
        this.p.centered(this.scene.favoriteLabel, slot[0] + 3, y + size + 1, slot[2] - 6, 9, WHITE, 1.0F);
      }
      this.editButton(GuiSlots.FAVORITE_EDIT, editing);
    }

    private void editButton(float[] slot, boolean editing) {
      if (!this.scene.own) {
        return;
      }
      this.hover(slot);
      String label = this.text(editing ? "save" : "edit");
      if (editing) {
        this.p.centered(label, slot[0] + 1, slot[1], slot[2] - 2, slot[3], WHITE, 1.0F);
        return;
      }
      // The pencil and the word stand in the middle together.
      float fitted = this.p.fitText(label, slot[2] - 17, Painter.roomForDots(label, slot[3], 1.0F));
      float left = slot[0] + (slot[2] - 11 - this.p.textWidth(label, fitted)) / 2.0F;
      this.p.texture("icon_edit.png", left, iconY(slot), 8, 8);
      this.p.label(label, left + 11, slot[1], slot[3], WHITE, fitted);
    }

    private void drawTabs() {
      Catalog open = this.openShop();
      String comments = ProfileView.this.texts.get("profiles.ui.commentsTab", this.profile.commentCount);
      this.tab(GuiSlots.COMMENTS_TAB, comments, open == null);
      if (this.scene.own) {
        this.tab(GuiSlots.FRAMES_TAB, this.text("framesTab"), open == Catalog.FRAMES);
        this.tab(GuiSlots.DECO_TAB, this.text("decorationsTab"), open == Catalog.DECORATIONS);
      }
    }

    /** The open shop, or null while the comments are open. Visitors only see the comments. */
    private Catalog openShop() {
      return this.scene.own ? this.edit.tab.shop() : null;
    }

    private void tab(float[] slot, String label, boolean active) {
      this.hover(slot);
      if (!active) {
        this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2, 0x50000000);
      }
      this.p.centered(label, slot[0] + 2, slot[1], slot[2] - 4, slot[3] - 1, active ? WHITE : 0xFFD8D8D8, 1.0F);
    }

    /** There is nothing to sort until somebody has written a second comment. */
    private void drawOrder() {
      if (this.profile.commentCount > 1) {
        String name = ProfileView.this.texts.get("profiles.order." + this.edit.order.key());
        this.iconButton(GuiSlots.ORDER, this.theme.button(), this.edit.order.icon(), name);
      }
    }

    private void drawComments() {
      List<Comment> comments = this.scene.comments;
      if (comments.isEmpty()) {
        String empty = this.text(this.profile.absent ? "absent" : this.profile.commentCount == 0 ? "noComments" : this.edit.order == CommentOrder.NEGATIVE ? "noNegative" : "noPositive");
        this.p.centered(empty, GuiSlots.list(this.scene.own), this.theme.mutedText(), 1.0F);
        return;
      }
      int perPage = GuiSlots.commentsPerPage(this.scene.own);
      int start = this.edit.page() * perPage;
      for (int row = 0; row < perPage && start + row < comments.size(); row++) {
        float[] slot = GuiSlots.commentRow(this.scene.own, row);
        if (row > 0) {
          this.p.rect(slot[0], slot[1] - 1, slot[2], 1, this.theme.divider());
        }
        this.comment(comments.get(start + row), slot, row);
      }
      this.drawPager(GuiSlots.pages(comments.size(), perPage));
    }

    private void comment(Comment comment, float[] row, int index) {
      boolean buttons = this.scene.manageable.test(comment);
      boolean answered = comment.reply != null && !comment.reply.isEmpty();
      int places = (buttons ? 2 : 0) + (this.scene.together ? this.scene.own ? 2 : buttons ? 0 : 1 : 0);
      float head = 16.0F;
      this.p.head(comment.authorUuid, comment.authorName, false, row[0] + 1, row[1] + (float) Math.floor((row[3] - head) / 2.0F), head);
      float x = row[0] + head + 7;
      float width = row[2] - head - (places == 0 ? 9 : 7 + places * 15);

      String author = comment.authorName == null || ProfileModels.looksLikeUuid(comment.authorName) ? "" : comment.authorName.trim();
      int rep = comment.rep();
      String message = comment.message == null ? "" : comment.message;
      boolean small = answered || EmojiText.width(this.p, message, 1.0F) > width;
      float nameY = row[1] + (small ? 0 : (row[3] - 19.0F) / 2.0F);
      float nameX = x;
      if (comment.pinned) {
        this.p.texture("icon_pin.png", x, nameY, 8, 8);
        nameX += 10;
      }
      this.p.text(author, nameX, nameY, this.theme.mutedText(), 1.0F);
      String repLabel = (rep > 0 ? "+" : "") + rep + " Rep";
      float repX = nameX + this.p.textWidth(author, 1.0F) + 5;
      this.p.text(repLabel, repX, nameY, rep < 0 ? RED : GOLD, 1.0F);
      // The date is smaller than the name and stands on the same line of writing.
      String date = CommentDate.format(comment.createdAt, ZoneId.systemDefault()) + (comment.editedAt > 0L ? " · " + this.text("edited") : "");
      this.p.text(date, repX + this.p.textWidth(repLabel, 1.0F) + 6, nameY + 2, this.theme.mutedText(), SMALL);

      if (small) {
        // Long messages switch to a smaller font and get a second line. Under the mouse, they are shown in full.
        List<String> lines = answered ? List.of(this.oneLine(message, width)) : this.longMessages.computeIfAbsent(message, text -> this.twoLines(text, width));
        float lineHeight = Math.min(7.0F, (row[3] - 9.0F) / 2.0F);
        for (int i = 0; i < lines.size(); i++) {
          EmojiText.draw(this.p, lines.get(i), x, nameY + 9 + i * lineHeight, WHITE, SMALL, this.scene.time);
        }
        if (answered) {
          this.answer(this.oneLine(comment.reply, width - 8), x, nameY + 9 + lineHeight, SMALL);
        }
        if (this.hovered(row) && this.scene.mouseX < x + width && !this.overEmojis()) {
          this.hoveredComment = comment;
          this.hoveredRow = row;
        }
      } else {
        EmojiText.draw(this.p, message, x, nameY + 10, WHITE, 1.0F, this.scene.time);
      }
      if (buttons) {
        this.commentButtons(comment, index);
      }
      // These two only come up under the mouse, so the list stays calm.
      if (this.scene.together && this.hovered(row)) {
        if (this.scene.own) {
          this.iconButton(GuiSlots.replyButton(index), this.theme.button(), "icon_reply.png", this.text(answered ? "replyChange" : "reply"));
        }
        if (this.scene.own || !buttons) {
          this.iconButton(GuiSlots.reportButton(this.scene.own, index), this.theme.button(), "icon_report.png", this.text("report"));
        }
      }
    }

    /** What the owner of the profile has answered, behind a small bent line. */
    private void answer(String text, float x, float y, float scale) {
      this.p.rect(x + 1, y, 1, 4 * scale + 1, GOLD);
      this.p.rect(x + 1, y + 4 * scale, 4, 1, GOLD);
      EmojiText.draw(this.p, text, x + 8, y, GOLD, scale, this.scene.time);
    }

    private String oneLine(String text, float width) {
      return this.longMessages.computeIfAbsent(text + width, whole -> List.of(TextWrap.ellipsize(text, width, part -> EmojiText.width(this.p, part, SMALL)))).get(0);
    }

    private void commentButtons(Comment comment, int index) {
      float[] delete = GuiSlots.deleteButton(this.scene.own, index);
      this.button(delete, ProfilePalette.DANGER, "x");
      this.explain(delete, "deleteComment");
      float[] second = GuiSlots.secondButton(this.scene.own, index);
      if (this.scene.own) {
        ProfilePalette.Tones tones = comment.pinned ? ProfilePalette.BUY : this.theme.button();
        this.iconButton(second, tones, "icon_pin.png", this.text(comment.pinned ? "unpin" : "pin"));
      } else {
        this.iconButton(second, this.theme.button(), "icon_edit.png", this.text("changeComment"));
      }
    }

    private List<String> twoLines(String message, float width) {
      TextWrap.Width measure = text -> EmojiText.width(this.p, text, SMALL);
      List<String> lines = TextWrap.wrap(message, width, measure);
      if (lines.size() <= 2) {
        return lines;
      }
      return List.of(lines.get(0), TextWrap.ellipsize(lines.get(1) + " " + lines.get(2), width, measure));
    }

    /** Card with the whole text of the long comment under the mouse, below its row or above it. */
    private void drawWholeComment() {
      if (this.hoveredComment == null) {
        return;
      }
      float[] row = this.hoveredRow;
      List<String> lines = this.wholeMessages.computeIfAbsent(this.hoveredComment.message,
          text -> TextWrap.wrap(text, row[2] - 14, part -> EmojiText.width(this.p, part, 1.0F)));
      String reply = this.hoveredComment.reply == null ? "" : this.hoveredComment.reply;
      List<String> answer = reply.isEmpty() ? List.of() : this.wholeMessages.computeIfAbsent("> " + reply,
          text -> TextWrap.wrap(reply, row[2] - 24, part -> EmojiText.width(this.p, part, 1.0F)));
      float height = (lines.size() + answer.size()) * 10 + 8;
      float below = row[1] + row[3];
      float[] card = {row[0], below + height > GuiSlots.CANVAS_H - 10 ? row[1] - height : below, row[2], height};
      this.p.card(card, this.theme.cardRim(), this.theme.cardFill());
      for (int i = 0; i < lines.size(); i++) {
        EmojiText.draw(this.p, lines.get(i), card[0] + 7, card[1] + 5 + i * 10, WHITE, 1.0F, this.scene.time);
      }
      for (int i = 0; i < answer.size(); i++) {
        float y = card[1] + 5 + (lines.size() + i) * 10;
        if (i == 0) {
          this.answer(answer.get(0), card[0] + 7, y, 1.0F);
        } else {
          EmojiText.draw(this.p, answer.get(i), card[0] + 15, y, GOLD, 1.0F, this.scene.time);
        }
      }
    }

    private void drawPager(int pages) {
      int page = this.edit.page();
      if (pages <= 1) {
        return;
      }
      this.pagerButton(GuiSlots.PAGER_PREV, "<", page > 0);
      this.p.centered((page + 1) + "/" + pages, GuiSlots.PAGER_LABEL, WHITE, 1.0F);
      this.pagerButton(GuiSlots.PAGER_NEXT, ">", page < pages - 1);
    }

    private void pagerButton(float[] slot, String label, boolean enabled) {
      this.p.button(slot, this.theme.button(), enabled && this.hovered(slot));
      this.p.centered(label, slot[0], slot[1], slot[2] + 1, slot[3], enabled ? WHITE : 0xFF9A9A9A, 1.0F);
    }

    private void drawCommentBar() {
      boolean changing = this.edit.changedComment() != null;
      float[] field = GuiSlots.COMMENT_FIELD;
      boolean focused = this.edit.focused == ProfileEditState.Focus.COMMENT;
      if (this.edit.commentDraft.isEmpty() && !focused) {
        this.p.left(this.text("commentPlaceholder"), field[0] + 8, field[1], field[3], this.theme.mutedText(), 1.0F);
      } else {
        this.field(this.edit.commentDraft, field, focused);
      }

      this.iconButton(GuiSlots.COMMENT_EMOJI, this.theme.button(), "emoji_happy.png", null);
      float[] toggle = GuiSlots.SIGN_TOGGLE;
      float[] send = GuiSlots.SEND;
      if (changing) {
        // A changed comment keeps its price, so there is nothing to choose.
        this.button(toggle, ProfilePalette.DANGER, "x");
        this.explain(toggle, "cancel");
        this.hover(send);
        this.p.centered(this.text("save"), send[0] + 2, send[1], send[2] - 4, send[3] - 1, WHITE, 1.0F);
        return;
      }
      this.p.button(toggle, this.theme.button(), this.hovered(toggle));
      this.p.centered(this.edit.negativeRep ? "-" : "+", toggle[0], toggle[1], toggle[2] + 1, toggle[3], this.edit.negativeRep ? RED : GREEN, 1.0F);
      if (this.edit.negativeRep) {
        this.p.button(new float[] {send[0] + 1, send[1], send[2] - 2, send[3]}, ProfilePalette.DANGER, false);
      }
      this.hover(send);
      int coins = this.edit.activeTierCoins();
      this.p.centered(this.text("sendComment"), send[0] + 2, send[1] + 2, send[2] - 4, 11, WHITE, 1.0F);
      this.p.centered(this.tier(coins), send[0] + 2, send[1] + 13, send[2] - 4, 9, GOLD, SMALL);
    }

    private void drawTierPopup() {
      if (!this.edit.pickerOpen || this.edit.tab != ProfileEditState.Tab.COMMENTS) {
        return;
      }
      this.p.card(GuiSlots.TIER_POPUP, this.theme.cardRim(), this.theme.cardFill());
      for (int i = 0; i < CommentEconomy.TIERS.length; i++) {
        float[] row = GuiSlots.tierRow(i);
        boolean active = i == this.edit.hoveredTier;
        if (active) {
          this.p.rect(row[0] + 2, row[1] + 1, row[2] - 4, row[3] - 2, this.theme.button().base());
        }
        this.p.centered(this.tier(CommentEconomy.TIERS[i]), row, active ? WHITE : this.theme.mutedText(), 1.0F);
      }
    }

    private String tier(int coins) {
      return coins + "c · " + (this.edit.negativeRep ? "-" : "+") + CommentEconomy.repDelta(coins, false) + " Rep";
    }

    private void drawShop(Catalog shop) {
      List<ShopItem> items = this.scene.shops.getOrDefault(shop, List.of());
      int perPage = GuiSlots.itemsPerPage(shop);
      int start = this.edit.page() * perPage;
      int shown = Math.min(perPage, items.size() - start);
      for (int i = 0; i < shown; i++) {
        String id = items.get(start + i).id();
        boolean equipped = id.equals(this.profile.equipped(shop));
        this.p.card(GuiSlots.shopCard(shop, i), id.equals(this.edit.tried(shop)) ? WHITE : equipped ? GOLD : this.theme.cardRim(), this.theme.cardFill());
      }
      // The pictures come after all cards, because some decorations reach into the card next to them.
      for (int i = 0; i < shown; i++) {
        String id = items.get(start + i).id();
        float[] card = GuiSlots.shopCard(shop, i);
        if (shop == Catalog.FRAMES) {
          float x = card[0] + (float) Math.floor((card[2] - GuiSlots.THUMB_W) / 2.0F);
          this.p.texture(ShopArt.frameThumbnail(id), x, card[1] + 1, GuiSlots.THUMB_W, GuiSlots.THUMB_H);
        } else {
          this.decorationOnHead(id, GuiSlots.decorationPreview(i));
        }
      }
      for (int i = 0; i < shown; i++) {
        ShopItem item = items.get(start + i);
        float[] card = GuiSlots.shopCard(shop, i);
        float[] button = GuiSlots.shopButton(shop, i);
        boolean equipped = item.id().equals(this.profile.equipped(shop));
        boolean tried = item.id().equals(this.edit.tried(shop));
        boolean frame = shop == Catalog.FRAMES;
        if (!frame) {
          // Some decorations reach down to the name, so it stands on a dark stripe.
          this.p.rect(card[0] + 1, button[1] - 11, card[2] - 2, 10, this.theme.cardFill() & 0xFFFFFF | 0xB4000000);
        }
        this.p.centered(this.itemName(frame ? "frame" : "decoration", item), card[0] + 2, frame ? card[1] + 45 : button[1] - 10, card[2] - 4, 9, WHITE, 1.0F);
        this.shopButton(button, item.price(), equipped, shop.owns(this.scene.wardrobe.owned(shop), item.id()));
        LocalDate lastDay = item.season() == null ? null : item.season().lastDay(this.scene.day);
        if (lastDay != null) {
          // Things of a season say how long they are there.
          String until = ProfileView.this.texts.get("profiles.ui.until", DAY.format(lastDay));
          float width = this.p.textWidth(until, SMALL) + 6;
          this.p.rect(card[0] + 1, card[1] + 1, width, 8, 0xD0901C28);
          this.p.text(until, card[0] + 4, card[1] + 2.4F, WHITE, SMALL);
        }
        this.wishHeart(shop, item, card);
        boolean takesOff = tried || equipped && this.edit.tried(shop) != null;
        if (this.hovered(card) && !this.hovered(button) && (takesOff || !equipped)) {
          this.p.rect(card[0] + 1, button[1] - 22, card[2] - 2, 11, 0xC8000000);
          this.p.centered(this.text(takesOff ? "takeOff" : "tryOn"), card[0] + 2, button[1] - 22, card[2] - 4, 11, WHITE, 1.0F);
        }
      }
      this.drawPager(GuiSlots.pages(items.size(), perPage));
    }

    /** Heart that puts something on the list of wishes, which others see on your profile. */
    private void wishHeart(Catalog shop, ShopItem item, float[] card) {
      Present present = new Present(shop, item);
      if (!this.scene.together || item.price() == 0 || present.owned(this.scene.wardrobe)) {
        return;
      }
      float[] slot = WindowSlots.wish(card);
      boolean wished = this.profile.wishes.contains(present.key());
      this.p.texture(wished ? "icon_wish.png" : "icon_wish_off.png", slot[0] + 1.5F, slot[1] + 1.5F, 8, 8);
      this.explain(slot, wished ? "wishRemove" : "wishAdd");
    }

    private String itemName(String kind, ShopItem item) {
      return ProfileView.this.texts.get("profiles." + kind + "." + item.id());
    }

    /** Every card shows the decoration on your own head. */
    private void decorationOnHead(String id, float[] preview) {
      float border = (14.0F + ShopArt.DECORATION_MARGIN) * GuiSlots.DECO_PREVIEW_SCALE;
      float size = 48.0F * GuiSlots.DECO_PREVIEW_SCALE;
      this.p.head(this.profile.uuid, this.scene.username, true, preview[0] + border, preview[1] + border, size);
      this.decoration(id, preview);
    }

    private void shopButton(float[] button, int price, boolean equipped, boolean owned) {
      if (equipped) {
        this.p.button(button, ProfilePalette.SUCCESS, false);
        this.p.centered(this.text("equipped"), button[0], button[1], button[2], button[3], WHITE, 1.0F);
      } else if (owned) {
        this.button(button, this.theme.button(), this.text("equip"));
      } else {
        // Something that is still too expensive gets a quiet button, so affordable things stand out.
        boolean affordable = this.scene.coins >= price;
        this.p.button(button, affordable ? ProfilePalette.BUY : this.theme.button(), this.hovered(button));
        this.p.texture("icon_lock.png", button[0] + 5, iconY(button), 8, 8);
        this.p.texture("icon_coin.png", button[0] + button[2] - 13, iconY(button), 8, 8);
        this.p.centered(ProfileView.this.numbers.format(price), button[0] + 13, button[1], button[2] - 26, button[3], affordable ? WHITE : RED, 1.0F);
      }
    }

    /** Asks again before somebody spends many coins. */
    private void drawQuestion(Catalog shop) {
      ShopItem item = this.edit.asking;
      if (item == null || shop == null) {
        return;
      }
      this.blocked = false;
      this.p.rect(GuiSlots.HEADER[0], GuiSlots.HEADER[1], GuiSlots.OWN_LIST[2], GuiSlots.OWN_LIST[1] + GuiSlots.OWN_LIST[3] - GuiSlots.HEADER[1], 0xB0000000);
      float[] card = GuiSlots.QUESTION;
      this.p.card(card, GOLD, this.theme.cardFill());
      String price = ProfileView.this.numbers.format(item.price());
      this.p.centered(this.itemName(shop == Catalog.FRAMES ? "frame" : "decoration", item), card[0] + 4, card[1] + 6, card[2] - 8, 9, GOLD, 1.0F);
      this.p.centered(ProfileView.this.texts.get("profiles.ui.askBuy", price), card[0] + 4, card[1] + 19, card[2] - 8, 9, WHITE, 1.0F);
      this.button(GuiSlots.QUESTION_YES, ProfilePalette.BUY, this.text("buy"));
      this.button(GuiSlots.QUESTION_NO, this.theme.button(), this.text("cancel"));
    }

    /** Message at the top. While somebody tries things on, it explains how to take them off again. */
    private void drawStatus() {
      boolean message = this.scene.status != null && !this.scene.status.isEmpty();
      if (!message && (!this.edit.isTrying() || this.edit.asking != null)) {
        return;
      }
      String status = message ? this.scene.status : this.text("trying");
      float width = this.p.textWidth(status, 1.0F) + 16;
      float[] slot = {(GuiSlots.CANVAS_W - width) / 2.0F, Math.max(2.0F, this.p.screenTop() + 2.0F), width, 16};
      this.p.card(slot, this.theme.cardRim(), this.theme.cardFill());
      this.p.centered(status, slot, message && this.scene.statusBad ? RED : GOLD, 1.0F);
    }

    private void drawHint() {
      if (this.hint == null) {
        return;
      }
      float width = this.p.textWidth(this.hint, 1.0F) + 10;
      float right = GuiSlots.CLOSE[0] + GuiSlots.CLOSE[2];
      float x = Math.min(right - width, (float) Math.floor(this.hintSlot[0] + (this.hintSlot[2] - width) / 2.0F));
      float[] card = {Math.max(GuiSlots.HEADER[0], x), this.hintSlot[1] - 14, width, 13};
      card[1] = card[1] < 2 ? this.hintSlot[1] + this.hintSlot[3] + 1 : card[1];
      this.p.card(card, this.theme.cardRim(), this.theme.cardFill());
      this.p.centered(this.hint, card, WHITE, 1.0F);
    }

    // --- shared parts ---

    private void plateText(float[] slot, String label) {
      this.p.centered(label, slot[0] + 6, slot[1], slot[2] - 12, slot[3] - 1, WHITE, this.p.fitText(label, slot[2] - 10, 1.0F));
    }

    private void button(float[] slot, ProfilePalette.Tones tones, String label) {
      this.p.button(slot, tones, this.hovered(slot));
      this.p.centered(label, slot[0], slot[1], slot[2] + (label.length() == 1 ? 1 : 0), slot[3], WHITE, 1.0F);
    }

    /** The middle of the plain area: a button has two lines at the top and three at the bottom. */
    private static float iconY(float[] slot) {
      return slot[1] + 2 + (slot[3] - 13) / 2.0F;
    }

    /** Small button with a picture of 8 x 8 pixels. {@code explanation} shows up under the mouse and can be null. */
    private void iconButton(float[] slot, ProfilePalette.Tones tones, String icon, String explanation) {
      this.p.button(slot, tones, this.hovered(slot));
      this.p.texture(icon, slot[0] + (slot[2] - 8) / 2.0F, iconY(slot), 8, 8);
      if (explanation != null && this.hovered(slot)) {
        this.hint = explanation;
        this.hintSlot = slot;
      }
    }

    private void explain(float[] slot, String key) {
      if (this.hovered(slot)) {
        this.hint = this.text(key);
        this.hintSlot = slot;
      }
    }

    /** Single-line input that scrolls so the end of a long text stays visible. */
    private void field(String text, float[] slot, boolean focused) {
      float x = slot[0] + 5;
      float y = slot[1] + (slot[3] - 8) / 2.0F;
      float width = slot[2] - 10;
      float textWidth = EmojiText.width(this.p, text, 1.0F);
      float offset = Math.max(0.0F, textWidth + 2 - width);
      this.p.pushClip(x, slot[1] + 1, width, slot[3] - 2);
      EmojiText.draw(this.p, text, x - offset, y, WHITE, 1.0F, this.scene.time);
      if (focused) {
        this.caret(x - offset + textWidth, y);
      }
      this.p.popClip();
    }

    private void caret(float x, float y) {
      if (this.scene.caretVisible) {
        this.p.rect(x + 1, y - 1, 1, 9, WHITE);
      }
    }

    private void hover(float[] slot) {
      if (this.p.sinks(slot)) {
        // The plates belong to the picture of the frame, so they get dark instead of moving.
        this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2, PRESSED);
      } else if (this.hovered(slot)) {
        this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2, HOVER);
      }
    }

    private boolean hovered(float[] slot) {
      return !this.blocked && GuiSlots.contains(slot, this.scene.mouseX, this.scene.mouseY);
    }

    private String text(String key) {
      return ProfileView.this.texts.get("profiles.ui." + key);
    }
  }
}
