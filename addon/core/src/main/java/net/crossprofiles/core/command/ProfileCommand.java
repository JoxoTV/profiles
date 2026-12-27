package net.crossprofiles.core.command;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ProfilesLanguage;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Birthday;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileLinks;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.Laby;
import net.labymod.api.client.chat.command.Command;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.event.ClickEvent;
import net.labymod.api.client.component.event.HoverEvent;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextColor;
import net.labymod.api.client.network.ClientPacketListener;
import net.labymod.api.client.network.NetworkPlayerInfo;

/**
 * /profile opens your own profile and /profile &lt;name&gt; the one of somebody else. {@link ProfileAction} lists
 * everything else. /profile help explains it in the chat, and suggestions show up while typing.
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
    if (arguments.length == 0) {
      ProfileOpener.openOwn(this.addon);
      this.reply("openingSelf", NamedTextColor.GRAY);
      return true;
    }
    Festival festival = Festival.typed(arguments[0]);
    if (festival != null) {
      ProfileOpener.openFestival(this.addon, festival);
      this.reply(festival.key(), NamedTextColor.GRAY);
      return true;
    }
    ProfileAction action = ProfileAction.of(arguments[0]);
    if (action == null) {
      ProfileOpener.open(this.addon, arguments[0], arguments[0]);
      this.reply("openingOther", NamedTextColor.GRAY, arguments[0]);
      return true;
    }
    switch (action) {
      case HELP -> this.showHelp();
      case LANGUAGE -> this.setLanguage(arguments);
      case COINS -> this.setCoins(arguments);
      case RANK -> this.setRank(arguments);
      case BADGE -> this.setBadge(arguments);
      case REPORT -> this.reportPlayer(arguments);
      case BUG -> this.bug(arguments);
      case BIRTHDAY -> this.setBirthday(arguments);
      case EMOJIS -> this.openPage("emojisPage", this.website("emojis"));
      case TEAM -> this.openPage("teamPage", this.website("team"));
      case WEB -> this.openPage("webPage", ProfileLinks.website(this.text("language")));
      case DISCORD -> this.openPage("discordPage", ProfileLinks.DISCORD);
      case APPLY -> this.openPage("applyPage", this.website("apply"));
      case GITHUB -> this.openPage("githubPage", ProfileLinks.REPOSITORY);
      case TUTORIAL -> {
        ProfileOpener.openIntroduction(this.addon);
        this.reply("tutorial", NamedTextColor.GRAY);
      }
      case VERSION -> this.reply("version", NamedTextColor.GREEN, this.addon.addonInfo().getVersion());
    }
    return true;
  }

  // --- help and suggestions ---

  @Override
  public List<String> complete(String[] arguments) {
    if (!this.addon.configuration().enabled().get()) {
      return List.of();
    }
    return new CommandSuggestions(this.words(), this.festivals(), isFounder(), this.text("words.remove"), onlinePlayers(), BadgeCatalog.typedNames(this.german())).after(arguments);
  }

  /** The actions that this player may use, with their words in the current language. */
  private Map<ProfileAction, String> words() {
    Map<ProfileAction, String> words = new EnumMap<>(ProfileAction.class);
    for (ProfileAction action : ProfileAction.values()) {
      if (this.allowed(action)) {
        words.put(action, this.text("words." + action.key()));
      }
    }
    return words;
  }

  /** The festivals in the current language. */
  private List<String> festivals() {
    List<String> words = new ArrayList<>();
    for (Festival festival : Festival.values()) {
      words.add(this.text("words." + festival.key()));
    }
    return words;
  }

  private boolean allowed(ProfileAction action) {
    return action != ProfileAction.COINS || isFounder();
  }

  private static List<String> onlinePlayers() {
    Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    names.add(SessionIdentity.name());
    ClientPacketListener listener = Laby.labyAPI().minecraft().getClientPacketListener();
    if (listener != null) {
      for (NetworkPlayerInfo player : listener.getShownOnlinePlayers()) {
        // Servers fill their player list with lines that are no real players.
        if (PlayerNames.isValid(player.profile().getUsername())) {
          names.add(player.profile().getUsername());
        }
      }
    }
    return new ArrayList<>(names);
  }

  /** One line for every command. A click puts it into the chat. */
  private void showHelp() {
    this.reply("help.title", NamedTextColor.GOLD);
    this.helpLine("", "own");
    this.helpLine(" <" + this.text("words.name") + ">", "other");
    for (Map.Entry<ProfileAction, String> entry : this.words().entrySet()) {
      if (entry.getKey() != ProfileAction.HELP) {
        String name = entry.getKey() == ProfileAction.REPORT ? " <" + this.text("words.name") + ">" : "";
        this.helpLine(" " + entry.getValue() + name, entry.getKey().key());
      }
    }
    for (Festival festival : Festival.values()) {
      this.helpLine(" " + this.text("words." + festival.key()), festival.key());
    }
    if (isFounder()) {
      for (String word : List.of("rank", "badge", "bug")) {
        this.helpLine(" " + this.text("words." + word) + " <" + this.text("words.name") + ">", word + "Give");
      }
    }
  }

  private void helpLine(String command, String key) {
    int placeholder = command.indexOf('<');
    String typed = "/" + this.getPrefix() + (placeholder < 0 ? command + " " : command.substring(0, placeholder));
    this.displayMessage(Component.text("/" + this.getPrefix() + command, NamedTextColor.YELLOW)
        .append(Component.text(" - " + this.text("help." + key), NamedTextColor.GRAY))
        .clickEvent(ClickEvent.suggestCommand(key.equals("own") ? typed.trim() : typed))
        .hoverEvent(HoverEvent.showText(Component.text(this.text("help.click"), NamedTextColor.GRAY))));
  }

  // --- actions ---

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
    if (!isFounder()) {
      this.reply("coinsForbidden", NamedTextColor.RED);
      return;
    }
    int amount = arguments.length < 2 ? -1 : parseNumber(arguments[1], -1);
    if (amount < 0) {
      this.reply("coinsUsage", NamedTextColor.GRAY);
      return;
    }
    this.addon.profiles().setCoins(amount, result -> this.report(result, "coinsSet", String.valueOf(amount)));
  }

  /** The word alone shows all ranks. With a name and a rank, JoxoTV gives it to this player. */
  private void setRank(String[] arguments) {
    if (arguments.length < 2) {
      this.openPage("ranksPage", this.website("ranks"));
      return;
    }
    if (!isFounder()) {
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

  /** The word alone shows all badges. With a name and a badge, JoxoTV gives it to this player. */
  private void setBadge(String[] arguments) {
    if (arguments.length < 2) {
      this.openPage("badgesPage", this.website("badges"));
      return;
    }
    if (!isFounder()) {
      this.reply("badgeForbidden", NamedTextColor.RED);
      return;
    }
    if (arguments.length < 3) {
      this.reply("badgeUsage", NamedTextColor.GRAY);
      return;
    }
    String last = arguments[arguments.length - 1].toLowerCase(Locale.ROOT);
    boolean remove = arguments.length > 3 && (last.equals("remove") || last.equals("weg"));
    String text = remove ? "" : String.join(" ", Arrays.copyOfRange(arguments, 3, arguments.length));
    String name = BadgeCatalog.typedName(arguments[2]);
    // An emoji makes a badge with the text that follows.
    EmojiCatalog.Emoji emoji = name == null ? EmojiCatalog.typed(arguments[2]) : null;
    if (name == null && emoji == null || name != null && !text.isEmpty() || emoji != null && !remove && text.isBlank()) {
      this.reply("badgeUsage", NamedTextColor.GRAY);
      return;
    }
    String badge = name == null ? BadgeCatalog.customId(emoji, text) : BadgeCatalog.canonical(name);
    if (!remove && !BadgeCatalog.available(badge, Instant.now())) {
      this.reply("badgeExpired", NamedTextColor.RED);
      return;
    }
    String shown = name != null ? name : remove ? ":" + emoji.name() + ":" : badge.substring(BadgeCatalog.place(badge).length());
    this.addon.profiles().setBadge(arguments[1], badge, !remove,
        result -> this.report(result, remove ? "badgeRemoved" : "badgeGiven", arguments[1], shown));
  }

  /** On this day, the player wears the birthday badge. */
  private void setBirthday(String[] arguments) {
    String birthday = arguments.length < 2 ? null : Birthday.parse(arguments[1]);
    if (birthday == null) {
      this.reply("birthdayUsage", NamedTextColor.GRAY);
      return;
    }
    this.addon.profiles().setBirthday(birthday, result -> {
      if ("birthday_locked".equals(result.code)) {
        this.reply("birthdayLocked", NamedTextColor.RED);
      } else {
        this.report(result, "birthdaySet", arguments[1]);
      }
    });
  }

  /** Players are reported with a ticket on Discord, where only the team can read it. */
  private void reportPlayer(String[] arguments) {
    if (arguments.length < 2) {
      this.openPage("reportPage", ProfileLinks.DISCORD);
    } else {
      this.openPage("reportPlayer", ProfileLinks.DISCORD, arguments[1]);
    }
  }

  /**
   * Bugs are reported with a ticket on Discord. With a name, JoxoTV counts a found bug for this player instead, and the bug hunter
   * badge rises by itself. Without a number, one more bug counts.
   */
  private void bug(String[] arguments) {
    if (arguments.length < 2 || !isFounder()) {
      this.openPage("bugPage", ProfileLinks.DISCORD);
      return;
    }
    int amount = arguments.length < 3 ? 1 : parseNumber(arguments[2], 0);
    if (amount == 0) {
      this.reply("bugUsage", NamedTextColor.GRAY);
      return;
    }
    this.addon.profiles().addBugs(arguments[1], amount,
        result -> this.report(result, "bugsCounted", arguments[1], String.valueOf(result.bugs)));
  }

  /** Opens a page in the browser. The link also stays in the chat, so it can be clicked again. */
  private void openPage(String key, String address, String... values) {
    Laby.labyAPI().minecraft().chatExecutor().openUrl(address);
    this.displayMessage(Component.text(this.text(key, values) + " ", NamedTextColor.GREEN)
        .append(Component.text(address.replaceAll("^https://|[?].*$", ""), NamedTextColor.AQUA).clickEvent(ClickEvent.openUrl(address))));
  }

  /** A section of the website in the language of the player. */
  private String website(String section) {
    return ProfileLinks.website(this.text("language")) + "#" + section;
  }

  /** True if the texts of the addon are German right now. */
  private boolean german() {
    return this.text("language").equals("de");
  }

  private void report(ActionResult result, String successKey, String... values) {
    if (result.ok) {
      this.reply(successKey, NamedTextColor.GREEN, values);
    } else {
      this.reply("failed", NamedTextColor.RED);
    }
  }

  private void reply(String key, TextColor color, String... values) {
    this.displayMessage(Component.text(this.text(key, values), color));
  }

  private String text(String key, String... values) {
    return this.addon.texts().get("profiles.commands." + key, (Object[]) values);
  }

  /** Only JoxoTV can use the commands that change other players. */
  private static boolean isFounder() {
    return RankCatalog.isFounderAccount(SessionIdentity.name());
  }

  private static int parseNumber(String text, int otherwise) {
    try {
      return Integer.parseInt(text);
    } catch (NumberFormatException exception) {
      return otherwise;
    }
  }
}
