package net.crossprofiles.core.ui.page;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.crossprofiles.core.ui.MenuItem;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** Big tiles for everything in the addon, also for what the player has taken out of the bar. */
public final class MenuPage extends CardPage {

  static final Painter.Sheet BALLOONS = new Painter.Sheet("page_balloons.png", 3, 1, 30, 44);
  private static final int COLUMNS = 4;

  /** What a visitor can look at. */
  private static final List<MenuItem> VISITOR = List.of(MenuItem.BADGES, MenuItem.PETS, MenuItem.GARDEN, MenuItem.MUSEUM);

  private final List<MenuItem> items;
  private final Consumer<MenuItem> opens;
  private final Set<MenuItem> waiting;

  /**
   * @param opens opens the chosen part of the addon
   * @param waiting everything where something new waits for the player
   */
  public MenuPage(PageHost host, Consumer<MenuItem> opens, Set<MenuItem> waiting) {
    super(host, ProfilePalette.of("cherry_blossom"));
    this.items = host.own() ? List.of(MenuItem.values()) : VISITOR;
    this.opens = opens;
    this.waiting = waiting;
  }

  private float[] slot(int index) {
    int row = index / COLUMNS;
    int count = Math.min(COLUMNS, this.items.size() - row * COLUMNS);
    float left = X + (W - count * 82 + 6) / 2.0F;
    return new float[] {left + index % COLUMNS * 82, Y + (this.items.size() > COLUMNS ? 28 : 94) + row * 66, 76, 60};
  }

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_menu_far.png", 1.5F);
    this.balloons();
    this.layer("page_menu_middle.png", 3.0F);
    this.layer("page_menu_near.png", 7.0F);
    for (int i = 0; i < this.items.size(); i++) {
      this.tile(this.items.get(i), this.slot(i));
    }
    this.p.popClip();
    this.border("page_menu.png", this.host.own() ? this.text("menu.title") : this.host.name(), this.host.own());
  }

  private void balloons() {
    long now = this.host.moving() ? this.time : 20_000L;
    for (int i = 0; i < 3; i++) {
      float part = (now / 90.0F + i * 190) % 460 / 460.0F;
      this.p.part(BALLOONS, i, 0, X - 34 + part * (W + 40), Y + 30 + i * 13 + (float) Math.sin(now / 1_500.0 + i * 2) * 4, i == 1 ? 0.67F : 1.0F, WHITE);
    }
  }

  private void tile(MenuItem item, float[] slot) {
    boolean over = this.hovered(slot);
    float up = over && this.host.moving() ? 2 : 0;
    this.p.rect(slot[0] + 2, slot[1] + 3, slot[2], slot[3], 0x50000000);
    float[] raised = {slot[0], slot[1] - up, slot[2], slot[3]};
    this.p.card(raised, over ? GOLD : 0xFFD0A8C4, over ? 0xF04C2C54 : 0xE0321C3C);
    this.p.rect(raised[0] + 1, raised[1] + 1, raised[2] - 2, 1, 0x50FFFFFF);
    if (over) {
      this.glow(slot[0] + slot[2] / 2, raised[1] + 22, 62, 0x70FFD890);
    }
    this.p.texture(item.icon(), slot[0] + slot[2] / 2 - 12, raised[1] + 9, 24, 24);
    this.p.centered(this.text("menu.item." + item.key()), raised[0] + 2, raised[1] + 41, raised[2] - 4, 12, over ? GOLD : WHITE, 1.0F);
    if (this.waiting.contains(item)) {
      this.dot(raised[0] + raised[2] - 9, raised[1] + 3);
    }
  }

  /** Red dot that beats softly. */
  private void dot(float x, float y) {
    this.glow(x + 3, y + 3, 14 + 4 * this.pulse(1_400, 0), 0x90FF6050);
    this.p.rect(x + 1, y, 5, 7, 0xFF5C0C10);
    this.p.rect(x, y + 1, 7, 5, 0xFF5C0C10);
    this.p.rect(x + 1, y + 1, 5, 5, 0xFFF04848);
    this.p.rect(x + 2, y + 2, 1, 1, WHITE);
  }

  @Override
  protected void press() {
    for (int i = 0; i < this.items.size(); i++) {
      if (this.clicked(this.slot(i))) {
        this.opens.accept(this.items.get(i));
        return;
      }
    }
  }
}
