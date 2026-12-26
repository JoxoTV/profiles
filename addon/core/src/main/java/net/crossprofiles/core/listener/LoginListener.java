package net.crossprofiles.core.listener;

import net.crossprofiles.core.CrossProfilesAddon;
import net.labymod.api.Laby;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.labymod.labyconnect.session.LabyConnectTokenEvent;
import net.labymod.api.labyconnect.TokenStorage;

/** LabyMod often gets its pass a moment after the start of the game. The login works from then on. */
public final class LoginListener {

  private final CrossProfilesAddon addon;

  public LoginListener(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onToken(LabyConnectTokenEvent event) {
    if (event.purpose() == TokenStorage.Purpose.JWT) {
      Laby.labyAPI().minecraft().executeOnRenderThread(() -> this.addon.profiles().passArrived());
    }
  }
}
