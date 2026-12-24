package net.crossprofiles.core.ui;

import java.text.NumberFormat;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.crossprofiles.core.client.CommentDate;
import net.crossprofiles.core.client.CommentEconomy;
import net.crossprofiles.core.client.ProfileModels;
import net.crossprofiles.core.client.ProfileModels.Comment;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;

/**
 * Draws the profile card. It only reads a {@link Scene} and never changes state,
 * so {@link ProfileActivity} stays responsible for input, loading, and saving.
 *
 * <p>Addon Store guideline: slots, icons, and wrapped texts are kept between frames. Only short labels
 * such as coins and rep are built again, because their values can change at any time.
 */
public final class ProfileView {

  /** Looks up a translation. */
  public interface Texts {
    String get(String key, Object... arguments);
  }

  /** Everything one render pass needs. Mouse coordinates are frame coordinates. */
  public static final class Scene {
    public Profile profile;
    public ProfileEditState edit;
    public boolean own;
    public String username = "";
    public UUID favoriteUuid;
    /** Empty when nobody is set, or while the name is still loading. */
    public String favoriteName = "";
    public String favoriteLabel = "";
    public String bio = "";
    public int bioLimit = BioLayout.MAX_LENGTH;
    public int coins;
    public List<FrameInfo> frames = List.of();
    public List<String> ownedFrames = List.of();
    public List<String> ownedDecorations = List.of();
    /** Clock for the animations, in milliseconds. */
    public long time;
    public Predicate<Comment> deletable = comment -> false;
    public String status = "";
    public boolean caretVisible;
    public float mouseX = -1.0F;
    public float mouseY = -1.0F;
  }

  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  private static final int RED = 0xFFFF8A78;
  private static final int GREEN = 0xFF9BE07A;
  private static final int HOVER = 0x22FFFFFF;
  /** Font size of dates and long comments. */
  private static final float SMALL = 0.67F;

  private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.GERMANY);
  private final Texts texts;
  private Pass pass;
  private Painter bioPainter;
  private String bioText;
  private List<String> bioWrapped = List.of();

  public ProfileView(Texts texts) {
    this.texts = texts;
  }

  public void draw(Painter painter, Scene scene) {
    if (this.pass == null || this.pass.p != painter || this.pass.scene != scene) {
      this.pass = new Pass(painter, scene);
    }
    this.pass.draw();
  }

  /** Lines of the bio box. The result stays the same until the text or the layout changes. */
  List<String> bioLines(Painter painter, String text) {
    if (this.bioPainter != painter || !text.equals(this.bioText)) {
      this.bioPainter = painter;
      this.bioText = text;
      this.bioWrapped = BioLayout.wrap(text, BioLayout.TEXT_W, part -> painter.textWidth(part, BioLayout.TEXT_SCALE));
    }
    return this.bioWrapped;
  }

  /** Draws one scene, so the methods do not have to hand the same objects around. */
  private final class Pass {

    private final Painter p;
    private final Scene scene;
    private final Map<String, List<String>> longMessages = new HashMap<>();
    private Profile profile;
    private ProfileEditState edit;
    private ProfilePalette.Theme theme;
    private BadgeCatalog.Badge hoveredBadge;

    private Pass(Painter painter, Scene scene) {
      this.p = painter;
      this.scene = scene;
    }

    private void draw() {
      if (this.profile != this.scene.profile) {
        this.longMessages.clear();
      }
      this.profile = this.scene.profile;
      this.edit = this.scene.edit;
      this.theme = ProfilePalette.of(this.profile.equippedFrame);
      String frame = FrameCatalog.textureFile(this.profile.equippedFrame, this.scene.own);
      this.p.texture(frame, 0, 0, GuiSlots.CANVAS_W, GuiSlots.CANVAS_H);
      this.drawTopRows();
      this.drawBadges();
      this.drawBio();
      this.drawFavorite();
      this.drawTabs();
      if (this.tabOpen(ProfileEditState.Tab.FRAMES)) {
        this.drawFrameShop();
      } else if (this.tabOpen(ProfileEditState.Tab.DECORATIONS)) {
        this.drawDecorationShop();
      } else {
        this.drawComments();
      }
      if (!this.scene.own) {
        this.drawCommentBar();
        this.drawTierPopup();
      }
      this.drawBadgeInfo();
      this.drawStatus();
    }

    /** Dark strip like on Discord, only as wide as its badges. Players without badges have none. */
    private void drawBadges() {
      this.hoveredBadge = null;
      List<BadgeCatalog.Badge> badges = BadgeCatalog.of(this.profile.badges);
      if (badges.isEmpty()) {
        return;
      }
      float[] slot = GuiSlots.BADGES;
      int shown = BadgeCatalog.fitting(badges, slot[2] - 8);
      int more = badges.size() - shown;
      float content = BadgeCatalog.width(badges, shown) + (more > 0 ? BadgeCatalog.GAP + BadgeCatalog.MORE_WIDTH : 0);
      float x = slot[0] + (float) Math.floor((slot[2] - content) / 2.0F);
      this.p.card(new float[] {x - 4, slot[1], content + 8, slot[3]}, this.theme.cardRim(), this.theme.cardFill());
      for (BadgeCatalog.Badge badge : badges.subList(0, shown)) {
        float[] place = {x, slot[1] + 1, badge.width(), BadgeCatalog.HEIGHT};
        this.p.texture(badge.file(), place[0], place[1], place[2], place[3]);
        if (this.hovered(place)) {
          this.hoveredBadge = badge;
        }
        x += badge.width() + BadgeCatalog.GAP;
      }
      if (more > 0) {
        this.p.centered("+" + more, x, slot[1], BadgeCatalog.MORE_WIDTH, slot[3], WHITE, 1.0F);
      }
    }

    /** Name and meaning of the badge under the mouse. */
    private void drawBadgeInfo() {
      if (this.hoveredBadge == null) {
        return;
      }
      String name = ProfileView.this.texts.get("profiles.badge." + this.hoveredBadge.id() + ".name");
      String info = ProfileView.this.texts.get("profiles.badge." + this.hoveredBadge.id() + ".info");
      float[] strip = GuiSlots.BADGES;
      float width = Math.max(this.p.textWidth(name, 1.0F), this.p.textWidth(info, 1.0F)) + 12;
      float[] card = {strip[0], strip[1] + strip[3] + 2, width, 25};
      this.p.card(card, this.theme.cardRim(), this.theme.cardFill());
      this.p.text(name, card[0] + 6, card[1] + 4, GOLD, 1.0F);
      this.p.text(info, card[0] + 6, card[1] + 14, WHITE, 1.0F);
    }

    private void drawTopRows() {
      this.plateText(GuiSlots.HEADER, ProfileView.this.texts.get("profiles.ui.title", this.scene.username.toUpperCase(Locale.ROOT)));
      this.hover(GuiSlots.CLOSE);
      this.stat(GuiSlots.COIN, "icon_coins.png", 16, 16, 8, 0, ProfileView.this.numbers.format(this.scene.coins));
      this.stat(GuiSlots.FLAME, "icon_streak.png", 14, 15, 9, 1, this.text("streak") + " " + this.profile.streak);
      String sign = this.profile.rep >= 0 ? "+" : "";
      this.stat(GuiSlots.REP, "icon_rep.png", 15, 15, 8, 0, this.text("rep") + " " + sign + ProfileView.this.numbers.format(this.profile.rep));

      float[] rank = GuiSlots.RANK;
      this.p.texture(
          RankCatalog.badgeFile(RankCatalog.display(this.profile.rank, this.scene.username)),
          rank[0] + (rank[2] - GuiSlots.BADGE_W) / 2.0F,
          rank[1] + 3.0F,
          GuiSlots.BADGE_W,
          GuiSlots.BADGE_H
      );
      this.p.head(this.profile.uuid, this.scene.username, this.scene.own, GuiSlots.PORTRAIT[0] + 8, GuiSlots.PORTRAIT[1] + 8, 48);
      this.decoration(DecorationCatalog.canonical(this.profile.equippedDecoration), GuiSlots.DECORATION);
    }

    private void decoration(String id, float[] slot) {
      if (!DecorationCatalog.NONE.equals(id)) {
        int picture = DecorationCatalog.frameAt(this.scene.time);
        this.p.sprite(DecorationCatalog.sheetFile(id), picture, DecorationCatalog.FRAMES, slot[0], slot[1], slot[2]);
      }
    }

    /** Icon with its distance to the left edge, moved up by {@code lift}, and a label centered in the rest of the plate. */
    private void stat(float[] slot, String icon, float iconW, float iconH, float left, float lift, String label) {
      float face = slot[3] - 3.0F;
      this.p.texture(icon, slot[0] + left, slot[1] + (float) Math.ceil((face - iconH) / 2.0F) - lift, iconW, iconH);
      this.p.centered(label, slot[0] + left + 1 + iconW, slot[1] + 1, slot[2] - iconW - left - 5, face, WHITE, 1.0F);
    }

    private void drawBio() {
      float[] slot = GuiSlots.BIO;
      this.p.centered(this.text("bioTitle"), slot[0], slot[1] + 4, slot[2], 9, this.theme.mutedText(), 1.0F);
      boolean editing = this.scene.own && this.edit.editingBio;
      String bio = editing ? this.edit.bioDraft : this.scene.bio;
      List<String> lines = ProfileView.this.bioLines(this.p, bio);
      int first = Math.max(0, Math.min(this.edit.bioScroll, BioLayout.maxScroll(lines.size())));
      int end = Math.min(lines.size(), first + BioLayout.VISIBLE_LINES);
      for (int i = first; i < end; i++) {
        this.p.text(lines.get(i), BioLayout.TEXT_X, bioLineY(i - first), WHITE, BioLayout.TEXT_SCALE);
      }
      this.bioScrollbar(first, lines.size());
      if (editing) {
        if (end == lines.size()) {
          this.caret(BioLayout.TEXT_X + this.bioWidth(lines.get(end - 1)), bioLineY(end - 1 - first));
        }
        this.p.left(bio.length() + "/" + this.scene.bioLimit, BioLayout.TEXT_X, GuiSlots.BIO_EDIT[1], 14, this.theme.mutedText(), 1.0F);
      }
      this.editButton(GuiSlots.BIO_EDIT, editing);
    }

    private static float bioLineY(int row) {
      return BioLayout.TEXT_Y + row * BioLayout.LINE_HEIGHT;
    }

    private void bioScrollbar(int first, int lines) {
      int max = BioLayout.maxScroll(lines);
      if (max == 0) {
        return;
      }
      float[] bar = BioLayout.SCROLLBAR;
      float handle = Math.max(8.0F, (float) Math.floor(bar[3] * BioLayout.VISIBLE_LINES / lines));
      this.p.rect(bar[0], bar[1], bar[2], bar[3], this.theme.cardFill());
      this.p.rect(bar[0], bar[1] + Math.round((bar[3] - handle) * first / max), bar[2], handle, this.theme.mutedText());
    }

    private float bioWidth(String text) {
      return this.p.textWidth(text, BioLayout.TEXT_SCALE);
    }

    private void drawFavorite() {
      float[] slot = GuiSlots.FAVORITE;
      this.p.centered(this.text("favorite"), slot[0] + 2, slot[1] + 4, slot[2] - 4, 9, this.theme.mutedText(), 1.0F);
      boolean editing = this.scene.own && this.edit.editingFavorite;
      if (editing) {
        float[] field = GuiSlots.FAVORITE_FIELD;
        this.p.card(field, this.theme.cardRim(), this.theme.cardFill());
        this.field(this.edit.favoriteDraft, field, true);
      } else {
        float size = 24.0F;
        float x = slot[0] + (slot[2] - size) / 2.0F;
        this.p.card(new float[] {x - 1, slot[1] + 14, size + 2, size + 2}, this.theme.cardRim(), this.theme.cardFill());
        UUID uuid = this.scene.favoriteUuid;
        if (uuid != null || !this.scene.favoriteName.isEmpty()) {
          this.p.head(uuid == null ? null : uuid.toString(), this.scene.favoriteName, false, x, slot[1] + 15, size);
        }
        this.p.centered(this.scene.favoriteLabel, slot[0] + 3, slot[1] + 41, slot[2] - 6, 9, WHITE, 1.0F);
      }
      this.editButton(GuiSlots.FAVORITE_EDIT, editing);
    }

    private void editButton(float[] slot, boolean editing) {
      if (!this.scene.own) {
        return;
      }
      this.hover(slot);
      String label = this.text(editing ? "save" : "edit");
      if (editing) {
        this.p.centered(label, slot[0] + 1, slot[1], slot[2] - 2, slot[3] - 1, WHITE, 1.0F);
        return;
      }
      this.p.texture("icon_edit.png", slot[0] + 9, slot[1] + 1, 10, 10);
      this.p.centered(label, slot[0] + 21, slot[1], slot[2] - 27, slot[3] - 1, WHITE, 1.0F);
    }

    private void drawTabs() {
      boolean frames = this.tabOpen(ProfileEditState.Tab.FRAMES);
      boolean decorations = this.tabOpen(ProfileEditState.Tab.DECORATIONS);
      String comments = ProfileView.this.texts.get("profiles.ui.commentsTab", this.profile.commentCount);
      this.tab(GuiSlots.COMMENTS_TAB, comments, !frames && !decorations);
      if (this.scene.own) {
        this.tab(GuiSlots.FRAMES_TAB, this.text("framesTab"), frames);
        this.tab(GuiSlots.DECO_TAB, this.text("decorationsTab"), decorations);
      }
    }

    /** The shops only exist on your own profile. */
    private boolean tabOpen(ProfileEditState.Tab tab) {
      return this.scene.own && this.edit.tab == tab;
    }

    private void tab(float[] slot, String label, boolean active) {
      this.hover(slot);
      if (!active) {
        this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2, 0x50000000);
      }
      this.p.centered(label, slot[0] + 2, slot[1], slot[2] - 4, slot[3] - 2, active ? WHITE : 0xFFD8D8D8, 1.0F);
    }

    private void drawComments() {
      List<Comment> comments = this.profile.comments == null ? List.of() : this.profile.comments;
      if (comments.isEmpty()) {
        this.p.centered(this.text("noComments"), GuiSlots.list(this.scene.own), this.theme.mutedText(), 1.0F);
        return;
      }
      int perPage = GuiSlots.commentsPerPage(this.scene.own);
      int start = this.edit.commentPage * perPage;
      for (int row = 0; row < perPage && start + row < comments.size(); row++) {
        float[] slot = GuiSlots.commentRow(this.scene.own, row);
        if (row > 0) {
          this.p.rect(slot[0], slot[1] - 1, slot[2], 1, this.theme.divider());
        }
        this.comment(comments.get(start + row), slot, GuiSlots.deleteButton(this.scene.own, row));
      }
      this.drawPager(this.edit.commentPage, GuiSlots.pages(comments.size(), perPage));
    }

    private void comment(Comment comment, float[] row, float[] deleteButton) {
      float head = 16.0F;
      this.p.head(comment.authorUuid, comment.authorName, false, row[0] + 1, row[1] + (float) Math.floor((row[3] - head) / 2.0F), head);
      float x = row[0] + head + 7;
      float width = row[2] - head - 24;

      String author = comment.authorName == null || ProfileModels.looksLikeUuid(comment.authorName) ? "" : comment.authorName.trim();
      int rep = comment.repGranted == 0 ? Math.max(1, CommentEconomy.repDelta(comment.coinCost, false)) : comment.repGranted;
      String message = comment.message == null ? "" : comment.message;
      boolean small = this.p.textWidth(message, 1.0F) > width;
      float nameY = row[1] + (small ? 0 : (row[3] - 19.0F) / 2.0F);
      this.p.text(author, x, nameY, this.theme.mutedText(), 1.0F);
      String repLabel = (rep > 0 ? "+" : "") + rep + " Rep";
      float repX = x + this.p.textWidth(author, 1.0F) + 5;
      this.p.text(repLabel, repX, nameY, rep < 0 ? RED : GOLD, 1.0F);
      // The date is smaller than the name and stands on the same line of writing.
      String date = CommentDate.format(comment.createdAt, ZoneId.systemDefault());
      this.p.text(date, repX + this.p.textWidth(repLabel, 1.0F) + 6, nameY + 2, this.theme.mutedText(), SMALL);

      if (small) {
        // Long messages switch to a smaller font and get a second line.
        List<String> lines = this.longMessages.computeIfAbsent(message, text -> this.twoLines(text, width));
        float lineHeight = Math.min(7.0F, (row[3] - 9.0F) / 2.0F);
        for (int i = 0; i < lines.size(); i++) {
          this.p.text(lines.get(i), x, nameY + 9 + i * lineHeight, WHITE, SMALL);
        }
      } else {
        this.p.text(message, x, nameY + 10, WHITE, 1.0F);
      }
      if (this.scene.deletable.test(comment)) {
        this.button(deleteButton, ProfilePalette.DANGER, "x");
      }
    }

    private List<String> twoLines(String message, float width) {
      TextWrap.Width measure = text -> this.p.textWidth(text, SMALL);
      List<String> lines = TextWrap.wrap(message, width, measure);
      if (lines.size() <= 2) {
        return lines;
      }
      return List.of(lines.get(0), TextWrap.ellipsize(lines.get(1) + " " + lines.get(2), width, measure));
    }

    private void drawPager(int page, int pages) {
      if (pages <= 1) {
        return;
      }
      this.pagerButton(GuiSlots.PAGER_PREV, "<", page > 0);
      this.p.centered((page + 1) + "/" + pages, GuiSlots.PAGER_LABEL, WHITE, 1.0F);
      this.pagerButton(GuiSlots.PAGER_NEXT, ">", page < pages - 1);
    }

    private void pagerButton(float[] slot, String label, boolean enabled) {
      this.p.button(slot, this.theme.button(), enabled && this.hovered(slot));
      this.p.centered(label, slot[0], slot[1], slot[2] + 1, slot[3] - 1, enabled ? WHITE : 0xFF9A9A9A, 1.0F);
    }

    private void drawCommentBar() {
      float[] field = GuiSlots.COMMENT_FIELD;
      boolean focused = this.edit.focused == ProfileEditState.Focus.COMMENT;
      if (this.edit.commentDraft.isEmpty() && !focused) {
        this.p.left(this.text("commentPlaceholder"), field[0] + 8, field[1], field[3], this.theme.mutedText(), 1.0F);
      } else {
        this.field(this.edit.commentDraft, field, focused);
      }

      float[] toggle = GuiSlots.SIGN_TOGGLE;
      this.p.button(toggle, this.theme.button(), this.hovered(toggle));
      this.p.centered(this.edit.negativeRep ? "-" : "+", toggle[0], toggle[1], toggle[2] + 1, toggle[3] - 1, this.edit.negativeRep ? RED : GREEN, 1.0F);

      float[] send = GuiSlots.SEND;
      if (this.edit.negativeRep) {
        this.p.button(new float[] {send[0] + 1, send[1], send[2] - 2, send[3]}, ProfilePalette.DANGER, false);
      }
      this.hover(send);
      int coins = this.edit.activeTierCoins();
      this.p.centered(this.text("sendComment"), send[0] + 2, send[1] + 2, send[2] - 4, 11, WHITE, 1.0F);
      this.p.centered(this.tier(coins), send[0] + 2, send[1] + 13, send[2] - 4, 9, GOLD, SMALL);
    }

    private void drawTierPopup() {
      if (!this.edit.pickerOpen || this.edit.tab != ProfileEditState.Tab.COMMENTS) {
        return;
      }
      this.p.card(GuiSlots.TIER_POPUP, this.theme.cardRim(), this.theme.cardFill());
      for (int i = 0; i < GuiSlots.COMMENT_TIERS.length; i++) {
        float[] row = GuiSlots.tierRow(i);
        boolean active = i == this.edit.hoveredTier;
        if (active) {
          this.p.rect(row[0] + 2, row[1] + 1, row[2] - 4, row[3] - 2, this.theme.button().base());
        }
        this.p.centered(this.tier(GuiSlots.COMMENT_TIERS[i]), row, active ? WHITE : this.theme.mutedText(), 1.0F);
      }
    }

    private String tier(int coins) {
      return coins + "c · " + (this.edit.negativeRep ? "-" : "+") + CommentEconomy.repDelta(coins, false) + " Rep";
    }

    private void drawFrameShop() {
      int start = this.edit.framePage * GuiSlots.FRAMES_PER_PAGE;
      for (int i = 0; i < GuiSlots.FRAMES_PER_PAGE && start + i < this.scene.frames.size(); i++) {
        FrameInfo frame = this.scene.frames.get(start + i);
        float[] card = GuiSlots.frameCard(i);
        boolean equipped = frame.id.equals(FrameCatalog.canonical(this.profile.equippedFrame));
        this.shopCard(card, equipped);
        this.p.texture(
            FrameCatalog.thumbFile(frame.id),
            card[0] + (float) Math.floor((card[2] - GuiSlots.THUMB_W) / 2.0F),
            card[1] + 1,
            GuiSlots.THUMB_W,
            GuiSlots.THUMB_H
        );
        this.p.centered(ProfileView.this.texts.get("profiles.frame." + frame.id), card[0] + 2, card[1] + 45, card[2] - 4, 9, WHITE, 1.0F);
        this.shopButton(GuiSlots.frameButton(i), frame.price, equipped, FrameCatalog.owns(this.scene.ownedFrames, frame.id));
      }
      this.drawPager(this.edit.framePage, GuiSlots.pages(this.scene.frames.size(), GuiSlots.FRAMES_PER_PAGE));
    }

    private void drawDecorationShop() {
      List<FrameInfo> decorations = DecorationCatalog.all();
      int start = this.edit.decorationPage * GuiSlots.DECORATIONS_PER_PAGE;
      for (int i = 0; i < GuiSlots.DECORATIONS_PER_PAGE && start + i < decorations.size(); i++) {
        FrameInfo item = decorations.get(start + i);
        float[] card = GuiSlots.decorationCard(i);
        float[] button = GuiSlots.decorationButton(i);
        boolean equipped = item.id.equals(DecorationCatalog.canonical(this.profile.equippedDecoration));
        this.shopCard(card, equipped);
        // Every card shows the decoration on your own head.
        float[] preview = GuiSlots.decorationPreview(i);
        float border = 14.0F * GuiSlots.DECO_PREVIEW_SCALE;
        this.p.head(this.profile.uuid, this.scene.username, true, preview[0] + border, preview[1] + border, 48.0F * GuiSlots.DECO_PREVIEW_SCALE);
        this.decoration(item.id, preview);
        this.p.centered(ProfileView.this.texts.get("profiles.decoration." + item.id), button[0], card[1] + 20, button[2], 9, WHITE, 1.0F);
        this.shopButton(button, item.price, equipped, DecorationCatalog.owns(this.scene.ownedDecorations, item.id));
      }
      this.drawPager(this.edit.decorationPage, GuiSlots.pages(decorations.size(), GuiSlots.DECORATIONS_PER_PAGE));
    }

    private void shopCard(float[] card, boolean equipped) {
      this.p.card(card, equipped ? GOLD : this.theme.cardRim(), this.theme.cardFill());
    }

    private void shopButton(float[] button, int price, boolean equipped, boolean owned) {
      if (equipped) {
        this.p.button(button, ProfilePalette.SUCCESS, false);
        this.p.centered(this.text("equipped"), button[0], button[1], button[2], button[3] - 1, WHITE, 1.0F);
      } else if (owned) {
        this.button(button, this.theme.button(), this.text("equip"));
      } else {
        // Something that is still too expensive gets a quiet button, so affordable things stand out.
        boolean affordable = this.scene.coins >= price;
        String label = ProfileView.this.texts.get("profiles.ui.buyPrice", ProfileView.this.numbers.format(price));
        this.p.button(button, affordable ? ProfilePalette.BUY : this.theme.button(), this.hovered(button));
        this.p.texture("icon_lock.png", button[0] + 5, button[1] + 2, 8, 8);
        this.p.centered(label, button[0] + 13, button[1], button[2] - 16, button[3] - 1, affordable ? WHITE : RED, 1.0F);
      }
    }

    private void drawStatus() {
      if (this.scene.status == null || this.scene.status.isEmpty()) {
        return;
      }
      float width = this.p.textWidth(this.scene.status, 1.0F) + 16;
      float[] slot = {(GuiSlots.CANVAS_W - width) / 2.0F, 2, width, 16};
      this.p.card(slot, this.theme.cardRim(), this.theme.cardFill());
      this.p.centered(this.scene.status, slot, GOLD, 1.0F);
    }

    // --- shared parts ---

    private void plateText(float[] slot, String label) {
      this.p.centered(label, slot[0] + 6, slot[1], slot[2] - 12, slot[3] - 2, WHITE, 1.0F);
    }

    private void button(float[] slot, ProfilePalette.Tones tones, String label) {
      this.p.button(slot, tones, this.hovered(slot));
      this.p.centered(label, slot[0], slot[1], slot[2] + (label.length() == 1 ? 1 : 0), slot[3] - 1, WHITE, 1.0F);
    }

    /** Single-line input that scrolls so the end of a long text stays visible. */
    private void field(String text, float[] slot, boolean focused) {
      float x = slot[0] + 5;
      float width = slot[2] - 10;
      float offset = Math.max(0.0F, this.p.textWidth(text, 1.0F) + 2 - width);
      this.p.pushClip(x, slot[1] + 1, width, slot[3] - 2);
      this.p.left(text, x - offset, slot[1], slot[3], WHITE, 1.0F);
      if (focused) {
        this.caret(x - offset + this.p.textWidth(text, 1.0F), slot[1] + (slot[3] - 8) / 2.0F);
      }
      this.p.popClip();
    }

    private void caret(float x, float y) {
      if (this.scene.caretVisible) {
        this.p.rect(x + 1, y - 1, 1, 9, WHITE);
      }
    }

    private void hover(float[] slot) {
      if (this.hovered(slot)) {
        this.p.rect(slot[0] + 1, slot[1] + 1, slot[2] - 2, slot[3] - 2, HOVER);
      }
    }

    private boolean hovered(float[] slot) {
      return GuiSlots.contains(slot, this.scene.mouseX, this.scene.mouseY);
    }

    private String text(String key) {
      return ProfileView.this.texts.get("profiles.ui." + key);
    }
  }
}
