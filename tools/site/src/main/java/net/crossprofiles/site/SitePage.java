package net.crossprofiles.site;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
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
  private static final int CLOUDS = 7;
  /** Leaves, petals, bees, or stars. The chosen frame decides which ones. */
  private static final int MOTES = 16;

  private final SiteTexts site;
  private final Map<String, String> addon;
  private final List<Team.Member> team;
  private final String root;
  private final boolean german;
  private final NumberFormat numbers;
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
    this.numbers = NumberFormat.getIntegerInstance(this.german ? Locale.GERMANY : Locale.US);
  }

  String html() {
    this.head();
    this.hero();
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
        </head>
        <body>
        """, this.site.language(), this.text("title"), this.text("intro"), this.text("title"), this.text("intro"), ProfileLinks.WEBSITE, this.root, this.root);
    this.add("<div class=\"sky\" aria-hidden=\"true\">\n<b class=\"sun\"></b><b class=\"land mountains\"></b><b class=\"land hills\"></b><b class=\"land trees\"></b>\n");
    for (int i = 0; i < CLOUDS; i++) {
      this.add("<i class=\"cloud\"></i>");
    }
    for (int i = 0; i < MOTES; i++) {
      this.add("<i class=\"mote\"></i>");
    }
    this.add("\n</div>\n<header>\n<a class=\"brand\" href=\"#top\"><img src=\"%simg/logo.png\" alt=\"\" width=\"40\" height=\"40\">Profiles</a>\n<nav>\n", this.root);
    for (String section : List.of("badges", "ranks", "emojis", "team", "apply")) {
      this.add("<a href=\"#%s\">%s</a>\n", section, this.text(section));
    }
    this.add("<a href=\"%s\">Discord</a>\n<a class=\"language\" href=\"%s\" lang=\"%s\">%s</a>\n</nav>\n</header>\n<main id=\"top\">\n",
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
    this.add("<div class=\"card\">\n");
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.add("<img class=\"view frame-%s\" src=\"%simg/frame-%s.png\" alt=\"%s\">\n", file(frame.id()), this.root, file(frame.id()), this.name("frame", frame));
    }
    for (ShopItem decoration : Catalog.DECORATIONS.items()) {
      if (!isNone(decoration)) {
        this.add("<i class=\"view moves deco-%s\" style=\"background-image:url(%simg/deco_%s.png)\"></i>\n", file(decoration.id()), this.root, decoration.id());
      }
    }
    this.add("</div>\n<p class=\"tryInfo\"><b>%s</b> %s</p>\n<div class=\"picks frames\">\n", this.text("try"), this.text("tryInfo"));
    for (ShopItem frame : Catalog.FRAMES.items()) {
      this.pick("frame", frame, "<img src=\"" + this.root + "img/thumb_" + frame.id() + ".png\" alt=\"\">", this.name("frame", frame));
    }
    this.add("</div>\n<div class=\"picks decos\">\n");
    for (ShopItem decoration : Catalog.DECORATIONS.items()) {
      // The small heads wear the same moving pictures as the big card.
      String moving = isNone(decoration) ? "" : "<i class=\"moves\" style=\"background-image:url(" + this.root + "img/deco_" + decoration.id() + ".png)\"></i>";
      String picture = "<b class=\"mini\"><img src=\"" + this.root + "img/site-head.png\" alt=\"\">" + moving + "</b>";
      this.pick("deco", decoration, picture, isNone(decoration) ? this.text("none") : this.name("decoration", decoration));
    }
    this.add("</div>\n</div>\n</section>\n");
  }

  private void radios(String kind, Catalog catalog, String first) {
    for (ShopItem item : catalog.items()) {
      this.add("<input type=\"radio\" name=\"%s\" id=\"%s-%s\"%s>\n", kind, kind, file(item.id()), item.id().equals(first) ? " checked" : "");
    }
  }

  private void pick(String kind, ShopItem item, String picture, String name) {
    String price = item.price() == 0 ? this.text("free") : this.numbers.format(item.price()) + " Coins";
    this.add("<label for=\"%s-%s\">%s<span>%s</span><small>%s</small></label>\n", kind, file(item.id()), picture, name, price);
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
    this.add("<div class=\"emojis\">\n");
    for (EmojiCatalog.Emoji emoji : EmojiCatalog.all()) {
      String name = ":" + emoji.name() + ":";
      this.add("<button class=\"emoji\" type=\"button\" data-name=\"%s\"><img loading=\"lazy\" src=\"%simg/emoji-%s.gif\" alt=\"\" width=\"48\" height=\"48\"><code>%s</code></button>\n",
          name, this.root, emoji.name(), name);
    }
    this.add("</div>\n</section>\n");
  }

  private void team() {
    this.open("team");
    this.add("<ul class=\"grid team\">\n");
    for (Team.Member member : this.team) {
      this.add("<li><img class=\"face\" loading=\"lazy\" src=\"%simg/face-%s.png\" alt=\"\"><div><h3>%s</h3>%s</div></li>\n", this.root, member.name(), member.name(), this.sign(member.rank()));
    }
    this.add("</ul>\n</section>\n");
  }

  private void apply() {
    this.open("apply");
    this.add("<ul class=\"grid jobs\">\n");
    for (List<String> job : List.of(List.of("Team", "badge-champion.png"), List.of("Designer", "badge-designer.png"), List.of("Mod", "badge-staff.png"))) {
      String address = ProfileLinks.APPLY + URLEncoder.encode("Bewerbung: " + job.get(0), StandardCharsets.UTF_8).replace("+", "%20");
      this.add("<li><img loading=\"lazy\" src=\"%simg/%s\" alt=\"\"><h3>%s</h3><p>%s</p><a class=\"button\" href=\"%s\">%s</a></li>\n",
          this.root, job.get(1), job.get(0), this.text("job." + job.get(0)), escape(address), this.text("send"));
    }
    this.add("</ul>\n<p class=\"note\">%s</p>\n</section>\n", this.text("applyNote"));
  }

  private void commands() {
    this.add("<section id=\"commands\">\n<h2>%s</h2>\n<dl class=\"plate\">\n", this.text("commands"));
    this.command("", "own");
    this.command(" <" + this.site.get("word.name") + ">", "other");
    this.command(" " + this.site.get("word.language"), "language");
    this.command(" web", "web");
    this.command(" discord", "discord");
    this.command(" " + this.site.get("word.apply"), "apply");
    this.command(" bug", "bug");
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
    this.strip("emoji-wave.gif", "discordTitle", "discordInfo", button(ProfileLinks.DISCORD, this.text("joinDiscord")));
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
