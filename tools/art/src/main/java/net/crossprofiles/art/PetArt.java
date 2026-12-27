package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.crossprofiles.art.PetRig.Eyes;

/** The ten animals, in all colors and in five stages from a baby to a master. */
final class PetArt {

  /** Draws one picture of an animal. */
  private interface Drawing {
    void draw(PetRig rig);
  }

  private static final int STAGES = 5;
  private static final Map<String, int[]> TONES = Map.ofEntries(
      Map.entry("brown", ramp("2c160c 6c3c20 a06438 c88c58 ecbc88")), Map.entry("pink", ramp("5c1838 c04c7c f084ac ffb4d0 ffe4f0")), Map.entry("blue", ramp("101c50 2c54b0 5088e4 88b8ff cce4ff")),
      Map.entry("green", ramp("0c3018 2c7834 54b04c 8cdc70 d0f8a8")), Map.entry("gold", ramp("4c2c04 b07810 ecb030 ffdc6c fff8c4")), Map.entry("orange", ramp("4c1c08 b8541c ec8434 ffb468 ffe0b4")),
      Map.entry("black", ramp("08080e 20202c 363646 545468 8484a0")), Map.entry("white", ramp("3c3c54 a4a8c4 dcdfee f6f7ff ffffff")), Map.entry("gray", ramp("1c1e28 54586c 868ca0 b0b6c8 dce0ec")),
      Map.entry("tabby", ramp("2c1c10 74502c a87c4c d0a874 f4d8ac")), Map.entry("yellow", ramp("4c3404 c88c10 fcc82c ffe474 fffacc")), Map.entry("red", ramp("3c060c 9c1820 dc3834 ff6c5c ffb8a0")),
      Map.entry("purple", ramp("28104c 6434a8 9860dc c494fc ecd4ff")), Map.entry("ice", ramp("0c3454 3c84b4 74c0e8 b4e8ff f4feff")));
  private static final int[] CREAM = ramp("8c6c54 dcc0a0 f8e4c8 fff8ec ffffff");
  private static final int[] SKIN = ramp("4c2c10 b08844 e4bc74 fcdca4 fff8dc");

  private PetArt() {
  }

  private static Map<String, List<String>> kinds() {
    Map<String, List<String>> kinds = new LinkedHashMap<>();
    kinds.put("snail", List.of("brown", "pink", "blue", "green", "gold"));
    kinds.put("cat", List.of("orange", "black", "white", "gray", "tabby"));
    kinds.put("frog", List.of("green", "blue", "yellow", "red", "brown"));
    kinds.put("bee", List.of("yellow", "orange", "pink", "blue", "white"));
    kinds.put("turtle", List.of("green", "brown", "blue", "gold", "gray"));
    kinds.put("fox", List.of("orange", "white", "black", "gray", "brown"));
    kinds.put("bat", List.of("brown", "black", "white", "purple", "red"));
    kinds.put("octopus", List.of("pink", "blue", "orange", "purple", "green"));
    kinds.put("ghost", List.of("white", "blue", "pink", "green", "black"));
    kinds.put("dragon", List.of("red", "green", "black", "purple", "ice"));
    return kinds;
  }

  private static Drawing drawing(String kind) {
    return switch (kind) {
      case "snail" -> PetArt::snail;
      case "cat" -> PetArt::cat;
      case "frog" -> PetArt::frog;
      case "bee" -> PetArt::bee;
      case "turtle" -> PetArt::turtle;
      case "fox" -> PetArt::fox;
      case "bat" -> PetArt::bat;
      case "octopus" -> PetArt::octopus;
      case "ghost" -> PetArt::ghost;
      default -> PetArt::dragon;
    };
  }

  private static PetRig rig(String kind, String color, int stage, int pose) {
    int[] fur = TONES.get(color);
    int[] soft = color.equals("white") ? ramp("6c7090 ccd0e4 f4f6ff ffffff ffffff") : color.equals("black") ? ramp("14141e 484858 70708a a0a0bc d0d0e4") : CREAM;
    int[] accent = switch (color) {
      case "gold", "yellow", "orange" -> ramp("6c1c0c d84c20 ff8c3c ffc474 fff0c8");
      case "blue", "ice" -> ramp("0c4458 1c9cb4 48dce0 a8fff4 ffffff");
      case "green" -> ramp("4c4c04 b8b818 f0ec48 fffc9c ffffff");
      case "black", "purple" -> ramp("4c0c5c b438d0 ec70fc ffb4ff ffffff");
      case "white", "gray" -> ramp("1c3c7c 3c84dc 70b8ff b8e0ff ffffff");
      default -> ramp("6c3c04 dc981c ffd04c fff098 ffffff");
    };
    PetRig rig = new PetRig(stage, pose, fur, soft, accent);
    drawing(kind).draw(rig);
    return rig;
  }

  /** @param places tells the addon where the head and the neck are. There is a line for every stage of an animal, with five numbers for every picture */
  static void draw(Map<String, BufferedImage> all, StringBuilder places) {
    for (Map.Entry<String, List<String>> kind : kinds().entrySet()) {
      String name = kind.getKey();
      Canvas sheet = new Canvas(PetRig.SIZE * PetRig.POSES, PetRig.SIZE * STAGES * kind.getValue().size());
      for (int color = 0; color < kind.getValue().size(); color++) {
        for (int stage = 0; stage < STAGES; stage++) {
          for (int pose = 0; pose < PetRig.POSES; pose++) {
            sheet.over(rig(name, kind.getValue().get(color), stage, pose).c, pose * PetRig.SIZE, (color * STAGES + stage) * PetRig.SIZE);
          }
        }
      }
      all.put("pet_" + name, sheet.image());
      Canvas items = new Canvas(PetRig.SIZE * PetItems.COUNT, PetRig.SIZE * STAGES);
      for (int stage = 0; stage < STAGES; stage++) {
        places.append(name);
        for (int pose = 0; pose < PetRig.POSES; pose++) {
          for (int number : rig(name, kind.getValue().get(0), stage, pose).places()) {
            places.append(' ').append(number);
          }
        }
        places.append('\n');
        for (int item = 0; item < PetItems.COUNT; item++) {
          items.over(PetItems.draw(item, name, rig(name, kind.getValue().get(0), stage, 0)), item * PetRig.SIZE, stage * PetRig.SIZE);
        }
      }
      all.put("pet_items_" + name, items.image());
    }
  }

  /** The cat as a statue, in the colors of its rig. */
  static void sculpture(PetRig rig) {
    cat(rig);
  }

  // --- animals that sit on their hind legs ---

  private static void cat(PetRig r) {
    int[] fur = r.fur;
    boolean stripes = fur == TONES.get("tabby") || fur == TONES.get("orange") || r.marked();
    int mark = r.marked() ? r.accent[2] : fur[1];
    double h = r.head();
    if (r.is(PetRig.SLEEP)) {
      r.limb(12, 5, 19, 6, 14, 1.6, 2.6, 2.2, fur);
      r.ball(2, 7.5, 15, 7.6, fur);
      stripe(r, stripes, mark, 3, 14, 4, 11, 8, 13.6, 8.6, 10.6);
      r.ball(-8, 9, 9.6 * h, 7.8 * h, fur);
      ear(r, -15, 14, -14, 21, -8.6, 16.6, false);
      ear(r, -1, 14, -2.4, 21, -7.6, 16.6, false);
      r.patch(-8, 6, 4.4, 2.8, r.soft);
      r.eyes(-12, -4, 9.4, 0, Eyes.CLOSED);
      r.nose(-8, 7.6, rgb("f08088"));
      r.limb(12, 2.2, 0, .8, -4, 2, 2.2, 1.8, fur);
      r.anchors(-8, 16.4 + (h - 1) * 8, -4, 4);
      return;
    }
    if (r.is(PetRig.ACT + 2)) {
      // Stretches: the front goes down, and the back stays up.
      r.limb(11, 14, 18, 20, 15, 28, 2.4, 1.8, fur);
      r.ball(8, 9, 7.6, 8.6, fur);
      r.ball(0, 7, 10, 6.4, fur);
      stripe(r, stripes, mark, 5, 16, 5.6, 12, 9, 17, 9.4, 13);
      r.limb(-6, 4, -12, 2, -17, 1.6, 2.2, 2.2, fur);
      r.limb(-3, 3.6, -9, 1.4, -13, 1.2, 2.2, 2.2, fur);
      r.ball(-7, 11, 9.6 * h, 8 * h, fur);
      ear(r, -15, 15.4, -15, 23, -8.6, 18.4, false);
      ear(r, 0, 15.4, -.4, 23, -6, 18.4, false);
      r.patch(-7.6, 8, 4.2, 2.8, r.soft);
      r.eyes(-11.6, -3, 11.6, 0, Eyes.HAPPY);
      r.nose(-7.4, 9.6, rgb("f08088"));
      r.mouth(-7.4, 8.4, true);
      r.anchors(-7, 18.4 + (h - 1) * 8, -4, 5);
      return;
    }
    double breath = r.is(PetRig.BREATH) ? .8 : 0;
    r.lift = r.is(PetRig.HAPPY) ? 4 : 0;
    double tail = r.is(PetRig.BREATH) ? 4 : r.is(PetRig.HAPPY) ? 7 : 0;
    r.limb(8, 3, 18, 3, 16 - tail * .5, 14 + tail, 2.5, 2.1, fur);
    r.ball(0, 9, 9.4, 9.4, fur);
    r.patch(0, 9, 5, 6.4, r.soft);
    stripe(r, stripes, mark, -8.6, 11, -5.6, 10, 8.6, 11, 5.6, 10, -8.8, 7, -6, 6.4, 8.8, 7, 6, 6.4);
    r.ball(-4.2, 2.4, 3.3, 2.7, fur);
    boolean washes = r.is(PetRig.ACT) || r.is(PetRig.ACT + 1);
    if (!washes) {
      r.ball(4.2, 2.4, 3.3, 2.7, fur);
    }
    double y = 23 + breath + (h - 1) * 6;
    ear(r, -11 * h, y + 3, -10.4 * h, y + 14.6 * h, -2.6, y + 7.6 * h, true);
    ear(r, 11 * h, y + 3, 10.4 * h, y + 14.6 * h, 2.6, y + 7.6 * h, true);
    r.ball(0, y, 11.4 * h, 9 * h, fur);
    stripe(r, stripes, mark, 0, y + 8.4 * h, 0, y + 5.4, -3, y + 8 * h, -2.8, y + 5.8, 3, y + 8 * h, 2.8, y + 5.8);
    r.patch(0, y - 3.8, 5, 3.4, r.soft);
    r.eyes(-5.2 * h, 5.2 * h, y + .4, r.accent[2], washes ? Eyes.CLOSED : PetRig.look(r));
    r.nose(0, y - 2.4, rgb("f08088"));
    r.mouth(0, y - 4, r.is(PetRig.HAPPY));
    int whisker = r.soft[1];
    r.line(whisker, -9, y - 2.6, -13.6, y - 1.8);
    r.line(whisker, -9, y - 4.4, -13, y - 5.2);
    r.line(whisker, 9, y - 2.6, 13.6, y - 1.8);
    r.line(whisker, 9, y - 4.4, 13, y - 5.2);
    if (washes) {
      double up = r.is(PetRig.ACT) ? 0 : 3;
      r.limb(5, 7, 10, 10, 6.6, y - 5 + up, 2.6, 2.6, fur);
    }
    if (r.master()) {
      r.medal(0, y - 10.4);
    }
    r.anchors(0, y + 9 * h, 0, y - 9 * h + .6);
  }

  private static void stripe(PetRig r, boolean on, int color, double... lines) {
    for (int i = 0; on && i + 3 < lines.length; i += 4) {
      r.line(color, lines[i], lines[i + 1], lines[i + 2], lines[i + 3]);
    }
  }

  /** Pointed ear with a pink inside. */
  private static void ear(PetRig r, double x0, double y0, double tipX, double tipY, double x1, double y1, boolean front) {
    r.poly(r.fur, 2.6, x0, y0, tipX, tipY, x1, y1);
    double mx = (x0 + x1 + tipX) / 3;
    double my = (y0 + y1 + tipY) / 3;
    double in = front ? .52 : .45;
    r.flat(rgb("f4a0a8"), mx + (x0 - mx) * in, my + (y0 - my) * in, mx + (tipX - mx) * in, my + (tipY - my) * in, mx + (x1 - mx) * in, my + (y1 - my) * in);
  }

  private static void fox(PetRig r) {
    int[] fur = r.fur;
    int[] tip = fur == TONES.get("white") ? ramp("3c3c54 8ca4d4 b8ccf0 dce8ff ffffff") : ramp("8c7868 dcd0c4 fbf6f0 ffffff ffffff");
    int[] sock = fur == TONES.get("black") ? ramp("08080e 14141c 20202c 34343f 50505f") : ramp("140c0c 34201c 4c3028 684840 8c6c60");
    double h = r.head();
    if (r.is(PetRig.SLEEP) || r.is(PetRig.ACT)) {
      // Curls up, and the tail lies around everything.
      r.ball(0, 7.6, 14, 7.6, fur);
      ear(r, -14, 12, -13.4, 20.6, -7, 15, false);
      ear(r, -1, 12, -1.6, 20.6, -6.4, 15, false);
      r.ball(-7.4, 9, 8.8 * h, 6.8 * h, fur);
      r.patch(-11, 6.6, 4.4, 3, tip);
      r.patch(-4, 6.6, 4.4, 3, tip);
      r.eyes(-11.4, -3.6, 9.2, 0, r.is(PetRig.ACT) ? Eyes.OPEN : Eyes.CLOSED);
      r.nose(-7.4, 6.4, rgb("20141c"));
      r.limb(13, 8, 13, 0, 0, 1.6, 4.4, 4, fur);
      r.limb(0, 1.8, -5, 1.6, -8, 3, 3.8, 1.4, tip);
      r.anchors(-7.4, 15.4 + (h - 1) * 7, 0, 4);
      return;
    }
    double breath = r.is(PetRig.BREATH) ? .8 : 0;
    r.lift = r.is(PetRig.HAPPY) ? 4 : 0;
    double wag = r.is(PetRig.BREATH) ? 3 : r.is(PetRig.HAPPY) ? 5 : 0;
    r.limb(7, 4, 20, 1, 17, 14 + wag, 3.6, 5.4, fur);
    r.limb(17.4, 14 + wag, 17, 19 + wag, 13.4, 22 + wag, 4.8, 1.2, tip);
    r.ball(0, 9, 8.8, 9.2, fur);
    r.patch(0, 10, 5, 7, tip);
    r.ball(-4, 2.4, 3, 2.6, sock);
    r.ball(4, 2.4, 3, 2.6, sock);
    double y = 22.6 + breath + (h - 1) * 6;
    double twitch = r.is(PetRig.ACT + 1) ? 2.6 : 0;
    ear(r, -11.4 * h, y + 2, -12 * h - twitch, y + 17 * h - twitch, -2.4, y + 7 * h, true);
    ear(r, 11.4 * h, y + 2, 12 * h, y + 17 * h, 2.4, y + 7 * h, true);
    for (int side : new int[] {-1, 1}) {
      r.dot(side * 12 * h - (side < 0 ? twitch : 0), y + 14.6 * h - (side < 0 ? twitch : 0), 1.3, sock[2]);
    }
    r.poly(fur, 2.6, -12.6 * h, y + 1, 0, y - 10, 12.6 * h, y + 1);
    r.ball(0, y + 1, 11 * h, 7.8 * h, fur);
    r.flat(tip[2], -12 * h, y - .6, -5, y - 1.6, 0, y - 4, 5, y - 1.6, 12 * h, y - .6, 0, y - 9.4);
    if (r.marked()) {
      r.line(r.accent[2], 0, y + 8 * h, 0, y + 4.4);
      r.line(r.accent[2], -2.4, y + 7.4 * h, -2, y + 5);
      r.line(r.accent[2], 2.4, y + 7.4 * h, 2, y + 5);
      r.line(r.accent[2], -7.6, y - 2.6, -5, y - 3.4);
      r.line(r.accent[2], 7.6, y - 2.6, 5, y - 3.4);
    }
    r.eyes(-5.4 * h, 5.4 * h, y + 1.6, r.accent[2], r.is(PetRig.ACT + 2) ? Eyes.WIDE : PetRig.look(r));
    r.nose(0, y - 5.4, rgb("20141c"));
    if (r.is(PetRig.HAPPY)) {
      r.mouth(0, y - 7.4, true);
    }
    if (r.master()) {
      r.medal(0, y - 11.6);
    }
    r.anchors(0, y + 8.4 * h, 0, y - 9.4);
  }

  private static void dragon(PetRig r) {
    int[] fur = r.fur;
    int[] horn = r.master() ? ramp("5c3408 b87818 f0b838 ffe080 ffffff") : ramp("3c2c1c 9c8464 d8c4a0 f8ecd4 ffffff");
    int[] belly = fur == TONES.get("ice") ? ramp("3c6c8c a4d0e8 d8f4ff ffffff ffffff") : ramp("6c4418 d8a04c fcd484 fff0bc ffffff");
    double h = r.head();
    if (r.is(PetRig.SLEEP)) {
      r.limb(10, 6, 20, 5, 15, 1.4, 3.6, 1.6, fur);
      r.ball(3, 7.4, 13, 7.6, fur);
      wing(r, 6, 11, 1, .35);
      r.limb(-12, 13, -13, 17, -10, 20, 1.6, .7, horn);
      r.limb(-4, 13, -3, 17, 0, 19.4, 1.6, .7, horn);
      r.ball(-8, 8, 9.4 * h, 7.2 * h, fur);
      r.ball(-13, 5.4, 5, 3.6, fur);
      r.eyes(-11.4, -4.6, 9.6, 0, Eyes.CLOSED);
      r.px(-15.4, 6.6, 0, 0, fur[0]);
      r.anchors(-8, 15.2 + (h - 1) * 7, -2, 4);
      return;
    }
    double breath = r.is(PetRig.BREATH) ? .8 : 0;
    r.lift = r.is(PetRig.HAPPY) ? 5 : 0;
    double flap = r.is(PetRig.BREATH) ? .72 : r.is(PetRig.HAPPY) ? 1.15 : 1;
    wing(r, -7, 13, -1, flap);
    wing(r, 7, 13, 1, flap);
    r.limb(7, 4, 18, 1, 19, 9 + breath * 2, 3, 1.2, fur);
    r.poly(r.accent, 2.4, 17, 9 + breath * 2, 19.6, 15 + breath * 2, 22, 9 + breath * 2);
    r.ball(0, 9, 9.2, 9.4, fur);
    r.patch(0, 8.6, 5.6, 7.6, belly);
    for (int i = 0; i < 3; i++) {
      r.line(belly[1], -4, 11 - i * 3.4, 4, 11 - i * 3.4);
    }
    r.ball(-5, 2.6, 3.8, 2.9, fur);
    r.ball(5, 2.6, 3.8, 2.9, fur);
    for (int side : new int[] {-1, 1}) {
      r.rect(side * 6, .4, -1, 0, 1, 1, horn[3]);
      r.rect(side * 4, .4, -1, 0, 1, 1, horn[3]);
    }
    double y = 23 + breath + (h - 1) * 6;
    if (r.stage > 0) {
      double long0 = r.stage == 1 ? 4 : r.stage == 2 ? 7 : 9;
      r.limb(-6, y + 6 * h, -8, y + 7 + long0, -11, y + 7 * h + long0, 1.9, .6, horn);
      r.limb(6, y + 6 * h, 8, y + 7 + long0, 11, y + 7 * h + long0, 1.9, .6, horn);
    }
    r.poly(fur, 2.4, -9 * h, y + 3, -17 * h, y + 5, -9.6 * h, y - 2);
    r.poly(fur, 2.4, 9 * h, y + 3, 17 * h, y + 5, 9.6 * h, y - 2);
    r.ball(0, y, 11 * h, 8.8 * h, fur);
    for (int i = 0; i < 3 && r.stage > 1; i++) {
      r.poly(r.accent, 2.6, -1.8 + i * .4, y + 8.6 * h - i * 2.6, 0, y + 12.4 * h - i * 3, 1.8 - i * .4, y + 8.6 * h - i * 2.6);
    }
    boolean fire = r.pose >= PetRig.ACT;
    r.ball(0, y - 4.6, 6.6, 4.2, fur);
    r.px(-2, y - 3.4, 0, 0, fur[0]);
    r.px(2, y - 3.4, 0, 0, fur[0]);
    if (r.marked()) {
      r.line(r.accent[2], -8.4 * h, y - 1.6, -6.4, y - 3.2);
      r.line(r.accent[2], 8.4 * h, y - 1.6, 6.4, y - 3.2);
      r.dot(-7.4, 9, .9, r.accent[2]);
      r.dot(7.4, 9, .9, r.accent[2]);
    }
    r.eyes(-5.4 * h, 5.4 * h, y + 1.4, r.accent[2], fire ? r.is(PetRig.ACT) ? Eyes.CLOSED : Eyes.WIDE : PetRig.look(r));
    if (r.is(PetRig.HAPPY)) {
      r.mouth(0, y - 6, true);
    }
    if (r.pose > PetRig.ACT) {
      boolean big = r.is(PetRig.ACT + 2);
      int[] flame = fur == TONES.get("ice") ? ramp("1c64a8 48b0f0 a0e8ff ffffff") : fur == TONES.get("purple") || fur == TONES.get("black") ? ramp("7c1ca8 c84cf0 f0a4ff ffffff") : ramp("c82c10 fc7c18 ffd040 fffce0");
      for (int ring = 0; ring < 4; ring++) {
        double size = (big ? 1 : .6) * (1 - ring * .23);
        r.flat(flame[ring], -2.6 * size, y - 6.4, 2.6 * size, y - 6.4, 7 * size, y - 6.4 - 9 * size, 3.4 * size, y - 6.4 - 8 * size, 0, y - 6.4 - 14 * size, -3.4 * size, y - 6.4 - 8 * size, -7 * size, y - 6.4 - 9 * size);
      }
    }
    if (r.master()) {
      r.medal(0, y - 11);
    }
    r.anchors(0, y + 9 * h, 0, y - 8.6 * h);
  }

  /** Wing with three fingers. */
  private static void wing(PetRig r, double x, double y, int side, double open) {
    double far = r.stage == 0 ? .62 : r.stage == 1 ? .8 : 1;
    double w = 15 * far * (.5 + open * .5) * side;
    double up = 15 * far * open;
    int[] skin = new int[] {r.fur[0], r.accent[1], r.accent[2], r.accent[3], r.accent[4]};
    r.poly(skin, 2.2, x, y, x + w * .55, y + up, x + w * 1.05, y + up * .72, x + w * .86, y + up * .2, x + w * 1.1, y - 2, x + w * .62, y - 1, x + w * .4, y - 5);
    r.limb(x, y, x + w * .3, y + up * .7, x + w * .55, y + up, 1.6, 1, r.fur);
    r.limb(x + w * .55, y + up, x + w * .8, y + up * .95, x + w * 1.05, y + up * .72, 1, .7, r.fur);
    r.line(r.fur[1], x + w * .55, y + up, x + w * .86, y + up * .2);
    r.line(r.fur[1], x + w * .55, y + up, x + w * .62, y - 1);
  }

  // --- animals that fly ---

  private static void bee(PetRig r) {
    int[] fur = r.fur;
    int[] dark = ramp("140c08 2c1c14 442c20 684834 947058");
    int[] glass = ramp("5c84ac b0d8f0 e4f6ff ffffff ffffff");
    double h = r.head();
    boolean sleeps = r.is(PetRig.SLEEP);
    r.lift = sleeps ? -7 : r.is(PetRig.HAPPY) ? 5 : r.is(PetRig.BREATH) ? 1.6 : 0;
    double flap = sleeps ? .35 : r.is(PetRig.BREATH) || r.is(PetRig.HAPPY) || r.is(PetRig.ACT + 1) ? .5 : 1;
    r.shift = r.is(PetRig.ACT) ? -2 : r.is(PetRig.ACT + 2) ? 2 : 0;
    for (int side : new int[] {-1, 1}) {
      r.ball(side * 9.4, 25 + flap * 5, 5.6, 3 + flap * 4.6, glass);
      if (r.stage > 1) {
        r.ball(side * 12.6, 20 + flap * 2.4, 4, 2.4 + flap * 2, glass);
      }
      if (r.marked()) {
        r.line(r.accent[2], side * 9.4, 22 + flap * 2, side * 10.4, 27 + flap * 7);
      }
    }
    r.poly(dark, 2.4, -2, 8.4, 0, 3.6, 2, 8.4);
    r.ball(0, 15, 9.6, 8.4, fur);
    for (int i = 0; i < 3; i++) {
      double y = 17.4 - i * 4.2;
      double half = Math.sqrt(Math.max(0, 1 - Math.pow((y - 15) / 8.4, 2))) * 9.4;
      for (double off = -.7; off <= .7; off += .35) {
        r.line(r.marked() && i == 1 ? r.accent[2] : dark[2], -half, y + off + .5, 0, y + off - .5, half, y + off + .5);
      }
    }
    r.ball(-5.4, 7, 1.8, 1.6, dark);
    r.ball(5.4, 7, 1.8, 1.6, dark);
    double y = 23 + (h - 1) * 4;
    r.limb(-4, y + 6, -5, y + 11, -9, y + 11.6, .9, .7, dark);
    r.limb(4, y + 6, 5, y + 11, 9, y + 11.6, .9, .7, dark);
    r.dot(-9.4, y + 11.8, 1.7, r.accent[2]);
    r.dot(9.4, y + 11.8, 1.7, r.accent[2]);
    r.ball(0, y, 10.4 * h, 8.2 * h, fur);
    r.eyes(-5 * h, 5 * h, y + .4, r.accent[2], r.is(PetRig.ACT + 1) ? Eyes.HAPPY : PetRig.look(r));
    r.cheeks(-8 * h, 8 * h, y - 2.6);
    r.mouth(0, y - 2.8, r.is(PetRig.HAPPY));
    if (r.stage > 1) {
      // Pollen on its feet.
      r.dot(-5.4, 6.4, 1.6, rgb("ffe878"));
      r.dot(5.4, 6.4, 1.6, rgb("ffe878"));
    }
    if (r.master()) {
      r.medal(0, y - 9.6);
    }
    r.anchors(0, y + 8 * h, 0, y - 8 * h);
  }

  private static void bat(PetRig r) {
    int[] fur = r.fur;
    double h = r.head();
    if (r.is(PetRig.SLEEP) || r.is(PetRig.ACT) || r.is(PetRig.ACT + 1)) {
      // Hangs with its head down, wrapped in its wings.
      boolean awake = !r.is(PetRig.SLEEP);
      double sway = r.is(PetRig.ACT + 1) ? 1.4 : 0;
      r.limb(-2.6, 38, -2.6, 42, -2.6, 44, .9, .9, r.fur);
      r.limb(2.6, 38, 2.6, 42, 2.6, 44, .9, .9, r.fur);
      r.ball(0, 31, 7, 9, fur);
      int[] skin = new int[] {fur[0], fur[1], fur[2], fur[2], fur[3]};
      r.poly(skin, 1.7, -8.6, 36, -2, 40, 1 + sway, 24, -7, 22);
      r.poly(skin, 2.4, 8.6, 36, 2, 40, -1 + sway, 24, 7, 22);
      double y = 17 - (h - 1) * 4;
      r.poly(fur, 2.4, -9 * h + sway, y - 2, -10 * h + sway, y - 13, -2 + sway, y - 6);
      r.poly(fur, 2.4, 9 * h + sway, y - 2, 10 * h + sway, y - 13, 2 + sway, y - 6);
      r.ball(sway, y, 9.6 * h, 7.8 * h, fur);
      r.eyes(sway - 4.8 * h, sway + 4.8 * h, y - .6, r.accent[2], awake ? Eyes.OPEN : Eyes.CLOSED);
      r.nose(sway, y + 2.2, fur[0]);
      r.rect(sway - 1.8, y + 4.6, 0, 0, 1, 2, rgb("ffffff"));
      r.rect(sway + 1.8, y + 4.6, 0, 0, 1, 2, rgb("ffffff"));
      r.anchors(sway, y - 8, 0, 25);
      r.bare = true;
      return;
    }
    double flap = r.is(PetRig.BREATH) ? -.5 : r.is(PetRig.HAPPY) ? 1.2 : r.is(PetRig.ACT + 2) ? .1 : 1;
    r.lift = (r.is(PetRig.BREATH) ? 2 : 0) + (r.is(PetRig.HAPPY) ? 4 : 0);
    double wide = r.stage == 0 ? .7 : r.stage == 1 ? .86 : 1;
    for (int side : new int[] {-1, 1}) {
      int[] skin = r.marked() ? new int[] {fur[0], r.accent[1], r.accent[2], r.accent[2], r.accent[3]} : new int[] {fur[0], fur[1], fur[2], fur[2], fur[3]};
      double w = 16 * wide * side;
      r.poly(skin, 1.9, side * 5, 21, side * 5 + w * .45, 21 + 10 * flap, side * 5 + w, 20 + 8 * flap, side * 5 + w * .92, 14 + 2 * flap, side * 5 + w * .7, 17, side * 5 + w * .55, 12, side * 5 + w * .3, 15.4, side * 4, 11);
      r.line(fur[0], side * 5 + w * .45, 21 + 10 * flap, side * 5 + w * .7, 17);
      r.line(fur[0], side * 5 + w * .45, 21 + 10 * flap, side * 5 + w * .55, 12.6);
    }
    r.ball(0, 14, 7, 7.4, fur);
    r.patch(0, 13.6, 4, 5, r.soft);
    r.ball(-2.8, 6.6, 1.5, 1.5, fur);
    r.ball(2.8, 6.6, 1.5, 1.5, fur);
    double y = 24 + (h - 1) * 5;
    ear(r, -9.6 * h, y + 1, -11 * h, y + 14 * h, -1.8, y + 6 * h, true);
    ear(r, 9.6 * h, y + 1, 11 * h, y + 14 * h, 1.8, y + 6 * h, true);
    r.ball(0, y, 9.8 * h, 8 * h, fur);
    r.eyes(-4.8 * h, 4.8 * h, y + .6, r.accent[2], PetRig.look(r));
    r.nose(0, y - 2, fur[0]);
    r.mouth(0, y - 3.4, r.is(PetRig.HAPPY));
    r.rect(-1.8, y - 5, 0, 0, 1, 2, rgb("ffffff"));
    r.rect(1.8, y - 5, 0, 0, 1, 2, rgb("ffffff"));
    if (r.master()) {
      r.medal(0, y - 9.4);
    }
    r.anchors(0, y + 7.4 * h, 0, y - 7.8 * h);
  }

  private static void ghost(PetRig r) {
    int[] fur = r.fur;
    double h = r.head();
    r.lift = r.is(PetRig.SLEEP) ? -4 : (r.is(PetRig.BREATH) ? 1.6 : 0) + (r.is(PetRig.HAPPY) ? 4 : 0);
    double wave = r.pose % 2 == 0 ? 0 : 1;
    boolean boo = r.is(PetRig.ACT) || r.is(PetRig.HAPPY);
    double half = 12.4 * (h > 1 ? 1.06 : 1);
    double cx = r.x(0);
    double top = r.y(38);
    double middle = r.y(25);
    double bottom = r.y(6);
    double s = r.scale;
    Shape cloth = (px, py) -> {
      double u = (px - cx) / (half * s);
      if (py < middle) {
        return Math.pow(u, 2) + Math.pow((py - middle) / (middle - top), 2) <= 1;
      }
      double part = (py - middle) / (bottom - middle);
      double grow = 1 + part * .14;
      double fold = Math.sin((u + wave * .33) * 9.4) * .11 + (Math.abs(u) > .8 ? .05 : 0);
      return Math.abs(u) <= grow && part <= 1 - fold - .08;
    };
    Decoration.outlined(r.c, fur[0], layer -> Shape.smooth(layer, cloth, fur, (px, py) -> 3.4 - (px - cx) / (half * s) * .7 - (py - top) / (bottom - top) * 1.3 - (Math.sin(((px - cx) / (half * s) + wave * .33) * 9.4) > .5 && py > middle + 6 * s ? .8 : 0)));
    for (int side : new int[] {-1, 1}) {
      r.limb(side * 11, 20, side * 15, boo ? 24 : 17, side * 16.4, boo ? 30 : 14, 2.6, 2, fur);
    }
    Eyes look = r.is(PetRig.ACT) ? Eyes.WIDE : PetRig.look(r);
    r.eyes(-5 * h, 5 * h, 26, r.accent[2], look);
    r.cheeks(-8.4 * h, 8.4 * h, 23);
    r.mouth(0, 22.6, boo);
    if (r.marked()) {
      for (int[] star : new int[][] {{-6, 13}, {4, 10}, {8, 17}, {-9, 19}}) {
        r.px(star[0], star[1], 0, 0, r.accent[2]);
        r.px(star[0], star[1], -1, 0, r.accent[3]);
        r.px(star[0], star[1], 1, 0, r.accent[3]);
        r.px(star[0], star[1], 0, -1, r.accent[3]);
        r.px(star[0], star[1], 0, 1, r.accent[3]);
      }
    }
    if (r.master()) {
      r.medal(0, 16.4);
    }
    if (r.pose > PetRig.ACT) {
      // It vanishes pixel by pixel.
      double part = r.is(PetRig.ACT + 1) ? .45 : .82;
      for (int py = 0; py < PetRig.SIZE; py++) {
        for (int px = 0; px < PetRig.SIZE; px++) {
          if (r.c.filled(px, py) && Scenery.threshold(px, py) < part) {
            r.c.clear(px, py);
          }
        }
      }
      r.bare = r.is(PetRig.ACT + 2);
    }
    r.anchors(0, 37.6, 0, 18.4);
  }

  // --- animals close to the ground ---

  private static void frog(PetRig r) {
    int[] fur = r.fur;
    int[] belly = fur == TONES.get("yellow") ? ramp("6c5c1c e4d08c fff4c0 ffffff ffffff") : ramp("5c6c34 ccd88c f0f8b8 ffffff ffffff");
    double h = r.head();
    boolean happy = r.is(PetRig.HAPPY);
    r.lift = happy ? 7 : r.is(PetRig.SLEEP) ? -1 : 0;
    double breath = r.is(PetRig.BREATH) ? .8 : 0;
    for (int side : new int[] {-1, 1}) {
      if (happy) {
        r.limb(side * 8, 6, side * 14, 4, side * 12, -5, 3, 2, fur);
        r.ball(side * 13, -5.4, 3.4, 1.6, fur);
      } else {
        r.ball(side * 11, 5.4, 5, 5.2, fur);
        r.ball(side * 12, 1.4, 5, 1.8, fur);
      }
    }
    r.ball(0, 10 + breath * .4, 12 * h, 9.4, fur);
    double throat = r.is(PetRig.ACT) ? 1.35 : 1;
    r.patch(0, 6.6, 8 * throat, 5.4 * throat, belly);
    r.ball(-4.6, 1.8, 2.6, 1.8, fur);
    r.ball(4.6, 1.8, 2.6, 1.8, fur);
    double y = 18.6 + breath + (h - 1) * 5;
    r.ball(0, y - 2, 12.4 * h, 7.4 * h, fur);
    for (int side : new int[] {-1, 1}) {
      r.ball(side * 7 * h, y + 4.6, 4.9 * h, 4.9 * h, fur);
      boolean open = !r.is(PetRig.BLINK) && !r.is(PetRig.SLEEP) && !happy;
      if (open) {
        r.dot(side * 7 * h, y + 5, 3.1, rgb("ffffff"));
        r.dot(side * 7 * h - .3, y + 4.8, 2.1, rgb("1c1014"));
        r.px(side * 7 * h, y + 5, -1, -1, rgb("ffffff"));
      } else {
        r.eye(side * 7 * h, y + 5, 0, happy ? Eyes.HAPPY : Eyes.CLOSED);
      }
    }
    if (r.marked()) {
      for (double[] spot : new double[][] {{-3.6, y + 2}, {3, y + 3}, {-10, y - 1}, {10, y - 1.6}, {0, y + 1}}) {
        r.dot(spot[0], spot[1], 1.2, r.accent[2]);
      }
    } else if (r.stage > 0) {
      for (double[] spot : new double[][] {{-3, y + 2.4}, {3.6, y + 1.8}}) {
        r.dot(spot[0], spot[1], 1.1, fur[1]);
      }
    }
    int dark = fur[0];
    boolean tongue = r.pose > PetRig.ACT;
    r.line(dark, -8 * h, y - 2, -6, y - 4.2, 0, y - 5, 6, y - 4.2, 8 * h, y - 2);
    r.cheeks(-9.6 * h, 9.6 * h, y - 2.6);
    if (happy || tongue) {
      r.flat(rgb("a82c40"), -4.4, y - 4.4, 4.4, y - 4.4, 2.6, y - 8, -2.6, y - 8);
    }
    if (tongue) {
      double far = r.is(PetRig.ACT + 1) ? .55 : 1;
      int[] pink = ramp("7c1c3c d8486c ff7c94 ffb4bc ffffff");
      r.limb(0, y - 6, 6 * far, y - 12, 17 * far, y - 3 * far, 1.4, 1.8, pink);
      r.ball(17 * far, y - 3 * far, 2.2, 2.2, pink);
    }
    if (r.master()) {
      r.medal(0, 8);
    }
    r.anchors(0, y + 4.6, 0, 10);
  }

  /** Walks to the left. When it is shy, only the shell is left. */
  private static void turtle(PetRig r) {
    int[] fur = r.fur;
    int[] shell = fur == TONES.get("green") ? ramp("2c1a0c 6c4420 a06c34 d09c58 f4d08c") : fur == TONES.get("brown") ? ramp("0c2c18 1c6438 389450 6cc474 b4eca4") : fur;
    int[] body = fur == TONES.get("green") || fur == TONES.get("brown") ? TONES.get("green") : ramp("2c3c20 6c8c4c a0c070 cce89c f4ffd4");
    double h = r.head();
    boolean hidden = r.is(PetRig.ACT + 1) || r.is(PetRig.ACT + 2);
    boolean shy = r.is(PetRig.ACT);
    r.lift = r.is(PetRig.HAPPY) ? 4 : 0;
    double breath = r.is(PetRig.BREATH) ? .7 : 0;
    double step = r.is(PetRig.BREATH) ? 2 : 0;
    double base = hidden || r.is(PetRig.SLEEP) ? 0 : 5;
    double middle = 5;
    double y = r.is(PetRig.SLEEP) ? 6 : shy ? 11 : 14.6 + breath + (h - 1) * 4;
    double x = shy ? -11 : -15;
    if (!hidden) {
      r.poly(body, 2.2, 18, base + 4, 23, base + .6, 17, base + 1);
      if (!r.is(PetRig.SLEEP)) {
        r.limb(-3 + step, 7, -4 + step, 4, -4 + step * 1.4, 2.6, 3.4, 3.2, body);
        r.limb(13 - step, 7, 14 - step, 4, 14 - step * 1.4, 2.6, 3.4, 3.2, body);
      }
      r.limb(-4, base + 6, -9, base + 4, x + 2, y - 2, 3.4, 3.2, body);
    }
    double cx = r.x(middle);
    double floor = r.y(base);
    double top = r.y(base + 19 + breath);
    double half = 15 * r.scale;
    Shape dome = (px, py) -> py <= floor && Math.pow((px - cx) / half, 2) + Math.pow((floor - 2 - py) / (floor - 2 - top), 2) <= 1;
    Decoration.outlined(r.c, shell[0], layer -> Shape.smooth(layer, dome, shell, (px, py) -> 3.5 - (px - cx) / half * .7 - (py - top) / (floor - top) * 1.7));
    // Plates of the shell, and a bright rim.
    int seam = r.marked() ? r.accent[2] : shell[1];
    double b = base;
    r.line(seam, middle - 4, b + 18, middle - 6.6, b + 11, middle - 3.6, b + 5, middle + 3.6, b + 5, middle + 6.6, b + 11, middle + 4, b + 18);
    r.line(seam, middle - 6.6, b + 11, middle - 13, b + 9);
    r.line(seam, middle + 6.6, b + 11, middle + 13, b + 9);
    r.rect(middle - 2.4, b + 15, 0, 0, 3, 1, shell[4]);
    r.rect(middle - 9, b + 13, 0, 0, 2, 1, shell[4]);
    for (double at = -14.6; at <= 14.6; at += .7) {
      r.px(middle + at, b + 3, 0, 0, shell[3]);
      r.px(middle + at, b + 1.8, 0, 0, shell[2]);
      r.px(middle + at, b + .8, 0, 0, shell[1]);
    }
    if (hidden) {
      r.flat(rgb("140c0c"), middle - 14, b + 7, middle - 7, b + 7, middle - 6, b + 1, middle - 14.6, b + 1);
      if (r.is(PetRig.ACT + 2)) {
        for (double at : new double[] {middle - 12, middle - 8.6}) {
          r.rect(at, b + 5, 0, 0, 2, 3, rgb("ffffff"));
          r.rect(at, b + 5, 0, 1, 1, 2, rgb("140c0c"));
        }
      }
      r.anchors(middle, b + 19, middle - 6, b + 4);
      r.bare = true;
      return;
    }
    if (!r.is(PetRig.SLEEP)) {
      r.limb(-6 - step, 6.4, -7 - step, 4, -7.4 - step, 2.6, 3.4, 3.4, body);
      r.limb(9 + step, 6.4, 9.6 + step, 4, 10 + step, 2.6, 3.4, 3.4, body);
    }
    r.ball(x, y, 7.6 * h, 7 * h, body);
    r.eyes(x - 4.2 * h, x + 1.8 * h, y + 1, r.accent[2], shy ? Eyes.WIDE : PetRig.look(r));
    r.cheeks(x - 5.6 * h, x + 4 * h, y - 1.8);
    r.mouth(x - 1.4, y - 2.4, r.is(PetRig.HAPPY));
    if (r.master()) {
      r.medal(middle, b + 11);
    }
    r.anchors(x, y + 6.8 * h, x + 3, y - 6.4);
  }

  private static void snail(PetRig r) {
    int[] shell = r.fur;
    int[] body = shell == TONES.get("brown") ? SKIN : ramp("4c3018 b48c54 e8c48c fce4b8 fffaec");
    double h = r.head();
    boolean hidden = r.is(PetRig.ACT + 1);
    boolean shy = r.is(PetRig.ACT) || r.is(PetRig.SLEEP);
    r.lift = r.is(PetRig.HAPPY) ? 3 : 0;
    double reach = r.is(PetRig.BREATH) || r.is(PetRig.ACT + 2) ? 2 : 0;
    if (!hidden) {
      r.poly(body, 2.2, 14, 4.6, 21 - reach, 1, 13, .6);
      r.limb(15, 2.6, 0, 1.8, -12 - reach, 3, 2.4, 3, body);
    }
    if (!hidden) {
      double low = shy ? -3.6 : 0;
      double y = 13 + low + (h - 1) * 3;
      r.limb(-11 - reach, 4, -13 - reach, 7, -13 - reach, y - 2, 4, 4.4, body);
      if (!shy) {
        r.limb(-15.4 - reach, y + 4, -17 - reach, y + 8, -17.4 - reach, y + 11, 1, .9, body);
        r.limb(-10.6 - reach, y + 4, -9.6 - reach, y + 9, -9 - reach, y + 12, 1, .9, body);
        for (double[] eye : new double[][] {{-17.4 - reach, y + 12}, {-9 - reach, y + 13}}) {
          r.ball(eye[0], eye[1], 2.7, 2.7, ramp("2c1c24 e4e4f0 ffffff ffffff ffffff"));
          if (r.is(PetRig.BLINK) || r.is(PetRig.HAPPY)) {
            r.rect(eye[0], eye[1], -1, 0, 3, 1, rgb("2c1420"));
          } else {
            r.rect(eye[0], eye[1], -1, -1, 2, 2, rgb("2c1420"));
          }
        }
      } else {
        r.dot(-15.6, y + 4.6, 1.3, body[2]);
        r.dot(-10.4, y + 4.8, 1.3, body[2]);
        r.eyes(-15.6, -10.8, y + .6, 0, Eyes.CLOSED);
      }
      r.ball(-13 - reach, y, 5.4 * h, 5 * h, body);
      if (shy) {
        r.eyes(-15.4, -10.6, y + .6, 0, r.is(PetRig.ACT) ? Eyes.WIDE : Eyes.CLOSED);
      }
      r.mouth(-14 - reach, y - 1, r.is(PetRig.HAPPY));
      r.cheeks(-17 - reach, -9.8 - reach, y - .4);
      r.anchors(-13 - reach, y + 4.8 * h, -12 - reach, y - 4.6);
      // Its eyes are in, so nothing can rest on them.
      r.bare = shy;
    } else {
      r.anchors(4, 27, 4, 8);
      r.bare = true;
    }
    double cy = hidden ? 12.6 : 15;
    r.ball(4, cy, 12.6, 12.4, shell);
    // The spiral.
    int dark = r.marked() ? r.accent[2] : shell[1];
    for (double turn = 0; turn < Math.PI * 5; turn += .05) {
      double far = turn / (Math.PI * 5) * 10.8;
      r.px(4.6 - Math.cos(turn) * far, cy - .6 + Math.sin(turn) * far, 0, 0, dark);
      if (r.scale > .9) {
        r.px(4.6 - Math.cos(turn) * (far + .5), cy - .6 + Math.sin(turn) * (far + .5), 0, 0, dark);
      }
    }
    r.rect(-2, cy + 7.6, 0, 0, 3, 1, shell[4]);
    r.rect(-4, cy + 6, 0, 0, 1, 2, shell[4]);
    if (r.master()) {
      r.medal(4.6, cy - .6);
    }
  }

  private static void octopus(PetRig r) {
    int[] fur = r.fur;
    double h = r.head();
    boolean sleeps = r.is(PetRig.SLEEP);
    r.lift = r.is(PetRig.HAPPY) ? 4 : sleeps ? -3 : 0;
    double wave = r.is(PetRig.BREATH) ? 2 : 0;
    int[][] arms = {{-9, -19}, {9, 19}, {-6, -13}, {6, 13}, {-2, -5}, {2, 5}};
    for (int i = 0; i < arms.length; i++) {
      int side = i % 2 == 0 ? -1 : 1;
      double x = arms[i][0];
      double end = arms[i][1] + side * (i % 4 < 2 ? wave : -wave);
      boolean raised = (r.is(PetRig.ACT) || r.is(PetRig.HAPPY)) && i < 2 || r.is(PetRig.ACT + 1) && i == 1 || r.is(PetRig.ACT + 2) && i < 4;
      double y = raised ? 20 + (i < 2 ? 4 : 0) : 2.4 + (i % 3);
      double midX = (x + end) / 2 + side * 3;
      r.limb(x, 14, midX, raised ? 6 : -2 + i % 2, end, y, 3.2, 1.7, fur);
      r.dot(end - side * .6, y - .2, .8, r.soft[2]);
      r.dot((midX + end) / 2 - side * .4, (y + (raised ? 9 : 2)) / 2, .8, r.soft[2]);
    }
    double y = 24 + (r.is(PetRig.BREATH) ? .8 : 0) + (h - 1) * 5;
    r.ball(0, y, 12.6 * h, 12 * h, fur);
    r.ball(0, y - 7, 10 * h, 6.4, fur);
    r.patch(0, y - 2, 12 * h, 9.6 * h, fur);
    if (r.stage > 1) {
      for (double[] spot : new double[][] {{-6, y + 8}, {-1, y + 10}, {6, y + 7.4}, {9.6, y + 2}, {-10, y + 3}}) {
        r.dot(spot[0], spot[1], r.marked() ? 1.6 : 1.2, r.marked() ? r.accent[2] : fur[3]);
      }
    }
    r.eyes(-5.2 * h, 5.2 * h, y - 1, r.accent[2], PetRig.look(r));
    r.cheeks(-8.6 * h, 8.6 * h, y - 4);
    r.mouth(0, y - 5, r.is(PetRig.HAPPY) || r.is(PetRig.ACT + 2));
    if (r.is(PetRig.ACT + 1)) {
      // It carries a bubble.
      int[] glass = ramp("3c84c4 98d8ff d8f4ff ffffff ffffff");
      for (int i = 0; i < 40; i++) {
        double turn = i * Math.TAU / 40;
        r.px(19 + Math.cos(turn) * 4, 29 + Math.sin(turn) * 4, 0, 0, glass[i % 3 == 0 ? 0 : 1]);
      }
      r.rect(17, 31, 0, 0, 2, 1, glass[3]);
    }
    if (r.master()) {
      r.medal(0, y - 11.4);
    }
    r.anchors(0, y + 11.6 * h, 0, y - 10.6);
  }
}
