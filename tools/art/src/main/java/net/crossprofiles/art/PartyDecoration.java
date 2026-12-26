package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Pointed party hat with stripes and a bobble, between streamers and falling confetti. */
final class PartyDecoration extends Decoration {

  private static final int EDGE = rgb("1c1030");
  private static final int[][] COLORS = {Burst.RED, Burst.GOLD, Burst.BLUE, Burst.GREEN, Burst.PINK, Burst.VIOLET};

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    streamer(c, 6, frame, Burst.PINK, 0);
    streamer(c, 69, frame, Burst.BLUE, 2);
    streamer(c, 12, frame, Burst.GOLD, 4);
    streamer(c, 63, frame, Burst.GREEN, 1);
    for (int i = 0; i < 18; i++) {
      // Confetti at both sides of the face. It turns while it falls.
      double fall = ((double) frame / FRAMES + i * .29) % 1;
      double x = (i % 2 == 0 ? 2 + i * 3 % 13 : 61 + i * 5 % 14) + Math.sin(fall * Math.TAU * 2 + i) * 1.6;
      double y = 4 + fall * 68;
      int[] tones = COLORS[i % COLORS.length];
      boolean flat = (frame + i) % 4 < 2;
      c.rect((int) x, (int) y, flat ? 3 : 1, flat ? 1 : 3, tones[flat ? 2 : 1]);
    }
    double lean = sway(frame, 1.2);
    outlined(c, EDGE, layer -> hat(layer, lean));
    outlined(c, EDGE, layer -> {
      for (int ray = 0; ray < 8; ray++) {
        double angle = ray * Math.TAU / 8 + (double) frame / FRAMES * Math.PI / 4;
        Shape.fill(layer, Shape.line(37.5 + lean, 3.5, 37.5 + lean + Math.cos(angle) * 4, 3.5 + Math.sin(angle) * 3.4, 1.6), Burst.GOLD, (x, y) -> ray(angle));
      }
    });
    return c;
  }

  private static double ray(double angle) {
    return Math.sin(angle) < 0 ? 3 : 2;
  }

  private static void hat(Canvas c, double lean) {
    for (int y = 3; y < 19; y++) {
      double part = (y - 3) / 16.0;
      double half = 1 + part * 12.5;
      double middle = 37.5 + lean * (1 - part);
      for (double dx = -half; dx <= half; dx += .5) {
        double round = dx / half;
        int y2 = y + (int) Math.round((1 - round * round) * 2.4 * part);
        int stripe = Math.floorMod((int) Math.floor((y2 + dx * .55) / 3.4), 3);
        int[] tones = stripe == 0 ? Burst.VIOLET : stripe == 1 ? Burst.GOLD : Burst.PINK;
        c.px(middle + dx, y2, tones[round < -.3 ? 2 : round > .6 ? 0 : 1]);
      }
    }
    for (int x = 24; x <= 51; x++) {
      int y = 19 + (int) Math.round((1 - Math.pow((x - 37.5) / 13.5, 2)) * 2.4);
      c.rect(x, y - 1, 1, 3, rgb(x % 3 == 0 ? "fff0b0" : "ffffff"));
    }
  }

  /** Paper that hangs down in curls and turns. */
  private static void streamer(Canvas c, int x, int frame, int[] tones, double phase) {
    int length = 34 + (int) (phase * 6);
    for (int row = 0; row < length; row++) {
      double turn = row * .5 + phase + (double) frame / FRAMES * Math.TAU;
      int px = x + round(Math.sin(turn) * 2.6);
      c.rect(px, 22 + row, 2, 1, tones[Math.cos(turn) > 0 ? 2 : 1]);
    }
  }
}
