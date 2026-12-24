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

  private void image(BufferedImage image, int sx, int sy, int sw, int sh, float x, float y, float w, float h) {
    int left = Math.round(x * this.scale);
    int top = Math.round(y * this.scale);
    this.g.drawImage(image, left, top, left + Math.round(w * this.scale), top + Math.round(h * this.scale), sx, sy, sx + sw, sy + sh, null);
  }

  @Override
  public void texture(String file, float x, float y, float width, float height) {
    BufferedImage image = this.assets.texture(file);
    this.image(image, 0, 0, image.getWidth(), image.getHeight(), x, y, width, height);
  }

  @Override
  public void sprite(String file, int index, int count, float x, float y, float width, float height) {
    BufferedImage image = this.assets.texture(file);
    int size = image.getWidth() / count;
    this.image(image, index * size, 0, size, size, x, y, width, height);
  }

  @Override
  public void head(String uuid, String username, boolean self, float x, float y, float width, float height) {
    BufferedImage image = this.assets.skin(username);
    this.image(image, 8, 8, 8, 8, x, y, width, height);
    this.image(image, 40, 8, 8, 8, x, y, width, height);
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
      int code = base(ch);
      for (int py = 0; py < 8; py++) {
        for (int px = 0; px < 8; px++) {
          if (this.lit(code, px, py)) {
            this.rect(x + px * scale, y + py * scale, scale, scale, color);
          }
        }
      }
      if ("äöüÄÖÜ".indexOf(ch) >= 0) {
        float top = Character.isUpperCase(ch) ? -2 : 0;
        this.rect(x + scale, y + top * scale, scale, scale, color);
        this.rect(x + 3 * scale, y + top * scale, scale, scale, color);
      }
      if (ch == '·') {
        this.rect(x, y + 3 * scale, scale, scale, color);
      }
      x += this.advance(ch) * scale;
    }
  }

  private static int base(char ch) {
    int umlaut = "äöüÄÖÜß".indexOf(ch);
    return umlaut >= 0 ? "aouAOUB".charAt(umlaut) : ch < 128 ? ch : ' ';
  }

  private boolean lit(int code, int px, int py) {
    return (this.assets.font.getRGB(code % 16 * 8 + px, code / 16 * 8 + py) >>> 24) > 0;
  }

  private int advance(char ch) {
    if (ch == ' ') {
      return 4;
    }
    if (ch == '·') {
      return 2;
    }
    int width = 0;
    for (int px = 0; px < 8; px++) {
      for (int py = 0; py < 8; py++) {
        if (this.lit(base(ch), px, py)) {
          width = px + 1;
        }
      }
    }
    return width + 1;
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
