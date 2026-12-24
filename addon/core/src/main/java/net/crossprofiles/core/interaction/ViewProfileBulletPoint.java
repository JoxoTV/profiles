package net.crossprofiles.core.interaction;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.ProfileModels;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.entity.player.Player;
import net.labymod.api.client.entity.player.interaction.BulletPoint;
import net.labymod.api.client.gui.icon.Icon;

public class ViewProfileBulletPoint implements BulletPoint {

  private final CrossProfilesAddon addon;

  public ViewProfileBulletPoint(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  @Override
  public Component getTitle() {
    return Component.translatable("profiles.interaction.viewProfile");
  }

  @Override
  public Icon getIcon() {
    // AbstractBulletPoint uses a null icon for LabyMod's plain bullet.
    // A head or custom texture showed up as a black square in the wheel.
    return null;
  }

  @Override
  public void execute(Player player) {
    String name = player.getName();
    String id = player.getUniqueId() == null ? name : player.getUniqueId().toString();
    if (name != null && ProfileModels.looksLikeUuid(name)) {
      name = null;
    }
    ProfileOpener.open(this.addon, id, name);
  }

  @Override
  public boolean isVisible(Player player) {
    return this.addon.configuration().enabled().get()
        && this.addon.configuration().showBulletPoint().get();
  }
}
