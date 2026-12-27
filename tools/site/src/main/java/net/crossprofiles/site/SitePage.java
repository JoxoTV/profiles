package net.crossprofiles.site;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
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
  private static final List<String> PRIVACY_TOPICS = List.of("start", "what", "comments", "who", "where", "howLong", "delete", "questions");
  /** The paragraph of the Austrian Media Act in the legal information system of the country. */
  private static final String LAW = "https://www.ris.bka.gv.at/NormDokument.wxe?Abfrage=Bundesnormen&amp;Gesetzesnummer=10000719&amp;Paragraf=25";
  private static final int CLOUDS = 7;
  /** Leaves, petals, bees, or stars. The chosen frame decides which ones. */
  private static final int MOTES = 16;
  /** The emoji on the board of a section. It moves when somebody points at it. */
  private static final Map<String, String> MARKS = Map.ofEntries(Map.entry("about", "wave"), Map.entry("badges", "trophy"), Map.entry("ranks", "crown"), Map.entry("apply", "rocket"), Map.entry("commands", "robot"), Map.entry("install", "gift"), Map.entry("world", "heart"), Map.entry("calendar", "gift"), Map.entry("news", "rocket"),
      Map.entry("privacy.start", "wave"), Map.entry("privacy.delete", "robot"), Map.entry("privacy.questions", "heart"));
  /** Width of the card, so a browser takes the picture whose pixels fit best. */
  private static final String CARD_SIZES = "(min-width: 1400px) and (min-height: 820px) 908px, (min-width: 901px) 690px, 100vw";

  private final SiteTexts site;
  private final List<SiteTexts> languages;
  private final Map<String, String> addon;
  private final List<Team.Member> team;
  /** Folder of this page below the main page of its language, or an empty text for the main page itself. */
  private final String folder;
  private final boolean hasImprint;
  private final String root;
  private final StringBuilder html = new StringBuilder();

  /**
   * @param languages all languages for the menu
   * @param addon texts of the addon in the same language
   * @param folder folder below the main page of the language, or an empty text
   * @param hasImprint true if there is a page that tells who runs the website
   */
  SitePage(SiteTexts site, List<SiteTexts> languages, Map<String, String> addon, List<Team.Member> team, String folder, boolean hasImprint) {
    this.site = site;
    this.languages = languages;
    this.addon = addon;
    this.team = team;
    // Way from this page to the main folder.
    this.folder = folder;
    this.hasImprint = hasImprint;
    this.root = (site.folder().isEmpty() ? "" : "../") + this.home();
  }

  /** Way from this page to the main page of its language. */
  private String home() {
    return this.folder.isEmpty() ? "" : "../";
  }

  /** What the server stores about somebody who connects the addon with it, and why. */
  String privacy() {
    this.head();
    for (String topic : PRIVACY_TOPICS) {
      this.open("privacy." + topic);
      this.add("</section>\n");
    }
    this.foot();
    return this.html.toString();
  }

  /** Who runs the website, and what the law wants to be written about it. The mail address can be missing. */
  String imprint(Properties contact) {
    this.head();
    this.open("imprint");
    this.add("<div class=\"note facts\"><dl>\n");
    this.fact("owner", escape(contact.getProperty("name")));
    this.fact("place", escape(contact.getProperty("place")));
    this.fact("purpose", this.text("imprint.purposeInfo"));
    this.fact("kind", this.text("imprint.kindInfo"));
    String mail = escape(contact.getProperty("mail", ""));
    String ticket = link(ProfileLinks.DISCORD, this.text("imprint.contactInfo"));
    this.fact("contact", mail.isEmpty() ? ticket : mail + ", " + ticket);
    this.fact("languages", this.text("imprint.languagesInfo"));
    this.fact("date", this.text("imprint.dateInfo"));
    this.add("</dl></div>\n<ul class=\"topics\">\n");
    this.topic("law", link(LAW, this.text("imprint.lawLink")));
    this.topic("why", "");
    this.topic("report", link(ProfileLinks.DISCORD, this.text("imprint.contactInfo")));
    this.topic("scope", link(this.home() + "privacy/", this.text("privacy")));
    for (String topic : List.of("liability", "links", "rights", "brands")) {
      this.topic(topic, "");
    }
    this.add("</ul>\n</section>\n");
    this.foot();
    return this.html.toString();
  }

  private static String link(String address, String label) {
    return "<a href=\"" + address + "\">" + label + "</a>";
  }

  private void fact(String name, String value) {
    this.add("<dt>%s</dt><dd>%s</dd>\n", this.text("imprint." + name), value);
  }

  /** @param more link below the text, or an empty text */
  private void topic(String name, String more) {
    this.add("<li class=\"note\"><div><h3>%s</h3><p>%s</p>%s</div></li>\n", this.text("imprint." + name), this.golden("imprint." + name + "Info"), more.isEmpty() ? "" : "<p>" + more + "</p>");
  }

  /** The calendar with all events. */
  String events() {
    this.head();
    new SiteEvents(this).write();
    this.foot();
    return this.html.toString();
  }

  String news() {
    this.head();
    new SiteNews(this).write();
    this.foot();
    return this.html.toString();
  }

  String html() {
    this.head();
    this.hero();
    this.about();
    this.world();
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
        <link rel="stylesheet" href="%sstyle.css">
        """, this.site.language(), this.text("title"), this.text("intro"), this.text("title"), this.text("intro"), ProfileLinks.WEBSITE, this.root, this.root);
    for (SiteTexts other : this.languages) {
      this.add("<link rel=\"alternate\" hreflang=\"%s\" href=\"%s%s\">\n", other.language(), ProfileLinks.website(other.language()), this.folder);
    }
    this.add("</head>\n<body>\n");
    this.add("<div class=\"sky\" aria-hidden=\"true\">\n<b class=\"sun\"></b><b class=\"land far\"></b>\n");
    // The clouds fly in front of the mountains, but behind the hills.
    for (int i = 0; i < CLOUDS; i++) {
      this.add("<i class=\"cloud\"></i>");
    }
    this.add("<b class=\"land middle\"></b><b class=\"land near\"></b>\n");
    for (int i = 0; i < MOTES; i++) {
      this.add("<i class=\"mote\"></i>");
    }
    this.add("<b class=\"dark\"></b>\n</div>\n<div class=\"front\" aria-hidden=\"true\"><i></i><i></i><i></i></div>\n<b class=\"top\" aria-hidden=\"true\"></b>\n<header>\n<div class=\"bar\">\n<a class=\"brand\" href=\"%s#top\"><img src=\"%simg/logo.png\" alt=\"\" width=\"48\" height=\"48\">Profiles</a>\n<nav>\n", this.home(), this.root);
    for (String section : List.of("about", "world", "badges", "ranks", "team", "commands", "install")) {
      this.add("<a href=\"%s#%s\">%s</a>\n", this.home(), section, this.text(section.equals("install") || section.equals("world") ? section + "Short" : section));
    }
    for (List<String> page : List.of(List.of("events/", "calendarShort"), List.of("news/", "news"))) {
      this.add("<a class=\"page\" href=\"%s%s\"%s>%s</a>\n", this.home(), page.get(0), this.folder.equals(page.get(0)) ? " aria-current=\"page\"" : "", this.text(page.get(1)));
    }
    this.add("</nav>\n<span class=\"press\"><a class=\"button\" href=\"%s\"><img src=\"%simg/site-discord.png\" alt=\"\">Discord</a></span>\n", ProfileLinks.DISCORD, this.root);
    this.languages();
    this.add("</div>\n</header>\n<main id=\"top\">\n");
  }

  /** Menu with all languages. The one of this page is marked. */
  private void languages() {
    String flag = "<img src=\"" + this.root + "img/site-flag-%s.png\" alt=\"\">";
    this.add("<details class=\"language\">\n<summary>" + flag + "<span>%s</span></summary>\n<div>\n", this.site.language(), this.site.name());
    for (SiteTexts other : this.languages) {
      String place = this.root + other.folder() + this.folder;
      String address = other == this.site || place.isEmpty() ? "./" : place;
      this.add("<a href=\"%s\" lang=\"%s\"%s>" + flag + "%s</a>\n", address, other.language(), other == this.site ? " aria-current=\"page\"" : "", other.language(), other.name());
    }
    this.add("</div>\n</details>\n");
  }

  private void foot() {
    this.add("""
        </main>
        <footer>
        <div class="ground"></div>
        <div class="soil">
        <div class="links">
        <a href="%2$s"><img src="%4$simg/site-discord.png" alt="">Discord</a>
        <a href="%3$s"><img src="%4$simg/site-icon-github.png" alt="">GitHub</a>
        <a href="%4$sfont/LICENSE.txt"><img src="%4$simg/site-icon-font.png" alt="">Jersey 10</a>
        </div>
        <div class="legal"><p>%1$s</p><p><a href="%6$s">%7$s</a>%8$s</p></div>
        </div>
        </footer>
        <script>
        // It gets dark, and then pixel rockets fly up and burst at the top. Every pixel of the canvas is three pixels big.
        function fireworks(sky) {
          var size = 3;
          var canvas = document.createElement('canvas');
          canvas.className = 'fireworks';
          sky.appendChild(canvas);
          document.body.classList.add('night');
          var pen = canvas.getContext('2d');
          var gold = ['#fffbe0', '#ffe07a', '#f0a030', '#7c4410'];
          var colors = [gold, ['#ffeaf2', '#ff7cac', '#d4306c', '#641238'], ['#e4fcff', '#5cd4f8', '#2878d8', '#143468'], ['#f0ffdc', '#8ce858', '#2f9c3c', '#144c20'], ['#f8ecff', '#c484ff', '#7c3cc8', '#361868'], ['#fff0e4', '#ff9058', '#dc3c28', '#641410']];
          var rockets = [];
          var sparks = [];
          var lights = [];
          var stars = [];
          for (var star = 0; star < 90; star++) { stars.push([Math.random(), Math.random() * Math.random() * .5, Math.random() * 6]); }
          var begin = performance.now() + 1800;
          var last = begin + 25000;
          var next = begin;
          var before = begin;
          var kind = Math.floor(Math.random() * 6);
          var fit = function () { canvas.width = Math.ceil(innerWidth / size); canvas.height = Math.ceil(innerHeight / size); };
          fit();
          addEventListener('resize', fit);
          var dot = function (x, y, wide, color) { pen.fillStyle = color; pen.fillRect(Math.round(x), Math.round(y), wide, wide); };
          var spark = function (x, y, angle, speed, life, tones, more) {
            var one = { x: x, y: y, vx: Math.cos(angle) * speed * 1.35, vy: Math.sin(angle) * speed * 1.35, age: 0, life: life * (.8 + Math.random() * .4), colors: tones, way: [], drag: 1.5, fall: 13 };
            sparks.push(Object.assign(one, more || {}));
          };
          var burst = function (rocket) {
            var i;
            var angle;
            var second = colors[Math.floor(Math.random() * colors.length)];
            lights.push({ x: rocket.x, y: rocket.y, age: 0, color: rocket.colors[1] });
            // Every shape comes in turn: ball, two rings, star, heart, golden willow, and a ball that crackles.
            kind = (kind + 1) %% 6;
            if (kind === 0) {
              for (i = 0; i < 110; i++) { spark(rocket.x, rocket.y, i / 110 * Math.PI * 2, 40 + Math.random() * 16, 1.7, rocket.colors); }
              for (i = 0; i < 36; i++) { spark(rocket.x, rocket.y, i / 36 * Math.PI * 2, 14 + Math.random() * 12, 1.5, second); }
            } else if (kind === 1) {
              for (i = 0; i < 48; i++) { spark(rocket.x, rocket.y, i / 48 * Math.PI * 2, 58, 1.7, rocket.colors); }
              for (i = 0; i < 28; i++) { spark(rocket.x, rocket.y, i / 28 * Math.PI * 2, 32, 1.7, second); }
            } else if (kind === 2) {
              for (i = 0; i < 100; i++) {
                angle = i / 100 * Math.PI * 2;
                var corner = Math.abs(i %% 20 - 10) / 10;
                spark(rocket.x, rocket.y, angle - Math.PI / 2, 26 + 34 * corner * corner, 1.8, i %% 20 === 0 ? gold : rocket.colors, { fall: 7 });
              }
            } else if (kind === 3) {
              for (i = 0; i < 72; i++) {
                angle = i / 72 * Math.PI * 2;
                var right = 16 * Math.pow(Math.sin(angle), 3);
                var up = 13 * Math.cos(angle) - 5 * Math.cos(2 * angle) - 2 * Math.cos(3 * angle) - Math.cos(4 * angle);
                spark(rocket.x, rocket.y, Math.atan2(-up, right), Math.hypot(right, up) * 3.3, 2, colors[1], { fall: 6, life: 2.1 });
              }
            } else if (kind === 4) {
              for (i = 0; i < 64; i++) { spark(rocket.x, rocket.y, i / 64 * Math.PI * 2, 22 + Math.random() * 34, 3, gold, { long: true, fall: 20, drag: 1.7 }); }
            } else {
              for (i = 0; i < 46; i++) { spark(rocket.x, rocket.y, Math.random() * Math.PI * 2, 16 + Math.random() * 40, 1.2, rocket.colors, { pops: true }); }
            }
          };
          var draw = function (time) {
            var step = Math.max(0, Math.min(.05, (time - before) / 1000));
            before = time;
            // Rockets start for 25 seconds, and at the end many of them fly together.
            if (time > next && time < last) {
              var finale = time > last - 5000;
              for (var i = 0; i < (finale ? 3 : 1); i++) {
                rockets.push({ x: canvas.width * (.05 + Math.random() * .9), y: canvas.height, goal: canvas.height * (.1 + Math.random() * .38), sway: Math.random() * 6, colors: colors[Math.floor(Math.random() * colors.length)] });
              }
              next = time + (finale ? 420 : 380 + Math.random() * 620);
            }
            pen.clearRect(0, 0, canvas.width, canvas.height);
            stars.forEach(function (star) {
              var light = Math.sin(time / 700 + star[2]);
              if (light > -.6) { dot(star[0] * canvas.width, star[1] * canvas.height, 1, light > .6 ? '#ffffff' : light > 0 ? '#b8c4f8' : '#6c78c0'); }
            });
            // Every burst lights up the sky around it for a moment.
            lights = lights.filter(function (light) {
              light.age += step;
              var wide = Math.round(46 * (1 - light.age / .4));
              for (var y = -wide; y <= wide; y++) {
                for (var x = -wide; x <= wide; x++) {
                  var far = Math.hypot(x, y);
                  if (far < wide && (far < wide * .35 ? (x + y) %% 2 === 0 : x %% 2 === 0 && (y + x / 2) %% 2 === 0)) { dot(light.x + x, light.y + y, 1, light.color); }
                }
              }
              return light.age < .4;
            });
            rockets = rockets.filter(function (rocket) {
              rocket.y -= step * (30 + (rocket.y - rocket.goal) * 1.3);
              var x = rocket.x + Math.sin(rocket.y / 9 + rocket.sway);
              dot(x, rocket.y, 2, '#ffffff');
              dot(x, rocket.y + 2, 2, rocket.colors[1]);
              for (var i = 0; i < 12; i++) { if (Math.random() < .75 - i * .04) { dot(x + Math.random() * 2, rocket.y + 4 + i * 1.7, 1, i < 3 ? '#fff6c0' : i < 7 ? '#ffc83c' : '#c4601c'); } }
              if (rocket.y > rocket.goal + 1) { return true; }
              burst(rocket);
              return false;
            });
            var pops = [];
            sparks = sparks.filter(function (spark) {
              spark.age += step;
              spark.way.unshift([spark.x, spark.y]);
              if (spark.way.length > (spark.long ? 26 : 9)) { spark.way.pop(); }
              spark.vx *= 1 - step * spark.drag;
              spark.vy = spark.vy * (1 - step * spark.drag) + step * spark.fall;
              spark.x += spark.vx * step;
              spark.y += spark.vy * step;
              var part = spark.age / spark.life;
              // A tail follows every spark, and old sparks twinkle before they are gone.
              for (var i = spark.way.length - 1; i > 1; i -= 3) { dot(spark.way[i][0], spark.way[i][1], 1, spark.colors[part > .6 || i > 5 ? 3 : 2]); }
              if (part < .65 || Math.random() < .55) { dot(spark.x, spark.y, part < .5 && !spark.small ? 2 : 1, spark.colors[Math.min(2, Math.floor(part * 3))]); }
              if (part >= 1 && spark.pops) { pops.push(spark); }
              return part < 1;
            });
            pops.forEach(function (old) {
              for (var i = 0; i < 5; i++) { spark(old.x, old.y, Math.random() * Math.PI * 2, 14 + Math.random() * 10, .4, gold, { small: true }); }
            });
            if (time < last || rockets.length || sparks.length) {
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
          document.querySelectorAll('h2, .lead, .note, .grid > li, .strip, .plate, .emoji').forEach(function (box) { seen.observe(box); });
          var sky = document.querySelector('.sky');
          // One visit in five has fireworks.
          if (Math.random() < .2 || location.hash === '#feuerwerk') { fireworks(sky); }
          var soil = document.querySelector('.soil');
          var now = null;
          var running = false;
          var sink = function () {
            var way = document.documentElement.scrollHeight - innerHeight;
            var goal = way > 0 ? Math.min(1, Math.max(0, scrollY / way)) : 1;
            // It follows softly, but it never stays far behind.
            now = now === null || Math.abs(goal - now) < .0005 ? goal : Math.max(goal - .05, Math.min(goal + .05, now + (goal - now) * .09));
            sky.style.setProperty('--down', now.toFixed(4));
            // At the end of the page, the land goes up together with the soil.
            sky.style.setProperty('--rise', Math.max(0, innerHeight - soil.getBoundingClientRect().top + 90).toFixed(0) + 'px');
            running = now !== goal;
            if (running) { requestAnimationFrame(sink); }
          };
          var start = function () { if (!running) { running = true; requestAnimationFrame(sink); } };
          addEventListener('scroll', start, { passive: true });
          addEventListener('resize', start);
          start();
        }
        document.addEventListener('click', function (event) {
          document.querySelectorAll('.drop[open], .language[open]').forEach(function (menu) {
            if (!menu.contains(event.target)) { menu.open = false; }
          });
        });
        // The mouse wheel moves the row of a menu softly to the side, and an open menu starts at what is chosen.
        document.querySelectorAll('.row').forEach(function (row) {
          var goal = 0;
          var place = 0;
          var moving = false;
          var glide = function () {
            place += (goal - place) * .16;
            moving = Math.abs(goal - place) > .5;
            row.scrollLeft = moving ? place : goal;
            if (moving) { requestAnimationFrame(glide); }
          };
          row.addEventListener('wheel', function (event) {
            var most = row.scrollWidth - row.clientWidth;
            if (event.ctrlKey || most <= 0 || Math.abs(event.deltaX) > Math.abs(event.deltaY)) { return; }
            event.preventDefault();
            if (!moving) { goal = place = row.scrollLeft; }
            goal = Math.max(0, Math.min(most, goal + event.deltaY * (event.deltaMode ? 40 : 1.4)));
            if (!moving) { moving = true; requestAnimationFrame(glide); }
          }, { passive: false });
          row.closest('details').addEventListener('toggle', function () {
            var chosen = row.querySelector('label[for="' + document.querySelector('input[name=' + row.dataset.kind + ']:checked').id + '"]');
            row.scrollLeft = chosen.offsetLeft + chosen.offsetWidth / 2 - row.clientWidth / 2;
          });
        });
        // A quick click would be over before anybody sees it, so the button in the bar stays down for a moment.
        document.querySelectorAll('.bar .button').forEach(function (button) {
          var timer;
          var release = function () { timer = setTimeout(function () { button.classList.remove('down'); }, 260); };
          button.addEventListener('pointerdown', function () { clearTimeout(timer); button.classList.add('down'); });
          ['pointerup', 'pointerleave', 'pointercancel'].forEach(function (end) { button.addEventListener(end, release); });
        });
        // A click copies the name of an emoji or a command.
        document.querySelectorAll('.emoji, .type').forEach(function (button) {
          var code = button.querySelector('code');
          var text = code.innerHTML;
          var timer;
          button.addEventListener('click', function () {
            navigator.clipboard.writeText(button.dataset.name).then(function () {
              code.textContent = '%5$s';
              clearTimeout(timer);
              timer = setTimeout(function () { code.innerHTML = text; }, 900);
            });
          });
        });
        </script>
        </body>
        </html>
        """, this.text("legal"), ProfileLinks.DISCORD, ProfileLinks.REPOSITORY, this.root, this.text("copied"), this.home() + "privacy/", this.text("privacy"),
        this.hasImprint ? " · <a href=\"" + this.home() + "imprint/\">" + this.text("imprint") + "</a>" : "");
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
      this.add("<img class=\"view frame-%1$s\" src=\"%2$simg/frame-%1$s.png\" srcset=\"%2$simg/frame-%1$s-2.png 908w, %2$simg/frame-%1$s.png 1362w, %2$simg/frame-%1$s-4.png 1816w\" sizes=\"%3$s\" alt=\"%4$s\">\n", file(frame.id()), this.root, CARD_SIZES, this.name("frame", frame));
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
    this.add("<details class=\"drop\" name=\"try\">\n<summary>\n");
    for (ShopItem item : catalog.items()) {
      this.add("<span class=\"now now-%s-%s\">%s<span class=\"what\"><small>%s</small>%s</span></span>\n", kind, file(item.id()), this.picture(item, catalog), this.text(kind + "Menu"), this.label(item, catalog));
    }
    this.add("</summary>\n<div class=\"picks %ss\">\n<div class=\"row\" data-kind=\"%s\">\n", kind, kind);
    for (ShopItem item : catalog.items()) {
      String season = item.season() == null ? "" : "<small>" + this.text("season." + item.season().key()) + "</small>";
      this.add("<label for=\"%s-%s\">%s<span>%s%s</span></label>\n", kind, file(item.id()), this.picture(item, catalog), this.label(item, catalog), season);
    }
    this.add("</div>\n</div>\n</details>\n");
  }

  private String label(ShopItem item, Catalog catalog) {
    return isNone(item) ? this.text("none") : this.name(catalog == Catalog.FRAMES ? "frame" : "decoration", item);
  }

  /** A small frame, or a head that wears the same moving picture as the big card. */
  String picture(ShopItem item, Catalog catalog) {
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

  /** Title of a section, and below it a board with an emoji and a text. */
  void open(String id) {
    this.add("<section id=\"%s\">\n", id);
    this.signs(id);
  }

  /** The title on a sign, and its text on a second one that hangs below. Most of them show an emoji that moves. */
  private void signs(String id) {
    this.add("<h2>%s</h2>\n<p class=\"lead\">", this.text(id));
    for (EmojiCatalog.Emoji mark : EmojiCatalog.all()) {
      if (mark.name().equals(MARKS.get(id))) {
        this.add("<i class=\"mark\" style=\"--pictures:%d;background-image:url(%simg/emoji_%s.png)\"></i>", Math.max(2, mark.pictures()), this.root, mark.name());
      }
    }
    this.add("<span>%s</span></p>\n", this.golden(id + "Info"));
  }

  private void strip(String kind, String picture, String title, String info, String buttons) {
    this.add("<section class=\"strip %s\"><img src=\"%simg/%s\" alt=\"\" width=\"96\" height=\"96\"><div><h2>%s</h2><p>%s</p>%s</div></section>\n",
        kind, this.root, picture, this.text(title), this.text(info), buttons);
  }

  /** What Profiles is, with the same pictures as on GitHub. */
  private void about() {
    this.open("about");
    this.add("<ul class=\"grid about\">\n");
    for (List<String> part : List.of(List.of("card", "1-profile"), List.of("shop", "4-shop"), List.of("visit", "5-comments"), List.of("write", "7-description"), List.of("rewards", "13-rewards"), List.of("friends", "14-friends"))) {
      this.add("<li><img loading=\"lazy\" src=\"%simg/%s.png\" alt=\"\" width=\"1920\" height=\"1080\"><h3>%s</h3><p>%s</p></li>\n",
          this.root, part.get(1), this.text("about." + part.get(0)), this.text("about." + part.get(0) + "Info"));
    }
    this.add("</ul>\n</section>\n");
  }

  /** Everything that opens from the menu of the card. */
  private void world() {
    this.open("world");
    this.add("<ul class=\"grid about\">\n");
    for (List<String> part : List.of(List.of("pets", "pets"), List.of("garden", "garden"), List.of("park", "park"), List.of("museum", "museum"), List.of("events", "christmas"), List.of("menu", "menu"))) {
      this.add("<li><img loading=\"lazy\" src=\"%simg/page-%s.png\" alt=\"\" width=\"1158\" height=\"801\"><h3>%s</h3><p>%s</p></li>\n", this.root, part.get(1), this.text("world." + part.get(0)), this.text("world." + part.get(0) + "Info"));
    }
    this.add("</ul>\n<p class=\"buttons\"><a class=\"button\" href=\"%sevents/\">%s</a><a class=\"button quiet\" href=\"%snews/\">%s</a></p>\n</section>\n", this.home(), this.text("event.all"), this.home(), this.text("news"));
  }

  private void coins() {
    this.strip("coins", "emoji-coin.gif", "coinsTitle", "coinsInfo", "");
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
    this.signs("moving");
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
    for (List<String> job : List.of(List.of("Team", "<img class=\"wrench\" src=\"" + this.root + "img/site-wrench.png\" alt=\"\"><img class=\"hammer\" src=\"" + this.root + "img/site-hammer.png\" alt=\"\"><i class=\"sparks\"></i>"), List.of("Designer", "<i class=\"paint\"></i>"), List.of("Mod", "<i class=\"swords\"></i>"))) {
      this.add("<li><b class=\"tool %s\">%s</b><h3>%s</h3><p>%s</p><p class=\"buttons\"><a class=\"button\" href=\"%s\">%s</a></p></li>\n",
          job.get(0).toLowerCase(Locale.ROOT), job.get(1), job.get(0), this.text("job." + job.get(0)), ProfileLinks.DISCORD, this.text("applyDiscord"));
    }
    this.add("</ul>\n<p class=\"note\"><span>%s</span></p>\n</section>\n", this.golden("applyNote"));
  }

  private String image(String file) {
    return "<img src=\"" + this.root + "img/" + file + "\" alt=\"\">";
  }

  private void commands() {
    this.open("commands");
    this.add("<ul class=\"plate typing\">\n");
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
    this.command(" " + this.site.get("word.report") + " <" + this.site.get("word.name") + ">", "report");
    this.command(" " + this.site.get("word.birthday") + " <" + this.site.get("word.date") + ">", "birthday");
    for (String festival : List.of("christmas", "new_year", "easter")) {
      String word = this.addon("commands.words." + festival);
      this.add("<li><button class=\"type\" type=\"button\" data-name=\"/profile %1$s\"><code>/profile <b>%1$s</b></code></button><span>%2$s</span></li>\n", word, this.addon("commands.help." + festival));
    }
    this.command(" bug", "bug");
    this.command(" github", "github");
    this.command(" tutorial", "tutorial");
    this.command(" version", "version");
    this.command(" " + this.site.get("word.help"), "help");
    this.add("</ul>\n</section>\n");
  }

  /** One command. What it does is yellow, and what the player has to fill in is gray. */
  private void command(String words, String key) {
    String colored = escape(words).replaceAll("(&lt;.*?&gt;)", "<i>$1</i>").replaceAll("^ ([a-zäöüß]+)", " <b>$1</b>");
    this.add("<li><button class=\"type\" type=\"button\" data-name=\"/profile%s\"><code>/profile%s</code></button><span>%s</span></li>\n",
        escape(words.replaceAll(" <.*", " ")), colored, this.text("command." + key));
  }

  private void install() {
    this.open("install");
    this.add("<ol class=\"grid steps\">\n<li>%s%s</li>\n<li>%s%s</li>\n<li>%s%s</li>\n</ol>\n</section>\n",
        "<b class=\"act puzzle\">" + this.image("site-step-1.png") + "</b>", this.text("install1"), "<b class=\"act lens\">" + this.image("site-step-2.png") + "</b>", this.text("install2"),
        "<b class=\"act key\"><i></i></b>", this.text("install3"));
  }

  private void contact() {
    this.strip("chat", "site-discord.png", "discordTitle", "discordInfo", button(ProfileLinks.DISCORD, this.text("joinDiscord")));
    this.strip("bugs", "badge-bughunter4.png", "help", "helpInfo", button(ProfileLinks.DISCORD, this.text("report")));
  }

  private static String button(String address, String label) {
    return "<p class=\"buttons\"><a class=\"button\" href=\"" + escape(address) + "\">" + label + "</a></p>";
  }

  // --- texts ---

  /** Text whose words between stars are golden. */
  private String golden(String key) {
    return this.text(key).replaceAll("\\*(.+?)\\*", "<b>$1</b>");
  }

  String text(String key) {
    return escape(this.site.get(key));
  }

  String addon(String key) {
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

  /** Some texts as an object for a script. */
  String words(String... keys) {
    StringBuilder json = new StringBuilder("{");
    for (String key : keys) {
      json.append(json.length() > 1 ? "," : "").append('"').append(key).append("\":\"").append(this.site.get(key).replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c")).append('"');
    }
    return json.append('}').toString();
  }

  /** Way from this page to the main folder. */
  String root() {
    return this.root;
  }

  String language() {
    return this.site.language();
  }

  /** Adds a text as it is, for example a script with signs that have a meaning in {@link String#format}. */
  void raw(String text) {
    this.html.append(text);
  }

  void add(String text, Object... values) {
    this.html.append(values.length == 0 ? text : String.format(Locale.ROOT, text, values));
  }
}
