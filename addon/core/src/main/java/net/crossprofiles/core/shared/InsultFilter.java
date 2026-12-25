package net.crossprofiles.core.shared;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Finds insults in German and English, also with tricks such as numbers for letters, spaces, or repeated letters.
 * All words are written the way {@link #plain} leaves them: small letters from a to z, without dots above them.
 */
public final class InsultFilter {

  /** Only found as a whole word, because harmless words contain them, for example Marsch, Schlamperei, or grass hole. */
  private static final Set<String> WORDS = Set.of(
      "arsch", "arsche", "asshole", "assholes", "bastard", "bastarde", "bitch", "bitches", "cunt", "cunts", "dickhead",
      "drecksau", "faggot", "faggots", "fick", "ficken", "ficker", "fotze", "fotzen", "fucker", "hitler", "hure", "huren",
      "idiot", "idioten", "idiots", "kanake", "kanaken", "kruppel", "kys", "moron", "nigga", "niggas", "nigger", "niggers",
      "nutte", "nutten", "penner", "retard", "retards", "schlampe", "schlampen", "schwuchtel", "schwuchteln", "slut", "sluts",
      "spast", "spasten", "spasti", "spastis", "trottel", "twat", "wanker", "whore", "whores", "wichser", "wixer", "wixxer");

  /** So clear that they count anywhere, even with spaces in between. */
  private static final List<String> ANYWHERE = List.of(
      "arschgeige", "arschgesicht", "arschloch", "cocksuck", "fickdeine", "fickdich", "fuckyou", "hackfresse", "heilhitler",
      "hundesohn", "hurenkind", "hurensohn", "judensau", "killyourself", "misgeburt", "missgeburt", "motherfuck",
      "schwanzlutsch", "scheisskerl", "siegheil", "sonofabitch", "vollidiot");

  private static final String TRICKS = "0134578@$!|";
  private static final String LETTERS = "oieastbasii";

  private InsultFilter() {
  }

  public static boolean matches(String text) {
    if (text == null || text.isBlank()) {
      return false;
    }
    String plain = plain(text);
    return foundWithRepeats(plain) || foundWithRepeats(withoutTricks(plain));
  }

  /** Three or more equal letters stand for one or for two of them. */
  private static boolean foundWithRepeats(String plain) {
    return found(plain.replaceAll("([a-z])\\1{2,}", "$1")) || found(plain.replaceAll("([a-z])\\1{2,}", "$1$1"));
  }

  private static boolean found(String plain) {
    for (String word : words(plain)) {
      if (WORDS.contains(word)) {
        return true;
      }
    }
    String joined = plain.replaceAll("[^a-z]+", "");
    for (String insult : ANYWHERE) {
      if (joined.contains(insult)) {
        return true;
      }
    }
    return false;
  }

  /** Letters that stand alone one after the other form a word, too. */
  private static List<String> words(String plain) {
    List<String> words = new ArrayList<>();
    StringBuilder single = new StringBuilder();
    for (String word : plain.split("[^a-z]+")) {
      if (word.length() == 1) {
        single.append(word);
        continue;
      }
      words.add(single.toString());
      single.setLength(0);
      words.add(word);
    }
    words.add(single.toString());
    return words;
  }

  private static String plain(String text) {
    return Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace("ß", "ss"), Normalizer.Form.NFKD).replaceAll("\\p{M}+", "");
  }

  /** Signs and numbers that look like letters become these letters. */
  private static String withoutTricks(String plain) {
    StringBuilder letters = new StringBuilder(plain);
    for (int i = 0; i < letters.length(); i++) {
      int trick = TRICKS.indexOf(letters.charAt(i));
      if (trick >= 0) {
        letters.setCharAt(i, LETTERS.charAt(trick));
      }
    }
    return letters.toString();
  }
}
