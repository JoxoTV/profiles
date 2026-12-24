package net.crossprofiles.core.ui;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.BioSanitizer;
import net.crossprofiles.core.client.PlayerNames;
import net.crossprofiles.core.client.ProfileModels;
import net.crossprofiles.core.client.ProfileModels.Comment;
import net.crossprofiles.core.client.ProfileModels.EconomyConfig;
import net.crossprofiles.core.client.ProfileModels.FavoritePerson;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.crossprofiles.core.client.SessionIdentity;
import net.labymod.api.Laby;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.activity.types.SimpleActivity;
import net.labymod.api.client.gui.screen.key.InputType;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.key.MouseButton;
import net.labymod.api.util.I18n;

/**
 * Centered pixel-art profile modal drawn in one render pass.
 * Clicks and typing are handled here, so opening Edit never rebuilds the screen.
 */
@AutoActivity
public class ProfileActivity extends SimpleActivity {

  private static final float MODAL_W = GuiSlots.CANVAS_W;
  private static final float MODAL_H = GuiSlots.CANVAS_H;
  private static final int[] COMMENT_TIERS = {5, 20, 50, 100, 500};
  private static final int COMMENTS_PER_PAGE = 2;
  private static final float FAVORITE_HEAD = 20.0F;
  private static final float COIN_ICON_W = 16.0F;
  private static final float COIN_ICON_H = 17.0F;
  private static final float FLAME_ICON_W = 18.0F;
  private static final float FLAME_ICON_H = 21.0F;
  private static final float CREST_ICON_W = 15.0F;
  private static final float CREST_ICON_H = 19.0F;
  private static final float FONT_NUDGE = 1.5F;
  private static final float COMMENT_HEAD = 14.0F;
  private static final float COMMENT_TEXT_SCALE = 0.76F;
  private static final float SEND_NUDGE_Y = 1.0F;
  private static final float[] BIO_PILL = {246.0F, 134.0F, 34.0F, 14.0F};
  private static final float[] FAVORITE_PILL = {320.0F, 134.0F, 38.0F, 14.0F};
  private static final float BIO_TEXT_X = GuiSlots.BIO[0] + 8.0F;
  private static final float BIO_TEXT_Y = 113.0F;
  private static final float BIO_TEXT_W = GuiSlots.BIO[2] - 14.0F;
  private static final float BIO_TEXT_SCALE = 0.85F;
  private static final int BIO_MAX_LINES = 3;
  private static final int BIO_MAX_LENGTH = 100;

  private enum Tab {
    COMMENTS,
    FRAMES
  }

  private enum Focus {
    NONE,
    BIO,
    FAVORITE,
    COMMENT
  }

  private final CrossProfilesAddon addon;
  private final String targetId;
  private final String displayName;
  private final NumberFormat numbers = NumberFormat.getIntegerInstance(Locale.GERMANY);

  private Profile profile;
  private EconomyConfig economy = new EconomyConfig();
  private List<FrameInfo> frames = FrameCatalog.all();
  private Tab tab = Tab.COMMENTS;
  private Focus focused = Focus.NONE;
  private String status = "";
  private boolean editingBio;
  private boolean editingFavorite;
  private final BioEditSession bioEdit = new BioEditSession();
  private String bioDraft = "";
  private long bioEditStartedAt;
  private String favoriteDraft = "";
  private String commentDraft = "";
  private boolean negativeRep;
  private String resolvedName = "";
  private boolean nameLookupSent;
  private boolean profileHeadLookupSent;
  private String resolvedFavoriteName = "";
  private boolean favoriteNameLookupSent;
  private boolean favoriteHeadLookupSent;
  private boolean pickerOpen;
  private int hoveredTier = -1;
  private int selectedTier;
  private int commentPage;
  private char lastTyped;
  private long lastTypedAt;
  private boolean controlHeld;
  private float mouseX;
  private float mouseY;
  private int localRevision;
  private boolean loadedLive;
  private float originX;
  private float originY;
  private float scale = 1.0F;
  private Icon avatarIcon;
  private String avatarKey = "";
  private Icon favoriteIcon;
  private String favoriteKey = "";
  private final HeadCache headCache = new HeadCache();
  private ScreenContext bioContext;
  private volatile int viewGeneration;
  private volatile boolean disposed;

  public ProfileActivity(CrossProfilesAddon addon, String targetId, String displayName) {
    this.addon = addon;
    String cleanedTarget = PlayerNames.lookupName(targetId);
    this.targetId = cleanedTarget.isEmpty() ? targetId : cleanedTarget;
    String cleanedDisplay = PlayerNames.lookupName(displayName);
    this.displayName = cleanedDisplay.isEmpty() ? "Player" : cleanedDisplay;
  }

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    if (this.profile == null) {
      this.profile = this.addon.profiles().immediateProfile(this.targetId, this.displayName);
      this.bioDraft = this.editableBio(this.profile.bio);
      this.bioEdit.refresh(this.bioDraft);
      this.favoriteDraft = this.favoriteDraftValue();
    }
    this.status = "";
    this.disposed = false;
    this.viewGeneration++;
    this.updateLayout();
    this.resolveFavoriteHead();
    this.resolveProfileHead();
    this.resolveDisplayedName();
    if (!this.loadedLive) {
      this.loadedLive = true;
      this.refreshLive();
    }
  }

  @Override
  public void onCloseScreen() {
    this.disposed = true;
    this.viewGeneration++;
    this.headCache.clear();
    super.onCloseScreen();
  }

  @Override
  public void tick() {
    super.tick();
    this.updateLayout();
    if (!this.isOwnProfile()) {
      this.tab = Tab.COMMENTS;
      this.editingBio = false;
      this.bioEdit.cancel();
      this.editingFavorite = false;
      if (this.focused == Focus.BIO || this.focused == Focus.FAVORITE) {
        this.focused = Focus.NONE;
      }
    }
    this.clampCommentPage();
  }

  @Override
  public boolean shouldDocumentHandleKey(Key key, InputType type) {
    if (this.isTyping()) {
      return false;
    }
    return super.shouldDocumentHandleKey(key, type);
  }

  @Override
  public boolean keyPressed(Key key, InputType type) {
    this.syncEditFocus();
    if (key == Key.L_CONTROL || key == Key.R_CONTROL) {
      this.controlHeld = true;
    }
    if (this.focused != Focus.NONE && key != null) {
      if (key == Key.ESCAPE) {
        this.cancelEdit();
        return true;
      }
      if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
        if (this.focused == Focus.BIO || this.editingBio) {
          this.saveBio();
        } else if (this.focused == Focus.FAVORITE || this.editingFavorite) {
          this.saveFavorite();
        } else if (this.focused == Focus.COMMENT && !this.isOwnProfile()) {
          this.sendComment(this.activeTierCoins());
        }
        return true;
      }
      if (key == Key.BACK) {
        this.backspace();
        return true;
      }
      if ((this.focused == Focus.BIO || this.editingBio) && key == Key.DELETE) {
        this.deleteBioForward();
        return true;
      }
      if ((this.focused == Focus.BIO || this.editingBio) && key == Key.A && this.controlHeld) {
        if (!this.bioEdit.editing()) {
          this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
        }
        this.bioEdit.selectAll();
        return true;
      }
      return true;
    }
    boolean handled = super.keyPressed(key, type);
    if (key == Key.ESCAPE && !this.isTyping()) {
      ProfileOpener.close();
      return true;
    }
    return handled;
  }

  @Override
  public boolean keyReleased(Key key, InputType type) {
    if (key == Key.L_CONTROL || key == Key.R_CONTROL) {
      this.controlHeld = false;
    }
    return super.keyReleased(key, type);
  }

  @Override
  public boolean charTyped(Key key, char character) {
    this.syncEditFocus();
    if (this.focused == Focus.NONE) {
      return super.charTyped(key, character);
    }
    this.typeCharacter(character);
    return true;
  }

  public void typeCharacter(char character) {
    this.syncEditFocus();
    if (character == 1 && (this.focused == Focus.BIO || this.editingBio)) {
      if (!this.bioEdit.editing()) {
        this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
      }
      this.bioEdit.selectAll();
      return;
    }
    if (this.focused == Focus.NONE || character < 32 || character == 127) {
      return;
    }
    long now = System.currentTimeMillis();
    if (character == this.lastTyped && now - this.lastTypedAt < 20L) {
      return;
    }
    this.lastTyped = character;
    this.lastTypedAt = now;
    this.append(character);
  }

  private void syncEditFocus() {
    if (this.editingBio) {
      this.focused = Focus.BIO;
    } else if (this.editingFavorite) {
      this.focused = Focus.FAVORITE;
    }
  }

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button == null || !button.isLeft() || mouse == null) {
      return super.mouseClicked(mouse, button);
    }
    this.mouseX = mouse.getX();
    this.mouseY = mouse.getY();
    this.updatePickerHover();
    if (this.handleClick()) {
      this.syncEditFocus();
      return true;
    }
    if (!this.editingBio && !this.editingFavorite) {
      this.focused = Focus.NONE;
    }
    return true;
  }

  @Override
  public void render(ScreenContext context) {
    this.updateLayout();
    this.bioContext = context;
    if (context.mouse() != null) {
      this.mouseX = context.mouse().getX();
      this.mouseY = context.mouse().getY();
    }
    this.updatePickerHover();
    // A focused activity document draws LabyMod's green focus rectangle. The profile handles its own clicks.
    if (this.document() != null && this.document().isFocused()) {
      this.document().setFocused(false);
    }
    GuiDraw.rect(context, 0, 0, this.screenWidth(), this.screenHeight(), 0x99000000);
    super.render(context);
    this.drawProfile(context);
    this.drawToast(context);
  }

  public boolean isTyping() {
    return this.focused != Focus.NONE || this.editingBio || this.editingFavorite;
  }

  private void refreshLive() {
    int revision = this.localRevision;
    int generation = this.viewGeneration;
    this.addon.profiles().refreshLive(this.targetId, loaded -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (loaded == null || this.editingBio || this.editingFavorite || this.isTyping()) {
        return;
      }
      if (revision != this.localRevision) {
        return;
      }
      this.profile = loaded;
      this.bioDraft = this.editableBio(loaded.bio);
      this.bioEdit.refresh(this.bioDraft);
      this.favoriteDraft = this.favoriteDraftValue();
      this.clampCommentPage();
      this.resolveFavoriteHead();
      this.resolveProfileHead();
      this.resolveDisplayedName();
    }, error -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      this.status = I18n.translate("profiles.ui.loadError");
    });
  }

  private void drawProfile(ScreenContext context) {
    if (this.profile == null) {
      return;
    }
    this.resolveDisplayedName();
    this.resolveFavoriteName();
    this.resolveProfileHead();
    this.resolveFavoriteHead();
    String frameId = FrameCatalog.canonical(this.profile.equippedFrame);
    GuiDraw.pixelIcon(
        context,
        GuiTextures.icon(GuiTextures.frameFile(frameId)),
        this.originX,
        this.originY,
        MODAL_W * this.scale,
        MODAL_H * this.scale
    );
    this.drawSlotBevels(context, frameId);

    String username = this.shownUsername();
    String rank = RankCatalog.display(this.profile.rank, username);
    this.drawHeader(context, I18n.translate("profiles.ui.title", username.toUpperCase(Locale.ROOT)));
    this.drawIconGroup(context, "icon_coins.png", COIN_ICON_W, COIN_ICON_H, this.numbers.format(this.viewerCoins()), GuiSlots.COIN, 0xFFFFD660, 1.0F, 1.0F, 0.0F, -4.5F, 0.5F);
    this.drawIconGroup(
        context,
        "icon_streak.png",
        FLAME_ICON_W,
        FLAME_ICON_H,
        I18n.translate("profiles.ui.streak") + " " + this.profile.streak,
        GuiSlots.FLAME,
        0xFFFFD660,
        0.9F,
        0.0F,
        0.0F,
        -3.0F,
        -1.0F
    );
    this.drawIconGroup(context, "icon_rep.png", 12.0F, 12.0F, this.repLabel(), GuiSlots.REP, 0xFF96DCE6, 0.9F);
    this.drawRankBadge(context, rank);

    this.drawHead(
        context,
        ProfileModels.parseUuid(this.profile.uuid),
        username,
        this.isOwnProfile(),
        GuiSlots.PORTRAIT_HEAD
    );

    boolean own = this.isOwnProfile();
    this.drawBioHeader(context);
    if (this.editingBio && own) {
      this.drawBioEditor(context);
      this.drawEditButton(context, GuiSlots.BIO_EDIT, I18n.translate("profiles.ui.save"));
    } else {
      this.drawBio(context);
      if (own) {
        this.drawEditButton(context, GuiSlots.BIO_EDIT, I18n.translate("profiles.ui.edit"));
      } else {
        this.coverPill(context, this.hiddenEditCover(BIO_PILL), this.bioFill(frameId));
        this.restoreInnerBottomLine(context, BIO_PILL, frameId);
      }
    }

    this.drawFavorite(context, own);

    this.drawTab(
        context,
        GuiSlots.COMMENTS_TAB,
        I18n.translate("profiles.ui.commentsTab", this.profile.commentCount),
        this.tab == Tab.COMMENTS,
        0.0F
    );
    if (own) {
      this.drawTab(context, GuiSlots.FRAMES_TAB, I18n.translate("profiles.ui.framesTab"), this.tab == Tab.FRAMES, -3.0F);
    } else {
      // Other players only get Kommentare. Paint the whole baked Frames shell, including border and bevel.
      this.coverPill(context, this.framesTabCoverSlot(), this.framesTabCover(frameId));
    }

    if (own) {
      this.drawOwnLowerWell(context, frameId);
    }
    if (this.tab == Tab.FRAMES && own) {
      this.drawFrameCards(context);
    } else {
      this.drawComments(context);
      if (!own) {
        this.drawCommentBar(context, false);
      }
    }

    this.drawButton(context, GuiSlots.closeSlot(frameId), "", true, false);
    this.drawCommentPicker(context);
  }

  private void drawBioHeader(ScreenContext context) {
    this.drawCentered(
        context,
        I18n.translate("profiles.ui.bioTitle"),
        new float[] {GuiSlots.BIO[0] + 6.0F, GuiSlots.BIO[1] + 9.0F, GuiSlots.BIO[2] - 12.0F, 9.0F},
        0xFFC8CDD6,
        0.7F
    );
  }

  private void drawBio(ScreenContext context) {
    if (this.isBlankBio(this.profile.bio)) {
      return;
    }
    this.drawBioText(context, this.profile.bio, false);
  }

  private void drawBioEditor(ScreenContext context) {
    // Same coordinates, scale, and scissor as the saved bio, which already renders in-game.
    this.drawBioText(context, this.bioDraft == null ? "" : this.bioDraft, true);
    int limit = this.bioLimit();
    String counter = (this.bioDraft == null ? 0 : this.bioDraft.length()) + "/" + limit;
    GuiDraw.left(
        context,
        counter,
        this.screenX(GuiSlots.BIO[0] + 6.0F),
        this.screenY(GuiSlots.BIO[1] + GuiSlots.BIO[3] - 12.0F),
        8.0F * this.scale,
        0xFFB0B4BE,
        0.62F * this.scale
    );
  }

  private void drawBioText(ScreenContext context, String bio, boolean editing) {
    float textX = BIO_TEXT_X;
    float textY = BIO_TEXT_Y;
    float textW = BIO_TEXT_W;
    float textScale = BIO_TEXT_SCALE;
    float natural = GuiDraw.lineHeight(context) * textScale * this.scale;
    float area = (GuiSlots.BIO_EDIT[1] - 1.0F - textY) * this.scale;
    float lineHeight = Math.min(natural, area / BIO_MAX_LINES);
    float top = this.screenY(textY);
    List<String> lines = this.wrapBio(bio == null ? "" : bio, textW * this.scale);
    context.canvas().scissor().push(
        this.screenX(textX),
        this.screenY(textY),
        textW * this.scale,
        area
    );
    int drawn = 0;
    for (String line : lines) {
      if (drawn >= BIO_MAX_LINES) {
        break;
      }
      if (line != null && !line.isEmpty()) {
        context.canvas().submitText(line, this.screenX(textX), top + drawn * lineHeight, 0xFFFFFFFF, textScale * this.scale, FontFlags.SHADOW);
      }
      drawn++;
    }
    if (editing && this.caretVisible()) {
      String last = lines.isEmpty() ? "" : lines.get(Math.min(Math.max(drawn, 1), lines.size()) - 1);
      float caretX = this.screenX(textX) + this.bioWidth(last);
      float caretY = top + Math.max(0, drawn - 1) * lineHeight;
      context.canvas().submitText("|", caretX, caretY, 0xFFFFFFFF, textScale * this.scale, FontFlags.SHADOW);
    }
    context.canvas().scissor().pop();
  }

  private void drawFavorite(ScreenContext context, boolean own) {
    float[] slot = GuiSlots.FAVORITE;
    this.drawCentered(
        context,
        I18n.translate("profiles.ui.favorite"),
        new float[] {slot[0] + 6.0F, slot[1] + 8.0F, slot[2] - 12.0F, 9.0F},
        0xFFC8CDD6,
        0.7F
    );
    if (this.editingFavorite && own) {
      this.drawEditor(context, this.favoriteDraft, slot[0] + 8.0F, slot[1] + 22.0F, slot[2] - 16.0F, 16.0F, false, this.focused == Focus.FAVORITE);
      this.drawEditButton(context, GuiSlots.FAVORITE_EDIT, I18n.translate("profiles.ui.save"));
      return;
    }
    String favoriteName = this.shownFavoriteName();
    UUID favoriteUuid = this.favoriteUuid();
    float headX = slot[0] + (slot[2] - FAVORITE_HEAD) / 2.0F;
    float headY = slot[1] + 17.0F;
    if (this.emptyFavorite()) {
      this.drawEmptyFavorite(context, headX, headY);
    } else {
      this.drawHeadAt(context, favoriteUuid, favoriteName, false, headX, headY, FAVORITE_HEAD, FAVORITE_HEAD);
    }
    this.drawCentered(
        context,
        this.favoriteLabel(),
        new float[] {slot[0] + 6.0F, slot[1] + 38.0F, slot[2] - 12.0F, 6.0F},
        0xFFD2D2D2,
        0.75F
    );
    if (own) {
      this.drawEditButton(context, GuiSlots.FAVORITE_EDIT, I18n.translate("profiles.ui.edit"));
    } else {
      String frameId = FrameCatalog.canonical(this.profile.equippedFrame);
      this.coverPill(context, this.hiddenEditCover(FAVORITE_PILL), this.favoriteFill(frameId));
      this.restoreInnerBottomLine(context, FAVORITE_PILL, frameId);
    }
  }

  private void drawComments(ScreenContext context) {
    List<Comment> comments = this.profile.comments == null ? new ArrayList<>() : this.profile.comments;
    float[] well = this.commentWell();
    if (comments.isEmpty()) {
      this.drawCentered(context, I18n.translate("profiles.ui.noComments"), well, 0xFFD2D2D2, 0.9F);
      return;
    }
    int pages = this.commentPages();
    boolean pager = pages > 1;
    float[] layout = this.commentListLayout(pager);
    float listX = layout[0];
    float listY = layout[1];
    float listW = layout[2];
    float listH = layout[3];
    float rowH = layout[4];
    int start = this.commentPage * COMMENTS_PER_PAGE;
    context.canvas().scissor().push(this.screenX(listX), this.screenY(listY), listW * this.scale, listH * this.scale);
    for (int row = 0; row < COMMENTS_PER_PAGE; row++) {
      int index = start + row;
      if (index >= comments.size()) {
        break;
      }
      // Page 2 uses the same local row index, so 2/2 sits on the exact Y of 1/2.
      this.drawCommentRow(context, comments.get(index), listX, this.commentRowY(listY, rowH, row), listW, rowH);
      if (row == 0 && index + 1 < comments.size()) {
        float splitY = this.screenY(this.commentRowY(listY, rowH, row) + rowH - 1.0F);
        GuiDraw.rect(
            context,
            this.screenX(listX),
            splitY,
            listW * this.scale,
            Math.max(1.0F, this.scale),
            0x332A2A32
        );
      }
    }
    context.canvas().scissor().pop();
    if (pager) {
      this.drawPager(context, pages);
    }
  }

  private void drawCommentRow(ScreenContext context, Comment comment, float x, float y, float width, float height) {
    float head = Math.min(COMMENT_HEAD, height - 2.0F);
    float headY = y + Math.max(1.0F, (height - head) / 2.0F);
    this.drawHeadAt(
        context,
        ProfileModels.parseUuid(comment.authorUuid),
        comment.authorName,
        false,
        x + 1.0F,
        headY,
        head,
        head
    );
    String author = comment.authorName == null ? "" : comment.authorName.trim();
    if (ProfileModels.looksLikeUuid(author)) {
      author = "";
    }
    int rep = comment.repGranted == 0 ? Math.max(1, comment.coinCost / 5) : comment.repGranted;
    String badge = (rep > 0 ? "+" : "") + rep + " Rep";
    int badgeColor = rep < 0 ? 0xFFFF6B6B : 0xFFFFD660;
    float textX = x + head + 7.0F;
    float textW = width - head - 26.0F;
    float lineH = Math.max(7.0F, height / 2.0F);
    float nameY = y + 1.0F;
    GuiDraw.left(context, author, this.screenX(textX), this.screenY(nameY), lineH * this.scale, 0xFFFFFFFF, COMMENT_TEXT_SCALE * this.scale);
    float nameW = context.canvas().getTextWidth(author) * COMMENT_TEXT_SCALE * this.scale;
    GuiDraw.left(
        context,
        badge,
        this.screenX(textX) + nameW + 4.0F * this.scale,
        this.screenY(nameY),
        lineH * this.scale,
        badgeColor,
        COMMENT_TEXT_SCALE * this.scale
    );
    String message = comment.message == null ? "" : comment.message;
    float messageScale = COMMENT_TEXT_SCALE;
    List<String> lines = this.wrap(context, message, textW * this.scale, messageScale * this.scale);
    String shown = lines.isEmpty() ? "" : lines.get(0);
    GuiDraw.left(
        context,
        shown,
        this.screenX(textX),
        this.screenY(y + lineH - 1.0F),
        lineH * this.scale,
        0xFFD2D2D2,
        messageScale * this.scale
    );
    if (this.isOwnProfile() || this.isSelf(comment.authorUuid)) {
      float[] delete = this.deleteSlot(x, y, width, height);
      this.drawDeleteButton(context, delete);
    }
  }

  private void drawPager(ScreenContext context, int pages) {
    float[] prev = this.pagerPrevSlot();
    float[] label = this.pagerLabelSlot();
    float[] next = this.pagerNextSlot();
    this.drawPagerButton(context, prev, "<", this.commentPage > 0);
    this.drawCentered(context, (this.commentPage + 1) + "/" + pages, label, 0xFFFFFFFF, 0.7F);
    this.drawPagerButton(context, next, ">", this.commentPage < pages - 1);
  }

  private void drawCommentBar(ScreenContext context, boolean own) {
    boolean empty = this.commentDraft.isEmpty();
    String shown = empty && this.focused != Focus.COMMENT
        ? I18n.translate("profiles.ui.commentPlaceholder")
        : this.commentDraft;
    int color = empty && this.focused != Focus.COMMENT ? 0xFF9A9A9A : 0xFFFFFFFF;
    float fieldX = GuiSlots.INPUT[0] + 6.0F;
    float fieldY = GuiSlots.INPUT[1] + 4.0F;
    float fieldW = GuiSlots.INPUT[2] - 12.0F - 22.0F;
    float fieldH = GuiSlots.INPUT[3] - 8.0F;
    context.canvas().scissor().push(this.screenX(fieldX), this.screenY(fieldY), fieldW * this.scale, fieldH * this.scale);
    GuiDraw.left(context, shown, this.screenX(fieldX + 2.0F), this.screenY(fieldY), fieldH * this.scale, color, this.scale);
    if (this.focused == Focus.COMMENT && this.caretVisible()) {
      float caretX = this.screenX(fieldX + 2.0F) + context.canvas().getTextWidth(this.commentDraft) * this.scale;
      float line = GuiDraw.lineHeight(context) * this.scale;
      float caretY = this.screenY(fieldY) + (fieldH * this.scale - line) / 2.0F;
      GuiDraw.rect(context, caretX, caretY, 1.0F, line, 0xFFFFFFFF);
    }
    context.canvas().scissor().pop();
    this.drawSignToggle(context);
    this.drawSendButton(context);
  }

  private void drawSignToggle(ScreenContext context) {
    float[] slot = this.signToggleSlot();
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    boolean hovered = this.inside(this.mouseX, this.mouseY, slot);
    int mark = this.negativeRep ? 0xFFD07070 : 0xFF7DCEA0;
    GuiDraw.raisedBevel(
        context,
        x,
        y,
        w,
        h,
        hovered ? 0xFF3C3C46 : 0xFF2C2C32,
        hovered ? 0xFF6A6A76 : 0xFF4A4A52,
        0xFF16161A,
        0xFF0E0E12,
        this.scale
    );
    GuiDraw.centered(context, this.negativeRep ? "-" : "+", x, y, w, h, mark, 0.85F * this.scale);
  }

  private void drawSendButton(ScreenContext context) {
    float[] slot = this.sendSlot();
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    int tier = this.activeTierCoins();
    int delta = tier / 5;
    float nudge = 2.0F * this.scale;
    if (this.inside(this.mouseX, this.mouseY, slot)) {
      GuiDraw.rect(context, x + this.scale, y + this.scale, w - 2.0F * this.scale, h - 2.0F * this.scale, 0x22FFFFFF);
    }
    if (this.negativeRep) {
      GuiDraw.rect(context, x + this.scale, y + this.scale, w - 2.0F * this.scale, h - 2.0F * this.scale, 0x66A33A3A);
    }
    GuiDraw.centered(
        context,
        I18n.translate("profiles.ui.sendComment"),
        x,
        y + 1.0F * this.scale + nudge,
        w,
        h * 0.52F,
        0xFFFFFFFF,
        0.85F * this.scale
    );
    GuiDraw.centered(
        context,
        tier + "c · " + (this.negativeRep ? "-" : "+") + delta + " Rep",
        x,
        y + h * 0.42F + nudge,
        w,
        h * 0.52F,
        this.negativeRep ? 0xFFFFD0D0 : 0xFFE8FFE8,
        0.62F * this.scale
    );
  }

  private void drawFrameCards(ScreenContext context) {
    List<FrameInfo> visible = FrameCatalog.onlyKnown(this.frames);
    float gap = 4.0F;
    float[] well = this.commentWell();
    float cardW = (well[2] - gap * (visible.size() + 1)) / Math.max(1, visible.size());
    float cardH = well[3] - gap * 2.0F;
    List<String> owned = this.viewerOwnedFrames();
    String equipped = FrameCatalog.canonical(this.profile.equippedFrame);
    for (int i = 0; i < visible.size(); i++) {
      FrameInfo frame = visible.get(i);
      float x = well[0] + gap + i * (cardW + gap);
      float y = well[1] + gap;
      float sx = this.screenX(x);
      float sy = this.screenY(y);
      float sw = cardW * this.scale;
      float sh = cardH * this.scale;
      GuiDraw.insetBevel(context, sx, sy, sw, sh, 0xCC101010, 0xFF5A5A62, 0xFF1A1A1E, 0xFF0A0A0C, this.scale);
      float thumbH = Math.max(18.0F, cardH - 28.0F);
      float thumbW = thumbH * (GuiSlots.CANVAS_W / GuiSlots.CANVAS_H);
      if (thumbW > cardW - 8.0F) {
        thumbW = cardW - 8.0F;
        thumbH = thumbW * (GuiSlots.CANVAS_H / GuiSlots.CANVAS_W);
      }
      float thumbX = x + (cardW - thumbW) / 2.0F;
      float thumbY = y + 2.0F;
      GuiDraw.pixelIcon(
          context,
          GuiTextures.icon(GuiTextures.frameFile(frame.id)),
          this.screenX(thumbX),
          this.screenY(thumbY),
          thumbW * this.scale,
          thumbH * this.scale
      );
      GuiDraw.centered(
          context,
          this.frameName(frame),
          sx + 2.0F,
          this.screenY(thumbY + thumbH),
          sw - 4.0F,
          10.0F * this.scale,
          0xFFFFFFFF,
          0.7F * this.scale
      );
      boolean isOwned = this.ownsFrame(owned, frame.id) || frame.price <= 0;
      boolean isEquipped = FrameCatalog.canonical(frame.id).equals(equipped);
      float[] button = this.frameButtonSlot(i, visible.size());
      if (isEquipped) {
        this.drawEquippedBadge(context, button);
      } else if (isOwned) {
        this.drawButton(context, button, I18n.translate("profiles.ui.equip"), true, false);
      } else {
        this.drawBuyButton(context, button, I18n.translate("profiles.ui.buyPrice", frame.price));
      }
    }
  }

  private void drawEditor(
      ScreenContext context,
      String text,
      float x,
      float y,
      float width,
      float height,
      boolean multiline,
      boolean focused
  ) {
    float sx = this.screenX(x);
    float sy = this.screenY(y);
    float sw = width * this.scale;
    float sh = height * this.scale;
    context.canvas().scissor().push(sx, sy, sw, sh);
    String shown = text == null ? "" : text;
    if (multiline) {
      float line = GuiDraw.lineHeight(context) * this.scale;
      List<String> lines = this.wrap(context, shown, sw - 4.0F, this.scale);
      int maxLines = Math.max(1, (int) ((sh - 2.0F) / line));
      int drawn = 0;
      for (String row : lines) {
        if (drawn >= maxLines) {
          break;
        }
        context.canvas().submitText(row, sx + 2.0F, sy + 1.0F + drawn * line, 0xFFFFFFFF, this.scale, FontFlags.SHADOW);
        drawn++;
      }
      if (focused && this.caretVisible() && drawn > 0) {
        String last = lines.get(Math.min(drawn, lines.size()) - 1);
        float caretX = sx + 2.0F + context.canvas().getTextWidth(last) * this.scale;
        float caretY = sy + 1.0F + (drawn - 1) * line;
        GuiDraw.rect(context, caretX, caretY, 1.0F, line, 0xFFFFFFFF);
      }
    } else {
      GuiDraw.left(context, shown, sx + 2.0F, sy, sh, 0xFFFFFFFF, this.scale);
      if (focused && this.caretVisible()) {
        float caretX = sx + 2.0F + context.canvas().getTextWidth(shown) * this.scale;
        float line = GuiDraw.lineHeight(context) * this.scale;
        GuiDraw.rect(context, caretX, sy + (sh - line) / 2.0F, 1.0F, line, 0xFFFFFFFF);
      }
    }
    context.canvas().scissor().pop();
  }

  private void drawHead(ScreenContext context, UUID uuid, String username, boolean self, float[] slot) {
    float size = Math.min(slot[2], slot[3]) - 2.0F;
    float x = slot[0] + (slot[2] - size) / 2.0F;
    float y = slot[1] + (slot[3] - size) / 2.0F;
    this.drawHeadAt(context, uuid, username, self, x, y, size, size);
  }

  private void drawHeadAt(
      ScreenContext context,
      UUID uuid,
      String username,
      boolean self,
      float localX,
      float localY,
      float width,
      float height
  ) {
    Icon icon = this.portraitIcon(uuid, username, self);
    if (icon == null) {
      return;
    }
    icon.setHoverOffset(0, 0);
    // hovered=false: a mouse-over must not swap the skin for a placeholder figure.
    GuiDraw.pixelIcon(
        context,
        icon,
        this.screenX(localX),
        this.screenY(localY),
        width * this.scale,
        height * this.scale
    );
  }

  private Icon portraitIcon(UUID uuid, String username, boolean preferSelf) {
    UUID real = ProfileModels.realUuid(uuid);
    String key = (preferSelf ? "self" : (real == null ? "" : real.toString())) + "|" + (username == null ? "" : username);
    Icon cached = this.headCache.get(key);
    if (cached != null) {
      return cached;
    }
    Icon created = this.createHead(uuid, username, preferSelf);
    if (created != null) {
      created.setHoverOffset(0, 0);
      this.headCache.put(key, created);
    }
    if (preferSelf) {
      this.avatarIcon = created;
      this.avatarKey = key;
    }
    if (this.profile != null && this.profile.favorite != null && username != null
        && username.equalsIgnoreCase(this.profile.favorite.username)) {
      this.favoriteIcon = created;
      this.favoriteKey = key;
    }
    return created;
  }

  private Icon createHead(UUID uuid, String username, boolean preferSelf) {
    String readable = this.headUsername(username);
    if (preferSelf) {
      ClientPlayer player = Laby.labyAPI().minecraft().getClientPlayer();
      if (player != null && player.profile() != null) {
        Icon live = Icon.head(player.profile());
        if (live.getResourceLocation() != null || readable == null) {
          return live;
        }
      }
      UUID session = ProfileModels.realUuid(SessionIdentity.uuid());
      if (session != null) {
        Icon byId = Icon.head(session);
        if (byId.getResourceLocation() != null || readable == null) {
          return byId;
        }
      }
      if (readable != null) {
        return Icon.head(readable);
      }
      String selfName = this.headUsername(SessionIdentity.name());
      return selfName == null ? null : Icon.head(selfName);
    }
    UUID real = ProfileModels.realUuid(uuid);
    if (real == null && username != null) {
      real = ProfileModels.realUuid(ProfileModels.parseUuid(username));
    }
    if (real != null) {
      Icon byId = Icon.head(real);
      // UUID skin still loading, or not resolved into a texture yet: fall back to the username.
      if (byId.getResourceLocation() != null || readable == null) {
        return byId;
      }
    }
    if (readable == null) {
      return null;
    }
    return Icon.head(readable);
  }

  private String headUsername(String username) {
    if (!this.isReadablePlayerName(username) || this.isNobody(username)) {
      return null;
    }
    String trimmed = PlayerNames.lookupName(username);
    if (trimmed.isEmpty() || ("Player".equals(trimmed) && !trimmed.equals(SessionIdentity.name()))) {
      return null;
    }
    return trimmed;
  }

  private void drawEmptyFavorite(ScreenContext context, float localX, float localY) {
    float x = this.screenX(localX);
    float y = this.screenY(localY);
    float size = FAVORITE_HEAD * this.scale;
    GuiDraw.insetBevel(context, x, y, size, size, 0xFF0E0E12, 0xFF2A2A30, 0xFF050508, 0xFF050508, this.scale);
  }

  private void drawDeleteButton(ScreenContext context, float[] slot) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    boolean hovered = this.inside(this.mouseX, this.mouseY, slot);
    GuiDraw.raisedBevel(
        context,
        x,
        y,
        w,
        h,
        hovered ? 0xFFB03838 : 0xFF942B2B,
        hovered ? 0xFFE07070 : 0xFFC45454,
        0xFF5A1515,
        0xFF2A0A0A,
        this.scale
    );
    GuiDraw.centered(context, "X", x, y, w, h, 0xFFFFFFFF, 0.7F * this.scale);
  }

  private void drawEquippedBadge(ScreenContext context, float[] slot) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    GuiDraw.raisedBevel(context, x, y, w, h, 0xFF1F5A34, 0xFF3E8F5C, 0xFF143D24, 0xFF0C2414, this.scale);
    GuiDraw.centered(
        context,
        I18n.translate("profiles.ui.equipped"),
        x,
        y,
        w,
        h,
        0xFFFFFFFF,
        0.72F * this.scale
    );
  }

  private void drawTab(ScreenContext context, float[] slot, String label, boolean active, float xNudge) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    // Active tabs stay pure white. Inactive tabs stay light gray. Hover never adds a green tint.
    boolean hovered = this.inside(this.mouseX, this.mouseY, slot);
    int color = active || hovered ? 0xFFFFFFFF : 0xFFE6E6E6;
    GuiDraw.centered(context, label, x + xNudge * this.scale, y, w, h, color, this.scale);
  }

  private void drawSlotBevels(ScreenContext context, String frameId) {
    int outline = 0xFF0A0A0C;
    int insetHi = "default_gray".equals(frameId) ? 0xFF8A8994 : 0xFF8A7058;
    int insetSh = "default_gray".equals(frameId) ? 0xFF1A191D : 0xFF120E0A;
    this.overlayInset(context, GuiSlots.BIO, this.bioFill(frameId), insetHi, insetSh, outline);
    this.overlayInset(context, GuiSlots.FAVORITE, this.favoriteFill(frameId), insetHi, insetSh, outline);
    this.overlayInset(context, new float[] {49.0F, 55.0F, 63.0F, 67.0F}, 0xFF0E0E12, insetHi, insetSh, outline);
    this.overlayRaised(context, GuiSlots.HEADER, 0x00000000, 0xFF8A8994, 0xFF2A2A30, outline);
    this.overlayRaised(context, GuiSlots.COIN, 0x00000000, 0xFFE8C460, 0xFF6A4A18, outline);
    this.overlayRaised(context, GuiSlots.FLAME, 0x00000000, 0xFFE8C460, 0xFF6A4A18, outline);
    this.overlayRaised(context, GuiSlots.REP, 0x00000000, 0xFF7EC8D4, 0xFF245868, outline);
    this.overlayRaised(context, GuiSlots.RANK, 0x00000000, 0xFF6FCF78, 0xFF1E5A28, outline);
    this.overlayRaised(context, GuiSlots.COMMENTS_TAB, 0x00000000, 0xFF7EB0D4, 0xFF2A4A68, outline);
    if (this.isOwnProfile()) {
      this.overlayRaised(context, GuiSlots.FRAMES_TAB, 0x00000000, 0xFFC4A070, 0xFF5A4030, outline);
      this.overlayRaised(context, GuiSlots.BIO_EDIT, 0x00000000, 0xFF6A6A74, 0xFF2A2A30, outline);
      this.overlayRaised(context, GuiSlots.FAVORITE_EDIT, 0x00000000, 0xFF6A6A74, 0xFF2A2A30, outline);
    } else {
      this.overlayInset(context, GuiSlots.LIST, this.listFill(frameId), insetHi, insetSh, outline);
      this.overlayInset(context, GuiSlots.INPUT, 0xFF1A1A1E, insetHi, insetSh, outline);
      this.overlayRaised(context, this.sendSlot(), 0x00000000, 0xFF6FCF78, 0xFF1E5A28, outline);
    }
    this.overlayRaised(context, GuiSlots.closeSlot(frameId), 0x00000000, 0xFFC45454, 0xFF5A1515, outline);
  }

  private void overlayInset(ScreenContext context, float[] slot, int fill, int highlight, int shadow, int outline) {
    GuiDraw.insetBevel(
        context,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        0,
        highlight,
        shadow,
        outline,
        this.scale
    );
  }

  private void overlayRaised(ScreenContext context, float[] slot, int fill, int highlight, int shadow, int outline) {
    GuiDraw.raisedBevel(
        context,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        fill,
        highlight,
        shadow,
        outline,
        this.scale
    );
  }

  private void drawEditButton(ScreenContext context, float[] slot, String label) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    float icon = 7.0F * this.scale;
    boolean hovered = this.inside(this.mouseX, this.mouseY, slot);
    GuiDraw.pixelIcon(context, GuiTextures.icon("icon_edit.png"), x + 2.0F * this.scale, y + (h - icon) / 2.0F, icon, icon);
    GuiDraw.centered(
        context,
        label,
        x + 7.0F * this.scale,
        y,
        w - 8.0F * this.scale,
        h,
        hovered ? 0xFFFFF4C2 : 0xFFFFFFFF,
        0.72F * this.scale
    );
  }

  private void drawBuyButton(ScreenContext context, float[] slot, String label) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    boolean hovered = this.inside(this.mouseX, this.mouseY, slot);
    GuiDraw.raisedBevel(
        context,
        x,
        y,
        w,
        h,
        hovered ? 0xFF4A4A54 : 0xFF3A3A42,
        hovered ? 0xFF8A8A96 : 0xFF6A6A74,
        0xFF1A1A1E,
        0xFF0A0A0C,
        this.scale
    );
    float icon = 8.0F * this.scale;
    GuiDraw.pixelIcon(context, GuiTextures.icon("icon_lock.png"), x + 3.0F * this.scale, y + (h - icon) / 2.0F, icon, icon);
    GuiDraw.centered(context, label, x + 8.0F * this.scale, y, w - 10.0F * this.scale, h, 0xFFFFFFFF, 0.72F * this.scale);
  }

  private void drawPagerButton(ScreenContext context, float[] slot, String label, boolean enabled) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    boolean hovered = enabled && this.inside(this.mouseX, this.mouseY, slot);
    GuiDraw.raisedBevel(
        context,
        x,
        y,
        w,
        h,
        hovered ? 0xFF3C3C46 : 0xFF2C2C32,
        hovered ? 0xFF6A6A76 : 0xFF4A4A52,
        0xFF16161A,
        0xFF0E0E12,
        this.scale
    );
    GuiDraw.centered(context, label, x, y, w, h, enabled ? 0xFFFFFFFF : 0xFFC8C8C8, 0.7F * this.scale);
  }

  private void drawButton(ScreenContext context, float[] slot, String label, boolean enabled, boolean active) {
    this.drawButton(context, slot, label, enabled, active, 1.0F);
  }

  private void drawButton(ScreenContext context, float[] slot, String label, boolean enabled, boolean active, float textScale) {
    this.drawButton(context, slot, label, enabled, active, textScale, 0.0F);
  }

  private void drawButton(ScreenContext context, float[] slot, String label, boolean enabled, boolean active, float textScale, float yNudge) {
    this.drawButton(context, slot, label, enabled, active, textScale, yNudge, 0.0F);
  }

  private void drawButton(ScreenContext context, float[] slot, String label, boolean enabled, boolean active, float textScale, float yNudge, float xNudge) {
    float x = this.screenX(slot[0]);
    float y = this.screenY(slot[1]);
    float w = slot[2] * this.scale;
    float h = slot[3] * this.scale;
    // Tabs and buttons draw no hover fill, tint, border, or green active highlight.
    if (label != null && !label.isEmpty()) {
      int color = enabled || active ? 0xFFFFFFFF : 0xFFC8C8C8;
      GuiDraw.centered(context, label, x + xNudge * this.scale, y, w, h, color, textScale * this.scale, yNudge * this.scale);
    }
  }

  private int activeTierCoins() {
    int index = this.hoveredTier >= 0 ? this.hoveredTier : this.selectedTier;
    if (index < 0 || index >= COMMENT_TIERS.length) {
      index = 0;
    }
    return COMMENT_TIERS[index];
  }

  private float[] commentWell() {
    if (this.isOwnProfile()) {
      return new float[] {GuiSlots.LIST[0], GuiSlots.LIST[1], GuiSlots.LIST[2], 78.0F};
    }
    return GuiSlots.LIST;
  }

  private void drawOwnLowerWell(ScreenContext context, String frameId) {
    int fill = this.listFill(frameId);
    int border = this.listBorder(frameId);
    int panel = this.panelFill(frameId);
    // Cover the baked comment field and Senden button, then extend the list box down.
    GuiDraw.rect(context, this.screenX(46.0F), this.screenY(222.0F), 344.0F * this.scale, 32.0F * this.scale, panel);
    float x = this.screenX(GuiSlots.LIST[0]);
    float y = this.screenY(GuiSlots.LIST[1]);
    float w = GuiSlots.LIST[2] * this.scale;
    float h = 78.0F * this.scale;
    GuiDraw.insetBevel(context, x, y, w, h, fill, border, this.panelFill(frameId), 0xFF0A0A0C, this.scale);
  }

  private float[] hiddenEditCover(float[] pill) {
    // Cover the baked Edit pill, stopping above the dark inner bottom line at y=147.
    return new float[] {pill[0], pill[1], pill[2], 147.0F - pill[1]};
  }

  private void restoreInnerBottomLine(ScreenContext context, float[] pill, String frameId) {
    // The baked Edit pill sits on the inner bottom line. Repaint only that span.
    int color = ("mossy_forest".equals(frameId) || "honey_oak".equals(frameId)) ? 0xFF120E0A : 0xFF1A191D;
    GuiDraw.rect(
        context,
        this.screenX(pill[0]),
        this.screenY(147.0F),
        pill[2] * this.scale,
        Math.max(1.0F, this.scale),
        color
    );
  }

  private float[] signToggleSlot() {
    return new float[] {
        GuiSlots.INPUT[0] + GuiSlots.INPUT[2] - 20.0F,
        GuiSlots.INPUT[1] + 7.0F,
        14.0F,
        16.0F
    };
  }

  private float[] commentFieldSlot() {
    return new float[] {GuiSlots.INPUT[0], GuiSlots.INPUT[1], GuiSlots.INPUT[2] - 22.0F, GuiSlots.INPUT[3]};
  }

  private String shownUsername() {
    String stored = this.profile.username == null ? "" : this.profile.username.trim();
    if (this.isConfirmedProfileName(stored)) {
      return stored;
    }
    if (this.isConfirmedProfileName(this.displayName)) {
      return this.displayName.trim();
    }
    if (this.isOwnProfile()) {
      String self = SessionIdentity.name();
      if (this.isReadablePlayerName(self) && (!"Player".equals(self) || !ProfileModels.looksLikeUuid(this.targetId))) {
        return self;
      }
    }
    if (this.isReadablePlayerName(this.resolvedName)) {
      return this.resolvedName.trim();
    }
    return "Player";
  }

  private boolean isReadablePlayerName(String value) {
    if (value == null) {
      return false;
    }
    String trimmed = value.trim();
    return !trimmed.isEmpty() && !ProfileModels.looksLikeUuid(trimmed);
  }

  private boolean isConfirmedProfileName(String value) {
    if (!this.isReadablePlayerName(value)) {
      return false;
    }
    if (!"Player".equals(value.trim())) {
      return true;
    }
    // "Player" is the local placeholder used when a profile was opened by UUID.
    boolean placeholder = ProfileModels.looksLikeUuid(this.displayName) || ProfileModels.looksLikeUuid(this.targetId);
    boolean betterName = this.isReadablePlayerName(this.displayName) && !"Player".equals(this.displayName.trim());
    return !placeholder && !betterName;
  }

  private String repLabel() {
    int rep = this.profile.rep;
    if (rep > 0) {
      return I18n.translate("profiles.ui.rep") + " +" + this.numbers.format(rep);
    }
    if (rep < 0) {
      return I18n.translate("profiles.ui.rep") + " " + this.numbers.format(rep);
    }
    return I18n.translate("profiles.ui.rep") + " +0";
  }

  private void resolveDisplayedName() {
    if (this.profile == null) {
      return;
    }
    String stored = this.profile.username == null ? "" : this.profile.username.trim();
    if (this.isConfirmedProfileName(stored)) {
      return;
    }
    if (this.isConfirmedProfileName(this.displayName)) {
      this.adoptResolvedName(this.displayName.trim());
      return;
    }
    if (this.isOwnProfile() && this.isReadablePlayerName(SessionIdentity.name())) {
      this.adoptResolvedName(SessionIdentity.name());
      return;
    }
    if (this.isReadablePlayerName(this.resolvedName)) {
      this.profile.username = this.resolvedName.trim();
      return;
    }
    if (this.nameLookupSent) {
      return;
    }
    UUID uuid = ProfileModels.realUuid(this.profile.uuid);
    if (uuid == null) {
      uuid = ProfileModels.realUuid(this.targetId);
    }
    if (uuid == null) {
      uuid = ProfileModels.realUuid(stored);
    }
    if (uuid == null) {
      return;
    }
    this.nameLookupSent = true;
    int generation = this.viewGeneration;
    Laby.labyAPI().labyNetController().loadNameByUniqueId(uuid, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.hasException() || !result.isPresent() || result.get() == null || this.profile == null) {
        return;
      }
      String name = result.get().trim();
      if (!this.isReadablePlayerName(name)) {
        return;
      }
      this.adoptResolvedName(name);
      this.avatarKey = "";
    });
  }

  private void adoptResolvedName(String name) {
    this.resolvedName = name;
    if (this.profile != null) {
      this.profile.username = name;
      this.addon.profiles().rememberResolvedName(this.profile.uuid, name);
    }
  }

  private void coverPill(ScreenContext context, float[] slot, int color) {
    GuiDraw.rect(
        context,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        color
    );
  }

  private int bioFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2A231E;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF32251A;
    }
    return 0xFF313139;
  }

  private int favoriteFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2B231E;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF33261A;
    }
    return 0xFF323239;
  }

  private int listFill(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF2C241F;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF34261B;
    }
    return 0xFF33333A;
  }

  private int listBorder(String frameId) {
    if ("mossy_forest".equals(frameId)) {
      return 0xFF605044;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF73553C;
    }
    return 0xFF87868F;
  }

  private int panelFill(String frameId) {
    if ("mossy_forest".equals(frameId) || "honey_oak".equals(frameId)) {
      return 0xFF120E0A;
    }
    return 0xFF1B1A1E;
  }

  private void drawIconGroup(
      ScreenContext context,
      String iconFile,
      float iconWidth,
      float iconHeight,
      String text,
      float[] slot,
      int color,
      float textScale
  ) {
    this.drawIconGroup(context, iconFile, iconWidth, iconHeight, text, slot, color, textScale, 0.0F, 0.0F, 0.0F, FONT_NUDGE);
  }

  private void drawIconGroup(
      ScreenContext context,
      String iconFile,
      float iconWidth,
      float iconHeight,
      String text,
      float[] slot,
      int color,
      float textScale,
      float iconShiftX,
      float iconShiftY,
      float textShiftX,
      float textShiftY
  ) {
    GuiDraw.iconText(
        context,
        GuiTextures.icon(iconFile),
        iconWidth * this.scale,
        iconHeight * this.scale,
        text,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        color,
        textScale * this.scale,
        5.0F * this.scale,
        iconShiftX * this.scale,
        iconShiftY * this.scale,
        textShiftX * this.scale,
        textShiftY * this.scale
    );
  }

  private void drawHeader(ScreenContext context, String title) {
    float[] slot = GuiSlots.HEADER;
    float maxWidth = (slot[2] - 10.0F) * this.scale;
    float textScale = 1.0F;
    while (textScale > 0.45F && context.canvas().getTextWidth(title) * textScale * this.scale > maxWidth) {
      textScale -= 0.05F;
    }
    // Run #22 sat 1.5px high. Center the title in the header bar.
    this.drawBoldCentered(context, title, slot, 0xFFFFFFFF, textScale, 0.0F);
  }

  private void drawRankBadge(ScreenContext context, String rank) {
    float[] slot = GuiSlots.RANK;
    float icon = 12.0F;
    float gap = 4.0F;
    float textScale = 0.85F;
    float textW = context.canvas().getTextWidth(rank) * textScale;
    float groupW = icon + gap + textW;
    float x = slot[0] + Math.max(2.0F, (slot[2] - groupW) / 2.0F);
    float iconY = slot[1] + (slot[3] - icon) / 2.0F;
    GuiDraw.pixelIcon(
        context,
        GuiTextures.icon(RankCatalog.badgeFile(rank)),
        this.screenX(x),
        this.screenY(iconY),
        icon * this.scale,
        icon * this.scale
    );
    float textX = this.screenX(x + icon + gap);
    float textH = GuiDraw.lineHeight(context) * textScale * this.scale;
    float textY = this.screenY(slot[1]) + (slot[3] * this.scale - textH) / 2.0F;
    this.drawBold(context, rank, textX, textY, 0xFFFFFFFF, textScale * this.scale);
  }

  private void drawBoldCentered(ScreenContext context, String text, float[] slot, int color, float textScale, float yNudge) {
    float fitted = textScale;
    float maxWidth = (slot[2] - 8.0F) * this.scale;
    while (fitted > 0.45F && context.canvas().getTextWidth(text) * fitted * this.scale > maxWidth) {
      fitted -= 0.05F;
    }
    float textWidth = context.canvas().getTextWidth(text) * fitted * this.scale;
    float textHeight = GuiDraw.lineHeight(context) * fitted * this.scale;
    float textX = this.screenX(slot[0]) + Math.max(0.0F, (slot[2] * this.scale - textWidth) / 2.0F);
    float textY = this.screenY(slot[1]) + (slot[3] * this.scale - textHeight) / 2.0F + yNudge * this.scale;
    this.drawBold(context, text, textX, textY, color, fitted * this.scale);
  }

  private void drawBold(ScreenContext context, String text, float x, float y, int color, float textScale) {
    context.canvas().submitText(text, x, y, color, textScale, net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags.SHADOW);
    context.canvas().submitText(text, x + 0.6F * this.scale, y, color, textScale, net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags.SHADOW);
  }

  private void drawCentered(ScreenContext context, String text, float[] slot, int color, float textScale) {
    this.drawCentered(context, text, slot, color, textScale, 0.0F);
  }

  private void drawCentered(ScreenContext context, String text, float[] slot, int color, float textScale, float yNudge) {
    GuiDraw.centered(
        context,
        text,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        color,
        textScale * this.scale,
        yNudge * this.scale
    );
  }

  private void drawToast(ScreenContext context) {
    if (this.status == null || this.status.isEmpty()) {
      return;
    }
    float textWidth = context.canvas().getTextWidth(this.status);
    float x = this.originX + (MODAL_W * this.scale - textWidth) / 2.0F;
    float y = Math.max(4.0F, this.originY - 14.0F);
    GuiDraw.raisedBevel(context, x - 6.0F, y - 2.0F, textWidth + 12.0F, 12.0F, 0xEE1A140E, 0xFF3A3228, 0xFF0C0A08, 0xFF050504, 1.0F);
    context.canvas().submitText(this.status, x, y, 0xFFFFD660, FontFlags.SHADOW);
  }

  private void drawCommentPicker(ScreenContext context) {
    if (!this.pickerOpen || this.isOwnProfile() || this.tab != Tab.COMMENTS) {
      return;
    }
    float[] popup = this.popupSlot();
    float x = this.originX + popup[0] * this.scale;
    float y = this.originY + popup[1] * this.scale;
    float w = popup[2] * this.scale;
    float h = popup[3] * this.scale;
    GuiDraw.raisedBevel(context, x, y, w, h, 0xF01C160E, 0xFFE8C460, 0xFF6A5420, 0xFF0E0A06, this.scale);
    float rowH = h / COMMENT_TIERS.length;
    for (int i = 0; i < COMMENT_TIERS.length; i++) {
      float rowY = y + i * rowH;
      if (i == this.hoveredTier) {
        GuiDraw.rect(context, x + 2.0F, rowY + 1.0F, w - 4.0F, rowH - 2.0F, 0xAA483418);
      }
      int delta = COMMENT_TIERS[i] / 5;
      String label = COMMENT_TIERS[i] + "c (" + (this.negativeRep ? "-" : "+") + delta + " Rep)";
      GuiDraw.centered(context, label, x, rowY, w, rowH, 0xFFFFFFFF, 0.8F * this.scale);
    }
  }

  private boolean handleClick() {
    if (this.inside(this.mouseX, this.mouseY, GuiSlots.closeSlot(this.profile == null ? "default_gray" : this.profile.equippedFrame))) {
      this.clickSound();
      ProfileOpener.close();
      return true;
    }
    if (this.pickerOpen && this.hoveredTier >= 0 && !this.isOwnProfile()) {
      this.clickSound();
      this.selectedTier = this.hoveredTier;
      this.sendComment(COMMENT_TIERS[this.selectedTier]);
      return true;
    }
    boolean own = this.isOwnProfile();
    if (own && this.inside(this.mouseX, this.mouseY, GuiSlots.BIO_EDIT)) {
      this.clickSound();
      if (this.editingBio) {
        // A second click delivery right after Edit must not save and close the editor.
        if (System.currentTimeMillis() - this.bioEditStartedAt >= 250L) {
          this.saveBio();
        }
      } else {
        this.editingBio = true;
        this.editingFavorite = false;
        this.focused = Focus.BIO;
        this.bioEdit.begin(this.editableBio(this.profile.bio));
        this.bioDraft = this.bioEdit.draft();
        this.bioEditStartedAt = System.currentTimeMillis();
      }
      return true;
    }
    if (own && this.editingBio && this.inside(this.mouseX, this.mouseY, GuiSlots.BIO)) {
      this.focused = Focus.BIO;
      return true;
    }
    if (own && this.inside(this.mouseX, this.mouseY, GuiSlots.FAVORITE_EDIT)) {
      this.clickSound();
      if (this.editingFavorite) {
        this.saveFavorite();
      } else {
        this.editingFavorite = true;
        this.editingBio = false;
        this.bioEdit.cancel();
        this.focused = Focus.FAVORITE;
        this.favoriteDraft = this.favoriteDraftValue();
      }
      return true;
    }
    if (own && this.editingFavorite && this.insideLocal(
        this.mouseX,
        this.mouseY,
        GuiSlots.FAVORITE[0] + 8.0F,
        GuiSlots.FAVORITE[1] + 22.0F,
        GuiSlots.FAVORITE[2] - 16.0F,
        16.0F
    )) {
      this.focused = Focus.FAVORITE;
      return true;
    }
    if (this.inside(this.mouseX, this.mouseY, GuiSlots.COMMENTS_TAB)) {
      this.clickSound();
      this.tab = Tab.COMMENTS;
      this.pickerOpen = false;
      return true;
    }
    if (own && this.inside(this.mouseX, this.mouseY, GuiSlots.FRAMES_TAB)) {
      this.clickSound();
      this.tab = Tab.FRAMES;
      this.pickerOpen = false;
      this.editingBio = false;
      this.bioEdit.cancel();
      this.editingFavorite = false;
      this.focused = Focus.NONE;
      return true;
    }
    if (this.tab == Tab.FRAMES && own) {
      return this.handleFrameClick();
    }
    if (this.handleCommentClick()) {
      return true;
    }
    if (!own && this.inside(this.mouseX, this.mouseY, this.signToggleSlot())) {
      this.clickSound();
      this.negativeRep = !this.negativeRep;
      return true;
    }
    if (!own && this.inside(this.mouseX, this.mouseY, this.commentFieldSlot())) {
      this.focused = Focus.COMMENT;
      return true;
    }
    if (!own && this.inside(this.mouseX, this.mouseY, this.sendSlot())) {
      this.clickSound();
      this.sendComment(this.activeTierCoins());
      return true;
    }
    return this.insideModal();
  }

  private boolean handleFrameClick() {
    List<FrameInfo> visible = FrameCatalog.onlyKnown(this.frames);
    List<String> owned = this.viewerOwnedFrames();
    String equipped = FrameCatalog.canonical(this.profile.equippedFrame);
    for (int i = 0; i < visible.size(); i++) {
      float[] button = this.frameButtonSlot(i, visible.size());
      if (!this.inside(this.mouseX, this.mouseY, button)) {
        continue;
      }
      FrameInfo frame = visible.get(i);
      boolean isOwned = this.ownsFrame(owned, frame.id) || frame.price <= 0;
      boolean isEquipped = FrameCatalog.canonical(frame.id).equals(equipped);
      if (isEquipped) {
        return true;
      }
      this.clickSound();
      if (isOwned) {
        this.equipFrame(frame.id);
      } else {
        this.buyFrame(frame.id);
      }
      return true;
    }
    return this.inside(this.mouseX, this.mouseY, this.commentWell());
  }

  private boolean handleCommentClick() {
    List<Comment> comments = this.profile.comments == null ? new ArrayList<>() : this.profile.comments;
    int pages = this.commentPages();
    if (pages > 1) {
      if (this.inside(this.mouseX, this.mouseY, this.pagerPrevSlot()) && this.commentPage > 0) {
        this.clickSound();
        this.commentPage--;
        return true;
      }
      if (this.inside(this.mouseX, this.mouseY, this.pagerNextSlot()) && this.commentPage < pages - 1) {
        this.clickSound();
        this.commentPage++;
        return true;
      }
    }
    if (comments.isEmpty()) {
      return false;
    }
    boolean pager = pages > 1;
    float[] layout = this.commentListLayout(pager);
    float listX = layout[0];
    float listY = layout[1];
    float listW = layout[2];
    float rowH = layout[4];
    int start = this.commentPage * COMMENTS_PER_PAGE;
    for (int row = 0; row < COMMENTS_PER_PAGE; row++) {
      int index = start + row;
      if (index >= comments.size()) {
        break;
      }
      Comment comment = comments.get(index);
      if (!(this.isOwnProfile() || this.isSelf(comment.authorUuid))) {
        continue;
      }
      float[] delete = this.deleteSlot(listX, this.commentRowY(listY, rowH, row), listW, rowH);
      if (this.inside(this.mouseX, this.mouseY, delete)) {
        this.clickSound();
        this.deleteComment(comment.id);
        return true;
      }
    }
    return false;
  }

  private void append(char character) {
    if (this.focused == Focus.BIO || this.editingBio) {
      if (!this.bioEdit.editing()) {
        this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
      }
      String before = this.bioEdit.draft();
      boolean selected = this.bioEdit.selectedAll();
      this.bioEdit.type(character, this.bioLimit());
      if (!this.bioFits(this.bioEdit.draft())) {
        this.bioEdit.setDraft(before);
        if (selected) {
          this.bioEdit.selectAll();
        }
      }
      this.bioDraft = this.bioEdit.draft();
    } else if (this.focused == Focus.FAVORITE) {
      if (this.favoriteDraft.length() < 17) {
        this.favoriteDraft = this.favoriteDraft + character;
      }
    } else if (this.focused == Focus.COMMENT && !this.isOwnProfile()) {
      if (this.commentDraft.length() < this.economy.commentMaxLength) {
        this.commentDraft = this.commentDraft + character;
        if (this.commentDraft.length() > this.economy.commentMaxLength) {
          this.commentDraft = this.commentDraft.substring(0, this.economy.commentMaxLength);
        }
      }
    }
  }

  private void backspace() {
    if (this.focused == Focus.BIO || this.editingBio) {
      if (!this.bioEdit.editing()) {
        this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
      }
      this.bioEdit.backspace();
      this.bioDraft = this.bioEdit.draft();
    } else if (this.focused == Focus.FAVORITE && !this.favoriteDraft.isEmpty()) {
      this.favoriteDraft = this.favoriteDraft.substring(0, this.favoriteDraft.length() - 1);
    } else if (this.focused == Focus.COMMENT && !this.commentDraft.isEmpty()) {
      this.commentDraft = this.commentDraft.substring(0, this.commentDraft.length() - 1);
    }
  }

  private void cancelEdit() {
    this.editingBio = false;
    this.editingFavorite = false;
    this.focused = Focus.NONE;
    this.bioEdit.cancel();
    if (this.profile != null) {
      this.bioDraft = this.editableBio(this.profile.bio);
      this.bioEdit.refresh(this.bioDraft);
      this.favoriteDraft = this.favoriteDraftValue();
    }
  }

  private void sendComment(int coinCost) {
    if (this.profile == null || this.profile.uuid == null || this.isOwnProfile()) {
      this.status = I18n.translate("profiles.ui.selfComment");
      this.pickerOpen = false;
      return;
    }
    if (this.commentDraft == null || this.commentDraft.trim().isEmpty()) {
      this.status = I18n.translate("profiles.error.empty_comment");
      this.pickerOpen = false;
      return;
    }
    if (this.alreadyCommentedHere()) {
      this.status = I18n.translate("profiles.error.already_commented");
      this.pickerOpen = false;
      return;
    }
    this.pickerOpen = false;
    int generation = this.viewGeneration;
    this.addon.profiles().postComment(this.profile.uuid, this.commentDraft, coinCost, this.negativeRep, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.ok) {
        this.commentDraft = "";
        this.focused = Focus.NONE;
        this.commentPage = 0;
        this.status = I18n.translate("profiles.ui.commentSent");
      } else {
        this.status = this.errorText(result);
      }
      this.applyLocalProfile();
    });
  }

  private void deleteComment(String id) {
    this.addon.profiles().deleteComment(id, result -> {
      this.status = result.ok
          ? I18n.translate("profiles.ui.commentDeleted")
          : this.errorText(result);
      this.applyLocalProfile();
    });
  }

  private void saveBio() {
    if (!this.editingBio) {
      return;
    }
    if (!this.bioEdit.editing()) {
      this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
    }
    String cleaned = BioSanitizer.clean(this.bioEdit.save()).trim();
    if (cleaned.length() > this.bioLimit()) {
      cleaned = cleaned.substring(0, this.bioLimit());
    }
    cleaned = this.clampBioLines(cleaned);
    final String bio = cleaned;
    this.bioDraft = bio;
    this.editingBio = false;
    this.focused = Focus.NONE;
    if (this.profile != null) {
      this.profile.bio = bio;
    }
    this.addon.profiles().updateSelf(bio, null, result -> {
      if (result.ok) {
        this.profile.bio = bio;
        this.status = I18n.translate("profiles.ui.bioSaved");
      } else {
        this.status = this.errorText(result);
      }
      this.localRevision++;
      this.applyLocalProfile();
    });
  }

  private void saveFavorite() {
    if (!this.editingFavorite) {
      return;
    }
    this.editingFavorite = false;
    this.focused = Focus.NONE;
    String typed = PlayerNames.lookupName(this.favoriteDraft);
    String name = typed.isEmpty() ? "Nobody" : typed;
    this.addon.profiles().updateSelf(null, name, result -> {
      if (result.ok) {
        if (this.profile.favorite == null) {
          this.profile.favorite = new FavoritePerson();
        }
        if (result.profile != null && result.profile.favorite != null) {
          this.profile.favorite = result.profile.favorite;
        } else {
          this.profile.favorite.username = name;
          this.profile.favorite.uuid = null;
        }
        this.favoriteKey = "";
        this.favoriteIcon = null;
        this.resolvedFavoriteName = "";
        this.favoriteNameLookupSent = false;
        this.status = I18n.translate("profiles.ui.saved");
      } else {
        this.status = this.errorText(result);
      }
      this.localRevision++;
      this.applyLocalProfile();
      this.resolveFavoriteHead();
    });
  }

  private void buyFrame(String frameId) {
    this.addon.profiles().buyFrame(frameId, result -> {
      if (result.ok) {
        String canonical = FrameCatalog.canonical(frameId);
        this.profile.equippedFrame = canonical;
        if (this.profile.ownedFrames == null) {
          this.profile.ownedFrames = new ArrayList<>();
        }
        if (!this.ownsFrame(this.profile.ownedFrames, canonical)) {
          this.profile.ownedFrames.add(canonical);
        }
        if (this.profile.viewer != null) {
          this.profile.viewer.coins = result.coins;
          this.profile.viewer.equippedFrame = canonical;
          if (result.ownedFrames != null) {
            this.profile.viewer.ownedFrames = new ArrayList<>(result.ownedFrames);
          }
        }
        this.status = I18n.translate("profiles.ui.frameBought");
      } else {
        this.status = this.errorText(result);
      }
      this.localRevision++;
      this.applyLocalProfile();
    });
  }

  private void equipFrame(String frameId) {
    String canonical = FrameCatalog.canonical(frameId);
    this.addon.profiles().equipFrame(canonical, result -> {
      if (result.ok) {
        this.profile.equippedFrame = canonical;
        if (this.profile.viewer != null) {
          this.profile.viewer.equippedFrame = canonical;
        }
        this.status = I18n.translate("profiles.ui.frameEquipped");
      } else {
        this.status = this.errorText(result);
      }
      this.localRevision++;
      this.applyLocalProfile();
    });
  }

  private void applyLocalProfile() {
    Profile local = this.addon.profiles().immediateProfile(this.targetId, this.displayName);
    if (local != null) {
      this.profile = local;
      if (!this.editingBio) {
        this.bioDraft = this.editableBio(local.bio);
        this.bioEdit.refresh(this.bioDraft);
      }
      if (!this.editingFavorite) {
        this.favoriteDraft = this.favoriteDraftValue();
      }
      this.clampCommentPage();
    }
  }

  private void resolveFavoriteName() {
    if (this.profile == null || this.profile.favorite == null || this.emptyFavorite()) {
      return;
    }
    String stored = this.profile.favorite.username == null ? "" : this.profile.favorite.username.trim();
    if (this.isReadablePlayerName(stored)) {
      this.resolvedFavoriteName = stored;
      return;
    }
    if (this.isReadablePlayerName(this.resolvedFavoriteName)) {
      this.profile.favorite.username = this.resolvedFavoriteName.trim();
      return;
    }
    if (this.favoriteNameLookupSent) {
      return;
    }
    UUID uuid = this.favoriteUuid();
    if (uuid == null || ProfileModels.realUuid(uuid) == null) {
      return;
    }
    this.favoriteNameLookupSent = true;
    int generation = this.viewGeneration;
    Laby.labyAPI().labyNetController().loadNameByUniqueId(uuid, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.hasException() || !result.isPresent() || result.get() == null || this.profile == null
          || this.profile.favorite == null) {
        return;
      }
      String name = result.get().trim();
      if (!this.isReadablePlayerName(name)) {
        return;
      }
      this.resolvedFavoriteName = name;
      this.profile.favorite.username = name;
      this.profile.favorite.uuid = uuid.toString();
      this.favoriteKey = "";
      this.favoriteIcon = null;
    });
  }

  private String shownFavoriteName() {
    if (this.isReadablePlayerName(this.resolvedFavoriteName)) {
      return PlayerNames.lookupName(this.resolvedFavoriteName);
    }
    if (this.profile != null && this.profile.favorite != null && this.isReadablePlayerName(this.profile.favorite.username)) {
      return PlayerNames.lookupName(this.profile.favorite.username);
    }
    return "";
  }

  private UUID favoriteUuid() {
    if (this.profile == null || this.profile.favorite == null) {
      return null;
    }
    UUID uuid = ProfileModels.realUuid(this.profile.favorite.uuid);
    if (uuid != null) {
      return uuid;
    }
    return ProfileModels.realUuid(this.profile.favorite.username);
  }

  private void resolveFavoriteHead() {
    if (this.emptyFavorite()) {
      this.favoriteIcon = null;
      this.favoriteKey = "";
      return;
    }
    if (this.favoriteUuid() != null) {
      return;
    }
    if (this.favoriteHeadLookupSent) {
      return;
    }
    String name = this.shownFavoriteName();
    if (!this.isReadablePlayerName(name)) {
      return;
    }
    this.favoriteHeadLookupSent = true;
    int generation = this.viewGeneration;
    Laby.labyAPI().labyNetController().loadUniqueIdByName(name, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.hasException() || !result.isPresent() || result.get() == null || this.profile == null || this.profile.favorite == null) {
        this.favoriteHeadLookupSent = false;
        return;
      }
      this.profile.favorite.uuid = result.get().toString();
      this.favoriteKey = "";
      this.favoriteIcon = null;
      this.headCache.clear();
    });
  }

  private void resolveProfileHead() {
    if (this.profile == null || this.isOwnProfile()) {
      return;
    }
    if (ProfileModels.realUuid(ProfileModels.parseUuid(this.profile.uuid)) != null) {
      return;
    }
    if (this.profileHeadLookupSent) {
      return;
    }
    String name = this.headUsername(this.profile.username);
    if (name == null) {
      name = this.headUsername(this.shownUsername());
    }
    if (name == null) {
      return;
    }
    this.profileHeadLookupSent = true;
    final String lookup = name;
    int generation = this.viewGeneration;
    Laby.labyAPI().labyNetController().loadUniqueIdByName(lookup, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.hasException() || !result.isPresent() || result.get() == null || this.profile == null) {
        this.profileHeadLookupSent = false;
        return;
      }
      this.profile.uuid = result.get().toString();
      this.avatarKey = "";
      this.avatarIcon = null;
      this.headCache.clear();
    });
  }

  private void updatePickerHover() {
    this.hoveredTier = -1;
    if (this.isOwnProfile() || this.tab != Tab.COMMENTS) {
      this.pickerOpen = false;
      return;
    }
    boolean overSend = this.inside(this.mouseX, this.mouseY, this.sendSlot());
    float[] popup = this.popupSlot();
    boolean overPopup = this.pickerOpen && this.inside(this.mouseX, this.mouseY, popup);
    this.pickerOpen = overSend || overPopup;
    if (!this.pickerOpen) {
      return;
    }
    float rowH = popup[3] / COMMENT_TIERS.length;
    for (int i = 0; i < COMMENT_TIERS.length; i++) {
      float rowY = popup[1] + i * rowH;
      if (this.mouseX >= this.originX + popup[0] * this.scale
          && this.mouseX <= this.originX + (popup[0] + popup[2]) * this.scale
          && this.mouseY >= this.originY + rowY * this.scale
          && this.mouseY <= this.originY + (rowY + rowH) * this.scale) {
        this.hoveredTier = i;
        this.selectedTier = i;
        return;
      }
    }
  }

  private void updateLayout() {
    float screenW = this.screenWidth();
    float screenH = this.screenHeight();
    this.scale = 1.0F;
    if (screenW < MODAL_W + 8.0F) {
      this.scale = Math.min(this.scale, Math.max(0.55F, (screenW - 8.0F) / MODAL_W));
    }
    if (screenH < MODAL_H + 28.0F) {
      this.scale = Math.min(this.scale, Math.max(0.55F, (screenH - 28.0F) / MODAL_H));
    }
    float modalW = MODAL_W * this.scale;
    float modalH = MODAL_H * this.scale;
    this.originX = (screenW - modalW) / 2.0F;
    this.originY = (screenH - modalH) / 2.0F + 8.0F;
  }

  private float[] popupSlot() {
    float width = 118.0F;
    float height = 70.0F;
    float[] send = this.sendSlot();
    float x = send[0] + send[2] - width;
    float y = send[1] - height;
    return new float[] {x, y, width, height};
  }

  private float[] commentListLayout(boolean pager) {
    float[] well = this.commentWell();
    float listX = well[0] + 10.0F;
    float listY = well[1] + 8.0F;
    float listW = well[2] - 14.0F;
    float listH = well[3] - 12.0F - (pager ? 16.0F : 0.0F);
    float rowH = listH / COMMENTS_PER_PAGE;
    return new float[] {listX, listY, listW, listH, rowH};
  }

  private float commentRowY(float listY, float rowH, int row) {
    return listY + row * rowH;
  }

  private float[] framesTabCoverSlot() {
    // Full baked Frames shell: top outline y=156, sides x=162..276, bottom bevel y=174.
    // Height stops at 175 so the comments-box top border stays visible.
    return new float[] {162.0F, 156.0F, 115.0F, 19.0F};
  }

  private int framesTabCover(String frameId) {
    // Panel pixel sampled beside the baked Frames tab on each original frame PNG.
    if ("mossy_forest".equals(frameId)) {
      return 0xFF3E342C;
    }
    if ("honey_oak".equals(frameId)) {
      return 0xFF4B3727;
    }
    return 0xFF4A4952;
  }

  private float[] sendSlot() {
    return new float[] {GuiSlots.SEND[0], GuiSlots.SEND[1] + SEND_NUDGE_Y, GuiSlots.SEND[2], GuiSlots.SEND[3]};
  }

  private float[] pagerPrevSlot() {
    float[] well = this.commentWell();
    return new float[] {well[0] + well[2] - 52.0F, well[1] + well[3] - 19.0F, 12.0F, 10.0F};
  }

  private float[] pagerLabelSlot() {
    float[] well = this.commentWell();
    return new float[] {well[0] + well[2] - 40.0F, well[1] + well[3] - 19.0F, 22.0F, 10.0F};
  }

  private float[] pagerNextSlot() {
    float[] well = this.commentWell();
    return new float[] {well[0] + well[2] - 18.0F, well[1] + well[3] - 19.0F, 12.0F, 10.0F};
  }

  private float[] deleteSlot(float x, float y, float width, float height) {
    return new float[] {x + width - 19.0F, y + 1.0F, 10.0F, Math.min(10.0F, height - 2.0F)};
  }

  private float[] frameButtonSlot(int index, int count) {
    float gap = 4.0F;
    float[] well = this.commentWell();
    float cardW = (well[2] - gap * (count + 1)) / Math.max(1, count);
    float x = well[0] + gap + index * (cardW + gap) + 6.0F;
    float y = well[1] + well[3] - 18.0F;
    return new float[] {x, y, cardW - 12.0F, 14.0F};
  }

  private int commentPages() {
    int count = this.profile == null || this.profile.comments == null ? 0 : this.profile.comments.size();
    if (count <= 0) {
      return 1;
    }
    return (count + COMMENTS_PER_PAGE - 1) / COMMENTS_PER_PAGE;
  }

  private void clampCommentPage() {
    int pages = this.commentPages();
    if (this.commentPage < 0) {
      this.commentPage = 0;
    }
    if (this.commentPage > pages - 1) {
      this.commentPage = pages - 1;
    }
  }

  private boolean inside(float mouseX, float mouseY, float[] slot) {
    return this.insideLocal(mouseX, mouseY, slot[0], slot[1], slot[2], slot[3]);
  }

  private boolean insideLocal(float mouseX, float mouseY, float localX, float localY, float width, float height) {
    float x = this.originX + localX * this.scale;
    float y = this.originY + localY * this.scale;
    float w = width * this.scale;
    float h = height * this.scale;
    return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
  }

  private boolean insideModal() {
    return this.mouseX >= this.originX
        && this.mouseX <= this.originX + MODAL_W * this.scale
        && this.mouseY >= this.originY
        && this.mouseY <= this.originY + MODAL_H * this.scale;
  }

  private float screenX(float localX) {
    return this.originX + localX * this.scale;
  }

  private float screenY(float localY) {
    return this.originY + localY * this.scale;
  }

  private float screenWidth() {
    float width = this.bounds().getWidth();
    if (width > 1.0F) {
      return width;
    }
    return Laby.labyAPI().minecraft().minecraftWindow().getScaledWidth();
  }

  private float screenHeight() {
    float height = this.bounds().getHeight();
    if (height > 1.0F) {
      return height;
    }
    return Laby.labyAPI().minecraft().minecraftWindow().getScaledHeight();
  }

  private boolean caretVisible() {
    return (System.currentTimeMillis() / 500L) % 2L == 0L;
  }

  private void clickSound() {
    Laby.labyAPI().minecraft().sounds().playButtonPress();
  }

  private List<String> wrap(ScreenContext context, String text, float maxWidth, float textScale) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    if (text.trim().isEmpty()) {
      lines.add(text);
      return lines;
    }
    return TextWrap.wrap(text, maxWidth, value -> context.canvas().getTextWidth(value) * textScale);
  }

  private int bioLimit() {
    int configured = this.economy.bioMaxLength <= 0 ? BIO_MAX_LENGTH : this.economy.bioMaxLength;
    return Math.min(configured, BIO_MAX_LENGTH);
  }

  private float bioWidth(String text) {
    String value = text == null ? "" : text;
    if (this.bioContext != null) {
      try {
        return this.bioContext.canvas().getTextWidth(value) * BIO_TEXT_SCALE * this.scale;
      } catch (RuntimeException ignored) {
        // Fall back to the default font widths if the last frame context is gone.
      }
    }
    float width = 0.0F;
    for (int i = 0; i < value.length(); i++) {
      width += value.charAt(i) == ' ' ? 4.0F : 6.0F;
    }
    return width * BIO_TEXT_SCALE * this.scale;
  }

  private List<String> wrapBio(String text, float maxWidth) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
    String[] paragraphs = normalized.split("\n", -1);
    for (int i = 0; i < paragraphs.length; i++) {
      List<String> wrapped = TextWrap.wrap(paragraphs[i], maxWidth, this::bioWidth);
      for (int line = 0; line < wrapped.size(); line++) {
        lines.add(wrapped.get(line));
      }
    }
    if (lines.isEmpty()) {
      lines.add("");
    }
    return lines;
  }

  private boolean bioFits(String text) {
    String value = text == null ? "" : text;
    if (value.length() > this.bioLimit()) {
      return false;
    }
    return this.wrapBio(value, BIO_TEXT_W * this.scale).size() <= BIO_MAX_LINES;
  }

  private String clampBioLines(String text) {
    String value = text == null ? "" : text;
    while (!value.isEmpty() && !this.bioFits(value)) {
      value = value.substring(0, value.length() - 1);
    }
    return value;
  }

  private boolean alreadyCommentedHere() {
    if (this.profile == null || this.profile.comments == null) {
      return false;
    }
    UUID self = SessionIdentity.uuid();
    String selfName = SessionIdentity.name();
    for (Comment comment : this.profile.comments) {
      if (comment == null) {
        continue;
      }
      if (self != null && comment.authorUuid != null && self.toString().equalsIgnoreCase(comment.authorUuid)) {
        return true;
      }
      if ((comment.authorUuid == null || comment.authorUuid.isEmpty())
          && comment.authorName != null
          && selfName != null
          && comment.authorName.equalsIgnoreCase(selfName)) {
        return true;
      }
    }
    return false;
  }

  private String frameName(FrameInfo frame) {
    String key = "profiles.frame." + FrameCatalog.canonical(frame.id);
    if (I18n.has(key)) {
      return I18n.translate(key);
    }
    return frame.name;
  }

  private String favoriteLabel() {
    if (this.emptyFavorite()) {
      return I18n.translate("profiles.ui.nobody");
    }
    String name = this.shownFavoriteName();
    if (!this.isReadablePlayerName(name)) {
      return "…";
    }
    return "@" + name;
  }

  private String favoriteDraftValue() {
    if (this.emptyFavorite()) {
      return "";
    }
    String name = this.shownFavoriteName();
    return this.isReadablePlayerName(name) ? name : "";
  }

  private String editableBio(String bio) {
    return this.isBlankBio(bio) ? "" : bio;
  }

  private boolean isBlankBio(String bio) {
    return BioSanitizer.isPlaceholder(bio);
  }

  private boolean emptyFavorite() {
    if (this.profile == null || this.profile.favorite == null) {
      return true;
    }
    if (!this.isNobody(this.profile.favorite.username) && this.isReadablePlayerName(this.profile.favorite.username)) {
      return false;
    }
    if (this.isReadablePlayerName(this.resolvedFavoriteName)) {
      return false;
    }
    return this.favoriteUuid() == null;
  }

  private boolean isNobody(String name) {
    if (name == null) {
      return true;
    }
    String trimmed = name.trim();
    return trimmed.isEmpty()
        || "Nobody".equalsIgnoreCase(trimmed)
        || "Niemand".equalsIgnoreCase(trimmed);
  }

  private void deleteBioForward() {
    if (!this.bioEdit.editing()) {
      this.bioEdit.begin(this.bioDraft == null ? "" : this.bioDraft);
    }
    this.bioEdit.deleteForward();
    this.bioDraft = this.bioEdit.draft();
  }

  private boolean isOwnProfile() {
    if (this.profile == null) {
      return false;
    }
    UUID self = SessionIdentity.uuid();
    boolean sameUuid = self != null && this.profile.uuid != null && self.toString().equalsIgnoreCase(this.profile.uuid);
    boolean sameName = this.profile.username != null && SessionIdentity.name().equalsIgnoreCase(this.profile.username);
    boolean openingSelf = this.targetId != null && (
        this.targetId.equalsIgnoreCase(SessionIdentity.name())
            || (self != null && this.targetId.equalsIgnoreCase(self.toString()))
    );
    return sameUuid || sameName || openingSelf;
  }

  private boolean isSelf(String uuid) {
    UUID self = SessionIdentity.uuid();
    return self != null && uuid != null && self.toString().equalsIgnoreCase(uuid);
  }

  private int viewerCoins() {
    if (this.profile.viewer != null) {
      return this.profile.viewer.coins;
    }
    return this.profile.coins == null ? 0 : this.profile.coins;
  }

  private List<String> viewerOwnedFrames() {
    if (this.profile.viewer != null && this.profile.viewer.ownedFrames != null) {
      return this.profile.viewer.ownedFrames;
    }
    if (this.profile.ownedFrames != null) {
      return this.profile.ownedFrames;
    }
    List<String> owned = new ArrayList<>();
    owned.add("default_gray");
    return owned;
  }

  private boolean ownsFrame(List<String> owned, String frameId) {
    String canonical = FrameCatalog.canonical(frameId);
    for (String entry : owned) {
      if (canonical.equals(FrameCatalog.canonical(entry))) {
        return true;
      }
    }
    return false;
  }

  private String errorText(ProfileModels.ActionResult result) {
    if (result.code != null && I18n.has("profiles.error." + result.code)) {
      return I18n.translate("profiles.error." + result.code);
    }
    if (result.error != null && I18n.has("profiles.error." + result.error)) {
      return I18n.translate("profiles.error." + result.error);
    }
    return result.error == null ? I18n.translate("profiles.ui.loadError") : result.error;
  }
}
