package net.crossprofiles.core.shared;

import java.util.List;

/** Answers of the server for moderators. */
public final class Moderation {

  /** One comment, or the answer to one. */
  public static final class Line {
    public String id = "";
    public String author = "";
    public String authorUuid = "";
    public String profile = "";
    public String profileUuid = "";
    public String message = "";
    public int rep;
    public long at;
    public boolean deleted;
    public boolean answer;
  }

  public static final class Page {
    public List<Line> comments = List.of();
    public int page;
    public int pages = 1;
  }

  public static final class Person {
    public String uuid = "";
    public String name = "";
    public String bio = "";
  }

  private Moderation() {
  }
}
