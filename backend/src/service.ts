import { randomUUID } from "node:crypto";
import { canonicalBadgeId, isBadgeAvailable, shownBadges } from "./badges.js";
import type { Clock } from "./clock.js";
import type { AppConfig } from "./config.js";
import type { SqliteDatabase } from "./db.js";
import { commentRepDelta, isCommentTier } from "./economy.js";
import { DECORATION_CATALOG, NO_DECORATION, canonicalDecorationId, findDecoration } from "./decorations.js";
import { FRAME_CATALOG, canonicalFrameId, findFrame, isKnownFrame } from "./frames.js";
import { canonicalRank, canSetCoins, defaultRankFor, isFounderAccount, mapLegacyRank } from "./ranks.js";
import { lookupPlayerProfile } from "./mojang.js";
import type { AuthPlayer, CommentPayload, CommentRow, PlayerRow, ProfilePayload } from "./types.js";
import { HttpError } from "./types.js";
import {
  isUsername,
  isUuid,
  lookupName,
  normalizeUuid,
  previousUtcDateString,
  cleanPlaceholderBio,
  sanitizeText,
  utcDateString,
} from "./validate.js";

export class ProfileService {
  constructor(
    private readonly db: SqliteDatabase,
    private readonly config: AppConfig,
    private readonly clock: Clock,
  ) {}

  publicConfig() {
    return {
      coinsPerInterval: this.config.coinsPerInterval,
      playtimeIntervalSeconds: this.config.playtimeIntervalSeconds,
      commentCost: this.config.commentCost,
      repCoinsPerPoint: this.config.repCoinsPerPoint,
      maxRepPerRequest: this.config.maxRepPerRequest,
      bioMaxLength: this.config.bioMaxLength,
      commentMaxLength: this.config.commentMaxLength,
      startingCoins: this.config.startingCoins,
    };
  }

  listFrames() {
    return FRAME_CATALOG;
  }

  listDecorations() {
    return DECORATION_CATALOG;
  }

  ensurePlayer(uuid: string, username: string): PlayerRow {
    return this.db.transaction(() => this.ensurePlayerLocked(uuid, username))();
  }

  private ensurePlayerLocked(uuid: string, username: string): PlayerRow {
    const existing = this.getPlayerByUuid(uuid);
    const now = this.clock.now();
    if (existing) {
      if (existing.username !== username) {
        this.releaseUsername(username, uuid);
        this.db
          .prepare(
            "UPDATE players SET username = ?, username_lower = ?, updated_at = ? WHERE uuid = ?",
          )
          .run(username, username.toLowerCase(), now, uuid);
        return this.topUpFounderTestCoins(this.requirePlayer(uuid));
      }
      return this.topUpFounderTestCoins(existing);
    }

    this.releaseUsername(username, uuid);
    this.db
      .prepare(
        `INSERT INTO players (
          uuid, username, username_lower, bio, coins, rep, streak, rank, equipped_frame,
          total_playtime_seconds, uncredited_seconds, created_at, updated_at
        ) VALUES (?, ?, ?, '', ?, 0, 0, ?, 'default_gray', 0, 0, ?, ?)`,
      )
      .run(uuid, username, username.toLowerCase(), this.config.startingCoins, defaultRankFor(username), now, now);
    this.db
      .prepare(
        "INSERT OR IGNORE INTO owned_frames (uuid, frame_id, purchased_at) VALUES (?, 'default_gray', ?)",
      )
      .run(uuid, now);
    this.ledger(uuid, this.config.startingCoins, "starting_coins");
    return this.topUpFounderTestCoins(this.requirePlayer(uuid));
  }

  async resolveProfile(idOrName: string): Promise<PlayerRow> {
    const raw = lookupName(idOrName);
    if (isUuid(raw)) {
      const uuid = normalizeUuid(raw);
      const existing = this.getPlayerByUuid(uuid);
      if (existing) {
        return existing;
      }
      const resolved = await lookupPlayerProfile(uuid, this.config.disableMojangLookup);
      if (resolved) {
        return this.ensurePlayer(resolved.uuid, resolved.username);
      }
      throw new HttpError(404, "Player profile not found", "not_found");
    }

    if (!isUsername(raw)) {
      throw new HttpError(400, "Invalid player identifier", "invalid_identifier");
    }

    const existing = this.getPlayerByUsername(raw);
    if (existing) {
      return existing;
    }

    const resolved = await lookupPlayerProfile(raw, this.config.disableMojangLookup);
    if (resolved) {
      return this.ensurePlayer(resolved.uuid, resolved.username);
    }

    throw new HttpError(404, "Player profile not found", "not_found");
  }

  getProfilePayload(profile: PlayerRow, viewer: AuthPlayer | null): ProfilePayload {
    const comments = this.listComments(profile.uuid);
    const ownedFrames = this.ownedFrames(profile.uuid);
    const favorite =
      profile.favorite_name && profile.favorite_name.length > 0
        ? {
            uuid: profile.favorite_uuid,
            username: profile.favorite_name,
          }
        : { uuid: null, username: "Nobody" };

    const bio = cleanPlaceholderBio(profile.bio);
    if (bio !== profile.bio) {
      this.db.transaction(() => {
        this.db.prepare("UPDATE players SET bio = ? WHERE uuid = ?").run(bio, profile.uuid);
      })();
      profile.bio = bio;
    }

    const payload: ProfilePayload = {
      uuid: profile.uuid,
      username: profile.username,
      bio,
      favorite,
      coinsVisible: false,
      coins: null,
      rep: profile.rep,
      streak: profile.streak,
      rank: canonicalRank(profile.rank, profile.username),
      equippedFrame: canonicalFrameId(profile.equipped_frame),
      ownedFrames,
      equippedDecoration: canonicalDecorationId(profile.equipped_decoration),
      ownedDecorations: this.ownedDecorations(profile.uuid),
      badges: this.badges(profile),
      commentCount: comments.length,
      comments,
      playtimeSeconds: profile.total_playtime_seconds,
    };

    if (viewer) {
      const viewerRow = this.ensurePlayer(viewer.uuid, viewer.username);
      payload.viewer = {
        uuid: viewerRow.uuid,
        username: viewerRow.username,
        coins: viewerRow.coins,
        ownedFrames: this.ownedFrames(viewerRow.uuid),
        equippedFrame: canonicalFrameId(viewerRow.equipped_frame),
        ownedDecorations: this.ownedDecorations(viewerRow.uuid),
        equippedDecoration: canonicalDecorationId(viewerRow.equipped_decoration),
        rank: canonicalRank(viewerRow.rank, viewerRow.username),
      };
      if (viewer.uuid === profile.uuid) {
        payload.coinsVisible = true;
        payload.coins = viewerRow.coins;
      }
    }

    return payload;
  }

  heartbeat(auth: AuthPlayer, reportedSeconds: number) {
    this.welcome(auth);
    return this.db.transaction(() => this.heartbeatLocked(auth, reportedSeconds))();
  }

  private heartbeatLocked(auth: AuthPlayer, reportedSeconds: number) {
    const player = this.ensurePlayerLocked(auth.uuid, auth.username);
    const now = this.clock.now();

    if (
      player.last_heartbeat_at !== null &&
      now - player.last_heartbeat_at < this.config.minHeartbeatMs
    ) {
      throw new HttpError(429, "Heartbeat rate limited", "rate_limited");
    }

    let credited = Math.max(0, Math.floor(reportedSeconds));
    credited = Math.min(credited, this.config.maxHeartbeatCreditSeconds);
    if (player.last_heartbeat_at !== null) {
      const elapsedSeconds = Math.floor((now - player.last_heartbeat_at) / 1000) + 2;
      credited = Math.min(credited, Math.max(0, elapsedSeconds));
    }

    const today = utcDateString(now);
    let streak = player.streak;
    if (player.last_active_date !== today) {
      if (player.last_active_date === null || player.last_active_date === undefined) {
        streak = 1;
      } else if (player.last_active_date === previousUtcDateString(now)) {
        streak = player.streak + 1;
      } else {
        streak = 0;
      }
    }

    let uncredited = player.uncredited_seconds + credited;
    let coinsAwarded = 0;
    while (uncredited >= this.config.playtimeIntervalSeconds) {
      uncredited -= this.config.playtimeIntervalSeconds;
      coinsAwarded += this.config.coinsPerInterval;
    }

    this.db
      .prepare(
        `UPDATE players SET
          total_playtime_seconds = total_playtime_seconds + ?,
          uncredited_seconds = ?,
          last_heartbeat_at = ?,
          last_active_date = ?,
          streak = ?,
          coins = coins + ?,
          updated_at = ?
        WHERE uuid = ?`,
      )
      .run(credited, uncredited, now, today, streak, coinsAwarded, now, auth.uuid);

    if (coinsAwarded > 0) {
      this.ledger(auth.uuid, coinsAwarded, "playtime_reward");
    }

    const updated = this.requirePlayer(auth.uuid);
    return {
      creditedSeconds: credited,
      coinsAwarded,
      coins: updated.coins,
      streak: updated.streak,
      uncreditedSeconds: updated.uncredited_seconds,
      playtimeSeconds: updated.total_playtime_seconds,
      nextRewardInSeconds: this.config.playtimeIntervalSeconds - updated.uncredited_seconds,
    };
  }

  giveRep(auth: AuthPlayer, targetId: string, amount: number) {
    if (!Number.isInteger(amount) || amount <= 0 || amount > this.config.maxRepPerRequest) {
      throw new HttpError(400, "Invalid rep amount", "invalid_amount");
    }

    const actor = this.ensurePlayer(auth.uuid, auth.username);
    const target = this.requireResolvedSync(targetId);
    if (actor.uuid === target.uuid) {
      throw new HttpError(400, "You cannot give reputation to yourself", "self_rep");
    }

    const cost = amount * this.config.repCoinsPerPoint;
    const result = this.db.transaction(() => {
      const freshActor = this.requirePlayer(actor.uuid);
      if (freshActor.coins < cost) {
        throw new HttpError(400, "Not enough coins", "insufficient_coins");
      }
      const now = this.clock.now();
      this.db
        .prepare("UPDATE players SET coins = coins - ?, updated_at = ? WHERE uuid = ?")
        .run(cost, now, actor.uuid);
      this.db
        .prepare("UPDATE players SET rep = rep + ?, updated_at = ? WHERE uuid = ?")
        .run(amount, now, target.uuid);
      this.ledger(actor.uuid, -cost, `rep:${target.uuid}`);
      return {
        spent: cost,
        coins: this.requirePlayer(actor.uuid).coins,
        targetRep: this.requirePlayer(target.uuid).rep,
        targetUuid: target.uuid,
      };
    })();

    return result;
  }

  postComment(auth: AuthPlayer, targetId: string, message: string, coinCost?: number, negative = false) {
    const clean = sanitizeText(message, this.config.commentMaxLength);
    if (clean.length === 0) {
      throw new HttpError(400, "Comment cannot be empty", "empty_comment");
    }

    const cost = coinCost === undefined ? this.config.commentCost : coinCost;
    if (!isCommentTier(cost)) {
      throw new HttpError(400, "Invalid comment coin tier", "invalid_coin_cost");
    }
    const repGranted = commentRepDelta(cost, negative);

    const actor = this.ensurePlayer(auth.uuid, auth.username);
    const target = this.requireResolvedSync(targetId);
    if (actor.uuid === target.uuid) {
      throw new HttpError(400, "You cannot comment on your own profile", "self_comment");
    }

    return this.db.transaction(() => {
      const existing = this.db
        .prepare("SELECT id FROM comments WHERE profile_uuid = ? AND author_uuid = ? LIMIT 1")
        .get(target.uuid, actor.uuid) as { id: string } | undefined;
      if (existing) {
        throw new HttpError(409, "Du hast hier schon kommentiert.", "already_commented");
      }
      const freshActor = this.requirePlayer(actor.uuid);
      if (freshActor.coins < cost) {
        throw new HttpError(400, "Not enough coins", "insufficient_coins");
      }
      const now = this.clock.now();
      const id = randomUUID();
      this.db
        .prepare("UPDATE players SET coins = coins - ?, updated_at = ? WHERE uuid = ?")
        .run(cost, now, actor.uuid);
      this.db
        .prepare("UPDATE players SET rep = rep + ?, updated_at = ? WHERE uuid = ?")
        .run(repGranted, now, target.uuid);
      try {
        this.db
          .prepare(
            `INSERT INTO comments (id, profile_uuid, author_uuid, author_name, message, created_at, coin_cost, rep_granted)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
          )
          .run(id, target.uuid, actor.uuid, actor.username, clean, now, cost, repGranted);
      } catch (error) {
        const message = error instanceof Error ? error.message : "";
        if (message.includes("UNIQUE")) {
          throw new HttpError(409, "Du hast hier schon kommentiert.", "already_commented");
        }
        throw error;
      }
      this.ledger(actor.uuid, -cost, `comment:${target.uuid}`);
      const stored = this.getComment(id);
      return {
        comment: stored ? this.commentPayload(stored) : null,
        coins: this.requirePlayer(actor.uuid).coins,
        commentCount: this.listComments(target.uuid).length,
        targetRep: this.requirePlayer(target.uuid).rep,
        repGranted,
      };
    })();
  }

  setCoins(auth: AuthPlayer, coins: number) {
    const actor = this.ensurePlayer(auth.uuid, auth.username);
    if (!canSetCoins(actor.username, actor.rank)) {
      throw new HttpError(403, "Only Founder can set coins", "forbidden");
    }
    if (!Number.isInteger(coins) || coins < 0 || coins > 1_000_000) {
      throw new HttpError(400, "Invalid coin amount", "invalid_coins");
    }
    return this.db.transaction(() => {
      const fresh = this.requirePlayer(actor.uuid);
      const delta = coins - fresh.coins;
      this.db
        .prepare("UPDATE players SET coins = ?, updated_at = ? WHERE uuid = ?")
        .run(coins, this.clock.now(), actor.uuid);
      this.ledger(actor.uuid, delta, "founder_set_coins");
      return this.getProfilePayload(this.requirePlayer(actor.uuid), auth);
    })();
  }

  setRank(auth: AuthPlayer, targetId: string, rank: string) {
    const canonical = mapLegacyRank(rank);
    if (canonical === null) {
      throw new HttpError(400, "Unknown rank", "invalid_rank");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);
    if (!isFounderAccount(actor.username)) {
      throw new HttpError(403, "Only JoxoTV can assign ranks", "forbidden");
    }
    const target = this.requireResolvedSync(targetId);
    this.db.transaction(() => {
      this.db
        .prepare("UPDATE players SET rank = ?, updated_at = ? WHERE uuid = ?")
        .run(canonical, this.clock.now(), target.uuid);
    })();
    return {
      uuid: target.uuid,
      username: target.username,
      rank: canonical,
    };
  }

  setBadge(auth: AuthPlayer, targetId: string, badgeId: string, given: boolean) {
    const badge = canonicalBadgeId(badgeId);
    if (!badge) {
      throw new HttpError(404, "Unknown badge", "unknown_badge");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);
    if (!isFounderAccount(actor.username)) {
      throw new HttpError(403, "Only JoxoTV can give out badges", "forbidden");
    }
    const target = this.requireResolvedSync(targetId);
    const now = this.clock.now();
    if (given && !isBadgeAvailable(badge, now)) {
      throw new HttpError(410, "This badge is no longer available", "badge_expired");
    }
    // A taken badge keeps its row, so OG does not come back by itself.
    this.db
      .prepare(
        `INSERT INTO player_badges (uuid, badge_id, given_at, taken) VALUES (?, ?, ?, ?)
         ON CONFLICT(uuid, badge_id) DO UPDATE SET given_at = excluded.given_at, taken = excluded.taken`,
      )
      .run(target.uuid, badge, now, given ? 0 : 1);
    return { uuid: target.uuid, username: target.username, badges: this.badges(target) };
  }

  /** Called for players who use the addon themselves, not for profiles that somebody only looked up. */
  welcome(auth: AuthPlayer): PlayerRow {
    const player = this.ensurePlayer(auth.uuid, auth.username);
    const now = this.clock.now();
    if (isBadgeAvailable("og", now)) {
      this.db
        .prepare("INSERT OR IGNORE INTO player_badges (uuid, badge_id, given_at) VALUES (?, 'og', ?)")
        .run(player.uuid, now);
    }
    return player;
  }

  private badges(player: PlayerRow): string[] {
    const rows = this.db.prepare("SELECT badge_id FROM player_badges WHERE uuid = ? AND taken = 0").all(player.uuid) as { badge_id: string }[];
    return shownBadges(rows.map((row) => row.badge_id), player.username);
  }

  deleteComment(auth: AuthPlayer, commentId: string) {
    return this.db.transaction(() => {
      const fresh = this.getComment(commentId);
      if (!fresh) {
        throw new HttpError(404, "Comment not found", "not_found");
      }
      if (fresh.author_uuid !== auth.uuid && fresh.profile_uuid !== auth.uuid) {
        throw new HttpError(403, "You cannot delete this comment", "forbidden");
      }
      this.db
        .prepare("UPDATE players SET rep = rep - ?, updated_at = ? WHERE uuid = ?")
        .run(fresh.rep_granted, this.clock.now(), fresh.profile_uuid);
      this.db.prepare("DELETE FROM comments WHERE id = ?").run(commentId);
      return {
        deleted: true,
        commentCount: this.listComments(fresh.profile_uuid).length,
        targetRep: this.requirePlayer(fresh.profile_uuid).rep,
        repDelta: fresh.rep_granted,
      };
    })();
  }

  async updateSelf(auth: AuthPlayer, bio?: string, favoriteName?: string | null) {
    const player = this.ensurePlayer(auth.uuid, auth.username);
    const now = this.clock.now();
    let nextBio = player.bio;
    if (bio !== undefined) {
      nextBio = cleanPlaceholderBio(sanitizeText(bio, this.config.bioMaxLength));
    }

    let favoriteUuid = player.favorite_uuid;
    let favoriteStored = player.favorite_name;
    if (favoriteName !== undefined) {
      if (favoriteName === null || favoriteName.trim() === "" || favoriteName.trim().toLowerCase() === "nobody") {
        favoriteUuid = null;
        favoriteStored = null;
      } else {
        const name = lookupName(favoriteName);
        if (!isUsername(name)) {
          throw new HttpError(400, "Invalid favorite username", "invalid_username");
        }
        const favorite = this.getPlayerByUsername(name);
        if (favorite) {
          favoriteUuid = favorite.uuid;
          favoriteStored = favorite.username;
        } else {
          const resolved = await lookupPlayerProfile(name, this.config.disableMojangLookup);
          if (resolved) {
            this.ensurePlayer(resolved.uuid, resolved.username);
            favoriteUuid = resolved.uuid;
            favoriteStored = resolved.username;
          } else {
            favoriteUuid = null;
            favoriteStored = name;
          }
        }
      }
    }

    this.db.transaction(() => {
      this.db
        .prepare(
          "UPDATE players SET bio = ?, favorite_uuid = ?, favorite_name = ?, updated_at = ? WHERE uuid = ?",
        )
        .run(nextBio, favoriteUuid, favoriteStored, now, auth.uuid);
    })();

    return this.getProfilePayload(this.requirePlayer(auth.uuid), auth);
  }

  buyFrame(auth: AuthPlayer, frameId: string) {
    const frame = findFrame(frameId);
    if (!frame) {
      throw new HttpError(404, "Unknown frame", "unknown_frame");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);

    return this.db.transaction(() => {
      const fresh = this.requirePlayer(actor.uuid);
      if (this.ownsFrame(fresh.uuid, frame.id)) {
        throw new HttpError(400, "Frame already owned", "already_owned");
      }
      if (fresh.coins < frame.price) {
        throw new HttpError(400, "Not enough coins", "insufficient_coins");
      }
      const now = this.clock.now();
      this.db
        .prepare("UPDATE players SET coins = coins - ?, updated_at = ? WHERE uuid = ?")
        .run(frame.price, now, actor.uuid);
      this.db
        .prepare("INSERT INTO owned_frames (uuid, frame_id, purchased_at) VALUES (?, ?, ?)")
        .run(actor.uuid, frame.id, now);
      if (frame.price > 0) {
        this.ledger(actor.uuid, -frame.price, `frame:${frame.id}`);
      }
      this.db
        .prepare("UPDATE players SET equipped_frame = ?, updated_at = ? WHERE uuid = ?")
        .run(frame.id, now, actor.uuid);
      return {
        coins: this.requirePlayer(actor.uuid).coins,
        ownedFrames: this.ownedFrames(actor.uuid),
        equippedFrame: frame.id,
      };
    })();
  }

  equipFrame(auth: AuthPlayer, frameId: string) {
    const frame = findFrame(frameId);
    if (!frame) {
      throw new HttpError(404, "Unknown frame", "unknown_frame");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);
    if (!this.ownsFrame(actor.uuid, frame.id)) {
      throw new HttpError(400, "You do not own this frame", "not_owned");
    }
    this.db.transaction(() => {
      this.db
        .prepare("UPDATE players SET equipped_frame = ?, updated_at = ? WHERE uuid = ?")
        .run(frame.id, this.clock.now(), actor.uuid);
    })();
    return {
      equippedFrame: frame.id,
      ownedFrames: this.ownedFrames(actor.uuid),
    };
  }

  buyDecoration(auth: AuthPlayer, decorationId: string) {
    const decoration = findDecoration(decorationId);
    if (!decoration) {
      throw new HttpError(404, "Unknown decoration", "unknown_frame");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);

    return this.db.transaction(() => {
      const fresh = this.requirePlayer(actor.uuid);
      if (this.ownedDecorations(fresh.uuid).includes(decoration.id)) {
        throw new HttpError(400, "Decoration already owned", "already_owned");
      }
      if (fresh.coins < decoration.price) {
        throw new HttpError(400, "Not enough coins", "insufficient_coins");
      }
      const now = this.clock.now();
      this.db
        .prepare("UPDATE players SET coins = coins - ?, equipped_decoration = ?, updated_at = ? WHERE uuid = ?")
        .run(decoration.price, decoration.id, now, actor.uuid);
      this.db
        .prepare("INSERT INTO owned_decorations (uuid, decoration_id, purchased_at) VALUES (?, ?, ?)")
        .run(actor.uuid, decoration.id, now);
      this.ledger(actor.uuid, -decoration.price, `decoration:${decoration.id}`);
      return {
        coins: this.requirePlayer(actor.uuid).coins,
        ownedDecorations: this.ownedDecorations(actor.uuid),
        equippedDecoration: decoration.id,
      };
    })();
  }

  equipDecoration(auth: AuthPlayer, decorationId: string) {
    const decoration = findDecoration(decorationId);
    if (!decoration) {
      throw new HttpError(404, "Unknown decoration", "unknown_frame");
    }
    const actor = this.ensurePlayer(auth.uuid, auth.username);
    const ownedDecorations = this.ownedDecorations(actor.uuid);
    if (!ownedDecorations.includes(decoration.id)) {
      throw new HttpError(400, "You do not own this decoration", "not_owned");
    }
    this.db
      .prepare("UPDATE players SET equipped_decoration = ?, updated_at = ? WHERE uuid = ?")
      .run(decoration.id, this.clock.now(), actor.uuid);
    return { equippedDecoration: decoration.id, ownedDecorations };
  }

  /** Everyone owns "none", so a decoration can always be taken off. */
  /** The founder can try on everything without buying it. */
  private ownsEverything(uuid: string): boolean {
    return isFounderAccount(this.requirePlayer(uuid).username);
  }

  private ownedDecorations(uuid: string): string[] {
    if (this.ownsEverything(uuid)) {
      return DECORATION_CATALOG.map((decoration) => decoration.id);
    }
    const rows = this.db
      .prepare("SELECT decoration_id FROM owned_decorations WHERE uuid = ? ORDER BY purchased_at ASC")
      .all(uuid) as { decoration_id: string }[];
    const known = rows.map((row) => row.decoration_id).filter((id) => findDecoration(id) !== undefined);
    return [NO_DECORATION, ...known];
  }

  private requireResolvedSync(targetId: string): PlayerRow {
    const raw = lookupName(targetId);
    if (isUuid(raw)) {
      const existing = this.getPlayerByUuid(normalizeUuid(raw));
      if (!existing) {
        throw new HttpError(404, "Player profile not found", "not_found");
      }
      return existing;
    }
    const byName = this.getPlayerByUsername(raw);
    if (!byName) {
      throw new HttpError(404, "Player profile not found", "not_found");
    }
    return byName;
  }

  private getPlayerByUuid(uuid: string): PlayerRow | undefined {
    return this.db.prepare("SELECT * FROM players WHERE uuid = ?").get(uuid) as PlayerRow | undefined;
  }

  private getPlayerByUsername(username: string): PlayerRow | undefined {
    if (!username) {
      return undefined;
    }
    return this.db
      .prepare("SELECT * FROM players WHERE username_lower = ?")
      .get(username.toLowerCase()) as PlayerRow | undefined;
  }

  private requirePlayer(uuid: string): PlayerRow {
    const player = this.getPlayerByUuid(uuid);
    if (!player) {
      throw new HttpError(404, "Player profile not found", "not_found");
    }
    return player;
  }

  private listComments(profileUuid: string): CommentPayload[] {
    const rows = this.db
      .prepare("SELECT * FROM comments WHERE profile_uuid = ? ORDER BY created_at DESC")
      .all(profileUuid) as CommentRow[];
    const comments: CommentPayload[] = [];
    for (const row of rows) {
      comments.push(this.commentPayload(row));
    }
    return comments;
  }

  private commentPayload(row: CommentRow): CommentPayload {
    return {
      id: row.id,
      authorUuid: row.author_uuid,
      authorName: row.author_name,
      message: row.message,
      createdAt: row.created_at,
      coinCost: row.coin_cost || 5,
      repGranted: row.rep_granted == null ? 1 : row.rep_granted,
    };
  }

  private getComment(id: string): CommentRow | undefined {
    return this.db.prepare("SELECT * FROM comments WHERE id = ?").get(id) as CommentRow | undefined;
  }

  private ownedFrames(uuid: string): string[] {
    if (this.ownsEverything(uuid)) {
      return FRAME_CATALOG.map((frame) => frame.id);
    }
    const rows = this.db
      .prepare("SELECT frame_id FROM owned_frames WHERE uuid = ? ORDER BY purchased_at ASC")
      .all(uuid) as { frame_id: string }[];
    const ids: string[] = [];
    for (const row of rows) {
      const id = canonicalFrameId(row.frame_id);
      if (isKnownFrame(id) && !ids.includes(id)) {
        ids.push(id);
      }
    }
    if (!ids.includes("default_gray")) {
      ids.unshift("default_gray");
    }
    return ids;
  }

  private ownsFrame(uuid: string, frameId: string): boolean {
    const canonical = canonicalFrameId(frameId);
    if (canonical === "default_gray" || this.ownsEverything(uuid)) {
      return true;
    }
    const row = this.db
      .prepare("SELECT frame_id FROM owned_frames WHERE uuid = ? AND (frame_id = ? OR frame_id = ?)")
      .get(uuid, canonical, frameId);
    return row !== undefined;
  }

  private releaseUsername(username: string, ownerUuid: string): void {
    const existing = this.getPlayerByUsername(username);
    if (existing && existing.uuid !== ownerUuid) {
      const fallback = `user_${existing.uuid.slice(0, 8)}`;
      this.db
        .prepare("UPDATE players SET username = ?, username_lower = ? WHERE uuid = ?")
        .run(fallback, fallback.toLowerCase(), existing.uuid);
    }
  }

  private topUpFounderTestCoins(player: PlayerRow): PlayerRow {
    if (player.username.trim().toLowerCase() !== "joxotv") {
      return player;
    }
    const already = this.db
      .prepare("SELECT id FROM coin_ledger WHERE uuid = ? AND reason = ? LIMIT 1")
      .get(player.uuid, "joxo_test_balance");
    if (already) {
      return player;
    }
    let next = player.coins;
    if (player.coins < 500) {
      next = 2500;
      this.db
        .prepare("UPDATE players SET coins = ?, updated_at = ? WHERE uuid = ?")
        .run(next, this.clock.now(), player.uuid);
    }
    this.ledger(player.uuid, next - player.coins, "joxo_test_balance");
    return this.requirePlayer(player.uuid);
  }

  private ledger(uuid: string, delta: number, reason: string): void {
    this.db
      .prepare("INSERT INTO coin_ledger (uuid, delta, reason, created_at) VALUES (?, ?, ?, ?)")
      .run(uuid, delta, reason, this.clock.now());
  }
}
