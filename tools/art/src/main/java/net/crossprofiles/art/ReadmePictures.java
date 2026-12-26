package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Pictures in the README: the rank signs, and all decorations moving around a head. */
final class ReadmePictures {

  static final int SCALE = 3;
  private static final int BACKGROUND = rgb("f6f8fa");
  /** GitHub shows this animation in its real size, so the pixels stay sharp. */
  private static final int MOVING_SCALE = 2;
  private static final int CELL_W = 102;
  private static final int CELL_H = 100;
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

  static BufferedImage rank(Canvas sign) {
    return scaled(trim(sign.image()), SCALE);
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
    BufferedImage picture = new BufferedImage(Decoration.WIDE * 2, Decoration.WIDE * 2, BufferedImage.TYPE_INT_ARGB);
    int border = (14 + Decoration.MARGIN) * 2;
    Graphics2D g = picture.createGraphics();
    g.drawImage(head(), border, border, 96, 96, null);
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
      BufferedImage picture = new BufferedImage(PER_ROW * CELL_W * MOVING_SCALE, rows * CELL_H * MOVING_SCALE, BufferedImage.TYPE_INT_RGB);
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
        drawScaled(g, head, x + 14, y + 14, MOVING_SCALE * 6);
        drawScaled(g, decoration.draw(frame).image(), x - Decoration.MARGIN, y - Decoration.MARGIN, MOVING_SCALE);
        i++;
      }
      g.dispose();
      pictures.add(picture);
    }
    return pictures;
  }

  private static void drawScaled(Graphics2D g, BufferedImage image, int x, int y, int scale) {
    g.drawImage(image, x * MOVING_SCALE, y * MOVING_SCALE, image.getWidth() * scale, image.getHeight() * scale, null);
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
