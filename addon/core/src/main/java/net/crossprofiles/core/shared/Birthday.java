package net.crossprofiles.core.shared;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.temporal.ChronoUnit;

/** Day on which a player gets the birthday badge and a message. The addon never asks for the year, so nobody can tell how old somebody is. */
public final class Birthday {

  /** Somebody who could change the day all the time would have the badge every day. */
  private static final int DAYS_BETWEEN_CHANGES = 300;

  private Birthday() {
  }

  /** Reads a day such as 24.12. or 24/12. Returns it as 12-24, or null if there is no such day. */
  public static String parse(String typed) {
    String[] parts = typed == null ? new String[0] : typed.trim().split("[./]");
    if (parts.length != 2 || !parts[0].matches("[0-9]{1,2}") || !parts[1].matches("[0-9]{1,2}")) {
      return null;
    }
    try {
      return MonthDay.of(Integer.parseInt(parts[1]), Integer.parseInt(parts[0])).toString().substring(2);
    } catch (DateTimeException exception) {
      return null;
    }
  }

  public static boolean isToday(String birthday, LocalDate today) {
    if (birthday == null || birthday.isEmpty()) {
      return false;
    }
    // Who was born on February 29 celebrates on February 28 in all other years.
    return MonthDay.parse("--" + birthday).atYear(today.getYear()).equals(today);
  }

  /**
   * Whether somebody has had a birthday since they entered it. Who does not play on that day gets the badge later.
   *
   * @param enteredOn day on which they entered it, for example 2026-12-24
   */
  public static boolean celebrated(String birthday, String enteredOn, LocalDate today) {
    if (birthday == null || birthday.isEmpty() || enteredOn == null || enteredOn.isEmpty()) {
      return false;
    }
    LocalDate since = LocalDate.parse(enteredOn);
    for (int year = since.getYear(); year <= today.getYear(); year++) {
      LocalDate day = MonthDay.parse("--" + birthday).atYear(year);
      if (!day.isBefore(since) && !day.isAfter(today)) {
        return true;
      }
    }
    return false;
  }

  /** The day as players type it, for example 24.12. */
  public static String typed(String birthday) {
    return birthday == null || birthday.isEmpty() ? "" : birthday.substring(3) + "." + birthday.substring(0, 2) + ".";
  }

  /** @param changedOn day of the last change, for example 2026-12-24, or an empty text before the first one */
  public static boolean canChange(String changedOn, LocalDate today) {
    return changedOn == null || changedOn.isEmpty() || ChronoUnit.DAYS.between(LocalDate.parse(changedOn), today) >= DAYS_BETWEEN_CHANGES;
  }
}
