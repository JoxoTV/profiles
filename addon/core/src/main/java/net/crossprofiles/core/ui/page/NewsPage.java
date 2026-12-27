package net.crossprofiles.core.ui.page;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.crossprofiles.core.shared.News;
import net.crossprofiles.core.shared.News.Post;
import net.crossprofiles.core.shared.ProfileLinks;
import net.crossprofiles.core.ui.ProfilePalette;
import net.crossprofiles.core.ui.TextWrap;

/** The news about Profiles: a list with pictures, and every post in full. New ones have a mark until somebody opens them. */
public final class NewsPage extends CardPage {

  /** One line of a post after it has been wrapped. */
  private record Line(String text, int color, float indent, float height, boolean dot) {
  }

  private static final float[] LIST = {54, 74, 330, 176};
  private static final float CARD_H = 56.0F;
  private static final float[] READ = {54, 52, 96, 16};
  /** Size of a picture in its file. */
  private static final int PICTURE_W = 234;
  private static final int PICTURE_H = 132;
  private static final float[] HEAD = {54, 50, 330, 70};
  private static final float[] BODY = {54, 123, 330, 108};
  private static final float[] NEWER = {54, 234, 20, 16};
  private static final float[] OLDER = {364, 234, 20, 16};
  private static final float[] LINK = {139, 234, 160, 16};
  private static final int MOST_READ = 60;

  private final Supplier<List<Post>> posts;
  private final Consumer<String> opens;
  /** The open post, or null while the list is there. */
  private Post open;
  private String category = "";
  private float scroll;
  private List<Line> lines = List.of();
  private Post wrapped;

  /**
   * @param posts all posts, or null while they are on their way
   * @param opens opens a page of the website
   */
  public NewsPage(PageHost host, Supplier<List<Post>> posts, Consumer<String> opens) {
    super(host, ProfilePalette.of("starry_sky"));
    this.posts = posts;
    this.opens = opens;
  }

  // --- what somebody has read ---

  /** Posts that this player has not opened yet. */
  public static int unread(PageHost host, List<Post> posts) {
    int unread = 0;
    List<String> read = read(host);
    for (Post post : posts == null ? List.<Post>of() : posts) {
      unread += read.contains(post.id) ? 0 : 1;
    }
    return unread;
  }

  private static List<String> read(PageHost host) {
    return List.of(host.recall("news").split(","));
  }

  private void markRead(List<Post> seen) {
    List<String> read = new ArrayList<>(read(this.host));
    boolean changed = false;
    for (Post post : seen) {
      if (!read.contains(post.id)) {
        read.add(post.id);
        changed = true;
      }
    }
    if (changed) {
      this.host.remember("news", String.join(",", read.subList(Math.max(0, read.size() - MOST_READ), read.size())));
    }
  }

  // --- the list ---

  private List<Post> shown() {
    List<Post> all = this.posts.get();
    List<Post> shown = new ArrayList<>();
    for (Post post : all == null ? List.<Post>of() : all) {
      if (this.category.isEmpty() || this.category.equals(post.category)) {
        shown.add(post);
      }
    }
    return shown;
  }

  private static float[] chip(int index) {
    return new float[] {154 + index * 38.5F, 52, 37, 16};
  }

  private float[] cardSlot(int index) {
    return new float[] {LIST[0], LIST[1] + index * (CARD_H + 4) - this.scroll, LIST[2] - 8, CARD_H};
  }

  private float reach() {
    if (this.open != null) {
      float height = 0;
      for (Line line : this.lines) {
        height += line.height();
      }
      return Math.max(0, height + 8 - BODY[3]);
    }
    return Math.max(0, this.shown().size() * (CARD_H + 4) - 4 - LIST[3]);
  }

  private String day(Post post) {
    try {
      return DATE.format(LocalDate.parse(post.date));
    } catch (java.time.format.DateTimeParseException exception) {
      return post.date;
    }
  }

  @Override
  protected void paint() {
    this.p.pushClip(X, Y, W, H);
    this.layer("page_menu_far.png", 1.5F);
    this.layer("page_menu_middle.png", 3.0F);
    this.layer("page_menu_near.png", 7.0F);
    this.p.rect(X, Y, W, H, 0x70101030);
    if (this.open == null) {
      this.list();
    } else {
      this.post();
    }
    this.p.popClip();
    this.border("page_menu.png", this.text("menu.item.news"), false);
  }

  private void list() {
    List<Post> all = this.posts.get();
    if (all == null || all.isEmpty()) {
      float[] slot = {84, 118, 270, 44};
      this.panel(slot);
      this.p.centered(this.text(all == null ? "news.loading" : "news.empty"), slot, WHITE, 1.0F);
      return;
    }
    int unread = unread(this.host, all);
    this.button(READ, unread > 0 ? ProfilePalette.SUCCESS : this.theme.button(), this.text("news.readAll"));
    for (int i = 0; i <= News.CATEGORIES.size(); i++) {
      String key = i == 0 ? "" : News.CATEGORIES.get(i - 1);
      float[] slot = chip(i);
      boolean chosen = key.equals(this.category);
      this.p.button(slot, chosen ? CHOSEN : this.theme.button(), this.hovered(slot));
      if (i == 0) {
        this.p.centered(this.text("news.all"), slot, WHITE, this.p.fitText(this.text("news.all"), slot[2] - 4, 1.0F));
      } else {
        this.p.texture("icon_" + key + ".png", slot[0] + 12.5F, slot[1] + 2, 12, 12);
        this.explain(slot, this.text("news.category." + key));
      }
    }
    List<Post> shown = this.shown();
    List<String> read = read(this.host);
    this.p.pushClip(LIST[0], LIST[1], LIST[2], LIST[3]);
    for (int i = 0; i < shown.size(); i++) {
      float[] slot = this.cardSlot(i);
      if (slot[1] < LIST[1] + LIST[3] && slot[1] + slot[3] > LIST[1]) {
        this.card(shown.get(i), slot, !read.contains(shown.get(i).id));
      }
    }
    this.p.popClip();
    this.scrollBar(LIST);
  }

  private void card(Post post, float[] slot, boolean fresh) {
    boolean over = this.hovered(slot) && this.hovered(LIST);
    this.p.card(slot, over ? GOLD : fresh ? 0xFF8CA0FF : this.theme.divider(), over ? 0xF0242C5C : 0xE6141A3C);
    this.picture(post, slot[0] + 5, slot[1] + 6, 3);
    float x = slot[0] + 88;
    float width = slot[2] - 94;
    float size = this.p.fitText(post.title, width - (fresh ? 24 : 0), 1.0F);
    this.p.text(post.title, x, slot[1] + 6, over ? GOLD : WHITE, size);
    if (fresh) {
      this.p.card(new float[] {slot[0] + slot[2] - 26, slot[1] + 4, 22, 10}, 0xFFFF8A78, 0xFFB82C3C);
      this.p.centered(this.text("news.new"), slot[0] + slot[2] - 26, slot[1] + 4, 22, 10, WHITE, SMALL);
    }
    float next = this.paragraph(post.summary, x, slot[1] + 18, width, 0xFFC8D0F0, SMALL);
    float foot = Math.max(next + 1, slot[1] + slot[3] - 11);
    this.p.texture("icon_" + News.category(post.category) + ".png", x, foot - 1, 8, 8);
    this.p.text(this.text("news.category." + News.category(post.category)) + " · " + this.day(post) + " · " + post.author, x + 11, foot, MUTED, SMALL);
  }

  /** @param part 3 for a third of its real size */
  private void picture(Post post, float x, float y, int part) {
    float width = (float) PICTURE_W / part;
    float height = (float) PICTURE_H / part;
    this.p.rect(x - 1, y - 1, width + 2, height + 2, 0xFF0A0C20);
    this.p.texture("news_" + News.picture(post.picture) + ".png", x, y, width, height);
  }

  private void scrollBar(float[] area) {
    float reach = this.reach();
    if (reach <= 0) {
      return;
    }
    float handle = Math.max(14, area[3] * area[3] / (area[3] + reach));
    float x = area[0] + area[2] - 4;
    this.p.rect(x, area[1], 3, area[3], 0x60000000);
    this.p.rect(x, area[1] + (area[3] - handle) * this.scroll / reach, 3, handle, GOLD);
  }

  // --- one post ---

  private void post() {
    Post post = this.open;
    this.p.card(HEAD, GOLD, 0xF0101632);
    this.picture(post, HEAD[0] + 2, HEAD[1] + 2, 2);
    float x = HEAD[0] + 125;
    float width = HEAD[2] - 131;
    float next = this.paragraph(post.title, x, HEAD[1] + 6, width, GOLD, 1.0F);
    this.paragraph(post.summary, x, next + 2, width, 0xFFC8D0F0, SMALL);
    this.p.texture("icon_" + News.category(post.category) + ".png", x, HEAD[1] + HEAD[3] - 13, 9, 9);
    this.p.text(this.text("news.category." + News.category(post.category)) + " · " + this.day(post) + " · " + post.author, x + 12, HEAD[1] + HEAD[3] - 11, MUTED, SMALL);
    this.p.card(BODY, this.theme.divider(), 0xF0101632);
    this.wrap(post);
    this.p.pushClip(BODY[0] + 1, BODY[1] + 1, BODY[2] - 2, BODY[3] - 2);
    float y = BODY[1] + 5 - this.scroll;
    for (Line line : this.lines) {
      if (y > BODY[1] - 12 && y < BODY[1] + BODY[3]) {
        if (line.dot()) {
          this.p.rect(BODY[0] + 9, y + 2, 3, 3, GOLD);
        }
        this.p.text(line.text(), BODY[0] + 8 + line.indent(), y, line.color(), 1.0F);
      }
      y += line.height();
    }
    this.p.popClip();
    this.scrollBar(new float[] {BODY[0], BODY[1] + 2, BODY[2] - 1, BODY[3] - 4});
    List<Post> shown = this.shown();
    int index = shown.indexOf(post);
    this.button(NEWER, index > 0 ? this.theme.button() : ProfilePalette.of("eclipse").button(), "<");
    this.button(OLDER, index < shown.size() - 1 ? this.theme.button() : ProfilePalette.of("eclipse").button(), ">");
    this.explain(NEWER, this.text("news.newer"));
    this.explain(OLDER, this.text("news.older"));
    this.button(LINK, ProfilePalette.WATER, this.text("news.website"));
  }

  /** The text only has to be wrapped once. */
  private void wrap(Post post) {
    if (this.wrapped == post) {
      return;
    }
    this.wrapped = post;
    this.lines = new ArrayList<>();
    for (String paragraph : post.text.split("\n", -1)) {
      if (paragraph.isBlank()) {
        this.lines.add(new Line("", WHITE, 0, 5, false));
        continue;
      }
      boolean headline = paragraph.startsWith("# ");
      boolean item = paragraph.startsWith("- ");
      String text = headline || item ? paragraph.substring(2) : paragraph;
      float indent = item ? 9 : 0;
      boolean first = true;
      for (String part : TextWrap.wrap(text, BODY[2] - 22 - indent, piece -> this.p.textWidth(piece, 1.0F))) {
        this.lines.add(new Line(part, headline ? GOLD : item ? 0xFFDCE4FF : WHITE, indent, headline ? 13 : 11, item && first));
        first = false;
      }
    }
  }

  // --- clicks ---

  @Override
  public void scroll(int step) {
    this.scroll = Math.max(0, Math.min(this.reach(), this.scroll + step * (this.open == null ? 30 : 22)));
  }

  private void show(Post post) {
    this.open = post;
    this.scroll = 0;
    this.wrap(post);
    this.markRead(List.of(post));
  }

  /** From a post, the way back leads to the list first. */
  @Override
  protected boolean goesBack() {
    if (this.open == null) {
      return false;
    }
    this.open = null;
    this.scroll = 0;
    return true;
  }

  @Override
  protected void press() {
    List<Post> shown = this.shown();
    if (this.open != null) {
      int index = shown.indexOf(this.open);
      if (index > 0 && this.clicked(NEWER)) {
        this.show(shown.get(index - 1));
      } else if (index < shown.size() - 1 && this.clicked(OLDER)) {
        this.show(shown.get(index + 1));
      } else if (this.clicked(LINK)) {
        this.opens.accept(ProfileLinks.news(this.host.text("profiles.commands.language"), this.open.id));
      }
      return;
    }
    if (this.posts.get() == null || this.posts.get().isEmpty()) {
      return;
    }
    if (this.clicked(READ)) {
      this.markRead(this.posts.get());
      return;
    }
    for (int i = 0; i <= News.CATEGORIES.size(); i++) {
      if (this.clicked(chip(i))) {
        this.category = i == 0 ? "" : News.CATEGORIES.get(i - 1);
        this.scroll = 0;
        return;
      }
    }
    for (int i = 0; i < shown.size(); i++) {
      if (this.hovered(LIST) && this.clicked(this.cardSlot(i))) {
        this.show(shown.get(i));
        return;
      }
    }
  }
}
