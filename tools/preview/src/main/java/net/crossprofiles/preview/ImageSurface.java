package net.crossprofiles.preview;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Deque;
import net.crossprofiles.core.ui.Surface;

/** Draws into an image instead of the game. */
final class ImageSurface implements Surface {

  private final Graphics2D g;
  private final Assets assets;
  /** Monitor pixels per pixel of the profile, like the GUI scale in the game. */
  private final int scale;
  private final Deque<Shape> clips = new ArrayDeque<>();

  ImageSurface(Graphics2D g, Assets assets, int scale) {
    this.g = g;
    this.assets = assets;
    this.scale = scale;
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
  }

  private void image(BufferedImage image, int sx, int sy, int sw, int sh, float x, float y, float w, float h, int color) {
    if (color != 0xFFFFFFFF) {
      this.image(tinted(image, sx, sy, sw, sh, color), 0, 0, sw, sh, x, y, w, h, 0xFFFFFFFF);
      return;
    }
    int left = Math.round(x * this.scale);
    int top = Math.round(y * this.scale);
    this.g.drawImage(image, left, top, left + Math.round(w * this.scale), top + Math.round(h * this.scale), sx, sy, sx + sw, sy + sh, null);
  }

  // Pictures in their own colors, as the pictures for the store need them.

  void texture(String file, float x, float y, float width, float height) {
    this.texture(file, x, y, width, height, 0xFFFFFFFF);
  }

  void sprite(String file, int index, int count, int pixels, float x, float y, float width, float height) {
    this.sprite(file, index, count, pixels, x, y, width, height, 0xFFFFFFFF);
  }

  void head(String uuid, String username, boolean self, float x, float y, float width, float height) {
    this.head(uuid, username, self, x, y, width, height, 0xFFFFFFFF);
  }

  /** Every channel of the picture times the same one of the color. */
  private static BufferedImage tinted(BufferedImage sheet, int left, int top, int wide, int high, int color) {
    BufferedImage part = new BufferedImage(wide, high, BufferedImage.TYPE_INT_ARGB);
    for (int py = 0; py < high; py++) {
      for (int px = 0; px < wide; px++) {
        int pixel = sheet.getRGB(left + px, top + py);
        int mixed = 0;
        for (int shift = 0; shift < 32; shift += 8) {
          mixed |= (pixel >>> shift & 0xFF) * (color >>> shift & 0xFF) / 255 << shift;
        }
        part.setRGB(px, py, mixed);
      }
    }
    return part;
  }

  @Override
  public void texture(String file, float x, float y, float width, float height, int color) {
    BufferedImage image = this.assets.texture(file);
    this.image(image, 0, 0, image.getWidth(), image.getHeight(), x, y, width, height, color);
  }

  @Override
  public void sprite(String file, int index, int count, int pixels, float x, float y, float width, float height, int color) {
    BufferedImage image = this.assets.texture(file);
    this.image(image, index * pixels, 0, pixels, pixels, x, y, width, height, color);
  }

  @Override
  public void part(String file, int sheetWidth, int sheetHeight, int left, int top, int pixelsWide, int pixelsHigh, float x, float y, float width, float height, int color) {
    BufferedImage sheet = this.assets.texture(file);
    if (sheet.getWidth() != sheetWidth || sheet.getHeight() != sheetHeight) {
      throw new IllegalArgumentException(file + " has " + sheet.getWidth() + "x" + sheet.getHeight() + " pixels, not " + sheetWidth + "x" + sheetHeight);
    }
    this.image(sheet, left, top, pixelsWide, pixelsHigh, x, y, width, height, color);
  }

  @Override
  public void head(String uuid, String username, boolean self, float x, float y, float width, float height, int color) {
    BufferedImage image = this.assets.skin(username);
    this.image(image, 8, 8, 8, 8, x, y, width, height, color);
    this.image(image, 40, 8, 8, 8, x, y, width, height, color);
  }

  @Override
  public void rect(float x, float y, float width, float height, int color) {
    this.g.setComposite(AlphaComposite.SrcOver);
    this.g.setColor(new Color(color, true));
    int left = Math.round(x * this.scale);
    int top = Math.round(y * this.scale);
    this.g.fillRect(left, top, Math.round((x + width) * this.scale) - left, Math.round((y + height) * this.scale) - top);
  }

  @Override
  public void text(String text, float x, float y, int color, float scale) {
    int shadow = (color & 0xFCFCFC) >> 2 | 0xFF000000;
    this.glyphs(text, x + scale, y + scale, shadow, scale);
    this.glyphs(text, x, y, color, scale);
  }

  private void glyphs(String text, float x, float y, int color, float scale) {
    for (char ch : text.toCharArray()) {
      if (ch != ' ') {
        Assets.Glyph glyph = this.assets.glyph(ch);
        for (int py = 0; py < glyph.height(); py++) {
          for (int px = 0; px < glyph.width(); px++) {
            if (glyph.lit(px, py)) {
              this.rect(x + px * scale, y + (py + 7 - glyph.ascent()) * scale, scale, scale, color);
            }
          }
        }
      }
      x += this.advance(ch) * scale;
    }
  }

  private int advance(char ch) {
    return ch == ' ' ? 4 : this.assets.glyph(ch).advance();
  }

  @Override
  public float textWidth(String text) {
    float width = 0;
    for (char ch : text.toCharArray()) {
      width += this.advance(ch);
    }
    return width;
  }

  @Override
  public void pushClip(float x, float y, float width, float height) {
    this.clips.push(this.g.getClip() == null ? new Rectangle(0, 0, 9999, 9999) : this.g.getClip());
    this.g.clipRect(Math.round(x * this.scale), Math.round(y * this.scale), Math.round(width * this.scale), Math.round(height * this.scale));
  }

  @Override
  public void popClip() {
    this.g.setClip(this.clips.pop());
  }
}
