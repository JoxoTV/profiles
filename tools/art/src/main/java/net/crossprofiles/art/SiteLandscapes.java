package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;
import static net.crossprofiles.art.Palette.mix;
import static net.crossprofiles.art.Palette.ramp;
import static net.crossprofiles.art.Palette.rgb;
import static net.crossprofiles.art.Scenery.threshold;
import static net.crossprofiles.art.Scenery.tone;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The landscapes behind the website, one for every frame. Each of them has a sky, far mountains, land in the middle, and a
 * near meadow, and the website moves these layers at different speeds. Their pixels are as small as the ones of the frames,
 * and all layers repeat without a visible edge.
 */
final class SiteLandscapes {

  private static final int WIDTH = 960;
  private static final int HEIGHT = 340;
  private static final int SKY_HEIGHT = 600;
  /** Things may stand this far over the edge. What sticks out comes back in on the other side. */
  private static final int EDGE = 130;

  /** Height of the ground at a place. */
  private interface Line {
    int at(int x);
  }

  private final String frame;
  private final ArtRandom random;
  private final Noise noise;
  private final Map<String, BufferedImage> all;

  private SiteLandscapes(String frame, Map<String, BufferedImage> all) {
    this.frame = frame;
    this.random = new ArtRandom(ArtRandom.seed("landscape " + frame));
    this.noise = new Noise("landscape " + frame, WIDTH);
    this.all = all;
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    new SiteLandscapes("default-gray", all).winter();
    new SiteLandscapes("stone", all).castle();
    new SiteLandscapes("honey-oak", all).honey();
    new SiteLandscapes("cherry-blossom", all).spring();
    new SiteLandscapes("starry-sky", all).night();
    new SiteLandscapes("mossy-forest", all).forest();
    return all;
  }

  private void save(String layer, Canvas c) {
    this.all.put(layer + "-" + this.frame, c.folded(EDGE));
  }

  // --- landscapes ---

  /** A village with a church at a frozen river, between snowy firs and mountains. */
  private void winter() {
    this.sky("6f9ad8 8bb3e6 a8caf0 c4dcf7 dce9f9 efeef6 fdeee6");
    this.sun("ffe9b8 fff4d8 ffffff");
    this.clouds("a8c0e4 c8daf2 e4eefb f8fbff ffffff");
    int haze = rgb("dde8f6");
    int[] rock = ramp("4c5f86 61759c 7d92b6 9fb2d0 c0cfe4");
    int[] snow = ramp("a9c0e6 cfdff6 eef5fd ffffff");
    Canvas far = canvas();
    this.range(far, new int[][] {{120, 96, 190}, {400, 80, 210}, {660, 100, 180}, {880, 88, 190}}, rock, snow, 84, haze, .5);
    this.range(far, new int[][] {{36, 66, 200}, {256, 24, 240}, {524, 56, 200}, {776, 30, 240}}, rock, snow, 100, haze, 0);
    this.save("far", far);

    int[] ground = ramp("8ea8d6 aac2e6 c6d9f2 dfebfa f2f8ff ffffff");
    int[] ice = ramp("5c94cc 80b4e0 a4d0f0 c8e8fc ffffff");
    int[] white = ramp("a9c0e6 d4e3f7 f2f8ff ffffff");
    int[] green = ramp("16343a 20484a 2f6460 47857a");
    Canvas middle = canvas();
    Line back = waves(172, 14, 2, .5, 6, 5);
    this.hill(middle, back, ground, .55, false);
    this.forest(middle, back, 40, 24, 44, ramp("3c6276 4e788a 6892a2 88b0bc"), ramp("d4e3f4 e8f1fb f6faff"));
    Line front = waves(204, 12, 2, 2.1, 5, 5);
    this.hill(middle, front, ground, 0, false);
    this.stream(middle, front, 640, 70, ice, ramp("8ea8d6 f2f8ff"));
    Buildings.Style wood = new Buildings.Style(ramp("5c3428 7c4838 9c6048"), ramp("4c3020 6c4830 8c6240 ac8258"), white, true);
    Buildings.Style red = new Buildings.Style(ramp("4c3c44 6c5860 8c7880"), ramp("6c2020 943030 b84840 d86c5c"), white, true);
    Buildings.Style stone = new Buildings.Style(ramp("38506c 4c6c90 6c90b4"), ramp("8c8480 b0a8a0 d0c8bc ece4d8"), white, false);
    Buildings.smoke(middle, EDGE + 262, front.at(250) - 52, ramp("c4d4ea f0f5fc"));
    Buildings.smoke(middle, EDGE + 562, front.at(550) - 50, ramp("c4d4ea f0f5fc"));
    Buildings.house(middle, EDGE + 226, front.at(250) + 2, 44, 20, wood);
    Buildings.house(middle, EDGE + 298, front.at(318) + 1, 38, 18, red);
    Buildings.church(middle, EDGE + 380, front.at(410) + 3, stone);
    Buildings.house(middle, EDGE + 468, front.at(486) + 3, 36, 18, wood);
    Buildings.house(middle, EDGE + 528, front.at(550) + 2, 42, 19, red);
    Buildings.fence(middle, EDGE + 176, EDGE + 222, x -> front.at(Math.floorMod(x - EDGE, WIDTH)) + 6, ramp("4c3020 7c5838 c8d8ee"));
    Buildings.fence(middle, EDGE + 576, EDGE + 618, x -> front.at(Math.floorMod(x - EDGE, WIDTH)) + 6, ramp("4c3020 7c5838 c8d8ee"));
    this.firs(middle, front, new int[][] {{40, 58}, {66, 44}, {150, 62}, {174, 46}, {356, 48}, {448, 44}, {730, 60}, {758, 46}, {846, 64}, {872, 50}, {904, 42}}, green, white);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(262, 10, 2, 1.2, 4, 5);
    this.firs(near, line, new int[][] {{22, 112}, {66, 84}, {110, 60}, {590, 104}, {634, 74}, {846, 118}, {894, 88}}, ramp("0c2428 143638 20504c 347068"), white);
    this.hill(near, line, ground, 0, false);
    for (int[] at : new int[][] {{160, 20, 16}, {190, 12, 9}, {330, 16, 13}, {450, 24, 20}, {482, 13, 10}, {720, 20, 15}, {780, 13, 11}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 6, at[1], at[2], ramp("46587c 5c7098 7c90b4 a0b2d0"), white);
    }
    this.save("near", near);
  }

  /** A castle on a green mountain. A path winds up to its gate, and water falls into a river. */
  private void castle() {
    this.sky("6c9cb8 88b2c6 a6c8d2 c2dadc dbe8e2 eef2e2 f8f4e0");
    this.sun("f8e4a8 fff2cc fffdf0");
    this.clouds("a4bcc4 c4d6d8 e0ebe8 f4f8f4 ffffff");
    int haze = rgb("d4e4de");
    Canvas far = canvas();
    this.range(far, new int[][] {{140, 84, 170}, {390, 104, 160}, {640, 78, 180}, {880, 96, 170}}, ramp("56707c 6c8890 8aa4a8 aabebe c4d2ce"), null, 0, haze, .5);
    this.range(far, new int[][] {{30, 72, 180}, {250, 92, 160}, {520, 66, 170}, {770, 56, 200}}, ramp("40585c 547070 708c86 94aca0 b4c4b4"), ramp("c4d2d2 e4ecea ffffff ffffff"), 26, haze, .12);
    this.save("far", far);

    int[] grass = ramp("2f5230 41693a 5a8646 7aa656 9cc46c c0dc8c");
    int[] pale = ramp("5c8464 709872 88ae82 a4c496 bed6aa d6e6c0");
    int[] stone = ramp("3c4448 545e60 707a7a 8e9894 b0b8b0 d0d4c8");
    int[] trunk = ramp("3c2a1c 5c4228 84643c");
    int[] leaves = ramp("234a24 356830 508a3c 74ac4c a4cc68");
    Canvas middle = canvas();
    Line back = waves(184, 10, 3, 1, 6, 4);
    this.hill(middle, back, pale, .2, true);
    this.forest(middle, back, 34, 22, 38, ramp("41685c 547e6c 6c967e 8cb094"), null);
    // The castle stands on the highest place of this line.
    Line front = path(new int[][] {{0, 214}, {110, 206}, {230, 176}, {300, 138}, {420, 136}, {490, 172}, {600, 212}, {720, 218}, {820, 202}, {900, 206}});
    Buildings.castle(middle, EDGE + 360, front.at(360) + 2, ramp("5c6468 7c8688 9ca4a2 bcc2bc d8dad0 f0eee2"), ramp("1f3c54 2f5a78 4c80a0 78a8c0"));
    this.hill(middle, front, grass, 0, true);
    int[] moss = ramp("2c5226 44722f 68963e 94bc58 bcd87c");
    for (int[] at : new int[][] {{262, 26, 34}, {236, 18, 22}, {286, 20, 18}, {458, 22, 26}, {486, 30, 42}, {516, 20, 22}, {436, 14, 12}, {250, 14, 10}, {620, 16, 14}, {130, 15, 12}}) {
      int ground = front.at(at[0]) + (at[0] == 250 ? 40 : 14);
      Scenery.rock(middle, EDGE + at[0], ground, at[1], at[2], stone, moss);
      this.nestle(middle, EDGE + at[0], ground, at[1], grass);
    }
    this.stream(middle, front, 360, 16, ramp("8c7048 ac8e5c c8aa74 dcc48c ecdcac"), ramp("6c5434 c0dc8c"));
    this.fall(middle, EDGE + 482, front.at(486) - 24, 9);
    for (int[] at : new int[][] {{40, 44}, {84, 34}, {178, 40}, {222, 30}, {516, 32}, {560, 42}, {660, 46}, {706, 34}, {800, 42}, {850, 50}, {930, 36}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], front.at(at[0]) + 3, at[1], trunk, leaves);
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(264, 9, 2, 0, 4, 5);
    for (int[] at : new int[][] {{26, 30, 58}, {70, 22, 34}, {262, 24, 40}, {500, 28, 48}, {540, 18, 26}, {806, 34, 66}, {856, 24, 38}}) {
      Scenery.rock(near, EDGE + at[0], line.at(at[0]) + 8, at[1], at[2], ramp("30383a 465052 626e6c 848e88 a8b0a4"), moss);
    }
    Scenery.tree(near, this.random, EDGE + 160, line.at(160) + 4, 82, trunk, ramp("1b3e1e 2c5a28 477c33 6ca044 9cc65e"));
    Scenery.tree(near, this.random, EDGE + 660, line.at(660) + 4, 92, trunk, ramp("1b3e1e 2c5a28 477c33 6ca044 9cc65e"));
    this.hill(near, line, ramp("284a28 38602f 4e7c3a 6c9c48 90bc5c b8d87c"), 0, true);
    this.bushes(near, line, new int[] {110, 214, 312, 420, 596, 736, 920}, 18, ramp("1b3e1e 2c5a28 477c33 6ca044 9cc65e"));
    this.flowers(near, line, 60, "ffffff f4e8a0 c4dcff", "ffd85c");
    this.save("near", near);
  }

  /** Golden evening over wheat, sunflowers, a windmill, and a river of honey. */
  private void honey() {
    this.sky("e88c3c f2a24c f8b864 fccb80 fedd9e ffebbc fff6dc");
    this.sun("ffc44c ffe08c fffbe4");
    this.clouds("e09c60 f0b87c fbd29c ffe8c0 fff8e4");
    Canvas far = canvas();
    this.hill(far, waves(136, 16, 2, .3, 7, 3), ramp("d89c5c e0a868 e8b676 f0c486 f6d298 fbe0ac"), .35, false);
    Line hills = waves(158, 14, 3, 1.9, 6, 4);
    this.hill(far, hills, ramp("bc7c3c c88c48 d69e56 e2b068 ecc27c f6d694"), .12, false);
    for (int i = 0; i < 26; i++) {
      int x = i * 37 + this.random.below(20);
      Scenery.bush(far, this.random, EDGE + x, hills.at(x) + 2, 6 + i % 4, ramp("9c6830 b07c3c c89850 dcb068"));
    }
    this.save("far", far);

    int[] meadow = ramp("6c7420 848c2a a0a636 bcbe46 d6d45c eeea84");
    int[] wheat = ramp("a06818 bc8424 d8a238 eebe50 fcd874 fff0a8");
    int[] trunk = ramp("4a2c14 6c441f 966630");
    int[] gold = ramp("8a4c0c b06c14 d49424 f0b83c ffdc70");
    int[] green = ramp("44601c 5e7e24 80a030 a8c044 d4dc6c");
    int[] nectar = ramp("b46408 d88814 f8b02c ffd058 fff4b8");
    Canvas middle = canvas();
    Line back = waves(188, 12, 2, 1.7, 5, 5);
    this.hill(middle, back, wheat, .1, false);
    this.wheat(middle, back, 0, WIDTH, wheat);
    this.bushes(middle, back, new int[] {30, 74, 250, 290, 540, 700, 742, 900}, 11, green);
    Line front = waves(214, 12, 2, .4, 4, 5);
    this.hill(middle, front, meadow, 0, true);
    this.stream(middle, front, 700, 76, nectar, ramp("7c5410 eeea84"));
    this.wheat(middle, front, 60, 260, wheat);
    Buildings.windmill(middle, EDGE + 420, front.at(420) + 3, 62, ramp("8c7050 b89c74 dcc49c f8e8c8"), ramp("5c2014 8c3820 b85c34 dc8850"));
    Buildings.smoke(middle, EDGE + 520, front.at(500) - 50, ramp("ecc48c fff0d0"));
    Buildings.house(middle, EDGE + 480, front.at(500) + 3, 46, 20, new Buildings.Style(ramp("6c2414 9c3c20 c86034 ec9058"), ramp("a88858 ccac78 e8d09c fff0c8"), null, false));
    Buildings.fence(middle, EDGE + 534, EDGE + 600, x -> front.at(Math.floorMod(x - EDGE, WIDTH)) + 8, ramp("5c3814 8c5c28 c89850"));
    for (int[] at : new int[][] {{30, 46}, {290, 50}, {336, 38}, {620, 48}, {840, 52}, {890, 40}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], front.at(at[0]) + 3, at[1], trunk, at[0] % 4 == 0 ? green : gold);
    }
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(264, 9, 2, 2.4, 4, 5);
    Scenery.tree(near, this.random, EDGE + 150, line.at(150) + 4, 108, trunk, gold);
    // A nest of bees hangs from the old tree.
    near.rect(EDGE + 190, line.at(150) - 72, 1, 12, rgb("4a2c14"));
    Shape.fill(near, Shape.ellipse(EDGE + 190, line.at(150) - 48, 9, 13), ramp("8a4c0c c07c1c e8a830 ffd060"), (x, y) -> 1.7 + (x - EDGE - 190) * .12 - (Math.floorMod(y, 5) == 0 ? 1.2 : 0));
    Shape.fill(near, Shape.ellipse(EDGE + 189, line.at(150) - 42, 2.4, 2.4), ramp("3c2008"), (x, y) -> 0);
    for (int[] at : new int[][] {{34, 66, 11}, {60, 48, 9}, {8, 44, 8}, {560, 70, 11}, {588, 94, 14}, {620, 74, 12}, {648, 52, 9}, {852, 58, 10}, {880, 80, 13}, {912, 60, 10}}) {
      Scenery.sunflower(near, EDGE + at[0], line.at(at[0]) + 4, at[1], at[2]);
    }
    this.hill(near, line, ramp("56601a 6e7a22 8a942c a8ae3a c8ca50 e8e67c"), 0, true);
    for (int x : new int[] {270, 330, 470, 740}) {
      Buildings.hive(near, EDGE + x, line.at(x) + 2);
    }
    this.bushes(near, line, new int[] {104, 214, 400, 520, 680, 800, 948}, 15, green);
    this.flowers(near, line, 90, "ffc828 ffe878 f08c28 ffffff", "8a4c10");
    this.save("near", near);
  }

  /** A lake with a red bridge between blooming cherry trees, and a big mountain behind it. */
  private void spring() {
    this.sky("dc88b8 ea9fc8 f4b6d4 fbcade ffdce6 ffeae8 fff5ec");
    this.sun("ffc4b0 ffe0d4 fff8f4");
    this.clouds("e09cbc f0b8cf fbd3e0 ffe8ee ffffff");
    int haze = rgb("ffdfe8");
    int[] rock = ramp("6c4c8c 8464a4 a084bc c0a6d2 dcc6e2");
    Canvas far = canvas();
    this.range(far, new int[][] {{80, 128, 210}, {300, 140, 190}, {744, 132, 200}, {900, 122, 200}}, rock, null, 0, haze, .45);
    this.range(far, new int[][] {{524, 18, 350}}, rock, ramp("cdb4e2 e8daf4 f9f3fc ffffff"), 100, haze, 0);
    this.range(far, new int[][] {{192, 152, 180}, {840, 148, 180}, {372, 168, 140}}, ramp("6c4880 84609a a07cb2 bc9cc8 d4bcd8"), null, 0, haze, .25);
    this.save("far", far);

    int[] trunk = ramp("3c1c28 643844 946058");
    int[] pink = ramp("b03c6c d86894 f094b4 fcbccf ffe2ea");
    int[] pale = ramp("c86c94 e490b0 f6b4c8 ffd2de fff0f4");
    int[] grass = ramp("5c7c44 749654 90b066 aec87e cadc9a e2eebc");
    Canvas middle = canvas();
    Line back = waves(174, 9, 2, .2, 5, 4);
    this.hill(middle, back, ramp("90a478 a4b688 b8c89c ccd8b0 dee6c4 eef2d8"), .3, true);
    for (int i = 0; i < 20; i++) {
      int x = 10 + i * 48 + this.random.below(22);
      Scenery.tree(middle, this.random, EDGE + x, back.at(x) + 2, 20 + i % 4 * 5, trunk, pale);
    }
    this.water(middle, 198, ramp("7c74b4 948cc8 b0a4da ccc0ea e6dcf6 fff4fa"));
    this.shore(middle, 60, 210, 110, grass);
    this.shore(middle, 440, 210, 96, grass);
    this.shore(middle, 716, 206, 72, grass);
    Buildings.bridge(middle, EDGE + 258, 210, 98, 26);
    Buildings.pagoda(middle, EDGE + 716, 200, 4);
    for (int[] at : new int[][] {{12, 58}, {64, 46}, {130, 52}, {392, 48}, {444, 60}, {496, 46}, {664, 34}, {768, 38}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], 206, at[1], trunk, pink);
    }
    this.lilies(middle, new int[] {200, 330, 590, 620, 830, 880}, 226);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(268, 9, 2, 1.9, 4, 5);
    Scenery.crooked(near, this.random, EDGE + 70, line.at(70) + 4, 112, 1, trunk, pink);
    Scenery.crooked(near, this.random, EDGE + 580, line.at(580) + 4, 108, -1, trunk, pale);
    Scenery.crooked(near, this.random, EDGE + 890, line.at(890) + 4, 96, -1, trunk, pink);
    this.hill(near, line, ramp("44683a 588046 709a54 8eb466 b0cc80 d2e4a4"), 0, true);
    Buildings.gate(near, EDGE + 270, line.at(300) + 8, 66, 62);
    this.bushes(near, line, new int[] {164, 220, 410, 470, 690, 770}, 17, pink);
    this.flowers(near, line, 130, "ffc8d8 fff0f4 f490b0 ffffff", "f8a848");
    this.save("near", near);
  }

  /** Islands with crystals that float over a sea of clouds, and a planet with a ring. */
  private void night() {
    this.sky("0c0e34 13164a 1d2060 2c2e7a 403f94 5a52ac 7c6cc0");
    this.moon();
    this.clouds("20265e 2e3678 404a94 5a64b4 808cd4");
    int[] grass = ramp("1c4c74 2c7894 48a8b4 7cd8cc b8f4e0");
    int[] stone = ramp("1a1c4c 282c68 3a4086 5058a4 6c76c0 929cdc");
    int[][] glow = {ramp("1c5c98 2c94d0 50c4f0 98ecff f0ffff"), ramp("4c2898 7c4cd0 a87cf0 d4b0ff faf0ff"), ramp("8c2c80 cc4cb0 f084d4 ffb8ec fff0fc")};
    int[] trunk = ramp("241a44 40306c 64509c");
    int[] leaves = ramp("44248c 7040bc 9c68e4 c89cfc ecd4ff");
    int[] pink = ramp("7c2878 b04ca0 dc78c4 f8a8e0 ffdcf4");
    Canvas far = canvas();
    Scenery.planet(far, EDGE + 190, 62, 30);
    for (int[] at : new int[][] {{470, 60, 26}, {620, 96, 18}, {850, 74, 32}, {60, 120, 20}}) {
      Scenery.island(far, EDGE + at[0], at[1], at[2], ramp("2c4c84 3c6c9c 5490b4 80b8cc a8d8dc"), ramp("282c6c 363c82 464e98 5a62ae 727ac4 8c94d8"));
    }
    this.cloudSea(far, 214, 34, ramp("4c4a9c 5e5cb0 7672c4 948ed8 b8b0ea"));
    this.save("far", far);

    Canvas middle = canvas();
    for (int[] at : new int[][] {{84, 118, 58}, {292, 86, 36}, {500, 138, 84}, {744, 100, 50}, {892, 146, 40}, {650, 66, 20}, {206, 172, 26}}) {
      Scenery.island(middle, EDGE + at[0], at[1], at[2], grass, stone);
    }
    Buildings.observatory(middle, EDGE + 486, 136);
    Scenery.tree(middle, this.random, EDGE + 546, 138, 40, trunk, leaves);
    Scenery.tree(middle, this.random, EDGE + 440, 138, 30, trunk, pink);
    Scenery.tree(middle, this.random, EDGE + 58, 118, 44, trunk, leaves);
    Scenery.crystals(middle, EDGE + 110, 119, 44, glow[0]);
    Scenery.crystals(middle, EDGE + 292, 87, 38, glow[2]);
    Scenery.tree(middle, this.random, EDGE + 762, 100, 40, trunk, pink);
    Scenery.crystals(middle, EDGE + 722, 101, 36, glow[1]);
    Scenery.crystals(middle, EDGE + 892, 147, 46, glow[0]);
    Scenery.crystals(middle, EDGE + 206, 173, 24, glow[1]);
    this.fall(middle, EDGE + 530, 150, 8);
    this.fall(middle, EDGE + 74, 128, 6);
    this.cloudSea(middle, 232, 40, ramp("2e327e 3e4494 525aac 6e76c6 98a0e2"));
    this.save("middle", middle);

    Canvas near = canvas();
    for (int[] at : new int[][] {{140, 214, 64}, {612, 200, 76}, {850, 232, 44}}) {
      Scenery.island(near, EDGE + at[0], at[1], at[2], grass, stone);
    }
    Scenery.crystals(near, EDGE + 108, 216, 74, glow[0]);
    Scenery.tree(near, this.random, EDGE + 168, 214, 58, trunk, leaves);
    Scenery.crystals(near, EDGE + 572, 202, 66, glow[1]);
    Scenery.tree(near, this.random, EDGE + 616, 200, 62, trunk, pink);
    Scenery.crystals(near, EDGE + 656, 202, 58, glow[2]);
    Scenery.crystals(near, EDGE + 850, 234, 52, glow[0]);
    this.cloudSea(near, 286, 46, ramp("1a1d56 262a6c 363c86 4e56a4 727cc6"));
    this.save("near", near);
  }

  /** Magic forest with a very old tree, big mushrooms, and a stream that winds through the meadow. */
  private void forest() {
    this.sky("58a8e0 74bae8 92cdf0 b0def4 ccebf2 e2f4e4 f4f9d6");
    this.sun("ffdc64 fff0a8 fffde8");
    this.clouds("9cc4e0 c0dcee ddeef8 f4fafd ffffff");
    int haze = rgb("d0eae0");
    int[] snow = ramp("b4d4e4 dcecf4 f6fbfd ffffff");
    Canvas far = canvas();
    this.range(far, new int[][] {{132, 88, 190}, {392, 72, 210}, {660, 92, 190}, {892, 80, 200}}, ramp("4c8c98 609ea4 7cb2b2 9cc8c0 b8d8cc"), null, 0, haze, .45);
    this.range(far, new int[][] {{24, 72, 190}, {260, 30, 240}, {528, 64, 200}, {772, 40, 230}}, ramp("2c6864 3e7e72 589682 7cb296 a4ccac"), snow, 50, haze, .03);
    this.fall(far, EDGE + 276, 110, 7);
    this.save("far", far);

    int[] trunk = ramp("3c2614 60401f 8c6434");
    int[] leaves = ramp("1f5420 347a2a 54a034 80c444 b4e06c");
    int[] fir = ramp("123c24 1c5430 2e7040 4c9050");
    int[] red = ramp("6c1414 a02c20 d04830 f07850 ffb088");
    int[] violet = ramp("3c1c60 603488 8c54b4 b884d8 e0b8f4");
    Canvas middle = canvas();
    Line back = waves(172, 12, 2, .9, 6, 4);
    this.hill(middle, back, ramp("3c8454 4c965c 62aa66 7ebe74 9cd088 bee4a4"), .2, true);
    this.forest(middle, back, 62, 26, 50, ramp("226048 30745a 468c6c 66a884"), null);
    Line front = waves(206, 12, 2, 2.8, 4, 5);
    this.hill(middle, front, ramp("2c6c24 3c842c 549e38 74b848 9ad060 c4e688"), 0, true);
    this.stream(middle, front, 300, 74, ramp("2c78b0 4498cc 6cbce0 a0e0f0 f0ffff"), ramp("1f5420 c4e688"));
    this.firs(middle, front, new int[][] {{40, 66}, {74, 48}, {396, 54}, {590, 70}, {624, 52}, {920, 62}, {950, 46}}, fir, null);
    for (int[] at : new int[][] {{140, 44}, {452, 46}, {800, 50}, {860, 38}}) {
      Scenery.tree(middle, this.random, EDGE + at[0], front.at(at[0]) + 3, at[1], trunk, leaves);
    }
    Scenery.mushroom(middle, this.random, EDGE + 510, front.at(510) + 3, 48, red, true);
    Scenery.mushroom(middle, this.random, EDGE + 548, front.at(548) + 4, 26, red, false);
    Scenery.mushroom(middle, this.random, EDGE + 206, front.at(206) + 4, 34, violet, false);
    this.save("middle", middle);

    Canvas near = canvas();
    Line line = waves(264, 9, 2, 1.1, 4, 5);
    Scenery.tree(near, this.random, EDGE + 716, line.at(716) + 5, 152, trunk, ramp("184818 286c22 46902c 70b83c a8dc60"));
    Buildings.treehouse(near, EDGE + 726, line.at(716) - 54, 56);
    this.firs(near, line, new int[][] {{26, 116}, {74, 84}, {400, 108}, {444, 78}, {900, 96}}, ramp("0a2c1a 124024 1e5a30 34783c"), null);
    Scenery.mushroom(near, this.random, EDGE + 160, line.at(160) + 6, 76, red, true);
    Scenery.mushroom(near, this.random, EDGE + 212, line.at(212) + 6, 42, red, false);
    Scenery.mushroom(near, this.random, EDGE + 548, line.at(548) + 6, 56, violet, false);
    Scenery.mushroom(near, this.random, EDGE + 580, line.at(580) + 6, 32, violet, false);
    Scenery.mushroom(near, this.random, EDGE + 846, line.at(846) + 6, 40, red, false);
    this.hill(near, line, ramp("1f5a1c 2f7224 448e2e 62aa3c 88c652 b8e078"), 0, true);
    this.bushes(near, line, new int[] {116, 258, 320, 500, 634, 668, 780, 940}, 17, ramp("184818 286c22 46902c 70b83c a8dc60"));
    this.flowers(near, line, 110, "ffffff f8b0c8 ffe060 b8d8ff", "e09a1c");
    this.save("near", near);
  }

  // --- sky ---

  /** Colors from the top of the sky to the horizon. They blend into each other in a pattern of pixels. */
  private void sky(String text) {
    int[] colors = ramp(text);
    boolean stars = this.frame.equals("starry-sky");
    Canvas c = new Canvas(stars ? 480 : 8, SKY_HEIGHT);
    for (int y = 0; y < SKY_HEIGHT; y++) {
      // Many small steps, so the sky looks soft.
      double place = (double) y / SKY_HEIGHT * (colors.length - 1) * 6;
      int step = (int) place;
      int upper = mix(colors[step / 6], colors[Math.min(colors.length - 1, step / 6 + 1)], step % 6 / 6.0);
      int lower = mix(colors[(step + 1) / 6], colors[Math.min(colors.length - 1, (step + 1) / 6 + 1)], (step + 1) % 6 / 6.0);
      for (int x = 0; x < c.width; x++) {
        c.px(x, y, place - step > threshold(x, y) ? lower : upper);
      }
    }
    if (stars) {
      int[] light = ramp("5c64ac 8c98e0 c8d0ff ffffff");
      for (int i = 0; i < 760; i++) {
        int y = (int) (this.random.next() * this.random.next() * SKY_HEIGHT);
        c.px(this.random.below(c.width), y, light[this.random.below(4)]);
      }
      for (int i = 0; i < 26; i++) {
        Decoration.sparkle(c, 6 + this.random.below(c.width - 12), 6 + this.random.below(300), 2 + i % 5 / 4, rgb("ffffff"), rgb(i % 3 == 0 ? "ffd8a0" : "98a4f0"));
      }
    }
    this.all.put("sky-" + this.frame, c.image());
  }

  /** Clouds that are round on all sides. The lower balls are small and lie in the shadow. */
  private void clouds(String text) {
    int[] tones = ramp(text);
    Canvas wide = new Canvas(124, 62);
    Scenery.puffs(wide, List.of(new double[] {20, 36, 13}, new double[] {36, 26, 17}, new double[] {58, 21, 20}, new double[] {80, 27, 17}, new double[] {100, 35, 14}, new double[] {112, 41, 8},
        new double[] {10, 42, 7}, new double[] {30, 44, 11}, new double[] {48, 47, 12}, new double[] {68, 45, 13}, new double[] {88, 46, 10}), wide.height, tones);
    this.all.put("cloud-wide-" + this.frame, wide.image());
    Canvas small = new Canvas(78, 46);
    Scenery.puffs(small, List.of(new double[] {15, 27, 10}, new double[] {30, 18, 14}, new double[] {48, 21, 13}, new double[] {63, 29, 9}, new double[] {8, 32, 6},
        new double[] {24, 33, 9}, new double[] {41, 35, 9}, new double[] {56, 34, 7}), small.height, tones);
    this.all.put("cloud-small-" + this.frame, small.image());
  }

  /** Bright disc with soft rings around it. */
  private void sun(String text) {
    int[] tones = ramp(text);
    Canvas c = new Canvas(80, 80);
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double far = Math.hypot(x - 39.5, y - 39.5);
        if (far < 24) {
          c.px(x, y, tones[far + (threshold(x, y) - .5) * 5 < 17 ? 2 : 1]);
        } else if (far < 27 || far < 36 && threshold(x, y) < (36 - far) / 17) {
          c.px(x, y, tones[0]);
        }
      }
    }
    this.all.put("sun-" + this.frame, c.image());
  }

  private void moon() {
    Canvas c = new Canvas(80, 80);
    int[] tones = ramp("6c74b8 98a0d8 c0c8f0 e0e6fd ffffff");
    for (int y = 0; y < c.height; y++) {
      for (int x = 0; x < c.width; x++) {
        double far = Math.hypot(x - 39.5, y - 39.5);
        if (far < 28) {
          double light = 3.7 - Math.hypot(x - 46, y - 32) * .055 + (Noise.line(x / 5.0 + 3) + Noise.line(y / 4.0 + 40) - 1) * .9;
          for (int[] crater : new int[][] {{28, 30, 6}, {48, 46, 8}, {52, 26, 4}, {30, 52, 4}, {40, 36, 3}, {24, 42, 3}, {42, 58, 3}}) {
            double inside = Math.hypot(x - crater[0], y - crater[1]) / crater[2];
            light += inside < .8 ? -1.2 + (x - crater[0] - y + crater[1]) * -.06 : inside < 1.15 ? (x - crater[0] - y + crater[1] < 0 ? .9 : -.3) : 0;
          }
          c.px(x, y, tone(tones, light + (threshold(x, y) - .5) * .7));
        } else if (far < 40 && threshold(x, y) < (40 - far) / 30) {
          c.px(x, y, rgb("4c54a4"));
        }
      }
    }
    this.all.put("sun-" + this.frame, c.image());
  }

  // --- land ---

  private static Canvas canvas() {
    return new Canvas(WIDTH + EDGE * 2, HEIGHT);
  }

  private static Line waves(int middle, int high, int times, double shift, int highToo, int timesToo) {
    return x -> {
      double part = (double) x / WIDTH * Math.TAU;
      return (int) Math.round(middle + Math.sin(part * times + shift) * high + Math.sin(part * timesToo + shift * 3) * highToo);
    };
  }

  /** Soft line through some points. After the last one it goes back to the first one. */
  private static Line path(int[][] points) {
    return x -> {
      int i = points.length - 1;
      while (i > 0 && points[i][0] > x) {
        i--;
      }
      int[] from = points[i];
      int[] to = points[(i + 1) % points.length];
      double part = (double) (x - from[0]) / ((to[0] > from[0] ? to[0] : to[0] + WIDTH) - from[0]);
      double soft = (1 - Math.cos(part * Math.PI)) / 2;
      return (int) Math.round(from[1] + (to[1] - from[1]) * soft + Math.sin((double) x / WIDTH * Math.TAU * 13) * 1.5);
    };
  }

  /** Fills everything below a line with a meadow or with snow. Light and shadow lie in soft patches on the slope. */
  private void hill(Canvas c, Line line, int[] tones, double pale, boolean grass) {
    int last = tones.length - 1;
    for (int x = 0; x < WIDTH; x++) {
      int top = line.at(x);
      int slope = line.at((x + 12) % WIDTH) - line.at((x + WIDTH - 12) % WIDTH);
      for (int y = top; y < HEIGHT; y++) {
        int depth = y - top;
        double light = last - .4 - depth * .045 - slope * .05 + (this.noise.at(x, y, 48, 14) - .5) * 2.6 + (this.noise.at(x, y, 12, 4) - .5) * 1.1;
        if (grass) {
          light += (this.noise.at(x, y, 2, 5) - .5) * 1.3;
        }
        light = depth == 0 ? last + .5 : depth < 3 ? Math.max(light, last - .6) : light;
        c.px(EDGE + x, y, mix(tone(tones, light + threshold(x, y) - .5), tones[last], pale));
      }
    }
    if (grass) {
      this.tufts(c, line, tones, pale);
    }
  }

  /** Single blades on the edge of a meadow, and small tufts all over it. */
  private void tufts(Canvas c, Line line, int[] tones, double pale) {
    int last = tones.length - 1;
    for (int x = 0; x < WIDTH; x += this.random.between(2, 6)) {
      int high = this.random.between(2, 6);
      for (int row = 0; row < high; row++) {
        c.px(EDGE + x + (row > 2 ? this.random.below(2) : 0), line.at(x) - row, mix(tones[Math.max(0, last - 2 + row * 2 / high)], tones[last], pale));
      }
    }
    for (int i = 0; i < 520; i++) {
      int x = this.random.below(WIDTH);
      int y = line.at(x) + 8 + this.random.below(110);
      int tone = this.random.below(2);
      for (int blade = -1; blade < 2; blade++) {
        int high = blade == 0 ? 5 : 3;
        for (int row = 0; row < high; row++) {
          c.px(EDGE + x + blade * (row > 1 ? 2 : 1), y - row, mix(tones[Math.min(last, row == 0 ? tone : row + tone + 1)], tones[last], pale));
        }
      }
    }
  }

  /** Mountains side by side, each with a ridge between its bright and its dark side. */
  private void range(Canvas c, int[][] peaks, int[] rock, int[] snow, int snowDepth, int haze, double pale) {
    for (int[] peak : peaks) {
      double wild = this.random.next() * 100;
      double slope = (double) (HEIGHT - peak[1]) / peak[2];
      for (int dx = -peak[2]; dx <= peak[2]; dx++) {
        int far = Math.abs(dx);
        double rough = (Noise.line(wild + dx / 17.0) - .5) * 20 + (Noise.line(wild + 50 + dx / 5.0) - .5) * 7 + (Noise.line(wild + 80 + dx / 1.7) - .5) * 2.4;
        int top = (int) Math.round(peak[1] + far * slope * (1.14 - .14 * far / peak[2]) + rough * Math.min(1, far / 20.0));
        for (int y = top; y < HEIGHT; y++) {
          int down = y - peak[1];
          double ridge = (Noise.line(wild + 20 + down / 19.0) - .5) * 34 * Math.min(1, down / 44.0) + (Noise.line(wild + 33 + down / 5.0) - .5) * 6;
          boolean bright = dx > ridge;
          int way = bright ? -down : down;
          // Smaller ridges run down on both sides.
          double streak = Noise.line(wild + (dx + way * .52) / 10.0) * .5 + Noise.line(wild + 9 + (dx + way * .3) / 4.0) * .28 + Noise.line(wild + 60 + down / 7.0 + dx / 11.0) * .22;
          double light = bright ? 2.2 + streak * 2.8 : -.3 + streak * 2.8;
          int color = tone(rock, light - (y - top < 2 && bright ? -.8 : 0) + (threshold(x4(peak[0] + dx), y) - .5) * .5);
          if (snow != null && down < snowDepth + (Noise.line(wild + 70 + dx / 6.0) - .5) * snowDepth * .8 + (Noise.line(wild + 90 + dx / 2.0) - .5) * 10 - (streak > .6 ? snowDepth * .3 : 0)) {
            color = tone(snow, bright ? 1.4 + streak * 3.2 : -.3 + streak * 2.6);
          }
          double mist = pale + Math.max(0, Math.min(1, (y - 116) / 160.0)) * (1 - pale) * .85;
          c.px(EDGE + peak[0] + dx, y, mix(color, haze, Math.floor(mist * 12 + threshold(x4(peak[0] + dx), y)) / 12));
        }
      }
    }
  }

  private static int x4(int x) {
    return Math.floorMod(x, 4);
  }

  /** River or path that winds down a hill and gets wider on its way. */
  private void stream(Canvas c, Line line, int x, int wide, int[] tones, int[] shore) {
    int top = line.at(x) + 1;
    double wild = this.random.next() * 50;
    for (int y = top; y < HEIGHT; y++) {
      double part = (double) (y - top) / (HEIGHT - top);
      double near = Math.sqrt(part);
      double middle = x + Math.sin(near * 9.5 + .3) * (8 + near * 62);
      double half = 2 + part * wide * .5 + (Noise.line(wild + y / 5.0) - .5) * 3;
      for (int dx = (int) -half - 2; dx <= half + 2; dx++) {
        int xx = (int) Math.round(middle) + dx;
        boolean edge = Math.abs(dx) > half - .5;
        double wave = this.noise.at(xx, y, 16, 2) * .65 + this.noise.at(xx, y, 5, 1) * .35;
        int color = edge ? shore[dx < 0 ? 0 : 1] : tone(tones, wave * tones.length * 1.25 - .5 - (dx < -half + 3 ? 1 : 0));
        c.px(EDGE + xx, y, color);
      }
    }
  }

  /** Water that falls down in thin threads, with foam at its end. */
  private void fall(Canvas c, int x, int top, int width) {
    int[] water = ramp("5c9ccc 8cc4e4 bce4f4 e8f8fc ffffff");
    for (int y = top; y < HEIGHT; y++) {
      int grow = width + (y - top) / 26;
      for (int dx = 0; dx < grow; dx++) {
        double thread = Noise.line(dx * 1.3 + x) * .7 + Noise.line(dx * .8 + (y - top) / 7.0) * .5;
        c.px(x + dx - (y - top) / 52, y, tone(water, thread * 5 - (dx == 0 ? 1 : 0) + (y - top < 2 ? 1 : 0)));
      }
    }
  }

  /** Water over the whole width, with waves that shine. */
  private void water(Canvas c, int top, int[] tones) {
    for (int x = 0; x < WIDTH; x++) {
      for (int y = top; y < HEIGHT; y++) {
        double wave = this.noise.at(x, y, 40, 3) * .5 + this.noise.at(x, y, 12, 2) * .3 + this.noise.at(x, y, 4, 1) * .2;
        double light = (wave - .5) * 9 + 3 - (y - top) * .012;
        c.px(EDGE + x, y, y == top ? tones[tones.length - 1] : tone(tones, light));
      }
    }
  }

  /** Flat land in the water, with a sandy edge and foam. */
  private void shore(Canvas c, int x, int y, int half, int[] tones) {
    for (int dx = -half; dx <= half; dx++) {
      double round = Math.sqrt(1 - Math.pow((double) dx / (half + 1), 2));
      int top = y - (int) Math.round(9 * round);
      int end = y + (int) Math.round(12 * round + this.noise.at(x + dx, 0, 8, 1) * 3);
      for (int yy = top; yy < end; yy++) {
        double light = tones.length - 1.2 - (yy - top) * .16 + (this.noise.at(x + dx, yy, 24, 6) - .5) * 2 + (this.noise.at(x + dx, yy, 2, 4) - .5) * 1.2;
        c.px(EDGE + x + dx, yy, yy == top ? tones[tones.length - 1] : tone(tones, light));
      }
      c.rect(EDGE + x + dx, end, 1, 2, rgb("c8a888"));
      c.rect(EDGE + x + dx, end + 2, 1, 1, rgb("8c6c64"));
      c.rect(EDGE + x + dx, end + 3, 1, 1, rgb("fff4fa"));
    }
  }

  private void lilies(Canvas c, int[] places, int top) {
    for (int x : places) {
      for (int i = 0; i < 4; i++) {
        int px = EDGE + x + this.random.between(-22, 22);
        int py = top + this.random.below(22);
        c.notched(px, py, 9, 4, 1, rgb("4c8450"));
        c.rect(px + 2, py, 5, 1, rgb("88bc6c"));
        c.rect(px + 5, py + 2, 3, 1, rgb("6ca05c"));
        if (i % 2 == 0) {
          c.stamp(Sprites.SAKURA_SMALL, key("pPwy", "f08cac fcb8cc fff4f8 ffc850"), px + 2, py - 3);
        }
      }
    }
  }

  // --- things on the land ---

  private void forest(Canvas c, Line line, int count, int low, int high, int[] tones, int[] snow) {
    for (int i = 0; i < count; i++) {
      int x = i * WIDTH / count + this.random.below(WIDTH / count);
      Scenery.fir(c, this.random, EDGE + x, line.at(x) + 3, this.random.between(low, high), tones, snow);
    }
  }

  private void firs(Canvas c, Line line, int[][] places, int[] tones, int[] snow) {
    for (int[] at : places) {
      Scenery.fir(c, this.random, EDGE + at[0], line.at(at[0]) + 4, at[1], tones, snow);
    }
  }

  /** Grass around the lower edge of a rock, and a soft shadow, so it grows out of the meadow. */
  private void nestle(Canvas c, int x, int ground, int half, int[] tones) {
    for (int dx = -half - 5; dx <= half + 5; dx++) {
      double side = (double) dx / half;
      int base = ground + 4 - (int) Math.round(Math.min(1.4, Math.pow(side, 4)) * 6);
      for (int row = 0; row < 3; row++) {
        if (threshold(x + dx, row) > row * .3) {
          c.px(x + dx, base + row, tones[row == 0 ? 0 : 1]);
        }
      }
      int high = this.random.between(1, 7);
      for (int row = 0; row < high; row++) {
        c.px(x + dx + (row > 3 ? this.random.below(2) : 0), base - row, tones[Math.min(tones.length - 1, 1 + row * 4 / 6)]);
      }
    }
  }

  private void bushes(Canvas c, Line line, int[] places, int size, int[] leaves) {
    for (int x : places) {
      Scenery.bush(c, this.random, EDGE + x, line.at(x) + 6, size + this.random.below(5), leaves);
    }
  }

  /** Ears of wheat side by side, in rows that lie on the slope. */
  private void wheat(Canvas c, Line line, int from, int to, int[] tones) {
    for (int row = 0; row < 5; row++) {
      for (int x = from; x < to; x += 3) {
        double edge = Math.min(1, Math.min(x - from, to - x) / 26.0 + (to - from == WIDTH ? 1 : 0));
        if (row * .2 > edge) {
          continue;
        }
        int y = line.at(Math.floorMod(x, WIDTH)) + row * 6 + this.random.below(3);
        int lean = this.random.below(2);
        c.rect(EDGE + x, y - 4, 1, 6, tones[row % 2]);
        c.rect(EDGE + x + lean, y - 8, 1, 4, tones[3 + this.random.below(2)]);
        c.px(EDGE + x + lean + 1, y - 7, tones[2]);
        c.px(EDGE + x + lean, y - 9, tones[5]);
      }
    }
  }

  /** Clouds below the islands. They cover everything under them. */
  private void cloudSea(Canvas c, int top, int size, int[] tones) {
    for (int row = 0; row < 3; row++) {
      List<double[]> balls = new ArrayList<>();
      int count = WIDTH / size * 2;
      for (int i = 0; i < count; i++) {
        double x = EDGE + (double) i * WIDTH / count + this.random.below(size / 2);
        double y = top + row * size * .62 + Math.sin(i * Math.TAU * 3 / count + row * 2) * size * .28 + this.random.below(size / 3);
        double r = size * (.42 + this.random.next() * .5);
        balls.add(new double[] {x, y, r});
        // The same ball on the other side, so the clouds go on without a break.
        balls.add(new double[] {x < EDGE + WIDTH / 2.0 ? x + WIDTH : x - WIDTH, y, r});
      }
      int[] shaded = tones.clone();
      for (int i = 0; i < shaded.length; i++) {
        shaded[i] = mix(tones[i], tones[0], row * .22);
      }
      Canvas layer = new Canvas(c.width, c.height);
      balls.sort(Comparator.comparingDouble(ball -> ball[1]));
      Scenery.billows(layer, balls, shaded);
      for (int y = top + (int) (row * size * .62) + size / 4; y < HEIGHT; y++) {
        for (int x = 0; x < layer.width; x++) {
          if (!layer.filled(x, y)) {
            layer.px(x, y, shaded[0]);
          }
        }
      }
      // What lies over the edge would come back on the other side.
      for (int y = 0; y < HEIGHT; y++) {
        for (int x = 0; x < EDGE; x++) {
          layer.clear(x, y);
          layer.clear(EDGE + WIDTH + x, y);
        }
      }
      c.over(layer);
    }
  }

  private void flowers(Canvas c, Line line, int count, String petals, String middle) {
    int[] tones = ramp(petals);
    for (int i = 0; i < count; i++) {
      int x = this.random.below(WIDTH);
      int y = line.at(x) + 8 + this.random.below(60);
      int petal = tones[this.random.below(tones.length)];
      c.rect(EDGE + x + 1, y + 2, 1, 4, rgb("3c6c24"));
      if (i % 3 == 0) {
        c.rect(EDGE + x, y - 1, 3, 1, petal);
        c.rect(EDGE + x - 1, y, 5, 2, petal);
        c.rect(EDGE + x, y + 2, 3, 1, mix(petal, rgb("604860"), .25));
        c.rect(EDGE + x + 1, y, 1, 2, rgb(middle));
      } else {
        c.rect(EDGE + x, y, 3, 1, petal);
        c.rect(EDGE + x + 1, y - 1, 1, 3, petal);
        c.px(EDGE + x + 1, y, rgb(middle));
      }
    }
  }
}
