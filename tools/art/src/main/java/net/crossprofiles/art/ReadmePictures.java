package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pictures in the README: all rank signs in one row, and all decorations moving around a head. */
final class ReadmePictures {

  static final int SCALE = 3;
  private static final int BACKGROUND = rgb("2a1a12");
  private static final int SIGN_GAP = 6;
  private static final int CELL_W = 84;
  private static final int CELL_H = 92;
  private static final int PER_ROW = 4;

  /** Face in the grid of a Minecraft head, where one character becomes six pixels. */
  private static final String FACE = """
      hhHhhHhh
      hHhhhhHh
      hsSSSSsh
      sSSSSSSs
      SweSSewS
      SSSssSSS
      scSmmScs
      ssSSSSss
      """;

  private ReadmePictures() {
  }

  static BufferedImage ranks(Iterable<Canvas> signs) {
    List<BufferedImage> trimmed = new ArrayList<>();
    int width = -SIGN_GAP;
    int height = 0;
    for (Canvas sign : signs) {
      BufferedImage image = trim(sign.image());
      trimmed.add(image);
      width += image.getWidth() + SIGN_GAP;
      height = image.getHeight();
    }
    BufferedImage row = new BufferedImage(width * SCALE, height * SCALE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = row.createGraphics();
    int x = 0;
    for (BufferedImage image : trimmed) {
      drawScaled(g, image, x, 0, SCALE);
      x += image.getWidth() + SIGN_GAP;
    }
    g.dispose();
    return row;
  }

  static BufferedImage scaled(BufferedImage image, int scale) {
    BufferedImage big = new BufferedImage(image.getWidth() * scale, image.getHeight() * scale, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = big.createGraphics();
    g.drawImage(image, 0, 0, big.getWidth(), big.getHeight(), null);
    g.dispose();
    return big;
  }

  /** One decoration on a head without a background, for the list in the README. */
  static BufferedImage decoration(Decoration decoration) {
    BufferedImage picture = new BufferedImage(Decoration.SIZE * 2, Decoration.SIZE * 2, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = picture.createGraphics();
    g.drawImage(head(), 28, 28, 96, 96, null);
    g.drawImage(decoration.draw(4).image(), 0, 0, picture.getWidth(), picture.getHeight(), null);
    g.dispose();
    return picture;
  }

  /** Face without a skin of a real player. */
  static BufferedImage head() {
    return Canvas.of(FACE, key("hHsSwemc", "4a2c1c 5e3a26 b07850 c68c60 f4f0ec 2c4a7c 8c5038 bc7058")).image();
  }

  /** One picture of the README animation for every picture of the loop. */
  static List<BufferedImage> decorations(Map<String, Decoration> decorations) {
    BufferedImage head = head();
    int rows = (decorations.size() + PER_ROW - 1) / PER_ROW;
    List<BufferedImage> pictures = new ArrayList<>();
    for (int frame = 0; frame < Decoration.FRAMES; frame++) {
      BufferedImage picture = new BufferedImage(PER_ROW * CELL_W * SCALE, rows * CELL_H * SCALE, BufferedImage.TYPE_INT_RGB);
      Graphics2D g = picture.createGraphics();
      g.setColor(new java.awt.Color(BACKGROUND));
      g.fillRect(0, 0, picture.getWidth(), picture.getHeight());
      int i = 0;
      for (Decoration decoration : decorations.values()) {
        int row = i / PER_ROW;
        int inRow = Math.min(PER_ROW, decorations.size() - row * PER_ROW);
        // A row that is not full stands in the middle.
        int x = i % PER_ROW * CELL_W + (PER_ROW - inRow) * CELL_W / 2 + (CELL_W - Decoration.SIZE) / 2;
        int y = row * CELL_H + (CELL_H - Decoration.SIZE) / 2;
        drawScaled(g, head, x + 14, y + 14, SCALE * 6);
        drawScaled(g, decoration.draw(frame).image(), x, y, SCALE);
        i++;
      }
      g.dispose();
      pictures.add(picture);
    }
    return pictures;
  }

  private static void drawScaled(Graphics2D g, BufferedImage image, int x, int y, int scale) {
    g.drawImage(image, x * SCALE, y * SCALE, image.getWidth() * scale, image.getHeight() * scale, null);
  }

  /** Cuts off the empty columns on both sides. */
  private static BufferedImage trim(BufferedImage image) {
    Rectangle box = new Rectangle(-1, -1);
    for (int x = 0; x < image.getWidth(); x++) {
      for (int y = 0; y < image.getHeight(); y++) {
        if (image.getRGB(x, y) != 0) {
          box.add(new Rectangle(x, 0, 1, image.getHeight()));
        }
      }
    }
    return image.getSubimage(box.x, box.y, box.width, box.height);
  }
}
