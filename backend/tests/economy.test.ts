import assert from "node:assert/strict";
import { createServer, type Server } from "node:http";
import { after, before, describe, it } from "node:test";
import { createApp } from "../src/app.js";
import { FakeClock } from "../src/clock.js";
import { loadConfig } from "../src/config.js";
import { openDatabase } from "../src/db.js";

describe("economy, streak, comments, and transactions", () => {
  let server: Server;
  let baseUrl = "";
  let clock: FakeClock;
  let dbPath = ":memory:";

  before(async () => {
    clock = new FakeClock(Date.UTC(2026, 2, 1, 12, 0, 0));
    const config = loadConfig({
      databasePath: dbPath,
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
    const db = openDatabase(dbPath);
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

  it("keeps a 100-character bio and rejects overflow by truncation", async () => {
    const writer = { uuid: "10101010-1010-4101-8101-101010101010", name: "BioWriter" };
    await request("POST", "/v1/playtime/heartbeat", { player: writer, body: { seconds: 10 } });
    const bio = "b".repeat(100);
    const updated = await request("PATCH", "/v1/me", {
      player: writer,
      body: { bio: bio + "overflow" },
    });
    assert.equal(updated.status, 200);
    assert.equal(updated.json.bio, bio);
    assert.equal(updated.json.bio.length, 100);
  });

  it("awards playtime coins in 10-minute steps and spends them on rep", async () => {
    const giver = { uuid: "12121212-1212-4121-8121-121212121212", name: "CoinGiver" };
    const target = { uuid: "13131313-1313-4131-8131-131313131313", name: "CoinTarget" };
    await request("POST", "/v1/playtime/heartbeat", { player: giver, body: { seconds: 90 } });
    for (let i = 0; i < 6; i++) {
      clock.advance(90_000);
      await request("POST", "/v1/playtime/heartbeat", { player: giver, body: { seconds: 90 } });
    }
    await request("POST", "/v1/playtime/heartbeat", { player: target, body: { seconds: 10 } });

    const before = await request("GET", `/v1/profiles/${giver.uuid}`, { player: giver });
    assert.equal(before.json.coins, 110);

    const given = await request("POST", `/v1/profiles/${target.uuid}/rep`, {
      player: giver,
      body: { amount: 10 },
    });
    assert.equal(given.status, 200);
    assert.equal(given.json.spent, 10);
    assert.equal(given.json.coins, 100);
    assert.equal(given.json.targetRep, 10);
  });

  it("rolls back a comment when the author cannot pay", async () => {
    const poor = { uuid: "14141414-1414-4141-8141-141414141414", name: "PoorAuthor" };
    const target = { uuid: "15151515-1515-4151-8151-151515151515", name: "PoorTarget" };
    await request("POST", "/v1/playtime/heartbeat", { player: poor, body: { seconds: 10 } });
    await request("POST", "/v1/playtime/heartbeat", { player: target, body: { seconds: 10 } });

    const before = await request("GET", `/v1/profiles/${poor.uuid}`, { player: poor });
    assert.ok(before.json.coins < 500);

    const posted = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: poor,
      body: { message: "Too expensive", coinCost: 500 },
    });
    assert.equal(posted.status, 400);
    assert.equal(posted.json.code, "insufficient_coins");

    const after = await request("GET", `/v1/profiles/${poor.uuid}`, { player: poor });
    assert.equal(after.json.coins, before.json.coins);
    const profile = await request("GET", `/v1/profiles/${target.uuid}`);
    assert.equal(profile.json.commentCount, 0);
    assert.equal(profile.json.rep, 0);
  });

  it("enforces one comment per author and restores coins only after delete", async () => {
    const author = { uuid: "16161616-1616-4161-8161-161616161616", name: "OnceOnly" };
    const target = { uuid: "17171717-1717-4171-8171-171717171717", name: "OnceHost" };
    await request("POST", "/v1/playtime/heartbeat", { player: author, body: { seconds: 10 } });
    await request("POST", "/v1/playtime/heartbeat", { player: target, body: { seconds: 10 } });

    const first = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Einmal", coinCost: 5 },
    });
    assert.equal(first.status, 201);

    const second = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Nochmal", coinCost: 20 },
    });
    assert.equal(second.status, 409);
    assert.equal(second.json.code, "already_commented");

    const deleted = await request("DELETE", `/v1/comments/${first.json.comment.id}`, {
      player: author,
    });
    assert.equal(deleted.status, 200);
    assert.equal(deleted.json.repDelta, 1);

    const again = await request("POST", `/v1/profiles/${target.uuid}/comments`, {
      player: author,
      body: { message: "Wieder da", coinCost: 20 },
    });
    assert.equal(again.status, 201);
    assert.equal(again.json.comment.repGranted, 4);
  });

  it("increments the daily streak and resets after a missed UTC day", async () => {
    const player = { uuid: "18181818-1818-4181-8181-181818181818", name: "Streaky" };
    await request("POST", "/v1/playtime/heartbeat", { player, body: { seconds: 10 } });
    let profile = await request("GET", `/v1/profiles/${player.uuid}`, { player });
    assert.equal(profile.json.streak, 1);

    clock.advance(24 * 60 * 60 * 1000);
    await request("POST", "/v1/playtime/heartbeat", { player, body: { seconds: 10 } });
    profile = await request("GET", `/v1/profiles/${player.uuid}`, { player });
    assert.equal(profile.json.streak, 2);

    clock.advance(3 * 24 * 60 * 60 * 1000);
    await request("POST", "/v1/playtime/heartbeat", { player, body: { seconds: 10 } });
    profile = await request("GET", `/v1/profiles/${player.uuid}`, { player });
    assert.equal(profile.json.streak, 0);
  });
});
