import assert from "node:assert/strict";
import { createServer, type Server } from "node:http";
import { after, before, describe, it } from "node:test";
import { createApp } from "../src/app.js";
import { FakeClock } from "../src/clock.js";
import { loadConfig } from "../src/config.js";
import { openDatabase, type SqliteDatabase } from "../src/db.js";
import { defaultRankFor } from "../src/ranks.js";

const ALICE = {
  uuid: "11111111-1111-4111-8111-111111111111",
  name: "Alice",
};
const BOB = {
  uuid: "22222222-2222-4222-8222-222222222222",
  name: "Bob",
};

describe("Profiles API", () => {
  let server: Server;
  let baseUrl = "";
  let clock: FakeClock;
  let db: SqliteDatabase;

  before(async () => {
    clock = new FakeClock(Date.UTC(2026, 0, 10, 12, 0, 0));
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
    db = openDatabase(":memory:");
    const { app } = createApp(config, clock, db);
    server = createServer(app);
    await new Promise<void>((resolve) => {
      server.listen(0, "127.0.0.1", () => resolve());
    });
    const address = server.address();
    if (!address || typeof address === "string") {
      throw new Error("Failed to bind test server");
    }
    baseUrl = `http://127.0.0.1:${address.port}`;
  });

  after(async () => {
    await new Promise<void>((resolve, reject) => {
      server.close((error) => (error ? reject(error) : resolve()));
    });
  });

  function giveCoins(uuid: string, coins: number) {
    db.prepare("UPDATE players SET coins = ? WHERE uuid = ?").run(coins, uuid);
  }

  async function request(
    method: string,
    path: string,
    options: {
      player?: { uuid: string; name: string };
      body?: unknown;
    } = {},
  ) {
    const headers: Record<string, string> = { "Content-Type": "application/json" };
    if (options.player) {
      headers["X-Player-UUID"] = options.player.uuid;
      headers["X-Player-Name"] = options.player.name;
    }
    const response = await fetch(`${baseUrl}${path}`, {
      method,
      headers,
      body: options.body === undefined ? undefined : JSON.stringify(options.body),
    });
    const json = await response.json();
    return { status: response.status, json };
  }

  async function heartbeat(player: { uuid: string; name: string }, seconds: number) {
    clock.advance(Math.max(seconds, 1) * 1000);
    return request("POST", "/v1/playtime/heartbeat", {
      player,
      body: { seconds },
    });
  }

  it("reports health and public economy config", async () => {
    const health = await request("GET", "/health");
    assert.equal(health.status, 200);
    assert.equal(health.json.ok, true);

    const config = await request("GET", "/v1/config");
    assert.equal(config.status, 200);
    assert.equal(config.json.bioMaxLength, 100);
    assert.equal(config.json.commentCost, 5);
  });

  it("creates a profile and awards coins after 10 minutes of playtime", async () => {
    const first = await heartbeat(ALICE, 90);
    assert.equal(first.status, 200);
    assert.equal(first.json.coinsAwarded, 0);

    for (let i = 0; i < 6; i++) {
      await heartbeat(ALICE, 90);
    }

    const profile = await request("GET", `/v1/profiles/${ALICE.uuid}`, { player: ALICE });
    assert.equal(profile.status, 200);
    assert.equal(profile.json.username, "Alice");

    const undashed = await request("GET", `/v1/profiles/${ALICE.uuid.replace(/-/g, "")}`, {
      player: ALICE,
    });
    assert.equal(undashed.status, 200);
    assert.equal(undashed.json.uuid, ALICE.uuid);
    assert.equal(profile.json.coins, 110);
    assert.equal(profile.json.streak, 1);
    assert.ok(profile.json.playtimeSeconds >= 600);
  });

  it("increments the daily streak on consecutive days and resets after a gap", async () => {
    await heartbeat(BOB, 30);
    let profile = await request("GET", `/v1/profiles/${BOB.uuid}`, { player: BOB });
    assert.equal(profile.json.streak, 1);

    clock.advance(24 * 60 * 60 * 1000);
    await heartbeat(BOB, 30);
    profile = await request("GET", `/v1/profiles/${BOB.uuid}`, { player: BOB });
    assert.equal(profile.json.streak, 2);

    clock.advance(3 * 24 * 60 * 60 * 1000);
    await heartbeat(BOB, 30);
    profile = await request("GET", `/v1/profiles/${BOB.uuid}`, { player: BOB });
    assert.equal(profile.json.streak, 0);
  });

  it("gives +Rep across players and rejects self-rep", async () => {
    await heartbeat(ALICE, 10);
    await heartbeat(BOB, 10);

    const selfRep = await request("POST", `/v1/profiles/${ALICE.uuid}/rep`, {
      player: ALICE,
      body: { amount: 10 },
    });
    assert.equal(selfRep.status, 400);
    assert.equal(selfRep.json.code, "self_rep");

    const before = await request("GET", `/v1/profiles/${ALICE.uuid}`, { player: ALICE });
    const given = await request("POST", `/v1/profiles/${BOB.uuid}/rep`, {
      player: ALICE,
      body: { amount: 10 },
    });
    assert.equal(given.status, 200);
    assert.equal(given.json.spent, 10);
    assert.equal(given.json.coins, before.json.coins - 10);

    const bob = await request("GET", `/v1/profiles/Bob`, { player: ALICE });
    assert.equal(bob.json.rep, 10);
    assert.equal(bob.json.coins, null);
  });

  it("posts a permanent cross-server comment and allows deletion", async () => {
    const posted = await request("POST", `/v1/profiles/${BOB.uuid}/comments`, {
      player: ALICE,
      body: { message: "Hallo von einem anderen Server!" },
    });
    assert.equal(posted.status, 201);
    assert.equal(posted.json.comment.authorName, "Alice");

    const bob = await request("GET", `/v1/profiles/${BOB.uuid}`);
    assert.equal(bob.json.commentCount, 1);
    assert.equal(bob.json.comments[0].message, "Hallo von einem anderen Server!");

    const selfComment = await request("POST", `/v1/profiles/${BOB.uuid}/comments`, {
      player: BOB,
      body: { message: "Kommentar an mich selbst", coinCost: 5 },
    });
    assert.equal(selfComment.status, 400);
    assert.equal(selfComment.json.code, "self_comment");
    const bobAfterSelf = await request("GET", `/v1/profiles/${BOB.uuid}`);
    assert.equal(bobAfterSelf.json.commentCount, 1);

    const deleted = await request("DELETE", `/v1/comments/${posted.json.comment.id}`, {
      player: BOB,
    });
    assert.equal(deleted.status, 200);
    const afterDelete = await request("GET", `/v1/profiles/${BOB.uuid}`);
    assert.equal(afterDelete.json.commentCount, 0);
  });

  it("updates bio and favorite person", async () => {
    const updated = await request("PATCH", "/v1/me", {
      player: ALICE,
      body: { bio: "Du hast keine Feinde.", favoriteName: "Bob" },
    });
    assert.equal(updated.status, 200);
    assert.equal(updated.json.bio, "Du hast keine Feinde.");
    assert.equal(updated.json.favorite.username, "Bob");

    const cleared = await request("PATCH", "/v1/me", {
      player: ALICE,
      body: { favoriteName: "Nobody" },
    });
    assert.equal(cleared.json.favorite.username, "Nobody");
  });

  it("buys and equips a frame", async () => {
    giveCoins(ALICE.uuid, 10_050);
    const bought = await request("POST", "/v1/frames/mossy_forest/buy", { player: ALICE });
    assert.equal(bought.status, 200);
    assert.ok(bought.json.ownedFrames.includes("mossy_forest"));
    assert.equal(bought.json.equippedFrame, "mossy_forest");

    const equipped = await request("POST", "/v1/frames/mossy_forest/equip", { player: ALICE });
    assert.equal(equipped.status, 200);
    assert.equal(equipped.json.equippedFrame, "mossy_forest");

    const profile = await request("GET", `/v1/profiles/${ALICE.uuid}`);
    assert.equal(profile.json.equippedFrame, "mossy_forest");

    const locked = await request("POST", "/v1/frames/honey_oak/equip", { player: BOB });
    assert.equal(locked.status, 400);
    assert.equal(locked.json.code, "not_owned");
  });

  it("exposes all six frames in shop order", async () => {
    const frames = await request("GET", "/v1/frames");
    assert.equal(frames.status, 200);
    const ids = frames.json.frames.map((frame: { id: string }) => frame.id);
    assert.deepEqual(ids, ["default_gray", "stone", "honey_oak", "cherry_blossom", "starry_sky", "mossy_forest"]);
    assert.equal(frames.json.frames[0].price, 0);
    assert.equal(frames.json.frames[1].price, 100);
    assert.equal(frames.json.frames[2].price, 2000);
    assert.equal(frames.json.frames[3].price, 2000);
    assert.equal(frames.json.frames[4].price, 5000);
    assert.equal(frames.json.frames[5].price, 10000);
    assert.equal(frames.json.frames[2].name, "Honig & Blumen");
    assert.equal(frames.json.frames[4].name, "Sternenhimmel");
    assert.equal(frames.json.frames[3].name, "Kirschblüte");

    const legacy = await request("POST", "/v1/frames/default/equip", { player: BOB });
    assert.equal(legacy.status, 200);
    assert.equal(legacy.json.equippedFrame, "default_gray");
  });

  it("buys, equips, and rejects unknown or unowned frames", async () => {
    const buyer = { uuid: "12121212-1212-4121-8121-121212121212", name: "FrameBuyer" };
    await heartbeat(buyer, 90);
    giveCoins(buyer.uuid, 20_000);

    for (const frameId of ["stone", "mossy_forest", "honey_oak", "starry_sky", "cherry_blossom"]) {
      const bought = await request("POST", `/v1/frames/${frameId}/buy`, { player: buyer });
      assert.equal(bought.status, 200);
      assert.ok(bought.json.ownedFrames.includes(frameId));
      assert.equal(bought.json.equippedFrame, frameId);
      const equipped = await request("POST", `/v1/frames/${frameId}/equip`, { player: buyer });
      assert.equal(equipped.status, 200);
      assert.equal(equipped.json.equippedFrame, frameId);
    }

    const unknownBuy = await request("POST", "/v1/frames/nether/buy", { player: buyer });
    assert.equal(unknownBuy.status, 404);
    assert.equal(unknownBuy.json.code, "unknown_frame");
    const unknownEquip = await request("POST", "/v1/frames/nether/equip", { player: buyer });
    assert.equal(unknownEquip.status, 404);
    assert.equal(unknownEquip.json.code, "unknown_frame");

    const locked = await request("POST", "/v1/frames/cherry_blossom/equip", { player: BOB });
    assert.equal(locked.status, 400);
    assert.equal(locked.json.code, "not_owned");

    const again = await request("POST", "/v1/frames/starry_sky/buy", { player: buyer });
    assert.equal(again.status, 400);
    assert.equal(again.json.code, "already_owned");
  });

  it("assigns default ranks and lets Founder update a rank", async () => {
    const founder = { uuid: "33333333-3333-4333-8333-333333333333", name: "JoxoTV" };
    const member = { uuid: "44444444-4444-4444-8444-444444444444", name: "DonSpero" };
    const underscored = { uuid: "55555555-5555-4555-8555-555555555555", name: "Don_Spero" };
    assert.equal(defaultRankFor("Don Spero"), "VIP+");
    assert.equal(defaultRankFor("don_spero"), "VIP+");
    assert.equal(defaultRankFor("DonSpettro"), "VIP+");
    assert.equal(defaultRankFor("joxotv"), "OWNER");

    await heartbeat(founder, 10);
    await heartbeat(member, 10);
    await heartbeat(underscored, 10);
    await heartbeat(ALICE, 10);

    const founderProfile = await request("GET", `/v1/profiles/${founder.uuid}`, { player: founder });
    assert.equal(founderProfile.json.rank, "OWNER");
    const memberProfile = await request("GET", `/v1/profiles/${member.uuid}`);
    assert.equal(memberProfile.json.rank, "VIP+");
    const underscoredProfile = await request("GET", `/v1/profiles/${underscored.uuid}`);
    assert.equal(underscoredProfile.json.rank, "VIP+");
    const aliceProfile = await request("GET", `/v1/profiles/${ALICE.uuid}`);
    assert.equal(aliceProfile.json.rank, "MEMBER");

    const denied = await request("POST", `/v1/profiles/${BOB.uuid}/rank`, {
      player: ALICE,
      body: { rank: "MOD" },
    });
    assert.equal(denied.status, 403);

    const updated = await request("POST", `/api/profile/${BOB.uuid}/rank`, {
      player: founder,
      body: { rank: "MOD" },
    });
    assert.equal(updated.status, 200);
    assert.equal(updated.json.rank, "MOD");

    const bob = await request("GET", `/v1/profiles/${BOB.uuid}`);
    assert.equal(bob.json.rank, "MOD");

    const invalid = await request("POST", `/v1/profiles/${BOB.uuid}/rank`, {
      player: founder,
      body: { rank: "King" },
    });
    assert.equal(invalid.status, 400);
    assert.equal(invalid.json.code, "invalid_rank");
  });

  it("lets only the founder account give and take badges", async () => {
    const founder = { uuid: "33333333-3333-4333-8333-333333333333", name: "JoxoTV" };
    const badge = `/v1/profiles/${BOB.uuid}/badges/OG`;
    const badges = async (uuid: string) => (await request("GET", `/v1/profiles/${uuid}`)).json.badges;
    await heartbeat(BOB, 10);
    await heartbeat(founder, 10);
    assert.deepEqual(await badges(BOB.uuid), []);
    assert.deepEqual(await badges(founder.uuid), ["og"]);

    assert.equal((await request("PUT", badge, { player: ALICE })).status, 403);
    assert.equal((await request("PUT", `/v1/profiles/${BOB.uuid}/badges/king`, { player: founder })).status, 404);
    assert.deepEqual(await badges(BOB.uuid), []);

    assert.deepEqual((await request("PUT", badge, { player: founder })).json.badges, ["og"]);
    assert.equal((await request("PUT", badge, { player: founder })).status, 200);
    assert.deepEqual(await badges(BOB.uuid), ["og"]);

    assert.equal((await request("DELETE", badge, { player: founder })).status, 200);
    assert.deepEqual(await badges(BOB.uuid), []);
  });

  it("charges comment coin tiers and awards coins/5 rep", async () => {
    const payer = { uuid: "77777777-7777-4777-8777-777777777777", name: "TierBuyer" };
    const target = { uuid: "88888888-8888-4888-8888-888888888888", name: "TierTarget" };
    await heartbeat(payer, 90);
    for (let i = 0; i < 400; i++) {
      await heartbeat(payer, 90);
    }
    await heartbeat(target, 10);

    const before = await request("GET", `/v1/profiles/${payer.uuid}`, { player: payer });
    assert.ok(before.json.coins >= 500);
    const targetBefore = await request("GET", `/v1/profiles/${target.uuid}`);
    const startRep = targetBefore.json.rep;

    const tiers = [
      { coinCost: 5, rep: 1 },
      { coinCost: 20, rep: 4 },
      { coinCost: 100, rep: 20 },
      { coinCost: 500, rep: 100 },
    ];
    let expectedCoins = before.json.coins;
    let expectedRep = startRep;
    for (const tier of tiers) {
      clock.advance(1000);
      const posted = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
        player: payer,
        body: { message: `Tier ${tier.coinCost}`, coinCost: tier.coinCost },
      });
      assert.equal(posted.status, 201);
      assert.equal(posted.json.comment.coinCost, tier.coinCost);
      assert.equal(posted.json.comment.repGranted, tier.rep);
      assert.equal(posted.json.repGranted, tier.rep);
      expectedCoins -= tier.coinCost;
      expectedRep += tier.rep;
      assert.equal(posted.json.coins, expectedCoins);
      assert.equal(posted.json.targetRep, expectedRep);
      if (tier.coinCost !== 500) {
        const removed = await request("DELETE", `/v1/comments/${posted.json.comment.id}`, {
          player: payer,
        });
        assert.equal(removed.status, 200);
        expectedRep -= tier.rep;
      }
    }

    const invalid = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: payer,
      body: { message: "Nope", coinCost: 7 },
    });
    assert.equal(invalid.status, 400);
    assert.equal(invalid.json.code, "invalid_coin_cost");

    const profile = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(profile.json.rep, expectedRep);
    assert.equal(profile.json.comments[0].coinCost, 500);
    assert.equal(profile.json.comments[0].repGranted, 100);
  });

  it("applies negative rep comments and restores the exact delta on delete", async () => {
    const payer = { uuid: "99999999-9999-4999-8999-999999999999", name: "MinusPayer" };
    const target = { uuid: "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa", name: "MinusTarget" };
    await heartbeat(payer, 10);
    await heartbeat(target, 10);

    const before = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(before.json.rep, 0);
    const payerBefore = await request("GET", `/v1/profiles/${payer.uuid}`, { player: payer });
    assert.ok(payerBefore.json.coins >= 50);

    const posted = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: payer,
      body: { message: "Nicht cool", coinCost: 50, negative: true },
    });
    assert.equal(posted.status, 201);
    assert.equal(posted.json.comment.repGranted, -10);
    assert.equal(posted.json.comment.coinCost, 50);
    assert.equal(posted.json.repGranted, -10);
    assert.equal(posted.json.targetRep, -10);
    assert.equal(posted.json.coins, payerBefore.json.coins - 50);

    const after = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(after.json.rep, -10);
    assert.equal(after.json.comments[0].repGranted, -10);

    const deleted = await request("DELETE", `/v1/comments/${posted.json.comment.id}`, {
      player: payer,
    });
    assert.equal(deleted.status, 200);
    assert.equal(deleted.json.deleted, true);
    assert.equal(deleted.json.repDelta, -10);
    assert.equal(deleted.json.targetRep, 0);

    const restored = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(restored.json.rep, 0);
    assert.equal(restored.json.commentCount, 0);
  });

  it("strips a leading @, keeps a 100-character bio, and leaves plain text unchanged", async () => {
    const opened = await request("GET", `/v1/profiles/${encodeURIComponent("@Alice")}`);
    assert.equal(opened.status, 200);
    assert.equal(opened.json.username, "Alice");

    const bio = "a".repeat(100);
    const updated = await request("PATCH", "/v1/me", {
      player: ALICE,
      body: { bio: bio + "b", favoriteName: "@Bob" },
    });
    assert.equal(updated.status, 200);
    assert.equal(updated.json.bio, bio);
    assert.equal(updated.json.favorite.username, "Bob");

    const posted = await request("POST", `/v1/profiles/${BOB.uuid}/comments`, {
      player: ALICE,
      body: { message: "Hi :) :fire:", coinCost: 5 },
    });
    assert.equal(posted.status, 201);
    assert.equal(posted.json.comment.message, "Hi :) :fire:");
  });

  it("rejects a second comment from the same author until the first is deleted", async () => {
    const author = { uuid: "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb", name: "OnceAuthor" };
    const target = { uuid: "cccccccc-cccc-4ccc-8ccc-cccccccccccc", name: "OnceTarget" };
    await heartbeat(author, 10);
    await heartbeat(target, 10);

    const before = await request("GET", `/v1/profiles/${author.uuid}`, { player: author });
    const first = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Erster Kommentar", coinCost: 5 },
    });
    assert.equal(first.status, 201);

    const second = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Zweiter Kommentar", coinCost: 5 },
    });
    assert.equal(second.status, 409);
    assert.equal(second.json.code, "already_commented");
    assert.equal(second.json.error, "Du hast hier schon kommentiert.");

    const afterReject = await request("GET", `/v1/profiles/${author.uuid}`, { player: author });
    assert.equal(afterReject.json.coins, before.json.coins - 5);
    const profile = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(profile.json.commentCount, 1);
    assert.equal(profile.json.comments[0].message, "Erster Kommentar");

    const deleted = await request("DELETE", `/v1/comments/${first.json.comment.id}`, {
      player: author,
    });
    assert.equal(deleted.status, 200);

    const again = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Wieder erlaubt", coinCost: 5 },
    });
    assert.equal(again.status, 201);
    assert.equal(again.json.comment.message, "Wieder erlaubt");
  });

  it("strips control characters, rejects invalid JSON, and accepts @ targets", async () => {
    const writer = { uuid: "dddddddd-dddd-4ddd-8ddd-dddddddddddd", name: "CleanWriter" };
    const target = { uuid: "eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee", name: "CleanTarget" };
    await heartbeat(writer, 10);
    await heartbeat(target, 10);

    const updated = await request("PATCH", "/v1/me", {
      player: writer,
      body: { bio: "Hallo\u0007Welt", favoriteName: "@CleanTarget" },
    });
    assert.equal(updated.status, 200);
    assert.equal(updated.json.bio, "HalloWelt");
    assert.equal(updated.json.favorite.username, "CleanTarget");

    const posted = await request("POST", `/v1/profiles/${encodeURIComponent("@CleanTarget")}/comments`, {
      player: writer,
      body: { message: "Hi\u0001 there", coinCost: 5 },
    });
    assert.equal(posted.status, 201);
    assert.equal(posted.json.comment.message, "Hi there");

    const invalid = await fetch(`${baseUrl}/v1/me`, {
      method: "PATCH",
      headers: {
        "Content-Type": "application/json",
        "X-Player-UUID": writer.uuid,
        "X-Player-Name": writer.name,
      },
      body: "{not-json",
    });
    assert.equal(invalid.status, 400);
    const payload = await invalid.json();
    assert.equal(payload.code, "invalid_json");
  });
});
