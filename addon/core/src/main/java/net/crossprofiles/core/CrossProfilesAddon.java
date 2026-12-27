package net.crossprofiles.core;

import net.crossprofiles.core.client.ProfileService;
import net.crossprofiles.core.command.FestivalCommand;
import net.crossprofiles.core.command.ModCommand;
import net.crossprofiles.core.command.ProfileCommand;
import net.crossprofiles.core.interaction.ViewProfileBulletPoint;
import net.crossprofiles.core.listener.LoginListener;
import net.crossprofiles.core.listener.PlaytimeHeartbeatListener;
import net.crossprofiles.core.listener.ProfileKeybindListener;
import net.crossprofiles.core.listener.ProfileTypingListener;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.ProfileLinks;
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
    this.findServer();
    this.profiles = new ProfileService(this);
    if (this.configuration().enabled().get()) {
      this.profiles.refreshStatus(online -> this.logger().info("Profiles backend is {}", online ? "reachable" : "offline"));
    }

    this.registerCommand(new ProfileCommand(this));
    this.registerCommand(new ModCommand(this));
    this.registerFestival("silvester", Festival.NEW_YEAR);
    this.registerFestival("ostern", Festival.EASTER);
    this.registerListener(new LoginListener(this));
    this.registerListener(new PlaytimeHeartbeatListener(this));
    this.registerListener(new ProfileKeybindListener(this));
    this.registerListener(new ProfileTypingListener());
    this.registerListener(new ProfilePicture(this));
    this.labyAPI().interactionMenuRegistry().register(new ViewProfileBulletPoint(this));

    this.logger().info("Profiles enabled");
  }

  /** Another addon with the same command goes first. The page also opens with /profile and the word. */
  private void registerFestival(String word, Festival festival) {
    if (!this.labyAPI().commandService().isCommand(word)) {
      this.registerCommand(new FestivalCommand(this, word, festival));
    }
  }

  /** Until version 1.9, the server ran on the computer of the player. Whoever had Profiles before still has that address in the settings. */
  private void findServer() {
    String address = this.configuration().backendUrl().get();
    if (address == null || address.isBlank() || ProfileLinks.isOldServer(address)) {
      this.configuration().backendUrl().set(ProfileLinks.SERVER);
      this.saveConfiguration();
    }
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
