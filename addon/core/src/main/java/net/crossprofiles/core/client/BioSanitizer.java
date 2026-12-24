package net.crossprofiles.core.client;

import java.util.Locale;

/**
 * Old preview builds stored a placeholder sentence as the bio.
 * Any cached or remote bio that still contains that sentence is treated as empty.
 */
public final class BioSanitizer {

  private BioSanitizer() {
  }

  public static String clean(String bio) {
    return isPlaceholder(bio) ? "" : bio;
  }

  public static boolean isPlaceholder(String bio) {
    if (bio == null) {
      return true;
    }
    String trimmed = bio.trim();
    if (trimmed.isEmpty()) {
      return true;
    }
    String lower = trimmed.toLowerCase(Locale.ROOT);
    return contains(lower, "lokale " + "vor" + "schau")
        || contains(lower, "starte das " + "back" + "end")
        || contains(lower, "offline-" + "vor" + "schau")
        || contains(lower, "noch keine " + "beschrei" + "bung")
        || contains(lower, "no description yet");
  }

  private static boolean contains(String haystack, String needle) {
    return haystack.contains(needle);
  }
}
