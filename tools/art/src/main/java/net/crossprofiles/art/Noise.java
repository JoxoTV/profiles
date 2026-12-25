package net.crossprofiles.art;

/** Soft random numbers for rocks, grass, and water. They are the same again after the width of a picture, so it can repeat. */
final class Noise {

  private final int seed;
  private final int width;

  Noise(String name, int width) {
    this.seed = (int) ArtRandom.seed(name);
    this.width = width;
  }

  /** Number between zero and one that changes slowly inside cells of this size. */
  double at(int x, int y, int wide, int high) {
    int place = Math.floorMod(x, this.width);
    int down = y + 4096;
    double right = ease((double) (place % wide) / wide);
    double below = ease((double) (down % high) / high);
    int column = place / wide;
    int row = down / high;
    double upper = this.dot(column, row, wide) * (1 - right) + this.dot(column + 1, row, wide) * right;
    double lower = this.dot(column, row + 1, wide) * (1 - right) + this.dot(column + 1, row + 1, wide) * right;
    return upper * (1 - below) + lower * below;
  }

  private double dot(int column, int row, int wide) {
    return scatter(this.seed + column % Math.max(1, this.width / wide) * 7919 + row * 104729 + wide * 31);
  }

  /** The same along a single line, without an end. */
  static double line(double place) {
    int from = (int) Math.floor(place);
    double part = ease(place - from);
    return scatter(from * 7919 + 13) * (1 - part) + scatter((from + 1) * 7919 + 13) * part;
  }

  private static double ease(double part) {
    return part * part * (3 - 2 * part);
  }

  private static double scatter(int number) {
    int mixed = number * 0x9E3779B9;
    mixed = (mixed ^ mixed >>> 15) * 0x85EBCA6B;
    mixed ^= mixed >>> 13;
    return (mixed & 0xFFFF) / 65536.0;
  }
}
