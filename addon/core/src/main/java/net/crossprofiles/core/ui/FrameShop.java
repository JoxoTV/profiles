package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;

/**
 * Pure purchase and equip rules shared by the offline preview store and unit tests.
 */
public final class FrameShop {

  public static final class Outcome {
    public boolean ok;
    public String error;
    public int coins;
    public String equippedFrame;
    public List<String> ownedFrames = new ArrayList<>();
  }

  private FrameShop() {
  }

  public static Outcome buy(List<String> owned, int coins, String frameId) {
    Outcome outcome = new Outcome();
    outcome.coins = coins;
    outcome.ownedFrames = copyOwned(owned);
    if (!FrameCatalog.known(frameId)) {
      outcome.error = "unknown_frame";
      return outcome;
    }
    FrameInfo frame = FrameCatalog.byId(frameId);
    if (FrameCatalog.owns(outcome.ownedFrames, frame.id)) {
      outcome.error = "already_owned";
      return outcome;
    }
    if (coins < frame.price) {
      outcome.error = "insufficient_coins";
      return outcome;
    }
    outcome.ok = true;
    outcome.coins = coins - frame.price;
    outcome.ownedFrames.add(frame.id);
    outcome.equippedFrame = frame.id;
    return outcome;
  }

  public static Outcome equip(List<String> owned, String frameId) {
    Outcome outcome = new Outcome();
    outcome.ownedFrames = copyOwned(owned);
    String canonical = FrameCatalog.canonical(frameId);
    if (!FrameCatalog.known(canonical)) {
      outcome.error = "unknown_frame";
      return outcome;
    }
    if (!FrameCatalog.owns(outcome.ownedFrames, canonical)) {
      outcome.error = "not_owned";
      return outcome;
    }
    outcome.ok = true;
    outcome.equippedFrame = canonical;
    return outcome;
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
