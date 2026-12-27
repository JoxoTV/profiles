package net.crossprofiles.core;

import net.crossprofiles.core.ui.CardSize;
import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;

/**
 * Player-facing settings. Technical backend fields live on the Advanced page.
 */
@ConfigName("settings")
public class ProfilesConfiguration extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @DropdownSetting
  private final ConfigProperty<ProfilesLanguage> language = new ConfigProperty<>(ProfilesLanguage.AUTO);

  @SettingSection("controls")
  @KeyBindSetting
  private final ConfigProperty<Key> openProfileKey = new ConfigProperty<>(Key.P);

  @SwitchSetting
  private final ConfigProperty<Boolean> showBulletPoint = new ConfigProperty<>(true);

  /** Only with this switch, the addon talks to the server. It is off until the player has agreed. */
  @SettingSection("online")
  @SwitchSetting
  private final ConfigProperty<Boolean> online = new ConfigProperty<>(false);

  @SettingSection("card")
  @SwitchSetting
  private final ConfigProperty<Boolean> animations = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> sounds = new ConfigProperty<>(true);

  @DropdownSetting
  private final ConfigProperty<CardSize> cardSize = new ConfigProperty<>(CardSize.NORMAL);

  @SwitchSetting
  private final ConfigProperty<Boolean> intros = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> depth = new ConfigProperty<>(true);

  @SwitchSetting
  private final ConfigProperty<Boolean> calm = new ConfigProperty<>(false);

  @SwitchSetting
  private final ConfigProperty<Boolean> paw = new ConfigProperty<>(true);

  /** Whether the player has already answered the question about the server. It has no field in the settings. */
  private final ConfigProperty<Boolean> askedOnline = new ConfigProperty<>(false);
  /** The last version whose news the player has seen. */
  private final ConfigProperty<String> seenVersion = new ConfigProperty<>("");
  /** The last birthdays on which the player got the message in the chat and the window with the cake. */
  private final ConfigProperty<String> wishedOn = new ConfigProperty<>("");
  private final ConfigProperty<String> celebratedOn = new ConfigProperty<>("");

  /** Buttons at the top of the own card, as {@code MenuItem} reads them. */
  private final ConfigProperty<String> menuBar = new ConfigProperty<>("usual");

  /** Small things that the pages have to know again the next time, for example which stage of an animal the player has already seen. */
  private final ConfigProperty<String> memory = new ConfigProperty<>("");

  @SettingSection("advanced")
  private final ProfilesAdvancedConfiguration advanced = new ProfilesAdvancedConfiguration();

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  @Override
  public int getConfigVersion() {
    return 4;
  }

  public ConfigProperty<ProfilesLanguage> language() {
    return this.language;
  }

  public ConfigProperty<Key> openProfileKey() {
    return this.openProfileKey;
  }

  public ConfigProperty<Boolean> showBulletPoint() {
    return this.showBulletPoint;
  }

  /** Decorations, emojis, and badges move. */
  public ConfigProperty<Boolean> animations() {
    return this.animations;
  }

  public ConfigProperty<Boolean> sounds() {
    return this.sounds;
  }

  public ConfigProperty<CardSize> cardSize() {
    return this.cardSize;
  }

  /** Short animations while a card opens. */
  public ConfigProperty<Boolean> intros() {
    return this.intros;
  }

  /** Backgrounds move a little with the mouse. */
  public ConfigProperty<Boolean> depth() {
    return this.depth;
  }

  /** Fewer things that fly around, and shorter intros. */
  public ConfigProperty<Boolean> calm() {
    return this.calm;
  }

  public ConfigProperty<Boolean> paw() {
    return this.paw;
  }

  public ConfigProperty<String> menuBar() {
    return this.menuBar;
  }

  public ConfigProperty<Boolean> online() {
    return this.online;
  }

  public ConfigProperty<Boolean> askedOnline() {
    return this.askedOnline;
  }

  public ConfigProperty<String> seenVersion() {
    return this.seenVersion;
  }

  public ConfigProperty<String> wishedOn() {
    return this.wishedOn;
  }

  public ConfigProperty<String> celebratedOn() {
    return this.celebratedOn;
  }

  /** Pairs of a key and a value, with a semicolon between them. */
  public ConfigProperty<String> memory() {
    return this.memory;
  }

  public ProfilesAdvancedConfiguration advanced() {
    return this.advanced;
  }

  public ConfigProperty<String> backendUrl() {
    return this.advanced.backendUrl();
  }

  public ConfigProperty<Boolean> offlinePreview() {
    return this.advanced.offlinePreview();
  }
}
