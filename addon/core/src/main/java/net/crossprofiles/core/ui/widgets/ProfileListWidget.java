package net.crossprofiles.core.ui.widgets;

import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;

/**
 * Clips comment and frame rows to the recessed list panel. Row positions are
 * assigned in Java, so this list does not depend on LSS layout.
 */
@AutoWidget
public class ProfileListWidget extends SimpleWidget {

  @Override
  public void render(ScreenContext context) {
    if (!this.isVisible()) {
      return;
    }
    Bounds bounds = this.bounds();
    context.canvas().scissor().push(bounds);
    try {
      super.render(context);
    } finally {
      context.canvas().scissor().pop();
    }
  }
}
