import assert from "node:assert/strict";
import { describe, it } from "node:test";
import {
  FRAME_CATALOG,
  canonicalFrameId,
  findFrame,
  isKnownFrame,
} from "../src/frames.js";

describe("frame catalog", () => {
  it("lists six frames with the shop prices", () => {
    assert.deepEqual(
      FRAME_CATALOG.map((frame) => [frame.id, frame.price, frame.name]),
      [
        ["default_gray", 0, "Standard Grau"],
        ["stone", 100, "Stone"],
        ["honey_oak", 2000, "Honig & Blumen"],
        ["cherry_blossom", 2000, "Kirschblüte"],
        ["starry_sky", 5000, "Sternenhimmel"],
        ["mossy_forest", 10000, "Wald & Moos"],
      ],
    );
  });

  it("canonicalizes legacy ids and rejects unknown frames", () => {
    assert.equal(canonicalFrameId("default"), "default_gray");
    assert.equal(canonicalFrameId("  default_gray  "), "default_gray");
    assert.equal(isKnownFrame("starry_sky"), true);
    assert.equal(isKnownFrame("cherry_blossom"), true);
    assert.equal(isKnownFrame("nether"), false);
    assert.equal(findFrame("default")?.id, "default_gray");
    assert.equal(findFrame("nether"), undefined);
  });
});
