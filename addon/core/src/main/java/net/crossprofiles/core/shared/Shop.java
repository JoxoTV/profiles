package net.crossprofiles.core.shared;

import java.util.List;

/** Rules for buying things and for putting them on. */
public final class Shop {

  /**
   * What a player has afterwards. If it did not work, {@code error} holds the reason and everything stays as it was.
   */
  public record Outcome(String error, int coins, List<String> owned, String equipped) {

    public boolean ok() {
      return this.error == null;
    }
  }

  /** From this price on, the addon asks again before it buys something. */
  private static final int ASK_FROM = 1_000;

  private Shop() {
  }

  public static boolean asksFirst(ShopItem item) {
    return item.price() >= ASK_FROM;
  }

  /** A bought item is put on at once. */
  public static Outcome buy(Catalog catalog, List<String> stored, int coins, String id) {
    List<String> owned = catalog.cleanOwned(stored);
    ShopItem item = catalog.find(id);
    if (item == null) {
      return new Outcome("unknown_frame", coins, owned, null);
    }
    if (owned.contains(item.id())) {
      return new Outcome("already_owned", coins, owned, null);
    }
    if (item.grown()) {
      return new Outcome("only_grown", coins, owned, null);
    }
    if (coins < item.price()) {
      return new Outcome("insufficient_coins", coins, owned, null);
    }
    owned.add(item.id());
    return new Outcome(null, coins - item.price(), owned, item.id());
  }

  public static Outcome equip(Catalog catalog, List<String> stored, int coins, String id) {
    List<String> owned = catalog.cleanOwned(stored);
    ShopItem item = catalog.find(id);
    if (item == null) {
      return new Outcome("unknown_frame", coins, owned, null);
    }
    if (!owned.contains(item.id())) {
      return new Outcome("not_owned", coins, owned, null);
    }
    return new Outcome(null, coins, owned, item.id());
  }
}
