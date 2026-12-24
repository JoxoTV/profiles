package net.crossprofiles.core.client;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.crossprofiles.core.ui.RankCatalog;

/**
 * Shows the local profile immediately and talks to the live backend in the background.
 */
public final class ProfileService implements ProfileGateway {

  private static final int MAX_CACHE_ENTRIES = 64;

  private final CrossProfilesAddon addon;
  private final HttpProfileGateway http;
  private final LocalPreviewStore local;
  private final Map<String, Profile> cache = new ConcurrentHashMap<>();
  private volatile boolean backendOnline;
  private volatile long lastPingAt;

  public ProfileService(CrossProfilesAddon addon) {
    this.addon = addon;
    this.http = new HttpProfileGateway(addon);
    this.local = new LocalPreviewStore(addon);
  }

  public void refreshBackendStatus(Consumer<Boolean> callback) {
    this.http.ping(online -> {
      this.backendOnline = online;
      this.lastPingAt = System.currentTimeMillis();
      if (callback != null) {
        callback.accept(online);
      }
    });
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
  }

  public void refreshLive(String idOrName, Consumer<Profile> success) {
    this.refreshLive(idOrName, success, null);
  }

  public void refreshLive(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    this.http.ping(online -> {
      this.backendOnline = online;
      this.lastPingAt = System.currentTimeMillis();
      if (!online) {
        if (error != null && !this.localFallbackEnabled()) {
          error.accept("offline");
        }
        return;
      }
      this.http.loadConfig(config -> {
      });
      this.http.loadFrames(frames -> {
      });
      this.http.loadProfile(idOrName, profile -> {
        this.persistCleanBio(profile);
        this.remember(idOrName, profile);
        if (success != null) {
          success.accept(profile);
        }
      }, message -> {
        this.addon.logger().warn("Live profile refresh failed: {}", message);
        if (error != null && !this.localFallbackEnabled()) {
          error.accept(message);
        }
      });
    });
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
  public void loadFrames(Consumer<List<FrameInfo>> callback) {
    this.local.loadFrames(callback);
  }

  @Override
  public void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    Profile immediate = this.immediateProfile(idOrName, idOrName);
    success.accept(immediate);
    this.refreshLive(idOrName, success);
  }

  @Override
  public void heartbeat(int seconds, Consumer<ActionResult> callback) {
    this.local.heartbeat(seconds, callback);
    this.syncBackend(() -> this.http.heartbeat(seconds, ignored -> {
    }));
  }

  @Override
  public void giveRep(String targetId, int amount, Consumer<ActionResult> callback) {
    this.local.giveRep(targetId, amount, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.giveRep(targetId, amount, ignored -> {
      }));
    });
  }

  @Override
  public void postComment(String targetId, String message, int coinCost, Consumer<ActionResult> callback) {
    this.postComment(targetId, message, coinCost, false, callback);
  }

  @Override
  public void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    if (this.backendOnline) {
      this.http.postComment(targetId, message, coinCost, negative, remote -> {
        if (remote != null && remote.ok) {
          this.local.postComment(targetId, message, coinCost, negative, ignored -> callback.accept(remote));
          return;
        }
        if (remote != null && remote.code != null && !remote.code.isEmpty()) {
          callback.accept(remote);
          return;
        }
        this.local.postComment(targetId, message, coinCost, negative, callback);
      });
      return;
    }
    this.local.postComment(targetId, message, coinCost, negative, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.postComment(targetId, message, coinCost, negative, ignored -> {
      }));
    });
  }

  @Override
  public void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    this.local.setRank(targetId, rank, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.setRank(targetId, rank, ignored -> {
      }));
    });
  }

  @Override
  public void deleteComment(String commentId, Consumer<ActionResult> callback) {
    this.local.deleteComment(commentId, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.deleteComment(commentId, ignored -> {
      }));
    });
  }

  @Override
  public void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    String cleanBio = bio == null ? null : BioSanitizer.clean(bio);
    String cleanFavorite = favoriteName == null ? null : PlayerNames.lookupName(favoriteName);
    this.local.updateSelf(cleanBio, cleanFavorite, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.updateSelf(cleanBio, cleanFavorite, ignored -> {
      }));
    });
  }

  @Override
  public void setCoins(int coins, Consumer<ActionResult> callback) {
    this.local.setCoins(coins, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.setCoins(coins, ignored -> {
      }));
    });
  }

  @Override
  public void buyFrame(String frameId, Consumer<ActionResult> callback) {
    this.local.buyFrame(frameId, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.buyFrame(frameId, bought -> {
        if (bought.ok) {
          this.http.equipFrame(frameId, ignored -> {
          });
        }
      }));
    });
  }

  @Override
  public void equipFrame(String frameId, Consumer<ActionResult> callback) {
    this.local.equipFrame(frameId, result -> {
      callback.accept(result);
      this.syncBackend(() -> this.http.equipFrame(frameId, ignored -> {
      }));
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
    if (now - this.lastPingAt < 15_000L && this.lastPingAt != 0L) {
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

  private void remember(String idOrName, Profile profile) {
    if (profile == null) {
      return;
    }
    if (idOrName != null) {
      this.cache.put(idOrName.toLowerCase(), profile);
    }
    if (profile.uuid != null) {
      this.cache.put(profile.uuid.toLowerCase(), profile);
    }
    if (profile.username != null) {
      this.cache.put(profile.username.toLowerCase(), profile);
    }
    this.trimCache();
  }

  private void trimCache() {
    if (this.cache.size() <= MAX_CACHE_ENTRIES) {
      return;
    }
    int extra = this.cache.size() - MAX_CACHE_ENTRIES;
    for (String key : this.cache.keySet()) {
      if (extra <= 0) {
        return;
      }
      this.cache.remove(key);
      extra--;
    }
  }

  private Profile skeleton(String idOrName, String displayName) {
    Profile profile = new Profile();
    String readable = PlayerNames.lookupName(displayName);
    if (readable.isEmpty() || ProfileModels.looksLikeUuid(readable)) {
      readable = PlayerNames.lookupName(idOrName);
    }
    if (readable.isEmpty() || ProfileModels.looksLikeUuid(readable)) {
      readable = "Player";
    }
    profile.username = readable;
    UUID uuid = ProfileModels.realUuid(idOrName);
    profile.uuid = uuid == null ? null : uuid.toString();
    profile.rank = RankCatalog.defaultRank(readable);
    return profile;
  }

  private Profile cached(String idOrName) {
    if (idOrName == null || idOrName.isEmpty()) {
      UUID self = SessionIdentity.uuid();
      if (self != null && this.cache.containsKey(self.toString().toLowerCase())) {
        return this.cache.get(self.toString().toLowerCase());
      }
      return this.cache.get(SessionIdentity.name().toLowerCase());
    }
    return this.cache.get(idOrName.toLowerCase());
  }
}
