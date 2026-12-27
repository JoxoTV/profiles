package net.crossprofiles.art;

import java.util.ArrayList;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates every texture of the profile screen and the pictures in the README.
 * Arguments: folder of the textures, folder of the README pictures.
 */
public final class ArtGenerator {

  private ArtGenerator() {
  }

  public static void main(String[] args) throws IOException {
    Path textures = Files.createDirectories(Path.of(args[0]));
    Path readme = Path.of(args[1]);
    Path badges = Files.createDirectories(readme.resolve("badges"));
    Path moving = Files.createDirectories(readme.resolve("decorations"));
    Path faces = Files.createDirectories(readme.resolve("emojis"));
    Path ranks = Files.createDirectories(readme.resolve("ranks"));
    Map<String, BufferedImage> scenes = CardScenes.all();
    for (Map.Entry<String, BufferedImage> scene : scenes.entrySet()) {
      PictureFiles.png(textures.resolve("scene_" + scene.getKey().replace('-', '_') + ".png"), scene.getValue());
    }
    for (Theme theme : Theme.all()) {
      BufferedImage visitor = Frames.draw(theme, false);
      PictureFiles.png(textures.resolve("frame_" + theme.id + ".png"), visitor);
      PictureFiles.png(textures.resolve("thumb_" + theme.id + ".png"), Thumbnail.of(Frames.withScene(visitor, theme.id, scenes)));
      PictureFiles.png(textures.resolve("frame_" + theme.id + "_own.png"), Frames.draw(theme, true));
    }
    save(textures, "", Icons.all());
    save(textures, "", Signs.all());
    save(textures, "badge_", Awards.all());
    for (Map.Entry<String, BufferedImage> picture : PageArt.all().entrySet()) {
      PictureFiles.png(textures.resolve(picture.getKey() + ".png"), picture.getValue());
    }
    Map<String, BufferedImage> pets = new LinkedHashMap<>();
    StringBuilder places = new StringBuilder();
    PetArt.draw(pets, places);
    for (Map.Entry<String, BufferedImage> picture : pets.entrySet()) {
      PictureFiles.png(textures.resolve(picture.getKey() + ".png"), picture.getValue());
    }
    Files.writeString(textures.resolve("../../pets.txt"), places);
    NewsArt.draw(textures);
    Map<String, List<EmojiCanvas>> emojis = Emojis.all();
    for (Map.Entry<String, List<EmojiCanvas>> emoji : emojis.entrySet()) {
      PictureFiles.png(textures.resolve("emoji_" + emoji.getKey() + ".png"), Emojis.sheet(emoji.getValue()));
    }
    Map<String, Canvas> signs = RankSigns.all();
    save(textures, "rank_", signs);
    Map<String, Decoration> decorations = Decoration.all();
    for (Map.Entry<String, Decoration> entry : decorations.entrySet()) {
      PictureFiles.png(textures.resolve("deco_" + entry.getKey() + ".png"), entry.getValue().sheet());
      PictureFiles.png(textures.resolve("still_" + entry.getKey() + ".png"), entry.getValue().still());
      PictureFiles.png(moving.resolve(entry.getKey() + ".png"), ReadmePictures.decoration(entry.getValue()));
    }
    for (Map.Entry<String, Canvas> badge : Awards.all().entrySet()) {
      PictureFiles.png(badges.resolve(badge.getKey() + ".png"), ReadmePictures.scaled(badge.getValue().image(), 4));
    }
    for (Map.Entry<String, List<EmojiCanvas>> emoji : emojis.entrySet()) {
      List<BufferedImage> pictures = new ArrayList<>();
      for (EmojiCanvas picture : emoji.getValue()) {
        pictures.add(ReadmePictures.scaled(picture.image(), 4));
      }
      PictureFiles.gif(faces.resolve(emoji.getKey() + ".gif"), pictures, 12);
    }
    for (Map.Entry<String, Canvas> sign : signs.entrySet()) {
      PictureFiles.png(ranks.resolve(sign.getKey() + ".png"), ReadmePictures.rank(sign.getValue()));
    }
    PictureFiles.gif(moving.resolve("all.gif"), ReadmePictures.decorations(decorations), 14);
  }

  private static void save(Path folder, String prefix, Map<String, Canvas> pictures) throws IOException {
    for (Map.Entry<String, Canvas> entry : pictures.entrySet()) {
      PictureFiles.png(folder.resolve(prefix + entry.getKey() + ".png"), entry.getValue().image());
    }
  }
}
