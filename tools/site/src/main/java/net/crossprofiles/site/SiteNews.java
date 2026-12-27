package net.crossprofiles.site;

import net.crossprofiles.core.shared.News;
import net.crossprofiles.core.shared.ProfileLinks;

/** The news. The posts come from the server, so a new one is here at once and nobody has to build the website again. */
final class SiteNews {

  private final SitePage page;

  SiteNews(SitePage page) {
    this.page = page;
  }

  void write() {
    SitePage p = this.page;
    p.open("news");
    p.add("<div class=\"plate sieve\"><p class=\"kinds\"><button type=\"button\" class=\"button\" data-kind=\"\">%s</button>", p.addon("news.all"));
    StringBuilder kinds = new StringBuilder("{");
    for (String kind : News.CATEGORIES) {
      p.add("<button type=\"button\" class=\"button quiet\" data-kind=\"%s\"><img src=\"%simg/icon_%s.png\" alt=\"\">%s</button>", kind, p.root(), kind, p.addon("news.category." + kind));
      kinds.append(kind).append(":\"").append(p.addon("news.category." + kind)).append("\",");
    }
    p.add("</p><input type=\"search\" placeholder=\"%1$s\" aria-label=\"%1$s\"></div>\n<div class=\"posts\" aria-live=\"polite\"><p class=\"plate calm\">%2$s</p></div>\n</section>\n", p.text("news.search"), p.addon("news.loading"));
    p.add("<script>\nvar SERVER = '%s/v1/news?lang=%s';\nvar IMAGES = '%simg/';\nvar KINDS = %s};\nvar PICTURES = %s;\nvar WORDS = %s;\nWORDS.empty = \"%s\";\nWORDS.newer = \"%s\";\nWORDS.older = \"%s\";\n", ProfileLinks.SERVER, p.language(), p.root(), kinds,
        "['" + String.join("','", News.PICTURES) + "']", p.words("news", "news.nothing", "news.failed", "news.retry", "news.read", "news.minutes", "news.back", "news.gone", "news.latest", "news.copy", "copied"), p.addon("news.empty"), p.addon("news.newer"), p.addon("news.older"));
    p.raw(SCRIPT);
    p.add("</script>\n");
  }

  private static final String SCRIPT = """
      (function () {
        var language = document.documentElement.lang;
        var box = document.querySelector('.posts');
        var sieve = document.querySelector('.sieve');
        var search = sieve.querySelector('input');
        var posts = null;
        var kind = '';
        var first = document.title;
        // Everything from the server is only ever a text, never a part of the page.
        var make = function (tag, name, text) { var one = document.createElement(tag); if (name) { one.className = name; } if (text !== undefined) { one.textContent = text; } return one; };
        var button = function (text, work, quiet) { var one = make('button', 'button' + (quiet ? ' quiet' : ''), text); one.type = 'button'; one.addEventListener('click', function () { work(one); }); return one; };
        var picture = function (post) { var one = make('img'); one.src = IMAGES + 'news_' + (PICTURES.includes(post.picture) ? post.picture : PICTURES[0]) + '.png'; one.alt = ''; one.width = 234; one.height = 132; return one; };
        var about = function (post) {
          var line = make('p', 'about');
          var sign = make('img');
          var own = KINDS[post.category] ? post.category : 'updates';
          sign.src = IMAGES + 'icon_' + own + '.png';
          sign.alt = '';
          var minutes = Math.max(1, Math.round(post.text.split(/\\\\s+/).length / 200));
          line.append(sign, [KINDS[own], new Date(post.date + 'T12:00').toLocaleDateString(language, { day: 'numeric', month: 'long', year: 'numeric' }), post.author, WORDS['news.minutes'].replace('%s', minutes)].join(' · '));
          return line;
        };
        var calm = function (text, again) { var one = make('div', 'plate calm'); one.append(make('p', '', text)); if (again) { one.append(button(WORDS['news.retry'], load)); } box.replaceChildren(one); };
        var link = function (post, text, name) { var one = make('a', name, text); one.href = '?post=' + encodeURIComponent(post.id); one.addEventListener('click', function (event) { if (event.ctrlKey || event.metaKey || event.shiftKey) { return; } event.preventDefault(); go(post.id); }); return one; };
        var go = function (id) { history.pushState(null, '', id ? '?post=' + encodeURIComponent(id) : location.pathname); draw(); document.getElementById('news').scrollIntoView(); };
        var card = function (post, big) {
          var one = make('article', 'plate post' + (big ? ' big' : ''));
          var cover = link(post, undefined, 'cover');
          cover.append(picture(post));
          cover.tabIndex = -1;
          var side = make('div');
          if (big) { side.append(make('p', 'latest', WORDS['news.latest'])); }
          var title = make('h3');
          title.append(link(post, post.title));
          side.append(title, make('p', '', post.summary), about(post));
          var more = make('p', 'buttons');
          more.append(link(post, WORDS['news.read'], 'button'));
          side.append(more);
          one.append(cover, side);
          return one;
        };
        var whole = function (post, list) {
          var one = make('article', 'plate story');
          var at = list.indexOf(post);
          one.append(picture(post), make('h3', '', post.title), about(post));
          var points = null;
          post.text.split('\\\\n').forEach(function (line) {
            if (line.startsWith('- ')) { if (!points) { points = make('ul'); one.append(points); } points.append(make('li', '', line.slice(2))); return; }
            points = null;
            if (line.startsWith('# ')) { one.append(make('h4', '', line.slice(2))); } else if (line.trim()) { one.append(make('p', '', line)); }
          });
          var ways = make('p', 'buttons');
          if (at > 0) { ways.append(button('< ' + WORDS.newer, function () { go(list[at - 1].id); }, true)); }
          ways.append(button(WORDS['news.back'], function () { go(''); }), button(WORDS['news.copy'], function (own) { navigator.clipboard.writeText(location.href).then(function () { own.textContent = WORDS.copied; setTimeout(function () { own.textContent = WORDS['news.copy']; }, 900); }); }, true));
          if (at < list.length - 1) { ways.append(button(WORDS.older + ' >', function () { go(list[at + 1].id); }, true)); }
          one.append(ways);
          return one;
        };
        var draw = function () {
          if (!posts) { return; }
          var id = new URLSearchParams(location.search).get('post');
          var post = posts.find(function (one) { return one.id === id; });
          sieve.hidden = !!id || !posts.length;
          document.title = post ? post.title + ' · Profiles' : first;
          document.querySelectorAll('.language a').forEach(function (other) { other.href = other.getAttribute('href').split('?')[0] + (id ? '?post=' + encodeURIComponent(id) : ''); });
          if (post) { box.replaceChildren(whole(post, posts)); return; }
          if (id) { calm(WORDS['news.gone']); box.firstChild.append(button(WORDS['news.back'], function () { go(''); })); return; }
          var word = search.value.trim().toLowerCase();
          var list = posts.filter(function (one) { return (!kind || one.category === kind) && (!word || (one.title + ' ' + one.summary + ' ' + one.text).toLowerCase().includes(word)); });
          if (!list.length) { calm(posts.length ? WORDS['news.nothing'] : WORDS.empty); return; }
          var featured = !kind && !word;
          var rest = make('div', 'more');
          list.slice(featured ? 1 : 0).forEach(function (one) { rest.append(card(one)); });
          box.replaceChildren(rest);
          if (featured) { box.prepend(card(list[0], true)); }
        };
        var load = function () {
          fetch(SERVER).then(function (answer) { if (!answer.ok) { throw new Error(answer.status); } return answer.json(); })
            .then(function (all) { posts = all; draw(); }).catch(function () { sieve.hidden = true; calm(WORDS['news.failed'], true); });
        };
        sieve.addEventListener('click', function (event) {
          var chosen = event.target.closest('[data-kind]');
          if (!chosen) { return; }
          kind = chosen.dataset.kind;
          sieve.querySelectorAll('[data-kind]').forEach(function (one) { one.classList.toggle('quiet', one !== chosen); });
          draw();
        });
        search.addEventListener('input', draw);
        addEventListener('popstate', draw);
        load();
      })();
      """.replace("\\\\", "\\");
}
