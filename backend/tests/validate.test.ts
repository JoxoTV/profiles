import assert from "node:assert/strict";
import { describe, it } from "node:test";
import { RateLimiter } from "../src/rateLimit.js";
import {
  isUsername,
  isUuid,
  lookupName,
  normalizeUuid,
  previousUtcDateString,
  sanitizeText,
  utcDateString,
} from "../src/validate.js";

describe("validation helpers", () => {
  it("strips leading @ signs and control characters", () => {
    assert.equal(lookupName("  @@Alex  "), "Alex");
    assert.equal(sanitizeText("Hi\u0000 there\u0007", 180), "Hi there");
    assert.equal(sanitizeText("a".repeat(120), 100).length, 100);
  });

  it("accepts dashed and undashed UUIDs and Minecraft usernames", () => {
    assert.equal(isUuid("11111111-1111-4111-8111-111111111111"), true);
    assert.equal(isUuid("11111111111141118111111111111111"), true);
    assert.equal(isUuid("not-a-uuid"), false);
    assert.equal(isUsername("kleiner_Dino"), true);
    assert.equal(isUsername("bad name"), false);
    assert.equal(
      normalizeUuid("11111111111141118111111111111111"),
      "11111111-1111-4111-8111-111111111111",
    );
  });

  it("formats UTC calendar days for streak math", () => {
    const noon = Date.UTC(2026, 2, 2, 12, 0, 0);
    assert.equal(utcDateString(noon), "2026-03-02");
    assert.equal(previousUtcDateString(noon), "2026-03-01");
  });

  it("rate-limits a key and forgets expired windows", () => {
    let now = 1_000;
    const limiter = new RateLimiter(() => now);
    assert.equal(limiter.allow("a", 2, 1_000), true);
    assert.equal(limiter.allow("a", 2, 1_000), true);
    assert.equal(limiter.allow("a", 2, 1_000), false);
    now = 3_000;
    assert.equal(limiter.allow("a", 2, 1_000), true);
    assert.equal(limiter.size() >= 1, true);
  });
});
