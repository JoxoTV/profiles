package net.crossprofiles.core.ui;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.crossprofiles.core.CrossProfilesAddon;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.misc.WriteScreenshotEvent;

/**
 * Cuts the profile card out of the next screenshot, so the player gets a picture of the card and nothing else.
 * Minecraft itself saves the file in its folder for screenshots.
 */
public final class ProfilePicture {

  private static final long WAIT_MS = 5_000L;

  /** Part of the screen from zero to one. */
  private record Area(float x, float y, float width, float height, long until) {
  }

  private static volatile Area area;

  private final CrossProfilesAddon addon;

  public ProfilePicture(CrossProfilesAddon addon) {
    this.addon = addon;
  }

  static void next(float x, float y, float width, float height) {
    area = new Area(x, y, width, height, System.currentTimeMillis() + WAIT_MS);
  }

  @Subscribe
  public void onWriteScreenshot(WriteScreenshotEvent event) {
    Area wanted = area;
    if (wanted == null || event.getPhase() != Phase.PRE) {
      return;
    }
    area = null;
    if (System.currentTimeMillis() > wanted.until) {
      return;
    }
    try {
      BufferedImage screen = ImageIO.read(new ByteArrayInputStream(event.getImage()));
      if (screen == null) {
        return;
      }
      int left = Math.max(0, Math.round(wanted.x * screen.getWidth()));
      int top = Math.max(0, Math.round(wanted.y * screen.getHeight()));
      int width = Math.min(screen.getWidth() - left, Math.round(wanted.width * screen.getWidth()));
      int height = Math.min(screen.getHeight() - top, Math.round(wanted.height * screen.getHeight()));
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      if (ImageIO.write(screen.getSubimage(left, top, width, height), "png", bytes)) {
        event.setImage(bytes.toByteArray());
      }
    } catch (IOException exception) {
      // The player still gets the picture of the whole screen.
      this.addon.logger().warn("Could not cut out the profile: {}", exception.getMessage());
    }
  }
}
