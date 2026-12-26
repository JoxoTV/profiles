package net.crossprofiles.core;

import net.crossprofiles.core.shared.ProfileLinks;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.Config;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/**
 * Developer and server settings. Regular players never need this page.
 */
public class ProfilesAdvancedConfiguration extends Config {

  @TextFieldSetting(maxLength = 256)
  private final ConfigProperty<String> backendUrl = new ConfigProperty<>(ProfileLinks.SERVER);

  @SwitchSetting
  private final ConfigProperty<Boolean> offlinePreview = new ConfigProperty<>(true);

  public ConfigProperty<String> backendUrl() {
    return this.backendUrl;
  }

  public ConfigProperty<Boolean> offlinePreview() {
    return this.offlinePreview;
  }
}
