package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.time.Month;
import java.util.Locale;
import java.util.Map;

/** Time of the year in which the shops have special things. Who buys them can wear them forever. */
public enum Season {
  NEW_YEAR,
  EASTER,
  CHRISTMAS;

  private final String key = this.name().toLowerCase(Locale.ROOT);

  public String key() {
    return this.key;
  }

  /** First day of the season that starts in this year. */
  private LocalDate from(int year) {
    return switch (this) {
      case NEW_YEAR -> LocalDate.of(year, Month.DECEMBER, 30);
      case EASTER -> easterSunday(year).minusWeeks(2);
      case CHRISTMAS -> LocalDate.of(year, Month.DECEMBER, 1);
    };
  }

  /** Last day of the season that starts in this year. */
  private LocalDate to(int year) {
    return switch (this) {
      case NEW_YEAR -> LocalDate.of(year + 1, Month.JANUARY, 1);
      case EASTER -> easterSunday(year).plusDays(1);
      case CHRISTMAS -> LocalDate.of(year, Month.DECEMBER, 26);
    };
  }

  /** First day of the season that runs on this day, or of the next one. */
  public LocalDate next(LocalDate day) {
    for (int year = day.getYear() - 1; ; year++) {
      if (!day.isAfter(this.to(year))) {
        return this.from(year);
      }
    }
  }

  /** Last day of the season that runs on this day, or of the next one. */
  public LocalDate nextEnd(LocalDate day) {
    for (int year = day.getYear() - 1; ; year++) {
      if (!day.isAfter(this.to(year))) {
        return this.to(year);
      }
    }
  }

  public boolean open(LocalDate day) {
    return this.lastDay(day) != null;
  }

  /** Last day of the season that runs on this day, or null if it does not run. */
  public LocalDate lastDay(LocalDate day) {
    for (int year = day.getYear() - 1; year <= day.getYear(); year++) {
      if (!day.isBefore(this.from(year)) && !day.isAfter(this.to(year))) {
        return this.to(year);
      }
    }
    return null;
  }

  /**
   * Whether something can be bought today.
   *
   * @param season season of the thing, or null if it is always there
   * @param changed seasons that are switched on or off by hand, by their keys
   */
  public static boolean open(Season season, LocalDate day, Map<String, Boolean> changed) {
    if (season == null) {
      return true;
    }
    Boolean byHand = changed == null ? null : changed.get(season.key);
    return byHand == null ? season.open(day) : byHand;
  }

  /** Rule of Gauss for the calendar that is used today. */
  static LocalDate easterSunday(int year) {
    int moon = year % 19;
    int century = year / 100;
    int rest = year % 100;
    int shift = (19 * moon + century - century / 4 - (century - (century + 8) / 25 + 1) / 3 + 15) % 30;
    int week = (32 + 2 * (century % 4) + 2 * (rest / 4) - shift - rest % 4) % 7;
    int days = shift + week - 7 * ((moon + 11 * shift + 22 * week) / 451) + 114;
    return LocalDate.of(year, days / 31, days % 31 + 1);
  }
}
