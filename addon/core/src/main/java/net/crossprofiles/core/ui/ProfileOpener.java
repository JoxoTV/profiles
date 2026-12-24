package net.crossprofiles.core.ui;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.SessionIdentity;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.activity.Activity;

/** Opens, finds, and closes the profile screen. */
public final class ProfileOpener {

  private ProfileOpener() {
  }

  public static void openOwn(CrossProfilesAddon addon) {
    open(addon, "", SessionIdentity.name());
  }

  /** @param idOrName UUID or name of the player, or an empty text for your own profile */
  public static void open(CrossProfilesAddon addon, String idOrName, String displayName) {
    // The chat closes its own screen after a command, so the profile has to wait for the next tick.
    Laby.labyAPI().minecraft().executeNextTick(() ->
        Laby.labyAPI().minecraft().minecraftWindow().displayScreen(new ProfileActivity(addon, idOrName, displayName)));
  }

  public static void close() {
    Laby.labyAPI().minecraft().minecraftWindow().closeScreen();
  }

  /** The open profile screen, or null. */
  public static ProfileActivity openScreen() {
    for (Activity activity : Laby.labyAPI().minecraft().minecraftWindow().getOpenActivities()) {
      if (activity instanceof ProfileActivity profile) {
        return profile;
      }
    }
    return null;
  }
}
