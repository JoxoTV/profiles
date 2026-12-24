package net.crossprofiles.core.ui;

/**
 * Shared canvas coordinates for every aligned profile frame.
 * Switching frames must not move a slot by even one pixel.
 * Values match the baked slots on the original 438x283 frame PNGs.
 */
public final class GuiSlots {

  public static final float CANVAS_W = 438.0F;
  public static final float CANVAS_H = 283.0F;
  public static final int COMMENTS_PER_PAGE = 2;
  public static final int FRAMES_PER_PAGE = 3;
  public static final float FRAME_GAP = 4.0F;
  public static final float PAGER_RESERVE = 16.0F;
  public static final int[] COMMENT_TIERS = net.crossprofiles.core.client.CommentEconomy.TIERS;
  public static final float SEND_NUDGE_Y = 1.0F;
  public static final float INNER_BOTTOM_LINE = 147.0F;

  public static final float[] HEADER = {46, 27, 244, 23};
  public static final float[] COIN = {294, 28, 68, 21};
  public static final float[] FLAME = {118, 59, 86, 25};
  public static final float[] CLOSE = {367, 29, 21, 20};
  public static final float[] RANK = {305, 59, 81, 24};
  public static final float[] PORTRAIT = {49, 55, 63, 67};
  public static final float[] PORTRAIT_HEAD = {57, 64, 48, 50};
  public static final float[] REP = {211, 59, 87, 25};
  public static final float[] BIO = {114, 90, 173, 61};
  public static final float[] BIO_EDIT = {245, 134, 34, 14};
  public static final float[] FAVORITE = {288, 90, 101, 61};
  public static final float[] FAVORITE_EDIT = {320, 134, 37, 14};
  public static final float[] COMMENTS_TAB = {51, 158, 109, 16};
  public static final float[] FRAMES_TAB = {165, 158, 108, 16};
  public static final float[] LIST = {49, 175, 339, 48};
  public static final float[] INPUT = {48, 224, 256, 29};
  public static final float[] SEND = {308, 229, 78, 21};
  public static final float[] BIO_PILL = {246.0F, 134.0F, 34.0F, 14.0F};
  public static final float[] FAVORITE_PILL = {320.0F, 134.0F, 38.0F, 14.0F};

  private GuiSlots() {
  }

  public static float[] closeSlot() {
    return CLOSE;
  }

  public static float[] commentWell(boolean ownProfile) {
    if (ownProfile) {
      return new float[] {LIST[0], LIST[1], LIST[2], 78.0F};
    }
    return LIST;
  }

  public static float[] sendSlot() {
    return new float[] {SEND[0], SEND[1] + SEND_NUDGE_Y, SEND[2], SEND[3]};
  }

  public static float[] signToggleSlot() {
    return new float[] {INPUT[0] + INPUT[2] - 20.0F, INPUT[1] + 7.0F, 14.0F, 16.0F};
  }

  public static float[] commentFieldSlot() {
    return new float[] {INPUT[0], INPUT[1], INPUT[2] - 22.0F, INPUT[3]};
  }

  public static float[] framesTabCoverSlot() {
    return new float[] {162.0F, 156.0F, 115.0F, 19.0F};
  }

  public static float[] hiddenEditCover(float[] pill) {
    return new float[] {pill[0], pill[1], pill[2], INNER_BOTTOM_LINE - pill[1]};
  }

  public static float[] popupSlot() {
    float width = 118.0F;
    float height = 70.0F;
    float[] send = sendSlot();
    return new float[] {send[0] + send[2] - width, send[1] - height, width, height};
  }

  public static float[] commentListLayout(boolean ownProfile, boolean pager) {
    float[] well = commentWell(ownProfile);
    float listX = well[0] + 10.0F;
    float listY = well[1] + 8.0F;
    float listW = well[2] - 14.0F;
    float listH = well[3] - 12.0F - (pager ? 16.0F : 0.0F);
    float rowH = listH / COMMENTS_PER_PAGE;
    return new float[] {listX, listY, listW, listH, rowH};
  }

  public static float commentRowY(float listY, float rowH, int row) {
    return listY + row * rowH;
  }

  public static float[] pagerPrevSlot(boolean ownProfile) {
    float[] well = commentWell(ownProfile);
    return new float[] {well[0] + well[2] - 52.0F, well[1] + well[3] - 19.0F, 12.0F, 10.0F};
  }

  public static float[] pagerLabelSlot(boolean ownProfile) {
    float[] well = commentWell(ownProfile);
    return new float[] {well[0] + well[2] - 40.0F, well[1] + well[3] - 19.0F, 22.0F, 10.0F};
  }

  public static float[] pagerNextSlot(boolean ownProfile) {
    float[] well = commentWell(ownProfile);
    return new float[] {well[0] + well[2] - 18.0F, well[1] + well[3] - 19.0F, 12.0F, 10.0F};
  }

  public static float[] deleteSlot(float x, float y, float width, float height) {
    return new float[] {x + width - 19.0F, y + 1.0F, 10.0F, Math.min(10.0F, height - 2.0F)};
  }

  public static int framePages(int frameCount) {
    if (frameCount <= 0) {
      return 1;
    }
    return (frameCount + FRAMES_PER_PAGE - 1) / FRAMES_PER_PAGE;
  }

  public static int framePageStart(int page) {
    return Math.max(0, page) * FRAMES_PER_PAGE;
  }

  public static float[] frameCardSlot(boolean ownProfile, int indexOnPage, boolean pager) {
    float[] well = commentWell(ownProfile);
    float cardW = (well[2] - FRAME_GAP * (FRAMES_PER_PAGE + 1)) / FRAMES_PER_PAGE;
    float cardH = well[3] - FRAME_GAP * 2.0F - (pager ? PAGER_RESERVE : 0.0F);
    float x = well[0] + FRAME_GAP + indexOnPage * (cardW + FRAME_GAP);
    float y = well[1] + FRAME_GAP;
    return new float[] {x, y, cardW, cardH};
  }

  public static float[] frameButtonSlot(boolean ownProfile, int indexOnPage, boolean pager) {
    float[] card = frameCardSlot(ownProfile, indexOnPage, pager);
    return new float[] {card[0] + 6.0F, card[1] + card[3] - 14.0F, card[2] - 12.0F, 14.0F};
  }
}
