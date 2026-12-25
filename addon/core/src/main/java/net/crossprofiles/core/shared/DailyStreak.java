package net.crossprofiles.core.shared;

import java.time.LocalDate;

/** Daily login streak. It starts at 0, and a consecutive day adds one. Missing at least one full day resets it to 0. */
public final class DailyStreak {

  private DailyStreak() {
  }

  /** @param lastDate last day with a login, or null before the first one */
  public static int next(int streak, LocalDate lastDate, LocalDate today) {
    if (lastDate == null) {
      return 0;
    }
    if (lastDate.equals(today)) {
      return streak;
    }
    return lastDate.equals(today.minusDays(1)) ? streak + 1 : 0;
  }

  /** @param lastDate stored date in the form 2026-12-24, or an empty text */
  public static int next(int streak, String lastDate, LocalDate today) {
    return next(streak, lastDate == null || lastDate.isEmpty() ? null : LocalDate.parse(lastDate), today);
  }
}
