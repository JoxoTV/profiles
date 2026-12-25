package net.crossprofiles.site;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;

/** One language of the website. */
final class SitePage {

  private static final String REPOSITORY = "https://github.com/JoxoTV/profiles";
  private static final String LATEST = REPOSITORY + "/releases/latest/download/";
  /** Invitation to the Discord server. While it is empty, the page does not mention Discord. */
  private static final String DISCORD = "";

  private final SiteTexts site;
  private final Map<String, String> addon;
  private final String root;
  private final NumberFormat numbers;
  private final StringBuilder html = new StringBuilder();

  /**
   * @param addon texts of the addon in the same language
   * @param root way from this page to the main folder
   */
  SitePage(SiteTexts site, Map<String, String> addon, String root) {
    this.site = site;
    this.addon = addon;
    this.root = root;
    this.numbers = NumberFormat.getIntegerInstance(site.language().equals("de") ? Locale.GERMANY : Locale.US);
  }

  String html() {
    this.head();
    this.hero();
    this.shop(Catalog.FRAMES, "frames", "frame");
    this.shop(Catalog.DECORATIONS, "decorations", "decoration");
    this.coins();
    this.badges();
    this.ranks();
    this.emojis();
    this.commands();
    this.install();
    this.foot();
    return this.html.toString();
  }

  // --- frame of the page ---

  private void head() {
    boolean german = this.site.language().equals("de");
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
        <meta property="og:image" content="https://joxotv.github.io/profiles/img/thumbnail.png">
        <link rel="icon" href="%simg/logo.png">
        <link rel="stylesheet" href="%sstyle.css">
        </head>
        <body>
        <header>
        <a class="brand" href="#top"><img src="%simg/logo.png" alt="" width="36" height="36">Profiles</a>
        <nav>
        """, this.site.language(), this.text("title"), this.text("intro"), this.text("title"), this.text("intro"), this.root, this.root, this.root);
    for (String section : List.of("frames", "decorations", "badges", "ranks", "emojis", "install")) {
      this.add("<a href=\"#%s\">%s</a>\n", section, this.text(section));
    }
    this.add("<a class=\"language\" href=\"%s\" lang=\"%s\">%s</a>\n</nav>\n</header>\n<main id=\"top\">\n",
        german ? "en/" : "../", german ? "en" : "de", this.site.other());
  }

  /** The big card changes its frame when somebody clicks a name below it. It works without any script. */
  private void hero() {
    this.add("""
        <section class="hero">
        <div class="pitch">
        <h1>%s</h1>
        <p>%s</p>
        <p class="buttons"><a class="button" href="#install">%s</a><a class="button quiet" href="%s">GitHub</a>%s</p>
        </div>
        <fieldset class="card">
        <legend>%s</legend>
        """, this.text("headline"), this.text("intro"), this.text("download"), REPOSITORY, this.discord(" quiet"), this.text("pickFrame"));
    String first = "mossy_forest";
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.add("<input type=\"radio\" name=\"frame\" id=\"pick-%s\"%s>\n", file(frame.id()), frame.id().equals(first) ? " checked" : "");
    }
    this.add("<div class=\"views\">\n");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.add("<img class=\"view-%s\" src=\"%simg/frame-%s.png\" alt=\"%s\">\n", file(frame.id()), this.root, file(frame.id()), this.name("frame", frame));
    }
    this.add("</div>\n<div class=\"picks\">\n");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.add("<label for=\"pick-%s\">%s</label>\n", file(frame.id()), this.name("frame", frame));
    }
    this.add("</div>\n</fieldset>\n</section>\n");
  }

  private void foot() {
    this.add("""
        </main>
        <footer>
        <p>%s</p>
        <p><a href="%s">GitHub</a> <a href="%sfont/LICENSE.txt">Jersey 10 (OFL)</a></p>
        </footer>
        <script>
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
        """, this.text("legal"), REPOSITORY, this.root, this.text("copied"));
  }

  // --- sections ---

  private void open(String id) {
    this.add("<section id=\"%s\">\n<h2>%s</h2>\n<p class=\"lead\">%s</p>\n", id, this.text(id), this.text(id + "Info"));
  }

  private void shop(Catalog catalog, String section, String kind) {
    this.open(section);
    this.add("<ul class=\"grid %s\">\n", section);
    for (ShopItem item : catalog.items()) {
      if (item.id().equals("none")) {
        continue;
      }
      String price = item.price() == 0 ? this.text("free") : this.numbers.format(item.price()) + " Coins";
      this.add("<li><img loading=\"lazy\" src=\"%simg/%s-%s.png\" alt=\"\"><h3>%s</h3><p class=\"price\">%s</p></li>\n",
          this.root, kind, file(item.id()), this.name(kind, item), price);
    }
    this.add("</ul>\n</section>\n");
  }

  private void coins() {
    this.add("<section class=\"strip\"><img src=\"%simg/emoji-coin.gif\" alt=\"\" width=\"72\" height=\"72\"><div><h2>%s</h2><p>%s</p></div></section>\n",
        this.root, this.text("coinsTitle"), this.text("coinsInfo"));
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
    this.add("<ul class=\"ranks\">\n");
    for (String rank : RankCatalog.ALL) {
      String picture = RankCatalog.badgeFile(rank).replace('_', '-');
      this.add("<li><img loading=\"lazy\" src=\"%simg/%s\" alt=\"%s\"><span>%s</span></li>\n", this.root, picture, rank.equals("OWNER") ? "Founder" : rank, this.text("rank." + rank));
    }
    this.add("</ul>\n</section>\n");
  }

  private void emojis() {
    this.open("emojis");
    this.add("<div class=\"emojis\">\n");
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      String name = ":" + emoji.name() + ":";
      this.add("<button class=\"emoji\" type=\"button\" data-name=\"%s\"><img loading=\"lazy\" src=\"%simg/emoji-%s.gif\" alt=\"\" width=\"48\" height=\"48\"><code>%s</code></button>\n",
          name, this.root, emoji.name(), name);
    }
    this.add("</div>\n</section>\n");
  }

  private void commands() {
    this.add("<section id=\"commands\">\n<h2>%s</h2>\n<dl>\n", this.text("commands"));
    this.command("", "own");
    this.command(" <" + this.site.get("word.name") + ">", "other");
    this.command(" " + this.site.get("word.language"), "language");
    this.command(" bug", "bug");
    this.command(" " + this.site.get("word.help"), "help");
    this.add("</dl>\n</section>\n");
  }

  private void command(String words, String key) {
    this.add("<div><dt><code>/profile%s</code></dt><dd>%s</dd></div>\n", escape(words), this.text("command." + key));
  }

  private void install() {
    this.add("""
        <section id="install">
        <h2>%s</h2>
        <ol>
        <li>%s</li>
        <li>%s</li>
        <li>%s</li>
        </ol>
        <p class="buttons"><a class="button" href="%sProfiles-Update.jar">%s</a><a class="button quiet" href="%sprofiles-release.jar">%s</a></p>
        <p class="note">%s</p>
        </section>
        <section class="strip"><img src="%simg/badge-bughunter4.png" alt="" width="72" height="72"><div><h2>%s</h2><p>%s</p>
        <p class="buttons"><a class="button" href="%s/issues/new?template=bug.yml">%s</a>%s</p></div></section>
        """, this.text("install"), this.text("install1"), this.text("install2"), this.text("install3"), LATEST, this.text("updater"), LATEST, this.text("file"),
        this.text("note"), this.root, this.text("help"), this.text("helpInfo"), REPOSITORY, this.text("report"), this.discord(" quiet"));
  }

  // --- texts ---

  private String discord(String style) {
    return DISCORD.isEmpty() ? "" : "<a class=\"button" + style + "\" href=\"" + DISCORD + "\">" + this.text("discord") + "</a>";
  }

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
