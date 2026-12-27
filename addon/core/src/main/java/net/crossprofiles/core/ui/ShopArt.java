package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.Catalog;

/** File names and sizes of the pictures that belong to the frames and decorations. tools/art draws them. */
public final class ShopArt {

  /** Pictures side by side in the sheet of one decoration. */
  public static final int DECORATION_PICTURES = 16;
  /** Width and height of one picture. The head covers the 48 pixels in its middle. */
  public static final int DECORATION_SIZE = 104;
  /** Clear room on all sides of it. Only what flies away from the head reaches into it. */
  public static final int DECORATION_MARGIN = 14;
  private static final long PICTURE_MS = 140L;

  private ShopArt() {
  }

  /** The version for your own profile has the coins, the edit buttons, the shop tabs, and a taller list. */
  public static String frame(String id, boolean ownProfile) {
    return "frame_" + Catalog.FRAMES.canonical(id) + (ownProfile ? "_own.png" : ".png");
  }

  /** @param layer far, middle, or near */
  public static String scene(String id, String layer) {
    return "scene_" + layer + "_" + Catalog.FRAMES.canonical(id) + ".png";
  }

  public static String frameThumbnail(String id) {
    return "thumb_" + Catalog.FRAMES.canonical(id) + ".png";
  }

  public static String decoration(String id) {
    return "deco_" + id + ".png";
  }

  /** One picture without anything that hangs in the air, for players who have switched off the animations. */
  public static String stillDecoration(String id) {
    return "still_" + id + ".png";
  }

  /** Picture of the animation at this moment. */
  public static int decorationPicture(long timeMs) {
    return (int) (timeMs / PICTURE_MS % DECORATION_PICTURES);
  }
}
