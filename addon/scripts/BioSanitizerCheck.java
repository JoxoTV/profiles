import net.crossprofiles.core.client.BioSanitizer;

/** Headless check that leftover preview bios are cleared, including appended typing. */
public final class BioSanitizerCheck {

  public static void main(String[] args) {
    String leftover = "Lokale " + "Vorschau – " + "starte das " + "Backend für Cross-Server-Profile.";
    check("".equals(BioSanitizer.clean(leftover)), "cached preview sentence becomes empty");
    check("".equals(BioSanitizer.clean(leftover + "resdaddsf")), "typed leftovers on the preview sentence are cleared");
    check("".equals(BioSanitizer.clean("Noch keine " + "Beschreibung.")), "empty-bio caption is cleared");
    check("Hallo".equals(BioSanitizer.clean("Hallo")), "a real bio stays");
    check("".equals(BioSanitizer.clean("")), "empty stays empty");
    System.out.println("BioSanitizerCheck ok");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
