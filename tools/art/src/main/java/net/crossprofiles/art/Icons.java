package net.crossprofiles.art;

import static net.crossprofiles.art.Palette.key;

import java.util.HashMap;
import java.util.Map;

/** Small icons on the stat plates and the buttons. */
final class Icons {

  private static final String FLAME = """
      ......k.......
      .....krk......
      .....krrk.....
      ....krrrkk....
      ...krrorrkk...
      ..krrooorrrk..
      .krrooyoorrk..
      .kroooyyoorrk.
      krroyyyyyoork.
      kroyyYYyyyork.
      kroyYYYYYyork.
      krooyYWWYyork.
      .krooYWWYork..
      ..krrooooRk...
      ...kkkkkkk....
      """;

  private static final String LOCK = """
      ..kkkk..
      .ksssSk.
      .kSkksk.
      kkkkkkkk
      kyYYYYyk
      kyYkkYyk
      kyyokyyk
      kddddddk
      kkkkkkkk
      """;

  private static final String COIN = """
      ..kkkkkkkk..
      .kWWYYYYYyk.
      kWYyooooyYyk
      kYyWWYYYYyyk
      kddyyyyyyddk
      .kkkkkkkkkk.
      """;

  /** Coin next to a price. */
  private static final String SMALL_COIN = """
      ..kkkk..
      .kWYYyk.
      kWYooYyk
      kYYooyyk
      kYYooyyk
      kYyooydk
      .kyyddk.
      ..kkkk..
      """;

  /** Shows that there are more badges on this side. */
  private static final String ARROW = """
      ..w
      .ww
      www
      .ww
      ..w
      """;

  private static final String STAR = """
      .......k.......
      ......kwk......
      ......kwk......
      .....kwlbk.....
      .....kwlbk.....
      kkkkkkwlbkkkkkk
      kwwwwwllbbbbbdk
      .kllllllbbbbdk.
      ..kkllllbbbkk..
      ...kllllbbbk...
      ...klllbbbdk...
      ..kllbbkbbbdk..
      ..klbkk.kkbdk..
      .kbdk.....kbdk.
      .kkk.......kkk.
      """;

  private static final String PENCIL = """
      .....kk.
      ....kPpk
      ...kMPpk
      ..kYyMk.
      .kYyok..
      kWyok...
      klWk....
      kkk.....
      """;

  /** Keeps a comment at the top. */
  private static final String PIN = """
      ..kkkk..
      .kWrrdk.
      ..kWdk..
      ..krdk..
      .kWrrdk.
      kWrrrrdk
      kkksskkk
      ...kk...
      """;

  private static final String CLOCK = """
      ..kkkk..
      .kwwwwk.
      kwwkwwsk
      kwwkwwsk
      kwwkkksk
      kwwwwwsk
      .kssssk.
      ..kkkk..
      """;

  private static final String SMALL_STAR = """
      ...kk...
      ..kwlk..
      kkkwlkkk
      kwwllbbk
      .kllbbk.
      .klbbdk.
      klbkkbdk
      kkk..kkk
      """;

  private static final String PLUS = """
      ..kkkk..
      ..kGgk..
      kkkGgkkk
      kGGGgggk
      kggggddk
      kkkgdkkk
      ..kgdk..
      ..kkkk..
      """;

  /** Opens the settings. */
  private static final String GEAR = """
      ..kWWk..
      kkWggWkk
      kWggggsk
      WggkkgsW
      Wgskkgsg
      kgggssdk
      kkgssgkk
      ..kddk..
      """;

  /** Opens the list of friends. */
  private static final String FRIENDS = """
      .kk..kk.
      kBBkkOOk
      kbBkkoOk
      .kkkkkk.
      kBBBOOOk
      kbBBoOOk
      kbbBooOk
      kkkkkkkk
      """;

  private static final String DISCORD = """
      .bb...bb.
      bBBbbbBBb
      bBBBBBBBb
      bBWWBWWBb
      bBWWBWWBb
      bBBBBBBBb
      bBBWWWBBb
      bBB...BBb
      .b.....b.
      """;

  private static final String YOUTUBE = """
      .........
      .rrrrrrr.
      rRRRRRRRr
      rRRWRRRRr
      rRRWWWRRr
      rRRWRRRRr
      rRRRRRRRr
      .rrrrrrr.
      .........
      """;

  private static final String TWITCH = """
      .pppppppp
      pPPPPPPPp
      pPWPWPWPp
      pPWPWPWPp
      pPPPPPPPp
      pPPPPPPp.
      ppPPppp..
      .pPp.....
      .pp......
      """;

  private static final String TIKTOK = """
      kkkkkkkkk
      kkkkcWkkk
      kkkkcWrkk
      kkkkcWWWk
      kkcWcWrrk
      kcWkcWrkk
      kcWrcWrkk
      kkWWWrkkk
      kkkkkkkkk
      """;

  private Icons() {
  }

  static Map<String, Canvas> all() {
    Map<String, Canvas> icons = new HashMap<>(Map.of(
        "icon_friends", Canvas.of(FRIENDS, key("kbBoO", "101428 3c70e0 a4ccff e07c28 ffd0a0")),
        "icon_gear", Canvas.of(GEAR, key("kWgsd", "22242c f4f6fc c4cad8 9298aa 6c7284")),
        "icon_pin", Canvas.of(PIN, key("kWrds", "3a0c10 ff9c94 e0483c a42a2c b8bcc8")),
        "icon_sort_newest", Canvas.of(CLOCK, key("kws", "2a1c30 f4f6fc b4bace")),
        "icon_sort_best", Canvas.of(SMALL_STAR, key("kwlbd", "5a2e0a fffbd8 ffe678 ffc632 e2901c")),
        "icon_sort_positive", Canvas.of(PLUS, key("kGgd", "0c2a10 b8f49c 62c850 2e8a34"))
    ));
    icons.putAll(Map.of(
        "icon_discord", Canvas.of(DISCORD, key("bBW", "3c46b8 5865f2 ffffff")),
        "icon_youtube", Canvas.of(YOUTUBE, key("rRW", "a81414 f03030 ffffff")),
        "icon_twitch", Canvas.of(TWITCH, key("pPW", "5c2ca8 9450f4 ffffff")),
        "icon_tiktok", Canvas.of(TIKTOK, key("kcWr", "141418 2cf0ec ffffff f8285c"))
    ));
    icons.putAll(Map.of(
        "icon_streak", Canvas.of(FLAME, key("krRoyYW", "3c0c08 d03c18 a82810 f47820 ffa830 ffdc60 fffce0")),
        "icon_lock", Canvas.of(LOCK, key("ksSyYod", "2a1408 9aa0ac dce0e8 d88820 ffc848 a85c10 a86014")),
        "icon_coins", coinStack(),
        "icon_coin", Canvas.of(SMALL_COIN, key("kWYyod", "4a2408 fff8c0 ffd848 f0a828 b86c14 b86c14")),
        "icon_more_left", arrow(false),
        "icon_more_right", arrow(true),
        "icon_rep", Canvas.of(STAR, key("kwlbd", "5a2e0a fffbd8 ffe678 ffc632 e2901c")),
        "icon_edit", Canvas.of(PENCIL, key("kPpMmYyoWl", "2a1408 ffb8c2 e0647e f2f5fa a4adbc ffe58a ffbe34 d67f1a f6d7a4 3a3040"))
    ));
    return icons;
  }

  private static Canvas arrow(boolean right) {
    Canvas c = new Canvas(3, 5);
    c.stamp(ARROW, key("w", "ffffff"), 0, 0, right);
    return c;
  }

  /** Four loosely stacked coins. */
  private static Canvas coinStack() {
    Canvas c = new Canvas(16, 16);
    int[] shifts = {2, 0, 3, 1};
    for (int i = 0; i < shifts.length; i++) {
      c.stamp(COIN, key("kWYyod", "4a2408 fff8c0 ffd848 f0a828 b86c14 b86c14"), shifts[i], 10 - i * 3);
    }
    return c;
  }
}
