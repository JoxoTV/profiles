package net.crossprofiles.core.listener;

import net.crossprofiles.core.ui.ProfileActivity;
import net.labymod.api.Laby;
import net.labymod.api.client.gui.screen.activity.Activity;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.CharacterTypedEvent;

/**
 * Forwards typed characters to the open profile editor.
 * Bio editing used to miss keystrokes when the activity focus flag slipped.
 */
public class ProfileTypingListener {

  @Subscribe
  public void onCharacter(CharacterTypedEvent event) {
    if (event == null) {
      return;
    }
    for (Activity activity : Laby.labyAPI().minecraft().minecraftWindow().getOpenActivities()) {
      if (activity instanceof ProfileActivity profile && profile.isTyping()) {
        profile.typeCharacter(event.getCharacter());
        return;
      }
    }
  }
}
