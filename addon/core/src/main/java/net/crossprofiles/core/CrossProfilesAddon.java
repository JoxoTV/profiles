package net.crossprofiles.core;

import net.crossprofiles.core.client.ProfileService;
import net.crossprofiles.core.command.ModCommand;
import net.crossprofiles.core.command.ProfileCommand;
import net.crossprofiles.core.interaction.ViewProfileBulletPoint;
import net.crossprofiles.core.listener.LoginListener;
import net.crossprofiles.core.listener.PlaytimeHeartbeatListener;
import net.crossprofiles.core.listener.ProfileKeybindListener;
import net.crossprofiles.core.listener.ProfileTypingListener;
import net.crossprofiles.core.listener.ProfilesConfigMigrator;
import net.crossprofiles.core.ui.ProfilePicture;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class CrossProfilesAddon extends LabyAddon<ProfilesConfiguration> {

  private static CrossProfilesAddon instance;
  private final ProfileTexts texts = new ProfileTexts(() -> this.configuration().language().get());
  private ProfileService profiles;

  @Override
  protected void enable() {
    instance = this;
    this.registerSettingCategory();
    this.profiles = new ProfileService(this);
    if (this.configuration().enabled().get()) {
      this.profiles.refreshStatus(online -> this.logger().info("Profiles backend is {}", online ? "reachable" : "offline"));
    }

    this.registerCommand(new ProfileCommand(this));
    this.registerCommand(new ModCommand(this));
    this.registerListener(new ProfilesConfigMigrator());
    this.registerListener(new LoginListener(this));
    this.registerListener(new PlaytimeHeartbeatListener(this));
    this.registerListener(new ProfileKeybindListener(this));
    this.registerListener(new ProfileTypingListener());
    this.registerListener(new ProfilePicture(this));
    this.labyAPI().interactionMenuRegistry().register(new ViewProfileBulletPoint(this));

    this.logger().info("Profiles enabled");
  }

  @Override
  protected Class<ProfilesConfiguration> configurationClass() {
    return ProfilesConfiguration.class;
  }

  @Override
  protected void onDeactivated() {
    if (this.profiles != null) {
      this.profiles.close();
    }
  }

  public ProfileService profiles() {
    return this.profiles;
  }

  public ProfileTexts texts() {
    return this.texts;
  }

  public static CrossProfilesAddon instance() {
    return instance;
  }
}
