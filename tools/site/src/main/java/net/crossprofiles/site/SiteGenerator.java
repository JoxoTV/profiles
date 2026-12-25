package net.crossprofiles.site;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import net.crossprofiles.preview.Translations;

/** Writes the website: a German page, an English page, and all pictures. */
public final class SiteGenerator {

  private static final String[] FONTS = {"jersey-10-latin-400-normal.woff2", "LICENSE.txt"};

  private SiteGenerator() {
  }

  /** Arguments: assets folder of the addon, pictures of the README, pictures of the store, the team, and the output folder. */
  public static void main(String[] args) throws IOException {
    Path addon = Path.of(args[0]);
    Path out = Path.of(args[4]);
    Files.createDirectories(out.resolve("en"));
    copyPictures(Path.of(args[1]), out.resolve("img"));
    copyPictures(Path.of(args[2]), out.resolve("img"));
    // The sheets with the movements of the decorations, and small pictures of the frames.
    copyPictures(addon.resolve("textures/gui"), out.resolve("img"));
    List<Team.Member> team = Team.read(Path.of(args[3]));
    PlayerFace faces = new PlayerFace();
    for (Team.Member member : team) {
      faces.save(member.name(), out.resolve("img/face-" + member.name() + ".png"), out.resolve("img/site-head.png"));
    }
    Path fonts = Files.createDirectories(out.resolve("font"));
    for (String font : FONTS) {
      try (InputStream file = SiteGenerator.class.getResourceAsStream("/font/" + font)) {
        Files.copy(file, fonts.resolve(font), StandardCopyOption.REPLACE_EXISTING);
      }
    }
    Files.writeString(out.resolve("style.css"), SiteStyle.CSS);
    Files.writeString(out.resolve("index.html"), new SitePage(SiteTexts.GERMAN, Translations.load(addon, "de_de"), team, "").html());
    Files.writeString(out.resolve("en/index.html"), new SitePage(SiteTexts.ENGLISH, Translations.load(addon, "en_us"), team, "../").html());
    System.out.println("wrote " + out.toAbsolutePath());
  }

  private static void copyPictures(Path from, Path to) throws IOException {
    Files.createDirectories(to);
    try (DirectoryStream<Path> pictures = Files.newDirectoryStream(from, "*.{png,gif}")) {
      for (Path picture : pictures) {
        Files.copy(picture, to.resolve(picture.getFileName()), StandardCopyOption.REPLACE_EXISTING);
      }
    }
  }
}
