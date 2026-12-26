package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.ramp;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Small pictures for the background of the website. They have their real size, and the website makes them bigger. */
public final class SitePictures {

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

  private static final String EMBER = """
      .oo.
      oyWo
      oyyo
      .oo.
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

  /** Petal of a sunflower. */
  private static final String RAY = """
      ...dY
      ..dYW
      .dYWy
      dyYy.
      dyy..
      """;

  private static final String FEATHER = """
      .......bW
      ....bWWWb
      ..bWWWWb.
      .bWWsWb..
      .WWsWWb..
      .WsWbb...
      .sbb.....
      s........
      """;

  /** Small picture that is drawn with the same tools as the big ones. */
  private static BufferedImage mote(int size, java.util.function.Consumer<Canvas> art) {
    Canvas c = new Canvas(size, size);
    art.accept(c);
    return c.image();
  }

  private SitePictures() {
  }

  /** Argument: folder for the pictures. */
  public static void main(String[] args) throws IOException {
    Path folder = Files.createDirectories(Path.of(args[0]));
    for (Map.Entry<String, BufferedImage> picture : all().entrySet()) {
      PictureFiles.png(folder.resolve("site-" + picture.getKey() + ".png"), picture.getValue());
    }
  }

  private static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    all.put("bee", Canvas.of(Sprites.BEE, key("kyYwW", "2c1409 e09a1c ffd040 bcdce4 f4ffff")).image());
    all.put("leaf", Canvas.of(LEAF, key("gGHs", "3f7a22 6cab34 a4d45c 5a3a1c")).image());
    all.put("petal", Canvas.of(PETAL, key("pPw", "f08cac fcb8cc ffe4ec")).image());
    all.put("star", Canvas.of(STAR, key("yW", "f8c838 fff0a0")).image());
    all.put("daisy", Canvas.of(Sprites.DAISY, key("wyY", "ffffff d08a1c ffd85c")).image());
    all.put("dot", Canvas.of(DOT, key("gG", "e8f0fa ffffff")).image());
    all.put("flake", Canvas.of(SnowTheme.FLAKE, key("wW", "c8dcf8 ffffff")).image());
    all.put("bubble", Canvas.of(OceanTheme.BUBBLE, key("bWw", "8cd4e4 ffffff c8f0f8")).image());
    all.put("ember", Canvas.of(EMBER, key("oyW", "f87c18 ffc83c fff8c8")).image());
    all.put("glow", Canvas.of(EMBER, key("oyW", "e8a828 ffe068 fffce0")).image());
    all.put("spark", Canvas.of(STAR, key("yW", "c07cf0 fce8ff")).image());
    all.put("maple", mote(12, c -> Foliage.maple(c, 6, 5, 200, 9, Foliage.ORANGE)));
    all.put("silver", Canvas.of(STAR, key("yW", "9c9cc0 ffffff")).image());
    all.put("saturn", mote(15, c -> {
      Skies.ring(c, 7, 7, 4.6, 7, .34, -18, ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff"), false);
      Skies.planet(c, 7, 7, 3.6, PlanetTheme.PLANET, -18, 3.1);
      Skies.ring(c, 7, 7, 4.6, 7, .34, -18, ramp("7c7ea0 a8aac8 d0d2e8 f4f4ff"), true);
    }));
    all.put("ray", Canvas.of(RAY, key("dyYW", "c87408 f0a414 ffcc30 fff0a0")).image());
    all.put("feather", Canvas.of(FEATHER, key("sbW", "5c9cc0 b0dcf0 ffffff")).image());
    all.put("chain", Canvas.of(CHAIN, key("kdgGW", "1c1e26 565c68 848c9a b8c0cc ffffff")).image());
    all.putAll(SiteGrounds.all());
    all.putAll(SiteLandscapes.all());
    all.putAll(SiteWorlds.all());
    all.putAll(SiteSeasons.all());
    all.putAll(SiteTops.all());
    all.putAll(SiteFrames.all());
    all.putAll(SiteParts.all());
    all.put("wrench", Awards.wrench().image());
    all.put("hammer", Awards.hammer().image());
    all.put("head", ReadmePictures.head());
    return all;
  }
}
