package net.crossprofiles.core.ui.widgets;

import java.util.UUID;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.util.bounds.ModifyReason;
import net.labymod.api.util.bounds.Rectangle;

/**
 * Isolated portrait slot for a framed Minecraft player head.
 * The head is drawn only with an explicit size and clipped to that slot.
 * There is no IconWidget child, so hover cannot expand or shift the skin.
 */
@AutoWidget
public class PortraitWidget extends SimpleWidget {

  private static final ModifyReason BOUNDS = ModifyReason.of(PortraitWidget.class, "portrait-bounds");
  private static final float MAX_HEAD = 64.0F;

  private Icon portrait;
  private float expectedX;
  private float expectedY;
  private float expectedW;
  private float expectedH;
  private boolean hasExpectedBounds;

  public PortraitWidget(Icon portrait) {
    this.portrait = portrait;
    this.lockIcon(portrait);
  }

  public static PortraitWidget head(UUID uuid, String username) {
    if (uuid != null) {
      return new PortraitWidget(Icon.head(uuid));
    }
    return new PortraitWidget(username == null || username.isEmpty() ? null : Icon.head(username));
  }

  public void portrait(Icon portrait) {
    this.portrait = portrait;
    this.lockIcon(portrait);
  }

  public Icon portrait() {
    return this.portrait;
  }

  public void expectBounds(float x, float y, float width, float height) {
    this.expectedX = x;
    this.expectedY = y;
    this.expectedW = Math.max(1.0F, Math.min(MAX_HEAD, width));
    this.expectedH = Math.max(1.0F, Math.min(MAX_HEAD, height));
    this.hasExpectedBounds = true;
    this.applyExpectedBounds();
  }

  @Override
  public void render(ScreenContext context) {
    this.renderWidget(context);
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (!this.isVisible() || this.portrait == null || !this.hasExpectedBounds) {
      return;
    }
    this.applyExpectedBounds();
    float x = this.expectedX;
    float y = this.expectedY;
    float width = this.expectedW;
    float height = this.expectedH;
    if (width <= 1.0F || height <= 1.0F || width > MAX_HEAD || height > MAX_HEAD) {
      return;
    }
    Rectangle clip = this.bounds();
    context.canvas().scissor().push(x, y, width, height);
    this.portrait.render(context.stack(), x, y, width, height, false, -1, clip);
    context.canvas().scissor().pop();
  }

  private void applyExpectedBounds() {
    if (!this.hasExpectedBounds) {
      return;
    }
    this.bounds().setOuterPosition(this.expectedX, this.expectedY, BOUNDS);
    this.bounds().setOuterSize(this.expectedW, this.expectedH, BOUNDS);
  }

  private void lockIcon(Icon icon) {
    if (icon == null) {
      return;
    }
    icon.setHoverOffset(0, 0);
  }
}
