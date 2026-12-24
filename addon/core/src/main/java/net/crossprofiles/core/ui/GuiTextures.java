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
    String canonical = FrameCatalog.known(frameId) ? FrameCatalog.canonical(frameId) : FrameCatalog.DEFAULT_ID;
    return "frame_" + canonical + ".png";
  }
}
