package net.crossprofiles.site;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.crossprofiles.preview.Translations;

/** Writes the website: a German page, an English page, and all pictures. */
public final class SiteGenerator {

  private static final String[] FONTS = {"jersey-10-latin-400-normal.woff2", "LICENSE.txt"};

  private SiteGenerator() {
  }

  /** Arguments: assets folder of the addon, pictures of the README, pictures of the store, and the output folder. */
  public static void main(String[] args) throws IOException {
    Path addon = Path.of(args[0]);
    Path out = Path.of(args[3]);
    Files.createDirectories(out.resolve("en"));
    copyPictures(Path.of(args[1]), out.resolve("img"));
    copyPictures(Path.of(args[2]), out.resolve("img"));
    Path fonts = Files.createDirectories(out.resolve("font"));
    for (String font : FONTS) {
      try (InputStream file = SiteGenerator.class.getResourceAsStream("/font/" + font)) {
        Files.copy(file, fonts.resolve(font), StandardCopyOption.REPLACE_EXISTING);
      }
    }
    Files.writeString(out.resolve("style.css"), SiteStyle.CSS);
    Files.writeString(out.resolve("index.html"), new SitePage(SiteTexts.GERMAN, Translations.load(addon, "de_de"), "").html());
    Files.writeString(out.resolve("en/index.html"), new SitePage(SiteTexts.ENGLISH, Translations.load(addon, "en_us"), "../").html());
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
