package net.crossprofiles.site;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** Saves the face of a player next to the website, so visitors do not have to ask another server for it. */
final class PlayerFace {

  private static final String ID = "https://api.mojang.com/users/profiles/minecraft/";
  private static final String PROFILE = "https://sessionserver.mojang.com/session/minecraft/profile/";

  private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

  /** @param otherwise picture for a player whose skin cannot be loaded */
  void save(String name, Path file, Path otherwise) throws IOException {
    try {
      String id = find(this.text(ID + name), "\"id\"\\s*:\\s*\"([0-9a-f]+)\"");
      String textures = find(this.text(PROFILE + id), "\"value\"\\s*:\\s*\"([^\"]+)\"");
      String skin = find(new String(Base64.getDecoder().decode(textures), StandardCharsets.UTF_8), "\"SKIN\"\\s*:\\s*\\{\\s*\"url\"\\s*:\\s*\"([^\"]+)\"");
      ImageIO.write(face(ImageIO.read(new ByteArrayInputStream(this.load(skin.replace("http://", "https://"))))), "png", file.toFile());
    } catch (IOException | IllegalArgumentException exception) {
      System.out.println("no skin for " + name + ": " + exception.getMessage());
      Files.copy(otherwise, file, StandardCopyOption.REPLACE_EXISTING);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new IOException(exception);
    }
  }

  /** Front of the head with the hat layer on top. */
  private static BufferedImage face(BufferedImage skin) {
    BufferedImage face = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = face.createGraphics();
    g.drawImage(skin, 0, 0, 8, 8, 8, 8, 16, 16, null);
    g.drawImage(skin, 0, 0, 8, 8, 40, 8, 48, 16, null);
    g.dispose();
    return face;
  }

  private String text(String address) throws IOException, InterruptedException {
    return new String(this.load(address), StandardCharsets.UTF_8);
  }

  private byte[] load(String address) throws IOException, InterruptedException {
    HttpRequest request = HttpRequest.newBuilder(URI.create(address)).timeout(Duration.ofSeconds(10)).build();
    HttpResponse<byte[]> answer = this.client.send(request, HttpResponse.BodyHandlers.ofByteArray());
    if (answer.statusCode() != 200) {
      throw new IOException(address + " answered with " + answer.statusCode());
    }
    return answer.body();
  }

  private static String find(String text, String pattern) throws IOException {
    Matcher matcher = Pattern.compile(pattern).matcher(text);
    if (!matcher.find()) {
      throw new IOException("unexpected answer");
    }
    return matcher.group(1);
  }
}
