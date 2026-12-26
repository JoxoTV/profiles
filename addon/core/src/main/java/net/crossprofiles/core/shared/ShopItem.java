package net.crossprofiles.core.shared;

/**
 * Something in a shop with its price in coins.
 *
 * @param season the only time in which it can be bought, or null if it is always there
 */
public record ShopItem(String id, int price, Season season) {

  public ShopItem(String id, int price) {
    this(id, price, null);
  }
}
