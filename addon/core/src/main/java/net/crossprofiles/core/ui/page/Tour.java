package net.crossprofiles.core.ui.page;

import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.shared.PetKind;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.TextWrap;

/** Explains a page in a few steps. Everything gets dark except for the part that a step is about, and a cat tells what it does. */
final class Tour {

  private static final float WIDE = 214.0F;
  private static final float TEXT = 7.0F;
  private static final int SHADE = 0xB4060812;
  private static final int GOLD = 0xFFFFE07A;
  private static final int WHITE = 0xFFFFFFFF;

  private final String key;
  /** What every step is about, or null if it is about the whole page. */
  private final float[][] spots;
  private int step;
  private long since;
  private float[] next = {};
  private float[] skip = {};

  Tour(String key, float[]... spots) {
    this.key = key;
    this.spots = spots;
  }

  boolean last() {
    return this.step == this.spots.length - 1;
  }

  void draw(Painter p, PageHost host, float mouseX, float mouseY, long time) {
    this.since = this.since == 0L ? time : this.since;
    float[] spot = this.spots[this.step];
    this.shade(p, spot);
    if (spot != null) {
      float wave = host.moving() ? (float) Math.sin(time / 260.0) * 1.2F : 0.0F;
      this.ring(p, spot[0] - 3 - wave, spot[1] - 3 - wave, spot[2] + 6 + wave * 2, spot[3] + 6 + wave * 2);
    }
    String name = "profiles.tour." + this.key + "." + (this.step + 1);
    String[] lines = TextWrap.wrap(host.text(name + ".text"), WIDE - 62, piece -> p.textWidth(piece, 1.0F)).toArray(new String[0]);
    float high = 40 + lines.length * 10;
    float x = CardPage.X + (CardPage.W - WIDE) / 2;
    float y = this.place(spot, high);
    // The box comes in softly from below.
    float in = host.moving() ? Math.min(1.0F, (time - this.since) / 220.0F) : 1.0F;
    y += (1 - in) * (1 - in) * 10;
    p.rect(x + 2, y + 3, WIDE, high, 0x70000000);
    p.card(new float[] {x, y, WIDE, high}, GOLD, 0xFF1C2140);
    p.rect(x + 1, y + 1, 45, high - 2, 0xFF2A3160);
    PetPicture.Pose pose = host.moving() && time / 420 % 6 == 5 ? PetPicture.Pose.BREATH : PetPicture.Pose.IDLE;
    PetPicture.draw(p, PetKind.CAT, Pet.Stage.values()[2], PetKind.CAT.colors().get(0), null, pose, x - 1, y + high / 2 - 28, 1.0F, WHITE);
    p.text(host.text(name + ".title"), x + 52, y + TEXT, GOLD, p.fitText(host.text(name + ".title"), WIDE - 84, 1.0F));
    String count = (this.step + 1) + "/" + this.spots.length;
    p.text(count, x + WIDE - 7 - p.textWidth(count, 1.0F), y + TEXT, 0xFFA8B4E0, 1.0F);
    for (int i = 0; i < lines.length; i++) {
      p.text(lines[i], x + 52, y + 20 + i * 10, WHITE, 1.0F);
    }
    this.next = new float[] {x + WIDE - 79, y + high - 18, 74, 14};
    this.skip = new float[] {x + 52, y + high - 18, 78, 14};
    this.button(p, this.next, ProfilePalette.SUCCESS, host.text(this.last() ? "profiles.tour.done" : "profiles.tour.next"), mouseX, mouseY);
    if (!this.last()) {
      this.button(p, this.skip, ProfilePalette.of("starry_sky").button(), host.text("profiles.tour.skip"), mouseX, mouseY);
    }
  }

  private void button(Painter p, float[] slot, ProfilePalette.Tones tones, String label, float mouseX, float mouseY) {
    p.button(slot, tones, GuiSlots.contains(slot, mouseX, mouseY));
    p.centered(label, slot[0] + 2, slot[1], slot[2] - 4, slot[3], WHITE, p.fitText(label, slot[2] - 6, 1.0F));
  }

  /** The box stands where it does not hide what it is about. */
  private float place(float[] spot, float high) {
    float middle = CardPage.Y + (CardPage.H - high) / 2;
    if (spot == null) {
      return middle;
    }
    float below = spot[1] + spot[3] + 9;
    float above = spot[1] - high - 9;
    if (below + high <= CardPage.Y + CardPage.H - 4) {
      return below;
    }
    return above >= CardPage.Y + 4 ? above : middle;
  }

  private void shade(Painter p, float[] spot) {
    float left = CardPage.X - 18;
    float top = CardPage.Y - 18;
    float right = left + 386;
    float bottom = top + 267;
    if (spot == null) {
      p.rect(left, top, right - left, bottom - top, SHADE);
      return;
    }
    float x = spot[0] - 2;
    float y = spot[1] - 2;
    float endX = spot[0] + spot[2] + 2;
    float endY = spot[1] + spot[3] + 2;
    p.rect(left, top, right - left, y - top, SHADE);
    p.rect(left, endY, right - left, bottom - endY, SHADE);
    p.rect(left, y, x - left, endY - y, SHADE);
    p.rect(endX, y, right - endX, endY - y, SHADE);
  }

  private void ring(Painter p, float x, float y, float width, float height) {
    p.rect(x, y, width, 1, GOLD);
    p.rect(x, y + height - 1, width, 1, GOLD);
    p.rect(x, y + 1, 1, height - 2, GOLD);
    p.rect(x + width - 1, y + 1, 1, height - 2, GOLD);
    for (int side = 0; side < 4; side++) {
      // The corners are thicker, so the eye finds them quickly.
      float cornerX = side % 2 == 0 ? x - 1 : x + width - 6;
      float cornerY = side < 2 ? y - 1 : y + height - 1;
      p.rect(cornerX, cornerY, 7, 2, 0xFFFFF6C8);
      p.rect(side % 2 == 0 ? x - 1 : x + width - 1, side < 2 ? y - 1 : y + height - 6, 2, 7, 0xFFFFF6C8);
    }
  }

  /** Goes on with a click. Returns false when the tour is over. */
  boolean click(PageHost host, float x, float y) {
    if (!this.last() && GuiSlots.contains(this.skip, x, y)) {
      host.play(PageHost.Sound.CLICK);
      return false;
    }
    return !GuiSlots.contains(this.next, x, y) || this.goOn(host);
  }

  /** The next step. Returns false when the tour is over. */
  boolean goOn(PageHost host) {
    host.play(PageHost.Sound.CLICK);
    if (this.last()) {
      return false;
    }
    this.step++;
    this.since = 0L;
    return true;
  }
}
