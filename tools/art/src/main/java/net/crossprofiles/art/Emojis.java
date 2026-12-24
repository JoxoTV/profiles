package net.crossprofiles.art;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All emojis for the description. EmojiCatalog.java in the addon lists the same names and numbers of pictures. */
final class Emojis {

  /** Pictures of an emoji that moves. */
  static final int FRAMES = 8;

  private Emojis() {
  }

  /** The pictures of every emoji. There is only one for an emoji that stands still. */
  static Map<String, List<EmojiCanvas>> all() {
    Map<String, List<EmojiCanvas>> all = new LinkedHashMap<>();
    all.put("happy", still(EmojiFaces::happy));
    all.put("lol", moving(EmojiFaces::lol));
    all.put("grin", still(EmojiFaces::grin));
    all.put("sweat", still(EmojiFaces::sweat));
    all.put("blush", still(EmojiFaces::blush));
    all.put("wink", moving(EmojiFaces::wink));
    all.put("tongue", still(EmojiFaces::tongue));
    all.put("cool", moving(EmojiFaces::cool));
    all.put("love", moving(EmojiFaces::love));
    all.put("kiss", moving(EmojiFaces::kiss));
    all.put("stars", moving(EmojiFaces::starEyes));
    all.put("thinking", still(EmojiFaces::thinking));
    all.put("sleep", moving(EmojiFaces::sleep));
    all.put("wow", still(EmojiFaces::wow));
    all.put("sad", moving(EmojiFaces::sad));
    all.put("sob", moving(EmojiFaces::sob));
    all.put("angry", moving(EmojiFaces::angry));
    all.put("sick", still(EmojiFaces::sick));
    all.put("cold", moving(EmojiFaces::cold));
    all.put("devil", still(EmojiFaces::devil));
    all.put("robot", still(EmojiFaces::robot));
    all.put("cat", still(EmojiFaces::cat));
    all.put("ghost", moving(EmojiFaces::ghost));
    all.put("skull", still(EmojiFaces::skull));
    all.put("heart", moving(EmojiThings::heartBeat));
    all.put("broken", still(EmojiThings::brokenHeart));
    all.put("fire", moving(EmojiThings::flame));
    all.put("star", moving(EmojiThings::starShine));
    all.put("lightning", moving(EmojiThings::lightning));
    all.put("top", still(EmojiThings::thumbUp));
    all.put("flop", still(EmojiThings::thumbDown));
    all.put("wave", moving(EmojiThings::wave));
    all.put("party", moving(EmojiThings::party));
    all.put("crown", still(EmojiThings::crown));
    all.put("trophy", still(EmojiThings::trophy));
    all.put("diamond", moving(EmojiThings::diamond));
    all.put("swords", moving(EmojiThings::swords));
    all.put("blossom", still(EmojiThings::blossom));
    all.put("music", moving(EmojiThings::music));
    all.put("100", still(EmojiThings::hundred));
    all.put("partyface", moving(EmojiFaces::partyFace));
    all.put("mindblown", moving(EmojiFaces::mindBlown));
    all.put("dizzy", moving(EmojiFaces::dizzy));
    all.put("rocket", moving(EmojiThings::rocket));
    all.put("sparkles", moving(EmojiThings::sparkles));
    all.put("bomb", moving(EmojiThings::bomb));
    all.put("coin", moving(EmojiThings::coin));
    all.put("bell", moving(EmojiThings::bell));
    all.put("snow", moving(EmojiThings::snowflake));
    all.put("gift", moving(EmojiThings::gift));
    return all;
  }

  private static List<EmojiCanvas> still(EmojiPen.Drawing drawing) {
    return pictures(drawing, 1);
  }

  private static List<EmojiCanvas> moving(EmojiPen.Drawing drawing) {
    return pictures(drawing, FRAMES);
  }

  private static List<EmojiCanvas> pictures(EmojiPen.Drawing drawing, int count) {
    List<EmojiCanvas> pictures = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      EmojiCanvas picture = new EmojiCanvas();
      drawing.draw(picture, (double) i / count);
      pictures.add(picture);
    }
    return pictures;
  }

  /** All pictures side by side, each of them this wide. */
  static BufferedImage sheet(List<EmojiCanvas> pictures, int size) {
    BufferedImage sheet = new BufferedImage(size * pictures.size(), size, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < pictures.size(); i++) {
      BufferedImage picture = pictures.get(i).image(size);
      sheet.setRGB(i * size, 0, size, size, picture.getRGB(0, 0, size, size, null, 0, size), 0, size);
    }
    return sheet;
  }
}
