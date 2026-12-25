package net.crossprofiles.core.shared;

/** Pages of Profiles that the commands and the website open. */
public final class ProfileLinks {

  public static final String REPOSITORY = "https://github.com/JoxoTV/profiles";
  /** The German page. The English one is in the folder "en". */
  public static final String WEBSITE = "https://joxotv.github.io/profiles/";
  public static final String DISCORD = "https://discord.gg/pgUGFPa7KV";
  /** Form for bugs. The version of the addon can follow at the end. */
  public static final String REPORT = REPOSITORY + "/issues/new?template=bug.yml&version=";
  /** Form for people who want to join the team. The job can follow at the end. */
  public static final String APPLY = REPOSITORY + "/issues/new?template=apply.yml&title=";

  private ProfileLinks() {
  }

  public static String website(boolean german) {
    return german ? WEBSITE : WEBSITE + "en/";
  }
}
