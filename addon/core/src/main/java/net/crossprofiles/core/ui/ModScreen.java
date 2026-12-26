package net.crossprofiles.core.ui;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Moderation.Line;
import net.crossprofiles.core.shared.Moderation.Page;
import net.crossprofiles.core.shared.Moderation.Person;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;

/**
 * The screen for moderators: comments that they can delete or bring back, and descriptions that they can change. It does not know
 * LabyMod, so it can also be drawn into a picture. While it draws, it remembers what a click on every place does.
 */
public final class ModScreen {

  /** Asks the server, which checks the rank every time. Problems are keys of the translations. */
  public interface Link {

    void comments(String player, boolean deleted, int page, Consumer<Page> found, Consumer<String> problem);

    void person(String name, Consumer<Person> found, Consumer<String> problem);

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

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  private static final int RED = 0xFFFF8A78;
  private static final int GREEN = 0xFF9BE07A;
  private static final float SMALL = 0.67F;
  private static final int NAME_LENGTH = 16;
  private static final int ROWS = 8;
  private static final float ROW = 21.0F;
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
  private static final float[] SAVE = {8, 172, 110, 17};
  private static final float[] DELETE = {122, 172, 110, 17};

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
  private Person person;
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
    boolean deleted = this.tab == Tab.DELETED;
    this.loading = true;
    this.link.comments(this.player.trim(), deleted, wanted, found -> {
      if (deleted == (this.tab == Tab.DELETED)) {
        this.loading = false;
        this.page = found;
      }
    }, this::failed);
  }

  private void find() {
    this.field = Field.NONE;
    if (this.tab != Tab.BIO) {
      this.load(0);
    } else if (!this.player.isBlank()) {
      this.link.person(this.player.trim(), this::show, this::failed);
    }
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

  private void setBio(String bio) {
    Person shown = this.person;
    this.field = Field.NONE;
    this.link.setBio(shown.uuid, bio, result -> {
      this.finished(result, bio.isEmpty() ? "bioRemoved" : "bioChanged");
      this.link.person(shown.name, this::show, this::failed);
    });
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
    int next = this.page.page + step;
    if (this.tab != Tab.BIO && !this.loading && next >= 0 && next < this.page.pages) {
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
      this.setBio(this.bioDraft.draft().trim());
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
    if (this.tab == Tab.BIO) {
      this.drawPerson();
    } else {
      this.drawComments();
    }
    if (now < this.statusUntil) {
      this.p.left(this.status, 10, HEIGHT - 17, 13, this.statusBad ? RED : GREEN, this.p.fitText(this.status, WIDTH - 20, 1.0F));
    }
  }

  private void open(Tab next) {
    this.tab = next;
    if (next != Tab.BIO) {
      this.page = new Page();
      this.load(0);
    }
  }

  private void drawComments() {
    if (this.page.pages > 1) {
      this.button(PREVIOUS, this.theme.button(), "<", () -> this.scroll(-1));
      this.p.centered(this.page.page + 1 + "/" + this.page.pages, PAGE, WHITE, 1.0F);
      this.button(NEXT, this.theme.button(), ">", () -> this.scroll(1));
    }
    this.p.card(LIST, this.theme.cardRim(), this.theme.cardFill());
    if (this.page.comments.isEmpty()) {
      this.p.centered(this.text(this.loading ? "loading" : "none"), LIST, this.theme.mutedText(), 1.0F);
      return;
    }
    Line hovered = null;
    for (int i = 0; i < Math.min(ROWS, this.page.comments.size()); i++) {
      Line line = this.page.comments.get(i);
      float[] row = {LIST[0] + 2, LIST[1] + 2 + i * ROW, LIST[2] - 4, ROW};
      if (i > 0) {
        this.p.rect(row[0] + 2, row[1], row[2] - 4, 1, this.theme.divider());
      }
      this.p.head(line.authorUuid, line.author, false, row[0] + 3, row[1] + 3, 15);
      String who = this.texts.get(line.answer ? "profiles.mod.answer" : "profiles.mod.comment", line.author, line.profile);
      float width = row[2] - 100;
      this.p.text(who, row[0] + 22, row[1] + 2, this.theme.mutedText(), this.p.fitText(who, width - 60, 1.0F));
      String date = CommentDate.format(line.at, ZoneId.systemDefault());
      this.p.text(date, row[0] + 22 + width - this.p.textWidth(date, SMALL), row[1] + 3, this.theme.mutedText(), SMALL);
      TextWrap.Width measure = part -> EmojiText.width(this.p, part, 1.0F);
      EmojiText.draw(this.p, TextWrap.ellipsize(line.message, width, measure), row[0] + 22, row[1] + 12, WHITE, 1.0F, this.time);
      float[] button = {row[0] + row[2] - 72, row[1] + 3, 69, 15};
      this.button(button, line.deleted ? ProfilePalette.SUCCESS : ProfilePalette.DANGER, this.text(line.deleted ? "restore" : "delete"), () -> this.setVisible(line, line.deleted));
      if (GuiSlots.contains(row, this.mouseX, this.mouseY) && this.mouseX < button[0] && EmojiText.width(this.p, line.message, 1.0F) > width) {
        hovered = line;
      }
    }
    if (hovered != null) {
      List<String> lines = TextWrap.wrap(hovered.message, 260, part -> EmojiText.width(this.p, part, 1.0F));
      float[] card = {20, Math.min(this.mouseY + 10, HEIGHT - lines.size() * 10 - 12), 274, lines.size() * 10 + 8};
      this.p.card(card, GOLD, 0xFF0E1130);
      for (int i = 0; i < lines.size(); i++) {
        EmojiText.draw(this.p, lines.get(i), card[0] + 7, card[1] + 5 + i * 10, WHITE, 1.0F, this.time);
      }
    }
  }

  private void drawPerson() {
    if (this.person == null) {
      this.p.centered(this.text("whose"), LIST, this.theme.mutedText(), 1.0F);
      return;
    }
    this.p.head(this.person.uuid, this.person.name, false, 8, 68, 30);
    this.p.left(this.person.name, 44, 68, 30, GOLD, 1.0F);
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
    this.button(SAVE, ProfilePalette.SUCCESS, this.text("save"), () -> this.setBio(BioSanitizer.clean(this.bioDraft.draft()).trim()));
    this.button(DELETE, ProfilePalette.DANGER, this.text("delete"), () -> this.setBio(""));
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
    this.p.centered(label, slot[0], slot[1], slot[2] + (label.length() == 1 ? 1 : 0), slot[3], WHITE, 1.0F);
    this.spots.add(new Spot(slot, action));
  }

  private String text(String key) {
    return this.texts.get("profiles.mod." + key);
  }
}
