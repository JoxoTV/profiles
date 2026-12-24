package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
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
 * Profile screen: loads data and handles clicks, typing, and saving.
 * {@link ProfileView} does the drawing.
 */
@AutoActivity
public class ProfileActivity extends SimpleActivity {

  private static final float[] CANVAS = {0.0F, 0.0F, GuiSlots.CANVAS_W, GuiSlots.CANVAS_H};

  private final CrossProfilesAddon addon;
  private final String targetId;
  private final String displayName;
  private final ProfileView view = new ProfileView(I18n::translate);

  private Profile profile;
  private EconomyConfig economy = new EconomyConfig();
  private List<FrameInfo> frames = FrameCatalog.all();
  private final ProfileEditState edit = new ProfileEditState();
  private String status = "";
  private String resolvedName = "";
  private boolean nameLookupSent;
  private boolean profileHeadLookupSent;
  private String resolvedFavoriteName = "";
  private boolean favoriteNameLookupSent;
  private boolean favoriteHeadLookupSent;
  private float mouseX;
  private float mouseY;
  private int localRevision;
  private boolean loadedLive;
  private float originX;
  private float originY;
  private float scale = 1.0F;
  private final HeadCache headCache = new HeadCache();
  private Painter painter;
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
      this.edit.bioDraft = this.editableBio(this.profile.bio);
      this.edit.bioEdit.refresh(this.edit.bioDraft);
      this.edit.favoriteDraft = this.favoriteDraftValue();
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
      this.edit.tab = ProfileEditState.Tab.COMMENTS;
      this.edit.editingBio = false;
      this.edit.bioEdit.cancel();
      this.edit.editingFavorite = false;
      if (this.edit.focused == ProfileEditState.Focus.BIO || this.edit.focused == ProfileEditState.Focus.FAVORITE) {
        this.edit.focused = ProfileEditState.Focus.NONE;
      }
    }
    this.clampCommentPage();
    this.clampFramePage();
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
      this.edit.controlHeld = true;
    }
    if (this.edit.focused != ProfileEditState.Focus.NONE && key != null) {
      if (key == Key.ESCAPE) {
        this.cancelEdit();
        return true;
      }
      if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
        if (this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio) {
          this.saveBio();
        } else if (this.edit.focused == ProfileEditState.Focus.FAVORITE || this.edit.editingFavorite) {
          this.saveFavorite();
        } else if (this.edit.focused == ProfileEditState.Focus.COMMENT && !this.isOwnProfile()) {
          this.sendComment(this.activeTierCoins());
        }
        return true;
      }
      if (key == Key.BACK) {
        this.backspace();
        return true;
      }
      if ((this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio) && key == Key.DELETE) {
        this.deleteBioForward();
        return true;
      }
      if ((this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio) && key == Key.A && this.edit.controlHeld) {
        if (!this.edit.bioEdit.editing()) {
          this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
        }
        this.edit.bioEdit.selectAll();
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
      this.edit.controlHeld = false;
    }
    return super.keyReleased(key, type);
  }

  @Override
  public boolean charTyped(Key key, char character) {
    this.syncEditFocus();
    if (this.edit.focused == ProfileEditState.Focus.NONE) {
      return super.charTyped(key, character);
    }
    this.typeCharacter(character);
    return true;
  }

  public void typeCharacter(char character) {
    this.syncEditFocus();
    if (character == 1 && (this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio)) {
      if (!this.edit.bioEdit.editing()) {
        this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
      }
      this.edit.bioEdit.selectAll();
      return;
    }
    if (this.edit.focused == ProfileEditState.Focus.NONE || character < 32 || character == 127) {
      return;
    }
    long now = System.currentTimeMillis();
    if (character == this.edit.lastTyped && now - this.edit.lastTypedAt < 20L) {
      return;
    }
    this.edit.lastTyped = character;
    this.edit.lastTypedAt = now;
    this.append(character);
  }

  private void syncEditFocus() {
    this.edit.syncEditFocus();
  }

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button == null || !button.isLeft() || mouse == null) {
      return super.mouseClicked(mouse, button);
    }
    this.updateLayout();
    this.moveMouse(mouse.getX(), mouse.getY());
    this.updatePickerHover();
    if (this.handleClick()) {
      this.syncEditFocus();
      return true;
    }
    if (!this.edit.editingBio && !this.edit.editingFavorite) {
      this.edit.focused = ProfileEditState.Focus.NONE;
    }
    return true;
  }

  @Override
  public void render(ScreenContext context) {
    this.updateLayout();
    this.painter = new Painter(
        new LabySurface(context, this::portraitIcon),
        this.originX,
        this.originY,
        this.scale,
        this.guiScale()
    );
    if (context.mouse() != null) {
      this.moveMouse(context.mouse().getX(), context.mouse().getY());
    }
    this.updatePickerHover();
    // A focused activity document draws LabyMod's green focus rectangle. The profile handles its own clicks.
    if (this.document() != null && this.document().isFocused()) {
      this.document().setFocused(false);
    }
    context.canvas().submitAbsoluteRect(0.0F, 0.0F, this.screenWidth(), this.screenHeight(), 0x99000000);
    super.render(context);
    if (this.profile != null) {
      this.resolveDisplayedName();
      this.resolveFavoriteName();
      this.resolveProfileHead();
      this.resolveFavoriteHead();
      this.view.draw(this.painter, this.scene());
    }
  }

  public boolean isTyping() {
    return this.edit.isTyping();
  }

  private void refreshLive() {
    int revision = this.localRevision;
    int generation = this.viewGeneration;
    this.addon.profiles().refreshLive(this.targetId, loaded -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (loaded == null || this.edit.editingBio || this.edit.editingFavorite || this.isTyping()) {
        return;
      }
      if (revision != this.localRevision) {
        return;
      }
      this.profile = loaded;
      this.edit.bioDraft = this.editableBio(loaded.bio);
      this.edit.bioEdit.refresh(this.edit.bioDraft);
      this.edit.favoriteDraft = this.favoriteDraftValue();
      this.clampCommentPage();
      this.clampFramePage();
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

  /** Snapshot of everything the view shows in this render pass. */
  private ProfileView.Scene scene() {
    ProfileView.Scene scene = new ProfileView.Scene();
    scene.profile = this.profile;
    scene.edit = this.edit;
    scene.own = this.isOwnProfile();
    scene.username = this.shownUsername();
    scene.favoriteName = this.emptyFavorite() ? "" : this.shownFavoriteName();
    scene.favoriteLabel = this.favoriteLabel();
    scene.bio = this.editableBio(this.profile.bio);
    scene.bioLimit = this.bioLimit();
    scene.coins = this.viewerCoins();
    scene.frames = FrameCatalog.onlyKnown(this.frames);
    scene.ownedFrames = this.viewerOwnedFrames();
    scene.deletable = this::canDelete;
    scene.status = this.status;
    scene.caretVisible = this.caretVisible();
    scene.mouseX = this.mouseX;
    scene.mouseY = this.mouseY;
    return scene;
  }

  private boolean canDelete(Comment comment) {
    return this.isOwnProfile() || this.isSelf(comment.authorUuid);
  }

  private void moveMouse(float screenX, float screenY) {
    this.mouseX = (screenX - this.originX) / this.scale;
    this.mouseY = (screenY - this.originY) / this.scale;
  }

  private Icon portraitIcon(String rawUuid, String username, boolean preferSelf) {
    UUID uuid = ProfileModels.parseUuid(rawUuid);
    UUID real = ProfileModels.realUuid(uuid);
    String key = (preferSelf ? "self" : (real == null ? "" : real.toString())) + "|" + (username == null ? "" : username);
    Icon cached = this.headCache.get(key);
    if (cached != null) {
      return cached;
    }
    Icon created = this.createHead(uuid, username, preferSelf);
    this.headCache.put(key, created);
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

  private int activeTierCoins() {
    return this.edit.activeTierCoins();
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
    });
  }

  private void adoptResolvedName(String name) {
    this.resolvedName = name;
    if (this.profile != null) {
      this.profile.username = name;
      this.addon.profiles().rememberResolvedName(this.profile.uuid, name);
    }
  }

  private boolean handleClick() {
    if (this.hovering(GuiSlots.CLOSE)) {
      this.clickSound();
      ProfileOpener.close();
      return true;
    }
    if (this.edit.pickerOpen && this.edit.hoveredTier >= 0 && !this.isOwnProfile()) {
      this.clickSound();
      this.edit.selectedTier = this.edit.hoveredTier;
      this.sendComment(GuiSlots.COMMENT_TIERS[this.edit.selectedTier]);
      return true;
    }
    boolean own = this.isOwnProfile();
    if (own && this.hovering(GuiSlots.BIO_EDIT)) {
      this.clickSound();
      if (this.edit.editingBio) {
        // A second click delivery right after Edit must not save and close the editor.
        if (System.currentTimeMillis() - this.edit.bioEditStartedAt >= 250L) {
          this.saveBio();
        }
      } else {
        this.edit.editingBio = true;
        this.edit.editingFavorite = false;
        this.edit.focused = ProfileEditState.Focus.BIO;
        this.edit.bioEdit.begin(this.editableBio(this.profile.bio));
        this.edit.bioDraft = this.edit.bioEdit.draft();
        this.edit.bioEditStartedAt = System.currentTimeMillis();
      }
      return true;
    }
    if (own && this.edit.editingBio && this.hovering(GuiSlots.BIO)) {
      this.edit.focused = ProfileEditState.Focus.BIO;
      return true;
    }
    if (own && this.hovering(GuiSlots.FAVORITE_EDIT)) {
      this.clickSound();
      if (this.edit.editingFavorite) {
        this.saveFavorite();
      } else {
        this.edit.editingFavorite = true;
        this.edit.editingBio = false;
        this.edit.bioEdit.cancel();
        this.edit.focused = ProfileEditState.Focus.FAVORITE;
        this.edit.favoriteDraft = this.favoriteDraftValue();
      }
      return true;
    }
    if (own && this.edit.editingFavorite && this.hovering(GuiSlots.FAVORITE_FIELD)) {
      this.edit.focused = ProfileEditState.Focus.FAVORITE;
      return true;
    }
    if (this.hovering(GuiSlots.COMMENTS_TAB)) {
      this.clickSound();
      this.edit.tab = ProfileEditState.Tab.COMMENTS;
      this.edit.pickerOpen = false;
      return true;
    }
    if (own && this.hovering(GuiSlots.FRAMES_TAB)) {
      this.clickSound();
      this.edit.tab = ProfileEditState.Tab.FRAMES;
      this.edit.pickerOpen = false;
      this.edit.editingBio = false;
      this.edit.bioEdit.cancel();
      this.edit.editingFavorite = false;
      this.edit.focused = ProfileEditState.Focus.NONE;
      return true;
    }
    if (this.edit.tab == ProfileEditState.Tab.FRAMES && own) {
      return this.handleFrameClick();
    }
    if (this.handleCommentClick()) {
      return true;
    }
    if (!own && this.hovering(GuiSlots.SIGN_TOGGLE)) {
      this.clickSound();
      this.edit.negativeRep = !this.edit.negativeRep;
      return true;
    }
    if (!own && this.hovering(GuiSlots.COMMENT_FIELD)) {
      this.edit.focused = ProfileEditState.Focus.COMMENT;
      return true;
    }
    if (!own && this.hovering(GuiSlots.SEND)) {
      this.clickSound();
      this.sendComment(this.activeTierCoins());
      return true;
    }
    return this.hovering(CANVAS);
  }

  private boolean handleFrameClick() {
    List<FrameInfo> visible = FrameCatalog.onlyKnown(this.frames);
    this.edit.framePage = this.turnPage(this.edit.framePage, GuiSlots.pages(visible.size(), GuiSlots.FRAMES_PER_PAGE));
    int start = this.edit.framePage * GuiSlots.FRAMES_PER_PAGE;
    for (int i = 0; i < GuiSlots.FRAMES_PER_PAGE && start + i < visible.size(); i++) {
      if (!this.hovering(GuiSlots.frameButton(i))) {
        continue;
      }
      String frameId = FrameCatalog.canonical(visible.get(start + i).id);
      if (frameId.equals(FrameCatalog.canonical(this.profile.equippedFrame))) {
        return true;
      }
      this.clickSound();
      if (FrameCatalog.owns(this.viewerOwnedFrames(), frameId)) {
        this.equipFrame(frameId);
      } else {
        this.buyFrame(frameId);
      }
      return true;
    }
    return true;
  }

  /** Returns the page after a click on the pager, or the same page if the pager was not hit. */
  private int turnPage(int page, int pages) {
    if (page > 0 && this.hovering(GuiSlots.PAGER_PREV)) {
      this.clickSound();
      return page - 1;
    }
    if (page < pages - 1 && this.hovering(GuiSlots.PAGER_NEXT)) {
      this.clickSound();
      return page + 1;
    }
    return page;
  }

  private boolean handleCommentClick() {
    List<Comment> comments = this.profile.comments == null ? List.of() : this.profile.comments;
    int page = this.turnPage(this.edit.commentPage, this.commentPages());
    if (page != this.edit.commentPage) {
      this.edit.commentPage = page;
      return true;
    }
    boolean own = this.isOwnProfile();
    int perPage = GuiSlots.commentsPerPage(own);
    int start = page * perPage;
    for (int row = 0; row < perPage && start + row < comments.size(); row++) {
      Comment comment = comments.get(start + row);
      if (this.canDelete(comment) && this.hovering(GuiSlots.deleteButton(GuiSlots.commentRow(own, row)))) {
        this.clickSound();
        this.deleteComment(comment.id);
        return true;
      }
    }
    return false;
  }

  private void append(char character) {
    if (this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio) {
      if (!this.edit.bioEdit.editing()) {
        this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
      }
      String before = this.edit.bioEdit.draft();
      boolean selected = this.edit.bioEdit.selectedAll();
      this.edit.bioEdit.type(character, this.bioLimit());
      if (!this.bioFits(this.edit.bioEdit.draft())) {
        this.edit.bioEdit.setDraft(before);
        if (selected) {
          this.edit.bioEdit.selectAll();
        }
      }
      this.edit.bioDraft = this.edit.bioEdit.draft();
    } else if (this.edit.focused == ProfileEditState.Focus.FAVORITE) {
      if (this.edit.favoriteDraft.length() < 17) {
        this.edit.favoriteDraft = this.edit.favoriteDraft + character;
      }
    } else if (this.edit.focused == ProfileEditState.Focus.COMMENT && !this.isOwnProfile()) {
      if (this.edit.commentDraft.length() < this.economy.commentMaxLength) {
        this.edit.commentDraft = this.edit.commentDraft + character;
        if (this.edit.commentDraft.length() > this.economy.commentMaxLength) {
          this.edit.commentDraft = this.edit.commentDraft.substring(0, this.economy.commentMaxLength);
        }
      }
    }
  }

  private void backspace() {
    if (this.edit.focused == ProfileEditState.Focus.BIO || this.edit.editingBio) {
      if (!this.edit.bioEdit.editing()) {
        this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
      }
      this.edit.bioEdit.backspace();
      this.edit.bioDraft = this.edit.bioEdit.draft();
    } else if (this.edit.focused == ProfileEditState.Focus.FAVORITE && !this.edit.favoriteDraft.isEmpty()) {
      this.edit.favoriteDraft = this.edit.favoriteDraft.substring(0, this.edit.favoriteDraft.length() - 1);
    } else if (this.edit.focused == ProfileEditState.Focus.COMMENT && !this.edit.commentDraft.isEmpty()) {
      this.edit.commentDraft = this.edit.commentDraft.substring(0, this.edit.commentDraft.length() - 1);
    }
  }

  private void cancelEdit() {
    this.edit.editingBio = false;
    this.edit.editingFavorite = false;
    this.edit.focused = ProfileEditState.Focus.NONE;
    this.edit.bioEdit.cancel();
    if (this.profile != null) {
      this.edit.bioDraft = this.editableBio(this.profile.bio);
      this.edit.bioEdit.refresh(this.edit.bioDraft);
      this.edit.favoriteDraft = this.favoriteDraftValue();
    }
  }

  private void sendComment(int coinCost) {
    if (this.profile == null || this.profile.uuid == null || this.isOwnProfile()) {
      this.status = I18n.translate("profiles.ui.selfComment");
      this.edit.pickerOpen = false;
      return;
    }
    if (this.edit.commentDraft == null || this.edit.commentDraft.trim().isEmpty()) {
      this.status = I18n.translate("profiles.error.empty_comment");
      this.edit.pickerOpen = false;
      return;
    }
    if (this.alreadyCommentedHere()) {
      this.status = I18n.translate("profiles.error.already_commented");
      this.edit.pickerOpen = false;
      return;
    }
    this.edit.pickerOpen = false;
    int generation = this.viewGeneration;
    this.addon.profiles().postComment(this.profile.uuid, this.edit.commentDraft, coinCost, this.edit.negativeRep, result -> {
      if (this.disposed || generation != this.viewGeneration) {
        return;
      }
      if (result.ok) {
        this.edit.commentDraft = "";
        this.edit.focused = ProfileEditState.Focus.NONE;
        this.edit.commentPage = 0;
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
    if (!this.edit.editingBio) {
      return;
    }
    if (!this.edit.bioEdit.editing()) {
      this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
    }
    String cleaned = BioSanitizer.clean(this.edit.bioEdit.save()).trim();
    cleaned = BioLayout.clamp(cleaned, this.bioLimit(), BioLayout.TEXT_W, this::bioWidth);
    final String bio = cleaned;
    this.edit.bioDraft = bio;
    this.edit.editingBio = false;
    this.edit.focused = ProfileEditState.Focus.NONE;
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
    if (!this.edit.editingFavorite) {
      return;
    }
    this.edit.editingFavorite = false;
    this.edit.focused = ProfileEditState.Focus.NONE;
    String typed = PlayerNames.lookupName(this.edit.favoriteDraft);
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
      if (!this.edit.editingBio) {
        this.edit.bioDraft = this.editableBio(local.bio);
        this.edit.bioEdit.refresh(this.edit.bioDraft);
      }
      if (!this.edit.editingFavorite) {
        this.edit.favoriteDraft = this.favoriteDraftValue();
      }
      this.clampCommentPage();
      this.clampFramePage();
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
      this.headCache.clear();
    });
  }

  private void updatePickerHover() {
    this.edit.hoveredTier = -1;
    if (this.isOwnProfile() || this.edit.tab != ProfileEditState.Tab.COMMENTS) {
      this.edit.pickerOpen = false;
      return;
    }
    this.edit.pickerOpen = this.hovering(GuiSlots.SEND)
        || this.edit.pickerOpen && this.hovering(GuiSlots.TIER_POPUP);
    for (int i = 0; this.edit.pickerOpen && i < GuiSlots.COMMENT_TIERS.length; i++) {
      if (this.hovering(GuiSlots.tierRow(i))) {
        this.edit.hoveredTier = i;
        this.edit.selectedTier = i;
      }
    }
  }

  private void updateLayout() {
    float screenW = this.screenWidth();
    float screenH = this.screenHeight();
    this.scale = Painter.fitScale(screenW, screenH, this.guiScale());
    this.originX = Math.round((screenW - GuiSlots.CANVAS_W * this.scale) / 2.0F);
    this.originY = Math.round((screenH - GuiSlots.CANVAS_H * this.scale) / 2.0F);
  }

  private float guiScale() {
    return Math.max(1.0F, Laby.labyAPI().minecraft().minecraftWindow().getScale());
  }

  private int commentPages() {
    int count = this.profile == null || this.profile.comments == null ? 0 : this.profile.comments.size();
    return GuiSlots.pages(count, GuiSlots.commentsPerPage(this.isOwnProfile()));
  }

  private void clampCommentPage() {
    this.edit.clampCommentPage(this.commentPages());
  }

  private void clampFramePage() {
    this.edit.clampFramePage(GuiSlots.pages(FrameCatalog.onlyKnown(this.frames).size(), GuiSlots.FRAMES_PER_PAGE));
  }

  private boolean hovering(float[] slot) {
    return GuiSlots.contains(slot, this.mouseX, this.mouseY);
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

  private int bioLimit() {
    return BioLayout.limit(this.economy.bioMaxLength);
  }

  private float bioWidth(String text) {
    String value = text == null ? "" : text;
    if (this.painter != null) {
      try {
        return this.painter.textWidth(value, BioLayout.TEXT_SCALE);
      } catch (RuntimeException ignored) {
        // Fall back to the default font widths if the last frame context is gone.
      }
    }
    float width = 0.0F;
    for (int i = 0; i < value.length(); i++) {
      width += value.charAt(i) == ' ' ? 4.0F : 6.0F;
    }
    return width * BioLayout.TEXT_SCALE;
  }

  private boolean bioFits(String text) {
    return BioLayout.fits(text, this.bioLimit(), BioLayout.TEXT_W, this::bioWidth);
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
    if (!this.edit.bioEdit.editing()) {
      this.edit.bioEdit.begin(this.edit.bioDraft == null ? "" : this.edit.bioDraft);
    }
    this.edit.bioEdit.deleteForward();
    this.edit.bioDraft = this.edit.bioEdit.draft();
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
    return FrameCatalog.owns(owned, frameId);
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
