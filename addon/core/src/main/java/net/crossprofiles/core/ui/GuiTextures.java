package net.crossprofiles.core.ui;

import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.ResourceLocation;

public final class GuiTextures {

  private GuiTextures() {
  }

  public static Icon icon(String fileName) {
    Icon icon = Icon.texture(ResourceLocation.create("profiles", "textures/gui/" + fileName));
    icon.setHoverOffset(0, 0);
    return icon;
  }

  public static String frameFile(String frameId) {
    String canonical = FrameCatalog.canonical(frameId);
    if ("mossy_forest".equals(canonical)) {
      return "frame_mossy_forest.png";
    }
    if ("honey_oak".equals(canonical)) {
      return "frame_honey_oak.png";
    }
    return "frame_default_gray.png";
  }

  public static boolean darkInk(String frameId) {
    return false;
  }
}
