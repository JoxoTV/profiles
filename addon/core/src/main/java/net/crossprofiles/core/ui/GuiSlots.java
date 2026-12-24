package net.crossprofiles.core.ui;

/**
 * Shared canvas coordinates for every aligned profile frame.
 * Switching frames must not move a slot by even one pixel.
 * Values come from addon/scripts/gui_slots.json.
 */
public final class GuiSlots {

  public static final float CANVAS_W = 438.0F;
  public static final float CANVAS_H = 283.0F;

  public static final float[] HEADER = {46, 27, 244, 23};
  public static final float[] COIN = {294, 28, 68, 21};
  public static final float[] COIN_TEXT = {318, 28, 40, 21};
  public static final float[] FLAME = {118, 59, 86, 25};
  public static final float[] CLOSE = {367, 29, 21, 20};
  public static final float[] CLOSE_OAK = {373, 27, 22, 19};
  public static final float[] RANK = {305, 59, 81, 24};
  public static final float[] PORTRAIT_HEAD = {57, 64, 48, 50};
  public static final float[] FLAME_TEXT = {142, 59, 58, 25};
  public static final float[] REP = {211, 59, 87, 25};
  public static final float[] REP_BUTTON = {305, 59, 81, 24};
  public static final float[] BIO = {114, 90, 173, 61};
  public static final float[] BIO_EDIT = {245, 134, 34, 14};
  public static final float[] FAVORITE = {288, 90, 101, 61};
  public static final float[] FAVORITE_EDIT = {320, 134, 37, 14};
  public static final float[] COMMENTS_TAB = {51, 158, 109, 16};
  public static final float[] FRAMES_TAB = {165, 158, 108, 16};
  public static final float[] LIST = {49, 175, 339, 48};
  public static final float[] INPUT = {48, 224, 256, 29};
  public static final float[] SEND = {308, 229, 78, 21};

  private GuiSlots() {
  }

  public static float[] closeSlot(String frameId) {
    return CLOSE;
  }
}
