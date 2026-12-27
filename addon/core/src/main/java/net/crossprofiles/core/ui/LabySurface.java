package net.crossprofiles.core.ui;

import net.labymod.api.Laby;
import net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.screen.ScreenContext;

/** Draws the profile through LabyMod's screen canvas. */
final class LabySurface implements Surface {

  interface Heads {
    Icon icon(String uuid, String username, boolean self);
  }

  private ScreenContext context;
  private final Heads heads;
  private boolean pixelFont;

  LabySurface(Heads heads) {
    this.heads = heads;
  }

  /** Has to be called at the start of every render pass. */
  void begin(ScreenContext context) {
    this.context = context;
  }

  /** LabyMod can replace the Minecraft font with a smooth one. The profile always keeps the pixel font. */
  void drawWithPixelFont(Runnable drawing) {
    Laby.references().textRendererProvider().forceVanillaFont(true, () -> {
      this.pixelFont = true;
      try {
        drawing.run();
      } finally {
        this.pixelFont = false;
      }
    });
  }

  /** Before the first render pass there is no font to measure. */
  boolean ready() {
    return this.context != null;
  }

  @Override
  public void texture(String file, float x, float y, float width, float height) {
    this.icon(GuiTextures.icon(file), x, y, width, height);
  }

  @Override
  public void sprite(String file, int index, int count, int pixels, float x, float y, float width, float height) {
    this.icon(GuiTextures.sprite(file, index, count, pixels), x, y, width, height);
  }

  @Override
  public void part(String file, int sheetWidth, int sheetHeight, int left, int top, int pixelsWide, int pixelsHigh, float x, float y, float width, float height, int color) {
    Icon icon = GuiTextures.part(file, sheetWidth, sheetHeight, left, top, pixelsWide, pixelsHigh);
    icon.setHoverOffset(0, 0);
    this.context.canvas().submitIcon(icon, x, y, width, height, false, color);
  }

  @Override
  public void head(String uuid, String username, boolean self, float x, float y, float width, float height) {
    this.icon(this.heads.icon(uuid, username, self), x, y, width, height);
  }

  private void icon(Icon icon, float x, float y, float width, float height) {
    if (icon == null) {
      return;
    }
    // hovered=false and no hover offset: a mouse-over must never swap the texture.
    icon.setHoverOffset(0, 0);
    this.context.canvas().submitIcon(icon, x, y, width, height, false, 0xFFFFFFFF);
  }

  @Override
  public void rect(float x, float y, float width, float height, int color) {
    // submitAbsoluteRect takes left, top, right, bottom.
    this.context.canvas().submitAbsoluteRect(x, y, x + width, y + height, color);
  }

  @Override
  public void text(String text, float x, float y, int color, float scale) {
    // Text only stands on whole pixels of its own font, which moves it by up to a pixel. So the place itself moves instead.
    this.context.pushStack();
    this.context.translate(x, y, 0.0F);
    this.context.canvas().submitText(text, 0.0F, 0.0F, color, scale, FontFlags.SHADOW);
    this.context.popStack();
  }

  @Override
  public float textWidth(String text) {
    if (this.pixelFont) {
      return this.context.canvas().getTextWidth(text);
    }
    // Clicks and key presses measure text outside of drawing. They need the same font.
    float[] width = {0.0F};
    this.drawWithPixelFont(() -> width[0] = this.context.canvas().getTextWidth(text));
    return width[0];
  }

  @Override
  public void pushClip(float x, float y, float width, float height) {
    this.context.canvas().scissor().push(x, y, width, height);
  }

  @Override
  public void popClip() {
    this.context.canvas().scissor().pop();
  }
}
