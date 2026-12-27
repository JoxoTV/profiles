package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;
import java.util.Map;

/** Every picture for the pages that open instead of the card. */
final class PageArt {

  private PageArt() {
  }

  static Map<String, BufferedImage> all() {
    Map<String, BufferedImage> all = new LinkedHashMap<>();
    new ChristmasScene(all).draw();
    ChristmasDoors.draw(all);
    return all;
  }
}
