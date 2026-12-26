package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** White planet with a ring, clouds, and a little moon that flies around the head. */
final class PlanetDecoration extends Decoration {

  private static final int EDGE = rgb("10101e");
  private static final int[] RING = ramp("6c6e8c 9496b4 c0c2d8 e4e6f4 ffffff");
  private static final int[] MOON = ramp("8c5c3c c08c54 ecc080 ffe8bc fffaf0");

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    int[][] stars = {{36, 5, 0}, {56, 4, 6}, {84, 12, 11}, {-10, 40, 4}, {85, 44, 14}, {48, 84, 9}, {-8, 58, 12}};
    for (int[] star : stars) {
      sparkle(c, star[0], star[1], Math.max(1, twinkle(frame, star[2])), rgb("ffffff"), rgb("b0b4e0"));
    }
    double angle = Math.toRadians(frame * 360.0 / FRAMES);
    boolean behind = Math.sin(angle) < 0;
    double along = Math.cos(angle) * 43;
    double across = Math.sin(angle) * 13;
    double tilt = Math.toRadians(24);
    double mx = MID + along * Math.cos(tilt) - across * Math.sin(tilt);
    double my = MID + 5 + along * Math.sin(tilt) + across * Math.cos(tilt);
    if (behind) {
      this.moon(c, mx, my, 3.6);
      // The head hides the moon on its way back.
      for (int y = 14; y < 62; y++) {
        for (int x = 14; x < 62; x++) {
          c.clear(x, y);
        }
      }
    }
    double a = sway(frame, 1.2);
    Skies.cloud(c, EDGE, PlanetTheme.LILAC, null, null, EclipseDecoration.moved(-a, new double[][] {{58, 74, 4}, {66, 70, 7}, {75, 72, 6}, {81, 76, 4}, {70, 77, 5}}));
    Skies.ring(c, 10, 9, 16, 21, .3, -22, RING, false);
    outlined(c, EDGE, layer -> Skies.planet(layer, 10, 9, 13, PlanetTheme.PLANET, -22, 3.1));
    Skies.ring(c, 10, 9, 16, 21, .3, -22, RING, true);
    outlined(c, EDGE, layer -> Skies.planet(layer, 71, 8 + sway(frame, 1, 1), 7, PlanetTheme.LILAC, 24, 8.4));
    Skies.cloud(c, EDGE, PlanetTheme.MIST, null, null, EclipseDecoration.moved(a, new double[][] {{-6, 70, 4}, {0, 64, 7}, {10, 66, 8}, {22, 71, 7}, {33, 75, 6}, {42, 78, 4}, {4, 74, 7}, {16, 77, 6}, {28, 80, 4}}));
    Skies.cloud(c, EDGE, PlanetTheme.MIST, null, null, EclipseDecoration.moved(-a, new double[][] {{-6, 27, 3}, {-1, 24, 4}, {6, 23, 5}, {13, 26, 3}}));
    if (!behind) {
      this.moon(c, mx, my, 4.4);
    }
    return c;
  }

  private void moon(Canvas c, double x, double y, double r) {
    outlined(c, EDGE, layer -> Skies.planet(layer, x, y, r, MOON, 30, 6.6));
  }

  @Override
  int stillFrame() {
    return 0;
  }
}
