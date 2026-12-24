package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Local frame catalog used by the UI and by offline preview mode.
 * Change prices/colors here and in backend/src/frames.ts together.
 */
public final class FrameCatalog {

  private FrameCatalog() {
  }

  public static List<FrameInfo> all() {
    List<FrameInfo> frames = new ArrayList<>();
    frames.add(frame("default_gray", "Standard Grau", "Clean classic Minecraft gray card.", 0, "#C6C6C6"));
    frames.add(frame("mossy_forest", "Wald & Moos", "Stone frame wrapped in moss, vines, and forest leaves.", 40, "#3E8A3A"));
    frames.add(frame("honey_oak", "Honig & Bienen", "Warm oak planks with golden portrait trim, hives, bees, and honeycomb.", 50, "#C4843A"));
    return frames;
  }

  public static String canonical(String id) {
    if (id == null || id.isEmpty() || "default".equals(id) || "default_gray".equals(id)) {
      return "default_gray";
    }
    return id;
  }

  public static boolean known(String id) {
    String canonical = canonical(id);
    return "default_gray".equals(canonical) || "mossy_forest".equals(canonical) || "honey_oak".equals(canonical);
  }

  public static FrameInfo byId(String id) {
    String canonical = canonical(id);
    List<FrameInfo> frames = all();
    for (FrameInfo frame : frames) {
      if (frame.id.equals(canonical)) {
        return frame;
      }
    }
    return frames.get(0);
  }

  public static List<FrameInfo> onlyKnown(List<FrameInfo> incoming) {
    List<FrameInfo> frames = new ArrayList<>();
    if (incoming != null) {
      for (FrameInfo frame : incoming) {
        if (frame != null && known(frame.id)) {
          frames.add(byId(frame.id));
        }
      }
    }
    if (frames.isEmpty()) {
      return all();
    }
    return frames;
  }

  public static int argb(String frameId) {
    return argb(frameId, 0xFF000000);
  }

  public static int argb(String frameId, int alphaMask) {
    String hex = byId(frameId).previewColor;
    if (hex.startsWith("#")) {
      hex = hex.substring(1);
    }
    int rgb = Integer.parseInt(hex, 16);
    return alphaMask | rgb;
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
