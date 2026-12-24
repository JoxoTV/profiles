package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;

/**
 * Colors for the parts that Java draws on top of a frame texture: shop cards, small buttons,
 * and secondary text. They match the palettes of the themes in tools/art.
 */
public final class ProfilePalette {

  /** Four flat colors of a raised button. */
  public record Tones(int outline, int shade, int base, int light) {
  }

  /** One frame theme. */
  public record Theme(Tones button, int cardRim, int cardFill, int divider, int mutedText) {
  }

  public static final Tones DANGER = new Tones(0xFF260A0C, 0xFF5E1A1C, 0xFFB04434, 0xFFE07C5A);
  public static final Tones SUCCESS = new Tones(0xFF0C200E, 0xFF1E4A20, 0xFF3C8038, 0xFF86C458);
  public static final Tones BUY = new Tones(0xFF2A1608, 0xFF7A4412, 0xFFB87A22, 0xFFF2C65A);

  private static final Theme DEFAULT_GRAY = new Theme(
      new Tones(0xFF1C1C21, 0xFF37373F, 0xFF5C5C67, 0xFF7D7D89), 0xFF5F5F69, 0xFF222227, 0xFF46464F, 0xFFC4C4CC);
  private static final Theme STONE = new Theme(
      new Tones(0xFF16151B, 0xFF32313B, 0xFF5C5A68, 0xFF8A8896), 0xFF85838F, 0xFF1F1E26, 0xFF4A4957, 0xFFC4C3CE);
  private static final Theme MOSSY_FOREST = new Theme(
      new Tones(0xFF171008, 0xFF3A2B1B, 0xFF6A543A, 0xFF957C58), 0xFF7A6248, 0xFF1D140D, 0xFF54432F, 0xFFD6C6A4);
  private static final Theme HONEY_OAK = new Theme(
      new Tones(0xFF26120A, 0xFF6A381A, 0xFFAA6A32, 0xFFD89C58), 0xFFA8703A, 0xFF2C160D, 0xFF75462A, 0xFFECCB98);
  private static final Theme STARRY_SKY = new Theme(
      new Tones(0xFF0A0C26, 0xFF2A2E6C, 0xFF5058A4, 0xFF868ED4), 0xFF6A74C0, 0xFF0E1130, 0xFF363E84, 0xFFC0C6F4);
  private static final Theme CHERRY_BLOSSOM = new Theme(
      new Tones(0xFF240F1C, 0xFF602A44, 0xFF9C5872, 0xFFD08CA0), 0xFFB06A80, 0xFF281020, 0xFF6C3C54, 0xFFF4C4D0);

  private ProfilePalette() {
  }

  public static int rarity(BadgeCatalog.Rarity rarity) {
    return switch (rarity) {
      case COMMON -> 0xFFC4C8D0;
      case UNCOMMON -> 0xFF78E070;
      case RARE -> 0xFF6CB8FF;
      case EPIC -> 0xFFC890FF;
      case LEGENDARY -> 0xFFFFC040;
      case MYTHIC -> 0xFFFF8CE8;
      case UNIQUE -> 0xFF6CF0DC;
    };
  }

  public static Theme of(String frameId) {
    return switch (Catalog.FRAMES.canonical(frameId)) {
      case "stone" -> STONE;
      case "mossy_forest" -> MOSSY_FOREST;
      case "honey_oak" -> HONEY_OAK;
      case "starry_sky" -> STARRY_SKY;
      case "cherry_blossom" -> CHERRY_BLOSSOM;
      default -> DEFAULT_GRAY;
    };
  }
}
