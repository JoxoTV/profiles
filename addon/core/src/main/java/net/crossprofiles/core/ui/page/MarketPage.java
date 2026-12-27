package net.crossprofiles.core.ui.page;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.crossprofiles.core.shared.Garden;
import net.crossprofiles.core.shared.Garden.Seed;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** The market of the garden. It buys the harvest at prices that change every day, and sells cans, nice things, and new fields. */
public final class MarketPage extends CardPage {

  /** Parts of the market. */
  public enum Tab {
    SELL,
    CANS,
    THINGS,
    FIELDS;

    private String key() {
      return this.name().toLowerCase(Locale.ROOT);
    }
  }

  private static final Painter.Sheet FLOWERS = new Painter.Sheet("garden_flowers.png", 10, Seed.OAK.ordinal(), 36, 48);
  private static final Painter.Sheet TREE = new Painter.Sheet("garden_trees.png", 5, Seed.values().length - Seed.OAK.ordinal(), 76, 88);
  private static final Painter.Sheet CAN = new Painter.Sheet("garden_can.png", 4, Garden.Can.values().length, 48, 48);
  private static final Painter.Sheet THING = new Painter.Sheet("garden_things.png", Garden.Thing.values().length, 1, 64, 72);
  private static final int LAST = Garden.STAGES - 1;
  private static final int WIDE = 5;
  private static final int HIGH = 2;
  private static final float[] PANEL = {54, 86, 330, 164};
  private static final float[] ALL = {149, 231, 140, 15};
  private static final float[] MONEY = {54, 49, 60, 15};

  private Tab tab;
  private int row;

  public MarketPage(PageHost host, Tab tab) {
    super(host, ProfilePalette.of("honey_oak"));
    this.tab = tab;
  }

  private Garden garden() {
    return this.extras().garden;
  }

  private static float[] tabSlot(int index) {
    return new float[] {PANEL[0] + index * 83, PANEL[1] - 18, 81, 16};
  }

  private static float[] cell(int index) {
    return new float[] {PANEL[0] + 6 + index % WIDE * 64, PANEL[1] + 6 + index / WIDE * 69, 62, 67};
  }

  /** Everything in the barn, in the order of the seeds. */
  private List<Seed> barn() {
    List<Seed> barn = new ArrayList<>();
    for (Seed seed : Seed.values()) {
      if (this.garden().barn.containsKey(seed.key())) {
        barn.add(seed);
      }
    }
    return barn;
  }

  private int worth(Seed seed) {
    return Garden.worth(seed, this.garden().barn.getOrDefault(seed.key(), 0), this.host.day());
  }

  private List<Seed> shown() {
    List<Seed> barn = this.barn();
    int from = Math.min(this.row, this.last()) * WIDE;
    return barn.subList(from, Math.min(barn.size(), from + WIDE * HIGH));
  }

  private int last() {
    return Math.max(0, (this.barn().size() + WIDE - 1) / WIDE - HIGH);
  }

  // --- drawing ---

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_market_far.png", 1.5F);
    this.layer("page_market_middle.png", 3.0F);
    this.lights();
    this.layer("page_market_near.png", 6.0F);
    this.panel(PANEL);
    Tab[] tabs = Tab.values();
    List<String> labels = new ArrayList<>();
    for (Tab one : tabs) {
      labels.add(this.text("market." + one.key()));
    }
    this.choices(MarketPage::tabSlot, labels, this.tab.ordinal());
    switch (this.tab) {
      case SELL -> this.sell();
      case CANS -> this.cans();
      case THINGS -> this.things();
      case FIELDS -> this.fields();
    }
    this.p.popClip();
    this.border("page_market.png", this.text("market.title"), false);
    this.money();
    this.sparks.draw(this.p, this.time);
  }

  /** Bulbs on a string below the roof. */
  private void lights() {
    for (int i = 0; i < 12; i++) {
      float x = X + 16 + i * 29 + this.shift(3.0F);
      float y = Y + 40 + (float) Math.sin(i * Math.PI / 2) * 2;
      this.p.rect(x - 14, y - 3, 29, 1, 0xFF3C2010);
      int color = new int[] {0xFFE07A, 0xFF9C7C, 0x9CE8A0, 0x9CD4FF}[i % 4];
      this.glow(x + 1.5F, y + 1, 18, alpha(color, 0.35F + 0.25F * this.pulse(1_300, i * 2)));
      this.p.rect(x, y - 2, 3, 5, 0xFF000000 | color);
      this.p.rect(x, y - 2, 1, 2, WHITE);
    }
  }

  private void money() {
    this.p.card(MONEY, GOLD, 0xFF1C2814);
    this.p.texture("icon_clover.png", MONEY[0] + 4, MONEY[1] + 2.5F, 10, 10);
    this.p.left(number(this.garden().money), MONEY[0] + 17, MONEY[1], MONEY[3], GREEN, this.p.fitText(number(this.garden().money), MONEY[2] - 20, 1.0F));
    this.explain(MONEY, this.text("market.money"));
  }

  private void sell() {
    List<Seed> shown = this.shown();
    if (shown.isEmpty()) {
      this.p.texture("icon_basket.png", X + W / 2 - 18, PANEL[1] + 38, 36, 36);
      this.p.centered(this.text("market.empty"), PANEL[0], PANEL[1] + 82, PANEL[2], 10, WHITE, 1.0F);
      this.p.centered(this.text("market.emptyInfo"), PANEL[0], PANEL[1] + 96, PANEL[2], 10, MUTED, SMALL);
      return;
    }
    int all = 0;
    for (Seed seed : this.barn()) {
      all += this.worth(seed);
    }
    for (int i = 0; i < shown.size(); i++) {
      Seed seed = shown.get(i);
      float[] slot = cell(i);
      boolean over = this.hovered(slot);
      this.p.card(slot, over ? GOLD : this.theme.divider(), over ? 0xFF38582C : 0xFF24341C);
      this.p.pushClip(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2);
      if (seed.tree()) {
        this.p.part(TREE, LAST, seed.ordinal() - Seed.OAK.ordinal(), slot[0] + slot[2] / 2 - 19, slot[1] + 3, 0.5F, WHITE);
      } else {
        this.p.part(FLOWERS, LAST * 2, seed.ordinal(), slot[0] + slot[2] / 2 - 18, slot[1] + 1);
      }
      this.p.popClip();
      this.p.text(this.garden().barn.get(seed.key()) + "x", slot[0] + 4, slot[1] + 4, WHITE, 1.0F);
      int rate = Garden.rate(seed, this.host.day());
      this.trend(slot[0] + slot[2] - 10, slot[1] + 4, rate);
      this.p.rect(slot[0] + 1, slot[1] + slot[3] - 14, slot[2] - 2, 13, 0xC0101408);
      String price = number(this.worth(seed));
      float left = slot[0] + (slot[2] - this.p.textWidth(price, 1.0F) - 11) / 2;
      this.p.texture("icon_clover.png", left, slot[1] + slot[3] - 12.5F, 9, 9);
      this.p.left(price, left + 11, slot[1] + slot[3] - 14, 13, GOLD, 1.0F);
      this.explain(slot, this.text("garden.seed." + seed.key()) + "\n" + this.text("market.rate", rate));
    }
    this.button(ALL, ProfilePalette.SUCCESS, this.text("market.sellAll", number(all)));
    int last = this.last();
    for (int i = 0; i <= last && last > 0; i++) {
      this.p.rect(PANEL[0] + PANEL[2] - 6, PANEL[1] + 10 + i * 9, 3, 7, i == this.row ? GOLD : 0xFF4A4957);
    }
  }

  /** Green and up on a good day, red and down on a bad one. */
  private void trend(float x, float y, int rate) {
    if (rate == 100) {
      this.p.rect(x, y + 3, 6, 2, MUTED);
      return;
    }
    boolean up = rate > 100;
    int color = up ? GREEN : RED;
    for (int i = 0; i < 3; i++) {
      this.p.rect(x + 2 - i, up ? y + i : y + 6 - i, 2 + i * 2, 1, color);
    }
    this.p.rect(x + 2, up ? y + 3 : y, 2, 4, color);
  }

  private void cans() {
    for (Garden.Can can : Garden.Can.values()) {
      float[] slot = cell(can.ordinal());
      boolean owned = this.garden().owns(can);
      boolean chosen = can.key().equals(this.garden().can);
      boolean over = this.hovered(slot);
      this.p.card(slot, chosen ? GOLD : over ? WHITE : this.theme.divider(), chosen ? 0xFF4A3414 : 0xFF24341C);
      int tilt = over && this.host.moving() ? (int) (this.time / 220 % 6) : 0;
      this.p.part(CAN, tilt > 3 ? 6 - tilt : tilt, can.ordinal(), slot[0] + 7, slot[1] + 2);
      this.p.rect(slot[0] + 1, slot[1] + slot[3] - 14, slot[2] - 2, 13, 0xC0101408);
      this.price(slot, owned ? this.text(chosen ? "market.chosen" : "market.choose") : null, can.price());
      this.explain(slot, this.text("garden.can." + can.key()));
    }
  }

  private void things() {
    for (Garden.Thing thing : Garden.Thing.values()) {
      float[] slot = cell(thing.ordinal());
      boolean owned = this.garden().things.contains(thing.key());
      this.p.card(slot, this.hovered(slot) && !owned ? GOLD : this.theme.divider(), owned ? 0xFF2C4420 : 0xFF24341C);
      this.p.part(THING, thing.ordinal(), 0, slot[0] + 9, slot[1] + 1, 0.68F, WHITE);
      this.p.rect(slot[0] + 1, slot[1] + slot[3] - 14, slot[2] - 2, 13, 0xC0101408);
      this.price(slot, owned ? this.text("market.owned") : null, thing.price());
      this.explain(slot, this.text("garden.thing." + thing.key()));
    }
  }

  /** Lower line of a card: what can be done, or the price if {@code label} is null. */
  private void price(float[] slot, String label, int price) {
    float y = slot[1] + slot[3] - 14;
    if (label != null) {
      this.p.centered(label, slot[0] + 1, y, slot[2] - 2, 13, 0xFFB8F0A0, SMALL);
      return;
    }
    String text = number(price);
    float left = slot[0] + (slot[2] - this.p.textWidth(text, 1.0F) - 11) / 2;
    this.p.texture("icon_clover.png", left, y + 1.5F, 9, 9);
    this.p.left(text, left + 11, y, 13, this.garden().money >= price ? GOLD : RED, 1.0F);
  }

  private static float[] fieldSlot(int field) {
    return new float[] {PANEL[0] + 6 + field % 2 * 160, PANEL[1] + 6 + field / 2 * 77, 158, 75};
  }

  private static float[] fieldButton(int field) {
    float[] slot = fieldSlot(field);
    return new float[] {slot[0] + slot[2] - 68, slot[1] + slot[3] - 18, 64, 15};
  }

  private void fields() {
    for (int field = 0; field < Garden.FIELDS; field++) {
      float[] slot = fieldSlot(field);
      boolean owned = field < this.garden().fields;
      boolean next = field == this.garden().fields;
      this.p.card(slot, owned ? GOLD : this.theme.divider(), 0xFF18240F);
      this.p.pushClip(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2);
      String look = field == Garden.GLASS ? "glass" : "summer";
      int tint = owned ? WHITE : 0xFF9098A0;
      this.p.part(new Painter.Sheet("page_garden_" + look + "_far.png", 1, 1, 366, 239), 0, 0, slot[0] - 6, slot[1] - 12, 0.5F, tint);
      this.p.part(new Painter.Sheet("page_garden_" + look + "_middle" + (field > Garden.GLASS ? "_" + (field + 1) : "") + ".png", 1, 1, 366, 239), 0, 0, slot[0] - 6, slot[1] - 12, 0.5F, tint);
      this.p.popClip();
      this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, 13, 0xB0101408);
      this.p.centered(this.text("garden.field." + field), slot[0], slot[1] + 1, slot[2], 13, owned ? GOLD : WHITE, 1.0F);
      float[] button = fieldButton(field);
      if (owned) {
        this.p.card(button, 0xFF6CC24A, 0xE0182C10);
        this.p.centered(this.text("market.owned"), button, 0xFFB8F0A0, SMALL);
      } else {
        this.button(button, next && this.garden().money >= Garden.fieldPrice(field) ? ProfilePalette.SUCCESS : this.theme.button(), null);
        this.p.texture(next ? "icon_clover.png" : "icon_lock.png", button[0] + 5, button[1] + 3, 9, 9);
        this.p.centered(number(Garden.fieldPrice(field)), button[0] + 14, button[1], button[2] - 16, button[3], WHITE, 1.0F);
      }
      this.explain(slot, this.text("garden.fieldInfo." + field));
    }
  }

  // --- clicks ---

  @Override
  public void scroll(int step) {
    this.row = this.tab == Tab.SELL ? Math.max(0, Math.min(this.last(), this.row + step)) : 0;
  }

  @Override
  protected void press() {
    for (Tab one : Tab.values()) {
      if (this.clicked(tabSlot(one.ordinal()))) {
        this.tab = one;
        this.row = 0;
        return;
      }
    }
    switch (this.tab) {
      case SELL -> this.pressSell();
      case CANS -> {
        for (Garden.Can can : Garden.Can.values()) {
          if (this.clicked(cell(can.ordinal()))) {
            if (this.garden().owns(can)) {
              this.host.remember("can", can.key());
              this.host.act("garden.can", can.key(), this::worked);
            } else {
              this.buy("can:" + can.key(), can.price(), cell(can.ordinal()));
            }
            return;
          }
        }
      }
      case THINGS -> {
        for (Garden.Thing thing : Garden.Thing.values()) {
          if (!this.garden().things.contains(thing.key()) && this.clicked(cell(thing.ordinal()))) {
            this.buy("thing:" + thing.key(), thing.price(), cell(thing.ordinal()));
            return;
          }
        }
      }
      case FIELDS -> {
        int next = this.garden().fields;
        if (next < Garden.FIELDS && this.clicked(fieldButton(next))) {
          this.buy("field:", Garden.fieldPrice(next), fieldSlot(next));
        }
      }
    }
  }

  private void pressSell() {
    if (this.barn().isEmpty()) {
      return;
    }
    if (this.clicked(ALL)) {
      this.sell("all", ALL);
      return;
    }
    List<Seed> shown = this.shown();
    for (int i = 0; i < shown.size(); i++) {
      if (this.clicked(cell(i))) {
        this.sell(shown.get(i).key(), cell(i));
        return;
      }
    }
  }

  private void sell(String what, float[] slot) {
    int before = this.garden().money;
    this.host.act("garden.sell", what, result -> {
      if (this.worked(result)) {
        this.host.play(PageHost.Sound.REWARD);
        this.host.say(this.text("market.sold", number(this.garden().money - before)), false);
        this.scroll(0);
        this.shower(slot);
      }
    });
  }

  private void buy(String what, int price, float[] slot) {
    if (this.garden().money < price) {
      this.host.say(this.text("error.not_enough_clover"), true);
      return;
    }
    this.host.act("garden.buy", what, result -> {
      if (this.worked(result)) {
        this.host.play(PageHost.Sound.REWARD);
        this.host.say(this.text("garden.bought"), false);
        this.shower(slot);
      }
    });
  }

  private void shower(float[] slot) {
    if (this.host.moving()) {
      this.sparks.burst(slot[0] + slot[2] / 2, slot[1] + slot[3] / 2, 34, 60, this.time, 0x8CE070, 0xFFE07A, 0xFFFFFF);
    }
  }
}
