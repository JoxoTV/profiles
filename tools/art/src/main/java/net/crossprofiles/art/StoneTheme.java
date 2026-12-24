package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Plants.blob;

/** Old stone wall with moss, where a small stone cat keeps watch below the portrait. */
final class StoneTheme extends Theme {

  private static final int[] STONE = ramp("2b2a33 4a4854 62606d 7b7986 a3a1ad");
  private static final int BRASS = rgb("c9a24a");

  StoneTheme() {
    super("stone", "17161c");
    this.well = ramp("1a1920 23222a 34333d 3a3944 85838f");
    this.darkWell = ramp("121116 16151b 201f27 25242d 85838f");
    this.header = ramp("1a1920 3c3a46 555362 6b6979 9a98a6");
    this.tab = ramp("16202c 26384c 36506a 486a86 7ea4ba");
    this.tabAlt = ramp("241c16 443628 5e4c38 7a664c ab9672");
    this.button = ramp("16151b 32313b 484653 5c5a68 8a8896");
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.bricks(c, random, PX, PY, PW, PH, ramp("26252d 3b3a45 484753 565461"), 20, 10);
    border(c, random, STONE);
    innerShadow(c, "1f1e26");
    for (int x : new int[] {PX - 3, R - 13}) {
      for (int y : new int[] {PY - 3, B - 13}) {
        corner(c, x, y);
      }
    }
    for (int x : new int[] {150, 219, 288}) {
      for (int y : new int[] {PY, B - 8}) {
        c.rect(x - 7, y, 14, 8, STONE[0]);
        c.rect(x - 6, y, 12, 7, STONE[3]);
        c.rect(x - 6, y, 12, 1, STONE[4]);
        c.rect(x - 2, y + 2, 4, 3, STONE[0]);
        c.rect(x - 1, y + 2, 2, 2, BRASS);
      }
    }
  }

  private static void corner(Canvas c, int x, int y) {
    c.rect(x, y, 16, 16, STONE[0]);
    c.rect(x + 1, y + 1, 14, 14, STONE[2]);
    c.rect(x + 1, y + 1, 13, 1, STONE[4]);
    c.rect(x + 1, y + 1, 1, 13, STONE[4]);
    c.rect(x + 2, y + 14, 13, 1, STONE[1]);
    c.rect(x + 14, y + 2, 1, 13, STONE[1]);
    c.rect(x + 4, y + 4, 8, 8, STONE[0]);
    c.rect(x + 5, y + 5, 7, 7, STONE[3]);
    c.rect(x + 5, y + 5, 6, 1, STONE[4]);
    c.rect(x + 7, y + 7, 3, 3, STONE[0]);
    c.rect(x + 7, y + 7, 2, 2, BRASS);
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    int[] moss = ramp("2f3a2c 465440 5f7054 7f9270");
    int x = NOOK.x();
    int y = NOOK.y();
    int floor = y + NOOK.h();
    c.rect(x + 21, y + 11, 22, 5, STONE[0]);
    c.rect(x + 22, y + 11, 20, 4, STONE[2]);
    c.rect(x + 22, y + 11, 20, 1, STONE[4]);
    c.rect(x + 25, y + 13, 14, 1, STONE[1]);
    c.stamp(Sprites.CAT_SMALL, key("kKLE", "1c1b22 6b6977 a3a1ad e0bd62"), x + 26, y);
    Plants.grass(c, random, x + 3, x + 18, floor, 4, 6, moss);
    Plants.grass(c, random, x + 47, x + 61, floor, 4, 7, moss);
    for (Plants.Blob patch : new Plants.Blob[] {
        blob(60, B - 1, 15, 4), blob(378, B - 1, 19, 5), blob(R, 214, 4, 13), blob(PX, 112, 4, 11),
        blob(118, PY, 13, 3), blob(330, PY, 18, 4)}) {
      Plants.foliage(c, random, moss, .7, patch);
    }
    int[][] vines = {{108, 7}, {124, 11}, {322, 9}, {338, 13}, {344, 7}};
    for (int[] vine : vines) {
      Plants.vine(c, random, vine[0], PY + 2, vine[1], moss[0], moss, 1);
    }
    for (int daisy : new int[] {48, 70, 366, 390}) {
      c.stamp(Sprites.DAISY, key("wyY", "dedce6 b98f3c e0bd62"), daisy, B - 7);
    }
  }
}
