import assert from "node:assert/strict";
import { describe, it } from "node:test";
import {
  canManageRanks,
  canSetCoins,
  canonicalRank,
  defaultRankFor,
  isRank,
  mapLegacyRank,
} from "../src/ranks.js";

describe("rank resolution", () => {
  it("assigns default ranks from normalized usernames", () => {
    assert.equal(defaultRankFor("JoxoTV"), "OWNER");
    assert.equal(defaultRankFor("joxo tv"), "OWNER");
    assert.equal(defaultRankFor("DonSpero"), "VIP+");
    assert.equal(defaultRankFor("Don_Spero"), "VIP+");
    assert.equal(defaultRankFor("DonSpettro"), "VIP+");
    assert.equal(defaultRankFor("Alice"), "MEMBER");
  });

  it("maps legacy rank names onto the current set", () => {
    assert.equal(mapLegacyRank("FOUNDER"), "OWNER");
    assert.equal(mapLegacyRank("ADMIN"), "OWNER");
    assert.equal(mapLegacyRank("UNTERSTÜTZER"), "VIP");
    assert.equal(mapLegacyRank("MITGLIED"), "MEMBER");
    assert.equal(mapLegacyRank("King"), null);
    assert.equal(isRank("VIP+"), true);
    assert.equal(isRank("King"), false);
  });

  it("upgrades stored MEMBER ranks for default owners and VIPs", () => {
    assert.equal(canonicalRank("MEMBER", "JoxoTV"), "OWNER");
    assert.equal(canonicalRank("Mitglied", "DonSpero"), "VIP+");
    assert.equal(canonicalRank("MOD", "Alice"), "MOD");
    assert.equal(canManageRanks("OWNER"), true);
    assert.equal(canManageRanks("MOD"), false);
    assert.equal(canSetCoins("JoxoTV", "MEMBER"), true);
    assert.equal(canSetCoins("Alice", "OWNER"), true);
    assert.equal(canSetCoins("Alice", "MOD"), false);
  });
});
