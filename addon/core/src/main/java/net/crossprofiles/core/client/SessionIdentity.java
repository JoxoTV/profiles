package net.crossprofiles.core.client;

import java.util.UUID;
import net.labymod.api.Laby;

public final class SessionIdentity {

  private SessionIdentity() {
  }

  public static UUID uuid() {
    return Laby.labyAPI().getUniqueId();
  }

  public static String name() {
    String name = Laby.labyAPI().getName();
    return name == null || name.isEmpty() ? "Player" : name;
  }
}
