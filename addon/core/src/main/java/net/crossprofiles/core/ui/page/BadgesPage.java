package net.crossprofiles.core.ui.page;

import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.ui.ProfilePalette;

/** All badges on a wall, with the way to get them and how much is still missing. */
public final class BadgesPage extends CardPage {

  private static final int COLUMNS = 10;
  private static final float CELL = 20.5F;
  private static final float[] WALL = {X + 8, Y + 24, 214, 200};
  private static final float[] INFO = {X + 228, Y + 24, 114, 200};

  private String chosen;

  public BadgesPage(PageHost host) {
    super(host, ProfilePalette.of("starry_sky"));
    this.chosen = BadgeCatalog.OG;
  }

  private static float[] slot(int index) {
    return new float[] {WALL[0] + 5 + index % COLUMNS * CELL, WALL[1] + 16 + index / COLUMNS * 30, 19, 26};
  }

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_menu_far.png", 1.5F);
    this.layer("page_menu_middle.png", 3.0F);
    this.p.rect(X, Y, W, H, 0x500A0818);
    this.panel(WALL);
    this.panel(INFO);
    Profile profile = this.host.profile();
    List<BadgeCatalog.Badge> all = BadgeCatalog.all();
    int owned = 0;
    for (int i = 0; i < all.size(); i++) {
      BadgeCatalog.Badge badge = all.get(i);
      boolean has = this.has(profile, badge.id());
      owned += has ? 1 : 0;
      this.drawBadge(badge, has, slot(i));
    }
    this.p.centered(this.text("badges.count", owned, all.size()), WALL[0], WALL[1] + 4, WALL[2], 10, GOLD, 1.0F);
    this.drawInfo(profile);
    this.p.popClip();
    this.border("page_menu.png", this.text("menu.item.badges"), false);
  }

  /** Badges with levels: whoever wears a high one also has the lower ones. */
  private boolean has(Profile profile, String id) {
    if (profile.badges == null) {
      return false;
    }
    for (String badge : profile.badges) {
      boolean sameRow = badge.length() == id.length() && Character.isDigit(id.charAt(id.length() - 1)) && badge.regionMatches(0, id, 0, id.length() - 1);
      if (badge.equals(id) || sameRow && badge.compareTo(id) >= 0) {
        return true;
      }
    }
    return false;
  }

  private void drawBadge(BadgeCatalog.Badge badge, boolean has, float[] slot) {
    boolean over = this.hovered(slot);
    int color = ProfilePalette.rarity(badge.rarity());
    this.p.card(slot, badge.id().equals(this.chosen) ? GOLD : over ? WHITE : has ? color : 0xFF2A2E50, has ? 0xFF20264C : 0xFF0C0E1C);
    float width = badge.width() * (16.0F / 8.0F) > 17 ? 17 : 16;
    float height = width * badge.height() / badge.width();
    this.p.texture(badge.file(), slot[0] + (slot[2] - width) / 2, slot[1] + 2 + (16 - height) / 2, width, height);
    if (!has) {
      this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, 18, 0xA80C0E1C);
    }
    BadgeCatalog.Progress progress = has ? null : BadgeCatalog.progress(badge.id(), this.host.profile(), this.host.day());
    this.p.rect(slot[0] + 2, slot[1] + slot[3] - 5, slot[2] - 4, 3, 0xFF05060C);
    if (has) {
      this.p.rect(slot[0] + 2, slot[1] + slot[3] - 5, slot[2] - 4, 3, color);
    } else if (progress != null) {
      this.p.rect(slot[0] + 2, slot[1] + slot[3] - 5, (slot[2] - 4) * progress.reached() / progress.goal(), 3, 0xFF6CC24A);
    }
    if (over) {
      this.chosen = badge.id();
    }
  }

  private void drawInfo(Profile profile) {
    List<BadgeCatalog.Badge> found = BadgeCatalog.of(List.of(this.chosen));
    if (found.isEmpty()) {
      return;
    }
    BadgeCatalog.Badge badge = found.get(0);
    boolean has = this.has(profile, badge.id());
    float x = INFO[0] + 7;
    float width = INFO[2] - 14;
    this.glow(INFO[0] + INFO[2] / 2, INFO[1] + 34, 76, ProfilePalette.rarity(badge.rarity()) & 0xFFFFFF | 0x60000000);
    float wide = badge.width() > 9 ? 60 : 48;
    float high = wide * badge.height() / badge.width();
    this.p.texture(badge.file(), INFO[0] + (INFO[2] - wide) / 2, INFO[1] + 34 - high / 2, wide, high);
    this.p.centered(this.text("badge." + badge.id() + ".name"), x, INFO[1] + 64, width, 10, GOLD, 1.0F);
    this.p.centered(this.text("rarity." + badge.rarity().name().toLowerCase(Locale.ROOT)), x, INFO[1] + 76, width, 9, ProfilePalette.rarity(badge.rarity()), SMALL);
    float y = this.paragraph(this.text("badge." + badge.id() + ".info"), x, INFO[1] + 92, width, WHITE, 1.0F) + 4;
    if (has) {
      this.p.texture("icon_check.png", x, y, 9, 9);
      Long date = profile.badgeDates == null ? null : profile.badgeDates.get(badge.id());
      this.p.text(date == null ? this.text("badges.yours") : this.text("badges.since", CommentDate.format(date, ZoneId.systemDefault())), x + 13, y + 1, GREEN, SMALL);
      return;
    }
    BadgeCatalog.Progress progress = BadgeCatalog.progress(badge.id(), profile, this.host.day());
    if (progress != null) {
      this.bar(x, y, width, 8, (float) progress.reached() / progress.goal(), 0xFF6CC24A);
      this.p.centered(number(progress.reached()) + " / " + number(progress.goal()), x, y + 11, width, 9, MUTED, 1.0F);
    } else {
      this.paragraph(this.text(badge.way() == BadgeCatalog.Way.EARNED ? "badges.byItself" : "badges.given"), x, y, width, MUTED, SMALL);
    }
  }

  @Override
  protected void press() {
  }
}
