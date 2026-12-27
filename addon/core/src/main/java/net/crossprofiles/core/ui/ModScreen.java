package net.crossprofiles.core.ui;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Moderation.Line;
import net.crossprofiles.core.shared.Moderation.Page;
import net.crossprofiles.core.shared.Moderation.People;
import net.crossprofiles.core.shared.Moderation.Person;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;

/**
 * The screen for moderators: comments that they can delete or bring back, descriptions that they can change, and a window that stops
 * a player from writing. It does not know LabyMod, so it can also be drawn into a picture. While it draws, it remembers what a click
 * on every place does.
 */
public final class ModScreen {

  /** Asks the server, which checks the rank every time. Problems are keys of the translations. */
  public interface Link {

    void comments(String player, boolean deleted, int page, Consumer<Page> found, Consumer<String> problem);

    /** @param name the name or the UUID */
    void person(String name, Consumer<Person> found, Consumer<String> problem);

    /** Everybody with a description, or everybody whose name fits. */
    void people(String name, int page, Consumer<People> found, Consumer<String> problem);

    /** @param hours 0 to set the player free, or -1 without an end */
    void lock(String uuid, String kind, int hours, Consumer<ActionResult> done);

    void setVisible(String comment, boolean visible, Consumer<ActionResult> done);

    void setBio(String uuid, String bio, Consumer<ActionResult> done);
  }

  public static final float WIDTH = 400.0F;
  public static final float HEIGHT = 262.0F;

  private enum Tab {
    COMMENTS, DELETED, BIO;

    private static final float[][] SLOTS = {{8, 25, 96, 15}, {107, 25, 96, 15}, {206, 25, 96, 15}};
    private static final String[] KEYS = {"comments", "deleted", "bio"};
  }

  private enum Field {
    NONE, PLAYER, BIO
  }

  private record Spot(float[] slot, Runnable action) {
  }

  /** How long somebody cannot write. */
  private record Time(int hours, String key, int number) {
  }

  private static final String MUTE = "mute";
  private static final String BAN = "ban";
  private static final List<Time> TIMES = List.of(new Time(1, "hour", 1), new Time(24, "day", 1), new Time(72, "days", 3), new Time(168, "days", 7),
      new Time(720, "days", 30), new Time(-1, "forever", 0));
  private static final DateTimeFormatter END = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  private static final int RED = 0xFFFF8A78;
  private static final int GREEN = 0xFF9BE07A;
  private static final float SMALL = 0.67F;
  private static final int NAME_LENGTH = 16;
  private static final int ROWS = 8;
  private static final float ROW = 21.0F;
  /** Room for the head and the two buttons in every row. */
  private static final float ASIDE = 146.0F;
  private static final long STATUS_MS = 6_000L;

  private static final float[] ALL = {0, 0, WIDTH, HEIGHT};
  private static final float[] CLOSE = {WIDTH - 22, 6, 15, 14};
  private static final float[] PLAYER = {8, 45, 150, 17};
  private static final float[] FIND = {162, 45, 60, 17};
  private static final float[] PREVIOUS = {WIDTH - 66, 47, 14, 13};
  private static final float[] PAGE = {WIDTH - 52, 47, 28, 13};
  private static final float[] NEXT = {WIDTH - 24, 47, 14, 13};
  private static final float[] LIST = {8, 66, WIDTH - 16, ROWS * ROW + 4};
  private static final float[] BIO = {8, 104, WIDTH - 16, 62};
  private static final float[] SAVE = {8, 172, 92, 17};
  private static final float[] DELETE = {104, 172, 92, 17};
  private static final float[] LOCK = {200, 172, 92, 17};
  private static final float[] BACK = {WIDTH - 100, 172, 92, 17};
  /** The window in the middle. */
  private static final float[] WINDOW = {70, 48, WIDTH - 140, 164};
  private static final float[] WINDOW_CLOSE = {WINDOW[0] + WINDOW[2] - 21, WINDOW[1] + 6, 15, 14};
  private static final float[] CONFIRM = {WINDOW[0] + 8, WINDOW[1] + WINDOW[3] - 25, 120, 17};
  private static final float[] FREE = {WINDOW[0] + WINDOW[2] - 128, WINDOW[1] + WINDOW[3] - 25, 120, 17};

  private final Link link;
  private final ProfileView.Texts texts;
  private final Runnable close;
  private final int bioLimit;
  private final ProfilePalette.Theme theme = ProfilePalette.of("starry_sky");
  private final List<Spot> spots = new ArrayList<>();
  private final TextDraft bioDraft = new TextDraft();
  private Painter p;
  private Tab tab = Tab.COMMENTS;
  private Field field = Field.NONE;
  private String player = "";
  private Page page = new Page();
  private boolean loading;
  private People people = new People();
  /** Whose description is open, or null while the list is there. */
  private Person person;
  /** Who is in the window, or null while it is closed. */
  private Person locking;
  private String kind = MUTE;
  private Time chosen = TIMES.get(1);
  private String status = "";
  private boolean statusBad;
  private long statusUntil;
  private float mouseX;
  private float mouseY;
  private long time;

  public ModScreen(Link link, ProfileView.Texts texts, Runnable close, int bioLimit, Page first) {
    this.link = link;
    this.texts = texts;
    this.close = close;
    this.bioLimit = bioLimit;
    this.page = first;
  }

  public void layout(Painter painter) {
    this.p = painter;
  }

  // --- the server ---

  private void load(int wanted) {
    this.loading = true;
    if (this.tab == Tab.BIO) {
      this.link.people(this.player.trim(), wanted, found -> {
        if (this.tab == Tab.BIO) {
          this.loading = false;
          this.people = found;
        }
      }, this::failed);
      return;
    }
    boolean deleted = this.tab == Tab.DELETED;
    this.link.comments(this.player.trim(), deleted, wanted, found -> {
      if (deleted == (this.tab == Tab.DELETED)) {
        this.loading = false;
        this.page = found;
      }
    }, this::failed);
  }

  private void find() {
    this.field = Field.NONE;
    this.person = null;
    this.load(0);
  }

  private void show(Person found) {
    this.person = found;
    this.bioDraft.begin(found.bio);
  }

  private void failed(String problem) {
    this.loading = false;
    this.say(this.texts.get(problem), true);
  }

  private void setVisible(Line line, boolean visible) {
    this.link.setVisible(line.id, visible, result -> {
      this.finished(result, visible ? "restored" : "removed");
      this.load(this.page.page);
    });
  }

  private void setBio(Person of, String bio) {
    this.field = Field.NONE;
    this.link.setBio(of.uuid, bio, result -> {
      this.finished(result, bio.isEmpty() ? "bioRemoved" : "bioChanged");
      this.refresh(of);
    });
  }

  /** Loads the list again, and the open description of this player. */
  private void refresh(Person changed) {
    if (this.person != null && this.person.uuid.equals(changed.uuid)) {
      this.link.person(changed.uuid, this::show, this::failed);
    }
    this.load(this.tab == Tab.BIO ? this.people.page : this.page.page);
  }

  private void openWindow(String uuid) {
    this.field = Field.NONE;
    this.link.person(uuid, found -> {
      this.locking = found;
      this.kind = found.banned != 0 ? BAN : MUTE;
      this.chosen = TIMES.get(1);
    }, this::failed);
  }

  private void lock(int hours) {
    Person who = this.locking;
    this.locking = null;
    this.link.lock(who.uuid, this.kind, hours, result -> {
      this.finished(result, hours == 0 ? "freed" : "locked");
      this.refresh(who);
    });
  }

  /** Closes what lies on top. Returns whether there was something. */
  public boolean back() {
    if (this.locking != null) {
      this.locking = null;
    } else if (this.person != null && this.tab == Tab.BIO) {
      this.person = null;
      this.field = Field.NONE;
    } else {
      return false;
    }
    return true;
  }

  private void finished(ActionResult result, String key) {
    this.say(result.ok ? this.text(key) : this.texts.get(problem(result)), !result.ok);
  }

  /** Key of the translation for something that did not work. */
  public static String problem(ActionResult result) {
    String code = result.unreachable ? "offline" : result.code == null ? "" : result.code;
    return switch (code) {
      case "offline", "insult", "rate_limited" -> "profiles.error." + code;
      case "not_found", "unauthorized" -> "profiles.mod.onlyMods";
      case "player_not_found", "profile_not_found" -> "profiles.mod.nobody";
      case "not_possible" -> "profiles.mod.team";
      default -> "profiles.mod.failed";
    };
  }

  private void say(String text, boolean bad) {
    this.status = text;
    this.statusBad = bad;
    this.statusUntil = System.currentTimeMillis() + STATUS_MS;
  }

  // --- mouse and keyboard ---

  /** Returns whether something was there. */
  public boolean click(float x, float y) {
    this.field = Field.NONE;
    for (int i = this.spots.size() - 1; i >= 0; i--) {
      if (GuiSlots.contains(this.spots.get(i).slot, x, y)) {
        this.spots.get(i).action.run();
        return true;
      }
    }
    return false;
  }

  public void scroll(int step) {
    boolean list = this.tab == Tab.BIO;
    int next = (list ? this.people.page : this.page.page) + step;
    if (this.locking == null && !(list && this.person != null) && !this.loading && next >= 0 && next < (list ? this.people.pages : this.page.pages)) {
      this.load(next);
    }
  }

  public boolean typing() {
    return this.field != Field.NONE;
  }

  public void type(char character) {
    if (this.field == Field.BIO) {
      this.bioDraft.type(character, this.bioLimit);
    } else if (this.player.length() < NAME_LENGTH && (Character.isLetterOrDigit(character) || character == '_')) {
      this.player += character;
    }
  }

  public void backspace() {
    if (this.field == Field.BIO) {
      this.bioDraft.backspace();
    } else if (!this.player.isEmpty()) {
      this.player = this.player.substring(0, this.player.length() - 1);
    }
  }

  public void enter() {
    if (this.field == Field.BIO) {
      this.saveBio();
    } else {
      this.find();
    }
  }

  // --- drawing ---

  public void draw(long now, float x, float y) {
    this.mouseX = x;
    this.mouseY = y;
    this.time = now;
    this.spots.clear();
    this.p.card(ALL, this.theme.cardRim(), 0xFF0E1130);
    this.p.left(this.text("title"), 10, 6, 14, GOLD, 1.0F);
    this.button(CLOSE, ProfilePalette.DANGER, "x", this.close);
    for (Tab one : Tab.values()) {
      this.button(Tab.SLOTS[one.ordinal()], one == this.tab ? ProfilePalette.SUCCESS : this.theme.button(), this.text(Tab.KEYS[one.ordinal()]), () -> this.open(one));
    }
    this.input(PLAYER);
    this.button(FIND, this.theme.button(), this.text("find"), this::find);
    if (this.tab != Tab.BIO) {
      this.drawPages(this.page.page, this.page.pages);
      this.drawComments();
    } else if (this.person == null) {
      this.drawPages(this.people.page, this.people.pages);
      this.drawPeople();
    } else {
      this.drawPerson();
    }
    if (this.locking != null) {
      this.drawWindow();
    }
    if (now < this.statusUntil) {
      this.p.left(this.status, 10, HEIGHT - 17, 13, this.statusBad ? RED : GREEN, this.p.fitText(this.status, WIDTH - 20, 1.0F));
    }
  }

  private void open(Tab next) {
    this.tab = next;
    this.person = null;
    this.page = new Page();
    this.people = new People();
    this.load(0);
  }

  private void drawPages(int shown, int pages) {
    if (pages > 1) {
      this.button(PREVIOUS, this.theme.button(), "<", () -> this.scroll(-1));
      this.p.centered(shown + 1 + "/" + pages, PAGE, WHITE, 1.0F);
      this.button(NEXT, this.theme.button(), ">", () -> this.scroll(1));
    }
  }

  /** Returns whether there is something to show. */
  private boolean list(List<?> rows) {
    this.p.card(LIST, this.theme.cardRim(), this.theme.cardFill());
    if (rows.isEmpty()) {
      this.p.centered(this.text(this.loading ? "loading" : "none"), LIST, this.theme.mutedText(), 1.0F);
    }
    return !rows.isEmpty();
  }

  /** The place of one row, with a line above it. */
  private float[] row(int i) {
    float[] row = {LIST[0] + 2, LIST[1] + 2 + i * ROW, LIST[2] - 4, ROW};
    if (i > 0) {
      this.p.rect(row[0] + 2, row[1], row[2] - 4, 1, this.theme.divider());
    }
    return row;
  }

  private static float[] firstButton(float[] row) {
    return new float[] {row[0] + row[2] - 118, row[1] + 3, 60, 15};
  }

  private static float[] secondButton(float[] row) {
    return new float[] {row[0] + row[2] - 55, row[1] + 3, 52, 15};
  }

  /** The text of one row, which gets shorter until it fits. */
  private void message(String message, float[] row) {
    EmojiText.draw(this.p, TextWrap.ellipsize(message, row[2] - ASIDE, part -> EmojiText.width(this.p, part, 1.0F)), row[0] + 22, row[1] + 12, WHITE, 1.0F, this.time);
  }

  /** Whether the mouse is on a text that does not fit into its row. */
  private boolean cut(String message, float[] row) {
    return this.locking == null && GuiSlots.contains(row, this.mouseX, this.mouseY) && this.mouseX < firstButton(row)[0] && EmojiText.width(this.p, message, 1.0F) > row[2] - ASIDE;
  }

  /** Shows the whole text next to the mouse. */
  private void whole(String message) {
    List<String> lines = TextWrap.wrap(message, 260, part -> EmojiText.width(this.p, part, 1.0F));
    float[] card = {20, Math.min(this.mouseY + 10, HEIGHT - lines.size() * 10 - 12), 274, lines.size() * 10 + 8};
    this.p.card(card, GOLD, 0xFF0E1130);
    for (int i = 0; i < lines.size(); i++) {
      EmojiText.draw(this.p, lines.get(i), card[0] + 7, card[1] + 5 + i * 10, WHITE, 1.0F, this.time);
    }
  }

  private void drawPeople() {
    if (!this.list(this.people.players)) {
      return;
    }
    String hovered = null;
    for (int i = 0; i < Math.min(ROWS, this.people.players.size()); i++) {
      Person one = this.people.players.get(i);
      float[] row = this.row(i);
      this.spots.add(new Spot(new float[] {row[0], row[1], row[2] - 120, row[3]}, () -> this.show(one)));
      this.p.head(one.uuid, one.name, false, row[0] + 3, row[1] + 3, 15);
      this.p.text(one.name, row[0] + 22, row[1] + 2, GOLD, 1.0F);
      float after = row[0] + 28 + this.p.textWidth(one.name, 1.0F);
      String state = this.state(one);
      this.p.text(state, after, row[1] + 3, RED, this.p.fitText(state, firstButton(row)[0] - after - 4, SMALL));
      this.message(one.bio, row);
      if (!one.bio.isEmpty()) {
        this.button(firstButton(row), ProfilePalette.DANGER, this.text("delete"), () -> this.setBio(one, ""));
      }
      this.button(secondButton(row), this.theme.button(), this.text("lock"), () -> this.openWindow(one.uuid));
      if (this.cut(one.bio, row)) {
        hovered = one.bio;
      }
    }
    if (hovered != null) {
      this.whole(hovered);
    }
  }

  /** Whether and until when somebody cannot write. */
  private String state(Person of) {
    String muted = this.until(MUTE, of.muted);
    String banned = this.until(BAN, of.banned);
    return muted + (muted.isEmpty() || banned.isEmpty() ? "" : ", ") + banned;
  }

  private String until(String wanted, long end) {
    if (end == 0) {
      return "";
    }
    return this.text(wanted) + ": " + (end < 0 ? this.text("forever") : this.texts.get("profiles.mod.until", END.format(Instant.ofEpochMilli(end).atZone(ZoneId.systemDefault()))));
  }

  private void drawWindow() {
    // Nothing below the window can be clicked. A click next to it closes it.
    this.spots.clear();
    this.spots.add(new Spot(ALL, this::back));
    this.p.rect(3, 3, WIDTH - 6, HEIGHT - 6, 0xB0000000);
    this.p.card(WINDOW, GOLD, 0xFF0E1130);
    this.spots.add(new Spot(WINDOW, () -> { }));
    float left = WINDOW[0] + 8;
    float wide = WINDOW[2] - 16;
    this.p.head(this.locking.uuid, this.locking.name, false, left, WINDOW[1] + 7, 20);
    this.p.left(this.locking.name, left + 25, WINDOW[1] + 6, 12, GOLD, 1.0F);
    String state = this.state(this.locking);
    String shown = this.locking.team ? this.text("team") : state.isEmpty() ? this.text("allowed") : state;
    this.p.left(shown, left + 25, WINDOW[1] + 17, 10, state.isEmpty() && !this.locking.team ? GREEN : RED, this.p.fitText(shown, wide - 26, 1.0F));
    this.button(WINDOW_CLOSE, ProfilePalette.DANGER, "x", this::back);
    if (this.locking.team) {
      return;
    }
    float half = (wide - 4) / 2.0F;
    this.button(new float[] {left, WINDOW[1] + 33, half, 17}, this.kind.equals(MUTE) ? ProfilePalette.SUCCESS : this.theme.button(), this.text(MUTE), () -> this.kind = MUTE);
    this.button(new float[] {left + half + 4, WINDOW[1] + 33, half, 17}, this.kind.equals(BAN) ? ProfilePalette.SUCCESS : this.theme.button(), this.text(BAN), () -> this.kind = BAN);
    List<String> about = TextWrap.wrap(this.text(this.kind + "Info"), wide, part -> this.p.textWidth(part, 1.0F));
    for (int i = 0; i < Math.min(2, about.size()); i++) {
      this.p.text(about.get(i), left, WINDOW[1] + 55 + i * 10, WHITE, 1.0F);
    }
    float third = (wide - 8) / 3.0F;
    for (int i = 0; i < TIMES.size(); i++) {
      Time one = TIMES.get(i);
      float[] slot = {left + i % 3 * (third + 4), WINDOW[1] + 80 + i / 3 * 20, third, 17};
      this.button(slot, one == this.chosen ? ProfilePalette.SUCCESS : this.theme.button(), this.texts.get("profiles.mod." + one.key, one.number), () -> this.chosen = one);
    }
    this.button(CONFIRM, ProfilePalette.DANGER, this.text("confirm"), () -> this.lock(this.chosen.hours));
    if (this.kind.equals(MUTE) ? this.locking.muted != 0 : this.locking.banned != 0) {
      this.button(FREE, ProfilePalette.SUCCESS, this.text("free"), () -> this.lock(0));
    }
  }

  private void drawComments() {
    if (!this.list(this.page.comments)) {
      return;
    }
    String hovered = null;
    for (int i = 0; i < Math.min(ROWS, this.page.comments.size()); i++) {
      Line line = this.page.comments.get(i);
      float[] row = this.row(i);
      this.p.head(line.authorUuid, line.author, false, row[0] + 3, row[1] + 3, 15);
      String who = this.texts.get(line.answer ? "profiles.mod.answer" : "profiles.mod.comment", line.author, line.profile);
      float width = row[2] - ASIDE;
      this.p.text(who, row[0] + 22, row[1] + 2, this.theme.mutedText(), this.p.fitText(who, width - 46, 1.0F));
      String date = CommentDate.format(line.at, ZoneId.systemDefault());
      this.p.text(date, row[0] + 22 + width - this.p.textWidth(date, SMALL), row[1] + 3, this.theme.mutedText(), SMALL);
      this.message(line.message, row);
      this.button(firstButton(row), line.deleted ? ProfilePalette.SUCCESS : ProfilePalette.DANGER, this.text(line.deleted ? "restore" : "delete"), () -> this.setVisible(line, line.deleted));
      this.button(secondButton(row), this.theme.button(), this.text("lock"), () -> this.openWindow(line.authorUuid));
      if (this.cut(line.message, row)) {
        hovered = line.message;
      }
    }
    if (hovered != null) {
      this.whole(hovered);
    }
  }

  private void drawPerson() {
    this.p.head(this.person.uuid, this.person.name, false, 8, 68, 30);
    String state = this.state(this.person);
    this.p.left(this.person.name, 44, 68, state.isEmpty() ? 30 : 18, GOLD, 1.0F);
    this.p.left(state, 44, 83, 12, RED, this.p.fitText(state, WIDTH - 54, 1.0F));
    this.p.card(BIO, this.field == Field.BIO ? GOLD : this.theme.cardRim(), 0xFF0C0C10);
    String bio = this.bioDraft.draft();
    List<String> lines = BioLayout.wrap(bio, BIO[2] - 16, part -> EmojiText.width(this.p, part, 1.0F));
    for (int i = 0; i < Math.min(5, lines.size()); i++) {
      EmojiText.draw(this.p, lines.get(i), BIO[0] + 7, BIO[1] + 6 + i * 11, WHITE, 1.0F, this.time);
    }
    if (this.field == Field.BIO && this.time / 500L % 2L == 0L) {
      int last = Math.max(0, Math.min(5, lines.size()) - 1);
      float end = lines.isEmpty() ? 0 : EmojiText.width(this.p, lines.get(last), 1.0F);
      this.p.rect(BIO[0] + 8 + end, BIO[1] + 5 + last * 11, 1, 9, WHITE);
    }
    this.p.text(bio.length() + "/" + this.bioLimit, BIO[0] + BIO[2] - 40, BIO[1] + BIO[3] - 9, this.theme.mutedText(), SMALL);
    this.spots.add(new Spot(BIO, () -> this.field = Field.BIO));
    this.button(SAVE, ProfilePalette.SUCCESS, this.text("save"), this::saveBio);
    this.button(DELETE, ProfilePalette.DANGER, this.text("delete"), () -> this.setBio(this.person, ""));
    this.button(LOCK, this.theme.button(), this.text("lock"), () -> this.openWindow(this.person.uuid));
    this.button(BACK, this.theme.button(), this.text("back"), this::back);
  }

  private void saveBio() {
    this.setBio(this.person, BioSanitizer.clean(this.bioDraft.draft()).trim());
  }

  private void input(float[] slot) {
    boolean focused = this.field == Field.PLAYER;
    this.p.card(slot, focused ? GOLD : this.theme.cardRim(), 0xFF0C0C10);
    if (this.player.isEmpty() && !focused) {
      this.p.left(this.text("search"), slot[0] + 6, slot[1], slot[3], this.theme.mutedText(), this.p.fitText(this.text("search"), slot[2] - 10, 1.0F));
    } else {
      this.p.left(this.player, slot[0] + 6, slot[1], slot[3], WHITE, 1.0F);
      if (focused && this.time / 500L % 2L == 0L) {
        this.p.rect(slot[0] + 7 + this.p.textWidth(this.player, 1.0F), slot[1] + 4, 1, 9, WHITE);
      }
    }
    this.spots.add(new Spot(slot, () -> this.field = Field.PLAYER));
  }

  private void button(float[] slot, ProfilePalette.Tones tones, String label, Runnable action) {
    this.p.button(slot, tones, GuiSlots.contains(slot, this.mouseX, this.mouseY));
    this.p.centered(label, slot[0], slot[1], slot[2] + (label.length() == 1 ? 1 : 0), slot[3], WHITE, this.p.fitText(label, slot[2] - 4, 1.0F));
    this.spots.add(new Spot(slot, action));
  }

  private String text(String key) {
    return this.texts.get("profiles.mod." + key);
  }
}
