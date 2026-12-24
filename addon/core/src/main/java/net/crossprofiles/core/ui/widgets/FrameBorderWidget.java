package net.crossprofiles.core.ui.widgets;

import net.crossprofiles.core.ui.FrameCatalog;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;

/**
 * Draws a Minecraft-style beveled pixel frame around the whole profile modal.
 * The equipped frame changes the outer border and the inner accent line.
 */
@AutoWidget
public class FrameBorderWidget extends SimpleWidget {

  private String frameId = "default";

  public void frameId(String frameId) {
    this.frameId = frameId == null ? "default" : frameId;
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (this.isVisible()) {
      this.drawFrame(context);
    }
    super.renderWidget(context);
  }

  private void drawFrame(ScreenContext context) {
    Bounds bounds = this.bounds();
    float x = bounds.getX();
    float y = bounds.getY();
    float w = bounds.getWidth();
    float h = bounds.getHeight();
    if (w < 8 || h < 8) {
      return;
    }

    int accent = FrameCatalog.argb(this.frameId);
    int highlight = lighten(accent, 0.45F);
    int shadow = darken(accent, 0.45F);
    int outer = 0xFF0A0A0A;
    int inner = 0xFF050505;

    this.rect(context, x, y, w, 2, outer);
    this.rect(context, x, y + h - 2, w, 2, outer);
    this.rect(context, x, y, 2, h, outer);
    this.rect(context, x + w - 2, y, 2, h, outer);

    if ("rainbow".equals(this.frameId)) {
      this.rect(context, x + 2, y + 2, w - 4, 2, 0xFFFF4F4F);
      this.rect(context, x + w - 4, y + 2, 2, h - 4, 0xFFFFC14F);
      this.rect(context, x + 2, y + h - 4, w - 4, 2, 0xFF4FFFB0);
      this.rect(context, x + 2, y + 2, 2, h - 4, 0xFF4FC3FF);
    } else {
      this.rect(context, x + 2, y + 2, w - 4, 2, highlight);
      this.rect(context, x + 2, y + 2, 2, h - 4, highlight);
      this.rect(context, x + 2, y + h - 4, w - 4, 2, shadow);
      this.rect(context, x + w - 4, y + 2, 2, h - 4, shadow);
    }

    this.rect(context, x + 4, y + 4, w - 8, 1, accent);
    this.rect(context, x + 4, y + h - 5, w - 8, 1, accent);
    this.rect(context, x + 4, y + 4, 1, h - 8, accent);
    this.rect(context, x + w - 5, y + 4, 1, h - 8, accent);

    this.rect(context, x + 5, y + 5, w - 10, 1, inner);
    this.rect(context, x + 5, y + h - 6, w - 10, 1, inner);
    this.rect(context, x + 5, y + 5, 1, h - 10, inner);
    this.rect(context, x + w - 6, y + 5, 1, h - 10, inner);

    this.corner(context, x + 2, y + 2, highlight);
    this.corner(context, x + w - 5, y + 2, highlight);
    this.corner(context, x + 2, y + h - 5, shadow);
    this.corner(context, x + w - 5, y + h - 5, shadow);
  }

  private void corner(ScreenContext context, float x, float y, int color) {
    this.rect(context, x, y, 3, 3, color);
  }

  private void rect(ScreenContext context, float x, float y, float w, float h, int color) {
    if (w <= 0 || h <= 0) {
      return;
    }
    net.crossprofiles.core.ui.GuiDraw.rect(context, x, y, w, h, color);
  }

  private static int lighten(int argb, float amount) {
    int r = (argb >> 16) & 0xFF;
    int g = (argb >> 8) & 0xFF;
    int b = argb & 0xFF;
    r = Math.min(255, r + Math.round((255 - r) * amount));
    g = Math.min(255, g + Math.round((255 - g) * amount));
    b = Math.min(255, b + Math.round((255 - b) * amount));
    return 0xFF000000 | (r << 16) | (g << 8) | b;
  }

  private static int darken(int argb, float amount) {
    int r = Math.round(((argb >> 16) & 0xFF) * (1.0F - amount));
    int g = Math.round(((argb >> 8) & 0xFF) * (1.0F - amount));
    int b = Math.round((argb & 0xFF) * (1.0F - amount));
    return 0xFF000000 | (r << 16) | (g << 8) | b;
  }
}
