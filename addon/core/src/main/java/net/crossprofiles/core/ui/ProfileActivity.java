package net.crossprofiles.core.ui;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.client.BioSanitizer;
import net.crossprofiles.core.client.PlayerNames;
import net.crossprofiles.core.client.ProfileModels;
import net.crossprofiles.core.client.ProfileModels.ActionResult;
import net.crossprofiles.core.client.ProfileModels.Comment;
import net.crossprofiles.core.client.ProfileModels.FrameInfo;
import net.crossprofiles.core.client.ProfileModels.Profile;
import net.crossprofiles.core.client.SessionIdentity;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.activity.types.SimpleActivity;
import net.labymod.api.client.gui.screen.key.InputType;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.key.MouseButton;

/**
 * Profile screen: loads data and handles clicks, typing, and saving.
 * {@link ProfileView} does the drawing, {@link ProfileEditState} holds the text drafts.
 */
@AutoActivity
public class ProfileActivity extends SimpleActivity {

  private static final float[] CANVAS = {0.0F, 0.0F, GuiSlots.CANVAS_W, GuiSlots.CANVAS_H};
  private static final long STATUS_VISIBLE_MS = 4_000L;
  /** A second click delivery right after Edit must not save and close the editor. */
  private static final long DOUBLE_CLICK_GUARD_MS = 250L;
  /** Shared by all profile screens, so names are only looked up once per game session. */
  private static final PlayerLookup LOOKUP = new PlayerLookup(new LabyNetSource());

  private final CrossProfilesAddon addon;
  private final String targetId;
  private final String displayName;
  private final ProfileView view;
  private final ProfileEditState edit = new ProfileEditState();
  private final PlayerHeads heads = new PlayerHeads(LOOKUP);
  private final LabySurface surface = new LabySurface(this.heads);
  private final ProfileView.Scene scene = new ProfileView.Scene();
  private final List<FrameInfo> frames = FrameCatalog.all();

  private Profile profile;
  private String status = "";
  private long statusUntil;
  private float mouseX;
  private float mouseY;
  private float originX;
  private float originY;
  private float scale = 1.0F;
  /** Replaced only when the window or the GUI scale changes. */
  private Painter painter;
  private float layoutWidth;
  private float layoutHeight;
  private float layoutScale;
  private boolean loadedLive;
  private int localRevision;
  private volatile int viewGeneration;

  public ProfileActivity(CrossProfilesAddon addon, String targetId, String displayName) {
    this.addon = addon;
    this.view = new ProfileView(addon.texts());
    String cleanedTarget = PlayerNames.lookupName(targetId);
    this.targetId = cleanedTarget.isEmpty() ? targetId : cleanedTarget;
    String cleanedDisplay = PlayerNames.lookupName(displayName);
    this.displayName = cleanedDisplay.isEmpty() ? PlayerNames.PLACEHOLDER : cleanedDisplay;
    this.scene.deletable = this::canDelete;
    this.showLocalProfile();
  }

  // --- screen lifecycle ---

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);
    this.viewGeneration++;
    this.updateLayout();
    if (!this.loadedLive) {
      this.loadedLive = true;
      this.refreshLive();
    }
  }

  @Override
  public void onCloseScreen() {
    this.viewGeneration++;
    this.heads.clear();
    super.onCloseScreen();
  }

  @Override
  public void tick() {
    super.tick();
    if (!this.isOwnProfile()) {
      this.edit.tab = ProfileEditState.Tab.COMMENTS;
      if (this.edit.editingBio || this.edit.editingFavorite) {
        this.edit.stopEditing();
      }
    }
    this.clampPages();
  }

  @Override
  public void render(ScreenContext context) {
    this.updateLayout();
    this.surface.begin(context);
    if (context.mouse() != null) {
      this.moveMouse(context.mouse().getX(), context.mouse().getY());
    }
    this.updatePickerHover();
    this.edit.clampBioScroll(this.bioLines());
    // A focused activity document draws LabyMod's green focus rectangle. The profile handles its own clicks.
    if (this.document() != null && this.document().isFocused()) {
      this.document().setFocused(false);
    }
    context.canvas().submitAbsoluteRect(0.0F, 0.0F, this.screenWidth(), this.screenHeight(), 0x99000000);
    super.render(context);
    this.surface.drawWithPixelFont(() -> this.view.draw(this.painter, this.scene()));
  }

  /** Updates everything the view shows in this render pass. */
  private ProfileView.Scene scene() {
    ProfileView.Scene scene = this.scene;
    scene.profile = this.profile;
    scene.edit = this.edit;
    scene.own = this.isOwnProfile();
    scene.username = this.shownUsername();
    scene.favoriteUuid = this.favoriteUuid();
    scene.favoriteName = this.favoriteName();
    scene.favoriteLabel = this.favoriteLabel();
    scene.bio = this.bio();
    scene.bioLimit = this.bioLimit();
    scene.coins = this.viewerCoins();
    scene.frames = this.frames;
    scene.ownedFrames = this.viewerOwnedFrames();
    scene.ownedDecorations = this.viewerOwnedDecorations();
    scene.time = System.currentTimeMillis();
    scene.status = System.currentTimeMillis() < this.statusUntil ? this.status : "";
    scene.caretVisible = System.currentTimeMillis() / 500L % 2L == 0L;
    scene.mouseX = this.mouseX;
    scene.mouseY = this.mouseY;
    return scene;
  }

  // --- keyboard ---

  public boolean isTyping() {
    return this.edit.isTyping();
  }

  @Override
  public boolean shouldDocumentHandleKey(Key key, InputType type) {
    return !this.isTyping() && super.shouldDocumentHandleKey(key, type);
  }

  @Override
  public boolean keyPressed(Key key, InputType type) {
    this.edit.syncEditFocus();
    if (isControl(key)) {
      this.edit.controlHeld = true;
    }
    if (this.edit.focused == ProfileEditState.Focus.NONE || key == null) {
      boolean handled = super.keyPressed(key, type);
      if (key == Key.ESCAPE) {
        ProfileOpener.close();
        return true;
      }
      return handled;
    }
    if (key == Key.ESCAPE) {
      this.edit.stopEditing();
      this.refreshDrafts();
    } else if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
      this.submit();
    } else if (key == Key.BACK || key == Key.DELETE) {
      this.edit.backspace();
    } else if (this.edit.controlHeld && key == Key.A) {
      this.edit.selectAll();
    } else if (this.edit.controlHeld && key == Key.V) {
      this.edit.paste(Laby.labyAPI().minecraft().getClipboard(), this.limits());
    }
    return true;
  }

  @Override
  public boolean keyReleased(Key key, InputType type) {
    if (isControl(key)) {
      this.edit.controlHeld = false;
    }
    return super.keyReleased(key, type);
  }

  @Override
  public boolean charTyped(Key key, char character) {
    this.edit.syncEditFocus();
    if (this.edit.focused == ProfileEditState.Focus.NONE) {
      return super.charTyped(key, character);
    }
    this.typeCharacter(character);
    return true;
  }

  public void typeCharacter(char character) {
    this.edit.syncEditFocus();
    this.edit.type(character, System.currentTimeMillis(), this.limits());
  }

  private void submit() {
    switch (this.edit.focused) {
      case BIO -> this.saveBio();
      case FAVORITE -> this.saveFavorite();
      case COMMENT -> this.sendComment(this.edit.activeTierCoins());
      default -> {
      }
    }
  }

  private ProfileEditState.Limits limits() {
    return new ProfileEditState.Limits(this.bioLimit(), this.addon.profiles().economy().commentMaxLength);
  }

  private static boolean isControl(Key key) {
    return key == Key.L_CONTROL || key == Key.R_CONTROL;
  }

  // --- mouse ---

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button == null || !button.isLeft() || mouse == null) {
      return super.mouseClicked(mouse, button);
    }
    this.updateLayout();
    this.moveMouse(mouse.getX(), mouse.getY());
    this.updatePickerHover();
    if (!this.handleClick() && !this.edit.editingBio && !this.edit.editingFavorite) {
      this.edit.focused = ProfileEditState.Focus.NONE;
    }
    this.edit.syncEditFocus();
    return true;
  }

  /** The mouse wheel scrolls a long bio and turns the pages of the comments and of the frame shop. */
  @Override
  public boolean mouseScrolled(MutableMouse mouse, double delta) {
    boolean overBio = this.hovering(GuiSlots.BIO);
    if (delta == 0.0D || !overBio && !this.hovering(GuiSlots.list(this.isOwnProfile()))) {
      return super.mouseScrolled(mouse, delta);
    }
    int step = delta > 0.0D ? -1 : 1;
    if (overBio) {
      this.edit.scrollBio(step, this.bioLines());
    } else if (this.tabOpen(ProfileEditState.Tab.FRAMES)) {
      this.edit.framePage += step;
    } else if (this.tabOpen(ProfileEditState.Tab.DECORATIONS)) {
      this.edit.decorationPage += step;
    } else {
      this.edit.commentPage += step;
    }
    this.clampPages();
    return true;
  }

  private boolean handleClick() {
    if (this.clicked(GuiSlots.CLOSE)) {
      ProfileOpener.close();
      return true;
    }
    boolean handled = this.isOwnProfile() ? this.handleOwnClick() : this.handleVisitorClick();
    if (handled) {
      return true;
    }
    if (this.clicked(GuiSlots.COMMENTS_TAB)) {
      this.edit.tab = ProfileEditState.Tab.COMMENTS;
      return true;
    }
    boolean listHandled;
    if (this.tabOpen(ProfileEditState.Tab.FRAMES)) {
      listHandled = this.handleFrameShopClick();
    } else if (this.tabOpen(ProfileEditState.Tab.DECORATIONS)) {
      listHandled = this.handleDecorationShopClick();
    } else {
      listHandled = this.handleCommentClick();
    }
    return listHandled || this.hovering(CANVAS);
  }

  private boolean handleOwnClick() {
    if (this.clicked(GuiSlots.BIO_EDIT)) {
      long now = System.currentTimeMillis();
      if (!this.edit.editingBio) {
        this.edit.startBio(this.bio(), now);
      } else if (now - this.edit.bioEditStartedAt >= DOUBLE_CLICK_GUARD_MS) {
        this.saveBio();
      }
      return true;
    }
    if (this.clicked(GuiSlots.FAVORITE_EDIT)) {
      if (this.edit.editingFavorite) {
        this.saveFavorite();
      } else {
        this.edit.startFavorite(this.favoriteName());
      }
      return true;
    }
    if (this.clicked(GuiSlots.FRAMES_TAB)) {
      this.openShop(ProfileEditState.Tab.FRAMES);
      return true;
    }
    if (this.clicked(GuiSlots.DECO_TAB)) {
      this.openShop(ProfileEditState.Tab.DECORATIONS);
      return true;
    }
    return false;
  }

  private void openShop(ProfileEditState.Tab tab) {
    this.edit.stopEditing();
    this.edit.tab = tab;
  }

  private boolean handleVisitorClick() {
    if (this.edit.pickerOpen && this.edit.hoveredTier >= 0) {
      this.clickSound();
      this.sendComment(this.edit.activeTierCoins());
      return true;
    }
    if (this.clicked(GuiSlots.SEND)) {
      this.sendComment(this.edit.activeTierCoins());
      return true;
    }
    if (this.clicked(GuiSlots.SIGN_TOGGLE)) {
      this.edit.negativeRep = !this.edit.negativeRep;
      return true;
    }
    if (this.hovering(GuiSlots.COMMENT_FIELD)) {
      this.edit.focused = ProfileEditState.Focus.COMMENT;
      return true;
    }
    return false;
  }

  private boolean handleFrameShopClick() {
    int page = this.turnPage(this.edit.framePage, this.framePages());
    if (page != this.edit.framePage) {
      this.edit.framePage = page;
      return true;
    }
    int start = page * GuiSlots.FRAMES_PER_PAGE;
    for (int i = 0; i < GuiSlots.FRAMES_PER_PAGE && start + i < this.frames.size(); i++) {
      if (this.hovering(GuiSlots.frameButton(i))) {
        FrameInfo frame = this.frames.get(start + i);
        if (!frame.id.equals(FrameCatalog.canonical(this.profile.equippedFrame))) {
          this.clickSound();
          this.chooseFrame(frame);
        }
        return true;
      }
    }
    return false;
  }

  private boolean handleDecorationShopClick() {
    int page = this.turnPage(this.edit.decorationPage, this.decorationPages());
    if (page != this.edit.decorationPage) {
      this.edit.decorationPage = page;
      return true;
    }
    List<FrameInfo> decorations = DecorationCatalog.all();
    int start = page * GuiSlots.DECORATIONS_PER_PAGE;
    for (int i = 0; i < GuiSlots.DECORATIONS_PER_PAGE && start + i < decorations.size(); i++) {
      if (this.hovering(GuiSlots.decorationButton(i))) {
        FrameInfo decoration = decorations.get(start + i);
        if (!decoration.id.equals(DecorationCatalog.canonical(this.profile.equippedDecoration))) {
          this.clickSound();
          this.chooseDecoration(decoration);
        }
        return true;
      }
    }
    return false;
  }

  private boolean handleCommentClick() {
    int page = this.turnPage(this.edit.commentPage, this.commentPages());
    if (page != this.edit.commentPage) {
      this.edit.commentPage = page;
      return true;
    }
    boolean own = this.isOwnProfile();
    int perPage = GuiSlots.commentsPerPage(own);
    List<Comment> comments = this.comments();
    for (int row = 0; row < perPage && page * perPage + row < comments.size(); row++) {
      Comment comment = comments.get(page * perPage + row);
      if (this.canDelete(comment) && this.clicked(GuiSlots.deleteButton(own, row))) {
        this.deleteComment(comment);
        return true;
      }
    }
    return false;
  }

  /** Returns the page after a click on the pager, or the same page if the pager was not hit. */
  private int turnPage(int page, int pages) {
    if (page > 0 && this.clicked(GuiSlots.PAGER_PREV)) {
      return page - 1;
    }
    if (page < pages - 1 && this.clicked(GuiSlots.PAGER_NEXT)) {
      return page + 1;
    }
    return page;
  }

  private void updatePickerHover() {
    this.edit.hoveredTier = -1;
    this.edit.pickerOpen = !this.isOwnProfile()
        && (this.hovering(GuiSlots.SEND) || this.edit.pickerOpen && this.hovering(GuiSlots.TIER_POPUP));
    for (int i = 0; this.edit.pickerOpen && i < GuiSlots.COMMENT_TIERS.length; i++) {
      if (this.hovering(GuiSlots.tierRow(i))) {
        this.edit.hoveredTier = i;
        this.edit.selectedTier = i;
      }
    }
  }

  private boolean hovering(float[] slot) {
    return GuiSlots.contains(slot, this.mouseX, this.mouseY);
  }

  /** Like hovering, but plays the button sound. Only call it while handling a click. */
  private boolean clicked(float[] slot) {
    boolean hit = this.hovering(slot);
    if (hit) {
      this.clickSound();
    }
    return hit;
  }

  private void clickSound() {
    Laby.labyAPI().minecraft().sounds().playButtonPress();
  }

  // --- actions ---

  private void sendComment(int coinCost) {
    this.edit.pickerOpen = false;
    if (this.isOwnProfile()) {
      this.showStatus("profiles.ui.selfComment");
    } else if (this.edit.commentDraft.isBlank()) {
      this.showStatus("profiles.error.empty_comment");
    } else if (this.hasOwnComment()) {
      this.showStatus("profiles.error.already_commented");
    } else {
      String target = this.profile.uuid == null ? this.targetId : this.profile.uuid;
      this.addon.profiles().postComment(target, this.edit.commentDraft, coinCost, this.edit.negativeRep, this.whileOpen(result -> {
        if (result.ok) {
          this.edit.commentDraft = "";
          this.edit.focused = ProfileEditState.Focus.NONE;
          this.edit.commentPage = 0;
        }
        this.finish(result, "profiles.ui.commentSent");
      }));
    }
  }

  private boolean hasOwnComment() {
    for (Comment comment : this.comments()) {
      if (this.isMine(comment)) {
        return true;
      }
    }
    return false;
  }

  private void deleteComment(Comment comment) {
    this.addon.profiles().deleteComment(comment.id, this.whileOpen(result -> this.finish(result, "profiles.ui.commentDeleted")));
  }

  private void saveBio() {
    String cleaned = BioSanitizer.clean(this.edit.bioEdit.save()).trim();
    String bio = BioLayout.clamp(cleaned, this.bioLimit());
    this.edit.stopEditing();
    this.profile.bio = bio;
    this.addon.profiles().updateSelf(bio, null, this.whileOpen(result -> this.finish(result, "profiles.ui.bioSaved")));
  }

  private void saveFavorite() {
    String typed = PlayerNames.lookupName(this.edit.favoriteDraft);
    this.edit.stopEditing();
    this.addon.profiles().updateSelf(null, typed.isEmpty() ? "Nobody" : typed, this.whileOpen(result -> {
      if (result.ok && result.profile != null && result.profile.favorite != null) {
        this.profile.favorite = result.profile.favorite;
      }
      this.finish(result, "profiles.ui.saved");
    }));
  }

  private void chooseFrame(FrameInfo frame) {
    boolean owned = FrameCatalog.owns(this.viewerOwnedFrames(), frame.id);
    Consumer<ActionResult> done = this.whileOpen(result -> {
      if (result.ok) {
        this.profile.equippedFrame = frame.id;
      }
      this.finish(result, owned ? "profiles.ui.frameEquipped" : "profiles.ui.frameBought");
    });
    if (owned) {
      this.addon.profiles().equipFrame(frame.id, done);
    } else if (this.canAfford(frame)) {
      this.addon.profiles().buyFrame(frame.id, done);
    }
  }

  private void chooseDecoration(FrameInfo decoration) {
    boolean owned = DecorationCatalog.owns(this.viewerOwnedDecorations(), decoration.id);
    Consumer<ActionResult> done = this.whileOpen(result -> {
      if (result.ok) {
        this.profile.equippedDecoration = decoration.id;
      }
      this.finish(result, owned ? "profiles.ui.decorationEquipped" : "profiles.ui.decorationBought");
    });
    if (owned) {
      this.addon.profiles().equipDecoration(decoration.id, done);
    } else if (this.canAfford(decoration)) {
      this.addon.profiles().buyDecoration(decoration.id, done);
    }
  }

  /** Tells the player how many coins are missing if the price is too high. */
  private boolean canAfford(FrameInfo item) {
    int missing = item.price - this.viewerCoins();
    if (missing > 0) {
      this.showStatus("profiles.error.missing_coins", missing);
    }
    return missing <= 0;
  }

  /** Shows the outcome and loads the changed profile. */
  private void finish(ActionResult result, String successKey) {
    if (result.ok) {
      this.showStatus(successKey);
    } else {
      this.status = this.errorText(result);
      this.statusUntil = System.currentTimeMillis() + STATUS_VISIBLE_MS;
    }
    this.localRevision++;
    if (this.addon.profiles().isOfflinePreview()) {
      this.showLocalProfile();
    } else {
      this.refreshLive();
    }
  }

  private void showStatus(String key, Object... arguments) {
    this.status = this.addon.texts().get(key, arguments);
    this.statusUntil = System.currentTimeMillis() + STATUS_VISIBLE_MS;
  }

  private String errorText(ActionResult result) {
    for (String key : new String[] {result.code, result.error}) {
      if (key != null && this.addon.texts().has("profiles.error." + key)) {
        return this.addon.texts().get("profiles.error." + key);
      }
    }
    return this.addon.texts().get("profiles.ui.actionFailed");
  }

  /** Drops the callback if the screen was closed or reopened in the meantime. */
  private <T> Consumer<T> whileOpen(Consumer<T> action) {
    int generation = this.viewGeneration;
    return value -> {
      if (generation == this.viewGeneration) {
        action.accept(value);
      }
    };
  }

  // --- profile data ---

  private void showLocalProfile() {
    this.adopt(this.addon.profiles().immediateProfile(this.targetId, this.displayName));
  }

  private void refreshLive() {
    int revision = this.localRevision;
    this.addon.profiles().refreshLive(this.targetId, this.whileOpen(loaded -> {
      // A newer action already asked for fresher data.
      if (revision == this.localRevision) {
        this.adopt(loaded);
      }
    }), this.whileOpen(error -> this.showStatus("profiles.ui.loadError")));
  }

  private void adopt(Profile loaded) {
    if (loaded == null) {
      return;
    }
    this.profile = loaded;
    this.refreshDrafts();
    this.clampPages();
  }

  private void refreshDrafts() {
    this.edit.refresh(this.bio(), this.favoriteName());
  }

  private String bio() {
    return BioSanitizer.isPlaceholder(this.profile.bio) ? "" : this.profile.bio;
  }

  private int bioLimit() {
    return BioLayout.limit(this.addon.profiles().economy().bioMaxLength);
  }

  /** Number of lines of the text that the bio box shows right now. */
  private int bioLines() {
    if (!this.surface.ready()) {
      return 1;
    }
    return this.view.bioLines(this.painter, this.edit.editingBio ? this.edit.bioDraft : this.bio()).size();
  }

  private List<Comment> comments() {
    return this.profile.comments == null ? List.of() : this.profile.comments;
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
    return this.profile.ownedFrames == null ? List.of(FrameCatalog.DEFAULT_ID) : this.profile.ownedFrames;
  }

  private List<String> viewerOwnedDecorations() {
    return this.profile.viewer == null ? this.profile.ownedDecorations : this.profile.viewer.ownedDecorations;
  }

  // --- names ---

  private String shownUsername() {
    for (String name : new String[] {this.profile.username, this.displayName}) {
      if (PlayerLookup.isReadable(name) && !PlayerNames.isPlaceholder(name.trim())) {
        return name.trim();
      }
    }
    if (this.isOwnProfile()) {
      return SessionIdentity.name();
    }
    UUID uuid = ProfileModels.realUuid(this.profile.uuid);
    String found = LOOKUP.nameOf(uuid == null ? ProfileModels.realUuid(this.targetId) : uuid);
    if (found == null) {
      return PlayerNames.PLACEHOLDER;
    }
    this.profile.username = found;
    this.addon.profiles().rememberResolvedName(this.profile.uuid, found);
    return found;
  }

  private UUID favoriteUuid() {
    if (this.profile.favorite == null) {
      return null;
    }
    UUID uuid = ProfileModels.realUuid(this.profile.favorite.uuid);
    return uuid == null ? ProfileModels.realUuid(this.profile.favorite.username) : uuid;
  }

  /** Name of the favorite person, or an empty text while nobody is set or the name is still loading. */
  private String favoriteName() {
    if (this.profile.favorite == null) {
      return "";
    }
    String stored = this.profile.favorite.username;
    if (PlayerLookup.isReadable(stored) && !PlayerNames.isNobody(stored)) {
      return PlayerNames.lookupName(stored);
    }
    String found = LOOKUP.nameOf(this.favoriteUuid());
    return found == null ? "" : found;
  }

  private String favoriteLabel() {
    String name = this.favoriteName();
    if (!name.isEmpty()) {
      return "@" + name;
    }
    return this.favoriteUuid() == null ? this.addon.texts().get("profiles.ui.nobody") : "...";
  }

  private boolean isOwnProfile() {
    return isSelf(this.profile.uuid, this.profile.username) || isSelf(this.targetId, this.targetId);
  }

  private boolean isMine(Comment comment) {
    // Old comments without a UUID are matched by name.
    boolean noUuid = comment.authorUuid == null || comment.authorUuid.isEmpty();
    return isSelf(comment.authorUuid, noUuid ? comment.authorName : null);
  }

  private boolean canDelete(Comment comment) {
    return this.isOwnProfile() || isSelf(comment.authorUuid, null);
  }

  private static boolean isSelf(String uuid, String name) {
    UUID self = SessionIdentity.uuid();
    return self != null && self.toString().equalsIgnoreCase(uuid) || SessionIdentity.name().equalsIgnoreCase(name);
  }

  // --- layout ---

  /** The shops only exist on your own profile. */
  private boolean tabOpen(ProfileEditState.Tab tab) {
    return this.edit.tab == tab && this.isOwnProfile();
  }

  private int commentPages() {
    return GuiSlots.pages(this.comments().size(), GuiSlots.commentsPerPage(this.isOwnProfile()));
  }

  private int framePages() {
    return GuiSlots.pages(this.frames.size(), GuiSlots.FRAMES_PER_PAGE);
  }

  private int decorationPages() {
    return GuiSlots.pages(DecorationCatalog.all().size(), GuiSlots.DECORATIONS_PER_PAGE);
  }

  private void clampPages() {
    this.edit.clampCommentPage(this.commentPages());
    this.edit.clampFramePage(this.framePages());
    this.edit.clampDecorationPage(this.decorationPages());
  }

  private void updateLayout() {
    float width = this.screenWidth();
    float height = this.screenHeight();
    float gui = this.guiScale();
    if (this.painter != null && width == this.layoutWidth && height == this.layoutHeight && gui == this.layoutScale) {
      return;
    }
    this.layoutWidth = width;
    this.layoutHeight = height;
    this.layoutScale = gui;
    this.scale = Painter.fitScale(width, height, gui);
    this.originX = Math.round((width - GuiSlots.CANVAS_W * this.scale) / 2.0F);
    this.originY = Math.round((height - GuiSlots.CANVAS_H * this.scale) / 2.0F);
    this.painter = new Painter(this.surface, this.originX, this.originY, this.scale, gui);
  }

  private void moveMouse(float screenX, float screenY) {
    this.mouseX = (screenX - this.originX) / this.scale;
    this.mouseY = (screenY - this.originY) / this.scale;
  }

  private float guiScale() {
    return Math.max(1.0F, Laby.labyAPI().minecraft().minecraftWindow().getScale());
  }

  private float screenWidth() {
    float width = this.bounds().getWidth();
    return width > 1.0F ? width : Laby.labyAPI().minecraft().minecraftWindow().getScaledWidth();
  }

  private float screenHeight() {
    float height = this.bounds().getHeight();
    return height > 1.0F ? height : Laby.labyAPI().minecraft().minecraftWindow().getScaledHeight();
  }
}
