package net.crossprofiles.core.ui;

import net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags;
import net.labymod.api.client.gui.screen.ScreenContext;

/**
 * Shared pixel-art drawing helpers. Text positions use the live font width and
 * line height so labels stay centered when the GUI scale changes.
 */
public final class GuiDraw {

  private GuiDraw() {
  }

  public static float lineHeight(ScreenContext context) {
    float height = context.canvas().getLineHeight();
    return height < 1.0F ? 9.0F : height;
  }

  public static float fitScale(ScreenContext context, String text, float maxWidth, float start) {
    if (text == null || text.isEmpty() || maxWidth <= 1.0F) {
      return start;
    }
    float scale = start;
    while (scale > 0.55F && context.canvas().getTextWidth(text) * scale > maxWidth) {
      scale -= 0.05F;
    }
    return scale;
  }

  public static void centered(
      ScreenContext context,
      String text,
      float x,
      float y,
      float width,
      float height,
      int color,
      float textScale
  ) {
    centered(context, text, x, y, width, height, color, textScale, 0.0F);
  }

  public static void centered(
      ScreenContext context,
      String text,
      float x,
      float y,
      float width,
      float height,
      int color,
      float textScale,
      float yNudge
  ) {
    if (text == null || text.isEmpty() || width <= 1.0F || height <= 1.0F) {
      return;
    }
    float fitted = fitScale(context, text, width - 2.0F, textScale);
    float textWidth = context.canvas().getTextWidth(text) * fitted;
    float textHeight = lineHeight(context) * fitted;
    float textX = x + Math.max(0.0F, (width - textWidth) / 2.0F);
    float textY = y + (height - textHeight) / 2.0F + yNudge;
    context.canvas().submitText(text, textX, textY, color, fitted, FontFlags.SHADOW);
  }

  public static void iconText(
      ScreenContext context,
      net.labymod.api.client.gui.icon.Icon icon,
      float iconWidth,
      float iconHeight,
      String text,
      float x,
      float y,
      float width,
      float height,
      int color,
      float textScale,
      float gap
  ) {
    iconText(context, icon, iconWidth, iconHeight, text, x, y, width, height, color, textScale, gap, 0.0F);
  }

  public static void iconText(
      ScreenContext context,
      net.labymod.api.client.gui.icon.Icon icon,
      float iconWidth,
      float iconHeight,
      String text,
      float x,
      float y,
      float width,
      float height,
      int color,
      float textScale,
      float gap,
      float iconShift
  ) {
    iconText(context, icon, iconWidth, iconHeight, text, x, y, width, height, color, textScale, gap, iconShift, 0.0F, 0.0F, 1.5F * (gap <= 0.0F ? 1.0F : gap / 5.0F));
  }

  public static void iconText(
      ScreenContext context,
      net.labymod.api.client.gui.icon.Icon icon,
      float iconWidth,
      float iconHeight,
      String text,
      float x,
      float y,
      float width,
      float height,
      int color,
      float textScale,
      float gap,
      float iconShiftX,
      float iconShiftY,
      float textShiftX,
      float textShiftY
  ) {
    if (width <= 1.0F || height <= 1.0F) {
      return;
    }
    // gap is 5 GUI pixels times the profile scale, so 8 GUI pixels stays a
    // 7–8px left inset after the profile is scaled down on a small screen.
    float unit = gap <= 0.0F ? 1.0F : gap / 5.0F;
    float inset = 8.0F * unit;
    float iconX = x + inset + iconShiftX;
    float iconY = y + (height - iconHeight) / 2.0F + iconShiftY;
    if (icon != null) {
      context.canvas().submitIcon(icon, iconX, iconY, iconWidth, iconHeight);
    }
    // Text layout stays independent of icon-only shifts.
    float textX = x + inset + iconWidth + Math.max(3.0F, gap) + textShiftX;
    float textW = Math.max(8.0F, x + width - (x + inset + iconWidth + Math.max(3.0F, gap)) - 4.0F);
    if (text != null && !text.isEmpty()) {
      centered(context, text, textX, y, textW, height, color, textScale, textShiftY);
    }
  }

  public static void left(
      ScreenContext context,
      String text,
      float x,
      float y,
      float height,
      int color,
      float textScale
  ) {
    if (text == null || text.isEmpty()) {
      return;
    }
    float textHeight = lineHeight(context) * textScale;
    float textY = y + (height - textHeight) / 2.0F;
    context.canvas().submitText(text, x, textY, color, textScale, FontFlags.SHADOW);
  }

  public static void glow(ScreenContext context, float x, float y, float width, float height, boolean hovered, boolean pressed, boolean active) {
    // Hover used to draw a white 1px rim. Live testing asked for no hover box at all.
  }

  public static void rect(ScreenContext context, float x, float y, float width, float height, int color) {
    if (width <= 0.0F || height <= 0.0F) {
      return;
    }
    // LabyMod 4 ScreenCanvas.submitAbsoluteRect(left, top, right, bottom, color).
    // Passing width/height makes right=width and bottom=height, which stretches
    // a 1px edge from the widget back to the top-left of the screen.
    context.canvas().submitAbsoluteRect(x, y, x + width, y + height, color);
  }
}
