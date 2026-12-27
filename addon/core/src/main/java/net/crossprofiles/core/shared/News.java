package net.crossprofiles.core.shared;

import java.util.List;

/** The news about Profiles. The server sends them in the language of the player. */
public final class News {

  public static final List<String> CATEGORIES = List.of("updates", "development", "events", "announcements", "behind");
  /** Pictures that a post can have. Every one is a small scene out of pixels. */
  public static final List<String> PICTURES = List.of("update", "frames", "pets", "garden", "market", "museum", "badges", "christmas", "new_year", "easter", "team");

  /** One post. In its text, lines with "# " are headlines, and lines with "- " belong to a list. */
  public static final class Post {
    public String id = "";
    public String category = CATEGORIES.get(0);
    public String author = "";
    /** Day in the form 2026-12-31. */
    public String date = "";
    public String picture = PICTURES.get(0);
    public String title = "";
    public String summary = "";
    public String text = "";
  }

  private News() {
  }

  public static String category(String key) {
    return CATEGORIES.contains(key) ? key : CATEGORIES.get(0);
  }

  public static String picture(String key) {
    return PICTURES.contains(key) ? key : PICTURES.get(0);
  }
}
