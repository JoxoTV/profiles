package net.crossprofiles.core.ui;

/**
 * Bio typing state that stays independent of rendering.
 * The profile screen keeps this draft visible until Speichern or Escape.
 */
public final class BioEditSession {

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
      this.draft = this.draft + character;
      if (this.draft.length() > limit) {
        this.draft = this.draft.substring(0, limit);
      }
    }
  }

  public void setDraft(String value) {
    if (this.editing) {
      this.draft = value == null ? "" : value;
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

  public void deleteForward() {
    this.backspace();
  }

  public boolean selectedAll() {
    return this.selectedAll;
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

  public String saved() {
    return this.saved;
  }
}
