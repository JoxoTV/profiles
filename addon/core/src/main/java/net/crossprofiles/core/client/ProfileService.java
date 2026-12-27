package net.crossprofiles.core.client;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.shared.Audience;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.News;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Ranking;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.ui.ModScreen;

/**
 * Decides where profile data comes from. While the backend answers, it is the only source of truth.
 * Without it, the local store takes over, so the addon always stays usable.
 */
public final class ProfileService implements ProfileGateway {

  private static final long NEWS_MS = 600_000L;

  /** One player action that both the backend and the local store understand. */
  private interface Action {
    void run(ProfileGateway gateway, Consumer<ActionResult> callback);
  }

  private static final int MAX_CACHE_ENTRIES = 96;
  private static final long PING_PAUSE_MS = 15_000L;

  private final CrossProfilesAddon addon;
  private final HttpProfileGateway http;
  private final LocalProfileStore local;
  /** Loaded profiles by UUID and by name. Only used on the render thread. */
  private final Map<String, Profile> cache = new LinkedHashMap<>(32, 0.75F, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Profile> eldest) {
      return this.size() > MAX_CACHE_ENTRIES;
    }
  };
  private volatile boolean online;
  private volatile long lastPingAt;
  private EconomyConfig economy = new EconomyConfig();
  private boolean economyLoaded;
  private boolean friendsSent;
  private boolean toldOffline;

  private volatile List<News.Post> news;
  private volatile String newsLanguage = "";
  private volatile long newsAt;

  public ProfileService(CrossProfilesAddon addon) {
    this.addon = addon;
    this.http = new HttpProfileGateway(addon);
    this.local = new LocalProfileStore(addon.logger());
  }

  public void close() {
    this.http.close();
  }

  public ModScreen.Link moderation() {
    return this.http.moderation();
  }

  // --- backend status ---

  public boolean online() {
    return this.online;
  }

  /** Whether the player wants to be connected with the others. Without that, nothing leaves this computer. */
  private boolean wanted() {
    return Boolean.TRUE.equals(this.addon.configuration().online().get());
  }

  /** Looks for the server, logs in if that is necessary, and calls back with the outcome. */
  public void refreshStatus(Consumer<Boolean> callback) {
    if (!this.wanted()) {
      this.online = false;
      callback.accept(false);
      return;
    }
    this.http.connect(answered -> {
      this.online = answered && this.wanted();
      this.lastPingAt = System.currentTimeMillis();
      if (this.online && !this.economyLoaded) {
        this.economyLoaded = true;
        this.http.loadConfig(config -> this.economy = config);
      }
      if (this.online && this.http.takeFresh()) {
        this.move(() -> callback.accept(this.online));
      } else {
        callback.accept(this.online);
      }
    });
  }

  /** The texts of the player move to the server once. Coins and items do not, because everybody could change them in the file. */
  private void move(Runnable done) {
    Profile own = this.local.snapshot("", "");
    for (Platform platform : Platform.values()) {
      String name = own.links.get(platform.key());
      if (name != null) {
        this.http.setLink(platform, name, !own.hiddenLinks.contains(platform.key()), ignored -> {
        });
      }
    }
    if (own.birthday != null && !own.birthday.isEmpty()) {
      this.http.setBirthday(own.birthday, ignored -> {
      });
    }
    this.http.updateSelf(own.bio, own.favorite == null ? null : own.favorite.username, ignored -> done.run());
  }

  /** Turns the connection with the other players on or off, and reports whether they are connected now. */
  public void setOnline(boolean wanted, Consumer<Boolean> callback) {
    this.addon.configuration().online().set(wanted);
    this.addon.configuration().askedOnline().set(true);
    this.addon.saveConfiguration();
    if (!wanted) {
      this.online = false;
      this.http.logOut();
      this.cache.clear();
    }
    this.refreshStatus(callback);
  }

  /** Deletes everything that the server knows about the player. The profile on this computer stays. */
  public void deleteMe(Consumer<ActionResult> callback) {
    this.http.deleteMe(result -> {
      if (result.ok) {
        this.setOnline(false, ignored -> callback.accept(result));
      } else {
        callback.accept(result.unreachable ? ActionResult.failed("offline") : result);
      }
    });
  }

  /** Text limits and prices. Defaults until the backend has answered once. */
  public EconomyConfig economy() {
    return this.economy;
  }

  private boolean localAllowed() {
    return !Boolean.FALSE.equals(this.addon.configuration().offlinePreview().get());
  }

  // --- profiles ---

  /** What is known about a player right now, without waiting for the backend. An empty id stands for yourself. */
  public Profile immediateProfile(String idOrName, String displayName) {
    Profile cached = this.online ? this.cache.get(key(idOrName.isEmpty() ? ownId() : idOrName)) : null;
    if (cached != null) {
      return cached;
    }
    return this.localAllowed() ? this.local.snapshot(idOrName, displayName) : emptyProfile(idOrName, displayName);
  }

  /** Loads the newest version from the backend. Without a backend, the local profile stays on the screen. */
  public void refreshLive(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.refreshStatus(answered -> {
      if (!answered) {
        if (this.wanted() && !this.toldOffline) {
          // Once is enough until the server has been there again.
          this.toldOffline = true;
          error.accept("offline");
        }
        return;
      }
      this.load(idOrName, success, error);
    });
  }

  /** Loads a profile again while the card is open, so everything that changes shows up by itself. */
  public void reload(String idOrName, Consumer<Profile> success) {
    this.whenOnline(() -> this.load(idOrName, success, error -> this.refreshStatus(ignored -> {
    })));
  }

  /** LabyMod has a new pass for the login. */
  public void passArrived() {
    if (!this.online) {
      this.refreshStatus(ignored -> {
      });
    }
  }

  private void load(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.http.loadProfile(idOrName.isEmpty() ? ownId() : idOrName, profile -> {
      this.toldOffline = false;
      this.cache.put(key(idOrName), profile);
      this.cache.put(key(profile.uuid), profile);
      this.cache.put(key(profile.username), profile);
      this.sendFriends(profile);
      success.accept(profile);
    }, error);
  }

  /** Friends come and go, so the server gets the list again once per start of the game, if it needs it. */
  private void sendFriends(Profile profile) {
    if (!this.friendsSent && FriendList.known() && ownId().equals(profile.uuid) && Audience.of(profile.commentsFrom) == Audience.FRIENDS) {
      this.friendsSent = true;
      this.http.setPrivacy(null, FriendList.ids(), ignored -> {
      });
    }
  }

  /** The player at this computer has joined a server. */
  public void joined(String host) {
    this.local.joined(host);
  }

  public void rememberUsername(String uuid, String username) {
    this.local.rememberUsername(uuid, username);
  }

  private static String key(String idOrName) {
    return idOrName.toLowerCase(Locale.ROOT);
  }

  private static String ownId() {
    UUID uuid = SessionIdentity.uuid();
    return uuid == null ? SessionIdentity.name() : uuid.toString();
  }

  private static Profile emptyProfile(String idOrName, String displayName) {
    Profile profile = new Profile();
    profile.username = PlayerNames.PLACEHOLDER;
    for (String name : new String[] {idOrName, displayName}) {
      String clean = PlayerNames.lookupName(name);
      if (!clean.isEmpty() && !ProfileModels.looksLikeUuid(clean)) {
        profile.username = clean;
      }
    }
    UUID uuid = ProfileModels.realUuid(idOrName);
    profile.uuid = uuid == null ? null : uuid.toString();
    profile.rank = RankCatalog.defaultRank(profile.username);
    return profile;
  }

  // --- actions ---

  /** Reports playtime, which earns coins and keeps the streak. */
  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    this.local.heartbeat(seconds, callback);
    this.whenOnline(() -> this.http.heartbeat(seconds, Math.min(FriendList.count(), BadgeCatalog.FRIENDS), Math.min(this.local.servers(), BadgeCatalog.SERVERS), ignored -> {
    }));
  }

  /** Comments are for the other players, so there are none without the server. */
  public void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    this.onServer(done -> this.http.postComment(targetId, message, coinCost, negative, done), callback);
  }

  public void reply(String commentId, String message, Consumer<ActionResult> callback) {
    this.onServer(done -> this.http.reply(commentId, message, done), callback);
  }

  /** @param commentId the comment, or null for the whole profile */
  public void report(String commentId, String profileUuid, String reason, Consumer<ActionResult> callback) {
    this.onServer(done -> this.http.report(commentId, profileUuid, reason, done), callback);
  }

  public void setBlocked(String uuid, boolean blocked, Consumer<ActionResult> callback) {
    this.onServer(done -> this.http.setBlocked(uuid, blocked, done), callback);
  }

  /** The server only gets the list of friends while nobody else may write comments. */
  public void setCommentsFrom(Audience audience, Consumer<ActionResult> callback) {
    this.onServer(done -> this.http.setPrivacy(audience, audience == Audience.FRIENDS ? FriendList.ids() : null, done), callback);
  }

  /** The news. They are kept for some minutes, so opening the card again costs nothing. */
  public void loadNews(String language, Consumer<List<News.Post>> callback) {
    long now = System.currentTimeMillis();
    if (this.news != null && language.equals(this.newsLanguage) && now - this.newsAt < NEWS_MS) {
      callback.accept(this.news);
      return;
    }
    this.http.loadNews(language, posts -> {
      this.news = posts;
      this.newsLanguage = language;
      this.newsAt = now;
      callback.accept(posts);
    });
  }

  public void loadRanking(Consumer<Ranking> callback) {
    this.http.loadRanking(callback);
  }

  @Override
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.deleteComment(commentId, done), callback);
  }

  @Override
  public void editComment(String commentId, String message, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.editComment(commentId, message, done), callback);
  }

  @Override
  public void pinComment(String commentId, boolean pinned, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.pinComment(commentId, pinned, done), callback);
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    String cleanBio = bio == null ? null : BioSanitizer.clean(bio);
    String cleanFavorite = favoriteName == null ? null : PlayerNames.lookupName(favoriteName);
    this.perform((gateway, done) -> gateway.updateSelf(cleanBio, cleanFavorite, done), callback);
  }

  @Override
  public void setStatus(Presence presence, String text, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setStatus(presence, text, done), callback);
  }

  @Override
  public void setLink(Platform platform, String name, boolean shown, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setLink(platform, name, shown, done), callback);
  }

  @Override
  public void setBirthday(String birthday, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setBirthday(birthday, done), callback);
  }

  @Override
  public void claimReward(Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.claimReward(done), callback);
  }

  @Override
  public void claimTask(DailyTask task, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.claimTask(task, done), callback);
  }

  @Override
  public void progress(DailyTask task, String profile, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.progress(task, profile, done), callback);
  }

  /** The player has not moved for a while, or moves again. */
  public void setIdle(boolean idle) {
    this.local.setIdle(idle);
    this.whenOnline(() -> this.http.setStatus(idle ? Presence.AWAY : Presence.ONLINE, null, ignored -> {
    }));
  }

  /** Whether the player at this computer has already played with the addon. */
  public boolean hasPlayed() {
    return this.local.hasPlayed();
  }

  @Override
  public void extra(String action, String value, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.extra(action, value, done), callback);
  }

  @Override
  public void stroke(String targetId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.stroke(targetId, done), callback);
  }

  @Override
  public void water(String targetId, Consumer<ActionResult> callback) {
    this.together((gateway, done) -> gateway.water(targetId, done), callback);
  }

  @Override
  public void buy(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.buy(catalog, itemId, done), callback);
  }

  @Override
  public void equip(Catalog catalog, String itemId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.equip(catalog, itemId, done), callback);
  }

  @Override
  public void setWish(Present present, boolean wished, Consumer<ActionResult> callback) {
    this.together((gateway, done) -> gateway.setWish(present, wished, done), callback);
  }

  @Override
  public void give(String targetId, Present present, Consumer<ActionResult> callback) {
    this.together((gateway, done) -> gateway.give(targetId, present, done), callback);
  }

  @Override
  public void unpack(Consumer<ActionResult> callback) {
    this.together(ProfileGateway::unpack, callback);
  }

  @Override
  public void redeem(String code, Consumer<ActionResult> callback) {
    this.together((gateway, done) -> gateway.redeem(code, done), callback);
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setCoins(coins, done), callback);
  }

  @Override
  public void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setRank(targetId, rank, done), callback);
  }

  @Override
  public void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setBadge(targetId, badgeId, given, done), callback);
  }

  @Override
  public void addBugs(String targetId, int amount, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.addBugs(targetId, amount, done), callback);
  }

  /**
   * Runs an action on the backend while it is online, otherwise on the local store.
   * If the backend drops out during the action, the local store finishes it.
   */
  private void perform(Action action, Consumer<ActionResult> callback) {
    if (!this.online) {
      action.run(this.local, callback);
      this.whenOnline(() -> action.run(this.http, ignored -> {
      }));
      return;
    }
    action.run(this.http, result -> {
      if (!result.unreachable) {
        callback.accept(result);
        return;
      }
      this.online = false;
      if (this.localAllowed()) {
        action.run(this.local, callback);
      } else {
        callback.accept(ActionResult.failed("offline"));
      }
    });
  }

  /** Runs an action that makes no sense without the other players, so it needs the backend. */
  private void together(Action action, Consumer<ActionResult> callback) {
    this.onServer(done -> action.run(this.http, done), callback);
  }

  private void onServer(Consumer<Consumer<ActionResult>> action, Consumer<ActionResult> callback) {
    if (!this.online) {
      callback.accept(ActionResult.failed("offline"));
      return;
    }
    action.accept(result -> callback.accept(result.unreachable ? ActionResult.failed("offline") : result));
  }

  /** Runs the task if the backend answers. While it is offline, it is only asked again after a short pause. */
  private void whenOnline(Runnable task) {
    if (this.online) {
      task.run();
    } else if (System.currentTimeMillis() - this.lastPingAt >= PING_PAUSE_MS) {
      this.refreshStatus(answered -> {
        if (answered) {
          task.run();
        }
      });
    }
  }
}
