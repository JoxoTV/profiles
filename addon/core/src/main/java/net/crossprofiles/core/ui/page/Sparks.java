package net.crossprofiles.core.ui.page;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.ui.Painter;

/** Small particles that fly away and fall down again. They only depend on the time, so they also work with few pictures per second. */
final class Sparks {

  /** There are never more than this. */
  private static final int MOST = 420;

  private record Spark(float x, float y, float vx, float vy, float pull, long born, int life, int color, float size, boolean twinkles) {
  }

  private final List<Spark> sparks = new ArrayList<>();
  private int seed = 7;

  /** Number between 0 and 1. Its row always is the same, so no pictures of the preview change by chance. */
  float random() {
    this.seed = this.seed * 1_103_515_245 + 12_345;
    return (this.seed >>> 16 & 0x7FFF) / 32_768.0F;
  }

  void add(float x, float y, float vx, float vy, float pull, long now, int life, int color, float size, boolean twinkles) {
    if (this.sparks.size() < MOST) {
      this.sparks.add(new Spark(x, y, vx, vy, pull, now, life, color, size, twinkles));
    }
  }

  /** Particles that fly into all directions. */
  void burst(float x, float y, int count, float power, long now, int... colors) {
    for (int i = 0; i < count; i++) {
      double turn = (i + this.random() * 0.8F) / count * Math.PI * 2;
      float speed = power * (0.45F + this.random() * 0.55F);
      this.add(x, y, (float) Math.cos(turn) * speed, (float) Math.sin(turn) * speed - power * 0.25F, 55.0F, now, 500 + (int) (this.random() * 600), colors[i % colors.length], i % 3 == 0 ? 2.0F : 1.0F, true);
    }
  }

  void draw(Painter p, long now) {
    this.sparks.removeIf(spark -> now - spark.born >= spark.life || now < spark.born - 1000);
    for (Spark spark : this.sparks) {
      float age = Math.max(0, now - spark.born) / 1000.0F;
      float part = (float) (now - spark.born) / spark.life;
      if (part < 0 || spark.twinkles && part > 0.6F && (now / 60 + (int) spark.x) % 2 == 0) {
        continue;
      }
      // Air slows everything down a little.
      float air = 1.0F - Math.min(0.55F, age * 0.45F);
      int alpha = part < 0.7F ? 255 : (int) (255 * (1.0F - part) / 0.3F);
      p.rect(spark.x + spark.vx * age * air, spark.y + spark.vy * age * air + spark.pull * age * age / 2.0F, spark.size, spark.size, alpha << 24 | spark.color & 0xFFFFFF);
    }
  }

  void clear() {
    this.sparks.clear();
  }

  boolean isEmpty() {
    return this.sparks.isEmpty();
  }
}
