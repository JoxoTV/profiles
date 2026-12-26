package net.crossprofiles.core.ui;

import java.util.Locale;

/** Size of the profile card on the screen. */
public enum CardSize {
  SMALL,
  NORMAL,
  LARGE,
  /** The card itself fills the screen. Only leaves and other things that stick out of the frame end at its edge. */
  HUGE;

  private final String key = this.name().toLowerCase(Locale.ROOT);

  /** Part of the names in the translations. */
  public String key() {
    return this.key;
  }

  public CardSize next() {
    return values()[(this.ordinal() + 1) % values().length];
  }
}
