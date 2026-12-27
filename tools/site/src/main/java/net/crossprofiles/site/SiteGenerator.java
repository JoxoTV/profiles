package net.crossprofiles.site;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import net.crossprofiles.preview.Translations;

/** Writes the website: one page for every language, and all pictures. */
public final class SiteGenerator {

  private static final String[] FONTS = {"jersey-10-latin-400-normal.woff2", "jersey-10-latin-ext-400-normal.woff2", "LICENSE.txt"};

  private static final String PRIVACY = "privacy/";
  private static final String IMPRINT = "imprint/";
  private static final String EVENTS = "events/";
  private static final String NEWS = "news/";

  private SiteGenerator() {
  }

  /**
   * Arguments: assets folder of the addon, pictures of the README, pictures of the store, pictures that only the website
   * needs, the team, and the output folder.
   */
  public static void main(String[] args) throws IOException {
    Path addon = Path.of(args[0]);
    Path readme = Path.of(args[1]);
    Path out = Path.of(args[5]);
    Path img = Files.createDirectories(out.resolve("img"));
    copyPictures(readme, img, "");
    for (String folder : List.of("badges", "decorations", "emojis", "frames", "ranks")) {
      // badges/og.png becomes badge-og.png, so all pictures fit into one folder.
      copyPictures(readme.resolve(folder), img, folder.substring(0, folder.length() - 1) + "-");
    }
    copyPictures(Path.of(args[2]), img, "");
    copyPictures(Path.of(args[3]), img, "");
    // The sheets with the movements of the decorations, and small pictures of the frames.
    copyPictures(addon.resolve("textures/gui"), img, "");
    List<Team.Member> team = Team.read(Path.of(args[4]));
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
    List<SiteTexts> languages = SiteTexts.all();
    Properties contact = new Properties();
    try (Reader reader = Files.newBufferedReader(Path.of(args[4]).resolveSibling("imprint.properties"))) {
      contact.load(reader);
    }
    // Without a name, there is no page and no link.
    boolean hasImprint = !contact.getProperty("name", "").isBlank();
    for (SiteTexts texts : languages) {
      Path folder = Files.createDirectories(out.resolve(texts.folder()));
      Map<String, String> words = Translations.load(addon, texts.addon());
      Files.writeString(folder.resolve("index.html"), fresh(new SitePage(texts, languages, words, team, "", hasImprint).html(), version));
      Path privacy = Files.createDirectories(folder.resolve(PRIVACY));
      Files.writeString(privacy.resolve("index.html"), fresh(new SitePage(texts, languages, words, team, PRIVACY, hasImprint).privacy(), version));
      Path events = Files.createDirectories(folder.resolve(EVENTS));
      Files.writeString(events.resolve("index.html"), fresh(new SitePage(texts, languages, words, team, EVENTS, hasImprint).events(), version));
      Path news = Files.createDirectories(folder.resolve(NEWS));
      Files.writeString(news.resolve("index.html"), fresh(new SitePage(texts, languages, words, team, NEWS, hasImprint).news(), version));
      if (hasImprint) {
        Path imprint = Files.createDirectories(folder.resolve(IMPRINT));
        Files.writeString(imprint.resolve("index.html"), fresh(new SitePage(texts, languages, words, team, IMPRINT, true).imprint(contact), version));
      }
    }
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

  private static void copyPictures(Path from, Path to, String prefix) throws IOException {
    try (DirectoryStream<Path> pictures = Files.newDirectoryStream(from, "*.{png,gif}")) {
      for (Path picture : pictures) {
        Files.copy(picture, to.resolve(prefix + picture.getFileName()), StandardCopyOption.REPLACE_EXISTING);
      }
    }
  }
}
