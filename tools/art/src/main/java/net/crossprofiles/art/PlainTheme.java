package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;

/** The free frame: flat gray with one bevel. */
final class PlainTheme extends Theme {

  PlainTheme() {
    super("default_gray", "141418");
    this.well = ramp("1c1c21 24242a 303037 303037 5f5f69");
    this.darkWell = ramp("17171b 1c1c21 26262c 26262c 5f5f69");
    this.header = ramp("1c1c21 37373f 4a4a54 5c5c67 7d7d89");
    this.gold = this.header;
    this.fire = this.header;
    this.water = this.header;
    this.tab = this.header;
    this.tabAlt = this.header;
    this.button = this.header;
    this.green = ramp("16211a 2b4633 3a5f45 4b7857 6f9d7c");
    this.red = ramp("231618 53282c 74383c 91484b b8706f");
    this.closeMark = rgb("f0f0f2");
  }

  @Override
  boolean plain() {
    return true;
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    c.rect(PX + 1, PY, PW - 2, PH, rgb("44444d"));
    c.rect(PX, PY + 1, PW, PH - 2, rgb("44444d"));
    bevel(c, 0, rgb("8e8e9a"), rgb("2a2a30"));
    bevel(c, 1, rgb("6e6e79"), rgb("35353c"));
  }

  private static void bevel(Canvas c, int inset, int light, int dark) {
    c.rect(PX + 1, PY + inset, PW - 2, 1, light);
    c.rect(PX + inset, PY + 1, 1, PH - 2, light);
    c.rect(PX + 1, B - 1 - inset, PW - 2, 1, dark);
    c.rect(R - 1 - inset, PY + 1, 1, PH - 2, dark);
  }
}
