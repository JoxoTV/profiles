package net.crossprofiles.core.listener;

import java.time.LocalDate;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.IdleTimer;
import net.labymod.api.Laby;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.event.ClickEvent;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.network.server.ServerData;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.client.world.WorldEnterEvent;
import net.labymod.api.util.math.position.Position;

/**
 * Tracks active playtime in the background and awards coins through the backend heartbeat.
 * Playtime itself is never shown in the profile UI. Standing around does not count.
 */
public class PlaytimeHeartbeatListener {

  private static final int HEARTBEAT_SECONDS = 30;

  private final CrossProfilesAddon addon;
  private final IdleTimer idle = new IdleTimer();
  private boolean wasAway;
  private int tickCounter;
  private int pendingSeconds;
  private volatile boolean sending;

  public PlaytimeHeartbeatListener(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onWorldEnter(WorldEnterEvent event) {
    this.idle.reset(System.currentTimeMillis());
    ServerData server = Laby.labyAPI().serverController().getCurrentServerData();
    if (this.addon.configuration().enabled().get()) {
      if (server != null && !server.isLan()) {
        this.addon.profiles().joined(server.address().getHost());
      }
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
    ClientPlayer player = Laby.labyAPI().minecraft().getClientPlayer();
    if (player == null) {
      return;
    }

    this.tickCounter++;
    if (this.tickCounter < 20) {
      return;
    }
    this.tickCounter = 0;
    if (this.standsStill(player)) {
      return;
    }
    this.pendingSeconds++;
    if (this.pendingSeconds < HEARTBEAT_SECONDS || this.sending) {
      return;
    }

    int seconds = this.pendingSeconds;
    this.pendingSeconds = 0;
    this.sending = true;
    this.addon.profiles().heartbeat(seconds, result -> {
      this.sending = false;
      if (result.birthday) {
        this.congratulate();
      }
    });
  }

  /** One message in the chat on the birthday of the player. */
  private void congratulate() {
    String today = LocalDate.now().toString();
    if (this.addon.configuration().wishedOn().get().equals(today)) {
      return;
    }
    this.addon.configuration().wishedOn().set(today);
    this.addon.saveConfiguration();
    this.addon.displayMessage(Component.text(this.addon.texts().get("profiles.commands.birthdayWish", SessionIdentity.name()), NamedTextColor.LIGHT_PURPLE)
        .clickEvent(ClickEvent.runCommand("/profile")));
  }

  private boolean standsStill(ClientPlayer player) {
    long now = System.currentTimeMillis();
    Position place = player.position();
    this.idle.update(place.getX(), place.getY(), place.getZ(), player.getRotationYaw(), player.getRotationPitch(), now);
    boolean away = this.idle.away(now);
    if (away != this.wasAway) {
      this.wasAway = away;
      this.addon.profiles().setIdle(away);
    }
    return away;
  }
}
