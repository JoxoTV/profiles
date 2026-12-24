package net.crossprofiles.core.ui;

import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Local frame catalog used by the UI and by offline preview mode.
 * Change prices here and in backend/src/frames.ts together.
 */
public final class FrameCatalog {

  public static final String DEFAULT_ID = "default_gray";

  /** Sorted by price. Playing for one hour earns 60 coins, so the most expensive frame is a goal for many weeks. */
  private static final List<FrameInfo> ALL = List.of(
      new FrameInfo(DEFAULT_ID, 0),
      new FrameInfo("stone", 100),
      new FrameInfo("honey_oak", 2000),
      new FrameInfo("cherry_blossom", 2000),
      new FrameInfo("starry_sky", 5000),
      new FrameInfo("mossy_forest", 10000)
  );

  private FrameCatalog() {
  }

  public static List<FrameInfo> all() {
    return ALL;
  }

  public static String canonical(String id) {
    if (id == null) {
      return DEFAULT_ID;
    }
    String trimmed = id.trim();
    if (trimmed.isEmpty() || "default".equals(trimmed) || DEFAULT_ID.equals(trimmed)) {
      return DEFAULT_ID;
    }
    return trimmed;
  }

  public static boolean known(String id) {
    String canonical = canonical(id);
    for (FrameInfo frame : all()) {
      if (frame.id.equals(canonical)) {
        return true;
      }
    }
    return false;
  }

  public static FrameInfo byId(String id) {
    String canonical = canonical(id);
    for (FrameInfo frame : all()) {
      if (frame.id.equals(canonical)) {
        return frame;
      }
    }
    return all().get(0);
  }

  /** Frame texture. The own-profile version has the edit buttons, the shop tab, and a taller list. */
  public static String textureFile(String id, boolean ownProfile) {
    return "frame_" + byId(id).id + (ownProfile ? "_own.png" : ".png");
  }

  public static String thumbFile(String id) {
    return "thumb_" + byId(id).id + ".png";
  }

  public static boolean owns(List<String> owned, String frameId) {
    String canonical = canonical(frameId);
    if (DEFAULT_ID.equals(canonical)) {
      return true;
    }
    if (owned == null) {
      return false;
    }
    for (String entry : owned) {
      if (canonical.equals(canonical(entry))) {
        return true;
      }
    }
    return false;
  }
}
