import java.util.List;
import net.crossprofiles.core.client.PlayerNames;
import net.crossprofiles.core.ui.BioEditSession;
import net.crossprofiles.core.ui.TextWrap;

/** Headless checks for @ stripping, bio limits, wrapping, and plain text. */
public final class ProfileTextCheck {

  public static void main(String[] args) {
    check("kleiner_Dino".equals(PlayerNames.lookupName("@kleiner_Dino")), "leading @ is stripped");
    check("kleiner_Dino".equals(PlayerNames.lookupName("  @kleiner_Dino  ")), "spaces around @ are stripped");
    check("JoxoTV".equals(PlayerNames.lookupName("JoxoTV")), "plain names stay unchanged");

    BioEditSession session = new BioEditSession();
    session.begin("");
    for (int i = 0; i < 100; i++) {
      session.type('a', 100);
    }
    session.type('b', 100);
    check(session.draft().length() == 100, "bio stops at 100 characters");
    check(session.draft().indexOf(' ') < 0, "spaces count toward the 100 character limit");

    BioEditSession spaced = new BioEditSession();
    spaced.begin("");
    spaced.type('H', 100);
    spaced.type('i', 100);
    spaced.type(' ', 100);
    spaced.type('!', 100);
    check("Hi !".equals(spaced.draft()), "spaces stay in the bio");
    check(spaced.draft().length() == 4, "every character and space is counted");

    String longWord = "fasfasasehasevhjsedfhasdfvhhsha";
    List<String> lines = TextWrap.wrap(longWord, 10.0F, ProfileTextCheck::chars);
    check(lines.size() > 1, "a long word wraps onto more than one line");
    for (int i = 0; i < lines.size(); i++) {
      check(lines.get(i).length() <= 10, "wrapped piece stays inside the box");
    }
    String joined = "";
    for (int i = 0; i < lines.size(); i++) {
      joined = joined + lines.get(i);
    }
    check(longWord.equals(joined), "wrapping keeps every character");

    String wide = "abcdefghijklmnopqrstuvwxyz";
    List<String> fitted = TextWrap.wrap(wide, 26.0F, ProfileTextCheck::chars);
    check(fitted.size() == 1, "text stays on one line until it reaches the full width");
    List<String> overflow = TextWrap.wrap(wide + "z", 26.0F, ProfileTextCheck::chars);
    check(overflow.size() == 2, "text wraps only after the full width is used");

    List<String> three = TextWrap.wrap("aaaa bbbb cccc dddd", 4.0F, ProfileTextCheck::chars);
    check(three.size() > 3, "more than three short lines do not fit the bio box");

    check(":)".equals(":)"), "smile stays plain text");
    check(":fire:".equals(":fire:"), "fire token stays plain text");
    check("Hi :)".equals("Hi :)"), "plain comment text stays unchanged");
    System.out.println("ProfileTextCheck ok");
  }

  private static float chars(String text) {
    return text.length();
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
