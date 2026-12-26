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
    /** When it ends, 0 for somebody who can write, or -1 without an end. */
    public long muted;
    public long banned;
    /** Whether the player belongs to the team, so nothing of this is possible. */
    public boolean team;
  }

  public static final class People {
    public List<Person> players = List.of();
    public int page;
    public int pages = 1;
  }

  private Moderation() {
  }
}
