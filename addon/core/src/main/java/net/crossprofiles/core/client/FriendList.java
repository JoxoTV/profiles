package net.crossprofiles.core.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.crossprofiles.core.shared.Presence;
import net.crossprofiles.core.ui.FriendRow;
import net.labymod.api.Laby;
import net.labymod.api.labyconnect.LabyConnectSession;
import net.labymod.api.labyconnect.protocol.model.User;
import net.labymod.api.labyconnect.protocol.model.friend.Friend;

/** The friends that the player already has in LabyMod. The addon only reads them and never sends them anywhere. */
public final class FriendList {

  private FriendList() {
  }

  private static LabyConnectSession session() {
    return Laby.labyAPI().labyConnect().getSession();
  }

  /** Whether LabyMod is connected, so its list of friends is known. */
  public static boolean known() {
    LabyConnectSession session = session();
    return session != null && session.isAuthenticated();
  }

  /** Friends who are there come first, and the names are in alphabetical order. */
  public static List<FriendRow> all() {
    List<FriendRow> friends = new ArrayList<>();
    LabyConnectSession session = session();
    if (session != null) {
      for (Friend friend : session.getFriends()) {
        friends.add(new FriendRow(friend.getUniqueId().toString(), friend.getName(), presence(friend)));
      }
    }
    friends.sort(Comparator.comparing((FriendRow friend) -> friend.presence() == Presence.OFFLINE)
        .thenComparing(FriendRow::name, String.CASE_INSENSITIVE_ORDER));
    return friends;
  }

  public static List<String> ids() {
    List<String> ids = new ArrayList<>();
    LabyConnectSession session = session();
    if (session != null) {
      for (Friend friend : session.getFriends()) {
        ids.add(friend.getUniqueId().toString());
      }
    }
    return ids;
  }

  public static int count() {
    LabyConnectSession session = session();
    return session == null ? 0 : session.getFriends().size();
  }

  /** What LabyMod knows about a friend. Everybody else counts as offline. */
  public static Presence presenceOf(UUID uuid) {
    LabyConnectSession session = session();
    Friend friend = session == null || uuid == null ? null : session.getFriend(uuid);
    return friend == null ? Presence.OFFLINE : presence(friend);
  }

  private static Presence presence(User user) {
    return switch (user.userStatus()) {
      case ONLINE -> Presence.ONLINE;
      case AWAY -> Presence.AWAY;
      case BUSY -> Presence.BUSY;
      default -> Presence.OFFLINE;
    };
  }
}
