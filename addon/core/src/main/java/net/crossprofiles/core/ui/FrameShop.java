package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Purchase and equip rules for frames and decorations, shared by the local store and the unit tests.
 */
public final class FrameShop {

  public static final class Outcome {
    public boolean ok;
    public String error;
    public int coins;
    public String equipped;
    public List<String> owned = new ArrayList<>();
  }

  private FrameShop() {
  }

  public static Outcome buy(List<String> owned, int coins, String frameId) {
    return buy(FrameCatalog.all(), copyOwned(owned), coins, FrameCatalog.canonical(frameId));
  }

  public static Outcome equip(List<String> owned, String frameId) {
    return equip(FrameCatalog.all(), copyOwned(owned), FrameCatalog.canonical(frameId));
  }

  public static Outcome buyDecoration(List<String> owned, int coins, String id) {
    return buy(DecorationCatalog.all(), DecorationCatalog.cleanOwned(owned), coins, id);
  }

  public static Outcome equipDecoration(List<String> owned, String id) {
    return equip(DecorationCatalog.all(), DecorationCatalog.cleanOwned(owned), id);
  }

  private static Outcome buy(List<FrameInfo> catalog, List<String> owned, int coins, String id) {
    Outcome outcome = new Outcome();
    outcome.coins = coins;
    outcome.owned = owned;
    FrameInfo item = find(catalog, id);
    if (item == null) {
      outcome.error = "unknown_frame";
    } else if (owned.contains(item.id)) {
      outcome.error = "already_owned";
    } else if (coins < item.price) {
      outcome.error = "insufficient_coins";
    } else {
      outcome.ok = true;
      outcome.coins = coins - item.price;
      outcome.owned.add(item.id);
      outcome.equipped = item.id;
    }
    return outcome;
  }

  private static Outcome equip(List<FrameInfo> catalog, List<String> owned, String id) {
    Outcome outcome = new Outcome();
    outcome.owned = owned;
    if (find(catalog, id) == null) {
      outcome.error = "unknown_frame";
    } else if (!owned.contains(id)) {
      outcome.error = "not_owned";
    } else {
      outcome.ok = true;
      outcome.equipped = id;
    }
    return outcome;
  }

  private static FrameInfo find(List<FrameInfo> catalog, String id) {
    for (FrameInfo item : catalog) {
      if (item.id.equals(id)) {
        return item;
      }
    }
    return null;
  }

  /**
   * Early versions gave every player the forest frame. Someone who never played with the addon cannot
   * have bought it, so that profile goes back to the gray frame.
   */
  public static boolean isOldGift(List<String> owned, long playtimeSeconds) {
    return playtimeSeconds == 0L && List.of(FrameCatalog.DEFAULT_ID, "mossy_forest").equals(copyOwned(owned));
  }

  private static List<String> copyOwned(List<String> owned) {
    List<String> copy = new ArrayList<>();
    copy.add(FrameCatalog.DEFAULT_ID);
    if (owned == null) {
      return copy;
    }
    for (String frameId : owned) {
      String canonical = FrameCatalog.canonical(frameId);
      if (FrameCatalog.known(canonical) && !copy.contains(canonical)) {
        copy.add(canonical);
      }
    }
    return copy;
  }
}
