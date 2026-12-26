package net.crossprofiles.core.listener;

import net.crossprofiles.core.ui.ModActivity;
import net.crossprofiles.core.ui.ProfileActivity;
import net.crossprofiles.core.ui.ProfileOpener;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.CharacterTypedEvent;

/** Forwards typed characters to the open screen, because the screen itself misses some of them. */
public class ProfileTypingListener {

  @Subscribe
  public void onCharacter(CharacterTypedEvent event) {
    ProfileActivity profile = ProfileOpener.openScreen();
    if (profile != null && profile.isTyping()) {
      profile.typeCharacter(event.getCharacter());
    }
    ModActivity moderation = profile == null ? ModActivity.openScreen() : null;
    if (moderation != null) {
      moderation.type(event.getCharacter());
    }
  }
}
