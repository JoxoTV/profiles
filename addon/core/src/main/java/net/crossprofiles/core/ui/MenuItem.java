package net.crossprofiles.core.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Everything that opens from the bar at the top of your own card, or from the menu. */
public enum MenuItem {
  FRIENDS("icon_friends.png", Group.TOGETHER, true),
  EVENTS("icon_events.png", Group.DISCOVER, true),
  NEWS("icon_news.png", Group.TOGETHER, true),
  SHOP("icon_shop.png", Group.PROFILE, false),
  BADGES("icon_badges.png", Group.PROFILE, false),
  WISHES("icon_wish.png", Group.PROFILE, false),
  CODES("icon_gift.png", Group.PROFILE, false),
  RANKING("badge_champion.png", Group.TOGETHER, false),
  PETS("icon_pets.png", Group.DISCOVER, false),
  GARDEN("icon_garden.png", Group.DISCOVER, false),
  MUSEUM("icon_museum.png", Group.DISCOVER, false);

  /** Headlines of the switches in the settings. */
  public enum Group {
    PROFILE,
    TOGETHER,
    DISCOVER;

    public String key() {
      return this.name().toLowerCase(Locale.ROOT);
    }
  }

  /** So many buttons fit next to a long name. */
  public static final int MOST = 5;

  private final String icon;
  private final Group group;
  private final boolean usual;
  private final String key = this.name().toLowerCase(Locale.ROOT);

  MenuItem(String icon, Group group, boolean usual) {
    this.icon = icon;
    this.group = group;
    this.usual = usual;
  }

  public String icon() {
    return this.icon;
  }

  public Group group() {
    return this.group;
  }

  public String key() {
    return this.key;
  }

  /** Everything below one headline. */
  public static List<MenuItem> of(Group group) {
    List<MenuItem> items = new ArrayList<>();
    for (MenuItem item : values()) {
      if (item.group == group) {
        items.add(item);
      }
    }
    return items;
  }

  /** What stands in the bar for somebody who has never changed it. */
  public static List<MenuItem> usual() {
    List<MenuItem> usual = new ArrayList<>();
    for (MenuItem item : values()) {
      if (item.usual) {
        usual.add(item);
      }
    }
    return usual;
  }

  /** @param stored keys with commas between them, or null for the usual ones */
  public static List<MenuItem> bar(String stored) {
    if (stored == null || stored.equals("usual")) {
      return usual();
    }
    List<String> keys = List.of(stored.split(","));
    List<MenuItem> bar = new ArrayList<>();
    for (MenuItem item : values()) {
      if (keys.contains(item.key) && bar.size() < MOST) {
        bar.add(item);
      }
    }
    return bar;
  }

  /** Puts something into the bar or takes it out. Returns what has to be stored, or null if the bar is full. */
  public static String toggled(List<MenuItem> bar, MenuItem item) {
    List<MenuItem> next = new ArrayList<>(bar);
    if (!next.remove(item)) {
      if (next.size() >= MOST) {
        return null;
      }
      next.add(item);
    }
    List<String> keys = new ArrayList<>();
    next.forEach(one -> keys.add(one.key));
    return String.join(",", keys);
  }
}
