package net.crossprofiles.core.shared;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Emojis that players can use in their description. They type a name such as :happy:, like in the chat of LabyMod.
 * A stored text holds one private character for every emoji, so it only counts as one character.
 * The pictures come from Emojis.java in tools/art.
 */
public final class EmojiCatalog {

  /**
   * One emoji.
   *
   * @param sign the character that stands for it in a stored text
   * @param common the usual emoji with this meaning, which is replaced when somebody pastes it
   * @param pictures number of pictures of its movement, or 1 if it stands still
   * @param names what players can type between two colons. The picker shows the first one
   */
  public record Emoji(char sign, String common, int pictures, List<String> names) {

    /** Texture pixels of one picture in the picker and in a text. */
    public static final int SIZE = 48;
    public static final int SMALL_SIZE = 24;

    public String name() {
      return this.names.get(0);
    }

    public String file() {
      return "emoji_" + this.name() + ".png";
    }

    public String smallFile() {
      return "emoji_" + this.name() + "_small.png";
    }

    /** The picture to show at this time in milliseconds. */
    public int picture(long time) {
      return (int) (time / PICTURE_MS % this.pictures);
    }

    private boolean startsWith(String query) {
      for (String name : this.names) {
        if (name.startsWith(query)) {
          return true;
        }
      }
      return false;
    }
  }

  private static final long PICTURE_MS = 120L;
  private static final int MOVING_PICTURES = 8;
  /** Start of an area that Unicode leaves free for programs. */
  private static final char FIRST_SIGN = '\uE100';
  /** Follows some pasted emojis and asks for a colored picture. */
  private static final String COLOR_MARK = "\uFE0F";

  private static final List<Emoji> ALL = new ArrayList<>();
  private static final Map<String, Emoji> BY_NAME = new HashMap<>();

  static {
    // Stored texts depend on this order, so new emojis have to go to the end.
    still("\uD83D\uDE04", "happy", "smile", "smiley", "grinning");
    moving("\uD83D\uDE02", "lol", "joy", "laughing", "rofl");
    still("\uD83D\uDE01", "grin");
    still("\uD83D\uDE05", "sweat", "sweat_smile");
    still("\uD83D\uDE0A", "blush", "shy");
    moving("\uD83D\uDE09", "wink");
    still("\uD83D\uDE1C", "tongue", "bleh");
    moving("\uD83D\uDE0E", "cool", "sunglasses");
    moving("\uD83D\uDE0D", "love", "heart_eyes");
    moving("\uD83D\uDE18", "kiss");
    moving("\uD83E\uDD29", "stars", "star_struck");
    still("\uD83E\uDD14", "thinking", "hmm");
    moving("\uD83D\uDE34", "sleep", "sleeping", "zzz");
    still("\uD83D\uDE2E", "wow", "open_mouth");
    moving("\uD83D\uDE22", "sad", "cry");
    moving("\uD83D\uDE2D", "sob", "crying");
    moving("\uD83D\uDE20", "angry", "rage", "mad");
    still("\uD83E\uDD22", "sick", "nauseated_face");
    moving("\uD83E\uDD76", "cold", "cold_face", "freezing");
    still("\uD83D\uDE08", "devil", "smiling_imp");
    still("\uD83E\uDD16", "robot", "bot");
    still("\uD83D\uDC31", "cat", "cat_face");
    moving("\uD83D\uDC7B", "ghost", "boo");
    still("\uD83D\uDC80", "skull", "dead");
    moving("\u2764", "heart", "red_heart");
    still("\uD83D\uDC94", "broken", "broken_heart");
    moving("\uD83D\uDD25", "fire", "hot");
    moving("\u2B50", "star");
    moving("\u26A1", "lightning", "zap");
    still("\uD83D\uDC4D", "top", "thumbsup", "+1");
    still("\uD83D\uDC4E", "flop", "thumbsdown", "-1");
    moving("\uD83D\uDC4B", "wave", "hi", "hello");
    moving("\uD83C\uDF89", "party", "tada");
    still("\uD83D\uDC51", "crown", "king");
    still("\uD83C\uDFC6", "trophy", "win");
    moving("\uD83D\uDC8E", "diamond", "gem");
    moving("\u2694", "swords", "crossed_swords", "pvp");
    still("\uD83C\uDF38", "blossom", "cherry_blossom", "flower");
    moving("\uD83C\uDFB5", "music", "musical_note");
    still("\uD83D\uDCAF", "100", "hundred_points");
    moving("\uD83E\uDD73", "partyface", "partying");
    moving("\uD83E\uDD2F", "mindblown", "exploding_head", "boom");
    moving("\uD83D\uDE35", "dizzy", "confused");
    moving("\uD83D\uDE80", "rocket");
    moving("\u2728", "sparkles", "magic");
    moving("\uD83D\uDCA3", "bomb", "tnt");
    moving("\uD83E\uDE99", "coin", "money");
    moving("\uD83D\uDD14", "bell", "ring");
    moving("\u2744", "snow", "snowflake");
    moving("\uD83C\uDF81", "gift", "present");
  }

  private EmojiCatalog() {
  }

  private static void still(String common, String... names) {
    add(common, 1, names);
  }

  private static void moving(String common, String... names) {
    add(common, MOVING_PICTURES, names);
  }

  private static void add(String common, int pictures, String... names) {
    Emoji emoji = new Emoji((char) (FIRST_SIGN + ALL.size()), common, pictures, List.of(names));
    ALL.add(emoji);
    for (String name : names) {
      BY_NAME.put(name, emoji);
    }
  }

  public static List<Emoji> all() {
    return List.copyOf(ALL);
  }

  /** The emoji that this character stands for, or null for a normal character. */
  public static Emoji of(char sign) {
    int index = sign - FIRST_SIGN;
    return index >= 0 && index < ALL.size() ? ALL.get(index) : null;
  }

  /** The emoji for a word such as fire or :fire:, or for a pasted emoji. Null if there is none. */
  public static Emoji typed(String word) {
    String encoded = encode(":" + word.replace(":", "") + ":").replace(":", "");
    return encoded.length() == 1 ? of(encoded.charAt(0)) : null;
  }

  /** Emojis with a name that starts like this. */
  public static List<Emoji> search(String query) {
    List<Emoji> found = new ArrayList<>();
    for (Emoji emoji : ALL) {
      if (emoji.startsWith(query)) {
        found.add(emoji);
      }
    }
    return found;
  }

  /** Replaces names such as :happy: and pasted emojis with their private characters. */
  public static String encode(String text) {
    String pasted = text;
    for (Emoji emoji : ALL) {
      pasted = pasted.replace(emoji.common, String.valueOf(emoji.sign));
    }
    pasted = pasted.replace(COLOR_MARK, "");
    StringBuilder encoded = new StringBuilder();
    int position = 0;
    while (position < pasted.length()) {
      int end = pasted.charAt(position) == ':' ? pasted.indexOf(':', position + 1) : -1;
      Emoji emoji = end < 0 ? null : BY_NAME.get(pasted.substring(position + 1, end).toLowerCase(Locale.ROOT));
      encoded.append(emoji == null ? pasted.charAt(position) : emoji.sign);
      position = emoji == null ? position + 1 : end + 1;
    }
    return encoded.toString();
  }

  /** The beginning of a name after a colon at the end of the text, or null if nobody is typing a name there. */
  public static String openName(String text) {
    int colon = text.lastIndexOf(':');
    if (colon < 0 || colon > 0 && text.charAt(colon - 1) != ' ' && of(text.charAt(colon - 1)) == null) {
      return null;
    }
    String name = text.substring(colon + 1).toLowerCase(Locale.ROOT);
    for (int i = 0; i < name.length(); i++) {
      char character = name.charAt(i);
      if (!Character.isLetterOrDigit(character) && character != '_' && character != '+' && character != '-') {
        return null;
      }
    }
    return name;
  }
}
