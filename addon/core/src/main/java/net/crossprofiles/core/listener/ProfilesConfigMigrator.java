package net.crossprofiles.core.listener;

import com.google.gson.JsonObject;
import java.util.Set;
import net.crossprofiles.core.ProfilesConfiguration;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.labymod.config.ConfigurationVersionUpdateEvent;

/**
 * Moves the fields for the server from the old top-level settings into the Advanced page, and replaces the old default address.
 */
public class ProfilesConfigMigrator {

  /** At first, the server ran on the computer of the player. */
  private static final Set<String> OLD_ADDRESSES = Set.of("http://localhost:3000", "http://127.0.0.1:3000");

  @Subscribe
  public void onConfigVersionUpdate(ConfigurationVersionUpdateEvent event) {
    if (event.getConfigClass() != ProfilesConfiguration.class) {
      return;
    }
    if (event.getUsedVersion() >= 4) {
      return;
    }
    JsonObject config = event.getJsonObject();
    if (config == null) {
      return;
    }
    JsonObject advanced = config.has("advanced") && config.get("advanced").isJsonObject()
        ? config.getAsJsonObject("advanced")
        : new JsonObject();
    this.copy(config, advanced, "backendUrl");
    this.copy(config, advanced, "offlinePreview");
    if (advanced.has("backendUrl") && OLD_ADDRESSES.contains(advanced.get("backendUrl").getAsString())) {
      advanced.remove("backendUrl");
    }
    config.add("advanced", advanced);
    event.setJsonObject(config);
  }

  private void copy(JsonObject from, JsonObject to, String key) {
    if (from.has(key) && !to.has(key)) {
      to.add(key, from.get(key));
    }
  }
}
