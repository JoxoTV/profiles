package net.crossprofiles.preview;

import net.crossprofiles.core.shared.News;
import java.util.ArrayList;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Viewer;
import net.crossprofiles.core.shared.Pet;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.MenuItem;
import net.crossprofiles.core.ui.page.BadgesPage;
import net.crossprofiles.core.ui.page.CardPage;
import net.crossprofiles.core.ui.page.ChristmasPage;
import net.crossprofiles.core.ui.page.EasterPage;
import net.crossprofiles.core.ui.page.EventsPage;
import net.crossprofiles.core.ui.page.GardenPage;
import net.crossprofiles.core.ui.page.MarketPage;
import net.crossprofiles.core.ui.page.MenuPage;
import net.crossprofiles.core.ui.page.MuseumPage;
import net.crossprofiles.core.ui.page.NewYearPage;
import net.crossprofiles.core.ui.page.PageHost;
import net.crossprofiles.core.ui.page.NewsPage;
import net.crossprofiles.core.ui.page.PetPage;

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
    List<String> languages = List.of("de_de", "en_us", "tr_tr", "pl_pl", "fr_fr", "es_es", "da_dk", "sv_se", "nl_nl", "pt_br");
    // While somebody draws, one language is enough and much faster.
    for (String language : "quick".equals(System.getProperty("pages")) ? languages.subList(0, 1) : languages) {
      PagePreview preview = new PagePreview(assets, language, out);
      preview.festivals(language.equals("de_de"));
      preview.pets(language.equals("de_de"));
      preview.lists();
      preview.garden(language.equals("de_de"));
      preview.museum();
      preview.news();
      preview.tours();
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

  private void pets(boolean all) throws IOException {
    Host host = new Host(LocalDate.of(2026, 12, 27));
    this.save(new PetPage(host), "pets_first", START, 300, 90);
    host.act("pet.get", "fox", result -> {
    });
    host.extras.pet = "fox";
    host.extras.play(Pet.points(28));
    host.act("pet.name", "fox:Flitzi", result -> {
    });
    host.act("pet.item", "fox:glasses", result -> {
    });
    PetPage page = new PetPage(host);
    this.save(page, "pets_info", START, 0, 0);
    page.click(280, 62);
    this.save(page, "pets_look", START, 300, 200);
    page.click(322, 62);
    this.save(page, "pets_feats", START, 0, 0);
    page.click(365, 62);
    this.save(page, "pets_kinds", START, 0, 0);
    host.coins = 9_000;
    page.click(300, 200);
    page.click(300, 240);
    this.save(page, "pets_question", START, 0, 0);
    if (!all) {
      return;
    }
    host.memory.put("stage.fox", "young");
    PetPage evolving = new PetPage(host);
    this.draw(evolving, START, 0, 0);
    for (int i = 0; i < 4; i++) {
      this.save(evolving, "pets_evolve" + i, START + 700 + i * 700L, 0, 0);
    }
    Host other = new Host(LocalDate.of(2026, 12, 27));
    int i = 0;
    for (String kind : List.of("dragon", "ghost", "snail", "turtle", "octopus", "bat", "bee", "frog", "cat")) {
      other.extras.pets.clear();
      other.act("pet.get", kind, result -> {
      });
      other.extras.play(Pet.points(new int[] {50, 40, 25, 10, 1, 45, 30, 12, 50}[i]));
      other.own = i % 2 == 1;
      other.profile.viewer = new Viewer();
      other.profile.viewer.company = host.extras.company();
      PetPage look = new PetPage(other);
      this.draw(look, START, 0, 0);
      look.click(130, 170);
      this.save(look, "pets_" + kind, START + 320, 0, 0);
      i++;
    }
  }

  private void lists() throws IOException {
    Host host = new Host(LocalDate.of(2026, 12, 12));
    host.extras.festivals.put("christmas-2026", new java.util.ArrayList<>(List.of(1, 2, 3, 5)));
    host.extras.places = new java.util.ArrayList<>(Extras.PLACES.subList(0, 11));
    host.extras.met = new java.util.ArrayList<>(List.of("cat", "bee", "fox"));
    host.profile.badges = List.of("og", "beta", "flame", "veteran3", "favorite2", "petfriend");
    host.profile.rep = 640;
    host.profile.given = 7;
    host.profile.playtimeSeconds = 130 * 3600;
    this.save(new MenuPage(host, item -> {
    }, java.util.EnumSet.of(MenuItem.EVENTS, MenuItem.NEWS)), "menu", START, 90, 90);
    this.save(new EventsPage(host, festival -> {
    }), "events", START, 0, 0);
    this.save(new BadgesPage(host), "badges", START, 0, 0);
    BadgesPage badges = new BadgesPage(host);
    this.draw(badges, START, 0, 0);
    this.save(badges, "badges_compass", START, 105, 130);
  }

  private void garden(boolean all) throws IOException {
    Host fresh = new Host(LocalDate.of(2027, 5, 12));
    this.save(new GardenPage(fresh, () -> LocalDateTime.of(2027, 5, 12, 14, 0)), "garden_new", START, 0, 0);
    Host host = new Host(LocalDate.of(2027, 5, 12));
    host.extras.garden.care = 7_000;
    host.extras.garden.money = 99_999;
    host.extras.garden.fields = 4;
    for (int place = 0; place < 64; place++) {
      if (!host.extras.garden.open(place) && place != 11 && place != 27) {
        host.extras.garden.open.add(place);
      }
    }
    String[] seeds = {"rose", "lavender", "strawberry", "daffodil", "sunflower", "hydrangea", "orchid", "pumpkin", "moonflower", "starflower", "rainbow_rose", null, "apple", "cherry_tree", "birch", "willow",
        "tomato", "pineapple", "melon", "cactus", "bamboo", "hibiscus", "eggplant", "chili", "paradise", "flytrap", "raspberry", null, "palm", "orange", "lemon", "jungle",
        "wheat", "wheat", "corn", "corn", "wheat", "wheat", "cabbage", "carrot", "cabbage", "carrot", "cabbage", "carrot", "maple", "chestnut", "golden_tree", "apple",
        "tulip", "tulip", "poppy", "daisy", "peony", "dahlia", "iris", "lily", "gerbera", "cornflower", "marigold", "pansy", "frost_tree", "jacaranda", "rainbow_tree", "acacia"};
    for (int i = 0; i < seeds.length; i++) {
      if (seeds[i] != null) {
        host.act("garden.plant", i + ":" + seeds[i], result -> {
        });
        host.extras.garden.at(i).growth = i == 2 ? 20 : i == 3 ? 100 : i == 14 ? 150 : 9_000;
      }
    }
    host.act("pet.get", "cat", result -> {
    });
    host.extras.garden.money = 1_240;
    host.extras.garden.things.addAll(List.of("gnome", "lanterns", "bench", "birdhouse", "flamingo", "beehive", "fountain", "scarecrow", "arch", "statue"));
    host.memory.putAll(Map.of("grown.vines", "yes", "grown.butterflies", "yes", "grown.blossoms", "yes"));
    GardenPage page = new GardenPage(host, () -> LocalDateTime.of(2027, 5, 12, 14, 0));
    this.save(page, "garden", START, 250, 32);
    page.click(114, 38);
    this.save(page, "garden_park", START, 0, 0);
    page.click(324, 38);
    page.click(324, 38);
    this.save(page, "garden_glass", START, 0, 0);
    page.click(324, 38);
    this.save(page, "garden_mill", START, 0, 0);
    page.click(324, 38);
    this.save(page, "garden_farm", START, 0, 0);
    this.market(host);
    page = new GardenPage(host, () -> LocalDateTime.of(2027, 5, 12, 14, 0));
    host.extras.garden.fields = 1;
    page.click(358, 230);
    this.save(page, "garden_place", START, 0, 0);
    page.click(5, 5);
    host.extras.garden.plants.remove("0");
    host.extras.garden.care = 420;
    page.click(75, 186);
    this.save(page, "garden_seeds", START, 230, 130);
    page.scroll(3);
    this.save(page, "garden_seeds_more", START, 0, 0);
    page.click(5, 5);
    page.click(190, 186);
    this.save(page, "garden_plant", START, 0, 0);
    page.click(5, 5);
    page.click(324, 38);
    this.save(page, "garden_offer", START, 0, 0);
    if (!all) {
      return;
    }
    page.click(270, 155);
    page.click(100, 57);
    this.save(page, "garden_water", START + 1_100, 0, 0);
    page.click(180, 57);
    this.save(page, "garden_harvest", START + 9_000, 0, 0);
    this.draw(page, START + 9_300, 0, 0);
    this.save(page, "garden_replant", START + 9_500, 0, 0);
    page.click(180, 57);
    for (int i = 0; i < 16; i++) {
      if (host.extras.garden.at(i) != null) {
        host.extras.garden.at(i).growth = 9_000;
      }
    }
    int month = 0;
    for (LocalDate day : List.of(LocalDate.of(2027, 7, 12), LocalDate.of(2026, 10, 12), LocalDate.of(2027, 1, 12))) {
      Host later = new Host(day);
      later.extras.garden = host.extras.garden;
      later.extras.pets.putAll(host.extras.pets);
      later.extras.pet = "cat";
      later.memory.putAll(host.memory);
      later.memory.put("frost", "x");
      int hour = month == 0 ? 22 : 12;
      this.save(new GardenPage(later, () -> LocalDateTime.of(2027, 7, 12, hour, 0)), "garden_" + new String[] {"night", "autumn", "winter"}[month++], START, 0, 0);
    }
  }

  private void market(Host host) throws IOException {
    this.save(new MarketPage(host, MarketPage.Tab.SELL), "market_empty", START, 0, 0);
    host.extras.garden.barn.putAll(Map.of("rose", 15, "apple", 5, "lavender", 10, "pumpkin", 5, "sunflower", 25, "rainbow_rose", 5, "wheat", 40));
    this.save(new MarketPage(host, MarketPage.Tab.SELL), "market", START, 90, 120);
    this.save(new MarketPage(host, MarketPage.Tab.CANS), "market_cans", START, 0, 0);
    this.save(new MarketPage(host, MarketPage.Tab.THINGS), "market_things", START, 0, 0);
    host.extras.garden.fields = 2;
    this.save(new MarketPage(host, MarketPage.Tab.FIELDS), "market_fields", START, 0, 0);
    host.extras.garden.fields = 4;
  }

  /** Every step that explains the garden, the animals, and the museum. */
  private void tours() throws IOException {
    for (String key : List.of("garden", "pets", "museum")) {
      Host host = new Host(LocalDate.of(2027, 5, 12));
      host.memory.remove("tour." + key);
      host.act("pet.get", "cat", result -> {
      });
      CardPage page = key.equals("garden") ? new GardenPage(host, () -> LocalDateTime.of(2027, 5, 12, 14, 0)) : key.equals("pets") ? new PetPage(host) : new MuseumPage(host);
      int step = 0;
      do {
        step++;
        this.draw(page, START + step * 10_000L, 0, 0);
        this.save(page, "tour_" + key + step, START + step * 10_000L + 900, 0, 0);
      } while (page.goesOn() && step < (key.equals("museum") ? 5 : 6));
    }
  }

  /** These posts only show how the page looks. */
  private void news() throws IOException {
    Host host = new Host(LocalDate.of(2026, 12, 27));
    List<News.Post> posts = new ArrayList<>();
    String[][] words = {{"updates", "update"}, {"events", "christmas"}, {"development", "garden"}, {"announcements", "frames"}, {"behind", "team"}, {"events", "new_year"}, {"updates", "pets"}, {"updates", "badges"}, {"updates", "museum"}, {"updates", "market"}, {"events", "easter"}};
    for (int i = 0; i < words.length; i++) {
      News.Post post = new News.Post();
      post.id = "example-" + i;
      post.category = words[i][0];
      post.picture = words[i][1];
      post.author = "JoxoTV";
      post.date = "2026-12-" + (27 - i);
      post.title = host.text("profiles.menu.item.news") + " " + (i + 1);
      post.summary = host.text("profiles.intro.4.text");
      post.text = "# " + host.text("profiles.intro.4.title") + "\n" + host.text("profiles.intro.1.text") + "\n- " + host.text("profiles.menu.info.pets") + "\n- " + host.text("profiles.menu.info.garden") + "\n\n# " + host.text("profiles.intro.3.title") + "\n" + host.text("profiles.intro.3.text")
          + "\n" + host.text("profiles.intro.2.text") + "\n- " + host.text("profiles.menu.info.museum");
      posts.add(post);
    }
    host.memory.put("news", "example-2,example-4");
    NewsPage page = new NewsPage(host, () -> posts, address -> {
    });
    this.save(page, "news", START, 200, 100);
    page.scroll(9);
    this.save(page, "news_more", START, 0, 0);
    page.scroll(-9);
    page.click(200, 100);
    this.save(page, "news_post", START, 0, 0);
    this.save(new NewsPage(host, List::of, address -> {
    }), "news_empty", START, 0, 0);
  }

  private void museum() throws IOException {
    Host host = new Host(LocalDate.of(2026, 12, 27));
    this.save(new MuseumPage(host), "museum_empty", START, 0, 0);
    host.profile.badges = List.of("og", "beta", "flame");
    host.profile.badgeDates = Map.of("og", 1_795_000_000_000L, "beta", 1_796_000_000_000L);
    host.profile.ownedFrames = List.of("default_gray", "stone", "nether", "fireworks");
    host.profile.ownedDecorations = List.of("none", "cat", "santa", "dragon", "clouds");
    host.extras.firstItem = "decorations/cat";
    host.extras.moments.putAll(Map.of("opened", 1_795_000_000_000L, "purchase", 1_795_300_000_000L, "pet", 1_798_300_000_000L, "coins_1000", 1_797_000_000_000L));
    host.extras.firstLook = "nether/clouds";
    host.extras.firstLookOn = "2026-11-19";
    host.extras.favorites.put("decoration", "dragon");
    MuseumPage page = new MuseumPage(host);
    this.save(page, "museum", START, 0, 0);
    page.click(310, 180);
    this.save(page, "museum_detail", START, 0, 0);
    page.click(205, 130);
    page.click(5, 5);
    page.scroll(1);
    this.save(page, "museum_second", START, 175, 180);
    page.scroll(1);
    this.save(page, "museum_moments", START, 0, 0);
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
    private boolean own = true;
    private final Map<String, String> memory = new HashMap<>(Map.of("tour.garden", "yes", "tour.pets", "yes", "tour.museum", "yes"));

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
      return this.own;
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
    public String recall(String key) {
      return this.memory.getOrDefault(key, "");
    }

    @Override
    public void remember(String key, String value) {
      this.memory.put(key, value);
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
      result.extras = this.extras;
      done.accept(result);
    }

    @Override
    public void visit(boolean water, Consumer<ActionResult> done) {
      Extras me = new Extras();
      Extras.Result outcome = water ? me.help(this.extras, "Alex", this.day) : me.stroke(this.extras, "0", this.day);
      if (!outcome.ok()) {
        throw new IllegalStateException(outcome.error());
      }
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
