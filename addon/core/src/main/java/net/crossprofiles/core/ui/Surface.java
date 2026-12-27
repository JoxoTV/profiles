package net.crossprofiles.core.ui;

/**
 * The few drawing calls the profile screen needs, in screen coordinates.
 * LabySurface is the in-game version. The preview tool draws into an image instead,
 * so the layout can be checked without starting the game.
 */
public interface Surface {

  /** @param color tone that the picture is multiplied with, and how solid it is */
  void texture(String file, float x, float y, float width, float height, int color);

  /** One picture of a sheet with {@code count} square pictures side by side, each {@code pixels} wide. */
  void sprite(String file, int index, int count, int pixels, float x, float y, float width, float height, int color);

  /**
   * Any part of a picture.
   *
   * @param color tone that the picture is multiplied with, and how solid it is
   */
  void part(String file, int sheetWidth, int sheetHeight, int left, int top, int pixelsWide, int pixelsHigh, float x, float y, float width, float height, int color);

  void head(String uuid, String username, boolean self, float x, float y, float width, float height, int color);

  void rect(float x, float y, float width, float height, int color);

  void text(String text, float x, float y, int color, float scale);

  float textWidth(String text);

  void pushClip(float x, float y, float width, float height);

  void popClip();
}
