package net.crossprofiles.core.client;

import java.util.UUID;
import net.labymod.api.Laby;
import net.labymod.api.labyconnect.LabyConnectSession;
import net.labymod.api.labyconnect.TokenStorage;

public final class SessionIdentity {

  private SessionIdentity() {
  }

  public static UUID uuid() {
    return Laby.labyAPI().getUniqueId();
  }

  /**
   * The pass with which LabyMod proves who is playing, or null while LabyMod is not connected. It is not the login of Minecraft
   * and cannot be used for the account.
   */
  public static String pass() {
    LabyConnectSession session = Laby.labyAPI().labyConnect().getSession();
    UUID uuid = uuid();
    TokenStorage.Token token = session == null || uuid == null ? null : session.tokenStorage().getToken(TokenStorage.Purpose.JWT, uuid);
    return token == null || !token.isValid() ? null : token.getToken();
  }

  public static String name() {
    String name = Laby.labyAPI().getName();
    return name == null || name.isEmpty() ? "Player" : name;
  }
}
