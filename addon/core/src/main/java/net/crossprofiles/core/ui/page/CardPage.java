package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.TextWrap;

/**
 * A page of its own that opens instead of the card, with a landscape in several layers, a sign for the title, and a button back.
 * It uses the same coordinates as the card, see {@link GuiSlots}.
 */
public abstract class CardPage {

  /** The part inside of the border. */
  public static final float X = 44.0F;
  public static final float Y = 26.0F;
  public static final float W = 350.0F;
  public static final float H = 231.0F;
  public static final float[] INSIDE = {X, Y, W, H};
  public static final float[] BACK = {48, 30, 20, 16};
  /** Starts the explanation of a page once more. */
  public static final float[] HELP = {72, 30, 16, 16};
  public static final float[] CLOSE = {370, 30, 20, 16};
  public static final float[] COINS = {317, 30, 50, 16};
  /** The sign in the middle of the upper border. */
  public static final float[] SIGN = {124, 12, 190, 30};
  /** A layer is wider and higher than the page, so it can move. */
  private static final float LAYER_W = 366.0F;
  private static final float LAYER_H = 239.0F;
  private static final float REACH = 8.0F;
  private static final float REACH_Y = 4.0F;

  protected static final int WHITE = 0xFFFFFFFF;
  protected static final int GOLD = 0xFFFFE07A;
  protected static final int GREEN = 0xFF9BE07A;
  protected static final int RED = 0xFFFF8A78;
  protected static final int MUTED = 0xFFC8D4E8;
  protected static final float SMALL = 0.67F;
  protected static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
  protected static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd.MM.");
  /** Bright gold for the one choice that counts. */
  protected static final ProfilePalette.Tones CHOSEN = new ProfilePalette.Tones(0xFF3A1C04, 0xFF9C5C10, 0xFFD89428, 0xFFFFE08C);
  private static final Painter.Sheet COIN = new Painter.Sheet("page_coin.png", 8, 1, 14, 14);
  private static final Painter.Sheet GLOW = new Painter.Sheet("page_glow.png", 1, 1, 64, 64);
  /** How long the shown coins count up. */
  private static final long COUNT_MS = 900L;

  protected final PageHost host;
  protected final Sparks sparks = new Sparks();
  protected Painter p;
  protected float mouseX = -1.0F;
  protected float mouseY = -1.0F;
  protected long time;
  protected ProfilePalette.Theme theme;
  /** Name of the explanation of this page and what its steps are about, or null if there is none. */
  private String tourKey;
  private float[][] tourSpots;
  private Tour tour;
  private String tip;
  private float[] tipSlot;
  private int shownCoins = -1;
  private int coinsFrom;
  private long coinsSince;

  protected CardPage(PageHost host, ProfilePalette.Theme theme) {
    this.host = host;
    this.theme = theme;
  }

  /** Draws everything. The time stands still if the player wants no animations. */
  public final void draw(Painter painter, float x, float y, long now) {
    this.p = painter;
    this.mouseX = x;
    this.mouseY = y;
    this.time = now;
    this.tip = null;
    this.paint();
    if (this.tour != null) {
      this.tour.draw(painter, this.host, x, y, now);
    } else if (this.tip != null) {
      this.drawTip();
    }
  }

  protected abstract void paint();

  /** This page can explain itself. It does so by itself the first time that somebody opens their own one. */
  protected void explains(String key, float[]... spots) {
    if (!this.host.own()) {
      return;
    }
    this.tourKey = key;
    this.tourSpots = spots;
    if (this.host.recall("tour." + key).isEmpty()) {
      this.tour = new Tour(key, spots);
    }
  }

  /** Handles a click. The buttons at the top come first. */
  public final void click(float x, float y) {
    this.mouseX = x;
    this.mouseY = y;
    if (this.tour != null) {
      if (!this.tour.click(this.host, x, y)) {
        this.endTour();
      }
      return;
    }
    if (this.tourKey != null && this.clicked(HELP)) {
      this.tour = new Tour(this.tourKey, this.tourSpots);
      return;
    }
    if (this.clicked(BACK)) {
      this.leave();
    } else if (this.clicked(CLOSE)) {
      this.host.close();
    } else {
      this.press();
    }
  }

  protected abstract void press();

  /** Goes on with the explanation, for example with Enter. Returns false if there is none. */
  public final boolean goesOn() {
    if (this.tour == null) {
      return false;
    }
    if (!this.tour.goOn(this.host)) {
      this.endTour();
    }
    return true;
  }

  private void endTour() {
    this.tour = null;
    this.host.remember("tour." + this.tourKey, "yes");
  }

  /** The button back, or Escape. */
  public final void leave() {
    if (this.tour != null) {
      this.endTour();
    } else if (!this.goesBack()) {
      this.host.back();
    }
  }

  /** A page with several parts first goes back to its main part. Returns false if it is there already. */
  protected boolean goesBack() {
    return false;
  }

  public void scroll(int step) {
  }

  /** Whether the keys go into a field of the page. */
  public boolean typing() {
    return false;
  }

  public void type(char character) {
  }

  public void backspace() {
  }

  public void submit() {
  }

  // --- what a page consists of ---

  protected Extras extras() {
    return this.host.profile().extras;
  }

  protected String text(String key, Object... arguments) {
    return this.host.text("profiles." + key, arguments);
  }

  protected boolean hovered(float[] slot) {
    return GuiSlots.contains(slot, this.mouseX, this.mouseY);
  }

  protected boolean clicked(float[] slot) {
    boolean hit = this.hovered(slot);
    if (hit) {
      this.host.play(PageHost.Sound.CLICK);
    }
    return hit;
  }

  /** How far a layer moves to the side. Near ones move more than far ones, and nothing moves without animations. */
  protected float shift(float depth) {
    boolean inside = this.mouseX >= 0.0F && this.host.moving();
    return inside ? Math.max(-1.0F, Math.min(1.0F, (GuiSlots.CANVAS_W / 2.0F - this.mouseX) / (GuiSlots.CANVAS_W / 2.0F))) * depth : 0.0F;
  }

  protected float shiftY(float depth) {
    boolean inside = this.mouseY >= 0.0F && this.host.moving();
    return inside ? Math.max(-1.0F, Math.min(1.0F, (GuiSlots.CANVAS_H / 2.0F - this.mouseY) / (GuiSlots.CANVAS_H / 2.0F))) * depth * 0.4F : 0.0F;
  }

  protected void layer(String file, float depth) {
    this.p.texture(file, X - REACH + this.shift(depth), Y - REACH_Y + this.shiftY(depth), LAYER_W, LAYER_H);
  }

  /** Border, sign, and the buttons at the top. */
  protected void border(String file, String title, boolean coins) {
    this.frame(file);
    this.buttons(title, coins);
  }

  protected void frame(String file) {
    this.p.texture(file, X - 18.0F, Y - 18.0F, 386.0F, 267.0F);
  }

  protected void buttons(String title, boolean coins) {
    this.p.button(BACK, this.theme.button(), this.hovered(BACK));
    this.p.texture("icon_back.png", BACK[0] + 4, BACK[1] + 1, 12, 12);
    this.p.button(CLOSE, ProfilePalette.DANGER, this.hovered(CLOSE));
    this.p.centered("x", CLOSE[0], CLOSE[1] - 1, CLOSE[2], CLOSE[3], WHITE, 1.0F);
    if (this.tourKey != null) {
      this.p.button(HELP, this.theme.button(), this.hovered(HELP));
      this.p.centered("?", HELP[0], HELP[1] - 1, HELP[2], HELP[3], GOLD, 1.0F);
      this.explain(HELP, this.text("tour.again"));
    }
    if (coins) {
      this.drawCoins();
    }
    if (title != null) {
      this.p.centered(title, SIGN[0] + 6, SIGN[1] + 2, SIGN[2] - 12, SIGN[3] - 4, GOLD, 1.0F);
    }
  }

  private void drawCoins() {
    int coins = this.host.coins();
    if (this.shownCoins < 0) {
      this.shownCoins = coins;
      this.coinsFrom = coins;
    }
    if (coins != this.shownCoins) {
      this.coinsFrom = this.shownCoins;
      this.shownCoins = coins;
      this.coinsSince = this.time;
    }
    float part = this.host.moving() ? Math.min(1.0F, Math.max(0.0F, (this.time - this.coinsSince) / (float) COUNT_MS)) : 1.0F;
    int shown = this.coinsFrom + Math.round((coins - this.coinsFrom) * part);
    this.p.card(COINS, 0xFFB87A22, 0xFF2A1608);
    this.coin(COINS[0] + 1, COINS[1] + 1, part < 1.0F);
    this.p.centered(number(shown), COINS[0] + 15, COINS[1], COINS[2] - 17, COINS[3], GOLD, 1.0F);
  }

  protected static String number(int value) {
    String digits = String.valueOf(Math.abs(value));
    StringBuilder text = new StringBuilder(value < 0 ? "-" : "");
    for (int i = 0; i < digits.length(); i++) {
      text.append(i > 0 && (digits.length() - i) % 3 == 0 ? "." : "").append(digits.charAt(i));
    }
    return text.toString();
  }

  /** Golden coin with a size of 14 pixels. */
  protected void coin(float x, float y, boolean turning) {
    this.p.part(COIN, turning ? (int) (this.time / 70 % 8) : 0, 0, x, y);
  }

  /** Shine around a point. */
  protected void glow(float x, float y, float size, int color) {
    this.p.part(GLOW, 0, 0, x - size / 2.0F, y - size / 2.0F, size / 64.0F, color);
  }

  protected static int alpha(int color, float part) {
    return Math.round(Math.max(0.0F, Math.min(1.0F, part)) * 255) << 24 | color & 0xFFFFFF;
  }

  /** Moves from 0 to 1 and back. */
  protected float pulse(long length, float shift) {
    return this.host.moving() ? 0.5F + 0.5F * (float) Math.sin((double) (this.time % length) / length * Math.PI * 2 + shift) : 0.7F;
  }

  protected void button(float[] slot, ProfilePalette.Tones tones, String label) {
    this.p.button(slot, tones, this.hovered(slot));
    if (label != null) {
      this.p.centered(label, slot[0], slot[1], slot[2], slot[3], WHITE, this.p.fitText(label, slot[2] - 5, 1.0F));
    }
  }

  /** Buttons in a row or a table of which one is chosen. All of them have the same font size, so a long word makes the others smaller, too. */
  protected void choices(IntFunction<float[]> slots, List<String> labels, int chosen) {
    float scale = 1.0F;
    for (int i = 0; i < labels.size(); i++) {
      scale = this.p.textWidth(labels.get(i), 1.0F) > slots.apply(i)[2] - 4 ? SMALL : scale;
    }
    for (int i = 0; i < labels.size(); i++) {
      float[] slot = slots.apply(i);
      this.p.button(slot, i == chosen ? CHOSEN : this.theme.button(), this.hovered(slot));
      this.p.centered(labels.get(i), slot[0], slot[1], slot[2], slot[3], i == chosen ? 0xFFFFFBE0 : 0xFFE4DCD0, scale);
    }
  }

  /** Dark panel on which everybody can read. */
  protected void panel(float[] slot) {
    this.p.rect(slot[0] + 2, slot[1] + 2, slot[2], slot[3], 0x60000000);
    this.p.card(slot, this.theme.cardRim(), this.theme.cardFill());
    this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, 1, this.theme.button().light());
  }

  /** Bar that is filled up to a part. */
  protected void bar(float x, float y, float width, float height, float part, int color) {
    this.p.card(new float[] {x, y, width, height}, this.theme.cardRim(), 0xFF0C0E16);
    float full = (width - 2) * Math.max(0.0F, Math.min(1.0F, part));
    this.p.rect(x + 1, y + 1, full, height - 2, color);
    this.p.rect(x + 1, y + 1, full, 1, 0x80FFFFFF);
  }

  /** Text over several lines. Returns the place below it. */
  protected float paragraph(String text, float x, float y, float width, int color, float scale) {
    float line = scale < 0.9F ? 8.0F : 10.0F;
    for (String part : TextWrap.wrap(text, width, piece -> this.p.textWidth(piece, scale))) {
      this.p.text(part, x, y, color, scale);
      y += line;
    }
    return y;
  }

  /** Explains what is under the mouse. */
  protected void explain(float[] slot, String text) {
    if (this.hovered(slot)) {
      this.tip = text;
      this.tipSlot = slot;
    }
  }

  private void drawTip() {
    String[] lines = this.tip.split("\n");
    float width = 0.0F;
    for (String line : lines) {
      width = Math.max(width, this.p.textWidth(line, 1.0F));
    }
    float w = width + 12;
    float h = lines.length * 10 + 6;
    float x = Math.max(X + 2, Math.min(X + W - w - 2, this.tipSlot[0] + (this.tipSlot[2] - w) / 2.0F));
    float y = this.tipSlot[1] - h - 3 < Y + 18 ? this.tipSlot[1] + this.tipSlot[3] + 3 : this.tipSlot[1] - h - 3;
    this.p.card(new float[] {x, y, w, h}, this.theme.button().light(), 0xF0101420);
    for (int i = 0; i < lines.length; i++) {
      this.p.centered(lines[i], x, y + 3 + i * 10, w, 10, i == 0 ? WHITE : MUTED, 1.0F);
    }
  }

  // --- festivals ---

  /** The day that counts: today, or the one of a preview. */
  protected LocalDate festivalDay() {
    Extras extras = this.extras();
    return extras == null ? this.host.day() : extras.festivalDay(this.host.day());
  }

  protected boolean trying() {
    return this.extras() != null && this.extras().trying();
  }

  /** Tells when a festival comes back, and what belongs to it. */
  protected void pause(Festival festival, String key) {
    LocalDate day = this.festivalDay();
    LocalDate next = festival.season().next(day);
    float[] slot = {84, 92, 270, 104};
    this.p.rect(X, Y, W, H, 0x66060A18);
    this.panel(slot);
    this.p.centered(this.text("event." + key + ".pause"), slot[0] + 4, slot[1] + 8, slot[2] - 8, 10, GOLD, 1.0F);
    this.p.centered(this.text("event.next", DATE.format(next), DATE.format(festival.season().nextEnd(day))), slot[0] + 4, slot[1] + 22, slot[2] - 8, 10, WHITE, 1.0F);
    this.p.centered(this.text("event.days", ChronoUnit.DAYS.between(day, next)), slot[0] + 4, slot[1] + 34, slot[2] - 8, 10, MUTED, 1.0F);
    List<Present> items = festival.items();
    float x = slot[0] + (slot[2] - items.size() * 58) / 2.0F;
    for (Present present : items) {
      ShopItem item = present.item();
      if (present.catalog() == Catalog.FRAMES) {
        this.p.texture("thumb_" + item.id() + ".png", x + 7, slot[1] + 52, 44, 28);
      } else {
        this.p.texture("still_" + item.id() + ".png", x + 9, slot[1] + 44, 40, 40);
      }
      String name = this.text((present.catalog() == Catalog.FRAMES ? "frame." : "decoration.") + item.id());
      this.p.centered(name, x, slot[1] + 86, 58, 9, MUTED, SMALL);
      x += 58;
    }
  }

  /** Whether an action worked. Otherwise, the player gets to know why. */
  protected boolean worked(ActionResult result) {
    if (!result.ok) {
      this.host.say(this.host.problem(result), true);
    }
    return result.ok;
  }

  // --- coins that fly to the others ---

  /** @param born moment at which the coin starts to rise */
  private record Flight(float x, float y, int coins, long born) {
  }

  private static final long RISE_MS = 500L;
  private static final long STAY_MS = 1_000L;
  private static final long FLY_MS = 1_550L;
  private final List<Flight> flights = new ArrayList<>();

  /** A coin rises, shows how much it is worth, and flies to the balance. */
  protected void reward(float x, float y, int coins, long delay) {
    if (this.host.moving()) {
      this.flights.add(new Flight(x, y, coins, this.time + delay));
    }
  }

  protected void drawFlights() {
    this.flights.removeIf(flight -> this.time - flight.born >= FLY_MS);
    for (Flight flight : this.flights) {
      long age = this.time - flight.born;
      if (age < 0) {
        continue;
      }
      float up = 1.0F - (float) Math.pow(1.0F - Math.min(1.0F, age / (float) RISE_MS), 3);
      float x = flight.x;
      float y = flight.y - up * 26.0F;
      float fly = Math.max(0.0F, (age - STAY_MS) / (float) (FLY_MS - STAY_MS));
      fly = fly * fly;
      x += (COINS[0] + 8 - x) * fly;
      y += (COINS[1] + 8 - y) * fly;
      this.glow(x, y, 44 - 16 * fly, alpha(0xFFE07A, 0.75F));
      for (int i = 0; i < 3 && fly > 0.0F; i++) {
        this.p.rect(x - 1 + (i - 1) * 4, y + 6 + i * 3, 2, 2, alpha(0xFFE894, 0.8F - i * 0.2F));
      }
      this.coin(x - 7, y - 7, true);
      if (fly == 0.0F && up > 0.6F) {
        String label = "+" + flight.coins;
        this.p.rect(x + 7, y - 6, this.p.textWidth(label, 1.0F) + 6, 12, 0xC0201008);
        this.p.text(label, x + 10, y - 4, GOLD, 1.0F);
      }
    }
  }
}
