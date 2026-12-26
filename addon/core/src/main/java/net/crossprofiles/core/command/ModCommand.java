package net.crossprofiles.core.command;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ui.ModActivity;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;

/** /profile-mod opens the screen for moderators. The server decides who is one. */
public class ModCommand extends Command {

  private final CrossProfilesAddon addon;

  public ModCommand(CrossProfilesAddon addon) {
    super("profile-mod");
    this.addon = addon;
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    this.addon.profiles().moderation().comments("", false, 0, page -> ModActivity.open(this.addon, page),
        problem -> this.displayMessage(Component.text(this.addon.texts().get(problem), NamedTextColor.RED)));
    return true;
  }
}
