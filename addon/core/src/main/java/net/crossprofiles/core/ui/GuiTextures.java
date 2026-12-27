package net.crossprofiles.core.ui;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.resources.ResourceLocation;

/** Loads each GUI texture once and reuses it for every following render. */
public final class GuiTextures {

  private static final Map<String, Icon> ICONS = new ConcurrentHashMap<>();
  private static final Map<Part, Icon> PARTS = new ConcurrentHashMap<>();

  private record Part(String file, int left, int top, int width, int height) {
  }

  private GuiTextures() {
  }

  public static Icon icon(String fileName) {
    return ICONS.computeIfAbsent(fileName, name -> Icon.texture(location(name)));
  }

  /** One square picture of a sheet that holds {@code count} of them side by side. */
  public static Icon sprite(String fileName, int index, int count, int size) {
    return ICONS.computeIfAbsent(
        fileName + "#" + index,
        name -> Icon.sprite(location(fileName), index * size, 0, size, size, count * size, size)
    );
  }

  /** Any part of a sheet. */
  public static Icon part(String fileName, int sheetWidth, int sheetHeight, int left, int top, int width, int height) {
    return PARTS.computeIfAbsent(new Part(fileName, left, top, width, height), part -> Icon.sprite(location(fileName), left, top, width, height, sheetWidth, sheetHeight));
  }

  private static ResourceLocation location(String fileName) {
    return ResourceLocation.create("profiles", "textures/gui/" + fileName);
  }
}
