package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What a player has done and picked up today. It is stored as it is, and the addon shows the same data. */
public final class Daily {

  private static final int BASE = 10;
  private static final int PER_DAY = 2;
  private static final int LONGEST = 20;

  /** The day that the progress belongs to, for example 2026-12-24. */
  public String day = "";
  /** The last day on which the player picked up the reward. */
  public String rewardedOn = "";
  public Map<String, Integer> progress = new HashMap<>();
  /** Tasks whose coins the player already has. */
  public List<String> paid = new ArrayList<>();
  /** Profiles that the player has already looked at today. Each of them counts once. */
  public List<String> visited = new ArrayList<>();

  /** Coins of the daily reward. A long streak gives more, up to 50. */
  public static int reward(int streak) {
    return BASE + PER_DAY * Math.max(0, Math.min(LONGEST, streak));
  }

  /** On a new day, everything starts from the beginning. */
  public void begin(LocalDate today) {
    if (!today.toString().equals(this.day)) {
      this.day = today.toString();
      this.progress = new HashMap<>();
      this.paid = new ArrayList<>();
      this.visited = new ArrayList<>();
    }
  }

  public List<DailyTask> tasks() {
    return this.day.isEmpty() ? List.of() : DailyTask.of(LocalDate.parse(this.day));
  }

  public boolean rewardOpen() {
    return !this.day.isEmpty() && !this.day.equals(this.rewardedOn);
  }

  /** How far the player is, never more than the goal. */
  public int done(DailyTask task) {
    return Math.min(task.goal(), this.progress.getOrDefault(task.key(), 0));
  }

  public boolean paid(DailyTask task) {
    return this.paid.contains(task.key());
  }

  /** The task is done, and its coins wait for the player. */
  public boolean open(DailyTask task) {
    return this.tasks().contains(task) && !this.paid(task) && this.done(task) >= task.goal();
  }

  public boolean anythingOpen() {
    if (this.rewardOpen()) {
      return true;
    }
    for (DailyTask task : this.tasks()) {
      if (this.open(task)) {
        return true;
      }
    }
    return false;
  }

  public void add(DailyTask task, int amount) {
    this.progress.merge(task.key(), amount, Integer::sum);
  }

  /** Counts a visited profile, but only once a day. */
  public void visit(String profile) {
    if (!this.visited.contains(profile)) {
      this.visited.add(profile);
      this.add(DailyTask.VISIT, 1);
    }
  }

  /** Picks up the reward. Returns the coins, or 0 if there is nothing to pick up. */
  public int claimReward(int streak) {
    if (!this.rewardOpen()) {
      return 0;
    }
    this.rewardedOn = this.day;
    return reward(streak);
  }

  /** Picks up the coins of a task. Returns 0 if it is not done yet or already paid. */
  public int claim(DailyTask task) {
    if (task == null || !this.open(task)) {
      return 0;
    }
    this.paid.add(task.key());
    return task.coins();
  }
}
