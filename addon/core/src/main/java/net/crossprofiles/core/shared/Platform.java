package net.crossprofiles.core.shared;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Platforms on which others can find a player. Only the name counts, and the address always starts with the one of
 * the platform, so nobody can hide a dangerous link in their profile.
 */
public enum Platform {
  /** Discord has no public page for a name, so the addon copies it instead. */
  DISCORD(null),
  YOUTUBE("https://www.youtube.com/@"),
  TWITCH("https://www.twitch.tv/"),
  TIKTOK("https://www.tiktok.com/@"),
  INSTAGRAM("https://www.instagram.com/"),
  X("https://x.com/"),
  SNAPCHAT("https://www.snapchat.com/add/"),
  KICK("https://kick.com/"),
  SPOTIFY("https://open.spotify.com/user/"),
  STEAM("https://steamcommunity.com/id/"),
  REDDIT("https://www.reddit.com/user/"),
  GITHUB("https://github.com/");

  public static final int NAME_LENGTH = 30;
  /** The field takes more, so whole addresses fit into it. */
  public static final int TYPED_LENGTH = 120;
  /** So many icons fit on the card at the same time. */
  public static final int VISIBLE = 4;

  /** Sign that starts a color in old texts of Minecraft. */
  private static final String SECTION = String.valueOf((char) 167);

  private final String page;
  private final String key = this.name().toLowerCase(Locale.ROOT);
  private final String icon = "icon_" + this.key + ".png";
  private final String grayIcon = "icon_" + this.key + "_off.png";

  Platform(String page) {
    this.page = page;
  }

  public String key() {
    return this.key;
  }

  public String icon() {
    return this.icon;
  }

  /** The same sign in gray, for a player who has no name there yet. */
  public String grayIcon() {
    return this.grayIcon;
  }

  /**
   * What the card shows: every platform with a name, unless the player has hidden it. On your own card, gray signs fill the places that
   * are still free.
   */
  public static List<Platform> onCard(Map<String, String> links, List<String> hidden, boolean own) {
    List<Platform> shown = new ArrayList<>();
    for (Platform platform : values()) {
      if (links.containsKey(platform.key) && !hidden.contains(platform.key)) {
        shown.add(platform);
      }
    }
    for (Platform platform : values()) {
      if (own && shown.size() < VISIBLE && !links.containsKey(platform.key)) {
        shown.add(platform);
      }
    }
    return shown;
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

  /**
   * The name without the sign in front of it. Whoever enters the address of their page gets the name at its end, so there is never a
   * slash in a name. An empty text removes the link.
   */
  public static String clean(String typed) {
    String clean = typed == null ? "" : typed.replace(SECTION, "").replaceAll("[\\p{Cc}\\p{Cf}]", "").strip();
    if (clean.contains("/")) {
      clean = clean.replaceAll("[?#].*$", "").replaceAll("/+$", "");
      clean = clean.substring(clean.lastIndexOf('/') + 1).strip();
    }
    return clean.startsWith("@") ? clean.substring(1).strip() : clean;
  }

  /** Why this cleaned name is not allowed, or null. The translations know the reasons. */
  public static String problem(String name) {
    if (name.isEmpty()) {
      return null;
    }
    if (name.length() > NAME_LENGTH || name.contains("/")) {
      return "invalid_link";
    }
    return InsultFilter.matches(name) ? "insult" : null;
  }

  /** Page of this player, or null if the platform has none. */
  public String address(String name) {
    if (this.page == null || name.isEmpty() || problem(name) != null) {
      return null;
    }
    // Steam has numbers for players without a name of their own.
    String start = this == STEAM && name.matches("\\d{17}") ? "https://steamcommunity.com/profiles/" : this.page;
    return start + URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
  }
}
