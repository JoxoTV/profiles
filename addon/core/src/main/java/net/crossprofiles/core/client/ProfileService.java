package net.crossprofiles.core.client;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.crossprofiles.core.ui.RankCatalog;

/**
 * Decides where profile data comes from. While the backend answers, it is the only source of truth.
 * Without it, the local store takes over, so the addon always stays usable.
 */
public final class ProfileService implements ProfileGateway {

  /** One player action that both the backend and the local store understand. */
  private interface Action {
    void run(ProfileGateway gateway, Consumer<ActionResult> callback);
  }

  private static final int MAX_CACHE_ENTRIES = 96;
  private static final long PING_PAUSE_MS = 15_000L;

  private final CrossProfilesAddon addon;
  private final HttpProfileGateway http;
  private final LocalPreviewStore local;
  private final Map<String, Profile> cache = new LinkedHashMap<>(32, 0.75F, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Profile> eldest) {
      return this.size() > MAX_CACHE_ENTRIES;
    }
  };
  private volatile boolean backendOnline;
  private volatile long lastPingAt;
  private volatile EconomyConfig economy = new EconomyConfig();
  private volatile boolean economyLoaded;

  public ProfileService(CrossProfilesAddon addon) {
    this.addon = addon;
    this.http = new HttpProfileGateway(addon);
    this.local = new LocalPreviewStore(addon);
  }

  public void refreshBackendStatus(Consumer<Boolean> callback) {
    this.http.ping(online -> {
      this.backendOnline = online;
      this.lastPingAt = System.currentTimeMillis();
      if (online && !this.economyLoaded) {
        this.economyLoaded = true;
        this.http.loadConfig(config -> this.economy = config);
      }
      if (callback != null) {
        callback.accept(online);
      }
    });
  }

  /** Text limits and prices. Defaults until the backend has answered once. */
  public EconomyConfig economy() {
    return this.economy;
  }

  public Profile immediateProfile(String idOrName, String displayName) {
    if (this.backendOnline) {
      Profile cached = this.cached(idOrName);
      if (cached != null) {
        return cached;
      }
    }
    if (this.localFallbackEnabled()) {
      return this.local.snapshot(idOrName, displayName);
    }
    return this.skeleton(idOrName, displayName);
  }

  public boolean localFallbackEnabled() {
    Boolean enabled = this.addon.configuration().offlinePreview().get();
    return enabled == null || enabled;
  }

  public void rememberResolvedName(String uuid, String username) {
    this.local.rememberUsername(uuid, username);
  }

  public void close() {
    this.http.close();
    synchronized (this) {
      this.cache.clear();
    }
  }

  public void refreshLive(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.refreshBackendStatus(online -> {
      if (!online) {
        this.reportWithoutFallback("offline", error);
        return;
      }
      this.http.loadProfile(idOrName, profile -> {
        this.persistCleanBio(profile);
        this.remember(idOrName, profile);
        success.accept(profile);
      }, message -> {
        this.addon.logger().warn("Live profile refresh failed: {}", message);
        this.reportWithoutFallback(message, error);
      });
    });
  }

  private void reportWithoutFallback(String message, Consumer<String> error) {
    if (!this.localFallbackEnabled()) {
      error.accept(message);
    }
  }

  @Override
  public boolean isOfflinePreview() {
    return !this.backendOnline;
  }

  @Override
  public void ping(Consumer<Boolean> callback) {
    this.refreshBackendStatus(callback);
  }

  @Override
  public void loadConfig(Consumer<EconomyConfig> callback) {
    this.local.loadConfig(callback);
    this.syncBackend(() -> this.http.loadConfig(callback));
  }

  @Override
  public void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    Profile immediate = this.immediateProfile(idOrName, idOrName);
    success.accept(immediate);
    this.refreshLive(idOrName, success, error);
  }

  @Override
  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    this.local.heartbeat(seconds, callback);
    this.syncBackend(() -> this.http.heartbeat(seconds, ignored -> {
    }));
  }

  @Override
  public void giveRep(String targetId, int amount, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.giveRep(targetId, amount, done), callback);
  }

  @Override
  public void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.postComment(targetId, message, coinCost, negative, done), callback);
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
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.deleteComment(commentId, done), callback);
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    String cleanBio = bio == null ? null : BioSanitizer.clean(bio);
    String cleanFavorite = favoriteName == null ? null : PlayerNames.lookupName(favoriteName);
    this.perform((gateway, done) -> gateway.updateSelf(cleanBio, cleanFavorite, done), callback);
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.setCoins(coins, done), callback);
  }

  @Override
  public void buyFrame(String frameId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.buyFrame(frameId, done), callback);
  }

  @Override
  public void equipFrame(String frameId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.equipFrame(frameId, done), callback);
  }

  @Override
  public void buyDecoration(String decorationId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.buyDecoration(decorationId, done), callback);
  }

  @Override
  public void equipDecoration(String decorationId, Consumer<ActionResult> callback) {
    this.perform((gateway, done) -> gateway.equipDecoration(decorationId, done), callback);
  }

  /**
   * Runs an action on the backend while it is online, otherwise on the local store.
   * If the backend drops out during the action, the local store finishes it.
   */
  private void perform(Action action, Consumer<ActionResult> callback) {
    if (!this.backendOnline) {
      action.run(this.local, callback);
      this.syncBackend(() -> action.run(this.http, ignored -> {
      }));
      return;
    }
    action.run(this.http, result -> {
      if (result.unreachable) {
        this.backendOnline = false;
        if (this.localFallbackEnabled()) {
          action.run(this.local, callback);
          return;
        }
        result.code = "offline";
      }
      callback.accept(result);
    });
  }

  public void resolveAndOpen(String idOrName, Consumer<String> openId, Consumer<String> error) {
    if (idOrName == null || idOrName.isEmpty()) {
      UUID self = SessionIdentity.uuid();
      openId.accept(self == null ? SessionIdentity.name() : self.toString());
      return;
    }
    String lookup = PlayerNames.lookupName(idOrName);
    openId.accept(lookup.isEmpty() ? idOrName : lookup);
  }

  private void syncBackend(Runnable action) {
    if (this.backendOnline) {
      action.run();
      return;
    }
    long now = System.currentTimeMillis();
    if (this.lastPingAt != 0L && now - this.lastPingAt < PING_PAUSE_MS) {
      return;
    }
    this.refreshBackendStatus(online -> {
      if (online) {
        action.run();
      }
    });
  }

  private void persistCleanBio(Profile profile) {
    if (profile == null) {
      return;
    }
    String original = profile.bio;
    profile.bio = BioSanitizer.clean(profile.bio);
    if (original == null || original.equals(profile.bio) || !this.isOwn(profile)) {
      return;
    }
    this.updateSelf(profile.bio, null, ignored -> {
    });
  }

  private boolean isOwn(Profile profile) {
    UUID self = SessionIdentity.uuid();
    if (self != null && profile.uuid != null && self.toString().equalsIgnoreCase(profile.uuid)) {
      return true;
    }
    return profile.username != null && profile.username.equalsIgnoreCase(SessionIdentity.name());
  }

  private synchronized void remember(String idOrName, Profile profile) {
    if (profile == null) {
      return;
    }
    if (idOrName != null) {
      this.cache.put(idOrName.toLowerCase(Locale.ROOT), profile);
    }
    if (profile.uuid != null) {
      this.cache.put(profile.uuid.toLowerCase(Locale.ROOT), profile);
    }
    if (profile.username != null) {
      this.cache.put(profile.username.toLowerCase(Locale.ROOT), profile);
    }
  }

  private Profile skeleton(String idOrName, String displayName) {
    Profile profile = new Profile();
    String readable = PlayerNames.lookupName(displayName);
    if (readable.isEmpty() || ProfileModels.looksLikeUuid(readable)) {
      readable = PlayerNames.lookupName(idOrName);
    }
    if (readable.isEmpty() || ProfileModels.looksLikeUuid(readable)) {
      readable = PlayerNames.PLACEHOLDER;
    }
    profile.username = readable;
    UUID uuid = ProfileModels.realUuid(idOrName);
    profile.uuid = uuid == null ? null : uuid.toString();
    profile.rank = RankCatalog.defaultRank(readable);
    return profile;
  }

  private synchronized Profile cached(String idOrName) {
    if (idOrName == null || idOrName.isEmpty()) {
      UUID self = SessionIdentity.uuid();
      if (self != null && this.cache.containsKey(self.toString().toLowerCase(Locale.ROOT))) {
        return this.cache.get(self.toString().toLowerCase(Locale.ROOT));
      }
      return this.cache.get(SessionIdentity.name().toLowerCase(Locale.ROOT));
    }
    return this.cache.get(idOrName.toLowerCase(Locale.ROOT));
  }
}
