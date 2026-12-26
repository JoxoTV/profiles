package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Everything that a landscape behind the website is made of. It has a sky, far mountains, land in the middle, and a near
 * meadow, and the website moves these layers at different speeds. Their pixels are as small as the ones of the frames, and
 * all layers repeat without a visible edge.
 */
abstract class Landscape {

  static final int WIDTH = 960;
  static final int HEIGHT = 340;
  static final int SKY_HEIGHT = 600;
  /** Things may stand this far over the edge. What sticks out comes back in on the other side. */
  static final int EDGE = 130;

  /** Height of the ground at a place. */
  interface Line {
    int at(int x);
  }

  final String frame;
  final ArtRandom random;
  final Noise noise;
  final Map<String, BufferedImage> all;
  /** Color of the stems below the flowers. */
  String stem = "3c6c24";

  Landscape(String frame, Map<String, BufferedImage> all) {
    this.frame = frame;
    this.random = new ArtRandom(ArtRandom.seed("landscape " + frame));
    this.noise = new Noise("landscape " + frame, WIDTH);
    this.all = all;
  }

  void save(String layer, Canvas c) {
    this.all.put(layer + "-" + this.frame, c.folded(EDGE));
  }

  // --- sky ---

  /** Colors from the top of the sky to the horizon. They blend into each other in a pattern of pixels. */
  void sky(String text, boolean stars) {
    int[] colors = ramp(text);
    Canvas c = new Canvas(stars ? 480 : 8, SKY_HEIGHT);
    for (int y = 0; y < SKY_HEIGHT; y++) {
      // Many small steps, so the sky looks soft.
      double place = (double) y / SKY_HEIGHT * (colors.length - 1) * 6;
      int step = (int) place;
      int upper = mix(colors[step / 6], colors[Math.min(colors.length - 1, step / 6 + 1)], step % 6 / 6.0);
      int lower = mix(colors[(step + 1) / 6], colors[Math.min(colors.length - 1, (step + 1) / 6 + 1)], (step + 1) % 6 / 6.0);
      for (int x = 0; x < c.width; x++) {
        c.px(x, y, place - step > threshold(x, y) ? lower : upper);
      }
    }
    if (stars) {
      int[] light = ramp("5c64ac 8c98e0 c8d0ff ffffff");
      for (int i = 0; i < 760; i++) {
        int y = (int) (this.random.next() * this.random.next() * SKY_HEIGHT);
        c.px(this.random.below(c.width), y, light[this.random.below(4)]);
      }
      for (int i = 0; i < 26; i++) {
        Decoration.sparkle(c, 6 + this.random.below(c.width - 12), 6 + this.random.below(300), 2 + i % 5 / 4, rgb("ffffff"), rgb(i % 3 == 0 ? "ffd8a0" : "98a4f0"));
      }
    }
    this.paint(c);
    this.all.put("sky-" + this.frame, c.image());
  }

  /** Adds something to the sky, for example northern lights. */
  void paint(Canvas sky) {
  }

  /** Flat clouds with big curves at the top and small ones at the bottom. */
  void clouds(String text) {
    int[] all = ramp(text);
    int[] tones = {all[1], all[2], all[3], all[4]};
    Canvas wide = new Canvas(124, 52);
    Scenery.cloud(wide, List.of(new double[] {15, 34, 12}, new double[] {33, 24, 17}, new double[] {59, 21, 20}, new double[] {84, 27, 16}, new double[] {104, 34, 12}, new double[] {114, 38, 8},
        new double[] {24, 38, 10}, new double[] {37, 38, 10}, new double[] {49, 40, 10}, new double[] {64, 40, 10}, new double[] {78, 38, 11}, new double[] {92, 39, 9}), tones);
    this.all.put("cloud-wide-" + this.frame, wide.image());
    Canvas small = new Canvas(78, 38);
    Scenery.cloud(small, List.of(new double[] {12, 26, 9}, new double[] {28, 18, 14}, new double[] {48, 20, 12}, new double[] {63, 27, 9}, new double[] {21, 28, 7}, new double[] {31, 28, 7}, new double[] {42, 29, 7},
        new double[] {54, 28, 7}), tones);
    this.all.put("cloud-small-" + this.frame, small.image());
  }

  /** Bright disc with soft rings around it. */
  void sun(String text) {
    int[] tones = ramp(text);
    Canvas c = new Canvas(80, 80);
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double far = Math.hypot(x - 39.5, y - 39.5);
        if (far < 24) {
          c.px(x, y, tones[far + (threshold(x, y) - .5) * 5 < 17 ? 2 : 1]);
        } else if (far < 27 || far < 36 && threshold(x, y) < (36 - far) / 17) {
          c.px(x, y, tones[0]);
        }
      }
    }
    this.all.put("sun-" + this.frame, c.image());
  }

  /** Full moon with craters, and a soft shine around it. */
  void moon(String text, String shine) {
    Canvas c = new Canvas(80, 80);
    int[] tones = ramp(text);
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double far = Math.hypot(x - 39.5, y - 39.5);
        if (far < 28) {
          double light = 3.7 - Math.hypot(x - 46, y - 32) * .055 + (Noise.line(x / 5.0 + 3) + Noise.line(y / 4.0 + 40) - 1) * .9;
          for (int[] crater : new int[][] {{28, 30, 6}, {48, 46, 8}, {52, 26, 4}, {30, 52, 4}, {40, 36, 3}, {24, 42, 3}, {42, 58, 3}}) {
            double inside = Math.hypot(x - crater[0], y - crater[1]) / crater[2];
            light += inside < .8 ? -1.2 + (x - crater[0] - y + crater[1]) * -.06 : inside < 1.15 ? (x - crater[0] - y + crater[1] < 0 ? .9 : -.3) : 0;
          }
          c.px(x, y, tone(tones, light + (threshold(x, y) - .5) * .7));
        } else if (far < 40 && threshold(x, y) < (40 - far) / 30) {
          c.px(x, y, rgb(shine));
        }
      }
    }
    this.all.put("sun-" + this.frame, c.image());
  }

  // --- land ---

  static Canvas canvas() {
    return new Canvas(WIDTH + EDGE * 2, HEIGHT);
  }

  static Line waves(int middle, int high, int times, double shift, int highToo, int timesToo) {
    return x -> {
      double part = (double) x / WIDTH * Math.TAU;
      return (int) Math.round(middle + Math.sin(part * times + shift) * high + Math.sin(part * timesToo + shift * 3) * highToo);
    };
  }

  /** Soft line through some points. After the last one it goes back to the first one. */
  static Line path(int[][] points) {
    return x -> {
      int i = points.length - 1;
      while (i > 0 && points[i][0] > x) {
        i--;
      }
      int[] from = points[i];
      int[] to = points[(i + 1) % points.length];
      double part = (double) (x - from[0]) / ((to[0] > from[0] ? to[0] : to[0] + WIDTH) - from[0]);
      double soft = (1 - Math.cos(part * Math.PI)) / 2;
      return (int) Math.round(from[1] + (to[1] - from[1]) * soft + Math.sin((double) x / WIDTH * Math.TAU * 13) * 1.5);
    };
  }

  /** Fills everything below a line with a meadow or with snow. Light and shadow lie in soft patches on the slope. */
  void hill(Canvas c, Line line, int[] tones, double pale, boolean grass) {
    int last = tones.length - 1;
    for (int x = 0; x < WIDTH; x++) {
      int top = line.at(x);
      int slope = line.at((x + 12) % WIDTH) - line.at((x + WIDTH - 12) % WIDTH);
      for (int y = top; y < HEIGHT; y++) {
        int depth = y - top;
        double light = last - .4 - depth * .045 - slope * .05 + (this.noise.at(x, y, 48, 14) - .5) * 2.6 + (this.noise.at(x, y, 12, 4) - .5) * 1.1;
        if (grass) {
          light += (this.noise.at(x, y, 2, 5) - .5) * 1.3;
        }
        light = depth == 0 ? last + .5 : depth < 3 ? Math.max(light, last - .6) : light;
        c.px(EDGE + x, y, mix(tone(tones, light + threshold(x, y) - .5), tones[last], pale));
      }
    }
    if (grass) {
      this.tufts(c, line, tones, pale);
    }
  }

  /** Single blades on the edge of a meadow, and small tufts all over it. */
  void tufts(Canvas c, Line line, int[] tones, double pale) {
    int last = tones.length - 1;
    for (int x = 0; x < WIDTH; x += this.random.between(2, 6)) {
      int high = this.random.between(2, 6);
      for (int row = 0; row < high; row++) {
        c.px(EDGE + x + (row > 2 ? this.random.below(2) : 0), line.at(x) - row, mix(tones[Math.max(0, last - 2 + row * 2 / high)], tones[last], pale));
      }
    }
    for (int i = 0; i < 520; i++) {
      int x = this.random.below(WIDTH);
      int y = line.at(x) + 8 + this.random.below(110);
      int tone = this.random.below(2);
      for (int blade = -1; blade < 2; blade++) {
        int high = blade == 0 ? 5 : 3;
        for (int row = 0; row < high; row++) {
          c.px(EDGE + x + blade * (row > 1 ? 2 : 1), y - row, mix(tones[Math.min(last, row == 0 ? tone : row + tone + 1)], tones[last], pale));
        }
      }
    }
  }

  /** Mountains side by side, each with a ridge between its bright and its dark side. */
  void range(Canvas c, int[][] peaks, int[] rock, int[] snow, int snowDepth, int haze, double pale) {
    for (int[] peak : peaks) {
      double wild = this.random.next() * 100;
      double slope = (double) (HEIGHT - peak[1]) / peak[2];
      for (int dx = -peak[2]; dx <= peak[2]; dx++) {
        int far = Math.abs(dx);
        double rough = (Noise.line(wild + dx / 17.0) - .5) * 20 + (Noise.line(wild + 50 + dx / 5.0) - .5) * 7 + (Noise.line(wild + 80 + dx / 1.7) - .5) * 2.4;
        int top = (int) Math.round(peak[1] + far * slope * (1.14 - .14 * far / peak[2]) + rough * Math.min(1, far / 20.0));
        for (int y = top; y < HEIGHT; y++) {
          int down = y - peak[1];
          double ridge = (Noise.line(wild + 20 + down / 19.0) - .5) * 34 * Math.min(1, down / 44.0) + (Noise.line(wild + 33 + down / 5.0) - .5) * 6;
          boolean bright = dx > ridge;
          int way = bright ? -down : down;
          // Smaller ridges run down on both sides.
          double streak = Noise.line(wild + (dx + way * .52) / 10.0) * .5 + Noise.line(wild + 9 + (dx + way * .3) / 4.0) * .28 + Noise.line(wild + 60 + down / 7.0 + dx / 11.0) * .22;
          double light = bright ? 2.2 + streak * 2.8 : -.3 + streak * 2.8;
          int color = tone(rock, light - (y - top < 2 && bright ? -.8 : 0) + (threshold(x4(peak[0] + dx), y) - .5) * .5);
          if (snow != null && down < snowDepth + (Noise.line(wild + 70 + dx / 6.0) - .5) * snowDepth * .8 + (Noise.line(wild + 90 + dx / 2.0) - .5) * 10 - (streak > .6 ? snowDepth * .3 : 0)) {
            color = tone(snow, bright ? 1.4 + streak * 3.2 : -.3 + streak * 2.6);
          }
          double mist = pale + Math.max(0, Math.min(1, (y - 116) / 160.0)) * (1 - pale) * .85;
          c.px(EDGE + peak[0] + dx, y, mix(color, haze, Math.floor(mist * 12 + threshold(x4(peak[0] + dx), y)) / 12));
        }
      }
    }
  }

  static int x4(int x) {
    return Math.floorMod(x, 4);
  }

  /** River or path that winds down a hill and gets wider on its way. */
  void stream(Canvas c, Line line, int x, int wide, int[] tones, int[] shore) {
    int top = line.at(x) + 1;
    double wild = this.random.next() * 50;
    for (int y = top; y < HEIGHT; y++) {
      double part = (double) (y - top) / (HEIGHT - top);
      double near = Math.sqrt(part);
      double middle = x + Math.sin(near * 9.5 + .3) * (8 + near * 62);
      double half = 2 + part * wide * .5 + (Noise.line(wild + y / 5.0) - .5) * 3;
      for (int dx = (int) -half - 2; dx <= half + 2; dx++) {
        int xx = (int) Math.round(middle) + dx;
        boolean edge = Math.abs(dx) > half - .5;
        double wave = this.noise.at(xx, y, 16, 2) * .65 + this.noise.at(xx, y, 5, 1) * .35;
        int color = edge ? shore[dx < 0 ? 0 : 1] : tone(tones, wave * tones.length * 1.25 - .5 - (dx < -half + 3 ? 1 : 0));
        c.px(EDGE + xx, y, color);
      }
    }
  }

  /** Water that falls down in thin threads, with foam at its end. */
  void fall(Canvas c, int x, int top, int width) {
    this.fall(c, x, top, width, ramp("5c9ccc 8cc4e4 bce4f4 e8f8fc ffffff"));
  }

  void fall(Canvas c, int x, int top, int width, int[] water) {
    for (int y = top; y < HEIGHT; y++) {
      int grow = width + (y - top) / 26;
      for (int dx = 0; dx < grow; dx++) {
        double thread = Noise.line(dx * 1.3 + x) * .7 + Noise.line(dx * .8 + (y - top) / 7.0) * .5;
        c.px(x + dx - (y - top) / 52, y, tone(water, thread * 5 - (dx == 0 ? 1 : 0) + (y - top < 2 ? 1 : 0)));
      }
    }
  }

  /** Water over the whole width, with waves that shine. */
  void water(Canvas c, int top, int[] tones) {
    for (int x = 0; x < WIDTH; x++) {
      for (int y = top; y < HEIGHT; y++) {
        double wave = this.noise.at(x, y, 40, 3) * .5 + this.noise.at(x, y, 12, 2) * .3 + this.noise.at(x, y, 4, 1) * .2;
        double light = (wave - .5) * 9 + 3 - (y - top) * .012;
        c.px(EDGE + x, y, y == top ? tones[tones.length - 1] : tone(tones, light));
      }
    }
  }

  /** Flat land in the water, with a sandy edge and foam. */
  void shore(Canvas c, int x, int y, int half, int[] tones) {
    for (int dx = -half; dx <= half; dx++) {
      double round = Math.sqrt(1 - Math.pow((double) dx / (half + 1), 2));
      int top = y - (int) Math.round(9 * round);
      int end = y + (int) Math.round(12 * round + this.noise.at(x + dx, 0, 8, 1) * 3);
      for (int yy = top; yy < end; yy++) {
        double light = tones.length - 1.2 - (yy - top) * .16 + (this.noise.at(x + dx, yy, 24, 6) - .5) * 2 + (this.noise.at(x + dx, yy, 2, 4) - .5) * 1.2;
        c.px(EDGE + x + dx, yy, yy == top ? tones[tones.length - 1] : tone(tones, light));
      }
      c.rect(EDGE + x + dx, end, 1, 2, rgb("c8a888"));
      c.rect(EDGE + x + dx, end + 2, 1, 1, rgb("8c6c64"));
      c.rect(EDGE + x + dx, end + 3, 1, 1, rgb("fff4fa"));
    }
  }

  void lilies(Canvas c, int[] places, int top) {
    for (int x : places) {
      for (int i = 0; i < 4; i++) {
        int px = EDGE + x + this.random.between(-22, 22);
        int py = top + this.random.below(22);
        c.notched(px, py, 9, 4, 1, rgb("4c8450"));
        c.rect(px + 2, py, 5, 1, rgb("88bc6c"));
        c.rect(px + 5, py + 2, 3, 1, rgb("6ca05c"));
        if (i % 2 == 0) {
          c.stamp(Sprites.SAKURA_SMALL, key("pPwy", "f08cac fcb8cc fff4f8 ffc850"), px + 2, py - 3);
        }
      }
    }
  }

  // --- things on the land ---

  void forest(Canvas c, Line line, int count, int low, int high, int[] tones, int[] snow) {
    for (int i = 0; i < count; i++) {
      int x = i * WIDTH / count + this.random.below(WIDTH / count);
      Scenery.fir(c, this.random, EDGE + x, line.at(x) + 3, this.random.between(low, high), tones, snow);
    }
  }

  void firs(Canvas c, Line line, int[][] places, int[] tones, int[] snow) {
    for (int[] at : places) {
      Scenery.fir(c, this.random, EDGE + at[0], line.at(at[0]) + 4, at[1], tones, snow);
    }
  }

  /** Grass around the lower edge of a rock, and a soft shadow, so it grows out of the meadow. */
  void nestle(Canvas c, int x, int ground, int half, int[] tones) {
    for (int dx = -half - 5; dx <= half + 5; dx++) {
      double side = (double) dx / half;
      int base = ground + 4 - (int) Math.round(Math.min(1.4, Math.pow(side, 4)) * 6);
      for (int row = 0; row < 3; row++) {
        if (threshold(x + dx, row) > row * .3) {
          c.px(x + dx, base + row, tones[row == 0 ? 0 : 1]);
        }
      }
      int high = this.random.between(1, 7);
      for (int row = 0; row < high; row++) {
        c.px(x + dx + (row > 3 ? this.random.below(2) : 0), base - row, tones[Math.min(tones.length - 1, 1 + row * 4 / 6)]);
      }
    }
  }

  void bushes(Canvas c, Line line, int[] places, int size, int[] leaves) {
    for (int x : places) {
      Scenery.bush(c, this.random, EDGE + x, line.at(x) + 6, size + this.random.below(5), leaves);
    }
  }

  /** Ears of wheat side by side, in rows that lie on the slope. */
  void wheat(Canvas c, Line line, int from, int to, int[] tones) {
    for (int row = 0; row < 5; row++) {
      for (int x = from; x < to; x += 3) {
        double edge = Math.min(1, Math.min(x - from, to - x) / 26.0 + (to - from == WIDTH ? 1 : 0));
        if (row * .2 > edge) {
          continue;
        }
        int y = line.at(Math.floorMod(x, WIDTH)) + row * 6 + this.random.below(3);
        int lean = this.random.below(2);
        c.rect(EDGE + x, y - 4, 1, 6, tones[row % 2]);
        c.rect(EDGE + x + lean, y - 8, 1, 4, tones[3 + this.random.below(2)]);
        c.px(EDGE + x + lean + 1, y - 7, tones[2]);
        c.px(EDGE + x + lean, y - 9, tones[5]);
      }
    }
  }

  /** Clouds below the islands. They cover everything under them. */
  void cloudSea(Canvas c, int top, int size, int[] tones) {
    for (int row = 0; row < 3; row++) {
      List<double[]> balls = new ArrayList<>();
      int count = WIDTH / size * 2;
      for (int i = 0; i < count; i++) {
        double x = EDGE + (double) i * WIDTH / count + this.random.below(size / 2);
        double y = top + row * size * .8 + Math.sin(i * Math.TAU * 3 / count + row * 2) * size * .28 + this.random.below(size / 3);
        double r = size * (.42 + this.random.next() * .5);
        balls.add(new double[] {x, y, r});
        // The same ball on the other side, so the clouds go on without a break.
        balls.add(new double[] {x < EDGE + WIDTH / 2.0 ? x + WIDTH : x - WIDTH, y, r});
      }
      int[] shaded = tones.clone();
      for (int i = 0; i < shaded.length; i++) {
        shaded[i] = mix(tones[i], tones[0], row * .22);
      }
      Canvas layer = new Canvas(c.width, c.height);
      Scenery.bank(layer, balls, shaded, size * .13);
      // What lies over the edge would come back on the other side.
      for (int y = 0; y < HEIGHT; y++) {
        for (int x = 0; x < EDGE; x++) {
          layer.clear(x, y);
          layer.clear(EDGE + WIDTH + x, y);
        }
      }
      c.over(layer);
    }
  }

  void flowers(Canvas c, Line line, int count, String petals, String middle) {
    int[] tones = ramp(petals);
    for (int i = 0; i < count; i++) {
      int x = this.random.below(WIDTH);
      int y = line.at(x) + 8 + this.random.below(60);
      int petal = tones[this.random.below(tones.length)];
      c.rect(EDGE + x + 1, y + 2, 1, 4, rgb(this.stem));
      if (i % 3 == 0) {
        c.rect(EDGE + x, y - 1, 3, 1, petal);
        c.rect(EDGE + x - 1, y, 5, 2, petal);
        c.rect(EDGE + x, y + 2, 3, 1, mix(petal, rgb("604860"), .25));
        c.rect(EDGE + x + 1, y, 1, 2, rgb(middle));
      } else {
        c.rect(EDGE + x, y, 3, 1, petal);
        c.rect(EDGE + x + 1, y - 1, 1, 3, petal);
        c.px(EDGE + x + 1, y, rgb(middle));
      }
    }
  }
}
