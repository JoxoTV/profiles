package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.IndexColorModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The colors of a GIF, which knows 255 of them and clear pixels. All pictures of an animation share one table. With a
 * table for every picture, all colors would jump around a little while it plays.
 */
final class ColorTable {

  static final int CLEAR = 0;
  private static final int LARGEST = 255;
  private static final int ROUNDS = 6;

  /** Colors that become one, and how many pixels have each of them. */
  private static final class Group {

    private final List<int[]> members = new ArrayList<>();
    private double[] middle;

    /** The most common color, so big areas keep exactly the color that they have. */
    private int color() {
      int[] best = this.members.get(0);
      for (int[] member : this.members) {
        best = member[1] > best[1] ? member : best;
      }
      return best[0];
    }

    private void balance() {
      double[] sum = new double[3];
      double count = 0;
      for (int[] member : this.members) {
        // The root keeps a big background from pulling all other colors over.
        double weight = Math.sqrt(member[1]);
        for (int part = 0; part < 3; part++) {
          sum[part] += part(member[0], part) * weight;
        }
        count += weight;
      }
      this.middle = new double[] {sum[0] / count, sum[1] / count, sum[2] / count};
    }

    private double distance(int color) {
      double red = part(color, 0) - this.middle[0];
      double green = part(color, 1) - this.middle[1];
      double blue = part(color, 2) - this.middle[2];
      return red * red * 2 + green * green * 4 + blue * blue * 3;
    }
  }

  private final Map<Integer, Integer> places = new HashMap<>();
  private final int[] colors;

  ColorTable(List<BufferedImage> pictures) {
    Map<Integer, Integer> counts = new TreeMap<>();
    for (BufferedImage picture : pictures) {
      for (int pixel : pixels(picture)) {
        if (pixel != CLEAR) {
          counts.merge(pixel, 1, Integer::sum);
        }
      }
    }
    List<Group> groups = counts.size() > LARGEST ? reduced(counts) : single(counts);
    this.colors = new int[groups.size() + 1];
    this.places.put(CLEAR, 0);
    for (int i = 0; i < groups.size(); i++) {
      this.colors[i + 1] = groups.get(i).color();
      for (int[] member : groups.get(i).members) {
        this.places.put(member[0], i + 1);
      }
    }
  }

  /** Pixels that are either clear or solid, because a GIF has nothing between them. */
  static int[] pixels(BufferedImage picture) {
    int[] pixels = picture.getRGB(0, 0, picture.getWidth(), picture.getHeight(), null, 0, picture.getWidth());
    for (int i = 0; i < pixels.length; i++) {
      pixels[i] = pixels[i] >>> 24 < 128 ? CLEAR : pixels[i] | 0xFF000000;
    }
    return pixels;
  }

  int place(int pixel) {
    return this.places.get(pixel);
  }

  IndexColorModel model() {
    return new IndexColorModel(8, this.colors.length, this.colors, 0, false, 0, DataBuffer.TYPE_BYTE);
  }

  private static int part(int color, int part) {
    return color >> 16 - part * 8 & 0xFF;
  }

  private static List<Group> single(Map<Integer, Integer> counts) {
    List<Group> groups = new ArrayList<>();
    for (Map.Entry<Integer, Integer> color : counts.entrySet()) {
      Group group = new Group();
      group.members.add(new int[] {color.getKey(), color.getValue()});
      groups.add(group);
    }
    return groups;
  }

  /** Cuts the group with the widest range in two again and again, and then sorts all colors to the nearest group. */
  private static List<Group> reduced(Map<Integer, Integer> counts) {
    List<Group> groups = new ArrayList<>();
    Group all = new Group();
    for (Map.Entry<Integer, Integer> color : counts.entrySet()) {
      all.members.add(new int[] {color.getKey(), color.getValue()});
    }
    groups.add(all);
    while (groups.size() < LARGEST) {
      Group widest = null;
      int cut = 0;
      int range = 0;
      for (Group group : groups) {
        for (int part = 0; part < 3; part++) {
          int low = 255;
          int high = 0;
          for (int[] member : group.members) {
            low = Math.min(low, part(member[0], part));
            high = Math.max(high, part(member[0], part));
          }
          if (high - low > range) {
            range = high - low;
            widest = group;
            cut = part;
          }
        }
      }
      if (widest == null) {
        break;
      }
      int side = cut;
      widest.members.sort((a, b) -> Integer.compare(part(a[0], side), part(b[0], side)));
      List<int[]> upper = widest.members.subList(widest.members.size() / 2, widest.members.size());
      Group half = new Group();
      half.members.addAll(upper);
      upper.clear();
      groups.add(half);
    }
    for (int round = 0; round < ROUNDS; round++) {
      for (Group group : groups) {
        group.balance();
        group.members.clear();
      }
      for (Map.Entry<Integer, Integer> color : counts.entrySet()) {
        Group nearest = groups.get(0);
        for (Group group : groups) {
          nearest = group.distance(color.getKey()) < nearest.distance(color.getKey()) ? group : nearest;
        }
        nearest.members.add(new int[] {color.getKey(), color.getValue()});
      }
      groups.removeIf(group -> group.members.isEmpty());
    }
    return groups;
  }
}
