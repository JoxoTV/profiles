package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.ui.ProfilePalette;

/** The three festivals of the year with their dates. The next one stands at the top. */
public final class EventsPage extends CardPage {

  private final Consumer<Festival> opens;

  public EventsPage(PageHost host, Consumer<Festival> opens) {
    super(host, ProfilePalette.of("starry_sky"));
    this.opens = opens;
  }

  private List<Festival> order() {
    LocalDate day = this.festivalDay();
    List<Festival> order = new ArrayList<>(List.of(Festival.values()));
    order.sort(Comparator.comparing(festival -> festival.season().open(day) ? day.minusYears(1) : festival.season().next(day)));
    return order;
  }

  private static float[] slot(int index) {
    return new float[] {X + 12, Y + 22 + index * 69, W - 24, 65};
  }

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_menu_far.png", 1.5F);
    this.layer("page_menu_middle.png", 3.0F);
    List<Festival> order = this.order();
    for (int i = 0; i < order.size(); i++) {
      this.drawFestival(order.get(i), slot(i));
    }
    this.p.popClip();
    this.border("page_menu.png", this.text("menu.item.events"), true);
  }

  private void drawFestival(Festival festival, float[] slot) {
    LocalDate day = this.festivalDay();
    boolean open = festival.season().open(day);
    boolean over = this.hovered(slot);
    this.p.card(slot, open ? GOLD : over ? WHITE : 0xFF9C6C98, 0xFF180C20);
    // A piece of the landscape of the festival.
    this.p.pushClip(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2);
    String name = "page_" + festival.key();
    float up = festival == Festival.CHRISTMAS ? 26 : festival == Festival.NEW_YEAR ? 92 : 78;
    this.p.texture(name + "_far.png", slot[0] - 8 + this.shift(1.0F), slot[1] - up, 366, 239);
    this.p.texture(name + "_middle.png", slot[0] - 8 + this.shift(2.0F), slot[1] - up, 366, 239);
    this.p.rect(slot[0], slot[1], 200, slot[3], open ? 0xB0140A1C : 0xD0140A1C);
    this.p.rect(slot[0] + 200, slot[1], 24, slot[3], open ? 0x60140A1C : 0x90140A1C);
    if (!open) {
      this.p.rect(slot[0] + 224, slot[1], slot[2], slot[3], 0x50140A1C);
    }
    this.p.popClip();
    float x = slot[0] + 10;
    this.p.text(this.text("event." + festival.key() + ".title"), x, slot[1] + 8, GOLD, 1.0F);
    LocalDate from = festival.season().next(day);
    LocalDate to = festival.season().nextEnd(day);
    this.p.text(DATE.format(from) + " - " + DATE.format(to), x, slot[1] + 21, WHITE, 1.0F);
    if (open) {
      long left = ChronoUnit.DAYS.between(day, to);
      this.p.text(left == 0 ? this.text("event.lastDay") : this.text("event.running", left), x, slot[1] + 33, GREEN, 1.0F);
      int opened = festival.opened(this.extras().festivals, day, this.trying()).size();
      this.bar(x, slot[1] + 48, 120, 7, (float) opened / festival.parts(), GOLD);
      this.p.left(opened + "/" + festival.parts(), x + 126, slot[1] + 46, 11, WHITE, 1.0F);
    } else {
      this.p.text(this.text("event.days", ChronoUnit.DAYS.between(day, from)), x, slot[1] + 33, MUTED, 1.0F);
      this.p.text(this.text("event.upTo", festival.total()), x, slot[1] + 47, MUTED, 1.0F);
    }
    float[] button = button(slot);
    this.button(button, open ? ProfilePalette.SUCCESS : this.theme.button(), this.text(open ? "event.open" : "event.look"));
  }

  private static float[] button(float[] slot) {
    return new float[] {slot[0] + slot[2] - 88, slot[1] + slot[3] - 23, 80, 16};
  }

  @Override
  protected void press() {
    List<Festival> order = this.order();
    for (int i = 0; i < order.size(); i++) {
      if (this.clicked(slot(i))) {
        this.opens.accept(order.get(i));
        return;
      }
    }
  }
}
