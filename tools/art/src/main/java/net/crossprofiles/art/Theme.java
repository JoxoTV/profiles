package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.List;

/**
 * Look of one frame: its palettes and three passes. {@link #behind} draws silhouettes outside the panel,
 * {@link #panel} the body with its border, and {@link #front} the decoration.
 */
abstract class Theme {

  /** Outer box of the panel, with five pixels of air around the slots. */
  static final int PX = 36;
  static final int PY = 17;
  static final int PW = 366;
  static final int PH = 246;
  /** Right and bottom edge of the panel. */
  static final int R = PX + PW;
  static final int B = PY + PH;
  /** Small scene below the portrait and the badge box. */
  static final Slot NOOK = new Slot(49, 137, 64, 16);

  final String id;
  final int outline;

  // Boxes. Tones: outline, shadow, fill, speck, rim.
  int[] well;
  int[] darkWell;

  // Plates. Tones: outline, shade, dark, base, light.
  int[] header;
  int[] button;
  int[] tab;
  int[] tabAlt;
  int[] gold = ramp("2a1608 7a4412 b06a1c d18f2c f2c65a");
  int[] fire = ramp("2a1008 7a2c12 b04a1c d1682c f29a5a");
  int[] water = ramp("0c1c26 1c4654 2c6a78 3c8a94 78c4c2");
  int[] green = ramp("0c200e 1e4a20 2f6e2c 449038 86c458");
  int[] red = ramp("260a0c 5e1a1c 8c2c28 b04434 e07c5a");
  int closeMark = rgb("f8e6c0");

  Theme(String id, String outline) {
    this.id = id;
    this.outline = rgb(outline);
  }

  static List<Theme> all() {
    return List.of(new PlainTheme(), new StoneTheme(), new ForestTheme(), new HoneyTheme(), new NightTheme(), new BlossomTheme(),
        new DesertTheme(), new SnowTheme(), new OceanTheme(), new NetherTheme(), new FireworksTheme(), new EndTheme(), new LeafTheme(), new EclipseTheme(),
        new PlanetTheme(), new SunflowerTheme(), new WindTheme());
  }

  /** Plain frames have no texture and no decoration. */
  boolean plain() {
    return false;
  }

  void behind(Canvas c, ArtRandom random) {
  }

  abstract void panel(Canvas c, ArtRandom random);

  void front(Canvas c, ArtRandom random) {
  }

  static void border(Canvas c, ArtRandom random, int[] tones) {
    Materials.beamAcross(c, random, PX, PY, PW, 8, tones);
    Materials.beamAcross(c, random, PX, B - 8, PW, 8, tones);
    Materials.beamDown(c, random, PX, PY + 6, 8, PH - 12, tones);
    Materials.beamDown(c, random, R - 8, PY + 6, 8, PH - 12, tones);
  }

  static void innerShadow(Canvas c, String color) {
    c.rect(PX + 8, PY + 8, PW - 16, 1, rgb(color));
    c.rect(PX + 8, PY + 8, 1, PH - 16, rgb(color));
  }
}
