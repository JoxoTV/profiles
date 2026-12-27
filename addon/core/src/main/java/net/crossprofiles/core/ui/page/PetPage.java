package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetItem;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.ProfilePalette;

/** The room of the animals: a big picture that moves, everything about the animal, its look, its feats, and all kinds in the shop. */
public final class PetPage extends CardPage {

  private enum Tab {
    INFO,
    LOOK,
    FEATS,
    KINDS;

    private String key() {
      return this.name().toLowerCase(Locale.ROOT);
    }
  }

  private static final float[] PANEL = {214, 50, 176, 203};
  private static final float[] STAGE = {60, 126, 140, 92};
  private static final float[] NAME = {66, 228, 128, 16};
  private static final float[] RENAME = {178, 230, 14, 12};
  private static final float[] STROKE = {66, 212, 128, 14};
  private static final float[] ACTION = {222, 233, 160, 15};
  private static final float[] QUESTION = {109, 104, 220, 66};
  private static final float[] YES = {117, 147, 100, 16};
  private static final float[] NO = {221, 147, 100, 16};
  private static final float MIDDLE = 130.0F;
  private static final float GROUND = 212.0F;
  private static final long HEART_MS = 1_500L;
  private static final long EVOLUTION_MS = 3_200L;
  private static final int[] HEARTS = {0xFF5C78, 0xFF8CA8, 0xFFB4C8};

  /** @param born when the heart started to rise */
  private record Heart(float x, long born, int color) {
  }

  private final List<Heart> hearts = new ArrayList<>();
  private Tab tab;
  /** The kind that the player looks at. It is the one on the card, unless they look around in the shop. */
  private PetKind shown;
  private PetKind asking;
  private boolean naming;
  private String draft = "";
  private long touched = -10_000L;
  private Pet.Stage before;
  private long evolvedAt = -EVOLUTION_MS;
  private boolean checked;

  public PetPage(PageHost host) {
    super(host, ProfilePalette.of("honey_oak"));
    this.shown = PetKind.of(host.profile().extras.pet);
    this.tab = this.shown == null && host.own() ? Tab.KINDS : Tab.INFO;
    this.shown = this.shown == null && host.own() ? PetKind.CAT : this.shown;
    int tabs = Tab.values().length;
    this.explains("pets", null, STAGE, new float[] {NAME[0], NAME[1], NAME[2], NAME[3]}, this.tabSlot(Tab.LOOK.ordinal(), tabs), this.tabSlot(Tab.KINDS.ordinal(), tabs), this.tabSlot(Tab.FEATS.ordinal(), tabs));
  }

  /** The animal of the shown kind, or null if the player does not have it. */
  private Pet pet() {
    return this.shown == null ? null : this.extras().pets.get(this.shown.key());
  }

  private boolean founder() {
    return RankCatalog.isFounderAccount(this.host.name());
  }

  private String kindName(PetKind kind) {
    return this.text("pet.kind." + kind.key());
  }

  private String title(PetKind kind, Pet pet) {
    return pet == null || pet.name.isEmpty() ? this.kindName(kind) : pet.name;
  }

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_pets_far.png", 6.0F);
    this.layer("page_pets_middle.png", 2.0F);
    this.motes();
    if (this.shown != null) {
      this.watchStage();
      this.drawAnimal();
    }
    this.layer("page_pets_near.png", 5.0F);
    this.drawHearts();
    if (this.shown == null) {
      float[] slot = {84, 118, 270, 40};
      this.panel(slot);
      this.p.centered(this.text("pet.none"), slot, WHITE, 1.0F);
    } else {
      this.nameplate();
      this.drawPanel();
    }
    this.p.popClip();
    this.border("page_pets.png", this.text("pet.title"), this.host.own());
    this.sparks.draw(this.p, this.time);
    this.drawFlights();
    if (this.asking != null) {
      this.question();
    }
  }

  /** Dust in the light of the window. */
  private void motes() {
    for (int i = 0; i < 16 && this.host.moving(); i++) {
      float part = (this.time / 40.0F + i * 37) % 260 / 260.0F;
      float x = X + 40 + (i * 53) % 110 + (float) Math.sin(this.time / 1_100.0 + i) * 8;
      this.p.rect(x, Y + 60 + part * 110, 1, 1, alpha(0xFFF4C0, 0.5F * (float) Math.sin(part * Math.PI)));
    }
  }

  // --- the animal ---

  /** Notices that the animal has reached a new stage since somebody looked at it the last time. */
  private void watchStage() {
    Pet pet = this.pet();
    if (pet == null || !this.host.own()) {
      return;
    }
    String key = "stage." + this.shown.key();
    String known = this.host.recall(key);
    String now = pet.stage().key();
    if (known.equals(now)) {
      return;
    }
    if (!known.isEmpty() && this.host.moving()) {
      for (Pet.Stage stage : Pet.Stage.values()) {
        if (stage.key().equals(known) && stage.ordinal() < pet.stage().ordinal()) {
          this.before = stage;
          this.evolvedAt = this.time;
          this.host.play(PageHost.Sound.MAGIC);
          this.host.say(this.text("pet.evolved", this.title(this.shown, pet), this.text("pet.stage." + now)), false);
        }
      }
    }
    this.host.remember(key, now);
  }

  private void drawAnimal() {
    Pet pet = this.pet();
    long age = this.time - this.evolvedAt;
    float x = MIDDLE + this.shift(2.0F);
    boolean preview = pet == null;
    Pet.Stage stage = preview ? Pet.Stage.ADULT : pet.stage();
    String color = preview ? this.shown.colors().get(0) : pet.color;
    PetItem item = preview ? null : PetItem.of(pet.item);
    float scale = 2.0F;
    PetPicture.Pose pose = this.time - this.touched < 900L && this.host.moving() ? (this.time - this.touched) / 150L % 2 == 0 ? PetPicture.Pose.HAPPY : PetPicture.Pose.IDLE
        : preview && !this.host.moving() ? PetPicture.Pose.IDLE : PetPicture.pose(this.shown, preview ? "curious" : pet.mood, this.host.moving() ? this.time : 0L);
    float bob = this.shown == PetKind.GHOST || this.shown.winged() && pose != PetPicture.Pose.SLEEP && this.shown != PetKind.DRAGON ? (this.host.moving() ? (float) Math.sin(this.time / 420.0) * 3 - 5 : -4) : 0;
    // A soft shadow on the rug.
    float wide = (stage == Pet.Stage.BABY ? 22 : 34) + bob;
    this.p.rect(x - wide, GROUND - 5, wide * 2, 5, 0x30000000);
    this.p.rect(x - wide + 5, GROUND - 7, wide * 2 - 10, 9, 0x30000000);
    if (stage == Pet.Stage.MASTER) {
      this.glow(x, GROUND - 44, 130 + 10 * this.pulse(2_600, 0), alpha(0xFFD860, 0.45F));
      this.aura(x);
    } else if (stage == Pet.Stage.SPECIAL) {
      this.glow(x, GROUND - 40, 110, alpha(0xB0E8FF, 0.3F));
    }
    float left = x - PetPicture.SIZE * scale / 2;
    float top = GROUND - 46 * scale + bob;
    if (age >= 0 && age < EVOLUTION_MS && this.before != null) {
      this.evolve(age, left, top, scale, color, item, stage);
      return;
    }
    int tint = this.shown == PetKind.GHOST ? 0xE0FFFFFF : WHITE;
    PetPicture.draw(this.p, this.shown, stage, color, item, pose, left, top, scale, tint);
    if (pose == PetPicture.Pose.SLEEP) {
      this.snore(x + 20, GROUND - 40);
    }
    this.companion(x);
  }

  /** The animal of a visitor sits next to the other one, and both are happy together. */
  private void companion(float x) {
    if (this.host.own() || this.host.profile().viewer == null || this.host.profile().viewer.company == null) {
      return;
    }
    PetKind kind = PetKind.of(this.host.profile().viewer.company.pet);
    Pet pet = kind == null ? null : this.host.profile().viewer.company.pets.get(kind.key());
    if (pet == null) {
      return;
    }
    boolean happy = this.time - this.touched < 1_400L;
    boolean greets = this.host.moving() && (happy ? this.time / 170 % 2 == 0 : this.time % 7_000L < 600L);
    PetPicture.draw(this.p, kind, pet, greets ? PetPicture.Pose.HAPPY : PetPicture.pose(kind, "curious", this.host.moving() ? this.time : 0L), x - 82, GROUND - 38, 1.0F);
    if (greets && this.time % 7_000L < 600L) {
      this.heart(x - 58, GROUND - 48, HEARTS[1], 1.0F);
    }
  }

  private void aura(float x) {
    for (int i = 0; i < 12 && this.host.moving(); i++) {
      double turn = this.time / 1_500.0 + i * Math.PI / 6;
      float px = x + (float) Math.cos(turn) * (46 + i % 3 * 6);
      float py = GROUND - 42 + (float) Math.sin(turn * 1.5) * 38;
      this.p.rect(px, py, i % 2 + 1, i % 2 + 1, alpha(0xFFE88C, 0.5F + 0.5F * (float) Math.sin(this.time / 200.0 + i)));
    }
  }

  private void snore(float x, float y) {
    for (int i = 0; i < 3 && this.host.moving(); i++) {
      float part = (this.time / 14 + i * 60) % 180 / 180.0F;
      this.p.text(i == 0 ? "z" : "Z", x + part * 14 + (float) Math.sin(part * 6) * 2, y - part * 24, alpha(0xE0ECFF, 1.0F - part), i == 2 ? 1.0F : SMALL);
    }
  }

  /** The old and the new look take turns, faster and faster, until a flash shows the new one. */
  private void evolve(long age, float left, float top, float scale, String color, PetItem item, Pet.Stage stage) {
    float part = (float) age / EVOLUTION_MS;
    float x = left + PetPicture.SIZE * scale / 2;
    float y = GROUND - 42;
    this.glow(x, y, 60 + part * 130, alpha(0xFFF0B0, 0.4F + part * 0.6F));
    for (int i = 0; i < 16; i++) {
      double turn = i * Math.PI / 8 + part * 7;
      float far = 70 * (1 - part % 0.34F * 2.9F);
      this.p.rect(x + (float) Math.cos(turn) * far, y + (float) Math.sin(turn) * far, 2, 2, alpha(0xFFE070, 0.9F));
    }
    boolean next = part > 0.78F || (int) (Math.pow(part, 2.2) * 26) % 2 == 1;
    PetPicture.draw(this.p, this.shown, next ? stage : this.before, color, part > 0.78F ? item : null, PetPicture.Pose.IDLE, left, top, scale, part > 0.72F && part < 0.84F ? 0x80FFFFFF : WHITE);
    if (part > 0.72F && part < 0.9F) {
      this.glow(x, y, 220, alpha(0xFFFFFF, 1.0F - (part - 0.72F) / 0.18F));
    }
    if (part > 0.8F && this.sparks.isEmpty()) {
      this.sparks.burst(x, y, 60, 84, this.time, 0xFFE07A, 0xFFFFFF, 0x9CE8FF);
    }
  }

  private void drawHearts() {
    this.hearts.removeIf(heart -> this.time - heart.born >= HEART_MS);
    for (Heart heart : this.hearts) {
      float part = (float) (this.time - heart.born) / HEART_MS;
      if (part >= 0) {
        this.heart(heart.x + (float) Math.sin(part * 7 + heart.x) * 4, GROUND - 66 - part * 46, heart.color, 1.0F - Math.max(0.0F, part - 0.6F) / 0.4F);
      }
    }
  }

  private void heart(float x, float y, int color, float alpha) {
    int tone = alpha(color, alpha);
    this.p.rect(x, y, 3, 2, tone);
    this.p.rect(x + 4, y, 3, 2, tone);
    this.p.rect(x - 1, y + 1, 9, 2, tone);
    this.p.rect(x, y + 3, 7, 1, tone);
    this.p.rect(x + 1, y + 4, 5, 1, tone);
    this.p.rect(x + 2, y + 5, 3, 1, tone);
    this.p.rect(x + 3, y + 6, 1, 1, tone);
    this.p.rect(x, y + 1, 1, 1, alpha(0xFFFFFF, alpha));
  }

  private void nameplate() {
    Pet pet = this.pet();
    this.panel(NAME);
    if (this.naming) {
      String text = this.draft + (this.time / 500L % 2 == 0 ? "_" : "");
      this.p.left(text, NAME[0] + 6, NAME[1], NAME[3], GOLD, this.p.fitText(text, NAME[2] - 30, 1.0F));
    } else {
      this.p.centered(this.title(this.shown, pet), NAME[0] + 4, NAME[1], NAME[2] - (this.host.own() && pet != null ? 22 : 8), NAME[3], WHITE, 1.0F);
    }
    if (this.host.own() && pet != null) {
      this.p.button(RENAME, this.naming ? ProfilePalette.SUCCESS : this.theme.button(), this.hovered(RENAME));
      this.p.texture(this.naming ? "icon_check.png" : "icon_edit.png", RENAME[0] + 3, RENAME[1] + 1, 8, 8);
      this.explain(RENAME, this.text(this.naming ? "pet.saveName" : "pet.rename"));
    }
    if (pet != null && this.hovered(STAGE)) {
      this.explain(STAGE, this.text("pet.strokeHint"));
    }
  }

  // --- the panel at the right side ---

  private float[] tabSlot(int index, int count) {
    float wide = (PANEL[2] - 8) / count;
    return new float[] {PANEL[0] + 4 + index * wide, PANEL[1] + 4, wide - 2, 15};
  }

  private Tab[] tabs() {
    return this.host.own() ? Tab.values() : new Tab[] {Tab.INFO, Tab.FEATS};
  }

  private void drawPanel() {
    this.panel(PANEL);
    Tab[] tabs = this.tabs();
    List<String> names = new ArrayList<>();
    for (Tab one : tabs) {
      names.add(this.text("pet.tab." + one.key()));
    }
    this.choices(i -> this.tabSlot(i, tabs.length), names, List.of(tabs).indexOf(this.tab));
    Pet pet = this.pet();
    if (this.tab == Tab.KINDS) {
      this.drawKinds();
    } else if (pet == null) {
      this.offer();
    } else {
      switch (this.tab) {
        case LOOK -> this.drawLook(pet);
        case FEATS -> this.drawFeats(pet);
        default -> this.drawInfo(pet);
      }
    }
  }

  private void drawInfo(Pet pet) {
    float x = PANEL[0] + 9;
    float width = PANEL[2] - 18;
    float y = PANEL[1] + 26;
    int level = pet.level();
    this.p.text(this.text("pet.level", level), x, y, GOLD, 1.0F);
    String stage = this.text("pet.stage." + pet.stage().key());
    this.p.text(stage, x + width - this.p.textWidth(stage, 1.0F), y, stageColor(pet.stage()), 1.0F);
    boolean top = level >= Pet.TOP_LEVEL;
    this.bar(x, y + 12, width, 9, top ? 1.0F : (float) pet.progress() / Pet.needed(level), top ? 0xFFFFC840 : 0xFF6CC24A);
    String points = top ? this.text("pet.top") : this.text("pet.points", pet.progress(), Pet.needed(level));
    this.p.centered(points, x, y + 23, width, 8, MUTED, SMALL);
    Pet.Stage next = top ? null : this.next(pet.stage());
    if (next != null) {
      this.p.centered(this.text("pet.next", this.text("pet.stage." + next.key()), next.from()), x, y + 32, width, 8, MUTED, SMALL);
    }
    float line = y + 46;
    line = this.fact(this.text("pet.kindLabel"), this.kindName(this.shown), x, line, width);
    line = this.fact(this.text("pet.strokes"), number(pet.strokes), x, line, width);
    if (!pet.since.isEmpty()) {
      line = this.fact(this.text("pet.since"), DATE.format(LocalDate.parse(pet.since)), x, line, width);
    }
    line = this.fact(this.text("pet.wears"), pet.item.isEmpty() ? "-" : this.text("pet.item." + pet.item), x, line, width);
    line = this.fact(this.text("pet.featsLabel"), pet.feats.size() + "/" + Pet.FEATS.size(), x, line, width);
    this.p.text(this.text("pet.mood"), x, line + 3, MUTED, 1.0F);
    if (this.host.own()) {
      List<String> moods = new ArrayList<>();
      for (String mood : Pet.MOODS) {
        moods.add(this.text("pet.moods." + mood));
      }
      this.choices(this::moodSlot, moods, Pet.MOODS.indexOf(pet.mood));
    } else {
      String shown = this.text("pet.moods." + pet.mood);
      this.p.text(shown, x + width - this.p.textWidth(shown, 1.0F), line + 3, WHITE, 1.0F);
    }
    if (this.host.own()) {
      boolean active = this.extras().pet.equals(this.shown.key());
      this.button(ACTION, active ? this.theme.button() : ProfilePalette.SUCCESS, this.text(active ? "pet.hide" : "pet.show"));
    } else {
      this.button(ACTION, ProfilePalette.SUCCESS, this.text("pet.stroke"));
    }
  }

  private Pet.Stage next(Pet.Stage stage) {
    return Pet.Stage.values()[Math.min(Pet.Stage.values().length - 1, stage.ordinal() + 1)];
  }

  private static int stageColor(Pet.Stage stage) {
    return switch (stage) {
      case BABY -> 0xFFC4E8A0;
      case YOUNG -> 0xFF78E070;
      case ADULT -> 0xFF6CB8FF;
      case SPECIAL -> 0xFFC890FF;
      case MASTER -> 0xFFFFC040;
    };
  }

  private float fact(String label, String value, float x, float y, float width) {
    this.p.text(label, x, y, MUTED, 1.0F);
    float room = width - this.p.textWidth(label, 1.0F) - 6;
    float scale = this.p.fitText(value, room, 1.0F);
    this.p.text(value, x + width - this.p.textWidth(value, scale), y, WHITE, scale);
    return y + 11;
  }

  private float[] moodSlot(int index) {
    return new float[] {PANEL[0] + 8 + index % 3 * 54, PANEL[1] + 141 + index / 3 * 17, 52, 15};
  }

  // --- colors and things to wear ---

  private float[] colorSlot(int index) {
    return new float[] {PANEL[0] + 8 + index * 32.4F, PANEL[1] + 34, 30, 36};
  }

  private float[] itemSlot(int index) {
    return new float[] {PANEL[0] + 8 + index % 3 * 54, PANEL[1] + 84 + index / 3 * 38, 52, 36};
  }

  private void drawLook(Pet pet) {
    int level = this.founder() ? Pet.TOP_LEVEL : pet.level();
    this.p.text(this.text("pet.colors"), PANEL[0] + 9, PANEL[1] + 24, GOLD, 1.0F);
    for (int i = 0; i < this.shown.colors().size(); i++) {
      String color = this.shown.colors().get(i);
      float[] slot = this.colorSlot(i);
      boolean open = level >= PetKind.colorLevel(i);
      this.choice(slot, color.equals(pet.color), open);
      PetPicture.draw(this.p, this.shown, pet.stage() == Pet.Stage.BABY ? Pet.Stage.YOUNG : pet.stage(), color, null, PetPicture.Pose.IDLE, slot[0] - 1, slot[1] - 1, 2.0F / 3.0F, open ? WHITE : 0xFF585868);
      if (!open) {
        this.p.texture("icon_lock.png", slot[0] + slot[2] - 9, slot[1] + 1, 8, 8);
      }
      this.explain(slot, this.text("pet.color." + color) + (open ? "" : "\n" + this.text("pet.fromLevel", PetKind.colorLevel(i))));
    }
    this.p.text(this.text("pet.items"), PANEL[0] + 9, PANEL[1] + 74, GOLD, 1.0F);
    for (int i = 0; i <= PetItem.values().length; i++) {
      PetItem item = i == 0 ? null : PetItem.values()[i - 1];
      float[] slot = this.itemSlot(i);
      boolean open = item == null || level >= item.level();
      String key = item == null ? "" : item.key();
      this.choice(slot, key.equals(pet.item), open);
      PetPicture.draw(this.p, this.shown, pet.stage(), pet.color, item, PetPicture.Pose.IDLE, slot[0] + 10, slot[1] + 1, 2.0F / 3.0F, open ? WHITE : 0xFF585868);
      if (!open) {
        this.p.texture("icon_lock.png", slot[0] + slot[2] - 10, slot[1] + 2, 8, 8);
      }
      this.explain(slot, this.text(item == null ? "pet.nothing" : "pet.item." + key) + (open ? "" : "\n" + this.text("pet.fromLevel", item.level())));
    }
  }

  private void choice(float[] slot, boolean chosen, boolean open) {
    this.p.card(slot, chosen ? GOLD : this.hovered(slot) && open ? WHITE : this.theme.divider(), chosen ? 0xFF4A3414 : 0xFF1C120C);
  }

  // --- feats ---

  private void drawFeats(Pet pet) {
    float x = PANEL[0] + 8;
    float y = PANEL[1] + 25;
    for (String feat : Pet.FEATS) {
      boolean done = pet.feats.contains(feat);
      this.p.card(new float[] {x, y, PANEL[2] - 16, 23}, done ? 0xFF6CA040 : this.theme.divider(), done ? 0xFF203014 : 0xFF1C120C);
      this.p.texture(done ? "icon_check.png" : "icon_lock.png", x + 5, y + 6, 10, 10);
      String name = this.text("pet.feat." + feat + ".name");
      this.p.text(name, x + 21, y + 3.5F, done ? GOLD : WHITE, this.p.fitText(name, PANEL[2] - 44, 1.0F));
      String info = this.text("pet.feat." + feat + ".info");
      this.p.text(info, x + 21, y + 14, MUTED, this.p.fitText(info, PANEL[2] - 44, SMALL));
      y += 24.6F;
    }
  }

  // --- all kinds ---

  private float[] kindSlot(int index) {
    return new float[] {PANEL[0] + 6 + index % 4 * 41.5F, PANEL[1] + 24 + index / 4 * 52, 39.5F, 50};
  }

  private void drawKinds() {
    for (PetKind kind : PetKind.values()) {
      float[] slot = this.kindSlot(kind.ordinal());
      Pet pet = this.extras().pets.get(kind.key());
      this.choice(slot, kind == this.shown, true);
      PetPicture.draw(this.p, kind, pet == null ? Pet.Stage.ADULT : pet.stage(), pet == null ? kind.colors().get(0) : pet.color, pet == null ? null : PetItem.of(pet.item),
          this.hovered(slot) && this.host.moving() && this.time / 240 % 2 == 0 ? PetPicture.Pose.HAPPY : PetPicture.Pose.IDLE, slot[0] + 4, slot[1], 2.0F / 3.0F, pet == null ? 0xFFB0B0C0 : WHITE);
      String name = this.kindName(kind);
      this.p.centered(name, slot[0], slot[1] + 32, slot[2], 8, WHITE, SMALL);
      boolean active = this.extras().pet.equals(kind.key());
      if (pet != null) {
        this.p.centered(this.text("pet.level", pet.level()), slot[0], slot[1] + 40, slot[2], 8, active ? GREEN : MUTED, SMALL);
      } else {
        boolean free = this.free();
        this.p.centered(free ? this.text("pet.free") : number(kind.price()), slot[0], slot[1] + 40, slot[2], 8, free ? GREEN : GOLD, SMALL);
      }
      if (active) {
        this.p.texture("icon_check.png", slot[0] + slot[2] - 9, slot[1] + 1, 8, 8);
      }
    }
    Pet pet = this.pet();
    String about = this.text("pet.about." + this.shown.key());
    this.paragraph(about, PANEL[0] + 92, PANEL[1] + 130, PANEL[2] - 98, MUTED, SMALL);
    boolean active = this.extras().pet.equals(this.shown.key());
    if (pet != null) {
      this.button(ACTION, active ? this.theme.button() : ProfilePalette.SUCCESS, this.text(active ? "pet.hide" : "pet.show"));
    } else {
      this.offerButton();
    }
  }

  /** The first animal costs nothing, and none of them does for JoxoTV. */
  private boolean free() {
    return this.extras().pets.isEmpty() || this.founder();
  }

  private void offer() {
    float x = PANEL[0] + 10;
    this.p.centered(this.kindName(this.shown), x, PANEL[1] + 30, PANEL[2] - 20, 12, GOLD, 1.0F);
    this.paragraph(this.text("pet.about." + this.shown.key()), x, PANEL[1] + 48, PANEL[2] - 20, WHITE, 1.0F);
    this.offerButton();
  }

  private void offerButton() {
    boolean free = this.free();
    boolean enough = free || this.host.coins() >= this.shown.price();
    this.button(ACTION, enough ? ProfilePalette.BUY : this.theme.button(), free ? this.text("pet.take") : this.text("pet.buy", number(this.shown.price())));
  }

  private void question() {
    this.p.rect(X, Y, W, H, 0x90000000);
    this.panel(QUESTION);
    PetPicture.draw(this.p, this.asking, Pet.Stage.BABY, this.asking.colors().get(0), null, PetPicture.Pose.IDLE, QUESTION[0] + 4, QUESTION[1] - 6, 1.0F, WHITE);
    this.p.centered(this.text("pet.question", this.kindName(this.asking)), QUESTION[0] + 50, QUESTION[1] + 8, QUESTION[2] - 56, 12, WHITE, 1.0F);
    this.p.centered(this.free() ? this.text("pet.free") : this.text("pet.price", number(this.asking.price())), QUESTION[0] + 50, QUESTION[1] + 22, QUESTION[2] - 56, 12, GOLD, 1.0F);
    this.button(YES, ProfilePalette.SUCCESS, this.text("pet.yes"));
    this.button(NO, this.theme.button(), this.text("pet.no"));
  }

  // --- clicks ---

  @Override
  protected void press() {
    if (this.asking != null) {
      this.answer();
      return;
    }
    if (this.shown == null) {
      return;
    }
    Tab[] tabs = this.tabs();
    for (int i = 0; i < tabs.length; i++) {
      if (this.clicked(this.tabSlot(i, tabs.length))) {
        this.tab = tabs[i];
        this.naming = false;
        return;
      }
    }
    Pet pet = this.pet();
    if (pet != null && this.host.own() && this.clicked(RENAME)) {
      if (this.naming) {
        this.submit();
      } else {
        this.naming = true;
        this.draft = pet.name;
      }
      return;
    }
    if (pet != null && GuiSlots.contains(STAGE, this.mouseX, this.mouseY)) {
      this.stroke();
      return;
    }
    if (this.clicked(ACTION)) {
      this.act(pet);
      return;
    }
    if (!this.host.own()) {
      return;
    }
    if (this.tab == Tab.KINDS) {
      for (PetKind kind : PetKind.values()) {
        if (this.clicked(this.kindSlot(kind.ordinal()))) {
          this.shown = kind;
          this.naming = false;
          return;
        }
      }
    } else if (this.tab == Tab.INFO && pet != null) {
      for (int i = 0; i < Pet.MOODS.size(); i++) {
        if (this.clicked(this.moodSlot(i))) {
          this.change("pet.mood", Pet.MOODS.get(i));
          return;
        }
      }
    } else if (this.tab == Tab.LOOK && pet != null) {
      this.dress(pet);
    }
  }

  private void act(Pet pet) {
    if (!this.host.own()) {
      this.stroke();
    } else if (pet != null) {
      if (this.tab == Tab.INFO || this.tab == Tab.KINDS) {
        boolean active = this.extras().pet.equals(this.shown.key());
        this.host.act("pet.show", active ? "" : this.shown.key(), this::worked);
      }
    } else if (!this.free() && this.host.coins() < this.shown.price()) {
      this.host.say(this.text("error.missing_coins", number(this.shown.price() - this.host.coins())), true);
    } else {
      this.asking = this.shown;
    }
  }

  private void dress(Pet pet) {
    int level = this.founder() ? Pet.TOP_LEVEL : pet.level();
    for (int i = 0; i < this.shown.colors().size(); i++) {
      if (this.clicked(this.colorSlot(i))) {
        if (level < PetKind.colorLevel(i)) {
          this.host.say(this.text("pet.fromLevel", PetKind.colorLevel(i)), true);
        } else {
          this.change("pet.color", this.shown.colors().get(i));
        }
        return;
      }
    }
    for (int i = 0; i <= PetItem.values().length; i++) {
      if (this.clicked(this.itemSlot(i))) {
        PetItem item = i == 0 ? null : PetItem.values()[i - 1];
        if (item != null && level < item.level()) {
          this.host.say(this.text("pet.fromLevel", item.level()), true);
        } else {
          this.change("pet.item", item == null ? "" : item.key());
        }
        return;
      }
    }
  }

  private void change(String action, String value) {
    this.host.act(action, this.shown.key() + ":" + value, this::worked);
  }

  private void answer() {
    PetKind kind = this.asking;
    if (this.clicked(YES)) {
      this.asking = null;
      this.host.act("pet.get", kind.key(), result -> {
        if (this.worked(result)) {
          this.shown = kind;
          this.tab = Tab.INFO;
          this.touched = this.time;
          this.host.remember("stage." + kind.key(), Pet.Stage.BABY.key());
          this.host.play(PageHost.Sound.REWARD);
          this.host.say(this.text("pet.welcome", this.kindName(kind)), false);
          if (this.host.moving()) {
            this.sparks.burst(MIDDLE, GROUND - 40, 50, 74, this.time, 0xFFE07A, 0xFF8CA8, 0x9CE8FF, 0xB4F0A0);
          }
        }
      });
    } else if (this.clicked(NO)) {
      this.asking = null;
    }
  }

  private void stroke() {
    if (this.time - this.touched < 500L && this.host.moving()) {
      return;
    }
    if (this.host.own() && !this.extras().pet.equals(this.shown.key())) {
      this.touched = this.time;
      return;
    }
    this.touched = this.time;
    this.host.play(PageHost.Sound.PET);
    this.host.visit(false, result -> {
      if (!result.ok && "pet_happy".equals(result.code)) {
        this.host.say(this.host.problem(result), false);
      } else if (this.worked(result) && this.host.moving()) {
        for (int i = 0; i < 6; i++) {
          this.hearts.add(new Heart(MIDDLE - 30 + this.sparks.random() * 56, this.time + i * 90L, HEARTS[i % HEARTS.length]));
        }
      }
    });
  }

  // --- the name ---

  @Override
  public boolean typing() {
    return this.naming;
  }

  @Override
  public void type(char character) {
    if (this.naming && this.draft.length() < Pet.NAME_LENGTH && !Character.isISOControl(character)) {
      String typed = this.draft + character;
      // A space at the end belongs to the next word.
      this.draft = character == ' ' && !this.draft.isEmpty() && !this.draft.endsWith(" ") ? typed : Pet.cleanName(typed + "x").replaceAll("x$", "");
    }
  }

  @Override
  public void backspace() {
    this.draft = this.draft.isEmpty() ? "" : this.draft.substring(0, this.draft.length() - 1);
  }

  @Override
  public void submit() {
    this.naming = false;
    this.host.act("pet.name", this.shown.key() + ":" + Pet.cleanName(this.draft), result -> {
      if (this.worked(result)) {
        this.host.say(this.text("ui.saved"), false);
      }
    });
  }
}
