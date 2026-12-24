package net.crossprofiles.core.client;

/**
 * Minecraft lookups must ignore a leading @ and surrounding spaces.
 * {@code @kleiner_Dino} is the same player as {@code kleiner_Dino}.
 */
public final class PlayerNames {

  private PlayerNames() {
  }

  public static String lookupName(String raw) {
    if (raw == null) {
      return "";
    }
    String name = raw.trim();
    while (name.startsWith("@")) {
      name = name.substring(1).trim();
    }
    return name;
  }
}
