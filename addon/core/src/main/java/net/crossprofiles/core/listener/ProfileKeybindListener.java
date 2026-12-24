package net.crossprofiles.core.listener;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ui.ProfileActivity;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.KeyEvent;

/** Opens your own profile with the key from the settings, and closes it with the same key. */
public class ProfileKeybindListener {

  private final CrossProfilesAddon addon;

  public ProfileKeybindListener(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onKey(KeyEvent event) {
    Key bound = this.addon.configuration().openProfileKey().get();
    if (event.state() != KeyEvent.State.PRESS || bound == null || bound == Key.NONE || event.key() != bound
        || !this.addon.configuration().enabled().get()) {
      return;
    }
    ProfileActivity open = ProfileOpener.openScreen();
    if (open == null) {
      if (!Laby.labyAPI().minecraft().minecraftWindow().isScreenOpened()) {
        ProfileOpener.openOwn(this.addon);
      }
    } else if (!open.isTyping()) {
      ProfileOpener.close();
    }
  }
}
