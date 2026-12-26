package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.Set;

/**
 * Puts one frame together. The slots must match GuiSlots.java in the addon. The version for your own
 * profile has the coins, the edit buttons, the two shop tabs, and the tall list. Visitors see the other one.
 */
final class Frames {

  static final int WIDTH = 438;
  static final int HEIGHT = 283;
  /** Clear room on all four sides, so nothing is cut off that reaches beyond the card. FRAME_ROOM in the addon is the same number. */
  static final int ROOM = 6;

  private static final Slot HEADER = new Slot(49, 30, 240, 21);
  /** Visitors do not see any coins, so the name gets their place, too. */
  private static final Slot VISITOR_HEADER = new Slot(49, 30, 314, 21);
  private static final Slot COIN = new Slot(293, 30, 70, 21);
  private static final Slot CLOSE = new Slot(367, 30, 22, 21);
  private static final Slot PORTRAIT = new Slot(49, 55, 64, 64);
  private static final Slot FLAME = new Slot(117, 55, 88, 23);
  private static final Slot REP = new Slot(209, 55, 88, 23);
  private static final Slot RANK = new Slot(301, 55, 88, 23);
  private static final Slot BIO = new Slot(117, 82, 176, 67);
  private static final Slot FAVORITE = new Slot(297, 82, 92, 67);
  private static final Slot BIO_EDIT = new Slot(229, 135, 58, 12);
  private static final Slot FAVORITE_EDIT = new Slot(314, 135, 58, 12);
  private static final Slot COMMENTS_TAB = new Slot(49, 153, 110, 17);
  private static final Slot FRAMES_TAB = new Slot(163, 153, 66, 17);
  private static final Slot DECO_TAB = new Slot(233, 153, 66, 17);
  private static final Slot LIST = new Slot(49, 171, 340, 49);
  private static final Slot OWN_LIST = new Slot(49, 171, 340, 79);
  private static final Slot INPUT = new Slot(49, 224, 258, 26);
  private static final Slot SEND = new Slot(311, 224, 78, 26);

  /** Decoration may cover the outer three pixels of these slots, so the text stays readable. */
  private static final Set<Slot> WIDE_RIM = Set.of(
      PORTRAIT, FLAME, REP, BIO, FAVORITE, LIST, OWN_LIST, INPUT, SEND);
  private static final Set<Slot> SMALL_RIM = Set.of(RANK, COMMENTS_TAB, FRAMES_TAB, DECO_TAB);
  private static final Set<Slot> NO_RIM = Set.of(BIO_EDIT, FAVORITE_EDIT);

  private Frames() {
  }

  static BufferedImage draw(Theme theme, boolean own) {
    Canvas c = new Canvas(WIDTH, HEIGHT, ROOM);
    long seed = ArtRandom.seed(theme.id);
    theme.behind(c, new ArtRandom(seed));
    c.outline(theme.outline);
    theme.panel(c, new ArtRandom(seed + 1));
    slots(c, new ArtRandom(seed + 2), theme, own);
    protect(c, WIDE_RIM, 3);
    protect(c, own ? Set.of(HEADER, COIN) : Set.of(VISITOR_HEADER), 3);
    protect(c, SMALL_RIM, 2);
    protect(c, Set.of(CLOSE), 1);
    protect(c, NO_RIM, 0);
    theme.front(c, new ArtRandom(seed + 3));
    c.unlock();
    c.outline(theme.outline);
    return c.image();
  }

  private static void slots(Canvas c, ArtRandom random, Theme theme, boolean own) {
    well(c, random, theme, BIO, theme.well);
    well(c, random, theme, FAVORITE, theme.well);
    well(c, random, theme, PORTRAIT, theme.darkWell);
    plate(c, random, theme, own ? HEADER : VISITOR_HEADER, theme.header);
    if (own) {
      plate(c, random, theme, COIN, theme.gold);
    }
    plate(c, random, theme, FLAME, theme.fire);
    plate(c, random, theme, REP, theme.water);
    plate(c, random, theme, RANK, theme.button);
    plate(c, random, theme, COMMENTS_TAB, theme.tab);
    Materials.plate(c, random, CLOSE, theme.red, false, theme.plain());
    closeMark(c, theme.closeMark, theme.red[1]);
    if (own) {
      well(c, random, theme, OWN_LIST, theme.well);
      plate(c, random, theme, FRAMES_TAB, theme.tabAlt);
      plate(c, random, theme, DECO_TAB, theme.tabAlt);
      plate(c, random, theme, BIO_EDIT, theme.button);
      plate(c, random, theme, FAVORITE_EDIT, theme.button);
    } else {
      well(c, random, theme, LIST, theme.well);
      well(c, random, theme, INPUT, theme.darkWell);
      plate(c, random, theme, SEND, theme.green);
    }
  }

  private static void well(Canvas c, ArtRandom random, Theme theme, Slot slot, int[] tones) {
    Materials.well(c, random, slot, tones, theme.plain());
  }

  private static void plate(Canvas c, ArtRandom random, Theme theme, Slot slot, int[] tones) {
    Materials.plate(c, random, slot, tones, true, theme.plain());
  }

  private static void protect(Canvas c, Set<Slot> slots, int rim) {
    for (Slot slot : slots) {
      c.lock(slot.x() + rim, slot.y() + rim, slot.w() - rim * 2, slot.h() - rim * 2);
    }
  }

  private static void closeMark(Canvas c, int light, int dark) {
    cross(c, CLOSE.x(), CLOSE.y() + 7, dark);
    cross(c, CLOSE.x(), CLOSE.y() + 6, light);
  }

  private static void cross(Canvas c, int x, int y, int color) {
    for (int i = 0; i < 8; i++) {
      c.rect(x + 6 + i, y + i, 2, 1, color);
      c.rect(x + 13 - i, y + i, 2, 1, color);
    }
  }
}
