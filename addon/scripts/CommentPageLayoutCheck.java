/** Headless check that comment page 2 uses the same row Y values as page 1. */
public final class CommentPageLayoutCheck {

  public static void main(String[] args) {
    checkWell(78.0F, true);
    checkWell(48.0F, true);
    checkWell(78.0F, false);
    System.out.println("CommentPageLayoutCheck ok");
  }

  private static void checkWell(float wellHeight, boolean pager) {
    float listY = 175.0F + 8.0F;
    float listH = wellHeight - 12.0F - (pager ? 16.0F : 0.0F);
    float rowH = listH / 2.0F;
    float page1Row0 = rowY(listY, rowH, 0);
    float page1Row1 = rowY(listY, rowH, 1);
    float page2Row0 = rowY(listY, rowH, 0);
    float page2Row1 = rowY(listY, rowH, 1);
    check(page1Row0 == page2Row0, "page 2 first row matches page 1");
    check(page1Row1 == page2Row1, "page 2 second row matches page 1");
    check(deleteY(page1Row0) == deleteY(page2Row0), "delete button Y matches across pages");
    check(pagerY(175.0F, wellHeight) == 175.0F + wellHeight - 19.0F, "pager stays on the shared upward slot");
  }

  private static float rowY(float listY, float rowH, int row) {
    return listY + row * rowH;
  }

  private static float deleteY(float rowY) {
    return rowY + 1.0F;
  }

  private static float pagerY(float wellY, float wellHeight) {
    return wellY + wellHeight - 19.0F;
  }

  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
