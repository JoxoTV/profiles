package net.crossprofiles.core.ui.page;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;

/** Memories of a player in glass cases. Only what really is known stands here, and everything else stays an empty case. */
public final class MuseumPage extends CardPage {

  /** Moments in the order of the wall. */
  private static final List<String> MOMENTS = List.of("opened", "purchase", "pet", "festival", "evolution", "tree", "coins_1000", "coins_10000");
  private static final Painter.Sheet GLASS = new Painter.Sheet("museum_glass.png", 1, 1, 52, 49);
  private static final int CASES = 3;
  private static final int PAGES = 3;
  private static final float[] PREV = {50, 236, 22, 16};
  private static final float[] NEXT = {366, 236, 22, 16};
  private static final float[] DETAIL = {99, 60, 240, 160};
  private static final float[] CLOSE_DETAIL = {169, 198, 100, 15};
  private static final float[] LESS = {109, 120, 16, 20};
  private static final float[] MORE = {197, 120, 16, 20};

  /**
   * Something in a case.
   *
   * @param key key of its texts
   * @param name name of the thing, or null for an empty case
   * @param note when it came or what is special about it
   */
  private record Exhibit(String key, String name, String note, String badge, String frame, String decoration) {

    private boolean empty() {
      return this.name == null;
    }
  }

  private int page;
  private int open = -1;

  public MuseumPage(PageHost host) {
    super(host, ProfilePalette.of("stone"));
    this.explains("museum", null, new float[] {X + 44, Y + 112, 74, 92}, new float[] {X + 232, Y + 112, 74, 92}, NEXT, null);
  }

  private static String date(long at) {
    return DATE.format(Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()));
  }

  private Profile profile() {
    return this.host.profile();
  }

  private String nameOf(Present present) {
    return this.text((present.catalog() == Catalog.FRAMES ? "frame." : "decoration.") + present.item().id());
  }

  private Exhibit thing(String key, Present present, String note) {
    if (present == null) {
      return new Exhibit(key, null, null, null, null, null);
    }
    boolean frame = present.catalog() == Catalog.FRAMES;
    return new Exhibit(key, this.nameOf(present), note, null, frame ? present.item().id() : null, frame ? null : present.item().id());
  }

  // --- what stands in the cases ---

  private List<Exhibit> exhibits() {
    return List.of(this.oldestBadge(), this.firstItem(), this.favorite(), this.rarest(), this.firstCard(), this.fromFestival());
  }

  private Exhibit oldestBadge() {
    String oldest = null;
    long at = Long.MAX_VALUE;
    Map<String, Long> dates = this.profile().badgeDates;
    for (BadgeCatalog.Badge badge : BadgeCatalog.of(this.profile().badges == null ? List.of() : this.profile().badges)) {
      Long date = dates == null ? null : dates.get(badge.id());
      if (badge.custom() == null && date != null && date < at) {
        oldest = badge.id();
        at = date;
      }
    }
    return oldest == null ? new Exhibit("badge", null, null, null, null, null) : new Exhibit("badge", this.text("badge." + oldest + ".name"), this.text("museum.since", date(at)), oldest, null, null);
  }

  private Exhibit firstItem() {
    Extras extras = this.extras();
    Long at = extras.moments.get("purchase");
    return this.thing("item", Present.of(extras.firstItem), at == null ? this.text("museum.unknownDay") : this.text("museum.since", date(at)));
  }

  /** Decorations of the player, without the empty one. */
  private List<ShopItem> decorations() {
    List<ShopItem> owned = new ArrayList<>();
    for (ShopItem item : Catalog.DECORATIONS.items()) {
      if (item.price() != 0 && Catalog.DECORATIONS.owns(this.profile().owned(Catalog.DECORATIONS), item.id())) {
        owned.add(item);
      }
    }
    return owned;
  }

  private Exhibit favorite() {
    String chosen = this.extras().favorites.getOrDefault("decoration", "");
    for (ShopItem item : this.decorations()) {
      if (item.id().equals(chosen)) {
        return new Exhibit("favorite", this.text("decoration." + chosen), this.text("museum.chosen"), null, null, chosen);
      }
    }
    return new Exhibit("favorite", null, null, null, null, null);
  }

  private Exhibit rarest() {
    Present rarest = null;
    for (Catalog catalog : Catalog.values()) {
      for (ShopItem item : catalog.items()) {
        boolean owned = item.price() != 0 && catalog.owns(this.profile().owned(catalog), item.id());
        if (owned && (rarest == null || worth(item) > worth(rarest.item()))) {
          rarest = new Present(catalog, item);
        }
      }
    }
    return this.thing("rarest", rarest, rarest == null ? null : rarest.item().grown() ? this.text("museum.grown") : this.text("museum.worth", number(rarest.item().price())));
  }

  /** What grows in the garden cannot be bought at all, so nothing is rarer. */
  private static int worth(ShopItem item) {
    return item.grown() ? Integer.MAX_VALUE : item.price();
  }

  private Exhibit firstCard() {
    Extras extras = this.extras();
    String[] look = extras.firstLook.split("/");
    if (look.length != 2 || extras.firstLookOn.isEmpty()) {
      return new Exhibit("card", null, null, null, null, null);
    }
    String day = DATE.format(LocalDate.parse(extras.firstLookOn));
    String frame = Catalog.FRAMES.canonical(look[0]);
    // Whoever was there before the museum opened gets the oldest look that is known, and the sign says so.
    return new Exhibit("card", this.text("frame." + frame), this.text(extras.firstLookExact ? "museum.firstCard" : "museum.oldestKnown", day), null, frame, Catalog.DECORATIONS.canonical(look[1]));
  }

  private Exhibit fromFestival() {
    List<Present> things = new ArrayList<>();
    for (Catalog catalog : Catalog.values()) {
      for (ShopItem item : catalog.items()) {
        if (item.season() != null && catalog.owns(this.profile().owned(catalog), item.id())) {
          things.add(new Present(catalog, item));
        }
      }
    }
    Present shown = things.isEmpty() ? null : things.get((int) (this.time / 3_500L % things.size()));
    return this.thing("festival", shown, shown == null ? null : this.text("museum.of", things.size()));
  }

  // --- drawing ---

  @Override
  protected void paint() {
    boolean closed = !this.host.own() && this.extras().closed;
    this.p.pushClip(X, Y, W, H);
    this.layer("page_museum_far.png", 1.0F);
    this.layer("page_museum_middle.png", 2.5F);
    this.lanterns();
    this.dust();
    if (closed) {
      float[] slot = {84, 118, 270, 40};
      this.panel(slot);
      this.p.centered(this.text("museum.private"), slot, WHITE, 1.0F);
    } else if (this.page == PAGES - 1) {
      this.wall();
    } else {
      List<Exhibit> exhibits = this.exhibits();
      for (int i = 0; i < CASES; i++) {
        this.showcase(exhibits.get(this.page * CASES + i), i);
      }
    }
    this.layer("page_museum_near.png", 6.0F);
    if (!closed) {
      this.pager();
      if (this.open >= 0) {
        this.detail(this.exhibits().get(this.open));
      }
    }
    this.p.popClip();
    this.border("page_museum.png", this.host.own() ? this.text("museum.title") : this.text("museum.titleOf", this.host.name()), false);
  }

  private void lanterns() {
    for (int i = 0; i < 4; i++) {
      float x = X + new float[] {52, 144, 206, 298}[i] + this.shift(4.0F);
      float swing = this.host.moving() ? (float) Math.sin(this.time / 1_300.0 + i) * 1.2F : 0.0F;
      this.glow(x + swing, Y + 34, 74 + 4 * this.pulse(900, i * 2), 0x90FFB850);
      this.p.texture("museum_lantern.png", x - 8 + swing, Y + 14, 16, 30);
    }
  }

  private void dust() {
    for (int i = 0; i < 18 && this.host.moving(); i++) {
      float part = (this.time / 55.0F + i * 37) % 300 / 300.0F;
      this.p.rect(X + 30 + i * 53 % 290 + (float) Math.sin(this.time / 1_500.0 + i) * 10, Y + 50 + part * 140, 1, 1, alpha(0xFFE8B0, 0.45F * (float) Math.sin(part * Math.PI)));
    }
  }

  private float[] caseSlot(int index) {
    return new float[] {X + 44 + index * 94 + this.shift(3.5F), Y + 116, 74, 88};
  }

  private void showcase(Exhibit exhibit, int index) {
    float[] slot = this.caseSlot(index);
    boolean over = this.open < 0 && this.hovered(slot);
    float middle = slot[0] + 37;
    this.p.rect(slot[0] + 2, slot[1] + 84, 70, 6, 0x50000000);
    this.p.rect(slot[0] + 11, slot[1] + 6, 52, 49, exhibit.empty() ? 0xC0101018 : 0xC0201828);
    if (!exhibit.empty()) {
      this.glow(middle, slot[1] + 32, 66, over ? 0xC0FFE8A0 : 0x80FFD070);
    }
    this.p.pushClip(slot[0] + 11, slot[1] + 6, 52, 49);
    this.picture(exhibit, middle, slot[1] + 31, 1.0F);
    this.p.part(GLASS, 0, 0, slot[0] + 11, slot[1] + 6, 1.0F, over ? 0x50FFFFFF : 0x2CFFFFFF);
    this.p.popClip();
    this.p.texture("museum_case.png", slot[0], slot[1], 74, 88);
    String title = this.text("museum." + exhibit.key());
    this.p.centered(title, slot[0] + 14, slot[1] + 67, 46, 10, exhibit.empty() ? 0xFFA09890 : GOLD, SMALL);
    if (exhibit.empty()) {
      this.explain(slot, title + "\n" + this.text("museum.empty." + exhibit.key()));
    } else {
      this.explain(slot, exhibit.name() + "\n" + exhibit.note());
    }
  }

  /** Whatever stands in a case. The things that move also move here. */
  private void picture(Exhibit exhibit, float x, float y, float scale) {
    if (exhibit.empty()) {
      float s = 3.0F * scale;
      int[][] mark = {{1, 0, 3, 1}, {0, 1, 1, 1}, {4, 1, 1, 2}, {3, 3, 1, 1}, {2, 4, 1, 1}, {2, 6, 1, 1}};
      for (int[] part : mark) {
        this.p.rect(x + (part[0] - 2.5F) * s, y + (part[1] - 3.5F) * s, part[2] * s, part[3] * s, 0xFF3C3A48);
      }
      return;
    }
    if (exhibit.badge() != null) {
      BadgeCatalog.Badge badge = BadgeCatalog.of(List.of(exhibit.badge())).get(0);
      float wide = (badge.width() > 9 ? 40 : 32) * scale;
      float high = wide * badge.height() / badge.width();
      this.p.texture(badge.file(), x - wide / 2, y - high / 2, wide, high);
      return;
    }
    if (exhibit.frame() != null) {
      float wide = 50 * scale;
      float high = wide * 44 / 68;
      this.p.texture("thumb_" + exhibit.frame() + ".png", x - wide / 2, y - high / 2, wide, high);
      if (exhibit.decoration() == null) {
        return;
      }
    }
    boolean onCard = exhibit.frame() != null;
    float size = (onCard ? 26 : 48) * scale;
    float left = onCard ? x - 26 * scale : x - size / 2;
    float top = onCard ? y - 15 * scale : y - size / 2;
    this.p.head(this.profile().uuid, this.host.name(), this.host.own(), left + size * 28 / 104, top + size * 28 / 104, size * 48 / 104);
    if (!"none".equals(exhibit.decoration())) {
      this.p.decoration(exhibit.decoration(), this.host.moving(), this.time, left, top, size);
    }
  }

  private void pager() {
    this.button(PREV, this.page > 0 ? this.theme.button() : ProfilePalette.of("eclipse").button(), "<");
    this.button(NEXT, this.page < PAGES - 1 ? this.theme.button() : ProfilePalette.of("eclipse").button(), ">");
    for (int i = 0; i < PAGES; i++) {
      this.p.rect(X + W / 2 - PAGES * 5 + i * 10, 246, 6, 3, i == this.page ? GOLD : 0xFF4A4957);
    }
  }

  // --- milestones ---

  private void wall() {
    float left = X + 34;
    float top = Y + 28;
    this.p.rect(left + 3, top + 3, 282, 176, 0x60000000);
    this.p.card(new float[] {left, top, 282, 176}, GOLD, 0xFF2A1C14);
    this.p.card(new float[] {left + 3, top + 3, 276, 170}, 0xFF6C4424, 0xFF1C1410);
    this.p.centered(this.text("museum.moments"), left, top + 8, 282, 10, GOLD, 1.0F);
    for (int i = 0; i < MOMENTS.size(); i++) {
      String key = MOMENTS.get(i);
      Long at = this.extras().moments.get(key);
      float[] slot = {left + 9 + i % 2 * 133, top + 24 + i / 2 * 36, 131, 34};
      boolean has = at != null;
      this.p.card(slot, has ? 0xFFB87A22 : 0xFF3A3040, has ? 0xFF3A2814 : 0xFF18141C);
      this.p.texture(icon(key), slot[0] + 6, slot[1] + 8, 18, 18);
      if (!has) {
        this.p.rect(slot[0] + 5, slot[1] + 7, 20, 20, 0xB818141C);
      }
      String title = this.text("museum.moment." + key);
      this.p.text(title, slot[0] + 29, slot[1] + 8, has ? WHITE : 0xFF8C8894, this.p.fitText(title, 98, 1.0F));
      this.p.text(has ? date(at) : this.text("museum.notYet"), slot[0] + 29, slot[1] + 20, has ? GOLD : 0xFF6C6874, SMALL);
    }
  }

  private static String icon(String moment) {
    return switch (moment) {
      case "opened" -> "badge_og.png";
      case "purchase" -> "icon_shop.png";
      case "pet", "evolution" -> "icon_pets.png";
      case "festival" -> "icon_events.png";
      case "tree" -> "icon_garden.png";
      default -> "icon_coins.png";
    };
  }

  // --- one exhibit in a big window ---

  private void detail(Exhibit exhibit) {
    this.p.rect(X, Y, W, H, 0xA0060510);
    this.panel(DETAIL);
    float middle = DETAIL[0] + 62;
    this.p.rect(DETAIL[0] + 10, DETAIL[1] + 26, 104, 104, 0xFF14121C);
    if (!exhibit.empty()) {
      this.glow(middle, DETAIL[1] + 78, 130, 0x90FFD070);
    }
    this.p.pushClip(DETAIL[0] + 10, DETAIL[1] + 26, 104, 104);
    this.picture(exhibit, middle, DETAIL[1] + 78, 2.0F);
    this.p.popClip();
    this.p.centered(this.text("museum." + exhibit.key()), DETAIL[0], DETAIL[1] + 9, DETAIL[2], 10, GOLD, 1.0F);
    float x = DETAIL[0] + 122;
    float y = DETAIL[1] + 32;
    float width = DETAIL[2] - 132;
    if (!exhibit.empty()) {
      y = this.paragraph(exhibit.name(), x, y, width, WHITE, 1.0F) + 3;
      y = this.paragraph(exhibit.note(), x, y, width, GOLD, SMALL) + 5;
    }
    this.paragraph(this.text((exhibit.empty() ? "museum.empty." : "museum.about.") + exhibit.key()), x, y, width, MUTED, SMALL);
    if (exhibit.key().equals("favorite") && this.host.own() && !this.decorations().isEmpty()) {
      this.button(LESS, this.theme.button(), "<");
      this.button(MORE, this.theme.button(), ">");
    }
    this.button(CLOSE_DETAIL, ProfilePalette.SUCCESS, this.text("ui.ok"));
  }

  @Override
  public void scroll(int step) {
    if (this.open < 0) {
      this.page = Math.max(0, Math.min(PAGES - 1, this.page + step));
    }
  }

  @Override
  protected void press() {
    if (!this.host.own() && this.extras().closed) {
      return;
    }
    if (this.open >= 0) {
      boolean favorite = this.exhibits().get(this.open).key().equals("favorite") && this.host.own() && !this.decorations().isEmpty();
      if (favorite && (this.clicked(LESS) || this.clicked(MORE))) {
        this.choose(this.hovered(LESS) ? -1 : 1);
      } else if (this.clicked(CLOSE_DETAIL) || !this.hovered(DETAIL)) {
        this.open = -1;
      }
      return;
    }
    if (this.clicked(PREV)) {
      this.scroll(-1);
    } else if (this.clicked(NEXT)) {
      this.scroll(1);
    } else if (this.page < PAGES - 1) {
      for (int i = 0; i < CASES; i++) {
        if (this.clicked(this.caseSlot(i))) {
          this.open = this.page * CASES + i;
          return;
        }
      }
    }
  }

  /** The next decoration of the player becomes the favorite one. */
  private void choose(int step) {
    List<ShopItem> owned = this.decorations();
    String now = this.extras().favorites.getOrDefault("decoration", "");
    int index = step > 0 ? -1 : 0;
    for (int i = 0; i < owned.size(); i++) {
      index = owned.get(i).id().equals(now) ? i : index;
    }
    this.host.act("favorite", "decoration:" + owned.get(Math.floorMod(index + step, owned.size())).id(), this::worked);
  }
}
