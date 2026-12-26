package net.crossprofiles.core.ui;

import net.crossprofiles.core.CrossProfilesAddon;
import net.crossprofiles.core.shared.Moderation.Page;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.activity.types.SimpleActivity;
import net.labymod.api.client.gui.screen.key.InputType;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.key.MouseButton;

/** Shows the {@link ModScreen} in the game and passes on the mouse and the keyboard. */
@AutoActivity
public class ModActivity extends SimpleActivity {

  /** The same character arrives on two ways. The second one within this time is ignored. */
  private static final long REPEAT_MS = 15L;
  private static final PlayerLookup LOOKUP = new PlayerLookup(new LabyNetSource());

  private final PlayerHeads heads = new PlayerHeads(LOOKUP);
  private final LabySurface surface = new LabySurface(this.heads);
  private final ProfileSounds sounds;
  private final ModScreen screen;
  private float width;
  private float height;
  private float gui;
  private float originX;
  private float originY;
  private float scale = 1.0F;
  private float mouseX = -1.0F;
  private float mouseY = -1.0F;
  private char lastTyped;
  private long lastTypedAt;

  public ModActivity(CrossProfilesAddon addon, Page first) {
    this.sounds = new ProfileSounds(addon);
    this.screen = new ModScreen(addon.profiles().moderation(), addon.texts(), ProfileOpener::close, BioLayout.limit(addon.profiles().economy().bioMaxLength), first);
  }

  /** The server has checked that the player may see this. */
  public static void open(CrossProfilesAddon addon, Page first) {
    Laby.labyAPI().minecraft().executeNextTick(() -> Laby.labyAPI().minecraft().minecraftWindow().displayScreen(new ModActivity(addon, first)));
  }

  /** The open screen, or null. */
  public static ModActivity openScreen() {
    return (ModActivity) Laby.references().activityController().findOpenActivity(ModActivity.class::isInstance);
  }

  private void updateLayout() {
    float newWidth = this.bounds().getWidth() > 1.0F ? this.bounds().getWidth() : Laby.labyAPI().minecraft().minecraftWindow().getScaledWidth();
    float newHeight = this.bounds().getHeight() > 1.0F ? this.bounds().getHeight() : Laby.labyAPI().minecraft().minecraftWindow().getScaledHeight();
    float newGui = Math.max(1.0F, Laby.labyAPI().minecraft().minecraftWindow().getScale());
    if (newWidth == this.width && newHeight == this.height && newGui == this.gui) {
      return;
    }
    this.width = newWidth;
    this.height = newHeight;
    this.gui = newGui;
    this.scale = Painter.fitScale(newWidth, newHeight, newGui);
    this.originX = Math.round((newWidth - ModScreen.WIDTH * this.scale) / 2.0F * newGui) / newGui;
    this.originY = Math.round((newHeight - ModScreen.HEIGHT * this.scale) / 2.0F * newGui) / newGui;
    this.screen.layout(new Painter(this.surface, this.originX, this.originY, this.scale, newGui));
  }

  @Override
  public void render(ScreenContext context) {
    this.updateLayout();
    this.surface.begin(context);
    if (context.mouse() != null) {
      this.moveMouse(context.mouse().getX(), context.mouse().getY());
    }
    if (this.document() != null && this.document().isFocused()) {
      this.document().setFocused(false);
    }
    context.canvas().submitAbsoluteRect(0.0F, 0.0F, this.width, this.height, 0x99000000);
    super.render(context);
    this.surface.drawWithPixelFont(() -> this.screen.draw(System.currentTimeMillis(), this.mouseX, this.mouseY));
  }

  private void moveMouse(float x, float y) {
    this.mouseX = (x - this.originX) / this.scale;
    this.mouseY = (y - this.originY) / this.scale;
  }

  @Override
  public void onCloseScreen() {
    this.heads.clear();
    super.onCloseScreen();
  }

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button == null || !button.isLeft() || mouse == null) {
      return super.mouseClicked(mouse, button);
    }
    this.moveMouse(mouse.getX(), mouse.getY());
    if (this.screen.click(this.mouseX, this.mouseY)) {
      this.sounds.click();
    }
    return true;
  }

  @Override
  public boolean mouseScrolled(MutableMouse mouse, double delta) {
    if (delta != 0.0D) {
      this.screen.scroll(delta > 0.0D ? -1 : 1);
    }
    return true;
  }

  @Override
  public boolean shouldDocumentHandleKey(Key key, InputType type) {
    return !this.screen.typing() && super.shouldDocumentHandleKey(key, type);
  }

  @Override
  public boolean keyPressed(Key key, InputType type) {
    if (key == Key.ESCAPE) {
      if (!this.screen.back()) {
        ProfileOpener.close();
      }
      return true;
    }
    if (!this.screen.typing()) {
      return super.keyPressed(key, type);
    }
    if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
      this.screen.enter();
    } else if (key == Key.BACK || key == Key.DELETE) {
      this.screen.backspace();
    }
    return true;
  }

  @Override
  public boolean charTyped(Key key, char character) {
    if (!this.screen.typing()) {
      return super.charTyped(key, character);
    }
    this.type(character);
    return true;
  }

  public void type(char character) {
    long now = System.currentTimeMillis();
    if (!this.screen.typing() || character == this.lastTyped && now - this.lastTypedAt < REPEAT_MS) {
      return;
    }
    this.lastTyped = character;
    this.lastTypedAt = now;
    this.screen.type(character);
  }
}
