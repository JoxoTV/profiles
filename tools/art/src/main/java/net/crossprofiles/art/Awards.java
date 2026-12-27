package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Shape.ellipse;
import static net.crossprofiles.art.Shape.smooth;
import static net.crossprofiles.art.Shape.line;
import static net.crossprofiles.art.Shape.roundBox;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small badges in the box below the player head. They have three pixels for every pixel of the frame, so they show
 * a lot of details when they are big. BadgeCatalog.java in the addon lists the same ids and sizes.
 */
final class Awards {

  private static final int SIZE = 24;
  private static final double MID = (SIZE - 1) / 2.0;
  private static final int TOOL_EDGE = rgb("10122e");

  private Awards() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> all = new LinkedHashMap<>();
    all.put("og", og());
    all.put("staff", tools());
    all.put("champion", PlayerAwards.trophy());
    all.put("designer", PlayerAwards.palette());
    all.put("creator", PlayerAwards.clapperboard());
    all.put("beta", PlayerAwards.flask());
    all.put("flame", PlayerAwards.flame());
    all.put("chatterbox", PlayerAwards.chatterbox());
    all.put("collector", PlayerAwards.chest());
    all.put("anniversary", PlayerAwards.anniversary());
    all.put("friends", PlayerAwards.friends());
    all.put("nightowl", PlayerAwards.owl());
    all.put("birthday", PlayerAwards.cake());
    all.put("unstoppable", GoalAwards.soulFlame());
    all.put("explorer", GoalAwards.compass());
    all.put("globetrotter", GoalAwards.globe());
    all.put("earlybird", GoalAwards.rooster());
    all.put("busybee", GoalAwards.bee());
    all.put("saver", GoalAwards.pig());
    all.put("midnight", GoalAwards.firework());
    all.put("perfectweek", GoalAwards.calendar());
    all.put("bestfriends", GoalAwards.hearts());
    for (int level = 1; level <= 5; level++) {
      all.put("favorite" + level, GoalAwards.reputation(level));
      all.put("veteran" + level, GoalAwards.medal(level));
      all.put("generous" + level, GoalAwards.present(level));
    }
    all.put("famous", GoalAwards.celebrity());
    all.put("compass", CozyAwards.compass());
    all.put("petfriend", CozyAwards.paw());
    all.put("frozen", CozyAwards.frozen());
    all.put("cozy", CozyAwards.snail());
    all.put("bughunter1", beetle("14161a", "565c66 8a919c b8bec8", "767c87", "767c87", "767c87", "767c87", "767c87", "767c87"));
    all.put("bughunter2", beetle("0a200e", "1f6c30 38a048 7cd880", "3cb048", "3cb048", "3cb048", "3cb048", "3cb048", "3cb048"));
    all.put("bughunter3", beetle("2a1602", "9a5c10 d8942c ffdc78", "f0a820", "f0a820", "f0a820", "f0a820", "f0a820", "f0a820"));
    all.put("bughunter4", beetle("171029", "6a5ca8 a89ce0 e8e2ff", "f04848", "f88830", "f4d030", "40cc60", "3c9cf4", "a858f0"));
    // On the card, they stand in one row.
    all.replaceAll((id, badge) -> badge.centered());
    return all;
  }

  // --- OG ---

  /** Heavy golden letters full of small nuggets, with a polished edge, a band of light, and small stars. */
  private static Canvas og() {
    int[] gold = ramp("6e3808 98560e c47a1a e69e2a fabe40 ffd85e fff09c fffde4");
    int edge = rgb("341602");
    Canvas c = new Canvas(36, 21);
    Shape o = roundBox(1, 2, 16, 18, 6).without(roundBox(6.6, 7.4, 10.4, 12.6, 1.8));
    Shape g = roundBox(19, 2, 34, 18, 6).without(roundBox(24.6, 7.4, 28.4, 12.6, 1.8)).without((x, y) -> x > 27 && y > 7.4 && y < 9.6)
        .and((x, y) -> x >= 27 && x <= 34 && y >= 9.6 && y <= 13);
    Shape.Tone polished = (x, y) -> {
      double band = x + y * .8;
      boolean shine = band > 13.5 && band < 16.5 || band > 31 && band < 34 || band > 36 && band < 37.5;
      return 5.4 - (y - 2) / 4.2 + (shine ? 1.5 : 0);
    };
    for (Shape letter : new Shape[] {o, g}) {
      Decoration.outlined(c, edge, layer -> smooth(layer, letter, gold, polished));
    }
    Decoration.sparkle(c, 33, 2, 3, rgb("ffffff"), rgb("fff2b0"));
    Decoration.sparkle(c, 3, 17, 2, rgb("ffffff"), rgb("fff2b0"));
    c.px(20, 5, rgb("ffffff"));
    return c;
  }

  // --- staff ---

  /** Crossed wrench and hammer. */
  private static Canvas tools() {
    Canvas c = wrench();
    c.over(hammer());
    return c;
  }

  static Canvas wrench() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape jaw = ellipse(5.6, 5.6, 4.6, 4.6).without(line(0, 0, 5.6, 5.6, 3.4));
    Shape wrench = line(7, 7, 18, 18, 3.8).and(jaw).and(ellipse(18.4, 18.4, 3.4, 3.4)).without(ellipse(18.6, 18.6, 1.1, 1.1));
    Decoration.outlined(c, TOOL_EDGE, layer -> smooth(layer, wrench, ramp("5c6494 8890c4 b4bce8 dce2ff ffffff"), (x, y) -> 2.4 + (x - y) * .35));
    return c;
  }

  static Canvas hammer() {
    Canvas c = new Canvas(SIZE, SIZE);
    Shape handle = line(3.6, 19.4, 15, 8, 3);
    Decoration.outlined(c, TOOL_EDGE, layer -> {
      smooth(layer, handle, ramp("5c3414 8c5424 bc7c3c e0a860 f8d090"), (x, y) -> 2.5 - (x + y - 23) * .5);
      // Leather around the grip.
      for (int y = 14; y < SIZE; y++) {
        for (int x = 0; x < 10; x++) {
          if (handle.contains(x, y) && Math.floorMod(x - y, 4) < 2) {
            layer.px(x, y, rgb(x + y < 23 ? "6a3c4c" : "44222e"));
          }
        }
      }
    });
    // The head lies across the handle: a broad face on the right and a thin peen on the left.
    Shape head = (x, y) -> {
      double along = (x - y) / Math.sqrt(2) - 7.4;
      double across = (x + y - 23) / Math.sqrt(2);
      double thick = across > 4.4 ? 3.1 : across > 3.4 ? 1.9 : across > -3 ? 2.6 : 2.6 + (across + 3) * .42;
      return across > -7 && across < 7 && Math.abs(along) <= thick;
    };
    Decoration.outlined(c, TOOL_EDGE, layer -> smooth(layer, head, ramp("2c348c 4450cc 5f70f8 8c9cff c4ccff"), (x, y) -> 2.4 + ((x - y) / Math.sqrt(2) - 7.4) * .55));
    return c;
  }

  // --- bug hunter ---

  /**
   * Beetle with a shining shell.
   *
   * @param body dark, middle, and light tone of the legs and the head
   * @param shell colors of the shell from left to right
   */
  private static Canvas beetle(String outline, String body, String... shell) {
    int edge = rgb(outline);
    int[] tones = ramp(body);
    Canvas c = new Canvas(SIZE, SIZE);
    int[][] legs = {{6, 10, 3, 8, 1, 9}, {5, 14, 2, 14, 0, 16}, {6, 18, 3, 20, 2, 23}, {10, 3, 8, 1, 6, 1}};
    for (int[] leg : legs) {
      Shape half = line(leg[0], leg[1], leg[2], leg[3], 1.6).and(line(leg[2], leg[3], leg[4], leg[5], 1.2));
      smooth(c, (x, y) -> half.contains(x, y) || half.contains(SIZE - 1 - x, y), tones, (x, y) -> 1.5);
    }
    Decoration.outlined(c, edge, layer -> smooth(layer, ellipse(MID, 4.6, 3.2, 2.6), tones, (x, y) -> 1.4));
    for (int eye : new int[] {9, 14}) {
      c.px(eye, 4, rgb("ffffff"));
      c.px(eye, 5, edge);
    }
    Decoration.outlined(c, edge, layer -> smooth(layer, ellipse(MID, 8, 5.2, 2.7), tones, (x, y) -> 1.8 - (x - MID) * .12));
    Decoration.outlined(c, edge, layer -> shell(layer, edge, shell));
    return c;
  }

  private static void shell(Canvas c, int edge, String[] colors) {
    Shape shell = ellipse(MID, 15.2, 6.8, 7.4).without((x, y) -> y < 9.6);
    ArtRandom random = new ArtRandom(3);
    int[][] spots = {{8, 13}, {15, 13}, {7, 17}, {16, 17}, {9, 20}, {14, 20}};
    for (int y = 0; y < SIZE; y++) {
      for (int x = 0; x < SIZE; x++) {
        if (!shell.contains(x, y)) {
          continue;
        }
        int color = rgb(colors[Math.max(0, Math.min(colors.length - 1, (int) ((x - 5) / 14.0 * colors.length)))]);
        // Round surface with light from the upper left.
        double light = .14 - (x - MID) * .042 - (y - 14) * .042;
        light += !shell.contains(x - 1, y - 1) ? .16 : 0;
        light -= !shell.contains(x + 1, y + 1) ? .22 : 0;
        boolean spot = false;
        for (int[] at : spots) {
          spot |= Math.hypot(x - at[0], y - at[1]) < 1.2;
        }
        // The shell is split in the middle, and its wings open a little at the end.
        boolean gap = Math.abs(x - MID) < (y > 19 ? 1.6 : .6);
        c.px(x, y, spot ? mix(edge, color, .18) : gap ? x < MID ? edge : mix(color, 0xFFFFFF, .3) : shade(color, Math.rint(light * 9) / 9));
      }
    }
    // Reflection of the sky.
    c.rect(8, 11, 2, 1, 0xFFFFFF);
    c.rect(7, 12, 1, 2, 0xFFFFFF);
  }

  /** Makes a color brighter above zero and darker below it. */
  private static int shade(int color, double light) {
    return light > 0 ? mix(color, 0xFFFFFF, light) : mix(color, 0x000000, -light);
  }
}
