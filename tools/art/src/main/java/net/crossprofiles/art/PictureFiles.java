package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageOutputStream;

/** Writes PNG and GIF files. */
final class PictureFiles {

  private PictureFiles() {
  }

  /** Leaves the file alone if it already shows the same picture, so Git only sees real changes. */
  static void png(Path file, BufferedImage image) throws IOException {
    if (Files.exists(file) && same(ImageIO.read(file.toFile()), image)) {
      return;
    }
    ImageIO.write(image, "png", file.toFile());
    System.out.println("changed " + file.getFileName());
  }

  private static boolean same(BufferedImage a, BufferedImage b) {
    if (a == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
      return false;
    }
    for (int y = 0; y < a.getHeight(); y++) {
      for (int x = 0; x < a.getWidth(); x++) {
        if (a.getRGB(x, y) != b.getRGB(x, y)) {
          return false;
        }
      }
    }
    return true;
  }

  /** Endless animation. {@code delay} is the time per picture in hundredths of a second. */
  static void gif(Path file, List<BufferedImage> pictures, int delay) throws IOException {
    ColorTable table = new ColorTable(pictures);
    // On a solid background, every picture only has to store what is different from the one before.
    boolean solid = true;
    for (int pixel : ColorTable.pixels(pictures.get(0))) {
      solid &= pixel != ColorTable.CLEAR;
    }
    int[] before = null;
    Files.deleteIfExists(file);
    ImageWriter writer = ImageIO.getImageWritersByFormatName("gif").next();
    try (ImageOutputStream out = ImageIO.createImageOutputStream(file.toFile())) {
      writer.setOutput(out);
      writer.prepareWriteSequence(null);
      for (BufferedImage picture : pictures) {
        int[] pixels = ColorTable.pixels(picture);
        BufferedImage indexed = indexed(picture, pixels, solid ? before : null, table);
        before = pixels;
        IIOMetadata metadata = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(indexed), null);
        String format = metadata.getNativeMetadataFormatName();
        metadata.mergeTree(format, animation(format, delay, solid));
        writer.writeToSequence(new IIOImage(indexed, null, metadata), null);
      }
      writer.endWriteSequence();
    } finally {
      writer.dispose();
    }
  }

  private static IIOMetadataNode animation(String format, int delay, boolean solid) {
    IIOMetadataNode control = new IIOMetadataNode("GraphicControlExtension");
    control.setAttribute("disposalMethod", solid ? "doNotDispose" : "restoreToBackgroundColor");
    control.setAttribute("userInputFlag", "FALSE");
    control.setAttribute("transparentColorFlag", "TRUE");
    control.setAttribute("transparentColorIndex", "0");
    control.setAttribute("delayTime", Integer.toString(delay));
    IIOMetadataNode loop = new IIOMetadataNode("ApplicationExtension");
    loop.setAttribute("applicationID", "NETSCAPE");
    loop.setAttribute("authenticationCode", "2.0");
    loop.setUserObject(new byte[] {1, 0, 0});
    IIOMetadataNode extensions = new IIOMetadataNode("ApplicationExtensions");
    extensions.appendChild(loop);
    IIOMetadataNode root = new IIOMetadataNode(format);
    root.appendChild(control);
    root.appendChild(extensions);
    return root;
  }

  /** @param before pixels that can be left out where they stay the same, or null */
  private static BufferedImage indexed(BufferedImage picture, int[] pixels, int[] before, ColorTable table) {
    int width = picture.getWidth();
    BufferedImage indexed = new BufferedImage(width, picture.getHeight(), BufferedImage.TYPE_BYTE_INDEXED, table.model());
    for (int i = 0; i < pixels.length; i++) {
      boolean same = before != null && before[i] == pixels[i];
      indexed.getRaster().setSample(i % width, i / width, 0, table.place(same ? ColorTable.CLEAR : pixels[i]));
    }
    return indexed;
  }
}
