package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

import java.util.Map;

/** Ginger cat that lies on the head. It blinks and lets its tail hang down at the side. */
final class CatDecoration extends Decoration {

  private static final Map<Character, Integer> FUR = key("kOodWpgb", "2c1408 f49838 d8741c b05410 fff4e4 f48c9c 6cd45c 2c1408");
  private static final int[] TAIL = ramp("b05410 d8741c f49838 ffc070");
  private static final int EDGE = rgb("2c1408");

  private static final String CAT = """
      ..kk........kk....................
      .kook......kook...................
      .kopok....kopok......kkkkkkkk.....
      .koppokkkkoppok...kkkOOdOOdOOkk...
      .kOOOOOdOdOOOOk.kkOOOOdOOdOOdOkk..
      kOOOOOOdOdOOOOOkOOdOOOdOOdOOdOOok.
      kOOOOOOOOOOOOOOkOOdOOOOOOOOOdOOok.
      kOObgOOOOOObgOOkOOOOOOOOOOOOOOOook
      kOObbOOOOOObbOOkOOOOOOOOOOOOOOOook
      kOOOOOOppOOOOOOkOOOOOOOOOOOOOOOook
      kWWWWWkWWkWWWWWkOOOOOOOOOOOOOOoook
      .kWWWWWkkWWWWWkOOOOOOOOOOOOOOOook.
      ..kkWWWWWWWWkkOOOkkOOOOOOOOkkook..
      ...kkkkkkkkkkkkkkWWkkkkkkkkWWkk...
      ...kWWWk..kWWWk.kWWk.....kWWWk....
      ...kWpWk..kWpWk.kkkk.....kkkkk....
      ...kkkkk..kkkkk...................
      """;

  @Override
  Canvas draw(int frame) {
    Canvas c = new Canvas(SIZE, SIZE);
    outlined(c, EDGE, layer -> tail(layer, frame));
    c.stamp(CAT, FUR, 17, 2);
    if (frame == 6 || frame == 7) {
      for (int eye : new int[] {20, 28}) {
        c.rect(eye, 9, 2, 1, FUR.get('O'));
        c.rect(eye, 10, 2, 1, EDGE);
      }
    }
    return c;
  }

  private static void tail(Canvas c, int frame) {
    double swing = sway(frame, 3.5);
    for (int i = 0; i <= 90; i++) {
      double t = i / 90.0;
      double x = (1 - t) * (1 - t) * 46 + 2 * (1 - t) * t * 66 + t * t * (62 + swing);
      double y = (1 - t) * (1 - t) * 11 + 2 * (1 - t) * t * 9 + t * t * 25;
      double half = 2.6 - t * .5;
      for (int dy = -3; dy <= 3; dy++) {
        for (int dx = -3; dx <= 3; dx++) {
          if (Math.hypot(dx, dy) <= half) {
            boolean stripe = (int) (t * 8) % 3 == 0 && t < .78;
            int tone = dx + dy > 1 ? 1 : dx < -1 ? 3 : 2;
            c.px(round(x) + dx, round(y) + dy, t > .78 ? rgb("fff4e4") : stripe ? TAIL[0] : TAIL[tone]);
          }
        }
      }
    }
  }
}
