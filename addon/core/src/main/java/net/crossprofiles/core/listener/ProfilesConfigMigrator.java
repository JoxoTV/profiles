package net.crossprofiles.core.listener;

import com.google.gson.JsonObject;
import net.crossprofiles.core.ProfilesConfiguration;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.labymod.config.ConfigurationVersionUpdateEvent;

/**
 * Moves backend fields from the old top-level settings into the Advanced page.
 */
public class ProfilesConfigMigrator {

  @Subscribe
  public void onConfigVersionUpdate(ConfigurationVersionUpdateEvent event) {
    if (event.getConfigClass() != ProfilesConfiguration.class) {
      return;
    }
    if (event.getUsedVersion() >= 2) {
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
    this.copy(config, advanced, "apiToken");
    this.copy(config, advanced, "offlinePreview");
    config.add("advanced", advanced);
    event.setJsonObject(config);
  }

  private void copy(JsonObject from, JsonObject to, String key) {
    if (from.has(key) && !to.has(key)) {
      to.add(key, from.get(key));
    }
  }
}
