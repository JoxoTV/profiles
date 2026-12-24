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
  public static final float FRAME_GAP = 4.0F;
  public static final float THUMB_W = 68.0F;
  public static final float THUMB_H = 44.0F;
  public static final float BADGE_W = 78.0F;
  public static final float BADGE_H = 17.0F;
  public static final int[] COMMENT_TIERS = CommentEconomy.TIERS;

  public static final float[] HEADER = {46, 27, 246, 22};
  public static final float[] COIN = {296, 27, 70, 22};
  public static final float[] CLOSE = {370, 27, 22, 22};
  public static final float[] PORTRAIT = {46, 53, 64, 64};
  public static final float[] FLAME = {114, 53, 90, 24};
  public static final float[] REP = {208, 53, 90, 24};
  public static final float[] RANK = {302, 53, 90, 24};
  public static final float[] BIO = {114, 81, 180, 70};
  public static final float[] FAVORITE = {298, 81, 94, 70};
  public static final float[] BIO_EDIT = {230, 133, 58, 14};
  public static final float[] FAVORITE_EDIT = {316, 133, 58, 14};
  public static final float[] FAVORITE_FIELD = {306, 104, 78, 16};
  public static final float[] COMMENTS_TAB = {46, 155, 112, 17};
  public static final float[] FRAMES_TAB = {162, 155, 112, 17};
  public static final float[] PAGER_PREV = {340, 157, 14, 13};
  public static final float[] PAGER_LABEL = {354, 157, 24, 13};
  public static final float[] PAGER_NEXT = {378, 157, 14, 13};
  public static final float[] LIST = {46, 173, 346, 49};
  public static final float[] OWN_LIST = {46, 173, 346, 80};
  public static final float[] INPUT = {46, 226, 262, 27};
  public static final float[] COMMENT_FIELD = {46, 226, 240, 27};
  public static final float[] SIGN_TOGGLE = {288, 231, 15, 17};
  public static final float[] SEND = {312, 226, 80, 27};
  public static final float[] TIER_POPUP = {274, 156, 118, 70};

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
    float width = (OWN_LIST[2] - FRAME_GAP * (FRAMES_PER_PAGE + 1)) / FRAMES_PER_PAGE;
    float x = OWN_LIST[0] + FRAME_GAP + indexOnPage * (width + FRAME_GAP);
    return new float[] {x, OWN_LIST[1] + FRAME_GAP, width, OWN_LIST[3] - FRAME_GAP * 2.0F};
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
