package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything of a player that belongs to the festivals, the animals, the garden, and the museum. It is stored as it is. All rules
 * for it stand here, so the addon and the server decide the same.
 */
public final class Extras {

  /** What an action did. {@code coins} is the change of the balance, and {@code gives} a decoration that belongs to the player now. */
  public record Result(String error, int coins, String reason, String gives) {

    static final Result DONE = new Result(null, 0, "", null);

    static Result failed(String error) {
      return new Result(error, 0, "", null);
    }

    static Result pays(int coins, String reason) {
      return new Result(null, coins, reason, null);
    }

    public boolean ok() {
      return this.error == null;
    }
  }

  /**
   * Who does something, and when.
   *
   * @param day the day of today
   * @param coins what the player has right now
   * @param founder JoxoTV can look at every animal without buying it
   */
  public record Turn(LocalDate day, long now, int coins, boolean founder) {
  }

  /** Ways in which a card can open. The first one is the usual one. */
  public static final List<String> INTROS = List.of("pixels", "classic", "portal", "magic", "book", "dimension");
  /** Everything that belongs to the badge with the compass. Nothing of it costs coins or needs a rank. */
  public static final List<String> PLACES = List.of("profile", "visit", "frames", "decorations", "badges", "emojis", "friends", "settings",
      "rewards", "menu", "pets", "garden", "museum", "news");
  /** Moments that the museum remembers. */
  public static final List<String> MOMENTS = List.of("opened", "badge", "purchase", "pet", "evolution", "festival", "tree", "coins_1000", "coins_10000");
  private static final int STROKES_EACH = 3;
  private static final int STROKES_A_DAY = 30;
  private static final int TASK_POINTS = 15;
  private static final int BADGE_POINTS = 50;
  private static final int CARE_POINTS = 2;

  /** Opened doors and eggs, by the edition of the festival. */
  public Map<String, List<Integer>> festivals = new HashMap<>();
  /** The day that festivals see instead of today. Only JoxoTV can have one. */
  public String trial = "";
  /** Key of the animal on the card, or an empty text. */
  public String pet = "";
  public Map<String, Pet> pets = new HashMap<>();
  /** Kinds of animals that the player has met. */
  public List<String> met = new ArrayList<>();
  /** How often the player has stroked somebody today, by the owner of the animal. */
  public Map<String, Integer> strokes = new HashMap<>();
  public String strokesOn = "";
  /** The look of the card, and the first day with it. */
  public String look = "";
  public String lookSince = "";
  /** The first look that anybody knows of. It is only exact for players who came later than the museum. */
  public String firstLook = "";
  public String firstLookOn = "";
  public boolean firstLookExact;
  /** Short form of the first thing that they got, see {@link Present}. */
  public String firstItem = "";
  public String intro = INTROS.get(0);
  /** Places of the addon that the player has already seen. */
  public List<String> places = new ArrayList<>();
  /** The player has seen the whole introduction. */
  public boolean tutorial;
  public Garden garden = new Garden();
  /** What the player shows in the museum: decoration, frame, and badge. */
  public Map<String, String> favorites = new HashMap<>();
  /** Special moments with their time in milliseconds. */
  public Map<String, Long> moments = new HashMap<>();
  /** Nobody else can look at the garden and the museum. */
  public boolean closed;

  // --- time ---

  /** The day that the festivals see. */
  public LocalDate festivalDay(LocalDate today) {
    return this.trying() ? LocalDate.parse(this.trial) : today;
  }

  public boolean trying() {
    return !this.trial.isEmpty();
  }

  /** Moves the time of the animal and the garden on, or back with a negative number of minutes. */
  public void wind(int minutes) {
    Pet active = this.pets.get(this.pet);
    if (active != null) {
      active.xp = Math.max(0, Math.min(Pet.points(Pet.TOP_LEVEL), active.xp + minutes));
      active.learn(0);
    }
    this.garden.care = Math.max(0, this.garden.care + minutes);
    for (Garden.Plant plant : this.garden.plants.values()) {
      plant.growth = Math.max(0, plant.growth + minutes);
    }
  }

  /** Days in a row with the same look, together with today. */
  public int lookDays(LocalDate today) {
    return this.lookSince.isEmpty() ? 0 : (int) Math.max(0L, ChronoUnit.DAYS.between(LocalDate.parse(this.lookSince), today) + 1L);
  }

  /**
   * Remembers what the player wears.
   *
   * @param fresh the player has just come to Profiles, so this really is their first look
   */
  public void wears(String frame, String decoration, LocalDate today, boolean fresh) {
    String now = frame + "/" + decoration;
    if (!now.equals(this.look)) {
      this.look = now;
      this.lookSince = today.toString();
    }
    if (this.firstLook.isEmpty()) {
      this.firstLook = now;
      this.firstLookOn = today.toString();
      this.firstLookExact = fresh;
    }
  }

  /** Lets the plants grow until now. Everybody who reads or changes a garden calls this first. */
  public void live(long now, LocalDate today) {
    this.garden.live(now, this.festivalDay(today));
  }

  /** The player was on a server for some minutes. */
  public void play(int minutes) {
    this.garden.tend(minutes);
    this.learn(minutes);
  }

  /** The player has finished a task. */
  public void finishTask() {
    this.garden.tend(TASK_POINTS);
    this.learn(TASK_POINTS);
  }

  /** The player has got a new badge. */
  public void earnBadge() {
    this.learn(BADGE_POINTS);
  }

  private void learn(int points) {
    Pet active = this.pets.get(this.pet);
    if (active != null) {
      active.learn(points);
    }
  }

  /** Writes down the moments that are new. Nothing is made up: what nobody has seen happen has no time. */
  public void remember(long now, int coins) {
    for (Pet owned : this.pets.values()) {
      this.moment("evolution", owned.stage() != Pet.Stage.BABY, now);
    }
    this.moment("tree", this.garden.grownTree(), now);
    this.moment("coins_1000", coins >= 1_000, now);
    this.moment("coins_10000", coins >= 10_000, now);
  }

  public void moment(String key, boolean reached, long now) {
    if (reached) {
      this.moments.putIfAbsent(key, now);
    }
  }

  /** The first thing from a shop, with the time at which the player got it. */
  public void firstItem(String key, long at) {
    if (this.firstItem.isEmpty()) {
      this.firstItem = key;
      this.moment("purchase", true, at);
    }
  }

  /** Decorations that grow in the garden and are ready. */
  public List<String> gifts() {
    return this.garden.gifts();
  }

  // --- actions ---

  /** Does something that only changes the player. {@code value} says what exactly, and some values have two parts with a colon. */
  public Result act(String action, String value, Turn turn) {
    String typed = value == null ? "" : value;
    int colon = typed.indexOf(':');
    String first = colon < 0 ? typed : typed.substring(0, colon);
    String second = colon < 0 ? "" : typed.substring(colon + 1);
    this.live(turn.now(), turn.day());
    return switch (action == null ? "" : action) {
      case "festival" -> this.celebrate(Festival.of(first), number(second), turn);
      case "pet.get" -> this.getPet(PetKind.of(first), turn);
      case "pet.show" -> this.showPet(first);
      case "pet.name" -> this.namePet(this.pets.get(first), second);
      case "pet.color" -> this.colorPet(first, second, turn.founder());
      case "pet.item" -> this.dressPet(first, second, turn.founder());
      case "pet.mood" -> this.changeMood(this.pets.get(first), second);
      case "garden.plant" -> garden(this.garden.plant(number(first), Garden.Seed.of(second)));
      case "garden.remove" -> garden(this.garden.remove(number(first)));
      case "garden.water" -> first.equals("all") ? this.waterAll(turn.day()) : this.water(number(first), turn.day());
      case "garden.harvest" -> garden(first.equals("all") ? this.garden.harvestAll() : this.garden.harvest(number(first)));
      case "garden.replant" -> garden(this.garden.replant());
      case "garden.sell" -> garden(this.garden.sell(first, turn.day()));
      case "garden.buy" -> garden(this.garden.buy(first, second));
      case "garden.can" -> garden(this.garden.choose(Garden.Can.of(first)));
      case "garden.seen" -> {
        this.garden.news = false;
        yield Result.DONE;
      }
      case "intro" -> this.choose(INTROS.contains(typed), () -> this.intro = typed);
      case "place" -> this.choose(PLACES.contains(typed), () -> {
        if (!this.places.contains(typed)) {
          this.places.add(typed);
        }
      });
      case "tutorial" -> this.choose(true, () -> this.tutorial = true);
      case "favorite" -> this.choose(List.of("decoration", "frame", "badge").contains(first), () -> this.favorites.put(first, second));
      case "closed" -> this.choose(true, () -> this.closed = Boolean.parseBoolean(typed));
      default -> Result.failed("unknown_action");
    };
  }

  private Result choose(boolean known, Runnable change) {
    if (!known) {
      return Result.failed("unknown_action");
    }
    change.run();
    return Result.DONE;
  }

  private static int number(String text) {
    return text.matches("\\d{1,3}") ? Integer.parseInt(text) : -1;
  }

  private static Result garden(String problem) {
    return problem == null ? Result.DONE : Result.failed(problem);
  }

  private Result celebrate(Festival festival, int part, Turn turn) {
    int coins = festival == null ? 0 : festival.claim(this.festivals, part, this.festivalDay(turn.day()), this.trying());
    if (coins == 0) {
      return Result.failed("nothing_to_claim");
    }
    this.moment("festival", !this.trying(), turn.now());
    return Result.pays(coins, "festival:" + festival.key() + ":" + part);
  }

  private Result getPet(PetKind kind, Turn turn) {
    if (kind == null) {
      return Result.failed("unknown_pet");
    }
    if (this.pets.containsKey(kind.key())) {
      return Result.failed("already_owned");
    }
    int price = this.price(kind, turn.founder());
    if (turn.coins() < price) {
      return Result.failed("insufficient_coins");
    }
    Pet pet = new Pet();
    pet.color = kind.colors().get(0);
    pet.mood = Pet.MOODS.get(kind.ordinal() % Pet.MOODS.size());
    pet.since = turn.day().toString();
    this.pets.put(kind.key(), pet);
    this.pet = kind.key();
    this.moment("pet", true, turn.now());
    return Result.pays(-price, "pet:" + kind.key());
  }

  /** What an animal costs this player. The first one is free. */
  public int price(PetKind kind, boolean founder) {
    return founder || this.pets.isEmpty() ? 0 : kind.price();
  }

  /** Puts one of the own animals on the card. An empty text takes it off, and nothing gets lost. */
  private Result showPet(String key) {
    if (!key.isEmpty() && !this.pets.containsKey(key)) {
      return Result.failed("not_owned");
    }
    this.pet = key;
    return Result.DONE;
  }

  private Result namePet(Pet pet, String typed) {
    if (pet == null) {
      return Result.failed("not_owned");
    }
    String clean = Pet.cleanName(typed);
    if (InsultFilter.matches(clean)) {
      return Result.failed("insult");
    }
    pet.name = clean;
    return Result.DONE;
  }

  private Result colorPet(String key, String color, boolean founder) {
    Pet pet = this.pets.get(key);
    int index = pet == null ? -1 : PetKind.of(key).colors().indexOf(color);
    if (index < 0) {
      return Result.failed("not_owned");
    }
    if (!founder && pet.level() < PetKind.colorLevel(index)) {
      return Result.failed("pet_level");
    }
    pet.color = color;
    pet.feat("color", index > 0);
    return Result.DONE;
  }

  private Result dressPet(String key, String typed, boolean founder) {
    Pet pet = this.pets.get(key);
    PetItem item = PetItem.of(typed);
    if (pet == null || item == null && !typed.isEmpty()) {
      return Result.failed("not_owned");
    }
    if (item != null && !founder && pet.level() < item.level()) {
      return Result.failed("pet_level");
    }
    pet.item = typed;
    pet.feat("item", item != null);
    return Result.DONE;
  }

  private Result changeMood(Pet pet, String mood) {
    if (pet == null || !Pet.MOODS.contains(mood)) {
      return Result.failed("not_owned");
    }
    pet.mood = mood;
    return Result.DONE;
  }

  private Result water(int place, LocalDate day) {
    String problem = this.garden.water(place, day);
    if (problem == null) {
      this.learn(CARE_POINTS);
    }
    return garden(problem);
  }

  /** Waters every plant that is still dry today. */
  private Result waterAll(LocalDate day) {
    Result result = garden(this.garden.plants.isEmpty() ? "unknown_plant" : "already_watered");
    for (int place = 0; place < Garden.FIELDS * Garden.PLACES; place++) {
      result = this.garden.at(place) != null && this.water(place, day).ok() ? Result.DONE : result;
    }
    return result;
  }

  // --- with other players ---

  /**
   * Strokes the animal on a card.
   *
   * @param owner the player whose animal it is. This can be the same player
   * @param uuid their UUID
   */
  public Result stroke(Extras owner, String uuid, LocalDate day) {
    Pet pet = owner.pets.get(owner.pet);
    if (pet == null) {
      return Result.failed("unknown_pet");
    }
    if (!day.toString().equals(this.strokesOn)) {
      this.strokesOn = day.toString();
      this.strokes = new HashMap<>();
    }
    int all = 0;
    for (int count : this.strokes.values()) {
      all += count;
    }
    if (this.strokes.getOrDefault(uuid, 0) >= STROKES_EACH || all >= STROKES_A_DAY) {
      return Result.failed("pet_happy");
    }
    this.strokes.merge(uuid, 1, Integer::sum);
    pet.strokes++;
    pet.check();
    if (!this.met.contains(owner.pet)) {
      this.met.add(owner.pet);
    }
    return Result.DONE;
  }

  /** Waters the garden of another player, who says thank you with some clovers. */
  public Result help(Extras owner, String name, LocalDate day) {
    if (owner.closed) {
      return Result.failed("garden_closed");
    }
    Result result = garden(owner.garden.help(name, day));
    if (result.ok()) {
      this.garden.money += Garden.THANKS;
    }
    return result;
  }

  /** Only the animal on the card. It comes along when the player visits somebody. */
  public Extras company() {
    Extras company = new Extras();
    if (this.pets.containsKey(this.pet)) {
      company.pet = this.pet;
      company.pets.put(this.pet, this.pets.get(this.pet));
    }
    return company;
  }

  /** What other players get to see. */
  public Extras visible() {
    Extras seen = new Extras();
    seen.pet = this.pet;
    if (this.pets.containsKey(this.pet)) {
      seen.pets.put(this.pet, this.pets.get(this.pet));
    }
    seen.intro = this.intro;
    seen.closed = this.closed;
    if (!this.closed) {
      seen.garden = this.garden;
      seen.favorites = this.favorites;
      seen.moments = this.moments;
      seen.firstLook = this.firstLook;
      seen.firstLookOn = this.firstLookOn;
      seen.firstLookExact = this.firstLookExact;
      seen.firstItem = this.firstItem;
    }
    return seen;
  }

  /** Repairs values that are missing in data from older versions. */
  public static Extras clean(Extras stored) {
    Extras extras = stored == null ? new Extras() : stored;
    extras.garden = extras.garden == null ? new Garden() : extras.garden;
    extras.garden.clean();
    extras.intro = INTROS.contains(extras.intro) ? extras.intro : INTROS.get(0);
    if (!extras.pet.isEmpty() && !extras.pets.containsKey(extras.pet)) {
      extras.pet = "";
    }
    return extras;
  }
}
