package net.crossprofiles.core.ui.page;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Supplier;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** The last days of the year: fireworks above a frozen lake, a countdown until midnight, and one reward. */
public final class NewYearPage extends CardPage {

  private static final float[] BUTTON = {134, 232, 170, 18};
  private static final Painter.Sheet DIGITS = new Painter.Sheet("page_digits.png", 11, 1, 18, 26);
  private static final int COLON = 10;
  /** Edge of the lake, seen from the upper edge of the canvas. */
  private static final float WATER = Y + 158.0F;
  private static final float GROUND = Y + 200.0F;
  private static final long SHOW_MS = 7_000L;
  private static final int[] CONFETTI = {0xF04858, 0xF8C040, 0x48A0F0, 0xB460F0, 0x48D088, 0xFFFFFF};

  private final Festival festival = Festival.NEW_YEAR;
  private final Fireworks fireworks = new Fireworks();
  private final Supplier<LocalDateTime> clock;
  private long nextRocket;
  private int rockets;
  private long showSince = -SHOW_MS;
  private boolean asked;
  private long askedAt;

  /** @param clock time at this computer, for the countdown */
  public NewYearPage(PageHost host, Supplier<LocalDateTime> clock) {
    super(host, ProfilePalette.of("fireworks"));
    this.clock = clock;
  }

  private boolean running() {
    return this.festival.season().open(this.festivalDay());
  }

  private boolean claimed() {
    return this.festival.opened(this.extras().festivals, this.festivalDay(), this.trying()).contains(1);
  }

  /** The new year has begun, also while JoxoTV only looks at it. */
  private boolean arrived() {
    return this.festivalDay().getDayOfYear() == 1;
  }

  @Override
  protected void paint() {
    boolean running = this.running();
    this.p.pushClip(X, Y, W, H);
    this.layer("page_new_year_far.png", 1.5F);
    this.stars();
    if (running) {
      this.year();
    }
    if (this.host.moving()) {
      this.shoot(running);
      this.fireworks.draw(this.p, this.time, (x, y) -> this.host.play(PageHost.Sound.BANG));
    }
    this.layer("page_new_year_middle.png", 3.0F);
    if (this.host.moving()) {
      this.fireworks.mirror(this.p, this.time, WATER);
    }
    this.clockHand();
    this.layer("page_new_year_near.png", 7.0F);
    if (running) {
      this.countdown();
    } else {
      this.pause(this.festival, "new_year");
    }
    this.confetti();
    this.p.popClip();
    this.border("page_new_year.png", this.text("event.new_year.title"), true);
    if (running) {
      this.claimButton();
    }
    this.sparks.draw(this.p, this.time);
    this.drawFlights();
  }

  private void stars() {
    for (int i = 0; i < 14 && this.host.moving(); i++) {
      float power = (float) Math.sin(this.time / 430.0 + i * 1.7);
      if (power > 0.3F) {
        this.p.rect(X + (i * 83 + 31) % W, Y + 18 + i * 29 % 70, 1, 1, alpha(0xFFFFFF, power));
      }
    }
  }

  /** The number of the year stands in the sky, with two digits on each side of the tower. */
  private void year() {
    int year = this.festival.season().nextEnd(this.festivalDay()).getYear();
    String digits = String.valueOf(year);
    float scale = 1.5F + (this.time - this.showSince < SHOW_MS ? 0.12F * this.pulse(700, 0) : 0.0F);
    for (int i = 0; i < 4; i++) {
      float left = (i < 2 ? 82 : 268) - DIGITS.width() * scale + i % 2 * DIGITS.width() * scale;
      float bob = this.host.moving() ? (float) Math.sin(this.time / 600.0 + i * 0.8) * 1.5F : 0.0F;
      if (i % 2 == 0) {
        this.glow(X + (i < 2 ? 82 : 268) + this.shift(2.0F), Y + 62, 112, alpha(0xFFB848, 0.3F + 0.2F * this.pulse(2400, i)));
      }
      this.p.part(DIGITS, digits.charAt(i) - '0', 0, X + left + this.shift(2.0F), Y + 62 - DIGITS.height() * scale / 2 + bob, scale, WHITE);
    }
  }

  /** The hand of the seconds runs around the dial. */
  private void clockHand() {
    double turn = this.clock.get().getSecond() / 60.0 * Math.PI * 2;
    float x = X + 175 + this.shift(3.0F);
    float y = Y + 104 + this.shiftY(3.0F);
    for (int i = 0; i < 9; i++) {
      this.p.rect(x + (float) Math.sin(turn) * i, y - (float) Math.cos(turn) * i, 1, 1, 0xFFD02838);
    }
  }

  /** Rockets rise now and then, and many of them after a click. */
  private void shoot(boolean running) {
    boolean show = this.time - this.showSince < SHOW_MS;
    if (!running || this.time < this.nextRocket && !(this.nextRocket - this.time > 5_000L)) {
      return;
    }
    this.rockets++;
    float x = X + 26 + this.sparks.random() * (W - 52);
    float top = Y + 34 + this.sparks.random() * 58;
    this.fireworks.launch(x, GROUND, top, this.time, this.rockets * 5 + (int) (this.sparks.random() * 3), this.rockets * 3, 18 + this.sparks.random() * (show ? 22 : 12));
    this.host.play(PageHost.Sound.ROCKET);
    this.nextRocket = this.time + (show ? 230 : 1_300) + (long) (this.sparks.random() * (show ? 160 : 1_500));
  }

  private void countdown() {
    float[] slot = {154, 190, 130, 36};
    this.p.rect(slot[0], slot[1], slot[2], slot[3], 0xB0080A1C);
    this.p.rect(slot[0], slot[1], slot[2], 1, 0xFFA87C2C);
    this.p.rect(slot[0], slot[1] + slot[3] - 1, slot[2], 1, 0xFFA87C2C);
    if (this.arrived()) {
      this.p.centered(this.text("event.new_year.happy"), slot[0] + 4, slot[1] + 6, slot[2] - 8, 12, GOLD, 1.0F);
      this.p.centered(this.text("event.new_year.wish"), slot[0] + 4, slot[1] + 19, slot[2] - 8, 10, WHITE, SMALL);
      return;
    }
    LocalDateTime now = this.clock.get();
    // While JoxoTV looks at the festival, the day is chosen, but the time is real.
    LocalDate day = this.trying() ? this.festivalDay() : now.toLocalDate();
    long left = Math.max(0L, Duration.between(day.atTime(now.toLocalTime()), LocalDate.of(day.getYear() + 1, 1, 1).atStartOfDay()).getSeconds());
    long hours = left / 3600;
    this.p.centered(this.text("event.new_year.left"), slot[0] + 4, slot[1] + 3, slot[2] - 8, 9, MUTED, SMALL);
    int[] shown = {(int) (hours / 10), (int) (hours % 10), COLON, (int) (left / 600 % 6), (int) (left / 60 % 10), COLON, (int) (left / 10 % 6), (int) (left % 10)};
    float scale = 0.75F;
    float width = 0.0F;
    for (int digit : shown) {
      width += digit == COLON ? 8 : 14;
    }
    float x = slot[0] + (slot[2] - width) / 2.0F;
    for (int digit : shown) {
      this.p.part(DIGITS, digit, 0, digit == COLON ? x - 3 : x, slot[1] + 13, scale, WHITE);
      x += digit == COLON ? 8 : 14;
    }
  }

  private void claimButton() {
    boolean claimed = this.claimed();
    if (!claimed) {
      this.glow(BUTTON[0] + BUTTON[2] / 2, BUTTON[1] + 9, 150, alpha(0xFFC848, 0.25F + 0.3F * this.pulse(1500, 0)));
    }
    this.button(BUTTON, claimed ? this.theme.button() : ProfilePalette.BUY, this.text(claimed ? "event.new_year.again" : "event.new_year.light", this.festival.reward(1)));
    if (claimed) {
      this.p.texture("icon_check.png", BUTTON[0] + BUTTON[2] + 4, BUTTON[1] + 4, 9, 9);
      this.explain(new float[] {BUTTON[0] + BUTTON[2] + 2, BUTTON[1], 13, BUTTON[3]}, this.text("event.new_year.claimed"));
    }
  }

  private void confetti() {
    long age = this.time - this.showSince;
    if (!this.host.moving() || age < 0 || age > SHOW_MS) {
      return;
    }
    for (int i = 0; i < 90; i++) {
      float fall = age / 1000.0F * (26 + i % 7 * 6) - i % 13 * 9;
      float x = (i * 61 + 17) % W + (float) Math.sin(age / 300.0 + i) * 6;
      boolean flat = (age / 120 + i) % 2 == 0;
      if (fall > 0 && fall < H) {
        this.p.rect(X + x, Y + fall, flat ? 3 : 1, flat ? 1 : 3, alpha(CONFETTI[i % CONFETTI.length], Math.min(1.0F, (SHOW_MS - age) / 1200.0F)));
      }
    }
  }

  @Override
  protected void press() {
    if (!this.running() || !this.clicked(BUTTON) || this.asked && this.time - this.askedAt < 4_000L) {
      return;
    }
    if (this.claimed()) {
      this.show();
      return;
    }
    this.asked = true;
    this.askedAt = this.time;
    this.host.act("festival", this.festival.key() + ":1", result -> {
      this.asked = false;
      if (this.worked(result)) {
        this.show();
        this.reward(BUTTON[0] + BUTTON[2] / 2, BUTTON[1], result.earned, 200L);
        this.host.play(PageHost.Sound.REWARD);
        this.host.say(this.text("event.new_year.reward", result.earned), false);
      }
    });
  }

  private void show() {
    this.showSince = this.time;
    this.nextRocket = this.time;
  }
}
