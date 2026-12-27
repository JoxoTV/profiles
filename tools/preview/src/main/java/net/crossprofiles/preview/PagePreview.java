package net.crossprofiles.preview;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.page.CardPage;
import net.crossprofiles.core.ui.page.ChristmasPage;
import net.crossprofiles.core.ui.page.EasterPage;
import net.crossprofiles.core.ui.page.NewYearPage;
import net.crossprofiles.core.ui.page.PageHost;

/** Renders the pages that open instead of the card. They work here in the same way as in the game, only without a server. */
public final class PagePreview {

  private static final int GUI_SCALE = 3;
  private static final long START = 1_000_000L;

  private final Assets assets;
  private final Map<String, String> texts;
  private final File out;
  private final String prefix;

  private PagePreview(Assets assets, String language, File out) throws IOException {
    this.assets = assets;
    this.texts = assets.texts(language);
    this.out = out;
    this.prefix = language.equals("de_de") ? "page_" : "page_" + language.substring(0, 2) + "_";
  }

  public static void main(String[] args) throws IOException {
    Assets assets = new Assets(Path.of(args[0]), Path.of(args[1]));
    File out = Files.createDirectories(Path.of(args[2])).toFile();
    for (String language : List.of("de_de", "en_us", "tr_tr", "pl_pl", "fr_fr", "es_es", "da_dk", "sv_se", "nl_nl", "pt_br")) {
      PagePreview preview = new PagePreview(assets, language, out);
      preview.festivals(language.equals("de_de"));
    }
  }

  private void festivals(boolean all) throws IOException {
    Host december = new Host(LocalDate.of(2026, 12, 9));
    ChristmasPage calendar = new ChristmasPage(december);
    december.extras.festivals.put("christmas-2026", new java.util.ArrayList<>(List.of(1, 2, 3, 5, 6, 8)));
    this.save(calendar, "christmas", START, 240, 150);
    if (all) {
      Host opening = new Host(LocalDate.of(2026, 12, 24));
      opening.extras.festivals.put("christmas-2026", new java.util.ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)));
      ChristmasPage last = new ChristmasPage(opening);
      this.draw(last, START, 219, 150);
      last.click(219, 150);
      for (int i = 0; i < 6; i++) {
        this.save(last, "christmas_open" + i, START + 120 + i * 260L, 219, 150);
      }
    }
    this.save(new ChristmasPage(new Host(LocalDate.of(2027, 3, 1))), "christmas_pause", START, 0, 0);

    Host night = new Host(LocalDate.of(2026, 12, 31));
    NewYearPage fireworks = new NewYearPage(night, () -> LocalDateTime.of(2026, 12, 31, 21, 47, 13));
    for (long time = START; time < START + 6_000L; time += 100L) {
      this.draw(fireworks, time, 240, 120);
    }
    this.save(fireworks, "new_year", START + 6_000L, 240, 120);
    if (all) {
      fireworks.click(219, 240);
      for (long time = START + 6_000L; time < START + 9_000L; time += 60L) {
        this.draw(fireworks, time, 240, 120);
      }
      this.save(fireworks, "new_year_show", START + 9_000L, 240, 120);
    }
    this.save(new NewYearPage(new Host(LocalDate.of(2027, 1, 1)), () -> LocalDateTime.of(2027, 1, 1, 0, 10)), "new_year_happy", START, 0, 0);
    this.save(new NewYearPage(new Host(LocalDate.of(2027, 1, 9)), () -> LocalDateTime.of(2027, 1, 9, 0, 10)), "new_year_pause", START, 0, 0);

    Host spring = new Host(LocalDate.of(2027, 3, 20));
    spring.extras.festivals.put("easter-2027", new java.util.ArrayList<>(List.of(4, 5)));
    EasterPage eggs = new EasterPage(spring);
    this.save(eggs, "easter", START, 238, 220);
    if (all) {
      eggs.click(238, 224);
      this.save(eggs, "easter_open", START + 650, 238, 224);
    }
    this.save(new EasterPage(new Host(LocalDate.of(2027, 7, 1))), "easter_pause", START, 0, 0);
  }

  private void draw(CardPage page, long time, float x, float y) {
    this.image(page, time, x, y);
  }

  private void save(CardPage page, String name, long time, float x, float y) throws IOException {
    ImageIO.write(this.image(page, time, x, y), "png", new File(this.out, this.prefix + name + ".png"));
  }

  private BufferedImage image(CardPage page, long time, float x, float y) {
    int width = (int) GuiSlots.CANVAS_W * GUI_SCALE;
    int height = (int) GuiSlots.CANVAS_H * GUI_SCALE;
    BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    g.setColor(new Color(0x2C3440));
    g.fillRect(0, 0, width, height);
    page.draw(new Painter(new ImageSurface(g, this.assets, GUI_SCALE), 0, 0, 1.0F, GUI_SCALE), x, y, time);
    return image;
  }

  /** Uses the rules of the addon directly, so a click changes the page like it does in the game. */
  private final class Host implements PageHost {

    private final Profile profile = new Profile();
    private final Extras extras = new Extras();
    private final LocalDate day;
    private int coins = 1_250;

    private Host(LocalDate day) {
      this.day = day;
      this.profile.username = "JoxoTV";
      this.profile.uuid = "0";
      this.profile.extras = this.extras;
    }

    @Override
    public String text(String key, Object... arguments) {
      if (!PagePreview.this.texts.containsKey(key)) {
        throw new IllegalArgumentException("missing text " + key);
      }
      return String.format(PagePreview.this.texts.get(key), arguments);
    }

    @Override
    public Profile profile() {
      return this.profile;
    }

    @Override
    public boolean own() {
      return true;
    }

    @Override
    public String name() {
      return this.profile.username;
    }

    @Override
    public int coins() {
      return this.coins;
    }

    @Override
    public LocalDate day() {
      return this.day;
    }

    @Override
    public boolean moving() {
      return true;
    }

    @Override
    public void act(String action, String value, Consumer<ActionResult> done) {
      Extras.Result outcome = this.extras.act(action, value, new Extras.Turn(this.day, START, this.coins, false));
      if (!outcome.ok()) {
        throw new IllegalStateException(action + " " + value + ": " + outcome.error());
      }
      this.coins += outcome.coins();
      ActionResult result = ActionResult.done();
      result.earned = outcome.coins();
      done.accept(result);
    }

    @Override
    public void visit(boolean water, Consumer<ActionResult> done) {
      done.accept(ActionResult.done());
    }

    @Override
    public void open(CardPage page) {
    }

    @Override
    public void back() {
    }

    @Override
    public void close() {
    }

    @Override
    public void play(Sound sound) {
    }

    @Override
    public String problem(ActionResult result) {
      return result.error;
    }

    @Override
    public void say(String message, boolean bad) {
    }
  }
}
