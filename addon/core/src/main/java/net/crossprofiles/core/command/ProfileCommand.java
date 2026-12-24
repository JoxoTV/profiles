package net.crossprofiles.core.command;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.ui.ProfileOpener;
import net.crossprofiles.core.ui.RankCatalog;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;

public class ProfileCommand extends Command {

  private final CrossProfilesAddon addon;

  public ProfileCommand(CrossProfilesAddon addon) {
    super("profile", "profil");
    this.addon = addon;
    this.translationKey("profiles.commands.profile");
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    if (!this.addon.configuration().enabled().get()) {
      this.displayMessage(Component.translatable("profiles.commands.disabled", NamedTextColor.RED));
      return true;
    }

    if (arguments.length == 0) {
      ProfileOpener.openOwn(this.addon);
      this.displayMessage(Component.translatable("profiles.commands.openingSelf", NamedTextColor.GRAY));
      return true;
    }

    if ("coins".equalsIgnoreCase(arguments[0])) {
      this.setCoins(arguments);
      return true;
    }

    ProfileOpener.openNamed(this.addon, arguments[0]);
    this.displayMessage(Component.translatable(
        "profiles.commands.openingOther",
        NamedTextColor.GRAY,
        Component.text(arguments[0])
    ));
    return true;
  }

  private void setCoins(String[] arguments) {
    if (!this.canSetCoins()) {
      this.displayMessage(Component.translatable("profiles.commands.coinsForbidden", NamedTextColor.RED));
      return;
    }
    if (arguments.length < 2) {
      this.displayMessage(Component.translatable("profiles.commands.coinsUsage", NamedTextColor.GRAY));
      return;
    }
    int amount;
    try {
      amount = Integer.parseInt(arguments[1]);
    } catch (NumberFormatException exception) {
      this.displayMessage(Component.translatable("profiles.commands.coinsUsage", NamedTextColor.GRAY));
      return;
    }
    if (amount < 0) {
      this.displayMessage(Component.translatable("profiles.commands.coinsUsage", NamedTextColor.GRAY));
      return;
    }
    this.addon.profiles().setCoins(amount, result -> {
      if (result.ok) {
        this.displayMessage(Component.translatable(
            "profiles.commands.coinsSet",
            NamedTextColor.GREEN,
            Component.text(String.valueOf(amount))
        ));
      } else {
        this.displayMessage(Component.translatable("profiles.commands.coinsForbidden", NamedTextColor.RED));
      }
    });
  }

  private boolean canSetCoins() {
    String name = SessionIdentity.name();
    if (RankCatalog.isOwner(null, name)) {
      return true;
    }
    var profile = this.addon.profiles().immediateProfile(name, name);
    return profile != null && RankCatalog.isOwner(profile.rank, name);
  }
}
