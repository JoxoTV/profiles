package net.crossprofiles.core.shared;

/** Rules for the text of a comment. Names such as :happy: turn into emojis, and insults are not allowed. */
public final class CommentText {

  private CommentText() {
  }

  /** The text as everybody sees it, without spaces around it and cut to the limit. */
  public static String clean(String message, int maxLength) {
    String text = EmojiCatalog.encode(message == null ? "" : message).strip();
    return text.substring(0, Math.min(text.length(), maxLength)).strip();
  }

  /** Why nobody can post this cleaned text, or null if everything is fine. The translations know the reasons. */
  public static String problem(String text) {
    if (text.isEmpty()) {
      return "empty_comment";
    }
    return InsultFilter.matches(text) ? "insult" : null;
  }
}
