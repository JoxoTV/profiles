package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Plants.blob;

import java.util.List;
import java.util.Map;

/** Warm wood under a deep pile of autumn leaves, with a black cat that looks out of it. */
final class LeafTheme extends Theme {

  static final int[] WOOD = ramp("2a100a 5a2814 844020 ac5e2e dc9450");

  private static final String HEDGEHOG = """
      .......s..s.s......
      ....s.ssssssss.s...
      ...sssSsSsSsSsss...
      ..ssSsSsSsSsSsSss..
      .ssSsSsSsSsSsSsSss.
      ssSsSsSsSsSsSsSssFF.
      sSsSsSsSsSsSsSsFFkFF
      ssSsSsSsSsSsSsFFFFFn
      .sssSsSsSsSsSFFFFFF.
      ..sffsssssffsFFFff..
      ....ff....ff........
      """;

  LeafTheme() {
    super("autumn", "1c0a06");
    this.well = ramp("24100c 301610 48231a 502a1e b0683a");
    this.darkWell = ramp("1a0a08 22100c 34180f 3c1e14 e08c3c");
    this.header = ramp("280e08 6c2814 98401c bc5c28 f0a050");
    this.gold = ramp("341604 7c4408 b06c10 d49424 ffd868");
    this.fire = ramp("300a08 84201a b83820 dc5c2c ffa468");
    this.water = ramp("18242a 34545c 4c7c80 68a09c a8d4c4");
    this.green = ramp("1a2008 445010 687420 8c9834 c8cc64");
    this.red = ramp("2c0808 701818 9c2c20 c44830 f48c60");
    this.tab = ramp("341206 8c3c10 c05c18 e08028 ffc060");
    this.tabAlt = ramp("280e0a 602c1c 84442c a86440 dca070");
    this.button = ramp("240c08 602818 8c4024 b05c34 e8a064");
  }

  @Override
  void behind(Canvas c, ArtRandom random) {
    // Less is more: heaps in the corners and under the cat, and between them you still see the wood.
    Foliage.pile(c, random, 1.0, Foliage.MIXED,
        blob(46, 18, 21, 7), blob(100, 18, 22, 6), blob(142, 17, 34, 8), blob(182, 18, 18, 6), blob(392, 18, 21, 7), blob(26, 38, 11, 20), blob(412, 38, 11, 20),
        blob(29, 247, 16, 19), blob(409, 247, 16, 19), blob(62, 264, 28, 8), blob(376, 264, 28, 8));
  }

  @Override
  void panel(Canvas c, ArtRandom random) {
    Materials.planks(c, random, PX, PY, PW, PH, ramp("34160e 4c2214 5e2c1a 6c3620"), 13);
    border(c, random, WOOD);
    innerShadow(c, "2a100a");
  }

  @Override
  void front(Canvas c, ArtRandom random) {
    Foliage.stamp(c, Foliage.TAIL, 168, 4);
    Foliage.stamp(c, Foliage.HEAD, 112, 3);
    Foliage.pile(c, random, 1.1, Foliage.MIXED,
        blob(46, 18, 15, 5), blob(98, 21, 15, 4), blob(154, 21, 12, 4), blob(190, 20, 14, 4), blob(392, 18, 15, 5), blob(33, 38, 6, 13), blob(405, 38, 6, 13),
        blob(32, 254, 14, 10), blob(406, 254, 14, 10), blob(62, 264, 18, 5), blob(376, 264, 18, 5));
    int[][] maples = {{44, 15, 250, 9, 0}, {62, 20, 200, 7, 1}, {92, 17, 290, 8, 2}, {204, 17, 240, 8, 1}, {394, 15, 290, 9, 0}, {376, 20, 330, 7, 2}, {29, 34, 200, 9, 1}, {409, 36, 340, 9, 1}, {33, 56, 160, 7, 2}, {405, 58, 20, 7, 0},
        {25, 243, 200, 10, 0}, {413, 243, 340, 10, 1}, {46, 261, 250, 9, 1}, {392, 261, 290, 9, 0}, {74, 266, 230, 7, 2}, {364, 266, 310, 7, 2}, {22, 264, 210, 8, 2}, {416, 264, 330, 8, 2}};
    for (int[] at : maples) {
      Foliage.maple(c, at[0], at[1], at[2], at[3], List.of(Foliage.RED, Foliage.ORANGE, Foliage.GOLD).get(at[4]));
    }
    // Single leaves that lie on the frame or fall past it.
    int[][] falling = {{250, 14, 300, 6, 1}, {318, 18, 200, 6, 0}, {18, 96, 130, 7, 0}, {30, 142, 40, 6, 1}, {14, 186, 220, 6, 2}, {421, 104, 60, 7, 2}, {408, 150, 150, 6, 0}, {424, 196, 320, 6, 1}, {148, 268, 200, 6, 0}, {222, 266, 320, 7, 1}, {296, 269, 240, 6, 2}};
    for (int[] at : falling) {
      Foliage.maple(c, at[0], at[1], at[2], at[3], List.of(Foliage.RED, Foliage.ORANGE, Foliage.GOLD).get(at[4]));
    }
    // A few leaves in front of the chin, so the cat really sits in the pile.
    for (int[] at : new int[][] {{105, 26, 0}, {114, 28, 1}, {126, 29, 3}, {138, 28, 2}, {147, 26, 0}, {166, 21, 3}, {176, 22, 1}, {185, 20, 0}}) {
      Canvas one = c.blank();
      Foliage.leaf(one, random, at[0], at[1], Foliage.MIXED.get(at[2]), 0);
      one.outline(Foliage.MIXED.get(at[2])[0]);
      c.over(one);
    }
    this.nook(c, random);
    this.mushrooms(c);
    Foliage.scatter(c, random, 6, 6, 80, 22, 140);
    Foliage.scatter(c, random, 6, 408, 80, 22, 140);
    Foliage.scatter(c, random, 5, 230, 8, 120, 6);
    Foliage.scatter(c, random, 5, 110, 270, 210, 6);
  }

  /** Hedgehog below the portrait, on its way through the leaves. */
  private void nook(Canvas c, ArtRandom random) {
    int x = NOOK.x();
    int y = NOOK.y();
    Foliage.pile(c, random, 1.2, Foliage.MIXED, blob(x + 14, y + 14, 14, 3), blob(x + 48, y + 14, 14, 3));
    Decoration.outlined(c, WOOD[0], layer -> layer.stamp(HEDGEHOG, key("sSFfkn", "4c2c1c 9c7048 e8b880 b88050 180c08 180c08"), x + 22, y + 4));
  }

  private void mushrooms(Canvas c) {
    Map<Character, Integer> toadstool = key("krRwsS", "280a08 c02c20 e85038 fff4e0 e8d0ac b89468");
    String art = """
        ....kkkkk....
        ..kkRRRRRkk..
        .kRwwRRRRwRk.
        kRRwwRRRRRRrk
        krRRRRwwRRrrk
        kkrrrrwwrrrkk
        ..kksssSSkk..
        ....ksssk....
        ....ksssSk...
        ....ksssSk...
        ....kkkkkk...
        """;
    c.stamp(art, toadstool, 92, 264);
    c.stamp(art, toadstool, 333, 264, true);
  }
}
