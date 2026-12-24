package net.crossprofiles.core.listener;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ui.ProfileActivity;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.activity.Activity;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.window.Window;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.KeyEvent;

public class ProfileKeybindListener {

  private final CrossProfilesAddon addon;

  public ProfileKeybindListener(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onKey(KeyEvent event) {
    if (!this.addon.configuration().enabled().get()) {
      return;
    }
    if (event.state() != KeyEvent.State.PRESS) {
      return;
    }
    Key bound = this.addon.configuration().openProfileKey().get();
    if (bound == null || bound == Key.NONE || event.key() != bound) {
      return;
    }

    Window window = Laby.labyAPI().minecraft().minecraftWindow();
    ProfileActivity openProfile = this.findOpenProfile(window);
    if (openProfile != null) {
      if (!openProfile.isTyping()) {
        ProfileOpener.close();
      }
      return;
    }
    if (window.isScreenOpened()) {
      return;
    }
    ProfileOpener.openOwn(this.addon);
  }

  private ProfileActivity findOpenProfile(Window window) {
    for (Activity activity : window.getOpenActivities()) {
      if (activity instanceof ProfileActivity profile) {
        return profile;
      }
    }
    return null;
  }
}
