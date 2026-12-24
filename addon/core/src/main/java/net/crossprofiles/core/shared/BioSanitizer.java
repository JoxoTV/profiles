package net.crossprofiles.core.shared;

import java.util.List;
import java.util.Locale;

/**
 * Early versions saved a hint as the bio. A bio that still contains one of these hints counts as empty.
 * In all others, names such as :happy: turn into emojis.
 */
public final class BioSanitizer {

  private static final List<String> OLD_HINTS = List.of(
      "lokale vorschau",
      "starte das backend",
      "offline-vorschau",
      "noch keine beschreibung",
      "no description yet"
  );

  private BioSanitizer() {
  }

  public static String clean(String bio) {
    return isPlaceholder(bio) ? "" : EmojiCatalog.encode(bio);
  }

  public static boolean isPlaceholder(String bio) {
    if (bio == null || bio.isBlank()) {
      return true;
    }
    String lower = bio.toLowerCase(Locale.ROOT);
    for (String hint : OLD_HINTS) {
      if (lower.contains(hint)) {
        return true;
      }
    }
    return false;
  }
}
