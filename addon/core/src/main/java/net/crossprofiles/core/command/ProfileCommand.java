package net.crossprofiles.core.command;

import java.time.Instant;
import java.util.Locale;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ProfilesLanguage;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;

/**
 * /profile opens your own profile and /profile &lt;name&gt; someone else's. /profile language &lt;de|en|auto&gt; switches the language.
 * The founder also gets /profile coins &lt;amount&gt;, and the account JoxoTV
 * /profile rank &lt;name&gt; &lt;rank&gt; and /profile badge &lt;name&gt; &lt;badge&gt; [remove].
 */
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
      this.reply("disabled", NamedTextColor.RED);
      return true;
    }
    String action = arguments.length == 0 ? "" : arguments[0].toLowerCase(Locale.ROOT);
    switch (action) {
      case "" -> {
        ProfileOpener.openOwn(this.addon);
        this.reply("openingSelf", NamedTextColor.GRAY);
      }
      case "language", "sprache" -> this.setLanguage(arguments);
      case "coins" -> this.setCoins(arguments);
      case "rank", "rang" -> this.setRank(arguments);
      case "badge", "abzeichen" -> this.setBadge(arguments);
      default -> {
        ProfileOpener.open(this.addon, arguments[0], arguments[0]);
        this.reply("openingOther", NamedTextColor.GRAY, arguments[0]);
      }
    }
    return true;
  }

  private void setLanguage(String[] arguments) {
    ProfilesLanguage language = arguments.length < 2 ? null : ProfilesLanguage.parse(arguments[1]);
    if (language == null) {
      this.reply("languageUsage", NamedTextColor.GRAY);
      return;
    }
    this.addon.configuration().language().set(language);
    this.addon.saveConfiguration();
    this.reply("languageSet", NamedTextColor.GREEN);
  }

  private void setCoins(String[] arguments) {
    if (!this.isFounder()) {
      this.reply("coinsForbidden", NamedTextColor.RED);
      return;
    }
    int amount = arguments.length < 2 ? -1 : parseAmount(arguments[1]);
    if (amount < 0) {
      this.reply("coinsUsage", NamedTextColor.GRAY);
      return;
    }
    this.addon.profiles().setCoins(amount, result -> this.report(result, "coinsSet", String.valueOf(amount)));
  }

  private void setRank(String[] arguments) {
    if (!RankCatalog.isFounderAccount(SessionIdentity.name())) {
      this.reply("rankForbidden", NamedTextColor.RED);
      return;
    }
    // Name and rank work in both orders. If both words are ranks, the second one counts as the rank.
    int rankAt = arguments.length < 3 || RankCatalog.isRank(arguments[2]) ? 2 : 1;
    if (arguments.length < 3 || !RankCatalog.isRank(arguments[rankAt])) {
      this.reply("rankUsage", NamedTextColor.GRAY);
      return;
    }
    String rank = arguments[rankAt].toUpperCase(Locale.ROOT);
    String player = arguments[3 - rankAt];
    this.addon.profiles().setRank(player, rank, result -> this.report(result, "rankSet", player, rank));
  }

  private void setBadge(String[] arguments) {
    if (!RankCatalog.isFounderAccount(SessionIdentity.name())) {
      this.reply("badgeForbidden", NamedTextColor.RED);
      return;
    }
    String last = arguments.length == 4 ? arguments[3].toLowerCase(Locale.ROOT) : "";
    boolean remove = last.equals("remove") || last.equals("weg");
    if (arguments.length < 3 || arguments.length == 4 && !remove || !BadgeCatalog.known(arguments[2])) {
      this.reply("badgeUsage", NamedTextColor.GRAY);
      return;
    }
    if (!remove && !BadgeCatalog.available(arguments[2], Instant.now())) {
      this.reply("badgeExpired", NamedTextColor.RED);
      return;
    }
    String badge = arguments[2].toUpperCase(Locale.ROOT);
    this.addon.profiles().setBadge(arguments[1], BadgeCatalog.canonical(badge), !remove,
        result -> this.report(result, remove ? "badgeRemoved" : "badgeGiven", arguments[1], badge));
  }

  private void report(ActionResult result, String successKey, String... values) {
    if (result.ok) {
      this.reply(successKey, NamedTextColor.GREEN, values);
    } else {
      this.reply("failed", NamedTextColor.RED);
    }
  }

  private void reply(String key, TextColor color, String... values) {
    this.displayMessage(Component.text(this.addon.texts().get("profiles.commands." + key, (Object[]) values), color));
  }

  private boolean isFounder() {
    String name = SessionIdentity.name();
    Profile own = this.addon.profiles().immediateProfile(name, name);
    return RankCatalog.isOwner(own == null ? null : own.rank, name);
  }

  private static int parseAmount(String text) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException exception) {
      return -1;
    }
  }
}
