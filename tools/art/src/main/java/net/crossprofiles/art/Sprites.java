package net.crossprofiles.art;

import java.util.List;

/** Hand-placed sprites. The caller gives every character its color. */
final class Sprites {

  static final String LILY = """
      ...oo...
      .o.Oo.o.
      oOoOOoOo
      .oOyyOo.
      .oOyyOo.
      oOoOOoOo
      .o.oO.o.
      ...oo...
      """;

  static final String DAISY = """
      ..ww..
      .wwww.
      wwyyww
      wwyYww
      .wwww.
      ..ww..
      """;

  static final String BIG_FLOWER = """
      ....ppp....
      .ppp.P.ppp.
      pPPPpPpPPPp
      pPPPPpPPPPp
      .pPPyyyPPp.
      .ppPyYyPpp.
      .pPPyyyPPp.
      pPPPPpPPPPp
      pPPPpPpPPPp
      .ppp.P.ppp.
      ....ppp....
      """;

  static final String SAKURA = """
      ..p.p..
      .pPpPp.
      pPPwPPp
      .pwywp.
      pPPwPPp
      .pPpPp.
      ..p.p..
      """;

  static final String SAKURA_SMALL = """
      .p.p.
      pPwPp
      .wyw.
      pPwPp
      .p.p.
      """;

  static final List<String> PETALS = List.of("pP\n.p", "Pp\np.", "P", "pP");

  static final String MUSHROOM_SMALL = """
      ..rrrr..
      .rRRwRr.
      rRwRRRdr
      rdRRdddr
      .rSSSsr.
      ...SSs..
      ...SSs..
      """;

  static final String FERN = """
      ...ggggg....
      ..gGGGGGg...
      .gGg...gGg..
      .gG..gg.gG..
      .gG.gG..gG..
      .gG..ggggg..
      ..gG........
      ...gG....g..
      g...gG..gG..
      gG..gG.gG...
      .gGggGgg....
      ..ggGGg.....
      ....gG......
      ....gG......
      """;

  static final String BEE = """
      ....ww.ww....
      ...wWWwWWw...
      ....wWwWw....
      ..kkykkykk...
      .kyykYykyyk..
      kyYykYYkyYyk.
      kykykyykyykkk
      kyyykyykyyk..
      .kkkkkkkkk...
      """;

  static final String HIVE = """
      ......kkkkkkkkkkkkkk......
      ...kkkbbbbbbbbbbbbbbkkk...
      .kkbbBBBBBBBBBBBBBBBBbbkk.
      kbbBBBBBBBBBBBBBBBBBBBBbbk
      kddddddddddddddddddddddddk
      .kyYYYYYYYYYYYYYYYYYYYYyk.
      .kyYYYYYYYYYYYYYYYYYYYyyk.
      .kaayyyyyyyyyyyyyyyyyyaak.
      .kddddddddddddddddddddddk.
      .kyYYYYYYYYYYYYYYYYYYYYyk.
      .kyYYYYYYYkkkkkkYYYYYYyyk.
      .kyyYYYYYkkkkkkkkYYYYYyyk.
      .kaayyyyykkkkkkkkyyyyyaak.
      .kdddddddddddddddddddddkk.
      .kyYYYYYYYYYYYYYYYYYYYYyk.
      .kyyYYYYYYYYYYYYYYYYYyyyk.
      .kaaayyyyyyyyyyyyyyyyaaak.
      .kkkkkkkkkkkkkkkkkkkkkkkk.
      ...kddk............kddk...
      ...kddk............kddk...
      """;

  static final String LANTERN = """
      .....k.....
      .....k.....
      ...kkkkk...
      ..kdddddk..
      .krRRRRRrk.
      krRyRyRyRrk
      krRYRYRYRrk
      krRYRYRYRrk
      krRYRYRYRrk
      krRyRyRyRrk
      .krRRRRRrk.
      ..kdddddk..
      ...kkkkk...
      .....t.....
      ....ttt....
      .....t.....
      .....t.....
      """;

  static final String MOON = """
      .........mmmmmm.........
      ......mmmMMMmm..........
      ....mmMMMMm.............
      ...mMMMMm...............
      ..mMMMMm................
      .mMMMMm.................
      .mMMMm..................
      mMMsMm..................
      mMMMMm..................
      mMMMMm..................
      mMMMMm..................
      mMsMMm..................
      mMMMMMm.................
      mMMMMMm................m
      .mMMMMMm..............m.
      .mMMsMMMmm..........mmm.
      ..mMMMMMMMmmm....mmmMm..
      ...mMMMMMMMMMmmmmMMMm...
      ....mmMMMMsMMMMMMMMm....
      ......mmMMMMMMMMmm......
      ........mmmmmmmm........
      """;

  static final String STAR_BIG = """
      ...m...
      ...M...
      ..mMm..
      mMMWMMm
      ..mMm..
      ...M...
      ...m...
      """;

  static final String STAR_MID = """
      ..m..
      .mWm.
      ..m..
      """;

  static final String BOOK = """
      ......ggggg......
      ...gggGGGGGgg....
      .ggGGGGgGGGGGgg..
      gGGGggGGGGgGGGGg.
      kgGGGGGGggGGGGggk
      kwkgGGGGGGGGggwwk
      .kwwkgGGGGggwwwk.
      ..kkwwkgggwwwkk..
      ....kkwwwwkkk....
      ......kkkk.......
      """;

  static final String CLOUD_WIDE = """
      .........hhhh...........
      .......hhHHHHhh.........
      ......hHHHHHHHHh.hhh....
      ...hhhHHHHHHHHHHhHHHh...
      ..hHHHHHHHHHHHHHHHHHHh..
      .hHHHHHMMHHHHHHMHHHHHHh.
      hHHHMMMMMMMHHMMMMMMHHHHh
      MMMMMMMMMMMMMMMMMMMMMMMM
      .MMMDDDMMMMDDDDMMMDDDMM.
      ...DDDDDDDDDDDDDDDDDD...
      """;

  static final String CLOUD_SMALL = """
      .....hhhh........
      ....hHHHHh.hh....
      ..hhHHHHHHhHHh...
      .hHHHHHHHHHHHHhh.
      hHHHMMMHHHHMMHHHh
      MMMMMMMMMMMMMMMMM
      .MMDDDMMMDDDDMMM.
      ...DDDDDDDDDDD...
      """;

  static final String MUSHROOM_BIG = """
      .....rrrrrr.....
      ...rrRRRRRRrr...
      ..rRRwwRRRRRRr..
      .rRRRwwRRRwwRRr.
      .rRRRRRRRRwwRRr.
      rRwwRRRRRRRRRRdr
      rRwwRRRwwRRRRddr
      rddRRRRwwRRdddrr
      .rrddddddddddrr.
      ...srSSSSSSrs...
      .....SSSSSs.....
      .....SSSSSs.....
      .....SSSSss.....
      .....SSSSSs.....
      ....sSSSSSss....
      """;

  static final String CAT_SMALL = """
      .k..k.......
      kLkkLk......
      kLLLLk...kk.
      kELLEk...kLk
      kLLLKk....kK
      .kLLKkk...kK
      ..kLLKKk.kKk
      .kLLLLKKkKk.
      .kLkLLKKKk..
      .kLkLkLKKk..
      .kkkkkkkkk..
      """;

  static final String HONEY_JAR_SMALL = """
      ...kkkkkkk...
      ..kRwRwRwRk..
      ..kwRwRwRwk..
      ...kkkkkkk...
      ..kGHHHHHdk..
      .kGLHHHHHHdk.
      .kGHHHHHHHdk.
      .kGkkkkkkHdk.
      .kGkccackHdk.
      .kGkcayakHdk.
      .kGkccackHdk.
      .kGkkkkkkHdk.
      .kGHHHHHHHdk.
      .kGHHHHHHhdk.
      ..kdhhhhhdk..
      ...kkkkkkk...
      """;

  private Sprites() {
  }
}
