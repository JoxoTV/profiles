package net.crossprofiles.art;

import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

/**
 * Random numbers that are the same on every computer and with every Java version, so a texture only
 * changes when its code changes. This is the PCG64 generator with the seeding that NumPy uses.
 */
final class ArtRandom {

  private static final long MULTIPLIER_HIGH = 0x2360ED051FC65DA4L;
  private static final long MULTIPLIER_LOW = 0x4385DF649FCCF645L;

  private long high;
  private long low;
  private final long stepHigh;
  private final long stepLow;
  /** The second half of the last number, kept for the next call of {@link #between}. */
  private int spare;
  private boolean hasSpare;

  ArtRandom(long seed) {
    long[] state = spread(seed);
    this.stepHigh = state[2] << 1 | state[3] >>> 63;
    this.stepLow = state[3] << 1 | 1L;
    this.step();
    this.add(state[0], state[1]);
    this.step();
  }

  /** Seed that belongs to a name. */
  static long seed(String name) {
    CRC32 crc = new CRC32();
    crc.update(name.getBytes(StandardCharsets.UTF_8));
    return crc.getValue();
  }

  /** Whole number from {@code from} up to, but not including, {@code to}. */
  int between(int from, int to) {
    long range = (long) to - from;
    if (range == 1L) {
      return from;
    }
    long product = Integer.toUnsignedLong(this.nextInt()) * range;
    long rest = product & 0xFFFFFFFFL;
    if (rest < range) {
      long threshold = (0x100000000L - range) % range;
      while (rest < threshold) {
        product = Integer.toUnsignedLong(this.nextInt()) * range;
        rest = product & 0xFFFFFFFFL;
      }
    }
    return from + (int) (product >>> 32);
  }

  /** Whole number from zero up to, but not including, {@code to}. */
  int below(int to) {
    return this.between(0, to);
  }

  /** Number from zero up to, but not including, one. */
  double next() {
    return (this.nextLong() >>> 11) * 0x1.0p-53;
  }

  boolean chance(double probability) {
    return this.next() < probability;
  }

  private int nextInt() {
    if (this.hasSpare) {
      this.hasSpare = false;
      return this.spare;
    }
    long value = this.nextLong();
    this.spare = (int) (value >>> 32);
    this.hasSpare = true;
    return (int) value;
  }

  private long nextLong() {
    this.step();
    return Long.rotateRight(this.high ^ this.low, (int) (this.high >>> 58));
  }

  private void step() {
    long productHigh = Math.unsignedMultiplyHigh(this.low, MULTIPLIER_LOW)
        + this.high * MULTIPLIER_LOW + this.low * MULTIPLIER_HIGH;
    this.low *= MULTIPLIER_LOW;
    this.high = productHigh;
    this.add(this.stepHigh, this.stepLow);
  }

  private void add(long addHigh, long addLow) {
    long sum = this.low + addLow;
    this.high += addHigh + (Long.compareUnsigned(sum, addLow) < 0 ? 1L : 0L);
    this.low = sum;
  }

  /** Turns one number into four well mixed ones. */
  private static long[] spread(long seed) {
    int[] pool = {(int) seed, (int) (seed >>> 32), 0, 0};
    int hash = 0x43B0D7E5;
    for (int i = 0; i < pool.length; i++) {
      int next = hash * 0x931E8875;
      pool[i] = mix(pool[i], hash, next);
      hash = next;
    }
    for (int from = 0; from < pool.length; from++) {
      for (int to = 0; to < pool.length; to++) {
        if (from != to) {
          int next = hash * 0x931E8875;
          int mixed = 0xCA01F9DD * pool[to] - 0x4973F715 * mix(pool[from], hash, next);
          pool[to] = mixed ^ mixed >>> 16;
          hash = next;
        }
      }
    }
    long[] words = new long[4];
    hash = 0x8B51F9DD;
    for (int i = 0; i < 8; i++) {
      int next = hash * 0x58F38DED;
      words[i / 2] |= Integer.toUnsignedLong(mix(pool[i % 4], hash, next)) << 32 * (i % 2);
      hash = next;
    }
    return words;
  }

  private static int mix(int value, int hash, int next) {
    int mixed = (value ^ hash) * next;
    return mixed ^ mixed >>> 16;
  }
}
