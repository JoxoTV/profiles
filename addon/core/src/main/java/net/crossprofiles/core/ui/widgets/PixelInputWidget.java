package net.crossprofiles.core.ui.widgets;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.crossprofiles.core.ui.GuiDraw;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.mouse.MutableMouse;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.key.MouseButton;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;

/**
 * Borderless pixel-art text input. It draws only the typed text and caret inside
 * the painted slot, so the default LabyMod field frame never appears.
 */
@AutoWidget
public class PixelInputWidget extends SimpleWidget {

  private String text = "";
  private String placeholder = "";
  private int maxLength = 180;
  private boolean multiline;
  private boolean focused;
  private boolean drawText = true;
  private Consumer<String> listener;
  private Consumer<String> submitHandler;

  public PixelInputWidget() {
    this.backgroundColor().set(0x00000000);
    this.border.setWidth(0.0F);
    this.border.setColor(0x00000000);
  }

  public PixelInputWidget placeholder(String placeholder) {
    this.placeholder = placeholder == null ? "" : placeholder;
    return this;
  }

  public PixelInputWidget maximalLength(int maxLength) {
    this.maxLength = Math.max(1, maxLength);
    return this;
  }

  public PixelInputWidget multiline(boolean multiline) {
    this.multiline = multiline;
    return this;
  }

  public PixelInputWidget drawText(boolean drawText) {
    this.drawText = drawText;
    return this;
  }

  public PixelInputWidget updateListener(Consumer<String> listener) {
    this.listener = listener;
    return this;
  }

  public PixelInputWidget submitHandler(Consumer<String> submitHandler) {
    this.submitHandler = submitHandler;
    return this;
  }

  public PixelInputWidget setText(String text) {
    this.text = text == null ? "" : text;
    if (this.text.length() > this.maxLength) {
      this.text = this.text.substring(0, this.maxLength);
    }
    return this;
  }

  public String getText() {
    return this.text;
  }

  @Override
  public boolean isTextInputFocused() {
    return this.focused;
  }

  @Override
  public void setFocused(boolean focused) {
    this.focused = focused;
    super.setFocused(focused);
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (!this.isVisible()) {
      return;
    }
    Bounds bounds = this.bounds();
    float x = bounds.getX();
    float y = bounds.getY();
    float width = bounds.getWidth();
    float height = bounds.getHeight();
    if (width <= 2.0F || height <= 2.0F) {
      return;
    }
    context.canvas().scissor().push(x, y, width, height);
    String shown = this.text.isEmpty() && !this.focused ? this.placeholder : this.text;
    int color = this.text.isEmpty() && !this.focused ? 0xFF9A9A9A : 0xFFFFFFFF;
    if (!this.drawText) {
      if (this.focused && this.caretVisible()) {
        float caretX = x + 2.0F + context.canvas().getTextWidth(this.text);
        float line = GuiDraw.lineHeight(context);
        float caretY = y + (height - line) / 2.0F;
        GuiDraw.rect(context, caretX, caretY, 1.0F, line, 0xFFFFFFFF);
      }
      context.canvas().scissor().pop();
      return;
    }
    if (this.multiline) {
      this.drawMultiline(context, shown, color, x, y, width, height);
    } else {
      GuiDraw.left(context, shown, x + 2.0F, y, height, color, 1.0F);
      if (this.focused && this.caretVisible()) {
        float caretX = x + 2.0F + context.canvas().getTextWidth(this.text);
        float line = GuiDraw.lineHeight(context);
        float caretY = y + (height - line) / 2.0F;
        GuiDraw.rect(context, caretX, caretY, 1.0F, line, 0xFFFFFFFF);
      }
    }
    context.canvas().scissor().pop();
  }

  @Override
  public boolean mouseClicked(MutableMouse mouse, MouseButton button) {
    if (button != null && button.isLeft() && mouse.isInside(this.bounds())) {
      this.setFocused(true);
      return true;
    }
    if (this.focused) {
      this.setFocused(false);
    }
    return super.mouseClicked(mouse, button);
  }

  @Override
  public boolean keyPressed(Key key, net.labymod.api.client.gui.screen.key.InputType type) {
    if (!this.focused || key == null) {
      return super.keyPressed(key, type);
    }
    if (key == Key.ENTER || key == Key.NUMPAD_ENTER) {
      if (this.submitHandler != null) {
        this.submitHandler.accept(this.text);
      }
      return true;
    }
    if (key == Key.BACK) {
      if (!this.text.isEmpty()) {
        this.text = this.text.substring(0, this.text.length() - 1);
        this.notifyChange();
      }
      return true;
    }
    if (key == Key.ESCAPE) {
      this.setFocused(false);
      return true;
    }
    return true;
  }

  @Override
  public boolean charTyped(Key key, char character) {
    if (!this.focused) {
      return super.charTyped(key, character);
    }
    if (character < 32 || character == 127) {
      return true;
    }
    if (this.text.length() >= this.maxLength) {
      return true;
    }
    this.text = this.text + character;
    this.notifyChange();
    return true;
  }

  private void drawMultiline(ScreenContext context, String shown, int color, float x, float y, float width, float height) {
    float line = GuiDraw.lineHeight(context);
    List<String> lines = this.wrap(context, shown, width - 4.0F);
    float top = y + 2.0F;
    int maxLines = Math.max(1, (int) ((height - 4.0F) / line));
    int drawn = 0;
    for (String row : lines) {
      if (drawn >= maxLines) {
        break;
      }
      context.canvas().submitText(row, x + 2.0F, top + drawn * line, color, 1.0F, net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags.SHADOW);
      drawn++;
    }
    if (this.focused && this.caretVisible() && drawn > 0) {
      String last = lines.get(Math.min(drawn, lines.size()) - 1);
      float caretX = x + 2.0F + context.canvas().getTextWidth(last);
      float caretY = top + (drawn - 1) * line;
      GuiDraw.rect(context, caretX, caretY, 1.0F, line, 0xFFFFFFFF);
    }
  }

  private List<String> wrap(ScreenContext context, String text, float maxWidth) {
    List<String> lines = new ArrayList<>();
    if (text == null || text.isEmpty()) {
      lines.add("");
      return lines;
    }
    String[] words = text.split(" ");
    String current = "";
    for (String word : words) {
      String trial = current.isEmpty() ? word : current + " " + word;
      if (context.canvas().getTextWidth(trial) <= maxWidth || current.isEmpty()) {
        current = trial;
      } else {
        lines.add(current);
        current = word;
      }
    }
    if (!current.isEmpty()) {
      lines.add(current);
    }
    return lines;
  }

  private boolean caretVisible() {
    return (System.currentTimeMillis() / 500L) % 2L == 0L;
  }

  private void notifyChange() {
    if (this.listener != null) {
      this.listener.accept(this.text);
    }
  }
}
