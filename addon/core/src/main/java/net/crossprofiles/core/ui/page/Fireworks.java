package net.crossprofiles.core.ui.page;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.ui.Painter;

/** Rockets that rise and burst in several shapes. Everything about a rocket follows from its start, so nothing has to be stored for its particles. */
final class Fireworks {

  private static final int[][] COLORS = {{0xFFF0E0, 0xFF8C84, 0xF03C4C}, {0xFFFCE0, 0xFFE070, 0xF8A820}, {0xF0FFE8, 0x98FFA0, 0x2CD468}, {0xF0FCFF, 0x98D8FF, 0x3C8CFF}, {0xFCF0FF, 0xE4ACFF, 0xB454FF}, {0xFFF0FA, 0xFFB0DC, 0xFF54B8}};
  private static final long RISE_MS = 900L;
  private static final long BURST_MS = 1_700L;
  private static final int MOST = 14;

  /** @param kind ball, ring, star, or willow */
  private record Rocket(float x, float ground, float top, long start, int color, int kind, float size) {
  }

  /** Tells that a rocket has burst, so there can be a sound. */
  interface Bang {
    void at(float x, float y);
  }

  private final List<Rocket> rockets = new ArrayList<>();
  private final List<Rocket> burst = new ArrayList<>();

  void launch(float x, float ground, float top, long start, int color, int kind, float size) {
    if (this.rockets.size() < MOST) {
      this.rockets.add(new Rocket(x, ground, top, start, Math.floorMod(color, COLORS.length), Math.floorMod(kind, 4), size));
    }
  }

  int flying() {
    return this.rockets.size();
  }

  /** The light swims on a lake whose shore is at this height. */
  void mirror(Painter p, long now, float water) {
    for (Rocket rocket : this.rockets) {
      float part = (float) (now - rocket.start - RISE_MS) / BURST_MS;
      if (part < 0 || part > 0.7F) {
        continue;
      }
      float light = 1.0F - part / 0.7F;
      for (int i = 0; i < 13; i++) {
        float wide = (13 - i) * 1.5F * rocket.size / 30.0F + (now / 90 + i) % 3;
        p.rect(rocket.x - wide, water + 4 + i * 3, wide * 2, 1, Math.round(light * (150 - i * 10)) << 24 | COLORS[rocket.color][1]);
      }
    }
  }

  void draw(Painter p, long now, Bang bang) {
    this.rockets.removeIf(rocket -> {
      boolean over = now - rocket.start > RISE_MS + BURST_MS;
      if (over) {
        this.burst.remove(rocket);
      }
      return over;
    });
    for (Rocket rocket : this.rockets) {
      long age = now - rocket.start;
      if (age < 0) {
        continue;
      }
      int[] colors = COLORS[rocket.color];
      if (age < RISE_MS) {
        float part = 1.0F - (float) Math.pow(1.0F - (float) age / RISE_MS, 2);
        float y = rocket.ground + (rocket.top - rocket.ground) * part;
        p.rect(rocket.x - 1, y - 3, 2, 4, 0xFFFFFFFF);
        for (int i = 0; i < 9; i++) {
          float low = y + 2 + i * 3;
          if (low < rocket.ground) {
            p.rect(rocket.x - 1 + (i * 7 + now / 40) % 3, low, i < 4 ? 2 : 1, 2, (255 - i * 25) << 24 | (i < 3 ? 0xFFE894 : 0xF8A840));
          }
        }
        continue;
      }
      if (!this.burst.contains(rocket)) {
        this.burst.add(rocket);
        bang.at(rocket.x, rocket.top);
      }
      float part = (float) (age - RISE_MS) / BURST_MS;
      this.drawBurst(p, rocket, colors, part, now);
    }
  }

  private void drawBurst(Painter p, Rocket rocket, int[] colors, float part, long now) {
    float grown = 1.0F - (float) Math.pow(1.0F - Math.min(1.0F, part * 1.35F), 3);
    float fade = part < 0.55F ? 1.0F : Math.max(0.0F, 1.0F - (part - 0.55F) / 0.45F);
    if (part < 0.12F) {
      float flash = 1.0F - part / 0.12F;
      p.rect(rocket.x - 4, rocket.top - 4, 8, 8, Math.round(flash * 255) << 24 | 0xFFFFFF);
    }
    int rings = rocket.kind == 1 ? 1 : 3;
    for (int ring = 0; ring < rings; ring++) {
      float radius = rocket.size * grown * (1.0F - ring * 0.32F);
      int count = Math.max(8, 22 - ring * 7);
      for (int i = 0; i < count; i++) {
        double turn = (i + ring * 0.5) / count * Math.PI * 2;
        float far = radius;
        if (rocket.kind == 2) {
          // Five points of a star.
          double way = Math.abs(((turn / (Math.PI * 2) * 5 + 0.25) % 1 + 1) % 1 - 0.5) * 2;
          far *= 0.45F + 0.6F * (float) way;
        }
        float pull = (rocket.kind == 3 ? 34.0F : 13.0F) * part * part;
        float x = rocket.x + (float) Math.cos(turn) * far;
        float y = rocket.top + (float) Math.sin(turn) * far + pull;
        if (part > 0.5F && (now / 70 + i) % 3 == 0) {
          continue;
        }
        float size = part < 0.6F ? 2.0F : 1.0F;
        int alpha = Math.round(fade * 255);
        p.rect(x, y, size, size, alpha << 24 | colors[Math.min(2, ring + (part > 0.35F ? 1 : 0))]);
        int tail = rocket.kind == 3 ? 4 : 2;
        for (int back = 1; back <= tail && part < 0.8F; back++) {
          float behind = far * (1.0F - back * 0.09F);
          p.rect(rocket.x + (float) Math.cos(turn) * behind, rocket.top + (float) Math.sin(turn) * behind + pull * (1.0F - back * 0.22F), 1, 1, alpha * (tail + 1 - back) / (tail + 2) << 24 | colors[2]);
        }
      }
    }
  }
}
