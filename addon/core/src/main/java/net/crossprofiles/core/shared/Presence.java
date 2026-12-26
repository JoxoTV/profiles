package net.crossprofiles.core.shared;

import java.util.Locale;

/** Whether a player is there. Everybody sees it as a colored dot next to the head. */
public enum Presence {
  ONLINE,
  AWAY,
  BUSY,
  OFFLINE;

  /** Longest text that somebody can write next to the dot. */
  public static final int TEXT_LENGTH = 24;

  private final String key = this.name().toLowerCase(Locale.ROOT);

  /** Name in the JSON and part of the names in the translations. */
  public String key() {
    return this.key;
  }

  /** Unknown and missing names count as offline. */
  public static Presence of(String key) {
    for (Presence presence : values()) {
      if (presence.key.equals(key)) {
        return presence;
      }
    }
    return OFFLINE;
  }

  /** What others see: somebody who does not move is away, unless they are busy. */
  public static Presence shown(Presence chosen, boolean idle) {
    return idle && chosen == ONLINE ? AWAY : chosen;
  }

  /** Somebody who moves again is there again. Being busy only ends when the player says so. */
  public static Presence afterMoving(Presence chosen) {
    return chosen == AWAY ? ONLINE : chosen;
  }
}
