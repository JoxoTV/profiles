package net.crossprofiles.core.client;

/**
 * Daily login streak.
 * A consecutive calendar day adds one. Missing at least one full day resets the streak to 0.
 */
public final class DailyStreak {

  private DailyStreak() {
  }

  public static int next(int streak, String lastDate, String today, String yesterday) {
    if (today == null || today.isEmpty()) {
      return streak;
    }
    if (today.equals(lastDate)) {
      return streak;
    }
    if (lastDate == null || lastDate.isEmpty()) {
      return 1;
    }
    if (yesterday != null && yesterday.equals(lastDate)) {
      return streak + 1;
    }
    return 0;
  }
}
