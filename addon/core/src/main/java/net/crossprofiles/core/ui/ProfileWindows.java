package net.crossprofiles.core.ui;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.crossprofiles.core.shared.Audience;
import net.crossprofiles.core.shared.Birthday;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.Gift;
import net.crossprofiles.core.shared.ProfileModels.Place;
import net.crossprofiles.core.shared.ProfileModels.Ranking;

/** Draws the windows that open on top of the card, and the menu for the status. Like the view, it never changes state. */
final class ProfileWindows {

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  private static final int SHADE = 0xB0000000;
  private static final int NEWS_LINES = 8;
  /** Short forms for the server and parts of the names in the translations. */
  static final String[] REASONS = {"insult", "spam", "unfit", "other"};
  private static final String[] TOP_LISTS = {"rep", "streak", "topBadges"};
  /** Gold, silver, and bronze for the first three places. */
  private static final int[] MEDALS = {0xFFFFD040, 0xFFD4DCE8, 0xFFE09050};
  private static final int CONFETTI = 34;
  private static final float SMALLEST_TEXT = 0.6F;
  /** Height of one line with a font of the usual size. */
  private static final float LINE = 10.0F;
  private static final float PRESENT_SCALE = 0.55F;
  private static final int[][] CHECK = {{2, 5}, {3, 6}, {4, 7}, {5, 6}, {6, 5}, {7, 4}, {8, 3}};
  private static final int[] PAPER = {0xFFFF5C6C, 0xFFFFC83C, 0xFF4CB8FF, 0xFF5CE070, 0xFFFF7CC8, 0xFFB47CFF};

  private final Painter p;
  private final ProfileView.Scene scene;
  private final ProfileView.Texts texts;
  private final NumberFormat numbers;
  private final Map<String, Paragraph> wrapped = new HashMap<>();
  private ProfilePalette.Theme theme;
  /** Explains the switch under the mouse. */
  private String tip;
  private float[] tipSlot;

  ProfileWindows(Painter painter, ProfileView.Scene scene, ProfileView.Texts texts, NumberFormat numbers) {
    this.p = painter;
    this.scene = scene;
    this.texts = texts;
    this.numbers = numbers;
  }

  static int color(Presence presence) {
    return switch (presence) {
      case ONLINE -> 0xFF4CE05C;
      case AWAY -> 0xFFFFC83C;
      case BUSY -> 0xFFF04848;
      case OFFLINE -> 0xFF8C8C98;
    };
  }

  void draw(ProfilePalette.Theme current) {
    this.theme = current;
    this.p.press(this.scene.pressed);
    if (this.scene.edit.statusOpen) {
      this.statusMenu();
    }
    if (this.scene.edit.window == null) {
      return;
    }
    switch (this.scene.edit.window) {
      case SETTINGS -> this.settings();
      case FRIENDS -> this.friends();
      case REWARDS -> this.rewards();
      case LINK -> this.link();
      case LINKS -> this.links();
      case NEWS -> this.news();
      case BIRTHDAY -> this.birthday();
      case INTRO -> this.intro();
      case PRESENTS -> this.presents();
      case UNPACK -> this.unpack();
      case CONNECT -> this.connect();
      case DELETE -> this.delete();
      case REPLY -> this.reply();
      case PROTECT -> this.protect();
      case REPORT -> this.report();
      case TOP -> this.top();
    }
  }

  // --- status ---

  /** Round dot with a dark edge. */
  static void dot(Painter p, float x, float y, Presence presence) {
    p.rect(x + 1, y, 5, 7, 0xFF101014);
    p.rect(x, y + 1, 7, 5, 0xFF101014);
    p.rect(x + 2, y + 1, 3, 5, color(presence));
    p.rect(x + 1, y + 2, 5, 3, color(presence));
    p.rect(x + 2, y + 2, 1, 1, 0xC0FFFFFF);
  }

  private void statusMenu() {
    this.panel(WindowSlots.STATUS_MENU);
    Presence shown = Presence.of(this.scene.profile.status);
    for (Presence presence : Presence.values()) {
      if (presence == Presence.OFFLINE) {
        continue;
      }
      float[] row = WindowSlots.statusRow(presence);
      if (this.hovered(row) || presence == shown) {
        this.p.rect(row[0], row[1], row[2], row[3], this.hovered(row) ? this.theme.button().base() : this.theme.divider());
      }
      dot(this.p, row[0] + 5, row[1] + 3, presence);
      this.p.left(this.texts.get("profiles.status." + presence.key()), row[0] + 17, row[1], row[3], WHITE, 1.0F);
    }
    boolean typing = this.scene.edit.focused == ProfileEditState.Focus.STATUS;
    this.input(WindowSlots.STATUS_FIELD, this.scene.edit.statusDraft, typing, this.text("statusText"));
    this.button(WindowSlots.STATUS_SAVE, ProfilePalette.SUCCESS, this.text("ok"));
  }

  // --- windows ---

  /** Three parts below each other. A click on a headline folds that part out and the one before it in. */
  private void settings() {
    boolean own = this.scene.own;
    ProfileEditState edit = this.scene.edit;
    float open = this.scene.fold;
    this.panel(WindowSlots.settings(own, edit.fold, edit.folded, open));
    for (ProfileEditState.Fold line : ProfileEditState.Fold.of(own)) {
      float[] slot = WindowSlots.foldLine(own, line, edit.fold, edit.folded, open);
      boolean shown = line == edit.fold;
      this.p.rect(slot[0], slot[1], slot[2], slot[3], this.hovered(slot) ? this.theme.button().base() : shown ? this.theme.divider() : 0x28FFFFFF);
      this.arrow(slot[0] + 5, slot[1] + 4, shown);
      this.p.left(this.text("fold." + line.name().toLowerCase(Locale.ROOT)), slot[0] + 16, slot[1], slot[3], shown ? GOLD : WHITE, 1.0F);
    }
    if (open < 1.0F && edit.folded != edit.fold) {
      this.fold(edit.folded, edit.fold, 1.0F - open);
    }
    this.fold(edit.fold, edit.folded, open);
    this.drawTip();
  }

  /** The visible piece of a part that folds out or in. */
  private void fold(ProfileEditState.Fold fold, ProfileEditState.Fold other, float open) {
    boolean own = this.scene.own;
    float[] area = WindowSlots.foldArea(own, fold, other, open);
    this.p.pushClip(area[0], area[1], area[2], area[3]);
    this.p.drift(0.0F, area[1] - WindowSlots.foldArea(own, fold, fold, 1.0F)[1], 1.0F);
    this.tip = null;
    switch (fold) {
      case GENERAL -> this.general();
      case BAR -> this.barSwitches();
      case EFFECTS -> this.effects();
    }
    this.p.drift(0.0F, 0.0F, 1.0F);
    this.p.popClip();
  }

  /** Points to the right while a part is closed, and down while it is open. */
  private void arrow(float x, float y, boolean open) {
    for (int i = 0; i < 4; i++) {
      this.p.rect(x + i, open ? y + 1 + i : y + i, open ? 7 - i * 2 : 1, open ? 1 : 7 - i * 2, GOLD);
    }
  }

  /** What belongs into the bar at the top of the card. The bar changes at once. */
  private void barSwitches() {
    for (MenuItem.Group group : MenuItem.Group.values()) {
      float[] headline = WindowSlots.barGroup(group);
      this.p.left(this.texts.get("profiles.menu.group." + group.key()), headline[0], headline[1], headline[3], this.theme.mutedText(), 0.67F);
      for (MenuItem item : MenuItem.of(group)) {
        float[] slot = WindowSlots.barSwitch(item);
        boolean on = this.scene.bar.contains(item);
        boolean full = !on && this.scene.bar.size() >= MenuItem.MOST;
        boolean hovered = this.hovered(slot);
        this.p.card(slot, hovered ? GOLD : this.theme.divider(), hovered ? 0xFF24242C : 0xFF17171C);
        this.p.texture(item.icon(), slot[0] + 3, slot[1] + 3, 9, 9);
        String name = this.texts.get("profiles.menu.item." + item.key());
        this.p.left(name, slot[0] + 15, slot[1], slot[3], full ? this.theme.mutedText() : WHITE, this.p.fitText(name, slot[2] - 37, 1.0F));
        this.toggle(slot[0] + slot[2] - 20, slot[1] + 3, on, full);
        if (hovered) {
          this.tip = this.texts.get(full ? "profiles.menu.full" : "profiles.menu.info." + item.key());
          this.tipSlot = slot;
        }
      }
    }
    this.button(WindowSlots.barReset(), this.theme.button(), this.texts.get("profiles.menu.reset"));
  }

  private void toggle(float x, float y, boolean on, boolean off) {
    this.p.card(new float[] {x, y, 17, 9}, on ? 0xFF9BE07A : 0xFF5C5A68, on ? 0xFF3C8A34 : 0xFF2A2932);
    this.p.rect(x + (on ? 10 : 2), y + 2, 5, 5, off ? 0xFF5C5A68 : WHITE);
  }

  /** The own intro, and what moves on this computer. */
  private void effects() {
    boolean own = this.scene.own;
    ProfileEditState.Fold fold = ProfileEditState.Fold.EFFECTS;
    int row = 0;
    if (own) {
      this.setting(fold, row, "introOwn", this.texts.get("profiles.introStyle." + this.scene.profile.extras.intro), false);
      float[] line = WindowSlots.wideButton(true, fold, row++, 0, 1);
      if (this.hovered(line)) {
        this.tip = this.text("introInfo");
        this.tipSlot = line;
      }
      this.button(WindowSlots.wideButton(true, fold, row++, 0, 1), ProfilePalette.BUY, this.text("introPreview"));
    }
    this.setting(fold, row++, "intros", this.text(this.scene.intros ? "on" : "off"), this.scene.intros);
    this.setting(fold, row++, "depth", this.text(this.scene.depth ? "on" : "off"), this.scene.depth);
    this.setting(fold, row++, "calm", this.text(this.scene.calm ? "on" : "off"), this.scene.calm);
    this.setting(fold, row, "paw", this.text(this.scene.paw ? "on" : "off"), this.scene.paw);
  }

  /** One line about whatever the mouse points at. */
  private void drawTip() {
    if (this.tip == null) {
      return;
    }
    float width = Math.min(GuiSlots.OWN_LIST[2], this.p.textWidth(this.tip, 1.0F) + 12);
    float x = Math.max(GuiSlots.HEADER[0], Math.min(GuiSlots.CLOSE[0] + GuiSlots.CLOSE[2] - width, this.tipSlot[0] + (this.tipSlot[2] - width) / 2.0F));
    float[] card = {x, this.tipSlot[1] - 15, width, 14};
    this.p.card(card, GOLD, 0xFF14141C);
    this.p.centered(this.tip, card, WHITE, 1.0F);
  }

  private void general() {
    this.setting(0, "language", this.scene.language.isEmpty() ? this.texts.get("profiles.settings.language.entries.auto") : this.scene.language, false);
    this.setting(1, "animations", this.text(this.scene.animations ? "on" : "off"), this.scene.animations);
    this.setting(2, "sounds", this.text(this.scene.sounds ? "on" : "off"), this.scene.sounds);
    this.setting(3, "size", this.texts.get("profiles.size." + this.scene.size.key()), false);
    if (this.scene.own) {
      String birthday = Birthday.typed(this.scene.profile.birthday);
      this.setting(4, "birthday", birthday.isEmpty() ? this.text("enter") : birthday, false);
      this.setting(5, "connected", this.text(this.scene.connected ? "on" : "off"), this.scene.connected);
      this.setting(6, "commentsFrom", this.texts.get("profiles.audience." + Audience.of(this.scene.profile.commentsFrom).key()), false);
      this.button(WindowSlots.introductionButton(), this.theme.button(), this.text("introduction"));
      this.button(WindowSlots.deleteDataButton(), ProfilePalette.DANGER, this.text("deleteData"));
    }
    this.button(WindowSlots.pictureButton(this.scene.own), this.theme.button(), this.text("savePicture"));
  }

  private void setting(int row, String name, String value, boolean on) {
    this.setting(ProfileEditState.Fold.GENERAL, row, name, value, on);
  }

  private void setting(ProfileEditState.Fold fold, int row, String name, String value, boolean on) {
    float[] button = WindowSlots.settingButton(this.scene.own, fold, row);
    float left = WindowSlots.wideButton(this.scene.own, fold, row, 0, 1)[0] + 2;
    String label = this.text(name);
    this.p.left(label, left, button[1], button[3], WHITE, this.p.fitText(label, button[0] - left - 3, 1.0F));
    this.button(button, on ? ProfilePalette.SUCCESS : this.theme.button(), value);
  }

  /** Friends from LabyMod with their dots. A click opens their profile. */
  private void friends() {
    float[] window = WindowSlots.FRIENDS;
    this.shade();
    this.panel(window);
    List<FriendRow> friends = this.scene.friends;
    if (friends == null || friends.isEmpty()) {
      this.p.centered(this.text("friends"), window[0], window[1] + 7, window[2], 9, GOLD, 1.0F);
      this.p.centered(this.text(friends == null ? "friendsUnknown" : "friendsNone"), window[0] + 8, window[1] + 60, window[2] - 16, 20, WHITE, 1.0F);
      return;
    }
    this.p.left(this.text("friends") + " (" + friends.size() + ")", window[0] + 8, window[1] + 5, 11, GOLD, 1.0F);
    int start = this.scene.edit.friendPage * WindowSlots.FRIENDS_PER_PAGE;
    for (int i = 0; i < WindowSlots.FRIENDS_PER_PAGE && start + i < friends.size(); i++) {
      FriendRow friend = friends.get(start + i);
      float[] row = WindowSlots.friendRow(i);
      if (this.hovered(row)) {
        this.p.rect(row[0], row[1], row[2], row[3], this.theme.button().base());
      }
      this.p.head(friend.uuid(), friend.name(), false, row[0] + 2, row[1] + 1.5F, 12);
      dot(this.p, row[0] + 18, row[1] + 4, friend.presence());
      int color = friend.presence() == Presence.OFFLINE && !this.hovered(row) ? this.theme.mutedText() : WHITE;
      this.p.left(friend.name(), row[0] + 29, row[1], row[3], color, 1.0F);
    }
    int pages = GuiSlots.pages(friends.size(), WindowSlots.FRIENDS_PER_PAGE);
    if (pages > 1) {
      this.button(WindowSlots.FRIENDS_PREV, this.theme.button(), "<");
      this.p.centered(this.scene.edit.friendPage + 1 + "/" + pages, WindowSlots.FRIENDS_PAGE, WHITE, 1.0F);
      this.button(WindowSlots.FRIENDS_NEXT, this.theme.button(), ">");
    }
  }

  /** The daily reward and the three tasks of today. */
  private void rewards() {
    Daily daily = this.scene.profile.daily;
    float[] window = WindowSlots.REWARDS;
    this.panel(window);
    this.p.centered(this.text("rewards"), window[0], window[1] + 5, window[2], 9, GOLD, 1.0F);
    if (daily == null) {
      return;
    }
    String streak = this.texts.get("profiles.ui.daily", this.scene.profile.streak);
    this.reward(0, streak, Daily.reward(this.scene.profile.streak), daily.rewardOpen(), !daily.rewardOpen());
    List<DailyTask> tasks = daily.tasks();
    for (int i = 0; i < tasks.size(); i++) {
      DailyTask task = tasks.get(i);
      String name = this.texts.get("profiles.task." + task.key(), task.goal()) + "  " + daily.done(task) + "/" + task.goal();
      this.reward(i + 1, name, task.coins(), daily.open(task), daily.paid(task));
    }
  }

  private void reward(int row, String name, int coins, boolean open, boolean paid) {
    float[] button = WindowSlots.rewardButton(row);
    float left = WindowSlots.REWARDS[0] + 8;
    this.p.left(name, left, button[1], button[3], paid ? this.theme.mutedText() : WHITE, this.p.fitText(name, button[0] - left - 4, 1.0F));
    if (paid) {
      this.p.centered(this.text("claimed"), button, this.theme.mutedText(), 1.0F);
      return;
    }
    this.p.button(button, open ? ProfilePalette.BUY : this.theme.button(), open && this.hovered(button));
    this.p.texture("icon_coin.png", button[0] + button[2] - 14, button[1] + 3, 8, 8);
    this.p.centered("+" + coins, button[0], button[1], button[2] - 14, button[3], open ? WHITE : 0xFFB8B8C0, 1.0F);
  }

  /** Every platform with your name there. The box in front of it decides whether others see it on your card. */
  private void links() {
    this.shade();
    float[] window = WindowSlots.LINK_LIST;
    this.panel(window);
    this.p.left(this.text("links"), window[0] + 8, window[1] + 6, 11, GOLD, 1.0F);
    String info = this.text("linksInfo");
    this.p.left(info, window[0] + 8, window[1] + 18, 11, WHITE, this.p.fitText(info, window[2] - 16, 1.0F));
    for (Platform platform : Platform.values()) {
      float[] cell = WindowSlots.linkCell(platform);
      float[] box = WindowSlots.linkBox(platform);
      String name = this.scene.profile.links.get(platform.key());
      boolean overBox = this.hovered(box);
      if (this.hovered(cell) && !overBox) {
        this.p.rect(cell[0] + box[2], cell[1], cell[2] - box[2], cell[3], this.theme.button().base());
      }
      this.box(box[0] + 3, box[1] + 3, name != null && !this.scene.profile.hiddenLinks.contains(platform.key()), name != null, overBox);
      this.p.texture(name == null ? platform.grayIcon() : platform.icon(), cell[0] + 20, cell[1] + 3, 11, 11);
      String title = this.texts.get("profiles.link." + platform.key());
      String shown = name == null ? title : title + ": " + name;
      int color = name == null && !this.hovered(cell) ? this.theme.mutedText() : WHITE;
      this.p.left(shown, cell[0] + 36, cell[1], cell[3], color, this.p.fitText(shown, cell[2] - 38, 1.0F));
    }
    this.button(WindowSlots.LINKS_DONE, ProfilePalette.SUCCESS, this.text("ok"));
  }

  /** Box with room for a check mark. */
  private void box(float x, float y, boolean checked, boolean usable, boolean hovered) {
    this.p.rect(x, y, 11, 11, hovered && usable ? WHITE : usable ? this.theme.cardRim() : this.theme.divider());
    this.p.rect(x + 1, y + 1, 9, 9, checked ? 0xFF2C9C3C : 0xFF0C0C10);
    if (checked) {
      for (int[] pixel : CHECK) {
        this.p.rect(x + pixel[0], y + pixel[1], 1, 2, WHITE);
      }
    }
  }

  /** One field for your name on a platform, or for your birthday. */
  private void link() {
    Platform platform = this.scene.edit.link;
    float[] window = platform == null ? WindowSlots.LINK : WindowSlots.LINK_NAME;
    this.panel(window);
    boolean code = this.scene.edit.typingCode;
    this.p.texture(code ? "icon_gift.png" : platform == null ? "badge_birthday.png" : platform.icon(), window[0] + 8, window[1] + 8, 9, 9);
    String title = code ? this.text("codeTitle") : platform == null ? this.text("birthdayQuestion") : this.texts.get("profiles.ui.linkTitle", this.texts.get("profiles.link." + platform.key()));
    this.p.left(title, window[0] + 22, window[1] + 7, 11, WHITE, this.p.fitText(title, window[2] - 28, 1.0F));
    this.input(WindowSlots.LINK_FIELD, this.scene.edit.linkDraft, true, "");
    this.button(WindowSlots.LINK_SAVE, ProfilePalette.SUCCESS, this.text(code ? "redeem" : "save"));
    if (platform != null) {
      float[] shown = WindowSlots.LINK_SHOWN;
      this.box(shown[0], shown[1] + 2, this.scene.edit.linkShown, true, this.hovered(shown));
      String label = this.text("linkShown");
      this.p.left(label, shown[0] + 16, shown[1], shown[3], WHITE, this.p.fitText(label, shown[2] - 18, 1.0F));
    }
  }

  /** The last step of the introduction. Before the answer, the addon does not talk to the server. */
  private void connect() {
    this.shade();
    float[] window = WindowSlots.CONNECT;
    this.panel(window);
    this.p.centered(this.text("connectTitle"), window[0], window[1] + 8, window[2], 9, GOLD, 1.0F);
    this.paragraph(this.text("connectText") + (this.scene.newcomer ? "" : " " + this.text("connectCoins")), window[0] + 10, window[1] + 21, window[2] - 20,
        WindowSlots.CONNECT_MORE[1] - window[1] - 22, true);
    float[] more = WindowSlots.CONNECT_MORE;
    this.p.centered(this.text("connectMore"), more, this.hovered(more) ? WHITE : this.theme.mutedText(), 1.0F);
    this.button(WindowSlots.CONNECT_NO, this.theme.button(), this.text("connectNo"));
    this.button(WindowSlots.CONNECT_YES, ProfilePalette.SUCCESS, this.text("connectYes"));
  }

  // --- the other players ---

  private void reply() {
    this.shade();
    float[] window = WindowSlots.REPLY;
    this.panel(window);
    this.p.texture("icon_reply.png", window[0] + 8, window[1] + 7, 8, 8);
    this.p.left(this.texts.get("profiles.ui.replyTo", this.scene.edit.replyTo.authorName), window[0] + 21, window[1] + 6, 11, GOLD, 1.0F);
    this.input(WindowSlots.REPLY_FIELD, this.scene.edit.replyDraft, true, "");
    this.button(WindowSlots.REPLY_SAVE, ProfilePalette.SUCCESS, this.text("save"));
  }

  private void protect() {
    this.shade();
    float[] window = WindowSlots.PROTECT;
    this.panel(window);
    this.p.centered(this.scene.username, window[0], window[1] + 7, window[2], 9, GOLD, 1.0F);
    this.button(WindowSlots.PROTECT_REPORT, this.theme.button(), this.text("reportProfile"));
    boolean blocked = this.scene.profile.blocked;
    this.button(WindowSlots.PROTECT_BLOCK, blocked ? ProfilePalette.SUCCESS : ProfilePalette.DANGER, this.text(blocked ? "unblock" : "block"));
  }

  private void report() {
    this.shade();
    float[] window = WindowSlots.REPORT;
    this.panel(window);
    this.p.centered(this.text("reportTitle"), window[0], window[1] + 7, window[2], 9, GOLD, 1.0F);
    for (int i = 0; i < WindowSlots.REASONS; i++) {
      this.button(WindowSlots.reportReason(i), ProfilePalette.DANGER, this.texts.get("profiles.reason." + REASONS[i]));
    }
    this.button(WindowSlots.REPORT_CANCEL, this.theme.button(), this.text("cancel"));
  }

  /** The ten best players of the open list. A click opens their profile. */
  private void top() {
    this.shade();
    float[] window = WindowSlots.TOP;
    this.panel(window);
    this.p.left(this.text("ranking"), window[0] + 8, window[1] + 5, 11, GOLD, 1.0F);
    int open = this.scene.edit.topList;
    for (int i = 0; i < WindowSlots.TOP_LISTS; i++) {
      this.button(WindowSlots.topTab(i), i == open ? ProfilePalette.BUY : this.theme.button(), this.text(TOP_LISTS[i]).toUpperCase(Locale.ROOT));
    }
    List<Place> places = places(this.scene.ranking, open);
    if (places.isEmpty()) {
      this.p.centered(this.scene.ranking == null ? "..." : this.text("topNone"), window[0] + 8, window[1] + 70, window[2] - 16, 20, WHITE, 1.0F);
      return;
    }
    for (int i = 0; i < places.size() && i < WindowSlots.TOP_PLACES; i++) {
      Place place = places.get(i);
      float[] row = WindowSlots.topRow(i);
      this.p.rect(row[0], row[1], row[2], row[3], this.hovered(row) ? this.theme.button().base() : 0x30000000);
      int color = i < MEDALS.length ? MEDALS[i] : this.theme.mutedText();
      this.p.centered(i + 1 + ".", row[0] + 1, row[1], 16, row[3], color, 1.0F);
      this.p.head(place.uuid, place.username, false, row[0] + 18, row[1] + 3, 15);
      String value = this.numbers.format(place.value);
      float right = row[0] + row[2] - 4 - this.p.textWidth(value, 1.0F);
      this.p.left(value, right, row[1], row[3], GOLD, 1.0F);
      this.p.left(place.username, row[0] + 37, row[1], row[3], WHITE, this.p.fitText(place.username, right - row[0] - 40, 1.0F));
    }
    int own = this.scene.ranking.own[open];
    this.p.centered(this.texts.get("profiles.ui.topOwn", own == 0 ? "-" : own + "."), WindowSlots.TOP_OWN, WHITE, 1.0F);
  }

  static List<Place> places(Ranking ranking, int list) {
    return ranking == null ? List.of() : list == 0 ? ranking.rep : list == 1 ? ranking.streak : ranking.badges;
  }

  private void delete() {
    this.shade();
    float[] window = WindowSlots.DELETE;
    this.panel(window);
    this.p.centered(this.text("deleteTitle"), window[0], window[1] + 7, window[2], 9, GOLD, 1.0F);
    this.paragraph(this.text("deleteText"), window[0] + 10, window[1] + 19, window[2] - 20, WindowSlots.DELETE_YES[1] - window[1] - 21, true);
    this.button(WindowSlots.DELETE_YES, ProfilePalette.DANGER, this.text("deleteYes"));
    this.button(WindowSlots.DELETE_NO, this.theme.button(), this.text("cancel"));
  }

  /** What is new since the last version that the player has seen. */
  private void news() {
    this.shade();
    float[] window = WindowSlots.NEWS;
    this.panel(window);
    this.p.centered(this.texts.get("profiles.news.title", this.scene.version), window[0], window[1] + 7, window[2], 9, GOLD, 1.0F);
    for (int i = 0; i < NEWS_LINES; i++) {
      float y = window[1] + 23 + i * 12;
      this.p.texture("icon_sort_best.png", window[0] + 10, y, 8, 8);
      String line = this.texts.get("profiles.news." + (i + 1));
      this.p.left(line, window[0] + 23, y, 8, WHITE, this.p.fitText(line, window[2] - 31, 1.0F));
    }
    this.button(WindowSlots.NEWS_CLOSE, ProfilePalette.SUCCESS, this.text("understood"));
  }

  /** A cake between falling paper, on the birthday of the player. */
  private void birthday() {
    this.shade();
    float[] window = WindowSlots.BIRTHDAY;
    this.panel(window);
    this.confetti(window);
    this.p.texture("badge_birthday.png", window[0] + window[2] / 2 - 16, window[1] + 8, 32, 32);
    this.p.centered(this.text("birthdayTitle"), window[0], window[1] + 44, window[2], 9, GOLD, 1.0F);
    this.paragraph(this.text("birthdayText"), window[0] + 12, window[1] + 56, window[2] - 24, WindowSlots.BIRTHDAY_CLOSE[1] - window[1] - 58, true);
    this.button(WindowSlots.BIRTHDAY_CLOSE, ProfilePalette.SUCCESS, this.text("thanks"));
  }

  // --- presents ---

  /** Everything that you can buy for the player whose profile is open. A heart marks their wishes. */
  private void presents() {
    this.shade();
    float[] window = WindowSlots.PRESENTS;
    this.panel(window);
    boolean own = this.scene.own;
    String title = own ? this.texts.get("profiles.ui.wishesTitle", this.scene.profile.wishes.size(), Present.MAX_WISHES)
        : this.texts.get("profiles.ui.presentsFor", this.scene.username);
    this.p.left(title, window[0] + 8, window[1] + 5, 11, GOLD, this.p.fitText(title, WindowSlots.PRESENTS_PREV[0] - window[0] - 14, 1.0F));
    List<Present> presents = this.scene.presents;
    if (presents.isEmpty()) {
      this.p.centered(this.text(own ? "wishesNone" : "presentsNone"), window[0] + 8, window[1] + 78, window[2] - 16, 20, WHITE, 1.0F);
      return;
    }
    int start = this.scene.edit.presentPage * WindowSlots.PRESENTS_PER_PAGE;
    int shown = Math.min(WindowSlots.PRESENTS_PER_PAGE, presents.size() - start);
    for (int i = 0; i < shown; i++) {
      boolean wished = this.scene.profile.wishes.contains(presents.get(start + i).key());
      this.p.card(WindowSlots.presentCard(i), wished ? GOLD : this.theme.cardRim(), 0xFF101018);
    }
    for (int i = 0; i < shown; i++) {
      this.picture(presents.get(start + i), WindowSlots.presentCard(i));
    }
    for (int i = 0; i < shown; i++) {
      Present present = presents.get(start + i);
      float[] card = WindowSlots.presentCard(i);
      boolean wished = this.scene.profile.wishes.contains(present.key());
      if (wished || own) {
        this.p.texture(wished ? "icon_wish.png" : "icon_wish_off.png", card[0] + card[2] - 11, card[1] + 3, 8, 8);
      }
      String name = this.name(present);
      this.p.centered(name, card[0] + 2, card[1] + 47, card[2] - 4, 9, WHITE, this.p.fitText(name, card[2] - 6, 1.0F));
      float[] button = WindowSlots.presentButton(i);
      if (own) {
        this.button(button, wished ? ProfilePalette.DANGER : ProfilePalette.SUCCESS, this.text(wished ? "wishOff" : "wishOn"));
        continue;
      }
      boolean affordable = this.scene.coins >= present.item().price();
      this.p.button(button, affordable ? ProfilePalette.BUY : this.theme.button(), affordable && this.hovered(button));
      this.p.texture("icon_coin.png", button[0] + button[2] - 13, button[1] + 2.5F, 8, 8);
      this.p.centered(this.numbers.format(present.item().price()), button[0], button[1], button[2] - 13, button[3], affordable ? WHITE : 0xFFFF8A78, 1.0F);
    }
    int pages = GuiSlots.pages(presents.size(), WindowSlots.PRESENTS_PER_PAGE);
    if (pages > 1) {
      this.button(WindowSlots.PRESENTS_PREV, this.theme.button(), "<");
      this.p.centered(this.scene.edit.presentPage + 1 + "/" + pages, WindowSlots.PRESENTS_PAGE, WHITE, 1.0F);
      this.button(WindowSlots.PRESENTS_NEXT, this.theme.button(), ">");
    }
    Present giving = this.scene.edit.giving;
    if (giving != null) {
      this.p.rect(window[0], window[1], window[2], window[3], SHADE);
      float[] card = GuiSlots.QUESTION;
      this.p.card(card, GOLD, this.theme.cardFill());
      this.p.centered(this.name(giving), card[0] + 4, card[1] + 6, card[2] - 8, 9, GOLD, 1.0F);
      String question = this.texts.get("profiles.ui.askGive", this.numbers.format(giving.item().price()), this.scene.username);
      this.p.centered(question, card[0] + 4, card[1] + 19, card[2] - 8, 9, WHITE, this.p.fitText(question, card[2] - 12, 1.0F));
      this.button(GuiSlots.QUESTION_YES, ProfilePalette.BUY, this.text("give"));
      this.button(GuiSlots.QUESTION_NO, this.theme.button(), this.text("cancel"));
    }
  }

  private String name(Present present) {
    return this.texts.get("profiles." + (present.catalog() == Catalog.FRAMES ? "frame." : "decoration.") + present.item().id());
  }

  /** The frame as a small card, or the decoration on the head of the player. */
  private void picture(Present present, float[] card) {
    float middle = card[0] + card[2] / 2;
    if (present.catalog() == Catalog.FRAMES) {
      this.p.texture(ShopArt.frameThumbnail(present.item().id()), middle - GuiSlots.THUMB_W / 2, card[1] + 2, GuiSlots.THUMB_W, GuiSlots.THUMB_H);
      return;
    }
    float size = ShopArt.DECORATION_SIZE * PRESENT_SCALE;
    float head = 48 * PRESENT_SCALE;
    float top = card[1] + 3 - ShopArt.DECORATION_MARGIN * PRESENT_SCALE;
    this.p.head(this.scene.profile.uuid, this.scene.username, this.scene.own, middle - head / 2, top + (size - head) / 2, head);
    this.p.decoration(present.item().id(), this.scene.animations, this.scene.time, middle - size / 2, top, size);
  }

  /** The first present that waits for the player. */
  private void unpack() {
    Gift gift = this.scene.profile.gifts.isEmpty() ? null : this.scene.profile.gifts.get(0);
    Present present = gift == null ? null : Present.of(gift.item);
    if (present == null) {
      return;
    }
    this.shade();
    float[] window = WindowSlots.UNPACK;
    this.panel(window);
    this.confetti(window);
    this.picture(present, new float[] {window[0], window[1] + 5, window[2], 50});
    this.p.centered(this.name(present), window[0], window[1] + 57, window[2], 9, GOLD, 1.0F);
    String from = this.texts.get("profiles.ui.presentFrom", gift.from);
    this.p.centered(from, window[0] + 6, window[1] + 71, window[2] - 12, 9, WHITE, this.p.fitText(from, window[2] - 16, 1.0F));
    this.button(WindowSlots.UNPACK_CLOSE, ProfilePalette.SUCCESS, this.text("thanks"));
  }

  private void confetti(float[] window) {
    for (int i = 0; i < CONFETTI; i++) {
      // Every piece has its own place and its own speed.
      long round = 2600L + i * 137L % 1500L;
      float fall = this.scene.animations ? (this.scene.time + i * 431L) % round / (float) round : i * 0.37F % 1.0F;
      float x = window[0] + 4 + i * 47 % (int) (window[2] - 10) + (float) Math.sin(fall * 12.0F + i) * 3.0F;
      boolean flat = (int) (fall * 14.0F + i) % 2 == 0;
      this.p.rect(x, window[1] + 3 + fall * (window[3] - 9), flat ? 3 : 1, flat ? 1 : 3, PAPER[i % PAPER.length]);
    }
  }

  /** Lines of a text in the largest font that fits. */
  private record Paragraph(List<String> lines, float scale) {
  }

  /** Text with several lines. On some screens the font is a bit larger than usual, so it gets smaller until everything fits. */
  private void paragraph(String text, float x, float y, float width, float height, boolean centered) {
    Paragraph paragraph = this.wrapped.computeIfAbsent(text, whole -> {
      float scale = 1.0F;
      while (true) {
        float tried = scale;
        List<String> lines = TextWrap.wrap(whole, width, part -> this.p.textWidth(part, tried));
        if (scale < SMALLEST_TEXT || lines.size() * LINE * this.p.crisp(scale) <= height) {
          return new Paragraph(lines, scale);
        }
        scale -= 0.05F;
      }
    });
    float line = LINE * this.p.crisp(paragraph.scale);
    float top = centered ? y + (height - paragraph.lines.size() * line) / 2.0F : y;
    for (int i = 0; i < paragraph.lines.size(); i++) {
      String part = paragraph.lines.get(i);
      this.p.left(part, centered ? x + (width - this.p.textWidth(part, paragraph.scale)) / 2.0F : x, top + i * line, line, WHITE, paragraph.scale);
    }
  }

  /** Short steps for new players. The question about the other players is the last one. The part of the card that a step explains gets a golden frame. */
  private void intro() {
    int step = this.scene.edit.introStep;
    float[] target = WindowSlots.explained(step);
    float left = GuiSlots.HEADER[0];
    float right = left + GuiSlots.OWN_LIST[2];
    float bottom = GuiSlots.OWN_LIST[1] + GuiSlots.OWN_LIST[3];
    // Everything around the explained part gets dark.
    this.p.rect(left, GuiSlots.HEADER[1], right - left, target[1] - GuiSlots.HEADER[1], SHADE);
    this.p.rect(left, target[1], target[0] - left, target[3], SHADE);
    this.p.rect(target[0] + target[2], target[1], right - target[0] - target[2], target[3], SHADE);
    this.p.rect(left, target[1] + target[3], right - left, bottom - target[1] - target[3], SHADE);
    for (float[] line : new float[][] {{target[0] - 1, target[1] - 1, target[2] + 2, 2}, {target[0] - 1, target[1] + target[3] - 1, target[2] + 2, 2},
        {target[0] - 1, target[1], 2, target[3]}, {target[0] + target[2] - 1, target[1], 2, target[3]}}) {
      this.p.rect(line[0], line[1], line[2], line[3], GOLD);
    }
    float[] window = WindowSlots.intro(step);
    this.panel(window);
    this.p.text(this.texts.get("profiles.intro." + (step + 1) + ".title"), window[0] + 8, window[1] + 7, GOLD, 1.0F);
    float[] next = WindowSlots.introNext(step);
    this.paragraph(this.texts.get("profiles.intro." + (step + 1) + ".text"), window[0] + 8, window[1] + 18, window[2] - 16, next[1] - window[1] - 19, false);
    this.p.left((step + 1) + "/" + (WindowSlots.STEPS + 1), window[0] + 8, next[1], next[3], this.theme.mutedText(), 1.0F);
    this.button(next, ProfilePalette.SUCCESS, this.text("next"));
  }

  // --- parts ---

  private void shade() {
    this.p.rect(GuiSlots.HEADER[0], GuiSlots.HEADER[1], GuiSlots.OWN_LIST[2], GuiSlots.OWN_LIST[1] + GuiSlots.OWN_LIST[3] - GuiSlots.HEADER[1], SHADE);
  }

  private void panel(float[] slot) {
    this.p.card(slot, this.theme.mutedText(), this.theme.cardFill());
  }

  private void button(float[] slot, ProfilePalette.Tones tones, String label) {
    this.p.button(slot, tones, this.hovered(slot));
    this.p.centered(label, slot[0], slot[1], slot[2], slot[3], WHITE, this.p.fitText(label, slot[2] - 6, 1.0F));
  }

  /** Field with one line of text. While it is empty, it shows what belongs into it. */
  private void input(float[] slot, String text, boolean focused, String hint) {
    this.p.card(slot, this.theme.cardRim(), 0xFF0C0C10);
    float x = slot[0] + 4;
    float y = slot[1] + (slot[3] - 8) / 2.0F;
    if (text.isEmpty() && !focused) {
      this.p.left(hint, x, slot[1], slot[3], this.theme.mutedText(), this.p.fitText(hint, slot[2] - 8, 1.0F));
      return;
    }
    float width = EmojiText.width(this.p, text, 1.0F);
    float offset = Math.max(0.0F, width + 3 - slot[2] + 8);
    this.p.pushClip(x, slot[1] + 1, slot[2] - 8, slot[3] - 2);
    EmojiText.draw(this.p, text, x - offset, y, WHITE, 1.0F, this.scene.time);
    if (focused && this.scene.caretVisible) {
      this.p.rect(x - offset + width + 1, y - 1, 1, 9, WHITE);
    }
    this.p.popClip();
  }

  private boolean hovered(float[] slot) {
    return GuiSlots.contains(slot, this.scene.mouseX, this.scene.mouseY);
  }

  private String text(String key) {
    return this.texts.get("profiles.ui." + key);
  }
}
