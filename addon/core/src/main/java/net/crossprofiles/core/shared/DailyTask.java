package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Small tasks that earn coins. Every day, three of them are open, and they are the same for everybody. */
public enum DailyTask {
  /** Look at the profiles of different players. */
  VISIT(3, 15),
  COMMENT(1, 10),
  /** Minutes on a server without standing around. */
  PLAY(30, 20),
  BIO(1, 10),
  TRY_ON(3, 10),
  MARATHON(60, 30);

  public static final int PER_DAY = 3;

  private final int goal;
  private final int coins;
  private final String key = this.name().toLowerCase(Locale.ROOT);

  DailyTask(int goal, int coins) {
    this.goal = goal;
    this.coins = coins;
  }

  public int goal() {
    return this.goal;
  }

  public int coins() {
    return this.coins;
  }

  public String key() {
    return this.key;
  }

  /** The task with this key, or null. */
  public static DailyTask of(String key) {
    for (DailyTask task : values()) {
      if (task.key.equals(key)) {
        return task;
      }
    }
    return null;
  }

  /** The three tasks of a day. The next day starts with the next task. */
  public static List<DailyTask> of(LocalDate day) {
    List<DailyTask> tasks = new ArrayList<>();
    int first = Math.floorMod(day.toEpochDay(), values().length);
    for (int i = 0; i < PER_DAY; i++) {
      tasks.add(values()[(first + i) % values().length]);
    }
    return tasks;
  }
}
