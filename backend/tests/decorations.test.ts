import assert from "node:assert/strict";
import { describe, it } from "node:test";
import { FakeClock } from "../src/clock.js";
import { loadConfig } from "../src/config.js";
import { openDatabase } from "../src/db.js";
import { DECORATION_CATALOG, canonicalDecorationId, findDecoration } from "../src/decorations.js";
import { ProfileService } from "../src/service.js";
import { HttpError } from "../src/types.js";

const ALICE = { uuid: "11111111-1111-4111-8111-111111111111", username: "Alice" };

function code(expected: string) {
  return (error: unknown) => error instanceof HttpError && error.code === expected;
}

describe("decorations", () => {
  it("lists them by price, starting with none", () => {
    assert.deepEqual(
      DECORATION_CATALOG.map((decoration) => [decoration.id, decoration.price]),
      [["none", 0], ["leaves", 500], ["autumn", 1000], ["water", 2500], ["clouds", 5000], ["terrarium", 7500]],
    );
    assert.equal(canonicalDecorationId(null), "none");
    assert.equal(canonicalDecorationId("lava"), "none");
    assert.equal(findDecoration("lava"), undefined);
  });

  it("sells a decoration once and lets the owner take it off again", () => {
    const db = openDatabase(":memory:");
    const config = loadConfig({ databasePath: ":memory:", startingCoins: 100, disableMojangLookup: true });
    const service = new ProfileService(db, config, new FakeClock(Date.UTC(2026, 0, 10, 12, 0, 0)));
    const fresh = service.getProfilePayload(service.ensurePlayer(ALICE.uuid, ALICE.username), ALICE);
    assert.equal(fresh.equippedDecoration, "none");
    assert.deepEqual(fresh.viewer?.ownedDecorations, ["none"]);

    assert.throws(() => service.buyDecoration(ALICE, "leaves"), code("insufficient_coins"));
    assert.throws(() => service.buyDecoration(ALICE, "lava"), code("unknown_frame"));
    assert.throws(() => service.equipDecoration(ALICE, "leaves"), code("not_owned"));

    db.prepare("UPDATE players SET coins = 600 WHERE uuid = ?").run(ALICE.uuid);
    const bought = service.buyDecoration(ALICE, "leaves");
    assert.equal(bought.coins, 100);
    assert.equal(bought.equippedDecoration, "leaves");
    assert.deepEqual(bought.ownedDecorations, ["none", "leaves"]);
    assert.throws(() => service.buyDecoration(ALICE, "leaves"), code("already_owned"));

    assert.equal(service.equipDecoration(ALICE, "none").equippedDecoration, "none");
    const profile = service.getProfilePayload(service.ensurePlayer(ALICE.uuid, ALICE.username), null);
    assert.equal(profile.equippedDecoration, "none");
    assert.deepEqual(profile.ownedDecorations, ["none", "leaves"]);
  });
});
