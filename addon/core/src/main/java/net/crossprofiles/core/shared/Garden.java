package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The garden of a player. Everything in it grows while they play, and nothing ever dies. It is stored as it is. */
public final class Garden {

  /** Everything that can be planted. The more somebody has done for the garden, the more of it they know. */
  public enum Seed {
    POPPY(0),
    DANDELION(0),
    CORNFLOWER(60),
    TULIP(150),
    SUNFLOWER(300),
    LILY(500),
    ORCHID(800),
    CHERRY(1200),
    MOONFLOWER(1800, "vines"),
    STARFLOWER(2800, "butterflies"),
    CRYSTALFLOWER(4000, "blossoms"),
    OAK(0, true),
    BIRCH(250, true),
    SPRUCE(600, true),
    JUNGLE(1000, true),
    ACACIA(1600, true),
    CHERRY_TREE(2400, true),
    MANGROVE(3400, true);

    private final int care;
    private final boolean tree;
    private final String gives;
    private final String key = this.name().toLowerCase(Locale.ROOT);

    Seed(int care) {
      this(care, false, null);
    }

    Seed(int care, boolean tree) {
      this(care, tree, null);
    }

    Seed(int care, String gives) {
      this(care, false, gives);
    }

    Seed(int care, boolean tree, String gives) {
      this.care = care;
      this.tree = tree;
      this.gives = gives;
    }

    /** Points that a garden needs before this can be planted. */
    public int care() {
      return this.care;
    }

    public boolean tree() {
      return this.tree;
    }

    /** Decoration that belongs to the player as soon as this rare flower blooms, or null. */
    public String gives() {
      return this.gives;
    }

    public String key() {
      return this.key;
    }

    /** Points for the next look. Trees take more time. */
    private int[] steps() {
      return this.tree ? TREE_STEPS : this.gives == null ? FLOWER_STEPS : RARE_STEPS;
    }

    /** The plant with this key, or null. */
    public static Seed of(String key) {
      for (Seed seed : values()) {
        if (seed.key.equals(key)) {
          return seed;
        }
      }
      return null;
    }
  }

  public static final class Plant {
    public String seed = "";
    public int growth;
    /** The last day on which the owner has watered it. */
    public String watered = "";

    public Seed kind() {
      return Seed.of(this.seed);
    }

    /** From 0 for a seed to 4 for the whole flower or tree. */
    public int stage() {
      Seed seed = this.kind();
      int stage = 0;
      while (seed != null && stage < STAGES - 1 && this.growth >= seed.steps()[stage + 1]) {
        stage++;
      }
      return stage;
    }

    /** Part of the way to the next look, from 0 to 1. */
    public double progress() {
      Seed seed = this.kind();
      int stage = this.stage();
      if (seed == null || stage == STAGES - 1) {
        return 1.0D;
      }
      return (double) (this.growth - seed.steps()[stage]) / (seed.steps()[stage + 1] - seed.steps()[stage]);
    }
  }

  /** Somebody who has watered the garden. */
  public static final class Helper {
    public String name = "";
    public String day = "";
  }

  public static final int STAGES = 5;
  /** Places for flowers count from 0, and behind them are the ones for trees. */
  public static final int BEDS = 12;
  public static final int TREES = 4;
  /** So many friends can help on one day. */
  public static final int HELPERS = 5;
  private static final int[] FLOWER_STEPS = {0, 20, 60, 120, 200};
  private static final int[] RARE_STEPS = {0, 60, 180, 360, 600};
  private static final int[] TREE_STEPS = {0, 60, 180, 360, 600};
  private static final int OWN_WATER = 15;
  private static final int FRIEND_WATER = 10;

  /** Plants by their places, from 0 to 15. */
  public Map<String, Plant> plants = new HashMap<>();
  /** Everything that was ever done for the garden. */
  public int care;
  /** The last friends who have watered it. */
  public List<Helper> helpers = new ArrayList<>();
  /** The owner has not seen the newest helper yet. */
  public boolean news;

  public static boolean treePlace(int place) {
    return place >= BEDS;
  }

  public Plant at(int place) {
    return this.plants.get(String.valueOf(place));
  }

  /** Everything grows, and the garden gets nicer. */
  void grow(int points) {
    this.care += points;
    for (Plant plant : this.plants.values()) {
      plant.growth += points;
    }
  }

  /** Returns the reason if this does not work, or null. Something that already stands there goes away. */
  String plant(int place, Seed seed) {
    if (place < 0 || place >= BEDS + TREES || seed == null || seed.tree() != treePlace(place)) {
      return "unknown_plant";
    }
    if (this.care < seed.care()) {
      return "plant_locked";
    }
    Plant plant = new Plant();
    plant.seed = seed.key();
    this.plants.put(String.valueOf(place), plant);
    return null;
  }

  String remove(int place) {
    return this.plants.remove(String.valueOf(place)) == null ? "unknown_plant" : null;
  }

  /** The owner waters one plant, once a day. */
  String water(int place, LocalDate day) {
    Plant plant = this.at(place);
    if (plant == null) {
      return "unknown_plant";
    }
    if (day.toString().equals(plant.watered)) {
      return "already_watered";
    }
    plant.watered = day.toString();
    plant.growth += OWN_WATER;
    this.care++;
    return null;
  }

  /** Another player waters everything, once a day. */
  String help(String name, LocalDate day) {
    int today = 0;
    for (Helper helper : this.helpers) {
      if (helper.day.equals(day.toString())) {
        today++;
        if (helper.name.equals(name)) {
          return "already_watered";
        }
      }
    }
    if (this.plants.isEmpty()) {
      return "unknown_plant";
    }
    if (today >= HELPERS) {
      return "garden_wet";
    }
    Helper helper = new Helper();
    helper.name = name;
    helper.day = day.toString();
    this.helpers.add(0, helper);
    while (this.helpers.size() > HELPERS) {
      this.helpers.remove(this.helpers.size() - 1);
    }
    this.news = true;
    this.grow(FRIEND_WATER);
    return null;
  }

  /** Decorations from rare flowers that are in full bloom. */
  List<String> gifts() {
    List<String> gifts = new ArrayList<>();
    for (Plant plant : this.plants.values()) {
      Seed seed = plant.kind();
      if (seed != null && seed.gives() != null && plant.stage() == STAGES - 1) {
        gifts.add(seed.gives());
      }
    }
    return gifts;
  }

  boolean grownTree() {
    for (Plant plant : this.plants.values()) {
      if (plant.kind() != null && plant.kind().tree() && plant.stage() == STAGES - 1) {
        return true;
      }
    }
    return false;
  }
}
