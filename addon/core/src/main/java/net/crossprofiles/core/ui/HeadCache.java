package net.crossprofiles.core.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import net.labymod.api.client.gui.icon.Icon;

/**
 * Bounded LRU cache for player-head icons. Keeps skin lookups off the render
 * thread's allocation path and drops the oldest entries instead of growing forever.
 */
public final class HeadCache {

  private static final int MAX_ENTRIES = 48;

  private final Map<String, Icon> icons = new LinkedHashMap<>(32, 0.75F, true) {
    @Override
    protected boolean removeEldestEntry(Map.Entry<String, Icon> eldest) {
      return this.size() > MAX_ENTRIES;
    }
  };

  public synchronized Icon get(String key) {
    if (key == null || key.isEmpty()) {
      return null;
    }
    return this.icons.get(key);
  }

  public synchronized void put(String key, Icon icon) {
    if (key == null || key.isEmpty() || icon == null) {
      return;
    }
    this.icons.put(key, icon);
  }

  public synchronized void clear() {
    this.icons.clear();
  }

  public synchronized int size() {
    return this.icons.size();
  }
}
