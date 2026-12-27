package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The two shops with everything they sell, sorted by price. The first item is free and belongs to everybody.
 * Playing for one hour earns 60 coins, so the most expensive things are a goal for many weeks.
 */
public enum Catalog {
  /** Looks of the profile card. */
  FRAMES(
      new ShopItem("default_gray", 0),
      new ShopItem("stone", 100),
      new ShopItem("honey_oak", 2000),
      new ShopItem("cherry_blossom", 2000),
      new ShopItem("desert", 3000),
      new ShopItem("snow", 3000),
      new ShopItem("sunflower", 4000),
      new ShopItem("wind", 4500),
      new ShopItem("starry_sky", 5000),
      new ShopItem("ocean", 5000),
      new ShopItem("autumn", 6000),
      new ShopItem("nether", 7500),
      new ShopItem("fireworks", 8000, Season.NEW_YEAR),
      new ShopItem("planets", 8500),
      new ShopItem("eclipse", 9000),
      new ShopItem("mossy_forest", 10000),
      new ShopItem("the_end", 10000)
  ),
  /** Animations around the player head. */
  DECORATIONS(
      new ShopItem("none", 0),
      new ShopItem("leaves", 500),
      new ShopItem("autumn", 1000),
      new ShopItem("cat", 1500),
      new ShopItem("halo", 2000),
      new ShopItem("water", 2500),
      new ShopItem("santa", 2500, Season.CHRISTMAS),
      new ShopItem("party", 2500, Season.NEW_YEAR),
      new ShopItem("bunny", 2500, Season.EASTER),
      new ShopItem("tulips", 2500),
      new ShopItem("snowfall", 3000),
      new ShopItem("sunflower", 3000),
      new ShopItem("reef", 3500),
      new ShopItem("maple", 3500),
      new ShopItem("kasa", 4000),
      new ShopItem("pharaoh", 4500),
      new ShopItem("wind", 4500),
      new ShopItem("clouds", 5000),
      new ShopItem("leafcat", 5500),
      new ShopItem("storm", 6000),
      new ShopItem("fire", 6500),
      new ShopItem("rockets", 7000, Season.NEW_YEAR),
      new ShopItem("planets", 7000),
      new ShopItem("terrarium", 7500),
      new ShopItem("eclipse", 8000),
      new ShopItem("suit", 10000),
      new ShopItem("dragon", 10000),
      ShopItem.grown("vines"),
      ShopItem.grown("butterflies"),
      ShopItem.grown("blossoms")
  );

  /** Early versions saved the free frame under this name. */
  private static final String OLD_FREE_ID = "default";

  private final List<ShopItem> items;

  Catalog(ShopItem... items) {
    this.items = List.of(items);
  }

  public List<ShopItem> items() {
    return this.items;
  }

  /** What a player sees in the shop today: everything that can be bought, and everything that they already own. */
  public List<ShopItem> forSale(List<String> owned, LocalDate day, Map<String, Boolean> seasons) {
    List<ShopItem> shown = new ArrayList<>();
    for (ShopItem item : this.items) {
      if (!item.grown() && Season.open(item.season(), day, seasons) || owned != null && owned.contains(item.id())) {
        shown.add(item);
      }
    }
    return shown;
  }

  /** Whether somebody owns everything that is always in the shop. */
  public boolean complete(List<String> owned) {
    for (ShopItem item : this.items) {
      if (item.season() == null && !item.grown() && !this.owns(owned, item.id())) {
        return false;
      }
    }
    return true;
  }

  public List<String> ids() {
    List<String> ids = new ArrayList<>();
    for (ShopItem item : this.items) {
      ids.add(item.id());
    }
    return ids;
  }

  public String freeId() {
    return this.items.get(0).id();
  }

  /** The item with this id, or null if the shop does not know it. */
  public ShopItem find(String id) {
    String wanted = id == null ? "" : id.trim();
    if (wanted.equals(OLD_FREE_ID)) {
      return this.items.get(0);
    }
    for (ShopItem item : this.items) {
      if (item.id().equals(wanted)) {
        return item;
      }
    }
    return null;
  }

  /** Unknown and missing ids count as the free item. */
  public String canonical(String id) {
    ShopItem item = this.find(id);
    return item == null ? this.freeId() : item.id();
  }

  /** What a player owns: known ids without duplicates, starting with the free one. */
  public List<String> cleanOwned(List<String> stored) {
    List<String> owned = new ArrayList<>(List.of(this.freeId()));
    if (stored != null) {
      for (String id : stored) {
        ShopItem item = this.find(id);
        if (item != null && !owned.contains(item.id())) {
          owned.add(item.id());
        }
      }
    }
    return owned;
  }

  /** Like {@link #cleanOwned(List)}, but the founder can try on everything without buying it. */
  public List<String> cleanOwned(List<String> stored, String username) {
    return RankCatalog.isFounderAccount(username) ? this.ids() : this.cleanOwned(stored);
  }

  public boolean owns(List<String> stored, String id) {
    return this.cleanOwned(stored).contains(this.canonical(id));
  }
}
