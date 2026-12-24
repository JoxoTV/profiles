import net.crossprofiles.core.client.DailyStreak;

/** Headless check for consecutive login days and a missed-day reset to 0. */
public final class StreakCheck {

  public static void main(String[] args) {
    check(DailyStreak.next(0, null, "2026-12-22", "2026-12-21") == 1, "first login starts at 1");
    check(DailyStreak.next(1, "2026-12-21", "2026-12-22", "2026-12-21") == 2, "consecutive day increments");
    check(DailyStreak.next(2, "2026-12-22", "2026-12-22", "2026-12-21") == 2, "same day stays unchanged");
    check(DailyStreak.next(4, "2026-12-19", "2026-12-22", "2026-12-21") == 0, "missed day resets to 0");
    check(DailyStreak.next(0, "2026-12-22", "2026-12-22", "2026-12-21") == 0, "reset streak stays 0 for the rest of that day");
    System.out.println("StreakCheck ok");
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
