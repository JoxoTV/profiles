package net.crossprofiles.core.listener;

import net.crossprofiles.core.CrossProfilesAddon;
import net.labymod.api.Laby;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.client.world.WorldEnterEvent;

/**
 * Tracks active playtime in the background and awards coins through the backend heartbeat.
 * Playtime itself is never shown in the profile UI.
 */
public class PlaytimeHeartbeatListener {

  private static final int HEARTBEAT_SECONDS = 30;

  private final CrossProfilesAddon addon;
  private int tickCounter;
  private int pendingSeconds;
  private volatile boolean sending;

  public PlaytimeHeartbeatListener(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onWorldEnter(WorldEnterEvent event) {
    if (this.addon.configuration().enabled().get()) {
      this.addon.profiles().refreshStatus(online -> {
      });
    }
  }

  @Subscribe
  public void onGameTick(GameTickEvent event) {
    if (event.phase() != Phase.PRE) {
      return;
    }
    if (!this.addon.configuration().enabled().get()) {
      return;
    }
    if (!Laby.labyAPI().serverController().isConnected()) {
      return;
    }
    if (Laby.labyAPI().minecraft().getClientPlayer() == null) {
      return;
    }

    this.tickCounter++;
    if (this.tickCounter < 20) {
      return;
    }
    this.tickCounter = 0;
    this.pendingSeconds++;
    if (this.pendingSeconds < HEARTBEAT_SECONDS || this.sending) {
      return;
    }

    int seconds = this.pendingSeconds;
    this.pendingSeconds = 0;
    this.sending = true;
    this.addon.profiles().heartbeat(seconds, result -> this.sending = false);
  }
}
