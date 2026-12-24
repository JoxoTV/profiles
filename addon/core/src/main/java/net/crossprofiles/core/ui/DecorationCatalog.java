package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Animated decorations around the player head. Prices also live in backend/src/decorations.ts,
 * the sheet layout in addon/tools/art/decorations.py. Change them together.
 */
public final class DecorationCatalog {

  public static final String NONE = "none";
  /** Pictures side by side in one sheet. */
  public static final int FRAMES = 16;
  /** Width and height of one picture. The head covers the 48 pixels in its middle. */
  public static final int SIZE = 76;
  private static final long FRAME_MS = 140L;

  private static final List<FrameInfo> ALL = List.of(
      item(NONE, 0),
      item("leaves", 500),
      item("autumn", 1000),
      item("water", 2500),
      item("clouds", 5000),
      item("terrarium", 7500)
  );

  private DecorationCatalog() {
  }

  /** Sorted by price, starting with no decoration. */
  public static List<FrameInfo> all() {
    return ALL;
  }

  /** Unknown and missing ids count as no decoration. */
  public static String canonical(String id) {
    return id != null && known(id.trim()) ? id.trim() : NONE;
  }

  public static boolean known(String id) {
    return ALL.stream().anyMatch(item -> item.id.equals(id));
  }

  public static boolean owns(List<String> owned, String id) {
    return NONE.equals(id) || owned != null && owned.contains(id);
  }

  /** Known ids without duplicates, always including no decoration. */
  public static List<String> cleanOwned(List<String> owned) {
    List<String> clean = new ArrayList<>(List.of(NONE));
    if (owned != null) {
      for (String id : owned) {
        if (known(id) && !clean.contains(id)) {
          clean.add(id);
        }
      }
    }
    return clean;
  }

  public static String sheetFile(String id) {
    return "deco_" + id + ".png";
  }

  /** Picture of the animation at this moment. */
  public static int frameAt(long timeMs) {
    return (int) Math.floorMod(timeMs / FRAME_MS, (long) FRAMES);
  }

  private static FrameInfo item(String id, int price) {
    FrameInfo info = new FrameInfo();
    info.id = id;
    info.name = id;
    info.price = price;
    return info;
  }
}
