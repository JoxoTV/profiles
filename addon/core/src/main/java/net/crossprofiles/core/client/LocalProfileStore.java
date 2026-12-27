package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Birthday;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentText;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyStreak;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.Milestones;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Viewer;
import net.crossprofiles.core.shared.ProfileModels.Wardrobe;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.Season;
import net.crossprofiles.core.shared.Shop;
import net.crossprofiles.core.shared.ShopItem;
import net.labymod.api.Laby;
import net.labymod.api.util.logging.Logging;

/**
 * Keeps all profiles on this computer while there is no backend. Every action works here, too.
 *
 * <p>Addon Store guideline: this class writes {@code ~/.crossprofiles/preview-store.json}, because the addon must stay
 * usable without the backend. It only stores profile data, never session identifiers or other files of the player.
 */
public final class LocalProfileStore implements ProfileGateway {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final int MAX_HEARTBEAT_SECONDS = 90;

  private final Logging logger;
  private final Path file = Path.of(System.getProperty("user.home"), ".crossprofiles", "preview-store.json");
  private final EconomyConfig economy = new EconomyConfig();
  private final Map<String, StoredPlayer> players = new HashMap<>();
  private final List<StoredComment> comments = new ArrayList<>();
  /** The player at this computer has not moved for a while. */
  private boolean idle;

  public LocalProfileStore(Logging logger) {
    this.logger = logger;
    this.load();
  }

  // --- reading ---

  /** Profile of a player. Somebody who is not stored yet gets a new one. */
  public synchronized Profile snapshot(String idOrName, String displayName) {
    StoredPlayer player = this.find(idOrName);
    if (player == null && !readable(displayName).isEmpty()) {
      player = this.find(displayName);
    }
    String name = readable(displayName).isEmpty() ? readable(idOrName) : readable(displayName);
    if (player == null) {
      String username = name.isEmpty() ? PlayerNames.PLACEHOLDER : name;
      UUID uuid = ProfileModels.realUuid(idOrName);
      player = this.create(uuid == null ? offlineUuid(username) : uuid.toString(), username);
    } else if (!name.isEmpty() && ProfileModels.looksLikeUuid(player.username)) {
      player.username = name;
      this.save();
    }
    return this.toProfile(player);
  }

  /** Replaces a placeholder with the real name once somebody found it. */
  public synchronized void rememberUsername(String uuid, String username) {
    StoredPlayer player = uuid == null ? null : this.find(uuid);
    String name = readable(username);
    if (player == null || name.isEmpty()) {
      return;
    }
    if (ProfileModels.looksLikeUuid(player.username) || PlayerNames.isPlaceholder(player.username)) {
      player.username = name;
      this.save();
    }
  }

  /** The name without decoration, or an empty text if it is missing or only a UUID. */
  private static String readable(String name) {
    String clean = PlayerNames.lookupName(name);
    return ProfileModels.looksLikeUuid(clean) ? "" : clean;
  }

  /** On how many different servers the player has been. */
  public synchronized int servers() {
    return this.self().milestones.servers.size();
  }

  // --- actions ---

  /** Runs an action and reports its outcome on the render thread. */
  private synchronized void answer(Consumer<ActionResult> callback, Supplier<ActionResult> action) {
    ActionResult result = action.get();
    if (result.ok) {
      this.save();
    }
    Laby.labyAPI().minecraft().executeOnRenderThread(() -> callback.accept(result));
  }

  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      int credited = Math.max(0, Math.min(seconds, MAX_HEARTBEAT_SECONDS));
      this.count(self, credited);
      self.playtimeSeconds += credited;
      self.uncreditedSeconds += credited;
      self.coins += self.uncreditedSeconds / this.economy.playtimeIntervalSeconds * this.economy.coinsPerInterval;
      self.uncreditedSeconds %= this.economy.playtimeIntervalSeconds;
      // Badges come by themselves, also when nobody opens the card.
      this.normalize(self);
      ActionResult result = ActionResult.done();
      result.birthday = Birthday.isToday(self.birthday, LocalDate.now());
      return result;
    });
  }

  /** Whole minutes on a server count for the tasks. */
  private void count(StoredPlayer self, int seconds) {
    int minutes = (int) ((self.playtimeSeconds + seconds) / 60L - self.playtimeSeconds / 60L);
    if (minutes > 0) {
      self.daily.add(DailyTask.PLAY, minutes);
      self.daily.add(DailyTask.MARATHON, minutes);
      self.milestones.play(minutes, LocalDateTime.now());
      self.extras.play(minutes);
    }
    self.milestones.present(LocalDateTime.now());
  }

  private int commentedProfiles(StoredPlayer author) {
    int count = 0;
    for (StoredComment comment : this.comments) {
      count += comment.isFrom(author) ? 1 : 0;
    }
    return count;
  }

  private StoredComment findComment(String id) {
    for (StoredComment comment : this.comments) {
      if (!comment.hidden && comment.id.equals(id)) {
        return comment;
      }
    }
    return null;
  }

  /** Takes a comment and its reputation away. */
  private void removeComment(StoredComment comment) {
    this.comments.remove(comment);
    StoredPlayer target = this.players.get(comment.profileUuid);
    if (target != null) {
      target.rep -= comment.repGranted;
    }
  }

  @Override
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      StoredComment comment = this.findComment(commentId);
      if (comment == null) {
        return ActionResult.failed("not_found");
      }
      if (!comment.isFrom(self) && !comment.isOn(self)) {
        return ActionResult.failed("forbidden");
      }
      if (comment.isOn(self) && comment.repGranted < 0) {
        comment.hide();
      } else {
        this.removeComment(comment);
      }
      return ActionResult.done();
    });
  }

  @Override
  public void editComment(String commentId, String message, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredComment comment = this.findComment(commentId);
      String text = CommentText.clean(message, this.economy.commentMaxLength);
      String problem = CommentText.problem(text);
      if (comment == null) {
        return ActionResult.failed("not_found");
      }
      if (!comment.isFrom(this.self())) {
        return ActionResult.failed("forbidden");
      }
      if (problem != null) {
        return ActionResult.failed(problem);
      }
      if (!text.equals(comment.message)) {
        comment.message = text;
        comment.editedAt = System.currentTimeMillis();
      }
      return ActionResult.done();
    });
  }

  @Override
  public void pinComment(String commentId, boolean pinned, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      StoredComment chosen = this.findComment(commentId);
      if (chosen == null) {
        return ActionResult.failed("not_found");
      }
      if (!chosen.isOn(self)) {
        return ActionResult.failed("forbidden");
      }
      for (StoredComment comment : this.comments) {
        if (comment.isOn(self)) {
          comment.pinned = pinned && comment == chosen;
        }
      }
      return ActionResult.done();
    });
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      if (bio != null) {
        String clean = BioSanitizer.clean(bio).trim();
        if (!clean.isEmpty() && !clean.equals(self.bio) && !clean.equals(BioSanitizer.LOCKED)) {
          self.daily.add(DailyTask.BIO, 1);
        }
        self.bio = clean.substring(0, Math.min(clean.length(), this.economy.bioMaxLength));
      }
      if (favoriteName != null) {
        this.setFavorite(self, PlayerNames.lookupName(favoriteName));
      }
      ActionResult result = ActionResult.done();
      result.profile = this.toProfile(self);
      return result;
    });
  }

  private void setFavorite(StoredPlayer self, String name) {
    self.favoriteUuid = null;
    self.favoriteName = null;
    if (PlayerNames.isNobody(name)) {
      return;
    }
    StoredPlayer known = this.find(name);
    UUID uuid = ProfileModels.realUuid(known == null ? name : known.uuid);
    self.favoriteUuid = uuid == null ? null : uuid.toString();
    if (!ProfileModels.looksLikeUuid(name)) {
      self.favoriteName = known == null || ProfileModels.looksLikeUuid(known.username) ? name : known.username;
    }
  }

  @Override
  public void setStatus(Presence presence, String text, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      if (text != null) {
        String clean = CommentText.clean(text, Presence.TEXT_LENGTH);
        if (!clean.isEmpty() && CommentText.problem(clean) != null) {
          return ActionResult.failed(CommentText.problem(clean));
        }
        self.statusText = clean;
      }
      if (presence != null) {
        self.presence = presence.key();
        this.idle = false;
      }
      return ActionResult.done();
    });
  }

  synchronized void setIdle(boolean idle) {
    this.idle = idle;
    StoredPlayer self = this.self();
    if (!idle) {
      self.presence = Presence.afterMoving(Presence.of(self.presence)).key();
      this.save();
    }
  }

  /** The player has joined a server. */
  synchronized void joined(String host) {
    this.self().milestones.join(host);
  }

  synchronized boolean hasPlayed() {
    return this.self().playtimeSeconds > 0L;
  }

  @Override
  public void setLink(Platform platform, String name, boolean shown, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      String clean = Platform.clean(name);
      String problem = Platform.problem(clean);
      if (problem != null) {
        return ActionResult.failed(problem);
      }
      this.self().hiddenLinks.remove(platform.key());
      if (clean.isEmpty()) {
        this.self().links.remove(platform.key());
      } else {
        this.self().links.put(platform.key(), clean);
        if (!shown) {
          this.self().hiddenLinks.add(platform.key());
        }
      }
      return ActionResult.done();
    });
  }

  @Override
  public void setBirthday(String birthday, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      LocalDate today = LocalDate.now();
      if (!Birthday.canChange(self.birthdayChangedOn, today)) {
        return ActionResult.failed("birthday_locked");
      }
      self.birthday = birthday;
      self.birthdayChangedOn = today.toString();
      return ActionResult.done();
    });
  }

  @Override
  public void claimReward(Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      return pay(self, self.daily.claimReward(self.streak));
    });
  }

  @Override
  public void claimTask(DailyTask task, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      int coins = self.daily.claim(task);
      if (coins > 0) {
        self.milestones.finish(LocalDate.parse(self.daily.day), self.daily.paid.size() >= DailyTask.PER_DAY);
        self.extras.finishTask();
      }
      return pay(self, coins);
    });
  }

  private static ActionResult pay(StoredPlayer self, int coins) {
    if (coins <= 0) {
      return ActionResult.failed("nothing_to_claim");
    }
    self.coins += coins;
    ActionResult result = ActionResult.done();
    result.earned = coins;
    return result;
  }

  @Override
  public void progress(DailyTask task, String profile, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      Daily daily = this.self().daily;
      if (task == DailyTask.VISIT) {
        daily.visit(profile);
        this.self().milestones.visit(profile);
      } else if (task == DailyTask.TRY_ON) {
        daily.add(task, 1);
      }
      return ActionResult.done();
    });
  }

  @Override
  public void extra(String action, String value, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      Extras.Turn turn = new Extras.Turn(LocalDate.now(), System.currentTimeMillis(), self.coins, RankCatalog.isFounderAccount(self.username));
      return this.extraResult(self, self.extras.act(action, value, turn));
    });
  }

  private ActionResult extraResult(StoredPlayer self, Extras.Result outcome) {
    if (!outcome.ok()) {
      return ActionResult.failed(outcome.error());
    }
    self.coins += outcome.coins();
    this.normalize(self);
    ActionResult result = ActionResult.done();
    result.earned = Math.max(0, outcome.coins());
    result.extras = self.extras;
    result.coins = self.coins;
    return result;
  }

  @Override
  public void stroke(String targetId, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      StoredPlayer owner = this.findOrCreate(targetId);
      return this.extraResult(self, self.extras.stroke(owner.extras, owner.uuid, LocalDate.now()));
    });
  }

  @Override
  public void water(String targetId, Consumer<ActionResult> callback) {
    this.answer(callback, () -> ActionResult.failed("offline"));
  }

  @Override
  public void buy(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      ShopItem item = catalog.find(itemId);
      if (item != null && !Season.open(item.season(), LocalDate.now(), this.economy.seasons)) {
        return ActionResult.failed("season_over");
      }
      return wear(self, catalog, Shop.buy(catalog, self.owned(catalog), self.coins, itemId));
    });
  }

  @Override
  public void equip(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      return wear(self, catalog, Shop.equip(catalog, self.owned(catalog), self.coins, itemId));
    });
  }

  private static ActionResult wear(StoredPlayer self, Catalog catalog, Shop.Outcome outcome) {
    if (!outcome.ok()) {
      return ActionResult.failed(outcome.error());
    }
    self.coins = outcome.coins();
    if (outcome.owned().size() > catalog.cleanOwned(self.owned(catalog)).size()) {
      self.extras.firstItem(new Present(catalog, catalog.find(outcome.equipped())).key(), System.currentTimeMillis());
    }
    self.own(catalog, outcome.owned());
    self.equip(catalog, outcome.equipped());
    return ActionResult.done();
  }

  // Wishes, presents, and codes need the other players. The local store never gets them.

  @Override
  public void setWish(Present present, boolean wished, Consumer<ActionResult> callback) {
    this.answer(callback, () -> ActionResult.failed("offline"));
  }

  @Override
  public void give(String targetId, Present present, Consumer<ActionResult> callback) {
    this.answer(callback, () -> ActionResult.failed("offline"));
  }

  @Override
  public void unpack(Consumer<ActionResult> callback) {
    this.answer(callback, () -> ActionResult.failed("offline"));
  }

  @Override
  public void redeem(String code, Consumer<ActionResult> callback) {
    this.answer(callback, () -> ActionResult.failed("offline"));
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      StoredPlayer self = this.self();
      if (!RankCatalog.isFounderAccount(self.username)) {
        return ActionResult.failed("forbidden");
      }
      if (coins < 0) {
        return ActionResult.failed("invalid_coins");
      }
      self.coins = coins;
      return ActionResult.done();
    });
  }

  @Override
  public void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      if (!RankCatalog.isFounderAccount(this.self().username)) {
        return ActionResult.failed("forbidden");
      }
      if (!RankCatalog.isRank(rank)) {
        return ActionResult.failed("invalid_rank");
      }
      StoredPlayer target = this.findOrCreate(targetId);
      target.rank = RankCatalog.canonical(rank, target.username);
      return ActionResult.done();
    });
  }

  @Override
  public void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      String badge = BadgeCatalog.canonical(badgeId);
      if (!RankCatalog.isFounderAccount(this.self().username)) {
        return ActionResult.failed("forbidden");
      }
      if (badge == null) {
        return ActionResult.failed("unknown_badge");
      }
      if (given && !BadgeCatalog.available(badge, Instant.now())) {
        return ActionResult.failed("badge_expired");
      }
      StoredPlayer target = this.findOrCreate(targetId);
      String place = BadgeCatalog.place(badge);
      target.badges.removeIf(other -> BadgeCatalog.place(other).equals(place));
      target.takenBadges.remove(place);
      if (given) {
        target.badges.add(badge);
      } else {
        target.takenBadges.add(place);
      }
      return ActionResult.done();
    });
  }

  @Override
  public void addBugs(String targetId, int amount, Consumer<ActionResult> callback) {
    this.answer(callback, () -> {
      if (!RankCatalog.isFounderAccount(this.self().username)) {
        return ActionResult.failed("forbidden");
      }
      StoredPlayer target = this.findOrCreate(targetId);
      target.bugs = Math.max(0, target.bugs + amount);
      this.normalize(target);
      ActionResult result = ActionResult.done();
      result.bugs = target.bugs;
      return result;
    });
  }

  // --- players ---

  private StoredPlayer self() {
    String name = SessionIdentity.name();
    String id = ownId();
    StoredPlayer player = this.players.get(id);
    if (player == null) {
      player = this.create(id, name);
    }
    player.username = name;
    this.normalize(player);
    LocalDate today = LocalDate.now(ZoneOffset.UTC);
    player.daily.begin(today);
    if (!today.toString().equals(player.lastActiveDate)) {
      player.streak = DailyStreak.next(player.streak, player.lastActiveDate, today);
      player.lastActiveDate = today.toString();
      this.save();
    }
    return player;
  }

  /** Looks for a UUID or a name. An empty text stands for yourself. */
  private StoredPlayer find(String idOrName) {
    String wanted = PlayerNames.lookupName(idOrName);
    if (wanted.isEmpty() || wanted.equalsIgnoreCase(SessionIdentity.name())
        || wanted.equalsIgnoreCase(Objects.toString(SessionIdentity.uuid(), null))) {
      return this.self();
    }
    StoredPlayer byUuid = this.players.get(wanted.toLowerCase(Locale.ROOT));
    if (byUuid != null) {
      return byUuid;
    }
    for (StoredPlayer player : this.players.values()) {
      if (player.username.equalsIgnoreCase(wanted)) {
        return player;
      }
    }
    return null;
  }

  private StoredPlayer findOrCreate(String idOrName) {
    StoredPlayer player = this.find(idOrName);
    String name = PlayerNames.lookupName(idOrName);
    return player == null ? this.create(offlineUuid(name), name) : player;
  }

  private StoredPlayer create(String uuid, String username) {
    StoredPlayer player = new StoredPlayer();
    player.uuid = uuid.toLowerCase(Locale.ROOT);
    player.username = username;
    player.coins = this.economy.startingCoins;
    this.normalize(player);
    this.players.put(player.uuid, player);
    this.save();
    return player;
  }

  /** Repairs values from older versions and gives everybody what belongs to them. */
  private void normalize(StoredPlayer player) {
    player.bio = BioSanitizer.clean(player.bio);
    player.daily = player.daily == null ? new Daily() : player.daily;
    player.milestones = player.milestones == null ? new Milestones() : player.milestones;
    player.links = player.links == null ? new HashMap<>() : player.links;
    player.hiddenLinks = player.hiddenLinks == null ? new ArrayList<>() : player.hiddenLinks;
    player.statusText = player.statusText == null ? "" : player.statusText;
    player.rank = RankCatalog.canonical(player.rank, player.username);
    boolean fresh = player.extras == null && player.playtimeSeconds == 0L;
    player.extras = Extras.clean(player.extras);
    player.extras.live(System.currentTimeMillis(), LocalDate.now());
    for (String gift : player.extras.gifts()) {
      if (!player.ownedDecorations.contains(gift)) {
        player.ownedDecorations.add(gift);
      }
    }
    player.copyFrom(player, player.username);
    player.extras.wears(player.equipped(Catalog.FRAMES), player.equipped(Catalog.DECORATIONS), LocalDate.now(), fresh);
    player.badges = player.badges == null ? new ArrayList<>() : player.badges;
    player.takenBadges = player.takenBadges == null ? new ArrayList<>() : player.takenBadges;
    player.badges.replaceAll(BadgeCatalog::current);
    player.takenBadges.replaceAll(BadgeCatalog::current);
    boolean own = player.uuid.equals(ownId());
    if (!own && player.playtimeSeconds == 0L) {
      // Older versions gave a streak to everybody whose profile was opened once.
      player.streak = 0;
    }
    if (!player.ogChecked) {
      // Older versions gave OG to everybody whose profile was opened once.
      player.ogChecked = true;
      if (!own) {
        player.badges.remove(BadgeCatalog.OG);
      }
    }
    if (BadgeCatalog.earnsOg(own, player.badges, player.takenBadges, Instant.now())) {
      player.badges.add(BadgeCatalog.OG);
    }
    for (String badge : BadgeCatalog.earned(this.goals(player, own))) {
      if (!player.badges.contains(badge) && !player.takenBadges.contains(badge)) {
        player.badges.add(badge);
        player.extras.earnBadge();
      }
    }
    if (own) {
      player.extras.moment("opened", true, player.firstSeenAt);
      player.extras.remember(System.currentTimeMillis(), player.coins);
    }
    // Every badge remembers the day on which it showed up for the first time.
    List<String> shown = player.shownBadges();
    player.badgeDates = player.badgeDates == null ? new HashMap<>() : player.badgeDates;
    player.badgeDates.keySet().retainAll(shown);
    for (String badge : shown) {
      player.badgeDates.putIfAbsent(badge, System.currentTimeMillis());
    }
  }

  /** What a player has reached. Only the player at this computer has friends, nights, and a first day here. */
  private BadgeCatalog.Goals goals(StoredPlayer player, boolean own) {
    BadgeCatalog.Goals goals = new BadgeCatalog.Goals();
    goals.commentedProfiles = this.commentedProfiles(player);
    goals.streak = player.streak;
    goals.rep = player.rep;
    goals.add(player.extras, LocalDate.now());
    if (!own) {
      return goals;
    }
    long now = System.currentTimeMillis();
    if (player.firstSeenAt == 0L) {
      // Older versions did not store the first day. The oldest badge comes closest to it.
      player.firstSeenAt = now;
      for (long date : player.badgeDates == null ? List.<Long>of() : player.badgeDates.values()) {
        player.firstSeenAt = Math.min(player.firstSeenAt, date);
      }
    }
    goals.collected = true;
    for (Catalog catalog : Catalog.values()) {
      goals.collected &= catalog.complete(player.owned(catalog));
    }
    goals.days = (now - player.firstSeenAt) / 86_400_000L;
    goals.celebrated = Birthday.celebrated(player.birthday, player.birthdayChangedOn, LocalDate.now());
    goals.friends = FriendList.count();
    goals.hours = player.playtimeSeconds / 3600L;
    goals.coins = player.coins;
    goals.done = player.milestones;
    return goals;
  }

  private static String ownId() {
    UUID uuid = SessionIdentity.uuid();
    return uuid == null ? offlineUuid(SessionIdentity.name()) : uuid.toString();
  }

  private static String offlineUuid(String name) {
    String seed = "OfflinePlayer:" + name.toLowerCase(Locale.ROOT);
    return UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8)).toString();
  }

  // --- conversion ---

  private Profile toProfile(StoredPlayer player) {
    StoredPlayer self = this.self();
    this.normalize(player);
    Profile profile = new Profile();
    profile.uuid = player.uuid;
    profile.username = player.username;
    profile.bio = BioSanitizer.clean(player.bio);
    boolean named = !readable(player.favoriteName).isEmpty();
    if (named || player.favoriteUuid != null) {
      profile.favorite.uuid = player.favoriteUuid;
      profile.favorite.username = named ? player.favoriteName : "";
    }
    profile.links.putAll(player.links);
    if (player != self) {
      profile.links.keySet().removeAll(player.hiddenLinks);
    }
    profile.statusText = player.statusText;
    if (player == self) {
      // Without a server, nobody knows whether the others are there.
      profile.status = Presence.shown(Presence.of(self.presence), this.idle).key();
      profile.daily = self.daily;
      profile.birthday = self.birthday;
      profile.hiddenLinks.addAll(self.hiddenLinks);
    }
    profile.coins = player == self ? self.coins : null;
    profile.rep = player.rep;
    profile.streak = player.streak;
    profile.rank = RankCatalog.canonical(player.rank, player.username);
    profile.copyFrom(player, player.username);
    profile.badges = player.shownBadges();
    profile.badgeDates.putAll(player.badgeDates);
    profile.bugs = player.bugs;
    profile.playtimeSeconds = player.playtimeSeconds;
    for (StoredComment comment : this.comments) {
      if (comment.isOn(player) && !comment.hidden) {
        profile.comments.add(comment.toComment());
      }
    }
    profile.commentCount = profile.comments.size();
    profile.extras = player == self ? player.extras : player.extras.visible();
    profile.viewer = new Viewer();
    profile.viewer.uuid = self.uuid;
    profile.viewer.username = self.username;
    profile.viewer.coins = self.coins;
    profile.viewer.rank = RankCatalog.canonical(self.rank, self.username);
    profile.viewer.copyFrom(self, self.username);
    profile.viewer.company = self.extras == null ? null : self.extras.company();
    return profile;
  }

  // --- file ---

  private void load() {
    if (!Files.exists(this.file)) {
      return;
    }
    try {
      StoreFile stored = GSON.fromJson(Files.readString(this.file), StoreFile.class);
      if (stored == null) {
        return;
      }
      this.comments.addAll(stored.comments);
      for (StoredPlayer player : stored.players) {
        this.normalize(player);
        if (!stored.forestGiftRemoved && player.hasOldGift()) {
          player.copyFrom(new Wardrobe(), player.username);
        }
        this.players.put(player.uuid, player);
      }
      for (StoredComment comment : stored.comments) {
        comment.message = CommentText.clean(comment.message, this.economy.commentMaxLength);
        // Insults from before the filter disappear.
        if (!comment.hidden && CommentText.problem(comment.message) != null) {
          this.removeComment(comment);
        }
      }
    } catch (IOException | RuntimeException exception) {
      // A broken file must not keep the game from starting.
      this.logger.warn("Could not load the local profiles: {}", exception.getMessage());
    }
  }

  private void save() {
    StoreFile stored = new StoreFile();
    stored.players.addAll(this.players.values());
    stored.comments.addAll(this.comments);
    stored.forestGiftRemoved = true;
    Path temporary = this.file.resolveSibling("preview-store.json.tmp");
    try {
      Files.createDirectories(this.file.getParent());
      Files.writeString(temporary, GSON.toJson(stored));
      Files.move(temporary, this.file, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException exception) {
      this.logger.warn("Could not save the local profiles: {}", exception.getMessage());
    }
  }

  private static final class StoreFile {
    private final List<StoredPlayer> players = new ArrayList<>();
    private final List<StoredComment> comments = new ArrayList<>();
    private boolean forestGiftRemoved;
  }

  private static final class StoredPlayer extends Wardrobe {
    private String uuid;
    private String username;
    private String bio = "";
    private String favoriteUuid;
    private String favoriteName;
    private int coins;
    private int rep;
    private int streak;
    private String rank;
    private String lastActiveDate;
    private List<String> badges = new ArrayList<>();
    private List<String> takenBadges = new ArrayList<>();
    private boolean ogChecked;
    private Map<String, Long> badgeDates = new HashMap<>();
    private int bugs;
    private String presence = Presence.ONLINE.key();
    private String statusText = "";
    private Map<String, String> links = new HashMap<>();
    private List<String> hiddenLinks = new ArrayList<>();
    private Daily daily = new Daily();
    private String birthday;
    private String birthdayChangedOn;
    private Milestones milestones = new Milestones();
    private long firstSeenAt;
    private Extras extras;
    private long playtimeSeconds;
    private int uncreditedSeconds;

    private List<String> shownBadges() {
      return BadgeCatalog.shown(this.badges, this.username, this.rank, this.bugs);
    }

    /** Early versions gave everybody the forest frame. Somebody who never played cannot have bought it. */
    private boolean hasOldGift() {
      return this.playtimeSeconds == 0L && this.ownedFrames.equals(List.of(Catalog.FRAMES.freeId(), "mossy_forest"));
    }
  }

  private static final class StoredComment {
    private String id;
    private String profileUuid;
    private String authorUuid;
    private String authorName;
    private String message;
    private long createdAt;
    private int coinCost;
    private int repGranted;
    private long editedAt;
    private boolean pinned;
    /** The owner of the profile has deleted this bad comment. Nobody sees it, but its reputation stays. */
    private boolean hidden;

    private void hide() {
      this.hidden = true;
      this.pinned = false;
      this.message = "";
    }

    private boolean isFrom(StoredPlayer player) {
      return player.uuid.equalsIgnoreCase(this.authorUuid);
    }

    private boolean isOn(StoredPlayer player) {
      return player.uuid.equalsIgnoreCase(this.profileUuid);
    }

    private Comment toComment() {
      Comment comment = new Comment();
      comment.id = this.id;
      comment.authorUuid = this.authorUuid;
      comment.authorName = this.authorName;
      comment.message = this.message;
      comment.createdAt = this.createdAt;
      // Comments from early versions have no price.
      comment.coinCost = this.coinCost <= 0 ? 5 : this.coinCost;
      comment.repGranted = this.repGranted == 0 ? 1 : this.repGranted;
      comment.editedAt = this.editedAt;
      comment.pinned = this.pinned;
      return comment;
    }
  }
}
