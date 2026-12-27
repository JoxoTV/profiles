package net.crossprofiles.core.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** One animal of a player with everything it has learned. It is stored as it is, and it never loses anything. */
public final class Pet {

  /** How an animal looks at its level. */
  public enum Stage {
    BABY(1),
    YOUNG(10),
    ADULT(25),
    SPECIAL(40),
    MASTER(50);

    private final int from;

    Stage(int from) {
      this.from = from;
    }

    /** First level with this look. */
    public int from() {
      return this.from;
    }

    public String key() {
      return this.name().toLowerCase(Locale.ROOT);
    }

    static Stage at(int level) {
      Stage reached = BABY;
      for (Stage stage : values()) {
        reached = level >= stage.from ? stage : reached;
      }
      return reached;
    }
  }

  public static final int TOP_LEVEL = 50;
  public static final int NAME_LENGTH = 16;
  /** What it likes to do. This only changes how it moves. */
  public static final List<String> MOODS = List.of("playful", "sleepy", "curious", "shy", "brave", "cozy");
  /** Small goals of every animal, in the order of the window. */
  public static final List<String> FEATS = List.of("level_up", "evolved", "stroked", "color", "item", "level_25", "level_50");
  private static final int STROKES = 10;
  private static final int BASE = 20;
  private static final int PER_LEVEL = 6;

  /** Name from the player, or an empty text. */
  public String name = "";
  public int xp;
  public String color = "";
  /** Key of the {@link PetItem} that it wears, or an empty text. */
  public String item = "";
  public String mood = MOODS.get(0);
  /** How often somebody has stroked it. */
  public int strokes;
  /** The day on which it came to the player. */
  public String since = "";
  public List<String> feats = new ArrayList<>();

  /** Points that lead from this level to the next one. A minute of playing is one point. */
  public static int needed(int level) {
    return BASE + PER_LEVEL * level;
  }

  /** All points that a level needs from the beginning. */
  public static int points(int level) {
    int sum = 0;
    for (int below = 1; below < level; below++) {
      sum += needed(below);
    }
    return sum;
  }

  public int level() {
    int level = 1;
    int left = this.xp;
    while (level < TOP_LEVEL && left >= needed(level)) {
      left -= needed(level);
      level++;
    }
    return level;
  }

  /** Points since the last level. */
  public int progress() {
    return this.xp - points(this.level());
  }

  public Stage stage() {
    return Stage.at(this.level());
  }

  /** Learns something. The points stop at the last level. */
  void learn(int points) {
    this.xp = Math.min(points(TOP_LEVEL), this.xp + Math.max(0, points));
    this.check();
  }

  /** Writes down the goals that it has reached. */
  void check() {
    int level = this.level();
    this.feat("level_up", level >= 2);
    this.feat("evolved", level >= Stage.YOUNG.from);
    this.feat("stroked", this.strokes >= STROKES);
    this.feat("level_25", level >= Stage.ADULT.from);
    this.feat("level_50", level >= TOP_LEVEL);
  }

  void feat(String feat, boolean reached) {
    if (reached && !this.feats.contains(feat)) {
      this.feats.add(feat);
    }
  }

  /** The name in its clean form. Everything except for letters, digits, and a few signs goes away. */
  public static String cleanName(String typed) {
    StringBuilder clean = new StringBuilder();
    for (char character : (typed == null ? "" : typed).replaceAll("\\s+", " ").trim().toCharArray()) {
      if (clean.length() < NAME_LENGTH && (Character.isLetterOrDigit(character) || " -'.".indexOf(character) >= 0)) {
        clean.append(character);
      }
    }
    return clean.toString().trim();
  }
}
