package net.crossprofiles.core.ui;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.ResourceLocation;

/** Loads each GUI texture once and reuses it for every following render. */
public final class GuiTextures {

  private static final Map<String, Icon> ICONS = new ConcurrentHashMap<>();

  private GuiTextures() {
  }

  public static Icon icon(String fileName) {
    return ICONS.computeIfAbsent(
        fileName,
        name -> Icon.texture(ResourceLocation.create("profiles", "textures/gui/" + name))
    );
  }
}
