package net.crossprofiles.core.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.crossprofiles.core.client.SessionIdentity;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.icon.Icon;
import net.labymod.api.client.network.ClientPacketListener;
import net.labymod.api.client.network.NetworkPlayerInfo;

/**
 * Real player heads for the profile, the favorite person, and every comment.
 *
 * <p>Order: the skin the current server shows, then the skin of the Mojang account by UUID,
 * then the skin by name. LabyMod loads the image in the background and swaps it in when ready.
 */
final class PlayerHeads implements LabySurface.Heads {

  private static final int MAX_ENTRIES = 64;

  private final PlayerLookup lookup;
  private final Map<String, Icon> cache = new LinkedHashMap<>(32, 0.75F, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Icon> eldest) {
      return this.size() > MAX_ENTRIES;
    }
  };

  PlayerHeads(PlayerLookup lookup) {
    this.lookup = lookup;
  }

  @Override
  public Icon icon(String rawUuid, String username, boolean self) {
    String name = PlayerLookup.isReadable(username) ? PlayerNames.lookupName(username) : "";
    UUID uuid = self ? SessionIdentity.uuid() : ProfileModels.parseUuid(rawUuid);
    if (ProfileModels.realUuid(uuid) == null) {
      // Offline profiles carry a made-up UUID, so ask for the real one by name.
      UUID resolved = this.lookup.uuidOf(name);
      uuid = resolved == null ? uuid : resolved;
    }
    // The key contains the UUID, so a later lookup result replaces the first head by itself.
    String key = uuid + "|" + name;
    Icon cached = this.cache.get(key);
    if (cached == null) {
      cached = create(uuid, name);
      if (cached != null) {
        this.cache.put(key, cached);
      }
    }
    return cached;
  }

  void clear() {
    this.cache.clear();
  }

  private static Icon create(UUID uuid, String name) {
    NetworkPlayerInfo online = onlinePlayer(uuid, name);
    if (online != null && online.profile() != null && online.profile().hasProperty("textures")) {
      return Icon.head(online.profile());
    }
    if (ProfileModels.realUuid(uuid) != null) {
      return Icon.head(uuid);
    }
    return name.isEmpty() || PlayerNames.isPlaceholder(name) ? null : Icon.head(name);
  }

  private static NetworkPlayerInfo onlinePlayer(UUID uuid, String name) {
    ClientPacketListener listener = Laby.labyAPI().minecraft().getClientPacketListener();
    if (listener == null) {
      return null;
    }
    NetworkPlayerInfo byUuid = uuid == null ? null : listener.getNetworkPlayerInfo(uuid);
    return byUuid != null || name.isEmpty() ? byUuid : listener.getNetworkPlayerInfo(name);
  }
}
