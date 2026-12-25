package net.crossprofiles.core.shared;

/** Pages of Profiles that the commands and the website open. */
public final class ProfileLinks {

  public static final String REPOSITORY = "https://github.com/JoxoTV/profiles";
  /** The German page. The English one is in the folder "en". */
  public static final String WEBSITE = "https://joxotv.github.io/profiles/";
  /** Players report bugs and apply for the team with a ticket on Discord. */
  public static final String DISCORD = "https://discord.gg/pgUGFPa7KV";

  private ProfileLinks() {
  }

  public static String website(boolean german) {
    return german ? WEBSITE : WEBSITE + "en/";
  }
}
