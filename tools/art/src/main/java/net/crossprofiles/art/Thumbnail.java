package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Shop preview of a frame: shrunk once, then brought back to hard edges and a small palette. */
final class Thumbnail {

  private static final int WIDTH = 68;
  private static final int HEIGHT = 44;
  private static final int COLORS = 28;

  private Thumbnail() {
  }

  static BufferedImage of(BufferedImage frame) {
    int[] pixels = new int[WIDTH * HEIGHT];
    List<int[]> visible = new ArrayList<>();
    for (int y = 0; y < HEIGHT; y++) {
      for (int x = 0; x < WIDTH; x++) {
        int color = average(frame, x, y);
        pixels[y * WIDTH + x] = color;
        if (color != 0) {
          visible.add(new int[] {color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF});
        }
      }
    }
    int[] palette = palette(visible);
    BufferedImage small = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < pixels.length; i++) {
      small.setRGB(i % WIDTH, i / WIDTH, pixels[i] == 0 ? 0 : 0xFF000000 | nearest(palette, pixels[i]));
    }
    return small;
  }

  /** Average color of the area behind one small pixel, made more vivid. Zero where the frame is mostly transparent. */
  private static int average(BufferedImage frame, int x, int y) {
    double stepX = (double) frame.getWidth() / WIDTH;
    double stepY = (double) frame.getHeight() / HEIGHT;
    double[] sum = new double[4];
    for (int yy = (int) (y * stepY); yy < Math.min(frame.getHeight(), (y + 1) * stepY); yy++) {
      double partY = Math.min(yy + 1, (y + 1) * stepY) - Math.max(yy, y * stepY);
      for (int xx = (int) (x * stepX); xx < Math.min(frame.getWidth(), (x + 1) * stepX); xx++) {
        double part = partY * (Math.min(xx + 1, (x + 1) * stepX) - Math.max(xx, x * stepX));
        int color = frame.getRGB(xx, yy);
        if (color >>> 24 != 0) {
          sum[0] += part * (color >> 16 & 0xFF);
          sum[1] += part * (color >> 8 & 0xFF);
          sum[2] += part * (color & 0xFF);
          sum[3] += part;
        }
      }
    }
    if (sum[3] / (stepX * stepY) < .43) {
      return 0;
    }
    double red = sum[0] / sum[3];
    double green = sum[1] / sum[3];
    double blue = sum[2] / sum[3];
    double gray = red * .299 + green * .587 + blue * .114;
    return 0xFF000000 | vivid(red, gray) << 16 | vivid(green, gray) << 8 | vivid(blue, gray);
  }

  private static int vivid(double channel, double gray) {
    return (int) Math.max(0, Math.min(255, (gray + (channel - gray) * 1.35) * 1.3));
  }

  /** Splits the colors at their widest channel until there are enough groups, and takes the middle of every group. */
  private static int[] palette(List<int[]> colors) {
    List<List<int[]>> groups = new ArrayList<>(List.of(colors));
    while (groups.size() < COLORS) {
      List<int[]> widest = groups.stream().max(Comparator.comparingInt(group -> range(group, widestChannel(group)) * group.size())).orElseThrow();
      int channel = widestChannel(widest);
      if (range(widest, channel) == 0) {
        break;
      }
      List<int[]> sorted = new ArrayList<>(widest);
      sorted.sort(Comparator.comparingInt(color -> color[channel]));
      groups.remove(widest);
      groups.add(sorted.subList(0, sorted.size() / 2));
      groups.add(sorted.subList(sorted.size() / 2, sorted.size()));
    }
    return groups.stream().mapToInt(Thumbnail::middle).toArray();
  }

  private static int widestChannel(List<int[]> group) {
    int widest = 0;
    for (int channel = 1; channel < 3; channel++) {
      if (range(group, channel) > range(group, widest)) {
        widest = channel;
      }
    }
    return widest;
  }

  private static int range(List<int[]> group, int channel) {
    int low = 255;
    int high = 0;
    for (int[] color : group) {
      low = Math.min(low, color[channel]);
      high = Math.max(high, color[channel]);
    }
    return Math.max(0, high - low);
  }

  private static int middle(List<int[]> group) {
    long[] sum = new long[3];
    for (int[] color : group) {
      for (int channel = 0; channel < 3; channel++) {
        sum[channel] += color[channel];
      }
    }
    int size = group.size();
    return (int) (sum[0] / size) << 16 | (int) (sum[1] / size) << 8 | (int) (sum[2] / size);
  }

  private static int nearest(int[] palette, int color) {
    int best = palette[0];
    int bestDistance = Integer.MAX_VALUE;
    for (int candidate : palette) {
      int red = (candidate >> 16 & 0xFF) - (color >> 16 & 0xFF);
      int green = (candidate >> 8 & 0xFF) - (color >> 8 & 0xFF);
      int blue = (candidate & 0xFF) - (color & 0xFF);
      int distance = red * red + green * green + blue * blue;
      if (distance < bestDistance) {
        bestDistance = distance;
        best = candidate;
      }
    }
    return best;
  }
}
