package net.crossprofiles.site;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.CRC32;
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
    String version = version(out.resolve("img"));
    Files.writeString(out.resolve("style.css"), fresh(SiteStyle.CSS, version));
    Files.writeString(out.resolve("index.html"), fresh(new SitePage(SiteTexts.GERMAN, Translations.load(addon, "de_de"), team, "").html(), version));
    Files.writeString(out.resolve("en/index.html"), fresh(new SitePage(SiteTexts.ENGLISH, Translations.load(addon, "en_us"), team, "../").html(), version));
    System.out.println("wrote " + out.toAbsolutePath());
  }

  /** Number that changes with the style and with every picture. */
  private static String version(Path pictures) throws IOException {
    CRC32 sum = new CRC32();
    sum.update(SiteStyle.CSS.getBytes(StandardCharsets.UTF_8));
    try (Stream<Path> files = Files.list(pictures)) {
      for (Path file : files.sorted().toList()) {
        sum.update(Files.readAllBytes(file));
      }
    }
    return Long.toHexString(sum.getValue());
  }

  /** Every picture gets the number of its version, so no browser mixes a new page with old pictures. */
  private static String fresh(String text, String version) {
    return text.replaceAll("(img/[\\w.-]+\\.(?:png|gif)|style\\.css)", "$1?v=" + version);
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
