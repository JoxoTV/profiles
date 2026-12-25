package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.EmojiCatalog;

/**
 * Text that somebody is typing, with emojis in it. It stays independent of the screen,
 * which shows the draft until the player saves it or presses Escape.
 */
public final class TextDraft {

  private boolean editing;
  private boolean selectedAll;
  private String draft = "";
  private String saved = "";

  public void begin(String current) {
    this.saved = current == null ? "" : current;
    this.draft = this.saved;
    this.editing = true;
    this.selectedAll = false;
  }

  public void selectAll() {
    if (this.editing) {
      this.selectedAll = true;
    }
  }

  public void type(char character, int maxLength) {
    if (!this.editing || character < 32 || character == 127) {
      return;
    }
    if (this.selectedAll) {
      this.draft = "";
      this.selectedAll = false;
    }
    int limit = maxLength <= 0 ? 100 : maxLength;
    if (this.draft.length() < limit) {
      // The second colon of :happy: turns the name into the emoji.
      this.draft = EmojiCatalog.encode(this.draft + character);
      if (this.draft.length() > limit) {
        this.draft = this.draft.substring(0, limit);
      }
    }
  }

  /** Adds an emoji. It replaces the beginning of a name after a colon. */
  public void pick(EmojiCatalog.Emoji emoji, int maxLength) {
    if (!this.editing) {
      return;
    }
    if (this.selectedAll) {
      this.draft = "";
      this.selectedAll = false;
    }
    String name = EmojiCatalog.openName(this.draft);
    String before = name == null ? this.draft : this.draft.substring(0, this.draft.length() - name.length() - 1);
    if (before.length() < maxLength) {
      this.draft = before + emoji.sign();
    }
  }

  public void backspace() {
    if (!this.editing) {
      return;
    }
    if (this.selectedAll) {
      this.draft = "";
      this.selectedAll = false;
      return;
    }
    if (this.draft.isEmpty()) {
      return;
    }
    this.draft = this.draft.substring(0, this.draft.length() - 1);
  }

  public String save() {
    if (!this.editing) {
      return this.saved;
    }
    this.saved = this.draft == null ? "" : this.draft;
    this.draft = this.saved;
    this.editing = false;
    return this.saved;
  }

  public void cancel() {
    this.draft = this.saved;
    this.editing = false;
    this.selectedAll = false;
  }

  public void refresh(String remote) {
    if (this.editing) {
      return;
    }
    this.saved = remote == null ? "" : remote;
    this.draft = this.saved;
  }

  public boolean editing() {
    return this.editing;
  }

  public String draft() {
    return this.draft;
  }
}
