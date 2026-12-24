package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;

/**
 * Tabs, pages, and text drafts of one open profile. It has no LabyMod types, so every typing rule
 * is covered by the unit tests.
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
    COMMENT
  }

  /** Longest allowed texts. */
  public record Limits(int bio, int comment) {
  }

  public static final int FAVORITE_MAX_LENGTH = 17;
  /** The same key can arrive through two events. Anything closer together than this is one key press. */
  private static final long REPEAT_GUARD_MS = 20L;

  public Tab tab = Tab.COMMENTS;
  public Focus focused = Focus.NONE;
  public boolean editingBio;
  public boolean editingFavorite;
  public String bioDraft = "";
  public String favoriteDraft = "";
  public String commentDraft = "";
  public boolean negativeRep;
  public boolean pickerOpen;
  public int hoveredTier = -1;
  public int selectedTier;
  /** Open page of every tab. */
  private final int[] pages = new int[Tab.values().length];
  /** First visible badge. */
  public int badgeScroll;
  /** First visible line of the bio. */
  public int bioScroll;
  /** While typing, the box stays at the end of the text until the mouse wheel moves it. */
  private boolean bioFollowsCaret;
  public boolean controlHeld;
  public long bioEditStartedAt;
  public final BioEditSession bioEdit = new BioEditSession();
  private char lastTyped;
  private long lastTypedAt;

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
        this.bioDraft = this.bioEdit.draft();
        this.bioFollowsCaret = true;
      }
      case FAVORITE -> {
        if (this.favoriteDraft.length() < FAVORITE_MAX_LENGTH && character != ' ') {
          this.favoriteDraft += character;
        }
      }
      case COMMENT -> {
        if (this.commentDraft.length() < limits.comment()) {
          this.commentDraft += character;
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
        this.bioDraft = this.bioEdit.draft();
        this.bioFollowsCaret = true;
      }
      case FAVORITE -> this.favoriteDraft = withoutLast(this.favoriteDraft);
      case COMMENT -> this.commentDraft = withoutLast(this.commentDraft);
      default -> {
      }
    }
  }

  public void selectAll() {
    if (this.focused == Focus.BIO) {
      this.bioEdit.selectAll();
    }
  }

  private static String withoutLast(String text) {
    return text.isEmpty() ? text : text.substring(0, text.length() - 1);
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

  /** Moves the badges to the side. It stops at the first and at the last one. */
  public void scrollBadges(int step, int count) {
    this.badgeScroll = Math.max(0, Math.min(this.badgeScroll + step, BadgeCatalog.maxScroll(count)));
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
