package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** What a player has done since the beginning, as far as badges need it. It is stored as it is. */
public final class Milestones {

  private static final int NIGHT_ENDS = 5;
  private static final int MORNING_ENDS = 8;
  /** So many minutes after midnight, somebody still counts as being there for the new year. */
  private static final int NEW_YEAR_MINUTES = 5;

  /** Different profiles that the player has looked at. */
  public List<String> visited = new ArrayList<>();
  /** Short numbers that stand for the different servers. Nobody can read their addresses from them. */
  public List<String> servers = new ArrayList<>();
  public int nightMinutes;
  public int morningMinutes;
  public boolean newYear;
  /** Tasks whose coins the player has picked up. */
  public int tasks;
  /** Days in a row with all three tasks, and the last one of them. */
  public int perfectDays;
  public String perfectOn = "";

  /** Counts minutes on a server that have just passed. */
  public void play(int minutes, LocalDateTime now) {
    LocalTime time = now.toLocalTime();
    if (time.getHour() < NIGHT_ENDS) {
      this.nightMinutes += minutes;
    } else if (time.getHour() < MORNING_ENDS) {
      this.morningMinutes += minutes;
    }
  }

  /** Somebody is on a server at this moment. */
  public void present(LocalDateTime now) {
    this.newYear |= now.getMonth() == Month.JANUARY && now.getDayOfMonth() == 1 && now.getHour() == 0 && now.getMinute() < NEW_YEAR_MINUTES;
  }

  public void visit(String profile) {
    remember(this.visited, profile, BadgeCatalog.EXPLORED_PROFILES);
  }

  /** Counts a server by its address. Different entrances of the same server count once. */
  public void join(String host) {
    String[] parts = host.toLowerCase(Locale.ROOT).replaceAll("\\.+$", "").split("\\.");
    boolean numbers = parts.length > 0 && parts[parts.length - 1].matches("\\d+");
    String name = numbers || parts.length < 3 ? String.join(".", parts) : parts[parts.length - 2] + "." + parts[parts.length - 1];
    remember(this.servers, Integer.toHexString(name.hashCode()), BadgeCatalog.SERVERS);
  }

  private static void remember(List<String> known, String entry, int enough) {
    if (known.size() < enough && !known.contains(entry)) {
      known.add(entry);
    }
  }

  /**
   * The player has picked up the coins of a task.
   *
   * @param all true if it was the last one of the day
   */
  public void finish(LocalDate day, boolean all) {
    this.tasks++;
    if (all && !this.perfectOn.equals(day.toString())) {
      this.perfectDays = this.perfectOn.equals(day.minusDays(1).toString()) ? this.perfectDays + 1 : 1;
      this.perfectOn = day.toString();
    }
  }
}
