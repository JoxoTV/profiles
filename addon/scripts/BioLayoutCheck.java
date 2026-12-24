import java.util.List;
import net.crossprofiles.core.ui.BioLayout;

/** Headless checks for the 100-character / 3-line bio box. */
public final class BioLayoutCheck {

  public static void main(String[] args) {
    check(BioLayout.MAX_LENGTH == 100, "bio limit is 100 characters");
    check(BioLayout.MAX_LINES == 3, "bio box shows at most 3 lines");

    String hundred = "a".repeat(100);
    check(BioLayout.fits(hundred, 200.0F, BioLayoutCheck::chars), "100 characters fit when they stay on one line");
    check(!BioLayout.fits(hundred + "b", 200.0F, BioLayoutCheck::chars), "101 characters do not fit");

    List<String> three = BioLayout.wrap("aaaa\nbbbb\ncccc", 10.0F, BioLayoutCheck::chars);
    check(three.size() == 3, "explicit newlines count as bio lines");
    check(BioLayout.fits("aaaa\nbbbb\ncccc", 10.0F, BioLayoutCheck::chars), "three short lines fit");

    List<String> four = BioLayout.wrap("aaaa\nbbbb\ncccc\ndddd", 10.0F, BioLayoutCheck::chars);
    check(four.size() == 4, "a fourth newline exceeds the bio box");
    check(!BioLayout.fits("aaaa\nbbbb\ncccc\ndddd", 10.0F, BioLayoutCheck::chars), "four lines do not fit");

    String wrapped = BioLayout.clamp("aaaa bbbb cccc dddd eeee", 4.0F, BioLayoutCheck::chars);
    check(BioLayout.fits(wrapped, 4.0F, BioLayoutCheck::chars), "clamp keeps the bio inside 3 lines");
    check(wrapped.length() <= BioLayout.MAX_LENGTH, "clamp keeps the 100 character limit");
    System.out.println("BioLayoutCheck ok");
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
