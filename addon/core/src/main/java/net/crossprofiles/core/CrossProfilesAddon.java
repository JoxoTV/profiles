package net.crossprofiles.core;

import net.crossprofiles.core.client.ProfileService;
import net.crossprofiles.core.command.ProfileCommand;
import net.crossprofiles.core.interaction.ViewProfileBulletPoint;
import net.crossprofiles.core.listener.PlaytimeHeartbeatListener;
import net.crossprofiles.core.listener.ProfileKeybindListener;
import net.crossprofiles.core.listener.ProfileTypingListener;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class CrossProfilesAddon extends LabyAddon<CrossProfilesConfiguration> {

  private static CrossProfilesAddon instance;
  private ProfileService profiles;

  @Override
  protected void enable() {
    instance = this;
    this.registerSettingCategory();
    this.profiles = new ProfileService(this);
    this.profiles.refreshBackendStatus(online ->
        this.logger().info(online
            ? "Cross Profiles backend is reachable"
            : "Cross Profiles backend is offline, using local preview store")
    );

    this.registerCommand(new ProfileCommand(this));
    this.registerListener(new PlaytimeHeartbeatListener(this));
    this.registerListener(new ProfileKeybindListener(this));
    this.registerListener(new ProfileTypingListener());
    this.labyAPI().interactionMenuRegistry().register(new ViewProfileBulletPoint(this));

    this.logger().info("Cross Profiles enabled");
  }

  @Override
  protected Class<CrossProfilesConfiguration> configurationClass() {
    return CrossProfilesConfiguration.class;
  }

  public ProfileService profiles() {
    return this.profiles;
  }

  public static CrossProfilesAddon instance() {
    return instance;
  }
}
