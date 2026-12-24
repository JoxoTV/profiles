package net.crossprofiles.core.client;

/**
 * Comment coin tiers and the matching reputation delta.
 * Each 5 coins move reputation by 1, or by -1 when the comment is negative.
 */
public final class CommentEconomy {

  public static final int[] TIERS = {5, 20, 50, 100, 500};

  private CommentEconomy() {
  }

  public static boolean validTier(int coinCost) {
    for (int i = 0; i < TIERS.length; i++) {
      if (TIERS[i] == coinCost) {
        return true;
      }
    }
    return false;
  }

  public static int repDelta(int coinCost, boolean negative) {
    int magnitude = Math.max(0, coinCost) / 5;
    return negative ? -magnitude : magnitude;
  }
}
