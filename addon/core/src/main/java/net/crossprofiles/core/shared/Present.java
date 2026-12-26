package net.crossprofiles.core.shared;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.crossprofiles.core.shared.ProfileModels.Wardrobe;

/** One thing from a shop that somebody wishes for or gives away. */
public record Present(Catalog catalog, ShopItem item) {

  /** Longest list of wishes. */
  public static final int MAX_WISHES = 8;
  /** Presents that a player can give away on one day. */
  public static final int PER_DAY = 5;

  /** Its short form, for example frames/stone. */
  public String key() {
    return this.catalog.name().toLowerCase(Locale.ROOT) + "/" + this.item.id();
  }

  /** The thing with this short form, or null for an unknown one and for everything that is free. */
  public static Present of(String key) {
    for (Catalog catalog : Catalog.values()) {
      String shop = catalog.name().toLowerCase(Locale.ROOT) + "/";
      ShopItem item = key != null && key.startsWith(shop) ? catalog.find(key.substring(shop.length())) : null;
      if (item != null && item.price() > 0) {
        return new Present(catalog, item);
      }
    }
    return null;
  }

  /** The wishes that make sense: known things that the player does not own yet, and each of them once. */
  public static List<String> cleanWishes(List<String> wishes, Wardrobe wardrobe) {
    List<String> clean = new ArrayList<>();
    for (String wish : wishes == null ? List.<String>of() : wishes) {
      Present present = of(wish);
      if (present != null && clean.size() < MAX_WISHES && !clean.contains(present.key()) && !present.owned(wardrobe)) {
        clean.add(present.key());
      }
    }
    return clean;
  }

  public boolean owned(Wardrobe wardrobe) {
    return this.catalog.owns(wardrobe.owned(this.catalog), this.item.id());
  }

  /** Everything that can be given to a player today. Their wishes come first. */
  public static List<Present> offered(List<String> wishes, Wardrobe wardrobe, LocalDate day, Map<String, Boolean> seasons) {
    List<Present> wished = new ArrayList<>();
    List<Present> others = new ArrayList<>();
    for (Catalog catalog : Catalog.values()) {
      for (ShopItem item : catalog.items()) {
        Present present = new Present(catalog, item);
        if (item.price() > 0 && Season.open(item.season(), day, seasons) && !present.owned(wardrobe)) {
          (wishes != null && wishes.contains(present.key()) ? wished : others).add(present);
        }
      }
    }
    wished.addAll(others);
    return wished;
  }
}
