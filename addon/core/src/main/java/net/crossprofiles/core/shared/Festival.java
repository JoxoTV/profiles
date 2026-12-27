package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The three festivals of the year. Their dates come from the {@link Season}, and everything else about them stands here, so the
 * addon, the server, and the website always agree. A festival has one or more parts, and every part gives coins once a year.
 */
public enum Festival {
  /** A calendar with 24 doors. Doors that somebody has missed can be opened until the last day. */
  CHRISTMAS(Season.CHRISTMAS, 24, 20),
  /** One reward for the three days around the turn of the year. */
  NEW_YEAR(Season.NEW_YEAR, 1, 100),
  /** Five hidden eggs. */
  EASTER(Season.EASTER, 5, 20);

  private static final int SAINT_NICHOLAS = 6;
  private static final int LAST_DOOR = 24;
  /** What an edition is called that JoxoTV starts to look at it, so it never mixes with a real one. */
  private static final String TRIAL = "-trial";

  private final Season season;
  private final int parts;
  private final int coins;

  Festival(Season season, int parts, int coins) {
    this.season = season;
    this.parts = parts;
    this.coins = coins;
  }

  public Season season() {
    return this.season;
  }

  public String key() {
    return this.season.key();
  }

  /** Doors, eggs, or 1. They count from 1. */
  public int parts() {
    return this.parts;
  }

  /** Coins of one part. */
  public int reward(int part) {
    if (this == CHRISTMAS && part == SAINT_NICHOLAS) {
      return 50;
    }
    return this == CHRISTMAS && part == LAST_DOOR ? 100 : this.coins;
  }

  public int total() {
    int sum = 0;
    for (int part = 1; part <= this.parts; part++) {
      sum += this.reward(part);
    }
    return sum;
  }

  /** The festival with this key, or null. */
  public static Festival of(String key) {
    for (Festival festival : values()) {
      if (festival.key().equals(key)) {
        return festival;
      }
    }
    return null;
  }

  /** The festival that runs on this day, or null. New Year goes first, because it is the shortest one. */
  public static Festival on(LocalDate day) {
    for (Festival festival : new Festival[] {NEW_YEAR, EASTER, CHRISTMAS}) {
      if (festival.season.open(day)) {
        return festival;
      }
    }
    return null;
  }

  /**
   * Name of the edition that runs on this day, for example christmas-2026, or null. The turn of the year belongs to one edition.
   *
   * @param trial JoxoTV has started it to look at it
   */
  public String edition(LocalDate day, boolean trial) {
    return this.season.open(day) ? this.key() + "-" + this.season.next(day).getYear() + (trial ? TRIAL : "") : null;
  }

  /** The day from which on a part can be opened, in the edition that runs on this day or comes next. */
  public LocalDate opensOn(int part, LocalDate day) {
    LocalDate first = this.season.next(day);
    return this == CHRISTMAS ? first.plusDays(part - 1L) : first;
  }

  public boolean open(int part, LocalDate day) {
    return part >= 1 && part <= this.parts && this.season.open(day) && !day.isBefore(this.opensOn(part, day));
  }

  /** The parts that somebody has already opened in this edition. */
  public List<Integer> opened(Map<String, List<Integer>> progress, LocalDate day, boolean trial) {
    String edition = this.edition(day, trial);
    return edition == null ? List.of() : progress.getOrDefault(edition, List.of());
  }

  /** Whether something of this festival waits for the player. */
  public boolean waits(Map<String, List<Integer>> progress, LocalDate day, boolean trial) {
    List<Integer> opened = this.opened(progress, day, trial);
    for (int part = 1; part <= this.parts; part++) {
      if (this.open(part, day) && !opened.contains(part)) {
        return true;
      }
    }
    return false;
  }

  /** Opens a part. Returns its coins, or 0 if it is still closed or was opened before. */
  public int claim(Map<String, List<Integer>> progress, int part, LocalDate day, boolean trial) {
    if (!this.open(part, day) || this.opened(progress, day, trial).contains(part)) {
      return 0;
    }
    progress.computeIfAbsent(this.edition(day, trial), ignored -> new ArrayList<>()).add(part);
    return this.reward(part);
  }

  /** Everything in the shop that is only there during this festival. */
  public List<Present> items() {
    List<Present> items = new ArrayList<>();
    for (Catalog catalog : Catalog.values()) {
      for (ShopItem item : catalog.items()) {
        if (item.season() == this.season) {
          items.add(new Present(catalog, item));
        }
      }
    }
    return items;
  }

  /** Words that players can type after /profile, in all languages. */
  public List<String> words() {
    return switch (this) {
      case CHRISTMAS -> List.of("weihnachten", "christmas", "xmas", "advent", "noel", "święta", "swieta", "noël", "navidad", "jul", "kerst", "kerstmis", "natal");
      case NEW_YEAR -> List.of("silvester", "newyear", "new-year", "yılbaşı", "yilbasi", "sylwester", "nouvelan", "nouvel-an", "nochevieja", "nytår", "nytaar", "nyår", "nyar", "oudjaar", "anonovo", "ano-novo");
      case EASTER -> List.of("ostern", "easter", "paskalya", "wielkanoc", "pâques", "paques", "pascua", "påske", "paaske", "påsk", "pask", "pasen", "páscoa", "pascoa");
    };
  }

  /** The festival that belongs to a typed word, or null. */
  public static Festival typed(String word) {
    for (Festival festival : values()) {
      if (word != null && festival.words().contains(word.toLowerCase(Locale.ROOT))) {
        return festival;
      }
    }
    return null;
  }
}
