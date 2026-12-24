package net.crossprofiles.core.ui;

/**
 * Inner fill colors sampled from the aligned frame textures.
 * Java uses these when covering Edit pills, the Frames tab, and the own-profile comment box.
 * Gray and moss keep the original fa70e5a samples so that GUI look stays unchanged.
 */
public final class ProfilePalette {

  private ProfilePalette() {
  }

  public static int bioFill(String frameId) {
    return colors(frameId).bioFill;
  }

  public static int favoriteFill(String frameId) {
    return colors(frameId).favoriteFill;
  }

  public static int listFill(String frameId) {
    return colors(frameId).listFill;
  }

  public static int listBorder(String frameId) {
    return colors(frameId).listBorder;
  }

  public static int panelFill(String frameId) {
    return colors(frameId).panelFill;
  }

  public static int framesTabCover(String frameId) {
    return colors(frameId).framesTabCover;
  }

  public static int innerLine(String frameId) {
    return colors(frameId).innerLine;
  }

  public static int insetHighlight(String frameId) {
    return colors(frameId).insetHighlight;
  }

  public static int insetShadow(String frameId) {
    return colors(frameId).insetShadow;
  }

  private static Colors colors(String frameId) {
    String canonical = FrameCatalog.canonical(frameId);
    if ("mossy_forest".equals(canonical)) {
      return MOSSY_FOREST;
    }
    if ("honey_oak".equals(canonical)) {
      return HONEY_OAK;
    }
    if ("starry_sky".equals(canonical)) {
      return STARRY_SKY;
    }
    if ("cherry_blossom".equals(canonical)) {
      return CHERRY_BLOSSOM;
    }
    return DEFAULT_GRAY;
  }

  private static final class Colors {
    private final int bioFill;
    private final int favoriteFill;
    private final int listFill;
    private final int listBorder;
    private final int panelFill;
    private final int framesTabCover;
    private final int innerLine;
    private final int insetHighlight;
    private final int insetShadow;

    private Colors(
        int bioFill,
        int favoriteFill,
        int listFill,
        int listBorder,
        int panelFill,
        int framesTabCover,
        int innerLine,
        int insetHighlight,
        int insetShadow
    ) {
      this.bioFill = bioFill;
      this.favoriteFill = favoriteFill;
      this.listFill = listFill;
      this.listBorder = listBorder;
      this.panelFill = panelFill;
      this.framesTabCover = framesTabCover;
      this.innerLine = innerLine;
      this.insetHighlight = insetHighlight;
      this.insetShadow = insetShadow;
    }
  }

  private static final Colors DEFAULT_GRAY = new Colors(
      0xFF313139, 0xFF323239, 0xFF33333A, 0xFF87868F, 0xFF1B1A1E, 0xFF4A4952, 0xFF1A191D, 0xFF8A8994, 0xFF1A191D
  );
  private static final Colors MOSSY_FOREST = new Colors(
      0xFF2A231E, 0xFF2B231E, 0xFF2C241F, 0xFF605044, 0xFF120E0A, 0xFF3E342C, 0xFF120E0A, 0xFF8A7058, 0xFF120E0A
  );
  private static final Colors HONEY_OAK = new Colors(
      0xFF28211B, 0xFF28211B, 0xFF28211B, 0xFF7C5E3C, 0xFF0F0C07, 0xFF362B25, 0xFF382C25, 0xFF3A2F28, 0xFF0C0905
  );
  private static final Colors STARRY_SKY = new Colors(
      0xFF0C1127, 0xFF0C1127, 0xFF0C1127, 0xFF2C2F52, 0xFF06091A, 0xFF131422, 0xFF0D1228, 0xFF2C2F52, 0xFF020614
  );
  private static final Colors CHERRY_BLOSSOM = new Colors(
      0xFF24171E, 0xFF241720, 0xFF24171E, 0xFF7A5542, 0xFF100A0C, 0xFF100B0C, 0xFF241720, 0xFF7A5542, 0xFF160C0E
  );
}
