package net.crossprofiles.art;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Leaves, grass, vines, branches, and things that lie around. */
final class Plants {

  private static final List<String> LEAVES = List.of(
      "##.\n###\n.##", ".##\n###\n##.", ".#.\n###\n.#.", "##\n##\n.#", "###\n.##", "#..\n##.\n.##", "..#\n.##\n##.");

  /** Round group of leaves with its center and its radius in both directions. */
  record Blob(int x, int y, int rx, int ry) {
  }

  private Plants() {
  }

  static Blob blob(int x, int y, int rx, int ry) {
    return new Blob(x, y, rx, ry);
  }

  /** Mass of leaves, painted from the dark to the light ones. */
  static void foliage(Canvas c, ArtRandom random, int[] tones, double density, Blob... blobs) {
    int last = tones.length - 1;
    for (int layer = 0; layer <= last; layer++) {
      double shrink = 1.0 - .13 * layer;
      for (Blob blob : blobs) {
        int count = (int) (blob.rx * blob.ry * density * (layer > 0 ? .42 : .8) * (1 - .2 * layer)) + 1;
        for (int i = 0; i < count; i++) {
          double angle = random.next() * Math.TAU;
          double radius = Math.sqrt(random.next());
          double x = blob.x + Math.cos(angle) * radius * blob.rx * shrink - layer * .4;
          double y = blob.y + Math.sin(angle) * radius * blob.ry * shrink - layer * 1.0;
          String leaf = LEAVES.get(random.below(LEAVES.size()));
          c.stamp(leaf, Map.of('#', tones[layer]), round(x) - 1, round(y) - 1);
          if (layer > 0 && layer < last && random.chance(.3)) {
            c.px(round(x), round(y) - 1, tones[layer + 1]);
          }
        }
      }
    }
  }

  static void foliage(Canvas c, ArtRandom random, int[] tones, Blob... blobs) {
    foliage(c, random, tones, 1.0, blobs);
  }

  /** Separate tufts of short blades that fan out, dark ones behind light ones. */
  static void grass(Canvas c, ArtRandom random, int from, int to, int base, int low, int high, int[] tones) {
    int last = tones.length - 1;
    for (int depth = 0; depth < 2; depth++) {
      int x = from + random.below(4);
      while (x < to) {
        int blades = random.between(4, 7);
        int height = random.between(low, high + 1);
        double middle = (blades - 1) / 2.0;
        List<Integer> outsideFirst = IntStream.range(0, blades).boxed()
            .sorted((a, b) -> Double.compare(Math.abs(b - middle), Math.abs(a - middle)))
            .collect(Collectors.toList());
        for (int blade : outsideFirst) {
          double spread = blade - middle;
          int length = Math.max(2, round(height * (1 - .14 * Math.abs(spread))) - depth);
          for (int t = 0; t < length; t++) {
            double k = (double) t / length;
            int tone = depth + (k < .34 ? 0 : k < .74 ? 1 : 2);
            c.px(round(x + spread * (.7 + k * k * .9)), base - t, tones[Math.min(last, tone)]);
          }
        }
        x += depth == 0 ? random.between(4, 8) : random.between(7, 14);
      }
    }
  }

  static void vine(Canvas c, ArtRandom random, int x, int y, int length, int stem, int[] tones, int sway) {
    double phase = random.next() * 6;
    for (int i = 0; i < length; i++) {
      int vx = x + round(Math.sin(i / 5.0 + phase) * sway * i / Math.max(8, length));
      c.px(vx, y + i, stem);
      if (i % 4 == 2) {
        int side = i / 4 % 2 == 1 ? 1 : -1;
        int tone = tones[Math.min(tones.length - 1, 1 + random.below(tones.length - 1))];
        c.rect(vx + (side > 0 ? 1 : -2), y + i, 2, 1, tone);
        c.px(vx + side, y + i + 1, tones[0]);
        c.px(vx + side * 2, y + i - 1, tone);
      }
    }
  }

  /** Branch from the first over the second to the third point that gets thinner. Tones: dark, base, light. */
  static void branch(Canvas c, int x0, int y0, int x1, int y1, int x2, int y2, double start, double end, int[] tones) {
    int steps = Math.abs(x2 - x0) + Math.abs(y2 - y0) + Math.abs(x1 - x0) + Math.abs(y1 - y0) + 4;
    for (int i = 0; i <= steps; i++) {
      double t = (double) i / steps;
      double x = (1 - t) * (1 - t) * x0 + 2 * (1 - t) * t * x1 + t * t * x2;
      double y = (1 - t) * (1 - t) * y0 + 2 * (1 - t) * t * y1 + t * t * y2;
      double r = Math.max(.5, (start + (end - start) * t) / 2);
      int reach = (int) Math.ceil(r);
      for (int dy = -reach; dy <= reach; dy++) {
        for (int dx = -reach; dx <= reach; dx++) {
          if (dx * dx + dy * dy <= r * r + .2) {
            int tone = dx + dy > r * .55 ? tones[0] : dx + dy < -r * .75 ? tones[2] : tones[1];
            c.px(round(x + dx), round(y + dy), tone);
          }
        }
      }
    }
  }

  static void scatter(Canvas c, ArtRandom random, int count, int x, int y, int w, int h, List<String> arts, Map<Character, Integer> key) {
    for (int i = 0; i < count; i++) {
      String art = arts.get(random.below(arts.size()));
      int px = x + random.below(Math.max(1, w));
      int py = y + random.below(Math.max(1, h));
      c.stamp(art, key, px, py);
    }
  }

  private static int round(double value) {
    return (int) Math.rint(value);
  }
}
