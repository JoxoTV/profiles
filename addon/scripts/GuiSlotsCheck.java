import net.crossprofiles.core.ui.GuiSlots;

/** Headless checks that the restored fa70e5a slot layout stays pixel-locked. */
public final class GuiSlotsCheck {

  public static void main(String[] args) {
    check(GuiSlots.CANVAS_W == 438.0F && GuiSlots.CANVAS_H == 283.0F, "canvas stays 438x283");
    check(slot(GuiSlots.HEADER, 46, 27, 244, 23), "header slot");
    check(slot(GuiSlots.COIN, 294, 28, 68, 21), "coin slot");
    check(slot(GuiSlots.FLAME, 118, 59, 86, 25), "streak slot");
    check(slot(GuiSlots.REP, 211, 59, 87, 25), "rep slot");
    check(slot(GuiSlots.RANK, 305, 59, 81, 24), "rank slot");
    check(slot(GuiSlots.PORTRAIT_HEAD, 57, 64, 48, 50), "portrait head slot");
    check(slot(GuiSlots.BIO, 114, 90, 173, 61), "bio slot");
    check(slot(GuiSlots.BIO_EDIT, 245, 134, 34, 14), "bio edit slot");
    check(slot(GuiSlots.FAVORITE, 288, 90, 101, 61), "favorite slot");
    check(slot(GuiSlots.FAVORITE_EDIT, 320, 134, 37, 14), "favorite edit slot");
    check(slot(GuiSlots.COMMENTS_TAB, 51, 158, 109, 16), "comments tab");
    check(slot(GuiSlots.FRAMES_TAB, 165, 158, 108, 16), "frames tab");
    check(slot(GuiSlots.LIST, 49, 175, 339, 48), "comment list");
    check(slot(GuiSlots.INPUT, 48, 224, 256, 29), "comment input");
    check(slot(GuiSlots.SEND, 308, 229, 78, 21), "send button");
    check(slot(GuiSlots.closeSlot(), 367, 29, 21, 20), "close button");
    check(GuiSlots.commentWell(true)[3] == 78.0F, "own profile extends the comment well");
    check(GuiSlots.commentWell(false)[3] == 48.0F, "other profiles keep the baked list height");
    check(GuiSlots.sendSlot()[1] == GuiSlots.SEND[1] + GuiSlots.SEND_NUDGE_Y, "send button keeps the 1px nudge");
    System.out.println("GuiSlotsCheck ok");
  }

  private static boolean slot(float[] value, float x, float y, float w, float h) {
    return value[0] == x && value[1] == y && value[2] == w && value[3] == h;
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
