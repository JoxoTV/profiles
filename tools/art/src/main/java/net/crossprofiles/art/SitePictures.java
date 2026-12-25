package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** Small pictures for the background of the website. They have their real size, and the website makes them bigger. */
final class SitePictures {

  private static final String LEAF = """
      ....gG
      ..gGGg
      .gGHGg
      gGHGg.
      gGGg..
      sg....
      """;

  private static final String PETAL = """
      .pPP
      pPwP
      pPP.
      """;

  private static final String STAR = """
      ...y...
      ...y...
      ..yWy..
      yyWWWyy
      ..yWy..
      ...y...
      ...y...
      """;

  private static final String DOT = """
      gG
      Gg
      """;

  private static final String CHAIN = """
      ..kkkkkk..
      .kGWGGggk.
      kGWkkkkGgk
      kGk....kgk
      kGk.gG.kgk
      kgk.gG.kgk
      kgk.gG.kdk
      kggkkkkgdk
      .kggggddk.
      ..kkkkkk..
      ....gG....
      ....gG....
      """;

  private SitePictures() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("bee", Canvas.of(Sprites.BEE, key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff")).image());
    all.put("leaf", Canvas.of(LEAF, key("gGHs", "3f7a22 6cab34 a4d45c 5a3a1c")).image());
    all.put("petal", Canvas.of(PETAL, key("pPw", "f08cac fcb8cc ffe4ec")).image());
    all.put("star", Canvas.of(STAR, key("yW", "f8c838 fff0a0")).image());
    all.put("daisy", Canvas.of(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c")).image());
    all.put("dot", Canvas.of(DOT, key("gG", "e8f0fa ffffff")).image());
    all.put("chain", Canvas.of(CHAIN, key("kdgGW", "1c1e26 565c68 848c9a b8c0cc ffffff")).image());
    all.putAll(SiteGrounds.all());
    all.putAll(SiteLandscapes.all());
    all.putAll(SiteTops.all());
    all.putAll(SiteFrames.all());
    all.putAll(SiteParts.all());
    all.put("wrench", Awards.wrench().image());
    all.put("hammer", Awards.hammer().image());
    all.put("head", ReadmePictures.head());
    return all;
  }
}
