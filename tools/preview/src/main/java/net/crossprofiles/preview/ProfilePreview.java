package net.crossprofiles.preview;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfileView;
import net.crossprofiles.core.ui.Surface;

/**
 * Renders the real {@link ProfileView} into PNG files without Minecraft.
 * Arguments: assets folder of the addon, Minecraft client jar with the font and the skins, output folder.
 */
public final class ProfilePreview {

  private static final int GUI_SCALE = 3;
  private static final String[] SKINS = {"steve", "alex", "ari", "kai", "noor", "sunny", "zuri"};

  private static final String LONG_BIO = "MMMMMMMMMMMM WWWWWWWWWWWW Hier steht eine lange Beschreibung MMMMMMMMMMMMMMMM WWWWWWWWWWWWWWW Ende.!";

  private final File textures;
  private final BufferedImage font;
  private final Map<String, BufferedImage> skins = new HashMap<>();
  private final Map<String, String> texts;

  private ProfilePreview(Path resources, Path client) throws IOException {
    this.textures = resources.resolve("textures/gui").toFile();
    try (ZipFile jar = new ZipFile(client.toFile())) {
      this.font = image(jar, "font/ascii");
      for (String skin : SKINS) {
        this.skins.put(skin, image(jar, "entity/player/wide/" + skin));
      }
    }
    this.texts = flatten(Files.readString(resources.resolve("i18n/de_de.json")));
  }

  private static BufferedImage image(ZipFile jar, String name) throws IOException {
    return ImageIO.read(jar.getInputStream(jar.getEntry("assets/minecraft/textures/" + name + ".png")));
  }

  public static void main(String[] args) throws IOException {
    ProfilePreview preview = new ProfilePreview(Path.of(args[0]), Path.of(args[1]));
    File out = Files.createDirectories(Path.of(args[2])).toFile();
    int rank = 0;
    for (ShopItem frame : Catalog.FRAMES.items()) {
      preview.save(scene(frame.id(), false, RankCatalog.ALL.get(++rank % RankCatalog.ALL.size())), new File(out, frame.id() + "_visitor.png"));
      preview.save(scene(frame.id(), true, "OWNER"), new File(out, frame.id() + "_own.png"));
      ProfileView.Scene shop = scene(frame.id(), true, "OWNER");
      shop.edit.tab = ProfileEditState.Tab.FRAMES;
      preview.save(shop, new File(out, frame.id() + "_shop.png"));
    }
    ProfileView.Scene shopEnd = scene("stone", true, "OWNER");
    shopEnd.edit.tab = ProfileEditState.Tab.FRAMES;
    shopEnd.edit.showPage(1, 2);
    shopEnd.wardrobe.ownedFrames = List.of("default_gray", "stone");
    shopEnd.coins = 6_000;
    preview.save(shopEnd, new File(out, "state_shop_page2.png"));
    for (int page = 0; page < 4; page++) {
      ProfileView.Scene decorations = scene("honey_oak", true, "OWNER");
      decorations.edit.tab = ProfileEditState.Tab.DECORATIONS;
      decorations.edit.showPage(page, 4);
      decorations.profile.equippedDecoration = "leaves";
      decorations.wardrobe.ownedDecorations = List.of("none", "leaves");
      decorations.coins = 3_000;
      decorations.time = 330L;
      preview.save(decorations, new File(out, "state_decorations" + (page + 1) + ".png"));
    }
    ProfileView.Scene badge = scene("mossy_forest", true, "OWNER");
    badge.profile.equippedDecoration = "suit";
    badge.time = 330L;
    badge.mouseX = 81;
    badge.mouseY = 131;
    preview.save(badge, new File(out, "state_badge.png"));
    ProfileView.Scene secondPage = scene("stone", true, "OWNER");
    secondPage.edit.showPage(1, 2);
    preview.save(secondPage, new File(out, "state_comments_page2.png"));
    ProfileView.Scene editing = scene("mossy_forest", true, "OWNER");
    editing.edit.editingBio = true;
    editing.edit.editingFavorite = true;
    editing.edit.bioDraft = LONG_BIO;
    editing.edit.bioScroll = 9;
    editing.edit.favoriteDraft = "ein_sehr_langer_N";
    editing.status = "Beschreibung gespeichert.";
    preview.save(editing, new File(out, "state_editing.png"));
    ProfileView.Scene longBio = scene("cherry_blossom", false, "MEMBER");
    longBio.bio = LONG_BIO;
    preview.save(longBio, new File(out, "state_long_bio.png"));
    ProfileView.Scene picker = scene("starry_sky", false, "LEGEND");
    picker.edit.pickerOpen = true;
    picker.edit.hoveredTier = 2;
    picker.edit.negativeRep = true;
    picker.edit.commentDraft = "Ein Kommentar, der laenger ist als das Eingabefeld selbst";
    picker.edit.focused = ProfileEditState.Focus.COMMENT;
    preview.save(picker, new File(out, "state_picker.png"));
    ProfileView.Scene empty = scene("honey_oak", false, "MEMBER");
    empty.profile.comments.clear();
    empty.profile.commentCount = 0;
    empty.favoriteName = "";
    empty.favoriteLabel = "Niemand";
    empty.bio = "";
    preview.save(empty, new File(out, "state_empty.png"));
  }

  private static ProfileView.Scene scene(String frame, boolean own, String rank) {
    ProfileView.Scene scene = new ProfileView.Scene();
    Profile profile = new Profile();
    profile.uuid = "0";
    profile.username = own ? "JoxoTV" : "Alex";
    profile.rank = rank;
    profile.equippedFrame = frame;
    profile.rep = own ? 1284 : -12;
    profile.streak = own ? 27 : 3;
    profile.comments.add(comment("kleiner_Dino", "Mega cooles Profil!", 5));
    profile.comments.add(comment("DonSpero", "Danke für die Hilfe gestern auf dem Server, ohne dich haette ich den Drachen nie geschafft. Naechstes Mal bauen wir zusammen die Burg fertig und danach gehts ins End, versprochen!", 100));
    profile.comments.add(comment("Notch_Fan99", "Nicht so nett gewesen :(", -4));
    profile.comments.add(comment("Luna", "GG", 1));
    profile.commentCount = 4;
    profile.badges = List.of("og");
    scene.profile = profile;
    scene.edit = new ProfileEditState();
    scene.own = own;
    scene.username = profile.username;
    scene.favoriteName = "DonSpero";
    scene.favoriteLabel = "@DonSpero";
    scene.bio = "Hey, ich bin Joxo! Ich baue gern und mag Pixel-Art. Schreib mir einfach auf dem Server.";
    scene.coins = 450;
    scene.wardrobe.ownedFrames = List.of("default_gray", "mossy_forest", frame);
    scene.deletable = comment -> own;
    scene.caretVisible = true;
    return scene;
  }

  private static Comment comment(String author, String message, int rep) {
    Comment comment = new Comment();
    comment.authorName = author;
    comment.message = message;
    comment.repGranted = rep;
    comment.createdAt = 1798142870706L - Math.abs(rep) * 86_400_000L;
    return comment;
  }

  private void save(ProfileView.Scene scene, File file) throws IOException {
    int width = (int) GuiSlots.CANVAS_W + 16;
    int height = (int) GuiSlots.CANVAS_H + 12;
    BufferedImage image = new BufferedImage(width * GUI_SCALE, height * GUI_SCALE, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    g.setColor(new Color(0x4B5A6E));
    g.fillRect(0, 0, image.getWidth(), image.getHeight());
    ProfileView view = new ProfileView((key, arguments) -> String.format(this.texts.getOrDefault(key, key), arguments));
    view.draw(new Painter(new ImageSurface(g), 8, 6, 1.0F, GUI_SCALE), scene);
    ImageIO.write(image, "png", file);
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

  private final class ImageSurface implements Surface {

    private final Graphics2D g;
    private final Deque<Shape> clips = new ArrayDeque<>();
    private final Map<String, BufferedImage> cache = new HashMap<>();

    private ImageSurface(Graphics2D g) {
      this.g = g;
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }

    private BufferedImage load(File file) {
      return this.cache.computeIfAbsent(file.getPath(), path -> {
        try {
          return ImageIO.read(file);
        } catch (IOException exception) {
          throw new IllegalStateException("missing " + file, exception);
        }
      });
    }

    private void image(BufferedImage image, int sx, int sy, int sw, int sh, float x, float y, float w, float h) {
      int left = Math.round(x * GUI_SCALE);
      int top = Math.round(y * GUI_SCALE);
      this.g.drawImage(image, left, top, left + Math.round(w * GUI_SCALE), top + Math.round(h * GUI_SCALE), sx, sy, sx + sw, sy + sh, null);
    }

    @Override
    public void texture(String file, float x, float y, float width, float height) {
      BufferedImage image = this.load(new File(ProfilePreview.this.textures, file));
      this.image(image, 0, 0, image.getWidth(), image.getHeight(), x, y, width, height);
    }

    @Override
    public void sprite(String file, int index, int count, float x, float y, float width, float height) {
      BufferedImage image = this.load(new File(ProfilePreview.this.textures, file));
      int size = image.getWidth() / count;
      this.image(image, index * size, 0, size, size, x, y, width, height);
    }

    @Override
    public void head(String uuid, String username, boolean self, float x, float y, float width, float height) {
      String skin = SKINS[Math.floorMod(username.hashCode(), SKINS.length)];
      BufferedImage image = ProfilePreview.this.skins.get(skin);
      this.image(image, 8, 8, 8, 8, x, y, width, height);
      this.image(image, 40, 8, 8, 8, x, y, width, height);
    }

    @Override
    public void rect(float x, float y, float width, float height, int color) {
      this.g.setComposite(AlphaComposite.SrcOver);
      this.g.setColor(new Color(color, true));
      int left = Math.round(x * GUI_SCALE);
      int top = Math.round(y * GUI_SCALE);
      this.g.fillRect(left, top, Math.round((x + width) * GUI_SCALE) - left, Math.round((y + height) * GUI_SCALE) - top);
    }

    @Override
    public void text(String text, float x, float y, int color, float scale) {
      int shadow = (color & 0xFCFCFC) >> 2 | 0xFF000000;
      this.glyphs(text, x + scale, y + scale, shadow, scale);
      this.glyphs(text, x, y, color, scale);
    }

    private void glyphs(String text, float x, float y, int color, float scale) {
      for (char ch : text.toCharArray()) {
        int code = base(ch);
        for (int py = 0; py < 8; py++) {
          for (int px = 0; px < 8; px++) {
            if (this.lit(code, px, py)) {
              this.rect(x + px * scale, y + py * scale, scale, scale, color);
            }
          }
        }
        if ("äöüÄÖÜ".indexOf(ch) >= 0) {
          float top = Character.isUpperCase(ch) ? -2 : 0;
          this.rect(x + scale, y + top * scale, scale, scale, color);
          this.rect(x + 3 * scale, y + top * scale, scale, scale, color);
        }
        if (ch == '·') {
          this.rect(x, y + 3 * scale, scale, scale, color);
        }
        x += this.advance(ch) * scale;
      }
    }

    private static int base(char ch) {
      int umlaut = "äöüÄÖÜß".indexOf(ch);
      return umlaut >= 0 ? "aouAOUB".charAt(umlaut) : ch < 128 ? ch : ' ';
    }

    private boolean lit(int code, int px, int py) {
      return (ProfilePreview.this.font.getRGB(code % 16 * 8 + px, code / 16 * 8 + py) >>> 24) > 0;
    }

    private int advance(char ch) {
      if (ch == ' ') {
        return 4;
      }
      if (ch == '·') {
        return 2;
      }
      int width = 0;
      for (int px = 0; px < 8; px++) {
        for (int py = 0; py < 8; py++) {
          if (this.lit(base(ch), px, py)) {
            width = px + 1;
          }
        }
      }
      return width + 1;
    }

    @Override
    public float textWidth(String text) {
      float width = 0;
      for (char ch : text.toCharArray()) {
        width += this.advance(ch);
      }
      return width;
    }

    @Override
    public void pushClip(float x, float y, float width, float height) {
      this.clips.push(this.g.getClip() == null ? new Rectangle(0, 0, 9999, 9999) : this.g.getClip());
      this.g.clipRect(Math.round(x * GUI_SCALE), Math.round(y * GUI_SCALE), Math.round(width * GUI_SCALE), Math.round(height * GUI_SCALE));
    }

    @Override
    public void popClip() {
      this.g.setClip(this.clips.pop());
    }
  }
}
