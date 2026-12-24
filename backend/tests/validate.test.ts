import assert from "node:assert/strict";
import { describe, it } from "node:test";
import { RateLimiter } from "../src/rateLimit.js";
import { lookupName, sanitizeText } from "../src/validate.js";

describe("validation helpers", () => {
  it("strips leading @ signs and control characters", () => {
    assert.equal(lookupName("  @@Alex  "), "Alex");
    assert.equal(sanitizeText("Hi\u0000 there\u0007", 180), "Hi there");
    assert.equal(sanitizeText("a".repeat(120), 100).length, 100);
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
