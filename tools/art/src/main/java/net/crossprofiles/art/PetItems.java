package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** Things that the animals wear. Every one is drawn for every animal, so it fits. */
final class PetItems {

  static final int COUNT = 8;
  private static final int[] GOLD = ramp("5c3408 b87818 f0b838 ffe080 ffffff");
  private static final int[] RED = ramp("4c0810 a81c2c e03c48 ff7c80 ffc4c0");

  private PetItems() {
  }

  /** @param rig the animal while it stands still. It knows where its head and its neck are */
  static Canvas draw(int item, String kind, PetRig rig) {
    Canvas c = new Canvas(PetRig.SIZE, PetRig.SIZE);
    int[] at = rig.places();
    double s = rig.scale;
    int x = at[0];
    int y = at[1];
    double head = width(kind) * s * rig.head();
    // The ghost nearly fills its picture, so high hats sit deeper on it.
    double deep = y + (kind.equals("ghost") ? 4.4 * s : 0);
    switch (item) {
      case 0 -> bow(c, x + head * .62, y + 2.4 * s, s, RED);
      case 1 -> scarf(c, at[2], at[3], neck(kind) * s, s);
      case 2 -> flowers(c, x, y + 1, head, s);
      case 3 -> glasses(c, kind.equals("turtle") ? x - 1.2 * s : x, y + eyes(kind) * s * rig.head(), kind, s, rig.head());
      case 4 -> topHat(c, x, deep + 1.6 * s, s);
      case 5 -> santa(c, x, deep + .4 * s, head * .68, s);
      case 6 -> crown(c, x, deep + 1.4 * s, s);
      default -> wings(c, back(kind) ? rig.x(3) : at[2], back(kind) ? rig.y(19) : at[3] - 3 * s, back(kind) ? s * .86 : s);
    }
    return c;
  }

  /** Half of the width of a head. */
  private static double width(String kind) {
    return switch (kind) {
      case "turtle" -> 7;
      case "snail" -> 5;
      case "bat" -> 9;
      default -> 11;
    };
  }

  /** These animals carry their wings on the shell. */
  private static boolean back(String kind) {
    return kind.equals("turtle") || kind.equals("snail");
  }

  private static double neck(String kind) {
    return switch (kind) {
      case "turtle" -> 4.6;
      case "snail" -> 5;
      case "octopus" -> 9.4;
      case "frog" -> 10.4;
      case "ghost" -> 12;
      default -> 7.4;
    };
  }

  /** How far the eyes are below the top of the head. */
  private static double eyes(String kind) {
    return switch (kind) {
      case "frog" -> .2;
      case "turtle" -> 5.4;
      case "snail" -> 1;
      case "octopus" -> 12.4;
      case "ghost" -> 11.4;
      case "fox" -> 7;
      default -> 8;
    };
  }

  private static void part(Canvas c, int[] tones, Shape shape, double cx, double cy, double r) {
    Decoration.outlined(c, tones[0], layer -> Shape.smooth(layer, shape, tones, (px, py) -> Math.max(1, 2.5 - ((px - cx) * .6 + (py - cy)) / Math.max(2, r) * .9)));
  }

  private static void bow(Canvas c, double x, double y, double s, int[] tones) {
    double r = Math.max(2.6, 4.4 * s);
    for (int side : new int[] {-1, 1}) {
      part(c, tones, Shape.polygon(x, y, x + side * r * 1.35, y - r * .9, x + side * r * 1.35, y + r * .8), x, y, r);
    }
    part(c, tones, Shape.ellipse(x, y, r * .42, r * .5), x, y, r);
  }

  private static void scarf(Canvas c, double x, double y, double half, double s) {
    double thick = Math.max(1.4, 2.4 * s);
    part(c, RED, Shape.roundBox(x + half * .3, y, x + half * .3 + 4.4 * s, y + 9 * s, 1), x, y + 4, 6);
    for (int i = 0; i < 2; i++) {
      c.rect((int) Math.round(x + half * .3 + .4), (int) Math.round(y + 5 * s + i * 2.6 * s), (int) Math.max(2, Math.round(4 * s)), 1, rgb("fff4e0"));
    }
    part(c, RED, Shape.ellipse(x, y, half, thick), x, y, thick * 2);
    for (int i = -2; i <= 2; i++) {
      c.rect((int) Math.round(x + i * half * .4), (int) Math.round(y - thick * .4), 1, (int) Math.max(1, Math.round(thick)), rgb("fff4e0"));
    }
  }

  private static void flowers(Canvas c, double x, double y, double half, double s) {
    int[] green = ramp("0c3018 2c7834 54b04c 8cdc70 d0f8a8");
    int[][] petals = {ramp("5c1838 e0608c ff98b8 ffc8d8 ffffff"), ramp("4c3404 f0b020 ffd84c fff094 ffffff"), ramp("28305c 6c8cf0 a4bcff dce8ff ffffff")};
    int count = half > 7 ? 5 : 3;
    for (int i = 0; i < count; i++) {
      double at = (i - (count - 1) / 2.0) / ((count - 1) / 2.0);
      double fx = x + at * half * .82;
      double fy = y + at * at * half * .34;
      part(c, green, Shape.ellipse(fx + 1.4, fy + 1, 2 * s + .4, 1.2 * s + .4), fx, fy, 2);
      int[] tones = petals[i % 3];
      Decoration.outlined(c, tones[0], layer -> {
        double r = Math.max(1.6, 2.5 * s);
        Skies.dot(layer, fx, fy, r, tones[2]);
        layer.px((int) Math.round(fx) - 1, (int) Math.round(fy) - 1, tones[4]);
        layer.px((int) Math.round(fx), (int) Math.round(fy), rgb("fff4a0"));
      });
    }
  }

  private static void glasses(Canvas c, double x, double y, String kind, double s, double head) {
    double apart = switch (kind) {
      case "frog" -> 7;
      case "turtle" -> 3;
      case "snail" -> 4.2;
      default -> 5.2;
    } * s * head;
    int dark = rgb("0c0c14");
    double w = Math.max(2.4, Math.min(apart * .86, 3.9 * s));
    double h = Math.max(2, 2.9 * s);
    for (int side : new int[] {-1, 1}) {
      int left = (int) Math.round(x + side * apart - w);
      int top = (int) Math.round(y - h + .5);
      int wide = (int) Math.round(w * 2);
      int high = (int) Math.round(h * 2) - 1;
      c.notched(left - 1, top - 1, wide + 2, high + 2, 1, dark);
      c.notched(left, top, wide, high, 1, rgb("24243c"));
      c.rect(left + 1, top + 1, 2, 1, rgb("9cc4ff"));
      c.rect(left + wide - 2, top + high - 2, 1, 1, rgb("545c8c"));
    }
    c.rect((int) Math.round(x - apart + w), (int) Math.round(y - 1), (int) Math.max(1, Math.round((apart - w) * 2)), 1, dark);
  }

  private static void topHat(Canvas c, double x, double y, double s) {
    int[] felt = ramp("08080e 24243a 3c3c58 5c5c80 9090b8");
    part(c, felt, Shape.roundBox(x - 5.6 * s, y - 11 * s, x + 5.6 * s, y, 1), x, y - 6 * s, 8 * s);
    c.rect((int) Math.round(x - 5.6 * s), (int) Math.round(y - 3.6 * s), (int) Math.round(11.2 * s), (int) Math.max(1, Math.round(2.2 * s)), RED[2]);
    part(c, felt, Shape.roundBox(x - 9 * s, y - 1.6 * s, x + 9 * s, y + .8, 1), x, y, 4);
  }

  private static void santa(Canvas c, double x, double y, double half, double s) {
    double wide = Math.max(4, half);
    part(c, RED, Shape.polygon(x - wide, y, x - wide * .3, y - 9 * s, x + wide * .7, y - 11.4 * s, x + wide * 1.5, y - 5 * s, x + wide * .9, y - 5.6 * s, x + wide, y), x, y - 6 * s, 9 * s);
    int[] fluff = ramp("7c88a8 ccd4ec f4f8ff ffffff ffffff");
    part(c, fluff, Shape.ellipse(x + wide * 1.5, y - 4.6 * s, Math.max(1.6, 2.4 * s), Math.max(1.6, 2.4 * s)), x + wide * 1.5, y - 4.6 * s, 2);
    part(c, fluff, Shape.ellipse(x, y, wide + 1.4, Math.max(1.5, 2.1 * s)), x, y, 3);
  }

  private static void crown(Canvas c, double x, double y, double s) {
    double w = 6.4 * s;
    double h = 7.6 * s;
    part(c, GOLD, Shape.polygon(x - w, y, x - w * 1.1, y - h, x - w * .5, y - h * .5, x, y - h * 1.15, x + w * .5, y - h * .5, x + w * 1.1, y - h, x + w, y), x, y - h * .5, h);
    c.rect((int) Math.round(x - w + 1), (int) Math.round(y - 1), (int) Math.round(w * 2 - 2), 1, GOLD[1]);
    c.px((int) Math.round(x), (int) Math.round(y - 2.4 * s), rgb("ff4860"));
    c.px((int) Math.round(x - w * .6), (int) Math.round(y - 2.2 * s), rgb("58b8ff"));
    c.px((int) Math.round(x + w * .6), (int) Math.round(y - 2.2 * s), rgb("6ce08c"));
  }

  /** Small white wings that peek out behind the back. */
  private static void wings(Canvas c, double x, double y, double s) {
    int[] white = ramp("5c6c9c c4d0ec f0f4ff ffffff ffffff");
    for (int side : new int[] {-1, 1}) {
      for (int feather = 2; feather >= 0; feather--) {
        double fx = x + side * (12.6 + feather * 2.6) * s;
        double fy = y + (feather * 3.4 - 4) * s;
        part(c, white, Shape.ellipse(fx, fy, (6.4 - feather) * s, 2.8 * s), fx, fy, 3);
      }
    }
  }
}
