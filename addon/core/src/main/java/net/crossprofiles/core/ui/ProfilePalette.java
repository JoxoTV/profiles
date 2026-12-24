package net.crossprofiles.core.ui;

/**
 * Inner fill colors sampled from the three aligned frame textures.
 * Java uses these when covering Edit pills and the Frames tab.
 */
public final class ProfilePalette {

  private ProfilePalette() {
  }

  public static int bioFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2A231E;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF32251A;
    }
    return 0xFF313139;
  }

  public static int favoriteFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2B231E;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF33261A;
    }
    return 0xFF323239;
  }

  public static int listFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2C241F;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF34261B;
    }
    return 0xFF33333A;
  }

  public static int listBorder(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF605044;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF73553C;
    }
    return 0xFF87868F;
  }

  public static int panelFill(String frameId) {
    if ("mossy_forest".equals(frameId) || "honey_oak".equals(frameId)) {
      return 0xFF120E0A;
    }
    return 0xFF1B1A1E;
  }

  public static int framesTabCover(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF3E342C;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF4B3727;
    }
    return 0xFF4A4952;
  }

  public static int innerLine(String frameId) {
    if ("mossy_forest".equals(frameId) || "honey_oak".equals(frameId)) {
      return 0xFF120E0A;
    }
    return 0xFF1A191D;
  }

  public static int insetHighlight(String frameId) {
    return "default_gray".equals(frameId) ? 0xFF8A8994 : 0xFF8A7058;
  }

  public static int insetShadow(String frameId) {
    return "default_gray".equals(frameId) ? 0xFF1A191D : 0xFF120E0A;
  }
}
