import assert from "node:assert/strict";
import { describe, it } from "node:test";
import { OG_ENDS } from "../src/badges.js";
import { FakeClock } from "../src/clock.js";
import { loadConfig } from "../src/config.js";
import { openDatabase } from "../src/db.js";
import { ProfileService } from "../src/service.js";
import { HttpError } from "../src/types.js";

const ALICE = { uuid: "11111111-1111-4111-8111-111111111111", username: "Alice" };
const BOB = { uuid: "22222222-2222-4222-8222-222222222222", username: "Bob" };

function openService(now = Date.UTC(2026, 0, 10, 12, 0, 0)) {
  const clock = new FakeClock(now);
  const config = loadConfig({
    databasePath: ":memory:",
    startingCoins: 100,
    coinsPerInterval: 10,
    playtimeIntervalSeconds: 600,
    commentCost: 5,
    repCoinsPerPoint: 1,
    minHeartbeatMs: 0,
    maxHeartbeatCreditSeconds: 90,
    disableMojangLookup: true,
    apiToken: "",
  });
  const db = openDatabase(":memory:");
  return { clock, db, service: new ProfileService(db, config, clock) };
}

function giveCoins(db: ReturnType<typeof openDatabase>, uuid: string, coins: number) {
  db.prepare("UPDATE players SET coins = ? WHERE uuid = ?").run(coins, uuid);
}

describe("SQLite profile store", () => {
  it("creates players inside a transaction and awards playtime coins", () => {
    const { clock, service } = openService();
    const created = service.ensurePlayer(ALICE.uuid, ALICE.username);
    assert.equal(created.coins, 100);
    assert.equal(created.rank, "MEMBER");

    service.heartbeat(ALICE, 90);
    for (let i = 0; i < 6; i++) {
      clock.advance(90_000);
      service.heartbeat(ALICE, 90);
    }
    const updated = service.ensurePlayer(ALICE.uuid, ALICE.username);
    assert.equal(updated.coins, 110);
    assert.ok(updated.total_playtime_seconds >= 600);
  });

  it("increments a consecutive daily streak and resets after a missed day", () => {
    const { clock, service } = openService();
    service.heartbeat(BOB, 30);
    assert.equal(service.ensurePlayer(BOB.uuid, BOB.username).streak, 1);

    clock.advance(24 * 60 * 60 * 1000);
    service.heartbeat(BOB, 30);
    assert.equal(service.ensurePlayer(BOB.uuid, BOB.username).streak, 2);

    clock.advance(3 * 24 * 60 * 60 * 1000);
    service.heartbeat(BOB, 30);
    assert.equal(service.ensurePlayer(BOB.uuid, BOB.username).streak, 0);
  });

  it("enforces one comment per author and restores rep when that comment is deleted", () => {
    const { service } = openService();
    service.ensurePlayer(ALICE.uuid, ALICE.username);
    service.ensurePlayer(BOB.uuid, BOB.username);

    const first = service.postComment(ALICE, BOB.uuid, "Hallo", 20, false);
    assert.equal(first.comment?.repGranted, 4);
    assert.equal(first.targetRep, 4);
    assert.equal(first.coins, 80);

    assert.throws(
      () => service.postComment(ALICE, BOB.uuid, "Nochmal", 5, false),
      (error: unknown) => error instanceof HttpError && error.code === "already_commented",
    );
    assert.equal(service.ensurePlayer(ALICE.uuid, ALICE.username).coins, 80);

    const deleted = service.deleteComment(ALICE, first.comment!.id);
    assert.equal(deleted.targetRep, 0);
    const again = service.postComment(ALICE, BOB.uuid, "Wieder erlaubt", 5, true);
    assert.equal(again.comment?.repGranted, -1);
    assert.equal(again.targetRep, -1);
  });

  it("rolls back a comment when the author cannot pay", () => {
    const { service } = openService();
    service.ensurePlayer(ALICE.uuid, ALICE.username);
    service.ensurePlayer(BOB.uuid, BOB.username);
    assert.throws(
      () => service.postComment(ALICE, BOB.uuid, "Zu teuer", 500, false),
      (error: unknown) => error instanceof HttpError && error.code === "insufficient_coins",
    );
    const profile = service.getProfilePayload(service.ensurePlayer(BOB.uuid, BOB.username), null);
    assert.equal(profile.commentCount, 0);
    assert.equal(profile.rep, 0);
    assert.equal(service.ensurePlayer(ALICE.uuid, ALICE.username).coins, 100);
  });

  it("keeps a 100-character bio and rejects a second concurrent-style comment", async () => {
    const { service } = openService();
    service.ensurePlayer(ALICE.uuid, ALICE.username);
    const bio = "a".repeat(100);
    const updated = await service.updateSelf(ALICE, bio + "b");
    assert.equal(updated.bio, bio);

    service.ensurePlayer(BOB.uuid, BOB.username);
    service.postComment(ALICE, BOB.uuid, "Eins", 5, false);
    assert.throws(
      () => service.postComment(ALICE, BOB.uuid, "Zwei", 5, false),
      (error: unknown) => error instanceof HttpError && error.status === 409,
    );
  });

  it("buys a frame once and refuses a second purchase of the same frame", () => {
    const { db, service } = openService();
    service.ensurePlayer(ALICE.uuid, ALICE.username);
    assert.throws(
      () => service.buyFrame(ALICE, "mossy_forest"),
      (error: unknown) => error instanceof HttpError && error.code === "insufficient_coins",
    );
    giveCoins(db, ALICE.uuid, 10_050);
    const bought = service.buyFrame(ALICE, "mossy_forest");
    assert.equal(bought.equippedFrame, "mossy_forest");
    assert.equal(bought.coins, 50);
    assert.throws(
      () => service.buyFrame(ALICE, "mossy_forest"),
      (error: unknown) => error instanceof HttpError && error.code === "already_owned",
    );
    assert.equal(service.ensurePlayer(ALICE.uuid, ALICE.username).coins, 50);
  });

  it("sells every paid frame and rejects unknown or unowned equips", () => {
    const { db, service } = openService();
    const buyer = { uuid: "12121212-1212-4121-8121-121212121212", username: "FrameBuyer" };
    service.ensurePlayer(buyer.uuid, buyer.username);
    giveCoins(db, buyer.uuid, 20_000);

    const prices: Record<string, number> = {
      stone: 100,
      honey_oak: 2000,
      cherry_blossom: 2000,
      starry_sky: 5000,
      mossy_forest: 10000,
    };
    let coins = service.ensurePlayer(buyer.uuid, buyer.username).coins;
    for (const [frameId, price] of Object.entries(prices)) {
      const bought = service.buyFrame(buyer, frameId);
      coins -= price;
      assert.equal(bought.coins, coins);
      assert.equal(bought.equippedFrame, frameId);
      assert.ok(bought.ownedFrames.includes(frameId));
      const equipped = service.equipFrame(buyer, frameId);
      assert.equal(equipped.equippedFrame, frameId);
    }

    assert.throws(
      () => service.buyFrame(buyer, "nether"),
      (error: unknown) => error instanceof HttpError && error.code === "unknown_frame",
    );
    assert.throws(
      () => service.equipFrame(BOB, "cherry_blossom"),
      (error: unknown) => error instanceof HttpError && error.code === "not_owned",
    );
  });

  it("lets the founder account try on everything for free", () => {
    const { service } = openService();
    const founder = { uuid: "33333333-3333-4333-8333-333333333333", username: "JoxoTV" };
    const coins = service.ensurePlayer(founder.uuid, founder.username).coins;
    assert.equal(service.equipFrame(founder, "mossy_forest").equippedFrame, "mossy_forest");
    service.equipDecoration(founder, "terrarium");
    const after = service.ensurePlayer(founder.uuid, founder.username);
    assert.equal(after.equipped_decoration, "terrarium");
    assert.equal(after.coins, coins);
    const similar = { uuid: "55555555-5555-4555-8555-555555555555", username: "Joxo_TV" };
    service.ensurePlayer(similar.uuid, similar.username);
    assert.throws(() => service.equipFrame(similar, "mossy_forest"), HttpError);
  });

  it("gives OG to everybody who uses the addon through March 1, 2027, and to nobody later", () => {
    const { clock, service } = openService(OG_ENDS - 1_000);
    const badges = (player: typeof ALICE) =>
      service.getProfilePayload(service.ensurePlayer(player.uuid, player.username), null).badges;
    service.heartbeat(ALICE, 10);
    assert.deepEqual(badges(ALICE), ["og"]);
    assert.deepEqual(badges(BOB), [], "a profile that was only looked up has no badge");

    clock.advance(1_000);
    service.heartbeat(BOB, 10);
    service.heartbeat(ALICE, 10);
    assert.deepEqual(badges(BOB), []);
    assert.deepEqual(badges(ALICE), ["og"], "early players keep OG");
    const founder = { uuid: "33333333-3333-4333-8333-333333333333", username: "JoxoTV" };
    assert.throws(
      () => service.setBadge(founder, BOB.uuid, "og", true),
      (error: unknown) => error instanceof HttpError && error.code === "badge_expired",
    );
  });
});

