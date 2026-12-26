package net.crossprofiles.preview;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.Daily;
import net.crossprofiles.core.shared.DailyTask;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Platform;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.CommentOrder;
import net.crossprofiles.core.ui.FriendRow;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfileView;
import net.crossprofiles.core.ui.TextWrap;
import net.crossprofiles.core.ui.ShopArt;

/**
 * Pictures for the page in the LabyMod store, 1920 by 1080 pixels each, and the frames in the README.
 * They show the real profile screen. Arguments: assets folder of the addon, Minecraft client jar, folder of the
 * store pictures, folder of the README pictures, folder of the website pictures.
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
    pictures.allBadges();
    ProfileView.Scene writing = own("mossy_forest", "leaves");
    writing.edit.startBio(EmojiCatalog.encode("I build castles :crown: tame dragons :fire: and always share my cookies :love:"), 0L);
    writing.edit.toggleEmojis();
    writing.bio = writing.edit.bioDraft;
    pictures.card("7-description", "Write something about yourself", "mossy_forest", writing);
    pictures.emojis();
    ProfileView.Scene badge = visit("honey_oak", "autumn");
    badge.profile.badges = List.of("og", "collector", "bughunter3", "nightowl", "flame");
    badge.profile.bugs = 12;
    badge.mouseX = 57;
    badge.mouseY = 131;
    pictures.card("9-badges", "Every badge tells a story", "honey_oak", badge);
    ProfileView.Scene frames = own("starry_sky", "clouds");
    frames.edit.tab = ProfileEditState.Tab.FRAMES;
    pictures.card("10-starry-sky", "Under the stars", "starry_sky", frames);
    pictures.card("11-cherry-blossom", "Spring all year long", "cherry_blossom", own("cherry_blossom", "terrarium"));
    pictures.card("12-stone", "As strong as stone", "stone", own("stone", "autumn"));
    ProfileView.Scene rewards = own("ocean", "reef");
    rewards.profile.daily = new Daily();
    rewards.profile.daily.begin(LocalDate.of(2026, 12, 27));
    rewards.profile.daily.add(DailyTask.VISIT, 2);
    rewards.profile.daily.add(DailyTask.PLAY, 34);
    rewards.edit.window = ProfileEditState.Window.REWARDS;
    pictures.card("13-rewards", "A reward for every day", "ocean", rewards);
    ProfileView.Scene friends = own("nether", "fire");
    friends.friends = friends();
    friends.edit.window = ProfileEditState.Window.FRIENDS;
    pictures.card("14-friends", "See which friends are online", "nether", friends);
    pictures.card("15-fireworks", "Celebrate the new year", "fireworks", own("fireworks", "party"));
    pictures.readme(Path.of(args[3], "frames"));
    pictures.chat(Path.of(args[4]), Path.of(args[3]));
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
    this.title(g, "Twelve frames to collect");
    int i = 0;
    for (ShopItem frame : Catalog.FRAMES.items()) {
      int x = 42 + i % 4 * (CARD_W + 28);
      int y = 148 + i / 4 * (CARD_H + 27);
      this.profile(g, own(frame.id(), "none"), x, y, 1);
      this.centered(g, this.texts.get("profiles.frame." + frame.id()), x + CARD_W / 2, y + CARD_H + 4, 2, WHITE);
      i++;
    }
    this.save(image, g, "2-frames");
  }

  private void decorations() throws IOException {
    BufferedImage image = background(0x10241C, 0x2F5A3C);
    Graphics2D g = image.createGraphics();
    this.title(g, "Animated decorations");
    List<ShopItem> items = Catalog.DECORATIONS.items().stream().filter(item -> item.price() > 0).toList();
    int size = (ShopArt.DECORATION_SIZE - ShopArt.DECORATION_MARGIN * 2) * 3;
    for (int i = 0; i < items.size(); i++) {
      // Seven in a row. The last ones stand in the middle.
      int left = 7 - Math.min(7, items.size() - i / 7 * 7);
      int x = 54 + i % 7 * 264 + left * 132;
      int y = 160 + i / 7 * 300;
      this.head(new ImageSurface(g, this.assets, 1), items.get(i).id(), x, y, 3);
      this.centered(g, this.texts.get("profiles.decoration." + items.get(i).id()), x + size / 2, y + size + 14, 3, WHITE);
    }
    this.save(image, g, "3-decorations");
  }

  private void ranks() throws IOException {
    BufferedImage image = background(0x240A14, 0x6A2230);
    Graphics2D g = image.createGraphics();
    this.title(g, "Ranks and badges");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    for (int i = 0; i < RankCatalog.ALL.size(); i++) {
      float width = GuiSlots.BADGE_W * 6;
      surface.texture(RankCatalog.badgeFile(RankCatalog.ALL.get(i)), 240 + i % 4 * 480 - width / 2, 200 + i / 4 * 125, width, GuiSlots.BADGE_H * 6);
    }
    List<BadgeCatalog.Badge> badges = BadgeCatalog.all();
    int rows = 3;
    int perRow = (badges.size() + rows - 1) / rows;
    for (int row = 0; row < rows; row++) {
      badges(surface, badges.subList(row * perRow, Math.min(badges.size(), (row + 1) * perRow)), 510 + row * 130);
    }
    this.centered(g, "Golden OG badge for everybody who uses Profiles by March 1, 2027", WIDTH / 2, 945, 4, GOLD);
    this.save(image, g, "6-ranks");
  }

  /** Every badge with its name below it. */
  private void allBadges() throws IOException {
    BufferedImage image = background(0x240A14, 0x6A2230);
    Graphics2D g = image.createGraphics();
    List<BadgeCatalog.Badge> badges = BadgeCatalog.all();
    this.title(g, "All " + badges.size() + " badges");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    int perRow = 7;
    for (int i = 0; i < badges.size(); i++) {
      BadgeCatalog.Badge badge = badges.get(i);
      int inRow = Math.min(perRow, badges.size() - i / perRow * perRow);
      int middle = WIDTH / 2 + (2 * (i % perRow) + 1 - inRow) * 132;
      int y = 158 + i / perRow * 151;
      surface.texture(badge.file(), middle - badge.width() * 9 / 2, y + (8 - badge.height()) * 9 / 2, badge.width() * 9, badge.height() * 9);
      List<String> lines = TextWrap.wrap(this.texts.get("profiles.badge." + badge.id() + ".name"), 84, surface::textWidth);
      for (int line = 0; line < lines.size(); line++) {
        this.centered(g, lines.get(line), middle, y + 78 + line * 27, 3, WHITE);
      }
    }
    this.save(image, g, "16-badges");
  }

  /** One row of badges in the middle of the picture. */
  private static void badges(ImageSurface surface, List<BadgeCatalog.Badge> badges, int y) {
    // Three monitor pixels for every pixel of the badge, so all of them are equally big.
    int scale = 9;
    int gap = 54;
    float width = -gap;
    for (BadgeCatalog.Badge badge : badges) {
      width += badge.width() * scale + gap;
    }
    float x = (WIDTH - width) / 2;
    for (BadgeCatalog.Badge badge : badges) {
      surface.texture(badge.file(), x, y + (8 - badge.height()) * scale / 2, badge.width() * scale, badge.height() * scale);
      x += badge.width() * scale + gap;
    }
  }

  /** All emojis. */
  private void emojis() throws IOException {
    BufferedImage image = background(0x141838, 0x3C4690);
    Graphics2D g = image.createGraphics();
    this.title(g, "100 emojis");
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    List<EmojiCatalog.Emoji> emojis = EmojiCatalog.all();
    for (int i = 0; i < emojis.size(); i++) {
      EmojiCatalog.Emoji emoji = emojis.get(i);
      int row = i / 13;
      // The last row is shorter, so it stands in the middle.
      int inRow = Math.min(13, emojis.size() - row * 13);
      int x = 960 - inRow * 70 + i % 13 * 140;
      surface.sprite(emoji.file(), emoji.picture(TIME), emoji.pictures(), EmojiCatalog.Emoji.SIZE, x + 22, 178 + row * 110, 96, 96);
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
        ImageIO.write(image, "png", folder.resolve(frame.id().replace('_', '-') + (scale == 3 ? "" : "-" + scale) + ".png").toFile());
      }
    }
  }

  /** One message in the chat: who wrote it, the rank, the color of the name, the text, its emoji, and what others answered with. */
  private record Message(String name, String rank, int color, String text, String emoji, List<String> answers) {
  }

  /** Friendly chat for the link to the Discord server. It hangs in a frame in front of the starry sky of the website. */
  private void chat(Path folder, Path out) throws IOException {
    BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
    Graphics2D g = image.createGraphics();
    tile(g, site(folder, "sky"), 0, 0, WIDTH, HEIGHT, 2);
    for (String layer : List.of("far", "middle", "near")) {
      BufferedImage land = site(folder, layer);
      g.drawImage(land, 0, HEIGHT - land.getHeight() * 2 + (layer.equals("far") ? 0 : 60), WIDTH, land.getHeight() * 2, null);
    }
    tile(g, site(folder, "top"), 0, 0, WIDTH, 184, 2);

    int left = 210;
    int top = 176;
    int width = 1500;
    int height = 836;
    tile(g, site(folder, "panel"), left, top, width, height, 4);
    g.setColor(new Color(0x66070A24, true));
    g.fillRect(left, top, width, height);
    border(g, site(folder, "frame-a"), left, top, width, height);

    BufferedImage logo = ImageIO.read(folder.resolve("site-discord.png").toFile());
    g.drawImage(logo, left + 70, top + 58, logo.getWidth() * 2, logo.getHeight() * 2, null);
    ImageSurface surface = new ImageSurface(g, this.assets, 1);
    surface.text("Come to our Discord", left + 222, top + 62, WHITE, 8);
    surface.rect(left + 60, top + 176, width - 120, 4, 0xFF4C58B0);
    List<Message> messages = List.of(
        new Message("Ella", RankCatalog.MEMBER, 0xFFFF9A9A, "Hello! I am new here", "wave", List.of("heart", "wave")),
        new Message("JoxoTV", RankCatalog.OWNER, GOLD, "Welcome! Show us your profile", "happy", List.of("fire", "crown")),
        new Message("Mia", "VIP", 0xFF9BE07A, "The new suit looks amazing", "love", List.of("star")),
        new Message("Noah", "LEGEND", 0xFFCDA4FF, "I found a bug and got a badge", "party", List.of("trophy", "top", "party")));
    for (int i = 0; i < messages.size(); i++) {
      this.message(surface, messages.get(i), left + 70, top + 208 + i * 148);
    }
    g.dispose();
    ImageIO.write(image, "png", out.resolve("page-discord.png").toFile());
  }

  private void message(ImageSurface surface, Message message, int x, int y) throws IOException {
    surface.rect(x - 5, y - 5, 114, 114, 0xFF0C0F30);
    surface.head(null, message.name, message.name.equals("JoxoTV"), x, y, 104, 104);
    surface.text(message.name, x + 134, y + 4, message.color, 5);
    String sign = RankCatalog.badgeFile(message.rank);
    BufferedImage size = this.assets.texture(sign);
    surface.texture(sign, x + 134 + surface.textWidth(message.name) * 5 + 22, y, size.getWidth() * 42.0F / size.getHeight(), 42);
    surface.text(message.text, x + 134, y + 60, WHITE, 5);
    float end = x + 134 + surface.textWidth(message.text) * 5 + 18;
    this.emoji(surface, message.emoji, end, y + 50, 60);
    // Small answers on the right side.
    for (int i = 0; i < message.answers.size(); i++) {
      float chip = 1544 - i * 118;
      surface.rect(chip, y + 24, 104, 56, 0xFF5A66C4);
      surface.rect(chip + 4, y + 28, 96, 48, 0xFF262C66);
      this.emoji(surface, message.answers.get(i), chip + 8, y + 30, 44);
      surface.text(String.valueOf(2 + (message.name.length() * 5 + i * 3) % 8), chip + 62, y + 38, 0xFFCAD2FF, 4);
    }
  }

  private void emoji(ImageSurface surface, String name, float x, float y, int size) {
    EmojiCatalog.Emoji emoji = EmojiCatalog.typed(name);
    surface.sprite(emoji.file(), emoji.picture(TIME), emoji.pictures(), EmojiCatalog.Emoji.SIZE, x, y, size, size);
  }

  /** Picture that the website uses for the starry sky. */
  private static BufferedImage site(Path folder, String name) throws IOException {
    return ImageIO.read(folder.resolve("site-" + name + "-starry-sky.png").toFile());
  }

  /** Fills an area with a small picture again and again. */
  private static void tile(Graphics2D g, BufferedImage picture, int left, int top, int width, int height, int scale) {
    java.awt.Shape before = g.getClip();
    g.clipRect(left, top, width, height);
    for (int y = top; y < top + height; y += picture.getHeight() * scale) {
      for (int x = left; x < left + width; x += picture.getWidth() * scale) {
        g.drawImage(picture, x, y, picture.getWidth() * scale, picture.getHeight() * scale, null);
      }
    }
    g.setClip(before);
  }

  /** Frame of the website around an area: its corners stay as they are, and the parts between them repeat. */
  private static void border(Graphics2D g, BufferedImage frame, int left, int top, int width, int height) {
    int cornerX = 120;
    int cornerY = 60;
    int scale = 2;
    int out = 14 * scale;
    int[] sourceX = {0, cornerX, frame.getWidth() - cornerX, frame.getWidth()};
    int[] sourceY = {0, cornerY, frame.getHeight() - cornerY, frame.getHeight()};
    int[] x = {left - out, left - out + cornerX * scale, left + width + out - cornerX * scale, left + width + out};
    int[] y = {top - out, top - out + cornerY * scale, top + height + out - cornerY * scale, top + height + out};
    for (int row = 0; row < 3; row++) {
      for (int column = 0; column < 3; column++) {
        if (row != 1 || column != 1) {
          BufferedImage part = frame.getSubimage(sourceX[column], sourceY[row], sourceX[column + 1] - sourceX[column], sourceY[row + 1] - sourceY[row]);
          tile(g, part, x[column], y[row], x[column + 1] - x[column], y[row + 1] - y[row], scale);
        }
      }
    }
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
    surface.sprite(ShopArt.decoration(decoration), ShopArt.decorationPicture(TIME), ShopArt.DECORATION_PICTURES, ShopArt.DECORATION_SIZE,
        x - ShopArt.DECORATION_MARGIN * scale, y - ShopArt.DECORATION_MARGIN * scale, size, size);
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
      case "ocean" -> new int[] {0x08243C, 0x1C6C8C};
      case "nether" -> new int[] {0x24080C, 0x7C2418};
      case "fireworks" -> new int[] {0x0C0A20, 0x44307C};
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
    scene.profile.status = Presence.ONLINE.key();
    scene.profile.statusText = "Let's build!";
    scene.profile.links.putAll(Map.of(Platform.DISCORD.key(), "joxotv", Platform.YOUTUBE.key(), "JoxoTV"));
    scene.wardrobe.ownedFrames = Catalog.FRAMES.ids();
    scene.manageable = comment -> true;
    return scene;
  }

  /** Two thirds of them are there right now. */
  private static List<FriendRow> friends() {
    List<FriendRow> friends = new ArrayList<>();
    List<String> names = List.of("Ella", "Alex", "Kai", "Luna", "Max", "Mia", "Noah", "Zoe", "Ben", "Finn", "Ida", "Lea", "Ole", "Pia", "Sam", "Tim");
    for (int i = 0; i < names.size(); i++) {
      friends.add(new FriendRow("0", names.get(i), i < 6 ? Presence.ONLINE : i < 8 ? Presence.AWAY : i < 9 ? Presence.BUSY : Presence.OFFLINE));
    }
    return friends;
  }

  private static ProfileView.Scene visit(String frame, String decoration) {
    ProfileView.Scene scene = scene("Alex", frame, decoration);
    scene.profile.status = Presence.ONLINE.key();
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
    scene.comments = CommentOrder.NEWEST.apply(profile.comments);
    for (Catalog shop : Catalog.values()) {
      scene.shops.put(shop, shop.items().stream().filter(item -> item.season() == null).toList());
    }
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
