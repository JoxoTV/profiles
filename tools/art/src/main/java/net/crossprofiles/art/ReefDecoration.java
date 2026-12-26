package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Reef around the head: corals below, seaweed that sways at both sides, and fish that swim over it. */
final class ReefDecoration extends Decoration {

  /** Picture of the loop in which a bubble pops. */
  private static final int POP = 12;

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    double sway = sway(frame, .05);
    Reef.blades(c, 7, 73, 58, Reef.WEED, .02 + sway, -.05 + sway, .06 + sway);
    Reef.blades(c, 69, 73, 64, Reef.WEED, -.06 + sway, .02 + sway, -.02 + sway);
    Reef.fan(c, 12, 74, 24, 1, Reef.VIOLET);
    Reef.fan(c, 64, 74, 24, -1, Reef.PINK);
    Reef.tubes(c, 54, 75, 15, Reef.GOLD);
    Reef.tubes(c, 23, 75, 14, Reef.ORANGE);
    Reef.brain(c, 38, 75, 8, Reef.BLUE);
    // Bubbles rise at the sides, from the corals up to the fish, and there they pop.
    int[][] bubbles = {{4, 0, 3}, {71, 5, 3}, {10, 9, 2}, {66, 12, 2}, {2, 7, 1}, {74, 2, 1}};
    for (int[] bubble : bubbles) {
      int step = (frame + bubble[1]) % FRAMES;
      int x = bubble[0] + round(sway(frame, 1, bubble[1]));
      if (step < POP) {
        bubble(c, x, 62 - step * 4, bubble[2]);
      } else if (step < POP + 2) {
        pop(c, x, 62 - POP * 4, bubble[2] + 1 + (step - POP) * 2);
      }
    }
    int swim = frame < FRAMES / 2 ? frame : FRAMES - frame;
    c.stamp(OceanTheme.FISH, key("kOoW", "3a1408 ff9438 d85c14 fff4e8"), 8 + swim * 3, 3 + round(sway(frame, 1)), frame < FRAMES / 2);
    c.stamp(OceanTheme.FISH, key("kOoW", "0c2440 58b4f8 2c78cc ffe458"), 54 - swim * 2, 8 + round(sway(frame, 1, 2)), frame >= FRAMES / 2);
    return c;
  }

  /** Small drops that jump away in all directions. */
  private static void pop(Canvas c, int x, int y, int far) {
    for (int i = 0; i < 8; i++) {
      double angle = i * Math.TAU / 8;
      c.px(x + round(Math.cos(angle) * far), y + round(Math.sin(angle) * far), rgb(i % 2 == 0 ? "ffffff" : "8cd8ec"));
    }
  }

  private static void bubble(Canvas c, int x, int y, int size) {
    int[] tones = ramp("3c8cb0 8cd8ec ffffff");
    if (size == 1) {
      c.px(x, y, tones[1]);
      return;
    }
    for (int dy = -size; dy <= size; dy++) {
      for (int dx = -size; dx <= size; dx++) {
        double far = Math.hypot(dx, dy);
        if (far > size - .9 && far < size + .3) {
          c.px(x + dx, y + dy, dx + dy < -size / 2 ? tones[2] : dx + dy > size ? tones[0] : tones[1]);
        }
      }
    }
    c.px(x - 1, y - 1, rgb("ffffff"));
  }
}
