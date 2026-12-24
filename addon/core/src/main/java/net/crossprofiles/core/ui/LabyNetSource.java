package net.crossprofiles.core.ui;

import java.util.UUID;
import java.util.function.Consumer;
import net.labymod.api.Laby;
import net.labymod.api.util.io.web.result.Result;

/** Answers player lookups through LabyMod's own Laby.net controller. */
final class LabyNetSource implements PlayerLookup.Source {

  @Override
  public void name(UUID uuid, Consumer<String> callback) {
    Laby.labyAPI().labyNetController().loadNameByUniqueId(uuid, result -> callback.accept(value(result)));
  }

  @Override
  public void uuid(String name, Consumer<UUID> callback) {
    Laby.labyAPI().labyNetController().loadUniqueIdByName(name, result -> callback.accept(value(result)));
  }

  private static <T> T value(Result<T> result) {
    return result.hasException() || !result.isPresent() ? null : result.get();
  }
}
