package net.crossprofiles.core.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.Comment;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.FavoritePerson;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.crossprofiles.core.client.ProfileModels.Viewer;
import net.crossprofiles.core.ui.BadgeCatalog;
import net.crossprofiles.core.ui.DecorationCatalog;
import net.crossprofiles.core.ui.FrameCatalog;
import net.crossprofiles.core.ui.FrameShop;
import net.crossprofiles.core.ui.RankCatalog;
import net.labymod.api.Laby;

/**
 * Local JSON/in-memory preview store used when the central backend is unreachable.
 * Every profile action works here so the addon can be tested immediately after dropping in the jar.
 *
 * <p>Addon Store guideline: this class writes {@code ~/.crossprofiles/preview-store.json}
 * because the addon must stay usable without the central backend. Only Profiles
 * preview data is stored, never session identifiers or unrelated player files.
 */
public final class LocalPreviewStore implements ProfileGateway {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private final CrossProfilesAddon addon;
  private final Path storeFile;
  private final EconomyConfig config = new EconomyConfig();
  private final Map<String, StoredPlayer> players = new HashMap<>();
  private final List<StoredComment> comments = new ArrayList<>();

  public LocalPreviewStore(CrossProfilesAddon addon) {
    this.addon = addon;
    this.storeFile = Path.of(System.getProperty("user.home"), ".crossprofiles", "preview-store.json");
    this.load();
  }

  @Override
  public boolean isOfflinePreview() {
    return true;
  }

  @Override
  public void ping(Consumer<Boolean> callback) {
    this.onRender(() -> callback.accept(true));
  }

  @Override
  public void loadConfig(Consumer<EconomyConfig> callback) {
    this.onRender(() -> callback.accept(this.config));
  }

  public synchronized Profile snapshot(String idOrName, String displayName) {
    StoredPlayer player = this.resolve(idOrName, false);
    if (player == null && displayName != null && !displayName.isEmpty() && !ProfileModels.looksLikeUuid(displayName)) {
      player = this.resolve(displayName, false);
    }
    String readable = this.readableName(displayName, idOrName);
    if (player == null) {
      UUID real = ProfileModels.realUuid(idOrName);
      String uuid = real == null ? this.offlineUuid(readable.isEmpty() ? "player" : readable) : real.toString();
      player = this.createPlayer(uuid, readable.isEmpty() ? "Player" : readable);
    } else if (!readable.isEmpty() && ProfileModels.looksLikeUuid(player.username)) {
      player.username = readable;
      this.save();
    }
    return this.toProfile(player);
  }

  private String readableName(String displayName, String idOrName) {
    String display = PlayerNames.lookupName(displayName);
    if (!display.isEmpty() && !ProfileModels.looksLikeUuid(display)) {
      return display;
    }
    String lookup = PlayerNames.lookupName(idOrName);
    if (!lookup.isEmpty() && !ProfileModels.looksLikeUuid(lookup)) {
      return lookup;
    }
    return "";
  }

  @Override
  public synchronized void loadProfile(String idOrName, Consumer<Profile> success, Consumer<String> error) {
    StoredPlayer player = this.resolve(idOrName, true);
    if (player == null) {
      this.onRender(() -> error.accept("not_found"));
      return;
    }
    Profile profile = this.toProfile(player);
    this.onRender(() -> success.accept(profile));
  }

  @Override
  public synchronized void heartbeat(int seconds, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    int credited = Math.max(0, Math.min(seconds, 90));
    self.playtimeSeconds += credited;
    self.uncreditedSeconds += credited;
    this.updateStreak(self);
    int awarded = 0;
    while (self.uncreditedSeconds >= this.config.playtimeIntervalSeconds) {
      self.uncreditedSeconds -= this.config.playtimeIntervalSeconds;
      awarded += this.config.coinsPerInterval;
    }
    self.coins += awarded;
    this.save();
    ActionResult result = this.ok();
    result.coins = self.coins;
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void giveRep(String targetId, int amount, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    StoredPlayer target = this.resolve(targetId, true);
    ActionResult result = new ActionResult();
    if (target == null) {
      result.ok = false;
      result.error = "not_found";
    } else if (self.uuid.equals(target.uuid)) {
      result.ok = false;
      result.code = "self_rep";
      result.error = "self_rep";
    } else {
      int cost = amount * this.config.repCoinsPerPoint;
      if (self.coins < cost) {
        result.ok = false;
        result.code = "insufficient_coins";
        result.error = "insufficient_coins";
      } else {
        self.coins -= cost;
        target.rep += amount;
        this.save();
        result.ok = true;
        result.coins = self.coins;
        result.targetRep = target.rep;
      }
    }
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void postComment(String targetId, String message, int coinCost, boolean negative, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    StoredPlayer target = this.resolve(targetId, true);
    ActionResult result = new ActionResult();
    String clean = message == null ? "" : message.trim();
    int cost = coinCost <= 0 ? this.config.commentCost : coinCost;
    if (target == null) {
      result.ok = false;
      result.error = "not_found";
    } else if (self.uuid != null && self.uuid.equalsIgnoreCase(target.uuid)) {
      result.ok = false;
      result.code = "self_comment";
      result.error = "self_comment";
    } else if (clean.isEmpty()) {
      result.ok = false;
      result.error = "empty_comment";
    } else if (!CommentEconomy.validTier(cost)) {
      result.ok = false;
      result.code = "invalid_coin_cost";
      result.error = "invalid_coin_cost";
    } else if (this.hasCommentFrom(self.uuid, target.uuid)) {
      result.ok = false;
      result.code = "already_commented";
      result.error = "already_commented";
    } else if (self.coins < cost) {
      result.ok = false;
      result.code = "insufficient_coins";
      result.error = "insufficient_coins";
    } else {
      if (clean.length() > this.config.commentMaxLength) {
        clean = clean.substring(0, this.config.commentMaxLength);
      }
      int repGranted = CommentEconomy.repDelta(cost, negative);
      self.coins -= cost;
      target.rep += repGranted;
      StoredComment comment = new StoredComment();
      comment.id = UUID.randomUUID().toString();
      comment.profileUuid = target.uuid;
      comment.authorUuid = self.uuid;
      comment.authorName = self.username;
      comment.message = clean;
      comment.createdAt = System.currentTimeMillis();
      comment.coinCost = cost;
      comment.repGranted = repGranted;
      this.comments.add(0, comment);
      this.save();
      result.ok = true;
      result.coins = self.coins;
      result.targetRep = target.rep;
      result.comment = this.toComment(comment);
    }
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void setRank(String targetId, String rank, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    StoredPlayer target = this.resolve(targetId, true);
    ActionResult result = new ActionResult();
    if (!RankCatalog.isFounderAccount(self.username)) {
      result.ok = false;
      result.code = "forbidden";
      result.error = "forbidden";
    } else if (!RankCatalog.isRank(rank)) {
      result.ok = false;
      result.code = "invalid_rank";
      result.error = "invalid_rank";
    } else if (target == null) {
      result.ok = false;
      result.error = "not_found";
    } else {
      target.rank = RankCatalog.canonical(rank, target.username);
      this.save();
      result.ok = true;
    }
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void setBadge(String targetId, String badgeId, boolean given, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    StoredPlayer target = this.resolve(targetId, true);
    String badge = BadgeCatalog.canonical(badgeId);
    ActionResult result = new ActionResult();
    if (!RankCatalog.isFounderAccount(self.username)) {
      result.code = "forbidden";
    } else if (badge == null) {
      result.code = "unknown_badge";
    } else if (given && !BadgeCatalog.available(badge, Instant.now())) {
      result.code = "badge_expired";
    } else if (target == null) {
      result.code = "not_found";
    } else {
      target.badges.remove(badge);
      target.takenBadges.remove(badge);
      (given ? target.badges : target.takenBadges).add(badge);
      this.save();
      result.ok = true;
    }
    result.error = result.code;
    this.onRender(() -> callback.accept(result));
  }

  private boolean hasCommentFrom(String authorUuid, String profileUuid) {
    if (authorUuid == null || profileUuid == null) {
      return false;
    }
    for (StoredComment comment : this.comments) {
      if (comment.authorUuid != null
          && comment.profileUuid != null
          && comment.authorUuid.equalsIgnoreCase(authorUuid)
          && comment.profileUuid.equalsIgnoreCase(profileUuid)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public synchronized void deleteComment(String commentId, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    ActionResult result = new ActionResult();
    StoredComment found = null;
    for (StoredComment comment : this.comments) {
      if (comment.id.equals(commentId)) {
        found = comment;
        break;
      }
    }
    if (found == null) {
      result.ok = false;
      result.error = "not_found";
    } else if (!found.authorUuid.equals(self.uuid) && !found.profileUuid.equals(self.uuid)) {
      result.ok = false;
      result.error = "forbidden";
    } else {
      this.comments.remove(found);
      StoredPlayer target = this.players.get(found.profileUuid);
      if (target != null) {
        target.rep -= found.repGranted;
      }
      this.save();
      result.ok = true;
    }
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void updateSelf(String bio, String favoriteName, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    if (bio != null) {
      String clean = BioSanitizer.clean(bio).trim();
      if (clean.length() > this.config.bioMaxLength) {
        clean = clean.substring(0, this.config.bioMaxLength);
      }
      self.bio = clean;
    }
    if (favoriteName != null) {
      String name = PlayerNames.lookupName(favoriteName);
      if (name.isEmpty() || name.equalsIgnoreCase("nobody")) {
        self.favoriteUuid = null;
        self.favoriteName = null;
      } else {
        if (ProfileModels.looksLikeUuid(name)) {
          UUID typedUuid = ProfileModels.realUuid(name);
          self.favoriteUuid = typedUuid == null ? null : typedUuid.toString();
          self.favoriteName = null;
        } else {
          StoredPlayer favorite = this.resolve(name, false);
          UUID favoriteUuid = favorite == null ? null : ProfileModels.realUuid(favorite.uuid);
          self.favoriteUuid = favoriteUuid == null ? null : favoriteUuid.toString();
          String storedName = favorite == null ? name : favorite.username;
          self.favoriteName = ProfileModels.looksLikeUuid(storedName) ? name : storedName;
        }
      }
    }
    this.save();
    ActionResult result = this.ok();
    result.profile = this.toProfile(self);
    this.onRender(() -> callback.accept(result));
  }

  @Override
  public synchronized void setCoins(int coins, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    ActionResult result = new ActionResult();
    if (!this.canSetCoins(self)) {
      result.ok = false;
      result.code = "forbidden";
      result.error = "forbidden";
    } else if (coins < 0) {
      result.ok = false;
      result.code = "invalid_coins";
      result.error = "invalid_coins";
    } else {
      self.coins = coins;
      this.save();
      result.ok = true;
      result.coins = self.coins;
      result.profile = this.toProfile(self);
    }
    this.onRender(() -> callback.accept(result));
  }

  private boolean canSetCoins(StoredPlayer player) {
    return RankCatalog.isOwner(player.rank, player.username);
  }

  @Override
  public synchronized void buyFrame(String frameId, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    this.trade(FrameShop.buy(self.ownedFrames, self.coins, frameId), callback, outcome -> {
      self.coins = outcome.coins;
      self.ownedFrames = outcome.owned;
      self.equippedFrame = outcome.equipped;
    });
  }

  @Override
  public synchronized void equipFrame(String frameId, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    this.trade(FrameShop.equip(self.ownedFrames, frameId), callback, outcome -> self.equippedFrame = outcome.equipped);
  }

  @Override
  public synchronized void buyDecoration(String decorationId, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    this.trade(FrameShop.buyDecoration(self.ownedDecorations, self.coins, decorationId), callback, outcome -> {
      self.coins = outcome.coins;
      self.ownedDecorations = outcome.owned;
      self.equippedDecoration = outcome.equipped;
    });
  }

  @Override
  public synchronized void equipDecoration(String decorationId, Consumer<ActionResult> callback) {
    StoredPlayer self = this.self();
    this.trade(FrameShop.equipDecoration(self.ownedDecorations, decorationId), callback, outcome -> self.equippedDecoration = outcome.equipped);
  }

  /** Saves a successful purchase or change, and reports the outcome either way. */
  private void trade(FrameShop.Outcome outcome, Consumer<ActionResult> callback, Consumer<FrameShop.Outcome> apply) {
    ActionResult result = new ActionResult();
    result.ok = outcome.ok;
    result.error = outcome.error;
    result.code = outcome.error;
    if (outcome.ok) {
      apply.accept(outcome);
      this.save();
    }
    this.onRender(() -> callback.accept(result));
  }

  private StoredPlayer self() {
    UUID uuid = SessionIdentity.uuid();
    String name = SessionIdentity.name();
    String id = uuid == null ? this.offlineUuid(name) : uuid.toString();
    StoredPlayer player = this.players.get(id);
    if (player == null) {
      player = this.createPlayer(id, name);
    } else if (!player.username.equals(name)) {
      player.username = name;
    }
    this.normalizePlayer(player);
    int previousStreak = player.streak;
    String previousDate = player.lastActiveDate;
    this.updateStreak(player);
    if (player.streak != previousStreak || (previousDate == null ? player.lastActiveDate != null : !previousDate.equals(player.lastActiveDate))) {
      this.save();
    }
    return player;
  }

  private boolean sanitizeStoredBio(StoredPlayer player) {
    String cleaned = BioSanitizer.clean(player.bio);
    if (player.bio != null && cleaned.equals(player.bio)) {
      return false;
    }
    player.bio = cleaned;
    return true;
  }

  /** OG comes by itself as long as it is available, unless JoxoTV took it away. */
  private void giveOg(StoredPlayer player) {
    String og = BadgeCatalog.OG;
    if (BadgeCatalog.available(og, Instant.now()) && !player.badges.contains(og) && !player.takenBadges.contains(og)) {
      player.badges.add(og);
    }
  }

  private static List<String> ids(List<FrameInfo> items) {
    List<String> ids = new ArrayList<>();
    for (FrameInfo item : items) {
      ids.add(item.id);
    }
    return ids;
  }

  private void normalizePlayer(StoredPlayer player) {
    this.sanitizeStoredBio(player);
    player.rank = RankCatalog.canonical(player.rank, player.username);
    player.equippedFrame = FrameCatalog.canonical(player.equippedFrame);
    if (!FrameCatalog.known(player.equippedFrame)) {
      player.equippedFrame = FrameCatalog.DEFAULT_ID;
    }
    if (player.ownedFrames == null) {
      player.ownedFrames = new ArrayList<>();
    }
    List<String> owned = new ArrayList<>();
    owned.add(FrameCatalog.DEFAULT_ID);
    for (String frameId : player.ownedFrames) {
      String canonical = FrameCatalog.canonical(frameId);
      if (FrameCatalog.known(canonical) && !owned.contains(canonical)) {
        owned.add(canonical);
      }
    }
    player.ownedFrames = owned;
    player.ownedDecorations = DecorationCatalog.cleanOwned(player.ownedDecorations);
    player.equippedDecoration = DecorationCatalog.canonical(player.equippedDecoration);
    if (RankCatalog.isFounderAccount(player.username)) {
      // The founder can try on everything without buying it.
      player.ownedFrames = ids(FrameCatalog.all());
      player.ownedDecorations = ids(DecorationCatalog.all());
    }
    if (player.badges == null) {
      player.badges = new ArrayList<>();
    }
    if (player.takenBadges == null) {
      player.takenBadges = new ArrayList<>();
    }
    this.giveOg(player);
  }

  public synchronized void rememberUsername(String uuid, String username) {
    if (uuid == null || username == null || ProfileModels.looksLikeUuid(username)) {
      return;
    }
    String clean = username.trim();
    if (clean.isEmpty()) {
      return;
    }
    StoredPlayer player = this.players.get(uuid.toLowerCase(Locale.ROOT));
    if (player == null) {
      player = this.resolve(uuid, false);
    }
    if (player == null) {
      return;
    }
    if (clean.equals(player.username)) {
      return;
    }
    if (!ProfileModels.looksLikeUuid(player.username) && !"Player".equals(player.username)) {
      return;
    }
    player.username = clean;
    this.save();
  }

  private StoredPlayer resolve(String idOrName, boolean createMissing) {
    if (idOrName == null || idOrName.isEmpty()) {
      return this.self();
    }
    idOrName = PlayerNames.lookupName(idOrName);
    if (idOrName.isEmpty()) {
      return this.self();
    }
    StoredPlayer byUuid = this.players.get(idOrName.toLowerCase(Locale.ROOT));
    if (byUuid != null) {
      return byUuid;
    }
    for (StoredPlayer player : this.players.values()) {
      if (player.username.equalsIgnoreCase(idOrName) || player.uuid.equalsIgnoreCase(idOrName)) {
        return player;
      }
    }
    UUID selfId = SessionIdentity.uuid();
    if (selfId != null && (idOrName.equalsIgnoreCase(SessionIdentity.name())
        || idOrName.equalsIgnoreCase(selfId.toString()))) {
      return this.self();
    }
    if (!createMissing) {
      return null;
    }
    return this.createPlayer(this.offlineUuid(idOrName), idOrName);
  }

  private StoredPlayer createPlayer(String uuid, String username) {
    StoredPlayer player = new StoredPlayer();
    player.uuid = uuid.toLowerCase(Locale.ROOT);
    player.username = username;
    player.bio = "";
    // New profiles start with an empty bio.
    player.coins = this.config.startingCoins;
    player.rep = 0;
    player.streak = 1;
    player.rank = RankCatalog.defaultRank(username);
    player.equippedFrame = FrameCatalog.DEFAULT_ID;
    player.ownedFrames = new ArrayList<>(List.of(FrameCatalog.DEFAULT_ID));
    player.lastActiveDate = this.today();
    this.giveOg(player);
    this.players.put(player.uuid, player);
    this.save();
    return player;
  }

  private Profile toProfile(StoredPlayer player) {
    StoredPlayer self = this.self();
    Profile profile = new Profile();
    profile.uuid = player.uuid;
    profile.username = player.username;
    profile.bio = BioSanitizer.clean(player.bio);
    profile.favorite = new FavoritePerson();
    UUID favoriteUuid = ProfileModels.realUuid(player.favoriteUuid);
    boolean named = player.favoriteName != null && !player.favoriteName.isEmpty()
        && !ProfileModels.looksLikeUuid(player.favoriteName);
    if (!named && favoriteUuid == null) {
      profile.favorite.username = "Nobody";
    } else {
      profile.favorite.uuid = favoriteUuid == null ? null : favoriteUuid.toString();
      profile.favorite.username = named ? player.favoriteName : "";
    }
    profile.rep = player.rep;
    profile.streak = player.streak;
    profile.rank = RankCatalog.display(player.rank, player.username);
    profile.equippedFrame = FrameCatalog.canonical(player.equippedFrame);
    profile.ownedFrames = new ArrayList<>(player.ownedFrames);
    profile.equippedDecoration = DecorationCatalog.canonical(player.equippedDecoration);
    profile.ownedDecorations = DecorationCatalog.cleanOwned(player.ownedDecorations);
    profile.badges = BadgeCatalog.clean(player.badges, player.username);
    profile.playtimeSeconds = player.playtimeSeconds;
    profile.comments = new ArrayList<>();
    for (StoredComment comment : this.comments) {
      if (comment.profileUuid.equals(player.uuid)) {
        profile.comments.add(this.toComment(comment));
      }
    }
    profile.commentCount = profile.comments.size();
    profile.viewer = new Viewer();
    profile.viewer.uuid = self.uuid;
    profile.viewer.username = self.username;
    profile.viewer.coins = self.coins;
    profile.viewer.ownedFrames = new ArrayList<>(self.ownedFrames);
    profile.viewer.ownedDecorations = DecorationCatalog.cleanOwned(self.ownedDecorations);
    profile.viewer.equippedFrame = FrameCatalog.canonical(self.equippedFrame);
    profile.viewer.rank = RankCatalog.display(self.rank, self.username);
    if (player.uuid.equals(self.uuid)) {
      profile.coinsVisible = true;
      profile.coins = self.coins;
    }
    return profile;
  }

  private Comment toComment(StoredComment stored) {
    Comment comment = new Comment();
    comment.id = stored.id;
    comment.authorUuid = stored.authorUuid;
    comment.authorName = stored.authorName;
    comment.message = stored.message;
    comment.createdAt = stored.createdAt;
    comment.coinCost = stored.coinCost <= 0 ? 5 : stored.coinCost;
    comment.repGranted = stored.repGranted == 0 ? 1 : stored.repGranted;
    return comment;
  }

  private void updateStreak(StoredPlayer player) {
    String today = this.today();
    String yesterday = Instant.now().minusSeconds(86_400).atZone(ZoneOffset.UTC).toLocalDate().toString();
    player.streak = DailyStreak.next(player.streak, player.lastActiveDate, today, yesterday);
    player.lastActiveDate = today;
  }

  private String today() {
    return Instant.now().atZone(ZoneOffset.UTC).toLocalDate().toString();
  }

  private String offlineUuid(String name) {
    return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8))
        .toString();
  }

  private ActionResult ok() {
    ActionResult result = new ActionResult();
    result.ok = true;
    return result;
  }

  private void onRender(Runnable runnable) {
    Laby.labyAPI().minecraft().executeOnRenderThread(runnable);
  }

  private void load() {
    try {
      if (!Files.exists(this.storeFile)) {
        return;
      }
      String json = Files.readString(this.storeFile, StandardCharsets.UTF_8);
      StoreFile file = GSON.fromJson(json, StoreFile.class);
      if (file == null) {
        return;
      }
      boolean cleaned = false;
      if (file.players != null) {
        for (StoredPlayer player : file.players) {
          if (this.sanitizeStoredBio(player)) {
            cleaned = true;
          }
          this.normalizePlayer(player);
          if (!file.forestGiftRemoved && FrameShop.isOldGift(player.ownedFrames, player.playtimeSeconds)) {
            player.equippedFrame = FrameCatalog.DEFAULT_ID;
            player.ownedFrames = new ArrayList<>(List.of(FrameCatalog.DEFAULT_ID));
            cleaned = true;
          }
          this.players.put(player.uuid, player);
        }
      }
      if (file.comments != null) {
        this.comments.addAll(file.comments);
      }
      if (cleaned) {
        this.save();
      }
    } catch (Exception exception) {
      this.addon.logger().warn("Could not load preview store: {}", exception.getMessage());
    }
  }

  private void save() {
    try {
      Files.createDirectories(this.storeFile.getParent());
      StoreFile file = new StoreFile();
      file.players = new ArrayList<>(this.players.values());
      file.comments = new ArrayList<>(this.comments);
      file.forestGiftRemoved = true;
      Path temp = this.storeFile.resolveSibling("preview-store.json.tmp");
      Files.writeString(temp, GSON.toJson(file), StandardCharsets.UTF_8);
      try {
        Files.move(temp, this.storeFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
      } catch (IOException atomicFailed) {
        Files.move(temp, this.storeFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException exception) {
      this.addon.logger().warn("Could not save preview store: {}", exception.getMessage());
    }
  }

  private static final class StoreFile {
    private List<StoredPlayer> players;
    private List<StoredComment> comments;
    private boolean forestGiftRemoved;
  }

  private static final class StoredPlayer {
    private String uuid;
    private String username;
    private String bio = "";
    private String favoriteUuid;
    private String favoriteName;
    private int coins;
    private int rep;
    private int streak;
    private String rank = "MEMBER";
    private String lastActiveDate;
    private String equippedFrame = FrameCatalog.DEFAULT_ID;
    private List<String> ownedFrames = new ArrayList<>();
    private String equippedDecoration = DecorationCatalog.NONE;
    private List<String> ownedDecorations = new ArrayList<>();
    private List<String> badges = new ArrayList<>();
    private List<String> takenBadges = new ArrayList<>();
    private long playtimeSeconds;
    private int uncreditedSeconds;
  }

  private static final class StoredComment {
    private String id;
    private String profileUuid;
    private String authorUuid;
    private String authorName;
    private String message;
    private long createdAt;
    private int coinCost = 5;
    private int repGranted = 1;
  }
}
