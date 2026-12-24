package net.crossprofiles.preview;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Pictures and texts of the addon, together with the font and the default skins from a Minecraft client jar. */
final class Assets {

  private static final String[] SKINS = {"steve", "alex", "ari", "kai", "noor", "sunny", "zuri"};

  final BufferedImage font;
  private final Path folder;
  private final Map<String, BufferedImage> textures = new HashMap<>();
  private final BufferedImage[] skins = new BufferedImage[SKINS.length];

  /** @param folder assets folder of the addon */
  Assets(Path folder, Path client) throws IOException {
    this.folder = folder;
    try (ZipFile jar = new ZipFile(client.toFile())) {
      this.font = image(jar, "font/ascii");
      for (int i = 0; i < SKINS.length; i++) {
        this.skins[i] = image(jar, "entity/player/wide/" + SKINS[i]);
      }
    }
  }

  private static BufferedImage image(ZipFile jar, String name) throws IOException {
    return ImageIO.read(jar.getInputStream(jar.getEntry("assets/minecraft/textures/" + name + ".png")));
  }

  BufferedImage texture(String file) {
    return this.textures.computeIfAbsent(file, name -> {
      try {
        return ImageIO.read(this.folder.resolve("textures/gui").resolve(name).toFile());
      } catch (IOException exception) {
        throw new IllegalStateException("missing " + name, exception);
      }
    });
  }

  /** Everybody gets one of the default skins. The same name always has the same one. */
  BufferedImage skin(String username) {
    return this.skins[Math.floorMod(username.hashCode(), this.skins.length)];
  }

  /** Translations by their full key. */
  Map<String, String> texts(String language) throws IOException {
    return flatten(Files.readString(this.folder.resolve("i18n/" + language + ".json")));
  }

  private static Map<String, String> flatten(String json) {
    Map<String, String> result = new HashMap<>();
    Deque<String> path = new ArrayDeque<>();
    Matcher matcher = Pattern.compile("\"([^\"]*)\"\\s*:\\s*(\\{|\"((?:[^\"\\\\]|\\\\.)*)\")|}").matcher(json);
    while (matcher.find()) {
      if (matcher.group(1) == null) {
        path.pollLast();
      } else if (matcher.group(3) == null) {
        path.addLast(matcher.group(1));
      } else {
        result.put(String.join(".", path) + "." + matcher.group(1), matcher.group(3));
      }
    }
    return result;
  }
}
