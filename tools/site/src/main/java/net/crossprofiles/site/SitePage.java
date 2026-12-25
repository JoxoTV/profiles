package net.crossprofiles.site;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.ProfileLinks;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;

/** One language of the website. */
final class SitePage {

  private static final String FIRST_FRAME = "mossy_forest";
  private static final String FIRST_DECORATION = "kasa";
  private static final int TEAM_PLACES = 3;
  private static final int CLOUDS = 7;
  /** Leaves, petals, bees, or stars. The chosen frame decides which ones. */
  private static final int MOTES = 16;

  private final SiteTexts site;
  private final Map<String, String> addon;
  private final List<Team.Member> team;
  /** Changes with the style, so no browser mixes a new page with an old style. */
  private static final String STYLE_VERSION = Integer.toHexString(SiteStyle.CSS.hashCode());

  private final String root;
  private final boolean german;
  private final StringBuilder html = new StringBuilder();

  /**
   * @param addon texts of the addon in the same language
   * @param root way from this page to the main folder
   */
  SitePage(SiteTexts site, Map<String, String> addon, List<Team.Member> team, String root) {
    this.site = site;
    this.addon = addon;
    this.team = team;
    this.root = root;
    this.german = site.language().equals("de");
  }

  String html() {
    this.head();
    this.hero();
    this.about();
    this.coins();
    this.badges();
    this.ranks();
    this.emojis();
    this.team();
    this.apply();
    this.commands();
    this.install();
    this.contact();
    this.foot();
    return this.html.toString();
  }

  // --- frame of the page ---

  private void head() {
    this.add("""
        <!DOCTYPE html>
        <html lang="%s">
        <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>%s</title>
        <meta name="description" content="%s">
        <meta property="og:title" content="%s">
        <meta property="og:description" content="%s">
        <meta property="og:image" content="%simg/thumbnail.png">
        <link rel="icon" href="%simg/logo.png">
        <link rel="stylesheet" href="%sstyle.css?v=%s">
        </head>
        <body>
        """, this.site.language(), this.text("title"), this.text("intro"), this.text("title"), this.text("intro"), ProfileLinks.WEBSITE, this.root, this.root, STYLE_VERSION);
    this.add("<div class=\"sky\" aria-hidden=\"true\">\n<b class=\"sun\"></b><b class=\"land mountains\"></b><b class=\"land hills\"></b><b class=\"land trees\"></b>\n");
    for (int i = 0; i < CLOUDS; i++) {
      this.add("<i class=\"cloud\"></i>");
    }
    for (int i = 0; i < MOTES; i++) {
      this.add("<i class=\"mote\"></i>");
    }
    this.add("\n</div>\n<header>\n<div class=\"bar\">\n<a class=\"brand\" href=\"#top\"><img src=\"%simg/logo.png\" alt=\"\" width=\"48\" height=\"48\">Profiles</a>\n<nav>\n", this.root);
    for (String section : List.of("about", "badges", "ranks", "emojis", "team", "apply")) {
      this.add("<a href=\"#%s\">%s</a>\n", section, this.text(section));
    }
    this.add("</nav>\n<a class=\"button\" href=\"%s\">Discord</a>\n<a class=\"language\" href=\"%s\" lang=\"%s\">%s</a>\n</div>\n</header>\n<main id=\"top\">\n",
        ProfileLinks.DISCORD, this.german ? "en/" : "../", this.german ? "en" : "de", this.site.other());
  }

  private void foot() {
    this.add("""
        </main>
        <footer>
        <div class="ground"></div>
        <div class="soil">
        <p>%s</p>
        <p><a href="%s">GitHub</a> <a href="%s">Discord</a> <a href="%sfont/LICENSE.txt">Jersey 10 (OFL)</a></p>
        </div>
        </footer>
        <script>
        // Pixel rockets fly up from the ground and burst at the top. Every pixel of the canvas is four pixels big.
        function fireworks(sky) {
          var size = 4;
          var canvas = document.createElement('canvas');
          canvas.className = 'fireworks';
          sky.appendChild(canvas);
          document.body.classList.add('night');
          var pen = canvas.getContext('2d');
          var colors = [['#fff6c0', '#ffc83c', '#e8791c'], ['#ffe0ec', '#ff6c9c', '#c42c64'], ['#dcfaff', '#4cc8f0', '#2470c8'], ['#e8ffd0', '#7cdc48', '#2c8c34'], ['#f2e0ff', '#b470f4', '#6c34b4']];
          var rockets = [];
          var sparks = [];
          var begin = performance.now();
          var next = begin + 400;
          var before = begin;
          var fit = function () { canvas.width = Math.ceil(innerWidth / size); canvas.height = Math.ceil(innerHeight / size); };
          fit();
          addEventListener('resize', fit);
          var dot = function (x, y, wide, color) { pen.fillStyle = color; pen.fillRect(Math.round(x), Math.round(y), wide, wide); };
          var burst = function (rocket) {
            var kind = Math.floor(Math.random() * 3);
            var count = kind === 1 ? 40 : 90;
            for (var i = 0; i < count; i++) {
              var angle = i / count * Math.PI * 2;
              // A ball, a ring, or a star with five points.
              var speed = kind === 0 ? 10 + Math.random() * 50 : kind === 1 ? 54 : (24 + 36 * Math.abs(Math.cos(angle * 2.5))) * (i %% 2 ? 1 : .6);
              sparks.push({ x: rocket.x, y: rocket.y, vx: Math.cos(angle) * speed, vy: Math.sin(angle) * speed, age: 0, life: 1.4 + Math.random() * .9, colors: rocket.colors });
            }
          };
          var draw = function (time) {
            var step = Math.min(.05, (time - before) / 1000);
            before = time;
            // Rockets start for 20 seconds, and three of them fly together at the end.
            if (time > next && time < begin + 20000) {
              var many = time > begin + 17000 ? 3 : 1;
              for (var i = 0; i < many; i++) {
                rockets.push({ x: canvas.width * (.06 + Math.random() * .88), y: canvas.height, goal: canvas.height * (.1 + Math.random() * .4), sway: Math.random() * 6, colors: colors[Math.floor(Math.random() * colors.length)] });
              }
              next = time + 250 + Math.random() * 450;
            }
            pen.clearRect(0, 0, canvas.width, canvas.height);
            rockets = rockets.filter(function (rocket) {
              rocket.y -= step * (30 + (rocket.y - rocket.goal) * 1.3);
              var x = rocket.x + Math.sin(rocket.y / 9 + rocket.sway);
              dot(x, rocket.y, 2, '#ffffff');
              dot(x, rocket.y + 2, 2, rocket.colors[1]);
              for (var i = 0; i < 7; i++) { if (Math.random() < .7) { dot(x + Math.random() * 2, rocket.y + 4 + i * 1.6, 1, i < 3 ? '#ffd85c' : '#f08a28'); } }
              if (rocket.y > rocket.goal + 1) { return true; }
              burst(rocket);
              return false;
            });
            sparks = sparks.filter(function (spark) {
              spark.age += step;
              spark.vx *= 1 - step * 1.4;
              spark.vy = spark.vy * (1 - step * 1.4) + step * 14;
              spark.x += spark.vx * step;
              spark.y += spark.vy * step;
              var part = spark.age / spark.life;
              // Old sparks twinkle before they are gone.
              if (part < .7 || Math.random() < .5) { dot(spark.x, spark.y, part < .6 ? 2 : 1, spark.colors[Math.min(2, Math.floor(part * 3))]); }
              return part < 1;
            });
            if (time < begin + 20000 || rockets.length || sparks.length) {
              requestAnimationFrame(draw);
            } else {
              canvas.remove();
              document.body.classList.remove('night');
            }
          };
          requestAnimationFrame(draw);
        }
        // Boxes hop in when they come into view, and the view sinks slowly from the sun to the ground.
        var calm = matchMedia('(prefers-reduced-motion: reduce)').matches;
        if (!calm && 'IntersectionObserver' in window) {
          document.documentElement.classList.add('lively');
          var seen = new IntersectionObserver(function (entries) {
            entries.forEach(function (entry) {
              if (entry.isIntersecting) { entry.target.classList.add('here'); seen.unobserve(entry.target); }
            });
          }, { rootMargin: '0px 0px -8%% 0px' });
          document.querySelectorAll('h2, .lead, .grid > li, .strip, .plate, .emoji, .part').forEach(function (box) { seen.observe(box); });
          var sky = document.querySelector('.sky');
          // One visit in ten starts with fireworks.
          if (Math.random() < .1 || location.hash === '#feuerwerk') { fireworks(sky); }
          var now = null;
          var running = false;
          var sink = function () {
            var way = document.documentElement.scrollHeight - innerHeight;
            var goal = way > 0 ? Math.min(1, Math.max(0, scrollY / way)) : 1;
            now = now === null || Math.abs(goal - now) < .0005 ? goal : now + (goal - now) * .07;
            sky.style.setProperty('--down', now.toFixed(4));
            sky.style.setProperty('--rise', document.querySelector('footer').offsetHeight - 100 + 'px');
            running = now !== goal;
            if (running) { requestAnimationFrame(sink); }
          };
          var start = function () { if (!running) { running = true; requestAnimationFrame(sink); } };
          addEventListener('scroll', start, { passive: true });
          addEventListener('resize', start);
          start();
        }
        document.addEventListener('click', function (event) {
          document.querySelectorAll('.drop[open]').forEach(function (menu) {
            if (!menu.contains(event.target)) { menu.open = false; }
          });
        });
        document.querySelectorAll('.emoji').forEach(function (button) {
          button.addEventListener('click', function () {
            var code = button.querySelector('code');
            var name = button.dataset.name;
            navigator.clipboard.writeText(name).then(function () {
              code.textContent = '%s';
              setTimeout(function () { code.textContent = name; }, 900);
            });
          });
        });
        </script>
        </body>
        </html>
        """, this.text("legal"), ProfileLinks.REPOSITORY, ProfileLinks.DISCORD, this.root, this.text("copied"));
  }

  // --- card to try out ---

  /** The card wears what somebody chooses below it. It works without any script. */
  private void hero() {
    this.add("""
        <section class="hero">
        <div class="pitch">
        <p class="soon">%s</p>
        <h1>%s</h1>
        <p>%s</p>
        <p class="buttons"><a class="button" href="%s">%s</a><a class="button quiet" href="%s">GitHub</a></p>
        </div>
        <div class="try">
        """, this.text("soon"), this.text("headline"), this.text("intro"), ProfileLinks.DISCORD, this.text("joinDiscord"), ProfileLinks.REPOSITORY);
    this.radios("frame", Catalog.FRAMES, FIRST_FRAME);
    this.radios("deco", Catalog.DECORATIONS, FIRST_DECORATION);
    // Every visit starts with another frame and decoration, and so with another background.
    this.add("""
        <script>
        ['frame', 'deco'].forEach(function (kind) {
          var all = Array.from(document.querySelectorAll('input[name=' + kind + ']')).filter(function (pick) { return pick.id !== 'deco-none'; });
          var last = null;
          try { last = localStorage.getItem(kind); } catch (blocked) { }
          var others = all.filter(function (pick) { return pick.id !== last; });
          var next = others[Math.floor(Math.random() * others.length)];
          next.checked = true;
          try { localStorage.setItem(kind, next.id); } catch (blocked) { }
        });
        </script>
        """);
    this.add("<div class=\"card\">\n");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.add("<img class=\"view frame-%s\" src=\"%simg/frame-%s.png\" alt=\"%s\">\n", file(frame.id()), this.root, file(frame.id()), this.name("frame", frame));
    }
    for (ShopItem decoration : Catalog.DECORATIONS.items()) {
      if (!isNone(decoration)) {
        this.add("<i class=\"view moves deco-%s\" style=\"background-image:url(%simg/deco_%s.png)\"></i>\n", file(decoration.id()), this.root, decoration.id());
      }
    }
    this.add("</div>\n<div class=\"drops\">\n");
    this.menu("frame", Catalog.FRAMES);
    this.menu("deco", Catalog.DECORATIONS);
    this.add("</div>\n</div>\n</section>\n");
  }

  /** Menu that opens below the card. Its button always shows what the card wears. */
  private void menu(String kind, Catalog catalog) {
    this.add("<details class=\"drop\" name=\"try\">\n<summary><small>%s</small>\n", this.text(kind + "Menu"));
    for (ShopItem item : catalog.items()) {
      this.add("<span class=\"now now-%s-%s\">%s%s</span>\n", kind, file(item.id()), this.picture(item, catalog), this.label(item, catalog));
    }
    this.add("</summary>\n<div class=\"picks %ss\">\n", kind);
    for (ShopItem item : catalog.items()) {
      this.add("<label for=\"%s-%s\">%s<span>%s</span></label>\n", kind, file(item.id()), this.picture(item, catalog), this.label(item, catalog));
    }
    this.add("</div>\n</details>\n");
  }

  private String label(ShopItem item, Catalog catalog) {
    return isNone(item) ? this.text("none") : this.name(catalog == Catalog.FRAMES ? "frame" : "decoration", item);
  }

  /** A small frame, or a head that wears the same moving picture as the big card. */
  private String picture(ShopItem item, Catalog catalog) {
    if (catalog == Catalog.FRAMES) {
      return "<img src=\"" + this.root + "img/thumb_" + item.id() + ".png\" alt=\"\">";
    }
    String moving = isNone(item) ? "" : "<i class=\"moves\" style=\"background-image:url(" + this.root + "img/deco_" + item.id() + ".png)\"></i>";
    return "<b class=\"mini\"><img src=\"" + this.root + "img/site-head.png\" alt=\"\">" + moving + "</b>";
  }

  private void radios(String kind, Catalog catalog, String first) {
    for (ShopItem item : catalog.items()) {
      this.add("<input type=\"radio\" autocomplete=\"off\" name=\"%s\" id=\"%s-%s\"%s>\n", kind, kind, file(item.id()), item.id().equals(first) ? " checked" : "");
    }
  }

  private static boolean isNone(ShopItem item) {
    return item.id().equals(Catalog.DECORATIONS.freeId());
  }

  // --- sections ---

  private void open(String id) {
    this.add("<section id=\"%s\">\n<h2>%s</h2>\n<p class=\"lead\">%s</p>\n", id, this.text(id), this.text(id + "Info"));
  }

  private void strip(String picture, String title, String info, String buttons) {
    this.add("<section class=\"strip\"><img src=\"%simg/%s\" alt=\"\" width=\"96\" height=\"96\"><div><h2>%s</h2><p>%s</p>%s</div></section>\n",
        this.root, picture, this.text(title), this.text(info), buttons);
  }

  /** What Profiles is, with the same pictures as on GitHub. */
  private void about() {
    this.open("about");
    this.add("<ul class=\"grid about\">\n");
    for (List<String> part : List.of(List.of("card", "1-profile"), List.of("shop", "4-shop"), List.of("visit", "5-comments"), List.of("write", "7-description"))) {
      this.add("<li><img loading=\"lazy\" src=\"%simg/%s.png\" alt=\"\" width=\"1920\" height=\"1080\"><h3>%s</h3><p>%s</p></li>\n",
          this.root, part.get(1), this.text("about." + part.get(0)), this.text("about." + part.get(0) + "Info"));
    }
    this.add("</ul>\n</section>\n");
  }

  private void coins() {
    this.strip("emoji-coin.gif", "coinsTitle", "coinsInfo", "");
  }

  private void badges() {
    this.open("badges");
    this.add("<ul class=\"grid badges\">\n");
    for (BadgeCatalog.Badge badge : BadgeCatalog.all()) {
      String rarity = badge.rarity().name().toLowerCase(Locale.ROOT);
      this.add("<li class=\"%s\"><img loading=\"lazy\" src=\"%simg/badge-%s.png\" alt=\"\"><div><h3>%s</h3><p class=\"rarity\">%s</p><p>%s</p></div></li>\n",
          rarity, this.root, badge.id(), this.addon("badge." + badge.id() + ".name"), this.addon("rarity." + rarity), this.text("badge." + badge.id()));
    }
    this.add("</ul>\n</section>\n");
  }

  private void ranks() {
    this.open("ranks");
    this.add("<ul class=\"plate ranks\">\n");
    for (String rank : RankCatalog.ALL) {
      this.add("<li>%s<span>%s</span></li>\n", this.sign(rank), this.text("rank." + rank));
    }
    this.add("</ul>\n</section>\n");
  }

  private String sign(String rank) {
    return "<img loading=\"lazy\" src=\"" + this.root + "img/" + RankCatalog.badgeFile(rank).replace('_', '-') + "\" alt=\"" + (rank.equals(RankCatalog.OWNER) ? "Founder" : rank) + "\">";
  }

  private void emojis() {
    this.open("emojis");
    this.emojis(false);
    this.add("<h3 class=\"part\">%s</h3>\n", this.text("moving"));
    this.emojis(true);
    this.add("</section>\n");
  }

  private void emojis(boolean moving) {
    this.add("<div class=\"emojis\">\n");
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      if (emoji.pictures() > 1 == moving) {
        String name = ":" + emoji.name() + ":";
        this.add("<button class=\"emoji\" type=\"button\" data-name=\"%s\"><img loading=\"lazy\" src=\"%simg/emoji-%s.gif\" alt=\"\" width=\"72\" height=\"72\"><code>%s</code></button>\n",
            name, this.root, emoji.name(), name);
      }
    }
    this.add("</div>\n");
  }

  /** The whole team in one box: its sign, and below it every rank with the people who have it. */
  private void team() {
    this.add("<section id=\"team\">\n<div class=\"plate crew\">\n<img class=\"logo\" src=\"%simg/badge-staff.png\" alt=\"\">\n<h2>%s</h2>\n<p>%s</p>\n<div class=\"crewRanks\">\n",
        this.root, this.text("team"), this.text("teamInfo"));
    for (String rank : Team.RANKS) {
      this.add("<div>%s\n<ul>\n", this.sign(rank));
      // Every rank has a row with at least three places, but there is only one founder.
      int free = rank.equals(RankCatalog.OWNER) ? 0 : TEAM_PLACES;
      for (Team.Member member : this.team) {
        if (member.rank().equals(rank)) {
          free--;
          this.add("<li><img class=\"face\" loading=\"lazy\" src=\"%simg/face-%s.png\" alt=\"\"><h3>%s</h3></li>\n", this.root, member.name(), member.name());
        }
      }
      for (int i = 0; i < free; i++) {
        this.add("<li class=\"free\"><a href=\"#apply\"><i></i>%s</a></li>\n", this.text("freePlace"));
      }
      this.add("</ul></div>\n");
    }
    this.add("</div>\n</div>\n</section>\n");
  }

  private void apply() {
    this.open("apply");
    this.add("<ul class=\"grid jobs\">\n");
    for (List<String> job : List.of(List.of("Team", "site-wrench.png", "site-hammer.png"), List.of("Designer", "site-board.png", "site-brush.png"), List.of("Mod", "emoji-swords.gif"))) {
      String address = ProfileLinks.APPLY + URLEncoder.encode("Bewerbung: " + job.get(0), StandardCharsets.UTF_8).replace("+", "%20");
      // Two pictures on top of each other can move on their own.
      String second = job.size() > 2 ? "<img src=\"" + this.root + "img/" + job.get(2) + "\" alt=\"\">" : "";
      this.add("<li><b class=\"tool %s\"><img src=\"%simg/%s\" alt=\"\">%s</b><h3>%s</h3><p>%s</p><p class=\"buttons\"><a class=\"button\" href=\"%s\">%s</a><a class=\"button quiet\" href=\"%s\">%s</a></p></li>\n",
          job.get(0).toLowerCase(Locale.ROOT), this.root, job.get(1), second, job.get(0), this.text("job." + job.get(0)), ProfileLinks.DISCORD, this.text("applyDiscord"), escape(address), this.text("applyGithub"));
    }
    this.add("</ul>\n<p class=\"note\">%s</p>\n</section>\n", this.text("applyNote"));
  }

  private void commands() {
    this.add("<section id=\"commands\">\n<h2>%s</h2>\n<dl class=\"plate\">\n", this.text("commands"));
    this.command("", "own");
    this.command(" <" + this.site.get("word.name") + ">", "other");
    this.command(" " + this.site.get("word.language"), "language");
    this.command(" " + this.site.get("word.rank"), "ranks");
    this.command(" " + this.site.get("word.badge"), "badges");
    this.command(" emojis", "emojis");
    this.command(" team", "team");
    this.command(" web", "web");
    this.command(" discord", "discord");
    this.command(" " + this.site.get("word.apply"), "apply");
    this.command(" bug", "bug");
    this.command(" github", "github");
    this.command(" version", "version");
    this.command(" " + this.site.get("word.help"), "help");
    this.add("</dl>\n</section>\n");
  }

  private void command(String words, String key) {
    this.add("<div><dt><code>/profile%s</code></dt><dd>%s</dd></div>\n", escape(words), this.text("command." + key));
  }

  private void install() {
    this.open("install");
    this.add("<ol class=\"grid steps\">\n<li>%s</li>\n<li>%s</li>\n<li>%s</li>\n</ol>\n<p class=\"note\">%s</p>\n</section>\n",
        this.text("install1"), this.text("install2"), this.text("install3"), this.text("note"));
  }

  private void contact() {
    this.strip("discord.svg", "discordTitle", "discordInfo", button(ProfileLinks.DISCORD, this.text("joinDiscord")));
    this.strip("badge-bughunter4.png", "help", "helpInfo", button(ProfileLinks.REPOSITORY + "/issues/new?template=bug.yml", this.text("report")));
  }

  private static String button(String address, String label) {
    return "<p class=\"buttons\"><a class=\"button\" href=\"" + escape(address) + "\">" + label + "</a></p>";
  }

  // --- texts ---

  private String text(String key) {
    return escape(this.site.get(key));
  }

  private String addon(String key) {
    String text = this.addon.get("profiles." + key);
    if (text == null) {
      throw new IllegalArgumentException("missing text of the addon " + key);
    }
    return escape(text);
  }

  private String name(String kind, ShopItem item) {
    return this.addon(kind + "." + item.id());
  }

  /** Name of an item in the file names of its pictures. */
  private static String file(String id) {
    return id.replace('_', '-');
  }

  private static String escape(String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
  }

  private void add(String text, Object... values) {
    this.html.append(values.length == 0 ? text : String.format(Locale.ROOT, text, values));
  }
}
