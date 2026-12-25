package net.crossprofiles.art;

import java.util.ArrayList;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
    Path readme = Files.createDirectories(Path.of(args[1]));
    for (Theme theme : Theme.all()) {
      BufferedImage visitor = Frames.draw(theme, false);
      PictureFiles.png(textures.resolve("frame_" + theme.id + ".png"), visitor);
      PictureFiles.png(textures.resolve("thumb_" + theme.id + ".png"), Thumbnail.of(visitor));
      PictureFiles.png(textures.resolve("frame_" + theme.id + "_own.png"), Frames.draw(theme, true));
    }
    save(textures, "", Icons.all());
    save(textures, "badge_", Awards.all());
    Map<String, List<EmojiCanvas>> emojis = Emojis.all();
    for (Map.Entry<String, List<EmojiCanvas>> emoji : emojis.entrySet()) {
      PictureFiles.png(textures.resolve("emoji_" + emoji.getKey() + ".png"), Emojis.sheet(emoji.getValue()));
    }
    Map<String, Canvas> signs = RankSigns.all();
    save(textures, "rank_", signs);
    Map<String, Decoration> decorations = Decoration.all();
    for (Map.Entry<String, Decoration> entry : decorations.entrySet()) {
      PictureFiles.png(textures.resolve("deco_" + entry.getKey() + ".png"), entry.getValue().sheet());
      PictureFiles.png(readme.resolve("decoration-" + entry.getKey() + ".png"), ReadmePictures.decoration(entry.getValue()));
    }
    for (Map.Entry<String, Canvas> badge : Awards.all().entrySet()) {
      PictureFiles.png(readme.resolve("badge-" + badge.getKey() + ".png"), ReadmePictures.scaled(badge.getValue().image(), 4));
    }
    for (Map.Entry<String, List<EmojiCanvas>> emoji : emojis.entrySet()) {
      List<BufferedImage> pictures = new ArrayList<>();
      for (EmojiCanvas picture : emoji.getValue()) {
        pictures.add(ReadmePictures.scaled(picture.image(), 4));
      }
      PictureFiles.gif(readme.resolve("emoji-" + emoji.getKey() + ".gif"), pictures, 12);
    }
    for (Map.Entry<String, Canvas> sign : signs.entrySet()) {
      PictureFiles.png(readme.resolve("rank-" + sign.getKey() + ".png"), ReadmePictures.ranks(List.of(sign.getValue())));
    }
    for (Map.Entry<String, BufferedImage> picture : SitePictures.all().entrySet()) {
      PictureFiles.png(readme.resolve("site-" + picture.getKey() + ".png"), picture.getValue());
    }
    PictureFiles.png(readme.resolve("site-designer.png"), ReadmePictures.ranks(List.of(RankSigns.designer())));
    PictureFiles.png(readme.resolve("ranks.png"), ReadmePictures.ranks(signs.values()));
    PictureFiles.gif(readme.resolve("decorations.gif"), ReadmePictures.decorations(decorations), 14);
  }

  private static void save(Path folder, String prefix, Map<String, Canvas> pictures) throws IOException {
    for (Map.Entry<String, Canvas> entry : pictures.entrySet()) {
      PictureFiles.png(folder.resolve(prefix + entry.getKey() + ".png"), entry.getValue().image());
    }
  }
}
