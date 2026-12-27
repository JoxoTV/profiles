package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ShopItem;

/**
 * Tabs, pages, text drafts, and the things that somebody tries on in one open profile. It has no LabyMod types,
 * so every rule is covered by the unit tests.
 */
public final class ProfileEditState {

  /** The three tabs of the list. Two of them are shops. */
  public enum Tab {
    COMMENTS(null),
    FRAMES(Catalog.FRAMES),
    DECORATIONS(Catalog.DECORATIONS);

    private final Catalog shop;

    Tab(Catalog shop) {
      this.shop = shop;
    }

    /** What this tab sells, or null for the comments. */
    public Catalog shop() {
      return this.shop;
    }
  }

  public enum Focus {
    NONE,
    BIO,
    FAVORITE,
    COMMENT,
    STATUS,
    LINK,
    REPLY
  }

  /** Something that opens on top of the card. Only one of them can be open. */
  public enum Window {
    SETTINGS,
    FRIENDS,
    REWARDS,
    LINK,
    /** All platforms, with a box for the ones on the card. */
    LINKS,
    NEWS,
    BIRTHDAY,
    INTRO,
    /** What you can give to the player whose profile is open, or your own wishes. */
    PRESENTS,
    /** Something that another player has given to you. */
    UNPACK,
    /** Asks once whether the player wants to be connected with the others. */
    CONNECT,
    /** Asks before everything on the server is deleted. */
    DELETE,
    /** One line for the answer to a comment. */
    REPLY,
    /** Reports or blocks the player whose profile is open. */
    PROTECT,
    /** Asks what is wrong with a comment or a profile. */
    REPORT,
    /** The best players. */
    TOP
  }

  /** Parts of the settings. One of them is open, and the others only show their headline. */
  public enum Fold {
    GENERAL,
    BAR,
    EFFECTS;

    /** Only your own card has a bar. */
    public static List<Fold> of(boolean ownProfile) {
      return ownProfile ? List.of(values()) : List.of(GENERAL, EFFECTS);
    }
  }

  /**
   * One row of the open picker.
   *
   * @param title key of a headline, or null for a row with emojis
   * @param first index of its first emoji
   */
  public record EmojiRow(String title, int first, int count) {
  }

  /** Longest allowed texts. */
  public record Limits(int bio, int comment) {
  }

  public static final int FAVORITE_MAX_LENGTH = 17;
  public static final int REPLY_MAX_LENGTH = 100;
  /** The same key can arrive through two events. Anything closer together than this is one key press. */
  private static final long REPEAT_GUARD_MS = 20L;

  public Tab tab = Tab.COMMENTS;
  public Focus focused = Focus.NONE;
  public boolean editingBio;
  public boolean editingFavorite;
  public String bioDraft = "";
  public String favoriteDraft = "";
  public String commentDraft = "";
  /** Your own comment while you change it, or null while you write a new one. */
  private String changedComment;
  public CommentOrder order = CommentOrder.NEWEST;
  public boolean negativeRep;
  public boolean pickerOpen;
  public int hoveredTier = -1;
  public int selectedTier;
  /** What the player only tries on, by shop. */
  private final Map<Catalog, String> tried = new EnumMap<>(Catalog.class);
  /** The open window, or null. */
  public Window window;
  public int introStep;
  /** Open part of the settings, the one before it, and when it opened. */
  public Fold fold = Fold.GENERAL;
  public Fold folded = Fold.GENERAL;
  public long foldedAt;
  /** Open page of the list of friends. */
  public int friendPage;
  public int presentPage;
  /** Present that waits for a yes or a no, or null. */
  public Present giving;
  /** The open field is for a code instead of a name. */
  public boolean typingCode;
  /** The comment that you answer. */
  public Comment replyTo;
  public String replyDraft = "";
  /** The comment that you report, or null for the whole profile. */
  public String reportedComment;
  /** Open list of the best players. */
  public int topList;
  /** The platform whose name somebody types in the open window. */
  public Platform link;
  /** The window for the name came from the list of all platforms, and goes back to it. */
  private boolean linkFromList;
  /** First visible icon of a platform. */
  public int linkScroll;
  public String linkDraft = "";
  /** Whether others see the name in the open window. */
  public boolean linkShown = true;
  /** The menu below the head is open. */
  public boolean statusOpen;
  public String statusDraft = "";
  /** Expensive item that waits for a yes or a no, or null. */
  public ShopItem asking;
  /** Open page of every tab. */
  private final int[] pages = new int[Tab.values().length];
  /** First visible badge. */
  public int badgeScroll;
  /** First visible line of the bio. */
  public int bioScroll;
  /** While typing, the box stays at the end of the text until the mouse wheel moves it. */
  private boolean bioFollowsCaret;
  /** Emojis in the open picker. The list is empty while the picker is closed. */
  public List<EmojiCatalog.Emoji> emojis = List.of();
  /** The same emojis in rows, with a headline above the ones that move and above the ones that stand still. */
  public List<EmojiRow> emojiRows = List.of();
  /** First visible row of the picker. */
  public int emojiScroll;
  /** The button opened the picker, so it stays open after a choice. */
  private boolean emojisPinned;
  public boolean controlHeld;
  public long bioEditStartedAt;
  public final TextDraft bioEdit = new TextDraft();
  private final TextDraft commentEdit = new TextDraft();
  private char lastTyped;
  private long lastTypedAt;

  public ProfileEditState() {
    this.commentEdit.begin("");
  }

  // --- tabs ---

  /** Opens another tab. The comments show the profile as it is, without the things that somebody tries on. */
  public void openTab(Tab next) {
    this.stopEditing();
    this.tab = next;
    if (next.shop() == null) {
      this.tried.clear();
    }
  }

  // --- focus ---

  public boolean isTyping() {
    return this.focused != Focus.NONE || this.editingBio || this.editingFavorite;
  }

  public void syncEditFocus() {
    if (this.editingBio) {
      this.focused = Focus.BIO;
    } else if (this.editingFavorite) {
      this.focused = Focus.FAVORITE;
    }
  }

  public void startBio(String current, long now) {
    this.stopEditing();
    this.editingBio = true;
    this.focused = Focus.BIO;
    this.bioEdit.begin(current);
    this.bioDraft = this.bioEdit.draft();
    this.bioEditStartedAt = now;
    this.bioFollowsCaret = true;
    this.updateEmojis();
  }

  public void startFavorite(String current) {
    this.stopEditing();
    this.editingFavorite = true;
    this.focused = Focus.FAVORITE;
    this.favoriteDraft = current;
  }

  /** Closes the bio and favorite editors without saving. The comment draft stays. */
  public void stopEditing() {
    this.editingBio = false;
    this.editingFavorite = false;
    this.bioEdit.cancel();
    this.focused = Focus.NONE;
    this.bioFollowsCaret = false;
    this.bioScroll = 0;
    this.emojisPinned = false;
    this.updateEmojis();
  }

  /** Puts the text of your own comment into the field, so you can change it. */
  public void startComment(String id, String text) {
    this.stopEditing();
    this.changedComment = id;
    this.focused = Focus.COMMENT;
    this.commentEdit.begin(text);
    this.commentChanged();
  }

  /** The comment that the text in the field belongs to, or null for a new one. */
  public String changedComment() {
    return this.changedComment;
  }

  /** Empties the field after sending, or when somebody does not want to change their comment anymore. */
  public void clearComment() {
    this.changedComment = null;
    this.commentEdit.begin("");
    this.stopEditing();
    this.commentChanged();
  }

  /** Opens the window for the name on a platform. */
  public void startLink(Platform platform, String current) {
    this.linkFromList = this.window == Window.LINKS;
    this.stopEditing();
    this.window = Window.LINK;
    this.link = platform;
    this.typingCode = false;
    this.linkDraft = current;
    this.focused = Focus.LINK;
  }

  /** Your birthday uses the same window as the names on the platforms. */
  public void startBirthday(String current) {
    this.startLink(null, current);
  }

  /** And so do codes. */
  public void startCode() {
    this.startLink(null, "");
    this.typingCode = true;
  }

  public void startReply(Comment comment) {
    this.stopEditing();
    this.window = Window.REPLY;
    this.replyTo = comment;
    this.replyDraft = comment.reply == null ? "" : comment.reply;
    this.focused = Focus.REPLY;
  }

  /** @param comment id of the comment, or null for the whole profile */
  public void startReport(String comment) {
    this.stopEditing();
    this.window = Window.REPORT;
    this.reportedComment = comment;
  }

  public void closeWindow() {
    this.window = this.window == Window.LINK && this.linkFromList ? Window.LINKS : null;
    this.linkFromList = false;
    this.giving = null;
    this.stopEditing();
  }

  /** Takes over loaded values, except for a field that is being edited. */
  public void refresh(String bio, String favorite) {
    if (!this.editingBio) {
      this.bioEdit.refresh(bio);
      this.bioDraft = this.bioEdit.draft();
    }
    if (!this.editingFavorite) {
      this.favoriteDraft = favorite;
    }
  }

  // --- typing ---

  /** One key press. Repeated deliveries of the same key press are ignored. */
  public void type(char character, long now, Limits limits) {
    if (character == this.lastTyped && now - this.lastTypedAt < REPEAT_GUARD_MS) {
      return;
    }
    this.lastTyped = character;
    this.lastTypedAt = now;
    this.append(character, limits);
  }

  public void paste(String text, Limits limits) {
    if (text == null) {
      return;
    }
    for (char character : text.replaceAll("\\s+", " ").toCharArray()) {
      this.append(character, limits);
    }
  }

  private void append(char character, Limits limits) {
    if (character < 32 || character == 127) {
      return;
    }
    switch (this.focused) {
      case BIO -> {
        this.bioEdit.type(character, limits.bio());
        this.bioChanged();
      }
      case FAVORITE -> {
        if (this.favoriteDraft.length() < FAVORITE_MAX_LENGTH && character != ' ') {
          this.favoriteDraft += character;
        }
      }
      case COMMENT -> {
        this.commentEdit.type(character, limits.comment());
        this.commentChanged();
      }
      case STATUS -> {
        if (this.statusDraft.length() < Presence.TEXT_LENGTH) {
          this.statusDraft = EmojiCatalog.encode(this.statusDraft + character);
        }
      }
      case REPLY -> {
        if (this.replyDraft.length() < REPLY_MAX_LENGTH) {
          this.replyDraft = EmojiCatalog.encode(this.replyDraft + character);
        }
      }
      case LINK -> {
        if (this.linkDraft.length() < (this.link == null ? Platform.NAME_LENGTH : Platform.TYPED_LENGTH) && (this.link != null || character != ' ')) {
          this.linkDraft += character;
        }
      }
      default -> {
      }
    }
  }

  public void backspace() {
    switch (this.focused) {
      case BIO -> {
        this.bioEdit.backspace();
        this.bioChanged();
      }
      case FAVORITE -> this.favoriteDraft = withoutLast(this.favoriteDraft);
      case STATUS -> this.statusDraft = withoutLast(this.statusDraft);
      case LINK -> this.linkDraft = withoutLast(this.linkDraft);
      case REPLY -> this.replyDraft = withoutLast(this.replyDraft);
      case COMMENT -> {
        this.commentEdit.backspace();
        this.commentChanged();
      }
      default -> {
      }
    }
  }

  public void selectAll() {
    if (this.focused == Focus.BIO) {
      this.bioEdit.selectAll();
    } else if (this.focused == Focus.COMMENT) {
      this.commentEdit.selectAll();
    }
  }

  private static String withoutLast(String text) {
    return text.isEmpty() ? text : text.substring(0, text.length() - 1);
  }

  private void bioChanged() {
    this.bioDraft = this.bioEdit.draft();
    this.bioFollowsCaret = true;
    this.updateEmojis();
  }

  private void commentChanged() {
    this.commentDraft = this.commentEdit.draft();
    this.updateEmojis();
  }

  // --- emojis ---

  /** Opens or closes the picker with all emojis. They go into the bio while somebody edits it, otherwise into the comment. */
  public void toggleEmojis() {
    if (!this.editingBio) {
      this.focused = Focus.COMMENT;
    }
    this.emojisPinned = !this.emojisPinned && this.emojis.isEmpty();
    this.showEmojis(this.emojisPinned ? EmojiCatalog.grouped() : List.of(), true);
  }

  private void showEmojis(List<EmojiCatalog.Emoji> shown, boolean headlines) {
    if (shown.equals(this.emojis)) {
      return;
    }
    this.emojis = shown;
    this.emojiScroll = 0;
    this.emojiRows = new ArrayList<>();
    int index = 0;
    while (index < shown.size()) {
      boolean moves = shown.get(index).pictures() > 1;
      if (headlines && (index == 0 || moves != shown.get(index - 1).pictures() > 1)) {
        this.emojiRows.add(new EmojiRow(moves ? "emojisMoving" : "emojisStill", index, 0));
      }
      int count = 0;
      while (count < GuiSlots.EMOJIS_PER_ROW && index + count < shown.size() && (!headlines || shown.get(index + count).pictures() > 1 == moves)) {
        count++;
      }
      this.emojiRows.add(new EmojiRow(null, index, count));
      index += count;
    }
  }

  public void scrollEmojis(int step) {
    this.emojiScroll = Math.max(0, Math.min(this.emojiScroll + step, this.emojiRows.size() - this.visibleEmojiRows()));
  }

  public int visibleEmojiRows() {
    return Math.min(GuiSlots.EMOJI_ROWS, this.emojiRows.size());
  }

  /** Index of the emoji at a place in the open picker, or -1 if there is none. */
  public int emojiAt(int visibleRow, int column) {
    EmojiRow row = this.emojiRows.get(this.emojiScroll + visibleRow);
    return row.title() == null && column < row.count() ? row.first() + column : -1;
  }

  /** Adds an emoji of the open picker to the text. */
  public void pickEmoji(int index, Limits limits) {
    if (index < 0 || index >= this.emojis.size()) {
      return;
    }
    if (this.editingBio) {
      this.bioEdit.pick(this.emojis.get(index), limits.bio());
      this.bioChanged();
    } else {
      this.commentEdit.pick(this.emojis.get(index), limits.comment());
      this.commentChanged();
    }
  }

  /** While somebody types a name after a colon, the picker shows the emojis that fit. */
  private void updateEmojis() {
    String text = this.editingBio ? this.bioDraft : this.focused == Focus.COMMENT ? this.commentDraft : null;
    String name = text == null ? null : EmojiCatalog.openName(text);
    this.showEmojis(name != null ? EmojiCatalog.search(name) : this.emojisPinned ? EmojiCatalog.grouped() : List.of(), name == null);
  }

  // --- bio scrolling ---

  public void scrollBio(int step, int lines) {
    this.bioFollowsCaret = false;
    this.bioScroll += step;
    this.clampBioScroll(lines);
  }

  /** Call it before drawing, because the number of lines changes with the text and the font. */
  public void clampBioScroll(int lines) {
    int max = BioLayout.maxScroll(lines);
    this.bioScroll = this.bioFollowsCaret ? max : Math.max(0, Math.min(this.bioScroll, max));
  }

  // --- badges ---

  /** Moves the icons of the platforms to the side, in the same way as the badges. */
  public void scrollLinks(int step, int count) {
    this.linkScroll = Math.max(0, Math.min(this.linkScroll + step, count - Platform.VISIBLE));
  }

  /** Moves the badges to the side. It stops at the first and at the last one. */
  public void scrollBadges(int step, int count) {
    this.badgeScroll = Math.max(0, Math.min(this.badgeScroll + step, BadgeCatalog.maxScroll(count)));
  }

  // --- trying things on ---

  /**
   * Shows something on the card without buying it. A second click takes it off again,
   * and so does a click on the thing that the player really wears.
   */
  public void tryOn(Catalog shop, String id, String worn) {
    if (id.equals(worn) || id.equals(this.tried.get(shop))) {
      this.tried.remove(shop);
    } else {
      this.tried.put(shop, id);
    }
  }

  public void takeOff(Catalog shop) {
    this.tried.remove(shop);
  }

  /** What the player tries on from this shop, or null. */
  public String tried(Catalog shop) {
    return this.tried.get(shop);
  }

  public boolean isTrying() {
    return !this.tried.isEmpty();
  }

  // --- pages and comment price ---

  /** Open page of the current tab, starting with 0. */
  public int page() {
    return this.pages[this.tab.ordinal()];
  }

  /** Opens another page of the current tab. It stops at the first and at the last one. */
  public void showPage(int page, int count) {
    this.pages[this.tab.ordinal()] = Math.max(0, Math.min(page, count - 1));
  }

  public int activeTierCoins() {
    int tier = this.hoveredTier >= 0 ? this.hoveredTier : this.selectedTier;
    return CommentEconomy.TIERS[tier];
  }
}
