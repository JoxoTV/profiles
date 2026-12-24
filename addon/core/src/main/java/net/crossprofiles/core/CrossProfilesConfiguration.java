package net.crossprofiles.core;

import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.TextFieldWidget.TextFieldSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/**
 * Addon settings shown in the Laby Client settings menu.
 * Coin costs themselves are configured on the backend so every server stays in sync.
 */
@ConfigName("settings")
public class CrossProfilesConfiguration extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @SettingSection("connection")
  @TextFieldSetting(maxLength = 256)
  private final ConfigProperty<String> backendUrl = new ConfigProperty<>("http://localhost:3000");

  @TextFieldSetting(maxLength = 128)
  private final ConfigProperty<String> apiToken = new ConfigProperty<>("");

  @SwitchSetting
  private final ConfigProperty<Boolean> offlinePreview = new ConfigProperty<>(true);

  @SettingSection("controls")
  @KeyBindSetting
  private final ConfigProperty<Key> openProfileKey = new ConfigProperty<>(Key.P);

  @SwitchSetting
  private final ConfigProperty<Boolean> showBulletPoint = new ConfigProperty<>(true);

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<String> backendUrl() {
    return this.backendUrl;
  }

  public ConfigProperty<String> apiToken() {
    return this.apiToken;
  }

  public ConfigProperty<Boolean> offlinePreview() {
    return this.offlinePreview;
  }

  public ConfigProperty<Key> openProfileKey() {
    return this.openProfileKey;
  }

  public ConfigProperty<Boolean> showBulletPoint() {
    return this.showBulletPoint;
  }
}
