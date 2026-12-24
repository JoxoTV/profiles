package net.crossprofiles.core.ui.widgets;

import net.crossprofiles.core.ui.GuiDraw;
import net.crossprofiles.core.ui.GuiTextures;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.key.MouseButton;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.action.Pressable;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;

/**
 * Pixel-art button. Overlay styles sit on a painted frame slot and add a centered
 * label plus a soft glow while hovered. Other styles keep their own textures.
 */
@AutoWidget
public class PixelButtonWidget extends SimpleWidget {

  public enum Style {
    NORMAL,
    ACCENT,
    TAB,
    GOLD,
    CLOSE,
    OVERLAY,
    OVERLAY_ACTIVE,
    EQUIPPED
  }

  private final String label;
  private final Style style;
  private final Pressable pressable;
  private boolean pressed;

  public PixelButtonWidget(String label, Style style, Pressable pressable) {
    this.label = label == null ? "" : label;
    this.style = style;
    this.pressable = pressable;
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (!this.isVisible()) {
      return;
    }
    Bounds bounds = this.bounds();
    float x = bounds.getX();
    float y = bounds.getY();
    float w = bounds.getWidth();
    float h = bounds.getHeight();
    if (w <= 1.0F || h <= 1.0F) {
      return;
    }
    if (!this.overlay()) {
      float drawY = y;
      if (this.pressed) {
        drawY += 1.0F;
      }
      context.canvas().submitIcon(this.texture(), x, drawY, w, h);
      y = drawY;
    }
    if (!this.label.isEmpty()) {
      int color = this.style == Style.GOLD ? 0xFF3A2A10 : 0xFFFFFFFF;
      GuiDraw.centered(context, this.label, x, y, w, h, color, 1.0F);
    }
  }

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button != null && button.isLeft() && this.isHovered() && this.pressable != null) {
      this.pressed = true;
      Laby.labyAPI().minecraft().sounds().playButtonPress();
      this.pressable.press();
      return true;
    }
    return super.mouseClicked(mouse, button);
  }

  @Override
  public boolean mouseReleased(MutableMouse mouse, MouseButton button) {
    this.pressed = false;
    return super.mouseReleased(mouse, button);
  }

  private boolean overlay() {
    return this.style == Style.OVERLAY || this.style == Style.OVERLAY_ACTIVE || this.style == Style.EQUIPPED;
  }

  private Icon texture() {
    if (this.style == Style.CLOSE) {
      return GuiTextures.icon(this.isHovered() || this.pressed ? "btn_close_hover.png" : "btn_close_normal.png");
    }
    if (this.style == Style.ACCENT) {
      if (this.pressed) {
        return GuiTextures.icon("btn_active.png");
      }
      return GuiTextures.icon(this.isHovered() ? "btn_accent_hover.png" : "btn_accent_normal.png");
    }
    if (this.style == Style.TAB) {
      return GuiTextures.icon(this.isHovered() || this.pressed ? "btn_tab_hover.png" : "btn_tab.png");
    }
    if (this.style == Style.GOLD) {
      if (this.pressed) {
        return GuiTextures.icon("btn_active.png");
      }
      return GuiTextures.icon(this.isHovered() ? "btn_gold_hover.png" : "btn_gold.png");
    }
    if (this.pressed) {
      return GuiTextures.icon("btn_active.png");
    }
    return GuiTextures.icon("btn_normal.png");
  }
}
