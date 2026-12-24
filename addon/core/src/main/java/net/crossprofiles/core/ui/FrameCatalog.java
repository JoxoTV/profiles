package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Local frame catalog used by the UI and by offline preview mode.
 * Change prices/colors here and in backend/src/frames.ts together.
 */
public final class FrameCatalog {

  public static final String DEFAULT_ID = "default_gray";

  private FrameCatalog() {
  }

  /** Sorted by price. Playing for one hour earns 60 coins, so the most expensive frame is a goal for many weeks. */
  public static List<FrameInfo> all() {
    List<FrameInfo> frames = new ArrayList<>();
    frames.add(frame("default_gray", "Standard Grau", "Plain gray card without decoration.", 0, "#5C5C67"));
    frames.add(frame("stone", "Stone", "Old stone wall with ivy and a small stone cat.", 100, "#7B7986"));
    frames.add(frame("honey_oak", "Honig & Blumen", "Warm oak planks with golden honey drips and wildflowers.", 2000, "#C4843A"));
    frames.add(frame("cherry_blossom", "Kirschblüte", "Dark wood frame wrapped in pink cherry blossoms.", 2000, "#E8A0B4"));
    frames.add(frame("starry_sky", "Sternenhimmel", "Midnight frame with white stars, small clouds, and a crescent moon.", 5000, "#4A5FBF"));
    frames.add(frame("mossy_forest", "Wald & Moos", "Stone frame wrapped in moss, vines, and forest leaves.", 10000, "#3E8A3A"));
    return frames;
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

  public static List<FrameInfo> onlyKnown(List<FrameInfo> incoming) {
    if (incoming == null || incoming.isEmpty()) {
      return all();
    }
    List<FrameInfo> frames = new ArrayList<>();
    for (FrameInfo catalog : all()) {
      for (FrameInfo frame : incoming) {
        if (frame != null && catalog.id.equals(canonical(frame.id))) {
          frames.add(catalog);
          break;
        }
      }
    }
    return frames.isEmpty() ? all() : frames;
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

  private static FrameInfo frame(String id, String name, String description, int price, String color) {
    FrameInfo info = new FrameInfo();
    info.id = id;
    info.name = name;
    info.description = description;
    info.price = price;
    info.previewColor = color;
    return info;
  }
}
