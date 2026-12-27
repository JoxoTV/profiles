package net.crossprofiles.core.ui.page;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** Advent calendar: 24 doors on the terraces of a village in the snow. */
public final class ChristmasPage extends CardPage {

  /** Doors from left to right on every terrace. The place in the middle of the second and the third one belongs to the last door. */
  private static final int[][] DAYS = {{7, 19, 3, 11, 22}, {14, 1, 9, 17, 5, 12}, {20, 6, 16, 2, 23, 8}, {13, 4, 21, 10, 18, 15}};
  private static final float[][] MIDDLES = {{91, 133, 175, 217, 259}, {31, 73, 115, 235, 277, 319}, {31, 73, 115, 235, 277, 319}, {70, 112, 154, 196, 238, 280}};
  /** Ground of the terraces. The same numbers live in ChristmasScene in tools/art. */
  private static final float[] GROUND = {76, 118, 160, 202};
  private static final int LAST = 24;
  private static final float DOOR_W = 40.0F;
  private static final float DOOR_H = 42.0F;
  private static final float PORTAL_W = 72.0F;
  private static final float PORTAL_H = 84.0F;
  private static final Painter.Sheet DOORS = new Painter.Sheet("christmas_doors.png", 5, 23, 40, 42);
  private static final Painter.Sheet PORTAL = new Painter.Sheet("christmas_portal.png", 5, 1, 72, 84);
  /** Column with the golden line around a door. */
  private static final int SHINE = 4;
  private static final long OPENING_MS = 480L;
  /** So long after a click, nothing covers the door and its coin. */
  private static final long FRESH_MS = 1_900L;
  private static final int[] LIGHTS = {0xFF5C50, 0xFFD24A, 0x5CD878, 0x5CB8FF, 0xFF8CE0};
  private static final int CLOSED = 0xFF8490B8;

  private final Festival festival = Festival.CHRISTMAS;
  /** Place of every door on the page, in the order in which they are drawn. */
  private final Map<Integer, float[]> doors = new TreeMap<>();
  /** When a door has started to open. */
  private final Map<Integer, Long> opening = new HashMap<>();
  /** The door that waits for the answer of the server, or 0. */
  private int asked;
  private long askedAt;

  public ChristmasPage(PageHost host) {
    super(host, ProfilePalette.of("snow"));
    for (int row = 0; row < DAYS.length; row++) {
      for (int i = 0; i < DAYS[row].length; i++) {
        this.doors.put(DAYS[row][i], new float[] {X + MIDDLES[row][i] - DOOR_W / 2, Y + GROUND[row] - DOOR_H + 2, DOOR_W, DOOR_H});
      }
    }
    this.doors.put(LAST, new float[] {X + 175 - PORTAL_W / 2, Y + GROUND[2] - PORTAL_H + 2, PORTAL_W, PORTAL_H});
  }

  private boolean running() {
    return this.festival.season().open(this.festivalDay());
  }

  private List<Integer> opened() {
    return this.festival.opened(this.extras().festivals, this.festivalDay(), this.trying());
  }

  private float[] place(int door) {
    float[] slot = this.doors.get(door);
    // The doors stand on the middle layer and move with it.
    return new float[] {slot[0] + this.shift(3.0F), slot[1] + this.shiftY(3.0F), slot[2], slot[3]};
  }

  /** The part of a door that reacts to the mouse, without the free room around it. */
  private float[] body(int door) {
    float[] slot = this.place(door);
    return door == LAST ? new float[] {slot[0] + 6, slot[1] + 14, slot[2] - 12, slot[3] - 14} : new float[] {slot[0] + 2, slot[1] + 3, slot[2] - 4, slot[3] - 3};
  }

  @Override
  protected void paint() {
    boolean running = this.running();
    this.p.pushClip(X, Y, W, H);
    this.layer("page_christmas_far.png", 1.5F);
    this.twinkle();
    this.layer("page_christmas_middle.png", 3.0F);
    this.smoke();
    List<Integer> opened = running ? this.opened() : List.of();
    for (int door : this.doors.keySet()) {
      this.drawDoor(door, running, opened.contains(door));
    }
    this.layer("page_christmas_near.png", 7.0F);
    this.snow();
    if (!running) {
      this.pause(this.festival, "christmas");
    }
    this.p.popClip();
    this.frame("page_christmas.png");
    this.lights();
    this.buttons(null, true);
    this.sign(opened.size());
    this.sparks.draw(this.p, this.time);
    this.drawFlights();
  }

  private void sign(int opened) {
    this.p.centered(this.text("event.christmas.title"), SIGN[0] + 6, SIGN[1] + 5, SIGN[2] - 12, 10, GOLD, 1.0F);
    String count = opened + "/" + LAST;
    float width = this.p.textWidth(count, 1.0F);
    float bar = 104;
    float left = SIGN[0] + (SIGN[2] - bar - width - 6) / 2.0F;
    this.bar(left, SIGN[1] + 18, bar, 6, (float) opened / LAST, opened == LAST ? GOLD : 0xFF6CC24A);
    this.p.left(count, left + bar + 6, SIGN[1] + 16, 10, WHITE, 1.0F);
  }

  private void drawDoor(int door, boolean running, boolean opened) {
    float[] slot = this.place(door);
    float[] body = this.body(door);
    boolean open = running && this.festival.open(door, this.festivalDay());
    boolean available = open && !opened;
    boolean over = running && this.hovered(body);
    Long since = this.opening.get(door);
    int picture = opened ? 3 : 0;
    if (since != null && this.time - since < OPENING_MS && this.host.moving()) {
      picture = 1 + (int) Math.max(0, Math.min(2, (this.time - since) * 3 / OPENING_MS));
    }
    float middleX = slot[0] + slot[2] / 2;
    float middleY = slot[1] + slot[3] * 0.58F;
    float x = slot[0];
    float y = slot[1];
    if (available) {
      this.glow(middleX, middleY, slot[2] * (1.35F + 0.15F * this.pulse(1600, door)), alpha(over ? 0xFFF4C0 : 0xFFD860, 0.55F + 0.4F * this.pulse(1600, door)));
      y -= over ? 2 : 0;
      if (this.asked == door) {
        // It shakes until the server has answered.
        x += this.host.moving() && this.time / 45 % 2 == 0 ? 1 : 0;
      }
    } else if (opened) {
      this.glow(middleX, middleY, slot[2] * 1.1F, 0x66FFC850);
    }
    int color = open || opened ? WHITE : CLOSED;
    if (available) {
      int shine = alpha(0xFFFFFF, over ? 1.0F : 0.45F + 0.55F * this.pulse(1600, door));
      this.p.part(door == LAST ? PORTAL : DOORS, SHINE, door == LAST ? 0 : door - 1, x, y, 1.0F, shine);
    }
    if (door == LAST) {
      this.p.part(PORTAL, picture, 0, x, y, 1.0F, color);
    } else {
      this.p.part(DOORS, picture, door - 1, x, y, 1.0F, color);
    }
    float bottom = slot[1] + slot[3];
    boolean fresh = since != null && this.time - since < FRESH_MS && this.host.moving();
    if (opened && fresh) {
      return;
    }
    if (opened) {
      String coins = "+" + this.festival.reward(door);
      float wide = this.p.textWidth(coins, SMALL) + 5;
      float left = middleX + (door == LAST ? 0 : 3) - wide / 2;
      this.p.rect(left, bottom - (door == LAST ? 40 : 16), wide, 8, 0xD0301808);
      this.p.left(coins, left + 3, bottom - (door == LAST ? 40 : 16), 8, GOLD, SMALL);
      this.p.texture("icon_check.png", body[0] + body[2] - 9, bottom - 10, 9, 9);
      this.explain(body, this.text("event.christmas.opened", door) + "\n" + this.text("event.coins", this.festival.reward(door)));
    } else if (available) {
      this.dust(body, door);
      this.explain(body, this.text("event.christmas.open", door) + "\n" + this.text("event.christmas.click"));
    } else if (running) {
      this.p.texture("icon_lock.png", body[0] + body[2] - 9, bottom - 11, 9, 9);
      this.explain(body, this.text("event.christmas.closed", door) + "\n" + this.text("event.christmas.from", DAY.format(this.festival.opensOn(door, this.festivalDay()))));
    }
  }

  /** Golden dust that rises around a door that can be opened. */
  private void dust(float[] body, int door) {
    if (!this.host.moving()) {
      return;
    }
    for (int i = 0; i < 5; i++) {
      float part = (this.time / 11 + i * 41 + door * 17) % 160 / 160.0F;
      float x = body[0] + (i * 29 + door * 7) % (int) body[2] + (float) Math.sin(part * 6 + i) * 2;
      this.p.rect(x, body[1] + body[3] * (1 - part), i % 2 + 1, i % 2 + 1, alpha(i % 2 == 0 ? 0xFFF0A8 : 0xFFD050, part < 0.2F ? part * 5 : (1 - part) * 1.25F));
    }
  }

  private void twinkle() {
    for (int i = 0; i < 9 && this.host.moving(); i++) {
      float power = (float) Math.sin(this.time / 500.0 + i * 2.1);
      if (power > 0.4F) {
        float x = X + (i * 71 + 23) % W;
        float y = Y + 14 + i * 37 % 40;
        this.p.rect(x - 1, y, 3, 1, alpha(0xFFFFFF, power - 0.3F));
        this.p.rect(x, y - 1, 1, 3, alpha(0xFFFFFF, power - 0.3F));
      }
    }
  }

  private void smoke() {
    for (int i = 0; i < 7 && this.host.moving(); i++) {
      float part = (this.time / 30 + i * 23) % 160 / 160.0F;
      float size = 2 + part * 4;
      this.p.rect(X + 33 + this.shift(3.0F) + (float) Math.sin(part * 5 + i) * 3 + part * 8, Y + 37 - part * 34, size, size, alpha(0xE4ECFC, 0.5F * (1 - part)));
    }
  }

  /** Flakes in two sizes. The big ones are nearer and faster. */
  private void snow() {
    long now = this.host.moving() ? this.time : 0;
    for (int i = 0; i < 80; i++) {
      boolean near = i % 4 == 0;
      float fall = (now / (near ? 26.0F : 44.0F) + i * 67) % (H + 8) - 4;
      float x = (i * 97 + 13) % W + (float) Math.sin(now / 900.0 + i) * (near ? 7 : 4);
      float size = near ? 2.0F : 1.0F;
      this.p.rect(X + x, Y + fall, size, size, near ? 0xF0FFFFFF : 0xB0E4F0FF);
    }
  }

  /** Colorful lamps on the garland. They light up one after the other. */
  private void lights() {
    for (int side = 0; side < 2; side++) {
      for (int i = 0; i < 10; i++) {
        float at = (i % 5 + 0.7F) / 5.4F;
        float x = X - 18 + (side == 0 ? 14 : 286) + i / 5 * 43 + at * 43;
        float y = Y - 18 + 19 + (float) Math.sin(at * Math.PI) * 9;
        boolean on = !this.host.moving() || (this.time / 420 + i) % 3 != 0;
        int color = LIGHTS[(i + side) % LIGHTS.length];
        if (on) {
          this.glow(x + 1, y + 1, 12, alpha(color, 0.6F));
        }
        this.p.rect(x, y, 3, 3, alpha(color, 1.0F));
        this.p.rect(x, y, 1, 1, on ? WHITE : 0x60FFFFFF);
        if (!on) {
          this.p.rect(x, y, 3, 3, 0x66000000);
        }
      }
    }
  }

  @Override
  protected void press() {
    if (!this.running() || this.asked != 0 && this.time - this.askedAt < 4_000L) {
      return;
    }
    for (int door : this.doors.keySet()) {
      if (!this.hovered(this.body(door))) {
        continue;
      }
      if (this.opened().contains(door)) {
        return;
      }
      if (!this.festival.open(door, this.festivalDay())) {
        this.host.play(PageHost.Sound.CLICK);
        this.host.say(this.text("event.christmas.from", DAY.format(this.festival.opensOn(door, this.festivalDay()))), false);
        return;
      }
      this.asked = door;
      this.askedAt = this.time;
      this.host.play(PageHost.Sound.OPEN);
      this.host.act("festival", this.festival.key() + ":" + door, result -> {
        this.asked = 0;
        if (this.worked(result)) {
          this.celebrate(door, result.earned);
        }
      });
      return;
    }
  }

  private void celebrate(int door, int coins) {
    this.opening.put(door, this.time);
    float[] body = this.body(door);
    float x = body[0] + body[2] / 2;
    float y = body[1] + body[3] * 0.6F;
    this.reward(x, y, coins, 300L);
    if (this.host.moving()) {
      this.sparks.burst(x, y, door == LAST ? 90 : coins > 20 ? 54 : 34, door == LAST ? 90 : 60, this.time + 200, 0xFFE07A, 0xFFFFFF, 0xFFB840, 0xFF7088);
    }
    this.host.play(PageHost.Sound.REWARD);
    this.host.say(this.text("event.christmas.reward", door, coins), false);
  }
}
