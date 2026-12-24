package net.crossprofiles.core.ui;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.crossprofiles.core.shared.PlayerNames;
import net.crossprofiles.core.shared.ProfileModels;

/**
 * Finds player names by UUID and UUIDs by name. The first call starts one background request and
 * returns null, later calls return the answer. Failed requests are retried after a short pause.
 */
public final class PlayerLookup {

  /** Where the answers come from. A failed request calls back with null. */
  public interface Source {
    void name(UUID uuid, Consumer<String> callback);

    void uuid(String name, Consumer<UUID> callback);
  }

  private static final long RETRY_AFTER_MS = 30_000L;
  private static final int MAX_ENTRIES = 512;

  private final Source source;
  private final Map<UUID, String> names = new ConcurrentHashMap<>();
  private final Map<String, UUID> uuids = new ConcurrentHashMap<>();
  private final Map<Object, Long> lastAsked = new ConcurrentHashMap<>();

  public PlayerLookup(Source source) {
    this.source = source;
  }

  public String nameOf(UUID uuid) {
    if (ProfileModels.realUuid(uuid) == null) {
      return null;
    }
    String known = this.names.get(uuid);
    if (known == null && this.mayAsk(uuid)) {
      this.source.name(uuid, name -> {
        if (isReadable(name)) {
          this.remember(uuid, name.trim());
        }
      });
      return this.names.get(uuid);
    }
    return known;
  }

  public UUID uuidOf(String name) {
    if (!isReadable(name) || PlayerNames.isPlaceholder(name)) {
      return null;
    }
    String key = PlayerNames.lookupName(name).toLowerCase(Locale.ROOT);
    UUID known = this.uuids.get(key);
    if (known == null && this.mayAsk(key)) {
      this.source.uuid(key, uuid -> {
        if (ProfileModels.realUuid(uuid) != null) {
          this.uuids.put(key, uuid);
        }
      });
      return this.uuids.get(key);
    }
    return known;
  }

  private void remember(UUID uuid, String name) {
    this.names.put(uuid, name);
    this.uuids.put(name.toLowerCase(Locale.ROOT), uuid);
  }

  private boolean mayAsk(Object key) {
    long now = System.currentTimeMillis();
    Long asked = this.lastAsked.get(key);
    if (asked != null && now - asked < RETRY_AFTER_MS) {
      return false;
    }
    if (this.lastAsked.size() >= MAX_ENTRIES) {
      this.lastAsked.clear();
      this.names.clear();
      this.uuids.clear();
    }
    this.lastAsked.put(key, now);
    return true;
  }

  /** True for a real name, false for empty text and for UUIDs. */
  public static boolean isReadable(String name) {
    return name != null && !name.isBlank() && !ProfileModels.looksLikeUuid(name.trim());
  }
}
