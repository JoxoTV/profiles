package net.crossprofiles.core.ui;

import net.crossprofiles.core.shared.Presence;

/** One friend in the list. */
public record FriendRow(String uuid, String name, Presence presence) {
}
