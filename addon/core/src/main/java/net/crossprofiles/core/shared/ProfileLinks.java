package net.crossprofiles.core.shared;

/** Pages of Profiles that the commands and the website open. */
public final class ProfileLinks {

  public static final String REPOSITORY = "https://github.com/JoxoTV/profiles";
  /** The German page. All other languages have their own folders, for example "en". */
  public static final String WEBSITE = "https://profiles-addon.com/";
  /** The server that all players share. */
  public static final String SERVER = "https://api.profiles-addon.com";
  /** Players report bugs and apply for the team with a ticket on Discord. */
  public static final String DISCORD = "https://discord.gg/pgUGFPa7KV";

  private ProfileLinks() {
  }

  /** Whether this is the address from the time before there was a server for everybody. */
  public static boolean isOldServer(String address) {
    return address.trim().matches("http://(localhost|127\\.0\\.0\\.1):3000/?");
  }

  /** The page that explains what the server stores. */
  public static String privacy(String language) {
    return website(language) + "privacy/";
  }

  /** One post of the news. */
  public static String news(String language, String id) {
    return website(language) + "news/?post=" + id;
  }

  /** @param language two letters, for example de */
  public static String website(String language) {
    return language.equals("de") ? WEBSITE : WEBSITE + language + "/";
  }
}
