package net.crossprofiles.core.shared;

import java.util.Arrays;

/** Prices of a comment. Every 5 coins move the reputation by 1, or by -1 when the comment is negative. */
public final class CommentEconomy {

  /** From cheap to expensive. */
  public static final int[] TIERS = {5, 20, 50, 100, 500};

  private CommentEconomy() {
  }

  public static boolean validTier(int coinCost) {
    return Arrays.binarySearch(TIERS, coinCost) >= 0;
  }

  public static int repDelta(int coinCost, boolean negative) {
    int magnitude = Math.max(0, coinCost) / 5;
    return negative ? -magnitude : magnitude;
  }
}
