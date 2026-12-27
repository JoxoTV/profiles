package net.crossprofiles.preview;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Pictures and texts of the addon, together with the font and the default skins from a Minecraft client jar. */
final class Assets {

  private static final String[] SKINS = {"steve", "alex", "ari", "kai", "noor", "sunny", "zuri"};

  /** One sign of the font: where it is, and how far it rises above the line. */
  record Glyph(BufferedImage sheet, int x, int y, int width, int height, int ascent) {

    boolean lit(int px, int py) {
      return this.sheet.getRGB(this.x + px, this.y + py) >>> 24 > 0;
    }

    int advance() {
      for (int px = this.width - 1; px >= 0; px--) {
        for (int py = 0; py < this.height; py++) {
          if (this.lit(px, py)) {
            return px + 2;
          }
        }
      }
      return 1;
    }
  }

  private static final Pattern SHEET = Pattern.compile("\"file\": \"minecraft:([^\"]+)\\.png\",(?:\\s*\"height\": (\\d+),)?\\s*\"ascent\": (\\d+),\\s*\"chars\": \\[([^]]+)");
  private static final int PER_ROW = 16;

  /** Minecraft uses the first sheet that has a sign. */
  private final Map<Character, Glyph> font = new HashMap<>();
  private final Path folder;
  /** Several cards can be drawn at the same time. */
  private final Map<String, BufferedImage> textures = new ConcurrentHashMap<>();
  private final BufferedImage[] skins = new BufferedImage[SKINS.length];

  /** @param folder assets folder of the addon */
  Assets(Path folder, Path client) throws IOException {
    this.folder = folder;
    try (ZipFile jar = new ZipFile(client.toFile())) {
      this.loadFont(jar);
      for (int i = 0; i < SKINS.length; i++) {
        this.skins[i] = image(jar, "entity/player/wide/" + SKINS[i]);
      }
    }
  }

  private void loadFont(ZipFile jar) throws IOException {
    String font = new String(jar.getInputStream(jar.getEntry("assets/minecraft/font/include/default.json")).readAllBytes(), StandardCharsets.UTF_8);
    Matcher sheets = SHEET.matcher(font);
    while (sheets.find()) {
      BufferedImage sheet = image(jar, sheets.group(1));
      String[] rows = sheets.group(4).strip().split(",\\s*(?=\")");
      int height = sheet.getHeight() / rows.length;
      int width = sheet.getWidth() / PER_ROW;
      for (int row = 0; row < rows.length; row++) {
        String signs = decoded(rows[row].substring(1, rows[row].lastIndexOf('"')));
        for (int i = 0; i < signs.length(); i++) {
          if (signs.charAt(i) != 0) {
            this.font.putIfAbsent(signs.charAt(i), new Glyph(sheet, i * width, row * height, width, height, Integer.parseInt(sheets.group(3))));
          }
        }
      }
    }
  }

  /** The font writes all signs that are not in the English alphabet with their numbers. */
  private static String decoded(String text) {
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < text.length(); i++) {
      if (text.charAt(i) != '\\') {
        result.append(text.charAt(i));
      } else if (text.charAt(++i) == 'u') {
        result.append((char) Integer.parseInt(text.substring(i + 1, i + 5), 16));
        i += 4;
      } else {
        result.append(text.charAt(i));
      }
    }
    return result.toString();
  }

  /** Unknown signs look like a question mark. */
  Glyph glyph(char sign) {
    return this.font.getOrDefault(sign, this.font.get('?'));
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
    return Translations.load(this.folder, language);
  }
}
