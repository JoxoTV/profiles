package net.crossprofiles.core.command;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;

/** A short word that opens the page of a festival, in the same way as /profile with this word. */
public class FestivalCommand extends Command {

  private final CrossProfilesAddon addon;
  private final Festival festival;

  public FestivalCommand(CrossProfilesAddon addon, String word, Festival festival) {
    super(word);
    this.addon = addon;
    this.festival = festival;
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    if (!this.addon.configuration().enabled().get()) {
      return false;
    }
    ProfileOpener.openFestival(this.addon, this.festival);
    this.displayMessage(Component.text(this.addon.texts().get("profiles.commands." + this.festival.key()), NamedTextColor.GRAY));
    return true;
  }
}
