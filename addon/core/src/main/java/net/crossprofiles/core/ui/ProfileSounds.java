package net.crossprofiles.core.ui;

import java.util.List;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ui.page.PageHost;
import net.labymod.api.Laby;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.resources.sound.MinecraftSounds;

/** Sounds of the profile screen. All of them come from Minecraft, and the player can switch them off. */
final class ProfileSounds {

  /** The names changed over the years. The first one that this version of Minecraft knows is played. */
  private static final List<ResourceLocation> BOUGHT = names("entity.player.levelup", "random.levelup");
  private static final List<ResourceLocation> EQUIPPED = names("item.armor.equip_leather", "random.pop");

  private static final List<ResourceLocation> OPENED = names("block.wooden_door.open", "random.door_open");
  private static final List<ResourceLocation> COLLECTED = names("entity.experience_orb.pickup", "random.orb");
  private static final List<ResourceLocation> MAGIC = names("block.enchantment_table.use", "random.levelup");
  private static final List<ResourceLocation> ROCKET = names("entity.firework_rocket.launch", "fireworks.launch");
  private static final List<ResourceLocation> BANG = names("entity.firework_rocket.blast_far", "fireworks.blast_far");
  private static final List<ResourceLocation> WATER = names("item.bucket.empty", "game.neutral.swim");
  private static final List<ResourceLocation> PET = names("entity.chicken.egg", "random.pop");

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

  /** What happens on a page. The first name that this version of Minecraft knows is played. */
  void page(PageHost.Sound sound) {
    switch (sound) {
      case CLICK -> this.click();
      case OPEN -> this.play(OPENED, 0.6F, 1.1F);
      case REWARD -> this.play(COLLECTED, 0.7F, 1.25F);
      case MAGIC -> this.play(MAGIC, 0.5F, 1.4F);
      case ROCKET -> this.play(ROCKET, 0.22F, 1.0F);
      case BANG -> this.play(BANG, 0.28F, 1.0F);
      case WATER -> this.play(WATER, 0.5F, 1.2F);
      case PET -> this.play(PET, 0.45F, 1.5F);
    }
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
