package net.crossprofiles.backend;

import java.time.InstantSource;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.DailyStreak;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.EconomyConfig;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Viewer;
import net.crossprofiles.core.shared.ProfileModels.Wardrobe;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.Shop;

/** Everything players can do. Each action either works completely or changes nothing. */
final class ProfileService {

  private static final int MAX_COINS = 1_000_000;

  record PlaytimeReport(int coinsAwarded, int coins, int streak, long playtimeSeconds) {
  }

  record CommentReport(Comment comment, int coins, int targetRep) {
  }

  record DeleteReport(int targetRep) {
  }

  record RankReport(String uuid, String username, String rank) {
  }

  record BugReport(String uuid, String username, int bugs) {
  }

  record BadgeReport(String uuid, String username, List<String> badges) {
  }

  private final Database database;
  private final PlayerStore players;
  private final Settings settings;
  private final EconomyConfig economy;
  private final PlayerDirectory directory;
  private final InstantSource clock;

  ProfileService(Database database, Settings settings, PlayerDirectory directory, InstantSource clock) {
    this.database = database;
    this.settings = settings;
    this.economy = settings.economy();
    this.directory = directory;
    this.clock = clock;
    this.players = new PlayerStore(database, clock, this.economy.startingCoins);
  }

  // --- reading ---

  /** Finds a profile by name or UUID. Real accounts that are not stored yet get a new one. */
  Profile profile(String idOrName, Player viewer) {
    if (viewer != null) {
      this.welcome(viewer);
    }
    String wanted = PlayerNames.lookupName(idOrName);
    if (!ProfileModels.looksLikeUuid(wanted) && !PlayerNames.isValid(wanted)) {
      throw new ApiException(400, "invalid_identifier", "Invalid player identifier");
    }
    PlayerRow row = this.stored(wanted)
        .or(() -> this.directory.find(wanted).map(this.players::ensure))
        .orElseThrow(ApiException::profileNotFound);
    return this.database.transaction(() -> this.view(row, viewer));
  }

  private Optional<PlayerRow> stored(String idOrName) {
    String wanted = PlayerNames.lookupName(idOrName);
    UUID uuid = ProfileModels.parseUuid(wanted);
    return uuid == null ? this.players.byName(wanted) : this.players.byUuid(uuid.toString());
  }

  private Profile view(PlayerRow row, Player viewer) {
    Profile profile = new Profile();
    profile.uuid = row.uuid();
    profile.username = row.username();
    profile.bio = BioSanitizer.clean(row.bio());
    if (row.favoriteName() != null) {
      profile.favorite.uuid = row.favoriteUuid();
      profile.favorite.username = row.favoriteName();
    }
    profile.rep = row.rep();
    profile.streak = row.streak();
    profile.rank = RankCatalog.canonical(row.rank(), row.username());
    this.players.giveEarnedBadges(row);
    profile.badgeDates = this.players.badges(row);
    profile.badges = List.copyOf(profile.badgeDates.keySet());
    profile.bugs = BadgeCatalog.countedBugs(row.bugs(), row.username());
    profile.comments = this.players.comments(row.uuid());
    profile.commentCount = profile.comments.size();
    profile.playtimeSeconds = row.playtimeSeconds();
    this.dress(profile, row);
    if (viewer != null) {
      PlayerRow own = this.players.ensure(viewer);
      profile.viewer = new Viewer();
      profile.viewer.uuid = own.uuid();
      profile.viewer.username = own.username();
      profile.viewer.coins = own.coins();
      profile.viewer.rank = RankCatalog.canonical(own.rank(), own.username());
      this.dress(profile.viewer, own);
      profile.coins = own.uuid().equals(row.uuid()) ? own.coins() : null;
    }
    return profile;
  }

  private void dress(Wardrobe wardrobe, PlayerRow row) {
    for (Catalog catalog : Catalog.values()) {
      wardrobe.own(catalog, this.owned(row, catalog));
      wardrobe.equip(catalog, catalog.canonical(row.equipped(catalog)));
    }
  }

  private List<String> owned(PlayerRow row, Catalog catalog) {
    return catalog.cleanOwned(this.players.owned(row.uuid(), catalog), row.username());
  }

  // --- playing ---

  /** Called for players who use the addon themselves, not for profiles that somebody only looked up. */
  private PlayerRow welcome(Player player) {
    PlayerRow row = this.players.ensure(player);
    if (BadgeCatalog.available(BadgeCatalog.OG, this.clock.instant())) {
      this.players.offerBadge(row.uuid(), BadgeCatalog.OG);
    }
    return row;
  }

  PlaytimeReport heartbeat(Player player, int reportedSeconds) {
    return this.database.transaction(() -> {
      PlayerRow row = this.welcome(player);
      long sinceLast = this.clock.millis() - row.lastHeartbeatAt();
      if (row.lastHeartbeatAt() > 0 && sinceLast < this.settings.minHeartbeatMs()) {
        throw new ApiException(429, "rate_limited", "Heartbeat rate limited");
      }
      // Nobody can report more time than has really passed. Two seconds are allowed for a slow connection.
      long possible = row.lastHeartbeatAt() > 0 ? sinceLast / 1000 + 2 : Long.MAX_VALUE;
      int seconds = (int) Math.max(0, Math.min(possible, Math.min(reportedSeconds, this.settings.maxHeartbeatSeconds())));
      int uncredited = row.uncreditedSeconds() + seconds;
      int coins = uncredited / this.economy.playtimeIntervalSeconds * this.economy.coinsPerInterval;
      LocalDate today = LocalDate.ofInstant(this.clock.instant(), ZoneOffset.UTC);
      int streak = DailyStreak.next(row.streak(), row.lastActiveDate(), today);
      this.players.addPlaytime(row.uuid(), seconds, uncredited % this.economy.playtimeIntervalSeconds, today.toString(), streak);
      if (coins > 0) {
        this.players.addCoins(row.uuid(), coins, "playtime_reward");
      }
      if (streak != row.streak()) {
        this.players.giveEarnedBadges(this.players.require(row.uuid()));
      }
      return new PlaytimeReport(coins, row.coins() + coins, streak, row.playtimeSeconds() + seconds);
    });
  }

  // --- comments ---

  CommentReport postComment(Player player, String targetId, String message, Integer coinCost, boolean negative) {
    String text = cut(message, this.economy.commentMaxLength);
    int cost = coinCost == null ? this.economy.commentCost : coinCost;
    if (text.isEmpty()) {
      throw new ApiException(400, "empty_comment", "Comment cannot be empty");
    }
    if (!CommentEconomy.validTier(cost)) {
      throw new ApiException(400, "invalid_coin_cost", "Invalid comment coin tier");
    }
    return this.database.transaction(() -> {
      PlayerRow author = this.players.ensure(player);
      PlayerRow target = this.requireStored(targetId);
      if (author.uuid().equals(target.uuid())) {
        throw new ApiException(400, "self_comment", "You cannot comment on your own profile");
      }
      if (this.players.hasComment(target.uuid(), author.uuid())) {
        throw new ApiException(409, "already_commented", "You already commented here");
      }
      if (author.coins() < cost) {
        throw new ApiException(400, "insufficient_coins", "Not enough coins");
      }
      Comment comment = new Comment();
      comment.id = UUID.randomUUID().toString();
      comment.authorUuid = author.uuid();
      comment.authorName = author.username();
      comment.message = text;
      comment.createdAt = this.clock.millis();
      comment.coinCost = cost;
      comment.repGranted = CommentEconomy.repDelta(cost, negative);
      this.players.addComment(target.uuid(), comment);
      this.players.addCoins(author.uuid(), -cost, "comment:" + target.uuid());
      this.players.addRep(target.uuid(), comment.repGranted);
      this.players.giveEarnedBadges(this.players.require(author.uuid()));
      this.players.giveEarnedBadges(this.players.require(target.uuid()));
      return new CommentReport(comment, author.coins() - cost, target.rep() + comment.repGranted);
    });
  }

  /** The author and the owner of the profile can remove a comment. Its reputation goes with it. */
  DeleteReport deleteComment(Player player, String commentId) {
    return this.database.transaction(() -> {
      PlayerStore.StoredComment stored = this.players.comment(commentId)
          .orElseThrow(() -> new ApiException(404, "not_found", "Comment not found"));
      if (!stored.comment().authorUuid.equals(player.uuid()) && !stored.profileUuid().equals(player.uuid())) {
        throw new ApiException(403, "forbidden", "You cannot delete this comment");
      }
      this.players.removeComment(commentId);
      this.players.addRep(stored.profileUuid(), -stored.comment().repGranted);
      return new DeleteReport(this.players.require(stored.profileUuid()).rep());
    });
  }

  // --- own profile ---

  /** Changes your own texts. A value that is null stays as it is. */
  Profile updateSelf(Player player, String bio, String favoriteName) {
    PlayerRow row = this.players.ensure(player);
    String newBio = bio == null ? row.bio() : BioSanitizer.clean(cut(bio, this.economy.bioMaxLength));
    String favoriteUuid = row.favoriteUuid();
    String favorite = row.favoriteName();
    if (favoriteName != null) {
      String wanted = PlayerNames.lookupName(favoriteName);
      favoriteUuid = null;
      favorite = null;
      if (!PlayerNames.isNobody(wanted)) {
        if (!PlayerNames.isValid(wanted)) {
          throw new ApiException(400, "invalid_username", "Invalid favorite username");
        }
        Optional<PlayerRow> known = this.stored(wanted).or(() -> this.directory.find(wanted).map(this.players::ensure));
        favoriteUuid = known.map(PlayerRow::uuid).orElse(null);
        favorite = known.map(PlayerRow::username).orElse(wanted);
      }
    }
    this.players.setTexts(row.uuid(), newBio, favoriteUuid, favorite);
    return this.database.transaction(() -> this.view(this.players.require(row.uuid()), player));
  }

  Shop.Outcome buy(Player player, Catalog catalog, String itemId) {
    return this.database.transaction(() -> {
      PlayerRow row = this.players.ensure(player);
      Shop.Outcome outcome = checked(Shop.buy(catalog, this.owned(row, catalog), row.coins(), itemId));
      this.players.addOwned(row.uuid(), catalog, outcome.equipped());
      this.players.setEquipped(row.uuid(), catalog, outcome.equipped());
      this.players.addCoins(row.uuid(), outcome.coins() - row.coins(), "shop:" + outcome.equipped());
      return outcome;
    });
  }

  Shop.Outcome equip(Player player, Catalog catalog, String itemId) {
    return this.database.transaction(() -> {
      PlayerRow row = this.players.ensure(player);
      Shop.Outcome outcome = checked(Shop.equip(catalog, this.owned(row, catalog), row.coins(), itemId));
      this.players.setEquipped(row.uuid(), catalog, outcome.equipped());
      return outcome;
    });
  }

  private static Shop.Outcome checked(Shop.Outcome outcome) {
    if (!outcome.ok()) {
      throw new ApiException(outcome.error().equals("unknown_frame") ? 404 : 400, outcome.error(), "The shop refused this");
    }
    return outcome;
  }

  // --- founder ---

  Profile setCoins(Player player, int coins) {
    return this.database.transaction(() -> {
      PlayerRow row = this.players.ensure(player);
      if (!RankCatalog.isOwner(row.rank(), row.username())) {
        throw new ApiException(403, "forbidden", "Only the founder can set coins");
      }
      if (coins < 0 || coins > MAX_COINS) {
        throw new ApiException(400, "invalid_coins", "Invalid coin amount");
      }
      this.players.addCoins(row.uuid(), coins - row.coins(), "founder_set_coins");
      return this.view(this.players.require(row.uuid()), player);
    });
  }

  RankReport setRank(Player player, String targetId, String rank) {
    this.requireFounder(player);
    String parsed = RankCatalog.parse(rank);
    if (parsed == null) {
      throw new ApiException(400, "invalid_rank", "Unknown rank");
    }
    PlayerRow target = this.requireStored(targetId);
    this.players.setRank(target.uuid(), parsed);
    return new RankReport(target.uuid(), target.username(), parsed);
  }

  BadgeReport setBadge(Player player, String targetId, String badgeId, boolean given) {
    this.requireFounder(player);
    String badge = BadgeCatalog.canonical(badgeId);
    if (badge == null) {
      throw new ApiException(404, "unknown_badge", "Unknown badge");
    }
    if (given && !BadgeCatalog.available(badge, this.clock.instant())) {
      throw new ApiException(410, "badge_expired", "This badge is no longer available");
    }
    PlayerRow target = this.requireStored(targetId);
    this.players.setBadge(target.uuid(), badge, given);
    return new BadgeReport(target.uuid(), target.username(), List.copyOf(this.players.badges(target).keySet()));
  }

  /** Counts found bugs. The bug hunter badge follows from the total. */
  BugReport addBugs(Player player, String targetId, int amount) {
    this.requireFounder(player);
    return this.database.transaction(() -> {
      PlayerRow target = this.requireStored(targetId);
      int bugs = Math.max(0, target.bugs() + amount);
      this.players.setBugs(target.uuid(), bugs);
      return new BugReport(target.uuid(), target.username(), bugs);
    });
  }

  private void requireFounder(Player player) {
    if (!RankCatalog.isFounderAccount(player.username())) {
      throw new ApiException(403, "forbidden", "Only JoxoTV can do this");
    }
  }

  // --- helpers ---

  private PlayerRow requireStored(String idOrName) {
    return this.stored(idOrName).orElseThrow(ApiException::profileNotFound);
  }

  /** Text without control characters and without spaces around it, cut to the limit. */
  static String cut(String text, int maxLength) {
    String clean = text.replace("\r\n", "\n").replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", "").trim();
    return clean.substring(0, Math.min(clean.length(), maxLength));
  }
}
