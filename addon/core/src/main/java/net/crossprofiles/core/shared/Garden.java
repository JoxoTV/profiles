package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The garden of a player, which is a small farm. Plants grow all the time, faster while somebody plays, and nothing ever dies.
 * Whatever is ripe goes into the barn and from there to the market, and clovers buy new seeds, more room, and nice things.
 * Clovers only exist here and have nothing to do with coins. The garden is stored as it is.
 */
public final class Garden {

  /** Everything that can be planted. The more somebody has done for the garden, the more of it they know. */
  public enum Seed {
    POPPY(0),
    DANDELION(0),
    DAISY(0),
    WHEAT(0),
    SNOWDROP(15),
    BLUEBELL(30),
    STRAWBERRY(45),
    CORNFLOWER(60),
    CARROT(75),
    ROSE(90),
    FORGET_ME_NOT(105),
    LAVENDER(120),
    MARIGOLD(135),
    TULIP(150),
    PUMPKIN(180),
    PANSY(210),
    DAFFODIL(240),
    CABBAGE(270),
    SUNFLOWER(300),
    CORN(330),
    HYACINTH(380),
    TOMATO(430),
    LILY(500),
    GERBERA(530),
    CACTUS(560),
    CHILI(600),
    MUSHROOM(640),
    IRIS(720),
    ORCHID(800),
    EGGPLANT(850),
    PEONY(900),
    BAMBOO(1000),
    HYDRANGEA(1100),
    CHERRY(1200),
    FOXGLOVE(1300),
    MELON(1400),
    DAHLIA(1500),
    HIBISCUS(1600),
    BLUEBERRY(1700),
    MOONFLOWER(1800, "vines"),
    PARADISE(2000),
    RASPBERRY(2150),
    FLYTRAP(2300),
    PINEAPPLE(2500),
    STARFLOWER(2800, "butterflies"),
    GLOWSHROOM(3200),
    CHRYSANTHEMUM(3600),
    CRYSTALFLOWER(4000, "blossoms"),
    FIREFLOWER(5000),
    RAINBOW_ROSE(6000),
    OAK(0, true),
    APPLE(120, true),
    BIRCH(250, true),
    ORANGE(350, true),
    LEMON(450, true),
    SPRUCE(600, true),
    MAPLE(800, true),
    JUNGLE(1000, true),
    CHESTNUT(1150, true),
    WILLOW(1300, true),
    ACACIA(1600, true),
    PALM(2000, true),
    CHERRY_TREE(2400, true),
    JACARANDA(2900, true),
    MANGROVE(3400, true),
    FROST_TREE(4200, true),
    GOLDEN_TREE(5000, true),
    RAINBOW_TREE(6500, true);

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

    /** Place among the flowers or trees that cost something. The first four flowers and the first tree are free. */
    private int step() {
      return Math.max(0, this.tree ? this.ordinal() - OAK.ordinal() : this.ordinal() - 3);
    }

    /** Clovers for one bed or one tree. */
    public int price() {
      int step = this.step();
      return step == 0 ? 0 : this.tree ? 60 * step + 3 * step * step : 3 + step + step * step / 6;
    }

    /** Clovers for one piece of it on a usual day. */
    public int value() {
      return this.tree ? 4 + this.price() / 12 : 2 + this.price() * 2 / 5;
    }

    /** Points until it is ripe. */
    public int time() {
      return this.tree ? 240 + 25 * this.step() : 60 + 8 * this.step();
    }

    /** Points at which it looks different. */
    public int from(int stage) {
      return this.time() * PARTS[stage] / 10;
    }

    /** Frost does not matter to it. */
    public boolean hardy() {
      return this == SNOWDROP || this == CARROT || this == CABBAGE || this == SPRUCE || this == FROST_TREE;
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

  /** Watering cans. All of them do the same, but everybody has a favorite one. */
  public enum Can {
    RED(0),
    BLUE(0),
    GREEN(40),
    YELLOW(90),
    PINK(160),
    COPPER(300),
    NIGHT(600),
    ICE(1_200),
    GOLD(3_000),
    RAINBOW(6_000);

    private final int price;
    private final String key = this.name().toLowerCase(Locale.ROOT);

    Can(int price) {
      this.price = price;
    }

    public int price() {
      return this.price;
    }

    public String key() {
      return this.key;
    }

    /** The can with this key, or null. */
    public static Can of(String key) {
      for (Can can : values()) {
        if (can.key.equals(key)) {
          return can;
        }
      }
      return null;
    }
  }

  /** Nice things that stand in the first garden. */
  public enum Thing {
    GNOME(50),
    LANTERNS(120),
    BENCH(200),
    BIRDHOUSE(300),
    SCARECROW(450),
    BEEHIVE(650),
    FLAMINGO(900),
    FOUNTAIN(2_000),
    ARCH(3_000),
    STATUE(4_500);

    private final int price;
    private final String key = this.name().toLowerCase(Locale.ROOT);

    Thing(int price) {
      this.price = price;
    }

    public int price() {
      return this.price;
    }

    public String key() {
      return this.key;
    }

    /** The thing with this key, or null. */
    public static Thing of(String key) {
      for (Thing thing : values()) {
        if (thing.key.equals(key)) {
          return thing;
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
      while (seed != null && stage < STAGES - 1 && this.growth >= seed.from(stage + 1)) {
        stage++;
      }
      return stage;
    }

    public boolean ripe() {
      return this.stage() == STAGES - 1;
    }

    /** Part of the way to the next look, from 0 to 1. */
    public double progress() {
      Seed seed = this.kind();
      int stage = this.stage();
      if (seed == null || stage == STAGES - 1) {
        return 1.0D;
      }
      return (double) (this.growth - seed.from(stage)) / (seed.from(stage + 1) - seed.from(stage));
    }
  }

  /** Somebody who has watered the garden. */
  public static final class Helper {
    public String name = "";
    public String day = "";
  }

  public static final int STAGES = 5;
  /** Tenths of the whole time at which a plant changes its look. */
  private static final int[] PARTS = {0, 1, 3, 6, 10};
  /** Places of one field: the ones for flowers count from 0, and behind them are the ones for trees. */
  public static final int BEDS = 12;
  public static final int TREES = 4;
  public static final int PLACES = BEDS + TREES;
  public static final int FIELDS = 4;
  /** Number of the greenhouse. In there, the winter does not matter. */
  public static final int GLASS = 1;
  private static final int[] FIELD_PRICES = {0, 800, 4_000, 12_000};
  /** Places that every field has from the beginning. */
  private static final List<Integer> FREE = List.of(0, 1, 2, 3, BEDS);
  /** Pieces that one bed or one tree brings. */
  public static final int PIECES = 5;
  /** So many friends can help on one day. */
  public static final int HELPERS = 5;
  /** Clovers for somebody who waters the garden of a friend. */
  public static final int THANKS = 5;
  /** Every plant gets a point in this time, also while nobody plays. */
  private static final long POINT_MS = 360_000L;
  /** What the market pays today, in percent of the usual value. */
  private static final int[] RATES = {80, 90, 100, 110, 125, 140};
  private static final int OWN_WATER = 15;
  private static final int FRIEND_WATER = 10;

  /** Plants by their places, from 0 to 63. */
  public Map<String, Plant> plants = new HashMap<>();
  /** What was planted at a place the last time, so all of it can be planted again with one click. */
  public Map<String, String> last = new HashMap<>();
  /** Everything that was ever done for the garden. */
  public int care;
  public int money = 20;
  /** Harvested things that wait for the market. */
  public Map<String, Integer> barn = new HashMap<>();
  public int fields = 1;
  /** Places that the player has bought. */
  public List<Integer> open = new ArrayList<>();
  public List<String> cans = new ArrayList<>();
  public String can = Can.RED.key();
  public List<String> things = new ArrayList<>();
  /** Decorations from rare flowers that have bloomed here at least once. */
  public List<String> bloomed = new ArrayList<>();
  /** A tree has been fully grown here. */
  public boolean tall;
  /** Until when everything has grown, in milliseconds, or 0 for a new garden. */
  public long time;
  /** It is winter, so everything outside only grows half as fast. */
  public boolean cold;
  /** The last friends who have watered it. */
  public List<Helper> helpers = new ArrayList<>();
  /** The owner has not seen the newest helper yet. */
  public boolean news;

  public static boolean treePlace(int place) {
    return place % PLACES >= BEDS;
  }

  public static boolean winter(LocalDate day) {
    return day.getMonthValue() == 12 || day.getMonthValue() < 3;
  }

  public Plant at(int place) {
    return this.plants.get(String.valueOf(place));
  }

  /** Whether something can stand here. */
  public boolean open(int place) {
    return place >= 0 && place / PLACES < this.fields && (FREE.contains(place % PLACES) || this.open.contains(place));
  }

  /** Clovers for the next place. Every one of them costs more than the one before. */
  public int placePrice() {
    int next = this.open.size() + 1;
    return 8 * next + 2 * next * next;
  }

  /** Clovers for the next field, or 0 if there is none left. */
  public int fieldPrice() {
    return this.fields < FIELDS ? FIELD_PRICES[this.fields] : 0;
  }

  public static int fieldPrice(int field) {
    return FIELD_PRICES[field];
  }

  public boolean owns(Can can) {
    return can.price() == 0 || this.cans.contains(can.key());
  }

  /** What the market pays for this today, in percent. */
  public static int rate(Seed seed, LocalDate day) {
    return RATES[(int) ((day.toEpochDay() * 7_919L + seed.ordinal() * 104_729L) / 13L % RATES.length)];
  }

  /** Clovers for some pieces on this day. */
  public static int worth(Seed seed, int pieces, LocalDate day) {
    return seed.value() * rate(seed, day) * pieces / 100;
  }

  // --- time ---

  /** Lets everything grow that has grown since the last time. */
  void live(long now, LocalDate day) {
    this.cold = winter(day);
    if (this.time == 0L || this.time > now) {
      this.time = now;
    }
    long points = (now - this.time) / POINT_MS;
    this.time += points * POINT_MS;
    this.grow((int) Math.min(100_000L, points));
  }

  private void grow(int points) {
    for (Map.Entry<String, Plant> place : this.plants.entrySet()) {
      Plant plant = place.getValue();
      Seed seed = plant.kind();
      boolean slow = this.cold && seed != null && !seed.hardy() && Integer.parseInt(place.getKey()) / PLACES != GLASS;
      plant.growth += slow ? (points + 1) / 2 : points;
    }
  }

  /** Everything grows, and the garden gets nicer. */
  void tend(int points) {
    this.care += points;
    this.grow(points);
  }

  // --- work ---

  /** Returns the reason if this does not work, or null. */
  String plant(int place, Seed seed) {
    if (seed == null || place < 0 || place >= FIELDS * PLACES || seed.tree() != treePlace(place)) {
      return "unknown_plant";
    }
    if (!this.open(place)) {
      return "place_closed";
    }
    if (this.at(place) != null) {
      return "place_taken";
    }
    if (this.care < seed.care()) {
      return "plant_locked";
    }
    if (this.money < seed.price()) {
      return "not_enough_clover";
    }
    this.money -= seed.price();
    Plant plant = new Plant();
    plant.seed = seed.key();
    this.plants.put(String.valueOf(place), plant);
    this.last.put(String.valueOf(place), seed.key());
    return null;
  }

  /** Plants the same things as before on all empty places, as long as there are clovers. */
  String replant() {
    String problem = "unknown_plant";
    boolean planted = false;
    for (int place = 0; place < FIELDS * PLACES; place++) {
      Seed seed = Seed.of(this.last.getOrDefault(String.valueOf(place), ""));
      if (seed != null && this.at(place) == null) {
        String reason = this.plant(place, seed);
        planted |= reason == null;
        problem = reason == null ? problem : reason;
      }
    }
    return planted ? null : problem;
  }

  String remove(int place) {
    this.last.remove(String.valueOf(place));
    return this.plants.remove(String.valueOf(place)) == null ? "unknown_plant" : null;
  }

  /** Whatever is ripe goes into the barn. A tree stays and gets new fruits, and everything else makes room. */
  String harvest(int place) {
    Plant plant = this.at(place);
    if (plant == null || plant.kind() == null) {
      return "unknown_plant";
    }
    if (!plant.ripe()) {
      return "not_ripe";
    }
    Seed seed = plant.kind();
    this.bloom();
    this.barn.merge(seed.key(), PIECES, Integer::sum);
    if (seed.tree()) {
      this.tall = true;
      plant.growth = seed.from(STAGES - 2);
    } else {
      this.plants.remove(String.valueOf(place));
    }
    return null;
  }

  String harvestAll() {
    String problem = this.plants.isEmpty() ? "unknown_plant" : "not_ripe";
    for (int place = 0; place < FIELDS * PLACES; place++) {
      if (this.at(place) != null && this.harvest(place) == null) {
        problem = null;
      }
    }
    return problem;
  }

  /** @param what key of something in the barn, or "all" */
  String sell(String what, LocalDate day) {
    boolean sold = false;
    for (Seed seed : Seed.values()) {
      Integer pieces = this.barn.get(seed.key());
      if (pieces != null && (what.equals("all") || what.equals(seed.key()))) {
        this.money += worth(seed, pieces, day);
        this.barn.remove(seed.key());
        sold = true;
      }
    }
    return sold ? null : "barn_empty";
  }

  /** Buys a place, the next field, a can, or something nice. */
  String buy(String what, String which) {
    int place = which.matches("\\d{1,2}") ? Integer.parseInt(which) : -1;
    Can wanted = Can.of(which);
    Thing thing = Thing.of(which);
    int price;
    switch (what) {
      case "place" -> {
        if (place < 0 || place / PLACES >= this.fields || this.open(place)) {
          return "already_owned";
        }
        price = this.placePrice();
      }
      case "field" -> {
        if (this.fields >= FIELDS) {
          return "already_owned";
        }
        price = this.fieldPrice();
      }
      case "can" -> {
        if (wanted == null || this.owns(wanted)) {
          return "already_owned";
        }
        price = wanted.price();
      }
      case "thing" -> {
        if (thing == null || this.things.contains(which)) {
          return "already_owned";
        }
        price = thing.price();
      }
      default -> {
        return "unknown_action";
      }
    }
    if (this.money < price) {
      return "not_enough_clover";
    }
    this.money -= price;
    switch (what) {
      case "place" -> this.open.add(place);
      case "field" -> this.fields++;
      case "can" -> {
        this.cans.add(which);
        this.can = which;
      }
      default -> this.things.add(which);
    }
    return null;
  }

  String choose(Can wanted) {
    if (wanted == null || !this.owns(wanted)) {
      return "not_owned";
    }
    this.can = wanted.key();
    return null;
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
    this.care += FRIEND_WATER;
    for (Plant plant : this.plants.values()) {
      plant.growth += FRIEND_WATER;
    }
    return null;
  }

  // --- rewards ---

  /** Remembers which rare flowers are in full bloom. */
  private void bloom() {
    for (Seed seed : Seed.values()) {
      for (Plant plant : this.plants.values()) {
        if (seed.gives() != null && plant.kind() == seed && plant.ripe() && !this.bloomed.contains(seed.gives())) {
          this.bloomed.add(seed.gives());
        }
      }
    }
  }

  /** Decorations from rare flowers that have bloomed. */
  List<String> gifts() {
    this.bloom();
    return this.bloomed;
  }

  boolean grownTree() {
    for (Plant plant : this.plants.values()) {
      if (plant.kind() != null && plant.kind().tree() && plant.ripe()) {
        this.tall = true;
      }
    }
    return this.tall;
  }

  /** Repairs what an older version has stored. */
  void clean() {
    if (Can.of(this.can) == null) {
      this.can = Can.RED.key();
    }
  }
}
