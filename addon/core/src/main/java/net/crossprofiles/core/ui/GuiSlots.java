package net.crossprofiles.core.ui;

import net.crossprofiles.core.client.CommentEconomy;

/**
 * Shared canvas coordinates {x, y, width, height} for every frame texture.
 * The same numbers live in SLOTS in addon/tools/art/generate.py, so change both together.
 */
public final class GuiSlots {

  public static final float CANVAS_W = 438.0F;
  public static final float CANVAS_H = 283.0F;
  public static final int FRAMES_PER_PAGE = 3;
  public static final int DECORATIONS_PER_PAGE = 2;
  /** Decorations in the shop: two monitor pixels per texture pixel at the usual scale of three. */
  public static final float DECO_PREVIEW_SCALE = 2.0F / 3.0F;
  public static final float FRAME_GAP = 4.0F;
  public static final float THUMB_W = 68.0F;
  public static final float THUMB_H = 44.0F;
  public static final float BADGE_W = 74.0F;
  public static final float BADGE_H = 15.0F;
  public static final int[] COMMENT_TIERS = CommentEconomy.TIERS;

  public static final float[] HEADER = {49, 30, 240, 21};
  public static final float[] COIN = {293, 30, 70, 21};
  public static final float[] CLOSE = {367, 30, 22, 21};
  public static final float[] PORTRAIT = {49, 55, 64, 64};
  /** The decoration reaches 14 pixels past the head on every side. */
  public static final float[] DECORATION = {43, 49, DecorationCatalog.SIZE, DecorationCatalog.SIZE};
  public static final float[] FLAME = {117, 55, 88, 23};
  public static final float[] REP = {209, 55, 88, 23};
  public static final float[] RANK = {301, 55, 88, 23};
  public static final float[] BIO = {117, 82, 176, 67};
  public static final float[] FAVORITE = {297, 82, 92, 67};
  public static final float[] BIO_EDIT = {229, 133, 58, 14};
  public static final float[] FAVORITE_EDIT = {314, 133, 58, 14};
  public static final float[] FAVORITE_FIELD = {304, 105, 78, 16};
  public static final float[] COMMENTS_TAB = {49, 153, 110, 17};
  public static final float[] FRAMES_TAB = {163, 153, 66, 17};
  public static final float[] DECO_TAB = {233, 153, 66, 17};
  public static final float[] PAGER_PREV = {328, 155, 14, 13};
  public static final float[] PAGER_LABEL = {342, 155, 24, 13};
  public static final float[] PAGER_NEXT = {366, 155, 14, 13};
  public static final float[] LIST = {49, 171, 340, 49};
  public static final float[] OWN_LIST = {49, 171, 340, 79};
  public static final float[] INPUT = {49, 224, 258, 26};
  public static final float[] COMMENT_FIELD = {49, 224, 236, 26};
  public static final float[] SIGN_TOGGLE = {286, 228, 15, 17};
  public static final float[] SEND = {311, 224, 78, 26};
  public static final float[] TIER_POPUP = {271, 154, 118, 70};

  private GuiSlots() {
  }

  /** Visitors have a comment bar below the list, so their list is shorter. */
  public static float[] list(boolean ownProfile) {
    return ownProfile ? OWN_LIST : LIST;
  }

  public static int commentsPerPage(boolean ownProfile) {
    return ownProfile ? 3 : 2;
  }

  public static float[] commentRow(boolean ownProfile, int row) {
    float[] list = list(ownProfile);
    float height = (list[3] - 7.0F) / commentsPerPage(ownProfile);
    return new float[] {list[0] + 6.0F, list[1] + 4.0F + row * height, list[2] - 12.0F, height};
  }

  public static float[] deleteButton(float[] row) {
    return new float[] {row[0] + row[2] - 13.0F, row[1] + (row[3] - 13.0F) / 2.0F, 13.0F, 13.0F};
  }

  public static float[] frameCard(int indexOnPage) {
    return card(indexOnPage, FRAMES_PER_PAGE);
  }

  public static float[] decorationCard(int indexOnPage) {
    return card(indexOnPage, DECORATIONS_PER_PAGE);
  }

  private static float[] card(int indexOnPage, int perPage) {
    float width = (OWN_LIST[2] - FRAME_GAP * (perPage + 1)) / perPage;
    float x = OWN_LIST[0] + FRAME_GAP + indexOnPage * (width + FRAME_GAP);
    return new float[] {x, OWN_LIST[1] + FRAME_GAP, width, OWN_LIST[3] - FRAME_GAP * 2.0F};
  }

  /** Picture on the left side of a decoration card. */
  public static float[] decorationPreview(int indexOnPage) {
    float[] card = decorationCard(indexOnPage);
    float size = DecorationCatalog.SIZE * DECO_PREVIEW_SCALE;
    return new float[] {card[0] + 6.0F, card[1] + 10.0F, size, size};
  }

  public static float[] decorationButton(int indexOnPage) {
    float[] card = decorationCard(indexOnPage);
    return new float[] {card[0] + 63.0F, card[1] + 37.0F, card[2] - 69.0F, 14.0F};
  }

  public static float[] frameButton(int indexOnPage) {
    float[] card = frameCard(indexOnPage);
    return new float[] {card[0] + 4.0F, card[1] + card[3] - 17.0F, card[2] - 8.0F, 14.0F};
  }

  public static float[] tierRow(int tier) {
    float height = TIER_POPUP[3] / COMMENT_TIERS.length;
    return new float[] {TIER_POPUP[0], TIER_POPUP[1] + tier * height, TIER_POPUP[2], height};
  }

  /** Number of pages for a list. An empty list still has one page. */
  public static int pages(int entries, int perPage) {
    return Math.max(1, (entries + perPage - 1) / perPage);
  }

  public static boolean contains(float[] slot, float x, float y) {
    return x >= slot[0] && x < slot[0] + slot[2] && y >= slot[1] && y < slot[1] + slot[3];
  }
}
