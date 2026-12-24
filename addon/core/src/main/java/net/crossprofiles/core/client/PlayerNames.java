package net.crossprofiles.core.client;

/**
 * Minecraft lookups must ignore a leading @ and surrounding spaces.
 * {@code @kleiner_Dino} is the same player as {@code kleiner_Dino}.
 */
public final class PlayerNames {

  /** Shown while the real name is still unknown. */
  public static final String PLACEHOLDER = "Player";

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

  public static boolean isPlaceholder(String name) {
    return PLACEHOLDER.equals(name);
  }

  /** True when the favorite person is empty or explicitly set to nobody. */
  public static boolean isNobody(String name) {
    String value = lookupName(name);
    return value.isEmpty() || "Nobody".equalsIgnoreCase(value) || "Niemand".equalsIgnoreCase(value);
  }
}
