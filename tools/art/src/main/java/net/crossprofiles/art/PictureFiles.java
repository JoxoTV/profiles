package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.awt.image.IndexColorModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    Files.deleteIfExists(file);
    ImageWriter writer = ImageIO.getImageWritersByFormatName("gif").next();
    try (ImageOutputStream out = ImageIO.createImageOutputStream(file.toFile())) {
      writer.setOutput(out);
      writer.prepareWriteSequence(null);
      for (BufferedImage picture : pictures) {
        BufferedImage indexed = indexed(picture);
        IIOMetadata metadata = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(indexed), null);
        String format = metadata.getNativeMetadataFormatName();
        metadata.mergeTree(format, animation(format, delay));
        writer.writeToSequence(new IIOImage(indexed, null, metadata), null);
      }
      writer.endWriteSequence();
    } finally {
      writer.dispose();
    }
  }

  private static IIOMetadataNode animation(String format, int delay) {
    IIOMetadataNode control = new IIOMetadataNode("GraphicControlExtension");
    control.setAttribute("disposalMethod", "restoreToBackgroundColor");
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

  /**
   * Picture with its own color table, whose first entry is transparent. GIF only knows clear and solid pixels, so half
   * clear ones become one of them. Pictures with soft gradients lose the finest steps until 256 colors are enough.
   */
  private static BufferedImage indexed(BufferedImage picture) {
    int width = picture.getWidth();
    int height = picture.getHeight();
    int[] pixels = picture.getRGB(0, 0, width, height, null, 0, width);
    Map<Integer, Integer> table = new LinkedHashMap<>();
    for (int step = 1; table.isEmpty() || table.size() > 256; step++) {
      table.clear();
      table.put(0, 0);
      for (int i = 0; i < pixels.length; i++) {
        pixels[i] = pixels[i] >>> 24 < 128 ? 0 : 0xFF000000 | rounded(pixels[i], step);
        table.putIfAbsent(pixels[i], table.size());
      }
    }
    int[] colors = table.keySet().stream().mapToInt(Integer::intValue).toArray();
    IndexColorModel model = new IndexColorModel(8, colors.length, colors, 0, false, 0, java.awt.image.DataBuffer.TYPE_BYTE);
    BufferedImage indexed = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_INDEXED, model);
    for (int i = 0; i < pixels.length; i++) {
      indexed.getRaster().setSample(i % width, i / width, 0, table.get(pixels[i]));
    }
    return indexed;
  }

  private static int rounded(int color, int step) {
    int rounded = 0;
    for (int shift = 0; shift <= 16; shift += 8) {
      rounded |= Math.min(255, Math.round((float) (color >> shift & 0xFF) / step) * step) << shift;
    }
    return rounded;
  }
}
