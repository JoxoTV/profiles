package net.crossprofiles.preview;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfileView;
import net.crossprofiles.core.ui.ShopArt;

/**
 * Pictures for the page in the LabyMod store, 1920 by 1080 pixels each, and the frames in the README.
 * They show the real profile screen. Arguments: assets folder of the addon, Minecraft client jar, folder of the
 * store pictures, folder of the README pictures.
 */
public final class StorePictures {

  private static final int WIDTH = 1920;
  private static final int HEIGHT = 1080;
  private static final int CARD_W = (int) GuiSlots.CANVAS_W;
  private static final int CARD_H = (int) GuiSlots.CANVAS_H;
  private static final int WHITE = 0xFFFFFFFF;
  private static final int GOLD = 0xFFFFE07A;
  /** Moment of the animations at which every decoration looks good. */
  private static final long TIME = 560L;

  private final Assets assets;
  private final Path logo;
  private final Map<String, String> texts;
  private final Path out;

  private StorePictures(Path folder, Assets assets, Path out) throws IOException {
    this.assets = assets;
    this.logo = folder.resolve("textures/icon.png");
    this.texts = assets.texts("en_us");
    this.out = Files.createDirectories(out);
  }

  public static void main(String[] args) throws IOException {
    Path folder = Path.of(args[0]);
    StorePictures pictures = new StorePictures(folder, new Assets(folder, Path.of(args[1])), Path.of(args[2]));
    pictures.thumbnail();
    pictures.card("1-profile", "Your own profile card", "honey_oak", own("honey_oak", "kasa"));
    pictures.frames();
    pictures.decorations();
    ProfileView.Scene shop = own("starry_sky", "suit");
    shop.edit.tab = ProfileEditState.Tab.DECORATIONS;
    shop.edit.showPage(1, 2);
    shop.wardrobe.ownedDecorations = List.of("none", "kasa", "suit");
    pictures.card("4-shop", "Earn coins and collect them all", "starry_sky", shop);
    ProfileView.Scene visit = visit("cherry_blossom", "water");
    visit.edit.commentDraft = "Your castle looks amazing!";
    visit.edit.focused = ProfileEditState.Focus.COMMENT;
    pictures.card("5-comments", "Visit others and leave a comment", "cherry_blossom", visit);
    pictures.ranks();
    ProfileView.Scene writing = own("mossy_forest", "leaves");
    writing.edit.startBio(EmojiCatalog.encode("I build castles :crown: tame dragons :fire: and always share my cookies :love:"), 0L);
    writing.edit.toggleEmojis();
    writing.bio = writing.edit.bioDraft;
    pictures.card("7-description", "Write something about yourself", "mossy_forest", writing);
    pictures.emojis();
    ProfileView.Scene badge = visit("honey_oak", "autumn");
    badge.profile.badges = List.of("og", "champion", "bughunter3", "creator", "flame");
    badge.profile.bugs = 12;
    badge.mouseX = 57;
    badge.mouseY = 131;
    pictures.card("9-badges", "Every badge tells a story", "honey_oak", badge);
    ProfileView.Scene frames = own("starry_sky", "clouds");
    frames.edit.tab = ProfileEditState.Tab.FRAMES;
    pictures.card("10-starry-sky", "Under the stars", "starry_sky", frames);
    pictures.card("11-cherry-blossom", "Spring all year long", "cherry_blossom", own("cherry_blossom", "terrarium"));
    pictures.card("12-stone", "As strong as stone", "stone", own("stone", "autumn"));
    pictures.readme(Path.of(args[3]));
    pictures.chat(Path.of(args[3]));
  }

  // --- pictures ---

  private void thumbnail() throws IOException {
    BufferedImage image = background(0x2B1B12, 0x6E3F1C);
    Graphics2D g = image.createGraphics();
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    g.drawImage(ImageIO.read(this.logo.toFile()), 90, 250, 420, 420, null);
    surface.text("Profiles", 560, 330, WHITE, 16);
    surface.text("Pixel-art player profiles", 566, 500, GOLD, 6);
    surface.text("for LabyMod", 566, 565, GOLD, 6);
    int x = 90;
    for (String id : List.of("leaves", "kasa", "water", "clouds", "suit")) {
      this.head(surface, id, x, 700, 4);
      x += 350;
    }
    this.save(image, g, "thumbnail");
  }

  private void card(String file, String title, String frame, ProfileView.Scene scene) throws IOException {
    int[] colors = colors(frame);
    BufferedImage image = background(colors[0], colors[1]);
    Graphics2D g = image.createGraphics();
    this.title(g, title);
    this.profile(g, scene, (WIDTH - CARD_W * 3) / 2, 185, 3);
    this.save(image, g, file);
  }

  private void frames() throws IOException {
    BufferedImage image = background(0x1C1C21, 0x4A4A54);
    Graphics2D g = image.createGraphics();
    this.title(g, "Six frames to collect");
    int i = 0;
    for (ShopItem frame : Catalog.FRAMES.items()) {
      int x = 243 + i % 3 * (CARD_W + 60);
      int y = 230 + i / 3 * (CARD_H + 110);
      this.profile(g, own(frame.id(), "none"), x, y, 1);
      this.centered(g, this.texts.get("profiles.frame." + frame.id()), x + CARD_W / 2, y + CARD_H + 16, 3, WHITE);
      i++;
    }
    this.save(image, g, "2-frames");
  }

  private void decorations() throws IOException {
    BufferedImage image = background(0x10241C, 0x2F5A3C);
    Graphics2D g = image.createGraphics();
    this.title(g, "Animated decorations");
    List<ShopItem> items = Catalog.DECORATIONS.items().subList(1, Catalog.DECORATIONS.items().size());
    int size = ShopArt.DECORATION_SIZE * 5;
    for (int i = 0; i < items.size(); i++) {
      boolean top = i < 4;
      int x = top ? 130 + i * 427 : 343 + (i - 4) * 427;
      int y = top ? 180 : 625;
      this.head(new ImageSurface(g, this.assets, 1), items.get(i).id(), x, y, 5);
      this.centered(g, this.texts.get("profiles.decoration." + items.get(i).id()), x + size / 2, y + size + 10, 3, WHITE);
    }
    this.save(image, g, "3-decorations");
  }

  private void ranks() throws IOException {
    BufferedImage image = background(0x240A14, 0x6A2230);
    Graphics2D g = image.createGraphics();
    this.title(g, "Ranks and badges");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    int[][] places = {{0, 0}, {1, 0}, {2, 0}, {0, 1}, {1, 1}, {2, 1}, {1, 2}};
    for (int i = 0; i < places.length; i++) {
      float width = GuiSlots.BADGE_W * 7;
      surface.texture(RankCatalog.badgeFile(RankCatalog.ALL.get(i)), 101 + places[i][0] * 600, 230 + places[i][1] * 150, width, GuiSlots.BADGE_H * 7);
    }
    int scale = 12;
    int gap = 32;
    float x = WIDTH / 2.0F;
    for (BadgeCatalog.Badge badge : BadgeCatalog.all()) {
      x -= (badge.width() * scale + gap) / 2;
    }
    for (BadgeCatalog.Badge badge : BadgeCatalog.all()) {
      surface.texture(badge.file(), x + gap / 2.0F, 762 + (8 - badge.height()) * scale / 2, badge.width() * scale, badge.height() * scale);
      x += badge.width() * scale + gap;
    }
    this.centered(g, "Golden OG badge for everybody who uses Profiles by March 1, 2027", WIDTH / 2, 910, 4, GOLD);
    this.save(image, g, "6-ranks");
  }

  /** All emojis with the names that players type. */
  private void emojis() throws IOException {
    BufferedImage image = background(0x141838, 0x3C4690);
    Graphics2D g = image.createGraphics();
    this.title(g, "50 emojis for your description");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    List<EmojiCatalog.Emoji> emojis = EmojiCatalog.all();
    for (int i = 0; i < emojis.size(); i++) {
      EmojiCatalog.Emoji emoji = emojis.get(i);
      int x = 60 + i % 10 * 180;
      int y = 185 + i / 10 * 172;
      surface.sprite(emoji.file(), emoji.picture(TIME), emoji.pictures(), EmojiCatalog.Emoji.SIZE, x + 30, y, 120, 120);
      this.centered(g, ":" + emoji.name() + ":", x + 90, y + 128, 2, GOLD);
    }
    this.save(image, g, "8-emojis");
  }

  /** Every frame on a transparent background. */
  private void readme(Path folder) throws IOException {
    for (ShopItem frame : Catalog.FRAMES.items()) {
      // The website shows the size whose pixels fit the screen without any blur.
      for (int scale = 2; scale <= 4; scale++) {
        BufferedImage image = new BufferedImage((CARD_W + 16) * scale, (CARD_H + 12) * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        this.profile(g, own(frame.id(), "none"), 8 * scale, 6 * scale, scale);
        g.dispose();
        ImageIO.write(image, "png", folder.resolve("frame-" + frame.id().replace('_', '-') + (scale == 3 ? "" : "-" + scale) + ".png").toFile());
      }
    }
  }

  /** Friendly chat for the link to the Discord server. */
  private void chat(Path folder) throws IOException {
    BufferedImage image = background(0x2A2F78, 0x7C86F0);
    Graphics2D g = image.createGraphics();
    this.title(g, "Come to our Discord");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    Painter painter = new Painter(surface, 0, 0, 1.0F, 1.0F);
    painter.card(new float[] {170, 190, 1580, 800}, 0xFF5A63C8, 0xFF1D2048);
    int[] rank = {0xFFFF8080, 0xFF86B8FF, 0xFFFFC860, 0xFF9BE07A};
    String[][] lines = {
        {"Ella", "Hello! I am new here", "wave"},
        {"Max", "Welcome! Show us your profile", "happy"},
        {"Mia", "The new suit looks amazing", "love"},
        {"Noah", "I found a bug and got a badge", "party"}
    };
    for (int i = 0; i < lines.length; i++) {
      int y = 238 + i * 186;
      surface.head(null, lines[i][0], false, 230, y, 128, 128);
      surface.text(lines[i][0], 400, y + 8, rank[i], 6);
      surface.text(lines[i][1], 400, y + 72, WHITE, 6);
      EmojiCatalog.Emoji emoji = EmojiCatalog.typed(lines[i][2]);
      surface.sprite(emoji.file(), emoji.picture(TIME), emoji.pictures(), EmojiCatalog.Emoji.SIZE, 420 + surface.textWidth(lines[i][1]) * 6, y + 58, 72, 72);
    }
    g.dispose();
    ImageIO.write(image, "png", folder.resolve("page-discord.png").toFile());
  }

  // --- parts ---

  private void title(Graphics2D g, String text) {
    this.centered(g, text, WIDTH / 2, 65, 8, WHITE);
  }

  private void centered(Graphics2D g, String text, int middle, int y, int size, int color) {
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    surface.text(text, middle - Math.round(surface.textWidth(text) * size / 2), y, color, size);
  }

  private void profile(Graphics2D g, ProfileView.Scene scene, int x, int y, int scale) {
    ProfileView view = new ProfileView((key, arguments) -> String.format(this.texts.getOrDefault(key, key), arguments));
    view.draw(new Painter(new ImageSurface(g, this.assets, scale), (float) x / scale, (float) y / scale, 1.0F, scale), scene);
  }

  private void head(ImageSurface surface, String decoration, int x, int y, int scale) {
    int border = 14 * scale;
    int size = ShopArt.DECORATION_SIZE * scale;
    surface.head(null, "Alex", false, x + border, y + border, 48 * scale, 48 * scale);
    surface.sprite(ShopArt.decoration(decoration), ShopArt.decorationPicture(TIME), ShopArt.DECORATION_PICTURES, ShopArt.DECORATION_SIZE, x, y, size, size);
  }

  private void save(BufferedImage image, Graphics2D g, String name) throws IOException {
    g.dispose();
    ImageIO.write(image, "png", this.out.resolve(name + ".png").toFile());
  }

  /** Two colors that run into each other in big pixels. */
  private static BufferedImage background(int top, int bottom) {
    int block = 12;
    int[][] dither = {{0, 8, 2, 10}, {12, 4, 14, 6}, {3, 11, 1, 9}, {15, 7, 13, 5}};
    int steps = 7;
    BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = image.createGraphics();
    for (int y = 0; y < HEIGHT; y += block) {
      for (int x = 0; x < WIDTH; x += block) {
        double exact = (double) y / HEIGHT * steps;
        int step = (int) (exact + dither[y / block % 4][x / block % 4] / 16.0);
        g.setColor(new Color(mix(top, bottom, (double) step / steps)));
        g.fillRect(x, y, block, block);
      }
    }
    g.dispose();
    return image;
  }

  private static int mix(int from, int to, double part) {
    int color = 0;
    for (int shift = 0; shift <= 16; shift += 8) {
      int a = from >> shift & 0xFF;
      int b = to >> shift & 0xFF;
      color |= (int) Math.round(a + (b - a) * Math.min(1, part)) << shift;
    }
    return color;
  }

  private static int[] colors(String frame) {
    return switch (frame) {
      case "honey_oak" -> new int[] {0x2B1B12, 0x6E3F1C};
      case "starry_sky" -> new int[] {0x0A0C24, 0x2E3578};
      case "mossy_forest" -> new int[] {0x14200E, 0x3C5A24};
      case "cherry_blossom" -> new int[] {0x2A1220, 0x7C3C58};
      default -> new int[] {0x1C1C21, 0x4A4A54};
    };
  }

  // --- example profiles ---

  private static ProfileView.Scene own(String frame, String decoration) {
    ProfileView.Scene scene = scene("JoxoTV", frame, decoration);
    scene.own = true;
    scene.coins = 12_450;
    scene.profile.rank = "OWNER";
    scene.profile.badges = BadgeCatalog.shown(null, "JoxoTV", "OWNER", 0);
    scene.profile.rep = 1284;
    scene.profile.streak = 27;
    scene.bio = EmojiCatalog.encode("Hey, I am Joxo! :wave: I like building, pixel art :heart: and good company. Say hi! :happy:");
    scene.wardrobe.ownedFrames = Catalog.FRAMES.ids();
    scene.deletable = comment -> true;
    return scene;
  }

  private static ProfileView.Scene visit(String frame, String decoration) {
    ProfileView.Scene scene = scene("Alex", frame, decoration);
    scene.profile.rank = "VIP";
    scene.profile.rep = 356;
    scene.profile.streak = 12;
    scene.bio = "Redstone by day, caves by night. Always looking for people to build with.";
    return scene;
  }

  private static ProfileView.Scene scene(String username, String frame, String decoration) {
    Profile profile = new Profile();
    profile.uuid = "0";
    profile.username = username;
    profile.equippedFrame = frame;
    profile.equippedDecoration = decoration;
    profile.badges = BadgeCatalog.shown(List.of("og"), username, null, 7);
    profile.comments = new ArrayList<>(List.of(
        comment("Ella", "Love your profile!", 5, 5),
        comment("Max", "Thanks for the help with the dragon yesterday! Next time we finish the castle and then we go to the End, promised!", 100, 9),
        comment("Mia", "Best builder on the server", 20, 20),
        comment("Kai", "GG", 1, 30)));
    profile.commentCount = profile.comments.size();
    ProfileView.Scene scene = new ProfileView.Scene();
    scene.profile = profile;
    scene.edit = new ProfileEditState();
    scene.username = username;
    scene.favoriteName = "Ella";
    scene.favoriteLabel = "@Ella";
    scene.time = TIME;
    scene.caretVisible = true;
    return scene;
  }

  private static Comment comment(String author, String message, int rep, int daysAgo) {
    Comment comment = new Comment();
    comment.authorName = author;
    comment.message = message;
    comment.repGranted = rep;
    comment.createdAt = 1798142870706L - daysAgo * 86_400_000L;
    return comment;
  }
}
