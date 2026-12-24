package net.crossprofiles.core.ui;

import net.crossprofiles.core.CrossProfilesAddon;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;

public final class ProfileOpener {

  private ProfileOpener() {
  }

  public static void openOwn(CrossProfilesAddon addon) {
    addon.profiles().resolveAndOpen("", id -> open(addon, id, SessionName.own()), message -> showError(addon));
  }

  public static void openNamed(CrossProfilesAddon addon, String nameOrUuid) {
    addon.profiles().resolveAndOpen(nameOrUuid, id -> open(addon, id, nameOrUuid), message -> showError(addon));
  }

  public static void open(CrossProfilesAddon addon, String idOrName, String displayName) {
    Laby.labyAPI().minecraft().executeNextTick(() ->
        Laby.labyAPI().minecraft().minecraftWindow().displayScreen(
            new ProfileActivity(addon, idOrName, displayName)
        )
    );
  }

  public static void close() {
    Laby.labyAPI().minecraft().minecraftWindow().closeScreen();
  }

  public static boolean isProfileOpen() {
    for (net.labymod.api.client.gui.screen.activity.Activity activity
        : Laby.labyAPI().minecraft().minecraftWindow().getOpenActivities()) {
      if (activity instanceof ProfileActivity) {
        return true;
      }
    }
    return false;
  }

  private static void showError(CrossProfilesAddon addon) {
    Laby.labyAPI().minecraft().executeOnRenderThread(() ->
        Laby.labyAPI().minecraft().chatExecutor().displayClientMessage(
            Component.text(addon.texts().get("profiles.ui.loadError"), NamedTextColor.RED)
        )
    );
  }

  private static final class SessionName {
    private static String own() {
      return net.crossprofiles.core.client.SessionIdentity.name();
    }
  }
}
