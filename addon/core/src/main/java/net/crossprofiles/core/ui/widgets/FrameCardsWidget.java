package net.crossprofiles.core.ui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.ui.FrameCatalog;
import net.crossprofiles.core.ui.GuiDraw;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;
import net.labymod.api.util.I18n;

/**
 * Three equal frame cards drawn directly in the recessed list panel.
 * No scroll container is used, because the catalog only has three frames.
 */
@AutoWidget
public class FrameCardsWidget extends SimpleWidget {

  private final List<FrameInfo> frames = new ArrayList<>();
  private float scale = 1.0F;

  public void frames(List<FrameInfo> frames) {
    this.frames.clear();
    List<FrameInfo> known = FrameCatalog.onlyKnown(frames);
    for (FrameInfo frame : known) {
      this.frames.add(frame);
    }
  }

  public void scale(float scale) {
    this.scale = scale <= 0.0F ? 1.0F : scale;
  }

  public int cardCount() {
    return this.frames.size();
  }

  public FrameInfo card(int index) {
    return this.frames.get(index);
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (!this.isVisible() || this.frames.isEmpty()) {
      return;
    }
    Bounds bounds = this.bounds();
    float gap = 4.0F * this.scale;
    float cardW = (bounds.getWidth() - gap * (this.frames.size() + 1)) / this.frames.size();
    float cardH = bounds.getHeight() - gap * 2.0F;
    for (int i = 0; i < this.frames.size(); i++) {
      FrameInfo frame = this.frames.get(i);
      float x = bounds.getX() + gap + i * (cardW + gap);
      float y = bounds.getY() + gap;
      GuiDraw.rect(context, x, y, cardW, cardH, 0x66101010);
      GuiDraw.rect(context, x, y, cardW, 1.0F, 0xFF3A3A3A);
      GuiDraw.rect(context, x, y + cardH - 1.0F, cardW, 1.0F, 0xFF3A3A3A);
      GuiDraw.rect(context, x, y, 1.0F, cardH, 0xFF3A3A3A);
      GuiDraw.rect(context, x + cardW - 1.0F, y, 1.0F, cardH, 0xFF3A3A3A);
      String title = this.frameName(frame);
      GuiDraw.centered(context, title, x + 2.0F, y + 1.0F, cardW - 4.0F, 12.0F * this.scale, 0xFFFFFFFF, 0.75F * this.scale);
      int swatch = FrameCatalog.argb(frame.id);
      float swatchW = Math.max(18.0F, cardW - 16.0F * this.scale);
      float swatchX = x + (cardW - swatchW) / 2.0F;
      float swatchY = y + 14.0F * this.scale;
      GuiDraw.rect(context, swatchX, swatchY, swatchW, 6.0F * this.scale, swatch);
      GuiDraw.rect(context, swatchX, swatchY, swatchW, 1.0F, 0x66FFFFFF);
    }
    super.renderWidget(context);
  }

  private String frameName(FrameInfo frame) {
    String key = "profiles.frame." + FrameCatalog.canonical(frame.id);
    if (I18n.has(key)) {
      return I18n.translate(key);
    }
    return frame.name;
  }
}
