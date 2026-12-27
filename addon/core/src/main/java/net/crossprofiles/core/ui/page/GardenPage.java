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

/** The garden of a player: twelve beds and four trees that grow while they play. Its look follows the seasons and the time of the day. */
public final class GardenPage extends CardPage {

  private static final String[] SEASONS = {"spring", "summer", "autumn", "winter"};
  /** Middle of the places on the page. The same numbers live in GardenScene in tools/art. */
  private static final float[] TREES = {40, 132, 218, 310};
  private static final float TREE_GROUND = 124.0F;
  private static final float[] BEDS = {36, 91, 146, 204, 259, 314};
  private static final float[] BED_GROUND = {170, 214};
  private static final int IN_A_BED = 3;
  /** The leaves get darker in autumn and pale in winter. */
  private static final int[] TREE_TINTS = {WHITE, WHITE, 0xFFFFC48C, 0xFFC4D4FC};
  private static final Painter.Sheet FLOWERS = new Painter.Sheet("garden_flowers.png", 10, 11, 32, 40);
  private static final Painter.Sheet TREE = new Painter.Sheet("garden_trees.png", 5, 7, 76, 88);
  private static final Painter.Sheet CAN = new Painter.Sheet("garden_can.png", 1, 1, 34, 28);
  private static final float[] WATER = {48, 50, 96, 15};
  private static final float[] CLOSED = {294, 50, 96, 15};
  private static final float[] SEEDS = {61, 78, 316, 128};
  private static final float[] PLANT = {114, 92, 210, 92};
  private static final float[] PLANT_WATER = {122, 162, 95, 16};
  private static final float[] PLANT_REMOVE = {221, 162, 95, 16};
  private static final long RAIN_MS = 1_700L;

  private final Supplier<LocalDateTime> clock;
  /** Place whose window is open, or -1. */
  private int open = -1;
  private boolean removing;
  /** When the can started to rain, and on which place. -1 is the whole garden. */
  private long rainSince = -RAIN_MS;
  private int rainOn = -1;
  private boolean greeted;

  /** @param clock time at this computer. In the evening it gets dark here, too */
  public GardenPage(PageHost host, Supplier<LocalDateTime> clock) {
    super(host, ProfilePalette.of("mossy_forest"));
    this.clock = clock;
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
    if (Garden.treePlace(place)) {
      return new float[] {X + TREES[place - Garden.BEDS] - 22 + sx, Y + TREE_GROUND - 40 + sy, 44, 48};
    }
    return new float[] {X + BEDS[place % 6] - 25 + sx, Y + BED_GROUND[place / 6] - 27 + sy, 50, 32};
  }

  @Override
  protected void paint() {
    this.greet();
    int season = season(this.host.day());
    String layers = "page_garden_" + SEASONS[season];
    this.p.pushClip(X, Y, W, H);
    this.layer(layers + "_far.png", 1.5F);
    this.birds(season);
    this.layer(layers + "_middle.png", 3.0F);
    if (!this.closed()) {
      for (int place = Garden.BEDS; place < Garden.BEDS + Garden.TREES; place++) {
        this.drawPlace(place);
      }
      this.walker();
      for (int place = 0; place < Garden.BEDS; place++) {
        this.drawPlace(place);
      }
      this.visitors(season);
    }
    this.rain();
    this.layer(layers + "_near.png", 7.0F);
    this.weather(season);
    if (this.night()) {
      this.darkness(season);
    }
    if (this.closed()) {
      float[] slot = {84, 118, 270, 40};
      this.panel(slot);
      this.p.centered(this.text("garden.private"), slot, WHITE, 1.0F);
    } else {
      this.buttons();
      if (this.open >= 0) {
        this.window();
      }
    }
    this.p.popClip();
    this.border("page_garden.png", null, false);
    this.sign();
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
    if (garden.news && !garden.helpers.isEmpty()) {
      this.host.say(this.text("garden.helped", garden.helpers.get(0).name), false);
      this.host.act("garden.seen", "", result -> {
      });
    }
  }

  private void sign() {
    int care = this.garden().care;
    String title = this.host.own() ? this.text("garden.title") : this.text("garden.titleOf", this.host.name());
    this.p.centered(title, SIGN[0] + 6, SIGN[1] + 4, SIGN[2] - 12, 10, GOLD, 1.0F);
    Seed next = null;
    for (Seed seed : Seed.values()) {
      next = seed.care() > care && (next == null || seed.care() < next.care()) ? seed : next;
    }
    if (next == null || !this.host.own()) {
      this.p.centered(this.text("garden.care", number(care)), SIGN[0] + 6, SIGN[1] + 16, SIGN[2] - 12, 9, WHITE, SMALL);
      return;
    }
    String text = this.text("garden.next", this.seedName(next), number(care), number(next.care()));
    this.p.centered(text, SIGN[0] + 6, SIGN[1] + 14, SIGN[2] - 12, 8, WHITE, SMALL);
    this.bar(SIGN[0] + 35, SIGN[1] + 22, SIGN[2] - 70, 5, (float) care / next.care(), 0xFF6CC24A);
  }

  // --- everything that stands in the garden ---

  private void drawPlace(int place) {
    float[] slot = this.slot(place);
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
      this.p.part(TREE, stage, seed.ordinal() - Seed.OAK.ordinal(), middle - TREE.width() / 2.0F + bend, ground - 82, 1.0F, TREE_TINTS[season(this.host.day())]);
    } else {
      for (int i = 0; i < IN_A_BED; i++) {
        int sway = this.host.moving() && (this.time / 700 + i + place) % 2 == 0 ? 1 : 0;
        this.p.part(FLOWERS, stage * 2 + sway, seed.ordinal(), middle - 16 + (i - 1) * 15, ground - 37 + (i == 1 ? 2 : 0));
      }
    }
    if (seed.gives() != null && stage == Garden.STAGES - 1 && this.host.moving()) {
      for (int i = 0; i < 4; i++) {
        float part = (this.time / 16 + i * 43) % 170 / 170.0F;
        this.p.rect(middle - 18 + i * 12, ground - 20 - part * 22, 1, 1, alpha(0xFFFFFF, 1.0F - part));
      }
    }
    if (over) {
      String state = stage == Garden.STAGES - 1 ? this.text("garden.grown") : this.text("garden.percent", Math.round(plant.progress() * 100));
      this.explain(slot, this.seedName(seed) + "\n" + this.text("garden.stage." + stage) + " · " + state);
    }
  }

  /** The animal of the owner walks over the meadow. */
  private void walker() {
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
    PetPicture.draw(this.p, kind, pet, pose, X + 62 + along * 200 + this.shift(3.0F), Y + 117 - up + this.shiftY(3.0F), 2.0F / 3.0F);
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
    for (Garden.Plant plant : this.garden().plants.values()) {
      blooming += plant.stage() >= 3 ? 1 : 0;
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

  private void rain() {
    long age = this.time - this.rainSince;
    if (age < 0 || age > RAIN_MS || !this.host.moving()) {
      return;
    }
    for (int place = 0; place < Garden.BEDS + Garden.TREES; place++) {
      if (this.rainOn >= 0 && this.rainOn != place || this.garden().at(place) == null) {
        continue;
      }
      float[] slot = this.slot(place);
      float x = slot[0] + slot[2] / 2;
      float y = Garden.treePlace(place) ? slot[1] - 2 : slot[1] - 16;
      long late = age - (this.rainOn < 0 ? place % 6 * 60L : 0L);
      if (late < 0) {
        continue;
      }
      if (this.rainOn >= 0 || place % 3 == 1) {
        this.p.part(CAN, 0, 0, x - 8, y - 10 + (float) Math.sin(late / 160.0) * 1.5F, 1.0F, alpha(0xFFFFFF, Math.min(1.0F, (RAIN_MS - age) / 300.0F)));
      }
      for (int i = 0; i < 12; i++) {
        float part = (late / 5 + i * 23) % 100 / 100.0F;
        this.p.rect(x - 16 + i * 29 % 32, y + 10 + part * 26, 1, 2, alpha(0x8CD4FF, 0.9F - part * 0.5F));
      }
    }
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
    for (int i = 0; i < 26 && season < 3 && this.host.moving(); i++) {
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

  private void buttons() {
    boolean own = this.host.own();
    this.button(WATER, ProfilePalette.SUCCESS, this.text(own ? "garden.waterAll" : "garden.help"));
    if (own) {
      this.button(CLOSED, this.theme.button(), this.text(this.extras().closed ? "garden.closed" : "garden.opened"));
      this.explain(CLOSED, this.text("garden.closedInfo"));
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
  }

  private void window() {
    Garden.Plant plant = this.garden().at(this.open);
    this.p.rect(X, Y, W, H, 0x70060A04);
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
    this.p.card(new float[] {PLANT[0] + 7, PLANT[1] + 8, 44, 56}, this.theme.divider(), 0xFF24341C);
    this.picture(seed, stage, PLANT[0] + 29, PLANT[1] + 58, WHITE);
    this.p.text(this.seedName(seed), x, PLANT[1] + 9, GOLD, this.p.fitText(this.seedName(seed), width, 1.0F));
    this.p.text(this.text("garden.stage." + stage) + " (" + (stage + 1) + "/" + Garden.STAGES + ")", x, PLANT[1] + 22, WHITE, 1.0F);
    this.bar(x, PLANT[1] + 35, width, 8, (stage + (float) plant.progress()) / (Garden.STAGES - 1), stage == Garden.STAGES - 1 ? 0xFFFFC840 : 0xFF6CC24A);
    boolean wet = this.host.day().toString().equals(plant.watered);
    String info = stage == Garden.STAGES - 1 ? seed.gives() == null ? this.text("garden.grown") : this.text("garden.brings", this.text("decoration." + seed.gives()))
        : seed.gives() != null ? this.text("garden.willBring", this.text("decoration." + seed.gives())) : this.text(wet ? "garden.wet" : "garden.dry");
    this.paragraph(info, x, PLANT[1] + 48, width, MUTED, SMALL);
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
      this.p.part(FLOWERS, stage * 2, seed.ordinal(), middle - 16, ground - 37, 1.0F, color);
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

  private static float[] seedSlot(int index) {
    return new float[] {SEEDS[0] + 6 + index % 6 * 51, SEEDS[1] + 20 + index / 6 * 53, 49, 51};
  }

  private void seeds() {
    this.panel(SEEDS);
    this.p.centered(this.text("garden.choose"), SEEDS[0], SEEDS[1] + 6, SEEDS[2], 10, GOLD, 1.0F);
    List<Seed> choices = this.choices();
    for (int i = 0; i < choices.size(); i++) {
      Seed seed = choices.get(i);
      float[] slot = seedSlot(i);
      boolean known = this.garden().care >= seed.care();
      boolean over = this.hovered(slot);
      this.p.card(slot, over && known ? GOLD : seed.gives() != null ? 0xFF8C78D8 : this.theme.divider(), known ? 0xFF24341C : 0xFF14180E);
      this.p.pushClip(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2);
      this.picture(seed, Garden.STAGES - 1, slot[0] + slot[2] / 2, slot[1] + 41, known ? WHITE : 0xFF30382C);
      this.p.popClip();
      if (known) {
        this.p.centered(this.seedName(seed), slot[0], slot[1] + 41, slot[2], 9, WHITE, SMALL);
      } else {
        this.p.texture("icon_lock.png", slot[0] + slot[2] - 11, slot[1] + 2, 9, 9);
        this.p.centered(number(seed.care()), slot[0], slot[1] + 41, slot[2], 9, GOLD, SMALL);
      }
      if (!known) {
        this.explain(slot, this.seedName(seed) + "\n" + this.text("garden.locked", number(seed.care())));
      } else if (seed.gives() != null) {
        this.explain(slot, this.seedName(seed) + "\n" + this.text("garden.willBring", this.text("decoration." + seed.gives())));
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
    if (this.clicked(WATER)) {
      if (this.host.own()) {
        this.host.act("garden.water", "all", result -> this.watered(result, -1));
      } else {
        this.host.visit(true, result -> this.watered(result, -1));
      }
      return;
    }
    if (this.host.own() && this.clicked(CLOSED)) {
      this.host.act("closed", String.valueOf(!this.extras().closed), this::worked);
      return;
    }
    // The front row lies on top of the others.
    for (int place : new int[] {6, 7, 8, 9, 10, 11, 0, 1, 2, 3, 4, 5, 12, 13, 14, 15}) {
      if (this.hovered(this.slot(place)) && (this.host.own() || this.garden().at(place) != null)) {
        this.host.play(PageHost.Sound.CLICK);
        this.open = place;
        this.removing = false;
        return;
      }
    }
  }

  private void pressWindow() {
    int place = this.open;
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
    List<Seed> choices = this.choices();
    for (int i = 0; i < choices.size(); i++) {
      if (!this.clicked(seedSlot(i))) {
        continue;
      }
      Seed seed = choices.get(i);
      if (this.garden().care < seed.care()) {
        this.host.say(this.text("garden.locked", number(seed.care())), true);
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
