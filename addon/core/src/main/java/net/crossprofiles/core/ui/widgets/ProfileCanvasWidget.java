package net.crossprofiles.core.ui.widgets;

import java.util.ArrayList;
import java.util.List;
import net.crossprofiles.core.ui.GuiDraw;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.GuiTextures;
import net.crossprofiles.core.ui.RankCatalog;
import net.labymod.api.client.gui.lss.property.annotation.AutoWidget;
import net.labymod.api.client.gui.screen.ScreenContext;
import net.labymod.api.client.gui.screen.widget.SimpleWidget;
import net.labymod.api.client.gui.screen.widget.attributes.bounds.Bounds;

/**
 * Draws the equipped frame artwork and the labels that sit inside its painted slots.
 * Interactive widgets are positioned separately in Java.
 */
@AutoWidget
public class ProfileCanvasWidget extends SimpleWidget {

  private String frameId = "default_gray";
  private float scale = 1.0F;
  private String title = "";
  private String coins = "";
  private String streak = "";
  private String rep = "";
  private String rank = "Mitglied";
  private String bio = "";
  private String favoriteTitle = "";
  private String favoriteName = "";
  private String emptyComments = "";
  private boolean showBio = true;
  private boolean bioEmpty;
  private boolean showFavorite = true;
  private boolean showEmptyComments;
  private boolean showFrames;

  public void frameId(String frameId) {
    this.frameId = frameId == null ? "default_gray" : frameId;
  }

  public void scale(float scale) {
    this.scale = scale <= 0.0F ? 1.0F : scale;
  }

  public void labels(String title, String coins, String streak, String rep, String rank) {
    this.title = title == null ? "" : title;
    this.coins = coins == null ? "" : coins;
    this.streak = streak == null ? "" : streak;
    this.rep = rep == null ? "" : rep;
    this.rank = rank == null || rank.isEmpty() ? "Mitglied" : rank;
  }

  public void bio(String bio, boolean showBio, boolean bioEmpty) {
    this.bio = bio == null ? "" : bio;
    this.showBio = showBio;
    this.bioEmpty = bioEmpty;
  }

  public void favorite(String title, String name, boolean showFavorite) {
    this.favoriteTitle = title == null ? "" : title;
    this.favoriteName = name == null ? "" : name;
    this.showFavorite = showFavorite;
  }

  public void emptyComments(String text, boolean show) {
    this.emptyComments = text == null ? "" : text;
    this.showEmptyComments = show;
  }

  public void framesMode(boolean showFrames) {
    this.showFrames = showFrames;
  }

  @Override
  public void renderWidget(ScreenContext context) {
    if (!this.isVisible()) {
      return;
    }
    Bounds bounds = this.bounds();
    GuiDraw.pixelIcon(
        context,
        GuiTextures.icon(GuiTextures.frameFile(this.frameId)),
        bounds.getX(),
        bounds.getY(),
        bounds.getWidth(),
        bounds.getHeight()
    );
    this.drawCentered(context, this.title, GuiSlots.HEADER, 0xFFFFFFFF, 1.0F);
    this.drawIconGroup(context, "icon_coins.png", 14.0F, 15.0F, this.coins, GuiSlots.COIN, 0xFFFFD660, 1.0F);
    this.drawIconGroup(context, "icon_streak.png", 13.0F, 15.0F, this.streak, GuiSlots.FLAME, 0xFFFFD660, 0.9F);
    this.drawCentered(context, this.rep, GuiSlots.REP, 0xFF96DCE6, 1.0F);
    this.drawRank(context);
    if (this.showBio) {
      this.drawBio(context);
    }
    if (this.showFavorite) {
      this.drawFavorite(context);
    }
    if (this.showEmptyComments && !this.showFrames) {
      this.drawCentered(context, this.emptyComments, GuiSlots.LIST, 0xFFD2D2D2, 0.9F);
    }
    super.renderWidget(context);
  }

  private void drawRank(ScreenContext context) {
    this.drawIconGroup(
        context,
        RankCatalog.crestFile(this.rank),
        15.0F,
        17.0F,
        this.rank,
        GuiSlots.RANK,
        0xFFFFFFFF,
        0.85F
    );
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
        5.0F * this.scale
    );
  }

  private void drawBio(ScreenContext context) {
    if (this.bio.isEmpty()) {
      return;
    }
    float textX = 132.0F;
    float textY = 103.0F;
    float textW = 136.0F;
    float textScale = 0.85F;
    float maxWidth = textW * this.scale;
    float lineHeight = GuiDraw.lineHeight(context) * textScale * this.scale;
    float top = this.screenY(textY);
    float bottom = this.screenY(GuiSlots.BIO_EDIT[1] - 2.0F);
    int maxLines = Math.max(1, (int) ((bottom - top) / lineHeight));
    List<String> lines = this.wrap(context, this.bio, maxWidth / Math.max(0.01F, textScale * this.scale), textScale);
    int color = this.bioEmpty ? 0xFFA8ADB8 : 0xFFFFFFFF;
    context.canvas().scissor().push(
        this.screenX(textX),
        this.screenY(textY),
        textW * this.scale,
        (GuiSlots.BIO_EDIT[1] - textY - 2.0F) * this.scale
    );
    int drawn = 0;
    for (String line : lines) {
      if (drawn >= maxLines) {
        break;
      }
      context.canvas().submitText(
          line,
          this.screenX(textX),
          top + drawn * lineHeight,
          color,
          textScale * this.scale,
          net.labymod.api.client.gfx.pipeline.renderer.text.FontFlags.SHADOW
      );
      drawn++;
    }
    context.canvas().scissor().pop();
  }

  private void drawFavorite(ScreenContext context) {
    float[] slot = GuiSlots.FAVORITE;
    this.drawCentered(
        context,
        this.favoriteTitle,
        new float[] {slot[0] + 6.0F, slot[1] + 9.0F, slot[2] - 12.0F, 9.0F},
        0xFFC8CDD6,
        0.7F
    );
    this.drawCentered(
        context,
        this.favoriteName,
        new float[] {slot[0] + 6.0F, slot[1] + 36.0F, slot[2] - 12.0F, 8.0F},
        0xFFD2D2D2,
        0.75F
    );
  }

  private List<String> wrap(ScreenContext context, String text, float maxWidth, float textScale) {
    List<String> lines = new ArrayList<>();
    String[] words = text.split(" ");
    String current = "";
    for (String word : words) {
      String trial = current.isEmpty() ? word : current + " " + word;
      float width = context.canvas().getTextWidth(trial) * textScale;
      if (width <= maxWidth || current.isEmpty()) {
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

  private void drawCentered(ScreenContext context, String text, float[] slot, int color, float textScale) {
    GuiDraw.centered(
        context,
        text,
        this.screenX(slot[0]),
        this.screenY(slot[1]),
        slot[2] * this.scale,
        slot[3] * this.scale,
        color,
        textScale * this.scale
    );
  }

  private float screenX(float localX) {
    return this.bounds().getX() + localX * this.scale;
  }

  private float screenY(float localY) {
    return this.bounds().getY() + localY * this.scale;
  }
}
