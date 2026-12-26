package net.crossprofiles.art;

/** Rockets that fly up at both sides of the head one after the other and burst over it in many colors. */
final class RocketDecoration extends Decoration {

  /** Frames that a rocket needs to get up. After that, its burst opens and goes out. */
  private static final int FLIGHT = 7;

  /** One rocket: its place, where it bursts, when it starts, and how it looks. */
  private record Rocket(int x, int top, int start, double size, Burst.Kind kind, int[] tones) {
  }

  private static final Rocket[] ROCKETS = {
      new Rocket(7, 14, 0, 12, Burst.Kind.FLOWER, Burst.RED),
      new Rocket(68, 15, 4, 12, Burst.Kind.RING, Burst.GREEN),
      new Rocket(5, 40, 8, 10, Burst.Kind.STAR, Burst.GOLD),
      new Rocket(70, 42, 12, 10, Burst.Kind.FLOWER, Burst.BLUE),
      new Rocket(27, 7, 6, 8, Burst.Kind.RING, Burst.PINK),
      new Rocket(49, 7, 14, 8, Burst.Kind.FLOWER, Burst.VIOLET)
  };

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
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
        int y = round(68 - (68 - rocket.top) * (1 - Math.pow(1 - part, 1.6)));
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
