package net.crossprofiles.core.client;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Day on which a comment was written, for example 24.12.2026. */
public final class CommentDate {

  private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.yyyy");

  private CommentDate() {
  }

  /** Empty for comments without a stored time. */
  public static String format(long createdAt, ZoneId zone) {
    return createdAt <= 0L ? "" : DAY.format(Instant.ofEpochMilli(createdAt).atZone(zone));
  }
}
