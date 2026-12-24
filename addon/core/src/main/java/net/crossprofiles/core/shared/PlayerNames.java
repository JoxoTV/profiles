package net.crossprofiles.core.shared;

/** Names that players type. {@code @kleiner_Dino} is the same player as {@code kleiner_Dino}. */
public final class PlayerNames {

  /** Shown while the real name is still unknown. */
  public static final String PLACEHOLDER = "Player";
  /** Name of the favorite person when nobody is set. */
  public static final String NOBODY = "Nobody";

  private PlayerNames() {
  }

  /** Name without spaces around it and without a leading @. */
  public static String lookupName(String raw) {
    String name = raw == null ? "" : raw.trim();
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
    return value.isEmpty() || NOBODY.equalsIgnoreCase(value) || "Niemand".equalsIgnoreCase(value);
  }

  /** Real Minecraft names have up to 16 letters, digits, and underscores. */
  public static boolean isValid(String name) {
    return name != null && name.matches("[A-Za-z0-9_]{1,16}");
  }
}
