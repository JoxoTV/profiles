package net.crossprofiles.core.shared;

import java.util.Locale;

/**
 * Platforms on which others can find a player. Players only enter their name there, never an address, so nobody can
 * hide a dangerous link in their profile.
 */
public enum Platform {
  /** Discord has no public page for a name, so the addon copies it instead. */
  DISCORD(null),
  YOUTUBE("https://www.youtube.com/@"),
  TWITCH("https://www.twitch.tv/"),
  TIKTOK("https://www.tiktok.com/@");

  public static final int NAME_LENGTH = 30;

  private final String page;
  private final String key = this.name().toLowerCase(Locale.ROOT);
  private final String icon = "icon_" + this.key + ".png";

  Platform(String page) {
    this.page = page;
  }

  public String key() {
    return this.key;
  }

  public String icon() {
    return this.icon;
  }

  /** The platform with this key, or null. */
  public static Platform of(String key) {
    for (Platform platform : values()) {
      if (platform.key.equals(key)) {
        return platform;
      }
    }
    return null;
  }

  /** The name without spaces and without the sign in front of it. An empty text removes the link. */
  public static String clean(String name) {
    String clean = name == null ? "" : name.strip();
    return clean.startsWith("@") ? clean.substring(1) : clean;
  }

  /** Why this cleaned name is not allowed, or null. The translations know the reasons. */
  public static String problem(String name) {
    if (name.isEmpty()) {
      return null;
    }
    if (!name.matches("[A-Za-z0-9_.-]{2," + NAME_LENGTH + "}")) {
      return "invalid_link";
    }
    return InsultFilter.matches(name) ? "insult" : null;
  }

  /** Page of this player, or null if the platform has none. */
  public String address(String name) {
    return this.page == null || problem(name) != null ? null : this.page + name;
  }
}
