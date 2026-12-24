package net.crossprofiles.core.ui;

/**
 * Mutable comment, bio, and favorite editing state for one open profile.
 */
public final class ProfileEditState {

  public enum Tab {
    COMMENTS,
    FRAMES
  }

  public enum Focus {
    NONE,
    BIO,
    FAVORITE,
    COMMENT
  }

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
  public int commentPage;
  public char lastTyped;
  public long lastTypedAt;
  public boolean controlHeld;
  public long bioEditStartedAt;
  public final BioEditSession bioEdit = new BioEditSession();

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

  public void resetCommentComposer() {
    this.commentDraft = "";
    this.focused = Focus.NONE;
    this.commentPage = 0;
    this.pickerOpen = false;
  }

  public void cancelEdits() {
    this.editingBio = false;
    this.editingFavorite = false;
    this.focused = Focus.NONE;
    this.bioEdit.cancel();
  }

  public void clampCommentPage(int pages) {
    if (this.commentPage < 0) {
      this.commentPage = 0;
    }
    if (this.commentPage > pages - 1) {
      this.commentPage = pages - 1;
    }
  }

  public int activeTierCoins() {
    int index = this.hoveredTier >= 0 ? this.hoveredTier : this.selectedTier;
    if (index < 0 || index >= GuiSlots.COMMENT_TIERS.length) {
      index = 0;
    }
    return GuiSlots.COMMENT_TIERS[index];
  }
}
