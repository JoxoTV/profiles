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
    new NewYearScene(all).draw();
    new EasterScene(all).draw();
    EasterEggs.draw(all);
    new PetScene(all).draw();
    new MenuScene(all).draw();
    GardenScene.draw(all);
    GardenPlants.draw(all);
    GardenTrees.draw(all);
    GardenTools.draw(all);
    FarmArt.draw(all);
    BookArt.draw(all);
    new MuseumScene(all).draw();
    MuseumScene.things(all);
    PageFrames.draw(all);
    all.put("page_balloons", MenuBalloons.sheet());
    PageParts.draw(all);
    PageAnimals.draw(all);
    return all;
  }
}
