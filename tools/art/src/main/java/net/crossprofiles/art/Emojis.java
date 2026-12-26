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
    all.put("smirk", still(EmojiMoods::smirk));
    all.put("eyeroll", moving(EmojiMoods::eyeRoll));
    all.put("neutral", still(EmojiMoods::neutral));
    all.put("sus", still(EmojiMoods::suspicious));
    all.put("monocle", still(EmojiMoods::monocle));
    all.put("nerd", still(EmojiMoods::nerd));
    all.put("shush", still(EmojiMoods::shush));
    all.put("upside", still(EmojiMoods::upside));
    all.put("cowboy", still(EmojiMoods::cowboy));
    all.put("angel", moving(EmojiMoods::angel));
    all.put("inlove", moving(EmojiMoods::inLove));
    all.put("hug", still(EmojiMoods::hug));
    all.put("salute", still(EmojiMoods::salute));
    all.put("rich", moving(EmojiMoods::rich));
    all.put("drool", still(EmojiMoods::drool));
    all.put("zany", moving(EmojiMoods::zany));
    all.put("clown", still(EmojiMoods::clown));
    all.put("melting", moving(EmojiMoods::melting));
    all.put("swear", moving(EmojiMoods::swear));
    all.put("pleading", moving(EmojiMoods::pleading));
    all.put("scream", still(EmojiMoods::scream));
    all.put("heat", moving(EmojiMoods::heat));
    all.put("yawn", moving(EmojiMoods::yawn));
    all.put("happytear", moving(EmojiMoods::happyTear));
    all.put("alien", still(EmojiMoods::alien));
    all.put("poop", still(EmojiMoods::poop));
    all.put("dog", still(EmojiAnimals::dog));
    all.put("panda", still(EmojiAnimals::panda));
    all.put("fox", still(EmojiAnimals::fox));
    all.put("frog", still(EmojiAnimals::frog));
    all.put("bunny", still(EmojiAnimals::bunny));
    all.put("monkey", still(EmojiAnimals::monkey));
    all.put("clap", moving(EmojiSigns::clap));
    all.put("pray", still(EmojiSigns::pray));
    all.put("ok", still(EmojiSigns::ok));
    all.put("peace", still(EmojiSigns::peace));
    all.put("muscle", moving(EmojiSigns::muscle));
    all.put("eyes", moving(EmojiSigns::eyes));
    all.put("blueheart", moving(EmojiSigns::blueHeart));
    all.put("greenheart", moving(EmojiSigns::greenHeart));
    all.put("yellowheart", moving(EmojiSigns::yellowHeart));
    all.put("purpleheart", moving(EmojiSigns::purpleHeart));
    all.put("blackheart", moving(EmojiSigns::blackHeart));
    all.put("sun", moving(EmojiSigns::sun));
    all.put("moon", moving(EmojiSigns::moon));
    all.put("rainbow", still(EmojiSigns::rainbow));
    all.put("pizza", still(EmojiSigns::pizza));
    all.put("game", moving(EmojiSigns::controller));
    all.put("check", still(EmojiSigns::check));
    all.put("cross", still(EmojiSigns::cross));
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

  /** All pictures side by side. */
  static BufferedImage sheet(List<EmojiCanvas> pictures) {
    int size = EmojiCanvas.PIXELS;
    BufferedImage sheet = new BufferedImage(size * pictures.size(), size, BufferedImage.TYPE_INT_ARGB);
    for (int i = 0; i < pictures.size(); i++) {
      sheet.setRGB(i * size, 0, size, size, pictures.get(i).image().getRGB(0, 0, size, size, null, 0, size), 0, size);
    }
    return sheet;
  }
}
