package net.crossprofiles.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.crossprofiles.core.ui.ProfileView;
import net.labymod.api.util.I18n;

/** Texts in the language chosen with /profile language, or in LabyMod's language. */
public final class ProfileTexts implements ProfileView.Texts {

  private final Supplier<ProfilesLanguage> language;
  private final Map<ProfilesLanguage, Map<String, String>> loaded = new EnumMap<>(ProfilesLanguage.class);

  ProfileTexts(Supplier<ProfilesLanguage> language) {
    this.language = language;
  }

  @Override
  public String get(String key, Object... arguments) {
    String text = this.chosen().get(key);
    return text == null ? I18n.translate(key, arguments) : String.format(text, arguments);
  }

  public boolean has(String key) {
    return this.chosen().containsKey(key) || I18n.has(key);
  }

  private Map<String, String> chosen() {
    ProfilesLanguage current = this.language.get();
    if (current == null || current.file() == null) {
      return Map.of();
    }
    return this.loaded.computeIfAbsent(current, ProfileTexts::load);
  }

  private static Map<String, String> load(ProfilesLanguage language) {
    Map<String, String> texts = new HashMap<>();
    String path = "/assets/profiles/i18n/" + language.file() + ".json";
    try (InputStream stream = ProfileTexts.class.getResourceAsStream(path)) {
      if (stream != null) {
        collect("", JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject(), texts);
      }
    } catch (IOException exception) {
      // Without the file the texts simply stay in LabyMod's language.
      return Map.of();
    }
    return texts;
  }

  private static void collect(String prefix, JsonObject object, Map<String, String> texts) {
    for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
      if (entry.getValue().isJsonObject()) {
        collect(prefix + entry.getKey() + ".", entry.getValue().getAsJsonObject(), texts);
      } else {
        texts.put(prefix + entry.getKey(), entry.getValue().getAsString());
      }
    }
  }
}
