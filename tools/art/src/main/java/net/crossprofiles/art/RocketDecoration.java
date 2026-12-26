package net.crossprofiles.art;

/** Rockets that fly up at both sides of the head one after the other and burst over it in many colors. */
final class RocketDecoration extends Decoration {

  /** Frames that a rocket needs to get up. After that, its burst opens and goes out. */
  private static final int FLIGHT = 7;

  /** One rocket: its place, where it bursts, when it starts, and how it looks. */
  private record Rocket(int x, int top, int start, double size, Burst.Kind kind, int[] tones) {
  }

  private static final Rocket[] ROCKETS = {
      new Rocket(4, 9, 0, 15, Burst.Kind.FLOWER, Burst.RED),
      new Rocket(71, 10, 4, 15, Burst.Kind.RING, Burst.GREEN),
      new Rocket(2, 40, 8, 12, Burst.Kind.STAR, Burst.GOLD),
      new Rocket(73, 42, 12, 13, Burst.Kind.FLOWER, Burst.BLUE),
      new Rocket(25, 1, 6, 10, Burst.Kind.RING, Burst.PINK),
      new Rocket(50, 0, 14, 11, Burst.Kind.FLOWER, Burst.VIOLET)
  };

  /** A burst on one side, and a rocket on the other. */
  @Override
  int stillFrame() {
    return 0;
  }

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    for (Rocket rocket : ROCKETS) {
      int step = Math.floorMod(frame - rocket.start, FRAMES);
      if (step >= FLIGHT) {
        Burst.draw(c, rocket.x, rocket.top, rocket.size, rocket.kind, rocket.tones, (step - FLIGHT + 1) / 4.5);
      }
    }
    for (Rocket rocket : ROCKETS) {
      int step = Math.floorMod(frame - rocket.start, FRAMES);
      // The two in the middle only show up as a burst, or they would fly through the face.
      if (step < FLIGHT && (rocket.x < 14 || rocket.x > 61)) {
        double part = (double) step / FLIGHT;
        int y = round(62 - (62 - rocket.top) * (1 - Math.pow(1 - part, 1.6)));
        for (int i = 0; i < 9; i++) {
          // Trail of sparks that gets thinner and darker.
          int sway = (i * 7 + step * 3) % 3 - 1;
          c.px(rocket.x + (i < 3 ? 0 : sway), y + 13 + i, Burst.GOLD[i < 2 ? 3 : i < 5 ? 2 : i < 7 ? 1 : 0]);
          if (i < 3) {
            c.px(rocket.x + 1, y + 13 + i, Burst.GOLD[2]);
          }
        }
        Burst.rocket(c, rocket.x, y, rocket.tones, 3);
      }
    }
    return c;
  }
}
