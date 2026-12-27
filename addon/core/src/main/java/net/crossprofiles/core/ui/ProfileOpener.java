package net.crossprofiles.core.ui;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.Festival;
import net.labymod.api.Laby;

/** Opens, finds, and closes the profile screen. */
public final class ProfileOpener {

  private ProfileOpener() {
  }

  public static void openOwn(CrossProfilesAddon addon) {
    open(addon, "", SessionIdentity.name());
  }

  public static void openIntroduction(CrossProfilesAddon addon) {
    Laby.labyAPI().minecraft().executeNextTick(() ->
        Laby.labyAPI().minecraft().minecraftWindow().displayScreen(new ProfileActivity(addon, "", SessionIdentity.name()).replayIntroduction()));
  }

  /** Opens your own profile with the page of a festival. */
  public static void openFestival(CrossProfilesAddon addon, Festival festival) {
    Laby.labyAPI().minecraft().executeNextTick(() ->
        Laby.labyAPI().minecraft().minecraftWindow().displayScreen(new ProfileActivity(addon, "", SessionIdentity.name()).festival(festival)));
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
    return (ProfileActivity) Laby.references().activityController().findOpenActivity(ProfileActivity.class::isInstance);
  }
}
