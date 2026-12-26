package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

import java.util.List;

/** Black cat in a heap of autumn leaves. It blinks, moves its tail, and tries to catch the leaves that fall past it. */
final class LeafCatDecoration extends Decoration {

  private static final int[] FUR = ramp("0c0608 1c1012 2a1a1c 402a2c 5e4040");
  private static final int EDGE = rgb("0a0406");
  private static final String HEAD = """
      .kk.............kk.
      .khk...........khk.
      khehk.........khehk
      kheehkkkkkkkkkheehk
      kheefhhHHHHHhhfeehk
      khfffffhHHHhfffffhk
      kffkkkkfffffkkkkffk
      kfkyYYykfffkyYYykfk
      kfkYppYkfffkYppYkfk
      kfkYpwYkfffkYpwYkfk
      kffkYYkffnffkYYkffk
      .kffffffknkffffffk.
      .khfffffffffffffhk.
      ..kkffffffffffkkk..
      ....kkkkkkkkkkk....
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = area();
    this.falling(c, frame, 4, -5 + frame * 4.4, 0, Foliage.RED);
    this.falling(c, frame, 74, -5 + (frame + 9) % FRAMES * 4.4, 2, Foliage.GOLD);
    ArtRandom random = new ArtRandom(21);
    Foliage.pile(c, random, 1.15, Foliage.MIXED, blob(8, 73, 15, 8), blob(38, 76, 30, 8), blob(68, 73, 15, 8), blob(1, 77, 8, 5), blob(75, 77, 8, 5));
    double tail = sway(frame, 5);
    outlined(c, EDGE, layer -> tail(layer, tail));
    Shape body = Shape.ellipse(43, 65, 19, 9).and(Shape.ellipse(56, 67, 10, 8));
    outlined(c, EDGE, layer -> Shape.smooth(layer, body, FUR, (x, y) -> 2.7 - (y - 58) * .16));
    // One paw reaches for the leaf and comes back.
    double reach = Math.max(0, sway(frame, 1, -.6));
    outlined(c, EDGE, layer -> Shape.smooth(layer, Shape.line(17, 69, 8 - reach * 3, 68 - reach * 13, 5), FUR, (x, y) -> 2.4));
    outlined(c, EDGE, layer -> Shape.smooth(layer, Shape.line(30, 71, 33, 75, 5), FUR, (x, y) -> 2.2));
    c.stamp(HEAD, Foliage.fur(), 14, 54 + (frame / 4 % 2 == 0 ? 0 : 1) * (frame > 7 ? 1 : 0));
    if (frame == 9 || frame == 10) {
      int y = 54 + (frame / 4 % 2 == 0 ? 0 : 1);
      for (int x : new int[] {17, 26}) {
        c.rect(x, y + 7, 4, 3, FUR[2]);
        c.rect(x, y + 9, 4, 1, FUR[0]);
      }
    }
    int[][] front = {{2, 76, 200, 8, 0}, {20, 79, 260, 7, 2}, {36, 80, 300, 8, 1}, {52, 78, 240, 7, 0}, {64, 77, 330, 8, 2}, {77, 76, 290, 7, 1}, {-5, 79, 180, 6, 1}, {44, 74, 280, 5, 0}};
    for (int[] at : front) {
      Foliage.maple(c, at[0], at[1], at[2] + sway(frame, 3, at[0]), at[3], List.of(Foliage.RED, Foliage.ORANGE, Foliage.GOLD).get(at[4]));
    }
    // Some leaves have landed on the head.
    Foliage.maple(c, 58, 11, 250 + sway(frame, 5), 8, Foliage.ORANGE);
    Foliage.maple(c, 68, 14, 320 + sway(frame, 5, 1), 7, Foliage.RED);
    Foliage.maple(c, 63, 18, 100 + sway(frame, 4, 2), 6, Foliage.GOLD);
    return c;
  }

  private void falling(Canvas c, int frame, int x, double y, double phase, int[] tones) {
    if (y < 66) {
      Foliage.maple(c, x + round(sway(frame, 3, phase, 2)), round(y), frame * 22.5 + phase * 60, 6, tones);
    }
  }

  private static void tail(Canvas c, double swing) {
    for (int i = 0; i <= 80; i++) {
      double t = i / 80.0;
      double x = (1 - t) * (1 - t) * 60 + 2 * (1 - t) * t * 82 + t * t * (72 + swing);
      double y = (1 - t) * (1 - t) * 68 + 2 * (1 - t) * t * 66 + t * t * 44;
      double half = 2.4 + Math.sin(t * Math.PI) * 1.3;
      for (int dy = -4; dy <= 4; dy++) {
        for (int dx = -4; dx <= 4; dx++) {
          if (Math.hypot(dx, dy) <= half) {
            c.px(round(x) + dx, round(y) + dy, FUR[dx + dy > 1 ? 1 : dx < -1 ? 3 : 2]);
          }
        }
      }
    }
  }

  @Override
  int stillFrame() {
    return 0;
  }

}
