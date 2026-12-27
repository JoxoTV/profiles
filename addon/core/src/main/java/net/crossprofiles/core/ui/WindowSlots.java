package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;

/** Places of the windows that open on top of the card, in the coordinates of {@link GuiSlots}. */
public final class WindowSlots {

  /** Opens the settings of the card. It sits at the right end of the name plate. */
  private static final float[] GEAR = plateButton(268);
  private static final float[] VISITOR_GEAR = plateButton(342);
  /** Opens the list of friends. */
  public static final float[] FRIENDS_BUTTON = plateButton(250);
  /** Your own wishes and the field for codes. */
  public static final float[] WISHES_BUTTON = plateButton(232);
  public static final float[] CODE_BUTTON = plateButton(214);
  /** Opens the best players. */
  public static final float[] TOP_BUTTON = plateButton(196);
  /** On other profiles: reports the player or blocks them. */
  public static final float[] PROTECT_BUTTON = plateButton(306);
  public static final float[] FRIENDS = {62, 52, 314, 150};
  public static final int FRIENDS_PER_PAGE = 16;
  private static final float[][] FRIEND_ROWS = GuiSlots.each(FRIENDS_PER_PAGE, i -> new float[] {68 + i % 2 * 152, 73 + i / 2 * 16, 150, 15});
  public static final float[] FRIENDS_PREV = {316, 56, 14, 13};
  public static final float[] FRIENDS_PAGE = {330, 56, 26, 13};
  public static final float[] FRIENDS_NEXT = {356, 56, 14, 13};

  private static final float[] SETTINGS = {121, 52, 168, 160};
  private static final float[] VISITOR_SETTINGS = {195, 52, 168, 92};
  /**
   * Rows with a value: language, animations, sounds, size, and only on your own profile your birthday, the connection, and who
   * may write comments.
   */
  private static final int SETTING_ROWS = 7;
  private static final int VISITOR_SETTING_ROWS = 4;
  /** Below them are the buttons that save a picture and delete your data. */
  private static final float[][] SETTING_BUTTONS = settingButtons(SETTINGS, SETTING_ROWS, SETTING_ROWS + 2);
  private static final float[][] VISITOR_SETTING_BUTTONS = settingButtons(VISITOR_SETTINGS, VISITOR_SETTING_ROWS, VISITOR_SETTING_ROWS + 1);
  public static final float[] DELETE = {99, 92, 240, 80};
  public static final float[] DELETE_YES = {107, 148, 110, 16};
  public static final float[] DELETE_NO = {221, 148, 110, 16};

  /** Dot and text below the head. */
  public static final float[] STATUS = {49, 118, 64, 8};
  /** It touches the dot, or it would close while the mouse moves over. */
  public static final float[] STATUS_MENU = {49, 126, 134, 63};
  public static final float[] STATUS_FIELD = {53, 169, 98, 16};
  public static final float[] STATUS_SAVE = {154, 169, 25, 16};
  private static final float[][] STATUS_ROWS = GuiSlots.each(Presence.OFFLINE.ordinal(), i -> new float[] {51, 129 + i * 13, 130, 13});

  private static final float[][] LINKS = GuiSlots.each(Platform.VISIBLE, i -> new float[] {128 + i * 13, 135, 11, 11});
  public static final float[] LINKS_LEFT = {121, 136, 6, 9};
  public static final float[] LINKS_RIGHT = {180, 136, 6, 9};
  /** The icons with their arrows, where the mouse wheel moves them. */
  public static final float[] LINKS_AREA = {121, 134, 65, 13};
  /** Opens the list of all platforms. */
  public static final float[] LINKS_MORE = {189, 135, 11, 11};
  private static final int LINK_ROWS = (Platform.values().length + 1) / 2;
  public static final float[] LINK_LIST = {62, 48, 314, 38 + LINK_ROWS * 19};
  public static final float[] LINKS_DONE = {LINK_LIST[0] + LINK_LIST[2] - 60, LINK_LIST[1] + 6, 52, 14};
  /** Two columns, first down and then to the right. */
  private static final float[][] LINK_CELLS = GuiSlots.each(Platform.values().length, i -> new float[] {
      LINK_LIST[0] + 7 + i / LINK_ROWS * 151, LINK_LIST[1] + 33 + i % LINK_ROWS * 19, 149, 17
  });
  public static final float[] LINK = {113, 84, 184, 50};
  public static final float[] LINK_FIELD = {119, 108, 116, 18};
  public static final float[] LINK_SAVE = {239, 108, 52, 18};
  /** The window for a platform has another line: whether others see the name. */
  public static final float[] LINK_NAME = {113, 84, 184, 69};
  public static final float[] LINK_SHOWN = {119, 131, 172, 15};

  public static final float[] REWARDS = {137, 52, 252, 101};
  /** The daily reward and the tasks below it. */
  private static final float[][] REWARD_BUTTONS = GuiSlots.each(DailyTask.PER_DAY + 1, i -> new float[] {
      REWARDS[0] + REWARDS[2] - 74, REWARDS[1] + 19 + i * 20, 68, 15
  });

  /** Opens the presents on the profile of another player, next to the gear. */
  public static final float[] GIVE = plateButton(324);
  public static final float[] PRESENTS = {58, 46, 322, 178};
  public static final int PRESENTS_PER_PAGE = 8;
  private static final float[][] PRESENT_CARDS = GuiSlots.each(PRESENTS_PER_PAGE, i -> new float[] {62.5F + i % 4 * 79, 67 + i / 4 * 77, 76, 74});
  private static final float[][] PRESENT_BUTTONS = GuiSlots.each(PRESENTS_PER_PAGE, i -> new float[] {PRESENT_CARDS[i][0] + 3, PRESENT_CARDS[i][1] + 57, 70, 14});
  public static final float[] PRESENTS_PREV = {320, 50, 14, 13};
  public static final float[] PRESENTS_PAGE = {334, 50, 26, 13};
  public static final float[] PRESENTS_NEXT = {360, 50, 14, 13};
  /** A present from another player. */
  public static final float[] UNPACK = {103, 62, 232, 118};
  public static final float[] UNPACK_CLOSE = {169, 158, 100, 16};

  /** Congratulations with a cake. */
  public static final float[] BIRTHDAY = {103, 62, 232, 114};
  public static final float[] BIRTHDAY_CLOSE = {169, 154, 100, 16};

  /** The question about the server. */
  public static final float[] CONNECT = {89, 62, 260, 128};
  /** Opens the page that explains what the server stores. */
  public static final float[] CONNECT_MORE = {97, 148, 244, 13};
  public static final float[] CONNECT_NO = {97, 167, 120, 16};
  public static final float[] CONNECT_YES = {221, 167, 120, 16};

  /** One line for the answer to a comment. */
  public static final float[] REPLY = {59, 94, 320, 50};
  public static final float[] REPLY_FIELD = {65, 118, 244, 18};
  public static final float[] REPLY_SAVE = {313, 118, 60, 18};

  public static final float[] PROTECT = {129, 82, 180, 72};
  public static final float[] PROTECT_REPORT = {137, 104, 164, 18};
  public static final float[] PROTECT_BLOCK = {137, 128, 164, 18};

  public static final int REASONS = 4;
  public static final float[] REPORT = {99, 78, 240, 94};
  public static final float[] REPORT_CANCEL = {107, 149, 224, 16};
  private static final float[][] REPORT_REASONS = GuiSlots.each(REASONS, i -> new float[] {107 + i % 2 * 114, 100 + i / 2 * 23, 110, 19});

  /** The best players in three lists. */
  public static final float[] TOP = {62, 50, 314, 164};
  public static final int TOP_LISTS = 3;
  public static final int TOP_PLACES = 10;
  private static final float[][] TOP_TABS = GuiSlots.each(TOP_LISTS, i -> new float[] {190 + i * 61, 54, 58, 14});
  private static final float[][] TOP_ROWS = GuiSlots.each(TOP_PLACES, i -> new float[] {68 + i / 5 * 152, 74 + i % 5 * 23, 150, 21});
  public static final float[] TOP_OWN = {62, 194, 314, 14};

  public static final float[] NEWS = {62, 58, 314, 146};
  public static final float[] NEWS_CLOSE = {169, 182, 100, 16};

  /** Steps of the introduction: where its text stands, and what it explains. */
  public static final int STEPS = 3;
  private static final float[][] INTRO = {{113, 152, 212, 76}, {177, 54, 212, 76}, {113, 74, 212, 76}};
  private static final float[][] EXPLAINED = {GuiSlots.BIO, GuiSlots.COIN, {
      GuiSlots.FRAMES_TAB[0], GuiSlots.FRAMES_TAB[1], GuiSlots.DECO_TAB[0] + GuiSlots.DECO_TAB[2] - GuiSlots.FRAMES_TAB[0], GuiSlots.FRAMES_TAB[3]
  }};
  private static final float[][] INTRO_NEXT = GuiSlots.each(STEPS, i -> new float[] {INTRO[i][0] + INTRO[i][2] - 76, INTRO[i][1] + INTRO[i][3] - 21, 70, 15});

  private WindowSlots() {
  }

  /** Button in the middle of the name plate. The plate has 15 pixels, so the button stands on a third of one. */
  private static float[] plateButton(float x) {
    return new float[] {x, 32 + 2.0F / 3.0F, 16, 14};
  }

  public static float[] gear(boolean ownProfile) {
    return ownProfile ? GEAR : VISITOR_GEAR;
  }

  public static float[] settings(boolean ownProfile) {
    return ownProfile ? SETTINGS : VISITOR_SETTINGS;
  }

  /** Button at the right end of a row. */
  public static float[] settingButton(boolean ownProfile, int row) {
    return (ownProfile ? SETTING_BUTTONS : VISITOR_SETTING_BUTTONS)[row];
  }

  public static float[] pictureButton(boolean ownProfile) {
    return settingButton(ownProfile, ownProfile ? SETTING_ROWS : VISITOR_SETTING_ROWS);
  }

  /** Only on your own profile. */
  public static float[] deleteDataButton() {
    return settingButton(true, SETTING_ROWS + 1);
  }

  /** Everything that somebody can choose. Nobody can say that they are offline. */
  public static float[] statusRow(Presence presence) {
    return STATUS_ROWS[presence.ordinal()];
  }

  /** Place for the icon of a platform at the bottom of the bio. */
  public static float[] link(int place) {
    return LINKS[place];
  }

  /** The line of a platform in the list. */
  public static float[] linkCell(Platform platform) {
    return LINK_CELLS[platform.ordinal()];
  }

  /** The box in front of it, which decides whether others see it. */
  public static float[] linkBox(Platform platform) {
    float[] cell = linkCell(platform);
    return new float[] {cell[0], cell[1], 17, cell[3]};
  }

  public static float[] reportReason(int reason) {
    return REPORT_REASONS[reason];
  }

  public static float[] topTab(int list) {
    return TOP_TABS[list];
  }

  public static float[] topRow(int place) {
    return TOP_ROWS[place];
  }

  public static float[] friendRow(int indexOnPage) {
    return FRIEND_ROWS[indexOnPage];
  }

  public static float[] presentCard(int indexOnPage) {
    return PRESENT_CARDS[indexOnPage];
  }

  public static float[] presentButton(int indexOnPage) {
    return PRESENT_BUTTONS[indexOnPage];
  }

  /** Heart in the upper right corner of a card in the shop. */
  public static float[] wish(float[] card) {
    return new float[] {card[0] + card[2] - 12, card[1] + 1, 11, 11};
  }

  public static float[] rewardButton(int row) {
    return REWARD_BUTTONS[row];
  }

  public static float[] intro(int step) {
    return INTRO[step];
  }

  /** The part of the card that a step explains. */
  public static float[] explained(int step) {
    return EXPLAINED[step];
  }

  public static float[] introNext(int step) {
    return INTRO_NEXT[step];
  }

  /** Buttons after the rows with values are as wide as the panel. */
  private static float[][] settingButtons(float[] panel, int values, int rows) {
    return GuiSlots.each(rows, i -> i >= values
        ? new float[] {panel[0] + 6.0F, panel[1] + 6.0F + i * 17.0F, panel[2] - 12.0F, 14.0F}
        : new float[] {panel[0] + panel[2] - 60.0F, panel[1] + 5.0F + i * 17.0F, 54.0F, 14.0F});
  }
}
