package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.crossprofiles.core.shared.Garden;
import net.crossprofiles.core.shared.Garden.Seed;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/**
 * The garden of a player: up to four fields with twelve beds and four trees each. Its look follows the seasons and the time of the day.
 * Ripe plants go into the barn, and the {@link MarketPage} buys them.
 */
public final class GardenPage extends CardPage {

  private static final String[] SEASONS = {"spring", "summer", "autumn", "winter"};
  /** Middle of the places on the page. The same numbers live in GardenScene in tools/art. */
  private static final float[] TREES = {40, 132, 218, 310};
  private static final float TREE_GROUND = 124.0F;
  private static final float[] BEDS = {36, 91, 146, 204, 259, 314};
  private static final float[] BED_GROUND = {170, 214};
  /** Plants in a bed: how far they stand to the side, and how far to the back. The ones at the back come first. */
  private static final float[][] IN_A_BED = {{-8, -5}, {8, -5}, {-14, 1}, {13, 1}, {-1, 2}};
  /** So many of them stand at the back. */
  private static final int AT_THE_BACK = 2;
  /**
   * Plants that come to the meadow by themselves, the more the garden has been looked after: picture, place, ground, and the care
   * that they need.
   */
  private static final int[][] WILD = {
      {1, 14, 115, 0}, {0, 92, 115, 0}, {3, 240, 115, 0}, {2, 334, 115, 0}, {4, 68, 130, 0}, {5, 248, 130, 0},
      {3, 62, 115, 40}, {9, 280, 130, 120}, {11, 163, 125, 230}, {10, 99, 130, 470}, {14, 270, 115, 800}, {12, 201, 125, 1_550}
  };
  /** The page to the left of the garden: a park with everything nice from the market. */
  private static final int PARK = -1;
  /** Everything on the meadow stands between these two lines, so the beds never hide it. */
  private static final int MEADOW_FROM = 110;
  private static final int MEADOW_TO = 134;
  private static final int PARK_FROM = 128;
  private static final int PARK_TO = 214;
  /** Line of the animal, in the garden and in the park. */
  private static final int WALKS_AT = 134;
  private static final int WALKS_IN_PARK = 163;
  /** Where the nice things stand in the park, and half of the width of their shadow, in the order of the list. */
  private static final int[][] THINGS = {{98, 211, 9}, {112, 133, 23}, {50, 212, 24}, {298, 133, 8}, {42, 133, 10}, {243, 212, 17}, {288, 206, 9}, {175, 208, 25}, {175, 131, 24}, {240, 133, 18}};
  private static final int WINTER = 3;
  /** The leaves get darker in autumn. */
  private static final int[] TREE_TINTS = {WHITE, WHITE, 0xFFFFC48C, WHITE};
  private static final Painter.Sheet THING_SHEET = new Painter.Sheet("garden_things.png", Garden.Thing.values().length, 1, 64, 72);
  /** Weeds for a bed and for a tree. */
  private static final Painter.Sheet WEEDS = new Painter.Sheet("garden_weeds.png", 2, 1, 60, 34);
  private static final Painter.Sheet FLOWERS = new Painter.Sheet("garden_flowers.png", 10, Seed.OAK.ordinal(), 36, 48);
  private static final Painter.Sheet TREE = new Painter.Sheet("garden_trees.png", 5, Seed.values().length - Seed.OAK.ordinal(), 76, 88);
  private static final Painter.Sheet WILD_PLANTS = new Painter.Sheet("garden_wild.png", 16, 1, 32, 32);
  private static final Painter.Sheet SNOWY_FLOWERS = new Painter.Sheet("garden_flowers_snow.png", FLOWERS.columns(), FLOWERS.rows(), FLOWERS.width(), FLOWERS.height());
  private static final Painter.Sheet SNOWY_TREE = new Painter.Sheet("garden_trees_snow.png", TREE.columns(), TREE.rows(), TREE.width(), TREE.height());
  private static final Painter.Sheet SNOWY_WILD = new Painter.Sheet("garden_wild_snow.png", 16, 1, 32, 32);
  /** The can from upright to pouring, and where the water leaves it in every picture. */
  private static final Painter.Sheet CAN = new Painter.Sheet("garden_can.png", 4, Garden.Can.values().length, 48, 48);
  private static final Painter.Sheet CAN_ICONS = new Painter.Sheet("garden_can_icons.png", Garden.Can.values().length, 1, 50, 41);
  private static final float[] SPRAY = {2, 25};
  private static final float[] WATER = {48, 50, 76, 15};
  private static final float[] CANS = {126, 50, 22, 15};
  private static final float[] HARVEST = {150, 50, 86, 15};
  private static final float[] MARKET = {290, 50, 80, 15};
  private static final float[] NICE = {48, 50, 130, 15};
  private static final float[] CLOSED = {372, 50, 18, 15};
  private static final float[] LEFT = {106, 31, 16, 15};
  private static final float[] RIGHT = {317, 31, 16, 15};
  private static final float[] QUESTION = {109, 104, 220, 66};
  private static final float[] YES = {117, 147, 100, 16};
  private static final float[] NO = {221, 147, 100, 16};
  private static final float[] SEEDS = {55, 72, 328, 178};
  private static final int SEEDS_WIDE = 8;
  private static final int SEEDS_HIGH = 3;
  private static final float[] SEEDS_UP = {SEEDS[0] + SEEDS[2] - 17, SEEDS[1] + 21, 13, 14};
  private static final float[] SEEDS_DOWN = {SEEDS[0] + SEEDS[2] - 17, SEEDS[1] + 158, 13, 14};
  private static final float[] PLANT = {114, 92, 210, 92};
  private static final float[] PLANT_WATER = {122, 162, 95, 16};
  private static final float[] PLANT_REMOVE = {221, 162, 95, 16};
  private static final long RAIN_MS = 2_600L;

  private final Supplier<LocalDateTime> clock;
  /** The field that is open. It can be the next one that is for sale. */
  private int field;
  /** Place whose window is open, or -1. */
  private int open = -1;
  private boolean removing;
  /** First visible row of the seeds. */
  private int seedRow;
  /** When the can started to rain, and on which place. -1 is the whole garden. */
  private long rainSince = -RAIN_MS;
  private int rainOn = -1;
  private boolean greeted;

  /** @param clock time at this computer. In the evening it gets dark here, too */
  public GardenPage(PageHost host, Supplier<LocalDateTime> clock) {
    super(host, ProfilePalette.of("mossy_forest"));
    this.clock = clock;
    this.explains("garden", null, new float[] {X + BEDS[0] - 26, Y + BED_GROUND[0] - 30, 52, 36}, new float[] {WATER[0], WATER[1], CANS[0] + CANS[2] - WATER[0], WATER[3]},
        new float[] {X + BEDS[0] - 26, Y + BED_GROUND[0] - 30, BEDS[5] - BEDS[0] + 52, 36}, MARKET, new float[] {LEFT[0], SIGN[1], RIGHT[0] + RIGHT[2] - LEFT[0], 34});
  }

  private Garden garden() {
    return this.extras().garden;
  }

  private boolean closed() {
    return !this.host.own() && this.extras().closed;
  }

  private static int season(LocalDate day) {
    return (day.getMonthValue() + 9) % 12 / 3;
  }

  private boolean park() {
    return this.field == PARK;
  }

  private boolean glass() {
    return this.field == Garden.GLASS;
  }

  /** The greenhouse has no weather, so it always looks like in spring. */
  private int season() {
    return this.glass() ? 0 : season(this.festivalDay());
  }

  private boolean snowy() {
    return this.season() == WINTER;
  }

  /** Whether the open field belongs to the player. */
  private boolean ours() {
    return this.field < this.garden().fields;
  }

  private int place(int local) {
    return this.field * Garden.PLACES + local;
  }

  private boolean night() {
    int hour = this.clock.get().getHour();
    return hour >= 20 || hour < 6;
  }

  private String seedName(Seed seed) {
    return this.text("garden.seed." + seed.key());
  }

  /** Bed or hole on the page. */
  private float[] slot(int place) {
    float sx = this.shift(3.0F);
    float sy = this.shiftY(3.0F);
    int local = place % Garden.PLACES;
    if (Garden.treePlace(place)) {
      return new float[] {X + TREES[local - Garden.BEDS] - 22 + sx, Y + TREE_GROUND - 40 + sy, 44, 48};
    }
    return new float[] {X + BEDS[local % 6] - 25 + sx, Y + BED_GROUND[local / 6] - 27 + sy, 50, 32};
  }

  @Override
  protected void paint() {
    this.greet();
    int season = this.season();
    String layers = "page_garden_" + (this.glass() ? "glass" : SEASONS[season]);
    this.p.pushClip(X, Y, W, H);
    this.layer(layers + "_far.png", 1.5F);
    if (!this.glass()) {
      this.birds(season);
    }
    this.layer(layers + (this.park() ? "_park" : this.field > Garden.GLASS ? "_middle_" + (this.field + 1) : "_middle") + ".png", 3.0F);
    boolean grows = !this.closed() && this.ours();
    if (this.park()) {
      this.nice();
    } else {
      this.meadow(season, grows);
    }
    if (grows && !this.park()) {
      for (int row = 0; row < BED_GROUND.length; row++) {
        for (int column = 0; column < BEDS.length; column++) {
          this.back(this.place(row * BEDS.length + column));
        }
        for (int column = 0; column < BEDS.length; column++) {
          this.drawPlace(this.place(row * BEDS.length + column));
        }
      }
      this.visitors(season);
    }
    this.rain();
    this.layer(layers + "_near.png", 7.0F);
    if (!this.glass()) {
      this.weather(season);
    }
    if (this.night()) {
      this.darkness(season);
    }
    if (this.closed()) {
      float[] slot = {84, 118, 270, 40};
      this.panel(slot);
      this.p.centered(this.text("garden.private"), slot, WHITE, 1.0F);
    } else {
      if (!this.ours()) {
        this.offer();
      } else {
        this.buttons();
        if (this.open >= 0) {
          this.window();
        }
      }
    }
    this.p.popClip();
    this.border("page_garden.png", null, false);
    this.sign();
    if (!this.closed()) {
      this.arrows();
    }
    this.sparks.draw(this.p, this.time);
  }

  /** Tells who has helped while the player was away, and what a rare flower has brought. */
  private void greet() {
    if (this.greeted || !this.host.own()) {
      return;
    }
    this.greeted = true;
    Garden garden = this.garden();
    for (Garden.Plant plant : garden.plants.values()) {
      Seed seed = plant.kind();
      if (seed != null && seed.gives() != null && plant.stage() == Garden.STAGES - 1 && this.host.recall("grown." + seed.gives()).isEmpty()) {
        this.host.remember("grown." + seed.gives(), "yes");
        this.host.play(PageHost.Sound.REWARD);
        this.host.say(this.text("garden.gift", this.text("decoration." + seed.gives())), false);
        if (this.host.moving()) {
          this.sparks.burst(X + W / 2, Y + H / 2, 80, 100, this.time, 0xFFE07A, 0xC8C8FC, 0xA4ECFF, 0xFFB0D0);
        }
        return;
      }
    }
    this.host.remember("can", garden.can);
    String cold = "winter" + this.festivalDay().getYear();
    if (Garden.winter(this.festivalDay()) && !garden.plants.isEmpty() && this.host.recall("frost").isEmpty()) {
      this.host.remember("frost", cold);
      this.host.say(this.text("garden.winter"), false);
      return;
    }
    if (garden.news && !garden.helpers.isEmpty()) {
      this.host.say(this.text("garden.helped", garden.helpers.get(0).name), false);
      this.host.act("garden.seen", "", result -> {
      });
    }
  }

  private void sign() {
    Garden garden = this.garden();
    String title = !this.host.own() ? this.text(this.park() ? "garden.parkOf" : "garden.titleOf", this.host.name()) : this.field == 0 ? this.text("garden.title") : this.fieldName(this.field);
    this.p.centered(title, SIGN[0] + 6, SIGN[1] + 4, SIGN[2] - 12, 10, GOLD, 1.0F);
    float y = SIGN[1] + 15;
    if (!this.host.own()) {
      this.p.centered(this.text("garden.care", number(garden.care)), SIGN[0] + 6, y + 1, SIGN[2] - 12, 9, WHITE, SMALL);
      return;
    }
    this.p.texture("icon_clover.png", SIGN[0] + 8, y, 10, 10);
    this.p.left(number(garden.money), SIGN[0] + 20, y, 11, GREEN, 1.0F);
    Seed next = null;
    for (Seed seed : Seed.values()) {
      next = seed.care() > garden.care && (next == null || seed.care() < next.care()) ? seed : next;
    }
    float left = SIGN[0] + 26 + Math.max(24, this.p.textWidth(number(garden.money), 1.0F));
    float width = SIGN[0] + SIGN[2] - 9 - left;
    this.explain(new float[] {left, y - 2, width, 15}, this.text("garden.careInfo") + "\n" + this.text("garden.careHow"));
    if (next == null) {
      this.p.centered(this.text("garden.care", number(garden.care)), left, y, width, 10, WHITE, SMALL);
      return;
    }
    this.p.centered(this.text("garden.next", this.seedName(next), number(garden.care), number(next.care())), left, y - 1, width, 8, WHITE, SMALL);
    this.bar(left, y + 7, width, 4, (float) garden.care / next.care(), 0xFF6CC24A);
  }

  // --- everything that stands in the garden ---

  /** Trees, wild plants, nice things, and the animal. What stands further down is in front of the others. */
  private void meadow(int season, boolean grows) {
    for (int line = MEADOW_FROM; line <= MEADOW_TO; line++) {
      if (!this.glass()) {
        this.wild(season, line);
      }
      if (!grows) {
        continue;
      }
      if (line == (int) TREE_GROUND) {
        for (int local = Garden.BEDS; local < Garden.PLACES; local++) {
          this.drawPlace(this.place(local));
        }
      }
      if (this.field == 0 && line == WALKS_AT) {
        this.walker(line);
      }
    }
  }

  private boolean plantedBed(Garden.Plant plant) {
    return plant != null && plant.kind() != null;
  }

  /** The plants at the back of a bed. They come before all neighbours in the front. */
  private void back(int place) {
    Garden.Plant plant = this.garden().at(place);
    if (this.garden().open(place) && this.plantedBed(plant)) {
      float[] slot = this.slot(place);
      if (this.wet(plant)) {
        this.p.rect(slot[0] + 3, slot[1] + 19, slot[2] - 6, 7, 0x48000820);
      }
      this.stems(place, plant, 0, AT_THE_BACK);
    }
  }

  private void stems(int place, Garden.Plant plant, int from, int to) {
    float[] slot = this.slot(place);
    for (int i = from; i < to; i++) {
      int sway = this.host.moving() && (this.time / 700 + i + place) % 2 == 0 ? 1 : 0;
      this.p.part(this.snowy() ? SNOWY_FLOWERS : FLOWERS, plant.stage() * 2 + sway, plant.kind().ordinal(), slot[0] + slot[2] / 2 - 18 + IN_A_BED[i][0], slot[1] - 21 + IN_A_BED[i][1]);
    }
  }

  private void drawPlace(int place) {
    float[] slot = this.slot(place);
    if (!this.garden().open(place)) {
      this.forSale(place, slot);
      return;
    }
    Garden.Plant plant = this.garden().at(place);
    boolean over = this.open < 0 && this.hovered(slot);
    boolean tree = Garden.treePlace(place);
    float middle = slot[0] + slot[2] / 2;
    float ground = tree ? slot[1] + 40 : slot[1] + 24;
    if (plant == null || plant.kind() == null) {
      if (this.host.own() && over) {
        this.p.rect(middle - 5, ground - 4, 10, 2, 0xD0FFFFFF);
        this.p.rect(middle - 1, ground - 8, 2, 10, 0xD0FFFFFF);
        this.explain(slot, this.text(tree ? "garden.emptyTree" : "garden.emptyBed"));
      }
      return;
    }
    Seed seed = plant.kind();
    int stage = plant.stage();
    if (over) {
      this.glow(middle, ground - 14, tree ? 80 : 60, 0x70FFF4B0);
    }
    if (tree) {
      float bend = this.host.moving() && stage > 1 ? (float) Math.sin(this.time / 1_400.0 + place) * 0.6F : 0.0F;
      this.p.part(this.snowy() ? SNOWY_TREE : TREE, stage, seed.ordinal() - Seed.OAK.ordinal(), middle - TREE.width() / 2.0F + bend, ground - 82, 1.0F, TREE_TINTS[this.season()]);
    } else {
      this.stems(place, plant, AT_THE_BACK, IN_A_BED.length);
    }
    if (plant.ripe()) {
      // Everything that is ripe glitters.
      for (int i = 0; i < 6 && this.host.moving(); i++) {
        float part = (this.time / 16 + i * 43) % 170 / 170.0F;
        float size = i % 3 == 0 ? 2 : 1;
        this.p.rect(middle - 20 + i * 8, ground - 16 - part * (tree ? 52 : 28), size, size, alpha(seed.gives() == null ? 0xFFF0A0 : 0xFFFFFF, 1.0F - part));
      }
    }
    if (over) {
      String state = plant.ripe() ? this.text(this.host.own() ? "garden.ripeHint" : "garden.grown") : this.text("garden.stage." + stage) + " · " + this.left(place, plant);
      this.explain(slot, this.seedName(seed) + "\n" + state);
    }
  }

  /** How long a plant still needs if nobody does anything. */
  private String left(int place, Garden.Plant plant) {
    boolean slow = Garden.winter(this.festivalDay()) && place / Garden.PLACES != Garden.GLASS && !plant.kind().hardy();
    int minutes = (plant.kind().time() - plant.growth) * 6 * (slow ? 2 : 1);
    return minutes < 60 ? this.text("garden.soon") : this.text("garden.hours", Math.round(minutes / 60.0F));
  }

  /** Weeds. Whoever buys the place gets a clean bed. The price is there as soon as the mouse is over them. */
  private void forSale(int place, float[] slot) {
    boolean tree = Garden.treePlace(place);
    float middle = slot[0] + slot[2] / 2;
    float ground = tree ? slot[1] + 40 : slot[1] + 24;
    this.p.part(WEEDS, tree ? 1 : 0, 0, middle - 30, ground - 27, 1.0F, this.snowy() ? 0xFFC8DCFF : WHITE);
    if (this.host.own() && this.open < 0 && this.hovered(slot)) {
      this.glow(middle, ground - 10, tree ? 60 : 56, 0x70FFF4B0);
      this.explain(slot, this.text(tree ? "garden.saleTree" : "garden.saleBed", number(this.garden().placePrice())));
    }
  }

  /** Everything from the market that the player owns, and the animal between it. */
  private void nice() {
    if (this.closed()) {
      return;
    }
    for (int line = PARK_FROM; line <= PARK_TO; line++) {
      if (line == WALKS_IN_PARK) {
        this.walker(line);
      }
      for (Garden.Thing thing : Garden.Thing.values()) {
        int[] at = THINGS[thing.ordinal()];
        if (at[1] == line && this.garden().things.contains(thing.key())) {
          float x = X + at[0] + this.shift(3.0F);
          float y = Y + at[1] + this.shiftY(3.0F);
          this.shadow(x, y, at[2]);
          this.p.part(THING_SHEET, thing.ordinal(), 0, x - 32, y - 68);
          if (this.hovered(new float[] {x - at[2], y - 30, at[2] * 2, 32})) {
            this.explain(new float[] {x - at[2], y - 30, at[2] * 2, 32}, this.text("garden.thing." + thing.key()));
          }
        }
      }
    }
  }

  /** Soft shadow on the ground, so nothing floats. */
  private void shadow(float x, float y, float half) {
    this.p.rect(x - half + 2, y - 1, half * 2 - 4, 1, 0x38081404);
    this.p.rect(x - half, y, half * 2, 2, 0x48081404);
    this.p.rect(x - half + 3, y + 2, half * 2 - 6, 1, 0x30081404);
  }

  private boolean wet(Garden.Plant plant) {
    return this.host.day().toString().equals(plant.watered);
  }

  /** Everything that grows on the meadow by itself. Under the snow, it is pale. */
  private void wild(int season, int line) {
    int tint = season == 2 ? 0xFFFFD8A0 : WHITE;
    for (int i = 0; i < WILD.length; i++) {
      int[] plant = WILD[i];
      if (plant[2] == line && this.garden().care >= plant[3]) {
        float bend = this.host.moving() && this.time / 800 % 2 == i % 2 ? 0.34F : 0;
        this.shadow(X + plant[1] + this.shift(3.0F), Y + plant[2] + this.shiftY(3.0F), 12);
        this.p.part(season == WINTER ? SNOWY_WILD : WILD_PLANTS, plant[0], 0, X + plant[1] - 16 + this.shift(3.0F) + bend, Y + plant[2] - 29 + this.shiftY(3.0F), 1.0F, tint);
      }
    }
  }

  /** The animal of the owner walks over the meadow. */
  private void walker(int line) {
    PetKind kind = PetKind.of(this.extras().pet);
    Pet pet = kind == null ? null : this.extras().pets.get(kind.key());
    if (pet == null) {
      return;
    }
    long now = this.host.moving() ? this.time : 0L;
    float way = now % 36_000L / 18_000.0F;
    boolean back = way > 1.0F;
    float part = back ? 2.0F - way : way;
    // It walks for a while and then stays where it is.
    float along = part < 0.4F ? part * 1.25F : part < 0.6F ? 0.5F : 0.5F + (part - 0.6F) * 1.25F;
    boolean rests = part >= 0.4F && part < 0.6F;
    boolean flies = kind.winged() || kind == PetKind.GHOST;
    float up = flies ? 16 + (float) Math.sin(now / 380.0) * 4 : rests ? 0 : (float) Math.abs(Math.sin(now / 190.0)) * 3;
    PetPicture.Pose pose = rests ? PetPicture.pose(kind, pet.mood, now) : now / 190 % 2 == 0 ? PetPicture.Pose.IDLE : PetPicture.Pose.BREATH;
    PetPicture.draw(this.p, kind, pet, pose, X + (this.park() ? 10 : 62) + along * 200 + this.shift(3.0F), Y + line - 31 - up + this.shiftY(3.0F), 2.0F / 3.0F);
  }

  private void birds(int season) {
    if (season == 3 || !this.host.moving() || this.night()) {
      return;
    }
    for (int i = 0; i < 4; i++) {
      float part = (this.time / 60.0F + i * 130) % 520 / 520.0F;
      float x = X - 10 + part * (W + 20);
      float y = Y + 26 + i * 9 + (float) Math.sin(part * 14 + i) * 4;
      boolean up = (this.time / 160 + i) % 2 == 0;
      this.p.rect(x, y, 2, 1, 0xC0344054);
      this.p.rect(x - 2, y - (up ? 1 : -1), 2, 1, 0xC0344054);
      this.p.rect(x + 2, y - (up ? 1 : -1), 2, 1, 0xC0344054);
    }
  }

  /** Butterflies and bees come to blooming flowers. */
  private void visitors(int season) {
    if (season > 1 || this.night()) {
      return;
    }
    long now = this.host.moving() ? this.time : 700L;
    int blooming = 0;
    for (int local = 0; local < Garden.PLACES; local++) {
      Garden.Plant plant = this.garden().at(this.place(local));
      blooming += plant != null && plant.stage() >= 3 ? 1 : 0;
    }
    for (int i = 0; i < Math.min(4, 1 + blooming / 2); i++) {
      double turn = now / (2_500.0 + i * 380) + i * 1.8;
      this.p.part(EasterPage.BUTTERFLY, (int) (now / 95 + i) % 4, i, X + 50 + i * 78 + (float) Math.cos(turn) * 34, Y + 138 + i % 2 * 40 + (float) Math.sin(turn * 2) * 11);
    }
    for (int i = 0; i < Math.min(3, blooming / 2); i++) {
      double turn = now / 1_600.0 + i * 2.4;
      this.p.part(EasterPage.BEE, (int) (now / 60 + i) % 2 + (Math.cos(turn) < 0 ? 0 : 2), 0, X + 80 + i * 90 + (float) Math.sin(turn) * 36, Y + 150 + (float) Math.sin(turn * 3) * 8);
    }
  }

  /** The can flies in, leans forward, and pours. For the whole garden, there is one for every row, and each of them flies along it. */
  private void rain() {
    long age = this.time - this.rainSince;
    if (age < 0 || age > RAIN_MS || !this.host.moving()) {
      return;
    }
    if (this.rainOn >= 0) {
      float[] slot = this.slot(this.rainOn);
      float ground = slot[1] + (Garden.treePlace(this.rainOn) ? 40 : 24);
      this.pour(slot[0] + slot[2] / 2, ground, age, RAIN_MS, Garden.treePlace(this.rainOn) ? 70 : 52);
      return;
    }
    float part = (float) age / RAIN_MS;
    float soft = part * part * (3 - 2 * part);
    float[][] rows = {{TREES[0], TREES[3], TREE_GROUND, 70}, {BEDS[5], BEDS[0], BED_GROUND[0], 54}, {BEDS[0], BEDS[5], BED_GROUND[1], 54}};
    for (float[] row : rows) {
      this.pour(X + row[0] + (row[1] - row[0]) * soft + this.shift(3.0F), Y + row[2] + this.shiftY(3.0F), age, RAIN_MS, row[3]);
    }
  }

  /** The can of the player at this computer, also in the garden of somebody else. */
  private Garden.Can can() {
    Garden.Can can = Garden.Can.of(this.host.own() ? this.garden().can : this.host.recall("can"));
    return can == null ? Garden.Can.RED : can;
  }

  /**
   * One can with its water.
   *
   * @param x middle of what gets the water
   * @param high how far the can hangs above the ground
   */
  private void pour(float x, float ground, long age, long whole, float high) {
    float in = Math.min(1.0F, age / 280.0F);
    float out = Math.min(1.0F, (whole - age) / 280.0F);
    float shown = Math.min(in, out);
    int tilt = Math.min(3, (int) (Math.min(age / 110.0F, (whole - age) / 90.0F)));
    float top = ground - high - 24 - (1 - shown) * 14 + (float) Math.sin(age / 170.0) * 1.4F;
    float left = x + 8 + (1 - shown) * 16;
    float mouthX = left + SPRAY[0];
    float mouthY = top + SPRAY[1] + tilt * 2;
    if (age > 330 && whole - age > 200) {
      float fall = ground - mouthY;
      for (int i = 0; i < 26; i++) {
        float part = ((age + i * 97) % 620) / 620.0F;
        float side = (i % 7 - 3) / 3.0F;
        // The water leaves the can to the side and then falls faster and faster.
        float dropX = mouthX - part * (5 + side * 9);
        float dropY = mouthY + side * 1.5F + part * part * fall;
        this.p.rect(dropX, dropY, 1, 1 + part * 2, i % 3 == 0 ? 0xFFE8FAFF : i % 3 == 1 ? 0xFF8CD4FF : 0xFF58B0F4);
      }
      for (int i = 0; i < 7; i++) {
        // Small splashes where it lands.
        float part = ((age + i * 131) % 420) / 420.0F;
        float side = (i - 3) * 3.2F;
        this.p.rect(mouthX - 5 + side + side * part * 0.5F, ground - (float) Math.sin(part * Math.PI) * 4, 1, 1, alpha(0xD0F2FF, 1.0F - part));
      }
    }
    this.p.part(CAN, tilt, this.can().ordinal(), left, top, 1.0F, alpha(0xFFFFFF, shown));
  }

  /** Petals, pollen, leaves, or snow, as it fits to the season. */
  private void weather(int season) {
    long now = this.host.moving() ? this.time : 0L;
    int count = season == 3 ? 70 : season == 1 ? 14 : 26;
    int[][] colors = {{0xFFB8D4, 0xFFFFFF}, {0xFFF4B0, 0xFFFFFF}, {0xE87C20, 0xD8502C}, {0xFFFFFF, 0xE4F0FF}};
    for (int i = 0; i < count; i++) {
      float speed = season == 1 ? 90.0F : season == 3 ? 40.0F : 50.0F;
      float fall = (now / speed + i * 41) % (H + 8) - 4;
      float x = ((i * 89 + 7) % W + (float) Math.sin(now / 850.0 + i) * 9 + now / 95.0F) % W;
      boolean flat = (now / 260 + i) % 2 == 0;
      float size = season == 3 ? i % 4 == 0 ? 2 : 1 : season == 1 ? 1 : 2;
      this.p.rect(X + x, Y + (season == 1 ? H - fall : fall), season == 2 && flat ? 3 : size, season == 2 && !flat ? 3 : season == 2 ? 1 : size, alpha(colors[season][i % 2], season == 1 ? 0.6F : 0.9F));
    }
  }

  /** The evening colors everything blue, and in summer the fireflies come out. */
  private void darkness(int season) {
    this.p.rect(X, Y, W, H, 0x780C1444);
    this.glow(X + 181 + this.shift(3.0F), Y + 102, 70, 0x70FFC860);
    for (int i = 0; i < 26 && season < WINTER && this.host.moving(); i++) {
      double turn = this.time / (1_900.0 + i % 5 * 300) + i;
      float light = (float) Math.sin(this.time / 420.0 + i * 1.7);
      if (light > 0) {
        float x = X + (i * 71 + 19) % W + (float) Math.cos(turn) * 9;
        float y = Y + 108 + i * 37 % 104 + (float) Math.sin(turn * 1.3) * 7;
        this.glow(x + 0.5F, y + 0.5F, 9, alpha(0xE8FF80, light * 0.7F));
        this.p.rect(x, y, 1, 1, alpha(0xF8FFC0, light));
      }
    }
  }

  // --- buttons and windows ---

  /** Leads to the other fields. */
  private void arrows() {
    for (int side : new int[] {-1, 1}) {
      if (this.field + side < PARK || this.field + side >= Math.min(Garden.FIELDS, this.garden().fields + (this.host.own() ? 1 : 0))) {
        continue;
      }
      float[] slot = side < 0 ? LEFT : RIGHT;
      this.button(slot, this.theme.button(), null);
      this.p.texture(side < 0 ? "icon_left.png" : "icon_right.png", slot[0] + 2, slot[1] + 1, 12, 12);
      this.explain(slot, this.fieldName(this.field + side));
    }
  }

  private String fieldName(int field) {
    return this.text(field == PARK ? "garden.park" : "garden.field." + field);
  }

  /** The next field is for sale. */
  private void offer() {
    this.p.rect(X, Y, W, H, 0x80060A04);
    this.panel(QUESTION);
    int price = Garden.fieldPrice(this.field);
    this.p.centered(this.text("garden.field." + this.field), QUESTION[0], QUESTION[1] + 7, QUESTION[2], 10, GOLD, 1.0F);
    this.paragraph(this.text("garden.fieldInfo." + this.field), QUESTION[0] + 10, QUESTION[1] + 20, QUESTION[2] - 20, WHITE, SMALL);
    this.price(YES, price);
    this.button(NO, this.theme.button(), this.text("garden.later"));
  }

  /** Button with a price in clovers. It is quiet while there are too few of them. */
  private void price(float[] slot, int price) {
    boolean enough = this.garden().money >= price;
    this.button(slot, enough ? ProfilePalette.SUCCESS : this.theme.button(), null);
    String text = number(price);
    float width = this.p.textWidth(text, 1.0F) + 12;
    float left = slot[0] + (slot[2] - width) / 2;
    this.p.texture("icon_clover.png", left, slot[1] + 3, 10, 10);
    this.p.left(text, left + 12, slot[1], slot[3], enough ? WHITE : RED, 1.0F);
  }

  private int ripe() {
    int ripe = 0;
    for (Garden.Plant plant : this.garden().plants.values()) {
      ripe += plant.ripe() ? 1 : 0;
    }
    return ripe;
  }

  /** Empty places where the same plant could grow once more. */
  private int again() {
    int again = 0;
    for (String place : this.garden().last.keySet()) {
      again += this.garden().plants.containsKey(place) ? 0 : 1;
    }
    return again;
  }

  private void buttons() {
    boolean own = this.host.own();
    if (this.park()) {
      if (own) {
        this.button(NICE, ProfilePalette.BUY, this.text("garden.parkBuy"));
        if (this.garden().things.isEmpty()) {
          float[] hint = {104, 150, 230, 26};
          this.panel(hint);
          this.p.centered(this.text("garden.parkEmpty"), hint[0] + 5, hint[1], hint[2] - 10, hint[3], WHITE, this.p.fitText(this.text("garden.parkEmpty"), hint[2] - 12, 1.0F));
        }
      }
      return;
    }
    this.button(WATER, ProfilePalette.WATER, this.text(own ? "garden.waterAll" : "garden.help"));
    if (!own) {
      return;
    }
    this.button(CANS, this.theme.button(), null);
    this.p.part(CAN_ICONS, this.can().ordinal(), 0, CANS[0] + 8.0F / 3, CANS[1] + 2.0F / 3, 1.0F / 3, WHITE);
    this.explain(CANS, this.text("garden.cans"));
    int ripe = this.ripe();
    int again = this.again();
    if (ripe > 0) {
      this.button(HARVEST, ProfilePalette.BUY, this.text("garden.harvestAll", ripe));
    } else if (again > 0) {
      this.button(HARVEST, ProfilePalette.SUCCESS, this.text("garden.replant", again));
      this.explain(HARVEST, this.text("garden.replantInfo"));
    }
    this.button(MARKET, this.theme.button(), null);
    this.p.texture("icon_market.png", MARKET[0] + 5, MARKET[1] + 2, 10, 10);
    this.p.centered(this.text("market.title"), MARKET[0] + 15, MARKET[1], MARKET[2] - 18, MARKET[3], WHITE, 1.0F);
    this.button(CLOSED, this.extras().closed ? ProfilePalette.DANGER : this.theme.button(), null);
    this.p.texture(this.extras().closed ? "icon_lock.png" : "icon_friends.png", CLOSED[0] + 5, CLOSED[1] + 3, 8, 8);
    this.explain(CLOSED, this.text(this.extras().closed ? "garden.closed" : "garden.opened") + "\n" + this.text("garden.closedInfo"));
    List<String> names = new ArrayList<>();
    for (Garden.Helper helper : this.garden().helpers) {
      if (!names.contains(helper.name)) {
        names.add(helper.name);
      }
    }
    if (!names.isEmpty()) {
      this.explain(WATER, this.text("garden.helpers") + "\n" + String.join(", ", names));
    }
  }

  private void window() {
    Garden.Plant plant = this.garden().at(this.open);
    this.p.rect(X, Y, W, H, 0x70060A04);
    if (!this.garden().open(this.open)) {
      this.panel(QUESTION);
      this.p.centered(this.text("garden.askPlace"), QUESTION[0], QUESTION[1] + 9, QUESTION[2], 10, GOLD, 1.0F);
      this.p.centered(this.text("garden.askPlaceInfo"), QUESTION[0] + 6, QUESTION[1] + 23, QUESTION[2] - 12, 10, WHITE, SMALL);
      this.price(YES, this.garden().placePrice());
      this.button(NO, this.theme.button(), this.text("garden.later"));
      return;
    }
    if (plant == null) {
      this.seeds();
      return;
    }
    Seed seed = plant.kind();
    if (seed == null) {
      return;
    }
    this.panel(PLANT);
    int stage = plant.stage();
    float x = PLANT[0] + 58;
    float width = PLANT[2] - 66;
    this.p.card(new float[] {PLANT[0] + 7, PLANT[1] + 8, 44, 58}, this.theme.divider(), 0xFF24341C);
    this.picture(seed, stage, PLANT[0] + 29, PLANT[1] + 58, WHITE);
    this.p.text(this.seedName(seed), x, PLANT[1] + 9, GOLD, this.p.fitText(this.seedName(seed), width, 1.0F));
    this.p.text(this.text("garden.stage." + stage) + " (" + (stage + 1) + "/" + Garden.STAGES + ")", x, PLANT[1] + 22, WHITE, 1.0F);
    this.bar(x, PLANT[1] + 35, width, 8, (stage + (float) plant.progress()) / (Garden.STAGES - 1), stage == Garden.STAGES - 1 ? 0xFFFFC840 : 0xFF6CC24A);
    boolean wet = this.wet(plant);
    boolean slow = Garden.winter(this.festivalDay()) && this.open / Garden.PLACES != Garden.GLASS && !seed.hardy();
    String info = plant.ripe() ? this.text("garden.grown") : this.left(this.open, plant) + (slow ? " · " + this.text("garden.slow") : "");
    String more = seed.gives() != null ? this.text("garden.willBring", this.text("decoration." + seed.gives())) : this.text(wet ? "garden.wet" : "garden.dry");
    float under = this.paragraph(info, x, PLANT[1] + 46, width, WHITE, SMALL);
    this.paragraph(more, x, under + 1, width, MUTED, SMALL);
    if (this.host.own()) {
      this.button(PLANT_WATER, wet ? this.theme.button() : ProfilePalette.SUCCESS, this.text("garden.water"));
      this.button(PLANT_REMOVE, ProfilePalette.DANGER, this.text(this.removing ? "garden.sure" : "garden.remove"));
    }
  }

  /** @param ground where the plant stands */
  private void picture(Seed seed, int stage, float middle, float ground, int color) {
    if (seed.tree()) {
      this.p.part(TREE, stage, seed.ordinal() - Seed.OAK.ordinal(), middle - 25, ground - 54, 2.0F / 3.0F, color);
    } else {
      this.p.part(FLOWERS, stage * 2, seed.ordinal(), middle - 18, ground - 45, 1.0F, color);
    }
  }

  private List<Seed> choices() {
    List<Seed> choices = new ArrayList<>();
    for (Seed seed : Seed.values()) {
      if (seed.tree() == Garden.treePlace(this.open)) {
        choices.add(seed);
      }
    }
    return choices;
  }

  private float[] seedSlot(int index) {
    return new float[] {SEEDS[0] + 6 + index % SEEDS_WIDE * 38, SEEDS[1] + 21 + index / SEEDS_WIDE * 51, 36, 49};
  }

  private int lastSeedRow() {
    return Math.max(0, (this.choices().size() + SEEDS_WIDE - 1) / SEEDS_WIDE - SEEDS_HIGH);
  }

  /** The seeds that are visible right now. */
  private List<Seed> shownSeeds() {
    List<Seed> choices = this.choices();
    int from = Math.min(this.seedRow, this.lastSeedRow()) * SEEDS_WIDE;
    return choices.subList(from, Math.min(choices.size(), from + SEEDS_WIDE * SEEDS_HIGH));
  }

  @Override
  public void scroll(int step) {
    if (this.open >= 0 && this.garden().at(this.open) == null) {
      this.seedRow = Math.max(0, Math.min(this.lastSeedRow(), this.seedRow + step));
    }
  }

  private void seeds() {
    this.panel(SEEDS);
    int all = this.choices().size();
    int open = 0;
    for (Seed seed : this.choices()) {
      open += this.garden().care >= seed.care() ? 1 : 0;
    }
    this.p.centered(this.text("garden.choose") + " (" + open + "/" + all + ")", SEEDS[0], SEEDS[1] + 6, SEEDS[2], 10, GOLD, 1.0F);
    int last = this.lastSeedRow();
    if (last > 0) {
      this.button(SEEDS_UP, this.seedRow > 0 ? this.theme.button() : ProfilePalette.of("eclipse").button(), null);
      this.button(SEEDS_DOWN, this.seedRow < last ? this.theme.button() : ProfilePalette.of("eclipse").button(), null);
      for (int i = 0; i < 4; i++) {
        this.p.rect(SEEDS_UP[0] + 6 - i, SEEDS_UP[1] + 5 + i, 1 + i * 2, 1, WHITE);
        this.p.rect(SEEDS_DOWN[0] + 6 - i, SEEDS_DOWN[1] + 8 - i, 1 + i * 2, 1, WHITE);
      }
      float track = SEEDS_DOWN[1] - SEEDS_UP[1] - SEEDS_UP[3] - 4;
      float handle = track * SEEDS_HIGH / (SEEDS_HIGH + last);
      this.p.rect(SEEDS_UP[0] + 5, SEEDS_UP[1] + SEEDS_UP[3] + 2, 3, track, 0x60000000);
      this.p.rect(SEEDS_UP[0] + 5, SEEDS_UP[1] + SEEDS_UP[3] + 2 + (track - handle) * this.seedRow / last, 3, handle, GOLD);
    }
    List<Seed> shown = this.shownSeeds();
    for (int i = 0; i < shown.size(); i++) {
      Seed seed = shown.get(i);
      float[] slot = this.seedSlot(i);
      boolean known = this.garden().care >= seed.care();
      boolean enough = this.garden().money >= seed.price();
      boolean over = this.hovered(slot);
      this.p.card(slot, over && known ? GOLD : seed.gives() != null ? 0xFFB49CFF : this.theme.divider(), known ? over ? 0xFF38582C : 0xFF24341C : 0xFF14180E);
      this.p.pushClip(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2);
      if (seed.tree()) {
        this.p.part(TREE, Garden.STAGES - 1, seed.ordinal() - Seed.OAK.ordinal(), slot[0] + slot[2] / 2 - 19, slot[1] + 5, 0.5F, known ? WHITE : 0xFF30382C);
      } else {
        this.p.part(FLOWERS, (Garden.STAGES - 1) * 2 + (over && this.host.moving() ? (int) (this.time / 260 % 2) : 0), seed.ordinal(), slot[0] + slot[2] / 2 - 18, slot[1] + 1, 1.0F, known ? WHITE : 0xFF30382C);
      }
      this.p.popClip();
      if (!known) {
        this.p.texture("icon_lock.png", slot[0] + slot[2] - 11, slot[1] + 2, 9, 9);
        this.p.rect(slot[0] + 1, slot[1] + slot[3] - 10, slot[2] - 2, 9, 0xB0101408);
        this.p.centered(number(seed.care()), slot[0], slot[1] + slot[3] - 10, slot[2], 9, GOLD, SMALL);
      } else {
        this.p.rect(slot[0] + 1, slot[1] + slot[3] - 10, slot[2] - 2, 9, 0xA0101408);
        String price = seed.price() == 0 ? this.text("garden.free") : number(seed.price());
        float wide = this.p.textWidth(price, SMALL);
        float left = slot[0] + (slot[2] - wide - (seed.price() == 0 ? 0 : 8)) / 2;
        if (seed.price() > 0) {
          this.p.texture("icon_clover.png", left, slot[1] + slot[3] - 9.5F, 7, 7);
          left += 8;
        }
        this.p.left(price, left, slot[1] + slot[3] - 10, 9, enough ? 0xFFB8F0A0 : RED, SMALL);
      }
      if (!known) {
        this.explain(slot, this.seedName(seed) + "\n" + this.text("garden.locked", number(seed.care())));
      } else {
        String gift = seed.gives() == null ? "" : "\n" + this.text("garden.willBring", this.text("decoration." + seed.gives()));
        this.explain(slot, this.seedName(seed) + "\n" + this.text("garden.brings", Garden.PIECES, number(seed.value())) + gift);
      }
    }
  }

  // --- clicks ---

  @Override
  protected void press() {
    if (this.closed()) {
      return;
    }
    if (this.open >= 0) {
      this.pressWindow();
      return;
    }
    boolean own = this.host.own();
    int fields = Math.min(Garden.FIELDS, this.garden().fields + (own ? 1 : 0));
    if (this.field > PARK && this.clicked(LEFT)) {
      this.field--;
      return;
    }
    if (this.field < fields - 1 && this.clicked(RIGHT)) {
      this.field++;
      return;
    }
    if (!this.ours()) {
      if (this.clicked(YES)) {
        this.buy("field:", "garden.bought");
      } else if (this.clicked(NO)) {
        this.field = 0;
      }
      return;
    }
    if (this.park()) {
      if (own && this.clicked(NICE)) {
        this.host.open(new MarketPage(this.host, MarketPage.Tab.THINGS));
      }
      return;
    }
    if (this.clicked(WATER)) {
      if (own) {
        this.host.act("garden.water", "all", result -> this.watered(result, -1));
      } else {
        this.host.visit(true, result -> this.watered(result, -1));
      }
      return;
    }
    if (own && this.clicked(CANS)) {
      this.host.open(new MarketPage(this.host, MarketPage.Tab.CANS));
      return;
    }
    if (own && this.clicked(MARKET)) {
      this.host.open(new MarketPage(this.host, MarketPage.Tab.SELL));
      return;
    }
    if (own && this.clicked(CLOSED)) {
      this.host.act("closed", String.valueOf(!this.extras().closed), this::worked);
      return;
    }
    if (own && (this.ripe() > 0 || this.again() > 0) && this.clicked(HARVEST)) {
      if (this.ripe() > 0) {
        this.harvest("all");
      } else {
        this.host.act("garden.replant", "", result -> {
          if (this.worked(result)) {
            this.host.play(PageHost.Sound.PET);
            this.host.say(this.text("garden.replanted"), false);
          }
        });
      }
      return;
    }
    // The front row lies on top of the others.
    for (int local : new int[] {6, 7, 8, 9, 10, 11, 0, 1, 2, 3, 4, 5, 12, 13, 14, 15}) {
      int place = this.place(local);
      Garden.Plant plant = this.garden().at(place);
      if (!this.hovered(this.slot(place)) || !own && plant == null) {
        continue;
      }
      if (own && plant != null && plant.ripe()) {
        this.harvest(String.valueOf(place));
        return;
      }
      this.host.play(PageHost.Sound.CLICK);
      this.open = place;
      this.seedRow = 0;
      this.removing = false;
      return;
    }
  }

  /** @param which number of a place, or "all" */
  private void harvest(String which) {
    List<Integer> places = new ArrayList<>();
    for (int local = 0; local < Garden.PLACES; local++) {
      Garden.Plant plant = this.garden().at(this.place(local));
      if (plant != null && plant.ripe() && (which.equals("all") || which.equals(String.valueOf(this.place(local))))) {
        places.add(this.place(local));
      }
    }
    int all = which.equals("all") ? this.ripe() : 1;
    Garden.Plant one = places.size() == 1 ? this.garden().at(places.get(0)) : null;
    this.host.act("garden.harvest", which, result -> {
      if (!this.worked(result)) {
        return;
      }
      this.host.play(PageHost.Sound.REWARD);
      String what = all == 1 && one != null ? this.seedName(one.kind()) : this.text("garden.pieces");
      this.host.say(this.text("garden.harvested", number(all * Garden.PIECES), what), false);
      for (int place : places) {
        float[] slot = this.slot(place);
        if (this.host.moving()) {
          this.sparks.burst(slot[0] + slot[2] / 2, slot[1] + 14, 26, 46, this.time, 0xFFE07A, 0x8CE070, 0xFFB0C8, 0xFFFFFF);
        }
      }
    });
  }

  private void buy(String what, String message) {
    this.host.act("garden.buy", what, result -> {
      if (this.worked(result)) {
        this.host.play(PageHost.Sound.REWARD);
        this.host.say(this.text(message), false);
        if (this.host.moving()) {
          this.sparks.burst(X + W / 2, Y + H / 2, 60, 90, this.time, 0x8CE070, 0xFFE07A, 0xFFFFFF);
        }
      }
    });
  }

  private void pressWindow() {
    int place = this.open;
    if (!this.garden().open(place)) {
      boolean yes = this.clicked(YES);
      if (yes || this.clicked(NO) || !this.hovered(QUESTION)) {
        this.open = -1;
      }
      if (yes) {
        this.buy("place:" + place, "garden.bought");
      }
      return;
    }
    if (this.garden().at(place) != null) {
      if (this.host.own() && this.clicked(PLANT_WATER)) {
        this.open = -1;
        this.host.act("garden.water", String.valueOf(place), result -> this.watered(result, place));
      } else if (this.host.own() && this.clicked(PLANT_REMOVE)) {
        if (this.removing) {
          this.open = -1;
          this.host.act("garden.remove", String.valueOf(place), this::worked);
        }
        this.removing = true;
      } else if (!this.hovered(PLANT)) {
        this.open = -1;
      }
      return;
    }
    if (this.lastSeedRow() > 0 && (this.clicked(SEEDS_UP) || this.clicked(SEEDS_DOWN))) {
      this.scroll(this.hovered(SEEDS_UP) ? -1 : 1);
      return;
    }
    List<Seed> shown = this.shownSeeds();
    for (int i = 0; i < shown.size(); i++) {
      if (!this.clicked(this.seedSlot(i))) {
        continue;
      }
      Seed seed = shown.get(i);
      if (this.garden().care < seed.care()) {
        this.host.say(this.text("garden.locked", number(seed.care())), true);
        return;
      }
      if (this.garden().money < seed.price()) {
        this.host.say(this.text("error.not_enough_clover"), true);
        return;
      }
      this.open = -1;
      this.host.act("garden.plant", place + ":" + seed.key(), result -> {
        if (this.worked(result)) {
          this.host.play(PageHost.Sound.PET);
          this.host.say(this.text("garden.planted", this.seedName(seed)), false);
          float[] slot = this.slot(place);
          if (this.host.moving()) {
            this.sparks.burst(slot[0] + slot[2] / 2, slot[1] + 22, 22, 34, this.time, 0x8C6640, 0x6C4828, 0xA0DC70);
          }
        }
      });
      return;
    }
    if (!this.hovered(SEEDS)) {
      this.open = -1;
    }
  }

  private void watered(ActionResult result, int place) {
    if (this.worked(result)) {
      this.rainSince = this.time;
      this.rainOn = place;
      this.host.play(PageHost.Sound.WATER);
      this.host.say(this.text(this.host.own() ? "garden.watered" : "garden.thanks", this.host.name()), false);
    }
  }
}
