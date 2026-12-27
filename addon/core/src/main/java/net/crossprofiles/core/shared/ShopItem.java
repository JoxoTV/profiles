package net.crossprofiles.core.shared;

/**
 * Something in a shop with its price in coins.
 *
 * @param season the only time in which it can be bought, or null if it is always there
 */
public record ShopItem(String id, int price, Season season) {

  /** Price of the things that nobody can buy, because they grow in the garden. */
  private static final int GROWN = -1;

  public ShopItem(String id, int price) {
    this(id, price, null);
  }

  /** Something that belongs to a player as soon as a rare flower blooms in their garden. */
  static ShopItem grown(String id) {
    return new ShopItem(id, GROWN, null);
  }

  public boolean grown() {
    return this.price == GROWN;
  }
}
