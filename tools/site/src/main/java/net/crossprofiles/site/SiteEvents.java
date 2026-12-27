package net.crossprofiles.site;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.Present;

/** The calendar with all events. Its dates, coins, and things come from the same classes as in the addon, so both always agree. */
final class SiteEvents {

  /** Where the days of the server begin. */
  private static final ZoneId ZONE = ZoneId.of("Europe/Berlin");
  private static final int FIRST_YEAR = 2026;
  private static final int YEARS = 12;
  private static final List<Festival> ORDER = List.of(Festival.EASTER, Festival.CHRISTMAS, Festival.NEW_YEAR);

  private final SitePage page;

  SiteEvents(SitePage page) {
    this.page = page;
  }

  void write() {
    SitePage p = this.page;
    p.open("calendar");
    p.add("<div class=\"plate almanac\">\n<div class=\"turn\"><button class=\"button\" data-step=\"-1\" aria-label=\"%s\">&lt;</button><h3 aria-live=\"polite\"></h3><button class=\"button\" data-step=\"1\" aria-label=\"%s\">&gt;</button>\n"
            + "<p><button class=\"button\" data-view=\"month\">%s</button><button class=\"button\" data-view=\"year\">%s</button><button class=\"button\" data-view=\"today\">%s</button></p></div>\n<div class=\"sheet\"></div>\n<ul class=\"legend\"></ul>\n<p class=\"zone\">%s</p>\n</div>\n",
        p.text("calendar.before"), p.text("calendar.after"), p.text("calendar.month"), p.text("calendar.year"), p.text("calendar.today"), p.text("calendar.zone"));
    p.add("<ul class=\"grid festivals\">\n");
    for (Festival festival : ORDER) {
      this.card(festival);
    }
    p.add("</ul>\n</section>\n");
    for (Festival festival : ORDER) {
      this.detail(festival);
    }
    p.add("<script>\nvar EVENTS = %s;\nvar WORDS = %s;\n", this.dates(), p.words("event.now", "event.soon", "event.past", "event.starts", "event.ends", "unit.days", "unit.hours", "unit.minutes", "unit.seconds", "calendar.none"));
    p.raw(SCRIPT);
    p.add("</script>\n");
  }

  private String name(Festival festival) {
    return this.page.addon("event." + festival.key() + ".title");
  }

  private static String picture(Festival festival) {
    return "news_" + festival.key() + ".png";
  }

  private void card(Festival festival) {
    SitePage p = this.page;
    p.add("<li data-event=\"%1$s\"><button type=\"button\" class=\"open\" data-open=\"%1$s\"><img src=\"%2$simg/%3$s\" alt=\"\" width=\"234\" height=\"132\"></button><div class=\"head\"><h3>%4$s</h3><span class=\"state\"></span></div>\n"
            + "<p class=\"when\">%5$s</p><div class=\"count\"></div><p class=\"coins\"><img src=\"%2$simg/icon_coin.png\" alt=\"\">%6$s</p><p class=\"buttons\"><button type=\"button\" class=\"button\" data-open=\"%1$s\">%7$s</button></p></li>\n",
        festival.key(), p.root(), picture(festival), this.name(festival), p.text("season." + festival.key()), p.addon("event.upTo").replace("%s", String.valueOf(festival.total())), p.text("event.details"));
  }

  private void detail(Festival festival) {
    SitePage p = this.page;
    p.add("<dialog class=\"detail\" id=\"%1$s\" data-event=\"%1$s\" aria-label=\"%2$s\"><div class=\"plate\"><img class=\"wide\" src=\"%3$simg/%4$s\" alt=\"\" width=\"234\" height=\"132\">\n<div class=\"head\"><h3>%2$s</h3><span class=\"state\"></span></div><p>%5$s</p><div class=\"count\"></div>\n"
            + "<dl><dt>%6$s</dt><dd class=\"from\"></dd><dt>%7$s</dt><dd class=\"to\"></dd><dt>%8$s</dt><dd>%9$s</dd></dl>\n<h4>%10$s</h4><ul class=\"things\">\n",
        festival.key(), this.name(festival), p.root(), picture(festival), p.text("event." + festival.key() + "Info"), p.text("event.from"), p.text("event.to"), p.text("event.reward"),
        p.addon("event.upTo").replace("%s", String.valueOf(festival.total())), p.text("event.items"));
    for (Present thing : festival.items()) {
      boolean frame = thing.catalog() == Catalog.FRAMES;
      p.add("<li>%s<span>%s</span></li>\n", p.picture(thing.item(), thing.catalog()), p.addon((frame ? "frame." : "decoration.") + thing.item().id()));
    }
    String command = "/profile " + p.addon("commands.words." + festival.key());
    p.add("</ul>\n<h4>%s</h4><p><button class=\"type\" type=\"button\" data-name=\"%s\"><code>%s</code></button></p>\n<h4>%s</h4><img class=\"wide\" loading=\"lazy\" src=\"%simg/page-%s.png\" alt=\"\" width=\"1158\" height=\"801\">\n<p class=\"buttons\"><button type=\"button\" class=\"button close\">%s</button></p></div></dialog>\n",
        p.text("event.command"), command, command, p.text("event.preview"), p.root(), festival.key().replace('_', '-'), p.text("event.close"));
  }

  /** Start and end of every edition in milliseconds. The end is the midnight after the last day. */
  private String dates() {
    StringBuilder json = new StringBuilder("[");
    for (Festival festival : ORDER) {
      json.append(json.length() > 1 ? "," : "").append("{key:'").append(festival.key()).append("',name:'").append(this.name(festival).replace("'", "\\'")).append("',times:[");
      LocalDate day = LocalDate.of(FIRST_YEAR, 1, 2);
      for (int i = 0; i < YEARS; i++) {
        LocalDate first = festival.season().next(day);
        LocalDate last = festival.season().nextEnd(day);
        json.append(i > 0 ? "," : "").append("['").append(first).append("','").append(last).append("',").append(first.atStartOfDay(ZONE).toInstant().toEpochMilli()).append(',')
            .append(last.plusDays(1).atStartOfDay(ZONE).toInstant().toEpochMilli()).append(']');
        day = last.plusDays(1);
      }
      json.append("]}");
    }
    return json.append("]").toString();
  }

  private static final String SCRIPT = """
      (function () {
        var language = document.documentElement.lang;
        var iso = function (day) { return day.getFullYear() + '-' + String(day.getMonth() + 1).padStart(2, '0') + '-' + String(day.getDate()).padStart(2, '0'); };
        var nice = function (text, options) { return new Date(text + 'T12:00').toLocaleDateString(language, options || { day: 'numeric', month: 'long', year: 'numeric' }); };
        var make = function (tag, name, text) { var one = document.createElement(tag); if (name) { one.className = name; } if (text !== undefined) { one.textContent = text; } return one; };
        var sheet = document.querySelector('.sheet');
        var legend = document.querySelector('.legend');
        var title = document.querySelector('.turn h3');
        var shown = new Date();
        shown.setDate(1);
        var view = 'month';
        var on = function (day) {
          var found = null;
          EVENTS.forEach(function (event) { event.times.forEach(function (time) { if (day >= time[0] && day <= time[1]) { found = event; } }); });
          return found;
        };
        // The edition that runs right now, or the next one.
        var next = function (event) { return event.times.find(function (time) { return time[3] > Date.now(); }) || event.times[event.times.length - 1]; };
        var state = function (time) { return Date.now() < time[2] ? 'soon' : Date.now() < time[3] ? 'now' : 'past'; };
        var chip = function (time) { return make('span', 'state ' + state(time), WORDS['event.' + state(time)]); };
        var days = function (year, month, names) {
          var box = make('div', 'days');
          if (names) { for (var name = 0; name < 7; name++) { box.append(make('b', '', new Date(2024, 0, 1 + name).toLocaleDateString(language, { weekday: 'short' }))); } }
          for (var gap = (new Date(year, month, 1).getDay() + 6) % 7; gap > 0; gap--) { box.append(make('i')); }
          for (var day = 1; day <= new Date(year, month + 1, 0).getDate(); day++) {
            var date = iso(new Date(year, month, day));
            var event = on(date);
            var cell = make(event ? 'button' : 'span', (event ? 'event ' + event.key : '') + (date === iso(new Date()) ? ' today' : ''), day);
            if (event) { cell.type = 'button'; cell.dataset.open = event.key; cell.title = event.name; }
            box.append(cell);
          }
          return box;
        };
        var draw = function () {
          var year = shown.getFullYear();
          var month = shown.getMonth();
          title.textContent = view === 'year' ? year : shown.toLocaleDateString(language, { month: 'long', year: 'numeric' });
          document.querySelectorAll('[data-view]').forEach(function (button) { button.classList.toggle('quiet', button.dataset.view !== view); });
          sheet.className = 'sheet ' + view;
          sheet.replaceChildren();
          if (view === 'year') {
            for (var i = 0; i < 12; i++) {
              var small = make('div', 'small');
              var name = make('button', 'month', new Date(year, i, 1).toLocaleDateString(language, { month: 'long' }));
              name.type = 'button';
              name.dataset.month = i;
              small.append(name, days(year, i, false));
              sheet.append(small);
            }
          } else {
            sheet.append(days(year, month, true));
          }
          var from = iso(new Date(year, view === 'year' ? 0 : month, 1));
          var to = iso(new Date(year, view === 'year' ? 12 : month + 1, 0));
          var lines = [];
          EVENTS.forEach(function (event) { event.times.forEach(function (time) { if (time[0] <= to && time[1] >= from) { lines.push([event, time]); } }); });
          lines.sort(function (one, two) { return one[1][0] < two[1][0] ? -1 : 1; });
          legend.replaceChildren();
          lines.forEach(function (line) {
            var item = make('li');
            var button = make('button', 'line');
            button.type = 'button';
            button.dataset.open = line[0].key;
            button.append(make('i', line[0].key), make('strong', '', line[0].name), make('span', '', nice(line[1][0], { day: 'numeric', month: 'short' }) + ' – ' + nice(line[1][1], { day: 'numeric', month: 'short', year: 'numeric' })), chip(line[1]));
            item.append(button);
            legend.append(item);
          });
          if (!lines.length) { legend.append(make('li', 'none', WORDS['calendar.none'])); }
        };
        var tick = function () {
          document.querySelectorAll('[data-event]').forEach(function (box) {
            var event = EVENTS.find(function (one) { return one.key === box.dataset.event; });
            var time = next(event);
            var running = state(time) === 'now';
            var left = Math.max(0, Math.floor(((running ? time[3] : time[2]) - Date.now()) / 1000));
            var parts = [[Math.floor(left / 86400), 'unit.days'], [Math.floor(left / 3600) % 24, 'unit.hours'], [Math.floor(left / 60) % 60, 'unit.minutes'], [left % 60, 'unit.seconds']];
            var count = box.querySelector('.count');
            if (!count.childElementCount) {
              count.append(make('small'));
              parts.forEach(function (part) { var tile = make('span'); tile.append(make('b'), make('i', '', WORDS[part[1]])); count.append(tile); });
              box.querySelector('.head .state').replaceWith(chip(time));
              var when = box.querySelector('.when');
              if (when) { when.textContent = nice(time[0]) + ' – ' + nice(time[1]); } else { box.querySelector('.from').textContent = nice(time[0]); box.querySelector('.to').textContent = nice(time[1]); }
            }
            count.querySelector('small').textContent = WORDS[running ? 'event.ends' : 'event.starts'];
            count.querySelectorAll('b').forEach(function (number, i) { number.textContent = String(parts[i][0]).padStart(2, '0'); });
          });
        };
        var open = function (key) { var dialog = document.getElementById(key); if (dialog && !dialog.open) { dialog.showModal(); dialog.scrollTop = 0; history.replaceState(null, '', '#' + key); } };
        document.querySelectorAll('.detail').forEach(function (dialog) {
          dialog.addEventListener('close', function () { history.replaceState(null, '', location.pathname); });
          dialog.addEventListener('click', function (event) { if (event.target === dialog || event.target.closest('.close')) { dialog.close(); } });
        });
        document.addEventListener('click', function (event) {
          var button = event.target.closest('[data-step], [data-view], [data-open], [data-month]');
          if (!button) { return; }
          var data = button.dataset;
          if (data.open) { open(data.open); return; }
          if (data.step) { shown = new Date(shown.getFullYear() + (view === 'year' ? +data.step : 0), shown.getMonth() + (view === 'year' ? 0 : +data.step), 1); }
          if (data.month) { shown = new Date(shown.getFullYear(), +data.month, 1); view = 'month'; }
          if (data.view === 'today') { shown = new Date(); shown.setDate(1); view = 'month'; } else if (data.view) { view = data.view; }
          draw();
        });
        draw();
        tick();
        setInterval(tick, 1000);
        if (location.hash.length > 1) { open(decodeURIComponent(location.hash.slice(1))); }
      })();
      """;
}
