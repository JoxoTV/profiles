package net.crossprofiles.preview;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.crossprofiles.core.shared.BadgeCatalog;
import net.crossprofiles.core.shared.EmojiCatalog;
import net.crossprofiles.core.shared.Catalog;
import net.crossprofiles.core.shared.ProfileModels.Comment;
import net.crossprofiles.core.shared.ProfileModels.Profile;
import net.crossprofiles.core.shared.RankCatalog;
import net.crossprofiles.core.shared.ShopItem;
import net.crossprofiles.core.ui.GuiSlots;
import net.crossprofiles.core.ui.Painter;
import net.crossprofiles.core.ui.ProfileEditState;
import net.crossprofiles.core.ui.ProfileView;

/**
 * Renders the real {@link ProfileView} into PNG files without Minecraft.
 * Arguments: assets folder of the addon, Minecraft client jar with the font and the skins, output folder.
 */
public final class ProfilePreview {

  private static final int GUI_SCALE = 3;
  private static final String LONG_BIO = "MMMMMMMMMMMM WWWWWWWWWWWW Hier steht eine lange Beschreibung MMMMMMMMMMMMMMMM WWWWWWWWWWWWWWW Ende.!";

  private final Assets assets;
  private final Map<String, String> texts;

  private ProfilePreview(Assets assets) throws IOException {
    this.assets = assets;
    this.texts = assets.texts("de_de");
  }

  public static void main(String[] args) throws IOException {
    ProfilePreview preview = new ProfilePreview(new Assets(Path.of(args[0]), Path.of(args[1])));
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
    for (int page = 0; page < 2; page++) {
      ProfileView.Scene decorations = scene("honey_oak", true, "OWNER");
      decorations.edit.tab = ProfileEditState.Tab.DECORATIONS;
      decorations.edit.showPage(page, 2);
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
    badge.profile.badges = List.of("og", "staff", "bughunter1", "bughunter2", "bughunter3", "bughunter4");
    badge.profile.equippedDecoration = "autumn";
    badge.edit.badgeScroll = 1;
    preview.save(badge, new File(out, "state_badge_scroll.png"));
    ProfileView.Scene custom = scene("honey_oak", false, "VIP");
    custom.profile.badges = List.of("og", "custom:fire:Bester Builder", "custom:rocket:Erster Tester", "champion", "beta");
    custom.time = 500L;
    custom.mouseX = 69;
    custom.mouseY = 131;
    preview.save(custom, new File(out, "state_custom_badge.png"));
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
    ProfileView.Scene emojis = scene("starry_sky", true, "OWNER");
    emojis.edit.startBio(EmojiCatalog.encode("Hey :happy: ich bin Joxo! :crown: Ich mag :heart: Pixel-Art :fire: und :swords: PvP. Bis bald :cool:"), 0L);
    emojis.edit.toggleEmojis();
    emojis.mouseX = 175;
    emojis.mouseY = 160;
    preview.save(emojis, new File(out, "state_emojis.png"));
    emojis.edit.paste(" :s", new ProfileEditState.Limits(100, 100));
    preview.save(emojis, new File(out, "state_emoji_search.png"));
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
    profile.badges = BadgeCatalog.shown(List.of("og"), profile.username, rank, 7);
    profile.bugs = BadgeCatalog.countedBugs(7, profile.username);
    for (String badge : profile.badges) {
      profile.badgeDates.put(badge, 1798142870706L);
    }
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
    view.draw(new Painter(new ImageSurface(g, this.assets, GUI_SCALE), 8, 6, 1.0F, GUI_SCALE), scene);
    ImageIO.write(image, "png", file);
  }
}
