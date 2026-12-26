package net.crossprofiles.core.ui;

import java.util.List;
import java.util.function.IntFunction;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;

/**
 * Shared canvas coordinates {x, y, width, height} for every frame texture.
 * The same numbers live in Frames.java in tools/art, so change both together.
 */
public final class GuiSlots {

  public static final float CANVAS_W = 438.0F;
  public static final float CANVAS_H = 283.0F;
  /** The picture of a frame reaches this far beyond the card on every side. */
  public static final float FRAME_ROOM = 6.0F;
  /** Room that the card needs without the things that stick out of its frame. The middle is the same. */
  public static final float BODY_W = 370.0F;
  public static final float BODY_H = 251.0F;
  /** Decorations in the shop: two monitor pixels per texture pixel at the usual scale of three. */
  public static final float DECO_PREVIEW_SCALE = 2.0F / 3.0F;
  public static final float FRAME_GAP = 4.0F;
  public static final float THUMB_W = 68.0F;
  public static final float THUMB_H = 44.0F;
  public static final float BADGE_W = 74.0F;
  public static final float BADGE_H = 15.0F;

  public static final float[] HEADER = {49, 30, 240, 21};
  /** Visitors do not see any coins, so the name gets their place, too. */
  public static final float[] VISITOR_HEADER = {49, 30, 314, 21};
  /** Place for the name in the visitor header. Its middle is the middle of the whole card. */
  public static final float[] VISITOR_TITLE = {75, 30, 288, 21};
  /** Place for the name on your own profile, left of the buttons. */
  public static final float[] OWN_TITLE = {49, 30, 147, 21};
  public static final float[] COIN = {293, 30, 70, 21};
  public static final float[] CLOSE = {367, 30, 22, 21};
  public static final float[] PORTRAIT = {49, 55, 64, 64};
  /** The decoration reaches 14 pixels past the head on every side. */
  public static final float[] DECORATION = {43 - ShopArt.DECORATION_MARGIN, 49 - ShopArt.DECORATION_MARGIN, ShopArt.DECORATION_SIZE, ShopArt.DECORATION_SIZE};
  /** Box for the badges below the head. It starts right after the decoration. */
  public static final float[] BADGES = {49, 126, 64, 11};
  /** Gap in a full row of five badges that are 8 pixels wide. */
  private static final float BADGE_GAP = 11.0F / 3.0F;
  /** Arrows in the badge box. They only show up if there are more badges than places. */
  public static final float[] BADGES_LEFT = {50, 127, 4, 9};
  public static final float[] BADGES_RIGHT = {108, 127, 4, 9};
  public static final float[] FLAME = {117, 55, 88, 23};
  public static final float[] REP = {209, 55, 88, 23};
  public static final float[] RANK = {301, 55, 88, 23};
  public static final float[] BIO = {117, 82, 176, 67};
  public static final float[] FAVORITE = {297, 82, 92, 67};
  public static final float[] BIO_EDIT = {229, 135, 58, 12};
  /** Opens the emojis while the bio is being edited. */
  public static final float[] EMOJI_BUTTON = {211, 135, 15, 12};
  public static final int EMOJIS_PER_ROW = 10;
  /** Rows of the picker that fit on the card. The mouse wheel shows the others. */
  public static final int EMOJI_ROWS = 5;
  private static final float EMOJI_CELL = 17.0F;
  public static final float[] FAVORITE_EDIT = {314, 135, 58, 12};
  public static final float[] FAVORITE_FIELD = {304, 105, 78, 16};
  public static final float[] COMMENTS_TAB = {49, 153, 110, 17};
  public static final float[] FRAMES_TAB = {163, 153, 66, 17};
  public static final float[] DECO_TAB = {233, 153, 66, 17};
  /** Changes the order of the comments. */
  public static final float[] ORDER = {309, 155, 15, 13};
  public static final float[] PAGER_PREV = {328, 155, 14, 13};
  public static final float[] PAGER_LABEL = {342, 155, 24, 13};
  public static final float[] PAGER_NEXT = {366, 155, 14, 13};
  public static final float[] LIST = {49, 171, 340, 49};
  public static final float[] OWN_LIST = {49, 171, 340, 79};
  public static final float[] INPUT = {49, 224, 258, 26};
  public static final float[] COMMENT_FIELD = {49, 224, 218, 26};
  /** Opens the emojis for the comment. */
  public static final float[] COMMENT_EMOJI = {268, 228, 15, 17};
  public static final float[] SIGN_TOGGLE = {286, 228, 15, 17};
  public static final float[] SEND = {311, 224, 78, 26};
  public static final float[] TIER_POPUP = {271, 154, 118, 70};
  /** Question before an expensive purchase, in the middle of the card. */
  public static final float[] QUESTION = {109, 108, 220, 58};
  public static final float[] QUESTION_YES = {117, 143, 100, 16};
  public static final float[] QUESTION_NO = {221, 143, 100, 16};

  // Calculated once, because the screen asks for them in every frame.
  private static final float[][] OWN_ROWS = rows(true);
  private static final float[][] VISITOR_ROWS = rows(false);
  private static final float[][] OWN_DELETE = rowButtons(OWN_ROWS, 0);
  private static final float[][] VISITOR_DELETE = rowButtons(VISITOR_ROWS, 0);
  private static final float[][] OWN_PIN = rowButtons(OWN_ROWS, 1);
  private static final float[][] VISITOR_CHANGE = rowButtons(VISITOR_ROWS, 1);
  private static final float[][] OWN_REPLY = rowButtons(OWN_ROWS, 2);
  private static final float[][] OWN_REPORT = rowButtons(OWN_ROWS, 3);
  private static final float[][] FRAME_CARDS = cards(3, FRAME_GAP);
  private static final float[][] FRAME_BUTTONS = each(FRAME_CARDS.length, i -> new float[] {
      FRAME_CARDS[i][0] + 4.0F, FRAME_CARDS[i][1] + FRAME_CARDS[i][3] - 17.0F, FRAME_CARDS[i][2] - 8.0F, 14.0F
  });
  private static final float[][] DECORATION_CARDS = cards(4, 2.0F);
  private static final float[][] DECORATION_BUTTONS = each(DECORATION_CARDS.length, i -> new float[] {
      DECORATION_CARDS[i][0] + 4.0F, DECORATION_CARDS[i][1] + DECORATION_CARDS[i][3] - 14.0F, DECORATION_CARDS[i][2] - 8.0F, 12.0F
  });
  private static final float[][] DECORATION_PREVIEWS = each(DECORATION_CARDS.length, i -> new float[] {
      DECORATION_CARDS[i][0] + (DECORATION_CARDS[i][2] - ShopArt.DECORATION_SIZE * DECO_PREVIEW_SCALE) / 2.0F, DECORATION_CARDS[i][1] + 1.0F - ShopArt.DECORATION_MARGIN * DECO_PREVIEW_SCALE,
      ShopArt.DECORATION_SIZE * DECO_PREVIEW_SCALE, ShopArt.DECORATION_SIZE * DECO_PREVIEW_SCALE
  });
  private static final float[][] TIER_ROWS = each(CommentEconomy.TIERS.length, i -> new float[] {
      TIER_POPUP[0], TIER_POPUP[1] + i * (TIER_POPUP[3] / CommentEconomy.TIERS.length), TIER_POPUP[2], TIER_POPUP[3] / CommentEconomy.TIERS.length
  });

  /** Pickers with one row, two rows, and so on. Below the emojis, there is a line for the name. */
  private static final float[][] BIO_PICKERS = each(EMOJI_ROWS, i -> new float[] {
      BIO[0], BIO[1] + BIO[3] + 1.0F, BIO[2], (i + 1) * EMOJI_CELL + 14.0F
  });
  /** They end right above the comment bar and leave the place of the prices free. */
  private static final float[][] COMMENT_PICKERS = each(EMOJI_ROWS, i -> new float[] {
      TIER_POPUP[0] - BIO[2], INPUT[1] - 1.0F - BIO_PICKERS[i][3], BIO[2], BIO_PICKERS[i][3]
  });
  private static final float[][][] BIO_EMOJIS = emojiCells(BIO_PICKERS);
  private static final float[][][] COMMENT_EMOJIS = emojiCells(COMMENT_PICKERS);

  private GuiSlots() {
  }

  /**
   * Left edges of the badges in their box. All gaps are the same, whatever the width of the badges is. A full row fills the
   * box, and fewer badges stand on the left with the same gaps.
   *
   * @param arrows true if there are more badges than fit, so both sides need room for an arrow
   */
  public static float[] badgePlaces(List<BadgeCatalog.Badge> badges, boolean arrows) {
    float left = arrows ? BADGES_LEFT[0] + BADGES_LEFT[2] : BADGES[0] + 1.0F;
    float free = (arrows ? BADGES_RIGHT[0] : BADGES[0] + BADGES[2] - 1.0F) - left;
    for (BadgeCatalog.Badge badge : badges) {
      free -= badge.width();
    }
    float gap = Math.min(BADGE_GAP, free / (badges.size() + 1));
    float[] places = new float[badges.size()];
    float x = left + gap;
    for (int i = 0; i < places.length; i++) {
      places[i] = Math.round(x * 3.0F) / 3.0F;
      x += badges.get(i).width() + gap;
    }
    return places;
  }

  /** Visitors have a comment bar below the list, so their list is shorter. */
  public static float[] list(boolean ownProfile) {
    return ownProfile ? OWN_LIST : LIST;
  }

  public static int commentsPerPage(boolean ownProfile) {
    return ownProfile ? 3 : 2;
  }

  public static float[] commentRow(boolean ownProfile, int row) {
    return (ownProfile ? OWN_ROWS : VISITOR_ROWS)[row];
  }

  public static float[] deleteButton(boolean ownProfile, int row) {
    return (ownProfile ? OWN_DELETE : VISITOR_DELETE)[row];
  }

  /** Left of the delete button: pins a comment on your own profile, and changes your comment on others. */
  public static float[] secondButton(boolean ownProfile, int row) {
    return (ownProfile ? OWN_PIN : VISITOR_CHANGE)[row];
  }

  /** Only on your own profile. */
  public static float[] replyButton(int row) {
    return OWN_REPLY[row];
  }

  /** Next to the other buttons on your own profile. On others, nothing else stands next to a comment that is not yours. */
  public static float[] reportButton(boolean ownProfile, int row) {
    return (ownProfile ? OWN_REPORT : VISITOR_DELETE)[row];
  }

  /** The picker opens below the bio, or above the comment bar. It is as high as its rows need. */
  public static float[] emojiPicker(boolean comment, int rows) {
    return (comment ? COMMENT_PICKERS : BIO_PICKERS)[rows - 1];
  }

  /** Place of one emoji in a picker with this many visible rows. */
  public static float[] emojiCell(boolean comment, int rows, int row, int column) {
    return (comment ? COMMENT_EMOJIS : BIO_EMOJIS)[rows - 1][row * EMOJIS_PER_ROW + column];
  }

  public static int itemsPerPage(Catalog shop) {
    return shop == Catalog.FRAMES ? FRAME_CARDS.length : DECORATION_CARDS.length;
  }

  public static float[] shopCard(Catalog shop, int indexOnPage) {
    return (shop == Catalog.FRAMES ? FRAME_CARDS : DECORATION_CARDS)[indexOnPage];
  }

  public static float[] shopButton(Catalog shop, int indexOnPage) {
    return (shop == Catalog.FRAMES ? FRAME_BUTTONS : DECORATION_BUTTONS)[indexOnPage];
  }

  /** Picture at the top of a decoration card. */
  public static float[] decorationPreview(int indexOnPage) {
    return DECORATION_PREVIEWS[indexOnPage];
  }

  public static float[] tierRow(int tier) {
    return TIER_ROWS[tier];
  }

  static float[][] each(int count, IntFunction<float[]> slot) {
    float[][] slots = new float[count][];
    for (int i = 0; i < count; i++) {
      slots[i] = slot.apply(i);
    }
    return slots;
  }

  private static float[][] rows(boolean ownProfile) {
    float[] list = list(ownProfile);
    int count = commentsPerPage(ownProfile);
    float height = (list[3] - 7.0F) / count;
    return each(count, row -> new float[] {list[0] + 6.0F, list[1] + 4.0F + row * height, list[2] - 12.0F, height});
  }

  /** Small buttons at the right end of the rows. {@code place} counts from the right. */
  private static float[][] rowButtons(float[][] rows, int place) {
    return each(rows.length, i -> new float[] {
        rows[i][0] + rows[i][2] - 13.0F - place * 15.0F, rows[i][1] + (rows[i][3] - 13.0F) / 2.0F, 13.0F, 13.0F
    });
  }

  private static float[][][] emojiCells(float[][] pickers) {
    float[][][] cells = new float[pickers.length][][];
    for (int rows = 0; rows < pickers.length; rows++) {
      float[] picker = pickers[rows];
      cells[rows] = each((rows + 1) * EMOJIS_PER_ROW, i -> new float[] {
          picker[0] + 1.5F + i % EMOJIS_PER_ROW * EMOJI_CELL, picker[1] + 2.0F + i / EMOJIS_PER_ROW * EMOJI_CELL, EMOJI_CELL, EMOJI_CELL
      });
    }
    return cells;
  }

  /** Cards side by side. {@code edge} is the distance to the upper and lower edge of the list. */
  private static float[][] cards(int perPage, float edge) {
    float width = (OWN_LIST[2] - FRAME_GAP * (perPage + 1)) / perPage;
    return each(perPage, i -> new float[] {
        OWN_LIST[0] + FRAME_GAP + i * (width + FRAME_GAP), OWN_LIST[1] + edge, width, OWN_LIST[3] - edge * 2.0F
    });
  }

  /** Number of pages for a list. An empty list still has one page. */
  public static int pages(int entries, int perPage) {
    return Math.max(1, (entries + perPage - 1) / perPage);
  }

  public static boolean contains(float[] slot, float x, float y) {
    return x >= slot[0] && x < slot[0] + slot[2] && y >= slot[1] && y < slot[1] + slot[3];
  }
}
