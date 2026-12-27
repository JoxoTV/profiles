package net.crossprofiles.core.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.ProfilesConfiguration;
import net.crossprofiles.core.ProfilesLanguage;
import net.crossprofiles.core.client.FriendList;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.Audience;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.BioSanitizer;
import net.crossprofiles.core.shared.Birthday;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.CommentEconomy;
import net.crossprofiles.core.shared.CommentText;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.Extras;
import net.crossprofiles.core.shared.Festival;
import net.crossprofiles.core.shared.News;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.Present;
import net.crossprofiles.core.shared.ProfileLinks;
import net.crossprofiles.core.shared.ProfileModels.ActionResult;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Place;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.ProfileModels.Wardrobe;
import net.crossprofiles.core.shared.ProfileModels;
import net.crossprofiles.core.shared.Shop;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.page.BadgesPage;
import net.crossprofiles.core.ui.page.CardPage;
import net.crossprofiles.core.ui.page.ChristmasPage;
import net.crossprofiles.core.ui.page.EasterPage;
import net.crossprofiles.core.ui.page.EventsPage;
import net.crossprofiles.core.ui.page.GardenPage;
import net.crossprofiles.core.ui.page.MenuPage;
import net.crossprofiles.core.ui.page.MuseumPage;
import net.crossprofiles.core.ui.page.NewYearPage;
import net.crossprofiles.core.ui.page.NewsPage;
import net.crossprofiles.core.ui.page.PageHost;
import net.crossprofiles.core.ui.page.PetPage;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.activity.types.SimpleActivity;
import net.labymod.api.client.gui.screen.key.InputType;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.key.MouseButton;
import net.labymod.api.configuration.loader.property.ConfigProperty;

/**
 * Profile screen: loads data and handles clicks, typing, and saving.
 * {@link ProfileView} does the drawing, {@link ProfileEditState} holds the text drafts.
 */
@AutoActivity
public class ProfileActivity extends SimpleActivity {

  private static final float[] CANVAS = {0.0F, 0.0F, GuiSlots.CANVAS_W, GuiSlots.CANVAS_H};
  private static final long STATUS_VISIBLE_MS = 4_000L;
  /** A part of the settings needs this long to fold out. */
  private static final float FOLD_MS = 190.0F;
  /** How long a clicked button stays down. */
  private static final long PRESS_MS = 130L;
  /** Moment that everything shows while the animations are switched off. */
  private static final long STILL_TIME = 330L;
  /** A second click delivery right after Edit must not save and close the editor. */
  private static final long DOUBLE_CLICK_GUARD_MS = 250L;
  /** The open card loads itself again after this time. If nobody has moved the mouse for a while, it takes more time. */
  private static final long RELOAD_MS = 5_000L;
  private static final long IDLE_RELOAD_MS = 60_000L;
  private static final long IDLE_AFTER_MS = 90_000L;
  /** The days of the server begin at midnight in Germany. */
  private static final ZoneId DAYS = ZoneId.of("Europe/Berlin");
  /** Shared by all profile screens, so names are only looked up once per game session. */
  private static final ProfileEditState.Fold GENERAL = ProfileEditState.Fold.GENERAL;
  /** Parts of the addon that the server already knows about, since the game has started. */
  private static final Set<String> BEEN = new HashSet<>();
  /** An intro takes this long, and a shorter one if somebody wants less of it. */
  private static final float INTRO_MS = 1_700.0F;
  private static final float CALM_INTRO_MS = 700.0F;
  private static final long INTRO_WAIT_MS = 900L;
  /** The same card shows its intro only once in this time, and another one after a short break. */
  private static final long SAME_CARD_MS = 90_000L;
  private static final long NEXT_CARD_MS = 2_500L;
  private static final Map<String, Long> INTROS_SEEN = new HashMap<>();
  private static long lastIntro;

  private static final PlayerLookup LOOKUP = new PlayerLookup(new LabyNetSource());

  private final CrossProfilesAddon addon;
  private final String targetId;
  private final String displayName;
  private final ProfileView view;
  private final ProfileEditState edit = new ProfileEditState();
  private final PlayerHeads heads = new PlayerHeads(LOOKUP);
  private final LabySurface surface = new LabySurface(this.heads);
  private final ProfileView.Scene scene = new ProfileView.Scene();
  private final ProfileSounds sounds;

  private Profile profile;
  /** The comments of the profile in the chosen order. */
  private List<Comment> comments = List.of();
  /** What the shops have today. */
  private final Map<Catalog, List<ShopItem>> shops = new EnumMap<>(Catalog.class);
  private String status = "";
  private boolean statusBad;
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
  private CardSize layoutSize;
  /** Counts down until the card is drawn without any hints on it, so it can be saved as a picture. */
  private boolean replaying;
  private float[] pressedSlot;
  private long pressedUntil;
  private int pictureIn;
  private boolean loadedLive;
  private int localRevision;
  private long loadedAt = System.currentTimeMillis();
  private long movedAt = System.currentTimeMillis();
  private volatile int viewGeneration;
  /** The page that is open instead of the card, or null. */
  private CardPage page;
  /** Pages that led to the open one, so the button back finds its way. */
  private final Deque<CardPage> before = new ArrayDeque<>();
  private final PageHost pages = new Host();
  private boolean toldTutorial;
  /** Posts of the news, or null while nobody has them. */
  private List<News.Post> news;
  /** When the intro of the card began, or 0 if it is over. It waits for the card until {@link #introWaits}. */
  private long introAt;
  private long introWaits;
  private String introStyle = "classic";
  /** When the card itself showed up, so its animal knows when to go on a trip. */
  private long shownAt = System.currentTimeMillis();

  public ProfileActivity(CrossProfilesAddon addon, String targetId, String displayName) {
    this.addon = addon;
    this.view = new ProfileView(addon.texts());
    this.sounds = new ProfileSounds(addon);
    this.targetId = PlayerNames.lookupName(targetId);
    String cleanedDisplay = PlayerNames.lookupName(displayName);
    this.scene.bar = MenuItem.bar(addon.configuration().menuBar().get());
    this.displayName = cleanedDisplay.isEmpty() ? PlayerNames.PLACEHOLDER : cleanedDisplay;
    this.scene.manageable = this::canManage;
    this.scene.version = addon.addonInfo().getVersion();
    this.showLocalProfile();
    this.welcome();
  }

  /** Shows the introduction and the question about the other players once more, as if everything was new. */
  public ProfileActivity replayIntroduction() {
    this.replaying = true;
    this.edit.introStep = 0;
    this.edit.window = ProfileEditState.Window.INTRO;
    return this;
  }

  /** Opens the page of a festival as soon as the screen shows up. */
  public ProfileActivity festival(Festival festival) {
    if (this.edit.window == ProfileEditState.Window.NEWS) {
      this.edit.window = null;
    }
    if (this.edit.window == null) {
      this.pages.open(this.pageOf(festival));
    }
    return this;
  }

  private CardPage pageOf(Festival festival) {
    return switch (festival) {
      case CHRISTMAS -> new ChristmasPage(this.pages);
      case NEW_YEAR -> new NewYearPage(this.pages, LocalDateTime::now);
      case EASTER -> new EasterPage(this.pages);
    };
  }

  /** New players get a short introduction, and everybody else sees the news of an update once. */
  private void welcome() {
    if (!this.isOwnProfile()) {
      this.addon.profiles().progress(DailyTask.VISIT, this.profile.uuid, ignored -> {
      });
      return;
    }
    String seen = this.addon.configuration().seenVersion().get();
    if (!this.scene.version.equals(seen)) {
      boolean known = !seen.isEmpty() || this.addon.profiles().hasPlayed();
      this.scene.newcomer = !known;
      this.edit.window = known ? ProfileEditState.Window.NEWS : ProfileEditState.Window.INTRO;
      this.addon.configuration().seenVersion().set(this.scene.version);
      this.addon.saveConfiguration();
    } else {
      this.askToConnect();
    }
  }

  /** Nothing goes to the server before the player has answered this once. */
  private void askToConnect() {
    if (this.edit.window == null && (this.replaying || !this.addon.configuration().askedOnline().get())) {
      this.replaying = false;
      this.edit.window = ProfileEditState.Window.CONNECT;
    }
  }

  /** The cake waits for the player once on their birthday. */
  private void celebrate() {
    String today = LocalDate.now().toString();
    if (this.edit.window == null && Birthday.isToday(this.profile.birthday, LocalDate.now()) && !this.addon.configuration().celebratedOn().get().equals(today)) {
      this.edit.window = ProfileEditState.Window.BIRTHDAY;
      this.addon.configuration().celebratedOn().set(today);
      this.addon.saveConfiguration();
      this.sounds.dressed(true);
    }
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
      this.been(this.isOwnProfile() ? "profile" : "visit");
      this.loadNews();
      this.beginIntro(false);
    }
  }

  @Override
  public void onCloseScreen() {
    this.saveTyped();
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
    this.showPage(this.edit.page());
    long now = System.currentTimeMillis();
    if (now - this.loadedAt >= (now - this.movedAt < IDLE_AFTER_MS ? RELOAD_MS : IDLE_RELOAD_MS)) {
      this.loadedAt = now;
      int revision = this.localRevision;
      this.addon.profiles().reload(this.targetId, this.whileOpen(loaded -> {
        if (revision == this.localRevision) {
          this.adopt(loaded);
        }
      }));
    }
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
    ProfileView.Scene scene = this.scene();
    float dark = Math.min(1.0F, scene.intro * 6.0F);
    context.canvas().submitAbsoluteRect(0.0F, 0.0F, this.screenWidth(), this.screenHeight(), Math.round(0x99 * dark) << 24);
    super.render(context);
    this.surface.drawWithPixelFont(() -> {
      if (this.page == null) {
        this.view.draw(this.painter, scene);
      } else {
        this.painter.press(null);
        this.page.draw(this.painter, scene.mouseX, scene.mouseY, scene.time);
        this.view.drawStatus(this.painter, scene);
      }
    });
    if (this.pictureIn > 0 && --this.pictureIn == 0) {
      this.takePicture();
    }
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
    scene.bio = this.shownBio();
    scene.bioLimit = this.bioLimit();
    scene.comments = this.comments;
    for (Catalog shop : Catalog.values()) {
      scene.shops.put(shop, this.shops.get(shop));
    }
    scene.coins = this.viewerCoins();
    scene.wardrobe = this.ownWardrobe();
    scene.together = this.addon.profiles().online();
    scene.connected = this.addon.configuration().online().get();
    scene.animations = this.addon.configuration().animations().get();
    scene.sounds = this.addon.configuration().sounds().get();
    ProfilesLanguage language = this.addon.configuration().language().get();
    scene.language = language == ProfilesLanguage.AUTO ? "" : language.title();
    scene.size = this.addon.configuration().cardSize().get();
    scene.time = scene.animations ? System.currentTimeMillis() : STILL_TIME;
    scene.intros = this.addon.configuration().intros().get();
    scene.depth = this.addon.configuration().depth().get();
    scene.calm = this.addon.configuration().calm().get();
    scene.paw = this.addon.configuration().paw().get();
    scene.since = scene.animations && this.pictureIn == 0 ? System.currentTimeMillis() - this.shownAt : -1L;
    scene.intro = this.page == null && this.pictureIn == 0 ? this.intro() : 1.0F;
    scene.introStyle = this.introStyle;
    scene.fold = scene.animations ? Math.min(1.0F, (System.currentTimeMillis() - this.edit.foldedAt) / FOLD_MS) : 1.0F;
    scene.status = this.pictureIn == 0 && System.currentTimeMillis() < this.statusUntil ? this.status : "";
    scene.statusBad = this.statusBad;
    if (this.pressedSlot != null && System.currentTimeMillis() >= this.pressedUntil) {
      this.pressedSlot = null;
      if (scene.animations) {
        this.sounds.release();
      }
    }
    scene.pressed = scene.animations ? this.pressedSlot : null;
    scene.caretVisible = System.currentTimeMillis() / 500L % 2L == 0L;
    boolean picture = this.pictureIn > 0;
    scene.mouseX = picture ? -1.0F : this.mouseX;
    scene.mouseY = picture ? -1.0F : this.mouseY;
    return scene;
  }

  // --- keyboard ---

  public boolean isTyping() {
    return this.page == null ? this.edit.isTyping() : this.page.typing();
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
    if (this.page != null) {
      return this.pageKey(key);
    }
    if (key == Key.ESCAPE && (this.edit.asking != null || this.edit.window != null)) {
      this.edit.asking = null;
      this.saveTyped();
      this.edit.closeWindow();
      return true;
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
      if (this.edit.changedComment() == null) {
        this.saveTyped();
        this.edit.stopEditing();
      } else {
        this.edit.clearComment();
      }
      this.refreshDrafts();
    } else if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
      this.submit();
    } else if (key == Key.BACK || key == Key.DELETE) {
      this.edit.backspace();
    } else if (key == Key.TAB) {
      this.edit.pickEmoji(0, this.limits());
    } else if (this.edit.controlHeld && key == Key.A) {
      this.edit.selectAll();
    } else if (this.edit.controlHeld && key == Key.V) {
      this.edit.paste(Laby.labyAPI().minecraft().getClipboard(), this.limits());
    }
    return true;
  }

  /** While a page is open, the keys belong to its field, and Escape leads back. */
  private boolean pageKey(Key key) {
    if (key == Key.ESCAPE) {
      this.page.leave();
    } else if ((key == Key.ENTER || key == Key.NUMPAD_ENTER) && this.page.goesOn()) {
      return true;
    } else if (this.page.typing() && (key == Key.ENTER || key == Key.NUMPAD_ENTER)) {
      this.page.submit();
    } else if (this.page.typing() && (key == Key.BACK || key == Key.DELETE)) {
      this.page.backspace();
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
    if (this.page == null ? this.edit.focused == ProfileEditState.Focus.NONE : !this.page.typing()) {
      return super.charTyped(key, character);
    }
    this.typeCharacter(character);
    return true;
  }

  public void typeCharacter(char character) {
    if (this.page != null) {
      this.page.type(character);
      return;
    }
    this.edit.syncEditFocus();
    this.edit.type(character, System.currentTimeMillis(), this.limits());
  }

  /** Whether the mouse points at something that does not belong to the field in which somebody types. */
  private boolean leavesField() {
    return switch (this.edit.focused) {
      case BIO -> {
        int rows = this.edit.visibleEmojiRows();
        yield !this.hovering(GuiSlots.BIO) && (rows == 0 || !this.hovering(GuiSlots.emojiPicker(false, rows)));
      }
      case FAVORITE -> !this.hovering(GuiSlots.FAVORITE);
      case STATUS -> !this.hovering(WindowSlots.STATUS_MENU);
      default -> false;
    };
  }

  /** Nobody has to click on the button: whatever they have typed about themselves is saved as soon as they leave the field. */
  private void saveTyped() {
    if (!this.isOwnProfile()) {
      return;
    }
    switch (this.edit.focused) {
      case BIO -> {
        if (!this.edit.bioDraft.trim().equals(this.bio().trim())) {
          this.saveBio();
        }
      }
      case FAVORITE -> {
        if (!PlayerNames.lookupName(this.edit.favoriteDraft).equalsIgnoreCase(this.favoriteName())) {
          this.saveFavorite();
        }
      }
      case STATUS -> {
        if (!this.edit.statusDraft.trim().equals(this.profile.statusText)) {
          this.saveStatus(null);
        }
      }
      case LINK -> {
        Platform platform = this.edit.link;
        String typed = this.edit.linkDraft.trim();
        // A code only counts with a click, and half a birthday is none.
        boolean changed = !this.edit.typingCode && (platform == null ? Birthday.parse(typed) != null && !typed.equals(Birthday.typed(this.profile.birthday))
            : !typed.equals(this.profile.links.getOrDefault(platform.key(), "")) || !typed.isEmpty() && this.edit.linkShown == this.profile.hiddenLinks.contains(platform.key()));
        if (changed) {
          this.saveLink();
        }
      }
      default -> {
      }
    }
  }

  private void submit() {
    switch (this.edit.focused) {
      case BIO -> this.saveBio();
      case FAVORITE -> this.saveFavorite();
      case COMMENT -> this.sendComment(this.edit.activeTierCoins());
      case STATUS -> this.saveStatus(null);
      case LINK -> this.saveLink();
      case REPLY -> this.saveReply();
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
    if (this.page != null) {
      this.page.click(this.mouseX, this.mouseY);
      return true;
    }
    if (this.introAt != 0L) {
      // A click skips the intro.
      this.introAt = 0L;
      return true;
    }
    this.updatePickerHover();
    if (this.edit.window == null && this.edit.asking == null && this.leavesField()) {
      this.saveTyped();
    }
    if (!this.handleClick() && (this.edit.focused == ProfileEditState.Focus.COMMENT || this.edit.focused == ProfileEditState.Focus.STATUS)) {
      this.edit.stopEditing();
    }
    this.edit.syncEditFocus();
    return true;
  }

  /** The mouse wheel scrolls the emojis, a long bio, and the badges, and turns the pages of the comments and of the frame shop. */
  @Override
  public boolean mouseScrolled(MutableMouse mouse, double delta) {
    if (this.page != null) {
      this.page.scroll(delta > 0.0D ? -1 : 1);
      return true;
    }
    if (this.edit.asking != null || this.edit.window != null) {
      return true;
    }
    int emojiRows = this.edit.visibleEmojiRows();
    if (delta != 0.0D && emojiRows > 0 && this.hovering(GuiSlots.emojiPicker(!this.isOwnProfile(), emojiRows))) {
      this.edit.scrollEmojis(delta > 0.0D ? -1 : 1);
      return true;
    }
    if (delta != 0.0D && this.hovering(GuiSlots.BADGES)) {
      this.scrollBadges(delta > 0.0D ? -1 : 1);
      return true;
    }
    if (delta != 0.0D && this.hovering(WindowSlots.LINKS_AREA)) {
      this.edit.scrollLinks(delta > 0.0D ? -1 : 1, Platform.onCard(this.profile.links, this.profile.hiddenLinks, this.isOwnProfile()).size());
      return true;
    }
    boolean overBio = this.hovering(GuiSlots.BIO);
    if (delta == 0.0D || !overBio && !this.hovering(GuiSlots.list(this.isOwnProfile()))) {
      return super.mouseScrolled(mouse, delta);
    }
    int step = delta > 0.0D ? -1 : 1;
    if (overBio) {
      this.edit.scrollBio(step, this.bioLines());
    } else {
      this.showPage(this.edit.page() + step);
    }
    return true;
  }

  private boolean handleClick() {
    if (this.edit.asking != null) {
      this.answerQuestion();
      return true;
    }
    if (this.edit.window != null) {
      this.handleWindowClick();
      return true;
    }
    if (this.edit.statusOpen && this.handleStatusClick()) {
      return true;
    }
    if (this.clicked(GuiSlots.CLOSE)) {
      ProfileOpener.close();
      return true;
    }
    if (this.clicked(WindowSlots.gear(this.isOwnProfile()))) {
      this.edit.stopEditing();
      this.edit.window = ProfileEditState.Window.SETTINGS;
      this.been("settings");
      return true;
    }
    if (this.view.petSlot() != null && this.hovering(this.view.petSlot())) {
      // The paw leads right to all animals, so the first one can move in.
      this.sounds.page(PageHost.Sound.PET);
      this.openItem(MenuItem.PETS);
      return true;
    }
    if (!this.profile.absent && this.clicked(WindowSlots.menu(this.isOwnProfile()))) {
      this.been("menu");
      this.pages.open(new MenuPage(this.pages, this::openItem, this.scene.waiting));
      return true;
    }
    if (!this.edit.editingBio && this.handleLinkClick()) {
      return true;
    }
    if (this.hovering(GuiSlots.BADGES)) {
      this.scrollBadges(this.hovering(GuiSlots.BADGES_LEFT) ? -1 : this.hovering(GuiSlots.BADGES_RIGHT) ? 1 : 0);
      return true;
    }
    boolean handled = this.isOwnProfile() ? this.handleOwnClick() : this.handleVisitorClick();
    if (handled) {
      return true;
    }
    if (this.clicked(GuiSlots.COMMENTS_TAB)) {
      this.edit.openTab(ProfileEditState.Tab.COMMENTS);
      return true;
    }
    if (this.openShop() == null && this.profile.commentCount > 1 && this.clicked(GuiSlots.ORDER)) {
      this.sortComments(this.edit.order.next());
      return true;
    }
    if (this.edit.page() > 0 && this.clicked(GuiSlots.PAGER_PREV)) {
      this.showPage(this.edit.page() - 1);
      return true;
    }
    if (this.edit.page() < this.pages() - 1 && this.clicked(GuiSlots.PAGER_NEXT)) {
      this.showPage(this.edit.page() + 1);
      return true;
    }
    Catalog shop = this.openShop();
    boolean listHandled = shop == null ? this.handleCommentClick() : this.handleShopClick(shop);
    return listHandled || this.hovering(CANVAS);
  }

  /** The button that opens the emojis, and the emojis themselves. There is one for the bio and one for the comment. */
  private boolean handleEmojiClick(boolean comment) {
    if (this.clicked(comment ? GuiSlots.COMMENT_EMOJI : GuiSlots.EMOJI_BUTTON)) {
      this.edit.toggleEmojis();
      this.been("emojis");
      return true;
    }
    int rows = this.edit.visibleEmojiRows();
    if (rows == 0 || !this.hovering(GuiSlots.emojiPicker(comment, rows))) {
      return false;
    }
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < GuiSlots.EMOJIS_PER_ROW; column++) {
        int index = this.edit.emojiAt(row, column);
        if (index >= 0 && this.clicked(GuiSlots.emojiCell(comment, rows, row, column))) {
          this.edit.pickEmoji(index, this.limits());
          return true;
        }
      }
    }
    return true;
  }

  private void scrollBadges(int step) {
    this.edit.scrollBadges(step, BadgeCatalog.of(this.profile.badges).size());
  }

  /** Whether somebody can write a comment on the open profile. */
  private boolean writable() {
    return !this.profile.absent && !this.profile.blocked && this.profile.commentsOpen;
  }

  private boolean handleOwnClick() {
    List<MenuItem> bar = this.scene.bar;
    for (int i = 0; i < bar.size(); i++) {
      if (this.clicked(WindowSlots.barButton(i, bar.size()))) {
        this.openItem(bar.get(i));
        return true;
      }
    }
    if (this.clicked(GuiSlots.COIN)) {
      this.been("rewards");
      this.edit.stopEditing();
      this.edit.window = ProfileEditState.Window.REWARDS;
      return true;
    }
    if (this.edit.editingBio && this.handleEmojiClick(false)) {
      return true;
    }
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
      this.been("frames");
      this.edit.openTab(ProfileEditState.Tab.FRAMES);
      return true;
    }
    if (this.clicked(GuiSlots.DECO_TAB)) {
      this.been("decorations");
      this.edit.openTab(ProfileEditState.Tab.DECORATIONS);
      return true;
    }
    return false;
  }

  private boolean handleVisitorClick() {
    if (this.profile.absent) {
      return false;
    }
    if (this.clicked(WindowSlots.GIVE)) {
      if (this.connected()) {
        this.openPresents();
      }
      return true;
    }
    if (this.clicked(WindowSlots.PROTECT_BUTTON)) {
      if (this.connected()) {
        this.edit.stopEditing();
        this.edit.window = ProfileEditState.Window.PROTECT;
      }
      return true;
    }
    if (!this.writable()) {
      return false;
    }
    if (this.handleEmojiClick(true)) {
      return true;
    }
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
      if (this.edit.changedComment() == null) {
        this.edit.negativeRep = !this.edit.negativeRep;
      } else {
        this.edit.clearComment();
      }
      return true;
    }
    if (this.hovering(GuiSlots.COMMENT_FIELD)) {
      this.edit.focused = ProfileEditState.Focus.COMMENT;
      return true;
    }
    return false;
  }

  private boolean handleShopClick(Catalog shop) {
    List<ShopItem> items = this.shops.get(shop);
    int perPage = GuiSlots.itemsPerPage(shop);
    int start = this.edit.page() * perPage;
    String worn = this.profile.equipped(shop);
    for (int i = 0; i < perPage && start + i < items.size(); i++) {
      if (!this.hovering(GuiSlots.shopCard(shop, i))) {
        continue;
      }
      ShopItem item = items.get(start + i);
      boolean wears = item.id().equals(worn);
      Present present = new Present(shop, item);
      if (this.scene.together && item.price() > 0 && !present.owned(this.ownWardrobe()) && this.clicked(WindowSlots.wish(GuiSlots.shopCard(shop, i)))) {
        this.wish(present);
        return true;
      }
      if (this.hovering(GuiSlots.shopButton(shop, i))) {
        if (!wears) {
          this.clickSound();
          this.choose(shop, item);
        }
      } else if (!wears || this.edit.tried(shop) != null) {
        this.clickSound();
        this.edit.tryOn(shop, item.id(), worn);
        this.addon.profiles().progress(DailyTask.TRY_ON, null, ignored -> {
        });
      }
      return true;
    }
    return false;
  }

  /** Some things only work together with the others. Without the connection, this asks for it or says that it is gone. */
  private boolean connected() {
    if (this.addon.profiles().online()) {
      return true;
    }
    this.edit.stopEditing();
    if (this.addon.configuration().online().get()) {
      this.showError("profiles.error.offline");
    } else {
      this.edit.window = ProfileEditState.Window.CONNECT;
    }
    return false;
  }

  private void openPresents() {
    this.edit.stopEditing();
    this.edit.presentPage = 0;
    this.edit.window = ProfileEditState.Window.PRESENTS;
  }

  private void wish(Present present) {
    boolean wished = this.profile.wishes.contains(present.key());
    if (!wished && this.profile.wishes.size() >= Present.MAX_WISHES) {
      this.showError("profiles.error.too_many_wishes", Present.MAX_WISHES);
      return;
    }
    this.addon.profiles().setWish(present, !wished, this.whileOpen(result -> this.finish(result, wished ? "profiles.ui.wishRemoved" : "profiles.ui.wishAdded")));
  }

  private void handlePresentClick() {
    if (this.edit.giving != null) {
      Present present = this.edit.giving;
      if (this.clicked(GuiSlots.QUESTION_YES)) {
        this.edit.giving = null;
        this.addon.profiles().give(this.profile.uuid, present, this.whileOpen(result -> {
          if (result.ok) {
            this.sounds.dressed(true);
          }
          this.finish(result, "profiles.ui.given", this.shownUsername());
        }));
      } else if (this.clicked(GuiSlots.QUESTION_NO)) {
        this.edit.giving = null;
      }
      return;
    }
    if (!this.hovering(WindowSlots.PRESENTS)) {
      this.edit.closeWindow();
      return;
    }
    List<Present> presents = this.scene.presents;
    int pages = GuiSlots.pages(presents.size(), WindowSlots.PRESENTS_PER_PAGE);
    int start = this.edit.presentPage * WindowSlots.PRESENTS_PER_PAGE;
    if (pages > 1 && this.clicked(WindowSlots.PRESENTS_PREV)) {
      this.edit.presentPage = Math.max(0, this.edit.presentPage - 1);
    } else if (pages > 1 && this.clicked(WindowSlots.PRESENTS_NEXT)) {
      this.edit.presentPage = Math.min(pages - 1, this.edit.presentPage + 1);
    }
    for (int i = 0; i < WindowSlots.PRESENTS_PER_PAGE && start + i < presents.size(); i++) {
      if (this.clicked(WindowSlots.presentButton(i))) {
        Present present = presents.get(start + i);
        if (this.isOwnProfile()) {
          this.wish(present);
          return;
        }
        int missing = present.item().price() - this.viewerCoins();
        if (missing > 0) {
          this.showError("profiles.error.missing_coins", missing);
        } else {
          this.edit.giving = present;
        }
        return;
      }
    }
  }

  private void handleWindowClick() {
    switch (this.edit.window) {
      case PRESENTS -> this.handlePresentClick();
      case UNPACK -> {
        if (this.clicked(WindowSlots.UNPACK_CLOSE)) {
          this.profile.gifts = List.of();
          this.edit.closeWindow();
          this.addon.profiles().unpack(this.whileOpen(result -> this.refreshLive()));
        }
      }
      case SETTINGS -> this.handleSettingsClick();
      case REPLY -> {
        if (this.clicked(WindowSlots.REPLY_SAVE)) {
          this.saveReply();
        } else if (!this.hovering(WindowSlots.REPLY)) {
          this.edit.closeWindow();
        }
      }
      case PROTECT -> this.handleProtectClick();
      case REPORT -> this.handleReportClick();
      case TOP -> this.handleRankingClick();
      case FRIENDS -> this.handleFriendClick();
      case REWARDS -> this.handleRewardClick();
      case LINKS -> this.handleLinkListClick();
      case LINK -> {
        if (this.clicked(WindowSlots.LINK_SAVE)) {
          this.saveLink();
        } else if (this.edit.link != null && this.clicked(WindowSlots.LINK_SHOWN)) {
          this.edit.linkShown = !this.edit.linkShown;
        } else if (!this.hovering(this.edit.link == null ? WindowSlots.LINK : WindowSlots.LINK_NAME)) {
          this.saveTyped();
          this.edit.closeWindow();
        }
      }
      case NEWS -> {
        if (this.clicked(WindowSlots.NEWS_CLOSE) || !this.hovering(WindowSlots.NEWS)) {
          this.edit.closeWindow();
          if (!this.addon.configuration().askedOnline().get()) {
            // The introduction ends with the question that these players do not know yet.
            this.edit.window = ProfileEditState.Window.INTRO;
          }
        }
      }
      case BIRTHDAY -> {
        if (this.clicked(WindowSlots.BIRTHDAY_CLOSE) || !this.hovering(WindowSlots.BIRTHDAY)) {
          this.edit.closeWindow();
        }
      }
      case INTRO -> {
        if (this.clicked(WindowSlots.introNext(this.edit.introStep)) && ++this.edit.introStep == WindowSlots.STEPS) {
          this.edit.introStep = 0;
          this.edit.closeWindow();
          // Whoever closes the window before the last step has skipped it.
          this.pages.remember("tutorial", "yes");
          this.finishTutorial();
          this.askToConnect();
        }
      }
      case CONNECT -> {
        if (this.clicked(WindowSlots.CONNECT_MORE)) {
          Laby.labyAPI().minecraft().chatExecutor().openUrl(ProfileLinks.privacy(this.addon.texts().get("profiles.commands.language")));
        } else if (this.clicked(WindowSlots.CONNECT_YES)) {
          this.edit.closeWindow();
          this.setOnline(true);
        } else if (this.clicked(WindowSlots.CONNECT_NO)) {
          this.edit.closeWindow();
          this.setOnline(false);
        }
      }
      case DELETE -> {
        if (this.clicked(WindowSlots.DELETE_YES)) {
          this.edit.closeWindow();
          BEEN.clear();
          this.addon.profiles().deleteMe(this.whileOpen(result -> this.finish(result, "profiles.ui.deleted")));
        } else if (this.clicked(WindowSlots.DELETE_NO)) {
          this.edit.closeWindow();
        }
      }
    }
  }

  private void setOnline(boolean wanted) {
    this.addon.profiles().setOnline(wanted, this.whileOpen(connected -> {
      if (connected) {
        this.showStatus("profiles.ui.connectDone");
        this.refreshLive();
      } else {
        this.showLocalProfile();
        if (wanted) {
          this.showStatus("profiles.ui.connectLater");
        }
      }
    }));
  }

  private void saveReply() {
    Comment comment = this.edit.replyTo;
    this.addon.profiles().reply(comment.id, this.edit.replyDraft.trim(), this.whileOpen(result -> {
      if (result.ok) {
        this.edit.closeWindow();
      }
      this.finish(result, "profiles.ui.saved");
    }));
  }

  private void handleReportClick() {
    for (int i = 0; i < WindowSlots.REASONS; i++) {
      if (this.clicked(WindowSlots.reportReason(i))) {
        String comment = this.edit.reportedComment;
        this.edit.closeWindow();
        this.addon.profiles().report(comment, this.profile.uuid, ProfileWindows.REASONS[i], this.whileOpen(result -> this.finish(result, "profiles.ui.reported")));
        return;
      }
    }
    if (this.clicked(WindowSlots.REPORT_CANCEL) || !this.hovering(WindowSlots.REPORT)) {
      this.edit.closeWindow();
    }
  }

  private void handleProtectClick() {
    if (this.clicked(WindowSlots.PROTECT_REPORT)) {
      this.edit.startReport(null);
    } else if (this.clicked(WindowSlots.PROTECT_BLOCK)) {
      boolean blocked = !this.profile.blocked;
      this.edit.closeWindow();
      this.addon.profiles().setBlocked(this.profile.uuid, blocked,
          this.whileOpen(result -> this.finish(result, blocked ? "profiles.ui.blockDone" : "profiles.ui.unblockDone", this.shownUsername())));
    } else if (!this.hovering(WindowSlots.PROTECT)) {
      this.edit.closeWindow();
    }
  }

  private void handleRankingClick() {
    for (int i = 0; i < WindowSlots.TOP_LISTS; i++) {
      if (this.clicked(WindowSlots.topTab(i))) {
        this.edit.topList = i;
        return;
      }
    }
    List<Place> places = ProfileWindows.places(this.scene.ranking, this.edit.topList);
    for (int i = 0; i < places.size() && i < WindowSlots.TOP_PLACES; i++) {
      if (this.clicked(WindowSlots.topRow(i))) {
        ProfileOpener.open(this.addon, places.get(i).uuid, places.get(i).username);
        return;
      }
    }
    if (!this.hovering(WindowSlots.TOP)) {
      this.edit.closeWindow();
    }
  }

  private void handleFriendClick() {
    List<FriendRow> friends = this.scene.friends;
    if (friends == null || !this.hovering(WindowSlots.FRIENDS)) {
      this.edit.closeWindow();
      return;
    }
    int pages = GuiSlots.pages(friends.size(), WindowSlots.FRIENDS_PER_PAGE);
    int start = this.edit.friendPage * WindowSlots.FRIENDS_PER_PAGE;
    if (pages > 1 && this.clicked(WindowSlots.FRIENDS_PREV)) {
      this.edit.friendPage = Math.max(0, this.edit.friendPage - 1);
    } else if (pages > 1 && this.clicked(WindowSlots.FRIENDS_NEXT)) {
      this.edit.friendPage = Math.min(pages - 1, this.edit.friendPage + 1);
    }
    for (int i = 0; i < WindowSlots.FRIENDS_PER_PAGE && start + i < friends.size(); i++) {
      if (this.clicked(WindowSlots.friendRow(i))) {
        FriendRow friend = friends.get(start + i);
        ProfileOpener.open(this.addon, friend.uuid(), friend.name());
        return;
      }
    }
  }

  private void handleRewardClick() {
    Daily daily = this.profile.daily;
    if (daily == null || !this.hovering(WindowSlots.REWARDS)) {
      this.edit.closeWindow();
      return;
    }
    Consumer<ActionResult> done = this.whileOpen(result -> {
      if (result.ok) {
        this.sounds.dressed(true);
        this.finish(result, "profiles.ui.earned", result.earned);
      }
    });
    if (daily.rewardOpen() && this.hovering(WindowSlots.rewardButton(0))) {
      this.addon.profiles().claimReward(done);
    }
    List<DailyTask> tasks = daily.tasks();
    for (int i = 0; i < tasks.size(); i++) {
      if (daily.open(tasks.get(i)) && this.hovering(WindowSlots.rewardButton(i + 1))) {
        this.addon.profiles().claimTask(tasks.get(i), done);
      }
    }
  }

  private boolean handleStatusClick() {
    for (Presence presence : Presence.values()) {
      if (presence != Presence.OFFLINE && this.clicked(WindowSlots.statusRow(presence))) {
        this.saveStatus(presence);
        return true;
      }
    }
    if (this.clicked(WindowSlots.STATUS_SAVE)) {
      this.saveStatus(null);
    } else if (this.hovering(WindowSlots.STATUS_FIELD)) {
      this.edit.stopEditing();
      this.edit.focused = ProfileEditState.Focus.STATUS;
    }
    return this.hovering(WindowSlots.STATUS_MENU);
  }

  /** On your own profile, an icon opens the window for your name. On others, it opens their page or copies their name. */
  private boolean handleLinkClick() {
    List<Platform> shown = Platform.onCard(this.profile.links, this.profile.hiddenLinks, this.isOwnProfile());
    int last = Math.max(0, shown.size() - Platform.VISIBLE);
    int first = Math.min(this.edit.linkScroll, last);
    if (first > 0 && this.clicked(WindowSlots.LINKS_LEFT) || first < last && this.clicked(WindowSlots.LINKS_RIGHT)) {
      this.edit.scrollLinks(this.hovering(WindowSlots.LINKS_LEFT) ? -1 : 1, shown.size());
      return true;
    }
    if (this.isOwnProfile() && this.clicked(WindowSlots.LINKS_MORE)) {
      this.edit.stopEditing();
      this.edit.window = ProfileEditState.Window.LINKS;
      return true;
    }
    for (int i = 0; i < Math.min(Platform.VISIBLE, shown.size()); i++) {
      Platform platform = shown.get(first + i);
      String name = this.profile.links.get(platform.key());
      if (!this.clicked(WindowSlots.link(i))) {
        continue;
      }
      if (this.isOwnProfile()) {
        this.openLink(platform);
        return true;
      }
      String address = platform.address(name);
      if (address == null) {
        Laby.labyAPI().minecraft().setClipboard(name);
        this.showStatus("profiles.ui.linkCopied", name);
      } else {
        Laby.labyAPI().minecraft().chatExecutor().openUrl(address);
      }
      return true;
    }
    return false;
  }

  /** The list of all platforms: a click on a box shows or hides the platform, and a click next to it changes the name. */
  private void handleLinkListClick() {
    for (Platform platform : Platform.values()) {
      if (!this.clicked(WindowSlots.linkCell(platform))) {
        continue;
      }
      String key = platform.key();
      String name = this.profile.links.get(key);
      if (name == null || !this.hovering(WindowSlots.linkBox(platform))) {
        this.openLink(platform);
        return;
      }
      boolean show = this.profile.hiddenLinks.contains(key);
      this.profile.hiddenLinks = new ArrayList<>(this.profile.hiddenLinks);
      if (show) {
        this.profile.hiddenLinks.remove(key);
      } else {
        this.profile.hiddenLinks.add(key);
      }
      this.addon.profiles().setLink(platform, name, show, this.whileOpen(result -> this.finish(result, "profiles.ui.saved")));
      return;
    }
    if (this.clicked(WindowSlots.LINKS_DONE) || !this.hovering(WindowSlots.LINK_LIST)) {
      this.edit.closeWindow();
    }
  }

  private void openLink(Platform platform) {
    this.edit.startLink(platform, this.profile.links.getOrDefault(platform.key(), ""));
    this.edit.linkShown = !this.profile.hiddenLinks.contains(platform.key());
  }

  private void saveStatus(Presence presence) {
    String text = presence == null ? this.edit.statusDraft : null;
    if (text != null) {
      this.edit.stopEditing();
    }
    this.addon.profiles().setStatus(presence, text, this.whileOpen(result -> this.finish(result, "profiles.ui.statusSaved")));
  }

  private void redeem() {
    this.addon.profiles().redeem(this.edit.linkDraft.trim(), this.whileOpen(result -> {
      Present present = Present.of(result.item);
      if (result.ok) {
        this.edit.closeWindow();
        this.sounds.dressed(true);
      }
      if (present == null) {
        this.finish(result, "profiles.ui.earned", result.earned);
      } else {
        String kind = present.catalog() == Catalog.FRAMES ? "frame." : "decoration.";
        this.finish(result, "profiles.ui.codeItem", this.addon.texts().get("profiles." + kind + present.item().id()));
      }
    }));
  }

  private void saveLink() {
    if (this.edit.typingCode) {
      this.redeem();
      return;
    }
    Platform platform = this.edit.link;
    Consumer<ActionResult> done = this.whileOpen(result -> {
      if (result.ok && this.edit.window == ProfileEditState.Window.LINK && this.edit.link == platform) {
        this.edit.closeWindow();
      }
      this.finish(result, "profiles.ui.saved");
    });
    if (this.edit.link != null) {
      this.addon.profiles().setLink(platform, this.edit.linkDraft, this.edit.linkShown, done);
      return;
    }
    String birthday = Birthday.parse(this.edit.linkDraft);
    if (birthday == null) {
      done.accept(ActionResult.failed("invalid_birthday"));
    } else {
      this.addon.profiles().setBirthday(birthday, done);
    }
  }

  /** A click next to the open settings closes them. */
  private void handleSettingsClick() {
    boolean own = this.isOwnProfile();
    ProfileEditState.Fold open = this.edit.fold;
    for (ProfileEditState.Fold line : ProfileEditState.Fold.of(own)) {
      if (this.clicked(WindowSlots.foldLine(own, line, open, open, 1.0F))) {
        this.edit.folded = open;
        this.edit.fold = line;
        this.edit.foldedAt = line == open ? 0L : System.currentTimeMillis();
        return;
      }
    }
    if (!this.hovering(WindowSlots.settings(own, open, open, 1.0F))) {
      this.edit.closeWindow();
      return;
    }
    switch (open) {
      case GENERAL -> this.handleGeneralClick(own);
      case BAR -> this.handleBarClick();
      case EFFECTS -> this.handleEffectClick(own);
    }
    this.addon.saveConfiguration();
  }

  /** Puts something into the bar or takes it out. */
  private void handleBarClick() {
    ConfigProperty<String> stored = this.addon.configuration().menuBar();
    if (this.clicked(WindowSlots.barReset())) {
      stored.set("usual");
    }
    for (MenuItem item : MenuItem.values()) {
      if (this.clicked(WindowSlots.barSwitch(item))) {
        String next = MenuItem.toggled(this.scene.bar, item);
        if (next == null) {
          this.showError("profiles.menu.full");
        } else {
          stored.set(next);
        }
      }
    }
    this.scene.bar = MenuItem.bar(stored.get());
  }

  private void handleEffectClick(boolean own) {
    ProfilesConfiguration settings = this.addon.configuration();
    ProfileEditState.Fold fold = ProfileEditState.Fold.EFFECTS;
    int row = own ? 2 : 0;
    if (own && this.clicked(WindowSlots.settingButton(true, fold, 0))) {
      String next = Extras.INTROS.get((Extras.INTROS.indexOf(this.profile.extras.intro) + 1) % Extras.INTROS.size());
      this.pages.act("intro", next, result -> {
        if (!result.ok) {
          this.show(this.errorText(result), true);
        }
      });
    } else if (own && this.clicked(WindowSlots.wideButton(true, fold, 1, 0, 1))) {
      this.edit.closeWindow();
      this.beginIntro(true);
    } else if (this.clicked(WindowSlots.settingButton(own, fold, row))) {
      settings.intros().set(!settings.intros().get());
    } else if (this.clicked(WindowSlots.settingButton(own, fold, row + 1))) {
      settings.depth().set(!settings.depth().get());
    } else if (this.clicked(WindowSlots.settingButton(own, fold, row + 2))) {
      settings.calm().set(!settings.calm().get());
    } else if (this.clicked(WindowSlots.settingButton(own, fold, row + 3))) {
      settings.paw().set(!settings.paw().get());
    }
  }

  private void handleGeneralClick(boolean own) {
    ProfilesConfiguration settings = this.addon.configuration();
    if (this.clicked(WindowSlots.settingButton(own, GENERAL, 0))) {
      settings.language().set(settings.language().get().next());
    } else if (this.clicked(WindowSlots.settingButton(own, GENERAL, 1))) {
      settings.animations().set(!settings.animations().get());
    } else if (this.hovering(WindowSlots.settingButton(own, GENERAL, 2))) {
      settings.sounds().set(!settings.sounds().get());
      this.clickSound();
    } else if (this.clicked(WindowSlots.settingButton(own, GENERAL, 3))) {
      settings.cardSize().set(settings.cardSize().get().next());
    } else if (own && this.clicked(WindowSlots.settingButton(own, GENERAL, 4))) {
      this.edit.startBirthday(Birthday.typed(this.profile.birthday));
    } else if (own && this.clicked(WindowSlots.settingButton(true, GENERAL, 5))) {
      this.edit.closeWindow();
      if (settings.online().get()) {
        this.setOnline(false);
      } else {
        this.edit.window = ProfileEditState.Window.CONNECT;
      }
    } else if (own && this.clicked(WindowSlots.settingButton(true, GENERAL, 6))) {
      Audience next = Audience.of(this.profile.commentsFrom).next();
      this.addon.profiles().setCommentsFrom(next, this.whileOpen(result -> this.finish(result, "profiles.ui.saved")));
    } else if (own && this.clicked(WindowSlots.deleteDataButton())) {
      this.edit.window = ProfileEditState.Window.DELETE;
    } else if (own && this.clicked(WindowSlots.introductionButton())) {
      this.replayIntroduction();
    } else if (this.clicked(WindowSlots.pictureButton(own))) {
      this.edit.closeWindow();
      this.pictureIn = 3;
    }
  }

  // --- everything behind the bar and the menu ---

  /** Opens a part of the addon. Some of them are pages, and the others are windows on the card. */
  private void openItem(MenuItem item) {
    this.been(item == MenuItem.EVENTS || item == MenuItem.SHOP ? "" : item.key());
    switch (item) {
      case FRIENDS -> {
        this.pages.open(null);
        this.edit.friendPage = 0;
        this.scene.friends = FriendList.known() ? FriendList.all() : null;
        this.edit.window = ProfileEditState.Window.FRIENDS;
      }
      case EVENTS -> this.pages.open(new EventsPage(this.pages, festival -> this.pages.open(this.pageOf(festival))));
      case NEWS -> {
        if (!this.addon.profiles().online()) {
          this.pages.open(null);
        }
        if (this.connected()) {
          this.loadNews();
          this.pages.open(new NewsPage(this.pages, () -> this.news, address -> Laby.labyAPI().minecraft().chatExecutor().openUrl(address)));
        }
      }
      case SHOP -> {
        this.pages.open(null);
        this.been("frames");
        this.edit.openTab(ProfileEditState.Tab.FRAMES);
      }
      case BADGES -> this.pages.open(new BadgesPage(this.pages));
      case WISHES -> {
        this.pages.open(null);
        if (this.connected()) {
          this.openPresents();
        }
      }
      case CODES -> {
        this.pages.open(null);
        if (this.connected()) {
          this.edit.startCode();
        }
      }
      case RANKING -> {
        this.pages.open(null);
        if (this.connected()) {
          this.edit.window = ProfileEditState.Window.TOP;
          this.addon.profiles().loadRanking(this.whileOpen(ranking -> this.scene.ranking = ranking));
        }
      }
      case PETS -> this.pages.open(new PetPage(this.pages));
      case GARDEN -> this.pages.open(new GardenPage(this.pages, LocalDateTime::now));
      case MUSEUM -> this.pages.open(new MuseumPage(this.pages));
    }
  }

  /** Gets the news. A new post gets a dot in the bar, and one short line that comes only once. */
  private void loadNews() {
    if (!this.isOwnProfile() || !this.addon.profiles().online()) {
      return;
    }
    this.addon.profiles().loadNews(this.addon.texts().get("profiles.commands.language"), this.whileOpen(posts -> {
      this.news = posts;
      this.scene.waiting = this.waiting();
      if (!posts.isEmpty() && !this.pages.recall("told").equals(posts.get(0).id) && NewsPage.unread(this.pages, posts.subList(0, 1)) > 0) {
        this.pages.remember("told", posts.get(0).id);
        if (this.edit.window == null && this.page == null) {
          this.showStatus("profiles.news.toast", posts.get(0).title);
        }
      }
    }));
  }

  /** Everything where something new waits, so the bar can show a dot. */
  private Set<MenuItem> waiting() {
    Set<MenuItem> waiting = EnumSet.noneOf(MenuItem.class);
    if (!this.isOwnProfile()) {
      return waiting;
    }
    Extras extras = this.profile.extras;
    LocalDate day = extras.festivalDay(LocalDate.now(DAYS));
    for (Festival festival : Festival.values()) {
      if (festival.waits(extras.festivals, day, extras.trying())) {
        waiting.add(MenuItem.EVENTS);
      }
    }
    if (NewsPage.unread(this.pages, this.news) > 0) {
      waiting.add(MenuItem.NEWS);
    }
    if (extras.garden.news) {
      waiting.add(MenuItem.GARDEN);
    }
    return waiting;
  }

  /** Writes down once that the player has been in a part of the addon. Whoever has seen all of them gets a badge. */
  private void been(String place) {
    if (!Extras.PLACES.contains(place) || this.isOwnProfile() && this.profile.extras.places.contains(place) || !BEEN.add(place)) {
      return;
    }
    this.addon.profiles().extra("place", place, this.whileOpen(result -> {
      if (!result.ok) {
        BEEN.remove(place);
      } else if (result.extras != null && this.isOwnProfile()) {
        this.profile.extras = result.extras;
      }
    }));
  }

  /** The server hears about the introduction as soon as the player is connected. */
  private void finishTutorial() {
    if (this.isOwnProfile() && !this.profile.extras.tutorial && !this.toldTutorial && this.pages.recall("tutorial").equals("yes") && this.addon.profiles().online()) {
      this.toldTutorial = true;
      this.addon.profiles().extra("tutorial", "", this.whileOpen(result -> this.refreshLive()));
    }
  }

  // --- intro ---

  /**
   * Starts the intro of this card. Everybody chooses the one that others see when they open the card, so there is none on your own card.
   *
   * @param asked the player wants to see it once more, whatever the settings say
   */
  private void beginIntro(boolean asked) {
    if (this.isOwnProfile() && !asked) {
      return;
    }
    ProfilesConfiguration settings = this.addon.configuration();
    long now = System.currentTimeMillis();
    Long before = INTROS_SEEN.put(this.profile.uuid, now);
    boolean again = before != null && now - before < SAME_CARD_MS || now - lastIntro < NEXT_CARD_MS;
    if (!asked && (again || !settings.intros().get() || !settings.animations().get() || this.edit.window != null || this.page != null)) {
      return;
    }
    lastIntro = now;
    this.introAt = now;
    this.shownAt = now;
    // Somebody else has chosen the intro of their card, so it has to be there first. It never waits long.
    this.introWaits = asked || !this.addon.profiles().online() ? now : now + INTRO_WAIT_MS;
    this.introStyle = settings.calm().get() ? "classic" : this.profile.extras.intro;
    this.sounds.page(this.introStyle.equals("book") || this.introStyle.equals("classic") ? PageHost.Sound.OPEN : PageHost.Sound.MAGIC);
  }

  /** How much of the intro is over. */
  private float intro() {
    if (this.introAt == 0L) {
      return 1.0F;
    }
    long now = System.currentTimeMillis();
    boolean calm = this.addon.configuration().calm().get();
    float length = calm ? CALM_INTRO_MS : INTRO_MS;
    if (now < this.introWaits) {
      // The lights circle until the card has come.
      float part = Math.min(CardIntro.WAITS_AT, (now - this.introAt) / length);
      this.introAt = Math.max(this.introAt, now - Math.round(CardIntro.WAITS_AT * length));
      return part;
    }
    float part = (now - this.introAt) / length;
    if (part >= 1.0F) {
      this.introAt = 0L;
      return 1.0F;
    }
    return part;
  }

  /** The card of somebody else has come from the server, so its intro can go on. */
  private void introReady() {
    if (this.introAt != 0L && System.currentTimeMillis() < this.introWaits) {
      this.introWaits = 0L;
      if (!this.addon.configuration().calm().get()) {
        this.introStyle = this.profile.extras.intro;
      }
    }
  }

  /** Minecraft takes a screenshot, and {@link ProfilePicture} cuts out the card before it is saved. */
  private void takePicture() {
    float width = GuiSlots.CANVAS_W * this.scale;
    float height = GuiSlots.CANVAS_H * this.scale;
    ProfilePicture.next(this.originX / this.layoutWidth, this.originY / this.layoutHeight, width / this.layoutWidth, height / this.layoutHeight);
    Laby.labyAPI().minecraft().takeScreenshot();
    this.showStatus("profiles.ui.pictureSaved");
  }

  /** The question before an expensive purchase keeps everything else closed until somebody answers it. */
  private void answerQuestion() {
    ShopItem item = this.edit.asking;
    Catalog shop = this.openShop();
    if (this.clicked(GuiSlots.QUESTION_YES)) {
      this.edit.asking = null;
      if (shop != null) {
        this.buy(shop, item);
      }
    } else if (this.clicked(GuiSlots.QUESTION_NO)) {
      this.edit.asking = null;
    }
  }

  private boolean handleCommentClick() {
    boolean own = this.isOwnProfile();
    int perPage = GuiSlots.commentsPerPage(own);
    int start = this.edit.page() * perPage;
    for (int row = 0; row < perPage && start + row < this.comments.size(); row++) {
      Comment comment = this.comments.get(start + row);
      boolean manageable = this.canManage(comment);
      if (this.scene.together && own && this.clicked(GuiSlots.replyButton(row))) {
        this.edit.startReply(comment);
        return true;
      }
      if (this.scene.together && (own || !manageable) && this.clicked(GuiSlots.reportButton(own, row))) {
        this.edit.startReport(comment.id);
        return true;
      }
      if (!manageable) {
        continue;
      }
      if (this.clicked(GuiSlots.deleteButton(own, row))) {
        this.deleteComment(comment);
        return true;
      }
      if (this.clicked(GuiSlots.secondButton(own, row))) {
        if (own) {
          this.pinComment(comment);
        } else {
          this.edit.startComment(comment.id, comment.message);
        }
        return true;
      }
    }
    return false;
  }

  private void updatePickerHover() {
    boolean typing = this.edit.focused == ProfileEditState.Focus.STATUS;
    this.edit.statusOpen = this.isOwnProfile() && this.edit.window == null && this.edit.asking == null
        && (typing || this.hovering(WindowSlots.STATUS) || this.edit.statusOpen && this.hovering(WindowSlots.STATUS_MENU));
    this.edit.hoveredTier = -1;
    this.edit.pickerOpen = !this.isOwnProfile() && this.writable() && this.edit.changedComment() == null
        && (this.hovering(GuiSlots.SEND) || this.edit.pickerOpen && this.hovering(GuiSlots.TIER_POPUP));
    for (int i = 0; this.edit.pickerOpen && i < CommentEconomy.TIERS.length; i++) {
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
      this.press(slot);
      this.clickSound();
    }
    return hit;
  }

  /** Lets a button go down for a moment. */
  private void press(float[] slot) {
    this.pressedSlot = slot;
    this.pressedUntil = System.currentTimeMillis() + PRESS_MS;
  }

  private void clickSound() {
    this.sounds.click();
  }

  // --- actions ---

  /** Sends a new comment, or the new text of the one that you are changing. */
  private void sendComment(int coinCost) {
    this.edit.pickerOpen = false;
    String text = CommentText.clean(this.edit.commentDraft, this.limits().comment());
    String problem = CommentText.problem(text);
    String changed = this.edit.changedComment();
    if (!this.addon.profiles().online() && !this.addon.configuration().online().get()) {
      // Comments go to the other players, so this needs the connection.
      this.edit.stopEditing();
      this.edit.window = ProfileEditState.Window.CONNECT;
    } else if (this.isOwnProfile()) {
      this.showError("profiles.ui.selfComment");
    } else if (problem != null) {
      this.showError("profiles.error." + problem);
    } else if (changed != null) {
      this.addon.profiles().editComment(changed, text, this.sent("profiles.ui.commentChanged"));
    } else if (this.hasOwnComment()) {
      this.showError("profiles.error.already_commented");
    } else {
      String target = this.profile.uuid == null ? this.targetId : this.profile.uuid;
      this.addon.profiles().postComment(target, text, coinCost, this.edit.negativeRep, this.sent("profiles.ui.commentSent"));
    }
  }

  /** Empties the field if it worked, and shows the newest comments first, so you can see yours. */
  private Consumer<ActionResult> sent(String successKey) {
    return this.whileOpen(result -> {
      if (result.ok) {
        this.edit.clearComment();
        this.sortComments(CommentOrder.NEWEST);
      }
      this.finish(result, successKey);
    });
  }

  private boolean hasOwnComment() {
    if (this.profile.comments == null) {
      return false;
    }
    for (Comment comment : this.profile.comments) {
      if (this.isMine(comment)) {
        return true;
      }
    }
    return false;
  }

  private void sortComments(CommentOrder order) {
    this.edit.order = order;
    this.comments = this.profile.comments == null ? List.of() : order.apply(this.profile.comments);
    this.edit.tab = ProfileEditState.Tab.COMMENTS;
    this.showPage(0);
  }

  private void pinComment(Comment comment) {
    String done = comment.pinned ? "profiles.ui.commentUnpinned" : "profiles.ui.commentPinned";
    this.addon.profiles().pinComment(comment.id, !comment.pinned, this.whileOpen(result -> this.finish(result, done)));
  }

  private void deleteComment(Comment comment) {
    if (comment.id != null && comment.id.equals(this.edit.changedComment())) {
      this.edit.clearComment();
    }
    this.addon.profiles().deleteComment(comment.id, this.whileOpen(result -> this.finish(result, "profiles.ui.commentDeleted")));
  }

  private void saveBio() {
    String cleaned = BioSanitizer.clean(this.edit.bioEdit.save()).trim();
    String bio = BioLayout.clamp(cleaned, this.bioLimit());
    this.edit.stopEditing();
    this.profile.bio = bio;
    boolean refused = bio.equals(BioSanitizer.LOCKED);
    this.addon.profiles().updateSelf(bio, null, this.whileOpen(result -> {
      this.finish(result, refused ? "profiles.ui.bioRefused" : "profiles.ui.bioSaved");
      this.statusBad |= refused;
    }));
  }

  private void saveFavorite() {
    String typed = PlayerNames.lookupName(this.edit.favoriteDraft);
    this.edit.stopEditing();
    this.addon.profiles().updateSelf(null, typed.isEmpty() ? PlayerNames.NOBODY : typed, this.whileOpen(result -> {
      if (result.ok && result.profile != null && result.profile.favorite != null) {
        this.profile.favorite = result.profile.favorite;
      }
      this.finish(result, "profiles.ui.saved");
    }));
  }

  /** Puts on something you own, or buys it. Tells how many coins are missing if the price is too high. */
  private void choose(Catalog shop, ShopItem item) {
    int missing = item.price() - this.viewerCoins();
    if (shop.owns(this.ownWardrobe().owned(shop), item.id())) {
      this.addon.profiles().equip(shop, item.id(), this.dressed(shop, item, "Equipped"));
    } else if (missing > 0) {
      this.showError("profiles.error.missing_coins", missing);
    } else if (Shop.asksFirst(item)) {
      this.edit.asking = item;
    } else {
      this.buy(shop, item);
    }
  }

  private void buy(Catalog shop, ShopItem item) {
    this.addon.profiles().buy(shop, item.id(), this.dressed(shop, item, "Bought"));
  }

  /** Shows the new thing on the card as soon as the player wears it. */
  private Consumer<ActionResult> dressed(Catalog shop, ShopItem item, String outcome) {
    String kind = shop == Catalog.FRAMES ? "frame" : "decoration";
    return this.whileOpen(result -> {
      if (result.ok) {
        this.sounds.dressed(outcome.equals("Bought"));
        this.edit.takeOff(shop);
        this.profile.equip(shop, item.id());
      }
      this.finish(result, "profiles.ui." + kind + outcome);
    });
  }

  /** Shows the outcome and loads the changed profile. */
  private void finish(ActionResult result, String successKey, Object... arguments) {
    if (result.ok) {
      this.showStatus(successKey, arguments);
    } else {
      this.show(this.errorText(result), true);
    }
    this.localRevision++;
    if (this.addon.profiles().online()) {
      this.refreshLive();
    } else {
      this.showLocalProfile();
    }
  }

  private void showStatus(String key, Object... arguments) {
    this.show(this.addon.texts().get(key, arguments), false);
  }

  /** Tells in red what did not work. */
  private void showError(String key, Object... arguments) {
    this.show(this.addon.texts().get(key, arguments), true);
  }

  private void show(String message, boolean bad) {
    this.status = message;
    this.statusBad = bad;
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
    this.loadedAt = System.currentTimeMillis();
    int revision = this.localRevision;
    this.addon.profiles().refreshLive(this.targetId, this.whileOpen(loaded -> {
      // A newer action already asked for fresher data.
      if (revision == this.localRevision) {
        this.adopt(loaded);
        this.introReady();
      }
    }), this.whileOpen(error -> this.showError(error.equals("offline") ? "profiles.error.offline" : "profiles.ui.loadError")));
  }

  private void adopt(Profile loaded) {
    if (loaded == null) {
      return;
    }
    this.profile = loaded;
    // An older server knows nothing about the festivals and everything else in there.
    loaded.extras = Extras.clean(loaded.extras);
    this.comments = loaded.comments == null ? List.of() : this.edit.order.apply(loaded.comments);
    for (Catalog shop : Catalog.values()) {
      this.shops.put(shop, shop.forSale(this.ownWardrobe().owned(shop), LocalDate.now(), this.addon.profiles().economy().seasons));
    }
    // Your own list keeps its order, so nothing jumps away below the mouse.
    this.scene.presents = Present.offered(this.isOwnProfile() ? List.of() : loaded.wishes, loaded, LocalDate.now(), this.addon.profiles().economy().seasons);
    this.scene.waiting = this.waiting();
    this.finishTutorial();
    this.celebrate();
    if (this.edit.window == null && this.isOwnProfile() && !loaded.gifts.isEmpty()) {
      this.edit.window = ProfileEditState.Window.UNPACK;
      this.sounds.dressed(true);
    }
    if (!this.isOwnProfile() && Presence.of(loaded.status) == Presence.OFFLINE) {
      // LabyMod knows more about friends than the profile does.
      loaded.status = FriendList.presenceOf(ProfileModels.parseUuid(loaded.uuid)).key();
    }
    this.refreshDrafts();
    this.showPage(this.edit.page());
  }

  private void refreshDrafts() {
    this.edit.refresh(this.bio(), this.favoriteName());
    if (this.edit.focused != ProfileEditState.Focus.STATUS) {
      this.edit.statusDraft = this.profile.statusText;
    }
  }

  /** The text of the player, which is empty while the bio is locked. */
  private String bio() {
    return this.bioLocked() || BioSanitizer.isPlaceholder(this.profile.bio) ? "" : this.profile.bio;
  }

  private boolean bioLocked() {
    return BioSanitizer.LOCKED.equals(this.profile.bio);
  }

  private String shownBio() {
    return this.bioLocked() ? this.addon.texts().get("profiles.ui.bioLocked") : this.bio();
  }

  private int bioLimit() {
    return BioLayout.limit(this.addon.profiles().economy().bioMaxLength);
  }

  /** Number of lines of the text that the bio box shows right now. */
  private int bioLines() {
    if (!this.surface.ready()) {
      return 1;
    }
    return this.view.bioLines(this.painter, this.edit.editingBio ? this.edit.bioDraft : this.shownBio()).size();
  }

  private int viewerCoins() {
    if (this.profile.viewer != null) {
      return this.profile.viewer.coins;
    }
    return this.profile.coins == null ? 0 : this.profile.coins;
  }

  /** What the player at this computer owns. */
  private Wardrobe ownWardrobe() {
    return this.profile.viewer == null ? this.profile : this.profile.viewer;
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
    this.addon.profiles().rememberUsername(this.profile.uuid, found);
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
    return isSelf(this.profile.uuid, this.profile.username) || this.targetId.isEmpty() || isSelf(this.targetId, this.targetId);
  }

  private boolean isMine(Comment comment) {
    // Old comments without a UUID are matched by name.
    boolean noUuid = comment.authorUuid == null || comment.authorUuid.isEmpty();
    return isSelf(comment.authorUuid, noUuid ? comment.authorName : null);
  }

  /** You can delete and pin every comment on your own profile, and delete and change your own one on others. */
  private boolean canManage(Comment comment) {
    return this.isOwnProfile() || isSelf(comment.authorUuid, null);
  }

  private static boolean isSelf(String uuid, String name) {
    UUID self = SessionIdentity.uuid();
    return self != null && self.toString().equalsIgnoreCase(uuid) || SessionIdentity.name().equalsIgnoreCase(name);
  }

  // --- pages ---

  /** What the pages need from this screen. */
  private final class Host implements PageHost {

    @Override
    public String text(String key, Object... arguments) {
      return ProfileActivity.this.addon.texts().get(key, arguments);
    }

    @Override
    public Profile profile() {
      return ProfileActivity.this.profile;
    }

    @Override
    public boolean own() {
      return ProfileActivity.this.isOwnProfile();
    }

    @Override
    public String name() {
      return ProfileActivity.this.shownUsername();
    }

    @Override
    public int coins() {
      return ProfileActivity.this.viewerCoins();
    }

    @Override
    public LocalDate day() {
      return LocalDate.now(DAYS);
    }

    @Override
    public boolean moving() {
      return ProfileActivity.this.addon.configuration().animations().get();
    }

    @Override
    public String recall(String key) {
      for (String pair : ProfileActivity.this.addon.configuration().memory().get().split(";")) {
        if (pair.startsWith(key + "=")) {
          return pair.substring(key.length() + 1);
        }
      }
      return "";
    }

    @Override
    public void remember(String key, String value) {
      StringBuilder kept = new StringBuilder(key + "=" + value);
      for (String pair : ProfileActivity.this.addon.configuration().memory().get().split(";")) {
        if (!pair.isEmpty() && !pair.startsWith(key + "=")) {
          kept.append(";").append(pair);
        }
      }
      ProfileActivity.this.addon.configuration().memory().set(kept.toString());
      ProfileActivity.this.addon.saveConfiguration();
    }

    @Override
    public void act(String action, String value, Consumer<ActionResult> done) {
      ProfileActivity.this.addon.profiles().extra(action, value, ProfileActivity.this.whileOpen(result -> this.took(result, done)));
    }

    @Override
    public void visit(boolean water, Consumer<ActionResult> done) {
      Consumer<ActionResult> then = ProfileActivity.this.whileOpen(result -> this.took(result, done));
      if (water) {
        ProfileActivity.this.addon.profiles().water(ProfileActivity.this.profile.uuid, then);
      } else {
        ProfileActivity.this.addon.profiles().stroke(ProfileActivity.this.profile.uuid, then);
      }
    }

    /** The page shows the new values at once, and the rest of the profile follows. */
    private void took(ActionResult result, Consumer<ActionResult> done) {
      ProfileActivity self = ProfileActivity.this;
      if (result.ok) {
        self.localRevision++;
        if (result.extras != null && self.isOwnProfile()) {
          self.profile.extras = result.extras;
        }
        if (result.coins != null) {
          self.profile.coins = self.isOwnProfile() ? result.coins : self.profile.coins;
          if (self.profile.viewer != null) {
            self.profile.viewer.coins = result.coins;
          }
        }
      }
      done.accept(result);
      if (self.addon.profiles().online()) {
        self.refreshLive();
      } else {
        self.showLocalProfile();
      }
    }

    @Override
    public void open(CardPage next) {
      ProfileActivity self = ProfileActivity.this;
      self.saveTyped();
      self.edit.stopEditing();
      if (self.page != null && next != null) {
        self.before.push(self.page);
      }
      if (next == null) {
        self.before.clear();
      }
      self.page = next;
    }

    @Override
    public void back() {
      ProfileActivity self = ProfileActivity.this;
      self.page = self.before.poll();
      self.scene.waiting = self.waiting();
    }

    @Override
    public void close() {
      ProfileOpener.close();
    }

    @Override
    public void play(Sound sound) {
      ProfileActivity.this.sounds.page(sound);
    }

    @Override
    public String problem(ActionResult result) {
      return ProfileActivity.this.errorText(result);
    }

    @Override
    public void say(String message, boolean bad) {
      ProfileActivity.this.show(message, bad);
    }
  }

  // --- layout ---

  /** The open shop, or null while the comments are open. The shops only exist on your own profile. */
  private Catalog openShop() {
    return this.isOwnProfile() ? this.edit.tab.shop() : null;
  }

  /** Number of pages in the open tab. */
  private int pages() {
    Catalog shop = this.openShop();
    if (shop == null) {
      return GuiSlots.pages(this.comments.size(), GuiSlots.commentsPerPage(this.isOwnProfile()));
    }
    return GuiSlots.pages(this.shops.get(shop).size(), GuiSlots.itemsPerPage(shop));
  }

  private void showPage(int page) {
    this.edit.showPage(page, this.pages());
  }

  private void updateLayout() {
    float width = this.screenWidth();
    float height = this.screenHeight();
    float gui = this.guiScale();
    CardSize size = this.addon.configuration().cardSize().get();
    if (this.painter != null && width == this.layoutWidth && height == this.layoutHeight && gui == this.layoutScale && size == this.layoutSize) {
      return;
    }
    this.layoutWidth = width;
    this.layoutHeight = height;
    this.layoutScale = gui;
    this.layoutSize = size;
    this.scale = Painter.fitScale(width, height, gui, size);
    this.originX = Math.round((width - GuiSlots.CANVAS_W * this.scale) / 2.0F);
    this.originY = Math.round((height - GuiSlots.CANVAS_H * this.scale) / 2.0F);
    this.painter = new Painter(this.surface, this.originX, this.originY, this.scale, gui);
  }

  private void moveMouse(float screenX, float screenY) {
    float x = (screenX - this.originX) / this.scale;
    float y = (screenY - this.originY) / this.scale;
    if (x != this.mouseX || y != this.mouseY) {
      this.movedAt = System.currentTimeMillis();
    }
    this.mouseX = x;
    this.mouseY = y;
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
