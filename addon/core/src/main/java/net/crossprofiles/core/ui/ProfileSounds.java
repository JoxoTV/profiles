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

  private static final List<ResourceLocation> DOWN = names("block.wooden_button.click_on", "block.wood_button.click_on");
  private static final List<ResourceLocation> UP = names("block.wooden_button.click_off", "block.wood_button.click_off");

  private final CrossProfilesAddon addon;

  ProfileSounds(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  private static List<ResourceLocation> names(String newer, String older) {
    return List.of(ResourceLocation.create("minecraft", newer), ResourceLocation.create("minecraft", older));
  }

  /** A button goes down. Without the sound of a wooden button, there is the usual click of Minecraft. */
  void click() {
    if (!this.play(DOWN, 0.55F, 0.8F) && this.addon.configuration().sounds().get()) {
      Laby.labyAPI().minecraft().sounds().playButtonPress();
    }
  }

  /** The button comes up again, a little quieter and brighter. */
  void release() {
    this.play(UP, 0.35F, 0.95F);
  }

  /** Something new belongs to the player, or they only put it on. */
  void dressed(boolean bought) {
    this.play(bought ? BOUGHT : EQUIPPED, bought ? 0.6F : 0.8F, bought ? 1.3F : 1.0F);
  }

  /** False if the sounds are off, or if this version of Minecraft knows none of the names. */
  private boolean play(List<ResourceLocation> names, float volume, float pitch) {
    if (!this.addon.configuration().sounds().get()) {
      return false;
    }
    MinecraftSounds sounds = Laby.labyAPI().minecraft().sounds();
    for (ResourceLocation sound : names) {
      if (sounds.isRegistered(sound)) {
        sounds.playSound(sound, volume, pitch);
        return true;
      }
    }
    return false;
  }
}
