import assert from "node:assert/strict";
import { describe, it } from "node:test";
import {
  canSetCoins,
  canonicalRank,
  defaultRankFor,
  isFounderAccount,
  isRank,
  mapLegacyRank,
  normalizeRankKey,
} from "../src/ranks.js";
import { commentRepDelta, isCommentTier } from "../src/economy.js";
import { canonicalFrameId, findFrame } from "../src/frames.js";

describe("rank resolution", () => {
  it("normalizes spaces and underscores before default ranks", () => {
    assert.equal(normalizeRankKey(" Don Spero "), "donspero");
    assert.equal(normalizeRankKey("don_spero"), "donspero");
    assert.equal(defaultRankFor("JoxoTV"), "OWNER");
    assert.equal(defaultRankFor("DonSpero"), "VIP+");
    assert.equal(defaultRankFor("Don Spettro"), "VIP+");
    assert.equal(defaultRankFor("Alice"), "MEMBER");
  });

  it("maps legacy rank names onto the current set", () => {
    assert.equal(mapLegacyRank("FOUNDER"), "OWNER");
    assert.equal(mapLegacyRank("admin"), "OWNER");
    assert.equal(mapLegacyRank("UNTERSTÜTZER"), "VIP");
    assert.equal(mapLegacyRank("MITGLIED"), "MEMBER");
    assert.equal(mapLegacyRank("King"), null);
    assert.equal(isRank("MOD"), true);
    assert.equal(mapLegacyRank("team"), "TEAM");
    assert.equal(canonicalRank("TEAM", "Alice"), "TEAM");
    assert.equal(isRank("King"), false);
  });

  it("lets default ranks override a stored MEMBER value", () => {
    assert.equal(canonicalRank("MEMBER", "JoxoTV"), "OWNER");
    assert.equal(canonicalRank("Mitglied", "DonSpero"), "VIP+");
    assert.equal(canonicalRank("MOD", "Alice"), "MOD");
    assert.equal(canonicalRank(null, "Alice"), "MEMBER");
  });

  it("restricts rank and coin management to the founder", () => {
    assert.equal(isFounderAccount("JoxoTV"), true);
    assert.equal(isFounderAccount("Joxo_TV"), false);
    assert.equal(isFounderAccount("Alice"), false);
    assert.equal(defaultRankFor("Joxo_TV"), "MEMBER");
    assert.equal(canSetCoins("JoxoTV", "MEMBER"), true);
    assert.equal(canSetCoins("Alice", "OWNER"), true);
    assert.equal(canSetCoins("Alice", "MOD"), false);
  });
});

describe("comment economy and frames", () => {
  it("accepts only the five coin tiers and converts them to rep", () => {
    assert.equal(isCommentTier(5), true);
    assert.equal(isCommentTier(100), true);
    assert.equal(isCommentTier(7), false);
    assert.equal(commentRepDelta(5, false), 1);
    assert.equal(commentRepDelta(20, false), 4);
    assert.equal(commentRepDelta(50, true), -10);
    assert.equal(commentRepDelta(500, false), 100);
  });

  it("keeps the original frames, adds the new shop frames, and maps the legacy default id", () => {
    assert.equal(canonicalFrameId("default"), "default_gray");
    assert.equal(findFrame("honey_oak")?.price, 2000);
    assert.equal(findFrame("starry_sky")?.price, 5000);
    assert.equal(findFrame("cherry_blossom")?.price, 2000);
    assert.equal(findFrame("nether"), undefined);
  });
});
