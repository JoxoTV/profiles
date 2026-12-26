package net.crossprofiles.core.ui;

import java.util.List;
import net.crossprofiles.core.CrossProfilesAddon;
import net.labymod.api.Laby;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.resources.sound.MinecraftSounds;

/** Sounds of the profile screen. All of them come from Minecraft, and the player can switch them off. */
final class ProfileSounds {

  /** The names changed over the years. The first one that this version of Minecraft knows is played. */
  private static final List<ResourceLocation> BOUGHT = names("entity.player.levelup", "random.levelup");
  private static final List<ResourceLocation> EQUIPPED = names("item.armor.equip_leather", "random.pop");

  private final CrossProfilesAddon addon;

  ProfileSounds(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  private static List<ResourceLocation> names(String newer, String older) {
    return List.of(ResourceLocation.create("minecraft", newer), ResourceLocation.create("minecraft", older));
  }

  void click() {
    if (this.addon.configuration().sounds().get()) {
      Laby.labyAPI().minecraft().sounds().playButtonPress();
    }
  }

  /** Something new belongs to the player, or they only put it on. */
  void dressed(boolean bought) {
    if (!this.addon.configuration().sounds().get()) {
      return;
    }
    MinecraftSounds sounds = Laby.labyAPI().minecraft().sounds();
    for (ResourceLocation sound : bought ? BOUGHT : EQUIPPED) {
      if (sounds.isRegistered(sound)) {
        sounds.playSound(sound, bought ? 0.6F : 0.8F, bought ? 1.3F : 1.0F);
        return;
      }
    }
  }
}
