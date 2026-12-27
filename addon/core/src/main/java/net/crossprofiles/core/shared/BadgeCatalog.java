package net.crossprofiles.core.shared;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Badges in the box below the player head. The pictures come from Awards.java in tools/art. */
public final class BadgeCatalog {

  /** How hard a badge is to get. */
  public enum Rarity {
    COMMON, UNCOMMON, RARE, EPIC, LEGENDARY, MYTHIC, UNIQUE
  }

  /** How players get a badge. */
  public enum Way {
    /** Follows from the rank or the found bugs, and goes away with them. */
    FOLLOWS,
    /** Comes by itself after a goal, and stays forever. JoxoTV can give it earlier. */
    EARNED,
    /** JoxoTV gives it. */
    GIVEN
  }

  /** Look and text of a badge that JoxoTV made for a player. */
  public record Custom(EmojiCatalog.Emoji emoji, String text) {
  }

  /**
   * One badge with the size of its picture in the box.
   *
   * @param typed English and German name in commands. The list is empty if nobody can give the badge away
   * @param custom only for badges that JoxoTV made, otherwise null
   */
  public record Badge(String id, float width, float height, Rarity rarity, Way way, List<String> typed, Custom custom) {

    public String file() {
      return "badge_" + this.id + ".png";
    }
  }

  /** Badges side by side in the box. With more of them, the box can be scrolled. */
  public static final int VISIBLE = 5;
  /** Everybody who uses Profiles up to and including March 1, 2027 (German time) gets OG. Later nobody can get it. */
  public static final Instant OG_ENDS = Instant.parse("2027-03-01T23:00:00Z");
  public static final String OG = "og";
  /** Comes with the rank and cannot be given to anybody. */
  public static final String STAFF = "staff";

  /** Longest text of a badge that JoxoTV made. */
  public static final int CUSTOM_LENGTH = 24;
  /** Signs that such a text can have next to letters and digits. */
  private static final String CUSTOM_SIGNS = " .,:;!?'\"&+-*/=_#%()";
  /** Their ids look like custom:fire:Best builder. */
  private static final String CUSTOM = "custom";

  /** Goals of the badges that players earn. */
  public static final int CHATTERBOX_COMMENTS = 100;
  public static final int FLAME_DAYS = 30;
  public static final int FRIENDS = 10;
  public static final int NIGHT_MINUTES = 60;
  public static final int ANNIVERSARY_DAYS = 365;
  public static final int UNSTOPPABLE_DAYS = 100;
  public static final int EXPLORED_PROFILES = 100;
  public static final int SERVERS = 10;
  public static final int MORNING_MINUTES = 60;
  public static final int BUSY_TASKS = 50;
  public static final int SAVED_COINS = 10_000;
  public static final int PERFECT_DAYS = 7;
  public static final int VISITORS = 500;
  public static final int MET_PETS = 5;
  public static final int SAME_LOOK_DAYS = 30;

  private static final String CHATTERBOX = "chatterbox";
  private static final String FLAME = "flame";
  private static final String FAVORITE = "favorite";
  private static final String COLLECTOR = "collector";
  private static final String ANNIVERSARY = "anniversary";
  private static final String FRIENDLY = "friends";
  private static final String NIGHT_OWL = "nightowl";
  private static final String BIRTHDAY = "birthday";
  private static final String UNSTOPPABLE = "unstoppable";
  private static final String EXPLORER = "explorer";
  public static final String GLOBETROTTER = "globetrotter";
  private static final String VETERAN = "veteran";
  private static final String EARLY_BIRD = "earlybird";
  private static final String BUSY_BEE = "busybee";
  private static final String SAVER = "saver";
  private static final String MIDNIGHT = "midnight";
  private static final String PERFECT_WEEK = "perfectweek";
  private static final String BEST_FRIENDS = "bestfriends";
  private static final String GENEROUS = "generous";
  private static final String FAMOUS = "famous";
  private static final String BUG_HUNTER = "bughunter";
  private static final String COMPASS = "compass";
  private static final String PET_FRIEND = "petfriend";
  private static final String FROZEN = "frozen";
  private static final String COZY = "cozy";
  /** Badges with levels. A new level replaces the old one, so nobody wears two of the same row. */
  private static final List<String> ROWS = List.of("favorite", "veteran", "generous", "bughunter");
  /** Reputation for the hearts. */
  private static final int[] FAVORITE_LEVELS = {100, 500, 1000, 5000, 10_000};
  /** Hours for the medals of copper, iron, gold, diamond, and netherite. */
  private static final int[] VETERAN_LEVELS = {10, 50, 100, 250, 500};
  /** Given presents for the parcel, the three boxes, and the one full of stars. */
  private static final int[] GENEROUS_LEVELS = {1, 5, 10, 20, 50};
  /** Found bugs for the gray, the green, the golden, and the rainbow level. */
  private static final int[] BUG_HUNTER_LEVELS = {1, 5, 10, 20};

  private static final List<Badge> ALL = List.of(
      new Badge(OG, 12.0F, 7.0F, Rarity.RARE, Way.GIVEN, List.of("OG"), null),
      square(STAFF, Rarity.LEGENDARY, Way.FOLLOWS),
      square("champion", Rarity.MYTHIC, Way.GIVEN, "Champion"),
      square("designer", Rarity.LEGENDARY, Way.GIVEN, "Designer"),
      square("creator", Rarity.EPIC, Way.GIVEN, "Creator"),
      square("beta", Rarity.EPIC, Way.GIVEN, "Beta"),
      square(COLLECTOR, Rarity.MYTHIC, Way.EARNED, "Collector", "Sammler"),
      square(FAMOUS, Rarity.LEGENDARY, Way.EARNED, "Famous", "Berühmt"),
      square(UNSTOPPABLE, Rarity.LEGENDARY, Way.EARNED, "Unstoppable", "Unaufhaltsam"),
      square(ANNIVERSARY, Rarity.LEGENDARY, Way.EARNED, "Anniversary", "Jubiläum"),
      square(MIDNIGHT, Rarity.EPIC, Way.EARNED, "New-Year", "Silvester"),
      square(PERFECT_WEEK, Rarity.EPIC, Way.EARNED, "Perfect-Week", "Perfekte-Woche"),
      square(SAVER, Rarity.EPIC, Way.EARNED, "Piggy-Bank", "Sparschwein"),
      square(FLAME, Rarity.RARE, Way.EARNED, "Flame", "Dauerbrenner"),
      square(BEST_FRIENDS, Rarity.RARE, Way.EARNED, "Best-Friends", "Herzensfreunde"),
      square(EXPLORER, Rarity.RARE, Way.EARNED, "Explorer", "Entdecker"),
      square(GLOBETROTTER, Rarity.RARE, Way.EARNED, "Globetrotter", "Weltenbummler"),
      square(BUSY_BEE, Rarity.RARE, Way.EARNED, "Busy-Bee", "Fleißige-Biene"),
      square(CHATTERBOX, Rarity.UNCOMMON, Way.EARNED, "Chatterbox", "Plaudertasche"),
      square(FRIENDLY, Rarity.UNCOMMON, Way.EARNED, "Friends", "Freundeskreis"),
      square(NIGHT_OWL, Rarity.UNCOMMON, Way.EARNED, "Night-Owl", "Nachteule"),
      square(EARLY_BIRD, Rarity.UNCOMMON, Way.EARNED, "Early-Bird", "Frühaufsteher"),
      square(BIRTHDAY, Rarity.RARE, Way.EARNED, "Birthday", "Geburtstag"),
      square(FROZEN, Rarity.RARE, Way.EARNED, "Frozen", "Eingefroren"),
      square(PET_FRIEND, Rarity.RARE, Way.EARNED, "Pet-Friend", "Tierfreund"),
      square(COMPASS, Rarity.COMMON, Way.EARNED, "Compass", "Kompass"),
      square(COZY, Rarity.COMMON, Way.EARNED, "Cozy", "Gemütlich"),
      square(FAVORITE + 1, Rarity.COMMON, Way.EARNED, "Likeable", "Sympathisch"),
      square(FAVORITE + 2, Rarity.RARE, Way.EARNED, "Popular", "Beliebt"),
      square(FAVORITE + 3, Rarity.EPIC, Way.EARNED, "Favorite", "Publikumsliebling"),
      square(FAVORITE + 4, Rarity.LEGENDARY, Way.EARNED, "King-of-Hearts", "Herzkönig"),
      square(FAVORITE + 5, Rarity.MYTHIC, Way.EARNED, "Legend-of-Hearts", "Herzlegende"),
      square(VETERAN + 1, Rarity.COMMON, Way.EARNED, "Copper-Veteran", "Urgestein-Kupfer"),
      square(VETERAN + 2, Rarity.RARE, Way.EARNED, "Iron-Veteran", "Urgestein-Eisen"),
      square(VETERAN + 3, Rarity.EPIC, Way.EARNED, "Golden-Veteran", "Urgestein-Gold"),
      square(VETERAN + 4, Rarity.LEGENDARY, Way.EARNED, "Diamond-Veteran", "Urgestein-Diamant"),
      square(VETERAN + 5, Rarity.MYTHIC, Way.EARNED, "Netherite-Veteran", "Urgestein-Netherit"),
      square(GENEROUS + 1, Rarity.COMMON, Way.EARNED, "Little-Present", "Kleines-Geschenk"),
      square(GENEROUS + 2, Rarity.UNCOMMON, Way.EARNED, "Gift-Giver", "Schenker"),
      square(GENEROUS + 3, Rarity.RARE, Way.EARNED, "Generous", "Großzügig"),
      square(GENEROUS + 4, Rarity.EPIC, Way.EARNED, "Heart-of-Gold", "Goldherz"),
      square(GENEROUS + 5, Rarity.MYTHIC, Way.EARNED, "Gift-Legend", "Geschenke-Legende"),
      square(BUG_HUNTER + 1, Rarity.COMMON, Way.FOLLOWS),
      square(BUG_HUNTER + 2, Rarity.UNCOMMON, Way.FOLLOWS),
      square(BUG_HUNTER + 3, Rarity.EPIC, Way.FOLLOWS),
      square(BUG_HUNTER + 4, Rarity.MYTHIC, Way.FOLLOWS)
  );

  private BadgeCatalog() {
  }

  private static Badge square(String id, Rarity rarity, Way way, String... typed) {
    return new Badge(id, 8.0F, 8.0F, rarity, way, List.of(typed), null);
  }

  public static List<Badge> all() {
    return ALL;
  }

  /** The badges that JoxoTV can give to somebody, as players type them. The others follow from the rank and the bugs. */
  public static List<String> typedNames(boolean german) {
    List<String> names = new ArrayList<>();
    for (Badge badge : ALL) {
      if (!badge.typed.isEmpty()) {
        names.add(badge.typed.get(german ? badge.typed.size() - 1 : 0));
      }
    }
    return names;
  }

  /** The typed name in its usual spelling, or null for an unknown badge and for one that nobody can give away. */
  public static String typedName(String typed) {
    for (Badge badge : ALL) {
      for (String name : badge.typed) {
        if (typed != null && name.equalsIgnoreCase(typed.trim())) {
          return name;
        }
      }
    }
    return null;
  }

  /** Id in its stored form, or null for an unknown badge and for one that nobody can give away. */
  public static String canonical(String typed) {
    String name = typedName(typed);
    for (Badge badge : ALL) {
      if (name != null && badge.typed.contains(name)) {
        return badge.id;
      }
    }
    Badge custom = custom(typed);
    return custom == null ? null : custom.id;
  }

  // --- badges that JoxoTV makes ---

  /** Id of a badge with this emoji and text. Without a text, it stands for any badge with this emoji. */
  public static String customId(EmojiCatalog.Emoji emoji, String text) {
    StringBuilder clean = new StringBuilder();
    for (char character : text.replaceAll("\\s+", " ").trim().toCharArray()) {
      boolean allowed = Character.isLetterOrDigit(character) || CUSTOM_SIGNS.indexOf(character) >= 0;
      if (allowed && clean.length() < CUSTOM_LENGTH) {
        clean.append(character);
      }
    }
    return CUSTOM + ":" + emoji.name() + ":" + clean.toString().trim();
  }

  /** The badge that belongs to such an id, or null for all others. */
  private static Badge custom(String id) {
    String[] parts = id == null ? new String[0] : id.split(":", 3);
    EmojiCatalog.Emoji emoji = parts.length == 3 && parts[0].equals(CUSTOM) ? EmojiCatalog.typed(parts[1]) : null;
    if (emoji == null) {
      return null;
    }
    String clean = customId(emoji, parts[2]);
    Custom custom = new Custom(emoji, clean.substring(clean.indexOf(':', CUSTOM.length() + 1) + 1));
    return new Badge(clean, 8.0F, 8.0F, Rarity.UNIQUE, Way.GIVEN, List.of(), custom);
  }

  /** A player has one badge for every place. For badges that JoxoTV made, every emoji is a place of its own. */
  public static String place(String id) {
    Badge custom = custom(id);
    return custom == null ? id : customId(custom.custom.emoji, "");
  }

  /** What a player has done so far. Everything that nobody knows stays at 0. */
  public static final class Goals {
    public int commentedProfiles;
    public int streak;
    public int rep;
    public int friends;
    /** Days since the player used Profiles for the first time. */
    public long days;
    public long hours;
    public int coins;
    /** They own everything that is always in the shops. */
    public boolean collected;
    /** They have had a birthday since they entered it. */
    public boolean celebrated;
    public Milestones done = new Milestones();
    /** Two players are the favorite person of each other. Like gifts and visitors, only the backend knows that. */
    public boolean mutual;
    public int gifts;
    public int visitors;
    /** Places of the addon that they have seen, kinds of animals that they have met, and days with the same look. */
    public int places;
    public int met;
    public int lookDays;
    public boolean tutorial;

    /** Takes over the numbers that stand in the extras. */
    public void add(Extras extras, LocalDate today) {
      this.places = extras.places.size();
      this.met = extras.met.size();
      this.lookDays = extras.lookDays(today);
      this.tutorial = extras.tutorial;
    }
  }

  public static List<String> earned(int commentedProfiles, int streak, int rep) {
    Goals goals = new Goals();
    goals.commentedProfiles = commentedProfiles;
    goals.streak = streak;
    goals.rep = rep;
    return earned(goals);
  }

  /** The badges that a player has earned. Who has reached a goal once keeps the badge. */
  public static List<String> earned(Goals goals) {
    List<String> earned = new ArrayList<>();
    addIf(earned, COLLECTOR, goals.collected);
    addIf(earned, FAMOUS, goals.visitors >= VISITORS);
    addIf(earned, UNSTOPPABLE, goals.streak >= UNSTOPPABLE_DAYS);
    addIf(earned, ANNIVERSARY, goals.days >= ANNIVERSARY_DAYS);
    addIf(earned, MIDNIGHT, goals.done.newYear);
    addIf(earned, PERFECT_WEEK, goals.done.perfectDays >= PERFECT_DAYS);
    addIf(earned, SAVER, goals.coins >= SAVED_COINS);
    addIf(earned, FLAME, goals.streak >= FLAME_DAYS);
    addIf(earned, BEST_FRIENDS, goals.mutual);
    addIf(earned, EXPLORER, goals.done.visited.size() >= EXPLORED_PROFILES);
    addIf(earned, GLOBETROTTER, goals.done.servers.size() >= SERVERS);
    addIf(earned, BUSY_BEE, goals.done.tasks >= BUSY_TASKS);
    addIf(earned, CHATTERBOX, goals.commentedProfiles >= CHATTERBOX_COMMENTS);
    addIf(earned, FRIENDLY, goals.friends >= FRIENDS);
    addIf(earned, NIGHT_OWL, goals.done.nightMinutes >= NIGHT_MINUTES);
    addIf(earned, EARLY_BIRD, goals.done.morningMinutes >= MORNING_MINUTES);
    addIf(earned, BIRTHDAY, goals.celebrated);
    addIf(earned, FROZEN, goals.lookDays >= SAME_LOOK_DAYS);
    addIf(earned, PET_FRIEND, goals.met >= MET_PETS);
    addIf(earned, COMPASS, goals.places >= Extras.PLACES.size());
    addIf(earned, COZY, goals.tutorial);
    addLevels(earned, FAVORITE, FAVORITE_LEVELS, goals.rep);
    addLevels(earned, VETERAN, VETERAN_LEVELS, goals.hours);
    addLevels(earned, GENEROUS, GENEROUS_LEVELS, goals.gifts);
    return earned;
  }

  private static void addLevels(List<String> earned, String row, int[] goals, long reached) {
    for (int level = 1; level <= goals.length; level++) {
      addIf(earned, row + level, reached >= goals[level - 1]);
    }
  }

  /** Early versions knew only one heart for reputation. */
  public static String current(String id) {
    return FAVORITE.equals(id) ? FAVORITE + 3 : id;
  }

  private static void addIf(List<String> earned, String badge, boolean reached) {
    if (reached) {
      earned.add(badge);
    }
  }

  /** False once a badge can no longer be given to anybody. Players who already have it keep it. */
  public static boolean available(String id, Instant now) {
    String badge = canonical(id);
    boolean missingText = badge != null && badge.startsWith(CUSTOM + ":") && badge.endsWith(":");
    return badge != null && !missingText && (!badge.equals(OG) || now.isBefore(OG_ENDS));
  }

  /**
   * OG comes by itself, but only to somebody who really uses Profiles in time. Looking at the profile of another player
   * is not enough.
   *
   * @param taken badges that JoxoTV took away
   */
  public static boolean earnsOg(boolean usesProfiles, List<String> kept, List<String> taken, Instant now) {
    return usesProfiles && !kept.contains(OG) && !taken.contains(OG) && available(OG, now);
  }

  /** How many bugs a level of the bug hunter badge needs, or 0 for every other badge. */
  public static int bugGoal(String id) {
    for (int level = 1; level <= BUG_HUNTER_LEVELS.length; level++) {
      if (id.equals(BUG_HUNTER + level)) {
        return BUG_HUNTER_LEVELS[level - 1];
      }
    }
    return 0;
  }

  /**
   * The way to the next level of a badge.
   *
   * @param next id of the next badge, or null for somebody who has reached the last level
   * @param unit what is counted: rep, hours, presents, bugs, or days
   * @param reached never more than the goal
   * @param before goal of the level that the player has
   * @param levels badges of this row, from the first level to the last one
   * @param level how many of them the player has reached
   */
  public record Step(String next, String unit, long reached, int goal, int before, List<String> levels, int level) {

    public long missing() {
      return this.goal - this.reached;
    }

    /** How much of a level is done, from 0 to 1. */
    public double done(int index) {
      return index < this.level ? 1.0D : index > this.level ? 0.0D : (double) Math.max(0L, this.reached - this.before) / Math.max(1, this.goal - this.before);
    }
  }

  /**
   * How far a player is on the way to the next level of a badge, or null if it has no levels, if nobody knows the number, or if the player
   * has not reached any level yet.
   */
  public static Step step(String id, ProfileModels.Profile profile) {
    // JoxoTV wears every badge, so only the real number counts there.
    boolean founder = RankCatalog.isFounderAccount(profile.username);
    if (id.startsWith(FAVORITE)) {
      return step(FAVORITE, FAVORITE_LEVELS, "rep", profile.rep, founder ? "" : id);
    }
    if (id.startsWith(VETERAN)) {
      return step(VETERAN, VETERAN_LEVELS, "hours", profile.playtimeSeconds / 3600L, founder ? "" : id);
    }
    if (id.startsWith(GENEROUS)) {
      return profile.given < 0 ? null : step(GENEROUS, GENEROUS_LEVELS, "presents", profile.given, founder ? "" : id);
    }
    if (id.startsWith(BUG_HUNTER)) {
      return step(BUG_HUNTER, BUG_HUNTER_LEVELS, "bugs", profile.bugs, founder ? "" : id);
    }
    if (id.equals(FLAME) && !profile.badges.contains(UNSTOPPABLE)) {
      return new Step(UNSTOPPABLE, "days", Math.min(profile.streak, UNSTOPPABLE_DAYS), UNSTOPPABLE_DAYS, FLAME_DAYS, List.of(FLAME, UNSTOPPABLE), 1);
    }
    return null;
  }

  /** @param reached never more than the goal */
  public record Progress(int reached, int goal) {
  }

  /** How far a player is on the way to a badge, or null if there is nothing to count or if nobody knows the number. */
  public static Progress progress(String id, ProfileModels.Profile profile, LocalDate today) {
    Extras extras = Extras.clean(profile.extras);
    long hours = profile.playtimeSeconds / 3600L;
    return switch (id) {
      case COMPASS -> counted(extras.places.size(), Extras.PLACES.size());
      case PET_FRIEND -> counted(extras.met.size(), MET_PETS);
      case FROZEN -> counted(extras.lookDays(today), SAME_LOOK_DAYS);
      case COZY -> counted(extras.tutorial ? 1 : 0, 1);
      case FLAME -> counted(profile.streak, FLAME_DAYS);
      case UNSTOPPABLE -> counted(profile.streak, UNSTOPPABLE_DAYS);
      case FAMOUS -> counted(profile.visitors, VISITORS);
      case SAVER -> profile.coins == null ? null : counted(profile.coins, SAVED_COINS);
      case ANNIVERSARY -> profile.since <= 0L ? null : counted(ChronoUnit.DAYS.between(Instant.ofEpochMilli(profile.since), Instant.now()), ANNIVERSARY_DAYS);
      default -> {
        int level = id.isEmpty() ? 0 : Character.digit(id.charAt(id.length() - 1), 10);
        if (level < 1) {
          yield null;
        }
        String row = id.substring(0, id.length() - 1);
        yield switch (row) {
          case FAVORITE -> counted(profile.rep, FAVORITE_LEVELS[level - 1]);
          case VETERAN -> counted(hours, VETERAN_LEVELS[level - 1]);
          case GENEROUS -> profile.given < 0 ? null : counted(profile.given, GENEROUS_LEVELS[level - 1]);
          case BUG_HUNTER -> counted(profile.bugs, BUG_HUNTER_LEVELS[level - 1]);
          default -> null;
        };
      }
    };
  }

  private static Progress counted(long reached, int goal) {
    return new Progress((int) Math.max(0L, Math.min(reached, goal)), goal);
  }

  /** @param worn badge that the player wears. JoxoTV can give a level earlier, and then the next one after it counts */
  private static Step step(String row, int[] goals, String unit, long reached, String worn) {
    int level = 0;
    while (level < goals.length && (reached >= goals[level] || worn.compareTo(row + (level + 1)) >= 0)) {
      level++;
    }
    if (level == 0) {
      return null;
    }
    int goal = goals[Math.min(level, goals.length - 1)];
    List<String> levels = new ArrayList<>();
    for (int i = 1; i <= goals.length; i++) {
      levels.add(row + i);
    }
    return new Step(level == goals.length ? null : row + (level + 1), unit, Math.max(0L, Math.min(reached, goal)), goal, goals[level - 1], levels, level);
  }

  /**
   * What a player shows, in the order of the catalog.
   *
   * @param kept stored badges that the player was given or has earned
   */
  public static List<String> shown(List<String> kept, String username, String rank, int bugs) {
    // JoxoTV wears every badge to check how they look.
    boolean founder = RankCatalog.isFounderAccount(username);
    String bugHunter = bugHunter(bugs);
    List<String> shown = new ArrayList<>();
    for (Badge badge : ALL) {
      boolean follows = badge.id.equals(STAFF) ? RankCatalog.isStaff(rank, username) : badge.id.equals(bugHunter);
      boolean has = badge.way == Way.FOLLOWS ? follows : kept != null && kept.contains(badge.id);
      if (founder || has) {
        shown.add(badge.id);
      }
      if (badge.id.equals(OG) && kept != null) {
        addCustom(shown, kept);
      }
    }
    for (String row : ROWS) {
      String best = "";
      for (String id : shown) {
        best = id.startsWith(row) && id.compareTo(best) > 0 ? id : best;
      }
      String highest = best;
      shown.removeIf(id -> id.startsWith(row) && !id.equals(highest));
    }
    return shown;
  }

  private static void addCustom(List<String> shown, List<String> kept) {
    for (String id : kept) {
      if (custom(id) != null) {
        shown.add(id);
      }
    }
  }

  /** The bug hunter badge for this number of found bugs, or an empty text without any. */
  private static String bugHunter(int bugs) {
    int level = 0;
    while (level < BUG_HUNTER_LEVELS.length && bugs >= BUG_HUNTER_LEVELS[level]) {
      level++;
    }
    return level == 0 ? "" : BUG_HUNTER + level;
  }

  /** The badges with these ids. Unknown ones are left out. */
  public static List<Badge> of(List<String> ids) {
    List<Badge> badges = new ArrayList<>();
    if (ids == null) {
      return badges;
    }
    for (String id : ids) {
      Badge badge = custom(id);
      for (Badge known : ALL) {
        badge = known.id.equals(id) ? known : badge;
      }
      if (badge != null) {
        badges.add(badge);
      }
    }
    return badges;
  }

  /** Highest first badge, so the last one ends at the right side of the box. */
  public static int maxScroll(int badges) {
    return Math.max(0, badges - VISIBLE);
  }
}
