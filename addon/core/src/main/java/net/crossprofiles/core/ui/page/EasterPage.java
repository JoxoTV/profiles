package net.crossprofiles.core.ui.page;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** Five eggs hide on a meadow in spring. */
public final class EasterPage extends CardPage {

  /** Where the eggs lie: behind a bush, between flowers, under a tree, behind a trunk, and next to a rabbit. */
  private static final float[][] EGGS = {{57, 190}, {193, 198}, {146, 186}, {311, 195}, {74, 152}};
  private static final Painter.Sheet EGG = new Painter.Sheet("easter_eggs.png", 4, 5, 24, 32);
  private static final Painter.Sheet RABBIT = new Painter.Sheet("easter_rabbit.png", 6, 2, 34, 32);
  static final Painter.Sheet BUTTERFLY = new Painter.Sheet("page_butterflies.png", 4, 4, 17, 17);
  static final Painter.Sheet BEE = new Painter.Sheet("page_bees.png", 4, 1, 17, 14);
  private static final long WIGGLE_MS = 420L;
  private static final long OPENING_MS = 420L;
  private static final long FRESH_MS = 1_900L;

  private final Festival festival = Festival.EASTER;
  private final Map<Integer, Long> opening = new HashMap<>();
  private int asked;
  private long askedAt;

  public EasterPage(PageHost host) {
    super(host, ProfilePalette.of("cherry_blossom"));
  }

  private boolean running() {
    return this.festival.season().open(this.festivalDay());
  }

  private List<Integer> found() {
    return this.festival.opened(this.extras().festivals, this.festivalDay(), this.trying());
  }

  private float[] place(int egg) {
    float depth = egg == 3 || egg == 5 ? 3.0F : 5.0F;
    return new float[] {X + EGGS[egg - 1][0] - 9 + this.shift(depth), Y + EGGS[egg - 1][1] - 12 + this.shiftY(depth), 18, 22};
  }

  @Override
  protected void paint() {
    boolean running = this.running();
    this.p.pushClip(X, Y, W, H);
    this.layer("page_easter_far.png", 1.5F);
    this.layer("page_easter_middle.png", 3.0F);
    List<Integer> found = running ? this.found() : List.of();
    this.rabbits();
    for (int egg = 1; egg <= this.festival.parts(); egg++) {
      this.drawEgg(egg, found.contains(egg), running);
    }
    this.layer("page_easter_near.png", 7.0F);
    this.flying();
    this.petals();
    if (!running) {
      this.pause(this.festival, "easter");
    }
    this.p.popClip();
    this.border("page_easter.png", null, true);
    this.sign(found.size());
    this.sparks.draw(this.p, this.time);
    this.drawFlights();
  }

  private void sign(int found) {
    this.p.centered(this.text("event.easter.title"), SIGN[0] + 6, SIGN[1] + 5, SIGN[2] - 12, 10, GOLD, 1.0F);
    int all = this.festival.parts();
    String count = found + "/" + all;
    float left = SIGN[0] + (SIGN[2] - all * 12 - this.p.textWidth(count, 1.0F) - 4) / 2.0F;
    for (int i = 0; i < all; i++) {
      this.p.part(EGG, 0, i, left + i * 12 - 1, SIGN[1] + 12, 0.5F, i < found ? WHITE : 0xFF3C2C24);
    }
    this.p.left(count, left + all * 12 + 4, SIGN[1] + 16, 10, WHITE, 1.0F);
  }

  private void drawEgg(int egg, boolean found, boolean running) {
    float[] slot = this.place(egg);
    float x = slot[0] - 3;
    float y = slot[1] - 8;
    Long since = this.opening.get(egg);
    long age = since == null || !this.host.moving() ? Long.MAX_VALUE : this.time - since;
    int picture = found ? 3 : 0;
    if (age < OPENING_MS) {
      picture = 1 + (int) Math.max(0, Math.min(2, age * 3 / OPENING_MS));
    }
    boolean over = running && !found && this.hovered(slot);
    float lean = 0.0F;
    if (this.host.moving() && !found) {
      // Now and then, an egg moves by itself, so a patient player finds it.
      long turn = (this.time + egg * 1_370L) % 5_200L;
      boolean wiggles = this.asked == egg || over || turn < WIGGLE_MS;
      lean = wiggles ? (float) Math.sin(this.time / 38.0) * (this.asked == egg ? 2.0F : 1.2F) : 0.0F;
    }
    if (over) {
      this.glow(slot[0] + 9, slot[1] + 11, 40, 0xA0FFF0A0);
    } else if (found) {
      this.glow(slot[0] + 9, slot[1] + 8, 34, 0x80FFE070);
    }
    this.p.part(EGG, picture, egg - 1, x + lean, y, 1.0F, WHITE);
    if (found && age > FRESH_MS) {
      this.p.texture("icon_check.png", slot[0] + 11, slot[1] + 14, 8, 8);
      this.explain(slot, this.text("event.easter.found") + "\n" + this.text("event.coins", this.festival.reward(egg)));
    } else if (over) {
      this.explain(slot, this.text("event.easter.egg"));
    }
  }

  /** One rabbit sits next to an egg, and another one hops over the meadow. */
  private void rabbits() {
    boolean moving = this.host.moving();
    int ears = moving && this.time % 3_400 < 260 ? 1 : 0;
    this.p.part(RABBIT, ears, 0, X + 84 + this.shift(3.0F), Y + 136 + this.shiftY(3.0F));
    long way = moving ? this.time % 16_000 : 2_000;
    boolean right = way < 8_000;
    float part = way % 8_000 / 8_000.0F;
    float hop = part < 0.62F ? part / 0.62F : 1.0F;
    boolean jumps = part < 0.62F && moving;
    int step = (int) (hop * 36) % 4;
    float x = right ? 214 + hop * 86 : 300 - hop * 86;
    float up = jumps ? (float) Math.abs(Math.sin(hop * Math.PI * 9)) * 6 : 0;
    this.p.part(RABBIT, jumps ? 2 + step : ears, right ? 1 : 0, X + x + this.shift(3.0F), Y + 144 - up + this.shiftY(3.0F));
  }

  private void flying() {
    long now = this.host.moving() ? this.time : 900;
    for (int i = 0; i < 4; i++) {
      double turn = now / (2_600.0 + i * 420) + i * 1.9;
      float x = X + 60 + i * 74 + (float) Math.cos(turn) * 30 + this.shift(5.0F);
      float y = Y + 112 + i % 2 * 34 + (float) Math.sin(turn * 2) * 13;
      this.p.part(BUTTERFLY, (int) (now / 90 + i) % 4, i, x, y);
    }
    for (int i = 0; i < 2; i++) {
      double turn = now / 1_700.0 + i * 2.6;
      this.p.part(BEE, (int) (now / 60 + i) % 2 + (Math.cos(turn) < 0 ? 0 : 2), 0, X + 190 + i * 80 + (float) Math.sin(turn) * 34, Y + 162 + (float) Math.sin(turn * 3) * 6);
    }
  }

  /** Petals that fall from the trees. */
  private void petals() {
    long now = this.host.moving() ? this.time : 0;
    for (int i = 0; i < 26; i++) {
      float fall = (now / 52.0F + i * 41) % (H + 6) - 3;
      float x = ((i * 89 + 7) % W + (float) Math.sin(now / 800.0 + i) * 9 + now / 90.0F) % W;
      this.p.rect(X + x, Y + fall, (now / 260 + i) % 2 + 1, 2 - (now / 260 + i) % 2, i % 3 == 0 ? 0xF0FFFFFF : 0xF0FFB8D4);
    }
  }

  @Override
  protected void press() {
    if (!this.running() || this.asked != 0 && this.time - this.askedAt < 4_000L) {
      return;
    }
    for (int egg = 1; egg <= this.festival.parts(); egg++) {
      if (!this.hovered(this.place(egg)) || this.found().contains(egg)) {
        continue;
      }
      int chosen = egg;
      this.asked = egg;
      this.askedAt = this.time;
      this.host.play(PageHost.Sound.OPEN);
      this.host.act("festival", this.festival.key() + ":" + egg, result -> {
        this.asked = 0;
        if (this.worked(result)) {
          float[] slot = this.place(chosen);
          this.opening.put(chosen, this.time);
          this.reward(slot[0] + 9, slot[1] + 8, result.earned, 260L);
          if (this.host.moving()) {
            this.sparks.burst(slot[0] + 9, slot[1] + 8, 40, 58, this.time + 180, 0xFFB0D0, 0xFFF0A0, 0xB0E8FF, 0xC8FFB0, 0xFFFFFF);
          }
          this.host.play(PageHost.Sound.REWARD);
          int found = this.found().size();
          this.host.say(found == this.festival.parts() ? this.text("event.easter.all", this.festival.total()) : this.text("event.easter.reward", result.earned, found), false);
        }
      });
      return;
    }
  }
}
