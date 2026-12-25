package net.crossprofiles.core.shared;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Finds insults in German and English, also with tricks such as numbers for letters, stars, spaces, or repeated letters.
 * All words are written the way {@link #plain} leaves them: small letters from a to z, without dots above them.
 */
public final class InsultFilter {

  /** Only found as whole words, because harmless words contain them, for example Marsch, Schlamperei, or grass hole. */
  private static final Set<String> WORDS = Set.of(
      "aloch", "aminakoyim", "aminakoyum", "amk", "ananisikim", "arsch", "arsche", "arschkrampe", "arschkriecher", "arschl", "arsehole",
      "arseholes", "ashole", "asozialer", "asshole", "assholes", "assi", "assozialer", "azzhole", "bastard", "bastarde", "bastards",
      "beatch", "behindi", "bellend", "biatch", "bimbo", "bimbos", "bitch", "bitches", "blodekuh", "blodesau", "blodmann", "blyat",
      "bstrd", "btch", "bullshitter", "cabron", "cazzo", "chink", "chuj", "connard", "cunt", "cunts", "cyka", "deinemudda", "deinemudder",
      "deppen", "dickface", "dickhead", "dipshit", "douche", "douchebag", "downie", "drecksack", "drecksacke", "drecksau", "drecksfotze",
      "dreckshure", "dreckskerl", "dreckskind", "dreckssau", "drecksschwein", "dumbass", "dumbfuck", "dummbatz", "dummekuh", "dummesau",
      "dummkopf", "dummkopfe", "duopfer", "encule", "fag", "faggot", "faggots", "faggy", "fagot", "fags", "fcku", "fckyou", "fettarsch",
      "fettesau", "fettsack", "fick", "ficken", "ficker", "fickfehler", "fickgesicht", "fickt", "fku", "flittchen", "fotze", "fotzen",
      "fotzengesicht", "fotzenkopf", "fucked", "fucker", "fuckface", "fuckoff", "fucktard", "fuk", "gavat", "gefickt", "gehsterben",
      "gook", "gtfo", "haltsmaul", "hdf", "hirntoter", "hitler", "hooker", "hrnsn", "hrnsohn", "huansohn", "hure", "huren",
      "hurenbastard", "hurenbock", "hurensohne", "hurensohnen", "hurensohni", "hurentochter", "hurnsohn", "huso", "husos", "ibne",
      "idiot", "idioten", "idiotin", "idiots", "imbecile", "itaker", "jackass", "jebac", "judenschwein", "kackbratze", "kackvogel",
      "kahba", "kahpe", "kameltreiber", "kanacke", "kanacken", "kanake", "kanaken", "kike", "knobhead", "kretin", "kruppel",
      "kummelturke", "kurwa", "kys", "leckmich", "loser", "losers", "luder", "maricon", "mierda", "mistkerl", "miststuck", "mofo",
      "mofos", "mongo", "mongos", "moron", "nazi", "nazis", "neckyourself", "nega", "neger", "negern", "negga", "negger", "neggers",
      "nga", "ngga", "nggr", "nig", "niga", "nigg", "nigga", "niggah", "niggas", "niggaz", "nigger", "niggers", "nigs", "nutte", "nutten",
      "nuttenkind", "nuttensohn", "orospu", "paki", "pendejo", "penner", "pidor", "pimmelgesicht", "pimmelkopf", "pisser", "pissnelke",
      "polacke", "polacken", "prick", "pricks", "pussies", "pussy", "puta", "putain", "putas", "raghead", "retard", "retarded", "retards",
      "sackgesicht", "salope", "saukerl", "scharmuta", "schlampe", "schlampen", "schlitzauge", "schlitzaugen", "schwachkopf",
      "schwachmat", "schwanzgesicht", "schwuchte", "schwuchtel", "schwuchteln", "schwuppe", "scumbag", "sharmuta", "shitbag", "shitface",
      "shithead", "sikerim", "siktir", "skank", "slut", "sluts", "spacken", "spacko", "spasd", "spasst", "spassti", "spast", "spasten",
      "spasti", "spastis", "spermakopf", "spic", "spierdalaj", "stfu", "stronzo", "tard", "thot", "tosser", "towelhead", "tranny",
      "transe", "trottel", "tussi", "twat", "vaffanculo", "verpissdich", "verrecke", "vollhorst", "vollpfosten", "wanker", "wetback",
      "whore", "whores", "whoreson", "wichs", "wichsa", "wichse", "wichsen", "wichser", "wichsgesicht", "wichskopf", "wixa", "wixen",
      "wixer", "wixxa", "wixxer", "yarrak", "zamel", "zicke", "ziegenficker", "zigeuner");

  /** So clear that they count anywhere, even with spaces in between. */
  private static final List<String> ANYWHERE = List.of(
      "arschgeige", "arschgesicht", "arschloch", "cocksuck", "einerhure", "fckyou", "fickdeine", "fickdich", "fuckyou",
      "hackfresse", "haltdeinefresse", "haltdeinmaul", "haltdiefresse", "heilhitler", "hijodeputa", "hundesohn", "hurenkind",
      "hurensohn", "judensau", "killyourself", "misgeburt", "missgeburt", "motherfuck", "orospucocugu", "scheisskerl",
      "schwanzlutsch", "siegheil", "sonofabitch", "spastkind", "vollidiot");

  /** From this length on, an insult is also found with a small mistake. */
  private static final int LONG = 9;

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
    String before = "";
    for (String word : words(plain)) {
      // Two words can form an insult together, as in "ass hole".
      if (WORDS.contains(word) || WORDS.contains(before + word) || misspelled(word) || word.contains("*") && censored(word)) {
        return true;
      }
      before = word.isEmpty() ? before : word;
    }
    String joined = plain.replaceAll("[^a-z]+", "");
    for (String insult : ANYWHERE) {
      if (joined.contains(insult)) {
        return true;
      }
    }
    return false;
  }

  /** Long insults also count with one wrong, missing, or extra letter. In short words, that would hit harmless ones. */
  private static boolean misspelled(String word) {
    if (word.length() < LONG - 1) {
      return false;
    }
    for (String insult : ANYWHERE) {
      if (insult.length() >= LONG && oneMistake(insult, word)) {
        return true;
      }
    }
    return false;
  }

  private static boolean oneMistake(String insult, String word) {
    String longer = insult.length() >= word.length() ? insult : word;
    String shorter = insult.length() >= word.length() ? word : insult;
    int same = 0;
    while (same < shorter.length() && longer.charAt(same) == shorter.charAt(same)) {
      same++;
    }
    if (longer.length() == shorter.length()) {
      return same == longer.length() || longer.substring(same + 1).equals(shorter.substring(same + 1));
    }
    return longer.length() == shorter.length() + 1 && longer.substring(same + 1).equals(shorter.substring(same));
  }

  /** Stars hide letters, as in h*re. At least half of the letters have to be readable. */
  private static boolean censored(String word) {
    if (word.replace("*", "").length() * 2 < word.length()) {
      return false;
    }
    for (String insult : WORDS) {
      if (fits(insult, word)) {
        return true;
      }
    }
    for (String insult : ANYWHERE) {
      if (fits(insult, word)) {
        return true;
      }
    }
    return false;
  }

  private static boolean fits(String insult, String word) {
    if (insult.length() != word.length()) {
      return false;
    }
    for (int i = 0; i < word.length(); i++) {
      if (word.charAt(i) != '*' && word.charAt(i) != insult.charAt(i)) {
        return false;
      }
    }
    return true;
  }

  /** Letters that stand alone one after the other form a word, too. */
  private static List<String> words(String plain) {
    List<String> words = new ArrayList<>();
    StringBuilder single = new StringBuilder();
    for (String word : plain.split("[^a-z*]+")) {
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
    return Normalizer.normalize(text.toLowerCase(Locale.ROOT).replace("ß", "ss"), Normalizer.Form.NFKD).replaceAll("[\\p{M}'’`´]+", "");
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
